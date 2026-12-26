package ru.veylance.client.util;

import java.lang.reflect.Array;
import net.minecraft.server.packs.repository.PackCompatibility;

public class PackCompatibilitySwitch {
    public static final int[] CASE_BY_COMPATIBILITY;

    static {
        int length = Array.getLength(PackCompatibility.values());
        int[] caseByCompatibility = new int[length];
        CASE_BY_COMPATIBILITY = caseByCompatibility;

        try {
            int[] caseByCompatibility2 = CASE_BY_COMPATIBILITY;
            int i = PackCompatibility.TOO_OLD.ordinal();
            caseByCompatibility2[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] caseByCompatibility3 = CASE_BY_COMPATIBILITY;
            int i2 = PackCompatibility.TOO_NEW.ordinal();
            caseByCompatibility3[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
