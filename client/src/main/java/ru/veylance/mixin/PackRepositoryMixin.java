package ru.veylance.mixin;

import net.minecraft.server.packs.repository.PackRepository;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.misc.UnhookModule;

@Mixin(PackRepository.class)
public abstract class PackRepositoryMixin {
    @Inject(method = "reload", at = @At("HEAD"))
    private void h23eb3(CallbackInfo ci) {
        UnhookModule.process202();
    }
}
