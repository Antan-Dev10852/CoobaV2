package antan.cooba.ability;

import antan.cooba.Cooba;
import antan.cooba.config.CoobaConfig;
import antan.cooba.util.Strength;

import java.util.Collection;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.UUID;

public final class AbilityEffects {
    public record Forced(String type, double strength) {
    }

    private record Match(String ability, double strength) {
    }

    private AbilityEffects() {
    }

    public static boolean hasEncounterRateModifier(UUID playerId) {
        CoobaConfig config = Cooba.config();
        return encounterActive(config)
            && (best(playerId, config.encounter.increasedRateAbilities).isPresent() || best(playerId, config.encounter.decreasedRateAbilities).isPresent());
    }

    public static double encounterDelayMultiplier(UUID playerId) {
        CoobaConfig config = Cooba.config();
        if (!encounterActive(config)) {
            return 1.0;
        }
        Optional<Match> increased = best(playerId, config.encounter.increasedRateAbilities);
        Optional<Match> decreased = best(playerId, config.encounter.decreasedRateAbilities);
        if (increased.isEmpty() && decreased.isEmpty()) {
            return 1.0;
        }
        boolean useIncreased = decreased.isEmpty() || (increased.isPresent() && increased.get().strength() >= decreased.get().strength());
        Match match = useIncreased ? increased.get() : decreased.get();
        double fallback = useIncreased ? config.encounter.increasedRateDelayMultiplier : config.encounter.decreasedRateDelayMultiplier;
        double base = config.encounter.abilityDelayMultipliers.getOrDefault(match.ability(), fallback);
        return Strength.scaleMultiplier(base, match.strength());
    }

    public static double levelMatchStrength(UUID playerId) {
        CoobaConfig config = Cooba.config();
        return encounterActive(config) ? strength(playerId, config.encounter.levelMatchAbilities) : 0.0;
    }

    public static double genderLureStrength(UUID playerId) {
        CoobaConfig config = Cooba.config();
        return encounterActive(config) ? strength(playerId, config.encounter.genderLureAbilities) : 0.0;
    }

    public static double shinyLureStrength(UUID playerId) {
        CoobaConfig config = Cooba.config();
        return encounterActive(config) ? strength(playerId, config.encounter.shinyLureAbilities) : 0.0;
    }

    public static double spawnReductionStrength(UUID playerId) {
        CoobaConfig config = Cooba.config();
        return encounterActive(config) ? strength(playerId, config.encounter.spawnReductionAbilities) : 0.0;
    }

    public static double synchronizeStrength(UUID playerId) {
        CoobaConfig config = Cooba.config();
        return config.general.enabled && config.synchronize.enabled ? strength(playerId, config.synchronize.abilities) : 0.0;
    }

    public static Optional<Forced> forcedType(UUID playerId) {
        CoobaConfig config = Cooba.config();
        if (!encounterActive(config)) {
            return Optional.empty();
        }
        Forced result = null;
        for (TrackedAbility tracked : LeadAbilityTracker.tracked(playerId)) {
            String type = config.encounter.typeForcingAbilities.get(tracked.name());
            if (type != null && (result == null || tracked.strength() > result.strength())) {
                result = new Forced(type, tracked.strength());
            }
        }
        return Optional.ofNullable(result);
    }

    public static OptionalDouble itemDropMultiplier(UUID playerId) {
        CoobaConfig config = Cooba.config();
        if (!config.general.enabled || !config.itemDrop.enabled) {
            return OptionalDouble.empty();
        }
        Optional<Match> match = best(playerId, config.itemDrop.abilities);
        if (match.isEmpty()) {
            return OptionalDouble.empty();
        }
        double base = config.itemDrop.abilityMultipliers.getOrDefault(match.get().ability(), config.itemDrop.dropChanceMultiplier);
        return OptionalDouble.of(Strength.scaleMultiplier(base, match.get().strength()));
    }

    public static OptionalDouble fishingBiteMultiplier(UUID playerId) {
        CoobaConfig config = Cooba.config();
        if (!config.general.enabled || !config.fishing.enabled) {
            return OptionalDouble.empty();
        }
        Optional<Match> match = best(playerId, config.fishing.abilities);
        if (match.isEmpty()) {
            return OptionalDouble.empty();
        }
        double base = config.fishing.abilityBiteTimeMultipliers.getOrDefault(match.get().ability(), config.fishing.biteTimeMultiplier);
        return OptionalDouble.of(Strength.scaleMultiplier(base, match.get().strength()));
    }

    private static boolean encounterActive(CoobaConfig config) {
        return config.general.enabled && config.encounter.enabled;
    }

    private static double strength(UUID playerId, Collection<String> abilities) {
        return best(playerId, abilities).map(Match::strength).orElse(0.0);
    }

    private static Optional<Match> best(UUID playerId, Collection<String> abilities) {
        Match best = null;
        for (TrackedAbility tracked : LeadAbilityTracker.tracked(playerId)) {
            if (abilities.contains(tracked.name()) && (best == null || tracked.strength() > best.strength())) {
                best = new Match(tracked.name(), tracked.strength());
            }
        }
        return Optional.ofNullable(best);
    }
}
