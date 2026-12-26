package antan.cooba.command;

import antan.cooba.Cooba;
import antan.cooba.ability.AbilityEffects;
import antan.cooba.ability.LeadAbilityTracker;
import antan.cooba.ability.TrackedAbility;
import antan.cooba.cobblemon.CobblemonAccess;
import antan.cooba.config.CoobaConfig;
import antan.cooba.preferences.PlayerPreferences;
import antan.cooba.reward.RewardMath;
import antan.cooba.util.Strength;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.UUID;

public final class StatusReport {
    private StatusReport() {
    }

    public static List<String> lines(ServerPlayer player) {
        CoobaConfig config = Cooba.config();
        List<String> lines = new ArrayList<>();
        if (!config.general.enabled) {
            lines.add("Cooba is disabled in the config.");
            return lines;
        }
        UUID id = player.getUUID();
        List<TrackedAbility> tracked = LeadAbilityTracker.tracked(id);
        if (tracked.isEmpty()) {
            lines.add("No ability is being tracked for you right now.");
        } else {
            List<String> parts = new ArrayList<>();
            for (TrackedAbility ability : tracked) {
                parts.add(ability.strength() >= 1.0 ? ability.name() + " (lead)" : ability.name() + " (strength " + number(ability.strength()) + ")");
            }
            lines.add("Tracked abilities: " + String.join(", ", parts));
        }
        encounterLines(id, config, lines);
        OptionalDouble drops = AbilityEffects.itemDropMultiplier(id);
        if (drops.isPresent()) {
            lines.add("Wild item drop chance: x" + number(drops.getAsDouble()) + " (capped at " + number(config.itemDrop.maxDropChancePercent) + "%)");
        }
        OptionalDouble fishing = AbilityEffects.fishingBiteMultiplier(id);
        if (fishing.isPresent()) {
            lines.add("Fishing bite time: x" + number(fishing.getAsDouble()));
        }
        rewardLines(player, config, lines);
        double sync = AbilityEffects.synchronizeStrength(id);
        if (sync > 0.0) {
            lines.add("Synchronize: " + percent(Strength.scaleChance(config.synchronize.chance, sync)) + " chance, applied on " + config.synchronize.trigger);
        }
        lines.add("Action-bar messages: " + (PlayerPreferences.messagesEnabled(id) ? "on" : "off"));
        return lines;
    }

    private static void encounterLines(UUID id, CoobaConfig config, List<String> lines) {
        if (AbilityEffects.hasEncounterRateModifier(id)) {
            double multiplier = AbilityEffects.encounterDelayMultiplier(id);
            lines.add("Wild encounter delay: x" + number(multiplier) + (multiplier < 1.0 ? " (encounters come faster)" : " (encounters come slower)"));
        }
        double level = AbilityEffects.levelMatchStrength(id);
        if (level > 0.0) {
            lines.add("Wild levels match your Pokemon: " + percent(level) + " of spawns");
        }
        Optional<AbilityEffects.Forced> forced = AbilityEffects.forcedType(id);
        if (forced.isPresent()) {
            lines.add("Favors the " + forced.get().type() + " type: " + percent(Strength.scaleChance(config.encounter.typeForceChance, forced.get().strength()))
                + " chance within " + number(config.encounter.typeForceRadius) + " blocks");
        }
        double gender = AbilityEffects.genderLureStrength(id);
        if (gender > 0.0) {
            lines.add("Gender lure: " + percent(Strength.scaleChance(config.encounter.genderLureChance, gender)) + " chance, applied on " + config.encounter.genderLureTrigger);
        }
        double shiny = AbilityEffects.shinyLureStrength(id);
        if (shiny > 0.0) {
            lines.add("Shiny lure: " + percent(Strength.scaleChance(config.encounter.shinyLureChance, shiny)) + " chance per spawn");
        }
        double reduction = AbilityEffects.spawnReductionStrength(id);
        if (reduction > 0.0) {
            lines.add("Spawn reduction: " + percent(Strength.scaleChance(config.encounter.spawnReductionChance, reduction))
                + " chance to skip " + String.join("/", config.encounter.spawnReductionBuckets) + " spawns");
        }
    }

    private static void rewardLines(ServerPlayer player, CoobaConfig config, List<String> lines) {
        if (!config.battleRewards.enabled) {
            return;
        }
        for (Pokemon pokemon : CobblemonAccess.party(player)) {
            String ability = CobblemonAccess.abilityName(pokemon);
            String name = pokemon.getSpecies().getName() + " Lv" + pokemon.getLevel();
            CoobaConfig.HoneyGather honey = config.battleRewards.honeyGather;
            CoobaConfig.Pickup pickup = config.battleRewards.pickup;
            if (honey.enabled && honey.abilities.contains(ability)) {
                int chance = RewardMath.honeyChancePercent(pokemon.getLevel(), honey.levelStep, honey.chancePercentPerStep, honey.maxChancePercent);
                lines.add(name + ": Honey Gather finds " + honey.item + " " + chance + "% of battles won");
            } else if (pickup.enabled && pickup.abilities.contains(ability)) {
                lines.add(name + ": Pickup finds an item " + pickup.chancePercent + "% of battles won");
            }
        }
    }

    private static String number(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private static String percent(double fraction) {
        return String.format(Locale.ROOT, "%.0f%%", fraction * 100.0);
    }
}
