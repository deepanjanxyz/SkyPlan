![SkyPlan](fastlane/metadata/android/en-US/images/featureGraphic.png)

# SkyPlan

**A Bengali-first daily companion for Android — the Bengali panjika, the day's weather and your reminders, built with Kotlin and Jetpack Compose.**

[![Universal PR Check](https://github.com/deepanjanxyz/SkyPlan/actions/workflows/universal-pr-check.yml/badge.svg)](https://github.com/deepanjanxyz/SkyPlan/actions/workflows/universal-pr-check.yml)
[![Auto Release](https://github.com/deepanjanxyz/SkyPlan/actions/workflows/auto-release.yml/badge.svg)](https://github.com/deepanjanxyz/SkyPlan/actions/workflows/auto-release.yml)
[![Latest release](https://img.shields.io/github/v/release/deepanjanxyz/SkyPlan)](https://github.com/deepanjanxyz/SkyPlan/releases/latest)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)

## Overview

SkyPlan keeps the Bengali day in one place. It shows the Bengali date next to the English one, names the festivals and pujas of the day, works out sunrise and sunset for where you are, and puts the local forecast beside all of it. Reminders you set on a Bengali date stay visible in the calendar, and a rain outlook warns you before you step out.

The app is **local-first**: reminders, saved places and the last forecast live on the device in a Room database and DataStore. There is no account and no server. Weather comes anonymously from Open-Meteo, with no API key and nothing sent about you.

**Alpha.** Every feature below works. Layout is still being tightened on unusual screen sizes, so you may meet rough edges — reports are welcome.

## Features

**Bengali calendar**
- The Bengali date for every day, shown beside the English date.
- Festivals, pujas and holidays from a built-in Bengali festival catalogue.
- Sunrise and sunset for your location, computed on the device rather than fetched.
- A dual calendar view, Bengali and English side by side.
- Open any day to see its Bengali date, its festival, and the reminders you set on it.
- A choice of how the Indian Bengali and English calendars appear.

**Weather**
- Live local forecast from Open-Meteo, for your own coordinates.
- Hour by hour through the next 24 hours.
- A seven-day outlook with daily highs, lows and rain.
- A rain outlook that the reminders use, so you know before you go out.
- The last forecast is kept on the device, so the screen is never empty.

**Reminders**
- Quiet reminders that arrive on time, scheduled with exact alarms.
- Attach a reminder to a Bengali date and see it in the calendar.
- Rain warnings on the days you care about.
- Reminders survive a reboot and battery optimisation.
- Back up and restore your reminders to a file whenever you like.

**Home-screen widgets**
- Weather: temperature, feels-like, rain outlook and place.
- Clock and Bengali date: a live clock beside both calendars.
- Reminders: what's coming, with quick complete and add.
- Quick schedule: the date, the weather and a one-tap time slot.
- Calendar grid: a Bengali and Gregorian month grid.
- Pujas and agenda: today's festivals and what comes next.

**Languages and themes**
- Bengali, Hindi and English throughout.
- Bengali numerals where they belong.
- Light, dark, high-contrast and tinted themes.
- Made for small phones as well as large screens.

**Privacy**
- No account and no sign-in.
- No analytics, no advertising, no trackers.
- Reminders and saved places stay on your device.
- Location is used only to place the forecast, and only when you allow it.

## Install

Download the signed APK from the [latest release](https://github.com/deepanjanxyz/SkyPlan/releases/latest). Runs on Android 7.0 and newer.

## Roadmap

Planned work, roughly in order. Priorities can shift, and issues or pull requests on any of these are welcome.

- [ ] **Promote the alpha to a stable release** — once the APK has been tested on real phones rather than only in CI.
- [ ] **Responsive layout pass** — screens currently use fixed spacing instead of the adaptive container, so narrow phones overlap and large screens waste space.
- [ ] **Screenshots** — capture the app on a small phone, a large phone and a tablet for the store listing.
- [ ] **Bundle a real Bengali font** — the bundled font is a Latin-only subset, so Bengali text falls back to the system font on every device.
- [ ] **Move the weather to a provider that allows commercial use** — the Open-Meteo free tier is non-commercial only, which blocks a paid or ad-supported release.
- [ ] **Rain alerts from the background** — notify when rain is due without opening the app.

## License

Released under the **GNU General Public License v3.0**. See [LICENSE](LICENSE).

Weather data by [Open-Meteo](https://open-meteo.com/), licensed CC BY 4.0.

---

<p align="center"><sub>Built with Kotlin and Jetpack Compose. Contributions are welcome — see <a href="CONTRIBUTORS.md">CONTRIBUTORS.md</a> and the <a href="CODE_OF_CONDUCT.md">Code of Conduct</a>.</sub></p>
