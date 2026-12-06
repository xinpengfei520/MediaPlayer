# MediaPlayer

**321 Mobile Media Player — an Android audio/video player demo with dual playback engines (system MediaPlayer + Vitamio), a bound music service, synchronized lyrics, and an audio visualizer.**

**English** · [简体中文](README.zh-CN.md) · [日本語](README.ja.md) · [한국어](README.ko.md)

[![Version](https://img.shields.io/badge/version-1.0.6-blue.svg)](https://github.com/xinpengfei520/MediaPlayer/releases)
[![Platform](https://img.shields.io/badge/Platform-Android%2024%2B-3DDC84.svg)](https://github.com/xinpengfei520/MediaPlayer)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.22-7F52FF.svg)](https://github.com/xinpengfei520/MediaPlayer)
[![Gradle](https://img.shields.io/badge/Gradle-8.7-02303A.svg)](https://github.com/xinpengfei520/MediaPlayer)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Download](https://img.shields.io/badge/Download-v1.0.6-success.svg)](https://github.com/xinpengfei520/MediaPlayer/releases/latest)

[![GitHub stars](https://img.shields.io/github/stars/xinpengfei520/MediaPlayer.svg?style=social)](https://github.com/xinpengfei520/MediaPlayer/stargazers)
[![GitHub forks](https://img.shields.io/github/forks/xinpengfei520/MediaPlayer.svg?style=social)](https://github.com/xinpengfei520/MediaPlayer/network/members)
[![GitHub issues](https://img.shields.io/github/issues/xinpengfei520/MediaPlayer.svg)](https://github.com/xinpengfei520/MediaPlayer/issues)
[![PRs welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](https://github.com/xinpengfei520/MediaPlayer/pulls)

<p align="center">
  <img src="docs/images/architecture.webp" alt="MediaPlayer architecture" width="100%" />
</p>

<p align="center">
  <sub>UI layer → media core → player engines → data and network sources.</sub>
</p>

<p align="center">
  <a href="https://github.com/xinpengfei520/MediaPlayer/releases/latest">
    <img src="https://img.shields.io/badge/Download_v1.0.6-success?style=for-the-badge" alt="Download MediaPlayer" />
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

MediaPlayer is a hands-on Android demo for building a media app from scratch. It scans local videos and audio with `MediaStore`, plays files with the platform `MediaPlayer` and with Vitamio's FFmpeg-based engine for broader format coverage, keeps background playback in a bound service exposed over AIDL, and renders synchronized lyrics plus a live audio spectrum. Network, search, and voice screens show how the same UI composes with different data sources.

It is aimed at Android developers who want a readable reference for media lists, playback services, custom views, and speech integration rather than a production media player.

## Features

- ✅ **Local media library** — scans videos and audio from `MediaStore` and renders them in list views.
- ✅ **Dual playback engines** — the system `MediaPlayer` (`SystemPlayerActivity`) and Vitamio (`VitamioPlayerActivity`) for wider format support.
- ✅ **Bound music service** — `MusicPlayerService` exposes its API through AIDL, supports sequential, single-loop, and all-loop modes, and posts a status-bar notification.
- ✅ **Synchronized lyrics** — parses `.lrc`/`.txt` files with GBK/UTF-8/UTF-16 detection and scrolls and highlights the current line.
- ✅ **Audio visualizer** — real-time FFT bars driven by Android's `Visualizer`.
- ✅ **Network feeds** — a trailer list and a social feed loaded with xUtils + Gson, with Glide, Picasso, GIF, and JiaoZi video widgets.
- ✅ **Search and voice** — CNTV search API, iFlytek speech recognition, and text-to-speech.
- ✅ **Voice Q&A demo** — a conversation screen that recognizes speech and synthesizes answers.
- ✅ **Developer conveniences** — pull-to-refresh, PhotoView zoom, Bugly crash reporting, LeakCanary in debug builds, Pgyer update checks, and `screenMatch` dimensions for multiple screen widths.

## Architecture

```mermaid
graph TB
    subgraph UI["UI layer · Kotlin"]
        A[Activities]
        F[Fragments]
        V[Custom views<br/>lyrics · visualizer]
    end

    subgraph CORE["Media core"]
        S[MusicPlayerService<br/>AIDL]
        E[EventBus · MediaItem]
    end

    subgraph ENGINES["Player engines"]
        MP[Android MediaPlayer]
        VM[Vitamio<br/>Java + FFmpeg native]
    end

    subgraph DATA["Data and sources"]
        MS[MediaStore]
        NET[xUtils · Gson]
        ASR[iFlytek speech]
    end

    A --> S
    S --> E
    E --> A
    A --> MP
    A --> VM
    F --> MS
    F --> NET
    A --> ASR
    A --> V
```

- **UI layer** — activities and fragments host the lists and players; custom views render lyrics and the spectrum.
- **Media core** — `MusicPlayerService` owns the `MediaPlayer` instance and is reached through the `IMusicPlayerService` AIDL interface. It posts the current `MediaItem` on EventBus so the player UI can update.
- **Player engines** — the system `MediaPlayer` handles mainstream formats; the bundled Vitamio module adds FFmpeg-backed decoding for additional containers.
- **Data and sources** — local media comes from `MediaStore`; network feeds come from xUtils + Gson; the voice screen uses the iFlytek SDK.

## Requirements

| Item | Requirement |
| --- | --- |
| Platform | Android 7.0 (API 24)+; `targetSdk` 30 |
| Language | Kotlin 1.9.22 for the app; Java for the `vitamio` library |
| Build | Gradle 8.7, Android Gradle Plugin 8.5.0, JDK 17 |
| SDK | `compileSdk` 34, `minSdk` 24 |
| ABI | `arm64-v8a`, `armeabi-v7a` (Vitamio native libraries) |
| Network | Required for the network, search, and update demos |

## Installation

### Option 1: Install the prebuilt release

Download the latest APK from the [GitHub Releases](https://github.com/xinpengfei520/MediaPlayer/releases/latest) page (`v1.0.6`). Because the APK is distributed outside Google Play, enable "Install unknown apps" for your browser or file manager first.

On Android 11+, the app asks for all-files access so it can scan local media. Grant it from the system prompt or from **Settings → Apps → MediaPlayer → All files access**.

### Option 2: Build from source

```bash
git clone https://github.com/xinpengfei520/MediaPlayer.git
cd MediaPlayer
./gradlew :app:assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. For a minified build:

```bash
./gradlew :app:assembleRelease
```

The release APK is written to `app/build/outputs/apk/release/MediaPlayer-V1.0.6-<date>.apk`.

> Release signing is configured from a local, git-ignored `keystore.properties`. Copy `keystore.properties.example` to `keystore.properties` and fill in `storeFile`, `storePassword`, `keyAlias`, and `keyPassword`. Without it, debug builds fall back to the default debug key and release builds are unsigned.

> The project depends on a few libraries that were historically published on JCenter. JCenter is shut down, so `settings.gradle` includes the Aliyun JCenter mirror. Keep it in place, and make sure the first build has network access.

## Quick start

Build, install, and launch the app on a connected device:

```bash
# Build and install the debug APK
./gradlew :app:installDebug

# Launch the welcome screen
adb shell am start -n com.xpf.mediaplayer/.activity.WelcomeActivity
```

Then open the **Video** or **Music** tab to browse local media and tap an item to play it. The **Network video** and **Network music** tabs load remote demo feeds.

To install and launch a release build, build the release APK first and then use the bundled helper:

```bash
./gradlew :app:assembleRelease
./gradlew :app:installApk
```

`./gradlew :app:uploadApk` uploads the release APK to Pgyer; it reads `pgyer.userKey` and `pgyer.apiKey` from `local.properties`.

## Screenshots

| | |
| --- | --- |
| ![Screenshot 1](image/example1.png) | ![Screenshot 2](image/example2.png) |
| ![Screenshot 3](image/example3.png) | ![Screenshot 4](image/example4.png) |
| ![Screenshot 5](image/example5.png) | ![Screenshot 6](image/example6.png) |
| ![Screenshot 7](image/example7.png) | |

## Project structure

```text
MediaPlayer/
├── app/                      # Kotlin Android application
│   └── src/main/
│       ├── aidl/             # IMusicPlayerService.aidl
│       ├── java/             # activities, fragments, service, views, utils
│       └── assets/           # iFlytek speech resources
├── vitamio/                  # Java + FFmpeg native player library
├── image/                    # Screenshots used in this README
├── docs/images/              # Architecture diagram
├── config.gradle             # SDK versions and dependency versions
├── settings.gradle           # Modules and repositories
└── build.gradle              # Root plugins and config
```

## Compatibility and known limitations

| Area | Status |
| --- | --- |
| Android | 7.0 (API 24)+; `targetSdk` 30 |
| ABI | `arm64-v8a` and `armeabi-v7a` only, because of the Vitamio native libraries |
| Storage | Requests `MANAGE_EXTERNAL_STORAGE` to scan local media on Android 11+ |
| Repositories | JCenter is shut down; the Aliyun JCenter mirror in `settings.gradle` is required |
| Network demos | The third-party demo APIs (trailers, social feed, CNTV search) may be offline or rate-limited |
| Speech | The iFlytek SDK uses a demo app id; replace it with your own before shipping |
| Vitamio | Third-party and effectively unmaintained since 2017; it is Java plus native code, and no Kotlin version exists |
| Release builds | R8 minification is enabled; debug builds include LeakCanary |

## FAQ

<details>
<summary><b>Why does the first audio entry say "audio not loaded yet" and stay silent?</b></summary>

The music service loads its library from `MediaStore` on a background thread. On the very first launch, `openAudio()` can run before that scan finishes, so the service reports that the audio is not ready. Leave the player, wait a moment, and open the track again; the list is already loaded and playback starts normally.
</details>

<details>
<summary><b>Why does the app ask for all-files access?</b></summary>

Local video and audio scanning targets files across shared storage. On Android 11+, that requires the all-files access permission. Without it, the local lists stay empty.
</details>

<details>
<summary><b>Which formats can it play?</b></summary>

Mainstream containers play through the system `MediaPlayer`. For additional formats, the Vitamio engine adds FFmpeg-based decoding, so what works depends on the selected engine and the device.
</details>

<details>
<summary><b>Is there a Kotlin version of Vitamio?</b></summary>

No. Vitamio is a Java wrapper around native FFmpeg libraries, and the upstream project has been idle since 2017. This app calls its Java API directly from Kotlin. If you need a maintained Kotlin-friendly engine, consider AndroidX Media3/ExoPlayer or libVLC.
</details>

<details>
<summary><b>The build cannot resolve materialrefeshlayout or PgyerAndroidAppUpdate.</b></summary>

Those artifacts lived on JCenter. Keep the Aliyun JCenter mirror in `settings.gradle` and run the build with network access.
</details>

## Roadmap

- [ ] Replace the legacy Vitamio engine with AndroidX Media3/ExoPlayer or libVLC while keeping broad-format playback.
- [ ] Move the demo network endpoints to stable APIs and add error states.
- [ ] Add playback UI tests for the service and both engines.
- [ ] Gate crash reporting and leak detection behind build types.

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

- [xUtils3](https://github.com/wyouflf/xUtils3)
- [Glide](https://github.com/bumptech/glide) and [Picasso](https://github.com/square/picasso)
- [EventBus](https://github.com/greenrobot/EventBus)
- [Gson](https://github.com/google/gson)
- [JiaoZiVideoPlayer](https://github.com/lipangit/JiaoZiVideoPlayer)
- [Android-MaterialRefreshLayout](https://github.com/android-cjj/Android-MaterialRefreshLayout)
- [android-gif-drawable](https://github.com/koral--/android-gif-drawable)
- [PhotoView](https://github.com/chrisbanes/PhotoView)
- [XXPermissions](https://github.com/getActivity/XXPermissions)
- [LeakCanary](https://github.com/square/leakcanary)
- [Bugly](https://bugly.qq.com/)
- [iFlytek Open Platform](https://www.xfyun.cn/)
- [VitamioBundle](https://github.com/yixia/VitamioBundle) by Yixia
- [AndroidX](https://developer.android.com/jetpack/androidx)

---

If this project helps you, please consider giving it a ⭐.

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=xinpengfei520/MediaPlayer&type=Date)](https://star-history.com/#xinpengfei520/MediaPlayer&Date)
