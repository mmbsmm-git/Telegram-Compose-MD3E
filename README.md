# TG Compose (MD3E / Miuix)

An experimental, from-scratch Telegram client shell built on Jetpack Compose.
This is **not** a fork of the official Telegram Android app — the official client
is a pure View/Java codebase with its own `.attheme` engine, so MD3 Expressive
and Miuix (both Compose design systems) can only be real, switchable themes in
a separate Compose project.

> Status: **UI / theme scaffold**. Chat data comes from a demo gateway.
> TDLib `.so` + auth flow are the next step (see `tdlib/TdlibGateway.kt`).

## What is implemented

- **Two real design systems, switchable at runtime**
  - `MD3E`: `MaterialTheme` from compose-material3 1.5.0, expressive shape scale,
    expressive typography, segmented buttons, filter chips, large top app bar.
  - `Miuix`: `MiuixTheme` + `ThemeController` from miuix 0.9.2, with
    `Scaffold` / `SmallTopAppBar` / `Card` / `SwitchPreference` (HyperOS look).
- **Monet (莫奈取色)**
  - Android 12+ wallpaper dynamic colour: `dynamicLightColorScheme` /
    `dynamicDarkColorScheme` for MD3E, `ColorSchemeMode.MonetSystem` with
    `keyColor = null` for Miuix.
  - Below API 31 it automatically falls back to the built-in palettes.
  - Built-in palettes can also seed Miuix's Monet engine through `keyColor`,
    so the 7 presets work in both styles.
- **7 built-in palettes** — 奶油蓝 `cream`, 樱花粉 `sakura`, 抹茶绿 `matcha`,
  海盐蓝 `ocean`, 橘子汽水 `sunset`, 薰衣草 `lavender`, 燕麦极简 `oat`.
  Concrete hex values were filled in from each preset's paper colour and its
  described main/secondary accent; adjust `theme/Palette.kt` if you have the
  original swatch list.
- **ColorBlender-style harmony** — `CLASSIC` / `ANALOGUE` / `COMPLEMENTARY` /
  `TRIADIC` / `SPLIT_COMPLEMENTARY` / `SQUARE` derive a six-swatch harmony from
  one base colour for the MD3E scheme.
- Dark mode (follow system or forced), preferences persisted with DataStore.
- GitHub Actions builds `:app:assembleDebug`, uploads the APK and build log,
  and posts failing logs to an issue automatically.

## Build

JDK 17, Android SDK 37 (build-tools 36.0.0), Gradle 9.4.1.

```bash
gradle :app:assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`.
The wrapper properties are present; run `gradle wrapper` once to generate the
wrapper jar if you prefer `./gradlew`.

## Versions

| | |
|---|---|
| AGP | 9.1.1 (内置 Kotlin) |
| Kotlin | 2.3.20 |
| Compose BOM | 2026.05.01 |
| material3 | 1.5.0 |
| miuix | 0.9.2 |
| compileSdk / minSdk | 37 / 26 |

## Notes

Unofficial project. Per Telegram's source guidelines, obtain your own `api_id`,
do not use the Telegram name or paper-plane logo for a published app, and keep
your source published. TDLib is licensed under Boost 1.0; miuix is Apache-2.0.

## License

Apache-2.0 (see LICENSE).
