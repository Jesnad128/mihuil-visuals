package mihuil.visuals.mixin;

import mihuil.visuals.Hooks;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getBasicProjectionMatrix", at = @At("RETURN"))
    private void mihuil$aspect(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        Matrix4f m = cir.getReturnValue();
        m.m00(m.m00() / Hooks.stretch());
    }
}
