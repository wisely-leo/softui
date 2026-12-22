/*
 * SoftUi demo app
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui.demo;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * 演示 App 的壁纸：从相册选择后压缩保存到应用私有目录，
 * 各页面创建时通过 {@code SoftUi.scrollingScreen(..., bg)} / {@code BackdropView} 作为毛玻璃背景底图；
 * 未选择壁纸时用内置渐变默认壁纸，保证毛玻璃控件随时有底图可采样。
 */
final class Wallpapers {
    private static final String FILE_NAME = "wallpaper.jpg";
    private static Bitmap cache;
    private static boolean loaded;

    private Wallpapers() {}

    private static File file(Context c) {
        return new File(c.getApplicationContext().getFilesDir(), FILE_NAME);
    }

    /** 当前壁纸；未设置时返回内置的渐变默认壁纸（保证毛玻璃有底图可采样）。 */
    static synchronized Bitmap current(Context c) {
        if (!loaded) {
            loaded = true;
            cache = decodeFile(file(c));
        }
        if (cache != null && !cache.isRecycled()) return cache;
        return defaultWallpaper(c);
    }

    /** 是否为用户自选壁纸（false 时为内置默认壁纸）。 */
    static synchronized boolean has(Context c) {
        if (!loaded) {
            loaded = true;
            cache = decodeFile(file(c));
        }
        return cache != null && !cache.isRecycled();
    }

    private static Bitmap defaultCache;

    /** 内置默认壁纸：蓝紫到橙粉的柔和渐变 + 两个光斑（半分辨率生成，供毛玻璃采样）。 */
    private static synchronized Bitmap defaultWallpaper(Context c) {
        if (defaultCache != null && !defaultCache.isRecycled()) return defaultCache;
        int w = Math.max(1, c.getResources().getDisplayMetrics().widthPixels / 2);
        int h = Math.max(1, c.getResources().getDisplayMetrics().heightPixels / 2);
        try {
            Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            android.graphics.Canvas cv = new android.graphics.Canvas(bmp);
            android.graphics.Paint p = new android.graphics.Paint(
                    android.graphics.Paint.ANTI_ALIAS_FLAG);
            p.setShader(new android.graphics.LinearGradient(0, 0, w, h,
                    new int[]{0xFF3A7BD5, 0xFF6A5ACD, 0xFFB06AB3, 0xFFFFA07A},
                    null, android.graphics.Shader.TileMode.CLAMP));
            cv.drawRect(0, 0, w, h, p);
            p.setShader(null);
            p.setColor(0x40FFFFFF);
            cv.drawCircle(w * 0.25f, h * 0.22f, w * 0.35f, p);
            p.setColor(0x33FFD1DC);
            cv.drawCircle(w * 0.8f, h * 0.7f, w * 0.45f, p);
            defaultCache = bmp;
        } catch (Throwable ignored) {}
        return defaultCache;
    }

    /** 保存并设为当前壁纸（b 为 null 等价于清除）。 */
    static synchronized void set(Context c, Bitmap b) {
        cache = b;
        loaded = true;
        File f = file(c);
        if (b == null) {
            if (f.exists()) {
                try { f.delete(); } catch (Throwable ignored) {}
            }
            return;
        }
        OutputStream out = null;
        try {
            out = new FileOutputStream(f);
            b.compress(Bitmap.CompressFormat.JPEG, 92, out);
        } catch (Throwable ignored) {
        } finally {
            try { if (out != null) out.close(); } catch (Throwable ignored) {}
        }
    }

    static synchronized void clear(Context c) {
        Bitmap old = cache;
        cache = null;
        loaded = true;
        File f = file(c);
        if (f.exists()) {
            try { f.delete(); } catch (Throwable ignored) {}
        }
        if (old != null && !old.isRecycled()) old.recycle();
    }

    private static Bitmap decodeFile(File f) {
        if (f == null || !f.exists()) return null;
        try {
            return BitmapFactory.decodeFile(f.getAbsolutePath());
        } catch (Throwable t) {
            return null;
        }
    }

    /** 从 content Uri 解码壁纸（按屏幕尺寸降采样，避免 OOM）；失败返回 null。 */
    static Bitmap decodeUri(Context c, Uri uri) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            InputStream in1 = c.getContentResolver().openInputStream(uri);
            if (in1 == null) return null;
            try {
                BitmapFactory.decodeStream(in1, null, bounds);
            } finally {
                try { in1.close(); } catch (Throwable ignored) {}
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
            int dmW = c.getResources().getDisplayMetrics().widthPixels;
            int dmH = c.getResources().getDisplayMetrics().heightPixels;
            int target = Math.max(1080, Math.max(dmW, dmH));
            int sample = 1;
            while (bounds.outWidth / sample > target || bounds.outHeight / sample > target) {
                sample *= 2;
            }
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inSampleSize = sample;
            o.inPreferredConfig = Bitmap.Config.ARGB_8888;
            InputStream in2 = c.getContentResolver().openInputStream(uri);
            if (in2 == null) return null;
            try {
                return BitmapFactory.decodeStream(in2, null, o);
            } finally {
                try { in2.close(); } catch (Throwable ignored) {}
            }
        } catch (Throwable t) {
            return null;
        }
    }
}
