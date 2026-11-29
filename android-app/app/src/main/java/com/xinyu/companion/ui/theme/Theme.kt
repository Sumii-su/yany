package com.xinyu.companion.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density as ComposeDensity
import com.xinyu.companion.domain.settings.AppearanceMode
import com.xinyu.companion.domain.settings.AppearancePalette
import com.xinyu.companion.domain.settings.UiPreferences
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val WarmLightColors = lightColorScheme(
    primary = Coral,
    onPrimary = CreamSurface,
    primaryContainer = CoralSoft,
    onPrimaryContainer = CoralOnContainer,
    secondary = Sage,
    onSecondary = CreamSurface,
    secondaryContainer = SageSoft,
    onSecondaryContainer = SageOnContainer,
    tertiary = Terracotta,
    onTertiary = CreamSurface,
    tertiaryContainer = TerracottaSoft,
    onTertiaryContainer = TerracottaOnContainer,
    background = WarmPaper,
    onBackground = Ink,
    surface = CreamSurface,
    onSurface = Ink,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = InkMuted,
    surfaceContainerLow = WarmSurfaceLow,
    surfaceContainer = CreamSurface,
    surfaceContainerHigh = WarmSurfaceVariant,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
)

private val WarmDarkColors = darkColorScheme(
    primary = DarkCoral,
    onPrimary = DarkOnCoral,
    primaryContainer = DarkCoralContainer,
    onPrimaryContainer = DarkOnCoralContainer,
    secondary = DarkSage,
    onSecondary = DarkOnSage,
    secondaryContainer = DarkSageContainer,
    onSecondaryContainer = DarkOnSageContainer,
    tertiary = DarkTerracotta,
    onTertiary = DarkOnCoral,
    tertiaryContainer = DarkTerracottaContainer,
    onTertiaryContainer = DarkOnTerracottaContainer,
    background = WarmPaperDark,
    onBackground = DarkInk,
    surface = NightSurface,
    onSurface = DarkInk,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = DarkInkMuted,
    surfaceContainerLow = NightSurfaceLow,
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightSurfaceVariant,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
)

private val MistLightColors = WarmLightColors.copy(
    primary = Color(0xFF52778B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD9EAF1),
    onPrimaryContainer = Color(0xFF102F3B),
    secondary = Color(0xFF64776D),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE0E9E3),
    onSecondaryContainer = Color(0xFF1B2A22),
    tertiary = Color(0xFF7C6B50),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFEDE2D2),
    onTertiaryContainer = Color(0xFF30261A),
    background = Color(0xFFF2F6F7),
    onBackground = Color(0xFF1D292E),
    surface = Color(0xFFFAFDFD),
    onSurface = Color(0xFF1D292E),
    surfaceVariant = Color(0xFFE1EAEC),
    onSurfaceVariant = Color(0xFF58676C),
    surfaceContainerLow = Color(0xFFEDF3F4),
    surfaceContainer = Color(0xFFFAFDFD),
    surfaceContainerHigh = Color(0xFFE1EAEC),
    outline = Color(0xFF74868B),
    outlineVariant = Color(0xFFCBD8DA),
)

private val MistDarkColors = WarmDarkColors.copy(
    primary = Color(0xFFA5CDDF),
    onPrimary = Color(0xFF0F3442),
    primaryContainer = Color(0xFF294955),
    onPrimaryContainer = Color(0xFFD6EEF8),
    secondary = Color(0xFFB0CABD),
    onSecondary = Color(0xFF1B3529),
    secondaryContainer = Color(0xFF304A3D),
    onSecondaryContainer = Color(0xFFDCEBE2),
    tertiary = Color(0xFFD5C2A7),
    onTertiary = Color(0xFF3A3021),
    tertiaryContainer = Color(0xFF514532),
    onTertiaryContainer = Color(0xFFF0E3D2),
    background = Color(0xFF11181B),
    onBackground = Color(0xFFE8EFF0),
    surface = Color(0xFF192226),
    onSurface = Color(0xFFE8EFF0),
    surfaceVariant = Color(0xFF28343A),
    onSurfaceVariant = Color(0xFFAEBCC0),
    surfaceContainerLow = Color(0xFF151D20),
    surfaceContainer = Color(0xFF192226),
    surfaceContainerHigh = Color(0xFF263137),
    outline = Color(0xFF899A9F),
    outlineVariant = Color(0xFF3A484D),
)

private val MossLightColors = WarmLightColors.copy(
    primary = Color(0xFF5E765A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDDE8D8),
    onPrimaryContainer = Color(0xFF172714),
    secondary = Color(0xFF8A704E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF0E3CF),
    onSecondaryContainer = Color(0xFF332516),
    tertiary = Color(0xFF557672),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD8E8E5),
    onTertiaryContainer = Color(0xFF132826),
    background = Color(0xFFF4F6EF),
    onBackground = Color(0xFF222A1F),
    surface = Color(0xFFFDFDF8),
    onSurface = Color(0xFF222A1F),
    surfaceVariant = Color(0xFFE5E9DA),
    onSurfaceVariant = Color(0xFF606657),
    surfaceContainerLow = Color(0xFFF0F2EA),
    surfaceContainer = Color(0xFFFDFDF8),
    surfaceContainerHigh = Color(0xFFE5E9DA),
    outline = Color(0xFF7B8171),
    outlineVariant = Color(0xFFD0D5C6),
)

private val MossDarkColors = WarmDarkColors.copy(
    primary = Color(0xFFB4CAAE),
    onPrimary = Color(0xFF20341E),
    primaryContainer = Color(0xFF374B33),
    onPrimaryContainer = Color(0xFFDDEBD8),
    secondary = Color(0xFFD1B68D),
    onSecondary = Color(0xFF3A2D1C),
    secondaryContainer = Color(0xFF51442F),
    onSecondaryContainer = Color(0xFFEEE1CD),
    tertiary = Color(0xFF9CC8C1),
    onTertiary = Color(0xFF173533),
    tertiaryContainer = Color(0xFF2D4C48),
    onTertiaryContainer = Color(0xFFD2EBE7),
    background = Color(0xFF141812),
    onBackground = Color(0xFFECEFE5),
    surface = Color(0xFF1E231A),
    onSurface = Color(0xFFECEFE5),
    surfaceVariant = Color(0xFF2D3427),
    onSurfaceVariant = Color(0xFFB7BDAE),
    surfaceContainerLow = Color(0xFF191E16),
    surfaceContainer = Color(0xFF1E231A),
    surfaceContainerHigh = Color(0xFF2B3225),
    outline = Color(0xFF919B88),
    outlineVariant = Color(0xFF454D3E),
)

private val DuskLightColors = WarmLightColors.copy(
    primary = Color(0xFF80637F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEFDEEE),
    onPrimaryContainer = Color(0xFF342634),
    secondary = Color(0xFF75637A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE9DEEC),
    onSecondaryContainer = Color(0xFF2D2331),
    tertiary = Color(0xFF9A625E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF3DDDA),
    onTertiaryContainer = Color(0xFF3D1F1D),
    background = Color(0xFFF7F2F6),
    onBackground = Color(0xFF29232A),
    surface = Color(0xFFFFFBFF),
    onSurface = Color(0xFF29232A),
    surfaceVariant = Color(0xFFEDE3EB),
    onSurfaceVariant = Color(0xFF6B616B),
    surfaceContainerLow = Color(0xFFF3ECF2),
    surfaceContainer = Color(0xFFFFFBFF),
    surfaceContainerHigh = Color(0xFFEDE3EB),
    outline = Color(0xFF837782),
    outlineVariant = Color(0xFFD8CBD5),
)

private val DuskDarkColors = WarmDarkColors.copy(
    primary = Color(0xFFDEBBDD),
    onPrimary = Color(0xFF432C43),
    primaryContainer = Color(0xFF5D425D),
    onPrimaryContainer = Color(0xFFF7DDF5),
    secondary = Color(0xFFD4C0D8),
    onSecondary = Color(0xFF3B2E40),
    secondaryContainer = Color(0xFF514456),
    onSecondaryContainer = Color(0xFFF0DDF4),
    tertiary = Color(0xFFE6B6B2),
    onTertiary = Color(0xFF4A2725),
    tertiaryContainer = Color(0xFF653C39),
    onTertiaryContainer = Color(0xFFFFDAD6),
    background = Color(0xFF181419),
    onBackground = Color(0xFFF1EAF0),
    surface = Color(0xFF231D24),
    onSurface = Color(0xFFF1EAF0),
    surfaceVariant = Color(0xFF342C35),
    onSurfaceVariant = Color(0xFFC3B7C2),
    surfaceContainerLow = Color(0xFF1D181E),
    surfaceContainer = Color(0xFF231D24),
    surfaceContainerHigh = Color(0xFF332B34),
    outline = Color(0xFF9C8E99),
    outlineVariant = Color(0xFF4D424C),
)

private fun colorScheme(
    palette: AppearancePalette,
    darkTheme: Boolean,
) = when (palette) {
    AppearancePalette.WARM_PAPER -> if (darkTheme) WarmDarkColors else WarmLightColors
    AppearancePalette.MIST_BLUE -> if (darkTheme) MistDarkColors else MistLightColors
    AppearancePalette.MOSS -> if (darkTheme) MossDarkColors else MossLightColors
    AppearancePalette.DUSK -> if (darkTheme) DuskDarkColors else DuskLightColors
}

@Composable
fun XinYuTheme(
    preferences: UiPreferences = UiPreferences(),
    darkTheme: Boolean? = null,
    content: @Composable () -> Unit,
) {
    val systemDarkTheme = isSystemInDarkTheme()
    val useDarkTheme = darkTheme ?: when (preferences.appearanceMode) {
        AppearanceMode.FOLLOW_SYSTEM -> systemDarkTheme
        AppearanceMode.LIGHT -> false
        AppearanceMode.DARK -> true
    }
    val colors = colorScheme(preferences.palette, useDarkTheme)
    val view = LocalView.current
    val density = LocalDensity.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(activity.window, view)
            insetsController.isAppearanceLightStatusBars = !useDarkTheme
            insetsController.isAppearanceLightNavigationBars = !useDarkTheme
        }
    }

    CompositionLocalProvider(
        LocalDensity provides ComposeDensity(
            density = density.density,
            fontScale = density.fontScale * preferences.textSize.scale,
        ),
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = XinYuTypography,
            shapes = XinYuShapes,
            content = content,
        )
    }
}
