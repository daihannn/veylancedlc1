package zako.opt;

import lombok.Generated;
import net.minecraft.client.Minecraft;

public final class DebugToggle {
    public static void toggle() {
        Minecraft.getInstance().debugEntries.toggleDebugOverlay();
    }

    public static boolean visible() {
        return Minecraft.getInstance().debugEntries.isOverlayVisible();
    }

    @Generated
    private DebugToggle() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
