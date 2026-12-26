package ru.veylance.client.util;

import java.lang.reflect.Array;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.Difficulty;

public class CrystalCalculationSwitches {
    public static final int[] difficultyCases;
    public static final int[] axisCases;

    static {
        int length = Array.getLength(Axis.values());
        int[] axisCases2 = new int[length];
        axisCases = axisCases2;

        try {
            int[] axisCases3 = axisCases;
            int i = Axis.X.ordinal();
            axisCases3[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError6) {
        }

        try {
            int[] axisCases4 = axisCases;
            int i2 = Axis.Y.ordinal();
            axisCases4[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError5) {
        }

        try {
            int[] axisCases5 = axisCases;
            int i3 = Axis.Z.ordinal();
            axisCases5[i3] = 3;
        } catch (NoSuchFieldError noSuchFieldError4) {
        }

        int length2 = Array.getLength(Difficulty.values());
        int[] difficultyCases2 = new int[length2];
        difficultyCases = difficultyCases2;

        try {
            int[] difficultyCases3 = difficultyCases;
            int i4 = Difficulty.PEACEFUL.ordinal();
            difficultyCases3[i4] = 1;
        } catch (NoSuchFieldError noSuchFieldError3) {
        }

        try {
            int[] difficultyCases4 = difficultyCases;
            int i5 = Difficulty.EASY.ordinal();
            difficultyCases4[i5] = 2;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] difficultyCases5 = difficultyCases;
            int i6 = Difficulty.HARD.ordinal();
            difficultyCases5[i6] = 3;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
