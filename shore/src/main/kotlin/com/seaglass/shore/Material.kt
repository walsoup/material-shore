package com.seaglass.shore

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import kotlin.math.max
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.util.lerp

/**
 * One bottle. The numbers are the beach palettes from the original sea glass website. [chalk] is added, for legible text.
 *
 * [density] and [depth] set how much dye the light crosses, [transparency] thins it again.
 * [milky] is opal glass, [glow] is uranium glass, [chalk] is how bright the milk stays over a dark scene.
 * Under pale ink at night, milk is thinned and chalk is dropped.
 * [polish] evens out the frost and lights the edge, for glass with too little color to stand out by itself.
 */
@Immutable
data class GlassColor(
    val tint: Color,
    val ink: Color,
    val inkNight: Color,
    val density: Float,
    val ior: Float,
    val coarseness: Float,
    val rim: Float,
    val transparency: Float,
    val depth: Float,
    val milky: Float = 0f,
    val glow: Float = 0f,
    val chalk: Float = 0f,
    val polish: Float = 0f,
) {
    companion object {
        val Seafoam = GlassColor(Color(0xFF2EE6B8), Color(0xFF06261E), Color(0xFFE7FBF4), 0.68f, 1.54f, 0.42f, 0.78f, 0.64f, 1f)
        val Cobalt = GlassColor(Color(0xFF4A82FF), Color(0xFF071428), Color(0xFFF3F6FF), 0.70f, 1.56f, 0.44f, 0.82f, 0.62f, 1.2f)
        val Amber = GlassColor(Color(0xFFFFA038), Color(0xFF2A1404), Color(0xFFFFF3E4), 0.66f, 1.52f, 0.48f, 0.80f, 0.64f, 1.1f)
        val Lavender = GlassColor(Color(0xFFD98EFF), Color(0xFF1A0A24), Color(0xFFF8EEFF), 0.64f, 1.53f, 0.40f, 0.76f, 0.66f, 1f)
        val Rose = GlassColor(Color(0xFFFF82AA), Color(0xFF2A0A14), Color(0xFFFFF1F8), 0.62f, 1.52f, 0.46f, 0.80f, 0.66f, 1f, milky = 0.04f)
        val Kelp = GlassColor(Color(0xFF6A9A3E), Color(0xFF0A1A06), Color(0xFFF0F6E6), 0.70f, 1.55f, 0.50f, 0.74f, 0.60f, 1.5f)
        val Milk = GlassColor(Color(0xFFE4E2C6), Color(0xFF1E2418), Color(0xFFF8F6EA), 0.50f, 1.48f, 0.55f, 0.86f, 0.58f, 0.55f, milky = 0.46f, chalk = 0.56f, polish = 1f)
        val Obsidian = GlassColor(Color(0xFF1D4E82), Color(0xFFF4F8FF), Color(0xFFF4F8FF), 0.72f, 1.54f, 0.40f, 0.76f, 0.60f, 2.1f)
        val Ember = GlassColor(Color(0xFFE24B3A), Color(0xFF2A0C08), Color(0xFFFFF6F5), 0.74f, 1.52f, 0.47f, 0.80f, 0.60f, 1.25f, milky = 0.02f)
        val Citrine = GlassColor(Color(0xFFC6DE4A), Color(0xFF1C2408), Color(0xFF1C2408), 0.56f, 1.50f, 0.34f, 0.86f, 0.70f, 0.85f, milky = 0.10f, glow = 1f, chalk = 0.56f)
    }
}

fun lerp(a: GlassColor, b: GlassColor, t: Float) = GlassColor(
    lerpColor(a.tint, b.tint, t), lerpColor(a.ink, b.ink, t), lerpColor(a.inkNight, b.inkNight, t),
    lerp(a.density, b.density, t), lerp(a.ior, b.ior, t), lerp(a.coarseness, b.coarseness, t), lerp(a.rim, b.rim, t),
    lerp(a.transparency, b.transparency, t), lerp(a.depth, b.depth, t), lerp(a.milky, b.milky, t), lerp(a.glow, b.glow, t), lerp(a.chalk, b.chalk, t),
    lerp(a.polish, b.polish, t),
)

/** What a piece is used for. Sets its thickness, how much dye it holds, how sanded it is, and whether it floats. */
enum class GlassCut(
    internal val thickness: Float,
    internal val dye: Float,
    internal val wearBias: Float,
    internal val caustic: Float,
    internal val shadow: Float = 0f,
) {
    Control(11f, 0.62f, 0f, 6f),
    Pebble(12f, 0.95f, 0.04f, 4f),
    Bar(14f, 0.62f, -0.04f, 18f, shadow = 0.3f),
    /** Rides above other glass, so it has more dye, a glow, a lit edge and a shadow. */
    Float(14f, 1.4f, -0.04f, 8f, shadow = 0.5f),
    Card(16f, 0.62f, 0f, 12f),
    /** Thick at one end and thin at the other, so the dye pools. */
    Shard(16f, 0.62f, 0f, 14f),
}

/** How long the sea had it. */
object Wear {
    const val Fresh = 0f
    const val Shore = 0.22f
    const val Tumble = 0.68f
    const val Beached = 0.9f
}

internal class Optics(val density: Float, val coarseness: Float, val rim: Float, val transparency: Float)

/** `resolveMaterial` and `wearOptics` from the site. */
internal fun GlassColor.optics(cut: GlassCut, climate: Float, wet: Float): Optics {
    val w = (climate + cut.wearBias - 0.14f * wet).coerceIn(0f, 1f)
    return Optics(
        density = cut.dye * (density / 0.68f) * (1.12f - 0.32f * w) * depth,
        coarseness = (0.04f + w * 0.88f + (coarseness - 0.46f) * 0.35f).coerceIn(0f, 1f),
        rim = (rim * (0.55f + 0.65f * w)).coerceIn(0f, 1f),
        transparency = (transparency + (0.38f - w) * 0.45f).coerceIn(0f, 1f),
    )
}

/** Enough milk under a label that its ink stays readable whatever the scene is doing. */
@Composable
@ReadOnlyComposable
internal fun GlassColor.legible() =
    if (Shore.isDark) copy(milky = max(milky, 0.12f)) else copy(milky = max(milky, 0.34f), chalk = max(chalk, 0.78f))

internal fun GlassColor.disabled() = copy(milky = max(milky, 0.5f), density = density * 0.4f)
