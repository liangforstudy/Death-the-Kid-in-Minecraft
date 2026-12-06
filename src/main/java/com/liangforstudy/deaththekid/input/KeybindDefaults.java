package com.liangforstudy.deaththekid.input;

import java.util.List;

/**
 * The mod's keybinds and their default keys (docs/spec.md, Phase C1). Plain data so it can be
 * unit-tested without a game window; {@code client.ModKeys} turns these into key mappings.
 * Key codes are GLFW codes, which equal the ASCII code of the upper-case letter.
 */
public final class KeybindDefaults {
    public static final String CATEGORY = "key.categories.deaththekid";

    public record Key(String id, int defaultKey) {
        public String translationKey() {
            return "key.deaththekid." + id;
        }
    }

    public static final Key TRANSFORM = new Key("transform", 'R');
    public static final Key MEISTER_MODE = new Key("meister_mode", 'V');
    public static final Key REGISTRY = new Key("registry", 'J');
    public static final Key CINEMATIC = new Key("cinematic", 'K');

    public static final List<Key> ALL = List.of(TRANSFORM, MEISTER_MODE, REGISTRY, CINEMATIC);

    private KeybindDefaults() {}
}
