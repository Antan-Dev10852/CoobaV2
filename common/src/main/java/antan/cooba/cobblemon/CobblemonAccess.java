package antan.cooba.cobblemon;

import antan.cooba.Cooba;
import antan.cooba.util.AbilityNames;
import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.abilities.Ability;
import com.cobblemon.mod.common.api.storage.party.PlayerPartyStore;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public final class CobblemonAccess {
    private CobblemonAccess() {
    }

    public static Optional<Pokemon> lead(ServerPlayer player) {
        try {
            PlayerPartyStore party = Cobblemon.INSTANCE.getStorage().getParty(player);
            return Optional.ofNullable(party.get(0));
        } catch (RuntimeException exception) {
            logFailure(player, exception);
            return Optional.empty();
        }
    }

    public static List<Pokemon> party(ServerPlayer player) {
        List<Pokemon> result = new ArrayList<>();
        try {
            PlayerPartyStore party = Cobblemon.INSTANCE.getStorage().getParty(player);
            for (Pokemon pokemon : party) {
                result.add(pokemon);
            }
        } catch (RuntimeException exception) {
            logFailure(player, exception);
        }
        return result;
    }

    public static Optional<Pokemon> firstWithAbility(ServerPlayer player, Collection<String> abilities, boolean wholeParty) {
        List<Pokemon> party = party(player);
        int limit = wholeParty ? party.size() : Math.min(1, party.size());
        for (int index = 0; index < limit; index++) {
            if (abilities.contains(abilityName(party.get(index)))) {
                return Optional.of(party.get(index));
            }
        }
        return Optional.empty();
    }

    public static String abilityName(Pokemon pokemon) {
        Ability ability = pokemon.getAbility();
        return AbilityNames.normalize(ability.getName());
    }

    public static List<String> abilityNames(ServerPlayer player, boolean wholeParty) {
        List<String> result = new ArrayList<>();
        if (wholeParty) {
            for (Pokemon pokemon : party(player)) {
                addDistinct(result, abilityName(pokemon));
            }
        } else {
            lead(player).ifPresent(pokemon -> addDistinct(result, abilityName(pokemon)));
        }
        return result;
    }

    private static void addDistinct(List<String> target, String ability) {
        if (!ability.isEmpty() && !target.contains(ability)) {
            target.add(ability);
        }
    }

    private static void logFailure(ServerPlayer player, RuntimeException exception) {
        if (Cooba.config().general.debugLogging) {
            Cooba.LOGGER.warn("Could not read party of {}", player.getGameProfile().getName(), exception);
        }
    }
}
