package mihuil.visuals;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.text.Text;

final class Shots {
    private static int loading, ready;

    static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.getOverlay() != null) {
                                return;
            }
            ready++;
            if (ready == 40) shot(mc, "title.png");
            if (ready == 50) {
                Modules.CHINA_HAT.on = Modules.CAPE.on = Modules.KILL.on = true;
                mc.setScreen(new MenuScreen());
            }
            if (ready == 90) shot(mc, "menu.png");
            if (ready == 92) mc.setScreen(new AccountScreen(new MainMenu()));
            if (ready == 98) shot(mc, "account.png");
            if (ready == 100) mc.setScreen(new Preview());
            if (ready == 130) shot(mc, "hud.png");
            if (ready == 150) mc.scheduleStop();
        });
    }

    private static void shot(MinecraftClient mc, String name) {
        ScreenshotRecorder.saveScreenshot(mc.runDirectory, name, mc.getFramebuffer(), t -> {});
    }

    static final class Preview extends Screen {
        Preview() {
            super(Text.literal("preview"));
        }

        @Override
        public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
            ctx.fill(0, 0, width, height, 0xFF20242C);
            java.util.List<Hud.Element> shown = new java.util.ArrayList<>();
            Hud.watermark(ctx, client, Hud.place(Hud.WATERMARK, shown, width, height, Hud.logoWidth(client), 22));
            Hud.stat(ctx, client, Hud.FPS, shown, width, height, "FPS", "120");
            Hud.stat(ctx, client, Hud.XYZ, shown, width, height, "XYZ", "23  64  0");
        }
    }
}
