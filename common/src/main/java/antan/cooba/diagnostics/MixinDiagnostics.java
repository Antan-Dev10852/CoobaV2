package antan.cooba.diagnostics;

import antan.cooba.Cooba;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public final class MixinDiagnostics {
    private record Hook(String name, String target, AtomicLong hits) {
    }

    private static final List<Hook> HOOKS = List.of(
        new Hook("PlayerSpawner", "com.cobblemon.mod.common.api.spawning.spawner.PlayerSpawner", new AtomicLong()),
        new Hook("SpawnSelector", "com.cobblemon.mod.common.api.spawning.selection.FlatSpawnablePositionWeightedSelector", new AtomicLong()),
        new Hook("PokemonSpawnAction", "com.cobblemon.mod.common.api.spawning.detail.PokemonSpawnAction", new AtomicLong()),
        new Hook("PokemonServerDelegate", "com.cobblemon.mod.common.entity.pokemon.PokemonServerDelegate", new AtomicLong()),
        new Hook("PokeRodFishingBobberEntity", "com.cobblemon.mod.common.entity.fishing.PokeRodFishingBobberEntity", new AtomicLong())
    );

    private MixinDiagnostics() {
    }

    public static void hit(String name) {
        for (Hook hook : HOOKS) {
            if (hook.name().equals(name)) {
                hook.hits().incrementAndGet();
                return;
            }
        }
    }

    public static List<String> report() {
        List<String> lines = new ArrayList<>();
        for (Hook hook : HOOKS) {
            lines.add(hook.name() + ": " + state(hook.target()) + ", handler ran " + hook.hits().get() + " time(s)");
        }
        return lines;
    }

    public static void logStartup() {
        List<String> applied = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (Hook hook : HOOKS) {
            if (state(hook.target()).equals("applied")) {
                applied.add(hook.name());
            } else {
                missing.add(hook.name());
            }
        }
        if (missing.isEmpty()) {
            Cooba.LOGGER.info("Mixins applied: {}", String.join(", ", applied));
        } else {
            Cooba.LOGGER.warn("Mixins applied: {}. NOT applied: {}. The related effects will not work.", applied.isEmpty() ? "none" : String.join(", ", applied), String.join(", ", missing));
        }
    }

    private static String state(String target) {
        try {
            Class<?> type = Class.forName(target, false, MixinDiagnostics.class.getClassLoader());
            return MixinMarker.class.isAssignableFrom(type) ? "applied" : "target found but mixin not applied";
        } catch (ClassNotFoundException | LinkageError exception) {
            return "target class missing";
        }
    }
}
