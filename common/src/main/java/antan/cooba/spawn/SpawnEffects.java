package antan.cooba.spawn;

import antan.cooba.Cooba;
import antan.cooba.ability.AbilityEffects;
import antan.cooba.cobblemon.CobblemonAccess;
import antan.cooba.config.CoobaConfig;
import antan.cooba.util.PlayerLookup;
import antan.cooba.util.Strength;
import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

import java.util.Optional;
import java.util.UUID;

public final class SpawnEffects {
    private SpawnEffects() {
    }

    public static void apply(PokemonEntity entity, PokemonProperties fixed, BlockPos pos) {
        CoobaConfig config = Cooba.config();
        if (!config.general.enabled || !config.encounter.enabled) {
            return;
        }
        if (!(entity.level() instanceof ServerLevel level)) {
            return;
        }
        Optional<PlayerLookup.Nearest> nearest = PlayerLookup.nearest(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, config.encounter.attributionRadius);
        if (nearest.isEmpty()) {
            return;
        }
        ServerPlayer player = nearest.get().player();
        UUID id = player.getUUID();
        Pokemon wild = entity.getPokemon();
        RandomSource random = level.getRandom();
        boolean wholeParty = config.general.checkWholeParty;

        double levelStrength = AbilityEffects.levelMatchStrength(id);
        if (levelStrength > 0.0 && random.nextDouble() < levelStrength) {
            CobblemonAccess.firstWithAbility(player, config.encounter.levelMatchAbilities, wholeParty)
                .ifPresent(holder -> wild.setLevel(Math.max(1, Math.min(100, holder.getLevel()))));
        }

        boolean genderFixed = fixed != null && fixed.getGender() != null;
        double genderStrength = AbilityEffects.genderLureStrength(id);
        if ("spawn".equals(config.encounter.genderLureTrigger) && !genderFixed && genderStrength > 0.0
            && random.nextDouble() < Strength.scaleChance(config.encounter.genderLureChance, genderStrength)) {
            CobblemonAccess.firstWithAbility(player, config.encounter.genderLureAbilities, wholeParty)
                .ifPresent(holder -> GenderLure.apply(wild, holder));
        }

        boolean shinyFixed = fixed != null && fixed.getShiny() != null;
        double shinyStrength = AbilityEffects.shinyLureStrength(id);
        if (!shinyFixed && !wild.getShiny() && shinyStrength > 0.0
            && random.nextDouble() < Strength.scaleChance(config.encounter.shinyLureChance, shinyStrength)) {
            wild.setShiny(true);
        }

        boolean natureFixed = fixed != null && fixed.getNature() != null;
        double syncStrength = AbilityEffects.synchronizeStrength(id);
        if ("spawn".equals(config.synchronize.trigger) && !natureFixed && syncStrength > 0.0
            && random.nextDouble() < Strength.scaleChance(config.synchronize.chance, syncStrength)) {
            CobblemonAccess.firstWithAbility(player, config.synchronize.abilities, wholeParty)
                .ifPresent(holder -> wild.setNature(holder.getNature()));
        }
    }
}
