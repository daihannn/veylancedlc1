package zako.opt.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState.LayerRenderState;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import zako.opt.entity.ItemBounds;
import zako.opt.feature.Features;

@Mixin(ItemStackRenderState.class)
public class ItemStackRenderStateMixin {
    @Shadow
    private int activeLayerCount;
    @Shadow
    private LayerRenderState[] layers;

    @WrapMethod(method = "getModelBoundingBox")
    private AABB zakoopt$sharedBounds(Operation<AABB> original) {
        if (Features.MICRO_OPTS.sharedItemBounds && this.activeLayerCount == 1) {
            ItemLayerAccessor layer = (ItemLayerAccessor)this.layers[0];
            if ((layer.zakoopt$localTransform().properties() & 4) == 0) {
                return original.call();
            }

            Supplier obj = layer.zakoopt$extents();
            ItemTransform itemTransform = layer.zakoopt$itemTransform();
            Objects.requireNonNull(original);
            Operation operation = original;
            return ItemBounds.get(obj, itemTransform, () -> (AABB)operation.call());
        } else {
            return original.call();
        }
    }
}
