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

/**
 * SoftUi — Android 设置页风格通用组件库（单文件实现，零第三方依赖）。
 *
 * <p>提供自绘开关 / 滑块 / 分段选择、卡片 / 设置行 / 分组、对话框与玻璃（RenderEffect）效果等组件。</p>
 *
 * <p>线程模型：主题色 token（{@link #CANVAS} 等）为静态全局状态，仅应在主线程读写；
 * 使用前先调用 {@link #initTheme(Context)} 或 {@link #applyTheme(boolean)}。</p>
 *
 * <p>日志：默认静默；宿主可通过 {@link #setLogSink(LogSink)} 注入自己的日志实现。</p>
 */
public final class SoftUi {
    private SoftUi() {}

    /**
     * 可选日志接收器。宿主项目可通过 {@link #setLogSink(LogSink)} 注入，
     * 接管调试日志（diag）与异常上报；未注入时 diag 静默，异常回退 android.util.Log。
     */
    public interface LogSink {
        void log(String message);
        void error(String tag, String message, Throwable t);
    }
    private static volatile LogSink sLogSink = null;
    public static void setLogSink(LogSink sink) { sLogSink = sink; }
    private static void reportError(String tag, String msg, Throwable t) {
        LogSink sink = sLogSink;
        if (sink != null) {
            try { sink.error(tag, msg, t); return; } catch (Throwable ignored) {}
        }
        try { android.util.Log.e(tag, msg, t); } catch (Throwable ignored) {}
    }

    /** 内置对话框默认按钮文案（可本地化）。 */
    private static volatile String sDialogOkLabel = "确定";
    private static volatile String sDialogCancelLabel = "取消";
    private static volatile String sDialogCloseLabel = "关闭";
    /**
     * 配置内置对话框的默认按钮文案，用于本地化；参数传 null 时保持原值。
     */
    public static void setDialogLabels(String okLabel, String cancelLabel, String closeLabel) {
        if (okLabel != null) sDialogOkLabel = okLabel;
        if (cancelLabel != null) sDialogCancelLabel = cancelLabel;
        if (closeLabel != null) sDialogCloseLabel = closeLabel;
    }

    public static int CANVAS         = 0xFFF2F2F7;
    public static int SURFACE        = 0xFFFFFFFF;
    public static int CARD_FILL      = SURFACE;
    public static int ACCENT         = 0xFF007AFF;
    public static int TEXT_PRIMARY   = 0xFF000000;
    public static int TEXT_SECONDARY = 0x993C3C43;
    public static int DIVIDER        = 0x5C3C3C43;
    public static int SWITCH_OFF     = 0xFFE9E9EA;
    public static int TRACK          = 0xFFE9E9EA;
    public static int KNOB           = 0xFFFFFFFF;

    public static int DISABLED_TRACK  = 0xFFE0E0E0;
    public static int DISABLED_ACCENT = 0xFFBDBDBD;
    public static int DISABLED_KNOB   = 0xFFF0F0F0;

    public static int INPUT_FILL      = 0x14000000;
    public static int INPUT_STROKE    = 0x33808080;
    public static float RADIUS      = 22f;
    public static float ROW_H       = 48f;
    public static float PAD         = 16f;
    public static final int ROW_TITLE_ID = View.generateViewId();
    public static float GAP         = 10f;
    public static float SIDE        = 16f;
    public static float TITLE_TOP   = 18f;
    public static float TITLE_BOTTOM= 10f;
    public static float TITLE_SIZE = 28f;
    public static float BODY_SIZE  = 16f;
    public static float SUB_SIZE   = 13f;
    public static float SWITCH_W   = 51f;
    public static float SWITCH_H   = 31f;
    public static float KNOB_PAD   = 2f;
    public static float SLIDER_W   = 160f;
    public static float TRACK_H    = 4f;
    public static float THUMB_R    = 11f;
    public static float BLUR_RADIUS   = 30f;
    public static int   GLASS_TINT    = 0x33FFFFFF;
    public static int   GLASS_EDGE    = 0x33FFFFFF;
    /** 控件毛玻璃默认模糊半径（dp）。 */
    public static float GLASS_BLUR_DP = 18f;
    /** 控件毛玻璃保留原背景色的不透明度系数（0-1），其余露出模糊底图。 */
    public static float GLASS_FILL_ALPHA = 0.62f;
    /** 全局开关：为 true 时 {@link #scrollingScreen} 创建的页面会在布局完成后自动给所有控件加毛玻璃背景。 */
    public static boolean GLASS_CONTROLS = false;
    /** 设置全局控件毛玻璃开关（影响之后创建的 rollingScreen 页面）。 */
    public static void setGlassControls(boolean on) { GLASS_CONTROLS = on; }
    public static float HEADER_BLUR   = 30f;
    public static float HEADER_H      = 76f;
    public static float HEADER_GAP    = 12f;
    public static int   HEADER_TINT   = 0x33FFFFFF;
    public static int   HEADER_LINE_COLOR = 0x1F8E8E93;
    public static float HEADER_LINE_H     = 1f;

    public static int   PRESS_FILL        = 0x14000000;
    public static int   PRESS_FILL_STRONG = 0x1F000000;
    public static float PRESS_RADIUS      = 22f;

    public static Integer PRESS_FILL_OVERRIDE = null;

    public static void setGlobalPressFill(Integer color) {
        PRESS_FILL_OVERRIDE = color;
    }

    static int defaultPressFill() {
        return PRESS_FILL_OVERRIDE != null ? PRESS_FILL_OVERRIDE : PRESS_FILL;
    }
    public static float FOOTER_H   = 64f;
    public static float TAB_SIZE   = 15f;
    public static int   TAB_SEL    = 0xFF007AFF;

    public static int   DIALOG_FILL = 0xF2FFFFFF;

    public static int   SCRIM       = 0x4D000000;

    private static final int EXTRA_PAD_TAG = 0x7F00B101;

    public static int   BTN_SUBTLE      = 0x14000000;
    public static int   BTN_SUBTLE_PRESS = 0x28000000;

    public static boolean DARK = false;

    public static void initTheme(Context c) {
        initTheme(c, 0);
    }

    public static void initTheme(Context c, int mode) {
        if (mode == 1) { applyTheme(false); return; }
        if (mode == 2) { applyTheme(true); return; }
        int sys = c.getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        applyTheme(sys == android.content.res.Configuration.UI_MODE_NIGHT_YES);
    }

    public static boolean resolveDark(Context c, int mode) {
        if (mode == 1) return false;
        if (mode == 2) return true;
        int sys = c.getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        return sys == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }

    public static void applyTheme(boolean dark) {
        DARK = dark;
        if (dark) {
            CANVAS         = 0xFF000000;
            SURFACE        = 0xFF1C1C1E;
            CARD_FILL      = SURFACE;
            ACCENT         = 0xFF0A84FF;
            TEXT_PRIMARY   = 0xFFE6E6EB;
            TEXT_SECONDARY = 0x99A8A8AE;
            DIVIDER        = 0x5C545458;
            SWITCH_OFF     = 0xFF39393D;
            TRACK          = 0xFF39393D;
            KNOB           = 0xFFFFFFFF;
            DISABLED_TRACK  = 0xFF2C2C2E;
            DISABLED_ACCENT = 0xFF48484A;
            DISABLED_KNOB   = 0xFF636366;
            INPUT_FILL      = 0x1FFFFFFF;
            INPUT_STROKE    = 0x44FFFFFF;
            GLASS_TINT     = 0x33000000;
            GLASS_EDGE     = 0x33FFFFFF;
            HEADER_TINT    = 0x33000000;
            HEADER_LINE_COLOR = 0x1FFFFFFF;
            PRESS_FILL        = 0x1AFFFFFF;
            PRESS_FILL_STRONG = 0x2EFFFFFF;
            TAB_SEL        = 0xFF0A84FF;
            DIALOG_FILL    = 0xF21C1C1E;
            SCRIM          = 0x66000000;
            BTN_SUBTLE     = 0x1AFFFFFF;
            BTN_SUBTLE_PRESS = 0x33FFFFFF;
        } else {
            CANVAS         = 0xFFF2F2F7;
            SURFACE        = 0xFFFFFFFF;
            CARD_FILL      = SURFACE;
            ACCENT         = 0xFF007AFF;
            TEXT_PRIMARY   = 0xFF000000;
            TEXT_SECONDARY = 0x993C3C43;
            DIVIDER        = 0x5C3C3C43;
            SWITCH_OFF     = 0xFFE9E9EA;
            TRACK          = 0xFFE9E9EA;
            KNOB           = 0xFFFFFFFF;
            DISABLED_TRACK  = 0xFFE0E0E0;
            DISABLED_ACCENT = 0xFFB0B0B5;
            DISABLED_KNOB   = 0xFFCCCCCF;
            INPUT_FILL      = 0x14000000;
            INPUT_STROKE    = 0x33808080;
            GLASS_TINT     = 0x33FFFFFF;
            GLASS_EDGE     = 0x33FFFFFF;
            HEADER_TINT    = 0x33FFFFFF;
            HEADER_LINE_COLOR = 0x1F8E8E93;
            PRESS_FILL        = 0x14000000;
            PRESS_FILL_STRONG = 0x1F000000;
            TAB_SEL        = 0xFF007AFF;
            DIALOG_FILL    = 0xF2FFFFFF;
            SCRIM          = 0x4D000000;
            BTN_SUBTLE     = 0x14000000;
            BTN_SUBTLE_PRESS = 0x28000000;
        }
    }
    /**
     * 开启边到边显示：透明状态栏 / 导航栏、内容延伸到刘海区，并按当前主题设置状态栏图标深浅。
     * 配合 {@link #scrollingScreen} 使用；应在 {@link #initTheme} 之后调用。
     */
    @SuppressWarnings("deprecation")
    public static void edgeToEdge(android.app.Activity a) {
        if (a == null) return;
        try {
            android.view.Window win = a.getWindow();
            android.view.WindowManager.LayoutParams lp = win.getAttributes();
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                lp.layoutInDisplayCutoutMode =
                        android.view.WindowManager.LayoutParams
                                .LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
                win.setAttributes(lp);
            } else if (android.os.Build.VERSION.SDK_INT >= 28) {
                lp.layoutInDisplayCutoutMode =
                        android.view.WindowManager.LayoutParams
                                .LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
                win.setAttributes(lp);
            }
        } catch (Throwable ignored) {}
        try {
            android.view.Window win = a.getWindow();
            win.setStatusBarColor(0x00000000);
            win.setNavigationBarColor(0x00000000);
        } catch (Throwable ignored) {}
        try {
            android.view.Window win = a.getWindow();
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                win.setDecorFitsSystemWindows(false);
            } else {
                int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
                if (!DARK) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                win.getDecorView().setSystemUiVisibility(flags);
            }
        } catch (Throwable ignored) {}
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            try {
                android.view.WindowInsetsController ic = a.getWindow().getInsetsController();
                if (ic != null) {
                    int light = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
                    ic.setSystemBarsAppearance(DARK ? 0 : light, light);
                }
            } catch (Throwable ignored) {}
        }
    }
    public static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics()));
    }

    public static void markPressable(View v) {
        markPressable(v, null);
    }

    public static void markPressable(View v, Integer fillColor) {
        if (v == null) return;
        v.setClickable(true);
        v.setFocusable(true);
        try {
            v.setTag(PRESS_TAG, Boolean.TRUE);
            if (fillColor != null) v.setTag(PRESS_FILL_TAG, fillColor);
        } catch (Throwable ignored) {}

        schedulePressGroupRefresh(v);
    }

    static boolean isPressable(View v) {
        if (v == null) return false;
        Object t = v.getTag(PRESS_TAG);
        return t instanceof Boolean && (Boolean) t;
    }

    static final int PRESS_TAG = "softui_press".hashCode();

    static final int PRESS_FILL_TAG = "softui_press_fill".hashCode();

    static Integer getPressFill(View v) {
        if (v == null) return null;
        Object t = v.getTag(PRESS_FILL_TAG);
        return (t instanceof Integer) ? (Integer) t : null;
    }

    public static void markRowGroup(View v) {
        if (v == null) return;
        try { v.setTag(TAG_GROUP, Boolean.TRUE); } catch (Throwable ignored) {}
        if (v instanceof ViewGroup) {
            try { ((ViewGroup) v).setClipChildren(false); ((ViewGroup) v).setClipToPadding(false); }
            catch (Throwable ignored) {}
        }
    }

    static boolean isRowGroup(View v) {
        if (v == null) return false;
        Object t = v.getTag(TAG_GROUP);
        return t instanceof Boolean && (Boolean) t;
    }

    static final int TAG_GROUP = "softui_row_group".hashCode();
    static final int TAG_PRESS_FEEDBACK = 0x7F00B1F0;

    static void applyPressFeedback(View v, boolean roundTop, boolean roundBottom) {
        applyPressFeedback(v, roundTop, roundBottom, null);
    }

    static void applyPressFeedback(View v, boolean roundTop, boolean roundBottom,
                                   Integer groupFill) {
        if (v == null) return;
        final Context c = v.getContext();
        final int[] hEx = pressHorizontalInsets(v);
        final int exL = hEx[0];
        final int exR = hEx[1];
        final int topEx = roundTop ? dp(c, PAD / 2f) : 0;
        final int botEx = roundBottom ? dp(c, PAD / 2f) : 0;
        final float rt = roundTop ? PRESS_RADIUS : 0f;
        final float rb = roundBottom ? PRESS_RADIUS : 0f;
        Integer rowFill = getPressFill(v);
        final int fill = rowFill != null ? rowFill : (groupFill != null ? groupFill : defaultPressFill());
        final int cacheKey = ((fill * 31 + exL) * 31 + exR) * 31
                + (int) (rt * 7) * 31 + (int) (rb * 7);
        Object last = v.getTag(TAG_PRESS_FEEDBACK);
        if (last instanceof Integer && ((Integer) last) == cacheKey
                && v.getBackground() != null) {
            v.setClickable(true);
            v.setFocusable(true);
            return;
        }
        android.graphics.drawable.StateListDrawable sl =
                new android.graphics.drawable.StateListDrawable();
        sl.addState(new int[]{android.R.attr.state_pressed},
                inset(pressShape(c, fill, rt, rb), -exL, -topEx, -exR, -botEx));
        sl.addState(new int[]{android.R.attr.state_focused},
                inset(pressShape(c, fill, rt, rb), -exL, -topEx, -exR, -botEx));
        sl.addState(new int[]{},
                inset(pressShape(c, 0x00000000, rt, rb), -exL, -topEx, -exR, -botEx));
        v.setBackground(sl);
        v.setTag(TAG_PRESS_FEEDBACK, cacheKey);
        v.setClickable(true);
        v.setFocusable(true);
    }

    /** 取视图所在容器（对话框 inner / Card inner 等）的水平内边距，让按压反馈左右铺满。 */
    private static int[] pressHorizontalInsets(View v) {
        int fb = dp(v.getContext(), PAD);
        android.view.ViewParent p = v.getParent();
        int guard = 0;
        while (p instanceof android.view.ViewGroup && guard++ < 8) {
            android.view.ViewGroup g = (android.view.ViewGroup) p;
            int l = g.getPaddingLeft(), r = g.getPaddingRight();
            if (l > 0 || r > 0) {
                return new int[]{ l > 0 ? l : fb, r > 0 ? r : fb };
            }
            p = g.getParent();
        }
        return new int[]{ fb, fb };
    }
    public static void pressFeedback(View v) {
        markPressable(v);
        applyPressFeedback(v, true, true);
    }

    public static void pressFeedback(View v, int fillColor, float radiusDp,
                                     boolean roundTop, boolean roundBottom) {
        markPressable(v, fillColor);
        applyPressFeedback(v, roundTop, roundBottom, fillColor);
    }

    private static void schedulePressGroupRefresh(final View v) {
        schedulePressGroupRefresh(v, 0);
    }
    private static final int PRESS_REFRESH_MAX_RETRY = 3;
    private static void schedulePressGroupRefresh(final View v, final int attempt) {
        if (v == null) return;
        try {
            final android.view.ViewParent p = v.getParent();
            if (p == null) {
                if (attempt >= PRESS_REFRESH_MAX_RETRY) {
                    if (isPressable(v) && v.getBackground() == null) {
                        applyPressFeedback(v, true, true, null);
                    }
                    return;
                }
                v.post(new Runnable() {
                    @Override public void run() { schedulePressGroupRefresh(v, attempt + 1); }
                });
                return;
            }
            android.view.ViewParent cur = p;
            while (cur instanceof View) {
                if (cur instanceof Card) {
                    ((Card) cur).postRefreshPressGroup();
                    return;
                }
                cur = ((View) cur).getParent();
            }

            if (isPressable(v) && v.getBackground() == null) {
                applyPressFeedback(v, true, true, null);
            }
        } catch (Throwable ignored) {}
    }

    private static android.graphics.drawable.Drawable inset(
            android.graphics.drawable.Drawable d, int l, int t, int r, int b) {
        return new android.graphics.drawable.InsetDrawable(d, l, t, r, b);
    }

    private static android.graphics.drawable.GradientDrawable pressShape(
            Context c, int color, float rTopDp, float rBottomDp) {
        android.graphics.drawable.GradientDrawable g =
                new android.graphics.drawable.GradientDrawable();
        g.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
        g.setColor(color);
        int rt = dp(c, rTopDp), rb = dp(c, rBottomDp);
        g.setCornerRadii(new float[]{
                rt, rt,
                rt, rt,
                rb, rb,
                rb, rb
        });
        return g;
    }

    @SuppressLint({"InternalInsetResource", "DiscouragedApi"})
    public static int statusBarH(Context c) {
        try {
            if (c instanceof android.app.Activity && android.os.Build.VERSION.SDK_INT >= 30) {
                android.view.WindowInsets wi = ((android.app.Activity) c).getWindow()
                        .getDecorView().getRootWindowInsets();
                if (wi != null) {
                    int h = wi.getInsets(android.view.WindowInsets.Type.statusBars()).top;
                    if (h > 0) return h;
                }
            }
        } catch (Throwable ignored) {}
        // API < 30 兜底：读取系统 dimen 内部资源（仅作 fallback）
        try {
            int id = c.getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (id > 0) return c.getResources().getDimensionPixelSize(id);
        } catch (Throwable ignored) {}
        return dp(c, 28f);
    }
    @SuppressLint({"InternalInsetResource", "DiscouragedApi"})
    public static int navBarH(Context c) {
        try {
            if (c instanceof android.app.Activity && android.os.Build.VERSION.SDK_INT >= 30) {
                android.view.WindowInsets wi = ((android.app.Activity) c).getWindow()
                        .getDecorView().getRootWindowInsets();
                if (wi != null) {
                    int h = wi.getInsets(android.view.WindowInsets.Type.navigationBars()).bottom;
                    if (h > 0) return h;
                }
            }
        } catch (Throwable ignored) {}
        // API < 30 兜底：读取系统 dimen 内部资源（仅作 fallback）
        try {
            int id = c.getResources().getIdentifier("navigation_bar_height", "dimen", "android");
            if (id > 0) return c.getResources().getDimensionPixelSize(id);
        } catch (Throwable ignored) {}
        return dp(c, 24f);
    }
    private static TextView text(Context c, String s, float sp, int color) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        return t;
    }
    private static GradientDrawable roundRect(int fill, float radiusDp, Context c) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(fill);
        d.setCornerRadius(dp(c, radiusDp));
        return d;
    }

    private static GradientDrawable roundRect(int fill, float radiusDp, int strokeColor,
                                             float strokeDp, Context c) {
        GradientDrawable d = roundRect(fill, radiusDp, c);
        if (strokeDp > 0f) d.setStroke(dp(c, strokeDp), strokeColor);
        return d;
    }

    private static LinearLayout hRow(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }
    public static class Switch extends View {
        public interface OnChange { void onChange(boolean value); }
        public interface OnToggle { void onToggle(boolean value); }
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private boolean checked;
        private float anim = 0f;
        private OnChange cb;
        private ValueAnimator animator;
        private boolean dragging = false;
        private float downX = 0f;
        private float touchSlop;
        private float pressScale = 1f;
        private ValueAnimator scaleAnimator;
        public Switch(Context c) {
            super(c);
            setClickable(true);
            touchSlop = android.view.ViewConfiguration.get(c).getScaledTouchSlop();
        }
        public void setChecked(boolean v) {
            if (checked == v) return;
            checked = v;
            animateTo(v ? 1f : 0f);
            if (cb != null) cb.onChange(checked);
        }
        public void setCheckedImmediate(boolean v) {
            if (animator != null) { animator.cancel(); animator = null; }
            checked = v;
            anim = v ? 1f : 0f;
            invalidate();
        }
        public boolean isChecked() { return checked; }
        public Switch setOnChange(OnChange c) { this.cb = c; return this; }

        private void animatePress(boolean down) {
            final float target = down ? 1.12f : 1.0f;
            if (scaleAnimator != null) scaleAnimator.cancel();
            scaleAnimator = ValueAnimator.ofFloat(pressScale, target);
            scaleAnimator.setDuration(down ? 130L : 180L);
            scaleAnimator.setInterpolator(down
                    ? new android.view.animation.DecelerateInterpolator()
                    : new android.view.animation.OvershootInterpolator(1.6f));
            scaleAnimator.addUpdateListener(a -> {
                pressScale = (Float) a.getAnimatedValue();
                invalidate();
            });
            scaleAnimator.start();
        }
        private void animateTo(float target) {
            if (animator != null) animator.cancel();
            animator = ValueAnimator.ofFloat(anim, target);
            animator.setDuration(180L);
            animator.addUpdateListener(a -> {
                anim = (float) a.getAnimatedValue();
                invalidate();
            });
            animator.start();
        }
        private void snapTo(float target) {
            if (animator != null) { animator.cancel(); animator = null; }
            anim = target;
            invalidate();
        }
        private void commitFromAnim() {
            boolean target = anim >= 0.5f;
            snapTo(target ? 1f : 0f);
            if (target != checked) {
                checked = target;
                if (cb != null) cb.onChange(checked);
            }
        }
        @Override protected void onMeasure(int w, int h) {
            setMeasuredDimension(dp(getContext(), SWITCH_W), dp(getContext(), SWITCH_H));
        }
        @Override protected void onDraw(Canvas cv) {
            float w = getWidth(), h = getHeight();
            float r = h / 2f;
            int off = SWITCH_OFF, on = ACCENT;
            int trackColor = blend(off, on, anim);
            paint.setColor(trackColor);
            rect.set(0, 0, w, h);
            cv.drawRoundRect(rect, r, r, paint);
            float pad = dp(getContext(), KNOB_PAD);
            float kr = r - pad;
            float cx = pad + kr + (w - 2 * (pad + kr)) * anim;
            float cy = h / 2f;
            paint.setColor(KNOB);
            cv.drawCircle(cx, cy, kr * pressScale, paint);
        }
        private float knobMinX() {
            float h = getHeight();
            float kr = h / 2f - dp(getContext(), KNOB_PAD);
            return dp(getContext(), KNOB_PAD) + kr;
        }
        private float knobTravel() {
            float w = getWidth(), h = getHeight();
            float r = h / 2f;
            float pad = dp(getContext(), KNOB_PAD);
            float kr = r - pad;
            return w - 2 * (pad + kr);
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            if (!isEnabled()) return false;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN: {
                    if (animator != null) { animator.cancel(); animator = null; }
                    dragging = false;
                    downX = e.getX();
                    if (getParent() != null) {
                        getParent().requestDisallowInterceptTouchEvent(true);
                    }
                    animatePress(true);
                    return true;
                }
                case MotionEvent.ACTION_MOVE: {
                    float dx = e.getX() - downX;
                    if (!dragging && Math.abs(dx) > touchSlop) {
                        dragging = true;
                    }
                    if (dragging) {
                        float travel = knobTravel();
                        if (travel > 0f) {
                            float raw = (e.getX() - knobMinX()) / travel;
                            anim = Math.max(0f, Math.min(1f, raw));
                            invalidate();
                        }
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    if (getParent() != null) {
                        getParent().requestDisallowInterceptTouchEvent(false);
                    }
                    if (dragging) {
                        commitFromAnim();
                    } else {
                        checked = !checked;
                        animateTo(checked ? 1f : 0f);
                        if (cb != null) cb.onChange(checked);
                    }
                    animatePress(false);
                    dragging = false;
                    if (e.getActionMasked() == MotionEvent.ACTION_UP) performClick();
                    return true;
                }
            }
            return true;
        }
        @Override public boolean performClick() { super.performClick(); return true; }
    }
    @SuppressLint("ViewConstructor")
    public static class Slider extends View {
        public interface OnChange { void onChange(float value); }
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float downX, downY;
        private boolean dragging = false;
        private float touchSlop = -1f;
        private final RectF track = new RectF();
        private float min, max, value;
        private float step = 0f;
        private OnChange cb;
        private float pressScale = 0.82f;
        private ValueAnimator scaleAnimator;
        public Slider(Context c, float value, float min, float max) {
            super(c);
            this.min = min; this.max = max; this.value = value;
            setClickable(true);
            touchSlop = android.view.ViewConfiguration.get(c).getScaledTouchSlop();
        }
        private TextView valueLabel = null;
        private String valueLabelUnit = "";
        void attachValueLabel(TextView label, String unit) {
            valueLabel = label;
            valueLabelUnit = unit == null ? "" : unit;
        }
        private void refreshLabel() {
            if (valueLabel == null) return;
            final String label = fmt(value) + valueLabelUnit;
            valueLabel.setText(label);
        }
        public float getValue() { return value; }
        public void setValue(float v) {
            value = snapValue(v);
            refreshLabel();
            invalidate();
        }
        public Slider setStep(float step) {
            this.step = step > 0f ? step : 0f;
            snap();
            invalidate();
            return this;
        }
        private float snapValue(float v) {
            float clamped = Math.max(min, Math.min(max, v));
            if (step <= 0f) return clamped;
            float k = Math.round((clamped - min) / step);
            float snapped = min + k * step;
            snapped = Math.max(min, Math.min(max, snapped));
            return Math.round(snapped * 1e6f) / 1e6f;
        }
        private void snap() { value = snapValue(value); }
        public Slider setOnChange(OnChange c) { this.cb = c; return this; }

        private void animatePress(boolean active) {
            final float target = active ? 1.12f : 0.82f;
            if (scaleAnimator != null) scaleAnimator.cancel();
            scaleAnimator = ValueAnimator.ofFloat(pressScale, target);
            scaleAnimator.setDuration(active ? 130L : 200L);
            scaleAnimator.setInterpolator(active
                    ? new android.view.animation.DecelerateInterpolator()
                    : new android.view.animation.OvershootInterpolator(1.4f));
            scaleAnimator.addUpdateListener(a -> {
                pressScale = (Float) a.getAnimatedValue();
                invalidate();
            });
            scaleAnimator.start();
        }
        @Override protected void onMeasure(int w, int h) {
            setMeasuredDimension(dp(getContext(), SLIDER_W), dp(getContext(), SWITCH_H));
        }
        @Override protected void onDraw(Canvas cv) {
            float w = getWidth(), h = getHeight();
            float trackH = dp(getContext(), TRACK_H);
            float maxTh = dp(getContext(), THUMB_R) * 1.12f;
            float th = dp(getContext(), THUMB_R) * pressScale;
            float cy = h / 2f;
            float left = maxTh, right = w - maxTh;
            float frac = (max > min) ? (value - min) / (max - min) : 0f;
            boolean en = isEnabled();
            int cTrack = en ? TRACK : DISABLED_TRACK;
            int cAccent = en ? ACCENT : DISABLED_ACCENT;
            int cKnob = en ? KNOB : DISABLED_KNOB;
            paint.setColor(cTrack);
            track.set(left, cy - trackH / 2f, right, cy + trackH / 2f);
            cv.drawRoundRect(track, trackH / 2f, trackH / 2f, paint);
            float cx = left + (right - left) * frac;
            paint.setColor(cAccent);
            track.set(left, cy - trackH / 2f, cx, cy + trackH / 2f);
            cv.drawRoundRect(track, trackH / 2f, trackH / 2f, paint);
            paint.setColor(cKnob);
            cv.drawCircle(cx, cy, th, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(getContext(), 0.5f));
            paint.setColor(0x1F000000);
            cv.drawCircle(cx, cy, th, paint);
            paint.setStyle(Paint.Style.FILL);
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = e.getX(); downY = e.getY();
                    dragging = false;
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                    animatePress(true);
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    if (!dragging) {
                        float dx = Math.abs(e.getX() - downX);
                        float dy = Math.abs(e.getY() - downY);
                        if (dx < touchSlop && dy < touchSlop) return true;
                        if (dy > dx) {
                            if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                            dragging = false;
                            animatePress(false);
                            return false;
                        }
                        dragging = true;
                    }
                    applyX(e.getX());
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                    if (dragging) {
                        applyX(e.getX());
                        if (cb != null) cb.onChange(value);
                    }
                    dragging = false;
                    animatePress(false);
                    if (e.getActionMasked() == MotionEvent.ACTION_UP) performClick();
                    return true;
            }
            return true;
        }
        @Override public boolean performClick() { super.performClick(); return true; }
        private void applyX(float x) {
            float th = dp(getContext(), THUMB_R) * 1.12f;
            float left = th, right = getWidth() - th;
            float frac = (right > left) ? (x - left) / (right - left) : 0f;
            frac = Math.max(0f, Math.min(1f, frac));
            value = snapValue(min + (max - min) * frac);
            refreshLabel();
            invalidate();
            if (cb != null) cb.onChange(value);
        }
    }

    @SuppressLint("ViewConstructor")
    public static class ColorSlider extends View {
        public interface OnColorChange { void onChange(int color, float hue01); }
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
        private android.graphics.LinearGradient rainbow;
        private float rainbowLeft = Float.NaN, rainbowRight = Float.NaN;
        private final float[] hsv = new float[3];
        private float downX, downY;
        private boolean dragging = false;
        private float touchSlop = -1f;
        private final RectF track = new RectF();

        private float frac = 0f;
        private OnColorChange cb;
        private float pressScale = 0.82f;
        private ValueAnimator scaleAnimator;
        private boolean enabledColor = true;

        public ColorSlider(Context c, float startFrac) {
            super(c);
            this.frac = Math.max(0f, Math.min(1f, startFrac));
            setClickable(true);
            touchSlop = android.view.ViewConfiguration.get(c).getScaledTouchSlop();
        }

        public void setFrac(float f) { frac = Math.max(0f, Math.min(1f, f)); invalidate(); }
        public ColorSlider setOnChange(OnColorChange c) { this.cb = c; return this; }

        public int currentColor() {
            if (!enabledColor) return 0x9E9E9E;
            hsv[0] = frac * 360f; hsv[1] = 0.72f; hsv[2] = 0.88f;
            return android.graphics.Color.HSVToColor(hsv);
        }

        private void animatePress(boolean active) {
            final float target = active ? 1.12f : 0.82f;
            if (scaleAnimator != null) scaleAnimator.cancel();
            scaleAnimator = ValueAnimator.ofFloat(pressScale, target);
            scaleAnimator.setDuration(active ? 130L : 200L);
            scaleAnimator.addUpdateListener(a -> { pressScale = (Float) a.getAnimatedValue(); invalidate(); });
            scaleAnimator.start();
        }
        @Override protected void onMeasure(int w, int h) {
            setMeasuredDimension(dp(getContext(), SLIDER_W), dp(getContext(), SWITCH_H));
        }
        @Override protected void onDraw(Canvas cv) {
            float w = getWidth(), h = getHeight();
            float trackH = dp(getContext(), Math.max(TRACK_H, 8f));
            float maxTh = dp(getContext(), THUMB_R) * 1.12f;
            float th = dp(getContext(), THUMB_R) * pressScale;
            float cy = h / 2f;
            float left = maxTh, right = w - maxTh;
            track.set(left, cy - trackH / 2f, right, cy + trackH / 2f);
            if (rainbow == null
                    || Math.abs(rainbowLeft - left) > 0.5f
                    || Math.abs(rainbowRight - right) > 0.5f) {
                int[] colors = new int[37];
                for (int i = 0; i <= 36; i++) {
                    hsv[0] = i * 10f; hsv[1] = 0.72f; hsv[2] = 0.88f;
                    colors[i] = android.graphics.Color.HSVToColor(hsv);
                }
                rainbow = new android.graphics.LinearGradient(left, 0, right, 0, colors, null,
                        android.graphics.Shader.TileMode.CLAMP);
                rainbowLeft = left;
                rainbowRight = right;
            }
            paint.setShader(enabledColor ? rainbow : null);
            if (!enabledColor) paint.setColor(0xFFD0D0D0);
            float r = trackH / 2f;
            cv.drawRoundRect(track, r, r, paint);
            paint.setShader(null);

            border.setStyle(Paint.Style.STROKE);
            border.setStrokeWidth(dp(getContext(), 0.7f));
            border.setColor(0x22000000);
            cv.drawRoundRect(track, r, r, border);

            float cx = left + (right - left) * frac;
            if (enabledColor) {
                hsv[0] = frac * 360f; hsv[1] = 0.72f; hsv[2] = 0.88f;
                paint.setColor(android.graphics.Color.HSVToColor(hsv));
            } else {
                paint.setColor(0xFFBDBDBD);
            }
            cv.drawCircle(cx, cy, th, paint);
            border.setStrokeWidth(dp(getContext(), 1.5f));
            border.setColor(0xFFFFFFFF);
            cv.drawCircle(cx, cy, th, border);
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            if (!isEnabled()) return false;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = e.getX(); downY = e.getY();
                    dragging = false;
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                    animatePress(true);
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    if (!dragging) {
                        float dx = Math.abs(e.getX() - downX);
                        float dy = Math.abs(e.getY() - downY);
                        if (dx < touchSlop && dy < touchSlop) return true;
                        if (dy > dx) {
                            if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                            dragging = false; animatePress(false); return false;
                        }
                        dragging = true;
                    }
                    applyX(e.getX());
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                    if (dragging) { applyX(e.getX()); fire(); }
                    dragging = false;
                    animatePress(false);
                    if (e.getActionMasked() == MotionEvent.ACTION_UP) performClick();
                    return true;
            }
            return true;
        }
        @Override public boolean performClick() { super.performClick(); return true; }
        private void applyX(float x) {
            float th = dp(getContext(), THUMB_R) * 1.12f;
            float left = th, right = getWidth() - th;
            float f = (right > left) ? (x - left) / (right - left) : 0f;
            frac = Math.max(0f, Math.min(1f, f));
            invalidate();
            fire();
        }
        private void fire() {
            if (cb != null) cb.onChange(currentColor(), frac);
        }
    }

    public static View colorSlider(Context c, String title, float startFrac,
                                   ColorSlider.OnColorChange cb) {
        ColorSlider cs = new ColorSlider(c, startFrac);
        if (cb != null) cs.setOnChange(cb);
        LinearLayout right = hRow(c);
        right.addView(cs);
        Row row = new Row(c, title, right, false);
        row.post(() -> {
            android.view.ViewParent p = row.getParent();
            while (p instanceof android.view.ViewGroup) {
                android.view.ViewGroup g = (android.view.ViewGroup) p;
                g.setClipChildren(false); g.setClipToPadding(false);
                p = g.getParent();
            }
        });
        return row;
    }

    public static ColorSlider findColorSlider(View root) {
        if (root instanceof ColorSlider) return (ColorSlider) root;
        if (root instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) root;
            for (int i = 0; i < g.getChildCount(); i++) {
                ColorSlider s = findColorSlider(g.getChildAt(i));
                if (s != null) return s;
            }
        }
        return null;
    }

    public static Switch findSwitchView(View root) {
        if (root instanceof Switch) return (Switch) root;
        if (root instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) root;
            for (int i = 0; i < g.getChildCount(); i++) {
                Switch sw = findSwitchView(g.getChildAt(i));
                if (sw != null) return sw;
            }
        }
        return null;
    }

    public static void setToggleChecked(View row, boolean checked, boolean fireCallback) {
        if (row == null) return;
        Switch sw = findSwitchView(row);
        if (sw == null) return;
        if (fireCallback) sw.setChecked(checked);
        else sw.setCheckedImmediate(checked);
    }

    public static void setToggleChecked(View row, boolean checked) {
        setToggleChecked(row, checked, false);
    }
    /** 横向进度条（自绘、确定进度 0..1）。 */
    @SuppressLint("ViewConstructor")
    public static class ProgressView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private float progress = 0f;
        public ProgressView(Context c) {
            super(c);
        }
        public ProgressView setProgress(float v) {
            progress = Math.max(0f, Math.min(1f, v));
            invalidate();
            return this;
        }
        public float getProgress() { return progress; }
        @Override protected void onMeasure(int w, int h) {
            setMeasuredDimension(resolveSize(dp(getContext(), 200f), w),
                    resolveSize(dp(getContext(), 4f), h));
        }
        @Override protected void onDraw(Canvas cv) {
            float w = getWidth(), h = getHeight();
            if (w <= 0f || h <= 0f) return;
            float r = h / 2f;
            paint.setColor(isEnabled() ? TRACK : DISABLED_TRACK);
            rect.set(0, 0, w, h);
            cv.drawRoundRect(rect, r, r, paint);
            float fw = w * progress;
            if (fw > 0f) {
                paint.setColor(isEnabled() ? ACCENT : DISABLED_ACCENT);
                rect.set(0, 0, fw, h);
                cv.drawRoundRect(rect, r, r, paint);
            }
        }
    }
    /** 创建横向进度条（0..1）。 */
    public static ProgressView progress(Context c, float value) {
        ProgressView p = new ProgressView(c);
        p.setProgress(value);
        return p;
    }
    /** 加载中指示（自绘旋转圆弧，不确定进度）。attach 到窗口后自动开始旋转，detach 自动停止。 */
    @SuppressLint("ViewConstructor")
    public static class LoadingView extends View {
        private final Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF lrect = new RectF();
        private float angle = 0f;
        private ValueAnimator spinner;
        private float sizeDp = 28f;
        private float strokeDp = 3f;
        public LoadingView(Context c) {
            super(c);
        }
        /** 直径（dp，默认 28）。 */
        public LoadingView setSizeDp(float dpValue) {
            sizeDp = Math.max(8f, dpValue);
            requestLayout();
            return this;
        }
        /** 线宽（dp，默认 3）。 */
        public LoadingView setStrokeDp(float dpValue) {
            strokeDp = Math.max(1f, dpValue);
            invalidate();
            return this;
        }
        public void start() {
            if (spinner != null || !isAttachedToWindow()) return;
            spinner = ValueAnimator.ofFloat(0f, 360f);
            spinner.setDuration(900L);
            spinner.setRepeatCount(ValueAnimator.INFINITE);
            spinner.setInterpolator(new android.view.animation.LinearInterpolator());
            spinner.addUpdateListener(a -> {
                angle = (Float) a.getAnimatedValue();
                invalidate();
            });
            spinner.start();
        }
        public void stop() {
            if (spinner != null) {
                try { spinner.cancel(); } catch (Throwable ignored) {}
                spinner = null;
            }
        }
        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            start();
        }
        @Override protected void onDetachedFromWindow() {
            stop();
            super.onDetachedFromWindow();
        }
        @Override protected void onMeasure(int w, int h) {
            int s = dp(getContext(), sizeDp);
            setMeasuredDimension(resolveSize(s, w), resolveSize(s, h));
        }
        @Override protected void onDraw(Canvas cv) {
            float w = getWidth(), h = getHeight();
            if (w <= 0f || h <= 0f) return;
            float stroke = dp(getContext(), strokeDp);
            float r = Math.min(w, h) / 2f - stroke / 2f;
            if (r <= 0f) return;
            lrect.set(w / 2f - r, h / 2f - r, w / 2f + r, h / 2f + r);
            lp.setStyle(Paint.Style.STROKE);
            lp.setStrokeWidth(stroke);
            lp.setStrokeCap(Paint.Cap.ROUND);
            lp.setColor(isEnabled() ? TRACK : DISABLED_TRACK);
            cv.drawArc(lrect, 0f, 360f, false, lp);
            lp.setColor(isEnabled() ? ACCENT : DISABLED_ACCENT);
            cv.drawArc(lrect, angle, 100f, false, lp);
        }
    }
    /** 创建加载中指示（旋转圆弧）。 */
    public static LoadingView loading(Context c) {
        return new LoadingView(c);
    }
    public interface ColorInputCb { void onColor(int rgb, boolean valid); }

    public interface OnInput { void onInput(String text); }
    public static Row input(Context c, String title, String hint, String value,
                            OnInput onInput) {
        return input(c, title, hint, value,
                android.text.InputType.TYPE_CLASS_TEXT, onInput);
    }
    public static Row input(Context c, String title, String hint, String value,
                            int inputType, final OnInput onInput) {
        final android.widget.EditText et = buildInput(c, BODY_SIZE);
        et.setBackground(null);
        et.setPadding(0, 0, 0, 0);
        et.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        et.setInputType(inputType);
        if (hint != null) et.setHint(hint);
        if (value != null) et.setText(value);
        et.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s2, int a, int b, int d) {}
            @Override public void onTextChanged(CharSequence s2, int a, int b, int d) {}
            @Override public void afterTextChanged(android.text.Editable e) {
                if (onInput != null) onInput.onInput(e == null ? "" : e.toString());
            }
        });
        Row row = new Row(c, title, et, false);
        return row;
    }
    static android.widget.EditText buildInput(Context ctx, float textSize) {
        android.widget.EditText et = new android.widget.EditText(ctx);
        et.setTextSize(textSize);
        et.setTextColor(TEXT_PRIMARY);
        et.setSingleLine(true);
        et.setHintTextColor(TEXT_SECONDARY);
        et.setBackground(roundRect(INPUT_FILL, 12f, ACCENT, 1.6f, ctx));
        int ep = dp(ctx, 14f);
        et.setPadding(ep, ep, ep, ep);
        et.setHighlightColor(ACCENT & 0x33FFFFFF);
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            try { et.setTextCursorDrawable(null); } catch (Throwable ignored) {}
        }
        return et;
    }
    /** 多行文本输入框（默认 3 行）。 */
    public static android.widget.EditText textarea(Context c, String hint, String value,
                                                   final OnInput onInput) {
        return textarea(c, hint, value, 3, onInput);
    }
    /** 多行文本输入框：minLines 最小行数，内容超长时内部滚动。 */
    public static android.widget.EditText textarea(Context c, String hint, String value,
                                                   int minLines, final OnInput onInput) {
        final android.widget.EditText et = new android.widget.EditText(c);
        et.setBackground(roundRect(INPUT_FILL, 12f, ACCENT, 1.6f, c));
        int ep = dp(c, 12f);
        et.setPadding(ep, ep, ep, ep);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, BODY_SIZE);
        et.setTextColor(TEXT_PRIMARY);
        et.setHintTextColor(TEXT_SECONDARY);
        et.setGravity(Gravity.TOP | Gravity.START);
        et.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        et.setMinLines(Math.max(1, minLines));
        et.setVerticalScrollBarEnabled(true);
        et.setHighlightColor(ACCENT & 0x33FFFFFF);
        if (hint != null) et.setHint(hint);
        if (value != null) et.setText(value);
        et.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int d) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int d) {}
            @Override public void afterTextChanged(android.text.Editable e) {
                if (onInput != null) onInput.onInput(e == null ? "" : e.toString());
            }
        });
        return et;
    }
    public static android.widget.EditText findEditText(View root) {
        if (root instanceof android.widget.EditText) return (android.widget.EditText) root;
        if (root instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) root;
            for (int i = 0; i < g.getChildCount(); i++) {
                android.widget.EditText e = findEditText(g.getChildAt(i));
                if (e != null) return e;
            }
        }
        return null;
    }

    public static void colorPickerDialog(final View anchor, String title, int initialRgb,
                                         final ColorInputCb cb) {
        showPanel(anchor, title, 16f, new PanelBuilder() {
            @Override public void build(ViewGroup host, final Context ctx,
                                        final LinearLayout inner, android.widget.FrameLayout panel,
                                        final Runnable dismiss) {
                LinearLayout line = hRow(ctx);
                final View preview = new View(ctx);
                final android.graphics.drawable.GradientDrawable pv =
                        roundRect(0xFF000000 | (initialRgb & 0xFFFFFF), 12f, INPUT_STROKE, 1f, ctx);
                preview.setBackground(pv);
                LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(dp(ctx, 48f), dp(ctx, 48f));
                plp.rightMargin = dp(ctx, 12f);
                line.addView(preview, plp);

                final android.widget.EditText et = buildInput(ctx, BODY_SIZE + 4f);
                et.setText(String.format("%06X", initialRgb & 0xFFFFFF));
                et.setGravity(Gravity.CENTER);
                et.setHint("RRGGBB");
                et.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                        | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
                        | android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
                et.setFilters(new android.text.InputFilter[]{
                        new android.text.InputFilter.LengthFilter(7),
                        new android.text.InputFilter() {
                            @Override public CharSequence filter(CharSequence src, int st, int en,
                                                                 android.text.Spanned dst, int dstart, int dend) {
                                StringBuilder sb = new StringBuilder();
                                for (int i2 = st; i2 < en; i2++) {
                                    char ch = Character.toUpperCase(src.charAt(i2));
                                    if ((ch >= '0' && ch <= '9') || (ch >= 'A' && ch <= 'F') || ch == '#') sb.append(ch);
                                }
                                return sb.toString();
                            }
                        }
                });
                line.addView(et, new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                LinearLayout.LayoutParams lnlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lnlp.bottomMargin = dp(ctx, 12f);
                inner.addView(line, lnlp);

                final int[] result = { initialRgb & 0xFFFFFF, 0 };
                final java.util.function.Consumer<String> eval = raw0 -> {
                    String raw = raw0.trim();
                    if (raw.startsWith("#")) raw = raw.substring(1);
                    if (raw.length() == 6) {
                        try {
                            int rgb = (int) Long.parseLong(raw, 16) & 0xFFFFFF;
                            result[0] = rgb; result[1] = 1;
                            pv.setColor(0xFF000000 | rgb);
                            preview.setBackground(pv);
                            return;
                        } catch (Throwable ignored) {}
                    }
                    result[1] = 0;
                    pv.setColor(0xFF9E9E9E);
                    preview.setBackground(pv);
                };
                et.addTextChangedListener(new android.text.TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence s2, int a, int b, int c2) {}
                    @Override public void onTextChanged(CharSequence s2, int a, int b, int c2) {}
                    @Override public void afterTextChanged(android.text.Editable s2) { eval.accept(s2.toString()); }
                });

                addDialogButtons(ctx, inner, sDialogCancelLabel, sDialogOkLabel, dismiss, null, () -> {
                    try { eval.accept(et.getText().toString()); } catch (Throwable ignored) {}
                    if (result[1] == 1 && cb != null) cb.onColor(result[0], true);
                });
                et.postDelayed(new Runnable() {
                    @Override public void run() {
                        try {
                            et.requestFocus();
                            et.setSelection(et.getText().length());
                            android.view.inputmethod.InputMethodManager imm =
                                    (android.view.inputmethod.InputMethodManager) ctx.getSystemService(Context.INPUT_METHOD_SERVICE);
                            if (imm != null) imm.showSoftInput(et, 0); // 0 = SHOW_IMPLICIT（已废弃常量）
                        } catch (Throwable ignored) {}
                    }
                }, 260);
            }
        });
    }

    public static void setRowTitle(View row, String title) {
        if (row == null || title == null) return;
        View v = findRowTitle(row);
        if (v instanceof TextView) ((TextView) v).setText(title);
    }

    private static View findRowTitle(View v) {
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                View c = g.getChildAt(i);
                if (c instanceof TextView && c.getId() == ROW_TITLE_ID) return c;
                View r = findRowTitle(c);
                if (r != null) return r;
            }
        }
        return null;
    }

    public static Slider findSlider(View root) {
        if (root instanceof Slider) return (Slider) root;
        if (root instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) root;
            for (int i = 0; i < g.getChildCount(); i++) {
                Slider s = findSlider(g.getChildAt(i));
                if (s != null) return s;
            }
        }
        return null;
    }
    public static SegmentedView findSegmentedView(View root) {
        if (root instanceof SegmentedView) return (SegmentedView) root;
        if (root instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) root;
            for (int i = 0; i < g.getChildCount(); i++) {
                SegmentedView s = findSegmentedView(g.getChildAt(i));
                if (s != null) return s;
            }
        }
        return null;
    }
    public static void setSegmentSelected(View row, int index) {
        if (row == null) return;
        SegmentedView s = findSegmentedView(row);
        if (s != null) s.setSelectedImmediate(index);
    }

    public static void setRowEnabled(View row, boolean enabled) {
        if (row == null) return;
        Slider s = findSlider(row);
        if (s != null) s.setEnabled(enabled);
        ColorSlider cs = findColorSlider(row);
        if (cs != null) cs.setEnabled(enabled);

        setEnabledRecursive(row, enabled);
        row.setAlpha(enabled ? 1f : 0.45f);
    }

    private static void setEnabledRecursive(View v, boolean enabled) {
        v.setEnabled(enabled);
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                setEnabledRecursive(g.getChildAt(i), enabled);
            }
        }
    }

    public static void setRowValue(View row, float v) {
        if (row == null) return;
        Slider s = findSlider(row);
        if (s != null) s.setValue(v);
    }

    public static class Card extends android.widget.FrameLayout {
        private final LinearLayout inner;
        private StaticGlass glass;
        public Card(Context c) {
            super(c);
            setBackground(roundRect(CARD_FILL, RADIUS, c));

            setClipToOutline(true);
            inner = new LinearLayout(c);
            inner.setOrientation(LinearLayout.VERTICAL);
            addView(inner, new android.widget.FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            inner.setPadding(dp(c, PAD), dp(c, PAD / 2f), dp(c, PAD), dp(c, PAD / 2f));

            inner.setClipToPadding(false);
        }

        public void refreshPressGroup() {
            java.util.List<View> rows = new java.util.ArrayList<>();
            collectRows(inner, rows);
            final int m = rows.size();
            for (int k = 0; k < m; k++) {
                View ch = rows.get(k);
                boolean first = (k == 0), last = (k == m - 1);
                if (SoftUi.isPressable(ch)) {
                    SoftUi.applyPressFeedback(ch, first, last, cardPressFill);
                }
            }
            inner.setClipChildren(false);
        }

        private Integer cardPressFill = null;

        public Card setPressFill(int color) {
            cardPressFill = color;
            postRefreshPressGroup();
            return this;
        }

        public Card clearPressFill() {
            cardPressFill = null;
            postRefreshPressGroup();
            return this;
        }
        private static void collectRows(ViewGroup parent, java.util.List<View> out) {
            if (parent == null) return;
            final int n = parent.getChildCount();
            for (int i = 0; i < n; i++) {
                View ch = parent.getChildAt(i);
                if (ch.getVisibility() != View.VISIBLE) continue;
                if (SoftUi.isPressable(ch)) {
                    out.add(ch);
                } else if (SoftUi.isRowGroup(ch)) {
                    ((ViewGroup) ch).setClipChildren(false);
                    ((ViewGroup) ch).setClipToPadding(false);
                    collectRows((ViewGroup) ch, out);
                } else {
                    out.add(ch);
                }
            }
        }
        @Override public void addView(View child, int index, ViewGroup.LayoutParams params) {
            if (inner != null && child != inner) {
                inner.addView(child, params);
                postRefreshPressGroup();
                return;
            }
            super.addView(child, index, params);
        }
        @Override public void addView(View child) {
            if (inner != null && child != inner) {
                inner.addView(child);
                postRefreshPressGroup();
                return;
            }
            super.addView(child);
        }
        private boolean pressGroupScheduled = false;

        public static void requestRefresh(View v) {
            try {
                android.view.ViewParent p = v == null ? null : v.getParent();
                while (p instanceof android.view.View) {
                    if (p instanceof Card) { ((Card) p).postRefreshPressGroup(); return; }
                    p = ((android.view.View) p).getParent();
                }
            } catch (Throwable ignored) {}
        }

        public void postRefreshPressGroup() {
            if (pressGroupScheduled) return;
            pressGroupScheduled = true;
            post(new Runnable() {
                @Override public void run() {
                    pressGroupScheduled = false;
                    refreshPressGroup();
                }
            });
        }
        public void enableGlass(float radiusDp, int tintColor) {
            if (glass != null) return;
            setBackground(null);
            glass = new StaticGlass(getContext(), radiusDp, tintColor, RADIUS);
            super.addView(glass, 0, new android.widget.FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            glass.start();
        }
    }
    @SuppressLint("ViewConstructor")
    public static class Row extends LinearLayout {
        public Row(Context c, String title, View right, boolean divider) {
            super(c);
            setOrientation(VERTICAL);
            LinearLayout line = new LinearLayout(c);
            line.setOrientation(HORIZONTAL);
            line.setGravity(Gravity.CENTER_VERTICAL);
            line.setMinimumHeight(dp(c, ROW_H));
            TextView tv = text(c, title, BODY_SIZE, TEXT_PRIMARY);
            tv.setId(ROW_TITLE_ID);
            line.addView(tv, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (right != null) line.addView(right);
            addView(line, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            if (divider) {
                View d = new View(c);
                d.setBackgroundColor(DIVIDER);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 0.5f)));
                d.setLayoutParams(lp);
                addView(d);
            }
        }
        public Row setRowClickSwitch(final Switch sw) {
            if (sw == null) return this;
            setClickable(true);
            setFocusable(true);
            markPressable(this, rowPressFill);
            setOnClickListener(v -> sw.setChecked(!sw.isChecked()));
            return this;
        }

        private Integer rowPressFill = null;

        public Row pressFill(int color) {
            rowPressFill = color;
            setTag(PRESS_FILL_TAG, (Integer) color);
            requestRefresh();
            return this;
        }

        public Row clearPressFill() {
            rowPressFill = null;
            setTag(PRESS_FILL_TAG, (Integer) null);
            requestRefresh();
            return this;
        }

        private void requestRefresh() {
            SoftUi.schedulePressGroupRefresh(this);
        }

        public Switch switchView() {
            View v = findSwitch(this);
            return (v instanceof Switch) ? (Switch) v : null;
        }
        public Row setOnToggle(final Switch.OnToggle cb) {
            final View right = findSwitch(this);
            if (right instanceof Switch) {
                ((Switch) right).setOnChange(value -> {
                    if (cb != null) cb.onToggle(value);
                });
            }
            setClickable(true);
            setFocusable(true);
            markPressable(this, rowPressFill);
            setOnClickListener(v -> {
                if (right instanceof Switch) {
                    Switch sw = (Switch) right;
                    sw.setChecked(!sw.isChecked());
                }
            });
            return this;
        }
        private static View findSwitch(ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) {
                View c = g.getChildAt(i);
                if (c instanceof Switch) return c;
                if (c instanceof ViewGroup) {
                    View r = findSwitch((ViewGroup) c);
                    if (r != null) return r;
                }
            }
            return null;
        }
        public Row indent(Context c, float dpExtra) {
            View v = getChildAt(0);
            if (v instanceof LinearLayout) {
                LinearLayout line = (LinearLayout) v;
                if (line.getChildCount() > 0) {
                    View title = line.getChildAt(0);
                    title.setPadding(dp(c, dpExtra), title.getPaddingTop(),
                            title.getPaddingRight(), title.getPaddingBottom());
                }
            }
            return this;
        }
    }
    public static boolean blur(View v, float radiusDp) {
        if (v == null) return false;
        return Effects.selfBlur(v, radiusDp);
    }
    public static boolean blur(View v) { return blur(v, BLUR_RADIUS); }
    public static void blurBehind(View target, View sample, float radiusDp, boolean sync) {
        if (!(target instanceof ViewGroup) || sample == null) return;
        ViewGroup tg = (ViewGroup) target;
        for (int i = tg.getChildCount() - 1; i >= 0; i--) {
            if (tg.getChildAt(i) instanceof GlassView) tg.removeViewAt(i);
        }
        LiveGlass g = new LiveGlass(target.getContext(), sample, radiusDp, HEADER_TINT, 0f);
        tg.addView(g, 0, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (sync) g.start();
    }
    public static void blurBehind(View target, View sample) {
        blurBehind(target, sample, BLUR_RADIUS, true);
    }
    // ==== 控件毛玻璃（v1.3.8）：任意控件都能铺高斯模糊背景 ====
    static final int GLASS_TAG = 0x7F00B1F1;

    /** 给任意控件加毛玻璃背景：对齐原背景圆角，铺高斯模糊底图，原背景半透明覆盖 + 玻璃描边。 */
    public static boolean glass(View v) { return glass(v, GLASS_BLUR_DP); }

    /** 给任意控件加毛玻璃背景（指定模糊半径 dp）。 */
    public static boolean glass(View v, float blurDp) { return glass(v, blurDp, Integer.MIN_VALUE); }

    /** 给任意控件加毛玻璃背景；tintColor 非 Integer.MIN_VALUE 时用它替代原背景填充色。 */
    public static boolean glass(View v, float blurDp, int tintColor) {
        if (v == null) return false;
        if (v instanceof BackdropView || v instanceof GlassView) return false;
        try { if (v.getTag(GLASS_TAG) != null) return false; } catch (Throwable ignored) {}
        if (!Backdrop.ready()) return false;
        final Context c = v.getContext();
        final android.graphics.drawable.Drawable bg = v.getBackground();
        boolean forceTint = tintColor != Integer.MIN_VALUE;
        if (bg == null && !forceTint) { tintColor = GLASS_TINT; forceTint = true; }
        float cornerPx;
        android.graphics.drawable.Drawable content = null;
        if (forceTint) {
            android.graphics.drawable.GradientDrawable shape = baseShape(bg);
            cornerPx = (shape != null && shape.getCornerRadius() > 0f)
                    ? shape.getCornerRadius() : dp(c, RADIUS);
        } else {
            android.graphics.drawable.GradientDrawable shape = baseShape(bg);
            if (shape == null) return false;
            if ((shapeFill(shape) >>> 24) == 0) return false;
            cornerPx = Math.max(0f, shape.getCornerRadius());
            content = bg;
        }
        float blurPx = dp(c, blurDp <= 0f ? GLASS_BLUR_DP : blurDp);
        if (blurPx < 1f) blurPx = 1f;
        GlassSurface gs = new GlassSurface(v, content, blurPx, forceTint ? tintColor : 0, cornerPx);
        try { v.setTag(GLASS_TAG, gs); } catch (Throwable ignored) {}
        v.setBackground(gs);
        View sc = scrollParentOf(v);
        if (sc != null) GlassSync.attach(sc);
        GlassSync.registerHost(v);
        SoftUi.diag("毛玻璃控件: " + v.getClass().getSimpleName()
                + " corner=" + Math.round(cornerPx) + "px blur=" + Math.round(blurPx) + "px");
        return true;
    }

    /** 递归给 root 下所有带圆角实心背景的控件加毛玻璃背景；返回处理的控件数。 */
    public static int glassAll(View root) { return glassAll(root, GLASS_BLUR_DP); }

    /** 递归给 root 下所有带圆角实心背景的控件加毛玻璃背景（指定模糊半径 dp）；返回处理的控件数。 */
    public static int glassAll(View root, float blurDp) {
        if (root == null) return 0;
        int n = 0;
        if (hasGlassableBg(root) && glass(root, blurDp)) n++;
        if (root instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) root;
            for (int i = 0; i < g.getChildCount(); i++) {
                n += glassAll(g.getChildAt(i), blurDp);
            }
        }
        return n;
    }

    /** 恢复毛玻璃处理前的背景。 */
    public static void unglass(View v) {
        if (v == null) return;
        Object t = null;
        try { t = v.getTag(GLASS_TAG); } catch (Throwable ignored) {}
        if (!(t instanceof GlassSurface)) return;
        GlassSurface gs = (GlassSurface) t;
        try { v.setTag(GLASS_TAG, null); } catch (Throwable ignored) {}
        if (gs.content != null) {
            gs.content.setAlpha(gs.origAlpha);
            v.setBackground(gs.content);
        } else {
            v.setBackground(null);
        }
    }

    /** 递归撤销毛玻璃背景；返回恢复的控件数。 */
    public static int unglassAll(View root) {
        if (root == null) return 0;
        int n = 0;
        Object tag = null;
        try { tag = root.getTag(GLASS_TAG); } catch (Throwable ignored) {}
        if (tag instanceof GlassSurface) { unglass(root); n++; }
        if (root instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) root;
            for (int i = 0; i < g.getChildCount(); i++) {
                n += unglassAll(g.getChildAt(i));
            }
        }
        return n;
    }

    static boolean hasGlassableBg(View v) {
        if (v == null) return false;
        if (v instanceof BackdropView || v instanceof GlassView) return false;
        try { if (v.getTag(TAG_PRESS_FEEDBACK) != null) return false; } catch (Throwable ignored) {}
        android.graphics.drawable.Drawable bg = v.getBackground();
        if (!(bg instanceof android.graphics.drawable.GradientDrawable)
                && !(bg instanceof android.graphics.drawable.StateListDrawable)) return false;
        android.graphics.drawable.GradientDrawable shape = baseShape(bg);
        if (shape == null) return false;
        return (shapeFill(shape) >>> 24) != 0;
    }

    static android.graphics.drawable.GradientDrawable baseShape(
            android.graphics.drawable.Drawable d) {
        if (d == null) return null;
        if (d instanceof android.graphics.drawable.GradientDrawable) {
            return (android.graphics.drawable.GradientDrawable) d;
        }
        try {
            if (d instanceof android.graphics.drawable.InsetDrawable) {
                return baseShape(((android.graphics.drawable.InsetDrawable) d).getDrawable());
            }
            if (d instanceof android.graphics.drawable.StateListDrawable) {
                android.graphics.drawable.StateListDrawable sl =
                        (android.graphics.drawable.StateListDrawable) d;
                if (android.os.Build.VERSION.SDK_INT >= 29) {
                    int n = sl.getStateCount();
                    android.graphics.drawable.GradientDrawable fallback = null;
                    for (int i = 0; i < n; i++) {
                        int[] st = sl.getStateSet(i);
                        android.graphics.drawable.GradientDrawable gd =
                                baseShape(sl.getStateDrawable(i));
                        if (gd == null) continue;
                        if (st == null || st.length == 0) return gd;
                        if (fallback == null) fallback = gd;
                    }
                    if (fallback != null) return fallback;
                }
                // API 26-28 无 getStateCount：退而取当前状态对应的 drawable
                android.graphics.drawable.Drawable cur = sl.getCurrent();
                if (cur != null && cur != sl) return baseShape(cur);
            }
        } catch (Throwable ignored) {}
        return null;
    }

    static int shapeFill(android.graphics.drawable.GradientDrawable gd) {
        if (gd == null) return 0;
        try {
            android.content.res.ColorStateList csl = gd.getColor();
            if (csl != null) return csl.getDefaultColor();
            int[] colors = gd.getColors();
            if (colors != null && colors.length > 0) return colors[0];
        } catch (Throwable ignored) {}
        return 0;
    }

    static View scrollParentOf(View v) {
        android.view.ViewParent p = v == null ? null : v.getParent();
        while (p != null) {
            if (p instanceof android.widget.ScrollView) return (View) p;
            p = p.getParent();
        }
        return null;
    }

    /** 毛玻璃控件背景：采样壁纸做高斯模糊，按圆角铺底 + 半透明原背景（或指定着色）+ 玻璃描边。 */
    static final class GlassSurface extends android.graphics.drawable.Drawable {
        final View host;
        final android.graphics.drawable.Drawable content;
        final int origAlpha;
        final float cornerPx;
        final float blurPx;
        final int tint;
        private final Paint bmpPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint edgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.RectF rr = new android.graphics.RectF();
        private final android.graphics.RectF er = new android.graphics.RectF();
        private final int[] locA = new int[2], locB = new int[2];
        private final android.graphics.Matrix matrix = new android.graphics.Matrix();
        private final float edgeW;
        private android.graphics.BitmapShader shader;
        private android.graphics.Bitmap shaderSrc;

        GlassSurface(View host, android.graphics.drawable.Drawable content,
                     float blurPx, int tint, float cornerPx) {
            this.host = host;
            this.content = content;
            this.blurPx = blurPx;
            this.tint = tint;
            this.cornerPx = cornerPx;
            this.edgeW = Math.max(1f, dp(host.getContext(), 0.5f));
            edgePaint.setStyle(Paint.Style.STROKE);
            edgePaint.setStrokeWidth(edgeW);
            edgePaint.setColor(GLASS_EDGE);
            this.origAlpha = content != null ? content.getAlpha() : 0xFF;
            if (content != null) {
                content.setCallback(new android.graphics.drawable.Drawable.Callback() {
                    @Override public void invalidateDrawable(android.graphics.drawable.Drawable who) {
                        invalidateSelf();
                    }
                    @Override public void scheduleDrawable(android.graphics.drawable.Drawable who,
                                                           Runnable what, long when) {
                        scheduleSelf(what, when);
                    }
                    @Override public void unscheduleDrawable(android.graphics.drawable.Drawable who,
                                                             Runnable what) {
                        unscheduleSelf(what);
                    }
                });
                content.setAlpha((int) (origAlpha * GLASS_FILL_ALPHA));
            }
        }

        @Override public void draw(android.graphics.Canvas cv) {
            android.graphics.Rect b = getBounds();
            if (b.isEmpty()) return;
            rr.set(b.left, b.top, b.right, b.bottom);
            float rad = Math.max(0f, Math.min(cornerPx, Math.min(rr.width(), rr.height()) / 2f));
            boolean blurred = buildShader();
            if (!blurred) {
                if (content != null) {
                    content.setBounds(b);
                    content.draw(cv);
                } else {
                    fillPaint.setColor(tint);
                    cv.drawRoundRect(rr, rad, rad, fillPaint);
                }
                return;
            }
            bmpPaint.setShader(shader);
            cv.drawRoundRect(rr, rad, rad, bmpPaint);
            if (content != null) {
                content.setBounds(b);
                content.draw(cv);
            } else if ((tint >>> 24) != 0) {
                fillPaint.setColor(tint);
                cv.drawRoundRect(rr, rad, rad, fillPaint);
            }
            if ((GLASS_EDGE >>> 24) != 0) {
                float hw = edgeW / 2f;
                er.set(b.left + hw, b.top + hw, b.right - hw, b.bottom - hw);
                if (er.width() > 0 && er.height() > 0) {
                    float erad = Math.max(0f, rad - hw);
                    cv.drawRoundRect(er, erad, erad, edgePaint);
                }
            }
        }

        private boolean buildShader() {
            android.graphics.Bitmap src = Backdrop.src;
            if (src == null || src.isRecycled()) return false;
            if (!Backdrop.mapping()) return false;
            View anchor = Backdrop.anchor == null ? null : Backdrop.anchor.get();
            if (anchor == null) return false;
            android.graphics.Bitmap blur = GlassBlur.get(src, blurPx);
            if (blur == null || blur.isRecycled()) return false;
            if (shader == null || shaderSrc != blur) {
                shader = new android.graphics.BitmapShader(blur,
                        android.graphics.Shader.TileMode.CLAMP,
                        android.graphics.Shader.TileMode.CLAMP);
                shaderSrc = blur;
            }
            anchor.getLocationInWindow(locA);
            host.getLocationInWindow(locB);
            float relX = locB[0] - locA[0];
            float relY = locB[1] - locA[1];
            float mapS = Backdrop.MAP[0];
            float sx = src.getWidth() / (float) blur.getWidth();
            float sy = src.getHeight() / (float) blur.getHeight();
            float kx = 1f / (mapS * sx);
            float ky = 1f / (mapS * sy);
            matrix.setScale(kx, ky);
            matrix.postTranslate((relX - Backdrop.MAP[1]) * kx, (relY - Backdrop.MAP[2]) * ky);
            shader.setLocalMatrix(matrix);
            return true;
        }

        @Override public void getOutline(android.graphics.Outline o) {
            android.graphics.Rect b = getBounds();
            if (b.isEmpty()) { o.setEmpty(); return; }
            o.setRoundRect(b, Math.max(0f, Math.min(cornerPx, Math.min(b.width(), b.height()) / 2f)));
        }
        @Override public boolean isStateful() {
            return content != null && content.isStateful();
        }
        @Override public boolean setState(int[] stateSet) {
            boolean changed = super.setState(stateSet);
            if (content != null) changed |= content.setState(stateSet);
            return changed;
        }
        @Override public void jumpToCurrentState() {
            super.jumpToCurrentState();
            if (content != null) content.jumpToCurrentState();
        }
        @Override public void setAlpha(int a) {}
        @Override public void setColorFilter(android.graphics.ColorFilter f) {}
        @Override @SuppressWarnings("deprecation")
        public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    /** 壁纸高斯模糊缓存：1/4 分辨率缩放 + 3 次盒式模糊（近似高斯），所有毛玻璃控件共享同一张。 */
    static final class GlassBlur {
        private static final int SCALE = 4;
        private static int srcId;
        private static float radiusPx = -1f;
        private static android.graphics.Bitmap out;

        private GlassBlur() {}

        static synchronized android.graphics.Bitmap get(android.graphics.Bitmap src, float radius) {
            if (src == null || src.isRecycled()) return null;
            int id = System.identityHashCode(src);
            if (out != null && !out.isRecycled() && srcId == id
                    && Math.abs(radiusPx - radius) < 0.01f) {
                return out;
            }
            long t0 = android.os.SystemClock.uptimeMillis();
            android.graphics.Bitmap bmp = make(src, radius);
            if (bmp == null) return null;
            if (out != null && !out.isRecycled() && out != bmp) out.recycle();
            out = bmp;
            srcId = id;
            radiusPx = radius;
            SoftUi.diag("毛玻璃底图: " + bmp.getWidth() + "x" + bmp.getHeight()
                    + " blur=" + Math.round(radius) + "px 耗时"
                    + (android.os.SystemClock.uptimeMillis() - t0) + "ms");
            return out;
        }

        private static android.graphics.Bitmap make(android.graphics.Bitmap src, float radius) {
            int sw = Math.max(1, src.getWidth() / SCALE);
            int sh = Math.max(1, src.getHeight() / SCALE);
            android.graphics.Bitmap small;
            try {
                small = android.graphics.Bitmap.createScaledBitmap(src, sw, sh, true);
            } catch (Throwable t) {
                return null;
            }
            if (small == null) return null;
            android.graphics.Bitmap bmp = small;
            if (!bmp.isMutable()) {
                try {
                    bmp = bmp.copy(android.graphics.Bitmap.Config.ARGB_8888, true);
                } catch (Throwable t) {
                    bmp = null;
                }
                if (bmp == null) return null;
            }
            int[] px = new int[sw * sh];
            bmp.getPixels(px, 0, sw, 0, 0, sw, sh);
            int r = Math.max(1, Math.round(radius / SCALE));
            int[] line = new int[Math.max(sw, sh)];
            for (int pass = 0; pass < 3; pass++) {
                blurRow(px, line, sw, sh, r);
                blurCol(px, line, sw, sh, r);
            }
            bmp.setPixels(px, 0, sw, 0, 0, sw, sh);
            if (small != src && small != bmp) {
                try { small.recycle(); } catch (Throwable ignored) {}
            }
            return bmp;
        }

        private static void blurRow(int[] px, int[] line, int w, int h, int r) {
            int win = r * 2 + 1;
            for (int y = 0; y < h; y++) {
                int base = y * w;
                int sa = 0, sr = 0, sg = 0, sb = 0;
                for (int k = -r; k <= r; k++) {
                    int c = px[base + clampIdx(k, w)];
                    sa += c >>> 24;
                    sr += (c >> 16) & 0xFF;
                    sg += (c >> 8) & 0xFF;
                    sb += c & 0xFF;
                }
                for (int x = 0; x < w; x++) {
                    line[x] = ((sa / win) << 24) | ((sr / win) << 16)
                            | ((sg / win) << 8) | (sb / win);
                    int o = px[base + clampIdx(x - r, w)];
                    int i2 = px[base + clampIdx(x + r + 1, w)];
                    sa += (i2 >>> 24) - (o >>> 24);
                    sr += ((i2 >> 16) & 0xFF) - ((o >> 16) & 0xFF);
                    sg += ((i2 >> 8) & 0xFF) - ((o >> 8) & 0xFF);
                    sb += (i2 & 0xFF) - (o & 0xFF);
                }
                System.arraycopy(line, 0, px, base, w);
            }
        }

        private static void blurCol(int[] px, int[] line, int w, int h, int r) {
            int win = r * 2 + 1;
            for (int x = 0; x < w; x++) {
                int sa = 0, sr = 0, sg = 0, sb = 0;
                for (int k = -r; k <= r; k++) {
                    int c = px[clampIdx(k, h) * w + x];
                    sa += c >>> 24;
                    sr += (c >> 16) & 0xFF;
                    sg += (c >> 8) & 0xFF;
                    sb += c & 0xFF;
                }
                for (int y = 0; y < h; y++) {
                    line[y] = ((sa / win) << 24) | ((sr / win) << 16)
                            | ((sg / win) << 8) | (sb / win);
                    int o = px[clampIdx(y - r, h) * w + x];
                    int i2 = px[clampIdx(y + r + 1, h) * w + x];
                    sa += (i2 >>> 24) - (o >>> 24);
                    sr += ((i2 >> 16) & 0xFF) - ((o >> 16) & 0xFF);
                    sg += ((i2 >> 8) & 0xFF) - ((o >> 8) & 0xFF);
                    sb += (i2 & 0xFF) - (o & 0xFF);
                }
                for (int y = 0; y < h; y++) {
                    px[y * w + x] = line[y];
                }
            }
        }

        private static int clampIdx(int i, int n) {
            return i < 0 ? 0 : (i >= n ? n - 1 : i);
        }
    }

    static final class Backdrop {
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
    public static class BackdropView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        public BackdropView(Context c) {
            super(c);
            p.setDither(true);
        }
        public void setBitmap(android.graphics.Bitmap b) {
            Backdrop.setSource(b, this);
            invalidate();
        }
        public android.graphics.Bitmap getBitmap() { return Backdrop.src; }
        @Override protected void onSizeChanged(int w, int h, int ow, int oh) {
            super.onSizeChanged(w, h, ow, oh);
            invalidate();
        }
        @Override protected void onDraw(Canvas cv) {
            if (!Backdrop.ready()) return;
            Backdrop.drawInto(cv, 0, 0, p);
        }
    }
    public static void clearBackdrop() {
        Backdrop.setSource(null, null);
    }

    public static void GlassSyncUnhook() {
        try { GlassSync.unhookIfDetached(); } catch (Throwable ignored) {}
    }
    public static abstract class GlassView extends android.widget.FrameLayout {
        final float radiusDp;
        final int tint;
        final float cornerDp;
        final Painter painter;
        int relX = Integer.MIN_VALUE, relY = Integer.MIN_VALUE;
        final Paint srcPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
        private boolean started;
        GlassView(Context c, float radiusDp, int tint, float cornerDp) {
            super(c);
            this.radiusDp = radiusDp;
            this.tint = tint;
            this.cornerDp = cornerDp;
            srcPaint.setDither(true);
            setClipToOutline(true);
            setOutlineProvider(new android.view.ViewOutlineProvider() {
                @Override public void getOutline(View v, android.graphics.Outline o) {
                    int w = v.getWidth(), h = v.getHeight();
                    if (w <= 0 || h <= 0) { o.setEmpty(); return; }
                    o.setRoundRect(0, 0, w, h,
                            Math.max(0f, dp(v.getContext(), GlassView.this.cornerDp)));
                }
            });
            painter = new Painter(this);
            addView(painter, new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            if (((tint >>> 24) != 0) || ((GLASS_EDGE >>> 24) != 0)) {
                View skin = new View(c);
                skin.setClickable(false);
                skin.setBackground(new GlassDrawable(c, cornerDp, tint));
                addView(skin, new LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
            }
            applyNativeBlur();
        }
        private void applyNativeBlur() {
            if (android.os.Build.VERSION.SDK_INT < 31) {
                SoftUi.diag("API<31：系统无 RenderEffect，玻璃层降级为不模糊");
                return;
            }
            float px = Math.max(0.1f, dp(getContext(), radiusDp));
            try {
                painter.setRenderEffect(android.graphics.RenderEffect.createBlurEffect(
                        px, px, android.graphics.Shader.TileMode.CLAMP));
            } catch (Throwable t) {
                SoftUi.diag("setRenderEffect 失败: " + t);
            }
        }
        public void start() {
            if (started) return;
            started = true;
            SoftUi.diag("玻璃层启动: " + getClass().getSimpleName()
                    + " r=" + radiusDp + "dp corner=" + cornerDp
                    + " 原生模糊=" + (android.os.Build.VERSION.SDK_INT >= 31));
            final Runnable bind = () -> {
                View sc = scrollSource();
                GlassSync.register(this);
                GlassSync.attach(sc != null ? sc : this);
                cacheLocation();
                doTick();
            };
            if (isAttachedToWindow()) {
                bind.run();
            } else {
                addOnAttachStateChangeListener(new OnAttachStateChangeListener() {
                    @Override public void onViewAttachedToWindow(View v) { bind.run(); }
                    @Override public void onViewDetachedFromWindow(View v) { }
                });
            }
            addOnLayoutChangeListener((v, l, t, r, b, ol, ot, orr, ob) -> doTick());
        }
        View scrollSource() {
            android.view.ViewParent p = getParent();
            while (p != null) {
                if (p instanceof android.widget.ScrollView) return (View) p;
                p = p.getParent();
            }
            return null;
        }
        final void cacheLocation() {
            try {
                View bd = Backdrop.anchor == null ? null : Backdrop.anchor.get();
                if (bd == null) return;
                getLocationInWindow(GlassSync.LOC2);
                bd.getLocationInWindow(GlassSync.LOC1);
                relX = GlassSync.LOC2[0] - GlassSync.LOC1[0];
                relY = GlassSync.LOC2[1] - GlassSync.LOC1[1];
            } catch (Throwable ignored) {}
        }
        final void doTick() {
            cacheLocation();
            painter.invalidate();
        }
        void onTick() { doTick(); }

        abstract void drawSource(Canvas cv);
        @SuppressLint("ViewConstructor")
        static final class Painter extends View {
            private final GlassView owner;
            Painter(GlassView owner) {
                super(owner.getContext());
                this.owner = owner;
                setWillNotDraw(false);
            }
            @Override protected void onDraw(Canvas cv) { owner.drawSource(cv); }
        }
    }
    @SuppressLint("ViewConstructor")
    public static class StaticGlass extends GlassView {
        public StaticGlass(Context c, float radiusDp, int tint, float cornerDp) {
            super(c, radiusDp, tint, cornerDp);
        }
        @Override void drawSource(Canvas cv) {
            if (relX == Integer.MIN_VALUE) cacheLocation();
            Backdrop.drawInto(cv, relX, relY, srcPaint);
        }
    }
    @SuppressLint("ViewConstructor")
    public static class LiveGlass extends GlassView {
        private static final int SCALE = 4;
        private final View content;
        private final int[] locA = new int[2];
        private final int[] locB = new int[2];
        private final android.graphics.Rect dst = new android.graphics.Rect();
        private android.graphics.Bitmap buf;
        public LiveGlass(Context c, View content, float radiusDp, int tint, float cornerDp) {
            super(c, radiusDp, tint, cornerDp);
            this.content = content;
        }
        @Override View scrollSource() { return content; }
        private long lastFingerprint = Long.MIN_VALUE;

        private long contentFingerprint(int w, int h) {
            long fp = 1125899906842597L;
            fp = fp * 31 + w;
            fp = fp * 31 + h;
            fp = fp * 31 + relX;
            fp = fp * 31 + relY;
            if (content != null) {
                fp = fp * 31 + content.getWidth();
                fp = fp * 31 + content.getHeight();
                fp = fp * 31 + content.getScrollX();
                fp = fp * 31 + content.getScrollY();
                if (content instanceof android.widget.ScrollView) {
                    android.widget.ScrollView sv = (android.widget.ScrollView) content;
                    fp = fp * 31 + sv.getScrollX();
                    fp = fp * 31 + sv.getScrollY();
                }
                content.getLocationInWindow(locA);
                fp = fp * 31 + locA[0];
                fp = fp * 31 + locA[1];
            }
            return fp;
        }

        @Override void drawSource(Canvas cv) {
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            if (relX == Integer.MIN_VALUE) cacheLocation();
            int sw = Math.max(1, w / SCALE), sh = Math.max(1, h / SCALE);
            boolean sizeChanged = (buf == null || buf.isRecycled()
                    || buf.getWidth() != sw || buf.getHeight() != sh);
            if (sizeChanged) {
                if (buf != null) buf.recycle();
                buf = android.graphics.Bitmap.createBitmap(
                        sw, sh, android.graphics.Bitmap.Config.ARGB_8888);
                lastFingerprint = Long.MIN_VALUE;
            }
            long fp = contentFingerprint(w, h);
            if (fp != lastFingerprint) {
                buf.eraseColor(CANVAS);
                Canvas cc = new Canvas(buf);
                cc.scale(1f / SCALE, 1f / SCALE);
                if (Backdrop.ready()) Backdrop.drawInto(cc, relX, relY, srcPaint);
                if (content != null) {
                    content.getLocationInWindow(locA);
                    getLocationInWindow(locB);
                    int tx = locA[0] - locB[0];
                    int ty = locA[1] - locB[1];
                    View target = content;
                    if (content instanceof android.widget.ScrollView) {
                        android.widget.ScrollView sv = (android.widget.ScrollView) content;
                        tx -= sv.getScrollX();
                        ty -= sv.getScrollY();
                        if (sv.getChildCount() > 0) target = sv.getChildAt(0);
                    }
                    cc.save();
                    cc.translate(tx, ty);
                    target.draw(cc);
                    cc.restore();
                }
                cc.setBitmap(null);
                lastFingerprint = fp;
            }
            dst.set(0, 0, w, h);
            cv.drawBitmap(buf, null, dst, srcPaint);
        }
    }
    static final class GlassSync {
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
            invalidateHosts();
        }
        static void refresh() {
            prune();
            for (int i = 0; i < VIEWS.size(); i++) {
                GlassView v = VIEWS.get(i).get();
                if (v == null || !v.isAttachedToWindow()) continue;
                v.doTick();
            }
            invalidateHosts();
        }
        private static final java.util.ArrayList<java.lang.ref.WeakReference<View>> HOSTS =
                new java.util.ArrayList<>();
        static void registerHost(View v) {
            pruneHosts();
            for (java.lang.ref.WeakReference<View> r : HOSTS) {
                if (r.get() == v) return;
            }
            HOSTS.add(new java.lang.ref.WeakReference<>(v));
        }
        private static void pruneHosts() {
            for (int i = HOSTS.size() - 1; i >= 0; i--) {
                if (HOSTS.get(i).get() == null) HOSTS.remove(i);
            }
        }
        private static void invalidateHosts() {
            pruneHosts();
            for (int i = 0; i < HOSTS.size(); i++) {
                View v = HOSTS.get(i).get();
                if (v != null && v.isAttachedToWindow() && v.isShown()) v.invalidate();
            }
        }
        private static void prune() {
            for (int i = VIEWS.size() - 1; i >= 0; i--) {
                if (VIEWS.get(i).get() == null) VIEWS.remove(i);
            }
        }
    }
    static final class GlassDrawable extends android.graphics.drawable.Drawable {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rr = new RectF();
        private final float radius;
        GlassDrawable(Context c, float cornerDp, int tint) {
            radius = dp(c, cornerDp);
            fill.setColor(tint);
            edge.setStyle(Paint.Style.STROKE);
            edge.setStrokeWidth(Math.max(1f, dp(c, 0.5f)));
            edge.setColor(GLASS_EDGE);
        }
        @Override public void draw(Canvas cv) {
            android.graphics.Rect b = getBounds();
            rr.set(b.left, b.top, b.right, b.bottom);
            cv.drawRoundRect(rr, radius, radius, fill);
            cv.drawRoundRect(rr, radius, radius, edge);
        }
        @Override public void setAlpha(int a) { fill.setAlpha(a); }
        @Override public void setColorFilter(android.graphics.ColorFilter f) { fill.setColorFilter(f); }
        @Override @SuppressWarnings("deprecation")
        public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    static final class Effects {
        static boolean selfBlur(View v, float r) {
            if (android.os.Build.VERSION.SDK_INT < 31) return false;
            try {
                float px = Math.max(0.1f, dp(v.getContext(), r));
                v.setRenderEffect(android.graphics.RenderEffect.createBlurEffect(
                        px, px, android.graphics.Shader.TileMode.CLAMP));
                return true;
            } catch (Throwable t) {
                return false;
            }
        }
    }

    static void diag(String s) {
        if (s == null) return;
        LogSink sink = sLogSink;
        if (sink == null) return;
        try { sink.log("[fx] " + s); } catch (Throwable ignored) {}
    }

    public static void stack(LinearLayout root, View... children) {
        Context c = root.getContext();
        for (int i = 0; i < children.length; i++) {
            View v = children[i];
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(c, GAP);
            root.addView(v, lp);
        }
    }
    public static Card card(Context c, View... children) {
        Card card = new Card(c);
        for (View v : children) {

            int lm = 0, rm = 0;
            ViewGroup.LayoutParams old = v.getLayoutParams();
            if (old instanceof LinearLayout.LayoutParams) {
                lm = ((LinearLayout.LayoutParams) old).leftMargin;
                rm = ((LinearLayout.LayoutParams) old).rightMargin;
            }
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.leftMargin = lm;
            lp.rightMargin = rm;
            card.addView(v, lp);
        }

        card.refreshPressGroup();
        return card;
    }
    public static View toggle(Context c, String title, boolean checked,
                              Switch.OnChange cb) {
        return toggle(c, title, checked, cb, 0f);
    }
    public static View[] toggleWithDependents(Context c, String title, boolean checked,
                                              Switch.OnToggle cb, final View... dependents) {
        final LinearLayout holder = new LinearLayout(c);
        holder.setOrientation(LinearLayout.VERTICAL);
        SoftUi.markRowGroup(holder);
        for (View d : dependents) {
            holder.addView(d, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        applyFold(holder, checked, false);
        Row row = (Row) toggle(c, title, checked, null);
        row.setOnToggle(v -> {
            applyFold(holder, v, true);
            if (cb != null) cb.onToggle(v);
        });
        return new View[]{ row, holder };
    }
    public static void applyFold(final View holder, boolean visible, boolean animate) {
        if (holder == null) return;
        cancelFoldAnim(holder);
        final ViewGroup.LayoutParams lp = holder.getLayoutParams();
        if (lp == null) {
            holder.setVisibility(visible ? View.VISIBLE : View.GONE);
            return;
        }
        if (!animate) {

            lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            holder.setLayoutParams(lp);
            holder.setVisibility(visible ? View.VISIBLE : View.GONE);
            holder.setAlpha(1f);
            Card.requestRefresh(holder);
            return;
        }
        final int targetH = measureContentHeight(holder);
        if (visible) {

            holder.setVisibility(View.VISIBLE);
            Card.requestRefresh(holder);
            int foldW = holder.getWidth();
            if (foldW <= 0) {
                android.view.ViewParent fp = holder.getParent();
                if (fp instanceof View) foldW = ((View) fp).getWidth();
            }
            if (foldW <= 0) {
                foldW = holder.getContext().getResources().getDisplayMetrics().widthPixels;
            }
            holder.measure(
                    android.view.View.MeasureSpec.makeMeasureSpec(foldW,
                            android.view.View.MeasureSpec.AT_MOST),
                    android.view.View.MeasureSpec.makeMeasureSpec(0,
                            android.view.View.MeasureSpec.UNSPECIFIED));
            final int fullH = Math.max(measureContentHeight(holder), holder.getMeasuredHeight());
            final int fromH = Math.max(0, holder.getHeight());
            ValueAnimator va = ValueAnimator.ofInt(fromH, fullH);
            va.setDuration(200);
            va.setInterpolator(new android.view.animation.DecelerateInterpolator());
            va.addUpdateListener(a -> {
                lp.height = (int) a.getAnimatedValue();
                holder.setLayoutParams(lp);
            });
            va.addListener(new android.animation.AnimatorListenerAdapter() {
                private boolean cancelled;
                @Override public void onAnimationCancel(android.animation.Animator a) {
                    cancelled = true;
                }
                @Override public void onAnimationEnd(android.animation.Animator a) {
                    if (cancelled) return;
                    lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                    holder.setLayoutParams(lp);
                    Card.requestRefresh(holder);
                }
            });
            holder.setTag(FOLD_ANIM_TAG, va);
            va.start();
        } else {
            Card.requestRefresh(holder);
            int fromH = holder.getHeight() > 0 ? holder.getHeight() : measureContentHeight(holder);
            ValueAnimator va = ValueAnimator.ofInt(fromH, 0);
            va.setDuration(180);
            va.setInterpolator(new android.view.animation.AccelerateInterpolator());
            va.addUpdateListener(a -> {
                lp.height = (int) a.getAnimatedValue();
                holder.setLayoutParams(lp);
            });
            va.addListener(new android.animation.AnimatorListenerAdapter() {
                private boolean cancelled;
                @Override public void onAnimationCancel(android.animation.Animator a) {
                    cancelled = true;
                }
                @Override public void onAnimationEnd(android.animation.Animator a) {
                    if (cancelled) return;
                    lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                    holder.setLayoutParams(lp);
                    holder.setVisibility(View.GONE);
                    Card.requestRefresh(holder);
                }
            });
            holder.setTag(FOLD_ANIM_TAG, va);
            va.start();
        }
    }
    private static final int FOLD_ANIM_TAG = "softui_fold_anim".hashCode();
    /** 弹窗面板入场动画 / 退出中标记（用于可打断）。 */
    private static final int PANEL_ENTER_TAG = "softui_panel_enter".hashCode();
    private static final int PANEL_DISMISS_TAG = "softui_panel_dismiss".hashCode();

    public interface ConfirmCb {
        void onConfirm();
    }

    public static void infoDialog(View anchor, String title, String message, String closeText) {
        final String msg = message;
        final String closeLabel = (closeText == null ? sDialogCloseLabel : closeText);
        showPanel(anchor, title, 12f, new PanelBuilder() {
            @Override public void build(ViewGroup host, final Context ctx,
                                        final LinearLayout inner, android.widget.FrameLayout panel,
                                        final Runnable dismiss) {
                addDialogMessage(ctx, inner, msg, Gravity.START);

                addDialogButtons(ctx, inner, closeLabel, null, dismiss, null, null);
            }
        });
    }
    public static void confirm(View anchor, String title, String message,
                               String okText, String cancelText,
                               final ConfirmCb onConfirm) {
        confirm(anchor, title, message, okText, cancelText, onConfirm, null);
    }
    public static void confirm(View anchor, String title, String message,
                               String okText, String cancelText,
                               final ConfirmCb onConfirm, final ConfirmCb onCancel) {
        final String msg = message;
        final String cancelLabel = (cancelText == null ? sDialogCancelLabel : cancelText);
        final String okLabel = (okText == null ? sDialogOkLabel : okText);
        showPanel(anchor, title, 12f, new PanelBuilder() {
            @Override public void build(ViewGroup host, final Context ctx,
                                        final LinearLayout inner, android.widget.FrameLayout panel,
                                        final Runnable dismiss) {
                addDialogMessage(ctx, inner, msg, Gravity.CENTER);
                addDialogButtons(ctx, inner, cancelLabel, okLabel, dismiss,
                        onCancel == null ? null : () -> {
                            try { onCancel.onConfirm(); } catch (Throwable ignored) {}
                        },
                        onConfirm == null ? null : () -> {
                            try { onConfirm.onConfirm(); } catch (Throwable ignored) {}
                        });
            }
        });
    }
    /** 多选对话框结果回调。 */
    public interface MultiCb {
        void onResult(boolean[] checked);
    }
    private static void setCheckMark(TextView mark, boolean on) {
        final String s = on ? "✓" : "";
        mark.setText(s);
    }
    /** 对话框列表行按组应用按压反馈：首行圆上角、末行圆下角，左右铺满到面板边缘。 */
    private static void applyDialogRowsPressGroup(final LinearLayout inner,
                                                   final java.util.List<View> rows) {
        if (inner != null) {
            inner.setClipChildren(false);
            inner.setClipToPadding(false);
        }
        final int n = rows.size();
        for (int i = 0; i < n; i++) {
            View r = rows.get(i);
            if (isPressable(r)) applyPressFeedback(r, i == 0, i == n - 1, null);
        }
    }
    /** 单选列表对话框：点击一项即回传下标并关闭。 */
    public static void singleChoiceDialog(final View anchor, String title,
                                          final String[] items, final int checked,
                                          final IntCb onPick) {
        if (items == null || items.length == 0) return;
        showPanel(anchor, title, 10f, new PanelBuilder() {
            @Override public void build(ViewGroup host, final Context ctx,
                                        final LinearLayout inner, android.widget.FrameLayout panel,
                                        final Runnable dismiss) {
                final java.util.ArrayList<View> rows = new java.util.ArrayList<>();
                for (int i = 0; i < items.length; i++) {
                    final int idx = i;
                    final TextView mark = text(ctx, "", BODY_SIZE + 2f, ACCENT);
                    setCheckMark(mark, idx == checked);
                    Row row = new Row(ctx, items[i] == null ? "" : items[i], mark, false);
                    markPressable(row);
                    row.setOnClickListener(v -> {
                        dismiss.run();
                        if (onPick != null) {
                            try { onPick.run(idx); } catch (Throwable ignored) {}
                        }
                    });
                    inner.addView(row, new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT));
                    rows.add(row);
                }
                applyDialogRowsPressGroup(inner, rows);
            }
        });
    }
    /** 多选列表对话框：点“确定”后回传选中状态数组。 */
    public static void multiChoiceDialog(final View anchor, String title,
                                         final String[] items, final boolean[] checked,
                                         final MultiCb onResult) {
        if (items == null || items.length == 0) return;
        final boolean[] sel = new boolean[items.length];
        if (checked != null) {
            System.arraycopy(checked, 0, sel, 0, Math.min(checked.length, items.length));
        }
        showPanel(anchor, title, 10f, new PanelBuilder() {
            @Override public void build(ViewGroup host, final Context ctx,
                                        final LinearLayout inner, android.widget.FrameLayout panel,
                                        final Runnable dismiss) {
                final java.util.ArrayList<View> rows = new java.util.ArrayList<>();
                for (int i = 0; i < items.length; i++) {
                    final int idx = i;
                    final TextView mark = text(ctx, "", BODY_SIZE + 2f, ACCENT);
                    setCheckMark(mark, sel[idx]);
                    Row row = new Row(ctx, items[i] == null ? "" : items[i], mark, false);
                    markPressable(row);
                    row.setOnClickListener(v -> {
                        sel[idx] = !sel[idx];
                        setCheckMark(mark, sel[idx]);
                    });
                    inner.addView(row, new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT));
                    rows.add(row);
                }
                applyDialogRowsPressGroup(inner, rows);
                addDialogButtons(ctx, inner, sDialogCancelLabel, sDialogOkLabel, dismiss,
                        null,
                        () -> {
                            if (onResult != null) {
                                try { onResult.onResult(sel); } catch (Throwable ignored) {}
                            }
                        });
            }
        });
    }
    /** 日期选择回调：month 为 1..12。 */
    public interface DateCb { void onDate(int year, int month, int day); }
    /** 时间选择回调：hour 0..23。 */
    public interface TimeCb { void onTime(int hour, int minute); }
    /** 日期选择对话框（系统 DatePickerDialog，按当前 SoftUi 深浅色选择主题）。 */
    public static void datePickerDialog(Context c, int year, int month, int day,
                                        final DateCb cb) {
        if (c == null) return;
        try {
            int theme = DARK ? android.R.style.Theme_Material_Dialog_Alert
                             : android.R.style.Theme_Material_Light_Dialog_Alert;
            android.app.DatePickerDialog d = new android.app.DatePickerDialog(c, theme,
                    (view, y, m, d2) -> { if (cb != null) cb.onDate(y, m + 1, d2); },
                    year, Math.max(0, Math.min(11, month - 1)),
                    Math.max(1, Math.min(31, day)));
            d.show();
        } catch (Throwable t) {
            reportError("SoftUi", "datePickerDialog failed", t);
        }
    }
    /** 时间选择对话框（系统 TimePickerDialog）。 */
    public static void timePickerDialog(Context c, int hour, int minute, boolean is24Hour,
                                        final TimeCb cb) {
        if (c == null) return;
        try {
            int theme = DARK ? android.R.style.Theme_Material_Dialog_Alert
                             : android.R.style.Theme_Material_Light_Dialog_Alert;
            android.app.TimePickerDialog d = new android.app.TimePickerDialog(c, theme,
                    (view, h, m) -> { if (cb != null) cb.onTime(h, m); },
                    Math.max(0, hour), Math.max(0, minute), is24Hour);
            d.show();
        } catch (Throwable t) {
            reportError("SoftUi", "timePickerDialog failed", t);
        }
    }
    /** 滚轮数字选择器（系统 NumberPicker，值变化时回调）。 */
    public static android.widget.NumberPicker numberPicker(Context c, int min, int max,
                                                           int value, final IntCb cb) {
        android.widget.NumberPicker np = new android.widget.NumberPicker(c);
        np.setMinValue(min);
        np.setMaxValue(max);
        np.setValue(Math.max(min, Math.min(max, value)));
        np.setWrapSelectorWheel(false);
        np.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        if (cb != null) {
            np.setOnValueChangedListener((picker, oldVal, newVal) -> cb.run(newVal));
        }
        return np;
    }
    public interface PanelBuilder {
        void build(ViewGroup host, Context ctx, LinearLayout inner, android.widget.FrameLayout panel, Runnable dismiss);
    }

    public static void showPanel(final View anchor, String title, float titleBottomMarginDp,
                                 final PanelBuilder builder) {
        try {

            ViewGroup host = null;
            View v0 = anchor;
            while (v0 instanceof View) {
                if (v0 instanceof ViewGroup) host = (ViewGroup) v0;
                android.view.ViewParent pp = v0.getParent();
                if (!(pp instanceof View)) break;
                v0 = (View) pp;
            }
            if (host == null) host = resolveHost(anchor);
            if (host == null) return;
            final ViewGroup fhost = host;
            final Context ctx = host.getContext();
            final android.widget.ScrollView sample = scrollerOf(host);

            final android.widget.FrameLayout overlay = new android.widget.FrameLayout(ctx);
            overlay.setBackgroundColor(SCRIM);
            overlay.setClickable(true);
            overlay.setFocusable(true);
            final android.widget.FrameLayout panel = new android.widget.FrameLayout(ctx);
            panel.setClickable(true);
            final float corner = 28f;
            panel.setClipToOutline(true);
            panel.setOutlineProvider(new android.view.ViewOutlineProvider() {
                @Override public void getOutline(View v, android.graphics.Outline o) {
                    int w = v.getWidth(), h = v.getHeight();
                    if (w <= 0 || h <= 0) { o.setEmpty(); return; }
                    o.setRoundRect(0, 0, w, h, dp(v.getContext(), corner));
                }
            });
            final Runnable[] adjustPanelHeight = new Runnable[1];
            adjustPanelHeight[0] = () -> {
                try {
                    int w = panel.getWidth();
                    if (w <= 0) w = ctx.getResources().getDisplayMetrics().widthPixels - dp(ctx, 24f);
                    panel.measure(
                            View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
                    int targetH = panel.getMeasuredHeight();

                    int screenH = ctx.getResources().getDisplayMetrics().heightPixels;
                    int maxPanelH = screenH - dp(ctx, 40f) * 2 - navBarH(ctx);
                    if (maxPanelH < dp(ctx, 120f)) maxPanelH = screenH - dp(ctx, 40f) * 2;
                    if (targetH > maxPanelH) targetH = maxPanelH;
                    android.widget.FrameLayout.LayoutParams p2 =
                            (android.widget.FrameLayout.LayoutParams) panel.getLayoutParams();
                    if (p2 != null) {
                        p2.height = targetH;
                        panel.setLayoutParams(p2);
                    }
                } catch (Throwable ignored) {}
            };

            final LinearLayout inner = new LinearLayout(ctx);
            inner.setOrientation(LinearLayout.VERTICAL);
            int pad = dp(ctx, PAD + 6f);
            inner.setPadding(pad, pad, pad, pad);
            inner.setClipChildren(false);
            inner.setClipToPadding(false);
            if (title != null && title.length() > 0) {
                TextView tvT = text(ctx, title, BODY_SIZE + 2f, TEXT_PRIMARY);
                tvT.setTypeface(tvT.getTypeface(), android.graphics.Typeface.BOLD);
                tvT.setGravity(Gravity.CENTER);
                LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                tlp.bottomMargin = dp(ctx, titleBottomMarginDp);
                inner.addView(tvT, tlp);
            }

            final LiveGlass[] glassRef = new LiveGlass[1];
            final Runnable dismiss = () -> dismissPanelRaw(fhost, overlay, panel, ctx, glassRef[0]);

            if (builder != null) {
                builder.build(fhost, ctx, inner, panel, dismiss);
            }

            panel.addView(inner, new android.widget.FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            final android.widget.FrameLayout.LayoutParams plp =
                    new android.widget.FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            plp.gravity = Gravity.BOTTOM;
            plp.leftMargin = dp(ctx, 12f);
            plp.rightMargin = dp(ctx, 12f);
            final int baseBottom = dp(ctx, 40f);
            plp.bottomMargin = baseBottom;
            overlay.addView(panel, plp);

            final int[] curMargin = { baseBottom };
            final android.animation.ValueAnimator[] insetAnim =
                    new android.animation.ValueAnimator[1];
            overlay.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                @Override public android.view.WindowInsets onApplyWindowInsets(View v, android.view.WindowInsets insets) {
                    int ime = 0;
                    if (android.os.Build.VERSION.SDK_INT >= 30) {
                        try { ime = insets.getInsets(android.view.WindowInsets.Type.ime()).bottom; } catch (Throwable ignored) {}
                    }
                    final int toMargin = (ime > 0) ? ime + dp(ctx, 12f) : baseBottom;
                    if (toMargin == curMargin[0]) return insets;
                    curMargin[0] = toMargin;
                    if (insetAnim[0] != null) insetAnim[0].cancel();
                    android.animation.ValueAnimator va =
                            android.animation.ValueAnimator.ofInt(plp.bottomMargin, toMargin);
                    insetAnim[0] = va;
                    va.setDuration(200);
                    va.setInterpolator(new android.view.animation.DecelerateInterpolator());
                    va.addUpdateListener(a -> {
                        plp.bottomMargin = (Integer) a.getAnimatedValue();
                        panel.setLayoutParams(plp);
                        LiveGlass g = glassRef[0];
                        if (g != null) g.doTick();
                    });
                    va.start();
                    return insets;
                }
            });

            panel.post(new Runnable() {
                @Override public void run() {
                    adjustPanelHeight[0].run();
                    if (sample != null) {
                        try {
                            LiveGlass g = new LiveGlass(ctx, sample, BLUR_RADIUS, GLASS_TINT, corner);
                            g.setClickable(false);
                            glassRef[0] = g;
                            panel.addView(g, 0, new android.widget.FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT));
                            g.start();
                        } catch (Throwable t2) {
                            reportError("SoftUi", "showPanel glass failed", t2);
                            panel.setBackground(roundRect(CARD_FILL, corner, ctx));
                        }
                    } else {
                        panel.setBackground(roundRect(DIALOG_FILL, corner, ctx));
                    }
                }
            });

            overlay.requestApplyInsets();
            fhost.addView(overlay, new android.view.ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            overlay.setAlpha(0f);
            overlay.animate().alpha(1f).setDuration(180).start();
            panel.setTranslationY(dp(ctx, 80f));
            final android.animation.ValueAnimator enter =
                    android.animation.ValueAnimator.ofFloat(dp(ctx, 80f), 0f);
            enter.setDuration(240);
            enter.setInterpolator(new android.view.animation.DecelerateInterpolator());
            enter.addUpdateListener(a -> {
                panel.setTranslationY((Float) a.getAnimatedValue());
                LiveGlass g = glassRef[0];
                if (g != null) g.doTick();
            });
            enter.start();
            panel.setTag(PANEL_ENTER_TAG, enter);
        } catch (Throwable t) {
            reportError("SoftUi", "showPanel failed", t);
        }
    }

    private static void dismissPanelRaw(final ViewGroup host, final View overlayView,
                                        final View panelView, final Context ctx, final LiveGlass glass) {
        try {
            if (overlayView.getParent() == null) return;
            if (Boolean.TRUE.equals(overlayView.getTag(PANEL_DISMISS_TAG))) return;
            overlayView.setTag(PANEL_DISMISS_TAG, Boolean.TRUE);
            // 可打断：取消仍在进行的入场动画，从当前位置继续滑出 / 淡出
            Object enterTag = panelView.getTag(PANEL_ENTER_TAG);
            if (enterTag instanceof android.animation.ValueAnimator) {
                ((android.animation.ValueAnimator) enterTag).cancel();
                panelView.setTag(PANEL_ENTER_TAG, null);
            }
            panelView.animate().translationY(dp(ctx, 80f)).setDuration(200)
                    .setInterpolator(new android.view.animation.AccelerateInterpolator())
                    .setUpdateListener(a -> { if (glass != null) glass.doTick(); })
                    .start();
            overlayView.animate().alpha(0f).setDuration(200)
                    .setListener(new android.animation.AnimatorListenerAdapter() {
                        @Override public void onAnimationEnd(android.animation.Animator a) {
                            try { host.removeView(overlayView); } catch (Throwable ignored) {}
                        }
                    }).start();
        } catch (Throwable ignored) {}
    }

    private static ViewGroup resolveHost(View anchor) {
        if (anchor instanceof ViewGroup) return (ViewGroup) anchor;
        if (anchor != null) {
            android.view.ViewParent p = anchor.getParent();
            while (p != null) {
                if (p instanceof ViewGroup) return (ViewGroup) p;
                p = p.getParent();
            }
        }
        return null;
    }

    public static View segmentRow(Context c, String title, final String[] labels,
                                  int selected, final IntCb cb) {
        final SegmentedView seg = new SegmentedView(c, labels, selected, cb);
        LinearLayout line = hRow(c);
        line.setMinimumHeight(dp(c, ROW_H));
        if (title != null && title.length() > 0) {
            TextView tv = text(c, title, BODY_SIZE, TEXT_PRIMARY);
            line.addView(tv, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        } else {
            line.addView(new View(c), new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                dp(c, 192f), dp(c, 32f));
        line.setClipChildren(false);
        line.setClipToPadding(false);
        line.addView(seg, slp);

        line.post(() -> {
            android.view.ViewParent p = line.getParent();
            while (p instanceof android.view.ViewGroup) {
                android.view.ViewGroup g = (android.view.ViewGroup) p;
                g.setClipChildren(false);
                g.setClipToPadding(false);
                p = g.getParent();
            }
        });
        return line;
    }

    public interface IntCb { void run(int index); }

    @SuppressLint("ViewConstructor")
    public static class SegmentedView extends View {
        private final String[] labels;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final android.graphics.RectF thumb = new RectF();
        private final Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final android.text.TextPaint txp = new android.text.TextPaint(Paint.ANTI_ALIAS_FLAG);
        private int selected;
        private float anim;
        private ValueAnimator animator;
        private float pressScale = 1f;
        private ValueAnimator scaleAnimator;
        private final IntCb cb;
        public SegmentedView(Context c, String[] labels, int selected, IntCb cb) {
            super(c);
            this.labels = labels;
            this.selected = Math.max(0, Math.min(labels.length - 1, selected));
            this.anim = this.selected;
            this.cb = cb;
            setClickable(true);
        }
        /** 立即设置选中项（无动画、不触发回调），用于从数据源刷新界面。 */
        public void setSelectedImmediate(int idx) {
            if (idx < 0 || idx >= labels.length) return;
            if (animator != null) { animator.cancel(); animator = null; }
            selected = idx;
            anim = idx;
            invalidate();
        }
        @Override protected void onMeasure(int w, int h) {
            setMeasuredDimension(getLayoutParams() != null && getLayoutParams().width > 0
                    ? getLayoutParams().width : dp(getContext(), 192f),
                    getLayoutParams() != null && getLayoutParams().height > 0
                            ? getLayoutParams().height : dp(getContext(), 32f));
        }
        private void select(int idx, boolean notify) {
            if (idx < 0 || idx >= labels.length) return;
            if (idx == selected) return;
            if (animator != null) animator.cancel();
            final int target = idx;
            animator = ValueAnimator.ofFloat(anim, idx);
            animator.setDuration(220L);
            animator.setInterpolator(new android.view.animation.DecelerateInterpolator());
            animator.addUpdateListener(a -> { anim = (Float) a.getAnimatedValue(); invalidate(); });
            animator.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(android.animation.Animator a) {
                    anim = target;
                    invalidate();

                    if (notify && cb != null) cb.run(target);
                }
            });
            animator.start();
            selected = idx;
        }

        private void animatePress(boolean down) {
            final float target = down ? 1.12f : 1.0f;
            if (scaleAnimator != null) scaleAnimator.cancel();
            scaleAnimator = ValueAnimator.ofFloat(pressScale, target);
            scaleAnimator.setDuration(down ? 130L : 180L);
            scaleAnimator.setInterpolator(down
                    ? new android.view.animation.DecelerateInterpolator()
                    : new android.view.animation.OvershootInterpolator(1.6f));
            scaleAnimator.addUpdateListener(a -> {
                pressScale = (Float) a.getAnimatedValue();
                invalidate();
            });
            scaleAnimator.start();
        }
        @Override public boolean onTouchEvent(android.view.MotionEvent e) {
            if (!isEnabled()) return false;
            float segW = getWidth() / (float) labels.length;
            switch (e.getActionMasked()) {
                case android.view.MotionEvent.ACTION_DOWN:

                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                    dragging = true;
                    downX = e.getX();
                    moved = false;
                    animatePress(true);

                    return true;
                case android.view.MotionEvent.ACTION_MOVE:
                    if (dragging) {
                        if (Math.abs(e.getX() - downX) > dp(getContext(), 4f)) moved = true;
                        if (moved) snapToIndex(e.getX(), segW, false);
                    }
                    return true;
                case android.view.MotionEvent.ACTION_UP:
                case android.view.MotionEvent.ACTION_CANCEL:
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                    if (dragging) {
                        dragging = false;
                        final int idx = indexAt(e.getX(), segW);
                        commitTo(idx);
                    }
                    animatePress(false);
                    performClick();
                    return true;
            }
            return true;
        }
        private boolean dragging = false;
        private float downX = 0f;
        private boolean moved = false;

        private void snapToIndex(float x, float segW, boolean notify) {
            if (animator != null) { animator.cancel(); animator = null; }
            float t = Math.max(0f, Math.min(labels.length - 1, x / segW));
            anim = t;
            invalidate();
        }
        private int indexAt(float x, float segW) {
            return Math.max(0, Math.min(labels.length - 1, (int) (x / segW)));
        }

        private void commitTo(final int idx) {
            final int clamped = Math.max(0, Math.min(labels.length - 1, idx));
            final boolean changed = (clamped != selected);
            selected = clamped;
            if (animator != null) animator.cancel();
            animator = ValueAnimator.ofFloat(anim, selected);
            animator.setDuration(180L);
            animator.setInterpolator(new android.view.animation.DecelerateInterpolator());
            animator.addUpdateListener(a -> { anim = (Float) a.getAnimatedValue(); invalidate(); });
            animator.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(android.animation.Animator a) {
                    anim = selected;
                    invalidate();
                    if (changed && cb != null) cb.run(selected);
                }
            });
            animator.start();
        }
        @Override public boolean performClick() { super.performClick(); return true; }
        @Override protected void onDraw(Canvas cv) {
            float w = getWidth(), h = getHeight();
            float r = h / 2f;

            paint.setColor(DARK ? 0x66000000 : 0x16000000);
            rect.set(0, 0, w, h);
            cv.drawRoundRect(rect, r, r, paint);

            float segW = w / labels.length;
            float pad = dp(getContext(), 2f);
            float left = pad + segW * anim;
            thumb.set(left, pad, left + (segW - pad * 2), h - pad);

            if (pressScale != 1f) {
                float cxT = thumb.centerX(), cyT = thumb.centerY();
                float hw = thumb.width() / 2f * pressScale;
                float hh = thumb.height() / 2f * pressScale;
                thumb.set(cxT - hw, cyT - hh, cxT + hw, cyT + hh);
            }
            tp.setColor(DARK ? 0xFF636366 : 0xFFFFFFFF);
            tp.setShadowLayer(dp(getContext(), 3f), 0f, dp(getContext(), 1f),
                    DARK ? 0x40000000 : 0x22000000);
            cv.drawRoundRect(thumb, thumb.height() / 2f, thumb.height() / 2f, tp);
            tp.clearShadowLayer();

            txp.setTextSize(dp(getContext(), 13.5f));
            txp.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            txp.setTextAlign(Paint.Align.CENTER);
            float baseline = h / 2f - (txp.descent() + txp.ascent()) / 2f;
            for (int i = 0; i < labels.length; i++) {
                float cx = segW * i + segW / 2f;

                boolean on = Math.abs(anim - i) < 0.5f;
                txp.setColor(on ? (DARK ? 0xFFFFFFFF : 0xFF000000) : TEXT_SECONDARY);
                cv.drawText(labels[i], cx, baseline, txp);
            }
        }
    }
    @SuppressLint("ClickableViewAccessibility") // onTouch 只负责按压态（返回 false，点击仍由 View 处理）
    private static TextView dialogButton(Context c, String label, int color,
                                         boolean filled, boolean stretch) {
        TextView t = text(c, label, BODY_SIZE, filled ? 0xFFFFFFFF : color);
        t.setGravity(Gravity.CENTER);
        final float radius = dp(c, 24f);
        int ph = stretch ? dp(c, 8f) : dp(c, 22f), pv = dp(c, 10f);
        t.setPadding(ph, pv, ph, pv);
        final int baseColor = filled ? ACCENT : BTN_SUBTLE;
        final int pressColor = filled ? darken(ACCENT, 0.85f) : BTN_SUBTLE_PRESS;
        final android.graphics.drawable.GradientDrawable bg =
                new android.graphics.drawable.GradientDrawable();
        bg.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
        bg.setCornerRadius(radius);
        bg.setColor(baseColor);
        t.setBackground(bg);
        t.setOnTouchListener((v, e) -> {
            switch (e.getActionMasked()) {
                case android.view.MotionEvent.ACTION_DOWN:
                    bg.setColor(pressColor);
                    v.invalidate();
                    break;
                case android.view.MotionEvent.ACTION_UP:
                case android.view.MotionEvent.ACTION_CANCEL:
                    bg.setColor(baseColor);
                    v.invalidate();
                    break;
            }
            return false;
        });
        return t;
    }

    private static void addDialogMessage(final Context ctx, final LinearLayout inner,
                                         final String msg, final int gravity) {
        if (msg == null || msg.length() == 0) return;
        TextView tvM = text(ctx, msg, SUB_SIZE + 2f, TEXT_SECONDARY);
        tvM.setGravity(gravity);
        tvM.setLineSpacing(dp(ctx, 5f), 1f);
        final android.widget.ScrollView msgScroll = new android.widget.ScrollView(ctx);
        msgScroll.setVerticalFadingEdgeEnabled(true);
        msgScroll.setFadingEdgeLength(dp(ctx, 20f));
        msgScroll.setVerticalScrollBarEnabled(false);
        msgScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        msgScroll.addView(tvM, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.bottomMargin = dp(ctx, 16f);
        inner.addView(msgScroll, mlp);
        try {
            int panelW = ctx.getResources().getDisplayMetrics().widthPixels - dp(ctx, 24f);
            int contentW = panelW - dp(ctx, (PAD + 6f) * 2f);
            tvM.measure(
                    View.MeasureSpec.makeMeasureSpec(contentW, View.MeasureSpec.AT_MOST),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            int maxMsgH = Math.round(ctx.getResources().getDisplayMetrics().heightPixels * 0.55f);
            int th = tvM.getMeasuredHeight();
            if (th > maxMsgH) {
                mlp.height = maxMsgH;
                msgScroll.setLayoutParams(mlp);
            }
        } catch (Throwable ignored) {}
    }

    private static void addDialogButtons(final Context ctx, final LinearLayout inner,
                                         final String cancelLabel, final String okLabel,
                                         final Runnable dismiss,
                                         final Runnable onCancel, final Runnable onOk) {
        LinearLayout btnRow = new LinearLayout(ctx);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.BOTTOM);
        if (okLabel == null) {
            TextView btnClose = dialogButton(ctx, cancelLabel, ACCENT, true, true);
            btnClose.setOnClickListener(v -> {
                dismiss.run();
                if (onOk != null) {
                    try { onOk.run(); } catch (Throwable ignored) {}
                }
            });
            btnRow.addView(btnClose, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 46f)));
        } else {
            TextView btnCancel = dialogButton(ctx, cancelLabel, TEXT_SECONDARY, false, true);
            btnCancel.setOnClickListener(v -> {
                dismiss.run();
                if (onCancel != null) {
                    try { onCancel.run(); } catch (Throwable ignored) {}
                }
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, dp(ctx, 46f), 1f);
            clp.rightMargin = dp(ctx, 8f);
            btnRow.addView(btnCancel, clp);
            TextView btnOk = dialogButton(ctx, okLabel, ACCENT, true, true);
            btnOk.setOnClickListener(v -> {
                dismiss.run();
                if (onOk != null) {
                    try { onOk.run(); } catch (Throwable ignored) {}
                }
            });
            LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(0, dp(ctx, 46f), 1f);
            olp.leftMargin = dp(ctx, 8f);
            btnRow.addView(btnOk, olp);
        }
        LinearLayout.LayoutParams brlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        brlp.topMargin = dp(ctx, 12f);
        inner.addView(btnRow, brlp);
    }
    private static int darken(int color, float k) {
        int a = (color >>> 24) & 0xFF;
        int r = (int) (((color >> 16) & 0xFF) * k);
        int g = (int) (((color >> 8) & 0xFF) * k);
        int b = (int) ((color & 0xFF) * k);
        return (a << 24) | (clamp8(r) << 16) | (clamp8(g) << 8) | clamp8(b);
    }
    private static int clamp8(int v) { return v < 0 ? 0 : (v > 255 ? 255 : v); }
    private static void cancelFoldAnim(View holder) {
        try {
            Object t = holder.getTag(FOLD_ANIM_TAG);
            if (t instanceof ValueAnimator) {
                ((ValueAnimator) t).cancel();
            }
            holder.setTag(FOLD_ANIM_TAG, null);
        } catch (Throwable ignored) {}
    }
    public static int measureContentHeight(View v) {
        try {
            int w = v.getWidth();
            if (w <= 0) {
                android.view.ViewParent p = v.getParent();
                w = (p instanceof View) ? ((View) p).getWidth() : 0;
            }
            if (w <= 0) {
                w = v.getContext().getResources().getDisplayMetrics().widthPixels;
            }
            int wSpec = View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.AT_MOST);
            int hSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
            v.measure(wSpec, hSpec);
            int h = v.getMeasuredHeight();
            return h > 0 ? h : 0;
        } catch (Throwable t) {
            return 0;
        }
    }
    public static Row toggle(Context c, String title, boolean checked,
                             Switch.OnChange cb, float extraDp) {
        return toggle(c, title, checked, cb, extraDp, true);
    }
    public static Row toggle(Context c, String title, boolean checked,
                             Switch.OnChange cb, float extraDp, boolean rowClickable) {
        Switch sw = new Switch(c);
        sw.setCheckedImmediate(checked);
        if (cb != null) sw.setOnChange(cb);
        Row r = new Row(c, title, sw, false);
        if (extraDp > 0f) r.indent(c, extraDp);
        if (rowClickable) r.setRowClickSwitch(sw);

        r.post(() -> {
            android.view.ViewParent p = r.getParent();
            while (p instanceof android.view.ViewGroup) {
                android.view.ViewGroup g = (android.view.ViewGroup) p;
                g.setClipChildren(false);
                g.setClipToPadding(false);
                p = g.getParent();
            }
        });
        return r;
    }
    public static TextView group(Context c, String title) {
        TextView t = text(c, title, SUB_SIZE, TEXT_SECONDARY);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(c, SIDE + 4);
        lp.topMargin = dp(c, 14);
        lp.bottomMargin = dp(c, 6);
        t.setLayoutParams(lp);
        return t;
    }
    public static View group(Context c, String title, View action) {
        LinearLayout line = new LinearLayout(c);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lpl = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpl.leftMargin = dp(c, SIDE + 4);
        lpl.rightMargin = dp(c, SIDE);
        lpl.topMargin = dp(c, 14);
        lpl.bottomMargin = dp(c, 6);
        line.setLayoutParams(lpl);
        TextView t = text(c, title, SUB_SIZE, TEXT_SECONDARY);
        line.addView(t, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (action != null) line.addView(action);
        return line;
    }
    public static Row link(Context c, String title, final OnClick cb) {
        TextView arrow = text(c, "›", BODY_SIZE + 4, TEXT_SECONDARY);
        Row r = new Row(c, title, arrow, false);
        markPressable(r);
        r.setOnClickListener(v -> { if (cb != null) cb.onClick(); });
        return r;
    }

    public static Row link(Context c, String title, int pressFillColor, final OnClick cb) {
        return link(c, title, cb).pressFill(pressFillColor);
    }
    public static TextView statusText(Context c, String s) {
        return text(c, s == null ? "" : s, SUB_SIZE, TEXT_SECONDARY);
    }
    public static void toast(Context c, String msg) {
        toast(c, msg, false);
    }
    public static void toast(Context c, String msg, boolean longDuration) {
        if (c == null || msg == null || msg.length() == 0) return;
        try {
            android.widget.Toast.makeText(c, msg,
                    longDuration ? android.widget.Toast.LENGTH_LONG
                                 : android.widget.Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {}
    }
    /** 底部提示条（Snackbar）：约 2.5 秒后自动消失；anchor 传页面内任意视图即可。 */
    public static void snackbar(View anchor, String message) {
        snackbar(anchor, message, null, null);
    }
    /** 底部提示条：可带一个动作按钮（点击后执行 action 并关闭）。 */
    public static void snackbar(final View anchor, String message, final String actionLabel,
                                final OnClick action) {
        if (message == null) return;
        try {
            ViewGroup host = null;
            View v = anchor;
            while (v instanceof View) {
                if (v instanceof ViewGroup) host = (ViewGroup) v;
                android.view.ViewParent p = v.getParent();
                if (!(p instanceof View)) break;
                v = (View) p;
            }
            if (host == null) host = resolveHost(anchor);
            if (!(host instanceof android.widget.FrameLayout) && anchor != null) {
                View content = anchor.getRootView().findViewById(android.R.id.content);
                if (content instanceof ViewGroup) host = (ViewGroup) content;
            }
            if (host == null) {
                if (anchor != null) toast(anchor.getContext(), message);
                return;
            }
            final ViewGroup fhost = host;
            final View old = fhost.findViewWithTag("softui:snackbar");
            if (old != null) {
                try { fhost.removeView(old); } catch (Throwable ignored) {}
            }
            final Context ctx = fhost.getContext();
            final LinearLayout bar = hRow(ctx);
            bar.setTag("softui:snackbar");
            bar.setBackground(roundRect(0xE6242426, 14f, ctx));
            if (GLASS_CONTROLS) glass(bar);
            int ph = dp(ctx, 16f), pv = dp(ctx, 12f);
            bar.setPadding(ph, pv, ph, pv);
            bar.setClickable(true);
            TextView msg = text(ctx, message, BODY_SIZE - 1f, 0xFFFFFFFF);
            msg.setMaxLines(3);
            msg.setEllipsize(android.text.TextUtils.TruncateAt.END);
            bar.addView(msg, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            final Runnable dismiss = () -> {
                try {
                    if (bar.getParent() == null) return;
                    bar.animate().alpha(0f).translationY(dp(ctx, 12f)).setDuration(160)
                            .withEndAction(() -> {
                                try { fhost.removeView(bar); } catch (Throwable ignored) {}
                            }).start();
                } catch (Throwable ignored) {}
            };
            if (actionLabel != null && actionLabel.length() > 0) {
                TextView btn = text(ctx, actionLabel, BODY_SIZE - 1f, 0xFF64D2FF);
                btn.setTypeface(btn.getTypeface(), android.graphics.Typeface.BOLD);
                btn.setClickable(true);
                btn.setFocusable(true);
                int bh = dp(ctx, 10f), bv = dp(ctx, 6f);
                btn.setPadding(bh, bv, bh, bv);
                LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                blp.leftMargin = dp(ctx, 8f);
                btn.setOnClickListener(x -> {
                    dismiss.run();
                    if (action != null) {
                        try { action.onClick(); } catch (Throwable ignored) {}
                    }
                });
                bar.addView(btn, blp);
            }
            bar.setOnClickListener(x -> dismiss.run());
            android.widget.FrameLayout.LayoutParams lp =
                    new android.widget.FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.BOTTOM;
            lp.leftMargin = dp(ctx, 12f);
            lp.rightMargin = dp(ctx, 12f);
            lp.bottomMargin = navBarH(ctx) + dp(ctx, 16f);
            fhost.addView(bar, lp);
            bar.setAlpha(0f);
            bar.setTranslationY(dp(ctx, 16f));
            bar.animate().alpha(1f).translationY(0f).setDuration(180).start();
            bar.postDelayed(dismiss, 2600L);
        } catch (Throwable t) {
            reportError("SoftUi", "snackbar failed", t);
        }
    }
    /** 按钮样式：主按钮（强调色填充、白字）。 */
    public static final int BUTTON_PRIMARY = 0;
    /** 按钮样式：次按钮（浅色填充、强调色文字）。 */
    public static final int BUTTON_SECONDARY = 1;
    /** 按钮样式：文字按钮（无填充、强调色文字）。 */
    public static final int BUTTON_PLAIN = 2;
    /** 通用按钮（默认主按钮样式）。返回 TextView，可继续 setEnabled() / setText()。 */
    public static TextView button(Context c, String label, final OnClick cb) {
        return button(c, label, BUTTON_PRIMARY, cb);
    }
    /** 通用按钮：style 取 {@link #BUTTON_PRIMARY} / {@link #BUTTON_SECONDARY} / {@link #BUTTON_PLAIN}。 */
    public static TextView button(Context c, String label, int style, final OnClick cb) {
        final boolean primary = style == BUTTON_PRIMARY;
        final boolean plain = style == BUTTON_PLAIN;
        final int normalFill = primary ? ACCENT : (plain ? 0x00000000 : BTN_SUBTLE);
        final int pressedFill = primary ? darken(ACCENT, 0.85f) : BTN_SUBTLE_PRESS;
        final int disabledFill = primary ? DISABLED_ACCENT : (plain ? 0x00000000 : 0x0A000000);
        final float radiusDp = 14f;
        android.graphics.drawable.StateListDrawable sl =
                new android.graphics.drawable.StateListDrawable();
        sl.addState(new int[]{-android.R.attr.state_enabled},
                roundRect(disabledFill, radiusDp, c));
        sl.addState(new int[]{android.R.attr.state_pressed},
                roundRect(pressedFill, radiusDp, c));
        sl.addState(new int[]{android.R.attr.state_focused},
                roundRect(pressedFill, radiusDp, c));
        sl.addState(new int[]{}, roundRect(normalFill, radiusDp, c));
        TextView b = text(c, label == null ? "" : label, BODY_SIZE,
                primary ? 0xFFFFFFFF : ACCENT);
        b.setGravity(Gravity.CENTER);
        b.setTypeface(b.getTypeface(), android.graphics.Typeface.BOLD);
        b.setTextColor(new android.content.res.ColorStateList(
                new int[][]{{-android.R.attr.state_enabled}, {}},
                new int[]{primary ? 0x99FFFFFF : DISABLED_ACCENT,
                        primary ? 0xFFFFFFFF : ACCENT}));
        b.setBackground(sl);
        int ph = dp(c, 20f), pv = dp(c, 11f);
        b.setPadding(ph, pv, ph, pv);
        b.setMinHeight(dp(c, 44f));
        b.setMinWidth(dp(c, 72f));
        b.setClickable(true);
        b.setFocusable(true);
        b.setOnClickListener(v -> { if (cb != null) cb.onClick(); });
        return b;
    }
    /** 带图标的通用按钮：icon 显示在文字左侧（18dp）。 */
    public static TextView button(Context c, String label,
                                  android.graphics.drawable.Drawable icon, int style,
                                  final OnClick cb) {
        TextView b = button(c, label, style, cb);
        setIcon(b, icon, 18);
        return b;
    }
    /** 给 TextView 设置左侧图标（默认 18dp）；icon 传 null 清除图标。 */
    public static void setIcon(TextView tv, android.graphics.drawable.Drawable icon,
                               int sizeDp) {
        if (tv == null) return;
        if (icon == null) {
            tv.setCompoundDrawablesRelative(null, null, null, null);
            return;
        }
        int s = dp(tv.getContext(), sizeDp > 0 ? sizeDp : 18f);
        icon.setBounds(0, 0, s, s);
        tv.setCompoundDrawablesRelative(icon, null, null, null);
        tv.setCompoundDrawablePadding(dp(tv.getContext(), 6f));
    }
    /** 角标（小胶囊，默认红底白字）。 */
    public static TextView badge(Context c, String text) {
        return badge(c, text, 0xFFFF3B30);
    }
    /** 角标（自定义底色）。 */
    public static TextView badge(Context c, String text, int bgColor) {
        TextView b = text(c, text == null ? "" : text, SUB_SIZE - 1f, 0xFFFFFFFF);
        b.setBackground(roundRect(bgColor, 11f, c));
        b.setMinWidth(dp(c, 20f));
        b.setMinHeight(dp(c, 20f));
        b.setPadding(dp(c, 6f), 0, dp(c, 6f), 0);
        b.setIncludeFontPadding(false);
        b.setGravity(Gravity.CENTER);
        return b;
    }
    /** 水平分割线（左右留边距，0.5dp）。 */
    public static View divider(Context c) {
        View d = new View(c);
        d.setBackgroundColor(DIVIDER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 0.5f)));
        lp.leftMargin = dp(c, SIDE);
        lp.rightMargin = dp(c, SIDE);
        d.setLayoutParams(lp);
        return d;
    }
    /** 空状态占位视图：居中标题 + 可选说明。 */
    public static View emptyState(Context c, String title, String subtitle) {
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setMinimumHeight(dp(c, 180f));
        box.setPadding(dp(c, SIDE), dp(c, PAD), dp(c, SIDE), dp(c, PAD));
        TextView t1 = text(c, title == null ? "" : title, BODY_SIZE, TEXT_SECONDARY);
        t1.setGravity(Gravity.CENTER);
        box.addView(t1, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        if (subtitle != null && subtitle.length() > 0) {
            TextView t2 = text(c, subtitle, SUB_SIZE, TEXT_SECONDARY);
            t2.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp2.topMargin = dp(c, 6f);
            box.addView(t2, lp2);
        }
        return box;
    }
    public static Row action(Context c, String title, View right, final OnClick cb) {
        Row r = new Row(c, title, right, false);
        markPressable(r);
        r.setOnClickListener(v -> { if (cb != null) cb.onClick(); });
        return r;
    }
    public static View actionArrowBlock(Context c, String title, String subtitle, final OnClick cb) {
        LinearLayout line = hRow(c);
        LinearLayout texts = new LinearLayout(c);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t1 = text(c, title == null ? "" : title, BODY_SIZE, TEXT_PRIMARY);
        t1.setSingleLine(true);
        t1.setEllipsize(android.text.TextUtils.TruncateAt.END);
        texts.addView(t1, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        if (subtitle != null && subtitle.length() > 0) {
            TextView t2 = text(c, subtitle, SUB_SIZE, TEXT_SECONDARY);
            t2.setSingleLine(false);
            LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp2.topMargin = dp(c, 2f);
            texts.addView(t2, lp2);
        }
        line.addView(texts, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView arrow = text(c, "›", BODY_SIZE + 4, TEXT_SECONDARY);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.leftMargin = dp(c, 6f);
        line.addView(arrow, alp);
        LinearLayout outer = new LinearLayout(c);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setMinimumHeight(dp(c, ROW_H));
        outer.setGravity(Gravity.CENTER_VERTICAL);
        outer.addView(line, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        markPressable(outer);
        outer.setOnClickListener(v -> { if (cb != null) cb.onClick(); });
        return outer;
    }
    /** 带图标的可点击信息行：图标 + 标题 / 副标题 + 右箭头。 */
    public static View iconRow(Context c, android.graphics.drawable.Drawable icon,
                               String title, String subtitle, final OnClick cb) {
        LinearLayout line = hRow(c);
        line.setMinimumHeight(dp(c, ROW_H));
        if (icon != null) {
            int s = dp(c, 24f);
            icon.setBounds(0, 0, s, s);
            android.widget.ImageView iv = new android.widget.ImageView(c);
            iv.setImageDrawable(icon);
            iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(s, s);
            ilp.rightMargin = dp(c, 12f);
            line.addView(iv, ilp);
        }
        LinearLayout texts = new LinearLayout(c);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t1 = text(c, title == null ? "" : title, BODY_SIZE, TEXT_PRIMARY);
        t1.setSingleLine(true);
        t1.setEllipsize(android.text.TextUtils.TruncateAt.END);
        texts.addView(t1, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        if (subtitle != null && subtitle.length() > 0) {
            TextView t2 = text(c, subtitle, SUB_SIZE, TEXT_SECONDARY);
            LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp2.topMargin = dp(c, 2f);
            texts.addView(t2, lp2);
        }
        line.addView(texts, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView arrow = text(c, "›", BODY_SIZE + 4, TEXT_SECONDARY);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.leftMargin = dp(c, 6f);
        line.addView(arrow, alp);
        markPressable(line);
        line.setOnClickListener(v -> { if (cb != null) cb.onClick(); });
        return line;
    }
    public static Row actionArrow(Context c, String title, View right, final OnClick cb) {
        LinearLayout wrap = hRow(c);
        if (right != null) wrap.addView(right);
        TextView arrow = text(c, "›", BODY_SIZE + 4, TEXT_SECONDARY);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.leftMargin = dp(c, 6f);
        wrap.addView(arrow, alp);
        Row r = new Row(c, title, wrap, false);
        markPressable(r);
        r.setOnClickListener(v -> { if (cb != null) cb.onClick(); });
        return r;
    }
    public static View info(Context c, String title, String value) {
        TextView v = text(c, value == null ? "" : value, SUB_SIZE, TEXT_SECONDARY);
        return new Row(c, title, v, false);
    }
    public static View infoBlock(Context c, String title, String subtitle) {
        LinearLayout col = new LinearLayout(c);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setMinimumHeight(dp(c, ROW_H));
        col.setGravity(Gravity.CENTER_VERTICAL);
        TextView t1 = text(c, title == null ? "" : title, BODY_SIZE, TEXT_PRIMARY);
        col.addView(t1, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        if (subtitle != null && subtitle.length() > 0) {
            TextView t2 = text(c, subtitle, SUB_SIZE, TEXT_SECONDARY);
            LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp2.topMargin = dp(c, 2f);
            col.addView(t2, lp2);
        }
        return col;
    }
    public static View infoBlock(Context c, String title, String subtitle, final OnClick cb) {
        LinearLayout col = new LinearLayout(c);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setMinimumHeight(dp(c, ROW_H));
        col.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout line = hRow(c);
        LinearLayout texts = new LinearLayout(c);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t1 = text(c, title == null ? "" : title, BODY_SIZE, TEXT_PRIMARY);
        texts.addView(t1, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        if (subtitle != null && subtitle.length() > 0) {
            TextView t2 = text(c, subtitle, SUB_SIZE, TEXT_SECONDARY);
            LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp2.topMargin = dp(c, 2f);
            texts.addView(t2, lp2);
        }
        line.addView(texts, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView arrow = text(c, "›", BODY_SIZE + 4, TEXT_SECONDARY);
        line.addView(arrow);
        col.addView(line, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        col.setClickable(true);
        col.setFocusable(true);
        markPressable(col);
        col.setOnClickListener(v -> { if (cb != null) cb.onClick(); });
        return col;
    }
    public static View infoSub(Context c, String title, String subtitle, View right) {
        LinearLayout texts = new LinearLayout(c);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t1 = text(c, title == null ? "" : title, BODY_SIZE, TEXT_PRIMARY);
        t1.setSingleLine(true);
        t1.setEllipsize(android.text.TextUtils.TruncateAt.END);
        texts.addView(t1, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        if (subtitle != null && subtitle.length() > 0) {
            TextView t2 = text(c, subtitle, SUB_SIZE, TEXT_SECONDARY);
            LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp2.topMargin = dp(c, 2f);
            texts.addView(t2, lp2);
        }
        LinearLayout line = hRow(c);
        line.setMinimumHeight(dp(c, ROW_H));
        line.addView(texts, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (right != null) line.addView(right);
        return line;
    }
    public interface OnClick { void onClick(); }
    public static View slider(Context c, String title, float value,
                              float min, float max, final String unit,
                              Slider.OnChange cb) {
        return slider(c, title, value, min, max, unit, 0f, cb);
    }
    public static View slider(Context c, String title, float value,
                              float min, float max, final String unit,
                              final float step, Slider.OnChange cb) {
        LinearLayout right = hRow(c);
        final Slider sl = new Slider(c, value, min, max);
        if (step > 0f) sl.setStep(step);
        final TextView val = text(c, fmt(sl.getValue()) + (unit == null ? "" : unit),
                SUB_SIZE, TEXT_SECONDARY);
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        vlp.rightMargin = dp(c, 8);
        right.addView(val, vlp);
        sl.attachValueLabel(val, unit);
        sl.setOnChange(cb);
        right.addView(sl);
        Row row = new Row(c, title, right, false);

        row.post(() -> {
            android.view.ViewParent p = row.getParent();
            while (p instanceof android.view.ViewGroup) {
                android.view.ViewGroup g = (android.view.ViewGroup) p;
                g.setClipChildren(false);
                g.setClipToPadding(false);
                p = g.getParent();
            }
        });
        return row;
    }
    private static String fmt(float v) {
        if (v == (long) v) return String.valueOf((long) v);
        return String.valueOf(Math.round(v));
    }
    /** 系统返回句柄：{@link #unregister()} 取消注册。 */
    public interface BackHandle { void unregister(); }

    /** 预测返回（Android 14+ 系统手势）进度回调，progress 取值 0..1。 */
    public interface BackAnim {
        void onBackStarted();
        void onBackProgressed(float progress);
        /** API 34+ 带滑动边缘（0=左边缘向右滑，1=右边缘向左滑）；默认忽略边缘。 */
        default void onBackStarted(int swipeEdge) { onBackStarted(); }
        default void onBackProgressed(float progress, int swipeEdge) {
            onBackProgressed(progress);
        }
        /** API 34+ 同时带手指坐标 touchX（px，未知时为负）；默认忽略。 */
        default void onBackProgressed(float progress, int swipeEdge, float touchX) {
            onBackProgressed(progress, swipeEdge);
        }
        void onBackCancelled();
        /** 手势完成、即将执行返回动作。 */
        void onBackInvoked();
        /**
         * 手势完成后的收尾：默认立即执行 invoke；需要先播完退出动画时可重写此方法，
         * 在动画结束时再调用 invoke（invoke 内会触发业务返回回调）。
         */
        default void onBackInvoked(Runnable invoke) {
            onBackInvoked();
            if (invoke != null) invoke.run();
        }
    }

    private static final BackHandle NOOP_BACK_HANDLE = () -> {};

    /** 从 Context 中取出 Activity（自动解包 ContextWrapper）。 */
    public static android.app.Activity findActivity(Context c) {
        Context cur = c;
        while (cur != null) {
            if (cur instanceof android.app.Activity) return (android.app.Activity) cur;
            if (cur instanceof android.content.ContextWrapper) {
                Context base = ((android.content.ContextWrapper) cur).getBaseContext();
                if (base == cur) break;
                cur = base;
            } else {
                break;
            }
        }
        return null;
    }

    /**
     * 把系统返回绑定到 onBack（用于带返回按钮的页面）：
     * API 33+ 走 OnBackInvokedDispatcher（不依赖 AndroidX），API 34+ 同时接收预测返回进度并
     * 默认对 view 做跟手水平滑动（完成时补完滑出动画再执行回调）；低版本需 Activity 继承
     * {@link #BackActivity}。
     * view 从窗口 detach 时自动注销。
     */
    public static BackHandle bindBack(final View view, final OnClick onBack) {
        return bindBack(view, null, onBack);
    }

    /**
     * 同 {@link #bindBack(View, OnClick)}，可自定义预测返回进度动画（API 34+）；
     * anim 传 null 时使用对 view 的默认跟手水平滑动过渡。
     */
    public static BackHandle bindBack(final View view, final BackAnim anim,
                                      final OnClick onBack) {
        if (view == null) return NOOP_BACK_HANDLE;
        final android.app.Activity act = findActivity(view.getContext());
        if (act == null) return NOOP_BACK_HANDLE;
        final BackAnim effAnim = anim != null ? anim : viewBackAnim(view);
        final BackHandle raw;
        if (act instanceof BackActivity) {
            raw = ((BackActivity) act).registerBack(onBack, effAnim);
        } else if (android.os.Build.VERSION.SDK_INT >= 33) {
            raw = registerDispatcherBack(act, effAnim, onBack);
        } else {
            SoftUi.diag("bindBack: API<33 且 Activity 未继承 SoftUi.BackActivity，无法接管系统返回");
            return NOOP_BACK_HANDLE;
        }
        if (raw == null) return NOOP_BACK_HANDLE;
        final boolean[] done = {false};
        final BackHandle handle = () -> {
            if (done[0]) return;
            done[0] = true;
            try { raw.unregister(); } catch (Throwable ignored) {}
        };
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) {}
            @Override public void onViewDetachedFromWindow(View v) {
                handle.unregister();
                v.removeOnAttachStateChangeListener(this);
            }
        });
        return handle;
    }

    private static BackHandle registerDispatcherBack(final android.app.Activity act,
                                                      final BackAnim anim,
                                                      final OnClick onBack) {
        if (android.os.Build.VERSION.SDK_INT < 33) return null;
        try {
            final android.window.OnBackInvokedDispatcher dispatcher =
                    act.getWindow().getOnBackInvokedDispatcher();
            if (dispatcher == null) return null;
            if (android.os.Build.VERSION.SDK_INT >= 34) {
                final android.window.OnBackAnimationCallback cb =
                        new android.window.OnBackAnimationCallback() {
                            @Override public void onBackStarted(android.window.BackEvent e) {
                                if (anim != null) anim.onBackStarted(e.getSwipeEdge());
                            }
                            @Override public void onBackProgressed(android.window.BackEvent e) {
                                if (anim != null) {
                                    anim.onBackProgressed(e.getProgress(), e.getSwipeEdge(), e.getTouchX());
                                }
                            }
                            @Override public void onBackCancelled() {
                                if (anim != null) anim.onBackCancelled();
                            }
                            @Override public void onBackInvoked() {
                                if (anim != null) {
                                    anim.onBackInvoked(() -> { if (onBack != null) onBack.onClick(); });
                                } else if (onBack != null) {
                                    onBack.onClick();
                                }
                            }
                        };
                dispatcher.registerOnBackInvokedCallback(
                        android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, cb);
                return () -> {
                    try { dispatcher.unregisterOnBackInvokedCallback(cb); } catch (Throwable ignored) {}
                };
            }
            final android.window.OnBackInvokedCallback cb =
                    new android.window.OnBackInvokedCallback() {
                        @Override public void onBackInvoked() {
                            if (anim != null) {
                                anim.onBackInvoked(() -> { if (onBack != null) onBack.onClick(); });
                            } else if (onBack != null) {
                                onBack.onClick();
                            }
                        }
                    };
            dispatcher.registerOnBackInvokedCallback(
                    android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, cb);
            return () -> {
                try { dispatcher.unregisterOnBackInvokedCallback(cb); } catch (Throwable ignored) {}
            };
        } catch (Throwable t) {
            reportError("SoftUi", "registerDispatcherBack failed", t);
            return null;
        }
    }

    private static int animWidth(final View v) {
        int w = v.getWidth();
        if (w <= 0) w = v.getResources().getDisplayMetrics().widthPixels;
        return Math.max(1, w);
    }
    private static android.view.animation.Interpolator slideEaseOut() {
        return new android.view.animation.PathInterpolator(0.2f, 0.85f, 0.3f, 1f);
    }
    private static android.view.animation.Interpolator slideEaseIn() {
        return new android.view.animation.PathInterpolator(0.35f, 0f, 0.85f, 0.4f);
    }

    /* ---------- 景深（depth）：上层毛玻璃面板 + 投影阴影 ---------- */
    /** 上层页面滑动时的最大投影高度（dp）。 */
    private static final float DEPTH_ELEVATION_DP = 14f;
    /** 上层毛玻璃面板背景的高斯模糊半径（dp）。 */
    private static final float DEPTH_GLASS_BLUR_DP = 18f;
    /** 下层（一级）页面在动画期间的最大压暗强度（0~1）。 */
    private static final float UNDERLAY_DIM = 0.24f;
    private static java.lang.ref.WeakReference<View> underlayRef;
    /** 动画令牌：被手势 / 新动画打断后，挂起的 post 不再启动旧动画。 */
    private static final java.util.WeakHashMap<View, Object> depthTokens =
            new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<View, android.animation.ValueAnimator> depthAnims =
            new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<View, DepthOutline> depthOutlines =
            new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<View, DepthGlassView> depthGlasses =
            new java.util.WeakHashMap<>();
    /** 圆角随进度变化的面板 outline（半径由 applyDepth 写入）。 */
    private static final class DepthOutline extends android.view.ViewOutlineProvider {
        final float[] radius = new float[1];
        @Override public void getOutline(View v, android.graphics.Outline o) {
            int w = v.getWidth(), h = v.getHeight();
            if (w <= 0 || h <= 0) { o.setEmpty(); return; }
            float r = Math.max(0f, Math.min(radius[0], Math.min(w, h) / 2f));
            o.setRoundRect(0, 0, w, h, r);
        }
    }
    /**
     * 上层页面动画期间的“毛玻璃背景”（类似弹窗组件）：
     * 采样下一级页面画成低分辨率快照，再以 RenderEffect 做高斯模糊，
     * 并按屏幕坐标对齐绘制（不随页面位移而错位）。
     */
    private static final class DepthGlassView extends View {
        private final android.graphics.Bitmap buf;
        private final android.graphics.Paint paint =
                new android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG);
        private final android.graphics.Rect dst = new android.graphics.Rect();
        DepthGlassView(final android.content.Context c, final View source) {
            super(c);
            int w = source.getWidth(), h = source.getHeight();
            if (w <= 0 || h <= 0) {
                w = getResources().getDisplayMetrics().widthPixels;
                h = getResources().getDisplayMetrics().heightPixels;
            }
            final int sc = 4;
            int bw = Math.max(1, w / sc), bh = Math.max(1, h / sc);
            buf = android.graphics.Bitmap.createBitmap(
                    bw, bh, android.graphics.Bitmap.Config.ARGB_8888);
            android.graphics.Canvas cc = new android.graphics.Canvas(buf);
            cc.scale(1f / sc, 1f / sc);
            try { source.draw(cc); } catch (Throwable ignored) {}
            cc.setBitmap(null);
            setWillNotDraw(false);
            setClickable(false);
            setFocusable(false);
            if (android.os.Build.VERSION.SDK_INT >= 31) {
                float r = dp(c, DEPTH_GLASS_BLUR_DP);
                try {
                    setRenderEffect(android.graphics.RenderEffect.createBlurEffect(
                            r, r, android.graphics.Shader.TileMode.CLAMP));
                } catch (Throwable ignored) {}
            }
        }
        void dispose() {
            try {
                if (buf != null && !buf.isRecycled()) buf.recycle();
            } catch (Throwable ignored) {}
        }
        @Override protected void onDraw(android.graphics.Canvas cv) {
            if (buf == null || buf.isRecycled()) return;
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            float tx = 0f, ty = 0f;
            android.view.ViewParent vp = getParent();
            if (vp instanceof View) {
                tx = ((View) vp).getTranslationX();
                ty = ((View) vp).getTranslationY();
            }
            cv.save();
            cv.translate(-tx, -ty);
            dst.set(0, 0, w, h);
            cv.drawBitmap(buf, null, dst, paint);
            cv.restore();
            if ((GLASS_TINT >>> 24) != 0) cv.drawColor(GLASS_TINT);
        }
    }
    /** 屏幕物理圆角半径（px）；API 31+ 从 WindowInsets 读取，低版本回退 24dp。 */
    private static float screenCornerRadius(final View v) {
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            try {
                android.view.WindowInsets wi = v.getRootWindowInsets();
                if (wi != null) {
                    android.view.RoundedCorner rc = wi.getRoundedCorner(
                            android.view.RoundedCorner.POSITION_TOP_LEFT);
                    if (rc != null) return Math.max(0f, rc.getRadius());
                }
            } catch (Throwable ignored) {}
        }
        return dp(v.getContext(), 24f);
    }
    /**
     * 登记位于上层二级页面下方的页面（如首页根视图），
     * 作为动画期间毛玻璃背景（类似弹窗玻璃）的采样源；底层页面不再缩放，仅在动画期间压暗。
     * 通常在底层 Activity 的 onResume 调用（同时复位它的变换）；传 null 清除登记。
     */
    public static void setUnderlay(final View v) {
        java.lang.ref.WeakReference<View> prev = underlayRef;
        View oldView = (prev == null) ? null : prev.get();
        if (oldView != null && oldView != v) resetUnderlay(oldView);
        if (v == null) {
            underlayRef = null;
            return;
        }
        underlayRef = new java.lang.ref.WeakReference<>(v);
        resetUnderlay(v);
    }
    private static void resetUnderlay(final View v) {
        v.setScaleX(1f);
        v.setScaleY(1f);
        v.setTranslationX(0f);
        clearDepthEffect(v);
        DepthOutline out = depthOutlines.get(v);
        if (out != null) out.radius[0] = 0f;
        if (v.getClipToOutline()) v.setClipToOutline(false);
    }
    private static void clearDepthEffect(final View v) {
        if (v == null || android.os.Build.VERSION.SDK_INT < 31) return;
        try { v.setRenderEffect(null); } catch (Throwable ignored) {}
    }
    private static View underlay() {
        java.lang.ref.WeakReference<View> r = underlayRef;
        View v = (r == null) ? null : r.get();
        if (v == null) return null;
        if (!v.isAttachedToWindow() || v.getWindowToken() == null) return null;
        return v;
    }
    /**
     * 按滑动进度 p 设置景深：p = 0 表示上层页面完全覆盖，p = 1 表示上层页面已滑到右侧之外。
     * 上层页面：满高水平滑动（不缩放），动画期间在内容下方叠一层采样下层页面的毛玻璃背景，
     * 随进度淡出为实心背景；圆角取屏幕物理圆角，并靠 elevation 投影在下层页面上体现景深。
     * 下层（一级）页面：保持满屏不缩放，按进度压暗（1 - q）以体现景深，随上层滑出恢复亮度。
     */
    private static void applyDepth(final View page, final float p) {
        float q = Math.max(0f, Math.min(1f, p));
        if (page == null) return;
        final android.content.Context c = page.getContext();
        page.setTranslationX(animWidth(page) * q);
        page.setAlpha(1f);
        DepthOutline out = depthOutlines.get(page);
        if (out == null) {
            out = new DepthOutline();
            depthOutlines.put(page, out);
            page.setOutlineProvider(out);
        }
        out.radius[0] = screenCornerRadius(page);
        boolean clip = q > 0.001f;
        if (page.getClipToOutline() != clip) page.setClipToOutline(clip);
        if (clip) page.invalidateOutline();
        float elev = dp(c, DEPTH_ELEVATION_DP) * q;
        if (page.getElevation() != elev) page.setElevation(elev);
        // 毛玻璃面板背景：仅动画过程中存在，停稳后移除
        DepthGlassView glass = depthGlasses.get(page);
        if (q > 0.001f) {
            if (glass == null && android.os.Build.VERSION.SDK_INT >= 31
                    && page instanceof ViewGroup) {
                View u = underlay();
                if (u != null) {
                    try {
                        glass = new DepthGlassView(c, u);
                        ViewGroup vg = (ViewGroup) page;
                        ViewGroup.LayoutParams glp =
                                (vg instanceof android.widget.FrameLayout)
                                ? new android.widget.FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT)
                                : new ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT);
                        vg.addView(glass, 0, glp);
                        depthGlasses.put(page, glass);
                    } catch (Throwable t) {
                        glass = null;
                    }
                }
            }
            if (glass != null) {
                glass.setAlpha(q);
                glass.invalidate();
            }
        } else if (glass != null) {
            depthGlasses.remove(page);
            android.view.ViewParent gp = glass.getParent();
            if (gp instanceof ViewGroup) ((ViewGroup) gp).removeView(glass);
            glass.dispose();
        }
        // 下层（一级）页面压暗：上层滑出时逐渐恢复亮度，体现景深
        View u = underlay();
        if (u != null && u != page && android.os.Build.VERSION.SDK_INT >= 31) {
            float strength = 1f - q;
            try {
                if (strength < 0.01f) {
                    u.setRenderEffect(null);
                } else {
                    android.graphics.ColorMatrix cm = new android.graphics.ColorMatrix();
                    float dim = 1f - UNDERLAY_DIM * strength;
                    cm.setScale(dim, dim, dim, 1f);
                    u.setRenderEffect(android.graphics.RenderEffect.createColorFilterEffect(
                            new android.graphics.ColorMatrixColorFilter(cm)));
                }
            } catch (Throwable ignored) {}
        }
    }
    private static void cancelDepth(final View page) {
        if (page == null) return;
        depthTokens.remove(page);
        page.animate().cancel();
        android.animation.ValueAnimator a = depthAnims.remove(page);
        if (a != null) a.cancel();
    }
    /** 统一用 ValueAnimator 驱动进度 p，同步上层页面与下层页面的景深变换。 */
    private static void animateDepth(final View page, final float fromP, final float toP,
                                     final long dur,
                                     final android.view.animation.Interpolator ip,
                                     final Runnable end) {
        cancelDepth(page);
        if (page == null) {
            if (end != null) end.run();
            return;
        }
        android.animation.ValueAnimator a = android.animation.ValueAnimator.ofFloat(fromP, toP);
        a.setDuration(Math.max(1L, dur));
        if (ip != null) a.setInterpolator(ip);
        final boolean[] cancelled = {false};
        a.addUpdateListener(an -> applyDepth(page, (Float) an.getAnimatedValue()));
        a.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationCancel(android.animation.Animator an) {
                cancelled[0] = true;
            }
            @Override public void onAnimationEnd(android.animation.Animator an) {
                depthAnims.remove(page);
                if (!cancelled[0] && end != null) end.run();
            }
        });
        depthAnims.put(page, a);
        a.start();
    }
    /**
     * 二级页面进入动画：从右侧滑入并带景深（上层页面满高滑动，动画期间叠采样下层的毛玻璃面板，
     * 圆角取屏幕圆角 + 投影阴影，下层页面压暗），与返回滑出方向对称（从哪里来回哪里去）。
     * 可打断：若页面正处于滑出 / 滑入中途，则从当前进度继续补完进入动画。
     */
    public static void slideIn(final View page) {
        if (page == null) return;
        cancelDepth(page);
        page.setAlpha(1f);
        page.setScaleX(1f);
        page.setScaleY(1f);
        final int w = animWidth(page);
        float cur = Math.max(0f, Math.min(1f, page.getTranslationX() / w));
        if (cur <= 0.001f) cur = 1f; // 静止 / 新页面：从屏幕右侧入场
        final float from = cur;
        final long dur = Math.max(120L, Math.round(280f * from));
        final Object token = new Object();
        depthTokens.put(page, token);
        applyDepth(page, from);
        page.post(() -> {
            if (depthTokens.get(page) == token) {
                animateDepth(page, from, 0f, dur, slideEaseOut(), null);
            }
        });
    }
    /** 二级页面退出动画：向右滑出并带景深，动画结束后执行 end。 */
    public static void slideOut(final View page, final Runnable end) {
        if (page == null) {
            if (end != null) end.run();
            return;
        }
        final int w = animWidth(page);
        float cur = Math.max(0f, Math.min(1f, page.getTranslationX() / w));
        animateDepth(page, cur, 1f,
                Math.max(120L, Math.round(240f * (1f - cur))),
                slideEaseIn(), end);
    }
    /**
     * 默认预测返回过渡：左边缘手势 1:1 跟手向右滑，右边缘手势按 smoothstep 缓动向右滑；
     * 可打断：手势开始时从页面当前进度继续（不跳回起点），取消时平滑回位，
     * 完成时补完剩余滑出动画后再触发返回回调（不是瞬间消失）。
     */
    private static BackAnim viewBackAnim(final View v) {
        return new BackAnim() {
            /** BackEvent.EDGE_LEFT=0，EDGE_RIGHT=1。 */
            private int edge = 0;
            private float touchX = -1f;
            /** 手势开始时的页面进度（可打断：从当前停顿处继续）。 */
            private float startP = 0f;
            @Override public void onBackStarted(int swipeEdge) {
                edge = swipeEdge;
                onBackStarted();
            }
            @Override public void onBackProgressed(float progress, int swipeEdge) {
                edge = swipeEdge;
                onBackProgressed(progress);
            }
            @Override public void onBackProgressed(float progress, int swipeEdge, float tx) {
                edge = swipeEdge;
                touchX = tx;
                onBackProgressed(progress);
            }
            @Override public void onBackStarted() {
                cancelDepth(v);
                v.setAlpha(1f);
                startP = Math.max(0f, Math.min(1f, v.getTranslationX() / animWidth(v)));
                applyDepth(v, startP);
            }
            @Override public void onBackProgressed(float progress) {
                float p = Math.max(0f, Math.min(1f, progress));
                int w = animWidth(v);
                float target;
                if (edge == 0 && touchX >= 0f) {
                    // 左边缘手势：页面 1:1 跟随手指（位移以手势开始点为基准）
                    target = Math.max(0f, Math.min(w, startP * w + touchX));
                } else {
                    // 右边缘手势或触摸坐标不可用：smoothstep 缓动
                    float e = p * p * (3f - 2f * p);
                    target = w * (startP + (1f - startP) * e);
                }
                applyDepth(v, target / w);
            }
            @Override public void onBackCancelled() {
                float cur = Math.max(0f, Math.min(1f, v.getTranslationX() / animWidth(v)));
                animateDepth(v, cur, 0f, 220, slideEaseOut(), null);
            }
            @Override public void onBackInvoked() {
                // 旧入口：没有回调可延迟，直接走默认完成动画（无后续动作）
                finishSlide(null);
            }
            @Override public void onBackInvoked(final Runnable invoke) {
                finishSlide(invoke);
            }
            private void finishSlide(final Runnable invoke) {
                final int w = animWidth(v);
                float cur = Math.max(0f, Math.min(w, v.getTranslationX())) / w;
                long dur = Math.max(120L, Math.round(220f * (1f - cur)));
                animateDepth(v, cur, 1f, dur, slideEaseIn(), () -> {
                    if (invoke != null) invoke.run();
                    v.post(() -> {
                        android.app.Activity a = findActivity(v.getContext());
                        if (a != null && (a.isFinishing() || a.isDestroyed())) return;
                        if (!v.isAttachedToWindow()) return;
                        float p = Math.max(0f, Math.min(1f, v.getTranslationX() / animWidth(v)));
                        animateDepth(v, p, 0f, 200, slideEaseOut(), null);
                    });
                });
            }
        };
    }
    /**
     * 带预测返回（Predictive Back）支持的 Activity 基类（不依赖 AndroidX）。
     * API 33+ 通过 OnBackInvokedDispatcher 接管系统返回，API 34+ 接收手势进度并对内容做
     * 水平跟手滑动过渡；API &lt; 33 走 onBackPressed()。
     * 需在 AndroidManifest 的 application 上设置 android:enableOnBackInvokedCallback="true"。
     */
    public static class BackActivity extends android.app.Activity {
        private static final class BackEntry {
            final OnClick cb;
            final BackAnim anim;
            BackEntry(OnClick cb, BackAnim anim) {
                this.cb = cb;
                this.anim = anim;
            }
        }
        private final java.util.ArrayList<BackEntry> backStack = new java.util.ArrayList<>();
        private Object dispatcherCallback;
        private boolean dispatcherRegistered;

        /** 注册返回回调（后注册者优先），返回句柄用于注销。 */
        public BackHandle registerBack(final OnClick cb, final BackAnim anim) {
            final BackEntry entry = new BackEntry(cb, anim);
            backStack.add(entry);
            ensureDispatcher();
            final boolean[] done = {false};
            return () -> {
                if (done[0]) return;
                done[0] = true;
                backStack.remove(entry);
                if (backStack.isEmpty()) releaseDispatcher();
            };
        }
        /** 注册返回回调（后注册者优先）。 */
        public BackHandle registerBack(final OnClick cb) {
            return registerBack(cb, null);
        }
        private BackEntry topEntry() {
            return backStack.isEmpty() ? null : backStack.get(backStack.size() - 1);
        }
        private void ensureDispatcher() {
            if (dispatcherRegistered || android.os.Build.VERSION.SDK_INT < 33) return;
            try {
                android.window.OnBackInvokedDispatcher d =
                        getWindow().getOnBackInvokedDispatcher();
                if (d == null) return;
                if (android.os.Build.VERSION.SDK_INT >= 34) {
                    final android.window.OnBackAnimationCallback cb =
                            new android.window.OnBackAnimationCallback() {
                                @Override public void onBackStarted(android.window.BackEvent e) {
                                    BackEntry en = topEntry();
                                    if (en != null && en.anim != null) {
                                        en.anim.onBackStarted(e.getSwipeEdge());
                                    }
                                }
                                @Override public void onBackProgressed(android.window.BackEvent e) {
                                    BackEntry en = topEntry();
                                    if (en != null && en.anim != null) {
                                        en.anim.onBackProgressed(e.getProgress(), e.getSwipeEdge(), e.getTouchX());
                                    }
                                }
                                @Override public void onBackCancelled() {
                                    BackEntry en = topEntry();
                                    if (en != null && en.anim != null) en.anim.onBackCancelled();
                                }
                                @Override public void onBackInvoked() { dispatchBack(); }
                            };
                    d.registerOnBackInvokedCallback(
                            android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, cb);
                    dispatcherCallback = cb;
                } else {
                    final android.window.OnBackInvokedCallback cb =
                            new android.window.OnBackInvokedCallback() {
                                @Override public void onBackInvoked() { dispatchBack(); }
                            };
                    d.registerOnBackInvokedCallback(
                            android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, cb);
                    dispatcherCallback = cb;
                }
                dispatcherRegistered = true;
            } catch (Throwable t) {
                reportError("SoftUi", "BackActivity ensureDispatcher failed", t);
            }
        }
        private void releaseDispatcher() {
            if (!dispatcherRegistered) return;
            try {
                if (android.os.Build.VERSION.SDK_INT >= 33) {
                    Object cbObj = dispatcherCallback;
                    if (cbObj instanceof android.window.OnBackInvokedCallback) {
                        android.window.OnBackInvokedDispatcher d =
                                getWindow().getOnBackInvokedDispatcher();
                        if (d != null) {
                            d.unregisterOnBackInvokedCallback(
                                    (android.window.OnBackInvokedCallback) cbObj);
                        }
                    }
                }
            } catch (Throwable ignored) {}
            dispatcherRegistered = false;
            dispatcherCallback = null;
        }
        @SuppressWarnings("deprecation")
        private void dispatchBack() {
            BackEntry en = topEntry();
            if (en != null) {
                if (en.anim != null) {
                    en.anim.onBackInvoked(() -> { if (en.cb != null) en.cb.onClick(); });
                } else if (en.cb != null) {
                    en.cb.onClick();
                }
                return;
            }
            super.onBackPressed();
        }
        @Override @SuppressWarnings("deprecation")
        public void onBackPressed() {
            BackEntry en = topEntry();
            if (en != null) {
                if (en.anim != null) {
                    en.anim.onBackInvoked(() -> { if (en.cb != null) en.cb.onClick(); });
                } else if (en.cb != null) {
                    en.cb.onClick();
                }
            } else {
                super.onBackPressed();
            }
        }
        @Override protected void onDestroy() {
            releaseDispatcher();
            backStack.clear();
            super.onDestroy();
        }
    }
    /** 顶栏返回按钮（自绘「‹」、带按压态与无障碍文案）。 */
    @SuppressLint("ViewConstructor")
    public static class BackButton extends View {
        private final Paint bp = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Path path = new android.graphics.Path();
        private final OnClick cb;
        private boolean pressed = false;
        public BackButton(Context c, String desc, OnClick cb) {
            super(c);
            this.cb = cb;
            setClickable(true);
            setFocusable(true);
            setContentDescription(desc == null || desc.length() == 0 ? "返回" : desc);
        }
        @Override protected void onMeasure(int w, int h) {
            setMeasuredDimension(resolveSize(dp(getContext(), 44f), w),
                    resolveSize(dp(getContext(), 44f), h));
        }
        @Override protected void onDraw(Canvas cv) {
            final float w = getWidth(), h = getHeight();
            final float cx = w / 2f, cy = h / 2f;
            if (pressed) {
                bp.setStyle(Paint.Style.FILL);
                bp.setColor(PRESS_FILL);
                cv.drawCircle(cx, cy, dp(getContext(), 18f), bp);
            }
            final float arm = dp(getContext(), 8.5f);
            final float dx = dp(getContext(), 5.5f);
            bp.setStyle(Paint.Style.STROKE);
            bp.setStrokeWidth(dp(getContext(), 2.4f));
            bp.setStrokeCap(Paint.Cap.ROUND);
            bp.setStrokeJoin(Paint.Join.ROUND);
            bp.setColor(isEnabled() ? TEXT_PRIMARY : TEXT_SECONDARY);
            path.reset();
            path.moveTo(cx + dx / 2f, cy - arm);
            path.lineTo(cx - dx / 2f, cy);
            path.lineTo(cx + dx / 2f, cy + arm);
            cv.drawPath(path, bp);
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            if (!isEnabled()) return false;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    pressed = true;
                    invalidate();
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    boolean in = e.getX() >= 0 && e.getX() <= getWidth()
                            && e.getY() >= 0 && e.getY() <= getHeight();
                    if (in != pressed) {
                        pressed = in;
                        invalidate();
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP: {
                    boolean in = e.getX() >= 0 && e.getX() <= getWidth()
                            && e.getY() >= 0 && e.getY() <= getHeight();
                    pressed = false;
                    invalidate();
                    if (in) performClick();
                    return true;
                }
                case MotionEvent.ACTION_CANCEL:
                    pressed = false;
                    invalidate();
                    return true;
            }
            return true;
        }
        @Override public boolean performClick() {
            super.performClick();
            if (cb != null) cb.onClick();
            return true;
        }
    }
    /** 顶栏返回按钮（默认无障碍文案「返回」）。 */
    public static BackButton backButton(Context c, OnClick cb) {
        return new BackButton(c, "返回", cb);
    }
    /** 顶栏返回按钮（自定义无障碍文案）。 */
    public static BackButton backButton(Context c, String contentDescription, OnClick cb) {
        return new BackButton(c, contentDescription, cb);
    }
    public static android.widget.FrameLayout headerF(Context c, String title, final View sample) {
        return headerF(c, title, sample, statusBarH(c), null);
    }
    public static android.widget.FrameLayout headerF(Context c, String title, final View sample,
                                                     int padTop) {
        return headerF(c, title, sample, padTop, null);
    }
    /**
     * 顶栏（毛玻璃标题栏）。{@code left} 可传 {@link #backButton(Context, OnClick)} 等左侧控件
     * （按 44x44dp 放置在左下角，标题自动右移避让）；传 null 与旧行为一致。
     */
    public static android.widget.FrameLayout headerF(Context c, String title, final View sample,
                                                     int padTop, final View left) {
        final android.widget.FrameLayout bar = new android.widget.FrameLayout(c);
        bar.setClickable(false);
        bar.setFocusable(false);
        bar.setWillNotDraw(false);
        bar.setBackgroundColor(0x00000000);
        final android.widget.FrameLayout inner = new android.widget.FrameLayout(c);
        inner.setPadding(0, padTop, 0, 0);
        bar.addView(inner, new android.widget.FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        if (left != null) {
            android.widget.FrameLayout.LayoutParams blp =
                    new android.widget.FrameLayout.LayoutParams(dp(c, 44f), dp(c, 44f));
            blp.gravity = Gravity.BOTTOM | Gravity.START;
            blp.leftMargin = dp(c, SIDE - 12f);
            blp.bottomMargin = dp(c, 4f);
            inner.addView(left, blp);
        }
        TextView t = text(c, title, TITLE_SIZE, TEXT_PRIMARY);
        android.widget.FrameLayout.LayoutParams tlp =
                new android.widget.FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.gravity = Gravity.BOTTOM | Gravity.START;
        tlp.leftMargin = dp(c, left != null ? SIDE + 24f : SIDE);
        tlp.bottomMargin = dp(c, 10);
        inner.addView(t, tlp);
        t.setTag("softui:title");
        if (HEADER_LINE_H > 0f) {
            View line = new View(c);
            line.setBackgroundColor(HEADER_LINE_COLOR);
            android.widget.FrameLayout.LayoutParams llp =
                    new android.widget.FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, dp(c, HEADER_LINE_H));
            llp.gravity = Gravity.BOTTOM;
            bar.addView(line, llp);
        }
        bar.post(() -> {
            try {
                blurBehind(bar, sample, HEADER_BLUR, true);
                bar.setBackgroundColor(0x00000000);
                SoftUi.diag("header.post: 毛玻璃（壁纸+内容）"
                        + " bar=" + bar.getWidth() + "x" + bar.getHeight()
                        + " children=" + bar.getChildCount());
            } catch (Throwable t2) {
                SoftUi.diag("header.post 失败: " + t2);
            }
        });
        return bar;
    }
    public static View scrollingScreen(Context c, String title) {
        return scrollingScreen(c, title, (android.graphics.Bitmap) null, (View) null);
    }
    public static View scrollingScreen(Context c, String title,
                                       android.graphics.Bitmap bg) {
        return scrollingScreen(c, title, bg, (View) null);
    }
    /** 带顶栏返回按钮的页面壳（无壁纸背景）。 */
    public static View scrollingScreen(Context c, String title, OnClick onBack) {
        return scrollingScreen(c, title, null, backButton(c, onBack));
    }
    /** 带顶栏返回按钮的页面壳（可选壁纸背景）。 */
    public static View scrollingScreen(Context c, String title,
                                       android.graphics.Bitmap bg, OnClick onBack) {
        return scrollingScreen(c, title, bg, backButton(c, onBack));
    }
    private static View scrollingScreen(Context c, String title,
                                        final android.graphics.Bitmap bg, final View left) {
        final android.widget.FrameLayout shell = new android.widget.FrameLayout(c);
        shell.setBackgroundColor(CANVAS);
        if (bg != null && !bg.isRecycled()) {
            BackdropView backdrop = new BackdropView(c);
            backdrop.setBitmap(bg);
            shell.addView(backdrop, new android.widget.FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
        }
        final int sbh = statusBarH(c);
        final LinearLayout content = new LinearLayout(c);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(c, SIDE), sbh + dp(c, HEADER_H) + dp(c, HEADER_GAP),
                dp(c, SIDE), dp(c, SIDE));
        content.setClipToPadding(true);
        final android.widget.ScrollView sc = new android.widget.ScrollView(c);
        sc.setVerticalScrollBarEnabled(false);
        sc.setFillViewport(false);
        sc.setClickable(true);
        sc.setFocusable(true);
        sc.addView(content, new android.widget.ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        shell.addView(sc, new android.widget.FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        final int basePadBottom = dp(c, SIDE);
        sc.setOnApplyWindowInsetsListener((v2, insets) -> {
            int ime = 0;
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                try { ime = insets.getInsets(android.view.WindowInsets.Type.ime()).bottom; } catch (Throwable ignored) {}
            }

            int extra = 0;
            try {
                Object ex = content.getTag(EXTRA_PAD_TAG);
                if (ex instanceof Integer) extra = (Integer) ex;
            } catch (Throwable ignored) {}
            content.setPadding(content.getPaddingLeft(), content.getPaddingTop(),
                    content.getPaddingRight(), basePadBottom + extra + ime);
            return insets;
        });
        sc.post(() -> { try { sc.requestApplyInsets(); } catch (Throwable ignored) {} });
        final android.widget.FrameLayout bar = headerF(c, title, sc, sbh, left);
        android.widget.FrameLayout.LayoutParams blp =
                new android.widget.FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        sbh + dp(c, HEADER_H));
        blp.gravity = Gravity.TOP;
        shell.addView(bar, blp);
        if (GLASS_CONTROLS) {
            content.getViewTreeObserver().addOnGlobalLayoutListener(
                    new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
                        @Override public void onGlobalLayout() {
                            if (!GLASS_CONTROLS) return;
                            try { glassAll(content); } catch (Throwable ignored) {}
                        }
                    });
        }
        SoftUi.diag("scrollingScreen 构建: HEADER_H(dp)=" + HEADER_H
                + " statusBar(px)=" + sbh
                + " padTop(px)=" + (sbh + dp(c, HEADER_H) + dp(c, HEADER_GAP))
                + " headerH(px)=" + (sbh + dp(c, HEADER_H))
                + " gap(px)=" + dp(c, HEADER_GAP));
        return shell;
    }
    public static LinearLayout contentOf(View scrollingScreen) {
        if (scrollingScreen instanceof android.view.ViewGroup) {
            android.view.ViewGroup shell = (android.view.ViewGroup) scrollingScreen;
            for (int i = 0; i < shell.getChildCount(); i++) {
                View ch = shell.getChildAt(i);
                if (ch instanceof android.widget.ScrollView) {
                    android.widget.ScrollView sc = (android.widget.ScrollView) ch;
                    if (sc.getChildCount() > 0
                            && sc.getChildAt(0) instanceof LinearLayout) {
                        return (LinearLayout) sc.getChildAt(0);
                    }
                }
            }
        }
        return null;
    }
    public interface OnTab { void onTab(int index); }
    @SuppressLint("ViewConstructor")
    public static class TabBar extends android.widget.FrameLayout {
        private final TextView[] labels;
        private final android.widget.FrameLayout inner;
        private int index;
        public TabBar(Context c, String[] items, final OnTab cb) {
            super(c);
            inner = new android.widget.FrameLayout(c);
            addView(inner, new LayoutParams(LayoutParams.MATCH_PARENT,
                    LayoutParams.MATCH_PARENT));
            LinearLayout row = new LinearLayout(c);
            row.setOrientation(LinearLayout.HORIZONTAL);
            inner.addView(row, new LayoutParams(LayoutParams.MATCH_PARENT,
                    LayoutParams.MATCH_PARENT));
            int n = (items == null) ? 0 : items.length;
            labels = new TextView[n];
            for (int i = 0; i < n; i++) {
                final int idx = i;
                TextView t = text(c, items[i], TAB_SIZE, TEXT_SECONDARY);
                t.setGravity(Gravity.CENTER);
                t.setOnClickListener(v -> {
                    select(idx);
                    if (cb != null) cb.onTab(idx);
                });
                row.addView(t, new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.MATCH_PARENT, 1f));
                labels[i] = t;
            }
            if (n > 0) applySelection();
        }
        public void setBottomInset(int px) {
            inner.setPadding(0, 0, 0, Math.max(0, px));
        }
        public void select(int i) {
            if (labels.length == 0) return;
            index = Math.max(0, Math.min(labels.length - 1, i));
            applySelection();
        }
        private void applySelection() {
            for (int i = 0; i < labels.length; i++) {
                labels[i].setTextColor(i == index ? TAB_SEL : TEXT_SECONDARY);
            }
        }
    }
    public static void attachFooter(View shell, TabBar bar, float heightDp) {
        if (!(shell instanceof android.widget.FrameLayout) || bar == null) return;
        android.widget.FrameLayout fl = (android.widget.FrameLayout) shell;
        Context c = bar.getContext();
        int nav = navBarH(c);
        bar.setBottomInset(nav);
        if (HEADER_LINE_H > 0f) {
            View line = new View(c);
            line.setBackgroundColor(HEADER_LINE_COLOR);
            android.widget.FrameLayout.LayoutParams llp =
                    new android.widget.FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, dp(c, HEADER_LINE_H));
            llp.gravity = Gravity.TOP;
            bar.addView(line, llp);
        }
        int h = dp(c, heightDp) + nav;
        fl.addView(bar, new android.widget.FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, h, Gravity.BOTTOM));
        final LinearLayout content = contentOf(shell);
        if (content != null) {

            content.setTag(EXTRA_PAD_TAG, h);
            content.setPadding(content.getPaddingLeft(), content.getPaddingTop(),
                    content.getPaddingRight(), h + dp(c, SIDE));
            android.widget.ScrollView sc0 = scrollerOf(shell);
            if (sc0 != null) sc0.post(() -> { try { sc0.requestApplyInsets(); } catch (Throwable ignored) {} });
        }
        android.widget.ScrollView sc = scrollerOf(shell);
        if (sc != null) blurBehind(bar, sc, HEADER_BLUR, true);
    }
    public static android.widget.ScrollView scrollerOf(View shell) {
        return scrollerOf(shell, 0);
    }
    private static android.widget.ScrollView scrollerOf(View shell, int depth) {
        if (depth > 8 || !(shell instanceof ViewGroup)) return null;
        ViewGroup g = (ViewGroup) shell;
        for (int i = 0; i < g.getChildCount(); i++) {
            View ch = g.getChildAt(i);
            if (ch instanceof android.widget.ScrollView) {
                return (android.widget.ScrollView) ch;
            }
        }
        for (int i = 0; i < g.getChildCount(); i++) {
            View ch = g.getChildAt(i);
            android.widget.ScrollView r = scrollerOf(ch, depth + 1);
            if (r != null) return r;
        }
        return null;
    }
    public static void scrollToTop(View shell) {
        android.widget.ScrollView sc = scrollerOf(shell);
        if (sc != null) sc.scrollTo(0, 0);
    }

    public static int scrollY(View shell) {
        android.widget.ScrollView sc = scrollerOf(shell);
        return sc != null ? sc.getScrollY() : 0;
    }

    public static void scrollToY(View shell, int y) {
        android.widget.ScrollView sc = scrollerOf(shell);
        if (sc != null) sc.scrollTo(0, Math.max(0, y));
    }
    public static void setTitle(View root, String title) {
        if (root == null || title == null) return;
        View t = root.findViewWithTag("softui:title");
        if (t instanceof TextView) ((TextView) t).setText(title);
    }
    public static void refreshGlass() {
        GlassSync.refresh();
    }
    private static int blend(int c1, int c2, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int a = (int) (Color.alpha(c1) + (Color.alpha(c2) - Color.alpha(c1)) * t);
        int r = (int) (Color.red(c1) + (Color.red(c2) - Color.red(c1)) * t);
        int g = (int) (Color.green(c1) + (Color.green(c2) - Color.green(c1)) * t);
        int b = (int) (Color.blue(c1) + (Color.blue(c2) - Color.blue(c1)) * t);
        return Color.argb(a, r, g, b);
    }
}
