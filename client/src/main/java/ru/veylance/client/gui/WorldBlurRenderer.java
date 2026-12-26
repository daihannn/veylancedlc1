package ru.veylance.client.gui;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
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
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;

public final class WorldBlurRenderer {
    public static final Identifier TEXTURE_ID;
    private static final int DOWNSAMPLE_FACTOR = 4;
    private static final RenderPipeline downsamplePipeline;
    private static final RenderPipeline horizontalPipeline;
    private static final RenderPipeline verticalPipeline;
    private static GpuTexture horizontalTexture;
    private static GpuTexture blurredTexture;
    private static GpuTexture downsampleTexture;
    private static GpuTextureView horizontalView;
    private static GpuTextureView blurredView;
    private static GpuTextureView downsampleView;
    private static WorldBlurRenderer.Texture registeredTexture;
    private static boolean requested;
    private static boolean ready;
    private static long lastRenderNanos;

    private WorldBlurRenderer() {
    }

    public static void request() {
        requested = true;
    }

    public static long lastRenderNanos() {
        return lastRenderNanos;
    }

    public static GpuTextureView view() {
        return ready ? blurredView : null;
    }

    public static boolean ready() {
        return ready;
    }

    public static void renderRequested() {
        if (requested) {
            requested = false;
            RenderTarget renderTarget = Minecraft.getInstance().gameRenderer.mainRenderTarget();
            if (renderTarget != null && renderTarget.getColorTextureView() != null && prepareTextures(renderTarget)) {
                CommandEncoder obj = RenderSystem.getDevice().createCommandEncoder();
                drawPass(obj, downsamplePipeline, renderTarget.getColorTextureView(), downsampleView);
                drawPass(obj, horizontalPipeline, downsampleView, horizontalView);
                drawPass(obj, verticalPipeline, horizontalView, blurredView);
                ready = true;
                lastRenderNanos = System.nanoTime();
            }
        }
    }

    private static boolean prepareTextures(RenderTarget target) {
        int obj = Math.max(1, (target.width + 4 - 1) / 4);
        int i = Math.max(1, (target.height + 4 - 1) / 4);
        if (blurredTexture != null
            && !blurredTexture.isClosed()
            && blurredTexture.getWidth(0) == obj
            && blurredTexture.getHeight(0) == i
            && blurredTexture.getFormat() == target.getColorTexture().getFormat()) {
            return true;
        }

        GpuTexture horizontalTexture2 = horizontalTexture;
        GpuTexture blurredTexture2 = blurredTexture;
        GpuTexture downsampleTexture2 = downsampleTexture;
        GpuTextureView horizontalView2 = horizontalView;
        GpuTextureView blurredView2 = blurredView;
        GpuTextureView downsampleView2 = downsampleView;
        GpuDevice device = RenderSystem.getDevice();
        GpuFormat format = target.getColorTexture().getFormat();
        downsampleTexture = device.createTexture("Veylance world blur down", 12, format, obj, i, 1, 1);
        downsampleView = device.createTextureView(downsampleTexture);
        horizontalTexture = device.createTexture("Veylance world blur horizontal", 12, format, obj, i, 1, 1);
        blurredTexture = device.createTexture("Veylance world blur", 12, format, obj, i, 1, 1);
        horizontalView = device.createTextureView(horizontalTexture);
        blurredView = device.createTextureView(blurredTexture);
        if (registeredTexture == null) {
            registeredTexture = new WorldBlurRenderer.Texture();
            Minecraft.getInstance().getTextureManager().register(TEXTURE_ID, registeredTexture);
        }

        registeredTexture.use(blurredTexture, blurredView);
        ready = false;
        if (blurredTexture2 != null) {
            RenderSystem.queueFencedTask(
                makeRunnable120(horizontalView2, blurredView2, horizontalTexture2, blurredTexture2, downsampleView2, downsampleTexture2)
            );
        }

        return true;
    }

    private static void drawPass(CommandEncoder encoder, RenderPipeline pipeline, GpuTextureView source, GpuTextureView destination) {
        try (RenderPass renderPass = encoder.createRenderPass(((Supplier)(() -> WorldBlurRenderer.readValue754())), destination, Optional.empty())) {
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(pipeline));
            renderPass.setUniform("Sampler0", source, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            renderPass.draw(3, 1, 0, 0);
        }
    }

    private static RenderPipeline createPipeline(String pass) {
        return RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath("veylance", "pipeline/world_blur_" + pass))
            .withVertexShader(Identifier.fromNamespaceAndPath("veylance", "core/ui_blur"))
            .withFragmentShader(Identifier.fromNamespaceAndPath("veylance", "core/world_blur_" + pass))
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withColorTargetState(ColorTargetState.DEFAULT)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .build();
    }

    private static String lmb_pass_0() {
        return "Veylance world blur";
    }

    private static void lmb_prepare_0(GpuTextureView gpuTextureView, GpuTextureView gpuTextureView2, GpuTexture gpuTexture, GpuTexture gpuTexture2, GpuTextureView gpuTextureView3, GpuTexture gpuTexture3) {
        gpuTextureView.close();
        gpuTextureView2.close();
        gpuTexture.close();
        gpuTexture2.close();
        if (gpuTextureView3 != null) {
            gpuTextureView3.close();
        }

        if (gpuTexture3 != null) {
            gpuTexture3.close();
        }
    }

    public static Runnable makeRunnable120(
        GpuTextureView gpuTextureView, GpuTextureView gpuTextureView2, GpuTexture gpuTexture, GpuTexture gpuTexture2, GpuTextureView gpuTextureView3, GpuTexture gpuTexture3
    ) {
        return () -> { WorldBlurRenderer.writeValue490(gpuTextureView, gpuTextureView2, gpuTexture, gpuTexture2, gpuTextureView3, gpuTexture3); };
    }

    public static void writeValue490(GpuTextureView gpuTextureView, GpuTextureView gpuTextureView2, GpuTexture gpuTexture, GpuTexture gpuTexture2, GpuTextureView gpuTextureView3, GpuTexture gpuTexture3) {
        lmb_prepare_0(gpuTextureView, gpuTextureView2, gpuTexture, gpuTexture2, gpuTextureView3, gpuTexture3);
    }

    public static String readValue754() {
        return lmb_pass_0();
    }

    static {
        Identifier textureId = Identifier.fromNamespaceAndPath("veylance", "world_blur");
        TEXTURE_ID = textureId;
        RenderPipeline downsamplePipeline2 = createPipeline("down");
        downsamplePipeline = downsamplePipeline2;
        RenderPipeline horizontalPipeline2 = createPipeline("horizontal");
        horizontalPipeline = horizontalPipeline2;
        RenderPipeline verticalPipeline2 = createPipeline("vertical");
        verticalPipeline = verticalPipeline2;
    }

    public static final class Texture extends AbstractTexture {
        public Texture() {
            this.sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        }

        public void use(GpuTexture gpuTexture, GpuTextureView gpuTextureView) {
            this.texture = gpuTexture;
            this.textureView = gpuTextureView;
        }

        @Override
        public void close() {
        }
    }
}
