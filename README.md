# SoftUi
从 [ColorOS_Blur_Enhance](https://github.com/wisely-leo/ColorOS_Blur_Enhance) 抽离出来的单文件 Android UI 组件库（Soft 风格设置界面组件），并附带一套通用的设置页业务层。
**零第三方依赖**（运行期只用 Android SDK；单元测试用 JUnit 4），可直接拷贝或作为子模块被其他项目引用。
## 特性
- 单文件：`io.github.wiselyleo.softui.SoftUi`（约 3300 行，核心 UI 不拆包）
- 可选设置页业务层（`io.github.wiselyleo.softui.settings`）：声明式 `SettingItem` + 持久化 `SettingsStore` + 渲染器 `SettingsPage`，键名/默认值/分组/依赖全由调用方声明，不绑定任何具体 App
- 自绘开关 `Switch`、滑块 `Slider`、色相滑块 `ColorSlider`、分段选择 `SegmentedView`
- 卡片 `Card`、设置行 `Row`、分组标题 `group`、标签栏 `TabBar`
- 顶栏与页面壳：`scrollingScreen(c, title, onBack)` 自带返回按钮，`headerF(..., left)` 支持左侧控件，`backButton` / `BackButton` 自绘返回按钮
- 通用控件：`button`（主/次/文字三种样式）、`progress` / `ProgressView`、`divider`、`emptyState`
- 毛玻璃：`StaticGlass` / `LiveGlass` / `GlassView` / `blur()` / `blurBehind()`（RenderEffect，API 31+ 自动启用，低版本自动降级）
- 对话框：`infoDialog` / `confirm` / `showPanel`（玻璃面板）/ `colorPickerDialog` / `singleChoiceDialog` / `multiChoiceDialog`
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
│   ├── package-info.java
│   └── settings/          # 可选：通用设置页业务层
│       ├── SettingItem.java    # 设置项声明（开关/滑块/分段/文本/动作）
│       ├── SettingsStore.java  # 类型化持久化 + 默认值 + 变更监听
│       ├── SettingsPage.java   # 渲染器：分组卡片 + 依赖折叠 + 自动绑定
│       └── package-info.java
├── src/test/java/io/github/wiselyleo/softui/settings/   # 纯 JVM 单元测试（JUnit 4）
│   ├── SettingItemTest.java
│   └── SettingsStoreTest.java
├── example/
│   ├── SoftUiDemoActivity.java       # 组件示例（可直接运行的骨架）
│   └── SettingsDemoActivity.java     # 设置页业务层示例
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
./gradlew assembleRelease    # 产物：build/outputs/aar/SoftUi-release.aar
./gradlew lintRelease        # Android Lint 静态检查
./gradlew testDebugUnitTest  # 单元测试（JUnit 4，纯 JVM）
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
> 整页骨架也可以用 `SoftUi.scrollingScreen(this, "标题", this::finish)`：自带毛玻璃顶栏与返回按钮，内容区通过 `SoftUi.contentOf(page)` 获取（详见示例）。


## 设置页业务层（可选）

`io.github.wiselyleo.softui.settings` 提供与具体 App 解耦的设置页骨架，三层职责清晰：

| 类 | 职责 |
|---|---|
| `SettingItem` | 声明一条设置项：`toggle` / `slider` / `segment` / `text` / `action`，可链式 `group(...)`、`dependsOn(key, expected)`、`unit(...)`、`hint(...)` |
| `SettingsStore` | 基于 `SharedPreferences` 的类型化读写（`getBool` / `setFloat` / `getString` …），支持默认值、`isDefault`、`reset` / `resetAll`、`addOnChange` 监听；**无参构造为内存实现**（不落盘，便于单测或预览） |
| `SettingsPage` | 把 `SettingItem` 列表渲染为 SoftUi 页面：按 `group` 自动分组卡片、`dependsOn` 自动折叠、改动实时写入 store、`refresh()` 从 store 回灌界面（如“恢复默认”之后）；`Builder.back(OnClick)` 可在顶栏显示返回按钮 |

```java
SettingsStore store = new SettingsStore(this, "my_settings");

SettingsPage page = SettingsPage.builder(this, "设置", store)
        .add(SettingItem.toggle("enable", "启用", true).group("通用"))
        .add(SettingItem.slider("level", "强度", 50f, 0f, 100f, 5f, "%").group("通用"))
        .add(SettingItem.segment("mode", "模式", 1, "省电", "均衡", "性能").group("高级"))
        .add(SettingItem.slider("timeout", "超时", 30f, 5f, 120f, 5f, "s")
                .group("高级").dependsOn("enable", true))
        .add(SettingItem.text("name", "名称", "", "输入名称").group("高级"))
        .back(this::finish)   // 顶栏左侧显示返回按钮（可选）
        .listener(key -> { /* 某项修改后回调（已写入 store） */ })
        .buildPage();

setContentView(page.root());

// 需要时可从 store 重新同步界面（例如恢复默认值之后）
store.resetAll();
page.refresh();
```

> 完整示例见 `example/SettingsDemoActivity.java`。页面只在主线程使用；`dependsOn` 的依赖项会在对应开关变化时自动折叠/展开。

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
| `SoftUi.BackButton` | 顶栏返回按钮（自绘「‹」、44dp 触控区、按压态） |
| `SoftUi.ProgressView` | 横向进度条（0..1，可 `setProgress`） |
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
| `scrollingScreen(c, title[, bg][, onBack])` | 整页骨架（毛玻璃顶栏 + 滚动内容），带 `onBack` 时顶栏显示返回按钮 |
| `headerF(c, title, sample[, padTop][, left])` | 毛玻璃顶栏，`left` 可放返回按钮等左侧控件（标题自动避让） |
| `backButton(c, cb)` / `backButton(c, desc, cb)` | 顶栏返回按钮（`OnClick` 回调，可自定义无障碍文案） |
| `button(c, label, cb)` / `button(c, label, style, cb)` | 通用按钮，style 取 `BUTTON_PRIMARY` / `BUTTON_SECONDARY` / `BUTTON_PLAIN` |
| `progress(c, value)` | 横向进度条（0..1） |
| `divider(c)` / `emptyState(c, title, subtitle)` | 分割线 / 空状态占位 |
| `infoDialog` / `confirm` / `showPanel` / `colorPickerDialog` | 信息、确认、玻璃面板、取色对话框 |
| `singleChoiceDialog(anchor, title, items, checked, IntCb)` / `multiChoiceDialog(anchor, title, items, checked, MultiCb)` | 单选 / 多选列表对话框 |
| `dp` / `measureContentHeight` / `statusBarH` / `navBarH` | 尺寸工具 |
| `markPressable` / `pressFeedback` / `markRowGroup` | 按压反馈 |
| `blur(view, radius)` / `blurBehind(...)` / `clearBackdrop()` / `GlassSyncUnhook()` | 模糊与背景玻璃 |
| `setToggleChecked(row, v)` / `setRowValue(row, v)` / `setSegmentSelected(row, i)` | 程序化设置行内控件值（滑块会同步更新右侧数值标签） |
| `findSwitchView` / `findSlider` / `findSegmentedView` / `findEditText` | 在行/容器内查找对应控件 |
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
- 本仓库包含通用 UI 组件（`SoftUi.java`）与通用设置页业务层（`settings` 包，只提供声明式骨架）；原仓库的 `SettingsActivity` / `SettingsStore` / `Adb` 等 App 专用业务与 LSPosed hook 代码不在本仓库
- 如需与 ColorOS Blur Enhance 设置页对接（SharedPreferences `blur_enhance`、`/data/local/tmp/ColorOSBlurEnhance/blur.conf`、广播 `com.wiselyleo.blurenhance.SETCONF`），参考原仓库的 `SettingsStore.java`

## 版本
- **v1.2.0** — 通用组件补齐：顶栏返回按钮（`backButton` / `scrollingScreen(..., onBack)` / `headerF(..., left)`）、`button`、`progress`、`divider`、`emptyState`、单选/多选对话框，`SettingsPage.Builder.back(...)`（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.1.0** — 可维护性：新增设置页业务层（`settings` 包）、JUnit 单元测试、滑块数值标签同步（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.0.1** — 规范化：Gradle 构建 / Lint 修复 / 无障碍 / 可配置对话框文案（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.0.0** — 初始抽离自 ColorOS_Blur_Enhance v47.2（commit `0be499f`）：包名改为 `io.github.wiselyleo.softui`，解耦宿主日志依赖
