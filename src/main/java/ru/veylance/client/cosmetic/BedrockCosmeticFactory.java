package ru.veylance.client.cosmetic;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Supplier;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.slf4j.Logger;
import ru.veylance.client.util.Exceptions;

public final class BedrockCosmeticFactory {
    private static final Logger LOGGER;
    private static final String RESOURCE_ROOT = "/assets/veylance/cosmetics/pack/";
    private static final int MAX_JSON_BYTES = 4194304;
    private static final int MAX_TEXTURE_SIZE = 4096;
    private static final int MAX_BONES = 256;
    private static final int MAX_QUADS = 8192;
    private static final int MAX_TEXTURE_FRAMES = 64;
    private static final float ratio754 = -0.3F;
    private static final float ratio755 = 0.5F;
    private static final float ratio756 = 0.0F;
    private static final int ALPHA_CROP_THRESHOLD = 26;
    private static final long animationEpochNanos;
    private static final int[] QUAD_TRIANGLE_INDICES;

    private BedrockCosmeticFactory() {
    }

    public static Supplier<CosmeticModel> worn(String assetName) {
        return makeReturn47(assetName);
    }

    public static Supplier<CosmeticModel> pet(String assetName) {
        return makeReturn48(assetName);
    }

    private static CosmeticModel load(String assetName, boolean pet) {
        try (InputStream inputStream = BedrockCosmeticFactory.class.getResourceAsStream("/assets/veylance/cosmetics/pack/" + assetName + ".json")) {
            if (inputStream == null) {
                throw Exceptions.rethrow(new IOException("the file is missing"));
            } else {
                byte[] obj = inputStream.readNBytes(4194305);
                if (obj.length > 4194304) {
                    throw Exceptions.rethrow(new IOException("the file is larger than 4194304 bytes"));
                } else {
                    return build(assetName, JsonParser.parseString(new String(obj, StandardCharsets.UTF_8)).getAsJsonObject(), pet);
                }
            }
        } catch (Throwable failure) {
            if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                throw Exceptions.rethrow(failure);
            }

            Exception obj2 = (Exception)failure;
            LOGGER.warn("Unable to load cosmetic {}", assetName, obj2);
            return new CosmeticModel();
        }

    }

    public static CosmeticModel build(String assetName, JsonObject definition, boolean pet) throws IOException {
        BedrockModel obj = BedrockModel.parseGeometry(definition.getAsJsonObject("model"));
        int i = obj.bones.size();
        if (i != 0 && i <= 256 && obj.quadCount() != 0 && obj.quadCount() <= 8192) {
            BedrockCosmeticFactory.Sheet obj2 = BedrockCosmeticFactory.Sheet.read(assetName, definition);
            BedrockModel.Clip clip = null;
            BedrockModel.Clip clip2 = null;
            BedrockModel.Clip clip3 = null;
            if (definition.has("animation")) {
                JsonObject asJsonObject = definition.getAsJsonObject("animation").getAsJsonObject("animations");
                HashSet set = new HashSet();

                for (Entry entry : asJsonObject.entrySet()) {
                    JsonObject asJsonObject2 = ((JsonElement)entry.getValue()).getAsJsonObject();
                    if (asJsonObject2.has("loop")
                        && asJsonObject2.get("loop").isJsonPrimitive()
                        && asJsonObject2.getAsJsonPrimitive("loop").isBoolean()
                        && asJsonObject2.get("loop").getAsBoolean()) {
                        set.add((String)entry.getKey());
                    }
                }

                Map obj4 = obj.clips(asJsonObject, set);
                clip = pick(obj4, "idle", "main");
                if (clip == null) {
                    clip = first(obj4);
                }

                clip2 = pet ? pick(obj4, "moving", "walking", "walk", "run", "flying") : pick(obj4, "moving", "walking", "walk", "run");
                clip3 = pet ? null : pick(obj4, "elytra");
            }

            Matrix4f[] obj3 = obj.newPoseArray();
            obj.samplePose(obj3, clip, 0.0F, null, 0.0F, 0.0F);
            Matrix4f matrix = new Matrix4f().rotateY((float) Math.PI);
            CosmeticModel.Anchor anchor;
            if (pet) {
                float[] obj5 = modelBounds(obj, obj3);
                matrix.scale(numberOrDefault(definition, "scale", 1.0F))
                    .translate(-(obj5[0] + obj5[3]) / 2.0F, -(obj5[1] + obj5[4]) / 2.0F, -(obj5[2] + obj5[5]) / 2.0F);
                anchor = CosmeticModel.Anchor.ROOT;
            } else {
                boolean obj6 = numberOrDefault(definition, "pos", 1.0F) == 2.0F;
                float f = !obj6 ? -0.3F : (definition.has("version") ? 0.0F : 0.5F);
                matrix.translate(
                        16.0F * numberOrDefault(definition, "x", 0.0F),
                        16.0F * (numberOrDefault(definition, "y", 0.0F) + f),
                        16.0F * numberOrDefault(definition, "z", 0.0F)
                    )
                    .scale(numberOrDefault(definition, "scale", 1.0F));
                anchor = obj6 ? CosmeticModel.Anchor.HEAD : CosmeticModel.Anchor.BODY;
            }

            CosmeticModel cosmeticModel = new CosmeticModel();
            CosmeticMesh cosmeticMesh = new CosmeticMesh();
            cosmeticMesh.texture(obj2);
            Objects.requireNonNull(obj);
            ThreadLocal threadLocal = ThreadLocal.withInitial(makeSupplier(obj));
            boolean flag = false;

            for (int i2 = 0; i2 < i; i2++) {
                if (!obj.hasAnimatedAncestor(clip, i2) && !obj.hasAnimatedAncestor(clip2, i2) && !obj.hasAnimatedAncestor(clip3, i2)) {
                    cosmeticMesh.push().transform(new Matrix4f(matrix).mul(obj3[i2]));
                    appendBoneQuads(obj, i2, cosmeticMesh, obj2);
                    cosmeticMesh.pop();
                } else {
                    CosmeticMesh cosmeticMesh2 = new CosmeticMesh();
                    cosmeticMesh2.texture(obj2);
                    appendBoneQuads(obj, i2, cosmeticMesh2, obj2);
                    cosmeticModel.addPosedPart(anchor, cosmeticMesh2, makePose2(matrix, threadLocal, i2));
                    flag = true;
                }
            }

            cosmeticModel.addPart(anchor, cosmeticMesh);
            if (flag) {
                cosmeticModel.onTick(makeTick(obj, threadLocal, clip, clip2, clip3));
            }

            return cosmeticModel;
        } else {
            throw Exceptions.rethrow(new IOException(i + " bones and " + obj.quadCount() + " faces"));
        }

    }

    private static float time(BedrockModel.Clip clip, CosmeticPoseInputs inputs) {
        return clip == null ? 0.0F : clip.local(Math.max(0.0F, inputs.timeSeconds));
    }

    private static BedrockModel.Clip pick(Map clips, String... preferredNames) {
        for (String str : preferredNames) {
            for (Entry entry : (Iterable<Entry>)(Object)(clips.entrySet())) {
                if (key((String)entry.getKey()).equals(str)) {
                    return (BedrockModel.Clip)entry.getValue();
                }
            }
        }

        return null;
    }

    private static BedrockModel.Clip first(Map clips) {
        Set obj = Set.of("gui", "elytra", "swimming", "swimmings", "water", "sneak", "afk", "flying", "moving", "walking", "walk", "run");

        for (Entry entry : (Iterable<Entry>)(Object)(clips.entrySet())) {
            String obj2 = key((String)entry.getKey());
            if (!obj2.contains(".") && !obj.contains(obj2)) {
                return (BedrockModel.Clip)entry.getValue();
            }
        }

        return null;
    }

    private static String key(String animationName) {
        String obj = animationName.toLowerCase(Locale.ROOT);
        return obj.startsWith("animation.") ? obj.substring(obj.lastIndexOf(46) + 1) : obj;
    }

    private static float numberOrDefault(JsonObject value, String key, float defaultValue) {
        return value.has(key) && value.get(key).isJsonPrimitive() && value.getAsJsonPrimitive(key).isNumber() ? value.get(key).getAsFloat() : defaultValue;
    }

    private static void appendBoneQuads(BedrockModel model, int boneIndex, CosmeticMesh mesh, BedrockCosmeticFactory.Sheet texture) {
        Matrix4f[] obj = new Matrix4f[model.bones.size()];
        obj[boneIndex] = new Matrix4f();
        float[] floats = new float[32];
        model.emitAll(obj, new Matrix4f(), makeSink(floats, texture, mesh));
    }

    private static boolean cropToOpaqueTexels(float[] vertices, BedrockCosmeticFactory.Sheet texture) {
        int obj = vertices[14] == vertices[6] ? 3 : 1;
        int i = 4 - obj;
        float f = vertices[6];
        float f2 = vertices[7];
        float f3 = vertices[obj * 8 + 6];
        float f4 = vertices[i * 8 + 7];
        if (f != f3 && f2 != f4) {
            int obj2 = BedrockCosmeticFactory.Sheet.readWidth(texture);
            int i2 = BedrockCosmeticFactory.Sheet.readFrameHeight2(texture);
            int i3 = Math.clamp((int)Math.floor(Math.min(f, f3) * obj2), 0, obj2);
            int i4 = Math.clamp((int)Math.ceil(Math.max(f, f3) * obj2), 0, obj2);
            int i5 = Math.clamp((int)Math.floor(Math.min(f2, f4) * i2), 0, i2);
            int i6 = Math.clamp((int)Math.ceil(Math.max(f2, f4) * i2), 0, i2);
            int i7 = i4;
            int i8 = i3 - 1;
            int i9 = i6;
            int i10 = i5 - 1;
            int[] ints = BedrockCosmeticFactory.Sheet.readFramePixels(texture)[0];

            for (int i11 = i5; i11 < i6; i11++) {
                for (int i12 = i3; i12 < i4; i12++) {
                    if (ints[i11 * obj2 + i12] >>> 24 >= 26) {
                        i7 = Math.min(i7, i12);
                        i8 = Math.max(i8, i12);
                        i9 = Math.min(i9, i11);
                        i10 = Math.max(i10, i11);
                    }
                }
            }

            if (i8 < i7) {
                return false;
            }

            float obj4 = Math.max(Math.min(f, f3), (float)i7 / obj2);
            float f13 = Math.min(Math.max(f, f3), (float)(i8 + 1) / obj2);
            float f5 = Math.max(Math.min(f2, f4), (float)i9 / i2);
            float f6 = Math.min(Math.max(f2, f4), (float)(i10 + 1) / i2);
            float f7 = (obj4 - f) / (f3 - f);
            float f8 = (f13 - f) / (f3 - f);
            float f9 = (f5 - f2) / (f4 - f2);
            float f10 = (f6 - f2) / (f4 - f2);
            float[] floats = new float[]{vertices[0], vertices[1], vertices[2]};
            float[] floats2 = new float[3];
            float[] floats3 = new float[3];

            for (int i13 = 0; i13 < 3; i13++) {
                floats2[i13] = vertices[obj * 8 + i13] - floats[i13];
                floats3[i13] = vertices[i * 8 + i13] - floats[i13];
            }

            for (int i15 = 0; i15 < 4; i15++) {
                boolean obj3 = i15 == 2 || i15 == obj;
                boolean flag = i15 == 2 || i15 == i;
                float f11 = obj3 ? Math.max(f7, f8) : Math.min(f7, f8);
                float f12 = flag ? Math.max(f9, f10) : Math.min(f9, f10);

                for (int i14 = 0; i14 < 3; i14++) {
                    vertices[i15 * 8 + i14] = floats[i14] + floats2[i14] * f11 + floats3[i14] * f12;
                }

                vertices[i15 * 8 + 6] = f + (f3 - f) * f11;
                vertices[i15 * 8 + 7] = f2 + (f4 - f2) * f12;
            }

            return true;
        } else {
            return true;
        }
    }

    private static float[] modelBounds(BedrockModel model, Matrix4f[] pose) {
        float[] obj = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
        model.emitAll(pose, new Matrix4f(), makeSink2(obj));
        return obj;
    }

    private static void lmb_bounds_0(
        float[] floats, BedrockModel.Quad quad, int i, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8
    ) {
        floats[0] = Math.min(floats[0], f);
        floats[1] = Math.min(floats[1], f2);
        floats[2] = Math.min(floats[2], f3);
        floats[3] = Math.max(floats[3], f);
        floats[4] = Math.max(floats[4], f2);
        floats[5] = Math.max(floats[5], f3);
    }

    private static void lmb_quads_0(
        float[] floats,
        BedrockCosmeticFactory.Sheet sheet,
        CosmeticMesh cosmeticMesh,
        BedrockModel.Quad quad,
        int i,
        float f,
        float f2,
        float f3,
        float f4,
        float f5,
        float f6,
        float f7,
        float f8
    ) {
        int obj = i * 8;
        floats[obj] = f;
        floats[obj + 1] = f2;
        floats[obj + 2] = f3;
        floats[obj + 3] = f6;
        floats[obj + 4] = f7;
        floats[obj + 5] = f8;
        floats[obj + 6] = f4;
        floats[obj + 7] = f5 * BedrockCosmeticFactory.Sheet.readFrameCount(sheet);
        if (i >= 3 && (BedrockCosmeticFactory.Sheet.readFrameCount(sheet) != 1 || cropToOpaqueTexels(floats, sheet))) {
            for (int i2 : QUAD_TRIANGLE_INDICES) {
                int obj2 = i2 * 8;
                cosmeticMesh.vertex(
                    floats[obj2], floats[obj2 + 1], floats[obj2 + 2], floats[obj2 + 3], floats[obj2 + 4], floats[obj2 + 5], floats[obj2 + 6], floats[obj2 + 7], -1
                );
            }
        }
    }

    private static void lmb_build_1(
        BedrockModel bedrockModel, ThreadLocal threadLocal, BedrockModel.Clip clip, BedrockModel.Clip clip2, BedrockModel.Clip clip3, CosmeticPoseInputs cosmeticPoseInputs, float[] floats
    ) {
        bedrockModel.sampleBlendedPose(
            (Matrix4f[])threadLocal.get(),
            clip,
            time(clip, cosmeticPoseInputs),
            clip2,
            time(clip2, cosmeticPoseInputs),
            clip2 == null ? 0.0F : Math.clamp(cosmeticPoseInputs.walkAnimationSpeed, 0.0F, 1.0F),
            clip3,
            time(clip3, cosmeticPoseInputs),
            clip3 == null ? 0.0F : Math.clamp(cosmeticPoseInputs.airborneBlend, 0.0F, 1.0F)
        );
    }

    private static void lmb_build_0(Matrix4f matrix, ThreadLocal threadLocal, int i, Matrix4f matrix2, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        matrix2.set(matrix).mul(((Matrix4f[])threadLocal.get())[i]);
    }

    private static CosmeticModel lmb_pet_0(String str) {
        return load(str, true);
    }

    private static CosmeticModel lmb_worn_0(String str) {
        return load(str, false);
    }

    public static Supplier<CosmeticModel> makeReturn47(String str) {
        return () -> BedrockCosmeticFactory.readValue251(str);
    }

    public static Supplier<CosmeticModel> makeReturn48(String str) {
        return () -> BedrockCosmeticFactory.readValue252(str);
    }

    public static Supplier<Matrix4f[]> makeSupplier(BedrockModel bedrockModel) {
        return () -> bedrockModel.newPoseArray();
    }

    public static CosmeticModel.Pose makePose2(Matrix4f matrix, ThreadLocal threadLocal, int i) {
        return (_p0, _p1, _p2) -> { BedrockCosmeticFactory.writeValue171(matrix, threadLocal, i, _p0, _p1, _p2); };
    }

    public static CosmeticModel.Tick makeTick(
        BedrockModel bedrockModel, ThreadLocal threadLocal, BedrockModel.Clip clip, BedrockModel.Clip clip2, BedrockModel.Clip clip3
    ) {
        return (_p0, _p1) -> { BedrockCosmeticFactory.writeValue172(bedrockModel, threadLocal, clip, clip2, clip3, _p0, _p1); };
    }

    public static BedrockModel.Sink makeSink(float[] floats, BedrockCosmeticFactory.Sheet sheet, CosmeticMesh cosmeticMesh) {
        return (_p0, _p1, _p2, _p3, _p4, _p5, _p6, _p7, _p8, _p9) -> { BedrockCosmeticFactory.writeValue173(floats, sheet, cosmeticMesh, _p0, _p1, _p2, _p3, _p4, _p5, _p6, _p7, _p8, _p9); };
    }

    public static BedrockModel.Sink makeSink2(float[] floats) {
        return (_p0, _p1, _p2, _p3, _p4, _p5, _p6, _p7, _p8, _p9) -> { BedrockCosmeticFactory.writeValue174(floats, _p0, _p1, _p2, _p3, _p4, _p5, _p6, _p7, _p8, _p9); };
    }

    public static long readValue963() {
        return animationEpochNanos;
    }

    public static CosmeticModel readValue251(String str) {
        return lmb_worn_0(str);
    }

    public static CosmeticModel readValue252(String str) {
        return lmb_pet_0(str);
    }

    public static void writeValue171(Matrix4f matrix, ThreadLocal threadLocal, int i, Matrix4f matrix2, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_build_0(matrix, threadLocal, i, matrix2, cosmeticPoseInputs, floats);
    }

    public static void writeValue172(
        BedrockModel bedrockModel, ThreadLocal threadLocal, BedrockModel.Clip clip, BedrockModel.Clip clip2, BedrockModel.Clip clip3, CosmeticPoseInputs cosmeticPoseInputs, float[] floats
    ) {
        lmb_build_1(bedrockModel, threadLocal, clip, clip2, clip3, cosmeticPoseInputs, floats);
    }

    public static void writeValue173(
        float[] floats,
        BedrockCosmeticFactory.Sheet sheet,
        CosmeticMesh cosmeticMesh,
        BedrockModel.Quad quad,
        int i,
        float f,
        float f2,
        float f3,
        float f4,
        float f5,
        float f6,
        float f7,
        float f8
    ) {
        lmb_quads_0(floats, sheet, cosmeticMesh, quad, i, f, f2, f3, f4, f5, f6, f7, f8);
    }

    public static void writeValue174(
        float[] floats, BedrockModel.Quad quad, int i, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8
    ) {
        lmb_bounds_0(floats, quad, i, f, f2, f3, f4, f5, f6, f7, f8);
    }

    static {
        Logger logger = LogUtils.getLogger();
        LOGGER = logger;
        long animationEpochNanos2 = System.nanoTime();
        animationEpochNanos = animationEpochNanos2;
        int[] quadTriangleIndices = new int[]{0, 1, 2, 0, 2, 3};
        QUAD_TRIANGLE_INDICES = quadTriangleIndices;
    }

    public static final class Sheet implements CosmeticMesh.Tex {
        private final String textureKey;
        private final int width;
        private final int frameHeight;
        private final int frameCount;
        private final float frameDurationSeconds;
        private final int[][] framePixels;
        private final Identifier[] frameTextureIds;

        private Sheet(String str, int i, int i2, int[][] ints, float f) {
            this.textureKey = str;
            this.width = i;
            this.frameHeight = i2;
            this.framePixels = ints;
            this.frameCount = ints.length;
            this.frameDurationSeconds = f;
            this.frameTextureIds = new Identifier[this.frameCount];
        }

        public static BedrockCosmeticFactory.Sheet read(String assetName, JsonObject definition) throws IOException {
            byte[] obj = Base64.getDecoder().decode(definition.get("texture").getAsString());
            if (obj.length >= 24 && (obj[0] & 255) == 137 && obj[1] == 80 && obj[2] == 78 && obj[3] == 71) {
                int obj2 = readIntBigEndian(obj, 16);
                int i = readIntBigEndian(obj, 20);
                if (obj2 >= 1 && i >= 1 && obj2 <= 4096 && i <= 4096) {
                    BufferedImage obj3 = ImageIO.read(new ByteArrayInputStream(obj));
                    if (obj3 != null && obj3.getWidth() == obj2 && obj3.getHeight() == i) {
                        int obj4 = 1;
                        float f = 0.0F;
                        if (definition.has("textureAnimation")) {
                            JsonObject asJsonObject = definition.getAsJsonObject("textureAnimation");
                            int asInt = asJsonObject.get("frameCount").getAsInt();
                            f = asJsonObject.get("frameTime").getAsFloat() / 20.0F;
                            if (asInt < 1
                                || asInt > 64
                                || i % asInt != 0
                                || !(f > 0.0F)
                                || (long)asJsonObject.get("frameHeight").getAsInt() * asInt != asJsonObject.get("totalHeight").getAsInt()) {
                                throw Exceptions.rethrow(new IOException("a strip of " + asInt + " frames in a texture " + i + " high"));
                            }

                            obj4 = asInt;
                        }

                        int obj5 = i / obj4;
                        int[][] ints = new int[obj4][];

                        for (int i2 = 0; i2 < obj4; i2++) {
                            ints[i2] = obj3.getRGB(0, i2 * obj5, obj2, obj5, null, 0, obj2);
                        }

                        return new BedrockCosmeticFactory.Sheet(assetName, obj2, obj5, ints, f);
                    } else {
                        throw Exceptions.rethrow(new IOException("unreadable texture"));
                    }
                } else {
                    throw Exceptions.rethrow(new IOException("a texture of " + obj2 + " by " + i));
                }
            } else {
                throw Exceptions.rethrow(new IOException("the texture is not a PNG"));
            }

        }

        private static int readIntBigEndian(byte[] bytes, int offset) {
            return (bytes[offset] & 0xFF) << 24 | (bytes[offset + 1] & 0xFF) << 16 | (bytes[offset + 2] & 0xFF) << 8 | bytes[offset + 3] & 0xFF;
        }

        @Override
        public int width() {
            return this.width;
        }

        @Override
        public int height() {
            return this.frameHeight;
        }

        @Override
        public int[] pixels() {
            return this.framePixels[0];
        }

        @Override
        public boolean usesNearestSampling() {
            return true;
        }

        @Override
        public synchronized Identifier id() {
            int obj = this.frameCount == 1
                ? 0
                : (int)((System.nanoTime() - BedrockCosmeticFactory.readValue963()) / 1.0E9 / this.frameDurationSeconds % this.frameCount);
            if (this.frameTextureIds[obj] == null) {
                NativeImage nativeImage = new NativeImage(this.width, this.frameHeight, false);

                for (int i = 0; i < this.frameHeight; i++) {
                    for (int i2 = 0; i2 < this.width; i2++) {
                        nativeImage.setPixel(i2, i, this.framePixels[obj][i * this.width + i2]);
                    }
                }

                String obj2 = "cosmetics/pack_" + this.textureKey + (this.frameCount == 1 ? "" : "_" + obj);
                Identifier id2 = Identifier.fromNamespaceAndPath("veylance", obj2);
                Minecraft.getInstance().getTextureManager().register(id2, new DynamicTexture(makeSupplier2(obj2), nativeImage));
                this.frameTextureIds[obj] = id2;
            }

            return this.frameTextureIds[obj];
        }

        private static String lmb_id_0(String str) {
            return "Veylance " + str;
        }

        public static Supplier<String> makeSupplier2(String str) {
            return new BedrockCosmeticFactory.Sheet.SupplierHandler(str);
        }

        public static int readWidth(BedrockCosmeticFactory.Sheet sheet) {
            return sheet.width;
        }

        public static int readFrameHeight2(BedrockCosmeticFactory.Sheet sheet) {
            return sheet.frameHeight;
        }

        public static int[][] readFramePixels(BedrockCosmeticFactory.Sheet sheet) {
            return sheet.framePixels;
        }

        public static int readFrameCount(BedrockCosmeticFactory.Sheet sheet) {
            return sheet.frameCount;
        }

        public static String readValue353(String str) {
            return lmb_id_0(str);
        }

        public static final class SupplierHandler implements Supplier {
            private final String capture0;

            public SupplierHandler(String str) {
                this.capture0 = str;
            }

            @Override
            public Object get() {
                return BedrockCosmeticFactory.Sheet.readValue353(this.capture0);
            }
        }
    }
}
