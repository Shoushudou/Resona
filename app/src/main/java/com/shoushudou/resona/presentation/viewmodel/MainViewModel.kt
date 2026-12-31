package com.shoushudou.resona.presentation.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shoushudou.resona.data.preferences.AppThemeMode
import com.shoushudou.resona.data.preferences.InterfaceAppearance
import com.shoushudou.resona.data.preferences.ThemePreferencesRepository
import com.shoushudou.resona.data.preferences.ThemePreset
import com.shoushudou.resona.data.preferences.TitleFont
import com.shoushudou.resona.data.preferences.TitleFontPreferencesRepository
import com.shoushudou.resona.data.preferences.UserPreferencesRepository
import com.shoushudou.resona.data.repository.MusicRepository
import com.shoushudou.resona.data.worker.SyncManager
import com.shoushudou.resona.data.worker.SyncProgress
import com.shoushudou.resona.ui.theme.withPresetSchemeReady
import com.shoushudou.resona.utils.LogUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The settings that decide how the whole app looks. */
@Immutable
data class AppTheme(
    val mode: String = AppThemeMode.FOLLOW_SYSTEM,
    val preset: String = ThemePreset.DEFAULT,
    val interfaceAppearance: InterfaceAppearance = InterfaceAppearance(),
    val nowPlayingThemeEnabled: Boolean = false,
    val titleFont: TitleFont = TitleFont.DEFAULT,
    val variedAlbumTitles: Boolean = true
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val syncManager: SyncManager,
    musicRepository: MusicRepository,
    userPreferencesRepository: UserPreferencesRepository,
    themePreferencesRepository: ThemePreferencesRepository,
    titleFontPreferencesRepository: TitleFontPreferencesRepository
) : ViewModel() {

    /**
     * Null until the settings have been read. Kept here so that an activity recreated for a new
     * language or font size starts with the right theme.
     */
    val appTheme: StateFlow<AppTheme?> = combine(
        themePreferencesRepository.appThemeModeFlow,
        themePreferencesRepository.themePresetFlow.withPresetSchemeReady(),
        themePreferencesRepository.interfaceAppearanceFlow,
        themePreferencesRepository.globalNowPlayingThemeEnabledFlow,
        titleFontPreferencesRepository.titleFontFlow
            .combine(titleFontPreferencesRepository.variedAlbumTitlesFlow, ::Pair)
    ) { mode, preset, interfaceAppearance, nowPlayingThemeEnabled, (titleFont, variedAlbumTitles) ->
        AppTheme(mode, preset, interfaceAppearance, nowPlayingThemeEnabled, titleFont, variedAlbumTitles)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null
    )

    /** Whether open bottom sheets blur the app behind them. */
    val bottomSheetBlur: StateFlow<Boolean> = themePreferencesRepository.blurPreferencesFlow
        .map { it.bottomSheetBlurActive }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    val isSetupComplete: StateFlow<Boolean?> = userPreferencesRepository.initialSetupDoneFlow
        .map { it as Boolean? }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )

    val hasCompletedInitialSync: StateFlow<Boolean> = userPreferencesRepository.lastSyncTimestampFlow
        .map { it > 0L }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = true
        )

    /**
     * A Flow that emits `true` if the SyncWorker is queued or running.
     * Ideal for showing a loading indicator.
     */
    val isSyncing: StateFlow<Boolean> = syncManager.isSyncing
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = false
        )

    /**
     * Flow that exposes detailed sync progress including file count and phase.
     */
    val syncProgress: StateFlow<SyncProgress> = syncManager.syncProgress
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SyncProgress()
        )

    /**
     * Emits once each time a library sync ends in failure, so the UI can surface a
     * one-shot toast (the progress flow alone silently reverts to idle on failure).
     */
    val syncFailed: Flow<Unit> = syncManager.syncFailed

    /**
     * A Flow that emits `true` if the Room database has no songs.
     * Helps us know whether this is the first time the app is opened.
     */
    val isLibraryEmpty: StateFlow<Boolean> = musicRepository
        .isLibraryEmpty()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    /**
     * Function to start syncing the music library.
     * Should be called after permissions have been granted.
     */
    fun startSync() {
        LogUtils.i(this, "startSync called")
        viewModelScope.launch {
            if (isSetupComplete.value == true) {
                syncManager.sync()
            }
        }
    }

    /** Re-runs the library sync after a failure (e.g. from a retry affordance). */
    fun retrySync() {
        viewModelScope.launch { syncManager.sync() }
    }
}
