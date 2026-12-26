package zako.opt;

import java.nio.file.Path;
import lombok.Generated;
import ru.veylance.client.util.Exceptions;
import zako.opt.platform.FabricPlatform;
import zako.opt.platform.Loader;

public final class Platform {
    private static final Loader LOADER = Platform.class.getClassLoader().getResource("net/fabricmc/loader/api/FabricLoader.class") != null
        ? new FabricPlatform()
        : neoForge();

    private static Loader neoForge() {
        try {
            try {
                return (Loader)Class.forName("zako.opt.platform.NeoPlatform").getDeclaredConstructor().newInstance();
            } catch (Throwable failure) {
                if (failure instanceof ReflectiveOperationException reflectiveOperationException) {
                    throw new IllegalStateException("ZakoOpt: no supported mod loader (Fabric) found", reflectiveOperationException);
                } else {
                    throw Exceptions.rethrow(failure);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Loader loader() {
        return LOADER;
    }

    public static boolean isModLoaded(String id) {
        return LOADER.isModLoaded(id);
    }

    public static Path configDir() {
        return LOADER.configDir();
    }

    public static boolean isDevelopment() {
        return LOADER.isDevelopment();
    }

    @Generated
    private Platform() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
