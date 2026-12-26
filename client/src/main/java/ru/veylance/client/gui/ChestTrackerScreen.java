package ru.veylance.client.gui;
import ru.veylance.client.module.misc.ChestTrackerModule;
import ru.veylance.client.module.KeyBindSetting;
import ru.veylance.client.util.WidgetSoundSuppression;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ScrollWheelHandler;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.Button.Builder;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public final class ChestTrackerScreen extends Screen {
    private static final Object state114;
    private static final Object state115;
    private static final Object state116;
    private static final Object state117;
    private static final Object state118;
    private static final Object state119;
    private static final Object state120;
    private static final int count211 = 176;
    private static final int count212 = 9;
    private static final int count213 = 6;
    private static final int count214 = 18;
    private static final int count215 = 7;
    private static final int count216 = 17;
    private static final int count217 = 162;
    private static final int count218 = 7;
    private static final int count219 = 215;
    private static final int count220 = 18;
    private static final int count221 = 22;
    private static final int count222 = 49;
    private static final int count223 = 6;
    private final ChestTrackerModule chestTrackerModule1;
    private final long stamp64 = System.nanoTime();
    private final ScrollWheelHandler scrollWheelHandler;
    private List entries33;
    private Object state121;
    private Object state122;
    private Object state123;
    private long stamp65;
    private long stamp66;
    private String label212;
    private int count224;
    private int count225;
    private int count226;
    private int count227;
    private int count228;
    private int count229;

    public ChestTrackerScreen(ChestTrackerModule chestTrackerModule) {
        super(Component.literal("Трекер сундуков"));
        this.scrollWheelHandler = new ScrollWheelHandler();
        List list = List.of();
        this.entries33 = list;
        this.stamp65 = -1L;
        this.label212 = "";
        this.chestTrackerModule1 = chestTrackerModule;
    }

    @Override
    protected void init() {
        Object instance = this;
        int i = Mth.clamp((((ChestTrackerScreen)instance).height - 22 - 49 - 17 - 7 - 8) / 18, 1, 6);
        ((ChestTrackerScreen)instance).count226 = i;
        int i2 = (((ChestTrackerScreen)instance).width - 176) / 2;
        ((ChestTrackerScreen)instance).count224 = i2;
        int i3 = ((ChestTrackerScreen)instance).height - 22;
        int i4 = calcNum123(instance);
        int i5 = (i3 - i4 - 49) / 2 + 22;
        ((ChestTrackerScreen)instance).count225 = i5;
        execStep459(instance);
        Font font = ((ChestTrackerScreen)instance).font;
        int i6 = ((ChestTrackerScreen)instance).count224;
        int i7 = ((ChestTrackerScreen)instance).count225 - 22;
        Object obj = state119;
        EditBox editBox = new EditBox(font, i6, i7, 154, 18, (Component)obj);
        ((ChestTrackerScreen)instance).state121 = editBox;
        ((EditBox)((ChestTrackerScreen)instance).state121).setMaxLength(36);
        Object obj2 = ((ChestTrackerScreen)instance).state121;
        Object obj3 = state119;
        ((EditBox)obj2).setHint((Component)obj3);
        Object obj4 = ((ChestTrackerScreen)instance).state121;
        String str = ((ChestTrackerScreen)instance).label212;
        ((EditBox)obj4).setValue(str);
        Object obj5 = ((ChestTrackerScreen)instance).state121;
        Consumer consumer = resolveConsumer20((ChestTrackerScreen)instance);
        ((EditBox)obj5).setResponder(consumer);
        Object obj6 = ((ChestTrackerScreen)instance).state121;
        ((ChestTrackerScreen)instance).addRenderableWidget((GuiEventListener & NarratableEntry & Renderable)obj6);
        MutableComponent component = Component.literal("×");
        OnPress onPress = resolveOnPress3((ChestTrackerScreen)instance);
        Builder builder2 = Button.builder(component, onPress);
        int i8 = ((ChestTrackerScreen)instance).count224 + 176 - 18;
        int i9 = ((ChestTrackerScreen)instance).count225 - 22;
        Button button = (Button)WidgetSoundSuppression.mute(builder2.bounds(i8, i9, 18, 18).build());
        ((ChestTrackerScreen)instance).addRenderableWidget(button);
        int i10 = ((ChestTrackerScreen)instance).count225;
        int i11 = calcNum123(instance);
        int i12 = i10 + i11 + 29;
        MutableComponent component2 = Component.literal("Снять подсветку");
        OnPress onPress2 = resolveOnPress((ChestTrackerScreen)instance);
        Builder builder3 = Button.builder(component2, onPress2);
        int i13 = ((ChestTrackerScreen)instance).count224;
        Button button2 = (Button)WidgetSoundSuppression.mute(builder3.bounds(i13, i12, 92, 20).build());
        GuiEventListener guiEventListener = ((ChestTrackerScreen)instance).addRenderableWidget(button2);
        Button button3 = (Button)guiEventListener;
        ((ChestTrackerScreen)instance).state122 = button3;
        Object obj7 = state120;
        OnPress onPress3 = resolveOnPress2((ChestTrackerScreen)instance);
        Builder builder4 = Button.builder((Component)obj7, onPress3);
        int i14 = ((ChestTrackerScreen)instance).count224 + 96;
        Button button4 = (Button)WidgetSoundSuppression.mute(builder4.bounds(i14, i12, 80, 20).build());
        GuiEventListener guiEventListener2 = ((ChestTrackerScreen)instance).addRenderableWidget(button4);
        Button button5 = (Button)guiEventListener2;
        ((ChestTrackerScreen)instance).state123 = button5;
        ((ChestTrackerScreen)instance).stamp66 = 0L;
        }

    @Override
    protected void setInitialFocus() {
        Object instance = this;
        }

    @Override
    public boolean isPauseScreen() {
        Object instance = this;
        return false;
        }

    @Override
    public boolean shouldCloseOnEsc() {
        Object instance = this;
        return false;
        }

    public boolean check27() {
        return runStep315(this);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        extractRenderStateImpl(this, graphics, i, i2, f);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent var1_arg, boolean flag) {
        Object instance = this;
        Object obj = var1_arg;
        if (((MouseButtonEvent)obj).button() == 3) {
            ChestTrackerModule.execStep204(((ChestTrackerScreen)instance).chestTrackerModule1);
            execStep86(instance);
            return true;
        }

        if (((MouseButtonEvent)obj).button() != 1) {
            return ((ChestTrackerScreen)instance).evalCheck427((MouseButtonEvent)obj, flag);
        }

        Object obj2 = ((ChestTrackerScreen)instance).state123;
        double d = ((MouseButtonEvent)obj).x();
        double d2 = ((MouseButtonEvent)obj).y();
        if (!((Button)obj2).isMouseOver(d, d2)) {
            execStep86(instance);
        }

        if (((ChestTrackerScreen)instance).evalCheck427((MouseButtonEvent)obj, flag)) {
            return true;
        }

        ((ChestTrackerScreen)instance).clearFocus();
        double d3 = ((MouseButtonEvent)obj).x();
        double d4 = ((ChestTrackerScreen)instance).count224;
        int i = d3 != d4 ? (!Double.isNaN(d3) && !Double.isNaN(d4) ? Double.compare(d3, d4) : 1) : 0;
        if (i >= 0) {
            double obj3 = ((MouseButtonEvent)obj).x();
            double d5 = ((ChestTrackerScreen)instance).count224 + 176 + 2 + 6;
            int i2 = obj3 != d5 ? (!Double.isNaN(obj3) && !Double.isNaN(d5) ? Double.compare(obj3, d5) : -1) : 0;
            if (i2 < 0) {
                double obj4 = ((MouseButtonEvent)obj).y();
                double d6 = ((ChestTrackerScreen)instance).count225 - 22;
                int i3 = obj4 != d6 ? (!Double.isNaN(obj4) && !Double.isNaN(d6) ? Double.compare(obj4, d6) : 1) : 0;
                if (i3 >= 0) {
                    double obj5 = ((MouseButtonEvent)obj).y();
                    int i4 = ((ChestTrackerScreen)instance).count225;
                    int i5 = calcNum123(instance);
                    double d7 = i4 + i5 + 49;
                    int i6 = obj5 != d7 ? (!Double.isNaN(obj5) && !Double.isNaN(d7) ? Double.compare(obj5, d7) : -1) : 0;
                    if (i6 < 0) {
                        execStep45(instance);
                        double d8 = ((MouseButtonEvent)obj).x();
                        double d9 = ((MouseButtonEvent)obj).y();
                        int i7 = calcNum86(instance, d8, d9);
                        if (i7 >= 0) {
                            int obj6 = ((ChestTrackerScreen)instance).entries33.size();
                            if (i7 < obj6) {
                                ChestTrackerModule obj7 = ((ChestTrackerScreen)instance).chestTrackerModule1;
                                Object obj8 = ((ChestTrackerScreen)instance).entries33.get(i7);
                                Object keyResult = ChestTrackerModule.AggregatedItem.keyImpl((ChestTrackerModule.AggregatedItem)obj8);
                                ChestTrackerModule.execStep130(obj7, keyResult);
                            }
                        }

                        return true;
                    }
                }
            }
        }

        ((ChestTrackerScreen)instance).onClose();
        return true;
        }

    @Override
    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        Object instance = this;
        double d5 = ((ChestTrackerScreen)instance).count224;
        int i = d != d5 ? (!Double.isNaN(d) && !Double.isNaN(d5) ? Double.compare(d, d5) : 1) : 0;
        if (i >= 0) {
            double obj = ((ChestTrackerScreen)instance).count224 + 176 + 2 + 6;
            int i2 = d != obj ? (!Double.isNaN(d) && !Double.isNaN(obj) ? Double.compare(d, obj) : -1) : 0;
            if (i2 < 0) {
                double obj2 = ((ChestTrackerScreen)instance).count225;
                int i3 = d2 != obj2 ? (!Double.isNaN(d2) && !Double.isNaN(obj2) ? Double.compare(d2, obj2) : 1) : 0;
                if (i3 >= 0) {
                    int obj3 = ((ChestTrackerScreen)instance).count225;
                    int i4 = calcNum123(instance);
                    double d6 = obj3 + i4;
                    int i5 = d2 != d6 ? (!Double.isNaN(d2) && !Double.isNaN(d6) ? Double.compare(d2, d6) : -1) : 0;
                    if (i5 < 0) {
                        execStep45(instance);
                        int i6 = ((ChestTrackerScreen)instance).count227;
                        int y = ((ChestTrackerScreen)instance).scrollWheelHandler.onMouseScroll(0.0, d4).y;
                        int i7 = i6 - y;
                        ((ChestTrackerScreen)instance).count227 = i7;
                        execStep459(instance);
                        return true;
                    }
                }
            }
        }

        return ((ChestTrackerScreen)instance).evalCheck428(d, d2, d3, d4);
        }

    @Override
    public boolean keyPressed(KeyEvent var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (((EditBox)((ChestTrackerScreen)instance).state121).isFocused()) {
            if (((KeyEvent)obj).key() == 41) {
                ((ChestTrackerScreen)instance).clearFocus();
                return true;
            } else {
                return ((ChestTrackerScreen)instance).evalCheck426((KeyEvent)obj);
            }
        } else {
            if (((KeyEvent)obj).key() != 41) {
                boolean obj2 = ((ChestTrackerScreen)instance).minecraft.options.keyInventory.matches((KeyEvent)obj);
                if (!obj2) {
                    if (!runStep315(instance)) {
                        return ((ChestTrackerScreen)instance).evalCheck426((KeyEvent)obj);
                    }

                    int obj3 = ((KeyEvent)obj).key();
                    int keyCode = ((KeyBindSetting)ChestTrackerModule.resolveObject208(((ChestTrackerScreen)instance).chestTrackerModule1)).getKeyCode();
                    if (obj3 != keyCode) {
                        int obj4 = ((KeyEvent)obj).key();
                        int keyBind = ((ChestTrackerScreen)instance).chestTrackerModule1.getKeyBind();
                        if (obj4 != keyBind) {
                            return ((ChestTrackerScreen)instance).evalCheck426((KeyEvent)obj);
                        }
                    }
                }
            }

            ((ChestTrackerScreen)instance).onClose();
            return true;
        }
        }

    @Override
    public void removed() {
        Object instance = this;
        ((ChestTrackerScreen)instance).clearFocus();
        ((ChestTrackerScreen)instance).execStep954();
        }

    private void lmb_init_3(Button var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        execStep103(obj);
        }

    private void lmb_init_2(Button var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        ChestTrackerModule.execStep204(((ChestTrackerScreen)obj).chestTrackerModule1);
        }

    private void lmb_init_1(Button var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        ((ChestTrackerScreen)obj).onClose();
        }

    private void lmb_init_0(String var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        ((ChestTrackerScreen)obj).label212 = (String)obj2;
        ((ChestTrackerScreen)obj).count227 = 0;
        ((ChestTrackerScreen)obj).stamp65 = -1L;
        }

    private static Consumer<String> resolveConsumer20(ChestTrackerScreen chestTrackerScreen) {
        return makeReturn73(chestTrackerScreen);
    }

    private static OnPress resolveOnPress3(ChestTrackerScreen chestTrackerScreen) {
        return makeReturn74(chestTrackerScreen);
    }

    private static OnPress resolveOnPress(ChestTrackerScreen chestTrackerScreen) {
        return makeReturn75(chestTrackerScreen);
    }

    private static OnPress resolveOnPress2(ChestTrackerScreen chestTrackerScreen) {
        return makeReturn76(chestTrackerScreen);
    }

    public void execStep953(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        super.extractRenderState(graphics, i, i2, f);
    }

    public static void extractRenderStateImpl(Object instance, Object obj, int i, int i2, float f) {
        execStep45(instance);
        execStep374(instance);
        Object obj2 = ((ChestTrackerScreen)instance).state122;
        Object obj3 = ChestTrackerModule.resolveObject422(((ChestTrackerScreen)instance).chestTrackerModule1);
        boolean active = obj3 != null;
        ((Button)obj2).active = active;
        Object obj4 = ((ChestTrackerScreen)instance).state123;
        int i3 = ((ChestTrackerScreen)instance).count228;
        boolean active2 = i3 > 0;
        ((Button)obj4).active = active2;
        int i4 = ((ChestTrackerScreen)instance).count225 + 17;
        int i5 = ((ChestTrackerScreen)instance).count226 * 18;
        int i6 = i4 + i5;
        RenderPipeline guiTextured = RenderPipelines.GUI_TEXTURED;
        Object obj5 = state114;
        int i7 = ((ChestTrackerScreen)instance).count224;
        int i8 = ((ChestTrackerScreen)instance).count225;
        int i9 = ((ChestTrackerScreen)instance).count225;
        int i10 = i6 - i9;
        ((GuiGraphicsExtractor)obj).blit(guiTextured, (Identifier)obj5, i7, i8, 0.0F, 0.0F, 176, i10, 256, 256);
        RenderPipeline guiTextured2 = RenderPipelines.GUI_TEXTURED;
        Object obj6 = state114;
        int i11 = ((ChestTrackerScreen)instance).count224;
        ((GuiGraphicsExtractor)obj).blit(guiTextured2, (Identifier)obj6, i11, i6, 0.0F, 215.0F, 176, 7, 256, 256);
        Font font = ((ChestTrackerScreen)instance).font;
        Component title = ((ChestTrackerScreen)instance).title;
        int i12 = ((ChestTrackerScreen)instance).count224 + 8;
        int i13 = ((ChestTrackerScreen)instance).count225 + 6;
        ((GuiGraphicsExtractor)obj).text(font, title, i12, i13, -12566464, false);
        double d = i;
        double d2 = i2;
        int i14 = calcNum86(instance, d, d2);
        execStep722(instance, obj, i14);
        execStep649(instance, obj);
        int i15 = ((ChestTrackerScreen)instance).entries33.size();
        ChestTrackerModule.AggregatedItem aggregatedItem;
        if (i14 < i15 && i14 >= 0) {
            Object obj7 = ((ChestTrackerScreen)instance).entries33.get(i14);
            aggregatedItem = (ChestTrackerModule.AggregatedItem)obj7;
        } else {
            aggregatedItem = null;
        }

        execStep135(instance, obj, aggregatedItem);
        ((ChestTrackerScreen)instance).execStep953((GuiGraphicsExtractor)obj, i, i2, f);
        if (aggregatedItem != null) {
            Font font2 = ((ChestTrackerScreen)instance).font;
            Object representativeResult = ChestTrackerModule.AggregatedItem.representativeImpl(aggregatedItem);
            ((GuiGraphicsExtractor)obj).setTooltipForNextFrame(font2, (ItemStack)representativeResult, i, i2);
        }
    }

    public boolean evalCheck426(KeyEvent keyEvent) {
        return super.keyPressed(keyEvent);
    }

    public boolean evalCheck427(MouseButtonEvent mouseButtonEvent, boolean flag) {
        return super.mouseClicked(mouseButtonEvent, flag);
    }

    public boolean evalCheck428(double d, double d2, double d3, double d4) {
        return super.mouseScrolled(d, d2, d3, d4);
    }

    public void execStep954() {
        super.removed();
    }

    public static boolean runStep315(Object obj) {
        long obj2 = System.nanoTime();
        long l = ((ChestTrackerScreen)obj).stamp64;
        if (Long.compare(obj2 - l, 120000000L) <= 0) {
            return false;
        } else {
            return ((ChestTrackerScreen)obj).state121 == null ? true : !((EditBox)((ChestTrackerScreen)obj).state121).isFocused();
        }
    }

    public static void execStep45(Object obj) {
        long obj2 = ChestTrackerModule.runStep69(((ChestTrackerScreen)obj).chestTrackerModule1);
        if (Long.compare(((ChestTrackerScreen)obj).stamp65, obj2) != 0) {
            ChestTrackerModule obj3 = ((ChestTrackerScreen)obj).chestTrackerModule1;
            Minecraft minecraft = ((ChestTrackerScreen)obj).minecraft;
            String str = ((ChestTrackerScreen)obj).label212;
            Object aggregatedItemsResult = ChestTrackerModule.aggregatedItemsImpl(obj3, minecraft, str);
            ((ChestTrackerScreen)obj).entries33 = (List)aggregatedItemsResult;
            ChestTrackerModule chestTrackerModule = ((ChestTrackerScreen)obj).chestTrackerModule1;
            Minecraft minecraft2 = ((ChestTrackerScreen)obj).minecraft;
            int i = ChestTrackerModule.runStep317(chestTrackerModule, minecraft2);
            ((ChestTrackerScreen)obj).count228 = i;
            ChestTrackerModule chestTrackerModule2 = ((ChestTrackerScreen)obj).chestTrackerModule1;
            Minecraft minecraft3 = ((ChestTrackerScreen)obj).minecraft;
            Object obj4 = ChestTrackerModule.resolveObject422(((ChestTrackerScreen)obj).chestTrackerModule1);
            int i2 = ChestTrackerModule.runStep238(chestTrackerModule2, minecraft3, obj4);
            ((ChestTrackerScreen)obj).count229 = i2;
            ((ChestTrackerScreen)obj).stamp65 = obj2;
            execStep459(obj);
        }
    }

    public static void execStep86(Object obj) {
        ((ChestTrackerScreen)obj).stamp66 = 0L;
        Object obj2 = ((ChestTrackerScreen)obj).state123;
        Object obj3 = state120;
        ((Button)obj2).setMessage((Component)obj3);
    }

    public static void execStep103(Object obj) {
        execStep374(obj);
        if (Long.compare(((ChestTrackerScreen)obj).stamp66, 0L) != 0) {
            ChestTrackerModule obj2 = ((ChestTrackerScreen)obj).chestTrackerModule1;
            Minecraft minecraft = ((ChestTrackerScreen)obj).minecraft;
            ChestTrackerModule.execStep27(obj2, minecraft);
            execStep86(obj);
        } else {
            long obj3 = System.nanoTime();
            ((ChestTrackerScreen)obj).stamp66 = obj3;
            Object obj4 = ((ChestTrackerScreen)obj).state123;
            MutableComponent component = Component.literal("Подтвердить");
            ((Button)obj4).setMessage(component);
        }
    }

    public static void execStep135(Object obj, Object obj2, Object obj3) {
        int obj4 = ((ChestTrackerScreen)obj).count225;
        int i = calcNum123(obj);
        int i2 = obj4 + i + 5;
        if (obj3 != null) {
            Font font = ((ChestTrackerScreen)obj).font;
            int totalCountResult = ChestTrackerModule.AggregatedItem.totalCountImpl(obj3);
            int chestCountResult = ChestTrackerModule.AggregatedItem.chestCountImpl(obj3);
            String str = (totalCountResult + " шт. · сундуков: " + chestCountResult);
            int i3 = ((ChestTrackerScreen)obj).count224;
            ((GuiGraphicsExtractor)obj2).text(font, str, i3, i2, -1);
            Object nearestChestResult = ChestTrackerModule.AggregatedItem.nearestChestImpl(obj3);
            if (nearestChestResult != null) {
                int x = ((BlockPos)nearestChestResult).getX();
                int y = ((BlockPos)nearestChestResult).getY();
                int z = ((BlockPos)nearestChestResult).getZ();
                String str2 = ("Ближайший: " + x + ", " + y + ", " + z);
                Font font2 = ((ChestTrackerScreen)obj).font;
                String str3 = ((ChestTrackerScreen)obj).font.plainSubstrByWidth(str2, 176);
                int i4 = ((ChestTrackerScreen)obj).count224;
                int i5 = i2 + 11;
                ((GuiGraphicsExtractor)obj2).text(font2, str3, i4, i5, -2236963);
            }
        } else {
            Object obj5 = ChestTrackerModule.resolveObject422(((ChestTrackerScreen)obj).chestTrackerModule1);
            String str4;
            if (obj5 == null) {
                int obj6 = ((ChestTrackerScreen)obj).count228;
                str4 = ("Запомнено сундуков: " + obj6);
            } else {
                int obj7 = ((ChestTrackerScreen)obj).count229;
                int i6 = ((ChestTrackerScreen)obj).count228;
                str4 = ("Подсвечено сундуков: " + obj7 + " из " + i6);
            }

            Font font3 = ((ChestTrackerScreen)obj).font;
            int i7 = ((ChestTrackerScreen)obj).count224;
            ((GuiGraphicsExtractor)obj2).text(font3, str4, i7, i2, -1);
            boolean empty = ((ChestTrackerScreen)obj).entries33.isEmpty();
            String str5;
            if (empty) {
                if (((ChestTrackerScreen)obj).label212.isBlank()) {
                    str5 = "Нет сохранённых предметов";
                } else {
                    str5 = "Ничего не найдено";
                }
            } else {
                str5 = "ЛКМ по предмету — подсветить";
            }

            Font font4 = ((ChestTrackerScreen)obj).font;
            int i8 = ((ChestTrackerScreen)obj).count224;
            int i9 = i2 + 11;
            ((GuiGraphicsExtractor)obj2).text(font4, str5, i8, i9, -2236963);
        }
    }

    public static void execStep374(Object obj) {
        if (Long.compare(((ChestTrackerScreen)obj).stamp66, 0L) != 0) {
            long obj2 = System.nanoTime();
            long l = ((ChestTrackerScreen)obj).stamp66;
            if (Long.compare(obj2 - l, 3000000000L) >= 0) {
                execStep86(obj);
            }
        }
    }

    public static int calcNum86(Object obj, double d, double d2) {
        double obj2 = ((ChestTrackerScreen)obj).count224;
        double d3 = d - obj2 - 7.0;
        double d4 = ((ChestTrackerScreen)obj).count225;
        double d5 = d2 - d4 - 17.0;
        int i = d3 != 0.0 ? (!Double.isNaN(d3) && !Double.isNaN(0.0) ? Double.compare(d3, 0.0) : 1) : 0;
        if (i >= 0) {
            int obj3 = d3 != 162.0 ? (!Double.isNaN(d3) && !Double.isNaN(162.0) ? Double.compare(d3, 162.0) : -1) : 0;
            if (obj3 < 0) {
                int obj4 = d5 != 0.0 ? (!Double.isNaN(d5) && !Double.isNaN(0.0) ? Double.compare(d5, 0.0) : 1) : 0;
                if (obj4 >= 0) {
                    double obj5 = ((ChestTrackerScreen)obj).count226 * 18;
                    int i2 = d5 != obj5 ? (!Double.isNaN(d5) && !Double.isNaN(obj5) ? Double.compare(d5, obj5) : -1) : 0;
                    if (i2 < 0) {
                        int obj6 = ((ChestTrackerScreen)obj).count227;
                        int i3 = (int)d5 / 18;
                        int i4 = (obj6 + i3) * 9;
                        int i5 = (int)d3 / 18;
                        return i4 + i5;
                    }
                }
            }
        }

        return -1;
    }

    public static void execStep459(Object obj) {
        int obj2 = ((ChestTrackerScreen)obj).count227;
        int i = calcNum71(obj);
        int i2 = Mth.clamp(obj2, 0, i);
        ((ChestTrackerScreen)obj).count227 = i2;
    }

    public static void execStep649(Object obj, Object obj2) {
        int obj3 = calcNum71(obj);
        if (obj3 != 0) {
            int obj4 = ((ChestTrackerScreen)obj).count224 + 176 + 2;
            int i = ((ChestTrackerScreen)obj).count225 + 17;
            int i2 = ((ChestTrackerScreen)obj).count226 * 18;
            int i3 = ((ChestTrackerScreen)obj).count226;
            int i4 = i2 * i3;
            int i5 = ((ChestTrackerScreen)obj).count226 + obj3;
            int i6 = i4 / i5;
            int i7 = Math.max(8, i6);
            RenderPipeline guiTextured = RenderPipelines.GUI_TEXTURED;
            Object obj5 = state117;
            ((GuiGraphicsExtractor)obj2).blitSprite(guiTextured, (Identifier)obj5, obj4, i, 6, i2);
            RenderPipeline guiTextured2 = RenderPipelines.GUI_TEXTURED;
            Object obj6 = state118;
            int i8 = i2 - i7;
            int i9 = ((ChestTrackerScreen)obj).count227;
            int i10 = i8 * i9 / obj3;
            int i11 = i + i10;
            ((GuiGraphicsExtractor)obj2).blitSprite(guiTextured2, (Identifier)obj6, obj4, i11, 6, i7);
        }
    }

    public static int calcNum123(Object obj) {
        int obj2 = ((ChestTrackerScreen)obj).count226 * 18;
        return 17 + obj2 + 7;
    }

    public static void execStep722(Object obj, Object obj2, int i) {
        Object obj3 = obj;
        Object obj4 = obj2;
        int i2 = i;
        int i3 = ((ChestTrackerScreen)obj).count227 * 9;
        int i4 = ((ChestTrackerScreen)obj).count226 * 9;

        for (int i5 = 0; i5 < i4; i5++) {
            int obj5 = ((ChestTrackerScreen)obj3).count224 + 7 + 1;
            int i6 = i5 % 9 * 18;
            int i7 = obj5 + i6;
            int i8 = ((ChestTrackerScreen)obj3).count225 + 17 + 1;
            int i9 = i5 / 9 * 18;
            int i10 = i8 + i9;
            int i11 = i3 + i5;
            boolean flag = i11 == i2;
            if (flag) {
                RenderPipeline guiTextured = RenderPipelines.GUI_TEXTURED;
                Object obj6 = state115;
                int i12 = i7 - 4;
                int i13 = i10 - 4;
                ((GuiGraphicsExtractor)obj4).blitSprite(guiTextured, (Identifier)obj6, i12, i13, 24, 24);
            }

            int obj7 = i3 + i5;
            int i14 = ((ChestTrackerScreen)obj3).entries33.size();
            if (obj7 < i14) {
                List obj8 = ((ChestTrackerScreen)obj3).entries33;
                int i15 = i3 + i5;
                Object obj9 = obj8.get(i15);
                ChestTrackerModule.AggregatedItem aggregatedItem = (ChestTrackerModule.AggregatedItem)obj9;
                Object representativeResult = ChestTrackerModule.AggregatedItem.representativeImpl(aggregatedItem);
                int i16 = i3 + i5;
                ((GuiGraphicsExtractor)obj4).item((ItemStack)representativeResult, i7, i10, i16);
                Font font = ((ChestTrackerScreen)obj3).font;
                Object obj10 = resolveObject84(ChestTrackerModule.AggregatedItem.totalCountImpl(aggregatedItem));
                ((GuiGraphicsExtractor)obj4).itemDecorations(font, (ItemStack)representativeResult, i7, i10, (String)obj10);
                Object keyResult = ChestTrackerModule.AggregatedItem.keyImpl(aggregatedItem);
                Object obj11 = ChestTrackerModule.resolveObject422(((ChestTrackerScreen)obj3).chestTrackerModule1);
                if (Objects.equals(keyResult, obj11)) {
                    int obj12 = i7 - 1;
                    int i17 = i10 - 1;
                    ((GuiGraphicsExtractor)obj4).outline(obj12, i17, 18, 18, -11141121);
                }
            }

            if (flag) {
                RenderPipeline guiTextured2 = RenderPipelines.GUI_TEXTURED;
                Object obj13 = state116;
                int i18 = i7 - 4;
                int i19 = i10 - 4;
                ((GuiGraphicsExtractor)obj4).blitSprite(guiTextured2, (Identifier)obj13, i18, i19, 24, 24);
            }
        }
    }

    public static Object resolveObject84(int i) {
        if (i == 1) {
            return null;
        } else if (i >= 1000000) {
            return ((i / 1000000) + "M");
        } else {
            return i >= 1000 ? ((i / 1000) + "k") : Integer.toString(i);
        }
    }

    public static int calcNum71(Object obj) {
        int obj2 = Mth.positiveCeilDiv(((ChestTrackerScreen)obj).entries33.size(), 9);
        int i = ((ChestTrackerScreen)obj).count226;
        int i2 = obj2 - i;
        return Math.max(0, i2);
    }

    public static Consumer<String> makeReturn73(ChestTrackerScreen chestTrackerScreen) {
        return (_p0) -> { ChestTrackerScreen.writeValue193(chestTrackerScreen, (String)_p0); };
    }

    public static OnPress makeReturn74(ChestTrackerScreen chestTrackerScreen) {
        return (_p0) -> { ChestTrackerScreen.writeValue194(chestTrackerScreen, _p0); };
    }

    public static OnPress makeReturn75(ChestTrackerScreen chestTrackerScreen) {
        return (_p0) -> { ChestTrackerScreen.writeValue195(chestTrackerScreen, _p0); };
    }

    public static OnPress makeReturn76(ChestTrackerScreen chestTrackerScreen) {
        return (_p0) -> { ChestTrackerScreen.writeValue196(chestTrackerScreen, _p0); };
    }

    public static void writeValue193(ChestTrackerScreen chestTrackerScreen, String str) {
        chestTrackerScreen.lmb_init_0(str);
    }

    public static void writeValue194(ChestTrackerScreen chestTrackerScreen, Button button) {
        chestTrackerScreen.lmb_init_1(button);
    }

    public static void writeValue195(ChestTrackerScreen chestTrackerScreen, Button button) {
        chestTrackerScreen.lmb_init_2(button);
    }

    public static void writeValue196(ChestTrackerScreen chestTrackerScreen, Button button) {
        chestTrackerScreen.lmb_init_3(button);
    }

    static {
        Identifier obj = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
        state114 = obj;
        Identifier id = Identifier.withDefaultNamespace("container/slot_highlight_back");
        state115 = id;
        Identifier id2 = Identifier.withDefaultNamespace("container/slot_highlight_front");
        state116 = id2;
        Identifier id3 = Identifier.withDefaultNamespace("widget/scroller_background");
        state117 = id3;
        Identifier id4 = Identifier.withDefaultNamespace("widget/scroller");
        state118 = id4;
        MutableComponent component = Component.literal("Поиск");
        state119 = component;
        MutableComponent component2 = Component.literal("Очистить базу");
        state120 = component2;
    }

}
