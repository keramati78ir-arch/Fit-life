package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val FitLifeDarkColorScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = ObsidianBlack,
    primaryContainer = NeonGreenContainerDark,
    onPrimaryContainer = NeonGreen,
    secondary = CyanPulse,
    onSecondary = ObsidianBlack,
    secondaryContainer = ColorTokens.SecondaryContainerDark,
    onSecondaryContainer = CyanPulse,
    tertiary = AmberFlame,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = PureWhite,
    surface = CharcoalSurface,
    onSurface = PureWhite,
    surfaceVariant = CharcoalCard,
    onSurfaceVariant = MutedGray,
    surfaceContainerLow = CharcoalSurface,
    surfaceContainer = CharcoalCard,
    surfaceContainerHigh = CharcoalElevated,
    outline = CharcoalOutline,
    error = CoralBurn,
    onError = ObsidianBlack
)

private val FitLifeLightColorScheme = lightColorScheme(
    primary = NeonGreenDeep,
    onPrimary = PureWhite,
    primaryContainer = NeonGreenContainerLight,
    onPrimaryContainer = NeonGreenDeep,
    secondary = ColorTokens.TealDeep,
    onSecondary = PureWhite,
    secondaryContainer = ColorTokens.SecondaryContainerLight,
    onSecondaryContainer = ColorTokens.TealDeep,
    tertiary = ColorTokens.AmberDeep,
    onTertiary = PureWhite,
    background = SoftOffWhite,
    onBackground = InkBlack,
    surface = LightCardSurface,
    onSurface = InkBlack,
    surfaceVariant = LightCardAlt,
    onSurfaceVariant = SlateText,
    surfaceContainerLow = SoftOffWhite,
    surfaceContainer = LightCardSurface,
    surfaceContainerHigh = LightCardAlt,
    outline = LightOutline,
    error = CoralBurn,
    onError = PureWhite
)

private object ColorTokens {
    val SecondaryContainerDark = androidx.compose.ui.graphics.Color(0xFF102A28)
    val TealDeep = androidx.compose.ui.graphics.Color(0xFF006B5E)
    val SecondaryContainerLight = androidx.compose.ui.graphics.Color(0xFFD2F4EE)
    val AmberDeep = androidx.compose.ui.graphics.Color(0xFF8C5300)
}

val FitLifeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FitLifeTheme(
    themeMode: String = "dark",
    isPersian: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }
    val colorScheme = if (darkTheme) FitLifeDarkColorScheme else FitLifeLightColorScheme
    val layoutDirection = if (isPersian) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = fitLifeTypography(isPersian = isPersian),
            shapes = FitLifeShapes,
            content = content
        )
    }
}
