package ru.veylance.client.util;
import ru.veylance.client.cosmetic.CosmeticMesh;

import java.util.Arrays;
import org.joml.Matrix3f;
import org.joml.Vector3f;

public final class ModelIconRasterizer {
    private static final Vector3f vector3f1;
    private static final Vector3f vector3f10;
    private static final Vector3f vector3f11;

    private ModelIconRasterizer() {
    }

    public static Matrix3f view(float f, float f2) {
        return new Matrix3f().rotationX((float)Math.toRadians(f2)).rotateY((float)Math.toRadians(f));
    }

    public static int[] computeIndex69(CosmeticMesh cosmeticMesh, int i, Matrix3f matrix3f, float f, int i2) {
        int obj = Math.max(1, i2);
        int i3 = i * obj;
        float maxValue = Float.MAX_VALUE;
        float maxValue2 = Float.MAX_VALUE;
        float f2 = -Float.MAX_VALUE;
        float f3 = -Float.MAX_VALUE;
        Vector3f vector3f = new Vector3f();

        for (CosmeticMesh.Batch batch : (Iterable<CosmeticMesh.Batch>)(Object)(cosmeticMesh.batches())) {
            for (int i4 = 0; i4 < batch.vertexCount(); i4++) {
                matrix3f.transform(batch.x(i4), -batch.y(i4), -batch.z(i4), vector3f);
                maxValue = Math.min(maxValue, vector3f.x);
                f2 = Math.max(f2, vector3f.x);
                maxValue2 = Math.min(maxValue2, vector3f.y);
                f3 = Math.max(f3, vector3f.y);
            }
        }

        if (maxValue > f2) {
            return new int[i * i];
        }

        float obj5 = i3 * f / Math.max(f2 - maxValue, f3 - maxValue2);
        float f7 = i3 / 2.0F - (maxValue + f2) / 2.0F * obj5;
        float f8 = i3 / 2.0F + (maxValue2 + f3) / 2.0F * obj5;
        float[] floats = new float[i3 * i3];
        float[] floats2 = new float[i3 * i3];
        float[] floats3 = new float[i3 * i3];
        float[] floats4 = new float[i3 * i3];
        float[] floats5 = new float[i3 * i3];
        Arrays.fill(floats5, -Float.MAX_VALUE);
        ModelIconRasterizer.Target target = new ModelIconRasterizer.Target(i3, floats, floats2, floats3, floats4, floats5);

        for (int i5 = 0; i5 < 2; i5++) {
            for (CosmeticMesh.Batch batch2 : (Iterable<CosmeticMesh.Batch>)(Object)(cosmeticMesh.batches())) {
                boolean obj2 = batch2.layer == CosmeticMesh.Layer.TRANSLUCENT;
                if (i5 == 1 == obj2) {
                    draw(batch2, matrix3f, obj5, f7, f8, target, obj2);
                }
            }
        }

        int[] obj6 = new int[i * i];
        float f9 = obj * obj;

        for (int i8 = 0; i8 < i; i8++) {
            for (int i9 = 0; i9 < i; i9++) {
                float obj3 = 0.0F;
                float f4 = 0.0F;
                float f5 = 0.0F;
                float f6 = 0.0F;

                for (int i6 = 0; i6 < obj; i6++) {
                    for (int i7 = 0; i7 < obj; i7++) {
                        int obj4 = (i8 * obj + i6) * i3 + i9 * obj + i7;
                        obj3 += floats4[obj4];
                        f4 += floats[obj4] * floats4[obj4];
                        f5 += floats2[obj4] * floats4[obj4];
                        f6 += floats3[obj4] * floats4[obj4];
                    }
                }

                if (!(obj3 <= 0.0F)) {
                    obj6[i8 * i + i9] = Math.round(Math.min(1.0F, obj3 / f9) * 255.0F) << 24
                        | channel(f4 / obj3) << 16
                        | channel(f5 / obj3) << 8
                        | channel(f6 / obj3);
                }
            }
        }

        return obj6;
    }

    private static int channel(float f) {
        return Math.max(0, Math.min(255, Math.round(f * 255.0F)));
    }

    private static void draw(CosmeticMesh.Batch batch, Matrix3f matrix3f, float f, float f2, float f3, ModelIconRasterizer.Target target, boolean flag) {
        int obj = batch.vertexCount();
        float[] floats = new float[obj];
        float[] floats2 = new float[obj];
        float[] floats3 = new float[obj];
        float[] floats4 = new float[obj];
        float[] floats5 = new float[obj];
        float[] floats6 = new float[obj];
        Vector3f vector3f = new Vector3f();

        for (int i = 0; i < obj; i++) {
            matrix3f.transform(batch.x(i), -batch.y(i), -batch.z(i), vector3f);
            floats[i] = f2 + vector3f.x * f;
            floats2[i] = f3 - vector3f.y * f;
            floats3[i] = vector3f.z;
            matrix3f.transform(batch.normalX(i), -batch.normalY(i), -batch.normalZ(i), vector3f);
            floats4[i] = vector3f.x;
            floats5[i] = vector3f.y;
            floats6[i] = vector3f.z;
        }

        int[] obj9 = batch.texture == null ? null : batch.texture.pixels();
        int i2 = batch.texture == null ? 0 : batch.texture.width();
        int i3 = batch.texture == null ? 0 : batch.texture.height();
        boolean flag2 = batch.texture != null && batch.texture.usesNearestSampling();
        boolean flag3 = batch.layer == CosmeticMesh.Layer.GLOW;

        for (int i4 = 0; i4 + 2 < obj; i4 += 3) {
            int obj2 = i4;
            int i5 = i4 + 1;
            int i6 = i4 + 2;
            float f4 = (floats[i5] - floats[i4]) * (floats2[i6] - floats2[i4]) - (floats[i6] - floats[i4]) * (floats2[i5] - floats2[i4]);
            if (!(Math.abs(f4) < 1.0E-6F)) {
                int obj3 = Math.max(0, (int)Math.floor(Math.min(floats[i4], Math.min(floats[i5], floats[i6]))));
                int i7 = Math.min(
                    ModelIconRasterizer.Target.readSize2(target) - 1, (int)Math.ceil(Math.max(floats[i4], Math.max(floats[i5], floats[i6])))
                );
                int i8 = Math.max(0, (int)Math.floor(Math.min(floats2[i4], Math.min(floats2[i5], floats2[i6]))));
                int i9 = Math.min(
                    ModelIconRasterizer.Target.readSize2(target) - 1, (int)Math.ceil(Math.max(floats2[i4], Math.max(floats2[i5], floats2[i6])))
                );

                for (int i10 = i8; i10 <= i9; i10++) {
                    for (int i11 = obj3; i11 <= i7; i11++) {
                        float obj4 = i11 + 0.5F;
                        float f5 = i10 + 0.5F;
                        float f6 = ((floats[i5] - obj4) * (floats2[i6] - f5) - (floats[i6] - obj4) * (floats2[i5] - f5)) / f4;
                        float f7 = ((floats[i6] - obj4) * (floats2[obj2] - f5) - (floats[obj2] - obj4) * (floats2[i6] - f5)) / f4;
                        float f8 = 1.0F - f6 - f7;
                        if (!(f6 < 0.0F) && !(f7 < 0.0F) && !(f8 < 0.0F)) {
                            float obj5 = f6 * floats3[obj2] + f7 * floats3[i5] + f8 * floats3[i6];
                            int i12 = i10 * ModelIconRasterizer.Target.readSize2(target) + i11;
                            if (!(obj5 < ModelIconRasterizer.Target.readDepth(target)[i12] - 1.0E-4F)) {
                                int obj6 = batch.color(obj2);
                                int i13 = batch.color(i5);
                                int i14 = batch.color(i6);
                                float f9 = (f6 * (obj6 >>> 24) + f7 * (i13 >>> 24) + f8 * (i14 >>> 24)) / 255.0F;
                                float f10 = (f6 * (obj6 >> 16 & 0xFF) + f7 * (i13 >> 16 & 0xFF) + f8 * (i14 >> 16 & 0xFF)) / 255.0F;
                                float f11 = (f6 * (obj6 >> 8 & 0xFF) + f7 * (i13 >> 8 & 0xFF) + f8 * (i14 >> 8 & 0xFF)) / 255.0F;
                                float f12 = (f6 * (obj6 & 0xFF) + f7 * (i13 & 0xFF) + f8 * (i14 & 0xFF)) / 255.0F;
                                if (obj9 != null) {
                                    float obj7 = f6 * batch.u(obj2) + f7 * batch.u(i5) + f8 * batch.u(i6);
                                    float f13 = f6 * batch.v(obj2) + f7 * batch.v(i5) + f8 * batch.v(i6);
                                    int i15 = flag2
                                        ? obj9[Math.max(0, Math.min(i3 - 1, (int)(f13 * i3))) * i2
                                            + Math.max(0, Math.min(i2 - 1, (int)(obj7 * i2)))]
                                        : sample(obj9, i2, i3, obj7, f13);
                                    f9 *= (i15 >>> 24) / 255.0F;
                                    f10 *= (i15 >> 16 & 0xFF) / 255.0F;
                                    f11 *= (i15 >> 8 & 0xFF) / 255.0F;
                                    f12 *= (i15 & 0xFF) / 255.0F;
                                }

                                if (!(f9 < 0.02F)) {
                                    if (!flag3) {
                                        float obj10 = f6 * floats4[obj2] + f7 * floats4[i5] + f8 * floats4[i6];
                                        float f19 = f6 * floats5[obj2] + f7 * floats5[i5] + f8 * floats5[i6];
                                        float f21 = f6 * floats6[obj2] + f7 * floats6[i5] + f8 * floats6[i6];
                                        float f14 = (float)Math.sqrt(obj10 * obj10 + f19 * f19 + f21 * f21);
                                        if (f14 > 1.0E-6F) {
                                            obj10 /= f14;
                                            f19 /= f14;
                                            f21 /= f14;
                                        }

                                        if (f21 < 0.0F) {
                                            obj10 = -obj10;
                                            f19 = -f19;
                                            f21 = -f21;
                                        }

                                        float obj8 = Math.max(0.0F, obj10 * vector3f1.x + f19 * vector3f1.y + f21 * vector3f1.z);
                                        float f15 = Math.max(0.0F, obj10 * vector3f10.x + f19 * vector3f10.y + f21 * vector3f10.z);
                                        float f16 = (float)Math.pow(1.0F - f21, 3.0) * 0.35F;
                                        float f17 = 0.36F + 0.6F * obj8 + 0.18F * f15;
                                        float f18 = (float)Math.pow(Math.max(0.0F, obj10 * vector3f11.x + f19 * vector3f11.y + f21 * vector3f11.z), 30.0) * 0.32F + f16 * 0.5F;
                                        f10 = f10 * f17 + f18;
                                        f11 = f11 * f17 + f18;
                                        f12 = f12 * f17 + f18;
                                    }

                                    if (!flag && !(f9 < 0.99F)) {
                                        ModelIconRasterizer.Target.readR(target)[i12] = f10;
                                        ModelIconRasterizer.Target.readG(target)[i12] = f11;
                                        ModelIconRasterizer.Target.readB(target)[i12] = f12;
                                        ModelIconRasterizer.Target.readA(target)[i12] = 1.0F;
                                        ModelIconRasterizer.Target.readDepth(target)[i12] = obj5;
                                    } else {
                                        float obj11 = ModelIconRasterizer.Target.readA(target)[i12];
                                        float f20 = f9 + obj11 * (1.0F - f9);
                                        if (f20 > 0.0F) {
                                            ModelIconRasterizer.Target.readR(target)[i12] = (
                                                    f10 * f9 + ModelIconRasterizer.Target.readR(target)[i12] * obj11 * (1.0F - f9)
                                                )
                                                / f20;
                                            ModelIconRasterizer.Target.readG(target)[i12] = (
                                                    f11 * f9 + ModelIconRasterizer.Target.readG(target)[i12] * obj11 * (1.0F - f9)
                                                )
                                                / f20;
                                            ModelIconRasterizer.Target.readB(target)[i12] = (
                                                    f12 * f9 + ModelIconRasterizer.Target.readB(target)[i12] * obj11 * (1.0F - f9)
                                                )
                                                / f20;
                                        }

                                        ModelIconRasterizer.Target.readA(target)[i12] = f20;
                                        if (!flag) {
                                            ModelIconRasterizer.Target.readDepth(target)[i12] = obj5;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public static int sample(int[] ints, int i, int i2, float f, float f2) {
        float obj = Math.max(0.0F, Math.min(i - 1, f * i - 0.5F));
        float f3 = Math.max(0.0F, Math.min(i2 - 1, f2 * i2 - 0.5F));
        int i3 = (int)obj;
        int i4 = (int)f3;
        int i5 = Math.min(i - 1, i3 + 1);
        int i6 = Math.min(i2 - 1, i4 + 1);
        float f4 = obj - i3;
        float f5 = f3 - i4;
        int i7 = CosmeticMesh.mix(ints[i4 * i + i3], ints[i4 * i + i5], f4);
        int i8 = CosmeticMesh.mix(ints[i6 * i + i3], ints[i6 * i + i5], f4);
        return CosmeticMesh.mix(i7, i8, f5);
    }

    static {
        float obj = -0.45F;
        Vector3f vector3f = new Vector3f(obj, 0.75F, 0.6F).normalize();
        vector3f1 = vector3f;
        Vector3f vector3f2 = new Vector3f(0.7F, 0.1F, 0.5F).normalize();
        vector3f10 = vector3f2;
        Vector3f vector3f3 = vector3f1;
        Vector3f vector3f4 = new Vector3f(vector3f3).add(0.0F, 0.0F, 1.0F).normalize();
        vector3f11 = vector3f4;
    }

    public record Target(int size, float[] r, float[] g, float[] b, float[] a, float[] depth) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, ModelIconRasterizer.Target.class, "size;r;g;b;a;depth", "1:size\n1:r\n1:g\n1:b\n1:a\n1:depth");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, ModelIconRasterizer.Target.class, "size;r;g;b;a;depth", "1:size\n1:r\n1:g\n1:b\n1:a\n1:depth");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, ModelIconRasterizer.Target.class, "size;r;g;b;a;depth", "1:size\n1:r\n1:g\n1:b\n1:a\n1:depth");
        }

        public static int readSize2(ModelIconRasterizer.Target target) {
            return target.size;
        }

        public static float[] readDepth(ModelIconRasterizer.Target target) {
            return target.depth;
        }

        public static float[] readA(ModelIconRasterizer.Target target) {
            return target.a;
        }

        public static float[] readR(ModelIconRasterizer.Target target) {
            return target.r;
        }

        public static float[] readG(ModelIconRasterizer.Target target) {
            return target.g;
        }

        public static float[] readB(ModelIconRasterizer.Target target) {
            return target.b;
        }
    }
}
