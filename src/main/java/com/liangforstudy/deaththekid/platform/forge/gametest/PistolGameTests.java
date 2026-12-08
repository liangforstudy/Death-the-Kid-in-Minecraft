package com.liangforstudy.deaththekid.platform.forge.gametest;

import com.liangforstudy.deaththekid.DeathTheKid;
import com.liangforstudy.deaththekid.data.KidData;
import com.liangforstudy.deaththekid.data.WeaponForm;
import com.liangforstudy.deaththekid.platform.Platform;
import com.liangforstudy.deaththekid.registry.ModItems;
import com.liangforstudy.deaththekid.weapon.Pistols;
import com.liangforstudy.deaththekid.weapon.ShinigamiPact;
import com.liangforstudy.deaththekid.weapon.Shooter;
import com.liangforstudy.deaththekid.weapon.Shot;
import com.liangforstudy.deaththekid.weapon.Trigger;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** The pact, the locked pistols and shooting in a world (docs/spec.md, Phase D). */
@GameTestHolder(DeathTheKid.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PistolGameTests {
    private static final String EMPTY = "empty";
    private static final BlockPos MOB_POS = new BlockPos(3, 2, 5);

    @GameTest(template = EMPTY)
    public static void firstLoginGivesOnePactAndUsingItGivesThePistols(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        ShinigamiPact.giveOnFirstLogin(player);
        ShinigamiPact.giveOnFirstLogin(player);
        int pacts = player.getInventory().countItem(ModItems.SHINIGAMI_PACT.get());
        helper.assertTrue(pacts == 1, "expected 1 pact, got " + pacts);

        player.getInventory().clearContent();
        ItemStack pact = new ItemStack(ModItems.SHINIGAMI_PACT.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, pact);
        pact.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        Pistols.keepInPlace(player);
        helper.assertTrue(data(player).isContracted() && pact.isEmpty(), "the pact should be signed and used up");
        expectPistols(helper, player);

        ItemStack second = new ItemStack(ModItems.SHINIGAMI_PACT.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, second);
        second.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(second.getCount() == 1, "a second pact should not be used up");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void pactRecipeExists(GameTestHelper helper) {
        var recipe = helper.getLevel().getRecipeManager().byKey(DeathTheKid.id("shinigami_pact"));
        helper.assertTrue(recipe.isPresent(), "the pact recipe did not load");
        ItemStack result = recipe.get().getResultItem(helper.getLevel().registryAccess());
        helper.assertTrue(result.is(ModItems.SHINIGAMI_PACT.get()), "wrong result " + result);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void pistolsAlwaysReturnToTheirPlace(GameTestHelper helper) {
        Player player = armed(helper);
        Inventory inventory = player.getInventory();

        // swapped, with other items in the way
        inventory.setItem(20, inventory.getItem(Pistols.LIZ_SLOT));
        inventory.setItem(Pistols.LIZ_SLOT, new ItemStack(Items.DIAMOND, 3));
        inventory.setItem(Pistols.PATTY_SLOT, new ItemStack(Items.SHIELD));
        Pistols.keepInPlace(player);
        expectPistols(helper, player);
        helper.assertTrue(inventory.countItem(Items.DIAMOND) == 3 && inventory.countItem(Items.SHIELD) == 1,
                "the items in the way should be kept");

        // on the cursor
        player.containerMenu.setCarried(inventory.removeItemNoUpdate(Pistols.LIZ_SLOT));
        Pistols.keepInPlace(player);
        expectPistols(helper, player);
        helper.assertTrue(player.containerMenu.getCarried().isEmpty(), "no copy may stay on the cursor");

        data(player).setContracted(false);
        Pistols.keepInPlace(player);
        helper.assertTrue(inventory.countItem(ModItems.LIZ_PISTOL.get()) + inventory.countItem(ModItems.PATTY_PISTOL.get()) == 0,
                "no contract, no pistols");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void droppedPistolsVanish(GameTestHelper helper) {
        Vec3 pos = Vec3.atCenterOf(helper.absolutePos(MOB_POS));
        boolean added = helper.getLevel().addFreshEntity(new ItemEntity(helper.getLevel(), pos.x, pos.y, pos.z,
                new ItemStack(ModItems.LIZ_PISTOL.get())));
        helper.assertFalse(added, "a pistol should never be an item on the ground");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void bodyShotsAndHeadshots(GameTestHelper helper) {
        expectDamage(helper, new Shot(Trigger.LEFT, 3, 24, 0, 0), 0.8, 3);
        expectDamage(helper, new Shot(Trigger.RIGHT, 4, 48, 0, 0), 0.8, 4);
        expectDamage(helper, new Shot(Trigger.BOTH, 8, 48, 0, 0), 0.8, 8);
        expectDamage(helper, new Shot(Trigger.RIGHT, 4, 48, 0, 0), 1.7, 6);
        helper.succeed();
    }

    private static void expectDamage(GameTestHelper helper, Shot shot, double height, float expected) {
        Player player = armed(helper);
        Mob zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, MOB_POS);
        Vec3 aim = towards(player, zombie, height);
        Shooter.Hit hit = Shooter.fireAlong(helper.getLevel(), player, shot, aim);
        float damage = zombie.getMaxHealth() - zombie.getHealth();
        zombie.discard();
        helper.assertTrue(Math.abs(damage - expected) < 0.001f, shot + " at height " + height + ": expected " + expected + ", got " + damage
                + " (" + hit + ", from " + player.getEyePosition() + " along " + aim + " to " + zombie.position() + ")");
    }

    /** The whole server path, aimed by the player's own rotation like the clicks and /dtk fire. */
    @GameTest(template = EMPTY)
    public static void aimingAtTheEyesWithTheLookDirectionHits(GameTestHelper helper) {
        Player player = armed(helper);
        Mob zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, MOB_POS);
        player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, zombie.getEyePosition());
        java.util.Optional<Shooter.Hit> hit = Shooter.pull(player, Trigger.RIGHT);
        helper.assertTrue(hit.isPresent() && hit.get().target() == zombie,
                "expected a hit, got " + hit + " (eye " + player.getEyePosition() + ", look " + player.getLookAngle() + ")");
        helper.assertTrue(zombie.getHealth() == 14, "Liz headshot: expected 14 health, got " + zombie.getHealth());
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void quickShotsAllCount(GameTestHelper helper) {
        Player player = armed(helper);
        Mob zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, MOB_POS);
        Shot shot = new Shot(Trigger.LEFT, 3, 24, 0, 0);
        for (int i = 0; i < 3; i++) Shooter.fireAlong(helper.getLevel(), player, shot, towards(player, zombie, 0.8));
        helper.assertTrue(zombie.getHealth() == 11, "3 shots of 3 damage: expected 11 health, got " + zombie.getHealth());
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void blocksAndRangeStopShots(GameTestHelper helper) {
        Player player = armed(helper);
        Mob zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, MOB_POS);
        Vec3 aim = towards(player, zombie, 0.8);
        Shooter.Hit tooFar = Shooter.fireAlong(helper.getLevel(), player, new Shot(Trigger.LEFT, 3, 2, 0, 0), aim);
        helper.assertTrue(tooFar.target() == null, "a 2-block shot should not reach");
        helper.setBlock(new BlockPos(3, 2, 3), Blocks.STONE);
        helper.setBlock(new BlockPos(3, 3, 3), Blocks.STONE);
        Shooter.Hit blocked = Shooter.fireAlong(helper.getLevel(), player, new Shot(Trigger.LEFT, 3, 24, 0, 0), aim);
        helper.assertTrue(blocked.target() == null && zombie.getHealth() == 20, "the wall should stop the shot");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void theServerChecksEveryTriggerPull(GameTestHelper helper) {
        Player player = armed(helper);
        player.getInventory().selected = 0;
        helper.assertTrue(Shooter.pull(player, Trigger.LEFT).isEmpty(), "not with another slot selected");
        player.getInventory().selected = Pistols.LIZ_SLOT;
        data(player).setLizHealth(0);
        helper.assertTrue(Shooter.pull(player, Trigger.RIGHT).isEmpty(), "Liz at 0 % can't fire");
        helper.assertTrue(Shooter.pull(player, Trigger.LEFT).isPresent(), "Patty still can");
        helper.assertTrue(Shooter.pull(player, Trigger.LEFT).isEmpty(), "but not twice in a tick");
        helper.succeed();
    }

    /** A contracted player holding the pistols, at the north edge of the floor. */
    private static Player armed(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        player.setPos(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(3, 2, 1))));
        ShinigamiPact.sign(data(player));
        helper.assertTrue(data(player).getForm() == WeaponForm.PISTOL, "pistol form");
        player.getInventory().selected = Pistols.LIZ_SLOT;
        Pistols.keepInPlace(player);
        return player;
    }

    private static Vec3 towards(Player player, Mob mob, double height) {
        return mob.position().add(0, height, 0).subtract(player.getEyePosition()).normalize();
    }

    private static void expectPistols(GameTestHelper helper, Player player) {
        Inventory inventory = player.getInventory();
        helper.assertTrue(inventory.getItem(Pistols.LIZ_SLOT).is(ModItems.LIZ_PISTOL.get()), "Liz should be in slot 5");
        helper.assertTrue(inventory.getItem(Pistols.PATTY_SLOT).is(ModItems.PATTY_PISTOL.get()), "Patty should be in the off hand");
        helper.assertTrue(inventory.countItem(ModItems.LIZ_PISTOL.get()) == 1 && inventory.countItem(ModItems.PATTY_PISTOL.get()) == 1,
                "expected exactly one of each pistol");
    }

    private static KidData data(Player player) {
        return Platform.kidData(player).orElseThrow(() -> new GameTestAssertException("player has no KidData capability"));
    }

    private PistolGameTests() {}
}
