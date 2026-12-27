package ru.veylance.client.hud;
import ru.veylance.client.util.AnimatedHudRows;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.module.misc.NameProtectModule;
import ru.veylance.client.module.misc.GlobalsModule;
import ru.veylance.client.util.GlobalsChannel;
import ru.veylance.client.gui.WidgetDrawing;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class GlobalsHudWidget implements HudWidget {
    private final AnimatedHudRows animatedHudRows6 = new AnimatedHudRows((Function<Member, String>)Member::name);
    private List<Member> entries69 = List.of();
    private float ratio993;

    @Override
    public HudSettings.Widget id() {
        return HudSettings.Widget.GLOBALS;
    }

    @Override
    public boolean isVisible(Minecraft minecraft) {
        return this.animatedHudRows6.hasActiveRows();
    }

    @Override
    public float width(Minecraft mc) {
        return 184F;
    }

    @Override
    public float height(Minecraft mc) {
        return 50F+this.ratio993*27F;
    }

    @Override
    public void tick(Minecraft minecraft) {
        List<Member> rows = new ArrayList<>();
        if (minecraft.player != null && minecraft.level != null) {
            ClientPacketListener connection = minecraft.getConnection();
            for (GlobalsChannel.Peer peer : GlobalsModule.currentPeers()) {
                if (peer.expires() - System.nanoTime() <= 0) continue;
                String name = peer.name();
                PlayerInfo info = connection == null ? null : connection.getPlayerInfo(name);
                Player local = null;
                for (Player player : minecraft.level.players()) {
                    if (player.getGameProfile().name().equalsIgnoreCase(name)) {
                        local = player;
                        break;
                    }
                }
                var state = peer.state();
                double[] pos = state.position();
                double distance = minecraft.player.position().distanceTo(new net.minecraft.world.phys.Vec3(pos[0],pos[1],pos[2]));
                rows.add(new Member(name, true, local, info, state.hp(), Math.round(distance)));
            }
        }
        rows.sort(Comparator.comparing(Member::name, String.CASE_INSENSITIVE_ORDER));
        this.entries69 = rows;
        if (this.entries69.isEmpty() && WidgetDrawing.preview(minecraft) && minecraft.player != null) {
            this.entries69 = List.of(
                new Member("Alex", true, null, null, 18, 24),
                new Member("Steve", true, null, null, 12, 67)
            );
        }
    }

    @Override
    public void update(Minecraft minecraft, float deltaSeconds) {
        this.animatedHudRows6.update(this.entries69, deltaSeconds);
        this.ratio993 = HudDrawing.approach(this.ratio993, this.animatedHudRows6.shownRowExtent(), deltaSeconds);
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, Minecraft minecraft, float x, float y) {
        FigmaHudSkin.header(graphics,"332",x,y,184,height(minecraft),"Globals","imgIconUsers",null);
        for(AnimatedHudRows.Row row:(Iterable<AnimatedHudRows.Row>)(Object)this.animatedHudRows6.rows()) {
            Member member=(Member)row.value();float top=y+48+row.position()*27,cy=top+9;
            float opacity=AnimatedHudRows.beginRow(graphics,row,x,top,184,20);
            head(graphics,minecraft,member,x+12,top,18);
            float hp = member.hp();
            FigmaHudSkin.right(graphics,member.online()?String.format(Locale.ROOT,"%.1f",hp).replace(".0",""):"—",x+171,cy,11.5F,FigmaHudSkin.SECONDARY);
            String label=FigmaHudSkin.fit(NameProtectModule.resolveLabel46(member.name()),12,85);
            float tw=FigmaHudSkin.text(graphics,label,x+39,cy,12,FigmaHudSkin.TEXT);
            String status = member.distance() + " м";
            FigmaHudSkin.text(graphics,FigmaHudSkin.fit(status,11,Math.max(0,147-43-tw)),x+43+tw,cy+.5F,11,FigmaHudSkin.MUTED);
            AnimatedHudRows.end(graphics,opacity);
        }
    }

    private static void head(GuiGraphicsExtractor graphics, Minecraft mc, GlobalsHudWidget.Member member, float f, float f2, float f3) {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        instance.render191(graphics, f, f2, f3, f3, f3 / 4.0F, WidgetDrawing.white(0.08F));
        if (member.info() != null) {
            float[] obj = GuiShapeRenderer.compute249(graphics, f, f2, f3);
            f = obj[0];
            f2 = obj[1];
            f3 = obj[2];
            int i = Math.round(instance.opacity() * 255.0F) << 24 | 16777215;
            graphics.pose().pushMatrix();
            graphics.pose().translate(f, f2);
            graphics.pose().scale(f3 / 8.0F, f3 / 8.0F);
            PlayerFaceExtractor.extractRenderState(graphics, member.info().getSkin(), 0, 0, 8, i);
            graphics.pose().popMatrix();
        } else if (member.player() != null) {
            HudDrawing.render133(graphics, mc, member.player(), f, f2, f3);
        } else {
            WidgetDrawing.drawCenteredIcon(graphics, "user", f + f3 / 2.0F, f2 + f3 / 2.0F, f3 * 0.6F, WidgetDrawing.dim());
        }
    }

    private record Member(String name, boolean online, Player player, PlayerInfo info, float hp, long distance) {}
}
