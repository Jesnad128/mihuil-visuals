package mihuil.visuals.mixin;

import mihuil.visuals.Hooks;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EndCrystalEntityRenderer;
import net.minecraft.client.render.entity.model.EndCrystalEntityModel;
import net.minecraft.client.render.entity.state.EndCrystalEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.decoration.EndCrystalEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EndCrystalEntityRenderer.class)
public class EndCrystalRendererMixin {
    private static final String RENDER = "render(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V";

    @Inject(method = "updateRenderState(Lnet/minecraft/entity/decoration/EndCrystalEntity;Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;F)V", at = @At("TAIL"))
    private void mihuil$spin(EndCrystalEntity entity, EndCrystalEntityRenderState state, float delta, CallbackInfo ci) {
        if (Hooks.crystals()) state.age *= Hooks.crystalSpin();
    }

    @Inject(method = RENDER, at = @At("HEAD"))
    private void mihuil$before(EndCrystalEntityRenderState state, MatrixStack matrices, VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        matrices.push();
        if (Hooks.crystals()) {
            float size = Hooks.crystalSize();
            matrices.scale(size, size, size);
        }
    }

    @Inject(method = RENDER, at = @At("RETURN"))
    private void mihuil$after(EndCrystalEntityRenderState state, MatrixStack matrices, VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        matrices.pop();
    }

    @Redirect(method = RENDER, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/entity/model/EndCrystalEntityModel;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;II)V"))
    private void mihuil$color(EndCrystalEntityModel model, MatrixStack matrices, VertexConsumer vertices, int light, int overlay) {
        model.render(matrices, vertices, light, overlay, Hooks.crystalColor());
    }
}
