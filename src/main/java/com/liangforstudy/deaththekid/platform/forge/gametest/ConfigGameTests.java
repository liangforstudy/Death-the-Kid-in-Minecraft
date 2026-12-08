package com.liangforstudy.deaththekid.platform.forge.gametest;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.liangforstudy.deaththekid.DeathTheKid;
import com.liangforstudy.deaththekid.config.ServerConfig;
import com.liangforstudy.deaththekid.config.Setting;
import com.liangforstudy.deaththekid.platform.forge.ForgeConfig;
import com.liangforstudy.deaththekid.server.SoulDrops;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** The config files as Forge loads them (docs/spec.md, Phase C4). */
@GameTestHolder(DeathTheKid.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ConfigGameTests {
    private static final String EMPTY = "empty";

    @GameTest(template = EMPTY)
    public static void freshWorldLoadsTheConfigWithDefaults(GameTestHelper helper) {
        helper.assertTrue(ForgeConfig.SERVER.spec().isLoaded(), "the server config should be loaded");
        for (Setting<?> setting : ServerConfig.SETTINGS.all()) {
            helper.assertTrue(setting.isDefault(), setting.path() + " is " + setting.get());
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void outOfRangeValuesInTheFileAreClamped(GameTestHelper helper) {
        CommentedConfig file = CommentedConfig.inMemory();
        file.set("souls.soulDropChance", 5.0);
        file.set("mana.manaRegenPerSecond", -3);
        ForgeConfig.SERVER.spec().correct(file);
        double chance = file.<Number>get("souls.soulDropChance").doubleValue();
        int regen = file.<Number>get("mana.manaRegenPerSecond").intValue();
        helper.assertTrue(chance == 1.0, "soulDropChance 5.0: expected 1.0, got " + chance);
        helper.assertTrue(regen == 0, "manaRegenPerSecond -3: expected 0, got " + regen);
        helper.succeed();
    }

    /** All in one tick, so the changed setting never reaches another test. */
    @GameTest(template = EMPTY)
    public static void dropChanceZeroStopsSoulDrops(GameTestHelper helper) {
        Mob zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 1, 3));
        DamageSource source = helper.getLevel().damageSources().playerAttack(helper.makeMockPlayer());
        try {
            for (double chance : new double[]{0, 1}) {
                ServerConfig.SOUL_DROP_CHANCE.set(chance);
                ServerConfig.SOUL_DROP_CHANCE_FULL_MOON.set(chance);
                for (int i = 0; i < 50; i++) {
                    helper.assertTrue(SoulDrops.rollDrop(zombie, source).isPresent() == (chance == 1),
                            "wrong drop at chance " + chance);
                }
            }
        } finally {
            ServerConfig.SOUL_DROP_CHANCE.reset();
            ServerConfig.SOUL_DROP_CHANCE_FULL_MOON.reset();
        }
        helper.succeed();
    }

    private ConfigGameTests() {}
}
