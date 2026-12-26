package mihuil.visuals.mixin;

import mihuil.visuals.Hooks;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public class ClientWorldMixin {
    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void mihuil$sky(Vec3d camera, float tickDelta, CallbackInfoReturnable<Integer> cir) {
        if (Hooks.sky()) cir.setReturnValue(Hooks.skyColor());
    }
}
