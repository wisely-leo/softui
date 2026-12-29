# Changelog
## v1.3.31
修复数字网格对话框（答题卡）滚动区内容溢出、盖到标题 / 图例 / 关闭按钮上的问题：
### 修复
- 根因：`showPanel` 为按压反馈把内容容器 `inner` 设为 `clipChildren=false`，子 View 的视口裁剪由父容器标志决定 → `numberGridDialog` 直接把 `ScrollView` 加入 `inner`，滚动内容（`NumberGrid` 的 34 行数字格）不再被裁剪，超出 `min(380dp, 屏高 × 42%)` 视口后继续画到「答题卡」标题、已选统计、图例和关闭按钮上（标题先画被网格盖住，图例 / 关闭后画所以仍浮在网格上）
- 修复：`numberGridDialog` 的 `ScrollView` 外包一层默认裁剪（`clipChildren=true` / `clipToPadding=true`）的 `FrameLayout` 重新裁掉滚动视口（`addDialogContent` 同款做法），并为滚动区启用 `verticalFadingEdge`（20dp）与关闭滚动条 / 过卷效果，底部与「中文词库」类对话框一致
### 演示 App
- 版本号更新为 1.3.31（versionCode 32），首页 / 组件示例版本显示与设置页「更新日志」同步
## v1.3.30
修复多级页面（二级→三级…）过渡动画与一级→二级不一致的问题：
### 修复
- 根因：景深过渡只维护一个全局 `underlay`（底层页面）登记。二级页面不会登记自己，三级页面进入时采样到的仍是**一级页面**（甚至给一级页面叠模糊覆盖层），且 `onActivityPaused` 的窗口预抓只对全局 underlay 所属 Activity 生效，二级页面不会被预抓快照 → 三级页面动画缺少下层毛玻璃 / 压暗，和一级→二级不一致
- 新增前台 Activity 顺序栈（`BackActivity.onResume` 调用 `SoftUi.onActivityResumed` 登记，`onDestroy` 移除），并按 Activity 记录其页面根视图（`slideIn` / `slideOut` / `setUnderlay` 自动登记）；`slideIn` / `slideOut` / 预测返回的景深采样统一改走 `underlayFor(page)`：取紧邻的**下一层 Activity** 的页面，三级页面进入（采样二级页面毛玻璃 + 压暗二级页面）、三级退出、预测返回都与一级→二级一致；Activity 尚未入栈（`onCreate` 中首次 `applyDepth`）时取栈顶页面
- `onActivityPaused` 改为优先用当前 Activity 自己的页面预抓窗口快照（支持任意层级的毛玻璃快照复用）
- 兼容旧用法：`setUnderlay(view)` 全局登记保留，非 `BackActivity` 或尚未登记的页面找不到下一层时回退到全局 underlay
### 演示 App
- 版本号更新为 1.3.30（versionCode 31），首页 / 组件示例版本显示与设置页「更新日志」同步
## v1.3.29
补齐答题 / 考试类通用组件，并统一新增 API 的命名与实现约定：
### 新增组件
- 新增 `OptionRow`（可选项行，单选 / 多选 / 判断通用）：左侧标记胶囊 + 右侧选项文本，支持未选 / 选中 / 揭晓正确 / 揭晓选错四种视觉状态，`setMode(selected, revealed, correctOption)` 切换，`isSelected()` / `isRevealed()` 读取；按压 / 聚焦态用 `StateListDrawable` 反馈
- 新增 `NumberGrid`（数字网格，答题卡 / 题号跳转通用）：默认 5 列、格子高 42dp（可构造指定），当前项强调色实心 / 已选项浅强调色描边 / 未选项灰色；点击回调 `IntCb`（不自动关闭任何面板）
- 新增门面 API：`optionRow(c, marker, text, OnClick)` / `statColumn(c, value, label, valueColor)`（大号数值 + 小号标签的统计列）/ `numberGrid(c, count, current, marked, IntCb)` 及带 `columns`、`cellHeightDp` 的重载 / `numberGridDialog(anchor, title, count, current, marked, IntCb)`（官方 `showPanel` 玻璃面板，内置滚动区限高 `min(380dp, 屏高 × 42%)`，点击某项自动关闭并回调、遮罩可关闭）
- 新增公开颜色 token `SUCCESS`（绿色）与 `WARNING`（橙色）；新增页面壳标题辅助 API `findTitleView(root)` 与 `setTitleColor(root, color)`（`setTitle` 内部改为复用 `findTitleView`）
- 新组件按库约定实现：独立顶级类、`@SuppressLint("ViewConstructor")`、静态导入 `SoftUi.*` 主题 token、回调用 `OnClick` / `IntCb`、颜色全部走主题 token（`CARD_FILL` / `ACCENT` / `SUCCESS` / `DESTRUCTIVE` / `INPUT_FILL` / `TEXT_*`）
### 演示 App
- 版本号更新为 1.3.29（versionCode 30），首页 / 组件示例版本显示同步
- 组件示例新增「选项行 / 统计列 / 数字网格」分组：可交互选项行（点击选择 + 揭晓正误）、三列统计、12 格数字网格；对话框分组新增「数字网格对话框（答题卡）」
- API 一览补充 `optionRow` / `statColumn` / `numberGrid` / `numberGridDialog` / `SUCCESS` / `WARNING` / `findTitleView` / `setTitleColor` 与 `OptionRow` / `NumberGrid` 类方法
- 同步将消防刷题 App（FireQuiz）迁移到新 API 验证：`Ui.OptionRow` / `Ui.statColumn` / 手写答题卡面板 / `findViewWithTag("softui:title")` 全部改为库组件
## v1.3.28
新增 GitHub 风格 Markdown 渲染器与 Markdown 对话框入口，更新日志 / README 类内容可直接按 Markdown 展示：
### 新增 Markdown 渲染（零第三方依赖）
- 新增 `SoftUiMarkdown`：GitHub 风格 Markdown（GFM 子集）渲染器，`render(ctx, markdown)` 返回按 `SoftUi` 当前主题 token 上色的纵向视图；支持 ATX / Setext 标题、段落、围栏代码块、无序 / 有序列表（缩进嵌套 / 任务列表 / 续行）、引用、分隔线、管道表格、粗体 / 斜体 / 删除线、行内代码、链接与图片替代文字、自动链接（去尾部标点）、反斜杠转义与简单 HTML 标签（`<br>` 换行，其余忽略）；链接用强调色可点击跳转（`LinkMovementMethod`），代码块底色随深浅色主题适配
- 新增门面 API：`SoftUi.markdownView(c, markdown)` / `SoftUi.markdownDialog(anchor, title[, subtitle], markdown, closeText[, actionText, onAction])`（含 `actionColor` 重载）；内容走官方滚动内容区（自动裁剪 / 限高 55%），内容根视图打 `TAG_DIALOG_MESSAGE` 标记
- 新增单测 `SoftUiMarkdownTest`（10 项：ATX 标题 / Setext 标题 / 段落 / 围栏代码块与未闭围栏 / 引用 / 分隔线 / 列表嵌套与任务列表 / 列表续行 / 管道表格 / 空输入）
### 演示 App
- 版本号更新为 1.3.28（versionCode 29），首页 / 组件示例版本显示同步
- 设置页「更新日志」弹窗改用 `SoftUi.markdownDialog` 展示，更新日志文本改为 Markdown 版式（`##` 版本标题 + `-` 条目）
- API 一览补充 `markdownView` / `markdownDialog` / `SoftUiMarkdown`
## v1.3.27
修复 `GlassSync` 滚动监听 Hook 导致的视图树泄漏，单选对话框支持副标题与禁用态，并清理一处 lint 报错：
### 修复
- `GlassSync.Hook` 改用 `WeakReference<ViewTreeObserver>`：`ViewTreeObserver` 经 `AttachInfo` 反向引用整棵视图树（包含 `HOOKS` `WeakHashMap` 的 key），Hook 强引用它会让 map 条目永远无法随视图一起回收（值引用键泄漏），滚动容器的监听也就跟着视图树一起常驻
- `hook` / `unhook` / `unhookIfDetached` 三处取用点先 `tvoRef.get()` 判空，再移除 `OnScrollChangedListener`
- `BackActivity.onBackPressed` 补 `@SuppressLint("GestureBackNavigation")` 与说明注释（API 33+ 的返回由 `OnBackInvokedDispatcher` 接管，此重写仅在旧系统上作为兜底），不改行为
### 单选对话框
- `singleChoiceDialog` 新增重载：支持面板副标题、逐项副标题（`Row.subtitle`）与禁用态选项；新增 `SoftUi.ChoiceOption`（`title` / `subtitle` / `enabled`，`enabled=false` 置灰（`0.38` 不透明度）且忽略点击）；原 `String[]` 签名不变，内部转发到新实现
### 演示 App
- 版本号更新为 1.3.27（versionCode 28），首页 / 组件示例版本显示与设置页「更新日志」同步
- 组件示例新增「单选面板（副标题 / 禁用项）」；API 一览补 `singleChoiceDialog` 新能力与 `ChoiceOption`
## v1.3.26
启动 / 绘制性能优化，修复两种毛玻璃着色不一致，新增文字效果控件，并拆分 `SoftUi` 门面类：
### 新增文字控件（FxText，字形即高斯模糊背景板）
- 新增 `FxText`（`TextView` 子类）：`STYLE_COLOR` 彩色文字（横向多色渐变）、`STYLE_GLASS` 毛玻璃文字（字形清晰，字形内部是透出底部画面的高斯模糊背景 + 轻阴影）、`STYLE_COLOR_GLASS` 彩色毛玻璃文字（同上，带彩色玻璃着色）；三种样式都只作用于字形本身（无胶囊底 / 无外层背景 / 无描边），渐变 / 采样 shader 在 `onDraw` 按宽高与位置更新
- 「字形模糊」= 字形本身就是一块能透过底部画面的高斯模糊背景板：字形轮廓清晰，字形内部填充「字形背后背景的高斯模糊采样」——取背景底图（默认本窗口壁纸，可用 `setBackdropSource` 指定本地底图）中字形所在区域，按模糊半径缩成 1/N 位图后再按字形放大绘制（纯软件、各 API 可用），再铺奶白底提亮（`MILK_ALPHA = 0.34`）+ 玻璃高光（毛玻璃 `FROST_ALPHA = 0.45`）/ 彩色玻璃着色（彩色毛玻璃 `COLOR_TINT_ALPHA = 0.55`）；阴影加重（`SHADOW_RADIUS_DP = 4`、`SHADOW_COLOR = 0x99000000`），深色 / 花底图上字形依然清晰可读
- 字形内采样的位图 / Paint / 线性渐变按尺寸与颜色版本复用（尺寸不变不再每次 `createBitmap`），源图边界外铺不透明纯白底（不再出现半透明块），滚动重采样不产生大量垃圾
- 默认模糊半径 `FxText.DEFAULT_BLUR_DP = 8`（dp），可用 `setBlurRadius(dp)` 调整（传 0 关闭背景采样、退回不透明渐变色字形）/ `getBlurRadius()` 读取；无壁纸底图时同样退回不透明渐变色字形（`GLASS_COLORS` 白 / 银玻璃渐变、`COLOR_GLASS_COLORS` 彩色）
- 新增 `FxText.setBackdropSource(Bitmap, View)`：指定本地背景底图与承载视图（按 CENTER_CROP 铺满）作为字形内采样源；不传则用本窗口壁纸底图
- 移除上一版字形本身的 `BlurMaskFilter` 模糊与 `LAYER_TYPE_SOFTWARE` 软件绘制层（笔画不再被模糊）
- 新增工厂方法：`SoftUi.colorText(c, s[, sp[, colors...]])` / `glassText(c, s[, sp])` / `colorGlassText(c, s[, sp[, colors...]])`（默认 22sp，`FxText` 提供 `setColors(...)` / `getStyle()` / `isColorStyle()` / `isGlassStyle()` / `setBlurRadius(dp)` / `getBlurRadius()`）
- 组件示例新增「文字效果」分组：卡片自带高对比背板（`fxPlate`：彩色竖条 + 黑白棋盘格 + 圆环），并经 `setBackdropSource` 直接作为两种毛玻璃文字的采样源；下方滑块实时调模糊半径（0 ~ 24dp），API 一览同步登记
### 门面类拆分（SoftUi.java 3,946 → 2,165 行）
- 按功能域把实现拆到同包包内可见的实现类，`SoftUi` 只保留同签名转发入口，对外 API 与签名完全不变：
  - `SoftUiGlassKit`（298 行）：控件毛玻璃 —— `glass` / `glassAll` / 着色换算 / `GlassBox`
  - `SoftUiDepth`（797 行）：景深 / 页面过渡 / 预测返回 —— `setUnderlay` / `slideIn` / `slideOut` / 快照与深度动画
  - `SoftUiDialogs`（864 行）：对话框 / 面板体系 —— `infoDialog` / `confirm` / `showPanel` / 选项列表 / 日期时间选择 / 取色 / `PanelHandleImpl`
- 公开常量（`TAG_DIALOG_*` 等）与公开类型（`PanelHandle` / `PanelBuilder` / `ConfirmCb` 等）仍留在 `SoftUi`，调用方无需改动
### 修复
- 修复「有壁纸时控件自动毛玻璃」与「全部控件毛玻璃」开关下卡片着色不一致（开关路径的卡片明显更白）：`glass()` 对 `Card` 改用 `GLASS_TINT`，与首页 `Card.enableGlass(HEADER_BLUR, GLASS_TINT)` 一致
- 修复状态切换时窗口闪白：窗口背景改用主题底色 `canvas`（`values/colors.xml` 与 `values-night/colors.xml` 各一份）
### 启动 / 绘制优化
- `GlassView.doTick()` 增加签名比较（采样源 / 相对偏移 / 宽高都没变就跳过 `invalidate`）；`GlassSync.refresh()` 改为强制刷新
- `LiveGlass`：采样区完全落在内容容器空白 padding 时跳过整页 `target.draw` 软件重绘；`tickSignature()` 复用 `contentFingerprint`
- `GlassSync`：已注册玻璃层用 `WeakHashMap` O(1) 去重；`tick()` 跳过不可见玻璃层
- `SoftUi.glassAll`：无壁纸时直接短路（不再遍历整棵视图树）；调试日志加 `diagEnabled()` 守卫
- `Card.refreshPressGroup` 取消排队的重复刷新
- 演示 App：自选壁纸改为 `inSampleSize` 半屏解码（不再主线程整屏解码）
- 演示 App：三个 SharedPreferences 文件（`softui_demo_settings` / `softui_demo_wallpaper`）合并为 `softui_demo`，首次读取时自动迁移旧数据并删除旧文件
### 毛玻璃采样帧率限制（模糊半径 > 50dp）
- 新增内部策略类 `GlassRate`：模糊半径 ≤ 50dp 满帧 60fps；超过后按 `60 × 50 / radius` 随半径增大逐步降帧（60dp≈50fps、75dp≈40fps），最低 30fps（间隔 `ceil(1000 / fps)` 毫秒）
- `GlassView.doTick(force)` 接入降帧：非强制 tick 未到采样间隔时合并为一次延迟 tick（`trailingTick`），保证最终状态仍会画出来；`force=true`（主题 / 壁纸变化 `GlassSync.refresh()` 等）不受限
- 预测返回跟手动画例外：`SoftUiDepth` 在 `viewBackAnim` 的手势开始 / 取消回弹 / 提交收尾（`finishSlide` 滑出与回位）期间通过 `GlassRate.setPredictiveBackActive(true)` 不限帧，结束后恢复；`slideIn` / `slideOut` 与 Activity 销毁清理会释放占用，避免标志残留
- `FxText` 接入 `GlassSync` 实时采样：滚动 / `refreshGlass` 时按字形当前位置重新采样字形内的模糊背景（与毛玻璃控件一致，不可见时跳过），重采样频率同样受 `GlassRate` 限制（>50dp 时合并补采样）；新增单测 `GlassRateTest`（4 项），全部单测共 52 项通过
### 演示 App
- 版本号更新为 1.3.26（versionCode 27），首页 / 组件示例版本显示与设置页「更新日志」同步
- 组件示例新增「文字效果」分组；API 一览补 `colorText` / `glassText` / `colorGlassText` / `FxText` 及 `FxText.setBlurRadius` / `getBlurRadius`

## v1.3.25
弹窗（面板）能力补齐，并让面板不再依赖额外 Dialog 窗口：
### 面板句柄与返回键
- `showPanel` / `infoDialog` / `confirm` 改为返回 `PanelHandle`（`dismiss()` / `isShowing()` / `setDismissOnScrim()` / `setOnDismissListener()` / `getOverlayView()`），面板退场（点遮罩 / 返回键 / 代码关闭）时回调监听者
- 新增面板栈：`SoftUi.hasOpenPanel()` / `SoftUi.dismissTopPanel()`；`BackActivity.dispatchBack` / `onBackPressed` 返回时优先关闭最上层面板（API < 33 回退路径）
- 面板打开期间自动在宿主 Activity 窗口登记返回回调（API 33+ `OnBackInvokedDispatcher`），系统返回键优先关闭面板，关闭后注销，不再依赖宿主自己拦截
- 面板的返回回调在 API 34+ 改用 `OnBackAnimationCallback`：返回手势开始 / 进度只交给面板（页面不再跟手位移），松手即关闭面板；`BackActivity` 与 `SoftUi.bindBack` 的页面级跟手动画在面板打开时也会跳过，避免「页面和弹窗打架」
- 面板直接挂在 Activity 的 decorView 上（不创建额外的 Dialog 窗口），不会接管宿主窗口的系统栏（状态栏 / 导航栏）外观
### 对话框内容与样式
- `infoDialog` 新增带副标题与可选主操作按钮的重载：`infoDialog(anchor, title, subtitle, message, closeText, actionText, onAction)`
- `infoDialog` 新增自定义内容重载：`infoDialog(anchor, title, subtitle, View content, closeText, actionText, onAction)`（另有带 `actionColor` 的版本，非 0 时主操作按钮用「浅色填充 + 该色文字」），正文由官方滚动区承载（自动裁剪 / 限高）
- 抽出 `addDialogContent`：对话框文本消息与自定义内容共用同一个带视口裁剪的官方滚动容器
- 新增对话框组件标记：`TAG_DIALOG_TITLE` / `TAG_DIALOG_CANCEL` / `TAG_DIALOG_OK` / `TAG_DIALOG_CLOSE` / `TAG_DIALOG_MESSAGE`，调用方（无障碍 / 测试）可定位官方渲染的标题、正文与按钮
- 新增危险操作按钮样式 `SoftUi.BUTTON_DESTRUCTIVE` 与 `SoftUi.DESTRUCTIVE` 颜色
- `SoftUi.text(Context, String, float, int)` 与 `SoftUi.roundRect(...)` 改为 public，供调用方在自定义面板里拼装官方风格内容
### 壁纸按窗口隔离
- `Backdrop.mapping(View)`：传入的视图所在窗口没有登记壁纸锚点时（例如只有首页设置壁纸时的二级页面），不再退回屏幕尺寸去采样全局壁纸，避免首页壁纸串到二级页面的顶栏 / 弹窗毛玻璃底图里
### Row 副标题
- `Row.subtitle(CharSequence)` / `Row.hasSubtitle()`：行标题列改为纵向容器，支持可选副标题（`SUB_SIZE` + `TEXT_SECONDARY` + 2dp 上间距），传 null / 空串可清除
### 演示 App
- 版本号更新为 1.3.25（versionCode 26），首页 / 组件示例版本显示与设置页「更新日志」同步
- 默认壁纸移除：默认无壁纸（页面使用主题底色）；原内置渐变默认壁纸改为「更换壁纸」里的「内置渐变壁纸」可选项（另有「从相册选择」与「无壁纸（移除）」）
- 壁纸只在一级界面（首页）生效：二级页面（组件示例 / 设置页业务层示例 / API 一览）不再注入壁纸底图；首页启用壁纸时卡片自动套毛玻璃展示搭配效果；设置页业务层示例移除背景图设置项
- 组件示例补齐全部控件：危险操作按钮、禁用按钮、`setIcon`、`Row.subtitle`、`backButton`、`infoDialog`（副标题 + 主操作 / 自定义内容 / 危险操作）、`confirm` 取消回调，以及控件状态 API（`findXxx` / `setRowTitle` / `setRowValue` / `setRowEnabled` / `setSegmentSelected` / `setToggleChecked` / `measureContentHeight`）
- 组件示例顶部新增「外观演示」分组：**暗色模式** 开关（写入与设置页同源的 `theme_mode`，切换后原地重建页面）与 **彩色背景** 开关（默认关闭；开启后页面改用高饱和彩色渐变底图并自动给本页控件套毛玻璃，与首页开关无关，便于直接观察各组件的模糊 / 着色毛玻璃效果）；两个开关都通过 `page.post(this::rebuild)` 延后到下一帧重建，避免 `Switch.onTouchEvent` 同步回调里直接 `setContentView` 拆掉正在派发触摸的 View 树导致崩溃
- 新增「API 一览」页：按分类列出 SoftUi 全部公开 API 调用接口名与中文说明（点击复制），覆盖 `SoftUi` 的 88 个公开静态方法、控件类方法与设置业务层方法
### 构建 / 验证
- 库单元测试全过；demo 编译通过（`:demo:assembleDebug` 成功）

## v1.3.24
修复返回一级页面后控件毛玻璃丢失（且不引入任何闪烁）：
### 壁纸锚点按窗口登记，一级 / 二级页面互不串用
- 根因：`Backdrop.anchor` 是全库共享的静态引用。二级页面在前台时它会被改写成二级页面的 `BackdropView`（滑入 / 滑出期间还带 `translationX`），一级页面的 `GlassView` 用这个锚点算采样偏移就会错位；返回后一级页面又没有任何滚动 / 布局回调触发重算，毛玻璃就一直错位 / 丢失（v1.3.21 的 `refreshGlass()` 只是掩盖了这个问题，代价是返回时闪一下）
- 修复：`Backdrop` 新增按窗口（`DecorView`）登记的 `ANCHORS` 表与 `anchorOf(View)`；`mapping/drawInto` 增加带 `View` 的重载，`GlassView.cacheLocation()` 只取「本窗口」的锚点，本窗口未登记时退回窗口坐标并保留上次正确偏移；`BackdropView.onAttachedToWindow()` 在 attach 后按当前窗口重新登记（设置页在 `setContentView` 之前就 `setBitmap`）
### 返回时在同一帧里对齐玻璃层，不闪烁
- `SoftUi.applyDepth()` 在返回动画收尾（`cover<=0.001`）且覆盖层还在时，先 `GlassSync.refresh()` 让一级页面玻璃层重新对齐采样偏移并重录显示列表，再 `clearUnderlayBlur()` 移除覆盖层；`resetUnderlay` 同理
- 刷新发生在不透明快照仍盖住一级页面的那一帧内，用户看不到中间状态，因此返回后毛玻璃立即恢复且不闪一下
### 演示 App
- 版本号更新为 1.3.24（versionCode 25），首页 / 组件示例版本显示与设置页「更新日志」同步
### 构建 / 验证
- 库与 demo 的 Android Lint 均 0 项；单元测试 48 项全过
## v1.3.23
去掉多余的玻璃层刷新 + 修复开关点击崩溃 + 进入二级页面不再洗掉一级页面毛玻璃：
### 去掉 onResume 的 refreshGlass（消除返回时闪一下）
- v1.3.21 为「返回后毛玻璃恢复」加的 `SoftUi.refreshGlass()` 已不再需要，但它在返回时会把所有玻璃层重绘一次（闪一下）；现从首页 / 组件示例 / 设置页的 `onResume`（以及首页 `buildPage`、设置页 `rebuild`）全部移除，只保留 `setUnderlay` / `anchorBackdrop`
### 修复点「全部控件毛玻璃」开关崩溃
- 根因：`Switch.onTouchEvent` 在 `ACTION_UP` 里**同步**回调 `toggleGlass()` → `rebuild()` → `setContentView()`，把正在派发触摸事件的 View 树整棵拆掉，父容器 `ViewGroup.dispatchTouchEvent` 还拿着旧子 View 列表继续遍历 → 越界崩溃；点行正常是因为行的点击走 `View.onTouchEvent` 里的 `post(mPerformClick)`（异步，不在派发途中）
- 修复：`MainActivity.toggleGlass` 改为 `page.post(this::rebuild)`，下一帧再重建
### 进入二级页面不再清掉一级页面的控件毛玻璃
- 根因：上一版 `UnderlayBlurView` 在过渡开始时才 `PixelCopy` 抓一级页面窗口，但此时它已退到后台，这种窗口抓不到带 `RenderEffect` 的画面，于是退回软件 `View.draw()`（不渲染 GlassView 毛玻璃）→ 覆盖层一出现就把毛玻璃“洗掉”
- 修复：新增“前景预抓”——`BackActivity.onPause`（窗口仍在前台、画面完整）→ `SoftUi.onActivityPaused()` 用 `PixelCopy` 抓一张 1/2 分辨率的窗口快照（含 GlassView 毛玻璃）存起来；过渡时 `UnderlayBlurView` 优先用它填充（`fillFromPreSnapshot`）；若过渡比快照先开始，则挂起等回调（`preSnapWaiter`）；两者都没有才退回现抓（后台窗口 PixelCopy / 软件绘制）
- `UnderlayBlurView` 改用一级页面（而非上层页面）的 Context 创建
### 演示 App
- 版本号更新为 1.3.23（versionCode 24），首页 / 组件示例版本显示与设置页「更新日志」同步
### 构建 / 验证
- 库与 demo 的 Android Lint 均 0 项；单元测试 48 项全过
## v1.3.22
消除状态切换闪烁 + 预测返回期间保留一级页面毛玻璃：
### 状态切换不再闪烁
- 三个页面（首页 / 组件示例 / 设置页）的 `recreate()` 全部改为**就地重建**：先截旧页面快照 → 重新初始化主题并重建页面 → 旧快照盖在新页面上 380ms `Decelerate` 淡出；窗口不销毁重建，不再闪一下；重建后恢复滚动位置
- 首页 / 组件示例删除静态 `sFadeOnCreate` / `sScrollY`；组件示例新增 `BackHandle`，重建时先注销旧页面返回回调再给新页面 `bindBack`（避免返回动画指向废弃页面）
- 设置页同样去掉 `recreate()`（`onResume` / `onConfigurationChanged` 主题不一致均走 `rebuild()`），与首页、组件示例保持一致
- 控件毛玻璃开关、更换 / 恢复壁纸、清除背景图、主题模式切换等入口统一走 `rebuild()`；窗口背景保持 `ColorDrawable(SoftUi.CANVAS)`
### 预测返回：一级页面毛玻璃不再被“洗掉”
- 根因：`UnderlayBlurView` 用软件 `View.draw(Canvas)` 抓一级页面快照，软件绘制不渲染子控件 `GlassView` 的 `RenderEffect`，等于把一级页面的毛玻璃洗成了无模糊图
- 修复：快照改用 `PixelCopy.request(window, …)` 抓取一级页面窗口的 GPU 合成结果（保留其 `GlassView` 毛玻璃），失败才退回软件绘制；按窗口尺寸截图并按 `source` 在窗口的位置裁剪缩放到 1/2 分辨率缓冲
- 快照就绪前覆盖层 `INVISIBLE`（不遮住一级页面，也不会把自己拍进快照），就绪后 `VISIBLE`；`dispose()` 标记后回调直接返回
### 演示 App
- 版本号更新为 1.3.22（versionCode 23），首页 / 组件示例版本显示与设置页「更新日志」同步
### 构建 / 验证
- 库与 demo 的 Android Lint 均 0 项；单元测试 48 项全过
## v1.3.21
深色毛玻璃补齐 + 下层渐进模糊改为真实模糊级别渐变 + 返回后毛玻璃恢复 + 状态切换闪白修复：
### 控件深色毛玻璃
- `glassTint`：深色主题下 `INPUT_FILL` / `BTN_SUBTLE` 本身是低透明度白色，直接沿用填充色会让输入框 / 文本域 / 次按钮 / 文字按钮 / 分组操作等控件在深色下仍呈浅色玻璃（看起来没适配）；现深色下中性控件统一用深色表面色（`0xFF1C1C1E × GLASS_FILL_ALPHA`）着色，与卡片 / 对话框深色毛玻璃一致；重点色控件仍走对应颜色的彩色半透明毛玻璃
### 预测返回 / 二级页面过渡
- 去掉“透明度渐变”：`UnderlayBlurView` 不再只改整层 alpha，改为一次性快照 + 8 级固定模糊半径（0 ~ `UNDERLAY_BLUR_DP` 18dp）的预置层；按覆盖度在相邻两级之间以不透明混合切换（底层始终 alpha=1，整体始终不透明），呈现真正的模糊强度渐强 / 渐弱；模糊核固定不变 → 不会像素颤抖；压暗仍随覆盖度变化
### 一级界面毛玻璃恢复
- 修复切换二级界面后一级页面偶发无法恢复毛玻璃：当页面已脱离窗口 / Activity 正在结束时 `applyDepth` 只清理下层模糊覆盖层、不再重新挂载；`clearUnderlayBlur` 增加本窗口同源残留层扫描兜底；`BackActivity.onDestroy` 调用 `SoftUi.onActivityDestroyed()` 清理属于该 Activity 的景深动画与覆盖层并回收已 detach 的滚动监听；首页 / 组件示例 / 设置页 `onResume` 调用 `SoftUi.refreshGlass()`，首页 onResume 在重新锚定壁纸后刷新，保证从二级页返回后采样源与玻璃层立即恢复
### 状态切换闪白
- 首页窗口背景改为跟随当前主题的 `CANVAS`（`getWindow().setBackgroundDrawable(ColorDrawable(SoftUi.CANVAS))`），不再使用主题资源里固定的白色；主题 / 控件毛玻璃开关等 `recreate()` 淡入时不再闪白
### 演示 App
- 版本号更新为 1.3.21（versionCode 22），首页版本显示与设置页「更新日志」同步
### 构建 / 验证
- 库与 demo 的 Android Lint 均 0 项；单元测试 48 项全过（新增深色中性毛玻璃着色用例）
## v1.3.20
下层页面模糊方向修正 + 修复像素颤抖：
### 预测返回 / 二级页面过渡
- 方向修正：一级（下层）页面的高斯模糊改随「上层覆盖度」（`1 - q`）变化——二级界面**入场覆盖时渐强**、**退场 / 预测返回滑出时渐弱**（之前是按 q 正向变化，与直觉相反）；压暗一并并入同一覆盖层
- 修复像素颤抖：不再逐帧修改 `RenderEffect` 的模糊半径（Skia 模糊核随 sigma 量化跳变，导致边缘逐帧挪位）；改为一次性快照 + 固定模糊半径（`UNDERLAY_BLUR_DP`）的 `UnderlayBlurView` 覆盖层，动画期间只改 `alpha`（0~1），模糊核不变 → 平滑无抖；上层完全滑出（`cover <= 0.001`）或 `setUnderlay` 复位时移除并回收快照
### 演示 App
- 版本号更新为 1.3.20（versionCode 21），首页版本显示与设置页「更新日志」同步
### 构建 / 验证
- 库与 demo 的 Android Lint 均 0 项；单元测试 47 项全过
## v1.3.19
Snackbar 尺寸修复 + 控件深色模式补齐 + 预测返回一级页面渐进模糊：
### Snackbar
- 修复 Snackbar 尺寸异常（近乎撑满整屏）：外层容器原为 `FrameLayout`（`WRAP_CONTENT` 高度），而 `LiveGlass` 是 `GlassView`（FrameLayout 子类），在 AT_MOST 约束下默认 `onMeasure` 会取满可用高度，把提示条撑成满屏；现外层改用 `GlassBox`（同 `glass()`），先按非玻璃内容（内层 `bar`）算出自身高度，再让 `LiveGlass` 以最终尺寸 EXACTLY 重测
### 深色模式补齐
- `SoftUi.numberPicker`（系统 NumberPicker）：文字 / 分隔线取自 Context 主题，而 demo 的 Activity 主题恒为浅色 → 深色下滚轮文字看不清；现深色时用 `ContextThemeWrapper(android.R.style.Theme_Material)` 创建，并在 API 29+ 调 `setTextColor(TEXT_PRIMARY)`
- `ColorSlider`：轨道描边 `0x22000000` → 深色改 `0x33FFFFFF`；禁用态轨道 / 圆点改用 `DISABLED_TRACK` / `DISABLED_KNOB` 主题 token
- `Slider`：旋钮描边随深色模式（浅 `0x1F000000` / 深 `0x33000000`）
- `SoftUi.button` 次按钮 / 文字按钮禁用态底色：深色用 `0x0DFFFFFF`（浅色仍 `0x0A000000`）
### 预测返回
- 一级（下层）页面随返回手势进度逐渐高斯模糊：`applyDepth` 在原有压暗 ColorMatrix 基础上，用 `RenderEffect.createChainEffect` 串联 `createBlurEffect`，模糊半径 `UNDERLAY_BLUR_DP (18dp) × min(1, q/0.85)`，q > 0.85 线性收回 0（避免滑出后露出的页面还是虚的）；取消手势时模糊随进度回到 0；API 31+ 生效（低版本仍只有压暗）
### 演示 App
- 版本号更新为 1.3.19（versionCode 20），首页版本显示与设置页「更新日志」同步
### 构建 / 验证
- 库与 demo 的 Android Lint 均 0 项；单元测试 47 项全过
## v1.3.18
毛玻璃「冻结」修复 + Snackbar 毛玻璃：
### 毛玻璃
- 修复系统直接切换深浅色后毛玻璃「冻结」（不再随滚动刷新，只有到界面里重建 / 切换一次状态才恢复）：`GlassSync` 原来全局只挂一份滚动监听（`hooked` / `hookedTvo`），系统切换深浅色会让 demo 三个 Activity 同时 `recreate()`，后台 Activity 的 ScrollView 会把全局挂载顶掉（随后它 stop / destroy 又把挂载清掉），而前台页面已经挂过的 ScrollView 不会再重挂 → 收不到滚动回调，`relX` / `relY` 不再更新，玻璃层停在原地不随滚动刷新；现改为每个滚动容器各自挂一份监听（`WeakHashMap<View, Hook>`，随容器 detach 自动卸载），互不覆盖；`SoftUi.GlassSyncUnhook()` 改为清理已 detach 容器的监听
### Snackbar
- Snackbar 补上毛玻璃：外层 `FrameLayout` 负责圆角裁切 / 投影，内部按对话框面板 / 顶栏同一套做法加 `LiveGlass`（采样页面滚动内容 + 壁纸，`BLUR_RADIUS` / `GLASS_TINT` / `RADIUS`），进退场动画期间同步 `doTick()`；页面里找不到可采样的 ScrollView 时退回主题 `DIALOG_FILL` 纯色背景
### 演示 App
- 版本号更新为 1.3.18（versionCode 19），首页版本显示与设置页「更新日志」同步
### 构建 / 验证
- 库与 demo 的 Android Lint 均 0 项；单元测试 47 项全过
## v1.3.17
对齐原仓库（ColorOS_Blur_Enhance v47.2）的主题 / 状态切换实现：
### 状态切换
- 系统深浅色切换：设置业务逻辑示例（`SettingsDemoActivity`）由「就地重建」改为与原仓库一致的 `recreate()` + 420ms 淡入（`sFadeOnCreate`）；滚动位置通过 static `sScrollY` 跨重建保留（与原仓库 `sFadeOnCreate` / `sTab` / `sScrollY` 的做法一致）
- 首页 / 组件示例：主题变化触发 `recreate()` 后同样 420ms 淡入（之前是硬切）；组件示例重建时不重放滑入动画，仅首次进入 `slideIn`
- 首页切换「全部控件毛玻璃」/ 换壁纸 / 恢复默认壁纸等 `recreate()` 也走淡入（同原仓库换背景图 `sFadeOnCreate = true; recreate()`）
- 应用内切换「主题模式」仍是原仓库的「旧页快照 + 交叉淡入 + 恢复滚动」做法（就地 `rebuild()`，不重建 Activity）
### 演示 App
- 版本号更新为 1.3.17（versionCode 18），首页版本显示与设置页「更新日志」同步
### 构建 / 验证
- 库与 demo 的 Android Lint 均 0 项；单元测试 47 项全过
## v1.3.16
Snackbar 样式统一 + 暗色模式毛玻璃修复：
### Snackbar
- `SoftUi.snackbar` 改为与其它组件一致的样式：背景用主题 `DIALOG_FILL`（深浅色自动适配，不再写死深灰 0xE6242426）、圆角用 `RADIUS`（22dp）、文字用 `TEXT_PRIMARY`、动作文字用 `ACCENT`（按下有与按钮一致的按压反馈）；左右边距改为 `SIDE` 与卡片对齐；加 6dp 投影
### 毛玻璃
- 修复系统切换深色模式后毛玻璃失效：切主题时后台 Activity 会重建，它的新 `BackdropView` 还没测量（宽高为 0）就把全局壁纸锚点顶替了，`Backdrop.mapping()` 算不出映射尺寸导致所有玻璃层直接不画；现在锚点未布局时回退用屏幕尺寸计算映射（`GlassView.cacheLocation` 对 anchor 为空也回退到屏幕坐标），并保留原有锚点正常路径
### 演示 App
- 版本号更新为 1.3.16（versionCode 17），首页版本显示与设置页「更新日志」同步
### 构建 / 验证
- 库与 demo 的 Android Lint 均 0 项；单元测试 47 项全过
## v1.3.15
预测返回动画 + 系统深色模式切换修复：
### 预测返回
- 修复「示例设置」页预测返回 / 滑入滑出时露出的下层不是首页，而是一整块纯色空白：`SettingsDemoActivity` 给窗口设置了不透明的 `ColorDrawable(CANVAS)` 背景，把 `SecondaryTheme` 的透明窗口盖住了（滑动时看不到上一页，也没有下层压暗景深）；现删除该窗口背景覆盖，页面底色由 `scrollingScreen` 的 shell 自己画，预测返回时与「组件示例」一样露出（被压暗的）上一页
### 深色模式
- 修复系统深浅色切换：demo 三个 Activity 在 Manifest 声明 `android:configChanges="uiMode"` 并新增 `onConfigurationChanged` —— 系统切换深色模式时不重建 Activity，按当前「主题模式」重新 `initTheme`：设置页就地重建（保留滚动位置 + 交叉淡入），首页 / 组件示例在明暗有变化时 `recreate()`（不再重放滑入动画）；明暗没变则只重刷状态栏图标
- 首页 / 组件示例现在也读取设置页保存的「主题模式」（之前只 `initTheme(this)` 跟随系统，在设置页改成深色返回后首页仍是浅色）；`onResume` 发现主题与上次构建时不一致会重建
- 修复 `SoftUi.edgeToEdge` 在 `onCreate` 时 `WindowInsetsController` 为 null 导致状态栏图标深浅没设置的问题：抽出 `applyStatusBarAppearance` 并在 decor post 后补设一次（低版本同步改写 `SYSTEM_UI_FLAG_LIGHT_STATUS_BAR`）
- 组件示例的滑入动画只在首次创建时播放（重建不重放）
### 演示 App
- 版本号更新为 1.3.15（versionCode 16），首页版本显示与设置页「更新日志」同步
### 构建 / 验证
- 库与 demo 的 Android Lint 均 0 项；单元测试 47 项全过
## v1.3.14
信息对话框滚动内容裁切修复：
### 对话框
- 修复 `infoDialog` / `confirm` 的长消息设置了最大高度后，滚出视口的内容没有被裁切、直接画到标题和按钮上的问题：对话框 `inner` 为按压反馈铺满设置了 `clipChildren=false`，这会连带让消息 `ScrollView` 的子内容也不再按视口裁剪；现用一个默认裁剪的 `FrameLayout` 包住消息 `ScrollView`，把滚动视口重新裁掉（上下滚动时的淡出边缘也随之生效）
### 演示 App
- 版本号更新为 1.3.14（versionCode 15），首页版本显示与设置页「更新日志」同步
### 构建 / 验证
- 库与 demo 的 Android Lint 均 0 项；单元测试 47 项全过
## v1.3.13
对话框按压反馈修正 + 演示 App 补齐全部控件：
### 按压反馈
- 对话框列表行（单选 / 多选）按压高亮不再向上 / 下越出行范围并加圆角：之前末行会向下多出 8dp 的圆角灰条、首行向上越出，面板带标题 / 内边距时看起来是「悬空的圆角灰条」并盖住底部留白；现在只保留左右铺满到面板边缘，上下严格贴合行高（四角为直角，面板圆角由面板自身裁剪）
### 演示 App
- 组件示例补齐全部公开控件：`colorSlider` 颜色滑块、密码输入框、`toggleWithDependents` 折叠依赖、`info` / `infoSub` / `infoBlock` / `statusText`、`action` / `actionArrow` / `actionArrowBlock`、`group(带操作)`、`infoDialog` / `confirm` / `colorPickerDialog` / 自定义 `showPanel`（PanelBuilder）、`TabBar` + `attachFooter` 贴底标签栏
- 版本号更新为 1.3.13（versionCode 14），首页版本显示与设置页「更新日志」同步
### 构建 / 验证
- 库与 demo 的 Android Lint 均 0 项；单元测试 47 项全过
## v1.3.12
毛玻璃下控件尺寸修正：
### 控件毛玻璃
- 修复开启毛玻璃后按钮 / 角标等控件被撑成整行宽（未开毛玻璃时尺寸正常）：`GlassBox.onMeasure` 不再让 `GlassView` 参与自身尺寸计算（`GlassView` 是 FrameLayout，父测量为 AT_MOST 时会取满可用宽高），改为先按非玻璃子控件（被毛玻璃化的原控件）+ padding / margin 算出自身尺寸，再把玻璃层按最终尺寸 EXACTLY 测一次
- 连带修复横向行「标题 + 角标」里角标被拉宽后把标题挤没的问题
### 仓库
- 远端地址统一为 `https://github.com/wisely-leo/softui`（README submodule 地址、demo 的 REPO 常量、UpdateChecker 示例同步改小写）
### 演示 App
- 版本号更新为 1.3.12（versionCode 13），首页版本显示与设置页「更新日志」同步
### 构建 / 验证
- 库与 demo 的 Android Lint 均 0 项；单元测试 47 项全过
## v1.3.11
按钮毛玻璃修复 + 弹窗点空白关闭 + 文字对比度 + 控件按文件拆分：
### 控件毛玻璃
- 修复按钮等控件毛玻璃看不到效果：`glass()` 去掉「无内边距 FrameLayout 就地插 StaticGlass」分支（FrameLayout 在父测量为 EXACTLY 且只有一个 MATCH_PARENT 子控件时不会重新测量子控件，StaticGlass 停在 0 尺寸），改为统一包一层 `GlassBox`（`onMeasure` 里按容器最终尺寸 EXACTLY 重测玻璃层）
- 修复「文字与控件背景区分不开」：`glassTint` 改为单参，只按填充色本身是否为重点色决定彩色玻璃；「中性填充 + 强调色文字」的控件（次按钮等）不再被染成强调色，恢复中性透玻璃，文字自然可读
### 对话框
- 所有不带取消 / 确定按钮的弹窗（`infoDialog` / `singleChoiceDialog` / 无按钮的自定义 `PanelBuilder`）均支持点击空白处关闭：`dialogButton()` 给按钮打 `TAG_DIALOG_BUTTON` 标记，`showPanel` 递归检查 `hasDialogButtons(panel)`，没有按钮时给遮罩挂 dismiss 点击
### 组件拆分
- `SoftUi.java` 由 4600+ 行拆到约 3100 行（保留工厂方法 / 主题 token / 对话框 / 页面壳），19 个控件成为同包顶级类：`Switch` / `Slider` / `ColorSlider` / `ProgressView` / `LoadingView` / `Card` / `Row` / `Backdrop` / `BackdropView` / `GlassView` / `StaticGlass` / `LiveGlass` / `GlassSync` / `GlassDrawable` / `Effects` / `SegmentedView` / `BackActivity` / `BackButton` / `TabBar`
- 库内辅助方法（`text` / `roundRect` / `blend` / `fmt` / `reportError` / `schedulePressGroupRefresh`）改为包内可见，供拆出文件静态导入
- 原嵌套写法 `SoftUi.Card` / `SoftUi.BackActivity` 等改为顶层类名（`Card` / `BackActivity` 等），库内 `SettingsPage` 与 demo 已同步更新
### 演示 App
- 版本号更新为 1.3.11（versionCode 12），首页版本显示与设置页「更新日志」同步
### 构建 / 验证
- 库与 demo 的 Android Lint 均 0 项；单元测试 47 项全过
## v1.3.10
按钮毛玻璃修正 + 文本控件圆角对齐：
### 控件毛玻璃
- 彩色毛玻璃改为半透明：`GLASS_ACCENT_ALPHA` 默认 0.72 → 0.5。之前太实几乎看不出后面的模糊底图，现在能明显透出模糊背景，才像「彩色毛玻璃」
- 透明背景但带重点色文字的控件（`BUTTON_PLAIN` 文字按钮）也支持毛玻璃化（`hasGlassableBg` 增加重点色判断）
- 毛玻璃化后保留按压反馈：包裹时不再把背景直接置空，而是换成只含按压态的透明状态图（`glassPressOverlay`，圆角沿用控件自身圆角），按下仍有按压色
### 组件
- 文本控件圆角对齐其它控件：`buildInput` / `textarea` 由 12dp 改为 `RADIUS`（默认 22dp，与 `Card` / 按钮一致）
### 演示 App
- 版本号更新为 1.3.10（versionCode 11），首页版本显示与设置页更新日志同步
### 构建 / 验证
- 库与 demo 的 Android Lint 均 0 项；单元测试 47 项（`GlassTintTest` 着色断言同步改为半透明系数）
## v1.3.9
控件毛玻璃增强（重点色彩色毛玻璃）+ 按钮圆角对齐：
### 控件毛玻璃
- 带重点色的控件改为对应颜色的彩色毛玻璃：`glass()` 读取控件重点色（优先背景填充色，其次 `TextView` 文字颜色；不透明度低于 0x20 或黑白灰不算重点色），按 `GLASS_ACCENT_ALPHA`（默认 0.72）着色，色相取重点色本身；普通控件仍按 `GLASS_FILL_ALPHA`（0.62）着中性色
  - 主按钮 / 对话框填充按钮 / 角标（红底）等彩色填充控件 → 各自颜色的彩色毛玻璃
  - 次按钮等填充中性、文字用强调色的控件 → 强调色毛玻璃
- 新增包内辅助 `isAccentColor(int)` / `accentColorOf(view, fill)` / `glassTint(fill, accent)`；`GLASS_ACCENT_ALPHA` 可调
### 组件
- `button()` 圆角由 14dp 改为 `RADIUS`（默认 22dp，与 `Card` 等控件一致），毛玻璃化后不会和相邻面板圆角不一致而显得突兀
### 演示 App
- 版本号更新为 1.3.9（versionCode 10），设置页「更新日志」同步
### 构建 / 验证
- 库与 demo 的 Android Lint 均 0 项；单元测试 47 项（新增 `GlassTintTest` 6 项）
## v1.3.8
所有控件支持高斯模糊（复用既有毛玻璃体系）+ 设置业务逻辑补齐：
### 控件毛玻璃（复用 StaticGlass / Card.enableGlass）
- 新增 `glass(view)` / `glass(view, blurDp)`：给控件铺毛玻璃背景，直接复用仓库既有 `StaticGlass`（采样壁纸 + RenderEffect 高斯模糊 + `GlassDrawable` 着色/描边），不再另写一套软件模糊
  - `Card` → 走既有 `Card.enableGlass(radiusDp, tint)`（与原仓库设置页的卡片毛玻璃同一路径）
  - 无内边距的 `FrameLayout` → 在 index 0 插入 `StaticGlass`
  - 其它控件（按钮 / 输入框 / 文本域 / 角标…）→ 包一层毛玻璃容器，并沿用原 `LayoutParams`（含 LinearLayout weight / gravity / margin）
  - 圆角取原背景 `GradientDrawable` 的 cornerRadius（换算 dp），着色取原背景色按 `GLASS_FILL_ALPHA`（默认 0.62）换算
- 新增 `glassAll(root)` / `glassAll(root, blurDp)`：递归给页面里所有带圆角实心背景的控件开启毛玻璃；透明背景、`pressFeedback` 按压层与已有玻璃层自动跳过，返回处理数量
- `GLASS_BLUR_DP`（默认 30dp，与 `HEADER_BLUR` 相同）可调
### 设置业务层（从原仓库 SettingsActivity / SettingsStore 复用）
- `SettingsStore`：新增主题模式 `THEME_SYSTEM` / `THEME_LIGHT` / `THEME_DARK`、`KEY_THEME_MODE`、`getThemeMode()` / `setThemeMode(int)`（可直接配合 `SettingItem.segment(...)` 声明为设置项）；新增 `appVersionName(Context)` / `appVersionCode(Context)`
- 新增 `UpdateChecker`：GitHub Releases latest 检查 + 版本号比较（`extractVersionDigits` / `tagToCode` / `isNewer` / `jsonStr` / `parse` / `fetch` / `check`），不引入 JSON 库，回调切回主线程
### 演示 App
- 首页「外观」新增「全部控件毛玻璃」开关（`DemoPrefs` 持久化）：开启后首页 / 组件示例 / 设置页在构建完成后调用 `SoftUi.glassAll` 给所有控件套毛玻璃
- 设置页业务层示例接入原仓库可用的设置业务逻辑：主题模式（跟随系统 / 浅色 / 深色，切换时快照交叉淡入 380ms 并恢复滚动）、背景图（系统文档选择器 + 15MB 上限 + 持久读权限 + 应用私有目录，选中后卡片按原仓库做法 `enableGlass(HEADER_BLUR, GLASS_TINT)` 开启毛玻璃）、检查更新、更新日志 / 关于对话框
- 首页「更换壁纸」改用 `ACTION_OPEN_DOCUMENT`（无需存储权限）并限制 15MB；未选择壁纸时仍用内置渐变默认壁纸兜底
- 版本号更新为 1.3.8（versionCode 9）
### 构建 / 验证
- 库与 demo 的 Android Lint 均 0 项；单元测试 41 项（新增 `UpdateCheckerTest` 12 项、`SettingsStore` 主题模式 3 项）
## v1.3.7
景深压暗回归 + 动画可打断 + 演示 App 更换壁纸：
### 页面过渡
- 一级界面（`setUnderlay` 登记的下层页面）在动画期间重新压暗（最大 24%，随上层滑出恢复亮度），保持满屏不缩放、不做视差；与上层毛玻璃面板 + 阴影一起体现景深
- 所有页面过渡动画可打断：`slideIn` 若页面已在滑出 / 滑入中途则从当前进度继续（时长按剩余进度缩短）；预测返回手势开始时从页面当前进度开始跟手，不再跳回起点；被手势 / 新动画打断后，挂起的 `post` 不再启动旧动画
### 组件动画可打断
- `applyFold`：折叠 / 展开中途被反向操作打断时不再执行收尾（保持当前高度，从当前高度继续）
- 弹窗面板：入场动画可被 `dismiss` 打断（取消入场并从当前位置继续滑出 / 淡出），重复 dismiss 去重；IME 边距动画可打断（取消上一个并从当前边距继续）
### 演示 App
- 新增「更换壁纸」：从相册选图（按屏幕尺寸降采样避免 OOM）保存到应用私有目录，作为首页 / 组件示例 / 设置页业务层示例的毛玻璃背景底图（顶栏与二级面板毛玻璃随之变化），可恢复默认壁纸
- 版本号更新为 1.3.7（versionCode 8）
## v1.3.6
景深过渡重构（毛玻璃面板 + 屏幕圆角 + 阴影景深）：
### 页面过渡
- 入场 / 退场不再缩放：上层页面始终满高、仅水平滑动（修复上下留边的突兀感）
- 面板背景改为类似弹窗组件的毛玻璃：动画期间在页面内容之下插入 DepthGlassView，采样一级页面绘制 1/4 分辨率快照，并用 RenderEffect 做高斯模糊（18dp）+ GLASS_TINT 着色，按屏幕坐标对齐；随进度淡出为实心背景，停稳后移除（静止时无任何模糊）
- 面板圆角取屏幕物理圆角（WindowInsets.getRoundedCorner，API 31+ 读取，低版本回退 24dp）；停稳时取消裁剪
- 一级界面不再下沉：去掉缩放、视差、压暗与深色衬底；景深改由上层面板的 elevation 投影（0 → 14dp）投在下一级页面上体现
- 上层页面内容保持清晰（不再整体模糊 / 半透明）
### 演示 App
- 版本号更新为 1.3.6（versionCode 7）
## v1.3.5
景深修正（仅面板高斯模糊 + 一级页面下沉 + 面板投影）：
### 页面过渡
- 去掉下层（一级页面）的整屏高斯模糊：只在动画过程中对二级页面面板做高斯模糊 + 半透明，结束后 RenderEffect 置空（静止时无模糊）
- 恢复一级页面的下沉景深：随进度缩小（0.94 → 1）+ 左移视差（-3% 宽）+ 圆角（22dp → 0）+ 压暗（24%）
- `setUnderlay` 自动在底层页面下方插入一层深色衬底（60% 黑），修复一级界面缩小后范围外露出白页的问题
- 二级面板叠加投影（elevation 0 → 10dp 随进度），加强立体感
- API 31+ 使用 RenderEffect；低版本自动降级（无模糊，仅位移 + 缩放 + 透明度）
### 演示 App
- 版本号更新为 1.3.5（versionCode 6）
## v1.3.4
景深（depth）优化：玻璃面板入场 + 底层模糊压暗：
### 页面过渡
- 保持原有入场 / 退场水平滑动动画（方向、时长、缓动与跟手逻辑不变）
- 二级页面入场时以高斯模糊的半透明面板形态出现（模糊 14dp、不透明度 0.45 → 1），随进度逐渐实心化；退场为逆过程
- 面板带圆角（22dp → 0），通过 Outline 裁剪并随进度归零，与满屏边缘对齐，解决圆角对不上的问题
- 底层页面不再缩放 / 平移（修复一级界面范围外露出白页的问题），改为保持满屏并叠加高斯模糊（8dp）+ 压暗（28%），随上层退开逐渐恢复
- API 31+ 使用 RenderEffect；低版本自动降级为位移 + 缩放 + 透明度过渡
### 演示 App
- 版本号更新为 1.3.4（versionCode 5）
## v1.3.3
景深（depth）过渡效果：
### 预测返回 / 页面过渡
- 默认预测返回与 `slideIn` / `slideOut` 加入景深：上层页面随滑动缩小（1 → 0.92）并右移；下层页面从缩小（0.94）/ 左偏（-3% 宽度）状态视差复位，形成前后层次
- 新增 `SoftUi.setUnderlay(View)` 登记下层页面（通常在底层 Activity 的 `onResume` 调用，同时复位其缩放 / 位移）
- 内部改用 `ValueAnimator` 同步驱动上下两层的景深变换；手势取消回弹与提交补完动画同样带景深
### 演示 App
- `MainActivity` 在 `onResume` 登记首页为底层页面，二级页面滑入 / 滑出 / 预测返回时首页同步做景深视差
- 版本号更新为 1.3.3（versionCode 4）
## v1.3.2
预测返回与二级页面过渡动画优化：
### 预测返回
- 默认 `viewBackAnim` 改为跟手：左边缘手势按 `BackEvent.getTouchX()` 1:1 跟随手指右滑，右边缘手势按 smoothstep 缓动右滑
- `BackAnim` 新增 `onBackProgressed(float progress, int swipeEdge, float touchX)` 默认重载与 `onBackInvoked(Runnable invoke)` 收尾钩子（旧实现自动兼容）
- 手势提交后先补完剩余滑出动画再执行返回回调（不再瞬间消失）；若回调未 `finish()` 则自动平滑滑回；取消手势用缓动动画回位
- `BackActivity.dispatchBack()` / `onBackPressed()` 统一经 `onBackInvoked(Runnable)` 执行回调
### 进入 / 退出对称动画
- 新增 `SoftUi.slideIn(View)`（右侧 280ms 缓入）与 `SoftUi.slideOut(View, Runnable)`（向右 240ms 缓出后执行回调），与预测返回方向一致，遵循“从哪里来回哪里去”
- 演示 App 两个二级页面统一 `slideIn` 进入、顶栏返回按钮 `slideOut` 后 finish；预测返回默认动画同样向右滑出
- 演示 App 主题关闭系统默认 Activity 窗口过渡（`NoWindowAnimation`），避免与页面动画叠加而生硬；二级页面透明窗口继续露出上一页
- versionCode 3 / versionName 1.3.2
## v1.3.1
修复与体验改进：
### 按压反馈
- 按压反馈水平扩展量改为读取父容器内边距（`pressHorizontalInsets`），对话框列表（单选/多选）按组应用首尾圆角并左右铺满到面板边缘；修复此前固定 16dp 导致对话框中两侧留 6dp 未填充的问题
- 对话框 `showPanel` 的 inner 允许子视图绘出 padding（`setClipChildren(false)` / `setClipToPadding(false)`），并按行组计算按压圆角
### 预测返回
- 默认 `viewBackAnim` 由缩放 + 淡出改为水平滑动：`translationX = ±width × progress`，并根据 API 34+ `BackEvent.getSwipeEdge()` 决定方向（左边缘向右滑出，右边缘向左滑出）
- `BackAnim` 新增带 `swipeEdge` 的默认重载 `onBackStarted(int)` / `onBackProgressed(float, int)`，旧实现自动兼容
- 手势取消时平滑回位；回调里 `finish()` 时保留滑出位置避免闪回，未 finish 时自动复位
### 演示 App
- `SoftUiDemoActivity` / `SettingsDemoActivity` 使用透明窗口主题 `SecondaryTheme`（`windowIsTranslucent` + 透明背景），预测返回滑动时露出上一页
- 版本号更新为 1.3.1
## v1.3.0
预测返回支持、组件补齐与演示 App（向后兼容，仅新增 API）：
### 预测返回（Predictive Back）
- 新增 `SoftUi.BackActivity` 基类：API 33+ 通过 `OnBackInvokedDispatcher` 接管系统返回，API 34+ 接收 `OnBackAnimationCallback` 的手势进度，API < 33 走 `onBackPressed()`；`registerBack(OnClick)` / `registerBack(OnClick, BackAnim)` 维护返回回调栈（后注册优先）
- 新增 `BackHandle`（`unregister()`）与 `BackAnim`（`onBackStarted` / `onBackProgressed(float)` / `onBackCancelled` / `onBackInvoked`）
- 新增 `findActivity(Context)`、`bindBack(View, OnClick)`、`bindBack(View, BackAnim, OnClick)`：绑定系统返回并返回 `BackHandle`，view detach 时自动注销；未指定动画时对 view 使用默认缩放（0.92）+ 淡出（0.65）过渡
- 新增 `edgeToEdge(Activity)`：透明状态栏/导航栏、内容延伸到系统栏后（`setDecorFitsSystemWindows(false)`），自动适配深浅色系统栏图标并兼容 API 26+
- `SettingsPage.Builder.back(OnClick)` 现在同步绑定系统返回；新增 `Builder.systemBack(boolean)` 可关闭（默认开启）

### 通用组件
- `textarea(c, hint, value, OnInput)` / `textarea(c, hint, value, minLines, OnInput)`：多行文本输入框（默认 3 行）
- `LoadingView` / `loading(c)`：旋转加载指示（`setSizeDp` / `setStrokeDp` / `start` / `stop`，attach 自动旋转）
- `snackbar(anchor, message)` / `snackbar(anchor, message, actionLabel, OnClick)`：底部提示条约 2.5 秒自动消失，可带动作按钮
- `button(c, label, icon, style, OnClick)` 带图标重载、`setIcon(TextView, Drawable, sizeDp)`
- `badge(c, text)` / `badge(c, text, bgColor)`：角标
- `iconRow(c, icon, title, subtitle, OnClick)`：带图标的可点击信息行
- `datePickerDialog(...)` / `timePickerDialog(...)` / `numberPicker(...)`，新增 `DateCb` / `TimeCb` 接口

### 演示 App
- 新增 `:demo` 模块（`applicationId io.github.wiselyleo.softui.demo`），包含 `MainActivity` / `SoftUiDemoActivity` / `SettingsDemoActivity`，可直接 `./gradlew :demo:assembleDebug` 构建安装
- 原 `example/` 目录的两个示例页迁入 `demo/` 模块（包名改为 `io.github.wiselyleo.softui.demo`），`example/` 已删除
- 演示 App 继承 `SoftUi.BackActivity` 并设置 `android:enableOnBackInvokedCallback="true"`，可体验 Android 14+ 预测返回跟手过渡

### 构建 / 验证
- 新增组件均带 API 级别守卫并通过 Android Lint（库与 demo 均 0 项）
- `./gradlew assembleRelease lintRelease testDebugUnitTest :demo:assembleDebug :demo:assembleRelease :demo:lintRelease` 全部通过（单元测试 26 项）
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
