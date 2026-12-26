package ru.veylance.mixin;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import ru.veylance.client.util.SilentHeadState;

@Mixin(LivingEntityRenderState.class)
public abstract class LivingEntityRenderStateMixin implements SilentHeadState {
    @Unique
    public boolean veylance$silentHead;
    @Unique
    public float veylance$nativeBodyPitch;

    @Override
    public boolean veylance$hasSilentHead() {
        return this.veylance$silentHead;
    }

    @Override
    public float veylance$nativeBodyPitch() {
        return this.veylance$nativeBodyPitch;
    }

    @Override
    public void veylance$captureSilentHead(boolean flag, float f) {
        this.veylance$silentHead = flag;
        this.veylance$nativeBodyPitch = f;
    }
}
