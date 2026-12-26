package ru.veylance.mixin;

import com.mojang.blaze3d.Blaze3D;
import java.nio.file.Path;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.FolderOpener;
import ru.veylance.client.module.misc.UnhookModule;

@Mixin(Blaze3D.class)
public abstract class Blaze3DMixin {
    @Inject(method = "openPath", at = @At("HEAD"), cancellable = true)
    private static void hc96ef(Path path, CallbackInfo ci) {
        ci.cancel();
        FolderOpener.open(UnhookModule.resolvePath2(path));

    }
}
