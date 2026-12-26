package ru.veylance.client.cosmetic;
import ru.veylance.client.util.ModuleSuspension;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class PetFollowerRenderer {
    public static final PetFollowerRenderer INSTANCE;
    private static final float[][] ratioArray52;
    private static final float ratio726 = 14.0F;
    private static final float ratio727 = 3.0F;
    private static final float ratio728 = 1.2F;
    private static final float ratio729 = 2.7F;
    private static final float ratio730 = 2.2F;
    private static final float ratio731 = 1.5F;
    private static final float ratio732 = 5.0F;
    private static final float ratio733 = 1.2F;
    private static final float ratio734 = 3.0F;
    private static final float ratio735 = 2.4F;
    public static final float ratio736 = 1.15F;
    public static final float ratio737 = 1.25F;
    private final Map followers = new HashMap();
    private ClientLevel level;
    private long lastFrameNanos;

    private PetFollowerRenderer() {
    }

    public void extract(LevelExtractionContext context) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        LocalPlayer player = minecraft.player;
        if (level != this.level || player == null || ModuleSuspension.isSuspended()) {
            this.followers.clear();
            this.level = level;
            this.lastFrameNanos = 0L;
        }

        if (level != null && player != null && !ModuleSuspension.isSuspended()) {
            long lastFrameNanos = System.nanoTime();
            float f = minecraft.isPaused()
                ? 0.0F
                : (this.lastFrameNanos == 0L ? 0.016666668F : Math.min(0.05F, (float)(lastFrameNanos - this.lastFrameNanos) / 1.0E9F));
            this.lastFrameNanos = lastFrameNanos;
            float gameTimeDeltaPartialTick = context.deltaTracker().getGameTimeDeltaPartialTick(true);
            Iterator it = this.followers.values().iterator();

            while (it.hasNext()) {
                PetFollowerRenderer.Follower.writeValue634((PetFollowerRenderer.Follower)it.next(), false);
            }

            for (Player player2 : level.players()) {
                if (player2.isAlive() && !player2.isInvisible() && !player2.isSpectator() && !(player2.distanceToSqr(player) > 4096.0)) {
                    CosmeticManager.Item obj = RemoteCosmeticResolver.wornCosmetic(player2, CosmeticManager.Slot.PET);
                    CosmeticModel cosmeticModel = obj == null ? null : CosmeticCatalog.model(obj.id());
                    if (cosmeticModel != null) {
                        ((PetFollowerRenderer.Follower)this.followers.computeIfAbsent(player2, PetFollowerRenderer.FunctionHandler7.INSTANCE)).extract(level, player2, obj, cosmeticModel, f, gameTimeDeltaPartialTick);
                    }
                }
            }

            this.followers.values().removeIf(PetFollowerRenderer.PredicateHandler10.INSTANCE);
        }
    }

    public void submit(LevelRenderContext context) {
        if (!ModuleSuspension.isSuspended()) {
            Iterator obj = this.followers.values().iterator();

            while (obj.hasNext()) {
                ((PetFollowerRenderer.Follower)obj.next()).submit(context);
            }
        }
    }

    private static Vec3 resolveVec3(ClientLevel level2, double d, double d2, double d3, float f, float f2, float f3) {
        float obj = f * (float) (Math.PI / 180.0);
        float f4 = Mth.sin(obj);
        float f5 = Mth.cos(obj);
        Vec3 vec = null;

        for (float[] floats : ratioArray52) {
            float obj2 = floats[0] * f2;
            float f6 = floats[1] * f2;
            vec = new Vec3(d + f5 * obj2 + f4 * f6, 0.0, d3 + f4 * obj2 - f5 * f6);
            if (free(level2, vec.x, vec.z, d2, f3)) {
                break;
            }
        }

        return vec;
    }

    private static boolean free(ClientLevel level2, double d, double d2, double d3, float f) {
        BlockPos obj = BlockPos.containing(d, d3 + f, d2);
        return level2.getBlockState(obj).getCollisionShape(level2, obj).isEmpty();
    }

    private static boolean clear(ClientLevel level2, double d, double d2, double d3, double d4, double d5, float f) {
        int obj = Math.max(1, (int)Math.ceil(Math.hypot(d3 - d, d4 - d2) / 0.4));

        for (int i = 1; i <= obj; i++) {
            double obj2 = (double)i / obj;
            if (!free(level2, Mth.lerp(obj2, d, d3), Mth.lerp(obj2, d2, d4), d5, f)) {
                return false;
            }
        }

        return true;
    }

    public static double compute78(ClientLevel level2, double d, double d2, double d3) {
        int obj = Mth.floor(d);
        int i = Mth.floor(d3);
        int i2 = Mth.floor(d2 + 1.25);
        MutableBlockPos mutableBlockPos = new MutableBlockPos(obj, i2 + 1, i);
        boolean empty = level2.getBlockState(mutableBlockPos).getCollisionShape(level2, mutableBlockPos).isEmpty();

        for (int i3 = i2; i3 >= i2 - 7; i3--) {
            mutableBlockPos.set(obj, i3, i);
            VoxelShape collisionShape = level2.getBlockState(mutableBlockPos).getCollisionShape(level2, mutableBlockPos);
            if (collisionShape.isEmpty()) {
                empty = true;
            } else {
                double obj2 = i3 + collisionShape.max(Axis.Y);
                if (empty && obj2 <= d2 + 1.25) {
                    return obj2;
                }

                empty = false;
            }
        }

        return Double.NaN;
    }

    private static double interpolate13(double d, double d2, double d3, double d4, double d5, double d6) {
        double obj = d5 - d3;
        double d7 = d6 - d4;
        double d8 = obj * obj + d7 * d7;
        double d9 = d8 < 1.0E-9 ? 0.0 : Mth.clamp(((d - d3) * obj + (d2 - d4) * d7) / d8, 0.0, 1.0);
        return Math.hypot(d3 + obj * d9 - d, d4 + d7 * d9 - d2);
    }

    private static double compute79(double d) {
        return d * d;
    }

    private static boolean lmb_extract_1(PetFollowerRenderer.Follower follower) {
        return !PetFollowerRenderer.Follower.readValue1012(follower);
    }

    private static PetFollowerRenderer.Follower lmb_extract_0(Player player) {
        return new PetFollowerRenderer.Follower();
    }

    public static double readValue991(double d) {
        return compute79(d);
    }

    public static Vec3 readValue992(ClientLevel level2, double d, double d2, double d3, float f, float f2, float f3) {
        return resolveVec3(level2, d, d2, d3, f, f2, f3);
    }

    public static boolean readValue993(ClientLevel level2, double d, double d2, double d3, float f) {
        return free(level2, d, d2, d3, f);
    }

    public static double readValue994(double d, double d2, double d3, double d4, double d5, double d6) {
        return interpolate13(d, d2, d3, d4, d5, d6);
    }

    public static boolean readValue995(ClientLevel level2, double d, double d2, double d3, double d4, double d5, float f) {
        return clear(level2, d, d2, d3, d4, d5, f);
    }

    public static PetFollowerRenderer.Follower readValue894(Player player) {
        return lmb_extract_0(player);
    }

    public static boolean readValue895(PetFollowerRenderer.Follower follower) {
        return lmb_extract_1(follower);
    }

    static {
        PetFollowerRenderer instance = new PetFollowerRenderer();
        INSTANCE = instance;
        float[][] floats = new float[4][];
        float[] floats2 = new float[]{0.95F, 0.35F};
        ((Object[])floats)[0] = floats2;
        float[] floats3 = new float[2];
        float f = -0.95F;
        floats3[0] = f;
        floats3[1] = 0.35F;
        ((Object[])floats)[1] = floats3;
        float[] floats4 = new float[]{0.0F, 1.0F};
        ((Object[])floats)[2] = floats4;
        float[] floats5 = new float[]{0.0F, 0.0F};
        ((Object[])floats)[3] = floats5;
        ratioArray52 = floats;
    }

    public static final class Follower {
        private final CosmeticPoseInputs cosmeticPoseInputs2 = new CosmeticPoseInputs();
        private final float[] ratioArray51 = new float[24];
        private String label288;
        private boolean enabled118;
        private boolean enabled119;
        private boolean enabled120;
        private boolean enabled121;
        private boolean enabled122;
        private double coord8;
        private double coord9;
        private double coord10;
        private double coord11;
        private double coord12;
        private float ratio720;
        private float ratio721;
        private float ratio722;
        private float ratio723;
        private float ratio724;
        private CosmeticModel cosmeticModel1;
        private float ratio725;
        private int count320;

        public void extract(ClientLevel level2, Player player, CosmeticManager.Item item, CosmeticModel cosmeticModel, float f, float f2) {
            double obj = Mth.lerp(f2, player.xo, player.getX());
            double d = Mth.lerp(f2, player.yo, player.getY());
            double d2 = Mth.lerp(f2, player.zo, player.getZ());
            float viewYRot = player.getViewYRot(f2);
            float scale = player.getScale();
            float f3 = 1.15F * scale;
            if (!this.enabled118
                || !item.id().equals(this.label288)
                || PetFollowerRenderer.readValue991(obj - this.coord8)
                        + PetFollowerRenderer.readValue991(d - this.coord9)
                        + PetFollowerRenderer.readValue991(d2 - this.coord10)
                    > 196.0) {
                Vec3 obj2 = PetFollowerRenderer.readValue992(level2, obj, d, d2, viewYRot, scale, f3);
                this.coord8 = obj2.x;
                this.coord9 = d;
                this.coord10 = obj2.z;
                this.ratio720 = viewYRot;
                this.ratio721 = 0.0F;
                Arrays.fill(this.ratioArray51, 0.0F);
                this.label288 = item.id();
                this.enabled118 = true;
                this.enabled120 = this.enabled121 = this.enabled122 = false;
                this.ratio722 = 1.2F;
            }

            double obj8 = obj - this.coord8;
            double d3 = d2 - this.coord10;
            double d4 = Math.hypot(obj8, d3);
            if (d4 > 3.0F * scale) {
                this.enabled120 = true;
            } else if (this.enabled120 && d4 <= 2.2F * scale) {
                this.enabled120 = false;
                this.process113(0.4F);
            }

            if (this.enabled120) {
                this.enabled121 = false;
            } else if (this.enabled121) {
                if (Math.hypot(this.coord11 - obj, this.coord12 - d2) > 3.0F * scale || (this.ratio723 += f) > 5.0F) {
                    this.process113(1.2F);
                }
            } else if (((this.ratio722 -= f) <= 0.0F || d4 < 0.8 * scale && this.ratio722 > 0.5F) && !(this.enabled121 = this.check44(level2, obj, d, d2, scale, f3))) {
                this.ratio722 = 0.5F;
            }

            double obj3 = this.coord8;
            double d5 = this.coord10;
            if (this.enabled120) {
                double obj4 = 1.9800000429153444 * scale;
                double d6 = obj - obj8 / d4 * obj4;
                double d7 = d2 - d3 / d4 * obj4;
                if (PetFollowerRenderer.readValue993(level2, d6, d7, d, f3)) {
                    obj3 = d6;
                    d5 = d7;
                } else {
                    Vec3 obj5 = PetFollowerRenderer.readValue992(level2, obj, d, d2, viewYRot, scale, f3);
                    obj3 = obj5.x;
                    d5 = obj5.z;
                }
            } else if (this.enabled121) {
                obj3 = this.coord11;
                d5 = this.coord12;
            }

            double obj9 = obj3 - this.coord8;
            double d8 = d5 - this.coord10;
            double d9 = Math.hypot(obj9, d8);
            float f7 = this.enabled120 ? (float)Mth.clamp(d9 * 8.0, 0.0, 14.0) : (this.enabled121 ? 1.5F * scale * Mth.clamp((float)d9 / 0.6F, 0.35F, 1.0F) : 0.0F);
            this.ratio721 = this.ratio721 + (f7 - this.ratio721) * (1.0F - (float)Math.exp(-f * (f7 > this.ratio721 ? 6 : 10)));
            if (this.ratio721 < 0.02F) {
                this.ratio721 = 0.0F;
            }

            double obj6 = Math.min(d9, this.ratio721 * f);
            if (d9 > 1.0E-4 && obj6 > 0.0) {
                this.coord8 += obj9 / d9 * obj6;
                this.coord10 += d8 / d9 * obj6;
            }

            if (this.enabled121 && d9 - obj6 < 0.06) {
                this.process113(1.2F);
            }

            float obj7 = f > 0.0F ? (float)(obj6 / f) : 0.0F;
            float f4;
            float f5;
            if (obj7 > 0.3F && d9 > 0.001) {
                f4 = (float)Math.toDegrees(Math.atan2(-obj9, d8));
                f5 = 10.0F;
                this.enabled122 = false;
                this.ratio724 = 0.0F;
            } else {
                this.ratio724 += f;
                f4 = d4 > 0.3 ? (float)Math.toDegrees(Math.atan2(-obj8, d3)) : this.ratio720;
                float f6 = Math.abs(Mth.wrapDegrees(f4 - this.ratio720));
                if (f6 > 45.0F) {
                    this.enabled122 = true;
                } else if (f6 < 4.0F) {
                    this.enabled122 = false;
                }

                f5 = this.enabled122 && this.ratio724 > 0.6F ? 3.5F : 0.0F;
            }

            this.ratio720 = Mth.wrapDegrees(this.ratio720 + Mth.wrapDegrees(f4 - this.ratio720) * (1.0F - (float)Math.exp(-f * f5)));
            this.coord9 = this.coord9 + (d - this.coord9) * (1.0F - (float)Math.exp(-f * 6.0F));
            this.cosmeticPoseInputs2.timeSeconds += f;
            this.cosmeticPoseInputs2.deltaSeconds = f;
            this.cosmeticPoseInputs2.walkAnimationSpeed = Math.min(1.0F, this.ratio721 / 2.4F);
            this.cosmeticModel1 = cosmeticModel;
            this.ratio725 = 1.25F * scale;
            this.count320 = LightCoordsUtil.getLightCoords(level2, BlockPos.containing(this.coord8, this.coord9 + f3, this.coord10));
            this.enabled119 = true;
        }

        public void submit(LevelRenderContext levelRenderContext) {
            Vec3 pos = levelRenderContext.levelState().cameraRenderState.pos;
            PoseStack poseStack2 = levelRenderContext.poseStack();
            poseStack2.pushPose();
            poseStack2.translate(this.coord8 - pos.x, this.coord9 + 1.15F * this.ratio725 / 1.25F - pos.y, this.coord10 - pos.z);
            poseStack2.rotateDegrees(com.mojang.math.Axis.YP, -this.ratio720);
            poseStack2.scale(this.ratio725, this.ratio725, this.ratio725);
            this.cosmeticModel1.submit(poseStack2, levelRenderContext.submitNodeCollector(), this.count320, 0, this.cosmeticPoseInputs2, this.ratioArray51, PetFollowerRenderer.Follower.SpaceHandler.INSTANCE, false);
            poseStack2.popPose();
        }

        private void process113(float f) {
            this.enabled121 = false;
            this.ratio722 = f + 3.0F * ThreadLocalRandom.current().nextFloat();
        }

        private boolean check44(ClientLevel level2, double d, double d2, double d3, float f, float f2) {
            ThreadLocalRandom obj = ThreadLocalRandom.current();
            double d4 = Math.min(0.8 * f, Math.hypot(d - this.coord8, d3 - this.coord10) - 0.001);

            for (int i = 0; i < 8; i++) {
                double obj2 = obj.nextDouble() * (float) (Math.PI * 2);
                double d5 = Mth.lerp(obj.nextDouble(), 1.2F, 2.7F) * f;
                double d6 = d + Math.cos(obj2) * d5;
                double d7 = d3 + Math.sin(obj2) * d5;
                if (!(Math.hypot(d6 - this.coord8, d7 - this.coord10) < 0.7 * f)
                    && !(PetFollowerRenderer.readValue994(d, d3, this.coord8, this.coord10, d6, d7) < d4)
                    && PetFollowerRenderer.readValue995(level2, this.coord8, this.coord10, d6, d7, d2, f2)) {
                    this.coord11 = d6;
                    this.coord12 = d7;
                    this.ratio723 = 0.0F;
                    return true;
                }
            }

            return false;
        }

        private static boolean lmb_submit_0(PoseStack poseStack, CosmeticModel.Anchor anchor) {
            return true;
        }

        public static void writeValue634(PetFollowerRenderer.Follower follower, boolean flag) {
            follower.enabled119 = flag;
        }

        public static boolean readValue1012(PetFollowerRenderer.Follower follower) {
            return follower.enabled119;
        }

        public static boolean readValue557(PoseStack poseStack, CosmeticModel.Anchor anchor) {
            return lmb_submit_0(poseStack, anchor);
        }

        public static final class SpaceHandler implements CosmeticModel.Space {
            public static final PetFollowerRenderer.Follower.SpaceHandler INSTANCE = new PetFollowerRenderer.Follower.SpaceHandler();

            @Override
            public boolean applyAnchor(PoseStack poseStack, CosmeticModel.Anchor anchor) {
                return PetFollowerRenderer.Follower.readValue557(poseStack, anchor);
            }
        }
    }

    public static final class FunctionHandler7 implements Function {
        public static final PetFollowerRenderer.FunctionHandler7 INSTANCE = new PetFollowerRenderer.FunctionHandler7();

        @Override
        public Object apply(Object obj) {
            return PetFollowerRenderer.readValue894((Player)obj);
        }
    }

    public static final class PredicateHandler10 implements Predicate {
        public static final PetFollowerRenderer.PredicateHandler10 INSTANCE = new PetFollowerRenderer.PredicateHandler10();

        @Override
        public boolean test(Object obj) {
            return PetFollowerRenderer.readValue895((PetFollowerRenderer.Follower)obj);
        }
    }
}
