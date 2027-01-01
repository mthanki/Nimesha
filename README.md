# Nimesha

[![Download Latest APK](https://img.shields.io/badge/Download-Latest%20APK-E8A44C?style=for-the-badge&logo=android&logoColor=white)](https://github.com/mthanki/Nimesha/releases/latest)

**Nimesha** is a **100% offline, privacy-first, F-Droid-clean** Android app (~**1.80 MB** R8 APK) for counting your day calmly in **Muhurtas**, exploring classical **Puranic & Siddhantic Panchang** astronomy (1900–2100+), and zooming all the way from a **~213 ms Nimesha** to **Brahma's 311.04-trillion-year Mahakalpa**.

## Install on Android (3 Steps)

1. Tap **[Download Latest APK](https://github.com/mthanki/Nimesha/releases/latest)** and download **`Nimesha-latest.apk`**.
2. Open **`Nimesha-latest.apk`** from your **Notifications** or **Downloads** folder.
3. If Android asks, allow **Install unknown apps** for your browser or file manager once, then tap **Install**.

> **Privacy reassurance:** Nimesha has **zero** `INTERNET`, network, storage, or runtime location permissions — **zero** ads, **zero** trackers, **zero** accounts, and **100%** of its source code lives right here. Prefer automatic updates? Add `https://github.com/mthanki/Nimesha` in **[Obtainium](https://github.com/ImranR98/Obtainium)**.

---

## Features (`v0.7.2`)

- **Anti-Anxiety, Muhurta-First Hero Clock (5 Dead-Center Tap-to-Cycle Views)**
  - Fixed-height serene card with **zero vertical jump** and a full-bleed divided **`? Learn about <active mode>`** footer.
  - **1/5 · Muhurta (default):** pure luminous **Chandra (Moon) orb** rendered from live astronomical Moon–Sun elongation + **only the current Muhurta name** (zero numbers, zero `X/30`, zero minutes/seconds, zero range!).
  - **2/5 · Choghadiya & Prahar:** quality-colored Choghadiya, calm minutes left, and active Prahar (`1–4` Day/Night).
  - **3/5 · Muhurta : Kala:** live creeping `~96 s` ring + dead-center countdown + morphing `Muhurta : Kala` vector pair.
  - **4/5 · Ghati : Pala:** Siddhantic `~24 s` ring + dead-center countdown + morphing `Ghati : Pala` vector pair.
  - **5/5 · Live Nimesha:** classic concentric `bindu` dial + **liquid vector numeral morphing** per individual digit (zero-alloc `Canvas`, `405,000 Nimeshas` per local sunrise-to-sunrise day — *Vishnu Purana 1.3*).
- **Canonical Cosmic Time Engine (`Parmanu` → `311.04T` Mahakalpa)**
  - Pure Kotlin, dynamically derived from the astronomy engine (`Shaka Samvat + 3,179` rolling over every *Chaitra Shukla Pratipada* — never hardcoded!).
  - Shows *Shwetavaraha Kalpa*, *Vaivasvata Manvantara (7/14)*, *28th Mahayuga (28/71)*, *Kali Yuga*, *Srishti Samvat* (*Surya Siddhanta 1.24*), *Kalpa elapsed*, *Brahma's Day Time*, and *Dvitiya Parardha* progress.
  - Dedicated **Guide → Cosmic Time** page with your live Cosmic Address, unbroken 23-rung scale ladder (*Bhagavata Purana 3.11*, *Vishnu Purana 1.3 & 6.3*, *Surya Siddhanta 1.15–24*), all **14 Manvantaras**, `BigInteger` *Kalpa-in-Nimeshas*, and scholarly notes.
- **Full On-Device Panchang & Calendar (1900–2100+, Zero APIs)**
  - Jean Meeus *Astronomical Algorithms* (Sun Ch. 25, Moon Ch. 47 ELP2000 60-term series, nutation, ΔT) + Lahiri/Chitrapaksha ayanamsha + NOAA sunrise/sunset — **MIT-licensed, no AGPL Swiss Ephemeris**.
  - Vikram Samvat (**Kartikadi / Gujarati** default + **Chaitradi** toggle), Shaka Samvat, 60-year Samvatsara, Ayana, Ritu, Maas (**Amanta** default + **Purnimanta** toggle + automatic **Adhik Maas** detection).
  - Paksha, Tithi (+ exact end time, incl. Vriddhi/Kshaya), Vara (rolls over at local sunrise, not midnight), Nakshatra + Pada, Yoga, Karana, 30 named Muhurtas (incl. Brahma & Abhijit), Day & Night Choghadiya, Rahu Kaal / Yamaganda / Gulika, Hora, Prahar, and rule-based **Ekadashi** (**Smarta** / **Vaishnava** toggle), Purnima, Amavasya, Pradosh, Sankashti, and major festivals.
  - Swipeable **1900–2100 Calendar** pager with jump-to-month/year dialog and Vrat dots.
- **5 Native Home-Screen Widgets (Zero Background Battery Drain)**
  - **Nimesha Compact** (`4×1`) · **Nimesha Vedic Card** (`4×2`) · **Nimesha Muhurta** (`2×2`, pure live *Chandra* orb + current Muhurta name only — zero numbers!) · **Nimesha Choghadiya** (`2×1` resizable to `3×1`) · **Nimesha Cosmic** (`4×1`).
  - Uses native Android `Chronometer` countdowns (zero wakeups) and `AlarmManager` boundary refreshes (exact when permitted, safe inexact fallback otherwise).
  - *Why no 213 ms Nimesha on the home screen?* Android widgets cannot animate at ~5 Hz without killing battery; the live 213 ms pulse stays inside the app and Desk Clock.
- **Guide Hub + 1-Tap Explainers & Localization (`EN / हिं / गुज / सं`)**
  - Clean Hub + Drill-Down Guide (no filter-chip clutter, zero chevrons), searchable Reference Dictionary, and 1-tap explanations across `Now`, `Timeline`, and `Calendar`.
  - Full English, Hindi, Gujarati, and Sanskrit labels persisted via DataStore, plus **12-hour AM/PM** (default) or **24-hour** clock format.
- **Landscape Desk Clock & `DreamService`**
  - Full-screen tap-to-cycle Vedic display with Red Night Mode and subtle burn-in drift.
- **Privacy & Footprint**
  - Only `RECEIVE_BOOT_COMPLETED` and `SCHEDULE_EXACT_ALARM` (plus Android's internal dynamic-receiver permission).
  - Zero `INTERNET`, storage, or location permissions (ships a curated offline Indian & global city catalog with coordinates and IANA time zones).
  - Vector drawables and Compose Canvas only — **zero raster images**.

---

## Build from Source

Requires JDK 17 and Android SDK (API 35).

```powershell
$env:JAVA_HOME = "C:\Users\Mehul\AppData\Local\Programs\MicrosoftJDK\jdk-17"
.\gradlew.bat --no-daemon testDebugUnitTest assembleDebug assemblePerf
```

- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
- R8-optimized APK (debug-signed for side-by-side testing): `app/build/outputs/apk/perf/app-perf.apk` (~**1.80 MB**)
- Unit tests: `36/36` JVM tests covering Vedic time math, lunar phase math, solar events, Panchang transitions, Adhik Maas, Cosmic Time identities & meanings (`EN/HI/GU/SA`), Vrat rules, localization, and morphing digit geometry.

## License

MIT — see [LICENSE](LICENSE).
