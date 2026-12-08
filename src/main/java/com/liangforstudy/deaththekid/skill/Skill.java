package com.liangforstudy.deaththekid.skill;

import com.liangforstudy.deaththekid.config.ServerConfig;
import com.liangforstudy.deaththekid.config.Setting;
import com.liangforstudy.deaththekid.data.KidData;

import java.util.Optional;

/**
 * The five Meister skills (docs/spec.md, Phase C3): id, slot, cost, cooldown and requirements.
 * What a skill does on the server is in {@link SkillActions}. No loader or client classes here.
 */
public enum Skill {
    SOUL_BURST("soul_burst", ServerConfig.SOUL_BURST_COST, ServerConfig.SOUL_BURST_COOLDOWN),
    DEATH_SOMERSAULT("death_somersault", ServerConfig.DEATH_SOMERSAULT_COST, ServerConfig.DEATH_SOMERSAULT_COOLDOWN),
    BEELZEBUB("beelzebub", ServerConfig.BEELZEBUB_COST, ServerConfig.BEELZEBUB_COOLDOWN),
    DEATH_EAGLE("death_eagle", ServerConfig.DEATH_EAGLE_COST, ServerConfig.DEATH_EAGLE_COOLDOWN),
    DEATH_CANNON("death_cannon", ServerConfig.DEATH_CANNON_COST, ServerConfig.DEATH_CANNON_COOLDOWN);

    private final String id;
    private final Setting<Integer> manaCost;
    private final Setting<Integer> cooldownTicks;

    Skill(String id, Setting<Integer> manaCost, Setting<Integer> cooldownTicks) {
        this.id = id;
        this.manaCost = manaCost;
        this.cooldownTicks = cooldownTicks;
    }

    /** Stable name used in saves, commands and translation keys. */
    public String id() { return id; }

    /** The key that casts it, 1-5. */
    public int slot() { return ordinal() + 1; }

    public int manaCost() { return manaCost.get(); }

    public int cooldownTicks() { return cooldownTicks.get(); }

    public String nameKey() { return "skill.deaththekid." + id; }

    /** Extra requirement besides Meister Mode, mana and cooldown. No skill has one yet. */
    public boolean isUnlocked(KidData data) { return true; }

    /** The skill in a slot (1-5); empty for any other number, e.g. from a bad packet. */
    public static Optional<Skill> bySlot(int slot) {
        return slot >= 1 && slot <= values().length ? Optional.of(values()[slot - 1]) : Optional.empty();
    }
}
