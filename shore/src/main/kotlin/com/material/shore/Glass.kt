package com.material.shore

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
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.ceil

@Stable
internal class GlassBackdrop(val layer: GraphicsLayer) {
    var origin by mutableStateOf(Offset.Zero)
}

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
    val backdrop = remember(layer) { GlassBackdrop(layer) }
    Box(modifier) {
        Box(
            Modifier
                .matchParentSize()
                .onGloballyPositioned { backdrop.origin = it.positionInRoot() }
                .drawWithContent {
                    layer.record { this@drawWithContent.drawContent() }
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
): Modifier {
    val backdrop = LocalBackdrop.current
    val dark = Shore.isDark
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || backdrop == null) {
        return drawBehind { plainPiece(color(), shape(), dark) }
    }
    var at by remember { mutableStateOf(Offset.Zero) }
    val layer = rememberGraphicsLayer()
    val glass = remember { RuntimeShader(GLASS) }
    val caustic = remember { RuntimeShader(CAUSTIC) }
    val causticBrush = remember(caustic) { ShaderBrush(caustic) }
    return onGloballyPositioned { at = it.positionInRoot() }.drawBehind {
        if (size.minDimension <= 0f) return@drawBehind
        val form = shape()
        val bottle = color()
        val margin = ceil(36.dp.toPx())
        val unit = UNIT.toPx()

        caustic.setPiece(this, form, 0f, cut)
        caustic.setFloatUniform("tint", bottle.tint.red, bottle.tint.green, bottle.tint.blue)
        caustic.setFloatUniform("height", cut.caustic)
        drawRect(
            causticBrush,
            topLeft = Offset(-margin * 2, -margin * 2),
            size = Size(size.width + margin * 4, size.height + margin * 4),
            blendMode = BlendMode.Plus,
        )

        val optics = bottle.optics(cut, wear, touch.wet())
        val ink = if (dark) bottle.inkNight else bottle.ink
        glass.setPiece(this, form, margin, cut)
        glass.setFloatUniform("tint", bottle.tint.red, bottle.tint.green, bottle.tint.blue)
        glass.setFloatUniform("ink", ink.red, ink.green, ink.blue)
        glass.setFloatUniform("optics", optics.density, optics.coarseness, bottle.ior, optics.transparency)
        glass.setFloatUniform("finish", bottle.milky, optics.rim, bottle.glow, bottle.chalk)
        glass.setFloatUniform("thickness", cut.thickness * 1.35f)
        glass.setFloatUniform("night", if (dark) 1f else 0f)
        glass.setFloatUniform("sun", if (dark) 0.52f else -0.40f, if (dark) -0.854f else -0.917f)
        glass.setFloatUniform("shard", if (cut == GlassCut.Shard) 1f else 0f)
        glass.setFloatUniform("lift", touch.lift())
        glass.setFloatUniform("ring", touch.ring())
        // Pale ink at night needs a deeper body behind it.
        glass.setFloatUniform("dim", if (dark && ink.luminance() > 0.5f) 0.76f else 1f)
        layer.renderEffect = RenderEffect.createRuntimeShaderEffect(glass, "behind").asComposeRenderEffect()
        layer.record(
            size = IntSize(ceil(size.width + margin * 2).toInt(), ceil(size.height + margin * 2).toInt()),
        ) {
            translate(margin + backdrop.origin.x - at.x, margin + backdrop.origin.y - at.y) {
                drawLayer(backdrop.layer)
            }
        }
        translate(-margin, -margin) { drawLayer(layer) }
    }
}

/** The site's noise and bevel are measured in canvas pixels, about 0.65dp on a phone screen. */
private val UNIT = 0.65.dp

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun RuntimeShader.setPiece(scope: DrawScope, form: GlassShape, margin: Float, cut: GlassCut) = with(scope) {
    val rtl = layoutDirection == LayoutDirection.Rtl
    setFloatUniform("size", size.width, size.height)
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
    setFloatUniform("wobble", if (cut == GlassCut.Card) 2f else 1.6f, size.width * 0.013f + size.height * 0.029f)
    setFloatUniform("px", UNIT.toPx())
}

private fun DrawScope.plainPiece(color: GlassColor, form: GlassShape, dark: Boolean) {
    val r = CornerRadius(form.topStart.toPx().coerceAtMost(size.minDimension / 2))
    val under = if (dark) Color(0xFF1C2A30) else Color(0xFFF1EEE4)
    drawRoundRect(color.tint.copy(alpha = if (dark) 0.35f else 0.5f).compositeOver(under), cornerRadius = r, alpha = 0.92f)
    drawRoundRect(Color.White.copy(alpha = if (dark) 0.2f else 0.5f), cornerRadius = r, style = Stroke(1.dp.toPx()))
}
