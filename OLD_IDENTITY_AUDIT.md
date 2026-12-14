# OLD IDENTITY AUDIT REPORT (Euthopiar -> Movie Hub)

## 1. Executive Summary
- **Source Project:** Euthopiar (`https://github.com/TheARCreactorGUY/Euthopiar.git`)
- **Old Application ID / Namespace:** `com.euthopiar` (`core` module: `com.euthopiar.core`)
- **Old Creator / GitHub Owner:** `TheARCreactorGUY`
- **Total Old-Identity References Found:** ~7,135 lines across Kotlin, XML, Gradle, Markdown, HTML, and CI/CD files.
- **Licensing Status:** Open-source repository; third-party libraries (e.g., `lib-nuvio-engine-android-0.1.6.aar`, `quickjs-kt-android-1.0.5-nuvio.aar`, ExoPlayer/Media3, Compose, Coil, Room, OkHttp, etc.) and their attributions/licenses will be preserved.

---

## 2. Discovered References by Category

### A. Build Configuration & CI/CD
| File Path | Purpose | Proposed Action |
|---|---|---|
| `app/build.gradle.kts` | Defines `namespace = "com.euthopiar"` and `applicationId = "com.euthopiar"` | Migrate to `com.moviehub` |
| `core/build.gradle.kts` | Defines `namespace = "com.euthopiar.core"` | Migrate to `com.moviehub.core` |
| `settings.gradle.kts` | Root project name (`Euthopiar`) | Rename to `MovieHub` |
| `.github/workflows/ci.yml` | CI workflow referencing Euthopiar | Update branding/names |
| `.github/workflows/release.yml` | Release workflow referencing Euthopiar | Update branding/names |
| `app/proguard-rules.pro` | ProGuard/R8 keep rules for `com.euthopiar.**` | Update package rules to `com.moviehub.**` |

### B. Android Manifest, Deep Links, Providers & Resources
| File Path | Purpose | Proposed Action |
|---|---|---|
| `app/src/main/AndroidManifest.xml` | App label, FileProvider authority (`com.euthopiar.fileprovider`), deep links (`euthopiar://`, `thearcreactorguy.github.io/Euthopiar/...`), services | Migrate to `com.moviehub`, `com.moviehub.fileprovider`, `moviehub://`, remove old owner GitHub Pages deep links |
| `app/src/main/res/values/strings.xml` | `app_name` ("Euthopiar") and UI strings | Replace with `Movie Hub` |
| `app/src/main/res/mipmap-*` & `drawable/` | Launcher icons, adaptive icons, splash/logo assets | Replace with Movie Hub branding |

### C. Kotlin Source Packages (`app` & `core`)
| Directory / File | Purpose | Proposed Action |
|---|---|---|
| `app/src/main/java/com/euthopiar/...` | All app-layer Kotlin files (`EuthopiarApp.kt`, `MainActivity.kt`, `EuthopiarGlassDialog.kt`, `EuthopiarDownloadService.kt`, etc.) | Migrate package directory to `com/moviehub/...`, update `package` and `import` statements, rename `Euthopiar*` classes to `MovieHub*` |
| `core/src/main/java/com/euthopiar/core/...` | All core-layer Kotlin files | Migrate package directory to `com/moviehub/core/...`, update `package` and `import` statements |
| `app/src/test/java/com/euthopiar/...` & `core/src/test/java/com/euthopiar/...` | Unit tests | Migrate package directories to `com/moviehub/...` and update test assertions |

### D. Ecosystem, Creator Box, Supporters Wall & Euthopiar TV
| File Path | Purpose | Proposed Action |
|---|---|---|
| `app/src/main/java/com/euthopiar/ui/settings/models/SettingsModels.kt` | Settings entries for `Euthopiar TV`, `Supporters Wall` | Remove `Euthopiar TV`, `Supporters Wall`, and `Creator Box` entries |
| `app/src/main/java/com/euthopiar/ui/settings/pages/AboutSettingsPage.kt` | About page with `BMAC Supporters Wall`, `Support Euthopiar`, old GitHub/BMAC links | Remove BMAC/Supporters Wall/old GitHub links; replace with clean Movie Hub About (Creator: AYUSH, Developer: AYUSH) |
| `app/src/main/java/com/euthopiar/ui/settings/pages/TvCompanionSettingsPage.kt` | `Euthopiar TV` settings page | Remove `Euthopiar TV` promotional/settings UI |
| `app/src/main/java/com/euthopiar/ui/settings/search/SettingsSearch.kt` | Search index for `Euthopiar TV Companion`, `BMAC Supporters Wall`, `Creator Box` / `gift` | Remove those search entries |
| `app/src/main/java/com/euthopiar/ui/gifts/GiftBoxScreen.kt` & `SupportersWallScreen.kt` | Creator Box & Supporters Wall UI | Remove UI routes, navigation entries, and promotional screens |
| `app/src/main/java/com/euthopiar/data/common/DonationConfig.kt` | BuyMeACoffee / donation URLs | Remove old-owner donation config |

### E. GitHub, Update Checker & External URLs
| File Path | Purpose | Proposed Action |
|---|---|---|
| `app/src/main/java/com/euthopiar/data/update/AppUpdateManager.kt` | Checks `TheARCreactorGUY/Euthopiar` GitHub releases for updates | Disable old-owner update endpoint safely; document where new Movie Hub repo URL can be configured |
| `app/src/main/java/com/euthopiar/app/plugin/PluginRepositoryService.kt` | Default plugin repository URLs | Preserve functional third-party/Nuvio plugin architecture; remove any old-owner promotional links |
| `core/src/main/java/com/euthopiar/core/sync/trakt/TraktClient.kt` | Trakt OAuth redirect URI (`thearcreactorguy.github.io/Euthopiar/auth/trakt/`) | Update redirect URI to `moviehub://auth/trakt` or neutral scheme while preserving Trakt integration |

### F. Documentation & Web Files
| File Path | Purpose | Proposed Action |
|---|---|---|
| `README.md` | Project README with `TheARCreactorGUY/Euthopiar` badges, BMAC link, Euthopiar TV | Rewrite for **Movie Hub** by **AYUSH**; remove old owner links, badges, and BMAC |
| `CHANGELOG.md` | Release history | Update/clean up old branding where appropriate |
| `PRIVACY.md` & `privacy/index.html` | Privacy policy referencing `TheARCreactorGUY/Euthopiar` | Update to Movie Hub without inventing external URLs |
| `index.html` | Landing page referencing `TheARCreactorGUY/Euthopiar` | Update to Movie Hub |
