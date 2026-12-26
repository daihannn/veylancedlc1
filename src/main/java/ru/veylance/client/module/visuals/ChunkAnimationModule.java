package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.SliderSetting;

import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import ru.veylance.mixin.SectionRenderDispatcherRenderSectionAccessor;

public final class ChunkAnimationModule extends ClientModule {
    private static final double coord269 = 24.0;
    private static final float ratio1410 = 0.9F;
    private final ChoiceSetting choiceSetting12 = (ChoiceSetting)this.addSetting(new ChoiceSetting("style", "Style", List.of("Rise", "Fall", "Slide", "Grow"), "Rise"));
    private final SliderSetting sliderSetting18 = (SliderSetting)this.addSetting(new SliderSetting("duration", "Duration", 3, 30, 1, 10, "s", 10));
    private final SliderSetting sliderSetting19 = (SliderSetting)this.addSetting(new SliderSetting("height", "Height", 4, 64, 2, 24, ""));
    private final BooleanSetting fadeSetting = (BooleanSetting)this.addSetting(new BooleanSetting("fade", "Fade", true));
    private final BooleanSetting nearbySetting = (BooleanSetting)this.addSetting(new BooleanSetting("nearby", "Nearby", true));
    private long stamp421;

    public ChunkAnimationModule() {
        super("chunkanimation", "ChunkAnimation", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.sliderSetting19.setVisibility(makeBooleanSupplier21(this));
    }

    private long computeKey23() {
        return Mth.clamp(this.sliderSetting18.getValue(), 1, 63) * 100L;
    }

    private int computeIndex149() {
        int obj = Mth.clamp(this.sliderSetting19.getValue() / 2 - 1, 0, 31);
        return Mth.clamp(this.choiceSetting12.getSelectedIndex(), 0, 3) | (this.fadeSetting.getValue() ? 4 : 0) | obj << 3 | (this.nearbySetting.getValue() ? 256 : 0);
    }

    private float compute204(RenderSection renderSection, long l) {
        long obj = ((SectionRenderDispatcherRenderSectionAccessor)renderSection).veylance$uploadedTime();
        return obj == 0L ? 1.0F : (float)(l - Math.max(obj, this.stamp421)) / (float)this.computeKey23();
    }

    private boolean check305(RenderSection renderSection, long l) {
        if (this.compute204(renderSection, l) >= 0.9F) {
            return false;
        }

        if (this.nearbySetting.getValue()) {
            return true;
        }

        Vec3 obj = Minecraft.getInstance().gameRenderer.mainCamera().position();
        BlockPos renderOrigin = renderSection.getRenderOrigin();
        double d = renderOrigin.getX() + 8 - obj.x;
        double d2 = renderOrigin.getY() + 8 - obj.y;
        double d3 = renderOrigin.getZ() + 8 - obj.z;
        return d * d + d2 * d2 + d3 * d3 > 576.0;
    }

    public float interpolate26(RenderSection renderSection, long l, float f) {
        if (!this.isEnabled()) {
            return f;
        }

        if (Minecraft.getInstance().gui.screen() instanceof LevelLoadingScreen) {
            this.stamp421 = l;
        }

        float obj = this.compute204(renderSection, l);
        return obj >= 1.0F ? 1.0F : 2.0F + this.computeIndex149() + Mth.clamp(obj, 0.0F, 0.999F);
    }

    public boolean hasMatch23(RenderSection renderSection, long l) {
        return this.isEnabled() && this.check305(renderSection, l);
    }

    public boolean hasMatch24(Entity entity, LevelRenderer levelRenderer, BlockPos pos) {
        if (this.isEnabled() && !(entity instanceof Player)) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null && entity.hasIndirectPassenger(player)) {
                return false;
            }

            ViewArea obj = levelRenderer.viewArea();
            RenderSection renderSection = obj == null ? null : obj.getRenderSectionAt(pos);
            return renderSection != null && this.check305(renderSection, Util.getMillis());
        } else {
            return false;
        }
    }

    public int packAnimationUniformBits() {
        return !this.isEnabled() ? 0 : (this.computeIndex149() | Mth.clamp(this.sliderSetting18.getValue(), 1, 63) << 9) << 1;
    }

    public boolean isValid25() {
        return this.isEnabled() && this.nearbySetting.getValue();
    }

    private boolean lmb_new_0() {
        return !"Grow".equals(this.choiceSetting12.getValue());
    }

    public static BooleanSupplier makeBooleanSupplier21(ChunkAnimationModule chunkAnimationModule) {
        return () -> ChunkAnimationModule.readValue332(chunkAnimationModule);
    }

    public static boolean readValue332(ChunkAnimationModule chunkAnimationModule) {
        return chunkAnimationModule.lmb_new_0();
    }

}
