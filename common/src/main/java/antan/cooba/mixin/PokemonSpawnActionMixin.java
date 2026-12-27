package antan.cooba.mixin;

import antan.cooba.diagnostics.MixinDiagnostics;
import antan.cooba.diagnostics.MixinMarker;
import antan.cooba.spawn.SpawnEffects;
import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.api.spawning.detail.PokemonSpawnAction;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.cobblemon.mod.common.api.spawning.detail.PokemonSpawnAction")
public abstract class PokemonSpawnActionMixin implements MixinMarker {
    @Unique
    private boolean cooba$applied;

    @Inject(
        method = "createEntity()Lcom/cobblemon/mod/common/entity/pokemon/PokemonEntity;",
        at = @At("RETURN"),
        remap = false,
        require = 0
    )
    private void cooba$applySpawnEffects(CallbackInfoReturnable<PokemonEntity> callback) {
        if (cooba$applied) {
            return;
        }
        cooba$applied = true;
        MixinDiagnostics.hit("PokemonSpawnAction");
        PokemonEntity entity = callback.getReturnValue();
        if (entity == null) {
            return;
        }
        Object self = this;
        if (self instanceof PokemonSpawnAction action) {
            SpawnEffects.apply(entity, action.getProps(), action.getSpawnablePosition().getPosition());
        }
    }
}
