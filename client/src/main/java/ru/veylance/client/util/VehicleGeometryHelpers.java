package ru.veylance.client.util;
import ru.veylance.client.cosmetic.CosmeticMesh;

import org.joml.Vector3f;

public final class VehicleGeometryHelpers {
    public static int count359;
    public static int count360;
    public static int count361;
    public static int count362;
    public static int count363;
    public static int count364;
    public static final int count365 = -16382198;
    public static final int count366 = -1644308;
    public static final int count367 = -15395045;
    public static final int count368 = -15263200;
    public static final int count369 = -13354426;
    public static final int count370 = -13946821;
    public static final int count371 = -9734518;
    public static final int count372 = -6905160;
    public static final int count373 = -15197408;
    public static final int count374 = -14539218;
    public static final int count375 = -14407373;
    public static final int count376 = -10853000;
    public static final int count377 = -8550244;
    public static final int count378 = -2546898;
    public static final int count379 = -13090996;
    public static final int count380 = -1;
    public static final int count381 = -15526372;
    public static final int count382 = -14275528;
    public static final int count383 = -525569;
    public static final int count384 = -3283713;
    public static final int count385 = -19928;
    public static final int count386 = -58585;
    public static final int count387 = -15000027;
    private static VehicleMaterialAtlas.Paint currentPaint;
    private static final String[] licensePlateGlyphRows;

    private VehicleGeometryHelpers() {
    }

    public static void paint(VehicleMaterialAtlas.Paint paint) {
        currentPaint = paint;
        count364 = -16777217;
        count359 = -16777217;
        count360 = -16777217;
        count361 = -16777217;
        count362 = -18422042;
        count363 = -21974864;
    }

    public static CosmeticMesh newVehicleMesh() {
        return new CosmeticMesh().texture(VehicleMaterialAtlas.INSTANCE);
    }

    public static void triUV(
        CosmeticMesh mesh,
        float x0,
        float y0,
        float z0,
        float normalX0,
        float normalY0,
        float normalZ0,
        float u0,
        float v0,
        int argb0,
        float x1,
        float y1,
        float z1,
        float normalX1,
        float normalY1,
        float normalZ1,
        float u1,
        float v1,
        int argb1,
        float x2,
        float y2,
        float z2,
        float normalX2,
        float normalY2,
        float normalZ2,
        float u2,
        float v2,
        int argb2
    ) {
        if (containsUv(VehicleMaterialAtlas.PAINT_UV, u0, v0)
            && containsUv(VehicleMaterialAtlas.PAINT_UV, u1, v1)
            && containsUv(VehicleMaterialAtlas.PAINT_UV, u2, v2)) {
            u0 = u1 = u2 = (!isPaintMarker(argb0) && !isPaintMarker(argb1) && !isPaintMarker(argb2) ? VehicleMaterialAtlas.Paint.PLAIN : currentPaint).u();
            v0 = VehicleMaterialAtlas.paintRow(up(normalX0, normalY0, normalZ0));
            v1 = VehicleMaterialAtlas.paintRow(up(normalX1, normalY1, normalZ1));
            v2 = VehicleMaterialAtlas.paintRow(up(normalX2, normalY2, normalZ2));
        } else if (containsUv(VehicleMaterialAtlas.GLASS_UV, u0, v0)) {
            if (argb0 == -1) {
                argb0 = VehicleMaterialAtlas.glass(up(normalX0, normalY0, normalZ0));
            }

            if (argb1 == -1) {
                argb1 = VehicleMaterialAtlas.glass(up(normalX1, normalY1, normalZ1));
            }

            if (argb2 == -1) {
                argb2 = VehicleMaterialAtlas.glass(up(normalX2, normalY2, normalZ2));
            }
        }

        int color0 = opaquePaintColor(argb0);
        int color1 = opaquePaintColor(argb1);
        int color2 = opaquePaintColor(argb2);
        float edge01X = x1 - x0;
        float edge01Y = y1 - y0;
        float edge01Z = z1 - z0;
        float edge02X = x2 - x0;
        float edge02Y = y2 - y0;
        float edge02Z = z2 - z0;
        float crossX = edge01Y * edge02Z - edge01Z * edge02Y;
        float crossY = edge01Z * edge02X - edge01X * edge02Z;
        float crossZ = edge01X * edge02Y - edge01Y * edge02X;
        if (crossX * (normalX0 + normalX1 + normalX2) + crossY * (normalY0 + normalY1 + normalY2) + crossZ * (normalZ0 + normalZ1 + normalZ2) >= 0.0F) {
            mesh.vertex(x0, y0, z0, normalX0, normalY0, normalZ0, u0, v0, color0);
            mesh.vertex(x1, y1, z1, normalX1, normalY1, normalZ1, u1, v1, color1);
            mesh.vertex(x2, y2, z2, normalX2, normalY2, normalZ2, u2, v2, color2);
        } else {
            mesh.vertex(x0, y0, z0, normalX0, normalY0, normalZ0, u0, v0, color0);
            mesh.vertex(x2, y2, z2, normalX2, normalY2, normalZ2, u2, v2, color2);
            mesh.vertex(x1, y1, z1, normalX1, normalY1, normalZ1, u1, v1, color1);
        }
    }

    private static boolean containsUv(float[] uvBounds, float u, float v) {
        return u >= uvBounds[0] - 1.0E-4F && u <= uvBounds[2] + 1.0E-4F && v >= uvBounds[1] - 1.0E-4F && v <= uvBounds[3] + 1.0E-4F;
    }

    private static boolean isPaintMarker(int argb) {
        return argb >>> 24 == 254;
    }

    private static int opaquePaintColor(int argb) {
        return isPaintMarker(argb) ? argb | 0xFF000000 : argb;
    }

    private static float up(float normalX, float normalY, float normalZ) {
        float normalLength = (float)Math.sqrt(normalX * normalX + normalY * normalY + normalZ * normalZ);
        return normalLength < 1.0E-6F ? 0.0F : -normalY / normalLength;
    }

    public static void tri(
        CosmeticMesh mesh,
        float x0,
        float y0,
        float z0,
        float normalX0,
        float normalY0,
        float normalZ0,
        int argb0,
        float x1,
        float y1,
        float z1,
        float normalX1,
        float normalY1,
        float normalZ1,
        int argb1,
        float x2,
        float y2,
        float z2,
        float normalX2,
        float normalY2,
        float normalZ2,
        int argb2
    ) {
        float whiteU = (VehicleMaterialAtlas.WHITE_UV[0] + VehicleMaterialAtlas.WHITE_UV[2]) * 0.5F;
        float whiteV = (VehicleMaterialAtlas.WHITE_UV[1] + VehicleMaterialAtlas.WHITE_UV[3]) * 0.5F;
        triUV(
            mesh,
            x0,
            y0,
            z0,
            normalX0,
            normalY0,
            normalZ0,
            whiteU,
            whiteV,
            argb0,
            x1,
            y1,
            z1,
            normalX1,
            normalY1,
            normalZ1,
            whiteU,
            whiteV,
            argb1,
            x2,
            y2,
            z2,
            normalX2,
            normalY2,
            normalZ2,
            whiteU,
            whiteV,
            argb2
        );
    }

    public static void quadUV(
        CosmeticMesh mesh,
        float x0,
        float y0,
        float z0,
        float x1,
        float y1,
        float z1,
        float x2,
        float y2,
        float z2,
        float x3,
        float y3,
        float z3,
        float normalX,
        float normalY,
        float normalZ,
        float[] uvBounds,
        int argb0,
        int argb1,
        int argb2,
        int argb3
    ) {
        float diagonalX = x2 - x0;
        float diagonalY = y2 - y0;
        float diagonalZ = z2 - z0;
        float oppositeEdgeX = x3 - x1;
        float oppositeEdgeY = y3 - y1;
        float oppositeEdgeZ = z3 - z1;
        float crossX = diagonalY * oppositeEdgeZ - diagonalZ * oppositeEdgeY;
        float crossY = diagonalZ * oppositeEdgeX - diagonalX * oppositeEdgeZ;
        float crossZ = diagonalX * oppositeEdgeY - diagonalY * oppositeEdgeX;
        float normalLength = (float)Math.sqrt(crossX * crossX + crossY * crossY + crossZ * crossZ);
        if (!(normalLength < 1.0E-7F)) {
            float faceNormalX = crossX / normalLength;
            float faceNormalY = crossY / normalLength;
            float faceNormalZ = crossZ / normalLength;
            if (faceNormalX * normalX + faceNormalY * normalY + faceNormalZ * normalZ < 0.0F) {
                faceNormalX = -faceNormalX;
                faceNormalY = -faceNormalY;
                faceNormalZ = -faceNormalZ;
            }

            triUV(
                mesh,
                x0,
                y0,
                z0,
                faceNormalX,
                faceNormalY,
                faceNormalZ,
                uvBounds[0],
                uvBounds[1],
                argb0,
                x1,
                y1,
                z1,
                faceNormalX,
                faceNormalY,
                faceNormalZ,
                uvBounds[2],
                uvBounds[1],
                argb1,
                x2,
                y2,
                z2,
                faceNormalX,
                faceNormalY,
                faceNormalZ,
                uvBounds[2],
                uvBounds[3],
                argb2
            );
            triUV(
                mesh,
                x0,
                y0,
                z0,
                faceNormalX,
                faceNormalY,
                faceNormalZ,
                uvBounds[0],
                uvBounds[1],
                argb0,
                x2,
                y2,
                z2,
                faceNormalX,
                faceNormalY,
                faceNormalZ,
                uvBounds[2],
                uvBounds[3],
                argb2,
                x3,
                y3,
                z3,
                faceNormalX,
                faceNormalY,
                faceNormalZ,
                uvBounds[0],
                uvBounds[3],
                argb3
            );
        }
    }

    public static void quad(
        CosmeticMesh mesh,
        float x0,
        float y0,
        float z0,
        float x1,
        float y1,
        float z1,
        float x2,
        float y2,
        float z2,
        float x3,
        float y3,
        float z3,
        float normalX,
        float normalY,
        float normalZ,
        int argb0,
        int argb1,
        int argb2,
        int argb3
    ) {
        quadUV(mesh, x0, y0, z0, x1, y1, z1, x2, y2, z2, x3, y3, z3, normalX, normalY, normalZ, VehicleMaterialAtlas.WHITE_UV, argb0, argb1, argb2, argb3);
    }

    public static void quad(
        CosmeticMesh mesh,
        float x0,
        float y0,
        float z0,
        float x1,
        float y1,
        float z1,
        float x2,
        float y2,
        float z2,
        float x3,
        float y3,
        float z3,
        float normalX,
        float normalY,
        float normalZ,
        int argb
    ) {
        quadUV(mesh, x0, y0, z0, x1, y1, z1, x2, y2, z2, x3, y3, z3, normalX, normalY, normalZ, VehicleMaterialAtlas.WHITE_UV, argb, argb, argb, argb);
    }

    public static void boxUV(
        CosmeticMesh mesh, float x0, float y0, float z0, float x1, float y1, float z1, float[] uvBounds, int topArgb, int sideArgb, int bottomArgb
    ) {
        float minX = Math.min(x0, x1);
        float maxX = Math.max(x0, x1);
        float minY = Math.min(y0, y1);
        float maxY = Math.max(y0, y1);
        float minZ = Math.min(z0, z1);
        float maxZ = Math.max(z0, z1);
        int upperSideArgb = CosmeticMesh.mix(sideArgb, topArgb, 0.36F);
        int lowerSideArgb = CosmeticMesh.mix(sideArgb, bottomArgb, 0.28F);
        quadUV(mesh, minX, minY, maxZ, maxX, minY, maxZ, maxX, minY, minZ, minX, minY, minZ, 0.0F, -1.0F, 0.0F, uvBounds, topArgb, topArgb, topArgb, topArgb);
        quadUV(
            mesh,
            minX,
            maxY,
            minZ,
            maxX,
            maxY,
            minZ,
            maxX,
            maxY,
            maxZ,
            minX,
            maxY,
            maxZ,
            0.0F,
            1.0F,
            0.0F,
            uvBounds,
            bottomArgb,
            bottomArgb,
            bottomArgb,
            bottomArgb
        );
        quadUV(
            mesh,
            minX,
            minY,
            minZ,
            maxX,
            minY,
            minZ,
            maxX,
            maxY,
            minZ,
            minX,
            maxY,
            minZ,
            0.0F,
            0.0F,
            -1.0F,
            uvBounds,
            upperSideArgb,
            upperSideArgb,
            lowerSideArgb,
            lowerSideArgb
        );
        quadUV(
            mesh,
            maxX,
            minY,
            maxZ,
            minX,
            minY,
            maxZ,
            minX,
            maxY,
            maxZ,
            maxX,
            maxY,
            maxZ,
            0.0F,
            0.0F,
            1.0F,
            uvBounds,
            upperSideArgb,
            upperSideArgb,
            lowerSideArgb,
            lowerSideArgb
        );
        quadUV(
            mesh,
            maxX,
            minY,
            minZ,
            maxX,
            minY,
            maxZ,
            maxX,
            maxY,
            maxZ,
            maxX,
            maxY,
            minZ,
            1.0F,
            0.0F,
            0.0F,
            uvBounds,
            upperSideArgb,
            upperSideArgb,
            lowerSideArgb,
            lowerSideArgb
        );
        quadUV(
            mesh,
            minX,
            minY,
            maxZ,
            minX,
            minY,
            minZ,
            minX,
            maxY,
            minZ,
            minX,
            maxY,
            maxZ,
            -1.0F,
            0.0F,
            0.0F,
            uvBounds,
            upperSideArgb,
            upperSideArgb,
            lowerSideArgb,
            lowerSideArgb
        );
    }

    public static void box(CosmeticMesh mesh, float x0, float y0, float z0, float x1, float y1, float z1, int topArgb, int sideArgb, int bottomArgb) {
        boxUV(mesh, x0, y0, z0, x1, y1, z1, VehicleMaterialAtlas.PAINT_UV, topArgb, sideArgb, bottomArgb);
    }

    public static void box(CosmeticMesh mesh, float x0, float y0, float z0, float x1, float y1, float z1, int argb) {
        float[] uvBounds = argb == -13354426
            ? VehicleMaterialAtlas.CARBON_UV
            : (
                argb == -16382198
                    ? VehicleMaterialAtlas.WHITE_UV
                    : (argb != -9734518 && argb != -6905160 ? VehicleMaterialAtlas.PAINT_UV : VehicleMaterialAtlas.METAL_UV)
            );
        boxUV(mesh, x0, y0, z0, x1, y1, z1, uvBounds, CosmeticMesh.multiplyRgb(argb, 1.18F), argb, CosmeticMesh.multiplyRgb(argb, 0.74F));
    }

    public static void grilleBox(CosmeticMesh mesh, float x0, float y0, float z0, float x1, float y1, float z1) {
        boxUV(mesh, x0, y0, z0, x1, y1, z1, VehicleMaterialAtlas.GRILLE_UV, -12433324, -13354428, -16382198);
    }

    public static void hexUV(
        CosmeticMesh mesh,
        float[][] frontCorners,
        float[][] rearCorners,
        float[] uvBounds,
        int topArgb,
        int sideArgb,
        int bottomArgb,
        int frontArgb,
        int rearArgb
    ) {
        float centerX = 0.0F;
        float centerY = 0.0F;
        float centerZ = 0.0F;

        for (int cornerIndex = 0; cornerIndex < 4; cornerIndex++) {
            centerX += frontCorners[cornerIndex][0] + rearCorners[cornerIndex][0];
            centerY += frontCorners[cornerIndex][1] + rearCorners[cornerIndex][1];
            centerZ += frontCorners[cornerIndex][2] + rearCorners[cornerIndex][2];
        }

        centerX /= 8.0F;
        centerY /= 8.0F;
        centerZ /= 8.0F;
        int upperSideArgb = CosmeticMesh.mix(sideArgb, topArgb, 0.36F);
        int lowerSideArgb = CosmeticMesh.mix(sideArgb, bottomArgb, 0.25F);
        emitOutwardQuad(
            mesh, frontCorners[0], frontCorners[1], rearCorners[1], rearCorners[0], centerX, centerY, centerZ, uvBounds, topArgb, topArgb, topArgb, topArgb
        );
        emitOutwardQuad(
            mesh,
            frontCorners[3],
            rearCorners[3],
            rearCorners[2],
            frontCorners[2],
            centerX,
            centerY,
            centerZ,
            uvBounds,
            bottomArgb,
            bottomArgb,
            bottomArgb,
            bottomArgb
        );
        emitOutwardQuad(
            mesh,
            frontCorners[1],
            frontCorners[2],
            rearCorners[2],
            rearCorners[1],
            centerX,
            centerY,
            centerZ,
            uvBounds,
            upperSideArgb,
            lowerSideArgb,
            lowerSideArgb,
            upperSideArgb
        );
        emitOutwardQuad(
            mesh,
            rearCorners[0],
            rearCorners[3],
            frontCorners[3],
            frontCorners[0],
            centerX,
            centerY,
            centerZ,
            uvBounds,
            upperSideArgb,
            lowerSideArgb,
            lowerSideArgb,
            upperSideArgb
        );
        emitOutwardQuad(
            mesh,
            frontCorners[0],
            frontCorners[3],
            frontCorners[2],
            frontCorners[1],
            centerX,
            centerY,
            centerZ,
            uvBounds,
            frontArgb,
            frontArgb,
            frontArgb,
            frontArgb
        );
        emitOutwardQuad(
            mesh, rearCorners[1], rearCorners[2], rearCorners[3], rearCorners[0], centerX, centerY, centerZ, uvBounds, rearArgb, rearArgb, rearArgb, rearArgb
        );
    }

    public static void hex(CosmeticMesh mesh, float[][] frontCorners, float[][] rearCorners, int topArgb, int sideArgb, int bottomArgb, int frontArgb, int rearArgb) {
        hexUV(mesh, frontCorners, rearCorners, VehicleMaterialAtlas.PAINT_UV, topArgb, sideArgb, bottomArgb, frontArgb, rearArgb);
    }

    private static void emitOutwardQuad(
        CosmeticMesh mesh,
        float[] corner0,
        float[] corner1,
        float[] corner2,
        float[] corner3,
        float centerX,
        float centerY,
        float centerZ,
        float[] uvBounds,
        int argb0,
        int argb1,
        int argb2,
        int argb3
    ) {
        float outwardX = (corner0[0] + corner1[0] + corner2[0] + corner3[0]) * 0.25F - centerX;
        float outwardY = (corner0[1] + corner1[1] + corner2[1] + corner3[1]) * 0.25F - centerY;
        float outwardZ = (corner0[2] + corner1[2] + corner2[2] + corner3[2]) * 0.25F - centerZ;
        quadUV(
            mesh,
            corner0[0],
            corner0[1],
            corner0[2],
            corner1[0],
            corner1[1],
            corner1[2],
            corner2[0],
            corner2[1],
            corner2[2],
            corner3[0],
            corner3[1],
            corner3[2],
            outwardX,
            outwardY,
            outwardZ,
            uvBounds,
            argb0,
            argb1,
            argb2,
            argb3
        );
    }

    public static void taperedBodyUV(
        CosmeticMesh mesh,
        float frontZ,
        float frontTopY,
        float frontBottomY,
        float frontTopHalfWidth,
        float frontBottomHalfWidth,
        float rearZ,
        float rearTopY,
        float rearBottomY,
        float rearTopHalfWidth,
        float rearBottomHalfWidth,
        float[] uvBounds,
        int topArgb,
        int sideArgb,
        int bottomArgb
    ) {
        float[][] frontCorners = new float[][]{
            {-frontTopHalfWidth, frontTopY, frontZ},
            {frontTopHalfWidth, frontTopY, frontZ},
            {frontBottomHalfWidth, frontBottomY, frontZ},
            {-frontBottomHalfWidth, frontBottomY, frontZ}
        };
        float[][] rearCorners = new float[][]{
            {-rearTopHalfWidth, rearTopY, rearZ},
            {rearTopHalfWidth, rearTopY, rearZ},
            {rearBottomHalfWidth, rearBottomY, rearZ},
            {-rearBottomHalfWidth, rearBottomY, rearZ}
        };
        hexUV(mesh, frontCorners, rearCorners, uvBounds, topArgb, sideArgb, bottomArgb, sideArgb, sideArgb);
    }

    public static void taperedImpl(
        CosmeticMesh mesh,
        float frontZ,
        float frontTopY,
        float frontBottomY,
        float frontTopHalfWidth,
        float frontBottomHalfWidth,
        float rearZ,
        float rearTopY,
        float rearBottomY,
        float rearTopHalfWidth,
        float rearBottomHalfWidth,
        int topArgb,
        int sideArgb,
        int bottomArgb
    ) {
        float[] uvBounds = topArgb == -13354426 ? VehicleMaterialAtlas.CARBON_UV : VehicleMaterialAtlas.PAINT_UV;
        taperedBodyUV(
            mesh,
            frontZ,
            frontTopY,
            frontBottomY,
            frontTopHalfWidth,
            frontBottomHalfWidth,
            rearZ,
            rearTopY,
            rearBottomY,
            rearTopHalfWidth,
            rearBottomHalfWidth,
            uvBounds,
            topArgb,
            sideArgb,
            bottomArgb
        );
    }

    public static VehicleGeometryHelpers.Section[] subdivide(VehicleGeometryHelpers.Section[] sections, int subdivisions) {
        int sectionCount = sections.length;
        int profileRows = VehicleGeometryHelpers.Section.readHw(sections[0]).length;
        int outputCount = (sectionCount - 1) * subdivisions + 1;
        VehicleGeometryHelpers.Section[] result = new VehicleGeometryHelpers.Section[outputCount];
        int outputIndex = 0;

        for (int segmentIndex = 0; segmentIndex < sectionCount - 1; segmentIndex++) {
            int previousIndex = Math.max(0, segmentIndex - 1);
            int startIndex = segmentIndex;
            int endIndex = segmentIndex + 1;
            int nextIndex = Math.min(sectionCount - 1, segmentIndex + 2);
            int sampleCount = segmentIndex == sectionCount - 2 ? subdivisions + 1 : subdivisions;

            for (int sampleIndex = 0; sampleIndex < sampleCount; sampleIndex++) {
                float t = (float)sampleIndex / subdivisions;
                float z = VehicleGeometryHelpers.Section.readZ(sections[startIndex])
                    + (VehicleGeometryHelpers.Section.readZ(sections[endIndex]) - VehicleGeometryHelpers.Section.readZ(sections[startIndex]))
                        * t;
                float planCurve = catmullRom(
                    VehicleGeometryHelpers.Section.readPlanCurve(sections[previousIndex]),
                    VehicleGeometryHelpers.Section.readPlanCurve(sections[startIndex]),
                    VehicleGeometryHelpers.Section.readPlanCurve(sections[endIndex]),
                    VehicleGeometryHelpers.Section.readPlanCurve(sections[nextIndex]),
                    t
                );
                float[] halfWidths = new float[profileRows];
                float[] heights = new float[profileRows];
                int[] colors = new int[profileRows];

                for (int rowIndex = 0; rowIndex < profileRows; rowIndex++) {
                    halfWidths[rowIndex] = Math.max(
                        0.0F,
                        catmullRom(
                            VehicleGeometryHelpers.Section.readHw(sections[previousIndex])[rowIndex],
                            VehicleGeometryHelpers.Section.readHw(sections[startIndex])[rowIndex],
                            VehicleGeometryHelpers.Section.readHw(sections[endIndex])[rowIndex],
                            VehicleGeometryHelpers.Section.readHw(sections[nextIndex])[rowIndex],
                            t
                        )
                    );
                    heights[rowIndex] = catmullRom(
                        VehicleGeometryHelpers.Section.readY(sections[previousIndex])[rowIndex],
                        VehicleGeometryHelpers.Section.readY(sections[startIndex])[rowIndex],
                        VehicleGeometryHelpers.Section.readY(sections[endIndex])[rowIndex],
                        VehicleGeometryHelpers.Section.readY(sections[nextIndex])[rowIndex],
                        t
                    );
                    colors[rowIndex] = CosmeticMesh.mix(
                        VehicleGeometryHelpers.Section.readCol(sections[startIndex])[rowIndex],
                        VehicleGeometryHelpers.Section.readCol(sections[endIndex])[rowIndex],
                        t
                    );
                }

                result[outputIndex++] = new VehicleGeometryHelpers.Section(z, planCurve, halfWidths, heights, colors);
            }
        }

        return result;
    }

    private static float catmullRom(float p0, float p1, float p2, float p3, float t) {
        float tSquared = t * t;
        float tCubed = tSquared * t;
        return 0.5F * (2.0F * p1 + (-p0 + p2) * t + (2.0F * p0 - 5.0F * p1 + 4.0F * p2 - p3) * tSquared + (-p0 + 3.0F * p1 - 3.0F * p2 + p3) * tCubed);
    }

    public static void loftCarHull(
        CosmeticMesh mesh,
        VehicleGeometryHelpers.Section[] sections,
        float frontAxleZ,
        float rearAxleZ,
        float frontWheelRadius,
        float rearWheelRadius,
        float archClearance,
        float fenderFlare,
        boolean squaredArches,
        float creaseCosine
    ) {
        VehicleGeometryHelpers.Section[] refinedSections = subdivide(sections, 6);
        float frontArchRadius = frontWheelRadius + archClearance;
        float rearArchRadius = rearWheelRadius + archClearance;

        for (int sectionIndex = 0; sectionIndex < refinedSections.length; sectionIndex++) {
            VehicleGeometryHelpers.Section section = refinedSections[sectionIndex];
            float[] halfWidths = (float[])VehicleGeometryHelpers.Section.readHw(section).clone();
            float[] heights = (float[])VehicleGeometryHelpers.Section.readY(section).clone();
            int[] colors = (int[])VehicleGeometryHelpers.Section.readCol(section).clone();
            if (!squaredArches
                && VehicleGeometryHelpers.Section.readZ(section) > frontAxleZ + frontArchRadius + 1.5F
                && VehicleGeometryHelpers.Section.readZ(section) < rearAxleZ - rearArchRadius - 1.5F) {
                float axleMidpointZ = (frontAxleZ + rearAxleZ) * 0.5F;
                float waistHalfLength = (rearAxleZ - frontAxleZ) * 0.5F - Math.max(frontArchRadius, rearArchRadius) - 1.5F;
                if (waistHalfLength > 1.0F) {
                    float waistFraction = Math.max(
                        0.0F, 1.0F - Math.abs(VehicleGeometryHelpers.Section.readZ(section) - axleMidpointZ) / waistHalfLength
                    );
                    float waistBlend = waistFraction * waistFraction * (3.0F - 2.0F * waistFraction);
                    if (halfWidths.length >= 6) {
                        halfWidths[2] -= waistBlend * 0.65F;
                        halfWidths[4] += waistBlend * 0.25F;
                    }
                }
            }

            shapeWheelArch(
                VehicleGeometryHelpers.Section.readZ(section),
                frontAxleZ,
                frontWheelRadius,
                frontArchRadius,
                fenderFlare,
                squaredArches,
                halfWidths,
                heights
            );
            shapeWheelArch(
                VehicleGeometryHelpers.Section.readZ(section),
                rearAxleZ,
                rearWheelRadius,
                rearArchRadius,
                fenderFlare * 1.15F,
                squaredArches,
                halfWidths,
                heights
            );
            refinedSections[sectionIndex] = subdivideSectionProfile(
                new VehicleGeometryHelpers.Section(
                    VehicleGeometryHelpers.Section.readZ(section), VehicleGeometryHelpers.Section.readPlanCurve(section), halfWidths, heights, colors
                ),
                3,
                3,
                squaredArches ? 0.45F : 1.0F
            );
        }

        loftSmoothSymmetric(mesh, refinedSections, true, true, creaseCosine, VehicleMaterialAtlas.PAINT_UV);
    }

    private static VehicleGeometryHelpers.Section subdivideSectionProfile(
        VehicleGeometryHelpers.Section section, int firstSmoothedRow, int subdivisions, float smoothBlend
    ) {
        int profileRows = VehicleGeometryHelpers.Section.readHw(section).length;
        if (firstSmoothedRow >= profileRows - 1) {
            return section;
        }

        int outputCount = firstSmoothedRow + (profileRows - 1 - firstSmoothedRow) * subdivisions + 1;
        float[] halfWidths = new float[outputCount];
        float[] heights = new float[outputCount];
        int[] colors = new int[outputCount];

        for (int prefixIndex = 0; prefixIndex < firstSmoothedRow; prefixIndex++) {
            halfWidths[prefixIndex] = VehicleGeometryHelpers.Section.readHw(section)[prefixIndex];
            heights[prefixIndex] = VehicleGeometryHelpers.Section.readY(section)[prefixIndex];
            colors[prefixIndex] = VehicleGeometryHelpers.Section.readCol(section)[prefixIndex];
        }

        for (int rowIndex = firstSmoothedRow; rowIndex < profileRows - 1; rowIndex++) {
            int previousIndex = Math.max(firstSmoothedRow, rowIndex - 1);
            int nextIndex = Math.min(profileRows - 1, rowIndex + 2);

            for (int sampleIndex = 0; sampleIndex < subdivisions; sampleIndex++) {
                float t = (float)sampleIndex / subdivisions;
                int outputIndex = firstSmoothedRow + (rowIndex - firstSmoothedRow) * subdivisions + sampleIndex;
                float linearHalfWidth = VehicleGeometryHelpers.Section.readHw(section)[rowIndex]
                    + (VehicleGeometryHelpers.Section.readHw(section)[rowIndex + 1] - VehicleGeometryHelpers.Section.readHw(section)[rowIndex])
                        * t;
                float linearHeight = VehicleGeometryHelpers.Section.readY(section)[rowIndex]
                    + (VehicleGeometryHelpers.Section.readY(section)[rowIndex + 1] - VehicleGeometryHelpers.Section.readY(section)[rowIndex])
                        * t;
                halfWidths[outputIndex] = Math.max(
                    0.0F,
                    linearHalfWidth
                        + (
                                catmullRom(
                                        VehicleGeometryHelpers.Section.readHw(section)[previousIndex],
                                        VehicleGeometryHelpers.Section.readHw(section)[rowIndex],
                                        VehicleGeometryHelpers.Section.readHw(section)[rowIndex + 1],
                                        VehicleGeometryHelpers.Section.readHw(section)[nextIndex],
                                        t
                                    )
                                    - linearHalfWidth
                            )
                            * smoothBlend
                );
                heights[outputIndex] = linearHeight
                    + (
                            catmullRom(
                                    VehicleGeometryHelpers.Section.readY(section)[previousIndex],
                                    VehicleGeometryHelpers.Section.readY(section)[rowIndex],
                                    VehicleGeometryHelpers.Section.readY(section)[rowIndex + 1],
                                    VehicleGeometryHelpers.Section.readY(section)[nextIndex],
                                    t
                                )
                                - linearHeight
                        )
                        * smoothBlend;
                colors[outputIndex] = CosmeticMesh.mix(
                    VehicleGeometryHelpers.Section.readCol(section)[rowIndex], VehicleGeometryHelpers.Section.readCol(section)[rowIndex + 1], t
                );
            }
        }

        halfWidths[outputCount - 1] = VehicleGeometryHelpers.Section.readHw(section)[profileRows - 1];
        heights[outputCount - 1] = VehicleGeometryHelpers.Section.readY(section)[profileRows - 1];
        colors[outputCount - 1] = VehicleGeometryHelpers.Section.readCol(section)[profileRows - 1];
        return new VehicleGeometryHelpers.Section(
            VehicleGeometryHelpers.Section.readZ(section), VehicleGeometryHelpers.Section.readPlanCurve(section), halfWidths, heights, colors
        );
    }

    public static void canopy(
        CosmeticMesh mesh,
        VehicleGeometryHelpers.Cabin[] cabins,
        int windshieldEndIndex,
        int rearWindowStartIndex,
        boolean rearGlass,
        boolean capRear,
        float pillarZ,
        float pillarHalfWidth,
        int roofArgb,
        float[] roofUvBounds
    ) {
        int cabinCount = cabins.length;
        int sectionSegments = (cabinCount - 1) * 5;
        float[][] positionsX = new float[sectionSegments + 1][9];
        float[][] positionsY = new float[sectionSegments + 1][9];
        float[][] positionsZ = new float[sectionSegments + 1][9];

        for (int sampleIndex = 0; sampleIndex <= sectionSegments; sampleIndex++) {
            int segmentIndex = Math.min(sampleIndex / 5, cabinCount - 2);
            float t = (sampleIndex - segmentIndex * 5) / 5.0F;
            VehicleGeometryHelpers.Cabin previousCabin = cabins[Math.max(0, segmentIndex - 1)];
            VehicleGeometryHelpers.Cabin startCabin = cabins[segmentIndex];
            VehicleGeometryHelpers.Cabin endCabin = cabins[segmentIndex + 1];
            VehicleGeometryHelpers.Cabin nextCabin = cabins[Math.min(cabinCount - 1, segmentIndex + 2)];
            float z = VehicleGeometryHelpers.Cabin.readZ2(startCabin)
                + (VehicleGeometryHelpers.Cabin.readZ2(endCabin) - VehicleGeometryHelpers.Cabin.readZ2(startCabin)) * t;
            float beltHalfWidth = catmullRom(
                VehicleGeometryHelpers.Cabin.readBeltW(previousCabin),
                VehicleGeometryHelpers.Cabin.readBeltW(startCabin),
                VehicleGeometryHelpers.Cabin.readBeltW(endCabin),
                VehicleGeometryHelpers.Cabin.readBeltW(nextCabin),
                t
            );
            float beltY = catmullRom(
                VehicleGeometryHelpers.Cabin.readBeltY(previousCabin),
                VehicleGeometryHelpers.Cabin.readBeltY(startCabin),
                VehicleGeometryHelpers.Cabin.readBeltY(endCabin),
                VehicleGeometryHelpers.Cabin.readBeltY(nextCabin),
                t
            );
            float railHalfWidth = Math.min(
                beltHalfWidth,
                catmullRom(
                    VehicleGeometryHelpers.Cabin.readRailW(previousCabin),
                    VehicleGeometryHelpers.Cabin.readRailW(startCabin),
                    VehicleGeometryHelpers.Cabin.readRailW(endCabin),
                    VehicleGeometryHelpers.Cabin.readRailW(nextCabin),
                    t
                )
            );
            float railY = Math.min(
                beltY,
                catmullRom(
                    VehicleGeometryHelpers.Cabin.readRailY(previousCabin),
                    VehicleGeometryHelpers.Cabin.readRailY(startCabin),
                    VehicleGeometryHelpers.Cabin.readRailY(endCabin),
                    VehicleGeometryHelpers.Cabin.readRailY(nextCabin),
                    t
                )
            );
            float crownY = Math.min(
                railY,
                catmullRom(
                    VehicleGeometryHelpers.Cabin.readCrownY(previousCabin),
                    VehicleGeometryHelpers.Cabin.readCrownY(startCabin),
                    VehicleGeometryHelpers.Cabin.readCrownY(endCabin),
                    VehicleGeometryHelpers.Cabin.readCrownY(nextCabin),
                    t
                )
            );
            float sideBulge = 0.3F * Math.min(1.0F, (beltY - railY) / 3.0F);

            for (int sideRow = 0; sideRow <= 2; sideRow++) {
                float sideFraction = sideRow / 2.0F;
                positionsX[sampleIndex][sideRow] = beltHalfWidth
                    + (railHalfWidth - beltHalfWidth) * sideFraction
                    + sideBulge * (float)Math.sin(Math.PI * sideFraction);
                positionsY[sampleIndex][sideRow] = beltY + (railY - beltY) * sideFraction;
                positionsZ[sampleIndex][sideRow] = z;
            }

            for (int roofRow = 1; roofRow <= 6; roofRow++) {
                double roofAngle = roofRow / 6.0 * Math.PI / 2.0;
                positionsX[sampleIndex][2 + roofRow] = railHalfWidth * (float)Math.pow(Math.cos(roofAngle), 0.72);
                positionsY[sampleIndex][2 + roofRow] = railY + (crownY - railY) * (float)Math.pow(Math.sin(roofAngle), 0.9);
                positionsZ[sampleIndex][2 + roofRow] = z;
            }
        }

        float interiorY = VehicleGeometryHelpers.Cabin.readBeltY(cabins[cabinCount / 2]) + 8.0F;
        float midpointZ = (VehicleGeometryHelpers.Cabin.readZ2(cabins[0]) + VehicleGeometryHelpers.Cabin.readZ2(cabins[cabinCount - 1])) * 0.5F;
        float[][] normalsX = new float[sectionSegments + 1][9];
        float[][] normalsY = new float[sectionSegments + 1][9];
        float[][] normalsZ = new float[sectionSegments + 1][9];

        for (int sectionIndex = 0; sectionIndex <= sectionSegments; sectionIndex++) {
            for (int rowIndex = 0; rowIndex <= 8; rowIndex++) {
                int previousSection = Math.max(0, sectionIndex - 1);
                int nextSection = Math.min(sectionSegments, sectionIndex + 1);
                int previousRow = Math.max(0, rowIndex - 1);
                int nextRow = Math.min(8, rowIndex + 1);
                float longitudinalX = positionsX[nextSection][rowIndex] - positionsX[previousSection][rowIndex];
                float longitudinalY = positionsY[nextSection][rowIndex] - positionsY[previousSection][rowIndex];
                float longitudinalZ = positionsZ[nextSection][rowIndex] - positionsZ[previousSection][rowIndex];
                float transverseX = positionsX[sectionIndex][nextRow] - positionsX[sectionIndex][previousRow];
                float transverseY = positionsY[sectionIndex][nextRow] - positionsY[sectionIndex][previousRow];
                float transverseZ = positionsZ[sectionIndex][nextRow] - positionsZ[sectionIndex][previousRow];
                float crossX = longitudinalY * transverseZ - longitudinalZ * transverseY;
                float crossY = longitudinalZ * transverseX - longitudinalX * transverseZ;
                float crossZ = longitudinalX * transverseY - longitudinalY * transverseX;
                if (rowIndex == 8) {
                    crossX = 0.0F;
                }

                float normalLength = (float)Math.sqrt(crossX * crossX + crossY * crossY + crossZ * crossZ);
                if (normalLength < 1.0E-6F) {
                    crossX = 0.0F;
                    crossY = -1.0F;
                    crossZ = 0.0F;
                    normalLength = 1.0F;
                }

                if (crossX * positionsX[sectionIndex][rowIndex]
                        + crossY * (positionsY[sectionIndex][rowIndex] - interiorY)
                        + crossZ * (positionsZ[sectionIndex][rowIndex] - midpointZ)
                    < 0.0F) {
                    normalLength = -normalLength;
                }

                normalsX[sectionIndex][rowIndex] = crossX / normalLength;
                normalsY[sectionIndex][rowIndex] = crossY / normalLength;
                normalsZ[sectionIndex][rowIndex] = crossZ / normalLength;
            }
        }

        float windshieldSegments = Math.max(1, windshieldEndIndex * 5);
        float sideWindowSegments = Math.max(1, rearWindowStartIndex * 5);
        float rearWindowSegments = Math.max(1, (cabinCount - 1 - rearWindowStartIndex) * 5);
        float[] glassUvBounds = VehicleMaterialAtlas.GLASS_UV;
        CosmeticMesh.Layer previousLayer = mesh.currentLayer();

        for (int side : new int[]{1, -1}) {
            for (int faceSection = 0; faceSection < sectionSegments; faceSection++) {
                int windowRegion = faceSection / 5 < windshieldEndIndex ? 0 : (faceSection / 5 >= rearWindowStartIndex ? 2 : 1);
                float faceMidpointZ = (positionsZ[faceSection][0] + positionsZ[faceSection + 1][0]) * 0.5F;

                for (int faceRow = 0; faceRow < 8; faceRow++) {
                    boolean glass = false;
                    int roofRowIndex = faceRow - 2;
                    float v1;
                    int argb;
                    float[] uvBounds;
                    float u0;
                    float u1;
                    float v0;
                    if (faceRow >= 2 || windowRegion == 2 || windowRegion == 1 && Math.abs(faceMidpointZ - pillarZ) <= pillarHalfWidth) {
                        if (roofRowIndex >= 1 && (windowRegion == 0 || windowRegion == 2 && rearGlass)) {
                            glass = true;
                            float roofFraction0 = (roofRowIndex - 1) / 5.0F;
                            float roofFraction1 = roofRowIndex / 5.0F;
                            float windshieldU0 = 0.5F + side * 0.5F * (1.0F - roofFraction0);
                            float windshieldU1 = 0.5F + side * 0.5F * (1.0F - roofFraction1);
                            float windshieldV0 = windowRegion == 0
                                ? 1.0F - faceSection / windshieldSegments
                                : (faceSection - rearWindowStartIndex * 5) / rearWindowSegments;
                            float windshieldV1 = windowRegion == 0
                                ? 1.0F - (faceSection + 1) / windshieldSegments
                                : (faceSection + 1 - rearWindowStartIndex * 5) / rearWindowSegments;
                            emitCanopyQuad(
                                mesh,
                                true,
                                glassUvBounds,
                                -1,
                                side,
                                positionsX,
                                positionsY,
                                positionsZ,
                                normalsX,
                                normalsY,
                                normalsZ,
                                faceSection,
                                faceRow,
                                windshieldU0,
                                windshieldU1,
                                windshieldU1,
                                windshieldU0,
                                windshieldV0,
                                windshieldV0,
                                windshieldV1,
                                windshieldV1
                            );
                            continue;
                        }

                        if (faceRow < 2) {
                            uvBounds = VehicleMaterialAtlas.PAINT_UV;
                            argb = windowRegion == 2 ? count361 : -15263200;
                            u1 = 0.5F;
                            u0 = 0.5F;
                            v1 = 0.42F;
                            v0 = 0.42F;
                        } else if (roofRowIndex == 0) {
                            uvBounds = VehicleMaterialAtlas.PAINT_UV;
                            argb = count361;
                            u1 = 0.5F;
                            u0 = 0.5F;
                            v1 = 0.3F;
                            v0 = 0.3F;
                        } else {
                            uvBounds = roofUvBounds;
                            argb = roofArgb;
                            u0 = (float)faceSection / sectionSegments;
                            u1 = (float)(faceSection + 1) / sectionSegments;
                            v0 = 0.42F * (1.0F - (roofRowIndex - 1) / 5.0F);
                            v1 = 0.42F * (1.0F - roofRowIndex / 5.0F);
                        }
                    } else {
                        glass = true;
                        uvBounds = glassUvBounds;
                        argb = -1;
                        u0 = faceSection / sideWindowSegments;
                        u1 = (faceSection + 1) / sideWindowSegments;
                        v0 = 1.0F - faceRow / 2.0F;
                        v1 = 1.0F - (faceRow + 1) / 2.0F;
                    }

                    emitCanopyQuad(
                        mesh,
                        glass,
                        uvBounds,
                        argb,
                        side,
                        positionsX,
                        positionsY,
                        positionsZ,
                        normalsX,
                        normalsY,
                        normalsZ,
                        faceSection,
                        faceRow,
                        u0,
                        u0,
                        u1,
                        u1,
                        v0,
                        v1,
                        v1,
                        v0
                    );
                }
            }
        }

        mesh.layer(previousLayer);
        if (capRear) {
            float capZ = positionsZ[sectionSegments][0];
            float capY = positionsY[sectionSegments][0];

            for (int capSide : new int[]{1, -1}) {
                for (int capRow = 0; capRow < 8; capRow++) {
                    tri(
                        mesh,
                        0.0F,
                        capY,
                        capZ,
                        0.0F,
                        0.0F,
                        1.0F,
                        -16382198,
                        capSide * positionsX[sectionSegments][capRow],
                        positionsY[sectionSegments][capRow],
                        capZ,
                        0.0F,
                        0.0F,
                        1.0F,
                        -16382198,
                        capSide * positionsX[sectionSegments][capRow + 1],
                        positionsY[sectionSegments][capRow + 1],
                        capZ,
                        0.0F,
                        0.0F,
                        1.0F,
                        -16382198
                    );
                }
            }
        }
    }

    private static void emitCanopyQuad(
        CosmeticMesh mesh,
        boolean glass,
        float[] uvBounds,
        int argb,
        int side,
        float[][] positionsX,
        float[][] positionsY,
        float[][] positionsZ,
        float[][] normalsX,
        float[][] normalsY,
        float[][] normalsZ,
        int sectionIndex,
        int rowIndex,
        float u0,
        float u1,
        float u2,
        float u3,
        float v0,
        float v1,
        float v2,
        float v3
    ) {
        mesh.layer(CosmeticMesh.Layer.SOLID);
        float uExtent = uvBounds[2] - uvBounds[0];
        float vExtent = uvBounds[3] - uvBounds[1];
        int[][] corners = new int[][]{{sectionIndex, rowIndex}, {sectionIndex, rowIndex + 1}, {sectionIndex + 1, rowIndex + 1}, {sectionIndex + 1, rowIndex}};
        float[] uFractions = new float[]{u0, u1, u2, u3};
        float[] vFractions = new float[]{v0, v1, v2, v3};

        for (int[] triangle : new int[][]{{0, 1, 2}, {0, 2, 3}}) {
            int index0 = triangle[0];
            int index1 = triangle[1];
            int index2 = triangle[2];
            triUV(
                mesh,
                side * positionsX[corners[index0][0]][corners[index0][1]],
                positionsY[corners[index0][0]][corners[index0][1]],
                positionsZ[corners[index0][0]][corners[index0][1]],
                side * normalsX[corners[index0][0]][corners[index0][1]],
                normalsY[corners[index0][0]][corners[index0][1]],
                normalsZ[corners[index0][0]][corners[index0][1]],
                uvBounds[0] + uExtent * uFractions[index0],
                uvBounds[1] + vExtent * vFractions[index0],
                argb,
                side * positionsX[corners[index1][0]][corners[index1][1]],
                positionsY[corners[index1][0]][corners[index1][1]],
                positionsZ[corners[index1][0]][corners[index1][1]],
                side * normalsX[corners[index1][0]][corners[index1][1]],
                normalsY[corners[index1][0]][corners[index1][1]],
                normalsZ[corners[index1][0]][corners[index1][1]],
                uvBounds[0] + uExtent * uFractions[index1],
                uvBounds[1] + vExtent * vFractions[index1],
                argb,
                side * positionsX[corners[index2][0]][corners[index2][1]],
                positionsY[corners[index2][0]][corners[index2][1]],
                positionsZ[corners[index2][0]][corners[index2][1]],
                side * normalsX[corners[index2][0]][corners[index2][1]],
                normalsY[corners[index2][0]][corners[index2][1]],
                normalsZ[corners[index2][0]][corners[index2][1]],
                uvBounds[0] + uExtent * uFractions[index2],
                uvBounds[1] + vExtent * vFractions[index2],
                argb
            );
        }
    }

    public static void fenderBlade(
        CosmeticMesh mesh, float[][] profile, float thickness, float centerY, float centerZ, int centerArgb, int edgeArgb, int undersideArgb
    ) {
        byte longitudinalSubdivisions = 4;
        byte transverseSubdivisions = 4;
        int sampleCount = (profile.length - 1) * longitudinalSubdivisions + 1;
        float[] positionsZ = new float[sampleCount];
        float[] halfWidths = new float[sampleCount];
        float[] positionsY = new float[sampleCount];
        float paintU = (VehicleMaterialAtlas.PAINT_UV[0] + VehicleMaterialAtlas.PAINT_UV[2]) * 0.5F;
        float paintV = VehicleMaterialAtlas.PAINT_UV[1] + (VehicleMaterialAtlas.PAINT_UV[3] - VehicleMaterialAtlas.PAINT_UV[1]) * 0.42F;
        float[] paintUvBounds = new float[]{paintU, paintV, paintU, paintV};

        for (int segmentIndex = 0; segmentIndex < profile.length - 1; segmentIndex++) {
            float[] previousPoint = profile[Math.max(0, segmentIndex - 1)];
            float[] startPoint = profile[segmentIndex];
            float[] endPoint = profile[segmentIndex + 1];
            float[] nextPoint = profile[Math.min(profile.length - 1, segmentIndex + 2)];

            for (int sampleIndex = 0;
                sampleIndex < (segmentIndex == profile.length - 2 ? longitudinalSubdivisions + 1 : longitudinalSubdivisions);
                sampleIndex++
            ) {
                float t = (float)sampleIndex / longitudinalSubdivisions;
                int outputIndex = segmentIndex * longitudinalSubdivisions + sampleIndex;
                positionsZ[outputIndex] = catmullRom(previousPoint[0], startPoint[0], endPoint[0], nextPoint[0], t);
                halfWidths[outputIndex] = Math.max(0.05F, catmullRom(previousPoint[1], startPoint[1], endPoint[1], nextPoint[1], t));
                positionsY[outputIndex] = catmullRom(previousPoint[2], startPoint[2], endPoint[2], nextPoint[2], t);
            }
        }

        for (int sectionIndex = 0; sectionIndex < sampleCount - 1; sectionIndex++) {
            float[] inward0 = directionToCenterYZ(positionsY[sectionIndex], positionsZ[sectionIndex], centerY, centerZ);
            float[] inward1 = directionToCenterYZ(positionsY[sectionIndex + 1], positionsZ[sectionIndex + 1], centerY, centerZ);

            for (int side : new int[]{1, -1}) {
                for (int rowIndex = 0; rowIndex < transverseSubdivisions; rowIndex++) {
                    float widthFraction0 = (float)rowIndex / transverseSubdivisions;
                    float widthFraction1 = (float)(rowIndex + 1) / transverseSubdivisions;
                    float curve00 = halfWidths[sectionIndex] * 0.33F * widthFraction0 * widthFraction0;
                    float curve01 = halfWidths[sectionIndex] * 0.33F * widthFraction1 * widthFraction1;
                    float curve10 = halfWidths[sectionIndex + 1] * 0.33F * widthFraction0 * widthFraction0;
                    float curve11 = halfWidths[sectionIndex + 1] * 0.33F * widthFraction1 * widthFraction1;
                    float x00 = side * halfWidths[sectionIndex] * widthFraction0;
                    float x01 = side * halfWidths[sectionIndex] * widthFraction1;
                    float x10 = side * halfWidths[sectionIndex + 1] * widthFraction0;
                    float x11 = side * halfWidths[sectionIndex + 1] * widthFraction1;
                    float y00 = positionsY[sectionIndex] + inward0[0] * curve00;
                    float z00 = positionsZ[sectionIndex] + inward0[1] * curve00;
                    float y01 = positionsY[sectionIndex] + inward0[0] * curve01;
                    float z01 = positionsZ[sectionIndex] + inward0[1] * curve01;
                    float y11 = positionsY[sectionIndex + 1] + inward1[0] * curve11;
                    float z11 = positionsZ[sectionIndex + 1] + inward1[1] * curve11;
                    float y10 = positionsY[sectionIndex + 1] + inward1[0] * curve10;
                    float z10 = positionsZ[sectionIndex + 1] + inward1[1] * curve10;
                    int color0 = CosmeticMesh.mix(centerArgb, edgeArgb, widthFraction0);
                    int color1 = CosmeticMesh.mix(centerArgb, edgeArgb, widthFraction1);
                    quadUV(
                        mesh,
                        x00,
                        y00,
                        z00,
                        x01,
                        y01,
                        z01,
                        x11,
                        y11,
                        z11,
                        x10,
                        y10,
                        z10,
                        side * (widthFraction0 + widthFraction1) * 0.35F,
                        -(inward0[0] + inward1[0]),
                        -(inward0[1] + inward1[1]),
                        paintUvBounds,
                        color0,
                        color1,
                        color1,
                        color0
                    );
                    float thickness0 = thickness * (1.0F - widthFraction0 * widthFraction0);
                    float thickness1 = thickness * (1.0F - widthFraction1 * widthFraction1);
                    quadUV(
                        mesh,
                        x00,
                        y00 + inward0[0] * thickness0,
                        z00 + inward0[1] * thickness0,
                        x01,
                        y01 + inward0[0] * thickness1,
                        z01 + inward0[1] * thickness1,
                        x11,
                        y11 + inward1[0] * thickness1,
                        z11 + inward1[1] * thickness1,
                        x10,
                        y10 + inward1[0] * thickness0,
                        z10 + inward1[1] * thickness0,
                        0.0F,
                        inward0[0] + inward1[0],
                        inward0[1] + inward1[1],
                        paintUvBounds,
                        undersideArgb,
                        undersideArgb,
                        undersideArgb,
                        undersideArgb
                    );
                }
            }
        }
    }

    private static float[] directionToCenterYZ(float y, float z, float centerY, float centerZ) {
        float deltaY = centerY - y;
        float deltaZ = centerZ - z;
        float distance = (float)Math.sqrt(deltaY * deltaY + deltaZ * deltaZ);
        return distance < 1.0E-5F ? new float[]{1.0F, 0.0F} : new float[]{deltaY / distance, deltaZ / distance};
    }

    private static void shapeWheelArch(
        float sectionZ, float axleZ, float wheelRadius, float archRadius, float flare, boolean squaredArch, float[] halfWidths, float[] heights
    ) {
        float axleDistance = Math.abs(sectionZ - axleZ);
        if (!(axleDistance >= archRadius + 2.2F)) {
            float flareFraction = Math.max(0.0F, 1.0F - axleDistance / (archRadius + 2.2F));
            float flareOffset = flare * flareFraction * flareFraction * (3.0F - 2.0F * flareFraction);

            for (int rowIndex = 2; rowIndex < halfWidths.length - 1; rowIndex++) {
                halfWidths[rowIndex] += flareOffset * (rowIndex != 2 && rowIndex != 3 ? 0.45F : 1.0F);
            }

            if (axleDistance < archRadius) {
                float distanceFraction = axleDistance / archRadius;
                float archHeight = squaredArch
                    ? (float)Math.pow(Math.max(0.0, 1.0 - Math.pow(distanceFraction, 3.2)), 0.45) * archRadius
                    : (float)Math.sqrt(Math.max(0.0F, 1.0F - distanceFraction * distanceFraction)) * archRadius;
                float archTopY = -wheelRadius - archHeight * 0.94F;
                if (heights[1] > archTopY) {
                    heights[1] = archTopY;
                    halfWidths[1] = Math.max(halfWidths[1], halfWidths[2] - 0.35F);
                }

                if (heights[2] > archTopY - 0.6F) {
                    heights[2] = archTopY - 0.6F;
                }
            }
        }
    }

    public static void loftSmoothSymmetric(CosmeticMesh mesh, VehicleGeometryHelpers.Section[] sections, boolean capFront, boolean capRear, float creaseCosine) {
        loftSmoothSymmetric(mesh, sections, capFront, capRear, creaseCosine, VehicleMaterialAtlas.PAINT_UV);
    }

    public static void loftSmoothSymmetric(
        CosmeticMesh mesh, VehicleGeometryHelpers.Section[] sections, boolean capFront, boolean capRear, float creaseCosine, float[] uvBounds
    ) {
        int sectionCount = sections.length;
        int profileRows = VehicleGeometryHelpers.Section.readHw(sections[0]).length;
        float sumY = 0.0F;
        float sumZ = 0.0F;

        for (VehicleGeometryHelpers.Section section : sections) {
            sumZ += VehicleGeometryHelpers.Section.readZ(section);

            for (float y : VehicleGeometryHelpers.Section.readY(section)) {
                sumY += y;
            }
        }

        float centerZ = sumZ / sectionCount;
        float centerY = sumY / (sectionCount * profileRows);

        for (int side : new int[]{1, -1}) {
            int sectionSegments = sectionCount - 1;
            int profileSegments = profileRows - 1;
            float[][][] faceNormals = new float[sectionSegments][profileSegments][3];
            float orientationScore = 0.0F;

            for (int normalSectionIndex = 0; normalSectionIndex < sectionSegments; normalSectionIndex++) {
                VehicleGeometryHelpers.Section normalSection0 = sections[normalSectionIndex];
                VehicleGeometryHelpers.Section normalSection1 = sections[normalSectionIndex + 1];

                for (int normalRowIndex = 0; normalRowIndex < profileSegments; normalRowIndex++) {
                    float x00 = side * VehicleGeometryHelpers.Section.readHw(normalSection0)[normalRowIndex];
                    float y00 = VehicleGeometryHelpers.Section.readY(normalSection0)[normalRowIndex];
                    float z00 = normalSection0.zAt(normalRowIndex);
                    float x01 = side * VehicleGeometryHelpers.Section.readHw(normalSection0)[normalRowIndex + 1];
                    float y01 = VehicleGeometryHelpers.Section.readY(normalSection0)[normalRowIndex + 1];
                    float z01 = normalSection0.zAt(normalRowIndex + 1);
                    float x10 = side * VehicleGeometryHelpers.Section.readHw(normalSection1)[normalRowIndex];
                    float y10 = VehicleGeometryHelpers.Section.readY(normalSection1)[normalRowIndex];
                    float z10 = normalSection1.zAt(normalRowIndex);
                    float x11 = side * VehicleGeometryHelpers.Section.readHw(normalSection1)[normalRowIndex + 1];
                    float y11 = VehicleGeometryHelpers.Section.readY(normalSection1)[normalRowIndex + 1];
                    float z11 = normalSection1.zAt(normalRowIndex + 1);
                    float diagonal0X = x11 - x00;
                    float diagonal0Y = y11 - y00;
                    float diagonal0Z = z11 - z00;
                    float diagonal1X = x01 - x10;
                    float diagonal1Y = y01 - y10;
                    float diagonal1Z = z01 - z10;
                    float crossX = diagonal0Y * diagonal1Z - diagonal0Z * diagonal1Y;
                    float crossY = diagonal0Z * diagonal1X - diagonal0X * diagonal1Z;
                    float crossZ = diagonal0X * diagonal1Y - diagonal0Y * diagonal1X;
                    float normalLength = (float)Math.sqrt(crossX * crossX + crossY * crossY + crossZ * crossZ);
                    if (!(normalLength < 1.0E-7F)) {
                        float faceCenterX = (x00 + x01 + x10 + x11) * 0.25F;
                        float faceOffsetY = (y00 + y01 + y10 + y11) * 0.25F - centerY;
                        float faceOffsetZ = (z00 + z01 + z10 + z11) * 0.25F - centerZ;
                        float outwardX = Math.abs(faceCenterX) > 0.05F ? faceCenterX : 0.0F;
                        orientationScore += crossX * outwardX + crossY * faceOffsetY + crossZ * (faceOffsetZ * 0.18F) < 0.0F ? -normalLength : normalLength;
                        faceNormals[normalSectionIndex][normalRowIndex][0] = crossX / normalLength;
                        faceNormals[normalSectionIndex][normalRowIndex][1] = crossY / normalLength;
                        faceNormals[normalSectionIndex][normalRowIndex][2] = crossZ / normalLength;
                    }
                }
            }

            if (orientationScore < 0.0F) {
                for (float[][] normalStrip : faceNormals) {
                    for (float[] normal : normalStrip) {
                        normal[0] = -normal[0];
                        normal[1] = -normal[1];
                        normal[2] = -normal[2];
                    }
                }
            }

            for (int sectionIndex = 0; sectionIndex < sectionSegments; sectionIndex++) {
                VehicleGeometryHelpers.Section section0 = sections[sectionIndex];
                VehicleGeometryHelpers.Section section1 = sections[sectionIndex + 1];
                float u0 = uvBounds[0] + (uvBounds[2] - uvBounds[0]) * ((float)sectionIndex / sectionSegments);
                float u1 = uvBounds[0] + (uvBounds[2] - uvBounds[0]) * ((float)(sectionIndex + 1) / sectionSegments);

                for (int rowIndex = 0; rowIndex < profileSegments; rowIndex++) {
                    float[] faceNormal = faceNormals[sectionIndex][rowIndex];
                    if (faceNormal[0] != 0.0F || faceNormal[1] != 0.0F || faceNormal[2] != 0.0F) {
                        float[] normal00 = averageVertexNormal(faceNormals, sectionIndex, rowIndex, sectionIndex, rowIndex, faceNormal, creaseCosine);
                        float[] normal10 = averageVertexNormal(faceNormals, sectionIndex + 1, rowIndex, sectionIndex, rowIndex, faceNormal, creaseCosine);
                        float[] normal11 = averageVertexNormal(faceNormals, sectionIndex + 1, rowIndex + 1, sectionIndex, rowIndex, faceNormal, creaseCosine);
                        float[] normal01 = averageVertexNormal(faceNormals, sectionIndex, rowIndex + 1, sectionIndex, rowIndex, faceNormal, creaseCosine);
                        float v0 = uvBounds[3] - (uvBounds[3] - uvBounds[1]) * ((float)rowIndex / profileSegments);
                        float v1 = uvBounds[3] - (uvBounds[3] - uvBounds[1]) * ((float)(rowIndex + 1) / profileSegments);
                        float vertex00X = side * VehicleGeometryHelpers.Section.readHw(section0)[rowIndex];
                        float vertex00Y = VehicleGeometryHelpers.Section.readY(section0)[rowIndex];
                        float vertex00Z = section0.zAt(rowIndex);
                        float vertex01X = side * VehicleGeometryHelpers.Section.readHw(section0)[rowIndex + 1];
                        float vertex01Y = VehicleGeometryHelpers.Section.readY(section0)[rowIndex + 1];
                        float vertex01Z = section0.zAt(rowIndex + 1);
                        float vertex10X = side * VehicleGeometryHelpers.Section.readHw(section1)[rowIndex];
                        float vertex10Y = VehicleGeometryHelpers.Section.readY(section1)[rowIndex];
                        float vertex10Z = section1.zAt(rowIndex);
                        float vertex11X = side * VehicleGeometryHelpers.Section.readHw(section1)[rowIndex + 1];
                        float vertex11Y = VehicleGeometryHelpers.Section.readY(section1)[rowIndex + 1];
                        float vertex11Z = section1.zAt(rowIndex + 1);
                        triUV(
                            mesh,
                            vertex00X,
                            vertex00Y,
                            vertex00Z,
                            normal00[0],
                            normal00[1],
                            normal00[2],
                            u0,
                            v0,
                            VehicleGeometryHelpers.Section.readCol(section0)[rowIndex],
                            vertex10X,
                            vertex10Y,
                            vertex10Z,
                            normal10[0],
                            normal10[1],
                            normal10[2],
                            u1,
                            v0,
                            VehicleGeometryHelpers.Section.readCol(section1)[rowIndex],
                            vertex11X,
                            vertex11Y,
                            vertex11Z,
                            normal11[0],
                            normal11[1],
                            normal11[2],
                            u1,
                            v1,
                            VehicleGeometryHelpers.Section.readCol(section1)[rowIndex + 1]
                        );
                        triUV(
                            mesh,
                            vertex00X,
                            vertex00Y,
                            vertex00Z,
                            normal00[0],
                            normal00[1],
                            normal00[2],
                            u0,
                            v0,
                            VehicleGeometryHelpers.Section.readCol(section0)[rowIndex],
                            vertex11X,
                            vertex11Y,
                            vertex11Z,
                            normal11[0],
                            normal11[1],
                            normal11[2],
                            u1,
                            v1,
                            VehicleGeometryHelpers.Section.readCol(section1)[rowIndex + 1],
                            vertex01X,
                            vertex01Y,
                            vertex01Z,
                            normal01[0],
                            normal01[1],
                            normal01[2],
                            u0,
                            v1,
                            VehicleGeometryHelpers.Section.readCol(section0)[rowIndex + 1]
                        );
                    }
                }
            }
        }

        if (capFront) {
            capSection(mesh, sections[0], -1.0F, uvBounds);
        }

        if (capRear) {
            capSection(mesh, sections[sectionCount - 1], 1.0F, uvBounds);
        }
    }

    private static float[] averageVertexNormal(
        float[][][] faceNormals, int vertexSection, int vertexRow, int faceSection, int faceRow, float[] faceNormal, float creaseCosine
    ) {
        float sumX = 0.0F;
        float sumY = 0.0F;
        float sumZ = 0.0F;

        for (int sectionOffset = -1; sectionOffset <= 0; sectionOffset++) {
            int sectionIndex = vertexSection + sectionOffset;
            if (sectionIndex >= 0 && sectionIndex < faceNormals.length) {
                for (int rowOffset = -1; rowOffset <= 0; rowOffset++) {
                    int rowIndex = vertexRow + rowOffset;
                    if (rowIndex >= 0 && rowIndex < faceNormals[0].length) {
                        float[] neighborNormal = faceNormals[sectionIndex][rowIndex];
                        if (neighborNormal[0] != 0.0F || neighborNormal[1] != 0.0F || neighborNormal[2] != 0.0F) {
                            float cosine = neighborNormal[0] * faceNormal[0] + neighborNormal[1] * faceNormal[1] + neighborNormal[2] * faceNormal[2];
                            if (sectionIndex == faceSection && rowIndex == faceRow || cosine >= creaseCosine) {
                                sumX += neighborNormal[0];
                                sumY += neighborNormal[1];
                                sumZ += neighborNormal[2];
                            }
                        }
                    }
                }
            }
        }

        float normalLength = (float)Math.sqrt(sumX * sumX + sumY * sumY + sumZ * sumZ);
        return normalLength > 1.0E-6F ? new float[]{sumX / normalLength, sumY / normalLength, sumZ / normalLength} : faceNormal;
    }

    private static void capSection(CosmeticMesh mesh, VehicleGeometryHelpers.Section section, float normalZ, float[] uvBounds) {
        int profileRows = VehicleGeometryHelpers.Section.readHw(section).length;
        float sumY = 0.0F;

        for (float y : VehicleGeometryHelpers.Section.readY(section)) {
            sumY += y;
        }

        float centerY = sumY / profileRows;
        int centerArgb = VehicleGeometryHelpers.Section.readCol(section)[profileRows / 2];
        float centerU = (uvBounds[0] + uvBounds[2]) * 0.5F;
        float centerV = (uvBounds[1] + uvBounds[3]) * 0.5F;

        for (int rowIndex = 0; rowIndex < profileRows - 1; rowIndex++) {
            float v0 = uvBounds[3] - (uvBounds[3] - uvBounds[1]) * ((float)rowIndex / (profileRows - 1));
            float v1 = uvBounds[3] - (uvBounds[3] - uvBounds[1]) * ((float)(rowIndex + 1) / (profileRows - 1));

            for (int side : new int[]{1, -1}) {
                float x0 = side * VehicleGeometryHelpers.Section.readHw(section)[rowIndex];
                float y0 = VehicleGeometryHelpers.Section.readY(section)[rowIndex];
                float z0 = section.zAt(rowIndex);
                float x1 = side * VehicleGeometryHelpers.Section.readHw(section)[rowIndex + 1];
                float y1 = VehicleGeometryHelpers.Section.readY(section)[rowIndex + 1];
                float z1 = section.zAt(rowIndex + 1);
                if (!(Math.abs(x0) < 1.0E-4F) || !(Math.abs(x1) < 1.0E-4F)) {
                    triUV(
                        mesh,
                        0.0F,
                        centerY,
                        VehicleGeometryHelpers.Section.readZ(section),
                        0.0F,
                        0.0F,
                        normalZ,
                        centerU,
                        centerV,
                        centerArgb,
                        x0,
                        y0,
                        z0,
                        0.0F,
                        0.0F,
                        normalZ,
                        uvBounds[0],
                        v0,
                        VehicleGeometryHelpers.Section.readCol(section)[rowIndex],
                        x1,
                        y1,
                        z1,
                        0.0F,
                        0.0F,
                        normalZ,
                        uvBounds[2],
                        v1,
                        VehicleGeometryHelpers.Section.readCol(section)[rowIndex + 1]
                    );
                }
            }
        }
    }

    public static void tube(
        CosmeticMesh mesh,
        float startX,
        float startY,
        float startZ,
        float endX,
        float endY,
        float endZ,
        float startRadius,
        float endRadius,
        int segments,
        int argb,
        boolean capEnds
    ) {
        float[] uvBounds = argb == -13354426
            ? VehicleMaterialAtlas.CARBON_UV
            : (argb != -9734518 && argb != -6905160 ? VehicleMaterialAtlas.PAINT_UV : VehicleMaterialAtlas.METAL_UV);
        Vector3f axis = new Vector3f(endX - startX, endY - startY, endZ - startZ);
        float axisLength = axis.length();
        if (!(axisLength < 1.0E-5F)) {
            axis.div(axisLength);
            Vector3f referenceAxis = Math.abs(axis.y) < 0.9F ? new Vector3f(0.0F, 1.0F, 0.0F) : new Vector3f(1.0F, 0.0F, 0.0F);
            Vector3f radialAxis0 = new Vector3f(axis).cross(referenceAxis).normalize();
            Vector3f radialAxis1 = new Vector3f(radialAxis0).cross(axis).normalize();
            int lightArgb = CosmeticMesh.multiplyRgb(argb, 1.24F);
            int darkArgb = CosmeticMesh.multiplyRgb(argb, 0.76F);
            float[] cosines = new float[segments];
            float[] sines = new float[segments];

            for (int angleIndex = 0; angleIndex < segments; angleIndex++) {
                double angle = angleIndex * Math.PI * 2.0 / segments;
                cosines[angleIndex] = (float)Math.cos(angle);
                sines[angleIndex] = (float)Math.sin(angle);
            }

            float centerU = (uvBounds[0] + uvBounds[2]) * 0.5F;
            float centerV = (uvBounds[1] + uvBounds[3]) * 0.5F;

            for (int segmentIndex = 0; segmentIndex < segments; segmentIndex++) {
                int nextIndex = (segmentIndex + 1) % segments;
                float radial0X = radialAxis0.x * cosines[segmentIndex] + radialAxis1.x * sines[segmentIndex];
                float radial0Y = radialAxis0.y * cosines[segmentIndex] + radialAxis1.y * sines[segmentIndex];
                float radial0Z = radialAxis0.z * cosines[segmentIndex] + radialAxis1.z * sines[segmentIndex];
                float radial1X = radialAxis0.x * cosines[nextIndex] + radialAxis1.x * sines[nextIndex];
                float radial1Y = radialAxis0.y * cosines[nextIndex] + radialAxis1.y * sines[nextIndex];
                float radial1Z = radialAxis0.z * cosines[nextIndex] + radialAxis1.z * sines[nextIndex];
                int color0 = CosmeticMesh.mix(darkArgb, lightArgb, 0.5F - radial0Y * 0.5F);
                int color1 = CosmeticMesh.mix(darkArgb, lightArgb, 0.5F - radial1Y * 0.5F);
                float start0X = startX + radial0X * startRadius;
                float start0Y = startY + radial0Y * startRadius;
                float start0Z = startZ + radial0Z * startRadius;
                float start1X = startX + radial1X * startRadius;
                float start1Y = startY + radial1Y * startRadius;
                float start1Z = startZ + radial1Z * startRadius;
                float end0X = endX + radial0X * endRadius;
                float end0Y = endY + radial0Y * endRadius;
                float end0Z = endZ + radial0Z * endRadius;
                float end1X = endX + radial1X * endRadius;
                float end1Y = endY + radial1Y * endRadius;
                float end1Z = endZ + radial1Z * endRadius;
                triUV(
                    mesh,
                    start0X,
                    start0Y,
                    start0Z,
                    radial0X,
                    radial0Y,
                    radial0Z,
                    uvBounds[0],
                    uvBounds[1],
                    color0,
                    end0X,
                    end0Y,
                    end0Z,
                    radial0X,
                    radial0Y,
                    radial0Z,
                    uvBounds[2],
                    uvBounds[1],
                    color0,
                    end1X,
                    end1Y,
                    end1Z,
                    radial1X,
                    radial1Y,
                    radial1Z,
                    uvBounds[2],
                    uvBounds[3],
                    color1
                );
                triUV(
                    mesh,
                    start0X,
                    start0Y,
                    start0Z,
                    radial0X,
                    radial0Y,
                    radial0Z,
                    uvBounds[0],
                    uvBounds[1],
                    color0,
                    end1X,
                    end1Y,
                    end1Z,
                    radial1X,
                    radial1Y,
                    radial1Z,
                    uvBounds[2],
                    uvBounds[3],
                    color1,
                    start1X,
                    start1Y,
                    start1Z,
                    radial1X,
                    radial1Y,
                    radial1Z,
                    uvBounds[0],
                    uvBounds[3],
                    color1
                );
                if (capEnds) {
                    triUV(
                        mesh,
                        startX,
                        startY,
                        startZ,
                        -axis.x,
                        -axis.y,
                        -axis.z,
                        centerU,
                        centerV,
                        argb,
                        start1X,
                        start1Y,
                        start1Z,
                        -axis.x,
                        -axis.y,
                        -axis.z,
                        uvBounds[0],
                        uvBounds[1],
                        color1,
                        start0X,
                        start0Y,
                        start0Z,
                        -axis.x,
                        -axis.y,
                        -axis.z,
                        uvBounds[2],
                        uvBounds[1],
                        color0
                    );
                    triUV(
                        mesh,
                        endX,
                        endY,
                        endZ,
                        axis.x,
                        axis.y,
                        axis.z,
                        centerU,
                        centerV,
                        argb,
                        end0X,
                        end0Y,
                        end0Z,
                        axis.x,
                        axis.y,
                        axis.z,
                        uvBounds[0],
                        uvBounds[1],
                        color0,
                        end1X,
                        end1Y,
                        end1Z,
                        axis.x,
                        axis.y,
                        axis.z,
                        uvBounds[2],
                        uvBounds[1],
                        color1
                    );
                }
            }
        }
    }

    public static void hollowExhaustZ(CosmeticMesh mesh, float x, float y, float startZ, float endZ, float radius, int segments) {
        tube(mesh, x, y, startZ, x, y, endZ, radius, radius, segments, -9734518, false);
        float innerRadius = radius * 0.72F;
        float normalZ = endZ >= startZ ? 1.0F : -1.0F;

        for (int segmentIndex = 0; segmentIndex < segments; segmentIndex++) {
            double angle0 = segmentIndex * Math.PI * 2.0 / segments;
            double angle1 = (segmentIndex + 1) * Math.PI * 2.0 / segments;
            float cos0 = (float)Math.cos(angle0);
            float sin0 = (float)Math.sin(angle0);
            float cos1 = (float)Math.cos(angle1);
            float sin1 = (float)Math.sin(angle1);
            quadUV(
                mesh,
                x + cos0 * innerRadius,
                y + sin0 * innerRadius,
                endZ,
                x + cos0 * radius,
                y + sin0 * radius,
                endZ,
                x + cos1 * radius,
                y + sin1 * radius,
                endZ,
                x + cos1 * innerRadius,
                y + sin1 * innerRadius,
                endZ,
                0.0F,
                0.0F,
                normalZ,
                VehicleMaterialAtlas.METAL_UV,
                -6905160,
                -6905160,
                -6905160,
                -6905160
            );
            tri(
                mesh,
                x,
                y,
                endZ - normalZ * 0.3F,
                0.0F,
                0.0F,
                normalZ,
                -16382198,
                x + cos0 * innerRadius,
                y + sin0 * innerRadius,
                endZ - normalZ * 0.3F,
                0.0F,
                0.0F,
                normalZ,
                -16382198,
                x + cos1 * innerRadius,
                y + sin1 * innerRadius,
                endZ - normalZ * 0.3F,
                0.0F,
                0.0F,
                normalZ,
                -16382198
            );
        }
    }

    public static CosmeticMesh carWheel(float radius, float width, VehicleGeometryHelpers.WheelStyle style, int caliperArgb, int side) {
        CosmeticMesh mesh = newVehicleMesh();
        byte segments = 28;
        float halfWidth = width * 0.5F;
        float rimRadius = radius * 0.71F;
        float spokeOuterRadius = radius * 0.755F;
        float shoulderRadius = radius * 0.885F;
        float treadHalfWidth = halfWidth * 0.72F;
        float treadShoulderRadius = radius * 0.962F;
        float hubX = side * halfWidth * 0.3F;
        float backCapX = -side * halfWidth * 0.8F;
        float[] profileX = new float[]{
            -side * halfWidth * 0.86F,
            -side * halfWidth,
            -side * halfWidth * 0.95F,
            -side * treadHalfWidth,
            side * treadHalfWidth,
            side * halfWidth * 0.95F,
            side * halfWidth,
            side * halfWidth * 0.91F,
            side * halfWidth * 0.83F,
            hubX
        };
        float[] profileRadii = new float[]{
            rimRadius,
            shoulderRadius,
            treadShoulderRadius,
            radius,
            radius,
            treadShoulderRadius,
            shoulderRadius,
            spokeOuterRadius,
            rimRadius * 0.94F,
            rimRadius * 0.24F
        };
        int rimArgb = style == VehicleGeometryHelpers.WheelStyle.AMG_CROSS ? -6905160 : -10853000;
        int[] profileColors = new int[]{-14539218, -14539218, -15197408, -15197408, -15197408, -15197408, -14539218, rimArgb, -14407373, count363};

        for (int segmentIndex = 0; segmentIndex < segments; segmentIndex++) {
            double angle0 = segmentIndex * Math.PI * 2.0 / segments;
            double angle1 = (segmentIndex + 1) * Math.PI * 2.0 / segments;
            float cos0 = (float)Math.cos(angle0);
            float sin0 = (float)Math.sin(angle0);
            float cos1 = (float)Math.cos(angle1);
            float sin1 = (float)Math.sin(angle1);
            float treadV0 = VehicleMaterialAtlas.TIRE_UV[1] + (VehicleMaterialAtlas.TIRE_UV[3] - VehicleMaterialAtlas.TIRE_UV[1]) * (segmentIndex % 4 / 4.0F);
            float treadV1 = VehicleMaterialAtlas.TIRE_UV[1]
                + (VehicleMaterialAtlas.TIRE_UV[3] - VehicleMaterialAtlas.TIRE_UV[1]) * ((segmentIndex % 4 + 1) / 4.0F);

            for (int profileIndex = 0; profileIndex < profileX.length - 1; profileIndex++) {
                float x0 = profileX[profileIndex];
                float radius0 = profileRadii[profileIndex];
                float x1 = profileX[profileIndex + 1];
                float radius1 = profileRadii[profileIndex + 1];
                if (!(Math.hypot(x1 - x0, radius1 - radius0) < 1.0E-5F)) {
                    float[] uvBounds = profileIndex >= 2 && profileIndex <= 4
                        ? VehicleMaterialAtlas.TIRE_UV
                        : (profileIndex >= 7 ? VehicleMaterialAtlas.METAL_UV : VehicleMaterialAtlas.PAINT_UV);
                    float u0 = uvBounds[0] + (uvBounds[2] - uvBounds[0]) * 0.15F;
                    float u1 = uvBounds[0] + (uvBounds[2] - uvBounds[0]) * 0.85F;
                    float v0 = uvBounds == VehicleMaterialAtlas.TIRE_UV ? treadV0 : uvBounds[1];
                    float v1 = uvBounds == VehicleMaterialAtlas.TIRE_UV ? treadV1 : uvBounds[3];
                    float normalX = profileIndex == 0 ? -side : (profileIndex >= 6 ? side : 0.0F);
                    float averageCos = (cos0 + cos1) * 0.5F;
                    float averageSin = (sin0 + sin1) * 0.5F;
                    if (profileIndex != 7 && profileIndex != 8) {
                        float sideNormalX = normalX * 0.65F;
                        float normalLength0 = (float)Math.sqrt(sideNormalX * sideNormalX + cos0 * cos0 + sin0 * sin0);
                        float normalLength1 = (float)Math.sqrt(sideNormalX * sideNormalX + cos1 * cos1 + sin1 * sin1);
                        triUV(
                            mesh,
                            x0,
                            cos0 * radius0,
                            sin0 * radius0,
                            sideNormalX / normalLength0,
                            cos0 / normalLength0,
                            sin0 / normalLength0,
                            u0,
                            v0,
                            profileColors[profileIndex],
                            x1,
                            cos0 * radius1,
                            sin0 * radius1,
                            sideNormalX / normalLength0,
                            cos0 / normalLength0,
                            sin0 / normalLength0,
                            u1,
                            v0,
                            profileColors[profileIndex + 1],
                            x1,
                            cos1 * radius1,
                            sin1 * radius1,
                            sideNormalX / normalLength1,
                            cos1 / normalLength1,
                            sin1 / normalLength1,
                            u1,
                            v1,
                            profileColors[profileIndex + 1]
                        );
                        triUV(
                            mesh,
                            x0,
                            cos0 * radius0,
                            sin0 * radius0,
                            sideNormalX / normalLength0,
                            cos0 / normalLength0,
                            sin0 / normalLength0,
                            u0,
                            v0,
                            profileColors[profileIndex],
                            x1,
                            cos1 * radius1,
                            sin1 * radius1,
                            sideNormalX / normalLength1,
                            cos1 / normalLength1,
                            sin1 / normalLength1,
                            u1,
                            v1,
                            profileColors[profileIndex + 1],
                            x0,
                            cos1 * radius0,
                            sin1 * radius0,
                            sideNormalX / normalLength1,
                            cos1 / normalLength1,
                            sin1 / normalLength1,
                            u0,
                            v1,
                            profileColors[profileIndex]
                        );
                    } else {
                        quadUV(
                            mesh,
                            x0,
                            cos0 * radius0,
                            sin0 * radius0,
                            x1,
                            cos0 * radius1,
                            sin0 * radius1,
                            x1,
                            cos1 * radius1,
                            sin1 * radius1,
                            x0,
                            cos1 * radius0,
                            sin1 * radius0,
                            side,
                            averageCos * 0.4F,
                            averageSin * 0.4F,
                            uvBounds,
                            profileColors[profileIndex],
                            profileColors[profileIndex + 1],
                            profileColors[profileIndex + 1],
                            profileColors[profileIndex]
                        );
                    }
                }
            }

            tri(
                mesh,
                backCapX,
                0.0F,
                0.0F,
                -side,
                0.0F,
                0.0F,
                -16382198,
                backCapX,
                cos0 * rimRadius,
                sin0 * rimRadius,
                -side,
                0.0F,
                0.0F,
                -16382198,
                backCapX,
                cos1 * rimRadius,
                sin1 * rimRadius,
                -side,
                0.0F,
                0.0F,
                -16382198
            );
        }

        float spokeHubX = hubX + side * 0.34F;
        float spokeBranchX = side * halfWidth * 0.62F;
        float spokeRimX = side * halfWidth * 0.85F;
        if (style == VehicleGeometryHelpers.WheelStyle.AMG_TURBINE) {
            byte turbineSpokes = 10;
            float turbineSpokeRadius = radius * 0.056F;

            for (int turbineSpokeIndex = 0; turbineSpokeIndex < turbineSpokes; turbineSpokeIndex++) {
                double turbineHubAngle = turbineSpokeIndex * Math.PI * 2.0 / turbineSpokes;
                double turbineRimAngle = turbineHubAngle + side * 0.24;
                tube(
                    mesh,
                    spokeHubX,
                    (float)Math.cos(turbineHubAngle) * radius * 0.16F,
                    (float)Math.sin(turbineHubAngle) * radius * 0.16F,
                    spokeRimX,
                    (float)Math.cos(turbineRimAngle) * spokeOuterRadius * 0.96F,
                    (float)Math.sin(turbineRimAngle) * spokeOuterRadius * 0.96F,
                    turbineSpokeRadius * 1.15F,
                    turbineSpokeRadius * 0.75F,
                    4,
                    -14407373,
                    false
                );
            }

            for (int boltIndex = 0; boltIndex < 5; boltIndex++) {
                double boltAngle = boltIndex * Math.PI * 2.0 / 5.0;
                tube(
                    mesh,
                    spokeHubX,
                    (float)Math.cos(boltAngle) * radius * 0.14F,
                    (float)Math.sin(boltAngle) * radius * 0.14F,
                    spokeHubX + side * 0.34F,
                    (float)Math.cos(boltAngle) * radius * 0.14F,
                    (float)Math.sin(boltAngle) * radius * 0.14F,
                    0.16F,
                    0.15F,
                    5,
                    -6905160,
                    true
                );
            }
        } else {
            int spokeCount = style == VehicleGeometryHelpers.WheelStyle.AMG_CROSS ? 7 : 5;
            float spokeRadius = radius * (style == VehicleGeometryHelpers.WheelStyle.AMG_CROSS ? 0.054F : 0.066F);
            double branchAngle = Math.PI / (spokeCount * (style == VehicleGeometryHelpers.WheelStyle.LAMBO_CENTERLOCK ? 1.85 : 2.15));

            for (int spokeIndex = 0; spokeIndex < spokeCount; spokeIndex++) {
                double spokeAngle = spokeIndex * Math.PI * 2.0 / spokeCount;
                float branchRadius = radius * (style == VehicleGeometryHelpers.WheelStyle.AMG_CROSS ? 0.28F : 0.36F);
                float branchY = (float)Math.cos(spokeAngle) * branchRadius;
                float branchZ = (float)Math.sin(spokeAngle) * branchRadius;
                tube(
                    mesh,
                    spokeHubX,
                    (float)Math.cos(spokeAngle) * radius * 0.16F,
                    (float)Math.sin(spokeAngle) * radius * 0.16F,
                    spokeBranchX,
                    branchY,
                    branchZ,
                    spokeRadius * 1.15F,
                    spokeRadius * 0.95F,
                    4,
                    -14407373,
                    false
                );

                for (int branchSide : new int[]{-1, 1}) {
                    double rimAngle = spokeAngle + branchSide * branchAngle;
                    tube(
                        mesh,
                        spokeBranchX,
                        branchY,
                        branchZ,
                        spokeRimX,
                        (float)Math.cos(rimAngle) * spokeOuterRadius * 0.95F,
                        (float)Math.sin(rimAngle) * spokeOuterRadius * 0.95F,
                        spokeRadius * 0.85F,
                        spokeRadius * 0.68F,
                        4,
                        -14407373,
                        false
                    );
                }

                if (style != VehicleGeometryHelpers.WheelStyle.LAMBO_CENTERLOCK && spokeIndex < 5) {
                    double lugAngle = spokeIndex * Math.PI * 2.0 / 5.0 + 0.31;
                    float lugY = (float)Math.cos(lugAngle) * radius * 0.15F;
                    float lugZ = (float)Math.sin(lugAngle) * radius * 0.15F;
                    tube(mesh, spokeHubX, lugY, lugZ, spokeHubX + side * 0.34F, lugY, lugZ, 0.16F, 0.15F, 5, -6905160, true);
                }
            }
        }

        if (style == VehicleGeometryHelpers.WheelStyle.LAMBO_CENTERLOCK) {
            tube(mesh, hubX, 0.0F, 0.0F, side * halfWidth * 0.72F, 0.0F, 0.0F, radius * 0.21F, radius * 0.17F, 6, -9734518, true);
            tube(mesh, side * halfWidth * 0.7F, 0.0F, 0.0F, side * halfWidth * 0.8F, 0.0F, 0.0F, radius * 0.13F, radius * 0.12F, 6, -2546898, true);
        } else {
            tube(mesh, hubX, 0.0F, 0.0F, side * halfWidth * 0.66F, 0.0F, 0.0F, radius * 0.19F, radius * 0.16F, 12, -9734518, true);
            tube(mesh, side * halfWidth * 0.65F, 0.0F, 0.0F, side * halfWidth * 0.74F, 0.0F, 0.0F, radius * 0.11F, radius * 0.1F, 10, count362, true);
        }

        float brakeDiscX = side * halfWidth * 0.16F;
        float brakeDiscRadius = rimRadius * 0.83F;

        for (int discSegment = 0; discSegment < 18; discSegment++) {
            double discAngle0 = discSegment * Math.PI * 2.0 / 18.0;
            double discAngle1 = (discSegment + 1) * Math.PI * 2.0 / 18.0;
            triUV(
                mesh,
                brakeDiscX,
                0.0F,
                0.0F,
                side,
                0.0F,
                0.0F,
                VehicleMaterialAtlas.METAL_UV[0],
                VehicleMaterialAtlas.METAL_UV[1],
                -9734518,
                brakeDiscX,
                (float)Math.cos(discAngle0) * brakeDiscRadius,
                (float)Math.sin(discAngle0) * brakeDiscRadius,
                side,
                0.0F,
                0.0F,
                VehicleMaterialAtlas.METAL_UV[2],
                VehicleMaterialAtlas.METAL_UV[1],
                -8550244,
                brakeDiscX,
                (float)Math.cos(discAngle1) * brakeDiscRadius,
                (float)Math.sin(discAngle1) * brakeDiscRadius,
                side,
                0.0F,
                0.0F,
                VehicleMaterialAtlas.METAL_UV[2],
                VehicleMaterialAtlas.METAL_UV[3],
                -8550244
            );
        }

        for (int caliperSegment = 0; caliperSegment < 3; caliperSegment++) {
            double caliperAngle0 = 0.22 + caliperSegment * 0.4;
            float caliperY0 = -((float)Math.cos(caliperAngle0)) * brakeDiscRadius * 0.76F;
            float caliperZ0 = (float)Math.sin(caliperAngle0) * brakeDiscRadius * 0.76F;
            double caliperAngle1 = caliperAngle0 + 0.4;
            float caliperY1 = -((float)Math.cos(caliperAngle1)) * brakeDiscRadius * 0.76F;
            float caliperZ1 = (float)Math.sin(caliperAngle1) * brakeDiscRadius * 0.76F;
            tube(mesh, brakeDiscX + side * 0.36F, caliperY0, caliperZ0, brakeDiscX + side * 0.36F, caliperY1, caliperZ1, 0.64F, 0.64F, 6, caliperArgb, true);
        }

        return mesh;
    }

    public static CosmeticMesh bikeWheel(float radius, float width, boolean knobbyTread, boolean includeRightDisc) {
        CosmeticMesh mesh = newVehicleMesh();
        byte segments = 22;
        float halfWidth = width * 0.5F;
        float rimRadius = radius * 0.73F;
        float innerRimRadius = radius * 0.63F;
        float treadHalfWidth = halfWidth * 0.68F;
        float shoulderRadius = radius * 0.94F;
        float[] profileX = new float[]{
            -halfWidth * 0.56F, -halfWidth * 0.78F, -halfWidth, -treadHalfWidth, treadHalfWidth, halfWidth, halfWidth * 0.78F, halfWidth * 0.56F
        };
        float[] profileRadii = new float[]{innerRimRadius, rimRadius, shoulderRadius, radius, radius, shoulderRadius, rimRadius, innerRimRadius};
        int[] profileColors = new int[]{-10853000, -14407373, -14539218, -15197408, -15197408, -14539218, -14407373, -10853000};

        for (int segmentIndex = 0; segmentIndex < segments; segmentIndex++) {
            double angle0 = segmentIndex * Math.PI * 2.0 / segments;
            double angle1 = (segmentIndex + 1) * Math.PI * 2.0 / segments;
            float cos0 = (float)Math.cos(angle0);
            float sin0 = (float)Math.sin(angle0);
            float cos1 = (float)Math.cos(angle1);
            float sin1 = (float)Math.sin(angle1);

            for (int profileIndex = 0; profileIndex < profileX.length - 1; profileIndex++) {
                float x0 = profileX[profileIndex];
                float radius0 = profileRadii[profileIndex];
                float x1 = profileX[profileIndex + 1];
                float radius1 = profileRadii[profileIndex + 1];
                float normalX = profileIndex < 2 ? -1.0F : (profileIndex >= 5 ? 1.0F : 0.0F);
                float normalY = (cos0 + cos1) * 0.5F;
                float normalZ = (sin0 + sin1) * 0.5F;
                float[] uvBounds = profileIndex >= 2 && profileIndex <= 4 ? VehicleMaterialAtlas.TIRE_UV : VehicleMaterialAtlas.METAL_UV;
                quadUV(
                    mesh,
                    x0,
                    cos0 * radius0,
                    sin0 * radius0,
                    x1,
                    cos0 * radius1,
                    sin0 * radius1,
                    x1,
                    cos1 * radius1,
                    sin1 * radius1,
                    x0,
                    cos1 * radius0,
                    sin1 * radius0,
                    normalX,
                    normalY,
                    normalZ,
                    uvBounds,
                    profileColors[profileIndex],
                    profileColors[profileIndex + 1],
                    profileColors[profileIndex + 1],
                    profileColors[profileIndex]
                );
            }

            quadUV(
                mesh,
                -halfWidth * 0.56F,
                cos0 * innerRimRadius,
                sin0 * innerRimRadius,
                halfWidth * 0.56F,
                cos0 * innerRimRadius,
                sin0 * innerRimRadius,
                halfWidth * 0.56F,
                cos1 * innerRimRadius,
                sin1 * innerRimRadius,
                -halfWidth * 0.56F,
                cos1 * innerRimRadius,
                sin1 * innerRimRadius,
                0.0F,
                -(cos0 + cos1),
                -(sin0 + sin1),
                VehicleMaterialAtlas.METAL_UV,
                -14407373,
                -14407373,
                -14407373,
                -14407373
            );
            if (knobbyTread) {
                double treadAngle = (angle0 + angle1) * 0.5;
                float treadCos = (float)Math.cos(treadAngle);
                float treadSin = (float)Math.sin(treadAngle);
                float treadInnerRadius = radius * 0.96F;
                float treadOuterRadius = radius * 1.045F;
                if ((segmentIndex & 1) == 0) {
                    tube(
                        mesh,
                        -treadHalfWidth * 0.48F,
                        treadCos * treadInnerRadius,
                        treadSin * treadInnerRadius,
                        treadHalfWidth * 0.48F,
                        treadCos * treadOuterRadius,
                        treadSin * treadOuterRadius,
                        0.21F,
                        0.21F,
                        4,
                        -15197408,
                        true
                    );
                } else {
                    for (int treadSide : new int[]{-1, 1}) {
                        tube(
                            mesh,
                            treadSide * treadHalfWidth * 0.42F,
                            treadCos * treadInnerRadius * 0.99F,
                            treadSin * treadInnerRadius * 0.99F,
                            treadSide * treadHalfWidth * 0.96F,
                            treadCos * treadOuterRadius * 0.98F,
                            treadSin * treadOuterRadius * 0.98F,
                            0.19F,
                            0.18F,
                            4,
                            -15197408,
                            true
                        );
                    }
                }
            }
        }

        tube(mesh, -halfWidth * 1.1F, 0.0F, 0.0F, halfWidth * 1.1F, 0.0F, 0.0F, radius * 0.14F, radius * 0.14F, 12, -13946821, true);
        tube(mesh, -halfWidth * 0.65F, 0.0F, 0.0F, -halfWidth * 0.45F, 0.0F, 0.0F, radius * 0.22F, radius * 0.22F, 12, -9734518, true);
        tube(mesh, halfWidth * 0.45F, 0.0F, 0.0F, halfWidth * 0.65F, 0.0F, 0.0F, radius * 0.22F, radius * 0.22F, 12, -9734518, true);
        byte spokeCount = 14;

        for (int spokeIndex = 0; spokeIndex < spokeCount; spokeIndex++) {
            double hubAngle = spokeIndex * Math.PI * 2.0 / spokeCount;
            double rimAngle = hubAngle + (spokeIndex % 2 == 0 ? 0.36 : -0.36);
            float spokeHubX = (spokeIndex % 2 == 0 ? 1 : -1) * halfWidth * 0.56F;
            tube(
                mesh,
                spokeHubX,
                (float)Math.cos(hubAngle) * radius * 0.19F,
                (float)Math.sin(hubAngle) * radius * 0.19F,
                0.0F,
                (float)Math.cos(rimAngle) * innerRimRadius * 1.01F,
                (float)Math.sin(rimAngle) * innerRimRadius * 1.01F,
                0.095F,
                0.095F,
                3,
                -6905160,
                false
            );
        }

        float leftDiscX = -halfWidth * 0.9F;
        float leftDiscRadius = radius * 0.4F;

        for (int leftDiscSegment = 0; leftDiscSegment < 14; leftDiscSegment++) {
            double leftAngle0 = leftDiscSegment * Math.PI * 2.0 / 14.0;
            double leftAngle1 = (leftDiscSegment + 1) * Math.PI * 2.0 / 14.0;
            float leftRadius0 = leftDiscRadius * ((leftDiscSegment & 1) == 0 ? 1.04F : 0.94F);
            float leftRadius1 = leftDiscRadius * ((leftDiscSegment & 1) == 0 ? 0.94F : 1.04F);
            tri(
                mesh,
                leftDiscX,
                0.0F,
                0.0F,
                -1.0F,
                0.0F,
                0.0F,
                -9734518,
                leftDiscX,
                (float)Math.cos(leftAngle0) * leftRadius0,
                (float)Math.sin(leftAngle0) * leftRadius0,
                -1.0F,
                0.0F,
                0.0F,
                -8550244,
                leftDiscX,
                (float)Math.cos(leftAngle1) * leftRadius1,
                (float)Math.sin(leftAngle1) * leftRadius1,
                -1.0F,
                0.0F,
                0.0F,
                -8550244
            );
        }

        if (includeRightDisc) {
            float rightDiscX = halfWidth * 0.9F;
            float rightDiscRadius = radius * 0.46F;

            for (int rightDiscSegment = 0; rightDiscSegment < 16; rightDiscSegment++) {
                double rightAngle0 = rightDiscSegment * Math.PI * 2.0 / 16.0;
                double rightAngle1 = (rightDiscSegment + 1) * Math.PI * 2.0 / 16.0;
                float rightRadius0 = rightDiscRadius * ((rightDiscSegment & 1) == 0 ? 1.06F : 0.94F);
                float rightRadius1 = rightDiscRadius * ((rightDiscSegment & 1) == 0 ? 0.94F : 1.06F);
                tri(
                    mesh,
                    rightDiscX,
                    0.0F,
                    0.0F,
                    1.0F,
                    0.0F,
                    0.0F,
                    -13946821,
                    rightDiscX,
                    (float)Math.cos(rightAngle0) * rightRadius0,
                    (float)Math.sin(rightAngle0) * rightRadius0,
                    1.0F,
                    0.0F,
                    0.0F,
                    -6905160,
                    rightDiscX,
                    (float)Math.cos(rightAngle1) * rightRadius1,
                    (float)Math.sin(rightAngle1) * rightRadius1,
                    1.0F,
                    0.0F,
                    0.0F,
                    -6905160
                );
            }
        }

        return mesh;
    }

    public static void wheelWellPair(CosmeticMesh mesh, float halfWidth, float axleZ, float wheelRadius, float archClearance, float inset) {
        byte segments = 12;
        float archRadius = wheelRadius + archClearance;

        for (int side : new int[]{1, -1}) {
            float outerX = side * (halfWidth + 0.6F);
            float innerX = side * (halfWidth - inset);
            float bottomY = -wheelRadius * 0.45F;

            for (int segmentIndex = 0; segmentIndex < segments; segmentIndex++) {
                double angle0 = Math.PI * segmentIndex / segments;
                double angle1 = Math.PI * (segmentIndex + 1) / segments;
                float z0 = axleZ - (float)Math.cos(angle0) * archRadius;
                float y0 = -wheelRadius - (float)Math.sin(angle0) * archRadius * 0.94F;
                float z1 = axleZ - (float)Math.cos(angle1) * archRadius;
                float y1 = -wheelRadius - (float)Math.sin(angle1) * archRadius * 0.94F;
                if (y0 > bottomY) {
                    y0 = bottomY;
                }

                if (y1 > bottomY) {
                    y1 = bottomY;
                }

                quad(mesh, innerX, y0, z0, outerX, y0, z0, outerX, y1, z1, innerX, y1, z1, 0.0F, 1.0F, 0.0F, -16382198);
                tri(
                    mesh,
                    innerX,
                    bottomY,
                    axleZ,
                    side,
                    0.0F,
                    0.0F,
                    -16382198,
                    innerX,
                    y0,
                    z0,
                    side,
                    0.0F,
                    0.0F,
                    -16382198,
                    innerX,
                    y1,
                    z1,
                    side,
                    0.0F,
                    0.0F,
                    -16382198
                );
            }
        }
    }

    public static void wipers(CosmeticMesh mesh, float y, float z, float halfSpan) {
        tube(mesh, 0.9F, y, z, halfSpan, y - 0.5F, z + 0.55F, 0.18F, 0.15F, 4, -15263200, true);
        tube(mesh, -halfSpan * 0.92F, y, z, -0.5F, y - 0.5F, z + 0.55F, 0.18F, 0.15F, 4, -15263200, true);
    }

    public static void doorHandles(CosmeticMesh mesh, float halfWidth, float y, float frontZ, float rearZ) {
        for (int side : new int[]{1, -1}) {
            boxUV(
                mesh,
                side * (halfWidth - 0.15F),
                y - 0.38F,
                frontZ - 1.45F,
                side * (halfWidth + 0.45F),
                y + 0.28F,
                frontZ + 1.45F,
                VehicleMaterialAtlas.METAL_UV,
                -9734518,
                -15263200,
                -15263200
            );
            if (!Float.isNaN(rearZ)) {
                boxUV(
                    mesh,
                    side * (halfWidth - 0.15F),
                    y - 0.38F,
                    rearZ - 1.45F,
                    side * (halfWidth + 0.45F),
                    y + 0.28F,
                    rearZ + 1.45F,
                    VehicleMaterialAtlas.METAL_UV,
                    -9734518,
                    -15263200,
                    -15263200
                );
            }
        }
    }

    public static void licensePlate(CosmeticMesh mesh, float y, float z, float halfWidth, float halfHeight, float normalZ) {
        boxUV(
            mesh,
            -halfWidth - 0.3F,
            y - halfHeight - 0.25F,
            z - 0.2F,
            halfWidth + 0.3F,
            y + halfHeight + 0.25F,
            z + 0.2F,
            VehicleMaterialAtlas.METAL_UV,
            -9734518,
            -15263200,
            -15263200
        );
        float plateZ = z + normalZ * 0.25F;
        float glyphZ = z + normalZ * 0.3F;
        quadUV(
            mesh,
            -halfWidth,
            y - halfHeight,
            plateZ,
            halfWidth,
            y - halfHeight,
            plateZ,
            halfWidth,
            y + halfHeight,
            plateZ,
            -halfWidth,
            y + halfHeight,
            plateZ,
            0.0F,
            0.0F,
            normalZ,
            VehicleMaterialAtlas.WHITE_UV,
            -1644308,
            -1644308,
            -1644308,
            -1644308
        );
        int columnCount = licensePlateGlyphRows[0].length();
        float pixelWidth = 2.0F * halfWidth * 0.82F / columnCount;
        float pixelHeight = 2.0F * halfHeight * 0.6F / licensePlateGlyphRows.length;
        float glyphStartX = normalZ * columnCount * pixelWidth * 0.5F;
        float glyphStartY = y - licensePlateGlyphRows.length * pixelHeight * 0.5F;

        for (int rowIndex = 0; rowIndex < licensePlateGlyphRows.length; rowIndex++) {
            for (int columnIndex = 0; columnIndex < columnCount; columnIndex++) {
                if (licensePlateGlyphRows[rowIndex].charAt(columnIndex) == '#') {
                    int runEnd = columnIndex;

                    while (runEnd + 1 < columnCount && licensePlateGlyphRows[rowIndex].charAt(runEnd + 1) == '#') {
                        runEnd++;
                    }

                    float x0 = glyphStartX - normalZ * columnIndex * pixelWidth;
                    float x1 = glyphStartX - normalZ * (runEnd + 1) * pixelWidth;
                    float y0 = glyphStartY + rowIndex * pixelHeight;
                    float y1 = y0 + pixelHeight;
                    quadUV(
                        mesh,
                        x0,
                        y0,
                        glyphZ,
                        x1,
                        y0,
                        glyphZ,
                        x1,
                        y1,
                        glyphZ,
                        x0,
                        y1,
                        glyphZ,
                        0.0F,
                        0.0F,
                        normalZ,
                        VehicleMaterialAtlas.WHITE_UV,
                        -15395045,
                        -15395045,
                        -15395045,
                        -15395045
                    );
                    columnIndex = runEnd;
                }
            }
        }
    }

    public static void glowPair(CosmeticMesh mesh, float innerX, float outerX, float topY, float bottomY, float z, float normalZ, int argb) {
        CosmeticMesh.Layer previousLayer = mesh.currentLayer();
        mesh.glow();

        for (int side : new int[]{1, -1}) {
            float x0 = side * innerX;
            float x1 = side * outerX;
            quadUV(mesh, x0, topY, z, x1, topY, z, x1, bottomY, z, x0, bottomY, z, 0.0F, 0.0F, normalZ, VehicleMaterialAtlas.WHITE_UV, argb, argb, argb, argb);
        }

        mesh.layer(previousLayer);
    }

    public static void glowRingPair(
        CosmeticMesh mesh, float halfSpacing, float y, float z, float innerRadius, float outerRadius, int segments, float normalZ, int argb
    ) {
        CosmeticMesh.Layer previousLayer = mesh.currentLayer();
        mesh.glow();

        for (int side : new int[]{1, -1}) {
            float centerX = side * halfSpacing;

            for (int segmentIndex = 0; segmentIndex < segments; segmentIndex++) {
                double angle0 = segmentIndex * Math.PI * 2.0 / segments;
                double angle1 = (segmentIndex + 1) * Math.PI * 2.0 / segments;
                float cos0 = (float)Math.cos(angle0);
                float sin0 = (float)Math.sin(angle0);
                float cos1 = (float)Math.cos(angle1);
                float sin1 = (float)Math.sin(angle1);
                quadUV(
                    mesh,
                    centerX + cos0 * innerRadius,
                    y + sin0 * innerRadius,
                    z,
                    centerX + cos0 * outerRadius,
                    y + sin0 * outerRadius,
                    z,
                    centerX + cos1 * outerRadius,
                    y + sin1 * outerRadius,
                    z,
                    centerX + cos1 * innerRadius,
                    y + sin1 * innerRadius,
                    z,
                    0.0F,
                    0.0F,
                    normalZ,
                    VehicleMaterialAtlas.WHITE_UV,
                    argb,
                    argb,
                    argb,
                    argb
                );
            }
        }

        mesh.layer(previousLayer);
    }

    public static void glowBarPair(
        CosmeticMesh mesh,
        float startX,
        float startY,
        float startZ,
        float endX,
        float endY,
        float endZ,
        float halfWidth,
        float normalX,
        float normalY,
        float normalZ,
        int argb
    ) {
        CosmeticMesh.Layer previousLayer = mesh.currentLayer();
        mesh.glow();

        for (int side : new int[]{1, -1}) {
            float x0 = side * startX;
            float x1 = side * endX;
            float deltaX = x1 - x0;
            float deltaY = endY - startY;
            float deltaZ = endZ - startZ;
            Vector3f axis = new Vector3f(deltaX, deltaY, deltaZ);
            if (!(axis.lengthSquared() < 1.0E-6F)) {
                axis.normalize();
                Vector3f normal = new Vector3f(side * normalX, normalY, normalZ).normalize();
                Vector3f halfWidthVector = new Vector3f(axis).cross(normal);
                if (halfWidthVector.lengthSquared() < 1.0E-6F) {
                    halfWidthVector.set(0.0F, 1.0F, 0.0F);
                } else {
                    halfWidthVector.normalize();
                }

                halfWidthVector.mul(halfWidth);
                quadUV(
                    mesh,
                    x0 - halfWidthVector.x,
                    startY - halfWidthVector.y,
                    startZ - halfWidthVector.z,
                    x1 - halfWidthVector.x,
                    endY - halfWidthVector.y,
                    endZ - halfWidthVector.z,
                    x1 + halfWidthVector.x,
                    endY + halfWidthVector.y,
                    endZ + halfWidthVector.z,
                    x0 + halfWidthVector.x,
                    startY + halfWidthVector.y,
                    startZ + halfWidthVector.z,
                    normal.x,
                    normal.y,
                    normal.z,
                    VehicleMaterialAtlas.WHITE_UV,
                    argb,
                    argb,
                    argb,
                    argb
                );
            }
        }

        mesh.layer(previousLayer);
    }

    public static void glassSidePair(
        CosmeticMesh mesh, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3
    ) {
        CosmeticMesh.Layer previousLayer = mesh.currentLayer();
        mesh.solid();

        for (int side : new int[]{1, -1}) {
            quadUV(
                mesh,
                side * x0,
                y0,
                z0,
                side * x1,
                y1,
                z1,
                side * x2,
                y2,
                z2,
                side * x3,
                y3,
                z3,
                side,
                -0.25F,
                0.0F,
                VehicleMaterialAtlas.GLASS_UV,
                -1,
                -1,
                -1,
                -1
            );
        }

        mesh.layer(previousLayer);
    }

    public static void glassPane(CosmeticMesh mesh, float topHalfWidth, float topY, float topZ, float bottomHalfWidth, float bottomY, float bottomZ, float normalZ) {
        CosmeticMesh.Layer previousLayer = mesh.currentLayer();
        mesh.solid();
        byte segments = 4;
        float bulge = normalZ * 0.72F;

        for (int segmentIndex = 0; segmentIndex < segments; segmentIndex++) {
            float fraction0 = -1.0F + 2.0F * segmentIndex / segments;
            float fraction1 = -1.0F + 2.0F * (segmentIndex + 1) / segments;
            float bulgeFactor0 = 1.0F - fraction0 * fraction0;
            float bulgeFactor1 = 1.0F - fraction1 * fraction1;
            float u0 = VehicleMaterialAtlas.GLASS_UV[0]
                + (VehicleMaterialAtlas.GLASS_UV[2] - VehicleMaterialAtlas.GLASS_UV[0]) * ((float)segmentIndex / segments);
            float u1 = VehicleMaterialAtlas.GLASS_UV[0]
                + (VehicleMaterialAtlas.GLASS_UV[2] - VehicleMaterialAtlas.GLASS_UV[0]) * ((float)(segmentIndex + 1) / segments);
            float[] uvBounds = new float[]{u0, VehicleMaterialAtlas.GLASS_UV[1], u1, VehicleMaterialAtlas.GLASS_UV[3]};
            quadUV(
                mesh,
                fraction0 * topHalfWidth,
                topY - bulgeFactor0 * 0.25F,
                topZ + bulgeFactor0 * bulge,
                fraction1 * topHalfWidth,
                topY - bulgeFactor1 * 0.25F,
                topZ + bulgeFactor1 * bulge,
                fraction1 * bottomHalfWidth,
                bottomY - bulgeFactor1 * 0.15F,
                bottomZ + bulgeFactor1 * bulge,
                fraction0 * bottomHalfWidth,
                bottomY - bulgeFactor0 * 0.15F,
                bottomZ + bulgeFactor0 * bulge,
                (fraction0 + fraction1) * 0.15F,
                -0.55F,
                normalZ,
                uvBounds,
                -1,
                -1,
                -1,
                -1
            );
        }

        mesh.layer(previousLayer);
    }

    public static void threePointStar(CosmeticMesh mesh, float y, float z, float radius) {
        tube(mesh, 0.0F, y, z - 0.18F, 0.0F, y, z + 0.42F, radius, radius, 16, -9734518, true);
        tube(mesh, 0.0F, y, z - 0.26F, 0.0F, y, z - 0.12F, radius * 0.75F, radius * 0.75F, 16, -16382198, true);
        float armLength = radius * 0.8F;
        tube(mesh, 0.0F, y, z - 0.28F, 0.0F, y - armLength, z - 0.28F, 0.18F, 0.09F, 4, -6905160, false);
        tube(mesh, 0.0F, y, z - 0.28F, armLength * 0.866F, y + armLength * 0.5F, z - 0.28F, 0.18F, 0.09F, 4, -6905160, false);
        tube(mesh, 0.0F, y, z - 0.28F, -armLength * 0.866F, y + armLength * 0.5F, z - 0.28F, 0.18F, 0.09F, 4, -6905160, false);
    }

    public static void wheelArchPair(
        CosmeticMesh mesh, float halfWidth, float axleZ, float wheelRadius, float archClearance, float rimWidth, float depth, boolean squaredArch, int argb
    ) {
        int segments = squaredArch ? 8 : 14;
        float innerRadius = wheelRadius + archClearance;
        float outerRadius = innerRadius + rimWidth;

        for (int side : new int[]{1, -1}) {
            float innerX = side * (halfWidth - depth * 0.35F);
            float outerX = side * (halfWidth + depth * 0.65F);

            for (int segmentIndex = 0; segmentIndex < segments; segmentIndex++) {
                double angle0 = Math.PI * segmentIndex / segments;
                double angle1 = Math.PI * (segmentIndex + 1) / segments;
                float cos0 = (float)Math.cos(angle0);
                float sin0 = (float)Math.sin(angle0);
                float cos1 = (float)Math.cos(angle1);
                float sin1 = (float)Math.sin(angle1);
                if (squaredArch) {
                    cos0 = Math.signum(cos0) * (float)Math.pow(Math.abs(cos0), 0.55);
                    sin0 = (float)Math.pow(Math.abs(sin0), 0.55);
                    cos1 = Math.signum(cos1) * (float)Math.pow(Math.abs(cos1), 0.55);
                    sin1 = (float)Math.pow(Math.abs(sin1), 0.55);
                }

                float innerZ0 = axleZ - cos0 * innerRadius;
                float innerY0 = -wheelRadius - sin0 * innerRadius * 0.94F;
                float innerZ1 = axleZ - cos1 * innerRadius;
                float innerY1 = -wheelRadius - sin1 * innerRadius * 0.94F;
                float outerZ0 = axleZ - cos0 * outerRadius;
                float outerY0 = -wheelRadius - sin0 * outerRadius * 0.94F;
                float outerZ1 = axleZ - cos1 * outerRadius;
                float outerY1 = -wheelRadius - sin1 * outerRadius * 0.94F;
                quadUV(
                    mesh,
                    outerX,
                    innerY0,
                    innerZ0,
                    outerX,
                    outerY0,
                    outerZ0,
                    outerX,
                    outerY1,
                    outerZ1,
                    outerX,
                    innerY1,
                    innerZ1,
                    side,
                    0.0F,
                    0.0F,
                    VehicleMaterialAtlas.PAINT_UV,
                    argb,
                    argb,
                    argb,
                    argb
                );
                quadUV(
                    mesh,
                    innerX,
                    outerY0,
                    outerZ0,
                    outerX,
                    outerY0,
                    outerZ0,
                    outerX,
                    outerY1,
                    outerZ1,
                    innerX,
                    outerY1,
                    outerZ1,
                    side * 0.35F,
                    -1.0F,
                    0.0F,
                    VehicleMaterialAtlas.PAINT_UV,
                    count359,
                    count359,
                    count359,
                    count359
                );
                quad(mesh, innerX, innerY0, innerZ0, outerX, innerY0, innerZ0, outerX, innerY1, innerZ1, innerX, innerY1, innerZ1, 0.0F, 1.0F, 0.0F, -16382198);
            }
        }
    }

    public static void mirrors(CosmeticMesh mesh, float mountHalfWidth, float mountY, float mountZ, float width, int argb) {
        float[] uvBounds = argb == -13354426 ? VehicleMaterialAtlas.CARBON_UV : VehicleMaterialAtlas.PAINT_UV;
        float[][] profile = new float[][]{{-0.78F, 0.34F}, {-0.52F, 0.68F}, {-0.05F, 0.92F}, {0.55F, 1.0F}, {1.05F, 0.97F}};
        int profileSegments = profile.length - 1;
        float halfWidth = width * 0.6F;
        float centerY = mountY - 0.68F;

        for (int side : new int[]{1, -1}) {
            tube(
                mesh,
                side * mountHalfWidth,
                mountY,
                mountZ + 0.1F,
                side * (mountHalfWidth + width * 0.62F),
                mountY - 0.5F,
                mountZ + 0.3F,
                0.34F,
                0.28F,
                6,
                -15263200,
                false
            );
            float centerX = side * (mountHalfWidth + width * 0.92F);
            float[][][] positions = new float[profile.length][14][3];
            float[][][] normals = new float[profile.length][14][3];

            for (int profileIndex = 0; profileIndex <= profileSegments; profileIndex++) {
                int previousIndex = Math.max(0, profileIndex - 1);
                int nextIndex = Math.min(profileSegments, profileIndex + 1);
                float radialDerivative = (profile[nextIndex][1] - profile[previousIndex][1]) * (halfWidth + 0.84F) * 0.5F;
                float zDerivative = profile[nextIndex][0] - profile[previousIndex][0];
                float profileTangentLength = (float)Math.sqrt(radialDerivative * radialDerivative + zDerivative * zDerivative);

                for (int angleIndex = 0; angleIndex < 14; angleIndex++) {
                    double angle = angleIndex * Math.PI * 2.0 / 14.0;
                    float cos = (float)Math.cos(angle);
                    float sin = (float)Math.sin(angle);
                    float roundedCos = Math.signum(cos) * (float)Math.pow(Math.abs(cos), 0.62);
                    float roundedSin = Math.signum(sin) * (float)Math.pow(Math.abs(sin), 0.62);
                    float verticalTaper = 1.0F - 0.14F * (roundedCos + 1.0F) * 0.5F;
                    positions[profileIndex][angleIndex][0] = centerX + side * roundedCos * halfWidth * profile[profileIndex][1];
                    positions[profileIndex][angleIndex][1] = centerY + roundedSin * 0.84F * profile[profileIndex][1] * verticalTaper;
                    positions[profileIndex][angleIndex][2] = mountZ + profile[profileIndex][0];
                    float radialNormalX = cos * 0.84F;
                    float radialNormalY = sin * halfWidth;
                    float radialNormalLength = (float)Math.sqrt(radialNormalX * radialNormalX + radialNormalY * radialNormalY);
                    normals[profileIndex][angleIndex][0] = side * radialNormalX / radialNormalLength * zDerivative / profileTangentLength;
                    normals[profileIndex][angleIndex][1] = radialNormalY / radialNormalLength * zDerivative / profileTangentLength;
                    normals[profileIndex][angleIndex][2] = -radialDerivative / profileTangentLength;
                }
            }

            float uExtent = uvBounds[2] - uvBounds[0];
            float vExtent = uvBounds[3] - uvBounds[1];

            for (int sectionIndex = 0; sectionIndex < profileSegments; sectionIndex++) {
                for (int faceIndex = 0; faceIndex < 14; faceIndex++) {
                    int nextFace = (faceIndex + 1) % 14;
                    float u0 = uvBounds[0] + uExtent * faceIndex / 14.0F;
                    float u1 = uvBounds[0] + uExtent * (faceIndex + 1) / 14.0F;
                    float v0 = uvBounds[1] + vExtent * sectionIndex / profileSegments;
                    float v1 = uvBounds[1] + vExtent * (sectionIndex + 1) / profileSegments;
                    float[] position00 = positions[sectionIndex][faceIndex];
                    float[] position01 = positions[sectionIndex][nextFace];
                    float[] position11 = positions[sectionIndex + 1][nextFace];
                    float[] position10 = positions[sectionIndex + 1][faceIndex];
                    float[] normal00 = normals[sectionIndex][faceIndex];
                    float[] normal01 = normals[sectionIndex][nextFace];
                    float[] normal11 = normals[sectionIndex + 1][nextFace];
                    float[] normal10 = normals[sectionIndex + 1][faceIndex];
                    triUV(
                        mesh,
                        position00[0],
                        position00[1],
                        position00[2],
                        normal00[0],
                        normal00[1],
                        normal00[2],
                        u0,
                        v0,
                        argb,
                        position01[0],
                        position01[1],
                        position01[2],
                        normal01[0],
                        normal01[1],
                        normal01[2],
                        u1,
                        v0,
                        argb,
                        position11[0],
                        position11[1],
                        position11[2],
                        normal11[0],
                        normal11[1],
                        normal11[2],
                        u1,
                        v1,
                        argb
                    );
                    triUV(
                        mesh,
                        position00[0],
                        position00[1],
                        position00[2],
                        normal00[0],
                        normal00[1],
                        normal00[2],
                        u0,
                        v0,
                        argb,
                        position11[0],
                        position11[1],
                        position11[2],
                        normal11[0],
                        normal11[1],
                        normal11[2],
                        u1,
                        v1,
                        argb,
                        position10[0],
                        position10[1],
                        position10[2],
                        normal10[0],
                        normal10[1],
                        normal10[2],
                        u0,
                        v1,
                        argb
                    );
                }
            }

            float frontCapZ = mountZ + profile[0][0] - 0.12F;
            float glassZ = mountZ + profile[profileSegments][0];
            float centerU = (uvBounds[0] + uvBounds[2]) * 0.5F;
            float centerV = (uvBounds[1] + uvBounds[3]) * 0.5F;

            for (int capIndex = 0; capIndex < 14; capIndex++) {
                int nextCapIndex = (capIndex + 1) % 14;
                float[] front0 = positions[0][capIndex];
                float[] front1 = positions[0][nextCapIndex];
                float[] frontNormal0 = normals[0][capIndex];
                float[] frontNormal1 = normals[0][nextCapIndex];
                triUV(
                    mesh,
                    centerX,
                    centerY,
                    frontCapZ,
                    0.0F,
                    0.0F,
                    -1.0F,
                    centerU,
                    centerV,
                    argb,
                    front0[0],
                    front0[1],
                    front0[2],
                    frontNormal0[0],
                    frontNormal0[1],
                    frontNormal0[2],
                    centerU,
                    centerV,
                    argb,
                    front1[0],
                    front1[1],
                    front1[2],
                    frontNormal1[0],
                    frontNormal1[1],
                    frontNormal1[2],
                    centerU,
                    centerV,
                    argb
                );
                float[] rear0 = positions[profileSegments][capIndex];
                float[] rear1 = positions[profileSegments][nextCapIndex];
                float glassX0 = centerX + (rear0[0] - centerX) * 0.84F;
                float glassY0 = centerY + (rear0[1] - centerY) * 0.84F;
                float glassX1 = centerX + (rear1[0] - centerX) * 0.84F;
                float glassY1 = centerY + (rear1[1] - centerY) * 0.84F;
                tri(
                    mesh,
                    rear0[0],
                    rear0[1],
                    glassZ,
                    0.0F,
                    0.0F,
                    1.0F,
                    -15263200,
                    rear1[0],
                    rear1[1],
                    glassZ,
                    0.0F,
                    0.0F,
                    1.0F,
                    -15263200,
                    glassX1,
                    glassY1,
                    glassZ + 0.03F,
                    0.0F,
                    0.0F,
                    1.0F,
                    -15263200
                );
                tri(
                    mesh,
                    rear0[0],
                    rear0[1],
                    glassZ,
                    0.0F,
                    0.0F,
                    1.0F,
                    -15263200,
                    glassX1,
                    glassY1,
                    glassZ + 0.03F,
                    0.0F,
                    0.0F,
                    1.0F,
                    -15263200,
                    glassX0,
                    glassY0,
                    glassZ + 0.03F,
                    0.0F,
                    0.0F,
                    1.0F,
                    -15263200
                );
                int glassCenterArgb = CosmeticMesh.mix(-4929822, -12630964, 0.5F);
                int glassArgb0 = CosmeticMesh.mix(-4929822, -12630964, Math.max(0.0F, Math.min(1.0F, 0.5F + (glassY0 - centerY) / 0.84F * 0.9F)));
                int glassArgb1 = CosmeticMesh.mix(-4929822, -12630964, Math.max(0.0F, Math.min(1.0F, 0.5F + (glassY1 - centerY) / 0.84F * 0.9F)));
                tri(
                    mesh,
                    centerX,
                    centerY,
                    glassZ + 0.03F,
                    0.0F,
                    0.0F,
                    1.0F,
                    glassCenterArgb,
                    glassX0,
                    glassY0,
                    glassZ + 0.03F,
                    0.0F,
                    0.0F,
                    1.0F,
                    glassArgb0,
                    glassX1,
                    glassY1,
                    glassZ + 0.03F,
                    0.0F,
                    0.0F,
                    1.0F,
                    glassArgb1
                );
            }
        }
    }

    public static void glowTubePair(CosmeticMesh mesh, float startX, float startY, float startZ, float endX, float endY, float endZ, float radius, int argb) {
        CosmeticMesh.Layer previousLayer = mesh.currentLayer();
        mesh.glow();

        for (int side : new int[]{1, -1}) {
            tube(mesh, side * startX, startY, startZ, side * endX, endY, endZ, radius, radius, 6, argb, true);
        }

        mesh.layer(previousLayer);
    }

    public static void headlightCavityPair(
        CosmeticMesh mesh,
        float innerX,
        float outerX,
        float innerTopY,
        float outerTopY,
        float innerBottomY,
        float outerBottomY,
        float innerZ,
        float outerZ,
        float depth
    ) {
        for (int side : new int[]{1, -1}) {
            float x0 = side * innerX;
            float x1 = side * outerX;
            float[][] frontCorners = new float[][]{{x0, innerTopY, innerZ}, {x1, outerTopY, outerZ}, {x1, outerBottomY, outerZ}, {x0, innerBottomY, innerZ}};
            float[][] rearCorners = new float[][]{
                {x0, innerTopY, innerZ + depth}, {x1, outerTopY, outerZ + depth}, {x1, outerBottomY, outerZ + depth}, {x0, innerBottomY, innerZ + depth}
            };
            hexUV(mesh, frontCorners, rearCorners, VehicleMaterialAtlas.METAL_UV, -16382198, -15263200, -16382198, -16382198, -16382198);
        }
    }

    public static void headlightGlassPair(
        CosmeticMesh mesh, float innerX, float outerX, float innerTopY, float outerTopY, float innerBottomY, float outerBottomY, float innerZ, float outerZ
    ) {
        CosmeticMesh.Layer previousLayer = mesh.currentLayer();
        mesh.translucent();

        for (int side : new int[]{1, -1}) {
            quadUV(
                mesh,
                side * innerX,
                innerTopY,
                innerZ,
                side * outerX,
                outerTopY,
                outerZ,
                side * outerX,
                outerBottomY,
                outerZ,
                side * innerX,
                innerBottomY,
                innerZ,
                side * 0.25F,
                -0.25F,
                -1.0F,
                VehicleMaterialAtlas.GLASS_UV,
                1490019071,
                1490019071,
                1490019071,
                1490019071
            );
        }

        mesh.layer(previousLayer);
    }

    public static void roundHeadlightUnit(CosmeticMesh mesh, float halfSpacing, float y, float z, float radius) {
        byte segments = 18;
        float ringRadius = radius * 0.78F;

        for (int housingSide : new int[]{1, -1}) {
            float housingX = housingSide * halfSpacing;

            for (int housingSegment = 0; housingSegment < segments; housingSegment++) {
                double housingAngle0 = housingSegment * Math.PI * 2.0 / segments;
                double housingAngle1 = (housingSegment + 1) * Math.PI * 2.0 / segments;
                float cos0 = (float)Math.cos(housingAngle0);
                float sin0 = (float)Math.sin(housingAngle0);
                float cos1 = (float)Math.cos(housingAngle1);
                float sin1 = (float)Math.sin(housingAngle1);
                quadUV(
                    mesh,
                    housingX + cos0 * radius,
                    y + sin0 * radius,
                    z + 0.15F,
                    housingX + cos1 * radius,
                    y + sin1 * radius,
                    z + 0.15F,
                    housingX + cos1 * (radius * 0.35F),
                    y + sin1 * (radius * 0.35F),
                    z + 1.45F,
                    housingX + cos0 * (radius * 0.35F),
                    y + sin0 * (radius * 0.35F),
                    z + 1.45F,
                    0.0F,
                    0.0F,
                    -1.0F,
                    VehicleMaterialAtlas.METAL_UV,
                    -9734518,
                    -9734518,
                    -13946821,
                    -13946821
                );
            }

            tube(mesh, housingX, y, z + 1.4F, housingX, y, z + 0.35F, radius * 0.4F, radius * 0.36F, 12, -9734518, true);
        }

        CosmeticMesh.Layer previousLayer = mesh.currentLayer();
        mesh.glow();

        for (int glowSide : new int[]{1, -1}) {
            float glowX = glowSide * halfSpacing;

            for (int ringSegment = 0; ringSegment < segments; ringSegment++) {
                double ringAngle0 = ringSegment * Math.PI * 2.0 / segments;
                double ringAngle1 = (ringSegment + 1) * Math.PI * 2.0 / segments;
                tube(
                    mesh,
                    glowX + (float)Math.cos(ringAngle0) * ringRadius,
                    y + (float)Math.sin(ringAngle0) * ringRadius,
                    z + 0.1F,
                    glowX + (float)Math.cos(ringAngle1) * ringRadius,
                    y + (float)Math.sin(ringAngle1) * ringRadius,
                    z + 0.1F,
                    0.2F,
                    0.2F,
                    5,
                    -525569,
                    false
                );
            }

            for (int projectorSegment = 0; projectorSegment < 12; projectorSegment++) {
                double projectorAngle0 = projectorSegment * Math.PI * 2.0 / 12.0;
                double projectorAngle1 = (projectorSegment + 1) * Math.PI * 2.0 / 12.0;
                float projectorRadius = radius * 0.28F;
                triUV(
                    mesh,
                    glowX,
                    y,
                    z + 0.28F,
                    0.0F,
                    0.0F,
                    -1.0F,
                    VehicleMaterialAtlas.WHITE_UV[0],
                    VehicleMaterialAtlas.WHITE_UV[1],
                    -3283713,
                    glowX + (float)Math.cos(projectorAngle0) * projectorRadius,
                    y + (float)Math.sin(projectorAngle0) * projectorRadius,
                    z + 0.28F,
                    0.0F,
                    0.0F,
                    -1.0F,
                    VehicleMaterialAtlas.WHITE_UV[2],
                    VehicleMaterialAtlas.WHITE_UV[1],
                    -525569,
                    glowX + (float)Math.cos(projectorAngle1) * projectorRadius,
                    y + (float)Math.sin(projectorAngle1) * projectorRadius,
                    z + 0.28F,
                    0.0F,
                    0.0F,
                    -1.0F,
                    VehicleMaterialAtlas.WHITE_UV[2],
                    VehicleMaterialAtlas.WHITE_UV[3],
                    -525569
                );
            }
        }

        mesh.translucent();

        for (int glassSide : new int[]{1, -1}) {
            float glassX = glassSide * halfSpacing;

            for (int glassSegment = 0; glassSegment < segments; glassSegment++) {
                double glassAngle0 = glassSegment * Math.PI * 2.0 / segments;
                double glassAngle1 = (glassSegment + 1) * Math.PI * 2.0 / segments;
                triUV(
                    mesh,
                    glassX,
                    y,
                    z - 0.12F,
                    0.0F,
                    0.0F,
                    -1.0F,
                    VehicleMaterialAtlas.GLASS_UV[0],
                    VehicleMaterialAtlas.GLASS_UV[1],
                    1389947135,
                    glassX + (float)Math.cos(glassAngle0) * radius,
                    y + (float)Math.sin(glassAngle0) * radius,
                    z + 0.05F,
                    0.0F,
                    0.0F,
                    -1.0F,
                    VehicleMaterialAtlas.GLASS_UV[2],
                    VehicleMaterialAtlas.GLASS_UV[1],
                    1389947135,
                    glassX + (float)Math.cos(glassAngle1) * radius,
                    y + (float)Math.sin(glassAngle1) * radius,
                    z + 0.05F,
                    0.0F,
                    0.0F,
                    -1.0F,
                    VehicleMaterialAtlas.GLASS_UV[2],
                    VehicleMaterialAtlas.GLASS_UV[3],
                    1389947135
                );
            }
        }

        mesh.layer(previousLayer);
    }

    public static void pillarStripPair(
        CosmeticMesh mesh,
        float startX,
        float startY,
        float startFrontZ,
        float startRearZ,
        float endX,
        float endY,
        float endFrontZ,
        float endRearZ,
        float width,
        int argb
    ) {
        for (int side : new int[]{1, -1}) {
            float[][] frontCorners = new float[][]{
                {side * (endX - width), endY, endFrontZ},
                {side * endX, endY, endFrontZ},
                {side * startX, startY, startFrontZ},
                {side * (startX - width), startY, startFrontZ}
            };
            float[][] rearCorners = new float[][]{
                {side * (endX - width), endY, endRearZ},
                {side * endX, endY, endRearZ},
                {side * startX, startY, startRearZ},
                {side * (startX - width), startY, startRearZ}
            };
            hexUV(mesh, frontCorners, rearCorners, VehicleMaterialAtlas.PAINT_UV, count359, argb, count363, argb, argb);
        }
    }

    public static void projectorEyePair(CosmeticMesh mesh, float halfSpacing, float y, float z, float radius, float normalZ) {
        for (int side : new int[]{1, -1}) {
            tube(mesh, side * halfSpacing, y, z - normalZ * 0.5F, side * halfSpacing, y, z + normalZ * 0.15F, radius, radius * 0.92F, 12, -9734518, false);
        }

        glowRingPair(mesh, halfSpacing, y, z + normalZ * 0.12F, 0.01F, radius * 0.62F, 10, normalZ, -3283713);
    }

    public static void wrapTaillightCorner(CosmeticMesh mesh, float innerX, float outerX, float topY, float bottomY, float rearZ, float sideZ, int argb) {
        CosmeticMesh.Layer previousLayer = mesh.currentLayer();
        mesh.glow();

        for (int side : new int[]{1, -1}) {
            quadUV(
                mesh,
                side * innerX,
                topY,
                rearZ,
                side * outerX,
                topY,
                rearZ - 0.25F,
                side * outerX,
                bottomY,
                rearZ - 0.25F,
                side * innerX,
                bottomY,
                rearZ,
                0.0F,
                0.0F,
                1.0F,
                VehicleMaterialAtlas.WHITE_UV,
                argb,
                argb,
                argb,
                argb
            );
            quadUV(
                mesh,
                side * outerX,
                topY,
                rearZ - 0.25F,
                side * (outerX + 0.45F),
                topY,
                sideZ,
                side * (outerX + 0.45F),
                bottomY,
                sideZ,
                side * outerX,
                bottomY,
                rearZ - 0.25F,
                side,
                0.0F,
                0.25F,
                VehicleMaterialAtlas.WHITE_UV,
                argb,
                argb,
                argb,
                argb
            );
        }

        mesh.layer(previousLayer);
    }

    public static void windowBeltTrim(CosmeticMesh mesh, float startX, float startY, float startZ, float endX, float endY, float endZ, int argb) {
        for (int side : new int[]{1, -1}) {
            tube(mesh, side * startX, startY, startZ, side * endX, endY, endZ, 0.26F, 0.26F, 6, argb, true);
        }
    }

    public static void panelSeams(CosmeticMesh mesh, float halfWidth, float topY, float bottomY, float[] seamPositionsZ, float sidePanelZ, float sidePanelY) {
        for (int side : new int[]{1, -1}) {
            float seamX = side * (halfWidth + 0.06F);

            for (float seamZ : seamPositionsZ) {
                box(mesh, seamX - 0.08F, topY, seamZ - 0.14F, seamX + 0.08F, bottomY, seamZ + 0.14F, -16382198);
            }
        }

        float sidePanelX = -(halfWidth + 0.08F);
        box(mesh, sidePanelX - 0.08F, sidePanelY - 1.55F, sidePanelZ - 1.9F, sidePanelX + 0.08F, sidePanelY + 1.55F, sidePanelZ + 1.9F, -16382198);
        box(mesh, sidePanelX - 0.1F, sidePanelY - 1.38F, sidePanelZ - 1.72F, sidePanelX + 0.06F, sidePanelY + 1.38F, sidePanelZ + 1.72F, count361);
    }

    public static void underbodyChassis(CosmeticMesh mesh, float halfWidth, float y, float frontAxleZ, float rearAxleZ, float halfTrackWidth) {
        box(mesh, -halfWidth, y - 0.5F, frontAxleZ + 4.0F, halfWidth, y + 0.35F, rearAxleZ - 4.0F, -16382198);

        for (float axleZ : new float[]{frontAxleZ, rearAxleZ}) {
            tube(mesh, -halfTrackWidth + 1.5F, y - 1.2F, axleZ, halfTrackWidth - 1.5F, y - 1.2F, axleZ, 0.55F, 0.55F, 6, -13946821, false);
            tube(mesh, -halfTrackWidth + 1.8F, y - 0.6F, axleZ + 1.4F, halfTrackWidth - 1.8F, y - 0.6F, axleZ + 1.4F, 0.38F, 0.38F, 6, -15263200, false);
        }

        boxUV(mesh, -2.6F, y - 2.4F, rearAxleZ - 2.2F, 2.6F, y + 0.1F, rearAxleZ + 2.2F, VehicleMaterialAtlas.METAL_UV, -13946821, -15263200, -15263200);

        for (int side : new int[]{1, -1}) {
            tube(mesh, side * 2.2F, y + 0.1F, frontAxleZ + 5.0F, side * 2.2F, y + 0.1F, rearAxleZ - 4.5F, 0.52F, 0.52F, 6, -9734518, false);
            boxUV(
                mesh,
                side * 4.2F,
                y - 1.5F,
                rearAxleZ + 3.0F,
                side * 8.4F,
                y + 0.4F,
                rearAxleZ + 11.0F,
                VehicleMaterialAtlas.METAL_UV,
                -9734518,
                -13946821,
                -15263200
            );
        }
    }

    static {
        paint(VehicleMaterialAtlas.Paint.OBSIDIAN);
        String[] strings = new String[]{
            "#..# ### .### #..# ### ### #.#",
            "##.# .#. #... #..# .#. .#. #.#",
            "#.## .#. #.## #### .#. .#. .#.",
            "#..# .#. #..# #..# .#. .#. #.#",
            "#..# ### .##. #..# .#. ### #.#"
        };
        licensePlateGlyphRows = strings;
    }

    public record Cabin(float z, float beltW, float beltY, float railW, float railY, float crownY) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this, VehicleGeometryHelpers.Cabin.class, "z;beltW;beltY;railW;railY;crownY", "1:z\n1:beltW\n1:beltY\n1:railW\n1:railY\n1:crownY"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this, VehicleGeometryHelpers.Cabin.class, "z;beltW;beltY;railW;railY;crownY", "1:z\n1:beltW\n1:beltY\n1:railW\n1:railY\n1:crownY"
            );
        }

        @Override
        public final boolean equals(Object other) {
            return RecordSupport.equals(
                this, other, VehicleGeometryHelpers.Cabin.class, "z;beltW;beltY;railW;railY;crownY", "1:z\n1:beltW\n1:beltY\n1:railW\n1:railY\n1:crownY"
            );
        }

        public static float readZ2(VehicleGeometryHelpers.Cabin cabin) {
            return cabin.z;
        }

        public static float readBeltW(VehicleGeometryHelpers.Cabin cabin) {
            return cabin.beltW;
        }

        public static float readBeltY(VehicleGeometryHelpers.Cabin cabin) {
            return cabin.beltY;
        }

        public static float readRailW(VehicleGeometryHelpers.Cabin cabin) {
            return cabin.railW;
        }

        public static float readRailY(VehicleGeometryHelpers.Cabin cabin) {
            return cabin.railY;
        }

        public static float readCrownY(VehicleGeometryHelpers.Cabin cabin) {
            return cabin.crownY;
        }
    }

    public record Section(float z, float planCurve, float[] hw, float[] y, int[] col) {
        public static VehicleGeometryHelpers.Section of(float z, float[] hw, float[] y, int[] col) {
            return new VehicleGeometryHelpers.Section(z, 0.0F, hw, y, col);
        }

        public static VehicleGeometryHelpers.Section of(float z, float planCurve, float[] hw, float[] y, int[] col) {
            return new VehicleGeometryHelpers.Section(z, planCurve, hw, y, col);
        }

        public float zAt(int index) {
            if (this.planCurve == 0.0F) {
                return this.z;
            }

            float maximumHalfWidth = 0.001F;

            for (float halfWidth : this.hw) {
                if (halfWidth > maximumHalfWidth) {
                    maximumHalfWidth = halfWidth;
                }
            }

            float widthFraction = this.hw[index] / maximumHalfWidth;
            return this.z + this.planCurve * widthFraction * widthFraction;
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, VehicleGeometryHelpers.Section.class, "z;planCurve;hw;y;col", "1:z\n1:planCurve\n1:hw\n1:y\n1:col");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, VehicleGeometryHelpers.Section.class, "z;planCurve;hw;y;col", "1:z\n1:planCurve\n1:hw\n1:y\n1:col");
        }

        @Override
        public final boolean equals(Object other) {
            return RecordSupport.equals(this, other, VehicleGeometryHelpers.Section.class, "z;planCurve;hw;y;col", "1:z\n1:planCurve\n1:hw\n1:y\n1:col");
        }

        public static float[] readHw(VehicleGeometryHelpers.Section section) {
            return section.hw;
        }

        public static float readZ(VehicleGeometryHelpers.Section section) {
            return section.z;
        }

        public static float readPlanCurve(VehicleGeometryHelpers.Section section) {
            return section.planCurve;
        }

        public static float[] readY(VehicleGeometryHelpers.Section section) {
            return section.y;
        }

        public static int[] readCol(VehicleGeometryHelpers.Section section) {
            return section.col;
        }
    }

    public enum WheelStyle {
        AMG_CROSS,
        BMW_Y,
        AMG_TURBINE,
        LAMBO_CENTERLOCK;

        private static VehicleGeometryHelpers.WheelStyle[] $values() {
            return new VehicleGeometryHelpers.WheelStyle[]{AMG_CROSS, BMW_Y, AMG_TURBINE, LAMBO_CENTERLOCK};
        }
    }
}
