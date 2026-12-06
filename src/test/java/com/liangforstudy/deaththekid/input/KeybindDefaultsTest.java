package com.liangforstudy.deaththekid.input;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** The four keybinds from docs/spec.md, Phase C1. */
class KeybindDefaultsTest {

    // GLFW key codes (org.lwjgl.glfw.GLFW.GLFW_KEY_R etc.)
    private static final int KEY_R = 82, KEY_V = 86, KEY_J = 74, KEY_K = 75;

    @Test
    void defaultKeys() {
        assertEquals(KEY_R, KeybindDefaults.TRANSFORM.defaultKey());
        assertEquals(KEY_V, KeybindDefaults.MEISTER_MODE.defaultKey());
        assertEquals(KEY_J, KeybindDefaults.REGISTRY.defaultKey());
        assertEquals(KEY_K, KeybindDefaults.CINEMATIC.defaultKey());
    }

    @Test
    void idsCategoryAndTranslationKeys() {
        assertEquals("key.categories.deaththekid", KeybindDefaults.CATEGORY);
        assertEquals(List.of("key.deaththekid.transform", "key.deaththekid.meister_mode",
                        "key.deaththekid.registry", "key.deaththekid.cinematic"),
                KeybindDefaults.ALL.stream().map(KeybindDefaults.Key::translationKey).toList());
    }

    @Test
    void noTwoKeysShareADefault() {
        var defaults = new HashSet<Integer>();
        for (var key : KeybindDefaults.ALL) assertTrue(defaults.add(key.defaultKey()), key.id());
    }
}
