package com.shoushudou.resona.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shoushudou.resona.data.preferences.TitleFont
import com.shoushudou.resona.data.preferences.TitleFontPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Stores the chosen title font. Screens read it from the theme. */
@HiltViewModel
class TitleFontViewModel @Inject constructor(
    private val titleFontPreferencesRepository: TitleFontPreferencesRepository
) : ViewModel() {

    fun setTitleFont(font: TitleFont) {
        viewModelScope.launch { titleFontPreferencesRepository.setTitleFont(font) }
    }

    fun setVariedAlbumTitles(enabled: Boolean) {
        viewModelScope.launch { titleFontPreferencesRepository.setVariedAlbumTitles(enabled) }
    }
}
