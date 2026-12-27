package mihuil.visuals.mixin;

import mihuil.visuals.Hooks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameMenuScreen.class)
public class GameMenuMixin {
    @Inject(method = "disconnect", at = @At("HEAD"), cancellable = true)
    private void mihuil$safe(CallbackInfo ci) {
        if (!Hooks.holdLeave()) return;
        MinecraftClient.getInstance().setScreen(new GameMenuScreen(true)); // кнопка выхода снова активна
        ci.cancel();
    }
}
