package ru.veylance.client.util;
import ru.veylance.client.cosmetic.CosmeticManager;
import ru.veylance.client.cosmetic.CosmeticMesh;
import ru.veylance.client.gui.KeybindNames;
import ru.veylance.client.api.VeylanceApiClient;
import ru.veylance.client.cosmetic.RemoteCosmeticResolver;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class BikeRideController {
    public static final BikeRideController INSTANCE;
    private static final int count355 = 6;
    private static final double coord13 = 6.0;
    private static final double coord14 = 0.30250000000000005;
    private static final float ratio779 = 0.9375F;
    private static final float ratio780 = 0.5859375F;
    private static final float ratio781 = 9.0F;
    private static final float ratio782 = 9.81F;
    private static final float ratio783 = 0.85F;
    private static final float ratio784 = 0.3F;
    private static final float ratio785 = 0.52F;
    private static final float ratio786 = 0.95F;
    private static final float ratio787 = -78.0F;
    private static final float ratio788 = 7.5F;
    private static final float ratio789 = 0.12304687F;
    private static final float ratio790 = 0.026367188F;
    private static int count356;
    private Object state182;
    private VehicleModelFactory.Type type4;
    private boolean enabled123;
    private double coord15;
    private double coord16;
    private double coord17;
    private float ratio791;
    private float ratio792;
    private boolean enabled124;
    private double coord18;
    private double coord19;
    private double coord20;
    private double coord21;
    private double coord22;
    private double coord23;
    private boolean enabled125;
    private boolean enabled126;
    private float ratio793;
    private float ratio794;
    private float ratio795;
    private float ratio796;
    private float ratio797;
    private float ratio798;
    private float ratio799;
    private float ratio800;
    private float ratio801;
    private float ratio802;
    private float ratio803;
    private float ratio804;
    private float ratio805;
    private float ratio806;
    private float ratio807;
    private float ratio808;
    private float ratio809;
    private float ratio810;
    private float ratio811;
    private boolean enabled127 = true;
    private boolean enabled128;
    private float ratio812;
    private float ratio813;
    private float ratio814;
    private boolean enabled129;
    private boolean enabled130;
    private boolean enabled131;
    private boolean enabled132;
    private boolean enabled133;
    private BikeMotionPath motionPath;
    private final BikeMotionPath.Pose pathPose = new BikeMotionPath.Pose();
    private final BikeSteeringState steeringState = new BikeSteeringState();
    private float pathDistance;
    private float ratio815;
    private float ratio816;
    private float ratio817;
    private float ratio818;
    private float ratio819;
    private double coord24;
    private double coord25;
    private float ratio820 = 1.0F;
    private boolean enabled134 = true;
    private float ratio821;
    private float ratio822;
    private float ratio823;
    private float ratio824;
    private float ratio825;
    private float ratio826;
    private double coord26;
    private double coord27;
    private float ratio827;
    private float ratio828;
    private float ratio829;
    private float ratio830;
    private float ratio831;
    private float ratio832;
    private float ratio833;
    private float ratio834;
    private float ratio835;
    private float ratio836;
    private int count357;
    private boolean enabled135;
    private long stamp121;
    private float ratio837;
    private boolean enabled136;
    private boolean enabled137;
    private double coord28;
    private double coord29;
    private double coord30;
    private float ratio838;
    private boolean enabled138;
    private VehicleModelFactory.Rig rig1;
    private int count358;
    private float ratio839 = 1.0F;
    private final RemoteVehicleTracker remoteVehicleTracker1 = new RemoteVehicleTracker();
    private volatile BikeRideController.LocalSnapshot localSnapshot;
    private volatile boolean enabled139;

    private BikeRideController() {
    }

    public static void process118() {
        count356++;
    }

    public static void process120() {
        if (count356 > 0) {
            count356--;
        }
    }

    public static boolean check48() {
        return count356 > 0;
    }

    public VehicleState resolveVehicleState2() {
        BikeRideController.LocalSnapshot localSnapshot = this.localSnapshot;
        return localSnapshot != null && System.nanoTime() - localSnapshot.capturedAt() < 2000000000L ? localSnapshot.pose() : null;
    }

    public boolean check47() {
        VehicleState obj = this.resolveVehicleState2();
        return this.enabled139 || obj != null && (obj.seated() || obj.engine());
    }

    public static void update5(Minecraft mc, int i, int i2) {
        INSTANCE.onKey(mc, i, i2);
    }

    private void onKey(Minecraft mc, int i, int i2) {
        if (ModuleSuspension.isSuspended() || mc.player == null || mc.level == null) {
            this.enabled128 = false;
        } else if (i == 6) {
            this.enabled128 = i2 != 0 && mc.gui.screen() == null;
            if (i2 == 1 && mc.gui.screen() == null && this.enabled124 && this.type4 != null && !this.type4.motorcycle) {
                this.ratio836 = 0.22F;
            }
        } else if (mc.gui.screen() == null && mc.gui.overlay() == null && !mc.isPaused()) {
            VehicleModelFactory.Type obj = resolveType();
            if (obj != null) {
                if ((i == 225 || i == 44) && i2 == 1 && this.enabled124 && !obj.motorcycle) {
                    this.reset20();
                } else {
                    int obj2 = CosmeticManager.INSTANCE.computeIndex62();
                    if (i2 == 1 && obj2 >= 0 && i == obj2) {
                        this.update6(mc.player, mc.level, obj);
                    } else if (i2 == 1 && i == KeybindNames.encodeMouseButton(3) && !this.enabled124 && !this.enabled130 && this.enabled123 && this.check52(mc.player, obj)) {
                        if (obj.motorcycle) {
                            this.update4(mc.player, mc.level, obj);
                        } else {
                            this.update8(mc.player, obj);
                        }
                    }
                }
            }
        }
    }

    private void update6(LocalPlayer player, ClientLevel level, VehicleModelFactory.Type type) {
        if (this.enabled124) {
            this.reset20();
        } else if (type.motorcycle) {
            if (this.enabled130) {
                this.update10(player, level, player.getYRot());
                this.update8(player, type);
            } else if (!this.enabled123) {
                this.update14(player, level, type, false);
            } else {
                this.update4(player, level, type);
            }
        } else if (!this.enabled123) {
            this.update12(player, level, type);
            this.update8(player, type);
        } else if (compute91(player.getX() - this.coord15) + compute91(player.getY() - this.coord16) + compute91(player.getZ() - this.coord17) <= 90.25) {
            this.update8(player, type);
        } else {
            this.update12(player, level, type);
        }
    }

    private void update4(LocalPlayer player, ClientLevel level, VehicleModelFactory.Type type) {
        double obj = Math.hypot(player.getX() - this.coord15, player.getZ() - this.coord17);
        if (obj <= 0.95F && Math.abs(player.getY() - this.coord16) < 1.2) {
            this.update8(player, type);
        } else {
            this.update14(player, level, type, obj <= 18.0 && Math.abs(player.getY() - this.coord16) < 6.0);
        }
    }

    private void update14(LocalPlayer player, ClientLevel level, VehicleModelFactory.Type type, boolean flag) {
        this.enabled129 = false;
        this.enabled130 = true;
        this.enabled124 = false;
        this.enabled133 = false;
        this.enabled132 = false;
        this.enabled131 = false;
        this.motionPath = null;
        this.ratio824 = 0.0F;
        this.ratio821 = this.ratio822 = this.ratio823 = 0.0F;
        this.ratio815 = 0.0F;
        this.ratio817 = 0.0F;
        this.ratio818 = 0.0F;
        this.ratio820 = 1.0F;
        this.enabled134 = true;
        this.ratio798 = this.ratio799 = 0.0F;
        this.coord24 = player.getX();
        this.coord25 = player.getZ();
        float yRot = player.getYRot();
        if (flag && this.enabled123) {
            this.enabled131 = true;
            this.ratio816 = 0.0F;
        } else {
            this.ratio792 = 0.0F;
            this.ratio797 = this.ratio796 = 0.0F;
            this.ratio800 = this.ratio801 = this.ratio802 = this.ratio803 = 0.0F;
            this.ratio811 = -78.0F;
            BikeMotionPath bikeMotionPath = resolveBikeMotionPath(level, player, yRot);
            if (bikeMotionPath == null) {
                this.update10(player, level, yRot);
                this.ratio811 = 0.0F;
                this.ratio797 = 7.5F;
                this.enabled132 = true;
            } else {
                this.motionPath = bikeMotionPath;
                this.pathDistance = 0.0F;
                this.motionPath.at(0.0F, this.pathPose);
                this.coord15 = this.pathPose.x;
                this.coord17 = this.pathPose.z;
                this.coord16 = compute84(level, this.coord15, player.getY(), this.coord17);
                this.ratio791 = this.pathPose.yaw;
                this.ratio816 = this.pathPose.speed;
            }
        }

        this.ratio807 = this.ratio816;
        this.enabled125 = this.enabled126 = false;
        this.ratio819 = 0.0F;
        this.enabled123 = true;
    }

    private static BikeMotionPath resolveBikeMotionPath(ClientLevel level, LocalPlayer player, float f) {
        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();
        BikeMotionPath bikeMotionPath = BikeMotionPath.hairpin(x, z, f, -1, 0.52F, 1.5F, 7.0F, 1.6F, 9.5F, 10.5F, 6.5F, 5.5F, 7.5F);
        if (invoke4(level, bikeMotionPath, y)) {
            return bikeMotionPath;
        }

        BikeMotionPath obj = BikeMotionPath.rollUp(x, z, f, -1, 0.52F, 3.2F, 4.5F, 5.0F, 5.5F, 6.5F);
        return invoke4(level, obj, y) ? obj : null;
    }

    private static boolean invoke4(ClientLevel level, BikeMotionPath bikeMotionPath, double d) {
        for (int i = 0; i <= 16; i++) {
            double obj = bikeMotionPath.x(i / 16.0F);
            double d2 = bikeMotionPath.z(i / 16.0F);
            double d3 = compute83(level, obj, d, d2);
            if (Double.isNaN(d3) || Math.abs(d3 - d) > 1.1) {
                return false;
            }

            BlockPos obj2 = BlockPos.containing(obj, d3 + 0.6, d2);
            if (!level.getBlockState(obj2).getCollisionShape(level, obj2).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    private void update10(LocalPlayer player, ClientLevel level, float f) {
        this.coord15 = player.getX() + interpolate19(f) * 0.52F;
        this.coord17 = player.getZ() + interpolate20(f) * 0.52F;
        this.coord16 = compute84(level, this.coord15, player.getY(), this.coord17);
        this.ratio791 = f;
        this.enabled123 = true;
    }

    private void update8(LocalPlayer player, VehicleModelFactory.Type type) {
        this.enabled124 = true;
        this.enabled130 = false;
        this.enabled129 = false;
        if (type.motorcycle) {
            this.enabled131 = this.enabled132 = this.enabled133 = false;
            this.motionPath = null;
            double d = this.coord15 - (this.enabled136 ? this.coord28 : player.getX());
            double d2 = this.coord17 - (this.enabled136 ? this.coord30 : player.getZ());
            if (Math.hypot(d, d2) > 1.6) {
                d = interpolate19(this.ratio791) * 0.52F;
                d2 = interpolate20(this.ratio791) * 0.52F;
            }

            this.ratio821 = (float)d;
            this.ratio822 = (float)d2;
            this.ratio823 = 0.0F;
            this.ratio824 = 1.0F;
            this.ratio820 = 0.0F;
            this.enabled134 = false;
            this.ratio809 = this.ratio791;
            this.ratio810 = 0.0F;
            this.enabled125 = this.enabled126 = false;
            this.ratio804 = this.ratio805 = this.ratio806 = this.ratio807 = 0.0F;
            this.ratio798 = this.ratio799 = 0.0F;
            this.ratio792 = Math.max(this.ratio792, 0.6F);
            VehicleEngineAudio.INSTANCE.setSourceGain(1.0F);
        } else {
            this.coord18 = player.getX();
            this.coord19 = player.getZ();
            this.process130(true);
        }
    }

    private void reset20() {
        if (this.enabled124 || this.enabled130) {
            boolean obj = this.enabled124;
            this.enabled124 = false;
            this.enabled130 = false;
            this.enabled129 = false;
            this.enabled131 = this.enabled132 = false;
            this.motionPath = null;
            this.enabled128 = false;
            this.ratio836 = 0.0F;
            if (obj && this.type4 != null && this.type4.motorcycle) {
                this.ratio821 = this.ratio821 + compute81(this.ratio791) * this.ratio823;
                this.ratio822 = this.ratio822 + compute82(this.ratio791) * this.ratio823;
                this.ratio823 = 0.0F;
                this.enabled133 = true;
                this.ratio825 = 0.0F;
                this.coord26 = this.coord15;
                this.coord27 = this.coord17;
                this.ratio826 = this.ratio791;
                this.ratio820 = 1.0F;
                this.enabled134 = true;
                this.enabled125 = false;
            } else {
                VehicleEngineAudio.INSTANCE.stop();
            }
        }
    }

    public void process122(DeltaTracker deltaTracker) {
        this.enabled136 = false;
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        LocalPlayer player = minecraft.player;
        long l = System.nanoTime();
        float f = this.stamp121 == 0L ? 0.016666668F : Math.min(0.05F, (float)(l - this.stamp121) / 1.0E9F);
        this.stamp121 = l;
        float gameTimeDeltaPartialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
        if (minecraft.isPaused()) {
            f = 0.0F;
        }

        this.ratio837 += f;
        this.enabled139 = this.remoteVehicleTracker1.update(minecraft, gameTimeDeltaPartialTick, f, l, !ModuleSuspension.isSuspended());
        if (level != this.state182) {
            this.state182 = level;
            this.reset();
        }

        VehicleModelFactory.Type obj = ModuleSuspension.isSuspended() ? null : resolveType();
        if (obj != null && player != null && level != null && player.isAlive()) {
            if (obj != this.type4) {
                this.reset();
                this.type4 = obj;
                if (obj.motorcycle) {
                    if (minecraft.gui.screen() != null) {
                        this.enabled129 = true;
                    } else {
                        this.update14(player, level, obj, false);
                    }
                } else {
                    this.update12(player, level, obj);
                }
            }

            if (this.enabled129) {
                if (minecraft.gui.screen() != null) {
                    return;
                }

                this.update14(player, level, obj, false);
            }

            if (!this.enabled123) {
                if (obj.motorcycle) {
                    this.update14(player, level, obj, false);
                } else {
                    this.update12(player, level, obj);
                }
            }

            this.coord28 = Mth.lerp(gameTimeDeltaPartialTick, player.xo, player.getX());
            this.coord29 = Mth.lerp(gameTimeDeltaPartialTick, player.yo, player.getY());
            this.coord30 = Mth.lerp(gameTimeDeltaPartialTick, player.zo, player.getZ());
            this.ratio838 = player.getViewYRot(gameTimeDeltaPartialTick);
            this.enabled138 = minecraft.options.getCameraType().isFirstPerson();
            this.ratio839 = player.getScale();
            this.enabled136 = true;
            if (!(f <= 0.0F)) {
                this.ratio792 = Math.min(1.0F, this.ratio792 + f / 0.22F);
                if (obj.motorcycle) {
                    this.update18(player, level, obj, f);
                } else {
                    this.update16(player, level, obj, f);
                }

                this.update11(level, obj, l);
            }
        } else {
            this.reset();
        }
    }

    private void update11(ClientLevel level, VehicleModelFactory.Type type, long l) {
        VehicleEngineAudio.Engine obj = VehicleEngineAudio.INSTANCE.engine();
        VehicleState vehicleState2 = this.resolveVehicleState2();
        float f = type.motorcycle ? (this.enabled124 ? Math.copySign(obj.speed(), this.ratio804) : obj.speed()) : 0.0F;
        VehicleState vehicleState = new VehicleState(
            type,
            level.dimension().identifier().toString().hashCode(),
            0,
            new Vec3(this.coord15 - this.coord28, this.coord16 - this.coord29, this.coord17 - this.coord30),
            this.ratio791,
            type.motorcycle ? this.interpolate14(type) : this.ratio829,
            type.motorcycle ? this.ratio797 : this.ratio831,
            this.ratio796,
            type.motorcycle ? this.ratio800 : this.ratio833,
            type.motorcycle ? this.ratio802 : this.ratio827,
            f,
            obj.throttle(),
            this.ratio820,
            this.count357,
            this.enabled124,
            obj.active(),
            obj.wheelie(),
            type.motorcycle ? obj.airborne() : this.enabled135
        );
        this.localSnapshot = new BikeRideController.LocalSnapshot(vehicleState, l);
        if (vehicleState2 == null || vehicleState2.seated() != this.enabled124 || vehicleState2.engine() != obj.active()) {
            VeylanceApiClient.process111();
        }
    }

    public void process121(LevelExtractionContext levelExtractionContext) {
        this.enabled137 = false;
        ClientLevel level = Minecraft.getInstance().level;
        if (this.enabled136 && this.type4 != null && this.enabled123 && level != null) {
            this.rig1 = VehicleModelFactory.getRig(this.type4);
            this.count358 = LightCoordsUtil.getLightCoords(level, BlockPos.containing(this.coord15, this.coord16 + 0.85, this.coord17));
            this.enabled137 = this.rig1 != null;
        }
    }

    private void update18(LocalPlayer player, ClientLevel level, VehicleModelFactory.Type type, float f) {
        if (!this.enabled124 && this.ratio824 > 0.0F) {
            this.ratio824 = Math.max(0.0F, this.ratio824 - f / 0.3F);
        }

        if (this.enabled130) {
            this.update15(player, level, type, f);
        } else if (this.enabled124) {
            this.update19(player, level, type, f);
        } else {
            this.update17(level, type, f);
        }
    }

    private void update15(LocalPlayer player, ClientLevel level, VehicleModelFactory.Type type, float f) {
        double obj = this.coord28;
        double d = this.coord29;
        double d2 = this.coord30;
        float f2 = this.ratio838;
        this.ratio815 += f;
        float f3 = this.enabled126 ? (float)Math.hypot(obj - this.coord22, d2 - this.coord23) / f : 0.0F;
        this.coord22 = obj;
        this.coord23 = d2;
        this.enabled126 = true;
        this.ratio819 = this.ratio819 + (f3 - this.ratio819) * interpolate15(f, 10.0F);
        float f4 = this.ratio819;
        float f5 = this.ratio816;
        if (this.motionPath != null) {
            if (compute91(obj - this.coord24) + compute91(d2 - this.coord25) > 0.81) {
                this.motionPath = null;
                this.enabled131 = true;
            } else {
                this.pathDistance = this.pathDistance + Math.max(this.pathPose.speed, 0.6F) * f;
                this.motionPath.at(this.pathDistance, this.pathPose);
                this.update9(level, type, this.pathPose.x, this.pathPose.z, d, f);
                this.ratio791 = this.pathPose.yaw;
                this.ratio816 = this.pathPose.speed;
                this.process119(type, this.ratio816, this.pathPose.curvature, (this.ratio816 - f5) / f, f);
                if (this.pathDistance >= this.motionPath.length - 0.01F) {
                    this.motionPath = null;
                    this.enabled132 = true;
                    this.ratio816 = 0.0F;
                }
            }
        }

        if (this.enabled131) {
            double obj2 = obj + interpolate19(f2) * 0.52F;
            double d4 = d2 + interpolate20(f2) * 0.52F;
            if (f4 > 1.2F) {
                this.steeringState.x = this.coord15;
                this.steeringState.z = this.coord17;
                this.steeringState.yaw = this.ratio791;
                this.steeringState.speed = this.ratio816;
                double d5 = this.steeringState.step(obj2, d4, f4, f);
                this.update9(level, type, this.steeringState.x, this.steeringState.z, d, f);
                this.ratio791 = this.steeringState.yaw;
                this.ratio816 = this.steeringState.speed;
                this.process119(type, this.ratio816, this.steeringState.curvature, (this.ratio816 - f5) / f, f);
                if (d5 < 0.75) {
                    this.update8(player, type);
                    return;
                }
            } else {
                this.enabled131 = false;
                if (Math.hypot(obj2 - this.coord15, d4 - this.coord17) < 0.25 && Math.abs(Mth.wrapDegrees(f2 - this.ratio791)) < 25.0F) {
                    this.enabled132 = true;
                    this.ratio816 = 0.0F;
                } else {
                    this.motionPath = BikeMotionPath.between(this.coord15, this.coord17, this.ratio791, obj2, d4, f2, 1.3F, this.ratio816, 10.5F, 6.5F, 5.5F, 7.5F);
                    this.pathDistance = 0.0F;
                    this.motionPath.at(0.0F, this.pathPose);
                    this.coord24 = obj;
                    this.coord25 = d2;
                }
            }
        }

        if (this.enabled132) {
            this.ratio817 += f;
            this.ratio811 = this.ratio811 + (0.0F - this.ratio811) * interpolate15(f, 22.0F);
            this.ratio797 = this.ratio797 + (7.5F - this.ratio797) * interpolate15(f, 14.0F);
            this.ratio796 = this.ratio796 + (16.0F - this.ratio796) * interpolate15(f, 10.0F);
            this.process128(0.0F, f);
            if (Math.hypot(obj - this.coord15, d2 - this.coord17) > 1.3) {
                this.enabled132 = false;
                this.enabled131 = true;
                this.ratio817 = 0.0F;
            } else if (this.ratio817 >= 0.24F) {
                this.update8(player, type);
                return;
            }
        } else {
            this.ratio811 = this.ratio811 + (-78.0F - this.ratio811) * interpolate15(f, 16.0F);
        }

        float obj3 = this.ratio816 - f5 > 0.5F * f ? 0.85F : (this.ratio816 > 1.0F ? 0.3F : 0.06F);
        double d3 = Math.sqrt(compute91(obj - this.coord15) + compute91(d - this.coord16) + compute91(d2 - this.coord17));
        VehicleEngineAudio.INSTANCE.setSourceGain((float)Mth.clamp(1.0 / (1.0 + compute91(d3 / 7.0)), 0.2, 1.0));
        VehicleEngineAudio.INSTANCE.updateBike(this.ratio816, obj3, false, false);
        if (this.ratio816 > 2.0F && f5 - this.ratio816 > 5.5F * f) {
            this.ratio818 -= f;
            if (this.ratio818 <= 0.0F) {
                this.ratio818 = 0.07F;
                float f6 = type.rearAxleZ / 16.0F;
                level.addParticle(
                    ParticleTypes.CLOUD,
                    this.coord15 - compute81(this.ratio791) * f6,
                    this.coord16 + 0.08,
                    this.coord17 - compute82(this.ratio791) * f6,
                    (ThreadLocalRandom.current().nextDouble() - 0.5) * 0.04,
                    0.02,
                    (ThreadLocalRandom.current().nextDouble() - 0.5) * 0.04
                );
            }
        }

        if (this.ratio815 > 7.0F) {
            this.update10(player, level, f2);
            this.update8(player, type);
        }
    }

    private void update17(ClientLevel level, VehicleModelFactory.Type type, float f) {
        if (this.enabled133) {
            this.ratio825 = Math.min(1.0F, this.ratio825 + f / 0.8F);
            float f2 = 1.15F * (1.0F - (1.0F - this.ratio825) * (1.0F - this.ratio825));
            float f3 = 0.55F * invoke5(this.ratio825);
            double d = this.coord15;
            double d2 = this.coord17;
            this.update9(level, type, this.coord26 + compute81(this.ratio826) * f2 + interpolate19(this.ratio826) * f3, this.coord27 + compute82(this.ratio826) * f2 + interpolate20(this.ratio826) * f3, this.coord16, f);
            this.ratio791 = Mth.wrapDegrees(this.ratio826 + 22.0F * Mth.sin((float) Math.PI * this.ratio825));
            float f4 = (float)Math.hypot(this.coord15 - d, this.coord17 - d2) / f;
            this.ratio797 = this.ratio797 + (0.0F - this.ratio797) * interpolate15(f, 10.0F);
            this.ratio796 = this.ratio796 + (18.0F * Mth.cos((float) Math.PI * this.ratio825) - this.ratio796) * interpolate15(f, 12.0F);
            this.ratio799 = this.ratio799 + ((0.0F - this.ratio798) * 62.0F - this.ratio799 * 11.5F) * f;
            this.ratio798 = Mth.clamp(this.ratio798 + this.ratio799 * f, -14.0F, 56.0F);
            this.process128(0.5F * (1.0F - this.ratio825), f);
            this.process127(f);
            this.ratio811 = this.ratio811 + (-78.0F - this.ratio811) * interpolate15(f, 16.0F);
            VehicleEngineAudio.INSTANCE.setSourceGain(1.0F);
            VehicleEngineAudio.INSTANCE.updateBike(f4, 0.05F, false, false);
            if (this.ratio825 >= 1.0F) {
                this.enabled133 = false;
            }
        } else {
            VehicleEngineAudio.INSTANCE.stop();
            this.ratio811 = this.ratio811 + (0.0F - this.ratio811) * interpolate15(f, 12.0F);
            this.ratio797 = this.ratio797 + (7.5F - this.ratio797) * interpolate15(f, 8.0F);
            this.ratio796 = this.ratio796 + (16.0F - this.ratio796) * interpolate15(f, 8.0F);
            this.ratio798 = this.ratio798 + (0.0F - this.ratio798) * interpolate15(f, 10.0F);
            this.ratio799 = 0.0F;
            this.process128(0.0F, f);
            this.process127(f);
        }
    }

    private void update19(LocalPlayer player, ClientLevel level, VehicleModelFactory.Type type, float f) {
        double obj = this.coord28;
        double d = this.coord29;
        double d2 = this.coord30;
        float f2 = this.ratio838;
        if (this.ratio820 < 1.0F) {
            this.ratio820 = Math.min(1.0F, this.ratio820 + f / 0.85F);
            if (!this.enabled134 && this.ratio820 >= 0.72F) {
                this.enabled134 = true;
                this.ratio803 += 9.0F;
                VehicleEngineAudio.INSTANCE.triggerStartup();
            }
        }

        float obj2 = this.ratio820;
        boolean flag = obj2 >= 1.0F;
        this.ratio811 = this.ratio811 + ((obj2 >= 0.85F ? -78.0F : 0.0F) - this.ratio811) * interpolate15(f, 16.0F);
        double d3 = this.enabled126 ? obj - this.coord22 : 0.0;
        double d4 = this.enabled126 ? d2 - this.coord23 : 0.0;
        this.coord22 = obj;
        this.coord23 = d2;
        this.enabled126 = true;
        float f3 = (float)Math.hypot(d3, d4) / f;
        if (flag && (this.ratio821 != 0.0F || this.ratio822 != 0.0F)) {
            float obj3 = (float)Math.exp(-f * (1.3F + 3.2F * f3));
            this.ratio821 *= obj3;
            this.ratio822 *= obj3;
            if (Math.abs(this.ratio821) + Math.abs(this.ratio822) < 0.004F) {
                this.ratio821 = this.ratio822 = 0.0F;
            }
        }

        this.coord16 = flag ? d : this.coord16 + (d - this.coord16) * interpolate15(f, 10.0F);
        float f16;
        if (!flag) {
            f16 = this.ratio809;
        } else if (f3 > 0.35F && d3 * compute81(f2) + d4 * compute82(f2) > -0.004F) {
            float obj9 = (float)Math.toDegrees(Math.atan2(-d3, d4));
            f16 = Mth.wrapDegrees(f2 + Mth.clamp(Mth.wrapDegrees(obj9 - f2), -50.0F, 50.0F));
        } else if (f3 > 0.35F) {
            f16 = f2;
        } else {
            float obj4 = Mth.wrapDegrees(f2 - this.ratio809);
            f16 = Math.abs(obj4) > 70.0F ? Mth.wrapDegrees(f2 - Math.signum(obj4) * 70.0F) : this.ratio809;
        }

        this.ratio809 = Mth.wrapDegrees(this.ratio809 + Mth.wrapDegrees(f16 - this.ratio809) * interpolate15(f, f3 > 0.35F ? 24.0F : 9.0F));
        this.ratio810 = Mth.clamp(this.ratio810 + (this.enabled138 && flag ? f : -f) / 0.2F, 0.0F, 1.0F);
        float f17 = this.ratio791;
        this.ratio791 = Mth.wrapDegrees(this.ratio809 + Mth.wrapDegrees(f2 - this.ratio809) * invoke5(this.ratio810));
        float f4 = Mth.wrapDegrees(this.ratio791 - f17) / f;
        float f5 = compute81(this.ratio791);
        float f6 = compute82(this.ratio791);
        float f7 = (float)(d3 * f5 + d4 * f6) / f;
        this.ratio804 = this.ratio804 + (f7 - this.ratio804) * interpolate15(f, 14.0F);
        this.ratio805 = this.ratio805 + (f4 - this.ratio805) * interpolate15(f, 10.0F);
        this.ratio806 = this.ratio806 + ((this.ratio804 - this.ratio807) / f - this.ratio806) * interpolate15(f, 7.0F);
        this.ratio807 = this.ratio804;
        float f8 = Math.abs(this.ratio804);
        float f9 = (type.rearAxleZ - type.frontAxleZ) / 16.0F;
        float f10;
        float f18;
        if (flag) {
            float obj5 = (float)Math.toDegrees(Math.atan(f8 * this.ratio805 * (float) (Math.PI / 180.0) / 9.81F));
            f10 = this.enabled138 ? -Mth.clamp(obj5 * 0.5F, -14.0F, 14.0F) : -Mth.clamp(obj5, -40.0F, 40.0F);
            f18 = f8 > 1.2F ? (float)Math.toDegrees(Math.atan(f9 * this.ratio805 * (float) (Math.PI / 180.0) / f8)) : this.ratio805 * 0.12F;
            f18 = Mth.clamp(f18, -30.0F, 30.0F);
        } else {
            f10 = 7.5F * (1.0F - invoke5(obj2 / 0.2F));
            f18 = 16.0F * (1.0F - invoke5(obj2 / 0.45F));
        }

        this.ratio797 = this.ratio797 + (f10 - this.ratio797) * interpolate15(f, flag ? 9.0F : 22.0F);
        this.ratio796 = this.ratio796 + (f18 - this.ratio796) * interpolate15(f, 14.0F);
        boolean flag3 = player.onGround();
        boolean flag2 = flag && (this.enabled128 && f7 >= -0.3F || player.isSprinting() && f7 > 1.8F);
        float f11 = 0.0F;
        if (flag2) {
            f11 = (this.enabled128 ? 48.0F : 38.0F) + Mth.sin(this.ratio837 * 4.4F) * 2.2F + Mth.sin(this.ratio837 * 7.8F) * 0.8F;
        } else if (!flag3) {
            f11 = Mth.clamp((float)player.getDeltaMovement().y * 26.0F, -12.0F, 18.0F);
        }

        float obj6 = this.ratio798;
        this.ratio799 = this.ratio799 + ((f11 - this.ratio798) * (flag2 ? 48.0F : 62.0F) - this.ratio799 * (flag2 ? 9.5F : 11.5F)) * f;
        this.ratio798 = Mth.clamp(this.ratio798 + this.ratio799 * f, -14.0F, 56.0F);
        if (!flag3) {
            this.ratio808 = (float)player.getDeltaMovement().y;
        }

        if (!this.enabled127 && flag3) {
            float obj7 = Mth.clamp(-this.ratio808, 0.0F, 1.6F);
            this.ratio803 = this.ratio803 + Math.min(28.0F, 7.0F + obj7 * 30.0F);
            this.ratio801 = this.ratio801 + Math.min(20.0F, 4.0F + obj7 * 22.0F);
            if (obj7 > 0.45F) {
                this.update7(level, type, obj7);
            }
        }

        if (obj6 > 8.0F && this.ratio798 <= 2.5F) {
            this.ratio801 = this.ratio801 + Math.min(24.0F, Math.abs(this.ratio799) * 0.12F);
        }

        this.enabled127 = flag3;
        this.process128(!(this.ratio798 > 4.0F) && flag3 ? Mth.clamp(-this.ratio806 * 0.11F, -0.55F, 1.3F) : -0.45F, f);
        this.process127(f);
        float eyeHeight = player.getEyeHeight();
        float f12 = this.compute87(type, this.ratio839);
        float f13 = this.compute90();
        this.ratio823 = flag ? eyeBack(type, this.ratio839, eyeHeight, this.interpolate14(type), f12, f13) - eyeBack(type, this.ratio839, eyeHeight, 0.0F, f12, f13) : 0.0F;
        double d5 = obj + this.ratio821 + f5 * this.ratio823;
        double d6 = d2 + this.ratio822 + f6 * this.ratio823;
        float f14 = this.enabled125 ? (float)((d5 - this.coord20) * f5 + (d6 - this.coord21) * f6) : 0.0F;
        this.coord20 = d5;
        this.coord21 = d6;
        this.enabled125 = true;
        this.coord15 = d5;
        this.coord17 = d6;
        this.ratio793 = (this.ratio793 + (float)Math.toDegrees(f14 / Math.max(0.1F, type.rearWheelRadius / 16.0F))) % 360.0F;
        if (!(this.ratio798 > 5.0F) && flag3) {
            float obj8 = (float)Math.toDegrees(f14 / Math.max(0.1F, type.frontWheelRadius / 16.0F));
            this.ratio795 = obj8 / f;
            this.ratio794 = (this.ratio794 + obj8) % 360.0F;
        } else {
            this.ratio795 = this.ratio795 * (float)Math.exp(-f * 1.4F);
            this.ratio794 = (this.ratio794 + this.ratio795 * f) % 360.0F;
        }

        float obj10 = !flag ? 0.05F : (flag2 ? 1.0F : Mth.clamp(f3 / 4.8F + (player.isSprinting() ? 0.32F : 0.0F), 0.0F, 1.0F));
        VehicleEngineAudio.INSTANCE.setSourceGain(1.0F);
        VehicleEngineAudio.INSTANCE.updateBike(f3, obj10, flag2, !flag3);
        float f15 = type.rearAxleZ / 16.0F;
        double d7 = this.coord15 - f5 * f15;
        double d8 = this.coord17 - f6 * f15;
        if (this.ratio798 > 16.0F && flag3 && f3 > 1.0F) {
            this.ratio812 -= f;
            if (this.ratio812 <= 0.0F) {
                this.ratio812 = 0.085F;
                level.addParticle(
                    ParticleTypes.SMOKE,
                    d7,
                    this.coord16 + 0.08,
                    d8,
                    -f5 * 0.04 + (ThreadLocalRandom.current().nextDouble() - 0.5) * 0.03,
                    0.025,
                    -f6 * 0.04 + (ThreadLocalRandom.current().nextDouble() - 0.5) * 0.03
                );
            }
        }

        if (flag && flag3 && this.ratio806 > 3.5F && f8 > 0.6F && f8 < 6.0F) {
            this.ratio814 -= f;
            if (this.ratio814 <= 0.0F) {
                this.ratio814 = 0.05F;
                BlockState blockState = level.getBlockState(BlockPos.containing(d7, this.coord16 - 0.2, d8));
                if (!blockState.isAir()) {
                    level.addParticle(
                        new BlockParticleOption(ParticleTypes.BLOCK, blockState),
                        d7,
                        this.coord16 + 0.1,
                        d8,
                        -f5 * 0.9 + (ThreadLocalRandom.current().nextDouble() - 0.5) * 0.5,
                        0.9,
                        -f6 * 0.9 + (ThreadLocalRandom.current().nextDouble() - 0.5) * 0.5
                    );
                }
            }
        }

        this.ratio813 -= f;
        if (this.ratio813 <= 0.0F) {
            this.ratio813 = obj10 > 0.6F ? 0.11F : 0.42F;
            level.addParticle(
                ParticleTypes.SMOKE,
                this.coord15 + interpolate19(this.ratio791) * 0.15F - f5 * 0.775F,
                this.coord16 + 0.8,
                this.coord17 + interpolate20(this.ratio791) * 0.15F - f6 * 0.775F,
                -f5 * 0.03,
                0.012,
                -f6 * 0.03
            );
        }
    }

    private void update9(ClientLevel level, VehicleModelFactory.Type type, double d, double d2, double d3, float f) {
        double obj = Math.hypot(d - this.coord15, d2 - this.coord17);
        this.ratio793 = (this.ratio793 + (float)Math.toDegrees(obj / Math.max(0.1F, type.rearWheelRadius / 16.0F))) % 360.0F;
        this.ratio794 = (this.ratio794 + (float)Math.toDegrees(obj / Math.max(0.1F, type.frontWheelRadius / 16.0F))) % 360.0F;
        this.coord15 = d;
        this.coord17 = d2;
        this.coord16 = this.coord16 + (compute84(level, this.coord15, d3, this.coord17) - this.coord16) * interpolate15(f, 18.0F);
    }

    private void process119(VehicleModelFactory.Type type, float f, float f2, float f3, float f4) {
        float obj = -Mth.clamp((float)Math.toDegrees(Math.atan(f * f * f2 / 9.81F)), -40.0F, 40.0F);
        this.ratio797 = this.ratio797 + (obj - this.ratio797) * interpolate15(f4, 10.0F);
        float f5 = Mth.clamp((float)Math.toDegrees(Math.atan((type.rearAxleZ - type.frontAxleZ) / 16.0F * f2)), -32.0F, 32.0F);
        this.ratio796 = this.ratio796 + (f5 - this.ratio796) * interpolate15(f4, 12.0F);
        this.process128(Mth.clamp(-f3 * 0.11F, -0.55F, 1.3F), f4);
        this.process127(f4);
    }

    private void process128(float f, float f2) {
        this.ratio801 = this.ratio801 + ((f - this.ratio800) * 95.0F - this.ratio801 * 14.0F) * f2;
        this.ratio800 = Mth.clamp(this.ratio800 + this.ratio801 * f2, -0.6F, 1.9F);
    }

    private void process127(float f) {
        this.ratio803 = this.ratio803 + ((0.0F - this.ratio802) * 110.0F - this.ratio803 * 13.0F) * f;
        this.ratio802 = Mth.clamp(this.ratio802 + this.ratio803 * f, -0.5F, 1.6F);
    }

    private void update7(ClientLevel level, VehicleModelFactory.Type type, float f) {
        for (float f2 : new float[]{type.frontAxleZ / 16.0F, type.rearAxleZ / 16.0F}) {
            double obj = this.coord15 - compute81(this.ratio791) * f2;
            double d = this.coord17 - compute82(this.ratio791) * f2;

            for (int i = 0; i < 3; i++) {
                level.addParticle(
                    ParticleTypes.CLOUD,
                    obj,
                    this.coord16 + 0.06,
                    d,
                    (ThreadLocalRandom.current().nextDouble() - 0.5) * (0.05 + f * 0.05),
                    0.02,
                    (ThreadLocalRandom.current().nextDouble() - 0.5) * (0.05 + f * 0.05)
                );
            }
        }
    }

    private float interpolate14(VehicleModelFactory.Type type) {
        float obj = Mth.clamp(1.0F - this.ratio798 / 6.0F, 0.0F, 1.0F);
        float f = (float)Math.toDegrees(Math.asin(Mth.clamp(this.ratio800 / (type.rearAxleZ - type.frontAxleZ), -0.2F, 0.2F)));
        return this.ratio798 - obj * f;
    }

    private void update16(LocalPlayer player, ClientLevel level, VehicleModelFactory.Type type, float f) {
        if (this.enabled124 && (compute91(player.getX() - this.coord18) + compute91(player.getZ() - this.coord19) > 0.30250000000000005 || player.isCrouching())) {
            this.reset20();
        }

        if (this.ratio835 > 0.0F) {
            this.ratio835 = Math.max(0.0F, this.ratio835 - f);
        }

        if (this.ratio836 > 0.0F) {
            this.ratio836 = Math.max(0.0F, this.ratio836 - f);
        }

        if (this.enabled124) {
            VehicleEngineAudio.INSTANCE.setSourceGain(1.0F);
            VehicleEngineAudio.INSTANCE.startCar(type);
            this.ratio834 -= f;
            boolean flag = !this.enabled135 && this.ratio827 <= 0.03F;
            if (flag && this.ratio836 > 0.0F && this.ratio835 <= 0.0F) {
                this.ratio836 = 0.0F;
                this.process130(true);
            } else if (flag && this.ratio834 <= 0.0F) {
                this.process130(false);
            }
        } else if (!this.enabled135 && Math.abs(this.ratio827) < 0.005F) {
            VehicleEngineAudio.INSTANCE.stop();
        }

        if (!this.enabled135 && !(this.ratio827 > 0.002F) && !(this.ratio828 > 0.01F)) {
            this.ratio828 = this.ratio828 + ((0.0F - this.ratio827) * 130.0F - this.ratio828 * 15.5F) * f;
            this.ratio827 = Mth.clamp(this.ratio827 + this.ratio828 * f, -0.17F, 0.02F);
            if (Math.abs(this.ratio827) < 0.001F && Math.abs(this.ratio828) < 0.01F) {
                this.ratio827 = 0.0F;
                this.ratio828 = 0.0F;
            }
        } else {
            this.enabled135 = true;
            this.ratio828 = Math.min(this.ratio828, 6.25F) - 20.5F * f;
            this.ratio827 = Math.min(1.05F, this.ratio827 + this.ratio828 * f);
            if (this.ratio827 <= 0.0F) {
                float obj = Math.abs(this.ratio828);
                this.ratio827 = 0.0F;
                this.enabled135 = false;
                this.ratio828 = -Math.min(2.3F, obj * 0.36F);
                this.ratio830 -= obj * 10.5F;
                if (obj > 1.4F) {
                    this.update13(level, type, obj);
                    VehicleEngineAudio.INSTANCE.triggerLanding(obj);
                }
            }
        }

        this.ratio830 = this.ratio830 + ((0.0F - this.ratio829) * 44.0F - this.ratio830 * 7.2F) * f;
        this.ratio829 = Mth.clamp(this.ratio829 + this.ratio830 * f, -11.0F, 27.0F);
        this.ratio832 = this.ratio832 + ((0.0F - this.ratio831) * 38.0F - this.ratio832 * 6.5F) * f;
        this.ratio831 = Mth.clamp(this.ratio831 + this.ratio832 * f, -12.0F, 12.0F);
        float f2 = this.ratio827 > 0.01F ? Math.min(0.28F, this.ratio827 * 0.42F) : this.ratio827;
        this.ratio833 = this.ratio833 + (f2 - this.ratio833) * interpolate15(f, 24.0F);
    }

    private void process130(boolean flag) {
        if (!this.enabled135 && !(this.ratio827 > 0.05F)) {
            this.count357++;
            this.enabled135 = true;
            this.ratio828 = flag ? 6.15F : (this.count357 % 2 == 0 ? 4.8F : 4.15F);
            this.ratio830 = this.ratio830 + (flag ? 215.0F : (this.count357 % 2 == 0 ? 165.0F : 132.0F));
            this.ratio832 = this.ratio832 + (this.count357 % 2 == 0 ? 1 : -1) * (flag ? 78.0F : 56.0F);
            this.ratio834 = flag ? 0.62F : 0.48F;
            if (flag) {
                this.ratio835 = 0.65F;
            }

            VehicleEngineAudio.INSTANCE.triggerHop(flag);
        }
    }

    private void update13(ClientLevel level, VehicleModelFactory.Type type, float f) {
        float obj = this.ratio791 * (float) (Math.PI / 180.0);
        float f2 = Mth.sin(obj);
        float f3 = Mth.cos(obj);
        float f4 = type.halfTrackWidth / 16.0F;
        float[] floats = new float[]{type.frontAxleZ / 16.0F, type.rearAxleZ / 16.0F};

        for (float f5 : floats) {
            for (int i : new int[]{1, -1}) {
                float obj2 = i * f4;
                double d = this.coord15 + obj2 * f3 + f5 * f2;
                double d2 = this.coord17 + obj2 * f2 - f5 * f3;
                double d3 = 0.04 + f * 0.012;
                level.addParticle(
                    ParticleTypes.CLOUD,
                    d,
                    this.coord16 + 0.06,
                    d2,
                    (ThreadLocalRandom.current().nextDouble() - 0.5) * d3,
                    0.02 + ThreadLocalRandom.current().nextDouble() * 0.02,
                    (ThreadLocalRandom.current().nextDouble() - 0.5) * d3
                );
            }
        }
    }

    public void process129(LevelRenderContext levelRenderContext) {
        if (!ModuleSuspension.isSuspended()) {
            Minecraft minecraft = Minecraft.getInstance();
            this.update20(levelRenderContext, minecraft);
            if (this.enabled137 && this.rig1 != null) {
                VehicleModelFactory.Type obj = this.rig1.type();
                if (!obj.motorcycle || !this.check46() || !minecraft.gameRenderer.mainCamera().isDetached()) {
                    CameraRenderState cameraRenderState = levelRenderContext.levelState().cameraRenderState;
                    Vec3 pos = cameraRenderState.pos;
                    float f = Math.max(obj.collisionHalfWidth, obj.collisionHalfLength) + 0.8F;
                    AABB aabb = new AABB(this.coord15 - f, this.coord16 - 0.3, this.coord17 - f, this.coord15 + f, this.coord16 + obj.collisionHeight + 1.4, this.coord17 + f);
                    if (cameraRenderState.cullFrustum == null || cameraRenderState.cullFrustum.isVisible(aabb)) {
                        float obj2 = interpolate17(this.ratio792);
                        if (!(obj2 <= 0.005F)) {
                            PoseStack obj3 = levelRenderContext.poseStack();
                            SubmitNodeCollector submitNodeCollector2 = levelRenderContext.submitNodeCollector();
                            obj3.pushPose();
                            obj3.translate(this.coord15 - pos.x, this.coord16 - pos.y, this.coord17 - pos.z);
                            obj3.rotateDegrees(Axis.YP, 180.0F - this.ratio791);
                            obj3.scale(-obj2, -obj2, obj2);
                            if (!obj.motorcycle) {
                                this.render124(obj3, submitNodeCollector2, this.rig1, this.count358, this.ratio827, this.ratio829, this.ratio831, this.ratio833);
                            } else {
                                this.render125(
                                    obj3,
                                    submitNodeCollector2,
                                    this.rig1,
                                    this.count358,
                                    this.interpolate14(obj),
                                    this.ratio797,
                                    this.ratio796,
                                    this.ratio794,
                                    this.ratio793,
                                    this.ratio800,
                                    this.ratio802,
                                    this.ratio811,
                                    this.enabled124 || this.enabled130 || this.enabled133
                                );
                            }

                            obj3.popPose();
                        }
                    }
                }
            }
        }
    }

    private void update20(LevelRenderContext levelRenderContext, Minecraft mc) {
        ClientLevel level = mc.level;
        LocalPlayer player = mc.player;
        if (level != null && player != null) {
            CameraRenderState cameraRenderState = levelRenderContext.levelState().cameraRenderState;
            Vec3 pos = cameraRenderState.pos;
            float gameTimeDeltaPartialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
            PoseStack poseStack2 = levelRenderContext.poseStack();
            SubmitNodeCollector submitNodeCollector2 = levelRenderContext.submitNodeCollector();

            for (AbstractClientPlayer abstractClientPlayer : level.players()) {
                if (abstractClientPlayer != player && abstractClientPlayer.isAlive() && !abstractClientPlayer.isInvisible() && !abstractClientPlayer.isSpectator() && !(abstractClientPlayer.distanceToSqr(player) > 2304.0)) {
                    RemoteVehicleTracker.Frame obj = this.remoteVehicleTracker1.frame(abstractClientPlayer.getId());
                    CosmeticManager.Item item = RemoteCosmeticResolver.wornCosmetic(abstractClientPlayer, CosmeticManager.Slot.VEHICLE);
                    VehicleModelFactory.Type type2 = obj != null ? obj.type() : (item != null ? VehicleModelFactory.Type.fromId(item.id()) : null);
                    if (type2 != null && (!type2.motorcycle || obj == null || !obj.seated() || !(obj.mount() >= 0.35F))) {
                        float obj2 = obj != null ? obj.yaw() : abstractClientPlayer.getViewYRot(gameTimeDeltaPartialTick);
                        Vec3 vec;
                        if (obj != null) {
                            vec = obj.position();
                        } else {
                            Vec3 position = abstractClientPlayer.getPosition(gameTimeDeltaPartialTick);
                            double d = type2.collisionHalfWidth + 0.8;
                            double d2 = position.x + d * interpolate19(obj2);
                            double d3 = position.z + d * interpolate20(obj2);
                            vec = new Vec3(d2, compute83(level, d2, position.y, d3), d3);
                            if (!type2.motorcycle && Double.isFinite(vec.y)) {
                                vec = this.remoteVehicleTracker1.fallbackCar(abstractClientPlayer.getUUID(), type2, vec);
                            }
                        }

                        double x = vec.x;
                        double y = vec.y;
                        double z = vec.z;
                        if (Double.isFinite(y)) {
                            float obj3 = Math.max(type2.collisionHalfWidth, type2.collisionHalfLength) + 0.8F;
                            AABB aabb = new AABB(x - obj3, y - 0.3, z - obj3, x + obj3, y + type2.collisionHeight + 1.4, z + obj3);
                            if (cameraRenderState.cullFrustum == null || cameraRenderState.cullFrustum.isVisible(aabb)) {
                                VehicleModelFactory.Rig obj4 = VehicleModelFactory.getRig(type2);
                                int lightCoords = LightCoordsUtil.getLightCoords(level, BlockPos.containing(x, y + 0.5, z));
                                poseStack2.pushPose();
                                poseStack2.translate(x - pos.x, y - pos.y, z - pos.z);
                                poseStack2.rotateDegrees(Axis.YP, 180.0F - obj2);
                                poseStack2.scale(-1.0F, -1.0F, 1.0F);
                                if (obj == null) {
                                    if (type2.motorcycle) {
                                        this.render125(poseStack2, submitNodeCollector2, obj4, lightCoords, 0.0F, 7.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, false);
                                    } else {
                                        this.render124(poseStack2, submitNodeCollector2, obj4, lightCoords, 0.0F, 0.0F, 0.0F, 0.0F);
                                    }
                                } else if (type2.motorcycle) {
                                    boolean obj5 = obj.seated() ? obj.mount() >= 0.85F : obj.snapshot().engine();
                                    this.render125(
                                        poseStack2,
                                        submitNodeCollector2,
                                        obj4,
                                        lightCoords,
                                        obj.pitch(),
                                        obj.roll(),
                                        obj.steer(),
                                        obj.frontSpin(),
                                        obj.rearSpin(),
                                        obj.spring(),
                                        obj.height(),
                                        obj5 ? -78.0F : 0.0F,
                                        obj.snapshot().engine()
                                    );
                                } else {
                                    this.render124(poseStack2, submitNodeCollector2, obj4, lightCoords, obj.height(), obj.pitch(), obj.roll(), obj.spring());
                                }

                                poseStack2.popPose();
                            }
                        }
                    }
                }
            }
        }
    }

    private void render125(
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        VehicleModelFactory.Rig rig,
        int i,
        float f,
        float f2,
        float f3,
        float f4,
        float f5,
        float f6,
        float f7,
        float f8,
        boolean flag
    ) {
        poseStack.pushPose();
        tiltBike(poseStack, rig.type(), f, f2);
        this.render126(poseStack, submitNodeCollector, rig, i, f3, f4, f5, f6, f7, f8, flag);
        poseStack.popPose();
    }

    public static void tiltBike(PoseStack poseStack, VehicleModelFactory.Type type, float f, float f2) {
        float obj = type.rearAxleZ / 16.0F;
        float f3 = type.rearWheelRadius / 16.0F;
        poseStack.translate(0.0F, 0.0F, obj);
        poseStack.rotateDegrees(Axis.ZP, f2);
        poseStack.translate(0.0F, -f3, 0.0F);
        poseStack.rotateDegrees(Axis.XP, -f);
        poseStack.translate(0.0F, f3, -obj);
    }

    public static void seatRider(
        PoseStack poseStack, VehicleModelFactory.Type type, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8
    ) {
        float obj = type.rearAxleZ / 16.0F;
        float f9 = type.rearWheelRadius / 16.0F;
        poseStack.rotateDegrees(Axis.YP, 180.0F - f2);
        poseStack.translate(f3 / f, 0.0F, (f4 + obj) / f);
        poseStack.rotateDegrees(Axis.ZP, f5);
        poseStack.translate(0.0F, f9 / f, 0.0F);
        poseStack.rotateDegrees(Axis.XP, f6);
        poseStack.translate(0.0F, (f7 - f9) / f, (type.seatZ / 16.0F * f8 - obj) / f);
    }

    public static void bikeFromRider(PoseStack poseStack, VehicleModelFactory.Type type, float f, float f2, float f3, float f4, float f5) {
        float obj = 1.0F / (0.9375F * f);
        poseStack.translate(0.0F, 1.501F, 0.0F);
        poseStack.scale(obj, obj, obj);
        poseStack.translate(-f2, f4, f3 - type.seatZ / 16.0F * f5);
    }

    public static float eyeBack(VehicleModelFactory.Type type, float f, float f2, float f3, float f4, float f5) {
        return -riderEyes(type, f, f2, 0.0F, 0.0F, 0.0F, f3, f4, f5).z;
    }

    public static Vector3f riderEyes(VehicleModelFactory.Type type, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8) {
        float obj = type.rearAxleZ / 16.0F;
        float f9 = type.rearWheelRadius / 16.0F;
        Vector3f vector3f = new Matrix4f()
            .rotateY((180.0F - f3) * (float) (Math.PI / 180.0))
            .translate(f4, f9, f5 + obj)
            .rotateX(f6 * (float) (Math.PI / 180.0))
            .translate(0.0F, f7 - f9, type.seatZ / 16.0F * f8 - obj)
            .transformPosition(new Vector3f(0.0F, f2 - 0.026367188F * f * f8, -0.12304687F * f * f8));
        vector3f.y -= f2;
        return vector3f;
    }

    private void render126(
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        VehicleModelFactory.Rig rig,
        int i,
        float f,
        float f2,
        float f3,
        float f4,
        float f5,
        float f6,
        boolean flag
    ) {
        VehicleModelFactory.Type obj = rig.type();
        float f7 = obj.rearAxleZ / 16.0F;
        float f8 = obj.rearWheelRadius / 16.0F;
        float f9 = flag ? Mth.sin(this.ratio837 * 52.0F) * 0.0022F : 0.0F;
        poseStack.pushPose();
        poseStack.translate(0.0F, -f8, f7);
        poseStack.rotateDegrees(Axis.XP, f3);
        rig.rearWheelLeft().submit(poseStack, submitNodeCollector, i);
        poseStack.popPose();
        poseStack.pushPose();
        poseStack.translate(0.0F, f9 + f5 / 16.0F, 0.0F);
        rig.body().submit(poseStack, submitNodeCollector, i);
        if (rig.kickstand() != null) {
            poseStack.pushPose();
            poseStack.translate(0.13125F, -0.3125F, 0.125F);
            poseStack.rotateDegrees(Axis.XP, f6);
            rig.kickstand().submit(poseStack, submitNodeCollector, i);
            poseStack.popPose();
        }

        float obj2 = obj.steeringPivotY / 16.0F;
        float f10 = obj.steeringPivotZ / 16.0F;
        float f11 = (-obj.frontWheelRadius - obj.steeringPivotY) / 16.0F;
        float f12 = (obj.frontAxleZ - obj.steeringPivotZ) / 16.0F;
        poseStack.pushPose();
        poseStack.translate(0.0F, obj2, f10);
        poseStack.rotateDegrees(Axis.YP, f);
        rig.frontFork().submit(poseStack, submitNodeCollector, i);
        poseStack.pushPose();
        poseStack.translate(0.0F, f11 - (f4 + f5) / 16.0F, f12);
        poseStack.rotateDegrees(Axis.XP, f2);
        rig.frontWheelLeft().submit(poseStack, submitNodeCollector, i);
        poseStack.popPose();
        poseStack.popPose();
        poseStack.popPose();
    }

    private void render124(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, VehicleModelFactory.Rig rig, int i, float f, float f2, float f3, float f4) {
        VehicleModelFactory.Type obj = rig.type();
        float f5 = -obj.frontWheelRadius / 16.0F;
        float f6 = obj.halfTrackWidth / 16.0F;
        float f7 = obj.frontAxleZ / 16.0F;
        float f8 = obj.rearAxleZ / 16.0F;
        poseStack.pushPose();
        poseStack.translate(0.0F, -f, 0.0F);
        poseStack.translate(0.0F, f5, 0.0F);
        poseStack.rotateDegrees(Axis.XP, -f2);
        poseStack.rotateDegrees(Axis.ZP, f3);
        poseStack.translate(0.0F, -f5, 0.0F);
        rig.body().submit(poseStack, submitNodeCollector, i);
        poseStack.popPose();
        float f9 = Math.max(0.0F, f - f4);
        float f10 = -obj.frontWheelRadius / 16.0F - f9;
        float f11 = -obj.rearWheelRadius / 16.0F - f9;
        float f12 = f2 * (float) (Math.PI / 180.0);
        float f13 = Math.max(0.0F, Mth.sin(f12) * Math.abs(f7) * 0.42F);
        float f14 = Math.max(0.0F, -Mth.sin(f12) * Math.abs(f8) * 0.42F);
        render127(poseStack, submitNodeCollector, rig.frontWheelLeft(), f6, f10 - f13, f7, i);
        render127(poseStack, submitNodeCollector, rig.frontWheelRight(), -f6, f10 - f13, f7, i);
        render127(poseStack, submitNodeCollector, rig.rearWheelLeft(), f6, f11 - f14, f8, i);
        render127(poseStack, submitNodeCollector, rig.rearWheelRight(), -f6, f11 - f14, f8, i);
    }

    private static void render127(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CosmeticMesh cosmeticMesh, float f, float f2, float f3, int i) {
        poseStack.pushPose();
        poseStack.translate(f, f2, f3);
        cosmeticMesh.submit(poseStack, submitNodeCollector, i);
        poseStack.popPose();
    }

    public static void render121(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int i, AvatarRenderState avatarRenderState) {
        if (!ModuleSuspension.isSuspended()) {
            BikeRideController instance = INSTANCE;
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player != null) {
                if (avatarRenderState.id != minecraft.player.getId()) {
                    if (!check48()) {
                        instance.render122(poseStack, submitNodeCollector, i, avatarRenderState);
                    }
                } else {
                    VehicleModelFactory.Type obj = resolveType();
                    if (obj != null) {
                        VehicleModelFactory.Rig obj2 = VehicleModelFactory.getRig(obj);
                        if (obj2 != null) {
                            if (!check48()) {
                                if (instance.type4 == obj && instance.check46()) {
                                    float obj5 = Math.max(0.01F, avatarRenderState.scale);
                                    float f6 = 1.0F - instance.compute88();
                                    poseStack.pushPose();
                                    bikeFromRider(
                                        poseStack,
                                        obj,
                                        obj5,
                                        instance.compute86(instance.ratio791) * f6,
                                        instance.compute85(instance.ratio791) * f6,
                                        instance.compute87(obj, obj5),
                                        instance.compute90()
                                    );
                                    instance.render126(poseStack, submitNodeCollector, obj2, i, instance.ratio796, instance.ratio794, instance.ratio793, instance.ratio800, instance.ratio802, instance.ratio811, true);
                                    poseStack.popPose();
                                }
                            } else {
                                float obj3 = instance.ratio837;
                                float f = obj.riderScale;
                                poseStack.pushPose();
                                if (obj.motorcycle) {
                                    float obj4 = 8.0F + Mth.sin(obj3 * 1.6F) * 5.0F;
                                    float f2 = 0.88F - obj.seatY / 16.0F * f;
                                    poseStack.translate(0.0F, f2, -(obj.seatZ / 16.0F) * f);
                                    poseStack.scale(f, f, f);
                                    instance.render125(poseStack, submitNodeCollector, obj2, i, obj4, 0.0F, 8.0F, obj3 * 180.0F, obj3 * 240.0F, 0.0F, 0.0F, -78.0F, true);
                                } else {
                                    float obj6 = Math.max(0.0F, Mth.sin(obj3 * 3.8F));
                                    float f7 = obj6 * obj6 * 0.22F;
                                    float f3 = obj6 * obj6 * 7.5F;
                                    float f4 = Mth.sin(obj3 * 1.9F) * 2.5F;
                                    float f5 = 0.875F - obj.seatY / 16.0F * f;
                                    poseStack.translate(0.0F, f5 + f7 * f, -(obj.seatZ / 16.0F) * f);
                                    poseStack.scale(f, f, f);
                                    instance.render124(poseStack, submitNodeCollector, obj2, i, f7, f3, f4, f7 * 0.4F);
                                }

                                poseStack.popPose();
                            }
                        }
                    }
                }
            }
        }
    }

    private void render122(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int i, AvatarRenderState avatarRenderState) {
        RemoteVehicleTracker.Frame obj = this.remoteVehicleTracker1.frame(avatarRenderState.id);
        if (obj != null && obj.type().motorcycle && obj.seated() && !(obj.mount() < 0.35F)) {
            VehicleModelFactory.Type obj2 = obj.type();
            VehicleModelFactory.Rig rig = VehicleModelFactory.getRig(obj2);
            if (rig != null) {
                float obj3 = obj.mount();
                float f = Math.max(0.01F, avatarRenderState.scale);
                float f2 = invoke5((obj3 - 0.45F) / 0.55F);
                float f3 = 1.0F - invoke5((obj3 - 0.15F) / 0.6F);
                float f4 = avatarRenderState.bodyRot + Mth.wrapDegrees(obj.yaw() - avatarRenderState.bodyRot) * invoke5(obj3 / 0.3F);
                Vec3 vec = obj.position().subtract(avatarRenderState.x, avatarRenderState.y, avatarRenderState.z);
                float f5 = (float)(vec.x * interpolate19(f4) + vec.z * interpolate20(f4));
                float f6 = (float)(-(vec.x * compute81(f4) + vec.z * compute82(f4)));
                float f7 = compute80(obj2, f) * f2 + invoke3(obj3) - obj.height() / 16.0F * f2;
                poseStack.pushPose();
                bikeFromRider(poseStack, obj2, f, f5 * f3, f6 * f3, f7, f2);
                this.render126(
                    poseStack,
                    submitNodeCollector,
                    rig,
                    i,
                    obj.steer(),
                    obj.frontSpin(),
                    obj.rearSpin(),
                    obj.spring(),
                    obj.height(),
                    obj3 >= 0.85F ? -78.0F : 0.0F,
                    obj.snapshot().engine()
                );
                poseStack.popPose();
            }
        }
    }

    private static float compute80(VehicleModelFactory.Type type, float f) {
        return Math.max(0.0F, -type.seatY / 16.0F - 0.5859375F * f);
    }

    private boolean check46() {
        return this.enabled124 && this.enabled123 && this.type4 != null && this.type4.motorcycle && this.ratio820 >= 0.35F;
    }

    private boolean check53() {
        return this.enabled123 && this.type4 != null && this.type4.motorcycle && (this.enabled124 || this.ratio824 > 0.0F);
    }

    private float compute90() {
        return this.enabled124 ? invoke5((this.ratio820 - 0.45F) / 0.55F) : invoke5(this.ratio824);
    }

    private float compute88() {
        return this.enabled124 ? invoke5((this.ratio820 - 0.15F) / 0.6F) : invoke5(this.ratio824);
    }

    private float compute89() {
        return this.enabled124 ? invoke5(this.ratio820 / 0.3F) : invoke5(this.ratio824);
    }

    private float interpolate18() {
        return this.enabled124 ? (this.ratio820 >= 0.35F ? 1.0F : 0.0F) : invoke5(this.ratio824);
    }

    private float interpolate16() {
        return this.enabled124 ? invoke3(this.ratio820) : 0.0F;
    }

    private static float invoke3(float f) {
        return f < 1.0F ? 0.1F * Mth.sin((float) Math.PI * Mth.clamp((f - 0.2F) / 0.6F, 0.0F, 1.0F)) : 0.0F;
    }

    private float compute87(VehicleModelFactory.Type type, float f) {
        float obj = this.compute90();
        return compute80(type, f) * obj + this.interpolate16() - this.ratio802 / 16.0F * obj;
    }

    private float compute86(float f) {
        return (this.ratio821 + compute81(this.ratio791) * this.ratio823) * interpolate19(f) + (this.ratio822 + compute82(this.ratio791) * this.ratio823) * interpolate20(f);
    }

    private float compute85(float f) {
        return -((this.ratio821 + compute81(this.ratio791) * this.ratio823) * compute81(f) + (this.ratio822 + compute82(this.ratio791) * this.ratio823) * compute82(f));
    }

    public boolean check45(AvatarRenderState avatarRenderState, PoseStack poseStack) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && !ModuleSuspension.isSuspended() && !check48()) {
            if (avatarRenderState.id != minecraft.player.getId()) {
                return this.check54(avatarRenderState, poseStack);
            }

            if (this.type4 != null && this.enabled123) {
                VehicleModelFactory.Type obj = this.type4;
                float f = Math.max(0.01F, avatarRenderState.scale);
                if (obj.motorcycle) {
                    if (!this.check53()) {
                        return false;
                    }

                    float obj2 = this.compute88();
                    float f2 = this.interpolate18();
                    float f3 = avatarRenderState.bodyRot + Mth.wrapDegrees(this.ratio791 - avatarRenderState.bodyRot) * this.compute89();
                    seatRider(
                        poseStack,
                        obj,
                        f,
                        f3,
                        this.compute86(f3) * obj2,
                        this.compute85(f3) * obj2,
                        this.ratio797 * f2,
                        this.interpolate14(obj) * f2,
                        this.compute87(obj, f),
                        this.compute90()
                    );
                    return true;
                } else {
                    if (!this.enabled124) {
                        return false;
                    }

                    render123(avatarRenderState, poseStack, obj, new Vec3(this.coord15, this.coord16, this.coord17), this.ratio791, this.ratio827, this.ratio829, this.ratio831);
                    return true;
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private boolean check54(AvatarRenderState avatarRenderState, PoseStack poseStack) {
        RemoteVehicleTracker.Frame obj = this.remoteVehicleTracker1.frame(avatarRenderState.id);
        if (obj != null && obj.seated()) {
            VehicleModelFactory.Type obj2 = obj.type();
            if (!obj2.motorcycle) {
                render123(avatarRenderState, poseStack, obj2, obj.position(), obj.yaw(), obj.height(), obj.pitch(), obj.roll());
                return true;
            } else {
                float obj3 = Math.max(0.01F, avatarRenderState.scale);
                float f = obj.mount();
                float f2 = invoke5((f - 0.45F) / 0.55F);
                float f3 = invoke5((f - 0.15F) / 0.6F);
                float f4 = avatarRenderState.bodyRot + Mth.wrapDegrees(obj.yaw() - avatarRenderState.bodyRot) * invoke5(f / 0.3F);
                Vec3 vec = obj.position().subtract(avatarRenderState.x, avatarRenderState.y, avatarRenderState.z);
                float f5 = (float)(vec.x * interpolate19(f4) + vec.z * interpolate20(f4));
                float f6 = (float)(-(vec.x * compute81(f4) + vec.z * compute82(f4)));
                float f7 = f >= 0.35F ? 1.0F : 0.0F;
                float f8 = compute80(obj2, obj3) * f2 + invoke3(f) - obj.height() / 16.0F * f2;
                seatRider(poseStack, obj2, obj3, f4, f5 * f3, f6 * f3, obj.roll() * f7, obj.pitch() * f7, f8, f2);
                return true;
            }
        } else {
            return false;
        }
    }

    private static void render123(AvatarRenderState avatarRenderState, PoseStack poseStack, VehicleModelFactory.Type type, Vec3 vec, float f, float f2, float f3, float f4) {
        float obj = Math.max(0.01F, avatarRenderState.scale);
        Vector3f vector3f = invoke2(type, 0.0F, f, f2, f3, f4);
        poseStack.translate((vec.x - avatarRenderState.x + vector3f.x) / obj, (vec.y - avatarRenderState.y + vector3f.y) / obj, (vec.z - avatarRenderState.z + vector3f.z) / obj);
        poseStack.rotateDegrees(Axis.YP, 180.0F - f);
        poseStack.rotateDegrees(Axis.XP, f3);
        poseStack.rotateDegrees(Axis.ZP, f4);
        poseStack.translate(0.0F, -0.5859375F, 0.0F);
    }

    public void process125(PlayerModel playerModel, AvatarRenderState avatarRenderState) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && !ModuleSuspension.isSuspended()) {
            if (avatarRenderState.id != minecraft.player.getId()) {
                if (!check48()) {
                    this.process126(playerModel, avatarRenderState);
                }
            } else {
                VehicleModelFactory.Type obj = resolveType();
                if (obj != null) {
                    boolean obj2 = check48();
                    if (obj2 || obj == this.type4 && this.enabled123 && (obj.motorcycle ? this.check53() : this.enabled124)) {
                        if (obj.motorcycle) {
                            float obj5 = obj2 ? 1.0F : this.ratio820;
                            float f = !obj2 && !this.enabled124 ? invoke5(this.ratio824) : 1.0F;
                            float f2 = obj2 ? 1.0F : this.compute90();
                            float f3 = !obj2 && this.enabled124 ? Mth.sin((float) Math.PI * Mth.clamp((obj5 - 0.22F) / 0.6F, 0.0F, 1.0F)) : 0.0F;
                            float f4 = obj2 ? 1.0F : (this.enabled124 ? invoke5((obj5 - 0.05F) / 0.35F) : f);
                            float f5 = obj2 ? 1.0F : (this.enabled124 ? invoke5((obj5 - 0.2F) / 0.45F) : f);
                            float f6 = Math.max(0.01F, avatarRenderState.scale);
                            float f7 = obj2 ? obj.riderScale : 1.0F;
                            float f8 = obj2 ? 8.0F : this.ratio796;
                            if (!obj2) {
                                float obj4 = avatarRenderState.bodyRot + Mth.wrapDegrees(this.ratio791 - avatarRenderState.bodyRot) * this.compute89();
                                float f9 = Mth.clamp(Mth.wrapDegrees(minecraft.player.getYHeadRot() - obj4), -75.0F, 75.0F) * (float) (Math.PI / 180.0);
                                playerModel.head.yRot = Mth.lerp(f, playerModel.head.yRot, f9);
                            }

                            float obj6 = obj2 ? 0.0F : 1.0F - this.compute88();
                            float f12 = obj2 ? 0.0F : this.compute86(this.ratio791) * obj6;
                            float f10 = obj2 ? 0.0F : this.compute85(this.ratio791) * obj6;
                            float f11 = obj2 ? 0.0F : compute80(obj, f6) * f2 + this.interpolate16();
                            process123(playerModel, obj, f8, f11, f7, f6, obj2, f, f2, f3, f4, f5, f12, f10);
                        } else {
                            if (!obj2) {
                                float obj3 = Mth.wrapDegrees(minecraft.player.getYHeadRot() - this.ratio791);
                                playerModel.head.yRot = Mth.clamp(obj3, -75.0F, 75.0F) * (float) (Math.PI / 180.0);
                            }

                            process124(playerModel, obj2 ? 0.0F : Mth.clamp(this.ratio828 * 0.008F, -0.04F, 0.04F));
                        }
                    }
                }
            }
        }
    }

    private void process126(PlayerModel playerModel, AvatarRenderState avatarRenderState) {
        RemoteVehicleTracker.Frame obj = this.remoteVehicleTracker1.frame(avatarRenderState.id);
        if (obj != null && obj.seated()) {
            VehicleModelFactory.Type obj2 = obj.type();
            float f = obj.mount();
            float f2 = obj2.motorcycle ? avatarRenderState.bodyRot + Mth.wrapDegrees(obj.yaw() - avatarRenderState.bodyRot) * invoke5(f / 0.3F) : obj.yaw();
            playerModel.head.yRot = Mth.clamp(Mth.wrapDegrees(avatarRenderState.bodyRot + avatarRenderState.yRot - f2), -75.0F, 75.0F) * (float) (Math.PI / 180.0);
            if (!obj2.motorcycle) {
                process124(playerModel, 0.0F);
            } else {
                float obj3 = Math.max(0.01F, avatarRenderState.scale);
                float f3 = invoke5((f - 0.45F) / 0.55F);
                float f4 = 1.0F - invoke5((f - 0.15F) / 0.6F);
                float f5 = Mth.sin((float) Math.PI * Mth.clamp((f - 0.22F) / 0.6F, 0.0F, 1.0F));
                Vec3 vec = obj.position().subtract(avatarRenderState.x, avatarRenderState.y, avatarRenderState.z);
                float f6 = (float)(vec.x * interpolate19(obj.yaw()) + vec.z * interpolate20(obj.yaw())) * f4;
                float f7 = (float)(-(vec.x * compute81(obj.yaw()) + vec.z * compute82(obj.yaw()))) * f4;
                process123(
                    playerModel,
                    obj2,
                    obj.steer(),
                    compute80(obj2, obj3) * f3 + invoke3(f),
                    1.0F,
                    obj3,
                    false,
                    1.0F,
                    f3,
                    f5,
                    invoke5((f - 0.05F) / 0.35F),
                    invoke5((f - 0.2F) / 0.45F),
                    f6,
                    f7
                );
            }
        }
    }

    private static void process123(
        PlayerModel playerModel,
        VehicleModelFactory.Type type,
        float f,
        float f2,
        float f3,
        float f4,
        boolean flag,
        float f5,
        float f6,
        float f7,
        float f8,
        float f9,
        float f10,
        float f11
    ) {
        float y = 0.45F * f6;
        float z = -2.1F * f6;
        playerModel.body.xRot = Mth.lerp(f5, playerModel.body.xRot, 0.22F * f6);
        playerModel.body.yRot = Mth.lerp(f5, playerModel.body.yRot, 0.0F);
        playerModel.body.zRot = Mth.lerp(f5, playerModel.body.zRot, -0.14F * f7);
        playerModel.body.y = playerModel.head.y = y;
        playerModel.body.z = playerModel.head.z = z;
        aimArmAtGrip(playerModel.leftArm, 1, type, f, f2, f3, f4, flag, y, z, f8, f6, f10, f11);
        aimArmAtGrip(playerModel.rightArm, -1, type, f, f2, f3, f4, flag, y, z, f9, f6, f10, f11);
        playerModel.leftLeg.xRot = Mth.lerp(f5, playerModel.leftLeg.xRot, -0.58F * f6 + 0.12F * f7);
        playerModel.leftLeg.yRot = Mth.lerp(f5, playerModel.leftLeg.yRot, -0.22F * f6);
        playerModel.leftLeg.zRot = Mth.lerp(f5, playerModel.leftLeg.zRot, -0.22F * f6 - 0.1F * f7);
        playerModel.rightLeg.xRot = Mth.lerp(f5, playerModel.rightLeg.xRot, -0.58F * f6 + 0.48F * f7);
        playerModel.rightLeg.yRot = Mth.lerp(f5, playerModel.rightLeg.yRot, 0.22F * f6);
        playerModel.rightLeg.zRot = Mth.lerp(f5, playerModel.rightLeg.zRot, 0.22F * f6 + 1.18F * f7);
    }

    private static void process124(PlayerModel playerModel, float f) {
        playerModel.body.xRot = -0.1F;
        playerModel.body.yRot = 0.0F;
        playerModel.body.zRot = 0.0F;
        playerModel.leftLeg.xRot = -1.42F - f;
        playerModel.rightLeg.xRot = -1.36F - f;
        playerModel.leftLeg.yRot = -0.14F;
        playerModel.rightLeg.yRot = 0.16F;
        playerModel.leftLeg.zRot = -0.06F;
        playerModel.rightLeg.zRot = 0.06F;
        playerModel.leftArm.xRot = 0.26F;
        playerModel.rightArm.xRot = 0.26F;
        playerModel.leftArm.yRot = 0.08F;
        playerModel.rightArm.yRot = -0.08F;
        playerModel.leftArm.zRot = -0.26F;
        playerModel.rightArm.zRot = 0.26F;
    }

    public static void aimArmAtGrip(
        ModelPart modelPart,
        int i,
        VehicleModelFactory.Type type,
        float f,
        float f2,
        float f3,
        float f4,
        boolean flag,
        float f5,
        float f6,
        float f7,
        float f8,
        float f9,
        float f10
    ) {
        float obj = f * (float) (Math.PI / 180.0);
        float f11 = Mth.cos(obj);
        float f12 = Mth.sin(obj);
        float f13 = i * type.handlebarHalfWidth * f11 + type.handlebarOffsetZ * f12;
        float f14 = type.steeringPivotY + type.handlebarOffsetY;
        float f15 = type.steeringPivotZ + (-i * type.handlebarHalfWidth * f12 + type.handlebarOffsetZ * f11);
        float f16;
        float f17;
        float f18;
        if (flag) {
            float obj2 = (0.88F - type.seatY / 16.0F * f3) * 16.0F;
            f16 = f13 * f3;
            f17 = obj2 + f14 * f3;
            f18 = (f15 - type.seatZ) * f3;
        } else {
            float obj4 = 1.0F / (0.9375F * f4);
            f16 = (f13 - f9 * 16.0F) * obj4;
            f17 = 24.0F + (f14 + f2 * 16.0F) * obj4;
            f18 = (f15 - type.seatZ * f8 + f10 * 16.0F) * obj4;
        }

        float obj5 = i * 5.0F;
        float f19 = 2.0F + f5;
        float f20 = f6;
        float f21 = f16 - obj5;
        float f22 = f17 - f19;
        float f23 = f18 - f6;
        float f24 = (float)Math.sqrt(f21 * f21 + f22 * f22 + f23 * f23);
        if (f24 > 1.0E-4F) {
            float obj3 = Mth.clamp(f24 - 9.0F, -1.6F, 1.6F);
            obj5 += f21 / f24 * obj3;
            f19 += f22 / f24 * obj3;
            f20 = f6 + f23 / f24 * obj3;
            f21 = f16 - obj5;
            f22 = f17 - f19;
            f23 = f18 - f20;
            f24 = (float)Math.sqrt(f21 * f21 + f22 * f22 + f23 * f23);
        }

        modelPart.x = Mth.lerp(f7, i * 5.0F, obj5);
        modelPart.y = Mth.lerp(f7, 2.0F, f19);
        modelPart.z = Mth.lerp(f7, 0.0F, f20);
        if (f24 > 1.0E-4F) {
            float obj6 = f21 / f24;
            float f25 = f22 / f24;
            float f26 = f23 / f24;
            float f27 = (float)Math.hypot(obj6, f25);
            modelPart.xRot = Mth.lerp(f7, modelPart.xRot, (float)Math.atan2(f26, f27));
            modelPart.yRot = Mth.lerp(f7, modelPart.yRot, 0.0F);
            modelPart.zRot = Mth.lerp(f7, modelPart.zRot, (float)Math.atan2(-obj6, f25));
        }
    }

    public Vec3 resolveVec32(float f, Vec3 vec, boolean flag) {
        if (this.type4 != null && this.enabled123 && !ModuleSuspension.isSuspended() && this.enabled136) {
            Minecraft minecraft = Minecraft.getInstance();
            LocalPlayer player = minecraft.player;
            if (player != null && minecraft.level != null) {
                Vec3 obj;
                if (this.type4.motorcycle) {
                    if (!this.check53()) {
                        return null;
                    }

                    obj = this.resolveVec33(player, f);
                    if (flag) {
                        obj = obj.scale(0.6);
                    }
                } else {
                    if (!this.enabled124) {
                        return null;
                    }

                    double obj2 = Mth.lerp(f, player.xo, player.getX());
                    double d = Mth.lerp(f, player.yo, player.getY());
                    double d2 = Mth.lerp(f, player.zo, player.getZ());
                    Vector3f vector3f = this.resolveVector3f(this.type4, 0.0F);
                    float f2 = 0.5859375F * this.ratio839;
                    obj = new Vec3(vector3f.x - obj2, vector3f.y - f2 - d, vector3f.z - d2);
                }

                double obj3 = obj.length();
                if (obj3 < 1.0E-4) {
                    return null;
                }

                BlockHitResult obj4 = minecraft.level
                    .clip(new ClipContext(vec, vec.add(obj.scale((obj3 + 0.15) / obj3)), Block.VISUAL, Fluid.NONE, player));
                return obj4.getType() == Type.MISS ? obj : obj.scale(Math.max(0.0, obj4.getLocation().distanceTo(vec) - 0.15) / obj3);
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    private Vec3 resolveVec33(LocalPlayer player, float f) {
        VehicleModelFactory.Type obj = this.type4;
        float f2 = this.compute88();
        float f3 = Mth.rotLerp(f, player.yBodyRotO, player.yBodyRot);
        float f4 = f3 + Mth.wrapDegrees(this.ratio791 - f3) * this.compute89();
        Vector3f vector3f = riderEyes(
            obj, this.ratio839, player.getEyeHeight(), f4, this.compute86(f4) * f2, this.compute85(f4) * f2, this.interpolate14(obj) * this.interpolate18(), this.compute87(obj, this.ratio839), this.compute90()
        );
        return new Vec3(vector3f.x, vector3f.y, vector3f.z);
    }

    private Vector3f resolveVector3f(VehicleModelFactory.Type type, float f) {
        return invoke2(type, f, this.ratio791, this.ratio827, this.ratio829, this.ratio831).add((float)this.coord15, (float)this.coord16, (float)this.coord17);
    }

    private static Vector3f invoke2(VehicleModelFactory.Type type, float f, float f2, float f3, float f4, float f5) {
        float obj = -type.frontWheelRadius / 16.0F;
        Matrix4f matrix4f = new Matrix4f();
        matrix4f.rotateY((180.0F - f2) * (float) (Math.PI / 180.0));
        matrix4f.scale(-1.0F, -1.0F, 1.0F);
        matrix4f.translate(0.0F, -f3, 0.0F);
        matrix4f.translate(0.0F, obj, 0.0F);
        matrix4f.rotateX(-f4 * (float) (Math.PI / 180.0));
        matrix4f.rotateZ(f5 * (float) (Math.PI / 180.0));
        matrix4f.translate(0.0F, -obj, 0.0F);
        Vector3f vector3f = new Vector3f(0.0F, type.seatY / 16.0F - f, type.seatZ / 16.0F);
        return matrix4f.transformPosition(vector3f);
    }

    private void update12(LocalPlayer player, ClientLevel level, VehicleModelFactory.Type type) {
        float obj = player.getYRot() * (float) (Math.PI / 180.0);
        float f = -Mth.sin(obj);
        float f2 = Mth.cos(obj);
        double d = type.motorcycle ? 2.2 : 3.8;
        this.coord15 = player.getX() + f * d;
        this.coord17 = player.getZ() + f2 * d;
        this.coord16 = compute84(level, this.coord15, player.getY(), this.coord17);
        this.ratio791 = Mth.wrapDegrees(player.getYRot() + 142.0F);
        this.ratio792 = 0.0F;
        this.enabled123 = true;
        this.enabled124 = false;
        this.ratio827 = this.ratio828 = this.ratio829 = this.ratio830 = this.ratio831 = this.ratio832 = this.ratio833 = 0.0F;
        this.enabled135 = false;
        this.ratio798 = this.ratio799 = this.ratio800 = this.ratio801 = this.ratio802 = this.ratio803 = 0.0F;
        this.ratio797 = type.motorcycle ? 7.5F : 0.0F;
        this.ratio796 = type.motorcycle ? 16.0F : 0.0F;
        this.ratio811 = 0.0F;
        this.enabled125 = false;
    }

    private static double compute84(ClientLevel level, double d, double d2, double d3) {
        double obj = compute83(level, d, d2, d3);
        return Double.isNaN(obj) ? d2 : obj;
    }

    private static double compute83(ClientLevel level, double d, double d2, double d3) {
        int obj = Mth.floor(d);
        int i = Mth.floor(d3);
        int i2 = Mth.floor(d2) + 2;

        for (int i3 = i2; i3 >= i2 - 6; i3--) {
            BlockPos blockPos = new BlockPos(obj, i3, i);
            VoxelShape collisionShape = level.getBlockState(blockPos).getCollisionShape(level, blockPos);
            if (!collisionShape.isEmpty()) {
                double obj2 = i3 + collisionShape.max(net.minecraft.core.Direction.Axis.Y);
                if (obj2 <= d2 + 1.5) {
                    return obj2;
                }
            }
        }

        return Double.NaN;
    }

    private boolean check52(LocalPlayer player, VehicleModelFactory.Type type) {
        Vec3 eyePosition = player.getEyePosition(1.0F);
        Vec3 lookAngle = player.getLookAngle();
        double d = eyePosition.x - this.coord15;
        double d2 = eyePosition.y - (this.coord16 + this.ratio827);
        double d3 = eyePosition.z - this.coord17;
        float f = this.ratio791 * (float) (Math.PI / 180.0);
        float f2 = Mth.sin(f);
        float f3 = Mth.cos(f);
        double d4 = d * f3 + d3 * f2;
        double d5 = d * f2 - d3 * f3;
        double d6 = lookAngle.x * f3 + lookAngle.z * f2;
        double d7 = lookAngle.x * f2 - lookAngle.z * f3;
        return intersectAABB(
            d4,
            d2,
            d5,
            d6,
            lookAngle.y,
            d7,
            -type.collisionHalfWidth - 0.28,
            -0.1,
            -type.collisionHalfLength - 0.28,
            type.collisionHalfWidth + 0.28,
            type.collisionHeight + 0.28,
            type.collisionHalfLength + 0.28,
            6.0
        );
    }

    public static boolean intersectAABB(
        double d,
        double d2,
        double d3,
        double d4,
        double d5,
        double d6,
        double d7,
        double d8,
        double d9,
        double d10,
        double d11,
        double d12,
        double d13
    ) {
        double obj = 0.0;
        double d14 = d13;
        double[] doubles = new double[]{d, d2, d3};
        double[] doubles2 = new double[]{d4, d5, d6};
        double[] doubles3 = new double[]{d7, d8, d9};
        double[] doubles4 = new double[]{d10, d11, d12};

        for (int i = 0; i < 3; i++) {
            if (Math.abs(doubles2[i]) < 1.0E-8) {
                if (doubles[i] < doubles3[i] || doubles[i] > doubles4[i]) {
                    return false;
                }
            } else {
                double obj2 = 1.0 / doubles2[i];
                double d15 = (doubles3[i] - doubles[i]) * obj2;
                double d16 = (doubles4[i] - doubles[i]) * obj2;
                if (d15 > d16) {
                    double obj3 = d15;
                    d15 = d16;
                    d16 = obj3;
                }

                obj = Math.max(obj, d15);
                d14 = Math.min(d14, d16);
                if (obj > d14) {
                    return false;
                }
            }
        }

        return d14 >= 0.0 && obj <= d13;
    }

    public static VehicleModelFactory.Type resolveType() {
        CosmeticManager.Item obj = CosmeticManager.INSTANCE.resolveItem(CosmeticManager.Slot.VEHICLE);
        return obj == null ? null : VehicleModelFactory.Type.fromId(obj.id());
    }

    public boolean check50() {
        return this.enabled124 && this.enabled123 && this.type4 != null && this.type4.motorcycle && !ModuleSuspension.isSuspended();
    }

    public boolean check51() {
        return this.enabled124 && this.type4 != null && !this.type4.motorcycle;
    }

    public boolean check49(int i) {
        RemoteVehicleTracker.Frame obj = this.remoteVehicleTracker1.frame(i);
        return obj != null && obj.type().motorcycle && obj.seated();
    }

    private void reset() {
        if (this.localSnapshot != null) {
            this.localSnapshot = null;
            VeylanceApiClient.process111();
        }

        this.type4 = null;
        this.enabled123 = false;
        this.enabled124 = false;
        this.enabled129 = false;
        this.enabled130 = this.enabled131 = this.enabled132 = this.enabled133 = false;
        this.motionPath = null;
        this.ratio824 = 0.0F;
        this.ratio821 = this.ratio822 = this.ratio823 = 0.0F;
        this.ratio820 = 1.0F;
        this.enabled134 = true;
        this.ratio792 = 0.0F;
        this.enabled136 = false;
        this.enabled137 = false;
        this.rig1 = null;
        this.enabled128 = false;
        this.ratio836 = 0.0F;
        this.ratio835 = 0.0F;
        this.enabled125 = this.enabled126 = false;
        VehicleEngineAudio.INSTANCE.stop();
    }

    private static float compute81(float f) {
        return -Mth.sin(f * (float) (Math.PI / 180.0));
    }

    private static float compute82(float f) {
        return Mth.cos(f * (float) (Math.PI / 180.0));
    }

    private static float interpolate19(float f) {
        return -Mth.cos(f * (float) (Math.PI / 180.0));
    }

    private static float interpolate20(float f) {
        return -Mth.sin(f * (float) (Math.PI / 180.0));
    }

    private static float interpolate15(float f, float f2) {
        return 1.0F - (float)Math.exp(-f * f2);
    }

    private static float invoke5(float f) {
        float obj = Mth.clamp(f, 0.0F, 1.0F);
        return obj * obj * (3.0F - 2.0F * obj);
    }

    private static float interpolate17(float f) {
        float obj = Mth.clamp(f, 0.0F, 1.0F);
        return 1.0F - (1.0F - obj) * (1.0F - obj) * (1.0F - obj);
    }

    private static double compute91(double d) {
        return d * d;
    }

    static {
        BikeRideController instance = new BikeRideController();
        INSTANCE = instance;
    }

    public record LocalSnapshot(VehicleState pose, long capturedAt) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, BikeRideController.LocalSnapshot.class, "pose;capturedAt", "1:pose\n1:capturedAt");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, BikeRideController.LocalSnapshot.class, "pose;capturedAt", "1:pose\n1:capturedAt");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, BikeRideController.LocalSnapshot.class, "pose;capturedAt", "1:pose\n1:capturedAt");
        }
    }
}
