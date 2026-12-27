package mihuil.visuals.mixin;

import mihuil.visuals.Hooks;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ItemEntityRenderer.class)
public class ItemEntityRendererMixin {
    private static final String RENDER = "render(Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V";

    /** Без покачивания: sin = -1 даёт нулевой подъём. */
    @Redirect(method = RENDER, at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;sin(F)F"))
    private float mihuil$bob(float value) {
        return Hooks.itemPhysics() ? -1 : MathHelper.sin(value);
    }

    /** Вместо вращения предмет лежит: плоские — плашмя, блоки — просто повёрнуты. */
    @Redirect(method = RENDER, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/util/math/MatrixStack;multiply(Lorg/joml/Quaternionf;)V"))
    private void mihuil$lie(MatrixStack stack, Quaternionf spin, ItemEntityRenderState state, MatrixStack matrices,
                            VertexConsumerProvider consumers, int light) {
        if (!Hooks.itemPhysics()) {
            stack.multiply(spin);
            return;
        }
        float size = Hooks.itemSize();
        stack.scale(size, size, size);
        stack.multiply(RotationAxis.POSITIVE_Y.rotation(state.uniqueOffset));
        if (!state.itemRenderState.hasDepth()) {
            stack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90));
            stack.translate(0, -0.12, 0.09);
        }
    }
}
