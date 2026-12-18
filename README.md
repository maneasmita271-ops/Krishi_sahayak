# Krushi Sahayak – Smart Farmer Assistance Platform

Krushi Sahayak (कृषी सहाय्यक) is a multilingual native Android application built with Kotlin, Jetpack Compose, and Firebase to help Indian farmers access government schemes, AI-powered crop disease detection, seasonal farming guides, live weather alerts, and crop cultivation information in one simple interface.

> **Note:** This repository contains the native **Android (Kotlin + Jetpack Compose)** implementation of Krushi Sahayak.

---

## Application Screenshots

Live screenshots are not yet committed because this cloud build environment does not have access to an Android emulator or ADB. Once you capture real screenshots from Android Studio or your device, place them in `docs/screenshots/` using the filenames below and embed them in this table:

| Screen | Expected File Path | Status |
|---|---|---|
| Language Selection & Welcome | `docs/screenshots/language-selection.png` | Pending capture |
| Google Sign-In | `docs/screenshots/login-page.png` | Pending capture |
| Farmer Registration / Profile Setup | `docs/screenshots/registration-page.png` | Pending capture |
| Home Dashboard | `docs/screenshots/dashboard.png` | Pending capture |
| Crop Doctor (AI Disease Detection) | `docs/screenshots/crop-doctor.png` | Pending capture |
| Government Schemes | `docs/screenshots/government-schemes.png` | Pending capture |
| Scheme Details | `docs/screenshots/scheme-details.png` | Pending capture |
| Seasonal Farming Guide | `docs/screenshots/seasonal-guide.png` | Pending capture |
| Crop Information Library | `docs/screenshots/crop-information.png` | Pending capture |
| Weather & Agricultural Alerts | `docs/screenshots/weather-dashboard.png` | Pending capture |
| Marathi (मराठी) Interface | `docs/screenshots/marathi-interface.png` | Pending capture |
| Farmer Profile & Settings | `docs/screenshots/profile-page.png` | Pending capture |

---

## About the Project

Indian farmers often have to visit multiple portals or read complex English documents to learn about government subsidies, crop diseases, weather risks, and seasonal cultivation practices.

**Krushi Sahayak** brings these essential services together in a clean, accessible mobile app designed for rural and regional-language users:
- Provides clear, readable regional language support (including full Marathi localization with bundled Devanagari typography).
- Helps farmers check live weather forecasts and spraying advisories for their district.
- Offers quick AI-based crop leaf inspection with organic treatments and preventive steps.
- Organizes central and state government schemes with eligibility, required documents, and official application portals.
- Caches saved schemes, guides, and crop reports locally so key information remains available offline.

---

## Key Features

- **Language Selection & Full Marathi Localization** – Supports 8 Indian languages: English, Marathi (मराठी), Hindi (हिन्दी), Gujarati (ગુજરાતી), Punjabi (ਪੰਜਾਬੀ), Kannada (ಕನ್ನಡ), Telugu (తెలుగు), and Tamil (தமிழ்). Marathi includes complete UI, location, weather, crop library, seasonal guide, and government scheme translations with bundled **Noto Sans Devanagari** font support.
- **Google Sign-In & Farmer Profile** – Authenticates users via Firebase Authentication and Jetpack Credential Manager (Google Sign-In). Stores farmer name, mobile number, state, district, taluka, village, preferred language, primary crops, optional land size, and farmer category.
- **Personalized Home Dashboard** – Displays a localized greeting, weather summary card, quick action cards for all modules, active weather alerts, saved schemes, and recent crop reports.
- **AI Crop Doctor** – Capture a photo with CameraX or choose one from the gallery (using Android's photo picker), select the crop, and analyze plant health via Firebase AI Logic. Returns symptoms, likely causes, severity level, confidence, organic treatments, preventive measures, and next steps. Includes an offline analysis queue when disconnected.
- **Government Schemes Directory** – Catalog of 15 official central and state agricultural schemes (plus optional Firestore catalog updates) with search, state filtering, category chips, bookmarking, eligibility criteria, required documents, benefits, application steps, helplines, and official portal links. Displays a clear notice if a remote Firestore scheme is missing Marathi translation fields.
- **Seasonal Farming Guides** – Covers Kharif, Rabi, and Zaid seasons along with 7 weather-specific farming guides (heavy rain, heatwave, frost, etc.).
- **Crop Information Library** – Reference guides for 12 major Indian crops including sowing periods, soil/water needs, climate, seed selection, fertilizers, irrigation, pest management, harvesting, and common diseases.
- **Live Weather & Agricultural Alerts** – Uses Open-Meteo (no API key required) with optional GPS location detection or manual state/district selection to show current temperature, humidity, wind speed, rainfall forecast, spraying conditions, a 7-day forecast, and localized farming alerts.
- **Offline Support** – Uses Room database and DataStore preferences to persist language, dark mode, alert toggles, saved schemes, viewed guides, crop history reports, and queued offline crop scans.
- **Profile & Settings** – Edit profile details, switch languages instantly, toggle dark mode and weather alerts, view saved items/history counts, and access the Kisan Call Centre helpline.
- **Adaptive Layout** – Supports phones and tablets using Jetpack Compose Material 3 (`NavigationBar` on compact screens, `NavigationRail` on wide screens).

---

## Technology Stack

- **Language:** Kotlin (`2.4.21`)
- **UI Framework:** Jetpack Compose with Material Design 3
- **Architecture:** MVVM (`ViewModel`, `StateFlow`, `collectAsStateWithLifecycle`)
- **Navigation:** Jetpack Navigation Compose
- **Backend & Auth:** Firebase Authentication (Google Sign-In via Jetpack Credential Manager), Cloud Firestore, Firebase App Check
- **AI Integration:** Firebase AI Logic (no client-side Gemini API key required)
- **Local Persistence:** Room Database (`2.7.0`) and Jetpack DataStore Preferences (`1.1.7`)
- **Networking & Serialization:** Retrofit (`2.12.0`), OkHttp (`4.10.0`), Moshi (`1.15.2`)
- **Weather Data:** Open-Meteo API (free, no API key required)
- **Camera & Media:** CameraX (`1.5.0`), Android Photo Picker, Coil Compose (`2.7.0`)
- **Location:** Google Play Services Location (`21.3.0`)
- **Build System:** Gradle (Kotlin DSL) with Version Catalog (`gradle/libs.versions.toml`) & Android Gradle Plugin `9.1.1`
- **Testing:** JUnit 4, Robolectric (`4.16.1`), Coroutines Test

---

## How to Run the Project Locally

### Prerequisites
- **Android Studio** (latest stable version with JDK 11+ support)
- **Android SDK** (`compileSdk 36`, `minSdk 24`, `targetSdk 36`)
- An **Android device** or **Android Studio Emulator** (with Google Play Services for Google Sign-In)
- A **Firebase project** with Authentication (Google provider), Cloud Firestore, Firebase App Check, and Firebase AI Logic enabled (if connecting your own backend)

### Steps

1. **Clone the repository**
   ```bash
   git clone <YOUR_GITHUB_REPOSITORY_URL>
   cd Krushi-Sahayak
   ```
   Replace `<YOUR_GITHUB_REPOSITORY_URL>` with your repository URL after connecting GitHub.

2. **Open in Android Studio**
   - Launch Android Studio and select **Open**.
   - Choose the cloned project folder and wait for Gradle sync to complete.

3. **Configure environment & Firebase**
   - Check `.env.example` (no client-side Gemini or weather API key is required).
   - If using your own Firebase project, place your `google-services.json` inside `app/` and deploy `firestore.rules`.
   - Ensure the Google Sign-In SHA-1 fingerprint for your debug keystore is added in Firebase Console.

4. **Run the app**
   - Select an emulator or connected Android device.
   - Click **Run** (`Shift + F10`) in Android Studio, or build from the terminal:
   ```bash
   ./gradlew :app:assembleDebug
   ```

---

## Environment Configuration

The project uses the Secrets Gradle Plugin configured to read `.env` (fallback: `.env.example`):

- **Gemini / Crop Doctor AI:** Uses **Firebase AI Logic** with Firebase App Check attestation, so no client-side `GEMINI_API_KEY` is required.
- **Weather Data:** Fetched from the open-source **Open-Meteo API** with no API key required.
- **Secrets safety:** Never commit `.env`, release keystores (`*.jks`), passwords, or private service account keys. Use `.gitignore` to keep local files out of version control.

See `.env.example` for the reference template.

---

## How to Use the Application

1. **Select your language** on first launch (English, Marathi, Hindi, Gujarati, Punjabi, Kannada, Telugu, or Tamil).
2. **Sign in with Google** to sync your profile, bookmarks, and crop reports across sessions.
3. **Complete farmer registration** with your name, state, district, preferred language, and primary crops (mobile number, taluka, village, land size, and category are optional).
4. **View the Home Dashboard** for today's weather summary, active alerts, quick links, saved schemes, and recent crop reports.
5. **Check Government Schemes** under the Schemes tab, search or filter by state/category, open any scheme for eligibility, documents, benefits, and official application links, and bookmark schemes for later.
6. **Use Crop Doctor** to select a crop, capture or pick a leaf photo, and run AI disease analysis. Save reports to your history or queue scans while offline.
7. **Browse the Farming Guide** to read Kharif, Rabi, Zaid, and weather-specific guides or explore the Crop Library.
8. **Open Weather & Alerts** to detect your GPS location or pick a district for a 7-day forecast, spraying conditions, and agricultural advisories.
9. **Manage your Profile** to edit personal details, change language instantly, toggle dark mode and weather alerts, or call the Kisan Call Centre helpline.

---

## Project Folder Structure

```text
Krushi-Sahayak/
├── app/
│   ├── build.gradle.kts
│   ├── google-services.json
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/
│       │   │   ├── MainActivity.kt
│       │   │   ├── ai/
│       │   │   │   └── CropDoctorAiRepository.kt
│       │   │   ├── core/
│       │   │   │   ├── localization/        # App strings, 8 languages, location & weather localizers
│       │   │   │   └── network/             # NetworkMonitor
│       │   │   ├── data/
│       │   │   │   ├── local/               # Room database, DAOs, entities, DataStore prefs
│       │   │   │   ├── model/               # Farmer, scheme, guide, crop, weather & Firestore models
│       │   │   │   ├── remote/              # App Check, AuthHelper, Firestore error handler, Weather API
│       │   │   │   └── repository/          # Firestore, weather, schemes, guides & crop data (+ Marathi)
│       │   │   └── ui/
│       │   │       ├── components/          # Shared Compose components
│       │   │       ├── screens/             # Home, Weather, Crop Doctor, Schemes, Guide, Profile, Onboarding
│       │   │       ├── theme/               # Color, Shape, Typography (incl. Devanagari)
│       │   │       └── viewmodel/           # MainViewModel, CropDoctorViewModel
│       │   └── res/
│       │       ├── drawable/                # App hero artwork & launcher foreground
│       │       ├── font/                    # Noto Sans, Noto Sans Devanagari, Plus Jakarta Sans
│       │       ├── mipmap-*/                # Adaptive launcher icons
│       │       └── values/                  # Colors, strings, themes, Firebase applet config
│       ├── test/                            # Unit & Robolectric tests
│       └── androidTest/                     # Instrumented test template
├── docs/
│   └── screenshots/                         # Place genuine captured app screenshots here
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── .env.example
├── .gitignore
├── build.gradle.kts
├── firebase-blueprint.json
├── firebase.json
├── firestore.rules
├── firestore.test.js
├── gradlew
├── metadata.json
├── README.md
└── settings.gradle.kts
```

---

## Future Improvements (Planned)

- Complete full dynamic data translations (schemes, guides, crops, and weather tips) for Hindi, Gujarati, Punjabi, Kannada, Telugu, and Tamil (currently complete in English and Marathi).
- Capture and embed real screenshots of every screen inside `docs/screenshots/`.
- Add live mandi (market price) updates and voice-assisted input for farmers.
- Expand Firestore-backed state scheme coverage across additional states and union territories.

---

## Author & Project Information

- **Project:** Krushi Sahayak (`com.aistudio.krushisahayak.rmkpxw`)
- **Platform:** Android (Kotlin & Jetpack Compose)
- **GitHub Repository:** Connect via the AI Studio GitHub panel to link your repository URL.
