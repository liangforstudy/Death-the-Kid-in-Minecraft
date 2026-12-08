package com.liangforstudy.deaththekid.platform;

import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Supplier;

/**
 * Registers the mod's game objects under the {@code deaththekid} namespace. Call only from the
 * static initialisers of the {@code registry/} classes, which {@code ModRegistries.init()} loads
 * before the loader's registration runs. The returned supplier resolves once registries are built.
 */
public interface PlatformRegistry {

    <T, I extends T> Supplier<I> register(ResourceKey<? extends Registry<T>> registry, String name, Supplier<I> factory);

    default <I extends Item> Supplier<I> item(String name, Supplier<I> factory) {
        return register(Registries.ITEM, name, factory);
    }

    default <I extends Block> Supplier<I> block(String name, Supplier<I> factory) {
        return register(Registries.BLOCK, name, factory);
    }

    default <I extends BlockEntityType<?>> Supplier<I> blockEntity(String name, Supplier<I> factory) {
        return register(Registries.BLOCK_ENTITY_TYPE, name, factory);
    }

    default <I extends EntityType<?>> Supplier<I> entity(String name, Supplier<I> factory) {
        return register(Registries.ENTITY_TYPE, name, factory);
    }

    default <I extends SoundEvent> Supplier<I> sound(String name, Supplier<I> factory) {
        return register(Registries.SOUND_EVENT, name, factory);
    }

    default <I extends ParticleType<?>> Supplier<I> particle(String name, Supplier<I> factory) {
        return register(Registries.PARTICLE_TYPE, name, factory);
    }

    default <I extends MenuType<?>> Supplier<I> menu(String name, Supplier<I> factory) {
        return register(Registries.MENU, name, factory);
    }

    default <I extends MobEffect> Supplier<I> mobEffect(String name, Supplier<I> factory) {
        return register(Registries.MOB_EFFECT, name, factory);
    }

    default <I extends CreativeModeTab> Supplier<I> creativeTab(String name, Supplier<I> factory) {
        return register(Registries.CREATIVE_MODE_TAB, name, factory);
    }
}
