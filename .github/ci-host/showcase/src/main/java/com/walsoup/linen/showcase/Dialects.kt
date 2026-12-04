package com.walsoup.linen.showcase

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.walsoup.linen.LinenColorScheme
import com.walsoup.linen.LinenDialect
import com.walsoup.linen.LinenShapes
import com.walsoup.linen.linenTypography

/**
 * Showcase-only reference dialects. They are not in the library, and a host app
 * must not copy one of them as its skin.
 */

private fun scheme(
    ground: Long,
    surface: Long,
    surfaceMuted: Long,
    hairline: Long,
    ink: Long,
    inkMuted: Long,
    inkSubtle: Long,
    accent: Long,
    onAccent: Long,
    accentMuted: Long,
    accentContainer: Long,
    danger: Long,
    onDanger: Long,
    positive: Long,
    onPositive: Long,
    scrim: Long,
    isDark: Boolean,
) = LinenColorScheme(
    ground = Color(ground),
    surface = Color(surface),
    surfaceMuted = Color(surfaceMuted),
    hairline = Color(hairline),
    ink = Color(ink),
    inkMuted = Color(inkMuted),
    inkSubtle = Color(inkSubtle),
    accent = Color(accent),
    onAccent = Color(onAccent),
    accentMuted = Color(accentMuted),
    accentContainer = Color(accentContainer),
    danger = Color(danger),
    onDanger = Color(onDanger),
    positive = Color(positive),
    onPositive = Color(onPositive),
    scrim = Color(scrim),
    isDark = isDark,
)

internal val BotanicalDialect = LinenDialect(
    lightColors = scheme(
        ground = 0xFFFAF9F6, surface = 0xFFFFFFFF, surfaceMuted = 0xFFF1F5F2, hairline = 0xFFE0E6E2,
        ink = 0xFF1F2421, inkMuted = 0xFF526058, inkSubtle = 0xFF8A9A90,
        accent = 0xFF2D6A4F, onAccent = 0xFFFFFFFF, accentMuted = 0xFF3E7A62, accentContainer = 0xFFE8F1EC,
        danger = 0xFFD47255, onDanger = 0xFFFFFFFF, positive = 0xFF1F7A4D, onPositive = 0xFFFFFFFF,
        scrim = 0x611F2421, isDark = false,
    ),
    darkColors = scheme(
        ground = 0xFF121513, surface = 0xFF1A1E1B, surfaceMuted = 0xFF1D2520, hairline = 0xFF2A322D,
        ink = 0xFFE8ECE9, inkMuted = 0xFFA3B0A8, inkSubtle = 0xFF6F7D75,
        accent = 0xFF7DBB9B, onAccent = 0xFF0F1A14, accentMuted = 0xFF9FCBB4, accentContainer = 0xFF22302A,
        danger = 0xFFE08A6E, onDanger = 0xFF2A1410, positive = 0xFF8FCBAA, onPositive = 0xFF0F1A14,
        scrim = 0x80000000, isDark = true,
    ),
    typography = linenTypography(),
)

/** Warm paper, vermilion for both accent and danger, green only for positive. */
internal val HankoDialect = LinenDialect(
    lightColors = scheme(
        ground = 0xFFF3EEE3, surface = 0xFFFFFFFF, surfaceMuted = 0xFFF6EDE3, hairline = 0xFFDDD5C5,
        ink = 0xFF16140F, inkMuted = 0xFF6B6558, inkSubtle = 0xFF8A8171,
        accent = 0xFFC8322B, onAccent = 0xFFF3EEE3, accentMuted = 0xFFA33A34, accentContainer = 0xFFF8E6E3,
        danger = 0xFFC8322B, onDanger = 0xFFF3EEE3, positive = 0xFF1B7A45, onPositive = 0xFFF3EEE3,
        scrim = 0x6116140F, isDark = false,
    ),
    darkColors = scheme(
        ground = 0xFF16140F, surface = 0xFF1E1B15, surfaceMuted = 0xFF2A2420, hairline = 0xFF3A332A,
        ink = 0xFFF3EEE3, inkMuted = 0xFFC4B6A4, inkSubtle = 0xFF8A7D6C,
        accent = 0xFFE0564C, onAccent = 0xFF1A100E, accentMuted = 0xFFE8A097, accentContainer = 0xFF3A221F,
        danger = 0xFFE0564C, onDanger = 0xFF1A100E, positive = 0xFF8ED0A6, onPositive = 0xFF102418,
        scrim = 0x8C000000, isDark = true,
    ),
    typography = linenTypography(displayWeight = FontWeight.ExtraBold),
    shapes = LinenShapes(small = 6.dp, medium = 14.dp, large = 20.dp, pill = 24.dp),
)

/**
 * Cool instrument neutrals. Accent is cobalt. Positive is the live green.
 * Danger is coral. Amber is not a separate role.
 */
internal val GraphiteDialect = LinenDialect(
    lightColors = scheme(
        ground = 0xFFF2F3F5, surface = 0xFFFFFFFF, surfaceMuted = 0xFFE6EBF1, hairline = 0xFFD5DDE4,
        ink = 0xFF14181D, inkMuted = 0xFF4B5866, inkSubtle = 0xFF68727D,
        accent = 0xFF1F4FBF, onAccent = 0xFFFFFFFF, accentMuted = 0xFF3D6AD4, accentContainer = 0xFFE5EDF9,
        danger = 0xFFB3261E, onDanger = 0xFFFFFFFF, positive = 0xFF1E7A4C, onPositive = 0xFFF4FBF7,
        scrim = 0x6614181D, isDark = false,
    ),
    darkColors = scheme(
        ground = 0xFF0E0F12, surface = 0xFF16181C, surfaceMuted = 0xFF1E2228, hairline = 0xFF2C323A,
        ink = 0xFFECEFF1, inkMuted = 0xFF9AA3AD, inkSubtle = 0xFF6E7680,
        accent = 0xFF9DB7FF, onAccent = 0xFF0E1524, accentMuted = 0xFF7EA0F0, accentContainer = 0xFF1C2740,
        danger = 0xFFF0A8A4, onDanger = 0xFF2A1212, positive = 0xFF34D399, onPositive = 0xFF06281A,
        scrim = 0x8C000000, isDark = true,
    ),
    typography = linenTypography(),
    shapes = LinenShapes(small = 4.dp, medium = 8.dp, large = 16.dp, pill = 8.dp),
)

/** Warm sand and brass. Display voice is the system serif. Quiet tool, not a paper clone of Hanko. */
internal val OchreDialect = LinenDialect(
    lightColors = scheme(
        ground = 0xFFF6F1E7, surface = 0xFFFFFCF7, surfaceMuted = 0xFFEFE6D6, hairline = 0xFFE0D3BE,
        ink = 0xFF2A241C, inkMuted = 0xFF6B5E4E, inkSubtle = 0xFF8F8272,
        accent = 0xFF6E4E28, onAccent = 0xFFFBF6EE, accentMuted = 0xFF8A6232, accentContainer = 0xFFF3E6D2,
        danger = 0xFF8E2F2A, onDanger = 0xFFFBF6EE, positive = 0xFF2F6A45, onPositive = 0xFFF6F1E7,
        scrim = 0x612A241C, isDark = false,
    ),
    darkColors = scheme(
        ground = 0xFF1A1612, surface = 0xFF242019, surfaceMuted = 0xFF2E2820, hairline = 0xFF3F362C,
        ink = 0xFFF3EBDF, inkMuted = 0xFFC4B6A4, inkSubtle = 0xFF8A7D6C,
        accent = 0xFFE0B15A, onAccent = 0xFF1A140C, accentMuted = 0xFFC4924A, accentContainer = 0xFF3A2E1C,
        danger = 0xFFE08A78, onDanger = 0xFF2A1410, positive = 0xFFA8C9A4, onPositive = 0xFF142016,
        scrim = 0x8C000000, isDark = true,
    ),
    typography = linenTypography(displayFamily = FontFamily.Serif),
    shapes = LinenShapes(small = 8.dp, medium = 16.dp, large = 22.dp, pill = 20.dp),
)

internal val ShowcaseDialects = listOf(
    "botanical" to BotanicalDialect,
    "hanko" to HankoDialect,
    "graphite" to GraphiteDialect,
    "ochre" to OchreDialect,
)
