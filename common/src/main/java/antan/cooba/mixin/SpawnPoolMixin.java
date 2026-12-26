package antan.cooba.mixin;

import antan.cooba.diagnostics.MixinDiagnostics;
import antan.cooba.diagnostics.MixinMarker;
import antan.cooba.spawn.SpawnPoolAdjustments;
import com.cobblemon.mod.common.api.spawning.detail.SpawnDetail;
import com.cobblemon.mod.common.api.spawning.position.SpawnablePosition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(targets = "com.cobblemon.mod.common.api.spawning.detail.SpawnPool")
public abstract class SpawnPoolMixin implements MixinMarker {
    @Inject(method = "retrieve", at = @At("RETURN"), cancellable = true, remap = false)
    private void cooba$adjustPool(String bucket, SpawnablePosition position, CallbackInfoReturnable<List<SpawnDetail>> callback) {
        MixinDiagnostics.hit("SpawnPool");
        List<SpawnDetail> original = callback.getReturnValue();
        List<SpawnDetail> adjusted = SpawnPoolAdjustments.adjust(bucket, position, original);
        if (adjusted != original) {
            callback.setReturnValue(adjusted);
        }
    }
}
