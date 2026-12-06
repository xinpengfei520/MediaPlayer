# MediaPlayer

**321 Mobile Media Player —— システム MediaPlayer と Vitamio のデュアル再生エンジン、バックグラウンド音楽サービス、同期歌詞、オーディオビジュアライザーを備えた Android 音声・動画プレイヤーのサンプル。**

[English](README.md) · [简体中文](README.zh-CN.md) · **日本語** · [한국어](README.ko.md)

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
  <img src="docs/images/architecture.webp" alt="MediaPlayer のアーキテクチャ" width="100%" />
</p>

<p align="center">
  <sub>UI レイヤー → メディアコア → 再生エンジン → データとネットワーク。</sub>
</p>

<p align="center">
  <a href="https://github.com/xinpengfei520/MediaPlayer/releases/latest">
    <img src="https://img.shields.io/badge/Download_v1.0.6-success?style=for-the-badge" alt="MediaPlayer をダウンロード" />
  </a>
</p>

---

## 目次

- [このプロジェクトについて](#このプロジェクトについて)
- [機能](#機能)
- [アーキテクチャ](#アーキテクチャ)
- [動作環境](#動作環境)
- [インストール](#インストール)
- [クイックスタート](#クイックスタート)
- [スクリーンショット](#スクリーンショット)
- [プロジェクト構成](#プロジェクト構成)
- [互換性と既知の制限](#互換性と既知の制限)
- [FAQ](#faq)
- [ロードマップ](#ロードマップ)
- [コントリビューション](#コントリビューション)
- [作者](#作者)
- [ライセンス](#ライセンス)
- [謝辞](#謝辞)
- [Star History](#star-history)

## このプロジェクトについて

MediaPlayer は、Android のメディアアプリをゼロから作るための実践的なサンプルです。`MediaStore` でローカルの動画と音声を走査し、プラットフォームの `MediaPlayer` と FFmpeg ベースの Vitamio エンジンで再生して対応形式を広げ、バインドサービスと AIDL でバックグラウンド再生を支え、同期歌詞とリアルタイムのオーディオスペクトルを描画します。ネットワーク、検索、音声の画面では、同じ UI を異なるデータソースに接続する方法を示します。

メディア一覧、再生サービス、カスタム View、音声連携の実装を読み解きたい Android 開発者向けのリファレンスであり、製品向けのメディアプレイヤーではありません。

## 機能

- ✅ **ローカルメディアライブラリ** —— `MediaStore` から動画と音声を走査し、リスト表示します。
- ✅ **デュアル再生エンジン** —— システム `MediaPlayer`（`SystemPlayerActivity`）と Vitamio（`VitamioPlayerActivity`）で、より多くの形式に対応します。
- ✅ **バインドされた音楽サービス** —— `MusicPlayerService` が AIDL で API を公開し、順次再生・1 曲リピート・全曲リピートに対応、ステータスバー通知を表示します。
- ✅ **同期歌詞** —— `.lrc`/`.txt` を GBK/UTF-8/UTF-16 自動判定で解析し、現在の行をスクロールしてハイライトします。
- ✅ **オーディオビジュアライザー** —— Android の `Visualizer` によるリアルタイム FFT バー。
- ✅ **ネットワークコンテンツ** —— 予告編リストとソーシャルフィードを xUtils + Gson で取得し、Glide、Picasso、GIF、JiaoZi 動画ウィジェットを利用します。
- ✅ **検索と音声** —— CNTV 検索 API、iFlytek の音声認識と音声合成。
- ✅ **音声 Q&A サンプル** —— 音声を認識し回答を合成する会話画面。
- ✅ **開発者向けの補助** —— プルリフレッシュ、PhotoView のズーム、Bugly のクラッシュレポート、debug ビルドの LeakCanary、蒲公英による更新確認、複数画面幅向けの `screenMatch` 寸法。

## アーキテクチャ

```mermaid
graph TB
    subgraph UI["UI レイヤー · Kotlin"]
        A[Activities]
        F[Fragments]
        V[カスタム View<br/>歌詞 · スペクトル]
    end

    subgraph CORE["メディアコア"]
        S[MusicPlayerService<br/>AIDL]
        E[EventBus · MediaItem]
    end

    subgraph ENGINES["再生エンジン"]
        MP[Android MediaPlayer]
        VM[Vitamio<br/>Java + FFmpeg ネイティブ]
    end

    subgraph DATA["データとソース"]
        MS[MediaStore]
        NET[xUtils · Gson]
        ASR[iFlytek 音声]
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

- **UI レイヤー** —— Activity と Fragment がリストとプレイヤーを担当し、カスタム View が歌詞とスペクトルを描画します。
- **メディアコア** —— `MusicPlayerService` が `MediaPlayer` を保持し、`IMusicPlayerService` AIDL インターフェースで外部に公開します。現在の `MediaItem` は EventBus でプレイヤー UI に通知されます。
- **再生エンジン** —— システム `MediaPlayer` が主流形式を処理し、同梱の Vitamio モジュールが FFmpeg デコードで対応コンテナを補います。
- **データとソース** —— ローカルメディアは `MediaStore` から、ネットワークコンテンツは xUtils + Gson から取得し、音声画面は iFlytek SDK を利用します。

## 動作環境

| 項目 | 要件 |
| --- | --- |
| プラットフォーム | Android 7.0（API 24）+、`targetSdk` 30 |
| 言語 | アプリは Kotlin 1.9.22、`vitamio` ライブラリは Java |
| ビルド | Gradle 8.7、Android Gradle Plugin 8.5.0、JDK 17 |
| SDK | `compileSdk` 34、`minSdk` 24 |
| ABI | `arm64-v8a`、`armeabi-v7a`（Vitamio ネイティブライブラリ） |
| ネットワーク | ネットワーク・検索・更新のデモに必要 |

## インストール

### 方法 1: ビルド済み版をインストール

[GitHub Releases](https://github.com/xinpengfei520/MediaPlayer/releases/latest) から最新 APK（`v1.0.6`）をダウンロードします。Google Play 以外で配布されるため、先にブラウザまたはファイルマネージャーで「提供元不明のアプリ」を許可してください。

Android 11 以降では、ローカルメディアを走査するために「すべてのファイルへのアクセス」を要求します。システムのダイアログで許可するか、**設定 → アプリ → MediaPlayer → すべてのファイルへのアクセス** から有効にしてください。

### 方法 2: ソースからビルド

```bash
git clone https://github.com/xinpengfei520/MediaPlayer.git
cd MediaPlayer
./gradlew :app:assembleDebug
```

debug APK は `app/build/outputs/apk/debug/app-debug.apk` に出力されます。難読化ビルドは次のとおりです。

```bash
./gradlew :app:assembleRelease
```

release APK は `app/build/outputs/apk/release/MediaPlayer-V1.0.6-<日付>.apk` に出力されます。

> リリース署名はローカルの git 管理外 `keystore.properties` から読み込みます。`keystore.properties.example` を `keystore.properties` にコピーし、`storeFile`、`storePassword`、`keyAlias`、`keyPassword` を設定してください。このファイルがない場合、debug ビルドは既定の debug キーを使い、release ビルドは署名されません。

> 一部の依存ライブラリは歴史的に JCenter で公開されていました。JCenter は終了しているため、`settings.gradle` に Aliyun JCenter ミラーを追加しています。ミラーを残し、初回ビルド時にネットワークへ接続できるようにしてください。

## クイックスタート

接続済みのデバイスでビルド、インストール、起動します。

```bash
# debug APK をビルドしてインストール
./gradlew :app:installDebug

# ウェルカム画面を起動
adb shell am start -n com.xpf.mediaplayer/.activity.WelcomeActivity
```

その後、**動画** または **音楽** タブでローカルメディアを閲覧し、項目をタップして再生します。**ネットワーク動画** と **ネットワーク音楽** タブはリモートのサンプルデータを読み込みます。

release 版をインストールして起動する場合は、先に release APK をビルドし、同梱のタスクを使用します。

```bash
./gradlew :app:assembleRelease
./gradlew :app:installApk
```

`./gradlew :app:uploadApk` は release APK を蒲公英へアップロードし、`local.properties` の `pgyer.userKey` と `pgyer.apiKey` を読み取ります。

## スクリーンショット

| | |
| --- | --- |
| ![スクリーンショット 1](image/example1.png) | ![スクリーンショット 2](image/example2.png) |
| ![スクリーンショット 3](image/example3.png) | ![スクリーンショット 4](image/example4.png) |
| ![スクリーンショット 5](image/example5.png) | ![スクリーンショット 6](image/example6.png) |
| ![スクリーンショット 7](image/example7.png) | |

## プロジェクト構成

```text
MediaPlayer/
├── app/                      # Kotlin Android アプリ
│   └── src/main/
│       ├── aidl/             # IMusicPlayerService.aidl
│       ├── java/             # activities、fragments、service、views、utils
│       └── assets/           # iFlytek 音声リソース
├── vitamio/                  # Java + FFmpeg ネイティブ再生ライブラリ
├── image/                    # 本 README のスクリーンショット
├── docs/images/              # アーキテクチャ図
├── config.gradle             # SDK と依存バージョン
├── settings.gradle           # モジュールとリポジトリ
└── build.gradle              # ルートプラグインと設定
```

## 互換性と既知の制限

| 範囲 | 状態 |
| --- | --- |
| Android | 7.0（API 24）+、`targetSdk` 30 |
| ABI | Vitamio ネイティブライブラリのため `arm64-v8a` と `armeabi-v7a` のみ |
| ストレージ | Android 11 以降はローカルメディア走査に `MANAGE_EXTERNAL_STORAGE` が必要 |
| リポジトリ | JCenter は終了しており、`settings.gradle` の Aliyun JCenter ミラーが必須 |
| ネットワークデモ | サードパーティのデモ API（予告編、ソーシャルフィード、CNTV 検索）は停止・制限されている場合があります |
| 音声 | iFlytek SDK はデモ用 App ID を使用しており、公開前に差し替えてください |
| Vitamio | 2017 年以降実質メンテナンスされていないサードパーティ製で、Java とネイティブコードで構成され、Kotlin 版はありません |
| release ビルド | R8 の難読化を有効化。debug ビルドには LeakCanary が含まれます |

## FAQ

<details>
<summary><b>初回に音声プレイヤーを開くと「音声はまだ読み込まれていません」と表示され、再生されないのはなぜですか？</b></summary>

音楽サービスはバックグラウンドスレッドで `MediaStore` から曲を読み込みます。初回起動時は、読み込みが終わる前に `openAudio()` が呼ばれることがあるため、サービスは音声が未準備だと通知します。プレイヤーを一度閉じて少し待ち、再度開くとリストが読み込み済みで正常に再生されます。
</details>

<details>
<summary><b>なぜ「すべてのファイルへのアクセス」が必要ですか？</b></summary>

ローカルの動画と音声の走査は共有ストレージ上のファイルにアクセスします。Android 11 以降ではこの権限が必要で、許可しないとローカルリストは空になります。
</details>

<details>
<summary><b>どの形式を再生できますか？</b></summary>

主流のコンテナはシステム `MediaPlayer` で再生します。それ以外の形式は Vitamio の FFmpeg デコードで補完され、選択したエンジンとデバイスによって異なります。
</details>

<details>
<summary><b>Vitamio の Kotlin 版はありますか？</b></summary>

ありません。Vitamio はネイティブ FFmpeg ライブラリの Java ラッパーで、上流プロジェクトは 2017 年以降ほぼ停止しています。本アプリは Kotlin からその Java API を直接呼び出しています。メンテナンスされた Kotlin 向けエンジンが必要なら、AndroidX Media3/ExoPlayer や libVLC を検討してください。
</details>

<details>
<summary><b>ビルドで materialrefeshlayout や PgyerAndroidAppUpdate が見つかりません。</b></summary>

これらの依存は JCenter 由来です。`settings.gradle` の Aliyun JCenter ミラーを残し、ネットワークに接続した状態でビルドしてください。
</details>

## ロードマップ

- [ ] 古い Vitamio エンジンを AndroidX Media3/ExoPlayer または libVLC に置き換え、広い形式対応を維持する。
- [ ] デモ用のネットワークエンドポイントを安定した API に移行し、エラー状態を追加する。
- [ ] 再生サービスと両エンジンの再生 UI テストを追加する。
- [ ] クラッシュレポートとリーク検出をビルドタイプで制御する。

## コントリビューション

コントリビューションを歓迎します。

1. リポジトリをフォークします。
2. ブランチを作成します: `git checkout -b feat/my-feature`。
3. [Conventional Commits](https://www.conventionalcommits.org/) に従ってコミットします。
4. Pull Request を作成し、テスト内容を記載します。

変更は焦点を絞り、テストに使用したデバイスや Android バージョンを明記してください。

## 作者

**xinpengfei520**（[@xinpengfei520](https://github.com/xinpengfei520)）

## ライセンス

このプロジェクトは MIT ライセンスの下で公開されています。全文は [LICENSE](LICENSE) を参照してください。

Copyright (c) 2016-2026 xinpengfei520

## 謝辞

- [xUtils3](https://github.com/wyouflf/xUtils3)
- [Glide](https://github.com/bumptech/glide) と [Picasso](https://github.com/square/picasso)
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
- [VitamioBundle](https://github.com/yixia/VitamioBundle)（Yixia）
- [AndroidX](https://developer.android.com/jetpack/androidx)

---

このプロジェクトが役に立ったら、⭐ を付けていただけると嬉しいです。

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=xinpengfei520/MediaPlayer&type=Date)](https://star-history.com/#xinpengfei520/MediaPlayer&Date)
