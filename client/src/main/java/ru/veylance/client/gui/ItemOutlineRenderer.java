package ru.veylance.client.gui;
import ru.veylance.client.module.visuals.ItemESPModule;
import ru.veylance.client.module.ModuleRegistry;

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
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder;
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
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class ItemOutlineRenderer {
    public static final int count1249 = -16513786;
    private static final int count1250 = 2;
    private static final RenderPipeline renderPipeline14;
    private static final RenderPipeline renderPipeline15;
    private static final RenderPipeline renderPipeline16;
    private static final RenderPipeline renderPipeline17;
    private static GpuTexture gpuTexture14;
    private static GpuTexture gpuTexture15;
    private static GpuTexture gpuTexture16;
    private static GpuTexture gpuTexture17;
    private static GpuTextureView gpuTextureView16;
    private static GpuTextureView gpuTextureView17;
    private static GpuTextureView gpuTextureView18;
    private static GpuTextureView gpuTextureView19;

    private ItemOutlineRenderer() {
    }

    public static boolean draw(RenderTarget renderTarget) {
        ItemESPModule obj = ItemESPModule.active();
        RenderTarget renderTarget2 = Minecraft.getInstance().gameRenderer.mainRenderTarget();
        if (obj != null
            && renderTarget != null
            && renderTarget.getColorTextureView() != null
            && renderTarget2 != null
            && renderTarget2.getColorTextureView() != null
            && renderTarget2.getDepthTextureView() != null) {
            process385(renderTarget);
            float f = Math.max(0.3F, 10 * renderTarget2.height / 1080.0F * 0.25F / 2.0F);
            int i = ((ItemESPModule)ModuleRegistry.INSTANCE.getByClass(ItemESPModule.class)).getColors()[0];
            DynamicGpuData dynamicUniforms = RenderSystem.getDynamicUniforms();
            GpuBufferSlice gpuBufferSlice = dynamicUniforms.writeTransform(new Matrix4f(), new Vector4f(1.0F), new Vector3f(f, 0.0F, 0.0F), new Matrix4f());
            GpuBufferSlice gpuBufferSlice2 = dynamicUniforms.writeTransform(new Matrix4f(), new Vector4f(1.0F), new Vector3f(0.0F, f, 0.0F), new Matrix4f());
            GpuBufferSlice gpuBufferSlice3 = dynamicUniforms.writeTransform(
                new Matrix4f(
                    obj.check312() ? 1.0F : 0.0F,
                    obj.intensity(),
                    obj.fillOpacity(),
                    obj.check313() ? 1.0F : 0.0F,
                    0.0F,
                    0.0F,
                    0.0F,
                    0.0F,
                    0.0F,
                    0.0F,
                    0.0F,
                    0.0F,
                    0.0F,
                    0.0F,
                    0.0F,
                    0.0F
                ),
                new Vector4f((i >> 16 & 0xFF) / 255.0F, (i >> 8 & 0xFF) / 255.0F, (i & 0xFF) / 255.0F, 1.0F),
                new Vector3f(),
                new Matrix4f()
            );
            GpuSampler clampToEdge = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            process386(renderTarget2);
            GpuSampler clampToEdge2 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);

            try (RenderPass renderPass = commandEncoder.createRenderPass(((Supplier)(() -> ItemOutlineRenderer.readValue11())), gpuTextureView19, Optional.empty())) {
                renderPass.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline15));
                renderPass.setUniform("Sampler0", renderTarget2.getColorTextureView(), clampToEdge2);
                renderPass.draw(3, 1, 0, 0);
            }

            try (RenderPass renderPass2 = commandEncoder.createRenderPass(((Supplier)(() -> ItemOutlineRenderer.readValue12())), gpuTextureView16, Optional.empty())) {
                renderPass2.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline14));
                renderPass2.setUniform("Sampler0", renderTarget.getColorTextureView(), clampToEdge);
                renderPass2.setUniform("Sampler1", gpuTextureView19, clampToEdge);
                renderPass2.draw(3, 1, 0, 0);
            }

            try (RenderPass renderPass3 = commandEncoder.createRenderPass(((Supplier)(() -> ItemOutlineRenderer.readValue13())), gpuTextureView17, Optional.empty())) {
                renderPass3.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline16));
                renderPass3.setUniform("DynamicTransforms", gpuBufferSlice);
                renderPass3.setUniform("Sampler0", gpuTextureView16, clampToEdge);
                renderPass3.draw(3, 1, 0, 0);
            }

            try (RenderPass renderPass4 = commandEncoder.createRenderPass(((Supplier)(() -> ItemOutlineRenderer.readValue14())), gpuTextureView18, Optional.empty())) {
                renderPass4.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline16));
                renderPass4.setUniform("DynamicTransforms", gpuBufferSlice2);
                renderPass4.setUniform("Sampler0", gpuTextureView17, clampToEdge);
                renderPass4.draw(3, 1, 0, 0);
            }

            try (RenderPass renderPass5 = commandEncoder.createRenderPass(((Supplier)(() -> ItemOutlineRenderer.readValue15())), renderTarget2.getColorTextureView(), Optional.empty())) {
                renderPass5.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline17));
                renderPass5.setUniform("Globals", RenderSystem.getGlobalSettingsUniform());
                renderPass5.setUniform("DynamicTransforms", gpuBufferSlice3);
                renderPass5.setUniform("Sampler0", renderTarget.getColorTextureView(), clampToEdge);
                renderPass5.setUniform("Sampler1", gpuTextureView18, clampToEdge);
                renderPass5.setUniform("Sampler2", gpuTextureView19, clampToEdge);
                renderPass5.draw(3, 1, 0, 0);
            }

            return true;
        } else {
            return false;
        }
    }

    private static void process386(RenderTarget renderTarget) {
        GpuFormat format = renderTarget.getColorTexture().getFormat();
        if (gpuTexture17 == null || gpuTexture17.isClosed() || gpuTexture17.getWidth(0) != renderTarget.width || gpuTexture17.getHeight(0) != renderTarget.height || gpuTexture17.getFormat() != format) {
            GpuTexture obj = gpuTexture17;
            GpuTextureView gpuTextureView = gpuTextureView19;
            GpuDevice device = RenderSystem.getDevice();
            gpuTexture17 = device.createTexture("Veylance item ESP scene", 12, format, renderTarget.width, renderTarget.height, 1, 1);
            gpuTextureView19 = device.createTextureView(gpuTexture17);
            if (obj != null) {
                RenderSystem.queueFencedTask(makeRunnable316(gpuTextureView, obj));
            }
        }
    }

    private static void process385(RenderTarget renderTarget) {
        GpuFormat format = renderTarget.getColorTexture().getFormat();
        int i = Math.max(1, (renderTarget.width + 2 - 1) / 2);
        int i2 = Math.max(1, (renderTarget.height + 2 - 1) / 2);
        if (gpuTexture16 == null || gpuTexture16.isClosed() || gpuTexture16.getWidth(0) != i || gpuTexture16.getHeight(0) != i2 || gpuTexture16.getFormat() != format) {
            GpuTexture[] obj = new GpuTexture[]{gpuTexture14, gpuTexture15, gpuTexture16};
            GpuTextureView[] gpuTextureViewArr = new GpuTextureView[]{gpuTextureView16, gpuTextureView17, gpuTextureView18};
            GpuDevice device = RenderSystem.getDevice();
            gpuTexture14 = device.createTexture("Veylance item ESP mask", 12, format, i, i2, 1, 1);
            gpuTexture15 = device.createTexture("Veylance item ESP blur horizontal", 12, format, i, i2, 1, 1);
            gpuTexture16 = device.createTexture("Veylance item ESP blur", 12, format, i, i2, 1, 1);
            gpuTextureView16 = device.createTextureView(gpuTexture14);
            gpuTextureView17 = device.createTextureView(gpuTexture15);
            gpuTextureView18 = device.createTextureView(gpuTexture16);
            if (obj[0] != null) {
                RenderSystem.queueFencedTask(makeRunnable317(gpuTextureViewArr, obj));
            }
        }
    }

    private static RenderPipeline resolveRenderPipeline4(String str, String str2, BindGroupLayout bindGroupLayout, ColorTargetState colorTargetState, boolean flag, boolean flag2) {
        Builder obj = RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath("veylance", "pipeline/" + str))
            .withVertexShader(Identifier.fromNamespaceAndPath("veylance", "core/ui_blur"))
            .withFragmentShader(Identifier.fromNamespaceAndPath("veylance", "core/" + str2));
        if (flag2) {
            obj.withBindGroupLayout(BindGroupLayouts.GLOBALS);
        }

        if (flag) {
            obj.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS);
        }

        return obj.withBindGroupLayout(bindGroupLayout).withColorTargetState(colorTargetState).withPrimitiveTopology(PrimitiveTopology.TRIANGLES).build();
    }

    private static void lmb_prepare_0(GpuTextureView[] gpuTextureViewArr, GpuTexture[] gpuTextureArr) {
        for (GpuTextureView gpuTextureView : gpuTextureViewArr) {
            gpuTextureView.close();
        }

        for (GpuTexture gpuTexture : gpuTextureArr) {
            gpuTexture.close();
        }
    }

    private static void lmb_prepareScene_0(GpuTextureView gpuTextureView, GpuTexture gpuTexture) {
        gpuTextureView.close();
        gpuTexture.close();
    }

    private static String lmb_draw_4() {
        return "Veylance item ESP";
    }

    private static String lmb_draw_3() {
        return "Veylance item ESP blur";
    }

    private static String lmb_draw_2() {
        return "Veylance item ESP blur";
    }

    private static String lmb_draw_1() {
        return "Veylance item ESP mask";
    }

    private static String lmb_draw_0() {
        return "Veylance item ESP scene";
    }

    public static Runnable makeRunnable316(GpuTextureView gpuTextureView, GpuTexture gpuTexture) {
        return () -> { ItemOutlineRenderer.writeValue6(gpuTextureView, gpuTexture); };
    }

    public static Runnable makeRunnable317(GpuTextureView[] gpuTextureViewArr, GpuTexture[] gpuTextureArr) {
        return () -> { ItemOutlineRenderer.writeValue7(gpuTextureViewArr, gpuTextureArr); };
    }

    public static String readValue11() {
        return lmb_draw_0();
    }

    public static String readValue12() {
        return lmb_draw_1();
    }

    public static String readValue13() {
        return lmb_draw_2();
    }

    public static String readValue14() {
        return lmb_draw_3();
    }

    public static String readValue15() {
        return lmb_draw_4();
    }

    public static void writeValue6(GpuTextureView gpuTextureView, GpuTexture gpuTexture) {
        lmb_prepareScene_0(gpuTextureView, gpuTexture);
    }

    public static void writeValue7(GpuTextureView[] gpuTextureViewArr, GpuTexture[] gpuTextureArr) {
        lmb_prepare_0(gpuTextureViewArr, gpuTextureArr);
    }

    static {
        BindGroupLayout sampler0Sampler1 = BindGroupLayouts.SAMPLER0_SAMPLER1;
        ColorTargetState colorTargetState2 = ColorTargetState.DEFAULT;
        RenderPipeline renderPipeline = resolveRenderPipeline4("item_mask", "item_mask", sampler0Sampler1, colorTargetState2, false, false);
        renderPipeline14 = renderPipeline;
        BindGroupLayout sampleR0 = BindGroupLayouts.SAMPLER0;
        ColorTargetState colorTargetState3 = ColorTargetState.DEFAULT;
        RenderPipeline renderPipeline2 = resolveRenderPipeline4("item_scene_copy", "wet_copy", sampleR0, colorTargetState3, false, false);
        renderPipeline15 = renderPipeline2;
        BindGroupLayout sampleR02 = BindGroupLayouts.SAMPLER0;
        ColorTargetState colorTargetState4 = ColorTargetState.DEFAULT;
        RenderPipeline renderPipeline3 = resolveRenderPipeline4("hand_blur_rgba_item", "hand_blur_rgba", sampleR02, colorTargetState4, true, false);
        renderPipeline16 = renderPipeline3;
        BindGroupLayout sampler0Sampler1Sampler2 = BindGroupLayouts.SAMPLER0_SAMPLER1_SAMPLER2;
        BlendFactor one = BlendFactor.ONE;
        BlendFactor oneMinusSrcAlpha = BlendFactor.ONE_MINUS_SRC_ALPHA;
        BlendFunction blendFunction = new BlendFunction(one, oneMinusSrcAlpha);
        ColorTargetState colorTargetState = new ColorTargetState(blendFunction);
        RenderPipeline renderPipeline4 = resolveRenderPipeline4("item_esp", "item_esp", sampler0Sampler1Sampler2, colorTargetState, true, true);
        renderPipeline17 = renderPipeline4;
    }

}
