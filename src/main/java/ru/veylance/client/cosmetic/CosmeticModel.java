package ru.veylance.client.cosmetic;
import ru.veylance.client.util.ChatHandPicker;
import ru.veylance.client.util.OpaqueVertexConsumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import ru.veylance.client.util.RecordSupport;

public final class CosmeticModel {
    public static final int count329 = 1;
    public static final int count330 = 2;
    public static final int count331 = 24;
    private final List parts = new ArrayList();
    private CosmeticModel.Tick tick;
    private int hiddenPartsMask;

    public CosmeticModel addPart(CosmeticModel.Anchor anchor, CosmeticMesh mesh) {
        return this.addPosedPart(anchor, mesh, null);
    }

    public CosmeticModel addPosedPart(CosmeticModel.Anchor anchor, CosmeticMesh mesh, CosmeticModel.Pose pose) {
        if (!mesh.isEmpty()) {
            this.parts.add(new CosmeticModel.Part(anchor, mesh, pose));
        }

        return this;
    }

    public CosmeticModel onTick(CosmeticModel.Tick tick) {
        this.tick = tick;
        return this;
    }

    public CosmeticModel hides(int i) {
        this.hiddenPartsMask |= i;
        return this;
    }

    public int hides() {
        return this.hiddenPartsMask;
    }

    public boolean hasAnchor(CosmeticModel.Anchor anchor) {
        Iterator obj = this.parts.iterator();

        while (obj.hasNext()) {
            if (CosmeticModel.Part.readAnchor((CosmeticModel.Part)obj.next()) == anchor) {
                return true;
            }
        }

        return false;
    }

    public void submit(
        PoseStack poseStack,
        SubmitNodeCollector collector,
        int packedLight,
        int outlineColor,
        CosmeticPoseInputs inputs,
        float[] state,
        CosmeticModel.Space space,
        boolean flipYZ
    ) {
        Matrix4f matrix4f = new Matrix4f();
        if (this.tick != null) {
            this.tick.run(inputs, state);
        }

        for (CosmeticModel.Part part : (Iterable<CosmeticModel.Part>)(Object)(this.parts)) {
            poseStack.pushPose();
            if (space.applyAnchor(poseStack, CosmeticModel.Part.readAnchor(part))) {
                poseStack.scale(0.0625F, flipYZ ? -0.0625F : 0.0625F, flipYZ ? -0.0625F : 0.0625F);
                if (CosmeticModel.Part.readPose(part) != null) {
                    CosmeticModel.Part.readPose(part).apply(matrix4f.identity(), inputs, state);
                    poseStack.mulPose(matrix4f);
                }

                draw(CosmeticModel.Part.readMesh(part), poseStack, collector, packedLight, outlineColor);
            }

            poseStack.popPose();
        }
    }

    private static void draw(CosmeticMesh mesh, PoseStack poseStack, SubmitNodeCollector collector, int packedLight, int outlineColor) {
        for (CosmeticMesh.Batch batch : (Iterable<CosmeticMesh.Batch>)(Object)(mesh.batches())) {
            if (batch.vertexCount() != 0) {
                Identifier obj = batch.texture == null ? CosmeticModel.White.TEXTURE : batch.texture.id();

                RenderType renderType = switch (CosmeticMeshLayerSwitch.CASE_BY_LAYER[batch.layer.ordinal()]) {
                    case 1 -> RenderTypes.entityCutout(obj);
                    case 2 -> RenderTypes.entityTranslucentEmissive(obj);
                    case 3 -> RenderTypes.entityTranslucent(obj);
                    default -> throw new MatchException(null, null);
                };
                int i = batch.layer == CosmeticMesh.Layer.GLOW ? 15728880 : packedLight;
                CustomGeometryRenderer customGeometryRenderer = makeCustomGeometryRenderer4(batch, i);
                collector.submitCustomGeometry(poseStack, renderType, batch.texture == null ? customGeometryRenderer : ChatHandPicker.attachTexture(batch.texture, customGeometryRenderer));
                if (outlineColor != 0 && batch.layer == CosmeticMesh.Layer.SOLID) {
                    collector.submitCustomGeometry(poseStack, RenderTypes.outline(obj), makeCustomGeometryRenderer5(batch, outlineColor, i));
                }
            }
        }
    }

    private static void emitQuads(CosmeticMesh.Batch batch, PoseStack.Pose pose, VertexConsumer consumer, int packedLight) {
        int obj = batch.vertexCount();
        int i = 0;

        while (i + 2 < obj) {
            boolean obj2 = i + 5 < obj && samePosition(batch, i, i + 3) && samePosition(batch, i + 2, i + 4);
            int i2 = obj2 ? i + 5 : i + 2;
            if (hasForwardWinding(batch, i, i2)) {
                emitVertex(batch, i, pose, consumer, packedLight);
                emitVertex(batch, i + 1, pose, consumer, packedLight);
                emitVertex(batch, i + 2, pose, consumer, packedLight);
                emitVertex(batch, i2, pose, consumer, packedLight);
            } else {
                emitVertex(batch, i2, pose, consumer, packedLight);
                emitVertex(batch, i + 2, pose, consumer, packedLight);
                emitVertex(batch, i + 1, pose, consumer, packedLight);
                emitVertex(batch, i, pose, consumer, packedLight);
            }

            i += obj2 ? 6 : 3;
        }
    }

    private static boolean hasForwardWinding(CosmeticMesh.Batch batch, int firstVertex, int lastVertex) {
        float obj = batch.x(firstVertex + 2) - batch.x(firstVertex);
        float f = batch.y(firstVertex + 2) - batch.y(firstVertex);
        float f2 = batch.z(firstVertex + 2) - batch.z(firstVertex);
        float f3 = batch.x(lastVertex) - batch.x(firstVertex + 1);
        float f4 = batch.y(lastVertex) - batch.y(firstVertex + 1);
        float f5 = batch.z(lastVertex) - batch.z(firstVertex + 1);
        float f6 = batch.normalX(firstVertex) + batch.normalX(firstVertex + 1) + batch.normalX(firstVertex + 2);
        float f7 = batch.normalY(firstVertex) + batch.normalY(firstVertex + 1) + batch.normalY(firstVertex + 2);
        float f8 = batch.normalZ(firstVertex) + batch.normalZ(firstVertex + 1) + batch.normalZ(firstVertex + 2);
        return (f * f5 - f2 * f4) * f6 + (f2 * f3 - obj * f5) * f7 + (obj * f4 - f * f3) * f8 >= 0.0F;
    }

    private static boolean samePosition(CosmeticMesh.Batch batch, int firstIndex, int secondIndex) {
        return batch.x(firstIndex) == batch.x(secondIndex) && batch.y(firstIndex) == batch.y(secondIndex) && batch.z(firstIndex) == batch.z(secondIndex);
    }

    private static void emitVertex(CosmeticMesh.Batch batch, int index, PoseStack.Pose pose, VertexConsumer consumer, int packedLight) {
        consumer.addVertex(pose, batch.x(index), batch.y(index), batch.z(index))
            .setColor(batch.color(index))
            .setUv(batch.u(index), batch.v(index))
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(packedLight)
            .setNormal(pose, batch.normalX(index), batch.normalY(index), batch.normalZ(index));
    }

    public CosmeticMesh bakeIconMesh(CosmeticPoseInputs inputs) {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        float[] floats = new float[24];
        Matrix4f matrix4f = new Matrix4f();
        if (this.tick != null) {
            this.tick.run(inputs, floats);
        }

        for (CosmeticModel.Part part : (Iterable<CosmeticModel.Part>)(Object)(this.parts)) {
            CosmeticMesh obj = CosmeticModel.Part.readMesh(part);
            cosmeticMesh.push()
                .translate(
                    CosmeticModel.Part.readAnchor(part).offsetX,
                    CosmeticModel.Part.readAnchor(part).offsetY,
                    CosmeticModel.Part.readAnchor(part).offsetZ
                );
            if (CosmeticModel.Part.readPose(part) != null) {
                CosmeticModel.Part.readPose(part).apply(matrix4f.identity(), inputs, floats);
                cosmeticMesh.transform(matrix4f);
            }

            for (CosmeticMesh.Batch batch : (Iterable<CosmeticMesh.Batch>)(Object)(obj.batches())) {
                cosmeticMesh.layer(batch.layer).texture(batch.texture);

                for (int i = 0; i < batch.vertexCount(); i++) {
                    cosmeticMesh.vertex(
                        batch.x(i),
                        batch.y(i),
                        batch.z(i),
                        batch.normalX(i),
                        batch.normalY(i),
                        batch.normalZ(i),
                        batch.u(i),
                        batch.v(i),
                        batch.color(i)
                    );
                }
            }

            cosmeticMesh.pop();
        }

        return cosmeticMesh.solid().texture(null);
    }

    private static void lmb_draw_1(CosmeticMesh.Batch batch, int i, int i2, PoseStack.Pose pose, VertexConsumer vertexConsumer) {
        emitQuads(batch, pose, new OpaqueVertexConsumer(vertexConsumer, i), i2);
    }

    private static void lmb_draw_0(CosmeticMesh.Batch batch, int i, PoseStack.Pose pose, VertexConsumer vertexConsumer) {
        emitQuads(batch, pose, vertexConsumer, i);
    }

    public static CustomGeometryRenderer makeCustomGeometryRenderer4(CosmeticMesh.Batch batch, int i) {
        return (_p0, _p1) -> { CosmeticModel.writeValue208(batch, i, _p0, _p1); };
    }

    public static CustomGeometryRenderer makeCustomGeometryRenderer5(CosmeticMesh.Batch batch, int i, int i2) {
        return (_p0, _p1) -> { CosmeticModel.writeValue209(batch, i, i2, _p0, _p1); };
    }

    public static void writeValue208(CosmeticMesh.Batch batch, int i, PoseStack.Pose pose, VertexConsumer vertexConsumer) {
        lmb_draw_0(batch, i, pose, vertexConsumer);
    }

    public static void writeValue209(CosmeticMesh.Batch batch, int i, int i2, PoseStack.Pose pose, VertexConsumer vertexConsumer) {
        lmb_draw_1(batch, i, i2, pose, vertexConsumer);
    }

    public enum Anchor {
        HEAD(0.0F, 0.0F, 0.0F),
        BODY(0.0F, 0.0F, 0.0F),
        RIGHT_ARM(-5.0F, -2.0F, 0.0F),
        LEFT_ARM(5.0F, -2.0F, 0.0F),
        RIGHT_LEG(-1.9F, -12.0F, 0.0F),
        LEFT_LEG(1.9F, -12.0F, 0.0F),
        ROOT(0.0F, 0.0F, 0.0F);

        public final float offsetX;
        public final float offsetY;
        public final float offsetZ;

        Anchor(float f, float f2, float f3) {
            this.offsetX = f;
            this.offsetY = f2;
            this.offsetZ = f3;
        }

        private static CosmeticModel.Anchor[] $values() {
            return new CosmeticModel.Anchor[]{HEAD, BODY, RIGHT_ARM, LEFT_ARM, RIGHT_LEG, LEFT_LEG, ROOT};
        }
    }

    public record Part(CosmeticModel.Anchor anchor, CosmeticMesh mesh, CosmeticModel.Pose pose) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, CosmeticModel.Part.class, "anchor;mesh;pose", "1:anchor\n1:mesh\n1:pose");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, CosmeticModel.Part.class, "anchor;mesh;pose", "1:anchor\n1:mesh\n1:pose");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, CosmeticModel.Part.class, "anchor;mesh;pose", "1:anchor\n1:mesh\n1:pose");
        }

        public static CosmeticModel.Anchor readAnchor(CosmeticModel.Part part) {
            return part.anchor;
        }

        public static CosmeticModel.Pose readPose(CosmeticModel.Part part) {
            return part.pose;
        }

        public static CosmeticMesh readMesh(CosmeticModel.Part part) {
            return part.mesh;
        }
    }

    public interface Pose {
        public void apply(Matrix4f matrix4f, CosmeticPoseInputs cosmeticPoseInputs, float[] floats);
    }

    public interface Space {
        public boolean applyAnchor(PoseStack poseStack, CosmeticModel.Anchor anchor);
    }

    public interface Tick {
        public void run(CosmeticPoseInputs cosmeticPoseInputs, float[] floats);
    }

    public static final class White {
        public static final Identifier TEXTURE;

        private White() {
        }

        static {
            Identifier texture = Identifier.fromNamespaceAndPath("veylance", "textures/cosmetics/white.png");
            TEXTURE = texture;
        }
    }
}
