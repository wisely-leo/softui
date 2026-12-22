/*
 * SoftUi demo app
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui.demo;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import io.github.wiselyleo.softui.SoftUi;
import io.github.wiselyleo.softui.BackActivity;
import io.github.wiselyleo.softui.LoadingView;
import io.github.wiselyleo.softui.ProgressView;
import io.github.wiselyleo.softui.Row;
import io.github.wiselyleo.softui.TabBar;

/**
 * 组件示例：展示 SoftUi 的常用组件与预测返回支持。
 */
public class SoftUiDemoActivity extends BackActivity {
    private View page;
    /** 当前页面构建时的主题明暗（用于主题变化后判断是否重建）。 */
    private boolean builtDark;
    /** 主题切换 recreate：重建的页面淡入（同原仓库 sFadeOnCreate）。 */
    private static boolean sFadeOnCreate = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SoftUi.initTheme(this, DemoPrefs.themeMode(this));
        builtDark = SoftUi.DARK;
        SoftUi.edgeToEdge(this);

        // 页面壳：毛玻璃顶栏 + 返回按钮（壁纸作为毛玻璃背景底图）
        android.graphics.Bitmap wall = Wallpapers.current(this);
        page = (wall != null)
                ? SoftUi.scrollingScreen(this, "组件示例", wall, this::close)
                : SoftUi.scrollingScreen(this, "组件示例", this::close);
        // 系统返回 / 预测返回手势与返回按钮同一行为（Android 14+ 跟手水平滑动）
        SoftUi.bindBack(page, this::finish);
        LinearLayout root = SoftUi.contentOf(page);
        if (root == null) return;

        // 1) 基础组件
        root.addView(SoftUi.group(this, "基础组件"));
        root.addView(SoftUi.card(this,
                SoftUi.toggle(this, "启用示例功能", true,
                        v -> SoftUi.toast(this, "开关：" + v)),
                SoftUi.slider(this, "强度", 0.5f, 0f, 1f, "", v -> {}),
                SoftUi.segmentRow(this, "模式",
                        new String[]{"省电", "均衡", "性能"}, 1, i -> {}),
                SoftUi.colorSlider(this, "颜色", 0.5f, (color, hue) -> {})));

        // 1.1) 开关带依赖项（折叠动画）
        root.addView(SoftUi.group(this, "依赖与折叠"));
        View[] folded = SoftUi.toggleWithDependents(this, "显示依赖项", true,
                v -> SoftUi.toast(this, "依赖项：" + (v ? "显示" : "隐藏")),
                SoftUi.slider(this, "依赖滑块", 0.4f, 0f, 1f, "", v -> {}),
                SoftUi.toggle(this, "依赖开关", false, v -> {}));
        root.addView(SoftUi.card(this, folded));

        // 2) 文本输入
        root.addView(SoftUi.group(this, "文本输入"));
        root.addView(SoftUi.card(this,
                SoftUi.input(this, "名称", "输入名称", "", v -> {}),
                SoftUi.input(this, "密码", "输入密码", "",
                        InputType.TYPE_CLASS_TEXT
                                | InputType.TYPE_TEXT_VARIATION_PASSWORD,
                        v -> {})));
        android.widget.EditText area = SoftUi.textarea(this, "备注（多行文本）", "", v -> {});
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.topMargin = SoftUi.dp(this, 10f);
        root.addView(area, alp);

        // 3) 按钮
        root.addView(SoftUi.group(this, "按钮"));
        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.VERTICAL);
        addGap(buttons, SoftUi.button(this, "主按钮",
                () -> SoftUi.toast(this, "点击了主按钮")));
        addGap(buttons, SoftUi.button(this, "次按钮", SoftUi.BUTTON_SECONDARY,
                () -> SoftUi.toast(this, "点击了次按钮")));
        addGap(buttons, SoftUi.button(this, "文字按钮", SoftUi.BUTTON_PLAIN,
                () -> SoftUi.toast(this, "点击了文字按钮")));
        Drawable starWhite = tintedIcon(R.drawable.ic_star, 0xFFFFFFFF);
        addGap(buttons, SoftUi.button(this, "带图标的主按钮", starWhite,
                SoftUi.BUTTON_PRIMARY, () -> SoftUi.toast(this, "带图标按钮")));
        root.addView(buttons);

        // 3.1) 信息展示
        root.addView(SoftUi.group(this, "信息展示"));
        root.addView(SoftUi.card(this,
                SoftUi.info(this, "版本", "v1.3.21"),
                SoftUi.infoSub(this, "带副标题的行", "标题 + 副标题 + 右侧内容",
                        SoftUi.badge(this, "新", 0xFF34C759)),
                SoftUi.infoBlock(this, "信息块", "标题 + 说明文字"),
                SoftUi.infoBlock(this, "可点击的信息块", "点击会触发回调",
                        () -> SoftUi.toast(this, "点击了信息块")),
                SoftUi.statusText(this, "状态文本：一行辅助说明")));

        // 3.2) 操作行
        root.addView(SoftUi.group(this, "操作行"));
        root.addView(SoftUi.card(this,
                SoftUi.action(this, "可点击行", SoftUi.badge(this, "99+", 0xFF34C759),
                        () -> SoftUi.toast(this, "点击了可点击行")),
                SoftUi.actionArrow(this, "带箭头的行",
                        SoftUi.statusText(this, "当前：均衡"),
                        () -> SoftUi.toast(this, "点击了箭头行")),
                SoftUi.actionArrowBlock(this, "带副标题的箭头行",
                        "标题 + 副标题 + 箭头",
                        () -> SoftUi.toast(this, "点击了箭头块"))));
        root.addView(SoftUi.group(this, "分组带操作",
                SoftUi.button(this, "清除", SoftUi.BUTTON_PLAIN,
                        () -> SoftUi.toast(this, "点击了分组操作"))));

        // 4) 进度
        root.addView(SoftUi.group(this, "进度"));
        LinearLayout progressRow = new LinearLayout(this);
        progressRow.setOrientation(LinearLayout.HORIZONTAL);
        progressRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
        progressRow.setMinimumHeight(SoftUi.dp(this, SoftUi.ROW_H));
        ProgressView progress = SoftUi.progress(this, 0.6f);
        progressRow.addView(progress, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LoadingView loading = SoftUi.loading(this);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.leftMargin = SoftUi.dp(this, 14f);
        progressRow.addView(loading, llp);
        root.addView(SoftUi.card(this, progressRow));

        // 5) 图标行 / 角标
        root.addView(SoftUi.group(this, "图标与角标"));
        Drawable starPrimary = tintedIcon(R.drawable.ic_star, SoftUi.TEXT_PRIMARY);
        root.addView(SoftUi.card(this,
                SoftUi.iconRow(this, starPrimary, "带图标的行", "图标 + 标题 + 副标题 + 箭头",
                        () -> SoftUi.toast(this, "点击了图标行")),
                new Row(this, "未读消息", SoftUi.badge(this, "3"), false)));

        // 6) 选择器
        root.addView(SoftUi.group(this, "滚轮选择器"));
        root.addView(SoftUi.card(this,
                new Row(this, "数量",
                        SoftUi.numberPicker(this, 1, 10, 3, i -> {}), false)));

        // 7) 对话框与提示
        root.addView(SoftUi.group(this, "对话框与提示"));
        root.addView(SoftUi.card(this,
                SoftUi.link(this, "单选对话框", () ->
                        SoftUi.singleChoiceDialog(page, "选择模式",
                                new String[]{"省电", "均衡", "性能"}, 1,
                                i -> SoftUi.toast(this, "选择了 " + i))),
                SoftUi.link(this, "多选对话框", () ->
                        SoftUi.multiChoiceDialog(page, "选择项目",
                                new String[]{"项目 A", "项目 B", "项目 C"},
                                new boolean[]{true, false, true},
                                checked -> SoftUi.toast(this, "已选 " + checked.length + " 项"))),
                SoftUi.link(this, "日期选择", () ->
                        SoftUi.datePickerDialog(this, 2026, 12, 22,
                                (y, m, d) -> SoftUi.toast(this, y + "-" + m + "-" + d))),
                SoftUi.link(this, "时间选择", () ->
                        SoftUi.timePickerDialog(this, 12, 30, true,
                                (h, m) -> SoftUi.toast(this, h + ":" + m))),
                SoftUi.link(this, "信息对话框", () ->
                        SoftUi.infoDialog(page, "信息",
                                "这是一个信息对话框，点击空白处或「好」关闭。", "好")),
                SoftUi.link(this, "确认对话框", () ->
                        SoftUi.confirm(page, "确认操作", "确定要执行此操作吗？",
                                "确定", "取消",
                                () -> SoftUi.toast(this, "已确认"))),
                SoftUi.link(this, "颜色选择器", () ->
                        SoftUi.colorPickerDialog(page, "选择颜色", 0xFF3B82F6,
                                (rgb, valid) -> SoftUi.toast(this,
                                        valid ? String.format("#%06X", rgb & 0xFFFFFF)
                                              : "颜色无效"))),
                SoftUi.link(this, "自定义面板", () ->
                        SoftUi.showPanel(page, "自定义面板", 10f,
                                new SoftUi.PanelBuilder() {
                                    @Override public void build(ViewGroup host, final Context ctx,
                                                                LinearLayout inner,
                                                                FrameLayout panel,
                                                                final Runnable dismiss) {
                                        inner.addView(SoftUi.statusText(ctx,
                                                "这是用 PanelBuilder 自定义内容的玻璃面板。"));
                                        android.widget.TextView ok = SoftUi.button(ctx, "关闭",
                                                SoftUi.BUTTON_PRIMARY, dismiss::run);
                                        LinearLayout.LayoutParams lp =
                                                new LinearLayout.LayoutParams(
                                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                                        ViewGroup.LayoutParams.WRAP_CONTENT);
                                        lp.topMargin = SoftUi.dp(ctx, 12f);
                                        inner.addView(ok, lp);
                                    }
                                })),
                SoftUi.link(this, "Snackbar 提示", () ->
                        SoftUi.snackbar(page, "已保存设置", "撤销",
                                () -> SoftUi.toast(this, "已撤销")))));

        // 8) 分割线与空状态
        root.addView(SoftUi.divider(this));
        root.addView(SoftUi.emptyState(this, "暂无内容", "这里是空状态占位示例"));
        root.addView(SoftUi.button(this, "重新加载",
                SoftUi.BUTTON_SECONDARY, () -> SoftUi.snackbar(page, "已刷新")));

        // 9) 底部标签栏（TabBar 贴底 + attachFooter）
        TabBar tabBar = new TabBar(this,
                new String[]{"组件", "对话框", "更多"},
                i -> SoftUi.toast(this, "切换标签：" + i));
        SoftUi.attachFooter(page, tabBar, 56f);

        // 全部控件毛玻璃（来自首页开关）：复用既有 StaticGlass / Card.enableGlass
        DemoPrefs.applyGlass(this, root);
        setContentView(page);
        if (savedInstanceState == null) {
            SoftUi.slideIn(page);   // 从右侧平滑滑入
        } else if (sFadeOnCreate) { // 主题切换 recreate 后淡入（420ms Decelerate，同原仓库）
            page.setAlpha(0f);
            page.animate().alpha(1f).setDuration(420)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator())
                    .start();
        }
        sFadeOnCreate = false;
    }

    @Override protected void onResume() {
        super.onResume();
        if (SoftUi.resolveDark(this, DemoPrefs.themeMode(this)) != builtDark) {
            sFadeOnCreate = true;
            recreate();
            return;
        }
        SoftUi.refreshGlass();
    }

    @Override public void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        int mode = DemoPrefs.themeMode(this);
        boolean targetDark = SoftUi.resolveDark(this, mode);
        SoftUi.initTheme(this, mode);
        if (targetDark != builtDark) {
            sFadeOnCreate = true;
            recreate();
        } else {
            SoftUi.edgeToEdge(this);
        }
    }
    /** 顶栏返回按钮：向右滑出（与预测返回方向一致）后关闭页面。 */
    private void close() {
        if (page == null) { finish(); return; }
        SoftUi.slideOut(page, this::finish);
    }

    /** 给快捷按钮容器加一个顶部间距。 */
    private void addGap(LinearLayout parent, TextView button) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = SoftUi.dp(this, 8f);
        parent.addView(button, lp);
    }

    /** 取图标并着色（不同用途用不同颜色时各自 mutate 一份）。 */
    private Drawable tintedIcon(int resId, int color) {
        Drawable d = getDrawable(resId);
        if (d == null) return null;
        d = d.mutate();
        d.setTint(color);
        return d;
    }
}