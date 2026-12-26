package ru.veylance.client.util;

import java.lang.reflect.Array;

public class BlockEspChangeSwitch {
    public static final int[] CASE_BY_CHANGE;

    static {
        int length = Array.getLength(BlockEspConfig.Change.values());
        int[] caseByChange = new int[length];
        CASE_BY_CHANGE = caseByChange;

        try {
            int[] caseByChange2 = CASE_BY_CHANGE;
            int i = BlockEspConfig.Change.ADDED.ordinal();
            caseByChange2[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] caseByChange3 = CASE_BY_CHANGE;
            int i2 = BlockEspConfig.Change.RECOLORED.ordinal();
            caseByChange3[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
