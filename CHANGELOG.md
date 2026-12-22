# Changelog
## v1.2.0

通用组件补齐（向后兼容，仅新增 API）：

### 顶栏与页面壳

- 新增 `SoftUi.BackButton`（自绘「‹」，44dp 触控区、按压态、无障碍文案可配）与工厂 `backButton(c, cb)` / `backButton(c, desc, cb)`
- `headerF` 新增 `(c, title, sample, padTop, left)` 重载：`left` 可放返回按钮等左侧控件，标题自动右移避让；旧重载行为不变
- `scrollingScreen` 新增 `(c, title, onBack)` 与 `(c, title, bg, onBack)` 重载：自动装配顶栏返回按钮
- `SettingsPage.Builder.back(OnClick)`：设置页顶栏显示返回按钮

### 通用控件

- `button(c, label, cb)` / `button(c, label, style, cb)`：`BUTTON_PRIMARY` / `BUTTON_SECONDARY` / `BUTTON_PLAIN` 三种样式，含按压 / 聚焦 / 禁用态与 44dp 最小触控高度
- `ProgressView` / `progress(c, value)`：横向确定进度条（0..1，`setProgress`）
- `divider(c)`：分割线；`emptyState(c, title, subtitle)`：空状态占位

### 对话框

- `singleChoiceDialog(anchor, title, items, checked, IntCb)`：单选列表对话框
- `multiChoiceDialog(anchor, title, items, checked, MultiCb)`：多选列表对话框（新增 `MultiCb` 接口）

### 示例

- `SoftUiDemoActivity` 改用 `scrollingScreen` 页面壳（带顶栏返回按钮），并演示新增组件
- `SettingsDemoActivity` 接入顶栏返回按钮

## v1.1.0
设置页业务层与可维护性改进（不改变既有组件行为）：
### 新增：设置页业务层（`io.github.wiselyleo.softui.settings`）
- `SettingItem`：声明式设置项模型（`toggle` / `slider` / `segment` / `text` / `action`），支持 `group(...)`、`dependsOn(key, expected)`、`hint(...)`、`unit(...)`
- `SettingsStore`：类型化持久化封装（`SharedPreferences` 或内存实现），支持默认值、`isDefault`、`reset` / `resetAll`、`addOnChange` 监听，类型不符的写入自动忽略
- `SettingsPage`：设置页渲染器，按 `group` 自动组成卡片、按 `dependsOn` 折叠显示、改动实时写入 store；`refresh()` 从 store 回灌界面，`Builder.buildPage()` 返回可复用页面实例
- `package-info.java` 与 `example/SettingsDemoActivity.java` 示例
### 可维护性
- 新增纯 JVM 单元测试（JUnit 4.13.2）：`SettingItemTest`（12 项）、`SettingsStoreTest`（14 项）；`./gradlew testDebugUnitTest`
- `SoftUi` 新增 `findSegmentedView` / `setSegmentSelected`，`SegmentedView` 新增 `setSelectedImmediate`
- `Slider` 持有数值标签引用：`setRowValue` 等程序化改值后右侧数值文本同步更新
- README 补充设置页业务层说明、目录结构与 API 表
## v1.0.1

规范化（不改变既有行为）：

### 工程化

- 新增 Gradle 构建（Android Library）：`settings.gradle`、`build.gradle`、`gradle.properties`、Gradle Wrapper
- 新增最小 `src/main/AndroidManifest.xml`、`consumer-rules.pro`
- 补充 SPDX 版权头（GPL-3.0-or-later）与类级 Javadoc、`package-info.java`

### Lint / 质量修复

- 修复 12 处 `NewApi`：WindowInsets 读取统一加 API 30 守卫（低版本走原兜底逻辑）
- 修复 `applyFold` 中 `MeasureSpec` 传入 `MATCH_PARENT`(-1) 的 `Range` 问题，改为按实际可用宽度测量
- 无障碍：`Switch` / `Slider` / `ColorSlider` 增加 `performClick()`（点击辅助事件可用）
- 清理：移除未使用 import、冗余 cast、废弃 API 用法（`SHOW_IMPLICIT`、`getOpacity`）
- 对“仅代码创建”的控件类显式标注 `@SuppressLint("ViewConstructor")`
- 新增 `SoftUi.setDialogLabels(ok, cancel, close)`：内置对话框按钮文案可本地化

## v1.0.0

初始抽离（2026-12-22）：

- 源：`wisely-leo/ColorOS_Blur_Enhance` v47.2（commit `0be499f`）的 `com.shortcutblur.ui.SoftUi`
- 包名改为 `io.github.wiselyleo.softui`
- 解耦宿主日志依赖：新增 `LogSink` / `setLogSink(...)`
