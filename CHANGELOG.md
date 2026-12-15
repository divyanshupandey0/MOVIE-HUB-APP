# MOVIE HUB – FEATURE IMPLEMENTATION PROMPT

Analyze the existing Android project and implement the features listed below using the current architecture.

## App Identity
- App Name: Movie Hub
- Application ID: `com.moviehub`
- SHA-256 ID: `37290078f0d0e0fea989bff1f9cabee370c35f9758457a0500a28770f58c45f8`

## 1. Playback & Audio
- Fix quiet-scene audio fading and near-silence issues.
- Improve surround-to-stereo downmixing.
- Refine Hold-for-2x touch detection.
- Improve the 2x playback indicator.
- Smooth episode selector animations and dragging.

## 2. Search & Performance
- Implement instant local catalog search.
- Enter key should trigger full catalog search.
- Improve search relevance and ranking.
- Add persistent caching for metadata, logos, ratings, seasons and search results.
- Prevent duplicate TMDB and metadata requests.

## 3. UI & Animations
- Improve button and card animations.
- Refine the primary Play button.
- Implement a full-width Cinema Episode & Season Carousel.
- Improve episode navigation, swipe gestures and playback indicators.

## 4. Video Player
- Add Hardware / Software / Auto decoder selection.
- Implement Hardware-to-Software fallback when playback fails.
- Improve offline download detection.
- Add Previous Episode controls.
- Preserve playback speed and aspect ratio between episodes.

## 5. Profile
- Add animated profile avatars.
- Improve profile customization.
- Improve supporter gift interactions.
- Fix duplicate gift-key crashes.

## 6. Settings & Stability
- Add Catalog Regions settings.
- Improve long-press menus and interactions.
- Optimize TMDB API usage.
- Maintain Android 10+ compatibility.
- Fix Android 13 shader issues.
- Add safe rendering fallbacks.
- Improve startup performance by deferring non-essential work.
- Improve Google Sign-In compatibility.
- Reduce APK size through resource optimization.

## Important Development Rules
1. First inspect the existing project and identify which features already exist.
2. Implement only missing or broken features.
3. Preserve existing Media3 / ExoPlayer architecture and TMDB integration.
4. Preserve Hindi-first audio selection and maximum 1080p playback.
5. Do not break existing navigation, authentication, add-ons, repositories or streaming sources.
6. Do not introduce duplicate implementations.
7. Do not change the package ID: `com.moviehub`.
8. Do not modify signing configuration or release credentials.
9. Avoid unrelated UI redesigns or feature removals.
10. Run Gradle build and relevant tests after implementation.

**Final Report:** List implemented features, modified files, skipped features, build status and any remaining issues. Do not claim a feature is implemented unless verified in the actual code.
