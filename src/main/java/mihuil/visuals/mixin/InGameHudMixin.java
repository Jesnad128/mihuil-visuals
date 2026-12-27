package mihuil.visuals.mixin;

import mihuil.visuals.Hooks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void mihuil$crosshair(DrawContext ctx, RenderTickCounter counter, CallbackInfo ci) {
        if (Hooks.crosshair(ctx)) ci.cancel();
    }

    @Inject(method = "renderPortalOverlay", at = @At("HEAD"), cancellable = true)
    private void mihuil$portal(DrawContext ctx, float strength, CallbackInfo ci) {
        if (Hooks.noPortal()) ci.cancel();
    }

    @Inject(method = "renderVignetteOverlay", at = @At("HEAD"), cancellable = true)
    private void mihuil$vignette(DrawContext ctx, Entity entity, CallbackInfo ci) {
        if (Hooks.noVignette()) ci.cancel();
    }

    @Inject(method = "renderHotbarItem", at = @At("TAIL"))
    private void mihuil$cooldown(DrawContext ctx, int x, int y, RenderTickCounter counter, PlayerEntity player,
                                 ItemStack stack, int seed, CallbackInfo ci) {
        Hooks.hotbarCooldown(ctx, x, y, stack);
    }
}
