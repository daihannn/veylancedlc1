package ru.veylance.client.util;
import ru.veylance.client.gui.WorldBlurRenderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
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
import java.util.Optional;
import net.fabricmc.fabric.api.client.rendering.v1.SubmitRenderPhases;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer.Submit;
import net.minecraft.client.renderer.oit.OitPipelineSet;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderSetup.RenderSetupBuilder;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class ClientRenderTypes {
    private static Frustum cullFrustum;
    private static Vec3 cameraPosition;

    private ClientRenderTypes() {
    }

    public static RenderType line() {
        return ClientRenderTypes.Line.renderType31;
    }

    public static RenderType softLine() {
        return ClientRenderTypes.SoftLine.renderType34;
    }

    public static RenderType glowCube() {
        return ClientRenderTypes.GlowCube.renderType29;
    }

    public static RenderType glowCubeThrough() {
        return ClientRenderTypes.GlowCubeThrough.renderType30;
    }

    public static RenderType gemCube() {
        return ClientRenderTypes.GemCube.renderType28;
    }

    public static RenderType particleShape() {
        return ClientRenderTypes.ParticleShape.renderType32;
    }

    public static RenderType softDot() {
        return ClientRenderTypes.SoftDot.renderType33;
    }

    public static RenderType type(String str, boolean flag, boolean flag2) {
        return type(str, flag, flag2, false);
    }

    public static RenderType type(String str, boolean flag, boolean flag2, boolean flag3) {
        return type(str, "trail_line", DefaultVertexFormat.POSITION_TEX_COLOR, flag, flag2, flag3);
    }

    public static RenderType type(String str, String str2, VertexFormat vertexFormat, boolean flag, boolean flag2, boolean flag3) {
        Builder obj = RenderPipeline.builder();
        if (flag2) {
            obj.withBindGroupLayout(BindGroupLayouts.GLOBALS);
        }

        Snippet obj2 = obj.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.FOG)
            .withVertexShader(id("core/" + str2))
            .withFragmentShader(id("core/" + str))
            .withVertexBinding(0, vertexFormat)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withCull(false)
            .buildSnippet();
        Builder builder2 = RenderPipeline.builder(obj2);
        if (flag) {
            builder2.withShaderDefine("OIT_ADDITIVE");
        }

        BlendFunction obj3 = flag ? new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE) : BlendFunction.TRANSLUCENT;
        String str3 = str + (flag3 ? "_through" : "");
        Builder builder3 = RenderPipeline.builder(obj2)
            .withLocation(id("pipeline/" + str3))
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withColorTargetState(new ColorTargetState(obj3));
        if (flag3) {
            builder3.withDepthStencilState(Optional.empty());
        } else {
            builder3.withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false));
        }

        net.minecraft.client.renderer.oit.OitPipelineSet.Builder obj4 = OitPipelineSet.builder("veylance_" + str3, builder2);
        if (flag3) {
            obj4.withoutDepthTest();
        }

        RenderSetupBuilder obj5 = RenderSetup.builder(builder3.build()).setOitPipelines(obj4.build());
        if (!flag) {
            obj5.sortOnUpload();
        }

        return RenderType.create("veylance_" + str3, obj5.createRenderSetup());
    }

    public static RenderType worldBlurType(String fragmentShader) {
        Snippet obj = RenderPipeline.builder()
            .withBindGroupLayout(BindGroupLayouts.GLOBALS)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.FOG)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexShader(id("core/trail_line"))
            .withFragmentShader(id("core/" + fragmentShader))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withCull(false)
            .buildSnippet();
        Builder builder2 = RenderPipeline.builder(obj)
            .withLocation(id("pipeline/" + fragmentShader))
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false));
        Builder builder3 = RenderPipeline.builder(obj);
        return RenderType.create(
            "veylance_" + fragmentShader,
            RenderSetup.builder(builder2.build())
                .withTexture("Sampler0", WorldBlurRenderer.TEXTURE_ID)
                .setOitPipelines(OitPipelineSet.builder("veylance_" + fragmentShader, builder3).build())
                .sortOnUpload()
                .createRenderSetup()
        );
    }

    public static RenderType additiveTextureType(String fragmentShader, Identifier texture) {
        Snippet obj = RenderPipeline.builder()
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.FOG)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexShader(id("core/trail_line"))
            .withFragmentShader(id("core/" + fragmentShader))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withCull(false)
            .buildSnippet();
        RenderPipeline renderPipeline = RenderPipeline.builder(obj)
            .withLocation(id("pipeline/" + fragmentShader))
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withColorTargetState(new ColorTargetState(new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE)))
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .build();
        Builder builder2 = RenderPipeline.builder(obj).withShaderDefine("OIT_ADDITIVE");
        return RenderType.create(
            "veylance_" + fragmentShader,
            RenderSetup.builder(renderPipeline)
                .withTexture("Sampler0", texture)
                .setOitPipelines(OitPipelineSet.builder("veylance_" + fragmentShader, builder2).build())
                .createRenderSetup()
        );
    }

    public static RenderType translucentType(String fragmentShader) {
        Snippet obj = RenderPipeline.builder()
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.FOG)
            .withVertexShader(id("core/trail_line"))
            .withFragmentShader(id("core/" + fragmentShader))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withCull(false)
            .buildSnippet();
        RenderPipeline renderPipeline = RenderPipeline.builder(obj)
            .withLocation(id("pipeline/" + fragmentShader))
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withColorTargetState(new ColorTargetState(new BlendFunction(BlendFactor.ONE, BlendFactor.ONE_MINUS_SRC_ALPHA)))
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .build();
        Builder builder2 = RenderPipeline.builder(obj);
        return RenderType.create(
            "veylance_" + fragmentShader,
            RenderSetup.builder(renderPipeline).setOitPipelines(OitPipelineSet.builder("veylance_" + fragmentShader, builder2).build()).sortOnUpload().createRenderSetup()
        );
    }

    public static void captureCamera(LevelRenderContext context) {
        CameraRenderState cameraRenderState = context.levelState().cameraRenderState;
        cullFrustum = cameraRenderState.cullFrustum;
        cameraPosition = cameraRenderState.pos;
    }

    public static void submitQuads(
        SubmitNodeCollector collector, PoseStack poseStack, RenderType renderType, float[] positions, float[] uvs, int[] colors, int firstVertex, int endVertex
    ) {
        submitLitQuads(collector, poseStack, renderType, positions, uvs, colors, null, firstVertex, endVertex);
    }

    public static void submitLitQuads(
        SubmitNodeCollector collector,
        PoseStack poseStack,
        RenderType renderType,
        float[] positions,
        float[] uvs,
        int[] colors,
        int[] lightValues,
        int firstVertex,
        int endVertex
    ) {
        if (endVertex - firstVertex >= 4) {
            if (cullFrustum != null) {
                Matrix4f obj = poseStack.last().pose();
                Vector3f vector3f = new Vector3f();
                int i = (endVertex - firstVertex) / 4;
                int i2 = 0;
                float[] floats = null;
                float[] floats2 = null;
                int[] ints = null;
                int[] ints2 = null;

                for (int i3 = 0; i3 < i; i3++) {
                    int obj2 = firstVertex + i3 * 4;
                    double maxValue = Double.MAX_VALUE;
                    double maxValue2 = Double.MAX_VALUE;
                    double maxValue3 = Double.MAX_VALUE;
                    double d = -Double.MAX_VALUE;
                    double d2 = -Double.MAX_VALUE;
                    double d3 = -Double.MAX_VALUE;

                    for (int i4 = 0; i4 < 4; i4++) {
                        int obj3 = obj2 + i4;
                        obj.transformPosition(positions[obj3 * 3], positions[obj3 * 3 + 1], positions[obj3 * 3 + 2], vector3f);
                        maxValue = Math.min(maxValue, vector3f.x);
                        maxValue2 = Math.min(maxValue2, vector3f.y);
                        maxValue3 = Math.min(maxValue3, vector3f.z);
                        d = Math.max(d, vector3f.x);
                        d2 = Math.max(d2, vector3f.y);
                        d3 = Math.max(d3, vector3f.z);
                    }

                    AABB aabb = new AABB(
                        maxValue - 0.05 + cameraPosition.x,
                        maxValue2 - 0.05 + cameraPosition.y,
                        maxValue3 - 0.05 + cameraPosition.z,
                        d + 0.05 + cameraPosition.x,
                        d2 + 0.05 + cameraPosition.y,
                        d3 + 0.05 + cameraPosition.z
                    );
                    if (!cullFrustum.isVisible(aabb)) {
                        if (floats == null) {
                            floats = new float[i * 12];
                            floats2 = new float[i * 8];
                            ints = new int[i * 4];
                            System.arraycopy(positions, firstVertex * 3, floats, 0, i2 * 12);
                            System.arraycopy(uvs, firstVertex * 2, floats2, 0, i2 * 8);
                            System.arraycopy(colors, firstVertex, ints, 0, i2 * 4);
                            if (lightValues != null) {
                                ints2 = new int[i * 4];
                                System.arraycopy(lightValues, firstVertex, ints2, 0, i2 * 4);
                            }
                        }
                    } else {
                        if (floats != null) {
                            System.arraycopy(positions, obj2 * 3, floats, i2 * 12, 12);
                            System.arraycopy(uvs, obj2 * 2, floats2, i2 * 8, 8);
                            System.arraycopy(colors, obj2, ints, i2 * 4, 4);
                            if (ints2 != null) {
                                System.arraycopy(lightValues, obj2, ints2, i2 * 4, 4);
                            }
                        }

                        i2++;
                    }
                }

                if (i2 == 0) {
                    return;
                }

                if (floats != null) {
                    positions = floats;
                    uvs = floats2;
                    colors = ints;
                    lightValues = ints2;
                    firstVertex = 0;
                    endVertex = i2 * 4;
                }
            }

            submitAll(collector, poseStack, renderType, positions, uvs, colors, lightValues, firstVertex, endVertex);
        }
    }

    private static void submitAll(
        SubmitNodeCollector collector,
        PoseStack poseStack,
        RenderType renderType,
        float[] positions,
        float[] uvs,
        int[] colors,
        int[] lightValues,
        int firstVertex,
        int endVertex
    ) {
        CustomGeometryRenderer obj = makeCustomGeometryRenderer(firstVertex, endVertex, positions, uvs, colors, lightValues);
        if (!Minecraft.getInstance().options.improvedTransparency().get()) {
            collector.submitCustom(SubmitRenderPhases.AFTER_TERRAIN, new Submit(poseStack.last().copy(), renderType, obj));
        } else {
            collector.submitCustomGeometry(poseStack, renderType, obj);
        }
    }

    private static Identifier id(String str) {
        return Identifier.fromNamespaceAndPath("veylance", str);
    }

    private static void lmb_submitAll_0(int i, int i2, float[] floats, float[] floats2, int[] ints, int[] ints2, Pose pose, VertexConsumer vertexConsumer) {
        for (int i3 = i; i3 < i2; i3++) {
            vertexConsumer.addVertex(pose, floats[i3 * 3], floats[i3 * 3 + 1], floats[i3 * 3 + 2]).setUv(floats2[i3 * 2], floats2[i3 * 2 + 1]).setColor(ints[i3]);
            if (ints2 != null) {
                vertexConsumer.setLight(ints2[i3]);
            }
        }
    }

    public static CustomGeometryRenderer makeCustomGeometryRenderer(int i, int i2, float[] floats, float[] floats2, int[] ints, int[] ints2) {
        return (_p0, _p1) -> { ClientRenderTypes.writeValue175(i, i2, floats, floats2, ints, ints2, _p0, _p1); };
    }

    public static void writeValue175(int i, int i2, float[] floats, float[] floats2, int[] ints, int[] ints2, Pose pose, VertexConsumer vertexConsumer) {
        lmb_submitAll_0(i, i2, floats, floats2, ints, ints2, pose, vertexConsumer);
    }

    static {
        Vec3 cameraPosition2 = Vec3.ZERO;
        cameraPosition = cameraPosition2;
    }

    public static final class GemCube {
        public static final RenderType renderType28;

        private GemCube() {
        }

        static {
            RenderType obj = ClientRenderTypes.type("gem_cube", true, false);
            renderType28 = obj;
        }
    }

    public static final class GlowCube {
        public static final RenderType renderType29;

        private GlowCube() {
        }

        static {
            RenderType obj = ClientRenderTypes.type("glow_cube", true, false);
            renderType29 = obj;
        }
    }

    public static final class GlowCubeThrough {
        public static final RenderType renderType30;

        private GlowCubeThrough() {
        }

        static {
            RenderType obj = ClientRenderTypes.type("glow_cube", true, false, true);
            renderType30 = obj;
        }
    }

    public static final class Line {
        public static final RenderType renderType31;

        private Line() {
        }

        static {
            RenderType obj = ClientRenderTypes.type("effect_line", true, false);
            renderType31 = obj;
        }
    }

    public static final class ParticleShape {
        public static final RenderType renderType32;

        private ParticleShape() {
        }

        static {
            RenderType obj = ClientRenderTypes.type("particle_shape", true, false);
            renderType32 = obj;
        }
    }

    public static final class SoftDot {
        public static final RenderType renderType33;

        private SoftDot() {
        }

        static {
            RenderType obj = ClientRenderTypes.type("soft_dot", true, false);
            renderType33 = obj;
        }
    }

    public static final class SoftLine {
        public static final RenderType renderType34;

        private SoftLine() {
        }

        static {
            RenderType obj = ClientRenderTypes.type("soft_line", true, false);
            renderType34 = obj;
        }
    }
}
