package com.liangforstudy.deaththekid.client;

import com.liangforstudy.deaththekid.DeathTheKid;
import com.liangforstudy.deaththekid.input.KeybindDefaults;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** The four rebindable keys (docs/spec.md, Phase C1), built from {@link KeybindDefaults}. */
@Mod.EventBusSubscriber(modid = DeathTheKid.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModKeys {
    public static final KeyMapping TRANSFORM = create(KeybindDefaults.TRANSFORM);
    public static final KeyMapping MEISTER_MODE = create(KeybindDefaults.MEISTER_MODE);
    public static final KeyMapping REGISTRY = create(KeybindDefaults.REGISTRY);
    public static final KeyMapping CINEMATIC = create(KeybindDefaults.CINEMATIC);

    private static KeyMapping create(KeybindDefaults.Key key) {
        return new KeyMapping(key.translationKey(), KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM, key.defaultKey(), KeybindDefaults.CATEGORY);
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(TRANSFORM);
        event.register(MEISTER_MODE);
        event.register(REGISTRY);
        event.register(CINEMATIC);
    }

    private ModKeys() {}
}
