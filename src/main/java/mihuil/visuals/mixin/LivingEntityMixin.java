package mihuil.visuals.mixin;

import mihuil.visuals.Effects;
import mihuil.visuals.Hooks;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Inject(method = "getHandSwingDuration", at = @At("RETURN"), cancellable = true)
    private void mihuil$swing(CallbackInfoReturnable<Integer> cir) {
        int ticks = Hooks.swingTicks(this);
        if (ticks > 0) cir.setReturnValue(ticks);
    }

    @Inject(method = "handleStatus", at = @At("HEAD"))
    private void mihuil$totem(byte status, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!self.getWorld().isClient) return;
        if (status == 35) Effects.totem(self);
        Hooks.status(self, status);
    }
}
