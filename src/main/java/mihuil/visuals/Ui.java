package mihuil.visuals;

import net.minecraft.client.gui.DrawContext;

/** Панели со срезанными углами и неоновой рамкой, значки и косые полосы. */
final class Ui {
    static final int FILL = 0x0F0A1A;

    static final String[] EYE = {"...........", "...........", "...#####...", ".##.....##.", "##..###..##", "#..#####..#", "##..###..##", ".##.....##.", "...#####...", "...........", "..........."};
    static final String[] GLOBE = {"...#####...", ".##..#..##.", ".#..#.#..#.", "###########", "#..#...#..#", "#..#...#..#", "#..#...#..#", "###########", ".#..#.#..#.", ".##..#..##.", "...#####..."};
    static final String[] CUBE = {".....#.....", "...#####...", ".#########.", "##.#####.##", "####.#.####", "#####.#####", "#####.#####", "#####.#####", ".####.####.", "...##.##...", ".....#....."};
    static final String[] SWORDS = {"##.......##", "###.....###", ".###...###.", "..###.###..", "...#####...", "....###....", "...#####...", "#.###.###.#", ".##.....##.", ".##.....##.", "#..#...#..#"};
    static final String[] GEAR = {"....###....", ".##.###.##.", ".#########.", "..##...##..", "###.....###", "###.....###", "###.....###", "..##...##..", ".#########.", ".##.###.##.", "....###...."};
    static final String[] BARS = {".......##", ".......##", "....##.##", "....##.##", "....##.##", ".##.##.##", ".##.##.##", ".##.##.##", ".##.##.##"};
    static final String[] TARGET = {"....#....", "..#####..", ".#..#..#.", ".#.....#.", "###...###", ".#.....#.", ".#..#..#.", "..#####..", "....#...."};
    static final String[] PENCIL = {"......##.", ".....####", "....###.#", "...###...", "..###....", ".###.....", "###......", "##.......", "........."};
    static final String[] CROWN = {"....#....", "#..###..#", "##.###.##", "#########", ".#######.", ".#######."};
    static final String[] LETTER_M = {"##.....##", "###...###", "####.####", "##.###.##", "##..#..##", "##.....##", "##.....##", "##.....##"};
    static final String[] CHECK = {".......##", "......##.", "##...##..", ".##.##...", "..###....", "...#....."};

    static void icon(DrawContext ctx, String[] rows, int x, int y, int color) {
        for (int r = 0; r < rows.length; r++) {
            for (int c = 0; c < rows[r].length(); c++) {
                if (rows[r].charAt(c) == '#') ctx.fill(x + c, y + r, x + c + 1, y + r + 1, color);
            }
        }
    }

    static int alpha(int rgb, double a) {
        return (int) (Math.max(0, Math.min(1, a)) * 255) << 24 | rgb & 0xFFFFFF;
    }

    /** Заливка восьмиугольника. */
    static void cut(DrawContext ctx, int x, int y, int w, int h, int c, int color) {
        c = Math.min(c, Math.min(w, h) / 2);
        for (int i = 0; i < c; i++) {
            ctx.fill(x + c - i, y + i, x + w - c + i, y + i + 1, color);
            ctx.fill(x + c - i, y + h - i - 1, x + w - c + i, y + h - i, color);
        }
        ctx.fill(x, y + c, x + w, y + h - c, color);
    }

    static void outline(DrawContext ctx, int x, int y, int w, int h, int c, int color) {
        c = Math.min(c, Math.min(w, h) / 2);
        ctx.fill(x + c, y, x + w - c, y + 1, color);
        ctx.fill(x + c, y + h - 1, x + w - c, y + h, color);
        ctx.fill(x, y + c, x + 1, y + h - c, color);
        ctx.fill(x + w - 1, y + c, x + w, y + h - c, color);
        for (int i = 1; i < c; i++) {
            ctx.fill(x + c - i, y + i, x + c - i + 1, y + i + 1, color);
            ctx.fill(x + w - c + i - 1, y + i, x + w - c + i, y + i + 1, color);
            ctx.fill(x + c - i, y + h - 1 - i, x + c - i + 1, y + h - i, color);
            ctx.fill(x + w - c + i - 1, y + h - 1 - i, x + w - c + i, y + h - i, color);
        }
    }

    /** Тёмная панель с неоновой рамкой и бликами в двух углах. */
    static void panel(DrawContext ctx, int x, int y, int w, int h, int c, double opacity) {
        int accent = Palette.rgb(0);
        boolean glass = Modules.GLASS.on;
        cut(ctx, x, y, w, h, c, alpha(glass ? 0x2A2440 : FILL, glass ? opacity * 0.55 : opacity));
        if (glass) ctx.fillGradient(x + c, y + 1, x + w - c, y + Math.min(h / 2, 16), 0x30FFFFFF, 0x00FFFFFF);
        outline(ctx, x - 2, y - 2, w + 4, h + 4, c + 1, alpha(accent, 0.10));
        outline(ctx, x - 1, y - 1, w + 2, h + 2, c, alpha(accent, 0.25));
        outline(ctx, x, y, w, h, c, alpha(accent, 0.85));
        int light = alpha(0xD9B8FF, 1);
        ctx.fill(x + w - c - 9, y, x + w - c, y + 1, light);
        ctx.fill(x + c, y + h - 1, x + c + 9, y + h, light);
    }

    /** Две косые полосы «//». */
    static void slashes(DrawContext ctx, int x, int y, int h, int color) {
        for (int r = 0; r < h; r++) {
            int off = h - 1 - r;
            ctx.fill(x + off, y + r, x + off + 4, y + r + 1, color);
            ctx.fill(x + off + 7, y + r, x + off + 11, y + r + 1, color);
        }
    }
}
