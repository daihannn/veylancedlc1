package ru.veylance.client.util;

import java.util.List;

public final class ThemePresets {
    public static final List<String> NAMES = List.of("Dark", "Light", "Blur", "Paper", "Classic");
    // Saved themes and renderer palettes use stable IDs. Classic is a ClickGUI-only choice.
    private static final List<Integer> IDS = List.of(0, 1, 2, 5, 6);
    static final List<Integer> CARDS = List.of(0, 1, 2, 5);

    private ThemePresets() {}

    public static int index(int id) {
        return Math.max(0, IDS.indexOf(id));
    }

    public static int id(int index) {
        return index >= 0 && index < IDS.size() ? IDS.get(index) : 0;
    }

    static int normalize(int id) {
        return id(index(id));
    }
}
