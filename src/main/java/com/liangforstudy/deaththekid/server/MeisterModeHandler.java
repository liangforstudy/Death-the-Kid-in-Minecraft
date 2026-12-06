package com.liangforstudy.deaththekid.server;

import com.liangforstudy.deaththekid.data.KidCapabilities;
import com.liangforstudy.deaththekid.data.KidData;
import com.liangforstudy.deaththekid.data.MeisterMode;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

/**
 * Server side of the Meister Mode key: applies {@link MeisterMode#toggle} to the player's data
 * and shows the result on the action bar. The change is synced to the client by the regular
 * dirty-data sync on the next tick.
 */
public final class MeisterModeHandler {

    public static MeisterMode.Result toggle(Player player) {
        Optional<KidData> data = KidCapabilities.get(player);
        if (data.isEmpty()) return MeisterMode.Result.NOT_ALLOWED;
        MeisterMode.Result result = MeisterMode.toggle(data.get(), player.isAlive(), player.isSpectator());
        player.displayClientMessage(Component.translatable(result.messageKey()), true);
        return result;
    }

    private MeisterModeHandler() {}
}
