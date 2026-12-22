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
    private Backdrop() {}
    static void setSource(android.graphics.Bitmap b, View anchorView) {
        if (src != b) {
            SoftUi.diag("壁纸登记: " + (b == null ? "null"
                    : b.getWidth() + "x" + b.getHeight()
                      + " id=" + Integer.toHexString(System.identityHashCode(b))));
        }
        src = b;
        if (anchorView != null) anchor = new java.lang.ref.WeakReference<>(anchorView);
    }
    static boolean ready() {
        return src != null && !src.isRecycled();
    }
    static boolean mapping() {
        View a = anchor == null ? null : anchor.get();
        if (a == null || !ready()) return false;
        int aw = a.getWidth(), ah = a.getHeight();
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
