package zako.opt.block;

import lombok.Generated;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.level.BaseSpawner;

public final class SpawnerCache {
    public static EntityRenderState get(BaseSpawner spawner, long tick) {
        TickCached c = (TickCached)spawner;
        return c.zakoopt$cachedTick() == tick ? (EntityRenderState)c.zakoopt$cached() : null;
    }

    public static void put(BaseSpawner spawner, long tick, EntityRenderState state) {
        ((TickCached)spawner).zakoopt$setCached(state, tick);
    }

    @Generated
    private SpawnerCache() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
