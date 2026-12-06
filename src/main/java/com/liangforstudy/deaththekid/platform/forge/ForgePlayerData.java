package com.liangforstudy.deaththekid.platform.forge;

import com.liangforstudy.deaththekid.data.KidData;
import com.liangforstudy.deaththekid.platform.PlayerDataAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

import java.util.Optional;

/** KidData as a Forge capability (attached and copied in {@link ForgeCommonEvents}). */
public final class ForgePlayerData implements PlayerDataAccess {
    public static final Capability<KidData> KID_DATA = CapabilityManager.get(new CapabilityToken<>() {});

    @Override
    public Optional<KidData> get(Player player) {
        return player.getCapability(KID_DATA).resolve();
    }
}
