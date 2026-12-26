package zako.opt.hud;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import zako.opt.feature.Features;

public final class HudCache {
    private static TextureTarget target;
    private static RenderTarget main;
    private static boolean active;
    private static boolean refresh;
    private static boolean drawing;
    private static boolean extracted;
    private static long lastRefresh;
    public static boolean suppressLiveParts;
    public static boolean pipPrepare;

    public static void beginFrame(boolean renderLevel) {
        Minecraft mc = Minecraft.getInstance();
        boolean was = active;
        long now = System.nanoTime();
        active = HudWorth.update(now, MonitorRate.intervalNs(now))
            && Features.HUD_CACHE.on
            && !HudWorth.isMainSwapped()
            && renderLevel
            && mc.level != null
            && HudGpu.noScreen(mc);
        if (!active) {
            HudDelta.idle();
        } else {
            main = HudGpu.mainTarget(mc);
            int w = mc.getWindow().getWidth();
            int h = mc.getWindow().getHeight();
            refresh = !was || target == null || target.width != w || target.height != h || now - lastRefresh >= MonitorRate.intervalNs(now);
            HudDelta.frame(refresh, mc.getDeltaTracker().getGameTimeDeltaTicks());
            if (refresh) {
                lastRefresh = now;
                if (target == null) {
                    target = HudGpu.createTarget(w, h);
                } else if (target.width != w || target.height != h) {
                    target.resize(w, h);
                }
            }
        }
    }

    public static boolean active() {
        return active;
    }

    public static boolean skipExtraction() {
        return active && !refresh;
    }

    public static RenderTarget drawTarget(RenderTarget requested) {
        if (!drawing) {
            return null;
        }

        if (requested == main) {
            return target;
        }

        if (requested != target && requested.width == main.width && requested.height == main.height) {
            HudWorth.mainSwapped(requested);
        }

        return null;
    }

    public static RenderTarget redirect(RenderTarget requested) {
        return drawing && !pipPrepare && requested != target && requested == main ? target : null;
    }

    public static void extractIntoTexture(Runnable extract) {
        HudGpu.clear(target);
        extracted = true;
        drawing = true;

        try {
            extract.run();
        } finally {
            drawing = false;
        }
    }

    public static void drawIntoTexture(Runnable draw) {
        if (!extracted) {
            HudGpu.clear(target);
        }

        extracted = false;
        drawing = true;

        try {
            draw.run();
        } finally {
            drawing = false;
        }
    }

    public static void composite() {
        RenderTarget main = HudGpu.mainTarget(Minecraft.getInstance());
        HudGpu.composite(target, main);
    }

    @Generated
    private HudCache() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
