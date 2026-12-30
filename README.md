<div align="center">
  <img src="app/src/main/res/drawable-nodpi/exotify_wordmark.png" alt="Exotify" width="300" />

# Music is more than a track.

**A customizable Android music player, built around the listening experience.**

![Android](https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)
![GPL 3](https://img.shields.io/badge/License-GPL--3.0-ff512f)
![Version](https://img.shields.io/badge/Build-v1.1.0-orange)

[Download APK](https://github.com/deba12-tech/Expotify/releases/download/v1.1.0/Exotify-v1.1.0-arm64.apk) · [Report an issue](https://github.com/deba12-tech/Expotify/issues) · [Build from source](#build-from-source)
</div>

---

## What is Exotify?

Exotify reimagines the experience of listening on Android. Its seven distinct visual player themes share a single playback engine and queue, so you can change the appearance without changing the way your music plays. It is an independent GPL-3.0 fork of Mochy Music, with a redesigned identity and player experience by **Debangan Roy**.

## Screenshots

Actual screenshots captured directly from the Android v1.1.0 test build on an Android Studio virtual phone. The player uses a generated silent local test file, not a commercial recording or mockup.

<table><tr><td align="center"><b>Porcelain</b></td><td align="center"><b>Sleeve</b></td><td align="center"><b>Obsidian</b></td><td align="center"><b>Cover Flow</b></td></tr>
<tr><td><img src="screenshots/04-porcelain.png" alt="Porcelain player" width="180"></td><td><img src="screenshots/06-sleeve.png" alt="Sleeve player" width="180"></td><td><img src="screenshots/07-obsidian.png" alt="Obsidian player" width="180"></td><td><img src="screenshots/08-cover-flow.png" alt="Cover Flow player" width="180"></td></tr></table>

<table><tr><td align="center"><b>Cassette</b></td><td align="center"><b>Lyric Orbit</b></td><td align="center"><b>Prism</b></td><td align="center"><b>Theme selector</b></td></tr>
<tr><td><img src="screenshots/09-cassette.png" alt="Cassette player" width="180"></td><td><img src="screenshots/10-lyric-orbit.png" alt="Lyric Orbit player" width="180"></td><td><img src="screenshots/11-prism.png" alt="Prism player" width="180"></td><td><img src="screenshots/05-theme-selector.png" alt="Theme selector player" width="180"></td></tr></table>

<details>
<summary>Onboarding and local music library</summary>

<table><tr><td align="center"><b>Welcome</b></td><td align="center"><b>Local import</b></td><td align="center"><b>Library</b></td></tr><tr><td><img src="screenshots/01-welcome.png" width="180" alt="Welcome screen"></td><td><img src="screenshots/02-local-import.png" width="180" alt="Successful local music import"></td><td><img src="screenshots/03-library.png" width="180" alt="Local library"></td></tr></table>

</details>

## Player studio

| Theme | Visual language |
| :-- | :-- |
| Porcelain | Red vinyl, tactile knobs and a bright paper surface |
| Sleeve | Album-sleeve composition and warm paper |
| Obsidian | Dark vinyl and brushed-metal accents |
| Cover Flow | Layered artwork and amber glass |
| Cassette | Mechanical tape and graphite |
| Lyric Orbit | A circular, lyric-focused interface |
| Prism | Frosted glass, violet tones and luminous artwork |

The layouts include theme-specific track-change animations and a saved theme preference.

## Features

- Playback controls, queue, seek, playlists and library management using the inherited player engine.
- Local music playback and optional compatible provider integrations; no Exotify-hosted music server.
- Equalizer and sound customization, where supported.
- Lyrics display when lyrics are available from an authorized source.
- Android media-session controls with an optional Exotify compact lock-screen card (requires user enabling it; lock-screen appearance varies by manufacturer).
- Transparent Exotify branding and developer credit.

## Install

1. Open [Releases](https://github.com/deba12-tech/Expotify/releases).
2. Download the [ARM64 v1.1.0 APK](https://github.com/deba12-tech/Expotify/releases/download/v1.1.0/Exotify-v1.1.0-arm64.apk).
3. Verify its SHA-256 checksum in the release notes and install it on a supported Android device.

The distributed artifact is a **debug test build**, not a Play Store release: ARM64 (arm64-v8a), Android 7.0+ (minimum API 24), version 1.1.0 (89), package `com.debangan.exotify.debug`. Allow installation from your chosen source only when you trust it. The exact manufacturer-specific controls and all playback integrations have not been independently verified. The APK launched on an Android Studio virtual phone; local file import, playback, and all seven player layouts were verified there. This does not guarantee compatibility or performance on every physical device.

## Build from source

### Requirements

- Android Studio with JDK 21 (or equivalent JDK)
- Android SDK platform 37; NDK `27.0.12077973`; CMake `3.22.1`
- Gradle wrapper 9.3.1 and internet access to resolve dependencies for a fresh checkout

```sh
git clone https://github.com/deba12-tech/Expotify.git
cd Expotify
./gradlew :app:assembleArm64GmsDebug
```

On Windows, use `gradlew.bat :app:assembleArm64GmsDebug`. Use Android Studio’s SDK Manager to install the listed SDK/NDK components. The built debug APK appears under `app/build/outputs/apk/`. Optional external integration credentials are not shipped; feature availability may differ without them. Never commit local properties or signing keys.

## Architecture

| Directory | Responsibility |
| :-- | :-- |
| `app/` | Compose UI, application logic, Media3 playback, settings, resources and native DSP |
| `modules/` | Optional provider/module APIs and packs |
| `providers/` | Provider-specific integrations |
| `gradle/` | Gradle wrapper and version configuration |
| `tools/`, `scripts/` | Supporting development utilities |

## Responsible use

Exotify does not grant access to any music catalog or subscription. Use local audio you are authorized to play, and comply with each provider’s authentication, availability, licensing and terms. Music files and private integration credentials are not included. Optional integrations are inherited and have not all been tested for this release.

## Contributing

Bug reports and reproducible performance observations are welcome. Include your phone model, Android version, Exotify version, steps to reproduce, and expected versus actual behavior. Redact personal data and tokens.

## License & credits

Exotify is distributed under the [GNU General Public License v3.0](LICENSE). It is derived from [Mochy Music](https://github.com/realidkroo/Mochy-Music), upstream commit [`7fdce1d`](https://github.com/realidkroo/Mochy-Music/commit/7fdce1d79c68f3be92aa0673cb66480d93a27218), and retains the original authors’ copyright notices and [third-party notices](app/src/main/assets/licenses/third_party_notices.txt). See [UPSTREAM.md](UPSTREAM.md) for provenance and [CHANGELOG.md](CHANGELOG.md) for this release.

<div align="center"><strong>Exotify · Developed by Debangan Roy</strong></div>
