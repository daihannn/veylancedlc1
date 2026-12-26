package ru.veylance.client.gui;
import ru.veylance.client.config.ClientPaths;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;
import ru.veylance.client.util.Exceptions;

public final class MenuBackdropSettings {
    private static final Path CONFIG_PATH;
    public static final MenuBackdropSettings INSTANCE;
    public float blur = 0.3F;
    public float dim = 0.45F;
    public boolean parallax = true;
    public boolean randomStart = false;

    private MenuBackdropSettings() {
        Path obj = Files.isRegularFile(CONFIG_PATH) ? CONFIG_PATH : ClientPaths.resolvePath("veylance-menu.properties");
        if (Files.isRegularFile(obj)) {
            try (BufferedReader bufferedReader = Files.newBufferedReader(obj)) {
                Properties properties = new Properties();
                properties.load(bufferedReader);
                if (properties.containsKey("blur")) {
                    this.blur = clampUnit(Float.parseFloat(properties.getProperty("blur", "0.3")));
                    this.dim = clampUnit(Float.parseFloat(properties.getProperty("dim", "0.45")));
                    this.parallax = Boolean.parseBoolean(properties.getProperty("parallax", "true"));
                    this.randomStart = Boolean.parseBoolean(properties.getProperty("randomStart", "false"));
                    return;
                }

                return;
            } catch (Throwable failure) {
                if (!(failure instanceof Exception properties)) {
                    throw Exceptions.rethrow(failure);
                }
            }
        }

    }

    private static float clampUnit(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }

    public void save() {
        Properties properties = new Properties();
        properties.setProperty("blur", String.format(Locale.ROOT, "%.3f", this.blur));
        properties.setProperty("dim", String.format(Locale.ROOT, "%.3f", this.dim));
        properties.setProperty("parallax", Boolean.toString(this.parallax));
        properties.setProperty("randomStart", Boolean.toString(this.randomStart));

        try (BufferedWriter bufferedWriter = Files.newBufferedWriter(CONFIG_PATH)) {
            properties.store(bufferedWriter, "Veylance main menu");
        } catch (Throwable failure) {
            if (!(failure instanceof Exception ex)) {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    static {
        String[] obj = new String[0];
        Path configPath = ClientPaths.resolvePath("veylance-menu-backdrop.properties", obj);
        CONFIG_PATH = configPath;
        MenuBackdropSettings instance = new MenuBackdropSettings();
        INSTANCE = instance;
    }
}
