package ru.veylance.client.cosmetic;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.Map.Entry;
import java.util.function.ToIntFunction;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class BedrockModel {
    private static final Set NON_RENDERED_ROOTS;
    public static final String RIGHT_HAND_BONE = "righthand_pos";
    public static final String LEFT_HAND_BONE = "lefthand_pos";
    public final List bones = new ArrayList();
    private final Map boneIndicesByName = new HashMap();
    private int[] boneOrder = new int[0];
    private int quadCount;
    private static final String[] FACE_NAMES;
    private static final float[][] FACE_NORMALS;

    public int quadCount() {
        return this.quadCount;
    }

    public int findBoneIndex(String boneName) {
        return (Integer)(this.boneIndicesByName.getOrDefault(boneName, -1));
    }

    public static BedrockModel parseGeometry(JsonObject geometryJson) {
        JsonObject asJsonObject = geometryJson.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        JsonObject asJsonObject2 = asJsonObject.getAsJsonObject("description");
        float f = asJsonObject2.has("texture_width") ? asJsonObject2.get("texture_width").getAsFloat() : 64.0F;
        float f2 = asJsonObject2.has("texture_height") ? asJsonObject2.get("texture_height").getAsFloat() : 64.0F;
        BedrockModel bedrockModel = new BedrockModel();
        JsonArray asJsonArray = asJsonObject.getAsJsonArray("bones");
        if (asJsonArray == null) {
            return bedrockModel;
        }

        Iterator obj = asJsonArray.iterator();

        while (obj.hasNext()) {
            JsonObject asJsonObject3 = ((JsonElement)obj.next()).getAsJsonObject();
            float[] floats = readVectorOrDefault(asJsonObject3, "pivot", 0.0F, 0.0F, 0.0F);
            float[] floats2 = readVectorOrDefault(asJsonObject3, "rotation", 0.0F, 0.0F, 0.0F);
            BedrockModel.Bone bone = new BedrockModel.Bone(
                asJsonObject3.get("name").getAsString(),
                bedrockModel.bones.size(),
                -floats[0],
                floats[1],
                floats[2],
                radians(-floats2[0]),
                radians(-floats2[1]),
                radians(floats2[2])
            );
            if (asJsonObject3.has("cubes")) {
                for (JsonElement jsonElement : asJsonObject3.getAsJsonArray("cubes")) {
                    bone.cubes.add(bedrockModel.parseCube(jsonElement.getAsJsonObject(), f, f2));
                }
            }

            bedrockModel.boneIndicesByName.put(bone.name, bone.index);
            bedrockModel.bones.add(bone);
        }

        for (int i = 0; i < asJsonArray.size(); i++) {
            JsonObject asJsonObject4 = asJsonArray.get(i).getAsJsonObject();
            if (asJsonObject4.has("parent")) {
                ((BedrockModel.Bone)bedrockModel.bones.get(i)).parentIndex = bedrockModel.findBoneIndex(asJsonObject4.get("parent").getAsString());
            }
        }

        bedrockModel.orderBones();

        for (BedrockModel.Bone bone2 : (Iterable<BedrockModel.Bone>)(Object)(bedrockModel.bones)) {
            if (bone2.name.equals("righthand_pos") || bone2.name.equals("lefthand_pos")) {
                bone2.visible = false;
            }

            for (int index = bone2.index; index >= 0; index = ((BedrockModel.Bone)bedrockModel.bones.get(index)).parentIndex) {
                if (NON_RENDERED_ROOTS.contains(((BedrockModel.Bone)bedrockModel.bones.get(index)).name)) {
                    bone2.visible = false;
                    break;
                }
            }
        }

        return bedrockModel;
    }

    private void orderBones() {
        ArrayList obj = new ArrayList(this.bones.size());
        HashSet set = new HashSet();

        for (BedrockModel.Bone bone : (Iterable<BedrockModel.Bone>)(Object)(this.bones)) {
            HashSet obj2 = new HashSet();

            for (int parentIndex = bone.parentIndex; parentIndex >= 0; parentIndex = ((BedrockModel.Bone)this.bones.get(parentIndex)).parentIndex) {
                if (!obj2.add(parentIndex)) {
                    bone.parentIndex = -1;
                    break;
                }
            }
        }

        boolean obj3 = true;

        while (obj.size() < this.bones.size() && obj3) {
            obj3 = false;

            for (BedrockModel.Bone bone2 : (Iterable<BedrockModel.Bone>)(Object)(this.bones)) {
                if (!set.contains(bone2.index) && (bone2.parentIndex < 0 || set.contains(bone2.parentIndex))) {
                    obj.add(bone2.index);
                    set.add(bone2.index);
                    obj3 = true;
                }
            }
        }

        this.boneOrder = obj.stream().mapToInt(((ToIntFunction)((_p0) -> (Integer)_p0))).toArray();
    }

    private BedrockModel.Cube parseCube(JsonObject cubeJson, float textureWidth, float textureHeight) {
        float[] obj = readVectorOrDefault(cubeJson, "origin", 0.0F, 0.0F, 0.0F);
        float[] floats = readVectorOrDefault(cubeJson, "size", 1.0F, 1.0F, 1.0F);
        float f = cubeJson.has("inflate") ? cubeJson.get("inflate").getAsFloat() : 0.0F;
        BedrockModel.Cube cube = new BedrockModel.Cube();
        if (cubeJson.has("rotation")) {
            float[] obj2 = readVectorOrDefault(cubeJson, "pivot", obj[0], obj[1], obj[2]);
            float[] floats2 = readVectorOrDefault(cubeJson, "rotation", 0.0F, 0.0F, 0.0F);
            if (floats2[0] != 0.0F || floats2[1] != 0.0F || floats2[2] != 0.0F) {
                cube.localTransform = new Matrix4f()
                    .translate(-obj2[0], obj2[1], obj2[2])
                    .rotateZ(radians(floats2[2]))
                    .rotateY(radians(-floats2[1]))
                    .rotateX(radians(-floats2[0]))
                    .translate(obj2[0], -obj2[1], -obj2[2]);
            }
        }

        float obj6 = obj[0] - f;
        float f21 = obj[1] - f;
        float f2 = obj[2] - f;
        float f3 = floats[0] + f * 2.0F;
        float f4 = floats[1] + f * 2.0F;
        float f5 = floats[2] + f * 2.0F;
        float f6 = -(obj6 + f3);
        float f7 = f21;
        float f8 = f2;
        float f9 = -obj6;
        float f10 = f21 + f4;
        float f11 = f2 + f5;
        JsonElement jsonElement = cubeJson.get("uv");
        boolean flag = jsonElement != null && jsonElement.isJsonObject();
        float f12 = 0.0F;
        float f13 = 0.0F;
        if (jsonElement != null && jsonElement.isJsonArray()) {
            f12 = jsonElement.getAsJsonArray().get(0).getAsFloat();
            f13 = jsonElement.getAsJsonArray().get(1).getAsFloat();
        }

        float obj3 = floats[0];
        float f14 = floats[1];
        float f15 = floats[2];

        for (int i = 0; i < 6; i++) {
            float obj4;
            float f16;
            float f17;
            float f18;
            if (flag) {
                JsonObject asJsonObject = jsonElement.getAsJsonObject().getAsJsonObject(FACE_NAMES[i]);
                if (asJsonObject == null) {
                    continue;
                }

                float[] obj5 = readVectorOrDefault(asJsonObject, "uv", 0.0F, 0.0F);
                float[] floats3 = readVectorOrDefault(asJsonObject, "uv_size", 0.0F, 0.0F);
                obj4 = obj5[0];
                f16 = obj5[1];
                f17 = floats3[0];
                f18 = floats3[1];
            } else {
                String obj7 = FACE_NAMES[i];
                switch (obj7) {
                    case "north":
                        obj4 = f12 + f15;
                        f16 = f13 + f15;
                        f17 = obj3;
                        f18 = f14;
                        break;
                    case "south":
                        obj4 = f12 + f15 + obj3 + f15;
                        f16 = f13 + f15;
                        f17 = obj3;
                        f18 = f14;
                        break;
                    case "east":
                        obj4 = f12;
                        f16 = f13 + f15;
                        f17 = f15;
                        f18 = f14;
                        break;
                    case "west":
                        obj4 = f12 + f15 + obj3;
                        f16 = f13 + f15;
                        f17 = f15;
                        f18 = f14;
                        break;
                    case "up":
                        obj4 = f12 + f15;
                        f16 = f13;
                        f17 = obj3;
                        f18 = f15;
                        break;
                    default:
                        obj4 = f12 + f15 + obj3;
                        f16 = f13;
                        f17 = obj3;
                        f18 = f15;
                }
            }

            BedrockModel.Quad quad = new BedrockModel.Quad(this.quadCount++, FACE_NORMALS[i][0], FACE_NORMALS[i][1], FACE_NORMALS[i][2]);
            writeFaceVertices(FACE_NAMES[i], f6, f7, f8, f9, f10, f11, quad.vertices);
            float f22 = obj4 / textureWidth;
            float f23 = f16 / textureHeight;
            float f19 = (obj4 + f17) / textureWidth;
            float f20 = (f16 + f18) / textureHeight;
            String str = FACE_NAMES[i];

            System.arraycopy(switch (str) {
                case "up" -> new float[]{f22, f23, f22, f20, f19, f20, f19, f23};
                case "down" -> new float[]{f22, f23, f22, f20, f19, f20, f19, f23};
                default -> new float[]{f22, f23, f19, f23, f19, f20, f22, f20};
            }, 0, quad.uvs, 0, 8);
            cube.quads.add(quad);
        }

        return cube;
    }

    private static void writeFaceVertices(String face, float minX, float minY, float minZ, float maxX, float maxY, float maxZ, float[] vertices) {
        System.arraycopy(switch (face) {
            case "north" -> new float[]{maxX, maxY, minZ, minX, maxY, minZ, minX, minY, minZ, maxX, minY, minZ};
            case "south" -> new float[]{minX, maxY, maxZ, maxX, maxY, maxZ, maxX, minY, maxZ, minX, minY, maxZ};
            case "east" -> new float[]{maxX, maxY, maxZ, maxX, maxY, minZ, maxX, minY, minZ, maxX, minY, maxZ};
            case "west" -> new float[]{minX, maxY, minZ, minX, maxY, maxZ, minX, minY, maxZ, minX, minY, minZ};
            case "up" -> new float[]{minX, maxY, minZ, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ};
            default -> new float[]{maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ, minX, minY, minZ};
        }, 0, vertices, 0, 12);
    }

    public Map clips(JsonObject animations, Set loopingClipNames) {
        LinkedHashMap linkedHashMap = new LinkedHashMap();

        for (Entry entry : animations.entrySet()) {
            if (((JsonElement)entry.getValue()).isJsonObject()) {
                JsonObject asJsonObject = ((JsonElement)entry.getValue()).getAsJsonObject();
                BedrockModel.Track[] trackArr = new BedrockModel.Track[this.bones.size()];
                float f = 0.0F;
                if (asJsonObject.has("bones")) {
                    for (Entry entry2 : asJsonObject.getAsJsonObject("bones").entrySet()) {
                        int obj = this.findBoneIndex((String)entry2.getKey());
                        if (obj >= 0 && ((JsonElement)entry2.getValue()).isJsonObject()) {
                            JsonObject asJsonObject2 = ((JsonElement)entry2.getValue()).getAsJsonObject();
                            BedrockModel.Track track = new BedrockModel.Track();
                            f = Math.max(f, readChannel(asJsonObject2.get("rotation"), track.rotation, 0.0F));
                            f = Math.max(f, readChannel(asJsonObject2.get("position"), track.position, 0.0F));
                            f = Math.max(f, readChannel(asJsonObject2.get("scale"), track.scale, 1.0F));
                            trackArr[obj] = track;
                        }
                    }
                }

                TreeMap treeMap = new TreeMap();
                if (asJsonObject.has("sound_effects") && asJsonObject.get("sound_effects").isJsonObject()) {
                    for (Entry entry4 : asJsonObject.getAsJsonObject("sound_effects").entrySet()) {
                        try {
                            JsonElement obj3 = (JsonElement)entry4.getValue();
                            String str = obj3.isJsonObject() && obj3.getAsJsonObject().has("effect")
                                ? obj3.getAsJsonObject().get("effect").getAsString()
                                : null;
                            if (str != null) {
                                treeMap.put(Float.parseFloat((String)entry4.getKey()), str);
                            }
                        } catch (RuntimeException runtimeException) {
                        }
                    }
                }

                float obj2 = asJsonObject.has("animation_length") ? asJsonObject.get("animation_length").getAsFloat() : f;
                float[] floats = new float[treeMap.size()];
                String[] strings = new String[treeMap.size()];
                int i = 0;

                for (Entry entry3 : (Iterable<Entry>)(Object)(treeMap.entrySet())) {
                    floats[i] = (Float)entry3.getKey();
                    strings[i++] = (String)entry3.getValue();
                }

                linkedHashMap.put(
                    (String)entry.getKey(),
                    new BedrockModel.Clip((String)entry.getKey(), obj2, loopingClipNames.contains(entry.getKey()), trackArr, floats, strings)
                );
            }
        }

        return linkedHashMap;

    }

    private static float readChannel(JsonElement element, BedrockModel.Channel channel, float defaultComponent) {
        if (element != null && !element.isJsonNull()) {
            TreeMap treeMap = new TreeMap();
            TreeMap treeMap2 = new TreeMap();
            if (element.isJsonObject() && !isKeyframeObject(element.getAsJsonObject())) {
                Iterator obj4 = element.getAsJsonObject().entrySet().iterator();

                label65:
                while (true) {
                    Entry obj2;
                    float f;
                    while (true) {
                        if (!obj4.hasNext()) {
                            break label65;
                        }

                        obj2 = (Entry)obj4.next();

                        try {
                            f = Float.parseFloat((String)obj2.getKey());
                            break;
                        } catch (NumberFormatException numberFormatException) {
                        }
                    }

                    float[][] obj3 = readKeyframe((JsonElement)obj2.getValue(), defaultComponent);
                    if (obj3 != null) {
                        treeMap.put(f, obj3);
                        treeMap2.put(
                            f,
                            ((JsonElement)obj2.getValue()).isJsonObject()
                                && ((JsonElement)obj2.getValue()).getAsJsonObject().has("lerp_mode")
                                && "catmullrom".equals(((JsonElement)obj2.getValue()).getAsJsonObject().get("lerp_mode").getAsString())
                        );
                    }
                }
            } else {
                float[][] obj = readKeyframe(element, defaultComponent);
                if (obj != null) {
                    treeMap.put(0.0F, obj);
                    treeMap2.put(0.0F, false);
                }
            }

            int obj5 = treeMap.size();
            channel.keyTimes = new float[obj5];
            channel.preValues = new float[obj5][];
            channel.postValues = new float[obj5][];
            channel.catmullRom = new boolean[obj5];
            int i = 0;

            for (Entry entry : (Iterable<Entry>)(Object)(treeMap.entrySet())) {
                channel.keyTimes[i] = (Float)entry.getKey();
                channel.preValues[i] = ((float[][])entry.getValue())[0];
                channel.postValues[i] = ((float[][])entry.getValue())[1];
                channel.catmullRom[i] = (Boolean)treeMap2.get(entry.getKey());
                i++;
            }

            return obj5 == 0 ? 0.0F : channel.keyTimes[obj5 - 1];
        } else {
            return 0.0F;
        }

    }

    private static boolean isKeyframeObject(JsonObject value) {
        return value.has("post") || value.has("pre") || value.has("vector");
    }

    private static float[][] readKeyframe(JsonElement value, float defaultComponent) {
        if (value.isJsonObject()) {
            JsonObject asJsonObject = value.getAsJsonObject();
            float[] floats = readKeyframeVector(asJsonObject.has("post") ? asJsonObject.get("post") : asJsonObject.get("vector"), defaultComponent);
            float[] floats2 = asJsonObject.has("pre") ? readKeyframeVector(asJsonObject.get("pre"), defaultComponent) : floats;
            if (floats == null) {
                floats = floats2;
            }

            return floats == null ? null : new float[][]{floats2 == null ? floats : floats2, floats};
        } else {
            float[] obj = readKeyframeVector(value, defaultComponent);
            return obj == null ? null : new float[][]{obj, obj};
        }
    }

    private static float[] readKeyframeVector(JsonElement value, float defaultComponent) {
        if (value == null || value.isJsonNull()) {
            return null;
        }

        if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()) {
            float asFloat = value.getAsFloat();
            return new float[]{asFloat, asFloat, asFloat};
        }

        if (!value.isJsonArray()) {
            return null;
        }

        JsonArray asJsonArray = value.getAsJsonArray();
        float[] floats = new float[]{defaultComponent, defaultComponent, defaultComponent};

        for (int i = 0; i < 3 && i < asJsonArray.size(); i++) {
            if (asJsonArray.get(i).isJsonPrimitive() && asJsonArray.get(i).getAsJsonPrimitive().isNumber()) {
                floats[i] = asJsonArray.get(i).getAsFloat();
            }
        }

        return floats;
    }

    public void samplePose(Matrix4f[] pose, BedrockModel.Clip baseClip, float baseTime, BedrockModel.Clip blendClip, float blendTime, float blendWeight) {
        this.sampleBlendedPose(pose, baseClip, baseTime, blendClip, blendTime, blendWeight, null, 0.0F, 0.0F);
    }

    public void sampleBlendedPose(
        Matrix4f[] pose,
        BedrockModel.Clip baseClip,
        float baseTime,
        BedrockModel.Clip firstClip,
        float firstTime,
        float firstWeight,
        BedrockModel.Clip secondClip,
        float secondTime,
        float secondWeight
    ) {
        float[] obj = new float[3];
        float[] floats = new float[3];
        float[] floats2 = new float[3];
        float[] floats3 = new float[3];
        float[] floats4 = new float[3];
        float[] floats5 = new float[3];
        float[] floats6 = new float[3];
        Quaternionf quaternionf = new Quaternionf();
        Quaternionf quaternionf2 = new Quaternionf();

        for (int i : this.boneOrder) {
            BedrockModel.Bone obj2 = (BedrockModel.Bone)this.bones.get(i);
            sampleBoneTransforms(baseClip, i, baseTime, obj, floats, floats2, floats6);
            quaternionf.rotationZYX(obj2.baseRotationZ + radians(obj[2]), obj2.baseRotationY - radians(obj[1]), obj2.baseRotationX - radians(obj[0]));

            for (int i2 = 0; i2 < 2; i2++) {
                float obj3 = i2 == 0 ? firstWeight : secondWeight;
                if (!(obj3 <= 0.0F)) {
                    sampleBoneTransforms(i2 == 0 ? firstClip : secondClip, i, i2 == 0 ? firstTime : secondTime, floats3, floats4, floats5, floats6);
                    quaternionf2.rotationZYX(
                        obj2.baseRotationZ + radians(floats3[2]), obj2.baseRotationY - radians(floats3[1]), obj2.baseRotationX - radians(floats3[0])
                    );
                    quaternionf.slerp(quaternionf2, obj3);

                    for (int i3 = 0; i3 < 3; i3++) {
                        floats[i3] += (floats4[i3] - floats[i3]) * obj3;
                        floats2[i3] += (floats5[i3] - floats2[i3]) * obj3;
                    }
                }
            }

            Matrix4f obj4 = pose[i] == null ? (pose[i] = new Matrix4f()) : pose[i];
            if (obj2.parentIndex >= 0) {
                obj4.set(pose[obj2.parentIndex]);
            } else {
                obj4.identity();
            }

            obj4.translate(-floats[0], floats[1], floats[2]).translate(obj2.pivotX, obj2.pivotY, obj2.pivotZ);
            obj4.rotate(quaternionf);
            obj4.scale(floats2[0], floats2[1], floats2[2]).translate(-obj2.pivotX, -obj2.pivotY, -obj2.pivotZ);
        }
    }

    public Matrix4f[] newPoseArray() {
        return new Matrix4f[this.bones.size()];
    }

    public boolean hasAnimatedAncestor(BedrockModel.Clip clip, int boneIndex) {
        if (clip == null) {
            return false;
        }

        int obj = boneIndex;

        while (obj >= 0) {
            if (clip.boneTracks[obj] != null) {
                return true;
            }

            obj = ((BedrockModel.Bone)this.bones.get(obj)).parentIndex;
        }

        return false;
    }

    private static void sampleBoneTransforms(
        BedrockModel.Clip clip, int boneIndex, float time, float[] rotation, float[] position, float[] scale, float[] scratch
    ) {
        rotation[0] = rotation[1] = rotation[2] = 0.0F;
        position[0] = position[1] = position[2] = 0.0F;
        scale[0] = scale[1] = scale[2] = 1.0F;
        BedrockModel.Track track = clip == null ? null : clip.boneTracks[boneIndex];
        if (track != null) {
            if (!track.rotation.isEmpty()) {
                track.rotation.sample(time, rotation);
            }

            if (!track.position.isEmpty()) {
                track.position.sample(time, position);
            }

            if (!track.scale.isEmpty()) {
                track.scale.sample(time, scale);
            }
        }
    }

    public Matrix4f bonePivotTransform(Matrix4f[] pose, int boneIndex) {
        BedrockModel.Bone obj = (BedrockModel.Bone)this.bones.get(boneIndex);
        return new Matrix4f(pose[boneIndex]).translate(obj.pivotX, obj.pivotY, obj.pivotZ);
    }

    public void emitAll(Matrix4f[] pose, Matrix4f modelTransform, BedrockModel.Sink sink) {
        this.emit(pose, modelTransform, -1, sink);
    }

    public void emit(Matrix4f[] pose, Matrix4f modelTransform, int excludedRootIndex, BedrockModel.Sink sink) {
        Matrix4f matrix4f = new Matrix4f();
        Matrix3f matrix3f = new Matrix3f();
        Vector3f vector3f = new Vector3f();
        Vector3f vector3f2 = new Vector3f();

        for (BedrockModel.Bone bone : (Iterable<BedrockModel.Bone>)(Object)(this.bones)) {
            if (bone.visible
                && !bone.cubes.isEmpty()
                && pose[bone.index] != null
                && (excludedRootIndex < 0 || !this.isDescendantOf(bone.index, excludedRootIndex))) {
                for (BedrockModel.Cube cube : (Iterable<BedrockModel.Cube>)(Object)(bone.cubes)) {
                    matrix4f.set(modelTransform).mul(pose[bone.index]);
                    if (cube.localTransform != null) {
                        matrix4f.mul(cube.localTransform);
                    }

                    matrix4f.normal(matrix3f);

                    for (BedrockModel.Quad quad : (Iterable<BedrockModel.Quad>)(Object)(cube.quads)) {
                        matrix3f.transform(quad.normalX, quad.normalY, quad.normalZ, vector3f2);
                        float f = vector3f2.length();
                        if (f > 1.0E-6F) {
                            vector3f2.div(f);
                        }

                        for (int i = 0; i < 4; i++) {
                            matrix4f.transformPosition(quad.vertices[i * 3], quad.vertices[i * 3 + 1], quad.vertices[i * 3 + 2], vector3f);
                            sink.emitVertex(
                                quad,
                                i,
                                vector3f.x,
                                vector3f.y,
                                vector3f.z,
                                quad.uvs[i * 2],
                                quad.uvs[i * 2 + 1],
                                vector3f2.x,
                                vector3f2.y,
                                vector3f2.z
                            );
                        }
                    }
                }
            }
        }
    }

    private boolean isDescendantOf(int boneIndex, int rootIndex) {
        int obj = boneIndex;

        while (obj >= 0) {
            if (obj == rootIndex) {
                return true;
            }

            obj = ((BedrockModel.Bone)this.bones.get(obj)).parentIndex;
        }

        return false;
    }

    private static float radians(float degrees) {
        return (float)Math.toRadians(degrees);
    }

    private static float[] readVectorOrDefault(JsonObject value, String key, float... defaults) {
        if (value.has(key) && value.get(key).isJsonArray()) {
            JsonArray asJsonArray = value.getAsJsonArray(key);
            float[] floats = (float[])defaults.clone();

            for (int i = 0; i < floats.length && i < asJsonArray.size(); i++) {
                floats[i] = asJsonArray.get(i).getAsFloat();
            }

            return floats;
        } else {
            return defaults;
        }
    }

    static {
        Set nonRenderedRoots = Set.of("view", "camera", "positioning");
        NON_RENDERED_ROOTS = nonRenderedRoots;
        String[] faceNames = new String[]{"west", "east", "down", "up", "north", "south"};
        FACE_NAMES = faceNames;
        float[][] faceNormals = new float[6][];
        float[] floats = new float[3];
        float f = -1.0F;
        floats[0] = f;
        floats[1] = 0.0F;
        floats[2] = 0.0F;
        ((Object[])faceNormals)[0] = floats;
        float[] floats2 = new float[]{1.0F, 0.0F, 0.0F};
        ((Object[])faceNormals)[1] = floats2;
        float[] floats3 = new float[]{0.0F, 0.0F, 0.0F};
        float f2 = -1.0F;
        floats3[1] = f2;
        floats3[2] = 0.0F;
        ((Object[])faceNormals)[2] = floats3;
        float[] floats4 = new float[]{0.0F, 1.0F, 0.0F};
        ((Object[])faceNormals)[3] = floats4;
        float[] floats5 = new float[]{0.0F, 0.0F, 0.0F};
        float f3 = -1.0F;
        floats5[2] = f3;
        ((Object[])faceNormals)[4] = floats5;
        float[] floats6 = new float[]{0.0F, 0.0F, 1.0F};
        ((Object[])faceNormals)[5] = floats6;
        FACE_NORMALS = faceNormals;
    }

    public static final class Bone {
        public final String name;
        public final int index;
        public int parentIndex = -1;
        public final float pivotX;
        public final float pivotY;
        public final float pivotZ;
        public final float baseRotationX;
        public final float baseRotationY;
        public final float baseRotationZ;
        public final List cubes = new ArrayList();
        public boolean visible = true;

        public Bone(String str, int i, float f, float f2, float f3, float f4, float f5, float f6) {
            this.name = str;
            this.index = i;
            this.pivotX = f;
            this.pivotY = f2;
            this.pivotZ = f3;
            this.baseRotationX = f4;
            this.baseRotationY = f5;
            this.baseRotationZ = f6;
        }
    }

    public static final class Channel {
        public float[] keyTimes = new float[0];
        public float[][] preValues = new float[0][];
        public float[][] postValues = new float[0][];
        public boolean[] catmullRom = new boolean[0];

        public Channel() {
        }

        public boolean isEmpty() {
            return this.keyTimes.length == 0;
        }

        public void sample(float time, float[] values) {
            int length = this.keyTimes.length;
            if (time <= this.keyTimes[0]) {
                copy(this.preValues[0], values);
            } else if (time >= this.keyTimes[length - 1]) {
                copy(this.postValues[length - 1], values);
            } else {
                int obj = 0;

                while (obj < length - 2 && time >= this.keyTimes[obj + 1]) {
                    obj++;
                }

                float obj2 = this.keyTimes[obj + 1] - this.keyTimes[obj];
                float f = obj2 <= 0.0F ? 1.0F : (time - this.keyTimes[obj]) / obj2;
                float[] floats = this.postValues[obj];
                float[] floats2 = this.preValues[obj + 1];
                if (!this.catmullRom[obj] && !this.catmullRom[obj + 1]) {
                    for (int i2 = 0; i2 < 3; i2++) {
                        values[i2] = floats[i2] + (floats2[i2] - floats[i2]) * f;
                    }
                } else {
                    float[] obj3 = obj > 0 ? this.postValues[obj - 1] : floats;
                    float[] floats3 = obj + 2 < length ? this.preValues[obj + 2] : floats2;
                    float f2 = f * f;
                    float f3 = f2 * f;

                    for (int i = 0; i < 3; i++) {
                        values[i] = 0.5F
                            * (
                                2.0F * floats[i]
                                    + (-obj3[i] + floats2[i]) * f
                                    + (2.0F * obj3[i] - 5.0F * floats[i] + 4.0F * floats2[i] - floats3[i]) * f2
                                    + (-obj3[i] + 3.0F * floats[i] - 3.0F * floats2[i] + floats3[i]) * f3
                            );
                    }
                }
            }
        }

        private static void copy(float[] source, float[] destination) {
            destination[0] = source[0];
            destination[1] = source[1];
            destination[2] = source[2];
        }
    }

    public static final class Clip {
        public final String name;
        public final float duration;
        public final boolean looping;
        public final BedrockModel.Track[] boneTracks;
        public final float[] soundTimes;
        public final String[] soundEffects;

        public Clip(String str, float f, boolean flag, BedrockModel.Track[] trackArr, float[] floats, String[] strings) {
            this.name = str;
            this.duration = f;
            this.looping = flag;
            this.boneTracks = trackArr;
            this.soundTimes = floats;
            this.soundEffects = strings;
        }

        public float local(float elapsedSeconds) {
            if (this.duration <= 0.0F) {
                return 0.0F;
            } else {
                return this.looping ? elapsedSeconds % this.duration : Math.min(elapsedSeconds, this.duration);
            }
        }
    }

    public static final class Cube {
        public final List quads = new ArrayList(6);
        public Matrix4f localTransform;

        public Cube() {
        }
    }

    public static final class Quad {
        public final float[] vertices = new float[12];
        public final float[] uvs = new float[8];
        public final float normalX;
        public final float normalY;
        public final float normalZ;
        public final int quadId;

        public Quad(int i, float f, float f2, float f3) {
            this.quadId = i;
            this.normalX = f;
            this.normalY = f2;
            this.normalZ = f3;
        }

        public float u(int vertexIndex) {
            return this.uvs[vertexIndex * 2];
        }

        public float v(int vertexIndex) {
            return this.uvs[vertexIndex * 2 + 1];
        }
    }

    public interface Sink {
        public void emitVertex(BedrockModel.Quad quad, int i, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8);
    }

    public static final class Track {
        public final BedrockModel.Channel rotation = new BedrockModel.Channel();
        public final BedrockModel.Channel position = new BedrockModel.Channel();
        public final BedrockModel.Channel scale = new BedrockModel.Channel();

        public Track() {
        }
    }
}
