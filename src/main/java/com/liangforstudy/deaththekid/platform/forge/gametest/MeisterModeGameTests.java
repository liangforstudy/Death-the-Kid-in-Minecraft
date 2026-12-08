package com.liangforstudy.deaththekid.platform.forge.gametest;

import com.liangforstudy.deaththekid.DeathTheKid;
import com.liangforstudy.deaththekid.platform.Platform;
import com.liangforstudy.deaththekid.data.KidData;
import com.liangforstudy.deaththekid.data.MeisterMode;
import com.liangforstudy.deaththekid.server.MeisterModeHandler;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * Meister Mode on a player in a world (docs/spec.md, Phase C1): what the server does when the
 * Meister Mode key's packet arrives. Run with {@code ./gradlew :1.20.1-forge:runGameTestServer}.
 */
@GameTestHolder(DeathTheKid.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MeisterModeGameTests {
    private static final String EMPTY = "empty";

    @GameTest(template = EMPTY)
    public static void meisterModeNeedsTheContract(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        KidData data = data(player);
        MeisterMode.Result result = MeisterModeHandler.toggle(player);
        helper.assertTrue(result == MeisterMode.Result.NO_CONTRACT, "expected NO_CONTRACT, got " + result);
        helper.assertFalse(data.isMeisterMode(), "Meister Mode should stay off without the contract");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void meisterModeTogglesWithTheContract(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        KidData data = data(player);
        data.setContracted(true);

        MeisterMode.Result on = MeisterModeHandler.toggle(player);
        helper.assertTrue(on == MeisterMode.Result.TURNED_ON && data.isMeisterMode(), "first press: expected on, got " + on);
        MeisterMode.Result off = MeisterModeHandler.toggle(player);
        helper.assertTrue(off == MeisterMode.Result.TURNED_OFF && !data.isMeisterMode(), "second press: expected off, got " + off);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void deadPlayersCantToggleMeisterMode(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        KidData data = data(player);
        data.setContracted(true);
        player.setHealth(0);

        MeisterMode.Result result = MeisterModeHandler.toggle(player);
        helper.assertTrue(result == MeisterMode.Result.NOT_ALLOWED, "expected NOT_ALLOWED, got " + result);
        helper.assertFalse(data.isMeisterMode(), "a dead player's Meister Mode should not change");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void deathTurnsMeisterModeOff(GameTestHelper helper) {
        Player before = helper.makeMockPlayer();
        KidData old = data(before);
        old.setContracted(true);
        MeisterModeHandler.toggle(before);

        KidData respawned = new KidData();
        respawned.copyFrom(old, true);
        helper.assertFalse(respawned.isMeisterMode(), "Meister Mode should be off after death");
        helper.assertTrue(respawned.isContracted(), "the contract should be kept after death");
        helper.succeed();
    }

    private static KidData data(Player player) {
        return Platform.kidData(player).orElseThrow(() -> new GameTestAssertException("player has no KidData capability"));
    }

    private MeisterModeGameTests() {}
}
