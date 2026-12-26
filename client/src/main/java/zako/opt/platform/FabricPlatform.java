package zako.opt.platform;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModOrigin.Kind;

public final class FabricPlatform implements Loader {
    private final FabricLoader loader = FabricLoader.getInstance();

    @Override
    public boolean isModLoaded(String id) {
        return this.loader.isModLoaded(id);
    }

    @Override
    public Path configDir() {
        return this.loader.getConfigDir();
    }

    @Override
    public boolean isDevelopment() {
        return this.loader.isDevelopmentEnvironment();
    }

    @Override
    public String version(String id) {
        return (String)this.loader.getModContainer(id).map(((Function)((_p0) -> FabricPlatform.lmb_version_0((ModContainer)_p0)))).orElse(null);
    }

    @Override
    public String name(String id) {
        return (String)this.loader.getModContainer(id).map(((Function)((_p0) -> FabricPlatform.lmb_name_0((ModContainer)_p0)))).orElse(null);
    }

    @Override
    public String root(String id) {
        Optional<ModContainer> mod = this.loader.getModContainer(id);
        if (mod.isEmpty()) {
            return id;
        }

        ModContainer top = mod.get();

        for (Optional<ModContainer> parent = top.getContainingMod(); parent.isPresent(); parent = top.getContainingMod()) {
            top = parent.get();
        }

        return top.getMetadata().getId();
    }

    @Override
    public Map<Path, String> paths() {
        Map<Path, String> paths = new HashMap<>();

        for (ModContainer mod : this.loader.getAllMods()) {
            if (mod.getOrigin().getKind() == Kind.PATH) {
                for (Path path : mod.getOrigin().getPaths()) {
                    paths.put(path.toAbsolutePath().normalize(), mod.getMetadata().getId());
                }
            }
        }

        return paths;
    }

    private static String lmb_name_0(ModContainer mod) {
        return mod.getMetadata().getName();
    }

    private static String lmb_version_0(ModContainer mod) {
        return mod.getMetadata().getVersion().getFriendlyString();
    }

}
