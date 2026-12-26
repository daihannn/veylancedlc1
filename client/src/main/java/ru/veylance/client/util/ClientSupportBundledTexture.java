package ru.veylance.client.util;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.renderer.texture.MipmapStrategy;
import net.minecraft.client.renderer.texture.ReloadableTexture;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

public final class ClientSupportBundledTexture extends ReloadableTexture {
    public ClientSupportBundledTexture(Identifier id) {
        super(id);
    }

    @Override
    public TextureContents loadContents(ResourceManager resourceManager) throws IOException {
        String obj = "/assets/" + this.resourceId().getNamespace() + "/" + this.resourceId().getPath();

        try (InputStream inputStream = UiComponent3.class.getResourceAsStream(obj)) {
            if (inputStream == null) {
                throw Exceptions.rethrow(new IOException("Missing " + obj));
            } else {
                return new TextureContents(NativeImage.read(inputStream), new TextureMetadataSection(true, true, MipmapStrategy.MEAN, 0.0F));
            }
        }

    }
}
