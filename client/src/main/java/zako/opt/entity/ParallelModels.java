package zako.opt.entity;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import lombok.Generated;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelPart.Polygon;
import net.minecraft.client.model.geom.ModelPart.Vertex;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import zako.opt.feature.Features;
import zako.opt.gl.RawVertices;
import zako.opt.mixin.entity.ModelPartAccessor;
import zako.opt.particle.Workers;

public final class ParallelModels {
    public static final VertexFormat FORMAT = EntityFormat.FORMAT;
    public static final VertexFormat GLINT_FORMAT = DefaultVertexFormat.POSITION_TEX;
    public static final int MIN_SUBMITS = 24;
    private static final int FIELDS = 9;
    private static final int PAGE = 1048576;
    private static final List<ParallelModels.Job> BUILT = new ArrayList<>();
    private static final List<ParallelModels.Job> POOL = new ArrayList<>();
    private static final ThreadLocal<ParallelModels.Scratch> SCRATCH = ThreadLocal.withInitial(ParallelModels.SupplierHandler9.INSTANCE);
    private static final List<Long> PAGES = new ArrayList<>();
    private static final List<Integer> PAGE_SIZES = new ArrayList<>();
    private static int page;
    private static int pageUsed;
    private static Workers.Stream stream;

    public static boolean enabled() {
        return Features.PARALLEL_MODELS.on && !Features.ENTITY_ANIM_FREEZE.on;
    }

    public static void begin() {
        BUILT.clear();
        page = 0;
        pageUsed = 0;
        stream = Workers.stream(ParallelModels.IntConsumerHandler.INSTANCE);
    }

    public static boolean supports(VertexFormat format) {
        return format == FORMAT || format == GLINT_FORMAT;
    }

    public static ParallelModels.Job add(Model model, Object state, Pose pose, int light, int overlay, int color, TextureAtlasSprite sprite) {
        return add(model, state, pose, light, overlay, color, sprite, FORMAT);
    }

    public static ParallelModels.Job add(
        Model model, Object state, Pose pose, int light, int overlay, int color, TextureAtlasSprite sprite, VertexFormat format
    ) {
        model.setupAnim(state);
        ModelPart root = model.root();
        FlatSlot slot = (FlatSlot)(Object)root;
        ParallelModels.Flat flat = (ParallelModels.Flat)slot.zakoopt$flat();
        if (flat == null) {
            slot.zakoopt$flat(flat = new ParallelModels.Flat(root));
        }

        int n = flat.parts.length;
        if (SkinLayers.ACTIVE) {
            for (int i = 0; i < n; i++) {
                if (SkinLayers.meshed(i == 0 ? root : flat.parts[i])) {
                    return null;
                }
            }
        }

        ParallelModels.Job job;
        if (BUILT.size() < POOL.size()) {
            job = POOL.get(BUILT.size());
        } else {
            job = new ParallelModels.Job();
            POOL.add(job);
        }

        job.flat = flat;
        job.matrix = pose;
        job.light = light;
        job.overlay = overlay;
        job.color = Integer.reverseBytes(Integer.rotateLeft(color, 8));
        job.sprite = sprite;
        job.format = format;
        job.stride = format.getVertexSize();
        if (job.flags.length < n) {
            job.pose = new float[n * 9];
            job.flags = new byte[n];
        }

        int vertices = 0;

        for (int ix = 0; ix < n; ix++) {
            ModelPart p = ix == 0 ? root : flat.parts[ix];
            int o = ix * 9;
            job.pose[o] = p.x;
            job.pose[o + 1] = p.y;
            job.pose[o + 2] = p.z;
            job.pose[o + 3] = p.xRot;
            job.pose[o + 4] = p.yRot;
            job.pose[o + 5] = p.zRot;
            job.pose[o + 6] = p.xScale;
            job.pose[o + 7] = p.yScale;
            job.pose[o + 8] = p.zScale;
            job.flags[ix] = (byte)((p.visible ? 1 : 0) | (p.skipDraw ? 2 : 0));
        }

        int ix = 0;

        while (ix < n) {
            if ((job.flags[ix] & 1) == 0) {
                ix = flat.end[ix];
            } else {
                if ((job.flags[ix] & 2) == 0) {
                    vertices += flat.vertices[ix];
                }

                ix++;
            }
        }

        job.vertices = vertices;
        job.address = reserve(vertices * job.stride);
        BUILT.add(job);
        stream.publish(BUILT.size());
        return job;
    }

    public static void end() {
        Throwable error = stream.finish(BUILT.size());
        stream = null;
        if (error != null) {
            throw new RuntimeException("zakoopt parallel models", error);
        }
    }

    public static boolean emit(ParallelModels.Job job, VertexConsumer consumer, MemoryStack stack) {
        if (job.vertices == 0) {
            return true;
        }

        if (!RawVertices.accepts(consumer, job.format)) {
            return false;
        }

        stack.push();

        try {
            RawVertices.push(consumer, stack, job.address, job.vertices, job.format);
        } finally {
            stack.pop();
        }

        return true;
    }

    private static long reserve(int bytes) {
        if (page < PAGES.size() && pageUsed + bytes > PAGE_SIZES.get(page)) {
            page++;
            pageUsed = 0;
        }

        if (page == PAGES.size()) {
            int size = Math.max(1048576, bytes);
            PAGES.add(MemoryUtil.nmemAlloc(size));
            PAGE_SIZES.add(size);
        } else if (bytes > PAGE_SIZES.get(page)) {
            MemoryUtil.nmemFree(PAGES.get(page));
            PAGES.set(page, MemoryUtil.nmemAlloc(bytes));
            PAGE_SIZES.set(page, bytes);
        }

        long address = PAGES.get(page) + pageUsed;
        pageUsed += bytes;
        return address;
    }

    private static void build(ParallelModels.Job job) {
        ParallelModels.Scratch s = SCRATCH.get();
        s.poses.last().set(job.matrix);
        s.at = job.address;
        int i = 0;

        while (i < job.flat.parts.length) {
            i = part(job, s, i);
        }
    }

    private static int normal(float c) {
        return (int)(Mth.clamp(c, -1.0F, 1.0F) * 127.0F) & 0xFF;
    }

    private static int part(ParallelModels.Job job, ParallelModels.Scratch s, int i) {
        PoseStack poses = s.poses;
        ParallelModels.Flat flat = job.flat;
        int end = flat.end[i];
        if ((job.flags[i] & 1) != 0 && !flat.empty[i]) {
            float[] p = job.pose;
            int o = i * 9;
            poses.pushPose();
            poses.translate(p[o] / 16.0F, p[o + 1] / 16.0F, p[o + 2] / 16.0F);
            if (p[o + 3] != 0.0F || p[o + 4] != 0.0F || p[o + 5] != 0.0F) {
                Quaternionf rotation = s.rotation.rotationZYX(p[o + 5], p[o + 4], p[o + 3]);
                poses.last().pose().rotate(rotation);
                poses.last().normal().rotate(rotation);
            }

            if (p[o + 6] != 1.0F || p[o + 7] != 1.0F || p[o + 8] != 1.0F) {
                poses.scale(p[o + 6], p[o + 7], p[o + 8]);
            }

            if ((job.flags[i] & 2) == 0) {
                Pose pose = poses.last();
                Matrix4f matrix = pose.pose();
                Vector3f v = s.v;
                TextureAtlasSprite sprite = job.sprite;
                boolean glint = job.format == GLINT_FORMAT;

                for (ParallelModels.Cube cube : flat.cubes[i]) {
                    float[] at = s.corners;
                    if (at.length < cube.corners.length) {
                        at = s.corners = new float[cube.corners.length];
                    }

                    for (int c = 0; c < cube.corners.length; c += 3) {
                        matrix.transformPosition(cube.corners[c], cube.corners[c + 1], cube.corners[c + 2], v);
                        at[c] = v.x();
                        at[c + 1] = v.y();
                        at[c + 2] = v.z();
                    }

                    int k = 0;
                    if (glint) {
                        while (k < cube.index.length) {
                            int c = cube.index[k] * 3;
                            float u = cube.uv[k * 2];
                            float w = cube.uv[k * 2 + 1];
                            if (sprite != null) {
                                u = sprite.getU(u);
                                w = sprite.getV(w);
                            }

                            long v0 = s.at;
                            MemoryUtil.memPutFloat(v0, at[c]);
                            MemoryUtil.memPutFloat(v0 + 4L, at[c + 1]);
                            MemoryUtil.memPutFloat(v0 + 8L, at[c + 2]);
                            MemoryUtil.memPutFloat(v0 + 12L, u);
                            MemoryUtil.memPutFloat(v0 + 16L, w);
                            s.at = s.at + job.stride;
                            k++;
                        }
                    } else {
                        for (int q = 0; q < cube.sizes.length; q++) {
                            Vector3f n = pose.transformNormal(cube.normals[q * 3], cube.normals[q * 3 + 1], cube.normals[q * 3 + 2], v);
                            int normal = normal(n.x()) | normal(n.y()) << 8 | normal(n.z()) << 16;

                            for (int e = k + cube.sizes[q]; k < e; k++) {
                                int c = cube.index[k] * 3;
                                float u = cube.uv[k * 2];
                                float w = cube.uv[k * 2 + 1];
                                if (sprite != null) {
                                    u = sprite.getU(u);
                                    w = sprite.getV(w);
                                }

                                long v0 = s.at;
                                MemoryUtil.memPutFloat(v0, at[c]);
                                MemoryUtil.memPutFloat(v0 + 4L, at[c + 1]);
                                MemoryUtil.memPutFloat(v0 + 8L, at[c + 2]);
                                MemoryUtil.memPutInt(v0 + 12L, job.color);
                                MemoryUtil.memPutFloat(v0 + 16L, u);
                                MemoryUtil.memPutFloat(v0 + 20L, w);
                                MemoryUtil.memPutInt(v0 + 24L, job.overlay);
                                MemoryUtil.memPutInt(v0 + 28L, job.light);
                                MemoryUtil.memPutInt(v0 + 32L, normal);
                                s.at = s.at + job.stride;
                            }
                        }
                    }
                }
            }

            int c = i + 1;

            while (c < end) {
                c = part(job, s, c);
            }

            poses.popPose();
            return end;
        } else {
            return end;
        }
    }

    @Generated
    private ParallelModels() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static void lmb_begin_0(int i) {
        build(BUILT.get(i));
    }

    private static final class Cube {
        final float[] corners;
        final int[] index;
        final float[] uv;
        final float[] normals;
        final int[] sizes;

        Cube(ModelPart.Cube cube) {
            List<Float> corner = new ArrayList<>();
            List<Integer> idx = new ArrayList<>();
            List<Float> uvs = new ArrayList<>();
            this.normals = new float[cube.polygons.length * 3];
            this.sizes = new int[cube.polygons.length];

            for (int q = 0; q < cube.polygons.length; q++) {
                Polygon polygon = cube.polygons[q];
                this.normals[q * 3] = polygon.normal().x();
                this.normals[q * 3 + 1] = polygon.normal().y();
                this.normals[q * 3 + 2] = polygon.normal().z();
                this.sizes[q] = polygon.vertices().length;

                for (Vertex vertex : polygon.vertices()) {
                    int found = -1;

                    for (int c = 0; c < corner.size(); c += 3) {
                        if (corner.get(c) == vertex.worldX() && corner.get(c + 1) == vertex.worldY() && corner.get(c + 2) == vertex.worldZ()) {
                            found = c / 3;
                            break;
                        }
                    }

                    if (found < 0) {
                        found = corner.size() / 3;
                        corner.add(vertex.worldX());
                        corner.add(vertex.worldY());
                        corner.add(vertex.worldZ());
                    }

                    idx.add(found);
                    uvs.add(vertex.u());
                    uvs.add(vertex.v());
                }
            }

            this.corners = new float[corner.size()];

            for (int cx = 0; cx < this.corners.length; cx++) {
                this.corners[cx] = corner.get(cx);
            }

            this.index = idx.stream().mapToInt(ParallelModels.Cube.ToIntFunctionHandler.INSTANCE).toArray();
            this.uv = new float[uvs.size()];

            for (int cx = 0; cx < this.uv.length; cx++) {
                this.uv[cx] = uvs.get(cx);
            }
        }

        public static final class ToIntFunctionHandler implements ToIntFunction {
            public static final ParallelModels.Cube.ToIntFunctionHandler INSTANCE = new ParallelModels.Cube.ToIntFunctionHandler();

            @Override
            public int applyAsInt(Object obj) {
                return (Integer)obj;
            }
        }
    }

    private static final class Flat {
        final ModelPart[] parts;
        final int[] end;
        final int[] vertices;
        final boolean[] empty;
        final ParallelModels.Cube[][] cubes;

        Flat(ModelPart root) {
            List<ModelPart> list = new ArrayList<>();
            List<Integer> ends = new ArrayList<>();
            this.add(root, list, ends);
            int n = list.size();
            this.parts = list.toArray(new ModelPart[0]);
            this.end = new int[n];
            this.vertices = new int[n];
            this.empty = new boolean[n];
            this.cubes = new ParallelModels.Cube[n][];

            for (int i = 0; i < n; i++) {
                ModelPartAccessor acc = (ModelPartAccessor)(Object)this.parts[i];
                this.end[i] = ends.get(i);
                List<ModelPart.Cube> source = acc.zakoopt$cubes();
                this.cubes[i] = new ParallelModels.Cube[source.size()];

                for (int c = 0; c < this.cubes[i].length; c++) {
                    this.cubes[i][c] = new ParallelModels.Cube(source.get(c));
                    this.vertices[i] = this.vertices[i] + this.cubes[i][c].index.length;
                }

                this.empty[i] = this.cubes[i].length == 0 && acc.zakoopt$children().isEmpty();
            }

            this.parts[0] = null;
        }

        private void add(ModelPart part, List<ModelPart> list, List<Integer> ends) {
            int at = list.size();
            list.add(part);
            ends.add(0);
            Iterator it = ((ModelPartAccessor)(Object)part).zakoopt$children().values().iterator();

            while (it.hasNext()) {
                this.add((ModelPart)it.next(), list, ends);
            }

            ends.set(at, list.size());
        }
    }

    public static final class Job {
        ParallelModels.Flat flat;
        Pose matrix;
        int light;
        int overlay;
        int color;
        TextureAtlasSprite sprite;
        VertexFormat format = ParallelModels.FORMAT;
        int stride = ParallelModels.FORMAT.getVertexSize();
        float[] pose = new float[0];
        byte[] flags = new byte[0];
        int vertices;
        long address;
    }

    public static final class IntConsumerHandler implements IntConsumer {
        public static final ParallelModels.IntConsumerHandler INSTANCE = new ParallelModels.IntConsumerHandler();

        @Override
        public void accept(int i) {
            ParallelModels.lmb_begin_0(i);
        }
    }

    public static final class SupplierHandler9 implements Supplier {
        public static final ParallelModels.SupplierHandler9 INSTANCE = new ParallelModels.SupplierHandler9();

        @Override
        public Object get() {
            return new ParallelModels.Scratch();
        }
    }

    private static final class Scratch {
        final PoseStack poses = new PoseStack();
        final Quaternionf rotation = new Quaternionf();
        final Vector3f v = new Vector3f();
        float[] corners = new float[24];
        long at;
    }
}
