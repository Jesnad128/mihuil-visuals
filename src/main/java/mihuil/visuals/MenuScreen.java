package mihuil.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

/** Меню из пяти колонок. ЛКМ включает функцию, ПКМ открывает настройки. */
public class MenuScreen extends Screen {
    private static final String[] TITLES = {"Visual", "World", "Particles", "Utils", "Client"};
    private static final int ROW = 16, HEAD = 26, GAP = 8;
    private static final String[] ICONS = {"✎", "●", "✦", "▤", "⋯"};
    private Module open;
    private Setting dragging;
    private int colW, left, top;

    MenuScreen() {
        super(Text.literal("Mihuil Visuals"));
    }

    private static boolean alwaysSettings(Module m) {
        return m == Modules.GLOBALS || m == Modules.THEME || m == Modules.LANGUAGE || m == Modules.CONFIG;
    }

    private void layout() {
        colW = Math.min(112, (width - GAP * 6) / 5);
        left = (width - colW * 5 - GAP * 4) / 2;
        top = Math.max(8, height / 2 - 106);
    }

    private static String name(Module m) {
        return m.en;
    }

    /** Модули колонки по алфавиту; Theme — первым. */
    private static java.util.List<Module> column(Module.Category c) {
        return Modules.ALL.stream().filter(m -> m.category == c)
                .sorted(java.util.Comparator.<Module, Boolean>comparing(m -> m != Modules.THEME)
                        .thenComparing(m -> m.en, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        layout();
        for (Module.Category c : Module.Category.values()) {
            int x = left + c.ordinal() * (colW + GAP);
            java.util.List<Module> modules = column(c);
            Ui.panel(ctx, x, top, colW, HEAD + modules.size() * ROW + 6, 7, 0.78);
            ctx.drawTextWithShadow(textRenderer, Text.literal(TITLES[c.ordinal()]).formatted(net.minecraft.util.Formatting.BOLD), x + 10, top + 9, 0xFFFFFFFF);
            ctx.drawTextWithShadow(textRenderer, ICONS[c.ordinal()], x + colW - 16, top + 9, 0xFF9A9CA8);
            ctx.fill(x, top + HEAD - 2, x + colW, top + HEAD, 0xC0050506);
            int y = top + HEAD + 2;
            for (Module m : modules) {
                if (mouseX >= x && mouseX < x + colW && mouseY >= y && mouseY < y + ROW) Ui.rounded(ctx, x + 3, y, colW - 6, ROW, 4, 0x28FFFFFF);
                String text = name(m);
                int room = colW - (m.on ? 28 : 16), length = textRenderer.getWidth(text);
                ctx.getMatrices().push();
                ctx.getMatrices().translate(x + (m.on ? 12 : 8), y + 4, 0);
                if (length > room) ctx.getMatrices().scale((float) room / length, 1, 1); // длинное название сжимаем
                ctx.drawTextWithShadow(textRenderer, text, 0, 0, m.on ? 0xFFFFFFFF : 0xFFA9ABB5);
                ctx.getMatrices().pop();
                if (m.on) ctx.drawTextWithShadow(textRenderer, "✔", x + colW - 13, y + 4, 0xFFC8CAD4);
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
        Ui.rounded(ctx, x, y, 180, h + 4, 7, 0xF5141416);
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
            int x = left + c.ordinal() * (colW + GAP), y = top + HEAD + 2;
            for (Module m : column(c)) {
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
