package ru.veylance.client.gui;
import ru.veylance.client.module.player.ServerHelperModule;

import com.mojang.blaze3d.platform.Window;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class PotionSelectionScreen extends Screen {
    private static final GuiShapeRenderer guiShapeRenderer23;
    private static final float ratio569 = 960.0F;
    private static final float ratio570 = 540.0F;
    private static final float ratio571 = 210.0F;
    private static final float ratio572 = 34.0F;
    private final ServerHelperModule serverHelperModule1;
    private final List entries49;
    private final ItemStack[] itemStackArray2;
    private final float ratio573;
    private final float[] ratioArray37;
    private final float[] ratioArray38;
    private final float[] ratioArray39;
    private final float[] ratioArray40;
    private float ratio574;
    private int count286 = -1;
    private boolean enabled100;
    private long stamp99;

    public PotionSelectionScreen(ServerHelperModule serverHelperModule) {
        super(Component.literal("Potions"));
        this.serverHelperModule1 = serverHelperModule;
        this.entries49 = serverHelperModule.potions();
        int i = this.entries49.size();
        this.itemStackArray2 = new ItemStack[i];

        for (int i2 = 0; i2 < i; i2++) {
            this.itemStackArray2[i2] = ((ServerHelperModule.Entry)this.entries49.get(i2)).icon();
        }

        this.ratio573 = i > 0 ? 360.0F / i : 0.0F;
        this.ratioArray37 = new float[i];
        this.ratioArray38 = new float[i];
        this.ratioArray39 = new float[i];
        this.ratioArray40 = new float[i];
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int i, int i2, float f) {
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        long obj = System.nanoTime();
        float f2 = this.stamp99 == 0L ? 0.016F : Math.min(0.1F, (float)(obj - this.stamp99) / 1.0E9F);
        this.stamp99 = obj;
        this.ratio574 = Math.max(0.0F, Math.min(1.0F, this.ratio574 + (this.enabled100 ? -f2 / 0.16F : f2 / 0.36F)));
        if (this.enabled100 && this.ratio574 == 0.0F) {
            this.minecraft.gui.setScreen(null);
        } else {
            float obj2 = MenuTheme.smooth(this.ratio574);
            graphics.fillGradient(0, 0, graphics.guiWidth(), graphics.guiHeight(), MenuTheme.computeIndex11(329482, 0.32F * obj2), MenuTheme.computeIndex11(329482, 0.5F * obj2));
            MenuTheme.Layout layout2 = MenuTheme.layout(graphics.guiWidth(), graphics.guiHeight());
            MenuTheme.begin(graphics, layout2);
            float f3 = guiShapeRenderer23.opacity();
            this.render88(graphics, f2, this.enabled100 ? -1 : this.computeIndex64(i, i2));
            guiShapeRenderer23.draw41(f3);
            MenuTheme.end(graphics);
        }
    }

    private float angle(int i) {
        return i * this.ratio573;
    }

    private float compute75(int i) {
        return 960.0F + 210.0F * (float)Math.sin(Math.toRadians(this.angle(i)));
    }

    private float interpolate12(int i) {
        return 540.0F - 210.0F * (float)Math.cos(Math.toRadians(this.angle(i)));
    }

    private void render88(GuiGraphicsExtractor graphics, float f, int i) {
        int obj = this.entries49.size();
        LocalPlayer player = this.minecraft.player;
        float f2 = MenuTheme.smooth(Math.min(1.0F, this.ratio574 / 0.5F));

        for (int i2 = 0; i2 <= 120; i2++) {
            double obj2 = Math.toRadians(360.0 * i2 / 120.0);
            float f4 = 960.0F + 210.0F * (float)Math.sin(obj2);
            float f5 = 540.0F - 210.0F * (float)Math.cos(obj2);
            guiShapeRenderer23.render191(graphics, f4 - 1.0F, f5 - 1.0F, 2.0F, 2.0F, 1.0F, MenuTheme.computeIndex11(16777215, 0.12F * f2));
        }

        guiShapeRenderer23.render191(graphics, 959.0F, 531.0F, 2.0F, 18.0F, 1.0F, MenuTheme.computeIndex11(16777215, 0.9F * f2));
        guiShapeRenderer23.render191(graphics, 951.0F, 539.0F, 18.0F, 2.0F, 1.0F, MenuTheme.computeIndex11(16777215, 0.9F * f2));

        for (int i3 = 0; i3 < obj; i3++) {
            this.ratioArray40[i3] = MenuTheme.approach(this.ratioArray40[i3], this.ratio574 > 0.15F + i3 * 0.06F ? 1.0F : 0.0F, f, this.enabled100 ? 18.0F : 11.0F);
            this.ratioArray37[i3] = MenuTheme.approach(this.ratioArray37[i3], i == i3 ? 1.0F : 0.0F, f, 16.0F);
            this.ratioArray38[i3] = MenuTheme.approach(this.ratioArray38[i3], 0.0F, f, 5.0F);
            this.ratioArray39[i3] = MenuTheme.approach(this.ratioArray39[i3], 0.0F, f, 7.0F);
            float f14 = MenuTheme.smooth(this.ratioArray40[i3]);
            float f3 = MenuTheme.smooth(this.ratioArray37[i3]);
            if (!(f14 <= 0.01F)) {
                ServerHelperModule.Entry obj6 = (ServerHelperModule.Entry)this.entries49.get(i3);
                int i4 = 0xFF000000 | obj6.nameColor();
                float f6 = this.compute75(i3) + (float)Math.sin(this.ratioArray39[i3] * 30.0F) * 6.0F * this.ratioArray39[i3];
                float f7 = this.interpolate12(i3) + (1.0F - f14) * 40.0F;
                if (f3 > 0.01F) {
                    float obj3 = f6 - 960.0F;
                    float f8 = f7 - 540.0F;
                    float f9 = (float)Math.hypot(obj3, f8);

                    for (float f10 = 18.0F; f10 < f9 - 50.0F; f10 += 3.0F) {
                        float obj4 = f10 / f9;
                        guiShapeRenderer23.render191(graphics, 960.0F + obj3 * obj4 - 1.0F, 540.0F + f8 * obj4 - 1.0F, 2.0F, 2.0F, 1.0F, MenuTheme.computeIndex11(16777215, 0.7F * f3 * obj4));
                    }
                }

                float obj7 = guiShapeRenderer23.opacity();
                guiShapeRenderer23.draw41(obj7 * f14);
                float f15 = 70.0F + 16.0F * f3;
                float f16 = 18.0F + 4.0F * f3;
                float f17 = f6 - f15 / 2.0F;
                float f18 = f7 - f15 / 2.0F;
                guiShapeRenderer23.render186(graphics, f17 - 10.0F, f18 - 2.0F, f15 + 20.0F, f15 + 24.0F, f16 + 8.0F, MenuTheme.computeIndex11(0, 0.45F), 3);
                guiShapeRenderer23.render191(graphics, f17, f18, f15, f15, f16, MenuTheme.computeIndex11(789517, 0.78F + 0.14F * f3));
                guiShapeRenderer23.render191(graphics, f17, f18, f15, f15, f16, MenuTheme.computeIndex11(i4, 0.06F + 0.1F * f3));
                guiShapeRenderer23.outline(graphics, f17, f18, f15, f15, f16, MenuTheme.mix(MenuTheme.computeIndex11(i4, 0.35F), -419430401, f3), 1.0F + f3);
                if (this.ratioArray38[i3] > 0.01F) {
                    guiShapeRenderer23.render191(graphics, f17, f18, f15, f15, f16, MenuTheme.computeIndex11(-1546916, 0.25F * this.ratioArray38[i3]));
                }

                int obj5 = this.serverHelperModule1.computeIndex140(player, obj6);
                float f11 = 40.0F + 10.0F * f3;
                float f12 = guiShapeRenderer23.opacity();
                if (obj5 == 0) {
                    guiShapeRenderer23.draw41(f12 * 0.35F);
                }

                this.item(graphics, this.itemStackArray2[i3], f6 - f11 * 0.5F, f7 - f11 * 0.5F, f11);
                guiShapeRenderer23.draw41(f12);
                UiDrawing.measure10(graphics, UiDrawing.face18, "×" + obj5, f17 + f15 - 7.0F, f18 + f15 - 10.0F, 11.0F, obj5 == 0 ? -1546916 : -723723);
                String str = String.valueOf(i3 + 1);
                float f13 = UiDrawing.width(UiDrawing.face18, str, 9.5F) + 10.0F;
                guiShapeRenderer23.render191(graphics, f17 + 6.0F, f18 + 6.0F, f13, 16.0F, 5.0F, f3 > 0.5F ? -1 : 452984831);
                UiDrawing.measure8(graphics, UiDrawing.face18, str, f17 + 6.0F + f13 / 2.0F, f18 + 14.0F, 9.5F, f3 > 0.5F ? -16119286 : -6645086);
                UiDrawing.measure8(
                    graphics,
                    f3 > 0.5F ? UiDrawing.face16 : UiDrawing.face15,
                    UiDrawing.resolveLabel5(UiDrawing.face15, obj6.name(), 12.0F, 130.0F),
                    f6,
                    f18 + f15 + 14.0F,
                    12.0F + f3,
                    MenuTheme.mix(MenuTheme.mix(-6645086, i4, 0.6F), i4, f3)
                );
                guiShapeRenderer23.draw41(obj7);
            }
        }
    }

    private void item(GuiGraphicsExtractor graphics, ItemStack stack, float f, float f2, float f3) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(f, f2);
        graphics.pose().scale(f3 / 16.0F, f3 / 16.0F);
        graphics.item(stack, 0, 0);
        graphics.pose().popMatrix();
    }

    private int computeIndex63(float f, float f2) {
        int obj = this.entries49.size();

        for (int i = 0; i < obj; i++) {
            if (Math.abs(f - this.compute75(i)) <= 43.0F && Math.abs(f2 - this.interpolate12(i)) <= 43.0F) {
                return i;
            }
        }

        float obj4 = f - 960.0F;
        float f3 = f2 - 540.0F;
        if (Math.hypot(obj4, f3) < 34.0) {
            return -1;
        }

        double obj2 = Math.toDegrees(Math.atan2(obj4, -f3));
        int i2 = -1;
        double d = Math.max(15.0, this.ratio573 * 0.5);

        for (int i3 = 0; i3 < obj; i3++) {
            double obj3 = Math.abs(((obj2 - this.angle(i3)) % 360.0 + 540.0) % 360.0 - 180.0);
            if (obj3 < d) {
                i2 = i3;
                d = obj3;
            }
        }

        return i2;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean flag) {
        int obj = mouseButtonEvent.button();
        if (!this.enabled100 && KeybindNames.encodeMouseButton(obj) != this.serverHelperModule1.resolveKeyBindSetting6().getKeyCode() && (obj == 1 || obj == 2)) {
            int obj2 = this.computeIndex64(mouseButtonEvent.x(), mouseButtonEvent.y());
            if (obj2 >= 0) {
                this.process83(obj2);
            } else {
                this.onClose();
            }

            return true;
        } else {
            return true;
        }
    }

    @Override
    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        if (!this.enabled100 && d4 != 0.0 && !this.entries49.isEmpty()) {
            int obj = this.computeIndex64(d, d2);
            int i = d4 < 0.0 ? 1 : -1;
            this.count286 = obj < 0 ? (i > 0 ? 0 : this.entries49.size() - 1) : Math.floorMod(obj + i, this.entries49.size());
        }

        return true;
    }

    @Override
    public void mouseMoved(double d, double d2) {
        this.count286 = -1;
    }

    private int computeIndex64(double d, double d2) {
        if (this.count286 >= 0) {
            return this.count286;
        }

        MenuTheme.Layout obj = MenuTheme.layout(this.width, this.height);
        return this.computeIndex63(obj.x(d), obj.y(d2));
    }

    public boolean check36() {
        if (this.enabled100) {
            return false;
        }

        Window window = this.minecraft.getWindow();
        int i = this.computeIndex64(this.minecraft.mouseHandler.getScaledXPos(window), this.minecraft.mouseHandler.getScaledYPos(window));
        if (i < 0) {
            return false;
        }

        this.process83(i);
        return true;
    }

    private void process83(int i) {
        if (!this.enabled100) {
            ServerHelperModule.Entry obj = (ServerHelperModule.Entry)this.entries49.get(i);
            if (this.serverHelperModule1.computeIndex140(this.minecraft.player, obj) != 0 && this.serverHelperModule1.isValid21(this.minecraft, this, obj)) {
                this.enabled100 = true;
            } else {
                this.ratioArray39[i] = 1.0F;
                this.ratioArray38[i] = 1.0F;
            }
        }
    }

    @Override
    public boolean keyPressed(KeyEvent keyEvent) {
        if (keyEvent.key() == this.serverHelperModule1.resolveKeyBindSetting6().getKeyCode()) {
            return true;
        } else if (keyEvent.key() == 41) {
            this.onClose();
            return true;
        } else if (keyEvent.key() >= 30 && keyEvent.key() < 30 + Math.min(9, this.entries49.size())) {
            this.process83(keyEvent.key() - 30);
            return true;
        } else {
            return super.keyPressed(keyEvent);
        }
    }

    @Override
    public void onClose() {
        this.enabled100 = true;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    static {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        guiShapeRenderer23 = instance;
    }
}
