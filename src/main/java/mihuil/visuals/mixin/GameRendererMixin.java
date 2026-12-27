package mihuil.visuals.mixin;

import mihuil.visuals.Hooks;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void mihuil$zoom(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        if (changingFov) cir.setReturnValue(cir.getReturnValue() * Hooks.fov());
    }

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void mihuil$shake(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        if (Hooks.noShake()) ci.cancel();
    }

    @Inject(method = "showFloatingItem", at = @At("HEAD"), cancellable = true)
    private void mihuil$totem(ItemStack stack, CallbackInfo ci) {
        if (Hooks.noTotemPop()) ci.cancel();
    }

    @Inject(method = "getBasicProjectionMatrix", at = @At("RETURN"))
    private void mihuil$aspect(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        Matrix4f m = cir.getReturnValue();
        m.m00(m.m00() / Hooks.stretch());
    }
}
