/*
 * SoftUi demo app
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui.demo;

import android.content.Context;
import android.view.View;

import io.github.wiselyleo.softui.SoftUi;
import io.github.wiselyleo.softui.settings.SettingsStore;

/**
 * 演示 App 的偏好：目前只有「全部控件毛玻璃」开关。
 * 开启后各页面在内容构建完成后调用 {@link #applyGlass(Context, View)}，
 * 复用 {@link SoftUi#glassAll(View)} 给页面内容套上既有毛玻璃（StaticGlass / Card.enableGlass）。
 */
final class DemoPrefs {
    private static final String FILE = "softui_demo";
    /** 设置页业务层示例使用的 SharedPreferences 名（「主题模式」等设置全局生效）。 */
    static final String SETTINGS_FILE = "softui_demo_settings";
    private static final String KEY_GLASS = "glass_controls";

    private DemoPrefs() {}

    /** 是否开启全部控件毛玻璃。 */
    static boolean glassControls(Context c) {
        return c.getSharedPreferences(FILE, Context.MODE_PRIVATE).getBoolean(KEY_GLASS, false);
    }

    /** 当前主题模式：0 跟随系统 / 1 浅色 / 2 深色（与设置页「主题模式」同源，全局生效）。 */
    static int themeMode(Context c) {
        return new SettingsStore(c, SETTINGS_FILE).getThemeMode();
    }

    /** 保存开关（下次构建页面时生效；由调用方负责 recreate）。 */
    static void setGlassControls(Context c, boolean on) {
        c.getSharedPreferences(FILE, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_GLASS, on).apply();
    }

    /** 开关开启时给 root 下所有带圆角实心背景的控件套毛玻璃背景（复用 SoftUi.glassAll）。 */
    static void applyGlass(Context c, View root) {
        if (root != null && glassControls(c)) SoftUi.glassAll(root);
    }
}
