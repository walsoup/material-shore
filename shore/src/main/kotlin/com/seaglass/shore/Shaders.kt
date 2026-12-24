package com.seaglass.shore

/*
 * AGSL port of GLASS_FRAG from the original sea glass website. Same constants, one piece per shader.
 * Differences: y points down here, lengths are in units of `px` device pixels, each piece gets its
 * outline from a GlassShape, and the dispersion branch is gone because no site palette reaches it.
 */

private const val OUTLINE = """
uniform float2 size;
uniform float2 origin;
uniform float4 radii;
uniform float2 morph;
uniform shader polar;
uniform float2 wobble;
uniform float px;

// A Material shape, stored as its radius at 180 angles. High byte in red, low byte in green.
float reach(float i) {
    half4 c = polar.eval(float2(mod(i, 180.0) + 0.5, 0.5));
    return (float(c.r) * 255.0 * 256.0 + float(c.g) * 255.0) / 65535.0 * 1.5;
}
float outline(float2 p) {
    float2 ext = size * 0.5 / px;
    float least = min(ext.x, ext.y);
    float ang = atan(p.y, p.x);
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
        return (len - mix(0.85, r, edge)) * least / sqrt(1.0 + slope * slope * edge);
    }
    float a = p.x < 0.0 ? radii.x : radii.y;
    float b = p.x < 0.0 ? radii.w : radii.z;
    float r = clamp((p.y < 0.0 ? a : b) / px, 0.0, least);
    float2 q = abs(p) - ext + r;
    float d = min(max(q.x, q.y), 0.0) + length(max(q, float2(0.0))) - r;
    return d + sin(ang * 3.0 + wobble.y) * min(least * 0.04, wobble.x);
}
"""

/** Dyed light that lands on the ground beside the piece. Added to what is there. */
internal const val CAUSTIC = """
$OUTLINE
uniform float3 tint;
uniform float height;
half4 main(float2 xy) {
    float2 p = (xy - origin - size * 0.5) / px;
    float2 q = p - float2(0.42, 0.90) * height * 1.4;
    float d = max(outline(q), 0.0);
    float band = exp(-d * d / (height * height * 2.2));
    return half4(half3(tint * band * 0.10), 0.0);
}
"""

internal const val GLASS = """
uniform shader behind;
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

float3 toLinear(float3 c) {
    return c * (c * (c * 0.30530601 + 0.68217111) + 0.01252288);
}
float3 toSrgb(float3 lin) {
    float3 c = clamp(lin, 0.0, 1.0);
    float3 s1 = sqrt(c);
    float3 s2 = sqrt(s1);
    float3 s3 = sqrt(s2);
    return max(0.662002687 * s1 + 0.684122060 * s2 - 0.323583601 * s3 - 0.0225411470 * c, float3(0.0));
}
float hash(float2 p) {
    float3 q = fract(float3(p.x, p.y, p.x) * 0.1031);
    q += dot(q, q.yzx + 33.33);
    return fract((q.x + q.y) * q.z);
}
float valueNoise(float2 p) {
    float2 i = floor(p);
    float2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + float2(1.0, 0.0)), f.x),
               mix(hash(i + float2(0.0, 1.0)), hash(i + float2(1.0, 1.0)), f.x), f.y);
}
float2 grain(float2 p) {
    float2 i = floor(p);
    return float2(hash(i), hash(i + float2(19.0, 7.0))) * 2.0 - 1.0;
}

// (relief, chalk): dark core with a lit rim, and how much of the pit scatters white.
float2 craters(float2 p, float cell, float rMin, float rMax, float seed, float share, float sizePow) {
    float2 id0 = floor(p / cell);
    float2 acc = float2(0.0);
    for (int j = -1; j <= 1; j++) {
        for (int i = -1; i <= 1; i++) {
            float2 id = id0 + float2(float(i), float(j));
            float on = step(hash(id + seed), share);
            float2 jit = float2(hash(id + seed + 17.3), hash(id + seed + 41.9));
            float2 c = (id + 0.15 + 0.7 * jit) * cell;
            float r = mix(rMin, rMax, pow(hash(id + seed + 5.7), sizePow));
            float ra = hash(id + seed + 63.1) * 3.14159;
            float2 ax = float2(cos(ra), sin(ra));
            float2 dv = p - c;
            float dist = length(float2(dot(dv, ax) * 0.72, dot(dv, float2(-ax.y, ax.x)) * 1.18));
            float core = 1.0 - smoothstep(r * 0.35, r, dist);
            float rim = (1.0 - smoothstep(r, r * 1.9, dist)) * (1.0 - core);
            float side = dot(dv / max(length(dv), 0.001), float2(-0.5, -0.85));
            acc += on * float2(-core * 0.85 + rim * (0.35 - 0.55 * side), core);
        }
    }
    return acc;
}

// Golden-angle disk, turned per pixel: the blur breaks up into fine sand instead of a lattice.
float3 haze(float2 at, float radius, float rot) {
    half4 first = behind.eval(at);
    float4 acc = float4(first);
    for (int i = 1; i < 14; i++) {
        float fi = float(i);
        float r = sqrt(fi / 13.0) * radius;
        float a = fi * 2.39996323 + rot;
        float w = 1.0 - 0.55 * (fi / 13.0);
        acc += float4(behind.eval(at + float2(cos(a), sin(a)) * r)) * w;
    }
    return acc.rgb / max(acc.a, 0.001);
}

half4 main(float2 xy) {
    float2 gl = (xy - origin - size * 0.5) / px;
    float d = outline(gl);
    float edgeAlpha = 1.0 - smoothstep(-0.35, 0.55, d);
    if (edgeAlpha <= 0.001) return half4(0.0);

    float tintDensity = optics.x;
    float coarseness = clamp(optics.y - lift * 0.05, 0.0, 1.0);
    float ior = optics.z;
    float transparency = optics.w;
    float milky = finish.x;
    float rimChalk = clamp(finish.y * (0.35 + coarseness), 0.0, 1.0);

    float bevel = max(12.0, thickness * 1.5);
    float tau = clamp(1.0 - smoothstep(0.0, bevel, -d), 0.0, 1.0);
    float meniscus = tau * tau * (3.0 - 2.0 * tau);
    float2 g = float2(
        outline(gl + float2(0.85, 0.0)) - outline(gl - float2(0.85, 0.0)),
        outline(gl + float2(0.0, 0.85)) - outline(gl - float2(0.0, 0.85)));
    float2 grad = g / max(length(g), 0.0001);

    float frostRaw = valueNoise(gl / 36.0 + float2(11.0, 4.0)) * 0.62 + valueNoise(gl / 13.0 + float2(3.0, 27.0)) * 0.38;
    float frost = smoothstep(0.72 - 0.45 * coarseness, 1.02 - 0.45 * coarseness, frostRaw + coarseness * 0.35);
    float grainAmp = mix(0.5, 1.6, frost);
    float2 sand = grain(gl);
    float3 normal = normalize(float3(
        grad * meniscus * 0.82 + sand * coarseness * (0.04 + 0.05 * meniscus),
        sqrt(max(0.06, 1.0 - meniscus * meniscus * 0.85))));

    float refract_ = (ior - 1.0) * min(thickness, 16.0) * mix(1.25, 0.22, coarseness)
        * (0.45 + 0.95 * meniscus) * (1.0 + lift * 0.18);
    float clarity = 1.0 - coarseness;
    float2 lens = -gl * (0.105 * clarity * clarity) * (ior - 1.0) / 0.54;
    float2 bend = -normal.xy * refract_ + sand * coarseness * 1.6 + lens;
    float blur = mix(0.4, 24.0, pow(coarseness, 1.35)) * px;
    float rot = hash(floor(xy) + float2(3.0, 11.0)) * 6.2831853;
    float3 light = max(toLinear(clamp(haze(xy + bend * px, blur, rot), 0.0, 1.0)), float3(0.001));
    float lum = dot(light, float3(0.2126, 0.7152, 0.0722));

    // Volume: dye pools where the piece is thick and thins toward the worn rim.
    float3 dye = clamp(toLinear(tint), float3(0.04), float3(0.98));
    float inside = max(-d, 0.0);
    float cloudA = valueNoise(gl / 46.0 + float2(3.0, 8.0));
    float cloudB = valueNoise(gl / 17.0 + float2(21.0, 5.0));
    float cloud = cloudA * 0.7 + cloudB * 0.3;
    float dome = 1.0 - exp(-inside / 62.0);
    float2 ext = size * 0.5 / px;
    float along = (gl.x / ext.x * 0.85 + gl.y / ext.y * 0.40 - 0.35) / 0.75;
    float belly = exp(-along * along) * mix(0.14, 1.0, smoothstep(0.0, 30.0, inside));
    float thick = mix(dome, belly, shard);
    float worn = 1.0 - smoothstep(0.0, 13.0, inside);
    float rimDeep = 1.0 + 0.75 * clarity * clarity * (1.0 - smoothstep(0.0, 17.0, inside));
    float pool = valueNoise(gl / 78.0 + float2(40.0, 6.0)) * 0.68 + valueNoise(gl / 29.0 + float2(2.0, 33.0)) * 0.32;
    float depth = clamp(tintDensity, 0.0, 1.9) * mix(0.22, 1.12, thick) * rimDeep
        * (0.94 + 0.12 * pool) * (0.96 + 0.08 * cloudB) * (1.18 - 0.50 * transparency);
    float3 through = light * exp(log(dye) * depth);

    float lit = dot(grad, sun);
    float lit01 = 0.5 + 0.5 * lit;

    // Scatter: a milky veil, thicker on frost patches and the worn rim.
    float milkLum = max(0.18 + 0.82 * clamp(lum * 1.5, 0.0, 1.0), max(0.34 * night, finish.w));
    float3 milk = mix(dye, float3(0.92, 0.97, 1.0), 0.58) * milkLum;
    float veil = mix(0.008, 0.22, pow(coarseness, 1.2)) + worn * rimChalk * 0.20 * (0.50 + 0.50 * lit01);
    veil = veil * (0.80 + 0.40 * cloudA) * mix(0.45, 1.25, frost) * (1.08 - 0.55 * transparency) * (1.0 + 0.55 * night)
        + milky * (0.65 + 0.35 * cloudB);
    veil *= mix(1.0, mix(0.22, 0.78, thick), shard);
    float3 body = mix(through, milk, clamp(veil, 0.0, 0.82));

    // Sand: specks, pits, clumps, and craters of mixed size.
    float n0 = hash(floor(gl));
    float spark = smoothstep(0.91, 1.0, n0);
    float pit = 1.0 - smoothstep(0.0, 0.09, n0);
    float clump = (valueNoise(gl / 2.3 + float2(5.0, 9.0)) - 0.5) + (valueNoise(gl / 5.5 + float2(21.0, 3.0)) - 0.5) * 0.9
        + (valueNoise(gl / 11.0 + float2(9.0, 41.0)) - 0.5) * 0.8;
    float salt = (n0 - 0.5) * 0.45 + clump * 0.75 - pit * 0.9;
    body *= 1.0 + salt * mix(0.01, 0.17, coarseness) * grainAmp;
    body += milk * spark * coarseness * 0.15 * grainAmp;
    float crAmp = pow(coarseness, 1.3) * 0.22 * mix(0.6, 1.4, frost);
    if (crAmp > 0.015) {
        float2 c1 = craters(gl, 8.3, 0.9, 1.9, 3.1, 0.30, 1.0);
        float2 c2 = craters(gl + float2(37.0, 11.0), 14.7, 1.8, 3.6, 9.7, 0.22, 1.3);
        float cr = c1.x * 0.65 + c2.x;
        float chalk = c1.y * 0.25 + c2.y * 0.6;
        body *= 1.0 + cr * crAmp;
        body += milk * max(cr, 0.0) * crAmp * 0.6;
        body = mix(body, milk * 1.08, clamp(chalk * pow(coarseness, 1.1) * 0.32, 0.0, 0.5));
    }

    // Broad sheen on the lit flank, soft shade on the other, a lip on wet glass.
    float sheen = clamp(lit, 0.0, 1.0) * (1.0 - smoothstep(0.0, 90.0, inside)) * (0.30 + 0.70 * coarseness);
    float shade = clamp(-lit, 0.0, 1.0) * (1.0 - smoothstep(0.0, 55.0, inside));
    body *= 1.0 - 0.10 * shade;
    body += milk * (sheen * 0.075 + meniscus * 0.03 * (0.4 + 0.6 * lit01));
    float lipT = (inside - 2.6) / 1.5;
    float lip = exp(-lipT * lipT);
    body += milk * lip * clarity * clarity * (0.30 + 0.70 * lit01) * 0.08;
    body += milk * lift * (lip * 0.10 + meniscus * 0.05 * lit01);

    // Backlight: in dark water the thick middle keeps its hue.
    float dark = 1.0 - clamp(lum * 1.6, 0.0, 1.0);
    body += dye * thick * dark * 0.17 * (0.65 + 0.35 * cloud);
    body += dye * thick * finish.z * (0.35 + 0.65 * night) * 0.45;

    float3 c = toSrgb(body * dim);
    float focus = ring * smoothstep(1.5, 2.5, inside) * (1.0 - smoothstep(5.5, 6.5, inside));
    c = mix(c, ink, focus);
    return half4(half3(c * edgeAlpha), half(edgeAlpha));
}
"""
