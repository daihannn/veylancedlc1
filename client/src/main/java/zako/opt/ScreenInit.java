package zako.opt;

import lombok.Generated;
import net.minecraft.client.gui.screens.Screen;

public final class ScreenInit {
    public static void init(Screen screen, int width, int height) {
        screen.init(width, height);
    }

    @Generated
    private ScreenInit() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
