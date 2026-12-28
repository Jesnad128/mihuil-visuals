package mihuil.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Всплывающие сообщения в правом верхнем углу. */
final class Notify {
    private record Note(String text, long born) {}

    private static final List<Note> NOTES = new ArrayList<>();

    static void show(String text) {
        if (!Modules.NOTIFY.on) return;
        NOTES.add(new Note(text, System.currentTimeMillis()));
        if (NOTES.size() > 5) NOTES.remove(0);
    }

    static void render(DrawContext ctx) {
        if (MinecraftClient.getInstance().options.hudHidden) return;
        long now = System.currentTimeMillis(), life = (long) (Modules.NOTIFY.num("Время, сек") * 1000);
        NOTES.removeIf(n -> now - n.born() > life);
        var font = MinecraftClient.getInstance().textRenderer;
        int y = 8;
        for (Note n : NOTES) {
            Text text = Ui.text(n.text());
            int w = font.getWidth(text) + 20;
            double in = Math.min(1, Math.min(now - n.born(), life - (now - n.born())) / 200.0);
            int x = ctx.getScaledWindowWidth() - (int) ((w + 6) * in);
            Ui.panel(ctx, x, y, w, 18, 7, 0.9);
            ctx.drawText(font, text, x + 10, y + 5, 0xFFFFFFFF, false);
            y += 22;
        }
    }
}
