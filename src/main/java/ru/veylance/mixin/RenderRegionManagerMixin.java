package ru.veylance.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import ru.veylance.client.ClientRuntimeAdapters;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegionManager", remap = false)
public abstract class RenderRegionManagerMixin {
    @ModifyConstant(
        method = "uploadResults(Lnet/caffeinemc/mods/sodium/client/render/chunk/region/RenderRegion;Ljava/util/Collection;Lnet/caffeinemc/mods/sodium/client/render/chunk/UniformBufferManager;)V",
        constant = @Constant(doubleValue = 768.0),
        require = 0,
        remap = false
    )
    private double hafaf4(double d) {
        return ClientRuntimeAdapters.calcScalar147(this, d);
    }
}
