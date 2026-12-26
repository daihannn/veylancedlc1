package ru.veylance.client.cosmetic;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Supplier;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3f;
import org.joml.Vector3f;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class AnimatedCosmeticAsset implements CosmeticMesh.Tex {
    public static final int count388 = 1;
    public static final int count389 = 2;
    public static final float[][] ratioArray53;
    public static final int count390 = 1;
    public static final int count391 = 2;
    public static final int count392 = 4;
    public static final int count393 = 8;
    public static final int count394 = 16;
    private static final String[] labelArray44;
    private static final float[][] ratioArray54;
    private static final int[][] countArray21;
    public final String name;
    public final int textureWidth;
    public final int textureHeight;
    private int[] texturePixels;
    private byte[] textureBytes;
    private Identifier textureId;
    public final int boneCount;
    public final String[] boneNames;
    public final int[] boneParents;
    public final int[] countArray22;
    public final int[] countArray23;
    public final float[] ratioArray55;
    public final float[] ratioArray56;
    public final float[] ratioArray57;
    public final AnimatedCosmeticAsset.Driver[] driverArray;
    public final int count395;
    public final float[] ratioArray58;
    public final float[] ratioArray59;
    public final float[] ratioArray60;
    public final int[] countArray24;
    public final int[] countArray25;
    public final Map clips = new HashMap();
    public final int hiddenParts;
    public final float[] weaponGrip;
    public final float weaponAngle;
    public final float weaponRoll;
    public final float weaponScale;
    public final String arrowBone;
    public final float petScale;
    public final float petHover;
    public final boolean walkingPet;

    private AnimatedCosmeticAsset(String str, JsonObject jsonObject, byte[] bytes) {
        this.name = str;
        this.textureBytes = bytes;
        JsonObject jsonObject2 = resolveJsonObject(jsonObject, "texture");
        float[] floats = compute95(jsonObject2 == null ? null : jsonObject2.get("size"), 2, 64.0F);
        this.textureWidth = Math.max(1, (int)floats[0]);
        this.textureHeight = Math.max(1, (int)floats[1]);
        JsonArray jsonArray = jsonObject.has("bones") && jsonObject.get("bones").isJsonArray() ? jsonObject.getAsJsonArray("bones") : new JsonArray();
        this.boneCount = Math.max(1, jsonArray.size());
        this.boneNames = new String[this.boneCount];
        this.boneParents = new int[this.boneCount];
        this.countArray22 = new int[this.boneCount];
        this.countArray23 = new int[this.boneCount];
        this.ratioArray55 = new float[this.boneCount * 3];
        this.ratioArray56 = new float[this.boneCount * 3];
        this.driverArray = new AnimatedCosmeticAsset.Driver[this.boneCount];
        this.ratioArray57 = new float[this.boneCount * 4];
        Arrays.fill(this.driverArray, AnimatedCosmeticAsset.Driver.NONE);
        Arrays.fill(this.countArray22, -1);
        Arrays.fill(this.boneParents, -1);
        Arrays.fill(this.countArray23, -1);
        this.boneNames[0] = "root";
        HashMap map = new HashMap();

        for (int i = 0; i < jsonArray.size(); i++) {
            JsonObject asJsonObject = jsonArray.get(i).getAsJsonObject();
            this.boneNames[i] = resolveLabel30(asJsonObject, "name", "bone" + i);
            Integer i2 = (Integer)map.get(resolveLabel30(asJsonObject, "parent", ""));
            this.boneParents[i] = i2 == null ? -1 : i2;
            float[] floats2 = compute95(asJsonObject.get("pivot"), 3, 0.0F);
            float[] floats3 = compute95(asJsonObject.get("rotation"), 3, 0.0F);

            for (int i3 = 0; i3 < 3; i3++) {
                this.ratioArray55[i * 3 + i3] = floats2[i3];
                this.ratioArray56[i * 3 + i3] = (float)Math.toRadians(floats3[i3]);
            }

            this.countArray22[i] = this.boneParents[i] < 0 ? computeIndex70(resolveLabel30(asJsonObject, "anchor", null)) : -1;
            this.countArray23[i] = this.boneParents[i] >= 0 ? this.countArray23[this.boneParents[i]] : this.countArray22[i];
            JsonObject jsonObject3 = resolveJsonObject(asJsonObject, "driver");
            if (jsonObject3 != null) {
                this.driverArray[i] = resolveDriver(resolveLabel30(jsonObject3, "type", "none"));
                System.arraycopy(compute95(jsonObject3.get("args"), 4, 0.0F), 0, this.ratioArray57, i * 4, 4);
            }

            map.put(this.boneNames[i], i);
        }

        ArrayList obj = new ArrayList();
        ArrayList list = new ArrayList();
        ArrayList list2 = new ArrayList();
        ArrayList list3 = new ArrayList();

        for (int i4 = 0; i4 < jsonArray.size(); i4++) {
            JsonObject asJsonObject2 = jsonArray.get(i4).getAsJsonObject();
            if (asJsonObject2.has("cubes") && asJsonObject2.get("cubes").isJsonArray()) {
                for (JsonElement jsonElement : asJsonObject2.getAsJsonArray("cubes")) {
                    if (jsonElement.isJsonObject()) {
                        this.cube(jsonElement.getAsJsonObject(), i4, obj, list, list2, list3);
                    }
                }
            }
        }

        this.count395 = obj.size();
        this.ratioArray58 = new float[this.count395 * 12];
        this.ratioArray59 = new float[this.count395 * 8];
        this.ratioArray60 = new float[this.count395 * 3];
        this.countArray24 = new int[this.count395];
        this.countArray25 = new int[this.count395];

        for (int i5 = 0; i5 < this.count395; i5++) {
            System.arraycopy(obj.get(i5), 0, this.ratioArray58, i5 * 12, 12);
            System.arraycopy(list.get(i5), 0, this.ratioArray59, i5 * 8, 8);
            System.arraycopy(list2.get(i5), 0, this.ratioArray60, i5 * 3, 3);
            this.countArray24[i5] = ((int[])list3.get(i5))[0];
            this.countArray25[i5] = ((int[])list3.get(i5))[1];
        }

        JsonObject obj2 = resolveJsonObject(jsonObject, "clips");
        if (obj2 != null) {
            for (Entry entry : obj2.entrySet()) {
                if (((JsonElement)entry.getValue()).isJsonObject()) {
                    this.clips.put((String)entry.getKey(), this.resolveClip(((JsonElement)entry.getValue()).getAsJsonObject(), map));
                }
            }
        }

        int hiddenParts = 0;
        if (jsonObject.has("hides") && jsonObject.get("hides").isJsonArray()) {
            Iterator obj3 = jsonObject.getAsJsonArray("hides").iterator();

            while (obj3.hasNext()) {
                String asString = ((JsonElement)obj3.next()).getAsString();
                switch (asString) {
                    case "hat":
                        hiddenParts |= 1;
                        break;
                    case "jacket":
                        hiddenParts |= 2;
                        break;
                    case "sleeves":
                        hiddenParts |= 4;
                        break;
                    case "pants":
                        hiddenParts |= 8;
                        break;
                    case "cape":
                        hiddenParts |= 16;
                }
            }
        }

        this.hiddenParts = hiddenParts;
        JsonObject jsonObject4 = resolveJsonObject(jsonObject, "weapon");
        this.weaponGrip = compute95(jsonObject4 == null ? null : jsonObject4.get("grip"), 3, 8.0F);
        this.weaponAngle = jsonObject4 == null ? 0.0F : compute96(jsonObject4, "angle", 0.0F);
        this.weaponScale = jsonObject4 == null ? 1.0F : compute96(jsonObject4, "scale", 1.0F);
        this.weaponRoll = jsonObject4 == null ? 0.0F : compute96(jsonObject4, "roll", 0.0F);
        this.arrowBone = jsonObject4 == null ? null : resolveLabel30(jsonObject4, "arrowBone", null);
        JsonObject jsonObject5 = resolveJsonObject(jsonObject, "pet");
        this.petScale = jsonObject5 == null ? 1.0F : compute96(jsonObject5, "scale", 1.0F);
        this.petHover = jsonObject5 == null ? 0.0F : compute96(jsonObject5, "hover", 0.0F);
        this.walkingPet = jsonObject5 != null && "walker".equals(resolveLabel30(jsonObject5, "kind", ""));
    }

    public static AnimatedCosmeticAsset parse(String name, byte[] modelBytes, byte[] textureBytes) {
        return new AnimatedCosmeticAsset(name, JsonParser.parseString(new String(modelBytes, StandardCharsets.UTF_8)).getAsJsonObject(), textureBytes);

    }

    private void cube(JsonObject jsonObject, int i, List list, List list2, List list3, List list4) {
        float[] obj = compute95(jsonObject.get("from"), 3, 0.0F);
        float[] floats = compute95(jsonObject.get("size"), 3, 0.0F);
        float f = compute96(jsonObject, "inflate", 0.0F);
        boolean flag = hasMatch9(jsonObject, "mirror");
        int i2 = (hasMatch9(jsonObject, "glow") ? 1 : 0) | (!hasMatch9(jsonObject, "translucent") && !hasMatch9(jsonObject, "glass") ? 0 : 2);
        float f2 = obj[0] - f;
        float f3 = obj[1] - f;
        float f4 = obj[2] - f;
        float f5 = obj[0] + floats[0] + f;
        float f6 = obj[1] + floats[1] + f;
        float f7 = obj[2] + floats[2] + f;
        if (flag) {
            float obj2 = f5;
            f5 = f2;
            f2 = obj2;
        }

        float[][] obj4 = new float[][]{
            {f2, f3, f4},
            {f5, f3, f4},
            {f5, f6, f4},
            {f2, f6, f4},
            {f2, f3, f7},
            {f5, f3, f7},
            {f5, f6, f7},
            {f2, f6, f7}
        };
        float[] floats2 = compute95(jsonObject.get("rotation"), 3, 0.0F);
        Matrix3f matrix3f = null;
        if (floats2[0] != 0.0F || floats2[1] != 0.0F || floats2[2] != 0.0F) {
            float[] obj3 = compute95(jsonObject.get("origin"), 3, 0.0F);
            matrix3f = new Matrix3f().rotationZYX((float)Math.toRadians(floats2[2]), (float)Math.toRadians(floats2[1]), (float)Math.toRadians(floats2[0]));
            Vector3f vector3f = new Vector3f();

            for (float[] floats3 : obj4) {
                vector3f.set(floats3[0] - obj3[0], floats3[1] - obj3[1], floats3[2] - obj3[2]);
                matrix3f.transform(vector3f);
                floats3[0] = vector3f.x + obj3[0];
                floats3[1] = vector3f.y + obj3[1];
                floats3[2] = vector3f.z + obj3[2];
            }
        }

        JsonObject obj5 = resolveJsonObject(jsonObject, "faces");

        for (int i3 = 0; i3 < 6; i3++) {
            float[] obj6 = compute94(jsonObject, obj5, floats, i3);
            if (obj6 != null) {
                float[] obj7 = new float[12];

                for (int i4 = 0; i4 < 4; i4++) {
                    float[] obj9 = obj4[countArray21[i3][flag ? 3 - i4 : i4]];
                    obj7[i4 * 3] = obj9[0];
                    obj7[i4 * 3 + 1] = obj9[1];
                    obj7[i4 * 3 + 2] = obj9[2];
                }

                float obj8 = obj6[0] / this.textureWidth;
                float f10 = obj6[1] / this.textureHeight;
                float f8 = obj6[2] / this.textureWidth;
                float f9 = obj6[3] / this.textureHeight;
                float[] floats4 = flag
                    ? new float[]{f8, f9, obj8, f9, obj8, f10, f8, f10}
                    : new float[]{f8, f10, obj8, f10, obj8, f9, f8, f9};
                Vector3f vector3f2 = new Vector3f(ratioArray54[i3][0] * (flag ? -1 : 1), ratioArray54[i3][1], ratioArray54[i3][2]);
                if (matrix3f != null) {
                    matrix3f.transform(vector3f2);
                }

                list.add(obj7);
                list2.add(floats4);
                list3.add(new float[]{vector3f2.x, vector3f2.y, vector3f2.z});
                list4.add(new int[]{i, i2});
            }
        }
    }

    private static float[] compute94(JsonObject jsonObject, JsonObject jsonObject2, float[] floats, int i) {
        if (jsonObject2 == null) {
            if (jsonObject.has("uv") && jsonObject.get("uv").isJsonArray()) {
                float[] obj2 = compute95(jsonObject.get("uv"), 2, 0.0F);
                float f = obj2[0];
                float f2 = obj2[1];
                float f3 = floats[0];
                float f4 = floats[1];
                float f5 = floats[2];

                return switch (i) {
                    case 0 -> new float[]{f + f5, f2, f + f5 + f3, f2 + f5};
                    case 1 -> new float[]{f + f5 + f3, f2 + f5, f + f5 + f3 + f3, f2};
                    case 2 -> new float[]{f, f2 + f5, f + f5, f2 + f5 + f4};
                    case 3 -> new float[]{f + f5, f2 + f5, f + f5 + f3, f2 + f5 + f4};
                    case 4 -> new float[]{f + f5 + f3, f2 + f5, f + f5 + f3 + f5, f2 + f5 + f4};
                    default -> new float[]{f + f5 + f3 + f5, f2 + f5, f + f5 + f3 + f5 + f3, f2 + f5 + f4};
                };
            } else {
                return null;
            }
        } else {
            JsonElement obj = jsonObject2.get(labelArray44[i]);
            return obj != null && obj.isJsonArray() && obj.getAsJsonArray().size() >= 4 ? compute95(obj, 4, 0.0F) : null;
        }
    }

    private AnimatedCosmeticAsset.Clip resolveClip(JsonObject jsonObject, Map map) {
        AnimatedCosmeticAsset.Track[][] obj = new AnimatedCosmeticAsset.Track[this.boneCount][];
        float f = 0.0F;
        JsonObject jsonObject2 = resolveJsonObject(jsonObject, "bones");
        if (jsonObject2 != null) {
            for (Entry entry : jsonObject2.entrySet()) {
                Integer obj2 = (Integer)map.get(entry.getKey());
                if (obj2 != null && ((JsonElement)entry.getValue()).isJsonObject()) {
                    JsonObject asJsonObject = ((JsonElement)entry.getValue()).getAsJsonObject();
                    boolean flag = !hasMatch9(asJsonObject, "linear");
                    AnimatedCosmeticAsset.Track[] trackArr = new AnimatedCosmeticAsset.Track[]{
                        track(asJsonObject.get("rotation"), flag, 0.0F),
                        track(asJsonObject.get("position"), flag, 0.0F),
                        track(asJsonObject.get("scale"), flag, 1.0F)
                    };

                    for (AnimatedCosmeticAsset.Track track2 : trackArr) {
                        if (track2 != null) {
                            f = Math.max(
                                f, AnimatedCosmeticAsset.Track.readTimes(track2)[AnimatedCosmeticAsset.Track.readTimes(track2).length - 1]
                            );
                        }
                    }

                    obj[obj2] = trackArr;
                }
            }
        }

        float obj3 = compute96(jsonObject, "length", f);
        boolean flag2 = !jsonObject.has("loop") || hasMatch9(jsonObject, "loop");
        return new AnimatedCosmeticAsset.Clip(obj3 <= 0.0F ? f : obj3, flag2, obj);
    }

    private static AnimatedCosmeticAsset.Track track(JsonElement jsonElement, boolean flag, float f) {
        if (jsonElement != null && jsonElement.isJsonArray()) {
            ArrayList obj = new ArrayList();

            for (JsonElement jsonElement2 : jsonElement.getAsJsonArray()) {
                if (jsonElement2.isJsonArray()) {
                    JsonArray asJsonArray = jsonElement2.getAsJsonArray();
                    float f2 = asJsonArray.size() > 0 ? asJsonArray.get(0).getAsFloat() : 0.0F;
                    float f3 = asJsonArray.size() > 1 ? asJsonArray.get(1).getAsFloat() : f;
                    float f4 = asJsonArray.size() > 2 ? asJsonArray.get(2).getAsFloat() : f3;
                    float f5 = asJsonArray.size() > 3 ? asJsonArray.get(3).getAsFloat() : f4;
                    obj.add(new float[]{f2, f3, f4, f5});
                }
            }

            if (obj.isEmpty()) {
                return null;
            }

            obj.sort(((Comparator)((_p0, _p1) -> AnimatedCosmeticAsset.readValue728((float[])_p0, (float[])_p1))));
            float[] floats = new float[obj.size()];
            float[] floats2 = new float[obj.size() * 3];

            for (int i = 0; i < obj.size(); i++) {
                floats[i] = ((float[])obj.get(i))[0];
                System.arraycopy(obj.get(i), 1, floats2, i * 3, 3);
            }

            return new AnimatedCosmeticAsset.Track(floats, floats2, flag);
        } else {
            return null;
        }
    }

    public AnimatedCosmeticAsset.Clip clip(String str) {
        return (AnimatedCosmeticAsset.Clip)this.clips.get(str);
    }

    public boolean hasMatch10(String str) {
        return this.clips.containsKey(str);
    }

    public int computeIndex71(String str) {
        if (str == null) {
            return -1;
        }

        for (int i = 0; i < this.boneCount; i++) {
            if (str.equals(this.boneNames[i])) {
                return i;
            }
        }

        return -1;
    }

    @Override
    public int width() {
        return this.textureWidth;
    }

    @Override
    public int height() {
        return this.textureHeight;
    }

    @Override
    public boolean usesNearestSampling() {
        return true;
    }

    @Override
    public synchronized int[] pixels() {
        if (this.texturePixels == null) {
            int[] texturePixels = new int[this.textureWidth * this.textureHeight];

            try {
                BufferedImage obj = this.textureBytes == null ? null : ImageIO.read(new ByteArrayInputStream(this.textureBytes));
                if (obj != null) {
                    int ioEx = Math.min(this.textureWidth, obj.getWidth());
                    int i = Math.min(this.textureHeight, obj.getHeight());

                    for (int i2 = 0; i2 < this.textureHeight; i2++) {
                        for (int i3 = 0; i3 < this.textureWidth; i3++) {
                            texturePixels[i2 * this.textureWidth + i3] = obj.getRGB(
                                Math.min(obj.getWidth() - 1, i3 * obj.getWidth() / this.textureWidth),
                                Math.min(obj.getHeight() - 1, i2 * obj.getHeight() / this.textureHeight)
                            );
                        }
                    }

                    if (ioEx == 0 || i == 0) {
                        Arrays.fill(texturePixels, 0);
                    }
                }
            } catch (Throwable failure) {
                if (!(failure instanceof IOException ioEx)) {
                    throw Exceptions.rethrow(failure);
                }
            }

            this.texturePixels = texturePixels;
        }

        return this.texturePixels;

    }

    @Override
    public synchronized Identifier id() {
        if (this.textureId == null) {
            Identifier textureId = Identifier.fromNamespaceAndPath("veylance", "wardrobe/" + this.name.replace('/', '_'));
            NativeImage nativeImage = null;

            try {
                if (this.textureBytes != null) {
                    nativeImage = NativeImage.read(this.textureBytes);
                }
            } catch (Throwable failure) {
                if (!(failure instanceof IOException ioEx)) {
                    throw Exceptions.rethrow(failure);
                }
            }

            if (nativeImage == null) {
                nativeImage = new NativeImage(this.textureWidth, this.textureHeight, true);
                int[] ints = this.pixels();

                for (int ioEx = 0; ioEx < this.textureHeight; ioEx++) {
                    for (int i = 0; i < this.textureWidth; i++) {
                        nativeImage.setPixel(i, ioEx, ints[ioEx * this.textureWidth + i]);
                    }
                }
            }

            Minecraft.getInstance().getTextureManager().register(textureId, new DynamicTexture(makeSupplier9(this), nativeImage));
            this.textureId = textureId;
        }

        return this.textureId;

    }

    private static int computeIndex70(String str) {
        if (str == null) {
            return -1;
        }

        for (AnimatedCosmeticAsset.Anchor anchor : AnimatedCosmeticAsset.Anchor.values()) {
            if (anchor.name().equalsIgnoreCase(str)) {
                return anchor.ordinal();
            }
        }

        return -1;
    }

    private static AnimatedCosmeticAsset.Driver resolveDriver(String str) {
        for (AnimatedCosmeticAsset.Driver driver : AnimatedCosmeticAsset.Driver.values()) {
            if (driver.name().equalsIgnoreCase(str)) {
                return driver;
            }
        }

        return AnimatedCosmeticAsset.Driver.NONE;
    }

    private static JsonObject resolveJsonObject(JsonObject jsonObject, String str) {
        return jsonObject != null && jsonObject.has(str) && jsonObject.get(str).isJsonObject() ? jsonObject.getAsJsonObject(str) : null;
    }

    private static String resolveLabel30(JsonObject jsonObject, String str, String str2) {
        return jsonObject.has(str) && jsonObject.get(str).isJsonPrimitive() ? jsonObject.get(str).getAsString() : str2;
    }

    private static float compute96(JsonObject jsonObject, String str, float f) {
        return jsonObject.has(str) && jsonObject.get(str).isJsonPrimitive() ? jsonObject.get(str).getAsFloat() : f;
    }

    private static boolean hasMatch9(JsonObject jsonObject, String str) {
        return jsonObject.has(str) && jsonObject.get(str).isJsonPrimitive() && jsonObject.get(str).getAsBoolean();
    }

    private static float[] compute95(JsonElement jsonElement, int i, float f) {
        float[] obj = new float[i];
        Arrays.fill(obj, f);
        if (jsonElement != null && jsonElement.isJsonArray()) {
            JsonArray asJsonArray = jsonElement.getAsJsonArray();

            for (int i2 = 0; i2 < i && i2 < asJsonArray.size(); i2++) {
                obj[i2] = asJsonArray.get(i2).getAsFloat();
            }
        }

        return obj;
    }

    private String lmb_id_0() {
        return "Veylance wardrobe " + this.name;
    }

    private static int lmb_track_0(float[] floats, float[] floats2) {
        return Float.compare(floats[0], floats2[0]);
    }

    public static Supplier<String> makeSupplier9(AnimatedCosmeticAsset animatedCosmeticAsset) {
        return () -> AnimatedCosmeticAsset.readValue729(animatedCosmeticAsset);
    }

    public static int readValue728(float[] floats, float[] floats2) {
        return lmb_track_0(floats, floats2);
    }

    public static String readValue729(AnimatedCosmeticAsset animatedCosmeticAsset) {
        return animatedCosmeticAsset.lmb_id_0();
    }

    static {
        float[][] obj = new float[6][];
        float[] floats = new float[]{0.0F, 0.0F, 0.0F};
        ((Object[])obj)[0] = floats;
        float[] floats2 = new float[]{0.0F, 0.0F, 0.0F};
        ((Object[])obj)[1] = floats2;
        float[] floats3 = new float[3];
        float f = -5.0F;
        floats3[0] = f;
        floats3[1] = 2.0F;
        floats3[2] = 0.0F;
        ((Object[])obj)[2] = floats3;
        float[] floats4 = new float[]{5.0F, 2.0F, 0.0F};
        ((Object[])obj)[3] = floats4;
        float[] floats5 = new float[3];
        float f2 = -1.9F;
        floats5[0] = f2;
        floats5[1] = 12.0F;
        floats5[2] = 0.0F;
        ((Object[])obj)[4] = floats5;
        float[] floats6 = new float[]{1.9F, 12.0F, 0.0F};
        ((Object[])obj)[5] = floats6;
        ratioArray53 = obj;
        String[] strings = new String[]{"down", "up", "west", "north", "east", "south"};
        labelArray44 = strings;
        float[][] floats7 = new float[6][];
        float[] floats8 = new float[]{0.0F, 0.0F, 0.0F};
        float f3 = -1.0F;
        floats8[1] = f3;
        floats8[2] = 0.0F;
        ((Object[])floats7)[0] = floats8;
        float[] floats9 = new float[]{0.0F, 1.0F, 0.0F};
        ((Object[])floats7)[1] = floats9;
        float[] floats10 = new float[3];
        float f4 = -1.0F;
        floats10[0] = f4;
        floats10[1] = 0.0F;
        floats10[2] = 0.0F;
        ((Object[])floats7)[2] = floats10;
        float[] floats11 = new float[]{0.0F, 0.0F, 0.0F};
        float f5 = -1.0F;
        floats11[2] = f5;
        ((Object[])floats7)[3] = floats11;
        float[] floats12 = new float[]{1.0F, 0.0F, 0.0F};
        ((Object[])floats7)[4] = floats12;
        float[] floats13 = new float[]{0.0F, 0.0F, 1.0F};
        ((Object[])floats7)[5] = floats13;
        ratioArray54 = floats7;
        int[][] ints = new int[6][];
        int[] ints2 = new int[]{5, 4, 0, 1};
        ((Object[])ints)[0] = ints2;
        int[] ints3 = new int[]{2, 3, 7, 6};
        ((Object[])ints)[1] = ints3;
        int[] ints4 = new int[]{0, 4, 7, 3};
        ((Object[])ints)[2] = ints4;
        int[] ints5 = new int[]{1, 0, 3, 2};
        ((Object[])ints)[3] = ints5;
        int[] ints6 = new int[]{5, 1, 2, 6};
        ((Object[])ints)[4] = ints6;
        int[] ints7 = new int[]{4, 5, 6, 7};
        ((Object[])ints)[5] = ints7;
        countArray21 = ints;
    }

    public enum Anchor {
        HEAD,
        BODY,
        RIGHT_ARM,
        LEFT_ARM,
        RIGHT_LEG,
        LEFT_LEG;

        private static AnimatedCosmeticAsset.Anchor[] $values() {
            return new AnimatedCosmeticAsset.Anchor[]{HEAD, BODY, RIGHT_ARM, LEFT_ARM, RIGHT_LEG, LEFT_LEG};
        }
    }

    public record Clip(float length, boolean loop, AnimatedCosmeticAsset.Track[][] tracks) {
        public float wrap(float f) {
            if (this.length <= 0.0F) {
                return 0.0F;
            }

            if (!this.loop) {
                return Math.min(Math.max(f, 0.0F), this.length);
            }

            float obj = f % this.length;
            return obj < 0.0F ? obj + this.length : obj;
        }

        public void sample(int i, float f, float[] floats) {
            floats[0] = floats[1] = floats[2] = floats[3] = floats[4] = floats[5] = 0.0F;
            floats[6] = floats[7] = floats[8] = 1.0F;
            AnimatedCosmeticAsset.Track[] trackArr = i < this.tracks.length ? this.tracks[i] : null;
            if (trackArr != null) {
                for (int i2 = 0; i2 < 3; i2++) {
                    if (trackArr[i2] != null) {
                        trackArr[i2].sample(f, floats, i2 * 3, this.loop);
                    }
                }
            }
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, AnimatedCosmeticAsset.Clip.class, "length;loop;tracks", "1:length\n1:loop\n1:tracks");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, AnimatedCosmeticAsset.Clip.class, "length;loop;tracks", "1:length\n1:loop\n1:tracks");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, AnimatedCosmeticAsset.Clip.class, "length;loop;tracks", "1:length\n1:loop\n1:tracks");
        }
    }

    public enum Driver {
        NONE,
        CAPE,
        LEGS_FRONT,
        LEGS_BACK,
        SPRING,
        SWAY,
        CLOTH,
        CLOCK;

        private static AnimatedCosmeticAsset.Driver[] $values() {
            return new AnimatedCosmeticAsset.Driver[]{NONE, CAPE, LEGS_FRONT, LEGS_BACK, SPRING, SWAY, CLOTH, CLOCK};
        }
    }

    public record Track(float[] times, float[] values, boolean smooth) {
        public void sample(float f, float[] floats, int i, boolean flag) {
            int obj = this.times.length - 1;
            if (f <= this.times[0] || obj == 0) {
                this.copy(0, floats, i);
            } else if (f >= this.times[obj]) {
                this.copy(obj, floats, i);
            } else {
                int obj2 = 0;

                while (obj2 < obj && this.times[obj2 + 1] < f) {
                    obj2++;
                }

                float obj3 = this.times[obj2 + 1] - this.times[obj2];
                float f2 = obj3 <= 1.0E-6F ? 0.0F : (f - this.times[obj2]) / obj3;
                if (!this.smooth) {
                    for (int i4 = 0; i4 < 3; i4++) {
                        floats[i + i4] = this.values[obj2 * 3 + i4] + (this.values[(obj2 + 1) * 3 + i4] - this.values[obj2 * 3 + i4]) * f2;
                    }
                } else {
                    int obj4 = obj2 - 1 >= 0 ? obj2 - 1 : (flag && obj >= 2 ? obj - 1 : 0);
                    int i2 = obj2 + 2 <= obj ? obj2 + 2 : (flag && obj >= 2 ? Math.min(obj2 + 2 - obj, obj) : obj);

                    for (int i3 = 0; i3 < 3; i3++) {
                        float obj5 = this.values[obj4 * 3 + i3];
                        float f3 = this.values[obj2 * 3 + i3];
                        float f4 = this.values[(obj2 + 1) * 3 + i3];
                        float f5 = this.values[i2 * 3 + i3];
                        float f6 = f2 * f2;
                        float f7 = f6 * f2;
                        floats[i + i3] = 0.5F
                            * (
                                2.0F * f3
                                    + (-obj5 + f4) * f2
                                    + (2.0F * obj5 - 5.0F * f3 + 4.0F * f4 - f5) * f6
                                    + (-obj5 + 3.0F * f3 - 3.0F * f4 + f5) * f7
                            );
                    }
                }
            }
        }

        private void copy(int i, float[] floats, int i2) {
            System.arraycopy(this.values, i * 3, floats, i2, 3);
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, AnimatedCosmeticAsset.Track.class, "times;values;smooth", "1:times\n1:values\n1:smooth");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, AnimatedCosmeticAsset.Track.class, "times;values;smooth", "1:times\n1:values\n1:smooth");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, AnimatedCosmeticAsset.Track.class, "times;values;smooth", "1:times\n1:values\n1:smooth");
        }

        public static float[] readTimes(AnimatedCosmeticAsset.Track track) {
            return track.times;
        }
    }
}
