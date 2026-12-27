package mihuil.visuals.mixin;

import mihuil.visuals.Hooks;
import net.minecraft.util.Arm;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "applySwingOffset", at = @At("HEAD"), cancellable = true)
    private void mihuil$swing(MatrixStack matrices, Arm arm, float progress, CallbackInfo ci) {
        if (Hooks.swing(matrices, arm == Arm.RIGHT ? 1 : -1, progress)) ci.cancel();
    }

    @Unique
    private boolean mihuil$pushed;

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void mihuil$before(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
                               ItemStack item, float equip, MatrixStack matrices, VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        mihuil$pushed = Hooks.hands();
        if (!mihuil$pushed) return;
        matrices.push();
        float side = hand == Hand.MAIN_HAND ? 1 : -1;
        matrices.translate(Hooks.hand("X") * side, Hooks.hand("Y"), Hooks.hand("Z"));
        float size = Hooks.hand("Размер");
        matrices.scale(size, size, size);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void mihuil$after(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
                              ItemStack item, float equip, MatrixStack matrices, VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        if (mihuil$pushed) matrices.pop();
        mihuil$pushed = false;
    }
}
