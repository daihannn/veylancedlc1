package ru.veylance.client.gui;
import ru.veylance.client.module.visuals.CrystalGlowModule;
import ru.veylance.client.module.ModuleRegistry;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder;
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Snippet;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import net.fabricmc.fabric.api.client.rendering.v1.SubmitRenderPhases;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.object.crystal.EndCrystalModel;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
import net.minecraft.client.renderer.entity.state.EndCrystalRenderState;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer.Submit;
import net.minecraft.client.renderer.oit.OitPipelineSet;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class CrystalGlowRenderer {
    private static final long stamp494;
    private static final int[][] countArray87;
    private static final float[][] ratioArray182;
    private static final float[][] ratioArray183;
    private static int count1243;
    private static int count1244;

    private CrystalGlowRenderer() {
    }

    public static void process379() {
        count1243 = 0;
        count1244 = 0;
    }

    public static int computeIndex171() {
        return count1243;
    }

    public static int computeIndex172() {
        return count1244;
    }

    public static void render180(
        EndCrystalModel endCrystalModel, EndCrystalRenderState endCrystalRenderState, PoseStack poseStack2, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState, CrystalGlowModule crystalGlowModule
    ) {
        float obj = crystalGlowModule.compute207();
        float f = crystalGlowModule.resolveSliderSetting29().getValue().intValue() / 100.0F;
        double d = crystalGlowModule.resolveSliderSetting28().getValue().intValue();
        if (!(obj <= 0.002F) && !(f <= 0.001F) && !endCrystalRenderState.isInvisible && Double.isFinite(endCrystalRenderState.distanceToCameraSq) && !(endCrystalRenderState.distanceToCameraSq > d * d)
            )
         {
            float obj2 = (float)Math.sqrt(Math.max(0.0, endCrystalRenderState.distanceToCameraSq));
            float f2 = 1.0F - smooth((obj2 - (float)d * 0.85F) / ((float)d * 0.15F));
            float f3 = obj * f2 * crystalGlowModule.resolveSliderSetting30().getValue().intValue() / 100.0F;
            if (!(f3 <= 0.002F)) {
                endCrystalModel.setupAnim(endCrystalRenderState);
                PoseStack poseStack = new PoseStack();
                poseStack.scale(2.0F, 2.0F, 2.0F);
                poseStack.translate(0.0F, -0.5F, 0.0F);
                endCrystalModel.outerGlass.translateAndRotate(poseStack);
                Matrix4f matrix4f = new Matrix4f(poseStack.last().pose());
                endCrystalModel.innerGlass.translateAndRotate(poseStack);
                Matrix4f matrix4f2 = new Matrix4f(poseStack.last().pose());
                endCrystalModel.cube.translateAndRotate(poseStack);
                Matrix4f matrix4f3 = new Matrix4f(poseStack.last().pose());
                float f4 = crystalGlowModule.resolveSliderSetting31().getValue().intValue() / 10.0F;
                float f5 = (float)((System.nanoTime() - stamp494) / 1.0E9 * f4 % 4096.0);
                f5 += endCrystalRenderState.ageInTicks * 7.0E-4F;
                float f6 = crystalGlowModule.check306() ? 8.0F : 0.0F;
                float f7 = f6 + Mth.clamp(f, 0.0F, 2.0F) * 0.1F;
                int i = ((CrystalGlowModule)ModuleRegistry.INSTANCE.getByClass(CrystalGlowModule.class)).getColors()[0];
                CrystalGlowRenderer.Mesh mesh = new CrystalGlowRenderer.Mesh(72, f5);
                CrystalGlowRenderer.Mesh.writeValue431(mesh, matrix4f, 0.252F, color(i, f3 * 0.82F), f7);
                CrystalGlowRenderer.Mesh.writeValue431(mesh, matrix4f2, 0.253F, color(i, f3 * 0.7F), f7 + 1.0F);
                CrystalGlowRenderer.Mesh.writeValue431(mesh, matrix4f3, 0.254F, color(i, f3 * 0.95F), f7 + 2.0F);
                CrystalGlowRenderer.Mesh mesh2 = new CrystalGlowRenderer.Mesh(128, f5);
                CrystalGlowRenderer.Mesh.writeValue431(mesh2, matrix4f, 0.255F, color(i, f3 * 0.88F), f7);
                CrystalGlowRenderer.Mesh.writeValue431(mesh2, matrix4f2, 0.256F, color(i, f3 * 0.74F), f7 + 1.0F);
                CrystalGlowRenderer.Mesh.writeValue431(mesh2, matrix4f3, 0.257F, color(i, f3 * 0.96F), f7 + 2.0F);
                if (crystalGlowModule.resolveBooleanSetting33().getValue()) {
                    Vector3f obj3 = new Vector3f(1.0F, 0.0F, 0.0F).rotate(cameraRenderState.orientation);
                    Vector3f vector3f2 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(cameraRenderState.orientation);
                    Vector3f vector3f = new Vector3f(0.0F, 2.0F + EndCrystalRenderer.getY(endCrystalRenderState.ageInTicks), 0.0F);
                    CrystalGlowRenderer.Mesh.writeValue438(mesh2, vector3f, obj3, vector3f2, 1.48F, color(i, f3 * 0.42F), f7 + 3.0F);
                    CrystalGlowRenderer.Mesh.writeValue438(mesh2, vector3f, obj3, vector3f2, 0.82F, color(i, f3 * 0.52F), f7 + 3.0F);
                }

                render181(submitNodeCollector, poseStack2, CrystalGlowRenderer.Pipelines.readValue597(), mesh);
                render181(submitNodeCollector, poseStack2, CrystalGlowRenderer.Pipelines.readValue605(), mesh2);
                count1243++;
                count1244 = count1244 + CrystalGlowRenderer.Mesh.readValue616(mesh) + CrystalGlowRenderer.Mesh.readValue616(mesh2);
            }
        }
    }

    private static void render181(SubmitNodeCollector submitNodeCollector, PoseStack poseStack, RenderType renderType, CrystalGlowRenderer.Mesh mesh) {
        CustomGeometryRenderer obj = makeCustomGeometryRenderer11(mesh);
        if (!Minecraft.getInstance().options.improvedTransparency().get()) {
            submitNodeCollector.submitCustom(SubmitRenderPhases.AFTER_TERRAIN, new Submit(poseStack.last().copy(), renderType, obj));
        } else {
            submitNodeCollector.submitCustomGeometry(poseStack, renderType, obj);
        }
    }

    private static float smooth(float f) {
        float obj = Mth.clamp(f, 0.0F, 1.0F);
        return obj * obj * (3.0F - 2.0F * obj);
    }

    private static int color(int i, float f) {
        return Mth.clamp(Math.round(f * 255.0F), 0, 255) << 24 | i;
    }

    private static Identifier id(String str) {
        return Identifier.fromNamespaceAndPath("veylance", str);
    }

    private static void lmb_submit_0(CrystalGlowRenderer.Mesh mesh, Pose pose, VertexConsumer vertexConsumer) {
        for (int i = 0; i < CrystalGlowRenderer.Mesh.readValue616(mesh); i++) {
            int obj = i * 3;
            int i2 = i * 2;
            vertexConsumer.addVertex(
                    pose,
                    CrystalGlowRenderer.Mesh.readValue627(mesh)[obj],
                    CrystalGlowRenderer.Mesh.readValue627(mesh)[obj + 1],
                    CrystalGlowRenderer.Mesh.readValue627(mesh)[obj + 2]
                )
                .setUv(CrystalGlowRenderer.Mesh.readValue636(mesh)[i2], CrystalGlowRenderer.Mesh.readValue636(mesh)[i2 + 1])
                .setColor(CrystalGlowRenderer.Mesh.readValue642(mesh)[i])
                .setNormal(
                    pose,
                    CrystalGlowRenderer.Mesh.readValue651(mesh)[obj],
                    CrystalGlowRenderer.Mesh.readValue651(mesh)[obj + 1],
                    CrystalGlowRenderer.Mesh.readValue651(mesh)[obj + 2]
                )
                .setUv3(CrystalGlowRenderer.Mesh.readValue661(mesh), CrystalGlowRenderer.Mesh.readValue672(mesh)[i]);
        }
    }

    public static CustomGeometryRenderer makeCustomGeometryRenderer11(CrystalGlowRenderer.Mesh mesh) {
        return (_p0, _p1) -> { CrystalGlowRenderer.writeValue668(mesh, _p0, _p1); };
    }

    public static float[][] readValue988() {
        return ratioArray182;
    }

    public static int[][] readValue989() {
        return countArray87;
    }

    public static float[][] readValue990() {
        return ratioArray183;
    }

    public static Identifier readValue1011(String str) {
        return id(str);
    }

    public static void writeValue668(CrystalGlowRenderer.Mesh mesh, Pose pose, VertexConsumer vertexConsumer) {
        lmb_submit_0(mesh, pose, vertexConsumer);
    }

    static {
        long obj = System.nanoTime();
        stamp494 = obj;
        int[][] ints = new int[6][];
        int[] ints2 = new int[]{0, 3, 2, 1};
        ((Object[])ints)[0] = ints2;
        int[] ints3 = new int[]{4, 5, 6, 7};
        ((Object[])ints)[1] = ints3;
        int[] ints4 = new int[]{0, 4, 7, 3};
        ((Object[])ints)[2] = ints4;
        int[] ints5 = new int[]{1, 2, 6, 5};
        ((Object[])ints)[3] = ints5;
        int[] ints6 = new int[]{0, 1, 5, 4};
        ((Object[])ints)[4] = ints6;
        int[] ints7 = new int[]{3, 7, 6, 2};
        ((Object[])ints)[5] = ints7;
        countArray87 = ints;
        float[][] floats = new float[6][];
        float[] floats2 = new float[]{0.0F, 0.0F, 0.0F};
        float f = -1.0F;
        floats2[2] = f;
        ((Object[])floats)[0] = floats2;
        float[] floats3 = new float[]{0.0F, 0.0F, 1.0F};
        ((Object[])floats)[1] = floats3;
        float[] floats4 = new float[3];
        float f2 = -1.0F;
        floats4[0] = f2;
        floats4[1] = 0.0F;
        floats4[2] = 0.0F;
        ((Object[])floats)[2] = floats4;
        float[] floats5 = new float[]{1.0F, 0.0F, 0.0F};
        ((Object[])floats)[3] = floats5;
        float[] floats6 = new float[]{0.0F, 0.0F, 0.0F};
        float f3 = -1.0F;
        floats6[1] = f3;
        floats6[2] = 0.0F;
        ((Object[])floats)[4] = floats6;
        float[] floats7 = new float[]{0.0F, 1.0F, 0.0F};
        ((Object[])floats)[5] = floats7;
        ratioArray182 = floats;
        float[][] floats8 = new float[4][];
        float[] floats9 = new float[]{0.0F, 0.0F};
        ((Object[])floats8)[0] = floats9;
        float[] floats10 = new float[]{0.0F, 1.0F};
        ((Object[])floats8)[1] = floats10;
        float[] floats11 = new float[]{1.0F, 1.0F};
        ((Object[])floats8)[2] = floats11;
        float[] floats12 = new float[]{1.0F, 0.0F};
        ((Object[])floats8)[3] = floats12;
        ratioArray183 = floats8;
    }

    public static final class Mesh {
        private final float[] ratioArray178;
        private final float[] ratioArray179;
        private final float[] ratioArray180;
        private final float[] ratioArray181;
        private final int[] countArray86;
        private final float ratio1699;
        private int count1242;

        public Mesh(int i, float f) {
            this.ratioArray178 = new float[i * 3];
            this.ratioArray179 = new float[i * 3];
            this.ratioArray180 = new float[i * 2];
            this.ratioArray181 = new float[i];
            this.countArray86 = new int[i];
            this.ratio1699 = f;
        }

        private void cube(Matrix4f matrix, float f, int i, float f2) {
            Vector3f[] obj = new Vector3f[8];

            for (int i2 = 0; i2 < 8; i2++) {
                float obj2 = i2 != 1 && i2 != 2 && i2 != 5 && i2 != 6 ? -f : f;
                float f3 = i2 != 2 && i2 != 3 && i2 != 6 && i2 != 7 ? -f : f;
                float f4 = i2 >= 4 ? f : -f;
                obj[i2] = matrix.transformPosition(new Vector3f(obj2, f3, f4));
            }

            for (int i3 = 0; i3 < 6; i3++) {
                Vector3f obj3 = matrix.transformDirection(new Vector3f(CrystalGlowRenderer.readValue988()[i3])).normalize();

                for (int i4 = 0; i4 < 4; i4++) {
                    this.process380(
                        obj[CrystalGlowRenderer.readValue989()[i3][i4]],
                        obj3,
                        CrystalGlowRenderer.readValue990()[i4][0],
                        CrystalGlowRenderer.readValue990()[i4][1],
                        i,
                        f2
                    );
                }
            }
        }

        private void aura(Vector3f vector3f, Vector3f vector3f2, Vector3f vector3f3, float f, int i, float f2) {
            Vector3f obj = new Vector3f(vector3f2).cross(vector3f3).normalize();
            this.process380(new Vector3f(vector3f).fma(-f, vector3f2).fma(-f, vector3f3), obj, 0.0F, 0.0F, i, f2);
            this.process380(new Vector3f(vector3f).fma(-f, vector3f2).fma(f, vector3f3), obj, 0.0F, 1.0F, i, f2);
            this.process380(new Vector3f(vector3f).fma(f, vector3f2).fma(f, vector3f3), obj, 1.0F, 1.0F, i, f2);
            this.process380(new Vector3f(vector3f).fma(f, vector3f2).fma(-f, vector3f3), obj, 1.0F, 0.0F, i, f2);
        }

        private void process380(Vector3f vector3f, Vector3f vector3f2, float f, float f2, int i, float f3) {
            int obj = this.count1242 * 3;
            int i2 = this.count1242 * 2;
            this.ratioArray178[obj] = vector3f.x;
            this.ratioArray178[obj + 1] = vector3f.y;
            this.ratioArray178[obj + 2] = vector3f.z;
            this.ratioArray179[obj] = vector3f2.x;
            this.ratioArray179[obj + 1] = vector3f2.y;
            this.ratioArray179[obj + 2] = vector3f2.z;
            this.ratioArray180[i2] = f;
            this.ratioArray180[i2 + 1] = f2;
            this.countArray86[this.count1242] = i;
            this.ratioArray181[this.count1242++] = f3;
        }

        public static void writeValue431(CrystalGlowRenderer.Mesh mesh, Matrix4f matrix, float f, int i, float f2) {
            mesh.cube(matrix, f, i, f2);
        }

        public static void writeValue438(CrystalGlowRenderer.Mesh mesh, Vector3f vector3f, Vector3f vector3f2, Vector3f vector3f3, float f, int i, float f2) {
            mesh.aura(vector3f, vector3f2, vector3f3, f, i, f2);
        }

        public static int readValue616(CrystalGlowRenderer.Mesh mesh) {
            return mesh.count1242;
        }

        public static float[] readValue627(CrystalGlowRenderer.Mesh mesh) {
            return mesh.ratioArray178;
        }

        public static float[] readValue636(CrystalGlowRenderer.Mesh mesh) {
            return mesh.ratioArray180;
        }

        public static int[] readValue642(CrystalGlowRenderer.Mesh mesh) {
            return mesh.countArray86;
        }

        public static float[] readValue651(CrystalGlowRenderer.Mesh mesh) {
            return mesh.ratioArray179;
        }

        public static float readValue661(CrystalGlowRenderer.Mesh mesh) {
            return mesh.ratio1699;
        }

        public static float[] readValue672(CrystalGlowRenderer.Mesh mesh) {
            return mesh.ratioArray181;
        }
    }

    public static final class Pipelines {
        private static final VertexFormat vertexFormat2;
        private static final RenderType renderType19;
        private static final RenderType renderType20;

        private Pipelines() {
        }

        private static RenderType type(String str, boolean flag) {
            Builder obj = RenderPipeline.builder()
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withVertexShader(CrystalGlowRenderer.readValue1011("core/crystal_glow"))
                .withFragmentShader(CrystalGlowRenderer.readValue1011("core/crystal_glow"))
                .withVertexBinding(0, vertexFormat2)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withCull(false);
            if (flag) {
                obj.withShaderDefine("CRYSTAL_EMISSION");
            }

            Snippet obj2 = obj.buildSnippet();
            BlendFunction blendFunction = flag ? new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE) : BlendFunction.TRANSLUCENT;
            RenderPipeline renderPipeline = RenderPipeline.builder(obj2)
                .withLocation(CrystalGlowRenderer.readValue1011("pipeline/" + str))
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withColorTargetState(new ColorTargetState(blendFunction))
                .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
                .build();
            Builder builder2 = RenderPipeline.builder(obj2);
            if (flag) {
                builder2.withShaderDefine("OIT_ADDITIVE");
            }

            return RenderType.create(
                "veylance_" + str,
                RenderSetup.builder(renderPipeline).setOitPipelines(OitPipelineSet.builder("veylance_" + str, builder2).build()).sortOnUpload().createRenderSetup()
            );
        }

        public static RenderType readValue597() {
            return renderType19;
        }

        public static RenderType readValue605() {
            return renderType20;
        }

        static {
            com.mojang.renderpearl.api.vertex.VertexFormat.Builder obj = VertexFormat.builder(0);
            GpuFormat rgb32Float = GpuFormat.RGB32_FLOAT;
            com.mojang.renderpearl.api.vertex.VertexFormat.Builder builder2 = obj.addAttribute("Position", rgb32Float);
            GpuFormat rg32Float = GpuFormat.RG32_FLOAT;
            com.mojang.renderpearl.api.vertex.VertexFormat.Builder builder3 = builder2.addAttribute("UV0", rg32Float);
            GpuFormat rgba8Unorm = GpuFormat.RGBA8_UNORM;
            com.mojang.renderpearl.api.vertex.VertexFormat.Builder builder4 = builder3.addAttribute("Color", rgba8Unorm);
            GpuFormat rgba8Snorm = GpuFormat.RGBA8_SNORM;
            com.mojang.renderpearl.api.vertex.VertexFormat.Builder builder5 = builder4.addAttribute("Normal", rgba8Snorm);
            GpuFormat rg32Float2 = GpuFormat.RG32_FLOAT;
            VertexFormat vertexFormat = builder5.addAttribute("UV3", rg32Float2).build();
            vertexFormat2 = vertexFormat;
            RenderType renderType = type("crystal_glass", false);
            renderType19 = renderType;
            RenderType renderType2 = type("crystal_glow", true);
            renderType20 = renderType2;
        }
    }

}
