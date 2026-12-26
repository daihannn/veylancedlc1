package zako.opt.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.FilterMode;
import java.util.function.Supplier;
import net.minecraft.client.renderer.texture.AbstractTexture;
import org.joml.Vector4f;

public class AtlasTexture extends AbstractTexture {
    public AtlasTexture(String label, int size) {
        GpuDevice device = RenderSystem.getDevice();
        this.texture = device.createTexture(makeSupplier31(label), 13, GpuFormat.RGBA8_UNORM, size, size, 1, 1);
        this.textureView = device.createTextureView(this.texture);
        this.sampler = RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST);
        device.createCommandEncoder().clearColorTexture(this.texture, new Vector4f(0.0F, 0.0F, 0.0F, 0.0F));
    }

    private static String lmb_new_0(String label) {
        return label;
    }

    public static Supplier<String> makeSupplier31(String str) {
        return () -> AtlasTexture.lmb_new_0(str);
    }

}
