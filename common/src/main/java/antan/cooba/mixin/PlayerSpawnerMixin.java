package antan.cooba.mixin;

import antan.cooba.ability.AbilityEffects;
import antan.cooba.diagnostics.MixinDiagnostics;
import antan.cooba.diagnostics.MixinMarker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(targets = "com.cobblemon.mod.common.api.spawning.spawner.PlayerSpawner")
public abstract class PlayerSpawnerMixin implements MixinMarker {
    @Shadow(remap = false)
    public abstract UUID getUuid();

    @Shadow(remap = false)
    public abstract boolean getActive();

    @Shadow(remap = false)
    public abstract float getTicksUntilNextSpawn();

    @Shadow(remap = false)
    public abstract void setTicksUntilNextSpawn(float value);

    @Shadow(remap = false)
    public abstract float getTickTimerMultiplier();

    @Inject(method = "tick", at = @At("HEAD"), remap = false)
    private void cooba$adjustEncounterRate(CallbackInfo callbackInfo) {
        if (!getActive()) {
            return;
        }
        MixinDiagnostics.hit("PlayerSpawner");
        UUID id = getUuid();
        if (!AbilityEffects.hasEncounterRateModifier(id)) {
            return;
        }
        double multiplier = AbilityEffects.encounterDelayMultiplier(id);
        double adjustment = getTickTimerMultiplier() * (1.0 - 1.0 / multiplier);
        setTicksUntilNextSpawn((float) (getTicksUntilNextSpawn() + adjustment));
    }
}
