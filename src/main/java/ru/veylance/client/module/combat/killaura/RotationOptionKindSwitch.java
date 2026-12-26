package ru.veylance.client.module.combat.killaura;

import java.lang.reflect.Array;

public class RotationOptionKindSwitch {
    public static final int[] CASE_BY_OPTION_KIND;

    static {
        int length = Array.getLength(CustomRotationSettings.Kind.values());
        int[] caseByOptionKind = new int[length];
        CASE_BY_OPTION_KIND = caseByOptionKind;

        try {
            int[] caseByOptionKind2 = CASE_BY_OPTION_KIND;
            int i = CustomRotationSettings.Kind.TOGGLE.ordinal();
            caseByOptionKind2[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError3) {
        }

        try {
            int[] caseByOptionKind3 = CASE_BY_OPTION_KIND;
            int i2 = CustomRotationSettings.Kind.SLIDER.ordinal();
            caseByOptionKind3[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] caseByOptionKind4 = CASE_BY_OPTION_KIND;
            int i3 = CustomRotationSettings.Kind.CHOICE.ordinal();
            caseByOptionKind4[i3] = 3;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
