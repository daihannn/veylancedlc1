package ru.veylance.client.gui;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.slf4j.Logger;
import ru.veylance.client.util.RecordSupport;

public final class ScreenButtonHarvester {
    private static final Logger logger1;

    private ScreenButtonHarvester() {
    }

    public static List harvest(Screen screen, int i, int i2, Set set) {
        ArrayList obj = new ArrayList();

        try {
            screen.init(i, i2);

            for (GuiEventListener guiEventListener : screen.children()) {
                if (guiEventListener instanceof AbstractButton abstractButton
                    && abstractButton.visible
                    && !(abstractButton instanceof CycleButton)
                    && !((Object)abstractButton instanceof AbstractSliderButton)
                    && !(abstractButton.getMessage().getContents() instanceof TranslatableContents translatableContents && set.contains(translatableContents.getKey()))) {
                    String obj2 = abstractButton.getMessage().getString().strip();
                    if (!obj2.isEmpty()) {
                        obj.add(new ScreenButtonHarvester.Entry(obj2, abstractButton));
                    }
                }
            }
        } catch (RuntimeException failure) {
            logger1.warn("Could not collect mod buttons from {}", screen.getClass().getSimpleName(), failure);
        } finally {
            try {
                screen.removed();
            } catch (RuntimeException runtimeException) {
            }
        }

        return obj;
    }

    static {
        Logger logger = LogUtils.getLogger();
        logger1 = logger;
    }

    public record Entry(String label, AbstractButton button) {
        public void press() {
            this.button.onPress(new MouseButtonEvent(this.button.getX() + 1, this.button.getY() + 1, new MouseButtonInfo(0, 0)));
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, ScreenButtonHarvester.Entry.class, "label;button", "1:label\n1:button");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, ScreenButtonHarvester.Entry.class, "label;button", "1:label\n1:button");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, ScreenButtonHarvester.Entry.class, "label;button", "1:label\n1:button");
        }
    }
}
