# The Wild Sovereign — Website & Android Launcher APK

Official download site and signed Android launcher APK for **The Wild Sovereign** (*காட்டின் சக்கரவர்த்தி — வீரப்பன்*), published on Unity Play as *The Wild Sovergin* (`abishekmani215`).

- **Unity Play URL:** https://play.unity.com/en/games/e91747ca-2989-440f-af73-a5673edc216c/the-wild-sovergin
- **Engine:** Unity Spark Beta (WebGPU web build)
- **APK Output:** `website/downloads/TheWildSovereign-v1.0.0.apk` (177 KB, signed v2/v3)
- **SHA-256:** `452989bab587059304c1cf5fb8e324c72ca44df3000f329c6058b559583b4619`

## Why a Launcher APK?

Unity Spark Beta currently publishes web builds only (no direct native Unity Editor or Android APK export). This Android app (`com.abishek.thewildsovereign`) provides a dedicated home-screen icon and opens the official Unity Play build in **Chrome Custom Tabs** (recommended for WebGPU support), with an in-app `WebView` fallback.

## Project Layout

- `android/` — Android source (`MainActivity.java`, `WebViewActivity.java`), manifest, resources, and mipmap icons
- `build_apk.sh` — Reproducible build script using `aapt2`, `javac`, `d8`, `zipalign`, and `apksigner`
- `website/` — Static game download website (`index.html`, `styles.css`, `app.js`, `assets/`, `downloads/`)

## Rebuild the APK

```bash
./build_apk.sh
```

> Keep your signing keystore (`android/the-wild-sovereign.jks`) private and never commit it to a public repository. It is ignored via `.gitignore`.
