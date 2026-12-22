/*
 * SoftUi demo app
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui.demo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import io.github.wiselyleo.softui.SoftUi;

/**
 * 演示 App 首页：入口列表（组件示例 / 设置页业务层示例）。
 */
public class MainActivity extends SoftUi.BackActivity {
    private View page;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SoftUi.initTheme(this);
        SoftUi.edgeToEdge(this);

        page = SoftUi.scrollingScreen(this, "SoftUi 组件库");
        LinearLayout root = SoftUi.contentOf(page);
        if (root == null) return;

        root.addView(SoftUi.group(this, "示例"));
        root.addView(SoftUi.card(this,
                SoftUi.actionArrowBlock(this, "组件示例",
                        "开关、滑块、按钮、进度条、输入框、对话框、预测返回…",
                        this::openComponents),
                SoftUi.actionArrowBlock(this, "设置页业务层示例",
                        "声明式 SettingItem + SettingsStore 自动持久化",
                        this::openSettings)));

        root.addView(SoftUi.group(this, "说明"));
        root.addView(SoftUi.card(this,
                SoftUi.infoBlock(this, "SoftUi",
                        "零依赖单文件 Android UI 组件库；本 Demo 演示全部公开组件"),
                SoftUi.info(this, "版本", "v1.3.4")));

        setContentView(page);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 登记首页为底层页面：二级页面滑入/滑出/预测返回时首页做景深视差（同时复位）
        SoftUi.setUnderlay(page);
    }

    private void openComponents() {
        startActivity(new Intent(this, SoftUiDemoActivity.class));
    }

    private void openSettings() {
        startActivity(new Intent(this, SettingsDemoActivity.class));
    }
}