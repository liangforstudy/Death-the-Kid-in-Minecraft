package com.liangforstudy.deaththekid.config;

import com.liangforstudy.deaththekid.data.KidBalance;

/**
 * Balance values, per world: {@code serverconfig/deaththekid-server.toml} (docs/spec.md, Phase C4).
 * The server sends them to every client. Defaults come from {@link KidBalance}; a phase that adds
 * a balance number adds its setting here.
 */
public final class ServerConfig {
    public static final SettingList SETTINGS = new SettingList();

    private static final int MANA_LIMIT = 100_000;

    public static final Setting<Integer> BASE_MAX_MANA = SETTINGS.integer("mana", "baseMaxMana",
            KidBalance.BASE_MAX_MANA, 1, MANA_LIMIT, "Max mana of a new player. Raising it also raises players below it.");
    public static final Setting<Integer> MANA_HARD_CAP = SETTINGS.integer("mana", "manaHardCap",
            KidBalance.MANA_HARD_CAP, 1, MANA_LIMIT, "Highest max mana souls can give (never below baseMaxMana). "
                    + "Lowering it permanently cuts players above it.");
    public static final Setting<Integer> MANA_REGEN = SETTINGS.integer("mana", "manaRegenPerSecond",
            KidBalance.MANA_REGEN_PER_SECOND, 0, MANA_LIMIT, "Mana regenerated per second.");
    public static final Setting<Integer> MANA_REGEN_S_RANK_BONUS = SETTINGS.integer("mana", "manaRegenSRankBonus",
            KidBalance.MANA_REGEN_S_RANK_BONUS, 0, MANA_LIMIT, "Extra mana per second at style rank S.");

    public static final Setting<Double> SOUL_DROP_CHANCE = SETTINGS.decimal("souls", "soulDropChance",
            KidBalance.SOUL_DROP_CHANCE, 0, 1, "Chance that a monster killed by a player drops a soul (0 = never, 1 = always).");
    public static final Setting<Double> SOUL_DROP_CHANCE_FULL_MOON = SETTINGS.decimal("souls", "soulDropChanceFullMoon",
            KidBalance.SOUL_DROP_CHANCE_FULL_MOON, 0, 1, "The same on the Night of Madness (full moon).");
    public static final Setting<Integer> SOUL_DROP_COUNT = SETTINGS.integer("souls", "soulDropCount",
            KidBalance.SOUL_DROP_COUNT, 1, 64, "Souls per drop.");
    public static final Setting<Integer> SOUL_DROP_COUNT_FULL_MOON = SETTINGS.integer("souls", "soulDropCountFullMoon",
            KidBalance.SOUL_DROP_COUNT_FULL_MOON, 1, 64, "Souls per drop on the Night of Madness.");
    public static final Setting<Double> ELITE_HEALTH_THRESHOLD = SETTINGS.decimal("souls", "eliteHealthThreshold",
            KidBalance.ELITE_HEALTH_THRESHOLD, 1, 1024, "Monsters on no soul list with at least this max health drop elite souls.");
    public static final Setting<Integer> MINOR_SOUL_BONUS = SETTINGS.integer("souls", "minorSoulMaxMana",
            KidBalance.MINOR_SOUL_BONUS, 1, MANA_LIMIT, "Max mana from one Minor Kishin Soul.");
    public static final Setting<Integer> CORRUPTED_SOUL_BONUS = SETTINGS.integer("souls", "corruptedSoulMaxMana",
            KidBalance.CORRUPTED_SOUL_BONUS, 1, MANA_LIMIT, "Max mana from one Corrupted Kishin Soul.");
    public static final Setting<Integer> ELITE_SOUL_BONUS = SETTINGS.integer("souls", "eliteSoulMaxMana",
            KidBalance.ELITE_SOUL_BONUS, 1, MANA_LIMIT, "Max mana from one Elite Kishin Soul.");
    public static final Setting<Integer> BOSS_SOUL_BONUS = SETTINGS.integer("souls", "bossSoulMaxMana",
            KidBalance.BOSS_SOUL_BONUS, 1, MANA_LIMIT, "Max mana from one Boss Kishin Soul.");

    public static final Setting<Integer> SOUL_BURST_COST = cost("soulBurst", KidBalance.SKILL_SOUL_BURST_COST);
    public static final Setting<Integer> SOUL_BURST_COOLDOWN = cooldown("soulBurst", KidBalance.SKILL_SOUL_BURST_COOLDOWN);
    public static final Setting<Double> SOUL_BURST_RADIUS = SETTINGS.decimal("skills", "soulBurstRadius",
            KidBalance.SOUL_BURST_RADIUS, 0.5, 32, "Radius in blocks.");
    public static final Setting<Double> SOUL_BURST_DAMAGE = SETTINGS.decimal("skills", "soulBurstDamage",
            KidBalance.SOUL_BURST_DAMAGE, 0, 1000, "Damage in health points (2 = one heart).");
    public static final Setting<Double> SOUL_BURST_KNOCKBACK = SETTINGS.decimal("skills", "soulBurstKnockback",
            KidBalance.SOUL_BURST_KNOCKBACK, 0, 10, "Knockback strength (a normal hit is 0.4).");
    public static final Setting<Integer> DEATH_SOMERSAULT_COST = cost("deathSomersault", KidBalance.SKILL_DEATH_SOMERSAULT_COST);
    public static final Setting<Integer> DEATH_SOMERSAULT_COOLDOWN = cooldown("deathSomersault", KidBalance.SKILL_DEATH_SOMERSAULT_COOLDOWN);
    public static final Setting<Integer> BEELZEBUB_COST = cost("beelzebub", KidBalance.SKILL_BEELZEBUB_COST);
    public static final Setting<Integer> BEELZEBUB_COOLDOWN = cooldown("beelzebub", KidBalance.SKILL_BEELZEBUB_COOLDOWN);
    public static final Setting<Integer> DEATH_EAGLE_COST = cost("deathEagle", KidBalance.SKILL_DEATH_EAGLE_COST);
    public static final Setting<Integer> DEATH_EAGLE_COOLDOWN = cooldown("deathEagle", KidBalance.SKILL_DEATH_EAGLE_COOLDOWN);
    public static final Setting<Integer> DEATH_CANNON_COST = cost("deathCannon", KidBalance.SKILL_DEATH_CANNON_COST);
    public static final Setting<Integer> DEATH_CANNON_COOLDOWN = cooldown("deathCannon", KidBalance.SKILL_DEATH_CANNON_COOLDOWN);

    public static final Setting<Double> PISTOL_WARNING_THRESHOLD = SETTINGS.decimal("pistols", "pistolWarningThreshold",
            KidBalance.PISTOL_WARNING_THRESHOLD, 0, KidBalance.PISTOL_MAX_HEALTH, "Pistol health (percent) below which the warning starts.");

    public static final Setting<Double> PATTY_DAMAGE = SETTINGS.decimal("pistols", "pattyDamage",
            KidBalance.PATTY_DAMAGE, 0, 1000, "Damage per shot in health points.");
    public static final Setting<Integer> PATTY_FIRE_INTERVAL = SETTINGS.integer("pistols", "pattyFireInterval",
            KidBalance.PATTY_FIRE_INTERVAL, 1, 1200, "Ticks between shots (20 = 1 second).");
    public static final Setting<Double> PATTY_RANGE = SETTINGS.decimal("pistols", "pattyRange",
            KidBalance.PATTY_RANGE, 1, 128, "Range in blocks.");
    public static final Setting<Double> PATTY_SPREAD = SETTINGS.decimal("pistols", "pattySpread",
            KidBalance.PATTY_SPREAD, 0, 45, "Spread in degrees (0 = perfectly accurate).");
    public static final Setting<Double> LIZ_DAMAGE = SETTINGS.decimal("pistols", "lizDamage",
            KidBalance.LIZ_DAMAGE, 0, 1000, "Damage per shot in health points.");
    public static final Setting<Integer> LIZ_FIRE_INTERVAL = SETTINGS.integer("pistols", "lizFireInterval",
            KidBalance.LIZ_FIRE_INTERVAL, 1, 1200, "Ticks between shots (20 = 1 second). Also between dual shots.");
    public static final Setting<Double> LIZ_RANGE = SETTINGS.decimal("pistols", "lizRange",
            KidBalance.LIZ_RANGE, 1, 128, "Range in blocks. Also for dual shots.");
    public static final Setting<Double> LIZ_SPREAD = SETTINGS.decimal("pistols", "lizSpread",
            KidBalance.LIZ_SPREAD, 0, 45, "Spread in degrees (0 = perfectly accurate). Also for dual shots.");
    public static final Setting<Double> DUAL_SHOT_MULTIPLIER = SETTINGS.decimal("pistols", "dualShotMultiplier",
            KidBalance.DUAL_SHOT_MULTIPLIER, 0, 100, "Dual shot damage, as a multiple of Liz's.");
    public static final Setting<Integer> DUAL_SHOT_WINDOW = SETTINGS.integer("pistols", "dualShotWindow",
            KidBalance.DUAL_SHOT_WINDOW, 0, 20, "Left and right shots at most this many ticks apart make a dual shot.");
    public static final Setting<Double> HEADSHOT_MULTIPLIER = SETTINGS.decimal("pistols", "headshotMultiplier",
            KidBalance.HEADSHOT_MULTIPLIER, 1, 100, "Damage multiplier for headshots.");
    public static final Setting<Double> HEADSHOT_MARGIN = SETTINGS.decimal("pistols", "headshotMargin",
            KidBalance.HEADSHOT_MARGIN, 0, 4, "The head starts this many blocks below the eyes.");
    public static final Setting<Double> RECOIL_SINGLE = SETTINGS.decimal("pistols", "recoil",
            KidBalance.RECOIL_SINGLE, 0, 45, "Camera kick per shot in degrees; doubled for dual shots.");

    private static Setting<Integer> cost(String skill, int defaultValue) {
        return SETTINGS.integer("skills", skill + "Cost", defaultValue, 0, MANA_LIMIT, "Mana cost.");
    }

    private static Setting<Integer> cooldown(String skill, int defaultValue) {
        return SETTINGS.integer("skills", skill + "Cooldown", defaultValue, 0, KidBalance.SKILL_COOLDOWN_LIMIT,
                "Cooldown in ticks (20 = 1 second).");
    }

    private ServerConfig() {}
}
