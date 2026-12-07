# MediaPlayer

**321 Media Player — 듀얼 재생 엔진, 백그라운드 음악 재생, 자막, 재생 목록, 다크 모드, 6개 UI 언어를 지원하는 로컬 우선 Android 오디오/비디오 플레이어.**

[English](README.md) · [简体中文](README.zh-CN.md) · [日本語](README.ja.md) · **한국어**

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
  <img src="docs/images/architecture.webp" alt="MediaPlayer 아키텍처" width="100%" />
</p>

<p align="center">
  <sub>UI 레이어 → 미디어 코어 → 재생 엔진 → 로컬 및 네트워크 소스.</sub>
</p>

<p align="center">
  <a href="https://github.com/xinpengfei520/MediaPlayer/releases/latest">
    <img src="https://img.shields.io/badge/Download_v1.2.0-success?style=for-the-badge" alt="MediaPlayer 다운로드" />
  </a>
</p>

---

## 목차

- [이 프로젝트를 만든 이유](#이-프로젝트를-만든-이유)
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

## 이 프로젝트를 만든 이유

MediaPlayer는 실용적인 Android 미디어 앱이자, 그런 앱을 만드는 방법을 읽기 쉽게 보여 주는 레퍼런스입니다. 스코프 저장소 환경에서 `MediaStore`로 로컬 비디오와 음악을 스캔하고, 플랫폼 `MediaPlayer`와 Vitamio의 FFmpeg 엔진으로 재생하며, AIDL로 노출되는 포그라운드 서비스에서 음악 재생을 유지합니다. 여기에 일상적인 플레이어에 기대하는 기능을 더했습니다: 백그라운드 재생, MediaSession 제어, 자막, 재생 목록, 즐겨찾기, 재생 기록, 다크 모드, 6개 언어 UI.

미디어 목록, 재생 서비스, 커스텀 뷰, 권한, 다국어 처리를 한 프로젝트에서 공부하려는 Android 개발자와, 계정 없이 로컬 우선으로 동작하는 플레이어를 원하는 사용자를 대상으로 합니다.

## 기능

### 로컬 미디어 라이브러리

- 스코프 미디어 권한을 사용해 `MediaStore`에서 로컬 비디오와 오디오를 스캔합니다.
- 비디오 썸네일과 오디오 앨범 아트.
- 로컬 비디오와 음악 통합 검색.
- 이름, 재생 시간, 크기 기준 정렬과 폴더 또는 아티스트 기준 필터.
- 즐겨찾기, 재생 기록, 비디오별 이어보기 위치.
- 다중 선택 모드: 전체 선택, 일괄 즐겨찾기, 공유, 재생 목록에 추가.

### 비디오 재생

- 두 가지 엔진: 시스템 `MediaPlayer`(`SystemPlayerActivity`)와 Vitamio(`VitamioPlayerActivity`), 플레이어 안에서 전환 가능.
- 기본 세로 모드, 전체 화면 시 가로로 전환되며 원본 화면 비율을 레터박스로 유지.
- 재생 속도(0.5x–2.0x), 화면 비율 모드(맞춤/채움), 취침 예약, Android 8.0+의 화면 속 화면(Picture-in-Picture).
- 자막: 동일한 이름의 `.srt` / `.ass` / `.ssa` 자동 로드, 수동 파일 선택, UTF-8 / UTF-16 / GBK 인코딩 감지, ±0.5초 지연 조정.
- `http`, `https`, `rtsp` 네트워크 스트림 직접 열기.

### 음악 재생

- AIDL로 노출되는 포그라운드 `MusicPlayerService`.
- MediaSession, 오디오 포커스, 이어폰 분리 시 일시정지, MediaStyle 알림.
- 메인 화면의 미니 플레이어와 가사를 표시하는 전체 오디오 플레이어.
- 순서 변경과 트랙 직접 선택이 가능한 재생 대기열.
- 취침 예약, 재생 속도, 프리셋이 있는 세션별 리얼 이퀄라이저.
- 트랙별 이어듣기 위치, 재생 속도, 대기열 순서가 재시작 후에도 유지.
- 인코딩을 감지하는 `.lrc` / `.txt` 가사와 실시간 오디오 비주얼라이저.

### 미디어 관리

- 로컬 재생 목록: 생성, 이름 변경, 삭제, 선택 항목 추가, 재생 순서 변경, 항목 제거.
- 재생 목록의 비디오는 대기열로 재생되고, 재생 목록의 오디오는 경로를 통해 음악 서비스에서 재생됩니다.

### UI 및 설정

- 라이트, 다크, 시스템 따르기 테마.
- 6개 언어: 중국어 간체, 중국어 번체(홍콩), 중국어 번체(대만), 영어, 일본어, 한국어.
- 플레이어 배경 선택, 언어 전환, 테마 전환, 개인정보 처리방침, 정보 대화상자.
- xwidget 기반의 둥근 컨트롤과 눌림 상태, 모든 대화상자는 BasePopup, 런타임 권한은 XXPermissions 사용.

### 온라인 소스

- **온라인 음악**: Audius 공개 API의 인기 트랙을 전체 재생.
- **온라인 비디오**: W3C, Video.js, MDN의 공개 샘플 클립. 라이선스가 있는 콘텐츠 소스는 아직 로드맵에 있습니다.

### 엔지니어링

- Kotlin 앱 모듈, 번들된 `vitamio` 라이브러리는 Java 유지.
- AIDL 서비스 경계, 재생 이벤트용 EventBus, 로컬 데이터용 Gson + SharedPreferences.
- 디버그 빌드, 단위 테스트, 태그 릴리스를 위한 GitHub Actions.
- SRT 파싱, ASS/GBK 자막 로딩, 유틸리티, 문자열 리소스 일치 검사에 대한 단위 테스트.

## 아키텍처

```mermaid
graph TB
    subgraph UI["UI 레이어 · Kotlin"]
        A[Activities]
        F[Fragments<br/>목록 · 검색 · 재생 목록]
        V[커스텀 뷰<br/>가사 · 비주얼라이저]
    end

    subgraph CORE["미디어 코어"]
        S[MusicPlayerService<br/>AIDL · MediaSession]
        E[EventBus · MediaItem]
    end

    subgraph ENGINES["재생 엔진"]
        MP[Android MediaPlayer]
        VM[Vitamio<br/>Java + FFmpeg 네이티브]
    end

    subgraph DATA["데이터 및 소스"]
        MS[MediaStore]
        NET[xUtils · Audius API]
        SAMPLE[공개 샘플 비디오]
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

- **UI 레이어** — Activity와 Fragment가 미디어 라이브러리, 검색, 설정, 재생 목록, 두 플레이어를 담당합니다. 커스텀 뷰가 가사와 스펙트럼을 그립니다.
- **미디어 코어** — `MusicPlayerService`가 `MediaPlayer`, 이퀄라이저, 대기열, 취침 예약, MediaSession을 소유합니다. UI는 `IMusicPlayerService.aidl`을 통해 접근합니다.
- **재생 엔진** — 시스템 `MediaPlayer`는 주류 형식을 처리하고, Vitamio는 FFmpeg 기반 디코딩으로 추가 컨테이너를 지원합니다.
- **데이터** — 로컬 미디어는 `MediaStore`, 온라인 음악은 Audius, 온라인 비디오는 공개 샘플 URL, 기록·즐겨찾기·재생 목록·이어보기 위치·설정은 `SharedPreferences` + Gson에 저장합니다.

## 요구 사항

| 항목 | 요구 사항 |
| --- | --- |
| 플랫폼 | Android 7.0 (API 24)+ |
| SDK | `compileSdk` 34, `targetSdk` 34, `minSdk` 24 |
| 언어 | 앱은 Kotlin 1.9.22, `vitamio` 라이브러리는 Java |
| 빌드 | Gradle 8.7, Android Gradle Plugin 8.5.0, JDK 17 |
| ABI | `arm64-v8a`, `armeabi-v7a` (Vitamio 네이티브 라이브러리) |
| 네트워크 | 온라인 음악, 샘플 비디오, 업데이트 확인, 음성 인식 |

## 설치

### 방법 1: 빌드된 릴리스 설치

[GitHub Releases](https://github.com/xinpengfei520/MediaPlayer/releases/latest)에서 최신 APK(`v1.2.0`)를 내려받습니다. Google Play 외부에서 배포되므로, 먼저 브라우저나 파일 관리자에 "출처를 알 수 없는 앱 설치"를 허용해야 합니다.

앱은 모든 파일 접근이 아니라 **스코프 미디어 권한**을 사용합니다:

- Android 13+: 비디오 및 오디오 미디어 권한.
- Android 12 이하: 저장소 읽기 권한.

### 방법 2: 소스에서 빌드

```bash
git clone https://github.com/xinpengfei520/MediaPlayer.git
cd MediaPlayer
./gradlew :app:assembleDebug
```

디버그 APK는 `app/build/outputs/apk/debug/MediaPlayer-V1.2.0-<date>.apk`에 생성됩니다. 난독화 빌드는 다음과 같습니다:

```bash
./gradlew :app:assembleRelease
```

릴리스 APK는 `app/build/outputs/apk/release/MediaPlayer-V1.2.0-<date>.apk`에 생성됩니다.

> 릴리스 서명은 로컬의 git 무시 대상인 `keystore.properties`(`storeFile`, `storePassword`, `keyAlias`, `keyPassword`)에서 설정합니다. 이 파일이 없으면 릴리스 빌드는 서명되지 않습니다.

> 이 프로젝트는 과거 JCenter에 배포되었던 몇 가지 아티팩트에 의존합니다. `settings.gradle`은 Aliyun JCenter 미러를 유지하며, 첫 빌드에는 네트워크 접근이 필요합니다.

## 빠른 시작

연결된 기기에서 앱을 빌드, 설치, 실행합니다:

```bash
./gradlew :app:installDebug
adb shell am start -n com.xpf.mediaplayer/.activity.WelcomeActivity
```

**로컬 동영상** 또는 **로컬 음악**을 열어 로컬 미디어를 둘러봅니다. **온라인 동영상**은 공개 샘플 클립을, **온라인 음악**은 Audius 인기 트랙을 불러옵니다. 로컬 항목을 길게 누르면 다중 선택 모드로 진입하며, **설정 → 재생 목록**을 열어 재생 목록을 관리합니다.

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
├── app/
│   └── src/main/
│       ├── aidl/             # IMusicPlayerService.aidl
│       ├── assets/           # iFlytek 음성 리소스
│       ├── java/             # Activity, Fragment, 서비스, 어댑터, 유틸리티
│       └── res/              # 레이아웃, 테마, 6개 언어 문자열
├── vitamio/                  # Java + FFmpeg 네이티브 플레이어 라이브러리
├── image/                    # 이 README에서 사용하는 스크린샷
├── docs/
│   ├── images/               # 아키텍처 다이어그램
│   └── ROADMAP.md            # 요구 사항 및 로드맵
├── gradle/libs.versions.toml # 의존성 버전
├── config.gradle             # SDK 및 앱 버전
├── settings.gradle           # 모듈 및 저장소
└── build.gradle              # 루트 플러그인 및 설정
```

## 호환성 및 알려진 제한

| 영역 | 상태 |
| --- | --- |
| Android | 7.0 (API 24)+, `targetSdk` 34 |
| ABI | Vitamio 네이티브 라이브러리 때문에 `arm64-v8a`와 `armeabi-v7a`만 지원 |
| 저장소 | 스코프 미디어 권한 사용, 모든 파일 접근 없음 |
| 로컬 데이터 | 기록, 즐겨찾기, 재생 목록, 이어보기 위치, 설정은 로컬에 저장 |
| 온라인 비디오 | 공개 샘플 클립만 제공, 라이선스 콘텐츠 소스는 로드맵에 있음 |
| 온라인 음악 | Audius 공개 API, 일부 지역에서 속도 제한 또는 사용 불가 가능 |
| 음성 | iFlytek SDK가 데모 AppID를 사용하므로 배포 전에 교체 필요 |
| 언어 | 6개 로케일 지원, 지원하지 않는 시스템 언어는 중국어 간체로 대체 |
| Vitamio | 2017년 이후 사실상 유지보수되지 않는 서드파티, Java + 네이티브 코드 |
| 릴리스 빌드 | R8 난독화와 리소스 축소 활성화, 디버그 빌드에는 LeakCanary 포함 |
| 배포 | GitHub Releases와 Pgyer, Google Play 등록은 아직 없음 |

## FAQ

<details>
<summary><b>로컬 라이브러리가 왜 비어 있나요?</b></summary>

앱은 스코프 비디오 및 오디오 권한만 요청합니다. 안내가 뜨면 미디어 권한을 허용하거나 시스템 앱 설정에서 직접 켜세요. 앱은 모든 파일 접근을 요청하지 않습니다.
</details>

<details>
<summary><b>온라인 비디오가 왜 샘플뿐인가요?</b></summary>

온라인 비디오 탭은 현재 W3C, Video.js, MDN의 공개 샘플 클립을 사용합니다. 라이선스가 있는 콘텐츠 소스는 [로드맵](docs/ROADMAP.md)에 기록된 미결 제품 결정입니다.
</details>

<details>
<summary><b>어떤 형식을 재생할 수 있나요?</b></summary>

주류 컨테이너는 시스템 `MediaPlayer`로 재생됩니다. 그 밖의 형식은 FFmpeg 기반 디코딩을 추가한 Vitamio 엔진으로 전환해 재생하며, 실제 동작 여부는 기기와 선택한 엔진에 따라 다릅니다.
</details>

<details>
<summary><b>Vitamio의 Kotlin 버전이 있나요?</b></summary>

없습니다. Vitamio는 네이티브 FFmpeg 라이브러리를 감싼 Java 래퍼이며, 업스트림 프로젝트는 2017년 이후 멈춰 있습니다. 이 앱은 Kotlin에서 Java API를 직접 호출합니다. 유지보수되는 Kotlin 친화 엔진이 필요하다면 AndroidX Media3/ExoPlayer 또는 libVLC를 고려하세요.
</details>

<details>
<summary><b>즐겨찾기, 기록, 재생 목록은 어디에 저장되나요?</b></summary>

`SharedPreferences`(구조화 데이터는 Gson 사용)에 로컬로 저장됩니다. 앱을 삭제하면 함께 지워지며, 계정이나 클라우드 동기화는 없습니다.
</details>

<details>
<summary><b>언어나 테마는 어떻게 변경하나요?</b></summary>

**설정 → 언어** 또는 **설정 → 테마**를 엽니다. 테마는 시스템 따르기, 라이트, 다크를 지원하고, 언어는 시스템 따르기와 번들된 6개 로케일을 지원합니다.
</details>

<details>
<summary><b>빌드에서 materialrefeshlayout 또는 PgyerAndroidAppUpdate를 확인할 수 없습니다.</b></summary>

이 아티팩트들은 JCenter에 있었습니다. `settings.gradle`의 Aliyun JCenter 미러를 유지하고 네트워크가 연결된 상태에서 빌드하세요.
</details>

## 로드맵

유지 관리되는 백로그(우선순위, 현재 상태, 완료 기준, 작업량)는 [docs/ROADMAP.md](docs/ROADMAP.md)에 있습니다. 주요 항목:

- [ ] 실제 온라인 비디오 콘텐츠 소스를 결정하고 출시.
- [ ] 미디어 라이브러리 일괄 삭제/이름 변경(스코프 저장소 삭제 요청 포함)과 M3U 가져오기/내보내기 추가.
- [ ] 플레이어 제스처 추가: 밝기/볼륨, 스와이프 탐색, 두 번 탭 ±10초, 길게 눌러 속도.
- [ ] 검색에 기록과 결과 그룹화 추가, 온라인 음악에 검색/카테고리 추가.
- [ ] Play Store 규정 준수 준비: targetSdk 업그레이드, AAB, 호스팅 개인정보 처리방침, 데이터 보안.
- [ ] 서비스/UI 테스트와 CI의 lint 게이트 추가.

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

- [AndroidX](https://developer.android.com/jetpack/androidx)와 [Kotlin](https://kotlinlang.org/)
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
- [VitamioBundle](https://github.com/yixia/VitamioBundle)(Yixia)

---

이 프로젝트가 도움이 되었다면 ⭐를 눌러 주세요.

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=xinpengfei520/MediaPlayer&type=Date)](https://star-history.com/#xinpengfei520/MediaPlayer&Date)
