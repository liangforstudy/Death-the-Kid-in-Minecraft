package com.liangforstudy.deaththekid.registry;

import com.liangforstudy.deaththekid.data.SoulTier;
import com.liangforstudy.deaththekid.item.KishinSoulItem;
import com.liangforstudy.deaththekid.item.PistolItem;
import com.liangforstudy.deaththekid.item.ShinigamiPactItem;
import com.liangforstudy.deaththekid.platform.Platform;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

public final class ModItems {
    private static final List<Supplier<? extends Item>> ALL = new ArrayList<>();
    /** Every item a player can own freely, in registration order (the creative tab lists them like this). */
    public static final List<Supplier<? extends Item>> ENTRIES = Collections.unmodifiableList(ALL);

    public static final Supplier<ShinigamiPactItem> SHINIGAMI_PACT = register("shinigami_pact",
            () -> new ShinigamiPactItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final Supplier<KishinSoulItem> MINOR_KISHIN_SOUL = register("minor_kishin_soul",
            () -> new KishinSoulItem(SoulTier.MINOR, new Item.Properties()));
    public static final Supplier<KishinSoulItem> CORRUPTED_KISHIN_SOUL = register("corrupted_kishin_soul",
            () -> new KishinSoulItem(SoulTier.CORRUPTED, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final Supplier<KishinSoulItem> ELITE_KISHIN_SOUL = register("elite_kishin_soul",
            () -> new KishinSoulItem(SoulTier.ELITE, new Item.Properties().rarity(Rarity.RARE)));
    public static final Supplier<KishinSoulItem> BOSS_KISHIN_SOUL = register("boss_kishin_soul",
            () -> new KishinSoulItem(SoulTier.BOSS, new Item.Properties().rarity(Rarity.EPIC)));

    // Not in ENTRIES: only a contract gives the pistols (weapon/Pistols).
    public static final Supplier<PistolItem> LIZ_PISTOL = Platform.registry().item("liz_pistol",
            () -> new PistolItem("tooltip.deaththekid.liz_pistol", new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    public static final Supplier<PistolItem> PATTY_PISTOL = Platform.registry().item("patty_pistol",
            () -> new PistolItem("tooltip.deaththekid.patty_pistol", new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    private static <I extends Item> Supplier<I> register(String name, Supplier<I> factory) {
        Supplier<I> item = Platform.registry().item(name, factory);
        ALL.add(item);
        return item;
    }

    public static Item soulFor(SoulTier tier) {
        return switch (tier) {
            case MINOR -> MINOR_KISHIN_SOUL.get();
            case CORRUPTED -> CORRUPTED_KISHIN_SOUL.get();
            case ELITE -> ELITE_KISHIN_SOUL.get();
            case BOSS -> BOSS_KISHIN_SOUL.get();
        };
    }

    /** Loads the class, which registers everything above. */
    static void init() {}

    private ModItems() {}
}
