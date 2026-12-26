package zako.opt.mixin.entity;

import lombok.Generated;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import zako.opt.entity.StateEntity;

@Mixin(EntityRenderState.class)
public class EntityRenderStateEntityMixin implements StateEntity {
    @Unique
    private Entity zakoopt$entity;

    @Generated
    @Override
    public Entity zakoopt$entity() {
        return this.zakoopt$entity;
    }

    @Generated
    @Override
    public void zakoopt$entity(Entity zakoopt$entity) {
        this.zakoopt$entity = zakoopt$entity;
    }
}
