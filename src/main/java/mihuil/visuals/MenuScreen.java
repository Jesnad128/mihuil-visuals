package mihuil.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

/** Меню из пяти колонок. ЛКМ включает функцию, ПКМ открывает настройки. */
public class MenuScreen extends Screen {
    private static final String[] TITLES = {"Visual", "World", "Particles", "Utils", "Client"};
    private static final int ROW = 14, HEAD = 22;
    private Module open;
    private Setting dragging;
    private int colW, left, top;

    MenuScreen() {
        super(Text.literal("Mihuil Visuals"));
    }

    private static boolean alwaysSettings(Module m) {
        return m == Modules.THEME || m == Modules.LANGUAGE || m == Modules.CONFIG;
    }

    private void layout() {
        colW = Math.min(108, (width - 36) / 5);
        left = (width - colW * 5 - 16) / 2;
        top = Math.max(8, height / 2 - 100);
    }

    private static String name(Module m) {
        return Modules.english() ? m.en : m.ru;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        layout();
        int accent = Palette.argb(0, 255);
        for (Module.Category c : Module.Category.values()) {
            int x = left + c.ordinal() * (colW + 4);
            int count = (int) Modules.ALL.stream().filter(m -> m.category == c).count();
            ctx.fill(x, top, x + colW, top + HEAD + count * ROW + 4, 0xD0101018);
            ctx.fill(x, top + HEAD - 2, x + colW, top + HEAD - 1, accent);
            ctx.drawTextWithShadow(textRenderer, TITLES[c.ordinal()], x + 7, top + 7, 0xFFFFFFFF);
            int y = top + HEAD + 2;
            for (Module m : Modules.ALL) {
                if (m.category != c) continue;
                if (mouseX >= x && mouseX < x + colW && mouseY >= y && mouseY < y + ROW) ctx.fill(x, y, x + colW, y + ROW, 0x30FFFFFF);
                String text = textRenderer.trimToWidth(name(m), colW - 16);
                ctx.drawTextWithShadow(textRenderer, text, x + 7, y + 3, m.on ? accent : 0xFFB8BAC8);
                if (m.on) ctx.drawTextWithShadow(textRenderer, "✔", x + colW - 10, y + 3, accent);
                y += ROW;
            }
        }
        ctx.drawCenteredTextWithShadow(textRenderer,
                Modules.english() ? "LMB: toggle   RMB: settings" : "ЛКМ: вкл/выкл   ПКМ: настройки", width / 2, height - 12, 0xFF8B90B3);
        if (open != null) panel(ctx);
    }

    private int panelX() { return width / 2 - 90; }
    private int panelY() { return height / 2 - (26 + open.settings.size() * 20) / 2; }

    private void panel(DrawContext ctx) {
        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, 0, 300);
        int x = panelX(), y = panelY(), h = 26 + Math.max(1, open.settings.size()) * 20;
        ctx.fill(0, 0, width, height, 0x80000000);
        ctx.fill(x, y, x + 180, y + h, 0xF5141420);
        ctx.fill(x, y + 20, x + 180, y + 21, Palette.argb(0, 255));
        ctx.drawTextWithShadow(textRenderer, name(open), x + 8, y + 7, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "✕", x + 167, y + 7, 0xFF8B90B3);
        int row = y + 26;
        if (open.settings.isEmpty()) ctx.drawTextWithShadow(textRenderer, Modules.english() ? "No settings" : "Нет настроек", x + 8, row + 4, 0xFF8B90B3);
        for (Setting s : open.settings) {
            ctx.fill(x + 6, row, x + 174, row + 17, 0x40FFFFFF);
            if (s.type == Setting.Type.NUMBER) {
                ctx.fill(x + 6, row, x + 6 + (int) (168 * (s.value - s.min) / (s.max - s.min)), row + 17, Palette.argb(0, 110));
            }
            if (s.type == Setting.Type.COLOR) ctx.fill(x + 158, row + 3, x + 170, row + 14, Palette.argb(s.index(), 255));
            ctx.drawTextWithShadow(textRenderer, (Modules.english() ? s.en : s.ru) + ": " + s.display(), x + 11, row + 5, 0xFFFFFFFF);
            row += 20;
        }
        ctx.getMatrices().pop();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        layout();
        if (open != null) {
            int x = panelX(), y = panelY();
            if (mx < x || mx > x + 180 || my < y || my > y + 26 + Math.max(1, open.settings.size()) * 20 || my < y + 20 && mx > x + 160) {
                open = null;
                Config.save();
                return true;
            }
            int i = (int) Math.floor((my - y - 26) / 20);
            if (i >= 0 && i < open.settings.size()) {
                Setting s = open.settings.get(i);
                if (s.type == Setting.Type.NUMBER) {
                    dragging = s;
                    drag(mx);
                } else {
                    int profile = Modules.CONFIG.get("Профиль").index();
                    if (open == Modules.CONFIG) Config.save(); // сохраняем прежний профиль
                    int n = s.options.length;
                    s.set((s.index() + (button == 1 ? n - 1 : 1)) % n);
                    if (open == Modules.CONFIG && s.index() != profile) Config.load(s.index());
                    Config.save();
                }
            }
            return true;
        }
        for (Module.Category c : Module.Category.values()) {
            int x = left + c.ordinal() * (colW + 4), y = top + HEAD + 2;
            for (Module m : Modules.ALL) {
                if (m.category != c) continue;
                if (mx >= x && mx < x + colW && my >= y && my < y + ROW) {
                    if (button == 1 || alwaysSettings(m)) {
                        open = m;
                    } else {
                        m.on = !m.on;
                        Config.save();
                    }
                    if (Modules.GUI_SOUNDS.on) client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, m.on ? 1.3f : 1f));
                    return true;
                }
                y += ROW;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    private void drag(double mx) {
        dragging.set(dragging.min + (mx - panelX() - 6) / 168 * (dragging.max - dragging.min));
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging == null) return false;
        drag(mx);
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public void close() {
        Config.save();
        super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
