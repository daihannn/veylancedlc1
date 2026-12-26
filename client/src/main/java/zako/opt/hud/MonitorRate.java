package zako.opt.hud;

import com.mojang.blaze3d.platform.Monitor;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MonitorRate {
    @Generated
    private static final Logger log = LoggerFactory.getLogger("zakoopt");
    private static long intervalNs = 6944444L;
    private static long nextCheck;

    public static long intervalNs(long now) {
        if (now >= nextCheck) {
            Monitor monitor = Minecraft.getInstance().getWindow().findBestMonitor();
            int hz = monitor != null ? Math.round(monitor.currentMode().getRefreshRate()) : 144;
            long interval = 1000000000L / Math.max(30, hz);
            intervalNs = interval;
            nextCheck = now + 1000000000L;
        }

        return intervalNs;
    }

    @Generated
    private MonitorRate() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
