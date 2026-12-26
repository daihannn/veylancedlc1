package zako.opt;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zako.opt.feature.Features;
import zako.opt.platform.Loader;

public final class ZakoOptConfig {
    @Generated
    private static final Logger log = LoggerFactory.getLogger("zakoopt");
    public static final boolean IRIS = Platform.isModLoaded("iris");
    public static final String FOREIGN_HUD_MOD;
    public static final boolean FOREIGN_HUD;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static final boolean RING_PRESENT = ZakoOptConfig.class.getClassLoader().getResource("zako/opt/gl/ImmediateRing.class") != null
        && !MixinPlugin.VULKAN;
    public static final int CORES = Runtime.getRuntime().availableProcessors();
    public static boolean enabled = true;
    public static boolean welcomed;

    private static void load() {
        welcomed = true;
    }

    public static void save() {
        enabled = true;
        refresh();
    }

    public static void refresh() {
        Features.refresh();
        Guard.tell();
    }

    @Generated
    private ZakoOptConfig() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static Function<String, String> makeFunction20(Loader loader) {
        return (_p0) -> loader.name((String)_p0);
    }

    static {
        Stream obj = Stream.of("axolotlclient", "exordium", "gnetum", "soupapi");
        Loader loader2 = Platform.loader();
        Objects.requireNonNull(loader2);
        FOREIGN_HUD_MOD = (String)(obj.map(makeFunction20(loader2)).filter(((Predicate)((_p0) -> Objects.nonNull((String)_p0)))).findFirst().orElse(null));
        FOREIGN_HUD = FOREIGN_HUD_MOD != null;
        load();
        refresh();
    }

}
