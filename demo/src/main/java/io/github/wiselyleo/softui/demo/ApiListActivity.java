/*
 * SoftUi demo app
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui.demo;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.List;

import io.github.wiselyleo.softui.BackActivity;
import io.github.wiselyleo.softui.Row;
import io.github.wiselyleo.softui.SoftUi;

/**
 * API 一览：按分类列出 SoftUi 全部公开 API 调用接口名及中文对照说明。
 * 点击任意一行可把接口名复制到剪贴板。
 */
public class ApiListActivity extends BackActivity {
    private View page;
    /** 当前页面构建时的主题明暗（用于主题变化后判断是否重建）。 */
    private boolean builtDark;
    /** 就地重建时的旧页面截图：盖在新页面上淡出，避免闪烁。 */
    private Bitmap fadeSnapshot;
    /** 就地重建后要恢复的滚动位置。 */
    private int restoreScrollY = -1;
    /** 返回栈句柄：重建页面时先注销旧页面，避免返回动画指向已废弃的页面。 */
    private SoftUi.BackHandle backHandle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SoftUi.initTheme(this, DemoPrefs.themeMode(this));
        builtDark = SoftUi.DARK;
        SoftUi.edgeToEdge(this);
        buildPage(savedInstanceState == null);
    }

    private void buildPage(boolean animateSlideIn) {
        page = SoftUi.scrollingScreen(this, "API 一览", this::close);
        LinearLayout root = SoftUi.contentOf(page);
        if (root == null) return;
        root.addView(SoftUi.card(this,
                SoftUi.infoBlock(this, "完整 API 清单",
                        "按分类列出 SoftUi 全部公开 API 调用接口名及中文说明（同名重载合并列出）"),
                SoftUi.statusText(this, "共 " + countItems()
                        + " 项：入口 / 页面壳 / 基础控件 / 状态 API / 毛玻璃 / 对话框 / 常量 / 控件类方法 / 设置业务层")));
        for (Group g : GROUPS) {
            root.addView(SoftUi.group(this, g.name));
            List<View> rows = new ArrayList<>();
            for (String[] kv : g.items) {
                final String api = kv[0];
                Row row = new Row(this, api, null, false)
                        .subtitle("中文：" + kv[1]);
                row.setClickable(true);
                row.setFocusable(true);
                SoftUi.markPressable(row);
                row.setOnClickListener(v -> copyApi(api));
                rows.add(row);
            }
            root.addView(SoftUi.card(this, rows.toArray(new View[0])));
        }
        // 全部控件毛玻璃（来自首页开关）
        DemoPrefs.applyGlass(this, root);
        setContentView(page);
        if (backHandle != null) backHandle.unregister();
        // 系统返回 / 预测返回手势与返回按钮同一行为
        backHandle = SoftUi.bindBack(page, this::finish);
        if (animateSlideIn) {
            SoftUi.slideIn(page);
        } else {
            int y = restoreScrollY;
            restoreScrollY = -1;
            if (y > 0) {
                final int target = y;
                page.post(() -> SoftUi.scrollToY(page, target));
            }
            if (fadeSnapshot != null) {
                crossFade(fadeSnapshot);
                fadeSnapshot = null;
            }
        }
    }

    /** 点击行：把接口名复制到剪贴板。 */
    private void copyApi(String api) {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("SoftUi API", api));
            SoftUi.toast(this, "已复制：" + api);
        } catch (Throwable t) {
            SoftUi.toast(this, "复制失败");
        }
    }

    @Override protected void onResume() {
        super.onResume();
        if (SoftUi.resolveDark(this, DemoPrefs.themeMode(this)) != builtDark) {
            rebuild();
        }
    }

    @Override public void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        int mode = DemoPrefs.themeMode(this);
        boolean targetDark = SoftUi.resolveDark(this, mode);
        if (targetDark != builtDark) {
            rebuild();
        } else {
            SoftUi.initTheme(this, mode);
            SoftUi.edgeToEdge(this);
        }
    }

    /** 就地重建页面：先截旧页面截图，重建后盖在新页面上淡出（不销毁窗口、不闪烁）。 */
    private void rebuild() {
        fadeSnapshot = snapshotView(page);
        restoreScrollY = SoftUi.scrollY(page);
        SoftUi.initTheme(this, DemoPrefs.themeMode(this));
        builtDark = SoftUi.DARK;
        SoftUi.edgeToEdge(this);
        buildPage(false);
    }

    /** 顶栏返回按钮：向右滑出（与预测返回方向一致）后关闭页面。 */
    private void close() {
        if (page == null) { finish(); return; }
        SoftUi.slideOut(page, this::finish);
    }

    private Bitmap snapshotView(View v) {
        try {
            if (v == null || v.getWidth() <= 0 || v.getHeight() <= 0) return null;
            Bitmap bmp = Bitmap.createBitmap(v.getWidth(), v.getHeight(),
                    Bitmap.Config.ARGB_8888);
            Canvas cv = new Canvas(bmp);
            v.draw(cv);
            return bmp;
        } catch (Throwable t) {
            return null;
        }
    }

    private void crossFade(Bitmap snapshot) {
        if (!(page instanceof ViewGroup) || snapshot == null || snapshot.isRecycled()) return;
        final ViewGroup shell = (ViewGroup) page;
        final ImageView mask = new ImageView(this);
        mask.setImageBitmap(snapshot);
        mask.setScaleType(ImageView.ScaleType.FIT_XY);
        mask.setAlpha(1f);
        shell.addView(mask, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        mask.animate().alpha(0f).setDuration(380)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .withEndAction(() -> shell.removeView(mask))
                .start();
    }

    // ---- API 清单数据 ----

    private static final class Group {
        final String name;
        final String[][] items;
        Group(String name, String[][] items) { this.name = name; this.items = items; }
    }

    /** 构建一组「接口名 / 中文说明」条目。 */
    private static Group g(String name, String... kv) {
        int n = kv.length / 2;
        String[][] items = new String[n][2];
        for (int i = 0; i < n; i++) {
            items[i][0] = kv[i * 2];
            items[i][1] = kv[i * 2 + 1];
        }
        return new Group(name, items);
    }

    private static int countItems() {
        int n = 0;
        for (Group g : GROUPS) n += g.items.length;
        return n;
    }

    private static final Group[] GROUPS = new Group[] {
        g("入口 / 主题 / 全局配置",
            "setLogSink", "注入日志接收器（不注入则调试日志静默）",
            "setDialogLabels", "设置对话框默认按钮文案（确定 / 取消 / 关闭）",
            "setGlobalPressFill", "设置全局按压高亮色（传 null 恢复默认）",
            "initTheme", "初始化深浅色主题（跟随系统 / 浅色 / 深色）",
            "resolveDark", "解析主题模式在当前系统下是否为深色",
            "applyTheme", "直接应用浅色或深色主题 token",
            "edgeToEdge", "透明系统栏 + edge-to-edge 布局",
            "dp", "dp 转 px",
            "statusBarH", "状态栏高度（px）",
            "navBarH", "导航栏高度（px）",
            "measureContentHeight", "测量视图内容高度（px）"),
        g("页面壳 / 导航 / 返回",
            "scrollingScreen", "创建滚动页面壳（毛玻璃标题栏 + 返回按钮 + 内容区）",
            "contentOf", "取页面壳的内容 LinearLayout",
            "attachFooter", "给页面壳挂底部栏（如 TabBar）",
            "scrollerOf", "取页面壳的 ScrollView",
            "scrollToTop", "滚动回顶部",
            "scrollY", "当前滚动位置（px）",
            "scrollToY", "滚动到指定位置（px）",
            "headerF", "创建毛玻璃顶栏（可带左侧控件）",
            "backButton", "创建自绘返回按钮",
            "bindBack", "绑定系统返回 / 预测返回手势",
            "setUnderlay", "登记底层页面（供毛玻璃采样）",
            "slideIn", "二级页面从右滑入动画",
            "slideOut", "二级页面向右滑出动画",
            "findActivity", "从视图查找宿主 Activity",
            "setTitle", "设置页面壳标题栏文案",
            "findTitleView", "在页面壳中查找顶栏标题 TextView（带 softui:title tag）",
            "setTitleColor", "设置页面壳顶栏标题颜色（如倒计时变红）",
            "stack", "把多个视图纵向放入 LinearLayout",
            "BackActivity", "返回回调栈 Activity 基类"),
        g("基础控件 / 行",
            "card", "圆角卡片容器（可开启毛玻璃）",
            "group", "分组标题（可带右侧操作按钮）",
            "toggle", "开关行（可带回调）",
            "toggleWithDependents", "带依赖折叠项的开关行",
            "applyFold", "展开 / 折叠依赖项（带动画）",
            "divider", "水平分割线",
            "badge", "角标（默认红底白字，可自定义底色）",
            "emptyState", "空状态占位（标题 + 副标题）",
            "text", "创建指定字号 / 颜色的 TextView",
            "optionRow", "可选项行（单选 / 多选 / 判断通用）：标记胶囊 + 选项文本，支持未选 / 选中 / 揭晓正确 / 揭晓选错四态",
            "numberGrid", "数字网格控件（当前 / 已选 / 未选三态），可指定列数与格子高度",
            "statColumn", "数据统计单列（上方大号数值 + 下方小号标签）",
            "colorText", "彩色渐变文字控件（FxText，字形横向多色渐变）",
            "glassText", "毛玻璃文字控件（字形清晰，字形内部是透出底部画面的高斯模糊背景 + 奶白提亮 / 轻阴影，无描边）",
            "colorGlassText", "彩色毛玻璃文字控件（字形清晰，字形内部是带彩色着色的高斯模糊背景 + 奶白提亮 / 轻阴影，无描边）",
            "FxText", "文字效果控件（STYLE_COLOR / STYLE_GLASS / STYLE_COLOR_GLASS）",
            "FxText.setBlurRadius", "设置毛玻璃文字字形内高斯模糊背景的模糊半径（dp，默认 8，传 0 关闭并退回渐变字形）",
            "FxText.getBlurRadius", "读取毛玻璃文字当前字形内高斯模糊背景的模糊半径（dp）",
            "FxText.setBackdropSource", "指定毛玻璃文字采样用的本地背景底图与承载视图（按 CENTER_CROP 铺满；不传则用本窗口壁纸底图）",
            "roundRect", "创建圆角矩形背景 drawable",
            "button", "按钮（主 / 次 / 文字 / 危险样式，可带图标）",
            "setIcon", "给 TextView 设置左侧图标",
            "input", "单行输入框行（可指定输入类型）",
            "textarea", "多行文本域",
            "slider", "滑块行",
            "colorSlider", "色相滑块",
            "segmentRow", "分段选择行",
            "numberPicker", "滚轮数字选择器",
            "progress", "确定进度条",
            "loading", "旋转加载指示",
            "info", "信息行（标题 + 右侧值）",
            "infoSub", "信息行（标题 + 副标题 + 右侧内容）",
            "infoBlock", "信息块（标题 + 说明，可点击）",
            "statusText", "状态 / 辅助说明文字",
            "action", "可点击操作行（右侧自定义视图）",
            "actionArrow", "带箭头的操作行",
            "actionArrowBlock", "带副标题与箭头的操作块",
            "iconRow", "图标 + 标题 / 副标题 + 箭头行",
            "link", "可点击文字链接行",
            "TabBar", "底部标签栏（配合 attachFooter）"),
        g("状态 / 查询 / 交互 API",
            "markPressable", "给视图标记可按压（统一按压反馈）",
            "markRowGroup", "标记行组（按压高亮按组刷新）",
            "pressFeedback", "手动挂载按压反馈（可指定颜色 / 圆角）",
            "findSwitchView", "在视图树里查找 Switch",
            "findSlider", "在视图树里查找 Slider",
            "findColorSlider", "在视图树里查找 ColorSlider",
            "findSegmentedView", "在视图树里查找 SegmentedView",
            "findEditText", "在视图树里查找 EditText",
            "setToggleChecked", "设置开关行选中状态（可选是否触发回调）",
            "setSegmentSelected", "设置分段行选中项",
            "setRowTitle", "修改行标题",
            "setRowValue", "设置滑块行的值",
            "setRowEnabled", "启用 / 禁用整行（含透明度）",
            "Row", "设置行容器（subtitle / hasSubtitle / indent 等）",
            "Card", "卡片容器（enableGlass 开启毛玻璃）",
            "Switch", "自绘开关控件"),
        g("毛玻璃 / 壁纸",
            "glass", "给单个控件套毛玻璃背景",
            "glassAll", "递归给 root 下所有可毛玻璃控件套毛玻璃（返回处理数量）",
            "blur", "给视图自身加实时模糊（RenderEffect，API 31+）",
            "blurBehind", "在目标视图背后采样指定视图并模糊",
            "refreshGlass", "刷新当前窗口玻璃层",
            "clearBackdrop", "清除全局壁纸锚点",
            "GlassSyncUnhook", "解除玻璃层同步钩子（清理用）",
            "BackdropView", "壁纸底图视图（setBitmap）",
            "StaticGlass", "静态毛玻璃视图",
            "LiveGlass", "动态毛玻璃视图（跟随滚动采样）"),
        g("对话框 / 面板 / 提示",
            "infoDialog", "信息对话框（基础 / 副标题+主操作 / 自定义内容 / 危险操作）",
            "confirm", "确认对话框（可带取消回调）",
            "singleChoiceDialog", "单选列表 / 面板对话框（可选面板副标题、选项副标题与禁用态）",
            "ChoiceOption", "单选面板选项（标题 / 副标题 / 禁用态）",
            "markdownDialog", "Markdown 对话框（GitHub README / Release 风格渲染，滚动区自动裁剪限高）",
            "markdownView", "把 Markdown（GitHub README 风格）渲染为 SoftUi 主题风格视图",
            "SoftUiMarkdown", "GitHub 风格 Markdown 渲染器（零第三方依赖）",
            "multiChoiceDialog", "多选列表对话框",
            "numberGridDialog", "数字网格对话框（答题卡 / 题号跳转）：点击某项自动关闭并回调，遮罩可关闭",
            "datePickerDialog", "日期选择对话框",
            "timePickerDialog", "时间选择对话框",
            "colorPickerDialog", "颜色选择对话框（#RRGGBB）",
            "showPanel", "自定义玻璃面板（PanelBuilder）",
            "hasOpenPanel", "是否有打开中的面板",
            "dismissTopPanel", "关闭最上层打开的面板",
            "toast", "系统 Toast 提示",
            "snackbar", "底部 Snackbar 提示（可带动作按钮）"),
        g("常量 / 样式",
            "BUTTON_PRIMARY", "按钮样式：主按钮",
            "BUTTON_SECONDARY", "按钮样式：次按钮",
            "BUTTON_PLAIN", "按钮样式：文字按钮",
            "BUTTON_DESTRUCTIVE", "按钮样式：危险操作",
            "DESTRUCTIVE", "危险操作颜色（红色）",
            "SUCCESS", "成功 / 正确状态颜色（绿色）",
            "WARNING", "警告 / 待处理状态颜色（橙色）",
            "RADIUS", "全局圆角半径（默认 22dp）",
            "ROW_H", "行最小高度（默认 48dp）",
            "PAD", "卡片内边距（默认 16dp）",
            "SIDE", "页面左右边距（默认 16dp）",
            "GAP", "控件间距（默认 10dp）",
            "HEADER_H", "顶栏高度（默认 76dp）",
            "HEADER_BLUR", "顶栏模糊半径（默认 30dp）",
            "GLASS_BLUR_DP", "控件毛玻璃默认模糊半径（30dp）",
            "GLASS_TINT", "毛玻璃默认着色",
            "PRESS_FILL", "按压高亮色",
            "TAG_DIALOG_TITLE", "对话框组件标记：标题",
            "TAG_DIALOG_MESSAGE", "对话框组件标记：正文",
            "TAG_DIALOG_CANCEL", "对话框组件标记：取消按钮",
            "TAG_DIALOG_OK", "对话框组件标记：确定按钮",
            "TAG_DIALOG_CLOSE", "对话框组件标记：关闭按钮"),
        g("控件类方法",
            "Switch.setChecked", "设置开关状态（带动画，触发回调）",
            "Switch.setCheckedImmediate", "立即设置开关状态（无动画、不回调）",
            "Switch.isChecked", "当前是否打开",
            "Switch.setOnChange", "设置状态变化回调",
            "Slider.setValue", "设置滑块值",
            "Slider.getValue", "取当前滑块值",
            "Slider.setStep", "设置步进",
            "Slider.setOnChange", "设置滑块变化回调",
            "ColorSlider.setFrac", "设置色相位置（0..1）",
            "ColorSlider.currentColor", "取当前色相颜色",
            "ColorSlider.setOnChange", "设置色相变化回调",
            "SegmentedView.setSelectedImmediate", "立即选中分段（无动画）",
            "OptionRow", "可选项行控件（setMode / isSelected / isRevealed）",
            "OptionRow.setMode", "设置选项行状态（选中 / 揭晓 / 正确项）",
            "OptionRow.isSelected", "选项行是否处于选中态",
            "OptionRow.isRevealed", "选项行是否已揭晓答案",
            "NumberGrid", "数字网格控件（getCount / getColumns）",
            "NumberGrid.getCount", "数字网格的格子总数",
            "NumberGrid.getColumns", "数字网格的列数",
            "ProgressView.setProgress", "设置进度（0..1）",
            "ProgressView.getProgress", "取当前进度",
            "LoadingView.start", "开始旋转",
            "LoadingView.stop", "停止旋转",
            "LoadingView.setSizeDp", "设置加载指示尺寸（dp）",
            "LoadingView.setStrokeDp", "设置圆弧线宽（dp）",
            "TabBar.select", "选中指定标签",
            "TabBar.setBottomInset", "设置底部安全区高度（px）",
            "Row.subtitle", "设置 / 清除行副标题",
            "Row.hasSubtitle", "当前是否带副标题",
            "Row.indent", "设置行左侧额外缩进（dp）",
            "Row.setOnToggle", "绑定行点击切换 + 开关回调",
            "Row.setRowClickSwitch", "点击整行切换指定开关",
            "Row.pressFill", "自定义行按压高亮色",
            "Row.clearPressFill", "清除行自定义按压高亮色",
            "Row.switchView", "取行右侧的 Switch",
            "Card.enableGlass", "开启卡片毛玻璃背景",
            "Card.setPressFill", "自定义卡片内按压高亮色",
            "Card.clearPressFill", "清除卡片内按压高亮色",
            "BackdropView.setBitmap", "设置壁纸底图",
            "BackdropView.getBitmap", "取当前壁纸底图",
            "BackButton", "自绘返回按钮控件"),
        g("设置业务层（settings 包）",
            "SettingItem.toggle", "声明开关设置项",
            "SettingItem.slider", "声明滑块设置项",
            "SettingItem.segment", "声明分段设置项",
            "SettingItem.text", "声明文本输入设置项",
            "SettingItem.action", "声明动作设置项",
            "SettingItem.group", "设置项分组名",
            "SettingItem.dependsOn", "声明依赖项（依赖不满足时折叠）",
            "SettingItem.hint", "设置输入提示文案",
            "SettingItem.unit", "设置单位后缀",
            "SettingsStore", "类型化持久化存储（SharedPreferences 或内存）",
            "SettingsStore.getBool", "读布尔值",
            "SettingsStore.setBool", "写布尔值",
            "SettingsStore.getFloat", "读浮点值",
            "SettingsStore.setFloat", "写浮点值",
            "SettingsStore.getInt", "读整型值",
            "SettingsStore.setInt", "写整型值",
            "SettingsStore.getString", "读字符串",
            "SettingsStore.setString", "写字符串",
            "SettingsStore.getThemeMode", "取当前主题模式",
            "SettingsStore.setThemeMode", "设置主题模式",
            "SettingsStore.appVersionName", "读取当前应用版本名",
            "SettingsStore.appVersionCode", "读取当前应用版本号",
            "SettingsStore.register", "注册设置项（写入默认值）",
            "SettingsStore.resetAll", "恢复全部设置项默认值",
            "SettingsStore.addOnChange", "添加设置变更监听",
            "SettingsPage.builder", "构建设置页 Builder",
            "SettingsPage.render", "一步渲染设置页",
            "SettingsPage.refresh", "按最新 store 刷新界面",
            "SettingsPage.root", "取设置页根视图",
            "SettingsPage.viewOf", "取某设置项的视图",
            "SettingsPage.store", "取设置页使用的 SettingsStore",
            "SettingsPage.Builder.add", "添加设置项",
            "SettingsPage.Builder.back", "设置顶栏返回回调",
            "SettingsPage.Builder.systemBack", "是否启用系统返回处理",
            "SettingsPage.Builder.listener", "设置项变更监听",
            "SettingsPage.Builder.buildPage", "构建 SettingsPage 实例",
            "UpdateChecker.check", "检查 GitHub Releases 最新版本（异步）",
            "UpdateChecker.fetch", "同步检查最新版本",
            "UpdateChecker.isNewer", "比较远端 tag 是否比本地版本新",
            "UpdateChecker.parse", "解析 GitHub Release 响应",
            "UpdateChecker.tagToCode", "版本 tag 转数字版本号",
            "UpdateChecker.extractVersionDigits", "从 tag 提取版本数字"),
    };
}
