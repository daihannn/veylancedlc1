package ru.veylance.client.hud;
import ru.veylance.client.util.AnimatedHudRows;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.gui.WidgetDrawing;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class CooldownsHudWidget implements HudWidget {
    private float ratio907;
    private final Map table58 = new HashMap();
    private final AnimatedHudRows animatedHudRows = new AnimatedHudRows(((Function)((_p0) -> CooldownsHudWidget.readValue231((CooldownsHudWidget.Entry)_p0))));
    private static final Field field3;
    private static final Field field4;
    private static final Method method1;
    private static final Method method5;

    @Override
    public boolean isVisible(Minecraft minecraft) {
        return this.animatedHudRows.hasActiveRows();
    }

    @Override
    public HudSettings.Widget id() {
        return HudSettings.Widget.COOLDOWNS;
    }

    @Override
    public float width(Minecraft mc) {
        return 184F;
    }

    @Override
    public float height(Minecraft mc) {
        return FigmaHudSkin.listHeight(this.ratio907,24)+4;
    }

    @Override
    public void update(Minecraft minecraft, float deltaSeconds) {
        ArrayList obj = new ArrayList(4);
        if (minecraft.player != null) {
            for (ItemStack stack : (Iterable<ItemStack>)(Object)(resolveList16(minecraft))) {
                ItemCooldowns cooldowns = minecraft.player.getCooldowns();
                if (cooldowns.isOnCooldown(stack)) {
                    obj.add(new CooldownsHudWidget.Entry(stack, remainingTicks(cooldowns, stack), compute126(cooldowns, stack)));
                }
            }
        }

        if (obj.size() < 2 && WidgetDrawing.preview(minecraft)) {
            Item[] obj4 = new Item[]{Items.ENDER_PEARL, Items.GOLDEN_APPLE, Items.CHORUS_FRUIT, Items.WIND_CHARGE};
            float f2 = WidgetDrawing.animationSeconds();
            int i2 = WidgetDrawing.cycleIndex();

            for (int i = 0; i < obj4.length && obj.size() < 2; i++) {
                Item obj2 = obj4[(i2 + i) % obj4.length];
                if (!obj.stream().anyMatch(makePredicate2(obj2))) {
                    float obj3 = 3.0F + i * 1.7F;
                    float f = obj3 - f2 % obj3;
                    obj.add(new CooldownsHudWidget.Entry(new ItemStack(obj2), Math.round(f * 20.0F), f / obj3));
                    this.table58.put(obj2.toString(), f / obj3);
                }
            }
        }

        obj.sort(Comparator.comparing(((Function)((_p0) -> CooldownsHudWidget.readValue233((CooldownsHudWidget.Entry)_p0))), String.CASE_INSENSITIVE_ORDER));
        this.animatedHudRows.update(obj, deltaSeconds);
        this.ratio907 = HudDrawing.approach(this.ratio907, this.animatedHudRows.shownRowExtent(), deltaSeconds);
        if (minecraft.player != null) {
            ItemCooldowns cooldowns2 = minecraft.player.getCooldowns();

            for (ItemStack stack2 : (Iterable<ItemStack>)(Object)(resolveList16(minecraft))) {
                String obj5 = stack2.getItem().toString();
                float f3 = cooldowns2.isOnCooldown(stack2) ? compute126(cooldowns2, stack2) : 0.0F;
                float f4 = HudDrawing.approach((Float)this.table58.getOrDefault(obj5, f3), f3, deltaSeconds, 8.0F);
                if (!cooldowns2.isOnCooldown(stack2) && f4 <= 0.01F) {
                    this.table58.remove(obj5);
                } else {
                    this.table58.put(obj5, f4);
                }
            }
        }
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, Minecraft minecraft, float x, float y) {
        FigmaHudSkin.header(graphics,"214",x,y,184,height(minecraft),"Cooldowns","imgIconPulse",null);
        for(AnimatedHudRows.Row row:(Iterable<AnimatedHudRows.Row>)(Object)this.animatedHudRows.rows()) {
            Entry entry=(Entry)row.value();float top=y+46+row.position()*24,cy=top+8;
            float opacity=AnimatedHudRows.beginRow(graphics,row,x,top,184,16);
            HudDrawing.item(graphics,entry.stack(),x+14,cy-5,10);
            String timer=String.format(Locale.ROOT,"%.1f",entry.ticks()/20F);
            FigmaHudSkin.right(graphics,timer,x+156,cy,11.5F,FigmaHudSkin.SECONDARY);
            FigmaHudSkin.ring(graphics,x+166,cy,(Float)this.table58.getOrDefault(entry.stack().getItem().toString(),1F),FigmaHudSkin.ACCENT);
            FigmaHudSkin.text(graphics,FigmaHudSkin.fit(entry.stack().getHoverName().getString(),12,112-FigmaHudSkin.width(timer,11.5F)),x+35,cy,12,FigmaHudSkin.TEXT);
            AnimatedHudRows.end(graphics,opacity);
        }
    }

    private static int count(Minecraft mc) {
        if (mc.player == null) {
            return 0;
        }

        int obj = 0;

        for (ItemStack stack : (Iterable<ItemStack>)(Object)(resolveList16(mc))) {
            if (mc.player.getCooldowns().isOnCooldown(stack)) {
                obj++;
            }
        }

        return obj;
    }

    private static List resolveList16(Minecraft mc) {
        ArrayList obj = new ArrayList();
        if (mc.player == null) {
            return obj;
        }

        try {
            Map obj2 = (Map)field3.get(mc.player.getCooldowns());
            ArrayList list = new ArrayList(obj2.keySet());
            list.sort(Comparator.comparing(((Function)((_p0) -> ((Identifier)_p0).toString()))));

            for (Identifier id : (Iterable<Identifier>)(Object)(list)) {
                Item ITEMValue = BuiltInRegistries.ITEM.getValue(id);
                if (ITEMValue != null && ITEMValue != Items.AIR) {
                    obj.add(new ItemStack(ITEMValue));
                }
            }
        } catch (Throwable failure) {
            if (!(failure instanceof ReflectiveOperationException list)) {
                throw Exceptions.rethrow(failure);
            }
        }

        return obj;

    }

    public static int remainingTicks(ItemCooldowns itemCooldowns, ItemStack stack) {
        try {
            Object obj = ((Map)field3.get(itemCooldowns)).get(itemCooldowns.getCooldownGroup(stack));
            if (obj == null) {
                return 0;
            }

            int obj2 = (Integer)method5.invoke(obj);
            return Math.max(0, obj2 - field4.getInt(itemCooldowns));
        } catch (Throwable failure) {
            if (failure instanceof ReflectiveOperationException reflectiveOperationException) {
                return 0;
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    private static float compute126(ItemCooldowns itemCooldowns, ItemStack stack) {
        try {
            Object obj = ((Map)field3.get(itemCooldowns)).get(itemCooldowns.getCooldownGroup(stack));
            if (obj == null) {
                return 0.0F;
            }

            int obj2 = (Integer)method1.invoke(obj);
            int i = (Integer)method5.invoke(obj);
            int i2 = Math.max(1, i - obj2);
            return Math.max(0.0F, Math.min(1.0F, (float)(i - field4.getInt(itemCooldowns)) / i2));
        } catch (Throwable failure) {
            if (failure instanceof ReflectiveOperationException reflectiveOperationException) {
                return Math.max(0.0F, Math.min(1.0F, itemCooldowns.getCooldownPercent(stack, 0.0F)));
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    private static String lmb_animate_1(CooldownsHudWidget.Entry entry) {
        return entry.stack().getHoverName().getString();
    }

    private static boolean lmb_animate_0(Item item, CooldownsHudWidget.Entry entry) {
        return entry.stack().is(item);
    }

    private static String lmb_new_0(CooldownsHudWidget.Entry entry) {
        return entry.stack().getItem().toString();
    }

    public static Predicate<CooldownsHudWidget.Entry> makePredicate2(Item item) {
        return (_p0) -> CooldownsHudWidget.readValue232(item, (CooldownsHudWidget.Entry)_p0);
    }

    public static String readValue231(CooldownsHudWidget.Entry entry) {
        return lmb_new_0(entry);
    }

    public static boolean readValue232(Item item, CooldownsHudWidget.Entry entry) {
        return lmb_animate_0(item, entry);
    }

    public static String readValue233(CooldownsHudWidget.Entry entry) {
        return lmb_animate_1(entry);
    }

    static {
        try {
            Field declaredField = ItemCooldowns.class.getDeclaredField("cooldowns");
            field3 = declaredField;
            Field declaredField2 = ItemCooldowns.class.getDeclaredField("tickCount");
            field4 = declaredField2;
            Class clazz = Class.forName("net.minecraft.world.item.ItemCooldowns$CooldownInstance");
            Class[] clazzArr = new Class[0];
            Method method = clazz.getMethod("startTime", clazzArr);
            method1 = method;
            Class[] clazzArr2 = new Class[0];
            Method method2 = clazz.getMethod("endTime", clazzArr2);
            method5 = method2;
            field3.setAccessible(true);
            field4.setAccessible(true);
            method1.setAccessible(true);
            method5.setAccessible(true);
        } catch (Throwable failure) {
            if (failure instanceof ReflectiveOperationException reflectiveOperationException) {
                throw Exceptions.rethrow(new ExceptionInInitializerError(reflectiveOperationException));
            } else {
                throw Exceptions.rethrow(failure);
            }
        }


    }

    public record Entry(ItemStack stack, int ticks, float fraction) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, CooldownsHudWidget.Entry.class, "stack;ticks;fraction", "1:stack\n1:ticks\n1:fraction");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, CooldownsHudWidget.Entry.class, "stack;ticks;fraction", "1:stack\n1:ticks\n1:fraction");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, CooldownsHudWidget.Entry.class, "stack;ticks;fraction", "1:stack\n1:ticks\n1:fraction");
        }
    }

}
