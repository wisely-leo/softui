/*
 * SoftUi example
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.example.softuidemo;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import io.github.wiselyleo.softui.SoftUi;

/**
 * 最小示例：展示 SoftUi 的常用组件。
 * 把本文件拷进你的工程（改一下 package），在 AndroidManifest 注册后即可运行。
 */
public class SoftUiDemoActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1) 主题：跟随系统深浅色。也可传 SoftUi.initTheme(this, 1) 浅色 / (this, 2) 深色
        SoftUi.initTheme(this);

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(SoftUi.CANVAS);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int side = SoftUi.dp(this, SoftUi.SIDE);
        root.setPadding(side, side, side, side);
        sv.addView(root);

        // 2) 分组标题
        root.addView(SoftUi.group(this, "基础组件"));

        // 3) 开关行
        View toggleRow = SoftUi.toggle(this, "启用示例功能", true, value -> {
            // 开关变化回调
        });
        root.addView(toggleRow);

        // 4) 开关 + 折叠子项
        View[] pair = SoftUi.toggleWithDependents(this, "高级选项", true, value -> {},
                SoftUi.toggle(this, "子选项", false, null));
        root.addView(pair[0]);   // 开关行
        root.addView(pair[1]);   // 子项容器（自动折叠/展开）

        // 5) 卡片 + 滑块
        SoftUi.Slider slider = new SoftUi.Slider(this, 0.5f, 0f, 1f);
        slider.setOnChange(v -> {});
        SoftUi.Row sliderRow = new SoftUi.Row(this, "强度", slider, false);
        root.addView(SoftUi.card(this, sliderRow));

        // 6) 分段选择器
        View seg = SoftUi.segmentRow(this, "模式",
                new String[]{"省电", "均衡", "性能"}, 1, index -> {});
        root.addView(seg);

        setContentView(sv);
    }
}
