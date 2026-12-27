@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.seaglass.shore

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

/** Press wets the glass, hover and focus make it catch the light, and focus adds a ring of ink. */
@Composable
fun rememberGlassTouch(source: InteractionSource): GlassTouch {
    val pressed by source.collectIsPressedAsState()
    val hovered by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val wet = animateFloatAsState(if (pressed) 1f else 0f, effects, label = "wet")
    val lift = animateFloatAsState(if (hovered || focused || pressed) 1f else 0f, effects, label = "lift")
    val ring = animateFloatAsState(if (focused) 1f else 0f, effects, label = "ring")
    return remember { GlassTouch({ wet.value }, { lift.value }, { ring.value }) }
}

/** The five expressive button sizes. */
enum class GlassSize(
    internal val height: Dp,
    internal val side: Dp,
    internal val icon: Dp,
    internal val gap: Dp,
    internal val square: Dp,
    internal val pressed: Dp,
) {
    ExtraSmall(32.dp, 12.dp, 20.dp, 6.dp, 12.dp, 8.dp),
    Small(40.dp, 16.dp, 20.dp, 8.dp, 12.dp, 8.dp),
    Medium(56.dp, 24.dp, 24.dp, 8.dp, 16.dp, 12.dp),
    Large(96.dp, 48.dp, 32.dp, 12.dp, 28.dp, 16.dp),
    ExtraLarge(136.dp, 64.dp, 40.dp, 16.dp, 28.dp, 16.dp),
}

@Composable
private fun GlassSize.text() = when (this) {
    GlassSize.ExtraSmall, GlassSize.Small -> MaterialTheme.typography.labelLargeEmphasized
    GlassSize.Medium -> MaterialTheme.typography.titleMediumEmphasized
    GlassSize.Large -> MaterialTheme.typography.headlineMediumEmphasized
    GlassSize.ExtraLarge -> MaterialTheme.typography.displaySmallEmphasized
}

/** Round at rest, squeezed while pressed. A [checked] button stays square. Leave [checked] null unless it switches on and off. */
@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: GlassColor = GlassColor.Seafoam,
    size: GlassSize = GlassSize.Medium,
    icon: ImageVector? = null,
    checked: Boolean? = null,
    enabled: Boolean = true,
    cut: GlassCut = GlassCut.Control,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val pressed by interactionSource.collectIsPressedAsState()
    val corner = animateDpAsState(
        if (pressed) size.pressed else if (checked == true) size.square else size.height / 2,
        MaterialTheme.motionScheme.fastSpatialSpec(), label = "corner",
    )
    val glass = if (enabled) color.legible() else color.legible().disabled()
    Row(
        modifier
            .minimumInteractiveComponentSize()
            .height(size.height)
            .seaGlass({ glass }, cut, rememberGlassTouch(interactionSource)) { GlassShape(corner.value.coerceAtLeast(0.dp)) }
            .press(checked, interactionSource, enabled, onClick)
            .padding(horizontal = size.side),
        horizontalArrangement = Arrangement.spacedBy(size.gap, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val ink = glass.content.copy(alpha = if (enabled) 1f else 0.5f)
        if (icon != null) Icon(icon, null, Modifier.size(size.icon), tint = ink)
        Text(text, style = size.text(), color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** A button, or a toggle that says whether it is on. */
private fun Modifier.press(checked: Boolean?, source: MutableInteractionSource, enabled: Boolean, onClick: () -> Unit) =
    if (checked == null) {
        clickable(source, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
    } else {
        toggleable(checked, source, indication = null, enabled = enabled, role = Role.Checkbox) { onClick() }
    }

/** A circle that melts into a cookie while pressed or [checked]. Leave [checked] null unless it switches on and off. */
@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: GlassColor = GlassColor.Seafoam,
    size: GlassSize = GlassSize.Medium,
    checked: Boolean? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val pressed by interactionSource.collectIsPressedAsState()
    val on = animateFloatAsState(if (checked == true || pressed) 1f else 0f, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "melt")
    val morph = rememberGlassMorph(MaterialShapes.Circle, MaterialShapes.Cookie9Sided)
    val glass = color.legible()
    Box(
        modifier
            .minimumInteractiveComponentSize()
            .size(size.height)
            .seaGlass({ glass }, touch = rememberGlassTouch(interactionSource)) { morph.at(on.value, on.value * 40f) }
            .press(checked, interactionSource, true, onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, Modifier.size(size.icon), tint = glass.content) }
}

/** A main action with a second one behind the arrow. The arrow half rounds off while [expanded]. */
@Composable
fun GlassSplitButton(
    text: String,
    onClick: () -> Unit,
    arrow: ImageVector,
    arrowDescription: String,
    expanded: Boolean,
    onExpand: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    color: GlassColor = GlassColor.Seafoam,
    size: GlassSize = GlassSize.Medium,
    icon: ImageVector? = null,
) {
    val main = remember { MutableInteractionSource() }
    val more = remember { MutableInteractionSource() }
    val mainPressed by main.collectIsPressedAsState()
    val morePressed by more.collectIsPressedAsState()
    val spatial = MaterialTheme.motionScheme.fastSpatialSpec<Dp>()
    val round = size.height / 2
    val left = animateDpAsState(if (mainPressed) 14.dp else 5.dp, spatial, label = "left")
    val right = animateDpAsState(if (expanded) round else if (morePressed) 14.dp else 5.dp, spatial, label = "right")
    val spin = animateFloatAsState(if (expanded) 180f else 0f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "spin")
    val glass = color.legible()
    Row(modifier.height(size.height), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            Modifier.fillMaxHeight()
                .seaGlass({ glass }, touch = rememberGlassTouch(main)) { GlassShape(round, left.value, left.value, round) }
                .clickable(main, indication = null, role = Role.Button, onClick = onClick)
                .padding(start = size.side, end = size.side * 0.75f),
            horizontalArrangement = Arrangement.spacedBy(size.gap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) Icon(icon, null, Modifier.size(size.icon), tint = glass.content)
            Text(text, style = size.text(), color = glass.content, maxLines = 1)
        }
        Box(
            Modifier.fillMaxHeight().width(size.height)
                .seaGlass({ glass }, touch = rememberGlassTouch(more)) { GlassShape(right.value, round, round, right.value) }
                .toggleable(expanded, more, indication = null, role = Role.Button, onValueChange = onExpand)
                .semantics { contentDescription = arrowDescription },
            contentAlignment = Alignment.Center,
        ) { Icon(arrow, null, Modifier.size(size.icon).graphicsLayer { rotationZ = spin.value }, tint = glass.content) }
    }
}

/** Connected choices. The selected one rounds off, and a pressed one pushes its neighbors aside. */
@Composable
fun GlassButtonGroup(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    color: GlassColor = GlassColor.Seafoam,
    rest: GlassColor = GlassColor.Milk,
    height: Dp = 48.dp,
) {
    val full = color.legible()
    Row(modifier.fillMaxWidth().height(height).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        options.forEachIndexed { index, label ->
            val on = index == selectedIndex
            val source = remember { MutableInteractionSource() }
            val pressed by source.collectIsPressedAsState()
            val inner = animateDpAsState(if (on) height / 2 else if (pressed) 4.dp else 8.dp, MaterialTheme.motionScheme.fastSpatialSpec(), label = "inner")
            val weight by animateFloatAsState(if (pressed) 1.15f else 1f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "weight")
            val fill = animateFloatAsState(if (on) 1f else 0f, MaterialTheme.motionScheme.defaultEffectsSpec(), label = "fill")
            Box(
                Modifier
                    .weight(weight.coerceAtLeast(0.5f))
                    .fillMaxHeight()
                    .seaGlass({ lerp(rest, full, fill.value) }, touch = rememberGlassTouch(source)) {
                        val r = inner.value.coerceAtLeast(0.dp)
                        val start = if (index == 0) height / 2 else r
                        val end = if (index == options.lastIndex) height / 2 else r
                        GlassShape(start, end, end, start)
                    }
                    .selectable(on, source, indication = null, role = Role.RadioButton) { onSelect(index) },
                contentAlignment = Alignment.Center,
            ) {
                Text(label, style = MaterialTheme.typography.labelLargeEmphasized, color = if (on) full.content else rest.content, maxLines = 1)
            }
        }
    }
}

/** A pale knob in a dark well: a four-leaf cookie when off. It rolls across, grows and rounds off when on. */
@Composable
fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    color: GlassColor = GlassColor.Seafoam,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val travel = animateFloatAsState(if (checked) 1f else 0f, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "travel")
    val grow = animateFloatAsState(if (pressed) 1f else if (checked) 0.92f else 0.76f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "grow")
    val knob = rememberGlassMorph(MaterialShapes.Cookie4Sided, MaterialShapes.Circle)
    val full = color.copy(density = color.density * 1.5f)
    Box(
        modifier
            .size(60.dp, 48.dp)
            .toggleable(checked, source, indication = null, role = Role.Switch, onValueChange = onCheckedChange),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(Modifier.size(60.dp, 36.dp).seaGlass({ lerp(TrackOff, full, travel.value.coerceIn(0f, 1f)) }, touch = rememberGlassTouch(source)) { GlassShape.Capsule })
        Box(
            Modifier
                .offset { IntOffset((3.dp + 24.dp * travel.value).roundToPx(), 0) }
                .size(30.dp)
                .graphicsLayer { scaleX = grow.value; scaleY = grow.value }
                .seaGlass({ lerp(KnobOff, KnobOn, travel.value.coerceIn(0f, 1f)) }) { knob.at(travel.value, travel.value * 180f) },
        )
    }
}

private val KnobOn = GlassColor.Milk.copy(tint = Color.White, inkNight = GlassColor.Milk.ink, milky = 1.1f, density = 0.1f, coarseness = 0.2f, chalk = 1f)
private val KnobOff = KnobOn.copy(tint = Color(0xFFDCE6E2), milky = 0.8f)

/** A dark well, so an empty switch still reads as one on pale glass. */
private val TrackOff = GlassColor.Obsidian.copy(tint = Color(0xFF3F5C62), polish = 0.6f)

/** Two pieces with a gap for the handle. The handle narrows while it is held. */
@Composable
fun GlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    color: GlassColor = GlassColor.Cobalt,
    trackHeight: Dp = 40.dp,
    icon: ImageVector? = null,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val handle by animateDpAsState(if (pressed) 3.dp else 6.dp, MaterialTheme.motionScheme.fastSpatialSpec(), label = "handle")
    val fraction = value.coerceIn(0f, 1f)
    val outer = (trackHeight * 0.4f).coerceAtMost(28.dp)
    val full = color.legible()
    // At night a deep handle sinks into the scene, so it turns to pale frost.
    val grip = if (Shore.isDark) {
        color.copy(tint = lerp(color.tint, Color.White, 0.6f), inkNight = color.ink, milky = 1f, chalk = 0.85f)
    } else {
        color.copy(density = 1.6f)
    }
    val state = remember { SliderState(fraction) }
    state.value = fraction
    Slider(
        state = state,
        onValueChange = onValueChange,
        modifier = modifier.height(trackHeight + 14.dp),
        interactionSource = source,
        thumb = {
            Box(Modifier.size(6.dp, trackHeight + 12.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.width(handle).fillMaxHeight().seaGlass({ grip }, touch = rememberGlassTouch(source)) { GlassShape.Capsule })
            }
        },
        track = {
            BoxWithConstraints(Modifier.fillMaxWidth().height(trackHeight)) {
                val gap = 6.dp
                val before = (maxWidth - 6.dp) * fraction - gap
                val after = (maxWidth - 6.dp) * (1 - fraction) - gap
                if (before > 6.dp) {
                    Box(
                        Modifier.width(before).fillMaxHeight().seaGlass({ full }, GlassCut.Control, GlassTouch.None, LocalWear.current, GlassSlab(maxWidth, false)) { GlassShape(outer, 3.dp, 3.dp, outer) },
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (icon != null && before > 44.dp) Icon(icon, null, Modifier.padding(start = 12.dp).size(22.dp), tint = full.content)
                    }
                }
                if (after > 6.dp) {
                    Box(Modifier.align(Alignment.CenterEnd).width(after).fillMaxHeight().seaGlass({ GlassColor.Milk }, GlassCut.Control, GlassTouch.None, LocalWear.current, GlassSlab(maxWidth, true)) { GlassShape(3.dp, outer, outer, 3.dp) })
                }
            }
        },
    )
}

/** A slab for content. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    color: GlassColor = GlassColor.Milk,
    shape: GlassShape = GlassShape(32.dp),
    cut: GlassCut = GlassCut.Card,
    padding: PaddingValues = PaddingValues(20.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val glass = color.legible()
    val scale = animateFloatAsState(if (pressed) 0.97f else 1f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "scale")
    CompositionLocalProvider(LocalContentColor provides color.content) {
        Column(
            modifier
                .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
                .seaGlass({ glass }, cut, rememberGlassTouch(source)) { shape }
                .then(if (onClick != null) Modifier.clickable(source, indication = null, role = Role.Button, onClick = onClick) else Modifier)
                .padding(padding),
            content = content,
        )
    }
}

/** One row of a segmented list. Ends are round, joints are tight, a [selected] row rounds off and takes color. */
@Composable
fun GlassListItem(
    index: Int,
    count: Int,
    headline: String,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    selected: Boolean = false,
    color: GlassColor = GlassColor.Seafoam,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val spatial = MaterialTheme.motionScheme.fastSpatialSpec<Dp>()
    val big = selected || pressed
    val top = animateDpAsState(if (index == 0 || big) 24.dp else 6.dp, spatial, label = "top")
    val bottom = animateDpAsState(if (index == count - 1 || big) 24.dp else 6.dp, spatial, label = "bottom")
    val fill = animateFloatAsState(if (selected) 1f else 0f, MaterialTheme.motionScheme.defaultEffectsSpec(), label = "fill")
    val full = color.legible()
    val ink = if (selected) full.content else GlassColor.Milk.content
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .seaGlass({ lerp(GlassColor.Milk, full, fill.value) }, GlassCut.Card, rememberGlassTouch(source)) {
                GlassShape(top.value, top.value, bottom.value, bottom.value)
            }
            .then(if (onClick != null) Modifier.clickable(source, indication = null, role = Role.Button, onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides ink) {
            leading?.invoke()
            Column(Modifier.weight(1f)) {
                Text(headline, style = MaterialTheme.typography.titleMediumEmphasized)
                if (supporting != null) Text(supporting, style = MaterialTheme.typography.bodyMedium)
            }
            trailing?.invoke()
        }
    }
}

class GlassNavItem(val label: String, val icon: ImageVector)

/** Floating bar. One colored piece slides under the current item and overshoots a little. */
@Composable
fun GlassNavBar(
    items: List<GlassNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    color: GlassColor = GlassColor.Seafoam,
) {
    val full = color.legible()
    BoxWithConstraints(modifier.fillMaxWidth().height(72.dp).seaGlass({ GlassColor.Milk }, GlassCut.Bar) { GlassShape.Capsule }.padding(6.dp)) {
        val cell = maxWidth / items.size
        val x = animateDpAsState(cell * selectedIndex, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "slide")
        Box(Modifier.offset { IntOffset(x.value.roundToPx(), 0) }.width(cell).fillMaxHeight().seaGlass({ full }) { GlassShape.Capsule })
        Row(Modifier.fillMaxSize().selectableGroup()) {
            items.forEachIndexed { index, item ->
                val on = index == selectedIndex
                Column(
                    Modifier.weight(1f).fillMaxHeight().selectable(on, null, indication = null, role = Role.Tab) { onSelect(index) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                ) {
                    val ink = if (on) full.content else GlassColor.Milk.content
                    Icon(item.icon, null, Modifier.size(24.dp), tint = ink)
                    Text(item.label, style = MaterialTheme.typography.labelMediumEmphasized, color = ink)
                }
            }
        }
    }
}

/** A floating toolbar. Put [GlassIconButton]s in it, and a main action beside it. */
@Composable
fun GlassToolbar(
    modifier: Modifier = Modifier,
    color: GlassColor = GlassColor.Milk,
    content: @Composable RowScope.() -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides color.content) {
        Row(
            modifier.height(64.dp).seaGlass({ color }, GlassCut.Bar) { GlassShape.Capsule }.padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

class GlassMenuItem(val label: String, val icon: ImageVector, val onClick: () -> Unit)

/** The button melts from a rounded square into a sun, and its actions spring out one after another. */
@Composable
fun GlassFabMenu(
    icon: ImageVector,
    contentDescription: String,
    items: List<GlassMenuItem>,
    expanded: Boolean,
    onExpand: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    color: GlassColor = GlassColor.Amber,
) {
    val source = remember { MutableInteractionSource() }
    val open = animateFloatAsState(if (expanded) 1f else 0f, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "open")
    val morph = rememberGlassMorph(MaterialShapes.Square, MaterialShapes.Sunny)
    val glass = color.legible()
    Column(modifier, horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.forEachIndexed { index, item ->
            val rank = items.lastIndex - index
            val out by animateFloatAsState(
                if (expanded) 1f else 0f,
                spring(dampingRatio = 0.62f, stiffness = (620f - rank * 110f).coerceAtLeast(160f)), label = "item",
            )
            if (out > 0.02f) {
                GlassButton(
                    item.label, item.onClick,
                    Modifier.graphicsLayer {
                        alpha = (out * 2).coerceIn(0f, 1f)
                        scaleX = 0.4f + 0.6f * out
                        scaleY = 0.4f + 0.6f * out
                        translationY = (1 - out) * 28.dp.toPx() * (rank + 1)
                        transformOrigin = TransformOrigin(1f, 1f)
                    },
                    color, icon = item.icon, cut = GlassCut.Float,
                )
            }
        }
        Box(
            Modifier.padding(top = 6.dp).size(72.dp)
                .seaGlass({ glass }, GlassCut.Float, rememberGlassTouch(source)) { morph.at(open.value, open.value * 45f) }
                .toggleable(expanded, source, indication = null, role = Role.Button, onValueChange = onExpand)
                .semantics { this.contentDescription = contentDescription; stateDescription = if (expanded) "Open" else "Closed" },
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, Modifier.size(30.dp).graphicsLayer { rotationZ = open.value * 135f }, tint = glass.content) }
    }
}

/** Material's loading indicator in glass: seven shapes, each melting into the next with a turn. */
@Composable
fun GlassLoader(modifier: Modifier = Modifier, color: GlassColor = GlassColor.Seafoam, size: Dp = 48.dp) {
    var step by remember { mutableIntStateOf(0) }
    val melt = remember { Animatable(0f) }
    val morphs = remember { LoaderShapes.indices.map { GlassMorph(LoaderShapes[it], LoaderShapes[(it + 1) % LoaderShapes.size]) } }
    val drift = rememberInfiniteTransition(label = "drift").animateFloat(0f, 360f, infiniteRepeatable(tween(4666, easing = LinearEasing)), label = "drift")
    LaunchedEffect(Unit) {
        // With animations turned off, hold one shape instead of flashing through all of them.
        if (coroutineContext[MotionDurationScale]?.scaleFactor == 0f) return@LaunchedEffect
        while (true) {
            melt.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 200f))
            step++
            melt.snapTo(0f)
        }
    }
    Box(
        modifier
            .size(size)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate }
            .seaGlass({ color }, GlassCut.Pebble) { morphs[step % morphs.size].at(melt.value, drift.value + 90f * (step + melt.value)) },
    )
}

private val LoaderShapes = listOf(
    MaterialShapes.SoftBurst, MaterialShapes.Cookie9Sided, MaterialShapes.Pentagon, MaterialShapes.Pill,
    MaterialShapes.Sunny, MaterialShapes.Cookie4Sided, MaterialShapes.Oval,
)
