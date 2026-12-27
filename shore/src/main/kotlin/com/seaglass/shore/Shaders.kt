package com.seaglass.shore

/*
 * AGSL port of GLASS_FRAG from the original sea glass website. Same constants, one piece per shader.
 * Differences: y points down here, lengths are in units of `px` device pixels, each piece gets its
 * outline from a GlassShape, and the dispersion branch is gone because no site palette reaches it.
 * The uneven edge follows position, not angle, which bunched up in the middle of wide pieces.
 * To run on a small phone, the noise is baked by Grit, the wide blur is shared by the whole stage, and
 * the slope of the edge is solved instead of measured.
 */

private const val OUTLINE = """
uniform float2 size;
uniform float2 origin;
uniform float4 radii;
uniform float2 morph;
uniform shader polar;
uniform float2 wobble;
// The slab this piece was cut from: where the piece's center sits in it, then half its size. In units.
uniform float4 slab;
uniform float px;

// A Material shape, stored as its radius at 180 angles. High byte in red, low byte in green.
float reach(float i) {
    half4 c = polar.eval(float2(mod(i, 180.0) + 0.5, 0.5));
    return (float(c.r) * 255.0 * 256.0 + float(c.g) * 255.0) / 65535.0 * 1.5;
}
// How far outside the edge, then which way the edge faces.
float3 outline(float2 p) {
    float2 ext = size * 0.5 / px;
    float least = min(ext.x, ext.y);
    if (morph.x > 0.5) {
        float2 e = p / ext;
        float t = (atan(e.y, e.x) - morph.y) / 6.2831853 * 180.0 + 720.0;
        float i = floor(t);
        float f = t - i;
        float a = reach(i - 1.0);
        float b = reach(i);
        float c = reach(i + 1.0);
        float r = mix(b, c, f);
        float slope = mix(c - a, reach(i + 2.0) - b, f) * 14.3239 / max(r, 0.05);
        float len = length(e);
        // Deep inside, forget the scallops: one smooth dome instead of creases meeting in the middle.
        float edge = smoothstep(0.35, 0.95, len / max(r, 0.05));
        float2 ray = e / max(len, 0.0001);
        float2 n = (ray - float2(-ray.y, ray.x) * slope * edge) / ext;
        return float3((len - mix(0.85, r, edge)) * least / sqrt(1.0 + slope * slope * edge), n / max(length(n), 0.000001));
    }
    float a = p.x < 0.0 ? radii.x : radii.y;
    float b = p.x < 0.0 ? radii.w : radii.z;
    float r = clamp((p.y < 0.0 ? a : b) / px, 0.0, least);
    float2 q = abs(p) - ext + r;
    float2 corner = max(q, float2(0.0));
    float d = min(max(q.x, q.y), 0.0) + length(corner) - r;
    float side = smoothstep(-0.85, 0.85, q.x - q.y);
    float2 n = min(q.x, q.y) > 0.0 ? corner / max(length(corner), 0.0001) : float2(side, 1.0 - side);

    float2 s = p + slab.xy;
    float k = 2.5 / sqrt(slab.z * slab.w);
    float amp = min(min(slab.z, slab.w) * 0.04, wobble.x);
    float u = k * (s.x + 0.6 * s.y) + wobble.y;
    float v = k * (1.9 * s.y - 1.3 * s.x) + wobble.y * 2.0;
    n = n * sign(p) + amp * k * (cos(u) * 0.6 * float2(1.0, 0.6) + cos(v) * 0.4 * float2(-1.3, 1.9));
    return float3(d + (sin(u) * 0.6 + sin(v) * 0.4) * amp, n / max(length(n), 0.0001));
}
"""

/** Dyed light that lands on the ground beside the piece, and the shade under one that floats. */
internal const val CAUSTIC = """
$OUTLINE
uniform float3 tint;
uniform float height;
uniform float shadow;
half4 main(float2 xy) {
    float2 p = (xy - origin - size * 0.5) / px;
    float2 q = p - float2(0.42, 0.90) * height * 1.4;
    float d = max(outline(q).x, 0.0);
    float band = exp(-d * d / (height * height * 2.2));
    float under = max(outline(p - float2(0.0, 5.0)).x + 3.0, 0.0);
    float shade = shadow * exp(-under * under / 170.0);
    return half4(half3(tint * band * 0.10 * (1.0 - shade)), half(shade));
}
"""

internal const val GLASS = """
uniform shader behind;
uniform shader clouds;
uniform shader pits;
uniform shader sand;
$OUTLINE
uniform float3 tint;
uniform float3 ink;
uniform float4 optics;
uniform float4 finish;
uniform float thickness;
uniform float night;
uniform float2 sun;
uniform float shard;
uniform float lift;
uniform float ring;
uniform float dim;
uniform float blur;
// From this piece to a pixel of the scene behind it: a shift, then a scale.
uniform float3 view;
uniform float polish;

half3 toLinear(half3 c) {
    return c * (c * (c * 0.30530601 + 0.68217111) + 0.01252288);
}
half3 toSrgb(half3 lin) {
    half3 c = clamp(lin, 0.0, 1.0);
    half3 s1 = sqrt(c);
    half3 s2 = sqrt(s1);
    half3 s3 = sqrt(s2);
    return max(0.662002687 * s1 + 0.684122060 * s2 - 0.323583601 * s3 - 0.0225411470 * c, half3(0.0));
}
// The stage has done most of the blur. Four taps, turned per grain, break the rest up into fine sand.
half3 haze(float2 at, half rot) {
    float2 c = (at + view.xy) * view.z;
    float2 a = float2(cos(rot), sin(rot)) * blur * view.z;
    float2 b = float2(-a.y, a.x);
    half4 acc = behind.eval(c + a * 0.354) + behind.eval(c + b * 0.612) + behind.eval(c - a * 0.791) + behind.eval(c - b * 0.935);
    return acc.rgb / max(acc.a, 0.001);
}

// Positions are floats. Everything else is a half, which a phone works out twice as fast.
half4 main(float2 xy) {
    float2 gl = (xy - origin - size * 0.5) / px;
    float3 rim = outline(gl);
    half d = half(rim.x);
    half edgeAlpha = 1.0 - smoothstep(-0.35, 0.55, d);
    if (edgeAlpha <= 0.001) return half4(0.0);

    half dark01 = half(night);
    half shine = half(polish);
    half tintDensity = half(optics.x);
    half coarseness = half(clamp(optics.y - lift * 0.05, 0.0, 1.0));
    half ior = half(optics.z);
    half transparency = half(optics.w);
    half milky = half(finish.x);
    half rimChalk = clamp(half(finish.y) * (0.35 + coarseness), 0.0, 1.0);

    half bevel = half(max(12.0, thickness * 1.5));
    half tau = clamp(1.0 - smoothstep(0.0, bevel, -d), 0.0, 1.0);
    half meniscus = tau * tau * (3.0 - 2.0 * tau);
    // Opposite flanks meet in the middle. Flatten there, or a thin piece shows a seam.
    half flat_ = half(smoothstep(0.4, 1.0, -rim.x * px / (min(size.x, size.y) * 0.5)));
    half2 grad = half2(rim.yz) * (1.0 - flat_);

    // Each piece is cut from its own patch of the noise. Whole steps keep the sand on its grid.
    float2 inSlab = gl + slab.xy;
    float2 grit = inSlab + floor(fract(wobble.y * float2(17.17, 43.71)) * 1024.0);
    half3 slow = clouds.eval(grit / 4.0).rgb;
    half3 grain = sand.eval(grit).rgb;
    half frostRaw = slow.r;
    half frost = smoothstep(0.72 - 0.45 * coarseness, 1.02 - 0.45 * coarseness, frostRaw + coarseness * 0.35);
    half grainAmp = mix(0.5, 1.6, frost);
    half2 loose = grain.rg * 2.0 - 1.0;
    half3 normal = normalize(half3(
        grad * meniscus * 0.82 + loose * coarseness * (0.04 + 0.05 * meniscus),
        sqrt(max(0.06, 1.0 - meniscus * meniscus * 0.85))));

    half refract_ = (ior - 1.0) * half(min(thickness, 16.0)) * mix(1.25, 0.22, coarseness)
        * (0.45 + 0.95 * meniscus) * (1.0 + half(lift) * 0.18);
    half clarity = 1.0 - coarseness;
    float2 lens = -inSlab * float((0.105 * clarity * clarity) * (ior - 1.0) / 0.54);
    float2 bend = float2(-normal.xy * refract_ + loose * coarseness * 1.6) + lens;
    half3 light = max(toLinear(clamp(haze(xy + bend * px, grain.b * 6.2831853), 0.0, 1.0)), half3(0.001));
    half lum = dot(light, half3(0.2126, 0.7152, 0.0722));

    // Volume: dye pools where the piece is thick and thins toward the worn rim.
    half3 dye = clamp(toLinear(half3(tint)), half3(0.04), half3(0.98));
    half inside = max(-d, 0.0);
    half cloudA = slow.g;
    half cloudB = slow.b;
    half cloud = cloudA * 0.7 + cloudB * 0.3;
    half dome = 1.0 - exp(-inside / 62.0);
    half2 across = half2(gl / (size * 0.5 / px));
    half along = (across.x * 0.85 + across.y * 0.40 - 0.35) / 0.75;
    half belly = exp(-along * along) * mix(0.14, 1.0, smoothstep(0.0, 30.0, inside));
    half thick = mix(dome, belly, half(shard));
    half worn = 1.0 - smoothstep(0.0, 13.0, inside);
    half rimDeep = 1.0 + 0.75 * clarity * clarity * (1.0 - smoothstep(0.0, 17.0, inside));
    half pool = clouds.eval(grit * 0.1154 + float2(40.0, 6.0)).r;
    half depth = clamp(tintDensity, 0.0, 1.9) * mix(0.22, 1.12, thick) * rimDeep
        * (0.94 + 0.12 * pool) * (0.96 + 0.08 * cloudB) * (1.18 - 0.50 * transparency);
    half3 through = light * exp(log(dye) * depth);
    // Glass with no color of its own turns to mud over dark sand, so it lets less of that brown through.
    through = mix(through, half3(dot(through, half3(0.2126, 0.7152, 0.0722))), 0.55 * shine * dark01);

    half lit = dot(grad, half2(sun));
    half lit01 = 0.5 + 0.5 * lit;

    // Scatter: a milky veil, thicker on frost patches and the worn rim.
    half milkLum = max(0.18 + 0.82 * clamp(lum * 1.5, 0.0, 1.0), max(0.34 * dark01, half(finish.w)));
    half3 milk = mix(dye, half3(0.92, 0.97, 1.0), 0.58 + 0.30 * shine * dark01) * milkLum;
    half veil = mix(0.008, 0.22, pow(coarseness, 1.2)) + worn * rimChalk * 0.20 * (0.50 + 0.50 * lit01);
    veil = veil * mix((0.80 + 0.40 * cloudA) * mix(0.45, 1.25, frost), 1.12, 0.75 * shine) * (1.08 - 0.55 * transparency) * (1.0 + 0.55 * dark01)
        + milky * (0.65 + 0.35 * cloudB);
    veil *= mix(1.0, mix(0.22, 0.78, thick), half(shard));
    half3 body = mix(through, milk, clamp(veil, 0.0, 0.82));

    // Sand: specks, pits, clumps, and craters of mixed size.
    half n0 = grain.r;
    half spark = smoothstep(0.91, 1.0, n0);
    half pit = 1.0 - smoothstep(0.0, 0.09, n0);
    half3 stone = pits.eval(grit * 2.0).rgb;
    half clump = stone.r * 2.7 - 1.35;
    half salt = (n0 - 0.5) * 0.45 + clump * 0.75 - pit * 0.9;
    body *= 1.0 + salt * mix(0.01, 0.17, coarseness) * grainAmp;
    body += milk * spark * coarseness * 0.15 * grainAmp;
    half crAmp = pow(coarseness, 1.3) * 0.22 * mix(0.6, 1.4, frost);
    half cr = stone.g * 4.0 - 2.0;
    body *= 1.0 + cr * crAmp;
    body += milk * max(cr, 0.0) * crAmp * 0.6;
    body = mix(body, milk * 1.08, clamp(stone.b * pow(coarseness, 1.1) * 0.32, 0.0, 0.5));

    // Broad sheen on the lit flank, soft shade on the other, a lip on wet glass.
    half sheen = clamp(lit, 0.0, 1.0) * (1.0 - smoothstep(0.0, 90.0, inside)) * (0.30 + 0.70 * coarseness);
    half shade = clamp(-lit, 0.0, 1.0) * (1.0 - smoothstep(0.0, 55.0, inside));
    body *= 1.0 - 0.10 * shade;
    body += milk * (sheen * 0.075 + meniscus * 0.03 * (0.4 + 0.6 * lit01));
    // Past the rim these are nothing, and halves would overflow.
    if (inside < 12.0) {
        half lipT = (inside - 2.6) / 1.5;
        half lip = exp(-lipT * lipT);
        body += milk * lip * clarity * clarity * (0.30 + 0.70 * lit01) * 0.08;
        half glint = exp(-(inside - 1.7) * (inside - 1.7) / 1.3);
        body += half3(0.86, 0.95, 1.0) * glint * shine * (0.25 + 0.75 * lit01 * lit01) * mix(0.20, 0.13, dark01);
        body += milk * half(lift) * lip * 0.10;
    }
    body += milk * half(lift) * meniscus * 0.05 * lit01;

    // Backlight: in dark water the thick middle keeps its hue.
    half dark = 1.0 - clamp(lum * 1.6, 0.0, 1.0);
    body += dye * thick * dark * 0.17 * (0.65 + 0.35 * cloud);
    body += dye * thick * half(finish.z) * (0.35 + 0.65 * dark01) * 0.45;

    half3 c = toSrgb(body * half(dim));
    half focus = half(ring) * smoothstep(1.5, 2.5, inside) * (1.0 - smoothstep(5.5, 6.5, inside));
    c = mix(c, half3(ink), focus);
    return half4(c * edgeAlpha, edgeAlpha);
}
"""
