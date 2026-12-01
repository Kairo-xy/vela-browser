<div align="center">

# Vela Browser

**A minimal, fast Android browser with a Liquid Glass look.**

Built with Kotlin, Jetpack Compose and the Android WebView.

[![CI](https://github.com/Kairo-xy/vela-browser/actions/workflows/android.yml/badge.svg)](https://github.com/Kairo-xy/vela-browser/actions/workflows/android.yml)
[![Release](https://github.com/Kairo-xy/vela-browser/actions/workflows/release.yml/badge.svg)](https://github.com/Kairo-xy/vela-browser/actions/workflows/release.yml)
[![Latest release](https://img.shields.io/github/v/release/Kairo-xy/vela-browser?label=latest)](https://github.com/Kairo-xy/vela-browser/releases/latest)
![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Compose-7F52FF?logo=kotlin&logoColor=white)

[**Download the latest APK**](https://github.com/Kairo-xy/vela-browser/releases/latest)

</div>

---

## Features

### Design
- **Liquid Glass surfaces**: pick `Liquid glass`, `Frosted` or `Solid`, with translucent gradients, glowing edges and soft shadows.
- **Minimal homepage**: left-aligned wordmark, lots of whitespace and a layered wave background that respects reduced motion.
- **Favorites grid**: add, edit, reorder and remove sites, with a friendly empty state.
- **Themes**: Light, Dark or follow the system.
- **Switchable app icons**: Shark cat, Blue cat, Big eyes cat and the pixel set.

### Browsing
- **Floating bottom toolbar**: Back, address/search pill with live progress, Reload/Stop, tab counter and menu. It respects system insets and hides when you scroll.
- **Tabs and Private mode**: two-column tab switcher, private tabs and optional tab restore on startup.
- **Search engines**: DuckDuckGo, Google, Bing, Brave, Ecosia, Startpage.
- **Mobile / Desktop site** toggle.
- **History** with search, **Favorites**, **Find in page**.
- **Downloads** through the system `DownloadManager`.
- **Ad and tracker blocking** by host.
- File upload, geolocation prompts and fullscreen video.

## Install

1. Open the [latest release](https://github.com/Kairo-xy/vela-browser/releases/latest).
2. Download the **`.apk`** file and open it on your phone.
3. Allow *Install unknown apps* if Android asks.

Release builds are signed with a fixed key, so new versions install over the old one without uninstalling.

> The debug build (`com.vela.browser.debug`) is only for development and installs next to the release app.

## Build from source

Requirements: JDK 17, Android SDK 35, Gradle 8.11+.

```bash
# Unit tests + debug APK
gradle testDebugUnitTest assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`.

### Signed release build (local)

```bash
export RELEASE_KEYSTORE_PATH=/path/to/release.jks
export RELEASE_STORE_PASSWORD=...
export RELEASE_KEY_ALIAS=...
export RELEASE_KEY_PASSWORD=...

gradle assembleRelease
```

Without these variables the release build is **unsigned** and cannot be installed.

## Automated builds (GitHub Actions)

| Workflow | When | What it does |
| --- | --- | --- |
| `android.yml` | Push / PR to `main` | Unit tests, lint, debug APK (as a build artifact only) |
| `release.yml` | Push to `main`, `v*` tags, manual | Builds, **signs and verifies** the release APK + AAB, then publishes a tagged GitHub Release marked **Latest** |

Every push to `main` creates a release tagged `v<versionName>-build.<run number>`. Pushing your own tag such as `v1.2.0` releases under that tag instead.

### Required repository secrets

Add these under **Settings > Secrets and variables > Actions**:

| Secret | Value |
| --- | --- |
| `RELEASE_KEYSTORE` | Your keystore file, base64 encoded |
| `RELEASE_STORE_PASSWORD` | Keystore password |
| `RELEASE_KEY_ALIAS` | Key alias |
| `RELEASE_KEY_PASSWORD` | Key password (same as the keystore password if you did not set a separate one) |

The older names `VELA_KEYSTORE_BASE64`, `VELA_KEYSTORE_PASSWORD`, `VELA_KEY_ALIAS` and `VELA_KEY_PASSWORD` also work.

Create the base64 value with:

```bash
base64 -w0 release.jks      # Linux
base64 -i release.jks       # macOS
```

If a secret is missing or wrong, the release workflow stops early and says which one.

## Project layout

```
app/        Android application (Compose UI, WebView, settings)
docs/       Extra documentation
.github/    CI and release workflows
```

## License

See [LICENSE](LICENSE).
