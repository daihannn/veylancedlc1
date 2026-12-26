package ru.veylance.client.util;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;

public final class BlockEspMesh {
    public static final int MAX_BORDER_LEVEL = 15;
    private static final float SHAPE_EPSILON = 1.0E-4F;
    private static final int[] firstTangentAxis;
    private static final int[] secondTangentAxis;
    private static final int[][] neighborOffsets;
    public final float[] positions;
    public final float[] uvs;
    public final int[] colors;
    public final byte[] faceDirections;
    public final int vertexCount;
    public final int[] blockVertexOffsets;
    public final int[] groupByBlock;
    public final List groups;
    public final int originX;
    public final int originY;
    public final int originZ;

    private BlockEspMesh(float[] floats, float[] floats2, int[] ints, byte[] bytes, int i, int[] ints2, int[] ints3, List list, int i2, int i3, int i4) {
        this.positions = floats;
        this.uvs = floats2;
        this.colors = ints;
        this.faceDirections = bytes;
        this.vertexCount = i;
        this.blockVertexOffsets = ints2;
        this.groupByBlock = ints3;
        this.groups = list;
        this.originX = i2;
        this.originY = i3;
        this.originZ = i4;
    }

    public static BlockEspMesh build(
        long[] blockPositions, int[] kinds, float[] shapeBounds, float[] padding, int[] kindColors, int borderLevel, int originX, int originY, int originZ
    ) {
        int length = blockPositions.length;
        int i15 = Math.max(0, Math.min(15, borderLevel));
        Long2IntOpenHashMap long2IntOpenHashMap = new Long2IntOpenHashMap(Math.max(16, length * 2));
        long2IntOpenHashMap.defaultReturnValue(-1);

        for (int i = 0; i < length; i++) {
            long2IntOpenHashMap.put(blockPositions[i], i);
        }

        int[] obj4 = new int[length * 6];
        int[] ints = new int[length];
        int i2 = 0;

        for (int i3 = 0; i3 < length; i3++) {
            int x = BlockPos.getX(blockPositions[i3]);
            int y = BlockPos.getY(blockPositions[i3]);
            int z = BlockPos.getZ(blockPositions[i3]);

            for (int i4 = 0; i4 < 6; i4++) {
                int obj = long2IntOpenHashMap.get(
                    BlockPos.asLong(x + neighborOffsets[i4][0], y + neighborOffsets[i4][1], z + neighborOffsets[i4][2])
                );
                obj4[i3 * 6 + i4] = obj;
                if (obj >= 0 && kinds[obj] == kinds[i3] && touchingShapes(shapeBounds, i3, obj, i4)) {
                    ints[i3] |= 1 << i4;
                }
            }

            i2 += 6 - Integer.bitCount(ints[i3]);
        }

        float[] obj5 = new float[i2 * 12];
        float[] floats3 = new float[i2 * 8];
        int[] ints2 = new int[i2 * 4];
        byte[] bytes = new byte[i2];
        int[] ints3 = new int[length + 1];
        float[] floats4 = new float[3];
        float[] floats = new float[3];
        float[] floats2 = new float[3];
        int i5 = 0;

        for (int i6 = 0; i6 < length; i6++) {
            ints3[i6] = i5;
            float f = BlockPos.getX(blockPositions[i6]) - originX;
            float f2 = BlockPos.getY(blockPositions[i6]) - originY;
            float f3 = BlockPos.getZ(blockPositions[i6]) - originZ;

            for (int i7 = 0; i7 < 3; i7++) {
                floats4[i7] = shapeBounds[i6 * 6 + i7] - ((ints[i6] >> i7 * 2 & 1) == 0 ? padding[i6] : 0.0F);
                floats[i7] = shapeBounds[i6 * 6 + 3 + i7] + ((ints[i6] >> i7 * 2 + 1 & 1) == 0 ? padding[i6] : 0.0F);
            }

            int obj7 = 0xFF000000 | kindColors[kinds[i6]] & 16777215;

            for (int i8 = 0; i8 < 6; i8++) {
                if ((ints[i6] >> i8 & 1) == 0) {
                    int obj2 = i8 >> 1;
                    int i9 = firstTangentAxis[obj2];
                    int i10 = secondTangentAxis[obj2];
                    int i11 = computeIndex162(ints, obj4, i6, i8, i9 * 2) | computeIndex162(ints, obj4, i6, i8, i9 * 2 + 1) << 1 | i15 << 2;
                    int i12 = computeIndex162(ints, obj4, i6, i8, i10 * 2) | computeIndex162(ints, obj4, i6, i8, i10 * 2 + 1) << 1;
                    floats2[obj2] = (i8 & 1) != 0 ? floats[obj2] : floats4[obj2];
                    bytes[i5 / 4] = (byte)i8;

                    for (int i13 = 0; i13 < 4; i13++) {
                        int obj3 = i13 != 1 && i13 != 2 ? 0 : 1;
                        int i14 = i13 >= 2 ? 1 : 0;
                        floats2[i9] = obj3 == 0 ? floats4[i9] : floats[i9];
                        floats2[i10] = i14 == 0 ? floats4[i10] : floats[i10];
                        obj5[i5 * 3] = f + floats2[0];
                        obj5[i5 * 3 + 1] = f2 + floats2[1];
                        obj5[i5 * 3 + 2] = f3 + floats2[2];
                        floats3[i5 * 2] = 4 * i11 + 1 + obj3;
                        floats3[i5 * 2 + 1] = 4 * i12 + 1 + i14;
                        ints2[i5++] = obj7;
                    }
                }
            }
        }

        ints3[length] = i5;
        int[] ints4 = new int[length];
        int i16 = 0;

        while (i16 < length) {
            ints4[i16] = i16++;
        }

        for (int i17 = 0; i17 < length; i17++) {
            for (byte b = 1; b < 6; b = (byte)(b + 2)) {
                if ((ints[i17] >> b & 1) != 0) {
                    process366(ints4, i17, obj4[i17 * 6 + b]);
                }
            }
        }

        int[] obj6 = new int[length];
        int[] ints5 = new int[length];
        Arrays.fill(ints5, -1);
        ArrayList list = new ArrayList();
        ArrayList list2 = new ArrayList();

        for (int i18 = 0; i18 < length; i18++) {
            int obj9 = computeIndex163(ints4, i18);
            if (ints5[obj9] < 0) {
                ints5[obj9] = list.size();
                list.add(new double[]{Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE});
                list2.add(new int[]{kinds[i18], 0, i18});
            }

            int obj10 = ints5[obj9];
            obj6[i18] = obj10;
            ((int[])list2.get(obj10))[1]++;
            double[] doubles = (double[])list.get(obj10);
            double x2 = BlockPos.getX(blockPositions[i18]);
            double y2 = BlockPos.getY(blockPositions[i18]);
            double z2 = BlockPos.getZ(blockPositions[i18]);
            doubles[0] = Math.min(doubles[0], x2 + shapeBounds[i18 * 6]);
            doubles[1] = Math.min(doubles[1], y2 + shapeBounds[i18 * 6 + 1]);
            doubles[2] = Math.min(doubles[2], z2 + shapeBounds[i18 * 6 + 2]);
            doubles[3] = Math.max(doubles[3], x2 + shapeBounds[i18 * 6 + 3]);
            doubles[4] = Math.max(doubles[4], y2 + shapeBounds[i18 * 6 + 4]);
            doubles[5] = Math.max(doubles[5], z2 + shapeBounds[i18 * 6 + 5]);
        }

        ArrayList obj8 = new ArrayList(list.size());

        for (int i19 = 0; i19 < list.size(); i19++) {
            double[] obj11 = (double[])list.get(i19);
            int[] ints6 = (int[])list2.get(i19);
            obj8.add(new BlockEspMesh.Group(ints6[0], ints6[1], ints6[2], obj11[0], obj11[1], obj11[2], obj11[3], obj11[4], obj11[5]));
        }

        return new BlockEspMesh(obj5, floats3, ints2, bytes, i5, ints3, obj6, List.copyOf(obj8), originX, originY, originZ);
    }

    public boolean isFaceToward(int faceIndex, double cameraX, double cameraY, double cameraZ) {
        byte obj = this.faceDirections[faceIndex];
        int i = obj >> 1;
        double d = this.positions[faceIndex * 12 + i];
        double d2 = i == 0 ? cameraX : (i == 1 ? cameraY : cameraZ);
        return (obj & 1) != 0 ? d2 > d : d2 < d;
    }

    public static int box(
        float[] positions,
        float[] uvs,
        int[] colors,
        int firstVertex,
        double minX,
        double minY,
        double minZ,
        double maxX,
        double maxY,
        double maxZ,
        int borderLevel,
        int argb
    ) {
        double[] obj = new double[]{minX, minY, minZ};
        double[] doubles = new double[]{maxX, maxY, maxZ};
        double[] doubles2 = new double[3];
        int i = 3 | Math.max(0, Math.min(15, borderLevel)) << 2;

        for (int i2 = 0; i2 < 6; i2++) {
            int obj2 = i2 >> 1;
            int i3 = firstTangentAxis[obj2];
            int i4 = secondTangentAxis[obj2];
            doubles2[obj2] = (i2 & 1) != 0 ? doubles[obj2] : obj[obj2];

            for (int i5 = 0; i5 < 4; i5++) {
                int obj3 = i5 != 1 && i5 != 2 ? 0 : 1;
                int i6 = i5 >= 2 ? 1 : 0;
                doubles2[i3] = obj3 == 0 ? obj[i3] : doubles[i3];
                doubles2[i4] = i6 == 0 ? obj[i4] : doubles[i4];
                positions[firstVertex * 3] = (float)doubles2[0];
                positions[firstVertex * 3 + 1] = (float)doubles2[1];
                positions[firstVertex * 3 + 2] = (float)doubles2[2];
                uvs[firstVertex * 2] = 4 * i + 1 + obj3;
                uvs[firstVertex * 2 + 1] = 13 + i6;
                colors[firstVertex++] = argb;
            }
        }

        return firstVertex;
    }

    private static int computeIndex162(int[] ints, int[] ints2, int i, int i2, int i3) {
        if ((ints[i] >> i3 & 1) == 0) {
            return 1;
        }

        int obj = ints2[i * 6 + i3];
        return (ints[obj] >> i2 & 1) != 0 ? 1 : 0;
    }

    private static boolean touchingShapes(float[] shapeBounds, int blockIndex, int neighborIndex, int direction) {
        int obj = direction >> 1;
        boolean flag = (direction & 1) != 0;
        float f = shapeBounds[blockIndex * 6 + obj];
        float f2 = shapeBounds[blockIndex * 6 + 3 + obj];
        float f3 = shapeBounds[neighborIndex * 6 + obj];
        float f4 = shapeBounds[neighborIndex * 6 + 3 + obj];
        if (flag ? !(f2 < 0.9999F) && !(f3 > 1.0E-4F) : !(f > 1.0E-4F) && !(f4 < 0.9999F)) {
            for (int i = 0; i < 3; i++) {
                if (i != obj
                    && (
                        Math.abs(shapeBounds[blockIndex * 6 + i] - shapeBounds[neighborIndex * 6 + i]) > 1.0E-4F
                            || Math.abs(shapeBounds[blockIndex * 6 + 3 + i] - shapeBounds[neighborIndex * 6 + 3 + i]) > 1.0E-4F
                    )) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    private static int computeIndex163(int[] ints, int i) {
        while (ints[i] != i) {
            ints[i] = ints[ints[i]];
            i = ints[i];
        }

        return i;
    }

    private static void process366(int[] ints, int i, int i2) {
        int obj = computeIndex163(ints, i);
        int i3 = computeIndex163(ints, i2);
        if (obj != i3) {
            ints[Math.max(obj, i3)] = Math.min(obj, i3);
        }
    }

    static {
        int[] firstTangentAxis2 = new int[]{2, 0, 0};
        firstTangentAxis = firstTangentAxis2;
        int[] secondTangentAxis2 = new int[]{1, 2, 1};
        secondTangentAxis = secondTangentAxis2;
        int[][] neighborOffsets2 = new int[6][];
        int[] ints = new int[]{-1, 0, 0};
        ((Object[])neighborOffsets2)[0] = ints;
        int[] ints2 = new int[]{1, 0, 0};
        ((Object[])neighborOffsets2)[1] = ints2;
        int[] ints3 = new int[]{0, -1, 0};
        ((Object[])neighborOffsets2)[2] = ints3;
        int[] ints4 = new int[]{0, 1, 0};
        ((Object[])neighborOffsets2)[3] = ints4;
        int[] ints5 = new int[]{0, 0, -1};
        ((Object[])neighborOffsets2)[4] = ints5;
        int[] ints6 = new int[]{0, 0, 1};
        ((Object[])neighborOffsets2)[5] = ints6;
        neighborOffsets = neighborOffsets2;
    }

    public record Group(int kind, int count, int first, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        public double centerX() {
            return (this.minX + this.maxX) / 2.0;
        }

        public double centerY() {
            return (this.minY + this.maxY) / 2.0;
        }

        public double centerZ() {
            return (this.minZ + this.maxZ) / 2.0;
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                BlockEspMesh.Group.class,
                "kind;count;first;minX;minY;minZ;maxX;maxY;maxZ",
                "1:kind\n1:count\n1:first\n1:minX\n1:minY\n1:minZ\n1:maxX\n1:maxY\n1:maxZ"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                BlockEspMesh.Group.class,
                "kind;count;first;minX;minY;minZ;maxX;maxY;maxZ",
                "1:kind\n1:count\n1:first\n1:minX\n1:minY\n1:minZ\n1:maxX\n1:maxY\n1:maxZ"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                BlockEspMesh.Group.class,
                "kind;count;first;minX;minY;minZ;maxX;maxY;maxZ",
                "1:kind\n1:count\n1:first\n1:minX\n1:minY\n1:minZ\n1:maxX\n1:maxY\n1:maxZ"
            );
        }
    }
}
