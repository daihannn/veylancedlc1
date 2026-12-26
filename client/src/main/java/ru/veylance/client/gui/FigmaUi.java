package ru.veylance.client.gui;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

final class FigmaUi {
    private static final Map<String, Identifier> ICONS = new HashMap<>();
    private static final Identifier BLUR = Identifier.fromNamespaceAndPath("veylance", "textures/menu/mainmenu_figma_pink_blur.png");

    static void icon(GuiGraphicsExtractor g, String name, float x, float y, float w, float h, int tint) {
        if(name.equals("find"))name="search";
        Identifier id = ICONS.computeIfAbsent(name, key -> Identifier.fromNamespaceAndPath("veylance", "textures/menu/figma/" + key + ".png"));
        if (name.equals("save")) {
            UiDrawing.guiShapeRenderer20.render190(g,id,x+(w-16)/2,y+(h-16)/2,16,16,0,1F/3F,2F/3F,1F/3F,2F/3F,tint,false);
            return;
        }
        float nativeWidth=w, nativeHeight=h;
        switch(name) {
            case "right" -> {nativeWidth=3.65876F;nativeHeight=6.4709F;}
            case "arrows" -> {nativeWidth=5.15907F;nativeHeight=9.28362F;}
            case "file" -> {nativeWidth=12.1867F;nativeHeight=9.84312F;}
            case "house" -> {nativeWidth=10.5005F;nativeHeight=10.9381F;}
            case "search" -> {nativeWidth=10.9813F;nativeHeight=10.9818F;}
            default -> {}
        }
        float scale=Math.min(1,Math.min(w/nativeWidth,h/nativeHeight));
        float iw=nativeWidth*scale, ih=nativeHeight*scale;
        UiDrawing.guiShapeRenderer20.render190(g,id,x+(w-iw)/2,y+(h-ih)/2,iw,ih,0,0,1,0,1,tint,false);
    }

    static void glass(GuiGraphicsExtractor g, float x, float y, float w, float h, float radius, int fill) {
        var r = UiDrawing.guiShapeRenderer20;
        float left = g.pose().transformPosition(x, y, new org.joml.Vector2f()).x / g.guiWidth();
        float top = g.pose().transformPosition(x, y, new org.joml.Vector2f()).y / g.guiHeight();
        r.render190(g, BLUR, x, y, w, h, radius, left, left + w*g.pose().m00()/g.guiWidth(),
            top, top + h*g.pose().m11()/g.guiHeight(), 0xF2FFFFFF, false);
        r.render191(g, x, y, w, h, radius, fill);

    }
    static void footer(GuiGraphicsExtractor graphics) {
        UiDrawing.measure8(graphics, FontRenderer.Face.GOOGLE_SANS_FLEX_REGULAR, "Veylance products are in no way affiliated with Mojang.", 960.0F, 1004.0F, 12.0F, 0x40FFFFFF);
        UiDrawing.measure8(graphics, FontRenderer.Face.GOOGLE_SANS_FLEX_REGULAR, "By launching the game, you automatically agree to our", 960.0F, 1020.0F, 12.0F, 0x40FFFFFF);
        UiDrawing.measure8(graphics, FontRenderer.Face.GOOGLE_SANS_FLEX_REGULAR, "Privacy Policy and Terms of Use", 960.0F, 1036.0F, 12.0F, 0x40FFFFFF);
    }
}
