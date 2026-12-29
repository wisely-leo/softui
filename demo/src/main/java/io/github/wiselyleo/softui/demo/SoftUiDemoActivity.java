/*
 * SoftUi demo app
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui.demo;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import io.github.wiselyleo.softui.FxText;
import io.github.wiselyleo.softui.SoftUi;
import io.github.wiselyleo.softui.BackActivity;
import io.github.wiselyleo.softui.LoadingView;
import io.github.wiselyleo.softui.NumberGrid;
import io.github.wiselyleo.softui.OptionRow;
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
    /** 就地重建时的旧页面截图：盖在新页面上淡出，避免 recreate 造成的闪烁。 */
    private Bitmap fadeSnapshot;
    /** 就地重建后要恢复的滚动位置。 */
    private int restoreScrollY = -1;
    /** 返回栈句柄：重建页面时先注销旧页面，避免返回动画指向已废弃的页面。 */
    private SoftUi.BackHandle backHandle;
    /** 是否启用演示用的彩色背景（让各组件的毛玻璃效果更明显）。 */
    private boolean colorfulBg;
    /** 彩色背景缓存（半屏分辨率渐变位图）。 */
    private Bitmap colorfulBgCache;
    /** 文字效果演示背板缓存（高对比彩色条纹 + 棋盘格）。 */
    private Bitmap fxPlateCache;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SoftUi.initTheme(this, DemoPrefs.themeMode(this));
        builtDark = SoftUi.DARK;
        SoftUi.edgeToEdge(this);
        buildPage(savedInstanceState == null);
    }
    /** 按当前主题 / 控件毛玻璃开关构建组件示例（就地重建时复用它）。 */
    private void buildPage(boolean animateSlideIn) {
        // 页面壳：毛玻璃顶栏 + 返回按钮（二级页面不使用壁纸；彩色背景是演示开关，开启时才带底图）
        Bitmap bg = colorfulBg ? colorfulBg() : null;
        page = (bg != null)
                ? SoftUi.scrollingScreen(this, "组件示例", bg, this::close)
                : SoftUi.scrollingScreen(this, "组件示例", this::close);
        LinearLayout root = SoftUi.contentOf(page);
        if (root == null) return;

        // 0) 外观演示：暗色切换 + 彩色背景（彩色背景让毛玻璃效果更明显）
        root.addView(SoftUi.group(this, "外观演示"));
        root.addView(SoftUi.card(this,
                SoftUi.toggle(this, "暗色模式（全局生效）", SoftUi.DARK, v -> {
                    new io.github.wiselyleo.softui.settings.SettingsStore(
                            this, DemoPrefs.SETTINGS_FILE)
                            .setThemeMode(v ? io.github.wiselyleo.softui.settings.SettingsStore.THEME_DARK
                                            : io.github.wiselyleo.softui.settings.SettingsStore.THEME_LIGHT);
                    postRebuild();
                }),
                SoftUi.toggle(this, "彩色背景（展示组件毛玻璃效果）", colorfulBg, v -> {
                    colorfulBg = v;
                    postRebuild();
                }),
                SoftUi.statusText(this, colorfulBg
                        ? "彩色背景已开启：页面改用彩色渐变底图，本页控件自动套毛玻璃（不受首页开关限制）"
                        : "彩色背景关闭：页面使用主题底色；开启后可看清各组件的模糊 / 着色毛玻璃效果")));

        // 1) 基础组件
        root.addView(SoftUi.group(this, "基础组件"));
        root.addView(SoftUi.card(this,
                SoftUi.toggle(this, "启用示例功能", true,
                        v -> SoftUi.toast(this, "开关：" + v)),
                SoftUi.slider(this, "强度", 0.5f, 0f, 1f, "", v -> {}),
                SoftUi.segmentRow(this, "模式",
                        new String[]{"省电", "均衡", "性能"}, 1, i -> {}),
                SoftUi.colorSlider(this, "颜色", 0.5f, (color, hue) -> {}),
                new Row(this, "自绘返回按钮（backButton）",
                        SoftUi.backButton(this, () -> SoftUi.toast(this, "点击了返回按钮")),
                        false)));

        // 1.1) 文字效果：彩色 / 毛玻璃 / 彩色毛玻璃（都只作用于字形本身，无胶囊底）
        root.addView(SoftUi.group(this, "文字效果（彩色 / 毛玻璃 / 彩色毛玻璃）"));
        final Bitmap fxPlate = fxPlate();
        FrameLayout fxBoard = new FrameLayout(this);
        ImageView fxBackdrop = new ImageView(this);
        fxBackdrop.setScaleType(ImageView.ScaleType.CENTER_CROP);
        fxBackdrop.setImageBitmap(fxPlate);
        fxBoard.addView(fxBackdrop, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout fxTexts = new LinearLayout(this);
        fxTexts.setOrientation(LinearLayout.VERTICAL);
        int fxPad = SoftUi.dp(this, 16f);
        fxTexts.setPadding(fxPad, fxPad, fxPad, fxPad);
        fxTexts.addView(SoftUi.colorText(this, "彩色文字 Color", 26f));
        final FxText fxGlass = SoftUi.glassText(this, "毛玻璃文字 Glass", 26f);
        final FxText fxColorGlass = SoftUi.colorGlassText(this, "彩色毛玻璃文字", 26f);
        // 卡片里的高对比彩色条纹背板直接作为采样源（CENTER_CROP）= 字形内透出的就是它的高斯模糊
        fxGlass.setBackdropSource(fxPlate, fxBackdrop);
        fxColorGlass.setBackdropSource(fxPlate, fxBackdrop);
        fxTexts.addView(fxGlass);
        fxTexts.addView(fxColorGlass);
        TextView fxTip = SoftUi.statusText(this,
                "三种文字的字形都清晰无描边：毛玻璃 / 彩色毛玻璃文字的字形本身就是一块能透过底部画面的高斯模糊背景板 —— 直接采样本卡片的彩色条纹背板，字形内是它的高斯模糊 + 奶白提亮（保证可读）；拖下方滑块可改模糊半径（0 关闭退回渐变字形，>50dp 时采样自动降帧）");
        fxTip.setTextColor(0xFFFFFFFF);
        fxTip.setShadowLayer(2f, 0f, 1f, 0x99000000);
        LinearLayout.LayoutParams fxTipLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fxTipLp.topMargin = SoftUi.dp(this, 10f);
        fxTexts.addView(fxTip, fxTipLp);
        fxBoard.addView(fxTexts, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        fxBoard.setMinimumHeight(SoftUi.dp(this, 210f));
        View fxBlur = SoftUi.slider(this, "毛玻璃文字模糊半径", 8f, 0f, 24f, "dp", v -> {
            fxGlass.setBlurRadius(v);
            fxColorGlass.setBlurRadius(v);
        });
        root.addView(SoftUi.card(this, fxBoard, fxBlur));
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
        addGap(buttons, SoftUi.button(this, "危险操作按钮", SoftUi.BUTTON_DESTRUCTIVE,
                () -> SoftUi.toast(this, "点击了危险操作按钮")));
        TextView setIconBtn = SoftUi.button(this, "setIcon 加图标",
                SoftUi.BUTTON_SECONDARY, () -> SoftUi.toast(this, "点击了 setIcon 按钮"));
        SoftUi.setIcon(setIconBtn, tintedIcon(R.drawable.ic_star, SoftUi.ACCENT), 18);
        addGap(buttons, setIconBtn);
        TextView disabledBtn = SoftUi.button(this, "禁用按钮", SoftUi.BUTTON_PRIMARY, () -> {});
        disabledBtn.setEnabled(false);
        addGap(buttons, disabledBtn);
        root.addView(buttons);

        // 3.1) 信息展示
        root.addView(SoftUi.group(this, "信息展示"));
        root.addView(SoftUi.card(this,
                SoftUi.info(this, "版本", "v1.3.29"),
                SoftUi.infoSub(this, "带副标题的行", "标题 + 副标题 + 右侧内容",
                        SoftUi.badge(this, "新", 0xFF34C759)),
                new Row(this, "带副标题的行（Row.subtitle）",
                        SoftUi.badge(this, "3"), false)
                        .subtitle("副标题：SUB_SIZE + TEXT_SECONDARY + 2dp 上间距"),
                SoftUi.infoBlock(this, "信息块", "标题 + 说明文字"),
                SoftUi.infoBlock(this, "可点击的信息块", "点击会触发回调",
                        () -> SoftUi.toast(this, "点击了信息块")),
                SoftUi.statusText(this, "状态文本：一行辅助说明")));

        // 3.1.1) 选项行 / 统计列 / 数字网格（答题类通用组件）
        root.addView(SoftUi.group(this, "选项行 / 统计列 / 数字网格"));
        final String[] optLetters = {"A", "B", "C"};
        final String[] optTexts = {"预防为主，防消结合", "安全第一，预防为主", "防消结合，综合治理"};
        final String[] picked = {"B"};
        final boolean[] revealed = {false};
        final OptionRow[] optRows = new OptionRow[optLetters.length];
        final Runnable[] syncOpts = new Runnable[1];
        syncOpts[0] = () -> {
            for (int i = 0; i < optRows.length; i++) {
                boolean sel = optLetters[i].equals(picked[0]);
                boolean correct = optLetters[i].equals("B");
                optRows[i].setEnabled(!revealed[0]);
                optRows[i].setMode(sel, revealed[0], correct);
            }
        };
        LinearLayout optBox = new LinearLayout(this);
        optBox.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < optLetters.length; i++) {
            final String letter = optLetters[i];
            OptionRow row = SoftUi.optionRow(this, letter, optTexts[i], () -> {
                if (revealed[0]) return;
                picked[0] = letter;
                syncOpts[0].run();
            });
            optRows[i] = row;
            LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            olp.topMargin = i == 0 ? 0 : SoftUi.dp(this, 8f);
            optBox.addView(row, olp);
        }
        TextView revealBtn = SoftUi.button(this, "揭晓答案（B 正确）", SoftUi.BUTTON_SECONDARY,
                () -> {
                    revealed[0] = !revealed[0];
                    syncOpts[0].run();
                });
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = SoftUi.dp(this, 12f);
        optBox.addView(revealBtn, rlp);
        syncOpts[0].run();
        root.addView(SoftUi.card(this, optBox));

        LinearLayout statBox = new LinearLayout(this);
        statBox.setOrientation(LinearLayout.VERTICAL);
        LinearLayout statsDemo = new LinearLayout(this);
        statsDemo.setOrientation(LinearLayout.HORIZONTAL);
        statsDemo.addView(SoftUi.statColumn(this, "128", "累计答题", SoftUi.TEXT_PRIMARY),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        statsDemo.addView(SoftUi.statColumn(this, "92%", "正确率", SoftUi.ACCENT),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        statsDemo.addView(SoftUi.statColumn(this, "6", "错题数", SoftUi.DESTRUCTIVE),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        statBox.addView(statsDemo);
        boolean[] gridMarked = new boolean[12];
        for (int i : new int[]{0, 1, 2, 4, 6, 9}) gridMarked[i] = true;
        NumberGrid grid = SoftUi.numberGrid(this, 12, 3, gridMarked,
                idx -> SoftUi.toast(this, "数字网格：点击第 " + (idx + 1) + " 项"));
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        glp.topMargin = SoftUi.dp(this, 14f);
        statBox.addView(grid, glp);
        TextView gridTip = SoftUi.statusText(this,
                "NumberGrid：当前项强调色实心 / 已选项浅强调色描边 / 未选项灰色，点击回调 IntCb");
        LinearLayout.LayoutParams gtlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        gtlp.topMargin = SoftUi.dp(this, 10f);
        statBox.addView(gridTip, gtlp);
        root.addView(SoftUi.card(this, statBox));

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

        // 3.3) 控件状态：findXxx / setRowXxx / setToggleChecked 等公开 API
        root.addView(SoftUi.group(this, "控件状态（find / set API）"));
        final View stateToggle = SoftUi.toggle(this, "动态开关", true, v -> {});
        final View stateSlider = SoftUi.slider(this, "动态滑块", 0.3f, 0f, 1f, "", v -> {});
        final View stateSegment = SoftUi.segmentRow(this, "动态分段",
                new String[]{"一", "二", "三"}, 0, i -> {});
        final Row stateTitle = new Row(this, "动态标题", null, false);
        root.addView(SoftUi.card(this, stateToggle, stateSlider, stateSegment, stateTitle));
        LinearLayout stateOps = new LinearLayout(this);
        stateOps.setOrientation(LinearLayout.VERTICAL);
        final boolean[] stateOn = {true};
        addGap(stateOps, SoftUi.button(this, "setToggleChecked 切换开关",
                SoftUi.BUTTON_SECONDARY, () -> {
                    stateOn[0] = !stateOn[0];
                    SoftUi.setToggleChecked(stateToggle, stateOn[0]);
                }));
        addGap(stateOps, SoftUi.button(this, "setRowValue 滑块设为 80%",
                SoftUi.BUTTON_SECONDARY, () -> SoftUi.setRowValue(stateSlider, 0.8f)));
        addGap(stateOps, SoftUi.button(this, "setSegmentSelected 选中第 3 项",
                SoftUi.BUTTON_SECONDARY, () -> SoftUi.setSegmentSelected(stateSegment, 2)));
        addGap(stateOps, SoftUi.button(this, "setRowTitle 修改行标题",
                SoftUi.BUTTON_SECONDARY, () -> SoftUi.setRowTitle(stateTitle, "标题已更新")));
        final boolean[] rowOn = {true};
        addGap(stateOps, SoftUi.button(this, "setRowEnabled 禁用 / 启用行",
                SoftUi.BUTTON_SECONDARY, () -> {
                    rowOn[0] = !rowOn[0];
                    SoftUi.setRowEnabled(stateTitle, rowOn[0]);
                }));
        addGap(stateOps, SoftUi.button(this, "measureContentHeight 测量高度",
                SoftUi.BUTTON_PLAIN, () -> SoftUi.toast(this,
                        "动态标题行高度：" + SoftUi.measureContentHeight(stateTitle) + "px")));
        root.addView(stateOps);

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
                SoftUi.link(this, "单选面板（副标题 / 禁用项）", () ->
                        SoftUi.singleChoiceDialog(page, "选择模式", "带副标题与禁用项的单选面板",
                                new SoftUi.ChoiceOption[]{
                                        new SoftUi.ChoiceOption("省电", "降低刷新与模糊开销"),
                                        new SoftUi.ChoiceOption("均衡"),
                                        new SoftUi.ChoiceOption("性能", "当前设备不可用", false)
                                }, 1,
                                i -> SoftUi.toast(this, "选择了 " + i))),
                SoftUi.link(this, "多选对话框", () ->
                        SoftUi.multiChoiceDialog(page, "选择项目",
                                new String[]{"项目 A", "项目 B", "项目 C"},
                                new boolean[]{true, false, true},
                                checked -> SoftUi.toast(this, "已选 " + checked.length + " 项"))),
                SoftUi.link(this, "数字网格对话框（答题卡）", () -> {
                    boolean[] marked = new boolean[30];
                    for (int i = 0; i < marked.length; i += 3) marked[i] = true;
                    SoftUi.numberGridDialog(page, "答题卡", 30, 7, marked,
                            i -> SoftUi.toast(this, "跳转到第 " + (i + 1) + " 题"));
                }),
                SoftUi.link(this, "日期选择", () ->
                        SoftUi.datePickerDialog(this, 2026, 12, 22,
                                (y, m, d) -> SoftUi.toast(this, y + "-" + m + "-" + d))),
                SoftUi.link(this, "时间选择", () ->
                        SoftUi.timePickerDialog(this, 12, 30, true,
                                (h, m) -> SoftUi.toast(this, h + ":" + m))),
                SoftUi.link(this, "信息对话框", () ->
                        SoftUi.infoDialog(page, "信息",
                                "这是一个信息对话框，点击空白处或「好」关闭。", "好")),
                SoftUi.link(this, "信息对话框（副标题 + 主操作）", () ->
                        SoftUi.infoDialog(page, "信息", "副标题：v1.3.25 新增",
                                "带副标题与可选主操作按钮的信息对话框。",
                                "关闭", "确定", () -> SoftUi.toast(this, "点击了主操作"))),
                SoftUi.link(this, "信息对话框（自定义内容）", () -> {
                    LinearLayout box = new LinearLayout(this);
                    box.setOrientation(LinearLayout.VERTICAL);
                    box.addView(SoftUi.statusText(this, "自定义内容：任意 View 放进官方滚动区"));
                    LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT);
                    plp.topMargin = SoftUi.dp(this, 10f);
                    box.addView(SoftUi.progress(this, 0.7f), plp);
                    SoftUi.infoDialog(page, "自定义内容", "副标题", box,
                            "关闭", "好的", () -> {});
                }),
                SoftUi.link(this, "信息对话框（危险操作）", () ->
                        SoftUi.infoDialog(page, "危险操作", "删除后不可恢复",
                                SoftUi.statusText(this, "确认删除该条目？"),
                                "取消", "删除", SoftUi.DESTRUCTIVE,
                                () -> SoftUi.toast(this, "已删除"))),
                SoftUi.link(this, "确认对话框", () ->
                        SoftUi.confirm(page, "确认操作", "确定要执行此操作吗？",
                                "确定", "取消",
                                () -> SoftUi.toast(this, "已确认"))),
                SoftUi.link(this, "确认对话框（含取消回调）", () ->
                        SoftUi.confirm(page, "确认操作", "确定要执行此操作吗？",
                                "确定", "取消",
                                () -> SoftUi.toast(this, "已确认"),
                                () -> SoftUi.toast(this, "已取消"))),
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
        // 彩色背景开启时本页强制套毛玻璃（与首页开关无关，方便直接看到各组件的毛玻璃效果）
        if (colorfulBg) SoftUi.glassAll(root);
        setContentView(page);
        if (colorfulBg) page.post(SoftUi::refreshGlass);
        if (backHandle != null) backHandle.unregister();
        // 系统返回 / 预测返回手势与返回按钮同一行为（Android 14+ 跟手水平滑动）
        backHandle = SoftUi.bindBack(page, this::finish);
        if (animateSlideIn) {
            SoftUi.slideIn(page);   // 首次进入：从右侧平滑滑入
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
    /**
     * 下一帧再重建页面。开关回调是在 Switch.onTouchEvent 里同步触发的：此时直接 rebuild
     * （setContentView）会在 ViewGroup 派发触摸事件途中拆掉整棵 View 树 → 崩溃；post 到下一帧即可。
     */
    private void postRebuild() {
        if (page != null) page.post(this::rebuild);
        else rebuild();
    }
    /** 就地重建页面：先截旧页面截图，重建后盖在新页面上淡出（380ms），不销毁窗口、不闪烁。 */
    private void rebuild() {
        fadeSnapshot = snapshotView(page);
        restoreScrollY = SoftUi.scrollY(page);
        SoftUi.initTheme(this, DemoPrefs.themeMode(this));
        builtDark = SoftUi.DARK;
        SoftUi.edgeToEdge(this);
        buildPage(false);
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
    /** 把页面画到 Bitmap（就地重建交叉淡出用）；失败返回 null。 */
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
    /** 旧页面截图盖在新页面上淡出（同设置页 rebuild 的交叉淡入做法）。 */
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

    /**
     * 文字效果演示用的「背板」：6 段高饱和竖条 + 黑白棋盘格 + 白色圆环 / 黄点，
     * 有清晰的高对比边缘，毛玻璃文字字形内部的高斯模糊才看得出来。
     */
    private Bitmap fxPlate() {
        if (fxPlateCache != null && !fxPlateCache.isRecycled()) return fxPlateCache;
        int w = Math.max(1, getResources().getDisplayMetrics().widthPixels * 2 / 3);
        int h = Math.max(1, Math.round(w * 0.52f));
        try {
            Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas cv = new Canvas(bmp);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            int[] bars = {0xFF0A84FF, 0xFF30D158, 0xFFFFD60A, 0xFFFF375F, 0xFFBF5AF2, 0xFF64D2FF};
            float bw = w / (float) bars.length;
            for (int i = 0; i < bars.length; i++) {
                p.setColor(bars[i]);
                cv.drawRect(i * bw, 0f, (i + 1) * bw + 1f, h * 0.64f, p);
            }
            p.setColor(0xFF101018);
            cv.drawRect(0f, h * 0.64f, w, h, p);
            int cell = Math.max(8, h / 10);
            p.setColor(0xFFFFFFFF);
            for (int y = 0; y * cell < h * 0.36f; y++) {
                for (int x = 0; x * cell * 2 < w; x++) {
                    float l = x * cell * 2f + (y % 2 == 0 ? 0f : cell);
                    cv.drawRect(Math.max(0f, l), h * 0.64f + y * cell,
                            Math.min((float) w, l + cell), h * 0.64f + (y + 1) * cell, p);
                }
            }
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(3f, h * 0.035f));
            p.setColor(0xFFFFFFFF);
            cv.drawCircle(w * 0.24f, h * 0.3f, h * 0.2f, p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFFFFEB3B);
            cv.drawCircle(w * 0.74f, h * 0.28f, h * 0.13f, p);
            fxPlateCache = bmp;
            return bmp;
        } catch (Throwable t) {
            return null;
        }
    }
    /**
     * 演示用的彩色渐变背景（仅本页「彩色背景」开关开启时使用，与首页壁纸无关）：
     * 高饱和多段渐变 + 三个光斑，让控件的毛玻璃模糊 / 着色效果一眼可见。
     */
    private Bitmap colorfulBg() {
        if (colorfulBgCache != null && !colorfulBgCache.isRecycled()) return colorfulBgCache;
        int w = Math.max(1, getResources().getDisplayMetrics().widthPixels / 2);
        int h = Math.max(1, getResources().getDisplayMetrics().heightPixels / 2);
        try {
            Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas cv = new Canvas(bmp);
            android.graphics.Paint p = new android.graphics.Paint(
                    android.graphics.Paint.ANTI_ALIAS_FLAG);
            p.setShader(new android.graphics.LinearGradient(0, 0, w, h,
                    new int[]{0xFF00C6FF, 0xFF7B2FF7, 0xFFFF3CAC, 0xFFFFB86C, 0xFF00E676},
                    null, android.graphics.Shader.TileMode.CLAMP));
            cv.drawRect(0, 0, w, h, p);
            p.setShader(null);
            p.setColor(0x55FFFFFF);
            cv.drawCircle(w * 0.2f, h * 0.15f, w * 0.35f, p);
            p.setColor(0x44FFEB3B);
            cv.drawCircle(w * 0.85f, h * 0.35f, w * 0.4f, p);
            p.setColor(0x4400E5FF);
            cv.drawCircle(w * 0.4f, h * 0.8f, w * 0.45f, p);
            colorfulBgCache = bmp;
        } catch (Throwable ignored) {}
        return colorfulBgCache;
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