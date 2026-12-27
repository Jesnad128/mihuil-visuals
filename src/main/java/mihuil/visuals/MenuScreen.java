package mihuil.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

/** Меню из пяти колонок. ЛКМ включает функцию, ПКМ открывает настройки. */
public class MenuScreen extends Screen {
    private static final String[] TITLES = {"Visual", "World", "Particles", "Utils", "Client"};
    private static final String[] ICONS = {"eye", "cube", "star", "swords", "gear"};
    private static final int ROW = 16, HEAD = 28, GAP = 8, COL = 112;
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
        zoom = Math.min(1f, Math.min(width / 612f, height / 318f));
        vw = (int) (width / zoom);
        vh = (int) (height / zoom);
        left = (vw - COL * 5 - GAP * 4) / 2;
        top = (vh - 296) / 2 + 58;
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
            Ui.panel(ctx, x, top, COL, PANELS, 8, 0.88);
            Ui.icon(ctx, ICONS[c.ordinal()], x + 9, top + 8, 13, accent);
            ctx.drawText(textRenderer, Ui.bold(TITLES[c.ordinal()]), x + 27, top + 11, 0xFFFFFFFF, false);
            int y = top + HEAD;
            for (Module m : column(c)) {
                boolean hover = open == null && in(mx, my, x, y, COL, ROW);
                if (hover) tip = ABOUT.getOrDefault(m.id, "");
                if (m.on) {
                    Ui.round(ctx, x + 4, y + 1, COL - 8, ROW - 2, 4, Ui.alpha(Ui.mix(rgb, 0x2A0A66, 0.35), hover ? 1 : 0.85), Ui.alpha(Ui.mix(rgb, 0x2A0A66, 0.6), 0.85));
                    Ui.icon(ctx, hover ? "right" : "down", x + COL - 17, y + 4, 9, 0xFFFFFFFF);
                } else if (hover) {
                    Ui.round(ctx, x + 4, y + 1, COL - 8, ROW - 2, 4, 0x24FFFFFF);
                }
                Text label = Ui.text(m.en);
                int room = COL - (m.on ? 28 : 16), length = textRenderer.getWidth(label);
                ctx.getMatrices().push();
                ctx.getMatrices().translate(x + 9, y + 4, 0);
                if (length > room) ctx.getMatrices().scale((float) room / length, 1, 1); // длинное название сжимаем
                ctx.drawText(textRenderer, label, 0, 0, m.on ? 0xFFFFFFFF : 0xFFD9D6E6, false);
                ctx.getMatrices().pop();
                y += ROW;
            }
        }

        int tipY = Math.max(2, top - 58);
        if (searching) {
            center(ctx, Ui.text((en ? "Search: " : "Поиск: ") + query + "_"), vw / 2, tipY, 0xFFFFFFFF);
        } else if (tip != null && !en) {
            center(ctx, Ui.text(tip), vw / 2, tipY, 0xFFFFFFFF);
        }

        boolean over = open == null && in(mx, my, vw / 2 - 64, buttonY, 128, 20);
        Ui.panel(ctx, vw / 2 - 64, buttonY, 128, 20, 10, over ? 1 : 0.88);
        Text editor = Ui.text(en ? "HUD editor" : "Редактор HUD");
        int ew = textRenderer.getWidth(editor) + 16;
        Ui.icon(ctx, "pencil", vw / 2 - ew / 2, buttonY + 5, 10, 0xFFFFFFFF);
        ctx.drawText(textRenderer, editor, vw / 2 - ew / 2 + 16, buttonY + 6, 0xFFFFFFFF, false);

        Text hint = Ui.text(en ? "Ctrl+F - search      LMB toggle      RMB settings" : "Ctrl+F - поиск      ЛКМ включить      ПКМ настройки");
        int half = textRenderer.getWidth(hint) / 2 + 36, fy = buttonY + 25;
        Ui.panel(ctx, vw / 2 - half, fy, half * 2, 18, 9, 0.88);
        center(ctx, hint, vw / 2, fy + 5, 0xFFE4E0F2);
        Ui.slashes(ctx, vw / 2 - half + 9, fy + 5, 8, accent);
        Ui.slashes(ctx, vw / 2 + half - 28, fy + 5, 8, accent);

        if (open != null) settings(ctx);
        ctx.getMatrices().pop();
    }

    private void center(DrawContext ctx, Text text, int cx, int y, int color) {
        ctx.drawText(textRenderer, text, cx - textRenderer.getWidth(text) / 2, y, color, false);
    }

    private void header(DrawContext ctx) {
        int accent = Palette.argb(0, 255), rgb = Palette.rgb(0), cx = vw / 2, y = top - 40;
        Ui.panel(ctx, cx - 165, y + 2, 330, 32, 16, 0.9);
        int lineY = y + 18;
        ctx.fill(left, lineY, cx - 170, lineY + 1, Ui.alpha(rgb, 0.45));
        ctx.fill(cx + 170, lineY, vw - left, lineY + 1, Ui.alpha(rgb, 0.45));
        Ui.slashes(ctx, cx - 150, y + 12, 12, accent);
        Ui.slashes(ctx, cx + 128, y + 12, 12, accent);

        Text first = Ui.title("Mihuil "), second = Ui.title("Visuals");
        int textW = textRenderer.getWidth(first) + textRenderer.getWidth(second);
        int start = cx - (textW + 44) / 2;
        Ui.panel(ctx, start, y, 34, 36, 9, 1);
        Ui.round(ctx, start + 3, y + 3, 28, 30, 7, 0xFF000000 | Ui.mix(rgb, 0xFFFFFF, 0.18), 0xFF000000 | Ui.mix(rgb, 0x2A0A66, 0.3));
        Ui.icon(ctx, "crown", start + 7, y - 16, 20, accent);
        Text m = Ui.title("M");
        ctx.drawText(textRenderer, m, start + 17 - textRenderer.getWidth(m) / 2, y + 13, 0xFFFFFFFF, false);
        ctx.drawText(textRenderer, first, start + 44, y + 13, 0xFFFFFFFF, false);
        ctx.drawText(textRenderer, second, start + 44 + textRenderer.getWidth(first), y + 13, accent, false);
    }

    private int panelX() { return vw / 2 - 90; }
    private int panelH() { return 30 + Math.max(1, open.settings.size()) * 20; }
    private int panelY() { return (vh - panelH()) / 2; }

    private void settings(DrawContext ctx) {
        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, 0, 300);
        int x = panelX(), y = panelY(), rgb = Palette.rgb(0);
        ctx.fill(0, 0, vw + 1, vh + 1, 0x80000000);
        Ui.panel(ctx, x, y, 180, panelH(), 9, 0.97);
        ctx.fill(x + 3, y + 21, x + 177, y + 22, Ui.alpha(rgb, 0.6));
        ctx.drawText(textRenderer, Ui.bold(open.en), x + 9, y + 8, 0xFFFFFFFF, false);
        ctx.drawTextWithShadow(textRenderer, "✕", x + 166, y + 8, 0xFF8B90B3);
        int row = y + 26;
        if (open.settings.isEmpty()) ctx.drawTextWithShadow(textRenderer, Ui.text(Modules.english() ? "No settings" : "Нет настроек"), x + 9, row + 4, 0xFF8B90B3);
        for (Setting s : open.settings) {
            ctx.fill(x + 6, row, x + 174, row + 17, 0x30FFFFFF);
            if (s.type == Setting.Type.NUMBER) {
                ctx.fill(x + 6, row, x + 6 + (int) (168 * (s.value - s.min) / (s.max - s.min)), row + 17, Ui.alpha(rgb, 0.55));
            }
            if (s.type == Setting.Type.COLOR) ctx.fill(x + 158, row + 3, x + 170, row + 14, Palette.argb(s.index(), 255));
            ctx.drawText(textRenderer, Ui.text((Modules.english() ? s.en : s.ru) + ": " + s.display()), x + 11, row + 5, 0xFFFFFFFF, false);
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
        if (in(mx, my, vw / 2 - 64, buttonY, 128, 20)) {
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
