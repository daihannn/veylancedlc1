package zako.opt.mixin.entity;

import lombok.Generated;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import zako.opt.entity.StateOwner;

@Mixin(EntityRenderState.class)
public class EntityRenderStateOwnerMixin implements StateOwner {
    @Unique
    private Object zakoopt$owner;

    @Generated
    @Override
    public Object zakoopt$owner() {
        return this.zakoopt$owner;
    }

    @Generated
    @Override
    public void zakoopt$owner(Object zakoopt$owner) {
        this.zakoopt$owner = zakoopt$owner;
    }
}
