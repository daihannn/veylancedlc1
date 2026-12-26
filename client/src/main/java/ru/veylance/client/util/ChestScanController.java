package ru.veylance.client.util;
import ru.veylance.client.module.misc.ChestTrackerModule;
import ru.veylance.client.module.combat.killaura.LookRotation;
import ru.veylance.client.hud.NotificationsHudWidget;
import ru.veylance.client.module.combat.killaura.RotationController;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult.Success;
import net.minecraft.world.InteractionResult.SwingSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity.AnimationStatus;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.VoxelShape;
import ru.veylance.mixin.LocalPlayerAccessor1;

public final class ChestScanController {
    private static final int count755 = 20;
    private static final int count756 = 15;
    private static final int count757 = 40;
    private static final int count758 = 2;
    private static final int count759 = 3;
    private static final int count760 = 3;
    private static final int count761 = 6000;
    private static final int count762 = 100;
    private static final int count763 = 4;
    private static final int count764 = 5;
    private static final int count765 = 3;
    private static final double coord179 = 0.35;
    private static final double coord180 = 0.1;
    private static final double coord181 = 0.8;
    private static final double coord182 = 1.0;
    private static final double coord183 = 0.12;
    private static final double coord184 = 0.35;
    private static final long stamp201 = 2000L;
    private static final long stamp202 = 150L;
    private final ChestTrackerModule module;
    private final List entries90;
    private ChestScanController.Phase phase;
    private Object state311;
    private Object state312;
    private double coord185;
    private int count766;
    private int count767;
    private int count768;
    private int count769;
    private long stamp203;
    private long stamp204;
    private Object state313;
    private Object state314;
    private int count770;
    private int count771;
    private boolean enabled229;
    private float ratio1288;
    private float ratio1289;
    private Object state315;
    private Object state316;
    private Object state317;
    private int count772;
    private int count773;
    private int count774;

    public ChestScanController(ChestTrackerModule chestTrackerModule) {
        this.entries90 = new ArrayList();
        this.phase = ChestScanController.Phase.IDLE;
        this.module = chestTrackerModule;
    }

    public boolean active() {
        return activeImpl(this);
    }

    public static boolean isScanBlock(BlockState state) {
        return isScanBlockImpl(state);
    }

    public void start(Minecraft mc, int i) {
        startImpl(this, mc, i);
    }

    public void stop(Minecraft mc, String str) {
        stopImpl(this, mc, str);
    }

    public void abort(Minecraft mc) {
        abortImpl(this, mc);
    }

    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    public static double turn(float f, float f2, float f3, float f4) {
        return turnImpl(f, f2, f3, f4);
    }

    public static List aimPoints(AABB box, Vec3 vec, boolean flag) {
        return (List)aimPointsImpl(box, vec, flag);
    }

    private static double lmb_findAim_0(float f, float f2, ChestScanController.Aim var2_arg) {
        Object obj = var2_arg;
        float f3 = ChestScanController.Aim.readYaw((ChestScanController.Aim)obj);
        float f4 = ChestScanController.Aim.readPitch((ChestScanController.Aim)obj);
        return turnImpl(f3, f4, f, f2);
        }

    private static double lmb_nearestInReach_0(Vec3 var0_arg, float f, float f2, ChestScanController.Target var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var3_arg;
        Object centerResult = ChestScanController.Target.centerImpl(obj2);
        return calcScalar2(LookRotation.between((Vec3)obj, (Vec3)centerResult), f, f2);
        }

    private boolean lmb_pick_0(ChestScanController.Target var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = ((ChestScanController)obj).state311;
        BlockPos pos = ((ChestScanController.Target)obj2).blockPos10;
        boolean scanBlock = isScanBlockImpl(((ClientLevel)obj3).getBlockState(pos));
        return !scanBlock;
        }

    private double lmb_collect_0(ChestScanController.Target var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        BlockPos pos = ((ChestScanController.Target)obj2).blockPos10;
        Object obj3 = ((ChestScanController)obj).state312;
        return pos.distToCenterSqr((Position)obj3);
        }

    private static ToDoubleFunction resolveToDoubleFunction20(ChestScanController chestScanController) {
        return makeReturn171(chestScanController);
    }

    private static Predicate<ChestScanController.Target> resolvePredicate88(ChestScanController chestScanController) {
        return makeReturn172(chestScanController);
    }

    private static ToDoubleFunction resolveToDoubleFunction21(Vec3 vec, float f, float f2) {
        return makeReturn173(vec, f, f2);
    }

    private static ToDoubleFunction resolveToDoubleFunction15(float f, float f2) {
        return makeReturn174(f, f2);
    }

    public static void abortImpl(Object instance, Object obj) {
        if (activeImpl(instance)) {
            execStep504(instance, obj);
        }
    }

    public static boolean activeImpl(Object instance) {
        ChestScanController.Phase phase = ((ChestScanController)instance).phase;
        ChestScanController.Phase idle = ChestScanController.Phase.IDLE;
        return phase != idle;
    }

    public static Object aimPointsImpl(Object obj, Object obj2, boolean flag) {
        Object obj3 = obj;
        Object obj4 = obj2;
        boolean flag2 = flag;
        double d = ((AABB)obj).getXsize() / 4.0;
        double d2 = Math.min(0.12, d);
        double d3 = ((AABB)obj).getYsize() / 4.0;
        double d4 = Math.min(0.12, d3);
        double d5 = ((AABB)obj).getZsize() / 4.0;
        double d6 = Math.min(0.12, d5);
        AABB box = ((AABB)obj).deflate(d2, d4, d6);
        double[] doubles;
        if (flag2) {
            doubles = new double[]{0.5};
        } else {
            doubles = new double[3];
            doubles[0] = 0.5;
            doubles[1] = 0.0;
            doubles[2] = 1.0;
        }

        ArrayList obj5 = new ArrayList();
        double x = ((Vec3)obj2).x;
        double minX = box.minX;
        double maxX = box.maxX;
        double d7 = Mth.clamp(x, minX, maxX);
        double y = ((Vec3)obj2).y;
        double minY = box.minY;
        double maxY = box.maxY;
        double d8 = Mth.clamp(y, minY, maxY);
        double z = ((Vec3)obj2).z;
        double minZ = box.minZ;
        double maxZ = box.maxZ;
        double d9 = Mth.clamp(z, minZ, maxZ);
        Vec3 vec3 = new Vec3(d7, d8, d9);
        obj5.add(vec3);
        double[] doubles2 = doubles;
        int length = Array.getLength(doubles);

        for (int i = 0; i < length; i++) {
            double obj6 = doubles2[i];
            double[] doubles3 = doubles;
            int length2 = Array.getLength(doubles);

            for (int i2 = 0; i2 < length2; i2++) {
                double obj7 = doubles3[i2];
                int i3 = obj6 != 0.5 ? (!Double.isNaN(obj6) && !Double.isNaN(0.5) ? Double.compare(obj6, 0.5) : -1) : 0;
                if (i3 != 0) {
                    int obj8 = obj7 != 0.5 ? (!Double.isNaN(obj7) && !Double.isNaN(0.5) ? Double.compare(obj7, 0.5) : -1) : 0;
                    if (obj8 == 0) {
                        continue;
                    }
                }

                int obj9 = obj6 != 0.5 ? (!Double.isNaN(obj6) && !Double.isNaN(0.5) ? Double.compare(obj6, 0.5) : -1) : 0;
                if (obj9 == 0) {
                    int obj10 = obj7 != 0.5 ? (!Double.isNaN(obj7) && !Double.isNaN(0.5) ? Double.compare(obj7, 0.5) : -1) : 0;
                    if (obj10 != 0) {
                        continue;
                    }
                }

                double minX2 = box.minX;
                double maxX2 = box.maxX;
                double d10 = Mth.lerp(obj6, minX2, maxX2);
                double minY2 = box.minY;
                double maxY2 = box.maxY;
                double d11 = Mth.lerp(obj6, minY2, maxY2);
                double minY3 = box.minY;
                double maxY3 = box.maxY;
                double d12 = Mth.lerp(obj7, minY3, maxY3);
                double minZ2 = box.minZ;
                double maxZ2 = box.maxZ;
                double d13 = Mth.lerp(obj7, minZ2, maxZ2);
                double x2 = ((Vec3)obj4).x;
                double minX3 = ((AABB)obj3).minX;
                int i4 = x2 != minX3 ? (!Double.isNaN(x2) && !Double.isNaN(minX3) ? Double.compare(x2, minX3) : 1) : 0;
                if (i4 < 0) {
                    double minX4 = box.minX;
                    Vec3 vec32 = new Vec3(minX4, d11, d13);
                    obj5.add(vec32);
                }

                double x3 = ((Vec3)obj4).x;
                double maxX3 = ((AABB)obj3).maxX;
                int i5 = x3 != maxX3 ? (!Double.isNaN(x3) && !Double.isNaN(maxX3) ? Double.compare(x3, maxX3) : -1) : 0;
                if (i5 > 0) {
                    double maxX4 = box.maxX;
                    Vec3 vec33 = new Vec3(maxX4, d11, d13);
                    obj5.add(vec33);
                }

                double y2 = ((Vec3)obj4).y;
                double minY4 = ((AABB)obj3).minY;
                int i6 = y2 != minY4 ? (!Double.isNaN(y2) && !Double.isNaN(minY4) ? Double.compare(y2, minY4) : 1) : 0;
                if (i6 < 0) {
                    double minY5 = box.minY;
                    Vec3 vec34 = new Vec3(d10, minY5, d13);
                    obj5.add(vec34);
                }

                double y3 = ((Vec3)obj4).y;
                double maxY4 = ((AABB)obj3).maxY;
                int i7 = y3 != maxY4 ? (!Double.isNaN(y3) && !Double.isNaN(maxY4) ? Double.compare(y3, maxY4) : -1) : 0;
                if (i7 > 0) {
                    double maxY5 = box.maxY;
                    Vec3 vec35 = new Vec3(d10, maxY5, d13);
                    obj5.add(vec35);
                }

                double z2 = ((Vec3)obj4).z;
                double minZ3 = ((AABB)obj3).minZ;
                int i8 = z2 != minZ3 ? (!Double.isNaN(z2) && !Double.isNaN(minZ3) ? Double.compare(z2, minZ3) : 1) : 0;
                if (i8 < 0) {
                    double minZ4 = box.minZ;
                    Vec3 vec36 = new Vec3(d10, d12, minZ4);
                    obj5.add(vec36);
                }

                double z3 = ((Vec3)obj4).z;
                double maxZ3 = ((AABB)obj3).maxZ;
                int i9 = z3 != maxZ3 ? (!Double.isNaN(z3) && !Double.isNaN(maxZ3) ? Double.compare(z3, maxZ3) : -1) : 0;
                if (i9 > 0) {
                    double maxZ4 = box.maxZ;
                    Vec3 vec37 = new Vec3(d10, d12, maxZ4);
                    obj5.add(vec37);
                }
            }
        }

        return obj5;

    }

    public static boolean isScanBlockImpl(Object obj) {
        Block block = ((BlockState)obj).getBlock();
        boolean flag = block instanceof ChestBlock;
        if (flag) {
            return true;
        }

        boolean obj2 = block instanceof BarrelBlock;
        return obj2 ? true : block instanceof ShulkerBoxBlock;
    }

    public static void startImpl(Object instance, Object obj, int i) {
        LocalPlayer player = ((Minecraft)obj).player;
        if (player != null && ((Minecraft)obj).level != null && !player.isSpectator()) {
            execStep754(instance);
            ClientLevel level = ((Minecraft)obj).level;
            ((ChestScanController)instance).state311 = level;
            Vec3 vec = player.position();
            ((ChestScanController)instance).state312 = vec;
            double d = i;
            ((ChestScanController)instance).coord185 = d;
            int i2 = calcNum126(instance);
            int i3 = ((ChestScanController)instance).entries90.size() + i2;
            ((ChestScanController)instance).count766 = i3;
            if (((ChestScanController)instance).entries90.isEmpty()) {
                int obj2 = ((ChestScanController)instance).count766;
                String str;
                if (obj2 == 0) {
                    str = "ChestTracker: рядом нет контейнеров";
                } else {
                    str = "ChestTracker: контейнеры рядом заблокированы блоками";
                }

                NotificationsHudWidget.push(str, "box");
                execStep754(instance);
            } else {
                long obj3 = System.currentTimeMillis();
                ((ChestScanController)instance).stamp203 = obj3;
                ChestScanController.Phase phase = ChestScanController.Phase.PICK;
                ((ChestScanController)instance).phase = phase;
                int i4 = ((ChestScanController)instance).count766;
                NotificationsHudWidget.push(("ChestTracker: осмотр, контейнеров рядом: " + i4), "box");
            }
        }
    }

    public static void stopImpl(Object instance, Object obj, Object obj2) {
        if (activeImpl(instance)) {
            int obj3 = ((ChestScanController)instance).count767;
            int i = ((ChestScanController)instance).count766;
            NotificationsHudWidget.push(("ChestTracker: " + obj2 + ", осмотрено " + obj3 + " из " + i), "box");
            execStep504(instance, obj);
        }
    }

    public static void tickImpl(Object instance, Object obj) {
        ChestScanController.Phase phase = ((ChestScanController)instance).phase;
        ChestScanController.Phase idle = ChestScanController.Phase.IDLE;
        if (phase != idle) {
            LocalPlayer player = ((Minecraft)obj).player;
            long l = System.currentTimeMillis();
            if (player != null) {
                ClientLevel level = ((Minecraft)obj).level;
                Object obj2 = ((ChestScanController)instance).state311;
                if (level == obj2 && ((Minecraft)obj).gameMode != null && player.isAlive()) {
                    long obj3 = ((ChestScanController)instance).stamp203;
                    if (Long.compare(l - obj3, 2000L) <= 0) {
                        ((ChestScanController)instance).stamp203 = l;
                        if (((Minecraft)obj).isPaused()) {
                            return;
                        }

                        int obj4 = ((ChestScanController)instance).count768 + 1;
                        ((ChestScanController)instance).count768 = obj4;
                        if (!((Minecraft)obj).options.keyUp.isDown()
                            && !((Minecraft)obj).options.keyDown.isDown()
                            && !((Minecraft)obj).options.keyLeft.isDown()
                            && !((Minecraft)obj).options.keyRight.isDown()) {
                            ChestScanController.Phase phase2 = ((ChestScanController)instance).phase;
                            ChestScanController.Phase opening = ChestScanController.Phase.OPENING;
                            if (phase2 != opening) {
                                ChestScanController.Phase phase3 = ((ChestScanController)instance).phase;
                                ChestScanController.Phase reading = ChestScanController.Phase.READING;
                                if (phase3 != reading) {
                                    if (evalCheck316(player)) {
                                        execStep95(instance);
                                    } else if (((Minecraft)obj).gui.screen() != null) {
                                        stopImpl(instance, obj, "осмотр остановлен");
                                        return;
                                    }
                                }
                            }

                            execStep803(instance, player);
                            int i = ((ChestScanController)instance).phase.ordinal();
                            switch (i) {
                                case 1:
                                    execStep381(instance, obj, player, l);
                                    break;
                                case 2:
                                    execStep273(instance, player);
                                    break;
                                case 3:
                                    execStep859(instance, obj, player, l);
                                    break;
                                case 4:
                                    execStep873(instance, player, l);
                                    break;
                                case 5:
                                    execStep437(instance, player, l);
                            }

                            return;
                        }

                        stopImpl(instance, obj, "осмотр остановлен");
                        return;
                    }
                }
            }

            abortImpl(instance, obj);
        }
    }

    public static double turnImpl(float f, float f2, float f3, float f4) {
        float obj = Math.abs(Mth.wrapDegrees(f - f3));
        float f5 = Math.abs(f2 - f4);
        return obj + f5;
    }

    public static double calcScalar2(Object obj, float f, float f2) {
        float yawResult = LookRotation.yawImpl(obj);
        float pitchResult = LookRotation.pitchImpl(obj);
        return turnImpl(yawResult, pitchResult, f, f2);
    }

    public static void execStep95(Object obj) {
        NavigationController.releasePathImpl(NavigationController.get(), obj);
        int i = ((ChestScanController)obj).count768 + 15;
        ((ChestScanController)obj).count774 = i;
        ChestScanController.Phase phase = ChestScanController.Phase.READING;
        ((ChestScanController)obj).phase = phase;
    }

    public static void execStep273(Object obj, Object obj2) {
        NavigationController obj3 = NavigationController.get();
        double d = ((LocalPlayer)obj2).blockInteractionRange();
        if (((LocalPlayer)obj2).onGround()) {
            double obj4 = d - 0.8;
            Object obj5 = resolveObject94(obj, obj2, obj4, true);
            if (obj5 != null) {
                NavigationController.releasePathImpl(obj3, obj);
                execStep382(obj, obj5);
                return;
            }
        }

        if (NavigationController.ownsPathImpl(obj3, obj)) {
            int obj6 = ((ChestScanController)obj).count768;
            int i = ((ChestScanController)obj).count772;
            if (obj6 > i) {
                NavigationController.releasePathImpl(obj3, obj);
                Object obj7 = ((ChestScanController.Target)((ChestScanController)obj).state316).state310;
                Object obj8 = ((ChestScanController)obj).state317;
                ((List)obj7).remove(obj8);
                ChestScanController.Phase phase = ChestScanController.Phase.PICK;
                ((ChestScanController)obj).phase = phase;
            }
        } else {
            boolean obj10;
            label51: {
                Vec3 obj9 = ((LocalPlayer)obj2).position();
                double x = obj9.x;
                double d2 = ((BlockPos)((ChestScanController)obj).state317).getX() + 0.5;
                double d3 = x - d2;
                double z = obj9.z;
                double d4 = ((BlockPos)((ChestScanController)obj).state317).getZ() + 0.5;
                double d5 = z - d4;
                double d6 = Math.hypot(d3, d5);
                int i2 = d6 != 0.9 ? (!Double.isNaN(d6) && !Double.isNaN(0.9) ? Double.compare(d6, 0.9) : 1) : 0;
                if (i2 < 0) {
                    double y = obj9.y;
                    double y2 = ((BlockPos)((ChestScanController)obj).state317).getY();
                    double d7 = Math.abs(y - y2);
                    int i3 = d7 != 1.3 ? (!Double.isNaN(d7) && !Double.isNaN(1.3) ? Double.compare(d7, 1.3) : 1) : 0;
                    if (i3 < 0) {
                        obj10 = true;
                        break label51;
                    }
                }

                obj10 = false;
            }

            label39: {
                if (obj10) {
                    Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
                    Object obj11 = ((ChestScanController)obj).state316;
                    double d8 = d - 0.35;
                    if (resolveObject202(obj, obj2, eyePosition, obj11, d8, 0.0F, 0.0F, 0, true) != null) {
                        break label39;
                    }
                }

                Object obj12 = ((ChestScanController.Target)((ChestScanController)obj).state316).state310;
                Object obj13 = ((ChestScanController)obj).state317;
                ((List)obj12).remove(obj13);
            }

            ChestScanController.Phase phase2 = ChestScanController.Phase.PICK;
            ((ChestScanController)obj).phase = phase2;
        }
    }

    public static void execStep381(Object obj, Object obj2, Object obj3, long l) {
        Object obj4 = obj;
        long l2 = ((ChestScanController)obj).stamp204;
        if (Long.compare(l, l2) < 0) {
            execStep806(obj, obj3);
        } else {
            List obj5 = ((ChestScanController)obj).entries90;
            Predicate pred = resolvePredicate88((ChestScanController)obj);
            obj5.removeIf(pred);
            if (((ChestScanController)obj).entries90.isEmpty()) {
                execStep466(obj, obj2);
            } else {
                double obj6 = ((LocalPlayer)obj3).blockInteractionRange() - 0.35;
                Object obj7 = resolveObject94(obj, obj3, obj6, false);
                if (obj7 != null) {
                    execStep382(obj, obj7);
                } else {
                    Iterator obj8 = ((ChestScanController)obj).entries90.iterator();

                    Object obj10;
                    do {
                        if (!obj8.hasNext()) {
                            label78: {
                                if (((ChestScanController)obj).state315 != null) {
                                    Object obj11 = NavigationCostField.resolveObject107(((ChestScanController)obj).state315);
                                    BlockPos pos = NavigationCostField.start((LocalPlayer)obj3);
                                    if (((BlockPos)obj11).equals(pos)) {
                                        break label78;
                                    }
                                }

                                double x = ((Vec3)((ChestScanController)obj).state312).x;
                                double z = ((Vec3)((ChestScanController)obj).state312).z;
                                double d = ((ChestScanController)obj).coord185 + 4.0 + 2.0;
                                NavigationCostField navigationCostField = new NavigationCostField((LocalPlayer)obj3, x, z, d);
                                ((ChestScanController)obj).state315 = navigationCostField;
                            }

                            if (!NavigationCostField.advanceImpl(((ChestScanController)obj).state315, 6000)) {
                                return;
                            }

                            ChestScanController.Target obj12 = null;
                            BlockPos pos2 = null;
                            float maxValue = Float.MAX_VALUE;

                            for (Object obj13 : ((ChestScanController)obj).entries90) {
                                ChestScanController.Target obj14 = (ChestScanController.Target)obj13;

                                for (Object obj15 : (List)obj14.state310) {
                                    BlockPos obj16 = (BlockPos)obj15;
                                    float costResult = NavigationCostField.costImpl(((ChestScanController)obj4).state315, obj16);
                                    int i = costResult != maxValue
                                        ? (!Float.isNaN(costResult) && !Float.isNaN(maxValue) ? Float.compare(costResult, maxValue) : 1)
                                        : 0;
                                    if (i < 0) {
                                        maxValue = costResult;
                                        obj12 = obj14;
                                        pos2 = obj16;
                                    }
                                }
                            }

                            if (obj12 == null) {
                                execStep466(obj4, obj2);
                                return;
                            }

                            if (RotationController.check280((LocalPlayer)obj3)) {
                                execStep826(obj4, obj3);
                                int i2 = ((ChestScanController)obj4).count769 + 1;
                                ((ChestScanController)obj4).count769 = i2;
                                if (i2 > 100) {
                                    stopImpl(obj4, obj2, "ротация занята другим модулем");
                                }

                                return;
                            }

                            if (!NavigationController.requestPathImpl(NavigationController.get(), obj4, pos2, 0.5)) {
                                int obj17 = ((ChestScanController)obj4).count769 + 1;
                                ((ChestScanController)obj4).count769 = obj17;
                                if (obj17 > 100) {
                                    stopImpl(obj4, obj2, "навигатор занят");
                                }

                                return;
                            }

                            ((ChestScanController)obj4).count769 = 0;
                            ((ChestScanController)obj4).state315 = null;
                            ((ChestScanController)obj4).state316 = obj12;
                            ((ChestScanController)obj4).state317 = pos2;
                            int i3 = ((ChestScanController)obj4).count768;
                            int i4 = Math.round(maxValue * 2.5F);
                            int i5 = i3 + i4 + 80;
                            ((ChestScanController)obj4).count772 = i5;
                            ChestScanController.Phase phase = ChestScanController.Phase.WALK;
                            ((ChestScanController)obj4).phase = phase;
                            return;
                        }

                        Object obj9 = obj8.next();
                        obj10 = ((ChestScanController.Target)obj9).state310;
                    } while (obj10 != null);
                }
            }
        }
    }

    public static void execStep437(Object obj, Object obj2, long l) {
        execStep806(obj, obj2);
        if (!evalCheck316(obj2)) {
            Object obj3 = ((ChestScanController)obj).state313;
            execStep630(obj, obj3, l);
        } else {
            int containerId = ((LocalPlayer)obj2).containerMenu.containerId;
            boolean flag = ChestTrackerModule.scanCapturedImpl(((ChestScanController)obj).module, containerId);
            if (!flag || !ChestTrackerModule.scanSyncedImpl(((ChestScanController)obj).module, containerId)) {
                int obj4 = ((ChestScanController)obj).count768;
                int i = ((ChestScanController)obj).count774;
                if (obj4 <= i) {
                    return;
                }
            }

            Object obj5;
            if (flag) {
                obj5 = ChestTrackerModule.scanCapturedPrimaryImpl(((ChestScanController)obj).module);
            } else {
                obj5 = null;
            }

            ((LocalPlayer)obj2).closeContainer();
            ChestScanController.Target target = null;
            if (obj5 != null) {
                for (Object obj6 : ((ChestScanController)obj).entries90) {
                    ChestScanController.Target obj7 = (ChestScanController.Target)obj6;
                    if (ChestScanController.Target.containsImpl(obj7, obj5)) {
                        target = obj7;
                        break;
                    }
                }
            }

            if (target == null) {
                Object obj8 = ((ChestScanController)obj).state313;
                execStep630(obj, obj8, l);
            } else {
                ((ChestScanController)obj).entries90.remove(target);
                int i2 = ((ChestScanController)obj).count767 + 1;
                ((ChestScanController)obj).count767 = i2;
                ((ChestScanController)obj).state314 = null;
                ((ChestScanController)obj).state313 = null;
                long scanDelayMsResult = ChestTrackerModule.scanDelayMsImpl(((ChestScanController)obj).module);
                long l2 = l + scanDelayMsResult;
                ((ChestScanController)obj).stamp204 = l2;
                ChestScanController.Phase phase = ChestScanController.Phase.PICK;
                ((ChestScanController)obj).phase = phase;
            }
        }
    }

    public static void execStep504(Object obj, Object obj2) {
        NavigationController.releasePathImpl(NavigationController.get(), obj);
        LocalPlayer player = ((Minecraft)obj2).player;
        execStep826(obj, player);
        execStep754(obj);
        ChestTrackerModule.onScanEndedImpl(((ChestScanController)obj).module);
    }

    public static int calcNum126(Object obj) {
        Object obj2 = obj;
        int i = (int)Math.ceil(((ChestScanController)obj).coord185);
        BlockPos pos = BlockPos.containing((Position)((ChestScanController)obj).state312);
        HashSet set = new HashSet();
        int i2 = 0;
        int i3 = -i;
        int i4 = -i;
        int i5 = -i;
        BlockPos pos2 = pos.offset(i3, i4, i5);
        BlockPos pos3 = pos.offset(i, i, i);

        for (Object obj3 : BlockPos.betweenClosed(pos2, pos3)) {
            BlockPos obj4 = (BlockPos)obj3;
            Object obj5 = ((ChestScanController)obj2).state312;
            double d = obj4.distToCenterSqr((Position)obj5);
            double d2 = ((ChestScanController)obj2).coord185;
            double d3 = ((ChestScanController)obj2).coord185;
            double d4 = d2 * d3;
            int i6 = d != d4 ? (!Double.isNaN(d) && !Double.isNaN(d4) ? Double.compare(d, d4) : -1) : 0;
            if (i6 <= 0 && isScanBlockImpl(((ClientLevel)((ChestScanController)obj2).state311).getBlockState(obj4))) {
                BlockPos[] obj6 = ChestTrackerModule.canonicalBounds((ClientLevel)((ChestScanController)obj2).state311, obj4);
                Object obj7 = obj6[0];
                if (set.add(obj7)) {
                    Object obj8 = obj6[0];
                    Object obj9 = obj6[1];
                    ChestScanController.Target target = new ChestScanController.Target((BlockPos)obj8, (BlockPos)obj9);
                    if (evalCheck395(obj2, target)) {
                        i2++;
                    } else {
                        ((ChestScanController)obj2).entries90.add(target);
                    }
                }
            }
        }

        List obj10 = ((ChestScanController)obj2).entries90;
        Comparator comparator = Comparator.comparingDouble(resolveToDoubleFunction20((ChestScanController)obj2));
        obj10.sort(comparator);
        return i2;
    }

    public static boolean evalCheck316(Object obj) {
        AbstractContainerMenu containerMenu = ((LocalPlayer)obj).containerMenu;
        return ChestTrackerModule.isTrackableMenu(containerMenu) && containerMenu.containerId > 0;
    }

    public static void execStep754(Object obj) {
        ((ChestScanController)obj).entries90.clear();
        ChestScanController.Phase phase = ChestScanController.Phase.IDLE;
        ((ChestScanController)obj).phase = phase;
        ((ChestScanController)obj).state311 = null;
        ((ChestScanController)obj).state312 = null;
        ((ChestScanController)obj).count771 = 0;
        ((ChestScanController)obj).count770 = 0;
        ((ChestScanController)obj).count769 = 0;
        ((ChestScanController)obj).count768 = 0;
        ((ChestScanController)obj).count767 = 0;
        ((ChestScanController)obj).count766 = 0;
        ((ChestScanController)obj).stamp204 = 0L;
        ((ChestScanController)obj).state316 = null;
        ((ChestScanController)obj).state313 = null;
        ((ChestScanController)obj).state314 = null;
        ((ChestScanController)obj).enabled229 = false;
        ((ChestScanController)obj).state315 = null;
        ((ChestScanController)obj).state317 = null;
    }

    public static void execStep803(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        int i = 3;

        for (Object obj5 : ((ChestScanController)obj).entries90) {
            ChestScanController.Target obj6 = (ChestScanController.Target)obj5;
            if (obj6.state310 == null) {
                Object obj7 = resolveObject169(obj3, obj4, obj6);
                obj6.state310 = obj7;
                if (--i <= 0) {
                    return;
                }
            }
        }
    }

    public static void execStep859(Object obj, Object obj2, Object obj3, long l) {
        Object obj4 = ((ChestScanController)obj).state313;
        if (obj4 != null && ((ChestScanController)obj).entries90.contains(obj4)) {
            Vec3 obj5;
            double d;
            label45: {
                d = ((LocalPlayer)obj3).blockInteractionRange();
                obj5 = ((LocalPlayer)obj3).getEyePosition();
                if (((ChestScanController)obj).state314 != null) {
                    Vec3 obj6 = ChestScanController.Aim.readPoint2((ChestScanController.Aim)((ChestScanController)obj).state314);
                    double d2 = d - 0.35;
                    if (evalCheck58(obj, obj3, obj5, obj6, obj4, d2)) {
                        break label45;
                    }
                }

                double obj7 = d - 0.35;
                float f = calcScalar(obj3);
                float f2 = calcScalar71(obj3);
                int i = ((ChestScanController)obj).count771;
                Object obj8 = resolveObject202(obj, obj3, obj5, obj4, obj7, f, f2, i, false);
                ((ChestScanController)obj).state314 = obj8;
            }

            if (((ChestScanController)obj).state314 != null) {
                int obj9 = ((ChestScanController)obj).count770 + 1;
                ((ChestScanController)obj).count770 = obj9;
                if (obj9 <= 40) {
                    Vec3 obj10 = ChestScanController.Aim.readPoint2((ChestScanController.Aim)((ChestScanController)obj).state314);
                    LookRotation lookRotation = LookRotation.between(obj5, obj10);
                    float yawResult = LookRotation.yawImpl(lookRotation);
                    float pitchResult = LookRotation.pitchImpl(lookRotation);
                    execStep659(obj, obj3, yawResult, pitchResult);
                    long l2 = ((ChestScanController)obj).stamp204;
                    if (Long.compare(l, l2) >= 0 && !((LocalPlayer)obj3).isSecondaryUseActive()) {
                        double obj11 = d - 0.1;
                        Object obj12 = resolveObject233(obj, obj3, obj11);
                        if (obj12 != null) {
                            BlockPos blockPos = ((BlockHitResult)obj12).getBlockPos();
                            if (ChestScanController.Target.containsImpl(obj4, blockPos)) {
                                MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                                InteractionHand mainHand = InteractionHand.MAIN_HAND;
                                InteractionResult interactionResult = gameMode.useItemOn((LocalPlayer)obj3, mainHand, (BlockHitResult)obj12);
                                boolean flag = interactionResult instanceof Success;
                                if (flag) {
                                    SwingSource obj13 = ((Success)interactionResult).swingSource();
                                    SwingSource predicted = SwingSource.PREDICTED;
                                    if (obj13 == predicted) {
                                        InteractionHand mainHand2 = InteractionHand.MAIN_HAND;
                                        SwingAnimation interactAnimation = ((LocalPlayer)obj3).getMainHandItem().getInteractAnimation();
                                        ((LocalPlayer)obj3).swing(mainHand2, interactAnimation, false);
                                    }

                                    int obj14 = ((ChestScanController)obj).count768 + 20;
                                    ((ChestScanController)obj).count773 = obj14;
                                    ChestScanController.Phase phase = ChestScanController.Phase.OPENING;
                                    ((ChestScanController)obj).phase = phase;
                                    return;
                                }

                                execStep630(obj, obj4, l);
                                return;
                            }
                        }

                        return;
                    }

                    return;
                }
            }

            ((ChestScanController)obj).state314 = null;
            ((ChestScanController)obj).state313 = null;
            int i2 = ((ChestScanController.Target)obj4).count754 + 1;
            ((ChestScanController.Target)obj4).count754 = i2;
            if (i2 >= 3) {
                ((ChestScanController)obj).entries90.remove(obj4);
            }

            ChestScanController.Phase phase2 = ChestScanController.Phase.PICK;
            ((ChestScanController)obj).phase = phase2;
        } else {
            ChestScanController.Phase phase3 = ChestScanController.Phase.PICK;
            ((ChestScanController)obj).phase = phase3;
        }
    }

    public static void execStep873(Object obj, Object obj2, long l) {
        execStep806(obj, obj2);
        if (evalCheck316(obj2)) {
            execStep95(obj);
            execStep437(obj, obj2, l);
        } else {
            int obj3 = ((ChestScanController)obj).count768;
            int i = ((ChestScanController)obj).count773;
            if (obj3 > i) {
                Object obj4 = ((ChestScanController)obj).state313;
                execStep630(obj, obj4, l);
            }
        }
    }

    public static float calcScalar(Object obj) {
        return ((LocalPlayerAccessor1)obj).veylance$lastSentYaw();
    }

    public static Object resolveObject94(Object obj, Object obj2, double d, boolean flag) {
        Object obj3 = obj;
        Object obj4 = obj2;
        double d2 = d;
        boolean flag2 = flag;
        Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
        float f = calcScalar(obj2);
        float f2 = calcScalar71(obj2);
        ArrayList list = new ArrayList();

        for (Object obj5 : ((ChestScanController)obj).entries90) {
            ChestScanController.Target obj6 = (ChestScanController.Target)obj5;
            if (!flag2 || obj6.count754 <= 0 && obj6.count753 <= 0) {
                double distanceSqrResult = ChestScanController.Target.distanceSqrImpl(obj6, eyePosition);
                double d3 = d2 * d2;
                int i = distanceSqrResult != d3
                    ? (!Double.isNaN(distanceSqrResult) && !Double.isNaN(d3) ? Double.compare(distanceSqrResult, d3) : 1)
                    : 0;
                if (i <= 0) {
                    list.add(obj6);
                }
            }
        }

        Comparator obj7 = Comparator.comparingDouble(resolveToDoubleFunction21(eyePosition, f, f2));
        list.sort(obj7);

        for (Object obj8 : list) {
            ChestScanController.Target obj9 = (ChestScanController.Target)obj8;
            Object obj10 = resolveObject202(obj3, obj4, eyePosition, obj9, d2, f, f2, 0, false);
            if (obj10 != null) {
                ((ChestScanController)obj3).state314 = obj10;
                return obj9;
            }
        }

        return null;
    }

    public static boolean evalCheck58(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, double d) {
        Vec3 obj6 = ((Vec3)obj4).subtract((Vec3)obj3);
        double d2 = obj6.length();
        int i = d2 != 1.0E-4 ? (!Double.isNaN(d2) && !Double.isNaN(1.0E-4) ? Double.compare(d2, 1.0E-4) : 1) : 0;
        if (i >= 0) {
            int obj7 = d2 != d ? (!Double.isNaN(d2) && !Double.isNaN(d) ? Double.compare(d2, d) : -1) : 0;
            if (obj7 <= 0) {
                double obj8 = (d2 + 0.35) / d2;
                Vec3 vec = obj6.scale(obj8);
                Vec3 vec2 = ((Vec3)obj3).add(vec);
                Object obj9 = ((ChestScanController)obj).state311;
                net.minecraft.world.level.ClipContext.Block outline = net.minecraft.world.level.ClipContext.Block.OUTLINE;
                Fluid none = Fluid.NONE;
                ClipContext clipContext = new ClipContext((Vec3)obj3, vec2, outline, none, (Entity)obj2);
                BlockHitResult blockHitResult = ((ClientLevel)obj9).clip(clipContext);
                Type type = blockHitResult.getType();
                Type block = Type.BLOCK;
                if (type != block) {
                    return false;
                }

                BlockPos blockPos = blockHitResult.getBlockPos();
                if (!ChestScanController.Target.containsImpl(obj5, blockPos)) {
                    return false;
                }

                double obj10 = blockHitResult.getLocation().distanceToSqr((Vec3)obj3);
                double d3 = d * d;
                int i2 = obj10 != d3 ? (!Double.isNaN(obj10) && !Double.isNaN(d3) ? Double.compare(obj10, d3) : 1) : 0;
                return i2 <= 0;
            }
        }

        return false;
    }

    public static Object resolveObject169(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        double d = ((LocalPlayer)obj2).blockInteractionRange() - 1.0;
        Pose standing = Pose.STANDING;
        double eyeHeight = ((LocalPlayer)obj2).getEyeHeight(standing);
        BlockPos pos = ((ChestScanController.Target)obj3).blockPos10;
        BlockPos pos2 = ((ChestScanController.Target)obj3).blockPos11;
        BlockPos pos3;
        if (pos2 == null) {
            pos3 = pos;
        } else {
            pos3 = ((ChestScanController.Target)obj3).blockPos11;
        }

        int y = pos.getY();
        int y2 = pos3.getY();
        int i = Math.min(y, y2);
        ArrayList list = new ArrayList();
        Object obj7 = ((ChestScanController)obj).state311;
        int x = pos.getX();
        int x2 = pos3.getX();
        int i2 = Math.min(x, x2) - 4;
        int i3 = i - 5;
        int z = pos.getZ();
        int z2 = pos3.getZ();
        int i4 = Math.min(z, z2) - 4;
        int x3 = pos.getX();
        int x4 = pos3.getX();
        int i5 = Math.max(x3, x4) + 4;
        int i6 = i + 3;
        int z3 = pos.getZ();
        int z4 = pos3.getZ();
        int i7 = Math.max(z3, z4) + 4;

        for (Object obj8 : NavigationCostField.resolveList25((Level)obj7, i2, i3, i4, i5, i6, i7)) {
            BlockPos obj9 = (BlockPos)obj8;
            double d2 = obj9.getX() + 0.5;
            double d3 = obj9.getY() + eyeHeight;
            double d4 = obj9.getZ() + 0.5;
            Vec3 vec3 = new Vec3(d2, d3, d4);
            if (resolveObject202(obj4, obj5, vec3, obj6, d, 0.0F, 0.0F, 0, true) != null) {
                list.add(obj9);
            }
        }

        return list;
    }

    public static Object resolveObject202(Object obj, Object obj2, Object obj3, Object obj4, double d, float f, float f2, int i, boolean flag) {
        Object obj5 = obj;
        Object obj6 = obj2;
        Object obj7 = obj3;
        Object obj8 = obj4;
        double d2 = d;
        boolean flag2 = flag;
        boolean flag3 = flag;
        ArrayList list = new ArrayList();
        Object blocksResult = ChestScanController.Target.blocksImpl(obj4);
        int length = Array.getLength(blocksResult);

        for (int i2 = 0; i2 < length; i2++) {
            Object obj9 = ((Object[])blocksResult)[i2];
            BlockState blockState = ((ClientLevel)((ChestScanController)obj5).state311).getBlockState((BlockPos)obj9);
            Object obj10 = ((ChestScanController)obj5).state311;
            VoxelShape shape = blockState.getShape((BlockGetter)obj10, (BlockPos)obj9);
            if (!shape.isEmpty()) {
                AABB obj11 = shape.bounds().move((BlockPos)obj9);
                double d3 = obj11.distanceToSqr((Vec3)obj7);
                double d4 = d2 * d2;
                int i3 = d3 != d4 ? (!Double.isNaN(d3) && !Double.isNaN(d4) ? Double.compare(d3, d4) : -1) : 0;
                if (i3 <= 0) {
                    for (Object obj12 : (List)aimPointsImpl(obj11, obj7, flag2)) {
                        Vec3 obj13 = (Vec3)obj12;
                        if (evalCheck58(obj5, obj6, obj7, obj13, obj8, d2)) {
                            LookRotation obj14 = LookRotation.between((Vec3)obj7, obj13);
                            float yawResult = LookRotation.yawImpl(obj14);
                            float pitchResult = LookRotation.pitchImpl(obj14);
                            ChestScanController.Aim aim = new ChestScanController.Aim(obj13, yawResult, pitchResult);
                            if (flag3) {
                                return aim;
                            }

                            list.add(aim);
                        }
                    }
                }
            }
        }

        if (list.isEmpty()) {
            return null;
        }

        Comparator obj15 = Comparator.comparingDouble(resolveToDoubleFunction15(f, f2));
        list.sort(obj15);
        int i4 = list.size();
        int i5 = i % i4;
        Object obj16 = list.get(i5);
        return (ChestScanController.Aim)obj16;

    }

    public static Object resolveObject233(Object obj, Object obj2, double d) {
        Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
        float f = calcScalar71(obj2);
        float f2 = calcScalar(obj2);
        Vec3 vec = Vec3.directionFromRotation(f, f2).scale(d);
        Vec3 vec2 = eyePosition.add(vec);
        Object obj3 = ((ChestScanController)obj).state311;
        net.minecraft.world.level.ClipContext.Block outline = net.minecraft.world.level.ClipContext.Block.OUTLINE;
        Fluid none = Fluid.NONE;
        ClipContext clipContext = new ClipContext(eyePosition, vec2, outline, none, (Entity)obj2);
        BlockHitResult blockHitResult = ((ClientLevel)obj3).clip(clipContext);
        Type type = blockHitResult.getType();
        Type block = Type.BLOCK;
        if (type != block) {
            blockHitResult = null;
        }

        return blockHitResult;
    }

    public static void execStep382(Object obj, Object obj2) {
        ((ChestScanController)obj).state313 = obj2;
        ((ChestScanController)obj).count770 = 0;
        int i = ((ChestScanController.Target)obj2).count754;
        ((ChestScanController)obj).count771 = i;
        if (((ChestScanController)obj).count771 > 0) {
            ((ChestScanController)obj).state314 = null;
        }

        ((ChestScanController)obj).count769 = 0;
        ChestScanController.Phase phase = ChestScanController.Phase.AIM;
        ((ChestScanController)obj).phase = phase;
    }

    public static void execStep466(Object obj, Object obj2) {
        int obj3 = ((ChestScanController)obj).count766;
        int i = ((ChestScanController)obj).count767;
        int i2 = obj3 - i;
        int i3 = ((ChestScanController)obj).count767;
        int i4 = ((ChestScanController)obj).count766;
        String str;
        if (i2 > 0) {
            str = (", недоступно " + i2);
        } else {
            str = "";
        }

        NotificationsHudWidget.push(("ChestTracker: осмотрено " + i3 + " из " + i4 + str), "box");
        execStep504(obj, obj2);
    }

    public static float calcScalar71(Object obj) {
        return ((LocalPlayerAccessor1)obj).veylance$lastSentPitch();
    }

    public static void execStep630(Object obj, Object obj2, long l) {
        ((ChestScanController)obj).state314 = null;
        ((ChestScanController)obj).state313 = null;
        if (obj2 != null) {
            int obj3 = ((ChestScanController.Target)obj2).count753 + 1;
            ((ChestScanController.Target)obj2).count753 = obj3;
            if (obj3 >= 2) {
                ((ChestScanController)obj).entries90.remove(obj2);
            }
        }

        long obj4 = l + 150L;
        ((ChestScanController)obj).stamp204 = obj4;
        ChestScanController.Phase phase = ChestScanController.Phase.PICK;
        ((ChestScanController)obj).phase = phase;
    }

    public static void execStep659(Object obj, Object obj2, float f, float f2) {
        ((ChestScanController)obj).ratio1288 = f;
        ((ChestScanController)obj).ratio1289 = f2;
        ((ChestScanController)obj).enabled229 = true;
        RotationController.update174((LocalPlayer)obj2, f, f2, 2);
    }

    public static void execStep806(Object obj, Object obj2) {
        if (((ChestScanController)obj).enabled229) {
            float obj3 = ((ChestScanController)obj).ratio1288;
            float f = ((ChestScanController)obj).ratio1289;
            RotationController.update174((LocalPlayer)obj2, obj3, f, 2);
        }
    }

    public static void execStep826(Object obj, Object obj2) {
        if (((ChestScanController)obj).enabled229 && obj2 != null) {
            RotationController.update175((LocalPlayer)obj2);
        }

        ((ChestScanController)obj).enabled229 = false;
    }

    public static boolean evalCheck395(Object obj, Object obj2) {
        Object obj3 = obj;
        Object blocksResult = ChestScanController.Target.blocksImpl(obj2);
        int length = Array.getLength(blocksResult);

        for (int i = 0; i < length; i++) {
            Object obj4 = ((Object[])blocksResult)[i];
            BlockState blockState = ((ClientLevel)((ChestScanController)obj3).state311).getBlockState((BlockPos)obj4);
            boolean flag = blockState.getBlock() instanceof ChestBlock;
            if (flag) {
                if (ChestBlock.isChestBlockedAt((LevelAccessor)((ChestScanController)obj3).state311, (BlockPos)obj4)) {
                    return true;
                }
            } else {
                boolean obj5 = blockState.getBlock() instanceof ShulkerBoxBlock;
                if (obj5) {
                    boolean obj6;
                    label35: {
                        BlockEntity blockEntity = ((ClientLevel)((ChestScanController)obj3).state311).getBlockEntity((BlockPos)obj4);
                        boolean flag2 = blockEntity instanceof ShulkerBoxBlockEntity;
                        if (flag2) {
                            AnimationStatus animationStatus = ((ShulkerBoxBlockEntity)blockEntity).getAnimationStatus();
                            AnimationStatus closed = AnimationStatus.CLOSED;
                            if (animationStatus != closed) {
                                obj6 = true;
                                break label35;
                            }
                        }

                        obj6 = false;
                    }

                    EnumProperty facing = ShulkerBoxBlock.FACING;
                    Comparable comparable = blockState.getValue(facing);
                    Direction direction = (Direction)comparable;
                    Vec3 vec = Vec3.atBottomCenterOf((Vec3i)obj4);
                    AABB box = Shulker.getProgressDeltaAabb(1.0F, direction, 0.0F, 0.5F, vec).deflate(1.0E-6);
                    if (!obj6 && !((ClientLevel)((ChestScanController)obj3).state311).noCollision(box)) {
                        return true;
                    }
                }
            }
        }

        return false;

    }

    public static ToDoubleFunction makeReturn171(ChestScanController chestScanController) {
        return (_p0) -> ChestScanController.readValue407(chestScanController, (ChestScanController.Target)_p0);
    }

    public static Predicate<ChestScanController.Target> makeReturn172(ChestScanController chestScanController) {
        return (_p0) -> ChestScanController.readValue408(chestScanController, (ChestScanController.Target)_p0);
    }

    public static ToDoubleFunction makeReturn173(Vec3 vec, float f, float f2) {
        return (_p0) -> ChestScanController.readValue409(vec, f, f2, (ChestScanController.Target)_p0);
    }

    public static ToDoubleFunction makeReturn174(float f, float f2) {
        return (_p0) -> ChestScanController.readValue411(f, f2, (ChestScanController.Aim)_p0);
    }

    public static double readValue407(ChestScanController chestScanController, ChestScanController.Target target) {
        return chestScanController.lmb_collect_0(target);
    }

    public static boolean readValue408(ChestScanController chestScanController, ChestScanController.Target target) {
        return chestScanController.lmb_pick_0(target);
    }

    public static double readValue409(Vec3 vec, float f, float f2, ChestScanController.Target target) {
        return lmb_nearestInReach_0(vec, f, f2, target);
    }

    public static double readValue411(float f, float f2, ChestScanController.Aim aim) {
        return lmb_findAim_0(f, f2, aim);
    }

    public record Aim(Vec3 point, float yaw, float pitch) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText133((ChestScanController.Aim)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum190((ChestScanController.Aim)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public Vec3 point() {
            return (Vec3)pointImpl(this);
        }

        public float yaw() {
            return yawImpl(this);
        }

        public float pitch() {
            return pitchImpl(this);
        }

        private static String buildText133(ChestScanController.Aim aim) {
            return RecordSupport.toString(aim, ChestScanController.Aim.class, "point;yaw;pitch", "1:point\n1:yaw\n1:pitch");
        }

        private static int calcNum190(ChestScanController.Aim aim) {
            return RecordSupport.hashCode(aim, ChestScanController.Aim.class, "point;yaw;pitch", "1:point\n1:yaw\n1:pitch");
        }

        private static boolean evalCheck471(ChestScanController.Aim aim, Object obj) {
            return RecordSupport.equals(aim, obj, ChestScanController.Aim.class, "point;yaw;pitch", "1:point\n1:yaw\n1:pitch");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck471((ChestScanController.Aim)instance, obj);
        }

        public static float pitchImpl(Object instance) {
            return ((ChestScanController.Aim)instance).pitch;
        }

        public static Object pointImpl(Object instance) {
            return ((ChestScanController.Aim)instance).point;
        }

        public static float yawImpl(Object instance) {
            return ((ChestScanController.Aim)instance).yaw;
        }

        public static float readYaw(ChestScanController.Aim aim) {
            return aim.yaw;
        }

        public static float readPitch(ChestScanController.Aim aim) {
            return aim.pitch;
        }

        public static Vec3 readPoint2(ChestScanController.Aim aim) {
            return aim.point;
        }
    }

    public enum Phase {
        IDLE,
        PICK,
        WALK,
        AIM,
        OPENING,
        READING;

        public static Object resolveObject14(Object obj) {
            Enum obj2 = Enum.valueOf(ChestScanController.Phase.class, (String)obj);
            return (ChestScanController.Phase)obj2;
        }

        public static Object resolveObject374() {
            return (ChestScanController.Phase[])values().clone();
        }

        public static Object resolveObject259() {
            ChestScanController.Phase[] obj = new ChestScanController.Phase[6];
            ChestScanController.Phase idle = IDLE;
            obj[0] = idle;
            ChestScanController.Phase pick = PICK;
            obj[1] = pick;
            ChestScanController.Phase walk = WALK;
            obj[2] = walk;
            ChestScanController.Phase aim = AIM;
            obj[3] = aim;
            ChestScanController.Phase opening = OPENING;
            obj[4] = opening;
            ChestScanController.Phase reading = READING;
            obj[5] = reading;
            return obj;
        }
    }

    public static final class Target {
        public final BlockPos blockPos10;
        public final BlockPos blockPos11;
        public Object state310;
        public int count753;
        public int count754;

        public Target(BlockPos pos, BlockPos pos2) {
            this.blockPos10 = pos;
            this.blockPos11 = pos2;
        }

        public boolean contains(BlockPos pos) {
            return containsImpl(this, pos);
        }

        public BlockPos[] blocks() {
            return (BlockPos[])blocksImpl(this);
        }

        public Vec3 center() {
            return (Vec3)centerImpl(this);
        }

        public double distanceSqr(Vec3 vec) {
            return distanceSqrImpl(this, vec);
        }

        public static Object blocksImpl(Object instance) {
            BlockPos obj = ((ChestScanController.Target)instance).blockPos11;
            BlockPos[] pos;
            if (obj == null) {
                pos = new BlockPos[1];
                BlockPos pos2 = ((ChestScanController.Target)instance).blockPos10;
                pos[0] = pos2;
            } else {
                pos = new BlockPos[2];
                BlockPos pos3 = ((ChestScanController.Target)instance).blockPos10;
                pos[0] = pos3;
                BlockPos pos4 = ((ChestScanController.Target)instance).blockPos11;
                pos[1] = pos4;
            }

            return pos;
        }

        public static Object centerImpl(Object instance) {
            Vec3 obj = Vec3.atCenterOf(((ChestScanController.Target)instance).blockPos10);
            if (((ChestScanController.Target)instance).blockPos11 != null) {
                Vec3 obj2 = Vec3.atCenterOf(((ChestScanController.Target)instance).blockPos11);
                obj = obj.add(obj2).scale(0.5);
            }

            return obj;
        }

        public static boolean containsImpl(Object instance, Object obj) {
            if (((ChestScanController.Target)instance).blockPos10.equals(obj)) {
                return true;
            }

            BlockPos obj2 = ((ChestScanController.Target)instance).blockPos11;
            return ((BlockPos)obj).equals(obj2);
        }

        public static double distanceSqrImpl(Object instance, Object obj) {
            BlockPos obj2 = ((ChestScanController.Target)instance).blockPos10;
            double d = new AABB(obj2).distanceToSqr((Vec3)obj);
            if (((ChestScanController.Target)instance).blockPos11 != null) {
                BlockPos obj3 = ((ChestScanController.Target)instance).blockPos11;
                double d2 = new AABB(obj3).distanceToSqr((Vec3)obj);
                d = Math.min(d, d2);
            }

            return d;
        }
    }
}
