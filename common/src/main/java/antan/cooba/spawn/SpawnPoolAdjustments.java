package antan.cooba.spawn;

import antan.cooba.Cooba;
import antan.cooba.ability.AbilityEffects;
import antan.cooba.config.CoobaConfig;
import antan.cooba.util.PlayerLookup;
import antan.cooba.util.Strength;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.api.spawning.detail.PokemonSpawnDetail;
import com.cobblemon.mod.common.api.spawning.detail.SpawnDetail;
import com.cobblemon.mod.common.api.spawning.position.SpawnablePosition;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.pokemon.Species;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

public final class SpawnPoolAdjustments {
    private SpawnPoolAdjustments() {
    }

    public static List<SpawnDetail> adjust(String bucket, SpawnablePosition position, List<SpawnDetail> details) {
        CoobaConfig config = Cooba.config();
        if (details == null || details.isEmpty() || !config.general.enabled || !config.encounter.enabled) {
            return details;
        }
        ServerLevel world = position.getWorld();
        BlockPos pos = position.getPosition();
        Optional<PlayerLookup.Nearest> nearest = PlayerLookup.nearest(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, config.encounter.attributionRadius);
        if (nearest.isEmpty()) {
            return details;
        }
        UUID id = nearest.get().player().getUUID();
        double reduction = AbilityEffects.spawnReductionStrength(id);
        if (bucket != null && reduction > 0.0
            && config.encounter.spawnReductionBuckets.contains(bucket.toLowerCase(Locale.ROOT))
            && world.getRandom().nextDouble() < Strength.scaleChance(config.encounter.spawnReductionChance, reduction)) {
            return new ArrayList<>();
        }
        Optional<AbilityEffects.Forced> forced = AbilityEffects.forcedType(id);
        double radius = config.encounter.typeForceRadius;
        if (forced.isPresent()
            && nearest.get().distanceSquared() <= radius * radius
            && world.getRandom().nextDouble() < Strength.scaleChance(config.encounter.typeForceChance, forced.get().strength())) {
            List<SpawnDetail> matching = new ArrayList<>();
            for (SpawnDetail detail : details) {
                if (matchesType(detail, forced.get().type())) {
                    matching.add(detail);
                }
            }
            if (!matching.isEmpty()) {
                return matching;
            }
        }
        return details;
    }

    private static boolean matchesType(SpawnDetail detail, String type) {
        if (!(detail instanceof PokemonSpawnDetail pokemonDetail)) {
            return false;
        }
        String speciesName = pokemonDetail.getPokemon().getSpecies();
        if (speciesName == null) {
            return false;
        }
        Species species = PokemonSpecies.INSTANCE.getByName(speciesName);
        if (species == null) {
            return false;
        }
        for (ElementalType elementalType : species.getTypes()) {
            if (elementalType.getName().equalsIgnoreCase(type)) {
                return true;
            }
        }
        return false;
    }
}
