# MediaPlayer

**321 Mobile Media Player —— 시스템 MediaPlayer와 Vitamio의 듀얼 재생 엔진, 백그라운드 음악 서비스, 동기화 가사, 오디오 비주얼라이저를 갖춘 Android 오디오/비디오 플레이어 샘플.**

[English](README.md) · [简体中文](README.zh-CN.md) · [日本語](README.ja.md) · **한국어**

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
  <img src="docs/images/architecture.webp" alt="MediaPlayer 아키텍처" width="100%" />
</p>

<p align="center">
  <sub>UI 레이어 → 미디어 코어 → 재생 엔진 → 데이터와 네트워크.</sub>
</p>

<p align="center">
  <a href="https://github.com/xinpengfei520/MediaPlayer/releases/latest">
    <img src="https://img.shields.io/badge/Download_v1.0.6-success?style=for-the-badge" alt="MediaPlayer 다운로드" />
  </a>
</p>

---

## 목차

- [이 프로젝트 소개](#이-프로젝트-소개)
- [기능](#기능)
- [아키텍처](#아키텍처)
- [요구 사항](#요구-사항)
- [설치](#설치)
- [빠른 시작](#빠른-시작)
- [스크린샷](#스크린샷)
- [프로젝트 구조](#프로젝트-구조)
- [호환성 및 알려진 제한](#호환성-및-알려진-제한)
- [FAQ](#faq)
- [로드맵](#로드맵)
- [기여하기](#기여하기)
- [작성자](#작성자)
- [라이선스](#라이선스)
- [감사의 글](#감사의-글)
- [Star History](#star-history)

## 이 프로젝트 소개

MediaPlayer는 Android 미디어 앱을 처음부터 만들어 보는 실습형 샘플입니다. `MediaStore`로 로컬 동영상과 오디오를 스캔하고, 플랫폼 `MediaPlayer`와 FFmpeg 기반 Vitamio 엔진으로 재생해 지원 형식을 넓히며, 바인드 서비스와 AIDL로 백그라운드 재생을 유지하고, 동기화 가사와 실시간 오디오 스펙트럼을 그립니다. 네트워크, 검색, 음성 화면은 같은 UI를 서로 다른 데이터 소스에 연결하는 방법을 보여 줍니다.

미디어 목록, 재생 서비스, 커스텀 View, 음성 연동 구현을 참고하려는 Android 개발자를 위한 예제이며, 상용 미디어 플레이어는 아닙니다.

## 기능

- ✅ **로컬 미디어 라이브러리** —— `MediaStore`에서 동영상과 오디오를 스캔해 목록으로 표시합니다.
- ✅ **듀얼 재생 엔진** —— 시스템 `MediaPlayer`(`SystemPlayerActivity`)와 Vitamio(`VitamioPlayerActivity`)로 더 많은 형식을 지원합니다.
- ✅ **바인드된 음악 서비스** —— `MusicPlayerService`가 AIDL로 API를 노출하고, 순차 재생·한 곡 반복·전체 반복을 지원하며 상태 표시줄 알림을 표시합니다.
- ✅ **동기화 가사** —— `.lrc`/`.txt` 파일을 GBK/UTF-8/UTF-16 자동 판별로 파싱하고 현재 줄을 스크롤·강조 표시합니다.
- ✅ **오디오 비주얼라이저** —— Android `Visualizer` 기반의 실시간 FFT 막대.
- ✅ **네트워크 콘텐츠** —— 예고편 목록과 소셜 피드를 xUtils + Gson으로 불러오고 Glide, Picasso, GIF, JiaoZi 비디오 위젯을 사용합니다.
- ✅ **검색과 음성** —— CNTV 검색 API, iFlytek 음성 인식과 음성 합성.
- ✅ **음성 Q&A 샘플** —— 음성을 인식하고 답변을 합성하는 대화 화면.
- ✅ **개발 편의 기능** —— 당겨서 새로고침, PhotoView 확대, Bugly 크래시 리포트, debug 빌드의 LeakCanary, 蒲公英(Pgyer) 업데이트 확인, 다양한 화면 폭을 위한 `screenMatch` 치수.

## 아키텍처

```mermaid
graph TB
    subgraph UI["UI 레이어 · Kotlin"]
        A[Activities]
        F[Fragments]
        V[커스텀 View<br/>가사 · 스펙트럼]
    end

    subgraph CORE["미디어 코어"]
        S[MusicPlayerService<br/>AIDL]
        E[EventBus · MediaItem]
    end

    subgraph ENGINES["재생 엔진"]
        MP[Android MediaPlayer]
        VM[Vitamio<br/>Java + FFmpeg 네이티브]
    end

    subgraph DATA["데이터와 소스"]
        MS[MediaStore]
        NET[xUtils · Gson]
        ASR[iFlytek 음성]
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

- **UI 레이어** —— Activity와 Fragment가 목록과 플레이어를 담당하고, 커스텀 View가 가사와 스펙트럼을 그립니다.
- **미디어 코어** —— `MusicPlayerService`가 `MediaPlayer`를 소유하고 `IMusicPlayerService` AIDL 인터페이스로 외부에 노출합니다. 현재 `MediaItem`은 EventBus로 플레이어 UI에 전달됩니다.
- **재생 엔진** —— 시스템 `MediaPlayer`가 주류 형식을 처리하고, 번들된 Vitamio 모듈이 FFmpeg 디코딩으로 더 많은 컨테이너를 보완합니다.
- **데이터와 소스** —— 로컬 미디어는 `MediaStore`, 네트워크 콘텐츠는 xUtils + Gson에서 가져오며, 음성 화면은 iFlytek SDK를 사용합니다.

## 요구 사항

| 항목 | 요구 사항 |
| --- | --- |
| 플랫폼 | Android 7.0(API 24)+, `targetSdk` 30 |
| 언어 | 앱은 Kotlin 1.9.22, `vitamio` 라이브러리는 Java |
| 빌드 | Gradle 8.7, Android Gradle Plugin 8.5.0, JDK 17 |
| SDK | `compileSdk` 34, `minSdk` 24 |
| ABI | `arm64-v8a`, `armeabi-v7a`(Vitamio 네이티브 라이브러리) |
| 네트워크 | 네트워크·검색·업데이트 데모에 필요 |

## 설치

### 방법 1: 빌드된 버전 설치

[GitHub Releases](https://github.com/xinpengfei520/MediaPlayer/releases/latest)에서 최신 APK(`v1.0.6`)를 내려받습니다. Google Play 외부에서 배포되므로 먼저 브라우저나 파일 관리자에 "출처를 알 수 없는 앱 설치"를 허용하세요.

Android 11 이상에서는 로컬 미디어를 스캔하기 위해 "모든 파일 액세스"를 요청합니다. 시스템 대화상자에서 허용하거나 **설정 → 앱 → MediaPlayer → 모든 파일 액세스**에서 직접 켜세요.

### 방법 2: 소스에서 빌드

```bash
git clone https://github.com/xinpengfei520/MediaPlayer.git
cd MediaPlayer
./gradlew :app:assembleDebug
```

debug APK는 `app/build/outputs/apk/debug/app-debug.apk`에 생성됩니다. 난독화 빌드는 다음과 같습니다.

```bash
./gradlew :app:assembleRelease
```

release APK는 `app/build/outputs/apk/release/MediaPlayer-V1.0.6-<날짜>.apk`에 생성됩니다.

> 릴리스 서명은 로컬의 git 무시 대상인 `keystore.properties`에서 읽습니다. `keystore.properties.example`을 `keystore.properties`로 복사하고 `storeFile`, `storePassword`, `keyAlias`, `keyPassword`를 채우세요. 이 파일이 없으면 debug 빌드는 기본 debug 키를 사용하고 release 빌드는 서명되지 않습니다.

> 일부 의존성은 과거 JCenter에 배포되었습니다. JCenter가 종료되었기 때문에 `settings.gradle`에 Aliyun JCenter 미러를 추가했습니다. 미러를 유지하고 첫 빌드 시 네트워크에 연결되어 있어야 합니다.

## 빠른 시작

연결된 기기에서 빌드, 설치, 실행합니다.

```bash
# debug APK 빌드 및 설치
./gradlew :app:installDebug

# 환영 화면 실행
adb shell am start -n com.xpf.mediaplayer/.activity.WelcomeActivity
```

그다음 **동영상** 또는 **음악** 탭에서 로컬 미디어를 둘러보고 항목을 탭해 재생합니다. **네트워크 동영상**과 **네트워크 음악** 탭은 원격 샘플 데이터를 불러옵니다.

release 버전을 설치하고 실행하려면 먼저 release APK를 빌드한 뒤 번들된 작업을 사용합니다.

```bash
./gradlew :app:assembleRelease
./gradlew :app:installApk
```

`./gradlew :app:uploadApk`는 release APK를 蒲公英(Pgyer)에 업로드하며, `local.properties`의 `pgyer.userKey`와 `pgyer.apiKey`를 읽습니다.

## 스크린샷

| | |
| --- | --- |
| ![스크린샷 1](image/example1.png) | ![스크린샷 2](image/example2.png) |
| ![스크린샷 3](image/example3.png) | ![스크린샷 4](image/example4.png) |
| ![스크린샷 5](image/example5.png) | ![스크린샷 6](image/example6.png) |
| ![스크린샷 7](image/example7.png) | |

## 프로젝트 구조

```text
MediaPlayer/
├── app/                      # Kotlin Android 앱
│   └── src/main/
│       ├── aidl/             # IMusicPlayerService.aidl
│       ├── java/             # activities, fragments, service, views, utils
│       └── assets/           # iFlytek 음성 리소스
├── vitamio/                  # Java + FFmpeg 네이티브 재생 라이브러리
├── image/                    # 이 README의 스크린샷
├── docs/images/              # 아키텍처 다이어그램
├── config.gradle             # SDK 및 의존성 버전
├── settings.gradle           # 모듈과 저장소
└── build.gradle              # 루트 플러그인과 설정
```

## 호환성 및 알려진 제한

| 영역 | 상태 |
| --- | --- |
| Android | 7.0(API 24)+, `targetSdk` 30 |
| ABI | Vitamio 네이티브 라이브러리 때문에 `arm64-v8a`와 `armeabi-v7a`만 지원 |
| 저장소 | Android 11 이상에서 로컬 미디어 스캔에 `MANAGE_EXTERNAL_STORAGE` 필요 |
| 저장소(빌드) | JCenter가 종료되어 `settings.gradle`의 Aliyun JCenter 미러가 필요 |
| 네트워크 데모 | 서드파티 데모 API(예고편, 소셜 피드, CNTV 검색)가 중단되었거나 제한될 수 있음 |
| 음성 | iFlytek SDK는 데모 App ID를 사용하므로 배포 전에 교체 필요 |
| Vitamio | 2017년 이후 사실상 유지보수가 중단된 서드파티로, Java와 네이티브 코드로 구성되며 Kotlin 버전이 없음 |
| release 빌드 | R8 난독화 활성화, debug 빌드에는 LeakCanary 포함 |

## FAQ

<details>
<summary><b>처음 오디오 플레이어를 열면 "오디오가 아직 로드되지 않았습니다"라고 표시되고 재생되지 않는 이유는 무엇인가요?</b></summary>

음악 서비스는 백그라운드 스레드에서 `MediaStore`로 곡 목록을 불러옵니다. 첫 실행 시 스캔이 끝나기 전에 `openAudio()`가 호출될 수 있어 서비스가 준비되지 않았다고 알립니다. 플레이어를 나갔다가 잠시 후 다시 열면 목록이 이미 로드되어 정상 재생됩니다.
</details>

<details>
<summary><b>왜 "모든 파일 액세스" 권한이 필요한가요?</b></summary>

로컬 동영상과 오디오 스캔은 공유 저장소의 파일에 접근해야 합니다. Android 11 이상에서는 이 권한이 필요하며, 없으면 로컬 목록이 비어 있습니다.
</details>

<details>
<summary><b>어떤 형식을 재생할 수 있나요?</b></summary>

주류 컨테이너는 시스템 `MediaPlayer`로 재생합니다. 그 외 형식은 Vitamio의 FFmpeg 디코딩으로 보완되며, 선택한 엔진과 기기에 따라 달라집니다.
</details>

<details>
<summary><b>Vitamio의 Kotlin 버전이 있나요?</b></summary>

없습니다. Vitamio는 네이티브 FFmpeg 라이브러리의 Java 래퍼이며, 업스트림 프로젝트는 2017년 이후 거의 멈춰 있습니다. 이 앱은 Kotlin에서 Java API를 직접 호출합니다. 유지보수되는 Kotlin 친화 엔진이 필요하면 AndroidX Media3/ExoPlayer 또는 libVLC를 고려하세요.
</details>

<details>
<summary><b>빌드에서 materialrefeshlayout 또는 PgyerAndroidAppUpdate를 찾을 수 없습니다.</b></summary>

이 의존성들은 JCenter에서 제공되었습니다. `settings.gradle`의 Aliyun JCenter 미러를 유지하고 네트워크가 연결된 상태에서 빌드하세요.
</details>

## 로드맵

- [ ] 오래된 Vitamio 엔진을 AndroidX Media3/ExoPlayer 또는 libVLC로 교체하면서 폭넓은 형식 지원 유지.
- [ ] 데모 네트워크 엔드포인트를 안정적인 API로 이전하고 오류 상태 추가.
- [ ] 재생 서비스와 두 엔진에 대한 재생 UI 테스트 추가.
- [ ] 빌드 타입별로 크래시 리포트와 누수 감지 제어.

## 기여하기

기여를 환영합니다.

1. 저장소를 포크합니다.
2. 브랜치를 만듭니다: `git checkout -b feat/my-feature`.
3. [Conventional Commits](https://www.conventionalcommits.org/)에 따라 커밋합니다.
4. Pull Request를 열고 테스트한 내용을 설명합니다.

변경은 집중적으로 유지하고, 테스트에 사용한 기기와 Android 버전을 명시해 주세요.

## 작성자

**xinpengfei520** ([@xinpengfei520](https://github.com/xinpengfei520))

## 라이선스

이 프로젝트는 MIT 라이선스로 배포됩니다. 전문은 [LICENSE](LICENSE)를 참조하세요.

Copyright (c) 2016-2026 xinpengfei520

## 감사의 글

- [xUtils3](https://github.com/wyouflf/xUtils3)
- [Glide](https://github.com/bumptech/glide)와 [Picasso](https://github.com/square/picasso)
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
- [VitamioBundle](https://github.com/yixia/VitamioBundle)(Yixia)
- [AndroidX](https://developer.android.com/jetpack/androidx)

---

이 프로젝트가 도움이 되었다면 ⭐를 눌러 주세요.

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=xinpengfei520/MediaPlayer&type=Date)](https://star-history.com/#xinpengfei520/MediaPlayer&Date)
