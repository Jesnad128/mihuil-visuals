package mihuil.visuals;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Новости и номер свежей версии с сайта. Ничего о игроке не отправляется. */
final class Online {
    static final String SITE = "https://mihuilvisuals.online";

    record News(String title, String text) {}

    private static volatile List<News> news = List.of();
    private static volatile String update;

    static List<News> news() {
        return news;
    }

    /** Номер новой версии или null. */
    static String update() {
        return update;
    }

    static void check() {
        Thread thread = new Thread(Online::load, "mihuil-online");
        thread.setDaemon(true);
        thread.start();
    }

    private static void load() {
        try {
            HttpURLConnection http = (HttpURLConnection) URI.create(SITE + "/api/version").toURL().openConnection();
            http.setConnectTimeout(5000);
            http.setReadTimeout(5000);
            if (http.getResponseCode() != 200) return;
            JsonObject root;
            try (InputStream in = http.getInputStream()) {
                root = JsonParser.parseString(new String(in.readNBytes(100_000), StandardCharsets.UTF_8)).getAsJsonObject();
            }
            List<News> list = new ArrayList<>();
            if (root.has("news") && root.get("news").isJsonArray()) {
                for (JsonElement e : root.getAsJsonArray("news")) {
                    JsonObject n = e.getAsJsonObject();
                    list.add(new News(n.get("title").getAsString(), n.get("text").getAsString()));
                }
            }
            news = List.copyOf(list);
            String latest = root.has("version") ? root.get("version").getAsString() : "";
            String mine = FabricLoader.getInstance().getModContainer("mihuilvisuals")
                    .map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("");
            if (latest.matches("\\d{1,4}(\\.\\d{1,4}){0,3}") && newer(latest, mine)) update = latest;
        } catch (Exception e) {
            MihuilVisuals.LOG.info("Сайт недоступен, новости не загружены: {}", e.toString());
        }
    }

    private static boolean newer(String a, String b) {
        String[] x = a.split("\\."), y = b.split("\\.");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int l = i < x.length ? number(x[i]) : 0, r = i < y.length ? number(y[i]) : 0;
            if (l != r) return l > r;
        }
        return false;
    }

    private static int number(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
