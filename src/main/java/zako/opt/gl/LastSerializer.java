package zako.opt.gl;

import net.caffeinemc.mods.sodium.api.vertex.serializer.VertexSerializer;
import ru.veylance.client.util.RecordSupport;

public record LastSerializer(long key, VertexSerializer serializer) {
    @Override
    public final String toString() {
        return RecordSupport.toString(this, LastSerializer.class, "key;serializer", "1:key\n1:serializer");
    }

    @Override
    public final int hashCode() {
        return RecordSupport.hashCode(this, LastSerializer.class, "key;serializer", "1:key\n1:serializer");
    }

    @Override
    public final boolean equals(Object o) {
        return RecordSupport.equals(this, o, LastSerializer.class, "key;serializer", "1:key\n1:serializer");
    }
}
