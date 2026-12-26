package ru.veylance.client.util;

import java.lang.reflect.Array;
import net.minecraft.client.gui.TextAlignment;

public class TextAlignmentSwitch {
    public static final int[] CASE_BY_ALIGNMENT;

    static {
        int length = Array.getLength(TextAlignment.values());
        int[] caseByAlignment = new int[length];
        CASE_BY_ALIGNMENT = caseByAlignment;

        try {
            int[] caseByAlignment2 = CASE_BY_ALIGNMENT;
            int i = TextAlignment.LEFT.ordinal();
            caseByAlignment2[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError3) {
        }

        try {
            int[] caseByAlignment3 = CASE_BY_ALIGNMENT;
            int i2 = TextAlignment.CENTER.ordinal();
            caseByAlignment3[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] caseByAlignment4 = CASE_BY_ALIGNMENT;
            int i3 = TextAlignment.RIGHT.ordinal();
            caseByAlignment4[i3] = 3;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
