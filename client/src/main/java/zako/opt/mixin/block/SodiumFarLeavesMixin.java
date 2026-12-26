package zako.opt.mixin.block;

import com.llamalad7.mixinextras.sugar.Local;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.Exceptions;
import zako.opt.block.FarLeaves;

@Mixin(value = BlockRenderer.class, remap = false, priority = 1100)
public class SodiumFarLeavesMixin {
    @Unique
    private BlockState zakoopt$state;
    @Unique
    private BlockPos zakoopt$pos;
    @Unique
    private final FarLeaves.Section zakoopt$section = new FarLeaves.Section();

    @Inject(require = 0, method = "renderModel", at = @At("HEAD"), cancellable = true)
    private void zakoopt$block(CallbackInfo ci, @Local(argsOnly = true) BlockState state, @Local(argsOnly = true, ordinal = 0) BlockPos pos) {
        try {
            this.zakoopt$state = state;
            this.zakoopt$pos = pos;
            if (FarLeaves.hidePlant(this.zakoopt$section, state, pos)) {
                ci.cancel();
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    @ModifyArg(
        require = 0,
        method = "processQuad",
        at = @At(
            value = "INVOKE",
            target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/terrain/material/DefaultMaterials;forChunkLayer(Lnet/minecraft/client/renderer/chunk/ChunkSectionLayer;)Lnet/caffeinemc/mods/sodium/client/render/chunk/terrain/material/Material;"
        )
    )
    private ChunkSectionLayer zakoopt$farLeaves(ChunkSectionLayer layer) {
        return FarLeaves.type(this.zakoopt$section, this.zakoopt$state, this.zakoopt$pos, layer);
    }
}
