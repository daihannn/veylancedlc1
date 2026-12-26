package ru.veylance.client.util;
import ru.veylance.client.module.ModuleCategory;

import java.lang.reflect.Array;

public class ModuleCategorySwitch {
    public static final int[] CASE_BY_CATEGORY;

    static {
        int length = Array.getLength(ModuleCategory.values());
        int[] caseByCategory = new int[length];
        CASE_BY_CATEGORY = caseByCategory;

        try {
            int[] caseByCategory2 = CASE_BY_CATEGORY;
            int i = ModuleCategory.COMBAT.ordinal();
            caseByCategory2[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError4) {
        }

        try {
            int[] caseByCategory3 = CASE_BY_CATEGORY;
            int i2 = ModuleCategory.MOVEMENT.ordinal();
            caseByCategory3[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError3) {
        }

        try {
            int[] caseByCategory4 = CASE_BY_CATEGORY;
            int i3 = ModuleCategory.VISUALS.ordinal();
            caseByCategory4[i3] = 3;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] caseByCategory5 = CASE_BY_CATEGORY;
            int i4 = ModuleCategory.PLAYER.ordinal();
            caseByCategory5[i4] = 4;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
