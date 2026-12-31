package com.shoushudou.resona.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shoushudou.resona.data.preferences.AppThemeMode
import com.shoushudou.resona.data.preferences.BlurPreferences
import com.shoushudou.resona.data.preferences.InterfaceAppearance
import com.shoushudou.resona.data.preferences.ThemePreferencesRepository
import com.shoushudou.resona.data.preferences.UserPreferencesRepository
import com.shoushudou.resona.presentation.components.BottomSheetBlurHost
import kotlinx.coroutines.flow.combine

/**
 * [ResonaTheme] as chosen in the app's settings, for the activities next to the main one.
 * Shows nothing until the settings are read, so a dark app doesn't open with a white screen.
 */
@Composable
fun SavedResonaTheme(
    themePreferencesRepository: ThemePreferencesRepository,
    userPreferencesRepository: UserPreferencesRepository,
    content: @Composable () -> Unit
) {
    val settings by remember(themePreferencesRepository, userPreferencesRepository) {
        combine(
            themePreferencesRepository.appThemeModeFlow,
            themePreferencesRepository.themePresetFlow.withPresetSchemeReady(),
            themePreferencesRepository.interfaceAppearanceFlow,
            userPreferencesRepository.useSmoothCornersFlow,
            themePreferencesRepository.blurPreferencesFlow,
            ::SavedTheme
        )
    }.collectAsStateWithLifecycle(initialValue = null)
    val theme = settings ?: return

    ResonaTheme(
        darkTheme = when (theme.mode) {
            AppThemeMode.DARK -> true
            AppThemeMode.LIGHT -> false
            else -> isSystemInDarkTheme()
        },
        themePreset = theme.preset,
        useSystemFont = theme.appearance.useSystemFont
    ) {
        CompositionLocalProvider(LocalUseSmoothCorners provides theme.useSmoothCorners) {
            BottomSheetBlurHost(isEnabled = theme.blur.bottomSheetBlurActive, content = content)
        }
    }
}

private data class SavedTheme(
    val mode: String,
    val preset: String,
    val appearance: InterfaceAppearance,
    val useSmoothCorners: Boolean,
    val blur: BlurPreferences
)
