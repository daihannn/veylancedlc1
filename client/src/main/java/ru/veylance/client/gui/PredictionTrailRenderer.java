package ru.veylance.client.gui;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.client.rendering.v1.SubmitRenderPhases;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer.Submit;
import net.minecraft.client.renderer.oit.OitPipelineSet;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.veylance.client.util.RecordSupport;

public final class PredictionTrailRenderer {
    private static final int count1255 = 120;
    private static final int count1256 = 480;
    private static final int count1257 = 6;
    private static final int count1258 = 48;
    private static final double coord381 = 0.3;
    private static final float ratio1707 = 1.0F;
    private static final float ratio1708 = 5.0F;
    private static final float ratio1709 = 0.75F;
    private static final float ratio1710 = 0.001F;
    private static final float ratio1711 = 0.999F;
    private static final double coord382 = Math.PI * 2;
    private static final long stamp498;
    private static final Vec3 position17;
    private static final RenderType renderType21;
    private static final RenderType renderType22;
    private static final RenderType renderType23;
    private static final RenderType renderType24;

    private PredictionTrailRenderer() {
    }

    public static void process391(
        LevelRenderContext levelRenderContext,
        List list,
        HitResult hitResult,
        AABB box,
        int i,
        int i2,
        float f,
        float f2,
        float f3,
        boolean flag,
        long l,
        float f4
    ) {
        if (list != null && !list.isEmpty() && !(f <= 0.002F) && !(f4 <= 0.001F)) {
            CameraRenderState cameraRenderState = levelRenderContext.levelState().cameraRenderState;
            Vec3 pos = cameraRenderState.pos;
            float f5 = pixelWorldScale(cameraRenderState);
            List list2 = resolveList31(resolveList32(resolveList30(list)), f4);
            float f6 = Mth.clamp(f, 0.0F, 1.0F);
            float f7 = Mth.clamp(f3, 0.0F, 1.0F);
            float f8 = Mth.clamp(f2, 0.01F, 0.08F);
            float f9 = (float)((l - stamp498) / 1.0E9);
            boolean flag2 = hitResult != null && hitResult.getType() != Type.MISS;
            PredictionTrailRenderer.Mesh mesh = new PredictionTrailRenderer.Mesh(list2.size() * 4 + 384);
            PredictionTrailRenderer.Mesh mesh2 = new PredictionTrailRenderer.Mesh(list2.size() * 4 + 384);
            if (list2.size() >= 2) {
                ArrayList obj = new ArrayList(list2.size());

                for (Vec3 vec : (Iterable<Vec3>)(Object)(list2)) {
                    obj.add(vec.subtract(pos));
                }

                Vec3[] obj3 = ribbonSideVectors(obj);
                process390(mesh, obj, obj3, i, i2, f8 * 0.5F, 1.0F, 0.75F, f5, 1, f6, f9);
                if (f7 > 0.002F) {
                    process390(mesh2, obj, obj3, i, i2, f8 * 2.6F, 5.0F, 0.0F, f5, 0, f6 * f7 * 0.55F, f9);
                }
            }

            if (flag2 && f4 > 0.86F) {
                float obj2 = smooth((f4 - 0.86F) / 0.14F) * f6;
                if (box != null) {
                    AABB obj4 = box.move(pos.scale(-1.0));
                    Vec3 vec3 = new Vec3((obj4.minX + obj4.maxX) * 0.5, obj4.minY + 0.02, (obj4.minZ + obj4.maxZ) * 0.5);
                    float f10 = (float)(Math.max(obj4.getXsize(), obj4.getZsize()) * 0.5 + 0.25);
                    landing(mesh, mesh2, vec3, position17, f10, 16726104, obj2, f7, f9, f5);
                } else if (hitResult instanceof BlockHitResult) {
                    Direction direction = ((BlockHitResult)hitResult).getDirection();
                    Vec3 vec32 = new Vec3(direction.getStepX(), direction.getStepY(), direction.getStepZ());
                    landing(mesh, mesh2, hitResult.getLocation().subtract(pos).add(vec32.scale(0.015)), vec32, 0.42F, i2, obj2, f7, f9, f5);
                }
            }

            process392(levelRenderContext, flag ? renderType24 : renderType23, mesh2);
            process392(levelRenderContext, flag ? renderType22 : renderType21, mesh);
        }
    }

    private static float pixelWorldScale(CameraRenderState camera) {
        float obj = Math.abs(camera.projectionMatrix.m11());
        int height = Minecraft.getInstance().getWindow().getHeight();
        return obj > 0.01F && Float.isFinite(obj) && height > 0 ? 2.0F / (obj * height) : 0.0F;
    }

    private static Vec3[] ribbonSideVectors(List points) {
        int obj = points.size();
        Vec3[] vecArr = new Vec3[obj];
        Vec3 vec = null;

        for (int i = 0; i < obj; i++) {
            Vec3 obj2 = (Vec3)points.get(i);
            Vec3 vec2 = obj2.lengthSqr() < 1.0E-6 ? new Vec3(0.0, 0.0, 1.0) : obj2.normalize();
            Vec3 vec3 = ((Vec3)points.get(Math.min(obj - 1, i + 1))).subtract((Vec3)points.get(Math.max(0, i - 1)));
            Vec3 vec4 = vec3.cross(vec2);
            double d = vec4.length();
            double d2 = vec3.length();
            Vec3 vec5;
            if (d > 1.0E-9) {
                vec5 = vec4.scale(1.0 / d);
                if (vec != null && vec5.dot(vec) < 0.0) {
                    vec5 = vec5.scale(-1.0);
                }

                if (vec != null) {
                    double obj3 = d / Math.max(d2, 1.0E-9);
                    vec5 = vec.lerp(vec5, smooth((float)((obj3 - 0.04) / 0.21)));
                }
            } else {
                vec5 = vec != null ? vec : perpendicular(vec2);
            }

            Vec3 obj4 = vec5.subtract(vec2.scale(vec5.dot(vec2)));
            if (obj4.lengthSqr() < 1.0E-12) {
                obj4 = perpendicular(vec2);
            }

            vecArr[i] = vec = obj4.normalize();
        }

        return vecArr;
    }

    private static Vec3 perpendicular(Vec3 direction) {
        return (Math.abs(direction.y) < 0.9 ? position17 : new Vec3(1.0, 0.0, 0.0)).cross(direction).normalize();
    }

    private static void process390(
        PredictionTrailRenderer.Mesh mesh,
        List list,
        Vec3[] vecArr,
        int i,
        int i2,
        float f,
        float f2,
        float f3,
        float f4,
        int i3,
        float f5,
        float f6
    ) {
        int obj = list.size();
        double d = 0.0;
        double[] doubles = new double[obj];

        for (int i4 = 1; i4 < obj; i4++) {
            doubles[i4] = d += ((Vec3)list.get(i4)).distanceTo((Vec3)list.get(i4 - 1));
        }

        if (!(d < 1.0E-4)) {
            float[] obj4 = new float[obj];

            for (int i5 = 0; i5 < obj; i5++) {
                float obj2 = f4 * (float)((Vec3)list.get(i5)).length();
                obj4[i5] = Math.max(f, f2 * obj2) + f3 * obj2;
            }

            float obj5 = f6 * 3.2F;

            for (int i8 = 0; i8 < obj - 1; i8++) {
                float obj3 = (float)(doubles[i8] / d);
                float f7 = (float)(doubles[i8 + 1] / d);
                int i6 = color(mix(i, i2, obj3), 255.0F * f5 * fade(doubles[i8], obj3));
                int i7 = color(mix(i, i2, f7), 255.0F * f5 * fade(doubles[i8 + 1], f7));
                Vec3 vec = (Vec3)list.get(i8);
                Vec3 vec2 = (Vec3)list.get(i8 + 1);
                float f8 = (float)doubles[i8] - obj5;
                float f9 = (float)doubles[i8 + 1] - obj5;
                PredictionTrailRenderer.Mesh.writeValue606(mesh, vec.subtract(vecArr[i8].scale(obj4[i8])), f8, i3 + 0.001F, i6);
                PredictionTrailRenderer.Mesh.writeValue606(mesh, vec.add(vecArr[i8].scale(obj4[i8])), f8, i3 + 0.999F, i6);
                PredictionTrailRenderer.Mesh.writeValue606(mesh, vec2.add(vecArr[i8 + 1].scale(obj4[i8 + 1])), f9, i3 + 0.999F, i7);
                PredictionTrailRenderer.Mesh.writeValue606(mesh, vec2.subtract(vecArr[i8 + 1].scale(obj4[i8 + 1])), f9, i3 + 0.001F, i7);
            }
        }
    }

    private static float fade(double d, float f) {
        return smooth((float)(d / 1.1)) * (1.0F - 0.35F * smooth((f - 0.9F) / 0.1F));
    }

    private static void landing(
        PredictionTrailRenderer.Mesh mesh,
        PredictionTrailRenderer.Mesh mesh2,
        Vec3 vec,
        Vec3 vec2,
        float f,
        int i,
        float f2,
        float f3,
        float f4,
        float f5
    ) {
        PredictionTrailRenderer.Basis obj = resolveBasis(vec2);
        float f6 = f5 * (float)vec.length();
        float f7 = 0.94F + 0.06F * (float)Math.sin(f4 * 3.2);
        process389(mesh2, vec, obj, f * 1.15F * f7, i, 150.0F * f2 * Math.max(0.35F, f3));
        ring(mesh, vec, obj, f * f7, 0.035F, f5, i, 235.0F * f2);
        if (f * 0.32F > 3.0F * f6) {
            ring(mesh, vec, obj, f * 0.32F, 0.03F, f5, i, 200.0F * f2);
        }

        float obj2 = f4 / 1.4F % 1.0F;
        ring(mesh2, vec, obj, f * (0.35F + obj2 * 1.1F), 0.05F, f5, i, 200.0F * f2 * (1.0F - obj2) * (1.0F - obj2) * Math.max(0.4F, f3));
    }

    private static void process389(PredictionTrailRenderer.Mesh mesh, Vec3 vec, PredictionTrailRenderer.Basis basis, float f, int i, float f2) {
        int obj = color(i, f2);
        int i2 = color(i, 0.0F);

        for (int i3 = 0; i3 < 48; i3++) {
            double obj2 = i3 * (Math.PI * 2) / 48.0;
            double d = (i3 + 1) * (Math.PI * 2) / 48.0;
            PredictionTrailRenderer.Mesh.writeValue606(mesh, vec, 0.0F, 2.001F, obj);
            PredictionTrailRenderer.Mesh.writeValue606(mesh, vec, 0.0F, 2.001F, obj);
            PredictionTrailRenderer.Mesh.writeValue606(mesh, vec.add(resolveVec326(basis, obj2).scale(f)), 0.0F, 2.999F, i2);
            PredictionTrailRenderer.Mesh.writeValue606(mesh, vec.add(resolveVec326(basis, d).scale(f)), 0.0F, 2.999F, i2);
        }
    }

    private static void ring(
        PredictionTrailRenderer.Mesh mesh, Vec3 vec, PredictionTrailRenderer.Basis basis, float f, float f2, float f3, int i, float f4
    ) {
        if (!(f4 <= 0.5F)) {
            double obj = vec.length();
            Vec3 vec2 = obj < 1.0E-6 ? Vec3.ZERO : vec.scale(1.0 / obj);
            float f5 = f3 * (float)obj;
            int i2 = color(i, f4);
            double[] doubles = new double[49];
            double[] doubles2 = new double[49];
            Vec3[] vecArr = new Vec3[49];

            for (int i3 = 0; i3 <= 48; i3++) {
                Vec3 obj2 = vecArr[i3] = resolveVec326(basis, i3 * (Math.PI * 2) / 48.0);
                double d = obj2.dot(vec2);
                float f6 = (float)Math.max(0.3, Math.sqrt(Math.max(0.0, 1.0 - d * d)));
                float f7 = Math.max(f2, f5 / f6) + 0.75F * f5 / f6;
                doubles[i3] = Math.max(0.005, f - f7);
                doubles2[i3] = f + f7;
            }

            for (int i4 = 0; i4 < 48; i4++) {
                Vec3 obj3 = vecArr[i4];
                Vec3 vec3 = vecArr[i4 + 1];
                PredictionTrailRenderer.Mesh.writeValue606(mesh, vec.add(obj3.scale(doubles[i4])), 0.0F, 3.001F, i2);
                PredictionTrailRenderer.Mesh.writeValue606(mesh, vec.add(obj3.scale(doubles2[i4])), 0.0F, 3.999F, i2);
                PredictionTrailRenderer.Mesh.writeValue606(mesh, vec.add(vec3.scale(doubles2[i4 + 1])), 0.0F, 3.999F, i2);
                PredictionTrailRenderer.Mesh.writeValue606(mesh, vec.add(vec3.scale(doubles[i4 + 1])), 0.0F, 3.001F, i2);
            }
        }
    }

    private static PredictionTrailRenderer.Basis resolveBasis(Vec3 vec) {
        Vec3 obj = Math.abs(vec.y) < 0.92 ? position17 : new Vec3(1.0, 0.0, 0.0);
        Vec3 vec2 = obj.cross(vec).normalize();
        if (vec2.lengthSqr() <= 1.0E-10) {
            vec2 = new Vec3(1.0, 0.0, 0.0);
        }

        return new PredictionTrailRenderer.Basis(vec2, vec.cross(vec2));
    }

    private static Vec3 resolveVec326(PredictionTrailRenderer.Basis basis, double d) {
        return PredictionTrailRenderer.Basis.readU(basis)
            .scale(Math.cos(d))
            .add(PredictionTrailRenderer.Basis.readV(basis).scale(Math.sin(d)));
    }

    private static List resolveList30(List list) {
        ArrayList obj = new ArrayList(Math.min(120, list.size()));
        int i = Math.max(1, Mth.ceil((list.size() - 1) / 119.0));

        for (int i2 = 0; i2 < list.size(); i2 += i) {
            apply30(obj, (Vec3)list.get(i2));
        }

        apply30(obj, (Vec3)list.getLast());
        return obj;
    }

    private static List resolveList32(List list) {
        int obj = list.size();
        if (obj < 3) {
            return list;
        }

        int obj2 = Math.max(1, 479 / (obj - 1));
        ArrayList list2 = new ArrayList(Math.min(480, obj * 4));
        list2.add((Vec3)list.getFirst());

        for (int i = 0; i < obj - 1; i++) {
            Vec3 obj3 = (Vec3)list.get(i);
            Vec3 vec = (Vec3)list.get(i + 1);
            Vec3 vec2 = i > 0 ? (Vec3)list.get(i - 1) : obj3.add(obj3.subtract(vec));
            Vec3 vec3 = i + 2 < obj ? (Vec3)list.get(i + 2) : vec.add(vec.subtract(obj3));
            int i2 = Math.min(obj2, Mth.clamp(Mth.ceil(obj3.distanceTo(vec) / 0.3), 1, 6));

            for (int i3 = 1; i3 < i2; i3++) {
                apply30(list2, catmullRom(vec2, obj3, vec, vec3, (double)i3 / i2));
            }

            apply30(list2, vec);
        }

        return list2;
    }

    public static Vec3 catmullRom(Vec3 vec, Vec3 vec2, Vec3 vec3, Vec3 vec4, double d) {
        double obj = Math.sqrt(vec.distanceTo(vec2));
        double d2 = obj + Math.sqrt(vec2.distanceTo(vec3));
        double d3 = d2 + Math.sqrt(vec3.distanceTo(vec4));
        if (!(obj < 1.0E-4) && !(d2 - obj < 1.0E-4) && !(d3 - d2 < 1.0E-4)) {
            double obj2 = obj + (d2 - obj) * d;
            Vec3 vec5 = vec.lerp(vec2, obj2 / obj);
            Vec3 vec6 = vec2.lerp(vec3, (obj2 - obj) / (d2 - obj));
            Vec3 vec7 = vec3.lerp(vec4, (obj2 - d2) / (d3 - d2));
            Vec3 vec8 = vec5.lerp(vec6, obj2 / d2);
            Vec3 vec9 = vec6.lerp(vec7, (obj2 - obj) / (d3 - obj));
            return vec8.lerp(vec9, (obj2 - obj) / (d2 - obj));
        } else {
            return vec2.lerp(vec3, d);
        }
    }

    private static List resolveList31(List list, float f) {
        if (list.size() >= 2 && !(f >= 0.999F)) {
            double obj = 0.0;

            for (int i = 1; i < list.size(); i++) {
                obj += ((Vec3)list.get(i)).distanceTo((Vec3)list.get(i - 1));
            }

            double obj3 = obj * Mth.clamp(f, 0.0F, 1.0F);
            double d = 0.0;
            ArrayList list2 = new ArrayList();
            list2.add((Vec3)list.getFirst());

            for (int i2 = 1; i2 < list.size(); i2++) {
                Vec3 obj2 = (Vec3)list.get(i2 - 1);
                Vec3 vec = (Vec3)list.get(i2);
                double d2 = obj2.distanceTo(vec);
                if (!(d + d2 <= obj3)) {
                    if (d2 > 1.0E-8 && obj3 > d) {
                        list2.add(obj2.lerp(vec, (obj3 - d) / d2));
                    }
                    break;
                }

                list2.add(vec);
                d += d2;
            }

            return list2;
        } else {
            return list;
        }
    }

    private static void apply30(List list, Vec3 vec) {
        if (vec != null
            && Double.isFinite(vec.x)
            && Double.isFinite(vec.y)
            && Double.isFinite(vec.z)
            && (list.isEmpty() || ((Vec3)list.getLast()).distanceToSqr(vec) >= 1.0E-10)) {
            list.add(vec);
        }
    }

    private static RenderType type(String str, boolean flag, boolean flag2) {
        Snippet obj = RenderPipeline.builder()
            .withBindGroupLayout(BindGroupLayouts.GLOBALS)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withVertexShader(id("core/prediction_line"))
            .withFragmentShader(id("core/prediction_line"))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withCull(false)
            .buildSnippet();
        BlendFunction blendFunction = flag ? new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE) : BlendFunction.TRANSLUCENT;
        Builder builder2 = RenderPipeline.builder(obj)
            .withLocation(id("pipeline/" + str))
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withColorTargetState(new ColorTargetState(blendFunction));
        if (flag2) {
            builder2.withDepthStencilState(Optional.empty());
        } else {
            builder2.withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false));
        }

        Builder obj2 = RenderPipeline.builder(obj);
        if (flag) {
            obj2.withShaderDefine("OIT_ADDITIVE");
        }

        net.minecraft.client.renderer.oit.OitPipelineSet.Builder obj3 = OitPipelineSet.builder("veylance_" + str, obj2);
        if (flag2) {
            obj3.withoutDepthTest();
        }

        return RenderType.create("veylance_" + str, RenderSetup.builder(builder2.build()).setOitPipelines(obj3.build()).sortOnUpload().createRenderSetup());
    }

    private static void process392(LevelRenderContext levelRenderContext, RenderType renderType, PredictionTrailRenderer.Mesh mesh) {
        if (PredictionTrailRenderer.Mesh.readValue977(mesh) >= 4) {
            float[] obj = Arrays.copyOf(PredictionTrailRenderer.Mesh.readValue978(mesh), PredictionTrailRenderer.Mesh.readValue977(mesh) * 3);
            float[] floats = Arrays.copyOf(PredictionTrailRenderer.Mesh.readValue979(mesh), PredictionTrailRenderer.Mesh.readValue977(mesh) * 2);
            CustomGeometryRenderer customGeometryRenderer = makeCustomGeometryRenderer9(
                Arrays.copyOf(PredictionTrailRenderer.Mesh.readValue980(mesh), PredictionTrailRenderer.Mesh.readValue977(mesh)), obj, floats
            );
            if (!Minecraft.getInstance().options.improvedTransparency().get()) {
                levelRenderContext.submitNodeCollector().submitCustom(SubmitRenderPhases.AFTER_TERRAIN, new Submit(levelRenderContext.poseStack().last().copy(), renderType, customGeometryRenderer));
            } else {
                levelRenderContext.submitNodeCollector().submitCustomGeometry(levelRenderContext.poseStack(), renderType, customGeometryRenderer);
            }
        }
    }

    private static float smooth(float f) {
        float obj = Mth.clamp(f, 0.0F, 1.0F);
        return obj * obj * (3.0F - 2.0F * obj);
    }

    private static int color(int i, float f) {
        return Mth.clamp(Math.round(f), 0, 255) << 24 | i & 16777215;
    }

    private static int mix(int i, int i2, float f) {
        return Math.round(Mth.lerp(f, i >> 16 & 0xFF, i2 >> 16 & 0xFF)) << 16
            | Math.round(Mth.lerp(f, i >> 8 & 0xFF, i2 >> 8 & 0xFF)) << 8
            | Math.round(Mth.lerp(f, i & 0xFF, i2 & 0xFF));
    }

    private static Identifier id(String str) {
        return Identifier.fromNamespaceAndPath("veylance", str);
    }

    private static void lmb_submit_0(int[] ints, float[] floats, float[] floats2, Pose pose, VertexConsumer vertexConsumer) {
        for (int i = 0; i < ints.length; i++) {
            vertexConsumer.addVertex(pose, floats[i * 3], floats[i * 3 + 1], floats[i * 3 + 2])
                .setUv(floats2[i * 2], floats2[i * 2 + 1])
                .setColor(ints[i])
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
        }
    }

    public static CustomGeometryRenderer makeCustomGeometryRenderer9(int[] ints, float[] floats, float[] floats2) {
        return (_p0, _p1) -> { PredictionTrailRenderer.writeValue322(ints, floats, floats2, _p0, _p1); };
    }

    public static void writeValue322(int[] ints, float[] floats, float[] floats2, Pose pose, VertexConsumer vertexConsumer) {
        lmb_submit_0(ints, floats, floats2, pose, vertexConsumer);
    }

    static {
        long obj = System.nanoTime();
        stamp498 = obj;
        Vec3 vec3 = new Vec3(0.0, 1.0, 0.0);
        position17 = vec3;
        RenderType renderType = type("prediction_core", false, false);
        renderType21 = renderType;
        RenderType renderType2 = type("prediction_core_through", false, true);
        renderType22 = renderType2;
        RenderType renderType3 = type("prediction_glow", true, false);
        renderType23 = renderType3;
        RenderType renderType4 = type("prediction_glow_through", true, true);
        renderType24 = renderType4;
    }

    public record Basis(Vec3 u, Vec3 v) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, PredictionTrailRenderer.Basis.class, "u;v", "1:u\n1:v");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, PredictionTrailRenderer.Basis.class, "u;v", "1:u\n1:v");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, PredictionTrailRenderer.Basis.class, "u;v", "1:u\n1:v");
        }

        public static Vec3 readU(PredictionTrailRenderer.Basis basis) {
            return basis.u;
        }

        public static Vec3 readV(PredictionTrailRenderer.Basis basis) {
            return basis.v;
        }
    }

    public static final class Mesh {
        private float[] ratioArray184;
        private float[] ratioArray185;
        private int[] countArray89;
        private int count1254;

        public Mesh(int i) {
            int obj = Math.max(4, i);
            this.ratioArray184 = new float[obj * 3];
            this.ratioArray185 = new float[obj * 2];
            this.countArray89 = new int[obj];
        }

        private void process393(Vec3 vec, float f, float f2, int i) {
            if (this.count1254 == this.countArray89.length) {
                int obj = Math.max(16, this.countArray89.length * 2);
                this.ratioArray184 = Arrays.copyOf(this.ratioArray184, obj * 3);
                this.ratioArray185 = Arrays.copyOf(this.ratioArray185, obj * 2);
                this.countArray89 = Arrays.copyOf(this.countArray89, obj);
            }

            this.ratioArray184[this.count1254 * 3] = (float)vec.x;
            this.ratioArray184[this.count1254 * 3 + 1] = (float)vec.y;
            this.ratioArray184[this.count1254 * 3 + 2] = (float)vec.z;
            this.ratioArray185[this.count1254 * 2] = f;
            this.ratioArray185[this.count1254 * 2 + 1] = f2;
            this.countArray89[this.count1254++] = i;
        }

        public static void writeValue606(PredictionTrailRenderer.Mesh mesh, Vec3 vec, float f, float f2, int i) {
            mesh.process393(vec, f, f2, i);
        }

        public static int readValue977(PredictionTrailRenderer.Mesh mesh) {
            return mesh.count1254;
        }

        public static float[] readValue978(PredictionTrailRenderer.Mesh mesh) {
            return mesh.ratioArray184;
        }

        public static float[] readValue979(PredictionTrailRenderer.Mesh mesh) {
            return mesh.ratioArray185;
        }

        public static int[] readValue980(PredictionTrailRenderer.Mesh mesh) {
            return mesh.countArray89;
        }
    }

}
