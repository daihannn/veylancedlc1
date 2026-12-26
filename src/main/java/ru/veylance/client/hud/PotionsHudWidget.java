package ru.veylance.client.hud;
import ru.veylance.client.util.AnimatedHudRows;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.gui.WidgetDrawing;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class PotionsHudWidget implements HudWidget {
    private static final String[] labelArray46;
    private static final float ratio994 = 22.0F;
    private static final float ratio995 = 28.0F;
    private static final float ratio996 = 34.0F;
    private float ratio997;
    private final Map table60 = new HashMap();
    private final Map table61 = new HashMap();
    private final AnimatedHudRows animatedHudRows7 = new AnimatedHudRows(((Function)((_p0) -> PotionsHudWidget.readValue655((MobEffectInstance)_p0))), Integer.MAX_VALUE);
    private float ratio998;
    private float ratio999;
    private int count420;
    private int count421;

    private static String resolveLabel35(int i) {
        if (i <= 1) {
            return "I";
        } else if (i < labelArray46.length) {
            return labelArray46[i];
        } else {
            return i <= 20 ? "X" + (i == 11 ? "I" : (i == 20 ? "X" : labelArray46[i - 10])) : String.valueOf(i);
        }
    }

    @Override
    public HudSettings.Widget id() {
        return HudSettings.Widget.POTIONS;
    }

    @Override
    public boolean isVisible(Minecraft minecraft) {
        return this.animatedHudRows7.hasActiveRows();
    }

    @Override
    public float width(Minecraft mc) {
        return 184F;
    }

    @Override
    public float height(Minecraft mc) {
        return FigmaHudSkin.listHeight(this.ratio997,22)+4;
    }

    @Override
    public void update(Minecraft minecraft, float deltaSeconds) {
        List obj = minecraft.player == null ? List.of() : List.copyOf(minecraft.player.getActiveEffects());
        if (obj.size() < 3 && WidgetDrawing.preview(minecraft)) {
            ArrayList obj2 = new ArrayList(obj);

            for (MobEffectInstance mobEffectInstance : (Iterable<MobEffectInstance>)(Object)(samples())) {
                if (obj2.size() >= 3) {
                    break;
                }

                if (obj2.stream().noneMatch(makePredicate27(mobEffectInstance))) {
                    obj2.add(mobEffectInstance);
                }
            }

            obj = obj2;
        }

        obj = new ArrayList(obj);
        obj.sort(Comparator.comparing(((Function)((_p0) -> PotionsHudWidget.readValue657((MobEffectInstance)_p0)))).thenComparing(((Function)((_p0) -> PotionsHudWidget.readValue658((MobEffectInstance)_p0))), String.CASE_INSENSITIVE_ORDER));
        this.count421 = (int)obj.stream().filter(((Predicate)((_p0) -> PotionsHudWidget.readValue659((MobEffectInstance)_p0)))).count();
        this.count420 = obj.size() - this.count421;
        this.ratio998 = HudDrawing.approach(this.ratio998, this.count421, deltaSeconds);
        this.ratio999 = HudDrawing.approach(this.ratio999, this.count420, deltaSeconds);
        this.animatedHudRows7.update(obj, deltaSeconds);
        this.ratio997 = HudDrawing.approach(this.ratio997, this.animatedHudRows7.shownRowExtent(), deltaSeconds);
        List list = minecraft.player == null ? List.of() : List.copyOf(minecraft.player.getActiveEffects());

        for (MobEffectInstance mobEffectInstance2 : (Iterable<MobEffectInstance>)(Object)(obj)) {
            String obj3 = resolveLabel34(mobEffectInstance2);
            int duration = mobEffectInstance2.getDuration();
            if (duration > 0) {
                this.table61.merge(obj3, list.contains(mobEffectInstance2) ? duration : 9600, ((BiFunction)((_p0, _p1) -> new Integer(Math.max(((Integer)_p0).intValue(), ((Integer)_p1).intValue())))));
            }

            float obj4 = mobEffectInstance2.isInfiniteDuration() ? 1.0F : (float)duration / Math.max(1, (Integer)this.table61.getOrDefault(obj3, duration));
            this.table60.put(obj3, HudDrawing.approach((Float)this.table60.getOrDefault(obj3, obj4), obj4, deltaSeconds, 8.0F));
        }

        Iterator obj5 = this.table60.keySet().iterator();

        while (obj5.hasNext()) {
            String obj6 = (String)obj5.next();
            if (!obj.stream().anyMatch(makePredicate28(obj6))) {
                obj5.remove();
                this.table61.remove(obj6);
            }
        }
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, Minecraft minecraft, float x, float y) {
        FigmaHudSkin.header(graphics,"92",x,y,width(minecraft),height(minecraft),"Potions","imgIconFlask",null);
        for (AnimatedHudRows.Row row : (Iterable<AnimatedHudRows.Row>)(Object)this.animatedHudRows7.rows()) {
            MobEffectInstance effect=(MobEffectInstance)row.value();
            float top=y+46+row.position()*22, cy=top+8;
            float opacity=AnimatedHudRows.beginRow(graphics,row,x,top,width(minecraft),16);
            int color=effect.getEffect().value().isBeneficial()?FigmaHudSkin.TEXT:FigmaHudSkin.NEGATIVE;
            HudDrawing.render131(graphics,effect,x+14.5F,cy-5,10);
            String duration=effect.isInfiniteDuration()?"∞":HudDrawing.clock(effect.getDuration());
            float timerWidth=FigmaHudSkin.width(duration,11.5F);
            FigmaHudSkin.right(graphics,duration,x+156,cy,11.5F,color==FigmaHudSkin.TEXT?FigmaHudSkin.SECONDARY:color);
            float progress=(Float)this.table60.getOrDefault(resolveLabel34(effect),1F);
            FigmaHudSkin.ring(graphics,x+166,cy,progress,color==FigmaHudSkin.TEXT?FigmaHudSkin.ACCENT:color);
            String amp=effect.getAmplifier()>0?resolveLabel35(effect.getAmplifier()+1):"";
            float max=121-timerWidth-FigmaHudSkin.width(amp,11)-7;
            String label=FigmaHudSkin.fit(effect.getEffect().value().getDisplayName().getString(),12,max);
            float tw=FigmaHudSkin.text(graphics,label,x+32,cy,12,color);
            FigmaHudSkin.text(graphics,amp,x+36+tw,cy+.5F,11,color==FigmaHudSkin.TEXT?FigmaHudSkin.MUTED:color);
            AnimatedHudRows.end(graphics,opacity);
        }
    }

    public static float timer(GuiGraphicsExtractor graphics, float f, float f2, String str, float f3, int i, int i2) {
        float obj = WidgetDrawing.drawRightAlignedText(graphics, WidgetDrawing.face23, str, f, f2, 10.5F, i2);
        float f4 = f - obj - 5.0F - 5.5F;
        WidgetDrawing.ring(graphics, f4, f2, 5.5F, 0.67F, f3, WidgetDrawing.withOpacity(i, 0.22F), i);
        return obj + 5.0F + 11.0F;
    }

    private static List samples() {
        List obj = List.of(MobEffects.STRENGTH, MobEffects.SPEED, MobEffects.FIRE_RESISTANCE, MobEffects.REGENERATION, MobEffects.WEAKNESS);
        int i = WidgetDrawing.cycleIndex();
        float f = WidgetDrawing.animationSeconds();
        ArrayList list = new ArrayList();

        for (int i2 = 0; i2 < 3; i2++) {
            int obj2 = (i + i2) % obj.size();
            int i3 = 2400 + obj2 * 1300;
            int i4 = i3 - Math.round(f * 20.0F % i3);
            list.add(new MobEffectInstance((Holder<MobEffect>)obj.get(obj2), Math.max(20, i4), obj2 % 2));
        }

        return list;
    }

    private static String resolveLabel34(MobEffectInstance mobEffectInstance) {
        return (String)mobEffectInstance.getEffect().unwrapKey().map(((Function)((_p0) -> PotionsHudWidget.readValue662((ResourceKey)_p0)))).orElse("");
    }

    private static String lmb_effectId_0(ResourceKey resourceKey) {
        return resourceKey.identifier().toString();
    }

    private static boolean lmb_animate_4(String str, MobEffectInstance mobEffectInstance) {
        return resolveLabel34(mobEffectInstance).equals(str);
    }

    private static boolean lmb_animate_3(MobEffectInstance mobEffectInstance) {
        return !mobEffectInstance.getEffect().value().isBeneficial();
    }

    private static String lmb_animate_2(MobEffectInstance mobEffectInstance) {
        return mobEffectInstance.getEffect().value().getDisplayName().getString();
    }

    private static Boolean lmb_animate_1(MobEffectInstance mobEffectInstance) {
        return !mobEffectInstance.getEffect().value().isBeneficial();
    }

    private static boolean lmb_animate_0(MobEffectInstance mobEffectInstance, MobEffectInstance mobEffectInstance2) {
        return mobEffectInstance2.getEffect().equals(mobEffectInstance.getEffect());
    }

    public static Predicate<MobEffectInstance> makePredicate27(MobEffectInstance mobEffectInstance) {
        return (_p0) -> PotionsHudWidget.readValue656(mobEffectInstance, (MobEffectInstance)_p0);
    }

    public static Predicate<MobEffectInstance> makePredicate28(String str) {
        return (_p0) -> PotionsHudWidget.readValue660(str, (MobEffectInstance)_p0);
    }

    public static String readValue655(MobEffectInstance mobEffectInstance) {
        return resolveLabel34(mobEffectInstance);
    }

    public static boolean readValue656(MobEffectInstance mobEffectInstance, MobEffectInstance mobEffectInstance2) {
        return lmb_animate_0(mobEffectInstance, mobEffectInstance2);
    }

    public static Boolean readValue657(MobEffectInstance mobEffectInstance) {
        return lmb_animate_1(mobEffectInstance);
    }

    public static String readValue658(MobEffectInstance mobEffectInstance) {
        return lmb_animate_2(mobEffectInstance);
    }

    public static boolean readValue659(MobEffectInstance mobEffectInstance) {
        return lmb_animate_3(mobEffectInstance);
    }

    public static boolean readValue660(String str, MobEffectInstance mobEffectInstance) {
        return lmb_animate_4(str, mobEffectInstance);
    }

    public static String readValue662(ResourceKey resourceKey) {
        return lmb_effectId_0(resourceKey);
    }

    static {
        String[] obj = new String[]{"", "", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        labelArray46 = obj;
    }

}
