package com.liangforstudy.deaththekid.registry;

/** Registers all game objects. The loader entry point calls this after installing {@code Platform}. */
public final class ModRegistries {

    public static void init() {
        ModItems.init();
        ModSounds.init();
        ModCreativeTabs.init();
    }

    private ModRegistries() {}
}
