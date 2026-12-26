package ru.veylance.client.gui;
import ru.veylance.client.util.ClientRenderTypes;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

public final class RingEffectRenderer {
    private static final RenderType blurRenderType;
    private static final RenderType ringRenderType;

    private RingEffectRenderer() {
    }

    public static int appendOrientedQuad(
        float[] positions,
        float[] uvs,
        int[] colors,
        int firstVertex,
        float x,
        float y,
        float z,
        float axisUX,
        float axisUY,
        float axisUZ,
        float axisVX,
        float axisVY,
        float axisVZ,
        float halfSize,
        float blur,
        int argb
    ) {
        float obj = 2 * Math.round(Math.min(1.0F, Math.max(0.0F, blur)) * 63.0F);

        for (int i = 0; i < 4; i++) {
            int obj2 = i != 1 && i != 2 ? -1 : 1;
            int i2 = i >= 2 ? 1 : -1;
            positions[firstVertex * 3] = x + (axisUX * obj2 + axisVX * i2) * halfSize;
            positions[firstVertex * 3 + 1] = y + (axisUY * obj2 + axisVY * i2) * halfSize;
            positions[firstVertex * 3 + 2] = z + (axisUZ * obj2 + axisVZ * i2) * halfSize;
            uvs[firstVertex * 2] = obj2 > 0 ? 1.0F : 0.0F;
            uvs[firstVertex * 2 + 1] = (i2 > 0 ? 0 : 1) + obj;
            colors[firstVertex++] = argb;
        }

        return firstVertex;
    }

    public static void submitRing(SubmitNodeCollector collector, PoseStack poseStack, float[] positions, float[] uvs, int[] colors, int vertexCount) {
        if (vertexCount >= 4) {
            ClientRenderTypes.submitQuads(collector, poseStack, ringRenderType, positions, uvs, colors, 0, vertexCount);
        }
    }

    public static void submitBlurredRing(SubmitNodeCollector collector, PoseStack poseStack, float[] positions, float[] uvs, int[] colors, int vertexCount) {
        if (vertexCount >= 4) {
            WorldBlurRenderer.request();
            if (WorldBlurRenderer.ready()) {
                ClientRenderTypes.submitQuads(collector, poseStack, blurRenderType, positions, uvs, colors, 0, vertexCount);
            }

            ClientRenderTypes.submitQuads(collector, poseStack, ringRenderType, positions, uvs, colors, 0, vertexCount);
        }
    }

    static {
        RenderType blurRenderType2 = ClientRenderTypes.worldBlurType("ring_blur");
        blurRenderType = blurRenderType2;
        RenderType ringRenderType2 = ClientRenderTypes.type("blur_ring", true, false);
        ringRenderType = ringRenderType2;
    }
}
