package zako.opt;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import lombok.Generated;
import zako.opt.cpu.CorePin;
import zako.opt.feature.Features;
import zako.opt.gl.RingAutoTune;
import zako.opt.hud.HudWorth;

public final class DebugInfo {
    private static List<ZakoOptions.Toggle> available;
    public static final List<Supplier<List<String>>> EXTRA = new CopyOnWriteArrayList<>();

    public static List<String> lines() {
        List<String> lines = new ArrayList<>();
        lines.add(line());
        lines.addAll(Guard.lines());
        EXTRA.forEach(makeConsumer7(lines));
        return lines;
    }

    public static String line() {
        if (available == null) {
            available = ZakoOptions.GROUPS
                .stream()
                .<ZakoOptions.Option>flatMap((java.util.function.Function<ZakoOptions.Group, java.util.stream.Stream<ZakoOptions.Option>>)(java.util.function.Function<?, ?>)((Function)((_p0) -> DebugInfo.lmb_line_0((ZakoOptions.Group)_p0))))
                .filter(((Predicate)((_p0) -> DebugInfo.lmb_line_1((ZakoOptions.Option)_p0))))
                .map(((Function)((_p0) -> DebugInfo.lmb_line_2((ZakoOptions.Option)_p0))))
                .toList();
        }

        long on = available.stream().filter(((Predicate)((_p0) -> DebugInfo.lmb_line_3((ZakoOptions.Toggle)_p0)))).count();
        String ring = !Features.IMMEDIATE_RING.value
            ? "off"
            : (
                Features.IMMEDIATE_RING.forced()
                    ? (Features.IMMEDIATE_RING.on ? "on" : "off") + " (forced)"
                    : (ZakoOptConfig.RING_PRESENT ? RingAutoTune.status() : "n/a")
            );
        String hud = MixinPlugin.VULKAN
            ? "off (VulkanMod)"
            : (
                ZakoOptConfig.FOREIGN_HUD
                    ? "off (" + ZakoOptConfig.FOREIGN_HUD_MOD + ")"
                    : (
                        HudWorth.isMainSwapped()
                            ? "off (main target swapped by " + Objects.requireNonNullElse(HudWorth.getSwappedBy(), "another mod") + ")"
                            : (!Features.HUD_CACHE.value ? "off" : (HudWorth.isWorth() ? "on" : "idle (FPS too close to monitor rate)"))
                    )
            );
        return !ZakoOptConfig.enabled
            ? "ZakoOpt " + ZakoOptions.VERSION + ": off"
            : "ZakoOpt "
                + ZakoOptions.VERSION
                + ": "
                + on
                + "/"
                + available.size()
                + " on, ring "
                + ring
                + ", HUD cache "
                + hud
                + ", cores "
                + CorePin.status();
    }

    @Generated
    private DebugInfo() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static boolean lmb_line_3(ZakoOptions.Toggle t) {
        return t.get().get();
    }

    private static ZakoOptions.Toggle lmb_line_2(ZakoOptions.Option o) {
        return (ZakoOptions.Toggle)o;
    }

    private static boolean lmb_line_1(ZakoOptions.Option o) {
        return o instanceof ZakoOptions.Toggle && o.available();
    }

    private static Stream lmb_line_0(ZakoOptions.Group g) {
        return g.options().stream();
    }

    private static void lmb_lines_0(List lines, Supplier extra) {
        lines.addAll((Collection)extra.get());
    }

    public static Consumer<Supplier> makeConsumer7(List list) {
        return (_p0) -> { DebugInfo.lmb_lines_0(list, (Supplier)_p0); };
    }

}
