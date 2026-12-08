package com.liangforstudy.deaththekid.client;

import com.liangforstudy.deaththekid.data.KidData;
import com.liangforstudy.deaththekid.data.MeisterMode;
import com.liangforstudy.deaththekid.network.CastSkillPacket;
import com.liangforstudy.deaththekid.network.ToggleMeisterModePacket;
import com.liangforstudy.deaththekid.platform.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

/**
 * Key handling (docs/spec.md, Phase C1). {@link #onClientTickStart} runs at the start of the
 * client tick, before vanilla handles its own keys, so in Meister Mode the hotbar keys 1-5 are
 * taken for skills and never change the selected slot. The loader's client hooks call these.
 */
public final class ClientInput {

    public static void onClientTickStart() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        // Count down locally between syncs; a paused single-player world stands still.
        if (!mc.isPaused()) Platform.kidData(player).ifPresent(KidData::tickCooldowns);

        while (ModKeys.MEISTER_MODE.consumeClick()) {
            Platform.network().sendToServer(new ToggleMeisterModePacket());
        }
        // Liz and Patty (Phase D), the Registry (Phase G) and Cinematic Mode (Phase J) come later.
        while (ModKeys.TRANSFORM.consumeClick()) notAvailableYet(player);
        while (ModKeys.REGISTRY.consumeClick()) notAvailableYet(player);
        while (ModKeys.CINEMATIC.consumeClick()) notAvailableYet(player);

        ClientShooting.tick(mc, player);

        boolean meisterMode = isMeisterMode(player);
        for (int i = 0; i < MeisterMode.SKILL_SLOTS; i++) {
            int skillSlot = MeisterMode.skillSlotForHotbarKey(meisterMode, i);
            if (skillSlot == 0) continue;
            boolean pressed = false;
            while (mc.options.keyHotbarSlots[i].consumeClick()) pressed = true;
            if (pressed) Platform.network().sendToServer(new CastSkillPacket(skillSlot));
        }
    }

    /** True if a mouse-wheel scroll should be cancelled (it would change the hotbar slot in Meister Mode). */
    public static boolean shouldBlockScroll() {
        Minecraft mc = Minecraft.getInstance();
        return mc.screen == null && mc.player != null && MeisterMode.blocksHotbarScroll(isMeisterMode(mc.player));
    }

    /** True if vanilla's attack or use should be cancelled: with the pistols drawn, clicks only shoot. */
    public static boolean shouldBlockClicks() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && ClientShooting.isAiming(player);
    }

    public static void onLoggingOut() {
        MeisterCamera.reset();
    }

    private static boolean isMeisterMode(LocalPlayer player) {
        return Platform.kidData(player).map(KidData::isMeisterMode).orElse(false);
    }

    private static void notAvailableYet(LocalPlayer player) {
        player.displayClientMessage(Component.translatable("message.deaththekid.not_available"), true);
    }

    private ClientInput() {}
}
