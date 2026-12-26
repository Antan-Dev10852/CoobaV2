package antan.cooba.reward;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RewardMathTest {
    @Test
    void honeyChanceScalesWithLevelSteps() {
        assertEquals(5, RewardMath.honeyChancePercent(1, 10, 5, 100));
        assertEquals(5, RewardMath.honeyChancePercent(10, 10, 5, 100));
        assertEquals(10, RewardMath.honeyChancePercent(11, 10, 5, 100));
        assertEquals(50, RewardMath.honeyChancePercent(100, 10, 5, 100));
    }

    @Test
    void honeyChanceRespectsCapAndBounds() {
        assertEquals(20, RewardMath.honeyChancePercent(100, 10, 5, 20));
        assertEquals(5, RewardMath.honeyChancePercent(-5, 10, 5, 100));
        assertEquals(50, RewardMath.honeyChancePercent(500, 10, 5, 100));
        assertEquals(0, RewardMath.honeyChancePercent(50, 10, 0, 100));
    }
}
