package com.liangforstudy.deaththekid.data;

import com.liangforstudy.deaththekid.config.ServerConfig;
import com.liangforstudy.deaththekid.skill.Skill;
import com.liangforstudy.deaththekid.weapon.GunState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;

/**
 * Everything the mod tracks per player. Lives on the player as a Forge capability,
 * is saved with the player, survives death, and is synced to the owning client.
 */
public class KidData {
    // Soul Wavelength
    private float mana = KidBalance.baseMaxMana();
    private int maxMana = KidBalance.baseMaxMana();
    private int soulsAbsorbed;

    // Progression
    private int sanzuLines;
    private boolean contracted;
    private boolean pactGiven;
    private WeaponForm form = WeaponForm.NONE;

    // Combat state
    private boolean meisterMode;
    private StyleRank rank = StyleRank.D;
    private int combo;
    /** -100 = all weight on the left, +100 = all on the right, 0 = perfect symmetry. */
    private float symmetry;

    // Liz (right hand) and Patty (left hand)
    private float lizHealth = KidBalance.PISTOL_MAX_HEALTH;
    private float pattyHealth = KidBalance.PISTOL_MAX_HEALTH;

    // Shibusen missions and boss clues
    private final int[] missionProgress = new int[KidBalance.MISSION_COUNT];
    private int missionsAccepted; // bitmask
    private int missionsCompleted; // bitmask
    private int cluesFound; // bitmask

    // Meister skills: ticks left, by Skill ordinal
    private final int[] cooldowns = new int[Skill.values().length];
    /** Server tick of the last accepted cast packet. Not saved. */
    private int lastCastTick = -1;

    /** Fire timing. Not saved. */
    private final GunState gun = new GunState();

    private boolean dirty = true;
    private boolean cooldownsDirty;

    // ---- Mana ----

    public float getMana() { return mana; }

    public void setMana(float value) {
        float clamped = Mth.clamp(value, 0, maxMana);
        if (clamped != mana) {
            mana = clamped;
            markDirty();
        }
    }

    public void addMana(float amount) { setMana(mana + amount); }

    /** Spends mana if there is enough. Returns false and spends nothing otherwise. */
    public boolean trySpendMana(float amount) {
        if (mana < amount) return false;
        setMana(mana - amount);
        return true;
    }

    public int getMaxMana() { return maxMana; }

    public void setMaxMana(int value) {
        int clamped = Mth.clamp(value, KidBalance.baseMaxMana(), KidBalance.manaCap());
        if (clamped != maxMana) {
            maxMana = clamped;
            mana = Math.min(mana, maxMana);
            markDirty();
        }
    }

    /** Raises max mana up to the hard cap. Returns how much was actually added. */
    public int addMaxMana(int amount) {
        int before = maxMana;
        setMaxMana(maxMana + amount);
        return maxMana - before;
    }

    public boolean isAtManaCap() { return maxMana >= KidBalance.manaCap(); }

    /** Result of absorbing souls: how many were used up and how much max mana they added. */
    public record Absorbed(int souls, int maxManaGained) {}

    /**
     * Absorbs up to {@code wanted} souls of one tier, one at a time, stopping at the mana cap.
     * Souls that would add nothing are not used. Does not change current mana.
     */
    public Absorbed absorbSouls(SoulTier tier, int wanted) {
        int souls = 0;
        int gained = 0;
        while (souls < wanted && !isAtManaCap()) {
            gained += addMaxMana(tier.maxManaBonus());
            souls++;
        }
        if (souls > 0) addSoulsAbsorbed(souls);
        return new Absorbed(souls, gained);
    }

    public int getSoulsAbsorbed() { return soulsAbsorbed; }

    public void addSoulsAbsorbed(int count) {
        soulsAbsorbed += count;
        markDirty();
    }

    // ---- Progression ----

    public int getSanzuLines() { return sanzuLines; }

    public void setSanzuLines(int lines) {
        int clamped = Mth.clamp(lines, 0, KidBalance.MAX_SANZU_LINES);
        if (clamped != sanzuLines) {
            sanzuLines = clamped;
            markDirty();
        }
    }

    public boolean isContracted() { return contracted; }

    public void setContracted(boolean value) {
        if (value != contracted) {
            contracted = value;
            if (!value) form = WeaponForm.NONE; // no contract, no Liz and Patty
            markDirty();
        }
    }

    /** Whether the player has been given their first Shinigami Pact. */
    public boolean isPactGiven() { return pactGiven; }

    public void setPactGiven(boolean value) {
        if (value != pactGiven) {
            pactGiven = value;
            markDirty();
        }
    }

    public WeaponForm getForm() { return form; }

    public void setForm(WeaponForm value) {
        if (value != form) {
            form = value;
            markDirty();
        }
    }

    public GunState gun() { return gun; }

    // ---- Combat ----

    public boolean isMeisterMode() { return meisterMode; }

    public void setMeisterMode(boolean value) {
        if (value != meisterMode) {
            meisterMode = value;
            markDirty();
        }
    }

    public StyleRank getRank() { return rank; }

    public void setRank(StyleRank value) {
        if (value != rank) {
            rank = value;
            markDirty();
        }
    }

    public int getCombo() { return combo; }

    public void setCombo(int value) {
        int clamped = Math.max(0, value);
        if (clamped != combo) {
            combo = clamped;
            markDirty();
        }
    }

    public void resetCombo() {
        setCombo(0);
        setRank(StyleRank.D);
    }

    public float getSymmetry() { return symmetry; }

    public void setSymmetry(float value) {
        float clamped = Mth.clamp(value, -100, 100);
        if (clamped != symmetry) {
            symmetry = clamped;
            markDirty();
        }
    }

    // ---- Pistols ----

    public float getLizHealth() { return lizHealth; }

    public void setLizHealth(float value) {
        float clamped = Mth.clamp(value, 0, KidBalance.PISTOL_MAX_HEALTH);
        if (clamped != lizHealth) {
            lizHealth = clamped;
            markDirty();
        }
    }

    public float getPattyHealth() { return pattyHealth; }

    public void setPattyHealth(float value) {
        float clamped = Mth.clamp(value, 0, KidBalance.PISTOL_MAX_HEALTH);
        if (clamped != pattyHealth) {
            pattyHealth = clamped;
            markDirty();
        }
    }

    /** Blocking and parrying wear both pistols evenly. */
    public void wearPistolsSymmetrically(float totalWear) {
        setLizHealth(lizHealth - totalWear / 2f);
        setPattyHealth(pattyHealth - totalWear / 2f);
    }

    public boolean isLizLow() { return lizHealth < ServerConfig.PISTOL_WARNING_THRESHOLD.get(); }

    public boolean isPattyLow() { return pattyHealth < ServerConfig.PISTOL_WARNING_THRESHOLD.get(); }

    // ---- Missions and clues ----

    public int getMissionProgress(int mission) { return missionProgress[mission]; }

    public void setMissionProgress(int mission, int value) {
        int clamped = Math.max(0, value);
        if (missionProgress[mission] != clamped) {
            missionProgress[mission] = clamped;
            markDirty();
        }
    }

    public boolean isMissionAccepted(int mission) { return (missionsAccepted & (1 << mission)) != 0; }

    public void setMissionAccepted(int mission, boolean value) {
        int updated = value ? missionsAccepted | (1 << mission) : missionsAccepted & ~(1 << mission);
        if (updated != missionsAccepted) {
            missionsAccepted = updated;
            markDirty();
        }
    }

    public boolean isMissionCompleted(int mission) { return (missionsCompleted & (1 << mission)) != 0; }

    public void setMissionCompleted(int mission, boolean value) {
        int updated = value ? missionsCompleted | (1 << mission) : missionsCompleted & ~(1 << mission);
        if (updated != missionsCompleted) {
            missionsCompleted = updated;
            markDirty();
        }
    }

    public boolean hasClue(int clue) { return (cluesFound & (1 << clue)) != 0; }

    public void addClue(int clue) {
        int updated = cluesFound | (1 << clue);
        if (updated != cluesFound) {
            cluesFound = updated;
            markDirty();
        }
    }

    // ---- Skill cooldowns ----

    /** Ticks until the skill can be cast again; 0 = ready. */
    public int getCooldown(Skill skill) { return cooldowns[skill.ordinal()]; }

    public void setCooldown(Skill skill, int ticks) {
        int clamped = Mth.clamp(ticks, 0, KidBalance.SKILL_COOLDOWN_LIMIT);
        if (clamped != cooldowns[skill.ordinal()]) {
            cooldowns[skill.ordinal()] = clamped;
            cooldownsDirty = true;
        }
    }

    public void resetCooldowns() {
        for (Skill skill : Skill.values()) setCooldown(skill, 0);
    }

    /** One tick passes. Runs on both sides, so it never needs a sync. */
    public void tickCooldowns() {
        for (int i = 0; i < cooldowns.length; i++) {
            if (cooldowns[i] > 0) cooldowns[i]--;
        }
    }

    /** Ticks left per skill in slot order, for the sync packet. */
    public int[] cooldownTicks() { return cooldowns.clone(); }

    /** Takes over the server's values (client side). */
    public void loadCooldowns(int[] ticks) {
        for (int i = 0; i < cooldowns.length; i++) {
            cooldowns[i] = i < ticks.length ? Mth.clamp(ticks[i], 0, KidBalance.SKILL_COOLDOWN_LIMIT) : 0;
        }
    }

    /** True for the first cast packet in a server tick, false for any more in the same tick. */
    public boolean claimCastTick(int serverTick) {
        if (serverTick == lastCastTick) return false;
        lastCastTick = serverTick;
        return true;
    }

    // ---- Sync bookkeeping ----

    public boolean isDirty() { return dirty; }

    public void markDirty() { dirty = true; }

    /** The full data was synced, cooldowns included. */
    public void clearDirty() {
        dirty = false;
        cooldownsDirty = false;
    }

    /** A cooldown was set since the last sync. */
    public boolean areCooldownsDirty() { return cooldownsDirty; }

    public void clearCooldownsDirty() { cooldownsDirty = false; }

    // ---- Persistence ----

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("Mana", mana);
        tag.putInt("MaxMana", maxMana);
        tag.putInt("SoulsAbsorbed", soulsAbsorbed);
        tag.putInt("SanzuLines", sanzuLines);
        tag.putBoolean("Contracted", contracted);
        tag.putBoolean("PactGiven", pactGiven);
        tag.putString("Form", form.id());
        tag.putBoolean("MeisterMode", meisterMode);
        tag.putInt("Rank", rank.ordinal());
        tag.putInt("Combo", combo);
        tag.putFloat("Symmetry", symmetry);
        tag.putFloat("LizHealth", lizHealth);
        tag.putFloat("PattyHealth", pattyHealth);
        tag.putIntArray("MissionProgress", missionProgress.clone());
        tag.putInt("MissionsAccepted", missionsAccepted);
        tag.putInt("MissionsCompleted", missionsCompleted);
        tag.putInt("CluesFound", cluesFound);
        CompoundTag cooldownTag = new CompoundTag();
        for (Skill skill : Skill.values()) cooldownTag.putInt(skill.id(), getCooldown(skill));
        tag.put("Cooldowns", cooldownTag);
        return tag;
    }

    public void load(CompoundTag tag) {
        maxMana = tag.contains("MaxMana")
                ? Mth.clamp(tag.getInt("MaxMana"), KidBalance.baseMaxMana(), KidBalance.manaCap())
                : KidBalance.baseMaxMana();
        mana = tag.contains("Mana") ? Mth.clamp(tag.getFloat("Mana"), 0, maxMana) : maxMana;
        soulsAbsorbed = tag.getInt("SoulsAbsorbed");
        sanzuLines = Mth.clamp(tag.getInt("SanzuLines"), 0, KidBalance.MAX_SANZU_LINES);
        contracted = tag.getBoolean("Contracted");
        pactGiven = tag.getBoolean("PactGiven");
        form = contracted ? WeaponForm.byId(tag.getString("Form")) : WeaponForm.NONE;
        meisterMode = tag.getBoolean("MeisterMode");
        rank = StyleRank.byOrdinal(tag.getInt("Rank"));
        combo = tag.getInt("Combo");
        symmetry = tag.getFloat("Symmetry");
        lizHealth = tag.contains("LizHealth") ? tag.getFloat("LizHealth") : KidBalance.PISTOL_MAX_HEALTH;
        pattyHealth = tag.contains("PattyHealth") ? tag.getFloat("PattyHealth") : KidBalance.PISTOL_MAX_HEALTH;
        int[] savedProgress = tag.getIntArray("MissionProgress");
        for (int i = 0; i < missionProgress.length; i++) {
            missionProgress[i] = i < savedProgress.length ? savedProgress[i] : 0;
        }
        missionsAccepted = tag.getInt("MissionsAccepted");
        missionsCompleted = tag.getInt("MissionsCompleted");
        cluesFound = tag.getInt("CluesFound");
        CompoundTag cooldownTag = tag.getCompound("Cooldowns");
        for (Skill skill : Skill.values()) {
            cooldowns[skill.ordinal()] = Mth.clamp(cooldownTag.getInt(skill.id()), 0, KidBalance.SKILL_COOLDOWN_LIMIT);
        }
        markDirty();
    }

    /**
     * Copies data onto the new player entity after death or returning from the End.
     * Permanent progress and skill cooldowns always carry over. After a death, combat state resets and
     * mana refills.
     */
    public void copyFrom(KidData other, boolean wasDeath) {
        load(other.save());
        if (wasDeath) {
            meisterMode = false;
            rank = StyleRank.D;
            combo = 0;
            symmetry = 0;
            mana = maxMana;
            // "Intact Symmetry" (16 kills without taking damage) cannot survive a death.
            missionProgress[0] = 0;
        }
        markDirty();
    }
}
