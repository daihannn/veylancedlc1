package zako.opt.mixin.block;

import lombok.Generated;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zako.opt.block.ChestBake;

@Mixin(EnderChestBlockEntity.class)
public class EnderChestBlockEntityBakeMixin implements ChestBake {
    @Unique
    private volatile byte zakoopt$mesh;
    @Unique
    private volatile boolean zakoopt$breaking;

    @Inject(method = "lidAnimateTick", at = @At("TAIL"))
    private static void zakoopt$bake(Level level, BlockPos pos, BlockState state, EnderChestBlockEntity blockEntity, CallbackInfo ci) {
        ChestBake.tick(pos, blockEntity);
    }

    @Generated
    @Override
    public byte zakoopt$mesh() {
        return this.zakoopt$mesh;
    }

    @Generated
    @Override
    public boolean zakoopt$breaking() {
        return this.zakoopt$breaking;
    }

    @Generated
    @Override
    public void zakoopt$mesh(byte zakoopt$mesh) {
        this.zakoopt$mesh = zakoopt$mesh;
    }

    @Generated
    @Override
    public void zakoopt$breaking(boolean zakoopt$breaking) {
        this.zakoopt$breaking = zakoopt$breaking;
    }
}
