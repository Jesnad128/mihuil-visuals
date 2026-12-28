package mihuil.visuals;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPresets;

final class Shots {
    private static int ready, inWorld;
    private static boolean started;

    static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.getOverlay() != null) return;
            if (!started) {
                if (++ready < 30) return;
                started = true;
                load();
                mc.createIntegratedServerLoader().createAndStart("t", MinecraftServer.DEMO_LEVEL_INFO,
                        GeneratorOptions.DEMO_OPTIONS, WorldPresets::createDemoOptions, new MainMenu());
                return;
            }
            if (mc.world == null || mc.player == null) return;
            try {
                step(mc, ++inWorld);
            } catch (Throwable t) {
                MihuilVisuals.LOG.error("shots failed at " + inWorld, t);
                mc.scheduleStop();
            }
        });
    }

    /** Миксины применяются при загрузке класса: грузим все цели сразу. */
    private static void load() {
        for (Class<?> c : new Class<?>[]{net.minecraft.client.gui.screen.ingame.HandledScreen.class,
                net.minecraft.client.gui.screen.GameMenuScreen.class, net.minecraft.client.network.ClientPlayerEntity.class,
                net.minecraft.client.network.ClientPlayerInteractionManager.class, net.minecraft.client.network.ClientPlayNetworkHandler.class,
                net.minecraft.client.gui.hud.InGameOverlayRenderer.class, net.minecraft.client.render.Camera.class}) {
            try {
                Class.forName(c.getName());
            } catch (ClassNotFoundException e) {
                throw new IllegalStateException(e);
            }
        }
        net.minecraft.client.render.entity.LivingEntityRenderer.class.getName();
    }

    private static void step(MinecraftClient mc, int t) throws Exception {
        if (t == 2) {
            mc.options.pauseOnLostFocus = false;
            mc.getTutorialManager().setStep(net.minecraft.client.tutorial.TutorialStep.NONE);
        }
        if (t == 30) {
            Modules.CAPE.on = true;
            Modules.CAPE.get("Картинка").file = "test.png";
            Modules.HIT_SOUND.on = true;
            Modules.HIT_SOUND.get("Свой файл").file = "hit.wav";
            Modules.KILL_SOUND.get("Свой файл").file = "kill.ogg";
            Modules.MAIN_MENU.get("Фон").file = "bg.jpg";
            MihuilVisuals.LOG.info("shots wav {}", Media.play(Modules.HIT_SOUND.get("Свой файл"), 1f, 1f));
            MihuilVisuals.LOG.info("shots ogg {} alerror {}", Media.play(Modules.KILL_SOUND.get("Свой файл"), 1f, 1f),
                    org.lwjgl.openal.AL10.alGetError());
            set("news", java.util.List.of(new Online.News("Мы открылись", "Mihuil Visuals уже доступен на сайте. Заходите и регистрируйтесь!"),
                    new Online.News("Обновление 1.8", "Свои плащи и звуки, секундомер и статистика.")));
            set("update", "1.9.0");
            mc.setScreen(new MainMenu());
        }
        if (t == 80) shot(mc, "1_mainmenu.png");
        if (t == 82) {
            mc.setScreen(new MenuScreen());
            page("CONFIGS");
        }
        if (t == 110) shot(mc, "2_configs.png");
        if (t == 112) {
            page("UTILITY");
            var f = MenuScreen.class.getDeclaredField("open");
            f.setAccessible(true);
            f.set(mc.currentScreen, Modules.KILL_SOUND);
        }
        if (t == 140) shot(mc, "3_sound_settings.png");
        if (t == 142) {
            Share.copy();
            Modules.CAPE.get("Картинка").file = "";
            Share.paste();
            MihuilVisuals.LOG.info("shots share restored [{}]", Modules.CAPE.get("Картинка").file);
            Modules.SESSION.on = true;
            Modules.STOPWATCH.on = true;
            mc.setScreen(null);
            mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        }
        if (t == 220) shot(mc, "4_cape.png");
        if (t == 222) {
            mc.options.setPerspective(Perspective.FIRST_PERSON);
            var stack = new net.minecraft.item.ItemStack(net.minecraft.item.Items.DIAMOND_HELMET);
            stack.setDamage(stack.getMaxDamage() - 5);
            mc.player.equipStack(net.minecraft.entity.EquipmentSlot.HEAD, stack);
        }
        if (t == 245) shot(mc, "5_hud.png");
        if (t == 247) mc.setScreen(new HudEditor());
        if (t == 270) shot(mc, "6_editor.png");
        if (t == 280) mc.scheduleStop();
    }

    private static void set(String name, Object value) throws Exception {
        var f = Online.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(null, value);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void page(String name) throws Exception {
        var f = MenuScreen.class.getDeclaredField("page");
        f.setAccessible(true);
        f.set(null, Enum.valueOf((Class<Enum>) f.getType(), name));
    }

    private static void shot(MinecraftClient mc, String name) {
        ScreenshotRecorder.saveScreenshot(mc.runDirectory, name, mc.getFramebuffer(), x -> {});
    }
}
