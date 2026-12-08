package com.liangforstudy.deaththekid.client;

import com.liangforstudy.deaththekid.input.KeybindDefaults;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

import java.util.List;

/**
 * The four rebindable keys (docs/spec.md, Phase C1), built from {@link KeybindDefaults}. The
 * loader registers {@link #ALL} and marks them in-game only (Forge: KeyConflictContext.IN_GAME).
 */
public final class ModKeys {
    public static final KeyMapping TRANSFORM = create(KeybindDefaults.TRANSFORM);
    public static final KeyMapping MEISTER_MODE = create(KeybindDefaults.MEISTER_MODE);
    public static final KeyMapping REGISTRY = create(KeybindDefaults.REGISTRY);
    public static final KeyMapping CINEMATIC = create(KeybindDefaults.CINEMATIC);

    public static final List<KeyMapping> ALL = List.of(TRANSFORM, MEISTER_MODE, REGISTRY, CINEMATIC);

    private static KeyMapping create(KeybindDefaults.Key key) {
        return new KeyMapping(key.translationKey(), InputConstants.Type.KEYSYM, key.defaultKey(), KeybindDefaults.CATEGORY);
    }

    private ModKeys() {}
}
