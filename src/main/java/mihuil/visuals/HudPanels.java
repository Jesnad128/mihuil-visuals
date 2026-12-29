package mihuil.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Зелья, перезарядки, цель, инвентарь и бинды на HUD. */
final class HudPanels {
    private static final int TEXT = 0xFFEEF0FF, MUTED = 0xFF9A9DAE;

    static void draw(DrawContext ctx, MinecraftClient mc, List<Hud.Element> shown, int width, int height,
                     boolean editing, double opacity) {
        if (Modules.POTIONS.on) potions(ctx, mc, shown, width, height, editing, opacity);
        if (Modules.COOLDOWNS.on) cooldowns(ctx, mc, shown, width, height, editing, opacity);
        if (Modules.TARGET_HUD.on) target(ctx, mc, shown, width, height, editing, opacity);
        if (Modules.INVENTORY_HUD.on) inventory(ctx, mc, shown, width, height, opacity);
        if (Modules.KEYBINDS.on) binds(ctx, mc, shown, width, height, editing, opacity);
        if (Modules.STOPWATCH.on) {
            boolean timer = Modules.STOPWATCH.get("Режим").index() == 1;
            list(ctx, mc, Hud.STOPWATCH, shown, width, height, null,
                    List.of(new Row(timer ? "Таймер" : "Секундомер", Extras.clock())), opacity);
        }
        if (Modules.SESSION.on) {
            List<Row> rows = new ArrayList<>();
            rows.add(new Row("В игре", Extras.playTime()));
            rows.add(new Row("Смерти", String.valueOf(Extras.deaths)));
            rows.add(new Row("Путь", Math.round(Extras.distance) + " бл."));
            if (Modules.SESSION.get("Убийства").index() == 0) rows.add(new Row("Убийства", String.valueOf(Extras.kills)));
            list(ctx, mc, Hud.SESSION, shown, width, height, "Сессия", rows, opacity);
        }
    }

    private record Row(String left, String right) {}

    private static void list(DrawContext ctx, MinecraftClient mc, Hud.Element element, List<Hud.Element> shown,
                             int width, int height, String title, List<Row> rows, double opacity) {
        boolean head = title != null;
        int w = 90;
        for (Row r : rows) w = Math.max(w, mc.textRenderer.getWidth(Ui.text(r.left())) + mc.textRenderer.getWidth(Ui.text(r.right())) + 24);
        Hud.Element e = Hud.place(element, shown, width, height, w, (head ? 18 : 8) + rows.size() * 12);
        Ui.panel(ctx, e.x, e.y, e.w, e.h, 7, opacity);
        if (head) ctx.drawText(mc.textRenderer, Ui.bold(title), e.x + 8, e.y + 5, 0xFF000000 | Palette.rgb(0), false);
        int y = e.y + (head ? 17 : 5);
        for (Row r : rows) {
            ctx.drawText(mc.textRenderer, Ui.text(r.left()), e.x + 8, y, TEXT, false);
            ctx.drawText(mc.textRenderer, Ui.text(r.right()), e.x + e.w - 8 - mc.textRenderer.getWidth(Ui.text(r.right())), y, MUTED, false);
            y += 12;
        }
    }

    private static void potions(DrawContext ctx, MinecraftClient mc, List<Hud.Element> shown, int width, int height,
                                boolean editing, double opacity) {
        List<Row> rows = new ArrayList<>();
        for (StatusEffectInstance effect : mc.player.getStatusEffects()) {
            if (!effect.shouldShowIcon()) continue;
            String name = effect.getEffectType().value().getName().getString();
            if (effect.getAmplifier() > 0) name += " " + (effect.getAmplifier() + 1);
            int seconds = effect.getDuration() / 20;
            rows.add(new Row(name, effect.isInfinite() ? "∞" : String.format("%d:%02d", seconds / 60, seconds % 60)));
        }
        if (!rows.isEmpty() || editing) list(ctx, mc, Hud.POTIONS, shown, width, height, Modules.POTIONS.get("Заголовок").index() == 0 ? "Potions" : null, rows, opacity);
    }

    private static void cooldowns(DrawContext ctx, MinecraftClient mc, List<Hud.Element> shown, int width, int height,
                                  boolean editing, double opacity) {
        List<Row> rows = new ArrayList<>();
        var manager = mc.player.getItemCooldownManager();
        java.util.Set<Object> seen = new java.util.HashSet<>();
        for (ItemStack stack : mc.player.getInventory().main) {
            if (stack.isEmpty() || !manager.isCoolingDown(stack) || !seen.add(stack.getItem())) continue;
            rows.add(new Row(stack.getName().getString(), Math.round(manager.getCooldownProgress(stack, 0) * 100) + "%"));
        }
        if (!rows.isEmpty() || editing) list(ctx, mc, Hud.COOLDOWNS, shown, width, height, Modules.COOLDOWNS.get("Заголовок").index() == 0 ? "Cooldowns" : null, rows, opacity);
    }

    private static void target(DrawContext ctx, MinecraftClient mc, List<Hud.Element> shown, int width, int height,
                               boolean editing, double opacity) {
        // только тот, на кого смотрят или кого только что ударили
        LivingEntity t = mc.targetedEntity instanceof LivingEntity l ? l : Effects.target;
        if (editing && t == null) t = mc.player;
        if (t == null || t.isInvisible() || Effects.isFake(t) && !editing) return;
        Hud.Element e = Hud.place(Hud.TARGET, shown, width, height, 130, 36);
        Ui.panel(ctx, e.x, e.y, e.w, e.h, 8, opacity);
        ctx.drawText(mc.textRenderer, Ui.bold(t.getName().getString()), e.x + 8, e.y + 6, TEXT, false);
        float health = t.getHealth(), max = Math.max(1, t.getMaxHealth());
        String hp = String.format("%.1f HP", health);
        ctx.drawText(mc.textRenderer, Ui.text(hp), e.x + 8, e.y + 17, MUTED, false);
        Ui.round(ctx, e.x + 8, e.y + 28, 114, 4, 2, 0xFF2A2538);
        int bar = Math.round(Anim.to("target.health", 114 * Math.min(1, health / max)));
        if (bar > 1) Ui.round(ctx, e.x + 8, e.y + 28, bar, 4, 2, Modules.TARGET_HUD.color());
    }

    private static void inventory(DrawContext ctx, MinecraftClient mc, List<Hud.Element> shown, int width, int height, double opacity) {
        Hud.Element e = Hud.place(Hud.INVENTORY, shown, width, height, 9 * 18 + 6, 3 * 18 + 6);
        if (Modules.INVENTORY_HUD.get("Фон").index() == 0) Ui.panel(ctx, e.x, e.y, e.w, e.h, 7, opacity);
        for (int i = 9; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().main.get(i);
            int x = e.x + 4 + (i - 9) % 9 * 18, y = e.y + 4 + (i - 9) / 9 * 18;
            ctx.drawItem(stack, x, y);
            ctx.drawStackOverlay(mc.textRenderer, stack, x, y);
        }
    }

    private static void binds(DrawContext ctx, MinecraftClient mc, List<Hud.Element> shown, int width, int height,
                              boolean editing, double opacity) {
        List<Row> rows = new ArrayList<>();
        for (Module m : Modules.ALL) {
            if (m.key != 0 && (m.on || Modules.KEYBINDS.get("Только включённые").index() == 1)) rows.add(new Row(m.en, MenuScreen.keyName(m.key) + (m.on ? " ●" : "")));
        }
        if (!rows.isEmpty() || editing) list(ctx, mc, Hud.BINDS, shown, width, height, "KeyBinds", rows, opacity);
    }
}
