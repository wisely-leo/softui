/*
 * SoftUi - Android UI component library
 * Copyright (C)2026 wisely-leo
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** {@link SettingItem} 的声明与链式配置测试（纯 JVM）。 */
public class SettingItemTest {

    @Test
    public void toggleFactorySetsDefaults() {
        SettingItem it = SettingItem.toggle("enable", "启用", true);
        assertEquals(SettingItem.Type.TOGGLE, it.type);
        assertEquals("enable", it.key);
        assertEquals("启用", it.title);
        assertEquals("enable", it.key);
        assertTrue(it.toggleDefault);
        assertTrue(it.hasKey());
        assertNull(it.dependsOnKey);
    }

    @Test
    public void sliderFactoryShortOverloadDefaults() {
        SettingItem it = SettingItem.slider("level", "强度", 50f, 0f, 100f);
        assertEquals(SettingItem.Type.SLIDER, it.type);
        assertEquals(50f, it.sliderDefault, 0f);
        assertEquals(0f, it.sliderMin, 0f);
        assertEquals(100f, it.sliderMax, 0f);
        assertEquals(0f, it.sliderStep, 0f);
        assertEquals("", it.sliderUnit);
    }

    @Test
    public void sliderFactoryFullOverload() {
        SettingItem it = SettingItem.slider("level", "强度", 30f, 5f, 120f, 5f, "s");
        assertEquals(30f, it.sliderDefault, 0f);
        assertEquals(5f, it.sliderMin, 0f);
        assertEquals(120f, it.sliderMax, 0f);
        assertEquals(5f, it.sliderStep, 0f);
        assertEquals("s", it.sliderUnit);
    }

    @Test
    public void sliderFactoryNullUnitBecomesEmpty() {
        SettingItem it = SettingItem.slider("x", "X", 1f, 0f, 2f, 1f, null);
        assertEquals("", it.sliderUnit);
    }

    @Test
    public void segmentFactory() {
        SettingItem it = SettingItem.segment("mode", "模式", 1, "省电", "均衡", "性能");
        assertEquals(SettingItem.Type.SEGMENT, it.type);
        assertEquals(1, it.segmentDefault);
        assertEquals(3, it.segmentLabels.length);
        assertEquals("省电", it.segmentLabels[0]);
        assertEquals("均衡", it.segmentLabels[1]);
        assertEquals("性能", it.segmentLabels[2]);
    }

    @Test
    public void segmentFactoryNullLabelsBecomesEmpty() {
        SettingItem it = SettingItem.segment("mode", "模式", 0, (String[]) null);
        assertNotNull(it.segmentLabels);
        assertEquals(0, it.segmentLabels.length);
    }

    @Test
    public void textFactoryNullSafe() {
        SettingItem it = SettingItem.text("name", "名称", null, null);
        assertEquals("", it.textDefault);
        assertEquals("", it.textHint);
    }

    @Test
    public void actionFactoryAndKeylessAction() {
        final int[] calls = {0};
        SettingItem it = SettingItem.action("reset", "恢复默认", () -> calls[0]++);
        assertEquals(SettingItem.Type.ACTION, it.type);
        assertTrue(it.hasKey());
        assertNotNull(it.action);
        it.action.run();
        assertEquals(1, calls[0]);

        SettingItem keyless = SettingItem.action(null, "无 key 动作", () -> {});
        assertFalse(keyless.hasKey());
    }

    @Test
    public void titleNullBecomesEmpty() {
        SettingItem it = SettingItem.toggle("k", null, false);
        assertEquals("", it.title);
    }

    @Test
    public void chainedConfiguration() {
        SettingItem it = SettingItem.slider("timeout", "超时", 30f, 5f, 120f)
                .group("高级")
                .dependsOn("enable", true)
                .hint("提示")
                .unit("ms");
        assertEquals("高级", it.group);
        assertEquals("enable", it.dependsOnKey);
        assertTrue(it.dependsOnValue);
        assertEquals("提示", it.textHint);
        assertEquals("ms", it.sliderUnit);
    }

    @Test
    public void dependsOnFalseExpected() {
        SettingItem it = SettingItem.toggle("x", "X", true).dependsOn("other", false);
        assertEquals("other", it.dependsOnKey);
        assertFalse(it.dependsOnValue);
    }

    @Test
    public void emptyKeyIsNotStorable() {
        assertFalse(SettingItem.toggle("", "空", true).hasKey());
        assertFalse(SettingItem.toggle(null, "空", true).hasKey());
    }
}