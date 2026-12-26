package zako.opt.block;

import lombok.Generated;
import net.minecraft.client.Minecraft;

public final class Terrain {
    public static void rebuild() {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.level != null && mc.levelRenderer != null) {
            mc.levelRenderer.invalidateCompiledGeometry(mc.level, mc.options, mc.gameRenderer.mainCamera(), mc.getBlockColors());
        }
    }

    @Generated
    private Terrain() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
