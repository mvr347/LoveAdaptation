package me.lovelace.LoveAdaptation.integration;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BrewBridgeTest {
    @Test
    void levelPicksTheLoveBrewRecipe() {
        assertEquals("adaptation_elixir", BrewBridge.recipeIdFor(1));
        assertEquals("adaptation_elixir_ii", BrewBridge.recipeIdFor(2));
    }

    @Test
    void starsMustBeZeroToFive() {
        assertEquals(5, BrewBridge.parseStars("5"));
        assertEquals(0, BrewBridge.parseStars(" 0 "));
        assertEquals(-1, BrewBridge.parseStars("6"));
        assertEquals(-1, BrewBridge.parseStars("-1"));
        assertEquals(-1, BrewBridge.parseStars("many"));
        assertEquals(-1, BrewBridge.parseStars(null));
    }
}
