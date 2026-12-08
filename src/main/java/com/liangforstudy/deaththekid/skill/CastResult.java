package com.liangforstudy.deaththekid.skill;

/** Outcome of trying to cast a skill. Everything but {@link #SUCCESS} is a refusal that changes nothing. */
public enum CastResult {
    SUCCESS("success"),
    /** Dead or spectating. */
    NOT_ALLOWED("not_allowed"),
    NOT_IN_MEISTER_MODE("not_in_meister_mode"),
    LOCKED("locked"),
    ON_COOLDOWN("on_cooldown"),
    NOT_ENOUGH_MANA("not_enough_mana");

    private final String id;

    CastResult(String id) {
        this.id = id;
    }

    public String id() { return id; }

    /** Action-bar text for a refusal; its one placeholder is the skill's name. */
    public String messageKey() { return "message.deaththekid.skill." + id; }
}
