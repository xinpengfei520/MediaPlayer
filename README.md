# MediaPlayer

**321 Media Player — a local-first Android audio/video player with dual playback engines, background music playback, subtitles, playlists, dark mode and six UI languages.**

**English** · [简体中文](README.zh-CN.md) · [日本語](README.ja.md) · [한국어](README.ko.md)

[![Version](https://img.shields.io/badge/version-1.2.0-blue.svg)](https://github.com/xinpengfei520/MediaPlayer/releases)
[![Platform](https://img.shields.io/badge/Platform-Android%2024%2B-3DDC84.svg)](https://github.com/xinpengfei520/MediaPlayer)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.22-7F52FF.svg)](https://github.com/xinpengfei520/MediaPlayer)
[![Gradle](https://img.shields.io/badge/Gradle-8.7-02303A.svg)](https://github.com/xinpengfei520/MediaPlayer)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Download](https://img.shields.io/badge/Download-v1.2.0-success.svg)](https://github.com/xinpengfei520/MediaPlayer/releases/latest)

[![GitHub stars](https://img.shields.io/github/stars/xinpengfei520/MediaPlayer.svg?style=social)](https://github.com/xinpengfei520/MediaPlayer/stargazers)
[![GitHub forks](https://img.shields.io/github/forks/xinpengfei520/MediaPlayer.svg?style=social)](https://github.com/xinpengfei520/MediaPlayer/network/members)
[![GitHub issues](https://img.shields.io/github/issues/xinpengfei520/MediaPlayer.svg)](https://github.com/xinpengfei520/MediaPlayer/issues)
[![PRs welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](https://github.com/xinpengfei520/MediaPlayer/pulls)

<p align="center">
  <img src="docs/images/architecture.webp" alt="MediaPlayer architecture" width="100%" />
</p>

<p align="center">
  <sub>UI layer → media core → player engines → local and network sources.</sub>
</p>

<p align="center">
  <a href="https://github.com/xinpengfei520/MediaPlayer/releases/latest">
    <img src="https://img.shields.io/badge/Download_v1.2.0-success?style=for-the-badge" alt="Download MediaPlayer" />
  </a>
</p>

---

## Table of contents

- [Why this project](#why-this-project)
- [Features](#features)
- [Architecture](#architecture)
- [Requirements](#requirements)
- [Installation](#installation)
- [Quick start](#quick-start)
- [Screenshots](#screenshots)
- [Project structure](#project-structure)
- [Compatibility and known limitations](#compatibility-and-known-limitations)
- [FAQ](#faq)
- [Roadmap](#roadmap)
- [Contributing](#contributing)
- [Author](#author)
- [License](#license)
- [Acknowledgements](#acknowledgements)
- [Star History](#star-history)

## Why this project

MediaPlayer is a practical Android media app and a readable reference for building one. It scans local videos and music with `MediaStore` under scoped storage, plays them with the platform `MediaPlayer` and Vitamio's FFmpeg engine, keeps music alive in a foreground service exposed over AIDL, and adds the features users expect from a daily player: background playback, MediaSession controls, subtitles, playlists, favorites, playback history, dark mode, and a six-language UI.

It is aimed at Android developers who want to study media lists, playback services, custom views, permissions, and localization in one project, and at users who want a local-first player without an account.

## Features

### Local media library

- Scans local videos and audio from `MediaStore` using scoped media permissions.
- Video thumbnails and audio album art.
- Search across local videos and music.
- Sort by name, duration, or size; filter by folder or artist.
- Favorites, playback history, and per-video resume positions.
- Multi-select mode: select all, batch favorite, share, or add to a playlist.

### Video playback

- Two engines: the system `MediaPlayer` (`SystemPlayerActivity`) and Vitamio (`VitamioPlayerActivity`), with an in-player switch.
- Portrait by default; fullscreen switches to landscape and keeps the original aspect ratio with letterboxing.
- Playback speed (0.5x–2.0x), aspect mode (fit/fill), sleep timer, and Picture-in-Picture on Android 8.0+.
- Subtitles: automatic same-name `.srt` / `.ass` / `.ssa` loading, manual file picker, UTF-8 / UTF-16 / GBK detection, and ±0.5s delay adjustment.
- Open `http`, `https`, and `rtsp` network streams directly.

### Music playback

- Foreground `MusicPlayerService` exposed over AIDL.
- MediaSession, audio focus, headset-unplug pause, and a MediaStyle notification.
- Mini player on the main screen and a full audio player with lyrics.
- Play queue with reordering and direct track selection.
- Sleep timer, playback speed, and a real per-session equalizer with presets.
- Per-track resume position, playback speed, and queue order persist across restarts.
- `.lrc` / `.txt` lyrics with encoding detection and a live audio visualizer.

### Media management

- Local playlists: create, rename, delete, add selected items, play entries, and remove entries.
- Playlist videos play as a queue; playlist audio plays through the music service by path.

### UI and settings

- Light, dark, or follow-system theme.
- Six languages: Simplified Chinese, Traditional Chinese (Hong Kong), Traditional Chinese (Taiwan), English, Japanese, and Korean.
- Player background picker, language switch, theme switch, privacy policy, and about dialog.
- Rounded controls and pressed states via xwidget; all dialogs use BasePopup; runtime permissions use XXPermissions.

### Online sources

- **Online music**: Audius public API trending tracks, playable in full.
- **Online video**: public sample clips from W3C, Video.js, and MDN. A licensed content source is still on the roadmap.

### Engineering

- Kotlin app module; the bundled `vitamio` library remains Java.
- AIDL service boundary, EventBus for playback events, Gson + SharedPreferences for local data.
- GitHub Actions for debug builds, unit tests, and tagged releases.
- Unit tests for SRT parsing, ASS/GBK subtitle loading, utilities, and string-resource parity.

## Architecture

```mermaid
graph TB
    subgraph UI["UI layer · Kotlin"]
        A[Activities]
        F[Fragments<br/>lists · search · playlists]
        V[Custom views<br/>lyrics · visualizer]
    end

    subgraph CORE["Media core"]
        S[MusicPlayerService<br/>AIDL · MediaSession]
        E[EventBus · MediaItem]
    end

    subgraph ENGINES["Player engines"]
        MP[Android MediaPlayer]
        VM[Vitamio<br/>Java + FFmpeg native]
    end

    subgraph DATA["Data and sources"]
        MS[MediaStore]
        NET[xUtils · Audius API]
        SAMPLE[Public sample videos]
        PREF[SharedPreferences · Gson]
    end

    A --> S
    S --> E
    E --> A
    A --> MP
    A --> VM
    F --> MS
    F --> NET
    F --> SAMPLE
    S --> PREF
    A --> V
```

- **UI layer** — activities and fragments host the library, search, settings, playlists, and both players; custom views render lyrics and the spectrum.
- **Media core** — `MusicPlayerService` owns the `MediaPlayer`, equalizer, queue, sleep timer, and MediaSession; the UI reaches it through `IMusicPlayerService.aidl`.
- **Player engines** — the system `MediaPlayer` handles mainstream formats; Vitamio adds FFmpeg-backed decoding for additional containers.
- **Data** — `MediaStore` for local media, Audius for online music, public sample URLs for online video, and `SharedPreferences` + Gson for history, favorites, playlists, resume positions, and settings.

## Requirements

| Item | Requirement |
| --- | --- |
| Platform | Android 7.0 (API 24)+ |
| SDK | `compileSdk` 34, `targetSdk` 34, `minSdk` 24 |
| Language | Kotlin 1.9.22 for the app; Java for the `vitamio` library |
| Build | Gradle 8.7, Android Gradle Plugin 8.5.0, JDK 17 |
| ABI | `arm64-v8a`, `armeabi-v7a` (Vitamio native libraries) |
| Network | Online music, sample videos, update checks, and voice recognition |

## Installation

### Option 1: Install the prebuilt release

Download the latest APK from [GitHub Releases](https://github.com/xinpengfei520/MediaPlayer/releases/latest) (`v1.2.0`). The app is distributed outside Google Play, so enable "Install unknown apps" for your browser or file manager first.

The app uses scoped media permissions, **not** all-files access:

- Android 13+: video and audio media permissions.
- Android 12 and below: read storage permission.

### Option 2: Build from source

```bash
git clone https://github.com/xinpengfei520/MediaPlayer.git
cd MediaPlayer
./gradlew :app:assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/MediaPlayer-V1.2.0-<date>.apk`. For a minified build:

```bash
./gradlew :app:assembleRelease
```

The release APK is written to `app/build/outputs/apk/release/MediaPlayer-V1.2.0-<date>.apk`.

> Release signing is configured from a local, git-ignored `keystore.properties` (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`). Without it, release builds are unsigned.

> The project depends on a few artifacts that were historically published on JCenter. `settings.gradle` keeps the Aliyun JCenter mirror; the first build needs network access.

## Quick start

Build, install, and launch the app on a connected device:

```bash
./gradlew :app:installDebug
adb shell am start -n com.xpf.mediaplayer/.activity.WelcomeActivity
```

Open **Local Videos** or **Local Music** to browse local media. **Online Videos** loads public sample clips, and **Online Music** loads Audius trending tracks. Long-press a local item to enter multi-select mode; open **Settings → Playlists** to manage playlists.

## Screenshots

| Online videos | Online music |
| --- | --- |
| ![Online videos](image/screenshot-online-video.png) | ![Online music](image/screenshot-online-music.png) |

| Settings | Player background |
| --- | --- |
| ![Settings](image/screenshot-settings.png) | ![Player background](image/screenshot-background.png) |

## Project structure

```text
MediaPlayer/
├── app/
│   └── src/main/
│       ├── aidl/             # IMusicPlayerService.aidl
│       ├── assets/           # iFlytek speech resources
│       ├── java/             # activities, fragments, service, adapters, utils
│       └── res/              # layouts, themes, six-language strings
├── vitamio/                  # Java + FFmpeg native player library
├── image/                    # Screenshots used in this README
├── docs/
│   ├── images/               # Architecture diagram
│   └── ROADMAP.md            # Requirements and roadmap
├── gradle/libs.versions.toml # Dependency versions
├── config.gradle             # SDK and app version
├── settings.gradle           # Modules and repositories
└── build.gradle              # Root plugins and config
```

## Compatibility and known limitations

| Area | Status |
| --- | --- |
| Android | 7.0 (API 24)+; `targetSdk` 34 |
| ABI | `arm64-v8a` and `armeabi-v7a` only, because of the Vitamio native libraries |
| Storage | Scoped media permissions; no all-files access |
| Local data | History, favorites, playlists, resume positions, and settings are stored locally |
| Online video | Public sample clips only; a licensed content source is on the roadmap |
| Online music | Audius public API; may be rate-limited or unavailable in some regions |
| Voice | The iFlytek SDK uses a demo AppID; replace it before shipping |
| Languages | Six supported locales; unsupported system languages fall back to Simplified Chinese |
| Vitamio | Third-party and effectively unmaintained since 2017; Java plus native code |
| Release builds | R8 minification and resource shrinking are enabled; debug builds include LeakCanary |
| Distribution | GitHub Releases and Pgyer; no Google Play listing yet |

## FAQ

<details>
<summary><b>Why is the local library empty?</b></summary>

The app only asks for scoped video and audio permissions. Grant the media permission when prompted, or enable it from the system app settings. The app does not request all-files access.
</details>

<details>
<summary><b>Why are the online videos only samples?</b></summary>

The online video tab currently uses public sample clips from W3C, Video.js, and MDN. A licensed content source is a pending product decision tracked in [the roadmap](docs/ROADMAP.md).
</details>

<details>
<summary><b>Which formats can it play?</b></summary>

Mainstream containers play through the system `MediaPlayer`. For additional formats, switch to the Vitamio engine, which adds FFmpeg-based decoding; what works depends on the device and the selected engine.
</details>

<details>
<summary><b>Is there a Kotlin version of Vitamio?</b></summary>

No. Vitamio is a Java wrapper around native FFmpeg libraries, and the upstream project has been idle since 2017. This app calls its Java API directly from Kotlin. For a maintained Kotlin-friendly engine, consider AndroidX Media3/ExoPlayer or libVLC.
</details>

<details>
<summary><b>Where are favorites, history, and playlists stored?</b></summary>

They are stored locally in `SharedPreferences` (with Gson for structured data). Uninstalling the app clears them; there is no account or cloud sync.
</details>

<details>
<summary><b>How do I change the language or theme?</b></summary>

Open **Settings → Language** or **Settings → Theme**. Theme supports follow-system, light, and dark; language supports follow-system plus the six bundled locales.
</details>

<details>
<summary><b>The build cannot resolve materialrefeshlayout or PgyerAndroidAppUpdate.</b></summary>

Those artifacts lived on JCenter. Keep the Aliyun JCenter mirror in `settings.gradle` and run the build with network access.
</details>

## Roadmap

The maintained backlog — priorities, current status, acceptance criteria, and effort — lives in [docs/ROADMAP.md](docs/ROADMAP.md). Top items:

- [ ] Decide and ship a real online video content source.
- [ ] Add media-library batch delete/rename (with scoped-storage delete requests) and M3U import/export.
- [ ] Add player gestures: brightness/volume, swipe seek, double-tap ±10s, long-press speed.
- [ ] Extend search with history and result grouping, and online music with search/categories.
- [ ] Prepare Play Store compliance: targetSdk upgrade, AAB, hosted privacy policy, data safety.
- [ ] Add service/UI tests and a lint gate in CI.

## Contributing

Contributions are welcome.

1. Fork the repository.
2. Create a branch: `git checkout -b feat/my-feature`.
3. Commit with [Conventional Commits](https://www.conventionalcommits.org/).
4. Open a pull request and describe what you tested.

Please keep changes focused and describe any device or Android version used for testing.

## Author

**xinpengfei520** ([@xinpengfei520](https://github.com/xinpengfei520))

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for the full text.

Copyright (c) 2016-2026 xinpengfei520

## Acknowledgements

- [AndroidX](https://developer.android.com/jetpack/androidx) and [Kotlin](https://kotlinlang.org/)
- [Glide](https://github.com/bumptech/glide)
- [EventBus](https://github.com/greenrobot/EventBus)
- [Gson](https://github.com/google/gson)
- [xUtils3](https://github.com/wyouflf/xUtils3)
- [Android-MaterialRefreshLayout](https://github.com/android-cjj/Android-MaterialRefreshLayout)
- [xwidget](https://gitee.com/pichs/xwidget)
- [BasePopup](https://github.com/razerdp/BasePopup)
- [XXPermissions](https://github.com/getActivity/XXPermissions)
- [LeakCanary](https://github.com/square/leakcanary)
- [Bugly](https://bugly.qq.com/)
- [iFlytek Open Platform](https://www.xfyun.cn/)
- [Audius](https://audius.co/)
- [VitamioBundle](https://github.com/yixia/VitamioBundle) by Yixia

---

If this project helps you, please consider giving it a ⭐.

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=xinpengfei520/MediaPlayer&type=Date)](https://star-history.com/#xinpengfei520/MediaPlayer&Date)
