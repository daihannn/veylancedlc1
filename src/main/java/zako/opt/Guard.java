package zako.opt;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import lombok.Generated;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zako.opt.feature.Feature;
import zako.opt.feature.Features;

public final class Guard {
    @Generated
    private static final Logger log = LoggerFactory.getLogger("zakoopt");
    private static final boolean CRASH = Platform.isDevelopment() || Boolean.getBoolean("zakoopt.guard.crash");
    private static final Set<String> FAILED = ConcurrentHashMap.newKeySet();
    private static final List<Feature> UNTOLD = new CopyOnWriteArrayList<>();
    private static volatile boolean untold;

    public static void fail(Throwable t, String mixin, String method) {
        if (CRASH) {
            if (t instanceof RuntimeException) {
                throw (RuntimeException)t;
            } else {
                throw (Error)t;
            }
        } else {
            if (FAILED.add(mixin + "#" + method)) {
                String name = mixin.substring(mixin.indexOf(".mixin.") + ".mixin.".length());
                List<Feature> off = Features.all().stream().filter(makePredicate38(name)).toList();
                off.forEach(((Consumer)((_p0) -> { Guard.lmb_fail_1((Feature)_p0); })));
                log.error(
                    "{}.{} failed; {}",
                    name,
                    method,
                    off.isEmpty() ? "the call goes on without it" : "turned off until restart: " + off.stream().map(((Function)((_p0) -> ((Feature)_p0).key()))).toList(),
                    t
                );
                Stream stream2 = off.stream().filter(((Predicate)((_p0) -> Guard.lmb_fail_2((Feature)_p0))));
                List untold2 = UNTOLD;
                Objects.requireNonNull(UNTOLD);
                stream2.forEach(makeConsumer8(untold2));
                untold = true;
            }
        }
    }

    public static void tell() {
        if (untold && Chat.ready()) {
            untold = false;
            List<Feature> off = List.copyOf(UNTOLD);
            UNTOLD.removeAll(off);
            MutableComponent names = Component.empty();

            for (int i = 0; i < off.size(); i++) {
                if (i > 0) {
                    names.append(", ");
                }

                names.append(Component.translatable("zakoopt.option." + off.get(i).key()));
            }

            Chat.show(off.isEmpty() ? Component.translatable("zakoopt.guard.chat.other") : Component.translatable("zakoopt.guard.chat", names));
        }
    }

    public static List<String> lines() {
        List<String> broken = Features.all().stream().filter(((Predicate)((_p0) -> Guard.lmb_lines_0((Feature)_p0)))).map(((Function)((_p0) -> ((Feature)_p0).key()))).toList();
        return broken.isEmpty() ? List.of() : List.of("ZakoOpt errors, off until restart: " + String.join(", ", broken));
    }

    @Generated
    private Guard() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static boolean lmb_lines_0(Feature f) {
        return f.broken;
    }

    private static boolean lmb_fail_2(Feature f) {
        return !UNTOLD.contains(f);
    }

    private static void lmb_fail_1(Feature f) {
        f.broken = true;
    }

    private static boolean lmb_fail_0(String name, Feature f) {
        return Arrays.asList(f.data().mixins()).contains(name);
    }

    public static Predicate<Feature> makePredicate38(String str) {
        return (_p0) -> Guard.lmb_fail_0(str, (Feature)_p0);
    }

    public static Consumer<Feature> makeConsumer8(List list) {
        return (_p0) -> { list.add((Feature)_p0); };
    }

}
