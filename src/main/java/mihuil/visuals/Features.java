package mihuil.visuals;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Клавиши, тики и наложения новых функций. */
final class Features {
    private static KeyBinding zoomKey, lookKey, coordsKey;
    private static final Set<String> HELD = new HashSet<>();
    private static final Map<String, Integer> POPS = new HashMap<>();
    static float zoom = 1;
    static boolean looking;
    static float lookYaw, lookPitch;
    private static Perspective before;
    private static Arm originalArm;
    private static boolean sprinting;
    private static int deathTicks;
    private static long combatAt, leaveAt, coordsAt;

    static void register() {
        zoomKey = key("key.mihuilvisuals.zoom", GLFW.GLFW_KEY_C);
        lookKey = key("key.mihuilvisuals.freelook", GLFW.GLFW_KEY_LEFT_ALT);
        coordsKey = key("key.mihuilvisuals.coords", GLFW.GLFW_KEY_UNKNOWN);
    }

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(name, InputUtil.Type.KEYSYM, code, "category.mihuilvisuals"));
    }

    static void tick(MinecraftClient mc) {
        binds(mc);
        while (coordsKey.wasPressed()) {
            // одно сообщение в три секунды, чтобы сервер не счёл это спамом
            if (Modules.COORD_INVITE.on && mc.player != null && System.currentTimeMillis() - coordsAt > 3000) {
                coordsAt = System.currentTimeMillis();
                mc.player.networkHandler.sendChatMessage("Мои координаты: " + mc.player.getBlockX() + " "
                        + mc.player.getBlockY() + " " + mc.player.getBlockZ());
            }
        }
        hand(mc);
        if (mc.player == null) {
            looking = false;
            POPS.clear();
            return;
        }
        freeLook(mc);
        if (Modules.SPRINT.on && !mc.options.getSprintToggled().getValue() && mc.currentScreen == null) {
            if (mc.options.forwardKey.isPressed()) {
                mc.options.sprintKey.setPressed(true);
                sprinting = true;
            }
        }
        if (sprinting && (!Modules.SPRINT.on || !mc.options.forwardKey.isPressed())) {
            mc.options.sprintKey.setPressed(false);
            sprinting = false;
        }
        deathTicks = mc.currentScreen instanceof DeathScreen ? deathTicks + 1 : 0;
        if (Modules.RESPAWN.on && deathTicks == 25) {
            mc.player.requestRespawn();
            mc.setScreen(null);
        }
        if (mc.player.hurtTime > 0) combatAt = System.currentTimeMillis();
    }

    /** Клавиши, назначенные функциям в меню. */
    private static void binds(MinecraftClient mc) {
        for (Module m : Modules.ALL) {
            if (m.key == 0) continue;
            boolean down = InputUtil.isKeyPressed(mc.getWindow().getHandle(), m.key);
            if (!down) {
                HELD.remove(m.id);
            } else if (HELD.add(m.id) && mc.currentScreen == null) {
                m.on = !m.on;
                Config.save();
                Notify.show(m.en + (m.on ? " — включено" : " — выключено"));
            }
        }
    }

    private static void hand(MinecraftClient mc) {
        if (Modules.HAND_CHANGER.on && originalArm == null) {
            originalArm = mc.options.getMainArm().getValue();
            mc.options.getMainArm().setValue(originalArm.getOpposite());
            mc.options.sendClientSettings();
        } else if (!Modules.HAND_CHANGER.on && originalArm != null) {
            mc.options.getMainArm().setValue(originalArm);
            mc.options.sendClientSettings();
            originalArm = null;
        }
    }

    private static void freeLook(MinecraftClient mc) {
        boolean want = Modules.FREE_LOOK.on && lookKey.isPressed() && mc.currentScreen == null;
        if (want && !looking) {
            lookYaw = mc.player.getYaw();
            lookPitch = mc.player.getPitch();
            before = mc.options.getPerspective();
            mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
            looking = true;
        } else if (!want && looking) {
            mc.options.setPerspective(before);
            looking = false;
        }
    }

    /** Множитель угла обзора: меньше единицы приближает. */
    static float fov() {
        MinecraftClient mc = MinecraftClient.getInstance();
        float goal = Modules.ZOOM.on && zoomKey.isPressed() && mc.currentScreen == null
                ? (float) (1 / Modules.ZOOM.num("Приближение")) : 1;
        if (Modules.ZOOM.get("Плавно").index() == 0) zoom += (goal - zoom) * Math.min(1, mc.getRenderTickCounter().getLastFrameDuration() * 0.8f);
        else zoom = goal;
        return zoom;
    }

    static void overlay(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        if (Modules.CUSTOM_WORLD.on) {
            ctx.fill(0, 0, w, h, (int) (Modules.CUSTOM_WORLD.num("Сила") * 255) << 24 | Modules.CUSTOM_WORLD.color() & 0xFFFFFF);
        }
        if (Modules.MACE.on && mc.player.getMainHandStack().isOf(Items.MACE)) {
            float charge = mc.player.getAttackCooldownProgress(0);
            int x = w / 2 - 30, y = h / 2 + 14;
            Ui.round(ctx, x, y, 60, 4, 2, 0xC0201830);
            if (charge > 0.05f) Ui.round(ctx, x, y, (int) (60 * charge), 4, 2, Modules.MACE.color());
            if (mc.player.fallDistance > 1.5f) {
                String text = String.format("%.1f бл.", mc.player.fallDistance);
                ctx.drawCenteredTextWithShadow(mc.textRenderer, Ui.text(text), w / 2, y + 7, 0xFFFFFFFF);
            }
        }
    }

    static void combat() {
        combatAt = System.currentTimeMillis();
    }

    /** true — выход из мира надо отложить и переспросить. */
    static boolean holdLeave() {
        long now = System.currentTimeMillis();
        if (!Modules.PVP_SAFE.on || now - combatAt > Modules.PVP_SAFE.num("Секунды после боя") * 1000 || now - leaveAt < 5000) return false;
        leaveAt = now;
        Notify.show("Недавно был бой. Нажмите выход ещё раз");
        return true;
    }

    /** Счётчик тотемов: status 35 — тотем, 3 — смерть. */
    static void status(LivingEntity entity, byte status) {
        if (!(entity instanceof PlayerEntity p)) return;
        String name = p.getGameProfile().getName();
        if (status == 35) {
            int n = POPS.merge(name, 1, Integer::sum);
            if (Modules.TOTEM_TRACKER.on) Notify.show(name + ": тотем №" + n);
        } else if (status == 3) {
            POPS.remove(name);
        }
    }
}
