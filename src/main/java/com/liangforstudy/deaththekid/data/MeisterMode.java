package com.liangforstudy.deaththekid.data;

/**
 * Meister Mode rules (docs/spec.md, Phase C1). Plain game logic: no loader or client classes,
 * so it is unit-tested directly and ports unchanged.
 */
public final class MeisterMode {

    /** Number of skill slots; keys 1 to this number cast skills while Meister Mode is on. */
    public static final int SKILL_SLOTS = 5;

    public enum Result {
        TURNED_ON("message.deaththekid.meister.on"),
        TURNED_OFF("message.deaththekid.meister.off"),
        /** Turning it on needs the Shinigami Pact contract. */
        NO_CONTRACT("message.deaththekid.meister.no_contract"),
        /** Dead or spectating players can't change it. */
        NOT_ALLOWED("message.deaththekid.meister.not_allowed");

        private final String messageKey;

        Result(String messageKey) {
            this.messageKey = messageKey;
        }

        /** Translation key of the action-bar message shown for this result. */
        public String messageKey() {
            return messageKey;
        }

        public boolean changed() {
            return this == TURNED_ON || this == TURNED_OFF;
        }
    }

    /**
     * Toggles Meister Mode as the server does when the player presses the Meister Mode key.
     * Turning it off is always allowed for a living, non-spectating player; turning it on also
     * needs the contract.
     */
    public static Result toggle(KidData data, boolean alive, boolean spectator) {
        if (!alive || spectator) return Result.NOT_ALLOWED;
        if (data.isMeisterMode()) {
            data.setMeisterMode(false);
            return Result.TURNED_OFF;
        }
        if (!data.isContracted()) return Result.NO_CONTRACT;
        data.setMeisterMode(true);
        return Result.TURNED_ON;
    }

    /**
     * Which skill a hotbar key casts. {@code hotbarIndex} is 0-based (key 1 = index 0).
     * Returns the skill slot 1-5, or 0 when the key keeps its normal hotbar meaning.
     */
    public static int skillSlotForHotbarKey(boolean meisterMode, int hotbarIndex) {
        if (!meisterMode || hotbarIndex < 0 || hotbarIndex >= SKILL_SLOTS) return 0;
        return hotbarIndex + 1;
    }

    /** Scrolling the hotbar is blocked while Meister Mode is on. */
    public static boolean blocksHotbarScroll(boolean meisterMode) {
        return meisterMode;
    }

    private MeisterMode() {}
}
