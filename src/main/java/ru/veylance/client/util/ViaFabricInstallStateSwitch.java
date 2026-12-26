package ru.veylance.client.util;

import java.lang.reflect.Array;

public class ViaFabricInstallStateSwitch {
    public static final int[] CASE_BY_INSTALL_STATE;

    static {
        int length = Array.getLength(ClientKindState.values());
        int[] caseByInstallState = new int[length];
        CASE_BY_INSTALL_STATE = caseByInstallState;

        try {
            int[] caseByInstallState2 = CASE_BY_INSTALL_STATE;
            int i = ClientKindState.DONE.ordinal();
            caseByInstallState2[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] caseByInstallState3 = CASE_BY_INSTALL_STATE;
            int i2 = ClientKindState.FAILED.ordinal();
            caseByInstallState3[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
