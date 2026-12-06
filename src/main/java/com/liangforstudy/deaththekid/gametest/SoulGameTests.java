package com.liangforstudy.deaththekid.gametest;

import com.liangforstudy.deaththekid.DeathTheKid;
import com.liangforstudy.deaththekid.data.KidCapabilities;
import com.liangforstudy.deaththekid.data.KidData;
import com.liangforstudy.deaththekid.data.SoulTier;
import com.liangforstudy.deaththekid.event.SoulDropEvents;
import com.liangforstudy.deaththekid.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.BeforeBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * In-world rules from docs/spec.md, Phase B. Run headless with
 * {@code ./gradlew :1.20.1-forge:runGameTestServer} (CI does this on every push).
 * Only registered when the game runs with {@code forge.enabledGameTestNamespaces=deaththekid}.
 */
@GameTestHolder(DeathTheKid.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SoulGameTests {
    private static final String EMPTY = "empty";
    private static final String NIGHT = "night_of_madness";
    private static final BlockPos MOB_POS = new BlockPos(3, 1, 3);

    // ---- Soul tiers (tags first, then the 40-health elite rule) ----

    @GameTest(template = EMPTY)
    public static void soulTiersFollowTagsThenHealth(GameTestHelper helper) {
        expectTier(helper, EntityType.ZOMBIE, SoulTier.MINOR);
        expectTier(helper, EntityType.SKELETON, SoulTier.MINOR);
        expectTier(helper, EntityType.HUSK, SoulTier.CORRUPTED);
        expectTier(helper, EntityType.WITHER_SKELETON, SoulTier.CORRUPTED);
        // 40 max health but tagged corrupted: the tag wins
        expectTier(helper, EntityType.HOGLIN, SoulTier.CORRUPTED);
        expectTier(helper, EntityType.EVOKER, SoulTier.ELITE);
        expectTier(helper, EntityType.RAVAGER, SoulTier.ELITE);
        // untagged monster with 40 max health: elite by the health rule
        expectTier(helper, EntityType.ENDERMAN, SoulTier.ELITE);
        expectTier(helper, EntityType.WARDEN, SoulTier.BOSS);
        helper.succeed();
    }

    private static void expectTier(GameTestHelper helper, EntityType<? extends Mob> type, SoulTier expected) {
        Mob mob = helper.spawnWithNoFreeWill(type, MOB_POS);
        SoulTier actual = SoulDropEvents.tierOf(mob);
        mob.discard();
        helper.assertTrue(actual == expected, type.getDescriptionId() + ": expected " + expected + ", got " + actual);
    }

    // ---- Drops on the Night of Madness (full moon, night): always 2 souls ----

    @BeforeBatch(batch = NIGHT)
    public static void fullMoonMidnight(ServerLevel level) {
        level.setDayTime(18000); // day 0 = full moon
    }

    @AfterBatch(batch = NIGHT)
    public static void backToDay(ServerLevel level) {
        level.setDayTime(1000);
    }

    @GameTest(template = EMPTY, batch = NIGHT, timeoutTicks = 60)
    public static void playerKillOnFullMoonDropsTwoSouls(GameTestHelper helper) {
        helper.assertTrue(SoulDropEvents.isNightOfMadness(helper.getLevel()), "should be the Night of Madness");
        killByPlayer(helper, EntityType.ZOMBIE);
        helper.succeedWhen(() -> expectSouls(helper, ModItems.soulFor(SoulTier.MINOR), 2));
    }

    @GameTest(template = EMPTY, batch = NIGHT, timeoutTicks = 60)
    public static void fullMoonDropUsesTheMobsTier(GameTestHelper helper) {
        killByPlayer(helper, EntityType.HOGLIN);
        helper.succeedWhen(() -> {
            expectSouls(helper, ModItems.soulFor(SoulTier.CORRUPTED), 2);
            expectSouls(helper, ModItems.soulFor(SoulTier.ELITE), 0);
        });
    }

    @GameTest(template = EMPTY, batch = NIGHT, timeoutTicks = 40)
    public static void noSoulsWithoutAPlayerKill(GameTestHelper helper) {
        Mob zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, MOB_POS);
        zombie.hurt(helper.getLevel().damageSources().genericKill(), 1000);
        helper.runAtTickTime(20, () -> {
            expectSouls(helper, ModItems.soulFor(SoulTier.MINOR), 0);
            helper.succeed();
        });
    }

    @GameTest(template = EMPTY, batch = NIGHT, timeoutTicks = 40)
    public static void noSoulsFromAnimals(GameTestHelper helper) {
        killByPlayer(helper, EntityType.COW);
        helper.runAtTickTime(20, () -> {
            for (SoulTier tier : SoulTier.values()) expectSouls(helper, ModItems.soulFor(tier), 0);
            helper.succeed();
        });
    }

    private static void killByPlayer(GameTestHelper helper, EntityType<? extends Mob> type) {
        Player player = helper.makeMockPlayer();
        Mob mob = helper.spawnWithNoFreeWill(type, MOB_POS);
        mob.hurt(helper.getLevel().damageSources().playerAttack(player), 10000);
    }

    private static void expectSouls(GameTestHelper helper, Item soul, int expected) {
        BlockPos min = helper.absolutePos(BlockPos.ZERO);
        AABB box = new AABB(min, min.offset(7, 5, 7));
        int count = helper.getLevel().getEntitiesOfClass(ItemEntity.class, box,
                e -> e.getItem().is(soul)).stream().mapToInt(e -> e.getItem().getCount()).sum();
        helper.assertTrue(count == expected, "expected " + expected + " " + soul + ", found " + count);
    }

    // ---- Absorbing through the item ----

    @GameTest(template = EMPTY)
    public static void useAbsorbsOneSneakUseAbsorbsTheStack(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        KidData data = data(helper, player);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.soulFor(SoulTier.MINOR), 5));

        ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
        stack.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(data.getMaxMana() == 101, "one use: expected 101 max mana, got " + data.getMaxMana());
        helper.assertTrue(stack.getCount() == 4, "one use: expected 4 souls left, got " + stack.getCount());

        player.setShiftKeyDown(true);
        stack.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(data.getMaxMana() == 105, "sneak use: expected 105 max mana, got " + data.getMaxMana());
        helper.assertTrue(stack.isEmpty(), "sneak use: expected the stack used up, " + stack.getCount() + " left");
        helper.assertTrue(data.getSoulsAbsorbed() == 5, "expected 5 souls absorbed, got " + data.getSoulsAbsorbed());
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void absorbingStopsAtTheCapAndKeepsTheRest(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        KidData data = data(helper, player);
        data.setMaxMana(995);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.soulFor(SoulTier.ELITE), 5));
        player.setShiftKeyDown(true);

        ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
        stack.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(data.getMaxMana() == 1000, "expected 1000 max mana, got " + data.getMaxMana());
        helper.assertTrue(stack.getCount() == 4, "expected 4 elite souls left, got " + stack.getCount());

        stack.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(stack.getCount() == 4, "at the cap: expected the stack unchanged, got " + stack.getCount());
        helper.succeed();
    }

    private static KidData data(GameTestHelper helper, LivingEntity player) {
        KidData data = KidCapabilities.get((Player) player).orElse(null);
        if (data == null) throw new net.minecraft.gametest.framework.GameTestAssertException("player has no KidData capability");
        return data;
    }

    private SoulGameTests() {}
}
