package zako.opt.update;

import com.mojang.blaze3d.Blaze3D;
import java.net.URI;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class UpdateUi {
    public static void open(URI url) {
        Blaze3D.openUri(url);
    }

    public static void setScreen(Screen screen) {
        Minecraft.getInstance().gui.setScreen(screen);
    }

    @Generated
    private UpdateUi() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
