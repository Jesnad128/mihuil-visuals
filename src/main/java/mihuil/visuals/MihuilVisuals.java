package mihuil.visuals;

import mihuil.visuals.mixin.GameRendererAccessor;
import mihuil.visuals.mixin.OverlayTextureAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MihuilVisuals implements ClientModInitializer {
    static final Logger LOG = LoggerFactory.getLogger("mihuilvisuals");
    private int overlayColor = 0xB2FF0000; // стандартный красный

    @Override
    public void onInitializeClient() {
        for (Module m : new Module[]{Modules.WATERMARK, Modules.COORDS, Modules.KEYSTROKES, Modules.MAIN_MENU, Modules.NOTIFY,
                Modules.GUI_SOUNDS, Modules.LOADING, Modules.FRIENDS, Modules.NEAR}) m.on = true;
        Config.load(0);
        Hud.load();
        Waypoints.load();
        Nick.load();
        Features.register();
        Shots.register();
        Extras.register();
        Media.init();
        Online.check();
        // кнопка смены ника на экране «Сетевая игра»
        net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen) {
                net.fabricmc.fabric.api.client.screen.v1.Screens.getButtons(screen).add(net.minecraft.client.gui.widget.ButtonWidget
                        .builder(net.minecraft.text.Text.literal("Сменить ник"),
                                b -> client.setScreen(MenuScreen.nickPage(screen)))
                        .dimensions(w - 106, 6, 100, 20).build());
            }
        });
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mihuilvisuals.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.mihuilvisuals"));
        KeyBinding friend = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mihuilvisuals.friend", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "category.mihuilvisuals"));
        Friends.load();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (friend.wasPressed()) Friends.toggle(client);
            // вместо стандартного главного меню показываем своё
            if (client.getOverlay() == null && client.currentScreen instanceof net.minecraft.client.gui.screen.TitleScreen
                    && !client.isDemo() && Modules.MAIN_MENU.on) {
                client.setScreen(new MainMenu());
            }
            while (menu.wasPressed()) client.setScreen(new MenuScreen());
            Effects.tick(client);
            Features.tick(client);
            Extras.tick(client);
            hitColor(client);
        });
        HudRenderCallback.EVENT.register((ctx, tick) -> {
            Features.overlay(ctx);
            Hud.render(ctx);
            Notify.render(ctx);
        });
        WorldRenderEvents.AFTER_ENTITIES.register(WorldDraw::render);
        WorldRenderEvents.BLOCK_OUTLINE.register((ctx, outline) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!Modules.BLOCK.on || mc.world == null) return true;
            WorldDraw.block(ctx, outline.blockPos(), outline.blockState().getOutlineShape(mc.world, outline.blockPos()));
            return false;
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!world.isClient) return ActionResult.PASS;
            if (Effects.isFake(entity)) return ActionResult.FAIL; // удар по манекену не уходит на сервер
            Effects.attack(entity);
            return ActionResult.PASS;
        });
    }

    /** Перекрашивает вспышку урона (верхняя половина служебной текстуры). */
    private void hitColor(MinecraftClient client) {
        int color = Modules.HIT_COLOR.on
                ? Palette.argb(Modules.HIT_COLOR.get("Цвет").index(), (int) (255 * (1 - Modules.HIT_COLOR.num("Яркость"))))
                : 0xB2FF0000;
        if (color == overlayColor || client.gameRenderer == null) return;
        var overlay = ((GameRendererAccessor) client.gameRenderer).mihuil$overlay();
        NativeImageBackedTexture texture = ((OverlayTextureAccessor) overlay).mihuil$texture();
        var image = texture.getImage();
        if (image == null) return;
        for (int y = 0; y < 8; y++) for (int x = 0; x < 16; x++) image.setColorArgb(x, y, color);
        texture.upload();
        overlayColor = color;
    }
}
