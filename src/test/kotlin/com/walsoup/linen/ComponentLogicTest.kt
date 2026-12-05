package com.walsoup.linen

import com.walsoup.linen.audio.formatClock
import com.walsoup.linen.audio.twoDigits
import com.walsoup.linen.tasks.resourceBarProgress
import com.walsoup.linen.tasks.resourceBarVisible
import com.walsoup.linen.telemetry.metricGridSpans
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ComponentLogicTest {
    @Test
    fun sliderClampsIntoTheRange() {
        val range = 0.25f..0.75f
        assertEquals(0.25f, sanitizeSliderValue(-1f, range))
        assertEquals(0.75f, sanitizeSliderValue(2f, range))
        assertEquals(0.5f, sanitizeSliderValue(0.5f, range))
        assertEquals(0.25f, sanitizeSliderValue(0.25f, range))
        assertEquals(0.75f, sanitizeSliderValue(0.75f, range))
    }

    @Test
    fun sliderUsesRangeStartForNonFiniteValues() {
        val range = 10f..20f
        assertEquals(10f, sanitizeSliderValue(Float.NaN, range))
        assertEquals(10f, sanitizeSliderValue(Float.POSITIVE_INFINITY, range))
        assertEquals(10f, sanitizeSliderValue(Float.NEGATIVE_INFINITY, range))
    }

    @Test
    fun clockFormatsTotalMinutesAndSeconds() {
        assertEquals("00:00", formatClock(0))
        assertEquals("00:00", formatClock(-1_500))
        assertEquals("00:01", formatClock(1_000))
        assertEquals("00:59", formatClock(59_999))
        assertEquals("01:00", formatClock(60_000))
        assertEquals("61:01", formatClock(3_661_000))
        assertEquals("03", 3L.twoDigits())
        assertEquals("12", 12L.twoDigits())
    }

    @Test
    fun metricGridSpansAShortFinalRow() {
        assertEquals(emptyList(), metricGridSpans(0, 2))
        assertEquals(emptyList(), metricGridSpans(-1, 2))
        assertEquals(listOf(listOf(1f, 1f), listOf(1f, 1f)), metricGridSpans(4, 2))
        assertEquals(listOf(listOf(1f, 1f), listOf(2f)), metricGridSpans(3, 2))
        assertEquals(listOf(listOf(1f, 1f, 1f), listOf(1f, 2f)), metricGridSpans(5, 3))
        assertEquals(listOf(listOf(3f)), metricGridSpans(1, 3))
        assertEquals(listOf(listOf(1f), listOf(1f)), metricGridSpans(2, 0))
    }

    @Test
    fun resourceBarShowsForDeterminateOrIndeterminateWork() {
        assertFalse(resourceBarVisible(showProgress = false, indeterminate = false))
        assertTrue(resourceBarVisible(showProgress = true, indeterminate = false))
        assertTrue(resourceBarVisible(showProgress = false, indeterminate = true))
        assertEquals(0.45f, resourceBarProgress(0.45f, indeterminate = false))
        assertEquals(0f, resourceBarProgress(-0.2f, indeterminate = false))
        assertEquals(1f, resourceBarProgress(1.4f, indeterminate = false))
        assertNull(resourceBarProgress(0.45f, indeterminate = true))
    }
}
