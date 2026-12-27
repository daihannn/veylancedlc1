package ru.veylance.client.hud;
import ru.veylance.client.module.player.GodModeModule;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.script.LuaScriptRuntime;
import ru.veylance.client.util.ModulePreviewAnimator;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.util.MusicHotkeys;
import ru.veylance.client.gui.WidgetDrawing;

import java.util.Arrays;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import org.joml.Matrix3x2fStack;

public final class HudRenderer implements HudElement {
    public static final float referenceWidth = 1920.0F;
    public static final float baseScale = 1.0F;
    public static final float referenceHeight = 1080.0F;
    private static final HudWidget[] widgets;
    public static final HudRenderer INSTANCE;
    private final HudDragController dragController = new HudDragController(this);
    private final HudEditorControls editorControls = new HudEditorControls(this.dragController);
    private final float[] visibilityProgress;
    private final float[] measuredWidths;
    private final float[] measuredHeights;
    private final boolean[] visible;
    private final float[] animatedScales;
    private GuiGraphicsExtractor lastGraphics;
    private float openingProgress;
    private long lastFrameNanos;
    private Object lastLevel;
    private Object lastPlayer;

    public static HudWidget widget(HudSettings.Widget widget2) {
        return widgets[widget2.ordinal()];
    }

    public float scaleOf(HudSettings.Widget widget) {
        float obj = this.animatedScales[widget.ordinal()];
        return Float.isNaN(obj) ? HudSettings.INSTANCE.style(widget).scale : obj;
    }

    private HudRenderer() {
        this.visibilityProgress = new float[widgets.length];
        this.measuredWidths = new float[widgets.length];
        this.measuredHeights = new float[widgets.length];
        this.visible = new boolean[widgets.length];
        this.animatedScales = new float[widgets.length];
        Arrays.fill(this.animatedScales, Float.NaN);

        for (int i = 0; i < widgets.length; i++) {
            if (widgets[i].id().ordinal() != i) {
                throw new IllegalStateException("HUD widget order does not match settings");
            }
        }
    }

    public void tick() {
        HudDrawing.count397 = WidgetDrawing.blendColor15();
        Minecraft minecraft = Minecraft.getInstance();
        MusicHotkeys.tick(minecraft);
        if (this.lastLevel != minecraft.level || this.lastPlayer != minecraft.player) {
            this.lastLevel = minecraft.level;
            this.lastPlayer = minecraft.player;
            HudDrawing.reset21();
        }

        for (HudWidget hudWidget : widgets) {
            hudWidget.tick(minecraft);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null && minecraft.player != null && !minecraft.gui.hud.isHidden() && !ModuleSuspension.isSuspended()) {
            boolean obj = minecraft.gui.screen() instanceof HudEditorScreen;
            this.step(minecraft, graphics);
            float f = smooth(this.openingProgress) * (1.0F - ModulePreviewAnimator.INSTANCE.hudHideProgress());
            float f2 = GuiShapeRenderer.INSTANCE.opacity();
            float f3 = scale(graphics.guiWidth(), graphics.guiHeight());
            graphics.pose().pushMatrix();
            graphics.pose().scale(f3, f3);
            HudDrawing.ratio861 = (float)(System.nanoTime() / 1.0E9);
            float f4 = viewWidth(graphics.guiWidth(), graphics.guiHeight());
            float f5 = viewHeight(graphics.guiWidth(), graphics.guiHeight());
            this.editorControls.drawGrid(graphics, f4, f5);
            this.dragController.drawTrail(graphics);
            if (f > 0.005F) {
                for (HudWidget hudWidget : widgets) {
                    if (hudWidget.id() != HudSettings.Widget.HOTBAR || obj) {
                        this.render(graphics, minecraft, hudWidget, f);
                    }
                }

                this.dragController.drawGuides(graphics);
            }

            GodModeModule.render165(graphics, f4, f5);
            LuaScriptRuntime.INSTANCE.render2D(graphics, f4, f5);
            this.editorControls.draw(graphics, minecraft, f4);
            graphics.pose().popMatrix();
            GuiShapeRenderer.INSTANCE.draw41(f2);
        }
    }

    public void renderHotbar(GuiGraphicsExtractor graphics) {
        if (!ModuleSuspension.isSuspended()) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player != null && !minecraft.gui.hud.isHidden() && !(minecraft.gui.screen() instanceof HudEditorScreen)) {
                this.step(minecraft, graphics);
                float f = GuiShapeRenderer.INSTANCE.opacity();
                float f2 = scale(graphics.guiWidth(), graphics.guiHeight());
                graphics.pose().pushMatrix();
                graphics.pose().scale(f2, f2);
                this.render(graphics, minecraft, widgets[HudSettings.Widget.HOTBAR.ordinal()], 1.0F - ModulePreviewAnimator.INSTANCE.hudHideProgress());
                graphics.pose().popMatrix();
                GuiShapeRenderer.INSTANCE.draw41(f);
            }
        }
    }

    public boolean beginDrag(double d, double d2) {
        if (ModuleSuspension.isSuspended()) {
            return false;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gui.screen() instanceof ChatScreen) {
            float hudScale = scale(minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight());
            for (HudSettings.Widget widget : new HudSettings.Widget[]{HudSettings.Widget.POTIONS,HudSettings.Widget.KEYBINDS,HudSettings.Widget.COOLDOWNS,HudSettings.Widget.NEAR_PLAYERS,HudSettings.Widget.GLOBALS,HudSettings.Widget.STAFF}) {
                if (!HudSettings.INSTANCE.active(widget)) continue;
                float[] point = this.local(widget, (float)d / hudScale, (float)d2 / hudScale);
                float width = width(minecraft, widget);
                if (point[0] >= width - 26 && point[0] <= width - 10 && point[1] >= 10 && point[1] <= 26) {
                    HudSettings.INSTANCE.toggle(widget);
                    return true;
                }
            }
        }
        if (minecraft.gui.screen() instanceof ChatScreen && HudSettings.INSTANCE.active(HudSettings.Widget.MEDIA)) {
            float obj = scale(minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight());
            if (((MediaHudWidget)widgets[HudSettings.Widget.MEDIA.ordinal()])
                .click(
                    ((float)d / obj - this.dragController.x(HudSettings.Widget.MEDIA)) / (1.0F * this.scaleOf(HudSettings.Widget.MEDIA)),
                    ((float)d2 / obj - this.dragController.y(HudSettings.Widget.MEDIA)) / (1.0F * this.scaleOf(HudSettings.Widget.MEDIA))
                )) {
                return true;
            }
        }

        if (minecraft.gui.screen() instanceof ChatScreen && HudSettings.INSTANCE.active(HudSettings.Widget.HELPER)) {
            float obj2 = scale(minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight());
            float[] floats = this.local(HudSettings.Widget.HELPER, (float)d / obj2, (float)d2 / obj2);
            HelperHudWidget.reset22(floats[0], floats[1]);
        }

        return this.dragController.beginDrag(d, d2);
    }

    public float[] local(HudSettings.Widget widget, float f, float f2) {
        float obj = 1.0F * this.scaleOf(widget);
        return new float[]{(f - this.dragController.x(widget)) / obj, (f2 - this.dragController.y(widget)) / obj};
    }

    public float[] mouseLocal(HudSettings.Widget widget) {
        Minecraft minecraft = Minecraft.getInstance();
        float f = scale(minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight());
        return this.local(
            widget,
            (float)minecraft.mouseHandler.getScaledXPos(minecraft.getWindow()) / f,
            (float)minecraft.mouseHandler.getScaledYPos(minecraft.getWindow()) / f
        );
    }

    public void cancelDrag() {
        this.dragController.cancel();
    }

    public boolean editorClick(double d, double d2, int i) {
        return ModuleSuspension.isSuspended() ? false : this.editorControls.click(d, d2, i);
    }

    public boolean editorScroll(double d, double d2, double d3) {
        return ModuleSuspension.isSuspended() ? false : this.editorControls.scroll(d, d2, d3);
    }

    public boolean replacesVanillaHotbar() {
        return ModuleSuspension.isSuspended()
            ? false
            : HudSettings.INSTANCE.active(HudSettings.Widget.HOTBAR) || this.visibilityProgress[HudSettings.Widget.HOTBAR.ordinal()] > 2.0E-4F;
    }

    public void endDrag() {
        HelperHudWidget.release();
        this.dragController.end();
    }

    public float width(Minecraft mc, HudSettings.Widget widget) {
        return widgets[widget.ordinal()].width(mc) * 1.0F * this.scaleOf(widget);
    }

    public float height(Minecraft mc, HudSettings.Widget widget) {
        return widgets[widget.ordinal()].height(mc) * 1.0F * this.scaleOf(widget);
    }

    public float widgetWidth(Minecraft mc, HudSettings.Widget widget) {
        return this.width(mc, widget);
    }

    public float widgetX(HudSettings.Widget widget) {
        return this.dragController.x(widget);
    }

    public float widgetY(HudSettings.Widget widget) {
        return this.dragController.y(widget);
    }

    public static float widgetHeight(Minecraft mc, HudSettings.Widget widget) {
        return INSTANCE.height(mc, widget);
    }

    public static float scale(int i, int i2) {
        return Math.min(i / 1920.0F, i2 / 1080.0F);
    }

    public static float viewWidth(int i, int i2) {
        return i / scale(i, i2);
    }

    public static float viewHeight(int i, int i2) {
        return i2 / scale(i, i2);
    }

    private void render(GuiGraphicsExtractor graphics, Minecraft mc, HudWidget hudWidget, float f) {
        float obj = smooth(this.visibilityProgress[hudWidget.id().ordinal()]) * f;
        if (!(obj < 1.0E-4F)) {
            float obj2 = GuiShapeRenderer.INSTANCE.opacity();
            GuiShapeRenderer.INSTANCE.draw41(obj2 * obj);
            graphics.pose().pushMatrix();
            int i = hudWidget.id().ordinal();
            HudSettings.Style styleOverride = HudSettings.INSTANCE.style(hudWidget.id());
            float f2 = 1.0F * this.scaleOf(hudWidget.id());
            float f3 = (this.visible[i] ? hudWidget.width(mc) : this.measuredWidths[i]) * f2;
            float f4 = (this.visible[i] ? hudWidget.height(mc) : this.measuredHeights[i]) * f2;
            float f5 = this.dragController.x(hudWidget.id());
            float f6 = this.dragController.y(hudWidget.id());
            float f7 = 0.82F + 0.18F * obj;
            graphics.pose().translate(f5 + f3 * 0.5F, f6 + f4 * 0.5F);
            graphics.pose().scale(f7, f7);
            if (hudWidget.id() == HudSettings.Widget.WATERMARK) {
                float obj3 = this.dragController.dragAmount(hudWidget.id());
                float f8 = this.dragController.tiltAmount(hudWidget.id());
                graphics.pose().scale(1.0F + 0.07F * obj3, 1.0F + 0.07F * obj3);
                graphics.pose().rotate((float)Math.toRadians(f8));
            }

            graphics.pose().translate(-f5 - f3 * 0.5F, -f6 - f4 * 0.5F);
            graphics.pose().translate(f5, f6);
            graphics.pose().scale(f2, f2);
            graphics.pose().translate(-f5, -f6);
            snapOrigin(graphics, mc, f5, f6);
            int i2 = HudDrawing.count397;
            WidgetDrawing.styleOverride = styleOverride;
            if (HudSettings.Style.accentColors[styleOverride.accent] != 0) {
                HudDrawing.count397 = HudSettings.Style.accentColors[styleOverride.accent];
            }

            try {
                hudWidget.render(graphics, mc, f5, f6);
            } finally {
                WidgetDrawing.styleOverride = null;
                HudDrawing.count397 = i2;
            }

            graphics.pose().popMatrix();
            GuiShapeRenderer.INSTANCE.draw41(obj2);
        }
    }

    private static void snapOrigin(GuiGraphicsExtractor graphics, Minecraft mc, float f, float f2) {
        Matrix3x2fStack obj = graphics.pose();
        if (!(Math.abs(obj.m01()) > 1.0E-4F) && !(Math.abs(obj.m10()) > 1.0E-4F)) {
            float guiScale = mc.getWindow().getGuiScale();
            float f3 = (obj.m00() * f + obj.m20()) * guiScale;
            float f4 = (obj.m11() * f2 + obj.m21()) * guiScale;
            obj.translateLocal((Math.round(f3) - f3) / guiScale, (Math.round(f4) - f4) / guiScale);
        }
    }

    private void step(Minecraft mc, GuiGraphicsExtractor graphics) {
        if (this.lastGraphics != graphics) {
            this.lastGraphics = graphics;
            long lastFrameNanos = System.nanoTime();
            HudDrawing.process132(lastFrameNanos);
            WidgetDrawing.beginFrame(lastFrameNanos);
            float f = this.lastFrameNanos == 0L ? 0.016F : Math.min(0.05F, (float)(lastFrameNanos - this.lastFrameNanos) / 1.0E9F);
            this.lastFrameNanos = lastFrameNanos;
            this.openingProgress = Math.min(1.0F, this.openingProgress + f / 0.18F);
            float f2 = 1.0F - (float)Math.exp(-f * 8.0F);
            float f3 = 1.0F - (float)Math.exp(-f * 16.0F);

            for (HudWidget hudWidget : widgets) {
                hudWidget.update(mc, f);
                int i = hudWidget.id().ordinal();
                float scale = HudSettings.INSTANCE.style(hudWidget.id()).scale;
                this.animatedScales[i] = Float.isNaN(this.animatedScales[i])
                    ? scale
                    : this.animatedScales[i] + (scale - this.animatedScales[i]) * (1.0F - (float)Math.exp(-f * 12.0F));
                boolean flag = mc.gui.screen() instanceof ChatScreen || mc.gui.screen() instanceof HudEditorScreen;
                boolean flag2 = HudSettings.INSTANCE.active(hudWidget.id()) && (flag || hudWidget.isVisible(mc));
                if (flag2 || this.visible[i]) {
                    float obj = hudWidget.width(mc);
                    float align = HudSettings.INSTANCE.style(hudWidget.id()).align;
                    if (hudWidget.id() == HudSettings.Widget.NOTIFICATIONS) {
                        align = 1.0F;
                    }

                    if (flag2
                        && this.visible[i]
                        && align > 0.0F
                        && Math.abs(obj - this.measuredWidths[i]) > 0.01F
                        && !this.dragController.isDragging(hudWidget.id())) {
                        float obj2 = (obj - this.measuredWidths[i]) * 1.0F * this.scaleOf(hudWidget.id()) * (align == 1.0F ? 0.5F : 1.0F);
                        HudSettings.INSTANCE.move(hudWidget.id(), HudSettings.INSTANCE.x(hudWidget.id()) - obj2, HudSettings.INSTANCE.y(hudWidget.id()));
                        this.dragController.shift(hudWidget.id(), -obj2);
                    }

                    this.measuredWidths[i] = obj;
                    this.measuredHeights[i] = hudWidget.height(mc);
                }

                this.visible[i] = flag2;
                float f4 = flag2 ? 1.0F : 0.0F;
                this.visibilityProgress[i] = this.visibilityProgress[i]
                    + (f4 - this.visibilityProgress[i]) * (f4 > this.visibilityProgress[i] ? f2 : f3);
                if (Math.abs(f4 - this.visibilityProgress[i]) < 1.0E-4F) {
                    this.visibilityProgress[i] = f4;
                }
            }

            this.dragController.update(mc, f);
            this.editorControls.step(mc, f);
        }
    }

    private static float smooth(float f) {
        return f * f * (3.0F - 2.0F * f);
    }

    static {
        HudWidget[] widgets2 = new HudWidget[16];
        WatermarkHudWidget watermarkHudWidget = new WatermarkHudWidget();
        widgets2[0] = watermarkHudWidget;
        CoordinatesHudWidget coordinatesHudWidget = new CoordinatesHudWidget();
        widgets2[1] = coordinatesHudWidget;
        StaffHudWidget staffHudWidget = new StaffHudWidget();
        widgets2[2] = staffHudWidget;
        KeybindsHudWidget keybindsHudWidget = new KeybindsHudWidget();
        widgets2[3] = keybindsHudWidget;
        PotionsHudWidget potionsHudWidget = new PotionsHudWidget();
        widgets2[4] = potionsHudWidget;
        CooldownsHudWidget cooldownsHudWidget = new CooldownsHudWidget();
        widgets2[5] = cooldownsHudWidget;
        NearbyPlayersHudWidget nearbyPlayersHudWidget = new NearbyPlayersHudWidget();
        widgets2[6] = nearbyPlayersHudWidget;
        NotificationsHudWidget notificationsHudWidget = new NotificationsHudWidget();
        widgets2[7] = notificationsHudWidget;
        TrackedItemsHudWidget trackedItemsHudWidget = new TrackedItemsHudWidget();
        widgets2[8] = trackedItemsHudWidget;
        TargetHudWidget targetHudWidget = new TargetHudWidget();
        widgets2[9] = targetHudWidget;
        MediaHudWidget mediaHudWidget = new MediaHudWidget();
        widgets2[10] = mediaHudWidget;
        GlobalsHudWidget globalsHudWidget = new GlobalsHudWidget();
        widgets2[11] = globalsHudWidget;
        InventoryHudWidget inventoryHudWidget = new InventoryHudWidget();
        widgets2[12] = inventoryHudWidget;
        HelperHudWidget helperHudWidget = new HelperHudWidget();
        widgets2[13] = helperHudWidget;
        HotbarHudWidget hotbarHudWidget = new HotbarHudWidget();
        widgets2[14] = hotbarHudWidget;
        ArmorHudWidget armorHudWidget = new ArmorHudWidget();
        widgets2[15] = armorHudWidget;
        widgets = widgets2;
        HudRenderer instance = new HudRenderer();
        INSTANCE = instance;
    }
}
