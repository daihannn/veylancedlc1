package ru.veylance.client.util;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public final class WidgetSoundSuppression {
    private static final Set MUTED_WIDGETS;

    private WidgetSoundSuppression() {
    }

    public static Object mute(Object widget) {
        MUTED_WIDGETS.add(widget);
        return widget;
    }

    public static boolean isMuted(Object widget) {
        return MUTED_WIDGETS.contains(widget);
    }

    static {
        Set mutedWidgets = Collections.newSetFromMap(new WeakHashMap());
        MUTED_WIDGETS = mutedWidgets;
    }
}
