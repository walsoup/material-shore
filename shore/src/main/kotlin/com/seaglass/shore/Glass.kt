package com.seaglass.shore

import android.graphics.BitmapShader
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.currentCompositeKeyHashCode
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsContext
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.CompositingStrategy
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalGraphicsContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The scene behind the glass, softer copies of it, and the shaders. Every piece on the stage shares them. */
@Stable
internal class GlassBackdrop(val scene: GraphicsLayer, private val graphics: GraphicsContext) {
    var origin by mutableStateOf(Offset.Zero)

    /** Changes when the scene is drawn again, so the glass looks through itself again. */
    var version by mutableIntStateOf(0)
        private set
    private var draws = 0
    private val hazes = arrayOfNulls<Haze>(HAZE.size)

    val stills = Stills(scene) { draws }

    val glass by lazy(LazyThreadSafetyMode.NONE) { RuntimeShader(GLASS) }
    val caustic by lazy(LazyThreadSafetyMode.NONE) { RuntimeShader(CAUSTIC) }

    fun sceneDrawn() {
        version = ++draws
    }

    /** Draws the scene, already blurred by [HAZE] of [level]. Zero is sharp. */
    fun DrawScope.drawScene(level: Int) {
        if (level == 0) return drawLayer(scene)
        val haze = hazes[level] ?: Haze(graphics.createGraphicsLayer(), graphics.createGraphicsLayer()).also { hazes[level] = it }
        val sigma = HAZE[level].toPx()
        // A wide blur holds no detail, so half the pixels will do.
        val shrink = if (sigma >= 3f) 2 else 1
        if (haze.version != version) {
            haze.version = version
            val small = IntSize((scene.size.width + shrink - 1) / shrink, (scene.size.height + shrink - 1) / shrink)
            val radius = ((sigma / shrink - 0.5f) / 0.57735f).coerceAtLeast(0.1f)
            haze.blurred.renderEffect = BlurEffect(radius, radius, TileMode.Clamp)
            haze.blurred.record(size = small) { scale(1f / shrink, Offset.Zero) { drawLayer(scene) } }
            // The blur runs again for each place that draws it, so keep the result in a layer of its own.
            haze.kept.compositingStrategy = CompositingStrategy.Offscreen
            haze.kept.record(size = small) { drawLayer(haze.blurred) }
        }
        scale(shrink.toFloat(), Offset.Zero) { drawLayer(haze.kept) }
    }

    fun release() {
        hazes.forEach {
            if (it != null) {
                graphics.releaseGraphicsLayer(it.blurred)
                graphics.releaseGraphicsLayer(it.kept)
            }
        }
        hazes.fill(null)
    }

    private class Haze(val blurred: GraphicsLayer, val kept: GraphicsLayer) {
        var version = -1
    }
}

/** How soft each shared copy of the scene is, as the sigma of its blur. */
internal val HAZE = arrayOf(0.dp, 1.dp, 1.5.dp, 2.2.dp, 3.2.dp, 4.6.dp)

internal val LocalBackdrop = staticCompositionLocalOf<GlassBackdrop?> { null }

/**
 * Puts [content] in front of [scene]. Every [seaGlass] inside [content] shows [scene] through itself.
 * Glass needs something worth looking at: a photo, a map, artwork.
 */
@Composable
fun GlassStage(
    scene: @Composable BoxScope.() -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val layer = rememberGraphicsLayer()
    val graphics = LocalGraphicsContext.current
    val backdrop = remember(layer, graphics) { GlassBackdrop(layer, graphics) }
    DisposableEffect(backdrop) { onDispose { backdrop.release() } }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        LaunchedEffect(Unit) { withContext(Dispatchers.Default) { Grit.warm() } }
        LaunchedEffect(backdrop) { backdrop.stills.keep() }
    }
    Box(modifier) {
        Box(
            Modifier
                .matchParentSize()
                .onGloballyPositioned { backdrop.origin = it.positionInRoot() }
                // A layer of its own, so that moving glass never redraws the scene.
                .graphicsLayer()
                .drawWithContent {
                    layer.record { this@drawWithContent.drawContent() }
                    backdrop.sceneDrawn()
                    drawLayer(layer)
                },
            content = scene,
        )
        CompositionLocalProvider(LocalBackdrop provides backdrop) { content() }
    }
}

/** How a piece is being handled, each 0..1. A finger wets the glass, so it clears under a press. */
@Immutable
class GlassTouch(val wet: () -> Float = { 0f }, val lift: () -> Float = { 0f }, val ring: () -> Float = { 0f }) {
    companion object {
        val None = GlassTouch()
    }
}

/**
 * A tumbled piece of glass behind this element. [color] and [shape] are read while drawing.
 * Below Android 13, or outside a [GlassStage], it is a flat translucent fill.
 */
@Composable
fun Modifier.seaGlass(
    color: () -> GlassColor,
    cut: GlassCut = GlassCut.Control,
    touch: GlassTouch = GlassTouch.None,
    wear: Float = LocalWear.current,
    shape: () -> GlassShape,
): Modifier = seaGlass(color, cut, touch, wear, null, shape)

/** One longer piece that this one was cut from. It keeps its texture still while the cut moves. */
internal class GlassSlab(val width: Dp, val atEnd: Boolean)

@Composable
internal fun Modifier.seaGlass(
    color: () -> GlassColor,
    cut: GlassCut,
    touch: GlassTouch,
    wear: Float,
    slab: GlassSlab?,
    shape: () -> GlassShape,
): Modifier {
    val backdrop = LocalBackdrop.current
    val dark = Shore.isDark
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || backdrop == null) {
        return drawBehind { plainPiece(color(), shape(), dark) }
    }
    var at by remember { mutableStateOf(Offset.Zero) }
    // No two pieces wear alike, but each keeps its look as it moves.
    val place = currentCompositeKeyHashCode
    val seed = remember(place) { Random(place).nextFloat() * 6.2831855f }
    val body = rememberGraphicsLayer()
    val light = rememberGraphicsLayer()
    val piece = remember(backdrop, body, light) { Piece(backdrop, body, light) }
    // A layer of its own, so that a piece in motion redraws alone.
    return onGloballyPositioned { at = it.positionInRoot() }.graphicsLayer().drawBehind {
        if (size.minDimension <= 0f) return@drawBehind
        val whole = slab?.width?.toPx() ?: size.width
        val left = if (slab != null && slab.atEnd != (layoutDirection == LayoutDirection.Rtl)) whole - size.width else 0f
        with(piece) {
            draw(
                Look(
                    shape(), size, whole, left, seed, cut, color(), wear, touch.wet(), touch.lift(), touch.ring(), dark,
                    backdrop.origin - at, backdrop.version, density, layoutDirection,
                ),
            )
        }
    }
}

/**
 * Lets whatever is behind this element sink into the scene, a little more with each step down.
 * Put it under a bar that floats over a list.
 */
@Composable
fun Modifier.sceneFade(): Modifier {
    val backdrop = LocalBackdrop.current ?: return this
    var at by remember { mutableStateOf(Offset.Zero) }
    val layer = rememberGraphicsLayer()
    return onGloballyPositioned { at = it.positionInRoot() }.graphicsLayer().drawWithCache {
        val shift = backdrop.origin - at
        backdrop.version
        layer.compositingStrategy = CompositingStrategy.Offscreen
        layer.record {
            translate(shift.x, shift.y) { drawLayer(backdrop.scene) }
            drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.2f to Color.Black.copy(alpha = 0.3f), 0.45f to Color.Black), blendMode = BlendMode.DstIn)
        }
        onDrawBehind { drawLayer(layer) }
    }
}

/** Everything that decides how a piece looks. While it stays the same, the last drawing is kept. */
private data class Look(
    val form: GlassShape,
    val size: Size,
    val whole: Float,
    val left: Float,
    val seed: Float,
    val cut: GlassCut,
    val bottle: GlassColor,
    val wear: Float,
    val wet: Float,
    val lift: Float,
    val ring: Float,
    val dark: Boolean,
    val shift: Offset,
    val version: Int,
    val density: Float,
    val direction: LayoutDirection,
) {
    /** The part the light on the ground depends on. It leaves out position, so scrolling keeps it. */
    fun sameLight(other: Look?) = other != null && form == other.form && size == other.size && whole == other.whole && left == other.left &&
        seed == other.seed && cut == other.cut && bottle.tint == other.bottle.tint && density == other.density && direction == other.direction
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private class Piece(private val backdrop: GlassBackdrop, private val body: GraphicsLayer, private val light: GraphicsLayer) {
    private val lightBrush = ShaderBrush(backdrop.caustic)
    private val glassBrush = ShaderBrush(backdrop.glass)
    private var reach = 0f
    private var last: Look? = null

    fun DrawScope.draw(look: Look) {
        // The light fades below one 8-bit step within this reach.
        val spill = ceil(max(look.cut.caustic * 4.5f, if (look.cut.shadow > 0f) 38f else 0f) * UNIT.toPx() / SOFT) * SOFT
        if (!look.sameLight(last)) recordLight(look, spill)
        if (look != last) recordBody(look)
        last = look
        translate(-spill, -spill) { scale(SOFT, Offset.Zero) { drawLayer(light) } }
        translate(-reach, -reach) { drawLayer(body) }
    }

    /** The glow is so soft that a sixteenth of the pixels hold it. */
    private fun DrawScope.recordLight(look: Look, spill: Float) {
        val caustic = backdrop.caustic
        caustic.setPiece(this, look, 0f)
        caustic.setFloatUniform("tint", look.bottle.tint.red, look.bottle.tint.green, look.bottle.tint.blue)
        caustic.setFloatUniform("height", look.cut.caustic)
        caustic.setFloatUniform("shadow", look.cut.shadow)
        light.compositingStrategy = CompositingStrategy.Offscreen
        light.blendMode = if (look.cut.shadow > 0f) BlendMode.SrcOver else BlendMode.Plus
        light.record(
            size = IntSize(ceil((size.width + spill * 2) / SOFT).toInt(), ceil((size.height + spill * 2) / SOFT).toInt()),
        ) {
            scale(1f / SOFT, Offset.Zero) {
                translate(spill, spill) {
                    drawRect(lightBrush, topLeft = Offset(-spill, -spill), size = Size(look.size.width + spill * 2 + SOFT, look.size.height + spill * 2 + SOFT))
                }
            }
        }
    }

    private fun DrawScope.recordBody(look: Look) {
        val glass = backdrop.glass
        val bottle = look.bottle
        val cut = look.cut
        val dark = look.dark
        val floats = cut == GlassCut.Float
        val optics = bottle.optics(cut, look.wear, look.wet)
        val ink = if (dark) bottle.inkNight else bottle.ink
        // Pale ink needs a deep body behind it, so at night the milk thins and the chalk goes.
        val pale = if (dark) ((ink.luminance() - 0.2f) / 0.5f).coerceIn(0f, 1f) else 0f
        val milk = lerp(bottle.milky, min(bottle.milky, 0.24f), pale)
        // Spread of the site's 14-tap blur. The shared copy covers most of it and the shader scatters the rest.
        val coarse = (optics.coarseness - look.lift * 0.05f).coerceIn(0f, 1f)
        val spread = 0.462f * lerp(0.4f, 24f, coarse.pow(1.35f)) * UNIT.toPx()
        val level = HAZE.indexOfLast { it.toPx() <= spread * 0.9f }.coerceAtLeast(0)
        val done = HAZE[level].toPx()
        val still = backdrop.stills.at(level, done)
        // A layer has to hold all that the glass can bend into view. A bitmap is already there.
        reach = ceil(if (still != null) 1f else MARGIN.toPx())
        val area = IntSize(ceil(size.width + reach * 2).toInt(), ceil(size.height + reach * 2).toInt())
        glass.setPiece(this, look, reach)
        glass.setInputBuffer("clouds", Grit.clouds)
        glass.setInputBuffer("pits", Grit.pits)
        glass.setInputBuffer("sand", Grit.sand)
        glass.setFloatUniform("blur", 2f * sqrt(spread * spread - done * done))
        glass.setFloatUniform("tint", bottle.tint.red, bottle.tint.green, bottle.tint.blue)
        glass.setFloatUniform("ink", ink.red, ink.green, ink.blue)
        glass.setFloatUniform("optics", optics.density, optics.coarseness, bottle.ior, optics.transparency)
        glass.setFloatUniform("finish", milk, optics.rim, if (floats) max(bottle.glow, 0.45f) else bottle.glow, bottle.chalk * (1f - pale))
        glass.setFloatUniform("thickness", cut.thickness * 1.35f)
        glass.setFloatUniform("night", if (dark) 1f else 0f)
        glass.setFloatUniform("sun", if (dark) 0.52f else -0.40f, if (dark) -0.854f else -0.917f)
        glass.setFloatUniform("shard", if (cut == GlassCut.Shard) 1f else 0f)
        glass.setFloatUniform("lift", look.lift)
        glass.setFloatUniform("polish", if (floats) max(bottle.polish, 0.8f) else bottle.polish)
        glass.setFloatUniform("ring", look.ring)
        glass.setFloatUniform("dim", lerp(1f, 0.76f - (milk - 0.12f).coerceAtLeast(0f) * 1.15f, pale))
        if (still != null) {
            glass.setInputShader("behind", still.shader)
            glass.setFloatUniform("view", -reach - look.shift.x, -reach - look.shift.y, still.scale)
            body.renderEffect = null
            body.record(size = area) { drawRect(glassBrush) }
        } else {
            glass.setFloatUniform("view", 0f, 0f, 1f)
            body.renderEffect = RenderEffect.createRuntimeShaderEffect(glass, "behind").asComposeRenderEffect()
            body.record(size = area) {
                translate(reach + look.shift.x, reach + look.shift.y) {
                    with(backdrop) { drawScene(level) }
                }
            }
        }
    }
}

/** The site's noise and bevel are measured in canvas pixels, about 0.65dp on a phone screen. */
private val UNIT = 0.65.dp

/** As far past its edge as a piece can bend and scatter the view. */
private val MARGIN = 20.dp

private const val SOFT = 4f

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun RuntimeShader.setPiece(scope: DrawScope, look: Look, margin: Float) = with(scope) {
    val form = look.form
    val rtl = layoutDirection == LayoutDirection.Rtl
    val unit = UNIT.toPx()
    setFloatUniform("size", look.size.width, look.size.height)
    setFloatUniform("origin", margin, margin)
    setFloatUniform(
        "radii",
        (if (rtl) form.topEnd else form.topStart).toPx(),
        (if (rtl) form.topStart else form.topEnd).toPx(),
        (if (rtl) form.bottomStart else form.bottomEnd).toPx(),
        (if (rtl) form.bottomEnd else form.bottomStart).toPx(),
    )
    setFloatUniform("morph", if (form.table != null) 1f else 0f, form.turn)
    setInputBuffer("polar", BitmapShader(form.table ?: NoTable, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP))
    setFloatUniform("wobble", if (look.cut == GlassCut.Card) 2f else 1.6f, look.seed)
    setFloatUniform("slab", (look.left + (look.size.width - look.whole) / 2) / unit, 0f, look.whole / 2 / unit, look.size.height / 2 / unit)
    setFloatUniform("px", unit)
}

private fun DrawScope.plainPiece(color: GlassColor, form: GlassShape, dark: Boolean) {
    val r = CornerRadius(form.topStart.toPx().coerceAtMost(size.minDimension / 2))
    val under = if (dark) Color(0xFF1C2A30) else Color(0xFFF1EEE4)
    val dye = if (!dark) 0.5f else if (color.inkNight.luminance() > 0.5f) 0.35f else 0.8f
    drawRoundRect(color.tint.copy(alpha = dye).compositeOver(under), cornerRadius = r, alpha = 0.92f)
    drawRoundRect(Color.White.copy(alpha = if (dark) 0.2f else 0.5f), cornerRadius = r, style = Stroke(1.dp.toPx()))
}
