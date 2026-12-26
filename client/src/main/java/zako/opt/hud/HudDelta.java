package zako.opt.hud;

import lombok.Generated;

public final class HudDelta {
    private static float sinceRefresh;
    private static boolean spent = true;

    public static void idle() {
        spent = true;
    }

    public static void frame(boolean refresh, float delta) {
        sinceRefresh = (spent ? 0.0F : sinceRefresh) + delta;
        spent = refresh;
    }

    public static float sinceRefresh() {
        return sinceRefresh;
    }

    @Generated
    private HudDelta() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
