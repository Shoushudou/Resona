package com.shoushudou.resona.presentation.viewmodel

import androidx.compose.runtime.Immutable
import com.shoushudou.resona.data.model.Album
import com.shoushudou.resona.data.model.Artist
import com.shoushudou.resona.data.model.FolderSource
import com.shoushudou.resona.data.model.MusicFolder
import com.shoushudou.resona.data.model.Song
import com.shoushudou.resona.data.model.SortOption
import com.shoushudou.resona.data.model.SearchFilterType
import com.shoushudou.resona.data.model.SearchHistoryItem
import com.shoushudou.resona.data.preferences.AlbumCardStyle
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class HomeCollageSettings(
    val pattern: com.shoushudou.resona.data.preferences.CollagePattern =
        com.shoushudou.resona.data.preferences.CollagePattern.default,
    val autoRotate: Boolean = false,
    val motion: com.shoushudou.resona.data.preferences.CollageMotion =
        com.shoushudou.resona.data.preferences.CollageMotion.default,
    val spacing: com.shoushudou.resona.data.preferences.CollageSpacing =
        com.shoushudou.resona.data.preferences.CollageSpacing.default,
    /** The pattern auto-rotate showed on the previous visit to Home; null before its first turn. */
    val lastRotationPattern: com.shoushudou.resona.data.preferences.CollagePattern? = null,
)

@Immutable
data class PlayerUiState(
    val currentPlaybackQueue: ImmutableList<Song> = persistentListOf(),
    val musicFolders: ImmutableList<MusicFolder> = persistentListOf(),
    val sortOption: SortOption = SortOption.SongDefaultOrder,
    val filteredSongs: ImmutableList<Song> = persistentListOf(),
    val isFiltering: Boolean = false,
    val showDismissUndoBar: Boolean = false,
    val dismissedPlayback: DismissedPlayback? = null,
    val currentFolder: MusicFolder? = null,
    val currentFolderPath: String? = null,
    val folderSource: FolderSource = FolderSource.INTERNAL,
    val folderSourceRootPath: String = "",
    val isSdCardAvailable: Boolean = false,
    val undoBarVisibleDuration: Long = 4000L,
    val isFoldersPlaylistView: Boolean = false,
    val preparingSongId: String? = null,
    val isLoadingLibraryCategories: Boolean = false,
    val isAlbumsListView: Boolean = false,
    val albumCardStyle: AlbumCardStyle = AlbumCardStyle.FADE,
    val isPlaylistsGridView: Boolean = false,
    val currentFavoriteSortOption: SortOption = SortOption.LikedSongDateLiked,
    val currentAlbumSortOption: SortOption = SortOption.AlbumTitleAZ,
    val currentArtistSortOption: SortOption = SortOption.ArtistNameAZ,
    val currentFolderSortOption: SortOption = SortOption.FolderNameAZ,
    val currentFolderSongSortOption: SortOption = SortOption.FolderSongTitleAZ,
    val folderBackGestureNavigationEnabled: Boolean = true,
    val currentSongSortOption: SortOption = SortOption.SongTitleAZ,
    val searchHistory: ImmutableList<SearchHistoryItem> = persistentListOf(),
    val searchQuery: String = "",
    val isSyncingLibrary: Boolean = false,
    val selectedSearchFilter: SearchFilterType = SearchFilterType.ALL,
    val currentStorageFilter: com.shoushudou.resona.data.model.StorageFilter = com.shoushudou.resona.data.model.StorageFilter.ALL,
    val hideLocalMedia: Boolean = false,
    val showQueueItemUndoBar: Boolean = false,
    val lastRemovedQueueSong: Song? = null,
    val lastRemovedQueueIndex: Int = -1
)
