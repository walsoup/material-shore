package com.material.shore

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

internal val LocalDark = staticCompositionLocalOf<Boolean> { error("Wrap this in ShoreTheme.") }
internal val LocalWear = staticCompositionLocalOf { Wear.Tumble }

object Shore {
    val isDark: Boolean
        @Composable @ReadOnlyComposable get() = LocalDark.current
}

/** Text and icon color on top of this glass. */
val GlassColor.content: Color
    @Composable @ReadOnlyComposable get() = if (Shore.isDark) inkNight else ink

/** Material Expressive with sea glass for color. Stock Material 3 components follow it too. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ShoreTheme(
    dark: Boolean = isSystemInDarkTheme(),
    wear: Float = Wear.Tumble,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalDark provides dark, LocalWear provides wear) {
        MaterialExpressiveTheme(
            colorScheme = scheme(dark),
            motionScheme = MotionScheme.expressive(),
            shapes = Shapes(
                small = RoundedCornerShape(14.dp),
                medium = RoundedCornerShape(22.dp),
                large = RoundedCornerShape(32.dp),
                extraLarge = RoundedCornerShape(44.dp),
            ),
            typography = ShoreType,
            content = content,
        )
    }
}

private fun scheme(dark: Boolean): ColorScheme =
    if (dark) {
        darkColorScheme(
            primary = Color(0xFF7CEBCB), onPrimary = Color(0xFF00382B),
            primaryContainer = Color(0xFF005140), onPrimaryContainer = Color(0xFFE7FBF4),
            secondary = Color(0xFF8AD8EF), onSecondary = Color(0xFF003642),
            secondaryContainer = Color(0xFF004E5F), onSecondaryContainer = Color(0xFFF3F6FF),
            tertiary = Color(0xFFFFB95F), onTertiary = Color(0xFF462A00),
            tertiaryContainer = Color(0xFF653E00), onTertiaryContainer = Color(0xFFFFF3E4),
            background = Color(0xFF101A1C), onBackground = Color(0xFFEDE9DC),
            surface = Color(0xFF0A2A33), onSurface = Color(0xFFEDE9DC),
            surfaceVariant = Color(0xFF1B3F46), onSurfaceVariant = Color(0xFFC0D8D6),
            outline = Color(0xFF7FA3A3), outlineVariant = Color(0xFF2C5157),
            error = Color(0xFFFFB2BA), onError = Color(0xFF5F1121),
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF00654F), onPrimary = Color.White,
            primaryContainer = Color(0xFF9FF3DA), onPrimaryContainer = Color(0xFF06261E),
            secondary = Color(0xFF00607A), onSecondary = Color.White,
            secondaryContainer = Color(0xFFB8ECFB), onSecondaryContainer = Color(0xFF071428),
            tertiary = Color(0xFF7C4A00), onTertiary = Color.White,
            tertiaryContainer = Color(0xFFFFDDB2), onTertiaryContainer = Color(0xFF2A1404),
            background = Color(0xFFF6F1E6), onBackground = Color(0xFF3A2E22),
            surface = Color(0xFFF4FBF8), onSurface = Color(0xFF3A2E22),
            surfaceVariant = Color(0xFFD9ECE7), onSurfaceVariant = Color(0xFF26443E),
            outline = Color(0xFF55736D), outlineVariant = Color(0xFFB4CEC8),
            error = Color(0xFF9B1C35), onError = Color.White,
        )
    }

/** Google Sans Flex with its ROND axis turned up, so the letters are as worn as the glass. */
@OptIn(ExperimentalTextApi::class)
private fun rounded(width: Float) = FontFamily(
    listOf(400, 500, 600, 700, 800, 900).map {
        Font(
            R.font.google_sans_flex, FontWeight(it),
            variationSettings = FontVariation.Settings(
                FontVariation.weight(it), FontVariation.width(width), FontVariation.Setting("ROND", 100f),
            ),
        )
    },
)

private val Text = rounded(100f)
private val Wide = rounded(112f)

/** Material's scale. Emphasized display styles are wide and heavy, for the one big thing on a screen. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val ShoreType = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = Text),
        displayMedium = displayMedium.copy(fontFamily = Text),
        displaySmall = displaySmall.copy(fontFamily = Text),
        headlineLarge = headlineLarge.copy(fontFamily = Text),
        headlineMedium = headlineMedium.copy(fontFamily = Text),
        headlineSmall = headlineSmall.copy(fontFamily = Text),
        titleLarge = titleLarge.copy(fontFamily = Text),
        titleMedium = titleMedium.copy(fontFamily = Text),
        titleSmall = titleSmall.copy(fontFamily = Text),
        bodyLarge = bodyLarge.copy(fontFamily = Text),
        bodyMedium = bodyMedium.copy(fontFamily = Text),
        bodySmall = bodySmall.copy(fontFamily = Text),
        labelLarge = labelLarge.copy(fontFamily = Text),
        labelMedium = labelMedium.copy(fontFamily = Text),
        labelSmall = labelSmall.copy(fontFamily = Text),
        displayLargeEmphasized = displayLargeEmphasized.copy(fontFamily = Wide, fontWeight = FontWeight.Black, fontSize = 96.sp, lineHeight = 92.sp, letterSpacing = (-0.04).em),
        displayMediumEmphasized = displayMediumEmphasized.copy(fontFamily = Wide, fontWeight = FontWeight.Black, fontSize = 57.sp, lineHeight = 56.sp, letterSpacing = (-0.03).em),
        displaySmallEmphasized = displaySmallEmphasized.copy(fontFamily = Wide, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.02).em),
        headlineLargeEmphasized = headlineLargeEmphasized.copy(fontFamily = Wide, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.015).em),
        headlineMediumEmphasized = headlineMediumEmphasized.copy(fontFamily = Wide, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.015).em),
        headlineSmallEmphasized = headlineSmallEmphasized.copy(fontFamily = Wide, fontWeight = FontWeight.ExtraBold),
        titleLargeEmphasized = titleLargeEmphasized.copy(fontFamily = Text, fontWeight = FontWeight.Bold),
        titleMediumEmphasized = titleMediumEmphasized.copy(fontFamily = Text, fontWeight = FontWeight.Bold),
        titleSmallEmphasized = titleSmallEmphasized.copy(fontFamily = Text, fontWeight = FontWeight.Bold),
        bodyLargeEmphasized = bodyLargeEmphasized.copy(fontFamily = Text, fontWeight = FontWeight.Bold),
        bodyMediumEmphasized = bodyMediumEmphasized.copy(fontFamily = Text, fontWeight = FontWeight.Bold),
        bodySmallEmphasized = bodySmallEmphasized.copy(fontFamily = Text, fontWeight = FontWeight.Bold),
        labelLargeEmphasized = labelLargeEmphasized.copy(fontFamily = Text, fontWeight = FontWeight.Bold),
        labelMediumEmphasized = labelMediumEmphasized.copy(fontFamily = Text, fontWeight = FontWeight.Bold),
        labelSmallEmphasized = labelSmallEmphasized.copy(fontFamily = Text, fontWeight = FontWeight.Bold),
    )
}
