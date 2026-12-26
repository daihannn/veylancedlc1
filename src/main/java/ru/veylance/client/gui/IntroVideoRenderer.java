package ru.veylance.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.*;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2f;
import ru.veylance.mixin.GuiGraphicsExtractorAccessor;

/** Full-viewport video with menu-matched rose grading. */
public final class IntroVideoRenderer {
    private static Identifier id(String path) { return Identifier.fromNamespaceAndPath("veylance", path); }
    private static final RenderPipeline PIPELINE = RenderPipeline.builder()
        .withLocation(id("pipeline/intro_video"))
        .withVertexShader(id("core/ui_image_rounded"))
        .withFragmentShader(id("core/intro_video"))
        .withBindGroupLayout(BindGroupLayouts.PROJECTION)
        .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
        .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
        .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP)
        .withPrimitiveTopology(PrimitiveTopology.QUADS).build();
    private IntroVideoRenderer() {}
    public static void draw(GuiGraphicsExtractor g, Identifier image, int width, int height, float opacity) {
        // Work in viewport coordinates, independently of the menu's fixed design canvas.
        float scale = Math.max((float)g.guiWidth() / width, (float)g.guiHeight() / height);
        float w = width * scale, h = height * scale;
        Matrix3x2f pose = new Matrix3x2f().translate((g.guiWidth() - w) / 2, (g.guiHeight() - h) / 2).scale(w, h);
        var texture = Minecraft.getInstance().getTextureManager().getTexture(image).getTextureView();
        var setup = TextureSetup.singleTexture(texture, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
        int color = Math.round(255 * Math.clamp(opacity, 0F, 1F)) << 24 | 0xFFFFFF;
        var bounds = new ScreenRectangle(0, 0, g.guiWidth(), g.guiHeight());
        ((GuiGraphicsExtractorAccessor)g).veylance$getGuiRenderState().addGuiElement(new MorphQuad(setup, pose, color, 0, bounds, bounds));
    }
    private record MorphQuad(TextureSetup textureSetup, Matrix3x2f pose, int color, int progress,
                             ScreenRectangle scissorArea, ScreenRectangle bounds) implements GuiElementRenderState {
        @Override public RenderPipeline pipeline() { return PIPELINE; }
        @Override public void buildVertices(VertexConsumer consumer) {
            vertex(consumer, 0, 0, 0); vertex(consumer, 0, 1, 2);
            vertex(consumer, 1, 1, 3); vertex(consumer, 1, 0, 1);
        }
        private void vertex(VertexConsumer consumer, float x, float y, int corner) {
            consumer.addVertexWith2DPose(pose, x, y).setColor(color).setUv(x, y).setUv2(progress, corner);
        }
    }
}
