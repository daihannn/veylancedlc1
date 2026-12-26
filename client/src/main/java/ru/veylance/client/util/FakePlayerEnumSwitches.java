package ru.veylance.client.util;

import java.lang.reflect.Array;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EquipmentSlot;

public class FakePlayerEnumSwitches {
    public static final int[] CASE_BY_EQUIPMENT_SLOT;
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

        int length2 = Array.getLength(EquipmentSlot.values());
        int[] caseByEquipmentSlot = new int[length2];
        CASE_BY_EQUIPMENT_SLOT = caseByEquipmentSlot;

        try {
            int[] caseByEquipmentSlot2 = CASE_BY_EQUIPMENT_SLOT;
            int i4 = EquipmentSlot.HEAD.ordinal();
            caseByEquipmentSlot2[i4] = 1;
        } catch (NoSuchFieldError noSuchFieldError3) {
        }

        try {
            int[] caseByEquipmentSlot3 = CASE_BY_EQUIPMENT_SLOT;
            int i5 = EquipmentSlot.CHEST.ordinal();
            caseByEquipmentSlot3[i5] = 2;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] caseByEquipmentSlot4 = CASE_BY_EQUIPMENT_SLOT;
            int i6 = EquipmentSlot.LEGS.ordinal();
            caseByEquipmentSlot4[i6] = 3;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
