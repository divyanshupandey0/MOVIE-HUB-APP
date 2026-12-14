<<<<<<< HEAD
<div align="center">

# MOVIE HUB

**Movies · Series · Anime — one clean Android app**

*Created & Developed by AYUSH*

</div>

---

## What is Movie Hub?

**Movie Hub** is a modern Android application for discovering and watching **movies, TV series, and anime** with a dark cinematic interface, plugin support, and cloud/tracker synchronization.

### Core Features

- **Cinematic Home:** Featured banner, Top 10 Today, Trending Today, and genre rows.
- **Smart Search:** Search movies, series, and anime with filters for type, genre, and year.
- **Rich Details & Trailers:** IMDb and Rotten Tomatoes ratings, cast & crew, and native ExoPlayer trailer previews.
- **Cloud & Tracker Sync:** Trakt.tv, Simkl, and Google Cloud synchronization for playback, watchlist, playlists, and settings.
- **Downloads & Offline Mode:** Save titles for offline playback.
- **Plugin System:** Nuvio-compatible plugin engine and Stremio add-on support.
- **Playback:** ExoPlayer/Media3 with subtitle support and source selection.

---

## Build from Source

### Prerequisites

- Android Studio (Ladybug or newer recommended)
- JDK 17
- Android SDK (compileSdk 36, minSdk 26, targetSdk 35)

### Build Commands

```bash
./gradlew assembleDebug
```

To run unit tests:

```bash
./gradlew testDebugUnitTest
```

---

## Configuration Notes

- **Application ID:** `com.moviehub`
- **In-App Updates:** Configure `AppUpdateConfig` in `app/src/main/java/com/moviehub/data/update/AppUpdateManager.kt` with your repository owner and name when ready.
- **API Keys:** Optional keys (`SUBDL_API_KEY`, `TRAKT_CLIENT_ID`, `TRAKT_CLIENT_SECRET`, etc.) can be configured in `local.properties`.

---

## Legal & Attributions

Movie Hub preserves all required open-source notices and third-party library attributions (including Jetpack Compose, AndroidX Media3/ExoPlayer, Coil, Room, OkHttp, Nuvio engine, and QuickJS).
=======
# MOVIE-HUB-APP
>>>>>>> b0fd0a091c9b6878bf71841373fc59ce732b2738
