package ru.veylance.client.util;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;

public final class LineGlyphMeshSubmitter {
    private LineGlyphMeshSubmitter() {
    }

    public static void submit(
        SubmitNodeCollector collector,
        PoseStack poseStack,
        float[] positions,
        float[] uvs,
        int[] colors,
        int softLineEndVertex,
        int lineEndVertex,
        int dotEndVertex
    ) {
        ClientRenderTypes.submitQuads(collector, poseStack, ClientRenderTypes.softLine(), positions, uvs, colors, 0, softLineEndVertex);
        ClientRenderTypes.submitQuads(collector, poseStack, ClientRenderTypes.line(), positions, uvs, colors, softLineEndVertex, lineEndVertex);
        ClientRenderTypes.submitQuads(collector, poseStack, ClientRenderTypes.softDot(), positions, uvs, colors, lineEndVertex, dotEndVertex);
    }
}
