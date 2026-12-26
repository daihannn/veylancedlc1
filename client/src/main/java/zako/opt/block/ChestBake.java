package zako.opt.block;

import java.util.concurrent.atomic.AtomicBoolean;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildBuffers;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.entity.TrappedChestBlockEntity;
import org.slf4j.LoggerFactory;
import zako.opt.feature.Features;

public interface ChestBake {
    byte NONE = 0;
    byte BAKED = 1;
    byte LIVE = 2;
    AtomicBoolean FAILED = new AtomicBoolean();

    byte zakoopt$mesh();

    void zakoopt$mesh(byte b);

    boolean zakoopt$breaking();

    void zakoopt$breaking(boolean flag);

    static boolean idle(LidBlockEntity lid) {
        return !((ChestBake)lid).zakoopt$breaking() && lid.getOpenNess(0.0F) == 0.0F && lid.getOpenNess(1.0F) == 0.0F;
    }

    static boolean bake(BlockEntity blockEntity, Object renderer, ChunkBuildBuffers buffers, LevelSlice slice) {
        Class<?> type = blockEntity.getClass();
        if (type != ChestBlockEntity.class && type != TrappedChestBlockEntity.class && type != EnderChestBlockEntity.class) {
            return false;
        }

        ChestBake bake = (ChestBake)blockEntity;
        if (!Features.BLOCK_ENTITY_CACHE.chestMesh || FAILED.get() || renderer.getClass() != ChestRenderer.class) {
            bake.zakoopt$mesh((byte)0);
            return false;
        }

        if (!idle((LidBlockEntity)blockEntity)) {
            bake.zakoopt$mesh((byte)2);
            return false;
        }

        boolean baked;
        try {
            baked = ChestMesh.bake(blockEntity, renderer, buffers, slice);
        } catch (RuntimeException failure) {
            if (!FAILED.getAndSet(true)) {
                LoggerFactory.getLogger("zakoopt").error("Baking chests into the chunk mesh failed, drawing them the vanilla way from now on", failure);
            }

            baked = false;
        }

        bake.zakoopt$mesh((byte)(baked ? 1 : 0));
        return baked;
    }

    static void breaking(BlockPos pos, ChestBake chest, boolean breaking) {
        if (chest.zakoopt$breaking() != breaking) {
            chest.zakoopt$breaking(breaking);
            tick(pos, (LidBlockEntity)chest);
        }
    }

    static void tick(BlockPos pos, LidBlockEntity lid) {
        if (Features.BLOCK_ENTITY_CACHE.chestMesh) {
            ChestBake bake = (ChestBake)lid;
            byte mesh = bake.zakoopt$mesh();
            boolean idle = idle(lid);
            if (mesh == 1 && !idle || mesh == 2 && idle) {
                bake.zakoopt$mesh((byte)0);
                ChestMesh.dirty(pos);
            }
        }
    }
}
