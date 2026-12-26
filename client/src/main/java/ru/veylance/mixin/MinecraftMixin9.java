package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.device.GpuBackend;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.PreferredGraphicsApi;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin9 {
    @Shadow
    @Final
    public Options options;

    @WrapOperation(
        method = "<init>",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/PreferredGraphicsApi;getBackendsToTry()[Lcom/mojang/renderpearl/api/device/GpuBackend;")
    )
    private GpuBackend[] hc4200(PreferredGraphicsApi preferredGraphicsApi, Operation<GpuBackend[]> operation) {
        if (preferredGraphicsApi == PreferredGraphicsApi.OPENGL) {
            return operation.call(PreferredGraphicsApi.OPENGL);
        }

        if (this.options.preferredGraphicsBackend().get() == PreferredGraphicsApi.DEFAULT) {
            this.options.preferredGraphicsBackend().set(PreferredGraphicsApi.VULKAN);
            this.options.save();
        }

        return operation.call(PreferredGraphicsApi.VULKAN);
    }
}
