/*
 * SoftUi - Android UI component library
 * Copyright (C)2026 wisely-leo
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui.settings;

import android.os.Handler;
import android.os.Looper;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * 版本更新检查：请求 GitHub Releases 的 latest 接口，按版本号比较远端 tag 与本地版本。
 *
 * <p>沿用原 ColorOS_Blur_Enhance 设置页的检查更新逻辑：不引入 JSON 库（{@link #jsonStr}），
 * 从 tag 里抽出数字版本号后换算成可比较的整数（{@link #extractVersionDigits} / {@link #tagToCode}）。</p>
 *
 * <pre>{@code
 * UpdateChecker.check("wisely-leo/SoftUi", "1.3.8",
 *         (hasUpdate, msg) -> status.setText(msg));
 * }</pre>
 */
public final class UpdateChecker {

    /** 检查结果回调（在主线程调用）。 */
    public interface Callback {
        void onResult(boolean hasUpdate, String message);
    }

    /** 检查结果（纯数据，便于单元测试与后台线程传递）。 */
    public static final class Result {
        /** 远端是否有更新的版本。 */
        public final boolean hasUpdate;
        /** 远端 tag（解析失败时为 null）。 */
        public final String tag;
        /** 可直接展示给用户的中文文案。 */
        public final String message;

        Result(boolean hasUpdate, String tag, String message) {
            this.hasUpdate = hasUpdate;
            this.tag = tag;
            this.message = message;
        }
    }

    /** GitHub Releases latest 接口前缀。 */
    public static final String LATEST_API_PREFIX = "https://api.github.com/repos/";
    /** GitHub Releases latest 接口后缀。 */
    public static final String LATEST_API_SUFFIX = "/releases/latest";

    private static final long UNIT_MAJOR = 1000000L;
    private static final long UNIT_MINOR = 1000L;

    private UpdateChecker() {}

    /**
     * 从 tag 中抽取第一段连续的数字/点（如 {@code "v1.3.8"} → {@code "1.3.8"}、
     * {@code "v1.3.9-rc1"} → {@code "1.3.9"}）；抽不到数字时返回 null。
     */
    public static String extractVersionDigits(String tag) {
        if (tag == null) return null;
        int start = -1;
        int end = -1;
        for (int i = 0; i < tag.length(); i++) {
            char ch = tag.charAt(i);
            boolean digit = (ch >= '0' && ch <= '9') || ch == '.';
            if (digit) {
                if (start < 0) start = i;
                end = i + 1;
            } else if (start >= 0) {
                break;
            }
        }
        if (start < 0) return null;
        String num = tag.substring(start, end);
        while (num.startsWith(".")) num = num.substring(1);
        while (num.endsWith(".")) num = num.substring(0, num.length() - 1);
        return num.length() == 0 ? null : num;
    }

    /**
     * 把版本号换算成可比较的长整数：主版本 × 1000000 + 次版本 × 1000 + 修订号
     * （{@code "1.3.8"} → {@code 1003008}）；解析失败返回 -1。
     */
    public static long tagToCode(String tag) {
        String num = extractVersionDigits(tag);
        if (num == null) return -1L;
        String[] parts = num.split("\\.");
        try {
            long major = Long.parseLong(parts[0]);
            long minor = parts.length >= 2 ? parseNumber(parts[1]) : 0L;
            long patch = parts.length >= 3 ? parseNumber(parts[2]) : 0L;
            return major * UNIT_MAJOR + minor * UNIT_MINOR + patch;
        } catch (Throwable ignored) {
            return -1L;
        }
    }

    /** 解析单个版本段的前导数字（"3" → 3，"3beta" → 3，"" → 0）。 */
    private static long parseNumber(String s) {
        if (s == null || s.length() == 0) return 0L;
        int n = 0;
        while (n < s.length() && s.charAt(n) >= '0' && s.charAt(n) <= '9') n++;
        if (n == 0) return 0L;
        try {
            return Long.parseLong(s.substring(0, n));
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    /** 远端 tag 是否比本地版本新；任一方无法解析版本号时退化为字符串比较。 */
    public static boolean isNewer(String remoteTag, String localVersion) {
        if (remoteTag == null || remoteTag.length() == 0) return false;
        long remote = tagToCode(remoteTag);
        long local = tagToCode(localVersion);
        if (remote > 0 && local > 0) return remote > local;
        return !remoteTag.equalsIgnoreCase(localVersion == null ? "" : localVersion);
    }

    /**
     * 从 JSON 里取一级字符串字段（例如 {@code "tag_name":"v1.3.8"}）；
     * 字段不存在或值不是字符串时返回 null。
     */
    public static String jsonStr(String json, String key) {
        if (json == null || key == null) return null;
        String k = "\"" + key + "\"";
        int i = json.indexOf(k);
        if (i < 0) return null;
        int colon = json.indexOf(':', i + k.length());
        if (colon < 0) return null;
        int q1 = colon + 1;
        while (q1 < json.length() && Character.isWhitespace(json.charAt(q1))) q1++;
        if (q1 >= json.length() || json.charAt(q1) != '"') return null;
        int q2 = json.indexOf('"', q1 + 1);
        if (q2 < 0) return null;
        return json.substring(q1 + 1, q2);
    }

    /** 由 HTTP 状态码与响应体得出检查结果（纯函数，便于单元测试）。 */
    public static Result parse(int httpCode, String body, String localVersion) {
        if (httpCode != 200) return new Result(false, null, "!HTTP " + httpCode);
        String tag = jsonStr(body, "tag_name");
        if (tag == null || tag.length() == 0) return new Result(false, null, "!无法解析版本");
        if (isNewer(tag, localVersion)) return new Result(true, tag, "发现新版本 " + tag);
        return new Result(false, tag,
                "已是最新 " + (localVersion == null ? "?" : localVersion));
    }

    /** 后台检查 {@code repo}（如 {@code "wisely-leo/SoftUi"}）的最新 release，回调在主线程。 */
    public static void check(final String repo, final String localVersion, final Callback cb) {
        final Handler main = new Handler(Looper.getMainLooper());
        Thread t = new Thread(() -> {
            final Result r = fetch(repo, localVersion);
            if (cb != null) main.post(() -> cb.onResult(r.hasUpdate, r.message));
        }, "softui-update");
        t.setDaemon(true);
        t.start();
    }

    /** 同步请求最新 release 并比较（可在后台线程调用；网络失败返回 "!网络错误"）。 */
    public static Result fetch(String repo, String localVersion) {
        if (repo == null || repo.length() == 0) return new Result(false, null, "!无仓库地址");
        HttpURLConnection conn = null;
        try {
            String api = LATEST_API_PREFIX + repo + LATEST_API_SUFFIX;
            conn = (HttpURLConnection) new URL(api).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("Accept", "application/vnd.github+json");
            conn.setRequestProperty("User-Agent", "SoftUi-UpdateChecker");
            int code = conn.getResponseCode();
            String body = null;
            if (code == 200) {
                BufferedReader br = null;
                try {
                    br = new BufferedReader(
                            new InputStreamReader(conn.getInputStream(), "UTF-8"));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                    body = sb.toString();
                } finally {
                    if (br != null) {
                        try { br.close(); } catch (Throwable ignored) {}
                    }
                }
            }
            return parse(code, body, localVersion);
        } catch (Throwable t) {
            return new Result(false, null, "!网络错误");
        } finally {
            if (conn != null) {
                try { conn.disconnect(); } catch (Throwable ignored) {}
            }
        }
    }
}
