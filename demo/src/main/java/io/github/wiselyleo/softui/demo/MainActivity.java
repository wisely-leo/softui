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
/**
 * 演示 App 首页：入口列表（组件示例 / 设置页业务层示例）与更换壁纸。
 */
public class MainActivity extends SoftUi.BackActivity {
    private static final int REQ_PICK_WALLPAPER = 42;
    private View page;
    private Bitmap wall;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SoftUi.initTheme(this);
        SoftUi.edgeToEdge(this);
        DemoPrefs.apply(this);   // 读取全局毛玻璃控件开关（上次选择）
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
                        "零依赖单文件 Android UI 组件库；本 Demo 演示全部公开组件"),
                SoftUi.info(this, "版本", "v1.3.8")));
        setContentView(page);
    }
    @Override
    protected void onResume() {
        super.onResume();
        // 登记首页为底层页面：二级页面滑入/滑出/预测返回时作为毛玻璃采样源并压暗（同时复位）
        SoftUi.setUnderlay(page);
        anchorBackdrop();
    }
    /** 二级页面退出后把壁纸重新锚定到首页的 BackdropView（避免 anchor 指向已销毁页面）。 */
    private void anchorBackdrop() {
        if (wall == null || !(page instanceof ViewGroup)) return;
        ViewGroup g = (ViewGroup) page;
        for (int i = 0; i < g.getChildCount(); i++) {
            View ch = g.getChildAt(i);
            if (ch instanceof SoftUi.BackdropView) {
                ((SoftUi.BackdropView) ch).setBitmap(wall);
                return;
            }
        }
    }
    /** 切换全局控件毛玻璃：保存选择并重建页面（所有控件改用高斯模糊背景）。 */
    private void toggleGlass(boolean on) {
        DemoPrefs.setGlassControls(this, on);
        SoftUi.toast(this, on ? "已开启全部控件毛玻璃" : "已关闭全部控件毛玻璃");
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
        Intent it = new Intent(Intent.ACTION_GET_CONTENT);
        it.addCategory(Intent.CATEGORY_OPENABLE);
        it.setType("image/*");
        try {
            startActivityForResult(Intent.createChooser(it, "选择壁纸"), REQ_PICK_WALLPAPER);
        } catch (Throwable t) {
            SoftUi.toast(this, "没有可用的相册应用");
        }
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQ_PICK_WALLPAPER || resultCode != RESULT_OK
                || data == null || data.getData() == null) return;
        Bitmap b = Wallpapers.decodeUri(this, data.getData());
        if (b == null) {
            SoftUi.toast(this, "图片解码失败");
            return;
        }
        Wallpapers.set(this, b);
        SoftUi.toast(this, "壁纸已更换");
        recreate();
    }
    private void resetWallpaper() {
        if (!Wallpapers.has(this)) {
            SoftUi.toast(this, "当前已是默认壁纸");
            return;
        }
        Wallpapers.clear(this);
        SoftUi.toast(this, "已恢复默认壁纸");
        recreate();
    }
    private void openComponents() {
        startActivity(new Intent(this, SoftUiDemoActivity.class));
    }
    private void openSettings() {
        startActivity(new Intent(this, SettingsDemoActivity.class));
    }
}
