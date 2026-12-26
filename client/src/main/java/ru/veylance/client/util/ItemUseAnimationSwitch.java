package ru.veylance.client.util;

import java.lang.reflect.Array;
import net.minecraft.world.item.ItemUseAnimation;

public class ItemUseAnimationSwitch {
    public static final int[] CASE_BY_USE_ANIMATION;

    static {
        int length = Array.getLength(ItemUseAnimation.values());
        int[] caseByUseAnimation = new int[length];
        CASE_BY_USE_ANIMATION = caseByUseAnimation;

        try {
            int[] caseByUseAnimation2 = CASE_BY_USE_ANIMATION;
            int i = ItemUseAnimation.BOW.ordinal();
            caseByUseAnimation2[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError6) {
        }

        try {
            int[] caseByUseAnimation3 = CASE_BY_USE_ANIMATION;
            int i2 = ItemUseAnimation.CROSSBOW.ordinal();
            caseByUseAnimation3[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError5) {
        }

        try {
            int[] caseByUseAnimation4 = CASE_BY_USE_ANIMATION;
            int i3 = ItemUseAnimation.TRIDENT.ordinal();
            caseByUseAnimation4[i3] = 3;
        } catch (NoSuchFieldError noSuchFieldError4) {
        }

        try {
            int[] caseByUseAnimation5 = CASE_BY_USE_ANIMATION;
            int i4 = ItemUseAnimation.SPEAR.ordinal();
            caseByUseAnimation5[i4] = 4;
        } catch (NoSuchFieldError noSuchFieldError3) {
        }

        try {
            int[] caseByUseAnimation6 = CASE_BY_USE_ANIMATION;
            int i5 = ItemUseAnimation.SPYGLASS.ordinal();
            caseByUseAnimation6[i5] = 5;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] caseByUseAnimation7 = CASE_BY_USE_ANIMATION;
            int i6 = ItemUseAnimation.BRUSH.ordinal();
            caseByUseAnimation7[i6] = 6;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
