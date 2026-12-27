package antan.cooba.mixin;

import antan.cooba.diagnostics.MixinDiagnostics;
import antan.cooba.diagnostics.MixinMarker;
import antan.cooba.spawn.SpawnPoolAdjustments;
import com.cobblemon.mod.common.api.spawning.detail.SpawnAction;
import com.cobblemon.mod.common.api.spawning.selection.FlatSpawnablePositionWeightedSelector;
import com.cobblemon.mod.common.api.spawning.spawner.Spawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.cobblemon.mod.common.api.spawning.selection.FlatSpawnablePositionWeightedSelector")
public abstract class SpawnSelectorMixin implements MixinMarker {
    @Inject(
        method = "selectSpawnAction(Lcom/cobblemon/mod/common/api/spawning/spawner/Spawner;Ljava/lang/String;Lcom/cobblemon/mod/common/api/spawning/selection/FlatSpawnablePositionWeightedSelector$SeparatedSelectionData;)Lcom/cobblemon/mod/common/api/spawning/detail/SpawnAction;",
        at = @At("HEAD"),
        remap = false,
        require = 0
    )
    private void cooba$adjustSelection(Spawner spawner, String bucket, FlatSpawnablePositionWeightedSelector.SeparatedSelectionData data, CallbackInfoReturnable<SpawnAction<?>> callback) {
        MixinDiagnostics.hit("SpawnSelector");
        SpawnPoolAdjustments.adjust(bucket, data);
    }
}
