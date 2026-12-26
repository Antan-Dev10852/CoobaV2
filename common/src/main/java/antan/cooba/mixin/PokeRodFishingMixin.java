package antan.cooba.mixin;

import antan.cooba.ability.AbilityEffects;
import antan.cooba.diagnostics.MixinDiagnostics;
import antan.cooba.diagnostics.MixinMarker;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.OptionalDouble;

@Mixin(targets = "com.cobblemon.mod.common.entity.fishing.PokeRodFishingBobberEntity")
public abstract class PokeRodFishingMixin implements MixinMarker {
    @Inject(method = "alterBiteTimeAttempt", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
    private void cooba$shortenBiteTime(int biteTime, ItemStack stack, CallbackInfoReturnable<Integer> callback) {
        MixinDiagnostics.hit("PokeRodFishingBobberEntity");
        Object self = this;
        if (!(self instanceof Projectile projectile) || !(projectile.getOwner() instanceof ServerPlayer player)) {
            return;
        }
        OptionalDouble multiplier = AbilityEffects.fishingBiteMultiplier(player.getUUID());
        if (multiplier.isEmpty()) {
            return;
        }
        int adjusted = (int) Math.max(1, Math.round(callback.getReturnValue() * multiplier.getAsDouble()));
        callback.setReturnValue(adjusted);
    }
}
