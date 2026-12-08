package com.liangforstudy.deaththekid.platform;

import com.liangforstudy.deaththekid.data.KidData;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

/**
 * Where a player's {@link KidData} lives: a capability on Forge, a data attachment on NeoForge,
 * the attachment API on Fabric. Saving, keeping it on death (via {@link KidData#copyFrom}) and
 * dropping it with the entity are the loader side's job.
 */
public interface PlayerDataAccess {

    /** The player's data, or empty if it is missing (e.g. a removed entity). */
    Optional<KidData> get(Player player);
}
