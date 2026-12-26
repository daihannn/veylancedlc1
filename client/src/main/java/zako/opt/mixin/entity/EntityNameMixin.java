package zako.opt.mixin.entity;

import lombok.Generated;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import zako.opt.entity.CachedName;
import zako.opt.entity.CachedRenderer;
import zako.opt.entity.PooledState;

@Mixin(Entity.class)
public class EntityNameMixin implements CachedName, CachedRenderer, PooledState {
    @Unique
    private Component zakoopt$name;
    @Unique
    private long zakoopt$nameTick = Long.MIN_VALUE;
    @Unique
    private Object zakoopt$renderer;
    @Unique
    private Object zakoopt$rendererMap;
    @Unique
    private Object zakoopt$state;
    @Unique
    private Object zakoopt$stateOwner;

    @Override
    public void zakoopt$setName(Component name, long tick) {
        this.zakoopt$name = name;
        this.zakoopt$nameTick = tick;
    }

    @Override
    public void zakoopt$setRenderer(Object renderer, Object map) {
        this.zakoopt$renderer = renderer;
        this.zakoopt$rendererMap = map;
    }

    @Override
    public void zakoopt$setState(Object state, Object owner) {
        this.zakoopt$state = state;
        this.zakoopt$stateOwner = owner;
    }

    @Generated
    @Override
    public Component zakoopt$name() {
        return this.zakoopt$name;
    }

    @Generated
    @Override
    public long zakoopt$nameTick() {
        return this.zakoopt$nameTick;
    }

    @Generated
    @Override
    public Object zakoopt$renderer() {
        return this.zakoopt$renderer;
    }

    @Generated
    @Override
    public Object zakoopt$rendererMap() {
        return this.zakoopt$rendererMap;
    }

    @Generated
    @Override
    public Object zakoopt$state() {
        return this.zakoopt$state;
    }

    @Generated
    @Override
    public Object zakoopt$stateOwner() {
        return this.zakoopt$stateOwner;
    }
}
