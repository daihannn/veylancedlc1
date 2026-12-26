package ru.veylance.mixin;

import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import ru.veylance.client.module.visuals.ShaderESPModule;

@Mixin(ItemStackRenderState.class)
public abstract class ItemStackRenderStateMixin2 {
    @ModifyVariable(method = "submit", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private int h6b899(int i) {
        if (i == -16513786) {
            return i;
        } else {
            return i != 0 && ShaderESPModule.active() != null ? 0 : i;
        }
    }
}
