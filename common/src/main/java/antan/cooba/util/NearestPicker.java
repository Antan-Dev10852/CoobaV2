package antan.cooba.util;

import java.util.Optional;

public final class NearestPicker {
    private NearestPicker() {
    }

    public record Candidate<T>(T value, double distanceSquared, boolean excluded) {
    }

    public record Pick<T>(T value, double distanceSquared) {
    }

    public static <T> Optional<Pick<T>> pick(Iterable<Candidate<T>> candidates, double radius) {
        double limit = radius * radius;
        Candidate<T> best = null;
        for (Candidate<T> candidate : candidates) {
            if (candidate.excluded() || candidate.distanceSquared() > limit) {
                continue;
            }
            if (best == null || candidate.distanceSquared() < best.distanceSquared()) {
                best = candidate;
            }
        }
        return best == null ? Optional.empty() : Optional.of(new Pick<>(best.value(), best.distanceSquared()));
    }
}
