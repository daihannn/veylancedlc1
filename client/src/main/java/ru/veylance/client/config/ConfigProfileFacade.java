package ru.veylance.client.config;

import java.util.List;

public final class ConfigProfileFacade {
    private ConfigProfileFacade() {
    }

    public static long getChangeCounter() {
        return ConfigProfileStore.INSTANCE.getChangeCounter();
    }

    public static List names() {
        return ConfigProfileStore.INSTANCE.names();
    }

    public static boolean save(String str) {
        return ConfigProfileStore.INSTANCE.save(str);
    }

    public static boolean load(String str) {
        return ConfigProfileStore.INSTANCE.load(str);
    }

    public static boolean remove(String str) {
        return ConfigProfileStore.INSTANCE.delete(str);
    }

    public static String date(String str) {
        return ConfigProfileStore.INSTANCE.date(str);
    }
}
