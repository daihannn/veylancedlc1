package ru.veylance.client.util;

import net.minecraft.world.phys.Vec3;

public final class TrailMeshBuilder {
    private static float[] sideOffsetsScratch;

    private TrailMeshBuilder() {
    }

    public static int loop(float[] positions, float[] uvs, int[] colors, int firstVertex, float[] points, int pointCount, float halfWidth, int argb) {
        float[] obj = new float[pointCount * 3];

        for (int i = 0; i < pointCount; i++) {
            int obj2 = (i + pointCount - 1) % pointCount * 3;
            int i2 = (i + 1) % pointCount * 3;
            int i3 = i * 3;
            float f = points[i2] - points[obj2];
            float f2 = points[i2 + 1] - points[obj2 + 1];
            float f3 = points[i2 + 2] - points[obj2 + 2];
            float f4 = f2 * points[i3 + 2] - f3 * points[i3 + 1];
            float f5 = f3 * points[i3] - f * points[i3 + 2];
            float f6 = f * points[i3 + 1] - f2 * points[i3];
            float f7 = (float)Math.sqrt(f4 * f4 + f5 * f5 + f6 * f6);
            if (f7 < 1.0E-6F) {
                f7 = 1.0F;
            }

            obj[i3] = f4 / f7 * halfWidth;
            obj[i3 + 1] = f5 / f7 * halfWidth;
            obj[i3 + 2] = f6 / f7 * halfWidth;
        }

        for (int i4 = 0; i4 < pointCount; i4++) {
            int obj3 = i4 * 3;
            int i5 = (i4 + 1) % pointCount * 3;
            firstVertex = appendRibbonVertex(positions, uvs, colors, firstVertex, points, obj, obj3, -1, argb);
            firstVertex = appendRibbonVertex(positions, uvs, colors, firstVertex, points, obj, obj3, 1, argb);
            firstVertex = appendRibbonVertex(positions, uvs, colors, firstVertex, points, obj, i5, 1, argb);
            firstVertex = appendRibbonVertex(positions, uvs, colors, firstVertex, points, obj, i5, -1, argb);
        }

        return firstVertex;
    }

    public static int appendRibbon(
        float[] positions, float[] uvs, int[] colors, int firstVertex, float[] points, int pointCount, float[] halfWidths, int[] pointColors
    ) {
        if (pointCount < 2) {
            return firstVertex;
        }

        if (sideOffsetsScratch.length < pointCount * 3) {
            sideOffsetsScratch = new float[pointCount * 3];
        }

        float[] sideOffsetsScratch2 = sideOffsetsScratch;

        for (int i = 0; i < pointCount; i++) {
            int obj = Math.max(i - 1, 0) * 3;
            int i2 = Math.min(i + 1, pointCount - 1) * 3;
            int i3 = i * 3;
            float f = points[i2] - points[obj];
            float f2 = points[i2 + 1] - points[obj + 1];
            float f3 = points[i2 + 2] - points[obj + 2];
            float f4 = f2 * points[i3 + 2] - f3 * points[i3 + 1];
            float f5 = f3 * points[i3] - f * points[i3 + 2];
            float f6 = f * points[i3 + 1] - f2 * points[i3];
            float f7 = (float)Math.sqrt(f4 * f4 + f5 * f5 + f6 * f6);
            if (f7 < 1.0E-7F) {
                f7 = 1.0F;
            }

            sideOffsetsScratch2[i3] = f4 / f7 * halfWidths[i];
            sideOffsetsScratch2[i3 + 1] = f5 / f7 * halfWidths[i];
            sideOffsetsScratch2[i3 + 2] = f6 / f7 * halfWidths[i];
        }

        for (int i4 = 0; i4 + 1 < pointCount; i4++) {
            int obj2 = i4 * 3;
            int i5 = (i4 + 1) * 3;
            firstVertex = appendRibbonVertex(positions, uvs, colors, firstVertex, points, sideOffsetsScratch2, obj2, -1, pointColors[i4]);
            firstVertex = appendRibbonVertex(positions, uvs, colors, firstVertex, points, sideOffsetsScratch2, obj2, 1, pointColors[i4]);
            firstVertex = appendRibbonVertex(positions, uvs, colors, firstVertex, points, sideOffsetsScratch2, i5, 1, pointColors[i4 + 1]);
            firstVertex = appendRibbonVertex(positions, uvs, colors, firstVertex, points, sideOffsetsScratch2, i5, -1, pointColors[i4 + 1]);
        }

        return firstVertex;
    }

    public static int appendRibbonWithUvs(
        float[] positions,
        float[] uvs,
        int[] colors,
        int firstVertex,
        float[] points,
        int pointCount,
        float[] halfWidths,
        int[] pointColors,
        float[] uCoordinates,
        float vNegative,
        float vPositive
    ) {
        if (pointCount < 2) {
            return firstVertex;
        }

        if (sideOffsetsScratch.length < pointCount * 3) {
            sideOffsetsScratch = new float[pointCount * 3];
        }

        float[] sideOffsetsScratch2 = sideOffsetsScratch;

        for (int i = 0; i < pointCount; i++) {
            int obj = Math.max(i - 1, 0) * 3;
            int i2 = Math.min(i + 1, pointCount - 1) * 3;
            int i3 = i * 3;
            float f = points[i2] - points[obj];
            float f2 = points[i2 + 1] - points[obj + 1];
            float f3 = points[i2 + 2] - points[obj + 2];
            float f4 = f2 * points[i3 + 2] - f3 * points[i3 + 1];
            float f5 = f3 * points[i3] - f * points[i3 + 2];
            float f6 = f * points[i3 + 1] - f2 * points[i3];
            float f7 = (float)Math.sqrt(f4 * f4 + f5 * f5 + f6 * f6);
            if (f7 < 1.0E-7F) {
                f7 = 1.0F;
            }

            sideOffsetsScratch2[i3] = f4 / f7 * halfWidths[i];
            sideOffsetsScratch2[i3 + 1] = f5 / f7 * halfWidths[i];
            sideOffsetsScratch2[i3 + 2] = f6 / f7 * halfWidths[i];
        }

        for (int i4 = 0; i4 + 1 < pointCount; i4++) {
            for (int i5 = 0; i5 < 4; i5++) {
                int obj2 = i5 != 0 && i5 != 1 ? i4 + 1 : i4;
                int i6 = i5 != 1 && i5 != 2 ? -1 : 1;
                int i7 = obj2 * 3;
                positions[firstVertex * 3] = points[i7] + sideOffsetsScratch2[i7] * i6;
                positions[firstVertex * 3 + 1] = points[i7 + 1] + sideOffsetsScratch2[i7 + 1] * i6;
                positions[firstVertex * 3 + 2] = points[i7 + 2] + sideOffsetsScratch2[i7 + 2] * i6;
                uvs[firstVertex * 2] = uCoordinates[obj2];
                uvs[firstVertex * 2 + 1] = i6 > 0 ? vPositive : vNegative;
                colors[firstVertex++] = pointColors[obj2];
            }
        }

        return firstVertex;
    }

    public static Vec3 joinDirection(Vec3 previous, Vec3 joint, Vec3 next, Vec3 camera) {
        Vec3 obj = joint.subtract(camera).normalize();
        Vec3 vec = joint.subtract(previous).cross(obj).normalize();
        Vec3 vec2 = next.subtract(joint).cross(obj).normalize();
        return obj.cross(vec.add(vec2)).normalize();
    }

    public static int appendSegmentWithClipDistances(
        float[] positions,
        float[] uvs,
        int[] colors,
        int[] clipDistances,
        int firstVertex,
        Vec3 start,
        Vec3 end,
        Vec3 camera,
        Vec3 startClipNormal,
        Vec3 endClipNormal,
        float halfWidth,
        int startColor,
        int endColor
    ) {
        Vec3 obj = start.lerp(end, 0.5).subtract(camera).normalize();
        if (obj == Vec3.ZERO) {
            obj = new Vec3(0.0, 0.0, 1.0);
        }

        Vec3 obj2 = end.subtract(start);
        Vec3 vec = obj2.cross(obj);
        double d = vec.length();
        Vec3 vec2 = d > 1.0E-5
            ? vec.scale(halfWidth / d)
            : obj.cross(Math.abs(obj.y) > 0.9 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0)).normalize().scale(halfWidth);
        Vec3 vec3 = obj.cross(vec2);
        Vec3 vec4 = start.subtract(vec3);
        Vec3 vec5 = end.add(vec3);
        double d2 = 32767.0 / (obj2.length() + 2.0F * halfWidth);

        for (int i = 0; i < 4; i++) {
            boolean obj3 = i >= 2;
            Vec3 vec6 = obj3 ? vec5 : vec4;
            int i2 = i != 1 && i != 2 ? -1 : 1;
            double d3 = vec6.x + i2 * vec2.x;
            double d4 = vec6.y + i2 * vec2.y;
            double d5 = vec6.z + i2 * vec2.z;
            positions[firstVertex * 3] = (float)d3;
            positions[firstVertex * 3 + 1] = (float)d4;
            positions[firstVertex * 3 + 2] = (float)d5;
            uvs[firstVertex * 2] = i2 * (obj3 ? 2 : 1);
            uvs[firstVertex * 2 + 1] = (float)(d / halfWidth);
            int i3 = scaledClipDistance(startClipNormal, start, d3, d4, d5, d2);
            int i4 = scaledClipDistance(endClipNormal, end, d3, d4, d5, -d2);
            clipDistances[firstVertex] = i3 & 65535 | i4 << 16;
            colors[firstVertex++] = obj3 ? endColor : startColor;
        }

        return firstVertex;
    }

    private static int scaledClipDistance(Vec3 normal, Vec3 origin, double x, double y, double z, double scale) {
        return normal == Vec3.ZERO ? 32767 : (int)Math.round(((x - origin.x) * normal.x + (y - origin.y) * normal.y + (z - origin.z) * normal.z) * scale);
    }

    public static int appendHorizontalQuad(
        float[] positions,
        float[] uvs,
        int[] colors,
        int firstVertex,
        float x,
        float y,
        float z,
        float basisX,
        float basisZ,
        float halfSize,
        float uNegative,
        float uPositive,
        float vNegative,
        float vPositive,
        int argb
    ) {
        float obj = -basisZ * halfSize;
        float f = basisX * halfSize;
        float f2 = basisX * halfSize;
        float f3 = basisZ * halfSize;

        for (int i = 0; i < 4; i++) {
            int obj2 = i != 1 && i != 2 ? -1 : 1;
            int i2 = i >= 2 ? 1 : -1;
            positions[firstVertex * 3] = x + obj * obj2 + f2 * i2;
            positions[firstVertex * 3 + 1] = y;
            positions[firstVertex * 3 + 2] = z + f * obj2 + f3 * i2;
            uvs[firstVertex * 2] = obj2 > 0 ? uPositive : uNegative;
            uvs[firstVertex * 2 + 1] = i2 > 0 ? vPositive : vNegative;
            colors[firstVertex++] = argb;
        }

        return firstVertex;
    }

    public static int appendOrientedQuad(
        float[] positions,
        float[] uvs,
        int[] colors,
        int firstVertex,
        float x,
        float y,
        float z,
        float axisUX,
        float axisUY,
        float axisUZ,
        float axisVX,
        float axisVY,
        float axisVZ,
        float halfSize,
        float uNegative,
        float uPositive,
        float vPositive,
        float vNegative,
        int argb
    ) {
        for (int i = 0; i < 4; i++) {
            int obj = i != 1 && i != 2 ? -1 : 1;
            int i2 = i >= 2 ? 1 : -1;
            positions[firstVertex * 3] = x + (axisUX * obj + axisVX * i2) * halfSize;
            positions[firstVertex * 3 + 1] = y + (axisUY * obj + axisVY * i2) * halfSize;
            positions[firstVertex * 3 + 2] = z + (axisUZ * obj + axisVZ * i2) * halfSize;
            uvs[firstVertex * 2] = obj > 0 ? uPositive : uNegative;
            uvs[firstVertex * 2 + 1] = i2 > 0 ? vPositive : vNegative;
            colors[firstVertex++] = argb;
        }

        return firstVertex;
    }

    public static int smooth(float[] points, float[] widths, int pointCount, int subdivisions, float[] outputPoints, float[] outputWidths) {
        if (pointCount < 2) {
            return 0;
        }

        int obj = 0;

        for (int i = 0; i + 1 < pointCount; i++) {
            int obj2 = Math.max(i - 1, 0) * 3;
            int i2 = i * 3;
            int i3 = (i + 1) * 3;
            int i4 = Math.min(i + 2, pointCount - 1) * 3;

            for (int i5 = 0; i5 < subdivisions; i5++) {
                float obj3 = (float)i5 / subdivisions;
                float f = obj3 * obj3;
                float f2 = f * obj3;
                float f3 = -0.5F * f2 + f - 0.5F * obj3;
                float f4 = 1.5F * f2 - 2.5F * f + 1.0F;
                float f5 = -1.5F * f2 + 2.0F * f + 0.5F * obj3;
                float f6 = 0.5F * f2 - 0.5F * f;

                for (int i6 = 0; i6 < 3; i6++) {
                    outputPoints[obj * 3 + i6] = points[obj2 + i6] * f3
                        + points[i2 + i6] * f4
                        + points[i3 + i6] * f5
                        + points[i4 + i6] * f6;
                }

                outputWidths[obj++] = widths[i] + (widths[i + 1] - widths[i]) * obj3;
            }
        }

        int obj4 = (pointCount - 1) * 3;
        outputPoints[obj * 3] = points[obj4];
        outputPoints[obj * 3 + 1] = points[obj4 + 1];
        outputPoints[obj * 3 + 2] = points[obj4 + 2];
        outputWidths[obj++] = widths[pointCount - 1];
        return obj;
    }

    private static int appendRibbonVertex(
        float[] positions, float[] uvs, int[] colors, int vertex, float[] points, float[] sideOffsets, int pointOffset, int side, int argb
    ) {
        positions[vertex * 3] = points[pointOffset] + sideOffsets[pointOffset] * side;
        positions[vertex * 3 + 1] = points[pointOffset + 1] + sideOffsets[pointOffset + 1] * side;
        positions[vertex * 3 + 2] = points[pointOffset + 2] + sideOffsets[pointOffset + 2] * side;
        uvs[vertex * 2] = 0.0F;
        uvs[vertex * 2 + 1] = side > 0 ? 1.0F : 0.0F;
        colors[vertex] = argb;
        return vertex + 1;
    }

    static {
        float[] sideOffsetsScratch2 = new float[0];
        sideOffsetsScratch = sideOffsetsScratch2;
    }
}
