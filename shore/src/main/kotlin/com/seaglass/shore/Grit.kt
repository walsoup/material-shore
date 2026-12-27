package com.seaglass.shore

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * The noise of the glass, worked out once and tiled. The website computed it for every pixel of every
 * frame, which a phone can't afford. Cell sizes are nudged by under 2% so that each tile repeats
 * without a seam.
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal object Grit {
    /** Frost patches and two sizes of cloud. One texel covers four units. */
    val clouds: BitmapShader by lazy {
        val frost = Plane(256).noise(28, 11, 0.62f).noise(79, 3, 0.38f)
        val a = Plane(256).noise(22, 103, 1f)
        val b = Plane(256).noise(60, 211, 1f)
        tile(256, BitmapShader.FILTER_MODE_LINEAR) { rgb(frost.at[it], a.at[it], b.at[it]) }
    }

    /** Clumps of sand, then the relief and the chalk of the craters. Two texels to a unit. */
    val pits: BitmapShader by lazy {
        val clump = Plane(1024).noise(223, 5, 1f).noise(93, 21, 0.9f).noise(47, 9, 0.8f)
        val relief = FloatArray(1024 * 1024)
        val chalk = FloatArray(1024 * 1024)
        craters(relief, chalk, 62, 0.9f, 1.9f, 3.1f, 0.30f, 1.0f, 0.65f, 0.25f)
        craters(relief, chalk, 35, 1.8f, 3.6f, 9.7f, 0.22f, 1.3f, 1f, 0.6f)
        tile(1024, BitmapShader.FILTER_MODE_LINEAR) { rgb(clump.at[it] / 2.7f, relief[it] / 4f + 0.5f, chalk[it]) }
    }

    /** One loose grain to a unit, and which way it scatters light. */
    val sand: BitmapShader by lazy {
        tile(256, BitmapShader.FILTER_MODE_NEAREST) {
            val x = (it % 256).toFloat()
            val y = (it / 256).toFloat()
            rgb(hash(x, y), hash(x + 419f, y + 307f), hash(x + 137f, y + 571f))
        }
    }

    /** Bakes everything ahead of the first frame that needs it. */
    fun warm() {
        clouds
        pits
        sand
    }

    /** A square of value noise that wraps. Each octave is smooth between [noise] cells. */
    private class Plane(val side: Int) {
        val at = FloatArray(side * side)

        fun noise(cells: Int, salt: Int, weight: Float): Plane {
            val lattice = FloatArray(cells * cells) { hash((it % cells + salt).toFloat(), (it / cells + salt * 3).toFloat()) }
            val low = IntArray(side)
            val blend = FloatArray(side)
            for (i in 0 until side) {
                val p = (i + 0.5f) * cells / side
                low[i] = p.toInt()
                val f = p - low[i]
                blend[i] = f * f * (3 - 2 * f)
            }
            val row = FloatArray(cells + 1)
            for (y in 0 until side) {
                val top = low[y] * cells
                val bottom = (low[y] + 1) % cells * cells
                for (c in 0..cells) {
                    val a = lattice[top + c % cells]
                    row[c] = a + (lattice[bottom + c % cells] - a) * blend[y]
                }
                for (x in 0 until side) {
                    val a = row[low[x]]
                    at[y * side + x] += (a + (row[low[x] + 1] - a) * blend[x]) * weight
                }
            }
            return this
        }
    }

    /** Dark cores with a lit rim, stamped one at a time because most cells are empty. */
    private fun craters(
        relief: FloatArray, chalk: FloatArray, cells: Int,
        small: Float, large: Float, seed: Float, share: Float, sizePow: Float, reliefBy: Float, chalkBy: Float,
    ) {
        val cell = 512f / cells
        for (j in 0 until cells) for (i in 0 until cells) {
            val x = i + seed
            val y = j + seed
            if (hash(x, y) > share) continue
            val cx = (i + 0.15f + 0.7f * hash(x + 17.3f, y + 17.3f)) * cell
            val cy = (j + 0.15f + 0.7f * hash(x + 41.9f, y + 41.9f)) * cell
            val r = small + (large - small) * hash(x + 5.7f, y + 5.7f).pow(sizePow)
            val turn = hash(x + 63.1f, y + 63.1f) * PI.toFloat()
            val ax = cos(turn)
            val ay = sin(turn)
            val reach = r * 1.9f / 0.72f
            for (ty in floor((cy - reach) * 2).toInt()..ceil((cy + reach) * 2).toInt()) {
                for (tx in floor((cx - reach) * 2).toInt()..ceil((cx + reach) * 2).toInt()) {
                    val dx = (tx + 0.5f) / 2 - cx
                    val dy = (ty + 0.5f) / 2 - cy
                    val u = (dx * ax + dy * ay) * 0.72f
                    val v = (dy * ax - dx * ay) * 1.18f
                    val dist = sqrt(u * u + v * v)
                    if (dist >= r * 1.9f) continue
                    val core = 1 - smooth(r * 0.35f, r, dist)
                    val rim = (1 - smooth(r, r * 1.9f, dist)) * (1 - core)
                    val side = (dx * -0.5f + dy * -0.85f) / max(sqrt(dx * dx + dy * dy), 0.001f)
                    val at = ty.mod(1024) * 1024 + tx.mod(1024)
                    relief[at] += (-core * 0.85f + rim * (0.35f - 0.55f * side)) * reliefBy
                    chalk[at] += core * chalkBy
                }
            }
        }
    }

    private inline fun tile(side: Int, filter: Int, color: (Int) -> Int): BitmapShader {
        val bitmap = Bitmap.createBitmap(IntArray(side * side) { color(it) }, side, side, Bitmap.Config.ARGB_8888)
        return BitmapShader(bitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT).apply { filterMode = filter }
    }

    private fun rgb(r: Float, g: Float, b: Float) = (0xFF shl 24) or (byte(r) shl 16) or (byte(g) shl 8) or byte(b)
    private fun byte(v: Float) = (v * 255 + 0.5f).toInt().coerceIn(0, 255)

    private fun smooth(from: Float, to: Float, v: Float): Float {
        val t = ((v - from) / (to - from)).coerceIn(0f, 1f)
        return t * t * (3 - 2 * t)
    }

    /** The website's hash. */
    private fun hash(px: Float, py: Float): Float {
        var x = fract(px * 0.1031f)
        var y = fract(py * 0.1031f)
        var z = x
        val d = x * (y + 33.33f) + y * (z + 33.33f) + z * (x + 33.33f)
        x += d
        y += d
        z += d
        return fract((x + y) * z)
    }

    private fun fract(v: Float) = v - floor(v)
}
