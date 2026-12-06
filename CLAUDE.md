# MediaPlayer 项目约束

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
- **禁止**在业务代码中直接使用系统 `AlertDialog`、`Dialog`、`PopupWindow`。
- 新弹窗样式优先复用：
  - `res/layout/popup_app_dialog.xml`
  - `res/layout/popup_menu.xml`
  - `res/layout/popup_input.xml`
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
- 常用权限映射：
  - 视频：`PermissionLists.getReadMediaVideoPermission()`
  - 音频：`PermissionLists.getReadMediaAudioPermission()`
  - 通知：`PermissionLists.getPostNotificationsPermission()`
  - 录音：`PermissionLists.getRecordAudioPermission()`
- XXPermissions 会自动为低版本 Android 补 `READ_EXTERNAL_STORAGE`，业务侧不需要按版本分支申请。

## 版本管理

- 新依赖版本统一写入 `gradle/libs.versions.toml`，通过 `libs.xxx` 引用；不要在 `app/build.gradle` 里写死版本号。
- `app` 模块使用 Kotlin；`vitamio` 为第三方库，保持 Java。
- 提交前至少执行：

  ```bash
  ./gradlew :app:assembleDebug :app:testDebugUnitTest
  ```

## UI 约定

- 页面默认竖屏；仅视频播放器允许通过全屏按钮切换横屏。
- 状态栏沉浸式，内容通过 WindowInsets 避让系统栏。
- 用户可见文案使用中文；当前项目未做多语言，简单文案可直接写在布局或代码中。
- 播放器、音频页等深色页面使用 `noAnimation_Theme`（AppCompat 主题），确保 xwidget/BasePopup 控件正常工作。
