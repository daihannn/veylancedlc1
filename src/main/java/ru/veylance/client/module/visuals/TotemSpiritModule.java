package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.ClientRenderTypes;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModulePreviewSelection;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.gui.TrailEffectRenderer;
import ru.veylance.client.util.TrailMeshBuilder;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.veylance.client.util.RecordSupport;

public final class TotemSpiritModule extends ClientModule {
    private static final int count1189 = 6;
    private static final int count1190 = 3;
    private static final int count1191 = 3;
    private static final int count1192 = 36;
    private static final int count1193 = 72;
    private static final int count1194 = 6;
    private static final int count1195 = 9;
    private static final int count1196 = 4;
    private static final int count1197 = 30;
    private static final int count1198 = 4;
    private static final float ratio1639 = 0.07F;
    private static final byte rawByte2 = 35;
    private final SliderSetting sliderSetting79 = (SliderSetting)this.addSetting(new SliderSetting("duration", "Duration", 10, 40, 1, 22, "s", 10));
    private final SliderSetting sliderSetting80 = (SliderSetting)this.addSetting(new SliderSetting("height", "Height", 10, 50, 1, 24, "blocks", 10));
    private final SliderSetting sliderSetting81 = (SliderSetting)this.addSetting(new SliderSetting("sparks", "Sparks", 0, 160, 10, 70, ""));
    private final BooleanSetting shimmerSetting = (BooleanSetting)this.addSetting(new BooleanSetting("shimmer", "Shimmer", true));
    private final BooleanSetting ribbonsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("ribbons", "Ribbons", true));
    private final BooleanSetting ringSetting = (BooleanSetting)this.addSetting(new BooleanSetting("ring", "Ring", true));
    private final BooleanSetting booleanSetting42 = (BooleanSetting)this.addSetting(new BooleanSetting("beam", "Beam", true));
    private final List entries149 = new ArrayList();
    private final float[] ratioArray152 = new float[Math.max(36, 72) * 3];
    private final float[] ratioArray153 = new float[36];
    private final float[] ratioArray154 = new float[36];
    private final int[] countArray79 = new int[36];
    private final int[] countArray80 = new int[36];
    private final float[] ratioArray155 = new float[75];
    private final int[] countArray81 = new int[25];
    private final TotemSpiritModule.Flight flight7 = new TotemSpiritModule.Flight();
    private long stamp484;
    private Object state555;

    public TotemSpiritModule() {
        super("totemspirit", "TotemSpirit", ModuleCategory.VISUALS, "hud-heart", 0.0F, false);
        this.addColorSettings(48, 140);
    }

    public void process353(Entity entity, byte b) {
        if (b == 35 && this.isEnabled() && entity instanceof LivingEntity living) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.level != null) {
                if (minecraft.isSameThread()) {
                    this.spawn(minecraft, living);
                } else {
                    minecraft.execute(makeRunnable95(this, minecraft, living));
                }
            }
        }
    }

    private void spawn(Minecraft mc, LivingEntity living) {
        float[] obj;
        try {
            obj = KillEffectModule.capture(mc, living);
        } catch (RuntimeException failure) {
            obj = null;
        }

        if (obj == null || obj.length < 12) {
            obj = new float[0];
        }

        float obj2 = 0.0F;
        float f = Math.max(0.3F, living.getBbHeight());
        float f2 = Math.max(0.15F, living.getBbWidth() / 2.0F);
        if (obj.length > 0) {
            obj2 = Float.MAX_VALUE;
            f = -Float.MAX_VALUE;
            f2 = 0.0F;

            for (int i = 0; i < obj.length; i += 3) {
                obj2 = Math.min(obj2, obj[i + 1]);
                f = Math.max(f, obj[i + 1]);
                f2 = Math.max(f2, Math.max(Math.abs(obj[i]), Math.abs(obj[i + 2])));
            }
        }

        ThreadLocalRandom obj3 = ThreadLocalRandom.current();
        float f3 = this.sliderSetting79.getValue().intValue() / 10.0F;
        this.entries149
            .add(
                new TotemSpiritModule.Pop(
                    living.getX(),
                    living.getY(),
                    living.getZ(),
                    System.nanoTime(),
                    f3,
                    this.sliderSetting80.getValue().intValue() / 10.0F,
                    obj,
                    obj2,
                    f,
                    f2,
                    obj3.nextFloat() * (float) (Math.PI * 2),
                    compute235(obj3, obj, obj2, f, f2, f3, this.sliderSetting81.getValue()),
                    compute236(obj3, obj)
                )
            );

        while (this.entries149.size() > 6) {
            this.entries149.removeFirst();
        }
    }

    private static float[] compute236(ThreadLocalRandom threadLocalRandom, float[] floats) {
        int obj = floats.length / 12;
        float[] floats2 = new float[obj == 0 ? 0 : 120];

        for (int i = 0; i < floats2.length; i += 4) {
            int obj2 = threadLocalRandom.nextInt(obj) * 12;
            float f = threadLocalRandom.nextFloat();
            float f2 = threadLocalRandom.nextFloat();

            for (int i2 = 0; i2 < 3; i2++) {
                floats2[i + i2] = interpolate41(floats, obj2, i2, f, f2);
            }

            floats2[i + 3] = threadLocalRandom.nextFloat();
        }

        return floats2;
    }

    private static float interpolate41(float[] floats, int i, int i2, float f, float f2) {
        return Mth.lerp(f2, Mth.lerp(f, floats[i + i2], floats[i + 3 + i2]), Mth.lerp(f, floats[i + 9 + i2], floats[i + 6 + i2]));
    }

    private static float[] compute235(ThreadLocalRandom threadLocalRandom, float[] floats, float f, float f2, float f3, float f4, int i) {
        float[] obj = new float[i * 9];
        int i2 = floats.length / 12;
        float f5 = (f + f2) / 2.0F;

        for (int i3 = 0; i3 < i; i3++) {
            int obj2 = i3 * 9;
            if (i2 > 0) {
                int obj4 = threadLocalRandom.nextInt(i2) * 12;
                float f6 = threadLocalRandom.nextFloat();
                float f7 = threadLocalRandom.nextFloat();

                for (int i4 = 0; i4 < 3; i4++) {
                    obj[obj2 + i4] = interpolate41(floats, obj4, i4, f6, f7);
                }
            } else {
                float obj3 = threadLocalRandom.nextFloat() * (float) (Math.PI * 2);
                obj[obj2] = Mth.cos(obj3) * f3;
                obj[obj2 + 1] = Mth.lerp(threadLocalRandom.nextFloat(), f, f2);
                obj[obj2 + 2] = Mth.sin(obj3) * f3;
            }

            float obj5 = obj[obj2];
            float f9 = (obj[obj2 + 1] - f5) * 0.6F;
            float f10 = obj[obj2 + 2];
            float f11 = Math.max(0.05F, (float)Math.sqrt(obj5 * obj5 + f9 * f9 + f10 * f10));
            float f8 = 1.4F + threadLocalRandom.nextFloat() * 3.2F;
            obj[obj2 + 3] = obj5 / f11 * f8 + (threadLocalRandom.nextFloat() - 0.5F) * 1.2F;
            obj[obj2 + 4] = f9 / f11 * f8 + 0.6F + threadLocalRandom.nextFloat() * 1.6F;
            obj[obj2 + 5] = f10 / f11 * f8 + (threadLocalRandom.nextFloat() - 0.5F) * 1.2F;
            obj[obj2 + 6] = f4 * (0.45F + threadLocalRandom.nextFloat() * 0.5F);
            obj[obj2 + 7] = 0.035F + threadLocalRandom.nextFloat() * 0.05F;
            obj[obj2 + 8] = threadLocalRandom.nextFloat();
        }

        return obj;
    }

    public void reset43(LevelRenderContext levelRenderContext) {
        if (!ModuleSuspension.isSuspended()) {
            Minecraft minecraft = Minecraft.getInstance();
            long l = System.nanoTime();
            if (minecraft.level != this.state555) {
                this.state555 = minecraft.level;
                this.entries149.clear();
            }

            if (minecraft.level != null) {
                if (ModulePreviewSelection.isSelectedAndVisible(this)
                    && minecraft.player != null
                    && l - this.stamp484 > (long)((this.sliderSetting79.getValue().intValue() / 10.0F + 0.7F) * 1.0E9)) {
                    this.stamp484 = l;
                    this.spawn(minecraft, minecraft.player);
                }

                this.entries149.removeIf(makePredicate19(l));
                if (!this.entries149.isEmpty()) {
                    Vec3 pos = levelRenderContext.levelState().cameraRenderState.pos;
                    Quaternionf orientation = levelRenderContext.levelState().cameraRenderState.orientation;
                    Vector3f vector3f = new Vector3f(1.0F, 0.0F, 0.0F).rotate(orientation);
                    Vector3f vector3f2 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(orientation);
                    int[] colors = this.getColors();
                    boolean flag = this.ribbonsSetting.getValue();
                    boolean flag2 = this.ringSetting.getValue();
                    boolean flag3 = this.booleanSetting42.getValue();
                    boolean flag4 = this.shimmerSetting.getValue();
                    int i = flag4 ? 4 : 1;
                    int i2 = 0;
                    int i3 = 0;
                    int i4 = 0;

                    for (TotemSpiritModule.Pop pop : (Iterable<TotemSpiritModule.Pop>)(Object)(this.entries149)) {
                        i2 += pop.mesh().length / 3 * (i * i + 3);
                        i3 += 1016;
                        i4 += (pop.sparks().length / 9 + pop.glints().length / 4 + 3 + 3) * 4;
                    }

                    TotemSpiritModule.Batch batch = new TotemSpiritModule.Batch(i2);
                    TotemSpiritModule.Batch batch2 = new TotemSpiritModule.Batch(i3);
                    TotemSpiritModule.Batch batch3 = new TotemSpiritModule.Batch(i3);
                    TotemSpiritModule.Batch batch4 = new TotemSpiritModule.Batch(i4);

                    for (TotemSpiritModule.Pop pop2 : (Iterable<TotemSpiritModule.Pop>)(Object)(this.entries149)) {
                        float obj = (float)(l - pop2.start()) / 1.0E9F;
                        float f = (float)(pop2.x() - pos.x);
                        float f2 = (float)(pop2.y() - pos.y);
                        float f3 = (float)(pop2.z() - pos.z);
                        this.process355(batch, batch4, pop2, f, f2, f3, obj, vector3f, vector3f2, colors, flag4);
                        process350(batch4, pop2, f, f2, f3, obj, vector3f, vector3f2, colors);
                        if (flag2) {
                            this.process354(batch2, batch3, pop2, f, f2, f3, obj, colors[0]);
                        }

                        if (flag) {
                            this.process356(batch2, batch3, batch4, pop2, f, f2, f3, obj, vector3f, vector3f2, colors, flag4);
                        }

                        if (flag3) {
                            this.process349(batch2, batch3, pop2, f, f2, f3, obj, colors[0]);
                        }
                    }

                    SubmitNodeCollector obj2 = levelRenderContext.submitNodeCollector();
                    PoseStack poseStack2 = levelRenderContext.poseStack();
                    ClientRenderTypes.submitQuads(obj2, poseStack2, TrailEffectRenderer.ghostRenderType(), batch.ratioArray150, batch.ratioArray151, batch.countArray78, 0, batch.count1188);
                    ClientRenderTypes.submitQuads(obj2, poseStack2, ClientRenderTypes.softLine(), batch2.ratioArray150, batch2.ratioArray151, batch2.countArray78, 0, batch2.count1188);
                    ClientRenderTypes.submitQuads(obj2, poseStack2, ClientRenderTypes.line(), batch3.ratioArray150, batch3.ratioArray151, batch3.countArray78, 0, batch3.count1188);
                    ClientRenderTypes.submitQuads(obj2, poseStack2, ClientRenderTypes.softDot(), batch4.ratioArray150, batch4.ratioArray151, batch4.countArray78, 0, batch4.count1188);
                }
            }
        }
    }

    private void process355(
        TotemSpiritModule.Batch batch,
        TotemSpiritModule.Batch batch2,
        TotemSpiritModule.Pop pop,
        float f,
        float f2,
        float f3,
        float f4,
        Vector3f vector3f,
        Vector3f vector3f2,
        int[] ints,
        boolean flag
    ) {
        float obj = interpolate42(pop);
        float f5 = (pop.bottom() + pop.top()) / 2.0F;
        float f6 = interpolate39(pop, f4);
        int i = RenderColors.mix(ints[0], 16777215, 0.25F);
        float f7 = interpolate40(f, f2 + f5 + f6, f3);
        if (f4 < 0.3F) {
            float obj2 = f4 / 0.3F;
            dot(
                batch2,
                f,
                f2 + f5,
                f3,
                vector3f,
                vector3f2,
                obj * (0.6F + 1.2F * (float)Math.sqrt(obj2)),
                RenderColors.withOpacity((1.0F - obj2) * (1.0F - obj2) * 0.85F * interpolate40(f, f2 + f5, f3), RenderColors.mix(ints[0], 16777215, 0.5F))
            );
        }

        if (pop.mesh().length > 0) {
            for (int i2 = 3; i2 >= 0; i2--) {
                float obj3 = f4 - i2 * 0.07F;
                if (!(obj3 <= 0.0F)) {
                    float obj4 = 0.5F * f7;
                    if (i2 > 0) {
                        obj4 *= 0.55F * (1.0F - i2 / 4.0F) * Mth.clamp((f6 - interpolate39(pop, obj3)) / 0.3F, 0.0F, 1.0F);
                    }

                    if (obj4 >= 0.004F) {
                        this.process351(batch, pop, f, f2, f3, obj3, obj4, ints, i2 == 0 && flag);
                    }
                }
            }

            if (flag && f7 >= 0.004F) {
                this.process352(batch2, pop, f, f2, f3, f4, f7, vector3f, vector3f2, i);
            }
        }

        float obj5 = Mth.clamp((f4 / pop.life() - 0.62F) / 0.38F, 0.0F, 1.0F);
        float f8 = 0.9F + 0.1F * Mth.sin(f4 * 9.0F);
        dot(
            batch2,
            f,
            f2 + f5 + f6,
            f3,
            vector3f,
            vector3f2,
            obj * 0.55F * f8 * (1.0F - 0.6F * obj5),
            RenderColors.withOpacity(0.3F * f7 * smooth(f4 / 0.15F) * (1.0F - smooth(obj5)), i)
        );
        if (obj5 > 0.0F) {
            dot(
                batch2,
                f,
                f2 + f5 + f6,
                f3,
                vector3f,
                vector3f2,
                obj * 0.22F * (1.0F - 0.5F * obj5),
                RenderColors.withOpacity(0.8F * f7 * Mth.sin(obj5 * (float) Math.PI), RenderColors.mix(ints[0], 16777215, 0.6F))
            );
        }
    }

    private void process351(
        TotemSpiritModule.Batch batch, TotemSpiritModule.Pop pop, float f, float f2, float f3, float f4, float f5, int[] ints, boolean flag
    ) {
        float[] obj = pop.mesh();
        this.flight7.at(pop, f4);
        int i = flag ? 4 : 1;
        int i2 = i + 1;
        int i3 = RenderColors.mix(ints[0], 16777215, 0.25F);
        float f6 = 0.93F + 0.07F * Mth.sin(f4 * 31.0F);
        int i4 = batch.count1188;

        for (int i5 = 0; i5 < obj.length; i5 += 12) {
            for (int i6 = 0; i6 < i2; i6++) {
                for (int i7 = 0; i7 < i2; i7++) {
                    float obj2 = (float)i7 / i;
                    float f7 = (float)i6 / i;
                    float f8 = interpolate41(obj, i5, 0, obj2, f7);
                    this.flight7.place(f8, interpolate41(obj, i5, 1, obj2, f7), interpolate41(obj, i5, 2, obj2, f7));
                    int i8 = i6 * i2 + i7;
                    this.ratioArray155[i8 * 3] = f + this.flight7.ratio1634;
                    this.ratioArray155[i8 * 3 + 1] = f2 + this.flight7.ratio1635;
                    this.ratioArray155[i8 * 3 + 2] = f3 + this.flight7.ratio1636;
                    float f9 = f5 * this.flight7.ratio1638;
                    int i9 = i3;
                    if (flag) {
                        float obj3 = Mth.frac(this.flight7.ratio1637 * 0.9F + f8 * 0.35F - f4 * 1.25F + pop.phase()) - 0.5F;
                        float f10 = (float)Math.exp(-obj3 * obj3 * 42.0F);
                        float f11 = 0.5F + 0.5F * Mth.sin((float) (Math.PI * 2) * (this.flight7.ratio1637 * 1.3F - f4 * 0.55F) + pop.phase());
                        i9 = RenderColors.mix(RenderColors.mix(ints[0], ints[1], f11 * 0.85F), 16777215, 0.2F + 0.7F * f10);
                        f9 *= (0.85F + 1.5F * f10) * f6;
                    }

                    this.countArray81[i8] = RenderColors.withOpacity(f9, i9);
                }
            }

            for (int i10 = 0; i10 < i; i10++) {
                for (int i11 = 0; i11 < i; i11++) {
                    for (int i12 = 0; i12 < 4; i12++) {
                        int obj4 = i11 + (i12 != 1 && i12 != 2 ? 0 : 1);
                        int i13 = i10 + (i12 >= 2 ? 1 : 0);
                        int i14 = i13 * i2 + obj4;
                        batch.ratioArray150[i4 * 3] = this.ratioArray155[i14 * 3];
                        batch.ratioArray150[i4 * 3 + 1] = this.ratioArray155[i14 * 3 + 1];
                        batch.ratioArray150[i4 * 3 + 2] = this.ratioArray155[i14 * 3 + 2];
                        batch.ratioArray151[i4 * 2] = (float)obj4 / i;
                        batch.ratioArray151[i4 * 2 + 1] = (float)i13 / i;
                        batch.countArray78[i4++] = this.countArray81[i14];
                    }
                }
            }
        }

        batch.count1188 = i4;
    }

    private void process352(
        TotemSpiritModule.Batch batch,
        TotemSpiritModule.Pop pop,
        float f,
        float f2,
        float f3,
        float f4,
        float f5,
        Vector3f vector3f,
        Vector3f vector3f2,
        int i
    ) {
        float[] obj = pop.glints();
        this.flight7.at(pop, f4);
        int i2 = RenderColors.mix(i, 16777215, 0.8F);

        for (int i3 = 0; i3 < obj.length; i3 += 4) {
            float obj2 = obj[i3 + 3];
            float f6 = Mth.sin(f4 * (5.0F + 5.0F * obj2) + obj2 * 50.0F);
            if (!(f6 <= 0.0F)) {
                float obj3 = (float)Math.pow(f6, 12.0);
                if (!(obj3 < 0.02F)) {
                    this.flight7.place(obj[i3], obj[i3 + 1], obj[i3 + 2]);
                    dot(
                        batch,
                        f + this.flight7.ratio1634,
                        f2 + this.flight7.ratio1635,
                        f3 + this.flight7.ratio1636,
                        vector3f,
                        vector3f2,
                        (0.07F + 0.08F * obj2) * (0.6F + 0.4F * obj3),
                        RenderColors.withOpacity(obj3 * this.flight7.ratio1638 * f5, i2)
                    );
                }
            }
        }
    }

    private static void process350(
        TotemSpiritModule.Batch batch, TotemSpiritModule.Pop pop, float f, float f2, float f3, float f4, Vector3f vector3f, Vector3f vector3f2, int[] ints
    ) {
        float[] obj = pop.sparks();
        float f5 = (1.0F - (float)Math.exp(-f4 * 2.6F)) / 2.6F;
        float f6 = 0.55F * f4 * f4;

        for (int i = 0; i < obj.length; i += 9) {
            float obj2 = f4 / obj[i + 6];
            float f7 = obj[i + 8];
            if (!(obj2 >= 1.0F)) {
                float obj3 = obj[i] + obj[i + 3] * f5;
                float f8 = obj[i + 1] + obj[i + 4] * f5 + f6;
                float f9 = obj[i + 2] + obj[i + 5] * f5;
                float f10 = (f7 < 0.5F ? -1 : 1) * (0.7F + f7) * f4 * smooth(f4 / 0.3F);
                float f11 = Mth.cos(f10);
                float f12 = Mth.sin(f10);
                float f13 = Math.min(1.0F, f4 / 0.05F) * (1.0F - smooth((obj2 - 0.45F) / 0.55F)) * (0.7F + 0.3F * Mth.sin(f4 * 17.0F + f7 * 40.0F));
                dot(
                    batch,
                    f + obj3 * f11 - f9 * f12,
                    f2 + f8,
                    f3 + obj3 * f12 + f9 * f11,
                    vector3f,
                    vector3f2,
                    obj[i + 7] * (1.0F - 0.4F * obj2),
                    RenderColors.withOpacity(f13, RenderColors.mix(RenderColors.mix(ints[0], ints[1], f7), 16777215, 0.5F * (1.0F - obj2)))
                );
            }
        }
    }

    private void process354(
        TotemSpiritModule.Batch batch, TotemSpiritModule.Batch batch2, TotemSpiritModule.Pop pop, float f, float f2, float f3, float f4, int i
    ) {
        float obj = Math.min(1.0F, pop.life() * 0.45F);

        for (int i2 = 0; i2 < 2; i2++) {
            float obj2 = (f4 - i2 * 0.14F) / obj;
            if (!(obj2 <= 0.0F) && !(obj2 >= 1.0F)) {
                float obj3 = 0.3F + (2.4F + pop.halfWidth() * 2.0F - i2 * 0.9F) * interpolate38(obj2);
                float f5 = (1.0F - obj2) * (1.0F - obj2) * (i2 == 0 ? 1.0F : 0.6F);

                for (int i3 = 0; i3 < 72; i3++) {
                    float obj4 = i3 * (float) (Math.PI * 2) / 72.0F;
                    this.ratioArray152[i3 * 3] = f + Mth.cos(obj4) * obj3;
                    this.ratioArray152[i3 * 3 + 1] = f2 + pop.bottom() + 0.06F;
                    this.ratioArray152[i3 * 3 + 2] = f3 + Mth.sin(obj4) * obj3;
                }

                batch.count1188 = TrailMeshBuilder.loop(
                    batch.ratioArray150, batch.ratioArray151, batch.countArray78, batch.count1188, this.ratioArray152, 72, 0.3F * (1.0F - 0.5F * obj2), RenderColors.withOpacity(f5 * 0.5F, i)
                );
                batch2.count1188 = TrailMeshBuilder.loop(
                    batch2.ratioArray150, batch2.ratioArray151, batch2.countArray78, batch2.count1188, this.ratioArray152, 72, 0.04F, RenderColors.withOpacity(f5, RenderColors.mix(i, 16777215, 0.5F))
                );
            }
        }
    }

    private void process356(
        TotemSpiritModule.Batch batch,
        TotemSpiritModule.Batch batch2,
        TotemSpiritModule.Batch batch3,
        TotemSpiritModule.Pop pop,
        float f,
        float f2,
        float f3,
        float f4,
        Vector3f vector3f,
        Vector3f vector3f2,
        int[] ints,
        boolean flag
    ) {
        float obj = pop.life();
        float f5 = interpolate38(f4 / (obj * 0.55F));
        float f6 = interpolate38((f4 - obj * 0.22F) / (obj * 0.6F));
        if (!(f6 >= 0.995F)) {
            float obj2 = pop.rise() + interpolate42(pop) * 0.55F;
            float f7 = Math.max(0.55F, pop.halfWidth() + 0.3F);
            float f8 = 1.0F - smooth((f4 / obj - 0.7F) / 0.3F);
            float f9 = f8 * (1.0F - smooth((f4 - obj * 0.5F) / (obj * 0.12F)));

            for (int i = 0; i < 3; i++) {
                float obj3 = pop.phase() + i * (float) (Math.PI * 2) / 3.0F + f4 * 1.3F;
                int i2 = i == 0 ? ints[0] : (i == 1 ? ints[1] : RenderColors.mix(ints[0], ints[1], 0.5F));
                int i3 = RenderColors.mix(i2, 16777215, 0.45F);

                for (int i4 = 0; i4 < 36; i4++) {
                    float obj4 = i4 / 35.0F;
                    float f10 = Mth.lerp(obj4, f6, f5);
                    float f11 = obj3 + f10 * 2.2F * (float) (Math.PI * 2);
                    float f12 = Mth.lerp((float)Math.pow(f10, 0.7), f7, 0.08F);
                    this.ratioArray152[i4 * 3] = f + Mth.cos(f11) * f12;
                    this.ratioArray152[i4 * 3 + 1] = f2 + pop.bottom() + f10 * obj2;
                    this.ratioArray152[i4 * 3 + 2] = f3 + Mth.sin(f11) * f12;
                    float f13 = smooth(obj4 / 0.5F) * (1.0F - smooth((obj4 - 0.9F) / 0.1F));
                    this.ratioArray153[i4] = 0.02F + 0.17F * f13;
                    this.ratioArray154[i4] = 0.004F + 0.03F * f13;
                    float f14 = 0.5F + 0.5F * Mth.sin((float) (Math.PI * 2) * (obj4 * 1.6F - f4 * 2.4F) + i * 2.1F);
                    float f15 = flag ? 0.55F + 0.9F * f14 * f14 * f14 : 1.0F;
                    this.countArray79[i4] = RenderColors.withOpacity(f8 * obj4 * 0.5F * f15, i2);
                    this.countArray80[i4] = RenderColors.withOpacity(f8 * obj4 * f15, i3);
                }

                batch.count1188 = TrailMeshBuilder.appendRibbon(batch.ratioArray150, batch.ratioArray151, batch.countArray78, batch.count1188, this.ratioArray152, 36, this.ratioArray153, this.countArray79);
                batch2.count1188 = TrailMeshBuilder.appendRibbon(batch2.ratioArray150, batch2.ratioArray151, batch2.countArray78, batch2.count1188, this.ratioArray152, 36, this.ratioArray154, this.countArray80);
                if (f9 >= 0.004F) {
                    dot(batch3, this.ratioArray152[105], this.ratioArray152[106], this.ratioArray152[107], vector3f, vector3f2, 0.16F, RenderColors.withOpacity(f9, i3));
                }
            }
        }
    }

    private void process349(
        TotemSpiritModule.Batch batch, TotemSpiritModule.Batch batch2, TotemSpiritModule.Pop pop, float f, float f2, float f3, float f4, int i
    ) {
        float obj = f4 / (pop.life() * 0.32F);
        if (!(obj >= 1.0F)) {
            float obj2 = (1.0F - obj) * (1.0F - obj) * smooth(((float)Math.sqrt(f * f + f3 * f3) - 0.6F) / 1.0F);
            if (!(obj2 < 0.004F)) {
                float obj3 = pop.rise() + interpolate42(pop) + 2.5F;
                int i2 = RenderColors.mix(i, 16777215, 0.6F);

                for (int i3 = 0; i3 < 6; i3++) {
                    float obj4 = i3 / 5.0F;
                    float f5 = 1.0F - obj4;
                    this.ratioArray152[i3 * 3] = f;
                    this.ratioArray152[i3 * 3 + 1] = f2 + pop.bottom() + obj4 * obj3;
                    this.ratioArray152[i3 * 3 + 2] = f3;
                    this.ratioArray153[i3] = (0.3F + 0.35F * obj) * (0.4F + 0.6F * f5);
                    this.ratioArray154[i3] = 0.005F + 0.05F * (1.0F - obj) * f5;
                    this.countArray79[i3] = RenderColors.withOpacity(obj2 * 0.45F * f5, i);
                    this.countArray80[i3] = RenderColors.withOpacity(obj2 * f5, i2);
                }

                batch.count1188 = TrailMeshBuilder.appendRibbon(batch.ratioArray150, batch.ratioArray151, batch.countArray78, batch.count1188, this.ratioArray152, 6, this.ratioArray153, this.countArray79);
                batch2.count1188 = TrailMeshBuilder.appendRibbon(batch2.ratioArray150, batch2.ratioArray151, batch2.countArray78, batch2.count1188, this.ratioArray152, 6, this.ratioArray154, this.countArray80);
            }
        }
    }

    private static float interpolate39(TotemSpiritModule.Pop pop, float f) {
        return f <= 0.0F ? 0.0F : pop.rise() * (0.88F * interpolate38(f / (pop.life() * 0.7F)) + 0.12F * Math.min(1.0F, f / pop.life()));
    }

    private static float interpolate42(TotemSpiritModule.Pop pop) {
        return Math.max(0.1F, pop.top() - pop.bottom());
    }

    private static float interpolate40(float f, float f2, float f3) {
        return smooth(((float)Math.sqrt(f * f + f2 * f2 + f3 * f3) - 0.9F) / 1.4F);
    }

    private static void dot(TotemSpiritModule.Batch batch, float f, float f2, float f3, Vector3f vector3f, Vector3f vector3f2, float f4, int i) {
        if (i >>> 24 != 0 && batch.count1188 + 4 <= batch.countArray78.length) {
            int obj = batch.count1188;

            for (int i2 = 0; i2 < 4; i2++) {
                int obj2 = i2 != 1 && i2 != 2 ? -1 : 1;
                int i3 = i2 >= 2 ? 1 : -1;
                batch.ratioArray150[obj * 3] = f + (vector3f.x * obj2 + vector3f2.x * i3) * f4;
                batch.ratioArray150[obj * 3 + 1] = f2 + (vector3f.y * obj2 + vector3f2.y * i3) * f4;
                batch.ratioArray150[obj * 3 + 2] = f3 + (vector3f.z * obj2 + vector3f2.z * i3) * f4;
                batch.ratioArray151[obj * 2] = obj2 > 0 ? 1.0F : 0.0F;
                batch.ratioArray151[obj * 2 + 1] = i3 > 0 ? 1.0F : 0.0F;
                batch.countArray78[obj++] = i;
            }

            batch.count1188 = obj;
        }
    }

    private static float interpolate38(float f) {
        float obj = 1.0F - Mth.clamp(f, 0.0F, 1.0F);
        return 1.0F - obj * obj * obj;
    }

    private static float smooth(float f) {
        f = Mth.clamp(f, 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }

    private static boolean lmb_submit_0(long l, TotemSpiritModule.Pop pop) {
        return (float)(l - pop.start()) / 1.0E9F >= pop.life();
    }

    private void lmb_onEntityEvent_0(Minecraft mc, LivingEntity living) {
        this.spawn(mc, living);
    }

    public static Runnable makeRunnable95(TotemSpiritModule totemSpiritModule, Minecraft mc, LivingEntity living) {
        return () -> { TotemSpiritModule.writeValue413(totemSpiritModule, mc, living); };
    }

    public static Predicate<TotemSpiritModule.Pop> makePredicate19(long l) {
        return (_p0) -> TotemSpiritModule.readValue583(l, (TotemSpiritModule.Pop)_p0);
    }

    public static float readValue981(TotemSpiritModule.Pop pop) {
        return interpolate42(pop);
    }

    public static float readValue982(TotemSpiritModule.Pop pop, float f) {
        return interpolate39(pop, f);
    }

    public static float readValue983(float f) {
        return interpolate38(f);
    }

    public static float readValue984(float f) {
        return smooth(f);
    }

    public static void writeValue413(TotemSpiritModule totemSpiritModule, Minecraft mc, LivingEntity living) {
        totemSpiritModule.lmb_onEntityEvent_0(mc, living);
    }

    public static boolean readValue583(long l, TotemSpiritModule.Pop pop) {
        return lmb_submit_0(l, pop);
    }

    public static final class Batch {
        public final float[] ratioArray150;
        public final float[] ratioArray151;
        public final int[] countArray78;
        public int count1188;

        public Batch(int i) {
            this.ratioArray150 = new float[i * 3];
            this.ratioArray151 = new float[i * 2];
            this.countArray78 = new int[i];
        }
    }

    public static final class Flight {
        private TotemSpiritModule.Pop pop1;
        private float ratio1625;
        private float ratio1626;
        private float ratio1627;
        private float ratio1628;
        private float ratio1629;
        private float ratio1630;
        private float ratio1631;
        private float ratio1632;
        private float ratio1633;
        public float ratio1634;
        public float ratio1635;
        public float ratio1636;
        public float ratio1637;
        public float ratio1638;

        public void at(TotemSpiritModule.Pop pop, float f) {
            this.pop1 = pop;
            this.ratio1625 = f;
            float f2 = f / pop.life();
            this.ratio1626 = TotemSpiritModule.readValue981(pop);
            this.ratio1627 = (pop.bottom() + pop.top()) / 2.0F;
            this.ratio1628 = TotemSpiritModule.readValue982(pop, f);
            this.ratio1629 = 1.0F + 0.14F * TotemSpiritModule.readValue983(f2);
            this.ratio1630 = TotemSpiritModule.readValue984(f / 0.12F);
            this.ratio1631 = Mth.clamp((f2 - 0.62F) / 0.38F, 0.0F, 1.0F);
            this.ratio1632 = 0.05F * TotemSpiritModule.readValue984(f / 0.5F);
            this.ratio1633 = pop.life() * 0.2F;
        }

        public void place(float f, float f2, float f3) {
            this.ratio1637 = Mth.clamp((f2 - this.pop1.bottom()) / this.ratio1626, 0.0F, 1.0F);
            float f4 = 1.0F - this.ratio1637;
            float f5 = TotemSpiritModule.readValue982(this.pop1, this.ratio1625 - this.ratio1633 * f4 * (float)Math.sqrt(f4));
            float f6 = Mth.clamp((this.ratio1628 - f5) / (this.ratio1626 * 0.8F), 0.0F, 1.0F);
            float f7 = (1.0F - 0.55F * f6) * this.ratio1629;
            float f8 = this.ratio1625 * 3.4F + f2 * 2.4F + this.pop1.phase();
            float f9 = this.ratio1632 * (0.35F + 0.65F * f4);
            this.ratio1634 = f * f7 + Mth.sin(f8) * f9;
            this.ratio1635 = this.ratio1627 + (f2 - this.ratio1627) * this.ratio1629 + f5;
            this.ratio1636 = f3 * f7 + Mth.cos(f8 * 0.83F) * f9;
            this.ratio1638 = this.ratio1630 * (1.0F - 0.6F * f6) * (1.0F - TotemSpiritModule.readValue984(this.ratio1631 * 1.5F - this.ratio1637 * 0.5F));
        }
    }

    public record Pop(
        double x,
        double y,
        double z,
        long start,
        float life,
        float rise,
        float[] mesh,
        float bottom,
        float top,
        float halfWidth,
        float phase,
        float[] sparks,
        float[] glints
    ) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                TotemSpiritModule.Pop.class,
                "x;y;z;start;life;rise;mesh;bottom;top;halfWidth;phase;sparks;glints",
                "1:x\n1:y\n1:z\n1:start\n1:life\n1:rise\n1:mesh\n1:bottom\n1:top\n1:halfWidth\n1:phase\n1:sparks\n1:glints"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                TotemSpiritModule.Pop.class,
                "x;y;z;start;life;rise;mesh;bottom;top;halfWidth;phase;sparks;glints",
                "1:x\n1:y\n1:z\n1:start\n1:life\n1:rise\n1:mesh\n1:bottom\n1:top\n1:halfWidth\n1:phase\n1:sparks\n1:glints"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                TotemSpiritModule.Pop.class,
                "x;y;z;start;life;rise;mesh;bottom;top;halfWidth;phase;sparks;glints",
                "1:x\n1:y\n1:z\n1:start\n1:life\n1:rise\n1:mesh\n1:bottom\n1:top\n1:halfWidth\n1:phase\n1:sparks\n1:glints"
            );
        }
    }

}
