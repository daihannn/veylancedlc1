package ru.veylance.client.hud;
import ru.veylance.client.util.AnimatedHudRows;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.module.misc.NameProtectModule;
import ru.veylance.client.util.StaffRoleLabels;
import ru.veylance.client.gui.WidgetDrawing;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.PlayerTeam;
import ru.veylance.client.util.RecordSupport;

public final class StaffHudWidget implements HudWidget {
    private final AnimatedHudRows animatedHudRows8 = new AnimatedHudRows(((Function)((_p0) -> ((StaffHudWidget.Entry)_p0).id())));
    private List entries70 = List.of();
    private final Map table62 = new HashMap();
    private Object state187;
    private float ratio1000;
    private int count422;

    @Override
    public HudSettings.Widget id() {
        return HudSettings.Widget.STAFF;
    }

    @Override
    public float width(Minecraft mc) {
        return 184F;
    }

    @Override
    public float height(Minecraft mc) {
        return FigmaHudSkin.listHeight(this.ratio1000,22)+4;
    }

    @Override
    public boolean isVisible(Minecraft minecraft) {
        return this.animatedHudRows8.hasActiveRows();
    }

    @Override
    public void tick(Minecraft minecraft) {
        if (this.state187 != minecraft.level) {
            this.state187 = minecraft.level;
            this.entries70 = List.of();
            this.animatedHudRows8.clear();
            this.table62.clear();
        }

        if (minecraft.getConnection() == null) {
            this.entries70 = List.of();
        } else {
            ArrayList obj = new ArrayList();

            for (PlayerInfo playerInfo : minecraft.getConnection().getOnlinePlayers()) {
                GameProfile obj2 = playerInfo.getProfile();
                PlayerTeam playerTeam = playerInfo.getTeam();
                Component component = playerInfo.getTabListDisplayName();
                String str = playerTeam == null ? "" : playerTeam.getPlayerPrefix().getString();
                String str2 = playerTeam == null ? "" : playerTeam.getPlayerSuffix().getString();
                String str3 = component == null ? "" : component.getString();
                String str4 = str + "\u0000" + str2 + "\u0000" + str3;
                StaffHudWidget.RankCache rankCache = (StaffHudWidget.RankCache)this.table62.get(obj2.id());
                String str5 = rankCache != null && rankCache.labels().equals(str4) ? rankCache.role() : StaffRoleLabels.detect(obj2.name(), str, str2, str3);
                if (rankCache == null || !rankCache.labels().equals(str4)) {
                    if (this.table62.size() > 1024) {
                        this.table62.clear();
                    }

                    this.table62.put(obj2.id(), new StaffHudWidget.RankCache(str4, str5));
                }

                if (!str5.isEmpty()) {
                    obj.add(new StaffHudWidget.Entry(obj2.id(), obj2.name(), str5, playerInfo));
                }
            }

            obj.sort(Comparator.comparing(((Function)((_p0) -> ((StaffHudWidget.Entry)_p0).name())), String.CASE_INSENSITIVE_ORDER));
            this.entries70 = List.copyOf(obj);
        }
    }

    @Override
    public void update(Minecraft minecraft, float deltaSeconds) {
        List obj = this.entries70;
        if (obj.size() < 2 && WidgetDrawing.preview(minecraft) && minecraft.player != null && minecraft.getConnection() != null) {
            PlayerInfo obj2 = minecraft.getConnection().getPlayerInfo(minecraft.player.getUUID());
            if (obj2 != null) {
                String[][] obj3 = new String[][]{{"makena", "Модер"}, {"ari_mod", "Хелпер"}, {"Spectre", "Админ"}};
                ArrayList list = new ArrayList(obj);

                for (int i = 0; list.size() < 3 && i < obj3.length; i++) {
                    list.add(new StaffHudWidget.Entry(new UUID(359167L, i), obj3[i][0], obj3[i][1], obj2));
                }

                obj = list;
            }
        }

        this.count422 = obj.size();
        this.animatedHudRows8.update(obj, deltaSeconds);
        this.ratio1000 = HudDrawing.approach(this.ratio1000, this.animatedHudRows8.shownRowExtent(), deltaSeconds);
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, Minecraft minecraft, float x, float y) {
        FigmaHudSkin.header(graphics,"389",x,y,184,height(minecraft),"Staff List","imgIconShield",null);
        for(AnimatedHudRows.Row row:(Iterable<AnimatedHudRows.Row>)(Object)this.animatedHudRows8.rows()) {
            Entry entry=(Entry)row.value();float top=y+46+row.position()*22,cy=top+8;
            float opacity=AnimatedHudRows.beginRow(graphics,row,x,top,184,16);
            graphics.pose().pushMatrix(); graphics.pose().translate(x+14,cy-6);
            PlayerFaceExtractor.extractRenderState(graphics,entry.info().getSkin(),0,0,12,-1);graphics.pose().popMatrix();
            String role=entry.role(),name=NameProtectModule.resolveLabel46(entry.name());
            float rw=Math.min(56,FigmaHudSkin.width(role,11));
            FigmaHudSkin.text(graphics,FigmaHudSkin.fit(name,12,128-rw),x+33,cy,12,FigmaHudSkin.TEXT);
            FigmaHudSkin.right(graphics,FigmaHudSkin.fit(role,11,56),x+171,cy+.5F,11,FigmaHudSkin.ACCENT);
            AnimatedHudRows.end(graphics,opacity);
        }
    }

    public record Entry(UUID id, String name, String role, PlayerInfo info) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, StaffHudWidget.Entry.class, "id;name;role;info", "1:id\n1:name\n1:role\n1:info");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, StaffHudWidget.Entry.class, "id;name;role;info", "1:id\n1:name\n1:role\n1:info");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, StaffHudWidget.Entry.class, "id;name;role;info", "1:id\n1:name\n1:role\n1:info");
        }
    }

    public record RankCache(String labels, String role) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, StaffHudWidget.RankCache.class, "labels;role", "1:labels\n1:role");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, StaffHudWidget.RankCache.class, "labels;role", "1:labels\n1:role");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, StaffHudWidget.RankCache.class, "labels;role", "1:labels\n1:role");
        }
    }

}
