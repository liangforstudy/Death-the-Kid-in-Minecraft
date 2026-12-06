package com.liangforstudy.deaththekid.data;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** KidData rules from docs/spec.md, Phase B (same expectations as in-game tests T03, T05-T09). */
class KidDataTest {

    @Test
    void startingValues() {
        KidData d = new KidData();
        assertEquals(100f, d.getMana());
        assertEquals(100, d.getMaxMana());
        assertEquals(0, d.getSoulsAbsorbed());
        assertEquals(0, d.getSanzuLines());
        assertEquals(StyleRank.D, d.getRank());
        assertEquals(0, d.getCombo());
        assertEquals(0f, d.getSymmetry());
        assertEquals(100f, d.getLizHealth());
        assertEquals(100f, d.getPattyHealth());
        assertFalse(d.isMeisterMode());
        assertFalse(d.isContracted());
    }

    @Test
    void manaNeverGoesAboveMaxOrBelowZero() {
        KidData d = new KidData();
        d.setMana(1000);
        assertEquals(100f, d.getMana());
        d.setMana(-5);
        assertEquals(0f, d.getMana());
        d.setMana(95);
        d.addMana(3);
        d.addMana(3);
        assertEquals(100f, d.getMana());
    }

    @Test
    void spendingManaNeedsEnough() {
        KidData d = new KidData();
        d.setMana(10);
        assertFalse(d.trySpendMana(11));
        assertEquals(10f, d.getMana());
        assertTrue(d.trySpendMana(10));
        assertEquals(0f, d.getMana());
    }

    @Test
    void maxManaStaysBetween100And1000AndPullsManaDown() {
        KidData d = new KidData();
        d.setMaxMana(50);
        assertEquals(100, d.getMaxMana());
        d.setMaxMana(5000);
        assertEquals(1000, d.getMaxMana());
        d.setMana(1000);
        d.setMaxMana(100);
        assertEquals(100f, d.getMana());
    }

    @Test
    void otherLimits() {
        KidData d = new KidData();
        d.setSanzuLines(4);
        assertEquals(3, d.getSanzuLines());
        d.setSanzuLines(-1);
        assertEquals(0, d.getSanzuLines());
        d.setSymmetry(-150);
        assertEquals(-100f, d.getSymmetry());
        d.setSymmetry(101);
        assertEquals(100f, d.getSymmetry());
        d.setLizHealth(130);
        d.setPattyHealth(-3);
        assertEquals(100f, d.getLizHealth());
        assertEquals(0f, d.getPattyHealth());
        d.setCombo(-2);
        assertEquals(0, d.getCombo());
    }

    @Test
    void pistolWearIsSplitEvenly() {
        KidData d = new KidData();
        d.wearPistolsSymmetrically(20);
        assertEquals(90f, d.getLizHealth());
        assertEquals(90f, d.getPattyHealth());
        d.setLizHealth(29);
        assertTrue(d.isLizLow());
        assertFalse(d.isPattyLow());
    }

    // ---- Absorbing (T06, T07) ----

    @Test
    void absorbingOneSoulAddsItsTierBonus() {
        KidData d = new KidData();
        assertEquals(new KidData.Absorbed(1, 1), d.absorbSouls(SoulTier.MINOR, 1));
        assertEquals(101, d.getMaxMana());
        assertEquals(new KidData.Absorbed(4, 4), d.absorbSouls(SoulTier.MINOR, 4));
        assertEquals(new KidData.Absorbed(1, 50), d.absorbSouls(SoulTier.BOSS, 1));
        assertEquals(new KidData.Absorbed(1, 3), d.absorbSouls(SoulTier.CORRUPTED, 1));
        assertEquals(new KidData.Absorbed(1, 10), d.absorbSouls(SoulTier.ELITE, 1));
        assertEquals(168, d.getMaxMana());
        assertEquals(8, d.getSoulsAbsorbed());
    }

    @Test
    void absorbingDoesNotRaiseCurrentMana() {
        KidData d = new KidData();
        d.setMana(40);
        d.absorbSouls(SoulTier.BOSS, 1);
        assertEquals(40f, d.getMana());
        assertEquals(150, d.getMaxMana());
    }

    @Test
    void theCapCutsTheLastSoulShortAndKeepsTheRest() {
        KidData d = new KidData();
        d.setMaxMana(995);
        assertEquals(new KidData.Absorbed(1, 5), d.absorbSouls(SoulTier.ELITE, 5));
        assertEquals(1000, d.getMaxMana());
        assertTrue(d.isAtManaCap());
        assertEquals(new KidData.Absorbed(0, 0), d.absorbSouls(SoulTier.ELITE, 4));
        assertEquals(1, d.getSoulsAbsorbed());
    }

    // ---- Saving (T09, T10) ----

    @Test
    void saveAndLoadKeepsEverything() {
        KidData d = filled();
        KidData copy = new KidData();
        copy.load(d.save());
        assertSame(d, copy);
    }

    @Test
    void loadingAnOldOrBrokenSaveFallsBackToSafeValues() {
        KidData d = new KidData();
        CompoundTag tag = new CompoundTag();
        tag.putInt("MaxMana", 99999);
        tag.putFloat("Mana", 50000);
        tag.putInt("SanzuLines", 12);
        tag.putInt("Rank", 42);
        d.load(tag);
        assertEquals(1000, d.getMaxMana());
        assertEquals(1000f, d.getMana());
        assertEquals(3, d.getSanzuLines());
        assertEquals(StyleRank.S, d.getRank());
        assertEquals(100f, d.getLizHealth());

        KidData empty = new KidData();
        empty.load(new CompoundTag());
        assertEquals(100, empty.getMaxMana());
        assertEquals(100f, empty.getMana());
    }

    // ---- Death and returning from the End (T08) ----

    @Test
    void deathKeepsProgressAndResetsCombatState() {
        KidData before = filled();
        KidData after = new KidData();
        after.copyFrom(before, true);

        assertEquals(300, after.getMaxMana());
        assertEquals(300f, after.getMana(), "mana refills to max");
        assertEquals(7, after.getSoulsAbsorbed());
        assertEquals(2, after.getSanzuLines());
        assertTrue(after.isContracted());
        assertEquals(30f, after.getLizHealth());
        assertEquals(80f, after.getPattyHealth());
        assertTrue(after.isMissionAccepted(1));
        assertTrue(after.isMissionCompleted(2));
        assertTrue(after.hasClue(0));
        assertEquals(5, after.getMissionProgress(1));

        assertEquals(StyleRank.D, after.getRank());
        assertEquals(0, after.getCombo());
        assertEquals(0f, after.getSymmetry());
        assertFalse(after.isMeisterMode());
        assertEquals(0, after.getMissionProgress(0), "Intact Symmetry progress is lost on death");
    }

    @Test
    void returningFromTheEndKeepsEverything() {
        KidData before = filled();
        KidData after = new KidData();
        after.copyFrom(before, false);
        assertSame(before, after);
    }

    @Test
    void changesMarkTheDataForSyncing() {
        KidData d = new KidData();
        d.clearDirty();
        d.setMana(100);
        assertFalse(d.isDirty(), "setting the same value does not resync");
        d.setMana(50);
        assertTrue(d.isDirty());
    }

    private static KidData filled() {
        KidData d = new KidData();
        d.setMaxMana(300);
        d.setMana(50);
        d.addSoulsAbsorbed(7);
        d.setSanzuLines(2);
        d.setContracted(true);
        d.setMeisterMode(true);
        d.setRank(StyleRank.A);
        d.setCombo(5);
        d.setSymmetry(40);
        d.setLizHealth(30);
        d.setPattyHealth(80);
        d.setMissionProgress(0, 9);
        d.setMissionProgress(1, 5);
        d.setMissionAccepted(1, true);
        d.setMissionCompleted(2, true);
        d.addClue(0);
        return d;
    }

    private static void assertSame(KidData expected, KidData actual) {
        assertEquals(expected.save(), actual.save());
    }
}
