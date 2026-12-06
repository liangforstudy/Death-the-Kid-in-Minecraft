package com.liangforstudy.deaththekid;

import com.liangforstudy.deaththekid.platform.forge.ForgePlatform;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(DeathTheKid.MOD_ID)
public class DeathTheKid {
    public static final String MOD_ID = "deaththekid";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DeathTheKid() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        // Everything loader-specific is wired in platform/forge (docs/spec.md, Phase C2).
        ForgePlatform.init(modBus);
        modBus.addListener((FMLCommonSetupEvent event) -> LOGGER.info("Death the Kid loaded. Symmetry is order."));
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
