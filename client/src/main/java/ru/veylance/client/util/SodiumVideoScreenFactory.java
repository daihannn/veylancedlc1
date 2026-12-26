package ru.veylance.client.util;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;

public final class SodiumVideoScreenFactory {
    private SodiumVideoScreenFactory() {
    }

    public static Screen sodiumVideo(Screen screen) {
        if (!FabricLoader.getInstance().isModLoaded("sodium")) {
            return null;
        }

        try {
            return (Screen)Class.forName("net.caffeinemc.mods.sodium.client.gui.VideoSettingsScreen")
                .getMethod("createScreen", Screen.class)
                .invoke(null, screen);
        } catch (Throwable err) {
            if (!(err instanceof RuntimeException) && !(err instanceof LinkageError) && !(err instanceof ReflectiveOperationException)) {
                throw Exceptions.rethrow(err);
            } else {
                return null;
            }
        }

    }
}
