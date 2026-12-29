package mihuil.visuals;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerWarningScreen;
import net.minecraft.client.gui.screen.option.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screen.option.LanguageOptionsScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.realms.gui.screen.RealmsMainScreen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Своё главное меню в стиле Mihuil Visuals. */
public class MainMenu extends Screen {
    private record Button(int x, int y, int w, int h, String label, String icon, boolean enabled, Runnable action) {}

    private final List<Button> buttons = new ArrayList<>();
    private float zoom = 1;
    private int vw, vh;

    MainMenu() {
        super(Text.literal("Mihuil Visuals"));
    }

    private void layout() {
        zoom = Math.min(width / 480f, height / 270f);
        vw = Math.round(width / zoom);
        vh = Math.round(height / zoom);
        int cx = vw / 2, y = vh / 2 - 23;
        boolean online = client.isMultiplayerEnabled();
        buttons.clear();
        buttons.add(new Button(cx - 80, y, 160, 18, "Одиночная игра", null, true, () -> client.setScreen(new SelectWorldScreen(this))));
        buttons.add(new Button(cx - 80, y + 21, 160, 18, "Сетевая игра", null, online, () -> client.setScreen(
                client.options.skipMultiplayerWarning ? new MultiplayerScreen(this) : new MultiplayerWarningScreen(this))));
        buttons.add(new Button(cx - 80, y + 42, 160, 18, "Minecraft Realms", null, online, () -> client.setScreen(new RealmsMainScreen(this))));
        buttons.add(new Button(cx - 104, y + 68, 18, 18, "", "globe", true,
                () -> client.setScreen(new LanguageOptionsScreen(this, client.options, client.getLanguageManager()))));
        buttons.add(new Button(cx - 82, y + 68, 80, 18, "Настройки...", null, true, () -> client.setScreen(new OptionsScreen(this, client.options))));
        buttons.add(new Button(cx + 2, y + 68, 80, 18, "Выйти из игры", null, true, () -> client.scheduleStop()));
        buttons.add(new Button(cx + 86, y + 68, 18, 18, "", "person", true,
                () -> client.setScreen(new AccessibilityOptionsScreen(this, client.options))));
        // аккаунт в правом верхнем углу
        int aw = textRenderer.getWidth(Ui.bold(client.getSession().getUsername())) + 34;
        buttons.add(new Button(vw - aw - 5, 5, aw, 20, "", null, true, () -> client.setScreen(new AccountScreen(this))));
        if (Online.update() != null) {
            buttons.add(new Button(cx - 80, y + 92, 160, 18, "Обновление " + Online.update(), null, true,
                    () -> net.minecraft.util.Util.getOperatingSystem().open(Online.SITE)));
        }
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Media.Picture own = Media.picture(Modules.MAIN_MENU.get("Фон"));
        if (own == null) {
            renderPanoramaBackground(ctx, delta);
            ctx.fillGradient(0, 0, width, height, Ui.alpha(Palette.shade(0.04), 0.75), Ui.alpha(Palette.shade(0.14), 0.88));
            return;
        }
        // картинка заполняет весь экран, лишнее обрезается
        float k = Math.max((float) width / own.width(), (float) height / own.height());
        int w = (int) Math.ceil(own.width() * k), h = (int) Math.ceil(own.height() * k);
        ctx.drawTexture(net.minecraft.client.render.RenderLayer::getGuiTextured, own.id(), (width - w) / 2, (height - h) / 2,
                0, 0, w, h, w, h);
        ctx.fill(0, 0, width, height, 0x50000000);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        layout();
        double mx = mouseX / zoom, my = mouseY / zoom;
        int accent = Palette.argb(0, 255), rgb = Palette.rgb(0);
        ctx.getMatrices().push();
        ctx.getMatrices().scale(zoom, zoom, 1);
        if (Modules.MAIN_MENU.get("Частицы").index() == 0) particles(ctx, rgb);

        int logoW = 210, logoH = logoW * 400 / 1024;
        Ui.image(ctx, "logo", (vw - logoW) / 2, vh / 2 - 27 - logoH, logoW, logoH, 0xFFFFFFFF);
        Ui.image(ctx, "logo_accent", (vw - logoW) / 2, vh / 2 - 27 - logoH, logoW, logoH, 0xFF000000 | Palette.rgb(0));

        for (Button b : buttons) {
            boolean hover = b.enabled && mx >= b.x && mx < b.x + b.w && my >= b.y && my < b.y + b.h;
            float h = Anim.to("main." + b.x + "." + b.y, hover ? 1 : 0, 0, 14);
            Ui.round(ctx, b.x, b.y, b.w, b.h, 5, Ui.mix(Ui.alpha(Palette.shade(0.05), 0.85), Ui.alpha(Palette.shade(0.55), 0.92), h));
            Ui.ring(ctx, b.x, b.y, b.w, b.h, 5, 0, 2, Ui.alpha(rgb, 0.55 + 0.45 * h));
            int color = b.enabled ? 0xFFF0EEF8 : 0xFF77738A;
            if (b.y == 5) { // кнопка аккаунта
                PlayerSkinDrawer.draw(ctx, client.getSkinProvider().getSkinTextures(client.getGameProfile()), b.x + 5, b.y + 4, 12);
                ctx.drawText(textRenderer, Ui.bold(client.getSession().getUsername()), b.x + 24, b.y + 6, color, false);
            } else if (b.icon != null) Ui.icon(ctx, b.icon, b.x + 4, b.y + 4, 10, color);
            else {
                Text label = Ui.big(b.label);
                ctx.drawText(textRenderer, label, b.x + (b.w - textRenderer.getWidth(label)) / 2, b.y + 5, color, false);
            }
            if (b.label.equals("Minecraft Realms")) Ui.icon(ctx, "crown", b.x + b.w - 18, b.y + 4, 10, accent);
        }

        if (Modules.MAIN_MENU.get("Новости").index() == 0) news(ctx, rgb);

        Text badge = Ui.bold("Mihuil Visuals");
        int bw = textRenderer.getWidth(badge) + 24;
        Ui.panel(ctx, 5, 5, bw, 18, 6, 0.9);
        ctx.drawText(textRenderer, badge, 11, 10, 0xFF000000 | Ui.mix(rgb, 0xFFFFFF, 0.35), false);
        Ui.icon(ctx, "heart", bw - 8, 9, 10, accent);

        Text game = Ui.big("Minecraft " + SharedConstants.getGameVersion().getName()).append(Ui.big(
                FabricLoader.getInstance().isModLoaded("fabricloader") ? " / Fabric" : "").withColor(Ui.mix(rgb, 0xFFFFFF, 0.3)));
        ctx.drawText(textRenderer, game, 6, vh - 14, 0xFFFFFFFF, false);
        Text credits = Ui.text("© Mojang AB. Распространение запрещено!");
        ctx.drawText(textRenderer, credits, vw - textRenderer.getWidth(credits) - 6, vh - 13, 0xFFE4E0F2, false);
        ctx.getMatrices().pop();
    }

    /** Новости с сайта слева под значком. */
    private void news(DrawContext ctx, int rgb) {
        List<Online.News> list = Online.news();
        int x = 5, y = 28, w = Math.min(128, vw / 2 - 112);
        if (list.isEmpty() || w < 80) return;
        List<net.minecraft.text.OrderedText> lines = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        for (Online.News n : list.subList(0, Math.min(3, list.size()))) {
            for (var line : textRenderer.wrapLines(Ui.bold(n.title()), w - 14)) {
                lines.add(line);
                colors.add(0xFF000000 | Ui.mix(rgb, 0xFFFFFF, 0.35));
            }
            var text = textRenderer.wrapLines(Ui.text(n.text()), w - 14);
            for (var line : text.subList(0, Math.min(5, text.size()))) {
                lines.add(line);
                colors.add(0xFFD8D4EA);
            }
            lines.add(net.minecraft.text.OrderedText.EMPTY);
            colors.add(0);
        }
        int shown = Math.min(lines.size() - 1, (vh - 70) / 10);
        if (shown <= 0) return;
        Ui.panel(ctx, x, y, w, shown * 10 + 22, 7, 0.85);
        ctx.drawText(textRenderer, Ui.bold("Новости"), x + 7, y + 6, 0xFFFFFFFF, false);
        for (int i = 0; i < shown; i++) ctx.drawText(textRenderer, lines.get(i), x + 7, y + 19 + i * 10, colors.get(i), false);
    }

    /** Медленно всплывающие фиолетовые квадратики. */
    private void particles(DrawContext ctx, int rgb) {
        double t = System.currentTimeMillis() / 1000.0;
        for (int i = 0; i < 34; i++) {
            double seed = i * 0.6180339887 % 1, other = i * 0.7548776662 % 1;
            int x = (int) (seed * vw + Math.sin(t * 0.4 + i) * 6);
            int y = (int) (vh - (t * (4 + other * 7) + other * vh) % vh);
            int size = 1 + i % 3;
            ctx.fill(x - 1, y - 1, x + size + 1, y + size + 1, Ui.alpha(rgb, 0.18));
            ctx.fill(x, y, x + size, y + size, Ui.alpha(rgb, 0.85));
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        layout();
        double mx = mouseX / zoom, my = mouseY / zoom;
        for (Button b : buttons) {
            if (button == 0 && b.enabled && mx >= b.x && mx < b.x + b.w && my >= b.y && my < b.y + b.h) {
                client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1f));
                b.action.run();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
