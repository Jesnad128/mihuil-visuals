package mihuil.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.MathHelper;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.gui.DrawContext;

/** То, что миксинам нужно знать о настройках. */
public final class Hooks {
    public static float stretch() {
        return Modules.ASPECT.on ? (float) Modules.ASPECT.num("Растяжение") : 1;
    }

    public static boolean hands() { return Modules.HANDS.on; }
    public static float hand(String axis) { return (float) Modules.HANDS.num(axis); }

    public static boolean fog() { return Modules.FOG.on; }
    public static float fogStart() { return (float) Modules.FOG.num("Начало"); }
    public static float fogEnd() { return (float) Modules.FOG.num("Конец"); }
    public static int fogColor() { return Modules.FOG.color(); }

    public static boolean sky() { return Modules.SKY.on; }
    public static int skyColor() { return Modules.SKY.color(); }

    public static String protect(String text) {
        if (!Modules.NAME.on || text == null) return text;
        String me = MinecraftClient.getInstance().getSession().getUsername();
        if (me.length() < 3 || !text.contains(me)) return text;
        return text.replace(me, Nick.custom().isEmpty() ? Modules.NAME.get("Замена").display() : Nick.custom());
    }

    public static boolean crystals() { return Modules.CRYSTALS.on; }
    public static float crystalSize() { return (float) Modules.CRYSTALS.num("Размер"); }
    public static float crystalSpin() { return (float) Modules.CRYSTALS.num("Вращение"); }
    public static int crystalColor() { return Modules.CRYSTAL_COLOR.on ? Modules.CRYSTAL_COLOR.color() : -1; }

    public static boolean itemPhysics() { return Modules.PHYSICS.on; }

    public static boolean loading() { return Modules.LOADING.on; }
    public static int loadingColor() { return Modules.LOADING.color(); }

    private static boolean on(Module m, String setting) {
        return m.on && m.get(setting).index() == 0;
    }

    public static float fov() { return Features.fov(); }
    public static boolean noFire() { return on(Modules.NO_RENDER, "Огонь"); }
    public static boolean noPortal() { return on(Modules.NO_RENDER, "Портал"); }
    public static boolean noVignette() { return on(Modules.NO_RENDER, "Виньетка"); }
    public static boolean noShake() { return on(Modules.NO_RENDER, "Тряска от урона"); }
    public static boolean noTotemPop() { return on(Modules.NO_RENDER, "Анимация тотема"); }

    /** Рисует свой прицел. false — оставить обычный. */
    public static boolean crosshair(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Modules.CROSSHAIR.on || mc.player == null || !mc.options.getPerspective().isFirstPerson()
                || mc.player.isSpectator()) return false;
        Module m = Modules.CROSSHAIR;
        int cx = ctx.getScaledWindowWidth() / 2, cy = ctx.getScaledWindowHeight() / 2;
        int length = (int) m.num("Длина"), gap = (int) m.num("Зазор"), width = (int) m.num("Толщина"), half = width / 2;
        int color = on(m, "Подсветка цели") && mc.targetedEntity instanceof LivingEntity ? 0xFFFF4D6A : m.color();
        ctx.fill(cx - half, cy - gap - length, cx - half + width, cy - gap, color);
        ctx.fill(cx - half, cy + gap + 1, cx - half + width, cy + gap + 1 + length, color);
        ctx.fill(cx - gap - length, cy - half, cx - gap, cy - half + width, color);
        ctx.fill(cx + gap + 1, cy - half, cx + gap + 1 + length, cy - half + width, color);
        if (on(m, "Точка")) ctx.fill(cx, cy, cx + 1, cy + 1, color);
        return true;
    }

    /** Свой взмах рукой. side: 1 правая, -1 левая. */
    public static boolean swing(MatrixStack matrices, int side, float progress) {
        if (!Modules.SWING.on) return false;
        float power = (float) Modules.SWING.num("Сила");
        float wave = MathHelper.sin(MathHelper.sqrt(progress) * MathHelper.PI);
        switch (Modules.SWING.get("Стиль").index()) {
            case 0 -> {
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * wave * -25 * power));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(wave * -55 * power));
            }
            case 1 -> matrices.translate(side * -0.1f * wave * power, 0, -0.45f * wave * power);
            default -> matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(progress * -360));
        }
        return true;
    }

    /** Длительность взмаха у своего игрока, 0 — как в игре. */
    public static int swingTicks(Object entity) {
        return Modules.SWING.on && entity == MinecraftClient.getInstance().player ? (int) Modules.SWING.num("Длительность") : 0;
    }

    public static boolean selfTag(Object entity) {
        MinecraftClient mc = MinecraftClient.getInstance();
        return Modules.SELF_TAG.on && entity == mc.player && !mc.options.getPerspective().isFirstPerson() && !mc.options.hudHidden;
    }

    /** Свободный обзор: мышь крутит камеру, а не игрока. */
    public static boolean look(Object entity, double dx, double dy) {
        if (!Features.looking || entity != MinecraftClient.getInstance().player) return false;
        Features.lookYaw += (float) dx * 0.15f;
        Features.lookPitch = MathHelper.clamp(Features.lookPitch + (float) dy * 0.15f, -90, 90);
        return true;
    }

    public static boolean looking() { return Features.looking; }
    public static float lookYaw() { return Features.lookYaw; }
    public static float lookPitch() { return Features.lookPitch; }
    public static float lookDistance() { return (float) Modules.FREE_LOOK.num("Дистанция"); }

    private static Perspective lastView;
    private static long viewSince;

    /** Плавный отъезд камеры после нажатия F5. */
    public static float cameraDistance(float distance) {
        Perspective view = MinecraftClient.getInstance().options.getPerspective();
        if (view != lastView) {
            lastView = view;
            viewSince = System.currentTimeMillis();
        }
        if (!on(Modules.ANIMATIONS, "Плавный F5")) return distance;
        float t = Math.min(1, (System.currentTimeMillis() - viewSince) / 220f);
        return distance * (1 - (1 - t) * (1 - t) * (1 - t));
    }

    /** На сколько пикселей окно инвентаря ещё не доехало. */
    public static float slide(long openedAt) {
        if (!on(Modules.ANIMATIONS, "Инвентарь")) return 0;
        float t = Math.min(1, (System.currentTimeMillis() - openedAt) / 160f);
        return 18 * (1 - t) * (1 - t);
    }

    public static boolean scroller() { return Modules.ITEM_SCROLLER.on; }

    public static void slot(DrawContext ctx, Slot slot) {
        if (!Modules.HIGHLIGHTER.on) return;
        ItemStack s = slot.getStack();
        int rgb = s.isOf(Items.TOTEM_OF_UNDYING) ? 0xFFD23C
                : s.isOf(Items.ENCHANTED_GOLDEN_APPLE) ? 0xFF5CE1
                : s.isOf(Items.GOLDEN_APPLE) ? 0xFFA53C
                : s.isOf(Items.ENDER_PEARL) ? 0x2FE0B0
                : s.isOf(Items.END_CRYSTAL) ? 0xB070FF
                : s.isOf(Items.POTION) || s.isOf(Items.SPLASH_POTION) ? 0x4F8BFF : -1;
        if (rgb >= 0) ctx.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, Ui.alpha(rgb, Modules.HIGHLIGHTER.num("Яркость")));
    }

    public static void hotbarCooldown(DrawContext ctx, int x, int y, ItemStack stack) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Modules.ITEM_COOLDOWNS.on || mc.player == null || stack.isEmpty()) return;
        float left = mc.player.getItemCooldownManager().getCooldownProgress(stack, 0);
        if (left <= 0) return;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, 0, 250);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, Ui.text(Math.round(left * 100) + "%"), x + 8, y + 4, cooldownColor());
        ctx.getMatrices().pop();
    }

    public static boolean slotLocked(int slot) {
        return Modules.LOCK_SLOT.on && slot >= 0 && slot < 9 && Modules.LOCK_SLOT.settings.get(slot).index() == 0;
    }

    /** true — инструмент почти сломан, копать им не даём. */
    public static boolean saveTool() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Modules.ITEM_SAVER.on || mc.player == null) return false;
        ItemStack s = mc.player.getMainHandStack();
        if (!s.isDamageable() || s.getMaxDamage() - s.getDamage() > Modules.ITEM_SAVER.num("Запас прочности")) return false;
        mc.player.sendMessage(net.minecraft.text.Text.literal("Инструмент почти сломан"), true);
        return true;
    }

    /** Команда, набранная в русской раскладке: переводим только её название. */
    public static String fixCommand(String command) {
        if (!Modules.COMMAND_FIX.on || command.isEmpty()) return command;
        String russian = "йцукенгшщзхъфывапролджэячсмитьбю", latin = "qwertyuiop[]asdfghjkl;'zxcvbnm,.";
        int end = command.indexOf(' ');
        String name = end < 0 ? command : command.substring(0, end);
        StringBuilder out = new StringBuilder();
        for (char c : name.toCharArray()) {
            int i = russian.indexOf(Character.toLowerCase(c));
            if (i < 0) return command; // не чисто русское слово: не трогаем
            out.append(latin.charAt(i));
        }
        if (Modules.COMMAND_FIX.get("Сообщать").index() == 0) Notify.show("Команда исправлена: /" + out);
        return out + (end < 0 ? "" : command.substring(end));
    }

    public static boolean zoomScroll(double amount) { return Features.scroll(amount); }
    public static float itemSize() { return (float) Modules.PHYSICS.num("Размер предметов"); }
    public static int scrollButton() { return Modules.ITEM_SCROLLER.get("Кнопка мыши").index(); }
    public static int cooldownColor() { return Modules.ITEM_COOLDOWNS.color(); }

    public static boolean holdLeave() { return Features.holdLeave(); }
    public static void status(LivingEntity entity, byte status) { Features.status(entity, status); }
}
