package ru.veylance.client.util;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

public final class ChinaHatMeshSubmitter {
    private static final RenderType hatRenderType;

    private ChinaHatMeshSubmitter() {
    }

    public static void submit(
        SubmitNodeCollector collector, PoseStack poseStack, float[] positions, float[] uvs, int[] colors, int hatEndVertex, int lineEndVertex
    ) {
        ClientRenderTypes.submitQuads(collector, poseStack, hatRenderType, positions, uvs, colors, 0, hatEndVertex);
        ClientRenderTypes.submitQuads(collector, poseStack, ClientRenderTypes.line(), positions, uvs, colors, hatEndVertex, lineEndVertex);
    }

    static {
        RenderType hatRenderType2 = ClientRenderTypes.type("china_hat", false, false);
        hatRenderType = hatRenderType2;
    }
}
