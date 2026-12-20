# Al Maqra

Learn. Recite. Reflect. A native Android Qur'an learning platform built with **Kotlin**, **Jetpack Compose**, **Room**, and **Firebase** (Auth, Firestore, App Check, and AI).

## Features
- 114-Surah Uthmani Qur'an reader with Room offline caching
- 30-Juz & Khatm progress tracking with daily verse/page goals
- AI Tajweed Mentor & self-learning support
- Halaqah groups, live classes, and voice notes
- Razorpay checkout integration & PDF certificate export
- Multi-role dashboards (`admin`, `co_admin`, `hod`, `teacher`, `student`)
- Localization support (`AppLanguage.kt`)

## Tech Stack
- **Language / UI:** Kotlin, Jetpack Compose, Material 3
- **Local Data:** Room, DataStore Preferences
- **Networking:** Retrofit, OkHttp, Moshi
- **Backend:** Firebase Firestore, Firebase Auth, Firebase AI, Firebase App Check
- **Payments:** Razorpay Checkout

## Setup
1. Copy `.env.example` to `.env` and populate required keys.
2. Ensure `app/google-services.json` is configured for your Firebase project.
3. For release builds, provide the `recaptcha_site_key` string resource so Firebase App Check (reCAPTCHA) initializes cleanly.
4. App Check initialization is split by build type:
   - `app/src/debug/java/com/example/core/AppCheckInit.kt` (debug provider, `debugImplementation` only)
   - `app/src/release/java/com/example/core/AppCheckInit.kt` (reCAPTCHA provider only)

## Common Commands

```bash
# Run Android unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Build release APK (requires keystore env vars: KEYSTORE_PATH, STORE_PASSWORD, KEY_PASSWORD)
./gradlew assembleRelease

# Run Firestore emulator & rules tests
firebase emulators:start --only firestore
node --test firestore.test.js
```

## Security Notes
- `firestore.rules` uses a default-deny safety net, verified-email checks, strict `hasOnly()` allowlists, and timestamp/bounds validation.
- Keep `firebase-appcheck-debug` scoped to `debugImplementation` only.
- `app/proguard-rules.pro` includes keep rules for Moshi, Firestore models, Razorpay, Retrofit, and OkHttp. Verify thoroughly before flipping `isMinifyEnabled = true` on release builds.

## Roadmap to Production Polish
1. Enable `isMinifyEnabled = true` and `isShrinkResources = true` after verifying R8 rules on a signed release build.
2. Move the primary admin email out of `firestore.rules` into `/admins/{uid}` or Auth custom claims.
3. Rename the `com.example` package namespace to match your final Play Store `applicationId`.
4. Split the largest Compose/repository files (`AlMaqraApp.kt`, `GroupsScreen.kt`, `AdminModulePanels.kt`, `QuranScreen.kt`, `CoursesScreen.kt`, `AdminRepository.kt`) into feature packages.
5. Expand Android unit and Compose UI test coverage and remove design-reference screenshots from `public/assets/aistudio/`.
