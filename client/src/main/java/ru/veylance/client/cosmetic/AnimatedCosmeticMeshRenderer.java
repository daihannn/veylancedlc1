package ru.veylance.client.cosmetic;
import ru.veylance.client.util.ChatHandPicker;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class AnimatedCosmeticMeshRenderer {
    private AnimatedCosmeticMeshRenderer() {
    }

    public static void submit(
        AnimatedCosmeticAsset asset, Matrix4f[] boneTransforms, int partFilter, PoseStack poseStack, SubmitNodeCollector collector, int packedLight
    ) {
        poseStack.pushPose();
        poseStack.scale(0.0625F, 0.0625F, 0.0625F);

        for (int i = 0; i < 3; i++) {
            int obj = i;
            boolean flag = false;

            for (int i2 = 0; i2 < asset.count395 && !flag; i2++) {
                flag = matchesRenderPass(asset, i2, partFilter, obj);
            }

            if (flag) {
                RenderType obj2 = switch (obj) {
                    case 0 -> RenderTypes.entityCutout(asset.id());
                    case 1 -> RenderTypes.entityTranslucent(asset.id());
                    default -> RenderTypes.entityTranslucentEmissive(asset.id());
                };
                int i3 = obj == 2 ? 15728880 : packedLight;
                collector.submitCustomGeometry(
                    poseStack, obj2, ChatHandPicker.attachTexture(asset, makeCustomGeometryRenderer12(asset, boneTransforms, partFilter, obj, i3))
                );
            }
        }

        poseStack.popPose();
    }

    private static boolean matchesRenderPass(AnimatedCosmeticAsset asset, int quadIndex, int partFilter, int renderPass) {
        if (asset.countArray23[asset.countArray24[quadIndex]] != partFilter) {
            return false;
        }

        int obj = asset.countArray25[quadIndex];
        int i = (obj & 1) != 0 ? 2 : ((obj & 2) != 0 ? 1 : 0);
        return i == renderPass;
    }

    private static void emitQuads(
        AnimatedCosmeticAsset asset, Matrix4f[] boneTransforms, int partFilter, int renderPass, Pose pose, VertexConsumer consumer, int packedLight
    ) {
        Vector3f vector3f = new Vector3f();
        Vector3f vector3f2 = new Vector3f();
        Matrix3f matrix3f = new Matrix3f();
        int i = -1;

        for (int i2 = 0; i2 < asset.count395; i2++) {
            if (matchesRenderPass(asset, i2, partFilter, renderPass)) {
                Matrix4f obj = boneTransforms[asset.countArray24[i2]];
                if (asset.countArray24[i2] != i) {
                    obj.normal(matrix3f);
                    i = asset.countArray24[i2];
                }

                matrix3f.transform(asset.ratioArray60[i2 * 3], asset.ratioArray60[i2 * 3 + 1], asset.ratioArray60[i2 * 3 + 2], vector3f2);
                if (vector3f2.lengthSquared() > 1.0E-8F) {
                    vector3f2.normalize();
                }

                for (int i3 = 0; i3 < 4; i3++) {
                    obj.transformPosition(
                        asset.ratioArray58[i2 * 12 + i3 * 3], asset.ratioArray58[i2 * 12 + i3 * 3 + 1], asset.ratioArray58[i2 * 12 + i3 * 3 + 2], vector3f
                    );
                    consumer.addVertex(pose, vector3f.x, vector3f.y, vector3f.z)
                        .setColor(-1)
                        .setUv(asset.ratioArray59[i2 * 8 + i3 * 2], asset.ratioArray59[i2 * 8 + i3 * 2 + 1])
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(packedLight)
                        .setNormal(pose, vector3f2.x, vector3f2.y, vector3f2.z);
                }
            }
        }
    }

    private static void lmb_submit_0(AnimatedCosmeticAsset animatedCosmeticAsset, Matrix4f[] matrixArr, int i, int i2, int i3, Pose pose, VertexConsumer vertexConsumer) {
        emitQuads(animatedCosmeticAsset, matrixArr, i, i2, pose, vertexConsumer, i3);
    }

    public static CustomGeometryRenderer makeCustomGeometryRenderer12(AnimatedCosmeticAsset animatedCosmeticAsset, Matrix4f[] matrixArr, int i, int i2, int i3) {
        return (_p0, _p1) -> { AnimatedCosmeticMeshRenderer.writeValue669(animatedCosmeticAsset, matrixArr, i, i2, i3, _p0, _p1); };
    }

    public static void writeValue669(AnimatedCosmeticAsset animatedCosmeticAsset, Matrix4f[] matrixArr, int i, int i2, int i3, Pose pose, VertexConsumer vertexConsumer) {
        lmb_submit_0(animatedCosmeticAsset, matrixArr, i, i2, i3, pose, vertexConsumer);
    }

}
