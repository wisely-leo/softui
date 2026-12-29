/*
 * SoftUi - Android UI component library
 * Copyright (C)2026 wisely-leo
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import static io.github.wiselyleo.softui.SoftUi.*;

/**
 * 数字网格（答题卡 / 题号跳转通用）：按行排列 1..count 的数字格子。
 *
 * <p>三种状态：当前项（强调色实心）、已选（强调色浅底描边）、未选（灰色浅底）。
 * 点击某项时回调 {@link IntCb}（不自动关闭任何面板，由调用方决定）。</p>
 */
@SuppressLint("ViewConstructor")
public class NumberGrid extends LinearLayout {
    public static final int DEFAULT_COLUMNS = 5;
    public static final float DEFAULT_CELL_HEIGHT_DP = 42f;

    private final int count;
    private final int columns;

    public NumberGrid(Context c, int count, int current, boolean[] marked, IntCb onPick) {
        this(c, count, current, marked, DEFAULT_COLUMNS, DEFAULT_CELL_HEIGHT_DP, onPick);
    }

    public NumberGrid(Context c, int count, int current, boolean[] marked,
                      int columns, float cellHeightDp, IntCb onPick) {
        super(c);
        setOrientation(VERTICAL);
        this.count = Math.max(0, count);
        this.columns = Math.max(1, columns);
        float cellH = cellHeightDp > 0f ? cellHeightDp : DEFAULT_CELL_HEIGHT_DP;
        build(c, current, marked, onPick, cellH);
    }

    public int getCount() {
        return count;
    }

    public int getColumns() {
        return columns;
    }

    private static boolean markedAt(boolean[] marked, int pos) {
        return marked != null && pos >= 0 && pos < marked.length && marked[pos];
    }

    private void build(Context c, int current, boolean[] marked,
                       IntCb onPick, float cellHeightDp) {
        int gap = dp(c, 3f);
        int cellH = dp(c, cellHeightDp);
        int textColorCurrent = 0xFFFFFFFF;

        for (int start = 0; start < count; start += columns) {
            LinearLayout line = new LinearLayout(c);
            line.setOrientation(HORIZONTAL);
            for (int j = 0; j < columns; j++) {
                final int pos = start + j;
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, cellH, 1f);
                clp.setMargins(gap, gap, gap, gap);
                if (pos >= count) {
                    line.addView(new View(c), clp);
                    continue;
                }
                boolean cur = pos == current;
                boolean selected = markedAt(marked, pos);
                int color = cur ? textColorCurrent
                        : (selected ? ACCENT : TEXT_SECONDARY);
                TextView cell = text(c, String.valueOf(pos + 1), 15f, color);
                cell.setGravity(Gravity.CENTER);
                cell.setTypeface(cell.getTypeface(), Typeface.BOLD);
                if (cur) {
                    cell.setBackground(roundRect(ACCENT, 11f, c));
                } else if (selected) {
                    cell.setBackground(roundRect(
                            blend(CARD_FILL, ACCENT, 0.16f),
                            11f, ACCENT, 1f, c));
                } else {
                    cell.setBackground(roundRect(INPUT_FILL, 11f, c));
                }
                cell.setClickable(true);
                cell.setFocusable(true);
                if (onPick != null) {
                    cell.setOnClickListener(v -> onPick.run(pos));
                }
                line.addView(cell, clp);
            }
            addView(line, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }
    }
}