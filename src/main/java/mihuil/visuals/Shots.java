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
        if (t == 30) mc.setScreen(new MainMenu());
        if (t == 60) shot(mc, "1_mainmenu.png");
        if (t == 62) {
            mc.setScreen(new MenuScreen());
            page("RENDER");
        }
        if (t == 90) shot(mc, "2_menu.png");
        if (t == 92) for (int i = 0; i < 3; i++) mc.currentScreen.mouseScrolled(0, 0, 0, -1);
        if (t == 93) shot(mc, "3_scrolling.png");
        if (t == 120) shot(mc, "4_scrolled.png");
        if (t == 122) {
            page("THEMES");
            var f = MenuScreen.class.getDeclaredField("open");
            f.setAccessible(true);
            f.set(mc.currentScreen, Modules.GLOBALS);
        }
        if (t == 150) shot(mc, "5_settings.png");
        if (t == 152) {
            mc.setScreen(null);
            Modules.KEYSTROKES.on = true;
            Modules.NOTIFY.on = true;
            mc.options.forwardKey.setPressed(true);
            Notify.show("Fly — включено");
            Notify.show("Zoom — включено");
        }
        if (t == 175) shot(mc, "6_hud.png");
        if (t == 185) mc.scheduleStop();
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
