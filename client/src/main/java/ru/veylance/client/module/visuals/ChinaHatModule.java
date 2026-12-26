package ru.veylance.client.module.visuals;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.combat.AutoCrystallModule;
import ru.veylance.client.util.ChinaHatMeshSubmitter;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.combat.killaura.LookRotation;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModulePreviewAnimator;
import ru.veylance.client.util.ModulePreviewSelection;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.util.TrailMeshBuilder;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class ChinaHatModule extends ClientModule {
    private static final int count1107 = 64;
    private static final float ratio1400 = 0.21F;
    private static final float ratio1401 = 0.46F;
    private static final float ratio1402 = 0.7F;
    private static final float ratio1403 = 0.3F;
    private static final float ratio1404 = 0.018F;
    private static final float ratio1405 = 0.85F;
    private static final Vector3f vector3f17;
    private boolean enabled446;
    private double coord266;
    private double coord267;
    private double coord268;
    private float ratio1406;
    private float ratio1407;
    private float ratio1408;
    private float ratio1409;
    private long stamp420;

    public ChinaHatModule() {
        super("chinahat", "ChinaHat", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.addColorSettings(210, 260);
    }

    public void process284(LevelExtractionContext levelExtractionContext) {
        this.enabled446 = false;
        Minecraft minecraft = Minecraft.getInstance();
        long l = System.nanoTime();
        float f = this.stamp420 == 0L ? 0.016666668F : Math.min(0.05F, (float)(l - this.stamp420) / 1.0E9F);
        this.stamp420 = l;
        this.ratio1409 = this.ratio1409 + ((this.isActive() ? 1 : 0) - this.ratio1409) * (1.0F - (float)Math.exp(-f * 8.0F));
        LocalPlayer player = minecraft.player;
        if (player != null
            && !(this.ratio1409 < 0.004F)
            && ModulePreviewSelection.isThirdPersonOrPreview()
            && !player.isInvisible()
            && !player.isSpectator()
            && !player.isSleeping()
            && !player.isFallFlying()
            && !player.isVisuallySwimming()) {
            float gameTimeDeltaPartialTick = levelExtractionContext.deltaTracker().getGameTimeDeltaPartialTick(true);
            this.ratio1408 = player.getScale();
            this.coord266 = Mth.lerp(gameTimeDeltaPartialTick, player.xOld, player.getX());
            this.coord267 = Mth.lerp(gameTimeDeltaPartialTick, player.yOld, player.getY()) + player.getEyeHeight() - 0.21F * this.ratio1408;
            this.coord268 = Mth.lerp(gameTimeDeltaPartialTick, player.zOld, player.getZ());
            this.ratio1406 = Mth.rotLerp(gameTimeDeltaPartialTick, player.yHeadRotO, player.yHeadRot);
            this.ratio1407 = Mth.lerp(gameTimeDeltaPartialTick, player.xRotO, player.getXRot());
            AutoCrystallModule autoCrystallModule = (AutoCrystallModule)ModuleRegistry.INSTANCE.getByClass(AutoCrystallModule.class);
            AttackAuraModule attackAuraModule = (AttackAuraModule)ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
            if (autoCrystallModule != null && autoCrystallModule.check72(minecraft)) {
                this.ratio1406 = autoCrystallModule.interpolate22(gameTimeDeltaPartialTick);
                this.ratio1407 = autoCrystallModule.interpolate21(gameTimeDeltaPartialTick);
            } else if (attackAuraModule != null && attackAuraModule.check68()) {
                LookRotation obj = attackAuraModule.resolveLookRotation(gameTimeDeltaPartialTick);
                this.ratio1406 = obj.yaw();
                this.ratio1407 = obj.pitch();
            }

            float[] obj2 = ModulePreviewAnimator.INSTANCE.recentHeadLook();
            if (obj2 != null) {
                this.ratio1406 = obj2[0];
                this.ratio1407 = obj2[1];
            }

            this.enabled446 = true;
        }
    }

    public void process285(LevelRenderContext levelRenderContext) {
        if (!ModuleSuspension.isSuspended() && this.enabled446) {
            Vec3 pos = levelRenderContext.levelState().cameraRenderState.pos;
            int i = this.getColors()[0];
            Quaternionf quaternionf = new Quaternionf().rotationYXZ(-this.ratio1406 * (float) (Math.PI / 180.0), this.ratio1407 * (float) (Math.PI / 180.0), 0.0F);
            float f = 0.7F * this.ratio1408;
            float f2 = 0.3F * this.ratio1408;
            float f3 = 0.46F * this.ratio1408;
            double d = this.coord266 - pos.x;
            double d2 = this.coord267 - pos.y;
            double d3 = this.coord268 - pos.z;
            Vector3f vector3f3 = new Vector3f(0.0F, f3 + f2, 0.0F).rotate(quaternionf);
            float[] floats = new float[195];
            int[] ints = new int[65];
            Vector3f vector3f = new Vector3f();
            Vector3f vector3f2 = new Vector3f();

            for (int i2 = 0; i2 <= 64; i2++) {
                float obj = i2 * (float) (Math.PI * 2) / 64.0F;
                float f4 = Mth.cos(obj);
                float f5 = Mth.sin(obj);
                vector3f.set(f4 * f, f3, f5 * f).rotate(quaternionf);
                floats[i2 * 3] = (float)(d + vector3f.x);
                floats[i2 * 3 + 1] = (float)(d2 + vector3f.y);
                floats[i2 * 3 + 2] = (float)(d3 + vector3f.z);
                vector3f2.set(f4 * f2, f, f5 * f2).normalize().rotate(quaternionf);
                float f6 = 0.5F + 0.5F * Math.max(0.0F, vector3f2.dot(vector3f17));
                ints[i2] = RenderColors.withOpacity(0.85F * this.ratio1409, RenderColors.mix(0, i, f6));
            }

            int obj2 = 512;
            float[] floats2 = new float[obj2 * 3];
            float[] floats3 = new float[obj2 * 2];
            int[] ints2 = new int[obj2];
            int i3 = 0;
            float f7 = (float)(d + vector3f3.x);
            float f8 = (float)(d2 + vector3f3.y);
            float f9 = (float)(d3 + vector3f3.z);

            for (int i4 = 0; i4 < 64; i4++) {
                i3 = computeIndex148(floats2, floats3, ints2, i3, f7, f8, f9, 0.0F, ints[i4]);
                i3 = computeIndex148(floats2, floats3, ints2, i3, f7, f8, f9, 0.0F, ints[i4 + 1]);
                i3 = computeIndex148(floats2, floats3, ints2, i3, floats[i4 * 3 + 3], floats[i4 * 3 + 4], floats[i4 * 3 + 5], 1.0F, ints[i4 + 1]);
                i3 = computeIndex148(floats2, floats3, ints2, i3, floats[i4 * 3], floats[i4 * 3 + 1], floats[i4 * 3 + 2], 1.0F, ints[i4]);
            }

            int obj3 = RenderColors.withOpacity(this.ratio1409, RenderColors.mix(i, 16777215, 0.35F));
            i3 = TrailMeshBuilder.loop(floats2, floats3, ints2, i3, floats, 64, 0.018F * this.ratio1408, obj3);
            ChinaHatMeshSubmitter.submit(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), floats2, floats3, ints2, 256, i3);
        }
    }

    private static int computeIndex148(float[] floats, float[] floats2, int[] ints, int i, float f, float f2, float f3, float f4, int i2) {
        floats[i * 3] = f;
        floats[i * 3 + 1] = f2;
        floats[i * 3 + 2] = f3;
        floats2[i * 2] = 0.0F;
        floats2[i * 2 + 1] = f4;
        ints[i] = i2;
        return i + 1;
    }

    static {
        Vector3f obj = new Vector3f(0.35F, 1.0F, 0.25F).normalize();
        vector3f17 = obj;
    }
}
