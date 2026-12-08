package com.liangforstudy.deaththekid.platform.forge;

import com.liangforstudy.deaththekid.data.KidData;
import com.liangforstudy.deaththekid.network.ModPackets;
import com.liangforstudy.deaththekid.platform.Platform;
import com.liangforstudy.deaththekid.registry.ModRegistries;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/** Wires the mod into Forge. Called from the {@code @Mod} constructor. */
public final class ForgePlatform {

    public static void init(IEventBus modBus) {
        ForgeNetwork network = new ForgeNetwork(ModPackets.PROTOCOL_VERSION);
        ForgeRegistry registry = new ForgeRegistry();
        Platform.install(network, registry, new ForgePlayerData());

        ForgeConfig.init(modBus);
        ModRegistries.init();
        registry.attach(modBus);

        modBus.addListener((RegisterCapabilitiesEvent event) -> event.register(KidData.class));
        modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(() -> ModPackets.register(network)));
        // Game events: ForgeCommonEvents and ForgeClientEvents (@Mod.EventBusSubscriber).
    }

    private ForgePlatform() {}
}
