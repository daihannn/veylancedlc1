package ru.veylance.client.util;

import java.lang.reflect.Array;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState.SelectedGameMode;
import net.minecraft.world.Difficulty;

public class WorldCreationEnumSwitches {
    public static final int[] CASE_BY_GAME_MODE;
    public static final int[] CASE_BY_DIFFICULTY;

    static {
        int length = Array.getLength(Difficulty.values());
        int[] caseByDifficulty = new int[length];
        CASE_BY_DIFFICULTY = caseByDifficulty;

        try {
            int[] caseByDifficulty2 = CASE_BY_DIFFICULTY;
            int i = Difficulty.PEACEFUL.ordinal();
            caseByDifficulty2[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError6) {
        }

        try {
            int[] caseByDifficulty3 = CASE_BY_DIFFICULTY;
            int i2 = Difficulty.EASY.ordinal();
            caseByDifficulty3[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError5) {
        }

        try {
            int[] caseByDifficulty4 = CASE_BY_DIFFICULTY;
            int i3 = Difficulty.HARD.ordinal();
            caseByDifficulty4[i3] = 3;
        } catch (NoSuchFieldError noSuchFieldError4) {
        }

        int length2 = Array.getLength(SelectedGameMode.values());
        int[] caseByGameMode = new int[length2];
        CASE_BY_GAME_MODE = caseByGameMode;

        try {
            int[] caseByGameMode2 = CASE_BY_GAME_MODE;
            int i4 = SelectedGameMode.HARDCORE.ordinal();
            caseByGameMode2[i4] = 1;
        } catch (NoSuchFieldError noSuchFieldError3) {
        }

        try {
            int[] caseByGameMode3 = CASE_BY_GAME_MODE;
            int i5 = SelectedGameMode.CREATIVE.ordinal();
            caseByGameMode3[i5] = 2;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] caseByGameMode4 = CASE_BY_GAME_MODE;
            int i6 = SelectedGameMode.DEBUG.ordinal();
            caseByGameMode4[i6] = 3;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
