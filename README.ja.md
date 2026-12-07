# MediaPlayer

**321 Media Player — デュアル再生エンジン、バックグラウンド音楽再生、字幕、プレイリスト、ダークモード、6 言語 UI を備えた、ローカルファーストの Android 音声・動画プレイヤー。**

[English](README.md) · [简体中文](README.zh-CN.md) · **日本語** · [한국어](README.ko.md)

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
  <img src="docs/images/architecture.webp" alt="MediaPlayer のアーキテクチャ" width="100%" />
</p>

<p align="center">
  <sub>UI レイヤー → メディアコア → 再生エンジン → ローカルおよびネットワークのソース。</sub>
</p>

<p align="center">
  <a href="https://github.com/xinpengfei520/MediaPlayer/releases/latest">
    <img src="https://img.shields.io/badge/Download_v1.2.0-success?style=for-the-badge" alt="MediaPlayer をダウンロード" />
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

MediaPlayer は実用的な Android メディアアプリであると同時に、その作り方を学べる読みやすいリファレンスです。スコープドストレージの下で `MediaStore` を使ってローカルの動画と音楽を走査し、プラットフォームの `MediaPlayer` と Vitamio の FFmpeg エンジンで再生します。音楽は AIDL で公開されたフォアグラウンドサービスで動かし続け、日常使いのプレイヤーに求められる機能 —— バックグラウンド再生、MediaSession コントロール、字幕、プレイリスト、お気に入り、再生履歴、ダークモード、6 言語 UI —— を備えています。

メディア一覧、再生サービス、カスタム View、権限、ローカライズを 1 つのプロジェクトで学びたい Android 開発者と、アカウント不要のローカルファーストなプレイヤーを求めるユーザーを対象としています。

## 機能

### ローカルメディアライブラリ

- スコープドメディア権限を使って `MediaStore` からローカルの動画と音声を走査します。
- 動画のサムネイルと音声のアルバムアート。
- ローカルの動画と音楽を横断検索。
- 名前、長さ、サイズで並べ替え。フォルダやアーティストで絞り込み。
- お気に入り、再生履歴、動画ごとの再生位置の保存。
- 複数選択モード：すべて選択、一括お気に入り、共有、プレイリストへの追加。

### 動画再生

- 2 つのエンジン：システムの `MediaPlayer`（`SystemPlayerActivity`）と Vitamio（`VitamioPlayerActivity`）。プレイヤー内で切り替え可能。
- 既定は縦向き。全画面では横向きに切り替わり、レターボックスで元のアスペクト比を維持します。
- 再生速度（0.5x〜2.0x）、アスペクトモード（fit/fill）、スリープタイマー、Android 8.0 以上のピクチャーインピクチャー。
- 字幕：同名の `.srt` / `.ass` / `.ssa` を自動読み込み、手動でのファイル選択、UTF-8 / UTF-16 / GBK の判定、±0.5 秒の遅延調整。
- `http`、`https`、`rtsp` のネットワークストリームを直接開けます。

### 音楽再生

- AIDL で公開されたフォアグラウンドの `MusicPlayerService`。
- MediaSession、オーディオフォーカス、イヤホン抜去時の一時停止、MediaStyle 通知。
- メイン画面のミニプレイヤーと、歌詞付きのフル音声プレイヤー。
- 並べ替えとトラックの直接選択ができる再生キュー。
- スリープタイマー、再生速度、プリセット付きのセッション単位の本格イコライザー。
- トラックごとの再生位置、再生速度、キュー順が再起動後も保持されます。
- エンコーディング判定付きの `.lrc` / `.txt` 歌詞と、リアルタイムのオーディオビジュアライザー。

### メディア管理

- ローカルプレイリスト：作成、名前変更、削除、選択項目の追加、再生順の並べ替え、項目の削除。
- プレイリストの動画はキューとして再生され、音声はパスを指定して音楽サービスで再生されます。

### UI と設定

- ライト、ダーク、システム連動のテーマ。
- 6 言語：簡体字中国語、繁体字中国語（香港）、繁体字中国語（台湾）、英語、日本語、韓国語。
- プレイヤー背景の選択、言語切り替え、テーマ切り替え、プライバシーポリシー、アプリについてのダイアログ。
- 角丸や押下状態は xwidget で実装。すべてのダイアログは BasePopup、実行時権限は XXPermissions を使用。

### オンラインソース

- **オンライン音楽**：Audius の公開 API によるトレンドトラックをフル再生できます。
- **オンライン動画**：W3C、Video.js、MDN の公開サンプルクリップ。ライセンス済みのコンテンツソースは引き続きロードマップ上にあります。

### エンジニアリング

- アプリモジュールは Kotlin。同梱の `vitamio` ライブラリは Java のままです。
- AIDL によるサービスの境界、再生イベントに EventBus、ローカルデータに Gson + SharedPreferences。
- debug ビルド、ユニットテスト、タグ付きリリースに GitHub Actions。
- SRT 解析、ASS/GBK 字幕の読み込み、ユーティリティ、文字列リソースの整合性のユニットテスト。

## アーキテクチャ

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

- **UI レイヤー** —— Activity と Fragment がライブラリ、検索、設定、プレイリスト、2 つのプレイヤーを担い、カスタム View が歌詞とスペクトルを描画します。
- **メディアコア** —— `MusicPlayerService` が `MediaPlayer`、イコライザー、キュー、スリープタイマー、MediaSession を保持し、UI は `IMusicPlayerService.aidl` を介してアクセスします。
- **再生エンジン** —— システム `MediaPlayer` が主流形式を処理し、Vitamio が追加のコンテナ向けに FFmpeg ベースのデコードを補います。
- **データ** —— ローカルメディアに `MediaStore`、オンライン音楽に Audius、オンライン動画に公開サンプル URL、履歴・お気に入り・プレイリスト・再生位置・設定に `SharedPreferences` + Gson を使用します。

## 動作環境

| 項目 | 要件 |
| --- | --- |
| プラットフォーム | Android 7.0（API 24）+ |
| SDK | `compileSdk` 34、`targetSdk` 34、`minSdk` 24 |
| 言語 | アプリは Kotlin 1.9.22、`vitamio` ライブラリは Java |
| ビルド | Gradle 8.7、Android Gradle Plugin 8.5.0、JDK 17 |
| ABI | `arm64-v8a`、`armeabi-v7a`（Vitamio ネイティブライブラリ） |
| ネットワーク | オンライン音楽、サンプル動画、更新確認、音声認識 |

## インストール

### 方法 1: ビルド済みリリースをインストール

[GitHub Releases](https://github.com/xinpengfei520/MediaPlayer/releases/latest) から最新の APK（`v1.2.0`）をダウンロードします。Google Play 以外で配布されているため、先にブラウザまたはファイルマネージャーで「提供元不明のアプリ」を許可してください。

本アプリはスコープドメディア権限を使用し、**すべてのファイルへのアクセスは要求しません**：

- Android 13 以上：動画と音声のメディア権限。
- Android 12 以下：ストレージ読み取り権限。

### 方法 2: ソースからビルド

```bash
git clone https://github.com/xinpengfei520/MediaPlayer.git
cd MediaPlayer
./gradlew :app:assembleDebug
```

debug APK は `app/build/outputs/apk/debug/MediaPlayer-V1.2.0-<date>.apk` に出力されます。難読化ビルドは次のとおりです。

```bash
./gradlew :app:assembleRelease
```

release APK は `app/build/outputs/apk/release/MediaPlayer-V1.2.0-<date>.apk` に出力されます。

> リリース署名はローカルの git 管理外 `keystore.properties`（`storeFile`、`storePassword`、`keyAlias`、`keyPassword`）から設定します。このファイルがない場合、release ビルドは署名されません。

> このプロジェクトは、歴史的に JCenter で公開されていたいくつかのアーティファクトに依存しています。`settings.gradle` には Aliyun JCenter ミラーを残しているため、初回ビルドにはネットワークアクセスが必要です。

## クイックスタート

接続済みのデバイスでアプリをビルド、インストール、起動します。

```bash
./gradlew :app:installDebug
adb shell am start -n com.xpf.mediaplayer/.activity.WelcomeActivity
```

**Local Videos** または **Local Music** を開いてローカルメディアを閲覧します。**Online Videos** は公開サンプルクリップを読み込み、**Online Music** は Audius のトレンドトラックを読み込みます。ローカルの項目を長押しすると複数選択モードに入ります。**Settings → Playlists** を開くとプレイリストを管理できます。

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
│   └── ROADMAP.md            # 要件とロードマップ
├── gradle/libs.versions.toml # Dependency versions
├── config.gradle             # SDK and app version
├── settings.gradle           # Modules and repositories
└── build.gradle              # Root plugins and config
```

## 互換性と既知の制限

| 範囲 | 状態 |
| --- | --- |
| Android | 7.0（API 24）+、`targetSdk` 34 |
| ABI | Vitamio ネイティブライブラリのため `arm64-v8a` と `armeabi-v7a` のみ |
| ストレージ | スコープドメディア権限。すべてのファイルへのアクセスはなし |
| ローカルデータ | 履歴、お気に入り、プレイリスト、再生位置、設定はローカルに保存 |
| オンライン動画 | 公開サンプルクリップのみ。ライセンス済みコンテンツソースはロードマップ上 |
| オンライン音楽 | Audius 公開 API。地域によってはレート制限や利用不可の可能性 |
| 音声 | iFlytek SDK はデモ用 AppID を使用。出荷前に差し替えが必要 |
| 言語 | 6 ロケール対応。未対応のシステム言語は簡体字中国語にフォールバック |
| Vitamio | サードパーティ製で 2017 年以降実質メンテナンスされていない。Java とネイティブコード |
| release ビルド | R8 の難読化とリソース縮小を有効化。debug ビルドには LeakCanary を含む |
| 配布 | GitHub Releases と蒲公英。Google Play での配信は未対応 |

## FAQ

<details>
<summary><b>ローカルライブラリが空なのはなぜですか？</b></summary>

本アプリはスコープドの動画・音声権限のみを要求します。プロンプトが表示されたらメディア権限を許可するか、システムのアプリ設定から有効にしてください。すべてのファイルへのアクセスは要求しません。
</details>

<details>
<summary><b>オンライン動画がサンプルだけなのはなぜですか？</b></summary>

オンライン動画タブは現在、W3C、Video.js、MDN の公開サンプルクリップを使用しています。ライセンス済みのコンテンツソースは、[ロードマップ](docs/ROADMAP.md)で追跡されている未決定の製品判断です。
</details>

<details>
<summary><b>どの形式を再生できますか？</b></summary>

主流のコンテナはシステム `MediaPlayer` で再生します。追加の形式は FFmpeg ベースのデコードを加える Vitamio エンジンに切り替えてください。実際に再生できるかはデバイスと選択したエンジンによって異なります。
</details>

<details>
<summary><b>Vitamio の Kotlin 版はありますか？</b></summary>

ありません。Vitamio はネイティブ FFmpeg ライブラリの Java ラッパーで、上流プロジェクトは 2017 年以降停滞しています。本アプリは Kotlin からその Java API を直接呼び出しています。メンテナンスされた Kotlin フレンドリーなエンジンが必要なら、AndroidX Media3/ExoPlayer や libVLC を検討してください。
</details>

<details>
<summary><b>お気に入り、履歴、プレイリストはどこに保存されますか？</b></summary>

`SharedPreferences`（構造化データは Gson）にローカル保存されます。アプリをアンインストールすると消去され、アカウントやクラウド同期はありません。
</details>

<details>
<summary><b>言語やテーマを変更するには？</b></summary>

**Settings → Language** または **Settings → Theme** を開きます。テーマはシステム連動・ライト・ダークに対応し、言語はシステム連動に加えて同梱の 6 ロケールに対応します。
</details>

<details>
<summary><b>ビルドで materialrefeshlayout や PgyerAndroidAppUpdate を解決できません。</b></summary>

これらのアーティファクトは JCenter に存在していました。`settings.gradle` の Aliyun JCenter ミラーを残し、ネットワークに接続した状態でビルドしてください。
</details>

## ロードマップ

メンテナンスされているバックログ（優先度、現状、受け入れ基準、工数）は [docs/ROADMAP.md](docs/ROADMAP.md) にあります。主な項目：

- [ ] 実際のオンライン動画コンテンツソースを決定して提供する。
- [ ] メディアライブラリの一括削除・名前変更（スコープドストレージの削除リクエストを含む）と M3U のインポート・エクスポートを追加する。
- [ ] プレイヤーのジェスチャーを追加する：明るさ・音量、スワイプシーク、ダブルタップ ±10 秒、長押しで速度変更。
- [ ] 検索に履歴と結果のグループ化を、オンライン音楽に検索・カテゴリを追加する。
- [ ] Play ストア対応を準備する：targetSdk の引き上げ、AAB、ホスト型プライバシーポリシー、データセーフティ。
- [ ] サービス・UI テストと CI の lint ゲートを追加する。

## コントリビューション

コントリビューションを歓迎します。

1. リポジトリをフォークします。
2. ブランチを作成します: `git checkout -b feat/my-feature`。
3. [Conventional Commits](https://www.conventionalcommits.org/) に従ってコミットします。
4. Pull Request を作成し、テストした内容を記載します。

変更は焦点を絞り、テストに使用したデバイスや Android バージョンを明記してください。

## 作者

**xinpengfei520**（[@xinpengfei520](https://github.com/xinpengfei520)）

## ライセンス

このプロジェクトは MIT ライセンスの下で公開されています。全文は [LICENSE](LICENSE) を参照してください。

Copyright (c) 2016-2026 xinpengfei520

## 謝辞

- [AndroidX](https://developer.android.com/jetpack/androidx) と [Kotlin](https://kotlinlang.org/)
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

このプロジェクトが役に立ったら、⭐ を付けていただけると嬉しいです。

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=xinpengfei520/MediaPlayer&type=Date)](https://star-history.com/#xinpengfei520/MediaPlayer&Date)
