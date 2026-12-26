package zako.opt.mixin.entity;

import lombok.Generated;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import zako.opt.entity.FlatSlot;

@Mixin(ModelPart.class)
public class ModelPartFlatMixin implements FlatSlot {
    @Unique
    private Object zakoopt$flat;

    @Generated
    @Override
    public Object zakoopt$flat() {
        return this.zakoopt$flat;
    }

    @Generated
    @Override
    public void zakoopt$flat(Object zakoopt$flat) {
        this.zakoopt$flat = zakoopt$flat;
    }
}
