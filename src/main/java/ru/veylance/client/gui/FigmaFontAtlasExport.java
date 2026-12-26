package ru.veylance.client.gui;

import java.lang.reflect.Method;
import java.nio.file.Path;

public final class FigmaFontAtlasExport {
    private FigmaFontAtlasExport() {}

    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            throw new IllegalArgumentException("Expected font resource directory");
        }
        Path directory = Path.of(args[0]);
        Method build = CustomFontAtlasCache.class.getDeclaredMethod("build", Path.class, boolean.class, Path.class, Path.class);
        build.setAccessible(true);
        for (String name : new String[]{"google_sans_flex_regular", "google_sans_flex_medium", "google_sans_flex_semibold", "google_sans_flex_extrabold", "unbounded_semibold", "geist_bold"}) {
            Path source = directory.resolve(name.equals("geist_bold") ? "Geist-Bold.ttf" : name.equals("unbounded_semibold") ? "Unbounded-SemiBold.ttf" : name + ".ttf");
            build.invoke(null, source, false, directory.resolve(name + ".json"), directory.resolve(name + ".png"));
            System.out.println("Generated " + name);
        }
    }
}
