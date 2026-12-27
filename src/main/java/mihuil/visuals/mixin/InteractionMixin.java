package mihuil.visuals.mixin;

import mihuil.visuals.Hooks;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public class InteractionMixin {
    @Inject(method = "attackBlock", at = @At("HEAD"), cancellable = true)
    private void mihuil$start(BlockPos pos, Direction side, CallbackInfoReturnable<Boolean> cir) {
        if (Hooks.saveTool()) cir.setReturnValue(false);
    }

    @Inject(method = "updateBlockBreakingProgress", at = @At("HEAD"), cancellable = true)
    private void mihuil$dig(BlockPos pos, Direction side, CallbackInfoReturnable<Boolean> cir) {
        if (Hooks.saveTool()) cir.setReturnValue(false);
    }
}
