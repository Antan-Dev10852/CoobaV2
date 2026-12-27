package antan.cooba.spawn;

import antan.cooba.Cooba;
import antan.cooba.ability.AbilityEffects;
import antan.cooba.config.CoobaConfig;
import antan.cooba.util.PlayerLookup;
import antan.cooba.util.Strength;
import com.cobblemon.mod.common.api.spawning.selection.FlatSpawnablePositionWeightedSelector;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.api.spawning.detail.PokemonSpawnDetail;
import com.cobblemon.mod.common.api.spawning.detail.SpawnDetail;
import com.cobblemon.mod.common.api.spawning.position.SpawnablePosition;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.pokemon.Species;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

public final class SpawnPoolAdjustments {
    private SpawnPoolAdjustments() {
    }

    public static void adjust(String bucket, FlatSpawnablePositionWeightedSelector.SeparatedSelectionData data) {
        CoobaConfig config = Cooba.config();
        if (bucket == null || !config.general.enabled || !config.encounter.enabled || data.getSpawnablePositions().isEmpty()) {
            return;
        }
        if (data.getContext().putIfAbsent(Cooba.MOD_ID + ":" + bucket, Boolean.TRUE) != null) {
            return;
        }
        SpawnablePosition position = data.getSpawnablePositions().get(0);
        ServerLevel world = position.getWorld();
        BlockPos pos = position.getPosition();
        Optional<PlayerLookup.Nearest> nearest = PlayerLookup.nearest(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, config.encounter.attributionRadius);
        if (nearest.isEmpty()) {
            return;
        }
        UUID id = nearest.get().player().getUUID();
        double reduction = AbilityEffects.spawnReductionStrength(id);
        if (reduction > 0.0
            && config.encounter.spawnReductionBuckets.contains(bucket.toLowerCase(Locale.ROOT))
            && world.getRandom().nextDouble() < Strength.scaleChance(config.encounter.spawnReductionChance, reduction)) {
            data.getDataForBucket(bucket).clear();
            return;
        }
        Optional<AbilityEffects.Forced> forced = AbilityEffects.forcedType(id);
        double radius = config.encounter.typeForceRadius;
        if (forced.isEmpty()
            || nearest.get().distanceSquared() > radius * radius
            || world.getRandom().nextDouble() >= Strength.scaleChance(config.encounter.typeForceChance, forced.get().strength())) {
            return;
        }
        String type = forced.get().type();
        var bucketData = data.getDataForBucket(bucket);
        boolean available = bucketData.values().stream()
            .anyMatch(selection -> selection.getSpawnToSpawnablePosition().keySet().stream().anyMatch(detail -> matchesType(detail, type)));
        if (!available) {
            return;
        }
        bucketData.values().forEach(selection -> selection.removeSpawnDetails(detail -> !matchesType(detail, type)));
        bucketData.values().removeIf(selection -> selection.getSpawnToSpawnablePosition().isEmpty());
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
