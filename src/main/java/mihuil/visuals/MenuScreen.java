package mihuil.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Меню из пяти колонок. ЛКМ включает функцию, ПКМ открывает настройки. */
public class MenuScreen extends Screen {
    private static final String[] TITLES = {"Visual", "World", "Particles", "Utils", "Client"};
    private static final String[][] ICONS = {Ui.EYE, Ui.GLOBE, Ui.CUBE, Ui.SWORDS, Ui.GEAR};
    private static final int ROW = 15, HEAD = 26, GAP = 8, COL = 112;
    private static final int PANELS = HEAD + 10 * ROW + 6;
    private Module open;
    private Setting dragging;
    /** Меню рисуется в своём размере и целиком уменьшается под маленький экран. */
    private float zoom = 1;
    private int vw, vh, left, top, buttonY;
    private String query = "";
    private boolean searching;

    /** Подсказки, которые видны сверху при наведении. */
    private static final java.util.Map<String, String> ABOUT = about(
            "chinahat", "Шляпа над головой (вид от третьего лица)", "crystals", "Размер и вращение кристаллов Края",
            "dog", "Пёс, который ходит за вами (видите только вы)", "nimb", "Светящееся кольцо над головой",
            "hands", "Положение и размер рук", "bubbles", "Расходящееся кольцо в месте удара",
            "hitcolor", "Цвет вспышки при уроне", "hitbox", "Рамки вокруг существ, не сквозь стены",
            "badtrip", "Переливающийся цветной фильтр", "block", "Подсвечивает блок под прицелом",
            "bright", "Ночное зрение только на вашем экране", "crystalcolor", "Перекрашивает кристаллы Края",
            "fog", "Свой цвет и дальность тумана", "weather", "Погода только у вас", "itemphysics", "Предметы лежат на земле",
            "sky", "Свой цвет неба", "wave", "Волны по земле вокруг вас", "time", "Время суток только у вас",
            "ambient", "Частицы вокруг игрока", "blockp", "Частицы, когда ломаете блок", "cursor", "Частицы в точке прицела",
            "damage", "Цифры нанесённого урона", "hitp", "Показывает частицы при попадании", "jump", "Частицы при прыжке",
            "kill", "Частицы при убийстве", "trail", "Шлейф, когда бежите", "totem", "Частицы при срабатывании тотема",
            "track", "След за летящими снарядами", "armor", "Прочность брони и предмета в руке", "aspect", "Растягивает картинку",
            "cape", "Плащ (вид от третьего лица)", "island", "Плашка с ником, FPS и временем", "fake", "Манекен для проверки эффектов",
            "hitsound", "Звук при ударе", "killsound", "Звук при убийстве", "theme", "Основной цвет оформления",
            "config", "Три профиля настроек", "loading", "Свой экран загрузки", "friends", "Наведитесь на игрока и нажмите K",
            "globals", "Размер HUD, фон и количество частиц", "guisounds", "Звуки нажатий в меню",
            "info", "Логотип, FPS, координаты и клавиши", "lang", "Язык настроек и подсказок",
            "glass", "Стеклянный стиль панелей", "name", "Прячет ваш ник на экране");

    private static java.util.Map<String, String> about(String... pairs) {
        java.util.Map<String, String> map = new java.util.HashMap<>();
        for (int i = 0; i < pairs.length; i += 2) map.put(pairs[i], pairs[i + 1]);
        return map;
    }

    MenuScreen() {
        super(Text.literal("Mihuil Visuals"));
    }

    private static boolean alwaysSettings(Module m) {
        return m == Modules.GLOBALS || m == Modules.THEME || m == Modules.LANGUAGE || m == Modules.CONFIG;
    }

    private void layout() {
        zoom = Math.min(1f, Math.min(width / 612f, height / 298f));
        vw = (int) (width / zoom);
        vh = (int) (height / zoom);
        left = (vw - COL * 5 - GAP * 4) / 2;
        top = (vh - 276) / 2 + 54;
        buttonY = top + PANELS + 7;
    }

    /** Модули колонки по алфавиту; Theme — первым. */
    private java.util.List<Module> column(Module.Category c) {
        String find = query.toLowerCase(java.util.Locale.ROOT);
        return Modules.ALL.stream().filter(m -> m.category == c)
                .filter(m -> m.en.toLowerCase(java.util.Locale.ROOT).contains(find) || m.ru.toLowerCase(java.util.Locale.ROOT).contains(find))
                .sorted(java.util.Comparator.<Module, Boolean>comparing(m -> m != Modules.THEME)
                        .thenComparing(m -> m.en, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        layout();
        int mx = (int) (mouseX / zoom), my = (int) (mouseY / zoom);
        int accent = Palette.argb(0, 255), rgb = Palette.rgb(0);
        boolean en = Modules.english();
        ctx.getMatrices().push();
        ctx.getMatrices().scale(zoom, zoom, 1);
        header(ctx);
        String tip = null;
        for (Module.Category c : Module.Category.values()) {
            int x = left + c.ordinal() * (COL + GAP);
            Ui.panel(ctx, x, top, COL, PANELS, 7, 0.86);
            Ui.icon(ctx, ICONS[c.ordinal()], x + 9, top + 7, accent);
            ctx.drawTextWithShadow(textRenderer, Text.literal(TITLES[c.ordinal()]).formatted(Formatting.BOLD), x + 26, top + 9, 0xFFFFFFFF);
            ctx.fill(x + 3, top + HEAD - 3, x + COL - 3, top + HEAD - 2, Ui.alpha(rgb, 0.6));
            int y = top + HEAD;
            for (Module m : column(c)) {
                boolean hover = open == null && in(mx, my, x, y, COL, ROW);
                if (hover) tip = ABOUT.getOrDefault(m.id, "");
                if (m.on) {
                    Ui.cut(ctx, x + 3, y, COL - 6, ROW - 1, 3, Ui.alpha(rgb, hover ? 0.75 : 0.55));
                    Ui.icon(ctx, Ui.CHECK, x + COL - 16, y + 4, 0xFFFFFFFF);
                } else if (hover) {
                    Ui.cut(ctx, x + 3, y, COL - 6, ROW - 1, 3, 0x28FFFFFF);
                }
                int room = COL - (m.on ? 28 : 14), length = textRenderer.getWidth(m.en);
                ctx.getMatrices().push();
                ctx.getMatrices().translate(x + 8, y + 3, 0);
                if (length > room) ctx.getMatrices().scale((float) room / length, 1, 1); // длинное название сжимаем
                ctx.drawTextWithShadow(textRenderer, m.en, 0, 0, m.on ? 0xFFFFFFFF : 0xFFC6C3D4);
                ctx.getMatrices().pop();
                y += ROW;
            }
        }

        int tipY = Math.max(2, top - 58);
        if (searching) {
            ctx.drawCenteredTextWithShadow(textRenderer, (en ? "Search: " : "Поиск: ") + query + "_", vw / 2, tipY, 0xFFFFFFFF);
        } else if (tip != null && !en) {
            ctx.drawCenteredTextWithShadow(textRenderer, tip, vw / 2, tipY, 0xFFFFFFFF);
        }

        boolean over = open == null && in(mx, my, vw / 2 - 62, buttonY, 124, 18);
        Ui.panel(ctx, vw / 2 - 62, buttonY, 124, 18, 6, over ? 1 : 0.86);
        String editor = en ? "HUD editor" : "Редактор HUD";
        int ew = textRenderer.getWidth(editor) + 14;
        Ui.icon(ctx, Ui.PENCIL, vw / 2 - ew / 2, buttonY + 4, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, editor, vw / 2 - ew / 2 + 14, buttonY + 5, 0xFFFFFFFF);

        String hint = en ? "Ctrl+F - search    LMB: toggle    RMB: settings" : "Ctrl+F - поиск    ЛКМ: включить    ПКМ: настройки";
        int half = textRenderer.getWidth(hint) / 2 + 34, fy = buttonY + 23;
        Ui.panel(ctx, vw / 2 - half, fy, half * 2, 16, 6, 0.86);
        ctx.drawCenteredTextWithShadow(textRenderer, hint, vw / 2, fy + 4, 0xFF000000 | Palette.rgb(0) | 0x606060);
        Ui.slashes(ctx, vw / 2 - half + 8, fy + 4, 8, accent);
        Ui.slashes(ctx, vw / 2 + half - 27, fy + 4, 8, accent);

        if (open != null) settings(ctx);
        ctx.getMatrices().pop();
    }

    private void header(DrawContext ctx) {
        int accent = Palette.argb(0, 255), rgb = Palette.rgb(0), cx = vw / 2, y = top - 40;
        Ui.panel(ctx, cx - 160, y + 3, 320, 30, 9, 0.88);
        int lineY = y + 18;
        ctx.fill(left, lineY, cx - 164, lineY + 1, Ui.alpha(rgb, 0.6));
        ctx.fill(cx + 164, lineY, vw - left, lineY + 1, Ui.alpha(rgb, 0.6));
        Ui.slashes(ctx, cx - 148, y + 12, 12, accent);
        Ui.slashes(ctx, cx + 126, y + 12, 12, accent);

        Text first = Text.literal("Mihuil ").formatted(Formatting.BOLD), second = Text.literal("Visuals").formatted(Formatting.BOLD);
        int textW = (textRenderer.getWidth(first) + textRenderer.getWidth(second)) * 2;
        int start = cx - (textW + 44) / 2;
        Ui.panel(ctx, start, y, 34, 36, 7, 1);
        Ui.cut(ctx, start + 3, y + 4, 28, 28, 5, accent);
        Ui.icon(ctx, Ui.CROWN, start + 13, y - 7, accent);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(start + 8, y + 10, 0);
        ctx.getMatrices().scale(2, 2, 1);
        Ui.icon(ctx, Ui.LETTER_M, 0, 0, 0xFFFFFFFF);
        ctx.getMatrices().pop();
        big(ctx, first, start + 44, y + 11, 0xFFFFFFFF);
        big(ctx, second, start + 44 + textRenderer.getWidth(first) * 2, y + 11, 0xFF000000 | rgb);
    }

    private void big(DrawContext ctx, Text text, int x, int y, int color) {
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x, y, 0);
        ctx.getMatrices().scale(2, 2, 1);
        ctx.drawTextWithShadow(textRenderer, text, 0, 0, color);
        ctx.getMatrices().pop();
    }

    private int panelX() { return vw / 2 - 90; }
    private int panelH() { return 30 + Math.max(1, open.settings.size()) * 20; }
    private int panelY() { return (vh - panelH()) / 2; }

    private void settings(DrawContext ctx) {
        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, 0, 300);
        int x = panelX(), y = panelY(), rgb = Palette.rgb(0);
        ctx.fill(0, 0, vw + 1, vh + 1, 0x80000000);
        Ui.panel(ctx, x, y, 180, panelH(), 8, 0.96);
        ctx.fill(x + 3, y + 21, x + 177, y + 22, Ui.alpha(rgb, 0.6));
        ctx.drawTextWithShadow(textRenderer, open.en, x + 9, y + 8, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "✕", x + 166, y + 8, 0xFF8B90B3);
        int row = y + 26;
        if (open.settings.isEmpty()) ctx.drawTextWithShadow(textRenderer, Modules.english() ? "No settings" : "Нет настроек", x + 9, row + 4, 0xFF8B90B3);
        for (Setting s : open.settings) {
            ctx.fill(x + 6, row, x + 174, row + 17, 0x30FFFFFF);
            if (s.type == Setting.Type.NUMBER) {
                ctx.fill(x + 6, row, x + 6 + (int) (168 * (s.value - s.min) / (s.max - s.min)), row + 17, Ui.alpha(rgb, 0.55));
            }
            if (s.type == Setting.Type.COLOR) ctx.fill(x + 158, row + 3, x + 170, row + 14, Palette.argb(s.index(), 255));
            ctx.drawTextWithShadow(textRenderer, (Modules.english() ? s.en : s.ru) + ": " + s.display(), x + 11, row + 5, 0xFFFFFFFF);
            row += 20;
        }
        ctx.getMatrices().pop();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        layout();
        double mx = mouseX / zoom, my = mouseY / zoom;
        if (open != null) {
            int x = panelX(), y = panelY();
            if (!in(mx, my, x, y, 180, panelH()) || my < y + 20 && mx > x + 160) {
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
        if (in(mx, my, vw / 2 - 62, buttonY, 124, 18)) {
            Config.save();
            client.setScreen(new HudEditor());
            return true;
        }
        for (Module.Category c : Module.Category.values()) {
            int x = left + c.ordinal() * (COL + GAP), y = top + HEAD;
            for (Module m : column(c)) {
                if (in(mx, my, x, y, COL, ROW)) {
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
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void drag(double mx) {
        dragging.set(dragging.min + (mx - panelX() - 6) / 168 * (dragging.max - dragging.min));
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging == null) return false;
        drag(mx / zoom);
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return super.mouseReleased(mx, my, button);
    }
    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (open == null && key == org.lwjgl.glfw.GLFW.GLFW_KEY_F && hasControlDown()) {
            searching = !searching;
            query = "";
            return true;
        }
        if (searching) {
            if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
                searching = false;
                query = "";
                return true;
            }
            if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_BACKSPACE && !query.isEmpty()) {
                query = query.substring(0, query.length() - 1);
                return true;
            }
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (searching && query.length() < 24) {
            query += chr;
            return true;
        }
        return super.charTyped(chr, modifiers);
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
