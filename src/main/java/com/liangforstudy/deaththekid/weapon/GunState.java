package com.liangforstudy.deaththekid.weapon;

/** Fire timing of one player's pistols, in ticks of whichever side keeps it. Not saved. */
public final class GunState {
    int pattyReadyAt;
    int lizReadyAt;
    /** The last single shot that could still become a dual shot, or null. */
    Trigger lastSingle;
    int lastSingleTick;
}
