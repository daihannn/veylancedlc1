package ru.veylance.client.gui;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryUtil;
import ru.veylance.mixin.GameRendererAccessor;
import ru.veylance.client.util.RecordSupport;

public final class ScreenDistortionRenderer {
    private static final int MAX_SHAPES = 8;
    private static final int UNIFORM_BYTES = 736;
    private static final int BUFFER_COUNT = 4;
    private static final BindGroupLayout uniformLayout;
    private static final RenderPipeline copyPipeline;
    private static final RenderPipeline distortionPipeline;
    private static final List shapes;
    private static GpuTexture sceneCopyTexture;
    private static GpuTextureView sceneCopyView;
    private static final GpuBuffer[] uniformBuffers;
    private static int nextUniformBuffer;
    private static ByteBuffer uniformScratch;

    private ScreenDistortionRenderer() {
    }

    public static void ring(double d, double d2, double d3, double d4, double d5, double d6) {
        ring(d, d2, d3, d4, d5, d6, 1.0);
    }

    public static void ring(double d, double d2, double d3, double d4, double d5, double d6, double d7) {
        add(
            new ScreenDistortionRenderer.Shape(
                1, (float)d6, 0.0F, (float)d7, (float)d, (float)d2, (float)d3, (float)d4, 0.0F, 0.0F, 0.0F, (float)d5
            )
        );
    }

    public static void apply32(Vec3 vec, double d, double d2, double d3, double d4) {
        add(
            new ScreenDistortionRenderer.Shape(
                2, (float)d3, (float)d4, 1.0F, (float)vec.x, (float)vec.y, (float)vec.z, (float)d, 0.0F, 0.0F, 0.0F, (float)d2
            )
        );
    }

    public static void box(AABB box2, double d, double d2) {
        box(box2, d, d2, false);
    }

    public static void box(AABB box2, double d, double d2, boolean flag) {
        add(
            new ScreenDistortionRenderer.Shape(
                3,
                (float)d,
                (float)d2,
                0.0F,
                (float)box2.minX,
                (float)box2.minY,
                (float)box2.minZ,
                0.0F,
                (float)box2.maxX,
                (float)box2.maxY,
                (float)box2.maxZ,
                0.0F,
                0.0F,
                0.0F,
                0.0F,
                flag ? 1.0F : 0.0F
            )
        );
    }

    public static void apply33(Vec3 vec, Vector3f vector3f, Vector3f vector3f2, float f, float f2, float f3, int i, int i2, float f4, float f5) {
        add(
            new ScreenDistortionRenderer.Shape(
                4,
                f4,
                f5,
                i2 & 16777215,
                (float)vec.x,
                (float)vec.y,
                (float)vec.z,
                f2,
                vector3f.x,
                vector3f.y,
                vector3f.z,
                f,
                vector3f2.x,
                vector3f2.y,
                vector3f2.z,
                i * 100 + f3
            )
        );
    }

    private static void add(ScreenDistortionRenderer.Shape shape) {
        if (shapes.size() < 8 && ScreenDistortionRenderer.Shape.readStrength(shape) > 0.001F) {
            shapes.add(shape);
        }
    }

    public static void flush() {
        if (!shapes.isEmpty()) {
            try {
                draw();
            } finally {
                shapes.clear();
            }
        }
    }

    private static void draw() {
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

                Matrix4f obj2 = new Matrix4f(cameraRenderState.projectionMatrix).mul(poseStack.last().pose());
                Matrix4f matrix = new Matrix4f(obj2).invert();
                Matrix4f matrix2 = new Matrix4f(cameraRenderState.viewRotationMatrix).invert();
                boolean zZeroToOne = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne();
                float f = (float)(System.currentTimeMillis() % 600000L) / 1000.0F;
                if (uniformScratch == null) {
                    uniformScratch = MemoryUtil.memAlloc(736);
                }

                uniformScratch.clear();
                writeMatrix(uniformScratch, matrix);
                writeMatrix(uniformScratch, obj2);
                writeMatrix(uniformScratch, matrix2);
                uniformScratch.putFloat((float)cameraRenderState.pos.x)
                    .putFloat((float)cameraRenderState.pos.y)
                    .putFloat((float)cameraRenderState.pos.z)
                    .putFloat(f);
                uniformScratch.putFloat(renderTarget.width).putFloat(renderTarget.height).putFloat(zZeroToOne ? 1.0F : 0.0F).putFloat(shapes.size());

                for (int i = 0; i < 8; i++) {
                    ScreenDistortionRenderer.Shape obj3 = i < shapes.size() ? (ScreenDistortionRenderer.Shape)shapes.get(i) : null;
                    if (obj3 == null) {
                        for (int i2 = 0; i2 < 16; i2++) {
                            uniformScratch.putFloat(0.0F);
                        }
                    } else {
                        uniformScratch.putFloat(ScreenDistortionRenderer.Shape.readType3(obj3))
                            .putFloat(ScreenDistortionRenderer.Shape.readStrength(obj3))
                            .putFloat(ScreenDistortionRenderer.Shape.readBlur(obj3))
                            .putFloat(ScreenDistortionRenderer.Shape.readGlow(obj3));
                        uniformScratch.putFloat(ScreenDistortionRenderer.Shape.readX0(obj3))
                            .putFloat(ScreenDistortionRenderer.Shape.readY0(obj3))
                            .putFloat(ScreenDistortionRenderer.Shape.readZ0(obj3))
                            .putFloat(ScreenDistortionRenderer.Shape.readR2(obj3));
                        uniformScratch.putFloat(ScreenDistortionRenderer.Shape.readX1(obj3))
                            .putFloat(ScreenDistortionRenderer.Shape.readY1(obj3))
                            .putFloat(ScreenDistortionRenderer.Shape.readZ1(obj3))
                            .putFloat(ScreenDistortionRenderer.Shape.readWidth3(obj3));
                        uniformScratch.putFloat(ScreenDistortionRenderer.Shape.readX21(obj3))
                            .putFloat(ScreenDistortionRenderer.Shape.readY21(obj3))
                            .putFloat(ScreenDistortionRenderer.Shape.readZ21(obj3))
                            .putFloat(ScreenDistortionRenderer.Shape.readExtra(obj3));
                    }
                }

                uniformScratch.flip();
                prepareSceneCopy(renderTarget);
                GpuDevice device = RenderSystem.getDevice();
                int nextUniformBuffer2 = nextUniformBuffer;
                nextUniformBuffer = (nextUniformBuffer + 1) % 4;
                if (uniformBuffers[nextUniformBuffer2] == null) {
                    uniformBuffers[nextUniformBuffer2] = device.createBuffer(((Supplier)(() -> ScreenDistortionRenderer.readValue834())), 136, 736L);
                }

                CommandEncoder obj4 = device.createCommandEncoder();
                obj4.writeToBuffer(uniformBuffers[nextUniformBuffer2].slice(0L, 736L), uniformScratch);

                try (RenderPass renderPass = obj4.createRenderPass(((Supplier)(() -> ScreenDistortionRenderer.readValue835())), sceneCopyView, Optional.empty())) {
                    renderPass.setPipeline(RenderSystem.getCompiledPipeline(copyPipeline));
                    renderPass.setUniform("Sampler0", renderTarget.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
                    renderPass.draw(3, 1, 0, 0);
                }

                try (RenderPass renderPass2 = obj4.createRenderPass(((Supplier)(() -> ScreenDistortionRenderer.readValue836())), renderTarget.getColorTextureView(), Optional.empty())) {
                    renderPass2.setPipeline(RenderSystem.getCompiledPipeline(distortionPipeline));
                    renderPass2.setUniform("Uniforms", uniformBuffers[nextUniformBuffer2]);
                    renderPass2.setUniform("Sampler0", sceneCopyView, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
                    renderPass2.setUniform("Sampler1", renderTarget.getDepthTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
                    renderPass2.draw(3, 1, 0, 0);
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

    private static void prepareSceneCopy(RenderTarget target) {
        GpuFormat format = target.getColorTexture().getFormat();
        if (sceneCopyTexture == null
            || sceneCopyTexture.isClosed()
            || sceneCopyTexture.getWidth(0) != target.width
            || sceneCopyTexture.getHeight(0) != target.height
            || sceneCopyTexture.getFormat() != format) {
            GpuTexture sceneCopyTexture2 = sceneCopyTexture;
            GpuTextureView sceneCopyView2 = sceneCopyView;
            GpuDevice device = RenderSystem.getDevice();
            sceneCopyTexture = device.createTexture("Veylance distortion copy", 12, format, target.width, target.height, 1, 1);
            sceneCopyView = device.createTextureView(sceneCopyTexture);
            if (sceneCopyTexture2 != null) {
                RenderSystem.queueFencedTask(makeRunnable126(sceneCopyView2, sceneCopyTexture2));
            }
        }
    }

    private static RenderPipeline createPipeline(String name, String fragmentShader, ColorTargetState colorTarget, BindGroupLayout... layouts) {
        Builder obj = RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath("veylance", "pipeline/" + name))
            .withVertexShader(Identifier.fromNamespaceAndPath("veylance", "core/ui_blur"))
            .withFragmentShader(Identifier.fromNamespaceAndPath("veylance", "core/" + fragmentShader));

        for (BindGroupLayout bindGroupLayout : layouts) {
            obj.withBindGroupLayout(bindGroupLayout);
        }

        return obj.withColorTargetState(colorTarget).withPrimitiveTopology(PrimitiveTopology.TRIANGLES).build();
    }

    private static void lmb_prepare_0(GpuTextureView gpuTextureView, GpuTexture gpuTexture) {
        gpuTextureView.close();
        gpuTexture.close();
    }

    private static String lmb_draw_2() {
        return "Veylance world distortion";
    }

    private static String lmb_draw_1() {
        return "Veylance distortion copy";
    }

    private static String lmb_draw_0() {
        return "Veylance world distortion uniforms";
    }

    public static Runnable makeRunnable126(GpuTextureView gpuTextureView, GpuTexture gpuTexture) {
        return () -> { ScreenDistortionRenderer.writeValue517(gpuTextureView, gpuTexture); };
    }

    public static String readValue834() {
        return lmb_draw_0();
    }

    public static String readValue835() {
        return lmb_draw_1();
    }

    public static String readValue836() {
        return lmb_draw_2();
    }

    public static void writeValue517(GpuTextureView gpuTextureView, GpuTexture gpuTexture) {
        lmb_prepare_0(gpuTextureView, gpuTexture);
    }

    static {
        com.mojang.renderpearl.api.pipeline.BindGroupLayout.Builder obj = BindGroupLayout.builder();
        UniformType uniformBuffer = UniformType.UNIFORM_BUFFER;
        BindGroupLayout uniformLayout2 = obj.withUniform("Uniforms", uniformBuffer).build();
        uniformLayout = uniformLayout2;
        ColorTargetState colorTargetState2 = ColorTargetState.DEFAULT;
        BindGroupLayout[] bindGroupLayoutArr = new BindGroupLayout[1];
        BindGroupLayout sampleR0 = BindGroupLayouts.SAMPLER0;
        bindGroupLayoutArr[0] = sampleR0;
        RenderPipeline copyPipeline2 = createPipeline("distort_copy", "wet_copy", colorTargetState2, bindGroupLayoutArr);
        copyPipeline = copyPipeline2;
        BlendFactor one = BlendFactor.ONE;
        BlendFactor zero = BlendFactor.ZERO;
        BlendFactor zero2 = BlendFactor.ZERO;
        BlendFactor one2 = BlendFactor.ONE;
        BlendFunction blendFunction = new BlendFunction(one, zero, zero2, one2);
        ColorTargetState colorTargetState = new ColorTargetState(blendFunction);
        BindGroupLayout[] bindGroupLayoutArr2 = new BindGroupLayout[2];
        BindGroupLayout uniformLayout3 = uniformLayout;
        bindGroupLayoutArr2[0] = uniformLayout3;
        BindGroupLayout sampler0Sampler1 = BindGroupLayouts.SAMPLER0_SAMPLER1;
        bindGroupLayoutArr2[1] = sampler0Sampler1;
        RenderPipeline distortionPipeline2 = createPipeline("world_distort", "world_distort", colorTargetState, bindGroupLayoutArr2);
        distortionPipeline = distortionPipeline2;
        ArrayList shapes2 = new ArrayList();
        shapes = shapes2;
        GpuBuffer[] uniformBuffers2 = new GpuBuffer[4];
        uniformBuffers = uniformBuffers2;
    }

    public record Shape(
        int type,
        float strength,
        float blur,
        float glow,
        float x0,
        float y0,
        float z0,
        float r,
        float x1,
        float y1,
        float z1,
        float width,
        float x2,
        float y2,
        float z2,
        float extra
    ) {
        public Shape(int i, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, float f11) {
            this(i, f, f2, f3, f4, f5, f6, f7, f8, f9, f10, f11, 0.0F, 0.0F, 0.0F, 0.0F);
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                ScreenDistortionRenderer.Shape.class,
                "type;strength;blur;glow;x0;y0;z0;r;x1;y1;z1;width;x2;y2;z2;extra",
                "1:type\n1:strength\n1:blur\n1:glow\n1:x0\n1:y0\n1:z0\n1:r\n1:x1\n1:y1\n1:z1\n1:width\n1:x2\n1:y2\n1:z2\n1:extra"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                ScreenDistortionRenderer.Shape.class,
                "type;strength;blur;glow;x0;y0;z0;r;x1;y1;z1;width;x2;y2;z2;extra",
                "1:type\n1:strength\n1:blur\n1:glow\n1:x0\n1:y0\n1:z0\n1:r\n1:x1\n1:y1\n1:z1\n1:width\n1:x2\n1:y2\n1:z2\n1:extra"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                ScreenDistortionRenderer.Shape.class,
                "type;strength;blur;glow;x0;y0;z0;r;x1;y1;z1;width;x2;y2;z2;extra",
                "1:type\n1:strength\n1:blur\n1:glow\n1:x0\n1:y0\n1:z0\n1:r\n1:x1\n1:y1\n1:z1\n1:width\n1:x2\n1:y2\n1:z2\n1:extra"
            );
        }

        public static float readStrength(ScreenDistortionRenderer.Shape shape) {
            return shape.strength;
        }

        public static int readType3(ScreenDistortionRenderer.Shape shape) {
            return shape.type;
        }

        public static float readBlur(ScreenDistortionRenderer.Shape shape) {
            return shape.blur;
        }

        public static float readGlow(ScreenDistortionRenderer.Shape shape) {
            return shape.glow;
        }

        public static float readX0(ScreenDistortionRenderer.Shape shape) {
            return shape.x0;
        }

        public static float readY0(ScreenDistortionRenderer.Shape shape) {
            return shape.y0;
        }

        public static float readZ0(ScreenDistortionRenderer.Shape shape) {
            return shape.z0;
        }

        public static float readR2(ScreenDistortionRenderer.Shape shape) {
            return shape.r;
        }

        public static float readX1(ScreenDistortionRenderer.Shape shape) {
            return shape.x1;
        }

        public static float readY1(ScreenDistortionRenderer.Shape shape) {
            return shape.y1;
        }

        public static float readZ1(ScreenDistortionRenderer.Shape shape) {
            return shape.z1;
        }

        public static float readWidth3(ScreenDistortionRenderer.Shape shape) {
            return shape.width;
        }

        public static float readX21(ScreenDistortionRenderer.Shape shape) {
            return shape.x2;
        }

        public static float readY21(ScreenDistortionRenderer.Shape shape) {
            return shape.y2;
        }

        public static float readZ21(ScreenDistortionRenderer.Shape shape) {
            return shape.z2;
        }

        public static float readExtra(ScreenDistortionRenderer.Shape shape) {
            return shape.extra;
        }
    }
}
