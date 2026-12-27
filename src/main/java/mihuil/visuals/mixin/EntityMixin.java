package mihuil.visuals.mixin;

import mihuil.visuals.Hooks;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void mihuil$look(double dx, double dy, CallbackInfo ci) {
        if (Hooks.look(this, dx, dy)) ci.cancel();
    }
}
