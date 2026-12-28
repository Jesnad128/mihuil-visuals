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

    /** Применяет значения настроек одной функции (без клавиши и включения). */
    static void read(Module m, JsonObject o) {
        for (Setting s : m.settings) {
            if (!o.has(s.ru)) continue;
            if (s.type != Setting.Type.FILE) s.set(o.get(s.ru).getAsDouble());
            else s.file = Media.safeName(o.get(s.ru).getAsString());
        }
    }

    static void write(Module m, JsonObject o) {
        for (Setting s : m.settings) {
            if (s.type == Setting.Type.FILE) o.addProperty(s.ru, s.file);
            else o.addProperty(s.ru, s.value);
        }
    }

    static void load(int slot) {
        try {
            JsonObject root = JsonParser.parseString(Files.readString(file(slot))).getAsJsonObject();
            for (Module m : Modules.ALL) {
                if (m == Modules.CONFIG || !root.has(m.id)) continue;
                JsonObject o = root.getAsJsonObject(m.id);
                if (o.has("on")) m.on = o.get("on").getAsBoolean();
                if (o.has("key")) m.key = o.get("key").getAsInt();
                read(m, o);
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
            write(m, o);
            root.add(m.id, o);
        }
        try {
            Files.writeString(file(Modules.CONFIG.get("Профиль").index()), root.toString());
        } catch (Exception e) {
            MihuilVisuals.LOG.warn("Не удалось сохранить конфиг", e);
        }
    }
}
