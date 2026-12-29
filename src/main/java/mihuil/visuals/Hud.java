package mihuil.visuals;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Элементы HUD. Позиция хранится долей свободного места, поэтому не уезжает при смене разрешения. */
final class Hud {
    private static final int TEXT = 0xFFEEF0FF, MUTED = 0xFF9A9DAE;

    static final class Element {
        final String id, name;
        private final double startX, startY;
        double fx, fy;
        int x, y, w, h;

        Element(String id, String name, double x, double y) {
            this.id = id;
            this.name = name;
            startX = fx = x;
            startY = fy = y;
        }

        void reset() {
            fx = startX;
            fy = startY;
        }
    }

    static final Element WATERMARK = new Element("watermark", "Логотип", 0.008, 0.012);
    static final Element FPS = new Element("fps", "FPS", 0.008, 0.115);
    static final Element XYZ = new Element("xyz", "Координаты", 0.008, 0.195);
    static final Element ISLAND = new Element("island", "Dynamic Island", 0.5, 0.012);
    static final Element KEYS = new Element("keys", "Клавиши", 0.01, 0.96);
    static final Element ARMOR = new Element("armor", "Броня", 0.99, 0.72);
    static final Element POTIONS = new Element("potions", "Зелья", 0.99, 0.16);
    static final Element COOLDOWNS = new Element("cooldowns", "Перезарядки", 0.99, 0.45);
    static final Element TARGET = new Element("target", "Цель", 0.5, 0.68);
    static final Element INVENTORY = new Element("inventory", "Инвентарь", 0.99, 0.99);
    static final Element BINDS = new Element("binds", "Бинды", 0.008, 0.32);
    static final Element STOPWATCH = new Element("stopwatch", "Секундомер", 0.5, 0.1);
    static final Element SESSION = new Element("session", "Сессия", 0.008, 0.46);
    static final List<Element> ELEMENTS = List.of(WATERMARK, FPS, XYZ, ISLAND, KEYS, ARMOR, POTIONS, COOLDOWNS, TARGET, INVENTORY, BINDS,
            STOPWATCH, SESSION);

    static float scale() {
        return (float) Modules.GLOBALS.num("Размер HUD");
    }

    private static double opacity() {
        return Modules.GLOBALS.num("Фон HUD");
    }

    static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || mc.currentScreen instanceof HudEditor || mc.currentScreen instanceof MenuScreen) return;
        if (Modules.BAD_TRIP.on) {
            float hue = (float) (System.currentTimeMillis() / 4000.0 * Modules.BAD_TRIP.num("Скорость") % 1);
            int rgb = java.awt.Color.HSBtoRGB(hue, 0.8f, 1f) & 0xFFFFFF;
            ctx.fill(0, 0, ctx.getScaledWindowWidth(), ctx.getScaledWindowHeight(),
                    (int) (Modules.BAD_TRIP.num("Сила") * 255) << 24 | rgb);
        }
        if (mc.getDebugHud().shouldShowDebugHud()) return;
        draw(ctx, false);
    }

    /** Рисует все включённые элементы; в редакторе возвращает их рамки в элементах. */
    static List<Element> draw(DrawContext ctx, boolean editing) {
        MinecraftClient mc = MinecraftClient.getInstance();
        float scale = scale();
        int width = (int) (ctx.getScaledWindowWidth() / scale), height = (int) (ctx.getScaledWindowHeight() / scale);
        List<Element> shown = new ArrayList<>();
        ctx.getMatrices().push();
        ctx.getMatrices().scale(scale, scale, 1);
        if (Modules.WATERMARK.on) watermark(ctx, mc, place(WATERMARK, shown, width, height, logoWidth(mc), 22));
        if (Modules.COORDS.on) {
            if (Modules.COORDS.get("FPS").index() == 0) stat(ctx, mc, FPS, shown, width, height, "FPS", String.valueOf(mc.getCurrentFps()));
            if (Modules.COORDS.get("XYZ").index() == 0) stat(ctx, mc, XYZ, shown, width, height, "XYZ",
                    mc.player.getBlockX() + "  " + mc.player.getBlockY() + "  " + mc.player.getBlockZ());
        }
        if (Modules.ISLAND.on) {
            String text = mc.player.getName().getString();
            if (Modules.ISLAND.get("FPS").index() == 0) text += "  •  " + mc.getCurrentFps() + " FPS";
            if (Modules.ISLAND.get("Время").index() == 0) text += "  •  " + java.time.LocalTime.now().withNano(0).withSecond(0);
            Element e = place(ISLAND, shown, width, height, mc.textRenderer.getWidth(text) + 24, 18);
            Ui.panel(ctx, e.x, e.y, e.w, e.h, 9, opacity());
            ctx.drawCenteredTextWithShadow(mc.textRenderer, text, e.x + e.w / 2, e.y + 5, TEXT);
        }
        if (Modules.KEYSTROKES.on) keys(ctx, mc, place(KEYS, shown, width, height, 64, Modules.KEYSTROKES.get("Пробел").index() == 0 ? 64 : 42));
        if (Modules.ARMOR.on) armor(ctx, mc, shown, width, height, editing);
        HudPanels.draw(ctx, mc, shown, width, height, editing, opacity());
        ctx.getMatrices().pop();
        return shown;
    }

    static Element place(Element e, List<Element> shown, int width, int height, int w, int h) {
        e.w = w;
        e.h = h;
        e.x = (int) Math.round(e.fx * Math.max(0, width - w));
        e.y = (int) Math.round(e.fy * Math.max(0, height - h));
        shown.add(e);
        return e;
    }

    private static MutableText bold(String s) {
        return Ui.bold(s);
    }

    /** Бегущий перелив от цвета темы к белому. */
    private static MutableText shimmer(String s) {
        MutableText out = Text.empty();
        int base = Palette.rgb(0);
        for (int i = 0; i < s.length(); i++) {
            double t = 0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 350.0 - i * 0.55);
            out.append(bold(String.valueOf(s.charAt(i))).withColor(mix(base, 0xFFFFFF, t * 0.35)));
        }
        return out;
    }

    private static int mix(int a, int b, double t) {
        int out = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            out |= (int) ((a >> shift & 255) * (1 - t) + (b >> shift & 255) * t) << shift;
        }
        return out;
    }

    static int logoWidth(MinecraftClient mc) {
        return 34 + mc.textRenderer.getWidth(bold("Mihuil ")) + mc.textRenderer.getWidth(bold("Visuals")) + 30;
    }

    static void watermark(DrawContext ctx, MinecraftClient mc, Element e) {
        int accent = Palette.rgb(0);
        Ui.panel(ctx, e.x, e.y, e.w, e.h, 11, opacity());
        Ui.round(ctx, e.x + 4, e.y + 3, 18, 16, 5, 0xFF000000 | Ui.mix(accent, 0xFFFFFF, 0.2), 0xFF000000 | Ui.mix(accent, 0x000000, 0.45));
        ctx.drawText(mc.textRenderer, bold("M"), e.x + 13 - mc.textRenderer.getWidth(bold("M")) / 2, e.y + 7, 0xFFFFFFFF, false);
        ctx.fill(e.x + 27, e.y + 5, e.x + 28, e.y + e.h - 5, Ui.alpha(accent, 0.8));
        ctx.drawText(mc.textRenderer, bold("Mihuil "), e.x + 34, e.y + 7, 0xFFFFFFFF, false);
        ctx.drawText(mc.textRenderer, Modules.WATERMARK.get("Перелив").index() == 0 ? shimmer("Visuals") : bold("Visuals").withColor(accent), e.x + 34 + mc.textRenderer.getWidth(bold("Mihuil ")), e.y + 7, 0xFFFFFFFF, false);
        Ui.slashes(ctx, e.x + e.w - 26, e.y + 7, 8, Ui.alpha(accent, 0.45));
    }

    static void stat(DrawContext ctx, MinecraftClient mc, Element element, List<Element> shown, int width, int height,
                     String label, String value) {
        int lw = mc.textRenderer.getWidth(bold(label)), vw = mc.textRenderer.getWidth(Ui.text(value));
        Element e = place(element, shown, width, height, lw + vw + 38, 18);
        int accent = 0xFF000000 | Palette.rgb(0);
        Ui.panel(ctx, e.x, e.y, e.w, e.h, 9, opacity());
        Ui.icon(ctx, label.equals("FPS") ? "bars" : "target", e.x + 7, e.y + 4, 10, accent);
        ctx.drawText(mc.textRenderer, bold(label), e.x + 21, e.y + 5, accent, false);
        ctx.drawText(mc.textRenderer, Ui.text(value), e.x + lw + 28, e.y + 5, TEXT, false);
    }

    private static void keys(DrawContext ctx, MinecraftClient mc, Element e) {
        key(ctx, mc, mc.options.forwardKey, "W", e.x + 22, e.y, 20);
        key(ctx, mc, mc.options.leftKey, "A", e.x, e.y + 22, 20);
        key(ctx, mc, mc.options.backKey, "S", e.x + 22, e.y + 22, 20);
        key(ctx, mc, mc.options.rightKey, "D", e.x + 44, e.y + 22, 20);
        if (Modules.KEYSTROKES.get("Пробел").index() == 0) key(ctx, mc, mc.options.jumpKey, "SPACE", e.x, e.y + 44, 64);
    }

    private static void armor(DrawContext ctx, MinecraftClient mc, List<Element> shown, int width, int height, boolean editing) {
        List<ItemStack> items = new ArrayList<>();
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND}) {
            ItemStack stack = mc.player.getEquippedStack(slot);
            if (!stack.isEmpty() && stack.isDamageable()) items.add(stack);
        }
        if (items.isEmpty() && !editing) return;
        Element e = place(ARMOR, shown, width, height, 56, Math.max(1, items.size()) * 18 + 4);
        Ui.panel(ctx, e.x, e.y, e.w, e.h, 6, opacity());
        if (items.isEmpty()) ctx.drawTextWithShadow(mc.textRenderer, "Броня", e.x + 8, e.y + 7, MUTED);
        int y = e.y + 3;
        for (ItemStack stack : items) {
            ctx.drawItem(stack, e.x + 4, y);
            int percent = (stack.getMaxDamage() - stack.getDamage()) * 100 / stack.getMaxDamage();
            ctx.drawTextWithShadow(mc.textRenderer, Modules.ARMOR.get("Показ").index() == 0 ? percent + "%"
                    : String.valueOf(stack.getMaxDamage() - stack.getDamage()), e.x + 24, y + 4,
                    percent > 50 ? 0xFF4DFF88 : percent > 20 ? 0xFFFFE14D : 0xFFFF4D4D);
            y += 18;
        }
    }

    private static void key(DrawContext ctx, MinecraftClient mc, KeyBinding k, String name, int x, int y, int w) {
        Ui.panel(ctx, x, y, w, 20, 5, opacity());
        float press = Anim.to("key." + name, k.isPressed() ? 1 : 0, 0, 24);
        if (press > 0.02f) Ui.round(ctx, x, y, w, 20, 5, Palette.argb(0, (int) (220 * press)));
        ctx.drawCenteredTextWithShadow(mc.textRenderer, name, x + w / 2, y + 6, TEXT);
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("mihuilvisuals-hud.json");
    }

    static void load() {
        try {
            if (!Files.exists(file())) return;
            JsonObject root = JsonParser.parseString(Files.readString(file())).getAsJsonObject();
            for (Element e : ELEMENTS) {
                if (!root.has(e.id)) continue;
                JsonArray a = root.getAsJsonArray(e.id);
                e.fx = Math.max(0, Math.min(1, a.get(0).getAsDouble()));
                e.fy = Math.max(0, Math.min(1, a.get(1).getAsDouble()));
            }
        } catch (Exception e) {
            MihuilVisuals.LOG.warn("Не удалось прочитать позиции HUD", e);
        }
    }

    static void save() {
        JsonObject root = new JsonObject();
        for (Element e : ELEMENTS) {
            JsonArray a = new JsonArray();
            a.add(e.fx);
            a.add(e.fy);
            root.add(e.id, a);
        }
        try {
            Files.writeString(file(), root.toString());
        } catch (Exception e) {
            MihuilVisuals.LOG.warn("Не удалось сохранить позиции HUD", e);
        }
    }
}
