# Veloce for YouTube Music (Browser Extension)

Lightweight, Chrome Web Store compliant Manifest V3 browser extension for Chrome, Edge, Brave, Opera, and Firefox that transforms `https://music.youtube.com` into the 3-pane **Veloce Web Experience**.

## Build & Package

```bash
npm install
npm run typecheck
npm run build
```

Outputs:
- `dist/chrome/` & `dist/veloce-extension-chrome.zip` — Chromium (Chrome / Edge / Brave / Opera)
- `dist/firefox/` & `dist/veloce-extension-firefox.zip` — Firefox MV3

## Install Locally

- **Chrome / Edge / Brave / Opera:** Open `chrome://extensions`, enable **Developer mode**, click **Load unpacked**, and select `browserExtension/dist/chrome`.
- **Firefox:** Open `about:debugging#/runtime/this-firefox`, click **Load Temporary Add-on…**, and select `browserExtension/dist/firefox/manifest.json`.
