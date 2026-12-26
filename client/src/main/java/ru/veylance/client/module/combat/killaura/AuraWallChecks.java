package ru.veylance.client.module.combat.killaura;
import ru.veylance.client.module.combat.BackTrackModule;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;

import java.lang.reflect.Array;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class AuraWallChecks {
    private static final String[] NEW_BLOCK_NAME_PARTS;
    private static final Object NEW_BLOCK_NAMES;
    private static final Object newBlockCache;
    private static long obstructionDeadlineNanos;
    private static final Object RANDOM;

    private AuraWallChecks() {
    }

    public static boolean canAttack(AttackAuraModule aura_arg, LocalPlayer player_arg, LivingEntity target_arg) {
        Object aura = aura_arg;
        Object player = player_arg;
        Object target = target_arg;
        Object obj = player;
        AABB box = BackTrackModule.resolveAABB((LivingEntity)target);
        boolean lineOfSight = ((LocalPlayer)player).hasLineOfSight((Entity)target);
        boolean flag;
        boolean flag2;
        if (lineOfSight || BackTrackModule.isValid4((LivingEntity)target) && visiblePointImpl(player, box) != null) {
            flag = true;
            flag2 = true;
        } else {
            flag = false;
            flag2 = false;
        }

        Object obj2 = ((BooleanSetting)AttackAuraModule.resolveObject519(aura)).getValue();
        if (!(Boolean)obj2) {
            return flag;
        }

        if (evalCheck151(aura)) {
            if (!flag2 && visiblePointImpl(player, box) == null) {
                Vec3 eyePosition = ((LocalPlayer)player).getEyePosition();
                Vec3 center = box.getCenter();
                return runStep351(player, eyePosition, center);
            } else {
                return true;
            }
        } else {
            Object obj3 = ((ChoiceSetting)AttackAuraModule.resolveObject435(aura)).getValue();
            if (!"FunTime".equals(obj3)) {
                return true;
            }

            if (flag2) {
                return true;
            }

            Vec3 eyePosition2 = ((LocalPlayer)player).getEyePosition();
            Vec3 center2 = box.getCenter();
            Vec3[] vecArr = new Vec3[]{center2, null, null};
            double x = center2.x;
            double d = box.maxY - 0.2;
            double z = center2.z;
            Vec3 vec3 = new Vec3(x, d, z);
            vecArr[1] = vec3;
            double x2 = center2.x;
            double d2 = box.minY + 0.3;
            double z2 = center2.z;
            Vec3 vec32 = new Vec3(x2, d2, z2);
            vecArr[2] = vec32;
            int length = Array.getLength(vecArr);

            for (int i = 0; i < length; i++) {
                Object obj4 = vecArr[i];
                if (evalCheck259(obj, eyePosition2, obj4)) {
                    return true;
                }
            }

            return false;
        }

        }

    public static boolean canTrace(AttackAuraModule aura_arg, LocalPlayer player_arg, Vec3 from_arg, Vec3 to_arg) {
        Object aura = aura_arg;
        Object player = player_arg;
        Object from = from_arg;
        Object to = to_arg;
        Object obj = ((BooleanSetting)AttackAuraModule.resolveObject519(aura)).getValue();
        if (!(Boolean)obj) {
            return false;
        } else if (!evalCheck151(aura)) {
            Object obj3 = ((ChoiceSetting)AttackAuraModule.resolveObject435(aura)).getValue();
            return !"FunTime".equals(obj3) || evalCheck259(player, from, to);
        } else {
            long obj2 = System.nanoTime();
            long obstructionDeadlineNanos2 = obstructionDeadlineNanos;
            return Long.compare(obj2, obstructionDeadlineNanos2) >= 0 && runStep351(player, from, to);
        }
        }

    public static void updateObstructionCooldown(AttackAuraModule aura_arg, LocalPlayer player_arg, LivingEntity target_arg) {
        Object aura = aura_arg;
        Object player = player_arg;
        Object target = target_arg;
        AABB box = BackTrackModule.resolveAABB((LivingEntity)target);
        boolean flag = BackTrackModule.isValid4((LivingEntity)target);
        boolean flag2;
        if (flag) {
            flag2 = visiblePointImpl(player, box) != null;
        } else {
            flag2 = ((LocalPlayer)player).hasLineOfSight((Entity)target);
        }

        if (evalCheck151(aura) && !flag2) {
            Vec3 eyePosition = ((LocalPlayer)player).getEyePosition();
            Vec3 vec = ((LocalPlayer)player).getViewVector(1.0F).scale(8.0);
            Vec3 vec2 = eyePosition.add(vec);
            Level level2 = ((LocalPlayer)player).level();
            net.minecraft.world.level.ClipContext.Block collider = net.minecraft.world.level.ClipContext.Block.COLLIDER;
            Fluid none = Fluid.NONE;
            ClipContext clipContext = new ClipContext(eyePosition, vec2, collider, none, (Entity)player);
            BlockHitResult blockHitResult = level2.clip(clipContext);
            double pickRadius = ((LivingEntity)target).getPickRadius();
            Object obj = box.inflate(pickRadius).clip(eyePosition, vec2).orElse(null);
            Vec3 vec3 = (Vec3)obj;
            Type type = blockHitResult.getType();
            Type miss = Type.MISS;
            if (type != miss && vec3 != null) {
                Vec3 location = blockHitResult.getLocation();
                double d = eyePosition.distanceToSqr(location);
                double d2 = eyePosition.distanceToSqr(vec3);
                int i = d != d2 ? (!Double.isNaN(d) && !Double.isNaN(d2) ? Double.compare(d, d2) : 1) : 0;
                if (i < 0) {
                    long obj2 = System.nanoTime();
                    int i2 = ((Random)RANDOM).nextInt(700);
                    long l = (700 + i2) * 1000000L;
                    long obstructionDeadlineNanos2 = obj2 + l;
                    obstructionDeadlineNanos = obstructionDeadlineNanos2;
                }
            }
        }
        }

    public static Vec3 visiblePoint(LocalPlayer player, AABB box) {
        return (Vec3)visiblePointImpl(player, box);
    }

    public static boolean isNew(Block block) {
        return isNewImpl(block);
    }

    private static Boolean lmb_isNew_0(Block var0_arg) {
        Object obj = var0_arg;
        String path = BuiltInRegistries.BLOCK.getKey((Block)obj).getPath();
        if (((Set)NEW_BLOCK_NAMES).contains(path)) {
            return (Boolean)(true);
        }

        String[] newBlockNameParts = NEW_BLOCK_NAME_PARTS;
        int length = Array.getLength(newBlockNameParts);

        for (int i = 0; i < length; i++) {
            Object obj2 = newBlockNameParts[i];
            if (path.contains((CharSequence)obj2)) {
                return (Boolean)(true);
            }
        }

        return (Boolean)(false);

        }

    private static Boolean lmb_onlyNewBlocks_1(Object obj) {
        return (Boolean)(Boolean.FALSE);
        }

    private static Boolean lmb_onlyNewBlocks_0(BlockGetter var0_arg, CollisionContext var1_arg, Vec3 var2_arg, Vec3 var3_arg, Object obj5, BlockPos var5_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        Object obj6 = var5_arg;
        BlockState blockState = ((BlockGetter)obj).getBlockState((BlockPos)obj6);
        if (blockState.isAir()) {
            return null;
        }

        VoxelShape collisionShape = blockState.getCollisionShape((BlockGetter)obj, (BlockPos)obj6, (CollisionContext)obj2);
        if (!collisionShape.isEmpty() && collisionShape.clip((Vec3)obj3, (Vec3)obj4, (BlockPos)obj6) != null) {
            boolean obj7 = isNewImpl(blockState.getBlock());
            Boolean flag;
            if (obj7) {
                flag = null;
            } else {
                flag = Boolean.TRUE;
            }

            return (Boolean)(flag);
        } else {
            return null;
        }
        }

    private static Boolean lmb_thinWall_1(Object obj) {
        return (Boolean)(Boolean.FALSE);
        }

    private static Boolean lmb_thinWall_0(BlockGetter var0_arg, CollisionContext var1_arg, Vec3 var2_arg, Vec3 var3_arg, int[] var4_arg, Object obj6, BlockPos var6_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        Object obj5 = var4_arg;
        Object obj7 = var6_arg;
        BlockState blockState = ((BlockGetter)obj).getBlockState((BlockPos)obj7);
        if (blockState.isAir()) {
            return null;
        }

        VoxelShape collisionShape = blockState.getCollisionShape((BlockGetter)obj, (BlockPos)obj7, (CollisionContext)obj2);
        if (!collisionShape.isEmpty() && collisionShape.clip((Vec3)obj3, (Vec3)obj4, (BlockPos)obj7) != null) {
            int obj8 = ((int[])obj5)[0] + 1;
            ((int[])obj5)[0] = obj8;
            Boolean flag;
            if (obj8 > 1) {
                flag = Boolean.TRUE;
            } else {
                flag = null;
            }

            return (Boolean)(flag);
        } else {
            return null;
        }
        }

    private static BiFunction<Object, BlockPos, Boolean> thinWallTraversal(
        BlockGetter level, CollisionContext collisionContext, Vec3 from, Vec3 to, int[] intersections
    ) {
        return makeReturn372(level, collisionContext, from, to, intersections);
    }

    private static Function<Object, Boolean> thinWallMiss() {
        return ((Function)((_p0) -> AuraWallChecks.readValue1067(_p0)));
    }

    private static BiFunction<Object, BlockPos, Boolean> newBlockTraversal(BlockGetter level, CollisionContext collisionContext, Vec3 from, Vec3 to) {
        return makeReturn379(level, collisionContext, from, to);
    }

    private static Function<Object, Boolean> newBlockMiss() {
        return ((Function)((_p0) -> AuraWallChecks.readValue1069(_p0)));
    }

    private static Function<Block, Boolean> newBlockClassifier() {
        return ((Function)((_p0) -> AuraWallChecks.readValue1070((Block)_p0)));
    }

    public static boolean isNewImpl(Object block) {
        Object newBlockCache2 = newBlockCache;
        Function func = newBlockClassifier();
        Object obj = ((Map)newBlockCache2).computeIfAbsent(block, func);
        return (Boolean)obj;
    }

    public static Object visiblePointImpl(Object player, Object box) {
        Object obj = player;
        Object obj2 = box;
        Vec3 eyePosition = ((LocalPlayer)player).getEyePosition();
        Vec3 center = ((AABB)box).getCenter();
        Vec3 vec = null;
        double maxValue = Double.MAX_VALUE;
        double[] doubles = new double[]{0.75, 0.55, 0.9, 0.35, 0.15};
        int length = Array.getLength(doubles);

        for (int i = 0; i < length; i++) {
            double obj3 = doubles[i];
            double[] doubles2 = new double[]{0.5, 0.15, 0.85};
            int length2 = Array.getLength(doubles2);

            for (int i2 = 0; i2 < length2; i2++) {
                double obj4 = doubles2[i2];
                double[] doubles3 = new double[]{0.5, 0.15, 0.85};
                int length3 = Array.getLength(doubles3);

                for (int i3 = 0; i3 < length3; i3++) {
                    double obj5 = doubles3[i3];
                    double minX = ((AABB)obj2).minX;
                    double maxX = ((AABB)obj2).maxX;
                    double minX2 = ((AABB)obj2).minX;
                    double d = (maxX - minX2) * obj4;
                    double d2 = minX + d;
                    double minY = ((AABB)obj2).minY;
                    double maxY = ((AABB)obj2).maxY;
                    double minY2 = ((AABB)obj2).minY;
                    double d3 = (maxY - minY2) * obj3;
                    double d4 = minY + d3;
                    double minZ = ((AABB)obj2).minZ;
                    double maxZ = ((AABB)obj2).maxZ;
                    double minZ2 = ((AABB)obj2).minZ;
                    double d5 = (maxZ - minZ2) * obj5;
                    double d6 = minZ + d5;
                    Vec3 vec3 = new Vec3(d2, d4, d6);
                    double d7 = vec3.distanceToSqr(center);
                    int i4 = d7 != maxValue ? (!Double.isNaN(d7) && !Double.isNaN(maxValue) ? Double.compare(d7, maxValue) : -1) : 0;
                    if (i4 < 0) {
                        Level obj6 = ((LocalPlayer)obj).level();
                        net.minecraft.world.level.ClipContext.Block collider = net.minecraft.world.level.ClipContext.Block.COLLIDER;
                        Fluid none = Fluid.NONE;
                        ClipContext clipContext = new ClipContext(eyePosition, vec3, collider, none, (Entity)obj);
                        Type type = obj6.clip(clipContext).getType();
                        Type miss = Type.MISS;
                        if (type == miss) {
                            vec = vec3;
                            maxValue = d7;
                        }
                    }
                }
            }

            if (vec != null) {
                return vec;
            }
        }

        return null;

    }

    public static boolean evalCheck151(Object obj) {
        Object obj2 = ((BooleanSetting)AttackAuraModule.resolveObject519(obj)).getValue();
        if (!(Boolean)obj2) {
            return false;
        }

        Object obj3 = ((ChoiceSetting)AttackAuraModule.resolveObject435(obj)).getValue();
        return "Shard".equals(obj3);
    }

    public static boolean evalCheck259(Object obj, Object obj2, Object obj3) {
        Level obj4 = ((LocalPlayer)obj).level();
        CollisionContext collisionContext = CollisionContext.of((Entity)obj);
        BiFunction biFunction = newBlockTraversal(obj4, collisionContext, (Vec3)obj2, (Vec3)obj3);
        Function func = newBlockMiss();
        Object obj5 = BlockGetter.traverseBlocks((Vec3)obj2, (Vec3)obj3, null, biFunction, func);
        Boolean flag = (Boolean)obj5;
        boolean flag2 = Boolean.TRUE.equals(flag);
        return !flag2;
    }

    public static boolean runStep351(Object obj, Object obj2, Object obj3) {
        Level obj4 = ((LocalPlayer)obj).level();
        CollisionContext collisionContext = CollisionContext.of((Entity)obj);
        int[] ints = new int[]{0};
        BiFunction biFunction = thinWallTraversal(obj4, collisionContext, (Vec3)obj2, (Vec3)obj3, ints);
        Function func = thinWallMiss();
        Object obj5 = BlockGetter.traverseBlocks((Vec3)obj2, (Vec3)obj3, null, biFunction, func);
        Boolean flag = (Boolean)obj5;
        boolean flag2 = Boolean.TRUE.equals(flag);
        return !flag2;
    }

    public static BiFunction<Object, BlockPos, Boolean> makeReturn372(BlockGetter blockGetter, CollisionContext collisionContext, Vec3 vec, Vec3 vec2, int[] ints) {
        return (_p0, _p1) -> AuraWallChecks.readValue1066(blockGetter, collisionContext, vec, vec2, ints, _p0, (BlockPos)_p1);
    }

    public static BiFunction<Object, BlockPos, Boolean> makeReturn379(BlockGetter blockGetter, CollisionContext collisionContext, Vec3 vec, Vec3 vec2) {
        return (_p0, _p1) -> AuraWallChecks.readValue1068(blockGetter, collisionContext, vec, vec2, _p0, (BlockPos)_p1);
    }

    public static Boolean readValue1066(BlockGetter blockGetter, CollisionContext collisionContext, Vec3 vec, Vec3 vec2, int[] ints, Object obj, BlockPos pos) {
        return lmb_thinWall_0(blockGetter, collisionContext, vec, vec2, ints, obj, pos);
    }

    public static Boolean readValue1067(Object obj) {
        return lmb_thinWall_1(obj);
    }

    public static Boolean readValue1068(BlockGetter blockGetter, CollisionContext collisionContext, Vec3 vec, Vec3 vec2, Object obj, BlockPos pos) {
        return lmb_onlyNewBlocks_0(blockGetter, collisionContext, vec, vec2, obj, pos);
    }

    public static Boolean readValue1069(Object obj) {
        return lmb_onlyNewBlocks_1(obj);
    }

    public static Boolean readValue1070(Block block) {
        return lmb_isNew_0(block);
    }

    static {
        String[] newBlockNameParts = new String[]{
            "deepslate",
            "copper",
            "amethyst",
            "tuff",
            "calcite",
            "dripstone",
            "azalea",
            "cave_vines",
            "spore_blossom",
            "glow_lichen",
            "hanging_roots",
            "rooted_dirt",
            "dripleaf",
            "raw_iron_block",
            "raw_copper_block",
            "raw_gold_block",
            "tinted_glass",
            "candle",
            "lightning_rod",
            "powder_snow",
            "sculk",
            "mud",
            "mangrove",
            "frogspawn",
            "froglight",
            "cherry",
            "bamboo_planks",
            "bamboo_mosaic",
            "bamboo_block",
            "stripped_bamboo_block",
            "bamboo_stairs",
            "bamboo_slab",
            "bamboo_fence",
            "bamboo_door",
            "bamboo_trapdoor",
            "bamboo_button",
            "bamboo_pressure_plate",
            "bamboo_sign",
            "bamboo_wall_sign",
            "bamboo_hanging_sign",
            "bamboo_wall_hanging_sign",
            "hanging_sign",
            "chiseled_bookshelf",
            "decorated_pot",
            "suspicious_sand",
            "suspicious_gravel",
            "torchflower",
            "pitcher",
            "sniffer_egg",
            "crafter",
            "trial_spawner",
            "vault",
            "heavy_core",
            "pale_",
            "creaking_heart",
            "resin",
            "eyeblossom",
            "leaf_litter",
            "wildflowers",
            "cactus_flower",
            "dry_grass",
            "dried_ghast",
            "pink_petals",
            "ochre",
            "verdant",
            "pearlescent",
            "reinforced_deepslate"
        };
        NEW_BLOCK_NAME_PARTS = newBlockNameParts;
        Set newBlockNames = Set.of("moss_block", "moss_carpet", "bush", "firefly_bush");
        NEW_BLOCK_NAMES = newBlockNames;
        ConcurrentHashMap concurrentHashMap = new ConcurrentHashMap();
        newBlockCache = concurrentHashMap;
        Random random = new Random();
        RANDOM = random;
    }

}
