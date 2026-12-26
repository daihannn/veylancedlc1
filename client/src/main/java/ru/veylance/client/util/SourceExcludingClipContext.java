package ru.veylance.client.util;

import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SourceExcludingClipContext extends ClipContext {
    public final BlockPos source;

    public SourceExcludingClipContext(FakePlayerEntity fakePlayerEntity, Vec3 vec, Vec3 vec2, Block block, Fluid fluid, Entity entity, BlockPos pos) {
        this.source = pos;
        Objects.requireNonNull(fakePlayerEntity);
        super(vec, vec2, block, fluid, entity);
    }

    @Override
    public VoxelShape getBlockShape(BlockState var1_arg, BlockGetter var2_arg, BlockPos var3_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = var2_arg;
        Object obj3 = var3_arg;
        BlockPos source = ((SourceExcludingClipContext)instance).source;
        boolean flag = ((BlockPos)obj3).equals(source);
        VoxelShape voxelShape;
        if (flag) {
            voxelShape = Shapes.empty();
        } else {
            voxelShape = ((SourceExcludingClipContext)instance).resolveVoxelShape2((BlockState)obj, (BlockGetter)obj2, (BlockPos)obj3);
        }

        return (VoxelShape)(voxelShape);
        }

    public VoxelShape resolveVoxelShape2(BlockState state, BlockGetter blockGetter, BlockPos pos) {
        return super.getBlockShape(state, blockGetter, pos);
    }

}
