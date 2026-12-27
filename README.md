# Material Shore

Material 3 Expressive, made of sea glass. For Jetpack Compose.

| Day | Night |
|---|---|
| ![Tides, day](docs/screenshots/tides-day.png) | ![Tides, night](docs/screenshots/tides-night.png) |
| ![Controls, day](docs/screenshots/controls-day.png) | ![Controls, night](docs/screenshots/controls-night.png) |

Each piece shows the scene behind it, blurred by frost, bent at the edge and colored by its dye. The shapes come from Material's own library and melt into each other on its expressive springs.

Press a piece and it gets wet, so it clears. There is no ripple.

## Use it

Build the library:

```
./gradlew :shore:assembleRelease
```

Copy `shore/build/outputs/aar/shore-release.aar` into your app's `libs` folder and add:

```kotlin
implementation(files("libs/shore-release.aar"))
implementation("androidx.compose.material3:material3:1.6.0-alpha03")
implementation("androidx.compose.foundation:foundation:1.14.0-alpha03")
implementation("androidx.graphics:graphics-shapes:1.1.0")
```

These Compose versions need `compileSdk` 37.2 and Android Gradle Plugin 9.4 or newer.

Glass needs something to look through, so put your screen on a stage:

```kotlin
ShoreTheme {
    GlassStage(scene = { Image(photo, null, Modifier.matchParentSize(), contentScale = ContentScale.Crop) }) {
        GlassButton("Dive in", onClick = { }, icon = waves)
    }
}
```

Any element can be glass:

```kotlin
val morph = rememberGlassMorph(MaterialShapes.Circle, MaterialShapes.Cookie9Sided)
Box(Modifier.size(96.dp).seaGlass({ GlassColor.Cobalt }) { morph.at(progress.value) })
```

## What's in it

- **Actions:** `GlassButton` in five sizes, `GlassIconButton`, `GlassSplitButton`, `GlassButtonGroup`, `GlassFabMenu`
- **Input:** `GlassSwitch`, `GlassSlider`
- **Layout:** `GlassCard`, `GlassListItem`, `GlassNavBar`, `GlassToolbar`, and `Modifier.sceneFade` for lists that scroll under a bar
- **Progress:** `GlassLoader`
- **Colors:** Seafoam, Cobalt, Amber, Lavender, Rose, Kelp, Milk, Obsidian, Ember, Citrine
- **Wear:** `ShoreTheme(wear = …)` goes from `Wear.Fresh`, clear and wet, to `Wear.Beached`, sanded nearly white

![Shapes](docs/screenshots/shapes-day.png)

## Limits

- Real glass needs Android 13. Older versions, back to Android 8, get a flat translucent fill.
- The shader is heavy. On a budget phone with a Helio G80, a debug build scrolled at about 12 frames per second. The release build hasn't been timed yet.
- Glass shows the scene, not other glass. A button on a card looks through both.
- Text contrast depends on your scene. Check it over your brightest and darkest areas.

## Work on it

The sample app is in `sample`, and there is an APK in [Releases](https://github.com/walsoup/material-shore/releases). Redraw the screenshots, without a device, with:

```
./gradlew :sample:recordRoborazziDebug
```

It draws on the CPU and takes 20 to 30 minutes. Add `--tests '*tides*'` for one screen.

The code is under the [MIT License](LICENSE). The font is Google Sans Flex, under the [SIL Open Font License](licenses/GoogleSansFlex-OFL.txt).
