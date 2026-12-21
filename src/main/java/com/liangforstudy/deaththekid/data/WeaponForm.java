package com.liangforstudy.deaththekid.data;

/** Where Liz and Patty are: not yet with the player, in the player's hands, or walking beside them. */
public enum WeaponForm {
    NONE("none"),
    PISTOL("pistol"),
    COMPANION("companion");

    private final String id;

    WeaponForm(String id) {
        this.id = id;
    }

    public String id() { return id; }

    /** Unknown names (old saves) give NONE. */
    public static WeaponForm byId(String id) {
        for (WeaponForm form : values()) if (form.id.equals(id)) return form;
        return NONE;
    }
}
