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

final class GlassSync {
    static final int[] LOC1 = new int[2], LOC2 = new int[2];
    private static final java.util.ArrayList<java.lang.ref.WeakReference<GlassView>> VIEWS =
            new java.util.ArrayList<>();
    private static final java.util.WeakHashMap<View, Boolean> WATCHED =
            new java.util.WeakHashMap<>();
    private static android.view.ViewTreeObserver hookedTvo;

    private static java.lang.ref.WeakReference<View> hooked;
    private static android.view.ViewTreeObserver.OnScrollChangedListener hookListener;
    private static boolean pending;
    private static long pendingAt;
    private static int ticks;
    private GlassSync() {}
    static void register(GlassView v) {
        prune();
        for (java.lang.ref.WeakReference<GlassView> r : VIEWS) {
            if (r.get() == v) return;
        }
        VIEWS.add(new java.lang.ref.WeakReference<>(v));
    }
    static void attach(final View sc) {
        if (sc == null) return;
        hook(sc);
        if (WATCHED.put(sc, Boolean.TRUE) == null) {
            sc.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) { hook(v); }
                @Override public void onViewDetachedFromWindow(View v) {

                    View cur = hooked == null ? null : hooked.get();
                    if (cur == v) unhook();
                }
            });
        }
    }

    static void unhook() {
        if (hookedTvo != null && hookListener != null) {
            try { hookedTvo.removeOnScrollChangedListener(hookListener); } catch (Throwable ignored) {}
        }
        hookListener = null;
        hookedTvo = null;
        hooked = null;
        pending = false;
        ticks = 0;
    }

    static void unhookIfDetached() {
        View cur = hooked == null ? null : hooked.get();
        if (cur == null) return;
        if (!cur.isAttachedToWindow()) unhook();
    }
    private static void hook(final View sc) {
        android.view.ViewTreeObserver tvo = sc.getViewTreeObserver();
        View cur = hooked == null ? null : hooked.get();
        if (cur == sc && hookedTvo == tvo) return;
        if (hookedTvo != null && hookListener != null) {
            try { hookedTvo.removeOnScrollChangedListener(hookListener); } catch (Throwable ignored) {}
        }
        pending = false;
        hookListener = null;
        hooked = new java.lang.ref.WeakReference<>(sc);
        hookedTvo = tvo;
        hookListener = () -> {
            long now = android.os.SystemClock.uptimeMillis();
            if (pending && now - pendingAt < 96L) return;
            pending = true;
            pendingAt = now;
            sc.post(() -> { pending = false; tick(); });
        };
        tvo.addOnScrollChangedListener(hookListener);
        SoftUi.diag("滚动监听挂载: sv@" + Integer.toHexString(System.identityHashCode(sc))
                + " tvo@" + Integer.toHexString(System.identityHashCode(tvo)));
    }
    private static void tick() {
        prune();
        ticks++;
        int alive = 0;
        for (int i = 0; i < VIEWS.size(); i++) {
            GlassView v = VIEWS.get(i).get();
            if (v == null || !v.isAttachedToWindow()) continue;
            if (!v.isShown()) continue;
            v.onTick();
            alive++;
        }
        if (ticks <= 3 || ticks % 120 == 0) {
            View h = hooked == null ? null : hooked.get();
            SoftUi.diag("tick#" + ticks + " 层数=" + alive + " scrollY="
                        + (h instanceof android.widget.ScrollView
                            ? ((android.widget.ScrollView) h).getScrollY() : -1));
        }
    }
    static void refresh() {
        prune();
        for (int i = 0; i < VIEWS.size(); i++) {
            GlassView v = VIEWS.get(i).get();
            if (v == null || !v.isAttachedToWindow()) continue;
            v.doTick();
        }
    }
    private static void prune() {
        for (int i = VIEWS.size() - 1; i >= 0; i--) {
            if (VIEWS.get(i).get() == null) VIEWS.remove(i);
        }
    }
}
