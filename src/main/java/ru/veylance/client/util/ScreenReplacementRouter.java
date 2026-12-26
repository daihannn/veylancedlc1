package ru.veylance.client.util;
import ru.veylance.client.gui.CreateWorldScreen;
import ru.veylance.client.gui.DisconnectedScreen;
import ru.veylance.client.hud.HudEditorScreen;
import ru.veylance.client.gui.MainMenuScreen;
import ru.veylance.client.gui.MultiplayerScreen;
import ru.veylance.client.gui.WorldSelectionScreen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import ru.veylance.mixin.DisconnectedScreenAccessor;
import ru.veylance.mixin.JoinMultiplayerScreenAccessor;
import ru.veylance.mixin.SelectWorldScreenAccessor;

public final class ScreenReplacementRouter {
    private ScreenReplacementRouter() {
    }

    public static Screen replace(Screen screen) {
        if (screen == null) {
            return null;
        }

        if (ModuleSuspension.isSuspended()) {
            String name = screen.getClass().getName();
            if (!name.startsWith("client.ru.veylance.clickgui.") && !name.equals("client.ru.veylance.hud.HudEditorScreen")) {
                return screen;
            } else {
                return Minecraft.getInstance().level == null ? new TitleScreen() : null;
            }
        } else {
            Class obj = screen.getClass();
            if (obj == TitleScreen.class) {
                return new MainMenuScreen();
            } else if (obj == SelectWorldScreen.class) {
                return screen;
            } else if (obj == JoinMultiplayerScreen.class) {
                return screen;
            } else if (obj == net.minecraft.client.gui.screens.worldselection.CreateWorldScreen.class) {
                return screen;
            } else if (obj == net.minecraft.client.gui.screens.DisconnectedScreen.class) {
                DisconnectedScreenAccessor obj2 = (DisconnectedScreenAccessor)screen;
                return new DisconnectedScreen(obj2.veylance$parent(), screen.getTitle(), obj2.veylance$details());
            } else {
                return screen;
            }
        }
    }

    private static Screen parent(Screen screen) {
        return screen instanceof TitleScreen && screen.getClass() == TitleScreen.class ? new MainMenuScreen() : screen;
    }
}

