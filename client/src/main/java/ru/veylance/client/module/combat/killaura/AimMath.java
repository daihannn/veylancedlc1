package ru.veylance.client.module.combat.killaura;
import ru.veylance.client.neuro.NeuroRotationSample;

import java.util.Arrays;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class AimMath {
    public static final int count578 = 8;
    public static final int count579 = 29;
    public static final int count580 = 20;
    public static final float ratio1261 = 0.5F;

    private AimMath() {
    }

    public static float wrapDegrees(float degrees) {
        return wrapDegreesImpl(degrees);
    }

    public static float asinh(float value) {
        return asinhImpl(value);
    }

    public static float asinhScaled(float value) {
        return asinhImpl(value / 0.5F);
        }

    public static float sinhScaled(float value) {
        return (float)Math.sinh(value) * 0.5F;
        }

    public static boolean check116(float f, float f2) {
        return runStep103(f, f2);
    }

    public static boolean check115(float f, float f2, float f3, float f4, float f5, float f6) {
        float obj;
        float f7;
        float f8;
        float f9;
        float f10;
        float f11;
        boolean flag;
        label445: {
            obj = wrapDegreesImpl(f - f3);
            f7 = f2 - f4;
            f8 = Math.abs(f) / f5;
            f9 = Math.abs(f2) / f6;
            f10 = Math.abs(obj) / f5;
            f11 = Math.abs(f7) / f6;
            int i = f8 != 1.0F ? (!Float.isNaN(f8) && !Float.isNaN(1.0F) ? Float.compare(f8, 1.0F) : 1) : 0;
            if (i <= 0) {
                int obj2 = f9 != 1.0F ? (!Float.isNaN(f9) && !Float.isNaN(1.0F) ? Float.compare(f9, 1.0F) : 1) : 0;
                if (obj2 <= 0) {
                    flag = true;
                    break label445;
                }
            }

            flag = false;
        }

        boolean obj5;
        label427: {
            int obj3 = f10 != 1.0F ? (!Float.isNaN(f10) && !Float.isNaN(1.0F) ? Float.compare(f10, 1.0F) : 1) : 0;
            if (obj3 <= 0) {
                int obj4 = f11 != 1.0F ? (!Float.isNaN(f11) && !Float.isNaN(1.0F) ? Float.compare(f11, 1.0F) : 1) : 0;
                if (obj4 <= 0) {
                    obj5 = true;
                    break label427;
                }
            }

            obj5 = false;
        }

        if (runStep103(f3, f4) && !flag && !obj5) {
            int obj6 = f8 != 1.05F ? (!Float.isNaN(f8) && !Float.isNaN(1.05F) ? Float.compare(f8, 1.05F) : -1) : 0;
            if (obj6 > 0) {
                return false;
            }

            int obj7 = f9 != 1.05F ? (!Float.isNaN(f9) && !Float.isNaN(1.05F) ? Float.compare(f9, 1.05F) : -1) : 0;
            if (obj7 > 0) {
                return false;
            }
        }

        float obj8 = Math.abs(obj);
        float f12 = Math.max(f5 * 1.15F, 4.0F);
        int i2 = obj8 != f12 ? (!Float.isNaN(obj8) && !Float.isNaN(f12) ? Float.compare(obj8, f12) : -1) : 0;
        if (i2 > 0) {
            float obj9 = f3 * f;
            int i3 = obj9 != 0.0F ? (!Float.isNaN(obj9) && !Float.isNaN(0.0F) ? Float.compare(obj9, 0.0F) : 1) : 0;
            if (i3 < 0) {
                float obj10 = Math.abs(f3);
                int i4 = obj10 != 1.5F ? (!Float.isNaN(obj10) && !Float.isNaN(1.5F) ? Float.compare(obj10, 1.5F) : -1) : 0;
                if (i4 > 0) {
                    return false;
                }
            }
        }

        float obj11 = Math.abs(f7);
        float f13 = Math.max(f6 * 1.15F, 4.0F);
        int i5 = obj11 != f13 ? (!Float.isNaN(obj11) && !Float.isNaN(f13) ? Float.compare(obj11, f13) : -1) : 0;
        if (i5 > 0) {
            float obj12 = f4 * f2;
            int i6 = obj12 != 0.0F ? (!Float.isNaN(obj12) && !Float.isNaN(0.0F) ? Float.compare(obj12, 0.0F) : 1) : 0;
            if (i6 < 0) {
                float obj13 = Math.abs(f4);
                int i7 = obj13 != 1.5F ? (!Float.isNaN(obj13) && !Float.isNaN(1.5F) ? Float.compare(obj13, 1.5F) : -1) : 0;
                if (i7 > 0) {
                    return false;
                }
            }
        }

        if (flag && !obj5) {
            float obj14 = Math.abs(obj);
            float f14 = Math.max(f5 * 1.3F, 5.0F);
            int i8 = obj14 != f14 ? (!Float.isNaN(obj14) && !Float.isNaN(f14) ? Float.compare(obj14, f14) : -1) : 0;
            if (i8 > 0) {
                float obj15 = Math.abs(obj);
                float f15 = Math.abs(f) + 2.5F;
                int i9 = obj15 != f15 ? (!Float.isNaN(obj15) && !Float.isNaN(f15) ? Float.compare(obj15, f15) : -1) : 0;
                if (i9 > 0) {
                    return false;
                }
            }

            float obj16 = Math.abs(f7);
            float f16 = Math.max(f6 * 1.3F, 5.0F);
            int i10 = obj16 != f16 ? (!Float.isNaN(obj16) && !Float.isNaN(f16) ? Float.compare(obj16, f16) : -1) : 0;
            if (i10 > 0) {
                float obj17 = Math.abs(f7);
                float f17 = Math.abs(f2) + 2.5F;
                int i11 = obj17 != f17 ? (!Float.isNaN(obj17) && !Float.isNaN(f17) ? Float.compare(obj17, f17) : -1) : 0;
                if (i11 > 0) {
                    return false;
                }
            }
        }

        float obj18 = f * obj;
        int i12 = obj18 != 0.0F ? (!Float.isNaN(obj18) && !Float.isNaN(0.0F) ? Float.compare(obj18, 0.0F) : 1) : 0;
        if (i12 < 0) {
            float obj19 = Math.abs(obj);
            float f18 = Math.max(f5 * 1.35F, 8.0F);
            int i13 = obj19 != f18 ? (!Float.isNaN(obj19) && !Float.isNaN(f18) ? Float.compare(obj19, f18) : -1) : 0;
            if (i13 > 0) {
                return false;
            }
        }

        float obj20 = f2 * f7;
        int i14 = obj20 != 0.0F ? (!Float.isNaN(obj20) && !Float.isNaN(0.0F) ? Float.compare(obj20, 0.0F) : 1) : 0;
        if (i14 < 0) {
            float obj21 = Math.abs(f7);
            float f19 = Math.max(f6 * 1.35F, 8.0F);
            int i15 = obj21 != f19 ? (!Float.isNaN(obj21) && !Float.isNaN(f19) ? Float.compare(obj21, f19) : -1) : 0;
            if (i15 > 0) {
                return false;
            }
        }

        float obj22;
        float f20;
        double d = f;
        double d2 = f2;
        obj22 = (float)Math.hypot(d, d2);
        double d3 = obj;
        double d4 = f7;
        f20 = (float)Math.hypot(d3, d4);
        int i16 = obj22 != 18.0F ? (!Float.isNaN(obj22) && !Float.isNaN(18.0F) ? Float.compare(obj22, 18.0F) : -1) : 0;
        label279:
        if (i16 > 0) {
            int obj23 = f8 != 1.4F ? (!Float.isNaN(f8) && !Float.isNaN(1.4F) ? Float.compare(f8, 1.4F) : -1) : 0;
            if (obj23 <= 0) {
                int obj24 = f9 != 1.4F ? (!Float.isNaN(f9) && !Float.isNaN(1.4F) ? Float.compare(f9, 1.4F) : -1) : 0;
                if (obj24 <= 0) {
                    break label279;
                }
            }

            float obj25 = obj22 - f20;
            int i17 = obj25 != 2.0F ? (!Float.isNaN(obj25) && !Float.isNaN(2.0F) ? Float.compare(obj25, 2.0F) : 1) : 0;
            if (i17 < 0) {
                return false;
            }
        }

        float obj26 = Math.abs(obj);
        int i18 = obj26 != 55.0F ? (!Float.isNaN(obj26) && !Float.isNaN(55.0F) ? Float.compare(obj26, 55.0F) : -1) : 0;
        if (i18 <= 0) {
            float obj27 = Math.abs(f7);
            int i19 = obj27 != 45.0F ? (!Float.isNaN(obj27) && !Float.isNaN(45.0F) ? Float.compare(obj27, 45.0F) : -1) : 0;
            if (i19 <= 0) {
                return true;
            }
        }

        float obj28 = obj22 - f20;
        int i20 = obj28 != 5.0F ? (!Float.isNaN(obj28) && !Float.isNaN(5.0F) ? Float.compare(obj28, 5.0F) : 1) : 0;
        return i20 >= 0 & true;
        }

    public static float[] compute168(double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, double d9) {
        double obj = (d4 + d7) / 2.0 - d;
        double d10 = (d5 + d8) / 2.0 - d2;
        double d11 = (d6 + d9) / 2.0 - d3;
        double d12 = Math.max(Math.hypot(obj, d11), 0.05);
        float f = (float)Math.toDegrees(Math.atan2(d11, obj)) - 90.0F;
        float f2 = (float)(-Math.toDegrees(Math.atan2(d10, d12)));
        double d13 = Math.toDegrees(Math.atan2((d7 - d4) / 2.0, d12));
        float f3 = (float)Math.max(0.5, d13);
        double d14 = Math.toDegrees(Math.atan2((d8 - d5) / 2.0, d12));
        float f4 = (float)Math.max(0.5, d14);
        double d15 = Math.max(d4 - d, 0.0);
        double d16 = d - d7;
        double d17 = Math.max(d15, d16);
        double d18 = Math.max(d5 - d2, 0.0);
        double d19 = d2 - d8;
        double d20 = Math.max(d18, d19);
        double d21 = Math.max(d6 - d3, 0.0);
        double d22 = d3 - d9;
        double d23 = Math.max(d21, d22);
        float[] floats = new float[]{f, f2, f3, f4, 0.0F};
        double d24 = d17 * d17;
        double d25 = d20 * d20;
        double d26 = d24 + d25;
        double d27 = d23 * d23;
        float f5 = (float)Math.sqrt(d26 + d27);
        floats[4] = f5;
        return (float[])(floats);
        }

    public static float asinhImpl(float value) {
        double obj = Math.abs((double)value);
        double d = Math.sqrt(obj * obj + 1.0);
        double d2 = Math.log(obj + d);
        double d3 = value;
        return (float)Math.copySign(d2, d3);
    }

    public static boolean runStep103(float f, float f2) {
        float obj = Math.abs(f);
        int i = obj != 1.0E-4F ? (!Float.isNaN(obj) && !Float.isNaN(1.0E-4F) ? Float.compare(obj, 1.0E-4F) : 1) : 0;
        if (i >= 0) {
            return false;
        }

        float obj2 = Math.abs(f2);
        int i2 = obj2 != 1.0E-4F ? (!Float.isNaN(obj2) && !Float.isNaN(1.0E-4F) ? Float.compare(obj2, 1.0E-4F) : 1) : 0;
        return i2 < 0;
    }

    public static float wrapDegreesImpl(float degrees) {
        float obj = degrees % 360.0F;
        int i = obj != 180.0F ? (!Float.isNaN(obj) && !Float.isNaN(180.0F) ? Float.compare(obj, 180.0F) : -1) : 0;
        if (i >= 0) {
            obj -= 360.0F;
        }

        float obj2 = -180.0F;
        int i2 = obj != obj2 ? (!Float.isNaN(obj) && !Float.isNaN(obj2) ? Float.compare(obj, obj2) : 1) : 0;
        if (i2 < 0) {
            obj += 360.0F;
        }

        return obj;
    }

    public static float calcScalar53(float f, float f2, float f3, float f4, float f5, float f6, float f7, boolean flag) {
        boolean obj;
        float f8;
        float f9;
        boolean flag2;
        label372: {
            obj = flag;
            f8 = wrapDegrees(f4 - f2);
            f9 = f5 - f3;
            float f10 = Math.abs(f4);
            int i = f10 != f6 ? (!Float.isNaN(f10) && !Float.isNaN(f6) ? Float.compare(f10, f6) : 1) : 0;
            if (i <= 0) {
                float obj2 = Math.abs(f5);
                int i2 = obj2 != f7 ? (!Float.isNaN(obj2) && !Float.isNaN(f7) ? Float.compare(obj2, f7) : 1) : 0;
                if (i2 <= 0) {
                    flag2 = true;
                    break label372;
                }
            }

            flag2 = false;
        }

        boolean obj5;
        label354: {
            float obj3 = Math.abs(f8);
            int i3 = obj3 != f6 ? (!Float.isNaN(obj3) && !Float.isNaN(f6) ? Float.compare(obj3, f6) : 1) : 0;
            if (i3 <= 0) {
                float obj4 = Math.abs(f9);
                int i4 = obj4 != f7 ? (!Float.isNaN(obj4) && !Float.isNaN(f7) ? Float.compare(obj4, f7) : 1) : 0;
                if (i4 <= 0) {
                    obj5 = true;
                    break label354;
                }
            }

            obj5 = false;
        }

        float obj6 = Math.abs(f4);
        float f11 = f6 * 0.85F;
        int i5 = obj6 != f11 ? (!Float.isNaN(obj6) && !Float.isNaN(f11) ? Float.compare(obj6, f11) : -1) : 0;
        if (i5 > 0) {
            float obj7 = f2 * f4;
            int i6 = obj7 != 0.0F ? (!Float.isNaN(obj7) && !Float.isNaN(0.0F) ? Float.compare(obj7, 0.0F) : 1) : 0;
            if (i6 < 0) {
                float obj8 = Math.abs(f2);
                int i7 = obj8 != 0.75F ? (!Float.isNaN(obj8) && !Float.isNaN(0.75F) ? Float.compare(obj8, 0.75F) : -1) : 0;
                if (i7 > 0) {
                    return Float.POSITIVE_INFINITY;
                }
            }
        }

        float obj9 = Math.abs(f5);
        float f12 = f7 * 0.85F;
        int i8 = obj9 != f12 ? (!Float.isNaN(obj9) && !Float.isNaN(f12) ? Float.compare(obj9, f12) : -1) : 0;
        if (i8 > 0) {
            float obj10 = f3 * f5;
            int i9 = obj10 != 0.0F ? (!Float.isNaN(obj10) && !Float.isNaN(0.0F) ? Float.compare(obj10, 0.0F) : 1) : 0;
            if (i9 < 0) {
                float obj11 = Math.abs(f3);
                int i10 = obj11 != 0.75F ? (!Float.isNaN(obj11) && !Float.isNaN(0.75F) ? Float.compare(obj11, 0.75F) : -1) : 0;
                if (i10 > 0) {
                    return Float.POSITIVE_INFINITY;
                }
            }
        }

        float obj12;
        if (obj) {
            obj12 = 0.9F;
        } else {
            obj12 = 1.15F;
        }

        float obj13 = f6 * obj12;
        float f13;
        if (obj) {
            f13 = 0.0F;
        } else {
            f13 = 3.5F;
        }

        float obj14 = Math.max(obj13, f13);
        float f14;
        if (obj) {
            f14 = 0.9F;
        } else {
            f14 = 1.15F;
        }

        float obj15 = f7 * f14;
        float f15;
        if (obj) {
            f15 = 0.0F;
        } else {
            f15 = 3.5F;
        }

        float obj16 = Math.max(obj15, f15);
        float f16 = f4 * f8;
        int i11 = f16 != 0.0F ? (!Float.isNaN(f16) && !Float.isNaN(0.0F) ? Float.compare(f16, 0.0F) : 1) : 0;
        if (i11 < 0) {
            float obj17 = Math.abs(f8);
            int i12 = obj17 != obj14 ? (!Float.isNaN(obj17) && !Float.isNaN(obj14) ? Float.compare(obj17, obj14) : -1) : 0;
            if (i12 > 0) {
                return Float.POSITIVE_INFINITY;
            }
        }

        float obj18 = f5 * f9;
        int i13 = obj18 != 0.0F ? (!Float.isNaN(obj18) && !Float.isNaN(0.0F) ? Float.compare(obj18, 0.0F) : 1) : 0;
        if (i13 < 0) {
            float obj19 = Math.abs(f9);
            int i14 = obj19 != obj16 ? (!Float.isNaN(obj19) && !Float.isNaN(obj16) ? Float.compare(obj19, obj16) : -1) : 0;
            if (i14 > 0) {
                return Float.POSITIVE_INFINITY;
            }
        }

        if (flag2 && !obj5) {
            if (obj) {
                return Float.POSITIVE_INFINITY;
            }

            float obj20 = Math.abs(f8);
            float f17 = f6 * 1.25F;
            int i15 = obj20 != f17 ? (!Float.isNaN(obj20) && !Float.isNaN(f17) ? Float.compare(obj20, f17) : -1) : 0;
            if (i15 > 0) {
                return Float.POSITIVE_INFINITY;
            }

            float obj21 = Math.abs(f9);
            float f18 = f7 * 1.25F;
            int i16 = obj21 != f18 ? (!Float.isNaN(obj21) && !Float.isNaN(f18) ? Float.compare(obj21, f18) : -1) : 0;
            if (i16 > 0) {
                return Float.POSITIVE_INFINITY;
            }
        }

        if (!flag2 && !obj5) {
            double obj22 = f4;
            double d = f5;
            float f19 = (float)Math.hypot(obj22, d);
            double d2 = f8;
            double d3 = f9;
            float f20 = (float)Math.hypot(d2, d3);
            float f21 = f19 * 0.08F;
            float f22 = Math.min(1.0F, f21);
            float f23 = f19 - f22;
            int i17 = f20 != f23 ? (!Float.isNaN(f20) && !Float.isNaN(f23) ? Float.compare(f20, f23) : -1) : 0;
            if (i17 >= 0) {
                return Float.POSITIVE_INFINITY;
            }

            float obj23 = Math.abs(f4);
            float f24 = f6 * 1.2F;
            int i18 = obj23 != f24 ? (!Float.isNaN(obj23) && !Float.isNaN(f24) ? Float.compare(obj23, f24) : -1) : 0;
            if (i18 > 0) {
                float obj24 = Math.abs(f8);
                float f25 = Math.abs(f4) - 0.4F;
                int i19 = obj24 != f25 ? (!Float.isNaN(obj24) && !Float.isNaN(f25) ? Float.compare(obj24, f25) : -1) : 0;
                if (i19 >= 0) {
                    return Float.POSITIVE_INFINITY;
                }
            }

            float obj25 = Math.abs(f5);
            float f26 = f7 * 1.2F;
            int i20 = obj25 != f26 ? (!Float.isNaN(obj25) && !Float.isNaN(f26) ? Float.compare(obj25, f26) : -1) : 0;
            if (i20 > 0) {
                float obj26 = Math.abs(f9);
                float f27 = Math.abs(f5) - 0.4F;
                int i21 = obj26 != f27 ? (!Float.isNaN(obj26) && !Float.isNaN(f27) ? Float.compare(obj26, f27) : -1) : 0;
                if (i21 >= 0) {
                    return Float.POSITIVE_INFINITY;
                }
            }
        }

        float obj27 = Math.abs(f8);
        float f28 = f6 * 0.7F;
        float f29 = obj27 - f28;
        float f30 = Math.max(0.0F, f29) / f6;
        float f31 = Math.abs(f9);
        float f32 = f7 * 0.7F;
        float f33 = f31 - f32;
        float f34 = Math.max(0.0F, f33) / f7;
        double d4 = f30;
        double d5 = f34;
        float f35 = (float)Math.hypot(d4, d5);
        float f36;
        if (obj) {
            f36 = 3.5F;
        } else {
            f36 = 1.2F;
        }

        float obj28 = 0.35F * f35 * f35;
        float f37 = f35 + obj28;
        float f38 = f36 * f37;
        return f + f38;
    }

    public static boolean evalCheck174(Object obj, float f, float f2) {
        float obj2 = Math.abs(wrapDegrees(NeuroRotationSample.targetYawImpl(obj) - f));
        float sizeYawResult = NeuroRotationSample.sizeYawImpl(obj);
        int i = obj2 != sizeYawResult ? (!Float.isNaN(obj2) && !Float.isNaN(sizeYawResult) ? Float.compare(obj2, sizeYawResult) : 1) : 0;
        if (i > 0) {
            return false;
        }

        float obj3 = Math.abs(NeuroRotationSample.targetPitchImpl(obj) - f2);
        float sizePitchResult = NeuroRotationSample.sizePitchImpl(obj);
        int i2 = obj3 != sizePitchResult ? (!Float.isNaN(obj3) && !Float.isNaN(sizePitchResult) ? Float.compare(obj3, sizePitchResult) : 1) : 0;
        return i2 <= 0;
    }

    public static Object resolveObject381(Object obj, Object obj2, float f, double d, float f2, float f3, float f4, float f5, float f6) {
        double obj3 = f;
        AABB box = ((AABB)obj2).inflate(obj3);
        if (evalCheck206(obj, box, f4, f5, d)) {
            return null;
        }

        Vec3 obj4 = AuraRotationController.resolveVec34((Vec3)obj, (AABB)obj2, f4, f5);
        double x = obj4.x;
        double x2 = ((Vec3)obj).x;
        double d2 = x - x2;
        double y = obj4.y;
        double y2 = ((Vec3)obj).y;
        double d3 = y - y2;
        double z = obj4.z;
        double z2 = ((Vec3)obj).z;
        double d4 = z - z2;
        double d5 = Math.max(Math.hypot(d2, d4), 1.0E-4);
        float f7 = (float)Math.toDegrees(Math.atan2(d4, d2)) - 90.0F;
        float f8 = (float)(-Math.toDegrees(Math.atan2(d3, d5)));
        float f9 = wrapDegrees(f7 - f2);
        float f10 = -58.0F;
        float f11 = Mth.clamp(f9, f10, 58.0F);
        float f12 = f8 - f3;
        float f13 = -42.0F;
        float f14 = Mth.clamp(f12, f13, 42.0F);
        int i = f6 != 0.0F ? (!Float.isNaN(f6) && !Float.isNaN(0.0F) ? Float.compare(f6, 0.0F) : -1) : 0;
        if (i > 0) {
            f11 = Math.round(f11 / f6) * f6;
            f14 = Math.round(f14 / f6) * f6;
        }

        float obj5 = f2 + f11;
        float f15 = f3 + f14;
        float f16 = -90.0F;
        float f17 = Mth.clamp(f15, f16, 90.0F);
        if (!evalCheck206(obj, box, obj5, f17, d)) {
            double obj6 = wrapDegrees(f7 - obj5);
            double d6 = f8 - f17;
            double d7 = Math.hypot(obj6, d6);
            double d8 = wrapDegrees(f7 - f4);
            double d9 = f8 - f5;
            double d10 = Math.hypot(d8, d9);
            int i2 = d7 != d10 ? (!Double.isNaN(d7) && !Double.isNaN(d10) ? Double.compare(d7, d10) : 1) : 0;
            if (i2 >= 0) {
                return null;
            }
        }

        return new float[]{obj5, f17};
    }

    public static int calcNum138(Object obj, boolean flag) {
        boolean obj2 = flag;
        int i = 0;

        for (Object obj3 : (List)obj) {
            List obj4 = (List)obj3;

            for (int i2 = 0; i2 < 2; i2++) {
                Object obj6;
                if (i2 == 0) {
                    Object obj5 = obj4.get(0);
                    obj6 = (NeuroRotationSample)obj5;
                } else {
                    Object obj7 = obj4.get(0);
                    obj6 = NeuroRotationSample.mirroredImpl((NeuroRotationSample)obj7);
                }

                int obj8 = 1;

                while (true) {
                    int obj9 = obj4.size();
                    if (obj8 >= obj9) {
                        break;
                    }

                    Object obj11;
                    if (i2 == 0) {
                        Object obj10 = obj4.get(obj8);
                        obj11 = (NeuroRotationSample)obj10;
                    } else {
                        Object obj12 = obj4.get(obj8);
                        obj11 = NeuroRotationSample.mirroredImpl((NeuroRotationSample)obj12);
                    }

                    label39: {
                        float yawResult = NeuroRotationSample.yawImpl(obj11);
                        float yawResult2 = NeuroRotationSample.yawImpl(obj6);
                        float f = wrapDegrees(yawResult - yawResult2);
                        float pitchResult = NeuroRotationSample.pitchImpl(obj11);
                        float pitchResult2 = NeuroRotationSample.pitchImpl(obj6);
                        float f2 = pitchResult - pitchResult2;
                        float targetYawResult = NeuroRotationSample.targetYawImpl(obj11);
                        float yawResult3 = NeuroRotationSample.yawImpl(obj6);
                        float f3 = wrapDegrees(targetYawResult - yawResult3);
                        float targetPitchResult = NeuroRotationSample.targetPitchImpl(obj11);
                        float pitchResult3 = NeuroRotationSample.pitchImpl(obj6);
                        float f4 = targetPitchResult - pitchResult3;
                        if (obj2) {
                            float sizeYawResult = NeuroRotationSample.sizeYawImpl(obj11);
                            float sizePitchResult = NeuroRotationSample.sizePitchImpl(obj11);
                            if (!check115(f3, f4, f, f2, sizeYawResult, sizePitchResult)) {
                                break label39;
                            }
                        }

                        i++;
                    }

                    obj6 = obj11;
                    obj8++;
                }
            }
        }

        return i;
    }

    public static boolean evalCheck206(Object obj, Object obj2, float f, float f2, double d) {
        if (((AABB)obj2).contains((Vec3)obj)) {
            return true;
        }

        Vec3 obj3 = Vec3.directionFromRotation(f2, f).scale(d);
        Vec3 vec = ((Vec3)obj).add(obj3);
        return ((AABB)obj2).clip((Vec3)obj, vec).isPresent();
    }

    public static final class History {
        private final float[] ratioArray87 = new float[8];
        private final float[] ratioArray88 = new float[8];
        private float ratio1259;
        private float ratio1260;
        private boolean enabled204;
        private int count576 = 20;
        private int count577;

        public void reset() {
            resetImpl(this);
        }

        public void seed(float f, float f2) {
            seedImpl(this, f, f2);
        }

        public int computeIndex86() {
            return runStep227(this);
        }

        public float compute170() {
            return runStep257(this);
        }

        public float compute169() {
            return runStep278(this);
        }

        public void process175(float f, float f2) {
            execStep383(this, f, f2);
        }

        public void features(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, boolean flag, float[] floats) {
            featuresImpl(this, f, f2, f3, f4, f5, f6, f7, f8, flag, floats);
        }

        public void process173(float f, float f2, float f3, float f4) {
            execStep195(this, f, f2, f3, f4);
        }

        public void process174() {
            execStep67(this);
        }

        public static void featuresImpl(
            Object instance, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, boolean flag, Object obj
        ) {
            Object obj2 = instance;
            boolean flag2 = flag;
            Object obj3 = obj;
            if (!((AimMath.History)instance).enabled204) {
                seedImpl(instance, f3, f4);
            }

            float obj4 = AimMath.wrapDegrees(f3 - f);
            float f9 = f4 - f2;
            int i = 1;
            float f10 = AimMath.asinhScaled(obj4);
            ((float[])obj)[0] = f10;
            int i2 = i + 1;
            float f11 = AimMath.asinhScaled(f9);
            ((float[])obj)[i] = f11;
            int i3 = i2 + 1;
            float f12 = AimMath.asinh(obj4 / f5);
            ((float[])obj)[i2] = f12;
            int i4 = i3 + 1;
            float f13 = AimMath.asinh(f9 / f6);
            ((float[])obj)[i3] = f13;
            int i5 = i4 + 1;
            float f14 = ((AimMath.History)instance).ratio1259;
            float f15 = AimMath.asinhScaled(AimMath.wrapDegrees(f3 - f14));
            ((float[])obj)[i4] = f15;
            int i6 = i5 + 1;
            float f16 = ((AimMath.History)instance).ratio1260;
            float f17 = AimMath.asinhScaled(f4 - f16);
            ((float[])obj)[i5] = f17;

            for (int i7 = 0; i7 < 8; i7++) {
                int obj5 = i6 + 1;
                float f18 = AimMath.asinhScaled(((AimMath.History)obj2).ratioArray87[i7]);
                ((float[])obj3)[i6] = f18;
                i6 = obj5 + 1;
                float f19 = AimMath.asinhScaled(((AimMath.History)obj2).ratioArray88[i7]);
                ((float[])obj3)[obj5] = f19;
            }

            int obj6 = i6 + 1;
            float f20 = (float)Math.log(Math.max(f7, 0.05F) + 0.5F);
            ((float[])obj3)[i6] = f20;
            int i8 = obj6 + 1;
            float f21 = (float)Math.log(f5);
            ((float[])obj3)[obj6] = f21;
            int i9 = i8 + 1;
            float f22 = (float)Math.log(f6);
            ((float[])obj3)[i8] = f22;
            int i10 = i9 + 1;
            float f23 = ((AimMath.History)obj2).count576 / 20.0F;
            ((float[])obj3)[i9] = f23;
            int i11 = i10 + 1;
            float f24 = Math.min(1.0F, f8);
            float f25 = Math.max(0.0F, f24);
            ((float[])obj3)[i10] = f25;
            int i12 = i11 + 1;
            float f26;
            if (flag2) {
                f26 = 1.0F;
            } else {
                f26 = 0.0F;
            }

            float obj8;
            label42: {
                ((float[])obj3)[i11] = f26;
                float f27 = Math.abs(obj4);
                int i13 = f27 != f5 ? (!Float.isNaN(f27) && !Float.isNaN(f5) ? Float.compare(f27, f5) : 1) : 0;
                if (i13 <= 0) {
                    float obj7 = Math.abs(f9);
                    int i14 = obj7 != f6 ? (!Float.isNaN(obj7) && !Float.isNaN(f6) ? Float.compare(obj7, f6) : 1) : 0;
                    if (i14 <= 0) {
                        obj8 = 1.0F;
                        break label42;
                    }
                }

                obj8 = 0.0F;
            }

            ((float[])obj3)[i12] = obj8;
        }

        public static void resetImpl(Object instance) {
            Arrays.fill(((AimMath.History)instance).ratioArray87, 0.0F);
            Arrays.fill(((AimMath.History)instance).ratioArray88, 0.0F);
            ((AimMath.History)instance).enabled204 = false;
            ((AimMath.History)instance).count576 = 20;
            ((AimMath.History)instance).count577 = 0;
        }

        public static void seedImpl(Object instance, float f, float f2) {
            ((AimMath.History)instance).ratio1259 = f;
            ((AimMath.History)instance).ratio1260 = f2;
            ((AimMath.History)instance).enabled204 = true;
        }

        public static void execStep195(Object obj, float f, float f2, float f3, float f4) {
            float[] obj2 = ((AimMath.History)obj).ratioArray87;
            float[] floats = ((AimMath.History)obj).ratioArray87;
            System.arraycopy(obj2, 0, floats, 1, 7);
            float[] floats2 = ((AimMath.History)obj).ratioArray88;
            float[] floats3 = ((AimMath.History)obj).ratioArray88;
            System.arraycopy(floats2, 0, floats3, 1, 7);
            float[] floats4 = ((AimMath.History)obj).ratioArray87;
            floats4[0] = f;
            float[] floats5 = ((AimMath.History)obj).ratioArray88;
            floats5[0] = f2;
            ((AimMath.History)obj).ratio1259 = f3;
            ((AimMath.History)obj).ratio1260 = f4;
            int i = Math.min(((AimMath.History)obj).count576 + 1, 20);
            ((AimMath.History)obj).count576 = i;
            boolean flag = AimMath.check116(f, f2);
            int i2;
            if (flag) {
                i2 = ((AimMath.History)obj).count577 + 1;
            } else {
                i2 = 0;
            }

            ((AimMath.History)obj).count577 = i2;
        }

        public static float runStep278(Object obj) {
            return ((AimMath.History)obj).ratioArray88[0];
        }

        public static float runStep257(Object obj) {
            return ((AimMath.History)obj).ratioArray87[0];
        }

        public static void execStep67(Object obj) {
            ((AimMath.History)obj).count576 = 0;
        }

        public static void execStep383(Object obj, float f, float f2) {
            float[] obj2 = ((AimMath.History)obj).ratioArray87;
            obj2[0] = f;
            float[] floats = ((AimMath.History)obj).ratioArray88;
            floats[0] = f2;
            if (!AimMath.check116(f, f2)) {
                ((AimMath.History)obj).count577 = 0;
            }
        }

        public static int runStep227(Object obj) {
            return ((AimMath.History)obj).count577;
        }
    }
}
