/*
 * SoftUi example
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.example.softuidemo;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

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

        // 2) 页面壳：毛玻璃顶栏 + 返回按钮（点击返回调用 finish()）
        View page = SoftUi.scrollingScreen(this, "SoftUi 示例", this::finish);
        LinearLayout root = SoftUi.contentOf(page);
        if (root == null) return;

        // 3) 分组标题
        root.addView(SoftUi.group(this, "基础组件"));

        // 4) 开关行
        root.addView(SoftUi.toggle(this, "启用示例功能", true, value -> {
            // 开关变化回调
        }));

        // 5) 开关 + 折叠子项
        View[] pair = SoftUi.toggleWithDependents(this, "高级选项", true, value -> {},
                SoftUi.toggle(this, "子选项", false, null));
        root.addView(pair[0]);   // 开关行
        root.addView(pair[1]);   // 子项容器（自动折叠/展开）

        // 6) 卡片 + 滑块
        SoftUi.Slider slider = new SoftUi.Slider(this, 0.5f, 0f, 1f);
        slider.setOnChange(v -> {});
        SoftUi.Row sliderRow = new SoftUi.Row(this, "强度", slider, false);
        root.addView(SoftUi.card(this, sliderRow));

        // 7) 分段选择器
        View seg = SoftUi.segmentRow(this, "模式",
                new String[]{"省电", "均衡", "性能"}, 1, index -> {});
        root.addView(seg);

        // 8) 通用按钮：主按钮 / 次按钮 / 文字按钮
        root.addView(SoftUi.button(this, "主按钮", () -> SoftUi.toast(this, "点击了主按钮")));
        root.addView(SoftUi.button(this, "次按钮", SoftUi.BUTTON_SECONDARY,
                () -> SoftUi.toast(this, "点击了次按钮")));
        root.addView(SoftUi.button(this, "文字按钮", SoftUi.BUTTON_PLAIN, () -> {}));

        // 9) 横向进度条（0..1）
        SoftUi.ProgressView progress = SoftUi.progress(this, 0.6f);
        root.addView(progress);

        // 10) 分割线
        root.addView(SoftUi.divider(this));

        // 11) 单选 / 多选对话框
        root.addView(SoftUi.link(this, "单选对话框示例", () ->
                SoftUi.singleChoiceDialog(page, "选择模式",
                        new String[]{"省电", "均衡", "性能"}, 1,
                        index -> SoftUi.toast(this, "选择了 " + index))));
        root.addView(SoftUi.link(this, "多选对话框示例", () ->
                SoftUi.multiChoiceDialog(page, "选择项目",
                        new String[]{"项目 A", "项目 B", "项目 C"},
                        new boolean[]{true, false, true},
                        checked -> SoftUi.toast(this, "已选 " + checked.length + " 项"))));

        // 12) 空状态占位
        root.addView(SoftUi.emptyState(this, "暂无内容", "这里可以放空状态说明"));

        setContentView(page);
    }
}