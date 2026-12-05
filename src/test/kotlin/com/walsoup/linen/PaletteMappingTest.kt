package com.walsoup.linen

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.walsoup.linen.overlay.accentPressed
import com.walsoup.linen.overlay.toOverlayPalette
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class PaletteMappingTest {
    @Test
    fun toMaterialCopiesEveryRole() {
        listOf(false, true).forEach { dark ->
            val colors = scheme(isDark = dark)
            val material = colors.toMaterial()
            assertEquals(colors.accent, material.primary)
            assertEquals(colors.onAccent, material.onPrimary)
            assertEquals(colors.accentContainer, material.primaryContainer)
            assertEquals(colors.accent, material.onPrimaryContainer)
            assertEquals(colors.accent, material.secondary)
            assertEquals(colors.onAccent, material.onSecondary)
            assertEquals(colors.accentContainer, material.secondaryContainer)
            assertEquals(colors.accent, material.onSecondaryContainer)
            assertEquals(colors.positive, material.tertiary)
            assertEquals(colors.onPositive, material.onTertiary)
            assertEquals(colors.surfaceMuted, material.tertiaryContainer)
            assertEquals(colors.positive, material.onTertiaryContainer)
            assertEquals(colors.ground, material.background)
            assertEquals(colors.ink, material.onBackground)
            assertEquals(colors.ground, material.surface)
            assertEquals(colors.ink, material.onSurface)
            assertEquals(colors.surfaceMuted, material.surfaceVariant)
            assertEquals(colors.inkMuted, material.onSurfaceVariant)
            assertEquals(colors.surface, material.surfaceContainer)
            assertEquals(colors.surface, material.surfaceContainerHigh)
            assertEquals(colors.surfaceMuted, material.surfaceContainerHighest)
            assertEquals(colors.surface, material.surfaceContainerLow)
            assertEquals(colors.ground, material.surfaceContainerLowest)
            assertEquals(colors.ink, material.inverseSurface)
            assertEquals(colors.ground, material.inverseOnSurface)
            assertEquals(colors.accent, material.inversePrimary)
            assertEquals(colors.hairline, material.outline)
            assertEquals(colors.hairline, material.outlineVariant)
            assertEquals(colors.danger, material.error)
            assertEquals(colors.onDanger, material.onError)
            assertEquals(colors.surfaceMuted, material.errorContainer)
            assertEquals(colors.danger, material.onErrorContainer)
            assertEquals(colors.scrim, material.scrim)
        }
    }

    @Test
    fun toMaterialUsesIsDarkToChooseTheBaseScheme() {
        val light = scheme(isDark = false).toMaterial()
        val dark = scheme(isDark = true).toMaterial()
        val baseLight = lightColorScheme()
        val baseDark = darkColorScheme()
        val witnesses = listOf(
            Quad("surfaceBright", baseLight.surfaceBright, baseDark.surfaceBright, light.surfaceBright, dark.surfaceBright),
            Quad("surfaceDim", baseLight.surfaceDim, baseDark.surfaceDim, light.surfaceDim, dark.surfaceDim),
            Quad("surfaceTint", baseLight.surfaceTint, baseDark.surfaceTint, light.surfaceTint, dark.surfaceTint),
        )
        val witness = witnesses.firstOrNull { it.baseLight != it.baseDark }
            ?: error("lightColorScheme and darkColorScheme agree on surfaceBright, surfaceDim, and surfaceTint")
        assertEquals(witness.baseLight, witness.mappedLight, witness.name)
        assertEquals(witness.baseDark, witness.mappedDark, witness.name)
        assertNotEquals(witness.mappedLight, witness.mappedDark, witness.name)
    }

    @Test
    fun overlayPaletteReadsIsDarkFromEachScheme() {
        val lightSlot = scheme(isDark = true)
        val darkSlot = scheme(isDark = false).copy(accent = Color(0xFF123456))
        val palettes = LinenDialect(
            lightColors = lightSlot,
            darkColors = darkSlot,
            typography = linenTypography(),
        ).toOverlayPalette()

        assertTrue(palettes.light.isDark)
        assertFalse(palettes.dark.isDark)
        assertEquals(lightSlot.ground.toArgb(), palettes.light.ground)
        assertEquals(lightSlot.ink.toArgb(), palettes.light.ink)
        assertEquals(lightSlot.danger.toArgb(), palettes.light.danger)
        assertEquals(lightSlot.positive.toArgb(), palettes.light.positive)
        assertEquals(lightSlot.scrim.toArgb(), palettes.light.scrim)
        assertEquals(darkSlot.accent.toArgb(), palettes.dark.accent)
        assertEquals(lightSlot.accent.accentPressed().toArgb(), palettes.light.accentPressed)
        assertEquals(darkSlot.accent.accentPressed().toArgb(), palettes.dark.accentPressed)
        assertEquals(24f, palettes.light.screenMarginDp)
        assertEquals(1f, palettes.light.hairlineDp)
        assertEquals(44f, palettes.light.touchTargetDp)
        assertEquals(15f, palettes.dark.bodySp)
        assertEquals(13f, palettes.dark.monoSp)
    }

    @Test
    fun accentPressedDarkensByAFixedScale() {
        val accent = Color(red = 1f, green = 0f, blue = 0f, alpha = 1f)
        val pressed = accent.accentPressed()
        val again = accent.accentPressed()
        assertEquals(pressed, again)
        assertEquals(pressed.toArgb(), again.toArgb())
        // 0.82 * 255 rounds to byte 209. Color stores that byte, so the channel reads back as 209/255.
        val expected = (255 shl 24) or (209 shl 16)
        assertEquals(expected, pressed.toArgb())
    }
}

private data class Quad(
    val name: String,
    val baseLight: Color,
    val baseDark: Color,
    val mappedLight: Color,
    val mappedDark: Color,
)

private fun scheme(isDark: Boolean) = LinenColorScheme(
    ground = Color(0xFF111111),
    surface = Color(0xFF222222),
    surfaceMuted = Color(0xFF333333),
    hairline = Color(0xFF444444),
    ink = Color(0xFF555555),
    inkMuted = Color(0xFF666666),
    inkSubtle = Color(0xFF777777),
    accent = Color(0xFF888888),
    onAccent = Color(0xFF999999),
    accentMuted = Color(0xFFAAAAAA),
    accentContainer = Color(0xFFBBBBBB),
    danger = Color(0xFFCCCCCC),
    onDanger = Color(0xFFDDDDDD),
    positive = Color(0xFFEEEEEE),
    onPositive = Color(0xFFABCDEF),
    scrim = Color(0x80FEDCBA),
    isDark = isDark,
)
