@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package com.seaglass.shore.sample

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.seaglass.shore.GlassButton
import com.seaglass.shore.GlassButtonGroup
import com.seaglass.shore.GlassCard
import com.seaglass.shore.GlassColor
import com.seaglass.shore.GlassCut
import com.seaglass.shore.GlassFabMenu
import com.seaglass.shore.GlassIconButton
import com.seaglass.shore.GlassListItem
import com.seaglass.shore.GlassLoader
import com.seaglass.shore.GlassMenuItem
import com.seaglass.shore.GlassNavBar
import com.seaglass.shore.GlassNavItem
import com.seaglass.shore.GlassShape
import com.seaglass.shore.GlassSize
import com.seaglass.shore.GlassSlider
import com.seaglass.shore.GlassSplitButton
import com.seaglass.shore.GlassStage
import com.seaglass.shore.GlassSwitch
import com.seaglass.shore.GlassToolbar
import com.seaglass.shore.Shore
import com.seaglass.shore.rememberGlassMorph
import com.seaglass.shore.seaGlass

/** The site's beach photo, and its night grade. */
@Composable
fun BoxScope.Beach() {
    val night = Shore.isDark
    Image(
        painterResource(R.drawable.beach), null, Modifier.matchParentSize(), contentScale = ContentScale.Crop,
        colorFilter = if (night) ColorFilter.colorMatrix(ColorMatrix().apply { setToScale(0.36f, 0.41f, 0.51f, 1f) }) else null,
    )
}

@Composable
fun App(start: Int = 0) {
    var tab by remember { mutableIntStateOf(start) }
    var menu by remember { mutableStateOf(false) }
    GlassStage({ Beach() }, Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().safeDrawingPadding()) {
            when (tab) {
                0 -> Tides()
                1 -> Controls()
                else -> Shapes()
            }
            Column(
                Modifier.align(Alignment.BottomCenter).padding(16.dp),
                horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (tab == 0) {
                    GlassFabMenu(
                        Icons.Plus, "Add", expanded = menu, onExpand = { menu = it },
                        items = listOf(
                            GlassMenuItem("Photo", Icons.Camera) { menu = false },
                            GlassMenuItem("Beach", Icons.Pin) { menu = false },
                        ),
                    )
                }
                GlassNavBar(
                    listOf(GlassNavItem("Tides", Icons.Wave), GlassNavItem("Controls", Icons.Sun), GlassNavItem("Shapes", Icons.Heart)),
                    tab, { tab = it },
                )
            }
        }
    }
}

@Composable
private fun Tides() {
    var day by remember { mutableIntStateOf(0) }
    var alert by remember { mutableStateOf(true) }
    val type = MaterialTheme.typography
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 190.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        GlassCard(Modifier.fillMaxWidth(), GlassColor.Seafoam, GlassShape(48.dp), GlassCut.Shard, PaddingValues(26.dp)) {
            Text("Low tide", style = type.titleLargeEmphasized)
            Text("4:52", style = type.displayLargeEmphasized)
            Text("The rock pools are open until about six. Bring shoes you don’t mind getting wet.", style = type.bodyLarge)
        }
        GlassButtonGroup(listOf("Today", "Tomorrow", "Week"), day, { day = it })
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Fact(Modifier.weight(1f), GlassColor.Cobalt, Icons.Wind, "14 km/h", "Wind from the west")
            Fact(Modifier.weight(1f), GlassColor.Rose, Icons.Drop, "19°", "Water, warm enough")
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            GlassListItem(0, 3, "Remind me", supporting = "An hour before low tide", onClick = { alert = !alert }, leading = { Icon(Icons.Bell, null) }, trailing = { GlassSwitch(alert, { alert = it }) })
            GlassListItem(1, 3, "High tide", supporting = "11:08, 3.1 m", leading = { Icon(Icons.Wave, null) })
            GlassListItem(2, 3, "Sunset", supporting = "17:29", leading = { Icon(Icons.Sun, null) })
        }
    }
}

@Composable
private fun Fact(modifier: Modifier, color: GlassColor, icon: ImageVector, value: String, label: String) {
    GlassCard(modifier, color, GlassShape(32.dp)) {
        Icon(icon, null, Modifier.size(28.dp))
        Spacer(Modifier.height(20.dp))
        Text(value, style = MaterialTheme.typography.headlineMediumEmphasized)
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun Controls() {
    var liked by remember { mutableStateOf(true) }
    var more by remember { mutableStateOf(false) }
    var a by remember { mutableStateOf(true) }
    var b by remember { mutableStateOf(false) }
    var x by remember { mutableFloatStateOf(0.62f) }
    var y by remember { mutableFloatStateOf(0.35f) }
    var pick by remember { mutableIntStateOf(1) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        GlassButton("Dive in", {}, Modifier.fillMaxWidth(), GlassColor.Seafoam, GlassSize.ExtraLarge, Icons.Wave)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassButton("Save", {}, color = GlassColor.Amber, size = GlassSize.Large)
            GlassIconButton(Icons.Heart, "Like", { liked = !liked }, color = GlassColor.Ember, size = GlassSize.Large, checked = liked)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassSplitButton("Share", {}, Icons.Down, "More ways to share", more, { more = it }, color = GlassColor.Lavender, icon = Icons.Share)
            GlassButton("Square", {}, color = GlassColor.Citrine, checked = true)
        }
        GlassButtonGroup(listOf("Shore", "Tumble", "Beached"), pick, { pick = it }, color = GlassColor.Rose)
        GlassSlider(x, { x = it }, color = GlassColor.Cobalt, trackHeight = 56.dp, icon = Icons.Sun)
        GlassSlider(y, { y = it }, color = GlassColor.Seafoam, trackHeight = 24.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassSwitch(a, { a = it })
            GlassSwitch(b, { b = it })
            GlassLoader(color = GlassColor.Ember, size = 56.dp)
            GlassButton("Small", {}, color = GlassColor.Kelp, size = GlassSize.Small)
            GlassButton("Off", {}, size = GlassSize.Small, enabled = false)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassToolbar {
                GlassIconButton(Icons.Camera, "Photo", {}, color = GlassColor.Cobalt, size = GlassSize.Small)
                IconButton({}) { Icon(Icons.Pin, "Place") }
                IconButton({}) { Icon(Icons.Bell, "Remind") }
                IconButton({}) { Icon(Icons.Share, "Share") }
            }
            GlassIconButton(Icons.Plus, "Add", {}, color = GlassColor.Amber)
        }
    }
}

@Composable
private fun Shapes() {
    val pieces = listOf(
        MaterialShapes.Cookie9Sided to GlassColor.Seafoam, MaterialShapes.Sunny to GlassColor.Amber, MaterialShapes.Clover4Leaf to GlassColor.Kelp,
        MaterialShapes.Gem to GlassColor.Cobalt, MaterialShapes.Flower to GlassColor.Rose, MaterialShapes.Cookie4Sided to GlassColor.Lavender,
        MaterialShapes.SoftBurst to GlassColor.Ember, MaterialShapes.Puffy to GlassColor.Milk, MaterialShapes.Cookie12Sided to GlassColor.Citrine,
        MaterialShapes.Pentagon to GlassColor.Seafoam, MaterialShapes.Clover8Leaf to GlassColor.Obsidian, MaterialShapes.Slanted to GlassColor.Amber,
    )
    FlowRow(
        Modifier.padding(20.dp), maxItemsInEachRow = 3,
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        pieces.forEach { (shape, color) ->
            val morph = rememberGlassMorph(shape)
            Box(Modifier.size(114.dp).seaGlass({ color }, GlassCut.Pebble) { morph.at(0f) })
        }
    }
}
