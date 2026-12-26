package ru.veylance.client.util;
import ru.veylance.client.cosmetic.CosmeticMesh;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import it.unimi.dsi.fastutil.ints.IntIterator;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.Submit;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.client.resources.model.geometry.BakedQuad.MaterialInfo;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class ChatHandPicker {
    private static final List capturedFaces;
    private static final Map submitArms;
    private static final Matrix4f projectionMatrix;
    private static final Matrix4f modelViewMatrix;
    private static ChatScreen chatScreen;
    private static boolean capturing;
    private static HumanoidArm currentArm;
    private static float nearPlane;
    private static float farPlane;

    private ChatHandPicker() {
    }

    public static void beginFrame() {
        capturedFaces.clear();
        chatScreen = null;
        clearCapture();
    }

    public static void captureProjection(Minecraft minecraft, Projection projection) {
        if (minecraft.gui.screen() instanceof ChatScreen chatScreen2 && minecraft.player != null) {
            chatScreen = chatScreen2;
            projection.getMatrix(projectionMatrix);
            modelViewMatrix.set(RenderSystem.getModelViewStack());
            nearPlane = projection.zNear();
            farPlane = projection.zFar();
            capturing = true;
        }
    }

    public static void clearCapture() {
        submitArms.clear();
        capturing = false;
        currentArm = null;
    }

    public static HumanoidArm setCapturedArm(HumanoidArm arm) {
        HumanoidArm currentArm2 = currentArm;
        if (capturing) {
            currentArm = arm;
        }

        return currentArm2;
    }

    public static void tagModelSubmit(Submit submit) {
        if (currentArm != null && !submit.renderType().isOutline()) {
            submitArms.put(submit, currentArm);
        }
    }

    public static VertexConsumer wrapModelConsumer(Submit submit, VertexConsumer consumer) {
        return wrapConsumer((HumanoidArm)submitArms.remove(submit), submit.renderType(), consumer, null);
    }

    public static CustomGeometryRenderer attachTexture(CosmeticMesh.Tex texture, CustomGeometryRenderer renderer) {
        return currentArm == null ? renderer : new ChatHandPicker.TexturedGeometry(texture, renderer);
    }

    public static CustomGeometryRenderer wrapCustomGeometry(RenderType renderType, CustomGeometryRenderer renderer) {
        HumanoidArm currentArm2 = currentArm;
        if (currentArm2 == null) {
            return renderer;
        }

        ChatHandPicker.AlphaMask obj2;
        if (renderer instanceof ChatHandPicker.TexturedGeometry) {
            obj2 = textureMask(ChatHandPicker.TexturedGeometry.readTexture2((ChatHandPicker.TexturedGeometry)renderer));
        } else {
            obj2 = null;
        }

        ChatHandPicker.AlphaMask obj = obj2;
        return makeReturn464(renderer, currentArm2, renderType, obj);
    }

    private static VertexConsumer wrapConsumer(HumanoidArm arm, RenderType renderType, VertexConsumer consumer, ChatHandPicker.AlphaMask alphaMask) {
        if (capturing && arm != null && !renderType.isOutline()) {
            PrimitiveTopology obj = renderType.primitiveTopology();
            return obj != PrimitiveTopology.QUADS && obj != PrimitiveTopology.TRIANGLES
                ? consumer
                : new ChatHandPicker.FaceCollector(consumer, arm, obj == PrimitiveTopology.QUADS ? 4 : 3, renderType.pipeline().isCull(), alphaMask);
        } else {
            return consumer;
        }
    }

    public static void item(PoseStack poseStack, ItemQuads quads) {
        if (currentArm != null && !quads.isEmpty()) {
            Matrix4f obj = modelViewMatrix.mul(poseStack.last().pose(), new Matrix4f());

            for (BakedQuad bakedQuad : quads.all()) {
                MaterialInfo obj2 = bakedQuad.materialInfo();
                TextureAtlasSprite textureAtlasSprite = obj2.sprite();
                ChatHandPicker.AlphaMask alphaMask2 = textureAtlasSprite.transparency().isOpaque() ? null : makeAlphaMask(textureAtlasSprite);
                Vector3f[] vector3fArr = new Vector3f[4];

                for (int i = 0; i < vector3fArr.length; i++) {
                    vector3fArr[i] = obj.transformPosition(bakedQuad.position(i), new Vector3f());
                }

                collectFace(
                    currentArm,
                    vector3fArr,
                    4,
                    obj2.itemRenderType().pipeline().isCull(),
                    alphaMask2,
                    bakedQuad.packedUV0(),
                    bakedQuad.packedUV1(),
                    bakedQuad.packedUV2(),
                    bakedQuad.packedUV3()
                );
            }
        }
    }

    private static void collectFace(
        HumanoidArm arm, Vector3f[] vertices, int vertexCount, boolean cull, ChatHandPicker.AlphaMask alphaMask, long uv0, long uv1, long uv2, long uv3
    ) {
        capturedFaces.add(new ChatHandPicker.Face(arm, vertices[0], vertices[1], vertices[2], cull, alphaMask, uv0, uv1, uv2));
        if (vertexCount == 4) {
            capturedFaces.add(new ChatHandPicker.Face(arm, vertices[0], vertices[2], vertices[3], cull, alphaMask, uv0, uv2, uv3));
        }
    }

    public static HumanoidArm hovered(Minecraft minecraft, double mouseX, double mouseY) {
        if (chatScreen != null && minecraft.gui.screen() == chatScreen && minecraft.player != null && !capturedFaces.isEmpty()) {
            Window window = minecraft.getWindow();
            int guiScaledWidth = window.getGuiScaledWidth();
            int guiScaledHeight = window.getGuiScaledHeight();
            if (!(mouseX < 0.0) && !(mouseX >= guiScaledWidth) && !(mouseY < 0.0) && !(mouseY >= guiScaledHeight)) {
                Vector3f vector3f = new Vector3f(
                    (float)((2.0 * mouseX / guiScaledWidth - 1.0) / projectionMatrix.m00()),
                    (float)((1.0 - 2.0 * mouseY / guiScaledHeight) / projectionMatrix.m11()),
                    -1.0F
                );
                Vector3f vector3f2 = new Vector3f();
                Vector3f vector3f3 = new Vector3f();
                Vector3f vector3f4 = new Vector3f();
                Vector3f vector3f5 = new Vector3f();
                float farPlane2 = farPlane;
                HumanoidArm humanoidArm = null;

                for (ChatHandPicker.Face face : (Iterable<ChatHandPicker.Face>)(Object)(capturedFaces)) {
                    ChatHandPicker.Face.readB2(face).sub(ChatHandPicker.Face.readA2(face), vector3f2);
                    ChatHandPicker.Face.readC(face).sub(ChatHandPicker.Face.readA2(face), vector3f3);
                    vector3f.cross(vector3f3, vector3f4);
                    float f = vector3f2.dot(vector3f4);
                    if (ChatHandPicker.Face.readCull(face) ? !(f <= 1.0E-8F) : !(Math.abs(f) <= 1.0E-8F)) {
                        vector3f5.set(ChatHandPicker.Face.readA2(face)).negate();
                        float f2 = vector3f5.dot(vector3f4) / f;
                        if (!(f2 < 0.0F) && !(f2 > 1.0F)) {
                            vector3f5.cross(vector3f2, vector3f4);
                            float f3 = vector3f.dot(vector3f4) / f;
                            if (!(f3 < 0.0F) && !(f2 + f3 > 1.0F)) {
                                float obj = vector3f3.dot(vector3f4) / f;
                                if (!(obj < nearPlane) && !(obj >= farPlane2) && face.opaqueAt(f2, f3)) {
                                    farPlane2 = obj;
                                    humanoidArm = ChatHandPicker.Face.readArm2(face);
                                }
                            }
                        }
                    }
                }

                return humanoidArm;
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    private static ChatHandPicker.AlphaMask textureMask(CosmeticMesh.Tex texture) {
        int[] obj = texture.pixels();
        int i = texture.width();
        int i2 = texture.height();
        return makeReturn465(i, i2, obj);
    }

    private static boolean spriteOpaqueAt(TextureAtlasSprite sprite, float u, float v) {
        SpriteContents obj = sprite.contents();
        int i = Mth.clamp((int)((u - sprite.getU0()) / (sprite.getU1() - sprite.getU0()) * obj.width()), 0, obj.width() - 1);
        int i2 = Mth.clamp((int)((v - sprite.getV0()) / (sprite.getV1() - sprite.getV0()) * obj.height()), 0, obj.height() - 1);
        IntIterator intIterator2 = obj.getUniqueFrames().intIterator();

        while (intIterator2.hasNext()) {
            if (!obj.isTransparent(intIterator2.nextInt(), i, i2)) {
                return true;
            }
        }

        return false;
    }

    private static boolean lmb_textureMask_0(int i, int i2, int[] ints, float f, float f2) {
        int obj = Mth.clamp((int)(f * i), 0, i - 1);
        int i3 = Mth.clamp((int)(f2 * i2), 0, i2 - 1);
        return ints[i3 * i + obj] >>> 24 != 0;
    }

    private static boolean lmb_item_0(TextureAtlasSprite textureAtlasSprite, float f, float f2) {
        return spriteOpaqueAt(textureAtlasSprite, f, f2);
    }

    private static void lmb_customGeometry_0(
        CustomGeometryRenderer customGeometryRenderer, HumanoidArm humanoidArm, RenderType renderType, ChatHandPicker.AlphaMask alphaMask2, Pose pose, VertexConsumer vertexConsumer
    ) {
        customGeometryRenderer.render(pose, wrapConsumer(humanoidArm, renderType, vertexConsumer, alphaMask2));
    }

    public static CustomGeometryRenderer makeReturn464(CustomGeometryRenderer customGeometryRenderer, HumanoidArm humanoidArm, RenderType renderType, ChatHandPicker.AlphaMask alphaMask2) {
        return (_p0, _p1) -> { ChatHandPicker.writeValue555(customGeometryRenderer, humanoidArm, renderType, alphaMask2, _p0, _p1); };
    }

    public static ChatHandPicker.AlphaMask makeAlphaMask(TextureAtlasSprite textureAtlasSprite) {
        return (_p0, _p1) -> ChatHandPicker.readValue889(textureAtlasSprite, _p0, _p1);
    }

    public static ChatHandPicker.AlphaMask makeReturn465(int i, int i2, int[] ints) {
        return (_p0, _p1) -> ChatHandPicker.readValue890(i, i2, ints, _p0, _p1);
    }

    public static Matrix4f readValue1010() {
        return modelViewMatrix;
    }

    public static void writeValue633(
        HumanoidArm humanoidArm, Vector3f[] vector3fArr, int i, boolean flag, ChatHandPicker.AlphaMask alphaMask2, long l, long l2, long l3, long l4
    ) {
        collectFace(humanoidArm, vector3fArr, i, flag, alphaMask2, l, l2, l3, l4);
    }

    public static void writeValue555(
        CustomGeometryRenderer customGeometryRenderer, HumanoidArm humanoidArm, RenderType renderType, ChatHandPicker.AlphaMask alphaMask2, Pose pose, VertexConsumer vertexConsumer
    ) {
        lmb_customGeometry_0(customGeometryRenderer, humanoidArm, renderType, alphaMask2, pose, vertexConsumer);
    }

    public static boolean readValue889(TextureAtlasSprite textureAtlasSprite, float f, float f2) {
        return lmb_item_0(textureAtlasSprite, f, f2);
    }

    public static boolean readValue890(int i, int i2, int[] ints, float f, float f2) {
        return lmb_textureMask_0(i, i2, ints, f, f2);
    }

    static {
        ArrayList capturedFaces2 = new ArrayList();
        capturedFaces = capturedFaces2;
        IdentityHashMap identityHashMap = new IdentityHashMap();
        submitArms = identityHashMap;
        Matrix4f matrix4f = new Matrix4f();
        projectionMatrix = matrix4f;
        Matrix4f matrix4f2 = new Matrix4f();
        modelViewMatrix = matrix4f2;
    }

    public interface AlphaMask {
        public boolean isOpaque(float f, float f2);
    }

    public record Face(HumanoidArm arm, Vector3fc a, Vector3fc b, Vector3fc c, boolean cull, ChatHandPicker.AlphaMask alpha, long uv0, long uv1, long uv2) {
        public boolean opaqueAt(float bWeight, float cWeight) {
            if (this.alpha == null) {
                return true;
            }

            float obj = 1.0F - bWeight - cWeight;
            return this.alpha
                .isOpaque(
                    obj * UVPair.unpackU(this.uv0) + bWeight * UVPair.unpackU(this.uv1) + cWeight * UVPair.unpackU(this.uv2),
                    obj * UVPair.unpackV(this.uv0) + bWeight * UVPair.unpackV(this.uv1) + cWeight * UVPair.unpackV(this.uv2)
                );
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(
                this, ChatHandPicker.Face.class, "arm;a;b;c;cull;alpha;uv0;uv1;uv2", "1:arm\n1:a\n1:b\n1:c\n1:cull\n1:alpha\n1:uv0\n1:uv1\n1:uv2"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this, ChatHandPicker.Face.class, "arm;a;b;c;cull;alpha;uv0;uv1;uv2", "1:arm\n1:a\n1:b\n1:c\n1:cull\n1:alpha\n1:uv0\n1:uv1\n1:uv2"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this, obj, ChatHandPicker.Face.class, "arm;a;b;c;cull;alpha;uv0;uv1;uv2", "1:arm\n1:a\n1:b\n1:c\n1:cull\n1:alpha\n1:uv0\n1:uv1\n1:uv2"
            );
        }

        public static Vector3fc readB2(ChatHandPicker.Face face) {
            return face.b;
        }

        public static Vector3fc readA2(ChatHandPicker.Face face) {
            return face.a;
        }

        public static Vector3fc readC(ChatHandPicker.Face face) {
            return face.c;
        }

        public static boolean readCull(ChatHandPicker.Face face) {
            return face.cull;
        }

        public static HumanoidArm readArm2(ChatHandPicker.Face face) {
            return face.arm;
        }
    }

    public static final class FaceCollector implements VertexConsumer {
        private final VertexConsumer delegate;
        private final HumanoidArm arm;
        private final Vector3f[] vertices;
        private final boolean cull;
        private final ChatHandPicker.AlphaMask alphaMask;
        private final long[] packedUvs = new long[4];
        private int vertexCount;

        public FaceCollector(VertexConsumer vertexConsumer, HumanoidArm humanoidArm, int i, boolean flag, ChatHandPicker.AlphaMask alphaMask2) {
            this.delegate = vertexConsumer;
            this.arm = humanoidArm;
            this.vertices = new Vector3f[i];
            this.cull = flag;
            this.alphaMask = alphaMask2;
        }

        @Override
        public VertexConsumer addVertex(float f, float f2, float f3) {
            this.delegate.addVertex(f, f2, f3);
            this.vertices[this.vertexCount++] = ChatHandPicker.readValue1010().transformPosition(f, f2, f3, new Vector3f());
            if (this.alphaMask == null && this.vertexCount == this.vertices.length) {
                this.flushFace();
            }

            return this;
        }

        private void flushFace() {
            ChatHandPicker.writeValue633(
                this.arm,
                this.vertices,
                this.vertexCount,
                this.cull,
                this.alphaMask,
                this.packedUvs[0],
                this.packedUvs[1],
                this.packedUvs[2],
                this.packedUvs[3]
            );
            this.vertexCount = 0;
        }

        @Override
        public VertexConsumer setColor(int i, int i2, int i3, int i4) {
            this.delegate.setColor(i, i2, i3, i4);
            return this;
        }

        @Override
        public VertexConsumer setColor(int i) {
            this.delegate.setColor(i);
            return this;
        }

        @Override
        public VertexConsumer setUv(float f, float f2) {
            this.delegate.setUv(f, f2);
            if (this.alphaMask != null) {
                this.packedUvs[this.vertexCount - 1] = UVPair.pack(f, f2);
                if (this.vertexCount == this.vertices.length) {
                    this.flushFace();
                }
            }

            return this;
        }

        @Override
        public VertexConsumer setUv1(int i, int i2) {
            this.delegate.setUv1(i, i2);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int i, int i2) {
            this.delegate.setUv2(i, i2);
            return this;
        }

        @Override
        public VertexConsumer setUv3(float f, float f2) {
            this.delegate.setUv3(f, f2);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float f, float f2, float f3) {
            this.delegate.setNormal(f, f2, f3);
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float f) {
            this.delegate.setLineWidth(f);
            return this;
        }
    }

    public record TexturedGeometry(CosmeticMesh.Tex texture, CustomGeometryRenderer renderer) implements CustomGeometryRenderer {
        @Override
        public void render(Pose pose, VertexConsumer vertexConsumer) {
            this.renderer.render(pose, vertexConsumer);
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, ChatHandPicker.TexturedGeometry.class, "texture;renderer", "1:texture\n1:renderer");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, ChatHandPicker.TexturedGeometry.class, "texture;renderer", "1:texture\n1:renderer");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, ChatHandPicker.TexturedGeometry.class, "texture;renderer", "1:texture\n1:renderer");
        }

        public static CosmeticMesh.Tex readTexture2(ChatHandPicker.TexturedGeometry texturedGeometry) {
            return texturedGeometry.texture;
        }
    }
}
