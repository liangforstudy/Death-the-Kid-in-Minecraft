package com.liangforstudy.deaththekid.weapon;

import com.liangforstudy.deaththekid.config.ServerConfig;
import com.liangforstudy.deaththekid.data.KidData;
import com.liangforstudy.deaththekid.data.WeaponForm;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static com.liangforstudy.deaththekid.weapon.Trigger.*;
import static org.junit.jupiter.api.Assertions.*;

/** Shooting and contract rules from docs/spec.md, Phase D. */
class PistolRulesTest {
    private final GunState gun = new GunState();

    @AfterEach
    void reset() {
        ServerConfig.SETTINGS.resetAll();
    }

    private Optional<Shot> pull(Trigger trigger, int now) {
        return PistolRules.pull(trigger, true, true, gun, now);
    }

    private int shotsPerHundredTicks(Trigger trigger) {
        int shots = 0;
        for (int t = 0; t < 100; t++) if (pull(trigger, t).isPresent()) shots++;
        return shots;
    }

    @Test
    void shotTable() {
        assertEquals(new Shot(LEFT, 3, 24, 3, 1.5), pull(LEFT, 0).orElseThrow());
        assertEquals(new Shot(RIGHT, 4, 48, 0.5, 1.5), pull(RIGHT, 20).orElseThrow());
        assertEquals(new Shot(BOTH, 8, 48, 0.5, 3), pull(BOTH, 40).orElseThrow());
    }

    @Test
    void pattyFiresFiveTimesPerSecond() {
        assertEquals(25, shotsPerHundredTicks(LEFT));
    }

    @Test
    void lizAndDualShotsFireTwoAndAHalfTimesPerSecond() {
        assertEquals(13, shotsPerHundredTicks(RIGHT)); // ticks 0, 8, ... 96
        for (int t = 200; t < 208; t++) assertEquals(t == 200, pull(BOTH, t).isPresent());
    }

    @Test
    void theOtherTriggerWithinThreeTicksCompletesADualShot() {
        pull(LEFT, 0);
        Shot second = pull(RIGHT, 3).orElseThrow();
        assertEquals(new Shot(BOTH, 5, 48, 0.5, 1.5), second, "3 + 5 = 8 damage, 1.5 + 1.5 recoil");
        for (int t = 4; t < 11; t++) {
            assertTrue(pull(LEFT, t).isEmpty(), "both wait 8 ticks");
            assertTrue(pull(RIGHT, t).isEmpty(), "both wait 8 ticks");
        }
        assertTrue(pull(BOTH, 11).isPresent());
    }

    @Test
    void lizFirstAlsoAddsUpToEight() {
        pull(RIGHT, 0);
        assertEquals(4, pull(LEFT, 2).orElseThrow().damage());
    }

    @Test
    void afterTheWindowTheyAreTwoSingleShots() {
        pull(LEFT, 0);
        assertEquals(RIGHT, pull(RIGHT, 4).orElseThrow().trigger());
    }

    @Test
    void aBrokenPistolDoesNotFireAndTheOtherOneDoes() {
        assertTrue(PistolRules.pull(RIGHT, false, true, gun, 0).isEmpty());
        assertEquals(LEFT, PistolRules.pull(BOTH, false, true, gun, 0).orElseThrow().trigger());
        assertTrue(PistolRules.pull(LEFT, true, false, gun, 50).isEmpty());
        assertEquals(RIGHT, PistolRules.pull(BOTH, true, false, gun, 50).orElseThrow().trigger());
        assertTrue(PistolRules.pull(BOTH, false, false, gun, 100).isEmpty());
    }

    @Test
    void numbersComeFromTheConfig() {
        ServerConfig.PATTY_DAMAGE.set(7.0);
        ServerConfig.LIZ_FIRE_INTERVAL.set(2);
        assertEquals(7, pull(LEFT, 0).orElseThrow().damage());
        pull(RIGHT, 20);
        assertTrue(pull(RIGHT, 22).isPresent());
    }

    @Test
    void spreadStaysInsideItsCone() {
        RandomSource random = RandomSource.create(8);
        for (Vec3 look : new Vec3[]{new Vec3(0, 0, 1), new Vec3(0, 1, 0), new Vec3(1, 1, -1).normalize()}) {
            for (int i = 0; i < 500; i++) {
                Vec3 dir = PistolRules.spread(look, 3, random);
                assertEquals(1, dir.length(), 1e-6);
                assertTrue(dir.dot(look) >= Math.cos(Math.toRadians(3)) - 1e-9);
            }
        }
    }

    @Test
    void signingThePact() {
        KidData d = new KidData();
        assertTrue(ShinigamiPact.sign(d));
        assertTrue(d.isContracted());
        assertEquals(WeaponForm.PISTOL, d.getForm());
        assertFalse(ShinigamiPact.sign(d), "only once");

        d.setPactGiven(true);
        KidData respawned = new KidData();
        respawned.copyFrom(d, true);
        assertEquals(WeaponForm.PISTOL, respawned.getForm(), "kept on death and in saves");
        assertTrue(respawned.isPactGiven());

        d.setContracted(false);
        assertEquals(WeaponForm.NONE, d.getForm());
    }

    @Test
    void badTriggersFromPacketsAreIgnored() {
        assertTrue(Trigger.byIndex(-1).isEmpty());
        assertTrue(Trigger.byIndex(3).isEmpty());
        assertEquals(BOTH, Trigger.byIndex(2).orElseThrow());
    }
}
