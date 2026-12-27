package mihuil.visuals;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.util.ScreenshotRecorder;

final class Shots {
    private static int t;

    static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(c -> {
            if (c.getOverlay() != null || c.currentScreen == null) return;
            t++;
            if (t == 20) c.setScreen(new MultiplayerScreen(new TitleScreen()));
            if (t == 80) ScreenshotRecorder.saveScreenshot(c.runDirectory, "servers.png", c.getFramebuffer(), x -> {});
            if (t == 100) c.setScreen(MenuScreen.nickPage(c.currentScreen));
            if (t == 160) ScreenshotRecorder.saveScreenshot(c.runDirectory, "servernick.png", c.getFramebuffer(), x -> {});
            if (t == 180) c.scheduleStop();
        });
    }
}
