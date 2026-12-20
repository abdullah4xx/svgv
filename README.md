<div align="center">

<p align="center">
  <strong>English</strong> · <a href="README.ar.md">العربية</a> · <a href="docs/index.html">Live Website</a>
</p>

<img src="assets/brand/svgv-banner.svg" width="100%" alt="SVGV — SVG Viewer Banner" />

<br/><br/>

[![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B%20(API%2024%2B)-3DDC84?style=flat-square&logo=android&logoColor=white)](https://android.com)
[![Language](https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![UI](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Theme](https://img.shields.io/badge/Theme-Permanent%20Dark-101010?style=flat-square)](https://m3.material.io)
[![Storage](https://img.shields.io/badge/Storage-SAF%20(Zero%20Permissions)-D0F36A?style=flat-square&labelColor=171717&color=D0F36A)](https://developer.android.com/guide/topics/providers/document-provider)
[![Network](https://img.shields.io/badge/Network-100%25%20Offline-00C853?style=flat-square)](https://github.com)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue?style=flat-square)](LICENSE)

<p align="center">
  <strong>A lightweight, permanent dark-mode native Android application for viewing, exploring, and inspecting local SVG vector graphics with precision and complete offline privacy.</strong>
</p>

<p align="center">
  <a href="#overview">Overview</a> •
  <a href="#core-features">Core Features</a> •
  <a href="#product-showcase">Screenshots</a> •
  <a href="#svg-capabilities">SVG Engine</a> •
  <a href="#privacy--security">Privacy</a> •
  <a href="#technical-architecture">Architecture</a> •
  <a href="#getting-started">Getting Started</a>
</p>

</div>

---

## Overview

**SVGV** is engineered to do one specific job exceptionally well: provide a distraction-free, fluid, and privacy-preserving experience for opening, browsing, and inspecting SVG files on Android.

Rather than trying to be a complex vector editor or a generic file manager, SVGV focuses on visual fidelity and viewing ergonomics:
- **Calibrated Dark Experience**: Permanent dark theme (`#101010`) prevents white glare and makes your vector artwork the brightest object on screen.
- **Precision Canvas**: Smooth pinch-to-zoom from `0.5×` up to `16×`, double-tap reset, fluid panning, and an instant toggle between solid dark and checkerboard transparency backdrops.
- **Hybrid Motion Playback**: Renders standard static SVGs via AndroidSVG, while seamlessly playing animated SVGs (SMIL & CSS `@keyframes`) with built-in Play/Pause controls.
- **Privacy by Design**: Operates entirely offline with **zero broad media permissions**, using Android's native Storage Access Framework (SAF) to access only the files and folders you choose.

> **Scope Note**: SVGV is an **SVG Viewer**, not an SVG Editor. It does not convert or edit SVG markup, run cloud sync, or export raster formats.

---

## Product Showcase

<div align="center">
  <table>
    <tr>
      <td width="25%" align="center">
        <img src="assets/screenshots/svgv-home-screen.svg" width="100%" alt="SVGV Home Screen" /><br/>
        <strong>Library &amp; Linked Folders</strong>
      </td>
      <td width="25%" align="center">
        <img src="assets/screenshots/svgv-viewer-screen.svg" width="100%" alt="SVGV Viewer Screen" /><br/>
        <strong>Precision 16× Viewer</strong>
      </td>
      <td width="25%" align="center">
        <img src="assets/screenshots/svgv-inspector-screen.svg" width="100%" alt="SVGV File Information Sheet" /><br/>
        <strong>Technical Inspector</strong>
      </td>
      <td width="25%" align="center">
        <img src="assets/screenshots/svgv-search-screen.svg" width="100%" alt="SVGV Search Screen" /><br/>
        <strong>Real-time File Search</strong>
      </td>
    </tr>
  </table>
</div>

---

## Core Features

### 1. Precision Vector Canvas
- **Fluid Zoom Range**: Zoom from `0.5×` (overview) up to `16×` (sub-pixel path inspection).
- **Double-Tap Focus**: Smart double-tap toggles between `2.5×` focal magnification and full-screen fit.
- **Edge-to-Edge Tap**: Tap anywhere on the canvas to hide UI controls for an uninterrupted, full-screen vector display.
- **Dual Backdrops**: Switch effortlessly between calibrated matte dark (`#101010`) and a high-contrast checkerboard backdrop to evaluate transparent shapes and negative space.

### 2. Hybrid Motion Playback
- **SMIL Animation**: Plays `<animate>`, `<animateTransform>`, `<animateMotion>`, `<animateColor>`, and `<set>` tags.
- **CSS Motion**: Supports CSS `@keyframes` and `animation` declarations inside `<style>` blocks.
- **Playback Controls**: Features an instant Play/Pause toggle in the floating control pill and a prominent `• Animated` badge in the top bar.

### 3. Local Library & Folder Management
- **Single File Import**: Pick and inspect individual `.svg` files from local device storage, Downloads, Google Drive, or SD cards.
- **Linked Folders**: Select an entire directory (e.g. `Assets/Icons/`) via SAF to automatically scan, index, and preview all SVG files inside.
- **Quick Filters**: Instantly switch views between **All**, **Recent**, and **Favorites**.
- **Sorting Options**: Sort your files by **Most Recent**, **Name (A–Z)**, **Size**, or **Date Modified**.

### 4. Technical File Inspector
The slide-up **File Information Sheet** analyzes vector metadata directly from the source XML:
- Exact file size in bytes and kilobytes
- Declared SVG dimensions (`width` × `height`)
- `viewBox` coordinates and aspect ratio (e.g. `16:9`, `1:1`, `4:3`)
- Total vector node count (paths, polygons, rects, circles)
- Playback capability (`Static` vs. `Animated`)
- Local privacy verification indicator

### 5. Seamless Android Intent Integration
- **`ACTION_VIEW`**: Tap any `.svg` file in Files by Google, Solid Explorer, WhatsApp, or Chrome to open it immediately in SVGV.
- **`ACTION_SEND`**: Share an SVG file directly to SVGV from any app's share sheet.

---

## SVG Engine & Technical Capabilities

SVGV uses a multi-layered rendering pipeline designed for security, accuracy, and performance:

```
                      ┌───────────────────────────────────────┐
                      │    Incoming .svg (File / Intent)      │
                      └──────────────────┬────────────────────┘
                                         │
                                         ▼
                      ┌───────────────────────────────────────┐
                      │        SvgCssSanitizer.kt             │
                      │  • Strips CSS comments & @import      │
                      │  • Cleans CSS custom properties       │
                      │  • Resolves @media prefers-color      │
                      └──────────────────┬────────────────────┘
                                         │
                        Is SMIL / CSS keyframes present?
                                         │
                        ┌────────────────┴────────────────┐
                        │                                 │
                   NO (Static)                       YES (Motion)
                        │                                 │
                        ▼                                 ▼
         ┌─────────────────────────────┐   ┌─────────────────────────────┐
         │     AndroidSVG 1.4 AAR      │   │   SvgAnimationHelper.kt     │
         │  • Direct Canvas hardware   │   │  • Strict offline CSP       │
         │  • Anti-aliased vector paths│   │  • Strips <script> & on*    │
         │  • Linear & Radial Gradients│   │  • Blocks external href     │
         │  • ClipPaths, Masks, Groups │   │  • Isolated WebView canvas  │
         └─────────────────────────────┘   └─────────────────────────────┘
```

| Capability | Implementation Status | Notes |
| :--- | :---: | :--- |
| **Basic Shapes** (`rect`, `circle`, `path`, `polygon`, `line`) | Implemented | Rendered with hardware acceleration |
| **Gradients & Patterns** (`linearGradient`, `radialGradient`) | Implemented | Supported across fills and strokes |
| **Clipping & Masking** (`clipPath`, `mask`) | Implemented | Handled cleanly by AndroidSVG |
| **SMIL Motion** (`<animate>`, `<animateTransform>`, etc.) | Implemented | Executed in hardened, JS-disabled container |
| **CSS Keyframes** (`@keyframes spin { ... }`) | Implemented | Preserved and sanitized for smooth playback |
| **Inline Scripting** (`<script>`, `onload`, `onclick`) | **Blocked & Stripped** | Neutralized before parsing for device security |
| **External Network URLs** (`http://`, `https://`, `@import`) | **Blocked** | External requests return `403 Forbidden` |
| **Vector Editing / Conversion / Export** | *Out of Scope* | SVGV is strictly an offline viewer |

---

## Privacy & Security

1. **Zero Broad Media Permissions**:
   SVGV does **not** declare or request `READ_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`, or any storage permissions. File access is granted solely through Android's system document picker.
2. **Zero Internet Permission**:
   The app's `AndroidManifest.xml` does **not** declare `android.permission.INTERNET`. It cannot send telemetry, upload artwork, or communicate with external servers.
3. **Hardened XML Parser**:
   Entity expansion (XXE) and external DTDs are disabled to protect against crafted XML payloads.
4. **Offline Content Security Policy**:
   When playing animated SVGs, the playback environment enforces `default-src 'none'; style-src 'unsafe-inline'; img-src data:;` and blocks JavaScript execution.

---

## Technical Architecture

SVGV is built using modern, production-grade Android architectural patterns:

- **Language**: Kotlin 2.0+ with strict null-safety and Coroutines
- **UI Toolkit**: Jetpack Compose with Material 3 Design Tokens
- **Design Foundation**: Centralized `SvgViewerTheme` with permanent dark color scheme (`#101010` background, `#1B1B1B` surface, `#242424` secondary, `#D0F36A` lime accent)
- **Architecture**: Model-View-ViewModel (MVVM) with Repository Pattern
- **Persistence**: Room Database 2.6+ for persistent indexing of linked folders and favorites
- **Navigation**: Type-safe Navigation Compose backstack
- **Vector Engine**: `com.caverock:androidsvg-aar:1.4` + custom `SvgCssSanitizer` + `SvgAnimationHelper`
- **Testing**: Robolectric 4.16+ unit and UI component verification tests

```
app/src/main/java/com/example/
├── SvgViewerApplication.kt      # Application initialization
├── MainActivity.kt              # Single-top entry & SAF Intent handling
├── data/
│   ├── model/SvgModels.kt       # Data classes (SvgUiFile, SvgMetadata, CanvasBackground)
│   ├── db/                      # Room entities, DAO, and database
│   └── repository/              # SvgLibraryRepository (SAF traversal & metadata sync)
├── svg/
│   ├── SvgEngine.kt             # Bounds fitting, parsing, and bitmap generation
│   ├── SvgCssSanitizer.kt       # CSS comment, @import, and var cleanup
│   ├── SvgAnimationHelper.kt    # Motion detection & offline CSP HTML wrapper
│   └── SvgThumbnailCache.kt     # High-speed LRU memory thumbnail caching
└── ui/
    ├── SvgViewerViewModel.kt    # StateFlow orchestration
    ├── navigation/              # Navigation host and destinations
    ├── components/              # Modular UI components (Controls, Cards, Rows)
    └── screens/                 # HomeScreen, SearchScreen, SvgViewerScreen
```

---

## Getting Started

### Prerequisites
- An Android device or emulator running **Android 7.0 (API level 24)** or higher.

### Installing the APK
1. Download the latest signed release from **[GitHub Releases](https://github.com/abdullah4xx/svgv/releases/latest)** (`SVGV-v*.apk`).
2. Transfer or download the APK to your Android device.
3. Enable installation from unknown sources if prompted, and install.

### Building from Source
Clone the repository and compile using the Gradle wrapper:

```bash
git clone https://github.com/abdullah4xx/svgv.git
cd svgv

# Build the debug APK
./gradlew :app:assembleDebug

# Run the unit and Robolectric test suite
./gradlew :app:testDebugUnitTest
```

The compiled APK will be located at:
```
app/build/outputs/apk/debug/app-debug.apk
```

---

## Project Website

A dedicated showcase website for SVGV is available in the `docs/` folder and published via GitHub Pages:
- **English & Arabic Showcase**: Interactive canvas stage with live vector playback, sample files, technical specs, and mobile previews.
- **Local Preview**: Open `docs/index.html` in any modern web browser or serve locally with `python3 -m http.server --directory docs 8000`.

---

## Contributing

Contributions, feedback, and bug reports are welcome:
1. Fork the repository.
2. Create your feature branch (`git checkout -b feature/vector-enhancement`).
3. Commit your changes (`git commit -m 'Add support for custom coordinate readout'`).
4. Push to the branch (`git push origin feature/vector-enhancement`).
5. Open a Pull Request.

---

## License

This project is licensed under the **Apache License 2.0** — see the [LICENSE](LICENSE) file for details.

---

<div align="center">
  <sub>SVGV • Built with care for vector enthusiasts on Android.</sub>
</div>
