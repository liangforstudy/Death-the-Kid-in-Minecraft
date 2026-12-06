package com.liangforstudy.deaththekid.client;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;

/**
 * Switches to third person when Meister Mode turns on and back to the previous perspective
 * when it turns off. Driven by the synced data, so it follows the server's decision.
 * Tracks the last known state itself, because the client player (and its data) is replaced
 * on respawn and dimension change.
 */
public final class MeisterCamera {
    private static final PerspectiveMemory<CameraType> MEMORY = new PerspectiveMemory<>();
    private static boolean lastMeisterMode;

    public static void update(boolean meisterMode) {
        if (meisterMode == lastMeisterMode) return;
        lastMeisterMode = meisterMode;
        var options = Minecraft.getInstance().options;
        CameraType current = options.getCameraType();
        options.setCameraType(meisterMode
                ? MEMORY.enter(current, CameraType.THIRD_PERSON_BACK)
                : MEMORY.exit(current));
    }

    /** Called on disconnect, so the next world starts fresh. */
    public static void reset() {
        lastMeisterMode = false;
        MEMORY.clear();
    }

    private MeisterCamera() {}
}
