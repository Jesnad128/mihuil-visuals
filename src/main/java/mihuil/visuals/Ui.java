package mihuil.visuals;

import net.minecraft.client.gui.DrawContext;

/** Скруглённые тёмные панели; с LiquidGlass — прозрачнее и с бликом. */
final class Ui {
    static void panel(DrawContext ctx, int x, int y, int w, int h, int r, double opacity) {
        boolean glass = Modules.GLASS.on;
        int color = (int) (255 * (glass ? opacity * 0.55 : opacity)) << 24 | (glass ? 0x3A3F4C : 0x141416);
        rounded(ctx, x, y, w, h, r, color);
        if (glass) {
            ctx.fill(x + r, y, x + w - r, y + 1, 0x70FFFFFF);
            ctx.fill(x, y + r, x + 1, y + h - r, 0x40FFFFFF);
            ctx.fill(x + w - 1, y + r, x + w, y + h - r, 0x25FFFFFF);
            ctx.fill(x + r, y + h - 1, x + w - r, y + h, 0x20FFFFFF);
            ctx.fillGradient(x + 2, y + 1, x + w - 2, y + Math.min(h / 2, 16), 0x28FFFFFF, 0x00FFFFFF);
        }
    }

    static void rounded(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        for (int i = 0; i < r; i++) {
            int in = r - (int) Math.round(Math.sqrt(r * r - (r - i - 0.5) * (r - i - 0.5)));
            ctx.fill(x + in, y + i, x + w - in, y + i + 1, color);
            ctx.fill(x + in, y + h - i - 1, x + w - in, y + h - i, color);
        }
        ctx.fill(x, y + r, x + w, y + h - r, color);
    }
}
