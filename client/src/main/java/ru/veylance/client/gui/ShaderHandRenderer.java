package ru.veylance.client.gui;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.visuals.ShaderHandModule;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.DynamicGpuData;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class ShaderHandRenderer {
    private static final int count1248 = 2;
    private static final RenderPipeline renderPipeline10;
    private static final RenderPipeline renderPipeline11;
    private static final RenderPipeline renderPipeline12;
    private static final RenderPipeline renderPipeline13;
    private static GpuTexture gpuTexture9;
    private static GpuTexture gpuTexture10;
    private static GpuTexture gpuTexture11;
    private static GpuTexture gpuTexture12;
    private static GpuTexture gpuTexture13;
    private static GpuTextureView gpuTextureView9;
    private static GpuTextureView gpuTextureView10;
    private static GpuTextureView gpuTextureView11;
    private static GpuTextureView gpuTextureView12;
    private static GpuTextureView gpuTextureView13;
    private static boolean enabled488;
    private static boolean enabled489 = true;
    private static GpuTextureView gpuTextureView14;
    private static GpuTextureView gpuTextureView15;
    private static long stamp496;
    private static float ratio1702;
    private static float ratio1703;
    private static final float ratio1704 = 0.3F;
    private static final float ratio1705 = 0.012F;
    private static final float ratio1706 = 25.0F;

    private ShaderHandRenderer() {
    }

    public static void reset48(GpuTextureView gpuTextureView, GpuTextureView gpuTextureView2) {
        gpuTextureView14 = gpuTextureView;
        gpuTextureView15 = gpuTextureView2;
    }

    public static void draw() {
        GpuTextureView obj = gpuTextureView14;
        GpuTextureView gpuTextureView = gpuTextureView15;
        gpuTextureView14 = null;
        gpuTextureView15 = null;
        ShaderHandModule shaderHandModule = (ShaderHandModule)ModuleRegistry.INSTANCE.getByClass(ShaderHandModule.class);
        Minecraft minecraft = Minecraft.getInstance();
        RenderTarget renderTarget = minecraft.gameRenderer.mainRenderTarget();
        long l = System.nanoTime();
        if (obj != null
            && gpuTextureView != null
            && shaderHandModule != null
            && shaderHandModule.isEnabled()
            && renderTarget != null
            && renderTarget.getColorTextureView() != null
            && minecraft.player != null) {
            float obj2 = stamp496 == 0L ? 0.016666668F : Math.min(0.1F, Math.max(5.0E-4F, (float)(l - stamp496) / 1.0E9F));
            if (l - stamp496 > 250000000L) {
                enabled489 = true;
            }

            stamp496 = l;
            process384(renderTarget);
            float yRot = minecraft.player.getYRot();
            float xRot = minecraft.player.getXRot();
            float f = 0.0F;
            float f2 = 0.0F;
            float f3 = 0.0F;
            if (!Float.isNaN(ratio1702) && !enabled489) {
                double obj3 = Math.max(10.0F, minecraft.gameRenderer.mainCamera().getFov());
                double d = (double)renderTarget.width / Math.max(1, renderTarget.height);
                double d2 = Math.toDegrees(2.0 * Math.atan(Math.tan(Math.toRadians(obj3) / 2.0) * d));
                float f4 = (float)(-Mth.wrapDegrees(yRot - ratio1702) / d2);
                float f5 = (float)((xRot - ratio1703) / obj3) * 1.0F;
                f3 = (float)Math.sqrt(f4 * f4 + f5 * f5);
                f = Mth.clamp(f4 * 0.3F, -0.012F, 0.012F);
                f2 = Mth.clamp(f5 * 0.3F, -0.012F, 0.012F);
            }

            ratio1702 = yRot;
            ratio1703 = xRot;
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            GpuTexture gpuTexture = enabled488 ? gpuTexture11 : gpuTexture10;
            GpuTexture gpuTexture2 = enabled488 ? gpuTexture10 : gpuTexture11;
            GpuTextureView gpuTextureView2 = enabled488 ? gpuTextureView11 : gpuTextureView10;
            GpuTextureView gpuTextureView3 = enabled488 ? gpuTextureView10 : gpuTextureView11;
            enabled488 = !enabled488;
            if (enabled489) {
                commandEncoder.clearColorTexture(gpuTexture, new Vector4f(0.0F, 0.0F, 0.0F, 0.0F));
                enabled489 = false;
            }

            int[] colors = shaderHandModule.getColors();
            int i = shaderHandModule.mode();
            float f17 = renderTarget.height / 1080.0F;
            DynamicGpuData dynamicUniforms = RenderSystem.getDynamicUniforms();
            GpuBufferSlice gpuBufferSlice = dynamicUniforms.writeTransform(
                new Matrix4f(), resolveVector4f(colors[0], 1.0F), new Vector3f(shaderHandModule.itemColor() ? 1.0F : 0.0F, 0.0F, 0.0F), new Matrix4f()
            );
            float f6 = (float)(l / 1.0E9 % 3600.0);
            float f7;
            float f8;
            float f9;
            float f10;
            float f11;
            float f12;
            float f13;
            float f14;
            float f15;
            switch (i) {
                case 1:
                    f7 = shaderHandModule.trail() <= 0.0F ? 0.0F : 0.03F + shaderHandModule.trail() * 0.08F;
                    f8 = 0.35F;
                    f9 = 0.0F;
                    f10 = 0.0F;
                    f11 = 0.0F;
                    f12 = 0.6F * obj2;
                    f13 = 1.0F;
                    f14 = 0.0F;
                    f15 = 0.4F + shaderHandModule.glow() * 0.6F;
                    break;
                case 2:
                    f7 = 0.06F + shaderHandModule.height() * 0.1F;
                    f8 = 0.6F;
                    f9 = shaderHandModule.turbulence() * 0.9F;
                    f10 = 0.5F + shaderHandModule.speed() * 2.2F;
                    f11 = (0.4F + shaderHandModule.speed()) * 95.0F * shaderHandModule.height() * obj2 * f17 / 2.0F;
                    f12 = 0.9F * obj2;
                    f13 = 9.0F * f17 / 2.0F;
                    f14 = 0.85F;
                    f15 = 0.7F;
                    break;
                default:
                    f7 = 0.1F + shaderHandModule.length() * 0.28F;
                    f8 = 1.4F;
                    f9 = shaderHandModule.swirl();
                    f10 = shaderHandModule.speed();
                    f11 = (0.2F + shaderHandModule.speed()) * 24.0F * obj2 * f17 / 2.0F;
                    f12 = Math.max(0.005882353F, 0.12F * obj2);
                    f13 = 30.0F * f17 / 2.0F;
                    f14 = 0.35F;
                    f15 = 2.0F;
            }

            float obj4 = f7 <= 0.0F ? 0.0F : (float)Math.exp(-obj2 / Math.max(0.02F, f7) - f3 * 25.0F);
            GpuBufferSlice gpuBufferSlice2 = dynamicUniforms.writeTransform(
                new Matrix4f(f, f2, obj4, f8, f9, f10, f6, f11, f12, Math.max(1.0F, f13), f14, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F),
                new Vector4f(1.0F),
                new Vector3f(),
                new Matrix4f()
            );
            float f16 = Math.max(0.3F, f15 * 12.0F * f17 / 2.0F * 0.5F * 0.7071F);
            GpuBufferSlice gpuBufferSlice3 = dynamicUniforms.writeTransform(new Matrix4f(), new Vector4f(1.0F), new Vector3f(f16, 0.0F, 0.0F), new Matrix4f());
            GpuBufferSlice gpuBufferSlice4 = dynamicUniforms.writeTransform(new Matrix4f(), new Vector4f(1.0F), new Vector3f(0.0F, f16, 0.0F), new Matrix4f());
            Vector4f vector4f = resolveVector4f(colors[1], 1.0F);
            GpuBufferSlice gpuBufferSlice5 = dynamicUniforms.writeTransform(
                new Matrix4f(
                    i,
                    f6,
                    shaderHandModule.width() * f17,
                    shaderHandModule.flow() * (0.3F + shaderHandModule.speed()),
                    vector4f.x,
                    vector4f.y,
                    vector4f.z,
                    shaderHandModule.itemColor() ? 1.0F : 0.0F,
                    shaderHandModule.fill() ? 1.0F : 0.0F,
                    shaderHandModule.fillOpacity(),
                    shaderHandModule.density(),
                    shaderHandModule.glow(),
                    1.0F,
                    0.0F,
                    0.0F,
                    0.0F
                ),
                resolveVector4f(colors[0], shaderHandModule.intensity()),
                new Vector3f(),
                new Matrix4f()
            );
            GpuSampler clampToEdge = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
            GpuSampler clampToEdge2 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);

            try (RenderPass renderPass = commandEncoder.createRenderPass(((Supplier)(() -> ShaderHandRenderer.readValue1016())), gpuTextureView9, Optional.empty())) {
                renderPass.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline10));
                renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
                renderPass.setUniform("Sampler0", obj, clampToEdge);
                renderPass.setUniform("Sampler1", gpuTextureView, clampToEdge);
                renderPass.draw(3, 1, 0, 0);
            }

            try (RenderPass renderPass2 = commandEncoder.createRenderPass(((Supplier)(() -> ShaderHandRenderer.readValue1017())), gpuTextureView3, Optional.empty())) {
                renderPass2.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline11));
                renderPass2.setUniform("DynamicTransforms", gpuBufferSlice2);
                renderPass2.setUniform("Sampler0", gpuTextureView2, clampToEdge2);
                renderPass2.setUniform("Sampler1", gpuTextureView9, clampToEdge2);
                renderPass2.draw(3, 1, 0, 0);
            }

            try (RenderPass renderPass3 = commandEncoder.createRenderPass(((Supplier)(() -> ShaderHandRenderer.readValue1018())), gpuTextureView12, Optional.empty())) {
                renderPass3.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline12));
                renderPass3.setUniform("DynamicTransforms", gpuBufferSlice3);
                renderPass3.setUniform("Sampler0", gpuTextureView3, clampToEdge);
                renderPass3.draw(3, 1, 0, 0);
            }

            try (RenderPass renderPass4 = commandEncoder.createRenderPass(((Supplier)(() -> ShaderHandRenderer.readValue1019())), gpuTextureView13, Optional.empty())) {
                renderPass4.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline12));
                renderPass4.setUniform("DynamicTransforms", gpuBufferSlice4);
                renderPass4.setUniform("Sampler0", gpuTextureView12, clampToEdge);
                renderPass4.draw(3, 1, 0, 0);
            }

            try (RenderPass renderPass5 = commandEncoder.createRenderPass(((Supplier)(() -> ShaderHandRenderer.readValue1020())), gpuTextureView12, Optional.empty())) {
                renderPass5.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline12));
                renderPass5.setUniform("DynamicTransforms", gpuBufferSlice3);
                renderPass5.setUniform("Sampler0", gpuTextureView13, clampToEdge);
                renderPass5.draw(3, 1, 0, 0);
            }

            try (RenderPass renderPass6 = commandEncoder.createRenderPass(((Supplier)(() -> ShaderHandRenderer.readValue1021())), gpuTextureView13, Optional.empty())) {
                renderPass6.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline12));
                renderPass6.setUniform("DynamicTransforms", gpuBufferSlice4);
                renderPass6.setUniform("Sampler0", gpuTextureView12, clampToEdge);
                renderPass6.draw(3, 1, 0, 0);
            }

            try (RenderPass renderPass7 = commandEncoder.createRenderPass(((Supplier)(() -> ShaderHandRenderer.readValue1022())), renderTarget.getColorTextureView(), Optional.empty())) {
                renderPass7.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline13));
                renderPass7.setUniform("DynamicTransforms", gpuBufferSlice5);
                renderPass7.setUniform("Sampler0", obj, clampToEdge);
                renderPass7.setUniform("Sampler1", gpuTextureView13, clampToEdge2);
                renderPass7.setUniform("Sampler2", gpuTextureView3, clampToEdge2);
                renderPass7.draw(3, 1, 0, 0);
            }
        } else {
            enabled489 = true;
            ratio1702 = Float.NaN;
        }
    }

    private static Vector4f resolveVector4f(int i, float f) {
        return new Vector4f((i >> 16 & 0xFF) / 255.0F, (i >> 8 & 0xFF) / 255.0F, (i & 0xFF) / 255.0F, f);
    }

    private static void process384(RenderTarget renderTarget) {
        GpuFormat format = renderTarget.getColorTexture().getFormat();
        int i = Math.max(1, (renderTarget.width + 2 - 1) / 2);
        int i2 = Math.max(1, (renderTarget.height + 2 - 1) / 2);
        if (gpuTexture13 == null || gpuTexture13.isClosed() || gpuTexture13.getWidth(0) != i || gpuTexture13.getHeight(0) != i2 || gpuTexture13.getFormat() != format) {
            GpuTexture[] obj = new GpuTexture[]{gpuTexture9, gpuTexture10, gpuTexture11, gpuTexture12, gpuTexture13};
            GpuTextureView[] gpuTextureViewArr = new GpuTextureView[]{gpuTextureView9, gpuTextureView10, gpuTextureView11, gpuTextureView12, gpuTextureView13};
            GpuDevice device = RenderSystem.getDevice();
            gpuTexture9 = device.createTexture("Veylance hand colour", 13, format, i, i2, 1, 1);
            gpuTexture10 = device.createTexture("Veylance hand trail A", 13, format, i, i2, 1, 1);
            gpuTexture11 = device.createTexture("Veylance hand trail B", 13, format, i, i2, 1, 1);
            gpuTexture12 = device.createTexture("Veylance hand glow horizontal", 13, format, i, i2, 1, 1);
            gpuTexture13 = device.createTexture("Veylance hand glow", 13, format, i, i2, 1, 1);
            gpuTextureView9 = device.createTextureView(gpuTexture9);
            gpuTextureView10 = device.createTextureView(gpuTexture10);
            gpuTextureView11 = device.createTextureView(gpuTexture11);
            gpuTextureView12 = device.createTextureView(gpuTexture12);
            gpuTextureView13 = device.createTextureView(gpuTexture13);
            CommandEncoder commandEncoder = device.createCommandEncoder();
            commandEncoder.clearColorTexture(gpuTexture10, new Vector4f(0.0F, 0.0F, 0.0F, 0.0F));
            commandEncoder.clearColorTexture(gpuTexture11, new Vector4f(0.0F, 0.0F, 0.0F, 0.0F));
            enabled489 = false;
            if (obj[0] != null) {
                RenderSystem.queueFencedTask(makeRunnable79(gpuTextureViewArr, obj));
            }
        }
    }

    private static RenderPipeline resolveRenderPipeline3(String str, BindGroupLayout bindGroupLayout, ColorTargetState colorTargetState) {
        return RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath("veylance", "pipeline/" + str))
            .withVertexShader(Identifier.fromNamespaceAndPath("veylance", "core/ui_blur"))
            .withFragmentShader(Identifier.fromNamespaceAndPath("veylance", "core/" + str))
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(bindGroupLayout)
            .withColorTargetState(colorTargetState)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .build();
    }

    private static void lmb_prepare_0(GpuTextureView[] gpuTextureViewArr, GpuTexture[] gpuTextureArr) {
        for (GpuTextureView gpuTextureView : gpuTextureViewArr) {
            gpuTextureView.close();
        }

        for (GpuTexture gpuTexture : gpuTextureArr) {
            gpuTexture.close();
        }
    }

    private static String lmb_draw_6() {
        return "Veylance hand shader";
    }

    private static String lmb_draw_5() {
        return "Veylance hand glow";
    }

    private static String lmb_draw_4() {
        return "Veylance hand glow";
    }

    private static String lmb_draw_3() {
        return "Veylance hand glow";
    }

    private static String lmb_draw_2() {
        return "Veylance hand glow";
    }

    private static String lmb_draw_1() {
        return "Veylance hand trail";
    }

    private static String lmb_draw_0() {
        return "Veylance hand colour";
    }

    public static Runnable makeRunnable79(GpuTextureView[] gpuTextureViewArr, GpuTexture[] gpuTextureArr) {
        return () -> { ShaderHandRenderer.writeValue635(gpuTextureViewArr, gpuTextureArr); };
    }

    public static String readValue1016() {
        return lmb_draw_0();
    }

    public static String readValue1017() {
        return lmb_draw_1();
    }

    public static String readValue1018() {
        return lmb_draw_2();
    }

    public static String readValue1019() {
        return lmb_draw_3();
    }

    public static String readValue1020() {
        return lmb_draw_4();
    }

    public static String readValue1021() {
        return lmb_draw_5();
    }

    public static String readValue1022() {
        return lmb_draw_6();
    }

    public static void writeValue635(GpuTextureView[] gpuTextureViewArr, GpuTexture[] gpuTextureArr) {
        lmb_prepare_0(gpuTextureViewArr, gpuTextureArr);
    }

    static {
        BindGroupLayout sampler0Sampler1 = BindGroupLayouts.SAMPLER0_SAMPLER1;
        ColorTargetState colorTargetState2 = ColorTargetState.DEFAULT;
        RenderPipeline renderPipeline = resolveRenderPipeline3("hand_color", sampler0Sampler1, colorTargetState2);
        renderPipeline10 = renderPipeline;
        BindGroupLayout sampler0Sampler12 = BindGroupLayouts.SAMPLER0_SAMPLER1;
        ColorTargetState colorTargetState3 = ColorTargetState.DEFAULT;
        RenderPipeline renderPipeline2 = resolveRenderPipeline3("hand_trail", sampler0Sampler12, colorTargetState3);
        renderPipeline11 = renderPipeline2;
        BindGroupLayout sampleR0 = BindGroupLayouts.SAMPLER0;
        ColorTargetState colorTargetState4 = ColorTargetState.DEFAULT;
        RenderPipeline renderPipeline3 = resolveRenderPipeline3("hand_blur_rgba", sampleR0, colorTargetState4);
        renderPipeline12 = renderPipeline3;
        BindGroupLayout sampler0Sampler1Sampler2 = BindGroupLayouts.SAMPLER0_SAMPLER1_SAMPLER2;
        BlendFactor one = BlendFactor.ONE;
        BlendFactor oneMinusSrcAlpha = BlendFactor.ONE_MINUS_SRC_ALPHA;
        BlendFunction blendFunction = new BlendFunction(one, oneMinusSrcAlpha);
        ColorTargetState colorTargetState = new ColorTargetState(blendFunction);
        RenderPipeline renderPipeline4 = resolveRenderPipeline3("hand_shader", sampler0Sampler1Sampler2, colorTargetState);
        renderPipeline13 = renderPipeline4;
        float f = Float.intBitsToFloat(2143289344);
        ratio1702 = f;
        float f2 = Float.intBitsToFloat(2143289344);
        ratio1703 = f2;
    }

}
