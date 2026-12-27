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
        if (t == 30) mc.setScreen(new MenuScreen());
        if (t == 70) shot(mc, "menu_render.png");
        if (t == 72) page("THEMES");
        if (t == 110) shot(mc, "themes_purple.png");
        if (t == 112) Modules.THEME.get("Цвет").set(6);
        if (t == 150) shot(mc, "themes_green.png");
        if (t == 152) {
            Modules.THEME.get("Цвет").set(11);
            page("UTILITY");
        }
        if (t == 190) shot(mc, "utility_black.png");
        if (t == 192) {
            Modules.THEME.get("Цвет").set(3);
            mc.setScreen(MenuScreen.nickPage());
            Nick.set("Legend_Mihuil");
            Modules.NAME.on = true;
        }
        if (t == 230) shot(mc, "nick_red.png");
        if (t == 232) {
            page("INTERFACE");
            var f = MenuScreen.class.getDeclaredField("open");
            f.setAccessible(true);
            f.set(mc.currentScreen, Modules.COORDS);
        }
        if (t == 270) shot(mc, "settings.png");
        if (t == 272) {
            Modules.THEME.get("Цвет").set(8);
            mc.setScreen(new MainMenu());
        }
        if (t == 320) shot(mc, "mainmenu_blue.png");
        if (t == 322) {
            mc.setScreen(null);
            Modules.ISLAND.on = true;
            mc.options.setPerspective(Perspective.THIRD_PERSON_FRONT);
        }
        if (t == 370) shot(mc, "game_blue.png");
        if (t == 380) mc.scheduleStop();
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
