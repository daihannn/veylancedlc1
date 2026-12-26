package ru.veylance.client.util;

import java.lang.reflect.Array;

public class NavigationMoveKindSwitch {
    public static final int[] CASE_BY_MOVE_KIND;

    static {
        int length = Array.getLength(NavigationMoveKind.values());
        int[] caseByMoveKind = new int[length];
        CASE_BY_MOVE_KIND = caseByMoveKind;

        try {
            int[] caseByMoveKind2 = CASE_BY_MOVE_KIND;
            int i = NavigationMoveKind.ASCEND.ordinal();
            caseByMoveKind2[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError3) {
        }

        try {
            int[] caseByMoveKind3 = CASE_BY_MOVE_KIND;
            int i2 = NavigationMoveKind.PARKOUR.ordinal();
            caseByMoveKind3[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] caseByMoveKind4 = CASE_BY_MOVE_KIND;
            int i3 = NavigationMoveKind.SWIM.ordinal();
            caseByMoveKind4[i3] = 3;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
