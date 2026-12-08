package com.liangforstudy.deaththekid.platform.forge;

import com.liangforstudy.deaththekid.config.ClientConfig;
import com.liangforstudy.deaththekid.config.ServerConfig;
import com.liangforstudy.deaththekid.config.Setting;
import com.liangforstudy.deaththekid.config.SettingList;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;

import java.util.ArrayList;
import java.util.List;

/** Reads the mod's settings from Forge config files, and again whenever a file changes. */
public final class ForgeConfig {
    public static final ForgeConfig SERVER = new ForgeConfig(ServerConfig.SETTINGS);
    public static final ForgeConfig CLIENT = new ForgeConfig(ClientConfig.SETTINGS);

    private final ForgeConfigSpec spec;
    private final List<Runnable> readers = new ArrayList<>();

    private ForgeConfig(SettingList settings) {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        for (Setting<?> setting : settings.all()) bind(builder, setting);
        spec = builder.build();
    }

    public ForgeConfigSpec spec() { return spec; }

    static void init(IEventBus modBus) {
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, SERVER.spec);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, CLIENT.spec);
        modBus.addListener((ModConfigEvent.Loading event) -> read(event));
        modBus.addListener((ModConfigEvent.Reloading event) -> read(event));
        // The world closed: back to the defaults until the next one loads its own file.
        modBus.addListener((ModConfigEvent.Unloading event) -> {
            if (event.getConfig().getSpec() == SERVER.spec) ServerConfig.SETTINGS.resetAll();
        });
    }

    private static void read(ModConfigEvent event) {
        for (ForgeConfig config : List.of(SERVER, CLIENT)) {
            if (event.getConfig().getSpec() == config.spec) config.readers.forEach(Runnable::run);
        }
    }

    @SuppressWarnings("unchecked")
    private <T extends Comparable<T>> void bind(ForgeConfigSpec.Builder builder, Setting<T> setting) {
        builder.comment(setting.comment());
        Object def = setting.defaultValue();
        Object min = setting.min();
        Object max = setting.max();
        ForgeConfigSpec.ConfigValue<?> value;
        if (def instanceof Integer i) {
            value = builder.defineInRange(setting.path(), i.intValue(), ((Integer) min).intValue(), ((Integer) max).intValue());
        } else if (def instanceof Double d) {
            value = builder.defineInRange(setting.path(), d.doubleValue(), ((Double) min).doubleValue(), ((Double) max).doubleValue());
        } else if (def instanceof Boolean b) {
            value = builder.define(setting.path(), b.booleanValue());
        } else {
            throw new IllegalArgumentException("Unsupported config type: " + setting.path());
        }
        readers.add(() -> setting.set((T) value.get()));
    }
}
