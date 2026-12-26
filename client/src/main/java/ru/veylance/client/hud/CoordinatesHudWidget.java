package ru.veylance.client.hud;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.util.ServerTickRate;
import ru.veylance.client.gui.WidgetDrawing;

import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ServerData;

public final class CoordinatesHudWidget implements HudWidget {
    private static final float widgetHeight = 32.0F;
    private static final String[] labelArray45;
    private double previousX = Double.NaN;
    private double previousZ = Double.NaN;
    private double smoothedBlocksPerSecond;
    private Object lastLevel;
    private static final List entries63;

    @Override
    public HudSettings.Widget id() {
        return HudSettings.Widget.COORDINATES;
    }

    @Override
    public List parts() {
        return entries63;
    }

    @Override
    public void tick(Minecraft minecraft) {
        if (this.lastLevel != minecraft.level) {
            this.lastLevel = minecraft.level;
            ServerTickRate.reset();
        }

        if (minecraft.player == null) {
            this.previousX = this.previousZ = Double.NaN;
            this.smoothedBlocksPerSecond = 0.0;
        } else {
            double previousX = minecraft.player.getX();
            double previousZ = minecraft.player.getZ();
            if (!Double.isNaN(this.previousX)) {
                double obj = Math.hypot(previousX - this.previousX, previousZ - this.previousZ) * 20.0;
                if (obj > 100.0) {
                    obj = 0.0;
                }

                this.smoothedBlocksPerSecond = this.smoothedBlocksPerSecond + (obj - this.smoothedBlocksPerSecond) * 0.3;
                if (this.smoothedBlocksPerSecond < 0.05) {
                    this.smoothedBlocksPerSecond = 0.0;
                }
            }

            this.previousX = previousX;
            this.previousZ = previousZ;
        }
    }

    @Override
    public float width(Minecraft mc) {
        return Math.max(224.88F,Math.max(53+FigmaHudSkin.width(server(mc),12)+20+FigmaHudSkin.width(String.format(Locale.ROOT,"%.1f",ServerTickRate.tps()),12)+FigmaHudSkin.width("tps",12)+14,53+FigmaHudSkin.width(mc.player==null?"x 0  y 0  z 0":"x "+mc.player.getBlockX()+"  y "+mc.player.getBlockY()+"  z "+mc.player.getBlockZ(),12)+20+FigmaHudSkin.width(String.format(Locale.ROOT,"%.2f",this.smoothedBlocksPerSecond),12)+FigmaHudSkin.width("b/s",11)+14));
    }

    @Override
    public float height(Minecraft mc) {
        return 78F;
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, Minecraft minecraft, float x, float y) {
        String host=server(minecraft);
        if(host.isEmpty())host="Singleplayer";
        String tps=String.format(Locale.ROOT,"%.1f",ServerTickRate.tps());
        String bps=String.format(Locale.ROOT,"%.2f",this.smoothedBlocksPerSecond);
        int bx=minecraft.player==null?0:minecraft.player.getBlockX(),by=minecraft.player==null?0:minecraft.player.getBlockY(),bz=minecraft.player==null?0:minecraft.player.getBlockZ();
        String coords="x "+bx+"  y "+by+"  z "+bz;
        float row1=53+FigmaHudSkin.width(host,12)+20+FigmaHudSkin.width(tps,12)+FigmaHudSkin.width("tps",12)+14;
        float row2=53+FigmaHudSkin.width(coords,12)+20+FigmaHudSkin.width(bps,12)+FigmaHudSkin.width("b/s",11)+14;
        FigmaHudSkin.panel(graphics,"44",x,y,row1,36);
        if(FigmaHudSkin.theme()==0) FigmaHudSkin.asset(graphics,"44/imgFill",x,y,40,36);
        FigmaHudSkin.centered(graphics,"44/imgGroup1",x+20,y+18);
        float cursor=x+53+FigmaHudSkin.text(graphics,host,x+53,y+18,12,FigmaHudSkin.TEXT);
        GuiShapeRenderer.INSTANCE.render191(graphics,cursor+10,y+13.5F,1,9,0,0xFF252630);
        cursor+=21;cursor+=FigmaHudSkin.text(graphics,tps,cursor,y+18,12,FigmaHudSkin.TEXT);
        FigmaHudSkin.text(graphics,"tps",cursor+2,y+18,12,FigmaHudSkin.MUTED);
        FigmaHudSkin.nine(graphics,"44/imgGroup2",x,y+42,row2,36,14);
        if(FigmaHudSkin.theme()==0) FigmaHudSkin.asset(graphics,"44/imgIconCell",x,y+42,40,36);
        else WidgetDrawing.drawCenteredIcon(graphics,"pin",x+20,y+60,14,FigmaHudSkin.themed(FigmaHudSkin.ACCENT));
        cursor=x+53+FigmaHudSkin.text(graphics,coords,x+53,y+60,12,FigmaHudSkin.TEXT);
        GuiShapeRenderer.INSTANCE.render191(graphics,cursor+10,y+55.5F,1,9,0,0xFF252630);
        cursor+=21;cursor+=FigmaHudSkin.text(graphics,bps,cursor,y+60,12,FigmaHudSkin.TEXT);
        FigmaHudSkin.text(graphics,"b/s",cursor+2,y+60,11,FigmaHudSkin.MUTED);
    
    }

    private float layout(GuiGraphicsExtractor graphics, Minecraft mc, float f, float f2) {
        float obj = f2 + 16.0F;
        float f3 = f + 8.0F;
        boolean flag = true;
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        float f4 = instance.opacity();

        for (HudPartOption hudPartOption : (Iterable<HudPartOption>)(Object)HudPartOption.ordered(this.id(), entries63)) {
            float obj2 = HudPartOption.shown(this.id(), hudPartOption);
            if (!(obj2 < 0.005F)) {
                String obj3 = hudPartOption.id().equals("server") ? server(mc) : null;
                if (obj3 == null || !obj3.isEmpty()) {
                    float obj4 = f3;
                    if (graphics != null) {
                        instance.draw41(f4 * obj2 * obj2);
                    }

                    if (!flag) {
                        f3 = WatermarkHudWidget.divider(graphics, f3, obj, 12.0F);
                    }

                    flag = false;
                    String str = hudPartOption.id();

                    f3 = switch (str) {
                        case "server" -> {
                            if (graphics != null) {
                                WidgetDrawing.icon(graphics, "server", f3, obj - 7.0F, 14.0F, WidgetDrawing.accent());
                                WidgetDrawing.text(graphics, WidgetDrawing.face23, obj3, f3 + 20.0F, obj, 11.5F, WidgetDrawing.textArgb());
                            }

                            yield f3 + (20.0F + WidgetDrawing.width(WidgetDrawing.face23, obj3, 11.5F));
                        }
                        case "coords" -> {
                            int[] obj5 = mc.player == null
                                ? new int[3]
                                : new int[]{mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ()};
                            if (graphics != null) {
                                WidgetDrawing.icon(graphics, "pin", f3, obj - 6.0F, 12.0F, WidgetDrawing.accent());
                            }

                            f3 += 16.0F;

                            for (int i = 0; i < 3; i++) {
                                if (graphics != null) {
                                    WidgetDrawing.text(graphics, WidgetDrawing.face26, labelArray45[i], f3, obj + 0.5F, 10.0F, WidgetDrawing.dim());
                                }

                                f3 += WidgetDrawing.width(WidgetDrawing.face26, labelArray45[i], 10.0F) + 4.0F;
                                String str2 = Integer.toString(obj5[i]);
                                f3 += graphics != null
                                    ? WidgetDrawing.value(
                                        graphics, "info." + labelArray45[i], str2, f3, obj, 11.0F, WidgetDrawing.textArgb(), WidgetDrawing.face23, false
                                    )
                                    : WidgetDrawing.animatedValueWidth("info." + labelArray45[i], str2, 11.0F, WidgetDrawing.face23);
                                if (i < 2) {
                                    f3 += 4.0F;
                                }
                            }

                            yield f3;
                        }
                        case "bps" -> compute127(
                            graphics,
                            "info.bps",
                            "gauge",
                            String.format(Locale.ROOT, "%.2f", this.smoothedBlocksPerSecond),
                            "bps",
                            WidgetDrawing.textArgb(),
                            WidgetDrawing.accent(),
                            f3,
                            obj
                        );
                        default -> compute127(graphics, "info.tps", "zap", String.format(Locale.ROOT, "%.1f", ServerTickRate.tps()), "tps", computeIndex77(), computeIndex77(), f3, obj);
                    };
                    f3 = obj4 + (f3 - obj4) * obj2;
                }
            }
        }

        if (graphics != null) {
            instance.draw41(f4);
        }

        return Math.max(40.0F, f3 + 12.0F - f);
    }

    private static int computeIndex77() {
        float obj = ServerTickRate.tps();
        return obj >= 18.0F ? WidgetDrawing.computeIndex75() : (obj >= 14.0F ? WidgetDrawing.blendColor8() : WidgetDrawing.computeIndex76());
    }

    private static float compute127(GuiGraphicsExtractor graphics, String str, String str2, String str3, String str4, int i, int i2, float f, float f2) {
        float obj;
        if (graphics != null) {
            WidgetDrawing.icon(graphics, str2, f, f2 - 6.0F, 12.0F, i2);
            obj = WidgetDrawing.value(graphics, str, str3, f + 16.0F, f2, 11.0F, i, WidgetDrawing.face23, false);
            WidgetDrawing.text(graphics, WidgetDrawing.face26, str4, f + 16.0F + obj + 4.0F, f2 + 0.5F, 10.0F, WidgetDrawing.dim());
        } else {
            obj = WidgetDrawing.animatedValueWidth(str, str3, 11.0F, WidgetDrawing.face23);
        }

        return f + 16.0F + obj + 4.0F + WidgetDrawing.width(WidgetDrawing.face26, str4, 10.0F);
    }

    private static String server(Minecraft mc) {
        ServerData currentServer = mc.getCurrentServer();
        if (currentServer != null) {
            return currentServer.ip.replaceFirst(":25565$", "");
        } else {
            return mc.hasSingleplayerServer() ? "Одиночная" : "";
        }
    }

    static {
        String[] obj = new String[]{"X", "Y", "Z"};
        labelArray45 = obj;
        HudPartOption hudPartOption = new HudPartOption("server", "Сервер", false);
        HudPartOption hudPartOption2 = new HudPartOption("coords", "Координаты", false);
        HudPartOption hudPartOption3 = new HudPartOption("bps", "Скорость", false);
        HudPartOption hudPartOption4 = new HudPartOption("tps", "TPS", false);
        List list = List.of(hudPartOption, hudPartOption2, hudPartOption3, hudPartOption4);
        entries63 = list;
    }
}
