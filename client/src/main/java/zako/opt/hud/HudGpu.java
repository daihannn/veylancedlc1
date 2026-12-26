package zako.opt.hud;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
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
import org.joml.Vector4f;

public final class HudGpu {
    private static final RenderPipeline COMPOSITE = RenderPipeline.builder()
        .withBindGroupLayout(BindGroupLayouts.GLOBALS)
        .withLocation(Identifier.fromNamespaceAndPath("zakoopt", "pipeline/hud_composite"))
        .withVertexShader("core/screenquad")
        .withFragmentShader("core/blit_screen")
        .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
        .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA), GpuFormat.RGBA8_UNORM, 7))
        .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
        .build();
    private static final Vector4f CLEAR = new Vector4f(0.0F, 0.0F, 0.0F, 0.0F);

    public static boolean noScreen(Minecraft mc) {
        return mc.gui.screen() == null && mc.gui.overlay() == null;
    }

    public static RenderTarget mainTarget(Minecraft mc) {
        return mc.gameRenderer.mainRenderTarget();
    }

    public static TextureTarget createTarget(int w, int h) {
        return new TextureTarget("zakoopt hud", w, h, GpuFormat.RGBA8_UNORM, GpuFormat.D32_FLOAT);
    }

    public static void clear(TextureTarget target) {
        RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(target.getColorTexture(), CLEAR, target.getDepthTexture(), 0.0);
    }

    public static void composite(TextureTarget hud, RenderTarget main) {
        try (RenderPass pass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(
                    ((Supplier)(() -> HudGpu.lmb_composite_0())),
                    main.getColorTextureView(),
                    Optional.empty(),
                    main.hasDepth() ? main.getDepthTextureView() : null,
                    OptionalDouble.empty()
                )) {
            pass.setPipeline(RenderSystem.getCompiledPipeline(COMPOSITE));
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("InSampler", hud.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
            pass.draw(3, 1, 0, 0);
        }
    }

    @Generated
    private HudGpu() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static String lmb_composite_0() {
        return "zakoopt hud composite";
    }

}
