package ru.veylance.client.util;

import java.lang.reflect.Array;
import net.minecraft.client.multiplayer.ServerData.State;

public class ServerPingStateSwitch {
    public static final int[] CASE_BY_PING_STATE;

    static {
        int length = Array.getLength(State.values());
        int[] caseByPingState = new int[length];
        CASE_BY_PING_STATE = caseByPingState;

        try {
            int[] caseByPingState2 = CASE_BY_PING_STATE;
            int i = State.PINGING.ordinal();
            caseByPingState2[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] caseByPingState3 = CASE_BY_PING_STATE;
            int i2 = State.UNREACHABLE.ordinal();
            caseByPingState3[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
