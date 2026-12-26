package ru.veylance.client.util;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.resources.Identifier;

public final class UiFrameCopy {
    private static final int DOWNSAMPLE_FACTOR = 2;
    private static final RenderPipeline COPY_PIPELINE;
    private GpuTexture frameTexture;
    private GpuTextureView frameView;
    private TextureSetup textureSetup;

    public TextureSetup prepare(RenderTarget sourceTarget) {
        if (sourceTarget != null && sourceTarget.getColorTexture() != null) {
            int obj = Math.max(1, (sourceTarget.width + 2 - 1) / 2);
            int i = Math.max(1, (sourceTarget.height + 2 - 1) / 2);
            if (this.frameTexture != null
                && !this.frameTexture.isClosed()
                && this.frameTexture.getWidth(0) == obj
                && this.frameTexture.getHeight(0) == i
                && this.frameTexture.getFormat() == sourceTarget.getColorTexture().getFormat()) {
                return this.textureSetup;
            }

            GpuTexture frameTexture = this.frameTexture;
            GpuTextureView frameView = this.frameView;
            GpuDevice device = RenderSystem.getDevice();
            this.frameTexture = device.createTexture("UI game frame", 12, sourceTarget.getColorTexture().getFormat(), obj, i, 1, 1);
            this.frameView = device.createTextureView(this.frameTexture);
            this.textureSetup = TextureSetup.singleTexture(this.frameView, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            if (frameTexture != null) {
                RenderSystem.queueFencedTask(makeRunnable307(frameView, frameTexture));
            }

            return this.textureSetup;
        } else {
            return null;
        }
    }

    public void capture(RenderTarget sourceTarget) {
        if (this.frameTexture != null && sourceTarget != null && sourceTarget.getColorTextureView() != null) {
            CommandEncoder obj = RenderSystem.getDevice().createCommandEncoder();

            try (RenderPass renderPass = obj.createRenderPass(((Supplier)(() -> UiFrameCopy.readValue1167())), this.frameView, Optional.empty())) {
                renderPass.setPipeline(RenderSystem.getCompiledPipeline(COPY_PIPELINE));
                renderPass.setUniform("Sampler0", sourceTarget.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
                renderPass.draw(3, 1, 0, 0);
            }
        }
    }

    public void close() {
        if (this.frameTexture != null) {
            this.frameView.close();
            this.frameTexture.close();
            this.frameTexture = null;
            this.frameView = null;
            this.textureSetup = null;
        }
    }

    private static String lmb_capture_0() {
        return "UI game frame copy";
    }

    private static void lmb_prepare_0(GpuTextureView gpuTextureView, GpuTexture gpuTexture) {
        gpuTextureView.close();
        gpuTexture.close();
    }

    public static Runnable makeRunnable307(GpuTextureView gpuTextureView, GpuTexture gpuTexture) {
        return () -> { UiFrameCopy.writeValue883(gpuTextureView, gpuTexture); };
    }

    public static void writeValue883(GpuTextureView gpuTextureView, GpuTexture gpuTexture) {
        lmb_prepare_0(gpuTextureView, gpuTexture);
    }

    public static String readValue1167() {
        return lmb_capture_0();
    }

    static {
        Builder obj = RenderPipeline.builder();
        Identifier id = Identifier.fromNamespaceAndPath("veylance", "pipeline/ui_copy");
        Builder builder2 = obj.withLocation(id);
        Identifier id2 = Identifier.fromNamespaceAndPath("veylance", "core/ui_blur");
        Builder builder3 = builder2.withVertexShader(id2);
        Identifier id3 = Identifier.fromNamespaceAndPath("veylance", "core/ui_copy");
        Builder builder4 = builder3.withFragmentShader(id3);
        BindGroupLayout sampleR0 = BindGroupLayouts.SAMPLER0;
        Builder builder5 = builder4.withBindGroupLayout(sampleR0);
        ColorTargetState colorTargetState = ColorTargetState.DEFAULT;
        Builder builder6 = builder5.withColorTargetState(colorTargetState);
        PrimitiveTopology triangles = PrimitiveTopology.TRIANGLES;
        RenderPipeline copyPipeline = builder6.withPrimitiveTopology(triangles).build();
        COPY_PIPELINE = copyPipeline;
    }

}
