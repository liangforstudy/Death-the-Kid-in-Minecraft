package com.liangforstudy.deaththekid.registry;

import com.liangforstudy.deaththekid.DeathTheKid;
import com.liangforstudy.deaththekid.platform.Platform;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;

import java.util.function.Supplier;

public final class ModCreativeTabs {

    public static final Supplier<CreativeModeTab> MAIN = Platform.registry().creativeTab("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + DeathTheKid.MOD_ID))
                    .icon(() -> ModItems.SHINIGAMI_PACT.get().getDefaultInstance())
                    .displayItems((params, output) -> ModItems.ENTRIES
                            .forEach(item -> output.accept(item.get())))
                    .build());

    /** Loads the class, which registers everything above. */
    static void init() {}

    private ModCreativeTabs() {}
}
