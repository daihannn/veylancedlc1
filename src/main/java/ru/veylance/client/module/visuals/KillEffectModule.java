package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.gui.KillEffectGuiRenderer;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModulePreviewAnimator;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.gui.WorldBlurRenderer;
import ru.veylance.client.util.WorldProjection;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.ModelPart.Cube;
import net.minecraft.client.model.geom.ModelPart.Polygon;
import net.minecraft.client.model.geom.ModelPart.Vertex;
import net.minecraft.client.model.geom.ModelPart.Visitor;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;
import ru.veylance.mixin.LivingEntityRendererAccessor;
import ru.veylance.client.util.RecordSupport;

public final class KillEffectModule extends ClientModule implements HudElement {
    private static final long stamp449 = 4000000000L;
    private static final int count1136 = 48;
    private static final int count1137 = 640;
    private static final int count1138 = 6;
    private static final float ratio1497 = 0.3F;
    private static final float ratio1498 = 0.45F;
    private static final float ratio1499 = 3.0F;
    private static final float ratio1500 = 9.0F;
    private static final float ratio1501 = 0.7F;
    private static final int count1139 = 0;
    private static final int count1140 = 1;
    private static final int count1141 = 2;
    private static final int count1142 = 3;
    private static final List entries135;
    private final ChoiceSetting modeSetting;
    private final SliderSetting durationSetting;
    private final BooleanSetting darkenSetting;
    private final List entries136;
    private final WorldProjection worldProjection6;
    private final Vector3f vector3f25;
    private boolean enabled460;
    private boolean enabled461;
    private double coord302;
    private double coord303;
    private double coord304;
    private float ratio1502;
    private float ratio1503;
    private float ratio1504;
    private float[] ratioArray115;
    private int count1143;
    private long stamp450;
    private long stamp451;
    private long stamp452;
    private long stamp453;
    private long stamp454;
    private long stamp455;
    private float ratio1505;
    private float ratio1506;
    private int count1144;
    private float ratio1507;
    private final float[] ratioArray116;
    private final float[] ratioArray117;
    private final boolean[] enabledArray9;
    private final float[] ratioArray118;
    private final MutableBlockPos mutableBlockPos8;
    private int count1145;
    private int count1146;
    private int count1147;
    private float ratio1508;
    private final float[] ratioArray119;
    private final float[] ratioArray120;
    private final float[] ratioArray121;
    private final float[] ratioArray122;
    private int count1148;
    private Object state546;

    public KillEffectModule() {
        super("killeffect", "KillEffect", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.modeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", entries135, "Gather"));
        this.durationSetting = (SliderSetting)this.addSetting(new SliderSetting("duration", "Duration", 10, 40, 1, 22, "s", 10));
        this.darkenSetting = (BooleanSetting)this.addSetting(new BooleanSetting("darken", "Darken", true));
        this.entries136 = new ArrayList();
        this.worldProjection6 = new WorldProjection();
        this.vector3f25 = new Vector3f();
        this.ratioArray115 = new float[0];
        this.ratio1505 = 1.0F;
        this.ratio1507 = 9.0F;
        this.ratioArray116 = new float[480];
        this.ratioArray117 = new float[48];
        this.enabledArray9 = new boolean[48];
        this.ratioArray118 = new float[3];
        this.mutableBlockPos8 = new MutableBlockPos();
        this.ratioArray119 = new float[3840];
        this.ratioArray120 = new float[640];
        this.ratioArray121 = new float[640];
        this.ratioArray122 = new float[640];
        this.addColorSettings(210, 260);
    }

    public void onAttack(Player player2, Entity entity) {
        if (this.isEnabled() && player2 == Minecraft.getInstance().player && entity instanceof LivingEntity living) {
            this.entries136.removeIf(makePredicate60(living));
            this.entries136.add(new KillEffectModule.Mark(living, System.nanoTime()));
            if (this.entries136.size() > 8) {
                this.entries136.removeFirst();
            }
        }
    }

    public void onEntityEvent(Entity entity2, byte b) {
        if (b == 3 && this.isEnabled() && entity2 instanceof LivingEntity living) {
            long obj = System.nanoTime();
            Iterator it = this.entries136.iterator();

            while (it.hasNext()) {
                KillEffectModule.Mark obj2 = (KillEffectModule.Mark)it.next();
                if (obj2.entity() == living) {
                    it.remove();
                    if (obj - obj2.time() <= 4000000000L) {
                        this.begin(Minecraft.getInstance(), living, obj);
                    }

                    return;
                }
            }
        }
    }

    public void preview() {
        this.stamp455 = System.nanoTime();
    }

    private boolean previewing(long l) {
        return l - this.stamp455 < 200000000L;
    }

    @Override
    public void tick(Minecraft mc) {
        if (mc.level != this.state546) {
            this.state546 = mc.level;
            this.entries136.clear();
            this.enabled460 = false;
        }

        long obj = System.nanoTime();
        Iterator it = this.entries136.iterator();

        while (it.hasNext()) {
            KillEffectModule.Mark obj2 = (KillEffectModule.Mark)it.next();
            LivingEntity living = obj2.entity();
            if (obj - obj2.time() > 4000000000L) {
                it.remove();
            } else if (living.isDeadOrDying()) {
                it.remove();
                if (this.isEnabled()) {
                    this.begin(mc, living, obj);
                }
            } else if (living.isRemoved()) {
                it.remove();
            }
        }
    }

    private void begin(Minecraft mc, LivingEntity living, long l) {
        float[] obj = capture(mc, living);
        if (obj != null && obj.length >= 12) {
            this.ratioArray115 = obj;
            this.count1143 = obj.length / 12;
            this.ratio1502 = Float.MAX_VALUE;
            this.ratio1503 = -Float.MAX_VALUE;
            this.ratio1504 = 0.0F;

            for (int i = 0; i < obj.length; i += 3) {
                this.ratio1502 = Math.min(this.ratio1502, obj[i + 1]);
                this.ratio1503 = Math.max(this.ratio1503, obj[i + 1]);
                this.ratio1504 = Math.max(this.ratio1504, Math.max(Math.abs(obj[i]), Math.abs(obj[i + 2])));
            }

            this.coord302 = living.getX();
            this.coord303 = living.getY();
            this.coord304 = living.getZ();
            this.stamp450 = l;
            this.stamp451 = l;
            this.enabled461 = false;
            this.stamp453 = 0L;
            this.ratio1505 = 1.0F;
            this.ratio1506 = 0.0F;
            this.count1144 = Math.max(0, entries135.indexOf(this.modeSetting.getValue()));
            this.ratio1507 = this.count1144 == 2 ? -1.6F : 9.0F;
            this.count1145 = 0;
            this.count1147 = 0;
            this.ratio1508 = 0.0F;
            this.count1148 = 0;
            this.count1146 = Mth.clamp(Math.round((this.ratio1503 - this.ratio1502) * 14.0F), 12, 48);
            this.enabled460 = true;
        }
    }

    private float pour() {
        return this.durationSetting.getValue().intValue() / 10.0F * 0.5F;
    }

    public void submit(LevelRenderContext levelRenderContext) {
        if (!ModuleSuspension.isSuspended() && this.enabled460 && this.darkenSetting.getValue()) {
            WorldBlurRenderer.request();
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (!ModuleSuspension.isSuspended()) {
            Minecraft minecraft = Minecraft.getInstance();
            long l = System.nanoTime();
            if (!this.enabled460
                && this.previewing(l)
                && minecraft.player != null
                && ModulePreviewAnimator.INSTANCE.progress() > 0.85F
                && (float)(l - this.stamp454) / 1.0E9F > 0.7F) {
                this.begin(minecraft, minecraft.player, l);
            }

            this.render(graphics, minecraft, l);
        }
    }

    private void render(GuiGraphicsExtractor graphics, Minecraft mc, long l) {
        if (this.enabled460) {
            float obj = (float)(l - this.stamp450) / 1.0E9F;
            float f = Math.min(0.05F, (float)(l - this.stamp451) / 1.0E9F);
            this.stamp451 = l;
            float f2 = this.enabled461 ? (float)(l - this.stamp452) / 1.0E9F : 0.0F;
            if (mc.level != null && !(f2 >= 3.0F) && !(obj > 25.0F)) {
                float obj2 = smooth(obj / 0.3F);
                float f3 = this.enabled461 ? smooth(1.0F - f2 / 3.0F) : 1.0F;
                if (this.darkenSetting.getValue() && l - WorldBlurRenderer.lastRenderNanos() < 150000000L) {
                    KillEffectGuiRenderer.screen(graphics, 0.9F * obj2 * f3);
                }

                if (this.worldProjection6.capture(mc, graphics.guiWidth(), graphics.guiHeight())) {
                    int obj3 = this.getColors()[0];
                    if (!this.enabled461) {
                        this.advance(obj, f, l);
                    }

                    this.updateSparks(mc, f);
                    int i = (this.count1145 * 6 + this.count1148 + 2) * 4;
                    float[] floats = new float[i * 2];
                    float[] floats2 = new float[i * 2];
                    int[] ints = new int[i];
                    int i2 = 0;
                    float f4 = pixelsPerBlock(graphics, 1.0F);
                    if (this.enabled461) {
                        if (this.count1144 != 2 && f2 < 0.4F && this.project(0.0F, (this.ratio1502 + this.ratio1503) / 2.0F, 0.0F)) {
                            float obj9 = 1.0F - f2 / 0.4F;
                            i2 = square(
                                floats,
                                floats2,
                                ints,
                                i2,
                                this.vector3f25.x,
                                this.vector3f25.y,
                                (this.ratio1503 - this.ratio1502) * 1.8F * f4 / this.vector3f25.z,
                                2.0F,
                                RenderColors.withOpacity(obj9 * obj9 * 0.9F, RenderColors.mix(obj3, 16777215, 0.4F))
                            );
                        }
                    } else {
                        boolean obj4 = this.count1144 == 0 || this.count1144 == 1;
                        float f5 = obj4 && this.stamp453 != 0L ? Mth.clamp((float)(l - this.stamp453) / 1.0E9F / 0.45F, 0.0F, 1.0F) : 0.0F;
                        if (obj4) {
                            this.ratio1505 = 1.0F + 0.14F * smooth(f5) + 0.03F * Mth.sin(f5 * 18.0F) * f5;
                        }

                        float obj5 = this.count1144 == 2 ? 1.0F - smooth(obj / this.ascendTime()) : 1.0F;
                        this.ghost(graphics, obj3, obj2 * obj5, this.count1144 == 3 ? smooth(obj / this.collapseTime()) : f5);
                        if (obj4 && f5 >= 1.0F) {
                            if (this.count1144 == 1) {
                                this.explode(0.6F, 1.8F, 0.8F, 2.0F, 0.06F, 0.08F, 0.7F, false);
                            } else {
                                this.explode(2.5F, 4.0F, 1.5F, 1.6F, 0.035F, 0.05F, 1.0F, false);
                            }
                        }

                        for (int i3 = 0; i3 < this.count1145; i3++) {
                            if (this.enabledArray9[i3]) {
                                float obj6 = this.orbProgress(i3, obj);

                                for (int i4 = 5; i4 >= 0; i4--) {
                                    float obj7 = Math.max(0.0F, obj6 - i4 * 0.045F);
                                    this.orbPoint(i3, obj7);
                                    if (this.project(this.ratioArray118[0], this.ratioArray118[1], this.ratioArray118[2])) {
                                        float obj8 = 1.0F - i4 / 6.0F;
                                        float f6 = 0.08F * (0.45F + 0.55F * obj8) * f4 / this.vector3f25.z;
                                        int i5 = RenderColors.withOpacity(
                                            obj2 * obj8 * obj8 * Math.min(1.0F, obj6 * 6.0F), RenderColors.mix(obj3, 16777215, i4 == 0 ? 0.6F : 0.1F)
                                        );
                                        i2 = square(floats, floats2, ints, i2, this.vector3f25.x, this.vector3f25.y, Math.max(0.8F, f6), 0.0F, i5);
                                    }
                                }
                            }
                        }
                    }

                    for (int i6 = 0; i6 < this.count1148; i6++) {
                        float obj10 = this.ratioArray120[i6] / this.ratioArray121[i6];
                        if (!(obj10 >= 1.0F) && this.project(this.ratioArray119[i6 * 6], this.ratioArray119[i6 * 6 + 1], this.ratioArray119[i6 * 6 + 2])) {
                            float obj11 = Math.max(0.8F, this.ratioArray122[i6] * (1.0F - 0.35F * obj10) * f4 / this.vector3f25.z);
                            float f7 = Math.min(1.0F, this.ratioArray120[i6] / 0.05F) * (1.0F - smooth((obj10 - 0.6F) / 0.4F));
                            i2 = square(
                                floats,
                                floats2,
                                ints,
                                i2,
                                this.vector3f25.x,
                                this.vector3f25.y,
                                obj11,
                                0.0F,
                                RenderColors.withOpacity(f7, RenderColors.mix(obj3, 16777215, 0.45F * (1.0F - obj10)))
                            );
                        }
                    }

                    KillEffectGuiRenderer.dots(graphics, floats, floats2, ints, i2);
                    graphics.nextStratum();
                }
            } else {
                this.enabled460 = false;
                this.stamp454 = l;
            }
        }
    }

    private void gather(float f, float f2, long l) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();
        float f3 = (this.ratio1502 + this.ratio1503) / 2.0F;
        float f4 = this.ratio1503 - this.ratio1502;
        int i = Math.min(this.count1146, (int)Math.floor(Math.max(0.0F, f - 0.15F) / this.pour() * this.count1146) + 1);

        while (this.count1145 < i) {
            int obj2 = this.count1145++;
            int i2 = obj2 * 10;
            float f5 = obj.nextFloat() * (float) (Math.PI * 2);
            float f6 = (obj.nextFloat() * 2.0F - 1.0F) * 1.1F;
            float f7 = 1.6F + obj.nextFloat() * 1.6F;
            this.ratioArray116[i2] = Mth.cos(f5) * Mth.cos(f6) * f7;
            this.ratioArray116[i2 + 1] = f3 + Mth.sin(f6) * f7 * 0.9F + f4 * 0.2F;
            this.ratioArray116[i2 + 2] = Mth.sin(f5) * Mth.cos(f6) * f7;
            this.surfacePoint(obj);
            this.ratioArray116[i2 + 6] = this.ratioArray118[0];
            this.ratioArray116[i2 + 7] = this.ratioArray118[1];
            this.ratioArray116[i2 + 8] = this.ratioArray118[2];
            float f8 = (obj.nextBoolean() ? 1 : -1) * (0.6F + obj.nextFloat() * 0.8F);
            this.ratioArray116[i2 + 3] = (this.ratioArray116[i2] + this.ratioArray116[i2 + 6]) / 2.0F - Mth.sin(f5) * f8;
            this.ratioArray116[i2 + 4] = (this.ratioArray116[i2 + 1] + this.ratioArray116[i2 + 7]) / 2.0F + 0.4F + obj.nextFloat() * 0.6F;
            this.ratioArray116[i2 + 5] = (this.ratioArray116[i2 + 2] + this.ratioArray116[i2 + 8]) / 2.0F + Mth.cos(f5) * f8;
            this.ratioArray116[i2 + 9] = 0.7F + obj.nextFloat() * 0.5F;
            this.ratioArray117[obj2] = f;
            this.enabledArray9[obj2] = true;
        }

        for (int i3 = 0; i3 < this.count1145; i3++) {
            if (this.enabledArray9[i3] && !(this.orbProgress(i3, f) < 1.0F)) {
                this.enabledArray9[i3] = false;
                this.count1147++;
                int i4 = i3 * 10;

                for (int i5 = 0; i5 < 4; i5++) {
                    float obj3 = obj.nextFloat() * (float) (Math.PI * 2);
                    this.addSpark(
                        this.ratioArray116[i4 + 6],
                        this.ratioArray116[i4 + 7],
                        this.ratioArray116[i4 + 8],
                        Mth.cos(obj3) * 0.7F,
                        0.4F + obj.nextFloat() * 0.6F,
                        Mth.sin(obj3) * 0.7F,
                        0.25F + obj.nextFloat() * 0.2F,
                        0.022F
                    );
                }
            }
        }

        this.ratio1508 = this.ratio1508 + ((float)this.count1147 / this.count1146 - this.ratio1508) * (1.0F - (float)Math.exp(-f2 * 8.0F));
        if (this.stamp453 == 0L && this.count1147 >= this.count1146 && this.ratio1508 > 0.985F) {
            this.stamp453 = l;
        }
    }

    private float orbProgress(int i, float f) {
        float obj = Mth.clamp((f - this.ratioArray117[i]) / this.ratioArray116[i * 10 + 9], 0.0F, 1.0F);
        return obj * obj * (3.0F - 2.0F * obj) * 0.6F + obj * obj * 0.4F;
    }

    private void orbPoint(int i, float f) {
        int obj = i * 10;
        float f2 = (1.0F - f) * (1.0F - f);
        float f3 = 2.0F * (1.0F - f) * f;
        float f4 = f * f;

        for (int i2 = 0; i2 < 3; i2++) {
            this.ratioArray118[i2] = this.ratioArray116[obj + i2] * f2 + this.ratioArray116[obj + 3 + i2] * f3 + this.ratioArray116[obj + 6 + i2] * f4;
        }
    }

    private void surfacePoint(ThreadLocalRandom threadLocalRandom) {
        int obj = threadLocalRandom.nextInt(this.count1143) * 12;
        float f = threadLocalRandom.nextFloat();
        float f2 = threadLocalRandom.nextFloat();

        for (int i = 0; i < 3; i++) {
            float obj2 = this.ratioArray115[obj + i];
            float f3 = this.ratioArray115[obj + 3 + i];
            float f4 = this.ratioArray115[obj + 6 + i];
            float f5 = this.ratioArray115[obj + 9 + i];
            this.ratioArray118[i] = Mth.lerp(f2, Mth.lerp(f, obj2, f3), Mth.lerp(f, f5, f4));
        }
    }

    private void explode(float f, float f2, float f3, float f4, float f5, float f6, float f7, boolean flag) {
        this.enabled461 = true;
        this.stamp452 = System.nanoTime();
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        float f8 = (this.ratio1502 + this.ratio1503) / 2.0F;
        int i = Math.min(640 - this.count1148, Math.round(Math.max(240, this.count1143 * 7) * f7));

        for (int i2 = 0; i2 < i; i2++) {
            float obj;
            float f9;
            float f10;
            float f11;
            float f12;
            float f13;
            if (flag) {
                float obj2 = threadLocalRandom.nextFloat() * (float) (Math.PI * 2);
                obj = 0.0F;
                f9 = f8;
                f10 = 0.0F;
                f11 = Mth.cos(obj2);
                f12 = (threadLocalRandom.nextFloat() - 0.3F) * 0.35F;
                f13 = Mth.sin(obj2);
            } else {
                this.surfacePoint(threadLocalRandom);
                obj = this.ratioArray118[0] * this.ratio1505;
                f9 = f8 + (this.ratioArray118[1] - f8) * this.ratio1505;
                f10 = this.ratioArray118[2] * this.ratio1505;
                f11 = obj;
                f12 = f9 - f8;
                f13 = f10;
            }

            float obj3 = Math.max(0.05F, (float)Math.sqrt(f11 * f11 + f12 * f12 + f13 * f13));
            float f14 = f + threadLocalRandom.nextFloat() * f2;
            this.addSpark(
                obj,
                f9,
                f10,
                f11 / obj3 * f14 + (threadLocalRandom.nextFloat() - 0.5F) * 1.5F,
                f12 / obj3 * f14 + f3 * (1.0F + threadLocalRandom.nextFloat() * 1.3F),
                f13 / obj3 * f14 + (threadLocalRandom.nextFloat() - 0.5F) * 1.5F,
                f4 + threadLocalRandom.nextFloat() * 1.2F,
                f5 + threadLocalRandom.nextFloat() * f6
            );
        }
    }

    private void advance(float f, float f2, long l) {
        switch (this.count1144) {
            case 1:
                this.ratio1508 = 1.0F;
                if (this.stamp453 == 0L && f > 0.5F) {
                    this.stamp453 = l;
                }
                break;
            case 2:
                this.ratio1508 = 1.0F;
                float f6 = f / this.ascendTime();
                this.ratio1506 = 1.4F * smooth(f6) * f6;
                ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
                float f4 = (this.ratio1502 + this.ratio1503) / 2.0F;
                int i = Math.round(f2 * 220.0F * (1.0F - f6));

                for (int i2 = 0; i2 < i; i2++) {
                    this.surfacePoint(threadLocalRandom);
                    float f5 = threadLocalRandom.nextFloat() * (float) (Math.PI * 2);
                    this.addSpark(
                        this.ratioArray118[0],
                        f4 + (this.ratioArray118[1] - f4) + this.ratio1506,
                        this.ratioArray118[2],
                        Mth.cos(f5) * 0.35F,
                        0.5F + threadLocalRandom.nextFloat() * 1.1F,
                        Mth.sin(f5) * 0.35F,
                        0.9F + threadLocalRandom.nextFloat() * 0.7F,
                        0.025F + threadLocalRandom.nextFloat() * 0.03F
                    );
                }

                if (f6 >= 1.0F) {
                    this.enabled461 = true;
                    this.stamp452 = l;
                }
                break;
            case 3:
                this.ratio1508 = 1.0F;
                float f3 = f / this.collapseTime();
                this.ratio1505 = 1.0F - 0.92F * smooth(f3) * smooth(f3);
                this.pull(f);
                if (f3 >= 1.0F) {
                    this.ratio1505 = 0.08F;
                    this.explode(4.0F, 4.0F, 0.6F, 1.4F, 0.03F, 0.05F, 1.1F, true);
                }
                break;
            default:
                this.gather(f, f2, l);
        }
    }

    private void pull(float f) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();
        float f2 = (this.ratio1502 + this.ratio1503) / 2.0F;
        float f3 = this.collapseTime();
        int i = Math.min(this.count1146, (int)Math.floor(f / (f3 * 0.5F) * this.count1146) + 1);

        while (this.count1145 < i) {
            int obj2 = this.count1145++;
            int i2 = obj2 * 10;
            float f4 = obj.nextFloat() * (float) (Math.PI * 2);
            float f5 = (obj.nextFloat() * 2.0F - 1.0F) * 1.2F;
            float f6 = 2.4F + obj.nextFloat() * 1.4F;
            this.ratioArray116[i2] = Mth.cos(f4) * Mth.cos(f5) * f6;
            this.ratioArray116[i2 + 1] = f2 + Mth.sin(f5) * f6;
            this.ratioArray116[i2 + 2] = Mth.sin(f4) * Mth.cos(f5) * f6;
            this.ratioArray116[i2 + 6] = 0.0F;
            this.ratioArray116[i2 + 7] = f2;
            this.ratioArray116[i2 + 8] = 0.0F;
            float f7 = 1.2F + obj.nextFloat();
            this.ratioArray116[i2 + 3] = this.ratioArray116[i2] / 2.0F - Mth.sin(f4) * f7;
            this.ratioArray116[i2 + 4] = (this.ratioArray116[i2 + 1] + f2) / 2.0F;
            this.ratioArray116[i2 + 5] = this.ratioArray116[i2 + 2] / 2.0F + Mth.cos(f4) * f7;
            this.ratioArray116[i2 + 9] = Math.max(0.2F, f3 - f);
            this.ratioArray117[obj2] = f;
            this.enabledArray9[obj2] = true;
        }

        for (int i3 = 0; i3 < this.count1145; i3++) {
            if (this.enabledArray9[i3] && this.orbProgress(i3, f) >= 1.0F) {
                this.enabledArray9[i3] = false;
            }
        }
    }

    private float ascendTime() {
        return this.durationSetting.getValue().intValue() / 10.0F * 0.6F + 0.8F;
    }

    private float collapseTime() {
        return 1.1F + this.durationSetting.getValue().intValue() / 10.0F * 0.2F;
    }

    private void addSpark(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8) {
        if (this.count1148 < 640) {
            int obj = this.count1148++;
            this.ratioArray119[obj * 6] = f;
            this.ratioArray119[obj * 6 + 1] = f2;
            this.ratioArray119[obj * 6 + 2] = f3;
            this.ratioArray119[obj * 6 + 3] = f4;
            this.ratioArray119[obj * 6 + 4] = f5;
            this.ratioArray119[obj * 6 + 5] = f6;
            this.ratioArray120[obj] = 0.0F;
            this.ratioArray121[obj] = f7;
            this.ratioArray122[obj] = f8;
        }
    }

    private void updateSparks(Minecraft mc, float f) {
        float obj = (float)Math.exp(-f * 0.6);
        int i = 0;

        for (int i2 = 0; i2 < this.count1148; i2++) {
            this.ratioArray120[i2] = this.ratioArray120[i2] + f;
            if (!(this.ratioArray120[i2] >= this.ratioArray121[i2])) {
                int obj2 = i2 * 6;
                this.ratioArray119[obj2 + 3] = this.ratioArray119[obj2 + 3] * obj;
                this.ratioArray119[obj2 + 5] = this.ratioArray119[obj2 + 5] * obj;
                this.ratioArray119[obj2 + 4] = this.ratioArray119[obj2 + 4] * obj - this.ratio1507 * f;

                for (int i3 = 0; i3 < 3; i3++) {
                    float obj3 = this.ratioArray119[obj2 + i3];
                    this.ratioArray119[obj2 + i3] = this.ratioArray119[obj2 + i3] + this.ratioArray119[obj2 + 3 + i3] * f;
                    if (this.solid(mc, this.ratioArray119[obj2], this.ratioArray119[obj2 + 1], this.ratioArray119[obj2 + 2])) {
                        this.ratioArray119[obj2 + i3] = obj3;
                        this.ratioArray119[obj2 + 3 + i3] = this.ratioArray119[obj2 + 3 + i3] * (i3 == 1 ? -0.45F : -0.5F);
                        if (i3 == 1) {
                            this.ratioArray119[obj2 + 3] = this.ratioArray119[obj2 + 3] * 0.7F;
                            this.ratioArray119[obj2 + 5] = this.ratioArray119[obj2 + 5] * 0.7F;
                            if (Math.abs(this.ratioArray119[obj2 + 4]) < 0.6F) {
                                this.ratioArray119[obj2 + 4] = 0.0F;
                            }
                        }
                    }
                }

                if (i != i2) {
                    System.arraycopy(this.ratioArray119, obj2, this.ratioArray119, i * 6, 6);
                    this.ratioArray120[i] = this.ratioArray120[i2];
                    this.ratioArray121[i] = this.ratioArray121[i2];
                    this.ratioArray122[i] = this.ratioArray122[i2];
                }

                i++;
            }
        }

        this.count1148 = i;
    }

    private boolean solid(Minecraft mc, float f, float f2, float f3) {
        double obj = this.coord302 + f;
        double d = this.coord303 + f2;
        double d2 = this.coord304 + f3;
        this.mutableBlockPos8.set(Mth.floor(obj), Mth.floor(d), Mth.floor(d2));
        VoxelShape collisionShape = mc.level.getBlockState(this.mutableBlockPos8).getCollisionShape(mc.level, this.mutableBlockPos8);
        if (collisionShape.isEmpty()) {
            return false;
        }

        AABB obj2 = collisionShape.bounds();
        double d3 = obj - this.mutableBlockPos8.getX();
        double d4 = d - this.mutableBlockPos8.getY();
        double d5 = d2 - this.mutableBlockPos8.getZ();
        return d3 >= obj2.minX && d3 <= obj2.maxX && d4 >= obj2.minY && d4 <= obj2.maxY && d5 >= obj2.minZ && d5 <= obj2.maxZ;
    }

    private void ghost(GuiGraphicsExtractor graphics, int i, float f, float f2) {
        float obj = this.ratio1502 + this.ratio1508 * (this.ratio1503 - this.ratio1502);
        int i2 = this.count1143 * 4 * 4;
        float[] floats = new float[i2 * 2];
        float[] floats2 = new float[i2 * 2];
        int[] ints = new int[i2];
        int i3 = 0;
        int i4 = RenderColors.withOpacity(f * 0.8F, RenderColors.mix(i, 16777215, 0.2F));
        int i5 = RenderColors.withOpacity(f, RenderColors.mix(i, 16777215, f2 * 0.5F));
        int i6 = RenderColors.withOpacity(f, RenderColors.mix(i, 16777215, 0.6F));
        float[] floats3 = new float[20];

        for (int i7 = 0; i7 < this.count1143; i7++) {
            for (int i8 = 0; i8 < 4; i8++) {
                int obj2 = (i7 * 4 + i8) * 3;
                floats3[i8 * 5] = this.ratioArray115[obj2];
                floats3[i8 * 5 + 1] = this.ratioArray115[obj2 + 1];
                floats3[i8 * 5 + 2] = this.ratioArray115[obj2 + 2];
                floats3[i8 * 5 + 3] = i8 != 1 && i8 != 2 ? 0.001F : 0.999F;
                floats3[i8 * 5 + 4] = i8 >= 2 ? 0.999F : 0.001F;
            }

            i3 = this.polygon(floats, floats2, ints, i3, floats3, 4, 0, i4);
            if (this.ratio1508 > 0.001F) {
                i3 = this.clipped(floats, floats2, ints, i3, floats3, -Float.MAX_VALUE, obj, 2, i5);
                if (this.ratio1508 < 0.995F) {
                    i3 = this.clipped(floats, floats2, ints, i3, floats3, obj - 0.05F, obj, 4, i6);
                }
            }
        }

        KillEffectGuiRenderer.ghosts(graphics, floats, floats2, ints, i3);
    }

    private int clipped(float[] floats, float[] floats2, int[] ints, int i, float[] floats3, float f, float f2, int i2, int i3) {
        float[] obj = clip(floats3, 4, f2, false);
        int i4 = obj.length / 5;
        if (i4 < 3) {
            return i;
        }

        float[] obj2 = clip(obj, i4, f, true);
        int i5 = obj2.length / 5;
        return i5 < 3 ? i : this.polygon(floats, floats2, ints, i, obj2, i5, i2, i3);
    }

    private static float[] clip(float[] floats, int i, float f, boolean flag) {
        float[] obj = new float[(i + 2) * 5];
        int i2 = 0;

        for (int i3 = 0; i3 < i; i3++) {
            int obj2 = (i3 + 1) % i;
            float f2 = floats[i3 * 5 + 1];
            float f3 = floats[obj2 * 5 + 1];
            boolean flag2 = flag ? f2 >= f : f2 <= f;
            boolean flag3 = flag ? f3 >= f : f3 <= f;
            if (flag2) {
                System.arraycopy(floats, i3 * 5, obj, i2 * 5, 5);
                i2++;
            }

            if (flag2 != flag3) {
                float obj3 = (f - f2) / (f3 - f2);

                for (int i4 = 0; i4 < 5; i4++) {
                    obj[i2 * 5 + i4] = Mth.lerp(obj3, floats[i3 * 5 + i4], floats[obj2 * 5 + i4]);
                }

                i2++;
            }
        }

        float[] obj4 = new float[i2 * 5];
        System.arraycopy(obj, 0, obj4, 0, i2 * 5);
        return obj4;
    }

    private int polygon(float[] floats, float[] floats2, int[] ints, int i, float[] floats3, int i2, int i3, int i4) {
        float[] obj = new float[i2 * 2];
        float f = (this.ratio1502 + this.ratio1503) / 2.0F;

        for (int i5 = 0; i5 < i2; i5++) {
            float obj2 = floats3[i5 * 5] * this.ratio1505;
            float f2 = f + (floats3[i5 * 5 + 1] - f) * this.ratio1505 + this.ratio1506;
            float f3 = floats3[i5 * 5 + 2] * this.ratio1505;
            if (!this.project(obj2, f2, f3)) {
                return i;
            }

            obj[i5 * 2] = this.vector3f25.x;
            obj[i5 * 2 + 1] = this.vector3f25.y;
        }

        for (int i7 = 1; i7 + 1 < i2; i7 += 2) {
            int[] obj3 = new int[]{0, i7, i7 + 1, Math.min(i7 + 2, i2 - 1)};
            if (i + 4 > ints.length) {
                return i;
            }

            for (int i6 : obj3) {
                floats[i * 2] = obj[i6 * 2];
                floats[i * 2 + 1] = obj[i6 * 2 + 1];
                floats2[i * 2] = i3 + floats3[i6 * 5 + 3];
                floats2[i * 2 + 1] = floats3[i6 * 5 + 4];
                ints[i++] = i4;
            }
        }

        return i;
    }

    private boolean project(float f, float f2, float f3) {
        return this.worldProjection6.project(this.coord302 + f, this.coord303 + f2, this.coord304 + f3, this.vector3f25);
    }

    private static float pixelsPerBlock(GuiGraphicsExtractor graphics, float f) {
        double obj = Math.toRadians(Minecraft.getInstance().options.fov().get().intValue());
        return (float)(graphics.guiHeight() / (2.0 * Math.tan(obj / 2.0) * Math.max(0.05F, f)));
    }

    private static int square(float[] floats, float[] floats2, int[] ints, int i, float f, float f2, float f3, float f4, int i2) {
        if (i + 4 > ints.length) {
            return i;
        }

        for (int i3 = 0; i3 < 4; i3++) {
            int obj = i3 >= 2 ? 1 : -1;
            int i4 = i3 != 1 && i3 != 2 ? -1 : 1;
            floats[i * 2] = f + obj * f3;
            floats[i * 2 + 1] = f2 + i4 * f3;
            floats2[i * 2] = f4 + (obj > 0 ? 1 : 0);
            floats2[i * 2 + 1] = i4 > 0 ? 1.0F : 0.0F;
            ints[i++] = i2;
        }

        return i;
    }

    private static float smooth(float f) {
        f = Mth.clamp(f, 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }

    public static float[] capture(Minecraft mc, LivingEntity living) {
        EntityRenderDispatcher entityRenderDispatcher = mc.getEntityRenderDispatcher();
        if (!(entityRenderDispatcher.extractEntity(living, 1.0F) instanceof LivingEntityRenderState livingEntityRenderState)) {
            return null;
        } else if (!(entityRenderDispatcher.getRenderer(livingEntityRenderState) instanceof LivingEntityRenderer livingEntityRenderer)) {
            return null;
        } else {
            livingEntityRenderState.deathTime = 0.0F;
            EntityModel model = livingEntityRenderer.getModel();
            List list = model.allParts();
            PartPose[] partPoseArr = new PartPose[list.size()];
            boolean[] flags = new boolean[list.size()];

            for (int i = 0; i < list.size(); i++) {
                partPoseArr[i] = ((ModelPart)list.get(i)).storePose();
                flags[i] = ((ModelPart)list.get(i)).visible;
            }

            boolean obj = false;

            float[] floats;
            try {
                obj = true;
                model.setupAnim(livingEntityRenderState);
                PoseStack poseStack = new PoseStack();
                Vec3 renderOffset = livingEntityRenderer.getRenderOffset(livingEntityRenderState);
                poseStack.translate(renderOffset.x, renderOffset.y, renderOffset.z);
                poseStack.scale(livingEntityRenderState.scale, livingEntityRenderState.scale, livingEntityRenderState.scale);
                LivingEntityRendererAccessor livingEntityRendererAccessor = (LivingEntityRendererAccessor)livingEntityRenderer;
                livingEntityRendererAccessor.veylance$setupRotations(livingEntityRenderState, poseStack, livingEntityRenderState.bodyRot, livingEntityRenderState.scale);
                poseStack.scale(-1.0F, -1.0F, 1.0F);
                livingEntityRendererAccessor.veylance$scale(livingEntityRenderState, poseStack);
                poseStack.translate(0.0F, -1.501F, 0.0F);
                ArrayList list2 = new ArrayList(1024);
                Visitor visitor = makeVisitor3(model, list2);
                if (model instanceof HumanoidModel humanoidModel) {
                    model.root().translateAndRotate(poseStack);
                    Iterator it = List.of(humanoidModel.head, humanoidModel.body, humanoidModel.rightArm, humanoidModel.leftArm, humanoidModel.rightLeg, humanoidModel.leftLeg).iterator();

                    while (it.hasNext()) {
                        ((ModelPart)it.next()).visit(poseStack, visitor);
                    }
                } else {
                    model.root().visit(poseStack, visitor);
                }

                float[] obj2 = new float[list2.size()];

                for (int i3 = 0; i3 < obj2.length; i3++) {
                    obj2[i3] = (Float)list2.get(i3);
                }

                floats = obj2;
                obj = false;
            } finally {
                if (obj) {
                    for (int i2 = 0; i2 < list.size(); i2++) {
                        ((ModelPart)list.get(i2)).loadPose(partPoseArr[i2]);
                        ((ModelPart)list.get(i2)).visible = flags[i2];
                    }
                }
            }

            for (int i4 = 0; i4 < list.size(); i4++) {
                ((ModelPart)list.get(i4)).loadPose(partPoseArr[i4]);
                ((ModelPart)list.get(i4)).visible = flags[i4];
            }

            return floats;
        }
    }

    private static void lmb_capture_0(EntityModel entityModel, List list, Pose pose2, String str, int i, Cube cube) {
        if (!(entityModel instanceof HumanoidModel) || str.isEmpty()) {
            for (Polygon polygon : cube.polygons) {
                Vertex[] obj = polygon.vertices();
                if (obj.length == 4) {
                    for (Vertex vertex : obj) {
                        Vector3f obj2 = pose2.pose().transformPosition(vertex.worldX(), vertex.worldY(), vertex.worldZ(), new Vector3f());
                        list.add(obj2.x);
                        list.add(obj2.y);
                        list.add(obj2.z);
                    }
                }
            }
        }
    }

    private static boolean lmb_onAttack_0(LivingEntity living, KillEffectModule.Mark mark) {
        return mark.entity() == living;
    }

    public static Predicate<KillEffectModule.Mark> makePredicate60(LivingEntity living) {
        return (_p0) -> KillEffectModule.readValue172(living, (KillEffectModule.Mark)_p0);
    }

    public static Visitor makeVisitor3(EntityModel entityModel, List list) {
        return (_p0, _p1, _p2, _p3) -> { KillEffectModule.writeValue110(entityModel, list, _p0, _p1, _p2, _p3); };
    }

    public static boolean readValue172(LivingEntity living, KillEffectModule.Mark mark) {
        return lmb_onAttack_0(living, mark);
    }

    public static void writeValue110(EntityModel entityModel, List list, Pose pose, String str, int i, Cube cube) {
        lmb_capture_0(entityModel, list, pose, str, i, cube);
    }

    static {
        List obj = List.of("Gather", "Shatter", "Ascend", "Collapse");
        entries135 = obj;
    }

    public record Mark(LivingEntity entity, long time) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, KillEffectModule.Mark.class, "entity;time", "1:entity\n1:time");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, KillEffectModule.Mark.class, "entity;time", "1:entity\n1:time");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, KillEffectModule.Mark.class, "entity;time", "1:entity\n1:time");
        }
    }

}
