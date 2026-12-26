package ru.veylance.client.hud;
import ru.veylance.client.gui.WidgetDrawing;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

public final class InventoryHudWidget implements HudWidget {
    private static final float ratio934 = 20.0F;
    private static final float ratio935 = 1.0F;
    private static final float ratio936 = 23.0F;
    private static final float ratio937 = 12.0F;
    private static final float ratio938 = 35.0F;
    private static final float ratio939 = 212.0F;
    private static final float ratio940 = 113.0F;

    @Override
    public HudSettings.Widget id() {
        return HudSettings.Widget.INVENTORY;
    }

    @Override
    public float width(Minecraft mc) {
        return 216F;
    }

    @Override
    public float height(Minecraft mc) {
        return 110F;
    }

    @Override
    public boolean isVisible(Minecraft minecraft) {
        return minecraft.player != null;
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, Minecraft minecraft, float x, float y) {
        int occupied=0;
        if(minecraft.player!=null)for(int i=9;i<36;i++)if(!minecraft.player.getInventory().getItem(i).isEmpty())occupied++;
        FigmaHudSkin.header(graphics,"735",x,y,216,110,"Inventory","imgIconBag",occupied+"/27");
        for(int i=0;i<27;i++) {
            float sx=x+12+(i%9)*22,sy=y+43+(i/9)*22;
            ItemStack stack=minecraft.player==null?ItemStack.EMPTY:minecraft.player.getInventory().getItem(i+9);
            if(stack.isEmpty())FigmaHudSkin.asset(graphics,"735/imgIconX",sx+5,sy+5,6,6);
            else {
                HudDrawing.item(graphics,stack,sx,sy,16);
                if(stack.getCount()>1)FigmaHudSkin.right(graphics,Integer.toString(stack.getCount()),sx+19,sy+14,10,FigmaHudSkin.TEXT);
            }
        }
    }
}
