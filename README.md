# Vela Browser

A minimal, lightweight Android browser built with **Kotlin**, **Jetpack Compose**, and the Android **WebView**, featuring a **Liquid Glass** visual system, floating bottom controls, and layered ambient wave backgrounds.

## Features

- **Liquid Glass Design System**: Selectable surface styles (`Liquid glass`, `Frosted`, `Solid`) with translucent gradients, luminous edge highlights, and soft shadows.
- **Minimal Homepage**: Left-aligned wordmark, generous whitespace, layered Bezier wave background (respects reduced motion), and a customizable **Favorites** grid (add, edit, reorder, remove, and designed empty state).
- **Floating Bottom Toolbar**: Compact Safari-inspired floating bar with Back, Address/Search pill with live loading progress, Reload/Stop, Tabs counter, and Menu sheet; respects system insets and auto-hides on scroll.
- **Tabs & Private Mode**: 2-column tab switcher, Private/Incognito tabs, and optional tab restoration on startup.
- **Full Browser Capabilities**: Search engine selector (DuckDuckGo, Google, Bing, Brave, Ecosia, Startpage), Mobile/Desktop user agent toggle, Favorites, History with search, Downloads via `DownloadManager`, Find in Page, built-in Ad & Tracker host blocking, File Upload, Geolocation prompts, Fullscreen video, and Light/Dark/System themes.

## Build & Test

```bash
./gradlew testDebugUnitTest assembleDebug
```
