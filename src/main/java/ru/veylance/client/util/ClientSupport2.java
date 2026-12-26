package ru.veylance.client.util;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.visuals.MotionBlurModule;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class ClientSupport2 {
    private static final RenderPipeline renderPipeline19;
    private static final RenderPipeline renderPipeline20;
    private static final GpuTexture[] gpuTextureArray;
    private static final GpuTextureView[] gpuTextureViewArray;
    private static int count1253;
    private static boolean enabled490;
    private static Matrix4f matrix4f5;
    private static long stamp497;

    private ClientSupport2() {
    }

    public static void apply() {
        Minecraft minecraft = Minecraft.getInstance();
        MotionBlurModule motionBlurModule = (MotionBlurModule)ModuleRegistry.INSTANCE.getByClass(MotionBlurModule.class);
        RenderTarget renderTarget = minecraft.gameRenderer.mainRenderTarget();
        long l = System.nanoTime();
        float f = stamp497 == 0L ? 0.016666668F : Math.max(1.0E-4F, Math.min(0.25F, (float)(l - stamp497) / 1.0E9F));
        stamp497 = l;
        Matrix4f viewRotationProjectionMatrix = minecraft.gameRenderer.mainCamera().getViewRotationProjectionMatrix(new Matrix4f());
        Matrix4f matrix = matrix4f5;
        matrix4f5 = viewRotationProjectionMatrix;
        if (motionBlurModule != null && motionBlurModule.isEnabled() && minecraft.level != null && renderTarget != null && renderTarget.getColorTextureView() != null) {
            process388(renderTarget);
            Matrix4f matrix2 = motionBlurModule.camera() && matrix != null
                ? new Matrix4f(matrix).mul(new Matrix4f(viewRotationProjectionMatrix).invert())
                : new Matrix4f();
            float f2 = motionBlurModule.strength() * (motionBlurModule.check318() ? Math.min(4.0F, 1.0F / (f * 60.0F)) : 1.0F);
            float f3 = motionBlurModule.trails() && enabled490 ? (float)Math.pow(motionBlurModule.trail(), motionBlurModule.check318() ? f * 60.0F : 1.0) : 0.0F;
            float f4 = motionBlurModule.compute224() * renderTarget.height / 1080.0F;
            GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms()
                .writeTransform(matrix2, new Vector4f(f2, f3, motionBlurModule.samples(), f4), new Vector3f(), new Matrix4f());
            GpuSampler clampToEdge = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
            int i = 1 - count1253;
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();

            try (RenderPass renderPass = commandEncoder.createRenderPass(((Supplier)(() -> ClientSupport2.readValue163())), gpuTextureViewArray[i], Optional.empty())) {
                renderPass.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline19));
                renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
                renderPass.setUniform("Sampler0", renderTarget.getColorTextureView(), clampToEdge);
                renderPass.setUniform("Sampler1", gpuTextureViewArray[count1253], clampToEdge);
                renderPass.draw(3, 1, 0, 0);
            }

            try (RenderPass renderPass2 = commandEncoder.createRenderPass(((Supplier)(() -> ClientSupport2.readValue164())), renderTarget.getColorTextureView(), Optional.empty())) {
                renderPass2.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline20));
                renderPass2.setUniform("Sampler0", gpuTextureViewArray[i], clampToEdge);
                renderPass2.draw(3, 1, 0, 0);
            }

            count1253 = i;
            enabled490 = true;
        } else {
            enabled490 = false;
        }
    }

    private static void process388(RenderTarget renderTarget) {
        GpuFormat format = renderTarget.getColorTexture().getFormat();
        GpuTexture gpuTexture = gpuTextureArray[0];
        if (gpuTexture == null || gpuTexture.isClosed() || gpuTexture.getWidth(0) != renderTarget.width || gpuTexture.getHeight(0) != renderTarget.height || gpuTexture.getFormat() != format) {
            GpuTexture[] obj = (GpuTexture[])gpuTextureArray.clone();
            GpuTextureView[] gpuTextureViewArr = (GpuTextureView[])gpuTextureViewArray.clone();
            GpuDevice device = RenderSystem.getDevice();

            for (int i = 0; i < 2; i++) {
                gpuTextureArray[i] = device.createTexture("Veylance motion blur " + i, 12, format, renderTarget.width, renderTarget.height, 1, 1);
                gpuTextureViewArray[i] = device.createTextureView(gpuTextureArray[i]);
            }

            enabled490 = false;
            if (obj[0] != null) {
                RenderSystem.queueFencedTask(makeRunnable363(gpuTextureViewArr, obj));
            }
        }
    }

    private static RenderPipeline resolveRenderPipeline5(String str, BindGroupLayout bindGroupLayout, boolean flag) {
        Builder obj = RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath("veylance", "pipeline/" + str))
            .withVertexShader(Identifier.fromNamespaceAndPath("veylance", "core/ui_blur"))
            .withFragmentShader(Identifier.fromNamespaceAndPath("veylance", "core/" + str));
        if (flag) {
            obj.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS);
        }

        return obj.withBindGroupLayout(bindGroupLayout).withColorTargetState(ColorTargetState.DEFAULT).withPrimitiveTopology(PrimitiveTopology.TRIANGLES).build();
    }

    private static void lmb_prepare_0(GpuTextureView[] gpuTextureViewArr, GpuTexture[] gpuTextureArr) {
        for (GpuTextureView gpuTextureView : gpuTextureViewArr) {
            gpuTextureView.close();
        }

        for (GpuTexture gpuTexture : gpuTextureArr) {
            gpuTexture.close();
        }
    }

    private static String lmb_apply_1() {
        return "Veylance motion blur copy";
    }

    private static String lmb_apply_0() {
        return "Veylance motion blur";
    }

    public static Runnable makeRunnable363(GpuTextureView[] gpuTextureViewArr, GpuTexture[] gpuTextureArr) {
        return () -> { ClientSupport2.writeValue109(gpuTextureViewArr, gpuTextureArr); };
    }

    public static String readValue163() {
        return lmb_apply_0();
    }

    public static String readValue164() {
        return lmb_apply_1();
    }

    public static void writeValue109(GpuTextureView[] gpuTextureViewArr, GpuTexture[] gpuTextureArr) {
        lmb_prepare_0(gpuTextureViewArr, gpuTextureArr);
    }

    static {
        BindGroupLayout sampler0Sampler1 = BindGroupLayouts.SAMPLER0_SAMPLER1;
        RenderPipeline renderPipeline = resolveRenderPipeline5("motion_blur", sampler0Sampler1, true);
        renderPipeline19 = renderPipeline;
        BindGroupLayout sampleR0 = BindGroupLayouts.SAMPLER0;
        RenderPipeline renderPipeline2 = resolveRenderPipeline5("motion_blur_copy", sampleR0, false);
        renderPipeline20 = renderPipeline2;
        GpuTexture[] gpuTextureArr = new GpuTexture[2];
        gpuTextureArray = gpuTextureArr;
        GpuTextureView[] gpuTextureViewArr = new GpuTextureView[2];
        gpuTextureViewArray = gpuTextureViewArr;
    }
}
