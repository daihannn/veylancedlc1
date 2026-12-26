package ru.veylance.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** The same three pieces assemble and separate on ordinary loading screens. */
public final class LoadingLogo {
    private static final Identifier[] PIECES = new Identifier[3];
    static { for (int i = 0; i < 3; i++) PIECES[i] = Identifier.fromNamespaceAndPath("veylance", "textures/gui/loading/veylance_piece_" + i + ".png"); }
    private LoadingLogo() {}
    public static Identifier[] textures() { return PIECES.clone(); }
    private static float smooth(float value) { float t = Math.clamp(value, 0F, 1F); return t*t*(3-2*t); }
    public static void draw(GuiGraphicsExtractor g, float centerX, float centerY, float width,
                            float seconds, float departure, float opacity) {
        float height = width * 0.5F;
        float[] offsetX = {-0.48F, 0.02F, 0.48F};
        float[] offsetY = {0.17F, -0.38F, 0.12F};
        for (int i = 0; i < 3; i++) {
            float enter = smooth((seconds - i*0.11F)/0.68F);
            float exit = smooth((departure - i*0.07F)/0.65F);
            float separation = Math.max(1-enter, exit);
            float alpha = Math.clamp(opacity * smooth((seconds-i*0.11F)/0.25F) * (1-exit), 0F, 1F);
            g.pose().pushMatrix();
            g.pose().translate(centerX + offsetX[i]*width*separation, centerY + offsetY[i]*width*separation);
            g.pose().rotate((i-1)*0.28F*separation);
            g.pose().translate(-width/2, -height/2);
            g.blit(RenderPipelines.GUI_TEXTURED, PIECES[i], 0, 0, 0F, 0F,
                Math.round(width), Math.round(height), 1024, 512, 1024, 512,
                Math.round(alpha*255)<<24 | 0xFFFFFF);
            g.pose().popMatrix();
        }
    }
}
