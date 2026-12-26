package ru.veylance.client.util;
import ru.veylance.client.module.combat.killaura.LookRotation;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class InteractionPositionCandidates {
    private InteractionPositionCandidates() {
    }

    public static List candidates(AABB var0_arg, List var1_arg, Vec3 var2_arg, double d, LookRotation var5_arg, SegmentBoxPredicate var6_arg, float f, float f2, int i) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var5_arg;
        Object obj5 = var6_arg;
        Object obj6 = obj;
        double d2 = d;
        Object obj7 = obj4;
        Object obj8 = obj5;
        float f3 = f;
        float f4 = f2;
        int i2 = i;
        double xsize = ((AABB)obj).getXsize();
        int i3 = xsize != 0.0 ? (!Double.isNaN(xsize) && !Double.isNaN(0.0) ? Double.compare(xsize, 0.0) : -1) : 0;
        double d3;
        if (i3 > 0) {
            d3 = 0.01;
        } else {
            d3 = 0.0;
        }

        double ysize = ((AABB)obj).getYsize();
        int i4 = ysize != 0.0 ? (!Double.isNaN(ysize) && !Double.isNaN(0.0) ? Double.compare(ysize, 0.0) : -1) : 0;
        double d4;
        if (i4 > 0) {
            d4 = 0.01;
        } else {
            d4 = 0.0;
        }

        double zsize = ((AABB)obj).getZsize();
        int i5 = zsize != 0.0 ? (!Double.isNaN(zsize) && !Double.isNaN(0.0) ? Double.compare(zsize, 0.0) : -1) : 0;
        double d5;
        if (i5 > 0) {
            d5 = 0.01;
        } else {
            d5 = 0.0;
        }

        AABB obj9 = ((AABB)obj).deflate(d3, d4, d5);
        Object obj10 = resolveObject612(obj9, obj3);
        ArrayList list = new ArrayList();

        for (Object obj11 : (List)obj2) {
            Vec3 obj12 = (Vec3)obj11;
            Object closestPointResult = closestPointImpl(obj9, obj12);
            LookRotation.execStep123(list, obj12, closestPointResult, obj6, d2, obj7, obj8, f3, f4, i2);

            for (Object obj13 : (List)obj10) {
                Vec3 obj14 = (Vec3)obj13;
                LookRotation.execStep123(list, obj12, obj14, obj6, d2, obj7, obj8, f3, f4, i2);
            }
        }

        return (List)(list);
        }

    public static Vec3 closestPoint(AABB box, Vec3 point) {
        return (Vec3)closestPointImpl(box, point);
    }

    public static List resolveList26(AABB box, Vec3 vec) {
        return (List)resolveObject612(box, vec);
    }

    public static boolean is_visible(Level var0_arg, Vec3 var1_arg, Vec3 var2_arg, AABB var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        AABB box = ((AABB)obj4).inflate(1.0E-10);
        Predicate pred = resolvePredicate50((Level)obj, (Vec3)obj2, (Vec3)obj3, box);
        return VoxelSegmentTraversal.allCellsMatch((Vec3)obj2, (Vec3)obj3, pred);
        }

    private static boolean lmb_is_visible_0(Level var0_arg, Vec3 var1_arg, Vec3 var2_arg, AABB var3_arg, BlockPos var4_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        Object obj5 = var4_arg;
        BlockHitResult blockHitResult = ((Level)obj)
            .getBlockState((BlockPos)obj5)
            .getShape((BlockGetter)obj, (BlockPos)obj5)
            .clip((Vec3)obj2, (Vec3)obj3, (BlockPos)obj5);
        if (blockHitResult == null) {
            return true;
        }

        Vec3 location = blockHitResult.getLocation();
        return ((AABB)obj4).contains(location);
        }

    private static Predicate<BlockPos> resolvePredicate50(Level level, Vec3 vec, Vec3 vec2, AABB box) {
        return makeReturn201(level, vec, vec2, box);
    }

    public static Object closestPointImpl(Object box, Object point) {
        double x = ((Vec3)point).x;
        double minX = ((AABB)box).minX;
        double maxX = ((AABB)box).maxX;
        double d = Mth.clamp(x, minX, maxX);
        double y = ((Vec3)point).y;
        double minY = ((AABB)box).minY;
        double maxY = ((AABB)box).maxY;
        double d2 = Mth.clamp(y, minY, maxY);
        double z = ((Vec3)point).z;
        double minZ = ((AABB)box).minZ;
        double maxZ = ((AABB)box).maxZ;
        double d3 = Mth.clamp(z, minZ, maxZ);
        return new Vec3(d, d2, d3);
    }

    public static Object resolveObject612(Object obj, Object obj2) {
        Object obj3 = obj;
        double xsize = ((AABB)obj).getXsize();
        double ysize = ((AABB)obj).getYsize();
        double zsize = ((AABB)obj).getZsize();
        Vec3 vec3 = new Vec3(xsize, ysize, zsize);
        Vec3 vec = ((Vec3)obj2).scale(0.9999999999);
        Vec3 vec2 = vec3.multiply(vec);
        ArrayList list = new ArrayList();
        double minX = ((AABB)obj).minX;

        while (true) {
            double maxX = ((AABB)obj3).maxX;
            int i = minX != maxX ? (!Double.isNaN(minX) && !Double.isNaN(maxX) ? Double.compare(minX, maxX) : 1) : 0;
            if (i >= 0) {
                double minX2 = ((AABB)obj3).minX;

                while (true) {
                    double maxX2 = ((AABB)obj3).maxX;
                    int i3 = minX2 != maxX2 ? (!Double.isNaN(minX2) && !Double.isNaN(maxX2) ? Double.compare(minX2, maxX2) : 1) : 0;
                    if (i3 >= 0) {
                        double minY = ((AABB)obj3).minY;

                        while (true) {
                            double maxY = ((AABB)obj3).maxY;
                            int i5 = minY != maxY ? (!Double.isNaN(minY) && !Double.isNaN(maxY) ? Double.compare(minY, maxY) : 1) : 0;
                            if (i5 >= 0) {
                                return list;
                            }

                            double minZ = ((AABB)obj3).minZ;

                            while (true) {
                                double maxZ = ((AABB)obj3).maxZ;
                                int i6 = minZ != maxZ ? (!Double.isNaN(minZ) && !Double.isNaN(maxZ) ? Double.compare(minZ, maxZ) : 1) : 0;
                                if (i6 >= 0) {
                                    double y = vec2.y;
                                    minY += y;
                                    break;
                                }

                                double minX3 = ((AABB)obj3).minX;
                                Vec3 vec32 = new Vec3(minX3, minY, minZ);
                                list.add(vec32);
                                double maxX3 = ((AABB)obj3).maxX;
                                Vec3 vec33 = new Vec3(maxX3, minY, minZ);
                                list.add(vec33);
                                double z = vec2.z;
                                minZ += z;
                            }
                        }
                    }

                    double minZ2 = ((AABB)obj3).minZ;

                    while (true) {
                        double maxZ2 = ((AABB)obj3).maxZ;
                        int i4 = minZ2 != maxZ2 ? (!Double.isNaN(minZ2) && !Double.isNaN(maxZ2) ? Double.compare(minZ2, maxZ2) : 1) : 0;
                        if (i4 >= 0) {
                            double x = vec2.x;
                            minX2 += x;
                            break;
                        }

                        double minY2 = ((AABB)obj3).minY;
                        Vec3 vec34 = new Vec3(minX2, minY2, minZ2);
                        list.add(vec34);
                        double maxY2 = ((AABB)obj3).maxY;
                        Vec3 vec35 = new Vec3(minX2, maxY2, minZ2);
                        list.add(vec35);
                        double z2 = vec2.z;
                        minZ2 += z2;
                    }
                }
            }

            double minY3 = ((AABB)obj3).minY;

            while (true) {
                double maxY3 = ((AABB)obj3).maxY;
                int i2 = minY3 != maxY3 ? (!Double.isNaN(minY3) && !Double.isNaN(maxY3) ? Double.compare(minY3, maxY3) : 1) : 0;
                if (i2 >= 0) {
                    double x2 = vec2.x;
                    minX += x2;
                    break;
                }

                double minZ3 = ((AABB)obj3).minZ;
                Vec3 vec36 = new Vec3(minX, minY3, minZ3);
                list.add(vec36);
                double maxZ3 = ((AABB)obj3).maxZ;
                Vec3 vec37 = new Vec3(minX, minY3, maxZ3);
                list.add(vec37);
                double y2 = vec2.y;
                minY3 += y2;
            }
        }
    }

    public static Object resolveObject23(Object obj, Object obj2) {
        BlockState blockState = ((Minecraft)obj).level.getBlockState((BlockPos)obj2);
        ClientLevel level = ((Minecraft)obj).level;
        VoxelShape shape = blockState.getShape(level, (BlockPos)obj2);
        if (shape.isEmpty()) {
            return null;
        }

        AABB obj3 = shape.bounds().move((BlockPos)obj2).deflate(0.1);
        Vec3 eyePosition = ((Minecraft)obj).player.getEyePosition();
        return closestPoint(obj3, eyePosition);
    }

    public static Object resolveObject443(Object obj, Object obj2) {
        BlockState blockState = ((Minecraft)obj).level.getBlockState((BlockPos)obj2);
        ClientLevel level = ((Minecraft)obj).level;
        VoxelShape shape = blockState.getShape(level, (BlockPos)obj2);
        if (shape.isEmpty()) {
            return null;
        }

        AABB obj3 = shape.bounds().move((BlockPos)obj2).deflate(0.1);
        Vec3 eyePosition = ((Minecraft)obj).player.getEyePosition();
        return closestPoint(obj3, eyePosition);
    }

    public static Object resolveObject674(Object obj, Object obj2, double d, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj3;
        BlockState blockState = ((Minecraft)obj).level.getBlockState((BlockPos)obj2);
        ClientLevel level = ((Minecraft)obj).level;
        VoxelShape shape = blockState.getShape(level, (BlockPos)obj2);
        if (shape.isEmpty()) {
            return null;
        }

        AABB obj6 = shape.bounds().move((BlockPos)obj2);
        AABB box = obj6.deflate(0.1);
        Vec3 center = obj6.getCenter();
        double eyeHeight = ((Minecraft)obj).player.getEyeHeight();
        double d2 = d - 0.2;
        Vec3 vec = null;
        double positiveInfinity = Double.POSITIVE_INFINITY;
        double d3 = center.y - eyeHeight;
        double[] doubles = new double[13];
        doubles[0] = d3;
        double d4 = d3 - 0.5;
        doubles[1] = d4;
        double d5 = d3 + 0.5;
        doubles[2] = d5;
        double d6 = d3 - 1.0;
        doubles[3] = d6;
        double d7 = d3 + 1.0;
        doubles[4] = d7;
        double y = ((BlockPos)obj2).getY();
        doubles[5] = y;
        double d8 = ((BlockPos)obj2).getY() + 0.5;
        doubles[6] = d8;
        double d9 = ((BlockPos)obj2).getY() + 1.0;
        doubles[7] = d9;
        double d10 = ((BlockPos)obj2).getY() + 1.5;
        doubles[8] = d10;
        double d11 = ((BlockPos)obj2).getY() + 2.0;
        doubles[9] = d11;
        double d12 = ((BlockPos)obj2).getY() + 2.5;
        doubles[10] = d12;
        double d13 = ((BlockPos)obj2).getY() - 1.0;
        doubles[11] = d13;
        double d14 = ((BlockPos)obj2).getY() - 2.0;
        doubles[12] = d14;
        int length = Array.getLength(doubles);

        for (int i = 0; i < length; i++) {
            double obj7 = doubles[i];
            double[] doubles2 = new double[]{0.0, 1.0, 1.5, 2.0, 2.5, 3.0};
            int length2 = Array.getLength(doubles2);

            for (int i2 = 0; i2 < length2; i2++) {
                double obj8 = doubles2[i2];

                for (int i3 = 0; i3 < 16; i3++) {
                    double obj9 = i3;
                    double pi = Math.PI;
                    double d15 = obj9 * pi / 8.0;
                    double x = center.x;
                    double d16 = Math.cos(d15) * obj8;
                    double d17 = x + d16;
                    double z = center.z;
                    double d18 = Math.sin(d15) * obj8;
                    double d19 = z + d18;
                    Vec3 vec3 = new Vec3(d17, obj7, d19);
                    Vec3 vec2 = vec3.add(0.0, eyeHeight, 0.0);
                    Vec3 vec4 = closestPoint(box, vec2);
                    double d20 = vec2.distanceToSqr(vec4);
                    double d21 = d2 * d2;
                    int i4 = d20 != d21 ? (!Double.isNaN(d20) && !Double.isNaN(d21) ? Double.compare(d20, d21) : -1) : 0;
                    if (i4 <= 0) {
                        ClientLevel level2 = ((Minecraft)obj4).level;
                        LocalPlayer player = ((Minecraft)obj4).player;
                        LocalPlayer player2 = ((Minecraft)obj4).player;
                        Pose standing = Pose.STANDING;
                        AABB box2 = player2.getDimensions(standing).makeBoundingBox(vec3).deflate(0.001);
                        if (level2.noCollision(player, box2)) {
                            ClientLevel level3 = ((Minecraft)obj4).level;
                            BlockPos pos = BlockPos.containing(vec3).below();
                            BlockState blockState2 = level3.getBlockState(pos);
                            ClientLevel level4 = ((Minecraft)obj4).level;
                            BlockPos pos2 = BlockPos.containing(vec3).below();
                            boolean empty = blockState2.getCollisionShape(level4, pos2).isEmpty();
                            boolean flag = !empty;
                            boolean flag2 = is_visible(((Minecraft)obj4).level, vec2, vec4, obj6);
                            double d22;
                            if (flag2) {
                                d22 = 0.0;
                            } else {
                                d22 = 1000.0;
                            }

                            double obj10 = Math.abs(obj7 - d3) * 6.0;
                            double d23 = d22 + obj10;
                            double d24 = vec3.distanceTo((Vec3)obj5) * 1.5;
                            double d25 = d23 + d24;
                            double d26;
                            if (flag) {
                                d26 = 4.0;
                            } else {
                                d26 = 0.0;
                            }

                            double obj11 = d25 - d26;
                            int i5 = obj11 != positiveInfinity
                                ? (!Double.isNaN(obj11) && !Double.isNaN(positiveInfinity) ? Double.compare(obj11, positiveInfinity) : 1)
                                : 0;
                            if (i5 < 0) {
                                vec = vec3;
                                positiveInfinity = obj11;
                            }
                        }
                    }
                }
            }
        }

        return vec;

    }

    public static Predicate<BlockPos> makeReturn201(Level level, Vec3 vec, Vec3 vec2, AABB box) {
        return (_p0) -> InteractionPositionCandidates.readValue434(level, vec, vec2, box, (BlockPos)_p0);
    }

    public static boolean readValue434(Level level, Vec3 vec, Vec3 vec2, AABB box, BlockPos pos) {
        return lmb_is_visible_0(level, vec, vec2, box, pos);
    }

}
