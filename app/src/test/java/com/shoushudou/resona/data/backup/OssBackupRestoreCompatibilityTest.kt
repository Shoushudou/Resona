package com.shoushudou.resona.data.backup

import com.google.common.truth.Truth.assertThat
import com.google.gson.GsonBuilder
import com.shoushudou.resona.data.backup.format.LegacyPayloadAdapter
import com.shoushudou.resona.data.backup.module.BackupSongResolver
import com.shoushudou.resona.data.backup.module.FavoritesModuleHandler
import com.shoushudou.resona.data.backup.module.restore
import com.shoushudou.resona.data.backup.restore.PendingRestoreStore
import com.shoushudou.resona.data.database.FavoritesDao
import com.shoushudou.resona.data.database.FavoritesEntity
import com.shoushudou.resona.data.database.MusicDao
import com.shoushudou.resona.data.database.SongSummary
import com.shoushudou.resona.data.favorites.mapBackedPrefs
import com.shoushudou.resona.data.image.RemoteArtworkCache
import com.shoushudou.resona.data.navidrome.NavidromeAccountRecord
import com.shoushudou.resona.data.navidrome.NavidromeAccountStore
import com.shoushudou.resona.data.navidrome.NavidromeAccounts
import com.shoushudou.resona.data.navidrome.NavidromeCoverUri
import com.shoushudou.resona.data.navidrome.NavidromeRepository
import com.shoushudou.resona.data.navidrome.NavidromeSongUri
import com.shoushudou.resona.data.navidrome.model.NavidromeAuthMethod
import com.shoushudou.resona.data.navidrome.model.NavidromeCredentials
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

/**
 * Verifies that backups exported from ResonaOSS — including v1/v2 legacy JSON payloads and
 * single-server `navidrome://<id>` / `navidrome_cover://<id>` URIs — restore and resolve cleanly
 * on a fresh v1 database.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class OssBackupRestoreCompatibilityTest {

    @TempDir
    lateinit var tempDir: File

    private val gson = GsonBuilder().serializeNulls().create()
    private val adapter = LegacyPayloadAdapter()

    @Test
    fun `legacy OSS v2 backup restores local and legacy navidrome URI favorites cleanly on v1`() = runTest {
        val ossBackupJson = """
        {
            "formatVersion": 2,
            "exportedAtEpochMs": 1710000000000,
            "availableSections": ["favorites", "playlists"],
            "playlists": [
                {"key": "user_playlists_json_v1", "type": "string", "stringValue": "[]"}
            ],
            "favorites": [
                {"song_id": 101, "is_favorite": true, "added_at": 1700000000000},
                {"song_id": -9000000000042, "is_favorite": true, "added_at": 1700000000500}
            ]
        }
        """.trimIndent()

        val (manifest, modules) = adapter.adapt(ossBackupJson, gson)
        assertThat(manifest.schemaVersion).isEqualTo(2)
        assertThat(modules).containsKey("favorites")
        assertThat(modules).containsKey("playlists")

        val favoritesDao = mockk<FavoritesDao>(relaxed = true)
        val musicDao = mockk<MusicDao>(relaxed = true)
        coEvery { favoritesDao.getAllFavoritesOnce() } returns emptyList()
        coEvery { musicDao.getAllLocalSongSummaries() } returns listOf(
            SongSummary(id = 101L, title = "Local Track", artistName = "Local Artist", albumName = "Album", duration = 180_000L)
        )

        val handler = FavoritesModuleHandler(
            favoritesDao = favoritesDao,
            songResolver = BackupSongResolver(musicDao),
            pendingStore = PendingRestoreStore(mockk { every { filesDir } returns tempDir }),
            gson = gson
        )
        handler.restore(modules.getValue("favorites"))

        coVerify(exactly = 1) {
            favoritesDao.replaceAll(
                listOf(
                    FavoritesEntity(songId = 101L, isFavorite = true, timestamp = 1_700_000_000_000L),
                    FavoritesEntity(songId = -9_000_000_000_042L, isFavorite = true, timestamp = 1_700_000_000_500L)
                )
            )
        }
    }

    @Test
    fun `legacy OSS navidrome song and cover URIs parse and resolve to active single account on v1`() = runTest {
        val songRef = NavidromeSongUri.parse("navidrome://song%3A42")
        assertThat(songRef).isNotNull()
        assertThat(songRef!!.accountId).isNull()
        assertThat(songRef.songId).isEqualTo("song:42")

        val coverRef = NavidromeCoverUri.parse("navidrome_cover://al-42?size=300")
        assertThat(coverRef).isNotNull()
        assertThat(coverRef!!.accountId).isNull()
        assertThat(coverRef.coverArtId).isEqualTo("al-42")

        val store = NavidromeAccountStore(mapBackedPrefs(mutableMapOf()))
        val record = store.upsert(
            NavidromeAccountRecord(
                credentials = NavidromeCredentials("https://music.example", "alice", "secret"),
                authMethod = NavidromeAuthMethod.TOKEN,
                capabilities = null
            )
        )
        val repo = mockk<NavidromeRepository>(relaxed = true) {
            every { accountId } returns record.id
            every { isLoggedIn } returns true
            every { isLoggedInFlow } returns MutableStateFlow(true)
        }
        val previousPartition = RemoteArtworkCache.legacyNavidromePartition
        try {
            val accounts = NavidromeAccounts(
                store = store,
                apiFactory = { mockk(relaxed = true) },
                repositoryFactory = { _, _ -> repo },
                appScope = CoroutineScope(UnconfinedTestDispatcher(testScheduler))
            )

            assertThat(accounts.forSongUri("navidrome://song%3A42")).isSameInstanceAs(repo)
            assertThat(accounts.forCover(coverRef)).isSameInstanceAs(repo)
            assertThat(accounts.accountIdOf(songRef)).isEqualTo(record.id)
        } finally {
            RemoteArtworkCache.legacyNavidromePartition = previousPartition
        }
    }
}
