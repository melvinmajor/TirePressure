<p align="center">
  <img src="files/store-presentation/FeatureGraphicBanner.png" alt="TirePressure Logo" width="800" />
</p>

<p align="center">
  <strong>The Ultimate Native Android Tire Pressure Companion for Road, Gravel, MTB and Commute bikes.</strong>
</p>

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=com.mcc.tirepressure"><img src="https://img.shields.io/badge/Google%20Play-Download-414141?style=for-the-badge&logo=google-play&logoColor=white" alt="Get it on Google Play" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-D4FF00?style=for-the-badge&labelColor=0E1217" alt="MIT License" /></a>
  <img src="https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%2B)-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android" />
  <img src="https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose%20%26%20Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Compose" />
  <img src="https://img.shields.io/badge/Widgets-YES-22C55E?style=for-the-badge" alt="Widgets" />
  <img src="https://img.shields.io/badge/Privacy-100%25%20Offline%20(Zero%20Network)-22C55E?style=for-the-badge" alt="Offline" />
  <img src="https://img.shields.io/badge/Built%20With-AI--Assisted%20Coding-FF6F00?style=for-the-badge&logo=google&logoColor=white" alt="AI-Assisted" />
</p>

## 🤖 AI-Assisted Development

> [!NOTE]
> This application was designed, engineered, and tested with **AI-assisted coding** using Google DeepMind's **Antigravity** Advanced Agentic Coding environment. The entire development workflow—including implementation and validation of the open-source SI-metric pneumatic volume model, Clean Architecture design, Jetpack Compose Material 3 UI/UX, native OxygenOS/ColorOS 16 & 17 style Home Screen widgets, full offline sandbox security, and comprehensive unit test coverage—was executed through human-AI collaborative pair programming.

## 🚴‍♂️ What TirePressure Solves: The End-User Experience

Every cyclist knows the feeling: you are gearing up for a ride, pumping your tires in the garage, and guessing what pressure to put in. 
- **Too high:** You bounce across chip-seal roads, sacrifice precious cornering grip, fatigue your upper body over gravel washboards, and risk blowing off hookless tubeless rims.
- **Too low:** You risk catastrophic rim strikes, pinch flats, tire squirm through fast berms, and sluggish rolling resistance on smooth tarmac.

**TirePressure** eliminates guesswork in seconds before you head out the door. It delivers practical starting-point tire pressure recommendations powered by an **open-source SI-metric pneumatic volume model** with continuous **ETRTO / ISO** rim calibration and safety limits, packaged in a sleek, minimalist Android app designed for effortless single-hand usage.

### 🌟 Key End-User Features & Workflow

#### 1. Zero-Friction Pre-Ride Dashboard (Overview Screen)
- **All your bikes in one glance:** No tedious menus or recalculations. Open the app and instantly see your registered bikes (Road racer, Gravel explorer, Trail MTB, etc.).
- **Live Multi-Surface Pressure Matrix (Customizable 1, 2, or 3 Conditions):** For every bike and wheelset profile, customize whether you want to calculate and display **Dry**, **Wet**, and/or **Mud** surface conditions. At minimum Dry is always calculated, and users can selectively enable 1, 2, or all 3 surfaces (e.g. Dry only for pure summer road bikes, or all 3 for winter gravel and trail rigs):
  - ☀️ **Dry** tarmac and trails (100% baseline speed and rolling resistance).
  - 💧 **Wet** roads and slippery roots (calibrated at 90% pressure for enhanced mechanical tire grip).
  - 🟤 **Mud** & soft/loose terrain (calibrated at 50% pressure for maximum tire contact patch).
- **Favorite Bikes (`★`) & Tactile Filter:** Mark bikes as favorites (with configurable single-favorite or multi-favorite mode in Settings) to pin them at the top of your garage and filter the Overview dashboard between **All** and **★ Favorites** using a tactile Compose Lumen `LightTabs` selector.
- **One-Tap Unit Switching:** Toggle between **bar**, **PSI**, and **kPa** on the fly with a single tap.
- **Instant Clipboard Copy:** Long-press a setup card or open its `⋮` menu to copy formatted pressure specs to share with riding buddies or paste into your Strava/training notes.
- **What's New Update Summary:** After an app update, a non-intrusive dismissible banner on the Overview screen (and accessible anytime from the App Info screen) opens a frosted-glass **What's New** dialog summarizing the latest additions.

#### 2. Multi-Wheelset Management, Mullet / MX & 32" Support
Modern cyclists swap wheels, ride mixed wheel sizes, or ride different disciplines with the same bike:
- **Full Mullet / MX Support (Front ≠ Rear):** Seamlessly configure bikes with mixed wheel diameters—such as **29" Front / 27.5" Rear** (the gold standard in modern Enduro, E-MTB, and DH) or **32" Front / 29" Rear** prototypes. Front and rear wheels feature completely independent diameter selectors, rim widths, tire widths, and casing structures.
- **Emerging 32" Wheel Standard (686 mm ISO):** Full compatibility with the emerging **32-inch** wheel format (`686 mm BSD`), pioneered in prototype Downhill / XC race rigs and tall-rider geometries.
- **Default Setup Profile (`★`):** Choose which wheel/tire setup is the default profile for each bike via its `⋮` menu (*Set as default*). The default setup is marked with a `★` leading icon, pinned first on the bike card, and pre-selected when opening that setup from the editor.
- **Rich Bike Specifications & Safe Bike Management:** Record and display detailed metadata for every bike, including **Brand**, **Model**, **Year**, and **Frame Size** (in inches or letter sizing like S/M/L). When creating or editing a bike, select a primary bike category (**Road**, **Gravel**, **MTB**, or **Commute / Urban**). Bike weight and metadata can be edited anytime—changes automatically propagate to recalculate pressures across all profiles of that bike. Bikes and wheelset profiles can be safely removed with explicit warning confirmation popups to prevent accidental data loss.
- **Detailed Disciplines on Profiles:** While bikes belong to general categories, each profile / wheelset allows choosing specific riding practices (**Enduro MTB**, **Trail MTB**, **XC MTB**, **Downhill MTB**, **Road**, **Gravel**, **Cyclocross**, **Fat Bike**, **Urban**). This allows the exact same bike or wheelset to have tailored pressures depending on intended terrain and riding style.
- **Tire Width in Millimeters or Inches (Persisted per Setup):** Configure tire widths in either **mm** or **inches (in / ")** with an instant toggle. Each setup remembers its preferred unit and formats values cleanly up to 2 decimal places (e.g., `2.4"` or `28 mm`), while the Edit Bike screen provides a tactile `LightMenu` dropdown selector to switch between setups cleanly.
- **Profile Template Cloning:** When creating a new profile/setup for an existing bike, you can choose any existing setup as a starting template (formatted in its saved unit).
- **Inherited Bike Specs:** The bike's weight and configuration are automatically populated, allowing you to quickly modify just tire width, rim width, or riding discipline.
- *Real-World Scenarios Supported:*
  - **Mullet Enduro Bike:** A 29" front wheel (63.5 mm / 2.5" tire, EXO+ casing) paired with a 27.5" rear wheel (60.9 mm / 2.4" tire, DoubleDown casing).
  - **Multiple Wheelsets:** A gravel bike with a **"Summer 38mm Slicks"** wheelset and a **"Winter 45mm Knobbies"** wheelset.
  - **Discipline Variations on the Same Wheelset:** An XC mountain bike ridden for **XC Racing** (0.90 factor for trail compliance) vs. **Trail / Enduro** (1.05 factor for heavier drops and berm support) vs. road training with locked suspensions.

#### 3. Android Widgets

<p align="center">
  <img src="files/Widget-Presentation.png" alt="TirePressure Android Widgets Presentation" width="800" />
</p>

- **Widget 1 (Single Bike + Multi-Profile):** Displays your chosen bike with its primary and secondary wheelset setups, showing front and rear dry/wet pressures directly on your home screen. Includes a gear button to reconfigure and a bike icon to jump straight into the bike details.
- **Widget 2 (All Bikes List):** A scrollable list overview displaying bikes in your garage, their weights, disciplines, and baseline tire pressures — configurable to display **All bikes** or **Favorites only (`★`)**.
- **Personalized Theme Support:** Each widget can be configured to:
  - 🌓 **Follow System Theme** (automatically matches your OS dark/light mode)
  - ☀️ **Always Light Mode**
  - 🌙 **Always Dark Mode**
  *(Configurable individually per widget during placement or anytime via app Settings).*
- **Instant Zero-Network Live Sync:** Any modification in the app (updating rider weight, editing wheel parameters, changing units from bar to PSI, or adding bikes) automatically triggers an instantaneous update across all active home screen widgets.

#### 4. Streamlined First-Run Onboarding
- When opening TirePressure for the first time, you are guided through a gentle onboarding step to record your riding weight (in kg or lbs).
- A 3-screen interactive swipeable tutorial highlights multi-wheelset setup, live multi-surface readings, and ETRTO hookless safety warnings.
- Your rider weight acts as the central reference for your entire garage and can be updated anytime in Settings.

#### 5. Hookless Rim Safety Guard (ETRTO / ISO Standards)
- Tubeless Hookless (straight-side) rims require strict adherence to maximum pressure thresholds (max **5.0 bar / 72.5 psi** for 25–29 mm tires according to ETRTO/ISO 5775).
- If a recommended pressure exceeds safety limits due to system weight, TirePressure immediately flags the wheel with a prominent warning badge to prevent dangerous tire blow-offs.

#### 6. 100% Offline & Private by Design
- Operates completely without Internet access: works deep in alpine valleys, gravel backcountry, or basement workshops.
- The `android.permission.INTERNET` permission is **not even declared** in the Android Manifest.
- Zero analytics, zero ad SDKs, zero telemetry, no user account required.

#### 7. Frictionless JSON Backup, Drag & Drop & Multi-Window
- Back up your entire bike collection into a clean, human-readable JSON file using Android's native Storage Access Framework (SAF), or **drag and drop a `.json` backup file** directly onto the app window to restore cleanly.
- Drag any tire pressure badge out into notes or messaging apps on tablets and desktops, or open bikes in an **adjacent second window** (`Open in new window`).

#### 8. Tier 1 Adaptive Excellence: Foldables, Tablets & Desktops
- **Hinge-Aware Layouts:** Automatically adapts between 1-pane full-width Overview (portrait foldables/tablets or idle state), `50% - 50%` dual-pane on unfolded foldables / Book posture (`HingePolicy.AvoidSeparating`), and `40% - 60%` dual-pane on tablets/desktops (with ongoing form edits and navigation preserved across posture/orientation changes).
- **"Workshop Mode" (Tabletop & On-Demand):** Fold your foldable halfway horizontally to automatically launch a hands-free pump-stand readout on the upper screen and thumb-friendly dropdown controls on the lower deck, or open Workshop Mode on demand on tablets, foldables, and desktops via the Overview mode switcher or any bike/setup menu.
- **Desktop Input & Keyboard Shortcuts:** Hover states with pointer icons and Material 3 tooltips, `Esc` dismissal, and productivity shortcuts (`Ctrl+N`, `Ctrl+,`, `Ctrl+S`, `Ctrl+1/2/3`, `Ctrl+F`, `Ctrl+/` or `F1`).

#### 9. Wear OS Companion App & Quick-Glance Tile (Google Play Release)
- **Phone-Master Companion Architecture:** Your phone remains the single source of truth for bike management and pressure calculation. Whenever you add, edit, reorder, or switch units/accent colors on your phone, the encrypted snapshot is pushed automatically to your smartwatch via the Wearable Data Layer.
- **Instant Wrist Glance & Quick Tile:** Check **Front** and **Rear** pressures on round OLED Wear OS watches styled with **Compose Glass 2.0**, **Compose Flight**, **Compose Lumen** haptics, Hubot Sans typography, and your synced phone accent color. Switch bikes, setups, or cycle activated surface conditions (`Dry`, `Wet`, `Snow`) directly from the **Pressure Glance** screen or one-tap **Wear OS Tile**.
- **Strict FOSS Isolation (`foss` vs `play` Flavors):** F-Droid / FOSS builds compile the `foss` product flavor (zero Google Play Services dependencies, zero Wear OS bridge code, and `:wear` excluded automatically via `settings.gradle.kts`). Google Play builds use the `play` flavor and ship alongside the standalone `:wear` module.

## 🎨 Design & Aesthetic

Inspired by modern smartphone UI innovations:
- **Electric Lime (`#D4FF00`)**: Vibrant, energetic accents highlighting primary actions, tire gauges, and key data points.
  Used as the default accent color of the app, can be changed with multiple other options.
- **Dark Titanium & Graphite (`#0E1217`, `#161B22`, `#212732`)**: High-contrast, battery-efficient dark theme tailored for outdoor sunlight readability and OLED screens.
- **Dual Typeface Typography System (Hubot Sans & Inter)**:
  - **Hubot Sans** (by GitHub, SIL OFL-1.1): Expressive, industrial geometric grotesque used for brand identity, screen headers, section titles, and high-visibility numeric pressure readings.
  - **Inter** (by Rasmus Andersson, SIL OFL-1.1): Ultra-legible, tall x-height grotesque designed for crisp readability across form fields, labels, explanatory documentation, and dense data layouts.
- **Tactile 3D Surfaces, Interactive Light Menus & Liquid Glass 2.0:** Powered by **Compose Lumen 1.3.0** (`GlossCard`, `LightTabs`, `LightActions`, and `LightMenu` with single-gesture press, hold, slide, and release `LightMenuHandOff`), **Compose Glass 2.0.0** refractive/matte AGSL shaders (`GlassSurface`, `GlassIsland`, and `GlassAlertDialog` with background blur), and **Compose Flight** transitions.
- **Frosted Glass Cards & Pill Gauges**: High-contrast, beautifully rounded cards and pill buttons that feel right at home on modern Android launchers.
- **Clean Material 3 Typography**: Legible typography with spacious touch targets designed for gloved fingers and quick glanceability.
- **Adaptive System Themes**: Seamless automatic switching between Dark and Light themes following your device preferences.

## 🌐 Multi-Language Support (7 Languages)

TirePressure is localized across 7 languages: **English, French, Dutch, German, Italian, Spanish, and Portuguese**.
- **Automatic System Detection:** Automatically matches your device system language across all 7 supported locales (defaulting to English otherwise).
- **In-App Language Selector:** Switch languages anytime in **Settings** via the dropdown selector showing each language in its native name (*Auto, English, Français, Nederlands, Deutsch, Italiano, Español, Português*).
- **Android 13+ Per-App Language & Full Offline Bundle:** Integrates natively with Android OS system settings (*App Languages*) via `locales_config.xml`, with all 7 languages bundled offline in the release APK and AAB.

## 📐 Tire Pressure Calculation Engine

TirePressure runs an **independent, open-source SI-metric pneumatic volume model (Engine v2)** (`bar`, `kg`, `mm`) 100% offline:

- **Per-Axle Dynamic Load & Volumetric Scaling:** Computes independent front and rear wheel loads from discipline posture/transfer balance and rear-biased luggage (`25% / 75%`), combined with bead-seat diameter, effective inflated tire width, and a `0.58` load-deflection exponent.
- **Continuous ETRTO 2024 Rim Calibration:** Adjusts effective tire casing width smoothly via piecewise-linear interpolation across nominal ISO/ETRTO measuring-rim widths (repaired for modern MTB & Plus `2.6"–3.0"` tires) with bounded rim delta (`±15 mm`).
- **Discipline-Aware Modifiers & Comfort Floors:** Applies calibrated factors for all 9 disciplines, rim bed types, tire casings, and realistic **Dry / Wet / Mud (or Fat-Bike Snow)** surfaces, plus a high-pressure road surface-impedance soft knee (`> 5.5 bar`) and physical minimum bead-retention floor.
- **Safety-First Guards (Option A):** Caps hookless recommendations safely at the gap-free ETRTO ceiling (`5.5` down to `1.5 bar`) while surfacing hookless and gap-free `13–110 mm` ETRTO 2024 rim-to-tire compatibility alerts across Overview, Edit Setup, Workshop Mode, Home Screen widgets, and Wear OS.

For the full mathematical equations, continuous rim-width & compatibility curves, multiplier tables, and worked examples, see **[ALGORITHM.md](ALGORITHM.md)**.

## 🛠️ Tech Stack & Architecture

TirePressure is engineered with cutting-edge Android development best practices:

| Category | Technology | Badges |
| :--- | :--- | :--- |
| **Language** | Kotlin 2.4.21 + KSP 2.3.14 | [![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org/) |
| **UI Toolkit** | Jetpack Compose (BOM 2026.09.00) & Activity Compose 1.13.0 | [![Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.09.00-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose) |
| **Lifecycle & Core** | Lifecycle Runtime Compose 2.11.0 & Core KTX 1.19.1 | [![Lifecycle](https://img.shields.io/badge/Lifecycle-2.11.0-4285F4?style=flat-square)](https://developer.android.com/topic/libraries/architecture/lifecycle) |
| **Design System** | Material Design 3 | [![Material 3](https://img.shields.io/badge/Material%20Design-3-757575?style=flat-square&logo=materialdesign&logoColor=white)](https://m3.material.io/) |
| **Tactile Components** | Compose Lumen (1.3.0) | [![Lumen](https://img.shields.io/badge/Lumen-1.3.0-E040FB?style=flat-square)](https://github.com/angelomarzocchi/compose-lumen) |
| **AGSL Shaders** | Compose Glass (2.0.0) | [![Glass](https://img.shields.io/badge/Glass-2.0.0-00E5FF?style=flat-square)](https://github.com/angelomarzocchi/compose-glass) |
| **Hero Flights** | Compose Flight (1.1.1) | [![Flight](https://img.shields.io/badge/Flight-1.1.1-FF4081?style=flat-square)](https://github.com/angelomarzocchi/compose-flight) |
| **Home Widgets** | Android AppWidgets & RemoteViews | [![Widgets](https://img.shields.io/badge/AppWidgets-RemoteViews%20%2B%20Service-00E5FF?style=flat-square)](https://developer.android.com/guide/topics/appwidgets) |
| **Architecture** | MVVM + Clean Architecture | [![MVVM](https://img.shields.io/badge/Architecture-MVVM%20%2B%20Clean-009688?style=flat-square)](https://developer.android.com/topic/architecture) |
| **Persistence** | Room Database 2.8.5 + KSP | [![Room](https://img.shields.io/badge/Room%20DB-2.8.5-4CAF50?style=flat-square&logo=sqlite&logoColor=white)](https://developer.android.com/training/data-storage/room) |
| **Preferences** | Jetpack DataStore Preferences 1.2.1 | [![DataStore](https://img.shields.io/badge/DataStore-1.2.1-0288D1?style=flat-square)](https://developer.android.com/topic/libraries/architecture/datastore) |
| **Concurrency** | Kotlin Coroutines & Flow 1.10.1 | [![Coroutines](https://img.shields.io/badge/Coroutines-1.10.1-673AB7?style=flat-square)](https://github.com/Kotlin/kotlinx.coroutines) |
| **Serialization** | Kotlinx Serialization JSON 1.8.1 | [![Kotlinx Serialization](https://img.shields.io/badge/Kotlinx%20Serialization-1.8.1-E91E63?style=flat-square)](https://github.com/Kotlin/kotlinx.serialization) |
| **Navigation** | Jetpack Navigation 3 (1.2.0) | [![Navigation 3](https://img.shields.io/badge/Navigation%203-1.2.0-FF9800?style=flat-square)](https://developer.android.com/guide/navigation/navigation-3) |
| **Adaptive & Foldables** | Material 3 Adaptive 1.3.0 (Layout & Window Metrics) | [![Adaptive](https://img.shields.io/badge/M3%20Adaptive-1.3.0-4285F4?style=flat-square)](https://developer.android.com/jetpack/androidx/releases/compose-material3-adaptive) |
| **Testing** | JUnit 4, Coroutines Test, Compose UI Test | [![Tests](https://img.shields.io/badge/Unit%20Tests-100%25%20Passing-brightgreen?style=flat-square&logo=junit5&logoColor=white)](https://junit.org/) |
| **Build System** | Gradle 9.8.2 + AGP 9.5.1 | [![Gradle](https://img.shields.io/badge/Gradle-9.8.2-02303A?style=flat-square&logo=gradle&logoColor=white)](https://gradle.org/) |
| **Target Platform** | Android 17 (API 37) / Min: API 26 | [![Target SDK](https://img.shields.io/badge/Target%20SDK-API%2037%20(Android%2017)-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com/about/versions/17) |

### Project Directory Layout

```
app/src/main/java/com/tirepressure/app/
├── core/
│   ├── model/          # Units (Bar, PSI, kPa, kg, lb), Themes, AppLanguage, WidgetTheme
│   └── util/           # Unit conversions & math helpers
├── domain/
│   ├── model/          # Domain models (BikeProfile, WheelSetup, TireConfig, WheelConfig...)
│   ├── calculator/     # SI-metric pneumatic calculation engine implementation & validator
│   └── repository/     # Repository contracts (BikeRepository, PreferencesRepository)
├── data/
│   ├── local/          # Room DB (AppDatabase, BikeDao, BikeEntity with serialized setups)
│   ├── repository/     # Concrete repositories (BikeRepositoryImpl, PreferencesRepositoryImpl)
│   └── backup/         # BackupManager (JSON export/import SAF pipeline & validation)
├── widget/
│   ├── SingleBikeWidgetReceiver.kt     # AppWidgetProvider for single bike + profiles
│   ├── AllBikesWidgetReceiver.kt       # AppWidgetProvider for scrollable list of all bikes
│   ├── AllBikesWidgetService.kt        # RemoteViewsService & RemoteViewsFactory
│   ├── SingleBikeWidgetConfigureActivity.kt # Configuration UI (bike & theme selection)
│   ├── AllBikesWidgetConfigureActivity.kt    # Configuration UI (theme selection)
│   ├── WidgetPreferencesHelper.kt     # Per-widget and default theme/bike storage
│   └── WidgetUpdateHelper.kt          # Automatic broadcast & dataset refresh helper
└── ui/
    ├── theme/          # Material 3 palette (Electric Lime, Titanium, Dark/Light modes)
    ├── components/     # Reusable components (SectionCard, LightMenu, KeyboardShortcutsDialog, WhatsNewComponents...)
    ├── navigation/     # AppNavigation, Navigation 3 & Material 3 Adaptive ListDetailPaneScaffold
    ├── onboarding/     # First-run weight prompt & swipeable tutorial (HorizontalPager)
    ├── overview/       # Main dashboard & TabletopWorkshopScreen (giant pump-stand gauges)
    ├── bikes/          # Bike & wheelset setup editor (calculator-style inputs with inch tags)
    ├── info/           # AppInfoScreen (version, credits, GitHub repository & privacy overview)
    └── settings/       # Settings (rider weight, language, units, themes, widgets, JSON backup/restore)
```

## 🔨 Building & Testing

### Prerequisites
- **JDK 21** (Eclipse Adoptium Temurin 21 or OpenJDK 21 LTS)
- **Android SDK Platform 37** with **Build-Tools 37.0.0**

### Environment Setup (PowerShell)
```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot"
$env:ANDROID_HOME = "C:\Android"
```

### Running Unit Tests
Execute the automated test suite verifying pneumatic model accuracy, monotonic smoothness, Hookless/ISO 5775 safety rules, widget preferences, unit conversions, JSON import/export, Wear snapshot syncing, 7-language parity across `:app` and `:wear`, and FOSS GMS isolation:
```powershell
.\gradlew.bat :app:testFossDebugUnitTest :app:testPlayDebugUnitTest :wear:testDebugUnitTest
```

### 📲 Ready-to-Test Release Artifacts
The official pre-compiled release artifacts built with full R8 optimization, resource shrinking, and baseline profiles are provided directly in the repository for immediate installation and testing:
- **Google Play Store:** [Get TirePressure on Google Play](https://play.google.com/store/apps/details?id=com.mcc.tirepressure)
- **Phone APK — Google Play Flavor (with Wear OS sync):** [`files/TirePressure-play.apk`](files/TirePressure-play.apk)
- **Phone APK — FOSS Flavor (100% GMS-free / F-Droid parity):** [`files/TirePressure-foss.apk`](files/TirePressure-foss.apk)
- **Phone Play Store Bundle (AAB):** [`files/TirePressure.aab`](files/TirePressure.aab)
- **Wear OS Smartwatch APK:** [`files/TirePressure-Wear.apk`](files/TirePressure-Wear.apk)
- **Wear OS Play Store Bundle (AAB):** [`files/TirePressure-Wear.aab`](files/TirePressure-Wear.aab)

Install directly onto connected devices via ADB:
```powershell
adb install -r files/TirePressure-play.apk
adb -s <watch-serial> install -r files/TirePressure-Wear.apk
```

### Building Flavor APKs & Bundles
```powershell
# 100% GMS-free FOSS APK
.\gradlew.bat :app:assembleFossRelease

# Google Play Phone APK & Bundle (with Wear OS sync)
.\gradlew.bat :app:assemblePlayRelease :app:bundlePlayRelease

# Wear OS Companion App APK & Bundle
.\gradlew.bat :wear:assembleRelease :wear:bundleRelease
```

### Building the Debug APK
Compile and package the debug APKs:
```powershell
.\gradlew.bat :app:assembleFossDebug :app:assemblePlayDebug :wear:assembleDebug
```
The output APKs are located at:
```
app/build/outputs/apk/foss/debug/app-foss-debug.apk
app/build/outputs/apk/play/debug/app-play-debug.apk
wear/build/outputs/apk/debug/wear-debug.apk
```

Install directly onto a connected device via ADB:
```powershell
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## 📄 License & Third-Party Notices

This project's source code is open-source software licensed under the **[MIT License](LICENSE)**.

```
MIT License

Copyright (c) 2026 TirePressure Contributors
```

### Third-Party Typefaces & Assets
The bundled typefaces are distributed under their own upstream open-source licenses and are **not** covered by the project's MIT License:
- **Hubot Sans:** Copyright (c) 2022, GitHub Inc. ([SIL Open Font License 1.1](third_party/fonts/hubot-sans/LICENSE))
- **Inter:** Copyright (c) 2016-2024, The Inter Project Authors ([SIL Open Font License 1.1](third_party/fonts/inter/LICENSE.txt))

For full licensing terms, upstream repository references, and complete verbatim OFL-1.1 text, see **[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)**.
