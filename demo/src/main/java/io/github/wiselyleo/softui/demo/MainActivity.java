/*
 * SoftUi demo app
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui.demo;
import android.content.Intent;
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
import io.github.wiselyleo.softui.BackdropView;
import io.github.wiselyleo.softui.Card;
/**
 * 演示 App 首页：入口列表（组件示例 / 设置页业务层示例）与更换壁纸。
 */
public class MainActivity extends BackActivity {
    private static final int REQ_PICK_WALLPAPER = 42;
    private View page;
    private Bitmap wall;
    /** 当前页面构建时的主题明暗（用于主题变化后判断是否重建）。 */
    private boolean builtDark;
    /** 就地重建时的旧页面截图：盖在新页面上淡出，避免 recreate 造成的闪烁。 */
    private Bitmap fadeSnapshot;
    /** 就地重建后要恢复的滚动位置。 */
    private int restoreScrollY = -1;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SoftUi.initTheme(this, DemoPrefs.themeMode(this));
        builtDark = SoftUi.DARK;
        // 窗口底色跟随当前主题，而不是主题资源里固定的白色
        getWindow().setBackgroundDrawable(
                new android.graphics.drawable.ColorDrawable(SoftUi.CANVAS));
        SoftUi.edgeToEdge(this);
        buildPage();
    }
    /** 按当前主题 / 壁纸 / 控件毛玻璃开关构建首页（就地重建时复用它）。 */
    private void buildPage() {
        wall = Wallpapers.current(this);
        page = (wall != null)
                ? SoftUi.scrollingScreen(this, "SoftUi 组件库", wall)
                : SoftUi.scrollingScreen(this, "SoftUi 组件库");
        LinearLayout root = SoftUi.contentOf(page);
        if (root == null) return;
        root.addView(SoftUi.group(this, "示例"));
        root.addView(SoftUi.card(this,
                SoftUi.actionArrowBlock(this, "组件示例",
                        "开关、滑块、按钮、进度条、输入框、对话框、预测返回…",
                        this::openComponents),
                SoftUi.actionArrowBlock(this, "设置页业务层示例",
                        "声明式 SettingItem + SettingsStore 自动持久化",
                        this::openSettings),
                SoftUi.actionArrowBlock(this, "API 一览（接口名 / 中文对照）",
                        "全部公开 API 调用接口名与中文说明（点击可复制）",
                        this::openApiList)));
        root.addView(SoftUi.group(this, "外观"));
        root.addView(SoftUi.card(this,
                SoftUi.toggle(this, "全部控件毛玻璃", DemoPrefs.glassControls(this),
                        this::toggleGlass),
                SoftUi.actionArrowBlock(this, "更换壁纸",
                        wallpaperSummary(),
                        this::chooseWallpaper)));
        root.addView(SoftUi.group(this, "说明"));
        root.addView(SoftUi.card(this,
                SoftUi.infoBlock(this, "SoftUi",
                        "零依赖 Android UI 组件库；本 Demo 演示全部公开组件"),
                SoftUi.info(this, "版本", "v1.3.26"),
                SoftUi.info(this, "壁纸", "默认无壁纸；壁纸只在首页生效")));
        // 全部控件毛玻璃：复用既有 StaticGlass / Card.enableGlass 给所有控件套高斯模糊背景
        DemoPrefs.applyGlass(this, root);
        // 首页启用壁纸时，卡片也套上毛玻璃（壁纸只在一级界面生效，二级页不采样壁纸）
        applyWallpaperGlass(root);
        setContentView(page);
        SoftUi.setUnderlay(page);
        anchorBackdrop();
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
    /** 就地重建页面：先截旧页面截图，重建后盖在新页面上淡出（380ms），不销毁窗口、不闪烁。 */
    private void rebuild() {
        fadeSnapshot = snapshotView(page);
        restoreScrollY = SoftUi.scrollY(page);
        SoftUi.initTheme(this, DemoPrefs.themeMode(this));
        builtDark = SoftUi.DARK;
        getWindow().setBackgroundDrawable(
                new android.graphics.drawable.ColorDrawable(SoftUi.CANVAS));
        SoftUi.edgeToEdge(this);
        buildPage();
    }
    @Override
    protected void onResume() {
        super.onResume();
        // 设置页里改过「主题模式」/ 系统深色模式切换后回到首页：就地重建（不 recreate，避免闪烁）
        if (SoftUi.resolveDark(this, DemoPrefs.themeMode(this)) != builtDark) {
            rebuild();
        }
        // 登记首页为底层页面：二级页面滑入/滑出/预测返回时作为毛玻璃采样源并压暗（同时复位）
        SoftUi.setUnderlay(page);
        anchorBackdrop();
    }

    @Override public void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // 清单声明 configChanges="uiMode"：系统深色模式切换不重建 Activity，就地重建页面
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
    /** 旧页面截图盖在新页面上淡出（同设置页 rebuilt 的交叉淡入做法）。 */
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
    /** 二级页面退出后把壁纸重新锚定到首页的 BackdropView（避免 anchor 指向已销毁页面）。 */
    private void anchorBackdrop() {
        if (wall == null || !(page instanceof ViewGroup)) return;
        ViewGroup g = (ViewGroup) page;
        for (int i = 0; i < g.getChildCount(); i++) {
            View ch = g.getChildAt(i);
            if (ch instanceof BackdropView) {
                ((BackdropView) ch).setBitmap(wall);
                return;
            }
        }
    }
    /** 首页启用壁纸时给卡片套毛玻璃：壁纸只在一级界面有效，用于展示壁纸 + 毛玻璃的搭配效果。 */
    private void applyWallpaperGlass(LinearLayout root) {
        if (wall == null || root == null) return;
        boolean any = false;
        for (int i = 0; i < root.getChildCount(); i++) {
            View ch = root.getChildAt(i);
            if (ch instanceof Card) {
                ((Card) ch).enableGlass(SoftUi.HEADER_BLUR, SoftUi.GLASS_TINT);
                any = true;
            }
        }
        if (any && page != null) page.post(SoftUi::refreshGlass);
    }
    /** 当前壁纸状态文案（壁纸只在一级首页生效）。 */
    private String wallpaperSummary() {
        int mode = Wallpapers.mode(this);
        if (mode == Wallpapers.MODE_CUSTOM) return "当前：自选壁纸（相册图片）· 仅首页生效";
        if (mode == Wallpapers.MODE_BUILTIN) return "当前：内置渐变壁纸 · 仅首页生效";
        return "当前：无壁纸（默认，使用主题底色）· 仅首页生效";
    }
    /** 切换全局控件毛玻璃：保存选择并重建页面（所有控件改用高斯模糊背景）。 */
    private void toggleGlass(boolean on) {
        DemoPrefs.setGlassControls(this, on);
        SoftUi.toast(this, on ? "已开启全部控件毛玻璃" : "已关闭全部控件毛玻璃");
        // 开关回调是在 Switch.onTouchEvent 里同步触发的：这里直接 rebuild（setContentView）
        // 会在 ViewGroup 派发触摸事件途中拆掉整棵 View 树 → 崩溃；post 到下一帧再重建
        if (page != null) page.post(this::rebuild);
        else rebuild();
    }
    private void chooseWallpaper() {
        int mode = Wallpapers.mode(this);
        int checked = mode == Wallpapers.MODE_CUSTOM ? 0
                : (mode == Wallpapers.MODE_BUILTIN ? 1 : 2);
        SoftUi.singleChoiceDialog(page, "更换壁纸（仅首页生效）",
                new String[]{"从相册选择", "内置渐变壁纸", "无壁纸（移除）"}, checked, idx -> {
                    if (idx == 0) pickWallpaper();
                    else if (idx == 1) useBuiltinWallpaper();
                    else removeWallpaper();
                });
    }
    private void useBuiltinWallpaper() {
        if (Wallpapers.mode(this) == Wallpapers.MODE_BUILTIN) {
            SoftUi.toast(this, "当前已是内置渐变壁纸");
            return;
        }
        Wallpapers.setBuiltin(this);
        SoftUi.toast(this, "已使用内置渐变壁纸");
        rebuild();
    }
    private void removeWallpaper() {
        if (Wallpapers.mode(this) == Wallpapers.MODE_NONE) {
            SoftUi.toast(this, "当前已无壁纸");
            return;
        }
        Wallpapers.clear(this);
        SoftUi.toast(this, "已移除壁纸");
        rebuild();
    }
    private void pickWallpaper() {
        try {
            startActivityForResult(Wallpapers.pickIntent(), REQ_PICK_WALLPAPER);
        } catch (Throwable t) {
            SoftUi.toast(this, "没有可用的相册应用");
        }
    }
    @Override
    @android.annotation.SuppressLint("ThreadConstraint")
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQ_PICK_WALLPAPER || resultCode != RESULT_OK
                || data == null || data.getData() == null) return;
        if (!Wallpapers.importUri(this, data.getData())) return;
        SoftUi.toast(this, "壁纸已更换（仅首页生效）");
        rebuild();
    }
    private void openComponents() {
        startActivity(new Intent(this, SoftUiDemoActivity.class));
    }
    private void openSettings() {
        startActivity(new Intent(this, SettingsDemoActivity.class));
    }
    private void openApiList() {
        startActivity(new Intent(this, ApiListActivity.class));
    }
}
