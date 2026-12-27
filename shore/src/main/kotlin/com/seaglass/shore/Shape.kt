package com.seaglass.shore

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * The outline of a piece, read while drawing so every value can come from a spring.
 *
 * Either a rounded box with four corners and a slightly uneven edge, or any shape from
 * `MaterialShapes`, through [GlassMorph].
 */
@Stable
class GlassShape private constructor(
    internal val topStart: Dp,
    internal val topEnd: Dp,
    internal val bottomEnd: Dp,
    internal val bottomStart: Dp,
    internal val table: Bitmap?,
    internal val turn: Float,
) {
    constructor(topStart: Dp, topEnd: Dp, bottomEnd: Dp, bottomStart: Dp) : this(topStart, topEnd, bottomEnd, bottomStart, null, 0f)
    constructor(corner: Dp) : this(corner, corner, corner, corner)
    internal constructor(table: Bitmap, turn: Float) : this(1000.dp, 1000.dp, 1000.dp, 1000.dp, table, turn)

    override fun equals(other: Any?) = other is GlassShape && topStart == other.topStart && topEnd == other.topEnd &&
        bottomEnd == other.bottomEnd && bottomStart == other.bottomStart && table === other.table && turn == other.turn

    override fun hashCode() = (topStart.hashCode() * 31 + bottomEnd.hashCode()) * 31 + turn.hashCode()

    companion object {
        val Capsule = GlassShape(1000.dp)
    }
}

/**
 * Glass that melts from one Material shape into another. Shapes are stored as a radius per angle,
 * so a ray from the center should cross the edge once. That holds for the cookies, clovers, bursts,
 * suns, gems and pills.
 */
@Stable
class GlassMorph(start: RoundedPolygon, end: RoundedPolygon = start) {
    private val morph = Morph(start, end)
    private var key = Float.NaN
    private var table: Bitmap? = null

    /** [progress] may overshoot 0..1. [turn] is in degrees. */
    fun at(progress: Float, turn: Float = 0f): GlassShape {
        val known = table
        val map = if (known != null && key == progress) known else polar(progress).also { table = it; key = progress }
        return GlassShape(map, (turn / 180.0 * PI).toFloat())
    }

    private fun polar(progress: Float): Bitmap {
        val angles = ArrayList<Pair<Float, Float>>()
        for (cubic in morph.asCubics(progress)) {
            for (step in 0 until STEPS) {
                val t = step / STEPS.toFloat()
                val u = 1 - t
                val x = u * u * u * cubic.anchor0X + 3 * u * u * t * cubic.control0X + 3 * u * t * t * cubic.control1X + t * t * t * cubic.anchor1X - 0.5f
                val y = u * u * u * cubic.anchor0Y + 3 * u * u * t * cubic.control0Y + 3 * u * t * t * cubic.control1Y + t * t * t * cubic.anchor1Y - 0.5f
                val slot = atan2(y, x) / (2 * PI.toFloat()) * SLOTS
                angles += (if (slot < 0) slot + SLOTS else slot) to hypot(x, y) * 2
            }
        }
        angles.sortBy { it.first }
        val pixels = IntArray(SLOTS)
        var next = 0
        for (slot in 0 until SLOTS) {
            while (next < angles.size && angles[next].first < slot) next++
            val b = angles[next % angles.size]
            val a = angles[(next + angles.size - 1) % angles.size]
            val from = if (next == 0) a.first - SLOTS else a.first
            val to = if (next == angles.size) b.first + SLOTS else b.first
            val f = if (to - from < 1e-4f) 0f else ((slot - from) / (to - from)).coerceIn(0f, 1f)
            val value = ((a.second + (b.second - a.second) * f) / 1.5f * 65535f).roundToInt().coerceIn(0, 65535)
            pixels[slot] = (0xFF shl 24) or ((value shr 8) shl 16) or ((value and 0xFF) shl 8)
        }
        return Bitmap.createBitmap(pixels, SLOTS, 1, Bitmap.Config.ARGB_8888)
    }

    private companion object {
        const val SLOTS = 180
        const val STEPS = 12
    }
}

@Composable
fun rememberGlassMorph(start: RoundedPolygon, end: RoundedPolygon = start): GlassMorph = remember(start, end) { GlassMorph(start, end) }

internal val NoTable: Bitmap by lazy { Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888) }
