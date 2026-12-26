package antan.cooba.reward;

import antan.cooba.Cooba;
import antan.cooba.cobblemon.CobblemonAccess;
import antan.cooba.config.CoobaConfig;
import antan.cooba.server.ServerContext;
import antan.cooba.util.Notifier;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.events.battles.BattleVictoryEvent;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public final class BattleRewards {
    private BattleRewards() {
    }

    public static void onVictory(BattleVictoryEvent event) {
        CoobaConfig config = Cooba.config();
        if (!config.general.enabled || !config.battleRewards.enabled) {
            return;
        }
        Optional<MinecraftServer> server = ServerContext.get();
        if (server.isEmpty()) {
            return;
        }
        Set<UUID> rewarded = new HashSet<>();
        for (BattleActor actor : event.getWinners()) {
            for (UUID id : actor.getPlayerUUIDs()) {
                if (!rewarded.add(id)) {
                    continue;
                }
                ServerPlayer player = server.get().getPlayerList().getPlayer(id);
                if (player != null) {
                    rewardParty(player, config);
                }
            }
        }
    }

    private static void rewardParty(ServerPlayer player, CoobaConfig config) {
        CoobaConfig.HoneyGather honey = config.battleRewards.honeyGather;
        CoobaConfig.Pickup pickup = config.battleRewards.pickup;
        for (Pokemon pokemon : CobblemonAccess.party(player)) {
            String ability = CobblemonAccess.abilityName(pokemon);
            if (honey.enabled && honey.abilities.contains(ability)) {
                if (honey.onlyWhenHeldItemEmpty && !pokemon.heldItem().isEmpty()) {
                    continue;
                }
                int chance = RewardMath.honeyChancePercent(pokemon.getLevel(), honey.levelStep, honey.chancePercentPerStep, honey.maxChancePercent);
                if (player.getRandom().nextInt(100) < chance) {
                    resolve(honey.item).ifPresent(item -> {
                        give(pokemon, player, item);
                        notify(player, config.messages.honeyGather, pokemon, item);
                    });
                }
            } else if (pickup.enabled && pickup.abilities.contains(ability)) {
                if (pickup.onlyWhenHeldItemEmpty && !pokemon.heldItem().isEmpty()) {
                    continue;
                }
                if (player.getRandom().nextInt(100) < pickup.chancePercent) {
                    PickupPool.pick(pickup, player.getRandom()).ifPresent(item -> {
                        give(pokemon, player, item);
                        notify(player, config.messages.pickup, pokemon, item);
                    });
                }
            }
        }
    }

    private static void notify(ServerPlayer player, String template, Pokemon pokemon, Item item) {
        Notifier.actionBar(player, template, "pokemon", pokemon.getSpecies().getName(), "item", item.getDescription().getString());
    }

    private static Optional<Item> resolve(String id) {
        ResourceLocation parsed = ResourceLocation.tryParse(id);
        if (parsed == null) {
            return Optional.empty();
        }
        return BuiltInRegistries.ITEM.getOptional(parsed).filter(item -> item != Items.AIR);
    }

    private static void give(Pokemon pokemon, ServerPlayer player, Item item) {
        ItemStack previous = pokemon.swapHeldItem(new ItemStack(item), false, false);
        if (!previous.isEmpty()) {
            player.getInventory().placeItemBackInInventory(previous);
        }
    }
}
