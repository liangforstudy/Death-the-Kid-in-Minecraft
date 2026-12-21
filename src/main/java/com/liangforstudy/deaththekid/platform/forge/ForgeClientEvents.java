package com.liangforstudy.deaththekid.platform.forge;

import com.liangforstudy.deaththekid.DeathTheKid;
import com.liangforstudy.deaththekid.client.ClientInput;
import com.liangforstudy.deaththekid.client.ModKeys;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Forge client game-bus events, passed on to {@link ClientInput}. */
@Mod.EventBusSubscriber(modid = DeathTheKid.MOD_ID, value = Dist.CLIENT)
public final class ForgeClientEvents {

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.START) ClientInput.onClientTickStart();
    }

    @SubscribeEvent
    public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        if (ClientInput.shouldBlockScroll()) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onClick(InputEvent.InteractionKeyMappingTriggered event) {
        if ((event.isAttack() || event.isUseItem()) && ClientInput.shouldBlockClicks()) {
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientInput.onLoggingOut();
    }

    /** Forge client mod-bus events. */
    @Mod.EventBusSubscriber(modid = DeathTheKid.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModBus {

        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            for (KeyMapping key : ModKeys.ALL) {
                key.setKeyConflictContext(KeyConflictContext.IN_GAME);
                event.register(key);
            }
        }

        private ModBus() {}
    }

    private ForgeClientEvents() {}
}
