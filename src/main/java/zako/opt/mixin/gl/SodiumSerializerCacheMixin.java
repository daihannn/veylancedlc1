package zako.opt.mixin.gl;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.caffeinemc.mods.sodium.api.vertex.serializer.VertexSerializer;
import net.caffeinemc.mods.sodium.client.render.vertex.serializers.VertexSerializerRegistryImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import zako.opt.feature.Features;
import zako.opt.gl.LastSerializer;

@Mixin(value = VertexSerializerRegistryImpl.class, remap = false)
public class SodiumSerializerCacheMixin {
    @Unique
    private volatile LastSerializer zakoopt$last;

    @WrapOperation(
        method = "get",
        require = 0,
        at = @At(
            value = "INVOKE",
            target = "Lnet/caffeinemc/mods/sodium/client/render/vertex/serializers/VertexSerializerRegistryImpl;find(J)Lnet/caffeinemc/mods/sodium/api/vertex/serializer/VertexSerializer;"
        )
    )
    private VertexSerializer zakoopt$cached(VertexSerializerRegistryImpl registry, long key, Operation<VertexSerializer> original) {
        if (!Features.LOOKUP_CACHES.on) {
            return original.call(registry, key);
        }

        LastSerializer last = this.zakoopt$last;
        if (last != null && last.key() == key) {
            return last.serializer();
        }

        VertexSerializer serializer = original.call(registry, key);
        if (serializer != null) {
            this.zakoopt$last = new LastSerializer(key, serializer);
        }

        return serializer;
    }
}
