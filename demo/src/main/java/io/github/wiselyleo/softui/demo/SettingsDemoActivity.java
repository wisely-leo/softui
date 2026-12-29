/*
 * SoftUi demo app
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui.demo;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import io.github.wiselyleo.softui.SoftUi;
import io.github.wiselyleo.softui.BackActivity;
import io.github.wiselyleo.softui.settings.SettingItem;
import io.github.wiselyleo.softui.settings.SettingsPage;
import io.github.wiselyleo.softui.settings.SettingsStore;
import io.github.wiselyleo.softui.settings.UpdateChecker;

/**
 * 设置页业务层示例：声明设置项 → 渲染 → 自动持久化。
 *
 * <p>设置业务逻辑沿用原 ColorOS_Blur_Enhance 设置页的可用部分：</p>
 * <ul>
 *   <li>主题模式（跟随系统 / 浅色 / 深色）落盘到 {@link SettingsStore}，切换时快照交叉淡入并恢复滚动</li>
 *   <li>检查更新：GitHub Releases latest + 版本号比较（{@link UpdateChecker}）</li>
 *   <li>更新日志 / 关于对话框、恢复全部默认值</li>
 * </ul>
 * <p>壁纸只在一级界面（首页）生效：本二级页面不注入壁纸底图，也不按壁纸切换卡片毛玻璃。</p>
 */
public class SettingsDemoActivity extends BackActivity {

    private static final String REPO = "wisely-leo/softui";
    private SettingsStore store;
    private SettingsPage page;
    private View rootView;
    private boolean firstCreate = true;
    /** 重建页面时盖在新页面上的旧页面快照（主题 / 背景切换交叉淡出）。 */
    private Bitmap fadeSnapshot;
    /** 重建页面后要恢复的滚动位置。 */
    private int restoreScrollY = -1;
    /** 当前页面构建时的主题明暗（用于系统深浅色切换 / 主题模式变化时判断是否重建）。 */
    private boolean builtDark;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 1) 持久化：使用应用私有 SharedPreferences（同名 key 自动记忆；无参构造为内存实现）
        DemoPrefs.ensureMigrated(this);
        store = new SettingsStore(this, DemoPrefs.SETTINGS_FILE);
        // 只有首次进入才滑入；主题切换是就地重建，不重放滑入动画
        firstCreate = savedInstanceState == null;
        buildUi();
    }

    @Override protected void onResume() {
        super.onResume();
        if (SoftUi.resolveDark(this, store == null ? SettingsStore.THEME_SYSTEM : store.getThemeMode()) != builtDark) {
            rebuild();   // 就地重建（不 recreate，避免窗口闪烁）
        }
    }
    @Override public void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // 系统深色模式切换：清单声明 configChanges="uiMode"，由本方法按 store 的主题模式重新应用主题；
        // 明暗真的变了就就地重建（不 recreate，避免窗口闪烁）
        int mode = store == null ? SettingsStore.THEME_SYSTEM : store.getThemeMode();
        boolean targetDark = SoftUi.resolveDark(this, mode);
        if (targetDark != builtDark) {
            rebuild();
        } else {
            SoftUi.initTheme(this, mode);
            SoftUi.edgeToEdge(this);
        }
    }

    /** 构建（或重建）页面：主题、背景图、卡片毛玻璃都按当前 store / 壁纸重新应用。 */
    private void buildUi() {
        // 2) 主题：读取上次选择（跟随系统 / 浅色 / 深色）——原仓库 onCreate 第一步同样是
        //    SoftUi.initTheme(this, store.getThemeMode())
        SoftUi.initTheme(this, store.getThemeMode());
        builtDark = SoftUi.DARK;
        SoftUi.edgeToEdge(this);
        // 不覆盖窗口背景：SecondaryTheme 的窗口是透明的，预测返回滑动时才能露出（被压暗的）上一页；
        // 页面底色由 scrollingScreen 的 shell 自己画当前主题的 CANVAS。

        // 3) 声明设置项并构建页面
        SettingsPage.Builder b = SettingsPage.builder(this, "示例设置", store)
                .back(this::close)    // 顶栏返回按钮
                .systemBack(false)    // 系统返回由下方手动绑定，统一使用预测返回动画
                .add(SettingItem.toggle("enable", "启用功能", true).group("通用"))
                .add(SettingItem.slider("level", "强度", 50f, 0f, 100f, 5f, "%").group("通用"))
                .add(SettingItem.toggle("wifi_only", "仅 Wi-Fi 下生效", false).group("通用"))
                .add(SettingItem.segment("mode", "工作模式", 1, "省电", "均衡", "性能")
                        .group("高级"))
                .add(SettingItem.slider("timeout", "超时时间", 30f, 5f, 120f, 5f, "s")
                        .group("高级")
                        .dependsOn("enable", true))
                .add(SettingItem.text("name", "自定义名称", "", "输入名称").group("高级"))
                .add(SettingItem.segment(SettingsStore.KEY_THEME_MODE, "主题模式",
                        SettingsStore.THEME_SYSTEM, "跟随系统", "浅色", "深色").group("外观"))
                .add(SettingItem.action("check_update", "检查更新", this::checkUpdate).group("更新"))
                .add(SettingItem.action("changelog", "更新日志", this::showChangelog).group("关于"))
                .add(SettingItem.action("about", "关于 SoftUi", this::showAbout).group("关于"))
                .add(SettingItem.action("reset", "恢复全部默认值", this::resetAll).group("操作"))
                .listener(key -> {
                    // 某项设置被修改后立即回调（已写入 store）
                    if (SettingsStore.KEY_THEME_MODE.equals(key)) {
                        // 等分段控件回调结束再重建整页，避免在回调里直接替换页面
                        if (rootView != null) rootView.post(this::applyThemeMode);
                        else applyThemeMode();
                    }
                });
        page = b.buildPage();
        rootView = page.root();

        // 4) 壁纸只在一级界面（首页）生效：二级页面不注入壁纸底图
        // 5) 控件毛玻璃：首页「全部控件毛玻璃」开关走 glassAll
        applyGlass();

        setContentView(rootView);
        SoftUi.bindBack(rootView, this::finish);
        if (firstCreate) {
            firstCreate = false;
            SoftUi.slideIn(rootView);   // 从右侧平滑滑入
        } else {
            int y = restoreScrollY;
            restoreScrollY = -1;
            if (y > 0) {
                final int target = y;
                rootView.post(() -> SoftUi.scrollToY(rootView, target));
            }
        }
        if (fadeSnapshot != null) {
            crossFade(fadeSnapshot);
            fadeSnapshot = null;
        }
    }

    /** 毛玻璃：首页「全部控件毛玻璃」开关 → 复用 SoftUi.glassAll（二级页面不采样壁纸）。 */
    private void applyGlass() {
        if (rootView == null) return;
        LinearLayout content = SoftUi.contentOf(rootView);
        if (content == null) return;
        DemoPrefs.applyGlass(this, content);
    }

    /** 主题模式变化：目标明暗没有实际变化就跳过重建（同原仓库）。 */
    private void applyThemeMode() {
        int mode = store.getThemeMode();
        boolean targetDark = SoftUi.resolveDark(this, mode);
        if (targetDark == builtDark) return;
        rebuild();
    }

    /** 按当前 store / 壁纸重建页面：先截图 → 重建 → 淡出遮罩，并恢复滚动位置（原仓库主题切换做法）。 */
    private void rebuild() {
        fadeSnapshot = snapshotView(rootView);
        restoreScrollY = SoftUi.scrollY(rootView);
        buildUi();
    }

    /** 把旧页面截图盖在新页面上并淡出（380ms Decelerate，同原仓库主题交叉淡入）。 */
    private void crossFade(Bitmap snapshot) {
        if (!(rootView instanceof ViewGroup) || snapshot == null || snapshot.isRecycled()) return;
        final ViewGroup shell = (ViewGroup) rootView;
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

    /** 把当前页面画到一张 Bitmap（主题 / 背景切换做交叉淡出用）；失败返回 null。 */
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

    // ---- 检查更新 / 更新日志 / 关于 ----

    private void checkUpdate() {
        final String local = SettingsStore.appVersionName(this);
        SoftUi.toast(this, "正在检查更新…");
        UpdateChecker.check(REPO, local, (hasUpdate, msg) -> SoftUi.snackbar(rootView, msg));
    }

    private void showChangelog() {
        SoftUi.markdownDialog(rootView, "更新日志", CHANGELOG, "好");
    }

    private void showAbout() {
        String ver = SettingsStore.appVersionName(this);
        SoftUi.infoDialog(rootView, "关于 SoftUi",
                "SoftUi v" + ver + "\n零依赖 Android UI 组件库\n"
                        + "https://github.com/" + REPO, "好");
    }

    private static final String CHANGELOG = "## v1.3.31\n"
            + "- 修复 numberGridDialog（答题卡）滚动区不裁剪的 bug：showPanel 的 inner 设为 clipChildren=false（按压反馈左右铺满）导致 ScrollView 的滚动内容溢出视口、盖到标题 / 图例 / 关闭按钮上；改为外套一层默认裁剪的 FrameLayout 重新裁掉视口，并启用滚动渐隐边与关闭滚动条 / 过卷\n"
            + "- 演示 App 版本号更新为 1.3.31（versionCode 32）\n"
            + "## v1.3.30\n"
            + "- 修复多级页面过渡动画不一致（二级→三级与一级→二级不同）：景深采样此前只有一个全局 underlay，三级页面进入时仍采样一级页面、且没有为二级页面预抓窗口快照；现在按 BackActivity 前台顺序栈自动定位紧邻的下一层页面（onResume 登记顺序栈、页面根视图按 Activity 登记，slideIn / slideOut / setUnderlay 自动登记），onActivityPaused 也改为预抓当前 Activity 的页面；找不到时仍回退旧 setUnderlay 全局登记，保持兼容\n"
            + "- 演示 App 版本号更新为 1.3.30（versionCode 31）\n"
            + "## v1.3.29\n"
            + "- 新增通用答题组件：OptionRow（选项行，未选 / 选中 / 揭晓正确 / 揭晓选错四态，setMode 切换）、NumberGrid（数字网格，当前 / 已选 / 未选三态，可配列数 / 格高）、statColumn（统计列）\n"
            + "- 新增门面 API：optionRow / numberGrid（两个重载）/ numberGridDialog（答题卡玻璃面板，点击自动关闭并回调、遮罩可关闭）/ SUCCESS / WARNING / findTitleView / setTitleColor\n"
            + "- 演示 App 版本号更新为 1.3.29（versionCode 30）；组件示例新增「选项行 / 统计列 / 数字网格」分组与数字网格对话框；API 一览同步登记\n"
            + "## v1.3.28\n"
            + "- **新增 GitHub 风格 Markdown 渲染器 `SoftUiMarkdown`**（零第三方依赖）：支持标题、段落、围栏代码块、有序 / 无序 / 嵌套 / 任务列表、引用、分隔线、管道表格、粗体 / 斜体 / 删除线、行内代码、链接与图片替代文字、自动链接与简单 HTML 标签\n"
            + "- **新增门面 API**：`SoftUi.markdownView(c, markdown)` / `SoftUi.markdownDialog(...)`，内容走官方滚动区（自动裁剪 / 限高 55%），链接可点击跳转\n"
            + "- 设置页「更新日志」弹窗改用 `markdownDialog` 展示（本列表即 Markdown 示例）；API 一览补充 `markdownView` / `markdownDialog` / `SoftUiMarkdown`\n"
            + "- 演示 App 版本号更新为 1.3.28（versionCode 29）\n"
            + "## v1.3.27\n"
            + "- 修复 GlassSync 滚动监听 Hook 强引用 ViewTreeObserver 导致的视图树泄漏：改用 WeakReference，并在 hook / unhook / unhookIfDetached 取用点先判空\n"
            + "- BackActivity.onBackPressed 补 @SuppressLint(\"GestureBackNavigation\") 与说明注释（API 33+ 由 OnBackInvokedDispatcher 接管，仅旧系统兜底）\n"
            + "- singleChoiceDialog 新增重载：支持面板副标题、选项副标题与禁用态（SoftUi.ChoiceOption，禁用项置灰且不可点）\n"
            + "## v1.3.26\n"
            + "- 新增文字效果控件 FxText：colorText / glassText / colorGlassText（字形清晰无描边；毛玻璃 / 彩色毛玻璃文字的字形本身就是一块能透过底部画面的高斯模糊背景板，默认 8dp，可 setBlurRadius 调整，字形内奶白提亮增强可读性、可 setBackdropSource 指定本地底图）；组件示例「文字效果」分组自带高对比背板作采样源\n"
            + "- 毛玻璃采样限制：模糊半径 >50dp 后逐步降帧（最低 30fps），预测返回跟手动画期间不限帧\n"
            + "- 拆分 SoftUi 门面类：毛玻璃 / 景深 / 对话框面板拆到 SoftUiGlassKit / SoftUiDepth / SoftUiDialogs（对外 API 不变）\n"
            + "- 修复「有壁纸时卡片自动毛玻璃」与「全部控件毛玻璃」着色不一致（太白）：开关路径的 Card 统一用 GLASS_TINT\n"
            + "- 启动 / 绘制优化：GlassView 签名比较、LiveGlass 空白区跳过软件重绘、GlassSync 去重并跳过不可见层、glassAll 无壁纸短路、壁纸半屏解码\n"
            + "- 演示 App：三个 SharedPreferences 合并为 softui_demo 并自动迁移旧数据；窗口背景改用主题底色（状态切换不再闪白）\n"
            + "## v1.3.25\n"
            + "- 演示 App：默认无壁纸（主题底色），原内置渐变壁纸改为「更换壁纸」可选项；壁纸只在一级首页生效，二级页面不采样壁纸；组件示例补齐全部控件；新增 API 一览页（接口名 / 中文对照）\n"
            + "- 面板句柄 / 面板栈与系统返回键统一处理：面板打开时返回只关面板、页面不再跟手位移；面板挂在 decorView 上不新建 Dialog 窗口\n"
            + "- infoDialog 支持副标题、可选主操作按钮、自定义内容与组件标记；新增危险操作按钮样式 / 颜色，text() 与 roundRect() 公开\n"
            + "- Backdrop.mapping(View)：本窗口无壁纸锚点时不采样全局壁纸，首页壁纸不再串到二级页顶栏 / 弹窗毛玻璃\n"
            + "- Row.subtitle / hasSubtitle：行支持可选副标题\n"
            + "## v1.3.24\n"
            + "- 每个窗口各自登记壁纸锚点：一级 / 二级页面同时存在时不再互相串用滑动中的锚点，返回后毛玻璃不再错位 / 丢失\n"
            + "- 返回结束时先在不透明快照仍盖住一级页面期间对齐并重录玻璃层，再移除覆盖层：返回后毛玻璃立即恢复且零闪烁\n"
            + "## v1.3.23\n"
            + "- 去掉 onResume 的 refreshGlass（返回时重绘玻璃层会闪一下）\n"
            + "- 修复点「全部控件毛玻璃」开关崩溃（触摸回调里同步重建→拆 View 树）；改为 post 到下一帧\n"
            + "- 一级页面 onPause 时仍在前台：预抓 PixelCopy 窗口快照（含毛玻璃），二级页过渡不再洗掉一级页面毛玻璃\n"
            + "## v1.3.22\n"
            + "- 状态切换改为就地重建 + 旧快照淡出：不再 recreate，主题切换 / 控件毛玻璃开关 / 换壁纸不闪烁；旧版「闪白」的 recreate 淡入已移除\n"
            + "- 预测返回时用 PixelCopy 抓一级页面窗口（保留其毛玻璃），不再是软件重绘把毛玻璃洗掉\n"
            + "## v1.3.21\n"
            + "- 深色毛玻璃补齐：输入框 / 文本域 / 次按钮 / 文字按钮等中性控件改用深色玻璃\n"
            + "- 下层渐进模糊去掉透明度渐变：多级固定模糊半径不透明混合，真正渐强 / 渐弱且不抖\n"
            + "- 修复切换二级页面后毛玻璃偶发不恢复（清理残留模糊覆盖层 + 返回时刷新玻璃）\n"
            + "- 修复状态切换（recreate 淡入）时窗口闪白：窗口背景跟随当前主题底色\n"
            + "## v1.3.20\n"
            + "- 一级页面模糊方向：入场（覆盖）渐强、退场 / 预测返回滑出渐弱\n"
            + "- 修复模糊像素颤抖：改用固定半径模糊覆盖层，只改 alpha\n"
            + "## v1.3.19\n"
            + "- 修复 Snackbar 尺寸异常（LiveGlass 把提示条撑成满屏）：外层改用 GlassBox 按内容测量\n"
            + "- 深色模式补齐 NumberPicker / ColorSlider / Slider / 按钮禁用态\n"
            + "- 预测返回：一级页面随返回进度逐渐高斯模糊（API 31+）\n"
            + "## v1.3.18\n"
            + "- 修复系统切换深浅色后毛玻璃「冻结」：滚动监听改为每个滚动容器各自挂一份"
            + "- Snackbar 补上毛玻璃（LiveGlass 采样页面内容 + 壁纸，同对话框面板）"
            + "## v1.3.17\n"
            + "- 对齐原仓库的主题/状态切换：系统深浅色切换统一 recreate + 淡入"
            + "- 设置页滚动位置跨重建保留（static sScrollY）；首页 / 组件示例重建也淡入、不重放滑入"
            + "## v1.3.16\n"
            + "- Snackbar 改为 SoftUi 组件样式（主题配色 / RADIUS 圆角 / 强调色动作）\n"
            + "- 修复系统切换深色后毛玻璃失效（壁纸锚点未布局时退回屏幕尺寸）\n"
            + "## v1.3.15\n"
            + "- 修复预测返回时露出的是纯色窗口背景而非被压暗的上一页\n"
            + "- 修复系统深色模式切换：不再重建页面重放滑入，首页也跟随主题模式\n"
            + "## v1.3.14\n"
            + "- 修复信息对话框滚动内容未被裁切（溢出到标题 / 按钮上）\n"
            + "## v1.3.13\n"
            + "- 对话框列表行按压反馈贴合行高（不再悬空圆角条）\n"
            + "- 组件示例补齐全部公开控件\n"
            + "## v1.3.12\n"
            + "- 修复毛玻璃下按钮 / 角标被撑成整行宽\n"
            + "## v1.3.11\n"
            + "- 修复按钮毛玻璃不可见、次按钮文字与背景同色\n"
            + "- 无按钮弹窗支持点击空白处关闭\n"
            + "- 控件拆分为独立文件，便于维护\n"
            + "## v1.3.10\n"
            + "- 按钮彩色毛玻璃更通透，保留按压反馈，文字按钮也可毛玻璃化\n"
            + "- 文本输入框 / 文本域圆角与其它控件对齐\n"
            + "## v1.3.9\n"
            + "- 带重点色的控件改为对应颜色的彩色毛玻璃\n"
            + "- 按钮圆角与 Card 等控件统一（RADIUS）\n"
            + "## v1.3.8\n"
            + "- 控件毛玻璃复用既有 StaticGlass / Card.enableGlass\n"
            + "- 新增 glass() / glassAll()\n"
            + "## v1.3.7\n"
            + "- 景深压暗回归 + 动画可打断 + 更换壁纸\n";

    /** 顶栏返回按钮：向右滑出（与预测返回方向一致）后关闭页面。 */
    private void close() {
        if (rootView == null) { finish(); return; }
        SoftUi.slideOut(rootView, this::finish);
    }

    /** 恢复已注册设置项的默认值（含主题模式），并把界面同步回最新状态。 */
    private void resetAll() {
        store.resetAll();
        boolean targetDark = SoftUi.resolveDark(this, store.getThemeMode());
        if (targetDark != builtDark) {
            rebuild();
        } else if (page != null) {
            page.refresh();
        }
        SoftUi.toast(this, "已恢复默认值");
    }
}