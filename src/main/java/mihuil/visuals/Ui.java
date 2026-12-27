package mihuil.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Гладкие скруглённые панели, свой шрифт и значки. */
final class Ui {
    static MutableText text(String s) { return styled(s, "ui"); }
    static MutableText bold(String s) { return styled(s, "bold"); }
    static MutableText title(String s) { return styled(s, "title"); }
    static MutableText big(String s) { return styled(s, "big"); }

    private static MutableText styled(String s, String font) {
        return Text.literal(s).setStyle(Style.EMPTY.withFont(Identifier.of("mihuilvisuals", font)));
    }

    static int alpha(int rgb, double a) {
        return (int) (Math.max(0, Math.min(1, a)) * 255) << 24 | rgb & 0xFFFFFF;
    }

    static int mix(int a, int b, double t) {
        int out = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            out |= (int) ((a >>> shift & 255) * (1 - t) + (b >>> shift & 255) * t) << shift;
        }
        return out;
    }

    /** Значок или картинка из textures/ui, перекрашенная в color. */
    static void image(DrawContext ctx, String name, int x, int y, int w, int h, int color) {
        ctx.drawTexture(RenderLayer::getGuiTextured, Identifier.of("mihuilvisuals", "textures/ui/" + name + ".png"),
                x, y, 0, 0, w, h, w, h, w, h, color);
    }

    static void icon(DrawContext ctx, String name, int x, int y, int size, int color) {
        image(ctx, name, x, y, size, size, color);
    }

    /** Сколько пикселей экрана в одной единице с учётом текущего масштаба. */
    private static float pixels(DrawContext ctx) {
        return (float) MinecraftClient.getInstance().getWindow().getScaleFactor() * ctx.getMatrices().peek().getPositionMatrix().m00();
    }

    /** Отступ от края на строке row для скругления радиуса r. */
    private static double inset(int row, int h, int r) {
        double d = row < r ? r - row - 0.5 : row >= h - r ? row - (h - r) + 0.5 : 0;
        return d <= 0 ? 0 : r - Math.sqrt(Math.max(0, r * r - d * d));
    }

    private static void span(DrawContext ctx, double from, double to, int y, int color) {
        int a = (int) Math.ceil(from), b = (int) Math.floor(to), base = color >>> 24;
        if (b > a) ctx.fill(a, y, b, y + 1, color);
        if (a - from > 0.05) ctx.fill(a - 1, y, a, y + 1, (int) (base * (a - from)) << 24 | color & 0xFFFFFF);
        if (to - b > 0.05) ctx.fill(b, y, b + 1, y + 1, (int) (base * (to - b)) << 24 | color & 0xFFFFFF);
    }

    static void round(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        round(ctx, x, y, w, h, r, color, color);
    }

    /** Заливка со скруглением и переходом цвета сверху вниз. */
    static void round(DrawContext ctx, int x, int y, int w, int h, int r, int top, int bottom) {
        float s = pixels(ctx);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x, y, 0);
        ctx.getMatrices().scale(1 / s, 1 / s, 1);
        int pw = Math.round(w * s), ph = Math.round(h * s), pr = Math.min(Math.round(r * s), Math.min(pw, ph) / 2);
        for (int row = 0; row < pr; row++) {
            double in = inset(row, ph, pr);
            span(ctx, in, pw - in, row, mix(top, bottom, (double) row / ph));
            span(ctx, in, pw - in, ph - 1 - row, mix(top, bottom, (double) (ph - 1 - row) / ph));
        }
        ctx.fillGradient(0, pr, pw, ph - pr, mix(top, bottom, (double) pr / ph), mix(top, bottom, (double) (ph - pr) / ph));
        ctx.getMatrices().pop();
    }

    /** Рамка толщиной t пикселей экрана. */
    static void ring(DrawContext ctx, int x, int y, int w, int h, int r, int grow, int t, int color) {
        float s = pixels(ctx);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x, y, 0);
        ctx.getMatrices().scale(1 / s, 1 / s, 1);
        ctx.getMatrices().translate(-grow, -grow, 0);
        int pw = Math.round(w * s) + grow * 2, ph = Math.round(h * s) + grow * 2;
        int pr = Math.min(Math.round(r * s) + grow, Math.min(pw, ph) / 2);
        for (int row = 0; row < ph; row++) {
            if (row >= Math.max(pr, t) && row < ph - Math.max(pr, t)) {
                ctx.fill(0, row, t, ph - Math.max(pr, t), color);
                ctx.fill(pw - t, row, pw, ph - Math.max(pr, t), color);
                row = ph - Math.max(pr, t) - 1;
                continue;
            }
            double out = inset(row, ph, pr);
            if (row < t || row >= ph - t) {
                span(ctx, out, pw - out, row, color);
            } else {
                double in = t + inset(row - t, ph - t * 2, Math.max(0, pr - t));
                span(ctx, out, in, row, color);
                span(ctx, pw - in, pw - out, row, color);
            }
        }
        ctx.getMatrices().pop();
    }

    /** Тёмная панель со свечением и фиолетовой рамкой. */
    static void panel(DrawContext ctx, int x, int y, int w, int h, int r, double opacity) {
        int accent = Palette.rgb(0);
        boolean glass = Modules.GLASS.on;
        double a = glass ? opacity * (1 - Modules.GLASS.num("Прозрачность")) : opacity;
        for (int i = 6; i >= 2; i -= 2) ring(ctx, x, y, w, h, r, i, 2, alpha(accent, 0.05 + (6 - i) * 0.03));
        round(ctx, x, y, w, h, r, alpha(glass ? Palette.shade(0.3) : Palette.shade(0.07), a), alpha(Palette.shade(0.22), a));
        ring(ctx, x, y, w, h, r, 0, 2, alpha(accent, 0.8));
        if (glass) round(ctx, x + 2, y + 1, w - 4, Math.min(h / 2, 14), r - 2, 0x30FFFFFF, 0x00FFFFFF);
    }

    /** Две косые полосы «//». */
    static void slashes(DrawContext ctx, int x, int y, int h, int color) {
        float s = pixels(ctx);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x, y, 0);
        ctx.getMatrices().scale(1 / s, 1 / s, 1);
        int ph = Math.round(h * s);
        double width = 4 * s, gap = 7 * s;
        for (int row = 0; row < ph; row++) {
            double off = (ph - 1 - row) * 0.9;
            span(ctx, off, off + width, row, color);
            span(ctx, off + gap, off + gap + width, row, color);
        }
        ctx.getMatrices().pop();
    }
}
