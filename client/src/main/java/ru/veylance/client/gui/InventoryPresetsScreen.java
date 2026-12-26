package ru.veylance.client.gui;
import ru.veylance.client.util.UiComponent2;
import ru.veylance.client.config.ConfigProfileStore;
import ru.veylance.client.hud.HudDrawing;
import ru.veylance.client.util.InlineTextField;
import ru.veylance.client.config.InventoryPreset;
import ru.veylance.client.config.InventoryPresetApplier;
import ru.veylance.client.config.InventoryPresetComparison;
import ru.veylance.client.config.InventoryPresetStore;
import ru.veylance.client.module.player.InventoryPresetsModule;
import ru.veylance.client.hud.NotificationsHudWidget;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class InventoryPresetsScreen extends Screen {
    private static final GuiShapeRenderer guiShapeRenderer21;
    private static final float ratio487 = 400.0F;
    private static final float ratio488 = 200.0F;
    private static final float ratio489 = 1120.0F;
    private static final float ratio490 = 680.0F;
    private static final float ratio491 = 432.0F;
    private static final float ratio492 = 320.0F;
    private static final float ratio493 = 624.0F;
    private static final float ratio494 = 1088.0F;
    private static final float ratio495 = 320.0F;
    private static final float ratio496 = 400.0F;
    private static final float ratio497 = 56.0F;
    private static final float ratio498 = 6.0F;
    private static final float ratio499 = 432.0F;
    private static final float ratio500 = 386.0F;
    private static final float ratio501 = 844.0F;
    private static final float ratio502 = 320.0F;
    private static final float ratio503 = 804.0F;
    private static final float ratio504 = 432.0F;
    private static final float ratio505 = 876.0F;
    private static final float ratio506 = 180.0F;
    private static final float ratio507 = 44.0F;
    private static final float ratio508 = 366.0F;
    private static final float ratio509 = 388.0F;
    private static final float ratio510 = 64.0F;
    private static final float ratio511 = 72.0F;
    private static final float ratio512 = 1458.0F;
    private static final float ratio513 = 1452.0F;
    private static final float ratio514 = 230.0F;
    private static final float ratio515 = 128.0F;
    private static final float ratio516 = 1322.0F;
    private static final int count269 = 24;
    private static final int count270 = -1086613;
    private static final int count271 = -1748141;
    private static final int count272 = -15921388;
    private final InlineTextField inlineTextField21 = new InlineTextField("Название нового пресета", 24, ((Runnable)(() -> { InventoryPresetsScreen.writeValue450(); })));
    private final InlineTextField inlineTextField22 = new InlineTextField("Поиск пресета", 24, ((Runnable)(() -> { InventoryPresetsScreen.writeValue451(); })));
    private final List entries45 = new ArrayList();
    private final List entries46 = new ArrayList();
    private final List entries47 = new ArrayList();
    private long stamp84 = -1L;
    private long stamp85;
    private long stamp86;
    private long stamp87;
    private long stamp88;
    private long stamp89;
    private long stamp90;
    private float ratio517;
    private float ratio518;
    private float ratio519;
    private float ratio520;
    private float ratio521;
    private float ratio522;
    private float ratio523;
    private float ratio524;
    private float ratio525;
    private float ratio526;
    private float ratio527;
    private float ratio528;
    private float ratio529;
    private float ratio530;
    private float ratio531;
    private float ratio532;
    private float ratio533;
    private float ratio534;
    private float ratio535;
    private float ratio536;
    private float ratio537;
    private float ratio538;
    private float ratio539;
    private float ratio540;
    private float ratio541;
    private float ratio542;
    private float ratio543;
    private float ratio544;
    private float ratio545;
    private float ratio546;
    private InventoryPresetsScreen.Row row1;
    private String label238 = "";
    private String label239 = "";
    private String label240 = "";
    private String label243 = "";
    private String label244 = "";
    private String label246 = "";
    private String label247 = "";
    private String label249 = "";
    private String label250 = "";
    private String label251 = "";
    private String label252 = "";
    private String label254 = "";
    private String label255 = "";
    private String label257 = "";
    private long stamp91;
    private int count273;
    private int count274;
    private int count275;
    private InventoryPresetComparison inventoryPresetComparison1;
    private boolean enabled91;
    private boolean enabled92;
    private boolean enabled93;
    private boolean enabled94;
    private boolean enabled95;
    private boolean enabled96;
    private boolean enabled97;

    public InventoryPresetsScreen() {
        super(Component.literal("Inventory presets"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int i, int i2, float f) {
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    private void refresh() {
        InventoryPresetStore obj = InventoryPresetStore.INSTANCE;
        String str = this.inlineTextField22.text.strip().toLowerCase(Locale.ROOT);
        if (obj.revision() != this.stamp84 || !str.equals(this.label239)) {
            this.stamp84 = obj.revision();
            this.label239 = str;
            this.entries45.clear();
            this.entries45.addAll(obj.names());
            this.entries46.clear();

            for (String str2 : (Iterable<String>)(Object)(this.entries45)) {
                if (str.isEmpty() || str2.toLowerCase(Locale.ROOT).contains(str)) {
                    this.entries46.add(str2);
                }
            }

            for (InventoryPresetsScreen.Row row : (Iterable<InventoryPresetsScreen.Row>)(Object)(this.entries47)) {
                row.enabled90 = true;
            }

            for (int i = 0; i < this.entries46.size(); i++) {
                InventoryPresetsScreen.Row obj2 = this.resolveRow((String)this.entries46.get(i));
                if (obj2 == null) {
                    obj2 = new InventoryPresetsScreen.Row((String)this.entries46.get(i));
                    obj2.ratio481 = i * 72.0F;
                    obj2.ratio482 = this.enabled96 ? 0.0F : 1.0F;
                    obj2.ratio484 = obj2.label237.equalsIgnoreCase(obj.active()) ? 1.0F : 0.0F;
                    this.entries47.add(obj2);
                }

                obj2.enabled90 = false;
            }

            this.enabled96 = true;
            if (!this.entries46.contains(this.label243)) {
                this.label243 = "";
            }
        }
    }

    private InventoryPresetsScreen.Row resolveRow(String str) {
        for (InventoryPresetsScreen.Row row : (Iterable<InventoryPresetsScreen.Row>)(Object)(this.entries47)) {
            if (row.label237.equals(str)) {
                return row;
            }
        }

        return null;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        boolean obj = (this.inlineTextField21.focused || this.inlineTextField22.focused) && !this.enabled91;
        if (obj != this.enabled93 && this.minecraft != null && this.minecraft.getWindow() != null && this.minecraft.textInputManager() != null) {
            this.enabled93 = obj;
            this.minecraft.onTextInputFocusChange(this, obj);
        }

        long obj2 = System.nanoTime();
        float f2 = this.stamp85 == 0L ? 0.016F : Math.min(0.1F, (float)(obj2 - this.stamp85) / 1.0E9F);
        this.stamp85 = obj2;
        this.refresh();
        this.ratio517 = Math.max(0.0F, Math.min(1.0F, this.ratio517 + (this.enabled91 ? -f2 / 0.18F : f2 / 0.32F)));
        if (this.enabled91 && this.ratio517 == 0.0F) {
            this.process78();
        } else {
            float obj3 = MenuTheme.smooth(this.ratio517);
            UiComponent2.dim(graphics, 0.85F * obj3);
            MenuTheme.Layout layout2 = MenuTheme.layout(graphics.guiWidth(), graphics.guiHeight());
            MenuTheme.begin(graphics, layout2);
            this.ratio545 = layout2.x(i);
            this.ratio546 = layout2.y(i2);
            if (!this.label243.isEmpty() && System.currentTimeMillis() - this.stamp88 > 3000L) {
                this.label243 = "";
            }

            this.ratio520 = UiDrawing.approach(this.ratio520, this.ratio517 > 0.4F ? 1.0F : 0.0F, f2, 8.0F);
            this.ratio522 = UiDrawing.approach(this.ratio522, this.enabled95 ? 1.0F : 0.0F, f2, 14.0F);
            float f3 = guiShapeRenderer21.opacity();
            guiShapeRenderer21.draw41(f3 * obj3);
            graphics.pose().pushMatrix();
            graphics.pose().translate(960.0F, 540.0F);
            graphics.pose().scale(0.94F + 0.06F * obj3, 0.94F + 0.06F * obj3);
            graphics.pose().translate(-960.0F, -540.0F + (1.0F - obj3) * 14.0F);
            WidgetDrawing.drawPanel(graphics, 400.0F, 200.0F, 1120.0F, 680.0F, 18.0F);
            this.render78(graphics, f2);
            guiShapeRenderer21.render191(graphics, 432.0F, 296.0F, 1056.0F, 1.0F, 0.0F, UiDrawing.white(0.06F));
            InventoryPresetStore inventoryPresetStore = InventoryPresetStore.INSTANCE;
            String str = inventoryPresetStore.active();
            this.list(graphics, f2, str);
            String str2 = this.row1 != null ? this.row1.label237 : str;
            InventoryPreset inventoryPreset = str2.isEmpty() ? null : inventoryPresetStore.get(str2);
            boolean flag = this.enabled94 || inventoryPreset == null;
            InventoryPresetComparison inventoryPresetComparison = flag ? null : InventoryPresetComparison.of(inventoryPreset, this.minecraft);
            InventoryPreset inventoryPreset2 = inventoryPresetStore.activePreset();
            InventoryPresetComparison inventoryPresetComparison2 = inventoryPreset2 == null
                ? null
                : (inventoryPreset2 == inventoryPreset && inventoryPresetComparison != null ? inventoryPresetComparison : InventoryPresetComparison.of(inventoryPreset2, this.minecraft));
            this.preview(graphics, f2, obj2, flag ? null : inventoryPreset, flag ? "" : str2, inventoryPresetComparison);
            this.render82(graphics, inventoryPresetComparison, flag, inventoryPreset == null, obj2);
            this.render79(graphics, f2, obj2);
            this.render74(graphics, f2, str, inventoryPresetComparison2);
            this.render81(graphics, f2);
            graphics.pose().popMatrix();
            guiShapeRenderer21.draw41(f3);
            MenuTheme.end(graphics);
        }
    }

    private void render78(GuiGraphicsExtractor graphics, float f) {
        guiShapeRenderer21.render191(graphics, 432.0F, 226.0F, 44.0F, 44.0F, 12.0F, UiDrawing.accent(0.16F));
        UiDrawing.render37(graphics, "grid", 454.0F, 248.0F, 20.0F, UiDrawing.accent());
        UiDrawing.text(graphics, UiDrawing.face16, "Раскладка инвентаря", 492.0F, 238.0F, 20.0F, UiDrawing.computeIndex47());
        UiDrawing.text(graphics, UiDrawing.face14, "Сохраните, где что лежит, и разложите вещи по местам у любого сундука", 492.0F, 262.0F, 12.5F, MenuTheme.sub());
        this.ratio526 = UiDrawing.approach(this.ratio526, UiDrawing.check20(this.ratio545, this.ratio546, 1452.0F, 230.0F, 36.0F, 36.0F) ? 1.0F : 0.0F, f, 16.0F);
        guiShapeRenderer21.render191(graphics, 1452.0F, 230.0F, 36.0F, 36.0F, 10.0F, UiDrawing.white(0.05F + 0.06F * this.ratio526));
        UiDrawing.render37(graphics, "x", 1470.0F, 248.0F, 14.0F, UiDrawing.mix(MenuTheme.sub(), UiDrawing.computeIndex47(), this.ratio526));
        String str = InventoryPresetStore.INSTANCE.active();
        if (!str.isEmpty()) {
            this.label246 = str;
        }

        this.ratio535 = UiDrawing.approach(this.ratio535, str.isEmpty() ? 0.0F : 1.0F, f, 12.0F);
        if (!(this.ratio535 < 0.01F) && !this.label246.isEmpty()) {
            String obj = UiDrawing.resolveLabel5(UiDrawing.face16, this.label246, 12.0F, 180.0F);
            float f2 = UiDrawing.width(UiDrawing.face15, "Загружен", 12.0F);
            float f3 = UiDrawing.width(UiDrawing.face16, obj, 12.0F);
            float f4 = 24.0F + f2 + 5.0F + f3 + 12.0F;
            this.ratio536 = this.ratio536 <= 0.0F ? f4 : UiDrawing.approach(this.ratio536, f4, f, 14.0F);
            float f5 = UiDrawing.smooth(this.ratio535);
            float f6 = 1440.0F - this.ratio536 + (1.0F - f5) * 10.0F;
            float f7 = guiShapeRenderer21.opacity();
            guiShapeRenderer21.draw41(f7 * f5);
            guiShapeRenderer21.render191(graphics, f6, 234.0F, this.ratio536, 28.0F, 14.0F, UiDrawing.accent(0.14F));
            guiShapeRenderer21.render191(graphics, f6 + 12.0F, 245.0F, 6.0F, 6.0F, 3.0F, UiDrawing.accent());
            ScreenRectangle screenRectangle = guiShapeRenderer21.resolveScreenRectangle2();
            guiShapeRenderer21.render185(graphics, f6, 234.0F, this.ratio536 - 6.0F, 28.0F);
            UiDrawing.text(graphics, UiDrawing.face15, "Загружен", f6 + 24.0F, 248.0F, 12.0F, MenuTheme.sub());
            UiDrawing.measure11(graphics, "invp.chip", UiDrawing.face16, obj, f6 + 24.0F + f2 + 5.0F, 248.0F, 12.0F, UiDrawing.computeIndex47());
            guiShapeRenderer21.draw40(screenRectangle);
            guiShapeRenderer21.draw41(f7);
        }
    }

    private static float compute65(int i) {
        return i == 36 ? 1000.0F : 432.0F + i % 9 * 62.0F;
    }

    private static float compute66(int i) {
        return i >= 9 && i != 36 ? 386.0F + (i / 9 - 1) * 62.0F : 600.0F;
    }

    private void preview(GuiGraphicsExtractor graphics, float f, long l, InventoryPreset inventoryPreset, String str, InventoryPresetComparison inventoryPresetComparison) {
        float obj = UiDrawing.text(graphics, UiDrawing.face16, "Предпросмотр", 432.0F, 335.0F, 14.0F, UiDrawing.computeIndex47());
        if (inventoryPreset != null) {
            this.label247 = str;
        }

        this.ratio541 = UiDrawing.approach(this.ratio541, inventoryPreset != null ? 1.0F : 0.0F, f, 14.0F);
        if (this.ratio541 > 0.01F && !this.label247.isEmpty()) {
            float obj2 = guiShapeRenderer21.opacity();
            guiShapeRenderer21.draw41(obj2 * UiDrawing.smooth(this.ratio541));
            UiDrawing.measure11(
                graphics,
                "invp.preview",
                UiDrawing.face15,
                UiDrawing.resolveLabel5(UiDrawing.face15, this.label247, 12.0F, 412.0F - obj - 30.0F),
                432.0F + obj + 10.0F - (1.0F - this.ratio541) * 6.0F,
                335.0F,
                12.0F,
                MenuTheme.mute()
            );
            guiShapeRenderer21.draw41(obj2);
        }

        this.render80(graphics, f, inventoryPreset != null);
        String str2 = inventoryPreset == null ? "\u0000mine" : str;
        if (!str2.equals(this.label238)) {
            this.label238 = str2;
            this.stamp87 = l;
        }

        float obj3 = (float)(l - this.stamp87) / 1.0E9F;
        UiDrawing.text(graphics, UiDrawing.face15, "Инвентарь", 432.0F, 373.5F, 11.5F, MenuTheme.mute());
        UiDrawing.text(graphics, UiDrawing.face15, "Хотбар", 432.0F, 587.5F, 11.5F, MenuTheme.mute());
        UiDrawing.measure8(graphics, UiDrawing.face15, "2-я рука", compute65(36) + 28.0F, 587.5F, 11.5F, MenuTheme.mute());
        LocalPlayer player2 = this.minecraft.player;

        for (int i = 0; i < 37; i++) {
            ItemStack obj4 = inventoryPreset != null ? inventoryPreset.stack(i, this.minecraft) : InventoryPresetComparison.current(player2, i);
            int i2 = inventoryPresetComparison != null && !obj4.isEmpty() ? inventoryPresetComparison.slotStates[i] : 0;
            boolean flag = i == 36;
            int i3 = flag ? 9 : i % 9;
            int i4 = !flag && i >= 9 ? i / 9 - 1 : 3;
            float f2 = UiDrawing.smooth(Math.max(0.0F, Math.min(1.0F, (obj3 - i3 * 0.014F - i4 * 0.03F) / 0.2F)));
            this.render75(graphics, compute65(i), compute66(i), obj4, i2, f2, flag);
        }

        float obj5 = 684.0F;
        if (inventoryPresetComparison != null) {
            this.inventoryPresetComparison1 = inventoryPresetComparison;
        }

        this.ratio540 = UiDrawing.approach(this.ratio540, inventoryPresetComparison != null ? 1.0F : 0.0F, f, 14.0F);
        float f3 = UiDrawing.smooth(this.ratio540);
        float f4 = guiShapeRenderer21.opacity();
        if (f3 < 0.99F) {
            guiShapeRenderer21.draw41(f4 * (1.0F - f3));
            UiDrawing.text(graphics, UiDrawing.face14, "Так инвентарь выглядит сейчас", 432.0F, obj5 - f3 * 4.0F, 11.5F, MenuTheme.sub());
        }

        if (f3 > 0.01F && this.inventoryPresetComparison1 != null) {
            guiShapeRenderer21.draw41(f4 * f3);
            obj5 += (1.0F - f3) * 4.0F;
            guiShapeRenderer21.render191(graphics, 432.0F, obj5 - 5.0F, 10.0F, 10.0F, 3.0F, UiDrawing.accent(0.18F));
            guiShapeRenderer21.outline(graphics, 432.0F, obj5 - 5.0F, 10.0F, 10.0F, 3.0F, UiDrawing.accent(0.75F), 1.0F);
            float f5 = UiDrawing.text(graphics, UiDrawing.face14, "Лежит не на своём месте", 450.0F, obj5, 11.5F, MenuTheme.sub());
            float f6 = 450.0F + f5 + 20.0F;
            guiShapeRenderer21.render191(graphics, f6, obj5 - 5.0F, 10.0F, 10.0F, 3.0F, UiDrawing.blendColor3(-1086613, 0.08F));
            render76(graphics, f6, obj5 - 5.0F, 10.0F, 10.0F, UiDrawing.blendColor3(-1086613, 0.7F), 2.0F, 2.0F);
            UiDrawing.text(graphics, UiDrawing.face14, "Нет в инвентаре", f6 + 18.0F, obj5, 11.5F, MenuTheme.sub());
            float f7 = UiDrawing.measure10(graphics, UiDrawing.face14, "из " + this.inventoryPresetComparison1.requestedSlots + " на своих местах", 1056.0F, obj5, 11.5F, MenuTheme.sub());
            UiDrawing.measure10(graphics, UiDrawing.face20, Integer.toString(this.inventoryPresetComparison1.matchingItemSlots), 1056.0F - f7 - 5.0F, obj5, 11.5F, UiDrawing.computeIndex47());
        }

        guiShapeRenderer21.draw41(f4);
    }

    private void render80(GuiGraphicsExtractor graphics, float f, boolean flag) {
        boolean obj = this.enabled94 || !flag;
        this.ratio521 = UiDrawing.approach(this.ratio521, obj ? 1.0F : 0.0F, f, 16.0F);
        guiShapeRenderer21.render191(graphics, 844.0F, 320.0F, 212.0F, 30.0F, 9.0F, UiDrawing.white(0.04F));
        float f2 = UiDrawing.smooth(this.ratio521);
        guiShapeRenderer21.render191(graphics, 847.0F + 86.0F * f2, 323.0F, 84.0F + 36.0F * f2, 24.0F, 7.0F, UiDrawing.accent(0.18F));
        this.ratio523 = UiDrawing.approach(this.ratio523, flag ? 1.0F : 0.0F, f, 14.0F);
        int i = UiDrawing.mix(MenuTheme.mute(), UiDrawing.mix(UiDrawing.computeIndex47(), MenuTheme.sub(), f2), this.ratio523);
        UiDrawing.measure8(graphics, UiDrawing.face15, "Пресет", 889.0F, 335.0F, 12.0F, i);
        UiDrawing.measure8(graphics, UiDrawing.face15, "Мой инвентарь", 993.0F, 335.0F, 12.0F, UiDrawing.mix(MenuTheme.sub(), UiDrawing.computeIndex47(), f2));
    }

    private void render75(GuiGraphicsExtractor graphics, float f, float f2, ItemStack stack, int i, float f3, boolean flag) {
        float obj = guiShapeRenderer21.opacity();
        float f4 = (1.0F - f3) * 3.0F;
        guiShapeRenderer21.draw41(obj * (0.25F + 0.75F * f3));
        float f5 = f2 + f4;
        int i2 = i == 3
            ? UiDrawing.blendColor3(-1086613, 0.06F)
            : (i == 2 ? UiDrawing.accent(0.13F) : (!stack.isEmpty() ? UiDrawing.white(0.045F) : UiDrawing.white(flag ? 0.03F : 0.022F)));
        guiShapeRenderer21.render191(graphics, f, f5, 56.0F, 56.0F, 10.0F, i2);
        if (i == 2) {
            guiShapeRenderer21.outline(graphics, f, f5, 56.0F, 56.0F, 10.0F, UiDrawing.accent(0.65F), 1.0F);
        }

        if (stack.isEmpty() && flag) {
            UiDrawing.render37(graphics, "shield", f + 28.0F, f5 + 28.0F, 18.0F, UiDrawing.white(0.12F));
        }

        if (!stack.isEmpty() && f3 > 0.05F) {
            float obj2 = 36.0F * (0.8F + 0.2F * f3);
            HudDrawing.item(graphics, stack, f + (56.0F - obj2) / 2.0F, f5 + (56.0F - obj2) / 2.0F, obj2);
            if (i == 3) {
                guiShapeRenderer21.render191(graphics, f + 1.0F, f5 + 1.0F, 54.0F, 54.0F, 9.0F, UiDrawing.blendColor3(-15921388, 0.68F));
                guiShapeRenderer21.render191(graphics, f + 1.0F, f5 + 1.0F, 54.0F, 54.0F, 9.0F, UiDrawing.blendColor3(-1086613, 0.05F));
            }

            if (stack.getCount() > 1) {
                String obj3 = Integer.toString(stack.getCount());
                UiDrawing.measure10(graphics, UiDrawing.face20, obj3, f + 56.0F - 3.0F, f5 + 56.0F - 10.0F, 11.0F, -1275068416);
                UiDrawing.measure10(graphics, UiDrawing.face20, obj3, f + 56.0F - 4.0F, f5 + 56.0F - 11.0F, 11.0F, i == 3 ? MenuTheme.sub() : -1);
            }

            if (i == 2) {
                guiShapeRenderer21.render191(graphics, f + 56.0F - 11.0F, f5 + 5.0F, 6.0F, 6.0F, 3.0F, UiDrawing.accent());
            }
        }

        if (i == 3) {
            render76(graphics, f, f5, 56.0F, 56.0F, UiDrawing.blendColor3(-1086613, 0.6F), 4.0F, 3.0F);
        }

        guiShapeRenderer21.draw41(obj);
    }

    private static void render76(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, int i, float f5, float f6) {
        float obj = Math.min(f3, f4) > 20.0F ? 8.0F : 1.0F;
        float f7 = f + obj;

        while (f7 < f + f3 - obj) {
            float obj2 = Math.min(f5, f + f3 - obj - f7);
            guiShapeRenderer21.render191(graphics, f7, f2, obj2, 1.0F, 0.0F, i);
            guiShapeRenderer21.render191(graphics, f7, f2 + f4 - 1.0F, obj2, 1.0F, 0.0F, i);
            f7 += f5 + f6;
        }

        for (float f8 = f2 + obj; f8 < f2 + f4 - obj; f8 += f5 + f6) {
            float obj3 = Math.min(f5, f2 + f4 - obj - f8);
            guiShapeRenderer21.render191(graphics, f, f8, 1.0F, obj3, 0.0F, i);
            guiShapeRenderer21.render191(graphics, f + f3 - 1.0F, f8, 1.0F, obj3, 0.0F, i);
        }
    }

    private void render82(GuiGraphicsExtractor graphics, InventoryPresetComparison inventoryPresetComparison, boolean flag, boolean flag2, long l) {
        guiShapeRenderer21.render191(graphics, 432.0F, 708.0F, 624.0F, 72.0F, 12.0F, UiDrawing.white(0.03F));
        int i = UiDrawing.accent();
        String str;
        String str2;
        String str3;
        if (flag && this.entries45.isEmpty()) {
            str = "save";
            str2 = "Пресетов пока нет";
            str3 = "Разложите инвентарь как удобно и сохраните его ниже";
        } else if (flag) {
            str = "box";
            str2 = "Ваш инвентарь сейчас";
            str3 = flag2
                ? "Загрузите пресет справа или сохраните этот инвентарь как новый"
                : "Сохраните его как пресет, чтобы потом разложить так же у любого сундука";
        } else if (inventoryPresetComparison.misplacedItemSlots == 0 && inventoryPresetComparison.unmatchedItemSlots == 0) {
            str = "check";
            i = UiDrawing.computeIndex29();
            str2 = "Всё уже на своих местах";
            str3 = "Раскладывать нечего: инвентарь совпадает с пресетом";
        } else {
            str = "refresh";
            str2 = (
                    inventoryPresetComparison.misplacedItemSlots > 0
                        ? inventoryPresetComparison.misplacedItemSlots + " " + resolveLabel18(inventoryPresetComparison.misplacedItemSlots, "предмет", "предмета", "предметов") + " переложит"
                        : "Перекладывать нечего"
                )
                + (inventoryPresetComparison.unmatchedItemSlots > 0 ? ", " + inventoryPresetComparison.unmatchedItemSlots + " не хватает" : "");
            str3 = inventoryPresetComparison.unmatchedItemSlots > 0
                ? "Чего нет в инвентаре, раскладка пропустит: доберите из сундука, и оно встанет на место"
                : "Нажмите «Разложить сейчас» или кнопку у сундука";
        }

        if (!str2.equals(this.label250) || !str3.equals(this.label251) || !str.equals(this.label249) || i != this.count274) {
            if (!this.label250.isEmpty()) {
                this.label252 = this.label249;
                this.label254 = this.label250;
                this.label255 = this.label251;
                this.count275 = this.count274;
                this.stamp90 = l;
            }

            this.label249 = str;
            this.label250 = str2;
            this.label251 = str3;
            this.count274 = i;
        }

        float obj = this.label254.isEmpty() ? 1.0F : UiDrawing.smooth(Math.min(1.0F, (float)(l - this.stamp90) / 3.4E8F));
        if (obj >= 1.0F) {
            this.label254 = "";
        }

        guiShapeRenderer21.render191(graphics, 448.0F, 724.0F, 40.0F, 40.0F, 10.0F, UiDrawing.blendColor3(obj >= 1.0F ? i : UiDrawing.mix(this.count275, i, obj), 0.14F));
        ScreenRectangle screenRectangle = guiShapeRenderer21.resolveScreenRectangle2();
        guiShapeRenderer21.render185(graphics, 432.0F, 708.0F, 624.0F, 72.0F);
        float f = guiShapeRenderer21.opacity();
        if (obj < 1.0F) {
            guiShapeRenderer21.draw41(f * (1.0F - obj));
            this.render83(graphics, 708.0F - 8.0F * obj, this.label252, this.label254, this.label255, this.count275);
            guiShapeRenderer21.draw41(f * obj);
        }

        this.render83(graphics, 708.0F + 8.0F * (1.0F - obj), str, str2, str3, i);
        guiShapeRenderer21.draw41(f);
        guiShapeRenderer21.draw40(screenRectangle);
    }

    private void render83(GuiGraphicsExtractor graphics, float f, String str, String str2, String str3, int i) {
        UiDrawing.render37(graphics, str, 468.0F, f + 36.0F, 16.0F, i);
        UiDrawing.text(graphics, UiDrawing.face16, str2, 502.0F, f + 26.0F, 13.0F, UiDrawing.computeIndex47());
        UiDrawing.text(graphics, UiDrawing.face14, UiDrawing.resolveLabel5(UiDrawing.face14, str3, 11.5F, 534.0F), 502.0F, f + 46.0F, 11.5F, MenuTheme.sub());
    }

    private void render79(GuiGraphicsExtractor graphics, float f, long l) {
        this.ratio528 = UiDrawing.approach(this.ratio528, UiDrawing.check20(this.ratio545, this.ratio546, 432.0F, 804.0F, 432.0F, 44.0F) ? 1.0F : 0.0F, f, 16.0F);
        guiShapeRenderer21.render191(graphics, 432.0F, 804.0F, 432.0F, 44.0F, 11.0F, UiDrawing.white(0.04F + 0.02F * this.ratio528));
        if (this.inlineTextField21.focused) {
            guiShapeRenderer21.outline(graphics, 432.0F, 804.0F, 432.0F, 44.0F, 11.0F, UiDrawing.accent(0.6F), 1.0F);
        }

        float obj = UiDrawing.width(UiDrawing.face18, "Enter", 10.5F) + 14.0F;
        float f2 = 852.0F - obj;
        this.inlineTextField21.draw(graphics, 448.0F, 826.0F, f2 - 432.0F - 28.0F, 12.5F, UiDrawing.computeIndex47(), MenuTheme.mute(), f, l);
        guiShapeRenderer21.render191(graphics, f2, 816.0F, obj, 20.0F, 6.0F, UiDrawing.white(0.05F));
        UiDrawing.measure8(graphics, UiDrawing.face18, "Enter", f2 + obj / 2.0F, 826.0F, 10.5F, MenuTheme.mute());
        this.ratio524 = UiDrawing.approach(this.ratio524, UiDrawing.check20(this.ratio545, this.ratio546, 876.0F, 804.0F, 180.0F, 44.0F) ? 1.0F : 0.0F, f, 16.0F);
        this.ratio530 = UiDrawing.approach(this.ratio530, 0.0F, f, 5.0F);
        guiShapeRenderer21.render191(graphics, 876.0F, 804.0F, 180.0F, 44.0F, 11.0F, UiDrawing.mix(UiDrawing.accent(0.9F), UiDrawing.accent(1.0F), this.ratio524));
        if (this.ratio530 > 0.01F) {
            guiShapeRenderer21.render191(graphics, 876.0F, 804.0F, 180.0F, 44.0F, 11.0F, UiDrawing.white(0.22F * this.ratio530));
        }

        String obj2 = System.currentTimeMillis() - this.stamp89 < 1400L ? "Сохранено" : "Сохранить пресет";
        if (this.ratio531 <= 0.0F) {
            this.ratio531 = UiDrawing.width(UiDrawing.face16, obj2, 12.5F);
        }

        this.ratio531 = UiDrawing.measure11(graphics, "invp.save", UiDrawing.face16, obj2, 876.0F + (180.0F - this.ratio531) / 2.0F, 826.0F, 12.5F, UiDrawing.computeIndex36());
    }

    private float compute68(InventoryPresetsScreen.Row row) {
        return 366.0F + row.ratio481 - this.ratio518;
    }

    private static float[] compute67(float f, float f2) {
        float obj = 30.0F + 50.0F * f2;
        float f3 = 1476.0F - obj;
        float f4 = 30.0F * (1.0F - f2);
        float f5 = f3 - 6.0F * (1.0F - f2) - f4;
        float f6 = 30.0F * (1.0F - f2);
        float f7 = f5 - 6.0F * (1.0F - f2) - f6;
        float f8 = 88.0F - 18.0F * f;
        float f9 = f7 - 6.0F - f8;
        return new float[]{f9, f5, f3, f8, f4, obj, f7, f6};
    }

    private void list(GuiGraphicsExtractor graphics, float f, String str) {
        InventoryPresetStore obj = InventoryPresetStore.INSTANCE;
        float f2 = Math.max(0.0F, this.entries46.size() * 72.0F - 8.0F);
        this.ratio519 = Math.max(0.0F, Math.min(this.ratio519, Math.max(0.0F, f2 - 388.0F)));
        if (!this.label244.isEmpty()) {
            int obj2 = this.entries46.indexOf(this.label244);
            if (obj2 >= 0) {
                float obj3 = obj2 * 72.0F;
                if (obj3 < this.ratio519) {
                    this.ratio519 = obj3;
                } else if (obj3 + 64.0F > this.ratio519 + 388.0F) {
                    this.ratio519 = obj3 + 64.0F - 388.0F;
                }

                InventoryPresetsScreen.Row obj4 = this.resolveRow(this.label244);
                if (obj4 != null) {
                    obj4.ratio486 = 1.0F;
                }
            }

            this.label244 = "";
        }

        this.ratio518 = UiDrawing.approach(this.ratio518, this.ratio519, f, 18.0F);
        this.ratio538 = UiDrawing.approach(this.ratio538, f2, f, 12.0F);
        this.ratio539 = UiDrawing.approach(this.ratio539, f2 > 388.0F ? 1.0F : 0.0F, f, 12.0F);
        float f5 = UiDrawing.smooth(this.ratio522);
        if (f5 < 0.99F) {
            float obj6 = guiShapeRenderer21.opacity();
            guiShapeRenderer21.draw41(obj6 * (1.0F - f5));
            float f7 = UiDrawing.text(graphics, UiDrawing.face16, "Пресеты", 1088.0F, 335.0F, 14.0F, UiDrawing.computeIndex47());
            UiDrawing.measure11(graphics, "invp.count", UiDrawing.face18, Integer.toString(this.entries45.size()), 1088.0F + f7 + 8.0F, 335.0F, 12.0F, MenuTheme.mute());
            guiShapeRenderer21.draw41(obj6);
        }

        if (f5 > 0.01F) {
            float obj7 = guiShapeRenderer21.opacity();
            guiShapeRenderer21.draw41(obj7 * f5);
            float f8 = 362.0F * (0.6F + 0.4F * f5);
            guiShapeRenderer21.render191(graphics, 1450.0F - f8, 320.0F, f8, 30.0F, 9.0F, UiDrawing.white(0.04F));
            if (this.inlineTextField22.focused) {
                guiShapeRenderer21.outline(graphics, 1450.0F - f8, 320.0F, f8, 30.0F, 9.0F, UiDrawing.accent(0.5F), 1.0F);
            }

            this.inlineTextField22.draw(graphics, 1450.0F - f8 + 12.0F, 335.0F, f8 - 24.0F, 12.0F, UiDrawing.computeIndex47(), MenuTheme.mute(), f, System.nanoTime());
            guiShapeRenderer21.draw41(obj7);
        }

        this.ratio527 = UiDrawing.approach(this.ratio527, UiDrawing.check20(this.ratio545, this.ratio546, 1458.0F, 320.0F, 30.0F, 30.0F) ? 1.0F : 0.0F, f, 16.0F);
        guiShapeRenderer21.render191(graphics, 1458.0F, 320.0F, 30.0F, 30.0F, 9.0F, UiDrawing.white(0.05F + 0.06F * this.ratio527));
        UiDrawing.render37(graphics, this.enabled95 ? "x" : "search", 1473.0F, 335.0F, 14.0F, UiDrawing.mix(MenuTheme.sub(), UiDrawing.computeIndex47(), this.ratio527));
        if (f5 < 0.99F) {
            this.ratio529 = UiDrawing.approach(this.ratio529, !this.enabled95 && UiDrawing.check20(this.ratio545, this.ratio546, 1322.0F, 320.0F, 128.0F, 30.0F) ? 1.0F : 0.0F, f, 16.0F);
            float f6 = guiShapeRenderer21.opacity();
            guiShapeRenderer21.draw41(f6 * (1.0F - f5));
            guiShapeRenderer21.render191(graphics, 1322.0F, 320.0F, 128.0F, 30.0F, 9.0F, UiDrawing.white(0.05F + 0.06F * this.ratio529));
            int i = UiDrawing.mix(MenuTheme.sub(), UiDrawing.computeIndex47(), this.ratio529);
            UiDrawing.render37(graphics, "download", 1341.0F, 335.0F, 13.0F, i);
            UiDrawing.text(graphics, UiDrawing.face15, "Вставить код", 1355.0F, 335.0F, 12.0F, i);
            guiShapeRenderer21.draw41(f6);
        }

        for (InventoryPresetsScreen.Row row : (Iterable<InventoryPresetsScreen.Row>)(Object)(this.entries47)) {
            int obj5 = row.enabled90 ? -1 : this.entries46.indexOf(row.label237);
            if (obj5 >= 0) {
                row.ratio481 = UiDrawing.approach(row.ratio481, obj5 * 72.0F, f, 14.0F);
            }

            row.ratio482 = UiDrawing.approach(row.ratio482, row.enabled90 ? 0.0F : 1.0F, f, row.enabled90 ? 16.0F : 10.0F);
            if (!row.enabled90) {
                row.ratio484 = UiDrawing.approach(row.ratio484, row.label237.equalsIgnoreCase(str) ? 1.0F : 0.0F, f, 14.0F);
                InventoryPreset inventoryPreset = obj.get(row.label237);
                if (inventoryPreset != null) {
                    row.inventoryPreset1 = inventoryPreset;
                }
            }

            row.ratio485 = UiDrawing.approach(row.ratio485, row.label237.equals(this.label243) ? 1.0F : 0.0F, f, 16.0F);
            row.ratio486 = UiDrawing.approach(row.ratio486, 0.0F, f, 2.4F);
        }

        this.entries47.removeIf(((Predicate)((_p0) -> InventoryPresetsScreen.readValue637((InventoryPresetsScreen.Row)_p0))));
        boolean flag = UiDrawing.check20(this.ratio545, this.ratio546, 1088.0F, 366.0F, 400.0F, 388.0F);
        this.row1 = null;
        guiShapeRenderer21.render184(graphics, 1084.0F, 366.0F, 408.0F, 388.0F);
        if (this.entries46.isEmpty()) {
            this.enabled97 = !this.entries45.isEmpty();
        }

        this.ratio537 = UiDrawing.approach(this.ratio537, this.entries46.isEmpty() ? 1.0F : 0.0F, f, 10.0F);
        if (this.ratio537 > 0.01F) {
            float obj8 = UiDrawing.smooth(this.ratio537);
            float f9 = guiShapeRenderer21.opacity();
            float f10 = (1.0F - obj8) * 8.0F;
            guiShapeRenderer21.draw41(f9 * obj8);
            float f3 = 560.0F + f10;
            UiDrawing.render37(graphics, this.enabled97 ? "search" : "folder", 1288.0F, f3 - 30.0F, 28.0F, UiDrawing.white(0.14F));
            UiDrawing.measure8(graphics, UiDrawing.face15, this.enabled97 ? "Ничего не нашлось" : "Пресетов пока нет", 1288.0F, f3 + 6.0F, 13.0F, MenuTheme.sub());
            UiDrawing.measure8(
                graphics,
                UiDrawing.face14,
                this.enabled97 ? "Попробуйте другое название" : "Сохраните свой инвентарь или вставьте код друга",
                1288.0F,
                f3 + 26.0F,
                11.5F,
                MenuTheme.mute()
            );
            guiShapeRenderer21.draw41(f9);
        }

        float obj9 = UiDrawing.smooth(this.ratio520);

        for (InventoryPresetsScreen.Row row2 : (Iterable<InventoryPresetsScreen.Row>)(Object)(this.entries47)) {
            if (row2.enabled90) {
                this.render77(graphics, f, row2, -1, flag, obj9);
            }
        }

        for (InventoryPresetsScreen.Row row3 : (Iterable<InventoryPresetsScreen.Row>)(Object)(this.entries47)) {
            if (!row3.enabled90) {
                this.render77(graphics, f, row3, this.entries46.indexOf(row3.label237), flag, obj9);
            }
        }

        guiShapeRenderer21.draw37();
        if (this.ratio539 > 0.01F && this.ratio538 > 388.0F) {
            float obj10 = guiShapeRenderer21.opacity();
            guiShapeRenderer21.draw41(obj10 * this.ratio539);
            float f11 = Math.max(24.0F, 150544.0F / this.ratio538);
            float f4 = Math.max(0.0F, Math.min(1.0F, this.ratio518 / (this.ratio538 - 388.0F)));
            guiShapeRenderer21.render191(graphics, 1496.0F, 366.0F, 2.0F, 388.0F, 1.0F, UiDrawing.white(0.06F));
            guiShapeRenderer21.render191(graphics, 1496.0F, 366.0F + (388.0F - f11) * f4, 2.0F, f11, 1.0F, UiDrawing.white(0.25F));
            guiShapeRenderer21.draw41(obj10);
        }

        String obj11 = str.isEmpty() ? "Загрузите пресет, и у сундуков появится кнопка «Разложить»" : "У сундуков и шалкеров появится кнопка «Разложить»";
        UiDrawing.icon(graphics, "box", 1088.0F, 768.0F, 14.0F, MenuTheme.mute());
        UiDrawing.measure11(graphics, "invp.hint", UiDrawing.face14, obj11, 1110.0F, 775.0F, 11.5F, MenuTheme.mute());
    }

    private void render77(GuiGraphicsExtractor graphics, float f, InventoryPresetsScreen.Row row, int i, boolean flag, float f2) {
        float obj = this.compute68(row);
        if (!(obj + 64.0F < 366.0F) && !(obj > 754.0F)) {
            float obj2 = Math.max(0.0F, Math.min(1.0F, f2 * (this.entries46.size() + 2) - Math.max(0, i)));
            float f3 = UiDrawing.smooth(row.ratio482);
            float f4 = f3 * obj2;
            if (!(f4 < 0.01F)) {
                boolean obj3 = !row.enabled90 && row.ratio482 > 0.6F && flag && UiDrawing.check20(this.ratio545, this.ratio546, 1088.0F, obj, 400.0F, 64.0F);
                if (obj3) {
                    this.row1 = row;
                }

                row.ratio483 = UiDrawing.approach(row.ratio483, obj3 ? 1.0F : 0.0F, f, 16.0F);
                float f5 = row.ratio483;
                float f6 = UiDrawing.smooth(row.ratio484);
                float f7 = UiDrawing.smooth(row.ratio485);
                float f8 = guiShapeRenderer21.opacity();
                guiShapeRenderer21.draw41(f8 * f4);
                float f9 = obj + (1.0F - obj2) * 10.0F;
                float f10 = 0.94F + 0.06F * f3;
                float f11 = f9 + 32.0F;
                graphics.pose().pushMatrix();
                graphics.pose().translate(1288.0F, f11);
                graphics.pose().scale(f10, f10);
                graphics.pose().translate(-1288.0F + (row.enabled90 ? -(1.0F - f3) * 14.0F : 0.0F), -f11);
                guiShapeRenderer21.render191(graphics, 1088.0F, f9, 400.0F, 64.0F, 14.0F, UiDrawing.white(0.03F + 0.025F * f5));
                if (f6 > 0.01F) {
                    guiShapeRenderer21.render191(graphics, 1088.0F, f9, 400.0F, 64.0F, 14.0F, UiDrawing.accent(0.1F * f6));
                }

                if (row.ratio486 > 0.01F) {
                    guiShapeRenderer21.render191(graphics, 1088.0F, f9, 400.0F, 64.0F, 14.0F, UiDrawing.accent(0.16F * row.ratio486));
                }

                InventoryPreset obj4 = row.inventoryPreset1;
                this.render84(graphics, 1100.0F, f9 + 12.0F, obj4, f6, f5);
                float[] floats = compute67(f6, f7);
                float f12 = floats[0] - 1088.0F - 72.0F;
                UiDrawing.text(graphics, UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, row.label237, 13.5F, f12), 1152.0F, f9 + 22.0F, 13.5F, UiDrawing.computeIndex47());
                String str = obj4 == null ? "" : obj4.count() + " предм.";
                float f13 = guiShapeRenderer21.opacity();
                if (f6 < 0.99F) {
                    guiShapeRenderer21.draw41(f13 * (1.0F - f6));
                    String str2 = obj4 == null ? "" : str + " · " + resolveLabel19(obj4.savedAtMillis());
                    UiDrawing.text(graphics, UiDrawing.face14, UiDrawing.resolveLabel5(UiDrawing.face14, str2, 11.5F, f12), 1152.0F, f9 + 41.0F, 11.5F, MenuTheme.mute());
                }

                if (f6 > 0.01F) {
                    guiShapeRenderer21.draw41(f13 * f6);
                    UiDrawing.text(
                        graphics, UiDrawing.face14, UiDrawing.resolveLabel5(UiDrawing.face14, "Загружен · " + str, 11.5F, f12), 1152.0F, f9 + 41.0F, 11.5F, UiDrawing.accent()
                    );
                }

                guiShapeRenderer21.draw41(f13);
                boolean flag4 = obj3 && UiDrawing.check20(this.ratio545, this.ratio546, floats[0], f9 + 17.0F, floats[3], 30.0F);
                int i2 = UiDrawing.accent(flag4 ? 0.32F : 0.14F + 0.1F * f5);
                int i3 = UiDrawing.white(flag4 ? 0.12F : 0.07F);
                guiShapeRenderer21.render191(graphics, floats[0], f9 + 17.0F, floats[3], 30.0F, 8.0F, UiDrawing.mix(i2, i3, f6));
                if (f6 < 0.99F) {
                    guiShapeRenderer21.draw41(f13 * (1.0F - f6));
                    UiDrawing.measure8(graphics, UiDrawing.face15, "Загрузить", floats[0] + floats[3] / 2.0F, f9 + 32.0F, 12.0F, UiDrawing.computeIndex47());
                }

                if (f6 > 0.01F) {
                    guiShapeRenderer21.draw41(f13 * f6);
                    UiDrawing.measure8(graphics, UiDrawing.face15, "Снять", floats[0] + floats[3] / 2.0F, f9 + 32.0F, 12.0F, flag4 ? UiDrawing.computeIndex47() : MenuTheme.sub());
                }

                guiShapeRenderer21.draw41(f13);
                float f14 = Math.max(f6, f5);
                if (floats[7] > 0.5F) {
                    float obj5 = floats[7] / 30.0F;
                    boolean flag2 = obj3 && f7 < 0.5F && UiDrawing.check20(this.ratio545, this.ratio546, floats[6], f9 + 17.0F, floats[7], 30.0F);
                    boolean flag3 = row.label237.equals(this.label257) && System.currentTimeMillis() - this.stamp91 < 1400L;
                    guiShapeRenderer21.draw41(f13 * obj5);
                    guiShapeRenderer21.render191(
                        graphics,
                        floats[6],
                        f9 + 17.0F,
                        floats[7],
                        30.0F,
                        Math.min(8.0F, floats[7] / 2.0F),
                        flag3 ? UiDrawing.blendColor3(UiDrawing.computeIndex29(), 0.16F) : UiDrawing.white(flag2 ? 0.12F : 0.05F * f14)
                    );
                    UiDrawing.render37(
                        graphics,
                        flag3 ? "check" : "share",
                        floats[6] + floats[7] / 2.0F,
                        f9 + 32.0F,
                        14.0F * obj5,
                        flag3 ? UiDrawing.computeIndex29() : (flag2 ? UiDrawing.computeIndex47() : UiDrawing.mix(UiDrawing.blendColor3(MenuTheme.mute(), 0.7F), MenuTheme.sub(), f14))
                    );
                    guiShapeRenderer21.draw41(f13);
                }

                if (floats[4] > 0.5F) {
                    float obj6 = floats[4] / 30.0F;
                    boolean flag5 = obj3 && f7 < 0.5F && UiDrawing.check20(this.ratio545, this.ratio546, floats[1], f9 + 17.0F, floats[4], 30.0F);
                    guiShapeRenderer21.draw41(f13 * obj6);
                    guiShapeRenderer21.render191(graphics, floats[1], f9 + 17.0F, floats[4], 30.0F, Math.min(8.0F, floats[4] / 2.0F), UiDrawing.white(flag5 ? 0.12F : 0.05F * f14));
                    UiDrawing.render37(
                        graphics,
                        "refresh",
                        floats[1] + floats[4] / 2.0F,
                        f9 + 32.0F,
                        14.0F * obj6,
                        flag5 ? UiDrawing.computeIndex47() : UiDrawing.mix(UiDrawing.blendColor3(MenuTheme.mute(), 0.7F), MenuTheme.sub(), f14)
                    );
                    guiShapeRenderer21.draw41(f13);
                }

                boolean obj7 = obj3 && UiDrawing.check20(this.ratio545, this.ratio546, floats[2], f9 + 17.0F, floats[5], 30.0F);
                int i4 = obj7 ? UiDrawing.blendColor3(-1748141, 0.16F) : UiDrawing.white(0.05F * f14);
                guiShapeRenderer21.render191(graphics, floats[2], f9 + 17.0F, floats[5], 30.0F, 8.0F, UiDrawing.mix(i4, UiDrawing.blendColor3(-1748141, obj7 ? 0.28F : 0.16F), f7));
                if (f7 < 0.99F) {
                    guiShapeRenderer21.draw41(f13 * (1.0F - f7));
                    UiDrawing.render37(
                        graphics,
                        "trash",
                        floats[2] + floats[5] / 2.0F,
                        f9 + 32.0F,
                        13.0F,
                        obj7 ? -1086613 : UiDrawing.mix(UiDrawing.blendColor3(MenuTheme.mute(), 0.7F), MenuTheme.sub(), f14)
                    );
                }

                if (f7 > 0.01F) {
                    guiShapeRenderer21.draw41(f13 * f7);
                    UiDrawing.measure8(graphics, UiDrawing.face15, "Удалить?", floats[2] + floats[5] / 2.0F, f9 + 32.0F, 12.0F, -1086613);
                }

                guiShapeRenderer21.draw41(f8);
                graphics.pose().popMatrix();
            }
        }
    }

    private void render84(GuiGraphicsExtractor graphics, float f, float f2, InventoryPreset inventoryPreset, float f3, float f4) {
        guiShapeRenderer21.render191(graphics, f, f2, 40.0F, 40.0F, 10.0F, UiDrawing.mix(UiDrawing.white(0.05F + 0.02F * f4), UiDrawing.accent(0.16F), f3));
        ItemStack[] stackArr = inventoryPreset == null ? new ItemStack[0] : this.resolveItemStack(inventoryPreset);
        if (stackArr.length == 0) {
            UiDrawing.render37(graphics, "box", f + 20.0F, f2 + 20.0F, 16.0F, UiDrawing.white(0.5F));
        } else if (stackArr.length == 1) {
            HudDrawing.item(graphics, stackArr[0], f + 7.0F, f2 + 7.0F, 26.0F);
        } else {
            float obj = 1.5F * f4;
            HudDrawing.item(graphics, stackArr[1], f + 17.0F + obj, f2 + 4.0F - obj, 20.0F);
            HudDrawing.item(graphics, stackArr[0], f + 4.0F - obj, f2 + 13.0F + obj, 24.0F);
        }

        if (f3 > 0.01F) {
            float obj2 = 0.4F + 0.6F * f3;
            float f5 = f + 36.5F;
            float f6 = f2 + 3.5F;
            float f7 = guiShapeRenderer21.opacity();
            guiShapeRenderer21.draw41(f7 * f3);
            guiShapeRenderer21.render191(graphics, f5 - 8.5F * obj2, f6 - 8.5F * obj2, 17.0F * obj2, 17.0F * obj2, 8.5F * obj2, -15921388);
            guiShapeRenderer21.render191(graphics, f5 - 7.5F * obj2, f6 - 7.5F * obj2, 15.0F * obj2, 15.0F * obj2, 7.5F * obj2, UiDrawing.accent());
            UiDrawing.render37(graphics, "check", f5, f6, 8.0F * obj2, UiDrawing.computeIndex36());
            guiShapeRenderer21.draw41(f7);
        }
    }

    private ItemStack[] resolveItemStack(InventoryPreset inventoryPreset) {
        ArrayList obj = new ArrayList();

        for (int i = 0; i < 37 && obj.size() < 2; i++) {
            ItemStack obj2 = inventoryPreset.stack(i, this.minecraft);
            if (!obj2.isEmpty()) {
                boolean obj3 = false;

                for (ItemStack stack2 : (Iterable<ItemStack>)(Object)(obj)) {
                    obj3 |= ItemStack.isSameItem(stack2, obj2);
                }

                if (!obj3) {
                    obj.add(obj2);
                }
            }
        }

        return (ItemStack[])obj.toArray((java.util.function.IntFunction<ItemStack[]>)((IntFunction)((_p0) -> InventoryPresetsScreen.readValue638(_p0))));
    }

    private void render74(GuiGraphicsExtractor graphics, float f, String str, InventoryPresetComparison inventoryPresetComparison) {
        boolean obj = !str.isEmpty() && this.minecraft.player != null;
        boolean flag = InventoryPresetApplier.INSTANCE.isActive();
        this.ratio542 = UiDrawing.approach(this.ratio542, obj ? 1.0F : 0.0F, f, 12.0F);
        this.ratio543 = UiDrawing.approach(this.ratio543, flag ? 1.0F : 0.0F, f, 14.0F);
        this.ratio525 = UiDrawing.approach(this.ratio525, obj && UiDrawing.check20(this.ratio545, this.ratio546, 1088.0F, 804.0F, 400.0F, 44.0F) ? 1.0F : 0.0F, f, 16.0F);
        float f2 = this.ratio542;
        float f3 = UiDrawing.smooth(this.ratio543);
        guiShapeRenderer21.render191(graphics, 1088.0F, 804.0F, 400.0F, 44.0F, 11.0F, UiDrawing.mix(UiDrawing.white(0.03F), UiDrawing.white(0.06F + 0.04F * this.ratio525), f2));
        if (this.ratio525 > 0.01F) {
            guiShapeRenderer21.render191(graphics, 1088.0F, 804.0F, 400.0F, 44.0F, 11.0F, UiDrawing.accent(0.08F * this.ratio525));
        }

        int obj2 = UiDrawing.mix(MenuTheme.mute(), UiDrawing.computeIndex47(), f2);
        float f4 = guiShapeRenderer21.opacity();
        if (f3 > 0.01F) {
            guiShapeRenderer21.draw41(f4 * f3);
            WidgetDrawing.spinner(graphics, 1103.0F, 818.0F, 16.0F, InventoryPresetApplier.INSTANCE.progress());
            UiDrawing.text(
                graphics, UiDrawing.face15, InventoryPresetApplier.INSTANCE.done() + " из " + InventoryPresetApplier.INSTANCE.total(), 1128.0F, 826.0F, 12.5F, obj2
            );
            UiDrawing.measure10(graphics, UiDrawing.face14, "Стоп", 1472.0F, 826.0F, 11.5F, MenuTheme.sub());
        }

        if (f3 < 0.99F) {
            guiShapeRenderer21.draw41(f4 * (1.0F - f3));
            UiDrawing.icon(graphics, "grid", 1104.0F, 819.5F, 13.0F, UiDrawing.mix(MenuTheme.mute(), UiDrawing.accent(), f2));
            UiDrawing.text(graphics, UiDrawing.face15, "Разложить сейчас", 1127.0F, 826.0F, 12.5F, obj2);
            String str2 = !obj
                ? "сначала загрузите пресет"
                : (
                    inventoryPresetComparison != null && inventoryPresetComparison.misplacedItemSlots != 0
                        ? inventoryPresetComparison.misplacedItemSlots + " " + resolveLabel18(inventoryPresetComparison.misplacedItemSlots, "перемещение", "перемещения", "перемещений")
                        : "всё на местах"
                );
            if (this.ratio544 <= 0.0F) {
                this.ratio544 = UiDrawing.width(UiDrawing.face14, str2, 11.5F);
            }

            this.ratio544 = UiDrawing.measure11(graphics, "invp.arrange", UiDrawing.face14, str2, 1472.0F - this.ratio544, 826.0F, 11.5F, MenuTheme.mute());
        }

        guiShapeRenderer21.draw41(f4);
    }

    private void render81(GuiGraphicsExtractor graphics, float f) {
        boolean obj = !this.label240.isEmpty() && System.currentTimeMillis() - this.stamp86 < 3500L;
        this.ratio532 = UiDrawing.approach(this.ratio532, obj ? 1.0F : 0.0F, f, obj ? 14.0F : 8.0F);
        if (!(this.ratio532 < 0.01F) && !this.label240.isEmpty()) {
            float obj2 = UiDrawing.smooth(this.ratio532);
            float f2 = guiShapeRenderer21.opacity();
            guiShapeRenderer21.draw41(f2 * obj2);
            float f3 = UiDrawing.width(UiDrawing.face15, this.label240, 12.0F) + 28.0F;
            this.ratio533 = this.ratio533 <= 0.0F ? f3 : UiDrawing.approach(this.ratio533, f3, f, 14.0F);
            float f4 = 894.0F + (1.0F - obj2) * 8.0F;
            guiShapeRenderer21.render191(graphics, 960.0F - this.ratio533 / 2.0F, f4, this.ratio533, 30.0F, 10.0F, UiDrawing.blendColor3(-15921388, 0.92F));
            float f5 = this.ratio534 <= 0.0F ? f3 - 28.0F : this.ratio534;
            this.ratio534 = UiDrawing.measure11(graphics, "invp.status", UiDrawing.face15, this.label240, 960.0F - f5 / 2.0F, f4 + 15.0F, 12.0F, this.count273);
            guiShapeRenderer21.draw41(f2);
        }
    }

    private static String resolveLabel19(long l) {
        if (l <= 0L) {
            return "давно";
        }

        long obj = Math.max(0L, (System.currentTimeMillis() - l) / 60000L);
        if (obj < 1L) {
            return "только что";
        }

        if (obj < 60L) {
            return obj + " мин назад";
        }

        long obj2 = obj / 60L;
        if (obj2 < 24L) {
            return obj2 + " ч назад";
        }

        long obj3 = obj2 / 24L;
        return obj3 == 1L ? "вчера" : obj3 + " дн назад";
    }

    private static String resolveLabel18(int i, String str, String str2, String str3) {
        int obj = i % 100;
        int i2 = i % 10;
        if (obj >= 11 && obj <= 14) {
            return str3;
        } else {
            return i2 == 1 ? str : (i2 >= 2 && i2 <= 4 ? str2 : str3);
        }
    }

    private void process80(String str, int i) {
        this.label240 = str;
        this.count273 = i;
        this.stamp86 = System.currentTimeMillis();
    }

    private void save() {
        InventoryPresetStore obj = InventoryPresetStore.INSTANCE;
        String str = this.inlineTextField21.text.strip();
        String str2 = str.isEmpty() ? obj.freeName("Пресет") : ConfigProfileStore.sanitizeProfileName(str);
        if (str2.isEmpty()) {
            this.process80("Имя: буквы, цифры, пробел, «-» и «_», до 24 символов", UiDrawing.computeIndex25());
        } else {
            InventoryPreset obj2 = InventoryPreset.capture(this.minecraft);
            if (obj2 == null) {
                this.process80("Нет инвентаря для сохранения", UiDrawing.computeIndex25());
            } else {
                boolean obj3 = obj.exists(str2);
                if (!obj.save(str2, obj2)) {
                    this.process80("Не удалось сохранить пресет", UiDrawing.computeIndex25());
                } else {
                    obj.setActive(str2);
                    this.inlineTextField21.focused = false;
                    this.inlineTextField21.clear();
                    this.enabled94 = false;
                    this.stamp89 = System.currentTimeMillis();
                    this.ratio530 = 1.0F;
                    this.label244 = (String)(obj.names().stream().filter(makePredicate26(str2)).findFirst().orElse(str2));
                    this.process80((obj3 ? "Пресет обновлён и загружен: " : "Пресет сохранён и загружен: ") + str2, UiDrawing.computeIndex29());
                }
            }
        }
    }

    private void draw33(String str) {
        InventoryPreset obj = InventoryPreset.capture(this.minecraft);
        if (obj == null) {
            this.process80("Нет инвентаря для сохранения", UiDrawing.computeIndex25());
        } else if (InventoryPresetStore.INSTANCE.save(str, obj)) {
            this.label244 = str;
            this.process80("Пресет «" + str + "» перезаписан текущим инвентарём", UiDrawing.computeIndex29());
        } else {
            this.process80("Не удалось сохранить пресет", UiDrawing.computeIndex25());
        }
    }

    private void load(String str) {
        InventoryPresetStore.INSTANCE.setActive(str);
        this.enabled94 = false;
        this.process80("Загружен «" + str + "»: у сундуков появится кнопка «Разложить»", UiDrawing.computeIndex29());
    }

    private void draw32() {
        InventoryPresetStore.INSTANCE.setActive("");
        this.process80("Пресет снят", UiDrawing.white(0.7F));
    }

    private void delete(String str) {
        if (InventoryPresetStore.INSTANCE.delete(str)) {
            this.process80("Пресет «" + str + "» удалён", UiDrawing.white(0.7F));
        } else {
            this.process80("Не удалось удалить пресет", UiDrawing.computeIndex25());
        }

        this.label243 = "";
    }

    private void share(String str) {
        InventoryPreset obj = InventoryPresetStore.INSTANCE.get(str);
        if (obj != null && obj.count() != 0) {
            this.minecraft.keyboardHandler.setClipboard(obj.exportShared(str));
            this.label257 = str;
            this.stamp91 = System.currentTimeMillis();
            this.process80("Код «" + str + "» скопирован: отправьте его другу, он нажмёт «Вставить код»", UiDrawing.computeIndex29());
        } else {
            this.process80("Пресет пустой: делиться нечем", UiDrawing.computeIndex25());
        }
    }

    private void process79() {
        String obj = this.minecraft.keyboardHandler.getClipboard();
        InventoryPreset.Shared shared = InventoryPreset.importShared(obj);
        if (shared != null) {
            InventoryPresetStore obj2 = InventoryPresetStore.INSTANCE;
            String str = obj2.freeName(shared.name().isEmpty() ? "Пресет друга" : shared.name());
            if (!obj2.save(str, shared.preset())) {
                this.process80("Не удалось сохранить пресет", UiDrawing.computeIndex25());
            } else {
                if (this.enabled95) {
                    this.reset12(false);
                }

                this.label243 = "";
                this.enabled94 = false;
                this.label244 = str;
                this.process80("Добавлен пресет «" + str + "»: " + shared.preset().count() + " предм. Загрузите его, чтобы разложить", UiDrawing.computeIndex29());
            }
        } else {
            this.process80(
                obj != null && obj.replaceAll("\\s+", "").contains("NXP1:")
                    ? "Код обрезан или повреждён: скопируйте его целиком"
                    : "В буфере обмена нет кода пресета",
                UiDrawing.computeIndex25()
            );
        }
    }

    private void draw31() {
        if (InventoryPresetsModule.active() == null) {
            this.process80("Модуль InventoryPresets выключен", UiDrawing.computeIndex25());
        } else if (this.minecraft.player != null) {
            if (InventoryPresetApplier.INSTANCE.isActive()) {
                InventoryPresetApplier.INSTANCE.stop();
                this.process80("Остановлено", UiDrawing.white(0.7F));
            } else if (InventoryPresetStore.INSTANCE.activePreset() == null) {
                this.process80("Сначала загрузите пресет", UiDrawing.computeIndex25());
            } else if (!this.minecraft.player.inventoryMenu.getCarried().isEmpty()) {
                this.process80("Освободите курсор", UiDrawing.computeIndex25());
            } else {
                this.enabled92 = true;
                this.enabled91 = true;
            }
        }
    }

    private void process78() {
        if (this.minecraft.player == null) {
            this.minecraft.gui.setScreen(null);
        } else {
            InventoryScreen obj = new InventoryScreen(this.minecraft.player);
            this.minecraft.gui.setScreen(obj);
            boolean flag = this.minecraft.gui.screen() == obj;
            if (!flag) {
                this.minecraft.gui.setScreen(null);
            }

            if (this.enabled92) {
                this.enabled92 = false;
                InventoryPresetsModule inventoryPresetsModule = InventoryPresetsModule.active();
                String str = !flag
                    ? "Инвентарь занят, попробуйте ещё раз"
                    : (inventoryPresetsModule == null ? "Модуль выключен" : inventoryPresetsModule.resolveLabel54(this.minecraft, obj, this.minecraft.player.inventoryMenu));
                if (str != null) {
                    NotificationsHudWidget.icon("Раскладка", str, "", -39296, "layout");
                }
            }
        }
    }

    private void reset12(boolean flag) {
        this.enabled95 = flag;
        this.inlineTextField22.focused = flag;
        if (!flag) {
            this.inlineTextField22.clear();
        }

        this.ratio519 = 0.0F;
        this.label243 = "";
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean flag) {
        if (!this.enabled91 && !(this.ratio517 < 1.0F)) {
            MenuTheme.Layout obj = MenuTheme.layout(this.width, this.height);
            float f = obj.x(mouseButtonEvent.x());
            float f2 = obj.y(mouseButtonEvent.y());
            if (mouseButtonEvent.button() != 1) {
                if (this.inlineTextField21.focused) {
                    this.inlineTextField21.focused = false;
                    this.inlineTextField21.clear();
                }

                this.label243 = "";
                return true;
            } else if (!UiDrawing.check20(f, f2, 1452.0F, 230.0F, 36.0F, 36.0F) && UiDrawing.check20(f, f2, 400.0F, 200.0F, 1120.0F, 680.0F)) {
                boolean obj2 = UiDrawing.check20(f, f2, 432.0F, 804.0F, 432.0F, 44.0F);
                boolean flag2 = this.enabled95 && UiDrawing.check20(f, f2, 1088.0F, 320.0F, 362.0F, 30.0F);
                this.inlineTextField21.focused = obj2;
                if (obj2) {
                    this.inlineTextField21.press(f);
                }

                if (this.enabled95) {
                    this.inlineTextField22.focused = flag2;
                    if (flag2) {
                        this.inlineTextField22.press(f);
                    }
                }

                if (obj2 || flag2) {
                    return true;
                }

                if (UiDrawing.check20(f, f2, 876.0F, 804.0F, 180.0F, 44.0F)) {
                    this.save();
                    return true;
                }

                if (UiDrawing.check20(f, f2, 1458.0F, 320.0F, 30.0F, 30.0F)) {
                    this.reset12(!this.enabled95);
                    return true;
                }

                if (!this.enabled95 && UiDrawing.check20(f, f2, 1322.0F, 320.0F, 128.0F, 30.0F)) {
                    this.process79();
                    return true;
                }

                if (UiDrawing.check20(f, f2, 844.0F, 320.0F, 212.0F, 30.0F)) {
                    this.enabled94 = f >= 932.0F;
                    return true;
                }

                if (UiDrawing.check20(f, f2, 1088.0F, 804.0F, 400.0F, 44.0F)) {
                    this.draw31();
                    return true;
                }

                InventoryPresetsScreen.Row obj3 = this.row1;
                if (UiDrawing.check20(f, f2, 1088.0F, 366.0F, 400.0F, 388.0F) && obj3 != null && !obj3.enabled90 && this.entries46.contains(obj3.label237)) {
                    String obj4 = obj3.label237;
                    float f3 = this.compute68(obj3);
                    boolean flag3 = obj4.equalsIgnoreCase(InventoryPresetStore.INSTANCE.active());
                    boolean flag4 = this.label243.equals(obj4);
                    float[] floats = compute67(UiDrawing.smooth(obj3.ratio484), UiDrawing.smooth(obj3.ratio485));
                    if (UiDrawing.check20(f, f2, floats[2], f3 + 17.0F, floats[5], 30.0F)) {
                        if (flag4) {
                            this.delete(obj4);
                        } else {
                            this.label243 = obj4;
                            this.stamp88 = System.currentTimeMillis();
                        }

                        return true;
                    } else {
                        this.label243 = "";
                        if (floats[7] > 15.0F && UiDrawing.check20(f, f2, floats[6], f3 + 17.0F, floats[7], 30.0F)) {
                            this.share(obj4);
                            return true;
                        }

                        if (floats[4] > 15.0F && UiDrawing.check20(f, f2, floats[1], f3 + 17.0F, floats[4], 30.0F)) {
                            this.draw33(obj4);
                            return true;
                        }

                        if (UiDrawing.check20(f, f2, floats[0], f3 + 17.0F, floats[3], 30.0F)) {
                            if (flag3) {
                                this.draw32();
                            } else {
                                this.load(obj4);
                            }

                            return true;
                        } else {
                            if (!flag3) {
                                this.load(obj4);
                            }

                            return true;
                        }
                    }
                } else {
                    this.label243 = "";
                    return true;
                }
            } else {
                this.onClose();
                return true;
            }
        } else {
            return true;
        }
    }

    @Override
    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        MenuTheme.Layout obj = MenuTheme.layout(this.width, this.height);
        float f = obj.x(d);
        float f2 = obj.y(d2);
        if (UiDrawing.check20(f, f2, 1078.0F, 366.0F, 420.0F, 388.0F)) {
            this.ratio519 -= (float)d4 * 72.0F;
        }

        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent keyEvent) {
        boolean obj = keyEvent.key() == 40 || keyEvent.key() == 88;
        if (this.inlineTextField21.focused) {
            if (keyEvent.key() == 41) {
                this.inlineTextField21.focused = false;
                this.inlineTextField21.clear();
                return true;
            } else if (obj) {
                this.save();
                return true;
            } else {
                this.inlineTextField21.keyPressed(keyEvent, this.minecraft);
                return true;
            }
        } else if (this.inlineTextField22.focused) {
            if (keyEvent.key() == 41) {
                this.reset12(false);
                return true;
            }

            if (obj) {
                if (!this.entries46.isEmpty()) {
                    this.load((String)this.entries46.get(0));
                }

                this.inlineTextField22.focused = false;
                return true;
            } else {
                this.inlineTextField22.keyPressed(keyEvent, this.minecraft);
                return true;
            }
        } else if (keyEvent.key() == 41) {
            if (this.enabled95) {
                this.reset12(false);
            } else {
                this.onClose();
            }

            return true;
        } else if (keyEvent.isPaste()) {
            this.process79();
            return true;
        } else if (this.minecraft.options.keyInventory.matches(keyEvent)) {
            this.onClose();
            return true;
        } else {
            return super.keyPressed(keyEvent);
        }
    }

    @Override
    public boolean charTyped(CharacterEvent characterEvent) {
        if (this.inlineTextField21.focused) {
            return this.inlineTextField21.charTyped(characterEvent);
        } else {
            return this.inlineTextField22.focused ? this.inlineTextField22.charTyped(characterEvent) : super.charTyped(characterEvent);
        }
    }

    @Override
    public void onClose() {
        this.enabled91 = true;
    }

    @Override
    public void removed() {
        if (this.enabled93 && this.minecraft != null && this.minecraft.textInputManager() != null) {
            this.enabled93 = false;
            this.minecraft.onTextInputFocusChange(this, false);
        }
    }

    private static boolean lmb_save_0(String str, String str2) {
        return str2.equalsIgnoreCase(str);
    }

    private static ItemStack[] lmb_showcase_0(int i) {
        return new ItemStack[i];
    }

    private static boolean lmb_list_0(InventoryPresetsScreen.Row row) {
        return row.enabled90 && row.ratio482 < 0.01F;
    }

    private static void lmb_new_1() {
    }

    private static void lmb_new_0() {
    }

    public static Predicate<String> makePredicate26(String str) {
        return (_p0) -> InventoryPresetsScreen.readINSTANCE12(str, (String)_p0);
    }

    public static void writeValue450() {
        lmb_new_0();
    }

    public static void writeValue451() {
        lmb_new_1();
    }

    public static boolean readValue637(InventoryPresetsScreen.Row row) {
        return lmb_list_0(row);
    }

    public static ItemStack[] readValue638(int i) {
        return lmb_showcase_0(i);
    }

    public static boolean readINSTANCE12(String str, String str2) {
        return lmb_save_0(str, str2);
    }

    static {
        GuiShapeRenderer obj = GuiShapeRenderer.INSTANCE;
        guiShapeRenderer21 = obj;
    }

    public static final class Row {
        public final String label237;
        public InventoryPreset inventoryPreset1;
        public float ratio481;
        public float ratio482;
        public float ratio483;
        public float ratio484;
        public float ratio485;
        public float ratio486;
        public boolean enabled90;

        public Row(String str) {
            this.label237 = str;
        }
    }
}
