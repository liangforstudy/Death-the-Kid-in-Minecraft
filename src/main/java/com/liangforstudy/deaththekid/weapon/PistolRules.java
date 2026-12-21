package com.liangforstudy.deaththekid.weapon;

import com.liangforstudy.deaththekid.config.ServerConfig;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/**
 * When the pistols may fire and how hard (docs/spec.md, Phase D). Plain game logic: the server
 * decides with it, and the client predicts with it to time its packets and the recoil.
 */
public final class PistolRules {

    /**
     * Pulls a trigger at tick {@code now}. Returns the shot and starts the fire interval, or empty.
     *
     * <p>A single shot fires at once. If the other trigger follows within the dual-shot window, the
     * second shot completes a dual shot: it deals what the first is missing to the full dual damage.
     */
    public static Optional<Shot> pull(Trigger trigger, boolean lizWorks, boolean pattyWorks, GunState gun, int now) {
        if (trigger == Trigger.BOTH && !lizWorks) trigger = Trigger.LEFT;
        else if (trigger == Trigger.BOTH && !pattyWorks) trigger = Trigger.RIGHT;
        if (trigger == Trigger.LEFT && !pattyWorks) return Optional.empty();
        if (trigger == Trigger.RIGHT && !lizWorks) return Optional.empty();

        boolean inWindow = gun.lastSingle != null && now - gun.lastSingleTick <= ServerConfig.DUAL_SHOT_WINDOW.get();
        boolean otherHand = inWindow && lizWorks && pattyWorks && trigger != gun.lastSingle;
        if (trigger == Trigger.BOTH || otherHand) return dual(inWindow ? gun.lastSingle : null, gun, now);

        boolean left = trigger == Trigger.LEFT;
        if (now < (left ? gun.pattyReadyAt : gun.lizReadyAt)) return Optional.empty();
        if (left) gun.pattyReadyAt = now + ServerConfig.PATTY_FIRE_INTERVAL.get();
        else gun.lizReadyAt = now + ServerConfig.LIZ_FIRE_INTERVAL.get();
        gun.lastSingle = trigger;
        gun.lastSingleTick = now;
        return Optional.of(new Shot(trigger, damage(trigger),
                (left ? ServerConfig.PATTY_RANGE : ServerConfig.LIZ_RANGE).get(),
                (left ? ServerConfig.PATTY_SPREAD : ServerConfig.LIZ_SPREAD).get(),
                ServerConfig.RECOIL_SINGLE.get()));
    }

    /** {@code first}: the single shot this one completes, or null for both triggers at once. */
    private static Optional<Shot> dual(Trigger first, GunState gun, int now) {
        boolean pattyReady = first == Trigger.LEFT || now >= gun.pattyReadyAt;
        boolean lizReady = first == Trigger.RIGHT || now >= gun.lizReadyAt;
        if (!pattyReady || !lizReady) return Optional.empty();
        gun.pattyReadyAt = gun.lizReadyAt = now + ServerConfig.LIZ_FIRE_INTERVAL.get();
        gun.lastSingle = null;
        double full = ServerConfig.LIZ_DAMAGE.get() * ServerConfig.DUAL_SHOT_MULTIPLIER.get();
        double recoil = ServerConfig.RECOIL_SINGLE.get();
        return Optional.of(new Shot(Trigger.BOTH,
                first == null ? full : Math.max(0, full - damage(first)),
                ServerConfig.LIZ_RANGE.get(), ServerConfig.LIZ_SPREAD.get(),
                first == null ? recoil * 2 : recoil));
    }

    private static double damage(Trigger single) {
        return (single == Trigger.LEFT ? ServerConfig.PATTY_DAMAGE : ServerConfig.LIZ_DAMAGE).get();
    }

    /** A random direction at most {@code degrees} away from {@code look}. */
    static Vec3 spread(Vec3 look, double degrees, RandomSource random) {
        double angle = Math.toRadians(degrees) * Math.sqrt(random.nextDouble());
        double turn = random.nextDouble() * Math.PI * 2;
        Vec3 side = look.cross(Math.abs(look.y) < 0.9 ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0)).normalize();
        Vec3 up = side.cross(look);
        return look.scale(Math.cos(angle))
                .add(side.scale(Math.sin(angle) * Math.cos(turn)))
                .add(up.scale(Math.sin(angle) * Math.sin(turn)));
    }

    private PistolRules() {}
}
