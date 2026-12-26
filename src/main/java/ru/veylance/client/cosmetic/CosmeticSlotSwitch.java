package ru.veylance.client.cosmetic;

import java.lang.reflect.Array;

public class CosmeticSlotSwitch {
    public static final int[] CASE_BY_SLOT;

    static {
        int length = Array.getLength(CosmeticManager.Slot.values());
        int[] caseBySlot = new int[length];
        CASE_BY_SLOT = caseBySlot;

        try {
            int[] caseBySlot2 = CASE_BY_SLOT;
            int i = CosmeticManager.Slot.WATCH.ordinal();
            caseBySlot2[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError3) {
        }

        try {
            int[] caseBySlot3 = CASE_BY_SLOT;
            int i2 = CosmeticManager.Slot.BACK.ordinal();
            caseBySlot3[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] caseBySlot4 = CASE_BY_SLOT;
            int i3 = CosmeticManager.Slot.WINGS.ordinal();
            caseBySlot4[i3] = 3;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
