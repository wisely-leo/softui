/*
 * SoftUi - Android UI component library
 * Copyright (C)2026 wisely-leo
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import static io.github.wiselyleo.softui.SoftUi.*;

final class Backdrop {
    static android.graphics.Bitmap src;

    static java.lang.ref.WeakReference<View> anchor;
    static final float[] MAP = new float[3];
    /** 上次登记时屏幕尺寸：anchor 还没测量/布局时用它兜底计算映射。 */
    static int screenW, screenH;
    private Backdrop() {}
    static void setSource(android.graphics.Bitmap b, View anchorView) {
        if (src != b) {
            SoftUi.diag("壁纸登记: " + (b == null ? "null"
                    : b.getWidth() + "x" + b.getHeight()
                      + " id=" + Integer.toHexString(System.identityHashCode(b))));
        }
        src = b;
        if (anchorView != null) {
            anchor = new java.lang.ref.WeakReference<>(anchorView);
            try {
                android.util.DisplayMetrics dm = anchorView.getResources().getDisplayMetrics();
                if (dm != null && dm.widthPixels > 0 && dm.heightPixels > 0) {
                    screenW = dm.widthPixels;
                    screenH = dm.heightPixels;
                }
            } catch (Throwable ignored) {}
        }
    }
    static boolean ready() {
        return src != null && !src.isRecycled();
    }
    static boolean mapping() {
        if (!ready()) return false;
        View a = anchor == null ? null : anchor.get();
        int aw = 0, ah = 0;
        if (a != null) {
            aw = a.getWidth();
            ah = a.getHeight();
        }
        // 后台 Activity 重建时 anchor 可能还没测量/布局（宽高为 0）：退回屏幕尺寸，
        // 避免毛玻璃因为拿不到映射尺寸而整个不画（系统切换深色后毛玻璃失效）。
        if (aw <= 0 || ah <= 0) {
            aw = screenW;
            ah = screenH;
        }
        if (aw <= 0 || ah <= 0) return false;
        int bw = src.getWidth(), bh = src.getHeight();
        if (bw <= 0 || bh <= 0) return false;
        float sc = Math.max((float) aw / bw, (float) ah / bh);
        MAP[0] = sc;
        MAP[1] = (aw - bw * sc) / 2f;
        MAP[2] = (ah - bh * sc) / 2f;
        return true;
    }
    static void drawInto(Canvas cv, int relX, int relY, Paint p) {
        if (!mapping()) return;
        cv.save();
        cv.translate(MAP[1] - relX, MAP[2] - relY);
        cv.scale(MAP[0], MAP[0]);
        cv.drawBitmap(src, 0, 0, p);
        cv.restore();
    }
}
