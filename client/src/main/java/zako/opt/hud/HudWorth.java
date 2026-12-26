package zako.opt.hud;

import java.lang.StackWalker.Option;
import java.lang.StackWalker.StackFrame;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zako.opt.Mods;

public final class HudWorth {
    @Generated
    private static final Logger log = LoggerFactory.getLogger("zakoopt");
    private static final double OFF_BELOW = 1.5;
    private static final double ON_ABOVE = 2.0;
    private static double frameNs;
    private static long last;
    private static boolean worth = true;
    private static boolean mainSwapped;
    private static String swappedBy;

    public static boolean update(long now, long refreshNs) {
        long dt = now - last;
        last = now;
        if (dt > 0L && dt < 1000000000L) {
            frameNs = frameNs == 0.0 ? dt : frameNs * 0.95 + dt * 0.05;
        }

        double framesPerRefresh = frameNs == 0.0 ? 2.0 : refreshNs / frameNs;
        if (worth ? framesPerRefresh < 1.5 : framesPerRefresh > 2.0) {
            worth = !worth;
        }

        return worth;
    }

    public static void mainSwapped(Object target) {
        if (!mainSwapped) {
            mainSwapped = true;
            swappedBy = Mods.owner(target.getClass());
            if (swappedBy != null) {
                log.warn("HUD cache turned off: {} swaps the main render target while the HUD draws", swappedBy);
            } else {
                String suspect = (String)StackWalker.getInstance(Option.RETAIN_CLASS_REFERENCE).walk(((Function)((_p0) -> HudWorth.lmb_mainSwapped_0((Stream)_p0))));
                log.warn(
                    "HUD cache turned off: another mod swaps the main render target while the HUD draws{}",
                    suspect == null ? "" : " (possibly " + suspect + ")"
                );
            }
        }
    }

    @Generated
    private HudWorth() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    @Generated
    public static boolean isWorth() {
        return worth;
    }

    @Generated
    public static boolean isMainSwapped() {
        return mainSwapped;
    }

    @Generated
    public static String getSwappedBy() {
        return swappedBy;
    }

    private static String lmb_mainSwapped_0(Stream frames) {
        return (String)(frames.map(((Function)((_p0) -> Mods.owner((StackFrame)_p0)))).filter(((Predicate)((_p0) -> Objects.nonNull((String)_p0)))).findFirst().orElse(null));
    }

}
