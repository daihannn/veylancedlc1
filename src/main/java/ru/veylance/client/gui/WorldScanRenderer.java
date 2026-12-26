package ru.veylance.client.gui;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.visuals.ScanWorldModule;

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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.veylance.mixin.GameRendererAccessor;
import ru.veylance.client.util.RecordSupport;

public final class WorldScanRenderer {
    private static final Logger LOGGER;
    private static final int UNIFORM_BYTES = 256;
    private static final int BUFFER_COUNT = 16;
    private static final int MAX_SCANS = 12;
    private static final BindGroupLayout uniformLayout;
    private static final RenderPipeline scanPipeline;
    private static final List scans;
    private static final GpuBuffer[] uniformBuffers;
    private static int nextUniformBuffer;
    private static ByteBuffer uniformScratch;

    private WorldScanRenderer() {
    }

    public static void start(Vec3 centre) {
        if (centre != null) {
            if (scans.size() >= 12) {
                scans.removeFirst();
            }

            scans.add(new WorldScanRenderer.Scan(centre, System.currentTimeMillis()));
        }
    }

    public static void stop() {
        scans.clear();
    }

    public static void render() {
        ScanWorldModule scanWorldModule = (ScanWorldModule)ModuleRegistry.INSTANCE.getByClass(ScanWorldModule.class);
        if (scanWorldModule != null) {
            if (!scanWorldModule.isActive()) {
                scans.clear();
            } else {
                long obj = System.currentTimeMillis();
                float f = Math.max(0.001F, scanWorldModule.duration());
                scans.removeIf(makePredicate4(obj, f));
                Minecraft minecraft = Minecraft.getInstance();
                RenderTarget renderTarget = minecraft.gameRenderer.mainRenderTarget();
                if (!scans.isEmpty() && minecraft.level != null && renderTarget != null && renderTarget.getColorTextureView() != null && renderTarget.getDepthTextureView() != null) {
                    GameRenderState obj2 = minecraft.gameRenderer.gameRenderState();
                    CameraRenderState cameraRenderState = obj2.levelRenderState.cameraRenderState;
                    if (cameraRenderState.initialized) {
                        PoseStack poseStack = new PoseStack();
                        GameRendererAccessor gameRenderer = (GameRendererAccessor)minecraft.gameRenderer;
                        gameRenderer.veylance$bobHurt(cameraRenderState, poseStack);
                        if (obj2.optionsRenderState.bobView) {
                            gameRenderer.veylance$bobView(cameraRenderState, poseStack);
                        }

                        Matrix4f obj3 = new Matrix4f(cameraRenderState.projectionMatrix).mul(poseStack.last().pose()).invert();
                        Matrix4f matrix = new Matrix4f(cameraRenderState.viewRotationMatrix).invert();
                        boolean zZeroToOne = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne();
                        int i = scanWorldModule.color();
                        float f2 = (i >> 16 & 0xFF) / 255.0F;
                        float f3 = (i >> 8 & 0xFF) / 255.0F;
                        float f4 = (i & 0xFF) / 255.0F;
                        if (uniformScratch == null) {
                            uniformScratch = MemoryUtil.memAlloc(256);
                        }

                        CompiledRenderPipeline obj4;
                        try {
                            obj4 = RenderSystem.getCompiledPipeline(scanPipeline);
                        } catch (RuntimeException failure) {
                            scans.clear();
                            LOGGER.debug("Scan wave pipeline unavailable", failure);
                            return;
                        }

                        GpuDevice device = RenderSystem.getDevice();
                        CommandEncoder commandEncoder = device.createCommandEncoder();

                        for (WorldScanRenderer.Scan scan : (Iterable<WorldScanRenderer.Scan>)(Object)(scans)) {
                            float obj5 = (float)(obj - scan.start()) / 1000.0F / f;
                            float f5 = obj5 * scanWorldModule.radius();
                            float f6 = 1.0F;
                            if (obj5 >= 0.75F) {
                                float obj6 = Math.min(1.0F, (obj5 - 0.75F) / 0.25F);
                                f6 = (1.0F - obj6) * (1.0F - obj6);
                            }

                            uniformScratch.clear();
                            writeMatrix(uniformScratch, matrix);
                            writeMatrix(uniformScratch, obj3);
                            uniformScratch.putFloat((float)cameraRenderState.pos.x)
                                .putFloat((float)cameraRenderState.pos.y)
                                .putFloat((float)cameraRenderState.pos.z)
                                .putFloat(0.0F);
                            uniformScratch.putFloat((float)scan.centre().x)
                                .putFloat((float)scan.centre().y)
                                .putFloat((float)scan.centre().z)
                                .putFloat(f5);
                            uniformScratch.putFloat(f2).putFloat(f3).putFloat(f4).putFloat(1.0F);
                            uniformScratch.putFloat(renderTarget.width)
                                .putFloat(renderTarget.height)
                                .putFloat(scanWorldModule.width())
                                .putFloat((float)(obj % 1000000L) / 1000.0F);
                            uniformScratch.putFloat(f6).putFloat(zZeroToOne ? 1.0F : 0.0F).putFloat(scanWorldModule.mode()).putFloat(0.0F);
                            uniformScratch.flip();
                            int nextUniformBuffer2 = nextUniformBuffer;
                            nextUniformBuffer = (nextUniformBuffer + 1) % 16;
                            if (uniformBuffers[nextUniformBuffer2] == null) {
                                uniformBuffers[nextUniformBuffer2] = device.createBuffer(((Supplier)(() -> WorldScanRenderer.readValue282())), 136, 256L);
                            }

                            commandEncoder.writeToBuffer(uniformBuffers[nextUniformBuffer2].slice(0L, uniformScratch.remaining()), uniformScratch);

                            try (RenderPass renderPass = commandEncoder.createRenderPass(((Supplier)(() -> WorldScanRenderer.readValue283())), renderTarget.getColorTextureView(), Optional.empty())) {
                                renderPass.setPipeline(obj4);
                                renderPass.setUniform("ScanData", uniformBuffers[nextUniformBuffer2]);
                                renderPass.setUniform("DepthSampler", renderTarget.getDepthTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
                                renderPass.draw(3, 1, 0, 0);
                            }
                        }
                    }
                }
            }
        }
    }

    private static void writeMatrix(ByteBuffer buffer, Matrix4f matrix) {
        buffer.putFloat(matrix.m00()).putFloat(matrix.m01()).putFloat(matrix.m02()).putFloat(matrix.m03());
        buffer.putFloat(matrix.m10()).putFloat(matrix.m11()).putFloat(matrix.m12()).putFloat(matrix.m13());
        buffer.putFloat(matrix.m20()).putFloat(matrix.m21()).putFloat(matrix.m22()).putFloat(matrix.m23());
        buffer.putFloat(matrix.m30()).putFloat(matrix.m31()).putFloat(matrix.m32()).putFloat(matrix.m33());
    }

    private static String lmb_render_2() {
        return "Veylance scan world";
    }

    private static String lmb_render_1() {
        return "Veylance scan world uniforms";
    }

    private static boolean lmb_render_0(long l, float f, WorldScanRenderer.Scan scan) {
        return (float)(l - scan.start()) / 1000.0F > f;
    }

    public static Predicate<WorldScanRenderer.Scan> makePredicate4(long l, float f) {
        return (_p0) -> WorldScanRenderer.readValue281(l, f, (WorldScanRenderer.Scan)_p0);
    }

    public static boolean readValue281(long l, float f, WorldScanRenderer.Scan scan) {
        return lmb_render_0(l, f, scan);
    }

    public static String readValue282() {
        return lmb_render_1();
    }

    public static String readValue283() {
        return lmb_render_2();
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/scanworld");
        LOGGER = logger;
        Builder builder2 = BindGroupLayout.builder();
        UniformType uniformBuffer = UniformType.UNIFORM_BUFFER;
        Builder builder3 = builder2.withUniform("ScanData", uniformBuffer);
        UniformType combinedImageSampler = UniformType.COMBINED_IMAGE_SAMPLER;
        BindGroupLayout uniformLayout2 = builder3.withUniform("DepthSampler", combinedImageSampler).build();
        uniformLayout = uniformLayout2;
        com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder builder4 = RenderPipeline.builder();
        Identifier id = Identifier.fromNamespaceAndPath("veylance", "pipeline/scan_wave");
        com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder builder5 = builder4.withLocation(id);
        Identifier id2 = Identifier.fromNamespaceAndPath("veylance", "core/ui_blur");
        com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder builder6 = builder5.withVertexShader(id2);
        Identifier id3 = Identifier.fromNamespaceAndPath("veylance", "core/scan_wave");
        com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder builder7 = builder6.withFragmentShader(id3);
        BindGroupLayout uniformLayout3 = uniformLayout;
        com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder builder8 = builder7.withBindGroupLayout(uniformLayout3);
        BlendFactor one = BlendFactor.ONE;
        BlendFactor one2 = BlendFactor.ONE;
        BlendFactor zero = BlendFactor.ZERO;
        BlendFactor one3 = BlendFactor.ONE;
        BlendFunction blendFunction = new BlendFunction(one, one2, zero, one3);
        ColorTargetState colorTargetState = new ColorTargetState(blendFunction);
        com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder builder9 = builder8.withColorTargetState(colorTargetState);
        PrimitiveTopology triangles = PrimitiveTopology.TRIANGLES;
        RenderPipeline scanPipeline2 = builder9.withPrimitiveTopology(triangles).build();
        scanPipeline = scanPipeline2;
        ArrayList scans2 = new ArrayList();
        scans = scans2;
        GpuBuffer[] uniformBuffers2 = new GpuBuffer[16];
        uniformBuffers = uniformBuffers2;
    }

    public record Scan(Vec3 centre, long start) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, WorldScanRenderer.Scan.class, "centre;start", "1:centre\n1:start");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, WorldScanRenderer.Scan.class, "centre;start", "1:centre\n1:start");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, WorldScanRenderer.Scan.class, "centre;start", "1:centre\n1:start");
        }
    }
}
