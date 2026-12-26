package ru.veylance.client.util;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

public final class ParticleMeshSubmitter {
    private ParticleMeshSubmitter() {
    }

    public static void submitSharedBuffer(
        SubmitNodeCollector collector, PoseStack poseStack, float[] positions, float[] uvs, int[] colors, int softLineEnd, int lineEnd, int dotEnd
    ) {
        ClientRenderTypes.submitQuads(collector, poseStack, ClientRenderTypes.softLine(), positions, uvs, colors, 0, softLineEnd);
        ClientRenderTypes.submitQuads(collector, poseStack, ClientRenderTypes.line(), positions, uvs, colors, softLineEnd, lineEnd);
        ClientRenderTypes.submitQuads(collector, poseStack, ClientRenderTypes.softDot(), positions, uvs, colors, lineEnd, dotEnd);
    }

    public static void submitSeparateBuffers(
        SubmitNodeCollector collector,
        PoseStack poseStack,
        float[] softLinePositions,
        float[] softLineUvs,
        int[] softLineColors,
        int softLineVertices,
        float[] linePositions,
        float[] lineUvs,
        int[] lineColors,
        int lineVertices,
        float[] dotPositions,
        float[] dotUvs,
        int[] dotColors,
        int dotVertices,
        float[] orbPositions,
        float[] orbUvs,
        int[] orbColors,
        int orbVertices
    ) {
        ClientRenderTypes.submitQuads(collector, poseStack, ClientRenderTypes.softDot(), dotPositions, dotUvs, dotColors, 0, dotVertices);
        ClientRenderTypes.submitQuads(collector, poseStack, ClientRenderTypes.softLine(), softLinePositions, softLineUvs, softLineColors, 0, softLineVertices);
        ClientRenderTypes.submitQuads(collector, poseStack, ClientRenderTypes.line(), linePositions, lineUvs, lineColors, 0, lineVertices);
        ClientRenderTypes.submitQuads(collector, poseStack, ParticleMeshSubmitter.Orb.renderType, orbPositions, orbUvs, orbColors, 0, orbVertices);
    }

    public static final class Orb {
        public static final RenderType renderType;

        private Orb() {
        }

        static {
            RenderType renderType2 = ClientRenderTypes.type("firefly_orb", true, false);
            renderType = renderType2;
        }
    }
}
