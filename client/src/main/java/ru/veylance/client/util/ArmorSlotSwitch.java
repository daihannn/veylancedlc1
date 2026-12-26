package ru.veylance.client.util;

import java.lang.reflect.Array;
import net.minecraft.world.entity.EquipmentSlot;

public class ArmorSlotSwitch {
    public static final int[] slotCases;

    static {
        int length = Array.getLength(EquipmentSlot.values());
        int[] slotCases2 = new int[length];
        slotCases = slotCases2;

        try {
            int[] slotCases3 = slotCases;
            int i = EquipmentSlot.HEAD.ordinal();
            slotCases3[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError4) {
        }

        try {
            int[] slotCases4 = slotCases;
            int i2 = EquipmentSlot.CHEST.ordinal();
            slotCases4[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError3) {
        }

        try {
            int[] slotCases5 = slotCases;
            int i3 = EquipmentSlot.LEGS.ordinal();
            slotCases5[i3] = 3;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] slotCases6 = slotCases;
            int i4 = EquipmentSlot.FEET.ordinal();
            slotCases6[i4] = 4;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
