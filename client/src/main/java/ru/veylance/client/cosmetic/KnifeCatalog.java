package ru.veylance.client.cosmetic;
import ru.veylance.client.util.ClientSupport5;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.slf4j.Logger;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class KnifeCatalog {
    private static final Logger LOGGER;
    public static final List KNIVES;
    private static final Set LOOPING_CLIPS;
    private static final Map MODELS_BY_ID;

    private KnifeCatalog() {
    }

    public static KnifeCatalog.Knife findKnife(String knifeId) {
        for (KnifeCatalog.Knife knife2 : (Iterable<KnifeCatalog.Knife>)(Object)(KNIVES)) {
            if (knife2.id().equals(knifeId)) {
                return knife2;
            }
        }

        return null;
    }

    public static synchronized KnifeCatalog.Model model(String knifeId) {
        if (MODELS_BY_ID.containsKey(knifeId)) {
            return (KnifeCatalog.Model)MODELS_BY_ID.get(knifeId);
        }

        KnifeCatalog.Model obj = null;
        KnifeCatalog.Knife knife2 = findKnife(knifeId);
        if (knife2 != null) {
            try {
                obj = load(
                    knife2, ClientSupport5.get(knifeId + ".geo"), ClientSupport5.get(knifeId + ".anim"), ClientSupport5.get(knifeId + ".png"), ClientSupport5.get(knifeId + ".disp")
                );
            } catch (Throwable failure) {
                if (!(failure instanceof Exception ex)) {
                    throw Exceptions.rethrow(failure);
                }

                LOGGER.warn("Unable to load knife {}", knifeId, ex);
            }
        }

        MODELS_BY_ID.put(knifeId, obj);
        return obj;

    }

    public static KnifeCatalog.Model load(KnifeCatalog.Knife knife, byte[] geometryBytes, byte[] animationBytes, byte[] textureBytes, byte[] displayBytes) throws IOException {
        if (geometryBytes != null && animationBytes != null && textureBytes != null) {
            BedrockModel obj = BedrockModel.parseGeometry(JsonParser.parseString(new String(geometryBytes, StandardCharsets.UTF_8)).getAsJsonObject());
            Map map = obj.clips(JsonParser.parseString(new String(animationBytes, StandardCharsets.UTF_8)).getAsJsonObject(), LOOPING_CLIPS);
            BufferedImage bufferedImage = ImageIO.read(new ByteArrayInputStream(textureBytes));
            if (bufferedImage == null) {
                throw Exceptions.rethrow(new IOException("unreadable texture"));
            } else {
                int width = bufferedImage.getWidth();
                int height = bufferedImage.getHeight();
                int[] rgb = bufferedImage.getRGB(0, 0, width, height, null, 0, width);
                JsonObject jsonObject = displayBytes == null
                    ? new JsonObject()
                    : JsonParser.parseString(new String(displayBytes, StandardCharsets.UTF_8)).getAsJsonObject();
                KnifeCatalog.Model model = new KnifeCatalog.Model(
                    knife, obj, map, rgb, width, height, readPlacement(jsonObject, "thirdperson_righthand"), readPlacement(jsonObject, "thirdperson_lefthand")
                );
                if (model.idleViewBoneIndex >= 0 && model.thirdPersonHandBoneIndex >= 0) {
                    return model;
                } else {
                    throw Exceptions.rethrow(new IOException("knife " + knife.id() + " has no idle_view / thirdperson_hand"));
                }
            }
        } else {
            return null;
        }

    }

    private static KnifeCatalog.Placement readPlacement(JsonObject display, String key) {
        if (display.has(key) && display.get(key).isJsonObject()) {
            JsonObject asJsonObject = display.getAsJsonObject(key);
            float[] floats = readVector3(asJsonObject, "translation", 0.0F);
            float[] floats2 = readVector3(asJsonObject, "rotation", 0.0F);
            float[] floats3 = readVector3(asJsonObject, "scale", 1.0F);
            return new KnifeCatalog.Placement(floats[0], floats[1], floats[2], floats2[0], floats2[1], floats2[2], floats3[0], floats3[1], floats3[2]);
        } else {
            return KnifeCatalog.Placement.HAND;
        }
    }

    private static float[] readVector3(JsonObject value, String key, float defaultComponent) {
        float[] obj = new float[]{defaultComponent, defaultComponent, defaultComponent};
        if (value.has(key) && value.get(key).isJsonArray()) {
            for (int i = 0; i < 3 && i < value.getAsJsonArray(key).size(); i++) {
                obj[i] = value.getAsJsonArray(key).get(i).getAsFloat();
            }
        }

        return obj;
    }

    public static CosmeticMesh iconMesh(KnifeCatalog.Model model, String skinId) {
        KnifeCatalog.Paint obj = model.paint(skinId);
        Matrix4f[] matrixArr = model.geometry.newPoseArray();
        model.geometry.samplePose(matrixArr, null, 0.0F, null, 0.0F, 0.0F);
        float[] floats = KnifeBladeLayout.axes(model.geometry, matrixArr);
        Vector3f vector3f = new Vector3f(floats[0], floats[1], floats[2]);
        Vector3f vector3f2 = new Vector3f(floats[3], floats[4], floats[5]);
        if (model.rightHandBoneIndex >= 0) {
            Matrix4f obj2 = model.geometry.bonePivotTransform(matrixArr, model.rightHandBoneIndex);
            if ((obj2.m30() - floats[6]) * vector3f.x + (obj2.m31() - floats[7]) * vector3f.y + (obj2.m32() - floats[8]) * vector3f.z < 0.0F) {
                vector3f.negate();
                vector3f2.negate();
            }
        }

        Vector3f obj4 = new Vector3f(vector3f).cross(vector3f2).normalize();
        Matrix4f matrix = new Matrix4f()
            .rotateZ((float)Math.toRadians(40.0))
            .rotateX((float)Math.toRadians(-22.0))
            .mul(
                new Matrix4f(
                    vector3f.x,
                    vector3f2.x,
                    obj4.x,
                    0.0F,
                    vector3f.y,
                    vector3f2.y,
                    obj4.y,
                    0.0F,
                    vector3f.z,
                    vector3f2.z,
                    obj4.z,
                    0.0F,
                    0.0F,
                    0.0F,
                    0.0F,
                    1.0F
                )
            );
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        float[] floats2 = new float[4];
        float[] floats3 = new float[4];
        float[] floats4 = new float[4];
        float[] floats5 = new float[4];
        float[] floats6 = new float[4];

        for (int i = 0; i < 2; i++) {
            boolean obj3 = i == 1;
            if (obj3 && obj.skinTexture == null) {
                break;
            }

            cosmeticMesh.texture(obj3 ? obj.skinTexture : model.textureAtlas);
            model.geometry.emitAll(matrixArr, matrix, makeSink5(obj, obj3, floats2, floats3, floats4, floats5, floats6, cosmeticMesh));
        }

        return cosmeticMesh;
    }

    private static void lmb_iconMesh_0(
        KnifeCatalog.Paint paint,
        boolean flag,
        float[] floats,
        float[] floats2,
        float[] floats3,
        float[] floats4,
        float[] floats5,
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
        if (paint.usesSkin(quad.quadId) == flag) {
            floats[i] = f;
            floats2[i] = -f2;
            floats3[i] = -f3;
            floats4[i] = flag ? paint.u(quad.quadId, i) : f4;
            floats5[i] = flag ? paint.v(quad.quadId, i) : f5;
            if (i >= 3) {
                int obj = flag ? paint.faceColor(quad.quadId) : -1;

                for (int i2 : new int[]{0, 1, 2, 0, 2, 3}) {
                    cosmeticMesh.vertex(floats[i2], floats2[i2], floats3[i2], f6, -f7, -f8, floats4[i2], floats5[i2], obj);
                }
            }
        }
    }

    public static BedrockModel.Sink makeSink5(
        KnifeCatalog.Paint paint, boolean flag, float[] floats, float[] floats2, float[] floats3, float[] floats4, float[] floats5, CosmeticMesh cosmeticMesh
    ) {
        return (_p0, _p1, _p2, _p3, _p4, _p5, _p6, _p7, _p8, _p9) -> {
            KnifeCatalog.writeValue327(
            paint,
            flag,
            floats,
            floats2,
            floats3,
            floats4,
            floats5,
            cosmeticMesh,
            _p0,
            _p1,
            _p2,
            _p3,
            _p4,
            _p5,
            _p6,
            _p7,
            _p8,
            _p9
            );
        };
    }

    public static void writeValue327(
        KnifeCatalog.Paint paint,
        boolean flag,
        float[] floats,
        float[] floats2,
        float[] floats3,
        float[] floats4,
        float[] floats5,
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
        lmb_iconMesh_0(paint, flag, floats, floats2, floats3, floats4, floats5, cosmeticMesh, quad, i, f, f2, f3, f4, f5, f6, f7, f8);
    }

    static {
        Logger logger = LogUtils.getLogger();
        LOGGER = logger;
        KnifeCatalog.Knife knife = new KnifeCatalog.Knife("karambit", "Керамбит");
        KnifeCatalog.Knife knife2 = new KnifeCatalog.Knife("butterfly", "Нож-бабочка");
        KnifeCatalog.Knife knife3 = new KnifeCatalog.Knife("m9", "Штык-нож M9");
        KnifeCatalog.Knife knife4 = new KnifeCatalog.Knife("bayonet", "Штык-нож");
        KnifeCatalog.Knife knife5 = new KnifeCatalog.Knife("talon", "Нож «Коготь»");
        KnifeCatalog.Knife knife6 = new KnifeCatalog.Knife("skeleton", "Скелетный нож");
        KnifeCatalog.Knife knife7 = new KnifeCatalog.Knife("stiletto", "Стилет");
        KnifeCatalog.Knife knife8 = new KnifeCatalog.Knife("tactical", "Охотничий нож");
        KnifeCatalog.Knife knife9 = new KnifeCatalog.Knife("css", "Классический нож");
        KnifeCatalog.Knife knife10 = new KnifeCatalog.Knife("push", "Тычковые ножи");
        List knives = List.of(knife, knife2, knife3, knife4, knife5, knife6, knife7, knife8, knife9, knife10);
        KNIVES = knives;
        Set loopingClips = Set.of("static_idle");
        LOOPING_CLIPS = loopingClips;
        HashMap modelsById = new HashMap();
        MODELS_BY_ID = modelsById;
    }

    public static final class Atlas implements CosmeticMesh.Tex {
        public final String textureKey;
        public final int[] pixels;
        public final int width;
        public final int height;
        private Identifier textureId;

        public Atlas(String str, int[] ints, int i, int i2) {
            this.textureKey = str;
            this.pixels = ints;
            this.width = i;
            this.height = i2;
        }

        @Override
        public int width() {
            return this.width;
        }

        @Override
        public int height() {
            return this.height;
        }

        @Override
        public int[] pixels() {
            return this.pixels;
        }

        @Override
        public boolean usesNearestSampling() {
            return true;
        }

        @Override
        public synchronized Identifier id() {
            if (this.textureId == null) {
                NativeImage nativeImage = new NativeImage(this.width, this.height, true);

                for (int i = 0; i < this.height; i++) {
                    for (int i2 = 0; i2 < this.width; i2++) {
                        nativeImage.setPixel(i2, i, this.pixels[i * this.width + i2]);
                    }
                }

                Identifier textureId = Identifier.fromNamespaceAndPath("veylance", "cosmetics/knife_" + this.textureKey);
                Minecraft.getInstance().getTextureManager().register(textureId, new DynamicTexture(makeSupplier3(this), nativeImage));
                this.textureId = textureId;
            }

            return this.textureId;
        }

        private String lmb_id_0() {
            return "Veylance knife " + this.textureKey;
        }

        public static Supplier<String> makeSupplier3(KnifeCatalog.Atlas atlas) {
            return new KnifeCatalog.Atlas.SupplierHandler2(atlas);
        }

        public static String readValue380(KnifeCatalog.Atlas atlas) {
            return atlas.lmb_id_0();
        }

        public static final class SupplierHandler2 implements Supplier {
            private final KnifeCatalog.Atlas capture0;

            public SupplierHandler2(KnifeCatalog.Atlas atlas) {
                this.capture0 = atlas;
            }

            @Override
            public Object get() {
                return KnifeCatalog.Atlas.readValue380(this.capture0);
            }
        }
    }

    public record Knife(String id, String name) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, KnifeCatalog.Knife.class, "id;name", "1:id\n1:name");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, KnifeCatalog.Knife.class, "id;name", "1:id\n1:name");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, KnifeCatalog.Knife.class, "id;name", "1:id\n1:name");
        }
    }

    public static final class Model {
        public final KnifeCatalog.Knife knife;
        public final BedrockModel geometry;
        public final Map clips;
        public final int[] pixels;
        public final int textureWidth;
        public final int textureHeight;
        public final KnifeCatalog.Placement rightHandPlacement;
        public final KnifeCatalog.Placement leftHandPlacement;
        public final int idleViewBoneIndex;
        public final int thirdPersonHandBoneIndex;
        public final int rightHandBoneIndex;
        public final int leftHandBoneIndex;
        public final int leftPushBoneIndex;
        public final KnifeCatalog.Atlas textureAtlas;
        private final Map paintsBySkinId = new ConcurrentHashMap();
        private KnifeBladeLayout.Layout skinLayout;

        public Model(KnifeCatalog.Knife knife2, BedrockModel bedrockModel, Map map, int[] ints, int i, int i2, KnifeCatalog.Placement placement, KnifeCatalog.Placement placement2) {
            this.knife = knife2;
            this.geometry = bedrockModel;
            this.clips = map;
            this.pixels = ints;
            this.textureWidth = i;
            this.textureHeight = i2;
            this.rightHandPlacement = placement;
            this.leftHandPlacement = placement2;
            this.textureAtlas = new KnifeCatalog.Atlas(knife2.id(), ints, i, i2);
            this.idleViewBoneIndex = bedrockModel.findBoneIndex("idle_view");
            this.thirdPersonHandBoneIndex = bedrockModel.findBoneIndex("thirdperson_hand");
            this.rightHandBoneIndex = bedrockModel.findBoneIndex("righthand_pos");
            this.leftHandBoneIndex = bedrockModel.findBoneIndex("lefthand_pos");
            this.leftPushBoneIndex = bedrockModel.findBoneIndex("push_l");
        }

        public List variants(String animationPrefix) {
            return this.clips.values().stream().filter(makePredicate7(animationPrefix)).toList();
        }

        public KnifeCatalog.Paint paint(String skinId) {
            return (Paint)(this.paintsBySkinId.computeIfAbsent(skinId, makeFunction3(this)));
        }

        private synchronized KnifeBladeLayout.Layout layout() {
            if (this.skinLayout == null) {
                this.skinLayout = KnifeBladeLayout.layout(this.knife.id(), this.geometry, this.pixels, this.textureWidth, this.textureHeight);
            }

            return this.skinLayout;
        }

        private KnifeCatalog.Paint lmb_paint_0(String str) {
            return new KnifeCatalog.Paint(this.layout(), str.equals("vanilla") ? null : ProceduralKnifeModels.skinTexture(str));
        }

        private static boolean lmb_variants_0(String str, BedrockModel.Clip clip) {
            return clip.name.equals(str) || clip.name.startsWith(str + "_");
        }

        public static Predicate<BedrockModel.Clip> makePredicate7(String str) {
            return new KnifeCatalog.Model.PredicateHandler2(str);
        }

        public static Function<String, KnifeCatalog.Paint> makeFunction3(KnifeCatalog.Model model) {
            return new KnifeCatalog.Model.FunctionHandler(model);
        }

        public static boolean readValue350(String str, BedrockModel.Clip clip) {
            return lmb_variants_0(str, clip);
        }

        public static KnifeCatalog.Paint readValue351(KnifeCatalog.Model model, String str) {
            return model.lmb_paint_0(str);
        }

        public static final class PredicateHandler2 implements Predicate {
            private final String capture0;

            public PredicateHandler2(String str) {
                this.capture0 = str;
            }

            @Override
            public boolean test(Object obj) {
                return KnifeCatalog.Model.readValue350(this.capture0, (BedrockModel.Clip)obj);
            }
        }

        public static final class FunctionHandler implements Function {
            private final KnifeCatalog.Model capture0;

            public FunctionHandler(KnifeCatalog.Model model) {
                this.capture0 = model;
            }

            @Override
            public Object apply(Object obj) {
                return KnifeCatalog.Model.readValue351(this.capture0, (String)obj);
            }
        }
    }

    public static final class Paint {
        private final KnifeBladeLayout.Layout layout;
        public final CosmeticMesh.Tex skinTexture;

        public Paint(KnifeBladeLayout.Layout layout2, CosmeticMesh.Tex tex) {
            this.layout = layout2;
            this.skinTexture = tex;
        }

        public boolean usesSkin(int quadIndex) {
            return this.skinTexture != null && this.layout.skinFaces[quadIndex];
        }

        public float u(int quadIndex, int vertexIndex) {
            return this.layout.skinUvs[quadIndex * 8 + vertexIndex * 2];
        }

        public float v(int quadIndex, int vertexIndex) {
            return this.layout.skinUvs[quadIndex * 8 + vertexIndex * 2 + 1];
        }

        public int faceColor(int quadIndex) {
            return this.layout.faceColors[quadIndex];
        }
    }

    public record Placement(float tx, float ty, float tz, float rx, float ry, float rz, float sx, float sy, float sz) {
        public static final KnifeCatalog.Placement HAND;

        @Override
        public final String toString() {
            return RecordSupport.toString(
                this, KnifeCatalog.Placement.class, "tx;ty;tz;rx;ry;rz;sx;sy;sz", "1:tx\n1:ty\n1:tz\n1:rx\n1:ry\n1:rz\n1:sx\n1:sy\n1:sz"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this, KnifeCatalog.Placement.class, "tx;ty;tz;rx;ry;rz;sx;sy;sz", "1:tx\n1:ty\n1:tz\n1:rx\n1:ry\n1:rz\n1:sx\n1:sy\n1:sz"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this, obj, KnifeCatalog.Placement.class, "tx;ty;tz;rx;ry;rz;sx;sy;sz", "1:tx\n1:ty\n1:tz\n1:rx\n1:ry\n1:rz\n1:sx\n1:sy\n1:sz"
            );
        }

        static {
            KnifeCatalog.Placement hand = new KnifeCatalog.Placement(0.0F, 0.0F, 1.0F, 90.0F, 0.0F, 0.0F, 0.7F, 0.7F, 0.7F);
            HAND = hand;
        }
    }

}
