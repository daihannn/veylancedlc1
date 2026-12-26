package zako.opt.entity;

import com.google.common.collect.MapMaker;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import lombok.Generated;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix4f;
import ru.veylance.client.util.RecordSupport;
import zako.opt.feature.Features;

public final class ItemLod {
    private static final float EDGE = 0.0626F;
    private static final Map<BakedQuad, ItemLod.Flat> FLAT = new MapMaker().weakKeys().makeMap();

    public static boolean applies(ItemDisplayContext context) {
        return Features.ITEM_LOD.on
            && !context.firstPerson()
            && context != ItemDisplayContext.GUI
            && (Features.ITEM_LOD.held || context != ItemDisplayContext.THIRD_PERSON_LEFT_HAND && context != ItemDisplayContext.THIRD_PERSON_RIGHT_HAND);
    }

    public static boolean far(Matrix4f m) {
        if (GuiEntities.depth > 0) {
            return false;
        }

        float d = Features.ITEM_LOD.distance;
        return m.m30() * m.m30() + m.m31() * m.m31() + m.m32() * m.m32() > d * d;
    }

    public static List<BakedQuad> flat(List<BakedQuad> quads) {
        if (quads.isEmpty()) {
            return quads;
        }

        ItemLod.Flat cached = FLAT.get(quads.getFirst());
        if (cached == null || cached.sourceSize != quads.size()) {
            cached = new ItemLod.Flat(quads.size(), compute(quads));
            FLAT.put(quads.getFirst(), cached);
        }

        return cached.quads == null ? quads : cached.quads;
    }

    private static List<BakedQuad> compute(List<BakedQuad> quads) {
        if (quads.size() < 8) {
            return null;
        }

        for (BakedQuad q : quads) {
            if (Quads.direction(q).getAxis() != Axis.Z && !thin(q)) {
                return null;
            }
        }

        List<BakedQuad> facesx = quads.stream().filter(((Predicate)((_p0) -> ItemLod.lmb_compute_0((BakedQuad)_p0)))).toList();
        return facesx.isEmpty() ? null : facesx;
    }

    private static boolean thin(BakedQuad q) {
        float minZ = Float.MAX_VALUE;
        float maxZ = -Float.MAX_VALUE;

        for (int i = 0; i < 4; i++) {
            float z = Quads.z(q, i);
            minZ = Math.min(minZ, z);
            maxZ = Math.max(maxZ, z);
        }

        return maxZ - minZ <= 0.0626F;
    }

    @Generated
    private ItemLod() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static boolean lmb_compute_0(BakedQuad q) {
        return Quads.direction(q).getAxis() == Axis.Z;
    }

    private record Flat(int sourceSize, List<BakedQuad> quads) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, ItemLod.Flat.class, "sourceSize;quads", "1:sourceSize\n1:quads");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, ItemLod.Flat.class, "sourceSize;quads", "1:sourceSize\n1:quads");
        }

        @Override
        public final boolean equals(Object o) {
            return RecordSupport.equals(this, o, ItemLod.Flat.class, "sourceSize;quads", "1:sourceSize\n1:quads");
        }
    }

}
