package com.shoushudou.resona.presentation.selection

import androidx.compose.runtime.mutableStateOf
import com.shoushudou.resona.data.model.Album
import com.shoushudou.resona.data.model.Artist
import com.shoushudou.resona.data.model.Genre
import com.shoushudou.resona.data.model.LibraryTabId
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/** What is selected in the library's Albums, Artists and Genres tabs, in the order of selection. */
internal class LibraryCategorySelection {
    val albums = mutableStateOf<ImmutableList<Album>>(persistentListOf())
    val artists = mutableStateOf<ImmutableList<Artist>>(persistentListOf())
    val genres = mutableStateOf<ImmutableList<Genre>>(persistentListOf())

    /** The tab that songs, playlists or the above are selected in, or null before one is shown. */
    var tab: LibraryTabId? = null
}
