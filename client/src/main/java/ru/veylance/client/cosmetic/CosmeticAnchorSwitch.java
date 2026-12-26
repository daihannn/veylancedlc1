package ru.veylance.client.cosmetic;

import java.lang.reflect.Array;

public class CosmeticAnchorSwitch {
    public static final int[] CASE_BY_ANCHOR;

    static {
        int length = Array.getLength(CosmeticModel.Anchor.values());
        int[] caseByAnchor = new int[length];
        CASE_BY_ANCHOR = caseByAnchor;

        try {
            int[] caseByAnchor2 = CASE_BY_ANCHOR;
            int i = CosmeticModel.Anchor.HEAD.ordinal();
            caseByAnchor2[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError7) {
        }

        try {
            int[] caseByAnchor3 = CASE_BY_ANCHOR;
            int i2 = CosmeticModel.Anchor.BODY.ordinal();
            caseByAnchor3[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError6) {
        }

        try {
            int[] caseByAnchor4 = CASE_BY_ANCHOR;
            int i3 = CosmeticModel.Anchor.RIGHT_ARM.ordinal();
            caseByAnchor4[i3] = 3;
        } catch (NoSuchFieldError noSuchFieldError5) {
        }

        try {
            int[] caseByAnchor5 = CASE_BY_ANCHOR;
            int i4 = CosmeticModel.Anchor.LEFT_ARM.ordinal();
            caseByAnchor5[i4] = 4;
        } catch (NoSuchFieldError noSuchFieldError4) {
        }

        try {
            int[] caseByAnchor6 = CASE_BY_ANCHOR;
            int i5 = CosmeticModel.Anchor.RIGHT_LEG.ordinal();
            caseByAnchor6[i5] = 5;
        } catch (NoSuchFieldError noSuchFieldError3) {
        }

        try {
            int[] caseByAnchor7 = CASE_BY_ANCHOR;
            int i6 = CosmeticModel.Anchor.LEFT_LEG.ordinal();
            caseByAnchor7[i6] = 6;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] caseByAnchor8 = CASE_BY_ANCHOR;
            int i7 = CosmeticModel.Anchor.ROOT.ordinal();
            caseByAnchor8[i7] = 7;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
