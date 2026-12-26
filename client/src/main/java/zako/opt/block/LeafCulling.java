package zako.opt.block;

import lombok.Generated;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class LeafCulling {
    public static boolean hidden(BlockState self, LevelSlice slice, BlockPos pos, Direction dir) {
        if (!(self.getBlock() instanceof LeavesBlock)) {
            return false;
        }

        int x = pos.getX() + dir.getStepX();
        int y = pos.getY() + dir.getStepY();
        int z = pos.getZ() + dir.getStepZ();
        if (!(slice.getBlockState(x, y, z).getBlock() instanceof LeavesBlock)) {
            return false;
        }

        BlockState beyond = slice.getBlockState(x + dir.getStepX(), y + dir.getStepY(), z + dir.getStepZ());
        return beyond.getBlock() instanceof LeavesBlock || beyond.isSolidRender();
    }

    @Generated
    private LeafCulling() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
