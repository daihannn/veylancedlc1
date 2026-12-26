package ru.veylance.client.gui;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout.Builder;
import com.mojang.renderpearl.api.textures.FilterMode;
import java.nio.ByteBuffer;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.veylance.mixin.GameRendererAccessor;

public final class TargetScanRenderer {
    private static final Logger LOGGER;
    private static final int UNIFORM_BYTES = 256;
    private static final int BUFFER_COUNT = 8;
    private static final BindGroupLayout uniformLayout;
    private static final RenderPipeline renderPipeline22;
    private static final RenderPipeline renderPipeline23;
    private static final GpuBuffer[] uniformBuffers;
    private static int nextUniformBuffer;
    private static ByteBuffer uniformScratch;
    private static boolean pipelineFailed;
    private static boolean requested;
    private static double targetX;
    private static double targetY;
    private static double targetZ;
    private static float ratio1712;
    private static float ratio1713;
    private static float ratio1714;
    private static float opacity;
    private static float ratio1715;
    private static float ratio1716;
    private static int firstRgb;
    private static int secondRgb;

    private static RenderPipeline createPipeline(String name, BlendFunction blendFunction) {
        return RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath("veylance", "pipeline/target_scan_" + name))
            .withVertexShader(Identifier.fromNamespaceAndPath("veylance", "core/ui_blur"))
            .withFragmentShader(Identifier.fromNamespaceAndPath("veylance", "core/target_scan"))
            .withBindGroupLayout(uniformLayout)
            .withColorTargetState(new ColorTargetState(blendFunction))
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .build();
    }

    private TargetScanRenderer() {
    }

    public static void process409(double d, double d2, double d3, float f, float f2, float f3, float f4, float f5, int i, int i2, float f6) {
        targetX = d;
        targetY = d2;
        targetZ = d3;
        ratio1712 = f;
        ratio1713 = f2;
        ratio1714 = f3;
        opacity = f4;
        ratio1715 = f5;
        firstRgb = i;
        secondRgb = i2;
        ratio1716 = f6;
        requested = true;
    }

    public static void renderRequested() {
        if (requested) {
            requested = false;
            if (!pipelineFailed && !(opacity <= 0.004F)) {
                Minecraft minecraft = Minecraft.getInstance();
                RenderTarget renderTarget = minecraft.gameRenderer.mainRenderTarget();
                if (minecraft.level != null && renderTarget != null && renderTarget.getColorTextureView() != null && renderTarget.getDepthTextureView() != null) {
                    GameRenderState obj = minecraft.gameRenderer.gameRenderState();
                    CameraRenderState cameraRenderState = obj.levelRenderState.cameraRenderState;
                    if (cameraRenderState.initialized) {
                        PoseStack poseStack = new PoseStack();
                        GameRendererAccessor gameRenderer = (GameRendererAccessor)minecraft.gameRenderer;
                        gameRenderer.veylance$bobHurt(cameraRenderState, poseStack);
                        if (obj.optionsRenderState.bobView) {
                            gameRenderer.veylance$bobView(cameraRenderState, poseStack);
                        }

                        Matrix4f obj2 = new Matrix4f(cameraRenderState.projectionMatrix).mul(poseStack.last().pose()).invert();
                        Matrix4f matrix = new Matrix4f(cameraRenderState.viewRotationMatrix).invert();
                        boolean zZeroToOne = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne();

                        CompiledRenderPipeline compiledRenderPipeline;
                        CompiledRenderPipeline compiledRenderPipeline2;
                        try {
                            compiledRenderPipeline = RenderSystem.getCompiledPipeline(renderPipeline22);
                            compiledRenderPipeline2 = RenderSystem.getCompiledPipeline(renderPipeline23);
                        } catch (RuntimeException failure) {
                            pipelineFailed = true;
                            LOGGER.warn("Target scan pipeline unavailable", failure);
                            return;
                        }

                        if (uniformScratch == null) {
                            uniformScratch = MemoryUtil.memAlloc(256);
                        }

                        GpuDevice device = RenderSystem.getDevice();
                        CommandEncoder commandEncoder = device.createCommandEncoder();

                        for (int i = 0; i < 2; i++) {
                            uniformScratch.clear();
                            writeMatrix(uniformScratch, matrix);
                            writeMatrix(uniformScratch, obj2);
                            uniformScratch.putFloat(zZeroToOne ? 1.0F : 0.0F).putFloat(0.0F).putFloat(0.0F).putFloat(0.0F);
                            uniformScratch.putFloat((float)(targetX - cameraRenderState.pos.x))
                                .putFloat((float)(targetY - cameraRenderState.pos.y))
                                .putFloat((float)(targetZ - cameraRenderState.pos.z))
                                .putFloat(ratio1713);
                            writeRgb(uniformScratch, firstRgb).putFloat(ratio1712);
                            writeRgb(uniformScratch, secondRgb).putFloat(ratio1714);
                            uniformScratch.putFloat(opacity).putFloat(ratio1715).putFloat(i).putFloat(ratio1716);
                            uniformScratch.flip();
                            int nextUniformBuffer2 = nextUniformBuffer;
                            nextUniformBuffer = (nextUniformBuffer + 1) % 8;
                            if (uniformBuffers[nextUniformBuffer2] == null) {
                                uniformBuffers[nextUniformBuffer2] = device.createBuffer(((Supplier)(() -> TargetScanRenderer.readValue730())), 136, 256L);
                            }

                            commandEncoder.writeToBuffer(uniformBuffers[nextUniformBuffer2].slice(0L, uniformScratch.remaining()), uniformScratch);

                            try (RenderPass renderPass = commandEncoder.createRenderPass(((Supplier)(() -> TargetScanRenderer.readValue731())), renderTarget.getColorTextureView(), Optional.empty())) {
                                renderPass.setPipeline(i == 0 ? compiledRenderPipeline : compiledRenderPipeline2);
                                renderPass.setUniform("TargetScanData", uniformBuffers[nextUniformBuffer2]);
                                renderPass.setUniform("DepthSampler", renderTarget.getDepthTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
                                renderPass.draw(3, 1, 0, 0);
                            }
                        }
                    }
                }
            }
        }
    }

    private static ByteBuffer writeRgb(ByteBuffer buffer, int rgb) {
        return buffer.putFloat((rgb >> 16 & 0xFF) / 255.0F).putFloat((rgb >> 8 & 0xFF) / 255.0F).putFloat((rgb & 0xFF) / 255.0F);
    }

    private static void writeMatrix(ByteBuffer buffer, Matrix4f matrix) {
        buffer.putFloat(matrix.m00()).putFloat(matrix.m01()).putFloat(matrix.m02()).putFloat(matrix.m03());
        buffer.putFloat(matrix.m10()).putFloat(matrix.m11()).putFloat(matrix.m12()).putFloat(matrix.m13());
        buffer.putFloat(matrix.m20()).putFloat(matrix.m21()).putFloat(matrix.m22()).putFloat(matrix.m23());
        buffer.putFloat(matrix.m30()).putFloat(matrix.m31()).putFloat(matrix.m32()).putFloat(matrix.m33());
    }

    private static String lmb_render_1() {
        return "Veylance target scan";
    }

    private static String lmb_render_0() {
        return "Veylance target scan uniforms";
    }

    public static String readValue730() {
        return lmb_render_0();
    }

    public static String readValue731() {
        return lmb_render_1();
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/targetscan");
        LOGGER = logger;
        Builder builder2 = BindGroupLayout.builder();
        UniformType uniformBuffer = UniformType.UNIFORM_BUFFER;
        Builder builder3 = builder2.withUniform("TargetScanData", uniformBuffer);
        UniformType combinedImageSampler = UniformType.COMBINED_IMAGE_SAMPLER;
        BindGroupLayout uniformLayout2 = builder3.withUniform("DepthSampler", combinedImageSampler).build();
        uniformLayout = uniformLayout2;
        BlendFactor dstColor = BlendFactor.DST_COLOR;
        BlendFactor one = BlendFactor.ONE;
        BlendFactor zero = BlendFactor.ZERO;
        BlendFactor one2 = BlendFactor.ONE;
        BlendFunction blendFunction = new BlendFunction(dstColor, one, zero, one2);
        RenderPipeline renderPipeline = createPipeline("light", blendFunction);
        renderPipeline22 = renderPipeline;
        BlendFactor one3 = BlendFactor.ONE;
        BlendFactor one4 = BlendFactor.ONE;
        BlendFactor zero2 = BlendFactor.ZERO;
        BlendFactor one5 = BlendFactor.ONE;
        BlendFunction blendFunction2 = new BlendFunction(one3, one4, zero2, one5);
        RenderPipeline renderPipeline2 = createPipeline("glow", blendFunction2);
        renderPipeline23 = renderPipeline2;
        GpuBuffer[] uniformBuffers2 = new GpuBuffer[8];
        uniformBuffers = uniformBuffers2;
    }

}
