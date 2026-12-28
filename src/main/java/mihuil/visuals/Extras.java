package mihuil.visuals;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.EnumSet;
import java.util.Set;

/** Секундомер, статистика сессии, предупреждение о броне, скрытие HUD и весть об обновлении. */
final class Extras {
    static int deaths, kills;
    static double distance;

    private static KeyBinding startKey, resetKey, hideKey;
    private static long playedMs, lastTick, watchMs, watchFrom;
    private static boolean running, dead, told;
    private static Vec3d last;
    private static Object lastWorld;
    private static int ticks;
    private static final Set<EquipmentSlot> WARNED = EnumSet.noneOf(EquipmentSlot.class);

    static void register() {
        startKey = key("key.mihuilvisuals.stopwatch", GLFW.GLFW_KEY_LEFT_BRACKET);
        resetKey = key("key.mihuilvisuals.stopwatchreset", GLFW.GLFW_KEY_RIGHT_BRACKET);
        hideKey = key("key.mihuilvisuals.hidehud", GLFW.GLFW_KEY_H);
    }

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(name, InputUtil.Type.KEYSYM, code, "category.mihuilvisuals"));
    }

    static void tick(MinecraftClient mc) {
        long now = System.currentTimeMillis();
        while (hideKey.wasPressed()) mc.options.hudHidden = !mc.options.hudHidden;
        while (startKey.wasPressed()) {
            if (!Modules.STOPWATCH.on) continue;
            if (running) watchMs += now - watchFrom;
            else watchFrom = now;
            running = !running;
        }
        while (resetKey.wasPressed()) {
            running = false;
            watchMs = 0;
        }
        if (running && Modules.STOPWATCH.get("Режим").index() == 1 && elapsed() >= timerMs()) {
            running = false;
            watchMs = 0;
            Notify.show("Таймер: время вышло!");
            beep(mc, 1.6f);
        }
        if (mc.player == null) {
            lastTick = 0;
            last = null;
            return;
        }
        if (lastTick != 0) playedMs += Math.min(1000, now - lastTick);
        lastTick = now;

        boolean deathScreen = mc.currentScreen instanceof DeathScreen;
        if (deathScreen && !dead) deaths++;
        dead = deathScreen;

        // телепорты и смену мира в пройденный путь не считаем
        Vec3d pos = mc.player.getPos();
        if (last != null && lastWorld == mc.world && !dead && last.distanceTo(pos) < 10) distance += last.distanceTo(pos);
        last = pos;
        lastWorld = mc.world;

        if (Online.update() != null && !told) {
            told = true;
            Notify.show("Вышло обновление " + Online.update() + " — скачайте на сайте");
        }
        if (++ticks % 20 == 0) armor(mc);
    }

    private static void armor(MinecraftClient mc) {
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = mc.player.getEquippedStack(slot);
            boolean low = !stack.isEmpty() && stack.isDamageable()
                    && (stack.getMaxDamage() - stack.getDamage()) * 100.0 / stack.getMaxDamage() <= Modules.ARMOR_ALERT.num("Порог, %");
            if (!low) {
                WARNED.remove(slot);
            } else if (Modules.ARMOR_ALERT.on && WARNED.add(slot)) {
                Notify.show("Скоро сломается: " + stack.getName().getString());
                if (Modules.ARMOR_ALERT.get("Звук").index() == 0) beep(mc, 0.7f);
            }
        }
    }

    private static void beep(MinecraftClient mc, float pitch) {
        mc.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), pitch, 1f));
    }

    private static long elapsed() {
        return watchMs + (running ? System.currentTimeMillis() - watchFrom : 0);
    }

    private static long timerMs() {
        return Math.round(Modules.STOPWATCH.num("Минуты таймера")) * 60_000;
    }

    /** Показание секундомера или остаток таймера. */
    static String clock() {
        if (Modules.STOPWATCH.get("Режим").index() == 1) return time((Math.max(0, timerMs() - elapsed()) + 999) / 1000);
        long ms = elapsed();
        return time(ms / 1000) + "." + ms / 100 % 10;
    }

    static String playTime() {
        return time(playedMs / 1000);
    }

    private static String time(long seconds) {
        return seconds >= 3600 ? String.format("%d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60)
                : String.format("%02d:%02d", seconds / 60, seconds % 60);
    }
}
