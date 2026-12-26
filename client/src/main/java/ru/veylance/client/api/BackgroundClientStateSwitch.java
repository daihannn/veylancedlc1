package ru.veylance.client.api;

import java.lang.reflect.Array;

public class BackgroundClientStateSwitch {
    public static final int[] CASE_BY_CLIENT_STATE;

    static {
        int length = Array.getLength(BackgroundClientManager.State.values());
        int[] caseByClientState = new int[length];
        CASE_BY_CLIENT_STATE = caseByClientState;

        try {
            int[] caseByClientState2 = CASE_BY_CLIENT_STATE;
            int i = BackgroundClientManager.State.ONLINE.ordinal();
            caseByClientState2[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError5) {
        }

        try {
            int[] caseByClientState3 = CASE_BY_CLIENT_STATE;
            int i2 = BackgroundClientManager.State.CONNECTING.ordinal();
            caseByClientState3[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError4) {
        }

        try {
            int[] caseByClientState4 = CASE_BY_CLIENT_STATE;
            int i3 = BackgroundClientManager.State.KICKED.ordinal();
            caseByClientState4[i3] = 3;
        } catch (NoSuchFieldError noSuchFieldError3) {
        }

        try {
            int[] caseByClientState5 = CASE_BY_CLIENT_STATE;
            int i4 = BackgroundClientManager.State.OFFLINE.ordinal();
            caseByClientState5[i4] = 4;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] caseByClientState6 = CASE_BY_CLIENT_STATE;
            int i5 = BackgroundClientManager.State.CONTROLLED.ordinal();
            caseByClientState6[i5] = 5;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
