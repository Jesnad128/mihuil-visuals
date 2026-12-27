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
            var server = mc.getServer();
            server.execute(() -> {
                for (String c : new String[]{"time set 18000", "weather clear", "gamemode survival @a",
                        "fill -52 119 48 -40 119 72 stone", "tp @a -46 120 54 0 0", "give @a diamond_sword[damage=1000]",
                        "give @a totem_of_undying", "give @a golden_apple 8", "give @a ender_pearl 4", "item replace entity @a armor.head with diamond_helmet",
                        "effect give @a speed 600 1", "summon zombie -46 120 58 {NoAI:1b,Silent:1b}"}) {
                    server.getCommandManager().executeWithPrefix(server.getCommandSource(), c);
                }
            });
            for (Module m : new Module[]{Modules.ARMOR, Modules.POTIONS, Modules.INVENTORY_HUD, Modules.KEYBINDS, Modules.TARGET_HUD,
                    Modules.CROSSHAIR, Modules.SKY_SHADER, Modules.JUMP_CIRCLE, Modules.ATMOSPHERE, Modules.HIGHLIGHTER, Modules.SWING}) m.on = true;
            Modules.ZOOM.key = 90;
        }
        if (t == 40) {
            Waypoints.add();
            mc.getServer().execute(() -> mc.getServer().getCommandManager().executeWithPrefix(mc.getServer().getCommandSource(), "tp @a -46 120 53 0 5"));
        }
        if (t == 60) mc.player.swingHand(net.minecraft.util.Hand.MAIN_HAND);
        if (t == 62) shot(mc, "swing.png");
        if (t == 110) Notify.show("FullBright — включено");
        if (t == 125) shot(mc, "world.png");
        if (t == 127) mc.player.setPitch(-55);
        if (t == 136) shot(mc, "sky.png");
        if (t == 140) mc.setScreen(new MenuScreen());
        if (t == 180) shot(mc, "menu_render.png");
        if (t == 182) page("INTERFACE");
        if (t == 220) shot(mc, "menu_interface.png");
        if (t == 222) page("UTILITY");
        if (t == 260) shot(mc, "menu_utility.png");
        if (t == 262) page("THEMES");
        if (t == 300) shot(mc, "menu_themes.png");
        if (t == 302) {
            page("RENDER");
            var f = MenuScreen.class.getDeclaredField("open");
            f.setAccessible(true);
            f.set(mc.currentScreen, Modules.CROSSHAIR);
        }
        if (t == 340) shot(mc, "settings.png");
        if (t == 342) mc.setScreen(new InventoryScreen(mc.player));
        if (t == 380) shot(mc, "inventory.png");
        if (t == 382) {
            mc.setScreen(null);
            mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
            mc.player.setPitch(15);
            for (Module m : new Module[]{Modules.CHINA_HAT, Modules.NIMB, Modules.CAPE, Modules.SELF_TAG, Modules.FAKE, Modules.WET_FLOOR}) m.on = true;
        }
        if (t == 420) shot(mc, "third.png");
        if (t == 422) mc.setScreen(new HudEditor());
        if (t == 450) shot(mc, "editor.png");
        if (t == 460) mc.scheduleStop();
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
