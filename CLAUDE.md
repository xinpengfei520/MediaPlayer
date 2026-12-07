# MediaPlayer 项目约束

## 构建与版本

- `minSdk 24`、`compileSdk/targetSdk 34`；Kotlin 1.9.22、AGP 8.5.0、JDK 17。
- `app` 模块使用 Kotlin；`vitamio` 为第三方库，保持 Java。
- 新依赖版本统一写入 `gradle/libs.versions.toml`，通过 `libs.xxx` 引用；不要在 `app/build.gradle` 里写死版本号。
- 应用版本在 `config.gradle` 维护：`versionCode` 每次发布 +1，`versionName` 按语义化版本递增（如 1.2.0 → 1.3.0）。
- 提交前至少执行：

  ```bash
  ./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
  ```

  发布前再执行 `:app:assembleRelease`，确保 lint 0 error、单元测试通过。

## 依赖与 UI 规范（必须遵守）

### 1. 圆角 / 点击透明度：xwidget

- 依赖：`libs.xwidget`（`com.gitee.pichs:xwidget`，版本见 `gradle/libs.versions.toml`）
- 所有需要圆角、边框、按压透明度、按压缩放效果的控件，统一使用 xwidget：
  - `com.pichs.xwidget.view.XTextView` / `XLinearLayout` / `XImageView` / `XButton`
  - `com.pichs.xwidget.roundview.XRoundTextView` / `XRoundLinearLayout` / `XRoundImageView` 等
- 通过 `app:xp_radius`、`app:xp_pressedAlpha`、`app:xp_pressedScale` 等属性实现效果。
- **禁止**为圆角或按压效果手写 shape / selector drawable（xwidget 无法覆盖的极少数场景除外，并需说明原因）。
- xwidget 固定使用 **5.7.0**：5.8.x 要求 minSdk 26，而本项目 minSdk 为 24。

### 2. 弹窗：BasePopup

- 依赖：`libs.basepopup`（`io.github.razerdp:BasePopup`）
- 所有弹窗、菜单、确认框、输入框统一通过 `com.xpf.mediaplayer.widget.AppPopup` 创建：
  - `AppPopup.confirm(...)`：确认/提示
  - `AppPopup.menu(...)`：单选/操作菜单，支持当前选中项
  - `AppPopup.input(...)`：输入框
  - `AppPopup.queue(...)`：播放队列，支持点击跳转与上下移
- **禁止**在业务代码中直接使用系统 `AlertDialog`、`Dialog`、`PopupWindow`。
- 新弹窗样式优先复用：
  - `res/layout/popup_app_dialog.xml`
  - `res/layout/popup_menu.xml`
  - `res/layout/popup_input.xml`
  - `res/layout/popup_queue.xml`
- 需要新交互时在 `AppPopup` 中扩展，不要把弹窗逻辑散落在业务代码里。
- 弹窗必须使用 Activity 上下文（不要用 applicationContext）。

### 3. 动态权限：XXPermissions

- 依赖：`libs.xxpermissions`（`com.github.getActivity:XXPermissions`）
- 所有运行时权限统一使用：

  ```kotlin
  XXPermissions.with(this)
      .permission(PermissionLists.getReadMediaVideoPermission())
      .request { grantedList, deniedList ->
          if (deniedList.isEmpty()) { /* 通过 */ }
      }
  ```

- **禁止**直接调用 `requestPermissions` / `onRequestPermissionsResult` / `checkSelfPermission`（框架内部实现除外）。
- 按功能最小化申请权限，权限声明集中在 `AndroidManifest.xml`。
- 存储只使用分区媒体权限，**禁止**新增 `MANAGE_EXTERNAL_STORAGE` 或宽泛的读写存储权限。
- 常用权限映射：
  - 视频：`PermissionLists.getReadMediaVideoPermission()`
  - 音频：`PermissionLists.getReadMediaAudioPermission()`
  - 通知：`PermissionLists.getPostNotificationsPermission()`
  - 录音：`PermissionLists.getRecordAudioPermission()`
- XXPermissions 会自动为低版本 Android 补 `READ_EXTERNAL_STORAGE`，业务侧不需要按版本分支申请。

## 主题与颜色

- `AppTheme` 使用 `Theme.AppCompat.DayNight.NoActionBar`；深色/浅色资源分别在 `values/colors.xml` 与 `values-night/colors.xml`。
- 新布局必须使用语义颜色，不要写死 `#RRGGBB` 或 `@android:color/white/black`：
  - 背景：`@color/window_background` / `@color/surface` / `@color/surface_secondary`
  - 文字：`@color/text_primary` / `text_secondary` / `text_hint`
  - 分隔线：`@color/divider`；弹窗：`@color/dialog_surface` / `dialog_button_bg`
- 播放器、音频页等深色页面继续使用 `noAnimation_Theme`（`Theme.AppCompat.NoActionBar`），保持深色，不随浅色模式变亮。
- 新增 Activity 必须继承 `AppCompatActivity`（不要用 `android.app.Activity`），否则应用内语言切换与深色模式无法正确生效。
- 状态栏/导航栏图标明暗通过 `ThemeManager.isNight(this)` 适配，不要写死。

## 多语言

- 所有用户可见文案必须放在 `res/values/strings.xml`，并同步补充：
  - `values-en`、`values-ja`、`values-ko`、`values-zh-rHK`、`values-zh-rTW`
- 布局使用 `@string/...`，代码使用 `getString(...)`；**禁止**在布局或 Kotlin 中硬编码中文/英文文案。
- 带参数文案使用位置占位符：`%1$s`、`%1$d`、`%2$s`，不要用裸 `%s`。
- 新增字符串必须六套语言齐全；`StringResourceParityTest` 会校验键集合与占位符一致性。
- 应用内语言切换使用 `AppCompatDelegate.setApplicationLocales(...)`；语言配置在 `res/xml/locales_config.xml`。
- 默认 `values/` 为简体中文，未支持的系统语言会回退到中文（已知限制，后续可改为英文兜底）。

## 设置页

- 设置页只保留入口列表，由 `SettingsActivity.settingsEntries()` 数据驱动生成。
- 每个入口使用 `item_settings_entry.xml`：左侧图标 + 标题 + 右侧箭头；新增设置项时同时提供图标资源。
- 单项设置不要直接内嵌在设置页，应拆成独立 Activity 或使用 `AppPopup` 弹窗：
  - 播放页背景：`BackgroundActivity`
  - 主题/语言：`AppPopup.menu`
  - 播放列表：`PlaylistActivity`
- 设置项标题若显示当前值（如「主题：深色」），使用带参数的字符串资源。

## 数据与媒体

- 本地数据统一使用对应的 Manager，基于 `SharedPreferences` + Gson：
  - `HistoryManager`、`FavoritesManager`、`PlaylistManager`
  - `VideoResumeManager`、`AudioResumeManager`
- 本地媒体通过 `MediaStore` 读取；不要遍历文件系统或申请全盘权限。
- 播放控制（播放/暂停/倍速/队列/均衡器/睡眠定时）统一走 `IMusicPlayerService.aidl`，不要在 Activity 里直接持有 `MediaPlayer`。
- 新增 AIDL 方法后，`MusicPlayerService` 的 Stub 必须同步实现，并保持旧客户端兼容。
- 主页面 Fragment 必须按 tag 复用 FragmentManager 恢复的实例；切换时隐藏其他 Fragment，避免语言/主题切换后页面重叠。

## UI 约定

- 页面默认竖屏；仅视频播放器允许通过全屏按钮切换横屏。
- 状态栏沉浸式，内容通过 WindowInsets 避让系统栏。
- 用户可见文案必须多语言化（见上），不要依赖中文默认值。
- 图片如果是装饰性的，设置 `android:importantForAccessibility="no"`；可交互图片必须提供 `contentDescription`。
- 新控件优先使用 xwidget；新弹窗统一走 `AppPopup`。

## 文档与发布

- 功能变更同步更新 `CHANGELOG.md`（`Unreleased` 或当前版本）。
- 需求与优先级维护在 `docs/ROADMAP.md`。
- 发版流程：
  1. `config.gradle` 版本 +1，`CHANGELOG.md` 增加版本段落；
  2. 更新四份 README 的版本与功能说明（如涉及）；
  3. 构建并验证签名 APK；
  4. 提交、推送 `master`；
  5. 打 annotated tag（如 `v1.2.0`）并推送，等待 GitHub Actions 创建 Release；
  6. 用本地签名 APK 覆盖 CI 产物并校验 SHA-256。
- **禁止**提交 `*.jks`、`*.keystore`、`keystore.properties` 或任何密码；签名配置只保留在本地。
