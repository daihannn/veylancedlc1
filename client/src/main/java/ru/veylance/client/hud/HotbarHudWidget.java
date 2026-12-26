package ru.veylance.client.hud;
import ru.veylance.client.util.ClientScreen2;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.util.HotbarItemAnimator;
import ru.veylance.client.gui.WidgetDrawing;

import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class HotbarHudWidget implements HudWidget {
    public static final float ratio915 = 38.0F;
    public static final float ratio916 = 42.0F;
    public static final float ratio917 = 54.0F;
    public static final float ratio918 = 32.0F;
    public static final float ratio919 = 382.0F;
    public static final float ratio920 = 46.0F;
    public static final float ratio921 = 438.0F;
    public static final float ratio922 = 78.0F;
    private static final float ratio923 = 26.0F;
    private static final float ratio924 = 166.0F;
    private static final float ratio925 = 40.0F;
    private final HotbarItemAnimator hotbarItemAnimator = new HotbarItemAnimator();
    private float ratio926 = Float.NaN;
    private float ratio927;
    private float ratio928;
    private float ratio929;
    private float ratio930 = 1.0F;
    private float ratio931;
    private float ratio932;
    private float ratio933;
    private Player player7;

    @Override
    public HudSettings.Widget id() {
        return HudSettings.Widget.HOTBAR;
    }

    @Override
    public float width(Minecraft mc) {
        return 332F;
    }

    @Override
    public float height(Minecraft mc) {
        return 44F;
    }

    public static float slotX(int i) {
        return i==9?-44F:4F+i*36F;
    }

    public static float slotTop() {
        return 4F;
    }

    public static float slotSize() {
        return 36F;
    }

    @Override
    public void update(Minecraft minecraft, float deltaSeconds) {
        LocalPlayer player = minecraft.player;
        if (player != null) {
            if (this.player7 != player) {
                this.player7 = player;
                this.ratio926 = Float.NaN;
                this.ratio927 = player.getHealth();
                this.ratio932 = player.getAbsorptionAmount();
                this.ratio928 = player.getFoodData().getFoodLevel();
                this.ratio929 = player.experienceProgress;
            }

            this.hotbarItemAnimator.update(player, deltaSeconds);
            this.ratio933 = HudDrawing.approach(this.ratio933, player.getOffhandItem().isEmpty() ? 0.55F : 1.0F, deltaSeconds, 10.0F);
            float selectedSlot = player.getInventory().getSelectedSlot();
            if (Float.isNaN(this.ratio926)) {
                this.ratio926 = selectedSlot;
            }

            this.ratio926 = HudDrawing.approach(this.ratio926, selectedSlot, deltaSeconds, 14.0F);
            this.ratio927 = HudDrawing.approach(this.ratio927, player.getHealth(), deltaSeconds, 10.0F);
            this.ratio932 = HudDrawing.approach(this.ratio932, player.getAbsorptionAmount(), deltaSeconds, 10.0F);
            this.ratio928 = HudDrawing.approach(this.ratio928, player.getFoodData().getFoodLevel(), deltaSeconds, 10.0F);
            this.ratio929 = HudDrawing.approach(this.ratio929, player.experienceProgress, deltaSeconds, 10.0F);
            boolean flag = player.isEyeInFluid(FluidTags.WATER) || player.getAirSupply() < player.getMaxAirSupply();
            this.ratio930 = HudDrawing.approach(this.ratio930, (float)Math.max(0, player.getAirSupply()) / Math.max(1, player.getMaxAirSupply()), deltaSeconds, 10.0F);
            this.ratio931 = HudDrawing.approach(this.ratio931, flag ? 1.0F : 0.0F, deltaSeconds, 10.0F);
        }
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, Minecraft minecraft, float x, float y) {
        LocalPlayer player=minecraft.player;if(player==null)return;
        FigmaHudSkin.nine(graphics,"650/imgGroup",x,y,332,44,14);
        GuiShapeRenderer shape=GuiShapeRenderer.INSTANCE;
        float selected=Float.isNaN(this.ratio926)?player.getInventory().getSelectedSlot():this.ratio926;
        shape.render191(graphics,x+4+selected*36,y+4,36,36,8,FigmaHudSkin.ACCENT);
        for(int i=0;i<9;i++) {
            float sx=x+4+i*36;
            if(i>0)shape.render191(graphics,sx,y+16,1,12,0,0xFF252630);
            FigmaHudSkin.text(graphics,Integer.toString(i+1),sx+3,y+9,8,i==player.getInventory().getSelectedSlot()?0xFF28232A:FigmaHudSkin.MUTED);
            ItemStack stack=player.getInventory().getItem(i);
            if(!stack.isEmpty()) {
                HudDrawing.item(graphics,stack,sx+8,y+12,20);
                if(stack.getCount()>1)FigmaHudSkin.right(graphics,Integer.toString(stack.getCount()),sx+33,y+32,10,FigmaHudSkin.TEXT);
                if(stack.isDamageableItem())FigmaHudSkin.bar(graphics,sx+8,y+37,20,1F-(float)stack.getDamageValue()/Math.max(1,stack.getMaxDamage()),FigmaHudSkin.ACCENT);
                if(player.getCooldowns().isOnCooldown(stack))FigmaHudSkin.ring(graphics,sx+18,y+22,player.getCooldowns().getCooldownPercent(stack,0),FigmaHudSkin.ACCENT);
            }
        }
        // Keep survival status readable above the compact design hotbar.
        this.render155(graphics,player,x,y-32);
        if(!player.getOffhandItem().isEmpty()) {
            FigmaHudSkin.nine(graphics,"650/imgGroup",x-48,y,44,44,14);
            HudDrawing.item(graphics,player.getOffhandItem(),x-36,y+12,20);
        }
    }

    private void render155(GuiGraphicsExtractor graphics, Player player, float f, float f2) {
        float healthW=138,levelW=40,foodW=138,gap=8,cy=f2+13;
        FigmaHudSkin.surface(graphics,f,f2,healthW,26,8);
        FigmaHudSkin.surface(graphics,f+healthW+gap,f2,levelW,26,8);
        float foodX=f+healthW+gap+levelW+gap;
        FigmaHudSkin.surface(graphics,foodX,f2,foodW,26,8);
        WidgetDrawing.icon(graphics,"heart",f+9,cy-5,10,0xFFE75D70);
        String hp=Integer.toString(Math.round(player.getHealth()));
        if(player.getAbsorptionAmount()>0)hp+="+"+Math.round(player.getAbsorptionAmount());
        FigmaHudSkin.text(graphics,hp,f+24,cy,11,FigmaHudSkin.TEXT);
        float hpStart=f+Math.max(48,28+FigmaHudSkin.width(hp,11));
        FigmaHudSkin.bar(graphics,hpStart,cy-1,Math.max(12,f+healthW-10-hpStart),this.ratio927/Math.max(1,player.getMaxHealth()),FigmaHudSkin.themed(FigmaHudSkin.ACCENT));
        String level=Integer.toString(player.experienceLevel);float levelX=f+healthW+gap;
        FigmaHudSkin.text(graphics,level,levelX+(levelW-FigmaHudSkin.width(level,11))/2,f2+10,11,FigmaHudSkin.ACCENT);
        FigmaHudSkin.bar(graphics,levelX+8,f2+20,24,this.ratio929,FigmaHudSkin.themed(FigmaHudSkin.ACCENT));
        HudDrawing.item(graphics,new ItemStack(Items.COOKED_BEEF),foodX+foodW-20,cy-6,12);
        String food=Integer.toString(player.getFoodData().getFoodLevel());
        FigmaHudSkin.right(graphics,food,foodX+foodW-25,cy,11,FigmaHudSkin.TEXT);
        FigmaHudSkin.bar(graphics,foodX+10,cy-1,foodW-45-FigmaHudSkin.width(food,11),this.ratio928/20F,0xFFE3B969);
        if(this.ratio931>.01F)FigmaHudSkin.bar(graphics,foodX+10,cy+5,foodW-55,this.ratio930,0xFF70CAEE);
    }

    private static void render154(GuiGraphicsExtractor graphics, ItemStack stack, String str, float f, float f2) {
        if (!stack.isEmpty()) {
            HudDrawing.item(graphics, stack, f + 9.0F, f2 + 9.0F, 20.0F);
            GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
            if (stack.isDamageableItem() && stack.isDamaged()) {
                float obj = 1.0F - (float)stack.getDamageValue() / Math.max(1, stack.getMaxDamage());
                instance.render191(graphics, f + 8.0F, f2 + 33.0F, 22.0F, 2.5F, 1.25F, WidgetDrawing.track(0.14F));
                int i = obj > 0.4F ? WidgetDrawing.accent() : (obj > 0.15F ? WidgetDrawing.blendColor8() : WidgetDrawing.computeIndex76());
                instance.render191(graphics, f + 8.0F, f2 + 33.0F, Math.max(2.5F, 22.0F * obj), 2.5F, 1.25F, i);
            }

            String obj3 = stack.getCount() > 1 ? Integer.toString(stack.getCount()) : "";
            if (!obj3.isEmpty()) {
                String obj4 = "hotbar." + str + "." + stack.getItem() + ".count";
                WidgetDrawing.value(graphics, obj4, obj3, f + 38.0F - 3.0F + 0.6F, f2 + 29.0F + 0.6F, 9.0F, -1073741824, WidgetDrawing.face25, true);
                WidgetDrawing.value(graphics, obj4, obj3, f + 38.0F - 3.0F, f2 + 29.0F, 9.0F, WidgetDrawing.textArgb(), WidgetDrawing.face25, true);
            }

            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null && player.getCooldowns().isOnCooldown(stack)) {
                ItemCooldowns cooldowns = player.getCooldowns();
                float f3 = Math.max(0.0F, Math.min(1.0F, cooldowns.getCooldownPercent(stack, 0.0F)));
                float f4 = 38.0F * f3;
                if (f4 > 1.0F) {
                    instance.render191(graphics, f, f2 + 38.0F - f4, 38.0F, f4, Math.min(8.0F, f4 / 2.0F), WidgetDrawing.blendColor13());
                }

                int obj2 = CooldownsHudWidget.remainingTicks(cooldowns, stack);
                String str2 = obj2 >= 200 ? (obj2 + 19) / 20 + "s" : String.format(Locale.ROOT, "%.1fs", obj2 / 20.0F);
                float f5 = WidgetDrawing.width(WidgetDrawing.face24, str2, 10.0F);
                WidgetDrawing.text(graphics, WidgetDrawing.face24, str2, f + (38.0F - f5) / 2.0F, f2 + 19.0F, 10.0F, WidgetDrawing.textArgb());
            }
        }
    }

    public static boolean check62(GuiGraphicsExtractor graphics) {
        if (HudSettings.INSTANCE.active(HudSettings.Widget.HOTBAR) && Minecraft.getInstance().player != null) {
            float obj = HudRenderer.scale(graphics.guiWidth(), graphics.guiHeight());
            float f = 1.0F * HudRenderer.INSTANCE.scaleOf(HudSettings.Widget.HOTBAR);
            float f2 = (HudRenderer.INSTANCE.widgetX(HudSettings.Widget.HOTBAR) + 245.0F * f) * obj;
            float f3 = (HudRenderer.INSTANCE.widgetY(HudSettings.Widget.HOTBAR) - 4.0F * f) * obj;
            graphics.pose().pushMatrix();
            graphics.pose().translate(f2 - graphics.guiWidth() / 2.0F, f3 - (graphics.guiHeight() - 22));
            return true;
        } else {
            return false;
        }
    }

    public static boolean check61(GuiGraphicsExtractor graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (HudSettings.INSTANCE.active(HudSettings.Widget.HOTBAR) && minecraft.player != null) {
            float obj = HudRenderer.scale(graphics.guiWidth(), graphics.guiHeight());
            float f = 1.0F * HudRenderer.INSTANCE.scaleOf(HudSettings.Widget.HOTBAR);
            float f2 = (HudRenderer.INSTANCE.widgetX(HudSettings.Widget.HOTBAR) + 245.0F * f) * obj;
            float f3 = (HudRenderer.INSTANCE.widgetY(HudSettings.Widget.HOTBAR) - 8.0F * f) * obj;
            int i = graphics.guiHeight() - 59;
            if (minecraft.gameMode != null && !minecraft.gameMode.canHurtPlayer()) {
                i += 14;
            }

            float obj2 = 0.0F;
            if (ClientScreen2.active()) {
                FormattedCharSequence visualOrderText = minecraft.player.getMainHandItem().getHoverName().getVisualOrderText();
                obj2 = (minecraft.font.width(visualOrderText) - ClientScreen2.width(visualOrderText, false)) / 2.0F;
            }

            graphics.pose().pushMatrix();
            graphics.pose().translate(f2 - graphics.guiWidth() / 2.0F + obj2, f3 - 6.0F - 9.0F - i);
            return true;
        } else {
            return false;
        }
    }

    public static void render153(GuiGraphicsExtractor graphics) {
        graphics.pose().popMatrix();
    }

    public static boolean check63() {
        return HudSettings.INSTANCE.active(HudSettings.Widget.HOTBAR) && Minecraft.getInstance().player != null;
    }

    public static void render152(GuiGraphicsExtractor graphics, Player player, int i, int i2) {
    }

    public static void writeValue107(GuiGraphicsExtractor graphics, ItemStack stack, String str, float f, float f2) {
        render154(graphics, stack, str, f, f2);
    }

}
