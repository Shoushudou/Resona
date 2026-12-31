package com.shoushudou.resona.data.database

import androidx.room.Embedded
import androidx.room.Relation
import com.shoushudou.resona.data.model.Playlist

data class PlaylistWithSongsEntity(
    @Embedded
    val playlist: PlaylistEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "playlist_id",
        entity = PlaylistSongEntity::class
    )
    val songs: List<PlaylistSongEntity>
)

fun PlaylistWithSongsEntity.toPlaylist(): Playlist =
    playlist.toPlaylist(songIds = songs.sortedBy { it.sortOrder }.map { it.songId })
