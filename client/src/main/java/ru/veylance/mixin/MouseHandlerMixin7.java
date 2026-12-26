package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.CameraSettingsModule;
import ru.veylance.client.module.player.ClickActionModule;
import ru.veylance.client.module.movement.FlyModule;
import ru.veylance.client.hud.HudRenderer;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.movement.SpiderModule;
import ru.veylance.client.util.ViewModelDragController;
import ru.veylance.client.util.Exceptions;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin7 {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void h3c3a2(long l, double d, double d2, CallbackInfo ci) {
        try {
            if (l != 0L && this.minecraft.getWindow() != null && l == this.minecraft.getWindow().handle()) {
                FlyModule flyModule = (FlyModule)ModuleRegistry.INSTANCE.getByClass(FlyModule.class);
                if (flyModule != null && flyModule.check222()) {
                    ci.cancel();
                } else if (CameraSettingsModule.check304(this.minecraft, d2)) {
                    ci.cancel();
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    @WrapWithCondition(method = "onScroll", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;setSelectedSlot(I)V"))
    private boolean h16b7f(Inventory inventory, int i) {
        return !SpiderModule.isValid16() && !ClickActionModule.check234();
    }

    @Inject(method = "onButton", at = @At("HEAD"))
    private void h0fc8f(long l, MouseButtonInfo mouseButtonInfo, int i, CallbackInfo ci) {
        if (l != 0L && this.minecraft.getWindow() != null && l == this.minecraft.getWindow().handle()) {
            ModuleRegistry.INSTANCE.update26(this.minecraft, mouseButtonInfo.button(), i);
            if (mouseButtonInfo.button() == 1 && i == 0) {
                HudRenderer.INSTANCE.endDrag();
                ViewModelDragController.release();
            }
        }
    }
}
