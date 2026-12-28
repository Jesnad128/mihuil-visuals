package mihuil.visuals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/** Готовые наборы функций и обмен настройками текстом через буфер обмена. */
final class Share {
    static final String[] PRESETS = {"Для PvP", "Красиво", "Слабый ПК"};
    private static final String PREFIX = "MV1:";

    static void preset(int index) {
        List<Module> on = switch (index) {
            case 0 -> List.of(Modules.ARMOR, Modules.ARMOR_ALERT, Modules.POTIONS, Modules.COOLDOWNS, Modules.TARGET_HUD,
                    Modules.KEYSTROKES, Modules.COORDS, Modules.HIT_SOUND, Modules.KILL_SOUND, Modules.SPRINT, Modules.ZOOM);
            case 1 -> List.of(Modules.CHINA_HAT, Modules.CAPE, Modules.TRAIL, Modules.JUMP_CIRCLE, Modules.HIT_P, Modules.KILL,
                    Modules.SKY, Modules.ATMOSPHERE, Modules.WATERMARK, Modules.ISLAND, Modules.ANIMATIONS);
            default -> List.of(Modules.WATERMARK, Modules.COORDS, Modules.ARMOR, Modules.ZOOM);
        };
        for (Module m : Modules.ALL) {
            // служебные настройки меню и клиента набор не трогает
            if (m.category == Module.Category.CLIENT || m == Modules.MAIN_MENU || m == Modules.NOTIFY
                    || m == Modules.FRIENDS || m == Modules.NEAR || m == Modules.NAME) continue;
            m.on = on.contains(m);
        }
        Config.save();
        Notify.show("Включён набор «" + PRESETS[index] + "»");
    }

    static void copy() {
        JsonObject root = new JsonObject();
        for (Module m : Modules.ALL) {
            // ник и профиль остаются своими
            if (m == Modules.CONFIG || m == Modules.NAME) continue;
            JsonObject o = new JsonObject();
            o.addProperty("on", m.on);
            Config.write(m, o);
            root.add(m.id, o);
        }
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (GZIPOutputStream zip = new GZIPOutputStream(bytes)) {
                zip.write(root.toString().getBytes(StandardCharsets.UTF_8));
            }
            MinecraftClient.getInstance().keyboard.setClipboard(PREFIX + Base64.getEncoder().encodeToString(bytes.toByteArray()));
            Notify.show("Настройки скопированы");
        } catch (Exception e) {
            MihuilVisuals.LOG.warn("Не удалось скопировать настройки", e);
        }
    }

    static void paste() {
        String text = MinecraftClient.getInstance().keyboard.getClipboard().trim();
        try {
            if (!text.startsWith(PREFIX) || text.length() > 100_000) throw new IllegalArgumentException("не настройки");
            byte[] zipped = Base64.getDecoder().decode(text.substring(PREFIX.length()));
            JsonObject root;
            try (GZIPInputStream zip = new GZIPInputStream(new ByteArrayInputStream(zipped))) {
                root = JsonParser.parseString(new String(zip.readNBytes(200_000), StandardCharsets.UTF_8)).getAsJsonObject();
            }
            for (Module m : Modules.ALL) {
                if (m == Modules.CONFIG || m == Modules.NAME || !root.has(m.id)) continue;
                JsonObject o = root.getAsJsonObject(m.id);
                if (o.has("on")) m.on = o.get("on").getAsBoolean();
                Config.read(m, o);
            }
            Config.save();
            Notify.show("Настройки друга применены");
        } catch (Exception e) {
            Notify.show("В буфере нет настроек Mihuil Visuals");
        }
    }
}
