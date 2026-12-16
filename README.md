<div align="center">

<img src="desktopApp/src/desktopMain/resources/logo.png" alt="Veloce Logo" width="112" height="112" />

# Veloce

**A cross-platform, open-source YouTube Music client with an adaptive 3-pane interface, live dynamic color engine, synced karaoke, 3D Genre Globe, and an optional MV3 browser extension.**

[![Latest Release](https://img.shields.io/github/v/release/fawpie/veloce-music?style=flat-square&color=d97a82&label=release)](https://github.com/fawpie/veloce-music/releases/latest)
[![Build Status](https://img.shields.io/github/actions/workflow/status/fawpie/veloce-music/veloce-release.yml?style=flat-square&label=multi-platform%20ci)](https://github.com/fawpie/veloce-music/actions/workflows/veloce-release.yml)
[![License: GPL v3](https://img.shields.io/badge/license-GPL--3.0-blue.svg?style=flat-square)](LICENSE)
[![Platforms](https://img.shields.io/badge/platforms-Android%20%7C%20Windows%20%7C%20Linux%20%7C%20macOS%20%7C%20Web%20Ext-24292e?style=flat-square)](#platforms--downloads)

<br />

<img src="docs/screenshots/veloce-tablet-main.png" alt="Veloce 3-Pane Adaptive Workspace with Live Video & Synced Karaoke" width="960" />

</div>

---

## Visual Tour

<table>
  <tr>
    <td width="50%" align="center">
      <img src="docs/screenshots/veloce-fullscreen-stage.png" alt="Veloce Split Fullscreen Stage with Song/Video Toggle and Karaoke Lyrics" />
      <br />
      <sub><strong>Fullscreen Stage</strong> — Song/Video switch, MV sync badge, and calm word-by-word karaoke</sub>
    </td>
    <td width="50%" align="center">
      <img src="docs/screenshots/veloce-genre-globe.png" alt="Veloce 3D Genre Globe covering 173 regional genres" />
      <br />
      <sub><strong>3D Genre Globe</strong> — Explore 173 regional music genres on an interactive globe or galaxy view</sub>
    </td>
  </tr>
  <tr>
    <td width="50%" align="center">
      <img src="docs/screenshots/veloce-tablet-main.png" alt="Veloce 3-Pane Home Workspace" />
      <br />
      <sub><strong>3-Pane Adaptive Workspace</strong> — Collapsible rail, native YouTube Music feed, and live Now Playing stage</sub>
    </td>
    <td width="50%" align="center">
      <img src="docs/screenshots/veloce-settings.png" alt="Veloce Settings Studio with Live Theme Preview" />
      <br />
      <sub><strong>Settings Studio</strong> — Real-time preview for color engines, glass surfaces, layouts, and gestures</sub>
    </td>
  </tr>
</table>

---

## Platforms & Downloads

Download prebuilt binaries and extension packages from the [**GitHub Releases**](https://github.com/fawpie/veloce-music/releases/latest) page:

| Platform | Package Format | Architecture / Engine | Notes |
| --- | --- | --- | --- |
| **Android** (Phone & Tablet) | `.apk` (R8-optimized release) | Kotlin + Jetpack Compose + Media3 | Auto-detects phone vs. tablet layout with manual override in Settings |
| **Windows** | Setup Installer (`.exe`) & Portable `.zip` | Compose Multiplatform (JVM 25 + Skiko) | Inno Setup installer (Desktop & Start Menu shortcuts) + portable archive with bundled FFmpeg & WebView2 login helper |
| **Linux** | `.AppImage` & `.deb` | Compose Multiplatform (JVM 25 + Skiko) | Portable x64 AppImage + Debian/Ubuntu `.deb` installer with bundled FFmpeg |
| **macOS** | `.dmg` | Compose Multiplatform (JVM 25 + Skiko) | Apple Silicon (`arm64`) native disk image |
| **Chrome / Edge / Brave** | `veloce-extension-chrome.zip` | Manifest V3 (Pure TypeScript + esbuild) | Full Veloce 3-pane workspace, 3D Globe & Studio natively on `music.youtube.com` (~104 KB packaged) |
| **Firefox** | `veloce-extension-firefox.zip` | Manifest V3 (`browser_specific_settings`) | Same zero-framework engine built for Firefox |

---

## Core Features

### Adaptive 3-Pane Interface (Phone, Tablet & Desktop)
- **Unified spatial model:** Collapsible floating or docked navigation rail on the left, main browse/search/library canvas in the center, and an expandable live Now Playing stage on the right.
- **Faithful YouTube Music recommendations:** Preserves YouTube Music's native recommendation ranking and Speed Dial on Home while letting you layer optional filters on top.
- **Automatic device layout detection:** Automatically adapts between Phone and Tablet/Desktop layouts, with a manual interface switch in Settings.

### Live Dynamic Color & Surface Engine
- **Three color sources:** Curated presets, custom accent picker, or **Dynamic Artwork Color** derived live from the current track.
- **Live Music Video color sampling:** Optionally samples frames from playing music videos to tint ambient glows and backdrops in real time.
- **Monochrome-aware extraction:** Detects black-and-white / neutral album artwork so monochrome covers never bleed artificial blue or magenta tints.
- **10 UI surface styles:** Includes Matte, Frosted, Smoked, Obsidian, and GPU-accelerated **Liquid Glass** surfaces with adjustable light dispersion.

### Fullscreen Stage, Interactive Scenes & Calm Karaoke
- **9 visual stage scenes:** Classic, Ambient Glow, **Interactive Vinyl Turntable** (touch & drag to scrub, hold to pause), **Retro Cassette**, Aurora Borealis, Starfield, Neon Grid, Prism Waves, and Soundwave Horizon.
- **Word-by-word karaoke:** Smooth, low-blur word highlighting engineered for readability without distracting glow artifacts.
- **Music Video sync awareness (`MV` badge):** Tracks timing offsets between studio audio tracks and longer official music videos so synced lyrics stay aligned.
- **Song / Video instant toggle:** Switch seamlessly between audio cover artwork and official music video inside both the right-hand side stage and fullscreen player.

### 3D Genre Globe & Quality Guard
- **Interactive 3D Genre Globe:** Spin and zoom across **173 global music genres** mapped onto regional parcels (World Map & Galaxy views), or hit **Play Random Genre** for instant discovery.
- **Quality Guard:** Optional filter layered on top of YouTube Music's algorithm to skip low-engagement or low-view tracks without breaking recommendation variety.
- **Battery & Data Saver:** Reduces heavy backdrop animations and live video sampling when enabled.

### Social & Customization
- **Listen Together:** Synchronized listening sessions with friends over the built-in Listen Together protocol.
- **Collaborative Playlists:** Create or convert playlists for shared curation.
- **7-Step Guided Onboarding:** Interactive first-run studio with live preview audio so you can dial in language, theme, surface, layout, stage scene, playback, and gestures before landing on Home.
- **Platform-aware gesture shortcuts:** Separate gesture mappings for Phone and Tablet modes so unsupported gestures are never exposed on the wrong form factor.

### Lightweight MV3 Browser Extension
- Located in [`browserExtension/`](browserExtension/), built in pure TypeScript + esbuild with **zero runtime UI frameworks** (no React/Vue/Electron overhead).
- Enhances `https://music.youtube.com/*` directly with Veloce's dynamic artwork theming, compact glass surfaces, synced stage controls, and low memory overhead.
- Packaged cleanly for Chrome Web Store and Firefox Add-ons compliance (no remote code execution, minimal host permissions scoped strictly to `music.youtube.com`).

---

## Project Architecture

```text
veloce-music/
├── androidApp/            # Android phone & tablet client (Jetpack Compose, Media3, Material 3)
├── desktopApp/            # Native Windows, Linux & macOS client (Compose Multiplatform JVM)
│   └── src/jvmMain/kotlin/com/metrolist/desktop/veloce/
├── shared/                # Shared Kotlin Multiplatform logic, InnerTube client, models & strings
├── browserExtension/      # Manifest V3 Chrome & Firefox extension (TypeScript + esbuild)
├── listenTogetherProto/   # Protobuf schema generation for Listen Together rooms
├── opusDecoder/           # Vendored Media3/libopus JNI decoder for Android ARM ABIs
└── .github/workflows/     # Multi-platform release pipeline (Android, Win, Linux, macOS, MV3)
```

---

## Building From Source

### Prerequisites
- **JDK 25** (Adoptium / Corretto) for Android & Desktop Gradle builds
- **Android SDK** (compileSdk 36) for `androidApp`
- **Node.js 20+** and `npm` for `browserExtension`

### 1. Clone the Repository
```bash
git clone https://github.com/fawpie/veloce-music.git
cd veloce-music
```

### 2. Android (Debug or Release APK)
```bash
# Compile & assemble a debug APK
./gradlew :androidApp:assembleFossDebug

# Assemble an R8-optimized release APK
./gradlew :androidApp:assembleFossRelease
```
> **Release signing:** For custom release keys, create a gitignored `keystore.properties` file in the repository root with `storeFile`, `storePassword`, `keyAlias`, and `keyPassword` (or pass `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` as environment variables). If omitted, Gradle falls back to the local debug keystore.

### 3. Native Desktop (Windows, Linux, macOS)
```bash
# Run Veloce Desktop directly from source
./gradlew :desktopApp:run

# Package native platform distributables
./gradlew :desktopApp:packageDistributionForCurrentOS

# Or target a specific package format:
./gradlew :desktopApp:createDistributable   # Windows portable directory
./gradlew :desktopApp:packageReleaseDeb     # Linux Debian/Ubuntu .deb installer
./gradlew :desktopApp:packageAppImage       # Linux AppImage (requires appimagetool / fuse)
./gradlew :desktopApp:packageDmg            # macOS DMG (Apple Silicon / Intel)
```
> **Audio playback on desktop:** Desktop builds bundle FFmpeg binaries via the `prepareDesktopFfmpeg` Gradle task. See `.github/workflows/veloce-release.yml` for the exact CI flags used for each OS.

### 4. Browser Extension (Chrome & Firefox)
```bash
cd browserExtension
npm ci
npm run typecheck
npm run build
```
Compiled outputs are written to:
- `browserExtension/dist/chrome/` and `browserExtension/dist/veloce-extension-chrome.zip`
- `browserExtension/dist/firefox/` and `browserExtension/dist/veloce-extension-firefox.zip`

**Load unpacked in Chrome / Edge / Brave:**
1. Open `chrome://extensions`
2. Enable **Developer mode** (top right)
3. Click **Load unpacked** and select `browserExtension/dist/chrome`
4. Open [music.youtube.com](https://music.youtube.com) — Veloce activates automatically.

**Load temporarily in Firefox:**
1. Open `about:debugging#/runtime/this-firefox`
2. Click **Load Temporary Add-on...** and select `browserExtension/dist/firefox/manifest.json`

---

## Open-Source License & Attribution

Veloce is free and open-source software licensed under the **GNU General Public License v3.0 (GPL-3.0)**. See [`LICENSE`](LICENSE) for full terms.

Veloce is an independent fork and cross-platform evolution built on the foundation of:
- [**Metrolist**](https://github.com/MetrolistGroup/Metrolist) — Upstream YouTube Music client architecture, InnerTube integration, and Listen Together protocol (full upstream git commit history is preserved in this repository).
- [**InnerTune**](https://github.com/z-huang/InnerTune) — Original open-source Material 3 YouTube Music Android client.

All upstream copyright notices, license headers, and commit provenance remain intact in accordance with GPL-3.0.

---

## Disclaimer

Veloce is an independent, community-developed client and is **not affiliated with, endorsed by, or sponsored by Google LLC or YouTube**. All trademarks, album artwork, and streaming content belong to their respective copyright holders.
