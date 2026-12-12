# Contributing to Veloce Music

Thank you for your interest in contributing to **Veloce Music**!

## License Agreement

Veloce Music is licensed under the **GNU General Public License v3.0 (GPL-3.0)** as a fork of [Metrolist](https://github.com/MetrolistGroup/Metrolist). By submitting a pull request, you agree that your contributions will be licensed under GPL-3.0 and that upstream copyright and attribution notices must remain intact.

## Development Guidelines

1. **Keep PRs focused:** One feature or fix per pull request.
2. **Localization:** Never hardcode user-facing UI text in Kotlin. Add base English strings to `shared/src/commonMain/composeResources/values/strings.xml` and keep locale catalogs clean.
3. **Low RAM & Performance:** Keep background animations paused when hidden or when Battery Saver is enabled; avoid heavy frameworks in `browserExtension/`.
4. **Browser Extension Policy:** Do not add ad-blocking, media downloading, or YouTube Music Premium bypasses to `browserExtension/` so it remains eligible for the Chrome Web Store and Firefox Add-ons.
5. **Verify Before Opening a PR:**
   - Android: `./gradlew :androidApp:assembleRelease :androidApp:verifyReleaseComposeResources`
   - Desktop: `./gradlew :desktopApp:compileKotlinJvm`
   - Browser Extension: `cd browserExtension && npm ci && npm run typecheck && npm run build`
