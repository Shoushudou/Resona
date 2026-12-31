
<p align="center">
  <img src="assets/resona-banner.svg" alt="Resona" height="120"/>
</p>

<p align="center">
  <a href="https://github.com/Shoushudou/Resona/releases/latest">
    <img src="https://img.shields.io/github/v/release/Shoushudou/Resona?include_prereleases&logo=github&style=for-the-badge&label=Latest%20Release" alt="Latest release">
  </a>
  <a href="https://github.com/Shoushudou/Resona/releases">
    <img src="https://img.shields.io/github/downloads/Shoushudou/Resona/total?logo=github&style=for-the-badge" alt="Total downloads">
  </a>
  <img src="https://img.shields.io/badge/Android-11%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 11+">
  <img src="https://img.shields.io/badge/License-GPLv3-blue?style=for-the-badge" alt="GPLv3 license">
</p>

## What It Is

Resona is an Android music player maintained by Shoushudou, built on the work of developer Theo Vilardo ([@lostf1sh](https://github.com/lostf1sh)) and open-source contributors. It focuses on local playback, self-hosted music libraries, expressive Material 3 UI, and user-controlled online lookups.

The app works offline by default. Optional online services are disabled until you enable them in setup or settings.

Android application ID: `com.shoushudou.resona`

## Public Android build

This repository is the free, open-source edition of Resona. Both Stable and Alpha include all features, including direct audio output and the metadata editor. This build does not require Google Play Services and does not include Play billing, Firebase, Cast or Wear OS.

## Features

| Area | Highlights |
| --- | --- |
| Playback | Media3 playback engine, FFmpeg & MIDI support, gapless playback, crossfade, play/pause fade, custom transitions, circular queue, skip silence, A-B repeat, EBU R128 loudness analysis, sleep timer (with Android 16 Live Update & Quick Settings tile), external file playback |
| Audio & DSP | Multi-band equalizer with per-playlist presets, up to 16-band parametric EQ, ~8,800 AutoEq headphone correction profiles, crossfeed, night mode compressor, ARM64 NEON C++ DSP acceleration, rhythm haptics (Android 12+) |
| Library | Local scanning for MP3, FLAC, AAC, OGG, Opus, WAV, M4A, ALAC, albums, artists, genres, folders, favorites, playlists (with M3U & Exportify CSV import), audio bookmarks, listening stats, monthly & yearly Recaps, metadata & cover-art editing |
| Discovery & Mixes | Offline Smart Mix composer, Daily Mix, Your Mix with customizable expressive collages, Keep Playing / Start Radio, shareable song, lyrics, and listening receipt cards |
| Self-hosted & Radio | Multi-server Navidrome/Subsonic (gonic, LMS, Nextcloud Music, Airsonic, Subsonic) and Jellyfin login, two-way favorites & playlist sync, transcoding quality controls, app-private offline downloads, and live Internet Radio via Radio Browser |
| Lyrics | Embedded lyrics, local `.lrc`/TTML word-by-word sync, server lyrics, lyrics import/editing, optional LRCLIB lookup |
| Artwork | Local artwork, adaptive album-art palette extraction, optional Deezer artist image lookup, low-RAM adaptive decoding |
| Metadata & Scrobbling | On-demand MusicBrainz matching for recording, release, and artist identifiers; optional ListenBrainz scrobbling |
| UI & Widgets | Jetpack Compose, Material 3 Expressive, dynamic color & AMOLED theme, alternate app icons, adaptive tablet/foldable layouts, predictive back, Glance widgets (player, pill, and live lyrics) |
| Backup & Automation | Encrypted/plain `.pxpl` backup & restore for preferences, playlists, favorites, bookmarks, lyrics, transitions, and stats; opt-in broadcast intents for Tasker, Automate, and MacroDroid ([docs/automation.md](docs/automation.md)) |
| Android Auto | Browse Recently played, Liked Songs, playlists, albums, artists and songs (including Navidrome/Subsonic and Jellyfin), search, and voice requests in the car |

## Android Auto

Android Auto works in this build without Google Play Services inside Resona. Your library, including Navidrome/Subsonic and Jellyfin songs, appears in the car with search and "play …" voice requests.

Only Android Auto, the Android Automotive media apps, system-trusted controllers such as Bluetooth, and Resona itself can browse or search your library; other apps can still use the standard playback controls.

Android Auto hides media apps that were not installed from Google Play until you allow them:

1. On GrapheneOS, install Android Auto from the GrapheneOS App Store, then grant its permissions in **Settings → Apps → Sandboxed Google Play → Android Auto**.
2. Open Android Auto's settings and tap **Version** ten times to turn on developer settings.
3. In the overflow menu, open **Developer settings** and turn on **Unknown sources**.

Steps 2 and 3 are the same on stock Android.

## Online Services

Resona separates offline playback from network lookups.

| Service | Purpose | Default |
| --- | --- | --- |
| Navidrome/Subsonic | Multi-server self-hosted library sync, streaming, two-way likes/playlists, and offline downloads | User login required |
| Jellyfin | Self-hosted library sync, streaming, two-way playlists, and offline downloads | User login required |
| ListenBrainz | Scrobble played tracks with offline queue retry | User token required |
| Radio Browser | Browse, search, and stream live Internet radio stations | Only when opening Radio |
| MusicBrainz | On-demand metadata matching and identifier enrichment | Only when requested |
| LRCLIB | Search online lyrics when local or embedded lyrics are missing | Off |
| Deezer | Fetch missing artist artwork and cache it locally | Off |
| Kuromoji IPADIC (Maven Central) | One-time SHA-256-verified Japanese Kanji romanization dictionary download (falls back to built-in Android ICU offline) | Only on first Japanese lyrics romanization, on an unmetered network |

LRCLIB and Deezer can be enabled during first-run setup or later from `Settings > Music Management > Optional online services`. MusicBrainz searches run only when you choose the lookup action for a track.

## Requirements

| Requirement | Version |
| --- | --- |
| Android | 11 or newer, API 30+ |
| JDK | 21 |
| Android SDK | compile 37.1, target 37 |
| Android NDK & CMake | NDK `27.2.12479018`, CMake `3.22.1` (for native NEON audio DSP) |

## Build From Source

Clone the repository:

```sh
git clone https://github.com/Shoushudou/Resona.git
cd Resona
```

Build the debug APK:

```sh
JAVA_HOME=/usr/lib/jvm/java-21-openjdk ./gradlew :app:assembleDebug
```

Build one universal debug APK for local installation:

```sh
JAVA_HOME=/usr/lib/jvm/java-21-openjdk ./gradlew :app:assembleDebug -Presona.enableAbiSplits=false
```

Build an unsigned universal release APK for verification:

```sh
JAVA_HOME=/usr/lib/jvm/java-21-openjdk ./gradlew :app:assembleRelease -Presona.enableAbiSplits=false -Presona.disableReleaseSigning=true
```

Run unit tests:

```sh
JAVA_HOME=/usr/lib/jvm/java-21-openjdk ./gradlew :app:testDebugUnitTest
```

Generate the baseline profile with a connected device or emulator:

```sh
JAVA_HOME=/usr/lib/jvm/java-21-openjdk ./gradlew :app:generateReleaseBaselineProfile -Presona.enableAbiSplits=false -Presona.disableReleaseSigning=true
```

## Download

Use [Resona releases](https://github.com/Shoushudou/Resona/releases). Choose `Resona-<version>-<code>-arm64-v8a.apk` for most devices or `armeabi-v7a` for older 32-bit devices. Both are the same FOSS edition. Older beta releases from before the move use a different application ID. Check for `com.shoushudou.resona` before installing.

In Obtainium, add `https://github.com/Shoushudou/Resona` as a new source. Enable prereleases only if you want Alpha builds. Until the stable 1.0.0 is out, an Alpha update can require clearing the app data, so export a backup in **Settings → Backup & Restore** before each one. **Settings → Updates** also lets you select Stable or Alpha. Automatic daily checks are off by default. Switching channels waits for a newer build. After an upgrade, the first launch shows the installed version and a link to its release notes.

### Moving from another music player

1. In your old app, open **Settings → Backup & Restore → Export Backup**. Save the `.pxpl` file outside the app and keep the password if you encrypted it.
2. Install Resona alongside your old app. No uninstall is required. During setup, restore the backup or use **Settings → Backup & Restore → Import Backup**.
3. Let the library scan finish and check your playlists, favorites and listening history. Sign back into your servers and download any offline tracks again. Keep the old app and the backup until you have verified the transfer.

## Support

Original developer: [Theo Vilardo (@lostf1sh)](https://github.com/lostf1sh).

## Project Structure

```text
app/src/main/java/com/shoushudou/resona/
- data/             Room, repositories, preferences, services, workers
- di/               Hilt modules and qualifiers
- presentation/     Compose screens, components, navigation, ViewModels
- ui/               Theme and Glance widgets
- utils/            Shared utilities

baselineprofile/      Macrobenchmark and baseline profile generation
```

## Tech Stack

| Area | Technology |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose |
| Design | Material 3 |
| Playback & DSP | AndroidX Media3, ExoPlayer, FFmpeg, C++ / ARM64 NEON NDK |
| Database | Room |
| Dependency Injection | Hilt |
| Preferences | DataStore |
| Background Work | WorkManager |
| Networking | Retrofit, OkHttp |
| Images | Coil |
| Metadata | TagLib |

## Contributing

Contributions are welcome. Open an issue or pull request with a focused change and include test/build results when possible.

Useful local checks:

```sh
JAVA_HOME=/usr/lib/jvm/java-21-openjdk ./gradlew :app:compileDebugKotlin
JAVA_HOME=/usr/lib/jvm/java-21-openjdk ./gradlew :app:lintDebug
JAVA_HOME=/usr/lib/jvm/java-21-openjdk ./gradlew :app:testDebugUnitTest
```

Contributor guidelines: [CONTRIBUTING.md](CONTRIBUTING.md)

Performance architecture: [app/performance_analysis.md](app/performance_analysis.md)

Automation intents: [docs/automation.md](docs/automation.md)

Release process: [docs/RELEASE.md](docs/RELEASE.md)

Privacy policy: [PRIVACY.md](PRIVACY.md)

Security policy: [SECURITY.md](SECURITY.md)

## License

The current Resona codebase is licensed under the [GNU General Public License v3.0](LICENSE) (`SPDX-License-Identifier: GPL-3.0-or-later`).



```
Resona
Copyright (C) 2026 Theo Vilardo and Shoushudou

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program.  If not, see <https://www.gnu.org/licenses/>.
```

Distributed APKs include third-party components under their own licenses. In particular, the optional FFmpeg decoder dependency `org.jellyfin.media3:media3-ffmpeg-decoder` is GPL-3.0; see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

<p align="center">
  Original developer: <a href="https://github.com/lostf1sh">Theo Vilardo (@lostf1sh)</a><br/>
  Maintained by <a href="https://github.com/Shoushudou">Shoushudou</a>
</p>
<p align="center">
  Logo designed by <a href="https://github.com/NPSummers">Aureal</a>.
</p>
