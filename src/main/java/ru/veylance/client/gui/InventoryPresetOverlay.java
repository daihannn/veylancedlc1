package ru.veylance.client.gui;
import ru.veylance.client.hud.HudDrawing;
import ru.veylance.client.config.InventoryPreset;
import ru.veylance.client.config.InventoryPresetApplier;
import ru.veylance.client.config.InventoryPresetComparison;
import ru.veylance.client.config.InventoryPresetStore;
import ru.veylance.client.module.player.InventoryPresetsModule;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix3x2fStack;
import ru.veylance.mixin.AbstractContainerScreenAccessor1;

public final class InventoryPresetOverlay {
    private static final Object SHAPES;
    private static final float ratio1332 = 20.0F;
    private static final float ratio1333 = 7.5F;
    private static final float APPLY_BUTTON_HEIGHT = 22.0F;
    private static final float ratio1334 = 7.5F;
    private static final float PANEL_GAP = 4.0F;
    private static final long STATUS_DISPLAY_MILLIS = 1800L;
    private static final Object CHEST_ICON;
    private static final float MISSING_PANEL_WIDTH = 128.0F;
    private static final float ratio1335 = 20.0F;
    private static final float MISSING_PANEL_HEADER_HEIGHT = 31.0F;
    private static final long AUCTION_SEARCH_COOLDOWN_MILLIS = 1500L;
    private static final int MISSING_COUNT_COLOR = -1086613;
    private static Object currentScreen;
    private static Object lastApplyScreen;
    private static long lastFrameNanos;
    private static long statusSinceMillis;
    private static long lastAuctionSearchMillis;
    private static Object statusMessage;
    private static Object lastAuctionQuery = "";
    private static float presetButtonHover;
    private static float presetButtonExpansion;
    private static float applyButtonVisibility;
    private static float applyButtonHover;
    private static float applyButtonExpansion;
    private static float applyLabelWidth;
    private static float spinnerAngle;
    private static float applyButtonX;
    private static float applyButtonY;
    private static float applyButtonWidth;
    private static boolean presetButtonHovered;
    private static boolean applyButtonInteractive;
    private static Object missingItems;
    private static float missingPanelX;
    private static float missingPanelY;
    private static float missingPanelHeight;
    private static float missingPanelVisibility;
    private static float missingScrollPosition;
    private static float missingScrollTarget;
    private static int visibleMissingRows;
    private static int hoveredMissingRow = -1;
    private static final Object missingRowHoverAmounts;

    private InventoryPresetOverlay() {
    }

    public static void render(Screen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        renderImpl(screen, graphics, mouseX, mouseY);
    }

    public static boolean onMouseScroll(Screen screen_arg, double mouseX, double mouseY, double verticalScroll) {
        Object screen = screen_arg;
        Object observedScreen = currentScreen;
        if (screen != observedScreen) {
            return false;
        }

        boolean inventoryScreenType = screen instanceof InventoryScreen;
        if (!inventoryScreenType) {
            return false;
        }

        if (!isInsideMissingPanel(mouseX, mouseY)) {
            return false;
        }

        float previousTarget = missingScrollTarget;
        float scrollDistance = (float)verticalScroll * 20.0F;
        float updatedTarget = previousTarget - scrollDistance;
        missingScrollTarget = updatedTarget;
        return true;
        }

    public static boolean onMouseClick(Screen screen_arg, double mouseX, double mouseY, int button) {
        Object screen = screen_arg;
        if (button != 1) {
            return false;
        }

        boolean containerScreenType = screen instanceof AbstractContainerScreen;
        if (!containerScreenType) {
            return false;
        }

        AbstractContainerScreen containerScreen = (AbstractContainerScreen)screen;
        InventoryPresetsModule module = InventoryPresetsModule.active();
        if (module == null) {
            return false;
        }

        Minecraft minecraft = Minecraft.getInstance();
        float pointerX = (float)mouseX;
        float pointerY = (float)mouseY;
        boolean isInventory = screen instanceof InventoryScreen;
        if (isInventory) {
            Object observedScreen = currentScreen;
            if (screen == observedScreen && isInsideMissingPanel(mouseX, mouseY)) {
                if (hoveredMissingRow >= 0) {
                    int rowIndex = hoveredMissingRow;
                    int missingCount = ((List)missingItems).size();
                    if (rowIndex < missingCount) {
                        Object needs = missingItems;
                        int hoveredRow = hoveredMissingRow;
                        Object selectedNeed = ((List)needs).get(hoveredRow);
                        searchAuction((InventoryPresetComparison.Need)selectedNeed);
                    }
                }

                return true;
            }
        }

        boolean inventoryScreenType = screen instanceof InventoryScreen;
        if (!inventoryScreenType) {
            Object applyScreen = currentScreen;
            if (screen != applyScreen) {
                return false;
            }

            if (!applyButtonInteractive) {
                return false;
            }

            float applyX = applyButtonX;
            float applyY = applyButtonY;
            float applyWidth = applyButtonWidth;
            if (!UiDrawing.check20(pointerX, pointerY, applyX, applyY, applyWidth, 22.0F)) {
                return false;
            }

            InventoryPresetApplier instance = InventoryPresetApplier.INSTANCE;
            if (InventoryPresetApplier.isActiveForImpl(instance, screen)) {
                InventoryPresetApplier.stopImpl(instance);
                showStatus("Остановлено");
            } else {
                lastApplyScreen = screen;
                AbstractContainerMenu menu = containerScreen.getMenu();
                Object resultMessage = InventoryPresetsModule.resolveObject406(module, minecraft, screen, menu);
                if (resultMessage != null) {
                    showStatus(resultMessage);
                }
            }

            return true;
        } else {
            AbstractContainerScreenAccessor1 bounds = (AbstractContainerScreenAccessor1)screen;
            float inventoryLeft = bounds.veylance$leftPos();
            float inventoryWidth = bounds.veylance$imageWidth();
            float buttonX = presetButtonX(inventoryLeft, inventoryWidth);
            float buttonY = presetButtonY(bounds.veylance$topPos());
            Object hoverScreen = currentScreen;
            boolean wasHovered;
            if (screen == hoverScreen && presetButtonHovered) {
                wasHovered = true;
            } else {
                wasHovered = false;
            }

            Object buttonLabel = presetButtonLabel();
            if (!UiDrawing.evalCheck40(pointerX, pointerY, buttonX, buttonY, wasHovered, buttonLabel)) {
                return false;
            }

            Gui gui = minecraft.gui;
            InventoryPresetsScreen inventoryPresetsScreen = new InventoryPresetsScreen();
            gui.setScreen(inventoryPresetsScreen);
            return true;
        }
        }

    public static void renderSlotHighlights(Screen screen_arg, GuiGraphicsExtractor graphics_arg) {
        Object screen = screen_arg;
        Object graphics = graphics_arg;
        Object extractor = graphics;
        boolean containerScreenType = screen instanceof AbstractContainerScreen;
        if (containerScreenType) {
            AbstractContainerScreen containerScreen = (AbstractContainerScreen)screen;
            boolean creativeScreenType = screen instanceof CreativeModeInventoryScreen;
            if (!creativeScreenType) {
                if (InventoryPresetsModule.active() == null) {
                    return;
                }

                Object activePresetResult = InventoryPresetStore.activePresetImpl(InventoryPresetStore.INSTANCE);
                if (activePresetResult == null) {
                    return;
                }

                Minecraft minecraft = Minecraft.getInstance();
                AbstractContainerMenu menu = containerScreen.getMenu();

                for (Object slotValue : menu.slots) {
                    Slot slot = (Slot)slotValue;
                    if (slot.isActive()) {
                        Object desiredStack = desiredStackForSlot(slot, activePresetResult, minecraft);
                        if (!((ItemStack)desiredStack).isEmpty()) {
                            ItemStack item = slot.getItem();
                            if (!item.isEmpty()) {
                                if (!InventoryPresetApplier.matchesItem(item, (ItemStack)desiredStack)) {
                                    int x = slot.x;
                                    int y = slot.y;
                                    int right = slot.x + 16;
                                    int bottom = slot.y + 16;
                                    int mismatchColor = UiDrawing.accent(0.22F);
                                    ((GuiGraphicsExtractor)extractor).fill(x, y, right, bottom, mismatchColor);
                                } else if (((ItemStack)desiredStack).getCount() > 1) {
                                    int count = item.getCount();
                                    int count2 = ((ItemStack)desiredStack).getCount();
                                    if (count < count2) {
                                        int x2 = slot.x;
                                        int y2 = slot.y;
                                        int shortageRight = slot.x + 16;
                                        int shortageBottom = slot.y + 16;
                                        ((GuiGraphicsExtractor)extractor).fill(x2, y2, shortageRight, shortageBottom, 1040149053);
                                    }
                                }
                            }
                        }
                    }
                }

                return;
            }
        }
        }

    public static void renderGhostItems(Screen screen_arg, GuiGraphicsExtractor graphics_arg, boolean quickCrafting, Set quickCraftSlots_arg) {
        Object screen = screen_arg;
        Object graphics = graphics_arg;
        Object quickCraftSlots = quickCraftSlots_arg;
        Object extractor = graphics;
        boolean isQuickCrafting = quickCrafting;
        Object quickCraftSelection = quickCraftSlots;
        boolean containerScreenType = screen instanceof AbstractContainerScreen;
        if (containerScreenType) {
            AbstractContainerScreen containerScreen = (AbstractContainerScreen)screen;
            boolean creativeScreenType = screen instanceof CreativeModeInventoryScreen;
            if (!creativeScreenType) {
                if (InventoryPresetsModule.active() == null) {
                    return;
                }

                Object activePresetResult = InventoryPresetStore.activePresetImpl(InventoryPresetStore.INSTANCE);
                if (activePresetResult == null) {
                    return;
                }

                Minecraft minecraft = Minecraft.getInstance();
                AbstractContainerMenu menu = containerScreen.getMenu();

                for (Object slotValue : menu.slots) {
                    Slot slot = (Slot)slotValue;
                    if (slot.isActive()) {
                        Object desiredStack = desiredStackForSlot(slot, activePresetResult, minecraft);
                        if (!((ItemStack)desiredStack).isEmpty()) {
                            int x = slot.x;
                            int y = slot.y;
                            ItemStack item = slot.getItem();
                            if (item.isEmpty()) {
                                if (!isQuickCrafting || quickCraftSelection == null || !((Set)quickCraftSelection).contains(slot)) {
                                    int obj = x + 16;
                                    int i = y + 16;
                                    ((GuiGraphicsExtractor)extractor).fill(x, y, obj, i, 1023358537);
                                    ((GuiGraphicsExtractor)extractor).fakeItem((ItemStack)desiredStack, x, y);
                                    int i2 = x + 16;
                                    int i3 = y + 16;
                                    ((GuiGraphicsExtractor)extractor).fill(x, y, i2, i3, 1854820954);
                                    drawSlotBorder(extractor, x, y, -1593883560);
                                    if (((ItemStack)desiredStack).getCount() > 1) {
                                        String desiredCountText = Integer.toString(((ItemStack)desiredStack).getCount());
                                        Font font = minecraft.font;
                                        int i4 = x + 17;
                                        int i5 = minecraft.font.width(desiredCountText);
                                        int i6 = i4 - i5;
                                        int i7 = y + 9;
                                        ((GuiGraphicsExtractor)extractor).text(font, desiredCountText, i6, i7, -855649576, true);
                                    }
                                }
                            } else if (!InventoryPresetApplier.matchesItem(item, (ItemStack)desiredStack)) {
                                int mismatchColor = UiDrawing.accent(0.95F);
                                drawSlotBorder(extractor, x, y, mismatchColor);
                                int i8 = x + 1;
                                int i9 = y + 1;
                                int i10 = x + 9;
                                int i11 = y + 9;
                                ((GuiGraphicsExtractor)extractor).fill(i8, i9, i10, i11, -653587182);
                                ((GuiGraphicsExtractor)extractor).pose().pushMatrix();
                                Matrix3x2fStack ghostPose = ((GuiGraphicsExtractor)extractor).pose();
                                float f = x + 1;
                                float f2 = y + 1;
                                ghostPose.translate(f, f2);
                                ((GuiGraphicsExtractor)extractor).pose().scale(0.5F, 0.5F);
                                ((GuiGraphicsExtractor)extractor).fakeItem((ItemStack)desiredStack, 0, 0);
                                ((GuiGraphicsExtractor)extractor).pose().popMatrix();
                            } else if (((ItemStack)desiredStack).getCount() > 1) {
                                int count = item.getCount();
                                int count2 = ((ItemStack)desiredStack).getCount();
                                if (count < count2) {
                                    drawSlotBorder(extractor, x, y, -1191220419);
                                    int count3 = ((ItemStack)desiredStack).getCount();
                                    int count4 = item.getCount();
                                    int shortfall = count3 - count4;
                                    String shortfallText = ("-" + shortfall);
                                    ((GuiGraphicsExtractor)extractor).pose().pushMatrix();
                                    Matrix3x2fStack shortfallPose = ((GuiGraphicsExtractor)extractor).pose();
                                    float f3 = x + 2;
                                    float f4 = y + 2;
                                    shortfallPose.translate(f3, f4);
                                    ((GuiGraphicsExtractor)extractor).pose().scale(0.5F, 0.5F);
                                    Font font2 = minecraft.font;
                                    ((GuiGraphicsExtractor)extractor).text(font2, shortfallText, 0, 0, -29574, true);
                                    ((GuiGraphicsExtractor)extractor).pose().popMatrix();
                                }
                            }
                        }
                    }
                }

                return;
            }
        }
        }

    public static void renderMissingSlotTooltip(Screen screen_arg, GuiGraphicsExtractor graphics_arg, Slot slot_arg, int mouseX, int mouseY) {
        Object screen = screen_arg;
        Object graphics = graphics_arg;
        Object slot = slot_arg;
        if (slot != null && !((Slot)slot).hasItem() && ((Slot)slot).isActive()) {
            boolean containerScreenType = screen instanceof AbstractContainerScreen;
            if (containerScreenType) {
                AbstractContainerScreen containerScreen = (AbstractContainerScreen)screen;
                boolean creativeScreenType = screen instanceof CreativeModeInventoryScreen;
                if (!creativeScreenType) {
                    AbstractContainerMenu menu = containerScreen.getMenu();
                    if (menu.getCarried().isEmpty() && InventoryPresetsModule.active() != null) {
                        Object activePresetResult = InventoryPresetStore.activePresetImpl(InventoryPresetStore.INSTANCE);
                        if (activePresetResult == null) {
                            return;
                        }

                        Minecraft minecraft = Minecraft.getInstance();
                        Object desiredStack = desiredStackForSlot(slot, activePresetResult, minecraft);
                        if (((ItemStack)desiredStack).isEmpty()) {
                            return;
                        }

                        List tooltipFromItem = Screen.getTooltipFromItem(minecraft, (ItemStack)desiredStack);
                        ArrayList tooltipLines = new ArrayList(tooltipFromItem);
                        int count = ((ItemStack)desiredStack).getCount();
                        String missingDescription;
                        if (count > 1) {
                            int count2 = ((ItemStack)desiredStack).getCount();
                            missingDescription = ("Пресет: не хватает (" + count2 + " шт.)");
                        } else {
                            missingDescription = "Пресет: не хватает";
                        }

                        MutableComponent description = Component.literal(missingDescription);
                        ChatFormatting red = ChatFormatting.RED;
                        MutableComponent coloredDescription = description.withStyle(red);
                        tooltipLines.add(coloredDescription);
                        Font font = minecraft.font;
                        DataComponentType tooltipStyle = DataComponents.TOOLTIP_STYLE;
                        Object tooltipStyleValue = ((ItemStack)desiredStack).get(tooltipStyle);
                        Identifier tooltipStyleId = (Identifier)tooltipStyleValue;
                        ((GuiGraphicsExtractor)graphics).setComponentTooltipForNextFrame(font, tooltipLines, mouseX, mouseY, tooltipStyleId);
                        return;
                    }

                    return;
                }
            }
        }
        }

    public static void renderImpl(Object screen, Object graphics, int mouseX, int mouseY) {
        InventoryPresetsModule module = InventoryPresetsModule.active();
        if (module != null) {
            boolean containerScreenType = screen instanceof AbstractContainerScreen;
            if (containerScreenType) {
                AbstractContainerScreen containerScreen;
                long frameNanos;
                float deltaSeconds;
                label30: {
                    containerScreen = (AbstractContainerScreen)screen;
                    frameNanos = System.nanoTime();
                    if (Long.compare(lastFrameNanos, 0L) != 0) {
                        Object previousFrameScreen = currentScreen;
                        if (screen == previousFrameScreen) {
                            long previousNanos = lastFrameNanos;
                            float elapsedSeconds = (float)(frameNanos - previousNanos) / 1.0E9F;
                            deltaSeconds = Math.min(0.1F, elapsedSeconds);
                            break label30;
                        }
                    }

                    deltaSeconds = 0.016F;
                }

                lastFrameNanos = frameNanos;
                Object previousScreen = currentScreen;
                if (screen != previousScreen) {
                    currentScreen = screen;
                    applyButtonExpansion = 0.0F;
                    applyButtonHover = 0.0F;
                    applyButtonVisibility = 0.0F;
                    presetButtonExpansion = 0.0F;
                    presetButtonHover = 0.0F;
                    presetButtonHovered = false;
                    applyButtonWidth = 0.0F;
                    applyButtonY = 0.0F;
                    applyButtonX = 0.0F;
                    missingScrollTarget = 0.0F;
                    missingScrollPosition = 0.0F;
                    missingPanelVisibility = 0.0F;
                    missingPanelHeight = 0.0F;
                    float initialLabelWidth = UiDrawing.width(UiDrawing.face16, "Разложить", 7.5F);
                    applyLabelWidth = initialLabelWidth;
                }

                AbstractContainerScreenAccessor1 bounds = (AbstractContainerScreenAccessor1)screen;
                float left = bounds.veylance$leftPos();
                float top = bounds.veylance$topPos();
                float width = bounds.veylance$imageWidth();
                float height = bounds.veylance$imageHeight();
                applyButtonInteractive = false;
                boolean inventoryScreenType = screen instanceof InventoryScreen;
                if (inventoryScreenType) {
                    renderPresetButton(graphics, left, top, width, mouseX, mouseY, deltaSeconds);
                    renderMissingPanel(graphics, screen, left, top, width, height, mouseX, mouseY, deltaSeconds);
                } else {
                    missingPanelHeight = 0.0F;
                    presetButtonHovered = false;
                    if (InventoryPresetsModule.runStep64(module)) {
                        AbstractContainerMenu menu = containerScreen.getMenu();
                        if (supportsContainer(menu) && InventoryPresetStore.activePresetImpl(InventoryPresetStore.INSTANCE) != null) {
                            renderApplyButton(graphics, screen, left, top, width, height, mouseX, mouseY, deltaSeconds);
                        }
                    }
                }

                return;
            }
        }

        currentScreen = null;
        applyButtonInteractive = false;
        presetButtonHovered = false;
    }

    public static void renderApplyButton(
        Object graphics, Object screen, float left, float top, float width, float height, int mouseX, int mouseY, float deltaSeconds
    ) {
        InventoryPresetApplier applier;
        long nowMillis;
        boolean applying;
        boolean hasMessage;
        label253: {
            applier = InventoryPresetApplier.INSTANCE;
            nowMillis = System.currentTimeMillis();
            applying = InventoryPresetApplier.isActiveForImpl(applier, screen);
            if (statusMessage != null) {
                long obj = statusSinceMillis;
                if (Long.compare(nowMillis - obj, 1800L) < 0) {
                    hasMessage = true;
                    break label253;
                }
            }

            hasMessage = false;
        }

        boolean hasRecentResult;
        label248: {
            if (!applying && !hasMessage && lastApplyScreen == screen && Long.compare(InventoryPresetApplier.runStep202(applier), 0L) != 0) {
                long obj2 = InventoryPresetApplier.runStep202(applier);
                if (Long.compare(nowMillis - obj2, 1800L) < 0) {
                    hasRecentResult = true;
                    break label248;
                }
            }

            hasRecentResult = false;
        }

        boolean overContainer;
        boolean overApplyButton;
        boolean showActivity;
        label228: {
            showActivity = applying || hasMessage || hasRecentResult;
            float f = mouseX;
            float f2 = mouseY;
            overContainer = UiDrawing.check20(f, f2, left, top, width, height);
            float f3 = applyButtonWidth;
            int i = f3 != 0.0F ? (!Float.isNaN(f3) && !Float.isNaN(0.0F) ? Float.compare(f3, 0.0F) : -1) : 0;
            if (i > 0) {
                float obj3 = mouseX;
                float f4 = mouseY;
                float f5 = applyButtonX;
                float f6 = applyButtonY;
                float f7 = applyButtonWidth;
                if (UiDrawing.check20(obj3, f4, f5, f6, f7, 22.0F)) {
                    overApplyButton = true;
                    break label228;
                }
            }

            overApplyButton = false;
        }

        float obj4 = mouseX;
        float f8 = mouseY;
        float f9 = left + width;
        float f10 = top - 4.0F;
        float f11 = height + 8.0F;
        boolean overSideMargin = UiDrawing.check20(obj4, f8, f9, f10, 96.0F, f11);
        boolean overControls = overApplyButton || overSideMargin;
        float f12 = applyButtonVisibility;
        float f13;
        if (!showActivity && !overContainer && !overControls) {
            f13 = 0.0F;
        } else {
            f13 = 1.0F;
        }

        float visibility = UiDrawing.approach(f12, f13, deltaSeconds, 9.0F);
        applyButtonVisibility = visibility;
        float f14 = applyButtonHover;
        float f15;
        if (overApplyButton) {
            f15 = 1.0F;
        } else {
            f15 = 0.0F;
        }

        float hover = UiDrawing.approach(f14, f15, deltaSeconds, 16.0F);
        applyButtonHover = hover;
        float f16 = applyButtonExpansion;
        float f17;
        if (!overApplyButton && !showActivity) {
            f17 = 0.0F;
        } else {
            f17 = 1.0F;
        }

        float expansion = UiDrawing.approach(f16, f17, deltaSeconds, 14.0F);
        applyButtonExpansion = expansion;
        if (applying) {
            float obj5 = spinnerAngle;
            float f18 = deltaSeconds * 5.0F;
            float nextSpinnerAngle = obj5 + f18;
            spinnerAngle = nextSpinnerAngle;
        }

        Object label;
        if (hasMessage) {
            label = statusMessage;
        } else if (applying) {
            float obj6 = applyButtonHover;
            int i2 = obj6 != 0.5F ? (!Float.isNaN(obj6) && !Float.isNaN(0.5F) ? Float.compare(obj6, 0.5F) : -1) : 0;
            if (i2 > 0) {
                label = "Стоп";
            } else {
                int doneResult = InventoryPresetApplier.doneImpl(applier);
                int totalResult = InventoryPresetApplier.totalImpl(applier);
                label = (doneResult + " из " + totalResult);
            }
        } else if (hasRecentResult) {
            label = InventoryPresetApplier.resultImpl(applier);
        } else {
            label = "Разложить";
        }

        String presetName;
        if (!hasMessage && !applying && !hasRecentResult) {
            FontRenderer.Face obj7 = UiDrawing.face15;
            Object activeResult = InventoryPresetStore.activeImpl(InventoryPresetStore.INSTANCE);
            presetName = UiDrawing.resolveLabel5(obj7, (String)activeResult, 7.0F, 64.0F);
        } else {
            presetName = "";
        }

        boolean empty = presetName.isEmpty();
        float presetNameWidth;
        if (empty) {
            presetNameWidth = 0.0F;
        } else {
            float obj8 = UiDrawing.width(UiDrawing.face15, presetName, 7.0F);
            presetNameWidth = 4.0F + obj8;
        }

        float obj9 = applyLabelWidth;
        float f19 = UiDrawing.width(UiDrawing.face16, (String)label, 7.5F) + presetNameWidth;
        float labelWidth = UiDrawing.approach(obj9, f19, deltaSeconds, 22.0F);
        applyLabelWidth = labelWidth;
        float easedExpansion = UiDrawing.smooth(applyButtonExpansion);
        float easedVisibility = UiDrawing.smooth(applyButtonVisibility);
        float f20 = applyLabelWidth + 10.0F;
        float f21 = easedExpansion * f20;
        float buttonWidth = 22.0F + f21;
        float f22 = left + width + 4.0F;
        float f23 = 1.0F - easedVisibility;
        float f24 = buttonWidth + 4.0F - 4.0F;
        float f25 = f23 * f24;
        float buttonX = f22 - f25;
        float buttonY = top + 4.0F;
        applyButtonX = buttonX;
        applyButtonY = buttonY;
        applyButtonWidth = buttonWidth;
        int i3 = easedVisibility != 0.35F ? (!Float.isNaN(easedVisibility) && !Float.isNaN(0.35F) ? Float.compare(easedVisibility, 0.35F) : -1) : 0;
        boolean interactive = i3 > 0;
        applyButtonInteractive = interactive;
        int accentColor = UiDrawing.accent();
        Object obj10 = SHAPES;
        float f26 = left + width;
        float f27 = top - 30.0F;
        float f28 = height + 60.0F;
        ((GuiShapeRenderer)obj10).render184((GuiGraphicsExtractor)graphics, f26, f27, 800.0F, f28);
        float previousOpacity = ((GuiShapeRenderer)SHAPES).opacity();
        Object obj11 = SHAPES;
        float f29 = 0.8F * easedVisibility;
        float f30 = 0.2F + f29;
        float f31 = previousOpacity * f30;
        ((GuiShapeRenderer)obj11).draw41(f31);
        WorldBlurRenderer.request();
        WidgetDrawing.drawPanel((GuiGraphicsExtractor)graphics, buttonX, buttonY, buttonWidth, 22.0F, 6.0F);
        float f32 = applyButtonHover;
        int i4 = f32 != 0.01F ? (!Float.isNaN(f32) && !Float.isNaN(0.01F) ? Float.compare(f32, 0.01F) : -1) : 0;
        if (i4 > 0) {
            Object obj12 = SHAPES;
            float f33 = applyButtonHover;
            int i5 = UiDrawing.white(0.06F * f33);
            ((GuiShapeRenderer)obj12).render191((GuiGraphicsExtractor)graphics, buttonX, buttonY, buttonWidth, 22.0F, 6.0F, i5);
        }

        label256: {
            if (applying) {
                float obj13 = applyButtonHover;
                int i6 = obj13 != 0.5F ? (!Float.isNaN(obj13) && !Float.isNaN(0.5F) ? Float.compare(obj13, 0.5F) : 1) : 0;
                if (i6 <= 0) {
                    ((GuiGraphicsExtractor)graphics).pose().pushMatrix();
                    Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)graphics).pose();
                    float f34 = buttonX + 11.0F;
                    float f35 = buttonY + 11.0F;
                    matrix3x2fStack.translate(f34, f35);
                    Matrix3x2fStack matrix3x2fStack2 = ((GuiGraphicsExtractor)graphics).pose();
                    float f36 = spinnerAngle;
                    matrix3x2fStack2.rotate(f36);
                    float f37 = -5.5F;
                    float f38 = -5.5F;
                    UiDrawing.icon((GuiGraphicsExtractor)graphics, "refresh", f37, f38, 11.0F, accentColor);
                    ((GuiGraphicsExtractor)graphics).pose().popMatrix();
                    break label256;
                }
            }

            if (!hasMessage && !applying && !hasRecentResult) {
                int obj14 = (int)(left + width);
                int i7 = (int)top - 30;
                int i8 = (int)(left + width) + 800;
                int i9 = (int)(top + height) + 30;
                ((GuiGraphicsExtractor)graphics).enableScissor(obj14, i7, i8, i9);
                Object obj15 = CHEST_ICON;
                float f39 = buttonX + 3.0F;
                float f40 = buttonY + 3.0F;
                HudDrawing.item((GuiGraphicsExtractor)graphics, (ItemStack)obj15, f39, f40, 16.0F);
                ((GuiGraphicsExtractor)graphics).disableScissor();
            } else if (applying) {
                float obj16 = buttonX + 5.5F;
                float f41 = buttonY + 5.5F;
                UiDrawing.icon((GuiGraphicsExtractor)graphics, "x", obj16, f41, 11.0F, accentColor);
            } else {
                boolean successful;
                label156: {
                    if (!hasMessage && InventoryPresetApplier.runStep188(applier) == 0) {
                        Object resultResult = InventoryPresetApplier.resultImpl(applier);
                        if ("Готово".equals(resultResult)) {
                            successful = true;
                            break label156;
                        }
                    }

                    successful = false;
                }

                int resultColor;
                if (successful) {
                    resultColor = UiDrawing.computeIndex29();
                } else {
                    resultColor = UiDrawing.computeIndex49();
                }

                Object obj17 = SHAPES;
                float f42 = buttonX + 4.0F;
                float f43 = buttonY + 4.0F;
                int i10 = UiDrawing.blendColor3(resultColor, 0.16F);
                ((GuiShapeRenderer)obj17).render191((GuiGraphicsExtractor)graphics, f42, f43, 14.0F, 14.0F, 7.0F, i10);
                String resultIcon;
                if (successful) {
                    resultIcon = "check";
                } else {
                    resultIcon = "alert";
                }

                float obj18 = buttonX + 11.0F;
                float f44 = buttonY + 11.0F;
                UiDrawing.render37((GuiGraphicsExtractor)graphics, resultIcon, obj18, f44, 8.0F, resultColor);
            }
        }

        int obj19 = easedExpansion != 0.01F ? (!Float.isNaN(easedExpansion) && !Float.isNaN(0.01F) ? Float.compare(easedExpansion, 0.01F) : -1) : 0;
        if (obj19 > 0) {
            ScreenRectangle previousClip = ((GuiShapeRenderer)SHAPES).resolveScreenRectangle2();
            Object obj20 = SHAPES;
            float f45 = buttonX + 22.0F - 1.0F;
            float f46 = buttonWidth - 22.0F + 1.0F;
            float f47 = Math.max(0.0F, f46);
            ((GuiShapeRenderer)obj20).render185((GuiGraphicsExtractor)graphics, f45, buttonY, f47, 22.0F);
            float f48 = buttonY + 11.0F;
            float f49 = (1.0F - easedExpansion) * 3.0F;
            float f50 = f48 + f49;
            FontRenderer.Face face = UiDrawing.face16;
            float f51 = buttonX + 22.0F;
            int i11 = UiDrawing.white(0.92F * easedExpansion);
            float drawnLabelWidth = UiDrawing.text((GuiGraphicsExtractor)graphics, face, (String)label, f51, f50, 7.5F, i11);
            if (!presetName.isEmpty()) {
                FontRenderer.Face obj21 = UiDrawing.face15;
                float f52 = buttonX + 22.0F + drawnLabelWidth + 4.0F;
                int i12 = UiDrawing.white(0.45F * easedExpansion);
                UiDrawing.text((GuiGraphicsExtractor)graphics, obj21, presetName, f52, f50, 7.0F, i12);
            }

            ((GuiShapeRenderer)SHAPES).draw40(previousClip);
        }

        if (applying) {
            Object obj22 = SHAPES;
            float f53 = buttonX + 5.0F;
            float f54 = buttonY + 22.0F - 3.0F;
            float f55 = buttonWidth - 10.0F;
            int i13 = UiDrawing.white(0.1F);
            ((GuiShapeRenderer)obj22).render191((GuiGraphicsExtractor)graphics, f53, f54, f55, 1.5F, 0.75F, i13);
            Object obj23 = SHAPES;
            float f56 = buttonX + 5.0F;
            float f57 = buttonY + 22.0F - 3.0F;
            float f58 = buttonWidth - 10.0F;
            float progressResult = InventoryPresetApplier.progressImpl(applier);
            float f59 = f58 * progressResult;
            float progressWidth = Math.max(1.5F, f59);
            ((GuiShapeRenderer)obj23).render191((GuiGraphicsExtractor)graphics, f56, f57, progressWidth, 1.5F, 0.75F, accentColor);
        }

        ((GuiShapeRenderer)SHAPES).draw41(previousOpacity);
        ((GuiShapeRenderer)SHAPES).draw37();
    }

    public static void searchAuction(Object need) {
        Minecraft minecraft = Minecraft.getInstance();
        long nowMillis = System.currentTimeMillis();
        if (minecraft.getConnection() != null && !((String)InventoryPresetComparison.Need.queryImpl(need)).isEmpty()) {
            long previousSearchMillis = lastAuctionSearchMillis;
            if (Long.compare(nowMillis - previousSearchMillis, 1500L) >= 0) {
                lastAuctionSearchMillis = nowMillis;
                Object queryResult = InventoryPresetComparison.Need.queryImpl(need);
                lastAuctionQuery = queryResult;
                Object queryResult2 = InventoryPresetComparison.Need.queryImpl(need);
                String command = ("ah search " + queryResult2);
                if (minecraft.gui.hud != null) {
                    ChatComponent chat = minecraft.gui.hud.getChat();
                    String historyCommand = ("/" + command);
                    chat.addRecentChat(historyCommand);
                }

                minecraft.getConnection().sendCommand(command);
                return;
            }
        }
    }

    public static boolean isInsideMissingPanel(double mouseX, double mouseY) {
        float height = missingPanelHeight;
        int heightComparison = height != 0.0F ? (!Float.isNaN(height) && !Float.isNaN(0.0F) ? Float.compare(height, 0.0F) : -1) : 0;
        if (heightComparison <= 0) {
            return false;
        }

        float visibility = missingPanelVisibility;
        int visibilityComparison = visibility != 0.5F ? (!Float.isNaN(visibility) && !Float.isNaN(0.5F) ? Float.compare(visibility, 0.5F) : -1) : 0;
        if (visibilityComparison <= 0) {
            return false;
        }

        float pointerX = (float)mouseX;
        float pointerY = (float)mouseY;
        float panelX = missingPanelX;
        float panelY = missingPanelY;
        float panelHeight = missingPanelHeight;
        return UiDrawing.check20(pointerX, pointerY, panelX, panelY, 128.0F, panelHeight);
    }

    public static void renderMissingPanel(
        Object graphics, Object screen, float left, float top, float width, float height, int mouseX, int mouseY, float deltaSeconds
    ) {
        Object extractor = graphics;
        int pointerX = mouseX;
        int pointerY = mouseY;
        float frameDelta = deltaSeconds;
        Object activePresetResult = InventoryPresetStore.activePresetImpl(InventoryPresetStore.INSTANCE);
        if (activePresetResult != null) {
            Minecraft minecraft = Minecraft.getInstance();
            List needs = InventoryPresetComparison.of((InventoryPreset)activePresetResult, minecraft).missingItems;
            missingItems = needs;
        }

        float previousVisibility = missingPanelVisibility;
        float targetVisibility;
        if (activePresetResult != null && !((List)missingItems).isEmpty()) {
            targetVisibility = 1.0F;
        } else {
            targetVisibility = 0.0F;
        }

        float nextVisibility = UiDrawing.approach(previousVisibility, targetVisibility, deltaSeconds, 10.0F);
        missingPanelVisibility = nextVisibility;
        float visibility = missingPanelVisibility;
        int i = visibility != 0.01F ? (!Float.isNaN(visibility) && !Float.isNaN(0.01F) ? Float.compare(visibility, 0.01F) : 1) : 0;
        if (i >= 0 && !((List)missingItems).isEmpty()) {
            while (true) {
                int animationCount = ((List)missingRowHoverAmounts).size();
                int needCount = ((List)missingItems).size();
                if (animationCount >= needCount) {
                    float panelXCandidate = left + width + 4.0F;
                    float panelY = top;
                    float availableHeight = height;
                    Object effectBounds = effectPanelSize(screen, left, width);
                    if (effectBounds != null) {
                        float obj2 = left + width + 2.0F;
                        float f2 = ((float[])effectBounds)[0];
                        float besideEffectsX = obj2 + f2 + 4.0F;
                        float f3 = besideEffectsX + 128.0F;
                        float f4 = ((Screen)screen).width - 2;
                        int i2 = f3 != f4 ? (!Float.isNaN(f3) && !Float.isNaN(f4) ? Float.compare(f3, f4) : 1) : 0;
                        if (i2 <= 0) {
                            panelXCandidate = besideEffectsX;
                        } else {
                            float effectHeight = ((float[])effectBounds)[1];
                            panelY = top + effectHeight + 4.0F;
                            float f5 = top + height - panelY;
                            availableHeight = Math.max(97.0F, f5);
                        }
                    }

                    float obj3 = ((Screen)screen).width - 2 - 128.0F;
                    float panelX = Math.min(panelXCandidate, obj3);
                    int missingCount = ((List)missingItems).size();
                    int i3 = (int)((availableHeight - 31.0F - 6.0F) / 20.0F);
                    int i4 = Math.min(missingCount, i3);
                    int visibleRows = Math.max(1, i4);
                    visibleMissingRows = visibleRows;
                    float visibleRowsHeight = visibleMissingRows * 20.0F;
                    float panelHeight = 31.0F + visibleRowsHeight + 6.0F;
                    float contentHeight = ((List)missingItems).size() * 20.0F;
                    float viewportHeight = visibleMissingRows * 20.0F;
                    float f6 = missingScrollTarget;
                    float f7 = contentHeight - viewportHeight;
                    float f8 = Math.min(f6, f7);
                    float clampedScrollTarget = Math.max(0.0F, f8);
                    missingScrollTarget = clampedScrollTarget;
                    float f9 = missingScrollPosition;
                    float f10 = missingScrollTarget;
                    float scrollPosition = UiDrawing.approach(f9, f10, deltaSeconds, 18.0F);
                    missingScrollPosition = scrollPosition;
                    float easedVisibility = UiDrawing.smooth(missingPanelVisibility);
                    missingPanelX = panelX;
                    missingPanelY = panelY;
                    missingPanelHeight = panelHeight;
                    float previousOpacity = ((GuiShapeRenderer)SHAPES).opacity();
                    Object obj4 = SHAPES;
                    float f11 = previousOpacity * easedVisibility;
                    ((GuiShapeRenderer)obj4).draw41(f11);
                    ((GuiGraphicsExtractor)graphics).pose().pushMatrix();
                    Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)graphics).pose();
                    float f12 = 1.0F - easedVisibility;
                    float f13 = -6.0F;
                    float f14 = f12 * f13;
                    matrix3x2fStack.translate(f14, 0.0F);
                    WorldBlurRenderer.request();
                    WidgetDrawing.drawPanel((GuiGraphicsExtractor)graphics, panelX, panelY, 128.0F, panelHeight, 7.0F);
                    FontRenderer.Face face = UiDrawing.face16;
                    float f15 = panelX + 8.0F;
                    float f16 = panelY + 10.0F;
                    int i5 = UiDrawing.white(0.95F);
                    UiDrawing.text((GuiGraphicsExtractor)graphics, face, "Не хватает", f15, f16, 8.0F, i5);
                    String missingCountText = Integer.toString(((List)missingItems).size());
                    float f17 = UiDrawing.width(UiDrawing.face18, missingCountText, 6.5F) + 8.0F;
                    Object obj5 = SHAPES;
                    float f18 = panelX + 128.0F - 8.0F - f17;
                    float f19 = panelY + 5.0F;
                    int i6 = UiDrawing.blendColor3(-1086613, 0.16F);
                    ((GuiShapeRenderer)obj5).render191((GuiGraphicsExtractor)graphics, f18, f19, f17, 10.0F, 5.0F, i6);
                    FontRenderer.Face face2 = UiDrawing.face18;
                    float f20 = panelX + 128.0F - 8.0F;
                    float f21 = f17 / 2.0F;
                    float f22 = f20 - f21;
                    float f23 = panelY + 10.0F;
                    UiDrawing.measure8((GuiGraphicsExtractor)graphics, face2, missingCountText, f22, f23, 6.5F, -1086613);
                    long l = System.currentTimeMillis();
                    long l2 = lastAuctionSearchMillis;
                    boolean recentlySearched;
                    if (Long.compare(l - l2, 2500L) < 0 && !((String)lastAuctionQuery).isEmpty()) {
                        recentlySearched = true;
                    } else {
                        recentlySearched = false;
                    }

                    String searchHint;
                    if (recentlySearched) {
                        Object obj6 = lastAuctionQuery;
                        searchHint = ("Ищу на /ah: " + obj6);
                    } else {
                        searchHint = "Нажмите, чтобы найти на /ah";
                    }

                    FontRenderer.Face obj7 = UiDrawing.face15;
                    String clippedHint = UiDrawing.resolveLabel5(UiDrawing.face15, searchHint, 6.0F, 112.0F);
                    float f24 = panelX + 8.0F;
                    float f25 = panelY + 21.0F;
                    int i7;
                    if (recentlySearched) {
                        i7 = UiDrawing.accent();
                    } else {
                        i7 = UiDrawing.white(0.45F);
                    }

                    UiDrawing.text((GuiGraphicsExtractor)graphics, obj7, clippedHint, f24, f25, 6.0F, i7);
                    Object obj8 = SHAPES;
                    f6 = panelX + 6.0F;
                    f7 = panelY + 31.0F - 3.0F;
                    int i8 = UiDrawing.white(0.06F);
                    ((GuiShapeRenderer)obj8).render191((GuiGraphicsExtractor)graphics, f6, f7, 116.0F, 1.0F, 0.0F, i8);
                    clampedScrollTarget = panelY + 31.0F;
                    f9 = mouseX;
                    f10 = mouseY;
                    boolean overList = UiDrawing.check20(f9, f10, panelX, clampedScrollTarget, 128.0F, viewportHeight);
                    hoveredMissingRow = -1;
                    ScreenRectangle previousClip = ((GuiShapeRenderer)SHAPES).resolveScreenRectangle2();
                    ((GuiShapeRenderer)SHAPES).render185((GuiGraphicsExtractor)graphics, panelX, clampedScrollTarget, 128.0F, viewportHeight);
                    int i9 = (int)panelX;
                    int i10 = (int)clampedScrollTarget;
                    int i11 = (int)Math.ceil(panelX + 128.0F);
                    int i12 = (int)Math.ceil(clampedScrollTarget + viewportHeight);
                    ((GuiGraphicsExtractor)graphics).enableScissor(i9, i10, i11, i12);
                    int rowIndex = 0;

                    while (true) {
                        int obj9 = ((List)missingItems).size();
                        if (rowIndex >= obj9) {
                            ((GuiGraphicsExtractor)extractor).disableScissor();
                            ((GuiShapeRenderer)SHAPES).draw40(previousClip);
                            int i22 = contentHeight != viewportHeight
                                ? (!Float.isNaN(contentHeight) && !Float.isNaN(viewportHeight) ? Float.compare(contentHeight, viewportHeight) : -1)
                                : 0;
                            if (i22 > 0) {
                                f15 = viewportHeight * viewportHeight / contentHeight;
                                f16 = Math.max(10.0F, f15);
                                float f44 = panelX + 128.0F - 3.0F;
                                Object obj19 = SHAPES;
                                int i23 = UiDrawing.white(0.06F);
                                ((GuiShapeRenderer)obj19)
                                    .render191((GuiGraphicsExtractor)extractor, f44, clampedScrollTarget, 1.5F, viewportHeight, 0.75F, i23);
                                obj5 = SHAPES;
                                f18 = viewportHeight - f16;
                                f19 = missingScrollPosition;
                                float f45 = contentHeight - viewportHeight;
                                float f46 = f19 / f45;
                                f20 = f18 * f46;
                                f21 = clampedScrollTarget + f20;
                                int i24 = UiDrawing.white(0.3F);
                                ((GuiShapeRenderer)obj5).render191((GuiGraphicsExtractor)extractor, f44, f21, 1.5F, f16, 0.75F, i24);
                            }

                            ((GuiGraphicsExtractor)extractor).pose().popMatrix();
                            ((GuiShapeRenderer)SHAPES).draw41(previousOpacity);
                            return;
                        }

                        float obj10 = rowIndex * 20.0F;
                        f15 = clampedScrollTarget + obj10;
                        f16 = missingScrollPosition;
                        float rowY = f15 - f16;
                        float f26 = rowY + 20.0F;
                        int i13 = f26 != clampedScrollTarget
                            ? (!Float.isNaN(f26) && !Float.isNaN(clampedScrollTarget) ? Float.compare(f26, clampedScrollTarget) : 1)
                            : 0;
                        if (i13 >= 0) {
                            float obj11 = clampedScrollTarget + viewportHeight;
                            int i14 = rowY != obj11 ? (!Float.isNaN(rowY) && !Float.isNaN(obj11) ? Float.compare(rowY, obj11) : -1) : 0;
                            if (i14 <= 0) {
                                InventoryPresetComparison.Need need;
                                boolean hovered;
                                label134: {
                                    Object obj12 = ((List)missingItems).get(rowIndex);
                                    need = (InventoryPresetComparison.Need)obj12;
                                    if (overList) {
                                        f20 = pointerX;
                                        f21 = pointerY;
                                        f22 = panelX + 4.0F;
                                        if (UiDrawing.check20(f20, f21, f22, rowY, 120.0F, 20.0F)) {
                                            hovered = true;
                                            break label134;
                                        }
                                    }

                                    hovered = false;
                                }

                                if (hovered) {
                                    hoveredMissingRow = rowIndex;
                                }

                                Object obj13 = ((List)missingRowHoverAmounts).get(rowIndex);
                                f20 = (Float)obj13;
                                if (hovered) {
                                    f21 = 1.0F;
                                } else {
                                    f21 = 0.0F;
                                }

                                f22 = UiDrawing.approach(f20, f21, frameDelta, 18.0F);
                                Object obj14 = missingRowHoverAmounts;
                                Float f27 = f22;
                                ((List)obj14).set(rowIndex, f27);
                                int i15 = f22 != 0.01F ? (!Float.isNaN(f22) && !Float.isNaN(0.01F) ? Float.compare(f22, 0.01F) : -1) : 0;
                                if (i15 > 0) {
                                    Object obj15 = SHAPES;
                                    float f28 = panelX + 4.0F;
                                    float f29 = rowY + 1.0F;
                                    int i16 = UiDrawing.white(0.07F * f22);
                                    ((GuiShapeRenderer)obj15).render191((GuiGraphicsExtractor)extractor, f28, f29, 120.0F, 18.0F, 5.0F, i16);
                                }

                                Object stackResult = InventoryPresetComparison.Need.stackImpl(need);
                                float f30 = panelX + 7.0F;
                                float f31 = rowY + 2.0F;
                                HudDrawing.item((GuiGraphicsExtractor)extractor, (ItemStack)stackResult, f30, f31, 16.0F);
                                int countResult = InventoryPresetComparison.Need.countImpl(need);
                                String quantityText = ("×" + countResult);
                                float f32 = panelX + 128.0F - 9.0F;
                                float quantityWidth = UiDrawing.width(UiDrawing.face20, quantityText, 6.5F);
                                int i17 = f22 != 0.01F ? (!Float.isNaN(f22) && !Float.isNaN(0.01F) ? Float.compare(f22, 0.01F) : -1) : 0;
                                if (i17 > 0) {
                                    float obj16 = ((GuiShapeRenderer)SHAPES).opacity();
                                    Object obj17 = SHAPES;
                                    float f33 = obj16 * f22;
                                    ((GuiShapeRenderer)obj17).draw41(f33);
                                    float f34 = f32 - 3.5F;
                                    float f35 = rowY + 10.0F;
                                    int i18 = UiDrawing.accent();
                                    UiDrawing.render37((GuiGraphicsExtractor)extractor, "search", f34, f35, 7.0F, i18);
                                    ((GuiShapeRenderer)SHAPES).draw41(obj16);
                                }

                                float obj18 = 11.0F * f22;
                                float f36 = f32 - obj18;
                                FontRenderer.Face face3 = UiDrawing.face20;
                                float f37 = rowY + 10.0F;
                                int i19 = UiDrawing.white(0.9F);
                                int i20 = UiDrawing.mix(-1086613, i19, f22);
                                UiDrawing.measure10((GuiGraphicsExtractor)extractor, face3, quantityText, f36, f37, 6.5F, i20);
                                float f38 = f36 - quantityWidth - 4.0F;
                                float f39 = panelX + 27.0F;
                                float f40 = f38 - f39;
                                FontRenderer.Face face4 = UiDrawing.face15;
                                FontRenderer.Face face5 = UiDrawing.face15;
                                Object queryResult = InventoryPresetComparison.Need.queryImpl(need);
                                String clippedQuery = UiDrawing.resolveLabel5(face5, (String)queryResult, 7.0F, f40);
                                float f41 = panelX + 27.0F;
                                float f42 = rowY + 10.0F;
                                float f43 = 0.25F * f22;
                                int i21 = UiDrawing.white(0.75F + f43);
                                UiDrawing.text((GuiGraphicsExtractor)extractor, face4, clippedQuery, f41, f42, 7.0F, i21);
                            }
                        }

                        rowIndex++;
                    }
                }

                Object obj = missingRowHoverAmounts;
                Float f = 0.0F;
                ((List)obj).add(f);
            }
        } else {
            missingPanelHeight = 0.0F;
            hoveredMissingRow = -1;
        }
    }

    public static boolean supportsContainer(Object menu) {
        boolean chestMenuType = menu instanceof ChestMenu;
        return chestMenuType ? true : menu instanceof ShulkerBoxMenu;
    }

    public static void renderPresetButton(Object graphics, float left, float top, float width, int mouseX, int mouseY, float deltaSeconds) {
        float buttonX = presetButtonX(left, width);
        float buttonY = presetButtonY(top);
        Object label = presetButtonLabel();
        float f = mouseX;
        float f2 = mouseY;
        boolean flag = presetButtonHovered;
        boolean hovered = UiDrawing.evalCheck40(f, f2, buttonX, buttonY, flag, label);
        presetButtonHovered = hovered;
        float f3 = presetButtonHover;
        boolean flag2 = presetButtonHovered;
        float f4;
        if (flag2) {
            f4 = 1.0F;
        } else {
            f4 = 0.0F;
        }

        float hoverAmount = UiDrawing.approach(f3, f4, deltaSeconds, 16.0F);
        presetButtonHover = hoverAmount;
        float f5 = presetButtonExpansion;
        boolean flag3 = presetButtonHovered;
        float f6;
        if (flag3) {
            f6 = 1.0F;
        } else {
            f6 = 0.0F;
        }

        float expansion = UiDrawing.approach(f5, f6, deltaSeconds, 14.0F);
        presetButtonExpansion = expansion;
        float easedExpansion = UiDrawing.smooth(presetButtonExpansion);
        float f7 = (UiDrawing.calcScalar5(label) - 20.0F) * easedExpansion;
        float buttonWidth = 20.0F + f7;
        WorldBlurRenderer.request();
        WidgetDrawing.drawPanel((GuiGraphicsExtractor)graphics, buttonX, buttonY, buttonWidth, 20.0F, 6.0F);
        float f8 = presetButtonHover;
        int i = f8 != 0.01F ? (!Float.isNaN(f8) && !Float.isNaN(0.01F) ? Float.compare(f8, 0.01F) : -1) : 0;
        if (i > 0) {
            Object obj = SHAPES;
            float f9 = presetButtonHover;
            int i2 = UiDrawing.white(0.07F * f9);
            ((GuiShapeRenderer)obj).render191((GuiGraphicsExtractor)graphics, buttonX, buttonY, buttonWidth, 20.0F, 6.0F, i2);
        }

        Object obj2 = CHEST_ICON;
        float f10 = buttonX + 2.0F;
        float f11 = buttonY + 2.0F;
        HudDrawing.item((GuiGraphicsExtractor)graphics, (ItemStack)obj2, f10, f11, 16.0F);
        if (!((String)InventoryPresetStore.activeImpl(InventoryPresetStore.INSTANCE)).isEmpty()) {
            int obj3 = easedExpansion != 0.99F ? (!Float.isNaN(easedExpansion) && !Float.isNaN(0.99F) ? Float.compare(easedExpansion, 0.99F) : 1) : 0;
            if (obj3 < 0) {
                float previousOpacity = ((GuiShapeRenderer)SHAPES).opacity();
                Object obj4 = SHAPES;
                float f12 = 1.0F - easedExpansion;
                float f13 = previousOpacity * f12;
                ((GuiShapeRenderer)obj4).draw41(f13);
                Object obj5 = SHAPES;
                float f14 = buttonX + 20.0F - 6.5F;
                float f15 = buttonY + 2.5F;
                int i3 = UiDrawing.accent();
                ((GuiShapeRenderer)obj5).render191((GuiGraphicsExtractor)graphics, f14, f15, 3.5F, 3.5F, 1.75F, i3);
                ((GuiShapeRenderer)SHAPES).draw41(previousOpacity);
            }
        }

        int obj6 = easedExpansion != 0.01F ? (!Float.isNaN(easedExpansion) && !Float.isNaN(0.01F) ? Float.compare(easedExpansion, 0.01F) : -1) : 0;
        if (obj6 > 0) {
            ScreenRectangle previousClip = ((GuiShapeRenderer)SHAPES).resolveScreenRectangle2();
            Object obj7 = SHAPES;
            float f16 = buttonX + 20.0F - 1.0F;
            float f17 = buttonWidth - 20.0F + 1.0F;
            float f18 = Math.max(0.0F, f17);
            ((GuiShapeRenderer)obj7).render185((GuiGraphicsExtractor)graphics, f16, buttonY, f18, 20.0F);
            float f19 = buttonY + 10.0F;
            float f20 = (1.0F - easedExpansion) * 2.0F;
            float labelY = f19 + f20;
            if (((String)InventoryPresetStore.activeImpl(InventoryPresetStore.INSTANCE)).isEmpty()) {
                FontRenderer.Face obj8 = UiDrawing.face15;
                float f21 = buttonX + 20.0F + 1.0F;
                int i4 = UiDrawing.white(0.92F * easedExpansion);
                UiDrawing.text((GuiGraphicsExtractor)graphics, obj8, (String)label, f21, labelY, 7.5F, i4);
            } else {
                FontRenderer.Face obj9 = UiDrawing.face15;
                float f22 = buttonX + 20.0F + 1.0F;
                int i5 = UiDrawing.white(0.92F * easedExpansion);
                float prefixWidth = UiDrawing.text((GuiGraphicsExtractor)graphics, obj9, "Раскладка ", f22, labelY, 7.5F, i5);
                FontRenderer.Face face = UiDrawing.face15;
                int i6 = "Раскладка ".length();
                String presetName = ((String)label).substring(i6);
                float f23 = buttonX + 20.0F + 1.0F + prefixWidth;
                int i7 = UiDrawing.accent(easedExpansion);
                UiDrawing.text((GuiGraphicsExtractor)graphics, face, presetName, f23, labelY, 7.5F, i7);
            }

            ((GuiShapeRenderer)SHAPES).draw40(previousClip);
        }
    }

    public static void showStatus(Object message) {
        statusMessage = message;
        long nowMillis = System.currentTimeMillis();
        statusSinceMillis = nowMillis;
    }

    public static float presetButtonX(float left, float width) {
        return left + width - 4.0F - 20.0F;
    }

    public static void drawSlotBorder(Object graphics, int x, int y, int color) {
        int obj = x + 16;
        int i = y + 1;
        ((GuiGraphicsExtractor)graphics).fill(x, y, obj, i, color);
        int i2 = y + 15;
        int i3 = x + 16;
        int i4 = y + 16;
        ((GuiGraphicsExtractor)graphics).fill(x, i2, i3, i4, color);
        int i5 = y + 1;
        int i6 = x + 1;
        int i7 = y + 15;
        ((GuiGraphicsExtractor)graphics).fill(x, i5, i6, i7, color);
        int i8 = x + 15;
        int i9 = y + 1;
        int i10 = x + 16;
        int i11 = y + 15;
        ((GuiGraphicsExtractor)graphics).fill(i8, i9, i10, i11, color);
    }

    public static Object presetButtonLabel() {
        Object activeResult = InventoryPresetStore.activeImpl(InventoryPresetStore.INSTANCE);
        boolean empty = ((String)activeResult).isEmpty();
        String label;
        if (empty) {
            label = "Раскладка инвентаря";
        } else {
            String clippedName = UiDrawing.resolveLabel5(UiDrawing.face15, (String)activeResult, 7.5F, 72.0F);
            label = ("Раскладка " + clippedName);
        }

        return label;
    }

    public static float presetButtonY(float top) {
        return top + 4.0F;
    }

    public static Object desiredStackForSlot(Object slot, Object preset, Object minecraft) {
        boolean playerInventorySlot = ((Slot)slot).container instanceof Inventory;
        if (!playerInventorySlot) {
            return ItemStack.EMPTY;
        }

        int presetSlot = ((Slot)slot).getContainerSlot();
        if (presetSlot < 0 || presetSlot >= 36) {
            if (presetSlot == 40) {
                presetSlot = 36;
            } else {
                presetSlot = -1;
            }
        }

        return presetSlot >= 0 && InventoryPreset.hasSlotImpl(preset, presetSlot) ? InventoryPreset.stackImpl(preset, presetSlot, minecraft) : ItemStack.EMPTY;
    }

    public static Object effectPanelSize(Object screen, float left, float width) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return null;
        }

        Collection activeEffects = minecraft.player.getActiveEffects();
        int effectsLeft = (int)(left + width) + 2;
        int availableWidth = ((Screen)screen).width - effectsLeft;
        if (!activeEffects.isEmpty() && availableWidth >= 32) {
            int maximumWidth;
            if (availableWidth >= 120) {
                maximumWidth = availableWidth - 7;
            } else {
                maximumWidth = 32;
            }

            int panelWidth = 32;
            ClientLevel level = minecraft.level;
            float tickRate;
            if (level == null) {
                tickRate = 20.0F;
            } else {
                tickRate = minecraft.level.tickRateManager().tickrate();
            }

            if (maximumWidth > 32) {
                for (Object effectValue : activeEffects) {
                    MobEffectInstance effect = (MobEffectInstance)effectValue;
                    Object getEffectValue = effect.getEffect().value();
                    MutableComponent effectName = ((MobEffect)getEffectValue).getDisplayName().copy();
                    if (effect.getAmplifier() >= 1 && effect.getAmplifier() <= 9) {
                        MutableComponent amplifierPrefix = effectName.append(" ");
                        int amplifierLevel = effect.getAmplifier() + 1;
                        MutableComponent amplifierLabel = Component.translatable(("enchantment.level." + amplifierLevel));
                        amplifierPrefix.append(amplifierLabel);
                    }

                    int nameWidth = minecraft.font.width(effectName);
                    Font font = minecraft.font;
                    Component durationText = MobEffectUtil.formatDuration(effect, 1.0F, tickRate);
                    int durationWidth = font.width(durationText);
                    int textWidth = Math.max(nameWidth, durationWidth);
                    int entryWidth = 32 + textWidth + 7;
                    int clampedEntryWidth = Math.min(maximumWidth, entryWidth);
                    panelWidth = Math.max(panelWidth, clampedEntryWidth);
                }
            }

            int effectCount = activeEffects.size();
            int entrySpacing;
            if (effectCount > 5) {
                int spacingDivisor = activeEffects.size() - 1;
                entrySpacing = 132 / spacingDivisor;
            } else {
                entrySpacing = 33;
            }

            float[] bounds = new float[2];
            float boundsWidth = panelWidth;
            bounds[0] = boundsWidth;
            float boundsHeight = (activeEffects.size() - 1) * entrySpacing + 32;
            bounds[1] = boundsHeight;
            return bounds;
        } else {
            return null;
        }
    }

    static {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        SHAPES = instance;
        Item chest = Items.CHEST;
        ItemStack itemStack = new ItemStack(chest);
        CHEST_ICON = itemStack;
        List list = List.of();
        missingItems = list;
        ArrayList arrayList = new ArrayList();
        missingRowHoverAmounts = arrayList;
    }
}
