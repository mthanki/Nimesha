# Nimesha

**Nimesha** is a 100% offline, privacy-first, F-Droid-clean Android app featuring a live Puranic Vedic clock (**Vishnu Purana 1.3**), an optional Siddhantic clock (**Surya Siddhanta**), and a pure Kotlin on-device Panchang & Hindu calendar astronomy engine (1900–2100+).

## Features

- **Live Puranic Vedic Clock (Vishnu Purana 1.3)**
  - `15 Nimeshas = 1 Kashtha` · `30 Kashthas = 1 Kala` · `30 Kalas = 1 Muhurta` · `30 Muhurtas = 1 Ahoratra` (`405,000 Nimeshas` per local sunrise-to-sunrise day — ~213 ms blink pulse)
  - 1-tap toggle to **Siddhantic scale** (`60 Vipalas = 1 Pala`, `60 Palas = 1 Ghati`, `60 Ghatis = 1 Ahoratra`)
- **On-device Panchang & Calendar Engine (Pure Kotlin, Zero APIs)**
  - Jean Meeus *Astronomical Algorithms* (Sun Ch. 25, Moon Ch. 47 ELP2000 60-term series, nutation, ΔT) + Lahiri/Chitrapaksha ayanamsha + NOAA sunrise/sunset — **MIT-licensed, no AGPL Swiss Ephemeris**
  - Vikram Samvat (**Kartikadi / Gujarati** default + **Chaitradi** toggle), Shaka Samvat, 60-year Samvatsara
  - Ayana, Ritu, Maas (**Amanta** default + **Purnimanta** toggle + automatic **Adhik Maas** detection)
  - Paksha, Tithi (+ exact end time), Vara (rolls over at local sunrise, not midnight), Nakshatra + Pada (+ exact end time), Yoga, Karana
  - Sunrise / Sunset, **30 named Muhurtas** (including **Brahma** & **Abhijit Muhurta**), Day & Night **Choghadiya**, **Rahu Kaal / Yamaganda / Gulika**, **Hora**, **Prahar**
  - Offline rule-based **Ekadashi** (**Smarta** / **Vaishnava** toggle), Purnima, Amavasya, Pradosh, Sankashti Chaturthi, and major festival markers
- **Home-Screen Widgets (Zero Background Battery Drain)**
  - **4×1 Compact Bar**: Maas · Paksha · Tithi, current Muhurta/Choghadiya, live native countdown, sunrise/sunset
  - **4×2 Full Vedic Card**: Samvat · Samvatsara · Ayana · Ritu, Maas · Paksha · Tithi (+ end time), Vara · Nakshatra, current Muhurta + Choghadiya + Ghati/Kala, live native countdown, Rahu Kaal
  - Uses native Android `Chronometer` countdowns (zero wakeups) and `AlarmManager` boundary refreshes (exact when permitted, safe inexact fallback otherwise)
  - *Why no 213 ms Nimesha on the home screen?* Android widgets cannot animate at ~5 Hz without killing battery. The 213 ms Nimesha blink runs live inside the app and Landscape Desk Clock / `DreamService`, while widgets stay silent between exact Muhurta/Choghadiya/Tithi boundaries.
- **Landscape Desk Clock & `DreamService`**
  - Full-screen live `Muhurta : Kala : Kashtha : Nimesha` (or `Ghati : Pala : Vipala`) display
  - Red Night Mode toggle and subtle periodic burn-in drift
- **Multilingual (EN / हिं / गुज / सं)**
  - Switch between English, Hindi, Gujarati, and Sanskrit labels (persisted via DataStore)
- **Privacy & Permissions**
  - Zero `INTERNET`, zero `ACCESS_NETWORK_STATE`, zero storage permissions, zero runtime location permissions (ships a curated offline world & Indian city catalog with exact coordinates and IANA time zones)
  - Zero Play Services, Firebase, analytics, or closed SDKs
  - Vector drawables and Compose Canvas only — zero raster assets

## Build

Requires JDK 17 and Android SDK (API 35).

```powershell
$env:JAVA_HOME = "C:\Users\Mehul\AppData\Local\Programs\MicrosoftJDK\jdk-17"
.\gradlew.bat --no-daemon testDebugUnitTest assembleDebug
```

Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## License

MIT — see [LICENSE](LICENSE).
