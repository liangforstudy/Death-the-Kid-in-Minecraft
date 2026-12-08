package com.liangforstudy.deaththekid.data;

import com.liangforstudy.deaththekid.config.ServerConfig;
import com.liangforstudy.deaththekid.config.Setting;

/** Kishin Soul tiers and how much permanent max mana each one grants. */
public enum SoulTier {
    MINOR(ServerConfig.MINOR_SOUL_BONUS),
    CORRUPTED(ServerConfig.CORRUPTED_SOUL_BONUS),
    ELITE(ServerConfig.ELITE_SOUL_BONUS),
    BOSS(ServerConfig.BOSS_SOUL_BONUS);

    private final Setting<Integer> maxManaBonus;

    SoulTier(Setting<Integer> maxManaBonus) {
        this.maxManaBonus = maxManaBonus;
    }

    public int maxManaBonus() {
        return maxManaBonus.get();
    }
}
