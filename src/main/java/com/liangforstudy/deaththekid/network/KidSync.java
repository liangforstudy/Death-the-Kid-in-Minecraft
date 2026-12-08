package com.liangforstudy.deaththekid.network;

import com.liangforstudy.deaththekid.data.KidData;
import com.liangforstudy.deaththekid.platform.Platform;
import net.minecraft.server.level.ServerPlayer;

/** Sends a player's full KidData to their own client. */
public final class KidSync {

    public static void sync(ServerPlayer player) {
        Platform.kidData(player).ifPresent(data -> sync(player, data));
    }

    /** Sends the data and clears its dirty flag. */
    public static void sync(ServerPlayer player, KidData data) {
        Platform.network().sendToPlayer(player, new SyncKidDataPacket(data.save()));
        data.clearDirty();
    }

    private KidSync() {}
}
