package ru.veylance.client.module.visuals;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModulePreviewSelection;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.gui.TrailEffectRenderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.ModelPart.Cube;
import net.minecraft.client.model.geom.ModelPart.Polygon;
import net.minecraft.client.model.geom.ModelPart.Vertex;
import net.minecraft.client.model.geom.ModelPart.Visitor;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.veylance.mixin.LivingEntityRendererAccessor;
import ru.veylance.client.util.RecordSupport;

public final class TrailsModule extends ClientModule {
    private static final int count1199 = 400;
    private static final int count1200 = 10;
    private static final int count1201 = 256;
    private static final int count1202 = 48;
    private static final double coord364 = 0.08;
    private static final double coord365 = 64.0;
    private static final double coord366 = 0.3;
    private static final double coord367 = 0.8;
    private static final double coord368 = 0.11;
    private static final int count1203 = 360;
    private static final float ratio1640 = 0.6F;
    private static final float ratio1641 = 1.8F;
    private final ChoiceSetting choiceSetting24 = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", List.of("Stardust", "Glow"), "Stardust"));
    private final ChoiceSetting choiceSetting25 = (ChoiceSetting)this.addSetting(new ChoiceSetting("color", "Color", List.of("Theme", "Rainbow"), "Theme"));
    private final SliderSetting sliderSetting82 = (SliderSetting)this.addSetting(new SliderSetting("duration", "Duration", 3, 50, 1, 15, "s", 10));
    private final SliderSetting sliderSetting83 = (SliderSetting)this.addSetting(new SliderSetting("width", "Size", 2, 30, 1, 16, "blocks", 100));
    private final SliderSetting sliderSetting84 = (SliderSetting)this.addSetting(new SliderSetting("height", "Height", 0, 180, 5, 10, "blocks", 100));
    private final SliderSetting sliderSetting85 = (SliderSetting)this.addSetting(new SliderSetting("opacity", "Opacity", 10, 100, 5, 80, "%"));
    private final ArrayDeque arrayDeque18 = new ArrayDeque();
    private final ArrayDeque arrayDeque19 = new ArrayDeque();
    private LocalPlayer player13;
    private ClientLevel level9;
    private boolean enabled480;
    private boolean enabled481;
    private double coord369;
    private double coord370;
    private double coord371;
    private double coord372;
    private float ratio1642;
    private long stamp485;
    private int count1204;
    private double[] coordArray20 = new double[0];
    private double[] coordArray21 = new double[0];
    private double[] coordArray22 = new double[0];
    private double[] coordArray23 = new double[0];
    private float[] ratioArray156 = new float[0];
    private float[] ratioArray157 = new float[0];
    private float[] ratioArray158 = new float[0];

    public TrailsModule() {
        super("trails", "Trails", ModuleCategory.VISUALS, "hud-flame", 0.0F, false);
        this.addColorSettings(210, 260);
        this.sliderSetting83.setVisibility(makeBooleanSupplier(this));
        this.sliderSetting84.setVisibility(makeBooleanSupplier2(this));
    }

    public ChoiceSetting resolveChoiceSetting14() {
        return this.choiceSetting24;
    }

    public ChoiceSetting resolveChoiceSetting15() {
        return this.choiceSetting25;
    }

    public SliderSetting resolveSliderSetting45() {
        return this.sliderSetting82;
    }

    public SliderSetting resolveSliderSetting48() {
        return this.sliderSetting83;
    }

    public SliderSetting resolveSliderSetting46() {
        return this.sliderSetting84;
    }

    public SliderSetting resolveSliderSetting47() {
        return this.sliderSetting85;
    }

    public boolean isValid40() {
        return "Stardust".equals(this.choiceSetting24.getValue());
    }

    @Override
    public void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (this.check329(mc) && player.isAlive() && !player.isSpectator() && !mc.options.getCameraType().isFirstPerson()) {
            long obj = System.nanoTime();
            float f = player.getBbHeight() * 0.6F;
            double d = 0.0;
            TrailsModule.Point point = (TrailsModule.Point)this.arrayDeque18.peekLast();
            if (point != null) {
                double obj2 = compute239(point.x(), point.y(), point.z(), player.xOld, player.yOld, player.zOld);
                if (obj2 > 64.0) {
                    this.arrayDeque18.clear();
                } else {
                    if (obj2 < 4.0E-4) {
                        this.arrayDeque18.pollLast();
                        this.arrayDeque18.addLast(new TrailsModule.Point(point.x(), point.y(), point.z(), obj, point.length(), f));
                        return;
                    }

                    d = point.length() + Math.sqrt(obj2);
                }
            }

            this.arrayDeque18.addLast(new TrailsModule.Point(player.xOld, player.yOld, player.zOld, obj, d, f));

            while (this.arrayDeque18.size() > 400) {
                this.arrayDeque18.removeFirst();
            }
        }
    }

    @Override
    protected void onEnable() {
        this.arrayDeque18.clear();
        this.arrayDeque19.clear();
    }

    public void process357(LevelExtractionContext levelExtractionContext) {
        this.enabled480 = false;
        if (!ModuleSuspension.isSuspended()) {
            Minecraft minecraft = Minecraft.getInstance();
            if (this.check329(minecraft) && levelExtractionContext.level() == this.level9) {
                this.enabled481 = this.isActive() && this.player13.isAlive() && !this.player13.isSpectator() && ModulePreviewSelection.isThirdPersonOrPreview();
                if (this.isActive() || !this.arrayDeque18.isEmpty() || !this.arrayDeque19.isEmpty()) {
                    LocalPlayer obj = this.player13;
                    float gameTimeDeltaPartialTick = levelExtractionContext.deltaTracker().getGameTimeDeltaPartialTick(!this.level9.tickRateManager().isEntityFrozen(obj));
                    this.coord369 = Mth.lerp(gameTimeDeltaPartialTick, obj.xOld, obj.getX());
                    this.coord370 = Mth.lerp(gameTimeDeltaPartialTick, obj.yOld, obj.getY());
                    this.coord371 = Mth.lerp(gameTimeDeltaPartialTick, obj.zOld, obj.getZ());
                    this.ratio1642 = obj.getBbHeight() * 0.6F;
                    this.stamp485 = System.nanoTime();
                    this.process358(this.computeKey25());
                    TrailsModule.Point point = (TrailsModule.Point)this.arrayDeque18.peekLast();
                    if (point != null && compute239(point.x(), point.y(), point.z(), this.coord369, this.coord370, this.coord371) > 64.0) {
                        this.arrayDeque18.clear();
                        this.arrayDeque19.clear();
                        point = null;
                    }

                    this.coord372 = point == null ? 0.0 : point.length() + Math.sqrt(compute239(point.x(), point.y(), point.z(), this.coord369, this.coord370, this.coord371));
                    if (this.isValid40()) {
                        this.arrayDeque19.clear();
                    } else {
                        while (!this.arrayDeque19.isEmpty() && this.stamp485 - ((TrailsModule.Ghost)this.arrayDeque19.peekFirst()).time() >= this.computeKey24()) {
                            this.arrayDeque19.removeFirst();
                        }

                        if (this.enabled481) {
                            this.update200(minecraft, obj, gameTimeDeltaPartialTick);
                        }
                    }

                    this.enabled480 = true;
                }
            }
        }
    }

    public void process359(LevelRenderContext levelRenderContext) {
        if (!ModuleSuspension.isSuspended() && this.enabled480 && !Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            Vec3 pos = levelRenderContext.levelState().cameraRenderState.pos;
            int[] colors = this.getColors();
            if (this.isValid40()) {
                this.process360(levelRenderContext, pos, colors);
            } else {
                this.process361(levelRenderContext, pos, colors);
            }
        }
    }

    private void process360(LevelRenderContext levelRenderContext, Vec3 vec, int[] ints) {
        int obj = this.computeIndex157(vec, false, 0.0F);
        if (obj >= 0) {
            int obj2 = this.count1204 - 1;
            float f = (float)this.computeKey25() / 1.0E9F;
            float f2 = this.sliderSetting85.getValue().intValue() / 100.0F;
            float f3 = this.sliderSetting83.getValue().intValue() / 100.0F;
            float f4 = RenderColors.timePhase(this.stamp485, 0.12);
            float f5 = (float)(this.stamp485 % 3600000000000L) / 1.0E9F;
            boolean flag = this.check328();
            Quaternionf orientation = levelRenderContext.levelState().cameraRenderState.orientation;
            Vector3f vector3f = new Vector3f(1.0F, 0.0F, 0.0F).rotate(orientation);
            Vector3f vector3f2 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(orientation);
            double d = this.coordArray23[obj];
            double d2 = this.coordArray23[obj2];
            double d3 = 0.11;

            while ((d2 - d) / d3 > 360.0) {
                d3 *= 2.0;
            }

            long obj3 = (long)Math.ceil(d / d3);
            long l = (long)Math.floor(d2 / d3);
            int i = (int)Math.max(0L, l - obj3 + 1L) * 8;
            if (i != 0) {
                float[] obj4 = new float[i * 3];
                float[] floats = new float[i * 2];
                int[] ints2 = new int[i];
                int i2 = 0;
                int i3 = obj;

                for (long l2 = obj3; l2 <= l; l2++) {
                    double obj5 = l2 * d3;

                    while (i3 < obj2 - 1 && this.coordArray23[i3 + 1] < obj5) {
                        i3++;
                    }

                    double obj6 = this.coordArray23[i3 + 1] - this.coordArray23[i3];
                    float f6 = obj6 > 1.0E-9 ? (float)Mth.clamp((obj5 - this.coordArray23[i3]) / obj6, 0.0, 1.0) : 0.0F;
                    float f7 = Mth.clamp(Mth.lerp(f6, this.ratioArray156[i3], this.ratioArray156[i3 + 1]) / f, 0.0F, 1.0F);
                    float f8 = 1.0F - f7;
                    float f9 = Mth.lerp(f6, this.ratioArray157[i3], this.ratioArray157[i3 + 1]);
                    int i4 = (int)(l2 & 1023L);
                    double d4 = i4 * 2.399963;
                    double d5 = (0.04 + i4 % 7 * 0.035) * (0.6 + f3);
                    double d6 = f7 * (0.18 + i4 % 5 * 0.05);
                    double d7 = Mth.lerp(f6, this.coordArray20[i3], this.coordArray20[i3 + 1]) + Math.cos(d4) * (d5 + d6);
                    double d8 = Mth.lerp(f6, this.coordArray21[i3], this.coordArray21[i3 + 1]) + (i4 % 9 - 4) * 0.035 + f7 * (0.35 + i4 % 3 * 0.15);
                    double d9 = Mth.lerp(f6, this.coordArray22[i3], this.coordArray22[i3 + 1]) + Math.sin(d4) * (d5 + d6);
                    float f10 = (float)Math.sqrt(d7 * d7 + d8 * d8 + d9 * d9);
                    float f11 = 0.45F + 0.55F * (0.5F + 0.5F * Mth.sin(f5 * (5 + i4 % 4) + i4 * 1.7F));
                    float f12 = f2 * smooth(f8 / 0.55F) * smooth(f9 / 0.35F) * smooth((f10 - 0.6F) / 0.8F);
                    if (!(f12 < 0.004F)) {
                        float obj7 = f3 * (0.55F + i4 % 5 * 0.12F) * (0.45F + 0.55F * f8);
                        int i5 = flag
                            ? Mth.hsvToRgb(Mth.frac(f4 - f9 * 0.05F + i4 % 13 * 0.01F), 0.55F, 1.0F) & 16777215
                            : RenderColors.mix(ints[0], ints[1], i4 % 10 / 9.0F * 0.6F + f7 * 0.4F);
                        i2 = computeIndex159(
                            obj4,
                            floats,
                            ints2,
                            i2,
                            d7,
                            d8,
                            d9,
                            vector3f,
                            vector3f2,
                            obj7 * 2.2F,
                            0.02F,
                            0.98F,
                            RenderColors.withOpacity(f12 * 0.28F * (0.6F + 0.4F * f11), i5)
                        );
                        i2 = computeIndex159(
                            obj4,
                            floats,
                            ints2,
                            i2,
                            d7,
                            d8,
                            d9,
                            vector3f,
                            vector3f2,
                            obj7,
                            1.02F,
                            1.98F,
                            RenderColors.withOpacity(Math.min(1.0F, f12 * f11), RenderColors.mix(i5, 16777215, 0.5F * f8 * f8))
                        );
                    }
                }

                TrailEffectRenderer.submitParticles(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), obj4, floats, ints2, i2);
            }
        }
    }

    private void process361(LevelRenderContext levelRenderContext, Vec3 vec, int[] ints) {
        int obj = this.computeIndex157(vec, true, 1.8F);
        if (obj >= 0) {
            int obj2 = this.count1204 - 1;
            float f = (float)this.computeKey25() / 1.0E9F;
            float f2 = this.sliderSetting85.getValue().intValue() / 100.0F;
            float f3 = RenderColors.timePhase(this.stamp485, 0.12);
            boolean flag = this.check328();
            Quaternionf orientation = levelRenderContext.levelState().cameraRenderState.orientation;
            Vector3f vector3f = new Vector3f(1.0F, 0.0F, 0.0F).rotate(orientation);
            Vector3f vector3f2 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(orientation);
            double d = this.coordArray23[obj];
            double d2 = this.coordArray23[obj2];
            double d3 = 0.3;

            while ((d2 - d) / d3 > 256.0) {
                d3 *= 2.0;
            }

            long obj3 = (long)Math.ceil(d / d3);
            long l = (long)Math.floor(d2 / d3);
            int i = 0;

            for (TrailsModule.Ghost ghost : (Iterable<TrailsModule.Ghost>)(Object)(this.arrayDeque19)) {
                i += ghost.positions().length / 3;
            }

            int obj8 = i + (int)Math.max(0L, l - obj3 + 1L) * 8;
            float[] floats2 = new float[obj8 * 3];
            float[] floats = new float[obj8 * 2];
            int[] ints2 = new int[obj8];
            int i2 = this.computeIndex158(vec, floats2, floats, ints2, f2, f3, flag, ints);
            int i3 = i2;
            int i4 = obj;

            for (long l2 = obj3; l2 <= l; l2++) {
                double obj4 = l2 * d3;

                while (i4 < obj2 - 1 && this.coordArray23[i4 + 1] < obj4) {
                    i4++;
                }

                double obj5 = this.coordArray23[i4 + 1] - this.coordArray23[i4];
                float f4 = obj5 > 1.0E-9 ? (float)Mth.clamp((obj4 - this.coordArray23[i4]) / obj5, 0.0, 1.0) : 0.0F;
                float f5 = Mth.clamp(Mth.lerp(f4, this.ratioArray156[i4], this.ratioArray156[i4 + 1]) / f, 0.0F, 1.0F);
                float f6 = 1.0F - f5;
                float f7 = Mth.lerp(f4, this.ratioArray157[i4], this.ratioArray157[i4 + 1]);
                int i5 = (int)(l2 & 1023L);
                double d4 = i5 * 2.399963;
                double d5 = f5 * (0.3 + i5 % 5 * 0.08);
                double d6 = Mth.lerp(f4, this.coordArray20[i4], this.coordArray20[i4 + 1]) + Math.cos(d4) * d5;
                double d7 = Mth.lerp(f4, this.coordArray21[i4], this.coordArray21[i4 + 1]) + f5 * (i5 % 7) * 0.05;
                double d8 = Mth.lerp(f4, this.coordArray22[i4], this.coordArray22[i4 + 1]) + Math.sin(d4) * d5;
                float f8 = (float)Math.sqrt(f5);
                float f9 = (0.55F + 1.9F * f8) * (0.85F + i5 % 11 * 0.03F);
                float f10 = (float)Math.sqrt(d6 * d6 + d7 * d7 + d8 * d8);
                float f11 = f2 * smooth(f6 / 0.6F) * smooth((f7 - 0.6F) / 1.0F);
                float f12 = f11 * Mth.lerp(f8, 0.24F, 0.035F) * smooth((f10 - f9 * 0.7F - 0.3F) / 1.5F);
                int i6 = flag ? Mth.hsvToRgb(Mth.frac(f3 - f7 * 0.05F), 0.55F, 1.0F) & 16777215 : RenderColors.mix(ints[0], ints[1], f5);
                if (f12 >= 0.003F) {
                    i3 = computeIndex159(
                        floats2,
                        floats,
                        ints2,
                        i3,
                        d6,
                        d7,
                        d8,
                        vector3f,
                        vector3f2,
                        f9,
                        i5 + 0.02F,
                        i5 + 0.98F,
                        RenderColors.withOpacity(f12, RenderColors.mix(i6, 16777215, 0.45F * f6 * f6))
                    );
                }

                float obj6 = f9 * 2.2F;
                float f13 = f11 * Mth.lerp(f8, 0.06F, 0.016F) * smooth((f10 - obj6 * 0.7F - 0.3F) / 2.0F);
                if ((i5 & 1) == 0 && f13 >= 0.003F) {
                    int obj7 = i5 + 512 & 1023;
                    i3 = computeIndex159(
                        floats2,
                        floats,
                        ints2,
                        i3,
                        d6,
                        d7,
                        d8,
                        vector3f,
                        vector3f2,
                        obj6,
                        obj7 + 0.02F,
                        obj7 + 0.98F,
                        RenderColors.withOpacity(f13, i6)
                    );
                }
            }

            TrailEffectRenderer.submitTrails(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), floats2, floats, ints2, i2, i3);
        }
    }

    private int computeIndex158(Vec3 vec, float[] floats, float[] floats2, int[] ints, float f, float f2, boolean flag, int[] ints2) {
        float obj = (float)this.computeKey24();
        int i = 0;

        for (TrailsModule.Ghost ghost : (Iterable<TrailsModule.Ghost>)(Object)(this.arrayDeque19)) {
            float obj2 = (float)(this.stamp485 - ghost.time()) / obj;
            double d = Math.sqrt(compute239(ghost.x(), ghost.y(), ghost.z(), this.coord369, this.coord370, this.coord371));
            double d2 = ghost.x() - vec.x;
            double d3 = ghost.y() - vec.y + 0.5399999856948853 * obj2 * (2.0F - obj2);
            double d4 = ghost.z() - vec.z;
            float f3 = (float)Math.sqrt(d2 * d2 + (d3 + 0.9) * (d3 + 0.9) + d4 * d4);
            float f4 = f * 0.2F * smooth((float)(d - 0.6) / 0.8F) * smooth((1.0F - obj2) / 0.8F) * smooth((f3 - 1.5F) / 2.0F);
            if (!(obj2 >= 1.0F) && !(f4 < 0.003F)) {
                int obj3 = flag ? Mth.hsvToRgb(Mth.frac(f2 - (float)d * 0.05F), 0.55F, 1.0F) & 16777215 : RenderColors.mix(ints2[0], ints2[1], obj2);
                int i2 = RenderColors.withOpacity(f4, RenderColors.mix(obj3, 16777215, 0.2F * (1.0F - obj2)));
                float f5 = 1.0F + 0.18F * obj2;
                float[] floats3 = ghost.positions();
                float[] floats4 = ghost.uvs();

                for (int i3 = 0; i3 < floats3.length / 3; i3++) {
                    floats[i * 3] = (float)(d2 + floats3[i3 * 3] * f5);
                    floats[i * 3 + 1] = (float)(d3 + 0.9 + (floats3[i3 * 3 + 1] - 0.9) * f5);
                    floats[i * 3 + 2] = (float)(d4 + floats3[i3 * 3 + 2] * f5);
                    floats2[i * 2] = floats4[i3 * 2];
                    floats2[i * 2 + 1] = floats4[i3 * 2 + 1];
                    ints[i++] = i2;
                }
            }
        }

        return i;
    }

    private void update200(Minecraft mc, LocalPlayer player, float f) {
        if (!player.isInvisible() && !player.isSleeping()) {
            TrailsModule.Ghost obj = (TrailsModule.Ghost)this.arrayDeque19.peekLast();
            if (obj == null
                ? !(compute239(player.xOld, player.yOld, player.zOld, player.getX(), player.getY(), player.getZ()) < 1.0E-4)
                : !(compute239(obj.x(), obj.y(), obj.z(), this.coord369, this.coord370, this.coord371) < 0.6400000000000001) && this.stamp485 - obj.time() >= 40000000L) {
                float[][] obj2 = compute237(mc, player, f);
                if (obj2 != null) {
                    this.arrayDeque19.addLast(new TrailsModule.Ghost(this.coord369, this.coord370, this.coord371, this.stamp485, obj2[0], obj2[1]));

                    while (this.arrayDeque19.size() > 48) {
                        this.arrayDeque19.removeFirst();
                    }
                }
            }
        }
    }

    private static float[][] compute237(Minecraft mc, LocalPlayer player, float f) {
        if (!(mc.getEntityRenderDispatcher().extractEntity(player, f) instanceof AvatarRenderState avatarRenderState)) {
            return null;
        } else {
            AvatarRenderer renderer = mc.getEntityRenderDispatcher().getRenderer(avatarRenderState);
            PlayerModel model = (PlayerModel)renderer.getModel();
            List list = model.allParts();
            PartPose[] partPoseArr = new PartPose[list.size()];
            boolean[] flags = new boolean[list.size()];

            for (int i = 0; i < list.size(); i++) {
                partPoseArr[i] = ((ModelPart)list.get(i)).storePose();
                flags[i] = ((ModelPart)list.get(i)).visible;
            }

            boolean obj = false;

            float[][] floats;
            try {
                obj = true;
                model.setupAnim(avatarRenderState);
                PoseStack poseStack = new PoseStack();
                Vec3 renderOffset = renderer.getRenderOffset(avatarRenderState);
                poseStack.translate(renderOffset.x, renderOffset.y, renderOffset.z);
                poseStack.scale(avatarRenderState.scale, avatarRenderState.scale, avatarRenderState.scale);
                LivingEntityRendererAccessor livingEntityRendererAccessor = (LivingEntityRendererAccessor)renderer;
                livingEntityRendererAccessor.veylance$setupRotations(avatarRenderState, poseStack, avatarRenderState.bodyRot, avatarRenderState.scale);
                poseStack.scale(-1.0F, -1.0F, 1.0F);
                livingEntityRendererAccessor.veylance$scale(avatarRenderState, poseStack);
                poseStack.translate(0.0F, -1.501F, 0.0F);
                model.root().translateAndRotate(poseStack);
                ArrayList list2 = new ArrayList(432);
                ArrayList list3 = new ArrayList(288);
                Iterator it = List.of(model.head, model.body, model.rightArm, model.leftArm, model.rightLeg, model.leftLeg).iterator();

                while (it.hasNext()) {
                    ((ModelPart)it.next()).visit(poseStack, makeVisitor(list2, list3));
                }

                floats = new float[][]{compute240(list2), compute240(list3)};
                obj = false;
            } finally {
                if (obj) {
                    for (int i2 = 0; i2 < list.size(); i2++) {
                        ((ModelPart)list.get(i2)).loadPose(partPoseArr[i2]);
                        ((ModelPart)list.get(i2)).visible = flags[i2];
                    }
                }
            }

            for (int i3 = 0; i3 < list.size(); i3++) {
                ((ModelPart)list.get(i3)).loadPose(partPoseArr[i3]);
                ((ModelPart)list.get(i3)).visible = flags[i3];
            }

            return floats;
        }
    }

    private static float[] compute240(ArrayList list) {
        float[] obj = new float[list.size()];

        for (int i = 0; i < obj.length; i++) {
            obj[i] = (Float)list.get(i);
        }

        return obj;
    }

    private static int computeIndex159(
        float[] floats,
        float[] floats2,
        int[] ints,
        int i,
        double d,
        double d2,
        double d3,
        Vector3f vector3f,
        Vector3f vector3f2,
        float f,
        float f2,
        float f3,
        int i2
    ) {
        for (int i3 = 0; i3 < 4; i3++) {
            int obj = i3 != 1 && i3 != 2 ? -1 : 1;
            int i4 = i3 >= 2 ? 1 : -1;
            floats[i * 3] = (float)(d + (vector3f.x * obj + vector3f2.x * i4) * f);
            floats[i * 3 + 1] = (float)(d2 + (vector3f.y * obj + vector3f2.y * i4) * f);
            floats[i * 3 + 2] = (float)(d3 + (vector3f.z * obj + vector3f2.z * i4) * f);
            floats2[i * 2] = obj > 0 ? f3 : f2;
            floats2[i * 2 + 1] = i4 > 0 ? 0.0F : 1.0F;
            ints[i++] = i2;
        }

        return i;
    }

    private int computeIndex157(Vec3 vec, boolean flag, float f) {
        int obj = this.arrayDeque18.size() + (this.enabled481 ? 1 : 0);
        if (obj < 2) {
            return -1;
        }

        double obj2 = this.sliderSetting84.getValue().intValue() / 100.0;
        double[] doubles = new double[obj];
        double[] doubles2 = new double[obj];
        double[] doubles3 = new double[obj];
        double[] doubles4 = new double[obj];
        float[] floats = new float[obj];
        int i = 0;

        for (TrailsModule.Point point : (Iterable<TrailsModule.Point>)(Object)(this.arrayDeque18)) {
            doubles[i] = point.x() - vec.x;
            doubles2[i] = point.y() + (flag ? point.body() : obj2) - vec.y;
            doubles3[i] = point.z() - vec.z;
            doubles4[i] = point.length();
            floats[i++] = (float)(this.stamp485 - point.time()) / 1.0E9F;
        }

        if (this.enabled481) {
            doubles[i] = this.coord369 - vec.x;
            doubles2[i] = this.coord370 + (flag ? this.ratio1642 : obj2) - vec.y;
            doubles3[i] = this.coord371 - vec.z;
            doubles4[i] = this.coord372;
        }

        int obj7 = this.computeIndex160(doubles, doubles2, doubles3, floats, doubles4, obj);
        float f2 = (float)this.computeKey25() / 1.0E9F;
        if (this.ratioArray156[obj7 - 1] >= f2) {
            return -1;
        }

        int obj3 = 0;

        while (obj3 < obj7 - 2 && this.ratioArray156[obj3 + 1] >= f2) {
            obj3++;
        }

        if (this.ratioArray156[obj3] > f2) {
            float obj4 = (this.ratioArray156[obj3] - f2) / (this.ratioArray156[obj3] - this.ratioArray156[obj3 + 1]);
            this.coordArray20[obj3] = Mth.lerp(obj4, this.coordArray20[obj3], this.coordArray20[obj3 + 1]);
            this.coordArray21[obj3] = Mth.lerp(obj4, this.coordArray21[obj3], this.coordArray21[obj3 + 1]);
            this.coordArray22[obj3] = Mth.lerp(obj4, this.coordArray22[obj3], this.coordArray22[obj3 + 1]);
            this.coordArray23[obj3] = Mth.lerp(obj4, this.coordArray23[obj3], this.coordArray23[obj3 + 1]);
            this.ratioArray156[obj3] = f2;
        }

        for (int i4 = obj3; f > 0.0F && i4 < obj7; i4++) {
            float obj5 = this.ratioArray156[i4] / f2;
            this.coordArray21[i4] = this.coordArray21[i4] + f * obj5 * (2.0F - obj5);
        }

        this.ratioArray157[obj7 - 1] = 0.0F;

        for (int i5 = obj7 - 2; i5 >= obj3; i5--) {
            this.ratioArray157[i5] = this.ratioArray157[i5 + 1]
                + (float)Math.sqrt(compute239(this.coordArray20[i5], this.coordArray21[i5], this.coordArray22[i5], this.coordArray20[i5 + 1], this.coordArray21[i5 + 1], this.coordArray22[i5 + 1]));
        }

        double obj8 = 0.0;
        double d = 1.0;
        double d2 = 0.0;

        for (int i2 = obj3; i2 < obj7; i2++) {
            int obj6 = Math.max(i2 - 1, obj3);
            int i3 = Math.min(i2 + 1, obj7 - 1);
            double d3 = this.coordArray20[i3] - this.coordArray20[obj6];
            double d4 = this.coordArray21[i3] - this.coordArray21[obj6];
            double d5 = this.coordArray22[i3] - this.coordArray22[obj6];
            double d6 = d4 * this.coordArray22[i2] - d5 * this.coordArray21[i2];
            double d7 = d5 * this.coordArray20[i2] - d3 * this.coordArray22[i2];
            double d8 = d3 * this.coordArray21[i2] - d4 * this.coordArray20[i2];
            double d9 = Math.sqrt(d6 * d6 + d7 * d7 + d8 * d8);
            if (d9 > 1.0E-9) {
                obj8 = d6 / d9;
                d = d7 / d9;
                d2 = d8 / d9;
            }

            this.ratioArray158[i2 * 3] = (float)obj8;
            this.ratioArray158[i2 * 3 + 1] = (float)d;
            this.ratioArray158[i2 * 3 + 2] = (float)d2;
        }

        this.count1204 = obj7;
        return obj3;
    }

    private int computeIndex160(double[] doubles, double[] doubles2, double[] doubles3, float[] floats, double[] doubles4, int i) {
        int obj = (i - 1) * 10 + 1;
        if (this.coordArray20.length < obj) {
            this.coordArray20 = Arrays.copyOf(this.coordArray20, obj);
            this.coordArray21 = Arrays.copyOf(this.coordArray21, obj);
            this.coordArray22 = Arrays.copyOf(this.coordArray22, obj);
            this.coordArray23 = Arrays.copyOf(this.coordArray23, obj);
            this.ratioArray156 = Arrays.copyOf(this.ratioArray156, obj);
            this.ratioArray157 = Arrays.copyOf(this.ratioArray157, obj);
            this.ratioArray158 = Arrays.copyOf(this.ratioArray158, obj * 3);
        }

        int obj2 = 0;

        for (int i2 = 0; i2 < i - 1; i2++) {
            int obj3 = i2 - 1;
            int i3 = i2 + 1;
            int i4 = i2 + 2;
            double d = obj3 >= 0 ? doubles[obj3] : 2.0 * doubles[i2] - doubles[i3];
            double d2 = obj3 >= 0 ? doubles2[obj3] : 2.0 * doubles2[i2] - doubles2[i3];
            double d3 = obj3 >= 0 ? doubles3[obj3] : 2.0 * doubles3[i2] - doubles3[i3];
            double d4 = i4 < i ? doubles[i4] : 2.0 * doubles[i3] - doubles[i2];
            double d5 = i4 < i ? doubles2[i4] : 2.0 * doubles2[i3] - doubles2[i2];
            double d6 = i4 < i ? doubles3[i4] : 2.0 * doubles3[i3] - doubles3[i2];
            double d7 = knot(0.0, d, d2, d3, doubles[i2], doubles2[i2], doubles3[i2]);
            double d8 = knot(d7, doubles[i2], doubles2[i2], doubles3[i2], doubles[i3], doubles2[i3], doubles3[i3]);
            double d9 = knot(d8, doubles[i3], doubles2[i3], doubles3[i3], d4, d5, d6);
            double d10 = Math.sqrt(compute239(doubles[i2], doubles2[i2], doubles3[i2], doubles[i3], doubles2[i3], doubles3[i3]));
            int i5 = Math.max(1, Math.min(10, (int)Math.ceil(d10 / 0.08)));

            for (int i6 = i2 == 0 ? 0 : 1; i6 <= i5; i6++) {
                float obj4 = (float)i6 / i5;
                double d11 = d7 + (d8 - d7) * obj4;
                this.coordArray20[obj2] = compute238(d, doubles[i2], doubles[i3], d4, d7, d8, d9, d11);
                this.coordArray21[obj2] = compute238(d2, doubles2[i2], doubles2[i3], d5, d7, d8, d9, d11);
                this.coordArray22[obj2] = compute238(d3, doubles3[i2], doubles3[i3], d6, d7, d8, d9, d11);
                this.coordArray23[obj2] = Mth.lerp(obj4, doubles4[i2], doubles4[i3]);
                this.ratioArray156[obj2++] = Mth.lerp(obj4, floats[i2], floats[i3]);
            }
        }

        return obj2;
    }

    private static double knot(double d, double d2, double d3, double d4, double d5, double d6, double d7) {
        return d + Math.max(Math.pow(compute239(d2, d3, d4, d5, d6, d7), 0.25), 1.0E-4);
    }

    private static double compute238(double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8) {
        double obj = ((d5 - d8) * d + d8 * d2) / d5;
        double d9 = ((d6 - d8) * d2 + (d8 - d5) * d3) / (d6 - d5);
        double d10 = ((d7 - d8) * d3 + (d8 - d6) * d4) / (d7 - d6);
        double d11 = ((d6 - d8) * obj + d8 * d9) / d6;
        double d12 = ((d7 - d8) * d9 + (d8 - d5) * d10) / (d7 - d5);
        return ((d6 - d8) * d11 + (d8 - d5) * d12) / (d6 - d5);
    }

    private void process358(long l) {
        while (this.arrayDeque18.size() > 1) {
            TrailsModule.Point obj = (TrailsModule.Point)this.arrayDeque18.pollFirst();
            if (this.stamp485 - ((TrailsModule.Point)this.arrayDeque18.peekFirst()).time() < l) {
                this.arrayDeque18.addFirst(obj);
                break;
            }
        }

        if (!this.enabled481 && this.arrayDeque18.size() == 1 && this.stamp485 - ((TrailsModule.Point)this.arrayDeque18.peekFirst()).time() >= l) {
            this.arrayDeque18.clear();
        }
    }

    private boolean check329(Minecraft mc) {
        if (mc.player != this.player13 || mc.level != this.level9) {
            this.arrayDeque18.clear();
            this.arrayDeque19.clear();
            this.player13 = mc.player;
            this.level9 = mc.level;
        }

        return this.player13 != null && this.level9 != null;
    }

    private float view(int i) {
        return (float)Math.sqrt(this.coordArray20[i] * this.coordArray20[i] + this.coordArray21[i] * this.coordArray21[i] + this.coordArray22[i] * this.coordArray22[i]);
    }

    private boolean check328() {
        return "Rainbow".equals(this.choiceSetting25.getValue());
    }

    private long computeKey25() {
        return this.sliderSetting82.getValue().intValue() * 100000000L;
    }

    private long computeKey24() {
        return this.computeKey25() * 7L / 10L;
    }

    private static float smooth(float f) {
        float obj = Mth.clamp(f, 0.0F, 1.0F);
        return obj * obj * (3.0F - 2.0F * obj);
    }

    private static double compute239(double d, double d2, double d3, double d4, double d5, double d6) {
        double obj = d4 - d;
        double d7 = d5 - d2;
        double d8 = d6 - d3;
        return obj * obj + d7 * d7 + d8 * d8;
    }

    private static void lmb_capturePose_0(ArrayList list, ArrayList list2, Pose pose2, String str, int i, Cube cube) {
        if (str.isEmpty()) {
            for (Polygon polygon : cube.polygons) {
                Vertex[] obj = polygon.vertices();
                if (obj.length == 4) {
                    for (int i2 = 0; i2 < 4; i2++) {
                        Vertex obj2 = obj[i2];
                        Vector3f vector3f = pose2.pose().transformPosition(obj2.worldX(), obj2.worldY(), obj2.worldZ(), new Vector3f());
                        list.add(vector3f.x);
                        list.add(vector3f.y);
                        list.add(vector3f.z);
                        list2.add(i2 != 1 && i2 != 2 ? 0.0F : 1.0F);
                        list2.add(i2 >= 2 ? 1.0F : 0.0F);
                    }
                }
            }
        }
    }

    public static BooleanSupplier makeBooleanSupplier(TrailsModule trailsModule) {
        return () -> trailsModule.isValid40();
    }

    public static BooleanSupplier makeBooleanSupplier2(TrailsModule trailsModule) {
        return () -> trailsModule.isValid40();
    }

    public static Visitor makeVisitor(ArrayList list, ArrayList list2) {
        return (_p0, _p1, _p2, _p3) -> { TrailsModule.writeValue170(list, list2, _p0, _p1, _p2, _p3); };
    }

    public static void writeValue170(ArrayList list, ArrayList list2, Pose pose, String str, int i, Cube cube) {
        lmb_capturePose_0(list, list2, pose, str, i, cube);
    }

    public record Ghost(double x, double y, double z, long time, float[] positions, float[] uvs) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, TrailsModule.Ghost.class, "x;y;z;time;positions;uvs", "1:x\n1:y\n1:z\n1:time\n1:positions\n1:uvs");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, TrailsModule.Ghost.class, "x;y;z;time;positions;uvs", "1:x\n1:y\n1:z\n1:time\n1:positions\n1:uvs");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, TrailsModule.Ghost.class, "x;y;z;time;positions;uvs", "1:x\n1:y\n1:z\n1:time\n1:positions\n1:uvs");
        }
    }

    public record Point(double x, double y, double z, long time, double length, float body) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, TrailsModule.Point.class, "x;y;z;time;length;body", "1:x\n1:y\n1:z\n1:time\n1:length\n1:body");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, TrailsModule.Point.class, "x;y;z;time;length;body", "1:x\n1:y\n1:z\n1:time\n1:length\n1:body");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, TrailsModule.Point.class, "x;y;z;time;length;body", "1:x\n1:y\n1:z\n1:time\n1:length\n1:body");
        }
    }

}
