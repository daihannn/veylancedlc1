package ru.veylance.client.util;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;

public final class SvetochMeshSubmitter {
    private SvetochMeshSubmitter() {
    }

    public static void submit(
        SubmitNodeCollector collector, PoseStack poseStack, float[] positions, float[] uvs, int[] colors, int dotEndVertex, int cubeEndVertex
    ) {
        ClientRenderTypes.submitQuads(collector, poseStack, ClientRenderTypes.softDot(), positions, uvs, colors, 0, dotEndVertex);
        ClientRenderTypes.submitQuads(collector, poseStack, ClientRenderTypes.glowCube(), positions, uvs, colors, dotEndVertex, cubeEndVertex);
    }
}
