package zako.opt.entity;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Supplier;
import lombok.Generated;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3fc;
import ru.veylance.client.util.RecordSupport;

public final class ItemBounds {
    private static final Map<Supplier<Vector3fc[]>, ItemBounds.Entry> BOUNDS = new IdentityHashMap<>();

    public static AABB get(Supplier<Vector3fc[]> extents, ItemTransform transform, Supplier<AABB> compute) {
        ItemBounds.Entry e = BOUNDS.get(extents);
        if (e != null && e.transform == transform) {
            return e.bounds;
        }

        AABB bounds = compute.get();
        if (BOUNDS.size() > 4096) {
            BOUNDS.clear();
        }

        BOUNDS.put(extents, new ItemBounds.Entry(transform, bounds));
        return bounds;
    }

    @Generated
    private ItemBounds() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private record Entry(ItemTransform transform, AABB bounds) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, ItemBounds.Entry.class, "transform;bounds", "1:transform\n1:bounds");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, ItemBounds.Entry.class, "transform;bounds", "1:transform\n1:bounds");
        }

        @Override
        public final boolean equals(Object o) {
            return RecordSupport.equals(this, o, ItemBounds.Entry.class, "transform;bounds", "1:transform\n1:bounds");
        }
    }
}
