package ru.veylance.client.util;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.resources.Identifier;

public final class UiBackdropBlur {
    private static final int DOWNSAMPLE_FACTOR = 8;
    private static final RenderPipeline DOWNSAMPLE_PIPELINE;
    private static final RenderPipeline HORIZONTAL_PIPELINE;
    private static final RenderPipeline VERTICAL_PIPELINE;
    private GpuTexture downsampleTexture;
    private GpuTexture horizontalTexture;
    private GpuTexture backdropTexture;
    private GpuTextureView downsampleView;
    private GpuTextureView horizontalView;
    private GpuTextureView backdropView;
    private TextureSetup textureSetup;

    public TextureSetup prepare(RenderTarget sourceTarget) {
        if (sourceTarget != null && sourceTarget.getColorTexture() != null) {
            int obj = Math.max(1, (sourceTarget.width + 8 - 1) / 8);
            int i = Math.max(1, (sourceTarget.height + 8 - 1) / 8);
            if (this.backdropTexture != null
                && !this.backdropTexture.isClosed()
                && this.backdropTexture.getWidth(0) == obj
                && this.backdropTexture.getHeight(0) == i
                && this.backdropTexture.getFormat() == sourceTarget.getColorTexture().getFormat()) {
                return this.textureSetup;
            }

            GpuTexture downsampleTexture = this.downsampleTexture;
            GpuTexture horizontalTexture = this.horizontalTexture;
            GpuTexture backdropTexture = this.backdropTexture;
            GpuTextureView downsampleView = this.downsampleView;
            GpuTextureView horizontalView = this.horizontalView;
            GpuTextureView backdropView = this.backdropView;
            GpuDevice device = RenderSystem.getDevice();
            this.downsampleTexture = device.createTexture("UI blur down", 12, sourceTarget.getColorTexture().getFormat(), obj, i, 1, 1);
            this.horizontalTexture = device.createTexture("UI blur horizontal", 12, sourceTarget.getColorTexture().getFormat(), obj, i, 1, 1);
            this.backdropTexture = device.createTexture("UI blur backdrop", 12, sourceTarget.getColorTexture().getFormat(), obj, i, 1, 1);
            this.downsampleView = device.createTextureView(this.downsampleTexture);
            this.horizontalView = device.createTextureView(this.horizontalTexture);
            this.backdropView = device.createTextureView(this.backdropTexture);
            this.textureSetup = TextureSetup.singleTexture(this.backdropView, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            if (backdropTexture != null) {
                RenderSystem.queueFencedTask(
                    makeRunnable6(downsampleView, horizontalView, backdropView, downsampleTexture, horizontalTexture, backdropTexture)
                );
            }

            return this.textureSetup;
        } else {
            return null;
        }
    }

    public void capture(RenderTarget sourceTarget) {
        if (this.backdropTexture != null && sourceTarget != null && sourceTarget.getColorTextureView() != null) {
            CommandEncoder obj = RenderSystem.getDevice().createCommandEncoder();
            renderPass(obj, DOWNSAMPLE_PIPELINE, sourceTarget.getColorTextureView(), this.downsampleView);
            renderPass(obj, HORIZONTAL_PIPELINE, this.downsampleView, this.horizontalView);
            renderPass(obj, VERTICAL_PIPELINE, this.horizontalView, this.backdropView);
        }
    }

    private static void renderPass(CommandEncoder encoder, RenderPipeline pipeline, GpuTextureView sourceView, GpuTextureView targetView) {
        try (RenderPass renderPass2 = encoder.createRenderPass(((Supplier)(() -> UiBackdropBlur.readValue227())), targetView, Optional.empty())) {
            renderPass2.setPipeline(RenderSystem.getCompiledPipeline(pipeline));
            renderPass2.setUniform("Sampler0", sourceView, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            renderPass2.draw(3, 1, 0, 0);
        }
    }

    private static RenderPipeline createPipeline(String passName) {
        return RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath("veylance", "pipeline/ui_blur_" + passName))
            .withVertexShader(Identifier.fromNamespaceAndPath("veylance", "core/ui_blur"))
            .withFragmentShader(Identifier.fromNamespaceAndPath("veylance", "core/ui_blur_" + passName))
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withColorTargetState(ColorTargetState.DEFAULT)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .build();
    }

    public void close() {
        if (this.backdropTexture != null) {
            this.downsampleView.close();
            this.horizontalView.close();
            this.backdropView.close();
            this.downsampleTexture.close();
            this.horizontalTexture.close();
            this.backdropTexture.close();
            this.downsampleTexture = null;
            this.horizontalTexture = null;
            this.backdropTexture = null;
            this.downsampleView = null;
            this.horizontalView = null;
            this.backdropView = null;
            this.textureSetup = null;
        }
    }

    private static String lmb_pass_0() {
        return "UI backdrop blur";
    }

    private static void lmb_prepare_0(GpuTextureView gpuTextureView, GpuTextureView gpuTextureView2, GpuTextureView gpuTextureView3, GpuTexture gpuTexture, GpuTexture gpuTexture2, GpuTexture gpuTexture3) {
        gpuTextureView.close();
        gpuTextureView2.close();
        gpuTextureView3.close();
        gpuTexture.close();
        gpuTexture2.close();
        gpuTexture3.close();
    }

    public static Runnable makeRunnable6(
        GpuTextureView gpuTextureView, GpuTextureView gpuTextureView2, GpuTextureView gpuTextureView3, GpuTexture gpuTexture, GpuTexture gpuTexture2, GpuTexture gpuTexture3
    ) {
        return () -> { UiBackdropBlur.writeValue144(gpuTextureView, gpuTextureView2, gpuTextureView3, gpuTexture, gpuTexture2, gpuTexture3); };
    }

    public static void writeValue144(GpuTextureView gpuTextureView, GpuTextureView gpuTextureView2, GpuTextureView gpuTextureView3, GpuTexture gpuTexture, GpuTexture gpuTexture2, GpuTexture gpuTexture3) {
        lmb_prepare_0(gpuTextureView, gpuTextureView2, gpuTextureView3, gpuTexture, gpuTexture2, gpuTexture3);
    }

    public static String readValue227() {
        return lmb_pass_0();
    }

    static {
        RenderPipeline downsamplePipeline = createPipeline("down");
        DOWNSAMPLE_PIPELINE = downsamplePipeline;
        RenderPipeline horizontalPipeline = createPipeline("horizontal");
        HORIZONTAL_PIPELINE = horizontalPipeline;
        RenderPipeline verticalPipeline = createPipeline("vertical");
        VERTICAL_PIPELINE = verticalPipeline;
    }

}
