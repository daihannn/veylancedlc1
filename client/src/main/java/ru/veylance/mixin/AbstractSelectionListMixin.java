package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSelectionList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(AbstractSelectionList.class)
public abstract class AbstractSelectionListMixin {
    @Shadow
    @Final
    protected Minecraft minecraft;

    @Inject(method = "extractListBackground", at = @At("HEAD"), cancellable = true)
    private void h6e5f3(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep1027(this, graphics, ci);
    }

    @Inject(method = "extractListSeparators", at = @At("HEAD"), cancellable = true)
    private void h593b4(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep1028(this, graphics, ci);
    }
}
