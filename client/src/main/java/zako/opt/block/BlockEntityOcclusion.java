package zako.opt.block;

import lombok.Generated;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.phys.Vec3;
import ru.veylance.client.util.RecordSupport;

public final class BlockEntityOcclusion {
    private static final int BUDGET = 3000;
    private static final int MAX_STEPS = 256;
    private static Vec3 frame;
    private static int budget;

    public static boolean hidden(BlockEntity blockEntity, Vec3 camera) {
        Level level = blockEntity.getLevel();
        if (level != null && fitsItsBlock(blockEntity)) {
            if (camera != frame) {
                frame = camera;
                budget = 3000;
            }

            OcclusionSlot slot = (OcclusionSlot)blockEntity;
            long tick = level.getGameTime();
            if (slot.zakoopt$occlusion() instanceof BlockEntityOcclusion.Traced t) {
                boolean samex = t.x == camera.x && t.y == camera.y && t.z == camera.z;
                if (t.hidden ? samex : tick - t.tick < 20L) {
                    return t.hidden;
                }
            }

            if (budget <= 0) {
                return false;
            }

            budget--;
            boolean hidden = !visible(level, camera, blockEntity.getBlockPos(), blockEntity instanceof BannerBlockEntity ? 2.1 : 1.6);
            slot.zakoopt$occlusion(new BlockEntityOcclusion.Traced(camera.x, camera.y, camera.z, tick, hidden));
            return hidden;
        } else {
            return false;
        }
    }

    private static boolean fitsItsBlock(BlockEntity blockEntity) {
        return blockEntity instanceof SignBlockEntity
            || blockEntity instanceof ChestBlockEntity
            || blockEntity instanceof EnderChestBlockEntity
            || blockEntity instanceof ShulkerBoxBlockEntity
            || blockEntity instanceof SkullBlockEntity
            || blockEntity instanceof DecoratedPotBlockEntity
            || blockEntity instanceof CampfireBlockEntity
            || blockEntity instanceof BannerBlockEntity;
    }

    private static boolean visible(Level level, Vec3 camera, BlockPos pos, double top) {
        double x0 = pos.getX() - 0.1;
        double y0 = pos.getY() - 0.1;
        double z0 = pos.getZ() - 0.1;
        double x1 = pos.getX() + 1.1;
        double y1 = pos.getY() + top;
        double z1 = pos.getZ() + 1.1;
        if (ray(level, camera, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)) {
            return true;
        }

        for (int i = 0; i < 8; i++) {
            if (ray(level, camera, (i & 1) == 0 ? x0 : x1, (i & 2) == 0 ? y0 : y1, (i & 4) == 0 ? z0 : z1)) {
                return true;
            }
        }

        return false;
    }

    private static boolean ray(Level level, Vec3 camera, double tx, double ty, double tz) {
        MutableBlockPos cursor = new MutableBlockPos();
        double dx = tx - camera.x;
        double dy = ty - camera.y;
        double dz = tz - camera.z;
        int x = floor(camera.x);
        int y = floor(camera.y);
        int z = floor(camera.z);
        int ex = floor(tx);
        int ey = floor(ty);
        int ez = floor(tz);
        int sx = dx > 0.0 ? 1 : -1;
        int sy = dy > 0.0 ? 1 : -1;
        int sz = dz > 0.0 ? 1 : -1;
        double nx = dx == 0.0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / dx);
        double ny = dy == 0.0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / dy);
        double nz = dz == 0.0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / dz);
        double mx = first(dx, camera.x, x);
        double my = first(dy, camera.y, y);
        double mz = first(dz, camera.z, z);

        for (int step = 0; step < 256 && Math.min(mx, Math.min(my, mz)) < 1.0; step++) {
            if (mx < my && mx < mz) {
                x += sx;
                mx += nx;
            } else if (my < mz) {
                y += sy;
                my += ny;
            } else {
                z += sz;
                mz += nz;
            }

            if (x == ex && y == ey && z == ez) {
                return true;
            }

            if (level.getBlockState(cursor.set(x, y, z)).isSolidRender()) {
                return false;
            }
        }

        return true;
    }

    private static double first(double d, double from, int voxel) {
        return d == 0.0 ? Double.POSITIVE_INFINITY : (d > 0.0 ? voxel + 1 - from : from - voxel) / Math.abs(d);
    }

    private static int floor(double v) {
        int i = (int)v;
        return v < i ? i - 1 : i;
    }

    @Generated
    private BlockEntityOcclusion() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private record Traced(double x, double y, double z, long tick, boolean hidden) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, BlockEntityOcclusion.Traced.class, "x;y;z;tick;hidden", "1:x\n1:y\n1:z\n1:tick\n1:hidden");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, BlockEntityOcclusion.Traced.class, "x;y;z;tick;hidden", "1:x\n1:y\n1:z\n1:tick\n1:hidden");
        }

        @Override
        public final boolean equals(Object o) {
            return RecordSupport.equals(this, o, BlockEntityOcclusion.Traced.class, "x;y;z;tick;hidden", "1:x\n1:y\n1:z\n1:tick\n1:hidden");
        }
    }
}
