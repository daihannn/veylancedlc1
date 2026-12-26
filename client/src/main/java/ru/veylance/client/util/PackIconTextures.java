package ru.veylance.client.util;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackMetadataResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.resources.IoSupplier;

public final class PackIconTextures {
    private static final Map iconsByPackId;

    private PackIconTextures() {
    }

    public static Identifier of(Pack pack) {
        return (Identifier)((java.util.Optional<?>)iconsByPackId.computeIfAbsent(pack.getId(), makeFunction23(pack))).orElse(null);
    }

    public static void clear() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft != null && minecraft.getTextureManager() != null) {
            TextureManager textureManager = minecraft.getTextureManager();

            for (Optional opt : (Iterable<Optional>)(Object)(iconsByPackId.values())) {
                Objects.requireNonNull(textureManager);
                opt.ifPresent(makeConsumer42(textureManager));
            }
        }

        iconsByPackId.clear();
    }

    private static Identifier load(Pack pack) {
        try (PackMetadataResources packMetadataResources = pack.openMetadata()) {
            IoSupplier rootResource = packMetadataResources.getRootResource("pack.png");
            if (rootResource == null) {
                return null;
            }

            try (InputStream inputStream = (InputStream)rootResource.get()) {
                NativeImage obj = NativeImage.read(inputStream);
                Identifier id = Identifier.fromNamespaceAndPath("veylance", "packs/icon_" + Integer.toHexString(pack.getId().hashCode()));
                Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(((Supplier)(() -> PackIconTextures.readValue10())), obj));
                return id;
            }
        } catch (Throwable err) {
            if (!(err instanceof LinkageError) && !(err instanceof Exception)) {
                throw Exceptions.rethrow(err);
            } else {
                return null;
            }
        }

    }

    private static String lmb_load_0() {
        return "Veylance pack icon";
    }

    private static Optional lmb_of_0(Pack pack, String str) {
        return Optional.ofNullable(load(pack));
    }

    public static Function<String, Optional> makeFunction23(Pack pack) {
        return (_p0) -> PackIconTextures.readValue9(pack, (String)_p0);
    }

    public static Consumer<Identifier> makeConsumer42(TextureManager textureManager) {
        return (_p0) -> { textureManager.release((Identifier)_p0); };
    }

    public static Optional readValue9(Pack pack, String str) {
        return lmb_of_0(pack, str);
    }

    public static String readValue10() {
        return lmb_load_0();
    }

    static {
        HashMap iconsByPackId2 = new HashMap();
        iconsByPackId = iconsByPackId2;
    }

}
