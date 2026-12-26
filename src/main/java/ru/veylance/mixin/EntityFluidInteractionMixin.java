package ru.veylance.mixin;

import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(EntityFluidInteraction.class)
public abstract class EntityFluidInteractionMixin {
    @Inject(method = "applyCurrentTo", at = @At("HEAD"), cancellable = true)
    private void hb692d(TagKey<Fluid> tagKey, Entity entity, double d, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep997(this, tagKey, entity, d, ci);
    }
}
