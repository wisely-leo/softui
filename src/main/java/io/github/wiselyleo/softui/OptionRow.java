/*
 * SoftUi - Android UI component library
 * Copyright (C)2026 wisely-leo
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.StateListDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import static io.github.wiselyleo.softui.SoftUi.*;

/**
 * 可选项行（单选 / 多选 / 判断通用）：左侧标记（字母、符号等）胶囊 + 右侧选项文本。
 *
 * <p>支持未选 / 选中 / 揭晓正确 / 揭晓选错四种视觉状态，并带按压反馈。
 * 通过 {@link #setMode(boolean, boolean, boolean)} 切换状态；揭晓后可由调用方
 * {@code setEnabled(false)} 禁止再次点击。</p>
 */
@SuppressLint("ViewConstructor")
public class OptionRow extends LinearLayout {
    private final TextView markerView;
    private final TextView textView;
    private boolean selected;
    private boolean revealed;
    private boolean correctOption;

    /**
     * @param c      上下文
     * @param marker 左侧胶囊标记（如 "A" / "B" / "√"）
     * @param text   选项文本
     * @param cb     点击回调（可为 null）
     */
    public OptionRow(Context c, String marker, String text, final OnClick cb) {
        super(c);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        setPadding(dp(c, 12f), dp(c, 12f),
                dp(c, 14f), dp(c, 12f));
        setMinimumHeight(dp(c, 52f));
        setFocusable(true);

        markerView = new TextView(c);
        markerView.setText(marker == null ? "" : marker);
        markerView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        markerView.setTypeface(markerView.getTypeface(), Typeface.BOLD);
        markerView.setGravity(Gravity.CENTER);
        markerView.setIncludeFontPadding(false);
        addView(markerView, new LinearLayout.LayoutParams(
                dp(c, 26f), dp(c, 26f)));

        textView = new TextView(c);
        textView.setText(text == null ? "" : text);
        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        textView.setTextColor(TEXT_PRIMARY);
        textView.setLineSpacing(dp(c, 3f), 1f);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = dp(c, 12f);
        addView(textView, tlp);

        if (cb != null) setOnClickListener(v -> cb.onClick());
        applyVisual();
    }

    public boolean isSelected() {
        return selected;
    }

    public boolean isRevealed() {
        return revealed;
    }

    /**
     * 设置显示状态。
     *
     * @param selected      是否处于选中态
     * @param revealed      是否已揭晓答案（为 true 时正确项显示绿色，选错的项显示红色）
     * @param correctOption 该选项是否为正确答案（仅 revealed=true 时生效）
     */
    public void setMode(boolean selected, boolean revealed, boolean correctOption) {
        this.selected = selected;
        this.revealed = revealed;
        this.correctOption = correctOption;
        applyVisual();
    }

    private void applyVisual() {
        Context c = getContext();
        int neutralFill = blend(CARD_FILL, DARK ? 0xFFFFFFFF : 0xFF000000,
                DARK ? 0.10f : 0.06f);
        int accentTint = blend(CARD_FILL, ACCENT, 0.16f);

        int fill;
        int strokeColor = 0;
        float strokeW = 0f;
        int markerFill;
        int markerColor;
        int textColor = TEXT_PRIMARY;
        final float radius = 16f;

        if (!revealed) {
            if (selected) {
                fill = blend(CARD_FILL, ACCENT, 0.14f);
                strokeColor = ACCENT;
                strokeW = 1.5f;
                markerFill = ACCENT;
                markerColor = 0xFFFFFFFF;
            } else {
                fill = neutralFill;
                markerFill = accentTint;
                markerColor = ACCENT;
            }
        } else if (correctOption) {
            fill = blend(CARD_FILL, SUCCESS, selected ? 0.18f : 0.08f);
            strokeColor = SUCCESS;
            strokeW = selected ? 1.5f : 1.2f;
            markerFill = SUCCESS;
            markerColor = 0xFFFFFFFF;
        } else if (selected) {
            fill = blend(CARD_FILL, DESTRUCTIVE, 0.15f);
            strokeColor = DESTRUCTIVE;
            strokeW = 1.5f;
            markerFill = DESTRUCTIVE;
            markerColor = 0xFFFFFFFF;
        } else {
            fill = neutralFill;
            markerFill = accentTint;
            markerColor = ACCENT;
        }

        markerView.setBackground(roundRect(markerFill, 13f, c));
        markerView.setTextColor(markerColor);
        textView.setTextColor(textColor);

        if (isEnabled()) {
            int press = blend(fill, DARK ? 0xFFFFFFFF : 0xFF000000,
                    DARK ? 0.10f : 0.07f);
            StateListDrawable sl = new StateListDrawable();
            sl.addState(new int[]{android.R.attr.state_pressed},
                    roundRect(press, radius, strokeColor, strokeW, c));
            sl.addState(new int[]{android.R.attr.state_focused},
                    roundRect(press, radius, strokeColor, strokeW, c));
            sl.addState(new int[]{},
                    roundRect(fill, radius, strokeColor, strokeW, c));
            setBackground(sl);
        } else {
            setBackground(roundRect(fill, radius, strokeColor, strokeW, c));
        }
    }
}
