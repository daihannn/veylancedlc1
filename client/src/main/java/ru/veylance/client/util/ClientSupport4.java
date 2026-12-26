package ru.veylance.client.util;
import ru.veylance.client.module.combat.killaura.LookRotation;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class ClientSupport4 {
    private ClientSupport4() {
    }

    public static BlockRayHit resolveBlockRayHit(InteractionTraceContext var0_arg, BlockPos var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = obj2;
        List list = List.of(obj2);
        Object obj4 = ClientSupport19.resolveObject649(obj, list);
        if (obj4 != null) {
            return (BlockRayHit)(obj4);
        }

        ArrayList obj5 = new ArrayList();
        Direction[] directionArr = Direction.values();
        int length = Array.getLength(directionArr);

        for (int i = 0; i < length; i++) {
            Object obj6 = directionArr[i];
            BlockPos pos = ((BlockPos)obj3).relative((Direction)obj6);
            obj5.add(pos);
        }

        Object obj7 = ClientSupport19.resolveObject649(obj, obj5);
        if (obj7 != null) {
            return (BlockRayHit)(obj7);
        }

        ArrayList obj8 = new ArrayList();
        Direction[] directionArr2 = Direction.values();
        int length2 = Array.getLength(directionArr2);

        for (int i2 = 0; i2 < length2; i2++) {
            Object obj9 = directionArr2[i2];
            Direction[] directionArr3 = Direction.values();
            int length3 = Array.getLength(directionArr3);

            for (int i3 = 0; i3 < length3; i3++) {
                Object obj10 = directionArr3[i3];
                BlockPos pos2 = ((BlockPos)obj3).relative((Direction)obj9).relative((Direction)obj10);
                obj8.add(pos2);
            }
        }

        return (BlockRayHit)(ClientSupport19.resolveObject649(obj, obj8));

        }

    public static boolean check288(InteractionTraceContext var0_arg, BlockPos var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        BlockState blockState = ((Level)InteractionTraceContext.levelImpl(obj)).getBlockState((BlockPos)obj2);
        if (blockState.canBeReplaced()) {
            Object levelResult = InteractionTraceContext.levelImpl(obj);
            if (blockState.getCollisionShape((BlockGetter)levelResult, (BlockPos)obj2).isEmpty()) {
                Object playerResult = InteractionTraceContext.playerImpl(obj);
                Object entitiesResult = InteractionTraceContext.entitiesImpl(obj);
                AABB aabb = new AABB((BlockPos)obj2);
                return ClientSupport19.check284((Player)playerResult, (Iterable)entitiesResult, aabb);
            }
        }

        return false;
        }

    public static AABB resolveAABB3(AABB box, Direction direction) {
        return (AABB)resolveObject328(box, direction);
    }

    private static boolean lmb_choose_shape_1(InteractionTraceContext var0_arg, Vec3 var1_arg, Vec3 var2_arg, AABB var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        return InteractionPositionCandidates.is_visible((Level)InteractionTraceContext.levelImpl(obj), (Vec3)obj2, (Vec3)obj3, (AABB)obj4);
        }

    private static boolean lmb_choose_shape_0(Vec3 var0_arg, Vec3 var1_arg, AABB var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        return true;
        }

    private static SegmentBoxPredicate resolveSegmentBoxPredicate2() {
        return ((SegmentBoxPredicate)((_p0, _p1, _p2) -> ClientSupport4.readValue249(_p0, _p1, _p2)));
    }

    private static SegmentBoxPredicate resolveSegmentBoxPredicate(InteractionTraceContext interactionTraceContext) {
        return makeReturn46(interactionTraceContext);
    }

    public static Object resolveObject328(Object obj, Object obj2) {
        double obj3 = -((AABB)obj).getXsize();
        double stepX = ((Direction)obj2).getStepX();
        double d = obj3 * stepX * 0.5;
        double d2 = -((AABB)obj).getYsize();
        double stepY = ((Direction)obj2).getStepY();
        double d3 = d2 * stepY * 0.5;
        double d4 = -((AABB)obj).getZsize();
        double stepZ = ((Direction)obj2).getStepZ();
        double d5 = d4 * stepZ * 0.5;
        double d6 = Math.abs(d);
        double d7 = Math.abs(d3);
        double d8 = Math.abs(d5);
        return ((AABB)obj).deflate(d6, d7, d8).move(d, d3, d5);
    }

    public static Object resolveObject540(Object obj, Object obj2, Object obj3, Object obj4, Object obj5) {
        Object obj6 = obj;
        Object obj7 = obj2;
        Object obj8 = obj3;
        Object obj9 = obj4;
        Object obj10 = obj5;
        AABB box = ((AABB)obj3).move((BlockPos)obj2);
        boolean through_wallsResult = InteractionTraceContext.through_wallsImpl(obj);
        SegmentBoxPredicate segmentBoxPredicate;
        if (through_wallsResult) {
            segmentBoxPredicate = resolveSegmentBoxPredicate2();
        } else {
            segmentBoxPredicate = resolveSegmentBoxPredicate((InteractionTraceContext)obj);
        }

        Object originsResult = InteractionTraceContext.originsImpl(obj);
        Vec3 vec3 = new Vec3(0.2, 0.2, 0.2);
        double reachResult = InteractionTraceContext.reachImpl(obj);
        Object rotationResult = InteractionTraceContext.rotationImpl(obj);
        List list = InteractionPositionCandidates.candidates(
            box, (List)originsResult, vec3, reachResult, (LookRotation)rotationResult, segmentBoxPredicate, 180.0F, 180.0F, 0
        );
        float yRot = ((Player)InteractionTraceContext.playerImpl(obj)).getYRot();
        float f;
        if (obj5 == null) {
            f = Float.POSITIVE_INFINITY;
        } else {
            float yawResult = LookRotation.yawImpl(InteractionRay.rotationImpl(BlockRayHit.rayImpl(obj5)));
            f = Math.abs(Mth.wrapDegrees(yRot - yawResult));
        }

        for (Object obj11 : list) {
            InteractionRay obj12 = (InteractionRay)obj11;
            List list2 = List.of(obj8);
            Object originResult = InteractionRay.originImpl(obj12);
            double reachResult2 = InteractionTraceContext.reachImpl(obj6);
            Object endpointResult = InteractionRay.endpointImpl(obj12, reachResult2);
            BlockHitResult blockHitResult = AABB.clip(list2, (Vec3)originResult, (Vec3)endpointResult, (BlockPos)obj7);
            if (obj9 == null || blockHitResult != null && blockHitResult.getDirection() == obj9) {
                float yawResult2 = LookRotation.yawImpl(InteractionRay.rotationImpl(obj12));
                float f2 = Math.abs(Mth.wrapDegrees(yRot - yawResult2));
                if (obj10 == null || Float.compare(f2, f) < 0) {
                    obj10 = new BlockRayHit(blockHitResult, obj12);
                    f = f2;
                }
            }
        }

        return obj10;
    }

    public static SegmentBoxPredicate makeReturn46(InteractionTraceContext interactionTraceContext) {
        return (_p0, _p1, _p2) -> ClientSupport4.readValue250(interactionTraceContext, _p0, _p1, _p2);
    }

    public static boolean readValue249(Vec3 vec, Vec3 vec2, AABB box) {
        return lmb_choose_shape_0(vec, vec2, box);
    }

    public static boolean readValue250(InteractionTraceContext interactionTraceContext, Vec3 vec, Vec3 vec2, AABB box) {
        return lmb_choose_shape_1(interactionTraceContext, vec, vec2, box);
    }
}
