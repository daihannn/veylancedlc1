package zako.opt.gl;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlobalSettingsUniform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zako.opt.feature.Features;
import zako.opt.hud.HudGpu;
import zako.opt.mixin.gl.LevelRendererScaleAccessor;
import zako.opt.mixin.gl.RenderTargetAccessor;

public final class RenderScale {
    @Generated
    private static final Logger log = LoggerFactory.getLogger("zakoopt");
    private static TextureTarget low;
    private static GlobalSettingsUniform lowGlobals;
    private static GpuBuffer fullGlobals;
    private static RenderScale.Globals globals;
    private static boolean scaled;

    public static void globals(RenderScale.Globals update) {
        globals = update;
    }

    public static void begin(Minecraft mc) {
        boolean on = Features.RENDER_SCALE.on;
        if (on && !ScaleGpu.ready()) {
            Features.RENDER_SCALE.broken = true;
            log.error("Render scale shader did not compile; turned off until restart");
            on = false;
        }

        RenderTarget main = HudGpu.mainTarget(mc);
        int w = main.width;
        int h = main.height;
        if (on) {
            w = Math.max(1, w * Features.RENDER_SCALE.percent / 100);
            h = Math.max(1, h * Features.RENDER_SCALE.percent / 100);
        }

        RenderTarget outline = ((LevelRendererScaleAccessor)mc.levelRenderer).zakoopt$entityOutlineTarget();
        if (outline != null) {
            fit(outline, w, h);
        }

        ScaleGpu.fitAlongside(mc, w, h);
        if (on) {
            if (low == null) {
                low = ScaleGpu.createTarget(w, h);
                lowGlobals = new GlobalSettingsUniform();
            } else {
                fit(low, w, h);
            }

            fullGlobals = RenderSystem.getGlobalSettingsUniform();
            if (globals != null) {
                globals.update(lowGlobals, w, h);
            }

            swap(main, low);
            scaled = true;
        }
    }

    public static void end(Minecraft mc) {
        if (scaled) {
            scaled = false;
            RenderTarget main = HudGpu.mainTarget(mc);
            swap(main, low);
            RenderSystem.setGlobalSettingsUniform(fullGlobals);
            ScaleGpu.upscale(low, main);
        }
    }

    public static void fit(RenderTarget target, int w, int h) {
        if (target.width != w || target.height != h) {
            target.resize(w, h);
        }
    }

    private static void swap(RenderTarget a, RenderTarget b) {
        RenderTargetAccessor x = (RenderTargetAccessor)a;
        RenderTargetAccessor y = (RenderTargetAccessor)b;
        int w = a.width;
        int h = a.height;
        a.width = b.width;
        a.height = b.height;
        b.width = w;
        b.height = h;
        GpuTexture color = x.zakoopt$colorTexture();
        x.zakoopt$colorTexture(y.zakoopt$colorTexture());
        y.zakoopt$colorTexture(color);
        GpuTextureView colorView = x.zakoopt$colorTextureView();
        x.zakoopt$colorTextureView(y.zakoopt$colorTextureView());
        y.zakoopt$colorTextureView(colorView);
        GpuTexture depth = x.zakoopt$depthTexture();
        x.zakoopt$depthTexture(y.zakoopt$depthTexture());
        y.zakoopt$depthTexture(depth);
        GpuTextureView depthView = x.zakoopt$depthTextureView();
        x.zakoopt$depthTextureView(y.zakoopt$depthTextureView());
        y.zakoopt$depthTextureView(depthView);
    }

    @Generated
    private RenderScale() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public interface Globals {
        void update(GlobalSettingsUniform globalSettingsUniform, int i, int i2);
    }
}
