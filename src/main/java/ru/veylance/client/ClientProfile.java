package ru.veylance.client;

import java.util.Locale;

public final class ClientProfile {
    private static volatile Object profileName = "@OperaBypass";
    private static volatile Object profileRole = "Developer";
    private static volatile Object profileUid = "—";
    private static volatile Object registeredAt = "—";
    private static volatile Object buildChannel = "";
    private static volatile Object avatarUrl = "";
    private static final long sessionStartedMillis;
    private static final Object environmentLogin;
    private static final Object environmentRole;

    private ClientProfile() {
    }

    public static String resolveLabel26() {
        return (String)(environmentLogin);
        }

    public static String resolveLabel27() {
        return (String)(environmentRole);
        }

    public static String name() {
        return (String)nameImpl();
    }

    public static String role() {
        return (String)(profileRole);
        }

    public static String uid() {
        return (String)(profileUid);
        }

    public static String registered() {
        return (String)(registeredAt);
        }

    public static String build() {
        return (String)(buildChannel);
        }

    public static String avatar() {
        return (String)(avatarUrl);
        }

    public static void process101(String var0_arg) {
        Object obj = var0_arg;
        if (obj != null && !((String)obj).isBlank()) {
            String avatarUrl2 = ((String)obj).strip();
            avatarUrl = avatarUrl2;
        }
        }

    public static void process102(String var0_arg) {
        Object obj = var0_arg;
        if (obj != null && !((String)obj).isBlank()) {
            Locale root = Locale.ROOT;
            boolean flag = ((String)obj).toLowerCase(root).contains("beta");
            String buildChannel2;
            if (flag) {
                buildChannel2 = "Beta";
            } else {
                buildChannel2 = "Release";
            }

            buildChannel = buildChannel2;
        }
        }

    public static String resolveLabel28() {
        long obj = System.currentTimeMillis();
        long sessionStartedMillis2 = sessionStartedMillis;
        long l = (obj - sessionStartedMillis2) / 60000L;
        int i = Long.compare(l, 60L);
        String str;
        if (i < 0) {
            str = (l + " мин");
        } else {
            long obj2 = l / 60L;
            Object[] args = new Object[1];
            Long l2 = l % 60L;
            args[0] = l2;
            String str2 = String.format("%02d", args);
            str = (obj2 + " ч " + str2 + " мин");
        }

        return (String)(str);
        }

    public static void process103(String var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        if (obj != null && !((String)obj).isBlank()) {
            profileUid = obj;
        }

        if (obj2 != null && !((String)obj2).isBlank()) {
            registeredAt = obj2;
        }
        }

    public static void process100(String var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        if (obj != null && !((String)obj).isBlank()) {
            profileName = obj;
        }

        if (obj2 != null && !((String)obj2).isBlank()) {
            profileRole = obj2;
        }
        }

    public static Object nameImpl() {
        return profileName;
    }

    public static Object resolveObject337(Object obj) {
        String obj2 = System.getenv((String)obj);
        String str;
        if (obj2 == null) {
            str = "";
        } else {
            str = obj2.strip();
        }

        return str;
    }

    static {
        long sessionStartedMillis2 = System.currentTimeMillis();
        sessionStartedMillis = sessionStartedMillis2;
        Object environmentLogin2 = resolveObject337("NX_SITE_LOGIN");
        environmentLogin = environmentLogin2;
        Object environmentRole2 = resolveObject337("NX_SITE_ROLE");
        environmentRole = environmentRole2;
        if (!((String)environmentLogin).isEmpty()) {
            Object profileName2 = environmentLogin;
            profileName = profileName2;
        }

        if (!((String)environmentRole).isEmpty()) {
            Object profileRole2 = environmentRole;
            profileRole = profileRole2;
        }
    }
}
