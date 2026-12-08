package com.liangforstudy.deaththekid.server;

import com.liangforstudy.deaththekid.data.KidBalance;
import com.liangforstudy.deaththekid.network.KidSync;
import com.liangforstudy.deaththekid.platform.Platform;
import net.minecraft.server.level.ServerPlayer;

/** What happens to a player's KidData over time. The loader's event hooks call these. */
public final class PlayerDataHooks {

    /** Login, respawn and dimension change: the client gets the full data. */
    public static void onJoinedWorld(ServerPlayer player) {
        KidSync.sync(player);
    }

    /** End of each server player tick: cooldowns, mana regen once per second, then a sync if anything changed. */
    public static void onServerTick(ServerPlayer player) {
        Platform.kidData(player).ifPresent(data -> {
            data.tickCooldowns();
            if (player.tickCount % 20 == 0 && player.isAlive()) {
                data.addMana(KidBalance.manaRegenPerSecond(data.getRank()));
            }
            if (data.isDirty()) KidSync.sync(player, data);
            else if (data.areCooldownsDirty()) KidSync.syncCooldowns(player, data);
        });
    }

    private PlayerDataHooks() {}
}
