package ru.veylance.client.hud;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.gui.WidgetDrawing;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class ArmorHudWidget implements HudWidget {
    private static final EquipmentSlot[] equipmentSlotArray;
    private static final float ratio905 = 153.0F;
    private static final float ratio906 = 38.0F;
    private final float[] ratioArray61 = new float[]{1.0F, 1.0F, 1.0F, 1.0F};

    @Override
    public HudSettings.Widget id() {
        return HudSettings.Widget.ARMOR;
    }

    @Override
    public float width(Minecraft mc) {
        return 136F;
    }

    @Override
    public float height(Minecraft mc) {
        return 44F;
    }

    @Override
    public boolean isVisible(Minecraft minecraft) {
        return minecraft.player != null;
    }

    @Override
    public void update(Minecraft minecraft, float deltaSeconds) {
        LocalPlayer player = minecraft.player;
        if (player != null) {
            for (int i = 0; i < 4; i++) {
                ItemStack itemBySlot = player.getItemBySlot(equipmentSlotArray[i]);
                float f = !itemBySlot.isEmpty() && itemBySlot.isDamageableItem()
                    ? 1.0F - (float)itemBySlot.getDamageValue() / Math.max(1, itemBySlot.getMaxDamage())
                    : 1.0F;
                this.ratioArray61[i] = HudDrawing.approach(this.ratioArray61[i], f, deltaSeconds, 10.0F);
            }
        }
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, Minecraft minecraft, float x, float y) {
        FigmaHudSkin.panel(graphics,"604",x,y,136,44);
        if(minecraft.player==null)return;
        for(int i=0;i<4;i++) {
            ItemStack stack=minecraft.player.getItemBySlot(equipmentSlotArray[i]);float sx=x+11+i*32;
            if(!stack.isEmpty()) {
                HudDrawing.item(graphics,stack,sx,y+9.5F,18);
                if(stack.isDamageableItem()) FigmaHudSkin.bar(graphics,sx,y+32.5F,18,this.ratioArray61[i],FigmaHudSkin.ACCENT);
            }
        }
    }

    static {
        EquipmentSlot[] obj = new EquipmentSlot[4];
        EquipmentSlot head = EquipmentSlot.HEAD;
        obj[0] = head;
        EquipmentSlot chest = EquipmentSlot.CHEST;
        obj[1] = chest;
        EquipmentSlot legs = EquipmentSlot.LEGS;
        obj[2] = legs;
        EquipmentSlot feet = EquipmentSlot.FEET;
        obj[3] = feet;
        equipmentSlotArray = obj;
    }
}
