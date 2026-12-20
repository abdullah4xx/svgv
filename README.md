<div align="center">

<img src="docs/favicon.svg" width="72" height="72" alt="SVG Viewer icon" />

# SVG Viewer

**A lightweight, permanent dark-mode Android app for opening, browsing, and inspecting local SVG files.**

[Live Showcase](docs/index.html) · [Features](#features) · [How It Works](#getting-started) · [Privacy](#privacy-by-design)

</div>

---

## Overview

**SVG Viewer** is built to do one job exceptionally well: let you browse and inspect your local vector graphics on Android without clutter, ads, or visual noise. Every surface uses a calibrated dark palette designed for comfortable viewing, whether you are checking a single icon or inspecting an animated illustration.

---

## Features

- **Permanent Dark Interface** — Matte charcoal surfaces with crisp typography and selective lime highlights. No glare, no harsh white flashes.
- **Static & Animated SVGs** — Renders standard vector graphics cleanly and plays animated SVGs (SMIL and CSS motion) with a built-in Play/Pause control.
- **Precision Canvas Controls** — Pinch to zoom up to 16×, double-tap to inspect details, pan smoothly, reset to fit in one tap, and toggle between **Dark** and **Checkerboard** transparency backgrounds.
- **Local Library & Folders** — Open individual `.svg` files directly or link entire device folders using Android's system file picker.
- **Fast Search & Filters** — Switch between **All**, **Recent**, and **Favorites**, sort by name, size, or date, and filter indexed files instantly.
- **File Information Sheet** — Inspect file size, SVG dimensions, `viewBox`, aspect ratio, vector node count, playback mode, and modification date at a glance.
- **Direct Intent Support** — Open `.svg` files directly from any file manager or share sheet into SVG Viewer.

---

## Privacy by Design

SVG Viewer processes everything **100% locally on your device**:

- **Zero storage permissions** — Files and folders are accessed only through Android's built-in system picker.
- **Zero internet requirement** — No analytics, no tracking, and no cloud uploads.
- **Safe SVG handling** — Embedded scripts, inline event handlers, and external network references inside SVG files are automatically stripped and blocked.

---

## Getting Started

### Using the App
1. Install and open **SVG Viewer** on an Android device running **Android 7.0 (Nougat)** or newer.
2. Tap the **+** button to open a single `.svg` file or link a local folder.
3. Tap any file to inspect it on the dark canvas, pinch to zoom, or open **File Information** for vector metadata.

### Project Showcase (GitHub Pages)
A static web showcase for this repository lives in the `docs/` directory. To publish it on GitHub Pages:
1. Open your repository **Settings → Pages**.
2. Under **Build and deployment**, select **Deploy from a branch**.
3. Choose your default branch and set the folder to **`/docs`**, then save.
