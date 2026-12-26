# Aesthetic Clock Widget

Ultra-lightweight Android home screen clock widget (`com.azmijuhda.aestheticclockwidget`) built with pure Android SDK APIs—zero third-party runtime dependencies and tiny APK footprint (~65 KB).

## Download & Install

**[Download Latest APK (AestheticClockWidget.apk)](https://github.com/azmijuhda/aestheticclockwidget/releases/latest/download/AestheticClockWidget.apk)** · [All Releases](https://github.com/azmijuhda/aestheticclockwidget/releases)

1. Download **`AestheticClockWidget.apk`** on your Android phone (Android 8.0+).
2. Open the downloaded `.apk` file and allow *Install unknown apps* if prompted.
3. Long-press an empty space on your Home Screen → **Widgets** → add **Aesthetic Clock**.

## Screenshots

<p align="center">
  <img src="docs/screenshot-1.png" alt="Home Screen Widget" width="240" />
  <img src="docs/screenshot-app.png" alt="App Style Picker" width="240" />
  <img src="docs/screenshot-app-settings.png" alt="App Customization Settings" width="240" />
</p>

## Clock Styles
- **Stacked Duo** — Two-row rounded digits with alternating opacity and layered depth overlap.
- **Tall Glass** — Vertically stretched condensed numerals with frosted gradient fill and luminous rim outline.
- **3D Ribbon** — Bold rounded stacked numerals shaded with sculpted directional gradients.
- **Fade Mist** — Sleek horizontal clock dissolving smoothly downward and rightward into mist.

## Features
- Live interactive preview with switchable wallpaper backdrops (*Aura*, *Sky*, *Dark*, *Mist*).
- Customizable tint colors, primary/rim opacity, fade/depth opacity, digit scale, 24h/12h format, and optional date subtitle.
- Configurable widget tap action (open Settings, open Clock app, or instant Refresh).
- Optional lightweight Real-Time Always Sync foreground service (`IMPORTANCE_MIN`) for devices with aggressive battery management.

## Requirements
- Android 8.0+ (API 26+)
- Android SDK (`build-tools/35.0.0`, `platforms/android-30`) and JDK (or Android Studio JBR) to build from source.

## Build & Install
```bash
chmod +x build.sh
./build.sh
adb install -r build/AestheticClockWidget.apk
```
