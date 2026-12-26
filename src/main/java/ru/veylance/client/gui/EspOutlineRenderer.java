package ru.veylance.client.gui;
import ru.veylance.client.module.visuals.ItemESPModule;
import ru.veylance.client.module.visuals.ShaderESPModule;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder;
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Snippet;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;
import java.util.stream.Stream;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.DynamicGpuData;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;
import ru.veylance.mixin.GameRendererAccessor;

public final class EspOutlineRenderer {
    private static final int count1245 = 2;
    private static final float ratio1700 = 2.4F;
    private static final int count1246 = 4;
    private static final float ratio1701 = 4.8F;
    private static final BindGroupLayout bindGroupLayout1;
    private static final RenderPipeline renderPipeline1;
    private static final RenderPipeline renderPipeline6;
    private static final RenderPipeline renderPipeline7;
    private static final RenderPipeline[] renderPipelineArray;
    private static final double coord378 = 3600.0;
    private static final double coord379 = Math.PI * 2;
    private static final int[] countArray88;
    private static boolean enabled485 = true;
    private static final RenderPipeline renderPipeline8;
    private static final RenderPipeline renderPipeline9;
    public static final int count1247 = -16711165;
    private static GpuTexture gpuTexture1;
    private static GpuTexture gpuTexture4;
    private static GpuTexture gpuTexture5;
    private static GpuTexture gpuTexture6;
    private static GpuTexture gpuTexture7;
    private static RenderTarget renderTarget1;
    private static RenderTarget renderTarget4;
    private static boolean enabled486;
    private static GpuTexture gpuTexture8;
    private static GpuTextureView gpuTextureView1;
    private static boolean enabled487;
    private static double coord380;
    private static long stamp495;
    private static GpuTextureView gpuTextureView4;
    private static GpuTextureView gpuTextureView5;
    private static GpuTextureView gpuTextureView6;
    private static GpuTextureView gpuTextureView7;
    private static GpuTextureView gpuTextureView8;

    public static GpuTextureView resolveGpuTextureView(GpuTextureView gpuTextureView) {
        enabled487 = false;
        if (ShaderESPModule.active() != null && gpuTextureView != null) {
            int width = gpuTextureView.getWidth(0);
            int height = gpuTextureView.getHeight(0);
            if (gpuTexture8 == null || gpuTexture8.isClosed() || gpuTexture8.getWidth(0) != width || gpuTexture8.getHeight(0) != height) {
                GpuTexture obj = gpuTexture8;
                GpuTextureView gpuTextureView2 = gpuTextureView1;
                GpuDevice device = RenderSystem.getDevice();
                gpuTexture8 = device.createTexture("Veylance ESP outline depth", 15, GpuFormat.D32_FLOAT, width, height, 1, 1);
                gpuTextureView1 = device.createTextureView(gpuTexture8);
                if (obj != null) {
                    RenderSystem.queueFencedTask(makeRunnable360(gpuTextureView2, obj));
                }
            }

            enabled487 = true;
            return gpuTextureView1;
        } else {
            return null;
        }
    }

    public static void process381() {
        enabled487 = false;
    }

    public static RenderPipeline resolveRenderPipeline(RenderPipeline renderPipeline) {
        if (!enabled487) {
            return renderPipeline;
        } else if (renderPipeline == RenderPipelines.OUTLINE_CULL) {
            return renderPipeline8;
        } else {
            return renderPipeline == RenderPipelines.OUTLINE_NO_CULL ? renderPipeline9 : renderPipeline;
        }
    }

    public static void reset47(RenderTarget renderTarget) {
        renderTarget1 = renderTarget;
        enabled486 = false;
    }

    public static void reset45() {
        RenderTarget obj = renderTarget1;
        renderTarget1 = null;
        enabled486 = obj != null && check335(obj);
    }

    public static void reset46(RenderTarget renderTarget) {
        renderTarget4 = renderTarget;
    }

    public static boolean check337() {
        return ShaderESPModule.active() != null || ItemESPModule.active() != null;
    }

    public static boolean check335(RenderTarget renderTarget) {
        boolean obj = draw(renderTarget);
        boolean flag = ItemOutlineRenderer.draw(renderTarget);
        return obj || flag;
    }

    public static boolean check336() {
        boolean obj = enabled486;
        enabled486 = false;
        return obj;
    }

    private EspOutlineRenderer() {
    }

    public static boolean draw(RenderTarget renderTarget) {
        ShaderESPModule obj = ShaderESPModule.active();
        Minecraft minecraft = Minecraft.getInstance();
        RenderTarget renderTarget2 = minecraft.gameRenderer.mainRenderTarget();
        RenderTarget renderTarget3 = renderTarget4 != null && renderTarget4.getDepthTextureView() != null ? renderTarget4 : renderTarget2;
        if (obj != null
            && renderTarget != null
            && renderTarget.getColorTextureView() != null
            && renderTarget2 != null
            && renderTarget2.getColorTextureView() != null
            && renderTarget3 != null
            && renderTarget3.getDepthTextureView() != null) {
            process383(renderTarget);
            float f = renderTarget2.height / 1080.0F;
            float f2 = Math.max(0.6F, obj.glowSize() * f * 0.5F / 2.0F);
            int[] colors = obj.getColors();
            int i = colors[0];
            int i2 = colors[1];
            float f3 = compute244(obj.speed());
            Vector4f vector4f = new Vector4f();
            Vector3f vector3f = new Vector3f();
            Matrix4f matrix = new Matrix4f().zero();
            float f4 = camera(minecraft, vector4f, vector3f, matrix);
            enabled485 = true;
            GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms()
                .writeTransform(
                    new Matrix4f(
                        obj.check326() ? 1.0F : 0.0F,
                        obj.outline() ? 1.0F : 0.0F,
                        obj.fillOpacity(),
                        obj.brightness(),
                        obj.glowStrength(),
                        obj.glowSize() * f,
                        f,
                        f3,
                        (i2 >> 16 & 0xFF) / 255.0F,
                        (i2 >> 8 & 0xFF) / 255.0F,
                        (i2 & 0xFF) / 255.0F,
                        0.0F,
                        vector4f.x,
                        vector4f.y,
                        vector4f.z,
                        vector4f.w
                    ),
                    new Vector4f((i >> 16 & 0xFF) / 255.0F, (i >> 8 & 0xFF) / 255.0F, (i & 0xFF) / 255.0F, f4),
                    vector3f,
                    matrix
                );
            GpuSampler clampToEdge = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();

            try (RenderPass renderPass = commandEncoder.createRenderPass(((Supplier)(() -> EspOutlineRenderer.readValue106())), gpuTextureView4, Optional.empty())) {
                renderPass.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline1));
                renderPass.setUniform("Sampler0", renderTarget.getColorTextureView(), clampToEdge);
                renderPass.draw(3, 1, 0, 0);
            }

            blur(commandEncoder, gpuTextureView4, gpuTextureView6, f2, 0);
            GpuTextureView gpuTextureView = gpuTextureView4;
            if (!obj.throughArmor()) {
                try (RenderPass renderPass2 = commandEncoder.createRenderPass(((Supplier)(() -> EspOutlineRenderer.readValue107())), gpuTextureView8, Optional.empty())) {
                    renderPass2.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline6));
                    renderPass2.setUniform("Sampler0", renderTarget.getColorTextureView(), clampToEdge);
                    renderPass2.draw(3, 1, 0, 0);
                }

                gpuTextureView = gpuTextureView8;
            }

            blur(commandEncoder, gpuTextureView, gpuTextureView7, 4.8F * f / 2.0F, 40);

            try (RenderPass renderPass3 = commandEncoder.createRenderPass(((Supplier)(() -> EspOutlineRenderer.readValue108())), renderTarget2.getColorTextureView(), Optional.empty())) {
                renderPass3.setPipeline(RenderSystem.getCompiledPipeline(renderPipelineArray[obj.blendColor22()]));
                renderPass3.setUniform("DynamicTransforms", gpuBufferSlice);
                renderPass3.setUniform("Sampler0", renderTarget.getColorTextureView(), clampToEdge);
                renderPass3.setUniform("Sampler1", gpuTextureView6, clampToEdge);
                renderPass3.setUniform("Sampler2", renderTarget3.getDepthTextureView(), clampToEdge);
                renderPass3.setUniform("Sampler3", gpuTextureView7, clampToEdge);
                renderPass3.draw(3, 1, 0, 0);
            }

            return true;
        } else {
            return false;
        }
    }

    public static int computeIndex173(Entity entity) {
        if (enabled485) {
            process382();
        }

        int id = entity.getId();

        for (int i = 0; i < countArray88.length; i++) {
            if (countArray88[i] == id) {
                int obj = i + 1;
                return (obj >> 2 & 1) << 16 | (obj >> 1 & 1) << 8 | obj & 1;
            }
        }

        return 0;
    }

    private static void process382() {
        enabled485 = false;
        Minecraft minecraft = Minecraft.getInstance();
        ShaderESPModule shaderESPModule = ShaderESPModule.active();
        if (shaderESPModule != null && minecraft.level != null) {
            Camera obj = minecraft.gameRenderer.mainCamera();
            Vec3 vec = obj.position();
            Frustum cullFrustum = obj.getCullFrustum();
            ArrayList list = new ArrayList();

            for (Entity entity : minecraft.level.entitiesForRendering()) {
                if (shaderESPModule.isValid31(entity) && cullFrustum.isVisible(entity.getBoundingBox().inflate(0.5))) {
                    list.add(entity);
                }
            }

            list.sort(Comparator.comparingDouble(makeToDoubleFunction7(vec)));
            double[] doubles = new double[countArray88.length];

            for (int i4 = 0; i4 < countArray88.length; i4++) {
                doubles[i4] = -1.0;

                for (Entity entity2 : (Iterable<Entity>)(Object)(list)) {
                    if (entity2.getId() == countArray88[i4]) {
                        doubles[i4] = entity2.position().distanceTo(vec);
                        break;
                    }
                }

                if (doubles[i4] < 0.0) {
                    countArray88[i4] = -1;
                }
            }

            for (int i5 = 0; i5 < Math.min(list.size(), countArray88.length); i5++) {
                Entity obj3 = (Entity)list.get(i5);
                int id = obj3.getId();
                if (!Arrays.stream(countArray88).anyMatch(makeIntPredicate5(id))) {
                    double obj2 = obj3.position().distanceTo(vec);
                    int i = -1;
                    int i2 = 0;

                    for (int i3 = 0; i3 < countArray88.length; i3++) {
                        if (doubles[i3] < 0.0 && i < 0) {
                            i = i3;
                        }

                        if (doubles[i3] > doubles[i2]) {
                            i2 = i3;
                        }
                    }

                    if (i < 0) {
                        if (obj2 * 1.25 + 1.0 >= doubles[i2]) {
                            continue;
                        }

                        i = i2;
                    }

                    countArray88[i] = id;
                    doubles[i] = obj2;
                }
            }
        } else {
            Arrays.fill(countArray88, -1);
        }
    }

    private static float camera(Minecraft mc, Vector4f vector4f2, Vector3f vector3f2, Matrix4f matrix) {
        GameRenderState obj = mc.gameRenderer.gameRenderState();
        CameraRenderState cameraRenderState = obj.levelRenderState.cameraRenderState;
        if (!cameraRenderState.initialized) {
            return 1.0F;
        }

        PoseStack poseStack = new PoseStack();
        GameRendererAccessor gameRenderer = (GameRendererAccessor)mc.gameRenderer;
        gameRenderer.veylance$bobHurt(cameraRenderState, poseStack);
        if (obj.optionsRenderState.bobView) {
            gameRenderer.veylance$bobView(cameraRenderState, poseStack);
        }

        Matrix4f obj2 = new Matrix4f(poseStack.last().pose()).mul(cameraRenderState.viewRotationMatrix);
        Quaternionf quaternionf = obj2.getNormalizedRotation(new Quaternionf()).conjugate();
        vector4f2.set(quaternionf.x, quaternionf.y, quaternionf.z, quaternionf.w);
        double d = Math.toRadians(cameraRenderState.yRot);
        float f = (float)Math.tan(Math.toRadians(mc.options.fov().get().intValue()) * 0.5);
        vector3f2.set((float)(d % 402.1238596594935), f, 1.0F / cameraRenderState.projectionMatrix.m00());
        float gameTimeDeltaPartialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vector4f vector4f = new Vector4f();
        Vector3f vector3f = new Vector3f();

        for (int i = 0; i < countArray88.length; i++) {
            Entity obj3 = countArray88[i] >= 0 && mc.level != null ? mc.level.getEntity(countArray88[i]) : null;
            if (obj3 != null && !obj3.isRemoved()) {
                float obj4 = obj3.getType().getDimensions().height() * 0.5F;
                Vec3 position = obj3.getPosition(gameTimeDeltaPartialTick);
                vector4f.set(
                        (float)(position.x - cameraRenderState.pos.x),
                        (float)(position.y + obj4 - cameraRenderState.pos.y),
                        (float)(position.z - cameraRenderState.pos.z),
                        1.0F
                    )
                    .mul(obj2);
                float f2 = (float)Math.sqrt(vector4f.x * vector4f.x + vector4f.y * vector4f.y + vector4f.z * vector4f.z);
                if (!(f2 < 0.05F)) {
                    quaternionf.transform(vector3f.set(vector4f.x, vector4f.y, vector4f.z).div(f2));
                    matrix.setColumn(
                        i,
                        new Vector4f(
                            (float)Math.atan2(-vector3f.x, vector3f.z),
                            (float)Math.asin(Math.clamp(vector3f.y, -1.0F, 1.0F)),
                            obj4 / f2,
                            obj3.getId() * -1640531535 >>> 22 & 1023
                        )
                    );
                }
            }
        }

        return 1.0F / cameraRenderState.projectionMatrix.m11();

    }

    private static float compute244(float f) {
        long obj = System.nanoTime();
        double d = stamp495 == 0L ? 0.0 : Math.min(0.25, Math.max(0.0, (obj - stamp495) / 1.0E9));
        stamp495 = obj;
        coord380 = (coord380 + d * f) % 3600.0;
        return (float)coord380;
    }

    private static void blur(CommandEncoder commandEncoder, GpuTextureView gpuTextureView, GpuTextureView gpuTextureView2, float f, int i) {
        int obj = 1;

        while (obj < 4 && 2.4F * measure30(obj) < f) {
            obj++;
        }

        float obj2 = f / measure30(obj);
        DynamicGpuData dynamicUniforms = RenderSystem.getDynamicUniforms();
        GpuSampler clampToEdge = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);

        for (int i2 = 0; i2 < obj; i2++) {
            float obj3 = obj2 * (1 << i2) * 0.5F;
            GpuBufferSlice gpuBufferSlice = dynamicUniforms.writeTransform(
                new Matrix4f(), new Vector4f(1.0F), new Vector3f(obj3, 0.0F, i + i2 * 2), new Matrix4f()
            );
            GpuBufferSlice gpuBufferSlice2 = dynamicUniforms.writeTransform(
                new Matrix4f(), new Vector4f(1.0F), new Vector3f(0.0F, obj3, i + i2 * 2 + 1), new Matrix4f()
            );
            GpuTextureView gpuTextureView3 = i2 == 0 ? gpuTextureView : gpuTextureView2;

            try (RenderPass renderPass = commandEncoder.createRenderPass(((Supplier)(() -> EspOutlineRenderer.readValue111())), gpuTextureView5, Optional.empty())) {
                renderPass.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline7));
                renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
                renderPass.setUniform("Sampler0", gpuTextureView3, clampToEdge);
                renderPass.draw(3, 1, 0, 0);
            }

            try (RenderPass renderPass2 = commandEncoder.createRenderPass(((Supplier)(() -> EspOutlineRenderer.readValue112())), gpuTextureView2, Optional.empty())) {
                renderPass2.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline7));
                renderPass2.setUniform("DynamicTransforms", gpuBufferSlice2);
                renderPass2.setUniform("Sampler0", gpuTextureView5, clampToEdge);
                renderPass2.draw(3, 1, 0, 0);
            }
        }
    }

    private static float measure30(int i) {
        return (float)Math.sqrt(((1 << 2 * i) - 1) / 3.0);
    }

    private static void process383(RenderTarget renderTarget) {
        GpuFormat format = renderTarget.getColorTexture().getFormat();
        int i = Math.max(1, (renderTarget.width + 2 - 1) / 2);
        int i2 = Math.max(1, (renderTarget.height + 2 - 1) / 2);
        if (gpuTexture5 == null || gpuTexture5.isClosed() || gpuTexture5.getWidth(0) != i || gpuTexture5.getHeight(0) != i2 || gpuTexture5.getFormat() != format) {
            GpuTexture[] obj = new GpuTexture[]{gpuTexture1, gpuTexture4, gpuTexture5, gpuTexture6, gpuTexture7};
            GpuTextureView[] gpuTextureViewArr = new GpuTextureView[]{gpuTextureView4, gpuTextureView5, gpuTextureView6, gpuTextureView7, gpuTextureView8};
            GpuDevice device = RenderSystem.getDevice();
            gpuTexture1 = device.createTexture("Veylance ESP mask", 12, format, i, i2, 1, 1);
            gpuTexture4 = device.createTexture("Veylance ESP blur horizontal", 12, format, i, i2, 1, 1);
            gpuTexture5 = device.createTexture("Veylance ESP blur", 12, format, i, i2, 1, 1);
            gpuTexture6 = device.createTexture("Veylance ESP fill blur", 12, format, i, i2, 1, 1);
            gpuTexture7 = device.createTexture("Veylance ESP fill mask", 12, format, i, i2, 1, 1);
            gpuTextureView4 = device.createTextureView(gpuTexture1);
            gpuTextureView5 = device.createTextureView(gpuTexture4);
            gpuTextureView6 = device.createTextureView(gpuTexture5);
            gpuTextureView7 = device.createTextureView(gpuTexture6);
            gpuTextureView8 = device.createTextureView(gpuTexture7);
            if (obj[0] != null) {
                RenderSystem.queueFencedTask(makeRunnable361(gpuTextureViewArr, obj));
            }
        }
    }

    private static RenderPipeline resolveRenderPipeline2(String str, String str2, String str3, BindGroupLayout bindGroupLayout, ColorTargetState colorTargetState, boolean flag, boolean flag2) {
        Builder obj = RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath("veylance", "pipeline/" + str))
            .withVertexShader(Identifier.fromNamespaceAndPath("veylance", "core/ui_blur"))
            .withFragmentShader(Identifier.fromNamespaceAndPath("veylance", "core/" + str2));
        if (str3 != null) {
            obj.withShaderDefine(str3);
        }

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
            if (gpuTextureView != null) {
                gpuTextureView.close();
            }
        }

        for (GpuTexture gpuTexture : gpuTextureArr) {
            if (gpuTexture != null) {
                gpuTexture.close();
            }
        }
    }

    private static String lmb_blur_1() {
        return "Veylance ESP blur";
    }

    private static String lmb_blur_0() {
        return "Veylance ESP blur";
    }

    private static boolean lmb_pickTargets_1(int i, int i2) {
        return i2 == i;
    }

    private static double lmb_pickTargets_0(Vec3 vec, Entity entity) {
        return entity.position().distanceToSqr(vec);
    }

    private static String lmb_draw_2() {
        return "Veylance ESP";
    }

    private static String lmb_draw_1() {
        return "Veylance ESP fill mask";
    }

    private static String lmb_draw_0() {
        return "Veylance ESP mask";
    }

    private static void lmb_outlineDepth_0(GpuTextureView gpuTextureView, GpuTexture gpuTexture) {
        gpuTextureView.close();
        gpuTexture.close();
    }

    private static RenderPipeline[] lmb_SHADES_0(int i) {
        return new RenderPipeline[i];
    }

    private static RenderPipeline lmb_static_0(String str) {
        return resolveRenderPipeline2(
            "esp_shader_" + str.toLowerCase(Locale.ROOT),
            "esp_shader",
            "MODE_" + str.toUpperCase(Locale.ROOT),
            bindGroupLayout1,
            new ColorTargetState(new BlendFunction(BlendFactor.ONE, BlendFactor.ONE_MINUS_SRC_ALPHA)),
            true,
            false
        );
    }

    private static Function<String, RenderPipeline> resolveFunction94() {
        return ((Function)((_p0) -> EspOutlineRenderer.readValue113((String)_p0)));
    }

    private static IntFunction resolveIntFunction() {
        return ((IntFunction)((_p0) -> EspOutlineRenderer.readValue114(_p0)));
    }

    public static Runnable makeRunnable360(GpuTextureView gpuTextureView, GpuTexture gpuTexture) {
        return () -> { EspOutlineRenderer.writeValue86(gpuTextureView, gpuTexture); };
    }

    public static ToDoubleFunction makeToDoubleFunction7(Vec3 vec) {
        return (_p0) -> EspOutlineRenderer.readValue109(vec, (Entity)_p0);
    }

    public static IntPredicate makeIntPredicate5(int i) {
        return new EspOutlineRenderer.IntPredicateHandler5(i);
    }

    public static Runnable makeRunnable361(GpuTextureView[] gpuTextureViewArr, GpuTexture[] gpuTextureArr) {
        return () -> { EspOutlineRenderer.writeValue88(gpuTextureViewArr, gpuTextureArr); };
    }

    public static void writeValue86(GpuTextureView gpuTextureView, GpuTexture gpuTexture) {
        lmb_outlineDepth_0(gpuTextureView, gpuTexture);
    }

    public static String readValue106() {
        return lmb_draw_0();
    }

    public static String readValue107() {
        return lmb_draw_1();
    }

    public static String readValue108() {
        return lmb_draw_2();
    }

    public static double readValue109(Vec3 vec, Entity entity) {
        return lmb_pickTargets_0(vec, entity);
    }

    public static boolean readValue110(int i, int i2) {
        return lmb_pickTargets_1(i, i2);
    }

    public static String readValue111() {
        return lmb_blur_0();
    }

    public static String readValue112() {
        return lmb_blur_1();
    }

    public static void writeValue88(GpuTextureView[] gpuTextureViewArr, GpuTexture[] gpuTextureArr) {
        lmb_prepare_0(gpuTextureViewArr, gpuTextureArr);
    }

    public static RenderPipeline readValue113(String str) {
        return lmb_static_0(str);
    }

    public static RenderPipeline[] readValue114(int i) {
        return lmb_SHADES_0(i);
    }

    static {
        com.mojang.renderpearl.api.pipeline.BindGroupLayout.Builder obj = BindGroupLayout.builder();
        UniformType combinedImageSampler = UniformType.COMBINED_IMAGE_SAMPLER;
        com.mojang.renderpearl.api.pipeline.BindGroupLayout.Builder builder2 = obj.withUniform("Sampler0", combinedImageSampler);
        UniformType combinedImageSampler2 = UniformType.COMBINED_IMAGE_SAMPLER;
        com.mojang.renderpearl.api.pipeline.BindGroupLayout.Builder builder3 = builder2.withUniform("Sampler1", combinedImageSampler2);
        UniformType combinedImageSampler3 = UniformType.COMBINED_IMAGE_SAMPLER;
        com.mojang.renderpearl.api.pipeline.BindGroupLayout.Builder builder4 = builder3.withUniform("Sampler2", combinedImageSampler3);
        UniformType combinedImageSampler4 = UniformType.COMBINED_IMAGE_SAMPLER;
        BindGroupLayout bindGroupLayout = builder4.withUniform("Sampler3", combinedImageSampler4).build();
        bindGroupLayout1 = bindGroupLayout;
        BindGroupLayout sampleR0 = BindGroupLayouts.SAMPLER0;
        ColorTargetState colorTargetState = ColorTargetState.DEFAULT;
        RenderPipeline renderPipeline = resolveRenderPipeline2("esp_mask", "esp_mask", (String)null, sampleR0, colorTargetState, false, false);
        renderPipeline1 = renderPipeline;
        BindGroupLayout sampleR02 = BindGroupLayouts.SAMPLER0;
        ColorTargetState colorTargetState2 = ColorTargetState.DEFAULT;
        RenderPipeline renderPipeline2 = resolveRenderPipeline2("esp_fill_mask", "esp_mask", "FILL_ONLY", sampleR02, colorTargetState2, false, false);
        renderPipeline6 = renderPipeline2;
        BindGroupLayout sampleR03 = BindGroupLayouts.SAMPLER0;
        ColorTargetState colorTargetState3 = ColorTargetState.DEFAULT;
        RenderPipeline renderPipeline3 = resolveRenderPipeline2("esp_blur", "esp_blur", (String)null, sampleR03, colorTargetState3, true, false);
        renderPipeline7 = renderPipeline3;
        Stream stream2 = ShaderESPModule.entries141.stream();
        Function function = resolveFunction94();
        Stream stream3 = stream2.map(function);
        IntFunction intFunction = resolveIntFunction();
        Object[] args = stream3.toArray(intFunction);
        RenderPipeline[] renderPipelineArr = (RenderPipeline[])args;
        renderPipelineArray = renderPipelineArr;
        int[] ints = new int[]{-1, -1, -1, -1};
        countArray88 = ints;
        Snippet[] snippetArr = new Snippet[1];
        Snippet outlineSnippet = RenderPipelines.OUTLINE_SNIPPET;
        snippetArr[0] = outlineSnippet;
        Builder builder5 = RenderPipeline.builder(snippetArr);
        Identifier id = Identifier.fromNamespaceAndPath("veylance", "pipeline/esp_outline_cull");
        Builder builder6 = builder5.withLocation(id);
        DepthStencilState depthStencilState = DepthStencilState.DEFAULT;
        RenderPipeline renderPipeline4 = builder6.withDepthStencilState(depthStencilState).build();
        renderPipeline8 = renderPipeline4;
        Snippet[] snippetArr2 = new Snippet[1];
        Snippet outlineSnippet2 = RenderPipelines.OUTLINE_SNIPPET;
        snippetArr2[0] = outlineSnippet2;
        Builder builder7 = RenderPipeline.builder(snippetArr2);
        Identifier id2 = Identifier.fromNamespaceAndPath("veylance", "pipeline/esp_outline_no_cull");
        Builder builder8 = builder7.withLocation(id2).withCull(false);
        DepthStencilState depthStencilState2 = DepthStencilState.DEFAULT;
        RenderPipeline renderPipeline5 = builder8.withDepthStencilState(depthStencilState2).build();
        renderPipeline9 = renderPipeline5;
    }

    public static final class IntPredicateHandler5 implements IntPredicate {
        private final int capture0;

        public IntPredicateHandler5(int i) {
            this.capture0 = i;
        }

        @Override
        public boolean test(int i) {
            return EspOutlineRenderer.readValue110(this.capture0, i);
        }
    }

}
