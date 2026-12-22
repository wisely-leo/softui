/*
 * SoftUi - Android UI library
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * 控件毛玻璃着色规则：带重点色（强调色 / 彩色填充）的控件走对应颜色的彩色毛玻璃，其余保持中性毛玻璃。
 */
public class GlassTintTest {

    @Test public void accentColorDetected() {
        // 默认强调色（蓝）、角标红、绿色都算重点色
        assertTrue(SoftUi.isAccentColor(0xFF007AFF));
        assertTrue(SoftUi.isAccentColor(0xFFFF3B30));
        assertTrue(SoftUi.isAccentColor(0xFF34C759));
    }

    @Test public void neutralColorsAreNotAccent() {
        assertFalse(SoftUi.isAccentColor(0xFFFFFFFF)); // 白（Card / 表面色）
        assertFalse(SoftUi.isAccentColor(0xFF000000)); // 黑
        assertFalse(SoftUi.isAccentColor(0xFF808080)); // 灰
        assertFalse(SoftUi.isAccentColor(0xFF1C1C1E)); // 深色表面
        assertFalse(SoftUi.isAccentColor(0xFFF2F2F7)); // 浅色画布
    }

    @Test public void tooTransparentColorIsNotAccent() {
        assertFalse(SoftUi.isAccentColor(0x14007AFF)); // 8% 不透明度的强调色不算
        assertTrue(SoftUi.isAccentColor(0x33007AFF));  // 20% 以上开始算
    }

    @Test public void accentFillTintKeepsHueAndIsTranslucent() {
        int tint = SoftUi.glassTint(0xFF007AFF);
        assertEquals(0x007AFF, tint & 0x00FFFFFF);      // 色相来自重点色
        int accentA = tint >>> 24;
        int expect = (int) (255 * SoftUi.GLASS_ACCENT_ALPHA + 0.5f);
        assertEquals(expect, accentA);
        assertTrue("彩色毛玻璃要半透明才能透出模糊底图: " + accentA, accentA < 200);
    }

    @Test public void neutralTintUsesFillColor() {
        int white = SoftUi.glassTint(0xFFFFFFFF);
        assertEquals(0xFFFFFF, white & 0x00FFFFFF);
        int subtle = SoftUi.glassTint(0x14000000);
        assertEquals(0, subtle & 0x00FFFFFF);
        assertTrue((subtle >>> 24) > 0);
    }

    @Test public void darkNeutralTintUsesDarkSurfaceInsteadOfWhiteFill() {
        // 深色 INPUT_FILL / BTN_SUBTLE 是低透明度白色，若沿用填充色会得到浅色玻璃
        boolean old = SoftUi.DARK;
        try {
            SoftUi.DARK = true;
            int input = SoftUi.glassTint(0x1FFFFFFF);
            assertEquals(0x1C1C1E, input & 0x00FFFFFF);
            assertTrue("深色中性玻璃要带深色着色: " + Integer.toHexString(input), (input >>> 24) >= 128);
            int plain = SoftUi.glassTint(0x00000000);
            assertEquals(0x1C1C1E, plain & 0x00FFFFFF);
            // 深色下的重点色仍走对应颜色的彩色毛玻璃
            int accent = SoftUi.glassTint(0xFF0A84FF);
            assertEquals(0x0A84FF, accent & 0x00FFFFFF);
        } finally {
            SoftUi.DARK = old;
        }
    }

    @Test public void accentAlphaIsConfigurable() {
        float old = SoftUi.GLASS_ACCENT_ALPHA;
        try {
            SoftUi.GLASS_ACCENT_ALPHA = 0.5f;
            int half = SoftUi.glassTint(0xFF007AFF);
            assertEquals(128, half >>> 24);
        } finally {
            SoftUi.GLASS_ACCENT_ALPHA = old;
        }
    }
}
