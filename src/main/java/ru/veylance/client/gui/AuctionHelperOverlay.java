package ru.veylance.client.gui;
import ru.veylance.client.module.misc.AhHelperModule;
import ru.veylance.client.util.AutoBuyManager;
import ru.veylance.client.hud.NotificationsHudWidget;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector2i;
import ru.veylance.mixin.AbstractContainerScreenAccessor1;
import ru.veylance.client.util.RecordSupport;

public final class AuctionHelperOverlay {
    private static final Object state237;
    private static final float ratio1267 = 146.0F;
    private static final float ratio1268 = 27.0F;
    private static final float ratio1269 = 5.0F;
    private static final float ratio1270 = 36.0F;
    private static final int count586 = 85;
    private static Object state238;
    private static long stamp170;
    private static float ratio1271;
    private static float ratio1272;
    private static float ratio1273;
    private static float ratio1274;
    private static Object state239;
    private static Object state240;
    private static Object state241;
    private static Object state242;
    private static int count587 = -1;
    private static long stamp171;
    private static long stamp172;
    private static int count588 = -1;
    private static Object state243;
    private static Object state244 = "";
    private static long stamp173;
    private static long stamp174;
    private static double coord154;
    private static double coord155;
    private static double coord156;
    private static double coord157;

    private AuctionHelperOverlay() {
    }

    public static void search(ItemStack var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        ItemStack stack = ((ItemStack)obj).copy();
        state243 = stack;
        state244 = obj2;
        long l = System.currentTimeMillis();
        stamp173 = l;
        stamp174 = 0L;
        }

    public static void render158(Screen var0_arg, GuiGraphicsExtractor var1_arg, int i, int i2) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        AhHelperModule ahHelperModule;
        ahHelperModule = AhHelperModule.active();
        boolean empty = ((ItemStack)state243).isEmpty();
        label270:
        if (!empty) {
            if (Long.compare(stamp174, 0L) == 0) {
                long obj3 = System.currentTimeMillis();
                long l = stamp173;
                if (Long.compare(obj3 - l, 5000L) > 0) {
                    break label270;
                }
            }

            long obj4 = System.currentTimeMillis();
            stamp174 = obj4;
        }

        execStep760(obj);
        boolean flag = obj instanceof ContainerScreen;
        if (flag) {
            AbstractContainerMenu menu = ((ContainerScreen)obj).getMenu();
            boolean flag2 = menu instanceof ChestMenu;
            if (flag2) {
                ChestMenu obj5 = (ChestMenu)menu;
                if (obj5.getRowCount() == 6) {
                    long obj6;
                    float f;
                    label260: {
                        obj6 = System.nanoTime();
                        if (Long.compare(stamp170, 0L) != 0) {
                            Object obj7 = state238;
                            if (obj == obj7) {
                                long obj8 = stamp170;
                                float f2 = (float)(obj6 - obj8) / 1.0E9F;
                                f = Math.min(0.1F, f2);
                                break label260;
                            }
                        }

                        f = 0.016F;
                    }

                    Object obj9 = state238;
                    if (obj != obj9) {
                        state238 = obj;
                        ratio1274 = 0.0F;
                        ratio1273 = 0.0F;
                        ratio1272 = 0.0F;
                        ratio1271 = 0.0F;
                        state242 = null;
                    }

                    stamp170 = obj6;
                    Object obj10 = AuctionHelperOverlay.Candidates.resolveObject18(obj5);
                    boolean flag3;
                    if (ahHelperModule != null && AuctionHelperOverlay.Candidates.anyImpl(obj10)) {
                        flag3 = true;
                    } else {
                        flag3 = false;
                    }

                    float obj11 = ratio1271;
                    float f3;
                    if (flag3) {
                        f3 = 1.0F;
                    } else {
                        f3 = 0.0F;
                    }

                    float obj12 = UiDrawing.approach(obj11, f3, f, 10.0F);
                    ratio1271 = obj12;
                    if (flag3) {
                        state242 = obj10;
                    }

                    float obj13 = ratio1271;
                    int i3 = obj13 != 0.005F ? (!Float.isNaN(obj13) && !Float.isNaN(0.005F) ? Float.compare(obj13, 0.005F) : 1) : 0;
                    if (i3 < 0) {
                        double obj14 = -1.0;
                        coord157 = obj14;
                        coord156 = obj14;
                        coord155 = obj14;
                        coord154 = obj14;
                        count588 = -1;
                        state242 = null;
                        state241 = null;
                        state240 = null;
                        state239 = null;
                        return;
                    }

                    float obj16;
                    float f4;
                    float f6;
                    float f7;
                    boolean flag4;
                    label235: {
                        AbstractContainerScreenAccessor1 obj15 = (AbstractContainerScreenAccessor1)obj;
                        obj16 = obj15.veylance$leftPos();
                        f4 = obj15.veylance$topPos();
                        float f5 = obj15.veylance$imageWidth();
                        f6 = obj16 + f5 + 6.0F;
                        f7 = 146.0F;
                        float f8 = f6 + f7;
                        float f9 = ((GuiGraphicsExtractor)obj2).guiWidth() - 4;
                        int i4 = f8 != f9 ? (!Float.isNaN(f8) && !Float.isNaN(f9) ? Float.compare(f8, f9) : -1) : 0;
                        if (i4 > 0) {
                            float obj17 = obj16 - 6.0F - f7;
                            int i5 = obj17 != 4.0F ? (!Float.isNaN(obj17) && !Float.isNaN(4.0F) ? Float.compare(obj17, 4.0F) : -1) : 0;
                            if (i5 >= 0) {
                                flag4 = true;
                                break label235;
                            }
                        }

                        flag4 = false;
                    }

                    if (!flag4) {
                        float obj18 = ((GuiGraphicsExtractor)obj2).guiWidth() - f6 - 4.0F;
                        float f10 = Math.max(28.0F, obj18);
                        f7 = Math.min(146.0F, f10);
                    }

                    if (flag4) {
                        f6 = obj16 - 6.0F - f7;
                    }

                    float obj19 = f4 + 36.0F;
                    float f11 = UiDrawing.smooth(ratio1271);
                    float f12 = 1.0F - f11;
                    byte b;
                    if (flag4) {
                        b = -12;
                    } else {
                        b = 12;
                    }

                    float obj20 = b;
                    float f13 = f12 * obj20;
                    float f14 = f6 + f13;
                    AuctionHelperOverlay.Rect rect = new AuctionHelperOverlay.Rect(f14, obj19, f7, 27.0F);
                    state239 = rect;
                    float f15 = obj19 + 27.0F + 5.0F;
                    AuctionHelperOverlay.Rect rect2 = new AuctionHelperOverlay.Rect(f14, f15, f7, 27.0F);
                    state240 = rect2;
                    boolean anyResult = AuctionHelperOverlay.Candidates.anyImpl(obj10);
                    Object obj21;
                    if (anyResult) {
                        obj21 = obj10;
                    } else {
                        obj21 = state242;
                    }

                    boolean obj22;
                    if (obj21 != null && AuctionHelperOverlay.Candidates.damageableImpl(obj21)) {
                        obj22 = true;
                    } else {
                        obj22 = false;
                    }

                    AuctionHelperOverlay.Rect obj24;
                    if (obj22) {
                        float obj23 = obj19 + 64.0F;
                        obj24 = new AuctionHelperOverlay.Rect(f14, obj23, f7, 27.0F);
                    } else {
                        obj24 = null;
                    }

                    state241 = obj24;
                    float f16 = ((GuiShapeRenderer)state237).opacity();
                    Object obj25 = state237;
                    float f17 = f16 * f11;
                    ((GuiShapeRenderer)obj25).draw41(f17);
                    float f18 = i;
                    float f19 = i2;
                    boolean flag5 = UiDrawing.check20(f18, f19, f6, obj19, f7, 27.0F);
                    float f20;
                    if (flag5) {
                        f20 = 1.0F;
                    } else {
                        f20 = 0.0F;
                    }

                    float obj26 = i;
                    float f21 = i2;
                    float f22 = obj19 + 27.0F + 5.0F;
                    boolean flag6 = UiDrawing.check20(obj26, f21, f6, f22, f7, 27.0F);
                    float f23;
                    if (flag6) {
                        f23 = 1.0F;
                    } else {
                        f23 = 0.0F;
                    }

                    float obj29;
                    label213: {
                        float obj27 = UiDrawing.approach(ratio1272, f20, f, 16.0F);
                        ratio1272 = obj27;
                        float f24 = UiDrawing.approach(ratio1273, f23, f, 16.0F);
                        ratio1273 = f24;
                        if (obj22) {
                            float obj28 = i;
                            float f25 = i2;
                            float f26 = obj19 + 64.0F;
                            if (UiDrawing.check20(obj28, f25, f6, f26, f7, 27.0F)) {
                                obj29 = 1.0F;
                                break label213;
                            }
                        }

                        obj29 = 0.0F;
                    }

                    float obj30 = UiDrawing.approach(ratio1274, obj29, f, 16.0F);
                    ratio1274 = obj30;
                    int i6 = f20 != 0.0F ? (!Float.isNaN(f20) && !Float.isNaN(0.0F) ? Float.compare(f20, 0.0F) : -1) : 0;
                    Object obj31;
                    if (i6 > 0) {
                        obj31 = AuctionHelperOverlay.Candidates.unitImpl(obj10);
                    } else {
                        int obj32 = f23 != 0.0F ? (!Float.isNaN(f23) && !Float.isNaN(0.0F) ? Float.compare(f23, 0.0F) : -1) : 0;
                        if (obj32 > 0) {
                            obj31 = AuctionHelperOverlay.Candidates.totalImpl(obj10);
                        } else {
                            int obj33 = obj29 != 0.0F ? (!Float.isNaN(obj29) && !Float.isNaN(0.0F) ? Float.compare(obj29, 0.0F) : -1) : 0;
                            if (obj33 > 0) {
                                obj31 = AuctionHelperOverlay.Candidates.durableImpl(obj10);
                            } else {
                                obj31 = null;
                            }
                        }
                    }

                    int obj34;
                    if (obj31 == null) {
                        obj34 = -1;
                    } else {
                        obj34 = AuctionHelperOverlay.Listing.slotImpl(obj31);
                    }

                    count588 = obj34;
                    if (obj31 != null) {
                        float obj35 = ratio1271;
                        int i7 = obj35 != 0.9F ? (!Float.isNaN(obj35) && !Float.isNaN(0.9F) ? Float.compare(obj35, 0.9F) : -1) : 0;
                        if (i7 > 0) {
                            int slotResult = AuctionHelperOverlay.Listing.slotImpl(obj31);
                            int i8 = obj5.slots.size();
                            if (slotResult < i8) {
                                int slotResult2 = AuctionHelperOverlay.Listing.slotImpl(obj31);
                                Slot slot = obj5.getSlot(slotResult2);
                                Font font = Minecraft.getInstance().font;
                                Object stackResult = AuctionHelperOverlay.Listing.stackImpl(obj31);
                                int i9 = Math.round(obj16);
                                int x = slot.x;
                                int i10 = i9 + x + 8;
                                int i11 = Math.round(f4);
                                int y = slot.y;
                                int i12 = i11 + y + 8;
                                ((GuiGraphicsExtractor)obj2).setTooltipForNextFrame(font, (ItemStack)stackResult, i10, i12);
                            }
                        }
                    }

                    if (!AuctionHelperOverlay.Candidates.anyImpl(obj10)) {
                        obj10 = state242;
                    }

                    String obj36 = "";
                    String str = "";
                    if (obj10 != null && AuctionHelperOverlay.Candidates.unitImpl(obj10) != null) {
                        Object unitResult = AuctionHelperOverlay.Candidates.unitImpl(obj10);
                        double d = coord154;
                        double priceResult = AuctionHelperOverlay.Listing.priceImpl(unitResult);
                        double d2 = calcScalar100(d, priceResult, f);
                        coord154 = d2;
                        double d3 = coord155;
                        double priceResult2 = AuctionHelperOverlay.Listing.priceImpl(unitResult);
                        double countResult = AuctionHelperOverlay.Listing.countImpl(unitResult);
                        double d4 = priceResult2 / countResult;
                        double d5 = calcScalar100(d3, d4, f);
                        coord155 = d5;
                        Object obj37 = resolveObject629(Math.round(coord154));
                        Object obj38 = resolveObject548();
                        double d6 = coord155;
                        String str2 = ((DecimalFormat)obj38).format(d6);
                        obj36 = ("$" + obj37 + " ≈ $" + str2 + " / ед.");
                    }

                    if (obj10 != null && AuctionHelperOverlay.Candidates.totalImpl(obj10) != null) {
                        double obj39 = coord156;
                        double priceResult3 = AuctionHelperOverlay.Listing.priceImpl(AuctionHelperOverlay.Candidates.totalImpl(obj10));
                        double d7 = calcScalar100(obj39, priceResult3, f);
                        coord156 = d7;
                        Object obj40 = resolveObject629(Math.round(coord156));
                        str = ("$" + obj40);
                    }

                    Object obj41 = state239;
                    float f27 = ratio1272;
                    int i13;
                    if (ahHelperModule == null) {
                        i13 = 4577023;
                    } else {
                        i13 = AhHelperModule.runStep236(ahHelperModule);
                    }

                    execStep626(obj2, obj41, f27, "Купить за единицу", obj36, i13);
                    Object obj42 = state240;
                    float f28 = ratio1273;
                    int i14;
                    if (ahHelperModule == null) {
                        i14 = 16731528;
                    } else {
                        i14 = AhHelperModule.runStep305(ahHelperModule);
                    }

                    execStep626(obj2, obj42, f28, "Самый дешёвый лот", str, i14);
                    if (state241 != null) {
                        String obj43 = "нет лотов от 85%";
                        if (obj10 != null && AuctionHelperOverlay.Candidates.durableImpl(obj10) != null) {
                            double obj44 = coord157;
                            double priceResult4 = AuctionHelperOverlay.Listing.priceImpl(AuctionHelperOverlay.Candidates.durableImpl(obj10));
                            double d8 = calcScalar100(obj44, priceResult4, f);
                            coord157 = d8;
                            Object obj45 = resolveObject629(Math.round(coord157));
                            int i15 = AhHelperModule.durability_percent(
                                (ItemStack)AuctionHelperOverlay.Listing.stackImpl(AuctionHelperOverlay.Candidates.durableImpl(obj10))
                            );
                            obj43 = ("$" + obj45 + " · " + i15 + "%");
                        }

                        Object obj46 = state241;
                        float f29 = ratio1274;
                        int i16;
                        if (ahHelperModule == null) {
                            i16 = 16761421;
                        } else {
                            i16 = AhHelperModule.runStep270(ahHelperModule);
                        }

                        execStep626(obj2, obj46, f29, "Прочность 85%+", obj43, i16);
                    }

                    ((GuiShapeRenderer)state237).draw41(f16);
                    return;
                }
            }
        }

        execStep642(obj);
        }

    public static void process176(Vector2i var0_arg, int i, int i2, int i3) {
        Object obj = var0_arg;
        if (state238 != null) {
            float obj2 = ratio1271;
            int i4 = obj2 != 0.5F ? (!Float.isNaN(obj2) && !Float.isNaN(0.5F) ? Float.compare(obj2, 0.5F) : 1) : 0;
            if (i4 >= 0 && state239 != null && state240 != null) {
                Screen obj3 = Minecraft.getInstance().gui.screen();
                Object obj4 = state238;
                if (obj3 == obj4) {
                    float obj5 = AuctionHelperOverlay.Rect.runStep133(state239);
                    float f = AuctionHelperOverlay.Rect.runStep139(state239);
                    float widthResult = AuctionHelperOverlay.Rect.widthImpl(state239);
                    Object obj6 = state241;
                    Object obj7;
                    if (obj6 != null) {
                        obj7 = state241;
                    } else {
                        obj7 = state240;
                    }

                    float obj8 = AuctionHelperOverlay.Rect.runStep139(obj7);
                    float heightResult = AuctionHelperOverlay.Rect.heightImpl(obj7);
                    float f2 = obj8 + heightResult - f;
                    float x = ((Vector2i)obj).x;
                    float f3 = obj5 + widthResult;
                    int i5 = x != f3 ? (!Float.isNaN(x) && !Float.isNaN(f3) ? Float.compare(x, f3) : -1) : 0;
                    if (i5 < 0) {
                        float obj9 = ((Vector2i)obj).x + i2;
                        int i6 = obj9 != obj5 ? (!Float.isNaN(obj9) && !Float.isNaN(obj5) ? Float.compare(obj9, obj5) : 1) : 0;
                        if (i6 > 0) {
                            float y = ((Vector2i)obj).y;
                            float f4 = f + f2;
                            int i7 = y != f4 ? (!Float.isNaN(y) && !Float.isNaN(f4) ? Float.compare(y, f4) : -1) : 0;
                            if (i7 < 0) {
                                float obj10 = ((Vector2i)obj).y + i3;
                                int i8 = obj10 != f ? (!Float.isNaN(obj10) && !Float.isNaN(f) ? Float.compare(obj10, f) : 1) : 0;
                                if (i8 > 0) {
                                    int obj11 = i - 12 - i2;
                                    float f5 = obj11 + i2;
                                    int i9 = f5 != obj5 ? (!Float.isNaN(f5) && !Float.isNaN(obj5) ? Float.compare(f5, obj5) : -1) : 0;
                                    if (i9 > 0) {
                                        obj11 = Math.round(obj5) - 6 - i2;
                                    }

                                    int x2 = Math.max(4, obj11);
                                    ((Vector2i)obj).x = x2;
                                    return;
                                }
                            }
                        }
                    }

                    return;
                }
            }
        }
        }

    public static boolean check120(Screen var0_arg, double d, double d2, int i) {
        Object obj = var0_arg;
        if (i != 1) {
            return false;
        }

        Object obj2 = state238;
        if (obj != obj2) {
            return false;
        }

        float obj3 = ratio1271;
        int i2 = obj3 != 0.9F ? (!Float.isNaN(obj3) && !Float.isNaN(0.9F) ? Float.compare(obj3, 0.9F) : 1) : 0;
        if (i2 < 0) {
            return false;
        }

        boolean obj4 = obj instanceof ContainerScreen;
        if (!obj4) {
            return false;
        }

        AbstractContainerMenu menu = ((ContainerScreen)obj).getMenu();
        boolean flag = menu instanceof ChestMenu;
        if (!flag) {
            return false;
        }

        ChestMenu obj5 = (ChestMenu)menu;
        if (obj5.getRowCount() != 6) {
            return false;
        }

        boolean obj6;
        if (state239 != null && AuctionHelperOverlay.Rect.containsImpl(state239, d, d2)) {
            obj6 = true;
        } else {
            obj6 = false;
        }

        boolean obj7;
        if (state240 != null && AuctionHelperOverlay.Rect.containsImpl(state240, d, d2)) {
            obj7 = true;
        } else {
            obj7 = false;
        }

        boolean obj8;
        if (state241 != null && AuctionHelperOverlay.Rect.containsImpl(state241, d, d2)) {
            obj8 = true;
        } else {
            obj8 = false;
        }

        if (!obj6 && !obj7 && !obj8) {
            return false;
        }

        AhHelperModule obj9 = AhHelperModule.active();
        Minecraft minecraft = Minecraft.getInstance();
        if (obj9 == null) {
            return false;
        }

        if (minecraft.player == null) {
            return false;
        }

        if (minecraft.gameMode == null) {
            return false;
        }

        Object obj10 = AuctionHelperOverlay.Candidates.resolveObject18(obj5);
        Object obj11;
        if (obj6) {
            obj11 = AuctionHelperOverlay.Candidates.unitImpl(obj10);
        } else if (obj7) {
            obj11 = AuctionHelperOverlay.Candidates.totalImpl(obj10);
        } else {
            obj11 = AuctionHelperOverlay.Candidates.durableImpl(obj10);
        }

        if (obj11 == null) {
            return false;
        }

        if (AuctionHelperOverlay.Listing.slotImpl(obj11) < 0) {
            return false;
        }

        int slotResult = AuctionHelperOverlay.Listing.slotImpl(obj11);
        int i3 = obj5.slots.size();
        if (slotResult >= i3) {
            return false;
        }

        MultiPlayerGameMode gameMode = minecraft.gameMode;
        int containerId = obj5.containerId;
        int slotResult2 = AuctionHelperOverlay.Listing.slotImpl(obj11);
        ContainerInput containerInput = AutoBuyManager.resolveContainerInput();
        LocalPlayer player = minecraft.player;
        gameMode.handleContainerInput(containerId, slotResult2, 0, containerInput, player);
        long l = System.currentTimeMillis();
        int containerId2 = obj5.containerId;
        count587 = containerId2;
        long l2 = l + 150L;
        stamp171 = l2;
        long l3 = l + 3000L;
        stamp172 = l3;
        String string = ((ItemStack)AuctionHelperOverlay.Listing.stackImpl(obj11)).getHoverName().getString();
        Object obj12 = resolveObject629(AuctionHelperOverlay.Listing.priceImpl(obj11));
        NotificationsHudWidget.push(("Покупка: " + string + " за $" + obj12), "cart");
        return true;
        }

    public static boolean hasMatch13(Screen var0_arg, double d, double d2) {
        Object obj = var0_arg;
        Object obj2 = state238;
        if (obj == obj2) {
            float obj3 = ratio1271;
            int i = obj3 != 0.005F ? (!Float.isNaN(obj3) && !Float.isNaN(0.005F) ? Float.compare(obj3, 0.005F) : 1) : 0;
            if (i >= 0) {
                if (state239 != null && AuctionHelperOverlay.Rect.containsImpl(state239, d, d2)) {
                    return true;
                }

                if (state240 != null && AuctionHelperOverlay.Rect.containsImpl(state240, d, d2)) {
                    return true;
                }

                return state241 != null && AuctionHelperOverlay.Rect.containsImpl(state241, d, d2);
            }
        }

        return false;
        }

    public static void render159(Screen var0_arg, GuiGraphicsExtractor var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = obj2;
        AhHelperModule ahHelperModule = AhHelperModule.active();
        if (ahHelperModule != null && AhHelperModule.runStep386(ahHelperModule)) {
            boolean obj4 = obj instanceof ContainerScreen;
            if (obj4) {
                AbstractContainerMenu menu = ((ContainerScreen)obj).getMenu();
                boolean flag = menu instanceof ChestMenu;
                if (flag) {
                    ChestMenu obj5 = (ChestMenu)menu;
                    if (obj5.getRowCount() == 6) {
                        Object obj6 = AuctionHelperOverlay.Candidates.resolveObject18(obj5);
                        Object unitResult = AuctionHelperOverlay.Candidates.unitImpl(obj6);
                        Object totalResult = AuctionHelperOverlay.Candidates.totalImpl(obj6);
                        Object durableResult = AuctionHelperOverlay.Candidates.durableImpl(obj6);
                        int i = obj5.getRowCount() * 9;
                        int i2 = obj5.slots.size();
                        int i3 = Math.min(i, i2);

                        for (int i4 = 0; i4 < i3; i4++) {
                            ItemStack item = obj5.getSlot(i4).getItem();
                            if (!item.isEmpty() && AhHelperModule.runStep328(ahHelperModule, item)) {
                                AuctionHelperOverlay.Listing listing = new AuctionHelperOverlay.Listing(i4, item, 0L);
                                int i5 = AhHelperModule.runStep310(ahHelperModule);
                                execStep864(obj3, obj5, listing, i5);
                            }
                        }

                        label52:
                        if (durableResult != null) {
                            if (unitResult != null) {
                                int slotResult = AuctionHelperOverlay.Listing.slotImpl(durableResult);
                                int slotResult2 = AuctionHelperOverlay.Listing.slotImpl(unitResult);
                                if (slotResult == slotResult2) {
                                    break label52;
                                }
                            }

                            if (totalResult != null) {
                                int slotResult3 = AuctionHelperOverlay.Listing.slotImpl(durableResult);
                                int slotResult4 = AuctionHelperOverlay.Listing.slotImpl(totalResult);
                                if (slotResult3 == slotResult4) {
                                    break label52;
                                }
                            }

                            int obj7 = AhHelperModule.runStep270(ahHelperModule);
                            execStep864(obj3, obj5, durableResult, obj7);
                        }

                        if (unitResult != null && totalResult != null) {
                            int slotResult5 = AuctionHelperOverlay.Listing.slotImpl(unitResult);
                            int slotResult6 = AuctionHelperOverlay.Listing.slotImpl(totalResult);
                            if (slotResult5 == slotResult6) {
                                int obj8 = AhHelperModule.runStep236(ahHelperModule);
                                int i6 = 0xFF000000 | obj8;
                                int i7 = AhHelperModule.runStep305(ahHelperModule);
                                int i8 = 0xFF000000 | i7;
                                int i9 = UiDrawing.mix(i6, i8, 0.5F);
                                execStep864(obj3, obj5, unitResult, i9);
                                execStep902(obj3, obj5, unitResult, totalResult, ahHelperModule);
                                return;
                            }
                        }

                        if (totalResult != null) {
                            int obj9 = AhHelperModule.runStep305(ahHelperModule);
                            execStep864(obj3, obj5, totalResult, obj9);
                        }

                        if (unitResult != null) {
                            int obj10 = AhHelperModule.runStep236(ahHelperModule);
                            execStep864(obj3, obj5, unitResult, obj10);
                        }

                        execStep902(obj3, obj5, unitResult, totalResult, ahHelperModule);
                        return;
                    }
                }
            }
        }
        }

    public static void execStep626(Object obj, Object obj2, float f, Object obj3, Object obj4, int i) {
        float obj5 = 0.04F * f;
        float f2 = 0.055F + obj5;
        float f3 = AuctionHelperOverlay.Rect.runStep133(obj2);
        float f4 = AuctionHelperOverlay.Rect.runStep139(obj2);
        float widthResult = AuctionHelperOverlay.Rect.widthImpl(obj2);
        float heightResult = AuctionHelperOverlay.Rect.heightImpl(obj2);
        WidgetDrawing.drawPanel((GuiGraphicsExtractor)obj, f3, f4, widthResult, heightResult, 6.0F);
        Object obj6 = state237;
        float f5 = AuctionHelperOverlay.Rect.runStep133(obj2);
        float f6 = AuctionHelperOverlay.Rect.runStep139(obj2);
        float widthResult2 = AuctionHelperOverlay.Rect.widthImpl(obj2);
        float heightResult2 = AuctionHelperOverlay.Rect.heightImpl(obj2);
        int i2 = (Math.round(f2 * 255.0F) & 0xFF) << 24 | 724244;
        ((GuiShapeRenderer)obj6).render191((GuiGraphicsExtractor)obj, f5, f6, widthResult2, heightResult2, 6.0F, i2);
        Object obj7 = state237;
        float f7 = AuctionHelperOverlay.Rect.runStep133(obj2);
        float f8 = AuctionHelperOverlay.Rect.runStep139(obj2);
        float widthResult3 = AuctionHelperOverlay.Rect.widthImpl(obj2);
        float heightResult3 = AuctionHelperOverlay.Rect.heightImpl(obj2);
        float f9 = f * 0.42F;
        int i3 = Math.round((0.34F + f9) * 255.0F) << 24;
        int i4 = i & 16777215;
        int i5 = i3 | i4;
        ((GuiShapeRenderer)obj7).outline((GuiGraphicsExtractor)obj, f7, f8, widthResult3, heightResult3, 6.0F, i5, 1.0F);
        float f10 = AuctionHelperOverlay.Rect.runStep133(obj2) + 9.0F;
        float f11 = AuctionHelperOverlay.Rect.widthImpl(obj2) - 18.0F;
        float f12 = Math.max(10.0F, f11);
        FontRenderer.Face face = UiDrawing.face16;
        String str = UiDrawing.resolveLabel5(UiDrawing.face16, (String)obj3, 8.3F, f12);
        float f13 = AuctionHelperOverlay.Rect.runStep139(obj2) + 9.0F;
        int i6 = UiDrawing.white(0.92F);
        UiDrawing.text((GuiGraphicsExtractor)obj, face, str, f10, f13, 8.3F, i6);
        float widthResult4 = AuctionHelperOverlay.Rect.widthImpl(obj2);
        int i7 = widthResult4 != 80.0F ? (!Float.isNaN(widthResult4) && !Float.isNaN(80.0F) ? Float.compare(widthResult4, 80.0F) : -1) : 0;
        if (i7 >= 0 && !((String)obj4).isEmpty()) {
            FontRenderer.Face obj8 = UiDrawing.face15;
            String str2 = UiDrawing.resolveLabel5(UiDrawing.face15, (String)obj4, 7.2F, f12);
            float f14 = AuctionHelperOverlay.Rect.runStep139(obj2) + 19.0F;
            int i8 = UiDrawing.white(0.56F);
            UiDrawing.text((GuiGraphicsExtractor)obj, obj8, str2, f10, f14, 7.2F, i8);
        }
    }

    public static void execStep642(Object obj) {
        Object obj2 = state238;
        if (obj != obj2) {
            state238 = obj;
            stamp170 = 0L;
            ratio1274 = 0.0F;
            ratio1273 = 0.0F;
            ratio1272 = 0.0F;
            ratio1271 = 0.0F;
            state241 = null;
            state240 = null;
            state239 = null;
            state242 = null;
            count588 = -1;
        }
    }

    public static double calcScalar100(double d, double d2, float f) {
        double obj = d2;
        int i = d != 0.0 ? (!Double.isNaN(d) && !Double.isNaN(0.0) ? Double.compare(d, 0.0) : 1) : 0;
        if (i >= 0) {
            double obj2 = Math.abs(d2 - d);
            int i2 = obj2 != 0.005 ? (!Double.isNaN(obj2) && !Double.isNaN(0.005) ? Double.compare(obj2, 0.005) : 1) : 0;
            if (i2 >= 0) {
                double obj3 = d2 - d;
                double d3 = Math.exp(-f * 9.0);
                double d4 = 1.0 - d3;
                double d5 = obj3 * d4;
                double d6 = d + d5;
                double d7 = Math.abs(d2 - d6);
                double d8 = Math.abs(d2) * 5.0E-4;
                double d9 = Math.max(0.005, d8);
                int i3 = d7 != d9 ? (!Double.isNaN(d7) && !Double.isNaN(d9) ? Double.compare(d7, d9) : 1) : 0;
                if (i3 >= 0) {
                    obj = d6;
                }

                return obj;
            }
        }

        return d2;
    }

    public static Object resolveObject548() {
        DecimalFormatSymbols decimalFormatSymbols = DecimalFormatSymbols.getInstance(Locale.US);
        return new DecimalFormat("#,##0.##", decimalFormatSymbols);
    }

    public static void execStep760(Object obj) {
        long obj2 = System.currentTimeMillis();
        if (Long.compare(stamp172, 0L) != 0) {
            long obj3 = stamp172;
            if (Long.compare(obj2, obj3) <= 0) {
                long obj4 = stamp171;
                if (Long.compare(obj2, obj4) >= 0) {
                    boolean obj5 = obj instanceof ContainerScreen;
                    if (obj5) {
                        AbstractContainerMenu menu = ((ContainerScreen)obj).getMenu();
                        boolean flag2 = menu instanceof ChestMenu;
                        if (flag2) {
                            ChestMenu obj6 = (ChestMenu)menu;
                            Minecraft minecraft = Minecraft.getInstance();
                            if (minecraft.player != null && minecraft.gameMode != null) {
                                int obj7 = AutoBuyManager.computeIndex52(obj6);
                                if (obj7 < 0) {
                                    return;
                                }

                                stamp172 = 0L;
                                MultiPlayerGameMode gameMode = minecraft.gameMode;
                                int containerId = obj6.containerId;
                                ContainerInput pickup = ContainerInput.PICKUP;
                                LocalPlayer player = minecraft.player;
                                gameMode.handleContainerInput(containerId, obj7, 0, pickup, player);
                                NotificationsHudWidget.push("Покупка подтверждена", "cart");
                                return;
                            }

                            return;
                        }
                    }
                }
            } else {
                stamp172 = 0L;
                boolean flag = obj instanceof ContainerScreen;
                if (flag) {
                    AbstractContainerMenu menu2 = ((ContainerScreen)obj).getMenu();
                    int containerId2 = ((ChestMenu)menu2).containerId;
                    int i = count587;
                    if (containerId2 == i) {
                        return;
                    }
                }

                NotificationsHudWidget.push("Не нашёл кнопку подтверждения покупки", "cart");
            }
        }
    }

    public static Object resolveObject629(long l) {
        return ((DecimalFormat)resolveObject548()).format(l);
    }

    public static void execStep864(Object obj, Object obj2, Object obj3, int i) {
        if (AuctionHelperOverlay.Listing.slotImpl(obj3) >= 0) {
            int slotResult = AuctionHelperOverlay.Listing.slotImpl(obj3);
            int i2 = ((ChestMenu)obj2).slots.size();
            if (slotResult < i2) {
                int slotResult2 = AuctionHelperOverlay.Listing.slotImpl(obj3);
                Slot slot = ((ChestMenu)obj2).getSlot(slotResult2);
                int x = slot.x;
                int y = slot.y;
                int i3 = slot.x + 16;
                int i4 = slot.y + 16;
                int i5 = i & 16777215;
                int i6 = -1728053248 | i5;
                ((GuiGraphicsExtractor)obj).fill(x, y, i3, i4, i6);
                return;
            }
        }
    }

    public static void execStep902(Object obj, Object obj2, Object obj3, Object obj4, Object obj5) {
        if (count588 >= 0) {
            int obj6 = count588;
            int i = ((ChestMenu)obj2).slots.size();
            if (obj6 < i && state238 != null) {
                int obj7 = count588;
                Slot slot = ((ChestMenu)obj2).getSlot(obj7);
                Object obj8 = state242;
                Object obj9;
                if (obj8 == null) {
                    obj9 = null;
                } else {
                    obj9 = AuctionHelperOverlay.Candidates.durableImpl(state242);
                }

                int obj10;
                label42: {
                    if (obj3 != null) {
                        int slotResult = AuctionHelperOverlay.Listing.slotImpl(obj3);
                        int i2 = count588;
                        if (slotResult == i2) {
                            obj10 = AhHelperModule.runStep236(obj5);
                            break label42;
                        }
                    }

                    if (obj4 != null) {
                        int slotResult2 = AuctionHelperOverlay.Listing.slotImpl(obj4);
                        int i3 = count588;
                        if (slotResult2 == i3) {
                            obj10 = AhHelperModule.runStep305(obj5);
                            break label42;
                        }
                    }

                    if (obj9 != null) {
                        int slotResult3 = AuctionHelperOverlay.Listing.slotImpl(obj9);
                        int i4 = count588;
                        if (slotResult3 == i4) {
                            obj10 = AhHelperModule.runStep270(obj5);
                            break label42;
                        }
                    }

                    obj10 = AhHelperModule.runStep305(obj5);
                }

                float obj11 = (float)Math.sin(System.nanoTime() / 1.6E8);
                float f = 0.35F * obj11;
                float f2 = 0.65F + f;
                int i5 = Math.round(255.0F * f2) << 24;
                int i6 = obj10 & 16777215;
                int i7 = i5 | i6;
                int i8 = slot.x - 1;
                int i9 = slot.y - 1;
                int i10 = slot.x + 17;
                int y = slot.y;
                ((GuiGraphicsExtractor)obj).fill(i8, i9, i10, y, i7);
                int i11 = slot.x - 1;
                int i12 = slot.y + 16;
                int i13 = slot.x + 17;
                int i14 = slot.y + 17;
                ((GuiGraphicsExtractor)obj).fill(i11, i12, i13, i14, i7);
                int i15 = slot.x - 1;
                int y2 = slot.y;
                int x = slot.x;
                int i16 = slot.y + 16;
                ((GuiGraphicsExtractor)obj).fill(i15, y2, x, i16, i7);
                int i17 = slot.x + 16;
                int y3 = slot.y;
                int i18 = slot.x + 17;
                int i19 = slot.y + 16;
                ((GuiGraphicsExtractor)obj).fill(i17, y3, i18, i19, i7);
                return;
            }
        }
    }

    public static int calcNum95(Object obj) {
        if (((ItemStack)state243).isEmpty()) {
            return 0;
        }

        label33: {
            long obj2 = System.currentTimeMillis();
            if (Long.compare(stamp174, 0L) == 0) {
                long obj3 = stamp173;
                if (Long.compare(obj2 - obj3, 5000L) > 0) {
                    break label33;
                }
            } else {
                long obj4 = stamp174;
                if (Long.compare(obj2 - obj4, 1500L) > 0) {
                    break label33;
                }
            }

            Item item = ((ItemStack)state243).getItem();
            if (!((ItemStack)obj).is(item)) {
                return 0;
            }

            String obj5 = AhHelperModule.searchName(((ItemStack)obj).getHoverName().getString());
            Object obj6 = state244;
            boolean flag = obj5.equalsIgnoreCase((String)obj6);
            byte b;
            if (flag) {
                b = 2;
            } else {
                b = 1;
            }

            return b;
        }

        ItemStack empty = ItemStack.EMPTY;
        state243 = empty;
        return 0;
    }

    static {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        state237 = instance;
        ItemStack empty = ItemStack.EMPTY;
        state243 = empty;
        double d = -1.0;
        coord154 = d;
        double d2 = -1.0;
        coord155 = d2;
        double d3 = -1.0;
        coord156 = d3;
        double d4 = -1.0;
        coord157 = d4;
    }

    public record Candidates(AuctionHelperOverlay.Listing unit, AuctionHelperOverlay.Listing total, AuctionHelperOverlay.Listing durable, boolean damageable) {
        public boolean any() {
            return anyImpl(this);
        }

        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public AuctionHelperOverlay.Listing unit() {
            return (AuctionHelperOverlay.Listing)unitImpl(this);
        }

        public AuctionHelperOverlay.Listing total() {
            return (AuctionHelperOverlay.Listing)totalImpl(this);
        }

        public AuctionHelperOverlay.Listing durable() {
            return (AuctionHelperOverlay.Listing)durableImpl(this);
        }

        public boolean damageable() {
            return damageableImpl(this);
        }

        private static String buildText114(AuctionHelperOverlay.Candidates candidates) {
            return RecordSupport.toString(
                candidates, AuctionHelperOverlay.Candidates.class, "unit;total;durable;damageable", "1:unit\n1:total\n1:durable\n1:damageable"
            );
        }

        private static int calcNum216(AuctionHelperOverlay.Candidates candidates) {
            return RecordSupport.hashCode(
                candidates, AuctionHelperOverlay.Candidates.class, "unit;total;durable;damageable", "1:unit\n1:total\n1:durable\n1:damageable"
            );
        }

        private static boolean evalCheck569(AuctionHelperOverlay.Candidates candidates, Object obj) {
            return RecordSupport.equals(
                candidates, obj, AuctionHelperOverlay.Candidates.class, "unit;total;durable;damageable", "1:unit\n1:total\n1:durable\n1:damageable"
            );
        }

        public static boolean anyImpl(Object instance) {
            return ((AuctionHelperOverlay.Candidates)instance).unit != null || ((AuctionHelperOverlay.Candidates)instance).total != null;
        }

        public static boolean damageableImpl(Object instance) {
            return ((AuctionHelperOverlay.Candidates)instance).damageable;
        }

        public static Object durableImpl(Object instance) {
            return ((AuctionHelperOverlay.Candidates)instance).durable;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck569((AuctionHelperOverlay.Candidates)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum216((AuctionHelperOverlay.Candidates)instance);
        }

        public static Object toStringImpl(Object instance) {
            return buildText114((AuctionHelperOverlay.Candidates)instance);
        }

        public static Object totalImpl(Object instance) {
            return ((AuctionHelperOverlay.Candidates)instance).total;
        }

        public static Object unitImpl(Object instance) {
            return ((AuctionHelperOverlay.Candidates)instance).unit;
        }

        public static Object resolveObject18(Object obj) {
            Object obj2 = obj;
            AuctionHelperOverlay.Listing listing2 = null;
            AuctionHelperOverlay.Listing listing3 = null;
            AuctionHelperOverlay.Listing listing4 = null;
            boolean flag = false;
            int i = ((ChestMenu)obj).getRowCount() * 9;
            int i2 = ((ChestMenu)obj).slots.size();
            int i3 = Math.min(i, i2);
            int i4 = 0;

            for (int i5 = 0; i5 < i3; i5++) {
                ItemStack item = ((ChestMenu)obj2).getSlot(i5).getItem();
                if (!item.isEmpty() && !AutoBuyManager.check22(item)) {
                    long obj3 = AutoBuyManager.price(item);
                    if (Long.compare(obj3, 0L) > 0) {
                        int obj4 = AuctionHelperOverlay.calcNum95(item);
                        if (obj4 >= i4) {
                            if (obj4 > i4) {
                                i4 = obj4;
                                listing2 = null;
                                listing4 = listing2;
                                listing3 = listing2;
                                flag = false;
                            }

                            ItemStack obj5 = item.copy();
                            AuctionHelperOverlay.Listing listing = new AuctionHelperOverlay.Listing(i5, obj5, obj3);
                            if (item.isDamageableItem()) {
                                flag = true;
                                int i6 = AhHelperModule.durability_percent(item);
                                label50:
                                if (i6 >= 85) {
                                    if (listing4 != null) {
                                        long priceResult = AuctionHelperOverlay.Listing.priceImpl(listing);
                                        long priceResult2 = AuctionHelperOverlay.Listing.priceImpl(listing4);
                                        if (Long.compare(priceResult, priceResult2) >= 0) {
                                            break label50;
                                        }
                                    }

                                    listing4 = listing;
                                }
                            }

                            if (listing2 == null || calcNum7(listing, listing2) < 0) {
                                listing2 = listing;
                            }

                            if (listing3 != null) {
                                long priceResult3 = AuctionHelperOverlay.Listing.priceImpl(listing);
                                long priceResult4 = AuctionHelperOverlay.Listing.priceImpl(listing3);
                                if (Long.compare(priceResult3, priceResult4) >= 0) {
                                    long priceResult5 = AuctionHelperOverlay.Listing.priceImpl(listing);
                                    long priceResult6 = AuctionHelperOverlay.Listing.priceImpl(listing3);
                                    if (Long.compare(priceResult5, priceResult6) != 0) {
                                        continue;
                                    }

                                    int slotResult = AuctionHelperOverlay.Listing.slotImpl(listing);
                                    int slotResult2 = AuctionHelperOverlay.Listing.slotImpl(listing3);
                                    if (slotResult >= slotResult2) {
                                        continue;
                                    }
                                }
                            }

                            listing3 = listing;
                        }
                    }
                }
            }

            return new AuctionHelperOverlay.Candidates(listing2, listing3, listing4, flag);
        }

        public static int calcNum7(Object obj, Object obj2) {
            BigDecimal obj3 = BigDecimal.valueOf(AuctionHelperOverlay.Listing.priceImpl(obj));
            BigDecimal bigDecimal = BigDecimal.valueOf(AuctionHelperOverlay.Listing.countImpl(obj2));
            BigDecimal bigDecimal2 = obj3.multiply(bigDecimal);
            BigDecimal bigDecimal3 = BigDecimal.valueOf(AuctionHelperOverlay.Listing.priceImpl(obj2));
            BigDecimal bigDecimal4 = BigDecimal.valueOf(AuctionHelperOverlay.Listing.countImpl(obj));
            BigDecimal bigDecimal5 = bigDecimal3.multiply(bigDecimal4);
            int i = bigDecimal2.compareTo(bigDecimal5);
            if (i == 0) {
                long priceResult = AuctionHelperOverlay.Listing.priceImpl(obj);
                long priceResult2 = AuctionHelperOverlay.Listing.priceImpl(obj2);
                i = Long.compare(priceResult, priceResult2);
            }

            return i;
        }
    }

    public record Listing(int slot, ItemStack stack, long price) {
        public int count() {
            return countImpl(this);
        }

        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public int slot() {
            return slotImpl(this);
        }

        public ItemStack stack() {
            return (ItemStack)stackImpl(this);
        }

        public long price() {
            return priceImpl(this);
        }

        private static String buildText49(AuctionHelperOverlay.Listing listing) {
            return RecordSupport.toString(listing, AuctionHelperOverlay.Listing.class, "slot;stack;price", "1:slot\n1:stack\n1:price");
        }

        private static int calcNum258(AuctionHelperOverlay.Listing listing) {
            return RecordSupport.hashCode(listing, AuctionHelperOverlay.Listing.class, "slot;stack;price", "1:slot\n1:stack\n1:price");
        }

        private static boolean evalCheck567(AuctionHelperOverlay.Listing listing, Object obj) {
            return RecordSupport.equals(listing, obj, AuctionHelperOverlay.Listing.class, "slot;stack;price", "1:slot\n1:stack\n1:price");
        }

        public static int countImpl(Object instance) {
            int count = ((AuctionHelperOverlay.Listing)instance).stack.getCount();
            return Math.max(1, count);
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck567((AuctionHelperOverlay.Listing)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum258((AuctionHelperOverlay.Listing)instance);
        }

        public static long priceImpl(Object instance) {
            return ((AuctionHelperOverlay.Listing)instance).price;
        }

        public static int slotImpl(Object instance) {
            return ((AuctionHelperOverlay.Listing)instance).slot;
        }

        public static Object stackImpl(Object instance) {
            return ((AuctionHelperOverlay.Listing)instance).stack;
        }

        public static Object toStringImpl(Object instance) {
            return buildText49((AuctionHelperOverlay.Listing)instance);
        }
    }

    public record Rect(float x, float y, float width, float height) {
        public boolean contains(double d, double d2) {
            return containsImpl(this, d, d2);
        }

        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public float x() {
            return runStep133(this);
        }

        public float y() {
            return runStep139(this);
        }

        public float width() {
            return widthImpl(this);
        }

        public float height() {
            return heightImpl(this);
        }

        private static String buildText45(AuctionHelperOverlay.Rect rect) {
            return RecordSupport.toString(rect, AuctionHelperOverlay.Rect.class, "x;y;width;height", "1:x\n1:y\n1:width\n1:height");
        }

        private static int calcNum205(AuctionHelperOverlay.Rect rect) {
            return RecordSupport.hashCode(rect, AuctionHelperOverlay.Rect.class, "x;y;width;height", "1:x\n1:y\n1:width\n1:height");
        }

        private static boolean evalCheck556(AuctionHelperOverlay.Rect rect, Object obj) {
            return RecordSupport.equals(rect, obj, AuctionHelperOverlay.Rect.class, "x;y;width;height", "1:x\n1:y\n1:width\n1:height");
        }

        public static boolean containsImpl(Object instance, double d, double d2) {
            float obj = (float)d;
            float f = (float)d2;
            float x = ((AuctionHelperOverlay.Rect)instance).x;
            float y = ((AuctionHelperOverlay.Rect)instance).y;
            float width = ((AuctionHelperOverlay.Rect)instance).width;
            float height = ((AuctionHelperOverlay.Rect)instance).height;
            return UiDrawing.check20(obj, f, x, y, width, height);
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck556((AuctionHelperOverlay.Rect)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum205((AuctionHelperOverlay.Rect)instance);
        }

        public static float heightImpl(Object instance) {
            return ((AuctionHelperOverlay.Rect)instance).height;
        }

        public static Object toStringImpl(Object instance) {
            return buildText45((AuctionHelperOverlay.Rect)instance);
        }

        public static float widthImpl(Object instance) {
            return ((AuctionHelperOverlay.Rect)instance).width;
        }

        public static float runStep133(Object obj) {
            return ((AuctionHelperOverlay.Rect)obj).x;
        }

        public static float runStep139(Object obj) {
            return ((AuctionHelperOverlay.Rect)obj).y;
        }
    }
}
