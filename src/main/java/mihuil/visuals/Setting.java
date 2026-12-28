package mihuil.visuals;

/** Одна настройка функции: число, цвет или список вариантов. */
public final class Setting {
    public enum Type { NUMBER, COLOR, MODE, FILE }

    public final String ru, en;
    public final Type type;
    public final double min, max, step;
    public final String[] options;
    public double value;
    /** Для FILE: папка внутри config/mihuilvisuals, расширения и выбранное имя ("" — стандарт). */
    String folder;
    String[] extensions;
    String file = "";

    private Setting(String ru, String en, Type type, double value, double min, double max, double step, String[] options) {
        this.ru = ru;
        this.en = en;
        this.type = type;
        this.value = value;
        this.min = min;
        this.max = max;
        this.step = step;
        this.options = options;
    }

    static Setting num(String ru, String en, double value, double min, double max, double step) {
        return new Setting(ru, en, Type.NUMBER, value, min, max, step, null);
    }

    static Setting color(int index) {
        return new Setting("Цвет", "Color", Type.COLOR, index, 0, Palette.NAMES.length - 1, 1, Palette.NAMES);
    }

    static Setting mode(String ru, String en, int index, String... options) {
        return new Setting(ru, en, Type.MODE, index, 0, options.length - 1, 1, options);
    }

    static Setting file(String ru, String en, String folder, String... extensions) {
        Setting s = new Setting(ru, en, Type.FILE, 0, 0, 0, 1, null);
        s.folder = folder;
        s.extensions = extensions;
        return s;
    }

    void set(double v) {
        if (!Double.isFinite(v)) return;
        v = Math.round((v - min) / step) * step + min;
        value = Math.max(min, Math.min(max, v));
    }

    int index() {
        return (int) Math.round(value);
    }

    String display() {
        if (type == Type.FILE) return file.isEmpty() ? "стандарт" : file;
        if (type != Type.NUMBER) return options[index()];
        return step >= 1 ? String.valueOf(Math.round(value)) : String.format("%.2f", value);
    }
}
