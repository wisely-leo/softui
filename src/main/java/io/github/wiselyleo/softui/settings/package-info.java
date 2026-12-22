/*
 * SoftUi - Android UI component library
 * Copyright (C)2026 wisely-leo
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/**
 * SoftUi 设置页业务层：声明式设置项（{@link io.github.wiselyleo.softui.settings.SettingItem}）、
 * 持久化封装（{@link io.github.wiselyleo.softui.settings.SettingsStore}）、页面渲染器
 * （{@link io.github.wiselyleo.softui.settings.SettingsPage}）与检查更新
 * （{@link io.github.wiselyleo.softui.settings.UpdateChecker}）。
 *
 * <p>这一层不依赖任何具体 App：键名、默认值、分组与依赖关系都由调用方声明，
 * 可直接作为其他项目的设置页基础；主题模式、版本信息、更新检查等业务逻辑
 * 沿用原 ColorOS_Blur_Enhance 设置页的实现。</p>
 */
package io.github.wiselyleo.softui.settings;
