# Material Shore

Material 3 Expressive made of sea glass, for Jetpack Compose. Package `com.material.shore`.

## Map

| File in `shore/` | Holds |
|---|---|
| `Shaders.kt` | AGSL: the glass and the colored light it casts |
| `Glass.kt` | `GlassStage`, `Modifier.seaGlass`, the pre-Android 13 fallback |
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
- Colored glass takes dark ink by day and pale ink at night. Milk and Citrine keep dark ink in both.
- Text sits on `legible()` glass. Aim for 4.5:1 on small text and measure rendered pixels, because the scene shows through.
- No etched text for now.

## Code

- The constants in `Shaders.kt` are tuned as a set. Change one only with before and after renders.
- AGSL errors appear only when the shader is constructed, so a successful build proves nothing. Run the screenshot test.
- `cast` and `half` are reserved in AGSL. Arrays can't take a computed index, which is why shapes travel as a 180-pixel bitmap.
- A shape must cross any ray from its center once, or `GlassMorph` draws it wrong.
- Read animated values inside the draw lambdas of `seaGlass`, not in composition.
- `GlassLoader` holds still when system animations are off. Any new endless animation must too.

## Check a change

```
./gradlew :shore:assembleRelease :sample:assembleDebug
./gradlew :sample:recordRoborazziDebug --tests '*controls*'
```

Look at the images in `docs/screenshots`, day and night, before calling it done.
