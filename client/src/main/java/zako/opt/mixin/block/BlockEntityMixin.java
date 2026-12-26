package zako.opt.mixin.block;

import lombok.Generated;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import zako.opt.block.CachedLight;
import zako.opt.block.CachedValidity;
import zako.opt.block.ChestFunctions;
import zako.opt.block.MovingSlots;
import zako.opt.block.OcclusionSlot;
import zako.opt.block.TickCached;
import zako.opt.entity.PooledState;

@Mixin(BlockEntity.class)
public class BlockEntityMixin implements TickCached, CachedLight, CachedValidity, PooledState, ChestFunctions, MovingSlots, OcclusionSlot {
    @Unique
    private Object zakoopt$occlusion;
    @Unique
    private Object zakoopt$moving0;
    @Unique
    private Object zakoopt$moving1;
    @Unique
    private Object zakoopt$chestOpen;
    @Unique
    private Object zakoopt$chestLight;
    @Unique
    private long zakoopt$chestTick = Long.MIN_VALUE;
    @Unique
    private Object zakoopt$state;
    @Unique
    private Object zakoopt$stateOwner;
    @Unique
    private Object zakoopt$cached;
    @Unique
    private long zakoopt$cachedTick = Long.MIN_VALUE;
    @Unique
    private int zakoopt$light;
    @Unique
    private BlockState zakoopt$validState;
    @Unique
    private boolean zakoopt$valid;
    @Unique
    private long zakoopt$lightTick = Long.MIN_VALUE;
    @Unique
    private long zakoopt$distanceTick = Long.MIN_VALUE;
    @Unique
    private boolean zakoopt$inDistance;
    @Unique
    private int zakoopt$pairLight;
    @Unique
    private long zakoopt$pairLightTick = Long.MIN_VALUE;

    @Override
    public Object zakoopt$moving(int slot) {
        return slot == 0 ? this.zakoopt$moving0 : this.zakoopt$moving1;
    }

    @Override
    public void zakoopt$setMoving(int slot, Object state) {
        if (slot == 0) {
            this.zakoopt$moving0 = state;
        } else {
            this.zakoopt$moving1 = state;
        }
    }

    @Override
    public Object zakoopt$openFn(long tick) {
        return this.zakoopt$chestTick == tick ? this.zakoopt$chestOpen : null;
    }

    @Override
    public Object zakoopt$lightFn(long tick) {
        return this.zakoopt$chestTick == tick ? this.zakoopt$chestLight : null;
    }

    @Override
    public void zakoopt$setOpenFn(Object fn, long tick) {
        if (this.zakoopt$chestTick != tick) {
            this.zakoopt$chestTick = tick;
            this.zakoopt$chestLight = null;
        }

        this.zakoopt$chestOpen = fn;
    }

    @Override
    public void zakoopt$setLightFn(Object fn, long tick) {
        if (this.zakoopt$chestTick != tick) {
            this.zakoopt$chestTick = tick;
            this.zakoopt$chestOpen = null;
        }

        this.zakoopt$chestLight = fn;
    }

    @Override
    public void zakoopt$setState(Object state, Object owner) {
        this.zakoopt$state = state;
        this.zakoopt$stateOwner = owner;
    }

    @Override
    public void zakoopt$setCached(Object value, long tick) {
        this.zakoopt$cached = value;
        this.zakoopt$cachedTick = tick;
    }

    @Override
    public void zakoopt$setLight(int light, long tick) {
        this.zakoopt$light = light;
        this.zakoopt$lightTick = tick;
    }

    @Override
    public void zakoopt$setPairLight(int light, long tick) {
        this.zakoopt$pairLight = light;
        this.zakoopt$pairLightTick = tick;
    }

    @Override
    public void zakoopt$setValid(BlockState state, boolean valid) {
        this.zakoopt$validState = state;
        this.zakoopt$valid = valid;
    }

    @Override
    public void zakoopt$setInDistance(boolean inDistance, long tick) {
        this.zakoopt$inDistance = inDistance;
        this.zakoopt$distanceTick = tick;
    }

    @Override
    public void zakoopt$occlusion(Object state) {
        this.zakoopt$occlusion = state;
    }

    @Generated
    @Override
    public Object zakoopt$occlusion() {
        return this.zakoopt$occlusion;
    }

    @Generated
    public Object zakoopt$moving0() {
        return this.zakoopt$moving0;
    }

    @Generated
    public Object zakoopt$moving1() {
        return this.zakoopt$moving1;
    }

    @Generated
    public Object zakoopt$chestOpen() {
        return this.zakoopt$chestOpen;
    }

    @Generated
    public Object zakoopt$chestLight() {
        return this.zakoopt$chestLight;
    }

    @Generated
    public long zakoopt$chestTick() {
        return this.zakoopt$chestTick;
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

    @Generated
    @Override
    public Object zakoopt$cached() {
        return this.zakoopt$cached;
    }

    @Generated
    @Override
    public long zakoopt$cachedTick() {
        return this.zakoopt$cachedTick;
    }

    @Generated
    @Override
    public int zakoopt$light() {
        return this.zakoopt$light;
    }

    @Generated
    @Override
    public BlockState zakoopt$validState() {
        return this.zakoopt$validState;
    }

    @Generated
    @Override
    public boolean zakoopt$valid() {
        return this.zakoopt$valid;
    }

    @Generated
    @Override
    public long zakoopt$lightTick() {
        return this.zakoopt$lightTick;
    }

    @Generated
    @Override
    public long zakoopt$distanceTick() {
        return this.zakoopt$distanceTick;
    }

    @Generated
    @Override
    public boolean zakoopt$inDistance() {
        return this.zakoopt$inDistance;
    }

    @Generated
    @Override
    public int zakoopt$pairLight() {
        return this.zakoopt$pairLight;
    }

    @Generated
    @Override
    public long zakoopt$pairLightTick() {
        return this.zakoopt$pairLightTick;
    }
}
