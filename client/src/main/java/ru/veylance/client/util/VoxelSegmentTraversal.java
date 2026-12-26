package ru.veylance.client.util;

import java.util.function.Predicate;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class VoxelSegmentTraversal {
    private VoxelSegmentTraversal() {
    }

    public static boolean allCellsMatch(Vec3 from_arg, Vec3 to_arg, Predicate predicate_arg) {
        Object from = from_arg;
        Object to = to_arg;
        Object predicate = predicate_arg;
        Object obj = predicate;
        if (((Vec3)from).equals(to)) {
            return true;
        }

        double obj2 = -1.0E-7;
        double x = ((Vec3)to).x;
        double x2 = ((Vec3)from).x;
        double d = Mth.lerp(obj2, x, x2);
        double d2 = -1.0E-7;
        double y = ((Vec3)to).y;
        double y2 = ((Vec3)from).y;
        double d3 = Mth.lerp(d2, y, y2);
        double d4 = -1.0E-7;
        double z = ((Vec3)to).z;
        double z2 = ((Vec3)from).z;
        double d5 = Mth.lerp(d4, z, z2);
        double d6 = -1.0E-7;
        double x3 = ((Vec3)from).x;
        double x4 = ((Vec3)to).x;
        double d7 = Mth.lerp(d6, x3, x4);
        double d8 = -1.0E-7;
        double y3 = ((Vec3)from).y;
        double y4 = ((Vec3)to).y;
        double d9 = Mth.lerp(d8, y3, y4);
        double d10 = -1.0E-7;
        double z3 = ((Vec3)from).z;
        double z4 = ((Vec3)to).z;
        double d11 = Mth.lerp(d10, z3, z4);
        int i = Mth.floor(d7);
        int i2 = Mth.floor(d9);
        int i3 = Mth.floor(d11);
        MutableBlockPos mutableBlockPos = new MutableBlockPos(i, i2, i3);
        if (!((Predicate)predicate).test(mutableBlockPos)) {
            return false;
        }

        double obj3 = d - d7;
        double d12 = d3 - d9;
        double d13 = d5 - d11;
        int i4 = Mth.sign(obj3);
        int i5 = Mth.sign(d12);
        int i6 = Mth.sign(d13);
        double d14;
        if (i4 == 0) {
            d14 = Double.MAX_VALUE;
        } else {
            d14 = i4 / obj3;
        }

        double obj4;
        if (i5 == 0) {
            obj4 = Double.MAX_VALUE;
        } else {
            obj4 = i5 / d12;
        }

        double obj5;
        if (i6 == 0) {
            obj5 = Double.MAX_VALUE;
        } else {
            obj5 = i6 / d13;
        }

        double obj7;
        if (i4 > 0) {
            double obj6 = Mth.frac(d7);
            obj7 = 1.0 - obj6;
        } else {
            obj7 = Mth.frac(d7);
        }

        double obj8 = d14 * obj7;
        double d15;
        if (i5 > 0) {
            double obj9 = Mth.frac(d9);
            d15 = 1.0 - obj9;
        } else {
            d15 = Mth.frac(d9);
        }

        double obj10 = obj4 * d15;
        double d16;
        if (i6 > 0) {
            double obj11 = Mth.frac(d11);
            d16 = 1.0 - obj11;
        } else {
            d16 = Mth.frac(d11);
        }

        double obj12 = obj5 * d16;

        boolean flag;
        do {
            int obj13 = obj8 != 1.0 ? (!Double.isNaN(obj8) && !Double.isNaN(1.0) ? Double.compare(obj8, 1.0) : 1) : 0;
            if (obj13 > 0) {
                int obj14 = obj10 != 1.0 ? (!Double.isNaN(obj10) && !Double.isNaN(1.0) ? Double.compare(obj10, 1.0) : 1) : 0;
                if (obj14 > 0) {
                    int obj15 = obj12 != 1.0 ? (!Double.isNaN(obj12) && !Double.isNaN(1.0) ? Double.compare(obj12, 1.0) : 1) : 0;
                    if (obj15 > 0) {
                        return true;
                    }
                }
            }

            label171: {
                int obj16 = obj8 != obj10 ? (!Double.isNaN(obj8) && !Double.isNaN(obj10) ? Double.compare(obj8, obj10) : 1) : 0;
                if (obj16 < 0) {
                    int obj17 = obj8 != obj12 ? (!Double.isNaN(obj8) && !Double.isNaN(obj12) ? Double.compare(obj8, obj12) : 1) : 0;
                    if (obj17 < 0) {
                        i += i4;
                        obj8 += d14;
                        break label171;
                    }
                }

                int obj18 = obj8 != obj10 ? (!Double.isNaN(obj8) && !Double.isNaN(obj10) ? Double.compare(obj8, obj10) : -1) : 0;
                if (obj18 >= 0) {
                    int obj19 = obj10 != obj12 ? (!Double.isNaN(obj10) && !Double.isNaN(obj12) ? Double.compare(obj10, obj12) : 1) : 0;
                    if (obj19 < 0) {
                        i2 += i5;
                        obj10 += obj4;
                        break label171;
                    }
                }

                i3 += i6;
                obj12 += obj5;
            }

            MutableBlockPos obj20 = mutableBlockPos.set(i, i2, i3);
            flag = ((Predicate)obj).test(obj20);
        } while (flag);

        return false;
        }

}
