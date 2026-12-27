package mihuil.visuals;

import java.util.ArrayList;
import java.util.List;

import static mihuil.visuals.Module.Category.*;
import static mihuil.visuals.Setting.*;

/** Список всех функций и их настроек. */
final class Modules {
    static final List<Module> ALL = new ArrayList<>();

    static final String[] KINDS = {"Звёзды", "Огонь", "Сердца", "Ноты", "Криты", "Зачарование", "Искры", "Вишня", "Пыль"};
    private static final String[] SOUNDS = {"Опыт", "Колокольчик", "Щелчок", "Наковальня"};

    // Visual
    static final Module CHINA_HAT = add(VISUAL, "chinahat", "Китайская шляпа", "China Hat",
            color(0), num("Размер", "Size", 0.6, 0.3, 1.2, 0.05), num("Высота", "Height", 0.3, 0.1, 0.8, 0.05));
    static final Module NIMB = add(VISUAL, "nimb", "Нимб", "Ghost Nimb",
            color(5), num("Размер", "Size", 0.35, 0.2, 0.8, 0.05), num("Высота", "Height", 0.35, 0.1, 0.8, 0.05));
    static final Module HANDS = add(VISUAL, "hands", "Положение рук", "Hands",
            num("X", "X", 0, -1, 1, 0.05), num("Y", "Y", 0, -1, 1, 0.05), num("Z", "Z", 0, -1, 1, 0.05),
            num("Размер", "Size", 1, 0.4, 1.6, 0.05));
    static final Module HIT_BUBBLES = add(VISUAL, "bubbles", "Кольца от удара", "Hit Bubbles",
            color(7), num("Размер", "Size", 0.8, 0.3, 2, 0.1), num("Время", "Time", 12, 5, 40, 1));
    static final Module HIT_COLOR = add(VISUAL, "hitcolor", "Цвет урона", "Hit Color",
            color(9), num("Яркость", "Strength", 0.4, 0.1, 0.8, 0.05));
    static final Module HITBOX = add(VISUAL, "hitbox", "Хитбоксы", "HitBox",
            color(2), mode("Кого", "Targets", 0, "Игроки", "Все существа"));
    static final Module DOG = add(VISUAL, "dog", "Питомец-пёс", "Dog", num("Дистанция", "Distance", 2, 1, 4, 0.5));

    static final Module CRYSTALS = add(VISUAL, "crystals", "Свои кристаллы", "Custom Crystals",
            num("Размер", "Size", 0.7, 0.3, 1.5, 0.05), num("Вращение", "Spin", 1, 0, 5, 0.25));

    // World
    static final Module CRYSTAL_COLOR = add(WORLD, "crystalcolor", "Цвет кристаллов", "CrystalColor", color(10));
    static final Module PHYSICS = add(WORLD, "itemphysics", "Физика предметов", "Item Physics");
    static final Module WAVE = add(WORLD, "wave", "Волна", "WaveEffect",
            color(7), num("Радиус", "Radius", 4, 2, 10, 0.5), num("Пауза, сек", "Delay, s", 3, 1, 10, 0.5));
    static final Module BAD_TRIP = add(WORLD, "badtrip", "Трип", "Bad Trip",
            num("Сила", "Strength", 0.12, 0.05, 0.3, 0.01), num("Скорость", "Speed", 1, 0.2, 3, 0.1));
    static final Module BLOCK = add(WORLD, "block", "Подсветка блока", "Block Highlight",
            color(0), num("Заливка", "Fill", 0.2, 0, 0.6, 0.05));
    static final Module BRIGHT = add(WORLD, "bright", "Яркость", "Bright");
    static final Module FOG = add(WORLD, "fog", "Свой туман", "Custom Fog",
            color(9), num("Начало", "Start", 0.2, 0, 0.9, 0.05), num("Конец", "End", 1, 0.3, 1, 0.05));
    static final Module WEATHER = add(WORLD, "weather", "Своя погода", "Custom Weather",
            mode("Погода", "Weather", 0, "Ясно", "Дождь", "Гроза"));
    static final Module SKY = add(WORLD, "sky", "Цвет неба", "Sky Color", color(9));
    static final Module TIME = add(WORLD, "time", "Время суток", "World Time", num("Время", "Time", 13000, 0, 24000, 500));

    // Particles
    static final Module AMBIENT = particle("ambient", "Частицы вокруг", "Ambient Particles", 7, 2);
    static final Module BLOCK_P = particle("blockp", "Частицы блока", "Block Particle", 5, 6);
    static final Module CURSOR = particle("cursor", "Частицы прицела", "Cursor Particle", 6, 2);
    static final Module DAMAGE = add(PARTICLES, "damage", "Цифры урона", "Damage Particle",
            color(3), num("Время", "Time", 20, 10, 60, 5));
    static final Module HIT_P = particle("hitp", "Частицы удара", "Hit Particles", 4, 12);
    static final Module JUMP = particle("jump", "Частицы прыжка", "Jump Particles", 0, 16);
    static final Module KILL = particle("kill", "Частицы убийства", "Kill Particle", 1, 40);
    static final Module TRAIL = particle("trail", "След за игроком", "Particle Trail", 0, 2);
    static final Module TOTEM = particle("totem", "Эффект тотема", "Totem Particle", 2, 40);
    static final Module TRACK = particle("track", "След снарядов", "Track Particle", 6, 2);

    // Utils
    static final Module ARMOR = add(UTILS, "armor", "Прочность брони", "Armor Durability");
    static final Module ASPECT = add(UTILS, "aspect", "Соотношение сторон", "AspectRatio",
            num("Растяжение", "Stretch", 1.2, 0.6, 1.8, 0.05));
    static final Module CAPE = add(UTILS, "cape", "Плащ", "Cape", color(0), num("Длина", "Length", 1, 0.6, 1.4, 0.1));
    static final Module ISLAND = add(UTILS, "island", "Dynamic Island", "Dynamic Island");
    static final Module FAKE = add(UTILS, "fake", "Манекен", "Fake Player");
    static final Module HIT_SOUND = add(UTILS, "hitsound", "Звук удара", "HitSound",
            mode("Звук", "Sound", 0, SOUNDS), num("Тон", "Pitch", 1.2, 0.5, 2, 0.1), num("Громкость", "Volume", 0.6, 0.1, 1, 0.1));
    static final Module KILL_SOUND = add(UTILS, "killsound", "Звук убийства", "Kill Sound",
            mode("Звук", "Sound", 1, SOUNDS), num("Тон", "Pitch", 1, 0.5, 2, 0.1), num("Громкость", "Volume", 0.8, 0.1, 1, 0.1));

    // Client
    static final Module INFO = add(CLIENT, "info", "Интерфейс", "Interface",
            mode("Водяной знак", "Watermark", 0, "Да", "Нет"), mode("FPS и XYZ", "FPS and XYZ", 0, "Да", "Нет"),
            mode("Клавиши", "Keystrokes", 0, "Да", "Нет"),
            mode("Главное меню", "Main menu", 0, "Да", "Нет"));
    static final Module THEME = add(CLIENT, "theme", "Тема", "Theme", color(9));
    static final Module GUI_SOUNDS = add(CLIENT, "guisounds", "Звуки меню", "GuiSounds");
    static final Module LANGUAGE = add(CLIENT, "lang", "Язык", "Language", mode("Язык", "Language", 0, "Русский", "English"));
    static final Module NAME = add(CLIENT, "name", "Скрыть ник", "Name Protect",
            mode("Замена", "Replace", 0, "Mihuil", "Player", "Hidden"));
    static final Module CONFIG = add(CLIENT, "config", "Конфиги", "Config Manager", mode("Профиль", "Profile", 0, "1", "2", "3"));

    static final Module LOADING = add(CLIENT, "loading", "Экран загрузки", "Custom loading screen", color(0));
    static final Module FRIENDS = add(CLIENT, "friends", "Друзья", "Friends Manager", color(6));
    static final Module GLOBALS = add(CLIENT, "globals", "Общие", "Globals",
            num("Размер HUD", "HUD size", 1, 0.7, 1.5, 0.05), num("Фон HUD", "HUD background", 0.65, 0.2, 1, 0.05),
            num("Частицы x", "Particles x", 1, 0.25, 2, 0.25));
    static final Module GLASS = add(CLIENT, "glass", "Жидкое стекло", "LiquidGlass");

    private static Module add(Module.Category c, String id, String ru, String en, Setting... s) {
        Module m = new Module(c, id, ru, en, s);
        ALL.add(m);
        return m;
    }

    private static Module particle(String id, String ru, String en, int type, int count) {
        return add(PARTICLES, id, ru, en, mode("Вид", "Type", type, KINDS),
                num("Количество", "Count", count, 1, 60, 1), num("Скорость", "Speed", 0.1, 0, 0.6, 0.02), color(0));
    }

    static boolean english() {
        return LANGUAGE.get("Язык").index() == 1;
    }
}
