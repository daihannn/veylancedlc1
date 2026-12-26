package zako.opt.text;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.RenderSystem.AutoStorageIndexBuffer;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import it.unimi.dsi.fastutil.longs.Long2ObjectFunction;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import lombok.Generated;
import net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.gui.Font.GlyphVisitor;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.blockentity.AbstractSignRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.SignRenderState;
import net.minecraft.client.renderer.rendertype.PreparedRenderType;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.PreparedRenderType.Texture;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryUtil;
import ru.veylance.client.util.RecordSupport;
import zako.opt.MixinPlugin;
import zako.opt.feature.Features;
import zako.opt.particle.CameraPosition;

public final class SignTextMesh {
    private static final int REBUILD_BUDGET = 8192;
    private static final int OUTLINE_DISTANCE_SQ = 256;
    private static final int BLACK = DyeColor.BLACK.getTextColor();
    private static final Long2ObjectOpenHashMap<SignTextMesh.Section> SECTIONS = new Long2ObjectOpenHashMap<>();
    private static final Queue<Object[]> QUEUE = new ConcurrentLinkedQueue<>();
    private static final SubmitNodeStorage SINK = new SubmitNodeStorage();
    private static final CameraRenderState NO_CAMERA = new CameraRenderState();
    private static ClientLevel level;
    private static int generation;
    private static long frame;
    private static boolean armed;
    private static boolean skip;
    private static boolean capturing;
    private static SignTextMesh.Entry capture;
    private static final Vector3f shift = new Vector3f();

    private static boolean on() {
        return Features.SIGN_CACHE.on && !Features.shaders() && !Minecraft.getInstance().gameRenderer.useImprovedTransparency();
    }

    public static boolean bake(BlockEntity blockEntity, Object renderer) {
        if (!(blockEntity instanceof SignBlockEntity sign)) {
            return false;
        } else if (!(renderer instanceof AbstractSignRenderer<?> signRenderer)) {
            return false;
        } else {
            if (!on()) {
                return false;
            }

            queue(sign, signRenderer);
            return true;
        }
    }

    private static void queue(SignBlockEntity sign, AbstractSignRenderer<?> renderer) {
        QUEUE.add(new Object[]{sign, renderer});
    }

    public static void changed(SignBlockEntity sign) {
        if (sign.getLevel() != null && sign.getLevel().isClientSide() && RenderSystem.isOnRenderThread()) {
            SignTextMesh.Section section = SECTIONS.get(SectionPos.asLong(sign.getBlockPos()));
            SignTextMesh.Entry entry = section == null ? null : section.entries.get(sign.getBlockPos().asLong());
            if (entry != null && entry.owned) {
                BlockEntityRenderer renderer2 = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(sign);
                if (renderer2 instanceof Object && renderer2 instanceof AbstractSignRenderer renderer) {
                    queue(sign, renderer);
                }
            }
        }
    }

    public static void arm() {
        armed = true;
        if (!on()) {
            QUEUE.clear();
        } else {
            validate();

            Object[] item;
            while ((item = QUEUE.poll()) != null) {
                own((SignBlockEntity)item[0], (AbstractSignRenderer)item[1]);
            }

            int budget = 8192;

            for (SignTextMesh.Section section : SECTIONS.values()) {
                if (section.dirty && budget > 0) {
                    budget -= section.entries.size();
                    rebuild(section);
                }
            }
        }
    }

    private static void own(SignBlockEntity sign, AbstractSignRenderer renderer) {
        if (!sign.isRemoved() && sign.getLevel() == level) {
            BlockEntityRenderer raw = renderer;
            SignRenderState state = (SignRenderState)renderer.createRenderState();
            renderer.extractRenderState(sign, state, 0.0F, Vec3.ZERO, null);
            state.drawOutline = true;
            BlockPos pos = sign.getBlockPos();
            SignTextMesh.Section section = section(SectionPos.asLong(pos));
            SignTextMesh.Entry entry = section.entries.computeIfAbsent(pos.asLong(), makeLong2ObjectFunction(pos));
            entry.set(state);
            entry.owned = true;
            section.dirty = true;
            PoseStack poseStack = new PoseStack();
            poseStack.translate(pos.getX() - section.x, pos.getY() - section.y, pos.getZ() - section.z);
            capturing = true;
            skip = false;
            capture = entry;
            shift.zero();

            try {
                raw.submit(state, poseStack, SINK, NO_CAMERA);
            } finally {
                capturing = false;
                capture = null;
                SINK.getSubmitsPerOrder().clear();
            }
        }
    }

    private static SignTextMesh.Section section(long key) {
        SignTextMesh.Section section = SECTIONS.get(key);
        if (section == null) {
            SECTIONS.put(key, section = new SignTextMesh.Section(key));
        }

        return section;
    }

    public static void begin(SignRenderState state, Vec3 camera) {
        if (!capturing) {
            skip = false;
            capture = null;
            if (on()) {
                validate();
                BlockPos pos = state.blockPos;
                SignTextMesh.Section section = section(SectionPos.asLong(pos));
                section.seenFrame = frame;
                SignTextMesh.Entry entry = section.entries.get(pos.asLong());
                if (entry != null && entry.matches(state)) {
                    entry.owned = false;
                    if (!section.dirty) {
                        section.drawFrame = frame;
                        skip = !state.drawOutline || !outlinedUpClose(state.frontText) && !outlinedUpClose(state.backText);
                    }
                } else {
                    if (entry == null) {
                        section.entries.put(pos.asLong(), entry = new SignTextMesh.Entry(pos.immutable()));
                    }

                    entry.set(state);
                    entry.owned = false;
                    section.dirty = true;
                    capture = entry;
                    shift.set((float)(camera.x - section.x), (float)(camera.y - section.y), (float)(camera.z - section.z));
                }
            }
        }
    }

    private static boolean outlinedUpClose(SignText text) {
        return text != null && text.hasGlowingText() && text.getColor().getTextColor() != BLACK;
    }

    public static boolean skip() {
        return skip;
    }

    public static void line(Matrix4f pose, float x, float y, FormattedCharSequence text, int light, int color, int outline) {
        if (capture != null) {
            capture.lines.add(new SignTextMesh.Line(new Matrix4f().translation(shift).mul(pose), x, y, text, light, color, outline));
        }
    }

    public static void end() {
        if (!capturing) {
            skip = false;
            capture = null;
        }
    }

    public static void remove(BlockPos pos) {
        long key = SectionPos.asLong(pos);
        SignTextMesh.Section section = SECTIONS.get(key);
        if (section != null && section.entries.remove(pos.asLong()) != null) {
            section.dirty = true;
            if (section.entries.isEmpty()) {
                section.free();
                SECTIONS.remove(key);
            }
        }
    }

    public static void draw(RenderPass pass) {
        if (armed) {
            armed = false;
            long now = frame++;
            if (!SECTIONS.isEmpty() && on()) {
                Minecraft mc = Minecraft.getInstance();
                Vec3 camera = CameraPosition.get();
                SodiumWorldRenderer sodium = MixinPlugin.SODIUM ? SodiumWorldRenderer.instanceNullable() : null;
                List<SignTextMesh.Section> draw = new ArrayList<>();

                for (SignTextMesh.Section section : SECTIONS.values()) {
                    if ((!section.dirty || section.seenFrame != now)
                        && (
                            section.drawFrame == now
                                || section.owned
                                    && sodium != null
                                    && sodium.isBoxVisible(section.x, section.y, section.z, section.x + 16, section.y + 16, section.z + 16)
                        )) {
                        draw.add(section);
                    }
                }

                if (!draw.isEmpty()) {
                    render(draw, camera, mc, pass);
                }
            }
        }
    }

    private static void validate() {
        ClientLevel now = Minecraft.getInstance().level;
        if (now != level || generation != PreparedTextCache.generation()) {
            ObjectIterator obj = SECTIONS.values().iterator();

            while (obj.hasNext()) {
                ((SignTextMesh.Section)obj.next()).free();
            }

            SECTIONS.clear();
            level = now;
            generation = PreparedTextCache.generation();
        }
    }

    private static void rebuild(SignTextMesh.Section section) {
        section.free();
        Font font = Minecraft.getInstance().font;
        Map<RenderType, BufferBuilder> builders = new IdentityHashMap<>();
        List<ByteBufferBuilder> memory = new ArrayList<>();
        SignTextMesh.Recorder recorder = new SignTextMesh.Recorder(builders, memory, 65536);
        boolean owned = false;
        section.entries.values().removeIf(((Predicate)((_p0) -> SignTextMesh.lmb_rebuild_0((SignTextMesh.Entry)_p0))));

        try {
            for (SignTextMesh.Entry entry : section.entries.values()) {
                owned |= entry.owned;

                for (SignTextMesh.Line line : entry.lines) {
                    recorder.draw(font, line, line.bakedOutline());
                }
            }

            List<SignTextMesh.Mesh> meshesx = new ArrayList<>(builders.size());

            for (Map.Entry<RenderType, BufferBuilder> e : builders.entrySet()) {
                try (MeshData mesh = e.getValue().build()) {
                    if (mesh != null) {
                        GpuBuffer buffer = RenderSystem.getDevice().createBuffer(((Supplier)(() -> SignTextMesh.lmb_rebuild_1())), 32, mesh.vertexBuffer());
                        meshesx.add(new SignTextMesh.Mesh(e.getKey(), buffer, mesh.drawState().indexCount()));
                    }
                }
            }

            section.meshes = meshesx;
            section.owned = owned;
            bakeOutlines(section, font);
            section.dirty = false;
        } finally {
            Iterator obj = memory.iterator();

            while (obj.hasNext()) {
                ((ByteBufferBuilder)obj.next()).close();
            }
        }
    }

    private static void bakeOutlines(SignTextMesh.Section section, Font font) {
        Map<RenderType, Integer> index = new IdentityHashMap<>();
        List<RenderType> types = new ArrayList<>();
        List<List<ByteBuffer>> parts = new ArrayList<>();
        List<int[]> vertices = new ArrayList<>();
        List<SignTextMesh.Entry> outlined = new ArrayList<>();

        for (SignTextMesh.Entry entry : section.entries.values()) {
            entry.outline.clear();
            if (entry.owned) {
                Map<RenderType, BufferBuilder> builders = new IdentityHashMap<>();
                List<ByteBufferBuilder> memory = new ArrayList<>();
                SignTextMesh.Recorder recorder = new SignTextMesh.Recorder(builders, memory, 4096);

                try {
                    for (SignTextMesh.Line line : entry.lines) {
                        if (line.outline != 0 && !line.bakedOutline()) {
                            recorder.draw(font, line, true);
                        }
                    }

                    for (Map.Entry<RenderType, BufferBuilder> e : builders.entrySet()) {
                        try (MeshData mesh = e.getValue().build()) {
                            if (mesh != null) {
                                int i = index.computeIfAbsent(e.getKey(), makeFunction22(types, parts, vertices));
                                ByteBuffer src = mesh.vertexBuffer();
                                ByteBuffer copy = ByteBuffer.allocateDirect(src.remaining());
                                copy.put(src).flip();
                                parts.get(i).add(copy);
                                int count = mesh.drawState().vertexCount();
                                entry.outline.add(new int[]{i, vertices.get(i)[0], count});
                                vertices.get(i)[0] += count;
                            }
                        }
                    }
                } finally {
                    Iterator obj = memory.iterator();

                    while (obj.hasNext()) {
                        ((ByteBufferBuilder)obj.next()).close();
                    }
                }

                if (!entry.outline.isEmpty()) {
                    outlined.add(entry);
                }
            }
        }

        section.outlined = outlined;
        if (!outlined.isEmpty()) {
            List<SignTextMesh.Mesh> meshesx = new ArrayList<>(types.size());

            for (int i = 0; i < types.size(); i++) {
                int size = 0;

                for (ByteBuffer part : parts.get(i)) {
                    size += part.remaining();
                }

                ByteBuffer all = MemoryUtil.memAlloc(size);

                try {
                    for (ByteBuffer part : parts.get(i)) {
                        all.put(part);
                    }

                    all.flip();
                    GpuBuffer buffer = RenderSystem.getDevice().createBuffer(((Supplier)(() -> SignTextMesh.lmb_bakeOutlines_1())), 32, all);
                    meshesx.add(new SignTextMesh.Mesh(types.get(i), buffer, vertices.get(i)[0] / 4 * 6));
                } finally {
                    MemoryUtil.memFree(all);
                }
            }

            section.outlineMeshes = meshesx;
        }
    }

    private static GpuBufferSlice transform(SignTextMesh.Section section, Vec3 camera) {
        return RenderSystem.getDynamicUniforms()
            .writeTransform(
                RenderSystem.getModelViewMatrixCopy().translate((float)(section.x - camera.x), (float)(section.y - camera.y), (float)(section.z - camera.z))
            );
    }

    private static void render(List<SignTextMesh.Section> sections, Vec3 camera, Minecraft mc, RenderPass pass) {
        List<SignTextMesh.Draw> draws = new ArrayList<>();
        List<SignTextMesh.Draw> outlines = new ArrayList<>();
        boolean scoping = mc.player != null && mc.options.getCameraType().isFirstPerson() && mc.player.isScoping();

        for (SignTextMesh.Section section : sections) {
            if (!section.meshes.isEmpty()) {
                GpuBufferSlice transform = transform(section, camera);

                for (SignTextMesh.Mesh mesh : section.meshes) {
                    draws.add(new SignTextMesh.Draw(mesh, transform, 0, mesh.indexCount));
                }

                if (!section.outlined.isEmpty() && (scoping || !(camera.distanceToSqr(section.x + 8, section.y + 8, section.z + 8) > 900.0))) {
                    for (SignTextMesh.Entry entry : section.outlined) {
                        double dx = entry.pos.getX() + 0.5 - camera.x;
                        double dy = entry.pos.getY() + 0.5 - camera.y;
                        double dz = entry.pos.getZ() + 0.5 - camera.z;
                        if (scoping || !(dx * dx + dy * dy + dz * dz >= 256.0)) {
                            for (int[] range : entry.outline) {
                                outlines.add(new SignTextMesh.Draw(section.outlineMeshes.get(range[0]), transform, range[1], range[2] / 4 * 6));
                            }
                        }
                    }
                }
            }
        }

        submit(draws, pass);
        submit(outlines, pass);
    }

    private static void submit(List<SignTextMesh.Draw> draws, RenderPass pass) {
        Map<RenderType, List<SignTextMesh.Draw>> byType = new IdentityHashMap<>();

        for (SignTextMesh.Draw draw : draws) {
            byType.computeIfAbsent(draw.mesh.type, (java.util.function.Function<RenderType, java.util.List<Draw>>)(java.util.function.Function<?, ?>)((Function)((_p0) -> SignTextMesh.lmb_submit_0((RenderType)_p0)))).add(draw);
        }

        for (Map.Entry<RenderType, List<SignTextMesh.Draw>> e : byType.entrySet()) {
            RenderType type = e.getKey();
            int maxIndices = 0;

            for (SignTextMesh.Draw draw : e.getValue()) {
                maxIndices = Math.max(maxIndices, draw.indexCount);
            }

            AutoStorageIndexBuffer sequentialx = RenderSystem.getSequentialBuffer(type.primitiveTopology());
            GpuBuffer indices = sequentialx.getBuffer(maxIndices);
            PreparedRenderType prepared = type.prepare();
            pass.setPipeline(RenderSystem.getCompiledPipeline(prepared.pipeline()));
            RenderSystem.bindDefaultUniforms(pass);

            for (Texture texture : prepared.textures()) {
                pass.setUniform(texture.name(), texture.textureView(), texture.sampler());
            }

            pass.setIndexBuffer(indices, sequentialx.type());

            for (SignTextMesh.Draw draw : e.getValue()) {
                pass.setUniform("DynamicTransforms", draw.transform);
                pass.setVertexBuffer(0, draw.mesh.vertices.slice());
                pass.drawIndexed(draw.indexCount, 1, 0, draw.baseVertex, 0);
            }
        }
    }

    @Generated
    private SignTextMesh() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static List lmb_submit_0(RenderType t) {
        return new ArrayList();
    }

    private static String lmb_bakeOutlines_1() {
        return "ZakoOpt sign outline";
    }

    private static Integer lmb_bakeOutlines_0(List types, List parts, List vertices, RenderType t) {
        types.add(t);
        parts.add(new ArrayList());
        vertices.add(new int[1]);
        return types.size() - 1;
    }

    private static String lmb_rebuild_1() {
        return "ZakoOpt sign text";
    }

    private static boolean lmb_rebuild_0(SignTextMesh.Entry entry) {
        BlockEntity patt0$temp = level.getBlockEntity(entry.pos);
        return !(patt0$temp instanceof SignBlockEntity) || ((SignBlockEntity)patt0$temp).isRemoved();
    }

    private static SignTextMesh.Entry lmb_own_0(BlockPos pos, long k) {
        return new SignTextMesh.Entry(pos.immutable());
    }

    public static Long2ObjectFunction makeLong2ObjectFunction(BlockPos pos2) {
        return (_p0) -> SignTextMesh.lmb_own_0(pos2, _p0);
    }

    public static Function<RenderType, Integer> makeFunction22(List list, List list2, List list3) {
        return (_p0) -> SignTextMesh.lmb_bakeOutlines_0(list, list2, list3, (RenderType)_p0);
    }

    private record Draw(SignTextMesh.Mesh mesh, GpuBufferSlice transform, int baseVertex, int indexCount) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this, SignTextMesh.Draw.class, "mesh;transform;baseVertex;indexCount", "1:mesh\n1:transform\n1:baseVertex\n1:indexCount"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this, SignTextMesh.Draw.class, "mesh;transform;baseVertex;indexCount", "1:mesh\n1:transform\n1:baseVertex\n1:indexCount"
            );
        }

        @Override
        public final boolean equals(Object o) {
            return RecordSupport.equals(
                this, o, SignTextMesh.Draw.class, "mesh;transform;baseVertex;indexCount", "1:mesh\n1:transform\n1:baseVertex\n1:indexCount"
            );
        }
    }

    private static final class Entry {
        final BlockPos pos;
        Object state;
        SignText front;
        SignText back;
        int light;
        boolean filtering;
        boolean owned;
        final List<SignTextMesh.Line> lines = new ArrayList<>(8);
        final List<int[]> outline = new ArrayList<>(1);

        Entry(BlockPos pos) {
            this.pos = pos;
        }

        boolean matches(SignRenderState s) {
            return this.state == s.transformations
                && this.front == s.frontText
                && this.back == s.backText
                && this.light == s.lightCoords
                && this.filtering == s.isTextFilteringEnabled;
        }

        void set(SignRenderState s) {
            this.state = s.transformations;
            this.front = s.frontText;
            this.back = s.backText;
            this.light = s.lightCoords;
            this.filtering = s.isTextFilteringEnabled;
            this.lines.clear();
        }
    }

    private record Line(Matrix4f pose, float x, float y, FormattedCharSequence text, int light, int color, int outline) {
        boolean bakedOutline() {
            return this.outline != 0 && this.color == SignTextMesh.BLACK;
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(
                this, SignTextMesh.Line.class, "pose;x;y;text;light;color;outline", "1:pose\n1:x\n1:y\n1:text\n1:light\n1:color\n1:outline"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this, SignTextMesh.Line.class, "pose;x;y;text;light;color;outline", "1:pose\n1:x\n1:y\n1:text\n1:light\n1:color\n1:outline"
            );
        }

        @Override
        public final boolean equals(Object o) {
            return RecordSupport.equals(
                this, o, SignTextMesh.Line.class, "pose;x;y;text;light;color;outline", "1:pose\n1:x\n1:y\n1:text\n1:light\n1:color\n1:outline"
            );
        }
    }

    private record Mesh(RenderType type, GpuBuffer vertices, int indexCount) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, SignTextMesh.Mesh.class, "type;vertices;indexCount", "1:type\n1:vertices\n1:indexCount");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, SignTextMesh.Mesh.class, "type;vertices;indexCount", "1:type\n1:vertices\n1:indexCount");
        }

        @Override
        public final boolean equals(Object o) {
            return RecordSupport.equals(this, o, SignTextMesh.Mesh.class, "type;vertices;indexCount", "1:type\n1:vertices\n1:indexCount");
        }
    }

    private static final class Recorder implements GlyphVisitor {
        final Map<RenderType, BufferBuilder> builders;
        final List<ByteBufferBuilder> memory;
        final int size;
        Matrix4f pose;
        int light;
        DisplayMode mode;

        Recorder(Map<RenderType, BufferBuilder> builders, List<ByteBufferBuilder> memory, int size) {
            this.builders = builders;
            this.memory = memory;
            this.size = size;
        }

        void draw(Font font, SignTextMesh.Line line, boolean outline) {
            this.pose = line.pose;
            this.light = line.light;
            if (outline) {
                this.mode = DisplayMode.NORMAL;
                font.prepare8xTextOutline(line.text, line.x, line.y, line.outline).visit(this);
            }

            this.mode = DisplayMode.POLYGON_OFFSET;
            font.prepareText(line.text, line.x, line.y, line.color, false, false, 0).visit(this);
        }

        @Override
        public void acceptRenderable(TextRenderable renderable) {
            RenderType type = renderable.renderType(this.mode);
            BufferBuilder builder = this.builders.computeIfAbsent(type, makeFunction21(this));
            renderable.render(this.pose, builder, this.light, false);
        }

        private BufferBuilder lmb_acceptRenderable_0(RenderType t) {
            ByteBufferBuilder bytes = new ByteBufferBuilder(this.size);
            this.memory.add(bytes);
            return new BufferBuilder(bytes, t.primitiveTopology(), t.format());
        }

        public static Function<RenderType, BufferBuilder> makeFunction21(SignTextMesh.Recorder recorder) {
            return new SignTextMesh.Recorder.FunctionHandler9(recorder);
        }

        public static final class FunctionHandler9 implements Function {
            private final SignTextMesh.Recorder capture0;

            public FunctionHandler9(SignTextMesh.Recorder recorder) {
                this.capture0 = recorder;
            }

            @Override
            public Object apply(Object obj) {
                return this.capture0.lmb_acceptRenderable_0((RenderType)obj);
            }
        }
    }

    private static final class Section {
        final int x;
        final int y;
        final int z;
        final Long2ObjectOpenHashMap<SignTextMesh.Entry> entries = new Long2ObjectOpenHashMap<>();
        List<SignTextMesh.Mesh> meshes = List.of();
        List<SignTextMesh.Mesh> outlineMeshes = List.of();
        List<SignTextMesh.Entry> outlined = List.of();
        boolean dirty = true;
        boolean owned;
        long seenFrame = -1L;
        long drawFrame = -1L;

        Section(long key) {
            this.x = SectionPos.sectionToBlockCoord(SectionPos.x(key));
            this.y = SectionPos.sectionToBlockCoord(SectionPos.y(key));
            this.z = SectionPos.sectionToBlockCoord(SectionPos.z(key));
        }

        void free() {
            Iterator obj = this.meshes.iterator();

            while (obj.hasNext()) {
                ((SignTextMesh.Mesh)obj.next()).vertices.close();
            }

            obj = this.outlineMeshes.iterator();

            while (obj.hasNext()) {
                ((SignTextMesh.Mesh)obj.next()).vertices.close();
            }

            this.meshes = this.outlineMeshes = List.of();
        }
    }
}
