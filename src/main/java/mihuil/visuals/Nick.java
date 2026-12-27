package mihuil.visuals;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Ник, который показывается вместо настоящего. Меняется только картинка на своём экране. */
final class Nick {
    private static String custom = "";

    static String custom() {
        return custom;
    }

    static boolean allowed(char c) {
        return Character.isLetterOrDigit(c) || c == '_' || c == ' ';
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("mihuilvisuals-nick.txt");
    }

    static void load() {
        try {
            if (Files.exists(file())) custom = clean(Files.readString(file()));
        } catch (Exception e) {
            MihuilVisuals.LOG.warn("Не удалось прочитать ник", e);
        }
    }

    static void set(String nick) {
        custom = clean(nick);
        try {
            Files.writeString(file(), custom);
        } catch (Exception e) {
            MihuilVisuals.LOG.warn("Не удалось сохранить ник", e);
        }
    }

    private static String clean(String s) {
        StringBuilder out = new StringBuilder();
        for (char c : s.strip().toCharArray()) if (allowed(c) && out.length() < 16) out.append(c);
        return out.toString().strip();
    }
}
