# SkyPlan

A Bengali-first daily companion for Android: the Bengali panjika, the day's weather
and your reminders, in one app.

> **Status: alpha.** Everything below works, but layout is still being tightened on
> unusual screen sizes. Releases are published automatically; see [Releases](../../releases).

## What it does

| | |
| :--- | :--- |
| **Bengali calendar** | Bengali date beside the English one, festival and puja catalogue, sunrise and sunset computed on device |
| **Weather** | Live local forecast from [Open-Meteo](https://open-meteo.com/) — hourly for 24 hours and a seven-day outlook |
| **Reminders** | Timed reminders with exact alarms, tied to Bengali dates, with a rain outlook |
| **Widgets** | Six home-screen widgets: weather, clock and date, reminders, quick schedule, calendar grid, pujas and agenda |
| **Languages** | Bengali, Hindi and English |

No account, no analytics, no advertising. Weather is fetched anonymously; reminders and
saved places stay on the device.

## Screenshots

Screenshots live in `fastlane/metadata/android/en-US/images/phoneScreenshots/` and are
uploaded to the Play listing from there.

## Building

Requires JDK 17 or newer and the Android SDK (compileSdk 37).

```bash
./gradlew assembleDebug      # debug build
./gradlew assembleRelease    # release build, signed when the signing values are present
./gradlew test               # unit tests
```

Release signing is read from the environment, so no keystore is ever committed:

| Variable | Purpose |
| :--- | :--- |
| `KEYSTORE_PATH` | path to the PKCS12 keystore |
| `SIGNING_STORE_PASSWORD` | keystore password |
| `SIGNING_KEY_ALIAS` | key alias inside the keystore |
| `SIGNING_KEY_PASSWORD` | key password |

Without them the release build is simply unsigned, which is fine for local work.

## Project layout

```
app/                 application module, navigation, theme
core/calendar        Bengali calendar engine, festivals, solar times
core/designsystem    theme tokens, palette, typography, shared components
core/localization    Bengali, Hindi and English strings, Bengali numerals
core/location        location tracking
core/reminders       Room storage, scheduling, notifications, backup
core/weather         Open-Meteo client, Room cache, preferences
features/…           today, calendar, reminders, weather, widgets
```

## Releasing

Merges to `main` that touch shipping files must carry a higher `versionCode` and a
SemVer `versionName`. The `Auto Release` workflow then builds, signs, verifies and
publishes the APK with checksums. Version guards run on pull requests.

## Licence

GNU General Public License v3.0 — see [LICENSE](LICENSE).
