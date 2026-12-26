package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.player.NoDelayModule;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin3 {
    @Shadow
    private int rightClickDelay;
    @Shadow
    private long clientTickCount;
    @Unique
    public long veylance$lastUseTick = Long.MIN_VALUE;
    @Unique
    public boolean veylance$heldUse;
    @Unique
    public boolean veylance$nativeUseWasCalled;
    @Unique
    public boolean veylance$nativeUseConsumed;
    @Unique
    public boolean veylance$skippedNativeUse;
    @Unique
    public int veylance$nativeDelayBeforeUse;

    @Shadow
    private void startUseItem() {
        throw new AssertionError();
    }

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void hfab87(CallbackInfo ci) {
        NoDelayModule noDelayModule = (NoDelayModule)ModuleRegistry.INSTANCE.getByClass(NoDelayModule.class);
        if (noDelayModule != null && noDelayModule.isEnabled()) {
            if (!noDelayModule.check266((Minecraft)(Object)this)) {
                ci.cancel();
            } else {
                this.veylance$lastUseTick = this.clientTickCount;
                this.veylance$nativeDelayBeforeUse = this.rightClickDelay;
                this.veylance$nativeUseWasCalled = false;
                this.veylance$nativeUseConsumed = false;
                this.veylance$skippedNativeUse = false;
            }
        }

    }

    @Redirect(method = "handleKeybinds", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;startUseItem()V", ordinal = 1), require = 1)
    private void h33ccf(Minecraft mc) {
        this.veylance$heldUse = true;

        try {
            this.startUseItem();
        } finally {
            this.veylance$heldUse = false;
        }
    }

    @Inject(method = "startUseItem", at = @At("RETURN"))
    private void hc36f6(CallbackInfo ci) {
        NoDelayModule noDelayModule = (NoDelayModule)ModuleRegistry.INSTANCE.getByClass(NoDelayModule.class);
        if (this.veylance$heldUse
            && !this.veylance$nativeUseConsumed
            && (this.veylance$skippedNativeUse || !this.veylance$nativeUseWasCalled)
            && noDelayModule != null
            && noDelayModule.isEnabled()
            && noDelayModule.check264()) {
            this.rightClickDelay = this.veylance$nativeDelayBeforeUse;
        }
    }

    @Redirect(method = "handleKeybinds", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;rightClickDelay:I", opcode = 180), require = 1)
    private int h22ccd(Minecraft mc) {
        NoDelayModule noDelayModule = (NoDelayModule)ModuleRegistry.INSTANCE.getByClass(NoDelayModule.class);
        return noDelayModule != null && noDelayModule.check264() && noDelayModule.check266(mc) && this.veylance$lastUseTick != this.clientTickCount
            ? 0
            : this.rightClickDelay;
    }

    @Redirect(
        method = "startUseItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;interact(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/EntityHitResult;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;"
        ),
        require = 1
    )
    private InteractionResult hdb964(MultiPlayerGameMode multiPlayerGameMode, Player player, Entity entity, EntityHitResult entityHitResult, InteractionHand interactionHand) {
        Minecraft obj = (Minecraft)(Object)this;
        NoDelayModule noDelayModule = (NoDelayModule)ModuleRegistry.INSTANCE.getByClass(NoDelayModule.class);
        if (noDelayModule != null && noDelayModule.check266(obj)) {
            boolean obj2 = noDelayModule.check267(obj, interactionHand);
            if (!this.veylance$canUse(noDelayModule, obj2)) {
                return InteractionResult.FAIL;
            }

            this.veylance$nativeUseWasCalled = true;
            InteractionResult interactionResult = multiPlayerGameMode.interact(player, entity, entityHitResult, interactionHand);
            this.veylance$nativeUseConsumed = this.veylance$nativeUseConsumed | interactionResult.consumesAction();
            noDelayModule.update162(obj, obj2, interactionResult);
            return interactionResult;
        } else {
            return multiPlayerGameMode.interact(player, entity, entityHitResult, interactionHand);
        }
    }

    @Redirect(
        method = "startUseItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;useItemOn(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;"
        ),
        require = 1
    )
    private InteractionResult h9307a(MultiPlayerGameMode multiPlayerGameMode, LocalPlayer player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        Minecraft obj = (Minecraft)(Object)this;
        NoDelayModule noDelayModule = (NoDelayModule)ModuleRegistry.INSTANCE.getByClass(NoDelayModule.class);
        if (noDelayModule != null && noDelayModule.check266(obj)) {
            boolean obj2 = noDelayModule.check267(obj, interactionHand);
            if (!this.veylance$canUse(noDelayModule, obj2)) {
                return InteractionResult.FAIL;
            }

            this.veylance$nativeUseWasCalled = true;
            InteractionResult interactionResult = multiPlayerGameMode.useItemOn(player, interactionHand, blockHitResult);
            this.veylance$nativeUseConsumed = this.veylance$nativeUseConsumed | interactionResult.consumesAction();
            noDelayModule.update162(obj, obj2, interactionResult);
            return interactionResult;
        } else {
            return multiPlayerGameMode.useItemOn(player, interactionHand, blockHitResult);
        }
    }

    @Redirect(
        method = "startUseItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;useItem(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;"
        ),
        require = 1
    )
    private InteractionResult hce374(MultiPlayerGameMode multiPlayerGameMode, Player player, InteractionHand interactionHand) {
        Minecraft obj = (Minecraft)(Object)this;
        NoDelayModule noDelayModule = (NoDelayModule)ModuleRegistry.INSTANCE.getByClass(NoDelayModule.class);
        if (noDelayModule != null && noDelayModule.check266(obj)) {
            boolean obj2 = noDelayModule.check267(obj, interactionHand);
            if (!this.veylance$canUse(noDelayModule, obj2)) {
                return InteractionResult.FAIL;
            }

            this.veylance$nativeUseWasCalled = true;
            InteractionResult interactionResult = multiPlayerGameMode.useItem(player, interactionHand);
            this.veylance$nativeUseConsumed = this.veylance$nativeUseConsumed | interactionResult.consumesAction();
            noDelayModule.update162(obj, obj2, interactionResult);
            return interactionResult;
        } else {
            return multiPlayerGameMode.useItem(player, interactionHand);
        }
    }

    @Unique
    private boolean veylance$canUse(NoDelayModule noDelayModule, boolean flag) {
        if (noDelayModule.check265(flag)) {
            return noDelayModule.check269(flag);
        } else if (this.veylance$heldUse && this.veylance$nativeDelayBeforeUse != 0) {
            this.veylance$skippedNativeUse = true;
            return false;
        } else {
            return true;
        }
    }
}
