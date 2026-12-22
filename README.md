# SoftUi

从 [ColorOS_Blur_Enhance](https://github.com/wisely-leo/ColorOS_Blur_Enhance) 抽离出来的单文件 Android UI 组件库（Soft 风格设置界面组件）。
**零第三方依赖**（只用 Android SDK），可直接拷贝或作为子模块被其他项目引用。

## 特性

- 单文件：`io.github.wiselyleo.softui.SoftUi`（约 2900 行，无分包）
- 自绘开关 `Switch`、滑块 `Slider`、色相滑块 `ColorSlider`、分段选择 `SegmentedView`
- 卡片 `Card`、设置行 `Row`、分组标题 `group`、标签栏 `TabBar`
- 毛玻璃：`StaticGlass` / `LiveGlass` / `GlassView` / `blur()` / `blurBehind()`（RenderEffect，API 31+ 自动启用，低版本自动降级）
- 对话框：`infoDialog` / `confirm` / `showPanel`（玻璃面板）/ `colorPickerDialog`
- 深浅色主题：`initTheme(Context)` / `applyTheme(boolean)`
- 常用工具：`dp` / `toggle` / `toggleWithDependents` / `applyFold` / `segmentRow` / `input` / `measureContentHeight` 等
- 可选日志注入：`SoftUi.setLogSink(...)`，不注入则调试日志静默、异常走 `android.util.Log`

## 来源与许可

- 来源：`wisely-leo/ColorOS_Blur_Enhance` v47.2（commit `0be499f`）的 `com.shortcutblur.ui.SoftUi`（抽离后包名改为本仓库的 `io.github.wiselyleo.softui`）
- 作者：wisely-leo
- 许可：GNU GPL-3.0-or-later（与源仓库一致），见 [LICENSE](LICENSE)
- 对原文件的改动：包名改为 `io.github.wiselyleo.softui`；移除对宿主日志类（`App` / `UiLog` / `ModuleLog`）的 3 处引用，改为可选的 `LogSink` 注入接口

## 目录结构

```
SoftUi/
├── build.gradle / settings.gradle / gradle.properties   # Gradle 构建（Android Library）
├── gradlew / gradle/                                    # Gradle Wrapper
├── consumer-rules.pro
├── src/main/AndroidManifest.xml
├── src/main/java/io/github/wiselyleo/softui/
│   ├── SoftUi.java        # 组件库本体（单文件）
│   └── package-info.java
├── example/SoftUiDemoActivity.java   # 示例页面（可直接运行的骨架）
├── CHANGELOG.md
├── LICENSE
└── README.md
```

## 集成

### 方式一：直接拷贝（最简，推荐）

把 `src/main/java/io/github/wiselyleo/softui/SoftUi.java` 拷进你工程的相同包路径即可。零依赖，不用改 Gradle。

### 方式二：git submodule + sourceSets

```bash
git submodule add https://github.com/wisely-leo/SoftUi.git third_party/SoftUi
```

```groovy
android {
    sourceSets {
        main {
            java.srcDirs += "$rootDir/third_party/SoftUi/src/main/java"
        }
    }
}
```

### 方式三：作为 Gradle 模块 / 直接构建 AAR

仓库已自带 Android Library 的 Gradle 构建（AGP 9.5.3，compileSdk 37，minSdk 26），可直接用 Android Studio 打开，或命令行构建：

```bash
./gradlew assembleRelease   # 产物：build/outputs/aar/SoftUi-release.aar
./gradlew lintRelease       # Android Lint 静态检查
```

在你的工程中引用：

```groovy
// settings.gradle
include ':SoftUi'
project(':SoftUi').projectDir = new File('../SoftUi')   // 改为实际路径

// 依赖方 build.gradle
implementation project(':SoftUi')
```

> 要求：`compileSdk >= 31`（用到 RenderEffect 等 API；运行时 API < 31 会自动降级）。

## 快速开始

完整示例见 `example/SoftUiDemoActivity.java`，核心用法：

```java
import io.github.wiselyleo.softui.SoftUi;

SoftUi.initTheme(this);  // 跟随系统深浅色

ScrollView sv = new ScrollView(this);
sv.setBackgroundColor(SoftUi.CANVAS);
LinearLayout root = new LinearLayout(this);
root.setOrientation(LinearLayout.VERTICAL);
// ...
root.addView(SoftUi.group(this, "开关"));
root.addView(SoftUi.toggle(this, "启用示例功能", true, v -> { /* callback */ }));

SoftUi.Slider slider = new SoftUi.Slider(this, 0.5f, 0f, 1f);
slider.setOnChange(v -> {});
root.addView(SoftUi.card(this, new SoftUi.Row(this, "强度", slider, false)));

root.addView(SoftUi.segmentRow(this, "模式",
        new String[]{"省电", "均衡", "性能"}, 1, i -> {}));
setContentView(sv);
```

## 组件一览

### 控件（可单独 new）

| 类 | 说明 |
|---|---|
| `SoftUi.Switch` | iOS 风格开关（自绘、按压弹性、可拖拽） |
| `SoftUi.Slider` | 数值滑块（支持步长、拖动） |
| `SoftUi.ColorSlider` | 色相滑块（HSV 彩虹条） |
| `SoftUi.SegmentedView` | 分段选择器（配合 `segmentRow` 使用） |
| `SoftUi.Card` | 圆角卡片容器（含按压组刷新） |
| `SoftUi.Row` | 设置行：标题 + 右侧控件（可带分隔线） |
| `SoftUi.TabBar` | 标签栏 |
| `SoftUi.BackdropView` | 背景（壁纸）视图 |
| `SoftUi.GlassView` / `StaticGlass` / `LiveGlass` | 毛玻璃容器 / 静态玻璃 / 实时玻璃 |

### 静态工厂 / 工具

| 方法 | 说明 |
|---|---|
| `initTheme(Context)` / `initTheme(Context, int)` / `applyTheme(boolean)` | 深浅色主题（mode：0 跟随系统、1 浅、2 深） |
| `toggle(...)` / `toggleWithDependents(...)` | 开关行 / 带折叠子项的开关 |
| `applyFold(holder, visible, animate)` | 折叠展开动画 |
| `segmentRow(c, title, labels, selected, IntCb)` | 分段选择行 |
| `group(c, title)` / `card(c, children...)` / `stack(root, children...)` | 分组标题 / 卡片 / 纵向排列 |
| `input(...)` / `colorSlider(...)` | 输入行 / 颜色滑块行 |
| `infoDialog` / `confirm` / `showPanel` / `colorPickerDialog` | 信息、确认、玻璃面板、取色对话框 |
| `dp` / `measureContentHeight` / `statusBarH` / `navBarH` | 尺寸工具 |
| `markPressable` / `pressFeedback` / `markRowGroup` | 按压反馈 |
| `blur(view, radius)` / `blurBehind(...)` / `clearBackdrop()` / `GlassSyncUnhook()` | 模糊与背景玻璃 |
| `setLogSink(LogSink)` | 注入日志实现（可选） |
| `setDialogLabels(ok, cancel, close)` | 配置内置对话框默认按钮文案（本地化，可选） |

### 日志注入（可选）

```java
SoftUi.setLogSink(new SoftUi.LogSink() {
    @Override public void log(String message) {
        Log.d("SoftUi", message);
    }
    @Override public void error(String tag, String message, Throwable t) {
        Log.e(tag, message, t);
    }
});
```

## 与原仓库的关系

- 原仓库 [ColorOS_Blur_Enhance](https://github.com/wisely-leo/ColorOS_Blur_Enhance) 保持不动
- 本仓库只包含 UI 组件（`SoftUi.java`），不含设置页业务（`SettingsActivity` / `SettingsStore` / `Adb` 等）与 LSPosed hook 代码
- 如需与 ColorOS Blur Enhance 设置页对接（SharedPreferences `blur_enhance`、`/data/local/tmp/ColorOSBlurEnhance/blur.conf`、广播 `com.wiselyleo.blurenhance.SETCONF`），参考原仓库的 `SettingsStore.java`

## 版本

- **v1.0.1** — 规范化：Gradle 构建 / Lint 修复 / 无障碍 / 可配置对话框文案（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.0.0** — 初始抽离自 ColorOS_Blur_Enhance v47.2（commit `0be499f`）：包名改为 `io.github.wiselyleo.softui`，解耦宿主日志依赖
