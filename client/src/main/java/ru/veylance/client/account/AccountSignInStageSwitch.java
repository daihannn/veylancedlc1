package ru.veylance.client.account;

import java.lang.reflect.Array;

public class AccountSignInStageSwitch {
    public static final int[] CASE_BY_SIGN_IN_STAGE;

    static {
        int length = Array.getLength(MicrosoftSignInSession.Stage.values());
        int[] caseBySignInStage = new int[length];
        CASE_BY_SIGN_IN_STAGE = caseBySignInStage;

        try {
            int[] caseBySignInStage2 = CASE_BY_SIGN_IN_STAGE;
            int i = MicrosoftSignInSession.Stage.REQUESTING.ordinal();
            caseBySignInStage2[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError4) {
        }

        try {
            int[] caseBySignInStage3 = CASE_BY_SIGN_IN_STAGE;
            int i2 = MicrosoftSignInSession.Stage.WAITING.ordinal();
            caseBySignInStage3[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError3) {
        }

        try {
            int[] caseBySignInStage4 = CASE_BY_SIGN_IN_STAGE;
            int i3 = MicrosoftSignInSession.Stage.SIGNING_IN.ordinal();
            caseBySignInStage4[i3] = 3;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] caseBySignInStage5 = CASE_BY_SIGN_IN_STAGE;
            int i4 = MicrosoftSignInSession.Stage.FAILED.ordinal();
            caseBySignInStage5[i4] = 4;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
