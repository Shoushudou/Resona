package com.shoushudou.resona.di

import android.app.ActivityManager
import android.content.Context
import androidx.annotation.OptIn
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.work.WorkManager
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.shoushudou.resona.BuildConfig
import com.shoushudou.resona.ResonaApplication
import com.shoushudou.resona.data.database.AlbumArtThemeDao
import com.shoushudou.resona.data.database.EngagementDao
import com.shoushudou.resona.data.database.FavoritesDao
import com.shoushudou.resona.data.database.LyricsDao
import com.shoushudou.resona.data.database.LocalPlaylistDao
import com.shoushudou.resona.data.database.ListenBrainzDao
import com.shoushudou.resona.data.database.AudioBookmarkDao
import com.shoushudou.resona.data.database.MusicDao
import com.shoushudou.resona.data.database.OfflineTrackDao
import com.shoushudou.resona.data.database.ResonaDatabase
import com.shoushudou.resona.data.database.PlaybackEventDao
import com.shoushudou.resona.data.database.SearchHistoryDao
import com.shoushudou.resona.data.database.TransitionDao
import com.shoushudou.resona.data.preferences.UserPreferencesRepository
import com.shoushudou.resona.data.preferences.PlaylistPreferencesRepository
import com.shoushudou.resona.data.preferences.EqualizerDataStore
import com.shoushudou.resona.data.preferences.dataStore
import com.shoushudou.resona.data.preferences.equalizerDataStore
import com.shoushudou.resona.data.media.SongMetadataEditor
import com.shoushudou.resona.data.network.deezer.DeezerApiService
import com.shoushudou.resona.data.network.lyrics.LrcLibApiService
import com.shoushudou.resona.data.repository.ArtistImageRepository
import com.shoushudou.resona.data.repository.AudioBookmarkRepository
import com.shoushudou.resona.data.repository.AudioBookmarkRepositoryImpl
import com.shoushudou.resona.data.repository.CloudSongLyricsSource
import com.shoushudou.resona.data.repository.LyricsRepository
import com.shoushudou.resona.data.repository.LyricsRepositoryImpl
import com.shoushudou.resona.data.repository.MediaStoreSongRepository
import com.shoushudou.resona.data.repository.MusicRepository
import com.shoushudou.resona.data.repository.MusicRepositoryImpl
import com.shoushudou.resona.data.repository.SongRepository
import com.shoushudou.resona.data.repository.TransitionRepository
import com.shoushudou.resona.data.repository.TransitionRepositoryImpl
import com.shoushudou.resona.data.repository.FolderTreeBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import javax.inject.Qualifier
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Singleton
    @Provides
    fun provideApplication(@ApplicationContext app: Context): ResonaApplication {
        return app as ResonaApplication
    }

    @Singleton
    @Provides
    fun provideGson(): com.google.gson.Gson {
        return com.google.gson.Gson()
    }

    @OptIn(UnstableApi::class)
    @Singleton
    @Provides
    fun provideSessionToken(@ApplicationContext context: Context): androidx.media3.session.SessionToken {
        return androidx.media3.session.SessionToken(
            context,
            android.content.ComponentName(context, com.shoushudou.resona.data.service.MusicService::class.java)
        )
    }

    @Provides
    @Singleton
    fun providePreferencesDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> = context.dataStore

    @Provides
    @Singleton
    @EqualizerDataStore
    fun provideEqualizerPreferencesDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> = context.equalizerDataStore

    @Singleton
    @Provides
    fun provideJson(): Json {
        return Json {
            isLenient = true
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
    }

    @Singleton
    @Provides
    @AppScope
    fun provideAppCoroutineScope(dispatchers: DispatcherProvider): CoroutineScope {
        return CoroutineScope(SupervisorJob() + dispatchers.io)
    }

    @Singleton
    @Provides
    fun provideWorkManager(@ApplicationContext context: Context): WorkManager {
        return WorkManager.getInstance(context)
    }

    @Singleton
    @Provides
    fun provideResonaDatabase(@ApplicationContext context: Context): ResonaDatabase {
        val builder = Room.databaseBuilder(
            context.applicationContext,
            ResonaDatabase::class.java,
            "resona_database"
        )
            .addCallback(ResonaDatabase.createRuntimeArtifactsCallback())
            .setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)

        if (BuildConfig.DEBUG) {
            builder.fallbackToDestructiveMigration(dropAllTables = true)
        }

        return builder.build()
    }

    @Singleton
    @Provides
    fun provideAlbumArtThemeDao(database: ResonaDatabase): AlbumArtThemeDao {
        return database.albumArtThemeDao()
    }

    @Singleton
    @Provides
    fun provideSearchHistoryDao(database: ResonaDatabase): SearchHistoryDao {
        return database.searchHistoryDao()
    }

    @Singleton
    @Provides
    fun provideMusicDao(database: ResonaDatabase): MusicDao {
        return database.musicDao()
    }

    @Singleton
    @Provides
    fun provideTransitionDao(database: ResonaDatabase): TransitionDao {
        return database.transitionDao()
    }

    @Singleton
    @Provides
    fun provideEngagementDao(database: ResonaDatabase): EngagementDao {
        return database.engagementDao()
    }

    @Singleton
    @Provides
    fun provideFavoritesDao(database: ResonaDatabase): FavoritesDao {
        return database.favoritesDao()
    }

    @Singleton
    @Provides
    fun provideLyricsDao(database: ResonaDatabase): LyricsDao {
        return database.lyricsDao()
    }

    @Singleton
    @Provides
    fun provideLocalPlaylistDao(database: ResonaDatabase): LocalPlaylistDao {
        return database.localPlaylistDao()
    }

    @Singleton
    @Provides
    fun provideNavidromeDao(database: ResonaDatabase): com.shoushudou.resona.data.database.NavidromeDao {
        return database.navidromeDao()
    }
    
    @Singleton
    @Provides
    fun provideJellyfinDao(database: ResonaDatabase): com.shoushudou.resona.data.database.JellyfinDao {
        return database.jellyfinDao()
    }

    @Singleton
    @Provides
    fun provideListenBrainzDao(database: ResonaDatabase): ListenBrainzDao {
        return database.listenBrainzDao()
    }

    @Singleton
    @Provides
    fun provideAudioBookmarkDao(database: ResonaDatabase): AudioBookmarkDao {
        return database.audioBookmarkDao()
    }

    @Singleton
    @Provides
    fun provideOfflineTrackDao(database: ResonaDatabase): OfflineTrackDao {
        return database.offlineTrackDao()
    }

    @Singleton
    @Provides
    fun providePlaybackEventDao(database: ResonaDatabase): PlaybackEventDao {
        return database.playbackEventDao()
    }

    @Provides
    @Singleton
    fun provideImageLoader(
        @ApplicationContext context: Context,
        okHttpClient: dagger.Lazy<OkHttpClient>,
        localArtworkCoilFetcherFactory: com.shoushudou.resona.data.image.LocalArtworkCoilFetcher.Factory,
        navidromeCoilFetcherFactory: com.shoushudou.resona.data.image.NavidromeCoilFetcher.Factory,
        jellyfinCoilFetcherFactory: com.shoushudou.resona.data.image.JellyfinCoilFetcher.Factory
    ): ImageLoader {
        val activityManager = context.getSystemService(ActivityManager::class.java)
        val isLowRamDevice = activityManager?.isLowRamDevice == true
        val memoryClassMb = activityManager?.memoryClass ?: 256
        val memoryCacheBytes = when {
            isLowRamDevice -> 16 * 1024 * 1024
            memoryClassMb <= 256 -> 28 * 1024 * 1024
            else -> 40 * 1024 * 1024
        }
        val diskCacheBytes = when {
            isLowRamDevice -> 50L * 1024 * 1024
            memoryClassMb <= 256 -> 80L * 1024 * 1024
            else -> 100L * 1024 * 1024
        }
        return ImageLoader.Builder(context)
            .okHttpClient { okHttpClient.get() }
            .fetcherDispatcher(Dispatchers.IO)
            .decoderDispatcher(Dispatchers.Default)
            .allowHardware(true)
            .allowRgb565(true)
            .components {
                add(com.shoushudou.resona.data.image.SharedCloudArtworkStringMapper(context.packageName))
                add(com.shoushudou.resona.data.image.SharedCloudArtworkUriMapper(context.packageName))
                add(localArtworkCoilFetcherFactory)
                add(navidromeCoilFetcherFactory)
                add(jellyfinCoilFetcherFactory)
            }
            .memoryCache {
                MemoryCache.Builder(context)
                    .maxSizeBytes(memoryCacheBytes)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(context.cacheDir.resolve("image_cache"))
                    .maxSizeBytes(diskCacheBytes)
                    .build()
            }
            .respectCacheHeaders(false)
            .build()
    }

    @Provides
    @Singleton
    fun provideLyricsRepository(
        @ApplicationContext context: Context,
        lrcLibApiService: dagger.Lazy<LrcLibApiService>,
        lyricsDao: LyricsDao,
        userPreferencesRepository: UserPreferencesRepository,
        cloudSongLyrics: CloudSongLyricsSource
    ): LyricsRepository {
        return LyricsRepositoryImpl(
            context = context,
            lrcLibApiServiceProvider = lrcLibApiService,
            lyricsDao = lyricsDao,
            userPreferencesRepository = userPreferencesRepository,
            cloudSongLyrics = cloudSongLyrics
        )
    }

    @Provides
    @Singleton
    fun provideSongRepository(
        @ApplicationContext context: Context,
        mediaStoreObserver: com.shoushudou.resona.data.observer.MediaStoreObserver,
        favoritesDao: FavoritesDao,
        userPreferencesRepository: UserPreferencesRepository,
        musicDao: MusicDao,
        database: ResonaDatabase
    ): SongRepository {
        return MediaStoreSongRepository(
            context = context,
            mediaStoreObserver = mediaStoreObserver,
            favoritesDao = favoritesDao,
            userPreferencesRepository = userPreferencesRepository,
            musicDao = musicDao,
            database = database
        )
    }

    @Provides
    @Singleton
    fun provideFolderTreeBuilder(): FolderTreeBuilder {
        return FolderTreeBuilder()
    }

    @Provides
    @Singleton
    fun provideMusicRepository(
        @ApplicationContext context: Context,
        userPreferencesRepository: UserPreferencesRepository,
        playlistPreferencesRepository: PlaylistPreferencesRepository,
        searchHistoryDao: SearchHistoryDao,
        musicDao: MusicDao,
        database: ResonaDatabase,
        lyricsRepository: LyricsRepository,
        songRepository: SongRepository,
        favoritesDao: FavoritesDao,
        artistImageRepository: ArtistImageRepository,
        folderTreeBuilder: FolderTreeBuilder,
        jellyfinRepository: dagger.Lazy<com.shoushudou.resona.data.jellyfin.JellyfinRepository>,
        navidromeAccounts: dagger.Lazy<com.shoushudou.resona.data.navidrome.NavidromeAccounts>
    ): MusicRepository {
        return MusicRepositoryImpl(
            context = context,
            userPreferencesRepository = userPreferencesRepository,
            playlistPreferencesRepository = playlistPreferencesRepository,
            searchHistoryDao = searchHistoryDao,
            musicDao = musicDao,
            database = database,
            lyricsRepository = lyricsRepository,
            songRepository = songRepository,
            favoritesDao = favoritesDao,
            artistImageRepository = artistImageRepository,
            folderTreeBuilder = folderTreeBuilder,
            jellyfinRepositoryProvider = jellyfinRepository::get,
            navidromeAccountsProvider = navidromeAccounts::get
        )

    }

    @Provides
    @Singleton
    fun provideTransitionRepository(
        transitionRepositoryImpl: TransitionRepositoryImpl
    ): TransitionRepository {
        return transitionRepositoryImpl
    }

    @Provides
    @Singleton
    fun provideAudioBookmarkRepository(
        audioBookmarkRepositoryImpl: AudioBookmarkRepositoryImpl
    ): AudioBookmarkRepository {
        return audioBookmarkRepositoryImpl
    }

    @Singleton
    @Provides
    fun provideSongMetadataEditor(
        @ApplicationContext context: Context,
        musicDao: MusicDao,
        lyricsDao: LyricsDao,
        userPreferencesRepository: UserPreferencesRepository
    ): SongMetadataEditor {
        return SongMetadataEditor(context, musicDao, lyricsDao, userPreferencesRepository)
    }

    /**
     * Provides a singleton OkHttpClient instance with logging and a User-Agent interceptor.
     * Retry logic with backoff is handled in coroutine-based callers.
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.HEADERS
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
            redactHeader("Authorization")
            redactHeader("Proxy-Authorization")
            redactHeader("Cookie")
            redactHeader("Set-Cookie")
            redactHeader("X-Emby-Token")
            redactHeader("X-Emby-Authorization")
            redactHeader("X-MediaBrowser-Token")
        }
        
        val connectionPool = okhttp3.ConnectionPool(
            maxIdleConnections = 5,
            keepAliveDuration = 30,
            timeUnit = java.util.concurrent.TimeUnit.SECONDS
        )
        
        return OkHttpClient.Builder()
            .connectionPool(connectionPool)
            .connectTimeout(8, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(8, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(8, java.util.concurrent.TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor { chain ->
                val originalRequest = chain.request()
                val requestWithUserAgent = originalRequest.newBuilder()
                    .header("User-Agent", "Resona/1.0 (Android; Music Player)")
                    .build()
                chain.proceed(requestWithUserAgent)
            }
            .addInterceptor(loggingInterceptor)
            .build()
    }

    /**
     * Provides an OkHttpClient instance with timeouts for lyrics searches.
     * Includes DNS resolver, modern TLS, connection pool, and connection retry.
     */
    @Provides
    @Singleton
    @FastOkHttpClient
    fun provideFastOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.HEADERS
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
            redactHeader("Authorization")
            redactHeader("Proxy-Authorization")
            redactHeader("Cookie")
            redactHeader("Set-Cookie")
            redactHeader("X-Emby-Token")
            redactHeader("X-Emby-Authorization")
            redactHeader("X-MediaBrowser-Token")
        }
        
        val connectionPool = okhttp3.ConnectionPool(
            maxIdleConnections = 5,
            keepAliveDuration = 30,
            timeUnit = java.util.concurrent.TimeUnit.SECONDS
        )
        
        val dns = okhttp3.Dns { hostname ->
            try {
                okhttp3.Dns.SYSTEM.lookup(hostname)
            } catch (e: Exception) {
                java.net.InetAddress.getAllByName(hostname).toList()
            }
        }

        return OkHttpClient.Builder()
            .dns(dns)
            .connectionPool(connectionPool)
            .protocols(listOf(okhttp3.Protocol.HTTP_1_1))
            .connectionSpecs(listOf(
                okhttp3.ConnectionSpec.MODERN_TLS,
                okhttp3.ConnectionSpec.COMPATIBLE_TLS
            ))
            .connectTimeout(8, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(8, java.util.concurrent.TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor { chain ->
                val originalRequest = chain.request()
                val requestWithHeaders = originalRequest.newBuilder()
                    .header("User-Agent", "Resona/1.0 (Android; Music Player)")
                    .header("Accept", "application/json")
                    .build()
                chain.proceed(requestWithHeaders)
            }
            .addInterceptor(loggingInterceptor)
            .build()
    }

    /**
     * Provides a singleton Retrofit instance for the LRCLIB API.
     */
    @Provides
    @Singleton
    fun provideRetrofit(
        @FastOkHttpClient okHttpClient: OkHttpClient,
        gson: com.google.gson.Gson
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://lrclib.net/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    /**
     * Provides a singleton instance of the LRCLIB API service.
     */
    @Provides
    @Singleton
    fun provideLrcLibApiService(retrofit: Retrofit): LrcLibApiService {
        return retrofit.create(LrcLibApiService::class.java)
    }

    /**
     * Provides a Retrofit instance for the Deezer API.
     */
    @Provides
    @Singleton
    @DeezerRetrofit
    fun provideDeezerRetrofit(
        okHttpClient: OkHttpClient,
        gson: com.google.gson.Gson
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://api.deezer.com/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    /**
     * Provides the Deezer API service.
     */
    @Provides
    @Singleton
    fun provideDeezerApiService(@DeezerRetrofit retrofit: Retrofit): DeezerApiService {
        return retrofit.create(DeezerApiService::class.java)
    }

    /**
     * Provides the artist image repository.
     */
    @Provides
    @Singleton
    fun provideArtistImageRepository(
        deezerApiService: dagger.Lazy<DeezerApiService>,
        musicDao: MusicDao,
        userPreferencesRepository: UserPreferencesRepository,
        @ApplicationContext context: Context
    ): ArtistImageRepository {
        return ArtistImageRepository(deezerApiService, musicDao, userPreferencesRepository, context)
    }
}
