package ru.veylance.client.cosmetic;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.account.ProxyManager;

import java.lang.reflect.Array;

public class CosmeticProxyBackgroundSwitches {
    public static final int[] CASE_BY_COSMETIC_SLOT;
    public static final int[] CASE_BY_CLIENT_STATE;
    public static final int[] CASE_BY_PROXY_TYPE;

    static {
        int length = Array.getLength(ProxyManager.Type.values());
        int[] caseByProxyType = new int[length];
        CASE_BY_PROXY_TYPE = caseByProxyType;

        try {
            int[] caseByProxyType2 = CASE_BY_PROXY_TYPE;
            int i = ProxyManager.Type.SOCKS5.ordinal();
            caseByProxyType2[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError19) {
        }

        try {
            int[] caseByProxyType3 = CASE_BY_PROXY_TYPE;
            int i2 = ProxyManager.Type.HTTP.ordinal();
            caseByProxyType3[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError18) {
        }

        try {
            int[] caseByProxyType4 = CASE_BY_PROXY_TYPE;
            int i3 = ProxyManager.Type.SOCKS4.ordinal();
            caseByProxyType4[i3] = 3;
        } catch (NoSuchFieldError noSuchFieldError17) {
        }

        int length2 = Array.getLength(BackgroundClientManager.State.values());
        int[] caseByClientState = new int[length2];
        CASE_BY_CLIENT_STATE = caseByClientState;

        try {
            int[] caseByClientState2 = CASE_BY_CLIENT_STATE;
            int i4 = BackgroundClientManager.State.ONLINE.ordinal();
            caseByClientState2[i4] = 1;
        } catch (NoSuchFieldError noSuchFieldError16) {
        }

        try {
            int[] caseByClientState3 = CASE_BY_CLIENT_STATE;
            int i5 = BackgroundClientManager.State.CONNECTING.ordinal();
            caseByClientState3[i5] = 2;
        } catch (NoSuchFieldError noSuchFieldError15) {
        }

        try {
            int[] caseByClientState4 = CASE_BY_CLIENT_STATE;
            int i6 = BackgroundClientManager.State.KICKED.ordinal();
            caseByClientState4[i6] = 3;
        } catch (NoSuchFieldError i3) {
        }

        try {
            int[] caseByClientState5 = CASE_BY_CLIENT_STATE;
            int i7 = BackgroundClientManager.State.OFFLINE.ordinal();
            caseByClientState5[i7] = 4;
        } catch (NoSuchFieldError noSuchFieldError14) {
        }

        try {
            int[] caseByClientState6 = CASE_BY_CLIENT_STATE;
            int i8 = BackgroundClientManager.State.CONTROLLED.ordinal();
            caseByClientState6[i8] = 5;
        } catch (NoSuchFieldError noSuchFieldError13) {
        }

        int length3 = Array.getLength(CosmeticManager.Slot.values());
        int[] caseByCosmeticSlot = new int[length3];
        CASE_BY_COSMETIC_SLOT = caseByCosmeticSlot;

        try {
            int[] caseByCosmeticSlot2 = CASE_BY_COSMETIC_SLOT;
            int i9 = CosmeticManager.Slot.HEAD.ordinal();
            caseByCosmeticSlot2[i9] = 1;
        } catch (NoSuchFieldError noSuchFieldError12) {
        }

        try {
            int[] caseByCosmeticSlot3 = CASE_BY_COSMETIC_SLOT;
            int i10 = CosmeticManager.Slot.FACE.ordinal();
            caseByCosmeticSlot3[i10] = 2;
        } catch (NoSuchFieldError noSuchFieldError11) {
        }

        try {
            int[] caseByCosmeticSlot4 = CASE_BY_COSMETIC_SLOT;
            int i11 = CosmeticManager.Slot.NECK.ordinal();
            caseByCosmeticSlot4[i11] = 3;
        } catch (NoSuchFieldError i2) {
        }

        try {
            int[] caseByCosmeticSlot5 = CASE_BY_COSMETIC_SLOT;
            int i12 = CosmeticManager.Slot.BACK.ordinal();
            caseByCosmeticSlot5[i12] = 4;
        } catch (NoSuchFieldError noSuchFieldError10) {
        }

        try {
            int[] caseByCosmeticSlot6 = CASE_BY_COSMETIC_SLOT;
            int i13 = CosmeticManager.Slot.WINGS.ordinal();
            caseByCosmeticSlot6[i13] = 5;
        } catch (NoSuchFieldError noSuchFieldError9) {
        }

        try {
            int[] caseByCosmeticSlot7 = CASE_BY_COSMETIC_SLOT;
            int i14 = CosmeticManager.Slot.WATCH.ordinal();
            caseByCosmeticSlot7[i14] = 6;
        } catch (NoSuchFieldError noSuchFieldError8) {
        }

        try {
            int[] caseByCosmeticSlot8 = CASE_BY_COSMETIC_SLOT;
            int i15 = CosmeticManager.Slot.PET.ordinal();
            caseByCosmeticSlot8[i15] = 7;
        } catch (NoSuchFieldError noSuchFieldError7) {
        }

        try {
            int[] caseByCosmeticSlot9 = CASE_BY_COSMETIC_SLOT;
            int i16 = CosmeticManager.Slot.VEHICLE.ordinal();
            caseByCosmeticSlot9[i16] = 8;
        } catch (NoSuchFieldError i) {
        }

        try {
            int[] caseByCosmeticSlot10 = CASE_BY_COSMETIC_SLOT;
            int i17 = CosmeticManager.Slot.KNIFE.ordinal();
            caseByCosmeticSlot10[i17] = 9;
        } catch (NoSuchFieldError noSuchFieldError6) {
        }

        try {
            int[] caseByCosmeticSlot11 = CASE_BY_COSMETIC_SLOT;
            int i18 = CosmeticManager.Slot.TOTEM.ordinal();
            caseByCosmeticSlot11[i18] = 10;
        } catch (NoSuchFieldError noSuchFieldError5) {
        }

        try {
            int[] caseByCosmeticSlot12 = CASE_BY_COSMETIC_SLOT;
            int i19 = CosmeticManager.Slot.GAPPLE.ordinal();
            caseByCosmeticSlot12[i19] = 11;
        } catch (NoSuchFieldError noSuchFieldError4) {
        }

        try {
            int[] caseByCosmeticSlot13 = CASE_BY_COSMETIC_SLOT;
            int i20 = CosmeticManager.Slot.ENCHANTED_GAPPLE.ordinal();
            caseByCosmeticSlot13[i20] = 12;
        } catch (NoSuchFieldError noSuchFieldError3) {
        }

        try {
            int[] caseByCosmeticSlot14 = CASE_BY_COSMETIC_SLOT;
            int i21 = CosmeticManager.Slot.ANCHOR.ordinal();
            caseByCosmeticSlot14[i21] = 13;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] caseByCosmeticSlot15 = CASE_BY_COSMETIC_SLOT;
            int i22 = CosmeticManager.Slot.CRYSTAL.ordinal();
            caseByCosmeticSlot15[i22] = 14;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
