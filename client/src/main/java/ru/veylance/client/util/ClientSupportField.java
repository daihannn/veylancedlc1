package ru.veylance.client.util;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import java.util.function.Supplier;
import net.minecraft.client.renderer.texture.DynamicTexture;

public final class ClientSupportField extends DynamicTexture {
    public ClientSupportField() {
        super(LambdaAdapterCallback5.INSTANCE, 128, 72, false);
        this.sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
    }

    private static String lmb_new_0() {
        return "Veylance splash backdrop";
    }

    public static String readValue914() {
        return lmb_new_0();
    }
}
