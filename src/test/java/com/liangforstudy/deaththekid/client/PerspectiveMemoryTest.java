package com.liangforstudy.deaththekid.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Camera rule from docs/spec.md, Phase C1: third person in Meister Mode, previous view after. */
class PerspectiveMemoryTest {

    @Test
    void entersThirdPersonAndRestoresThePreviousView() {
        var memory = new PerspectiveMemory<String>();
        assertEquals("third_back", memory.enter("first", "third_back"));
        assertEquals("first", memory.exit("third_back"));
    }

    @Test
    void restoresThirdPersonFrontIfThatWasTheView() {
        var memory = new PerspectiveMemory<String>();
        memory.enter("third_front", "third_back");
        assertEquals("third_front", memory.exit("third_back"));
    }

    @Test
    void enteringTwiceKeepsTheFirstSavedView() {
        var memory = new PerspectiveMemory<String>();
        memory.enter("first", "third_back");
        memory.enter("third_back", "third_back");
        assertEquals("first", memory.exit("third_back"));
    }

    @Test
    void exitWithoutEnterKeepsTheCurrentView() {
        var memory = new PerspectiveMemory<String>();
        assertEquals("first", memory.exit("first"));
    }

    @Test
    void clearForgetsTheSavedView() {
        var memory = new PerspectiveMemory<String>();
        memory.enter("first", "third_back");
        memory.clear();
        assertEquals("third_back", memory.exit("third_back"));
    }
}
