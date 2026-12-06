package com.liangforstudy.deaththekid.data;

import com.liangforstudy.deaththekid.data.MeisterMode.Result;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Meister Mode rules from docs/spec.md, Phase C1. */
class MeisterModeTest {

    private static KidData contracted() {
        KidData d = new KidData();
        d.setContracted(true);
        return d;
    }

    @Test
    void withTheContractItTurnsOnAndOff() {
        KidData d = contracted();
        assertEquals(Result.TURNED_ON, MeisterMode.toggle(d, true, false));
        assertTrue(d.isMeisterMode());
        assertEquals(Result.TURNED_OFF, MeisterMode.toggle(d, true, false));
        assertFalse(d.isMeisterMode());
    }

    @Test
    void withoutTheContractItStaysOff() {
        KidData d = new KidData();
        assertEquals(Result.NO_CONTRACT, MeisterMode.toggle(d, true, false));
        assertFalse(d.isMeisterMode());
    }

    @Test
    void turningOffNeverNeedsTheContract() {
        KidData d = new KidData();
        d.setMeisterMode(true); // e.g. set with /dtk meister true
        assertEquals(Result.TURNED_OFF, MeisterMode.toggle(d, true, false));
        assertFalse(d.isMeisterMode());
    }

    @Test
    void deadOrSpectatingPlayersCantChangeIt() {
        KidData d = contracted();
        assertEquals(Result.NOT_ALLOWED, MeisterMode.toggle(d, false, false));
        assertEquals(Result.NOT_ALLOWED, MeisterMode.toggle(d, true, true));
        assertFalse(d.isMeisterMode());

        d.setMeisterMode(true);
        assertEquals(Result.NOT_ALLOWED, MeisterMode.toggle(d, false, false));
        assertTrue(d.isMeisterMode());
    }

    @Test
    void onlyRealChangesMarkTheDataForSyncing() {
        KidData d = new KidData();
        d.clearDirty();
        MeisterMode.toggle(d, true, false); // refused: no contract
        assertFalse(d.isDirty());
        d.setContracted(true);
        d.clearDirty();
        MeisterMode.toggle(d, true, false);
        assertTrue(d.isDirty());
    }

    @Test
    void everyResultHasItsOwnMessage() {
        assertEquals("message.deaththekid.meister.on", Result.TURNED_ON.messageKey());
        assertEquals("message.deaththekid.meister.off", Result.TURNED_OFF.messageKey());
        assertEquals("message.deaththekid.meister.no_contract", Result.NO_CONTRACT.messageKey());
        assertEquals("message.deaththekid.meister.not_allowed", Result.NOT_ALLOWED.messageKey());
        assertTrue(Result.TURNED_ON.changed());
        assertTrue(Result.TURNED_OFF.changed());
        assertFalse(Result.NO_CONTRACT.changed());
        assertFalse(Result.NOT_ALLOWED.changed());
    }

    @Test
    void inMeisterModeKeys1To5CastSkills1To5() {
        for (int i = 0; i < 5; i++) {
            assertEquals(i + 1, MeisterMode.skillSlotForHotbarKey(true, i), "key " + (i + 1));
        }
    }

    @Test
    void keys6To9AndEverythingOutsideMeisterModeKeepTheHotbar() {
        for (int i = 5; i < 9; i++) assertEquals(0, MeisterMode.skillSlotForHotbarKey(true, i), "key " + (i + 1));
        for (int i = 0; i < 9; i++) assertEquals(0, MeisterMode.skillSlotForHotbarKey(false, i), "key " + (i + 1));
        assertEquals(0, MeisterMode.skillSlotForHotbarKey(true, -1));
    }

    @Test
    void hotbarScrollIsBlockedOnlyInMeisterMode() {
        assertTrue(MeisterMode.blocksHotbarScroll(true));
        assertFalse(MeisterMode.blocksHotbarScroll(false));
    }
}
