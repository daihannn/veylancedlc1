package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.Font.PreparedText;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.misc.NameProtectModule;

@Mixin(GuiTextRenderState.class)
public abstract class GuiTextRenderStateMixin {
    @Unique
    public boolean veylance$bypass;
    @Unique
    public boolean veylance$anarchy;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void veylance$captureBypass(CallbackInfo ci) {
        this.veylance$bypass = NameProtectModule.check139();
        this.veylance$anarchy = NameProtectModule.check138();
    }

    @WrapMethod(method = "ensurePrepared")
    private PreparedText veylance$prepareWithBypass(Operation<PreparedText> operation) {
        if (!this.veylance$bypass && !this.veylance$anarchy) {
            return operation.call();
        }

        if (this.veylance$bypass) {
            NameProtectModule.process193();
        }

        if (this.veylance$anarchy) {
            NameProtectModule.process192();
        }

        PreparedText obj;
        try {
            obj = operation.call();
        } finally {
            if (this.veylance$anarchy) {
                NameProtectModule.process194();
            }

            if (this.veylance$bypass) {
                NameProtectModule.process195();
            }
        }

        return obj;
    }
}
