package com.material.shore.sample

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureRoboImage
import com.material.shore.ShoreTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class, qualifiers = "en-rMA-w412dp-h915dp-320dpi")
class ScreenshotTest(private val dark: Boolean) {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
    private val mode = if (dark) "night" else "day"

    private fun shoot(name: String, tab: Int, act: () -> Unit = {}) {
        rule.mainClock.autoAdvance = false
        rule.setContent { ShoreTheme(dark) { App(tab) } }
        rule.mainClock.advanceTimeByFrame()
        rule.mainClock.advanceTimeBy(1200, ignoreFrameDuration = true)
        act()
        repeat(3) { rule.mainClock.advanceTimeByFrame() }
        rule.mainClock.advanceTimeBy(1500, ignoreFrameDuration = true)
        rule.mainClock.advanceTimeByFrame()
        rule.onRoot().captureRoboImage("../docs/screenshots/$name-$mode.png")
    }

    @Test fun tides() = shoot("tides", 0) { rule.onNodeWithContentDescription("Add").performClick() }
    @Test fun controls() = shoot("controls", 1)
    @Test fun shapes() = shoot("shapes", 2)

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "dark={0}")
        fun modes() = listOf(false, true)
    }
}
