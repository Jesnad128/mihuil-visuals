package mihuil.visuals;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Свои метки. Хранятся отдельно для каждого сервера или мира. */
final class Waypoints {
    record Point(String where, String name, int x, int y, int z) {}

    private static final List<Point> ALL = new ArrayList<>();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("mihuilvisuals-waypoints.json");
    }

    static void load() {
        try {
            if (Files.exists(file())) ALL.addAll(Arrays.asList(new Gson().fromJson(Files.readString(file()), Point[].class)));
        } catch (Exception e) {
            MihuilVisuals.LOG.warn("Не удалось прочитать метки", e);
        }
    }

    private static void save() {
        try {
            Files.writeString(file(), new Gson().toJson(ALL));
        } catch (Exception e) {
            MihuilVisuals.LOG.warn("Не удалось сохранить метки", e);
        }
    }

    /** Ключ текущего сервера (или мира) вместе с измерением. */
    private static String where() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return "";
        String server = mc.getCurrentServerEntry() != null ? mc.getCurrentServerEntry().address
                : mc.getServer() != null ? mc.getServer().getSaveProperties().getLevelName() : "";
        return server + "|" + mc.world.getRegistryKey().getValue();
    }

    static List<Point> here() {
        String where = where();
        return ALL.stream().filter(p -> p.where().equals(where)).toList();
    }

    static void add() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        int n = here().size() + 1;
        ALL.add(new Point(where(), "Метка " + n, mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ()));
        save();
    }

    static void remove(Point p) {
        ALL.remove(p);
        save();
    }
}
