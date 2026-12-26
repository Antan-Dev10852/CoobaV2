package antan.cooba.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StrengthTest {
    @Test
    void fullStrengthKeepsTheBaseMultiplier() {
        assertEquals(0.5, Strength.scaleMultiplier(0.5, 1.0));
        assertEquals(8.0, Strength.scaleMultiplier(8.0, 1.0));
    }

    @Test
    void halfStrengthMovesTowardOne() {
        assertEquals(0.75, Strength.scaleMultiplier(0.5, 0.5));
        assertEquals(4.5, Strength.scaleMultiplier(8.0, 0.5));
    }

    @Test
    void zeroStrengthChangesNothing() {
        assertEquals(1.0, Strength.scaleMultiplier(8.0, 0.0));
        assertEquals(0.0, Strength.scaleChance(0.7, 0.0));
    }

    @Test
    void chancesScaleAndStayInRange() {
        assertEquals(0.35, Strength.scaleChance(0.7, 0.5));
        assertEquals(1.0, Strength.scaleChance(5.0, 1.0));
        assertEquals(0.0, Strength.scaleChance(0.7, Double.NaN));
    }
}
