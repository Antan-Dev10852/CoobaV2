package antan.cooba.util;

public final class Strength {
    private Strength() {
    }

    public static double clamp(double strength) {
        if (Double.isNaN(strength)) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(1.0, strength));
    }

    public static double scaleMultiplier(double base, double strength) {
        return Math.max(0.01, 1.0 + (base - 1.0) * clamp(strength));
    }

    public static double scaleChance(double chance, double strength) {
        return Math.max(0.0, Math.min(1.0, chance * clamp(strength)));
    }
}
