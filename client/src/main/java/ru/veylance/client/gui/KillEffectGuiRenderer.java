package ru.veylance.client.gui;
import ru.veylance.client.util.RenderColors;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2f;
import ru.veylance.mixin.GuiGraphicsExtractorAccessor;
import ru.veylance.client.util.RecordSupport;

public final class KillEffectGuiRenderer {
    private static final RenderPipeline screenPipeline;
    private static final RenderPipeline ghostPipeline;
    private static final RenderPipeline dotPipeline;

    private KillEffectGuiRenderer() {
    }

    public static void screen(GuiGraphicsExtractor graphics, float opacity) {
        GpuTextureView obj = WorldBlurRenderer.view();
        if (obj != null && !(opacity < 0.004F)) {
            float obj2 = graphics.guiWidth();
            float f = graphics.guiHeight();
            int i = RenderColors.withOpacity(opacity, 16777215);
            add(
                graphics,
                screenPipeline,
                TextureSetup.singleTexture(obj, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR)),
                new float[]{0.0F, 0.0F, 0.0F, f, obj2, f, obj2, 0.0F},
                new float[]{0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F},
                new int[]{i, i, i, i},
                4
            );
            graphics.nextStratum();
        }
    }

    public static void ghosts(GuiGraphicsExtractor graphics, float[] positions, float[] uvs, int[] colors, int vertexCount) {
        add(graphics, ghostPipeline, TextureSetup.noTexture(), positions, uvs, colors, vertexCount);
    }

    public static void dots(GuiGraphicsExtractor graphics, float[] positions, float[] uvs, int[] colors, int vertexCount) {
        add(graphics, dotPipeline, TextureSetup.noTexture(), positions, uvs, colors, vertexCount);
    }

    private static void add(
        GuiGraphicsExtractor graphics, RenderPipeline pipeline, TextureSetup textureSetup, float[] positions, float[] uvs, int[] colors, int vertexCount
    ) {
        if (vertexCount >= 4) {
            ScreenRectangle screenRectangle = new ScreenRectangle(0, 0, graphics.guiWidth(), graphics.guiHeight());
            ((GuiGraphicsExtractorAccessor)graphics)
                .veylance$getGuiRenderState()
                .addGuiElement(
                    new KillEffectGuiRenderer.Batch(
                        pipeline, textureSetup, new Matrix3x2f(graphics.pose()), positions, uvs, colors, vertexCount - vertexCount % 4, screenRectangle
                    )
                );
        }
    }

    private static RenderPipeline createPipeline(String name, BlendFunction blendFunction, boolean textured) {
        Builder obj = RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath("veylance", "pipeline/" + name))
            .withVertexShader(Identifier.fromNamespaceAndPath("veylance", "core/kill_gui"))
            .withFragmentShader(Identifier.fromNamespaceAndPath("veylance", "core/" + name))
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS);
        if (textured) {
            obj.withBindGroupLayout(BindGroupLayouts.SAMPLER0);
        }

        return obj.withColorTargetState(new ColorTargetState(blendFunction))
            .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withCull(false)
            .build();
    }

    static {
        BlendFunction translucent = BlendFunction.TRANSLUCENT;
        RenderPipeline screenPipeline2 = createPipeline("kill_screen", translucent, true);
        screenPipeline = screenPipeline2;
        BlendFactor srcAlpha = BlendFactor.SRC_ALPHA;
        BlendFactor one = BlendFactor.ONE;
        BlendFunction blendFunction = new BlendFunction(srcAlpha, one);
        RenderPipeline ghostPipeline2 = createPipeline("kill_ghost", blendFunction, false);
        ghostPipeline = ghostPipeline2;
        BlendFactor srcAlpha2 = BlendFactor.SRC_ALPHA;
        BlendFactor one2 = BlendFactor.ONE;
        BlendFunction blendFunction2 = new BlendFunction(srcAlpha2, one2);
        RenderPipeline dotPipeline2 = createPipeline("kill_dot", blendFunction2, false);
        dotPipeline = dotPipeline2;
    }

    public record Batch(
        RenderPipeline pipeline, TextureSetup textureSetup, Matrix3x2f pose, float[] xy, float[] uv, int[] colors, int vertices, ScreenRectangle bounds
    ) implements GuiElementRenderState {
        @Override
        public ScreenRectangle scissorArea() {
            return null;
        }

        @Override
        public void buildVertices(VertexConsumer vertexConsumer) {
            for (int i = 0; i < this.vertices; i++) {
                vertexConsumer.addVertexWith2DPose(this.pose, this.xy[i * 2], this.xy[i * 2 + 1])
                    .setUv(this.uv[i * 2], this.uv[i * 2 + 1])
                    .setColor(this.colors[i]);
            }
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                KillEffectGuiRenderer.Batch.class,
                "pipeline;textureSetup;pose;xy;uv;colors;vertices;bounds",
                "1:pipeline\n1:textureSetup\n1:pose\n1:xy\n1:uv\n1:colors\n1:vertices\n1:bounds"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                KillEffectGuiRenderer.Batch.class,
                "pipeline;textureSetup;pose;xy;uv;colors;vertices;bounds",
                "1:pipeline\n1:textureSetup\n1:pose\n1:xy\n1:uv\n1:colors\n1:vertices\n1:bounds"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                KillEffectGuiRenderer.Batch.class,
                "pipeline;textureSetup;pose;xy;uv;colors;vertices;bounds",
                "1:pipeline\n1:textureSetup\n1:pose\n1:xy\n1:uv\n1:colors\n1:vertices\n1:bounds"
            );
        }
    }
}
