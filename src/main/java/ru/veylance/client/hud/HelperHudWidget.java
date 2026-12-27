package ru.veylance.client.hud;
import ru.veylance.client.module.player.ClickActionModule;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.gui.KeybindNames;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.player.ServerHelperModule;
import ru.veylance.client.gui.WidgetDrawing;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ru.veylance.client.util.RecordSupport;

public final class HelperHudWidget implements HudWidget {
    private static final float ratio908 = 30.0F;
    private static final float ratio909 = 3.0F;
    private static final float ratio910 = 33.0F;
    private static final long stamp125 = 200000000L;
    private static final String label295 = "Нет биндов";
    private static final String label296 = "|";
    private static String label298;
    private static String label299;
    private static long stamp126;
    private static float ratio911;
    private static float ratio912;
    private static float ratio913;
    private static float ratio914;

    @Override
    public HudSettings.Widget id() {
        return HudSettings.Widget.HELPER;
    }

    @Override
    public boolean isVisible(Minecraft minecraft) {
        return !resolveList17().isEmpty();
    }

    @Override
    public float width(Minecraft mc) {
        return layout(mc,resolveList17()).width();
    }

    @Override
    public float height(Minecraft mc) {
        return 55F;
    }

    private static List resolveList17() {
        ArrayList obj = new ArrayList();
        if (ModuleRegistry.INSTANCE.getByClass(ServerHelperModule.class) instanceof ServerHelperModule serverHelperModule && Minecraft.getInstance().player != null) {
            for (ServerHelperModule.Entry entry : (Iterable<ServerHelperModule.Entry>)(Object)(serverHelperModule.entries())) {
                if (entry.bind().getKeyCode() >= 0 && entry.item().builtInRegistryHolder().areComponentsBound()) {
                    obj.add(new HelperHudWidget.Card("h:" + normalizeText4(entry.name()), entry.icon(), entry.bind().getKeyCode(), serverHelperModule.isEnabled()));
                }
            }
        }

        if (ModuleRegistry.INSTANCE.getByClass(ClickActionModule.class) instanceof ClickActionModule clickActionModule && clickActionModule.isEnabled()) {
            if (clickActionModule.resolveBooleanSetting24().getValue()) {
                obj.add(new HelperHudWidget.Card("pearl", new ItemStack(Items.ENDER_PEARL), clickActionModule.resolveKeyBindSetting4().getKeyCode(), true));
            }

            if (clickActionModule.resolveBooleanSetting25().getValue()) {
                obj.add(new HelperHudWidget.Card("wind", new ItemStack(Items.WIND_CHARGE), clickActionModule.resolveKeyBindSetting5().getKeyCode(), true));
            }

            return obj;
        } else {
            return obj;
        }
    }

    private static String normalizeText4(String str) {
        return str.replace(',', ' ').replace('|', ' ').strip();
    }

    private static List order() {
        return HudSettings.INSTANCE.style(HudSettings.Widget.HELPER).order;
    }

    private static int computeIndex78(int i) {
        int columns = HudSettings.INSTANCE.style(HudSettings.Widget.HELPER).columns;
        return columns <= 0 ? Math.max(1, i) : Math.max(1, Math.min(columns, i));
    }

    private static List resolveList18(List list) {
        HashMap obj = new HashMap();

        for (HelperHudWidget.Card card : (Iterable<HelperHudWidget.Card>)(Object)(list)) {
            obj.put(card.id(), card);
        }

        ArrayList obj3 = new ArrayList();

        for (String str : (Iterable<String>)(Object)(order())) {
            HelperHudWidget.Card obj2 = (HelperHudWidget.Card)obj.get(str);
            if (obj2 != null && !obj3.contains(obj2)) {
                obj3.add(obj2);
            }
        }

        for (HelperHudWidget.Card card2 : (Iterable<HelperHudWidget.Card>)(Object)(list)) {
            if (!obj3.contains(card2)) {
                obj3.add(card2);
            }
        }

        return obj3;
    }

    private static List resolveList19(List list, int i) {
        ArrayList obj = new ArrayList();
        int i2 = 0;

        while (i2 < list.size()) {
            obj.add(new ArrayList(list.subList(i2, Math.min(list.size(), i2 + i))));
            i2 += i;
        }

        return obj;
    }

    private static float compute128(Minecraft mc, List list) {
        float obj = 0.0F;

        for (HelperHudWidget.Card card : (Iterable<HelperHudWidget.Card>)(Object)(list)) {
            obj += measure24(mc, card) + 3.0F;
        }

        return list.isEmpty() ? 60.0F : obj / list.size();
    }

    public static int computeIndex79(Minecraft mc, float f) {
        List obj = resolveList17();
        if (obj.isEmpty()) {
            return 0;
        }

        int obj2 = Math.max(1, Math.min(obj.size(), Math.round((f + 3.0F) / 33.0F)));
        int i = (int)Math.ceil((float)obj.size() / obj2);
        return i >= obj.size() ? 0 : i;
    }

    private static float measure24(Minecraft mc, HelperHudWidget.Card card) {
        return Math.max(35.2F,FigmaHudSkin.width(formatText10(mc,card),10)+18);
    }

    private static String formatText10(Minecraft mc, HelperHudWidget.Card card) {
        if (mc.player != null) {
            ItemCooldowns cooldowns = mc.player.getCooldowns();
            if (cooldowns.isOnCooldown(card.icon())) {
                return String.format(Locale.ROOT, "%.1f", CooldownsHudWidget.remainingTicks(cooldowns, card.icon()) / 20.0F);
            }
        }

        return card.bind() < 0 ? "—" : KeybindNames.bind(card.bind());
    }

    private static int target(Minecraft mc, List list, int i, float f, float f2) {
        int obj = Math.max(0, Math.min(list.size() - 1, (int)Math.floor(f2 / 33.0F)));
        int i2 = obj * i;
        int i3 = 0;

        for (List list2 : (Iterable<List>)(Object)(list)) {
            i3 += list2.size();
        }

        if (list.isEmpty()) {
            return 0;
        }

        float obj3 = 0.0F;

        for (HelperHudWidget.Card card : (Iterable<HelperHudWidget.Card>)(Object)((List)list.get(obj))) {
            float obj2 = measure24(mc, card);
            if (obj3 + obj2 / 2.0F < f) {
                i2++;
            }

            obj3 += obj2 + 3.0F;
        }

        if (f2 >= list.size() * 33.0F) {
            i2 = i3;
        }

        return Math.max(0, Math.min(i3, i2));
    }

    private static HelperHudWidget.Layout layout(Minecraft mc, List list) {
        List ordered=resolveList18(list);ArrayList<Slot> slots=new ArrayList<>();float cursor=8;
        for(Object value:ordered) { Card card=(Card)value;float width=measure24(mc,card);slots.add(new Slot(card,cursor,0,width));cursor+=width; }
        return new Layout(slots,Math.max(44,cursor+8),55,null);
    }

    public static void reset22(float f, float f2) {
        label298 = null;
        Minecraft minecraft = Minecraft.getInstance();
        List list = resolveList17();
        if (!list.isEmpty() && label299 == null) {
            for (HelperHudWidget.Slot slot : layout(minecraft, list).slots()) {
                if (f >= slot.x() && f <= slot.x() + slot.w() && f2 >= slot.y() && f2 <= slot.y() + 30.0F) {
                    label298 = slot.card().id();
                    stamp126 = System.nanoTime();
                    ratio911 = f;
                    ratio912 = f2;
                    ratio913 = f - slot.x();
                    ratio914 = f2 - slot.y();
                    return;
                }
            }
        }
    }

    public static void release() {
        label298 = null;
        if (label299 != null) {
            HelperHudWidget.Layout obj = layout(Minecraft.getInstance(), resolveList17());
            String str = label299;
            label299 = null;
            if (obj.gap() != null) {
                ArrayList obj2 = new ArrayList<>(obj.slots());
                obj2.add(obj.gap());
                obj2.sort(((Comparator)((_p0, _p1) -> HelperHudWidget.readValue869((HelperHudWidget.Slot)_p0, (HelperHudWidget.Slot)_p1))));
                ArrayList list = new ArrayList();

                for (HelperHudWidget.Slot slot : (Iterable<HelperHudWidget.Slot>)(Object)(obj2)) {
                    list.add(slot.card().id());
                }

                for (String str2 : (Iterable<String>)(Object)(order())) {
                    if (!"|".equals(str2) && !list.contains(str2) && !str2.equals(str)) {
                        list.add(str2);
                    }
                }

                List obj3 = order();
                obj3.clear();
                obj3.addAll(list);
                HudSettings.INSTANCE.save();
            }
        }
    }

    private static void update24(Minecraft mc) {
        if (!(mc.gui.screen() instanceof ChatScreen)) {
            label298 = null;
            label299 = null;
        } else if (label298 != null) {
            float[] obj = HudRenderer.INSTANCE.mouseLocal(HudSettings.Widget.HELPER);
            float f = obj[0] - ratio911;
            float f2 = obj[1] - ratio912;
            if (f * f + f2 * f2 > 16.0F) {
                label298 = null;
            } else if (System.nanoTime() - stamp126 >= 200000000L) {
                label299 = label298;
                label298 = null;
                HudRenderer.INSTANCE.cancelDrag();
            }
        }
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, Minecraft minecraft, float x, float y) {
        update24(minecraft);Layout layout=layout(minecraft,resolveList17());
        if(layout.slots().isEmpty()&&!WidgetDrawing.preview(minecraft))return;
        FigmaHudSkin.panel(graphics,"701",x,y,layout.width(),55);
        for(Slot slot:layout.slots()) {
            Card card=slot.card();float cx=x+slot.x()+slot.w()/2;
            int itemCount = minecraft.player == null ? 0 : minecraft.player.getInventory().countItem(card.icon().getItem());
            boolean missing = itemCount <= 0 || !card.active();
            if (missing) {
                graphics.fill(Math.round(cx - 10), Math.round(y + 7), Math.round(cx + 10), Math.round(y + 28), 0x553F1018);
            }
            HudDrawing.item(graphics,card.icon(),cx-8,y+9,16);
            String countLabel = Integer.toString(Math.max(0, itemCount));
            FigmaHudSkin.text(graphics, countLabel, cx + 7.0F,
                y + 25.0F, 8.0F, missing ? FigmaHudSkin.NEGATIVE : FigmaHudSkin.TEXT);
            String value=formatText10(minecraft,card);
            boolean cooldown=minecraft.player!=null&&minecraft.player.getCooldowns().isOnCooldown(card.icon());
            if(cooldown)FigmaHudSkin.text(graphics,value+"s",cx-FigmaHudSkin.width(value+"s",11)/2,y+39,11,FigmaHudSkin.ACCENT);
            else {float keyWidth=Math.max(15,FigmaHudSkin.width(value,10)+6);FigmaHudSkin.key(graphics,value,cx+keyWidth/2,y+39);}
        }
    }

    private static void render151(GuiGraphicsExtractor graphics, Minecraft mc, HelperHudWidget.Card card, float f, float f2) {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        int i = 0;
        boolean flag = false;
        if (mc.player != null) {
            i = mc.player.getInventory().countItem(card.icon().getItem());
            flag = mc.player.getCooldowns().isOnCooldown(card.icon());
        }

        String obj = formatText10(mc, card);
        float f3 = Math.max(22.0F, WidgetDrawing.width(WidgetDrawing.face24, obj, 11.0F) + 10.0F);
        float f4 = 30.0F + f3 + 4.0F;
        float f5 = f2 + 15.0F;
        float f6 = instance.opacity();
        WidgetDrawing.drawPanelVariant(graphics, f, f2, f4, 30.0F, 8.0F, false);
        if (i == 0 || !card.active()) {
            instance.draw41(f6 * 0.45F);
        }

        HudDrawing.item(graphics, card.icon(), f + 7.0F, f5 - 8.0F, 16.0F);
        if (i > 1 && !flag) {
            WidgetDrawing.drawRightAlignedText(graphics, WidgetDrawing.face25, Integer.toString(i), f + 25.0F, f5 + 6.0F, 7.5F, WidgetDrawing.textArgb());
        }

        if (flag) {
            instance.render191(graphics, f + 30.0F, f5 - 11.0F, f3, 22.0F, 5.0F, WidgetDrawing.accent(0.18F));
        }

        float obj2 = WidgetDrawing.width(WidgetDrawing.face24, obj, 11.0F);
        WidgetDrawing.text(
            graphics, WidgetDrawing.face24, obj, f + 30.0F + (f3 - obj2) / 2.0F, f5, 11.0F, flag ? WidgetDrawing.accent() : WidgetDrawing.textArgb()
        );
        instance.draw41(f6);
    }

    private static int lmb_release_0(HelperHudWidget.Slot slot, HelperHudWidget.Slot slot2) {
        return slot.y() != slot2.y() ? Float.compare(slot.y(), slot2.y()) : Float.compare(slot.x(), slot2.x());
    }

    public static int readValue869(HelperHudWidget.Slot slot, HelperHudWidget.Slot slot2) {
        return lmb_release_0(slot, slot2);
    }

    public record Card(String id, ItemStack icon, int bind, boolean active) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, HelperHudWidget.Card.class, "id;icon;bind;active", "1:id\n1:icon\n1:bind\n1:active");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, HelperHudWidget.Card.class, "id;icon;bind;active", "1:id\n1:icon\n1:bind\n1:active");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, HelperHudWidget.Card.class, "id;icon;bind;active", "1:id\n1:icon\n1:bind\n1:active");
        }
    }

    public record Layout(List<HelperHudWidget.Slot> slots, float width, float height, HelperHudWidget.Slot gap) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, HelperHudWidget.Layout.class, "slots;width;height;gap", "1:slots\n1:width\n1:height\n1:gap");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, HelperHudWidget.Layout.class, "slots;width;height;gap", "1:slots\n1:width\n1:height\n1:gap");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, HelperHudWidget.Layout.class, "slots;width;height;gap", "1:slots\n1:width\n1:height\n1:gap");
        }
    }

    public record Slot(HelperHudWidget.Card card, float x, float y, float w) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, HelperHudWidget.Slot.class, "card;x;y;w", "1:card\n1:x\n1:y\n1:w");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, HelperHudWidget.Slot.class, "card;x;y;w", "1:card\n1:x\n1:y\n1:w");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, HelperHudWidget.Slot.class, "card;x;y;w", "1:card\n1:x\n1:y\n1:w");
        }
    }
}
