package ru.veylance.client.gui;

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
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
import com.mojang.renderpearl.api.pipeline.BindGroupLayout.Builder;
import com.mojang.renderpearl.api.textures.FilterMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;
import ru.veylance.client.util.RecordSupport;

public final class LightningImpactRenderer {
    private static final int count1251 = 4;
    private static final int count1252 = 240;
    private static final BindGroupLayout bindGroupLayout4;
    private static final RenderPipeline renderPipeline18;
    private static final List entries158;
    private static Matrix4f matrix4f1;
    private static Matrix4f matrix4f4;
    private static Vec3 position16;
    private static GpuBuffer gpuBuffer;

    private LightningImpactRenderer() {
    }

    public static void process387(Matrix4f matrix) {
        reset50();
        matrix4f1 = matrix;
    }

    public static Vec3 resolveVec325(Matrix4f matrix) {
        if (matrix4f4 == null && matrix4f1 != null) {
            Matrix4f obj = new Matrix4f(matrix4f1).mul(matrix).invert();
            Vector4f vector4f = obj.transform(new Vector4f(0.0F, 0.0F, 1.0F, 0.0F));
            if (Math.abs(vector4f.w) >= 1.0E-6F) {
                matrix4f4 = obj;
                position16 = new Vec3(vector4f.x / vector4f.w, vector4f.y / vector4f.w, vector4f.z / vector4f.w);
            }
        }

        return position16;
    }

    public static void add(Vec3 vec, float f, int i, float f2) {
        if (entries158.size() < 4) {
            entries158.add(new LightningImpactRenderer.Impact(vec, f, i, f2));
        }
    }

    public static void clear() {
        entries158.clear();
    }

    public static void reset50() {
        clear();
        matrix4f1 = null;
        matrix4f4 = null;
        position16 = Vec3.ZERO;
    }

    public static void reset49() {
        reset50();
        if (gpuBuffer != null) {
            gpuBuffer.close();
            gpuBuffer = null;
        }
    }

    public static boolean check338() {
        return matrix4f1 != null && !entries158.isEmpty();
    }

    public static void reset51() {
        if (check338()) {
            try {
                draw();
            } finally {
                clear();
            }
        }
    }

    private static void draw() {
        Minecraft minecraft = Minecraft.getInstance();
        GameRenderer gameRenderer = minecraft.gameRenderer;
        RenderTarget renderTarget = gameRenderer.mainRenderTarget();
        GameRenderState gameRenderState2 = gameRenderer.gameRenderState();
        CameraRenderState cameraRenderState = gameRenderState2.levelRenderState.cameraRenderState;
        if (minecraft.level != null
            && cameraRenderState.initialized
            && cameraRenderState.fogData != null
            && renderTarget != null
            && renderTarget.getDepthTextureView() != null
            && renderTarget.getColorTextureView() != null) {
            Vec3 obj = resolveVec325(cameraRenderState.viewRotationMatrix);
            if (matrix4f4 != null) {
                GpuDevice device = RenderSystem.getDevice();
                float f = device.getDeviceInfo().isZZeroToOne() ? 1.0F : 0.0F;
                FogData fogData = cameraRenderState.fogData;
                if (gpuBuffer == null) {
                    gpuBuffer = device.createBuffer(((Supplier)(() -> LightningImpactRenderer.readValue324())), 136, 240L);
                }

                CommandEncoder obj2 = device.createCommandEncoder();

                try (MemoryStack memoryStack = MemoryStack.stackPush()) {
                    Std140Builder obj3 = Std140Builder.onStack(memoryStack, 240)
                        .putMat4f(matrix4f4)
                        .putVec4((float)obj.x, (float)obj.y, (float)obj.z, f)
                        .putVec4(fogData.environmentalStart, fogData.environmentalEnd, fogData.renderDistanceStart, fogData.renderDistanceEnd)
                        .putVec4(entries158.size(), gameRenderState2.lightmapRenderState.skyFactor, 0.0F, 0.0F);

                    for (int i = 0; i < 4; i++) {
                        if (i >= entries158.size()) {
                            obj3.putVec4(0.0F, 0.0F, 0.0F, 0.0F).putVec4(0.0F, 0.0F, 0.0F, 0.0F);
                        } else {
                            LightningImpactRenderer.Impact obj4 = (LightningImpactRenderer.Impact)entries158.get(i);
                            Vec3 vec = obj4.position().subtract(cameraRenderState.pos);
                            int i2 = obj4.color();
                            obj3.putVec4((float)vec.x, (float)vec.y, (float)vec.z, obj4.glowRadius())
                                .putVec4((i2 >> 16 & 0xFF) / 255.0F, (i2 >> 8 & 0xFF) / 255.0F, (i2 & 0xFF) / 255.0F, obj4.strength());
                        }
                    }

                    obj2.writeToBuffer(gpuBuffer.slice(), obj3.get());
                }

                try (RenderPass renderPass = obj2.createRenderPass(((Supplier)(() -> LightningImpactRenderer.readValue325())), renderTarget.getColorTextureView(), Optional.empty())) {
                    renderPass.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline18));
                    renderPass.setUniform("ImpactData", gpuBuffer);
                    renderPass.setUniform("DepthSampler", renderTarget.getDepthTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
                    renderPass.draw(3, 1, 0, 0);
                }
            }
        }
    }

    private static String lmb_draw_1() {
        return "Veylance lightning impact";
    }

    private static String lmb_draw_0() {
        return "Veylance lightning impact uniforms";
    }

    public static String readValue324() {
        return lmb_draw_0();
    }

    public static String readValue325() {
        return lmb_draw_1();
    }

    static {
        Builder obj = BindGroupLayout.builder();
        UniformType uniformBuffer = UniformType.UNIFORM_BUFFER;
        Builder builder2 = obj.withUniform("ImpactData", uniformBuffer);
        UniformType combinedImageSampler = UniformType.COMBINED_IMAGE_SAMPLER;
        BindGroupLayout bindGroupLayout = builder2.withUniform("DepthSampler", combinedImageSampler).build();
        bindGroupLayout4 = bindGroupLayout;
        com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder builder3 = RenderPipeline.builder();
        Identifier id = Identifier.fromNamespaceAndPath("veylance", "pipeline/lightning_impact");
        com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder builder4 = builder3.withLocation(id);
        Identifier id2 = Identifier.fromNamespaceAndPath("veylance", "core/ui_blur");
        com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder builder5 = builder4.withVertexShader(id2);
        Identifier id3 = Identifier.fromNamespaceAndPath("veylance", "core/lightning_impact");
        com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder builder6 = builder5.withFragmentShader(id3);
        BindGroupLayout bindGroupLayout2 = bindGroupLayout4;
        com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder builder7 = builder6.withBindGroupLayout(bindGroupLayout2);
        BlendFactor one = BlendFactor.ONE;
        BlendFactor one2 = BlendFactor.ONE;
        BlendFactor zero = BlendFactor.ZERO;
        BlendFactor one3 = BlendFactor.ONE;
        BlendFunction blendFunction = new BlendFunction(one, one2, zero, one3);
        ColorTargetState colorTargetState = new ColorTargetState(blendFunction);
        com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder builder8 = builder7.withColorTargetState(colorTargetState);
        PrimitiveTopology triangles = PrimitiveTopology.TRIANGLES;
        RenderPipeline renderPipeline = builder8.withPrimitiveTopology(triangles).build();
        renderPipeline18 = renderPipeline;
        ArrayList arrayList = new ArrayList(4);
        entries158 = arrayList;
        Vec3 zero2 = Vec3.ZERO;
        position16 = zero2;
    }

    public record Impact(Vec3 position, float glowRadius, int color, float strength) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this, LightningImpactRenderer.Impact.class, "position;glowRadius;color;strength", "1:position\n1:glowRadius\n1:color\n1:strength"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this, LightningImpactRenderer.Impact.class, "position;glowRadius;color;strength", "1:position\n1:glowRadius\n1:color\n1:strength"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this, obj, LightningImpactRenderer.Impact.class, "position;glowRadius;color;strength", "1:position\n1:glowRadius\n1:color\n1:strength"
            );
        }
    }

}
