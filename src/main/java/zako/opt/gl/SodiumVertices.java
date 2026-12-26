package zako.opt.gl;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import lombok.Generated;
import net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter;
import org.lwjgl.system.MemoryStack;
import ru.veylance.client.util.Exceptions;

final class SodiumVertices {
    private static final MethodHandle TRY_OF = find(true, "tryOf", MethodType.methodType(VertexBufferWriter.class, VertexConsumer.class));
    private static final MethodHandle PUSH = find(
        false, "push", MethodType.methodType(void.class, MemoryStack.class, long.class, int.class, VertexFormat.class)
    );
    private static Object lastWriter;

    private static MethodHandle find(boolean isStatic, String name, MethodType type) {
        try {
            try {
                Lookup lookup = MethodHandles.publicLookup();

                for (String candidate : new String[]{"sodium$" + name, name}) {
                    try {
                        return isStatic
                            ? lookup.findStatic(VertexBufferWriter.class, candidate, type)
                            : lookup.findVirtual(VertexBufferWriter.class, candidate, type);
                    } catch (Throwable failure) {
                        if (!(failure instanceof NoSuchMethodException noSuchMethodException)) {
                            throw Exceptions.rethrow(failure);
                        }
                    }
                }

                throw Exceptions.rethrow(new NoSuchMethodException("VertexBufferWriter." + name));
            } catch (Throwable failure2) {
                throw Exceptions.rethrow(failure2);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    static boolean accepts(VertexConsumer consumer) {
        try {
            try {
                if (consumer == lastWriter) {
                    return true;
                }

                if ((VertexBufferWriter)TRY_OF.invokeExact((VertexConsumer)consumer) == null) {
                    return false;
                }

                lastWriter = consumer;
                return true;
            } catch (Throwable failure) {
                throw Exceptions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    static void push(VertexConsumer consumer, MemoryStack stack, long src, int count, VertexFormat format) {
        try {
            try {
                VertexBufferWriter writer = consumer == lastWriter
                    ? (VertexBufferWriter)consumer
                    : (VertexBufferWriter)TRY_OF.invokeExact((VertexConsumer)consumer);
                int stride = format.getVertexSize();
                int chunk = Math.max(1, 16384 / stride);

                for (int i = 0; i < count; i += chunk) {
                    try (MemoryStack frame = stack.push()) {
                        PUSH.invokeExact(
                            (VertexBufferWriter)writer,
                            (MemoryStack)frame,
                            (long)(src + (long)i * stride),
                            (int)Math.min(chunk, count - i),
                            (VertexFormat)format
                        );
                    }
                }
            } catch (Throwable failure) {
                throw Exceptions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    @Generated
    private SodiumVertices() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
