# SoftUi
从 [ColorOS_Blur_Enhance](https://github.com/wisely-leo/ColorOS_Blur_Enhance) 抽离出来的 Android UI 组件库（Soft 风格设置界面组件），并附带一套通用的设置页业务层。
**零第三方依赖**（运行期只用 Android SDK；单元测试用 JUnit 4），可直接拷贝或作为子模块被其他项目引用。
## 特性
- 按控件分文件：`SoftUi.java` 为库入口（主题 token / 控件工厂 / 对话框与面板转发入口 / 页面壳），毛玻璃、景深页面过渡、对话框面板三块实现拆在同包 `SoftUiGlassKit.java` / `SoftUiDepth.java` / `SoftUiDialogs.java`（对外 API 仍是 `SoftUi` 上的同名方法）；各控件是同包顶级类（`Switch.java` / `Slider.java` / `Card.java` / `GlassView.java` …），便于单独维护
- 可选设置页业务层（`io.github.wiselyleo.softui.settings`）：声明式 `SettingItem` + 持久化 `SettingsStore` + 渲染器 `SettingsPage`，键名/默认值/分组/依赖全由调用方声明，不绑定任何具体 App
- 自绘开关 `Switch`、滑块 `Slider`、色相滑块 `ColorSlider`、分段选择 `SegmentedView`
- 卡片 `Card`、设置行 `Row`、分组标题 `group`、标签栏 `TabBar`
- 顶栏与页面壳：`scrollingScreen(c, title, onBack)` 自带返回按钮，`headerF(..., left)` 支持左侧控件，`backButton` / `BackButton` 自绘返回按钮
- **预测返回（Predictive Back）**：`bindBack(view, onBack)` / `bindBack(view, anim, onBack)` 绑定系统返回，Android 14+ 支持跟手水平滑动（左边缘 1:1 跟随手指、提交后补完滑出动画再返回，可自定义 `BackAnim`），并提供 `slideIn` / `slideOut` 与之一致的进入/退出对称动画（上层页面满高滑动，动画时以采样底层页面的毛玻璃背景入场并逐渐实心化，圆角取屏幕圆角，靠面板阴影体现景深；底层页面用 `setUnderlay(view)` 登记作为毛玻璃采样源并在动画期间压暗）；所有页面过渡与组件动画均可打断（新动作 / 手势到来时从当前进度继续）；`SoftUi.BackActivity` 提供返回回调栈（`registerBack`，后注册优先）；`edgeToEdge(Activity)` 提供透明系统栏的 edge-to-edge 布局
- 通用控件：`button`（主/次/文字三种样式，可带图标）、`progress` / `ProgressView`、`divider`、`emptyState`、`textarea`（多行文本域）、`LoadingView` / `loading`（旋转加载指示）、`snackbar`（底部提示条，可带动作按钮）、`badge`（角标）、`iconRow`（图标 + 标题/副标题 + 箭头行）
- 答题 / 选项组件：`optionRow` / `OptionRow`（标记胶囊 + 选项文本，未选 / 选中 / 揭晓正确 / 揭晓选错四态，`setMode` 切换）、`numberGrid` / `NumberGrid`（数字网格，当前 / 已选 / 未选三态，可配列数与格子高度）、`statColumn`（大号数值 + 小号标签统计列）、`numberGridDialog`（答题卡 / 题号跳转玻璃面板，点击自动关闭并回调、遮罩可关闭）
- 文字效果：`FxText` / `colorText` / `glassText` / `colorGlassText`（彩色渐变文字 / 毛玻璃文字 / 彩色毛玻璃文字；三种都只作用于字形本身，清晰无描边、无胶囊底；毛玻璃文字的字形本身就是一块能透过底部画面的高斯模糊背景板（字形内填充背景底图按半径高斯模糊的采样 + 奶白底 / 玻璃高光提亮保证可读；背景默认取本窗口壁纸底图，也可用 `setBackdropSource(bitmap, view)` 指定本地底图；都拿不到时退回不透明渐变色字形），模糊半径默认 8dp，可 `setBlurRadius(dp)` 调整，滚动 / 刷新时经 `GlassSync` 实时重采样，>50dp 时按 `GlassRate` 逐步降采样帧率）
- 毛玻璃：`StaticGlass` / `LiveGlass` / `GlassView` / `blur()` / `blurBehind()`（RenderEffect，API 31+ 自动启用，低版本自动降级）；**采样帧率**：模糊半径 >50dp 后采样帧率随半径逐步降至 30fps（最低；`GlassRate`），预测返回跟手动画期间不限帧；**控件毛玻璃** `glass(view[, blurDp])` / `glassAll(root[, blurDp])`：复用既有 `StaticGlass` 与 `Card.enableGlass`，任意带圆角实心背景的控件（卡片 / 按钮 / 输入框 / 文本域 / 角标…）都能套上同一套毛玻璃（圆角、着色都从原背景换算；带重点色的控件按重点色换成对应颜色的彩色毛玻璃）
- 对话框与选择器：`infoDialog` / `confirm` / `showPanel`（玻璃面板）/ `colorPickerDialog` / `singleChoiceDialog` / `multiChoiceDialog` / `numberGridDialog` / `datePickerDialog` / `timePickerDialog` / `numberPicker`
- **GitHub 风格 Markdown**：零依赖渲染器 `SoftUiMarkdown`（ATX / Setext 标题、段落、围栏代码块、有序 / 无序 / 嵌套 / 任务列表、引用、分隔线、管道表格、粗体 / 斜体 / 删除线、行内代码、链接与图片替代文字、自动链接、简单 HTML 标签）；`markdownView(c, markdown)` 返回按当前主题 token 上色的视图，`markdownDialog(anchor, title[, subtitle], markdown, closeText[, actionText, onAction])` 一键弹出（官方滚动区自动裁剪 / 限高，链接可点击跳转）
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
│   ├── SoftUi.java        # 库入口（主题 token / 控件工厂 / 对话框与面板转发入口 / 页面壳）
│   ├── SoftUiGlassKit.java # 控件毛玻璃实现（glass / glassAll）
│   ├── SoftUiDepth.java   # 景深 / 页面过渡 / 预测返回实现
│   ├── SoftUiDialogs.java # 对话框 / 面板体系实现（infoDialog / showPanel 等）
│   ├── Switch.java        # 自绘开关
│   ├── Slider.java        # 滑块
│   ├── ColorSlider.java   # 色相滑块
│   ├── SegmentedView.java # 分段选择
│   ├── ProgressView.java  # 进度条
│   ├── LoadingView.java   # 加载指示（旋转圆弧）
│   ├── Card.java          # 卡片（支持 enableGlass）
│   ├── Row.java           # 设置行
│   ├── TabBar.java        # 标签栏
│   ├── BackButton.java    # 顶栏返回按钮
│   ├── BackActivity.java  # 返回回调栈 Activity
│   ├── Backdrop.java      # 壁纸采样源
│   ├── BackdropView.java  # 壁纸底图
│   ├── GlassView.java     # 毛玻璃基类
│   ├── StaticGlass.java   # 静态毛玻璃
│   ├── LiveGlass.java     # 动态毛玻璃
│   ├── GlassDrawable.java # 毛玻璃着色 / 描边
│   ├── GlassSync.java     # 玻璃位图同步
│   ├── Effects.java       # RenderEffect 模糊工具
│   ├── package-info.java
│   └── settings/          # 可选：通用设置页业务层
│       ├── SettingItem.java    # 设置项声明（开关/滑块/分段/文本/动作）
│       ├── SettingsStore.java  # 类型化持久化 + 默认值 + 变更监听
│       ├── SettingsPage.java   # 渲染器：分组卡片 + 依赖折叠 + 自动绑定
│       ├── UpdateChecker.java  # 检查更新：GitHub Releases + 版本号比较
│       └── package-info.java
├── src/test/java/io/github/wiselyleo/softui/            # 纯 JVM 单元测试（JUnit 4）
│   ├── GlassTintTest.java
│   └── settings/
│       ├── SettingItemTest.java
│       ├── SettingsStoreTest.java
│       └── UpdateCheckerTest.java
├── demo/                                                 # 演示 App（:demo 模块，可直接构建安装）
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/io/github/wiselyleo/softui/demo/
│       │   ├── MainActivity.java           # 入口列表 + 更换壁纸（壁纸仅首页生效）
│       │   ├── SoftUiDemoActivity.java     # 组件示例（全部控件 + 预测返回）
│       │   ├── SettingsDemoActivity.java   # 设置页业务层示例
│       │   ├── ApiListActivity.java        # API 一览（接口名 / 中文对照，可复制）
│       │   └── Wallpapers.java             # 壁纸（无 / 内置渐变 / 自选相册）持久化
│       └── res/                            # 主题 / 图标 / 字符串
├── CHANGELOG.md
├── LICENSE
└── README.md
```

## 集成

### 方式一：直接拷贝（最简，推荐）

把 `src/main/java/io/github/wiselyleo/softui/` 整个目录（含 `settings/`）拷进你工程的相同包路径即可。零依赖，不用改 Gradle。

### 方式二：git submodule + sourceSets

```bash
git submodule add https://github.com/wisely-leo/softui.git third_party/SoftUi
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
./gradlew :demo:assembleDebug   # 演示 App：demo/build/outputs/apk/debug/demo-debug.apk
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

## 演示 App

仓库自带一个可直接安装的演示 App（`applicationId io.github.wiselyleo.softui.demo`，依赖组件库）：

```bash
./gradlew :demo:assembleDebug
adb install -r demo/build/outputs/apk/debug/demo-debug.apk
```

首页三个入口：**组件示例**（顶部「外观演示」分组提供 **暗色模式** 与 **彩色背景** 开关（暗色模式写入设置页同源的主题模式并原地重建；彩色背景默认关闭，开启后页面改用彩色渐变底图并自动给本页控件套毛玻璃，便于观察各组件毛玻璃效果）；全部公开控件：开关/滑块/颜色滑块/分段/依赖折叠/主次文字危险与禁用按钮/带图标按钮/进度条/加载中/输入框与文本域/角标/图标行/信息与操作行/Row 副标题/滚轮选择/各类对话框含信息对话框（副标题+主操作、自定义内容、危险操作）、确认（含取消回调）、颜色选择器与自定义面板/TabBar/Snackbar/空状态，以及控件状态 API 演示）、**设置页业务层示例**（`SettingItem` + `SettingsStore` 自动持久化；并演示主题模式切换快照交叉淡入、检查更新（GitHub Releases + 版本比较）、更新日志 / 关于）与 **API 一览**（按分类列出 SoftUi 全部公开 API 调用接口名及中文说明，点击复制）。首页还提供 **更换壁纸**（默认无壁纸；可选「从相册选择」（`ACTION_OPEN_DOCUMENT` + 15MB 上限 + 持久读权限，保存到应用私有目录）或「内置渐变壁纸」（原默认壁纸），也可移除；**壁纸只在一级首页生效**，二级页面不注入壁纸底图，首页启用壁纸时卡片自动套毛玻璃展示效果）与 **全部控件毛玻璃** 开关（开启后各页面在构建完成后调用 `SoftUi.glassAll`，卡片 / 按钮 / 输入框 / 文本域 / 角标等控件统一套上既有 `StaticGlass` 毛玻璃，选择持久保存）。演示 App 继承 `SoftUi.BackActivity` 并在 Manifest 设置 `android:enableOnBackInvokedCallback="true"`，可直接体验预测返回（Android 14+ 跟手水平滑动、提交后补完滑出动画，透明窗口露出上一页）。

## 快速开始

完整示例见 `demo/src/main/java/io/github/wiselyleo/softui/demo/SoftUiDemoActivity.java`，核心用法：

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
| `SettingsStore` | 基于 `SharedPreferences` 的类型化读写（`getBool` / `setFloat` / `getString` …），支持默认值、`isDefault`、`reset` / `resetAll`、`addOnChange` 监听；**无参构造为内存实现**（不落盘，便于单测或预览）；另提供主题模式 `THEME_SYSTEM` / `THEME_LIGHT` / `THEME_DARK`（`getThemeMode()` / `setThemeMode(int)`，可直接配合 `SoftUi.initTheme(this, store.getThemeMode())`）与 `appVersionName(Context)` / `appVersionCode(Context)` |
| `SettingsPage` | 把 `SettingItem` 列表渲染为 SoftUi 页面：按 `group` 自动分组卡片、`dependsOn` 自动折叠、改动实时写入 store、`refresh()` 从 store 回灌界面（如“恢复默认”之后）；`Builder.back(OnClick)` 可在顶栏显示返回按钮并同时绑定系统返回（含预测返回）； 可关闭系统返回绑定 |
| `UpdateChecker` | 检查更新（复用原仓库设置页逻辑）：请求 GitHub Releases `latest` 接口，用 `extractVersionDigits` / `tagToCode` 把 tag 换算成可比较版本号（`isNewer`），`jsonStr` 不依赖 JSON 库；`check(repo, localVersion, callback)` 后台请求、主线程回调，`parse(...)` 为纯函数便于单测 |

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

> 完整示例见 `demo/src/main/java/io/github/wiselyleo/softui/demo/SettingsDemoActivity.java`。页面只在主线程使用；`dependsOn` 的依赖项会在对应开关变化时自动折叠/展开。

## 预测返回（Android 14+）
在 `AndroidManifest.xml` 的 `<application>` 上开启 `android:enableOnBackInvokedCallback="true"`，页面继承 `SoftUi.BackActivity` 并用 `SoftUi.bindBack(view, onBack)` 绑定返回动作即可（`view` detach 时自动注销）；Android 14+ 会随手指做水平滑动过渡（左边缘 1:1 跟手，提交后补完滑出动画再执行回调；demo 的二级页面使用透明窗口主题，滑动时露出上一页），取消时平滑回位，低版本自动走 `onBackPressed`。进入与退出方向对称（从右滑入 → 向右滑出），即“从哪里来回哪里去”；可用 `SoftUi.slideIn(view)` / `SoftUi.slideOut(view, end)` 复用同一套缓动。上层页面保持满高水平滑动（不缩放），入场时在内容下方叠一层采样底层页面的毛玻璃背景（低分辨率快照 + RenderEffect 高斯模糊 + 玻璃色调，类似弹窗玻璃），随进度淡出为实心背景（退场相反）；面板圆角取屏幕物理圆角（API 31+ 从 WindowInsets 读取）并带投影，靠阴影体现景深；底层页面用 `SoftUi.setUnderlay(view)` 在 onResume 登记作为毛玻璃采样源（底层不缩放，动画期间压暗）。所有过渡与组件动画可打断：新动作 / 手势到来时取消当前动画并从当前进度继续（预测返回跟手、面板入场 / 退出、折叠展开等）。`SoftUi.edgeToEdge(this)` 可让内容延伸到透明系统栏下，`SettingsPage.Builder.back(...)` 默认也会同步绑定系统返回。
```java
public class DemoActivity extends SoftUi.BackActivity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        SoftUi.initTheme(this);
        SoftUi.edgeToEdge(this);
        View page = SoftUi.scrollingScreen(this, "标题", this::finish);
        SoftUi.bindBack(page, this::finish);   // 预测返回 + 根 View 过渡动画
        setContentView(page);
    }
}
```
需要自定义过渡时实现 `SoftUi.BackAnim`（`onBackStarted` / `onBackProgressed(float)` / `onBackCancelled` / `onBackInvoked`）并调用 `bindBack(view, anim, onBack)`；`BackActivity.registerBack(...)` 支持多个返回回调按栈后注册优先。API < 33 且未继承 `BackActivity` 时 `bindBack` 为 no-op（通过 `diag` 提示）。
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
| `SoftUi.LoadingView` | 旋转加载指示（`setSizeDp` / `setStrokeDp` / `start` / `stop`，attach 自动旋转） |
| `SoftUi.BackdropView` | 背景（壁纸）视图 |
| `SoftUi.GlassView` / `StaticGlass` / `LiveGlass` | 毛玻璃容器 / 静态玻璃 / 实时玻璃 |
| `OptionRow` | 可选项行（单选 / 多选 / 判断通用，未选 / 选中 / 揭晓正确 / 揭晓选错四态 + 按压反馈） |
| `NumberGrid` | 数字网格（答题卡 / 题号跳转，当前 / 已选 / 未选三态，可配列数 / 格高） |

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
| `optionRow(c, marker, text, OnClick)` | 可选项行（四态：未选 / 选中 / 揭晓正确 / 揭晓选错，`setMode(selected, revealed, correctOption)` 切换） |
| `statColumn(c, value, label, valueColor)` | 数据统计单列（大号数值 + 小号标签，多列时配合 weight 横排） |
| `numberGrid(c, count, current, marked, IntCb)` / `numberGrid(..., columns, cellHeightDp, IntCb)` | 数字网格控件（当前 / 已选 / 未选三态，默认 5 列 / 42dp 格高） |
| `numberGridDialog(anchor, title, count, current, marked, IntCb)` | 数字网格玻璃面板（答题卡 / 题号跳转，内置滚动区限高，点击自动关闭并回调、遮罩可关闭） |
| `progress(c, value)` | 横向进度条（0..1） |
| `divider(c)` / `emptyState(c, title, subtitle)` | 分割线 / 空状态占位 |
| `infoDialog` / `confirm` / `showPanel` / `colorPickerDialog` | 信息、确认、玻璃面板、取色对话框 |
| `markdownView(c, markdown)` / `markdownDialog(anchor, title[, subtitle], markdown, closeText[, actionText, onAction])` | GitHub 风格 Markdown 渲染（`SoftUiMarkdown`，零依赖）：标题 / 列表 / 表格 / 代码块 / 引用 / 行内样式 / 链接；对话框走官方滚动区（自动裁剪 / 限高 55%） |
| `singleChoiceDialog(anchor, title, items, checked, IntCb)` / `multiChoiceDialog(anchor, title, items, checked, MultiCb)` | 单选 / 多选列表对话框 |
| `button(c, label, icon, style, cb)` / `setIcon(tv, icon, sizeDp)` | 带左侧图标的按钮 / 给 TextView 设置图标（默认 18dp） |
| `textarea(c, hint, value[, minLines], OnInput)` | 多行文本输入框（默认 3 行） |
| `colorText(c, s[, sp, colors...])` / `glassText(c, s[, sp])` / `colorGlassText(c, s[, sp, colors...])` | 文字效果控件（`FxText`）：字形横向彩色渐变 / 字形清晰 + 字形内透出底部画面的高斯模糊背景（`setBlurRadius(dp)` 可调，默认 8dp；`setBackdropSource(bitmap, view)` 可指定本地底图，默认取本窗口壁纸底图；拿不到底图退回渐变色字形；字形内奶白提亮保证可读） / 字形清晰 + 字形内彩色高斯模糊背景；无描边、无胶囊底 |
| `loading(c)` | 旋转加载指示（`LoadingView` 实例） |
| `snackbar(anchor, msg[, actionLabel, action])` | 底部提示条（约 2.5 秒自动消失，可带动作按钮） |
| `badge(c, text[, bgColor])` | 角标（默认红底白字） |
| `iconRow(c, icon, title, subtitle, cb)` | 带图标信息行（图标 + 标题/副标题 + 右箭头） |
| `datePickerDialog(c, y, m, d, DateCb)` / `timePickerDialog(c, h, m, is24h, TimeCb)` / `numberPicker(c, min, max, value, IntCb)` | 日期 / 时间 / 滚轮数字选择器 |
| `edgeToEdge(Activity)` | 沉浸式 edge-to-edge（透明系统栏、深浅色系统栏图标自适配） |
| `bindBack(view, cb)` / `bindBack(view, BackAnim, cb)` | 绑定系统返回（Android 14+ 带预测返回进度动画，默认跟手水平滑动、提交后补完滑出动画），返回 `BackHandle`（view detach 自动注销） |
| `slideIn(view)` / `slideOut(view, end)` | 二级页面进入（右侧滑入 280ms 缓动）/ 退出（向右滑出 240ms 后执行 end），与预测返回方向对称；同时带采样底层的毛玻璃背景（类似弹窗玻璃）+ 屏幕圆角 + 投影阴影的景深效果；可打断（从当前进度继续） |
| `setUnderlay(view)` | 登记底层页面（位于二级页面下方），作为动画期间毛玻璃背景的采样源（底层不缩放，动画期间压暗）；底层 Activity 在 `onResume` 调用（同时复位） |
| `SoftUi.BackActivity`（基类） | 继承后可用 `registerBack(cb[, anim])` 注册返回回调栈（后注册优先），低版本走 `onBackPressed` |
| `dp` / `measureContentHeight` / `statusBarH` / `navBarH` | 尺寸工具 |
| `markPressable` / `pressFeedback` / `markRowGroup` | 按压反馈 |
| `blur(view, radius)` / `blurBehind(...)` / `clearBackdrop()` / `GlassSyncUnhook()` | 模糊与背景玻璃 |
| `glass(view)` / `glass(view, blurDp)` | 给控件加毛玻璃背景（复用既有 `StaticGlass` / `Card.enableGlass`）：圆角与填充色从原 `GradientDrawable` 换算；带重点色（彩色填充或强调色文字）的控件按 `GLASS_ACCENT_ALPHA`（默认 0.5，半透明）着对应颜色的彩色毛玻璃，其余按 `GLASS_FILL_ALPHA`（默认 0.62）着中性色（`Card` 统一用 `GLASS_TINT`，与有壁纸时卡片自动毛玻璃的着色一致）；透明背景但带重点色文字的控件（文字按钮）也可毛玻璃化，毛玻璃化后仍保留按压反馈；返回代表该控件的视图（包了一层容器时返回容器） |
| `glassAll(root)` / `glassAll(root, blurDp)` | 递归给所有带圆角实心背景的控件（卡片 / 按钮 / 输入框 / 文本域 / 角标…）开启毛玻璃（透明背景与 `pressFeedback` 按压层自动跳过），返回处理数量；`GLASS_BLUR_DP`（默认 30dp）可调 |
| `setToggleChecked(row, v)` / `setRowValue(row, v)` / `setSegmentSelected(row, i)` | 程序化设置行内控件值（滑块会同步更新右侧数值标签） |
| `findSwitchView` / `findSlider` / `findSegmentedView` / `findEditText` | 在行/容器内查找对应控件 |
| `findTitleView(root)` / `setTitleColor(root, color)` | 查找页面壳顶栏标题 TextView / 设置标题颜色（如倒计时进入最后阶段变红） |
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
- 本仓库包含通用 UI 组件（`SoftUi.java`）与通用设置页业务层（`settings` 包：声明式骨架 + 从原仓库抽出的可复用设置业务：主题模式持久化、版本名/版本号、更新检查 `UpdateChecker`）；原仓库的 `Adb`、重启作用域、LSPosed hook 等 App 专用业务不在本仓库
- 如需与 ColorOS Blur Enhance 设置页对接（SharedPreferences `blur_enhance`、`/data/local/tmp/ColorOSBlurEnhance/blur.conf`、广播 `com.wiselyleo.blurenhance.SETCONF`），参考原仓库的 `SettingsStore.java`

## 版本
- **v1.3.31** — 修复 `numberGridDialog`（答题卡）滚动区不裁剪、数字网格溢出盖到标题 / 图例 / 关闭按钮上的问题（`showPanel` 的 `inner.clipChildren=false` 使 ScrollView 视口失效；改为外套一层默认裁剪的 `FrameLayout` 并启用滚动渐隐边，与 `addDialogContent` 一致）（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.30** — 修复多级页面（二级→三级…）过渡动画与一级→二级不一致：景深采样改按前台 Activity 顺序栈取紧邻的下一层页面，`onActivityPaused` 预抓当前 Activity 自己的页面（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.29** — 新增通用答题组件 `optionRow` / `OptionRow`（未选 / 选中 / 揭晓正确 / 揭晓选错四态，`setMode(selected, revealed, correctOption)` 切换）、`numberGrid` / `NumberGrid`（当前 / 已选 / 未选三态，可配列数 / 格子高度，点击回调 `IntCb`）、`statColumn`（大号数值 + 小号标签统计列）与 `numberGridDialog`（答题卡玻璃面板，点击自动关闭并回调、遮罩可关闭）；新增 `SUCCESS` / `WARNING` 颜色 token 与 `findTitleView` / `setTitleColor` 标题辅助 API；演示 App 组件示例与 API 一览同步登记（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.28** — 新增零依赖 GitHub 风格 Markdown 渲染器 `SoftUiMarkdown`（ATX / Setext 标题、段落、围栏代码块、列表嵌套 / 任务列表 / 续行、引用、分隔线、管道表格、粗体 / 斜体 / 删除线、行内代码、链接与图片替代文字、自动链接、简单 HTML 标签）；新增门面 `SoftUi.markdownView(c, markdown)` 与 `SoftUi.markdownDialog(anchor, title[, subtitle], markdown, closeText[, actionText, onAction])`（官方滚动区自动裁剪 / 限高，链接可点击跳转）；演示 App 设置页「更新日志」改用 `markdownDialog` 展示（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.27** — 修复 `GlassSync` 滚动监听 Hook 强引用 `ViewTreeObserver` 导致的视图树泄漏（`ViewTreeObserver` 经 `AttachInfo` 反向引用整棵视图树（含 `HOOKS` 的 key），Hook 强引用使 map 条目无法随视图回收；`Hook` 改用 `WeakReference<ViewTreeObserver>`，`hook` / `unhook` / `unhookIfDetached` 取用点先判空）；`singleChoiceDialog` 新增重载支持面板 / 选项副标题与禁用态（`SoftUi.ChoiceOption`，禁用项置灰且不可点）；`BackActivity.onBackPressed` 补 `@SuppressLint("GestureBackNavigation")` 与说明注释（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.26** — 新增文字效果控件 `FxText`（`colorText` / `glassText` / `colorGlassText`，字形渐变、无描边无胶囊底，毛玻璃文字字形清晰 + 字形内部是能透过底部画面的高斯模糊背景（默认 8dp 可调，字形内奶白提亮保证可读，`setBackdropSource` 可指定本地底图）；毛玻璃采样帧率限制（模糊半径 >50dp 逐步降至 30fps，预测返回动画例外）；拆分 `SoftUi` 门面类（`SoftUiGlassKit` / `SoftUiDepth` / `SoftUiDialogs`，对外 API 不变，3,946 → 2,165 行）；修复「有壁纸时卡片自动毛玻璃」与「全部控件毛玻璃」着色不一致（太白）；启动 / 绘制优化（GlassView tick 签名、LiveGlass 空白区跳过软件重绘、GlassSync 去重并跳过不可见层、glassAll 无壁纸短路、壁纸半屏解码、demo 偏好合并为 `softui_demo` 并自动迁移）；窗口背景改主题底色（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.25** — 面板能力补齐：`showPanel` / `infoDialog` / `confirm` 返回 `PanelHandle`，新增面板栈，面板打开时系统返回键优先关闭面板且页面不跟手位移，面板直接挂 decorView 不再新建 Dialog 窗口；`infoDialog` 支持副标题 / 主操作按钮 / 自定义内容；`Backdrop.mapping(View)` 本窗口无壁纸锚点时不再采样全局壁纸（首页壁纸不串二级页面 / 弹窗毛玻璃）；`Row.subtitle` 行副标题（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.24** — 修复返回一级页面后控件毛玻璃丢失：壁纸锚点按窗口登记（一级 / 二级页面互不串用），返回收尾时在覆盖层仍盖住页面期间同一帧内对齐并重录玻璃层，不闪烁（详见 [CHANGELOG.md](CHANGELOG.md))
- **v1.3.23** — 去掉 `onResume` 的 `refreshGlass()`（返回时闪一下）；修复点「全部控件毛玻璃」开关在触摸回调里同步重建导致的崩溃；一级页面 `onPause` 时（仍在前台）预抓带毛玻璃的窗口快照，进入二级页 / 预测返回不再洗掉一级页面控件毛玻璃（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.22** — 状态切换（主题 / 控件毛玻璃开关 / 换壁纸）改为就地重建 + 旧快照交叉淡出，不再 `recreate()` 闪烁；预测返回时用 `PixelCopy` 抓一级页面窗口快照，保留其自身毛玻璃（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.21** — 深色中性控件毛玻璃补齐（输入框 / 文案按钮等不再浅色）；下层渐进模糊改为多级固定半径不透明混合（真实模糊渐强 / 渐弱、无透明度渐变、不抖）；修复页面切换后毛玻璃偶发不恢复；修复 recreate 淡入闪白（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.20** — 一级页面模糊方向改为随覆盖度：入场渐强 / 退场渐弱；修复模糊像素颤抖（固定半径模糊覆盖层 + 只改 alpha）（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.19** — 修复 Snackbar 尺寸异常（外层改用 `GlassBox`）；NumberPicker / ColorSlider / Slider / 按钮禁用态补齐深色模式；预测返回时一级页面随进度逐渐高斯模糊（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.18** — 修复系统切换深浅色后毛玻璃「冻结」（滚动监听改为每个滚动容器各自挂一份）；Snackbar 补上毛玻璃（`LiveGlass`，同对话框面板）（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.17** — 对齐原仓库的主题 / 状态切换：系统深浅色切换统一 `recreate()` + 420ms 淡入，设置页滚动位置跨重建保留（static `sScrollY`），首页 / 组件示例重建同样淡入、不重放滑入（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.16** — `snackbar` 改为 SoftUi 组件样式（主题配色 / `RADIUS` 圆角 / 强调色动作）；修复系统切换深色模式后毛玻璃失效（壁纸锚点未布局时退回屏幕尺寸映射）（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.15** — 修复预测返回滑动时露出纯色窗口背景（应露出被压暗的上一页）；修复系统深色模式切换（`configChanges="uiMode"` + `onConfigurationChanged` 就地重建、首页也跟随设置页主题模式、状态栏图标跟随主题）（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.10** — 彩色毛玻璃改为半透明（`GLASS_ACCENT_ALPHA` 0.5）并且文字按钮也可毛玻璃化；毛玻璃化后保留按钮按压反馈；文本输入框 / 文本域圆角改为 `RADIUS` 与其它控件对齐（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.9** — 控件毛玻璃增强：带重点色（彩色填充 / 强调色文字）的控件换成对应颜色的彩色毛玻璃（`GLASS_ACCENT_ALPHA`）；按钮圆角改为 `RADIUS` 与其它控件对齐（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.8** — 所有控件支持高斯模糊：`glass()` / `glassAll()` 复用既有 `StaticGlass` / `Card.enableGlass` 给任意带圆角背景的控件套毛玻璃；设置业务层补上主题模式、版本信息与更新检查 `UpdateChecker`；演示 App 首页新增「全部控件毛玻璃」开关，设置页示例接入主题切换交叉淡入、背景图选择、检查更新等原仓库设置业务逻辑（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.7** — 一级界面动画期间压暗体现景深；所有动画可打断（页面过渡从当前进度继续、预测返回手势不跳变、折叠 / 面板入场动画可取消续播）；演示 App 新增更换壁纸（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.6** — 景深重构：二级页面满高滑动（不缩放），动画时在内容下方叠一层采样一级页面的毛玻璃背景（类似弹窗玻璃，逐渐实心化）；圆角取屏幕圆角；一级页面不再下沉，改用面板阴影体现景深（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.5** — 景深修正：去掉底层的整屏高斯模糊，只在动画过程中对二级面板做高斯模糊 + 半透明；恢复一级页面下沉景深（缩小 + 视差 + 圆角 + 压暗）并自动补深色衬底防白页；面板加投影加强立体感（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.4** — 景深优化：二级页面以高斯模糊的半透明圆角面板入场后逐渐实心化（退场相反）；底层页面改为满屏模糊 + 压暗（不再缩放，修复露出白页）；面板圆角随进度归零（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.3** — 景深（depth）：预测返回与 `slideIn` / `slideOut` 加入上层缩小 + 下层视差的景深过渡；新增 `setUnderlay(view)` 登记底层页面（演示 App 首页已接入）（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.2** — 动画优化：预测返回改为跟手滑动 + 提交后补完滑出动画 + 取消平滑回位；新增 `slideIn` / `slideOut` 与预测返回对称的进入/退出动画（从右滑入、向右滑出）；演示 App 关闭系统默认 Activity 过渡并统一滑入/滑出（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.1** — 修复：对话框列表项按压反馈左右未铺满；预测返回默认过渡改为随手指方向的水平滑动（支持左右边缘），演示 App 二级页使用透明窗口以露出上一页（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.3.0** — 预测返回支持（`bindBack` / `BackActivity` / `BackAnim` / `edgeToEdge`）、组件补齐（`textarea`、`loading`、`snackbar`、`badge`、`iconRow`、日期/时间/数字选择器、带图标按钮）、`SettingsPage.Builder.systemBack`、新增可直接安装的演示 App（`:demo` 模块）（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.2.0** — 通用组件补齐：顶栏返回按钮（`backButton` / `scrollingScreen(..., onBack)` / `headerF(..., left)`）、`button`、`progress`、`divider`、`emptyState`、单选/多选对话框，`SettingsPage.Builder.back(...)`（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.1.0** — 可维护性：新增设置页业务层（`settings` 包）、JUnit 单元测试、滑块数值标签同步（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.0.1** — 规范化：Gradle 构建 / Lint 修复 / 无障碍 / 可配置对话框文案（详见 [CHANGELOG.md](CHANGELOG.md)）
- **v1.0.0** — 初始抽离自 ColorOS_Blur_Enhance v47.2（commit `0be499f`）：包名改为 `io.github.wiselyleo.softui`，解耦宿主日志依赖
