package zako.opt.entity;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import lombok.Generated;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import zako.opt.feature.Features;
import zako.opt.gl.RawVertices;

public final class AnimFreeze {
    public static long frame;
    private static final ByteBufferBuilder SCRATCH = new ByteBufferBuilder(16384);
    private static ByteBuffer emitBuffer = MemoryUtil.memAlloc(16384);

    public static boolean freezes(Object state, Matrix4f pose) {
        if (Features.ENTITY_ANIM_FREEZE.on
            && GuiEntities.depth <= 0
            && state instanceof EntityRenderState
            && ((StateEntity)((EntityRenderState)state)).zakoopt$entity() != null) {
            float d = Features.ENTITY_ANIM_FREEZE.distance;
            return pose.m30() * pose.m30() + pose.m31() * pose.m31() + pose.m32() * pose.m32() > d * d;
        } else {
            return false;
        }
    }

    public static boolean render(
        Entity entity, Object model, RenderType type, TextureAtlasSprite sprite, Matrix4f pose, VertexConsumer target, Consumer<VertexConsumer> draw
    ) {
        float x = pose.m30();
        float y = pose.m31();
        float z = pose.m32();
        float d = Features.ENTITY_ANIM_FREEZE.distance;
        if (GuiEntities.depth <= 0 && !(x * x + y * y + z * z <= d * d) && RawVertices.accepts(target, type.format())) {
            AnimHolder owner = (AnimHolder)entity;
            AnimFreeze.Holder holder = owner.zakoopt$anim();
            if (holder == null) {
                holder = new AnimFreeze.Holder();
                owner.zakoopt$anim(holder);
            }

            AnimFreeze.Capture capture = find(holder, model, type, sprite);
            long tick = entity.level().getGameTime();
            if (capture.tick != tick) {
                BufferBuilder builder = TypeBuilders.create(SCRATCH, type);
                draw.accept(sprite == null ? builder : sprite.wrap(builder));
                capture.count = 0;

                try (MeshData mesh = builder.build()) {
                    if (mesh != null) {
                        ByteBuffer src = mesh.vertexBuffer();
                        int bytes = src.remaining();
                        if (capture.data == null || capture.data.capacity() < bytes) {
                            capture.data = ByteBuffer.allocateDirect(bytes * 2);
                        }

                        MemoryUtil.memCopy(MemoryUtil.memAddress(src), MemoryUtil.memAddress0(capture.data), bytes);
                        capture.count = mesh.drawState().vertexCount();
                    }
                }

                capture.tick = tick;
                capture.x = x;
                capture.y = y;
                capture.z = z;
            }

            if (capture.count > 0) {
                emit(capture, type.format(), x - capture.x, y - capture.y, z - capture.z, target);
            }

            return true;
        } else {
            return false;
        }
    }

    private static AnimFreeze.Capture find(AnimFreeze.Holder holder, Object model, RenderType type, TextureAtlasSprite sprite) {
        int ordinal = 0;

        for (AnimFreeze.Capture cx : holder.captures) {
            if (cx.model == model && cx.type == type && cx.sprite == sprite && cx.usedFrame == frame) {
                ordinal++;
            }
        }

        for (AnimFreeze.Capture cx : holder.captures) {
            if (cx.model == model && cx.type == type && cx.sprite == sprite && cx.ordinal == ordinal) {
                cx.usedFrame = frame;
                return cx;
            }
        }

        holder.captures.removeIf(((Predicate)((_p0) -> AnimFreeze.lmb_find_0((AnimFreeze.Capture)_p0))));
        AnimFreeze.Capture cx = new AnimFreeze.Capture();
        cx.model = model;
        cx.type = type;
        cx.sprite = sprite;
        cx.ordinal = ordinal;
        cx.usedFrame = frame;
        holder.captures.add(cx);
        return cx;
    }

    private static void emit(AnimFreeze.Capture capture, VertexFormat format, float dx, float dy, float dz, VertexConsumer target) {
        int stride = format.getVertexSize();
        int pos = TypeBuilders.positionOffset(format);
        int size = capture.count * stride;
        if (emitBuffer.capacity() < size) {
            emitBuffer = MemoryUtil.memRealloc(emitBuffer, size * 2);
        }

        long dst = MemoryUtil.memAddress0(emitBuffer);
        MemoryUtil.memCopy(MemoryUtil.memAddress0(capture.data), dst, size);
        long v = dst + pos;

        for (long end = dst + size; v < end; v += stride) {
            MemoryUtil.memPutFloat(v, MemoryUtil.memGetFloat(v) + dx);
            MemoryUtil.memPutFloat(v + 4L, MemoryUtil.memGetFloat(v + 4L) + dy);
            MemoryUtil.memPutFloat(v + 8L, MemoryUtil.memGetFloat(v + 8L) + dz);
        }

        try (MemoryStack stack = MemoryStack.stackPush()) {
            RawVertices.push(target, stack, dst, capture.count, format);
        }
    }

    @Generated
    private AnimFreeze() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static boolean lmb_find_0(AnimFreeze.Capture old) {
        return old.usedFrame < frame - 1L;
    }

    static final class Capture {
        private Object model;
        private RenderType type;
        private TextureAtlasSprite sprite;
        private int ordinal;
        private long usedFrame = -1L;
        private long tick = Long.MIN_VALUE;
        private ByteBuffer data;
        private int count;
        private float x;
        private float y;
        private float z;
    }

    public static final class Holder {
        private final List<AnimFreeze.Capture> captures = new ArrayList<>(4);
    }

}
