package ru.veylance.client.util;
import ru.veylance.client.api.VeylanceApiClient;

import java.lang.reflect.Array;

public class MessagingApiStateSwitch {
    public static final int[] CASE_BY_API_STATE;

    static {
        int length = Array.getLength(VeylanceApiClient.State.values());
        int[] caseByApiState = new int[length];
        CASE_BY_API_STATE = caseByApiState;

        try {
            int[] caseByApiState2 = CASE_BY_API_STATE;
            int i = VeylanceApiClient.State.ONLINE.ordinal();
            caseByApiState2[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError3) {
        }

        try {
            int[] caseByApiState3 = CASE_BY_API_STATE;
            int i2 = VeylanceApiClient.State.CONNECTING.ordinal();
            caseByApiState3[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] caseByApiState4 = CASE_BY_API_STATE;
            int i3 = VeylanceApiClient.State.FAILED.ordinal();
            caseByApiState4[i3] = 3;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
