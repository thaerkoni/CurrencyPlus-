# Currency Plus — Native Android Project

**Package:** `com.currencyplus.converter`  
**Version:** `1.0.0` (Code `1`)  
**Stack:** Kotlin · Jetpack Compose · Material Design 3 · Lightweight MVVM · Android 8.0+ (`minSdk 26`, `targetSdk 35`)

## Key Features
- **Premium Identity:** Royal Midnight Navy (`#101B30`) & Champagne Gold (`#C9A66B`), adaptive icon, native Android 12+ splash screen, edge-to-edge UI.
- **Main Converter:** Side-by-side horizontal currency cards (source physically left, destination physically right), central circular gold refresh button, swap button, instant `BigDecimal` conversion (2–6 decimals, default 5), auto-sizing amount display, copy/share/save actions.
- **Interactive Historical Chart:** Embedded directly on the home screen with 4 periods (`7D` / `1M` / `3M` / `1Y`), translucent golden gradient fill, touch/drag scrubbing, and High / Low / Average / Change% stats. Never generates fake market data.
- **Full Localization:** English (LTR) & Arabic (RTL) with immediate switching, device-language detection on first launch, and hamburger menu + converter cards pinned physically left/side-by-side.
- **Local Persistence:** `SharedPreferences` + `org.json` for preferences, favorites (default: USD, EUR, ILS, JOD, CNY, GBP), conversion history (deduplicated), cached exchange rates, and cached historical series.
- **Zero Bloat:** No Firebase, no login, no ads, no trackers, no paid SDKs.

## Exchange Rate Provider Status (Yahoo Finance)
- Modular `ExchangeRateProvider` interface with `YahooFinanceProvider`.
- Yahoo does not currently offer a free, public, officially licensed Yahoo Finance market-data API for app redistribution, and Yahoo's Terms of Service restrict automated scraping/unauthorized endpoint use.
- No unauthorized endpoints, cookie/crumb workarounds, Open Exchange Rates, or Frankfurter integrations are used.
- To enable live fetching once you have an authorized endpoint/license, set `AUTHORIZED_YAHOO_ENDPOINT` in `app/build.gradle.kts` (HTTPS URL returning the chart JSON schema) or plug a new class implementing `ExchangeRateProvider` into `MainViewModel.kt`.

## Build & Export (Android Studio / Gradle)
1. Open the `CurrencyPlus` folder in Android Studio (JDK 17, Android SDK 35).
2. Let Gradle sync using the included `gradle/libs.versions.toml` version catalog.
3. Run unit tests: `./gradlew test`
4. Build debug APK: `./gradlew assembleDebug`
5. Export signed Google Play AAB: create `keystore.properties` in the project root (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`) and run `./gradlew bundleRelease`.
