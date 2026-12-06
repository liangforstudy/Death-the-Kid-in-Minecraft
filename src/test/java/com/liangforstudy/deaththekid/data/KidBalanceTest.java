package com.liangforstudy.deaththekid.data;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Phase B numbers from docs/spec.md. */
class KidBalanceTest {
    @Test
    void manaLimits() {
        assertEquals(100, KidBalance.BASE_MAX_MANA);
        assertEquals(1000, KidBalance.MANA_HARD_CAP);
    }

    @Test
    void regenIsThreePerSecondAndFourAtRankS() {
        assertEquals(3, KidBalance.manaRegenPerSecond(StyleRank.D));
        assertEquals(3, KidBalance.manaRegenPerSecond(StyleRank.C));
        assertEquals(3, KidBalance.manaRegenPerSecond(StyleRank.B));
        assertEquals(3, KidBalance.manaRegenPerSecond(StyleRank.A));
        assertEquals(4, KidBalance.manaRegenPerSecond(StyleRank.S));
    }

    @Test
    void soulDropsAreThirtyFivePercentByDayAndAlwaysTwoOnTheNightOfMadness() {
        assertEquals(0.35f, KidBalance.soulDropChance(false));
        assertEquals(1, KidBalance.soulDropCount(false));
        assertEquals(1.0f, KidBalance.soulDropChance(true));
        assertEquals(2, KidBalance.soulDropCount(true));
    }

    @Test
    void soulTierBonuses() {
        assertEquals(1, SoulTier.MINOR.maxManaBonus());
        assertEquals(3, SoulTier.CORRUPTED.maxManaBonus());
        assertEquals(10, SoulTier.ELITE.maxManaBonus());
        assertEquals(50, SoulTier.BOSS.maxManaBonus());
    }

    @Test
    void eliteHealthThresholdAndLimits() {
        assertEquals(40.0f, KidBalance.ELITE_HEALTH_THRESHOLD);
        assertEquals(3, KidBalance.MAX_SANZU_LINES);
        assertEquals(100.0f, KidBalance.PISTOL_MAX_HEALTH);
    }

    @Test
    void styleRankOrderAndClamping() {
        assertEquals(StyleRank.D, StyleRank.byOrdinal(-5));
        assertEquals(StyleRank.S, StyleRank.byOrdinal(99));
        assertEquals(true, StyleRank.S.atLeast(StyleRank.A));
        assertEquals(false, StyleRank.C.atLeast(StyleRank.B));
    }
}
