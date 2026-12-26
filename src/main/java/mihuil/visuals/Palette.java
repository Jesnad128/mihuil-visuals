package mihuil.visuals;

import java.awt.Color;

final class Palette {
    static final String[] NAMES = {"Тема", "Радуга", "Белый", "Красный", "Оранжевый", "Жёлтый", "Зелёный", "Голубой", "Синий", "Фиолетовый", "Розовый", "Чёрный"};
    private static final int[] RGB = {0, 0, 0xFFFFFF, 0xFF4D4D, 0xFF9A3C, 0xFFE14D, 0x4DFF88, 0x22D3EE, 0x4F6BFF, 0x8B3DFF, 0xFF6FC8, 0x101010};

    static int rgb(int index) {
        if (index == 0) {
            int theme = Modules.THEME.get("Цвет").index();
            index = theme == 0 ? 9 : theme;
        }
        if (index == 1) return Color.HSBtoRGB((System.currentTimeMillis() % 4000) / 4000f, 0.7f, 1f) & 0xFFFFFF;
        return RGB[index];
    }

    static int argb(int index, int alpha) {
        return alpha << 24 | rgb(index);
    }
}
