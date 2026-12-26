package mihuil.visuals;

import java.util.List;

public final class Module {
    public enum Category { VISUAL, WORLD, PARTICLES, UTILS, CLIENT }

    public final String id, ru, en;
    public final Category category;
    public final List<Setting> settings;
    public boolean on;

    Module(Category category, String id, String ru, String en, Setting... settings) {
        this.category = category;
        this.id = id;
        this.ru = ru;
        this.en = en;
        this.settings = List.of(settings);
    }

    Setting get(String name) {
        for (Setting s : settings) if (s.ru.equals(name)) return s;
        throw new IllegalArgumentException(id + ": " + name);
    }

    double num(String name) {
        return get(name).value;
    }

    int color() {
        return Palette.argb(get("Цвет").index(), 255);
    }
}
