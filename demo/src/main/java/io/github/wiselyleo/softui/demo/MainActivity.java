/*
 * SoftUi demo app
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui.demo;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import io.github.wiselyleo.softui.SoftUi;
import io.github.wiselyleo.softui.BackActivity;
import io.github.wiselyleo.softui.BackdropView;
/**
 * 演示 App 首页：入口列表（组件示例 / 设置页业务层示例）与更换壁纸。
 */
public class MainActivity extends BackActivity {
    private static final int REQ_PICK_WALLPAPER = 42;
    /** 主题切换 / 换壁纸等 recreate：重建的页面淡入（同原仓库 sFadeOnCreate）。 */
    private static boolean sFadeOnCreate = false;
    private View page;
    private Bitmap wall;
    /** 当前页面构建时的主题明暗（用于主题变化后判断是否重建）。 */
    private boolean builtDark;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SoftUi.initTheme(this, DemoPrefs.themeMode(this));
        builtDark = SoftUi.DARK;
        // 窗口底色跟随当前主题（而不是主题资源里固定的白色）：recreate 淡入时不再闪白
        getWindow().setBackgroundDrawable(
                new android.graphics.drawable.ColorDrawable(SoftUi.CANVAS));
        SoftUi.edgeToEdge(this);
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
                        this::openSettings)));
        root.addView(SoftUi.group(this, "外观"));
        root.addView(SoftUi.card(this,
                SoftUi.toggle(this, "全部控件毛玻璃", DemoPrefs.glassControls(this),
                        this::toggleGlass),
                SoftUi.actionArrowBlock(this, "更换壁纸",
                        Wallpapers.has(this)
                                ? "当前：自选壁纸（可重新选择或恢复默认）"
                                : "当前：内置渐变默认壁纸（可从相册选图作为毛玻璃背景底图）",
                        this::chooseWallpaper)));
        root.addView(SoftUi.group(this, "说明"));
        root.addView(SoftUi.card(this,
                SoftUi.infoBlock(this, "SoftUi",
                        "零依赖 Android UI 组件库；本 Demo 演示全部公开组件"),
                SoftUi.info(this, "版本", "v1.3.21")));
        // 全部控件毛玻璃：复用既有 StaticGlass / Card.enableGlass 给所有控件套高斯模糊背景
        DemoPrefs.applyGlass(this, root);
        setContentView(page);
        if (sFadeOnCreate) {            // 主题切换 / 换壁纸等 recreate 后淡入（420ms Decelerate）
            sFadeOnCreate = false;
            page.setAlpha(0f);
            page.animate().alpha(1f).setDuration(420)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator())
                    .start();
        }
    }
    @Override
    protected void onResume() {
        super.onResume();
        // 设置页里改过「主题模式」/ 系统深色模式切换后回到首页：主题不一致就重建页面
        if (SoftUi.resolveDark(this, DemoPrefs.themeMode(this)) != builtDark) {
            sFadeOnCreate = true;
            recreate();
            return;
        }
        // 登记首页为底层页面：二级页面滑入/滑出/预测返回时作为毛玻璃采样源并压暗（同时复位）
        SoftUi.setUnderlay(page);
        anchorBackdrop();
        // 从二级页面返回后重新对齐采样源 / 偏移，并强制刷新所有玻璃层
        SoftUi.refreshGlass();
    }

    @Override public void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // 清单声明 configChanges="uiMode"：系统深色模式切换不重建 Activity，在这里重新应用主题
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
    /** 切换全局控件毛玻璃：保存选择并重建页面（所有控件改用高斯模糊背景）。 */
    private void toggleGlass(boolean on) {
        DemoPrefs.setGlassControls(this, on);
        SoftUi.toast(this, on ? "已开启全部控件毛玻璃" : "已关闭全部控件毛玻璃");
        sFadeOnCreate = true;
        recreate();
    }
    private void chooseWallpaper() {
        SoftUi.singleChoiceDialog(page, "更换壁纸",
                new String[]{"从相册选择", "恢复默认壁纸"}, 0, idx -> {
                    if (idx == 0) pickWallpaper();
                    else resetWallpaper();
                });
    }
    private void pickWallpaper() {
        try {
            startActivityForResult(Wallpapers.pickIntent(), REQ_PICK_WALLPAPER);
        } catch (Throwable t) {
            SoftUi.toast(this, "没有可用的相册应用");
        }
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQ_PICK_WALLPAPER || resultCode != RESULT_OK
                || data == null || data.getData() == null) return;
        if (!Wallpapers.importUri(this, data.getData())) return;
        SoftUi.toast(this, "壁纸已更换");
        sFadeOnCreate = true;
        recreate();
    }
    private void resetWallpaper() {
        if (!Wallpapers.has(this)) {
            SoftUi.toast(this, "当前已是默认壁纸");
            return;
        }
        Wallpapers.clear(this);
        SoftUi.toast(this, "已恢复默认壁纸");
        sFadeOnCreate = true;
        recreate();
    }
    private void openComponents() {
        startActivity(new Intent(this, SoftUiDemoActivity.class));
    }
    private void openSettings() {
        startActivity(new Intent(this, SettingsDemoActivity.class));
    }
}
