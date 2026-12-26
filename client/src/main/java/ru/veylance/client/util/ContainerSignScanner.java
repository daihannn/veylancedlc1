package ru.veylance.client.util;
import ru.veylance.client.module.misc.AppleFarmerModule;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.ToDoubleFunction;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class ContainerSignScanner {
    private ContainerSignScanner() {
    }

    public static void scan(Level level, Iterable iterable, Vec3 vec, BiConsumer biConsumer) {
        scanImpl(level, iterable, vec, biConsumer);
    }

    public static int containerSize(RandomizableContainerBlockEntity container_arg) {
        Object container = container_arg;
        BlockState blockState = ((RandomizableContainerBlockEntity)container).getBlockState();
        EnumProperty type = ChestBlock.TYPE;
        if (blockState.hasProperty(type)) {
            EnumProperty type2 = ChestBlock.TYPE;
            Comparable comparable = blockState.getValue(type2);
            ChestType single = ChestType.SINGLE;
            if (comparable != single) {
                return 54;
            }
        }

        return ((RandomizableContainerBlockEntity)container).getContainerSize();
        }

    public static AABB containerBounds(Level level_arg, RandomizableContainerBlockEntity container_arg) {
        Object level = level_arg;
        Object container = container_arg;
        BlockPos blockPos = ((RandomizableContainerBlockEntity)container).getBlockPos();
        BlockState blockState = ((RandomizableContainerBlockEntity)container).getBlockState();
        Object obj = resolveObject317(level, blockPos, blockState);
        EnumProperty type = ChestBlock.TYPE;
        if (blockState.hasProperty(type)) {
            EnumProperty type2 = ChestBlock.TYPE;
            Comparable comparable = blockState.getValue(type2);
            ChestType single = ChestType.SINGLE;
            if (comparable != single) {
                Direction connectedDirection = ChestBlock.getConnectedDirection(blockState);
                BlockPos pos = blockPos.relative(connectedDirection);
                BlockState blockState2 = ((Level)level).getBlockState(pos);
                Block block = blockState2.getBlock();
                Block block2 = blockState.getBlock();
                if (block == block2) {
                    boolean obj2 = ((Level)level).getBlockEntity(pos) instanceof ChestBlockEntity;
                    if (obj2) {
                        Object obj3 = resolveObject317(level, pos, blockState2);
                        return (AABB)(((AABB)obj).minmax((AABB)obj3));
                    }
                }

                return (AABB)(obj);
            }
        }

        return (AABB)(obj);
        }

    public static BlockPos nearestContainerHalf(Level level_arg, RandomizableContainerBlockEntity container_arg, Vec3 origin_arg) {
        Object level = level_arg;
        Object container = container_arg;
        Object origin = origin_arg;
        BlockPos blockPos = ((RandomizableContainerBlockEntity)container).getBlockPos();
        BlockState blockState = ((RandomizableContainerBlockEntity)container).getBlockState();
        EnumProperty type = ChestBlock.TYPE;
        if (blockState.hasProperty(type)) {
            EnumProperty type2 = ChestBlock.TYPE;
            Comparable comparable = blockState.getValue(type2);
            ChestType single = ChestType.SINGLE;
            if (comparable != single) {
                Direction connectedDirection = ChestBlock.getConnectedDirection(blockState);
                BlockPos pos = blockPos.relative(connectedDirection);
                BlockState blockState2 = ((Level)level).getBlockState(pos);
                Block block = blockState2.getBlock();
                Block block2 = blockState.getBlock();
                if (block == block2) {
                    boolean obj = ((Level)level).getBlockEntity(pos) instanceof ChestBlockEntity;
                    if (obj) {
                        double obj2 = InteractionPositionCandidates.closestPoint((AABB)resolveObject317(level, blockPos, blockState), (Vec3)origin)
                            .distanceToSqr((Vec3)origin);
                        double d = InteractionPositionCandidates.closestPoint((AABB)resolveObject317(level, pos, blockState2), (Vec3)origin)
                            .distanceToSqr((Vec3)origin);
                        int i = d != obj2 ? (!Double.isNaN(d) && !Double.isNaN(obj2) ? Double.compare(d, obj2) : 1) : 0;
                        if (i >= 0) {
                            pos = blockPos;
                        }

                        return (BlockPos)(pos);
                    }
                }

                return (BlockPos)(blockPos);
            }
        }

        return (BlockPos)(blockPos);
        }

    private static double lmb_scan_0(Vec3 var0_arg, SignBlockEntity var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Vec3 vec = Vec3.atCenterOf(((SignBlockEntity)obj2).getBlockPos());
        return -((Vec3)obj).distanceTo(vec);
        }

    private static ToDoubleFunction resolveToDoubleFunction23(Vec3 vec) {
        return makeReturn631(vec);
    }

    public static void scanImpl(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = obj;
        Object obj6 = obj4;
        ArrayList list = new ArrayList();

        for (Object obj7 : (Iterable)obj2) {
            BlockEntity obj8 = (BlockEntity)obj7;
            boolean flag = obj8 instanceof SignBlockEntity;
            if (flag) {
                SignBlockEntity obj9 = (SignBlockEntity)obj8;
                list.add(obj9);
            }
        }

        Comparator obj10 = Comparator.comparingDouble(resolveToDoubleFunction23((Vec3)obj3));
        list.sort(obj10);

        for (Object obj11 : list) {
            SignBlockEntity obj12 = (SignBlockEntity)obj11;
            execStep447(obj5, obj12, obj6);
        }
    }

    public static Object resolveObject317(Object obj, Object obj2, Object obj3) {
        VoxelShape shape = ((BlockState)obj3).getShape((BlockGetter)obj, (BlockPos)obj2);
        boolean empty = shape.isEmpty();
        AABB box;
        if (empty) {
            box = new AABB((BlockPos)obj2);
        } else {
            box = shape.bounds().move((BlockPos)obj2);
        }

        return box;
    }

    public static void execStep447(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj3;
        BlockState blockState = ((SignBlockEntity)obj2).getBlockState();
        EnumProperty facing = WallSignBlock.FACING;
        boolean property = blockState.hasProperty(facing);
        Direction direction;
        if (property) {
            EnumProperty facing2 = WallSignBlock.FACING;
            Comparable comparable = blockState.getValue(facing2);
            direction = ((Direction)comparable).getOpposite();
        } else {
            direction = Direction.DOWN;
        }

        BlockPos obj5 = ((SignBlockEntity)obj2).getBlockPos().relative(direction);
        BlockEntity blockEntity = ((Level)obj).getBlockEntity(obj5);
        boolean flag = blockEntity instanceof RandomizableContainerBlockEntity;
        if (flag) {
            RandomizableContainerBlockEntity obj6 = (RandomizableContainerBlockEntity)blockEntity;
            SignTextSlot front = SignTextSlot.FRONT;

            for (Object obj7 : ((SignBlockEntity)obj2).getText(front).getMessages(false)) {
                String string = ((Component)obj7).getString();
                Locale root = Locale.ROOT;
                String str = string.toLowerCase(root);
                ((BiConsumer)obj4).accept(obj6, str);
            }
        }
    }

    public static void execStep242(Object obj, Object obj2, Object obj3, Object obj4) {
        Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
        BlockPos pos = nearestContainerHalf((Level)obj3, (RandomizableContainerBlockEntity)obj4, eyePosition);
        Vec3 eyePosition2 = ((LocalPlayer)obj2).getEyePosition();
        Object obj5 = AppleFarmerModule.resolveObject711(obj3, eyePosition2, pos);
        AppleFarmerModule.execStep879(obj, obj2, obj5, pos);
    }

    public static ToDoubleFunction makeReturn631(Vec3 vec) {
        return (_p0) -> ContainerSignScanner.readValue126(vec, (SignBlockEntity)_p0);
    }

    public static double readValue126(Vec3 vec, SignBlockEntity signBlockEntity) {
        return lmb_scan_0(vec, signBlockEntity);
    }

}
