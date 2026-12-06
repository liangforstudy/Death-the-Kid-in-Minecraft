package com.liangforstudy.deaththekid.client;

import com.liangforstudy.deaththekid.DeathTheKid;
import com.liangforstudy.deaththekid.data.KidCapabilities;
import com.liangforstudy.deaththekid.data.KidData;
import com.liangforstudy.deaththekid.data.MeisterMode;
import com.liangforstudy.deaththekid.network.ModNetwork;
import com.liangforstudy.deaththekid.network.ToggleMeisterModePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Key handling (docs/spec.md, Phase C1). Runs at the start of the client tick, before vanilla
 * handles its own keys, so in Meister Mode the hotbar keys 1-5 are taken for skills and never
 * change the selected slot.
 */
@Mod.EventBusSubscriber(modid = DeathTheKid.MOD_ID, value = Dist.CLIENT)
public final class ClientInputEvents {

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        while (ModKeys.MEISTER_MODE.consumeClick()) {
            ModNetwork.sendToServer(new ToggleMeisterModePacket());
        }
        // Liz and Patty (Phase D), the Registry (Phase G) and Cinematic Mode (Phase J) come later.
        while (ModKeys.TRANSFORM.consumeClick()) notAvailableYet(player);
        while (ModKeys.REGISTRY.consumeClick()) notAvailableYet(player);
        while (ModKeys.CINEMATIC.consumeClick()) notAvailableYet(player);

        boolean meisterMode = isMeisterMode(player);
        for (int i = 0; i < MeisterMode.SKILL_SLOTS; i++) {
            int skillSlot = MeisterMode.skillSlotForHotbarKey(meisterMode, i);
            if (skillSlot == 0) continue;
            while (mc.options.keyHotbarSlots[i].consumeClick()) {
                // Casting arrives with the skill framework (Phase C3).
                player.displayClientMessage(Component.translatable("message.deaththekid.skill.not_available", skillSlot), true);
            }
        }
    }

    @SubscribeEvent
    public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen == null && mc.player != null && MeisterMode.blocksHotbarScroll(isMeisterMode(mc.player))) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        MeisterCamera.reset();
    }

    private static boolean isMeisterMode(LocalPlayer player) {
        return KidCapabilities.get(player).map(KidData::isMeisterMode).orElse(false);
    }

    private static void notAvailableYet(LocalPlayer player) {
        player.displayClientMessage(Component.translatable("message.deaththekid.not_available"), true);
    }

    private ClientInputEvents() {}
}
