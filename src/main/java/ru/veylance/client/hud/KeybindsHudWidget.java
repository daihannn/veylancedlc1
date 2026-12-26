package ru.veylance.client.hud;
import ru.veylance.client.util.AnimatedHudRows;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.gui.KeybindNames;
import ru.veylance.client.util.ModuleCategorySwitch;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.Setting;
import ru.veylance.client.gui.UiDrawing;
import ru.veylance.client.gui.WidgetDrawing;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import ru.veylance.client.util.RecordSupport;

public final class KeybindsHudWidget implements HudWidget {
    private final AnimatedHudRows animatedHudRows3 = new AnimatedHudRows(((Function)((_p0) -> ((KeybindsHudWidget.Entry)_p0).id())), 12);
    private List entries65 = List.of();
    private int count408;
    private float ratio942;
    private final Map table59 = new HashMap();

    @Override
    public HudSettings.Widget id() {
        return HudSettings.Widget.KEYBINDS;
    }

    @Override
    public boolean isVisible(Minecraft minecraft) {
        return this.animatedHudRows3.hasActiveRows();
    }

    @Override
    public float width(Minecraft mc) {
        return 196F;
    }

    @Override
    public float height(Minecraft mc) {
        return FigmaHudSkin.listHeight(this.ratio942,22)+4;
    }

    @Override
    public void tick(Minecraft minecraft) {
        ArrayList obj = new ArrayList();

        for (ClientModule clientModule : ModuleRegistry.INSTANCE.getModules()) {
            if (clientModule.getKeyBind() >= 0 && clientModule.isEnabled()) {
                obj.add(new KeybindsHudWidget.Entry(clientModule.getId(), clientModule.getName(), mode(clientModule), ModuleRegistry.INSTANCE.resolveLabel40(clientModule), icon(clientModule), clientModule.isEnabled()));
            }
        }

        if (minecraft.gui.screen() instanceof ChatScreen || minecraft.gui.screen() instanceof HudEditorScreen) {
            if (obj.size() < 3) {
                KeybindsHudWidget.Entry[] obj2 = new KeybindsHudWidget.Entry[]{
                    new KeybindsHudWidget.Entry("sample.aura", "KillAura", "Grim", "R", "sword", true),
                    new KeybindsHudWidget.Entry("sample.velocity", "Velocity", "Matrix", "V", "sword", true),
                    new KeybindsHudWidget.Entry("sample.totem", "AutoTotem", "Health", "X", "user", true),
                    new KeybindsHudWidget.Entry("sample.elytra", "ElytraTarget", "Firework", "G", "wind", true),
                    new KeybindsHudWidget.Entry("sample.freecam", "FreeCamera", "Hold", "M4", "eye", true)
                };
                HashSet set = new HashSet();

                for (KeybindsHudWidget.Entry entry : (Iterable<KeybindsHudWidget.Entry>)(Object)(obj)) {
                    set.add(entry.label().toLowerCase(Locale.ROOT));
                }

                for (int i2 = 0; i2 < obj2.length && obj.size() < 5; i2++) {
                    if (set.add(obj2[i2].label().toLowerCase(Locale.ROOT))) {
                        obj.add(obj2[i2]);
                    }
                }
            }

            obj.add(new KeybindsHudWidget.Entry("gui", "ClickGui", "", KeybindNames.keyboard(229), "layout", true));
        }

        obj.sort(Comparator.comparing(((Function)((_p0) -> KeybindsHudWidget.readValue469((KeybindsHudWidget.Entry)_p0)))).thenComparing(((Function)((_p0) -> ((KeybindsHudWidget.Entry)_p0).label())), String.CASE_INSENSITIVE_ORDER));
        int i = 0;
        Iterator it = obj.iterator();

        while (it.hasNext()) {
            if (((KeybindsHudWidget.Entry)it.next()).on()) {
                i++;
            }
        }

        this.count408 = i;
        this.entries65 = List.copyOf(obj);
    }

    private static String mode(ClientModule clientModule) {
        ChoiceSetting obj = null;

        for (Setting setting : clientModule.getSettings()) {
            if (setting instanceof ChoiceSetting choiceSetting) {
                String obj2 = choiceSetting.getId().toLowerCase(Locale.ROOT);
                if (obj2.equals("mode") || obj2.endsWith("mode") || obj2.equals("type")) {
                    return choiceSetting.getLocalizedValue();
                }

                if (obj == null) {
                    obj = choiceSetting;
                }
            }
        }

        return obj == null ? "" : obj.getLocalizedValue();
    }

    public static String icon(ClientModule clientModule) {
        return switch (ModuleCategorySwitch.CASE_BY_CATEGORY[clientModule.getCategory().ordinal()]) {
            case 1 -> "sword";
            case 2 -> "wind";
            case 3 -> "eye";
            case 4 -> "user";
            default -> "box";
        };
    }

    @Override
    public void update(Minecraft minecraft, float deltaSeconds) {
        this.animatedHudRows3.update(this.entries65, deltaSeconds);
        this.ratio942 = HudDrawing.approach(this.ratio942, this.animatedHudRows3.shownRowExtent(), deltaSeconds);
        float f = 1.0F - (float)Math.exp(-deltaSeconds * 12.0F);

        for (KeybindsHudWidget.Entry entry : (Iterable<KeybindsHudWidget.Entry>)(Object)(this.entries65)) {
            this.table59.merge(entry.id(), entry.on() ? 1.0F : 0.0F, makeBiFunction(f));
        }
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, Minecraft minecraft, float x, float y) {
        FigmaHudSkin.header(graphics,"157",x,y,196,height(minecraft),"Keybinds","imgIconKeys",null);
        for(AnimatedHudRows.Row row:(Iterable<AnimatedHudRows.Row>)(Object)this.animatedHudRows3.rows()) {
            Entry entry=(Entry)row.value(); float top=y+46+row.position()*22,cy=top+8;
            float opacity=AnimatedHudRows.beginRow(graphics,row,x,top,196,16);
            FigmaHudSkin.key(graphics,entry.key(),x+182.5F,cy);
            WidgetDrawing.icon(graphics,entry.icon(),x+15,cy-5,10,FigmaHudSkin.ACCENT);
            String name=FigmaHudSkin.fit(entry.label(),12,100);
            float tw=FigmaHudSkin.text(graphics,name,x+33,cy,12,FigmaHudSkin.TEXT);
            String mode=FigmaHudSkin.fit(entry.mode().isBlank()?"Toggle":entry.mode(),11,Math.max(0,141-tw-33));
            FigmaHudSkin.text(graphics,mode,x+37+tw,cy+.5F,11,FigmaHudSkin.MUTED);
            AnimatedHudRows.end(graphics,opacity);
        }
    }

    private static Float lmb_animate_0(float f, Float f2, Float f3) {
        return f2 + (f3 - f2) * f;
    }

    private static Boolean lmb_tick_0(KeybindsHudWidget.Entry entry) {
        return !entry.on();
    }

    public static BiFunction<Float, Float, Float> makeBiFunction(float f) {
        return (_p0, _p1) -> KeybindsHudWidget.readValue470(f, (Float)_p0, (Float)_p1);
    }

    public static Boolean readValue469(KeybindsHudWidget.Entry entry) {
        return lmb_tick_0(entry);
    }

    public static Float readValue470(float f, Float f2, Float f3) {
        return lmb_animate_0(f, f2, f3);
    }

    public record Entry(String id, String label, String mode, String key, String icon, boolean on) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, KeybindsHudWidget.Entry.class, "id;label;mode;key;icon;on", "1:id\n1:label\n1:mode\n1:key\n1:icon\n1:on");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, KeybindsHudWidget.Entry.class, "id;label;mode;key;icon;on", "1:id\n1:label\n1:mode\n1:key\n1:icon\n1:on");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, KeybindsHudWidget.Entry.class, "id;label;mode;key;icon;on", "1:id\n1:label\n1:mode\n1:key\n1:icon\n1:on");
        }
    }

}
