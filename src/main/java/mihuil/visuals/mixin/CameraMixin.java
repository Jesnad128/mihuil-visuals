package mihuil.visuals.mixin;

import mihuil.visuals.Hooks;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow protected abstract void setRotation(float yaw, float pitch);
    @Shadow protected abstract void setPos(Vec3d pos);
    @Shadow protected abstract void moveBy(float x, float y, float z);
    @Shadow private float clipToSpace(float distance) { return distance; }

    @Inject(method = "update", at = @At("TAIL"))
    private void mihuil$look(BlockView area, Entity focused, boolean thirdPerson, boolean inverse, float tickDelta, CallbackInfo ci) {
        if (!Hooks.looking() || !thirdPerson) return;
        setRotation(Hooks.lookYaw(), Hooks.lookPitch());
        setPos(focused.getCameraPosVec(tickDelta));
        moveBy(-clipToSpace(Hooks.lookDistance()), 0, 0);
    }

    @ModifyVariable(method = "clipToSpace", at = @At("HEAD"), argsOnly = true)
    private float mihuil$smooth(float distance) {
        return Hooks.cameraDistance(distance);
    }
}
