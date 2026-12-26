package ru.veylance.client.util;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.hud.HudDrawing;
import ru.veylance.client.hud.HudRenderer;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.misc.NameProtectModule;
import ru.veylance.client.module.visuals.NameTagsModule;
import ru.veylance.client.api.VeylanceApiClient;
import ru.veylance.client.gui.UiDrawing;
import ru.veylance.client.gui.WidgetDrawing;
import ru.veylance.client.gui.WorldBlurRenderer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.scores.PlayerTeam;
import org.joml.Vector3f;

public final class UiComponent6 implements HudElement {
    public static final UiComponent6 INSTANCE;
    private static final GuiShapeRenderer guiShapeRenderer31;
    private static final float ratio1662 = 12.0F;
    private static final float ratio1663 = 28.0F;
    private static final float ratio1664 = 4.0F;
    private static final float ratio1665 = 4.0F;
    private static final float ratio1666 = 3.0F;
    private static final float ratio1667 = 10.0F;
    private static final float ratio1668 = 4.0F;
    private static final float ratio1669 = 22.0F;
    private static final float ratio1670 = 5.0F;
    private static final float ratio1671 = 28.0F;
    private static final float ratio1672 = -38.0F;
    private static final EquipmentSlot[] equipmentSlotArray9;
    private static final float ratio1673 = 32.0F;
    private static final float ratio1674 = 13.0F;
    private static final float ratio1675 = 28.0F;
    private static final float ratio1676 = 21.0F;
    private static final float ratio1677 = 11.0F;
    private static final float ratio1678 = 14.0F;
    private final Map table108 = new HashMap();
    private final List entries152 = new ArrayList();
    private final WorldProjection worldProjection7 = new WorldProjection();
    private final Map table109 = new HashMap();
    private final List entries153 = new ArrayList();
    private final List entries154 = new ArrayList(4);
    private final Vector3f vector3f28 = new Vector3f();
    private final Vector3f vector3f29 = new Vector3f();
    private Object state563;
    private long stamp489;
    private static UUID uUID3;
    private List entries155 = List.of();
    private static final int count1218 = -9508952;
    private static final int count1219 = -11413;
    private static final int count1220 = -39296;
    private static final int count1221 = -3697942;
    private static final int count1222 = -45730;
    private static final Pattern pattern10;

    private int priority(ClientSupportTag tag) {
        if (uUID3 != null && uUID3.equals(tag.livingEntity6.getUUID())) {
            return 2;
        } else {
            return tag.livingEntity6 instanceof Player player && FriendsManager.INSTANCE.contains(player.getGameProfile().name()) ? 1 : 0;
        }
    }

    private UiComponent6() {
    }

    public List previewHandles() {
        return this.entries155;
    }

    public static boolean replacesVanilla(Entity entity) {
        Minecraft minecraft = Minecraft.getInstance();
        if (ModulePreviewAnimator.INSTANCE.active()) {
            return true;
        } else if (!(entity instanceof LivingEntity living)) {
            return false;
        } else {
            return !(ModuleRegistry.INSTANCE.getByClass(NameTagsModule.class) instanceof NameTagsModule nameTagsModule)
                ? false
                : nameTagsModule.isEnabled() && nameTagsModule.isValid28(minecraft, living);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        this.entries155 = List.of();
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null) {
            ClientModule clientModule = ModuleRegistry.INSTANCE.getByClass(NameTagsModule.class);
            if (clientModule instanceof NameTagsModule && ((NameTagsModule)clientModule).isEnabled()) {
                WorldBlurRenderer.request();
            }
        }

        ClientLevel level = minecraft.level;
        if (level != null && minecraft.player != null) {
            if (this.state563 != level) {
                this.state563 = level;
                this.table109.clear();
                this.table108.clear();
                uUID3 = null;
            }

            AttackAuraModule attackAuraModule = (AttackAuraModule)ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
            if (attackAuraModule != null && attackAuraModule.isEnabled() && attackAuraModule.resolveLivingEntity4() != null) {
                uUID3 = attackAuraModule.resolveLivingEntity4().getUUID();
            }

            long obj = System.nanoTime();
            float f = this.stamp489 == 0L ? 0.016F : Math.max(0.0F, (float)(obj - this.stamp489) / 1.0E9F);
            float f2 = Math.min(0.05F, f);
            this.stamp489 = obj;
            NameTagsModule nameTagsModule = (NameTagsModule)ModuleRegistry.INSTANCE.getByClass(NameTagsModule.class);
            if (nameTagsModule != null) {
                nameTagsModule.process307(f);
            }

            boolean obj2 = nameTagsModule != null && nameTagsModule.isEnabled();
            boolean flag = ModulePreviewAnimator.INSTANCE.active();
            float f3 = ModulePreviewAnimator.INSTANCE.selfTagVisibility();
            if ((obj2 || !(f3 <= 0.0F) || !this.table109.isEmpty() || !this.table108.isEmpty()) && this.worldProjection7.capture(minecraft, graphics.guiWidth(), graphics.guiHeight())) {
                HudDrawing.process132(obj);
                this.drawItems(graphics, minecraft, level, deltaTracker, obj2 && !flag && nameTagsModule.isValid29(), f2);
                if (!flag) {
                    this.drawParty(graphics, minecraft, level, deltaTracker);
                }

                for (ClientSupportTag tag : (Iterable<ClientSupportTag>)(Object)(this.table109.values())) {
                    tag.enabled483 = false;
                }

                if (obj2 && !flag) {
                    for (Entity entity : level.entitiesForRendering()) {
                        if (entity instanceof LivingEntity living && nameTagsModule.isValid28(minecraft, living)) {
                            this.want(living);
                        }
                    }
                }

                if (f3 > 0.0F) {
                    this.want(minecraft.player);
                }

                this.entries153.clear();
                Iterator it = this.table109.values().iterator();

                while (it.hasNext()) {
                    ClientSupportTag obj5 = (ClientSupportTag)it.next();
                    if (flag && obj5.livingEntity6 != minecraft.player) {
                        it.remove();
                    } else {
                        boolean obj6 = this.place(obj5, level, deltaTracker, graphics.guiWidth(), graphics.guiHeight())
                            && obj5.enabled483
                            && obj5.livingEntity6.isAlive()
                            && !obj5.livingEntity6.isRemoved();
                        if (obj5.livingEntity6 == minecraft.player) {
                            obj5.ratio1654 = obj6 ? f3 : 0.0F;
                        } else {
                            obj5.ratio1654 = obj6 ? Math.min(1.0F, obj5.ratio1654 + f2 / 0.16F) : Math.max(0.0F, obj5.ratio1654 - f2 / 0.12F);
                        }

                        if (obj5.ratio1654 <= 0.0F) {
                            if (!obj6) {
                                it.remove();
                            }
                        } else {
                            this.entries153.add(obj5);
                        }
                    }
                }

                if (!this.entries153.isEmpty()) {
                    this.entries153.sort(Comparator.comparingInt(makeToIntFunction2(this)).thenComparingDouble(((ToDoubleFunction)((_p0) -> UiComponent6.readValue607((ClientSupportTag)_p0)))));
                    boolean flag3 = nameTagsModule == null || nameTagsModule.isValid30();
                    float f14 = HudRenderer.scale(graphics.guiWidth(), graphics.guiHeight());
                    float f4 = guiShapeRenderer31.opacity();
                    ArrayList list = new ArrayList(3);

                    for (ClientSupportTag tag2 : (Iterable<ClientSupportTag>)(Object)(this.entries153)) {
                        boolean obj3 = uUID3 != null && uUID3.equals(tag2.livingEntity6.getUUID());
                        tag2.ratio1661 = obj3 ? Math.min(1.0F, tag2.ratio1661 + f2 / 0.35F) : Math.max(0.0F, tag2.ratio1661 - f2 / 0.3F);
                        float f5 = tag2.ratio1654 * tag2.ratio1654 * (3.0F - 2.0F * tag2.ratio1654);
                        label(minecraft, tag2);
                        guiShapeRenderer31.draw41(f4 * f5);
                        float f6 = f14 * (0.9F + 0.1F * f5);
                        float f7 = layoutOffsetScale(f14, tag2.ratio1660);
                        boolean flag2 = flag3 && tag2.livingEntity6 instanceof Player;
                        float f8 = tag2.ratio1655 + offsetX(nameTagsModule, NameTagsModule.LayoutPart.NAME) * f7;
                        float f9 = tag2.ratio1657 + offsetY(nameTagsModule, NameTagsModule.LayoutPart.NAME) * f7;
                        graphics.pose().pushMatrix();
                        graphics.pose().translate(f8, f9);
                        graphics.pose().scale(f6, f6);
                        float f10 = this.drawHead(graphics, tag2);
                        graphics.pose().popMatrix();
                        if (tag2.livingEntity6 == minecraft.player) {
                            list.add(handle(nameTagsModule, NameTagsModule.LayoutPart.NAME, f8, f9, f10, -38.0F, 28.0F, f6, f7));
                        }

                        if (flag2 && this.collectAll(tag2.livingEntity6)) {
                            float obj4 = tag2.ratio1655 + offsetX(nameTagsModule, NameTagsModule.LayoutPart.ARMOR) * f7;
                            float f11 = tag2.ratio1657 + offsetY(nameTagsModule, NameTagsModule.LayoutPart.ARMOR) * f7;
                            float f12 = -70.0F;
                            float f13 = this.stripWidth();
                            graphics.pose().pushMatrix();
                            graphics.pose().translate(obj4, f11);
                            graphics.pose().scale(f6, f6);
                            this.strip(graphics, f12, false);
                            graphics.pose().popMatrix();
                            if (tag2.livingEntity6 == minecraft.player) {
                                list.add(handle(nameTagsModule, NameTagsModule.LayoutPart.ARMOR, obj4, f11, f13, f12, 28.0F, f6, f7));
                            }
                        }

                        if (flag2 && tag2.livingEntity6 instanceof Player player2 && hasHands(player2)) {
                            float obj7 = tag2.ratio1656 + offsetX(nameTagsModule, NameTagsModule.LayoutPart.ITEMS) * f7;
                            float f15 = tag2.ratio1658 + offsetY(nameTagsModule, NameTagsModule.LayoutPart.ITEMS) * f7;
                            graphics.pose().pushMatrix();
                            graphics.pose().translate(obj7, f15);
                            graphics.pose().scale(f6, f6);
                            float[] floats = this.hands(graphics, player2, 4.0F);
                            graphics.pose().popMatrix();
                            if (tag2.livingEntity6 == minecraft.player) {
                                list.add(handle(nameTagsModule, NameTagsModule.LayoutPart.ITEMS, obj7, f15, floats[0], 4.0F, floats[1], f6, f7));
                            }
                        }
                    }

                    guiShapeRenderer31.draw41(f4);
                    this.entries155 = List.copyOf(list);
                }
            }
        } else {
            this.table109.clear();
            this.table108.clear();
            this.state563 = null;
        }
    }

    private void drawParty(GuiGraphicsExtractor graphics, Minecraft mc, ClientLevel level, DeltaTracker deltaTracker) {
        VeylanceApiClient.Party obj = VeylanceApiClient.party();
        if (obj != null) {
            float obj2 = HudRenderer.scale(graphics.guiWidth(), graphics.guiHeight());
            Vector3f vector3f = new Vector3f();
            String name = mc.getUser().getName();
            String str = level.dimension().identifier().toString();

            for (VeylanceApiClient.Member member : obj.members()) {
                if (member.pos() != null && !member.name().equalsIgnoreCase(name)) {
                    boolean obj3 = false;
                    Iterator it = level.players().iterator();

                    while (it.hasNext()) {
                        if (((Player)it.next()).getGameProfile().name().equalsIgnoreCase(member.name())) {
                            obj3 = true;
                            break;
                        }
                    }

                    if (!obj3) {
                        double[] obj5 = member.pos();
                        if (this.worldProjection7.project(obj5[0], obj5[1] + 2.1, obj5[2], vector3f)) {
                            float obj6 = (float)Math.sqrt(this.worldProjection7.distanceSquared(obj5[0], obj5[1], obj5[2]));
                            String str2 = NameProtectModule.resolveLabel46(member.name()) + "  " + Math.round(obj6) + "m";
                            cloudPill(graphics, vector3f.x, vector3f.y, obj2, member.leader() ? "crown" : "users", str2, member.leader() ? -674492 : -9508952);
                        }
                    }
                }
            }

            for (VeylanceApiClient.Mark mark : (Iterable<VeylanceApiClient.Mark>)(Object)(VeylanceApiClient.marks())) {
                if (mark.dim().equals(str) && this.worldProjection7.project(mark.x(), mark.y() + 0.3, mark.z(), vector3f)) {
                    float obj4 = (float)Math.sqrt(this.worldProjection7.distanceSquared(mark.x(), mark.y(), mark.z()));
                    float f = (float)(System.currentTimeMillis() - mark.at()) / 6000.0F;
                    if (!(f >= 1.0F)) {
                        String obj7 = mark.label().isEmpty() ? "Метка" : NameProtectModule.resolveLabel46(mark.label());
                        markPill(graphics, vector3f.x, vector3f.y, obj2, obj7, NameProtectModule.resolveLabel46(mark.from()), Math.round(obj4) + "m", f);
                    }
                }
            }
        }
    }

    private static void markPill(GuiGraphicsExtractor graphics, float f, float f2, float f3, String str, String str2, String str3, float f4) {
        float obj = f4 * 6000.0F;
        float f5 = Mth.clamp(obj / 180.0F, 0.0F, 1.0F);
        float f6 = Mth.clamp((6000.0F - obj) / 450.0F, 0.0F, 1.0F);
        float f7 = Math.min(f5, f6);
        float f13 = f7 * f7 * (3.0F - 2.0F * f7);
        if (!(f13 <= 0.01F)) {
            float obj2 = UiDrawing.width(UiDrawing.face16, str, 11.0F);
            float f8 = UiDrawing.width(UiDrawing.face15, str2 + " · " + str3, 9.0F);
            float f9 = 25.0F + Math.max(obj2, f8) + 10.0F;
            float f10 = guiShapeRenderer31.opacity();
            guiShapeRenderer31.draw41(f10 * f13);
            graphics.pose().pushMatrix();
            graphics.pose().translate(f, f2 - (1.0F - f5) * 6.0F);
            graphics.pose().scale(f3 * (0.92F + 0.08F * f13), f3 * (0.92F + 0.08F * f13));
            float f11 = -54.0F;
            WidgetDrawing.drawPanel(graphics, -f9 / 2.0F, f11, f9, 44.0F, 8.0F);
            UiDrawing.icon(graphics, "pin", -f9 / 2.0F + 6.0F, f11 + 22.0F - 8.0F, 12.0F, -674492);
            UiDrawing.text(graphics, UiDrawing.face16, str, -f9 / 2.0F + 25.0F, f11 + 14.0F, 11.0F, -1);
            UiDrawing.text(graphics, UiDrawing.face15, str2 + " · " + str3, -f9 / 2.0F + 25.0F, f11 + 28.0F, 9.0F, -6643020);
            float f12 = (f9 - 16.0F) * (1.0F - f4);
            guiShapeRenderer31.render191(graphics, -f9 / 2.0F + 8.0F, f11 + 44.0F - 5.0F, f9 - 16.0F, 1.5F, 0.75F, 587202559);
            guiShapeRenderer31.render191(graphics, -f9 / 2.0F + 8.0F, f11 + 44.0F - 5.0F, Math.max(1.5F, f12), 1.5F, 0.75F, -674492);
            guiShapeRenderer31.render191(graphics, -0.75F, f11 + 44.0F, 1.5F, 8.0F, 0.75F, alpha(-674492, 153));
            guiShapeRenderer31.render191(graphics, -2.5F, -2.5F, 5.0F, 5.0F, 2.5F, -674492);
            graphics.pose().popMatrix();
            guiShapeRenderer31.draw41(f10);
        }
    }

    private static void cloudPill(GuiGraphicsExtractor graphics, float f, float f2, float f3, String str, String str2, int i) {
        float obj = 26.0F + UiDrawing.width(UiDrawing.face16, str2, 11.0F) + 9.0F;
        graphics.pose().pushMatrix();
        graphics.pose().translate(f, f2);
        graphics.pose().scale(f3, f3);
        WidgetDrawing.drawPanel(graphics, -obj / 2.0F, -22.0F, obj, 22.0F, 7.0F);
        UiDrawing.icon(graphics, str, -obj / 2.0F + 8.0F, -17.0F, 12.0F, i);
        UiDrawing.text(graphics, UiDrawing.face16, str2, -obj / 2.0F + 26.0F, -11.0F, 11.0F, -1);
        guiShapeRenderer31.render191(graphics, -1.5F, 2.0F, 3.0F, 3.0F, 1.5F, i);
        graphics.pose().popMatrix();
    }

    private void drawItems(GuiGraphicsExtractor graphics, Minecraft mc, ClientLevel level, DeltaTracker deltaTracker, boolean flag, float f) {
        for (ItemHelperItemTag itemTag : (Iterable<ItemHelperItemTag>)(Object)(this.table108.values())) {
            itemTag.enabled482 = false;
        }

        if (flag) {
            ArrayList obj2 = new ArrayList();
            ArrayList list = new ArrayList();

            for (Entity entity : level.entitiesForRendering()) {
                if (entity instanceof ItemEntity itemEntity && !itemEntity.getItem().isEmpty() && itemEntity.distanceToSqr(mc.player) < 1024.0) {
                    list.add(itemEntity);
                }
            }

            list.sort(Comparator.comparingInt(((ToIntFunction)((_p0) -> ((ItemEntity)_p0).getId()))));
            HashMap map = new HashMap();

            for (ItemEntity itemEntity3 : (Iterable<ItemEntity>)(Object)(list)) {
                ItemEntity obj = null;

                for (ItemEntity itemEntity2 : (Iterable<ItemEntity>)(Object)(obj2)) {
                    if (itemEntity2.distanceToSqr(itemEntity3) < 1.44 && ItemStack.isSameItemSameComponents(itemEntity2.getItem(), itemEntity3.getItem())) {
                        obj = itemEntity2;
                        break;
                    }
                }

                if (obj == null) {
                    obj2.add(itemEntity3);
                    map.put(itemEntity3, itemEntity3.getItem().getCount());
                } else {
                    map.merge(obj, itemEntity3.getItem().getCount(), ((BiFunction)((_p0, _p1) -> new Integer(Integer.sum(((Integer)_p0).intValue(), ((Integer)_p1).intValue())))));
                }
            }

            for (ItemEntity itemEntity4 : (Iterable<ItemEntity>)(Object)(obj2)) {
                ItemHelperItemTag obj4 = (ItemHelperItemTag)this.table108.get(itemEntity4.getId());
                if (obj4 == null || obj4.itemEntity5 != itemEntity4) {
                    obj4 = new ItemHelperItemTag(itemEntity4);
                    this.table108.put(itemEntity4.getId(), obj4);
                }

                obj4.enabled482 = true;
                obj4.count1214 = (Integer)map.get(itemEntity4);
                obj4.itemStack18 = itemEntity4.getItem();
            }
        }

        this.entries152.clear();
        Iterator it = this.table108.values().iterator();

        while (it.hasNext()) {
            ItemHelperItemTag obj3 = (ItemHelperItemTag)it.next();
            boolean flag2 = obj3.enabled482 && obj3.itemEntity5.isAlive() && !obj3.itemEntity5.isRemoved() && this.placeItem(obj3, level, deltaTracker, graphics.guiWidth(), graphics.guiHeight());
            obj3.ratio1650 = flag2 ? Math.min(1.0F, obj3.ratio1650 + f / 0.16F) : Math.max(0.0F, obj3.ratio1650 - f / 0.12F);
            if (obj3.ratio1650 <= 0.0F) {
                if (!flag2) {
                    it.remove();
                }
            } else {
                this.entries152.add(obj3);
            }
        }

        if (!this.entries152.isEmpty()) {
            this.entries152.sort(Comparator.comparingDouble(((ToDoubleFunction)((_p0) -> UiComponent6.readValue608((ItemHelperItemTag)_p0)))));
            float f3 = HudRenderer.scale(graphics.guiWidth(), graphics.guiHeight());
            float f4 = guiShapeRenderer31.opacity();
            int i = NameProtectModule.version();

            for (ItemHelperItemTag itemTag2 : (Iterable<ItemHelperItemTag>)(Object)(this.entries152)) {
                Component styledHoverName = itemTag2.itemStack18.getStyledHoverName();
                if (!styledHoverName.equals(itemTag2.state558) || itemTag2.count1215 != i) {
                    itemTag2.state558 = styledHoverName;
                    itemTag2.count1215 = i;
                    itemTag2.line1 = UiComponent11.of(NameProtectModule.resolveComponent3(styledHoverName), -1, 13.0F);
                }

                float obj5 = itemTag2.ratio1650 * itemTag2.ratio1650 * (3.0F - 2.0F * itemTag2.ratio1650);
                float f2 = f3 * (0.9F + 0.1F * obj5) * Mth.clamp(1.2F - itemTag2.ratio1653 / 50.0F, 0.7F, 1.1F);
                guiShapeRenderer31.draw41(f4 * obj5);
                graphics.pose().pushMatrix();
                graphics.pose().translate(itemTag2.ratio1651, itemTag2.ratio1652 - (1.0F - obj5) * 4.0F);
                graphics.pose().scale(f2, f2);
                itemPill(graphics, itemTag2);
                graphics.pose().popMatrix();
            }

            guiShapeRenderer31.draw41(f4);
        }
    }

    private boolean placeItem(ItemHelperItemTag itemTag, ClientLevel level, DeltaTracker deltaTracker, int i, int i2) {
        ItemEntity obj = itemTag.itemEntity5;
        float gameTimeDeltaPartialTick = deltaTracker.getGameTimeDeltaPartialTick(!level.tickRateManager().isEntityFrozen(obj));
        double d = Mth.lerp(gameTimeDeltaPartialTick, obj.xOld, obj.getX());
        double d2 = Mth.lerp(gameTimeDeltaPartialTick, obj.yOld, obj.getY());
        double d3 = Mth.lerp(gameTimeDeltaPartialTick, obj.zOld, obj.getZ());
        if (!this.worldProjection7.project(d, d2 + 0.75, d3, this.vector3f28)) {
            return false;
        }

        itemTag.ratio1651 = this.vector3f28.x;
        itemTag.ratio1652 = this.vector3f28.y;
        itemTag.ratio1653 = (float)Math.sqrt(this.worldProjection7.distanceSquared(d, d2, d3));
        return itemTag.ratio1651 > -120.0F && itemTag.ratio1651 < i + 120.0F && itemTag.ratio1652 > -120.0F && itemTag.ratio1652 < i2 + 120.0F;
    }

    private static void itemPill(GuiGraphicsExtractor graphics, ItemHelperItemTag itemTag) {
        float obj = itemTag.line1.width();
        float f = 34.0F + obj + 10.0F;
        float f2 = -f / 2.0F;
        float f3 = -28.0F;
        WidgetDrawing.drawPanel(graphics, f2, f3, f, 28.0F, 8.0F);
        float f4 = f2 + 5.0F;
        float f5 = f3 + 3.5F;
        if (itemTag.itemStack18.isEnchanted()) {
            guiShapeRenderer31.render186(graphics, f4 - 2.0F, f5 - 2.0F, 25.0F, 25.0F, 8.0F, 1438610431, 3);
        }

        HudDrawing.item(graphics, itemTag.itemStack18, f4, f5, 21.0F);
        if (itemTag.count1214 > 1) {
            String obj2 = itemTag.count1214 >= 10000 ? itemTag.count1214 / 1000 + "k" : Integer.toString(itemTag.count1214);
            float f6 = UiDrawing.width(UiDrawing.face17, obj2, 9.5F) + 7.0F;
            float f7 = f4 + 21.0F + 3.0F - f6;
            float f8 = f3 + 28.0F - 13.0F;
            guiShapeRenderer31.render191(graphics, f7, f8, f6, 13.0F, 4.0F, -351597292);
            UiDrawing.measure8(graphics, UiDrawing.face17, obj2, f7 + f6 / 2.0F, f8 + 6.5F, 9.5F, -1);
        }

        UiComponent11.draw(graphics, itemTag.line1, f4 + 21.0F + 8.0F, f3 + 14.0F - 6.5F, 13.0F);
    }

    public static float layoutOffsetScale(float f, float f2) {
        return Float.isFinite(f) && f > 0.0F ? f : 0.0F;
    }

    private static float offsetX(NameTagsModule nameTagsModule, NameTagsModule.LayoutPart layoutPart) {
        return nameTagsModule == null ? 0.0F : nameTagsModule.compute225(layoutPart);
    }

    private static float offsetY(NameTagsModule nameTagsModule, NameTagsModule.LayoutPart layoutPart) {
        return nameTagsModule == null ? 0.0F : nameTagsModule.compute226(layoutPart);
    }

    private static ClientSupportPreviewHandle handle(
        NameTagsModule nameTagsModule, NameTagsModule.LayoutPart layoutPart, float f, float f2, float f3, float f4, float f5, float f6, float f7
    ) {
        return new ClientSupportPreviewHandle(
            layoutPart, f - f3 * f6 / 2.0F, f2 + f4 * f6, f3 * f6, f5 * f6, f6, f7, offsetX(nameTagsModule, layoutPart), offsetY(nameTagsModule, layoutPart)
        );
    }

    private void want(LivingEntity living) {
        ClientSupportTag obj = (ClientSupportTag)this.table109.get(living.getId());
        if (obj == null || obj.livingEntity6 != living) {
            obj = new ClientSupportTag(living);
            this.table109.put(living.getId(), obj);
        }

        obj.enabled483 = true;
    }

    private boolean place(ClientSupportTag tag, ClientLevel level, DeltaTracker deltaTracker, int i, int i2) {
        LivingEntity obj = tag.livingEntity6;
        float gameTimeDeltaPartialTick = deltaTracker.getGameTimeDeltaPartialTick(!level.tickRateManager().isEntityFrozen(obj));
        double d = Mth.lerp(gameTimeDeltaPartialTick, obj.xOld, obj.getX());
        double d2 = Mth.lerp(gameTimeDeltaPartialTick, obj.yOld, obj.getY());
        double d3 = Mth.lerp(gameTimeDeltaPartialTick, obj.zOld, obj.getZ());
        double d4 = d2 + obj.getBbHeight() + 0.1;
        double d5 = obj.getBbWidth() * 0.5 + 0.06;
        if (!this.worldProjection7.project(d, d4, d3, this.vector3f28)) {
            return false;
        }

        tag.ratio1655 = this.vector3f28.x;
        tag.ratio1657 = this.vector3f28.y;
        tag.ratio1660 = this.worldProjection7.project(d, d2 + obj.getBbHeight() * 0.5, d3, this.vector3f29) ? this.vector3f29.z : this.vector3f28.z;
        if (this.worldProjection7.project(d, d2, d3, this.vector3f29)) {
            tag.ratio1656 = this.vector3f29.x;
            tag.ratio1658 = Math.max(this.vector3f29.y, this.vector3f28.y);
        } else {
            tag.ratio1656 = this.vector3f28.x;
            tag.ratio1658 = this.vector3f28.y;
        }

        for (int i3 = 0; i3 < 4; i3++) {
            double obj2 = d + ((i3 & 1) == 0 ? -d5 : d5);
            double d6 = d3 + ((i3 & 2) == 0 ? -d5 : d5);
            if (this.worldProjection7.project(obj2, d4, d6, this.vector3f29)) {
                tag.ratio1657 = Math.min(tag.ratio1657, this.vector3f29.y);
            }

            if (this.worldProjection7.project(obj2, d2, d6, this.vector3f29)) {
                tag.ratio1658 = Math.max(tag.ratio1658, this.vector3f29.y);
            }
        }

        tag.ratio1659 = (float)Math.sqrt(this.worldProjection7.distanceSquared(d, d2 + obj.getBbHeight() * 0.5, d3));
        return tag.ratio1655 > -160.0F && tag.ratio1655 < i + 160.0F && tag.ratio1657 > -160.0F && tag.ratio1657 < i2 + 160.0F;
    }

    private static int healthColor(float f) {
        return f > 14.0F ? -9508952 : (f >= 7.0F ? -11413 : -39296);
    }

    private static int alpha(int i, int i2) {
        return i2 << 24 | i & 16777215;
    }

    private float drawHead(GuiGraphicsExtractor graphics, ClientSupportTag tag) {
        Minecraft obj = Minecraft.getInstance();
        LivingEntity living = tag.livingEntity6;
        float f = DisplayedEntityHealth.health(living);
        float f2 = DisplayedEntityHealth.absorption(living);
        boolean flag = living instanceof Player;
        PlayerInfo playerInfo = flag && obj.getConnection() != null ? obj.getConnection().getPlayerInfo(living.getUUID()) : null;
        boolean flag2 = living instanceof Mannequin || flag && playerInfo == null && living != obj.player;
        boolean flag7;
        if (living instanceof Player player2 && FriendsManager.INSTANCE.contains(player2.getGameProfile().name())) {
            flag7 = true;
        } else {
            flag7 = false;
        }

        boolean obj2 = flag7;
        float f12 = tag.ratio1661;
        float f3 = f12 * f12 * (3.0F - 2.0F * f12);
        boolean flag3 = f3 > 0.01F;
        Object obj4 = tag.state559;
        String str6;
        if (obj4 instanceof Component) {
            str6 = ((Component)obj4).getString();
        } else {
            str6 = "";
        }

        obj4 = tag.state561;
        String str8;
        if (obj4 instanceof Component) {
            str8 = ((Component)obj4).getString();
        } else {
            str8 = "";
        }

        String obj3 = str6 + " " + str8;
        boolean flag6 = flag && !flag2 && pattern10.matcher(obj3).find();
        if (flag && !flag2 && living instanceof Player player4 && VeylanceApiClient.user(player4.getGameProfile().name())) {
            flag7 = true;
        } else {
            flag7 = false;
        }

        boolean obj8 = flag7;
        String str7 = obj8 ? VeylanceApiClient.role(((Player)living).getGameProfile().name()) : null;
        boolean flag4 = str7 != null && str7.toLowerCase(Locale.ROOT).startsWith("dev");
        String str = obj2 ? "" : (flag6 ? "MOD" : (flag2 ? "NPC" : (flag4 ? "DEV.VEYLANCE" : (obj8 ? "VEYLANCE" : ""))));
        String str2 = obj2 ? "users" : (flag6 ? "crown" : (obj8 ? "moon" : "chip"));
        int i = obj2 ? -9508952 : (flag6 ? -3697942 : (flag4 ? -2640641 : (obj8 ? -4603137 : -1)));
        boolean flag5 = tag.ratio1659 > 30.0F;
        String str3 = f == Math.round(f) ? String.valueOf(Math.round(f)) : String.format(Locale.ROOT, "%.1f", f);
        String str4 = f2 >= 0.5F ? "+" + Math.round(f2) : "";
        String str5 = tag.ratio1659 < 10.0F ? String.format(Locale.ROOT, "%.1fm", tag.ratio1659) : Math.round(tag.ratio1659) + "m";
        float f4 = tag.line5.width();
        if (!tag.line4.isEmpty()) {
            f4 += tag.line4.width() + 4.0F;
        }

        if (!tag.line6.isEmpty()) {
            f4 += tag.line6.width() + 4.0F;
        }

        float obj5 = str.isEmpty() ? 0.0F : 17.0F + UiDrawing.width(UiDrawing.face17, str, 9.0F) + 5.0F;
        float f5 = flag2
            ? 0.0F
            : 13.0F + UiDrawing.width(UiDrawing.face17, str3, 11.5F) + (str4.isEmpty() ? 0.0F : 3.0F + UiDrawing.width(UiDrawing.face17, str4, 10.0F));
        float f6 = 10.0F + UiDrawing.width(UiDrawing.face16, str5, 9.5F);
        float f7 = 30.0F + (obj5 > 0.0F ? obj5 + 7.0F : 0.0F) + f4 + (f5 > 0.0F ? 7.0F + f5 : 0.0F) + 7.0F + f6 + 9.0F;
        float f8 = -f7 / 2.0F;
        float f9 = -38.0F;
        WidgetDrawing.drawPanel(graphics, f8, f9, f7, 28.0F, 8.0F);
        if (obj2) {
            guiShapeRenderer31.render191(graphics, f8, f9, f7, 28.0F, 8.0F, alpha(-9508952, 77));
        }

        if (flag3) {
            guiShapeRenderer31.render191(graphics, f8, f9, f7, 28.0F, 8.0F, alpha(-45730, Math.round(26.0F * f3)));
        }

        float obj6 = f8 + 5.0F;
        float f10 = f9 + 14.0F;
        if (living instanceof Player player3) {
            HudDrawing.render133(graphics, obj, player3, obj6, f10 - 9.0F, 18.0F);
        } else {
            guiShapeRenderer31.render191(graphics, obj6, f10 - 9.0F, 18.0F, 18.0F, 4.0F, 654311423);
        }

        float obj9 = obj6 + 25.0F;
        if (obj5 > 0.5F) {
            float obj10 = guiShapeRenderer31.opacity();
            float f11 = flag3 ? f3 : 1.0F;
            ScreenRectangle screenRectangle = guiShapeRenderer31.resolveScreenRectangle2();
            guiShapeRenderer31.render185(graphics, obj9, f10 - 8.0F, obj5, 16.0F);
            guiShapeRenderer31.render191(graphics, obj9, f10 - 7.5F, obj5, 15.0F, 4.0F, alpha(i, 41));
            guiShapeRenderer31.draw41(obj10 * f11);
            UiDrawing.icon(graphics, str2, obj9 + 5.0F, f10 - 4.5F, 9.0F, i);
            UiDrawing.text(graphics, UiDrawing.face17, str, obj9 + 17.0F, f10, 9.0F, i);
            guiShapeRenderer31.draw41(obj10);
            guiShapeRenderer31.draw40(screenRectangle);
            obj9 += obj5 + 7.0F * f11;
        }

        float obj11 = guiShapeRenderer31.opacity();
        if (flag2) {
            guiShapeRenderer31.draw41(obj11 * 0.5F);
        }

        float obj12 = f10 - 6.0F - 1.5F;
        if (!tag.line4.isEmpty()) {
            obj9 += UiComponent11.draw(graphics, tag.line4, obj9, obj12, 12.0F) + 4.0F;
        }

        float var47x = obj9 + UiComponent11.draw(graphics, tag.line5, obj9, obj12, 12.0F);
        if (!tag.line6.isEmpty()) {
            var47x += 4.0F + UiComponent11.draw(graphics, tag.line6, var47x + 4.0F, obj12, 12.0F);
        }

        guiShapeRenderer31.draw41(obj11);
        int i2 = healthColor(f);
        if (f5 > 0.0F) {
            obj6 = var47x + 7.0F;
            UiDrawing.icon(graphics, "heartf", obj6, f10 - 5.0F, 10.0F, i2);
            obj6 += 13.0F;
            float f13 = obj6 + UiDrawing.text(graphics, UiDrawing.face17, str3, obj6, f10, 11.5F, i2);
            if (!str4.isEmpty()) {
                UiDrawing.text(graphics, UiDrawing.face17, str4, f13 + 3.0F, f10, 10.0F, -11413);
            }
        }

        float obj7 = f8 + f7 - 9.0F - f6;
        guiShapeRenderer31.render191(graphics, obj7, f10 - 8.0F, f6, 16.0F, 4.0F, 318767103);
        UiDrawing.text(graphics, UiDrawing.face16, str5, obj7 + 5.0F, f10, 9.5F, -1711276033);
        return f7;
    }

    private boolean collectAll(LivingEntity living) {
        this.entries154.clear();

        for (EquipmentSlot equipmentSlot : NameTagsModule.equipmentSlotArray8) {
            ItemStack itemBySlot = living.getItemBySlot(equipmentSlot);
            if (!itemBySlot.isEmpty()) {
                this.entries154.add(itemBySlot);
            }
        }

        for (EquipmentSlot equipmentSlot2 : equipmentSlotArray9) {
            ItemStack itemBySlot2 = living.getItemBySlot(equipmentSlot2);
            if (!itemBySlot2.isEmpty()) {
                this.entries154.add(itemBySlot2);
            }
        }

        return !this.entries154.isEmpty();
    }

    private boolean collect(LivingEntity living, EquipmentSlot[] equipmentSlotArr) {
        this.entries154.clear();

        for (EquipmentSlot equipmentSlot : equipmentSlotArr) {
            ItemStack itemBySlot = living.getItemBySlot(equipmentSlot);
            if (!itemBySlot.isEmpty()) {
                this.entries154.add(itemBySlot);
            }
        }

        return !this.entries154.isEmpty();
    }

    private void strip(GuiGraphicsExtractor graphics, float f, boolean flag) {
        float obj = this.stripWidth();
        float f2 = -obj / 2.0F;
        WidgetDrawing.drawPanel(graphics, f2, f, obj, 28.0F, 7.0F);

        for (int i = 0; i < this.entries154.size(); i++) {
            ItemStack obj2 = (ItemStack)this.entries154.get(i);
            float f3 = f2 + 5.0F + i * 22.0F;
            if (obj2.isEnchanted()) {
                guiShapeRenderer31.render186(graphics, f3 - 1.0F, f + 1.0F, 22.0F, 22.0F, 8.0F, 1438610431, 3);
            }

            HudDrawing.item(graphics, obj2, f3 + 2.0F, f + 4.0F, 16.0F);
            if (obj2.isDamageableItem()) {
                float obj3 = 1.0F - (float)obj2.getDamageValue() / Math.max(1, obj2.getMaxDamage());
                int i2 = obj3 > 0.6F ? -9508952 : (obj3 > 0.3F ? -11413 : -39296);
                guiShapeRenderer31.render191(graphics, f3 + 3.0F, f + 22.0F, 14.0F, 2.0F, 1.0F, 654311423);
                guiShapeRenderer31.render191(graphics, f3 + 3.0F, f + 22.0F, 14.0F * obj3, 2.0F, 1.0F, i2);
            } else if (obj2.getCount() > 1) {
                String obj4 = Integer.toString(obj2.getCount());
                float f4 = f3 + 19.0F - HudDrawing.invoke6(obj4, 9.0F);
                HudDrawing.text(graphics, obj4, f4, f + 14.0F, 9.0F, -1);
            }
        }
    }

    private static boolean hasHands(Player player) {
        return !player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty();
    }

    private float[] hands(GuiGraphicsExtractor graphics, Player player, float f) {
        boolean obj = player.getMainArm() == HumanoidArm.RIGHT;
        ItemStack stack = obj ? player.getMainHandItem() : player.getOffhandItem();
        ItemStack stack2 = obj ? player.getOffhandItem() : player.getMainHandItem();
        ItemStack[] stackArr = new ItemStack[]{stack, stack2};
        ClientSupportLine[] lineArr = new ClientSupportLine[2];
        float f2 = 0.0F;
        int i = 0;

        for (int i2 = 0; i2 < 2; i2++) {
            if (!stackArr[i2].isEmpty()) {
                MutableComponent obj2 = stackArr[i2].getStyledHoverName().copy();
                if (stackArr[i2].getCount() > 1) {
                    obj2.append(Component.literal(" ×" + stackArr[i2].getCount()).withStyle(ChatFormatting.WHITE).withStyle(((UnaryOperator)((_p0) -> UiComponent6.readValue609((Style)_p0)))));
                }

                lineArr[i2] = UiComponent11.of(NameProtectModule.resolveComponent3(obj2), -1, 11.0F);
                if (lineArr[i2].isEmpty()) {
                    lineArr[i2] = null;
                } else {
                    f2 = Math.max(f2, lineArr[i2].width());
                    i++;
                }
            }
        }

        float obj3 = f;

        for (ClientSupportLine line : lineArr) {
            if (line != null) {
                UiComponent11.draw(graphics, line, -line.width() / 2.0F, obj3, 11.0F);
                obj3 += 14.0F;
            }
        }

        return new float[]{f2, i * 14.0F};
    }

    private float stripWidth() {
        return 10.0F + this.entries154.size() * 22.0F - 2.0F;
    }

    private static void label(Minecraft mc, ClientSupportTag tag) {
        int obj = NameProtectModule.version();
        if (tag.livingEntity6 instanceof Player player) {
            String obj3 = player.getGameProfile().name();
            PlayerTeam team = player.getTeam();
            Component component = team == null ? null : team.getPlayerPrefix();
            Component component2 = team == null ? null : team.getPlayerSuffix();
            PlayerInfo playerInfo = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(player.getUUID());
            Component component3 = playerInfo == null ? null : playerInfo.getTabListDisplayName();
            int i = team != null && team.getColor().isPresent() ? 0xFF000000 | team.getColor().get().rgb() : -1;
            if (FriendsManager.INSTANCE.contains(obj3)) {
                i = -5898380;
            }

            if (component != tag.state559 || component2 != tag.state560 || component3 != tag.state561 || !obj3.equals(tag.state562) || i != tag.count1216 || obj != tag.count1217) {
                tag.state559 = component;
                tag.state560 = component2;
                tag.state561 = component3;
                tag.state562 = obj3;
                tag.count1216 = i;
                tag.count1217 = obj;
                tag.line4 = UiComponent11.of(NameProtectModule.resolveComponent3(component), -1, 12.0F);
                tag.line6 = UiComponent11.of(NameProtectModule.resolveComponent3(component2), -1, 12.0F);
                if (tag.line4.isEmpty() && tag.line6.isEmpty() && component3 != null) {
                    ClientSupportLine[] obj2 = UiComponent11.around(UiComponent11.of(component3, -1, 12.0F), obj3, 12.0F);
                    tag.line4 = obj2[0];
                    tag.line6 = obj2[1];
                }

                tag.line5 = UiComponent11.plain(NameProtectModule.resolveLabel46(obj3), i, 12.0F);
            }
        } else {
            Component name = tag.livingEntity6.getName();
            if (!name.equals(tag.state562) || obj != tag.count1217) {
                tag.state562 = name;
                tag.count1217 = obj;
                tag.line5 = UiComponent11.of(NameProtectModule.resolveComponent3(name), -1, 12.0F);
            }
        }
    }

    private static Style lmb_hands_0(Style style) {
        return style.withItalic(false);
    }

    private static double lmb_drawItems_0(ItemHelperItemTag itemTag) {
        return -itemTag.ratio1653;
    }

    private static double lmb_extractRenderState_0(ClientSupportTag tag) {
        return -tag.ratio1659;
    }

    public static ToIntFunction makeToIntFunction2(UiComponent6 cls_0321) {
        return (_p0) -> UiComponent6.readValue606(cls_0321, (ClientSupportTag)_p0);
    }

    public static int readValue606(UiComponent6 cls_0321, ClientSupportTag tag) {
        return cls_0321.priority(tag);
    }

    public static double readValue607(ClientSupportTag tag) {
        return lmb_extractRenderState_0(tag);
    }

    public static double readValue608(ItemHelperItemTag itemTag) {
        return lmb_drawItems_0(itemTag);
    }

    public static Style readValue609(Style style) {
        return lmb_hands_0(style);
    }

    static {
        UiComponent6 instance = new UiComponent6();
        INSTANCE = instance;
        GuiShapeRenderer instance2 = GuiShapeRenderer.INSTANCE;
        guiShapeRenderer31 = instance2;
        EquipmentSlot[] equipmentSlotArr = new EquipmentSlot[2];
        EquipmentSlot mainhand = EquipmentSlot.MAINHAND;
        equipmentSlotArr[0] = mainhand;
        EquipmentSlot offhand = EquipmentSlot.OFFHAND;
        equipmentSlotArr[1] = offhand;
        equipmentSlotArray9 = equipmentSlotArr;
        Pattern pattern = Pattern.compile("(?iu)(moder|модер|admin|админ|helper|хелпер|owner|овнер|staff|стафф|support|саппорт|\\bmod\\b)");
        pattern10 = pattern;
    }
}
