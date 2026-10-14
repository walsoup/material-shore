package com.walsoup.linen.showcase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.walsoup.linen.Linen
import com.walsoup.linen.LinenTheme
import com.walsoup.linen.PageHeader
import com.walsoup.linen.ScreenMargin
import com.walsoup.linen.SettingLine
import com.walsoup.linen.examples.ControlsExample
import com.walsoup.linen.examples.ListScreenExample
import com.walsoup.linen.examples.ReviewSheetExample
import com.walsoup.linen.examples.SettingsScreenExample

private val screens = listOf(
    Triple("list", "List screen", "Header, grouped rows, record dock, tabs"),
    Triple("settings", "Settings", "Switch rows, value rows, pills"),
    Triple("review", "Review sheet", "Mono timer, waveform, actions"),
    Triple("controls", "Controls", "Every button style, empty state"),
)

/** Browses the Linen examples. `-e screen <id>` opens one directly (used for CI screenshots). */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initial = intent.getStringExtra("screen")
        setContent {
            LinenTheme {
                var screen by rememberSaveable { mutableStateOf(initial?.takeIf { id -> screens.any { it.first == id } }) }
                BackHandler(enabled = screen != null) { screen = null }
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Linen.colors.bg)
                        .then(if (screen == "review") Modifier.statusBarsPadding() else Modifier.systemBarsPadding())
                ) {
                    when (screen) {
                        "list" -> ListScreenExample()
                        "settings" -> SettingsScreenExample()
                        "review" -> ReviewSheetExample()
                        "controls" -> ControlsExample()
                        else -> Catalog(onOpen = { screen = it })
                    }
                }
            }
        }
    }
}

@Composable
private fun Catalog(onOpen: (String) -> Unit) {
    Column(Modifier.padding(horizontal = ScreenMargin)) {
        PageHeader(overline = "Design system", title = "Linen", lede = "Reference screens built only from Linen components.")
        screens.forEachIndexed { i, (id, title, subtitle) ->
            SettingLine(label = title, subtitle = subtitle, showHairline = i < screens.lastIndex, onClick = { onOpen(id) })
        }
    }
}
