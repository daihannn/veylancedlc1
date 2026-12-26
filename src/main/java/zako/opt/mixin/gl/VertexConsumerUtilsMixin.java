package zako.opt.mixin.gl;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import zako.opt.feature.Features;

@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.vertex.VertexConsumerUtils", remap = false)
public class VertexConsumerUtilsMixin {
    @Unique
    private static volatile Object zakoopt$lastWriter;

    @WrapMethod(method = "convertOrLog")
    private static VertexBufferWriter zakoopt$cachedConvert(VertexConsumer consumer, Operation<VertexBufferWriter> original) {
        if (consumer == zakoopt$lastWriter && Features.WRITER_CACHE.on) {
            return (VertexBufferWriter)consumer;
        }

        VertexBufferWriter writer = original.call(consumer);
        if (writer == consumer) {
            zakoopt$lastWriter = consumer;
        }

        return writer;
    }
}
