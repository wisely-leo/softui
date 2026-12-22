/*
 * SoftUi - Android UI component library
 * Copyright (C)2026 wisely-leo
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** {@link UpdateChecker} 的纯 JVM 测试（版本号抽取 / 比较 / JSON 取值 / 结果解析）。 */
public class UpdateCheckerTest {

    @Test
    public void extractVersionDigitsFromTag() {
        assertEquals("1.3.8", UpdateChecker.extractVersionDigits("v1.3.8"));
        assertEquals("47.2", UpdateChecker.extractVersionDigits("v47.2"));
        assertEquals("1.3.9", UpdateChecker.extractVersionDigits("release-1.3.9-rc1"));
        assertEquals("2", UpdateChecker.extractVersionDigits("build2"));
    }

    @Test
    public void extractVersionDigitsReturnsNullWithoutDigits() {
        assertNull(UpdateChecker.extractVersionDigits("release"));
        assertNull(UpdateChecker.extractVersionDigits(""));
        assertNull(UpdateChecker.extractVersionDigits(null));
    }

    @Test
    public void tagToCodePacksMajorMinorPatch() {
        assertEquals(1003008L, UpdateChecker.tagToCode("v1.3.8"));
        assertEquals(1004000L, UpdateChecker.tagToCode("1.4"));
        assertEquals(2000000L, UpdateChecker.tagToCode("v2.0.0"));
        assertEquals(47002000L, UpdateChecker.tagToCode("47.2"));
    }

    @Test
    public void tagToCodeReturnsMinusOneForInvalidTag() {
        assertEquals(-1L, UpdateChecker.tagToCode(null));
        assertEquals(-1L, UpdateChecker.tagToCode("no-version"));
    }

    @Test
    public void isNewerComparesVersionNumbers() {
        assertTrue(UpdateChecker.isNewer("v1.3.9", "1.3.8"));
        assertFalse(UpdateChecker.isNewer("v1.3.8", "1.3.8"));
        assertFalse(UpdateChecker.isNewer("v1.3.7", "1.3.8"));
        assertTrue(UpdateChecker.isNewer("v1.4", "1.3.8"));
        assertTrue(UpdateChecker.isNewer("v2.0.0", "1.9.9"));
    }

    @Test
    public void isNewerFallsBackToStringCompareWhenUnparsable() {
        assertTrue(UpdateChecker.isNewer("nightly", "1.3.8"));
        assertFalse(UpdateChecker.isNewer("nightly", "nightly"));
        assertFalse(UpdateChecker.isNewer(null, "1.3.8"));
        assertFalse(UpdateChecker.isNewer("", "1.3.8"));
    }

    @Test
    public void jsonStrReadsFirstLevelStringField() {
        String body = "{\"tag_name\": \"v1.3.9\", \"name\":\"SoftUi v1.3.9\","
                + "\"draft\":false}";
        assertEquals("v1.3.9", UpdateChecker.jsonStr(body, "tag_name"));
        assertEquals("SoftUi v1.3.9", UpdateChecker.jsonStr(body, "name"));
        assertNull(UpdateChecker.jsonStr(body, "draft"));
        assertNull(UpdateChecker.jsonStr(body, "missing"));
        assertNull(UpdateChecker.jsonStr(null, "tag_name"));
    }

    @Test
    public void parseReportsNewerRelease() {
        String body = "{\"tag_name\":\"v1.3.9\"}";
        UpdateChecker.Result r = UpdateChecker.parse(200, body, "1.3.8");
        assertTrue(r.hasUpdate);
        assertEquals("v1.3.9", r.tag);
        assertEquals("发现新版本 v1.3.9", r.message);
    }

    @Test
    public void parseReportsUpToDate() {
        String body = "{\"tag_name\":\"v1.3.8\"}";
        UpdateChecker.Result r = UpdateChecker.parse(200, body, "1.3.8");
        assertFalse(r.hasUpdate);
        assertEquals("已是最新 1.3.8", r.message);
    }

    @Test
    public void parseReportsHttpError() {
        UpdateChecker.Result r = UpdateChecker.parse(404, null, "1.3.8");
        assertFalse(r.hasUpdate);
        assertEquals("!HTTP 404", r.message);
    }

    @Test
    public void parseReportsUnparsableBody() {
        UpdateChecker.Result r = UpdateChecker.parse(200, "{\"message\":\"Not Found\"}", "1.3.8");
        assertFalse(r.hasUpdate);
        assertNull(r.tag);
        assertEquals("!无法解析版本", r.message);
    }

    @Test
    public void fetchRejectsEmptyRepo() {
        UpdateChecker.Result r = UpdateChecker.fetch("", "1.3.8");
        assertFalse(r.hasUpdate);
        assertEquals("!无仓库地址", r.message);
    }
}