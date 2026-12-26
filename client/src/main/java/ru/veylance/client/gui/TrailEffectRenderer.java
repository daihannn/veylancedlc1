package ru.veylance.client.gui;
import ru.veylance.client.util.ClientRenderTypes;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

public final class TrailEffectRenderer {
    private static final RenderType ghostRenderType;
    private static final RenderType wispRenderType;

    private TrailEffectRenderer() {
    }

    public static RenderType ghostRenderType() {
        return ghostRenderType;
    }

    public static void submitParticles(SubmitNodeCollector collector, PoseStack poseStack, float[] positions, float[] uvs, int[] colors, int vertexCount) {
        ClientRenderTypes.submitQuads(collector, poseStack, ClientRenderTypes.particleShape(), positions, uvs, colors, 0, vertexCount);
    }

    public static void submitTrails(
        SubmitNodeCollector collector, PoseStack poseStack, float[] positions, float[] uvs, int[] colors, int ghostEndVertex, int wispEndVertex
    ) {
        ClientRenderTypes.submitQuads(collector, poseStack, ghostRenderType, positions, uvs, colors, 0, ghostEndVertex);
        ClientRenderTypes.submitQuads(collector, poseStack, wispRenderType, positions, uvs, colors, ghostEndVertex, wispEndVertex);
    }

    static {
        RenderType ghostRenderType2 = ClientRenderTypes.type("trail_ghost", true, true);
        ghostRenderType = ghostRenderType2;
        RenderType wispRenderType2 = ClientRenderTypes.type("trail_wisp", true, true);
        wispRenderType = wispRenderType2;
    }
}
