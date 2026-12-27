# Material Shore

Material 3 Expressive made of sea glass, for Jetpack Compose. Package `com.seaglass.shore`.

## Map

| File in `shore/` | Holds |
|---|---|
| `Shaders.kt` | AGSL: the glass and the colored light it casts |
| `Grit.kt` | Noise tiles baked once: clouds, pits, sand |
| `Stills.kt` | Blurred bitmaps of a scene that holds still |
| `Glass.kt` | `GlassStage`, `Modifier.seaGlass`, `Modifier.sceneFade`, the pre-Android 13 fallback |
| `Shape.kt` | `GlassShape`, `GlassMorph` |
| `Material.kt` | `GlassColor`, `GlassCut`, `Wear`, the optics |
| `Controls.kt` | Components |
| `Theme.kt` | `ShoreTheme`, type, the Material color scheme |

`sample/` is the demo app and the screenshot test.

## Design

- It must look like sea glass: frosted, pitted, dyed through, over a scene worth seeing. Never an opaque fill or a flat blur card.
- Follow Material 3 Expressive for sizes, shapes and roles. Take shapes from `MaterialShapes` and motion from `MaterialTheme.motionScheme`.
- Spatial springs may bounce. Color, wear and light may not; use the effects specs.
- A press wets the glass, so it clears. It never fades or ripples.
- Colored glass takes dark ink by day and pale ink at night. Citrine glows, so it keeps dark ink in both.
- Text sits on `legible()` glass. Aim for 4.5:1 on small text and measure rendered pixels, because the scene shows through.
- No etched text for now.

## Code

- The constants in `Shaders.kt` are tuned as a set. Change one only with before and after renders.
- AGSL errors appear only when the shader is constructed, so a successful build proves nothing. `ShaderTest` compiles both shaders in seconds; the screenshot test shows how they look.
- `cast` and `half` can't be variable names in AGSL. Arrays can't take a computed index, which is why shapes travel as a 180-pixel bitmap.
- A shape must cross any ray from its center once, or `GlassMorph` draws it wrong.
- Read animated values inside the draw lambdas of `seaGlass`, not in composition.
- Each piece keeps its last drawing until its `Look` changes. Anything new that affects how a piece looks belongs in `Look`, or it won't redraw.
- Glass draws two ways: in one pass over a bitmap from `Stills`, or in three over a layer while the scene moves. Keep them looking the same.
- In the glass shader, positions are `float` and everything else is `half`, which is cheaper on phone GPUs. A `half` overflows past 65504.
- Judge speed on a phone with `:sample:assembleRelease`. A debug build is slower.
- A piece that resizes while you use it, like a slider half, takes a `GlassSlab`, so its texture stays put.
- `GlassLoader` holds still when system animations are off. Any new endless animation must too.

## Check a change

```
./gradlew :shore:testDebugUnitTest :shore:assembleRelease :sample:assembleDebug
./gradlew :sample:recordRoborazziDebug --tests '*controls*'
```

Look at the images in `docs/screenshots`, day and night, before calling it done.
