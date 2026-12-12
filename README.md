# Veloce Music

**Veloce** is an open-source, low-RAM, cross-platform YouTube Music client for **Android (Phone & Tablet)**, **Desktop (Windows, Linux, macOS)**, and **Web Browsers (Chrome, Edge, Brave, Opera, Firefox)**.

> **Open-Source Attribution & License (GPL-3.0):**
> Veloce is a modified fork of **[Metrolist](https://github.com/MetrolistGroup/Metrolist)** (which builds upon **InnerTune**) and is distributed under the **GNU General Public License v3.0** ([LICENSE](LICENSE)). Full git history, copyright notices, and upstream attributions are preserved.

---

## Highlights

- **Adaptive Multi-Platform UI** — Dedicated Phone (portrait & 2-column landscape), Tablet (3-pane shell), and Native Desktop (Windows / Linux / macOS) layouts with collapsible **Docked-to-Side** or **Floating Capsule** navigation rails.
- **Low-RAM Native Desktop Engine** — Built with Compose Multiplatform + Skia GPU rendering + native FFmpeg audio/video decoding and tuned JVM memory flags (`-Xms32m -Xmx384m`, Compact Object Headers, native heap trimming) for ~110–180 MB typical RAM usage instead of 600 MB–1.2 GB Electron shells.
- **Live Color & Surface Studio** — 10 color presets, automatic album-cover & live music-video color extraction (including monochrome/B&W cover & clip support), `Pastel / Balanced / Vivid` vibrancy, 10 surface & glass engines including GPU **Real Liquid Glass** (Android AGSL / Desktop Skia SkSL), and glass light distribution modes.
- **9 Full-Screen Ambient Visual Scenes & Calm Karaoke** — Classic, Aurora Mesh, Cosmic Starfield, Cinematic Grain, interactive **Vinyl Turntable** (DJ drag-to-scrub & hold-to-pause), brightened **Retro Cassette**, Liquid Lava, **Soundwave Horizon**, and Prism Rays, paired with word-by-word synced karaoke and music-video timing alignment.
- **3D Interactive Genre Globe** — Fibonacci 3D sphere for discovering 32+ genres with drag rotation, zoom, and one-tap **Random Genre** radio.
- **Quality Guard & Smart Mix** — Preserves YouTube Music's recommendation algorithm while letting you filter out low-view/low-like uploads, unwanted keywords, duration outliers, and consecutive artist repeats, plus 6 crossfade/mix profiles.
- **Listen Together & Collaborative Playlists** — Synchronized group listening rooms and YouTube Music collaborative playlist support.
- **7-Step Live-Preview Onboarding Wizard** — Customize language (`TR`, `EN`, `DE`, `ES`, `FR`, `RU`), theme, surface, stage, quality, and shortcuts with live audio & synced lyrics before entering the app, or start instantly with the curated preset.
- **Browser Extension (`browserExtension/`)** — Lightweight Manifest V3 extension (~25–50 MB RAM) that transforms `music.youtube.com` into the Veloce 3-pane interface with a 1-click **Veloce / Classic YT Music** toggle. Uses YouTube Music's native playback & session underneath and adheres strictly to Chrome Web Store policies (no ad-blocking, no downloading, no Premium bypass).

---

## Repository Structure

```text
veloce-music/
├── shared/              # Kotlin Multiplatform core (Veloce theme/surface engine, Settings,
│                        # Quality Guard, 6-language strings, FFmpeg desktop audio & video)
├── androidApp/          # Android Phone & Tablet client (Jetpack Compose, Media3, AGSL)
├── desktopApp/          # Native Windows, Linux & macOS client (Compose Desktop, Skia SkSL)
├── browserExtension/    # Chrome / Edge / Brave / Firefox Manifest V3 extension (TypeScript)
├── listenTogetherProto/ # Listen Together protocol definitions
├── opusDecoder/         # Vendored Media3 / libopus JNI decoder
├── docs/                # Architecture & build documentation
├── LICENSE              # GNU General Public License v3.0
└── .github/workflows/   # Automated multi-platform CI & GitHub Releases
```

---

## Installation

Download pre-built binaries for your platform from the **[GitHub Releases](https://github.com/fawpie/veloce-music/releases)** page:

| Platform | Package | Notes |
| --- | --- | --- |
| **Android (Phone & Tablet)** | `Veloce-Android-*.apk` | Android 8.0+ (AGSL Real Liquid Glass requires Android 13+) |
| **Windows (x64)** | `Veloce-Desktop-Windows-*.zip` | Extract & run `Veloce` / `Metrolist`. Unsigned open-source build: click *More info → Run anyway* if Windows SmartScreen prompts. |
| **macOS (Apple Silicon)** | `Veloce-Desktop-macOS-*.dmg` | Drag to Applications. Unsigned open-source build: right-click → *Open* (or `xattr -cr`) on first launch. |
| **Linux (x64)** | `Veloce-Desktop-Linux-*.AppImage` | `chmod +x Veloce-*.AppImage && ./Veloce-*.AppImage` |
| **Chrome / Edge / Brave / Opera** | `veloce-extension-chrome-*.zip` | Unzip → open `chrome://extensions` → enable *Developer mode* → *Load unpacked*. |
| **Firefox** | `veloce-extension-firefox-*.zip` | Open `about:debugging#/runtime/this-firefox` → *Load Temporary Add-on* (select `manifest.json`). |

---

## Building from Source

### Prerequisites
- **JDK 21+** (Android & Desktop Gradle builds)
- **Android SDK** (for `:androidApp`)
- **Node.js 20+ & npm** (for `browserExtension/`)

### Commands

```bash
# Android Release APK
./gradlew :androidApp:assembleRelease :androidApp:verifyReleaseComposeResources

# Desktop (run directly on Windows / macOS / Linux)
./gradlew :desktopApp:run

# Desktop Packaging
./gradlew :desktopApp:assembleWindowsRelease   # Windows portable zip
./gradlew :desktopApp:packageReleaseDmg        # macOS DMG (on macOS)
./scripts/build_appimage.sh                    # Linux AppImage (on Linux)

# Browser Extension (Chrome + Firefox MV3)
cd browserExtension
npm ci
npm run build
```

---

## Summary of Modifications over Upstream Metrolist

Per **GPL-3.0 Section 5(a)**, the primary modifications introduced in **Veloce Music** include:
- Complete Veloce UI redesign across Android (Phone + Tablet) and Desktop (`androidApp/.../veloce/`, `desktopApp/.../veloce/`), including 3-pane adaptive shells, Docked & Floating Capsule navigation rails, and the 7-step live-preview onboarding wizard.
- Unified Veloce Theme, Surface & Glass Engine (`VeloceThemeEngine.kt`, `VeloceSurface.kt`, `VeloceThemeStudio.kt`) with 10 surfaces, GPU liquid glass (AGSL & Skia SkSL), live music-video color extraction, and monochrome B&W cover/video support.
- 9 Full-Screen Ambient Visual Scenes (including interactive Vinyl Turntable, Retro Cassette, and Soundwave Horizon) and calm word-by-word synced karaoke.
- Interactive 3D Fibonacci Genre Globe, Quality Guard radio filter (`QualityGuard.kt`), and Smart Mix presets.
- Full 6-language Veloce localization (`TR`, `EN`, `DE`, `ES`, `FR`, `RU`).
- Standalone Manifest V3 Browser Extension (`browserExtension/`) for `music.youtube.com`.

---

## License & Credits

- **License:** [GNU General Public License v3.0 (GPL-3.0)](LICENSE)
- **Upstream Base:** [Metrolist](https://github.com/MetrolistGroup/Metrolist) & [InnerTune](https://github.com/z-huang/InnerTune)
- **Synced Lyrics (Browser Extension):** Optional public lookup via [LRCLIB](https://lrclib.net/)

All third-party trademarks (YouTube, YouTube Music, Google, Chrome, Firefox, Spotify) belong to their respective owners. Veloce is an independent open-source project and is not affiliated with or endorsed by Google LLC.
