/*
 * SoftUi - Android UI component library
 * Copyright (C)2026 wisely-leo
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui.settings;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import io.github.wiselyleo.softui.SoftUi;
import io.github.wiselyleo.softui.Card;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 设置页渲染器：把一组 {@link SettingItem} 声明按 SoftUi 的卡片/分组样式渲染成页面，
 * 并自动绑定到 {@link SettingsStore} 的读写。
 *
 * <p>特性：</p>
 * <ul>
 *   <li>按 {@link SettingItem#group} 自动分组成卡片，并在组前插入分组标题</li>
 *   <li>按 {@link SettingItem#dependsOn(String, boolean)} 自动显示/隐藏（带折叠动画）</li>
 *   <li>开关 / 滑块 / 分段 / 文本改动实时写入 {@link SettingsStore} 并触发回调</li>
 *   <li>{@link #refresh()} 可从 store 重新同步界面（配合“恢复默认”等操作）</li>
 * </ul>
 *
 * <p>线程模型：仅主线程使用。页面由宿主自行挂载，例如 {@code setContentView(page.build())}。</p>
 *
 * <pre>{@code
 * SettingsStore store = new SettingsStore(this, "my_settings");
 * View page = SettingsPage.builder(this, "设置", store)
 *         .add(SettingItem.toggle("enable", "启用", true).group("通用"))
 *         .add(SettingItem.slider("level", "强度", 50f, 0f, 100f, 1f, "%").group("通用"))
 *         .build();
 * setContentView(page);
 * }</pre>
 */
public final class SettingsPage {

    /** 页面内某项的值被修改时回调（在写入 store 之后触发）。 */
    public interface Listener {
        void onChanged(String key);
    }

    /** 依赖项绑定：holder 的可见性取决于某个布尔 key 的当前值是否等于 expected。 */
    private static final class Dependency {
        final View holder;
        final boolean expected;

        Dependency(View holder, boolean expected) {
            this.holder = holder;
            this.expected = expected;
        }
    }

    private final Context context;
    private final String title;
    private final SettingsStore store;
    private final List<SettingItem> items = new ArrayList<>();
    private final List<Listener> listeners = new ArrayList<>();
    private final Map<String, View> itemViews = new LinkedHashMap<>();
    private final Map<String, List<Dependency>> dependencies = new LinkedHashMap<>();
    private View root;
    /** 可选：顶栏返回按钮回调。 */
    private SoftUi.OnClick backCallback;
    /** 是否把系统返回 / 预测返回手势也绑定到 backCallback（默认 true）。 */
    private boolean systemBack = true;
    /** refresh() 期间置 true：忽略控件回调写回与监听通知。 */
    private boolean refreshing = false;

    private SettingsPage(Context context, String title, SettingsStore store) {
        if (context == null) throw new IllegalArgumentException("context == null");
        if (store == null) throw new IllegalArgumentException("store == null");
        this.context = context;
        this.title = title == null ? "" : title;
        this.store = store;
    }

    /** 创建构建器。 */
    public static Builder builder(Context context, String title, SettingsStore store) {
        return new Builder(new SettingsPage(context, title, store));
    }

    /** 快捷方式：按给定设置项渲染并返回页面根视图。 */
    public static View render(Context context, String title, SettingsStore store,
                              SettingItem... items) {
        Builder b = builder(context, title, store);
        if (items != null) {
            for (SettingItem it : items) b.add(it);
        }
        return b.build();
    }

    /** 链式构建器。 */
    public static final class Builder {
        private final SettingsPage page;

        private Builder(SettingsPage page) {
            this.page = page;
        }

        /** 追加一条设置项。 */
        public Builder add(SettingItem item) {
            if (item != null) page.items.add(item);
            return this;
        }

        /** 批量追加设置项。 */
        public Builder addAll(SettingItem... items) {
            if (items != null) {
                for (SettingItem it : items) add(it);
            }
            return this;
        }

        /** 批量追加设置项（列表）。 */
        public Builder addAll(List<SettingItem> items) {
            if (items != null) {
                for (SettingItem it : items) add(it);
            }
            return this;
        }

        /** 监听页面内任意设置项的修改。 */
        public Builder listener(Listener listener) {
            if (listener != null) page.listeners.add(listener);
            return this;
        }

        /**
         * 可选：在顶栏左侧显示返回按钮，点击时回调（例如 finish()）。
         * 同时默认把系统返回 / 预测返回手势（Android 13+）也绑定到该回调；可用
         * {@link #systemBack(boolean)} 关闭。
         */
        public Builder back(SoftUi.OnClick onBack) {
            page.backCallback = onBack;
            return this;
        }

        /** 是否把系统返回 / 预测返回手势绑定到 {@link #back(SoftUi.OnClick)} 的回调（默认 true）。 */
        public Builder systemBack(boolean enabled) {
            page.systemBack = enabled;
            return this;
        }

        /** 构建并返回页面根视图。 */
        public View build() {
            return page.build();
        }

        /** 构建页面并返回可复用的 {@link SettingsPage} 实例（如需后续调用 {@link #refresh()}）。 */
        public SettingsPage buildPage() {
            page.build();
            return page;
        }
    }

    /**
     * 构建并返回页面根视图（{@link SoftUi#scrollingScreen} 结构）。重复调用会重建页面。
     */
    public View build() {
        store.register(items.toArray(new SettingItem[0]));
        itemViews.clear();
        dependencies.clear();
        refreshing = false;

        final View shell = backCallback != null
                ? SoftUi.scrollingScreen(context, title, backCallback)
                : SoftUi.scrollingScreen(context, title);
        if (backCallback != null && systemBack) {
            // 系统返回 / 预测返回手势与顶栏返回按钮保持同一行为；detach 时自动注销
            SoftUi.bindBack(shell, backCallback);
        }
        final LinearLayout content = SoftUi.contentOf(shell);
        root = shell;
        if (content == null) return shell;

        final List<View> cardChildren = new ArrayList<>();
        String currentGroup = null;
        for (SettingItem item : items) {
            final String group = item.group == null ? "" : item.group;
            if (currentGroup == null || !currentGroup.equals(group)) {
                flushCard(content, cardChildren);
                if (group.length() > 0) {
                    SoftUi.stack(content, SoftUi.group(context, group));
                }
                currentGroup = group;
            }
            final View itemView = buildItem(item);
            if (itemView == null) continue;

            if (item.dependsOnKey != null && item.dependsOnKey.length() > 0) {
                final FrameLayout holder = new FrameLayout(context);
                holder.addView(itemView, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT));
                List<Dependency> list = dependencies.get(item.dependsOnKey);
                if (list == null) {
                    list = new ArrayList<>();
                    dependencies.put(item.dependsOnKey, list);
                }
                list.add(new Dependency(holder, item.dependsOnValue));
                cardChildren.add(holder);
            } else {
                cardChildren.add(itemView);
            }
        }
        flushCard(content, cardChildren);
        evaluateDependencies(false);
        return shell;
    }

    private void flushCard(LinearLayout content, List<View> children) {
        if (children.isEmpty()) return;
        Card card = SoftUi.card(context, children.toArray(new View[0]));
        SoftUi.stack(content, card);
        children.clear();
    }

    private View buildItem(final SettingItem item) {
        final String key = item.key;
        switch (item.type) {
            case TOGGLE: {
                final boolean value = store.getBool(key, item.toggleDefault);
                View row = SoftUi.toggle(context, item.title, value, checked -> {
                    if (refreshing) return;
                    store.setBool(key, checked);
                    evaluateDependencies(true);
                    notifyListeners(key);
                });
                itemViews.put(key, row);
                return row;
            }
            case SLIDER: {
                final float value = store.getFloat(key, item.sliderDefault);
                View row = SoftUi.slider(context, item.title, value,
                        item.sliderMin, item.sliderMax, item.sliderUnit, item.sliderStep,
                        v -> {
                            if (refreshing) return;
                            store.setFloat(key, v);
                            notifyListeners(key);
                        });
                itemViews.put(key, row);
                return row;
            }
            case SEGMENT: {
                final int value = store.getInt(key, item.segmentDefault);
                View row = SoftUi.segmentRow(context, item.title, item.segmentLabels, value,
                        index -> {
                            if (refreshing) return;
                            store.setInt(key, index);
                            notifyListeners(key);
                        });
                itemViews.put(key, row);
                return row;
            }
            case TEXT: {
                final String value = store.getString(key, item.textDefault);
                View row = SoftUi.input(context, item.title, item.textHint, value, text -> {
                    if (refreshing) return;
                    store.setString(key, text);
                    notifyListeners(key);
                });
                itemViews.put(key, row);
                return row;
            }
            case ACTION:
            default: {
                View row = SoftUi.action(context, item.title, null, () -> {
                    if (item.action != null) item.action.run();
                });
                if (item.hasKey()) itemViews.put(key, row);
                return row;
            }
        }
    }

    /** 重新计算依赖项的可见性；{@code animate} 为 true 时带折叠过渡动画。 */
    private void evaluateDependencies(boolean animate) {
        for (Map.Entry<String, List<Dependency>> entry : dependencies.entrySet()) {
            final boolean actual = dependencyValue(entry.getKey());
            for (Dependency dep : entry.getValue()) {
                SoftUi.applyFold(dep.holder, actual == dep.expected, animate);
            }
        }
    }

    /** 依赖 key 的当前值；若该项在本页声明过，则用其声明的默认值兜底。 */
    private boolean dependencyValue(String key) {
        for (SettingItem it : items) {
            if (key.equals(it.key) && it.type == SettingItem.Type.TOGGLE) {
                return store.getBool(key, it.toggleDefault);
            }
        }
        return store.getBool(key, false);
    }

    /**
     * 从 store 重新读取所有设置项并刷新已绑定控件的显示值，同时重算依赖项可见性。
     *
     * <p>刷新期间不会触发 {@link Listener}，也不会把中间状态写回 store。</p>
     */
    public void refresh() {
        refreshing = true;
        try {
            for (SettingItem item : items) {
                View row = item.hasKey() ? itemViews.get(item.key) : null;
                if (row == null) continue;
                switch (item.type) {
                    case TOGGLE:
                        SoftUi.setToggleChecked(row,
                                store.getBool(item.key, item.toggleDefault), false);
                        break;
                    case SLIDER:
                        SoftUi.setRowValue(row, store.getFloat(item.key, item.sliderDefault));
                        break;
                    case SEGMENT:
                        SoftUi.setSegmentSelected(row,
                                store.getInt(item.key, item.segmentDefault));
                        break;
                    case TEXT: {
                        android.widget.EditText et = SoftUi.findEditText(row);
                        if (et != null) {
                            String current = et.getText() == null ? "" : et.getText().toString();
                            String value = store.getString(item.key, item.textDefault);
                            if (!current.equals(value)) et.setText(value);
                        }
                        break;
                    }
                    case ACTION:
                    default:
                        break;
                }
            }
            evaluateDependencies(false);
        } finally {
            refreshing = false;
        }
    }

    /** 已构建的页面根视图；未构建时为 null。 */
    public View root() {
        return root;
    }

    /** 某个 key 对应的设置行视图；未构建或不存在时为 null。 */
    public View viewOf(String key) {
        return key == null ? null : itemViews.get(key);
    }

    /** 页面使用的持久化封装。 */
    public SettingsStore store() {
        return store;
    }

    private void notifyListeners(String key) {
        if (listeners.isEmpty()) return;
        for (Listener l : listeners) {
            try {
                l.onChanged(key);
            } catch (Throwable ignored) {
                // 单个监听者异常不应影响其他监听者
            }
        }
    }
}