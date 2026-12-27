package antan.cooba.ability;

import antan.cooba.Cooba;
import antan.cooba.cobblemon.CobblemonAccess;
import antan.cooba.config.CoobaConfig;
import antan.cooba.util.Notifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class LeadAbilityTracker {
    private static final Map<UUID, List<TrackedAbility>> ABILITIES = new ConcurrentHashMap<>();

    private LeadAbilityTracker() {
    }

    public static void tick(MinecraftServer server) {
        CoobaConfig config = Cooba.config();
        if (!config.general.enabled) {
            ABILITIES.clear();
            return;
        }
        if (server.getTickCount() % config.general.abilityCheckIntervalTicks != 0) {
            return;
        }
        Set<UUID> online = new HashSet<>();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            UUID id = player.getUUID();
            online.add(id);
            List<TrackedAbility> current = collect(player, config);
            List<TrackedAbility> previous = ABILITIES.put(id, current);
            announce(player, current, previous == null ? List.of() : previous, config);
        }
        ABILITIES.keySet().removeIf(id -> !online.contains(id));
    }

    public static void clear() {
        ABILITIES.clear();
    }

    public static List<TrackedAbility> tracked(UUID playerId) {
        return ABILITIES.getOrDefault(playerId, List.of());
    }

    public static List<String> abilities(UUID playerId) {
        List<String> names = new ArrayList<>();
        for (TrackedAbility tracked : tracked(playerId)) {
            names.add(tracked.name());
        }
        return names;
    }

    private static List<TrackedAbility> collect(ServerPlayer player, CoobaConfig config) {
        List<String> names = CobblemonAccess.abilityNames(player, config.general.checkWholeParty);
        List<TrackedAbility> result = new ArrayList<>();
        for (int index = 0; index < names.size(); index++) {
            double strength = index == 0 ? 1.0 : config.general.nonLeadStrength;
            if (strength > 0.0) {
                result.add(new TrackedAbility(names.get(index), strength));
            }
        }
        return result;
    }

    private static boolean contains(List<TrackedAbility> list, String name) {
        for (TrackedAbility tracked : list) {
            if (tracked.name().equals(name)) {
                return true;
            }
        }
        return false;
    }

    private static void announce(ServerPlayer player, List<TrackedAbility> current, List<TrackedAbility> previous, CoobaConfig config) {
        if (!config.general.sendActivationMessages || !config.encounter.enabled
            || AbilityEffects.encounterDelayMultiplier(player.getUUID()) >= 1.0) {
            return;
        }
        for (TrackedAbility tracked : current) {
            String ability = tracked.name();
            if (contains(previous, ability) || !config.encounter.increasedRateAbilities.contains(ability)) {
                continue;
            }
            String display = ability.substring(0, 1).toUpperCase(Locale.ROOT) + ability.substring(1);
            Notifier.chat(player, config.messages.activation, "ability", display);
            return;
        }
    }
}
