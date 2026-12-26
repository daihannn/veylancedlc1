package ru.veylance.client.gui;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2f;
import ru.veylance.mixin.GuiGraphicsExtractorAccessor;
import ru.veylance.client.util.RecordSupport;

public final class ArrowsGuiRenderer {
    private static final RenderPipeline arrowPipeline;

    private ArrowsGuiRenderer() {
    }

    public static void draw(GuiGraphicsExtractor graphics, float centreX, float centreY, float size, float angleRadians, int argb, float phase, float glow) {
        if (!(size <= 0.0F) && argb >>> 24 != 0) {
            Matrix3x2f obj = new Matrix3x2f(graphics.pose())
                .translate(centreX, centreY)
                .rotate(angleRadians)
                .translate(-size / 2.0F, -size / 2.0F)
                .scale(size, size);
            int i = (int)Math.floor(obj.m20() + Math.min(0.0F, obj.m00()) + Math.min(0.0F, obj.m10()));
            int i2 = (int)Math.floor(obj.m21() + Math.min(0.0F, obj.m01()) + Math.min(0.0F, obj.m11()));
            int i3 = (int)Math.ceil(obj.m20() + Math.max(0.0F, obj.m00()) + Math.max(0.0F, obj.m10()));
            int i4 = (int)Math.ceil(obj.m21() + Math.max(0.0F, obj.m01()) + Math.max(0.0F, obj.m11()));
            ((GuiGraphicsExtractorAccessor)graphics)
                .veylance$getGuiRenderState()
                .addGuiElement(
                    new ArrowsGuiRenderer.Chevron(
                        obj, argb, Math.round(phase * 1000.0F), Math.round(glow * 1000.0F), new ScreenRectangle(i, i2, i3 - i, i4 - i2)
                    )
                );
        }
    }

    public static RenderPipeline readValue1009() {
        return arrowPipeline;
    }

    static {
        Builder obj = RenderPipeline.builder();
        Identifier id = Identifier.fromNamespaceAndPath("veylance", "pipeline/arrows");
        Builder builder2 = obj.withLocation(id);
        Identifier id2 = Identifier.fromNamespaceAndPath("veylance", "core/ui_color");
        Builder builder3 = builder2.withVertexShader(id2);
        Identifier id3 = Identifier.fromNamespaceAndPath("veylance", "core/arrows");
        Builder builder4 = builder3.withFragmentShader(id3);
        BindGroupLayout projection = BindGroupLayouts.PROJECTION;
        Builder builder5 = builder4.withBindGroupLayout(projection);
        BindGroupLayout dynamicTransforms = BindGroupLayouts.DYNAMIC_TRANSFORMS;
        Builder builder6 = builder5.withBindGroupLayout(dynamicTransforms);
        BlendFunction translucentPremultipliedAlpha = BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA;
        ColorTargetState colorTargetState = new ColorTargetState(translucentPremultipliedAlpha);
        Builder builder7 = builder6.withColorTargetState(colorTargetState);
        CompareOp alwaysPass = CompareOp.ALWAYS_PASS;
        DepthStencilState depthStencilState = new DepthStencilState(alwaysPass, false);
        Builder builder8 = builder7.withDepthStencilState(depthStencilState);
        VertexFormat positionColorTexLightmap = DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP;
        Builder builder9 = builder8.withVertexBinding(0, positionColorTexLightmap);
        PrimitiveTopology quads = PrimitiveTopology.QUADS;
        RenderPipeline arrowPipeline2 = builder9.withPrimitiveTopology(quads).build();
        arrowPipeline = arrowPipeline2;
    }

    public record Chevron(Matrix3x2f pose, int color, int phase, int glow, ScreenRectangle bounds) implements GuiElementRenderState {
        @Override
        public RenderPipeline pipeline() {
            return ArrowsGuiRenderer.readValue1009();
        }

        @Override
        public TextureSetup textureSetup() {
            return TextureSetup.noTexture();
        }

        @Override
        public ScreenRectangle scissorArea() {
            return null;
        }

        @Override
        public void buildVertices(VertexConsumer vertexConsumer) {
            this.vertex(vertexConsumer, 0.0F, 0.0F);
            this.vertex(vertexConsumer, 0.0F, 1.0F);
            this.vertex(vertexConsumer, 1.0F, 1.0F);
            this.vertex(vertexConsumer, 1.0F, 0.0F);
        }

        private void vertex(VertexConsumer vertices, float x, float y) {
            vertices.addVertexWith2DPose(this.pose, x, y).setColor(this.color).setUv(x, y).setUv2(this.phase, this.glow);
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, ArrowsGuiRenderer.Chevron.class, "pose;color;phase;glow;bounds", "1:pose\n1:color\n1:phase\n1:glow\n1:bounds");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, ArrowsGuiRenderer.Chevron.class, "pose;color;phase;glow;bounds", "1:pose\n1:color\n1:phase\n1:glow\n1:bounds");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this, obj, ArrowsGuiRenderer.Chevron.class, "pose;color;phase;glow;bounds", "1:pose\n1:color\n1:phase\n1:glow\n1:bounds"
            );
        }
    }
}
