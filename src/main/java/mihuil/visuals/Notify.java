package mihuil.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Всплывающие сообщения в правом верхнем углу. */
final class Notify {
    private record Note(String text, long born, int id) {}

    private static int next;

    private static final List<Note> NOTES = new ArrayList<>();

    static void show(String text) {
        if (!Modules.NOTIFY.on) return;
        NOTES.add(new Note(text, System.currentTimeMillis(), next++));
        if (NOTES.size() > 5) NOTES.remove(0);
    }

    static void render(DrawContext ctx) {
        if (MinecraftClient.getInstance().options.hudHidden) return;
        long now = System.currentTimeMillis(), life = (long) (Modules.NOTIFY.num("Время, сек") * 1000);
        NOTES.removeIf(n -> {
            boolean old = now - n.born() > life;
            if (old) Anim.reset("note." + n.id());
            return old;
        });
        var font = MinecraftClient.getInstance().textRenderer;
        int y = 8;
        for (Note n : NOTES) {
            Text text = Ui.text(n.text());
            int w = font.getWidth(text) + 20;
            double in = Anim.on() ? Math.max(0, Math.min(1, Math.min(now - n.born(), life - (now - n.born())) / 250.0)) : 1;
            in = 1 - (1 - in) * (1 - in) * (1 - in);
            int x = ctx.getScaledWindowWidth() - (int) ((w + 6) * in);
            int at = Math.round(Anim.to("note." + n.id(), y));
            Ui.panel(ctx, x, at, w, 18, 7, 0.9);
            ctx.drawText(font, text, x + 10, at + 5, 0xFFFFFFFF, false);
            y += 22;
        }
    }
}
