/*
 * SoftUi demo app
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui.demo;

import android.content.Context;
import io.github.wiselyleo.softui.SoftUi;

/**
 * 演示 App 的偏好：目前只有「全部控件毛玻璃」开关。
 * 保存后同步到 {@link SoftUi#setGlassControls(boolean)}，
 * 页面由 {@code SoftUi.scrollingScreen} 创建时自动生效。
 */
final class DemoPrefs {
    private static final String FILE = "softui_demo";
    private static final String KEY_GLASS = "glass_controls";
    private DemoPrefs() {}

    /** 是否开启全部控件毛玻璃。 */
    static boolean glassControls(Context c) {
        return c.getSharedPreferences(FILE, Context.MODE_PRIVATE).getBoolean(KEY_GLASS, false);
    }

    /** 保存开关并同步到 SoftUi。 */
    static void setGlassControls(Context c, boolean on) {
        c.getSharedPreferences(FILE, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_GLASS, on).apply();
        SoftUi.setGlassControls(on);
    }

    /** 在构建页面前把开关同步给 SoftUi。 */
    static void apply(Context c) {
        SoftUi.setGlassControls(glassControls(c));
    }
}
