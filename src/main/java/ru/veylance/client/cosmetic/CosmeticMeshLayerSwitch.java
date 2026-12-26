package ru.veylance.client.cosmetic;

import java.lang.reflect.Array;

public class CosmeticMeshLayerSwitch {
    public static final int[] CASE_BY_LAYER;

    static {
        int length = Array.getLength(CosmeticMesh.Layer.values());
        int[] caseByLayer = new int[length];
        CASE_BY_LAYER = caseByLayer;

        try {
            int[] caseByLayer2 = CASE_BY_LAYER;
            int i = CosmeticMesh.Layer.SOLID.ordinal();
            caseByLayer2[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError3) {
        }

        try {
            int[] caseByLayer3 = CASE_BY_LAYER;
            int i2 = CosmeticMesh.Layer.GLOW.ordinal();
            caseByLayer3[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] caseByLayer4 = CASE_BY_LAYER;
            int i3 = CosmeticMesh.Layer.TRANSLUCENT.ordinal();
            caseByLayer4[i3] = 3;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
