package com.liangforstudy.deaththekid.skill;

import com.liangforstudy.deaththekid.config.ServerConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Skill 1: an instant burst that hurts and pushes away hostile mobs around the player. */
final class SoulBurst {

    static void cast(Player player) {
        if (!(player.level() instanceof ServerLevel level)) return;
        double radius = ServerConfig.SOUL_BURST_RADIUS.get();

        for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(radius),
                mob -> mob instanceof Enemy && mob.isAlive() && player.distanceToSqr(mob) <= radius * radius)) {
            Vec3 motion = mob.getDeltaMovement();
            // Magic: ignores armor, so the damage is exact, and still counts as the player's kill.
            if (!mob.hurt(level.damageSources().indirectMagic(player, player), ServerConfig.SOUL_BURST_DAMAGE.get().floatValue())) continue;
            // hurt() adds vanilla's own knockback; replace it with the skill's.
            mob.setDeltaMovement(motion);
            mob.knockback(ServerConfig.SOUL_BURST_KNOCKBACK.get(), player.getX() - mob.getX(), player.getZ() - mob.getZ());
        }

        // Placeholder effect until the art pass (Phase K).
        level.sendParticles(ParticleTypes.SOUL, player.getX(), player.getY(0.5), player.getZ(),
                40, radius / 2, 0.4, radius / 2, 0.05);
        level.playSound(null, player.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.0f, 0.6f);
    }

    private SoulBurst() {}
}
