package mihuil.visuals;

import net.minecraft.client.MinecraftClient;

/** То, что миксинам нужно знать о настройках. */
public final class Hooks {
    public static float stretch() {
        return Modules.ASPECT.on ? (float) Modules.ASPECT.num("Растяжение") : 1;
    }

    public static boolean hands() { return Modules.HANDS.on; }
    public static float hand(String axis) { return (float) Modules.HANDS.num(axis); }

    public static boolean fog() { return Modules.FOG.on; }
    public static float fogStart() { return (float) Modules.FOG.num("Начало"); }
    public static float fogEnd() { return (float) Modules.FOG.num("Конец"); }
    public static int fogColor() { return Modules.FOG.color(); }

    public static boolean sky() { return Modules.SKY.on; }
    public static int skyColor() { return Modules.SKY.color(); }

    public static String protect(String text) {
        if (!Modules.NAME.on || text == null) return text;
        String me = MinecraftClient.getInstance().getSession().getUsername();
        if (me.length() < 3 || !text.contains(me)) return text;
        return text.replace(me, Modules.NAME.get("Замена").display());
    }
}
