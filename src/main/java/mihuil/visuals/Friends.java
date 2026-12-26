package mihuil.visuals;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;

/** Список друзей: клавиша K, когда смотришь на игрока вблизи. */
final class Friends {
    static final Set<String> NAMES = new LinkedHashSet<>();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("mihuilvisuals-friends.txt");
    }

    static void load() {
        try {
            if (Files.exists(file())) Files.readAllLines(file()).stream().filter(s -> !s.isBlank()).forEach(NAMES::add);
        } catch (Exception e) {
            MihuilVisuals.LOG.warn("Не удалось прочитать список друзей", e);
        }
    }

    static boolean is(Object entity) {
        return Modules.FRIENDS.on && entity instanceof PlayerEntity p && NAMES.contains(p.getGameProfile().getName());
    }

    static void toggle(MinecraftClient mc) {
        if (!Modules.FRIENDS.on || mc.player == null || !(mc.targetedEntity instanceof PlayerEntity p) || Effects.isFake(p)) return;
        String name = p.getGameProfile().getName();
        boolean added = NAMES.add(name);
        if (!added) NAMES.remove(name);
        try {
            Files.write(file(), NAMES);
        } catch (Exception e) {
            MihuilVisuals.LOG.warn("Не удалось сохранить список друзей", e);
        }
        mc.player.sendMessage(Text.literal((added ? "+ друг: " : "- друг: ") + name), true);
    }
}
