package mihuil.visuals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Профиль 1 — config/mihuilvisuals.json, остальные — mihuilvisuals-2.json и -3.json. */
final class Config {
    private static Path file(int slot) {
        return FabricLoader.getInstance().getConfigDir()
                .resolve(slot == 0 ? "mihuilvisuals.json" : "mihuilvisuals-" + (slot + 1) + ".json");
    }

    static void load(int slot) {
        try {
            JsonObject root = JsonParser.parseString(Files.readString(file(slot))).getAsJsonObject();
            for (Module m : Modules.ALL) {
                if (m == Modules.CONFIG || !root.has(m.id)) continue;
                JsonObject o = root.getAsJsonObject(m.id);
                if (o.has("on")) m.on = o.get("on").getAsBoolean();
                if (o.has("key")) m.key = o.get("key").getAsInt();
                for (Setting s : m.settings) if (o.has(s.ru)) s.set(o.get(s.ru).getAsDouble());
            }
        } catch (java.nio.file.NoSuchFileException ignored) {
            // профиля ещё нет: остаются текущие настройки
        } catch (Exception e) {
            MihuilVisuals.LOG.warn("Не удалось прочитать конфиг", e);
        }
    }

    static void save() {
        JsonObject root = new JsonObject();
        for (Module m : Modules.ALL) {
            if (m == Modules.CONFIG) continue;
            JsonObject o = new JsonObject();
            o.addProperty("on", m.on);
            o.addProperty("key", m.key);
            for (Setting s : m.settings) o.addProperty(s.ru, s.value);
            root.add(m.id, o);
        }
        try {
            Files.writeString(file(Modules.CONFIG.get("Профиль").index()), root.toString());
        } catch (Exception e) {
            MihuilVisuals.LOG.warn("Не удалось сохранить конфиг", e);
        }
    }
}
