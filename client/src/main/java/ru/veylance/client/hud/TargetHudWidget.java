package ru.veylance.client.hud;
import ru.veylance.client.module.combat.AimAssistModule;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.util.DisplayedEntityHealth;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.misc.NameProtectModule;
import ru.veylance.client.util.TargetHealthSmoother;
import ru.veylance.client.gui.WidgetDrawing;

import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class TargetHudWidget implements HudWidget {
    private static final float ratio1001 = 222.0F;
    private static final float ratio1002 = 276.0F;
    private static final float ratio1003 = 64.0F;
    private static final EquipmentSlot[] equipmentSlotArray3;
    private static final HudFlipOption hudFlipOption8;
    private static final HudFlipOption hudFlipOption9;
    private static LivingEntity livingEntity;
    private static final ru.veylance.client.util.VisualTargetTracker visualTargets=new ru.veylance.client.util.VisualTargetTracker();
    private LivingEntity livingEntity2;
    private final TargetHealthSmoother targetHealthSmoother = new TargetHealthSmoother();
    private LivingEntity livingEntity3;
    private float ratio1004 = -1.0F;
    private float ratio1005;
    private float ratio1006 = -1.0F;
    private float ratio1007 = -1.0F;

    public static void reset23(LivingEntity living) {
        livingEntity = living;
    }

    private static HudSettings.Style style() {
        return HudSettings.INSTANCE.style(HudSettings.Widget.TARGET);
    }

    private static boolean ring() {
        return style().hpView == 1;
    }

    @Override
    public boolean isVisible(Minecraft minecraft) {
        return target(minecraft) != null;
    }

    @Override
    public HudSettings.Widget id() {
        return HudSettings.Widget.TARGET;
    }

    @Override
    public List toggles() {
        return List.of(hudFlipOption8, hudFlipOption9);
    }

    @Override
    public float width(Minecraft mc) {
        return 206F;
    }

    @Override
    public float height(Minecraft mc) {
        return hudFlipOption8.on(this.id())?91F:58F;
    }

    @Override
    public void update(Minecraft minecraft, float deltaSeconds) {
        LivingEntity obj = target(minecraft);
        if (obj != null) {
            this.livingEntity2 = obj;
        }

        if (this.livingEntity2 != null && this.livingEntity2.level() != minecraft.level) {
            this.livingEntity2 = null;
        }

        float obj2 = ring() ? 1.0F : 0.0F;
        float f = hudFlipOption8.on(this.id()) ? 1.0F : 0.0F;
        this.ratio1006 = this.ratio1006 < 0.0F ? obj2 : HudDrawing.approach(this.ratio1006, obj2, deltaSeconds, 12.0F);
        this.ratio1007 = this.ratio1007 < 0.0F ? f : HudDrawing.approach(this.ratio1007, f, deltaSeconds, 12.0F);
        this.draw36(this.resolveLivingEntity(minecraft), deltaSeconds);
    }

    private LivingEntity resolveLivingEntity(Minecraft mc) {
        LivingEntity obj = target(mc);
        if (obj == null && WidgetDrawing.preview(mc)) {
            return mc.player;
        } else {
            return obj == null ? this.livingEntity2 : obj;
        }
    }

    private static String formatText11(float f) {
        float obj = Math.round(f * 10.0F) / 10.0F;
        return obj == Math.round(obj) ? Integer.toString(Math.round(obj)) : String.format(Locale.ROOT, "%.1f", obj);
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, Minecraft minecraft, float x, float y) {
        LivingEntity living=this.resolveLivingEntity(minecraft);
        FigmaHudSkin.panel(graphics,"464",x,y,206,58);
        if(living instanceof Player player)HudDrawing.render133(graphics,minecraft,player,x+6,y+6,46);
        else WidgetDrawing.drawCenteredIcon(graphics,"user",x+29,y+29,20,FigmaHudSkin.ACCENT);
        String hp=formatText11(Math.max(0,this.ratio1004));
        float hpW=FigmaHudSkin.width(hp,12)+FigmaHudSkin.width("hp",10);
        String name=living==null?"No target":NameProtectModule.resolveLabel46(living.getName().getString());
        FigmaHudSkin.text(graphics,FigmaHudSkin.fit(name,13,122-hpW),x+72,y+20,13,FigmaHudSkin.TEXT);
        FigmaHudSkin.text(graphics,hp,x+194-hpW,y+20,12,FigmaHudSkin.ACCENT);
        FigmaHudSkin.text(graphics,"hp",x+194-FigmaHudSkin.width("hp",10),y+20.5F,10,FigmaHudSkin.MUTED);
        float health=Math.clamp(this.targetHealthSmoother.value(),0,1);
        GuiShapeRenderer s=GuiShapeRenderer.INSTANCE;
        s.render191(graphics,x+72,y+37,122,8,4,0xFF282A33);
        if(health>0)s.render191(graphics,x+72,y+37,Math.max(8,122*health),8,4,FigmaHudSkin.ACCENT);
        if(living!=null&&this.ratio1005>0) {
            float absorption=Math.min(122,122*this.ratio1005/Math.max(1,DisplayedEntityHealth.maxHealth(living)));
            s.render191(graphics,x+72+Math.max(0,122*health-absorption),y+37,Math.max(8,absorption),8,4,0xFFFFE4B5);
        }
        if(living!=null && hudFlipOption8.on(this.id()))for(int i=0;i<equipmentSlotArray3.length;i++) {
            ItemStack stack=living.getItemBySlot(equipmentSlotArray3[i]);float sx=x+21+i*29;
            if(!stack.isEmpty()) {
                HudDrawing.item(graphics,stack,sx,y+67,18);
                if(stack.isDamageableItem())FigmaHudSkin.bar(graphics,sx,y+89,18,1F-(float)stack.getDamageValue()/Math.max(1,stack.getMaxDamage()),FigmaHudSkin.ACCENT);
            }
        }
    }

    private static void arc(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, int i) {
        float obj = Math.max(0.0F, Math.min(1.0F, f5));
        if (!(obj <= 0.003F)) {
            float obj2 = f3 * (1.0F - f4);
            float f6 = f3 - obj2 / 2.0F;
            int i2 = Math.max(6, Math.round((float)((Math.PI * 2) * f6 * obj) / Math.max(0.5F, obj2 * 0.35F)));
            GuiShapeRenderer.INSTANCE.render192(graphics, WidgetDrawing.arcRectangles(f, f2, f6, obj2, obj, i2), i2 + 1, obj2 / 2.0F, i);
        }
    }

    public static void durability(GuiGraphicsExtractor graphics, ItemStack stack, float f, float f2, float f3, float f4) {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        float f5 = 1.0F - (float)stack.getDamageValue() / Math.max(1, stack.getMaxDamage());
        instance.render191(graphics, f, f2, f3, f4, f4 / 2.0F, WidgetDrawing.track(0.12F));
        int i = f5 > 0.4F ? WidgetDrawing.computeIndex75() : (f5 > 0.15F ? WidgetDrawing.blendColor8() : WidgetDrawing.computeIndex76());
        if (f5 > 0.01F) {
            instance.render191(graphics, f, f2, Math.max(f4, f3 * f5), f4, f4 / 2.0F, i);
        }
    }

    public static LivingEntity current(Minecraft mc) {
        return target(mc);
    }

    private static LivingEntity target(Minecraft mc) {
        LivingEntity obj = livingEntity;
        if (obj == null && ModuleRegistry.INSTANCE!=null && ModuleRegistry.INSTANCE.getById("attackaura") instanceof AttackAuraModule attackAuraModule && attackAuraModule.isEnabled()) {
            obj = attackAuraModule.resolveLivingEntity4();
        }

        if (obj == null) {
            obj = AimAssistModule.resolveLivingEntity2();
        }

        ru.veylance.client.module.visuals.HUDModule hud=ModuleRegistry.INSTANCE==null?null:
            (ru.veylance.client.module.visuals.HUDModule)ModuleRegistry.INSTANCE.getByClass(ru.veylance.client.module.visuals.HUDModule.class);
        return visualTargets.resolve(mc,hud==null?ru.veylance.client.util.VisualTargetTracker.BOTH:hud.targetSource(),
            hud==null?1000:hud.targetRetentionMillis(),obj);
    }

    private void draw36(LivingEntity living, float f) {
        if (this.livingEntity3 != living) {
            this.livingEntity3 = living;
            if (living != null) {
                HudDrawing.process133("target." + living.getUUID() + ".ring");
            }

            this.ratio1004 = -1.0F;
        }

        this.targetHealthSmoother.update(living, compute134(living), f);
        float f2 = living == null ? 0.0F : DisplayedEntityHealth.health(living);
        this.ratio1004 = this.ratio1004 < 0.0F ? f2 : HudDrawing.approach(this.ratio1004, f2, f, 10.0F);
        this.ratio1005 = HudDrawing.approach(this.ratio1005, living == null ? 0.0F : DisplayedEntityHealth.absorption(living), f, 10.0F);
    }

    private static float compute134(LivingEntity living) {
        return living == null ? 0.0F : DisplayedEntityHealth.health(living) / DisplayedEntityHealth.maxHealth(living);
    }

    static {
        EquipmentSlot[] obj = new EquipmentSlot[6];
        EquipmentSlot mainhand = EquipmentSlot.MAINHAND;
        obj[0] = mainhand;
        EquipmentSlot offhand = EquipmentSlot.OFFHAND;
        obj[1] = offhand;
        EquipmentSlot head = EquipmentSlot.HEAD;
        obj[2] = head;
        EquipmentSlot chest = EquipmentSlot.CHEST;
        obj[3] = chest;
        EquipmentSlot legs = EquipmentSlot.LEGS;
        obj[4] = legs;
        EquipmentSlot feet = EquipmentSlot.FEET;
        obj[5] = feet;
        equipmentSlotArray3 = obj;
        HudFlipOption hudFlipOption = new HudFlipOption("armor", "Броня цели", true);
        hudFlipOption8 = hudFlipOption;
        HudFlipOption hudFlipOption2 = new HudFlipOption("distance", "Дистанция", false);
        hudFlipOption9 = hudFlipOption2;
    }
}
