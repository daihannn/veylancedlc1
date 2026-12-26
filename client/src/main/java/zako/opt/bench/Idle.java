package zako.opt.bench;

import lombok.Generated;
import net.minecraft.client.Minecraft;

public final class Idle {
    public static void keepAwake() {
        Minecraft.getInstance().getFramerateLimitTracker().onInputReceived();
    }

    @Generated
    private Idle() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
