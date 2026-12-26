package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.ClientRenderTypes;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModulePreviewSelection;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.util.SurfaceHeightResolver;
import ru.veylance.client.util.TrailMeshBuilder;
import ru.veylance.client.gui.WorldBlurRenderer;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import ru.veylance.client.util.RecordSupport;

public final class ShockwaveModule extends ClientModule implements HudElement {
    private long stamp476;
    private static final int count1180 = 144;
    private final SliderSetting sliderSetting71 = (SliderSetting)this.addSetting(new SliderSetting("fall", "Min fall", 2, 10, 1, 3, "blocks"));
    private final SliderSetting sliderSetting72 = (SliderSetting)this.addSetting(new SliderSetting("duration", "Duration", 4, 30, 1, 9, "s", 10));
    private final BooleanSetting booleanSetting41 = (BooleanSetting)this.addSetting(new BooleanSetting("blur", "World blur", true));
    private final List entries143 = new ArrayList();
    private boolean enabled474 = true;
    private double coord331;
    private Object state552;

    public ShockwaveModule() {
        super("shockwave", "Shockwave", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.addColorSettings(210, 260);
    }

    @Override
    public void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (mc.level != this.state552) {
            this.state552 = mc.level;
            this.entries143.clear();
        }

        if (player != null) {
            boolean obj = player.onGround();
            if (!obj) {
                this.coord331 = this.enabled474 ? player.getY() : Math.max(this.coord331, player.getY());
            }

            if (obj && !this.enabled474 && this.isEnabled() && !player.isSpectator() && !player.isInWater()) {
                double obj2 = this.coord331 - player.getY();
                if (obj2 >= this.sliderSetting71.getValue().intValue()) {
                    this.land(mc, player.getX(), player.getY(), player.getZ(), (float)Mth.clamp(obj2 / 14.0, 0.25, 1.0));
                }
            }

            this.enabled474 = obj;
        }
    }

    private void land(Minecraft mc, double d, double d2, double d3, float f) {
        this.entries143.add(new ShockwaveModule.Wave(d, d2, d3, f, System.nanoTime()));
        if (this.entries143.size() > 6) {
            this.entries143.removeFirst();
        }

        BlockBreakModule blockBreakModule = (BlockBreakModule)ModuleRegistry.INSTANCE.getByClass(BlockBreakModule.class);
        if (blockBreakModule != null) {
            ThreadLocalRandom obj = ThreadLocalRandom.current();
            int i = Math.round(14.0F + 30.0F * f);

            for (int i2 = 0; i2 < i; i2++) {
                float obj2 = obj.nextFloat() * (float) (Math.PI * 2);
                float f2 = 2.0F + obj.nextFloat() * 4.0F * f + 1.0F;
                blockBreakModule.process277(
                    d + Mth.cos(obj2) * 0.4,
                    d2 + 0.1,
                    d3 + Mth.sin(obj2) * 0.4,
                    Mth.cos(obj2) * f2,
                    3.0F + obj.nextFloat() * 4.0F * f,
                    Mth.sin(obj2) * f2,
                    0.03F + obj.nextFloat() * 0.04F,
                    0.9F + obj.nextFloat() * 0.8F
                );
            }
        }
    }

    public void submit(LevelRenderContext levelRenderContext) {
        if (!ModuleSuspension.isSuspended()) {
            Minecraft minecraft = Minecraft.getInstance();
            long l = System.nanoTime();
            if (ModulePreviewSelection.isSelectedAndVisible(this) && minecraft.player != null && minecraft.level != null && l - this.stamp476 > 2400000000L) {
                this.stamp476 = l;
                this.land(minecraft, minecraft.player.getX(), minecraft.player.getY(), minecraft.player.getZ(), 0.6F);
            }

            this.entries143.removeIf(makePredicate15(this, l));
            if (!this.entries143.isEmpty() && minecraft.level != null) {
                if (this.blurAmount(l) > 0.0F) {
                    WorldBlurRenderer.request();
                }

                Vec3 pos = levelRenderContext.levelState().cameraRenderState.pos;
                int i = this.getColors()[0];
                float[] floats = new float[432];
                int i2 = this.entries143.size() * 6432;
                float[] floats2 = new float[i2 * 3];
                float[] floats3 = new float[i2 * 2];
                int[] ints = new int[i2];
                int i3 = 0;

                for (ShockwaveModule.Wave wave : (Iterable<ShockwaveModule.Wave>)(Object)(this.entries143)) {
                    float obj = (float)(l - wave.start()) / 1.0E9F / this.life();
                    float f = radius(wave, obj);
                    float f2 = (1.0F - obj) * (1.0F - obj);
                    ringPoints(minecraft, floats, wave, f, pos);
                    i3 = TrailMeshBuilder.loop(
                        floats2, floats3, ints, i3, floats, 144, 0.35F + 0.3F * wave.strength(), RenderColors.withOpacity(f2 * 0.45F, i)
                    );
                }

                int obj2 = i3;

                for (ShockwaveModule.Wave wave2 : (Iterable<ShockwaveModule.Wave>)(Object)(this.entries143)) {
                    float obj5 = (float)(l - wave2.start()) / 1.0E9F / this.life();
                    ringPoints(minecraft, floats, wave2, radius(wave2, obj5), pos);
                    obj2 = TrailMeshBuilder.loop(
                        floats2,
                        floats3,
                        ints,
                        obj2,
                        floats,
                        144,
                        0.05F,
                        RenderColors.withOpacity((1.0F - obj5) * (1.0F - obj5), RenderColors.mix(i, 16777215, 0.5F))
                    );
                }

                int obj3 = obj2;

                for (ShockwaveModule.Wave wave3 : (Iterable<ShockwaveModule.Wave>)(Object)(this.entries143)) {
                    obj3 = this.tiles(minecraft, wave3, l, pos, i, floats2, floats3, ints, obj3);
                }

                SubmitNodeCollector obj4 = levelRenderContext.submitNodeCollector();
                ClientRenderTypes.submitQuads(obj4, levelRenderContext.poseStack(), ClientRenderTypes.softLine(), floats2, floats3, ints, 0, i3);
                ClientRenderTypes.submitQuads(obj4, levelRenderContext.poseStack(), ClientRenderTypes.line(), floats2, floats3, ints, i3, obj2);
                ClientRenderTypes.submitQuads(obj4, levelRenderContext.poseStack(), ClientRenderTypes.glowCube(), floats2, floats3, ints, obj2, obj3);
            }
        }
    }

    private float life() {
        return this.sliderSetting72.getValue().intValue() / 10.0F;
    }

    private float blurAmount(long l) {
        if (!this.booleanSetting41.getValue()) {
            return 0.0F;
        }

        float obj = 0.0F;

        for (ShockwaveModule.Wave wave : (Iterable<ShockwaveModule.Wave>)(Object)(this.entries143)) {
            float obj2 = (float)(l - wave.start()) / 1.0E9F / this.life();
            if (!(obj2 >= 1.0F)) {
                float obj3 = Math.min(1.0F, obj2 / 0.08F);
                float f = (1.0F - obj2) * (1.0F - obj2);
                obj = Math.max(obj, obj3 * f * (0.5F + 0.5F * wave.strength()));
            }
        }

        return obj;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (!ModuleSuspension.isSuspended()) {
            float obj = this.blurAmount(System.nanoTime());
            if (!(obj <= 0.01F) && Minecraft.getInstance().level != null && WorldBlurRenderer.ready()) {
                GuiShapeRenderer.INSTANCE
                    .render190(
                        graphics,
                        WorldBlurRenderer.TEXTURE_ID,
                        0.0F,
                        0.0F,
                        graphics.guiWidth(),
                        graphics.guiHeight(),
                        0.0F,
                        0.0F,
                        1.0F,
                        1.0F,
                        0.0F,
                        Math.round(obj * 255.0F) << 24 | 16777215,
                        false
                    );
            }
        }
    }

    private static float radius(ShockwaveModule.Wave wave, float f) {
        return 0.4F + (3.0F + 6.0F * wave.strength()) * (1.0F - (1.0F - f) * (1.0F - f) * (1.0F - f));
    }

    private static void ringPoints(Minecraft mc, float[] floats, ShockwaveModule.Wave wave, float f, Vec3 vec) {
        for (int i = 0; i < 144; i++) {
            float obj = i * (float) (Math.PI * 2) / 144.0F;
            double d = wave.x() + Mth.cos(obj) * f;
            double d2 = wave.z() + Mth.sin(obj) * f;
            double d3 = SurfaceHeightResolver.at(mc.level, d, d2, wave.y() + 1.0) + 0.06;
            floats[i * 3] = (float)(d - vec.x);
            floats[i * 3 + 1] = (float)(d3 - vec.y);
            floats[i * 3 + 2] = (float)(d2 - vec.z);
        }
    }

    private int tiles(Minecraft mc, ShockwaveModule.Wave wave, long l, Vec3 vec, int i, float[] floats, float[] floats2, int[] ints, int i2) {
        float obj = (float)(l - wave.start()) / 1.0E9F / this.life();
        float f = radius(wave, obj);
        float f2 = 1.0F - obj;
        int i3 = (int)Math.ceil(f + 1.0F);
        int i4 = Mth.floor(wave.x());
        int i5 = Mth.floor(wave.z());
        int i6 = i2 + 5280;

        for (int i7 = -i3; i7 <= i3; i7++) {
            for (int i8 = -i3; i8 <= i3; i8++) {
                double obj2 = i4 + i7 + 0.5;
                double d = i5 + i8 + 0.5;
                double d2 = Math.hypot(obj2 - wave.x(), d - wave.z());
                double d3 = f - d2;
                if (!(d3 < -0.3) && !(d3 > 1.6) && i2 + 24 <= i6 && i2 + 24 <= ints.length) {
                    float obj3 = (float)Math.max(0.0, Math.sin(Mth.clamp((d3 + 0.3) / 1.9, 0.0, 1.0) * Math.PI));
                    if (!(obj3 < 0.02F)) {
                        double obj4 = SurfaceHeightResolver.at(mc.level, obj2, d, wave.y() + 1.0);
                        float f3 = obj3 * 0.22F * wave.strength() + 0.01F;
                        i2 = slab(
                            floats,
                            floats2,
                            ints,
                            i2,
                            (float)(obj2 - vec.x),
                            (float)(obj4 + f3 - vec.y),
                            (float)(d - vec.z),
                            RenderColors.withOpacity(obj3 * f2 * 0.7F, i)
                        );
                    }
                }
            }
        }

        return i2;
    }

    private static int slab(float[] floats, float[] floats2, int[] ints, int i, float f, float f2, float f3, int i2) {
        int[][] obj = new int[][]{{0, 1, 3, 2}, {4, 6, 7, 5}, {0, 4, 5, 1}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 5, 7, 3}};

        for (int[] ints2 : obj) {
            for (int i3 = 0; i3 < 4; i3++) {
                int obj2 = ints2[i3];
                floats[i * 3] = f + ((obj2 & 4) == 0 ? -0.49F : 0.49F);
                floats[i * 3 + 1] = f2 + ((obj2 & 2) == 0 ? 0.0F : 0.03F);
                floats[i * 3 + 2] = f3 + ((obj2 & 1) == 0 ? -0.49F : 0.49F);
                floats2[i * 2] = i3 != 1 && i3 != 2 ? 0.0F : 1.0F;
                floats2[i * 2 + 1] = i3 >= 2 ? 1.0F : 0.0F;
                ints[i++] = i2;
            }
        }

        return i;
    }

    private boolean lmb_submit_0(long l, ShockwaveModule.Wave wave) {
        return (float)(l - wave.start()) / 1.0E9F >= this.life();
    }

    public static Predicate<ShockwaveModule.Wave> makePredicate15(ShockwaveModule shockwaveModule, long l) {
        return (_p0) -> ShockwaveModule.readValue452(shockwaveModule, l, (ShockwaveModule.Wave)_p0);
    }

    public static boolean readValue452(ShockwaveModule shockwaveModule, long l, ShockwaveModule.Wave wave) {
        return shockwaveModule.lmb_submit_0(l, wave);
    }

    public record Wave(double x, double y, double z, float strength, long start) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, ShockwaveModule.Wave.class, "x;y;z;strength;start", "1:x\n1:y\n1:z\n1:strength\n1:start");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, ShockwaveModule.Wave.class, "x;y;z;strength;start", "1:x\n1:y\n1:z\n1:strength\n1:start");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, ShockwaveModule.Wave.class, "x;y;z;strength;start", "1:x\n1:y\n1:z\n1:strength\n1:start");
        }
    }
}
