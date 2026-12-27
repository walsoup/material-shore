package com.seaglass.shore

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Shader
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.GraphicsLayer
import java.nio.IntBuffer
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.sqrt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** The scene as a bitmap, already blurred. [scale] takes a pixel of the scene to a pixel of the bitmap. */
internal class Still(val shader: BitmapShader, val scale: Float, val version: Int)

/**
 * Bitmaps of a scene that holds still. Glass over a bitmap draws in one pass. Glass over a layer needs
 * three, too many for a phone to do a screenful of them 60 times a second.
 */
internal class Stills(private val scene: GraphicsLayer, private val version: () -> Int) {
    private val made = arrayOfNulls<Still>(HAZE.size)
    private val wanted = mutableMapOf<Int, Float>()
    private val asks = Channel<Unit>(Channel.CONFLATED)

    /** The scene blurred by [sigma] pixels, or null until it is ready. */
    fun at(level: Int, sigma: Float): Still? {
        made[level]?.let { if (it.version == version()) return it }
        wanted[level] = sigma
        asks.trySend(Unit)
        return null
    }

    /** Runs for as long as the stage is up. A scene in motion is never copied. */
    suspend fun keep() {
        var sharp: Still? = null
        var small: Pixels? = null
        for (ask in asks) {
            do {
                val before = version()
                delay(100)
            } while (version() != before)
            val now = version()
            if (scene.isReleased || scene.size.width < 2 || scene.size.height < 2) continue
            if (sharp?.version != now) {
                val bitmap = scene.toImageBitmap().asAndroidBitmap()
                sharp = Still(shader(bitmap), 1f, now)
                small = withContext(Dispatchers.Default) { halve(bitmap) }
            }
            for ((level, sigma) in wanted.toMap()) {
                if (version() != now) break
                val soft = if (sigma <= 0f) sharp else withContext(Dispatchers.Default) { Still(shader(small!!.soften(sigma)), 0.5f, now) }
                made[level] = soft
                wanted -= level
            }
        }
    }

    private fun shader(bitmap: Bitmap) = BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)

    /** A blur holds no detail, so half the size will do. */
    private fun halve(bitmap: Bitmap): Pixels {
        val soft = bitmap.copy(Bitmap.Config.ARGB_8888, false)
        val half = Bitmap.createScaledBitmap(soft, max(soft.width / 2, 1), max(soft.height / 2, 1), true)
        val at = IntArray(half.width * half.height)
        half.copyPixelsToBuffer(IntBuffer.wrap(at))
        return Pixels(at, half.width, half.height)
    }

    private class Pixels(val at: IntArray, val width: Int, val height: Int) {
        fun soften(sigma: Float): Bitmap {
            // Halving and stretching back blur by about a pixel on their own.
            val s = sqrt(max(sigma * sigma - 1f, 0.1f)) / 2
            val r = ceil(s * 2.5f).toInt()
            val bell = FloatArray(r * 2 + 1) { exp(-(it - r) * (it - r) / (2 * s * s)) }
            val sum = bell.sum()
            val weights = IntArray(bell.size) { (bell[it] / sum * 65536).toInt() }
            weights[r] += 65536 - weights.sum()
            val out = smear(smear(at, width, height, weights), height, width, weights)
            return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply { copyPixelsFromBuffer(IntBuffer.wrap(out)) }
        }

        /** Blurs along each row and writes it out as a column, so doing it twice blurs both ways. */
        private fun smear(from: IntArray, w: Int, h: Int, weights: IntArray): IntArray {
            val out = IntArray(from.size)
            val r = weights.size / 2
            for (y in 0 until h) for (x in 0 until w) {
                var a = 32768
                var b = 32768
                var c = 32768
                var d = 32768
                for (k in -r..r) {
                    val p = from[y * w + (x + k).coerceIn(0, w - 1)]
                    val m = weights[k + r]
                    a += (p and 255) * m
                    b += (p shr 8 and 255) * m
                    c += (p shr 16 and 255) * m
                    d += (p ushr 24) * m
                }
                out[x * h + y] = (a shr 16) or (b shr 16 shl 8) or (c shr 16 shl 16) or (d shr 16 shl 24)
            }
            return out
        }
    }
}
