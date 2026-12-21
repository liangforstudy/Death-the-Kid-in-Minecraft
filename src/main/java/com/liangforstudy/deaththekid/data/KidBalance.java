package com.liangforstudy.deaththekid.data;

import com.liangforstudy.deaththekid.config.ServerConfig;

/**
 * Balance numbers from the design doc (docs/spec.md). The constants are only the defaults:
 * game logic reads {@link ServerConfig}, or the methods below where a rule is involved.
 */
public final class KidBalance {
    public static final int BASE_MAX_MANA = 100;
    public static final int MANA_HARD_CAP = 1000;

    public static final int MANA_REGEN_PER_SECOND = 3;
    public static final int MANA_REGEN_S_RANK_BONUS = 1;

    public static final double SOUL_DROP_CHANCE = 0.35;
    public static final double SOUL_DROP_CHANCE_FULL_MOON = 1.0;
    public static final int SOUL_DROP_COUNT = 1;
    public static final int SOUL_DROP_COUNT_FULL_MOON = 2;

    public static final int MINOR_SOUL_BONUS = 1;
    public static final int CORRUPTED_SOUL_BONUS = 3;
    public static final int ELITE_SOUL_BONUS = 10;
    public static final int BOSS_SOUL_BONUS = 50;

    /** Mobs with at least this much max health count as elite even without the tag. */
    public static final double ELITE_HEALTH_THRESHOLD = 40.0;

    public static final float PISTOL_MAX_HEALTH = 100.0f;
    public static final double PISTOL_WARNING_THRESHOLD = 30.0;

    // Shooting (docs/spec.md, Phase D). Intervals in ticks, ranges in blocks, spread and recoil in degrees.
    public static final double PATTY_DAMAGE = 3.0;
    public static final int PATTY_FIRE_INTERVAL = 4;
    public static final double PATTY_RANGE = 24.0;
    public static final double PATTY_SPREAD = 3.0;
    public static final double LIZ_DAMAGE = 4.0;
    public static final int LIZ_FIRE_INTERVAL = 8;
    public static final double LIZ_RANGE = 48.0;
    public static final double LIZ_SPREAD = 0.5;
    public static final double DUAL_SHOT_MULTIPLIER = 2.0;
    public static final int DUAL_SHOT_WINDOW = 3;
    public static final double HEADSHOT_MULTIPLIER = 1.5;
    public static final double HEADSHOT_MARGIN = 0.25;
    public static final double RECOIL_SINGLE = 1.5;

    // Meister skills (docs/spec.md, Phase C3). Cooldowns in ticks.
    public static final int SKILL_SOUL_BURST_COST = 0;
    public static final int SKILL_SOUL_BURST_COOLDOWN = 20;
    public static final int SKILL_DEATH_SOMERSAULT_COST = 55;
    public static final int SKILL_DEATH_SOMERSAULT_COOLDOWN = 80;
    public static final int SKILL_BEELZEBUB_COST = 70;
    public static final int SKILL_BEELZEBUB_COOLDOWN = 200;
    public static final int SKILL_DEATH_EAGLE_COST = 180;
    public static final int SKILL_DEATH_EAGLE_COOLDOWN = 160;
    public static final int SKILL_DEATH_CANNON_COST = 320;
    public static final int SKILL_DEATH_CANNON_COOLDOWN = 600;
    /** Upper limit for a stored cooldown (one hour), for commands and broken saves. */
    public static final int SKILL_COOLDOWN_LIMIT = 72000;

    public static final double SOUL_BURST_RADIUS = 3.0;
    public static final double SOUL_BURST_DAMAGE = 4.0;
    public static final double SOUL_BURST_KNOCKBACK = 0.6;

    public static final int MAX_SANZU_LINES = 3;
    public static final int MISSION_COUNT = 4;

    /** Max mana of a new player. */
    public static int baseMaxMana() {
        return ServerConfig.BASE_MAX_MANA.get();
    }

    /** Highest possible max mana; never below the starting value, whatever the config says. */
    public static int manaCap() {
        return Math.max(ServerConfig.MANA_HARD_CAP.get(), baseMaxMana());
    }

    /** Mana regenerated per second at the given style rank. */
    public static int manaRegenPerSecond(StyleRank rank) {
        return ServerConfig.MANA_REGEN.get() + (rank == StyleRank.S ? ServerConfig.MANA_REGEN_S_RANK_BONUS.get() : 0);
    }

    /** Chance that a player-killed monster drops a Kishin Soul. */
    public static float soulDropChance(boolean nightOfMadness) {
        return (nightOfMadness ? ServerConfig.SOUL_DROP_CHANCE_FULL_MOON : ServerConfig.SOUL_DROP_CHANCE).get().floatValue();
    }

    /** How many souls one drop contains. */
    public static int soulDropCount(boolean nightOfMadness) {
        return (nightOfMadness ? ServerConfig.SOUL_DROP_COUNT_FULL_MOON : ServerConfig.SOUL_DROP_COUNT).get();
    }

    private KidBalance() {}
}
