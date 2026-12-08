package com.liangforstudy.deaththekid.skill;

import com.liangforstudy.deaththekid.data.KidData;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Skill framework rules from docs/spec.md, Phase C3. */
class SkillRulesTest {

    private static KidData ready(int mana) {
        KidData d = new KidData();
        d.setMaxMana(1000);
        d.setMana(mana);
        d.setMeisterMode(true);
        return d;
    }

    private static CastResult cast(Skill skill, KidData data) {
        return SkillRules.tryPay(skill, data, true, false);
    }

    private static void expectRefused(CastResult expected, Skill skill, KidData d, boolean alive, boolean spectator) {
        CompoundTag before = d.save();
        assertEquals(expected, SkillRules.tryPay(skill, d, alive, spectator));
        assertEquals(before, d.save(), "a refused cast changes nothing");
    }

    @Test
    void skillTable() {
        expect(Skill.SOUL_BURST, 1, "soul_burst", 0, 20);
        expect(Skill.DEATH_SOMERSAULT, 2, "death_somersault", 55, 80);
        expect(Skill.BEELZEBUB, 3, "beelzebub", 70, 200);
        expect(Skill.DEATH_EAGLE, 4, "death_eagle", 180, 160);
        expect(Skill.DEATH_CANNON, 5, "death_cannon", 320, 600);
        for (int bad : new int[]{-128, -1, 0, 6, 127}) assertTrue(Skill.bySlot(bad).isEmpty());
    }

    private static void expect(Skill skill, int slot, String id, int cost, int cooldown) {
        assertSame(skill, Skill.bySlot(slot).orElseThrow());
        assertEquals(slot, skill.slot());
        assertEquals(id, skill.id());
        assertEquals(cost, skill.manaCost());
        assertEquals(cooldown, skill.cooldownTicks());
    }

    @Test
    void everySkillSpendsItsManaAndStartsOnlyItsOwnCooldown() {
        for (Skill skill : Skill.values()) {
            KidData d = ready(1000);
            assertEquals(CastResult.SUCCESS, cast(skill, d));
            assertEquals(1000f - skill.manaCost(), d.getMana());
            for (Skill s : Skill.values()) assertEquals(s == skill ? skill.cooldownTicks() : 0, d.getCooldown(s));
        }
    }

    @Test
    void manaMustCoverTheCost() {
        expectRefused(CastResult.NOT_ENOUGH_MANA, Skill.DEATH_SOMERSAULT, ready(54), true, false);
        KidData exact = ready(55);
        assertEquals(CastResult.SUCCESS, cast(Skill.DEATH_SOMERSAULT, exact));
        assertEquals(0f, exact.getMana());
    }

    @Test
    void refusals() {
        KidData off = ready(1000);
        off.setMeisterMode(false);
        expectRefused(CastResult.NOT_IN_MEISTER_MODE, Skill.SOUL_BURST, off, true, false);
        expectRefused(CastResult.NOT_ALLOWED, Skill.SOUL_BURST, ready(1000), false, false);
        expectRefused(CastResult.NOT_ALLOWED, Skill.SOUL_BURST, ready(1000), true, true);
    }

    @Test
    void theCooldownEndsAfterExactlyItsTicks() {
        KidData d = ready(1000);
        cast(Skill.DEATH_SOMERSAULT, d);
        for (int i = 0; i < 79; i++) d.tickCooldowns();
        expectRefused(CastResult.ON_COOLDOWN, Skill.DEATH_SOMERSAULT, d, true, false);
        d.tickCooldowns();
        assertEquals(CastResult.SUCCESS, cast(Skill.DEATH_SOMERSAULT, d));
        d.resetCooldowns();
        d.tickCooldowns();
        assertEquals(0, d.getCooldown(Skill.DEATH_SOMERSAULT), "never negative");
    }

    @Test
    void cooldownsAreSavedAndKeptOnDeath() {
        KidData d = ready(1000);
        cast(Skill.DEATH_CANNON, d);
        KidData loaded = new KidData();
        loaded.load(d.save());
        assertEquals(600, loaded.getCooldown(Skill.DEATH_CANNON));
        KidData respawned = new KidData();
        respawned.copyFrom(d, true);
        assertEquals(600, respawned.getCooldown(Skill.DEATH_CANNON));
        loaded.load(new CompoundTag()); // a save from before C3
        assertEquals(0, loaded.getCooldown(Skill.DEATH_CANNON));
    }

    @Test
    void settingACooldownNeedsASyncButCountingDownDoesNot() {
        KidData d = new KidData();
        d.clearDirty();
        d.setCooldown(Skill.SOUL_BURST, 20);
        assertTrue(d.areCooldownsDirty());
        assertFalse(d.isDirty());
        d.clearCooldownsDirty();
        d.tickCooldowns();
        assertFalse(d.areCooldownsDirty());

        KidData client = new KidData();
        client.loadCooldowns(d.cooldownTicks());
        assertEquals(19, client.getCooldown(Skill.SOUL_BURST));
    }

    @Test
    void oneCastPacketPerTick() {
        KidData d = new KidData();
        assertTrue(d.claimCastTick(0));
        assertFalse(d.claimCastTick(0));
        assertTrue(d.claimCastTick(1));
    }
}
