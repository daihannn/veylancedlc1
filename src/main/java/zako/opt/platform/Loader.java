package zako.opt.platform;

import java.nio.file.Path;
import java.util.Map;

public interface Loader {
    boolean isModLoaded(String str);

    Path configDir();

    boolean isDevelopment();

    String version(String str);

    String name(String str);

    String root(String str);

    Map<Path, String> paths();
}
