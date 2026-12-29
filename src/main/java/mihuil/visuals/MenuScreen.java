package mihuil.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.InputUtil;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Меню: боковая панель и карточки функций в два столбца. */
public class MenuScreen extends Screen {
    private enum Page { RENDER, INTERFACE, UTILITY, THEMES, WAYPOINTS, CONFIGS, NICK }

    private static final int W = 580, H = 330, SIDE = 140, CARD_W = 208, CARD_H = 36, STEP = 42, ROWS = 6;
    private static final int TEXT = 0xFFEDEAF7, MUTED = 0xFF8F89A8;

    /** Кликабельная область: заполняется при отрисовке. */
    private record Spot(int x, int y, int w, int h, Runnable left, Runnable right) {}

    private static Page page = Page.RENDER;
    private static boolean onlyEnabled;
    private final List<Spot> spots = new ArrayList<>();
    private Module open, binding;
    private Setting dragging;
    private float zoom = 1;
    private int vw, vh, x0, y0, scroll;
    private String query = "";
    private final long born = System.currentTimeMillis();
    private long pageBorn = born, popupBorn;
    private Module popup;
    private float scrolled;

    private net.minecraft.client.gui.screen.Screen parent;

    MenuScreen() {
        super(Text.literal("Mihuil Visuals"));
    }

    /** Сразу открыть страницу смены ника. */
    static MenuScreen nickPage() {
        page = Page.NICK;
        return new MenuScreen();
    }

    /** Страница ника с возвратом на экран, откуда её открыли. */
    static MenuScreen nickPage(net.minecraft.client.gui.screen.Screen back) {
        MenuScreen s = nickPage();
        s.parent = back;
        return s;
    }

    private void layout() {
        zoom = Math.min(1f, Math.min(width / (W + 16f), height / (H + 16f)));
        vw = (int) (width / zoom);
        vh = (int) (height / zoom);
        x0 = (vw - W) / 2;
        y0 = (vh - H) / 2;
    }

    private static boolean en() {
        return Modules.english();
    }

    /** Служебные модули живут на странице тем и не показываются карточками в разделах. */
    private static List<Module> themeModules() {
        return List.of(Modules.THEME, Modules.GLASS, Modules.GUI_SOUNDS, Modules.LANGUAGE, Modules.GLOBALS, Modules.LOADING);
    }

    private static boolean settingsOnly(Module m) {
        return m == Modules.GLOBALS || m == Modules.THEME || m == Modules.LANGUAGE || m == Modules.CLICK_GUI;
    }

    private List<Module> cards() {
        String find = query.toLowerCase(Locale.ROOT);
        return Modules.ALL.stream().filter(m -> {
            if (!find.isEmpty()) return m != Modules.CONFIG && (m.en + " " + m.ru + " " + m.about).toLowerCase(Locale.ROOT).contains(find);
            if (page == Page.THEMES) return themeModules().contains(m);
            if (m.category.ordinal() != page.ordinal() || themeModules().contains(m)) return false;
            return !onlyEnabled || m.on;
        }).toList();
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, (int) (Modules.CLICK_GUI.num("Затемнение") * 255) << 24 | Palette.shade(0.02));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        layout();
        int mx = (int) (mouseX / zoom), my = (int) (mouseY / zoom);
        spots.clear();
        int rgb = Palette.rgb(0), accent = 0xFF000000 | rgb;
        ctx.getMatrices().push();
        ctx.getMatrices().scale(zoom, zoom, 1);
        // меню при открытии выплывает и чуть увеличивается
        float in = Anim.appear(born, 220);
        ctx.getMatrices().translate(vw / 2f, vh / 2f + (1 - in) * 14, 0);
        ctx.getMatrices().scale(0.93f + 0.07f * in, 0.93f + 0.07f * in, 1);
        ctx.getMatrices().translate(-vw / 2f, -vh / 2f, 0);
        Ui.panel(ctx, x0, y0, W, H, 14, 0.94);
        sidebar(ctx, mx, my, rgb, accent);
        top(ctx, mx, my, rgb, accent);
        // содержимое новой страницы въезжает справа
        ctx.getMatrices().push();
        ctx.getMatrices().translate((1 - Anim.appear(pageBorn, 200)) * 18, 0, 0);
        if (page == Page.WAYPOINTS && query.isEmpty()) waypoints(ctx, mx, my, accent);
        else if (page == Page.CONFIGS && query.isEmpty()) configs(ctx, mx, my, rgb);
        else if (page == Page.NICK && query.isEmpty()) nick(ctx, mx, my, rgb, accent);
        else {
            if (page == Page.THEMES && query.isEmpty()) swatches(ctx, mx, my);
            grid(ctx, mx, my, rgb, accent);
        }
        ctx.getMatrices().pop();
        if (open != popup) {
            popup = open;
            popupBorn = System.currentTimeMillis();
        }
        if (open != null) {
            spots.clear();
            settings(ctx);
        }
        ctx.getMatrices().pop();
    }

    private void sidebar(DrawContext ctx, int mx, int my, int rgb, int accent) {
        Ui.round(ctx, x0 + 4, y0 + 4, SIDE - 6, H - 8, 11, Ui.alpha(Palette.shade(0.02), 0.55));
        Ui.icon(ctx, "crown", x0 + 14, y0 + 15, 17, accent);
        ctx.drawText(textRenderer, Ui.bold("Mihuil Visuals"), x0 + 38, y0 + 20, accent, false);
        int activeY = switch (page) {
            case RENDER -> 48;
            case INTERFACE -> 72;
            case UTILITY -> 122;
            case THEMES -> 172;
            case WAYPOINTS -> 196;
            case CONFIGS -> 220;
            case NICK -> 244;
        };
        if (query.isEmpty()) Ui.round(ctx, x0 + 10, y0 + Math.round(Anim.to("menu.side", activeY)), SIDE - 18, 21, 6, Ui.alpha(Palette.shade(0.35), 1));
        side(ctx, mx, my, "Render", "gear", y0 + 48, Page.RENDER, rgb);
        side(ctx, mx, my, "Interface", "star", y0 + 72, Page.INTERFACE, rgb);
        section(ctx, "Other", y0 + 108);
        side(ctx, mx, my, "Utility", "swords", y0 + 122, Page.UTILITY, rgb);
        section(ctx, "Client", y0 + 158);
        side(ctx, mx, my, "Themes", "pencil", y0 + 172, Page.THEMES, rgb);
        side(ctx, mx, my, "Waypoints", "target", y0 + 196, Page.WAYPOINTS, rgb);
        side(ctx, mx, my, "Configs", "cube", y0 + 220, Page.CONFIGS, rgb);
        side(ctx, mx, my, "Nick", "person", y0 + 244, Page.NICK, rgb);
        int y = y0 + H - 36;
        boolean hover = in(mx, my, x0 + 10, y, SIDE - 18, 24);
        Ui.round(ctx, x0 + 10, y, SIDE - 18, 24, 7, Ui.alpha(Palette.shade(0.55), hover ? 1 : 0.8));
        Ui.icon(ctx, "pencil", x0 + 18, y + 7, 10, 0xFFFFFFFF);
        ctx.drawText(textRenderer, Ui.bold(en() ? "HUD editor" : "Редактор HUD"), x0 + 34, y + 8, 0xFFFFFFFF, false);
        spot(x0 + 10, y, SIDE - 18, 24, this::editor);
    }

    private void section(DrawContext ctx, String name, int y) {
        ctx.drawText(textRenderer, Ui.text(name), x0 + 16, y, MUTED, false);
        int from = x0 + 22 + textRenderer.getWidth(Ui.text(name));
        ctx.fill(from, y + 4, x0 + SIDE - 12, y + 5, 0x24FFFFFF);
    }

    private void side(DrawContext ctx, int mx, int my, String name, String icon, int y, Page target, int rgb) {
        boolean active = page == target && query.isEmpty(), hover = in(mx, my, x0 + 10, y, SIDE - 18, 21);
        float h = Anim.to("side." + name, hover && !active ? 1 : 0, 0, 16);
        if (h > 0.02f) Ui.round(ctx, x0 + 10, y, SIDE - 18, 21, 6, Ui.alpha(0xFFFFFF, 0.11 * h));
        Ui.icon(ctx, icon, x0 + 19, y + 5, 11, 0xFF000000 | rgb);
        ctx.drawText(textRenderer, Ui.text(name), x0 + 38, y + 7, active ? 0xFF000000 | Ui.mix(rgb, 0xFFFFFF, 0.35) : TEXT, false);
        spot(x0 + 10, y, SIDE - 18, 21, () -> {
            if (page != target || !query.isEmpty()) {
                pageBorn = System.currentTimeMillis();
                Anim.reset("menu.scroll");
            }
            page = target;
            scroll = 0;
            query = "";
        });
    }

    private void top(DrawContext ctx, int mx, int my, int rgb, int accent) {
        int x = x0 + SIDE + 8, y = y0 + 10;
        Ui.round(ctx, x, y, 84, 22, 7, onlyEnabled ? Ui.alpha(Palette.shade(0.45), 1) : 0x22FFFFFF);
        Text view = Ui.text("Activity view");
        ctx.drawText(textRenderer, view, x + 42 - textRenderer.getWidth(view) / 2, y + 7, onlyEnabled ? 0xFFFFFFFF : MUTED, false);
        if (onlyEnabled) ctx.fill(x + 12, y + 20, x + 72, y + 22, accent);
        spot(x, y, 84, 22, () -> {
            onlyEnabled = !onlyEnabled;
            scroll = 0;
        });
        String name = page.name().charAt(0) + page.name().substring(1).toLowerCase(Locale.ROOT);
        Ui.round(ctx, x + 90, y, textRenderer.getWidth(Ui.text(name)) + 34, 22, 7, 0x22FFFFFF);
        Ui.icon(ctx, "gear", x + 98, y + 6, 10, accent);
        ctx.drawText(textRenderer, Ui.text(name), x + 114, y + 7, TEXT, false);

        int sx = x0 + W - 138;
        Ui.round(ctx, sx, y, 128, 22, 7, 0x22FFFFFF);
        if (!query.isEmpty()) Ui.ring(ctx, sx, y, 128, 22, 7, 0, 2, accent);
        Text search = Ui.text(query.isEmpty() ? (en() ? "Search" : "Поиск") : query + "_");
        ctx.drawText(textRenderer, search, sx + 9, y + 7, query.isEmpty() ? MUTED : TEXT, false);
        Ui.icon(ctx, "search", sx + 111, y + 6, 10, accent);
    }

    private void grid(DrawContext ctx, int mx, int my, int rgb, int accent) {
        List<Module> list = cards();
        int rows = (list.size() + 1) / 2;
        scroll = Math.max(0, Math.min(scroll, rows - ROWS));
        int gx = x0 + SIDE + 8, gy = y0 + 40 + (page == Page.THEMES && query.isEmpty() ? STEP : 0);
        scrolled = Anim.on() ? Anim.to("menu.scroll", scroll, scroll, 18) : scroll;
        int view = ROWS * STEP - 6, first = Math.max(0, (int) scrolled), before = spots.size();
        // обрезаем по области карточек; координаты ножниц задаются без масштаба меню
        float k = ctx.getMatrices().peek().getPositionMatrix().m00();
        float ox = ctx.getMatrices().peek().getPositionMatrix().m30(), oy = ctx.getMatrices().peek().getPositionMatrix().m31();
        ctx.getMatrices().push();
        ctx.getMatrices().loadIdentity();
        ctx.enableScissor((int) (ox + (gx - 1) * k), (int) (oy + (gy - 1) * k),
                (int) Math.ceil(ox + (gx + CARD_W * 2 + 9) * k), (int) Math.ceil(oy + (gy + view + 1) * k));
        ctx.getMatrices().pop();
        for (int i = first * 2; i < Math.min(list.size(), (first + ROWS + 1) * 2); i++) {
            card(ctx, list.get(i), gx + i % 2 * (CARD_W + 8), gy + Math.round((i / 2 - scrolled) * STEP), mx, my, rgb, accent);
        }
        ctx.disableScissor();
        // то, что ушло за край, не нажимается
        spots.subList(before, spots.size()).removeIf(p -> p.y() + p.h() / 2 < gy || p.y() + p.h() / 2 > gy + view);
        if (list.isEmpty()) ctx.drawText(textRenderer, Ui.text(en() ? "Nothing here" : "Ничего нет"), gx + 8, gy + 10, MUTED, false);
        if (rows > ROWS) {
            int track = ROWS * STEP - 6, thumb = track * ROWS / rows;
            int ty = gy + Math.round((track - thumb) * scrolled / (rows - ROWS));
            Ui.round(ctx, x0 + W - 7, ty, 3, thumb, 1, accent);
        }
    }

    private void card(DrawContext ctx, Module m, int x, int y, int mx, int my, int rgb, int accent) {
        boolean hover = open == null && in(mx, my, x, y, CARD_W, CARD_H);
        float h = Anim.to("hover." + m.id, hover ? 1 : 0, 0, 16);
        float on = Anim.to("on." + m.id, m.on ? 1 : 0);
        Ui.round(ctx, x, y, CARD_W, CARD_H, 9, Ui.alpha(Palette.shade(0.11 + 0.13 * h), 0.95));
        Ui.ring(ctx, x, y, CARD_W, CARD_H, 9, 0, 1, Ui.alpha(rgb, 0.18 + 0.37 * Math.max(on, h)));
        Ui.icon(ctx, m.icon, x + 10, y + 11, 14, accent);
        fitted(ctx, Ui.bold(m.en), x + 33, y + 7, 90, TEXT);
        if (Modules.CLICK_GUI.get("Описания").index() == 0) description(ctx, en() ? m.ru : m.about, x + 33, y + 22);

        boolean toggle = !settingsOnly(m);
        if (toggle) {
            String key = binding == m ? "..." : keyName(m.key);
            Text label = Ui.text(key);
            int kx = x + CARD_W - 34 - textRenderer.getWidth(label);
            ctx.drawText(textRenderer, label, kx, y + 8, binding == m ? accent : MUTED, false);
            spot(kx - 4, y + 3, textRenderer.getWidth(label) + 8, 16, () -> binding = m);
            boolean onGear = open == null && in(mx, my, x + CARD_W - 28, y + 2, 20, 17);
            Ui.icon(ctx, "gear", x + CARD_W - 25, y + 6, 11, onGear ? 0xFFFFFFFF : accent);
            spot(x + CARD_W - 28, y + 2, 20, 17, () -> open = m);
            int tx = x + CARD_W - 32;
            Ui.round(ctx, tx, y + 20, 24, 12, 6, Ui.mix(Ui.alpha(Palette.shade(0.3), 1), Ui.alpha(Ui.mix(rgb, 0x000000, 0.2), 1), on));
            Ui.round(ctx, tx + Math.round(2 + 12 * on), y + 22, 8, 8, 4, Ui.mix(0xFF8F89A8, 0xFFFFFFFF, on));
        } else {
            Ui.icon(ctx, "right", x + CARD_W - 20, y + 13, 10, accent);
        }
        spots.add(new Spot(x, y, CARD_W, CARD_H, () -> {
            if (!toggle) open = m;
            else toggle(m);
        }, () -> open = m));
    }

    /** Текст, который сжимается, если не помещается. */
    private void fitted(DrawContext ctx, Text text, int x, int y, int room, int color) {
        int length = textRenderer.getWidth(text);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x, y, 0);
        if (length > room) {
            float k = Math.max(0.7f, (float) room / length);
            ctx.getMatrices().scale(k, k, 1);
        }
        ctx.drawText(textRenderer, text, 0, 0, color, false);
        ctx.getMatrices().pop();
    }

    /** Описание одним мелким размером; длинное обрезается. */
    private void description(DrawContext ctx, String text, int x, int y) {
        int room = (int) (138 / 0.82f);
        if (textRenderer.getWidth(Ui.text(text)) > room) {
            while (!text.isEmpty() && textRenderer.getWidth(Ui.text(text + "…")) > room) text = text.substring(0, text.length() - 1);
            text = text.stripTrailing() + "…";
        }
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x, y, 0);
        ctx.getMatrices().scale(0.82f, 0.82f, 1);
        ctx.drawText(textRenderer, Ui.text(text), 0, 0, MUTED, false);
        ctx.getMatrices().pop();
    }

    static String keyName(int key) {
        if (key == 0) return "none";
        return InputUtil.fromKeyCode(key, 0).getLocalizedText().getString().toUpperCase(Locale.ROOT);
    }

    private void toggle(Module m) {
        m.on = !m.on;
        Config.save();
        Notify.show(m.en + (m.on ? " — включено" : " — выключено"));
        sound(m.on ? 1.3f : 1f);
    }

    private void sound(float pitch) {
        if (Modules.GUI_SOUNDS.on) client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK.value(), pitch,
                (float) Modules.GUI_SOUNDS.num("Громкость")));
    }

    private void button(DrawContext ctx, int x, int y, int w, String text, int mx, int my, int rgb, boolean active, Runnable action) {
        boolean hover = in(mx, my, x, y, w, 24);
        float h = Anim.to("button." + text, active || hover ? 1 : 0, 0, 16);
        Ui.round(ctx, x, y, w, 24, 7, Ui.alpha(Palette.shade(0.55), 0.55 + 0.45 * h));
        Text label = Ui.bold(text);
        ctx.drawText(textRenderer, label, x + (w - textRenderer.getWidth(label)) / 2, y + 8, 0xFFFFFFFF, false);
        spot(x, y, w, 24, action);
    }

    private static final int[] THEMES = {9, 6, 8, 11, 3, 10, 7, 4, 2, 1};

    /** Цвета оформления одним нажатием. */
    private void swatches(DrawContext ctx, int mx, int my) {
        int x = x0 + SIDE + 8, y = y0 + 40;
        Ui.round(ctx, x, y, CARD_W * 2 + 8, CARD_H, 9, Ui.alpha(Palette.shade(0.11), 0.95));
        ctx.drawText(textRenderer, Ui.bold(en() ? "Color" : "Цвет меню"), x + 10, y + 14, TEXT, false);
        int current = Modules.THEME.get("Цвет").index();
        if (current == 0) current = 9;
        for (int i = 0; i < THEMES.length; i++) {
            int index = THEMES[i], sx = x + 90 + i * 33;
            if (index == current || in(mx, my, sx, y + 6, 24, 24)) Ui.round(ctx, sx - 2, y + 4, 28, 28, 14, 0xFFFFFFFF);
            Ui.round(ctx, sx, y + 6, 24, 24, 12, 0xFF000000 | Palette.rgb(index));
            if (index == 11 && index != current) Ui.ring(ctx, sx, y + 6, 24, 24, 12, 0, 2, 0x80FFFFFF);
            spot(sx, y + 6, 24, 24, () -> {
                Modules.THEME.get("Цвет").set(index);
                Config.save();
            });
        }
    }

    private String nickInput = Nick.custom();

    /** Свой ник: виден только на этом компьютере. */
    private void nick(DrawContext ctx, int mx, int my, int rgb, int accent) {
        int x = x0 + SIDE + 12, y = y0 + 48;
        ctx.drawText(textRenderer, Ui.bold(en() ? "Your nickname in game" : "Ваш ник в игре"), x, y, TEXT, false);
        Ui.round(ctx, x, y + 16, 260, 26, 8, 0x22FFFFFF);
        Ui.ring(ctx, x, y + 16, 260, 26, 8, 0, 2, accent);
        String caret = System.currentTimeMillis() / 500 % 2 == 0 ? "_" : "";
        ctx.drawText(textRenderer, Ui.text(nickInput + caret), x + 10, y + 25, TEXT, false);
        button(ctx, x, y + 52, 126, en() ? "Apply" : "Применить", mx, my, rgb, false, this::applyNick);
        button(ctx, x + 134, y + 52, 126, en() ? "Reset" : "Вернуть свой", mx, my, rgb, false, () -> {
            nickInput = "";
            applyNick();
        });
        ctx.drawText(textRenderer, Ui.text(en() ? "Type a nick and press Enter" : "Напишите ник и нажмите Enter"), x, y + 88, MUTED, false);
        ctx.drawText(textRenderer, Ui.text(en() ? "Only you see it. The server keeps your account name."
                : "Ник видите только вы. На сервере останется ник аккаунта."), x, y + 102, MUTED, false);
    }

    private void applyNick() {
        Nick.set(nickInput);
        Modules.NAME.on = !Nick.custom().isEmpty();
        Config.save();
        Notify.show(Nick.custom().isEmpty() ? "Ник возвращён" : "Ник на экране: " + Nick.custom());
    }

    private boolean typingNick() {
        return page == Page.NICK && query.isEmpty() && open == null && binding == null;
    }

    private void waypoints(DrawContext ctx, int mx, int my, int accent) {
        int x = x0 + SIDE + 8, y = y0 + 42, rgb = Palette.rgb(0);
        if (client.player == null) {
            ctx.drawText(textRenderer, Ui.text(en() ? "Join a world to add points" : "Зайдите в мир, чтобы ставить метки"), x + 8, y + 8, MUTED, false);
            return;
        }
        button(ctx, x, y, 200, en() ? "Add point here" : "Поставить метку здесь", mx, my, rgb, false, () -> {
            Waypoints.add();
            scroll = 0;
        });
        List<Waypoints.Point> list = Waypoints.here();
        scroll = Math.max(0, Math.min(scroll, list.size() - 7));
        y += 30;
        for (Waypoints.Point p : list.subList(scroll, Math.min(list.size(), scroll + 7))) {
            Ui.round(ctx, x, y, 424, 30, 8, Ui.alpha(Palette.shade(0.11), 0.95));
            Ui.icon(ctx, "target", x + 10, y + 9, 12, accent);
            ctx.drawText(textRenderer, Ui.bold(p.name()), x + 30, y + 11, TEXT, false);
            ctx.drawText(textRenderer, Ui.text(p.x() + "  " + p.y() + "  " + p.z()), x + 150, y + 11, MUTED, false);
            ctx.drawText(textRenderer, Ui.text(en() ? "Delete" : "Удалить"), x + 370, y + 11, 0xFFFF7A8A, false);
            spot(x + 362, y + 4, 58, 22, () -> Waypoints.remove(p));
            y += 36;
        }
    }

    private void configs(DrawContext ctx, int mx, int my, int rgb) {
        int x = x0 + SIDE + 8, y = y0 + 48;
        int current = Modules.CONFIG.get("Профиль").index();
        ctx.drawText(textRenderer, Ui.text(en() ? "Settings are saved into the selected profile" : "Настройки сохраняются в выбранный профиль"), x + 4, y, MUTED, false);
        for (int i = 0; i < 3; i++) {
            int slot = i;
            button(ctx, x + i * 144, y + 16, 136, (en() ? "Profile " : "Профиль ") + (i + 1), mx, my, rgb, current == i, () -> {
                Config.save();
                Modules.CONFIG.get("Профиль").set(slot);
                Config.load(slot);
                Config.save();
                Notify.show((en() ? "Profile " : "Профиль ") + (slot + 1));
            });
        }
        ctx.drawText(textRenderer, Ui.text(en() ? "Presets" : "Готовые наборы"), x + 4, y + 56, MUTED, false);
        for (int i = 0; i < Share.PRESETS.length; i++) {
            int preset = i;
            button(ctx, x + i * 144, y + 70, 136, Share.PRESETS[i], mx, my, rgb, false, () -> Share.preset(preset));
        }
        ctx.drawText(textRenderer, Ui.text(en() ? "Share settings with a friend" : "Обмен настройками с другом"), x + 4, y + 110, MUTED, false);
        button(ctx, x, y + 124, 208, en() ? "Copy my settings" : "Скопировать мои", mx, my, rgb, false, Share::copy);
        button(ctx, x + 216, y + 124, 208, en() ? "Paste from friend" : "Вставить от друга", mx, my, rgb, false, Share::paste);
        ctx.drawText(textRenderer, Ui.text(en() ? "Send the copied text to a friend in chat" : "Скопированный текст отправьте другу в мессенджере"), x + 4, y + 156, MUTED, false);
    }

    private int panelH() { return 32 + Math.max(1, open.settings.size()) * 20; }
    private int panelX() { return vw / 2 - 100; }
    private int panelY() { return (vh - panelH()) / 2; }

    private void settings(DrawContext ctx) {
        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, 0, 300);
        int x = panelX(), y = panelY(), rgb = Palette.rgb(0);
        float in = Anim.appear(popupBorn, 180);
        ctx.fill(0, 0, vw + 1, vh + 1, (int) (0x90 * in) << 24);
        ctx.getMatrices().translate(vw / 2f, vh / 2f + (1 - in) * 8, 0);
        ctx.getMatrices().scale(0.9f + 0.1f * in, 0.9f + 0.1f * in, 1);
        ctx.getMatrices().translate(-vw / 2f, -vh / 2f, 0);
        Ui.panel(ctx, x, y, 200, panelH(), 10, 0.98);
        ctx.drawText(textRenderer, Ui.bold(open.en), x + 10, y + 9, 0xFFFFFFFF, false);
        ctx.drawTextWithShadow(textRenderer, "✕", x + 186, y + 9, MUTED);
        int row = y + 26;
        if (open.settings.isEmpty()) ctx.drawText(textRenderer, Ui.text(en() ? "No settings" : "Нет настроек"), x + 10, row + 5, MUTED, false);
        for (Setting s : open.settings) {
            Ui.round(ctx, x + 6, row, 188, 17, 5, 0x22FFFFFF);
            if (s.type == Setting.Type.NUMBER) {
                int fill = Math.round(Anim.to("fill." + open.id + s.ru, (float) (188 * (s.value - s.min) / (s.max - s.min)), 0, 18));
                if (fill > 4) Ui.round(ctx, x + 6, row, fill, 17, 5, Ui.alpha(rgb, 0.55));
            }
            if (s.type == Setting.Type.COLOR) Ui.round(ctx, x + 176, row + 3, 12, 11, 3, Palette.argb(s.index(), 255));
            String line = (en() ? s.en : s.ru) + ": " + s.display();
            if (s.type == Setting.Type.FILE) {
                while (line.length() > 4 && textRenderer.getWidth(Ui.text(line)) > 140) line = line.substring(0, line.length() - 1);
                ctx.drawText(textRenderer, Ui.bold(en() ? "folder" : "папка"), x + 156, row + 5, 0xFF000000 | rgb, false);
            }
            ctx.drawText(textRenderer, Ui.text(line), x + 11, row + 5, 0xFFFFFFFF, false);
            row += 20;
        }
        ctx.getMatrices().pop();
    }

    private void spot(int x, int y, int w, int h, Runnable action) {
        spots.add(new Spot(x, y, w, h, action, action));
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void editor() {
        Config.save();
        client.setScreen(new HudEditor());
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        layout();
        double mx = mouseX / zoom, my = mouseY / zoom;
        if (binding != null && button > 1) {
            binding = null;
            return true;
        }
        if (open != null) {
            int x = panelX(), y = panelY();
            if (!in(mx, my, x, y, 200, panelH()) || my < y + 22 && mx > x + 178) {
                open = null;
                Config.save();
                return true;
            }
            int i = (int) Math.floor((my - y - 26) / 20);
            if (i >= 0 && i < open.settings.size()) {
                Setting s = open.settings.get(i);
                if (s.type == Setting.Type.FILE) {
                    if (mx > x + 150) Media.open(s);
                    else {
                        Media.next(s, button == 1 ? -1 : 1);
                        Config.save();
                    }
                } else if (s.type == Setting.Type.NUMBER) {
                    dragging = s;
                    drag(mx);
                } else {
                    int n = s.options.length;
                    s.set((s.index() + (button == 1 ? n - 1 : 1)) % n);
                    Config.save();
                }
            }
            return true;
        }
        // мелкие области (бинд) добавляются раньше своей карточки и имеют приоритет
        for (Spot s : spots) {
            if (!in(mx, my, s.x(), s.y(), s.w(), s.h())) continue;
            (button == 1 ? s.right() : s.left()).run();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void drag(double mx) {
        dragging.set(dragging.min + (mx - panelX() - 6) / 188 * (dragging.max - dragging.min));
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
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        if (open == null && vertical != 0) scroll = Math.max(0, scroll - (int) Math.signum(vertical));
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (binding != null) {
            binding.key = key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_DELETE || key == GLFW.GLFW_KEY_BACKSPACE ? 0 : key;
            binding = null;
            Config.save();
            return true;
        }
        if (typingNick()) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                applyNick();
                return true;
            }
            if (key == GLFW.GLFW_KEY_BACKSPACE) {
                if (!nickInput.isEmpty()) nickInput = nickInput.substring(0, nickInput.length() - 1);
                return true;
            }
        }
        if (key == GLFW.GLFW_KEY_ESCAPE && open != null) {
            open = null;
            Config.save();
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE && !query.isEmpty()) {
            query = "";
            return true;
        }
        if (key == GLFW.GLFW_KEY_BACKSPACE && !query.isEmpty()) {
            query = query.substring(0, query.length() - 1);
            scroll = 0;
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (typingNick()) {
            if (nickInput.length() < 16 && Nick.allowed(chr)) nickInput += chr;
            return true;
        }
        if (open == null && binding == null && query.length() < 20 && (chr != ' ' || !query.isEmpty())) {
            query += chr;
            scroll = 0;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public void close() {
        Config.save();
        if (parent != null) client.setScreen(parent);
        else super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
