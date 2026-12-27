package antan.cooba.mixin;

import antan.cooba.Cooba;
import antan.cooba.ability.AbilityEffects;
import antan.cooba.diagnostics.MixinDiagnostics;
import antan.cooba.diagnostics.MixinMarker;
import com.cobblemon.mod.common.api.drop.DropEntry;
import com.cobblemon.mod.common.api.drop.DropTable;
import com.cobblemon.mod.common.api.drop.ItemDropEntry;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.OptionalDouble;

@Mixin(targets = "com.cobblemon.mod.common.entity.pokemon.PokemonServerDelegate")
public abstract class PokemonDeathDropsMixin implements MixinMarker {
    @Shadow(remap = false)
    public abstract PokemonEntity getEntity();

    @Unique
    private Map<ItemDropEntry, Float> cooba$originalPercentages;

    @Inject(method = "doDeathDrops", at = @At("HEAD"), remap = false, require = 0)
    private void cooba$scaleDropChances(CallbackInfo callbackInfo) {
        MixinDiagnostics.hit("PokemonServerDelegate");
        cooba$restore();
        PokemonEntity entity = getEntity();
        ServerPlayer player = entity.getKiller();
        if (player == null) {
            return;
        }
        OptionalDouble multiplier = AbilityEffects.itemDropMultiplier(player.getUUID());
        if (multiplier.isEmpty()) {
            return;
        }
        DropTable table = entity.getDrops() != null ? entity.getDrops() : entity.getPokemon().getForm().getDrops();
        double maximum = Cooba.config().itemDrop.maxDropChancePercent;
        Map<ItemDropEntry, Float> originals = new IdentityHashMap<>();
        for (DropEntry entry : table.getEntries()) {
            if (entry instanceof ItemDropEntry itemEntry) {
                float original = itemEntry.getPercentage();
                originals.put(itemEntry, original);
                float scaled = (float) Math.min(maximum, original * multiplier.getAsDouble());
                itemEntry.setPercentage(Math.max(original, scaled));
            }
        }
        cooba$originalPercentages = originals;
    }

    @Inject(method = "doDeathDrops", at = @At("RETURN"), remap = false, require = 0)
    private void cooba$restoreDropChances(CallbackInfo callbackInfo) {
        cooba$restore();
    }

    @Unique
    private void cooba$restore() {
        Map<ItemDropEntry, Float> originals = cooba$originalPercentages;
        if (originals == null) {
            return;
        }
        originals.forEach(ItemDropEntry::setPercentage);
        cooba$originalPercentages = null;
    }
}
