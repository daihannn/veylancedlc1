package ru.veylance.client.util;

import java.lang.reflect.Array;

public class PredictionKindSwitch {
    public static final int[] kindCases;

    static {
        int length = Array.getLength(ProjectilePrediction.Kind.values());
        int[] kindCases2 = new int[length];
        kindCases = kindCases2;

        try {
            int[] kindCases3 = kindCases;
            int i = ProjectilePrediction.Kind.PEARL.ordinal();
            kindCases3[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError5) {
        }

        try {
            int[] kindCases4 = kindCases;
            int i2 = ProjectilePrediction.Kind.ARROW.ordinal();
            kindCases4[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError4) {
        }

        try {
            int[] kindCases5 = kindCases;
            int i3 = ProjectilePrediction.Kind.ITEM.ordinal();
            kindCases5[i3] = 3;
        } catch (NoSuchFieldError noSuchFieldError3) {
        }

        try {
            int[] kindCases6 = kindCases;
            int i4 = ProjectilePrediction.Kind.POTION.ordinal();
            kindCases6[i4] = 4;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] kindCases7 = kindCases;
            int i5 = ProjectilePrediction.Kind.OTHER.ordinal();
            kindCases7[i5] = 5;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
