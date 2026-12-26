package zako.opt.mixin.entity;

import lombok.Generated;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import zako.opt.entity.AnimFreeze;
import zako.opt.entity.AnimHolder;

@Mixin(Entity.class)
public class EntityAnimHolderMixin implements AnimHolder {
    @Unique
    private AnimFreeze.Holder zakoopt$anim;

    @Generated
    @Override
    public AnimFreeze.Holder zakoopt$anim() {
        return this.zakoopt$anim;
    }

    @Generated
    @Override
    public void zakoopt$anim(AnimFreeze.Holder zakoopt$anim) {
        this.zakoopt$anim = zakoopt$anim;
    }
}
