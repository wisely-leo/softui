/*
 * SoftUi - Android UI component library
 * Copyright (C)2026 wisely-leo
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui.settings;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 设置页持久化封装：把类型化的读写、默认值、变更监听集中到一处。
 *
 * <p>默认用 {@link SharedPreferences} 落盘；无参构造为内存存储（不落盘），
 * 适合单元测试、预览或临时页面。线程模型：所有读写与回调在主线程完成。</p>
 *
 * <pre>{@code
 * SettingsStore store = new SettingsStore(context, "my_settings");
 * boolean enabled = store.getBool("enable", true);
 * store.setBool("enable", false);
 * store.addOnChange(key -> { ... });
 * }</pre>
 */
public class SettingsStore {

    /** 某个 key 的值被写入或移除后回调（写入之后、主线程）。 */
    public interface OnChange {
        void onChanged(String key);
    }

    /** 底层存储抽象：便于替换实现，也便于纯 JVM 单测。 */
    private interface Backend {
        boolean getBoolean(String key, boolean def);
        float getFloat(String key, float def);
        int getInt(String key, int def);
        String getString(String key, String def);
        boolean contains(String key);
        void putBoolean(String key, boolean value);
        void putFloat(String key, float value);
        void putInt(String key, int value);
        void putString(String key, String value);
        void remove(String key);
        void clear();
    }

    /** 内存实现：不落盘。 */
    private static final class MemoryBackend implements Backend {
        private final Map<String, Object> map = new HashMap<>();

        @Override public boolean getBoolean(String key, boolean def) {
            Object v = map.get(key);
            return v instanceof Boolean ? (Boolean) v : def;
        }

        @Override public float getFloat(String key, float def) {
            Object v = map.get(key);
            return v instanceof Number ? ((Number) v).floatValue() : def;
        }

        @Override public int getInt(String key, int def) {
            Object v = map.get(key);
            return v instanceof Number ? ((Number) v).intValue() : def;
        }

        @Override public String getString(String key, String def) {
            Object v = map.get(key);
            return v instanceof String ? (String) v : def;
        }

        @Override public boolean contains(String key) {
            return map.containsKey(key);
        }

        @Override public void putBoolean(String key, boolean value) { map.put(key, value); }

        @Override public void putFloat(String key, float value) { map.put(key, value); }

        @Override public void putInt(String key, int value) { map.put(key, value); }

        @Override public void putString(String key, String value) { map.put(key, value); }

        @Override public void remove(String key) { map.remove(key); }

        @Override public void clear() { map.clear(); }
    }

    /** SharedPreferences 实现。 */
    private static final class PrefsBackend implements Backend {
        private final SharedPreferences prefs;

        PrefsBackend(SharedPreferences prefs) {
            this.prefs = prefs;
        }

        @Override public boolean getBoolean(String key, boolean def) {
            try { return prefs.getBoolean(key, def); } catch (ClassCastException e) { return def; }
        }

        @Override public float getFloat(String key, float def) {
            try { return prefs.getFloat(key, def); } catch (ClassCastException e) { return def; }
        }

        @Override public int getInt(String key, int def) {
            try { return prefs.getInt(key, def); } catch (ClassCastException e) { return def; }
        }

        @Override public String getString(String key, String def) {
            try { return prefs.getString(key, def); } catch (ClassCastException e) { return def; }
        }

        @Override public boolean contains(String key) { return prefs.contains(key); }

        @Override public void putBoolean(String key, boolean value) {
            prefs.edit().putBoolean(key, value).apply();
        }

        @Override public void putFloat(String key, float value) {
            prefs.edit().putFloat(key, value).apply();
        }

        @Override public void putInt(String key, int value) {
            prefs.edit().putInt(key, value).apply();
        }

        @Override public void putString(String key, String value) {
            prefs.edit().putString(key, value).apply();
        }

        @Override public void remove(String key) {
            prefs.edit().remove(key).apply();
        }

        @Override public void clear() {
            prefs.edit().clear().apply();
        }
    }

    private final Backend backend;
    private final Map<String, SettingItem> schema = new LinkedHashMap<>();
    private final List<OnChange> listeners = new CopyOnWriteArrayList<>();

    /** 内存存储（不落盘）：适合单元测试或临时预览。 */
    public SettingsStore() {
        this.backend = new MemoryBackend();
    }

    /** 基于应用私有 SharedPreferences 的存储。 */
    public SettingsStore(Context context, String prefsName) {
        this(prefsOf(context, prefsName));
    }

    /** 直接包裹已有的 SharedPreferences。 */
    public SettingsStore(SharedPreferences prefs) {
        if (prefs == null) throw new IllegalArgumentException("prefs == null");
        this.backend = new PrefsBackend(prefs);
    }

    private static SharedPreferences prefsOf(Context context, String prefsName) {
        if (context == null) throw new IllegalArgumentException("context == null");
        Context app = context.getApplicationContext();
        Context c = app != null ? app : context;
        return c.getSharedPreferences(prefsName, Context.MODE_PRIVATE);
    }

    /**
     * 注册设置项（用于默认值查询、{@link #reset(SettingItem)} 等）。同名 key 会覆盖旧定义。
     */
    public SettingsStore register(SettingItem... items) {
        if (items != null) {
            for (SettingItem it : items) {
                if (it != null && it.hasKey()) schema.put(it.key, it);
            }
        }
        return this;
    }

    /** 批量注册设置项。 */
    public SettingsStore register(Collection<SettingItem> items) {
        if (items != null) {
            for (SettingItem it : items) {
                if (it != null && it.hasKey()) schema.put(it.key, it);
            }
        }
        return this;
    }

    // ---- 类型化读写 ----

    public boolean getBool(String key, boolean def) {
        return backend.getBoolean(key, def);
    }

    public float getFloat(String key, float def) {
        return backend.getFloat(key, def);
    }

    public int getInt(String key, int def) {
        return backend.getInt(key, def);
    }

    public String getString(String key, String def) {
        return backend.getString(key, def);
    }

    public boolean contains(String key) {
        return backend.contains(key);
    }

    public void setBool(String key, boolean value) {
        backend.putBoolean(key, value);
        notifyChanged(key);
    }

    public void setFloat(String key, float value) {
        backend.putFloat(key, value);
        notifyChanged(key);
    }

    public void setInt(String key, int value) {
        backend.putInt(key, value);
        notifyChanged(key);
    }

    public void setString(String key, String value) {
        backend.putString(key, value);
        notifyChanged(key);
    }

    /** 移除某个 key（之后读取会回退到调用方/设置项提供的默认值）。 */
    public void remove(String key) {
        backend.remove(key);
        notifyChanged(key);
    }

    /** 清空全部存储数据（保留已注册的设置项表结构）。 */
    public void clear() {
        backend.clear();
        for (String key : schema.keySet()) notifyChanged(key);
    }

    // ---- 主题模式（沿用原 ColorOS_Blur_Enhance 设置页：跟随系统 / 浅色 / 深色） ----
    /** 主题模式：跟随系统（默认）。 */
    public static final int THEME_SYSTEM = 0;
    /** 主题模式：浅色。 */
    public static final int THEME_LIGHT = 1;
    /** 主题模式：深色。 */
    public static final int THEME_DARK = 2;
    /**
     * 主题模式存储键。可直接配合
     * {@code SettingItem.segment(SettingsStore.KEY_THEME_MODE, "主题模式", 0, "跟随系统", "浅色", "深色")}
     * 声明为设置项（序号即模式值，与 {@link io.github.wiselyleo.softui.SoftUi#initTheme} 的 mode 一致）。
     */
    public static final String KEY_THEME_MODE = "theme_mode";

    /** 当前主题模式：{@link #THEME_SYSTEM} / {@link #THEME_LIGHT} / {@link #THEME_DARK}。 */
    public int getThemeMode() {
        return getInt(KEY_THEME_MODE, THEME_SYSTEM);
    }

    /** 设置主题模式（非法值回退为跟随系统），并通知变更监听。 */
    public SettingsStore setThemeMode(int mode) {
        if (mode != THEME_LIGHT && mode != THEME_DARK) mode = THEME_SYSTEM;
        setInt(KEY_THEME_MODE, mode);
        return this;
    }

    /** 宿主应用版本名（如 "1.3.8"）；读取失败返回 "?"。 */
    @SuppressWarnings("deprecation")
    public static String appVersionName(Context context) {
        if (context == null) return "?";
        try {
            android.content.pm.PackageInfo pi = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
            if (pi.versionName != null && pi.versionName.length() > 0) return pi.versionName;
        } catch (Throwable ignored) {}
        return "?";
    }

    /** 宿主应用版本号（versionCode）；读取失败返回 0。 */
    @SuppressWarnings("deprecation")
    public static long appVersionCode(Context context) {
        if (context == null) return 0L;
        try {
            android.content.pm.PackageInfo pi = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
            if (android.os.Build.VERSION.SDK_INT >= 28) return pi.getLongVersionCode();
            return pi.versionCode;
        } catch (Throwable ignored) {}
        return 0L;
    }

    // ---- 按 SettingItem 的类型化读写 ----

    /** 按设置项类型读取当前值；未存储过时返回该项声明的默认值（ACTION 返回 null）。 */
    public Object get(SettingItem item) {
        if (item == null) return null;
        switch (item.type) {
            case TOGGLE:  return getBool(item.key, item.toggleDefault);
            case SLIDER:  return getFloat(item.key, item.sliderDefault);
            case SEGMENT: return getInt(item.key, item.segmentDefault);
            case TEXT:    return getString(item.key, item.textDefault);
            case ACTION:
            default:      return null;
        }
    }

    /** 按设置项类型写入值；接受 Boolean / Number / String，类型不符时忽略。 */
    public void set(SettingItem item, Object value) {
        if (item == null || !item.hasKey() || value == null) return;
        switch (item.type) {
            case TOGGLE:
                if (value instanceof Boolean) setBool(item.key, (Boolean) value);
                break;
            case SLIDER:
                if (value instanceof Number) setFloat(item.key, ((Number) value).floatValue());
                break;
            case SEGMENT:
                if (value instanceof Number) setInt(item.key, ((Number) value).intValue());
                break;
            case TEXT:
                setString(item.key, String.valueOf(value));
                break;
            case ACTION:
            default:
                break;
        }
    }

    /** 设置项声明的默认值（ACTION 返回 null）。 */
    public Object defaultValueOf(SettingItem item) {
        if (item == null) return null;
        switch (item.type) {
            case TOGGLE:  return item.toggleDefault;
            case SLIDER:  return item.sliderDefault;
            case SEGMENT: return item.segmentDefault;
            case TEXT:    return item.textDefault;
            case ACTION:
            default:      return null;
        }
    }

    /** 当前值是否等于该项声明的默认值。 */
    public boolean isDefault(SettingItem item) {
        Object cur = get(item);
        Object def = defaultValueOf(item);
        if (cur instanceof Float && def instanceof Float) {
            return Math.abs((Float) cur - (Float) def) < 1e-4f;
        }
        return Objects.equals(cur, def);
    }

    /** 把该项恢复到默认值（写入并通知监听）。 */
    public void reset(SettingItem item) {
        if (item == null || item.type == SettingItem.Type.ACTION) return;
        set(item, defaultValueOf(item));
    }

    /** 把已注册的所有设置项恢复到默认值。 */
    public void resetAll() {
        for (SettingItem it : schema.values()) reset(it);
    }

    // ---- 变更监听 ----

    /** 添加变更监听（重复添加同一实例会被忽略）。 */
    public void addOnChange(OnChange listener) {
        if (listener != null && !listeners.contains(listener)) listeners.add(listener);
    }

    /** 移除变更监听。 */
    public void removeOnChange(OnChange listener) {
        if (listener != null) listeners.remove(listener);
    }

    private void notifyChanged(String key) {
        if (key == null || listeners.isEmpty()) return;
        for (OnChange l : listeners) {
            try {
                l.onChanged(key);
            } catch (Throwable ignored) {
                // 单个监听者异常不应影响其他监听者与写入流程
            }
        }
    }
}
