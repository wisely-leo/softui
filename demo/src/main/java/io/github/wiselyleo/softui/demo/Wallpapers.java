/*
 * SoftUi demo app
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui.demo;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * 演示 App 的壁纸：从相册选择后压缩保存到应用私有目录，或使用内置渐变壁纸。
 * 壁纸只在一级界面（首页 {@link MainActivity}）生效：首页创建时通过
 * {@code SoftUi.scrollingScreen(..., bg)} 作为毛玻璃背景底图；二级页面不采样壁纸。
 * 默认没有壁纸（页面使用主题底色），原内置渐变默认壁纸改为「更换壁纸」里的一个可选项。
 */
final class Wallpapers {
    private static final String FILE_NAME = "wallpaper.jpg";
    /** 壁纸模式与其它 demo 偏好合并在同一个 SharedPreferences 文件里（旧文件由 DemoPrefs 迁移）。 */
    private static final String PREF = "softui_demo";
    private static final String KEY_MODE = "mode";
    /** 无壁纸（默认）：页面使用主题底色。 */
    static final int MODE_NONE = 0;
    /** 内置渐变壁纸（原默认壁纸，现为可选项）。 */
    static final int MODE_BUILTIN = 1;
    /** 用户从相册选择的自选壁纸。 */
    static final int MODE_CUSTOM = 2;

    private static Bitmap cache;
    private static boolean loaded;

    private Wallpapers() {}

    private static File file(Context c) {
        return new File(c.getApplicationContext().getFilesDir(), FILE_NAME);
    }

    private static android.content.SharedPreferences prefs(Context c) {
        DemoPrefs.ensureMigrated(c);
        return c.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    /** 当前壁纸模式：无壁纸 / 内置渐变 / 自选。兼容旧版：只有文件没有标记时视为自选壁纸。 */
    static synchronized int mode(Context c) {
        android.content.SharedPreferences sp = prefs(c);
        if (sp.contains(KEY_MODE)) return sp.getInt(KEY_MODE, MODE_NONE);
        return file(c).exists() ? MODE_CUSTOM : MODE_NONE;
    }

    private static void saveMode(Context c, int mode) {
        prefs(c).edit().putInt(KEY_MODE, mode).apply();
    }

    /** 当前壁纸；未设置（MODE_NONE）时返回 null（页面用主题底色）。壁纸只用于一级首页。 */
    static synchronized Bitmap current(Context c) {
        int m = mode(c);
        if (m == MODE_BUILTIN) return defaultWallpaper(c);
        if (m != MODE_CUSTOM) return null;
        if (!loaded) {
            loaded = true;
            cache = decodeFile(c, file(c));
        }
        if (cache != null && !cache.isRecycled()) return cache;
        return null;
    }

    /** 是否已启用壁纸（内置渐变或自选）。 */
    static synchronized boolean has(Context c) {
        return current(c) != null;
    }

    private static Bitmap defaultCache;

    /** 内置渐变壁纸（原默认壁纸，现作为「更换壁纸」的可选项）：蓝紫到橙粉的柔和渐变 + 两个光斑。 */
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

    /** 保存并设为当前壁纸（自选相册图片；b 为 null 等价于清除）。 */
    static synchronized void set(Context c, Bitmap b) {
        if (b == null) { clear(c); return; }
        cache = b;
        loaded = true;
        saveMode(c, MODE_CUSTOM);
        File f = file(c);
        OutputStream out = null;
        try {
            out = new FileOutputStream(f);
            b.compress(Bitmap.CompressFormat.JPEG, 92, out);
        } catch (Throwable ignored) {
        } finally {
            try { if (out != null) out.close(); } catch (Throwable ignored) {}
        }
    }

    /** 选择内置渐变壁纸（原默认壁纸，现为可选项）：删除自选文件并切换模式。 */
    static synchronized void setBuiltin(Context c) {
        cache = null;
        loaded = true;
        saveMode(c, MODE_BUILTIN);
        File f = file(c);
        if (f.exists()) {
            try { f.delete(); } catch (Throwable ignored) {}
        }
    }

    /** 移除壁纸：回到默认（无壁纸，页面使用主题底色）。 */
    static synchronized void clear(Context c) {
        Bitmap old = cache;
        cache = null;
        loaded = true;
        saveMode(c, MODE_NONE);
        File f = file(c);
        if (f.exists()) {
            try { f.delete(); } catch (Throwable ignored) {}
        }
        if (old != null && !old.isRecycled()) old.recycle();
    }

    /** 单张壁纸大小上限（沿用原 ColorOS_Blur_Enhance 设置页：15MB）。 */
    private static final long MAX_BYTES = 15L * 1024L * 1024L;

    /**
     * 选择背景图的 Intent：系统文档选择器（ACTION_OPEN_DOCUMENT），无需存储权限，
     * 只读取用户主动选中的那一张图；带持久化读权限标记（沿用原 ColorOS_Blur_Enhance 设置页）。
     */
    static Intent pickIntent() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("image/*");
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        return i;
    }

    /** 从用户选中的 Uri 导入壁纸：限制 15MB、申请持久读权限、按屏幕尺寸降采样解码并保存。 */
    static boolean importUri(Context c, Uri uri) {
        if (c == null || uri == null) return false;
        try {
            c.getContentResolver().takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Throwable ignored) {}
        long size = querySize(c, uri);
        if (size > MAX_BYTES) {
            io.github.wiselyleo.softui.SoftUi.toast(c, "图片过大（超过 15MB），请换一张", true);
            return false;
        }
        Bitmap b = decodeUri(c, uri);
        if (b == null) {
            io.github.wiselyleo.softui.SoftUi.toast(c, "图片解码失败");
            return false;
        }
        set(c, b);
        return true;
    }

    /** 查询 Uri 对应文件大小（拿不到返回 -1）。 */
    private static long querySize(Context c, Uri uri) {
        android.database.Cursor cur = null;
        try {
            cur = c.getContentResolver().query(uri,
                    new String[]{ android.provider.OpenableColumns.SIZE }, null, null, null);
            if (cur != null && cur.moveToFirst()) {
                int idx = cur.getColumnIndex(android.provider.OpenableColumns.SIZE);
                if (idx >= 0 && !cur.isNull(idx)) return cur.getLong(idx);
            }
        } catch (Throwable ignored) {
        } finally {
            try { if (cur != null) cur.close(); } catch (Throwable ignored) {}
        }
        return -1;
    }

    /** 壁纸解码目标：最长边取半屏，与内置渐变壁纸的 w/2 × h/2 尺寸统一（毛玻璃下足够清晰，内存/解码约为整屏的 1/4）。 */
    private static int targetMaxSide(Context c) {
        android.util.DisplayMetrics dm = c.getResources().getDisplayMetrics();
        return Math.max(1, Math.max(dm.widthPixels, dm.heightPixels) / 2);
    }

    /** 计算降采样倍率：保证解码后最长边不超过 target（2 的幂，BitmapFactory 要求）。 */
    private static int sampleSizeFor(int w, int h, int target) {
        int max = Math.max(w, h);
        int sample = 1;
        while (max / sample > target) sample <<= 1;
        return sample;
    }

    private static Bitmap decodeFile(Context c, File f) {
        if (f == null || !f.exists()) return null;
        try {
            String path = f.getAbsolutePath();
            // 旧版本保存的壁纸可能是整屏原图：先读尺寸再降采样解码，避免启动时主线程一次分配十几 MB
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, bounds);
            BitmapFactory.Options o = new BitmapFactory.Options();
            if (bounds.outWidth > 0 && bounds.outHeight > 0) {
                o.inSampleSize = sampleSizeFor(bounds.outWidth, bounds.outHeight, targetMaxSide(c));
            }
            return BitmapFactory.decodeFile(path, o);
        } catch (Throwable t) {
            return null;
        }
    }

    /** 从 content Uri 解码壁纸（按半屏尺寸降采样，避免 OOM）；失败返回 null。 */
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
            int target = targetMaxSide(c);
            int sample = sampleSizeFor(bounds.outWidth, bounds.outHeight, target);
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
