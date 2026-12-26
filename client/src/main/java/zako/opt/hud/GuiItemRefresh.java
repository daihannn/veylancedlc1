package zako.opt.hud;

import lombok.Generated;
import zako.opt.feature.Features;

public final class GuiItemRefresh {
    private static long last;
    private static boolean refresh = true;

    public static void decide() {
        long now = System.nanoTime();
        refresh = !Features.GUI_ANIMATED_ITEMS.on || HudCache.active() || now - last >= MonitorRate.intervalNs(now);
        if (refresh) {
            last = now;
        }
    }

    public static boolean refresh() {
        return refresh;
    }

    @Generated
    private GuiItemRefresh() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
