package mihuil.visuals.mixin;

import mihuil.visuals.Hooks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SplashOverlay.class)
public class SplashOverlayMixin {
    @Shadow private float progress;
    @Shadow private long reloadCompleteTime;

    /** Буквы 5x7: шрифт игры во время загрузки ещё не готов. */
    @Unique
    private static final String[][] MIHUIL$WORD = {
            {"10001", "11011", "10101", "10101", "10001", "10001", "10001"},
            {"11111", "00100", "00100", "00100", "00100", "00100", "11111"},
            {"10001", "10001", "10001", "11111", "10001", "10001", "10001"},
            {"10001", "10001", "10001", "10001", "10001", "10001", "01110"},
            {"11111", "00100", "00100", "00100", "00100", "00100", "11111"},
            {"10000", "10000", "10000", "10000", "10000", "10000", "11111"}};

    @Inject(method = "render", at = @At("TAIL"))
    private void mihuil$screen(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!Hooks.loading()) return;
        float done = reloadCompleteTime > -1 ? (Util.getMeasuringTimeMs() - reloadCompleteTime) / 1000f : 0;
        int alpha = (int) (255 * (1 - MathHelper.clamp(done - 1, 0, 1)));
        if (alpha < 8) return;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        int accent = alpha << 24 | Hooks.loadingColor() & 0xFFFFFF;
        ctx.fill(RenderLayer.getGuiOverlay(), 0, 0, w, h, alpha << 24 | 0x0C0C10);
        int p = Math.max(2, w / 120), x = (w - 35 * p) / 2, y = h / 2 - 7 * p;
        for (String[] letter : MIHUIL$WORD) {
            for (int row = 0; row < 7; row++) {
                for (int col = 0; col < 5; col++) {
                    if (letter[row].charAt(col) == '1') {
                        ctx.fill(RenderLayer.getGuiOverlay(), x + col * p, y + row * p, x + (col + 1) * p, y + (row + 1) * p, alpha << 24 | 0xFFFFFF);
                    }
                }
            }
            x += 6 * p;
        }
        int bar = Math.min(220, w / 2), bx = (w - bar) / 2, by = h / 2 + 3 * p;
        ctx.fill(RenderLayer.getGuiOverlay(), bx, by, bx + bar, by + 4, alpha << 24 | 0x2A2A32);
        ctx.fill(RenderLayer.getGuiOverlay(), bx, by, bx + (int) (bar * MathHelper.clamp(progress, 0, 1)), by + 4, accent);
    }
}
