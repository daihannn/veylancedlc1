package ru.veylance.client.util;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.visuals.WetWorldModule;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.SamplerCache;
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
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.nio.ByteBuffer;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.dimension.DimensionType.Skybox;
import org.joml.Matrix4f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;
import ru.veylance.mixin.GameRendererAccessor;

public final class ClientSupport13 {
    private static final int count1268 = 352;
    private static final int count1269 = 4;
    private static final float[][] ratioArray188;
    private static final double coord383 = 4096.0;
    private static final BindGroupLayout bindGroupLayout5;
    private static final RenderPipeline renderPipeline29;
    private static final RenderPipeline renderPipeline30;
    private static final RenderPipeline renderPipeline31;
    private static final RenderPipeline renderPipeline32;
    private static GpuTexture gpuTexture20;
    private static GpuTexture gpuTexture21;
    private static GpuTexture gpuTexture22;
    private static GpuTextureView gpuTextureView22;
    private static GpuTextureView gpuTextureView23;
    private static GpuTextureView gpuTextureView24;
    private static final GpuBuffer[] gpuBufferArray;
    private static int count1270;
    private static ByteBuffer byteBuffer1;
    private static boolean enabled495;
    private static float ratio1720 = 1.0F;
    private static long stamp503;
    private static boolean enabled496;

    private ClientSupport13() {
    }

    private static WetWorldModule module() {
        WetWorldModule wetWorldModule = (WetWorldModule)ModuleRegistry.INSTANCE.getByClass(WetWorldModule.class);
        return wetWorldModule != null && wetWorldModule.isEnabled() ? wetWorldModule : null;
    }

    public static void process411() {
        RenderTarget obj = Minecraft.getInstance().gameRenderer.mainRenderTarget();
        if (module() != null && obj != null && obj.getColorTextureView() != null) {
            process412(obj);
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();

            try (RenderPass renderPass = commandEncoder.createRenderPass(((Supplier)(() -> ClientSupport13.readValue464())), gpuTextureView22, Optional.empty())) {
                renderPass.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline29));
                renderPass.setUniform("Sampler0", obj.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
                renderPass.draw(3, 1, 0, 0);
            }

            enabled495 = true;
        } else {
            enabled495 = false;
        }
    }

    public static boolean check344() {
        return module() != null && enabled495;
    }

    public static void process416() {
        process415();
        enabled496 = true;
    }

    public static void process417() {
        if (enabled496) {
            enabled496 = false;
        } else {
            process415();
        }
    }

    public static void process415() {
        WetWorldModule obj = module();
        Minecraft minecraft = Minecraft.getInstance();
        RenderTarget renderTarget = minecraft.gameRenderer.mainRenderTarget();
        if (obj != null && enabled495 && minecraft.level != null && renderTarget != null && renderTarget.getColorTextureView() != null && renderTarget.getDepthTextureView() != null) {
            float rainLevel = minecraft.level.getRainLevel(1.0F);
            float f = obj.strength();
            if (obj.check330()) {
                if (rainLevel <= 0.01F) {
                    return;
                }

                f *= rainLevel;
            }

            GameRenderState obj2 = minecraft.gameRenderer.gameRenderState();
            CameraRenderState cameraRenderState = obj2.levelRenderState.cameraRenderState;
            if (cameraRenderState.initialized) {
                PoseStack poseStack = new PoseStack();
                GameRendererAccessor gameRenderer = (GameRendererAccessor)minecraft.gameRenderer;
                gameRenderer.veylance$bobHurt(cameraRenderState, poseStack);
                if (obj2.optionsRenderState.bobView) {
                    gameRenderer.veylance$bobView(cameraRenderState, poseStack);
                }

                Matrix4f matrix4f = new Matrix4f(cameraRenderState.projectionMatrix);
                Matrix4f matrix = new Matrix4f(matrix4f).invert();
                Matrix4f matrix2 = new Matrix4f(cameraRenderState.viewRotationMatrix).invert().mul(new Matrix4f(poseStack.last().pose()).invert());
                boolean zZeroToOne = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne();
                long l = System.nanoTime();
                float f2 = (float)(l / 1.0E9 % 3600.0);
                float f3 = stamp503 == 0L ? 0.0F : Math.min(0.25F, (float)(l - stamp503) / 1.0E9F);
                stamp503 = l;
                int i = Mth.clamp(obj.quality(), 0, ratioArray188.length - 1);
                float[] floats = ratioArray188[i];
                int i2 = (int)floats[0];
                float f4 = floats[1];
                float f5 = floats[3];
                float f6 = floats[4];
                float f7 = f5 * ((float)Math.pow(f6, f4) - 1.0F) / (f6 - 1.0F);
                boolean flag = f > 0.001F;
                float f8 = minecraft.level.getBrightness(LightLayer.SKY, cameraRenderState.blockPos) / 15.0F;
                ratio1720 = f3 <= 0.0F ? f8 : ratio1720 + (f8 - ratio1720) * Math.min(1.0F, f3 * 4.0F);
                FogData fogData = cameraRenderState.fogData;
                float f9 = minecraft.options.getEffectiveRenderDistance() * 16.0F;
                float f10 = f9 * 0.75F;
                float f11 = 1.0E9F;
                float f12 = 2.0E9F;
                float f13 = 0.72F;
                float f14 = 0.82F;
                float f15 = 0.95F;
                if (fogData != null) {
                    if (fogData.renderDistanceEnd > fogData.renderDistanceStart && Float.isFinite(fogData.renderDistanceEnd)) {
                        f10 = fogData.renderDistanceStart;
                        f9 = fogData.renderDistanceEnd;
                    }

                    if (fogData.environmentalEnd > fogData.environmentalStart && Float.isFinite(fogData.environmentalEnd)) {
                        f11 = fogData.environmentalStart;
                        f12 = fogData.environmentalEnd;
                    }

                    if (fogData.color != null) {
                        f13 = fogData.color.x;
                        f14 = fogData.color.y;
                        f15 = fogData.color.z;
                    }
                }

                SkyRenderState skyRenderState = obj2.levelRenderState.skyRenderState;
                float f16 = f13;
                float f17 = f14;
                float f18 = f15;
                float f19 = 0.0F;
                float f20 = 1.0F;
                float f21 = 0.0F;
                float f22 = 0.85F;
                float f23 = 0.88F;
                float f24 = 0.95F;
                if (skyRenderState != null && skyRenderState.skybox == Skybox.OVERWORLD) {
                    Vector3fc skyColor = skyRenderState.skyColor;
                    if (skyColor != null) {
                        f16 = skyColor.x();
                        f17 = skyColor.y();
                        f18 = skyColor.z();
                    }

                    float obj3 = Mth.cos(skyRenderState.sunAngle);
                    float f25 = Mth.cos(skyRenderState.moonAngle);
                    if (obj3 >= f25) {
                        f19 = -Mth.sin(skyRenderState.sunAngle);
                        f20 = obj3;
                        f21 = 0.5F * Mth.clamp(obj3 / 0.15F + 0.4F, 0.0F, 1.0F);
                    } else {
                        f19 = -Mth.sin(skyRenderState.moonAngle);
                        f20 = f25;
                        f21 = 0.22F * Mth.clamp(f25 / 0.15F + 0.4F, 0.0F, 1.0F);
                        f22 = 0.62F;
                        f23 = 0.72F;
                        f24 = 0.95F;
                    }

                    f21 *= skyRenderState.rainBrightness * ratio1720;
                }

                if (byteBuffer1 == null) {
                    byteBuffer1 = MemoryUtil.memAlloc(352);
                }

                byteBuffer1.clear();
                process414(byteBuffer1, matrix);
                process414(byteBuffer1, matrix4f);
                process414(byteBuffer1, matrix2);
                byteBuffer1.putFloat(compute250(cameraRenderState.pos.x)).putFloat((float)cameraRenderState.pos.y).putFloat(compute250(cameraRenderState.pos.z)).putFloat(i2);
                byteBuffer1.putFloat(renderTarget.width).putFloat(renderTarget.height).putFloat(zZeroToOne ? 1.0F : 0.0F).putFloat(f2);
                byteBuffer1.putFloat(f).putFloat(obj.darkening()).putFloat(obj.ripples() ? 1.0F : 0.0F).putFloat(obj.compute242());
                byteBuffer1.putFloat(flag ? f4 : 0.0F).putFloat(floats[2]).putFloat(f7).putFloat(f5);
                byteBuffer1.putFloat(f6).putFloat(floats[5]).putFloat(ratio1720).putFloat(0.0F);
                byteBuffer1.putFloat(f10).putFloat(f9).putFloat(f11).putFloat(f12);
                byteBuffer1.putFloat(f13).putFloat(f14).putFloat(f15).putFloat(0.0F);
                byteBuffer1.putFloat(f16).putFloat(f17).putFloat(f18).putFloat(0.0F);
                byteBuffer1.putFloat(f19).putFloat(f20).putFloat(0.0F).putFloat(f21);
                byteBuffer1.putFloat(f22).putFloat(f23).putFloat(f24).putFloat(0.0F);
                byteBuffer1.flip();
                GpuDevice device = RenderSystem.getDevice();
                int i3 = count1270;
                count1270 = (count1270 + 1) % 4;
                if (gpuBufferArray[i3] == null) {
                    gpuBufferArray[i3] = device.createBuffer(((Supplier)(() -> ClientSupport13.readValue465())), 136, 352L);
                }

                CommandEncoder obj4 = device.createCommandEncoder();
                obj4.writeToBuffer(gpuBufferArray[i3].slice(0L, 352L), byteBuffer1);
                SamplerCache samplerCache = RenderSystem.getSamplerCache();
                GpuSampler clampToEdge = samplerCache.getClampToEdge(FilterMode.NEAREST);
                GpuSampler clampToEdge2 = samplerCache.getClampToEdge(FilterMode.LINEAR);
                if (flag) {
                    process413(renderTarget, i2);

                    try (RenderPass renderPass = obj4.createRenderPass(((Supplier)(() -> ClientSupport13.readValue466())), gpuTextureView23, Optional.of(new Vector4f(0.0F, 0.0F, 0.0F, 0.0F)))) {
                        renderPass.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline30));
                        renderPass.setUniform("Uniforms", gpuBufferArray[i3]);
                        renderPass.setUniform("Sampler0", gpuTextureView22, clampToEdge2);
                        renderPass.setUniform("Sampler1", renderTarget.getDepthTextureView(), clampToEdge);
                        renderPass.draw(3, 1, 0, 0);
                    }

                    try (RenderPass renderPass2 = obj4.createRenderPass(((Supplier)(() -> ClientSupport13.readValue467())), gpuTextureView24, Optional.empty())) {
                        renderPass2.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline31));
                        renderPass2.setUniform("Sampler0", gpuTextureView23, clampToEdge2);
                        renderPass2.draw(3, 1, 0, 0);
                    }
                }

                try (RenderPass renderPass3 = obj4.createRenderPass(((Supplier)(() -> ClientSupport13.readValue468())), renderTarget.getColorTextureView(), Optional.empty())) {
                    renderPass3.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline32));
                    renderPass3.setUniform("Uniforms", gpuBufferArray[i3]);
                    renderPass3.setUniform("Sampler0", flag ? gpuTextureView24 : gpuTextureView22, clampToEdge);
                    renderPass3.setUniform("Sampler1", renderTarget.getDepthTextureView(), clampToEdge);
                    renderPass3.draw(3, 1, 0, 0);
                }
            }
        }
    }

    private static float compute250(double d) {
        return (float)(d - Math.floor(d / 4096.0) * 4096.0);
    }

    private static void process414(ByteBuffer byteBuffer, Matrix4f matrix) {
        byteBuffer.putFloat(matrix.m00()).putFloat(matrix.m01()).putFloat(matrix.m02()).putFloat(matrix.m03());
        byteBuffer.putFloat(matrix.m10()).putFloat(matrix.m11()).putFloat(matrix.m12()).putFloat(matrix.m13());
        byteBuffer.putFloat(matrix.m20()).putFloat(matrix.m21()).putFloat(matrix.m22()).putFloat(matrix.m23());
        byteBuffer.putFloat(matrix.m30()).putFloat(matrix.m31()).putFloat(matrix.m32()).putFloat(matrix.m33());
    }

    private static void process412(RenderTarget renderTarget) {
        GpuFormat format = renderTarget.getColorTexture().getFormat();
        int i = Math.max(1, renderTarget.width / 2);
        int i2 = Math.max(1, renderTarget.height / 2);
        if (gpuTexture20 == null || gpuTexture20.isClosed() || gpuTexture20.getWidth(0) != i || gpuTexture20.getHeight(0) != i2 || gpuTexture20.getFormat() != format) {
            GpuTexture obj = gpuTexture20;
            GpuTextureView gpuTextureView = gpuTextureView22;
            GpuDevice device = RenderSystem.getDevice();
            gpuTexture20 = device.createTexture("Veylance wet previous frame", 12, format, i, i2, 1, 1);
            gpuTextureView22 = device.createTextureView(gpuTexture20);
            enabled495 = false;
            if (obj != null) {
                RenderSystem.queueFencedTask(makeRunnable59(gpuTextureView, obj));
            }
        }
    }

    private static void process413(RenderTarget renderTarget, int i) {
        int obj = Math.max(1, (renderTarget.width + i - 1) / i);
        int i2 = Math.max(1, (renderTarget.height + i - 1) / i);
        if (gpuTexture21 == null || gpuTexture21.isClosed() || gpuTexture21.getWidth(0) != obj || gpuTexture21.getHeight(0) != i2) {
            GpuTexture[] obj2 = new GpuTexture[]{gpuTexture21, gpuTexture22};
            GpuTextureView[] gpuTextureViewArr = new GpuTextureView[]{gpuTextureView23, gpuTextureView24};
            GpuDevice device = RenderSystem.getDevice();
            gpuTexture21 = device.createTexture("Veylance wet trace", 12, GpuFormat.RGBA8_UNORM, obj, i2, 1, 1);
            gpuTexture22 = device.createTexture("Veylance wet trace softened", 12, GpuFormat.RGBA8_UNORM, obj, i2, 1, 1);
            gpuTextureView23 = device.createTextureView(gpuTexture21);
            gpuTextureView24 = device.createTextureView(gpuTexture22);
            if (obj2[0] != null) {
                RenderSystem.queueFencedTask(makeRunnable60(gpuTextureViewArr, obj2));
            }
        }
    }

    private static RenderPipeline resolveRenderPipeline6(String str, ColorTargetState colorTargetState, BindGroupLayout... bindGroupLayoutArr) {
        Builder obj = RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath("veylance", "pipeline/" + str))
            .withVertexShader(Identifier.fromNamespaceAndPath("veylance", "core/ui_blur"))
            .withFragmentShader(Identifier.fromNamespaceAndPath("veylance", "core/" + str));

        for (BindGroupLayout bindGroupLayout : bindGroupLayoutArr) {
            obj.withBindGroupLayout(bindGroupLayout);
        }

        return obj.withColorTargetState(colorTargetState).withPrimitiveTopology(PrimitiveTopology.TRIANGLES).build();
    }

    private static void lmb_prepareTrace_0(GpuTextureView[] gpuTextureViewArr, GpuTexture[] gpuTextureArr) {
        for (GpuTextureView gpuTextureView : gpuTextureViewArr) {
            gpuTextureView.close();
        }

        for (GpuTexture gpuTexture : gpuTextureArr) {
            gpuTexture.close();
        }
    }

    private static void lmb_prepare_0(GpuTextureView gpuTextureView, GpuTexture gpuTexture) {
        gpuTextureView.close();
        gpuTexture.close();
    }

    private static String lmb_reflect_3() {
        return "Veylance wet world";
    }

    private static String lmb_reflect_2() {
        return "Veylance wet soften";
    }

    private static String lmb_reflect_1() {
        return "Veylance wet trace";
    }

    private static String lmb_reflect_0() {
        return "Veylance wet world uniforms";
    }

    private static String lmb_capture_0() {
        return "Veylance wet copy";
    }

    public static Runnable makeRunnable59(GpuTextureView gpuTextureView, GpuTexture gpuTexture) {
        return () -> { ClientSupport13.writeValue325(gpuTextureView, gpuTexture); };
    }

    public static Runnable makeRunnable60(GpuTextureView[] gpuTextureViewArr, GpuTexture[] gpuTextureArr) {
        return () -> { ClientSupport13.writeValue326(gpuTextureViewArr, gpuTextureArr); };
    }

    public static String readValue464() {
        return lmb_capture_0();
    }

    public static String readValue465() {
        return lmb_reflect_0();
    }

    public static String readValue466() {
        return lmb_reflect_1();
    }

    public static String readValue467() {
        return lmb_reflect_2();
    }

    public static String readValue468() {
        return lmb_reflect_3();
    }

    public static void writeValue325(GpuTextureView gpuTextureView, GpuTexture gpuTexture) {
        lmb_prepare_0(gpuTextureView, gpuTexture);
    }

    public static void writeValue326(GpuTextureView[] gpuTextureViewArr, GpuTexture[] gpuTextureArr) {
        lmb_prepareTrace_0(gpuTextureViewArr, gpuTextureArr);
    }

    static {
        float[][] obj = new float[4][];
        float[] floats = new float[]{4.0F, 16.0F, 3.0F, 0.3F, 1.12F, 0.0F};
        ((Object[])obj)[0] = floats;
        float[] floats2 = new float[]{2.0F, 18.0F, 4.0F, 0.22F, 1.11F, 0.0F};
        ((Object[])obj)[1] = floats2;
        float[] floats3 = new float[]{2.0F, 28.0F, 5.0F, 0.16F, 1.085F, 1.0F};
        ((Object[])obj)[2] = floats3;
        float[] floats4 = new float[]{1.0F, 40.0F, 7.0F, 0.12F, 1.065F, 1.0F};
        ((Object[])obj)[3] = floats4;
        ratioArray188 = obj;
        com.mojang.renderpearl.api.pipeline.BindGroupLayout.Builder builder2 = BindGroupLayout.builder();
        UniformType uniformBuffer = UniformType.UNIFORM_BUFFER;
        BindGroupLayout bindGroupLayout = builder2.withUniform("Uniforms", uniformBuffer).build();
        bindGroupLayout5 = bindGroupLayout;
        ColorTargetState colorTargetState2 = ColorTargetState.DEFAULT;
        BindGroupLayout[] bindGroupLayoutArr = new BindGroupLayout[1];
        BindGroupLayout sampleR0 = BindGroupLayouts.SAMPLER0;
        bindGroupLayoutArr[0] = sampleR0;
        RenderPipeline renderPipeline = resolveRenderPipeline6("wet_copy", colorTargetState2, bindGroupLayoutArr);
        renderPipeline29 = renderPipeline;
        ColorTargetState colorTargetState3 = ColorTargetState.DEFAULT;
        BindGroupLayout[] bindGroupLayoutArr2 = new BindGroupLayout[2];
        BindGroupLayout bindGroupLayout2 = bindGroupLayout5;
        bindGroupLayoutArr2[0] = bindGroupLayout2;
        BindGroupLayout sampler0Sampler1 = BindGroupLayouts.SAMPLER0_SAMPLER1;
        bindGroupLayoutArr2[1] = sampler0Sampler1;
        RenderPipeline renderPipeline2 = resolveRenderPipeline6("wet_trace", colorTargetState3, bindGroupLayoutArr2);
        renderPipeline30 = renderPipeline2;
        ColorTargetState colorTargetState4 = ColorTargetState.DEFAULT;
        BindGroupLayout[] bindGroupLayoutArr3 = new BindGroupLayout[1];
        BindGroupLayout sampleR02 = BindGroupLayouts.SAMPLER0;
        bindGroupLayoutArr3[0] = sampleR02;
        RenderPipeline renderPipeline3 = resolveRenderPipeline6("wet_soften", colorTargetState4, bindGroupLayoutArr3);
        renderPipeline31 = renderPipeline3;
        BlendFactor one = BlendFactor.ONE;
        BlendFactor oneMinusSrcAlpha = BlendFactor.ONE_MINUS_SRC_ALPHA;
        BlendFactor zero = BlendFactor.ZERO;
        BlendFactor one2 = BlendFactor.ONE;
        BlendFunction blendFunction = new BlendFunction(one, oneMinusSrcAlpha, zero, one2);
        ColorTargetState colorTargetState = new ColorTargetState(blendFunction);
        BindGroupLayout[] bindGroupLayoutArr4 = new BindGroupLayout[2];
        BindGroupLayout bindGroupLayout3 = bindGroupLayout5;
        bindGroupLayoutArr4[0] = bindGroupLayout3;
        BindGroupLayout sampler0Sampler12 = BindGroupLayouts.SAMPLER0_SAMPLER1;
        bindGroupLayoutArr4[1] = sampler0Sampler12;
        RenderPipeline renderPipeline4 = resolveRenderPipeline6("wet_world", colorTargetState, bindGroupLayoutArr4);
        renderPipeline32 = renderPipeline4;
        GpuBuffer[] gpuBufferArr = new GpuBuffer[4];
        gpuBufferArray = gpuBufferArr;
    }
}
