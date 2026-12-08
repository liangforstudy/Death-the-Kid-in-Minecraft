package com.liangforstudy.deaththekid.skill;

import com.liangforstudy.deaththekid.data.KidData;

/** When a skill may be cast, and what casting costs. Plain game logic, unit-tested directly. */
public final class SkillRules {

    /** Whether the cast would be allowed. Changes nothing. */
    public static CastResult check(Skill skill, KidData data, boolean alive, boolean spectator) {
        if (!alive || spectator) return CastResult.NOT_ALLOWED;
        if (!data.isMeisterMode()) return CastResult.NOT_IN_MEISTER_MODE;
        if (!skill.isUnlocked(data)) return CastResult.LOCKED;
        if (data.getCooldown(skill) > 0) return CastResult.ON_COOLDOWN;
        if (data.getMana() < skill.manaCost()) return CastResult.NOT_ENOUGH_MANA;
        return CastResult.SUCCESS;
    }

    /** Checks the cast and, if allowed, spends the mana and starts the cooldown. */
    public static CastResult tryPay(Skill skill, KidData data, boolean alive, boolean spectator) {
        CastResult result = check(skill, data, alive, spectator);
        if (result == CastResult.SUCCESS) {
            data.trySpendMana(skill.manaCost());
            data.setCooldown(skill, skill.cooldownTicks());
        }
        return result;
    }

    private SkillRules() {}
}
