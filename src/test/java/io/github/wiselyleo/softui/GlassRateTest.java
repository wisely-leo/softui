/*
 * SoftUi - Android UI library
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;
/**
 * 毛玻璃采样帧率策略：半径 ≤50dp 满帧；>50dp 逐步降帧，最低 30fps。
 */
public class GlassRateTest {
    @Test public void atOrBelowKneeIsFullRate() {
        assertEquals(60f, GlassRate.sampleFps(0f), 0.001f);
        assertEquals(60f, GlassRate.sampleFps(30f), 0.001f);
        assertEquals(60f, GlassRate.sampleFps(50f), 0.001f);
        assertEquals(0L, GlassRate.sampleIntervalMs(50f));
    }
    @Test public void aboveKneeDecreasesProgressively() {
        float f60 = GlassRate.sampleFps(60f);
        float f75 = GlassRate.sampleFps(75f);
        assertEquals(50f, f60, 0.05f);
        assertEquals(40f, f75, 0.05f);
        assertTrue(f60 < 60f && f75 < f60);
        assertEquals(20L, GlassRate.sampleIntervalMs(60f));
        assertEquals(25L, GlassRate.sampleIntervalMs(75f));
    }
    @Test public void neverBelow30Fps() {
        assertEquals(30f, GlassRate.sampleFps(100f), 0.001f);
        assertEquals(30f, GlassRate.sampleFps(150f), 0.001f);
        assertEquals(30f, GlassRate.sampleFps(500f), 0.001f);
        long interval = GlassRate.sampleIntervalMs(100f);
        assertEquals(34L, interval); // ceil(1000 / 30)
        assertEquals(interval, GlassRate.sampleIntervalMs(500f));
    }
    @Test public void predictiveBackFlagToggles() {
        GlassRate.setPredictiveBackActive(true);
        assertTrue(GlassRate.predictiveBackActive());
        GlassRate.setPredictiveBackActive(false);
        assertTrue(!GlassRate.predictiveBackActive());
    }
}