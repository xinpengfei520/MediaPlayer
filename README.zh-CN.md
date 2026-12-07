# MediaPlayer

**321 Media Player —— 一个本地优先的 Android 音视频播放器，具备双播放引擎、后台音乐播放、字幕、播放列表、深色模式与六种界面语言。**

[English](README.md) · **简体中文** · [日本語](README.ja.md) · [한국어](README.ko.md)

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
  <img src="docs/images/architecture.webp" alt="MediaPlayer 架构图" width="100%" />
</p>

<p align="center">
  <sub>UI 层 → 媒体核心 → 播放引擎 → 本地与网络来源。</sub>
</p>

<p align="center">
  <a href="https://github.com/xinpengfei520/MediaPlayer/releases/latest">
    <img src="https://img.shields.io/badge/Download_v1.2.0-success?style=for-the-badge" alt="下载 MediaPlayer" />
  </a>
</p>

---

## 目录

- [为什么选择这个项目](#为什么选择这个项目)
- [功能特性](#功能特性)
- [架构](#架构)
- [环境要求](#环境要求)
- [安装集成](#安装集成)
- [快速开始](#快速开始)
- [截图](#截图)
- [项目结构](#项目结构)
- [兼容性与已知限制](#兼容性与已知限制)
- [常见问题](#常见问题)
- [路线图](#路线图)
- [贡献指南](#贡献指南)
- [作者](#作者)
- [许可证](#许可证)
- [致谢](#致谢)
- [Star History](#star-history)

## 为什么选择这个项目

MediaPlayer 既是一个实用的 Android 媒体应用，也是一份易读的同类应用构建参考。它在分区存储（scoped storage）下通过 `MediaStore` 扫描本地视频与音乐，用系统 `MediaPlayer` 与 Vitamio 的 FFmpeg 引擎播放，在以前台服务运行、通过 AIDL 暴露接口的音乐服务中保持后台播放，并补上了日常播放器应有的能力：后台播放、MediaSession 控制、字幕、播放列表、收藏、播放历史、深色模式，以及六种语言的界面。

它面向希望在一个项目中研究媒体列表、播放服务、自定义 View、权限与本地化实现的 Android 开发者，也面向想要一个无需账号、本地优先的播放器的用户。

## 功能特性

### 本地媒体库

- 使用分区媒体权限，通过 `MediaStore` 扫描本地视频与音频。
- 视频缩略图与音频专辑封面。
- 跨本地视频与音乐搜索。
- 按名称、时长或大小排序；按文件夹或艺术家筛选。
- 收藏、播放历史，以及每个视频的续播位置。
- 多选模式：全选、批量收藏、分享或加入播放列表。

### 视频播放

- 双引擎：系统 `MediaPlayer`（`SystemPlayerActivity`）与 Vitamio（`VitamioPlayerActivity`），可在播放器内切换。
- 默认竖屏；全屏时切换为横屏，并以黑边保持原始宽高比。
- 播放速度（0.5x–2.0x）、画面比例模式（适应/填充）、定时关闭，以及 Android 8.0+ 的画中画。
- 字幕：自动加载同名 `.srt` / `.ass` / `.ssa` 文件，支持手动选择，自动识别 UTF-8 / UTF-16 / GBK 编码，并可 ±0.5 秒微调延迟。
- 直接打开 `http`、`https` 与 `rtsp` 网络流。

### 音乐播放

- 前台 `MusicPlayerService`，通过 AIDL 暴露接口。
- MediaSession、音频焦点、拔出耳机暂停，以及 MediaStyle 通知。
- 主界面迷你播放器，以及带歌词的完整音频播放页。
- 支持重排序与直接选曲的播放队列。
- 定时关闭、播放速度，以及带预设的真实逐会话均衡器。
- 每首曲目的续播位置、播放速度与队列顺序在重启后保留。
- `.lrc` / `.txt` 歌词，支持编码识别与实时音频可视化。

### 媒体管理

- 本地播放列表：创建、重命名、删除、添加选中项、拖动排序播放，以及移除条目。
- 播放列表中的视频以队列方式播放；播放列表音频按路径交给音乐服务播放。

### 界面与设置

- 浅色、深色或跟随系统主题。
- 六种语言：简体中文、繁体中文（香港）、繁体中文（台湾）、英语、日语与韩语。
- 播放器背景选择、语言切换、主题切换、隐私政策与关于对话框。
- 通过 xwidget 实现圆角控件与按压态；所有弹窗使用 BasePopup；运行时权限使用 XXPermissions。

### 在线内容

- **在线音乐**：Audius 公共 API 的热门曲目，可完整播放。
- **在线视频**：来自 W3C、Video.js 与 MDN 的公开示例片段。授权内容源仍在路线图中。

### 工程实践

- 应用模块使用 Kotlin；内置的 `vitamio` 库仍为 Java。
- AIDL 服务边界，EventBus 传递播放事件，Gson + SharedPreferences 保存本地数据。
- GitHub Actions 负责 debug 构建、单元测试与打标签发布。
- 针对 SRT 解析、ASS/GBK 字幕加载、工具类与字符串资源一致性的单元测试。

## 架构

```mermaid
graph TB
    subgraph UI["UI 层 · Kotlin"]
        A[Activities]
        F[Fragments<br/>列表 · 搜索 · 播放列表]
        V[自定义 View<br/>歌词 · 频谱]
    end

    subgraph CORE["媒体核心"]
        S[MusicPlayerService<br/>AIDL · MediaSession]
        E[EventBus · MediaItem]
    end

    subgraph ENGINES["播放引擎"]
        MP[Android MediaPlayer]
        VM[Vitamio<br/>Java + FFmpeg 原生库]
    end

    subgraph DATA["数据与来源"]
        MS[MediaStore]
        NET[xUtils · Audius API]
        SAMPLE[公开示例视频]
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

- **UI 层** —— Activity 与 Fragment 承载媒体库、搜索、设置、播放列表与两个播放器；自定义 View 负责绘制歌词与频谱。
- **媒体核心** —— `MusicPlayerService` 持有 `MediaPlayer`、均衡器、播放队列、定时关闭与 MediaSession；UI 通过 `IMusicPlayerService.aidl` 访问它。
- **播放引擎** —— 系统 `MediaPlayer` 处理主流格式；Vitamio 通过 FFmpeg 解码支持更多封装格式。
- **数据** —— 本地媒体来自 `MediaStore`，在线音乐来自 Audius，在线视频使用公开示例 URL，历史、收藏、播放列表、续播位置与设置保存在 `SharedPreferences` + Gson 中。

## 环境要求

| 项目 | 要求 |
| --- | --- |
| 平台 | Android 7.0（API 24）+ |
| SDK | `compileSdk` 34、`targetSdk` 34、`minSdk` 24 |
| 语言 | 应用为 Kotlin 1.9.22；`vitamio` 库为 Java |
| 构建 | Gradle 8.7、Android Gradle Plugin 8.5.0、JDK 17 |
| ABI | `arm64-v8a`、`armeabi-v7a`（Vitamio 原生库） |
| 网络 | 在线音乐、示例视频、更新检查与语音识别 |

## 安装集成

### 方式一：安装预编译版本

从 [GitHub Releases](https://github.com/xinpengfei520/MediaPlayer/releases/latest) 下载最新 APK（`v1.2.0`）。应用不在 Google Play 分发，因此请先为浏览器或文件管理器开启「安装未知应用」权限。

应用使用分区媒体权限，**而非**所有文件访问：

- Android 13+：视频与音频媒体权限。
- Android 12 及以下：读取存储权限。

### 方式二：从源码构建

```bash
git clone https://github.com/xinpengfei520/MediaPlayer.git
cd MediaPlayer
./gradlew :app:assembleDebug
```

debug APK 输出到 `app/build/outputs/apk/debug/MediaPlayer-V1.2.0-<date>.apk`。如需混淆构建：

```bash
./gradlew :app:assembleRelease
```

release APK 输出到 `app/build/outputs/apk/release/MediaPlayer-V1.2.0-<date>.apk`。

> Release 签名从本地被 Git 忽略的 `keystore.properties` 读取（`storeFile`、`storePassword`、`keyAlias`、`keyPassword`）。没有该文件时，release 构建不签名。

> 项目依赖少量历史上发布在 JCenter 上的构件。`settings.gradle` 保留了阿里云 JCenter 镜像；首次构建需要联网。

## 快速开始

在已连接的设备上构建、安装并启动应用：

```bash
./gradlew :app:installDebug
adb shell am start -n com.xpf.mediaplayer/.activity.WelcomeActivity
```

打开 **本地视频** 或 **本地音乐** 浏览本地媒体。**网络视频** 加载公开示例片段，**网络音乐** 加载 Audius 热门曲目。长按本地条目进入多选模式；打开 **设置 → 播放列表** 管理播放列表。

## 截图

| | |
| --- | --- |
| ![截图 1](image/example1.png) | ![截图 2](image/example2.png) |
| ![截图 3](image/example3.png) | ![截图 4](image/example4.png) |
| ![截图 5](image/example5.png) | ![截图 6](image/example6.png) |
| ![截图 7](image/example7.png) | |

## 项目结构

```text
MediaPlayer/
├── app/
│   └── src/main/
│       ├── aidl/             # IMusicPlayerService.aidl
│       ├── assets/           # 讯飞语音资源
│       ├── java/             # activities、fragments、service、adapters、utils
│       └── res/              # 布局、主题、六语言字符串
├── vitamio/                  # Java + FFmpeg 原生播放库
├── image/                    # 本文使用的截图
├── docs/
│   ├── images/               # 架构图
│   └── ROADMAP.md            # 需求与路线图
├── gradle/libs.versions.toml # 依赖版本
├── config.gradle             # SDK 与应用版本
├── settings.gradle           # 模块与仓库
└── build.gradle              # 根插件与配置
```

## 兼容性与已知限制

| 范围 | 状态 |
| --- | --- |
| Android | 7.0（API 24）+；`targetSdk` 34 |
| ABI | 仅 `arm64-v8a` 与 `armeabi-v7a`，受 Vitamio 原生库限制 |
| 存储 | 分区媒体权限；不使用所有文件访问 |
| 本地数据 | 历史、收藏、播放列表、续播位置与设置均存储在本地 |
| 在线视频 | 仅公开示例片段；授权内容源在路线图中 |
| 在线音乐 | Audius 公共 API；部分地区可能限流或不可用 |
| 语音 | 讯飞 SDK 使用示例 AppID，上线前请替换 |
| 语言 | 支持六种语言区域；不支持的系统语言回退为简体中文 |
| Vitamio | 第三方库，2017 年后基本停止维护；Java 加原生代码 |
| Release 构建 | 已启用 R8 混淆与资源压缩；debug 包包含 LeakCanary |
| 分发 | GitHub Releases 与蒲公英；尚未上架 Google Play |

## 常见问题

<details>
<summary><b>为什么本地媒体库是空的？</b></summary>

应用只申请分区的视频与音频权限。请在弹窗出现时授予媒体权限，或前往系统应用设置中开启。应用不会申请所有文件访问权限。
</details>

<details>
<summary><b>为什么在线视频只有示例片段？</b></summary>

在线视频标签页目前使用来自 W3C、Video.js 与 MDN 的公开示例片段。授权内容源是尚未确定的产品决策，记录在 [路线图](docs/ROADMAP.md) 中。
</details>

<details>
<summary><b>能播放哪些格式？</b></summary>

主流封装格式由系统 `MediaPlayer` 播放。更多格式可切换到 Vitamio 引擎，它通过 FFmpeg 解码补充支持；具体能否播放取决于设备与所选引擎。
</details>

<details>
<summary><b>Vitamio 有 Kotlin 版本吗？</b></summary>

没有。Vitamio 是对原生 FFmpeg 库的 Java 封装，上游项目自 2017 年后基本停更。本项目在 Kotlin 中直接调用其 Java API。如果需要持续维护、对 Kotlin 友好的引擎，可以考虑 AndroidX Media3/ExoPlayer 或 libVLC。
</details>

<details>
<summary><b>收藏、历史与播放列表存储在哪里？</b></summary>

它们存储在本地 `SharedPreferences` 中（结构化数据使用 Gson）。卸载应用会清除这些数据；没有账号或云端同步。
</details>

<details>
<summary><b>如何切换语言或主题？</b></summary>

打开 **设置 → 语言** 或 **设置 → 主题**。主题支持跟随系统、浅色与深色；语言支持跟随系统以及内置的六种语言。
</details>

<details>
<summary><b>构建时无法解析 materialrefeshlayout 或 PgyerAndroidAppUpdate。</b></summary>

这些构件来自 JCenter。请保留 `settings.gradle` 中的阿里云 JCenter 镜像，并在联网环境下构建。
</details>

## 路线图

持续维护的待办清单（优先级、当前状态、验收标准与工作量）见 [docs/ROADMAP.md](docs/ROADMAP.md)。主要事项：

- [ ] 确定并上线真实的在线视频内容源。
- [ ] 增加媒体库批量删除/重命名（含分区存储删除请求）与 M3U 导入/导出。
- [ ] 增加播放器手势：亮度/音量、滑动快进、双击 ±10 秒、长按倍速。
- [ ] 扩展搜索（历史与结果分组）与在线音乐（搜索/分类）。
- [ ] 准备 Play Store 合规：升级 targetSdk、AAB、托管隐私政策、数据安全。
- [ ] 增加服务/UI 测试，并在 CI 中加入 lint 门禁。

## 贡献指南

欢迎贡献。

1. Fork 本仓库。
2. 创建分支：`git checkout -b feat/my-feature`。
3. 使用 [Conventional Commits](https://www.conventionalcommits.org/) 规范提交。
4. 提交 Pull Request，并说明你测试过的内容。

请保持改动聚焦，并注明测试所用的设备或 Android 版本。

## 作者

**xinpengfei520**（[@xinpengfei520](https://github.com/xinpengfei520)）

## 许可证

本项目基于 MIT 许可证开源，完整条款见 [LICENSE](LICENSE)。

Copyright (c) 2016-2026 xinpengfei520

## 致谢

- [AndroidX](https://developer.android.com/jetpack/androidx) 与 [Kotlin](https://kotlinlang.org/)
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
- [讯飞开放平台](https://www.xfyun.cn/)
- [Audius](https://audius.co/)
- [VitamioBundle](https://github.com/yixia/VitamioBundle)（一下科技）

---

如果这个项目对你有帮助，欢迎点一个 ⭐。

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=xinpengfei520/MediaPlayer&type=Date)](https://star-history.com/#xinpengfei520/MediaPlayer&Date)
