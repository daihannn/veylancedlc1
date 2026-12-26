package ru.veylance.client.hud;
import ru.veylance.client.ClientProfile;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.module.misc.NameProtectModule;
import ru.veylance.client.api.VeylanceApiClient;
import ru.veylance.client.gui.WidgetDrawing;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;

public final class WatermarkHudWidget implements HudWidget {
    public static final float ratio1008 = 36.0F;
    private static final String label307 = "26.3";
    private static final List entries71;

    @Override
    public HudSettings.Widget id() {
        return HudSettings.Widget.WATERMARK;
    }

    @Override
    public List parts() {
        return entries71;
    }

    @Override
    public float width(Minecraft mc) {
        return WidgetDrawing.easeValue("w.watermark", this.layout(null, mc, 0.0F, 0.0F));
    }

    @Override
    public float height(Minecraft mc) {
        return 36.0F;
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, Minecraft minecraft, float x, float y) {
        FigmaHudSkin.panel(graphics,"8",x,y,width(minecraft),36);
        this.layout(graphics,minecraft,x,y);
    }

    private float layout(GuiGraphicsExtractor graphics, Minecraft mc, float f, float f2) {
        float cursor=f+53;
        if(graphics!=null)FigmaHudSkin.asset(graphics,"8/imgIconCell",f,f2);
        for(HudPartOption part:(Iterable<HudPartOption>)(Object)HudPartOption.ordered(this.id(),entries71)) {
            if(part.id().equals("logo")||!HudPartOption.visible(this.id(),part))continue;
            if(cursor>f+53) {
                if(graphics!=null)FigmaHudSkin.asset(graphics,"8/imgFill",cursor+9.4F,f2+13.5F,1,9);
                cursor+=23;
            }
            String value=part.id().equals("user")?resolveLabel36():part.id().equals("fps")?Integer.toString(mc.getFps()):Integer.toString(ping(mc));
            String suffix=part.id().equals("fps")?"fps":part.id().equals("ping")?"ms":"";
            String icon=part.id().equals("user")?"8/imgIconUser":part.id().equals("fps")?"8/imgIconFps":"8/imgGroup1";
            if(graphics!=null) {
                FigmaHudSkin.centered(graphics,icon,cursor+6,f2+18);
                FigmaHudSkin.text(graphics,value,cursor+21,f2+18,12,FigmaHudSkin.TEXT);
                FigmaHudSkin.text(graphics,suffix,cursor+21+FigmaHudSkin.width(value,12)+2,f2+18,12,FigmaHudSkin.MUTED);
            }
            cursor+=21+FigmaHudSkin.width(value,12)+(suffix.isEmpty()?0:2+FigmaHudSkin.width(suffix,12));
        }
        return cursor-f+13;
    }

    public static float divider(GuiGraphicsExtractor graphics, float f, float f2, float f3) {
        if (graphics != null) {
            GuiShapeRenderer.INSTANCE.render191(graphics, f + 10.0F, f2 - f3 / 2.0F, 1.0F, f3, 0.0F, WidgetDrawing.blendColor10());
        }

        return f + 21.0F;
    }

    public static float metric(GuiGraphicsExtractor graphics, String str, String str2, String str3, String str4, float f, float f2) {
        float obj;
        if (graphics != null) {
            WidgetDrawing.icon(graphics, str2, f, f2 - 6.5F, 13.0F, WidgetDrawing.accent());
            obj = WidgetDrawing.value(graphics, str, str3, f + 18.0F, f2, 12.0F, WidgetDrawing.textArgb(), WidgetDrawing.face24, false);
            WidgetDrawing.text(graphics, WidgetDrawing.face26, str4, f + 18.0F + obj + 5.0F, f2 + 0.5F, 10.5F, WidgetDrawing.dim());
        } else {
            obj = WidgetDrawing.animatedValueWidth(str, str3, 12.0F, WidgetDrawing.face24);
        }

        return f + 18.0F + obj + 5.0F + WidgetDrawing.width(WidgetDrawing.face26, str4, 10.5F);
    }

    private static String resolveLabel36() {
        if (!VeylanceApiClient.online()) {
            Minecraft minecraft = Minecraft.getInstance();
            return minecraft.player == null ? "—" : NameProtectModule.resolveLabel47(minecraft.player.getGameProfile().name());
        } else {
            return NameProtectModule.resolveLabel47(ClientProfile.name());
        }
    }

    private static int ping(Minecraft mc) {
        if (mc.player == null) {
            return 0;
        }

        PlayerInfo playerInfo = mc.player.connection.getPlayerInfo(mc.player.getUUID());
        return playerInfo == null ? 0 : playerInfo.getLatency();
    }

    private static String label(String str) {
        String obj = str == null ? "" : str.strip();
        return obj.isEmpty() ? "Veylance" : obj;
    }

    static {
        HudPartOption hudPartOption = new HudPartOption("logo", "Логотип", true);
        HudPartOption hudPartOption2 = new HudPartOption("user", "Ник", false);
        HudPartOption hudPartOption3 = new HudPartOption("fps", "FPS", false);
        HudPartOption hudPartOption4 = new HudPartOption("ping", "Пинг", false);
        List list = List.of(hudPartOption, hudPartOption2, hudPartOption3, hudPartOption4);
        entries71 = list;
    }
}
