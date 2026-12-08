package com.liangforstudy.deaththekid.weapon;

import com.liangforstudy.deaththekid.DeathTheKid;
import com.liangforstudy.deaththekid.config.ServerConfig;
import com.liangforstudy.deaththekid.data.KidData;
import com.liangforstudy.deaththekid.platform.Platform;
import com.liangforstudy.deaththekid.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/** Server side of shooting: the clicks' packet and {@code /dtk fire} both end in {@link #pull}. */
public final class Shooter {
    /** Ignores armor, so damage is exact; credited to the player. */
    public static final ResourceKey<DamageType> SOUL_BULLET =
            ResourceKey.create(Registries.DAMAGE_TYPE, DeathTheKid.id("soul_bullet"));

    /** What a shot hit; {@code target} is null for a miss. */
    public record Hit(Entity target, double damage, boolean headshot) {
        @Override
        public String toString() {
            if (target == null) return "miss";
            return "hit " + BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()) + " " + damage + (headshot ? " headshot" : "");
        }
    }

    /** Fires if the server's checks allow it: alive, pistols in hand, pistol not broken, fire interval over. */
    public static Optional<Hit> pull(Player player, Trigger trigger) {
        if (!(player.level() instanceof ServerLevel level)) return Optional.empty();
        if (!player.isAlive() || player.isSpectator() || !Pistols.areDrawn(player)) return Optional.empty();
        Optional<KidData> maybe = Platform.kidData(player);
        if (maybe.isEmpty()) return Optional.empty();
        KidData data = maybe.get();
        return PistolRules.pull(trigger, data.getLizHealth() > 0, data.getPattyHealth() > 0,
                        data.gun(), level.getServer().getTickCount())
                .map(shot -> fireAlong(level, player, shot, spread(player.getLookAngle(), shot.spread(), player.getRandom())));
    }

    /** Traces one shot from the player's eyes and damages what it hits first. */
    public static Hit fireAlong(ServerLevel level, Player player, Shot shot, Vec3 direction) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(direction.scale(shot.range()));
        HitResult block = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (block.getType() != HitResult.Type.MISS) end = block.getLocation();

        AABB path = new AABB(eye, end).inflate(1);
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(player, eye, end, path,
                entity -> canHit(player, entity), eye.distanceToSqr(end));
        Hit hit = new Hit(null, 0, false);
        if (entityHit != null) {
            end = entityHit.getLocation();
            hit = damage(level, player, shot, entityHit.getEntity(), end);
        }
        effects(level, player, shot, eye, end, hit);
        return hit;
    }

    private static boolean canHit(Player player, Entity entity) {
        if (entity.isSpectator() || !entity.isAlive() || !entity.isPickable()) return false;
        if (entity instanceof Player other) return player.canHarmPlayer(other);
        if (entity instanceof TamableAnimal pet && pet.isOwnedBy(player)) return false;
        return entity instanceof EnderDragonPart || (entity instanceof LivingEntity && !(entity instanceof ArmorStand));
    }

    private static Hit damage(ServerLevel level, Player player, Shot shot, Entity target, Vec3 point) {
        boolean headshot = target instanceof LivingEntity && point.y > target.getEyeY() - ServerConfig.HEADSHOT_MARGIN.get();
        double damage = shot.damage() * (headshot ? ServerConfig.HEADSHOT_MULTIPLIER.get() : 1);
        // Vanilla makes a hurt mob immune for half a second, longer than the fire intervals.
        if (target instanceof LivingEntity living) living.invulnerableTime = 0;
        var type = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(SOUL_BULLET);
        target.hurt(new DamageSource(type, player), (float) damage);
        return new Hit(target, damage, headshot);
    }

    /** Placeholder effects until the art pass (Phase K). */
    private static void effects(ServerLevel level, Player player, Shot shot, Vec3 from, Vec3 to, Hit hit) {
        Vec3 path = to.subtract(from);
        double length = path.length();
        Vec3 step = path.normalize();
        for (double d = 1.5; d < length; d += 2) {
            Vec3 p = from.add(step.scale(d));
            level.sendParticles(ParticleTypes.CRIT, p.x, p.y - 0.1, p.z, 1, 0, 0, 0, 0);
        }
        level.sendParticles(ParticleTypes.SMOKE, to.x, to.y, to.z, 3, 0.05, 0.05, 0.05, 0.01);
        SoundEvent sound = (switch (shot.trigger()) {
            case LEFT -> ModSounds.PATTY_SHOT;
            case RIGHT -> ModSounds.LIZ_SHOT;
            case BOTH -> ModSounds.DUAL_SHOT;
        }).get();
        level.playSound(null, from.x, from.y, from.z, sound, SoundSource.PLAYERS, 1, 1);
        if (hit.headshot()) level.playSound(null, from.x, from.y, from.z, ModSounds.HEADSHOT_BELL.get(), SoundSource.PLAYERS, 1, 1);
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

    private Shooter() {}
}
