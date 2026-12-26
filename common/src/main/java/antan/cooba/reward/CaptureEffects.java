package antan.cooba.reward;

import antan.cooba.Cooba;
import antan.cooba.ability.AbilityEffects;
import antan.cooba.cobblemon.CobblemonAccess;
import antan.cooba.config.CoobaConfig;
import antan.cooba.spawn.GenderLure;
import antan.cooba.util.Notifier;
import antan.cooba.util.Strength;
import com.cobblemon.mod.common.api.events.pokemon.PokemonCapturedEvent;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

public final class CaptureEffects {
    private CaptureEffects() {
    }

    public static void onCaptured(PokemonCapturedEvent event) {
        CoobaConfig config = Cooba.config();
        if (!config.general.enabled) {
            return;
        }
        ServerPlayer player = event.getPlayer();
        Pokemon captured = event.getPokemon();
        UUID id = player.getUUID();
        boolean wholeParty = config.general.checkWholeParty;

        double syncStrength = AbilityEffects.synchronizeStrength(id);
        if ("capture".equals(config.synchronize.trigger) && syncStrength > 0.0
            && player.getRandom().nextDouble() < Strength.scaleChance(config.synchronize.chance, syncStrength)) {
            CobblemonAccess.firstWithAbility(player, config.synchronize.abilities, wholeParty).ifPresent(holder -> {
                captured.setNature(holder.getNature());
                Notifier.actionBar(player, config.messages.synchronize,
                    "pokemon", captured.getSpecies().getName(), "nature", holder.getNature().getName().getPath());
            });
        }

        double genderStrength = AbilityEffects.genderLureStrength(id);
        if (config.encounter.enabled && "capture".equals(config.encounter.genderLureTrigger) && genderStrength > 0.0
            && player.getRandom().nextDouble() < Strength.scaleChance(config.encounter.genderLureChance, genderStrength)) {
            CobblemonAccess.firstWithAbility(player, config.encounter.genderLureAbilities, wholeParty)
                .ifPresent(holder -> GenderLure.apply(captured, holder));
        }
    }
}
