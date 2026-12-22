/*
 * SoftUi demo app
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui.demo;

import android.os.Bundle;
import android.view.View;

import io.github.wiselyleo.softui.SoftUi;
import io.github.wiselyleo.softui.settings.SettingItem;
import io.github.wiselyleo.softui.settings.SettingsPage;
import io.github.wiselyleo.softui.settings.SettingsStore;

/**
 * 设置页业务层示例：声明设置项 → 渲染 → 自动持久化。
 */
public class SettingsDemoActivity extends SoftUi.BackActivity {
    private SettingsStore store;
    private SettingsPage page;
    private View rootView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SoftUi.initTheme(this);
        SoftUi.edgeToEdge(this);
        DemoPrefs.apply(this);   // 全局毛玻璃控件开关（来自首页）

        // 1) 持久化：使用应用私有 SharedPreferences；同名 key 自动记忆（无参构造为内存实现）
        store = new SettingsStore(this, "softui_demo_settings");

        // 2) 声明设置项并构建页面
        page = SettingsPage.builder(this, "示例设置", store)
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
                .add(SettingItem.action("reset", "恢复全部默认值", this::resetAll).group("操作"))
                .listener(key -> {
                    // 某项设置被修改后立即回调（已写入 store）
                })
                .buildPage();
        rootView = page.root();
        android.graphics.Bitmap wall = Wallpapers.current(this);
        if (wall != null && rootView instanceof android.view.ViewGroup) {
            SoftUi.BackdropView backdrop = new SoftUi.BackdropView(this);
            backdrop.setBitmap(wall);
            ((android.view.ViewGroup) rootView).addView(backdrop, 0,
                    new android.widget.FrameLayout.LayoutParams(
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT));
        }
        setContentView(rootView);
        SoftUi.bindBack(rootView, this::finish);
        SoftUi.slideIn(rootView);   // 从右侧平滑滑入
    }
    /** 顶栏返回按钮：向右滑出（与预测返回方向一致）后关闭页面。 */
    private void close() {
        if (rootView == null) { finish(); return; }
        SoftUi.slideOut(rootView, this::finish);
    }

    /** 恢复已注册设置项的默认值，并把界面同步回最新状态。 */
    private void resetAll() {
        store.resetAll();
        page.refresh();
        SoftUi.toast(this, "已恢复默认值");
    }
}