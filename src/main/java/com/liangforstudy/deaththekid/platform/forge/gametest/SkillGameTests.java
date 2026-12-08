package com.liangforstudy.deaththekid.platform.forge.gametest;

import com.liangforstudy.deaththekid.DeathTheKid;
import com.liangforstudy.deaththekid.data.KidData;
import com.liangforstudy.deaththekid.platform.Platform;
import com.liangforstudy.deaththekid.skill.CastResult;
import com.liangforstudy.deaththekid.skill.Skill;
import com.liangforstudy.deaththekid.skill.SkillCaster;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Casting skills in a world (docs/spec.md, Phase C3). */
@GameTestHolder(DeathTheKid.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SkillGameTests {
    private static final String EMPTY = "empty";

    @GameTest(template = EMPTY)
    public static void soulBurstHitsOnlyHostileMobsInRange(GameTestHelper helper) {
        Player player = meister(helper);
        Mob east = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(5, 1, 3));
        Mob west = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 3));
        Mob south = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 1, 5));
        Mob far = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(0, 1, 0)); // 4.2 blocks
        Mob cow = helper.spawnWithNoFreeWill(EntityType.COW, new BlockPos(3, 1, 1));

        CastResult result = SkillCaster.cast(player, Skill.SOUL_BURST);
        helper.assertTrue(result == CastResult.SUCCESS, "expected SUCCESS, got " + result);
        for (Mob mob : new Mob[]{east, west, south}) expectDamage(helper, mob, 4);
        expectDamage(helper, far, 0);
        expectDamage(helper, cow, 0);
        helper.assertTrue(east.getDeltaMovement().x > 0.55 && east.getDeltaMovement().x < 0.65,
                "east zombie: expected knockback 0.6, got " + east.getDeltaMovement());
        helper.assertTrue(west.getDeltaMovement().x < -0.55, "west zombie should be pushed west");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void soulBurstOnCooldownDoesNothing(GameTestHelper helper) {
        Player player = meister(helper);
        SkillCaster.cast(player, Skill.SOUL_BURST);
        Mob zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(5, 1, 3));
        CastResult result = SkillCaster.cast(player, Skill.SOUL_BURST);
        helper.assertTrue(result == CastResult.ON_COOLDOWN, "expected ON_COOLDOWN, got " + result);
        expectDamage(helper, zombie, 0);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void refusedCastSpendsNothingAndResyncs(GameTestHelper helper) {
        Player player = meister(helper);
        KidData data = data(player);
        data.setMana(50);
        data.clearDirty();
        CastResult result = SkillCaster.cast(player, Skill.DEATH_SOMERSAULT);
        helper.assertTrue(result == CastResult.NOT_ENOUGH_MANA, "expected NOT_ENOUGH_MANA, got " + result);
        helper.assertTrue(data.getMana() == 50 && data.getCooldown(Skill.DEATH_SOMERSAULT) == 0, "nothing may be spent");
        helper.assertTrue(data.isDirty(), "a refused cast should re-sync the client");
        helper.succeed();
    }

    /** A player in Meister Mode in the middle of the 7x7 floor. */
    private static Player meister(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        player.setPos(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(3, 1, 3))));
        data(player).setMeisterMode(true);
        return player;
    }

    private static void expectDamage(GameTestHelper helper, Mob mob, float expected) {
        float actual = mob.getMaxHealth() - mob.getHealth();
        helper.assertTrue(Math.abs(actual - expected) < 0.001f,
                mob.getType().getDescriptionId() + ": expected " + expected + " damage, got " + actual);
    }

    private static KidData data(Player player) {
        return Platform.kidData(player).orElseThrow(() -> new GameTestAssertException("player has no KidData capability"));
    }

    private SkillGameTests() {}
}
