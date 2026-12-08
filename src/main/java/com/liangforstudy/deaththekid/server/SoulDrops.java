package com.liangforstudy.deaththekid.server;

import com.liangforstudy.deaththekid.config.ServerConfig;
import com.liangforstudy.deaththekid.data.KidBalance;
import com.liangforstudy.deaththekid.data.SoulTier;
import com.liangforstudy.deaththekid.registry.ModItems;
import com.liangforstudy.deaththekid.registry.ModTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Optional;

/** Kishin Soul drops (docs/spec.md, Phase B). The loader's death-drops hook calls {@link #rollDrop}. */
public final class SoulDrops {

    /** Monsters killed by a player can drop a Kishin Soul: 35%, or 100% x2 on a full-moon night. */
    public static Optional<ItemEntity> rollDrop(LivingEntity entity, DamageSource source) {
        Level level = entity.level();
        if (level.isClientSide || !(entity instanceof Enemy)) return Optional.empty();
        if (!(source.getEntity() instanceof Player)) return Optional.empty();

        boolean nightOfMadness = isNightOfMadness(level);
        if (level.random.nextFloat() >= KidBalance.soulDropChance(nightOfMadness)) return Optional.empty();

        int count = KidBalance.soulDropCount(nightOfMadness);
        ItemStack souls = new ItemStack(ModItems.soulFor(tierOf(entity)), count);
        ItemEntity drop = new ItemEntity(level, entity.getX(), entity.getY() + 0.5, entity.getZ(), souls);
        drop.setDefaultPickUpDelay();
        return Optional.of(drop);
    }

    /** The Night of Madness: night time during a full moon (moon phase 0). */
    public static boolean isNightOfMadness(Level level) {
        return level.dimensionType().hasSkyLight() && level.isNight() && level.getMoonPhase() == 0;
    }

    /**
     * Tags always win; the 40-max-health elite rule only applies to monsters on no list.
     * (Design call made by Claude, not from the original spec: an explicit tag is a deliberate
     * choice, so e.g. hoglins in corrupted_soul_mobs drop Corrupted souls despite 40 health.)
     */
    public static SoulTier tierOf(LivingEntity entity) {
        var type = entity.getType();
        if (type.is(ModTags.LOADER_BOSSES) || type.is(ModTags.BOSS_SOUL_MOBS)) return SoulTier.BOSS;
        if (type.is(ModTags.ELITE_SOUL_MOBS)) return SoulTier.ELITE;
        if (type.is(ModTags.CORRUPTED_SOUL_MOBS)) return SoulTier.CORRUPTED;
        if (entity.getMaxHealth() >= ServerConfig.ELITE_HEALTH_THRESHOLD.get()) return SoulTier.ELITE;
        return SoulTier.MINOR;
    }

    private SoulDrops() {}
}
