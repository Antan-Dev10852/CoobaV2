package antan.cooba.reward;

public final class RewardMath {
    private RewardMath() {
    }

    public static int honeyChancePercent(int level, int levelStep, int percentPerStep, int maxPercent) {
        int clamped = Math.max(1, Math.min(100, level));
        int step = Math.max(1, levelStep);
        return Math.max(0, Math.min(maxPercent, ((clamped - 1) / step + 1) * percentPerStep));
    }
}
