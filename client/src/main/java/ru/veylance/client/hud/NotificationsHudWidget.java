package ru.veylance.client.hud;
import ru.veylance.client.util.AnimatedHudRows;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.module.misc.NameProtectModule;
import ru.veylance.client.gui.WidgetDrawing;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.world.item.ItemStack;
import ru.veylance.client.util.RecordSupport;

public final class NotificationsHudWidget implements HudWidget {
    public static final int count412 = -9508952;
    public static final int count413 = -39296;
    public static final int count414 = -9586689;
    public static final int count415 = -11413;
    public static final int count416 = -3697942;
    private static final long stamp128 = 4500000000L;
    private static final long stamp129 = 250000000L;
    private static final float ratio986 = 255.0F;
    private static final float ratio987 = 32.0F;
    private static final float ratio988 = 42.0F;
    private static final float ratio989 = 620.0F;
    private static final GuiShapeRenderer guiShapeRenderer27;
    private static final ArrayDeque arrayDeque6;
    private static long stamp130;
    private final AnimatedHudRows animatedHudRows5 = new AnimatedHudRows(((Function)((_p0) -> new Long(((NotificationsHudWidget.Notice)_p0).id()))));
    public static final HudFlipOption hudFlipOption5;
    public static final HudFlipOption hudFlipOption6;
    public static final HudFlipOption hudFlipOption7;
    private int count417 = -1;
    private static final Set tracked15;

    public static void push(NotificationsHudWidget.Notice notice) {
        process139();

        while (arrayDeque6.size() >= 6) {
            arrayDeque6.removeFirst();
        }

        arrayDeque6.addLast(notice);
    }

    private static NotificationsHudWidget.Notice resolveNotice(
        NotificationsHudWidget.Kind kind, String str, String str2, String str3, int i, String str4, String str5, ItemStack stack, ItemStack stack2
    ) {
        long obj = System.nanoTime();
        return new NotificationsHudWidget.Notice(
            ++stamp130, kind, str, str2 == null ? "" : str2, str3 == null ? "" : str3, i, str4 == null ? "" : str4, str5, stack, stack2, obj, obj + 4500000000L
        );
    }

    public static void push(String str, String str2) {
        if (str != null && !str.isBlank()) {
            String obj = str;
            String str3 = "";
            int i = str.indexOf(" — ");
            if (i > 0) {
                obj = str.substring(0, i);
                str3 = str.substring(i + 3);
            }

            String obj2 = str2 != null && !str2.startsWith("hud-") ? str2 : "spark";
            push(resolveNotice(NotificationsHudWidget.Kind.ICON, obj, str3, "", -9586689, "", obj2, null, null));
        }
    }

    public static void module(String str, boolean flag) {
        if (hudFlipOption7.on(HudSettings.Widget.NOTIFICATIONS)) {
            push(
                resolveNotice(
                    flag ? NotificationsHudWidget.Kind.ON : NotificationsHudWidget.Kind.OFF,
                    str,
                    "Модуль ",
                    flag ? "включён" : "выключен",
                    flag ? -9508952 : -39296,
                    flag ? "ON" : "OFF",
                    null,
                    null,
                    null
                )
            );
        }
    }

    public static void process141(String str, ItemStack stack, ItemStack stack2, String str2, String str3) {
        if (hudFlipOption5.on(HudSettings.Widget.NOTIFICATIONS)) {
            String obj = (stack.isEmpty() ? "Пусто" : stack.getHoverName().getString()) + " → " + (stack2.isEmpty() ? "Пусто" : stack2.getHoverName().getString());
            push(resolveNotice(NotificationsHudWidget.Kind.SWAP, str, obj, "", -9586689, str2 + "|" + str3, null, stack.copy(), stack2.copy()));
        }
    }

    public static void item(String str, String str2, String str3, int i, ItemStack stack, String str4) {
        push(resolveNotice(NotificationsHudWidget.Kind.ITEM, str, str2, str3, i, str4, null, stack.copy(), null));
    }

    public static void process140(String str, String str2, String str3, int i, String str4) {
        push(resolveNotice(NotificationsHudWidget.Kind.PERSON, str, str2, str3, i, "", str4, null, null));
    }

    public static void icon(String str, String str2, String str3, int i, String str4) {
        if (!"music".equals(str4) || hudFlipOption6.on(HudSettings.Widget.NOTIFICATIONS)) {
            push(resolveNotice(NotificationsHudWidget.Kind.ICON, str, str2, str3, i, "", str4, null, null));
        }
    }

    @Override
    public HudSettings.Widget id() {
        return HudSettings.Widget.NOTIFICATIONS;
    }

    @Override
    public List toggles() {
        return List.of(hudFlipOption5, hudFlipOption6, hudFlipOption7);
    }

    @Override
    public boolean isVisible(Minecraft minecraft) {
        return this.animatedHudRows5.hasRows();
    }

    @Override
    public void tick(Minecraft minecraft) {
        process139();
        if (!WidgetDrawing.preview(minecraft) && !tracked15.isEmpty()) {
            arrayDeque6.removeIf(((Predicate)((_p0) -> NotificationsHudWidget.readINSTANCE((NotificationsHudWidget.Notice)_p0))));
            tracked15.clear();
        }

        if (WidgetDrawing.preview(minecraft) && arrayDeque6.isEmpty()) {
            int obj = WidgetDrawing.cycleIndex();
            if (obj != this.count417) {
                this.count417 = obj;
                String[] strings = new String[]{"KillAura", "Velocity", "AutoTotem"};
                module(strings[obj % strings.length], obj % 2 == 0);
                if (!arrayDeque6.isEmpty()) {
                    tracked15.add(((NotificationsHudWidget.Notice)arrayDeque6.peekLast()).id());
                }
            }
        }
    }

    @Override
    public void update(Minecraft minecraft, float deltaSeconds) {
        ArrayList obj = new ArrayList(arrayDeque6);
        Collections.reverse(obj);
        this.animatedHudRows5.update(obj, deltaSeconds);
    }

    @Override
    public float width(Minecraft mc) {
        return 255.0F;
    }

    @Override
    public float height(Minecraft mc) {
        return this.animatedHudRows5.hasRows() ? Math.max(36.0F, this.animatedHudRows5.shownRowExtent() * 42.0F - 6.0F) : 36.0F;
    }

    private float[] compute133(Minecraft mc, float f) {
        float obj = HudRenderer.viewWidth(mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
        float f2 = 1.0F * HudRenderer.INSTANCE.scaleOf(this.id());
        return new float[]{f - f / f2, f + (obj - f) / f2};
    }

    private static float left(float f, float f2, float[] floats) {
        float obj = f + (255.0F - f2) / 2.0F;
        return Math.max(floats[0] + 2.0F, Math.min(obj, floats[1] - 2.0F - f2));
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, Minecraft minecraft, float x, float y) {
        long obj = System.nanoTime();
        float[] floats = this.compute133(minecraft, x);
        if (!this.animatedHudRows5.hasRows()) {
            if (minecraft.gui.screen() instanceof HudEditorScreen || minecraft.gui.screen() instanceof ChatScreen) {
                float obj4 = guiShapeRenderer27.opacity();
                guiShapeRenderer27.draw41(obj4 * 0.65F);
                render156(graphics, resolveNotice(NotificationsHudWidget.Kind.ON, "Notifications", "", "", -9508952, "", null, null, null), x, y, floats);
                guiShapeRenderer27.draw41(obj4);
            }
        } else {
            float obj2 = HudRenderer.viewHeight(minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight());
            float f = 1.0F * HudRenderer.INSTANCE.scaleOf(this.id());
            float f2 = (obj2 - y) / f - 4.0F;
            boolean flag = this.animatedHudRows5.shownRowExtent() * 42.0F - 6.0F > f2 && y > obj2 / 2.0F;

            for (AnimatedHudRows.Row row : (Iterable<AnimatedHudRows.Row>)(Object)(this.animatedHudRows5.rows())) {
                NotificationsHudWidget.Notice obj3 = (NotificationsHudWidget.Notice)row.value();
                float f3 = flag ? y - row.position() * 42.0F : y + row.position() * 42.0F;
                float f4 = Math.min(1.0F, (float)(obj - obj3.createdAt()) / 2.5E8F);
                float f5 = 1.0F - (1.0F - f4) * (1.0F - f4) * (1.0F - f4);
                float f6 = row.shown();
                float f7 = f6 * f6 * (3.0F - 2.0F * f6);
                float f8 = Math.min(f5, f7);
                float f9 = measure27(obj3);
                float f10 = left(x, f9, floats) + f9 / 2.0F;
                float f11 = 0.9F + 0.1F * f8;
                float f12 = guiShapeRenderer27.opacity();
                guiShapeRenderer27.draw41(f12 * f8);
                graphics.pose().pushMatrix();
                graphics.pose().translate(f10, f3 + 18.0F + (1.0F - f8) * -6.0F);
                graphics.pose().scale(f11, f11);
                graphics.pose().translate(-f10, -f3 - 18.0F);
                render156(graphics, obj3, x, f3, floats);
                graphics.pose().popMatrix();
                guiShapeRenderer27.draw41(f12);
            }
        }
    }

    private static String title(NotificationsHudWidget.Notice notice) {
        return NameProtectModule.resolveLabel46(notice.title()).strip();
    }

    private static String normalizeText5(NotificationsHudWidget.Notice notice) {
        return switch (notice.kind()) {
            case ON -> "Модуль включён";
            case OFF -> "Модуль выключен";
            default -> (NameProtectModule.resolveLabel46(notice.sub()).strip() + " " + NameProtectModule.resolveLabel46(notice.highlight()).strip()).strip();
        };
    }

    private static float measure27(NotificationsHudWidget.Notice notice) {
        String label=title(notice),state=normalizeText5(notice);
        return Math.min(620F,53+FigmaHudSkin.width(label,12)+(state.isEmpty()?0:4+FigmaHudSkin.width(state,12))+(notice.badge().isBlank()?0:25)+34);
    }

    private static int blendColor17(NotificationsHudWidget.Notice notice) {
        if (notice.kind() == NotificationsHudWidget.Kind.ON) {
            return WidgetDrawing.computeIndex75();
        } else if (notice.kind() == NotificationsHudWidget.Kind.OFF) {
            return WidgetDrawing.computeIndex76();
        } else {
            int obj = notice.color();
            if (obj == -9508952) {
                return WidgetDrawing.computeIndex75();
            } else if (obj == -39296) {
                return WidgetDrawing.computeIndex76();
            } else {
                return obj == -11413 ? WidgetDrawing.blendColor8() : WidgetDrawing.accent();
            }
        }
    }

    private static String resolveLabel33(NotificationsHudWidget.Notice notice) {
        return switch (notice.kind()) {
            case ON -> "check";
            case OFF -> "x";
            case SWAP -> "repeat";
            case ITEM -> null;
            case PERSON -> notice.icon() == null ? "user" : notice.icon();
            default -> notice.icon() == null ? "bell" : (notice.icon().equals("save") ? "folder" : notice.icon());
        };
    }

    private static void render156(GuiGraphicsExtractor graphics, NotificationsHudWidget.Notice notice, float f, float f2, float[] floats) {
        float width=measure27(notice),x=left(f,width,floats),cy=f2+18;
        FigmaHudSkin.panel(graphics,"537",x,f2,width,36);
        String icon=resolveLabel33(notice);
        ItemStack stack=notice.kind()==Kind.SWAP&&notice.second()!=null&&!notice.second().isEmpty()?notice.second():notice.first();
        if(stack!=null&&!stack.isEmpty())HudDrawing.item(graphics,stack,x+13,cy-7,14);
        else WidgetDrawing.drawWidgetIcon(graphics,icon==null?"bell":icon,x+20,cy,12,FigmaHudSkin.ACCENT);
        GuiShapeRenderer.INSTANCE.render191(graphics,x+40,f2,1,36,0,0xFF252630);
        float right=x+width-14;
        float remaining=Math.clamp((float)(notice.expiresAt()-System.nanoTime())/Math.max(1L,notice.expiresAt()-notice.createdAt()),0,1);
        FigmaHudSkin.ring(graphics,right-4,cy,remaining,FigmaHudSkin.ACCENT);right-=20;
        if(!notice.badge().isBlank())right-=FigmaHudSkin.key(graphics,notice.badge(),right,cy)+10;
        String state=normalizeText5(notice),title=title(notice);
        float tw=FigmaHudSkin.text(graphics,FigmaHudSkin.fit(title,12,right-x-53-FigmaHudSkin.width(state,12)),x+53,cy,12,FigmaHudSkin.TEXT);
        if(!state.isBlank())FigmaHudSkin.text(graphics,state,x+57+tw,cy,12,notice.kind()==Kind.OFF?FigmaHudSkin.MUTED:FigmaHudSkin.ACCENT);
    }

    private static void process139() {
        long obj = System.nanoTime();

        while (!arrayDeque6.isEmpty() && ((NotificationsHudWidget.Notice)arrayDeque6.peekFirst()).expiresAt() <= obj) {
            arrayDeque6.removeFirst();
        }
    }

    private static boolean lmb_tick_0(NotificationsHudWidget.Notice notice) {
        return tracked15.contains(notice.id());
    }

    public static boolean readINSTANCE(NotificationsHudWidget.Notice notice) {
        return lmb_tick_0(notice);
    }

    static {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        guiShapeRenderer27 = instance;
        ArrayDeque arrayDeque = new ArrayDeque();
        arrayDeque6 = arrayDeque;
        HudFlipOption hudFlipOption = new HudFlipOption("swaps", "Уведомления свапа", true);
        hudFlipOption5 = hudFlipOption;
        HudFlipOption hudFlipOption2 = new HudFlipOption("songs", "Смена песни", true);
        hudFlipOption6 = hudFlipOption2;
        HudFlipOption hudFlipOption3 = new HudFlipOption("modules", "Вкл/выкл модулей", true);
        hudFlipOption7 = hudFlipOption3;
        HashSet hashSet = new HashSet();
        tracked15 = hashSet;
    }

    public enum Kind {
        ON,
        OFF,
        SWAP,
        ITEM,
        PERSON,
        ICON;

        private static NotificationsHudWidget.Kind[] $values() {
            return new NotificationsHudWidget.Kind[]{ON, OFF, SWAP, ITEM, PERSON, ICON};
        }
    }

    public record Notice(
        long id,
        NotificationsHudWidget.Kind kind,
        String title,
        String sub,
        String highlight,
        int color,
        String badge,
        String icon,
        ItemStack first,
        ItemStack second,
        long createdAt,
        long expiresAt
    ) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                NotificationsHudWidget.Notice.class,
                "id;kind;title;sub;highlight;color;badge;icon;first;second;createdAt;expiresAt",
                "1:id\n1:kind\n1:title\n1:sub\n1:highlight\n1:color\n1:badge\n1:icon\n1:first\n1:second\n1:createdAt\n1:expiresAt"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                NotificationsHudWidget.Notice.class,
                "id;kind;title;sub;highlight;color;badge;icon;first;second;createdAt;expiresAt",
                "1:id\n1:kind\n1:title\n1:sub\n1:highlight\n1:color\n1:badge\n1:icon\n1:first\n1:second\n1:createdAt\n1:expiresAt"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                NotificationsHudWidget.Notice.class,
                "id;kind;title;sub;highlight;color;badge;icon;first;second;createdAt;expiresAt",
                "1:id\n1:kind\n1:title\n1:sub\n1:highlight\n1:color\n1:badge\n1:icon\n1:first\n1:second\n1:createdAt\n1:expiresAt"
            );
        }
    }

}
