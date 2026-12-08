package com.liangforstudy.deaththekid.registry;

import com.liangforstudy.deaththekid.DeathTheKid;
import com.liangforstudy.deaththekid.platform.Platform;
import net.minecraft.sounds.SoundEvent;

import java.util.function.Supplier;

/** sounds.json plays vanilla sounds for these until the real files arrive (Phase K). */
public final class ModSounds {

    public static final Supplier<SoundEvent> PATTY_SHOT = register("weapon.patty.shot");
    public static final Supplier<SoundEvent> LIZ_SHOT = register("weapon.liz.shot");
    public static final Supplier<SoundEvent> DUAL_SHOT = register("weapon.dual_shot");
    public static final Supplier<SoundEvent> HEADSHOT_BELL = register("weapon.headshot_bell");

    private static Supplier<SoundEvent> register(String name) {
        return Platform.registry().sound(name, () -> SoundEvent.createVariableRangeEvent(DeathTheKid.id(name)));
    }

    /** Loads the class, which registers everything above. */
    static void init() {}

    private ModSounds() {}
}
