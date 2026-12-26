package ru.veylance.client.hud;
import ru.veylance.client.util.AnimatedHudRows;
import ru.veylance.client.util.DisplayedEntityHealth;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.module.misc.NameProtectModule;
import ru.veylance.client.module.visuals.NameTagsModule;
import ru.veylance.client.gui.WidgetDrawing;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import ru.veylance.client.util.RecordSupport;

public final class NearbyPlayersHudWidget implements HudWidget {
    private final AnimatedHudRows animatedHudRows4 = new AnimatedHudRows(((Function)((_p0) -> ((NearbyPlayersHudWidget.Entry)_p0).id())));
    private List entries68 = List.of();
    private Object state186;
    private float ratio985;
    private int count411;
    public static final HudFlipOption hudFlipOption1;
    public static final HudFlipOption hudFlipOption4;
    private static final EquipmentSlot[] equipmentSlotArray2;

    @Override
    public HudSettings.Widget id() {
        return HudSettings.Widget.NEAR_PLAYERS;
    }

    @Override
    public List toggles() {
        return List.of(hudFlipOption1, hudFlipOption4);
    }

    private static boolean armor() {
        return hudFlipOption4.on(HudSettings.Widget.NEAR_PLAYERS);
    }

    private static float measure25() {
        return armor() ? 44.0F : 28.0F;
    }

    private static float measure26() {
        return measure25() + 5.0F;
    }

    @Override
    public boolean isVisible(Minecraft minecraft) {
        return this.animatedHudRows4.hasActiveRows();
    }

    @Override
    public float width(Minecraft mc) {
        return 184F;
    }

    @Override
    public float height(Minecraft mc) {
        return 50F+this.ratio985*36F;
    }

    @Override
    public void tick(Minecraft minecraft) {
        if (this.state186 != minecraft.level) {
            this.state186 = minecraft.level;
            this.animatedHudRows4.clear();
            this.entries68 = List.of();
        }

        if (minecraft.level != null && minecraft.player != null) {
            boolean obj = hudFlipOption1.on(HudSettings.Widget.NEAR_PLAYERS);
            this.entries68 = minecraft.level
                .players()
                .stream()
                .filter(makePredicate17(minecraft))
                .filter(makePredicate18(obj))
                .sorted(Comparator.comparingDouble(makeToDoubleFunction3(minecraft)))
                .limit(5L)
                .map(makeFunction15(minecraft))
                .toList();
        } else {
            this.entries68 = List.of();
        }
    }

    @Override
    public void update(Minecraft minecraft, float deltaSeconds) {
        List obj = this.entries68;
        if (obj.size() < 3 && minecraft.player != null && WidgetDrawing.preview(minecraft)) {
            String[] obj2 = new String[]{"Efe_W", "Sunny_day", "trader07"};
            ArrayList list = new ArrayList(obj);

            for (int i = 0; list.size() < 3 && i < obj2.length; i++) {
                list.add(new NearbyPlayersHudWidget.Entry(new UUID(5349662L, i), obj2[i], minecraft.player, 20.0F - i * 4.5F, 3.2F + i * 11));
            }

            obj = list;
        }

        this.count411 = obj.size();
        obj = new ArrayList(obj);
        obj.sort(Comparator.comparingDouble(((ToDoubleFunction)((_p0) -> ((NearbyPlayersHudWidget.Entry)_p0).distance()))));
        this.animatedHudRows4.update(obj, deltaSeconds);
        this.ratio985 = HudDrawing.approach(this.ratio985, this.animatedHudRows4.shownRowExtent(), deltaSeconds);
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, Minecraft minecraft, float x, float y) {
        FigmaHudSkin.header(graphics,"253",x,y,184,height(minecraft),"Nearby Players","imgIconNear",null);
        for(AnimatedHudRows.Row row:(Iterable<AnimatedHudRows.Row>)(Object)this.animatedHudRows4.rows()) {
            Entry entry=(Entry)row.value();float top=y+48+row.position()*36,cy=top+6;
            float opacity=AnimatedHudRows.beginRow(graphics,row,x,top,184,30);
            HudDrawing.render133(graphics,minecraft,entry.player(),x+13,top+1,22);
            String hp=String.format(Locale.ROOT,"%.1f",entry.health()).replace(".0","");
            FigmaHudSkin.right(graphics,hp,x+171,cy+7,11.5F,FigmaHudSkin.SECONDARY);
            String distance=String.format(Locale.ROOT,"%.0fm",entry.distance());
            String name=FigmaHudSkin.fit(NameProtectModule.resolveLabel46(entry.name()),12,92-FigmaHudSkin.width(distance,10.5F));
            float tw=FigmaHudSkin.text(graphics,name,x+45,cy,12,FigmaHudSkin.TEXT);
            FigmaHudSkin.text(graphics,distance,x+49+tw,cy+.5F,10.5F,FigmaHudSkin.MUTED);
            if(armor())for(int i=0;i<equipmentSlotArray2.length;i++) {
                ItemStack stack=entry.player().getItemBySlot(equipmentSlotArray2[i]);
                if(!stack.isEmpty())HudDrawing.item(graphics,stack,x+45+i*15,top+16,10);
            }
            AnimatedHudRows.end(graphics,opacity);
        }
    }

    private static NearbyPlayersHudWidget.Entry lmb_tick_3(Minecraft mc, AbstractClientPlayer abstractClientPlayer) {
        return new NearbyPlayersHudWidget.Entry(
            abstractClientPlayer.getUUID(),
            abstractClientPlayer.getName().getString(),
            abstractClientPlayer,
            DisplayedEntityHealth.health(abstractClientPlayer) + DisplayedEntityHealth.absorption(abstractClientPlayer),
            mc.player.distanceTo(abstractClientPlayer)
        );
    }

    private static double lmb_tick_2(Minecraft mc, AbstractClientPlayer abstractClientPlayer) {
        return mc.player.distanceTo(abstractClientPlayer);
    }

    private static boolean lmb_tick_1(boolean flag, AbstractClientPlayer abstractClientPlayer) {
        return !flag || !NameTagsModule.check319(abstractClientPlayer);
    }

    private static boolean lmb_tick_0(Minecraft mc, AbstractClientPlayer abstractClientPlayer) {
        return abstractClientPlayer != mc.player && mc.player.distanceTo(abstractClientPlayer) < 96.0F;
    }

    public static Predicate<AbstractClientPlayer> makePredicate17(Minecraft mc) {
        return (_p0) -> NearbyPlayersHudWidget.readValue549(mc, (AbstractClientPlayer)_p0);
    }

    public static Predicate<AbstractClientPlayer> makePredicate18(boolean flag) {
        return (_p0) -> NearbyPlayersHudWidget.readValue550(flag, (AbstractClientPlayer)_p0);
    }

    public static ToDoubleFunction makeToDoubleFunction3(Minecraft mc) {
        return (_p0) -> NearbyPlayersHudWidget.readValue551(mc, (AbstractClientPlayer)_p0);
    }

    public static Function<AbstractClientPlayer, NearbyPlayersHudWidget.Entry> makeFunction15(Minecraft mc) {
        return (_p0) -> NearbyPlayersHudWidget.readValue552(mc, (AbstractClientPlayer)_p0);
    }

    public static boolean readValue549(Minecraft mc, AbstractClientPlayer abstractClientPlayer) {
        return lmb_tick_0(mc, abstractClientPlayer);
    }

    public static boolean readValue550(boolean flag, AbstractClientPlayer abstractClientPlayer) {
        return lmb_tick_1(flag, abstractClientPlayer);
    }

    public static double readValue551(Minecraft mc, AbstractClientPlayer abstractClientPlayer) {
        return lmb_tick_2(mc, abstractClientPlayer);
    }

    public static NearbyPlayersHudWidget.Entry readValue552(Minecraft mc, AbstractClientPlayer abstractClientPlayer) {
        return lmb_tick_3(mc, abstractClientPlayer);
    }

    static {
        HudFlipOption hudFlipOption = new HudFlipOption("ignorenaked", "Игнорировать голых", false);
        hudFlipOption1 = hudFlipOption;
        HudFlipOption hudFlipOption2 = new HudFlipOption("armor", "Броня", true);
        hudFlipOption4 = hudFlipOption2;
        EquipmentSlot[] equipmentSlotArr = new EquipmentSlot[4];
        EquipmentSlot head = EquipmentSlot.HEAD;
        equipmentSlotArr[0] = head;
        EquipmentSlot chest = EquipmentSlot.CHEST;
        equipmentSlotArr[1] = chest;
        EquipmentSlot legs = EquipmentSlot.LEGS;
        equipmentSlotArr[2] = legs;
        EquipmentSlot feet = EquipmentSlot.FEET;
        equipmentSlotArr[3] = feet;
        equipmentSlotArray2 = equipmentSlotArr;
    }

    public record Entry(UUID id, String name, Player player, float health, float distance) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this, NearbyPlayersHudWidget.Entry.class, "id;name;player;health;distance", "1:id\n1:name\n1:player\n1:health\n1:distance"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this, NearbyPlayersHudWidget.Entry.class, "id;name;player;health;distance", "1:id\n1:name\n1:player\n1:health\n1:distance"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this, obj, NearbyPlayersHudWidget.Entry.class, "id;name;player;health;distance", "1:id\n1:name\n1:player\n1:health\n1:distance"
            );
        }
    }

}
