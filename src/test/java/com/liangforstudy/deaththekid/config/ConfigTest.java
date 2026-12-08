package com.liangforstudy.deaththekid.config;

import com.liangforstudy.deaththekid.data.KidBalance;
import com.liangforstudy.deaththekid.data.KidData;
import com.liangforstudy.deaththekid.data.SoulTier;
import com.liangforstudy.deaththekid.data.StyleRank;
import com.liangforstudy.deaththekid.skill.Skill;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Config rules from docs/spec.md, Phase C4. The other tests check that the defaults match the spec. */
class ConfigTest {

    @AfterEach
    void reset() {
        ServerConfig.SETTINGS.resetAll();
    }

    @Test
    void everySettingIsDocumentedUniqueAndHasItsDefaultInRange() {
        for (SettingList list : new SettingList[]{ServerConfig.SETTINGS, ClientConfig.SETTINGS}) {
            Set<String> names = new HashSet<>();
            for (Setting<?> s : list.all()) {
                assertTrue(names.add(s.name()), "duplicate " + s.name());
                assertFalse(s.comment().isBlank(), s.path());
                checkDefault(s);
            }
        }
    }

    private static <T extends Comparable<T>> void checkDefault(Setting<T> s) {
        s.set(s.defaultValue());
        assertTrue(s.isDefault(), s.path() + ": default outside its range");
    }

    @Test
    void valuesAreClampedAndReset() {
        ServerConfig.SOUL_DROP_CHANCE.set(7.0);
        assertEquals(1.0, ServerConfig.SOUL_DROP_CHANCE.get());
        ServerConfig.SOUL_DROP_CHANCE.set(-1.0);
        assertEquals(0.0, ServerConfig.SOUL_DROP_CHANCE.get());
        assertFalse(ServerConfig.SOUL_DROP_CHANCE.isDefault());
        ServerConfig.SETTINGS.resetAll();
        assertEquals(0.35, ServerConfig.SOUL_DROP_CHANCE.get());
    }

    @Test
    void manaSettings() {
        ServerConfig.MANA_REGEN.set(6);
        assertEquals(6, KidBalance.manaRegenPerSecond(StyleRank.D));
        assertEquals(7, KidBalance.manaRegenPerSecond(StyleRank.S));

        ServerConfig.BASE_MAX_MANA.set(200);
        ServerConfig.MANA_HARD_CAP.set(2000);
        KidData d = new KidData();
        assertEquals(200f, d.getMana());
        d.setMaxMana(5000);
        assertEquals(2000, d.getMaxMana());

        ServerConfig.MANA_HARD_CAP.set(50); // below the base: the base wins
        assertEquals(200, KidBalance.manaCap());
        assertEquals(200, new KidData().getMaxMana());
        assertTrue(new KidData().isAtManaCap());
    }

    @Test
    void soulSettings() {
        ServerConfig.SOUL_DROP_CHANCE.set(0.0);
        ServerConfig.SOUL_DROP_COUNT_FULL_MOON.set(5);
        ServerConfig.BOSS_SOUL_BONUS.set(80);
        assertEquals(0f, KidBalance.soulDropChance(false));
        assertEquals(5, KidBalance.soulDropCount(true));
        assertEquals(80, SoulTier.BOSS.maxManaBonus());
    }

    @Test
    void everySkillReadsItsOwnCostAndCooldown() {
        check(Skill.SOUL_BURST, ServerConfig.SOUL_BURST_COST, ServerConfig.SOUL_BURST_COOLDOWN);
        check(Skill.DEATH_SOMERSAULT, ServerConfig.DEATH_SOMERSAULT_COST, ServerConfig.DEATH_SOMERSAULT_COOLDOWN);
        check(Skill.BEELZEBUB, ServerConfig.BEELZEBUB_COST, ServerConfig.BEELZEBUB_COOLDOWN);
        check(Skill.DEATH_EAGLE, ServerConfig.DEATH_EAGLE_COST, ServerConfig.DEATH_EAGLE_COOLDOWN);
        check(Skill.DEATH_CANNON, ServerConfig.DEATH_CANNON_COST, ServerConfig.DEATH_CANNON_COOLDOWN);
    }

    private static void check(Skill skill, Setting<Integer> cost, Setting<Integer> cooldown) {
        cost.set(7);
        cooldown.set(9);
        assertEquals(7, skill.manaCost());
        assertEquals(9, skill.cooldownTicks());
        ServerConfig.SETTINGS.resetAll();
    }

    @Test
    void clientDefaults() {
        assertFalse(ClientConfig.CINEMATIC_MODE.get());
        assertTrue(ClientConfig.CUSTOM_SKY.get());
        assertTrue(ClientConfig.HUD_VISIBLE.get());
        assertEquals(1.0, ClientConfig.HUD_SCALE.get());
        assertTrue(ClientConfig.VOICE_SUBTITLES.get());
    }
}
