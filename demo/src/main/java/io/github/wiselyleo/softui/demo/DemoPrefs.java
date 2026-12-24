/*
 * SoftUi demo app
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui.demo;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;

import java.io.File;
import java.util.Map;

import io.github.wiselyleo.softui.SoftUi;
import io.github.wiselyleo.softui.settings.SettingsStore;

/**
 * 演示 App 的偏好：全部控件毛玻璃开关、主题模式、壁纸模式统一存到同一个 SharedPreferences 文件。
 * 旧版本分散在 {@code softui_demo_settings} / {@code softui_demo_wallpaper} 两个文件里，
 * 首次读取时自动迁移并删除旧文件（冷启动需要同步解析的 XML 文件 3 → 1）。
 * 开启控件毛玻璃后各页面在内容构建完成后调用 {@link #applyGlass(Context, View)}，
 * 复用 {@link SoftUi#glassAll(View)} 给页面内容套上既有毛玻璃（StaticGlass / Card.enableGlass）。
 */
final class DemoPrefs {
    private static final String FILE = "softui_demo";
    /** 设置页业务层示例使用的 SharedPreferences 名（与其它 demo 偏好同文件，全局生效）。 */
    static final String SETTINGS_FILE = FILE;
    private static final String KEY_GLASS = "glass_controls";
    private static final String[] LEGACY_FILES = {
            "softui_demo_settings", "softui_demo_wallpaper"
    };
    private static boolean migrated;

    private DemoPrefs() {}

    private static SharedPreferences prefs(Context c) {
        Context app = c.getApplicationContext();
        return (app != null ? app : c).getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    /** 把旧版分散的 SharedPreferences 迁移到统一文件（只在旧文件存在时读一次，之后不再产生 IO）。 */
    static void ensureMigrated(Context c) {
        if (migrated || c == null) return;
        migrated = true;
        Context app = c.getApplicationContext();
        if (app == null) app = c;
        for (String legacy : LEGACY_FILES) migrate(app, legacy);
    }

    private static void migrate(Context app, String legacy) {
        try {
            File dir = new File(app.getFilesDir().getParentFile(), "shared_prefs");
            if (!new File(dir, legacy + ".xml").exists()) return;
            SharedPreferences old = app.getSharedPreferences(legacy, Context.MODE_PRIVATE);
            SharedPreferences cur = app.getSharedPreferences(FILE, Context.MODE_PRIVATE);
            Map<String, ?> all = old.getAll();
            if (!all.isEmpty()) {
                SharedPreferences.Editor edit = cur.edit();
                boolean changed = false;
                for (Map.Entry<String, ?> en : all.entrySet()) {
                    String key = en.getKey();
                    if (key == null || cur.contains(key)) continue;
                    Object val = en.getValue();
                    if (val instanceof Boolean) {
                        edit.putBoolean(key, (Boolean) val); changed = true;
                    } else if (val instanceof Integer) {
                        edit.putInt(key, (Integer) val); changed = true;
                    } else if (val instanceof Long) {
                        edit.putLong(key, (Long) val); changed = true;
                    } else if (val instanceof Float) {
                        edit.putFloat(key, (Float) val); changed = true;
                    } else if (val instanceof String) {
                        edit.putString(key, (String) val); changed = true;
                    }
                }
                if (changed) edit.apply();
            }
            app.deleteSharedPreferences(legacy);
        } catch (Throwable ignored) {}
    }

    /** 是否开启全部控件毛玻璃。 */
    static boolean glassControls(Context c) {
        ensureMigrated(c);
        return prefs(c).getBoolean(KEY_GLASS, false);
    }

    /** 当前主题模式：0 跟随系统 / 1 浅色 / 2 深色（与设置页「主题模式」同源，全局生效）。 */
    static int themeMode(Context c) {
        ensureMigrated(c);
        return new SettingsStore(c, SETTINGS_FILE).getThemeMode();
    }

    /** 保存开关（下次构建页面时生效；由调用方负责重建页面）。 */
    static void setGlassControls(Context c, boolean on) {
        ensureMigrated(c);
        prefs(c).edit().putBoolean(KEY_GLASS, on).apply();
    }

    /** 开关开启时给 root 下所有带圆角实心背景的控件套毛玻璃背景，返回处理数量（复用 SoftUi.glassAll）。 */
    static int applyGlass(Context c, View root) {
        if (root != null && glassControls(c)) return SoftUi.glassAll(root);
        return 0;
    }
}
