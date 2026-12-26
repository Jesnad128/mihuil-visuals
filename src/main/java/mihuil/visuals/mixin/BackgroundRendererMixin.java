package mihuil.visuals.mixin;

import mihuil.visuals.Hooks;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Fog;
import net.minecraft.entity.effect.StatusEffects;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BackgroundRenderer.class)
public class BackgroundRendererMixin {
    @Inject(method = "applyFog", at = @At("RETURN"), cancellable = true)
    private static void mihuil$fog(Camera camera, BackgroundRenderer.FogType type, Vector4f color, float viewDistance,
                                   boolean thick, float tickDelta, CallbackInfoReturnable<Fog> cir) {
        var player = MinecraftClient.getInstance().player;
        // Под водой, в лаве и при слепоте туман не меняем: это было бы преимуществом.
        if (!Hooks.fog() || player == null || camera.getSubmersionType() != CameraSubmersionType.NONE
                || player.hasStatusEffect(StatusEffects.BLINDNESS) || player.hasStatusEffect(StatusEffects.DARKNESS)) return;
        int c = Hooks.fogColor();
        cir.setReturnValue(new Fog(viewDistance * Hooks.fogStart(), viewDistance * Hooks.fogEnd(), cir.getReturnValue().shape(),
                (c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f, 1f));
    }
}
