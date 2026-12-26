package mihuil.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

final class Hud {
    private static final int BG = 0xA0101224, TEXT = 0xFFEEF0FF;

    static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        int width = ctx.getScaledWindowWidth(), height = ctx.getScaledWindowHeight();
        int accent = Palette.argb(0, 255);
        if (Modules.BAD_TRIP.on) {
            float hue = (float) (System.currentTimeMillis() / 4000.0 * Modules.BAD_TRIP.num("Скорость") % 1);
            int rgb = java.awt.Color.HSBtoRGB(hue, 0.8f, 1f) & 0xFFFFFF;
            ctx.fill(0, 0, width, height, (int) (Modules.BAD_TRIP.num("Сила") * 255) << 24 | rgb);
        }
        if (mc.getDebugHud().shouldShowDebugHud()) return;
        int y = 6;
        if (Modules.WATERMARK.on) y = label(ctx, mc, "MIHUIL VISUALS", y, accent);
        if (Modules.INFO.on) {
            y = label(ctx, mc, "FPS " + mc.getCurrentFps(), y, TEXT);
            label(ctx, mc, String.format("XYZ %d %d %d", mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ()), y, TEXT);
        }
        if (Modules.ISLAND.on) {
            String text = mc.player.getName().getString() + "  •  " + mc.getCurrentFps() + " FPS  •  " + java.time.LocalTime.now().withNano(0).withSecond(0);
            int w = mc.textRenderer.getWidth(text) + 24, x = (width - w) / 2;
            ctx.fill(x + 3, 4, x + w - 3, 22, 0xE0050508);
            ctx.fill(x, 7, x + 3, 19, 0xE0050508);
            ctx.fill(x + w - 3, 7, x + w, 19, 0xE0050508);
            ctx.drawCenteredTextWithShadow(mc.textRenderer, text, width / 2, 9, TEXT);
        }
        if (Modules.KEYS.on) {
            int x = 6, top = height - 80;
            key(ctx, mc, mc.options.forwardKey, "W", x + 22, top, 20);
            key(ctx, mc, mc.options.leftKey, "A", x, top + 22, 20);
            key(ctx, mc, mc.options.backKey, "S", x + 22, top + 22, 20);
            key(ctx, mc, mc.options.rightKey, "D", x + 44, top + 22, 20);
            key(ctx, mc, mc.options.jumpKey, "SPACE", x, top + 44, 64);
        }
        if (Modules.ARMOR.on) {
            int row = 0;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND}) {
                ItemStack stack = mc.player.getEquippedStack(slot);
                if (stack.isEmpty() || !stack.isDamageable()) continue;
                int x = width - 64, iy = height - 110 + row++ * 18;
                ctx.drawItem(stack, x, iy);
                int left = stack.getMaxDamage() - stack.getDamage(), percent = left * 100 / stack.getMaxDamage();
                ctx.drawTextWithShadow(mc.textRenderer, percent + "%", x + 20, iy + 4,
                        percent > 50 ? 0xFF4DFF88 : percent > 20 ? 0xFFFFE14D : 0xFFFF4D4D);
            }
        }
    }

    private static int label(DrawContext ctx, MinecraftClient mc, String text, int y, int color) {
        int w = mc.textRenderer.getWidth(text);
        ctx.fill(6, y, 16 + w, y + 15, BG);
        ctx.fill(6, y, 8, y + 15, Palette.argb(0, 255));
        ctx.drawTextWithShadow(mc.textRenderer, text, 12, y + 4, color);
        return y + 18;
    }

    private static void key(DrawContext ctx, MinecraftClient mc, KeyBinding k, String name, int x, int y, int w) {
        ctx.fill(x, y, x + w, y + 20, k.isPressed() ? Palette.argb(0, 220) : BG);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, name, x + w / 2, y + 6, TEXT);
    }
}
