package zako.opt.gl;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.FilterMode;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Supplier;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.resources.Identifier;
import zako.opt.mixin.gl.GameRendererScaleAccessor;

public final class ScaleGpu {
    private static final RenderPipeline UPSCALE = RenderPipeline.builder()
        .withBindGroupLayout(BindGroupLayouts.GLOBALS)
        .withLocation(Identifier.fromNamespaceAndPath("zakoopt", "pipeline/render_scale"))
        .withVertexShader("core/screenquad")
        .withFragmentShader(Identifier.fromNamespaceAndPath("zakoopt", "core/render_scale_vk"))
        .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
        .withColorTargetState(ColorTargetState.DEFAULT)
        .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
        .build();

    public static boolean ready() {
        return RenderSystem.getCompiledPipeline(UPSCALE) != null;
    }

    public static TextureTarget createTarget(int w, int h) {
        return new TextureTarget("zakoopt render scale", w, h, GpuFormat.RGBA8_UNORM, GpuFormat.D32_FLOAT);
    }

    public static void fitAlongside(Minecraft mc, int w, int h) {
        RenderScale.fit(((GameRendererScaleAccessor)mc.gameRenderer).zakoopt$hud3DTarget(), w, h);
    }

    public static void upscale(TextureTarget low, RenderTarget main) {
        try (RenderPass pass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(((Supplier)(() -> ScaleGpu.lmb_upscale_0())), main.getColorTextureView(), Optional.empty(), null, OptionalDouble.empty())) {
            pass.setPipeline(RenderSystem.getCompiledPipeline(UPSCALE));
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("InSampler", low.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            pass.draw(3, 1, 0, 0);
        }
    }

    @Generated
    private ScaleGpu() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static String lmb_upscale_0() {
        return "zakoopt render scale";
    }

}
