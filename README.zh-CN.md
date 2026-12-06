# MediaPlayer

**321 手机影音 —— 一个 Android 音视频播放示例，包含双播放引擎（系统 MediaPlayer + Vitamio）、后台音乐服务、同步歌词与音频频谱。**

[English](README.md) · **简体中文** · [日本語](README.ja.md) · [한국어](README.ko.md)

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
  <img src="docs/images/architecture.webp" alt="MediaPlayer 架构图" width="100%" />
</p>

<p align="center">
  <sub>UI 层 → 媒体核心 → 播放引擎 → 数据与网络来源。</sub>
</p>

<p align="center">
  <a href="https://github.com/xinpengfei520/MediaPlayer/releases/latest">
    <img src="https://img.shields.io/badge/Download_v1.0.6-success?style=for-the-badge" alt="下载 MediaPlayer" />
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

MediaPlayer 是一个从零实现 Android 媒体应用的实战示例。它用 `MediaStore` 扫描本地视频与音频，用系统 `MediaPlayer` 与基于 FFmpeg 的 Vitamio 引擎分别播放以覆盖更多格式，用绑定服务 + AIDL 承载后台播放，并绘制同步歌词与实时音频频谱。网络、搜索与语音页面展示了同一套 UI 如何接入不同数据源。

它面向希望参考「媒体列表、播放服务、自定义 View、语音集成」实现方式的 Android 开发者，而不是一个用于量产的多媒体播放器。

## 功能特性

- ✅ **本地媒体库** —— 通过 `MediaStore` 扫描视频与音频，并以列表展示。
- ✅ **双播放引擎** —— 系统 `MediaPlayer`（`SystemPlayerActivity`）与 Vitamio（`VitamioPlayerActivity`），后者覆盖更多格式。
- ✅ **绑定的音乐服务** —— `MusicPlayerService` 通过 AIDL 暴露接口，支持顺序播放、单曲循环、全部循环，并显示状态栏通知。
- ✅ **同步歌词** —— 解析 `.lrc`/`.txt` 文件（自动识别 GBK/UTF-8/UTF-16），滚动并高亮当前句。
- ✅ **音频频谱** —— 基于 Android `Visualizer` 的实时 FFT 柱状频谱。
- ✅ **网络内容** —— 预告片列表与社交信息流，使用 xUtils + Gson 加载，配合 Glide、Picasso、GIF 与饺子视频控件。
- ✅ **搜索与语音** —— CNTV 搜索接口、讯飞语音识别与语音合成。
- ✅ **语音问答示例** —— 识别语音并合成回答的对话页面。
- ✅ **开发辅助** —— 下拉刷新、PhotoView 缩放、Bugly 崩溃上报、debug 包的 LeakCanary、蒲公英更新检查，以及适配多屏宽的 `screenMatch` 尺寸。

## 架构

```mermaid
graph TB
    subgraph UI["UI 层 · Kotlin"]
        A[Activities]
        F[Fragments]
        V[自定义 View<br/>歌词 · 频谱]
    end

    subgraph CORE["媒体核心"]
        S[MusicPlayerService<br/>AIDL]
        E[EventBus · MediaItem]
    end

    subgraph ENGINES["播放引擎"]
        MP[Android MediaPlayer]
        VM[Vitamio<br/>Java + FFmpeg 原生库]
    end

    subgraph DATA["数据与来源"]
        MS[MediaStore]
        NET[xUtils · Gson]
        ASR[讯飞语音]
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

- **UI 层** —— Activity 与 Fragment 承载列表和播放器；自定义 View 负责歌词与频谱绘制。
- **媒体核心** —— `MusicPlayerService` 持有 `MediaPlayer` 实例，通过 `IMusicPlayerService` AIDL 接口对外提供能力，并把当前 `MediaItem` 通过 EventBus 抛给播放界面。
- **播放引擎** —— 系统 `MediaPlayer` 处理主流格式；内置的 Vitamio 模块通过 FFmpeg 解码补充更多封装格式。
- **数据与来源** —— 本地媒体来自 `MediaStore`；网络内容由 xUtils + Gson 获取；语音页面使用讯飞 SDK。

## 环境要求

| 项目 | 要求 |
| --- | --- |
| 平台 | Android 7.0（API 24）+；`targetSdk` 30 |
| 语言 | 应用为 Kotlin 1.9.22；`vitamio` 库为 Java |
| 构建 | Gradle 8.7、Android Gradle Plugin 8.5.0、JDK 17 |
| SDK | `compileSdk` 34、`minSdk` 24 |
| ABI | `arm64-v8a`、`armeabi-v7a`（Vitamio 原生库） |
| 网络 | 网络、搜索与更新示例需要联网 |

## 安装集成

### 方式一：安装预编译版本

从 [GitHub Releases](https://github.com/xinpengfei520/MediaPlayer/releases/latest) 下载最新 APK（`v1.0.6`）。由于 APK 不在 Google Play 分发，请先为浏览器或文件管理器开启「安装未知应用」权限。

在 Android 11+ 上，应用会申请「所有文件访问」权限以扫描本地媒体。请在系统弹窗中允许，或前往 **设置 → 应用 → MediaPlayer → 所有文件访问** 手动开启。

### 方式二：从源码构建

```bash
git clone https://github.com/xinpengfei520/MediaPlayer.git
cd MediaPlayer
./gradlew :app:assembleDebug
```

debug APK 输出到 `app/build/outputs/apk/debug/app-debug.apk`。如需混淆构建：

```bash
./gradlew :app:assembleRelease
```

release APK 输出到 `app/build/outputs/apk/release/MediaPlayer-V1.0.6-<日期>.apk`。

> Release 签名从本地被 Git 忽略的 `keystore.properties` 读取。复制 `keystore.properties.example` 为 `keystore.properties`，填入 `storeFile`、`storePassword`、`keyAlias` 和 `keyPassword`。没有该文件时，debug 构建使用默认 debug 密钥，release 构建不签名。

> 项目依赖的部分库历史上发布在 JCenter 上。JCenter 已停止服务，因此 `settings.gradle` 中加入了阿里云 JCenter 镜像。请保留该镜像，并保证首次构建可以联网。

## 快速开始

在已连接的设备上构建、安装并启动：

```bash
# 构建并安装 debug APK
./gradlew :app:installDebug

# 启动欢迎页
adb shell am start -n com.xpf.mediaplayer/.activity.WelcomeActivity
```

随后切换到 **视频** 或 **音乐** 标签浏览本地媒体，点击条目即可播放。**网络视频** 与 **网络音乐** 标签会加载远程示例数据。

如需安装并启动 release 版本，先构建 release APK，再使用内置任务：

```bash
./gradlew :app:assembleRelease
./gradlew :app:installApk
```

`./gradlew :app:uploadApk` 会把 release APK 上传到蒲公英，并从 `local.properties` 读取 `pgyer.userKey` 与 `pgyer.apiKey`。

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
├── app/                      # Kotlin Android 应用
│   └── src/main/
│       ├── aidl/             # IMusicPlayerService.aidl
│       ├── java/             # activities、fragments、service、views、utils
│       └── assets/           # 讯飞语音资源
├── vitamio/                  # Java + FFmpeg 原生播放库
├── image/                    # 本文使用的截图
├── docs/images/              # 架构图
├── config.gradle             # SDK 与依赖版本
├── settings.gradle           # 模块与仓库配置
└── build.gradle              # 根插件与配置
```

## 兼容性与已知限制

| 范围 | 状态 |
| --- | --- |
| Android | 7.0（API 24）+；`targetSdk` 30 |
| ABI | 仅 `arm64-v8a` 与 `armeabi-v7a`，受 Vitamio 原生库限制 |
| 存储 | Android 11+ 需要 `MANAGE_EXTERNAL_STORAGE` 才能扫描本地媒体 |
| 仓库 | JCenter 已停止服务，必须使用 `settings.gradle` 中的阿里云 JCenter 镜像 |
| 网络示例 | 第三方示例接口（预告片、社交流、CNTV 搜索）可能已下线或限流 |
| 语音 | 讯飞 SDK 使用示例 App ID，上线前请替换为你自己的 |
| Vitamio | 第三方库，2017 年后基本停止维护；由 Java 与原生代码组成，没有 Kotlin 版本 |
| Release 构建 | 已开启 R8 混淆；debug 包包含 LeakCanary |

## 常见问题

<details>
<summary><b>为什么第一次点进音频播放页提示「音频还没有加载完成」且没有声音？</b></summary>

音乐服务在子线程中从 `MediaStore` 加载曲库。首次启动时，`openAudio()` 可能在扫描完成前就被调用，于是服务提示音频尚未就绪。退出播放页稍等片刻再进入，列表已加载完成，即可正常播放。
</details>

<details>
<summary><b>为什么需要「所有文件访问」权限？</b></summary>

本地视频与音频扫描需要访问共享存储中的文件。在 Android 11+ 上，这需要「所有文件访问」权限；未授权时本地列表会为空。
</details>

<details>
<summary><b>能播放哪些格式？</b></summary>

主流封装格式由系统 `MediaPlayer` 播放；更多格式由 Vitamio 的 FFmpeg 解码补充，具体取决于所选引擎与设备。
</details>

<details>
<summary><b>Vitamio 有 Kotlin 版本吗？</b></summary>

没有。Vitamio 是对原生 FFmpeg 库的 Java 封装，上游项目自 2017 年后基本停更。本项目在 Kotlin 中直接调用其 Java API。如果需要持续维护、对 Kotlin 友好的引擎，可以考虑 AndroidX Media3/ExoPlayer 或 libVLC。
</details>

<details>
<summary><b>构建时找不到 materialrefeshlayout 或 PgyerAndroidAppUpdate。</b></summary>

这些依赖来自 JCenter。请保留 `settings.gradle` 中的阿里云 JCenter 镜像，并在联网环境下构建。
</details>

## 路线图

- [ ] 用 AndroidX Media3/ExoPlayer 或 libVLC 替换老旧的 Vitamio 引擎，同时保留广泛格式支持。
- [ ] 将示例网络接口迁移到稳定 API，并补充错误状态。
- [ ] 为播放服务与双引擎补充播放 UI 测试。
- [ ] 按构建类型控制崩溃上报与泄漏检测。

## 贡献指南

欢迎贡献。

1. Fork 本仓库。
2. 创建分支：`git checkout -b feat/my-feature`。
3. 使用 [Conventional Commits](https://www.conventionalcommits.org/) 规范提交。
4. 提交 Pull Request，并说明你测试过的内容。

请保持改动聚焦，并注明测试所用的设备与 Android 版本。

## 作者

**xinpengfei520**（[@xinpengfei520](https://github.com/xinpengfei520)）

## 许可证

本项目基于 MIT 许可证开源，完整条款见 [LICENSE](LICENSE)。

Copyright (c) 2016-2026 xinpengfei520

## 致谢

- [xUtils3](https://github.com/wyouflf/xUtils3)
- [Glide](https://github.com/bumptech/glide) 与 [Picasso](https://github.com/square/picasso)
- [EventBus](https://github.com/greenrobot/EventBus)
- [Gson](https://github.com/google/gson)
- [JiaoZiVideoPlayer](https://github.com/lipangit/JiaoZiVideoPlayer)
- [Android-MaterialRefreshLayout](https://github.com/android-cjj/Android-MaterialRefreshLayout)
- [android-gif-drawable](https://github.com/koral--/android-gif-drawable)
- [PhotoView](https://github.com/chrisbanes/PhotoView)
- [XXPermissions](https://github.com/getActivity/XXPermissions)
- [LeakCanary](https://github.com/square/leakcanary)
- [Bugly](https://bugly.qq.com/)
- [讯飞开放平台](https://www.xfyun.cn/)
- [VitamioBundle](https://github.com/yixia/VitamioBundle)（一下科技）
- [AndroidX](https://developer.android.com/jetpack/androidx)

---

如果这个项目对你有帮助，欢迎点一个 ⭐。

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=xinpengfei520/MediaPlayer&type=Date)](https://star-history.com/#xinpengfei520/MediaPlayer&Date)
