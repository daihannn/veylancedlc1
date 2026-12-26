package ru.veylance.client.util;


public record ClientSupportGhost(String key, ThemeManager.Theme theme, float x, float y, float[] left) {
    @Override
    public final String toString() {
        return RecordSupport.toString(this, ClientSupportGhost.class, "key;theme;x;y;left", "1:key\n1:theme\n1:x\n1:y\n1:left");
    }

    @Override
    public final int hashCode() {
        return RecordSupport.hashCode(this, ClientSupportGhost.class, "key;theme;x;y;left", "1:key\n1:theme\n1:x\n1:y\n1:left");
    }

    @Override
    public final boolean equals(Object obj) {
        return RecordSupport.equals(this, obj, ClientSupportGhost.class, "key;theme;x;y;left", "1:key\n1:theme\n1:x\n1:y\n1:left");
    }
}
