/*
 * SoftUi - Android UI component library
 * Copyright (C)2026 wisely-leo
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui.settings;

/**
 * 一条设置项声明（数据模型），供 {@link SettingsPage} 渲染并绑定到 {@link SettingsStore}。
 *
 * <p>用静态工厂创建，然后链式补充可选配置：</p>
 * <pre>{@code
 * SettingItem.toggle("enable", "启用", true).group("通用");
 * SettingItem.slider("level", "强度", 50f, 0f, 100f, 1f, "%").group("通用");
 * SettingItem.segment("mode", "模式", 1, "省电", "均衡", "性能");
 * SettingItem.text("name", "名称", "", "输入名称");
 * SettingItem.action("reset", "恢复默认", () -> {});
 * }</pre>
 */
public final class SettingItem {

    /** 设置项类型。 */
    public enum Type { TOGGLE, SLIDER, SEGMENT, TEXT, ACTION }

    /** 类型。 */
    public final Type type;
    /** 存储 key（ACTION 类可为 null）。 */
    public final String key;
    /** 显示标题。 */
    public final String title;

    /** 分组标题（可选）。连续同组设置项共享一个分组标题。 */
    public String group;
    /** 依赖的布尔设置 key（可选）：仅当该开关值等于 {@link #dependsOnValue} 时显示本项。 */
    public String dependsOnKey;
    /** 期望的依赖值，默认 true。 */
    public boolean dependsOnValue = true;

    // TOGGLE
    public boolean toggleDefault;

    // SLIDER
    public float sliderDefault;
    public float sliderMin;
    public float sliderMax;
    public float sliderStep;
    public String sliderUnit = "";

    // SEGMENT
    public int segmentDefault;
    public String[] segmentLabels = new String[0];

    // TEXT
    public String textDefault = "";
    public String textHint = "";

    // ACTION
    public Runnable action;

    private SettingItem(Type type, String key, String title) {
        this.type = type;
        this.key = key;
        this.title = title == null ? "" : title;
    }

    /** 布尔开关项。 */
    public static SettingItem toggle(String key, String title, boolean defaultValue) {
        SettingItem it = new SettingItem(Type.TOGGLE, key, title);
        it.toggleDefault = defaultValue;
        return it;
    }

    /** 滑块项（无步长、无单位）。 */
    public static SettingItem slider(String key, String title, float defaultValue,
                                     float min, float max) {
        return slider(key, title, defaultValue, min, max, 0f, "");
    }

    /** 滑块项（可选步长与单位）。 */
    public static SettingItem slider(String key, String title, float defaultValue,
                                     float min, float max, float step, String unit) {
        SettingItem it = new SettingItem(Type.SLIDER, key, title);
        it.sliderDefault = defaultValue;
        it.sliderMin = min;
        it.sliderMax = max;
        it.sliderStep = step;
        it.sliderUnit = unit == null ? "" : unit;
        return it;
    }

    /** 分段选择项。 */
    public static SettingItem segment(String key, String title, int defaultIndex,
                                      String... labels) {
        SettingItem it = new SettingItem(Type.SEGMENT, key, title);
        it.segmentLabels = labels == null ? new String[0] : labels;
        it.segmentDefault = defaultIndex;
        return it;
    }

    /** 文本输入项。 */
    public static SettingItem text(String key, String title,
                                   String defaultValue, String hint) {
        SettingItem it = new SettingItem(Type.TEXT, key, title);
        it.textDefault = defaultValue == null ? "" : defaultValue;
        it.textHint = hint == null ? "" : hint;
        return it;
    }

    /** 动作项（点击触发回调，不落盘）。 */
    public static SettingItem action(String key, String title, Runnable action) {
        SettingItem it = new SettingItem(Type.ACTION, key, title);
        it.action = action;
        return it;
    }

    /** 设置分组标题（链式）。 */
    public SettingItem group(String group) {
        this.group = group;
        return this;
    }

    /** 声明依赖：仅当 {@code key} 对应的布尔开关等于 {@code expected} 时本项才显示（链式）。 */
    public SettingItem dependsOn(String key, boolean expected) {
        this.dependsOnKey = key;
        this.dependsOnValue = expected;
        return this;
    }

    /** 覆盖文本输入提示语（链式）。 */
    public SettingItem hint(String hint) {
        this.textHint = hint == null ? "" : hint;
        return this;
    }

    /** 覆盖滑块单位（链式）。 */
    public SettingItem unit(String unit) {
        this.sliderUnit = unit == null ? "" : unit;
        return this;
    }

    /** 是否声明了可用于存储的 key。 */
    public boolean hasKey() {
        return key != null && key.length() > 0;
    }
}