package ru.veylance.client.gui;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class WorldBoxRenderer {
    private static final int[][] FACE_CORNERS;
    private static final int[][] EDGE_CORNERS;

    private WorldBoxRenderer() {
    }

    public static void submit(LevelRenderContext context, AABB box, int argb, float lineWidth, float fillOpacity) {
        Vec3 pos = context.levelState().cameraRenderState.pos;
        AABB box2 = box.move(-pos.x, -pos.y, -pos.z);
        int i = Math.round((argb >>> 24) * fillOpacity) << 24 | argb & 16777215;
        context.submitNodeCollector().submitCustomGeometry(context.poseStack(), RenderTypes.debugQuads(), makeCustomGeometryRenderer2(box2, i));
        context.submitNodeCollector()
            .submitCustomGeometry(context.poseStack(), RenderTypes.linesTranslucentNoDepthWrite(), makeCustomGeometryRenderer3(box2, argb, lineWidth));
    }

    private static void fill(Pose pose, VertexConsumer vertices, AABB box, int argb) {
        for (int[] ints : FACE_CORNERS) {
            for (int i : ints) {
                vertices.addVertex(pose, x(box, i), y(box, i), z(box, i)).setColor(argb);
            }
        }
    }

    private static void outline(Pose pose, VertexConsumer vertices, AABB box, int argb, float lineWidth) {
        for (int[] ints : EDGE_CORNERS) {
            int obj = ints[0];
            int i = ints[1];
            float f = x(box, i) - x(box, obj);
            float f2 = y(box, i) - y(box, obj);
            float f3 = z(box, i) - z(box, obj);
            float f4 = (float)Math.sqrt(f * f + f2 * f2 + f3 * f3);
            if (f4 != 0.0F) {
                f /= f4;
                f2 /= f4;
                f3 /= f4;
                vertices.addVertex(pose, x(box, obj), y(box, obj), z(box, obj)).setColor(argb).setNormal(pose, f, f2, f3).setLineWidth(lineWidth);
                vertices.addVertex(pose, x(box, i), y(box, i), z(box, i))
                    .setColor(argb)
                    .setNormal(pose, f, f2, f3)
                    .setLineWidth(lineWidth);
            }
        }
    }

    private static float x(AABB box, int corner) {
        return (float)((corner & 4) == 0 ? box.minX : box.maxX);
    }

    private static float y(AABB box, int corner) {
        return (float)((corner & 2) == 0 ? box.minY : box.maxY);
    }

    private static float z(AABB box, int corner) {
        return (float)((corner & 1) == 0 ? box.minZ : box.maxZ);
    }

    private static void lmb_submit_1(AABB box, int i, float f, Pose pose, VertexConsumer vertexConsumer) {
        outline(pose, vertexConsumer, box, i, f);
    }

    private static void lmb_submit_0(AABB box, int i, Pose pose, VertexConsumer vertexConsumer) {
        fill(pose, vertexConsumer, box, i);
    }

    public static CustomGeometryRenderer makeCustomGeometryRenderer2(AABB box, int i) {
        return (_p0, _p1) -> { WorldBoxRenderer.writeValue200(box, i, _p0, _p1); };
    }

    public static CustomGeometryRenderer makeCustomGeometryRenderer3(AABB box, int i, float f) {
        return (_p0, _p1) -> { WorldBoxRenderer.writeValue201(box, i, f, _p0, _p1); };
    }

    public static void writeValue200(AABB box, int i, Pose pose, VertexConsumer vertexConsumer) {
        lmb_submit_0(box, i, pose, vertexConsumer);
    }

    public static void writeValue201(AABB box, int i, float f, Pose pose, VertexConsumer vertexConsumer) {
        lmb_submit_1(box, i, f, pose, vertexConsumer);
    }

    static {
        int[][] faceCorners = new int[6][];
        int[] ints = new int[]{0, 1, 3, 2};
        ((Object[])faceCorners)[0] = ints;
        int[] ints2 = new int[]{4, 6, 7, 5};
        ((Object[])faceCorners)[1] = ints2;
        int[] ints3 = new int[]{0, 4, 5, 1};
        ((Object[])faceCorners)[2] = ints3;
        int[] ints4 = new int[]{2, 3, 7, 6};
        ((Object[])faceCorners)[3] = ints4;
        int[] ints5 = new int[]{0, 2, 6, 4};
        ((Object[])faceCorners)[4] = ints5;
        int[] ints6 = new int[]{1, 5, 7, 3};
        ((Object[])faceCorners)[5] = ints6;
        FACE_CORNERS = faceCorners;
        int[][] edgeCorners = new int[12][];
        int[] ints7 = new int[]{0, 1};
        ((Object[])edgeCorners)[0] = ints7;
        int[] ints8 = new int[]{2, 3};
        ((Object[])edgeCorners)[1] = ints8;
        int[] ints9 = new int[]{4, 5};
        ((Object[])edgeCorners)[2] = ints9;
        int[] ints10 = new int[]{6, 7};
        ((Object[])edgeCorners)[3] = ints10;
        int[] ints11 = new int[]{0, 2};
        ((Object[])edgeCorners)[4] = ints11;
        int[] ints12 = new int[]{1, 3};
        ((Object[])edgeCorners)[5] = ints12;
        int[] ints13 = new int[]{4, 6};
        ((Object[])edgeCorners)[6] = ints13;
        int[] ints14 = new int[]{5, 7};
        ((Object[])edgeCorners)[7] = ints14;
        int[] ints15 = new int[]{0, 4};
        ((Object[])edgeCorners)[8] = ints15;
        int[] ints16 = new int[]{1, 5};
        ((Object[])edgeCorners)[9] = ints16;
        int[] ints17 = new int[]{2, 6};
        ((Object[])edgeCorners)[10] = ints17;
        int[] ints18 = new int[]{3, 7};
        ((Object[])edgeCorners)[11] = ints18;
        EDGE_CORNERS = edgeCorners;
    }

}
