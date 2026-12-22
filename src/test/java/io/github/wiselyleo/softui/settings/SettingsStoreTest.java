/*
 * SoftUi - Android UI component library
 * Copyright (C)2026 wisely-leo
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package io.github.wiselyleo.softui.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** {@link SettingsStore} 的内存模式（纯 JVM）测试。 */
public class SettingsStoreTest {

    @Test
    public void unsetItemsFallBackToDeclaredDefaults() {
        SettingsStore store = new SettingsStore();
        SettingItem toggle = SettingItem.toggle("t", "T", true);
        SettingItem slider = SettingItem.slider("s", "S", 12.5f, 0f, 100f);
        SettingItem segment = SettingItem.segment("g", "G", 2, "a", "b", "c");
        SettingItem text = SettingItem.text("x", "X", "def", "hint");

        assertEquals(Boolean.TRUE, store.get(toggle));
        assertEquals(12.5f, (Float) store.get(slider), 0f);
        assertEquals(Integer.valueOf(2), store.get(segment));
        assertEquals("def", store.get(text));
        assertFalse(store.contains("t"));
    }

    @Test
    public void typedReadWriteRoundTrip() {
        SettingsStore store = new SettingsStore();
        store.setBool("b", true);
        store.setFloat("f", 3.5f);
        store.setInt("i", 7);
        store.setString("s", "hello");

        assertTrue(store.getBool("b", false));
        assertEquals(3.5f, store.getFloat("f", 0f), 0f);
        assertEquals(7, store.getInt("i", 0));
        assertEquals("hello", store.getString("s", ""));
        assertTrue(store.contains("f"));
        assertFalse(store.contains("missing"));
        assertEquals("fallback", store.getString("missing", "fallback"));
    }

    @Test
    public void itemTypedWriteAndRead() {
        SettingsStore store = new SettingsStore();
        SettingItem toggle = SettingItem.toggle("t", "T", true);
        SettingItem slider = SettingItem.slider("s", "S", 10f, 0f, 100f);
        SettingItem segment = SettingItem.segment("g", "G", 0, "a", "b");
        SettingItem text = SettingItem.text("x", "X", "", "hint");

        store.set(toggle, false);
        store.set(slider, 42f);
        store.set(segment, 1);
        store.set(text, "abc");

        assertEquals(Boolean.FALSE, store.get(toggle));
        assertEquals(42f, (Float) store.get(slider), 0f);
        assertEquals(Integer.valueOf(1), store.get(segment));
        assertEquals("abc", store.get(text));
    }

    @Test
    public void wrongValueTypeIsIgnored() {
        SettingsStore store = new SettingsStore();
        SettingItem toggle = SettingItem.toggle("t", "T", true);
        SettingItem slider = SettingItem.slider("s", "S", 10f, 0f, 100f);

        store.set(toggle, "not-a-boolean");
        store.set(slider, "not-a-number");

        assertFalse(store.contains("t"));
        assertFalse(store.contains("s"));
        assertEquals(Boolean.TRUE, store.get(toggle));
    }

    @Test
    public void actionItemHasNoStoredValue() {
        SettingsStore store = new SettingsStore();
        SettingItem action = SettingItem.action("reset", "恢复默认", () -> {});

        assertNull(store.get(action));
        assertNull(store.defaultValueOf(action));
        store.set(action, "anything");
        store.reset(action);
        assertFalse(store.contains("reset"));
        assertEquals(Boolean.TRUE, store.isDefault(action));
    }

    @Test
    public void changeListenersAreNotifiedAndRemovable() {
        SettingsStore store = new SettingsStore();
        List<String> keys = new ArrayList<>();
        SettingsStore.OnChange listener = keys::add;
        store.addOnChange(listener);

        store.setBool("a", true);
        store.setString("b", "x");
        assertEquals(Arrays.asList("a", "b"), keys);

        store.removeOnChange(listener);
        store.setBool("a", false);
        assertEquals(Arrays.asList("a", "b"), keys);
    }

    @Test
    public void listenerExceptionDoesNotBreakOthers() {
        SettingsStore store = new SettingsStore();
        store.addOnChange(key -> { throw new RuntimeException("boom"); });
        List<String> keys = new ArrayList<>();
        store.addOnChange(keys::add);

        store.setInt("k", 1);
        assertEquals(Arrays.asList("k"), keys);
    }

    @Test
    public void duplicateListenerIsIgnored() {
        SettingsStore store = new SettingsStore();
        List<String> keys = new ArrayList<>();
        SettingsStore.OnChange listener = keys::add;
        store.addOnChange(listener);
        store.addOnChange(listener);

        store.setBool("k", true);
        assertEquals(1, keys.size());
    }

    @Test
    public void isDefaultAndReset() {
        SettingsStore store = new SettingsStore();
        SettingItem toggle = SettingItem.toggle("t", "T", true);
        store.register(toggle);

        assertTrue(store.isDefault(toggle));
        store.setBool("t", false);
        assertFalse(store.isDefault(toggle));

        store.reset(toggle);
        assertTrue(store.isDefault(toggle));
        assertEquals(Boolean.TRUE, store.get(toggle));
    }

    @Test
    public void floatDefaultComparisonIsTolerant() {
        SettingsStore store = new SettingsStore();
        SettingItem slider = SettingItem.slider("s", "S", 50f, 0f, 100f);
        store.setFloat("s", 50.00001f);
        assertTrue(store.isDefault(slider));
    }

    @Test
    public void resetAllRestoresRegisteredItemsOnly() {
        SettingsStore store = new SettingsStore();
        SettingItem t = SettingItem.toggle("t", "T", true);
        SettingItem s = SettingItem.slider("s", "S", 10f, 0f, 100f);
        store.register(t, s);

        store.setBool("t", false);
        store.setFloat("s", 90f);
        store.setString("unregistered", "keep");

        store.resetAll();

        assertEquals(Boolean.TRUE, store.get(t));
        assertEquals(10f, store.getFloat("s", 0f), 0f);
        assertEquals("keep", store.getString("unregistered", ""));
    }

    @Test
    public void registerCollection() {
        SettingsStore store = new SettingsStore();
        store.register(Arrays.asList(SettingItem.toggle("t", "T", false),
                SettingItem.text("x", "X", "d", "")));
        store.setBool("t", true);
        store.setString("x", "changed");
        store.resetAll();
        assertEquals(Boolean.FALSE, store.getBool("t", true));
        assertEquals("d", store.getString("x", ""));
    }

    @Test
    public void removeFallsBackToDefault() {
        SettingsStore store = new SettingsStore();
        SettingItem toggle = SettingItem.toggle("t", "T", true);
        store.setBool("t", false);
        assertTrue(store.contains("t"));

        store.remove("t");
        assertFalse(store.contains("t"));
        assertEquals(Boolean.TRUE, store.get(toggle));
    }

    @Test
    public void clearWipesValuesAndNotifiesRegisteredKeys() {
        SettingsStore store = new SettingsStore();
        store.register(SettingItem.toggle("t", "T", true));
        List<String> keys = new ArrayList<>();
        store.addOnChange(keys::add);

        store.setBool("t", false);
        store.setBool("other", true);
        keys.clear();

        store.clear();

        assertFalse(store.contains("t"));
        assertFalse(store.contains("other"));
        assertEquals(Arrays.asList("t"), keys);
    }

    @Test
    public void themeModeDefaultsToSystem() {
        SettingsStore store = new SettingsStore();
        assertEquals(SettingsStore.THEME_SYSTEM, store.getThemeMode());
    }

    @Test
    public void setThemeModePersistsAndNotifies() {
        SettingsStore store = new SettingsStore();
        List<String> keys = new ArrayList<>();
        store.addOnChange(keys::add);
        store.setThemeMode(SettingsStore.THEME_DARK);
        assertEquals(SettingsStore.THEME_DARK, store.getThemeMode());
        assertEquals(Arrays.asList(SettingsStore.KEY_THEME_MODE), keys);
    }

    @Test
    public void setThemeModeFallsBackToSystemForInvalidValue() {
        SettingsStore store = new SettingsStore();
        store.setThemeMode(SettingsStore.THEME_LIGHT);
        store.setThemeMode(99);
        assertEquals(SettingsStore.THEME_SYSTEM, store.getThemeMode());
    }
}