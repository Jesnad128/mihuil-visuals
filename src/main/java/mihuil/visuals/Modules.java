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
    static final Module CHINA_HAT = add(RENDER, "chinahat", "Китайская шляпа", "ChinaHat",
            color(0), num("Размер", "Size", 0.6, 0.3, 1.2, 0.05), num("Высота", "Height", 0.3, 0.1, 0.8, 0.05));
    static final Module NIMB = add(RENDER, "nimb", "Нимб", "GhostNimb",
            color(5), num("Размер", "Size", 0.35, 0.2, 0.8, 0.05), num("Высота", "Height", 0.35, 0.1, 0.8, 0.05));
    static final Module HANDS = add(RENDER, "hands", "Положение рук", "ViewModel",
            num("X", "X", 0, -1, 1, 0.05), num("Y", "Y", 0, -1, 1, 0.05), num("Z", "Z", 0, -1, 1, 0.05),
            num("Размер", "Size", 1, 0.4, 1.6, 0.05));
    static final Module HIT_BUBBLES = add(RENDER, "bubbles", "Кольца от удара", "HitBubbles",
            color(7), num("Размер", "Size", 0.8, 0.3, 2, 0.1), num("Время", "Time", 12, 5, 40, 1));
    static final Module HIT_COLOR = add(RENDER, "hitcolor", "Цвет урона", "HitColor",
            color(9), num("Яркость", "Strength", 0.4, 0.1, 0.8, 0.05));
    static final Module HITBOX = add(RENDER, "hitbox", "Хитбоксы", "CustomHitBox",
            color(2), mode("Кого", "Targets", 0, "Игроки", "Все существа"));
    static final Module DOG = add(RENDER, "dog", "Питомец-пёс", "Dog", num("Дистанция", "Distance", 2, 1, 4, 0.5));

    static final Module CRYSTALS = add(RENDER, "crystals", "Свои кристаллы", "CustomCrystals",
            num("Размер", "Size", 0.7, 0.3, 1.5, 0.05), num("Вращение", "Spin", 1, 0, 5, 0.25));

    // World
    static final Module CRYSTAL_COLOR = add(RENDER, "crystalcolor", "Цвет кристаллов", "CrystalColor", color(10));
    static final Module PHYSICS = add(RENDER, "itemphysics", "Физика предметов", "ItemPhysic",
            num("Размер предметов", "Item size", 1, 0.5, 2, 0.1));
    static final Module WAVE = add(RENDER, "wave", "Волна", "WaveEffect",
            color(7), num("Радиус", "Radius", 4, 2, 10, 0.5), num("Пауза, сек", "Delay, s", 3, 1, 10, 0.5));
    static final Module BAD_TRIP = add(RENDER, "badtrip", "Трип", "Bad Trip",
            num("Сила", "Strength", 0.12, 0.05, 0.3, 0.01), num("Скорость", "Speed", 1, 0.2, 3, 0.1));
    static final Module BLOCK = add(RENDER, "block", "Подсветка блока", "BlockOverlay",
            color(0), num("Заливка", "Fill", 0.2, 0, 0.6, 0.05));
    static final Module BRIGHT = add(RENDER, "bright", "Яркость", "FullBright",
            mode("Только в темноте", "Only in dark", 1, "Да", "Нет"));
    static final Module FOG = add(RENDER, "fog", "Свой туман", "CustomFog",
            color(9), num("Начало", "Start", 0.2, 0, 0.9, 0.05), num("Конец", "End", 1, 0.3, 1, 0.05));
    static final Module WEATHER = add(RENDER, "weather", "Своя погода", "CustomWeather",
            mode("Погода", "Weather", 0, "Ясно", "Дождь", "Гроза"));
    static final Module SKY = add(RENDER, "sky", "Цвет неба", "SkyColor", color(9));
    static final Module TIME = add(RENDER, "time", "Время суток", "WorldTime", num("Время", "Time", 13000, 0, 24000, 500));

    // Particles
    static final Module AMBIENT = particle("ambient", "Частицы вокруг", "Particles", 7, 2);
    static final Module BLOCK_P = particle("blockp", "Частицы блока", "Block Particle", 5, 6);
    static final Module CURSOR = particle("cursor", "Частицы прицела", "Cursor Particle", 6, 2);
    static final Module DAMAGE = add(RENDER, "damage", "Цифры урона", "Damage Particle",
            color(3), num("Время", "Time", 20, 10, 60, 5));
    static final Module HIT_P = particle("hitp", "Частицы удара", "Hit Particles", 4, 12);
    static final Module JUMP = particle("jump", "Частицы прыжка", "Jump Particles", 0, 16);
    static final Module KILL = particle("kill", "Частицы убийства", "Kill Particle", 1, 40);
    static final Module TRAIL = particle("trail", "След за игроком", "Particle Trail", 0, 2);
    static final Module TOTEM = particle("totem", "Эффект тотема", "Totem Particle", 2, 40);
    static final Module TRACK = particle("track", "След снарядов", "Track Particle", 6, 2);

    // Utils
    static final Module ARMOR = add(INTERFACE, "armor", "Прочность брони", "ArmorHUD",
            mode("Показ", "Show", 0, "Проценты", "Прочность"));
    static final Module ASPECT = add(RENDER, "aspect", "Соотношение сторон", "AspectRatio",
            num("Растяжение", "Stretch", 1.2, 0.6, 1.8, 0.05));
    static final Module CAPE = add(RENDER, "cape", "Плащ", "Cape", color(0), num("Длина", "Length", 1, 0.6, 1.4, 0.1),
            file("Картинка", "Picture", "capes", ".png"));
    static final Module ISLAND = add(INTERFACE, "island", "DynamicIsland", "DynamicIsland",
            mode("Время", "Time", 0, "Да", "Нет"), mode("FPS", "FPS", 0, "Да", "Нет"));
    static final Module FAKE = add(RENDER, "fake", "Манекен", "FakePlayer",
            num("Расстояние", "Distance", 2.5, 1, 6, 0.5));
    static final Module HIT_SOUND = add(UTILITY, "hitsound", "Звук удара", "HitSound",
            mode("Звук", "Sound", 0, SOUNDS), num("Тон", "Pitch", 1.2, 0.5, 2, 0.1), num("Громкость", "Volume", 0.6, 0.1, 1, 0.1),
            file("Свой файл", "Own file", "sounds/hit", ".ogg", ".wav"));
    static final Module KILL_SOUND = add(UTILITY, "killsound", "Звук убийства", "Kill Sound",
            mode("Звук", "Sound", 1, SOUNDS), num("Тон", "Pitch", 1, 0.5, 2, 0.1), num("Громкость", "Volume", 0.8, 0.1, 1, 0.1),
            file("Свой файл", "Own file", "sounds/kill", ".ogg", ".wav"));

    // Client
    static final Module WATERMARK = add(INTERFACE, "watermark", "Водяной знак", "Watermark",
            mode("Перелив", "Shimmer", 0, "Да", "Нет"));
    static final Module COORDS = add(INTERFACE, "coords", "FPS и координаты", "Coords",
            mode("FPS", "FPS", 0, "Да", "Нет"), mode("XYZ", "XYZ", 0, "Да", "Нет"));
    static final Module KEYSTROKES = add(INTERFACE, "keystrokes", "Клавиши WASD", "Keystrokes",
            mode("Пробел", "Space", 0, "Да", "Нет"));
    static final Module MAIN_MENU = add(INTERFACE, "mainmenu", "Главное меню", "MainMenu",
            mode("Частицы", "Particles", 0, "Да", "Нет"), mode("Новости", "News", 0, "Да", "Нет"),
            file("Фон", "Background", "backgrounds", ".png", ".jpg", ".jpeg"));
    static final Module CLICK_GUI = add(INTERFACE, "clickgui", "Вид меню", "ClickGui",
            mode("Описания", "Descriptions", 0, "Да", "Нет"), num("Затемнение", "Dim", 0.45, 0, 0.8, 0.05));
    static final Module POTIONS = add(INTERFACE, "potions", "Зелья", "Potions",
            mode("Заголовок", "Title", 0, "Да", "Нет"));
    static final Module COOLDOWNS = add(INTERFACE, "cooldowns", "Перезарядки", "Cooldowns",
            mode("Заголовок", "Title", 0, "Да", "Нет"));
    static final Module TARGET_HUD = add(INTERFACE, "targethud", "Инфо о цели", "TargetHUD",
            color(0));
    static final Module INVENTORY_HUD = add(INTERFACE, "invhud", "Инвентарь", "InventoryHUD",
            mode("Фон", "Background", 0, "Да", "Нет"));
    static final Module KEYBINDS = add(INTERFACE, "keybinds", "Бинды", "KeyBinds",
            mode("Только включённые", "Only enabled", 1, "Да", "Нет"));
    static final Module NOTIFY = add(INTERFACE, "notify", "Уведомления", "Notifications",
            num("Время, сек", "Time, s", 2.5, 1, 6, 0.5));

    static final Module ATMOSPHERE = add(RENDER, "atmosphere", "Атмосфера", "Atmosphere",
            mode("Вид", "Type", 0, "Снег", "Пепел", "Светлячки"), num("Плотность", "Density", 6, 1, 20, 1));
    static final Module WET_FLOOR = add(RENDER, "wetfloor", "Мокрый пол", "WetFloor",
            num("Капли", "Drops", 8, 2, 30, 1), color(7));
    static final Module ANIMATIONS = add(RENDER, "animations", "Анимации", "Animations",
            mode("Плавный F5", "Smooth F5", 0, "Да", "Нет"), mode("Инвентарь", "Inventory", 0, "Да", "Нет"));
    static final Module CROSSHAIR = add(RENDER, "crosshair", "Прицел", "Crosshair",
            color(6), num("Длина", "Length", 4, 1, 10, 1), num("Зазор", "Gap", 2, 0, 8, 1),
            num("Толщина", "Width", 1, 1, 3, 1), mode("Точка", "Dot", 0, "Да", "Нет"), mode("Подсветка цели", "Highlight", 0, "Да", "Нет"));
    static final Module CUSTOM_WORLD = add(RENDER, "customworld", "Свой мир", "CustomWorld",
            color(9), num("Сила", "Strength", 0.1, 0.03, 0.3, 0.01));
    static final Module MACE = add(RENDER, "mace", "Индикатор булавы", "MaceIndicator", color(4));
    static final Module JUMP_CIRCLE = add(RENDER, "jumpcircle", "Круг прыжка", "JumpCircle",
            color(0), num("Размер", "Size", 1.2, 0.5, 3, 0.1), num("Время", "Time", 14, 6, 40, 1));
    static final Module NO_RENDER = add(RENDER, "norender", "Убрать эффекты", "NoRender",
            mode("Огонь", "Fire", 0, "Убрать", "Оставить"), mode("Портал", "Portal", 0, "Убрать", "Оставить"),
            mode("Виньетка", "Vignette", 0, "Убрать", "Оставить"), mode("Тряска от урона", "Hurt shake", 0, "Убрать", "Оставить"),
            mode("Анимация тотема", "Totem pop", 1, "Убрать", "Оставить"));
    static final Module SELF_TAG = add(RENDER, "selftag", "Свой ник", "SelfNametag",
            mode("От первого лица скрыт", "Hide in first person", 0, "Да", "Нет"));
    static final Module SWING = add(RENDER, "swing", "Анимация удара", "SwingAnimations",
            mode("Стиль", "Style", 0, "Плавный", "Толчок", "Вращение"), num("Сила", "Power", 1, 0.3, 2, 0.1),
            num("Длительность", "Duration", 6, 4, 16, 1));
    static final Module ZOOM = add(RENDER, "zoom", "Зум (клавиша C)", "Zoom",
            num("Приближение", "Factor", 4, 1.5, 10, 0.5), mode("Плавно", "Smooth", 0, "Да", "Нет"),
            mode("Колёсико мыши", "Scroll wheel", 0, "Да", "Нет"));
    static final Module SKY_SHADER = add(RENDER, "skyshader", "Северное сияние", "SkyShader",
            color(6), num("Яркость", "Strength", 0.55, 0.1, 0.8, 0.05), mode("Когда", "When", 0, "Только ночью", "Всегда"));

    static final Module FREE_LOOK = add(UTILITY, "freelook", "Свободный обзор (левый Alt)", "FreeLook",
            num("Дистанция", "Distance", 4, 2, 8, 0.5));
    static final Module ITEM_COOLDOWNS = add(UTILITY, "itemcooldowns", "Перезарядка на предметах", "ItemCooldowns",
            color(2));
    static final Module TOTEM_TRACKER = add(UTILITY, "totemtracker", "Счётчик тотемов", "TotemTracker",
            mode("Свои тотемы", "Own totems", 0, "Да", "Нет"));
    static final Module HAND_CHANGER = add(UTILITY, "handchanger", "Сменить руку", "HandChanger",
            mode("Рука", "Hand", 0, "Левая", "Правая"));
    static final Module ITEM_SAVER = add(UTILITY, "itemsaver", "Беречь инструмент", "ItemSaver",
            num("Запас прочности", "Durability left", 10, 2, 60, 2));
    static final Module ITEM_SCROLLER = add(UTILITY, "itemscroller", "Shift + протяжка", "ItemScroller",
            mode("Кнопка мыши", "Mouse button", 0, "Левая", "Правая"));
    static final Module LOCK_SLOT = add(UTILITY, "lockslot", "Замок слотов (Q)", "LockSlot", slots());
    static final Module COORD_INVITE = add(UTILITY, "coords_send", "Отправить координаты", "CoordInvite",
            mode("Чат", "Chat", 0, "Обычный", "Глобальный (!)"));
    static final Module RESPAWN = add(UTILITY, "respawn", "Авто-возрождение", "AutoRespawn",
            num("Задержка, сек", "Delay, s", 1.2, 0.2, 5, 0.2));
    static final Module SPRINT = add(UTILITY, "sprint", "Авто-спринт", "AutoSprint",
            mode("В воде", "In water", 0, "Да", "Нет"));
    static final Module COMMAND_FIX = add(UTILITY, "commandfix", "Команды в русской раскладке", "CommandFix",
            mode("Сообщать", "Notify", 1, "Да", "Нет"));
    static final Module PVP_SAFE = add(UTILITY, "pvpsafe", "Защита от выхода в бою", "PvpSafe",
            num("Секунды после боя", "Seconds", 15, 5, 60, 5));
    static final Module HIGHLIGHTER = add(UTILITY, "highlighter", "Подсветка предметов", "ItemHighlighter",
            num("Яркость", "Strength", 0.45, 0.2, 0.9, 0.05));

    static final Module NEAR = add(UTILITY, "near", "Near (клавиша N)", "Near",
            num("Радиус", "Radius", 300, 50, 300, 50));

    static final Module STOPWATCH = add(INTERFACE, "stopwatch", "Секундомер и таймер", "Stopwatch",
            mode("Режим", "Mode", 0, "Секундомер", "Таймер"), num("Минуты таймера", "Timer minutes", 5, 1, 60, 1));
    static final Module SESSION = add(INTERFACE, "session", "Статистика сессии", "SessionStats",
            mode("Убийства", "Kills", 0, "Да", "Нет"));
    static final Module ARMOR_ALERT = add(UTILITY, "armoralert", "Броня ломается", "ArmorAlert",
            num("Порог, %", "Threshold, %", 10, 5, 30, 5), mode("Звук", "Sound", 0, "Да", "Нет"));

    static final Module THEME = add(CLIENT, "theme", "Тема", "Theme", color(9));
    static final Module GUI_SOUNDS = add(CLIENT, "guisounds", "Звуки меню", "GuiSounds",
            num("Громкость", "Volume", 0.6, 0.1, 1, 0.1));
    static final Module LANGUAGE = add(CLIENT, "lang", "Язык", "Language", mode("Язык", "Language", 0, "Русский", "English"));
    static final Module NAME = add(UTILITY, "name", "Скрыть ник", "NameProtect",
            mode("Замена", "Replace", 0, "Mihuil", "Player", "Hidden"));
    static final Module CONFIG = add(CLIENT, "config", "Конфиги", "Config Manager", mode("Профиль", "Profile", 0, "1", "2", "3"));

    static final Module LOADING = add(CLIENT, "loading", "Экран загрузки", "LoadingScreen", color(0));
    static final Module FRIENDS = add(UTILITY, "friends", "Друзья", "Friends", color(6));
    static final Module GLOBALS = add(CLIENT, "globals", "Общие", "Globals",
            num("Размер HUD", "HUD size", 1, 0.7, 1.5, 0.05), num("Фон HUD", "HUD background", 0.65, 0.2, 1, 0.05),
            num("Частицы x", "Particles x", 1, 0.25, 2, 0.25),
            mode("Плавность", "Smoothness", 0, "Да", "Нет"), num("Скорость анимаций", "Animation speed", 1, 0.5, 2, 0.25));
    static final Module GLASS = add(CLIENT, "glass", "Жидкое стекло", "LiquidGlass",
            num("Прозрачность", "Transparency", 0.45, 0.2, 0.8, 0.05));

    private static Setting[] slots() {
        Setting[] out = new Setting[9];
        for (int i = 0; i < 9; i++) out[i] = mode("Слот " + (i + 1), "Slot " + (i + 1), 1, "Заперт", "Свободен");
        return out;
    }

    private static Module add(Module.Category c, String id, String ru, String en, Setting... s) {
        Module m = new Module(c, id, ru, en, s);
        ALL.add(m);
        return m;
    }

    private static Module particle(String id, String ru, String en, int type, int count) {
        return add(RENDER, id, ru, en, mode("Вид", "Type", type, KINDS),
                num("Количество", "Count", count, 1, 60, 1), num("Скорость", "Speed", 0.1, 0, 0.6, 0.02), color(0));
    }

    static {
        fill((m, v) -> m.about = v, "chinahat", "Шляпа над головой (вид от 3-го лица)", "nimb", "Светящееся кольцо над головой", "hands", "Положение и размер рук", "bubbles", "Кольцо в месте удара", "hitcolor", "Цвет вспышки при уроне", "hitbox", "Рамки существ, не сквозь стены", "dog", "Пёс рядом, видите только вы", "crystals", "Размер и вращение кристаллов", "crystalcolor", "Перекрашивает кристаллы Края", "itemphysics", "Предметы лежат на земле", "wave", "Волны по земле вокруг вас", "badtrip", "Переливающийся фильтр", "block", "Подсветка блока под прицелом", "bright", "Постоянно светло", "fog", "Свой цвет и дальность тумана", "weather", "Погода только у вас", "sky", "Свой цвет неба", "time", "Время суток только у вас", "ambient", "Частицы вокруг игрока", "blockp", "Частицы при ломании блока", "cursor", "Частицы в точке прицела", "damage", "Цифры урона", "hitp", "Частицы при попадании", "jump", "Частицы при прыжке", "kill", "Частицы при убийстве", "trail", "Шлейф при беге", "totem", "Частицы при тотеме", "track", "След за снарядами", "aspect", "Растягивает картинку", "cape", "Плащ (вид от 3-го лица)", "fake", "Манекен для проверки эффектов", "armor", "Прочность брони и предмета", "island", "Ник, FPS и время сверху", "hitsound", "Звук при ударе", "killsound", "Звук при убийстве", "friends", "Наведитесь и нажмите K", "name", "Прячет ваш ник", "loading", "Свой экран загрузки", "watermark", "Логотип клиента", "coords", "FPS и ваши координаты", "keystrokes", "Нажатые клавиши", "mainmenu", "Своё меню вместо обычного", "clickgui", "Внешний вид этого меню", "potions", "Активные эффекты и время", "cooldowns", "Перезарядки предметов", "targethud", "Здоровье того, кого бьёте", "invhud", "Инвентарь на экране", "keybinds", "Назначенные клавиши", "notify", "Сообщения о включении функций", "atmosphere", "Снег, пепел или светлячки", "wetfloor", "Брызги и круги от капель", "animations", "Плавные F5 и инвентарь", "crosshair", "Свой прицел с подсветкой", "customworld", "Цветовой оттенок мира", "mace", "Высота падения и заряд булавы", "jumpcircle", "Круг под ногами при прыжке", "norender", "Убирает лишние эффекты экрана", "selftag", "Ваш ник в 3-м лице", "swing", "Стиль взмаха рукой", "zoom", "Держите C, чтобы приблизить", "skyshader", "Сияние в небе", "freelook", "Держите Alt: осмотр вокруг", "itemcooldowns", "Проценты перезарядки в хотбаре", "totemtracker", "Кто сколько тотемов потратил", "handchanger", "Основная рука — левая", "itemsaver", "Не даёт сломать инструмент", "itemscroller", "Переносить вещи протяжкой", "lockslot", "Нельзя выбросить из слота", "coords_send", "Клавиша отправит XYZ в чат", "respawn", "Сразу возрождает после смерти", "sprint", "Бег без зажатой клавиши", "commandfix", "/ылшт превращается в /skin", "pvpsafe", "Переспросит выход после боя", "highlighter", "Цветной фон важных вещей", "near", "N: команда /near сервера", "stopwatch", "[ — старт и пауза, ] — сброс", "session", "Время, смерти и путь за игру", "armoralert", "Предупредит о сломе брони", "theme", "Основной цвет оформления", "glass", "Стеклянный стиль панелей", "guisounds", "Звуки нажатий в меню", "lang", "Язык настроек", "globals", "Размер и фон HUD, частицы");
        fill((m, v) -> m.icon = v, "stopwatch", "bars", "session", "bars", "armoralert", "bars", "near", "target", "crosshair", "target", "zoom", "target", "cursor", "target", "aspect", "eye", "selftag", "eye", "freelook", "eye", "bright", "eye", "animations", "eye", "block", "cube", "hitbox", "cube", "blockp", "cube", "itemphysics", "cube", "crystals", "cube", "crystalcolor", "cube", "customworld", "globe", "sky", "globe", "skyshader", "globe", "time", "globe", "weather", "globe", "atmosphere", "star", "fog", "globe", "wetfloor", "globe", "ambient", "star", "hitp", "star", "jump", "star", "kill", "star", "trail", "star", "totem", "star", "track", "star", "jumpcircle", "star", "wave", "star", "hitsound", "swords", "killsound", "swords", "mace", "swords", "swing", "swords", "damage", "swords", "bubbles", "swords", "fake", "person", "friends", "person", "name", "person", "cape", "person", "chinahat", "crown", "nimb", "crown", "dog", "heart", "hands", "pencil", "armor", "bars", "invhud", "bars", "coords", "bars", "potions", "heart", "keybinds", "pencil", "keystrokes", "pencil", "watermark", "crown", "targethud", "person", "pvpsafe", "heart", "highlighter", "star");
    }

    private static void fill(java.util.function.BiConsumer<Module, String> target, String... pairs) {
        for (int i = 0; i < pairs.length; i += 2) {
            for (Module m : ALL) if (m.id.equals(pairs[i])) target.accept(m, pairs[i + 1]);
        }
    }

    static boolean english() {
        return LANGUAGE.get("Язык").index() == 1;
    }
}
