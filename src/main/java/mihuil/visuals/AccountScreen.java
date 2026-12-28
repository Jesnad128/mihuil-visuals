package mihuil.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

/** Текущий аккаунт игры и переход в личный кабинет на сайте. */
public class AccountScreen extends Screen {
    /** Адрес сайта. Замените на свой домен, когда он появится. */
    private static final String SITE = "https://mihuilvisuals.online";

    private final Screen parent;

    AccountScreen(Screen parent) {
        super(Text.literal("Аккаунт"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 90, y = height / 2;
        add(x, y + 2, "Личный кабинет на сайте", () -> Util.getOperatingSystem().open(SITE));
        add(x, y + 24, "Скопировать ник", () -> client.keyboard.setClipboard(client.getSession().getUsername()));
        add(x, y + 46, "Сменить ник", () -> client.setScreen(MenuScreen.nickPage()));
        add(x, y + 68, "Назад", this::close);
    }

    private void add(int x, int y, String label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Ui.big(label), b -> action.run()).dimensions(x, y, 180, 20).build());
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderPanoramaBackground(ctx, delta);
        ctx.fillGradient(0, 0, width, height, Ui.alpha(Palette.shade(0.04), 0.75), Ui.alpha(Palette.shade(0.14), 0.88));
        Ui.panel(ctx, width / 2 - 105, height / 2 - 78, 210, 178, 12, 0.92);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        String name = client.getSession().getUsername();
        PlayerSkinDrawer.draw(ctx, client.getSkinProvider().getSkinTextures(client.getGameProfile()), width / 2 - 16, height / 2 - 68, 32);
        Text nick = Ui.title(name);
        ctx.drawText(textRenderer, nick, width / 2 - textRenderer.getWidth(nick) / 2, height / 2 - 30, 0xFFFFFFFF, false);
        Text note = Ui.text("Сменить аккаунт можно в лаунчере Minecraft");
        ctx.drawText(textRenderer, note, width / 2 - textRenderer.getWidth(note) / 2, height / 2 - 11, 0xFFB7B2CC, false);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
