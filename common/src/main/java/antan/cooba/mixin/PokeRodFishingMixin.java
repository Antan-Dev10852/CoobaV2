package antan.cooba.mixin;

import antan.cooba.ability.AbilityEffects;
import antan.cooba.diagnostics.MixinDiagnostics;
import antan.cooba.diagnostics.MixinMarker;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.Projectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.OptionalDouble;

@Mixin(targets = "com.cobblemon.mod.common.entity.fishing.PokeRodFishingBobberEntity")
public abstract class PokeRodFishingMixin implements MixinMarker {
    @Shadow(remap = false)
    private int waitCountdown;

    @Inject(
        method = "tickFishingLogic",
        at = @At(value = "INVOKE", target = "Lcom/cobblemon/mod/common/entity/fishing/PokeRodFishingBobberEntity;checkReduceBiteTime"),
        remap = false,
        require = 0
    )
    private void cooba$shortenBiteTime(CallbackInfo callbackInfo) {
        MixinDiagnostics.hit("PokeRodFishingBobberEntity");
        Object self = this;
        if (!(self instanceof Projectile projectile) || !(projectile.getOwner() instanceof ServerPlayer player)) {
            return;
        }
        OptionalDouble multiplier = AbilityEffects.fishingBiteMultiplier(player.getUUID());
        if (multiplier.isPresent()) {
            waitCountdown = (int) Math.max(1, Math.round(waitCountdown * multiplier.getAsDouble()));
        }
    }
}
