package ru.veylance.client.hud;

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
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.mixin.GuiGraphicsExtractorAccessor;

/** A single nine-slice quad avoids antialiased seams between adjacent patches. */
public final class FigmaPanelRenderer {
    private static Identifier id(String p) { return Identifier.fromNamespaceAndPath("veylance",p); }
    private static final RenderPipeline PIPELINE=RenderPipeline.builder()
        .withLocation(id("pipeline/figma_hud_panel"))
        .withVertexShader(id("core/ui_image_rounded"))
        .withFragmentShader(id("core/figma_hud_panel"))
        .withBindGroupLayout(BindGroupLayouts.PROJECTION)
        .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
        .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS,false))
        .withVertexBinding(0,DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP)
        .withPrimitiveTopology(PrimitiveTopology.QUADS).build();
    private FigmaPanelRenderer() {}
    public static void draw(GuiGraphicsExtractor g,Identifier texture,float x,float y,float w,float h,float corner) {
        if(w<=0||h<=0)return;
        // Resource packs cache shader sources at reload time. A live code update
        // may precede that reload; retain a safe renderer until the shader exists.
        if(RenderSystem.getCompiledPipelineNullable(PIPELINE)==null) {
            GuiShapeRenderer.INSTANCE.render190(g,texture,x,y,w,h,0,0,1,0,1,-1,false);
            return;
        }
        var mc=Minecraft.getInstance();
        var setup=TextureSetup.singleTexture(mc.getTextureManager().getTexture(texture).getTextureView(),RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
        float scale=(float)Math.hypot(g.pose().m00(),g.pose().m01())*mc.getWindow().getGuiScale();
        int alpha=Math.round(GuiShapeRenderer.INSTANCE.opacity()*255)<<24|0xFFFFFF;
        var clip=GuiShapeRenderer.INSTANCE.resolveScreenRectangle2();
        var bounds=new ScreenRectangle(0,0,g.guiWidth(),g.guiHeight());
        ((GuiGraphicsExtractorAccessor)g).veylance$getGuiRenderState().addGuiElement(new Quad(setup,new Matrix3x2f(g.pose()).translate(x,y).scale(w,h),alpha,Math.round(corner*scale*16),clip,bounds));
    }
    private record Quad(TextureSetup textureSetup,Matrix3x2f pose,int color,int corner,ScreenRectangle scissorArea,ScreenRectangle bounds) implements GuiElementRenderState {
        public RenderPipeline pipeline(){return PIPELINE;}
        public void buildVertices(VertexConsumer c){vertex(c,0,0,0);vertex(c,0,1,2);vertex(c,1,1,3);vertex(c,1,0,1);}
        private void vertex(VertexConsumer c,float x,float y,int n){c.addVertexWith2DPose(pose,x,y).setColor(color).setUv(x,y).setUv2(corner,n);}
    }
}
