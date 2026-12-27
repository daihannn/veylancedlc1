package ru.veylance.client.util;

import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.gui.UiDrawing;
import ru.veylance.client.gui.WidgetDrawing;
import ru.veylance.client.gui.WorldBlurRenderer;
import ru.veylance.client.hud.HudRenderer;
import ru.veylance.client.hud.HudDrawing;
import ru.veylance.client.module.misc.NameProtectModule;

final class GlobalsHud {
    private static final int ACCENT = 0xffc7cbd8, WHITE = 0xfff1f2f5, MUTED = 0xff9da3b2;
    private static final GuiShapeRenderer SHAPE = GuiShapeRenderer.INSTANCE;

    static void draw(GuiGraphicsExtractor g, WorldProjection projection, ClientLevel level, float partial,
                     List<GlobalsChannel.Mark> marks, List<GlobalsChannel.Peer> peers, int anarchy) {
        long now = System.nanoTime();
        float scale = HudRenderer.scale(g.guiWidth(), g.guiHeight());
        Vector3f v = new Vector3f();
        for (var peer : peers) {
            var state = peer.state();
            if (peer.expires() - now <= 0) continue;
            double[] p = state.position();
            double x = p[0], y = p[1], z = p[2], h = state.height(), r = state.width() * .5;
            for (Player player : level.players()) {
                if (player.getGameProfile().name().equalsIgnoreCase(peer.name())) {
                    Vec3 pos = player.getPosition(partial);
                    x = pos.x; y = pos.y; z = pos.z;
                    h = player.getBbHeight(); r = player.getBbWidth() * .5;
                    break;
                }
            }
            float left = Float.POSITIVE_INFINITY, right = Float.NEGATIVE_INFINITY;
            float top = left, bottom = right;
            boolean visible = true;
            for (int i = 0; i < 8; i++) {
                if (!projection.project(x + ((i & 1) == 0 ? -r : r), y + ((i & 2) == 0 ? 0 : h),
                        z + ((i & 4) == 0 ? -r : r), v)) {
                    visible = false;
                    break;
                }
                left = Math.min(left, v.x); right = Math.max(right, v.x);
                top = Math.min(top, v.y); bottom = Math.max(bottom, v.y);
            }
            if (!visible || right < 0 || left > g.guiWidth() || bottom < 0 || top > g.guiHeight()) continue;
            float center = (left + right) * .5f;
            float width = Math.max(12 * scale, right - left), height = Math.max(18 * scale, bottom - top);
            float leg = Math.min(10 * scale, Math.min(width, height) * .33f);
            int accent = state.hp() <= state.maximum() * .3f ? 0xffe58b8b : ACCENT;
            float stroke = Math.max(1, 1.25f * scale);
            for (int i = 0; i < 4; i++) {
                float cx = center + ((i & 1) == 0 ? -width : width) * .5f;
                float cy = top + ((i & 2) == 0 ? 0 : height);
                float dx = (i & 1) == 0 ? 0 : -leg + stroke;
                float dy = (i & 2) == 0 ? 0 : -leg + stroke;
                rect(g, cx + dx, cy, leg, stroke, .5f, ACCENT);
                rect(g, cx, cy + dy, stroke, leg, .5f, ACCENT);
            }
            String title = NameProtectModule.resolveLabel46(peer.name());
            String distanceText = Math.round(Math.sqrt(projection.distanceSquared(x,y,z))) + " м";
            String stats = (int)Math.ceil(state.hp()) + " HP   ·   Броня " + state.armor() + "   ·   " + action(state.action());
            float w = 30 + Math.max(UiDrawing.width(UiDrawing.face16,title,11) + UiDrawing.width(UiDrawing.face16,distanceText,10),UiDrawing.width(UiDrawing.face15,stats,9));
            panel(g,center,top - 4 * scale,scale,w,38);
            try {
                UiDrawing.text(g,UiDrawing.face16,title,9,6,11,ACCENT);
                UiDrawing.measure10(g,UiDrawing.face16,distanceText,w-9,6,10,ACCENT);
                UiDrawing.text(g,UiDrawing.face15,stats,9,19,9,WHITE);
            } finally { g.pose().popMatrix(); }
        }
        for (var pin : marks) {
            if (!projection.project(pin.x(),pin.y(),pin.z(),v)
                    || v.x < 0 || v.y < 0 || v.x > g.guiWidth() || v.y > g.guiHeight()) continue;
            String name = NameProtectModule.resolveLabel46(pin.name());
            String range = Math.round(Math.sqrt(projection.distanceSquared(pin.x(),pin.y(),pin.z()))) + " м";
            float w = 36 + Math.max(UiDrawing.width(UiDrawing.face16,range,12),UiDrawing.width(UiDrawing.face15,name,9));
            rect(g,v.x-3*scale,v.y-3*scale,6*scale,6*scale,3*scale,ACCENT);
            float markScale = scale * 1.18f;
            panel(g,v.x,v.y - 18*markScale,markScale,w,37);
            try {
                Player marked = level.players().stream().filter(p -> p.getGameProfile().name().equalsIgnoreCase(pin.name())).findFirst().orElse(null);
                if (marked != null) {
                    HudDrawing.render133(g, Minecraft.getInstance(), marked, 7, 9, 14);
                } else {
                    UiDrawing.icon(g,"pin",7,9,14,ACCENT);
                }
                UiDrawing.text(g,UiDrawing.face16,range,25,5,12,ACCENT);
                UiDrawing.text(g,UiDrawing.face15,name,25,18,9,MUTED);
            } finally { g.pose().popMatrix(); }
        }
    }

    private static void panel(GuiGraphicsExtractor g,float x,float y,float scale,float w,float h) {
        g.pose().pushMatrix();
        g.pose().translate(Math.max(2, Math.min(g.guiWidth()-w*scale-2,x-w*scale/2)),
            Math.max(2, Math.min(g.guiHeight()-h*scale-2,y-h*scale)));
        g.pose().scale(scale,scale);
        if (WorldBlurRenderer.ready()) {
            WidgetDrawing.drawWorldBlurPanel(g, 0, 0, w, h, 7, 0xB8131720);
        }
        rect(g,0,0,w,h,7,0xf20d1017);
    }

    private static void bar(GuiGraphicsExtractor g,float w,float y,float fraction,int color) {
        rect(g,8,y,w-16,2,1,0xff29453c);
        if (fraction>0) rect(g,8,y,Math.max(2,(w-16)*Math.min(1,fraction)),2,1,color);
    }

    private static void rect(GuiGraphicsExtractor g,float x,float y,float w,float h,float r,int color) {
        SHAPE.render191(g,x,y,w,h,r,color);
    }

    private static String action(String id) {
        return switch (id) {
            case "run" -> "Бежит";
            case "move" -> "Идёт";
            case "eat" -> "Ест";
            case "drink" -> "Пьёт";
            case "block" -> "Щит";
            case "aim" -> "Целится";
            case "fly" -> "Летит";
            case "water" -> "В воде";
            case "crouch" -> "Крадётся";
            case "use" -> "Использует";
            case "hit" -> "Атакует";
            case "hurt" -> "Получает урон";
            case "dead" -> "Погиб";
            default -> "Стоит";
        };
    }
}
