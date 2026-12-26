package ru.veylance.client.util;

import java.lang.reflect.Array;
import net.minecraft.world.Difficulty;

public class DangerZoneDifficultySwitch {
    public static final int[] difficultyCases;

    static {
        int length = Array.getLength(Difficulty.values());
        int[] difficultyCases2 = new int[length];
        difficultyCases = difficultyCases2;

        try {
            int[] difficultyCases3 = difficultyCases;
            int i = Difficulty.PEACEFUL.ordinal();
            difficultyCases3[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError3) {
        }

        try {
            int[] difficultyCases4 = difficultyCases;
            int i2 = Difficulty.EASY.ordinal();
            difficultyCases4[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] difficultyCases5 = difficultyCases;
            int i3 = Difficulty.HARD.ordinal();
            difficultyCases5[i3] = 3;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
