package com.liangforstudy.deaththekid.platform.forge;

import com.liangforstudy.deaththekid.DeathTheKid;
import com.liangforstudy.deaththekid.platform.PlatformRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/** {@link PlatformRegistry} with one Forge DeferredRegister per vanilla registry, attached to the mod bus at once. */
public final class ForgeRegistry implements PlatformRegistry {
    private final Map<ResourceKey<?>, DeferredRegister<?>> registers = new LinkedHashMap<>();
    private boolean attached;

    @Override
    @SuppressWarnings("unchecked")
    public <T, I extends T> Supplier<I> register(ResourceKey<? extends Registry<T>> registry, String name, Supplier<I> factory) {
        if (attached) throw new IllegalStateException("Too late to register " + name + ": add it to a registry/ class loaded by ModRegistries.init()");
        DeferredRegister<T> register = (DeferredRegister<T>) registers.computeIfAbsent(registry,
                key -> DeferredRegister.create(registry, DeathTheKid.MOD_ID));
        return register.register(name, factory);
    }

    /** Hands every DeferredRegister to the mod bus. Call once, after ModRegistries.init(). */
    void attach(IEventBus modBus) {
        registers.values().forEach(register -> register.register(modBus));
        attached = true;
    }
}
