package ru.veylance.client.cosmetic;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.joml.Matrix4f;
import ru.veylance.client.util.RecordSupport;

public final class KnifeBladeLayout {
    private static final String RIGHT_HAND_BONE = "righthand_pos";
    private static final String LEFT_HAND_BONE = "lefthand_pos";
    private static final Map BLADE_RULES_BY_KNIFE;

    private KnifeBladeLayout() {
    }

    public static float luma(int argb) {
        return (0.2126F * (argb >> 16 & 0xFF) + 0.7152F * (argb >> 8 & 0xFF) + 0.0722F * (argb & 0xFF)) / 255.0F;
    }

    public static int average(BedrockModel.Quad quad, int[] pixels, int textureWidth, int textureHeight) {
        float obj = Math.min(Math.min(quad.u(0), quad.u(1)), Math.min(quad.u(2), quad.u(3)));
        float f = Math.max(Math.max(quad.u(0), quad.u(1)), Math.max(quad.u(2), quad.u(3)));
        float f2 = Math.min(Math.min(quad.v(0), quad.v(1)), Math.min(quad.v(2), quad.v(3)));
        float f3 = Math.max(Math.max(quad.v(0), quad.v(1)), Math.max(quad.v(2), quad.v(3)));
        int i = clampTexel((int)Math.floor(obj * textureWidth + 0.01F), textureWidth);
        int i2 = clampTexel((int)Math.ceil(f * textureWidth - 0.01F) - 1, textureWidth);
        int i3 = clampTexel((int)Math.floor(f2 * textureHeight + 0.01F), textureHeight);
        int i4 = clampTexel((int)Math.ceil(f3 * textureHeight - 0.01F) - 1, textureHeight);
        if (i2 < i) {
            i2 = i;
        }

        if (i4 < i3) {
            i4 = i3;
        }

        long obj2 = 0L;
        long l = 0L;
        long l2 = 0L;
        long l3 = 0L;
        long l4 = 0L;

        for (int i5 = i3; i5 <= i4; i5++) {
            for (int i6 = i; i6 <= i2; i6++) {
                int obj3 = pixels[i5 * textureWidth + i6];
                int i7 = obj3 >>> 24;
                if (i7 != 0) {
                    obj2 += i7;
                    l += obj3 >> 16 & 0xFF;
                    l2 += obj3 >> 8 & 0xFF;
                    l3 += obj3 & 0xFF;
                    l4++;
                }
            }
        }

        return l4 == 0L ? 0 : (int)(obj2 / l4) << 24 | (int)(l / l4) << 16 | (int)(l2 / l4) << 8 | (int)(l3 / l4);
    }

    private static int clampTexel(int coordinate, int extent) {
        return Math.max(0, Math.min(extent - 1, coordinate));
    }

    public static float[] axes(BedrockModel model, Matrix4f[] pose) {
        return principalAxes(collectCorners(model, pose), null);
    }

    private static float[] collectCorners(BedrockModel model, Matrix4f[] pose) {
        float[] obj = new float[model.quadCount() * 12];
        Arrays.fill(obj, Float.NaN);
        model.emitAll(pose, new Matrix4f(), makeSink6(obj));
        return obj;
    }

    private static float[] principalAxes(float[] corners, boolean[] faceMask) {
        double[] obj = new double[3];
        double[] doubles = new double[9];
        long l = 0L;

        for (int i = 0; i < corners.length; i += 3) {
            if (!Float.isNaN(corners[i]) && (faceMask == null || faceMask[i / 12])) {
                obj[0] += corners[i];
                obj[1] += corners[i + 1];
                obj[2] += corners[i + 2];
                l++;
            }
        }

        if (l == 0L) {
            return new float[]{1.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F};
        }

        double obj3 = obj[0] / l;
        double d = obj[1] / l;
        double d2 = obj[2] / l;

        for (int i2 = 0; i2 < corners.length; i2 += 3) {
            if (!Float.isNaN(corners[i2]) && (faceMask == null || faceMask[i2 / 12])) {
                double obj2 = corners[i2] - obj3;
                double d3 = corners[i2 + 1] - d;
                double d4 = corners[i2 + 2] - d2;
                doubles[0] += obj2 * obj2;
                doubles[1] += obj2 * d3;
                doubles[2] += obj2 * d4;
                doubles[4] += d3 * d3;
                doubles[5] += d3 * d4;
                doubles[8] += d4 * d4;
            }
        }

        doubles[3] = doubles[1];
        doubles[6] = doubles[2];
        doubles[7] = doubles[5];
        double[] doubles2 = dominantEigenvector(doubles, new double[]{1.0, 0.3, 0.2});
        double d5 = quadraticForm(doubles, doubles2);
        double[] doubles3 = (double[])doubles.clone();

        for (int i3 = 0; i3 < 3; i3++) {
            for (int i4 = 0; i4 < 3; i4++) {
                doubles3[i3 * 3 + i4] = doubles3[i3 * 3 + i4] - d5 * doubles2[i3] * doubles2[i4];
            }
        }

        double[] obj4 = dominantEigenvector(doubles3, Math.abs(doubles2[1]) < 0.9 ? new double[]{0.0, 1.0, 0.0} : new double[]{1.0, 0.0, 0.0});
        return new float[]{
            (float)doubles2[0], (float)doubles2[1], (float)doubles2[2], (float)obj4[0], (float)obj4[1], (float)obj4[2], (float)obj3, (float)d, (float)d2
        };
    }

    private static double[] dominantEigenvector(double[] matrix, double[] seed) {
        double[] obj = (double[])seed.clone();

        for (int i = 0; i < 64; i++) {
            double[] obj2 = new double[]{
                matrix[0] * obj[0] + matrix[1] * obj[1] + matrix[2] * obj[2],
                matrix[3] * obj[0] + matrix[4] * obj[1] + matrix[5] * obj[2],
                matrix[6] * obj[0] + matrix[7] * obj[1] + matrix[8] * obj[2]
            };
            double d = Math.sqrt(obj2[0] * obj2[0] + obj2[1] * obj2[1] + obj2[2] * obj2[2]);
            if (d < 1.0E-12) {
                return obj;
            }

            obj = new double[]{obj2[0] / d, obj2[1] / d, obj2[2] / d};
        }

        return obj;
    }

    private static double quadraticForm(double[] matrix, double[] vector) {
        return vector[0] * (matrix[0] * vector[0] + matrix[1] * vector[1] + matrix[2] * vector[2])
            + vector[1] * (matrix[3] * vector[0] + matrix[4] * vector[1] + matrix[5] * vector[2])
            + vector[2] * (matrix[6] * vector[0] + matrix[7] * vector[1] + matrix[8] * vector[2]);
    }

    private static float projectPrimary(float[] corners, int vertexOffset, float[] axes) {
        return (corners[vertexOffset] - axes[6]) * axes[0] + (corners[vertexOffset + 1] - axes[7]) * axes[1] + (corners[vertexOffset + 2] - axes[8]) * axes[2];
    }

    private static float projectSecondary(float[] corners, int vertexOffset, float[] axes) {
        return (corners[vertexOffset] - axes[6]) * axes[3] + (corners[vertexOffset + 1] - axes[7]) * axes[4] + (corners[vertexOffset + 2] - axes[8]) * axes[5];
    }

    public static KnifeBladeLayout.Layout layout(String knifeId, BedrockModel model, int[] pixels, int textureWidth, int textureHeight) {
        KnifeBladeLayout.Layout layout = new KnifeBladeLayout.Layout(model.quadCount());
        Arrays.fill(layout.faceColors, -1);
        List list = (List)BLADE_RULES_BY_KNIFE.get(knifeId);
        if (list == null) {
            return layout;
        }

        Matrix4f[] obj = model.newPoseArray();
        model.samplePose(obj, null, 0.0F, null, 0.0F, 0.0F);
        float[] floats = collectCorners(model, obj);
        int[] ints = new int[model.quadCount()];
        String[] strings = new String[model.quadCount()];

        for (BedrockModel.Bone bone : (Iterable<BedrockModel.Bone>)(Object)(model.bones)) {
            if (bone.visible) {
                Iterator obj2 = bone.cubes.iterator();

                while (obj2.hasNext()) {
                    for (BedrockModel.Quad quad : (Iterable<BedrockModel.Quad>)(Object)((BedrockModel.Cube)obj2.next()).quads) {
                        strings[quad.quadId] = bone.name;
                        ints[quad.quadId] = average(quad, pixels, textureWidth, textureHeight);
                    }
                }
            }
        }

        for (KnifeBladeLayout.Blade blade : (Iterable<KnifeBladeLayout.Blade>)(Object)(list)) {
            boolean[] obj7 = new boolean[model.quadCount()];
            boolean[] flags2 = new boolean[model.quadCount()];

            for (int i9 = 0; i9 < obj7.length; i9++) {
                obj7[i9] = strings[i9] != null
                    && !Float.isNaN(floats[i9 * 12])
                    && (blade.whole().contains(strings[i9]) || blade.mixed().contains(strings[i9]));
            }

            float[] obj8 = principalAxes(floats, obj7);
            float f3 = 0.0F;
            int i = model.findBoneIndex(blade.hand());
            if (!blade.grip().isEmpty() || !blade.whole().isEmpty() && !blade.mixed().isEmpty()) {
                boolean obj9 = !blade.grip().isEmpty();
                boolean[] flags = new boolean[obj7.length];

                for (int i2 = 0; i2 < obj7.length; i2++) {
                    flags[i2] = strings[i2] != null && !Float.isNaN(floats[i2 * 12]) && (obj9 ? blade.grip() : blade.whole()).contains(strings[i2]);
                }

                float[] obj10 = principalAxes(floats, flags);
                f3 = (obj10[6] - obj8[6]) * obj8[0] + (obj10[7] - obj8[7]) * obj8[1] + (obj10[8] - obj8[8]) * obj8[2];
                if (!obj9) {
                    f3 = -f3;
                }
            } else if (i >= 0) {
                Matrix4f obj3 = model.bonePivotTransform(obj, i);
                f3 = (obj3.m30() - obj8[6]) * obj8[0] + (obj3.m31() - obj8[7]) * obj8[1] + (obj3.m32() - obj8[8]) * obj8[2];
            }

            if (f3 > 0.0F) {
                for (int i10 = 0; i10 < 3; i10++) {
                    obj8[i10] = -obj8[i10];
                }
            }

            float maxValue = Float.MAX_VALUE;
            float f4 = -Float.MAX_VALUE;

            for (int i11 = 0; i11 < obj7.length; i11++) {
                if (obj7[i11]) {
                    for (int i3 = 0; i3 < 4; i3++) {
                        float obj4 = projectPrimary(floats, i11 * 12 + i3 * 3, obj8);
                        maxValue = Math.min(maxValue, obj4);
                        f4 = Math.max(f4, obj4);
                    }
                }
            }

            float obj11 = Math.max(0.001F, f4 - maxValue);
            boolean flag = false;

            for (int i12 = 0; i12 < obj7.length; i12++) {
                if (obj7[i12] && ints[i12] >>> 24 != 0) {
                    if (blade.mixed().contains(strings[i12])) {
                        float obj5 = 0.0F;

                        for (int i4 = 0; i4 < 4; i4++) {
                            obj5 += projectPrimary(floats, i12 * 12 + i4 * 3, obj8) / 4.0F;
                        }

                        if ((obj5 - maxValue) / obj11 < blade.from()) {
                            continue;
                        }
                    }

                    flags2[i12] = true;
                    flag = true;
                }
            }

            if (flag) {
                float[] obj12 = principalAxes(floats, flags2);
                if (obj12[0] * obj8[0] + obj12[1] * obj8[1] + obj12[2] * obj8[2] < 0.0F) {
                    for (int i13 = 0; i13 < 3; i13++) {
                        obj12[i13] = -obj12[i13];
                    }
                }

                float maxValue2 = Float.MAX_VALUE;
                float f5 = -Float.MAX_VALUE;
                float maxValue3 = Float.MAX_VALUE;
                float f = -Float.MAX_VALUE;
                double d = 0.0;
                int i5 = 0;

                for (int i6 = 0; i6 < flags2.length; i6++) {
                    if (flags2[i6]) {
                        for (int i7 = 0; i7 < 4; i7++) {
                            float obj6 = projectPrimary(floats, i6 * 12 + i7 * 3, obj12);
                            float f2 = projectSecondary(floats, i6 * 12 + i7 * 3, obj12);
                            maxValue2 = Math.min(maxValue2, obj6);
                            f5 = Math.max(f5, obj6);
                            maxValue3 = Math.min(maxValue3, f2);
                            f = Math.max(f, f2);
                        }

                        d += luma(ints[i6]);
                        i5++;
                    }
                }

                float obj13 = (float)(d / i5);
                float f6 = Math.max(0.001F, f5 - maxValue2);
                float f7 = Math.max(0.001F, f - maxValue3);

                for (int i14 = 0; i14 < flags2.length; i14++) {
                    if (flags2[i14]) {
                        layout.skinFaces[i14] = true;

                        for (int i8 = 0; i8 < 4; i8++) {
                            layout.skinUvs[i14 * 8 + i8 * 2] = (projectPrimary(floats, i14 * 12 + i8 * 3, obj12) - maxValue2) / f6;
                            layout.skinUvs[i14 * 8 + i8 * 2 + 1] = (projectSecondary(floats, i14 * 12 + i8 * 3, obj12) - maxValue3) / f7;
                        }

                        int obj14 = Math.round(Math.max(0.7F, Math.min(1.0F, 0.92F + (luma(ints[i14]) - obj13) * 0.6F)) * 255.0F);
                        layout.faceColors[i14] = 0xFF000000 | obj14 << 16 | obj14 << 8 | obj14;
                    }
                }
            }
        }

        return layout;
    }

    private static void lmb_corners_0(
        float[] floats, BedrockModel.Quad quad, int i, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8
    ) {
        int obj = quad.quadId * 12 + i * 3;
        floats[obj] = f;
        floats[obj + 1] = f2;
        floats[obj + 2] = f3;
    }

    public static BedrockModel.Sink makeSink6(float[] floats) {
        return (_p0, _p1, _p2, _p3, _p4, _p5, _p6, _p7, _p8, _p9) -> { KnifeBladeLayout.writeValue456(floats, _p0, _p1, _p2, _p3, _p4, _p5, _p6, _p7, _p8, _p9); };
    }

    public static void writeValue456(
        float[] floats, BedrockModel.Quad quad, int i, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8
    ) {
        lmb_corners_0(floats, quad, i, f, f2, f3, f4, f5, f6, f7, f8);
    }

    static {
        Set obj = Set.of();
        Set set = Set.of("weapon");
        List list = List.of(new KnifeBladeLayout.Blade("righthand_pos", obj, set, 0.5F));
        Set set2 = Set.of("blade2");
        Set set3 = Set.of();
        List list2 = List.of(new KnifeBladeLayout.Blade("righthand_pos", set2, set3, 0.0F));
        Set set4 = Set.of("blade");
        Set set5 = Set.of();
        List list3 = List.of(new KnifeBladeLayout.Blade("righthand_pos", set4, set5, 0.0F));
        Set set6 = Set.of("blade");
        Set set7 = Set.of();
        List list4 = List.of(new KnifeBladeLayout.Blade("righthand_pos", set6, set7, 0.0F));
        Set set8 = Set.of("bone3", "talon");
        Set set9 = Set.of("bone2");
        Set set10 = Set.of("b2");
        List list5 = List.of(new KnifeBladeLayout.Blade("righthand_pos", set8, set9, 0.45F, set10));
        Set set11 = Set.of();
        Set set12 = Set.of("bone2", "octagon", "octagon2", "octagon3", "octagon4", "octagon5");
        List list6 = List.of(new KnifeBladeLayout.Blade("righthand_pos", set11, set12, 0.5F));
        Set set13 = Set.of("bone4", "bone5");
        Set set14 = Set.of("b");
        List list7 = List.of(new KnifeBladeLayout.Blade("righthand_pos", set13, set14, 0.1F));
        Set set15 = Set.of("bone3");
        Set set16 = Set.of("bone2");
        List list8 = List.of(new KnifeBladeLayout.Blade("righthand_pos", set15, set16, 0.5F));
        Set set17 = Set.of("blade");
        Set set18 = Set.of();
        List list9 = List.of(new KnifeBladeLayout.Blade("righthand_pos", set17, set18, 0.0F));
        Set set19 = Set.of("bone3");
        Set set20 = Set.of("push_r");
        KnifeBladeLayout.Blade blade = new KnifeBladeLayout.Blade("righthand_pos", set19, set20, 0.42F);
        Set set21 = Set.of("bone2");
        Set set22 = Set.of("push_l");
        KnifeBladeLayout.Blade blade2 = new KnifeBladeLayout.Blade("lefthand_pos", set21, set22, 0.42F);
        List list10 = List.of(blade, blade2);
        Map bladeRulesByKnife = Map.of(
            "karambit",
            list,
            "butterfly",
            list2,
            "m9",
            list3,
            "bayonet",
            list4,
            "talon",
            list5,
            "skeleton",
            list6,
            "stiletto",
            list7,
            "tactical",
            list8,
            "css",
            list9,
            "push",
            list10
        );
        BLADE_RULES_BY_KNIFE = bladeRulesByKnife;
    }

    public record Blade(String hand, Set<String> whole, Set<String> mixed, float from, Set<String> grip) {
        public Blade(String str, Set set, Set set2, float f) {
            this(str, set, set2, f, Set.of());
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, KnifeBladeLayout.Blade.class, "hand;whole;mixed;from;grip", "1:hand\n1:whole\n1:mixed\n1:from\n1:grip");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, KnifeBladeLayout.Blade.class, "hand;whole;mixed;from;grip", "1:hand\n1:whole\n1:mixed\n1:from\n1:grip");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, KnifeBladeLayout.Blade.class, "hand;whole;mixed;from;grip", "1:hand\n1:whole\n1:mixed\n1:from\n1:grip");
        }
    }

    public static final class Layout {
        public final boolean[] skinFaces;
        public final float[] skinUvs;
        public final int[] faceColors;

        public Layout(int i) {
            this.skinFaces = new boolean[i];
            this.skinUvs = new float[i * 8];
            this.faceColors = new int[i];
        }
    }

}
