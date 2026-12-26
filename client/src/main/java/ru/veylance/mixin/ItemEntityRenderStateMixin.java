package ru.veylance.mixin;

import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import ru.veylance.client.util.ItemPhysicsState;

@Mixin(ItemEntityRenderState.class)
public abstract class ItemEntityRenderStateMixin implements ItemPhysicsState {
    @Unique
    public int veylance$id;
    @Unique
    public boolean veylance$onGround;

    @Override
    public void veylance$setPhysics(int i, boolean flag) {
        this.veylance$id = i;
        this.veylance$onGround = flag;
    }

    @Override
    public int veylance$id() {
        return this.veylance$id;
    }

    @Override
    public boolean veylance$onGround() {
        return this.veylance$onGround;
    }
}
