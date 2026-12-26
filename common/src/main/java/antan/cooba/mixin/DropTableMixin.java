package antan.cooba.mixin;

import antan.cooba.Cooba;
import antan.cooba.ability.AbilityEffects;
import antan.cooba.config.CoobaConfig;
import antan.cooba.diagnostics.MixinDiagnostics;
import antan.cooba.diagnostics.MixinMarker;
import com.cobblemon.mod.common.api.drop.DropEntry;
import com.cobblemon.mod.common.api.drop.ItemDropEntry;
import com.cobblemon.mod.common.pokemon.Pokemon;
import kotlin.ranges.IntRange;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

@Mixin(targets = "com.cobblemon.mod.common.api.drop.DropTable")
public abstract class DropTableMixin implements MixinMarker {
    @Shadow(remap = false)
    public abstract List<DropEntry> getEntries();

    @Unique
    private Map<ItemDropEntry, Float> cooba$originalPercentages;

    @Inject(method = "drop", at = @At("HEAD"), remap = false, require = 0)
    private void cooba$scaleDropChances(LivingEntity entity, ServerLevel world, Vec3 pos, ServerPlayer player, IntRange amount, Pokemon pokemon, CallbackInfo callbackInfo) {
        MixinDiagnostics.hit("DropTable");
        cooba$restore();
        if (player == null) {
            return;
        }
        OptionalDouble multiplier = AbilityEffects.itemDropMultiplier(player.getUUID());
        if (multiplier.isEmpty()) {
            return;
        }
        CoobaConfig.ItemDrop settings = Cooba.config().itemDrop;
        Map<ItemDropEntry, Float> originals = new IdentityHashMap<>();
        for (DropEntry entry : getEntries()) {
            if (entry instanceof ItemDropEntry itemEntry) {
                float original = itemEntry.getPercentage();
                originals.put(itemEntry, original);
                float scaled = (float) Math.min(settings.maxDropChancePercent, original * multiplier.getAsDouble());
                itemEntry.setPercentage(Math.max(original, scaled));
            }
        }
        cooba$originalPercentages = originals;
    }

    @Inject(method = "drop", at = @At("RETURN"), remap = false, require = 0)
    private void cooba$restoreDropChances(LivingEntity entity, ServerLevel world, Vec3 pos, ServerPlayer player, IntRange amount, Pokemon pokemon, CallbackInfo callbackInfo) {
        cooba$restore();
    }

    @Unique
    private void cooba$restore() {
        Map<ItemDropEntry, Float> originals = cooba$originalPercentages;
        if (originals == null) {
            return;
        }
        for (Map.Entry<ItemDropEntry, Float> entry : originals.entrySet()) {
            entry.getKey().setPercentage(entry.getValue());
        }
        cooba$originalPercentages = null;
    }
}
