package ru.veylance.client.hud;
import ru.veylance.client.util.AnimatedHudRows;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.module.misc.NameProtectModule;
import ru.veylance.client.api.VeylanceApiClient;
import ru.veylance.client.gui.WidgetDrawing;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import ru.veylance.client.util.RecordSupport;

public final class PartyHudWidget implements HudWidget {
    private static final float ratio990 = 188.0F;
    private static final float ratio991 = 53.0F;
    private static final float ratio992 = 59.0F;
    private final AnimatedHudRows animatedHudRows6 = new AnimatedHudRows(((Function)((_p0) -> PartyHudWidget.readValue173((PartyHudWidget.Member)_p0))));
    private List entries69 = List.of();
    private float ratio993;
    private int count418;
    private int count419;

    @Override
    public HudSettings.Widget id() {
        return HudSettings.Widget.PARTY;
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
        VeylanceApiClient.Party obj = VeylanceApiClient.party();
        if (minecraft.player != null && obj != null) {
            String string = minecraft.player.getName().getString();
            ClientPacketListener connection = minecraft.getConnection();
            ArrayList list = new ArrayList();

            for (VeylanceApiClient.Member member : obj.members()) {
                String obj2 = member.name();
                if (!obj2.equalsIgnoreCase(string)) {
                    PlayerInfo obj3 = connection == null ? null : connection.getPlayerInfo(obj2);
                    Player player2 = null;
                    if (minecraft.level != null) {
                        for (Player player3 : minecraft.level.players()) {
                            if (player3.getName().getString().equalsIgnoreCase(obj2)) {
                                player2 = player3;
                            }
                        }
                    }

                    list.add(
                        new PartyHudWidget.Member(
                            obj2, member.leader(), member.online() || obj3 != null || player2 != null, player2, obj3, member.online() ? member.pos() : null
                        )
                    );
                }
            }

            Comparator obj4 = Comparator.comparing(((Function)((_p0) -> ((PartyHudWidget.Member)_p0).name())), String.CASE_INSENSITIVE_ORDER);
            ArrayList list2 = new ArrayList();
            Stream stream2 = list.stream().filter(((Predicate)((_p0) -> ((PartyHudWidget.Member)_p0).online()))).sorted(obj4);
            Objects.requireNonNull(list2);
            stream2.forEach(makeConsumer51(list2));
            stream2 = list.stream().filter(((Predicate)((_p0) -> PartyHudWidget.readValue174((PartyHudWidget.Member)_p0)))).sorted(obj4);
            Objects.requireNonNull(list2);
            stream2.forEach(makeConsumer52(list2));
            this.entries69 = List.copyOf(list2.subList(0, Math.min(6, list2.size())));
            this.count418 = (int)list.stream().filter(((Predicate)((_p0) -> ((PartyHudWidget.Member)_p0).online()))).count();
            this.count419 = list.size();
        } else {
            this.entries69 = List.of();
            this.count418 = this.count419 = 0;
        }
        if (this.entries69.isEmpty() && WidgetDrawing.preview(minecraft) && minecraft.player != null) {
            this.entries69 = List.of(
                new Member(minecraft.player.getName().getString(), true, true, minecraft.player, null, null),
                new Member("Preview", false, true, null, null, new double[]{0,0,0,13.5,20,0}),
                new Member("Teammate", false, false, null, null, null)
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
        FigmaHudSkin.header(graphics,"332",x,y,184,height(minecraft),"Party","imgIconUsers",null);
        for(AnimatedHudRows.Row row:(Iterable<AnimatedHudRows.Row>)(Object)this.animatedHudRows6.rows()) {
            Member member=(Member)row.value();float top=y+48+row.position()*27,cy=top+9;
            float opacity=AnimatedHudRows.beginRow(graphics,row,x,top,184,20);
            head(graphics,minecraft,member,x+12,top,18);
            float hp=member.sent()!=null&&member.sent()[3]>=0?(float)(member.sent()[3]+member.sent()[5]):member.player()!=null?member.player().getHealth()+member.player().getAbsorptionAmount():0;
            FigmaHudSkin.right(graphics,member.online()?String.format(Locale.ROOT,"%.1f",hp).replace(".0",""):"—",x+171,cy,11.5F,FigmaHudSkin.SECONDARY);
            String label=FigmaHudSkin.fit(NameProtectModule.resolveLabel46(member.name()),12,85);
            float tw=FigmaHudSkin.text(graphics,label,x+39,cy,12,FigmaHudSkin.TEXT);
            String status=member.leader()?"Leader":!member.online()?"Offline":member.player()!=null&&minecraft.player!=null?String.format(Locale.ROOT,"%.0fm",minecraft.player.distanceTo(member.player())):"";
            FigmaHudSkin.text(graphics,FigmaHudSkin.fit(status,11,Math.max(0,147-43-tw)),x+43+tw,cy+.5F,11,FigmaHudSkin.MUTED);
            AnimatedHudRows.end(graphics,opacity);
        }
    }

    public static void head(GuiGraphicsExtractor graphics, Minecraft mc, PartyHudWidget.Member member, float f, float f2, float f3) {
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

    private static int totems(PartyHudWidget.Member member) {
        if (member.sent() != null && member.sent().length > 6 && member.sent()[6] >= 0.0) {
            return (int)member.sent()[6];
        }

        if (member.player() == null) {
            return 0;
        }

        int obj = 0;

        for (InteractionHand interactionHand : InteractionHand.values()) {
            if (member.player().getItemInHand(interactionHand).is(Items.TOTEM_OF_UNDYING)) {
                obj++;
            }
        }

        return obj;
    }

    private static boolean lmb_tick_0(PartyHudWidget.Member member) {
        return !member.online();
    }

    private static String lmb_new_0(PartyHudWidget.Member member) {
        return member.name().toLowerCase(Locale.ROOT);
    }

    public static Consumer<PartyHudWidget.Member> makeConsumer51(List list) {
        return (_p0) -> { list.add((PartyHudWidget.Member)_p0); };
    }

    public static Consumer<PartyHudWidget.Member> makeConsumer52(List list) {
        return (_p0) -> { list.add((PartyHudWidget.Member)_p0); };
    }

    public static String readValue173(PartyHudWidget.Member member) {
        return lmb_new_0(member);
    }

    public static boolean readValue174(PartyHudWidget.Member member) {
        return lmb_tick_0(member);
    }

    public record Member(String name, boolean leader, boolean online, Player player, PlayerInfo info, double[] sent) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this, PartyHudWidget.Member.class, "name;leader;online;player;info;sent", "1:name\n1:leader\n1:online\n1:player\n1:info\n1:sent"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this, PartyHudWidget.Member.class, "name;leader;online;player;info;sent", "1:name\n1:leader\n1:online\n1:player\n1:info\n1:sent"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this, obj, PartyHudWidget.Member.class, "name;leader;online;player;info;sent", "1:name\n1:leader\n1:online\n1:player\n1:info\n1:sent"
            );
        }
    }

}
