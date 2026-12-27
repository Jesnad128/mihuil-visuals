package mihuil.visuals;

import java.awt.Color;

final class Palette {
    static final String[] NAMES = {"Тема", "Радуга", "Белый", "Красный", "Оранжевый", "Жёлтый", "Зелёный", "Голубой", "Синий", "Фиолетовый", "Розовый", "Чёрный"};
    private static final int[] RGB = {0, 0, 0xFFFFFF, 0xFF4D4D, 0xFF9A3C, 0xFFE14D, 0x4DFF88, 0x22D3EE, 0x4F6BFF, 0x8B3DFF, 0xFF6FC8, 0x101010};

    static int rgb(int index) {
        if (index == 0) {
            index = theme();
            if (index == 11) return 0xC4C4CE; // чёрная тема: фон чёрный, акцент светлый
        }
        if (index == 1) return Color.HSBtoRGB((System.currentTimeMillis() % 4000) / 4000f, 0.7f, 1f) & 0xFFFFFF;
        return RGB[index];
    }

    private static int theme() {
        int theme = Modules.THEME.get("Цвет").index();
        return theme == 0 ? 9 : theme;
    }

    /** Тёмный фон с оттенком темы: чем больше k, тем заметнее цвет. */
    static int shade(double k) {
        if (theme() == 11) return Ui.mix(0x050505, 0x6A6A6A, k * 0.5);
        return Ui.mix(0x0C0A0F, rgb(0), k);
    }

    static int argb(int index, int alpha) {
        return alpha << 24 | rgb(index);
    }
}
