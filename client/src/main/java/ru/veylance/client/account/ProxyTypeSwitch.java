package ru.veylance.client.account;

import java.lang.reflect.Array;

public class ProxyTypeSwitch {
    public static final int[] CASE_BY_PROXY_TYPE;

    static {
        int length = Array.getLength(ProxyManager.Type.values());
        int[] caseByProxyType = new int[length];
        CASE_BY_PROXY_TYPE = caseByProxyType;

        try {
            int[] caseByProxyType2 = CASE_BY_PROXY_TYPE;
            int i = ProxyManager.Type.SOCKS5.ordinal();
            caseByProxyType2[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError3) {
        }

        try {
            int[] caseByProxyType3 = CASE_BY_PROXY_TYPE;
            int i2 = ProxyManager.Type.SOCKS4.ordinal();
            caseByProxyType3[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] caseByProxyType4 = CASE_BY_PROXY_TYPE;
            int i3 = ProxyManager.Type.HTTP.ordinal();
            caseByProxyType4[i3] = 3;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
