package ru.veylance.client.hud;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public interface HudWidget {
    public HudSettings.Widget id();

    public float width(Minecraft mc);

    public float height(Minecraft mc);

    public void render(GuiGraphicsExtractor graphics, Minecraft mc, float f, float f2);

    default boolean isVisible(Minecraft minecraft) {
        return true;
    }

    default List parts() {
        return List.of();
    }

    default List toggles() {
        return List.of();
    }

    default boolean check60() {
        return true;
    }

    default void tick(Minecraft minecraft) {
    }

    default void update(Minecraft minecraft, float deltaSeconds) {
    }
}
