package ru.veylance.mixin;

import net.minecraft.client.renderer.item.ItemStackRenderState.LayerRenderState;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LayerRenderState.class)
public interface ItemStackRenderStateLayerRenderStateAccessor {
    @Accessor("localTransform")
    Matrix4f veylance$getLocalTransform();

    @Accessor("itemTransform")
    ItemTransform veylance$getItemTransform();
}
