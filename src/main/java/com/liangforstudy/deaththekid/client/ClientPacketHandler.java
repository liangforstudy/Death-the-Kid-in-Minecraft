package com.liangforstudy.deaththekid.client;

import com.liangforstudy.deaththekid.platform.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;

/** Client-only packet handling. Only called from client-side packet handlers (see ModPackets). */
public final class ClientPacketHandler {

    public static void handleKidDataSync(CompoundTag tag) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        Platform.kidData(player).ifPresent(data -> {
            data.load(tag);
            data.clearDirty();
            MeisterCamera.update(data.isMeisterMode());
        });
    }

    public static void handleSkillCooldowns(int[] ticks) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        Platform.kidData(player).ifPresent(data -> data.loadCooldowns(ticks));
    }

    private ClientPacketHandler() {}
}
