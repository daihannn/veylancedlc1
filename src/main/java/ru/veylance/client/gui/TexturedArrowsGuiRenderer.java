package ru.veylance.client.gui;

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
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2f;
import ru.veylance.client.util.RenderColors;
import ru.veylance.mixin.GuiGraphicsExtractorAccessor;

public final class TexturedArrowsGuiRenderer {
    private static final Identifier[] TEXTURES = {
        id("textures/arrows/type_1.png"),
        id("textures/arrows/type_2.png"),
        id("textures/arrows/type_3.png")
    };
    private static final RenderPipeline PIPELINE = RenderPipeline.builder()
        .withLocation(id("pipeline/textured_arrows"))
        .withVertexShader(id("core/kill_gui"))
        .withFragmentShader(id("core/textured_arrows"))
        .withBindGroupLayout(BindGroupLayouts.PROJECTION)
        .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
        .withColorTargetState(new ColorTargetState(new BlendFunction(
            BlendFactor.SRC_ALPHA, BlendFactor.ONE, BlendFactor.ZERO, BlendFactor.ONE)))
        .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
        .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withCull(false)
        .build();

    private TexturedArrowsGuiRenderer() {
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("veylance", path);
    }

    public static void draw(GuiGraphicsExtractor graphics, float centreX, float centreY, float size,
                            float angleRadians, int firstColor, int secondColor, float phase, int type) {
        if (!Float.isFinite(centreX) || !Float.isFinite(centreY) || !Float.isFinite(size)
            || !Float.isFinite(angleRadians) || !Float.isFinite(phase) || size <= 0 || firstColor >>> 24 == 0) {
            return;
        }
        Matrix3x2f pose = new Matrix3x2f(graphics.pose())
            .translate(centreX, centreY).rotate(angleRadians)
            .translate(-size / 2, -size / 2).scale(size, size);
        float minX = pose.m20() + Math.min(0, pose.m00()) + Math.min(0, pose.m10());
        float minY = pose.m21() + Math.min(0, pose.m01()) + Math.min(0, pose.m11());
        float maxX = pose.m20() + Math.max(0, pose.m00()) + Math.max(0, pose.m10());
        float maxY = pose.m21() + Math.max(0, pose.m01()) + Math.max(0, pose.m11());
        int left = (int)Math.floor(minX), top = (int)Math.floor(minY);
        ScreenRectangle bounds = new ScreenRectangle(left, top,
            (int)Math.ceil(maxX) - left, (int)Math.ceil(maxY) - top);
        Identifier texture = TEXTURES[Math.clamp(type, 0, TEXTURES.length - 1)];
        TextureSetup setup = TextureSetup.singleTexture(
            Minecraft.getInstance().getTextureManager().getTexture(texture).getTextureView(),
            RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
        int alpha = 255;
        int topLeft = cornerColor(firstColor, secondColor, phase, alpha);
        int bottomLeft = cornerColor(firstColor, secondColor, phase + 0.25F, alpha);
        int bottomRight = cornerColor(firstColor, secondColor, phase + 0.5F, alpha);
        int topRight = cornerColor(firstColor, secondColor, phase + 0.75F, alpha);
        ((GuiGraphicsExtractorAccessor)graphics).veylance$getGuiRenderState().addGuiElement(
            new ArrowQuad(setup, pose, topLeft, bottomLeft, bottomRight, topRight, bounds));
    }

    private static int cornerColor(int first, int second, float phase, int alpha) {
        float amount = 0.5F - 0.5F * (float)Math.cos(phase * Math.PI * 2);
        return alpha << 24 | RenderColors.mix(first, second, amount) & 0xFFFFFF;
    }

    private record ArrowQuad(TextureSetup textureSetup, Matrix3x2f pose,
                             int topLeft, int bottomLeft, int bottomRight, int topRight,
                             ScreenRectangle bounds) implements GuiElementRenderState {
        @Override
        public RenderPipeline pipeline() {
            return PIPELINE;
        }

        @Override
        public ScreenRectangle scissorArea() {
            return null;
        }

        @Override
        public void buildVertices(VertexConsumer vertices) {
            vertex(vertices, 0, 0, topLeft);
            vertex(vertices, 0, 1, bottomLeft);
            vertex(vertices, 1, 1, bottomRight);
            vertex(vertices, 1, 0, topRight);
        }

        private void vertex(VertexConsumer vertices, float x, float y, int color) {
            vertices.addVertexWith2DPose(pose, x, y).setUv(x, y).setColor(color);
        }
    }
}
