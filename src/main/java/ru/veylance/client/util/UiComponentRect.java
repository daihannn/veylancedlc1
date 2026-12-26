package ru.veylance.client.util;
import ru.veylance.client.gui.UiDrawing;


public record UiComponentRect(float x, float y, float w, float h) {
    public boolean contains(double d, double d2) {
        return containsImpl(this, d, d2);
    }

    @Override
    public final String toString() {
        Object instance = this;
        return (String)(buildText102((UiComponentRect)instance));
        }

    @Override
    public final int hashCode() {
        Object instance = this;
        return calcNum236((UiComponentRect)instance);
        }

    @Override
    public final boolean equals(Object obj) {
        return equalsImpl(this, obj);
    }

    public float x() {
        return runStep50(this);
    }

    public float y() {
        return runStep79(this);
    }

    public float w() {
        return runStep151(this);
    }

    public float h() {
        return runStep126(this);
    }

    private static String buildText102(UiComponentRect rect) {
        return RecordSupport.toString(rect, UiComponentRect.class, "x;y;w;h", "1:x\n1:y\n1:w\n1:h");
    }

    private static int calcNum236(UiComponentRect rect) {
        return RecordSupport.hashCode(rect, UiComponentRect.class, "x;y;w;h", "1:x\n1:y\n1:w\n1:h");
    }

    private static boolean evalCheck484(UiComponentRect rect, Object obj) {
        return RecordSupport.equals(rect, obj, UiComponentRect.class, "x;y;w;h", "1:x\n1:y\n1:w\n1:h");
    }

    public static boolean containsImpl(Object instance, double d, double d2) {
        float obj = (float)d;
        float f = (float)d2;
        float x = ((UiComponentRect)instance).x;
        float y = ((UiComponentRect)instance).y;
        float w = ((UiComponentRect)instance).w;
        float h = ((UiComponentRect)instance).h;
        return UiDrawing.check20(obj, f, x, y, w, h);
    }

    public static boolean equalsImpl(Object instance, Object obj) {
        return evalCheck484((UiComponentRect)instance, obj);
    }

    public static float runStep126(Object obj) {
        return ((UiComponentRect)obj).h;
    }

    public static float runStep151(Object obj) {
        return ((UiComponentRect)obj).w;
    }

    public static float runStep50(Object obj) {
        return ((UiComponentRect)obj).x;
    }

    public static float runStep79(Object obj) {
        return ((UiComponentRect)obj).y;
    }
}
