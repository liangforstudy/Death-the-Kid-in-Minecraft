package com.liangforstudy.deaththekid.registry;

import com.liangforstudy.deaththekid.DeathTheKid;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

public final class ModTags {
    /** Monsters that drop Corrupted Kishin Souls. Datapacks can add to this. */
    public static final TagKey<EntityType<?>> CORRUPTED_SOUL_MOBS =
            TagKey.create(Registries.ENTITY_TYPE, DeathTheKid.id("corrupted_soul_mobs"));

    /** Monsters that drop Elite Kishin Souls. Datapacks can add to this. */
    public static final TagKey<EntityType<?>> ELITE_SOUL_MOBS =
            TagKey.create(Registries.ENTITY_TYPE, DeathTheKid.id("elite_soul_mobs"));

    /**
     * The loader's shared boss tag ({@code forge:bosses}; Fabric uses {@code c:bosses}). Built
     * by id so no loader class is imported; a Stonecutter switch picks the namespace per loader.
     */
    public static final TagKey<EntityType<?>> LOADER_BOSSES =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("forge", "bosses"));

    /** Monsters that drop Boss Kishin Souls, on top of the loader's bosses tag. */
    public static final TagKey<EntityType<?>> BOSS_SOUL_MOBS =
            TagKey.create(Registries.ENTITY_TYPE, DeathTheKid.id("boss_soul_mobs"));

    private ModTags() {}
}
