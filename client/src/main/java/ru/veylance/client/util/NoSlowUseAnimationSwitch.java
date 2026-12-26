package ru.veylance.client.util;

import java.lang.reflect.Array;
import net.minecraft.world.item.ItemUseAnimation;

public class NoSlowUseAnimationSwitch {
    public static final int[] CASE_BY_USE_ANIMATION;

    static {
        int length = Array.getLength(ItemUseAnimation.values());
        int[] caseByUseAnimation = new int[length];
        CASE_BY_USE_ANIMATION = caseByUseAnimation;

        try {
            int[] caseByUseAnimation2 = CASE_BY_USE_ANIMATION;
            int i = ItemUseAnimation.EAT.ordinal();
            caseByUseAnimation2[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError3) {
        }

        try {
            int[] caseByUseAnimation3 = CASE_BY_USE_ANIMATION;
            int i2 = ItemUseAnimation.DRINK.ordinal();
            caseByUseAnimation3[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] caseByUseAnimation4 = CASE_BY_USE_ANIMATION;
            int i3 = ItemUseAnimation.BOW.ordinal();
            caseByUseAnimation4[i3] = 3;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
