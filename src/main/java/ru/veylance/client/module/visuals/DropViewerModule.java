package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.hud.HudDrawing;
import ru.veylance.client.hud.HudRenderer;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModulePreviewAnimator;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.MultiSelectSetting;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.gui.UiDrawing;
import ru.veylance.client.gui.WidgetDrawing;
import ru.veylance.client.gui.WorldBlurRenderer;
import ru.veylance.client.util.WorldProjection;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.apache.commons.lang3.math.Fraction;
import org.joml.Vector3f;

public final class DropViewerModule extends ClientModule implements HudElement {
    private static final GuiShapeRenderer guiShapeRenderer29;
    private static final float ratio1434 = 22.0F;
    private static final float ratio1435 = 2.0F;
    private static final float ratio1436 = 5.0F;
    private static final float ratio1437 = 8.0F;
    private static final float ratio1438 = 17.0F;
    private static final float ratio1439 = 32.0F;
    private static final float ratio1440 = 28.0F;
    private static final float ratio1441 = 5.0F;
    private static final int count1114 = -9508952;
    private static final int count1115 = -11413;
    private static final int count1116 = -39296;
    private static final int count1117 = 9922967;
    private static final int count1118 = 13073227;
    private static final int count1119 = 7113983;
    private static final int count1120 = 27;
    private final BooleanSetting booleanSetting25 = new BooleanSetting("shulkers", "Shulker boxes", true);
    private final BooleanSetting bundlesSetting = new BooleanSetting("bundles", "Bundles", true);
    private final MultiSelectSetting showSetting = (MultiSelectSetting)this.addSetting(new MultiSelectSetting("show", "Show", List.of(this.booleanSetting25, this.bundlesSetting)));
    private final ChoiceSetting choiceSetting13 = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", List.of("Grid", "Compact"), "Grid"));
    private final BooleanSetting emptySetting = (BooleanSetting)this.addSetting(new BooleanSetting("empty", "Show empty", true));
    private final BooleanSetting tintSetting = (BooleanSetting)this.addSetting(new BooleanSetting("tint", "Container color", true));
    private final SliderSetting sliderSetting25 = (SliderSetting)this.addSetting(new SliderSetting("range", "Range", 8, 64, 1, 32, "blocks"));
    private final SliderSetting sliderSetting26 = (SliderSetting)this.addSetting(new SliderSetting("size", "Size", 60, 150, 5, 100, "%"));
    private final Map table97 = new HashMap();
    private final List entries130 = new ArrayList();
    private final WorldProjection worldProjection4 = new WorldProjection();
    private final Vector3f vector3f19 = new Vector3f();
    private Object state540;
    private long stamp429;

    public DropViewerModule() {
        super("dropviewer", "DropViewer", ModuleCategory.VISUALS, "hud-box", 0.0F, false);
    }

    @Override
    protected void onDisable() {
        this.table97.clear();
        this.entries130.clear();
        this.state540 = null;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level != null && minecraft.player != null) {
            if (this.state540 != level) {
                this.state540 = level;
                this.table97.clear();
                this.entries130.clear();
            }

            long obj = System.nanoTime();
            float f = this.stamp429 == 0L ? 0.016F : Math.max(0.0F, (float)(obj - this.stamp429) / 1.0E9F);
            float f2 = Math.min(0.05F, f);
            this.stamp429 = obj;
            boolean flag = this.isEnabled() && !ModulePreviewAnimator.INSTANCE.active();
            if (flag || !this.table97.isEmpty()) {
                if (flag) {
                    WorldBlurRenderer.request();
                }

                if (this.worldProjection4.capture(minecraft, graphics.guiWidth(), graphics.guiHeight())) {
                    for (DropViewerModule.Card card : (Iterable<DropViewerModule.Card>)(Object)(this.table97.values())) {
                        card.enabled447 = false;
                    }

                    if (flag) {
                        double obj6 = this.sliderSetting25.getValue().intValue();
                        double d = obj6 * obj6;
                        ArrayList list = new ArrayList();

                        for (Entity entity : level.entitiesForRendering()) {
                            if (entity instanceof ItemEntity itemEntity
                                && !itemEntity.getItem().isEmpty()
                                && !(itemEntity.distanceToSqr(minecraft.player) > d)
                                && this.classify(itemEntity.getItem()) != null) {
                                list.add(itemEntity);
                            }
                        }

                        list.sort(Comparator.comparingInt(((ToIntFunction)((_p0) -> ((ItemEntity)_p0).getId()))));
                        ArrayList list2 = new ArrayList(list.size());

                        for (ItemEntity itemEntity3 : (Iterable<ItemEntity>)(Object)(list)) {
                            boolean obj3 = false;

                            for (ItemEntity itemEntity2 : (Iterable<ItemEntity>)(Object)(list2)) {
                                if (itemEntity2.distanceToSqr(itemEntity3) < 1.44 && ItemStack.isSameItemSameComponents(itemEntity2.getItem(), itemEntity3.getItem())) {
                                    obj3 = true;
                                    break;
                                }
                            }

                            if (!obj3) {
                                list2.add(itemEntity3);
                            }
                        }

                        boolean obj8 = this.emptySetting.getValue();

                        for (ItemEntity itemEntity4 : (Iterable<ItemEntity>)(Object)(list2)) {
                            ItemStack item = itemEntity4.getItem();
                            DropViewerModule.Kind kind = this.classify(item);
                            if (kind != null) {
                                DropViewerModule.Card obj4 = (DropViewerModule.Card)this.table97.get(itemEntity4.getId());
                                if (obj4 == null || obj4.itemEntity1 != itemEntity4) {
                                    obj4 = new DropViewerModule.Card(itemEntity4);
                                    this.table97.put(itemEntity4.getId(), obj4);
                                }

                                obj4.sync(item, kind);
                                obj4.enabled447 = !obj4.enabled448 || obj8;
                            }
                        }
                    }

                    this.entries130.clear();
                    int i = graphics.guiWidth();
                    int i2 = graphics.guiHeight();
                    Iterator it = this.table97.values().iterator();

                    while (it.hasNext()) {
                        DropViewerModule.Card obj2 = (DropViewerModule.Card)it.next();
                        boolean flag4 = obj2.enabled447 && obj2.itemEntity1.isAlive() && !obj2.itemEntity1.isRemoved() && this.placeCard(obj2, level, deltaTracker, i, i2);
                        obj2.ratio1428 = flag4 ? Math.min(1.0F, obj2.ratio1428 + f2 / 0.16F) : Math.max(0.0F, obj2.ratio1428 - f2 / 0.12F);
                        if (obj2.ratio1428 <= 0.0F) {
                            if (!flag4) {
                                it.remove();
                            }
                        } else {
                            this.entries130.add(obj2);
                        }
                    }

                    if (!this.entries130.isEmpty()) {
                        float obj7 = HudRenderer.scale(i, i2);
                        DropViewerModule.Card card3 = findCrosshairFocus(this.entries130, i * 0.5F, i2 * 0.5F, obj7);
                        this.entries130.sort(Comparator.comparingInt(makeToIntFunction3(card3)).thenComparingDouble(((ToDoubleFunction)((_p0) -> DropViewerModule.readValue643((DropViewerModule.Card)_p0)))));
                        NameTagsModule nameTagsModule = (NameTagsModule)ModuleRegistry.INSTANCE.getByClass(NameTagsModule.class);
                        boolean flag5 = nameTagsModule != null && nameTagsModule.isEnabled() && !ModulePreviewAnimator.INSTANCE.active() && nameTagsModule.isValid29();
                        float f7 = this.sliderSetting26.getValue().intValue() / 100.0F;
                        boolean flag6 = "Compact".equals(this.choiceSetting13.getValue());
                        boolean flag7 = this.tintSetting.getValue();
                        float f8 = guiShapeRenderer29.opacity();

                        for (DropViewerModule.Card card2 : (Iterable<DropViewerModule.Card>)(Object)(this.entries130)) {
                            float obj5 = card2.ratio1428 * card2.ratio1428 * (3.0F - 2.0F * card2.ratio1428);
                            float f3 = obj7 * (0.9F + 0.1F * obj5) * Mth.clamp(1.2F - card2.ratio1432 / 50.0F, 0.7F, 1.1F);
                            float f4 = f3 * f7;
                            boolean flag2 = flag5 && card2.itemEntity1.distanceToSqr(minecraft.player) < 1024.0;
                            boolean flag3 = !flag2
                                && card2.itemEntity1.hasCustomName()
                                && card2.itemEntity1.isCustomNameVisible()
                                && card2.itemEntity1.distanceToSqr(minecraft.player) < 4096.0;
                            float f5 = flag2 ? 33.0F : (flag3 ? 18.0F : 4.0F);
                            float f6 = card2.ratio1430 - (1.0F - obj5) * 4.0F - f5 * f3;
                            guiShapeRenderer29.draw41(f8 * obj5);
                            graphics.pose().pushMatrix();
                            graphics.pose().translate(card2.ratio1429, f6);
                            graphics.pose().scale(f4, f4);
                            this.drawContainer(graphics, card2, flag6, flag7);
                            graphics.pose().popMatrix();
                        }

                        guiShapeRenderer29.draw41(f8);
                    }
                }
            }
        } else {
            this.table97.clear();
            this.entries130.clear();
            this.state540 = null;
        }
    }

    private boolean placeCard(DropViewerModule.Card card, ClientLevel level, DeltaTracker deltaTracker, int i, int i2) {
        ItemEntity obj = card.itemEntity1;
        float gameTimeDeltaPartialTick = deltaTracker.getGameTimeDeltaPartialTick(!level.tickRateManager().isEntityFrozen(obj));
        double d = Mth.lerp(gameTimeDeltaPartialTick, obj.xOld, obj.getX());
        double d2 = Mth.lerp(gameTimeDeltaPartialTick, obj.yOld, obj.getY());
        double d3 = Mth.lerp(gameTimeDeltaPartialTick, obj.zOld, obj.getZ());
        if (!this.worldProjection4.project(d, d2 + 0.75, d3, this.vector3f19)) {
            return false;
        }

        card.ratio1429 = this.vector3f19.x;
        card.ratio1430 = this.vector3f19.y;
        card.ratio1431 = this.worldProjection4.project(d, d2 + 0.15, d3, this.vector3f19) ? this.vector3f19.y : card.ratio1430 + 18.0F;
        card.ratio1432 = (float)Math.sqrt(this.worldProjection4.distanceSquared(d, d2, d3));
        return card.ratio1429 > -240.0F && card.ratio1429 < i + 240.0F && card.ratio1430 > -240.0F && card.ratio1430 < i2 + 240.0F;
    }

    private static DropViewerModule.Card findCrosshairFocus(List list, float f, float f2, float f3) {
        DropViewerModule.Card obj = null;
        float f4 = 84.0F * f3;
        float f5 = f4 * f4;

        for (DropViewerModule.Card card : (Iterable<DropViewerModule.Card>)(Object)(list)) {
            float obj2 = card.ratio1430 - 90.0F * f3;
            float f6 = Math.max(card.ratio1430, card.ratio1431);
            float f7 = Mth.clamp(f2, obj2, f6);
            float f8 = Math.max(0.0F, Math.abs(card.ratio1429 - f) - 20.0F * f3);
            float f9 = f2 - f7;
            float f10 = f8 * f8 + f9 * f9;
            if (f10 < f5) {
                f5 = f10;
                obj = card;
            }
        }

        return obj;
    }

    private void drawContainer(GuiGraphicsExtractor graphics, DropViewerModule.Card card, boolean flag, boolean flag2) {
        if (card.enabled448) {
            float obj5 = 10.0F + WidgetDrawing.width(WidgetDrawing.face23, "Пусто", 10.5F) + 10.0F;
            float f10 = -obj5 * 0.5F;
            float f12 = -20.0F;
            WidgetDrawing.drawPanel(graphics, f10, f12, obj5, 20.0F, 7.0F);
            if (flag2) {
                guiShapeRenderer29.outline(graphics, f10, f12, obj5, 20.0F, 7.0F, withAlpha(card.count1113, 72), 1.0F);
            }

            UiDrawing.measure8(graphics, WidgetDrawing.face23, "Пусто", 0.0F, f12 + 10.0F, 10.5F, WidgetDrawing.blendColor14());
        } else if (card.kind1 == DropViewerModule.Kind.SHULKER && !flag) {
            List obj4 = card.entries128;
            int i5 = Math.max(1, obj4.size() / 9);
            float f9 = 214.0F;
            float f11 = i5 * 22.0F + (i5 - 1) * 2.0F;
            float f13 = 10.0F + f9;
            float f14 = 10.0F + f11;
            float f15 = -f13 * 0.5F;
            float f16 = -f14;
            WidgetDrawing.drawPanel(graphics, f15, f16, f13, f14, 8.0F);
            if (flag2) {
                guiShapeRenderer29.outline(graphics, f15, f16, f13, f14, 8.0F, withAlpha(card.count1113, 88), 1.0F);
            }

            for (int i6 = 0; i6 < obj4.size(); i6++) {
                ItemStack obj6 = (ItemStack)obj4.get(i6);
                float f17 = f15 + 5.0F + i6 % 9 * 24.0F;
                float f18 = f16 + 5.0F + i6 / 9 * 24.0F;
                guiShapeRenderer29.render191(graphics, f17, f18, 22.0F, 22.0F, 4.0F, WidgetDrawing.white(obj6.isEmpty() ? 0.035F : 0.065F));
                if (!obj6.isEmpty()) {
                    drawSlotItem(graphics, obj6, f17, f18);
                }
            }
        } else {
            List obj = card.entries129;
            boolean flag3 = card.count1112 > 0;
            int i = obj.size() + (flag3 ? 1 : 0);
            int i2 = columnsFor(card.kind1, flag, i);
            int i3 = Math.max(1, (i + i2 - 1) / i2);
            boolean flag4 = card.kind1 == DropViewerModule.Kind.BUNDLE;
            float f = flag4 ? 6.0F : 0.0F;
            float f2 = i2 * 22.0F + (i2 - 1) * 2.0F;
            float f3 = i3 * 22.0F + (i3 - 1) * 2.0F;
            float f4 = 10.0F + f2;
            float f5 = 10.0F + f3 + f;
            float f6 = -f4 * 0.5F;
            float f7 = -f5;
            WidgetDrawing.drawPanel(graphics, f6, f7, f4, f5, 8.0F);
            if (flag2) {
                guiShapeRenderer29.outline(graphics, f6, f7, f4, f5, 8.0F, withAlpha(card.count1113, 88), 1.0F);
            }

            int obj2 = i3 * i2;

            for (int i4 = 0; i4 < obj2; i4++) {
                float obj3 = f6 + 5.0F + i4 % i2 * 24.0F;
                float f8 = f7 + 5.0F + i4 / i2 * 24.0F;
                if (i4 < obj.size()) {
                    guiShapeRenderer29.render191(graphics, obj3, f8, 22.0F, 22.0F, 4.0F, WidgetDrawing.white(0.065F));
                    drawSlotItem(graphics, (ItemStack)obj.get(i4), obj3, f8);
                } else if (flag3 && i4 == obj.size()) {
                    guiShapeRenderer29.render191(graphics, obj3, f8, 22.0F, 22.0F, 4.0F, WidgetDrawing.white(0.065F));
                    UiDrawing.measure8(graphics, WidgetDrawing.face28, "+" + card.count1112, obj3 + 11.0F, f8 + 11.0F, 8.5F, WidgetDrawing.blendColor16());
                } else if (!flag) {
                    guiShapeRenderer29.render191(graphics, obj3, f8, 22.0F, 22.0F, 4.0F, WidgetDrawing.white(0.03F));
                }
            }

            if (flag4) {
                float obj7 = f6 + 5.0F;
                float f19 = f7 + f5 - 5.0F - 2.2F;
                guiShapeRenderer29.render191(graphics, obj7, f19, f2, 2.2F, 1.1F, WidgetDrawing.white(0.1F));
                if (card.ratio1433 > 0.001F) {
                    int obj8 = card.ratio1433 >= 0.999F ? -39296 : 0xFF000000 | (flag2 ? card.count1113 : 7113983);
                    guiShapeRenderer29.render191(graphics, obj7, f19, Math.max(2.2F, f2 * card.ratio1433), 2.2F, 1.1F, obj8);
                }
            }
        }
    }

    private static int columnsFor(DropViewerModule.Kind kind, boolean flag, int i) {
        if (flag || kind == DropViewerModule.Kind.SHULKER) {
            return Math.min(9, Math.max(1, i));
        } else if (i <= 4) {
            return Math.max(1, i);
        } else if (i <= 8) {
            return 4;
        } else {
            return i <= 18 ? 6 : 9;
        }
    }

    private static void drawSlotItem(GuiGraphicsExtractor graphics, ItemStack stack, float f, float f2) {
        if (stack.isEnchanted()) {
            guiShapeRenderer29.render186(graphics, f - 1.0F, f2 - 1.0F, 24.0F, 24.0F, 6.0F, 1220506623, 3);
        }

        HudDrawing.item(graphics, stack, f + 2.5F, f2 + 2.5F - 0.5F, 17.0F);
        if (stack.isDamageableItem()) {
            float obj = Mth.clamp(1.0F - (float)stack.getDamageValue() / Math.max(1, stack.getMaxDamage()), 0.0F, 1.0F);
            int i = obj > 0.6F ? -9508952 : (obj > 0.3F ? -11413 : -39296);
            guiShapeRenderer29.render191(graphics, f + 3.0F, f2 + 22.0F - 3.0F, 16.0F, 1.8F, 0.9F, 822083583);
            if (obj > 0.001F) {
                guiShapeRenderer29.render191(graphics, f + 3.0F, f2 + 22.0F - 3.0F, Math.max(1.8F, 16.0F * obj), 1.8F, 0.9F, i);
            }
        } else if (isBundleItem(stack)) {
            float obj2 = Mth.clamp(BundleItem.getFullnessDisplay(stack), 0.0F, 1.0F);
            if (obj2 > 0.001F) {
                int obj4 = obj2 >= 0.999F ? -39296 : -9663233;
                guiShapeRenderer29.render191(graphics, f + 3.0F, f2 + 22.0F - 3.0F, 16.0F, 1.8F, 0.9F, 822083583);
                guiShapeRenderer29.render191(graphics, f + 3.0F, f2 + 22.0F - 3.0F, Math.max(1.8F, 16.0F * obj2), 1.8F, 0.9F, obj4);
            }
        }

        if (stack.getCount() > 1) {
            String obj3 = stack.getCount() >= 1000 ? stack.getCount() / 1000 + "k" : Integer.toString(stack.getCount());
            UiDrawing.measure10(graphics, UiDrawing.face17, obj3, f + 22.0F - 1.5F + 0.65F, f2 + 22.0F - 4.5F + 0.65F, 8.5F, -536870912);
            UiDrawing.measure10(graphics, UiDrawing.face17, obj3, f + 22.0F - 1.5F, f2 + 22.0F - 4.5F, 8.5F, -1);
        }
    }

    private DropViewerModule.Kind classify(ItemStack stack) {
        if (this.booleanSetting25.getValue() && isShulkerItem(stack)) {
            return DropViewerModule.Kind.SHULKER;
        } else {
            return this.bundlesSetting.getValue() && isBundleItem(stack) ? DropViewerModule.Kind.BUNDLE : null;
        }
    }

    private static boolean isShulkerItem(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof BlockItem && ((BlockItem)item).getBlock() instanceof ShulkerBoxBlock;
    }

    private static boolean isBundleItem(ItemStack stack) {
        return !isShulkerItem(stack) && (stack.getItem() instanceof BundleItem || stack.get(DataComponents.BUNDLE_CONTENTS) != null);
    }

    private static float bundleFullness(ItemStack stack, BundleContents bundleContents) {
        if (stack.getItem() instanceof BundleItem) {
            return Mth.clamp(BundleItem.getFullnessDisplay(stack), 0.0F, 1.0F);
        } else {
            return bundleContents == null ? 0.0F : (Float)bundleContents.weight().result().map(((Function)((_p0) -> DropViewerModule.readINSTANCE13((Fraction)_p0)))).orElse(0.0F);
        }
    }

    private static int shulkerTint(ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof BlockItem) {
            Block block = ((BlockItem)item).getBlock();
            if (block instanceof ShulkerBoxBlock) {
                DyeColor color = ((ShulkerBoxBlock)block).getColor();
                if (color != null) {
                    return readableTint(color.getTextureDiffuseColor() & 16777215);
                }
            }
        }

        return 9922967;
    }

    private static int bundleTint(ItemStack stack) {
        Item item = stack.getItem();

        for (DyeColor dyeColor : DyeColor.VALUES) {
            if (Items.DYED_BUNDLE.pick(dyeColor) == item) {
                return readableTint(dyeColor.getTextureDiffuseColor() & 16777215);
            }
        }

        return 13073227;
    }

    private static int readableTint(int i) {
        int obj = i >>> 16 & 0xFF;
        int i2 = i >>> 8 & 0xFF;
        int i3 = i & 0xFF;
        float f = 0.2126F * obj + 0.7152F * i2 + 0.0722F * i3;
        if (f >= 70.0F) {
            return i;
        }

        float obj2 = (70.0F - f) / 255.0F;
        int i4 = Math.min(255, Math.round(obj + (255 - obj) * obj2));
        int i5 = Math.min(255, Math.round(i2 + (255 - i2) * obj2));
        int i6 = Math.min(255, Math.round(i3 + (255 - i3) * obj2));
        return i4 << 16 | i5 << 8 | i6;
    }

    private static int withAlpha(int i, int i2) {
        return (i2 & 0xFF) << 24 | i & 16777215;
    }

    private static Float lmb_bundleFullness_0(Fraction fraction) {
        return Mth.clamp(fraction.floatValue(), 0.0F, 1.0F);
    }

    private static double lmb_extractRenderState_1(DropViewerModule.Card card) {
        return -card.ratio1432;
    }

    private static int lmb_extractRenderState_0(DropViewerModule.Card card, DropViewerModule.Card card2) {
        return card2 == card ? 1 : 0;
    }

    public static ToIntFunction makeToIntFunction3(DropViewerModule.Card card) {
        return (_p0) -> DropViewerModule.readValue641(card, (DropViewerModule.Card)_p0);
    }

    public static int readValue911(ItemStack stack) {
        return shulkerTint(stack);
    }

    public static int readValue912(ItemStack stack) {
        return bundleTint(stack);
    }

    public static float readValue918(ItemStack stack, BundleContents bundleContents) {
        return bundleFullness(stack, bundleContents);
    }

    public static int readValue641(DropViewerModule.Card card, DropViewerModule.Card card2) {
        return lmb_extractRenderState_0(card, card2);
    }

    public static double readValue643(DropViewerModule.Card card) {
        return lmb_extractRenderState_1(card);
    }

    public static Float readINSTANCE13(Fraction fraction) {
        return lmb_bundleFullness_0(fraction);
    }

    static {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        guiShapeRenderer29 = instance;
    }

    public static final class Card {
        public final ItemEntity itemEntity1;
        public boolean enabled447;
        public float ratio1428;
        public float ratio1429;
        public float ratio1430;
        public float ratio1431;
        public float ratio1432;
        public DropViewerModule.Kind kind1 = DropViewerModule.Kind.SHULKER;
        public ItemStack itemStack16 = ItemStack.EMPTY;
        public ItemContainerContents itemContainerContents1;
        public BundleContents bundleContents1;
        public List entries128 = List.of();
        public List entries129 = List.of();
        public int count1112;
        public boolean enabled448 = true;
        public float ratio1433;
        public int count1113 = 9922967;

        public Card(ItemEntity itemEntity) {
            this.itemEntity1 = itemEntity;
        }

        public void sync(ItemStack stack, DropViewerModule.Kind kind) {
            ItemContainerContents obj = stack.get(DataComponents.CONTAINER);
            BundleContents bundleContents = stack.get(DataComponents.BUNDLE_CONTENTS);
            if (stack != this.itemStack16 || this.kind1 != kind || obj != this.itemContainerContents1 || bundleContents != this.bundleContents1) {
                this.itemStack16 = stack;
                this.kind1 = kind;
                this.itemContainerContents1 = obj;
                this.bundleContents1 = bundleContents;
                this.count1112 = 0;
                if (kind == DropViewerModule.Kind.SHULKER) {
                    this.count1113 = DropViewerModule.readValue911(stack);
                    this.ratio1433 = 0.0F;
                    int i = obj == null ? 27 : Math.max(27, Math.min(54, (obj.size() + 8) / 9 * 9));
                    NonNullList nonNullList = NonNullList.withSize(i, ItemStack.EMPTY);
                    if (obj != null) {
                        obj.copyInto(nonNullList);
                    }

                    ArrayList obj2 = new ArrayList();

                    for (ItemStack stack2 : (Iterable<ItemStack>)(Object)(nonNullList)) {
                        if (!stack2.isEmpty()) {
                            obj2.add(stack2);
                        }
                    }

                    this.entries128 = List.copyOf(nonNullList);
                    this.entries129 = List.copyOf(obj2);
                    this.enabled448 = obj2.isEmpty();
                } else {
                    this.count1113 = DropViewerModule.readValue912(stack);
                    this.ratio1433 = DropViewerModule.readValue918(stack, bundleContents);
                    List list = bundleContents == null ? List.of() : bundleContents.items();
                    int i2 = list.size();
                    if (i2 == 0) {
                        this.entries128 = List.of();
                        this.entries129 = List.of();
                        this.enabled448 = true;
                    } else {
                        int obj4 = i2 > 27 ? 26 : i2;
                        ArrayList list2 = new ArrayList(obj4);

                        for (int i3 = 0; i3 < obj4; i3++) {
                            ItemStack obj3 = ((ItemStackTemplate)list.get(i3)).create();
                            if (!obj3.isEmpty()) {
                                list2.add(obj3);
                            }
                        }

                        this.count1112 = Math.max(0, i2 - obj4);
                        this.entries128 = List.of();
                        this.entries129 = List.copyOf(list2);
                        this.enabled448 = list2.isEmpty() && this.count1112 == 0;
                    }
                }
            }
        }
    }

    public enum Kind {
        SHULKER,
        BUNDLE;

        private static DropViewerModule.Kind[] $values() {
            return new DropViewerModule.Kind[]{SHULKER, BUNDLE};
        }
    }

}
