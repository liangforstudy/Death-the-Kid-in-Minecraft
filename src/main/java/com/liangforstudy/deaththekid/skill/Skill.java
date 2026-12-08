package com.liangforstudy.deaththekid.skill;

import com.liangforstudy.deaththekid.data.KidBalance;
import com.liangforstudy.deaththekid.data.KidData;

import java.util.Optional;

/**
 * The five Meister skills (docs/spec.md, Phase C3): id, slot, cost, cooldown and requirements.
 * What a skill does on the server is in {@link SkillActions}. No loader or client classes here.
 */
public enum Skill {
    SOUL_BURST("soul_burst", KidBalance.SKILL_SOUL_BURST_COST, KidBalance.SKILL_SOUL_BURST_COOLDOWN),
    DEATH_SOMERSAULT("death_somersault", KidBalance.SKILL_DEATH_SOMERSAULT_COST, KidBalance.SKILL_DEATH_SOMERSAULT_COOLDOWN),
    BEELZEBUB("beelzebub", KidBalance.SKILL_BEELZEBUB_COST, KidBalance.SKILL_BEELZEBUB_COOLDOWN),
    DEATH_EAGLE("death_eagle", KidBalance.SKILL_DEATH_EAGLE_COST, KidBalance.SKILL_DEATH_EAGLE_COOLDOWN),
    DEATH_CANNON("death_cannon", KidBalance.SKILL_DEATH_CANNON_COST, KidBalance.SKILL_DEATH_CANNON_COOLDOWN);

    private final String id;
    private final int manaCost;
    private final int cooldownTicks;

    Skill(String id, int manaCost, int cooldownTicks) {
        this.id = id;
        this.manaCost = manaCost;
        this.cooldownTicks = cooldownTicks;
    }

    /** Stable name used in saves, commands and translation keys. */
    public String id() { return id; }

    /** The key that casts it, 1-5. */
    public int slot() { return ordinal() + 1; }

    public int manaCost() { return manaCost; }

    public int cooldownTicks() { return cooldownTicks; }

    public String nameKey() { return "skill.deaththekid." + id; }

    /** Extra requirement besides Meister Mode, mana and cooldown. No skill has one yet. */
    public boolean isUnlocked(KidData data) { return true; }

    /** The skill in a slot (1-5); empty for any other number, e.g. from a bad packet. */
    public static Optional<Skill> bySlot(int slot) {
        return slot >= 1 && slot <= values().length ? Optional.of(values()[slot - 1]) : Optional.empty();
    }
}
