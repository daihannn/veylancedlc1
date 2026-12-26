package ru.veylance.client.cosmetic;

import java.lang.reflect.Array;

public class CosmeticAnimationDriverSwitch {
    public static final int[] CASE_BY_DRIVER;

    static {
        int length = Array.getLength(AnimatedCosmeticAsset.Driver.values());
        int[] caseByDriver = new int[length];
        CASE_BY_DRIVER = caseByDriver;

        try {
            int[] caseByDriver2 = CASE_BY_DRIVER;
            int i = AnimatedCosmeticAsset.Driver.CAPE.ordinal();
            caseByDriver2[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError6) {
        }

        try {
            int[] caseByDriver3 = CASE_BY_DRIVER;
            int i2 = AnimatedCosmeticAsset.Driver.LEGS_FRONT.ordinal();
            caseByDriver3[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError5) {
        }

        try {
            int[] caseByDriver4 = CASE_BY_DRIVER;
            int i3 = AnimatedCosmeticAsset.Driver.LEGS_BACK.ordinal();
            caseByDriver4[i3] = 3;
        } catch (NoSuchFieldError noSuchFieldError4) {
        }

        try {
            int[] caseByDriver5 = CASE_BY_DRIVER;
            int i4 = AnimatedCosmeticAsset.Driver.SPRING.ordinal();
            caseByDriver5[i4] = 4;
        } catch (NoSuchFieldError noSuchFieldError3) {
        }

        try {
            int[] caseByDriver6 = CASE_BY_DRIVER;
            int i5 = AnimatedCosmeticAsset.Driver.SWAY.ordinal();
            caseByDriver6[i5] = 5;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] caseByDriver7 = CASE_BY_DRIVER;
            int i6 = AnimatedCosmeticAsset.Driver.CLOTH.ordinal();
            caseByDriver7[i6] = 6;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
