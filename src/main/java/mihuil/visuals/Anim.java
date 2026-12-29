package mihuil.visuals;

import java.util.HashMap;
import java.util.Map;

/** Плавные переходы: значение догоняет цель с одной скоростью при любом FPS. */
final class Anim {
    private static final class State {
        float value;
        long time;
    }

    private static final Map<Object, State> STATES = new HashMap<>();

    static boolean on() {
        return Modules.GLOBALS.get("Плавность").index() == 0;
    }

    static float to(Object key, float target) {
        return to(key, target, target, 14);
    }

    static float to(Object key, float target, float start, float speed) {
        long now = System.nanoTime();
        State s = STATES.get(key);
        if (s == null) {
            s = new State();
            s.value = start;
            s.time = now;
            STATES.put(key, s);
        }
        float dt = Math.min(0.1f, (now - s.time) / 1e9f);
        s.time = now;
        if (!on()) return s.value = target;
        s.value += (target - s.value) * (float) (1 - Math.exp(-dt * speed * Modules.GLOBALS.num("Скорость анимаций")));
        if (Math.abs(target - s.value) < 0.001f) s.value = target;
        return s.value;
    }

    static void reset(Object key) {
        STATES.remove(key);
    }

    /** Плавное начало с замедлением в конце за ms миллисекунд. */
    static float appear(long born, int ms) {
        if (!on()) return 1;
        float t = Math.min(1, (System.currentTimeMillis() - born) * (float) Modules.GLOBALS.num("Скорость анимаций") / ms);
        return 1 - (1 - t) * (1 - t) * (1 - t);
    }
}
