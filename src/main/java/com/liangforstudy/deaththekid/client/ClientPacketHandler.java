package com.liangforstudy.deaththekid.client;

import com.liangforstudy.deaththekid.data.WeaponForm;
import com.liangforstudy.deaththekid.platform.Platform;
import com.liangforstudy.deaththekid.weapon.Pistols;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;

/** Client-only packet handling. Only called from client-side packet handlers (see ModPackets). */
public final class ClientPacketHandler {

    public static void handleKidDataSync(CompoundTag tag) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        Platform.kidData(player).ifPresent(data -> {
            boolean wasMeister = data.isMeisterMode();
            data.load(tag);
            data.clearDirty();
            MeisterCamera.update(data.isMeisterMode());
            // Meister Mode draws the pistols: its keys 1-5 and scroll lock could not select them.
            if (!wasMeister && data.isMeisterMode() && data.getForm() == WeaponForm.PISTOL) {
                player.getInventory().selected = Pistols.LIZ_SLOT;
            }
        });
    }

    public static void handleSkillCooldowns(int[] ticks) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        Platform.kidData(player).ifPresent(data -> data.loadCooldowns(ticks));
    }

    private ClientPacketHandler() {}
}
