package com.liangforstudy.deaththekid.data;

/** Balance numbers from the design doc (docs/spec.md). These move to a server config in Phase C4. */
public final class KidBalance {
    public static final int BASE_MAX_MANA = 100;
    public static final int MANA_HARD_CAP = 1000;

    public static final int MANA_REGEN_PER_SECOND = 3;
    public static final int MANA_REGEN_S_RANK_BONUS = 1;

    public static final float SOUL_DROP_CHANCE = 0.35f;
    public static final float SOUL_DROP_CHANCE_FULL_MOON = 1.0f;
    public static final int SOUL_DROP_COUNT = 1;
    public static final int SOUL_DROP_COUNT_FULL_MOON = 2;

    /** Mobs with at least this much max health count as elite even without the tag. */
    public static final float ELITE_HEALTH_THRESHOLD = 40.0f;

    public static final float PISTOL_MAX_HEALTH = 100.0f;
    public static final float PISTOL_WARNING_THRESHOLD = 30.0f;

    public static final int MAX_SANZU_LINES = 3;
    public static final int MISSION_COUNT = 4;

    /** Mana regenerated per second at the given style rank. */
    public static int manaRegenPerSecond(StyleRank rank) {
        return MANA_REGEN_PER_SECOND + (rank == StyleRank.S ? MANA_REGEN_S_RANK_BONUS : 0);
    }

    /** Chance that a player-killed monster drops a Kishin Soul. */
    public static float soulDropChance(boolean nightOfMadness) {
        return nightOfMadness ? SOUL_DROP_CHANCE_FULL_MOON : SOUL_DROP_CHANCE;
    }

    /** How many souls one drop contains. */
    public static int soulDropCount(boolean nightOfMadness) {
        return nightOfMadness ? SOUL_DROP_COUNT_FULL_MOON : SOUL_DROP_COUNT;
    }

    private KidBalance() {}
}
