package ru.veylance.client.util;

import java.lang.reflect.Array;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult.Pass;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class ClientSupport19 {
    private ClientSupport19() {
    }

    public static boolean check285(BlockState state, Level level, Player player, BlockPos pos) {
        return runStep324(state, level, player, pos);
    }

    public static boolean check283(BlockState var0_arg, Level var1_arg, Player var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        BlockPos zero = BlockPos.ZERO;
        VoxelShape collisionShape = ((BlockState)obj).getCollisionShape((BlockGetter)obj2, zero);
        BlockPos zero2 = BlockPos.ZERO;
        if (runStep324(obj, obj2, obj3, zero2) && !collisionShape.isEmpty()) {
            int obj4 = Double.compare(collisionShape.bounds().getSize(), 1.0);
            return obj4 == 0;
        } else {
            return false;
        }
        }

    public static boolean check284(Player var0_arg, Iterable var1_arg, AABB var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = obj3;
        if (((Player)obj).getBoundingBox().intersects((AABB)obj3)) {
            return false;
        }

        for (Object obj5 : (Iterable)obj2) {
            boolean obj6 = ((Entity)obj5).getBoundingBox().intersects((AABB)obj4);
            if (obj6) {
                return false;
            }
        }

        return true;
        }

    public static boolean runStep324(Object obj, Object obj2, Object obj3, Object obj4) {
        Vec3 obj5 = Vec3.atCenterOf((Vec3i)obj4);
        Direction down = Direction.DOWN;
        BlockHitResult blockHitResult = new BlockHitResult(obj5, down, (BlockPos)obj4, false);
        InteractionResult interactionResult = ((BlockState)obj).useWithoutItem((Level)obj2, (Player)obj3, blockHitResult);
        Pass pass = InteractionResult.PASS;
        return interactionResult.equals(pass);
    }

    public static Object resolveObject649(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = null;

        for (Object obj5 : (List)obj2) {
            BlockPos obj6 = (BlockPos)obj5;
            BlockState blockState = ((Level)InteractionTraceContext.levelImpl(obj3)).getBlockState(obj6);
            Object levelResult = InteractionTraceContext.levelImpl(obj3);
            VoxelShape shape = blockState.getShape((BlockGetter)levelResult, obj6);
            Object playerResult = InteractionTraceContext.playerImpl(obj3);
            Object entitiesResult = InteractionTraceContext.entitiesImpl(obj3);
            AABB aabb = new AABB(obj6);
            boolean flag = check284((Player)playerResult, (Iterable)entitiesResult, aabb);
            if (blockState.canBeReplaced()) {
                Object levelResult2 = InteractionTraceContext.levelImpl(obj3);
                Object playerResult2 = InteractionTraceContext.playerImpl(obj3);
                if (check285(blockState, (Level)levelResult2, (Player)playerResult2, obj6) && !shape.isEmpty() && flag) {
                    AABB obj7 = shape.bounds();
                    obj4 = ClientSupport4.resolveObject540(obj3, obj6, obj7, null, obj4);
                }
            }

            Direction[] obj8 = Direction.values();
            int length = Array.getLength(obj8);

            for (int i = 0; i < length; i++) {
                Object obj9 = obj8[i];
                BlockPos pos = obj6.relative((Direction)obj9);
                BlockState blockState2 = ((Level)InteractionTraceContext.levelImpl(obj3)).getBlockState(pos);
                if (!blockState2.canBeReplaced()) {
                    Object levelResult3 = InteractionTraceContext.levelImpl(obj3);
                    Object playerResult3 = InteractionTraceContext.playerImpl(obj3);
                    if (check285(blockState2, (Level)levelResult3, (Player)playerResult3, pos)) {
                        Object levelResult4 = InteractionTraceContext.levelImpl(obj3);
                        VoxelShape shape2 = blockState2.getShape((BlockGetter)levelResult4, pos);
                        if (!shape2.isEmpty() && flag && blockState.canBeReplaced()) {
                            Object obj10 = ClientSupport4.resolveObject328(shape2.bounds(), obj9);
                            Direction opposite = ((Direction)obj9).getOpposite();
                            obj4 = ClientSupport4.resolveObject540(obj3, pos, obj10, opposite, obj4);
                        }
                    }
                }
            }
        }

        return obj4;

    }
}
