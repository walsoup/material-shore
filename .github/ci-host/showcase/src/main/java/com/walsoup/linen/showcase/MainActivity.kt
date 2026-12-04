package com.walsoup.linen.showcase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.walsoup.linen.GroupLabel
import com.walsoup.linen.Linen
import com.walsoup.linen.LinenTheme
import com.walsoup.linen.PageHeader
import com.walsoup.linen.ScreenMargin
import com.walsoup.linen.SegmentedControl
import com.walsoup.linen.SettingLine
import com.walsoup.linen.examples.ColorsExample
import com.walsoup.linen.examples.ConfirmDialogExample
import com.walsoup.linen.examples.ControlsExample
import com.walsoup.linen.examples.ControlsSheetLabScreen
import com.walsoup.linen.examples.ControlHubScreen
import com.walsoup.linen.examples.EditorExample
import com.walsoup.linen.examples.ListScreenExample
import com.walsoup.linen.examples.LiveRecordingExample
import com.walsoup.linen.examples.NoteDetailExample
import com.walsoup.linen.examples.OnboardingExample
import com.walsoup.linen.examples.PickerSheetExample
import com.walsoup.linen.examples.ResourceManagerScreen
import com.walsoup.linen.examples.ReviewSheetExample
import com.walsoup.linen.examples.SearchExample
import com.walsoup.linen.examples.SettingsScreenExample
import com.walsoup.linen.examples.SnackbarExample
import com.walsoup.linen.examples.TelemetryDashboardScreen
import com.walsoup.linen.examples.TypeExample

private class Screen(
    val id: String,
    val group: String,
    val title: String,
    val subtitle: String,
    val dialect: String,
    val edgeToEdgeBottom: Boolean = false,
    val content: @Composable () -> Unit,
)

private val screens = listOf(
    Screen("list", "Screens", "List", "Header, rows, thumb action, tabs", "botanical") { ListScreenExample() },
    Screen("detail", "Screens", "Detail", "Back bar, callout, spec table", "hanko") { NoteDetailExample() },
    Screen("settings", "Screens", "Settings", "Segments, pills, switches", "graphite") { SettingsScreenExample() },
    Screen("search", "Screens", "Search", "Field, pill strip, results", "ochre") { SearchExample() },
    Screen("editor", "Screens", "Editor", "Fields and a thumb-zone save", "botanical") { EditorExample() },
    Screen("onboarding", "Screens", "Onboarding", "Numbered steps, one next action", "hanko") { OnboardingExample() },
    Screen("live", "Audio pack", "Live recording", "Optional .audio study", "botanical") { LiveRecordingExample() },
    Screen("review", "Audio pack", "Review sheet", "Optional .audio study", "botanical", edgeToEdgeBottom = true) { ReviewSheetExample() },
    Screen("dialog", "Screens", "Confirm dialog", "Destructive confirmation", "graphite") { ConfirmDialogExample() },
    Screen("sheet", "Screens", "Picker sheet", "LinenSheet, switches, done", "ochre", edgeToEdgeBottom = true) { PickerSheetExample() },
    Screen("snackbar", "Screens", "Snackbar", "Confirmation with undo", "hanko") { SnackbarExample() },
    Screen("compare", "Studies", "Dialect comparison", "One stack, four dialects", "botanical") { DialectComparisonScreen() },
    Screen("telemetry", "Studies", "Telemetry", "Header, metrics, log", "graphite") { TelemetryDashboardScreen() },
    Screen("hub", "Studies", "Control hub", "Hero, tiles, pills, rows", "hanko") { ControlHubScreen() },
    Screen("resources", "Studies", "Resources", "Filter, fetch, remove", "ochre") { ResourceManagerScreen() },
    Screen("lab", "Studies", "Controls lab", "Sheet, slider, chips, cards", "botanical", edgeToEdgeBottom = true) { ControlsSheetLabScreen() },
    Screen("controls", "Tokens", "Controls", "Button styles and empty state", "ochre") { ControlsExample() },
    Screen("colors", "Tokens", "Colors", "Roles in the active dialect", "botanical") { ColorsExample() },
    Screen("type", "Tokens", "Type", "Scale of the active dialect", "graphite") { TypeExample() },
)

private val dialectIds = listOf("botanical", "hanko", "graphite", "ochre")
private val dialectLabels = listOf("Botanical", "Hanko", "Graphite", "Ochre")

/** Browses Linen studies. `-e screen <id> -e dialect <id> -e capture 1` is the CI path. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialScreen = intent.getStringExtra("screen")?.takeIf { id -> screens.any { it.id == id } }
        val initialDialect = intent.getStringExtra("dialect")?.takeIf { it in dialectIds }
        val capture = intent.getStringExtra("capture") == "1"
        setContent {
            var screenId by rememberSaveable { mutableStateOf(initialScreen) }
            var dialectId by rememberSaveable {
                mutableStateOf(initialDialect ?: screens.firstOrNull { it.id == initialScreen }?.dialect ?: "botanical")
            }
            var dialectTouched by rememberSaveable { mutableStateOf(initialDialect != null) }
            val screen = screens.firstOrNull { it.id == screenId }
            val dialect = ShowcaseDialects.first { it.first == dialectId }.second
            BackHandler(enabled = screen != null && initialScreen == null) { screenId = null }
            LinenTheme(dialect = dialect) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Linen.colors.ground)
                        .then(
                            if (screen?.edgeToEdgeBottom == true) Modifier.statusBarsPadding()
                            else Modifier.systemBarsPadding(),
                        ),
                ) {
                    Column(Modifier.fillMaxSize()) {
                        if (!capture || screen == null) {
                            DialectSwitcher(
                                selected = dialectId,
                                onSelect = {
                                    dialectTouched = true
                                    dialectId = it
                                },
                            )
                        }
                        Box(Modifier.weight(1f)) {
                            if (screen != null) {
                                screen.content()
                            } else {
                                Catalog(onOpen = { id ->
                                    screenId = id
                                    if (!dialectTouched) {
                                        dialectId = screens.first { it.id == id }.dialect
                                    }
                                })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DialectSwitcher(selected: String, onSelect: (String) -> Unit) {
    SegmentedControl(
        options = dialectLabels,
        selectedIndex = dialectIds.indexOf(selected).coerceAtLeast(0),
        onSelect = { onSelect(dialectIds[it]) },
        modifier = Modifier.padding(horizontal = ScreenMargin, vertical = 8.dp),
    )
}

@Composable
private fun Catalog(onOpen: (String) -> Unit) {
    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ScreenMargin),
    ) {
        PageHeader(
            overline = "Family, not a skin",
            title = "Linen",
            lede = "Four reference dialects. None of them is your app.",
        )
        screens.groupBy { it.group }.forEach { (group, items) ->
            GroupLabel(group)
            items.forEachIndexed { i, s ->
                SettingLine(
                    label = s.title,
                    subtitle = "${s.subtitle} · ${s.dialect}",
                    showHairline = i < items.lastIndex,
                    onClick = { onOpen(s.id) },
                )
            }
        }
    }
}
