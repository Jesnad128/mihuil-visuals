package mihuil.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

/** Перетаскивание элементов HUD мышью. ПКМ возвращает на место, R сбрасывает всё. */
public class HudEditor extends Screen {
    private List<Hud.Element> shown = List.of();
    private Hud.Element dragging;
    private double grabX, grabY;

    HudEditor() {
        super(Text.literal("HUD"));
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x60000000); // без размытия: мир должен быть виден
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        if (dragging != null) {
            ctx.fill(width / 2, 0, width / 2 + 1, height, 0x40FFFFFF);
            ctx.fill(0, height / 2, width, height / 2 + 1, 0x40FFFFFF);
        }
        shown = Hud.draw(ctx, true);
        float s = Hud.scale();
        for (Hud.Element e : shown) {
            int x = (int) (e.x * s), y = (int) (e.y * s), w = (int) (e.w * s), h = (int) (e.h * s);
            int color = e == dragging || over(e, mouseX, mouseY) ? Palette.argb(0, 255) : 0x80FFFFFF;
            ctx.drawBorder(x - 2, y - 2, w + 4, h + 4, color);
        }
        boolean en = Modules.english();
        ctx.drawCenteredTextWithShadow(textRenderer, en ? "HUD editor: drag elements" : "Редактор HUD: перетаскивайте элементы мышью",
                width / 2, height / 2 - 12, 0xFFFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, en ? "RMB: reset one   R: reset all   Esc: save" : "ПКМ: вернуть на место   R: сбросить всё   Esc: сохранить",
                width / 2, height / 2 + 2, 0xFF9A9DAE);
    }

    private static boolean over(Hud.Element e, double mx, double my) {
        float s = Hud.scale();
        return mx >= e.x * s && mx <= (e.x + e.w) * s && my >= e.y * s && my <= (e.y + e.h) * s;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (Hud.Element e : shown) {
            if (!over(e, mx, my)) continue;
            if (button == 1) {
                e.reset();
            } else {
                dragging = e;
                grabX = mx / Hud.scale() - e.x;
                grabY = my / Hud.scale() - e.y;
            }
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging == null) return false;
        float s = Hud.scale();
        double freeX = Math.max(1, width / s - dragging.w), freeY = Math.max(1, height / s - dragging.h);
        double fx = (mx / s - grabX) / freeX, fy = (my / s - grabY) / freeY;
        if (Math.abs(fx - 0.5) < 0.015) fx = 0.5; // прилипание к центру
        dragging.fx = Math.max(0, Math.min(1, fx));
        dragging.fy = Math.max(0, Math.min(1, fy));
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_R) {
            Hud.ELEMENTS.forEach(Hud.Element::reset);
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public void close() {
        Hud.save();
        client.setScreen(new MenuScreen());
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
