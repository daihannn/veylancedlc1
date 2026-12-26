package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.module.player.ClickActionModule;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.movement.NoSlowModule;
import ru.veylance.client.module.movement.SpiderModule;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin5 {
    @Shadow
    private int rightClickDelay;
    @Shadow
    public MultiPlayerGameMode gameMode;

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void hb8d5f(CallbackInfo ci) {
        if (ClickActionModule.check234()) {
            ci.cancel();
        } else {
            NoSlowModule noSlowModule = (NoSlowModule)ModuleRegistry.INSTANCE.getByClass(NoSlowModule.class);
            if (noSlowModule != null && noSlowModule.interceptStartUse()) {
                this.rightClickDelay = 0;
                ci.cancel();
            }
        }

    }

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void h9d6d3(CallbackInfoReturnable<Boolean> cir) {
        if (ClickActionModule.check234()) {
            cir.setReturnValue(false);
        }

    }

    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void heac23(boolean flag, CallbackInfo ci) {
        if (ClickActionModule.check234()) {
            if (this.gameMode != null && this.gameMode.isDestroying()) {
                this.gameMode.stopDestroyBlock();
            }

            ci.cancel();
        }

    }

    @WrapWithCondition(method = "handleKeybinds", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;setSelectedSlot(I)V"))
    private boolean h1c6e1(Inventory inventory, int i) {
        return !SpiderModule.isValid16() && !ClickActionModule.check234();
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void hc4971(CallbackInfo ci) {
        NoSlowModule noSlowModule = (NoSlowModule)ModuleRegistry.INSTANCE.getByClass(NoSlowModule.class);
        if (noSlowModule != null) {
            noSlowModule.afterMovement();
        }
    }

    @Inject(method = {"disconnect(Lnet/minecraft/client/gui/screens/Screen;ZZ)V", "clearClientLevel"}, at = @At("HEAD"))
    private void h4191b(CallbackInfo ci) {
        NoSlowModule noSlowModule = (NoSlowModule)ModuleRegistry.INSTANCE.getByClass(NoSlowModule.class);
        if (noSlowModule != null) {
            noSlowModule.onDisconnect();
        }
    }
}
