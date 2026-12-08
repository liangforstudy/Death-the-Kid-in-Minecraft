package com.liangforstudy.deaththekid.weapon;

import java.util.Optional;

/** Which trigger was pulled: left click is Patty, right click is Liz. */
public enum Trigger {
    LEFT, RIGHT, BOTH;

    public static Optional<Trigger> byIndex(int index) {
        return index >= 0 && index < values().length ? Optional.of(values()[index]) : Optional.empty();
    }
}
