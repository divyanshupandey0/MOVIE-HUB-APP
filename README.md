<div align="center">

<img src="docs/images/movie-hub-logo.png" alt="Movie Hub Logo" width="140" />

# **MOVIE HUB**

**Discover. Stream. Enjoy.**

[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B-E50914?style=for-the-badge&logo=android&logoColor=white)](https://github.com/divyanshupandey0/MOVIE-HUB-APP/releases/latest)
[![Package](https://img.shields.io/badge/Package-com.moviehub-111111?style=for-the-badge)](https://github.com/divyanshupandey0/MOVIE-HUB-APP)
[![Version](https://img.shields.io/badge/Release-v1.0.2-E50914?style=for-the-badge)](https://github.com/divyanshupandey0/MOVIE-HUB-APP/releases/latest)
[![Max Quality](https://img.shields.io/badge/Playback-Up%20to%201080p-111111?style=for-the-badge)](https://github.com/divyanshupandey0/MOVIE-HUB-APP)

</div>

---

## Introduction

**Movie Hub** is a modern, OLED-first Android streaming and media discovery application built with Jetpack Compose and Media3 ExoPlayer. Designed around a dark black-and-red cinema aesthetic, it delivers fast TMDB discovery, smart Hindi-first audio selection, English subtitle priority, and seamless multi-source playback.

---

## Download APK

Get the latest signed release directly from GitHub Releases:

- **[Download Latest Movie Hub APK (Releases)](https://github.com/divyanshupandey0/MOVIE-HUB-APP/releases/latest)**

---

## App Screenshots

<div align="center">

| Home | Search | Movie Details |
| :---: | :---: | :---: |
| <img src="docs/images/home.png" alt="Home Screen" width="240" /> | <img src="docs/images/search.png" alt="Search Screen" width="240" /> | <img src="docs/images/movie-details.png" alt="Movie Details" width="240" /> |

| Video Player | Library | Profile & Settings |
| :---: | :---: | :---: |
| <img src="docs/images/player.png" alt="Video Player" width="240" /> | <img src="docs/images/library.png" alt="Library" width="240" /> | <img src="docs/images/profile.png" alt="Profile & Settings" width="240" /> |

</div>

---

## Features

- **Global & Regional Discovery:** Trending Today, Trending Movies, Popular TV Shows, and **RECENT RELEASE MOVIES** (worldwide releases from the last 90 days).
- **Accurate Indian Theatrical Dates:** Uses TMDB `IN` theatrical release dates to distinguish **Upcoming** titles from **In Cinemas** releases.
- **Smart Hindi-First Audio:** Automatically selects Hindi audio when available, or falls back to the title's original language.
- **English Subtitle Priority:** Automatically selects English subtitles when available without auto-selecting unwanted tracks.
- **Strict 1080p Playback Cap:** Enforces a maximum `1920×1080` resolution across adaptive and direct streams for smooth playback.
- **In-App GitHub Updater:** Checks `update/manifest.json` and GitHub Releases with SHA-256 and package verification.
- **Library, Watchlist & History:** Local Room persistence with optional Trakt, Simkl, and Debrid integrations.

---

## Video Player & Streaming Capabilities

- Powered by **AndroidX Media3 / ExoPlayer** (`HLS`, `DASH`, `MP4`, and compatible P2P/QuickJS plugin sources).
- Hardware-accelerated rendering with Picture-in-Picture (PiP) support and audio DSP controls.
- Automatic source failover when a stream fails.

---

## Hindi-First Audio Experience

1. **Hindi** (`hi` / `hin` / `hi-IN`) is automatically prioritized whenever available.
2. If Hindi is unavailable, Movie Hub selects the **original language** of the movie or episode.
3. Manual audio track selection in the player is preserved for the active session.

---

## Technology Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose, Material 3, Haze (Glassmorphism), Coil 3
- **Playback:** AndroidX Media3 (ExoPlayer)
- **Data & Sync:** Room, DataStore Preferences, OkHttp, Kotlinx Serialization
- **Metadata:** TMDB API

---

## Installation Instructions

1. Download the latest APK from [GitHub Releases](https://github.com/divyanshupandey0/MOVIE-HUB-APP/releases/latest).
2. Open the downloaded `.apk` file on your Android device (Android 8.0 / API 26+).
3. Allow **Install unknown apps** if prompted, then tap **Install**.

---

## App Information

| Property | Value |
| :--- | :--- |
| **App Name** | Movie Hub |
| **Package ID** | `com.moviehub` |
| **Minimum Android** | Android 8.0 (API 26) |
| **Max Auto Quality** | 1080p (`1920×1080`) |
| **Audio Priority** | Hindi-first |

---

## Developer & Credits

- **Repository Maintainer:** `divyanshupandey0`
- **Official Repository:** [https://github.com/divyanshupandey0/MOVIE-HUB-APP](https://github.com/divyanshupandey0/MOVIE-HUB-APP)

---

## Disclaimer

Movie Hub does not host, upload, or distribute any media content. All metadata and artwork are provided by TMDB, and third-party community plugins operate independently.
