package ru.veylance.client.gui;
import ru.veylance.client.util.InlineTextField;
import ru.veylance.client.util.ThemeManager;
import ru.veylance.client.util.WorldCreationEnumSwitches;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.tabs.MenuTabBar;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.PresetEditor;
import net.minecraft.client.gui.screens.worldselection.WorldCreationContext;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState.SelectedGameMode;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState.WorldTypeEntry;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Difficulty;
import org.joml.Matrix3x2fStack;
import ru.veylance.mixin.CreateWorldScreenAccessor;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class CreateWorldScreen extends Screen {
    private static final Object state124;
    private static final int count265 = -39296;
    private static final int count266 = -5197640;
    private static final String[] labelArray32;
    private static final String[] labelArray33;
    public static String label234 = "Новый мир";
    public static String label236 = "";
    private final net.minecraft.client.gui.screens.worldselection.CreateWorldScreen createWorldScreen1;
    private final WorldCreationUiState worldCreationUiState1;
    private final InlineTextField inlineTextField19;
    private final InlineTextField inlineTextField20;
    private final Map table40;
    private final List entries43;
    private List entries44;
    private Object state125;
    private long stamp81;
    private long stamp82;
    private long stamp83;
    private int count267;
    private int count268;
    private float ratio470;
    private float ratio471;
    private boolean enabled89;
    private static final float ratio472 = 1240.0F;
    private static final float ratio473 = 712.0F;
    private static final float ratio474 = 340.0F;
    private static final float ratio475 = 184.0F;
    private static final float ratio476 = 260.0F;
    private static final float ratio477 = 360.0F;
    private static final float ratio478 = 364.0F;
    private static final float ratio479 = 832.0F;
    private static final float ratio480 = 1220.0F;

    public CreateWorldScreen(net.minecraft.client.gui.screens.worldselection.CreateWorldScreen createWorldScreen) {
        super(Component.translatable("selectWorld.create"));
        this.table40 = new HashMap();
        this.entries43 = new ArrayList();
        List list = List.of();
        this.entries44 = list;
        this.createWorldScreen1 = createWorldScreen;
        this.worldCreationUiState1 = createWorldScreen.getUiState();
        Runnable task = resolveRunnable89(this);
        this.inlineTextField19 = new InlineTextField("Новый мир", 64, task);
        Runnable task2 = resolveRunnable79(this);
        this.inlineTextField20 = new InlineTextField("например: -4172144997902289642", 64, task2);
        InlineTextField inlineTextField = this.inlineTextField19;
        String text = this.worldCreationUiState1.getName();
        inlineTextField.text = text;
        InlineTextField inlineTextField2 = this.inlineTextField20;
        String text2 = this.worldCreationUiState1.getSeed();
        inlineTextField2.text = text2;
    }

    @Override
    protected void init() {
        Object instance = this;
        net.minecraft.client.gui.screens.worldselection.CreateWorldScreen createWorldScreen = ((CreateWorldScreen)instance).createWorldScreen1;
        int width = ((CreateWorldScreen)instance).width;
        int height = ((CreateWorldScreen)instance).height;
        createWorldScreen.init(width, height);
        if (Long.compare(((CreateWorldScreen)instance).stamp81, 0L) == 0) {
            long obj = System.nanoTime();
            ((CreateWorldScreen)instance).stamp81 = obj;
        }
        }

    @Override
    public void extractBackground(GuiGraphicsExtractor var1_arg, int i, int i2, float f) {
        Object instance = this;
        Object obj = var1_arg;
        long l = System.nanoTime();
        long l2 = ((CreateWorldScreen)instance).stamp81;
        float f2 = (float)(l - l2) / 4.0E8F;
        float f3 = MenuTheme.smooth(Math.min(1.0F, f2));
        float blur = MenuBackdropSettings.INSTANCE.blur;
        MenuTheme.background((GuiGraphicsExtractor)obj, blur);
        float dim = MenuBackdropSettings.INSTANCE.dim;
        boolean flag = ThemeManager.INSTANCE.light();
        int i3 = ((GuiGraphicsExtractor)obj).guiWidth();
        int i4 = ((GuiGraphicsExtractor)obj).guiHeight();
        int i5;
        if (flag) {
            float obj2 = 0.4F * dim;
            float f4 = 0.05F + obj2;
            float f5 = 0.15F * f3;
            float f6 = f4 + f5;
            i5 = MenuTheme.computeIndex11(16777215, f6);
        } else {
            float obj3 = 0.55F * dim;
            float f7 = 0.08F + obj3;
            float f8 = 0.2F * f3;
            float f9 = f7 + f8;
            i5 = MenuTheme.computeIndex11(0, f9);
        }

        ((GuiGraphicsExtractor)obj).fill(0, 0, i3, i4, i5);
        }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        extractRenderStateImpl(this, graphics, i, i2, f);
    }

    private void create() {
        createImpl(this);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent var1_arg, boolean flag) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = instance;
        if (((CreateWorldScreen)instance).state125 == null) {
            return false;
        }

        if (((MouseButtonEvent)obj).button() != 1) {
            return false;
        }

        Object obj3 = ((CreateWorldScreen)instance).state125;
        double d = ((MouseButtonEvent)obj).x();
        float f = ((MenuTheme.Layout)obj3).x(d);
        Object obj4 = ((CreateWorldScreen)instance).state125;
        double d2 = ((MouseButtonEvent)obj).y();
        float f2 = ((MenuTheme.Layout)obj4).y(d2);
        ((CreateWorldScreen)instance).ratio470 = f;
        ((CreateWorldScreen)instance).ratio471 = f2;
        InlineTextField inlineTextField = ((CreateWorldScreen)instance).inlineTextField19;
        InlineTextField inlineTextField2 = ((CreateWorldScreen)instance).inlineTextField20;
        inlineTextField2.focused = false;
        inlineTextField.focused = false;
        int i = ((CreateWorldScreen)instance).entries44.size();

        for (int i2 = i - 1; i2 >= 0; i2--) {
            Object obj5 = ((CreateWorldScreen)obj2).entries44.get(i2);
            CreateWorldScreen.Region region = (CreateWorldScreen.Region)obj5;
            float f3 = CreateWorldScreen.Region.runStep19(region);
            int i3 = f != f3 ? (!Float.isNaN(f) && !Float.isNaN(f3) ? Float.compare(f, f3) : -1) : 0;
            if (i3 >= 0) {
                float obj6 = CreateWorldScreen.Region.runStep19(region);
                float f4 = CreateWorldScreen.Region.runStep132(region);
                float f5 = obj6 + f4;
                int i4 = f != f5 ? (!Float.isNaN(f) && !Float.isNaN(f5) ? Float.compare(f, f5) : 1) : 0;
                if (i4 < 0) {
                    float obj7 = CreateWorldScreen.Region.runStep286(region);
                    int i5 = f2 != obj7 ? (!Float.isNaN(f2) && !Float.isNaN(obj7) ? Float.compare(f2, obj7) : -1) : 0;
                    if (i5 >= 0) {
                        float obj8 = CreateWorldScreen.Region.runStep286(region);
                        float f6 = CreateWorldScreen.Region.runStep70(region);
                        float f7 = obj8 + f6;
                        int i6 = f2 != f7 ? (!Float.isNaN(f2) && !Float.isNaN(f7) ? Float.compare(f2, f7) : 1) : 0;
                        if (i6 < 0) {
                            ((Runnable)CreateWorldScreen.Region.actionImpl(region)).run();
                            return true;
                        }
                    }
                }
            }
        }

        return true;
        }

    @Override
    public boolean keyPressed(KeyEvent var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        boolean focused = ((CreateWorldScreen)instance).inlineTextField19.focused;
        InlineTextField inlineTextField;
        if (focused) {
            inlineTextField = ((CreateWorldScreen)instance).inlineTextField19;
        } else if (((CreateWorldScreen)instance).inlineTextField20.focused) {
            inlineTextField = ((CreateWorldScreen)instance).inlineTextField20;
        } else {
            inlineTextField = null;
        }

        if (inlineTextField != null) {
            if (((KeyEvent)obj).key() == 41 || ((KeyEvent)obj).key() == 43) {
                InlineTextField obj2 = ((CreateWorldScreen)instance).inlineTextField19;
                InlineTextField inlineTextField2 = ((CreateWorldScreen)instance).inlineTextField20;
                inlineTextField2.focused = false;
                obj2.focused = false;
                return true;
            }

            if (((KeyEvent)obj).key() == 40) {
                inlineTextField.focused = false;
                return true;
            }

            Minecraft minecraft = ((CreateWorldScreen)instance).minecraft;
            if (inlineTextField.keyPressed((KeyEvent)obj, minecraft)) {
                return true;
            }
        }

        if (((KeyEvent)obj).key() == 41) {
            onCloseImpl(instance);
            return true;
        } else if (((KeyEvent)obj).key() == 40 && inlineTextField == null) {
            createImpl(instance);
            return true;
        } else {
            return true;
        }
        }

    @Override
    public boolean charTyped(CharacterEvent var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (((CreateWorldScreen)instance).inlineTextField19.focused) {
            return ((CreateWorldScreen)instance).inlineTextField19.charTyped((CharacterEvent)obj);
        } else {
            return ((CreateWorldScreen)instance).inlineTextField20.focused ? ((CreateWorldScreen)instance).inlineTextField20.charTyped((CharacterEvent)obj) : false;
        }
        }

    @Override
    public void onClose() {
        onCloseImpl(this);
    }

    @Override
    public void tick() {
        tickImpl(this);
    }

    @Override
    public void removed() {
        Object instance = this;
        if (((CreateWorldScreen)instance).enabled89 && ((CreateWorldScreen)instance).minecraft.textInputManager() != null) {
            ((CreateWorldScreen)instance).enabled89 = false;
            ((CreateWorldScreen)instance).minecraft.onTextInputFocusChange((GuiEventListener)instance, false);
        }
        }

    private void lmb_input_0(InlineTextField var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        InlineTextField inlineTextField = ((CreateWorldScreen)obj).inlineTextField19;
        InlineTextField inlineTextField2 = ((CreateWorldScreen)obj).inlineTextField19;
        boolean focused = obj2 == inlineTextField2;
        inlineTextField.focused = focused;
        InlineTextField inlineTextField3 = ((CreateWorldScreen)obj).inlineTextField20;
        InlineTextField inlineTextField4 = ((CreateWorldScreen)obj).inlineTextField20;
        boolean focused2 = obj2 == inlineTextField4;
        inlineTextField3.focused = focused2;
        float f = ((CreateWorldScreen)obj).ratio470;
        ((InlineTextField)obj2).press(f);
        }

    private void lmb_moreTab_0(String[] var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = ((Object[])obj2)[3];
        execStep302(obj, obj3);
        }

    private void lmb_worldTab_4() {
        Object obj = this;
        WorldCreationUiState worldCreationUiState = ((CreateWorldScreen)obj).worldCreationUiState1;
        boolean bonusChest = ((CreateWorldScreen)obj).worldCreationUiState1.isBonusChest();
        boolean flag = !bonusChest;
        worldCreationUiState.setBonusChest(flag);
        }

    private void lmb_worldTab_3() {
        Object obj = this;
        WorldCreationUiState worldCreationUiState = ((CreateWorldScreen)obj).worldCreationUiState1;
        boolean generateStructures = ((CreateWorldScreen)obj).worldCreationUiState1.isGenerateStructures();
        boolean flag = !generateStructures;
        worldCreationUiState.setGenerateStructures(flag);
        }

    private void lmb_worldTab_2() {
        Object obj = this;
        InlineTextField inlineTextField = ((CreateWorldScreen)obj).inlineTextField20;
        String text = Long.toString(new Random().nextLong());
        inlineTextField.text = text;
        WorldCreationUiState worldCreationUiState = ((CreateWorldScreen)obj).worldCreationUiState1;
        String text2 = ((CreateWorldScreen)obj).inlineTextField20.text;
        worldCreationUiState.setSeed(text2);
        Map map = ((CreateWorldScreen)obj).table40;
        Float f = 180.0F;
        map.put("diceTurn", f);
        }

    private void lmb_worldTab_1(WorldTypeEntry var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        ((CreateWorldScreen)obj).worldCreationUiState1.setWorldType((WorldTypeEntry)obj2);
        }

    private void lmb_worldTab_0(PresetEditor var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Gui gui = ((CreateWorldScreen)obj).minecraft.gui;
        net.minecraft.client.gui.screens.worldselection.CreateWorldScreen createWorldScreen = ((CreateWorldScreen)obj).createWorldScreen1;
        WorldCreationContext settings = ((CreateWorldScreen)obj).worldCreationUiState1.getSettings();
        Screen screen = ((PresetEditor)obj2).createEditScreen(createWorldScreen, settings);
        gui.setScreen(screen);
        }

    private void lmb_gameTab_3() {
        Object obj = this;
        WorldCreationUiState worldCreationUiState = ((CreateWorldScreen)obj).worldCreationUiState1;
        boolean bonusChest = ((CreateWorldScreen)obj).worldCreationUiState1.isBonusChest();
        boolean flag = !bonusChest;
        worldCreationUiState.setBonusChest(flag);
        }

    private void lmb_gameTab_2() {
        Object obj = this;
        WorldCreationUiState worldCreationUiState = ((CreateWorldScreen)obj).worldCreationUiState1;
        boolean allowCommands = ((CreateWorldScreen)obj).worldCreationUiState1.isAllowCommands();
        boolean flag = !allowCommands;
        worldCreationUiState.setAllowCommands(flag);
        }

    private void lmb_gameTab_1(Difficulty var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        ((CreateWorldScreen)obj).worldCreationUiState1.setDifficulty((Difficulty)obj2);
        }

    private void lmb_gameTab_0(SelectedGameMode var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        ((CreateWorldScreen)obj).worldCreationUiState1.setGameMode((SelectedGameMode)obj2);
        }

    private void lmb_header_0(int i) {
        Object obj = this;
        execStep401(obj, i);
        }

    private void lmb_new_1() {
        Object obj = this;
        WorldCreationUiState worldCreationUiState = ((CreateWorldScreen)obj).worldCreationUiState1;
        Object obj2 = resolveObject199(obj);
        worldCreationUiState.setSeed((String)obj2);
        }

    private void lmb_new_0() {
        Object obj = this;
        WorldCreationUiState worldCreationUiState = ((CreateWorldScreen)obj).worldCreationUiState1;
        Object obj2 = resolveObject266(obj);
        worldCreationUiState.setName((String)obj2);
        }

    private static Runnable resolveRunnable89(CreateWorldScreen createWorldScreen) {
        return makeReturn208(createWorldScreen);
    }

    private static Runnable resolveRunnable79(CreateWorldScreen createWorldScreen) {
        return makeReturn209(createWorldScreen);
    }

    private static Runnable resolveRunnable42(CreateWorldScreen createWorldScreen) {
        return makeReturn210(createWorldScreen);
    }

    private static Runnable resolveRunnable254(CreateWorldScreen createWorldScreen, int i) {
        return makeReturn211(createWorldScreen, i);
    }

    private static Runnable resolveRunnable192(CreateWorldScreen createWorldScreen, SelectedGameMode selectedGameMode) {
        return makeReturn212(createWorldScreen, selectedGameMode);
    }

    private static Runnable resolveRunnable225(CreateWorldScreen createWorldScreen, Difficulty difficulty) {
        return makeReturn213(createWorldScreen, difficulty);
    }

    private static Runnable resolveRunnable82(CreateWorldScreen createWorldScreen) {
        return makeReturn214(createWorldScreen);
    }

    private static Runnable resolveRunnable181(CreateWorldScreen createWorldScreen) {
        return makeReturn215(createWorldScreen);
    }

    private static Runnable resolveRunnable175(CreateWorldScreen createWorldScreen, PresetEditor presetEditor) {
        return makeReturn216(createWorldScreen, presetEditor);
    }

    private static Runnable resolveRunnable68(CreateWorldScreen createWorldScreen, WorldTypeEntry worldTypeEntry) {
        return makeReturn217(createWorldScreen, worldTypeEntry);
    }

    private static Runnable resolveRunnable94(CreateWorldScreen createWorldScreen) {
        return makeReturn218(createWorldScreen);
    }

    private static Runnable resolveRunnable65(CreateWorldScreen createWorldScreen) {
        return makeReturn219(createWorldScreen);
    }

    private static Runnable resolveRunnable122(CreateWorldScreen createWorldScreen) {
        return makeReturn220(createWorldScreen);
    }

    private static Runnable resolveRunnable22(CreateWorldScreen createWorldScreen, String[] strings) {
        return makeReturn221(createWorldScreen, strings);
    }

    private static Runnable resolveRunnable187(CreateWorldScreen createWorldScreen, InlineTextField inlineTextField) {
        return makeReturn222(createWorldScreen, inlineTextField);
    }

    private static Runnable resolveRunnable29(CreateWorldScreen createWorldScreen) {
        return makeReturn223(createWorldScreen);
    }

    private static Runnable resolveRunnable31(CreateWorldScreen createWorldScreen) {
        return makeReturn224(createWorldScreen);
    }

    public static void createImpl(Object instance) {
        boolean blank = ((CreateWorldScreen)instance).worldCreationUiState1.getName().isBlank();
        String str;
        if (blank) {
            str = "Новый мир";
        } else {
            str = ((CreateWorldScreen)instance).worldCreationUiState1.getName();
        }

        label234 = str;
        int[] caseByGameMode = WorldCreationEnumSwitches.CASE_BY_GAME_MODE;
        int i = ((CreateWorldScreen)instance).worldCreationUiState1.getGameMode().ordinal();
        int i2 = caseByGameMode[i];

        String str2 = switch (i2) {
            case 1 -> "Хардкор";
            case 2 -> "Творческий";
            default -> "Выживание";
        };
        Object obj = resolveObject157(((CreateWorldScreen)instance).worldCreationUiState1.getDifficulty());
        String str3 = (" · " + str2 + " · " + obj);
        label236 = str3;
        ((CreateWorldScreenAccessor)((CreateWorldScreen)instance).createWorldScreen1).veylance$create();
    }

    public static void extractRenderStateImpl(Object instance, Object obj, int i, int i2, float f) {
        Object obj2 = instance;
        Object obj3 = obj;
        int i3 = i;
        int i4 = i2;
        boolean flag = UiDrawing.enabled49;
        UiDrawing.enabled49 = true;
        UiDrawing.draw5();

        try {
            execStep82(obj2, obj3, i3, i4);
        } catch (Throwable failure) {
            UiDrawing.enabled49 = flag;
            throw Exceptions.rethrow(failure);
        }

        UiDrawing.enabled49 = flag;

    }

    public static void onCloseImpl(Object instance) {
        ((CreateWorldScreen)instance).createWorldScreen1.popScreen();
    }

    public static void tickImpl(Object instance) {
        ((CreateWorldScreen)instance).createWorldScreen1.tick();
    }

    public static void execStep82(Object obj, Object obj2, int i, int i2) {
        long obj3 = System.nanoTime();
        int i3 = Long.compare(((CreateWorldScreen)obj).stamp82, 0L);
        float f;
        if (i3 == 0) {
            f = 0.016F;
        } else {
            long obj4 = ((CreateWorldScreen)obj).stamp82;
            float f2 = (float)(obj3 - obj4) / 1.0E9F;
            f = Math.min(0.05F, f2);
        }

        ((CreateWorldScreen)obj).stamp82 = obj3;
        boolean flag2;
        boolean flag;
        if (!((CreateWorldScreen)obj).inlineTextField19.focused && !((CreateWorldScreen)obj).inlineTextField20.focused) {
            flag = false;
            flag2 = false;
        } else {
            flag = true;
            flag2 = true;
        }

        boolean obj5 = ((CreateWorldScreen)obj).enabled89;
        if (flag2 != obj5 && ((CreateWorldScreen)obj).minecraft.textInputManager() != null) {
            ((CreateWorldScreen)obj).enabled89 = flag;
            ((CreateWorldScreen)obj).minecraft.onTextInputFocusChange((GuiEventListener)obj, flag);
        }

        int obj6 = ((GuiGraphicsExtractor)obj2).guiWidth();
        int i4 = ((GuiGraphicsExtractor)obj2).guiHeight();
        MenuTheme.Layout layout2 = MenuTheme.layout(obj6, i4);
        ((CreateWorldScreen)obj).state125 = layout2;
        Object obj7 = ((CreateWorldScreen)obj).state125;
        MenuTheme.begin((GuiGraphicsExtractor)obj2, (MenuTheme.Layout)obj7);
        Object obj8 = ((CreateWorldScreen)obj).state125;
        double d = i;
        float f3 = ((MenuTheme.Layout)obj8).x(d);
        ((CreateWorldScreen)obj).ratio470 = f3;
        Object obj9 = ((CreateWorldScreen)obj).state125;
        double d2 = i2;
        float f4 = ((MenuTheme.Layout)obj9).y(d2);
        ((CreateWorldScreen)obj).ratio471 = f4;
        ((CreateWorldScreen)obj).entries43.clear();
        long l = ((CreateWorldScreen)obj).stamp81;
        float f5 = (float)(obj3 - l) / 3.4E8F;
        float f6 = Math.min(1.0F, f5);
        float f7 = (float)Math.pow(1.0F - f6, 3.0);
        float f8 = 1.0F - f7;
        float f9 = ((GuiShapeRenderer)state124).opacity();
        Object obj10 = state124;
        float f10 = f9 * f8;
        ((GuiShapeRenderer)obj10).draw41(f10);
        float f11 = 0.025F * f8;
        float f12 = 0.975F + f11;
        ((GuiGraphicsExtractor)obj2).pose().pushMatrix();
        ((GuiGraphicsExtractor)obj2).pose().translate(960.0F, 540.0F);
        ((GuiGraphicsExtractor)obj2).pose().scale(f12, f12);
        Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj2).pose();
        float f13 = -960.0F;
        float f14 = -540.0F;
        matrix3x2fStack.translate(f13, f14);
        GuiGraphicsExtractor canvas = (GuiGraphicsExtractor)obj2;
        boolean light = ThemeManager.INSTANCE.light();
        int panel = light ? 0xF0F4F5F9 : 0xE91B1D27;
        // Three independent surfaces with visible background between them.
        MenuTheme.frostedGlass(canvas, 340, 178, 1240, 78, 20, panel, -1, false);
        MenuTheme.frostedGlass(canvas, 340, 276, 860, 620, 22, panel, -1, false);
        MenuTheme.frostedGlass(canvas, 1224, 276, 356, 620, 22, panel, -1, false);
        execStep253(obj, obj2, f);
        long l2 = ((CreateWorldScreen)obj).stamp83;
        float f15 = (float)(obj3 - l2) / 2.6E8F;
        float f16 = MenuTheme.smooth(Math.min(1.0F, f15));
        ScreenRectangle screenRectangle = ((GuiShapeRenderer)state124).resolveScreenRectangle2();
        ((GuiShapeRenderer)state124).render185((GuiGraphicsExtractor)obj2, 341.0F, 261.0F, 880.0F, 634.0F);
        int i8 = f16 != 1.0F ? (!Float.isNaN(f16) && !Float.isNaN(1.0F) ? Float.compare(f16, 1.0F) : 1) : 0;
        if (i8 < 0) {
            Object obj13 = state124;
            float f17 = f9 * f8;
            float f18 = 1.0F - f16;
            float f19 = f17 * f18;
            ((GuiShapeRenderer)obj13).draw41(f19);
            ((GuiGraphicsExtractor)obj2).pose().pushMatrix();
            Matrix3x2fStack matrix3x2fStack2 = ((GuiGraphicsExtractor)obj2).pose();
            float f20 = -20.0F * f16;
            matrix3x2fStack2.translate(f20, 0.0F);
            List list = ((CreateWorldScreen)obj).entries43;
            ArrayList list2 = new ArrayList(list);
            int i9 = ((CreateWorldScreen)obj).count268;
            execStep762(obj, obj2, i9, 268.0F, f);
            ((CreateWorldScreen)obj).entries43.clear();
            ((CreateWorldScreen)obj).entries43.addAll(list2);
            ((GuiGraphicsExtractor)obj2).pose().popMatrix();
        }

        Object obj14 = state124;
        float f21 = f9 * f8 * f16;
        ((GuiShapeRenderer)obj14).draw41(f21);
        ((GuiGraphicsExtractor)obj2).pose().pushMatrix();
        Matrix3x2fStack matrix3x2fStack3 = ((GuiGraphicsExtractor)obj2).pose();
        float f22 = 1.0F - f16;
        float f23 = 20.0F * f22;
        matrix3x2fStack3.translate(f23, 0.0F);
        int i10 = ((CreateWorldScreen)obj).count267;
        execStep762(obj, obj2, i10, 268.0F, f);
        ((GuiGraphicsExtractor)obj2).pose().popMatrix();
        ((GuiShapeRenderer)state124).draw40(screenRectangle);
        Object obj15 = state124;
        float f24 = f9 * f8;
        ((GuiShapeRenderer)obj15).draw41(f24);
        int i11 = MenuTheme.mute();
        UiDrawing.icon((GuiGraphicsExtractor)obj2, "bulb", 364.0F, 863.0F, 12.0F, i11);
        FontRenderer.Face face = UiDrawing.face15;
        int i12 = MenuTheme.mute();
        UiDrawing.text((GuiGraphicsExtractor)obj2, face, "Настройки можно изменить позже в параметрах мира", 383.0F, 869.0F, 11.0F, i12);
        execStep157(obj, obj2, f);
        ((GuiGraphicsExtractor)obj2).pose().popMatrix();
        ((GuiShapeRenderer)state124).draw41(f9);
        List list3 = List.copyOf(((CreateWorldScreen)obj).entries43);
        ((CreateWorldScreen)obj).entries44 = list3;
        MenuTheme.end((GuiGraphicsExtractor)obj2);
    }

    public static Object resolveObject157(Object obj) {
        int[] caseByDifficulty = WorldCreationEnumSwitches.CASE_BY_DIFFICULTY;
        int i = ((Difficulty)obj).ordinal();
        int i2 = caseByDifficulty[i];

        return switch (i2) {
            case 1 -> "Мирная";
            case 2 -> "Лёгкая";
            case 3 -> "Сложная";
            default -> "Нормальная";
        };
    }

    public static Object resolveObject199(Object obj) {
        return ((CreateWorldScreen)obj).inlineTextField20.text;
    }

    public static void execStep302(Object obj, Object obj2) {
        MenuTabBar obj3 = ((CreateWorldScreenAccessor)((CreateWorldScreen)obj).createWorldScreen1).veylance$tabs();
        if (obj3 != null) {
            obj3.selectTab(2, false);
        }

        String string = Component.translatable((String)obj2).getString();

        for (Object obj4 : ((CreateWorldScreen)obj).createWorldScreen1.children()) {
            GuiEventListener obj5 = (GuiEventListener)obj4;
            boolean flag = obj5 instanceof Button;
            if (flag) {
                Button obj6 = (Button)obj5;
                if (obj6.getMessage().getString().equals(string) && obj6.active) {
                    KeyEvent keyEvent = new KeyEvent(40, 0, 0);
                    obj6.onPress(keyEvent);
                    return;
                }
            }
        }
    }

    public static Object resolveObject266(Object obj) {
        return ((CreateWorldScreen)obj).inlineTextField19.text;
    }

    public static void execStep401(Object obj, int i) {
        int obj2 = ((CreateWorldScreen)obj).count267;
        if (i != obj2) {
            int obj3 = ((CreateWorldScreen)obj).count267;
            ((CreateWorldScreen)obj).count268 = obj3;
            ((CreateWorldScreen)obj).count267 = i;
            long l = System.nanoTime();
            ((CreateWorldScreen)obj).stamp83 = l;
            InlineTextField inlineTextField = ((CreateWorldScreen)obj).inlineTextField19;
            InlineTextField inlineTextField2 = ((CreateWorldScreen)obj).inlineTextField20;
            inlineTextField2.focused = false;
            inlineTextField.focused = false;
        }
    }

    public static void execStep157(Object obj, Object obj2, float f) {
        Object obj3 = obj;
        Object obj4 = obj2;
        float f2 = f;
        Object obj5 = state124;
        int i = UiDrawing.line();
        
        List normalPresetList = ((CreateWorldScreen)obj).worldCreationUiState1.getNormalPresetList();
        WorldTypeEntry worldType = ((CreateWorldScreen)obj).worldCreationUiState1.getWorldType();
        int i2 = normalPresetList.indexOf(worldType);
        int i3 = Math.max(0, i2);
        GuiGraphicsExtractor summary = (GuiGraphicsExtractor)obj2;
        UiDrawing.guiShapeRenderer20.render191(summary,1245,296,310,138,16,UiDrawing.accent(0.10F));
        UiDrawing.text(summary,FontRenderer.Face.SF_MEDIUM,"ПАРАМЕТРЫ МИРА",1265,321,11,UiDrawing.mute());
        UiDrawing.icon(summary,"box",1265,345,42,UiDrawing.accent());
        UiDrawing.text(summary,FontRenderer.Face.SF_BOLD,"Ваш новый мир",1323,361,18,UiDrawing.computeIndex47());
        UiDrawing.text(summary,FontRenderer.Face.SF_REGULAR,"Всё готово к созданию",1323,386,12,UiDrawing.mute());
        float f3 = 450.0F;
        FontRenderer.Face face = UiDrawing.face16;
        FontRenderer.Face face2 = UiDrawing.face16;
        boolean blank = ((CreateWorldScreen)obj).worldCreationUiState1.getName().isBlank();
        String str;
        if (blank) {
            str = "Новый мир";
        } else {
            str = ((CreateWorldScreen)obj).worldCreationUiState1.getName();
        }

        String obj6 = UiDrawing.resolveLabel5(face2, str, 18.0F, 310.0F);
        float f4 = f3 + 9.0F;
        int i4 = UiDrawing.computeIndex47();
        UiDrawing.measure11((GuiGraphicsExtractor)obj2, "cw.prev.name", face, obj6, 1245.0F, f4, 18.0F, i4);
        FontRenderer.Face face3 = UiDrawing.face18;
        String targetFolder = ((CreateWorldScreen)obj).worldCreationUiState1.getTargetFolder();
        String str2 = ("saves/" + targetFolder);
        float f5 = f3 + 30.0F;
        int i5 = MenuTheme.mute();
        UiDrawing.measure11((GuiGraphicsExtractor)obj2, "cw.prev.folder", face3, str2, 1245.0F, f5, 11.0F, i5);
        float f6 = f3 + 46.0F;
        int[] caseByGameMode = WorldCreationEnumSwitches.CASE_BY_GAME_MODE;
        int i6 = ((CreateWorldScreen)obj).worldCreationUiState1.getGameMode().ordinal();
        int i7 = caseByGameMode[i6];

        String[] strings = new String[]{switch (i7) {
            case 1 -> "Хардкор";
            case 2 -> "Творческий";
            case 3 -> "Отладка";
            default -> "Выживание";
        }, null, null};
        Object obj7 = resolveObject157(((CreateWorldScreen)obj).worldCreationUiState1.getDifficulty());
        strings[1] = (String)(obj7);
        boolean allowCommands = ((CreateWorldScreen)obj).worldCreationUiState1.isAllowCommands();
        String str3;
        if (allowCommands) {
            str3 = "Команды вкл";
        } else {
            str3 = "Команды выкл";
        }

        strings[2] = str3;
        float f7 = 1245.0F;
        int i8 = 0;

        while (true) {
            int length = Array.getLength(strings);
            if (i8 >= length) {
                float obj12 = f6 + 38.0F;
                String string = ((CreateWorldScreen)obj3).worldCreationUiState1.getWorldType().describePreset().getString();
                String[][] strings2 = new String[5][];
                String[] strings3 = new String[]{"Тип мира", string};
                ((Object[])strings2)[0] = strings3;
                String[] strings4 = new String[]{"Сид", null};
                boolean blank2 = ((CreateWorldScreen)obj3).worldCreationUiState1.getSeed().isBlank();
                String str5;
                if (blank2) {
                    str5 = "случайный";
                } else {
                    str5 = ((CreateWorldScreen)obj3).worldCreationUiState1.getSeed();
                }

                strings4[1] = str5;
                ((Object[])strings2)[1] = strings4;
                String[] strings5 = new String[]{"Строения", null};
                boolean generateStructures = ((CreateWorldScreen)obj3).worldCreationUiState1.isGenerateStructures();
                String str6;
                if (generateStructures) {
                    str6 = "Вкл";
                } else {
                    str6 = "Выкл";
                }

                strings5[1] = str6;
                ((Object[])strings2)[2] = strings5;
                String[] strings6 = new String[]{"Бонусный сундук", null};
                boolean bonusChest = ((CreateWorldScreen)obj3).worldCreationUiState1.isBonusChest();
                String str7;
                if (bonusChest) {
                    str7 = "Вкл";
                } else {
                    str7 = "Выкл";
                }

                strings6[1] = str7;
                ((Object[])strings2)[3] = strings6;
                String[] strings7 = new String[]{"Версия", null};
                String str8 = SharedConstants.getCurrentVersion().name();
                strings7[1] = str8;
                ((Object[])strings2)[4] = strings7;
                int length2 = Array.getLength(strings2);

                for (int i11 = 0; i11 < length2; i11++) {
                    Object obj13 = ((Object[])strings2)[i11];
                    FontRenderer.Face face6 = UiDrawing.face15;
                    Object obj14 = ((Object[])obj13)[0];
                    float f13 = obj12 + 8.0F;
                    int i12 = MenuTheme.sub();
                    UiDrawing.text((GuiGraphicsExtractor)obj4, face6, (String)obj14, 1245.0F, f13, 12.5F, i12);
                    FontRenderer.Face face7 = UiDrawing.face16;
                    Object obj15 = ((Object[])obj13)[1];
                    String str9 = UiDrawing.resolveLabel5(face7, (String)obj15, 12.5F, 170.0F);
                    float f14 = UiDrawing.width(UiDrawing.face16, str9, 12.5F);
                    ScreenRectangle screenRectangle2 = ((GuiShapeRenderer)state124).resolveScreenRectangle2();
                    Object obj16 = state124;
                    float f15 = 1375.0F;
                    float f16 = obj12 - 2.0F;
                    ((GuiShapeRenderer)obj16).render185((GuiGraphicsExtractor)obj4, f15, f16, 180.0F, 20.0F);
                    Object obj17 = ((Object[])obj13)[0];
                    String str10 = ("cw.row." + obj17);
                    FontRenderer.Face face8 = UiDrawing.face16;
                    float f17 = 1555.0F - f14;
                    float f18 = obj12 + 8.0F;
                    int i13 = UiDrawing.computeIndex47();
                    UiDrawing.measure11((GuiGraphicsExtractor)obj4, str10, face8, str9, f17, f18, 12.5F, i13);
                    ((GuiShapeRenderer)state124).draw40(screenRectangle2);
                    obj12 += 26.0F;
                }

                float obj18 = 784.0F;
                Object obj19 = state124;
                float f19 = obj18 - 14.0F;
                int i14 = UiDrawing.line();
                ((GuiShapeRenderer)obj19).render191((GuiGraphicsExtractor)obj4, 1245.0F, f19, 310.0F, 1.0F, 0.0F, i14);
                float f20 = calcScalar74(obj3, "create", 1245.0F, obj18, 310.0F, 42.0F, f2);
                Object obj20 = state124;
                int i15 = UiDrawing.computeIndex30(f20);
                ((GuiShapeRenderer)obj20).render191((GuiGraphicsExtractor)obj4, 1245.0F, obj18, 310.0F, 42.0F, 9.0F, i15);
                float f21 = UiDrawing.width(UiDrawing.face16, "Создать мир", 12.5F);
                float f22 = 20.0F + f21;
                float f23 = 155.0F;
                float f24 = 1245.0F + f23;
                float f25 = f22 / 2.0F;
                float f26 = f24 - f25;
                float f27 = obj18 + 14.5F;
                int i16 = UiDrawing.computeIndex36();
                UiDrawing.icon((GuiGraphicsExtractor)obj4, "plus", f26, f27, 13.0F, i16);
                FontRenderer.Face face9 = UiDrawing.face16;
                float f28 = 155.0F;
                float f29 = 1245.0F + f28;
                float f30 = f22 / 2.0F;
                float f31 = f29 - f30 + 20.0F;
                float f32 = obj18 + 21.0F;
                int i17 = UiDrawing.computeIndex36();
                UiDrawing.text((GuiGraphicsExtractor)obj4, face9, "Создать мир", f31, f32, 12.5F, i17);
                Runnable task = resolveRunnable29((CreateWorldScreen)obj3);
                execStep121(obj3, 1245.0F, obj18, 310.0F, 42.0F, task);
                float f33 = calcScalar74(obj3, "cancel", 1245.0F, 834.0F, 310.0F, 38.0F, f2);
                Object obj21 = state124;
                int i18 = UiDrawing.computeIndex18();
                int i19 = MenuTheme.computeIndex11(UiDrawing.computeIndex47(), 0.14F);
                float f34 = 0.5F * f33;
                int i20 = UiDrawing.mix(i18, i19, f34);
                ((GuiShapeRenderer)obj21).render191((GuiGraphicsExtractor)obj4, 1245.0F, 834.0F, 310.0F, 38.0F, 9.0F, i20);
                Object obj22 = state124;
                int i21 = UiDrawing.line();
                ((GuiShapeRenderer)obj22).outline((GuiGraphicsExtractor)obj4, 1245.0F, 834.0F, 310.0F, 38.0F, 9.0F, i21, 1.0F);
                float f35 = UiDrawing.width(UiDrawing.face16, "Отмена", 12.5F);
                float f36 = 20.0F + f35;
                float f37 = 155.0F;
                float f38 = 1245.0F + f37;
                float f39 = f36 / 2.0F;
                float f40 = f38 - f39;
                float f41 = 846.5F;
                int i22 = UiDrawing.computeIndex47();
                UiDrawing.icon((GuiGraphicsExtractor)obj4, "x", f40, f41, 13.0F, i22);
                FontRenderer.Face face10 = UiDrawing.face16;
                float f42 = 155.0F;
                float f43 = 1245.0F + f42;
                float f44 = f36 / 2.0F;
                float f45 = f43 - f44 + 20.0F;
                float f46 = 853.0F;
                int i23 = UiDrawing.computeIndex47();
                UiDrawing.text((GuiGraphicsExtractor)obj4, face10, "Отмена", f45, f46, 12.5F, i23);
                Runnable task2 = resolveRunnable31((CreateWorldScreen)obj3);
                execStep121(obj3, 1245.0F, 834.0F, 310.0F, 38.0F, task2);
                return;
            }

            String obj8 = ("chipW" + i8);
            FontRenderer.Face face4 = UiDrawing.face16;
            Object obj9 = strings[i8];
            float f8 = UiDrawing.width(face4, (String)obj9, 11.0F) + 16.0F;
            float f9 = runStep381(obj3, obj8, f8, f2, 16.0F);
            Object obj10 = state124;
            int i9;
            if (i8 == 0) {
                i9 = UiDrawing.accent();
            } else {
                i9 = MenuTheme.computeIndex11(UiDrawing.computeIndex47(), 0.08F);
            }

            ((GuiShapeRenderer)obj10).render191((GuiGraphicsExtractor)obj4, f7, f6, f9, 22.0F, 6.0F, i9);
            ScreenRectangle screenRectangle = ((GuiShapeRenderer)state124).resolveScreenRectangle2();
            ((GuiShapeRenderer)state124).render185((GuiGraphicsExtractor)obj4, f7, f6, f9, 22.0F);
            String str4 = ("cw.chip" + i8);
            FontRenderer.Face face5 = UiDrawing.face16;
            Object obj11 = strings[i8];
            float f10 = f7 + 8.0F;
            float f11 = f6 + 11.0F;
            int i10;
            if (i8 == 0) {
                i10 = UiDrawing.computeIndex36();
            } else {
                i10 = UiDrawing.computeIndex47();
            }

            UiDrawing.measure11((GuiGraphicsExtractor)obj4, str4, face5, (String)obj11, f10, f11, 11.0F, i10);
            ((GuiShapeRenderer)state124).draw40(screenRectangle);
            float f12 = f9 + 6.0F;
            f7 += f12;
            i8++;
        }

    }

    public static void execStep253(Object obj, Object obj2, float f) {
        Object obj3 = obj;
        Object obj4 = obj2;
        float f2 = f;
        float f3 = calcScalar74(obj, "back", 364.0F, 203.0F, 38.0F, 38.0F, f);
        Object obj5 = state124;
        int i = UiDrawing.computeIndex18();
        int i2 = MenuTheme.computeIndex11(UiDrawing.computeIndex47(), 0.14F);
        float f4 = 0.5F * f3;
        int i3 = UiDrawing.mix(i, i2, f4);
        ((GuiShapeRenderer)obj5).render191((GuiGraphicsExtractor)obj2, 364.0F, 203.0F, 38.0F, 38.0F, 10.0F, i3);
        Object obj6 = state124;
        int i4 = UiDrawing.line();
        ((GuiShapeRenderer)obj6).outline((GuiGraphicsExtractor)obj2, 364.0F, 203.0F, 38.0F, 38.0F, 10.0F, i4, 1.0F);
        float f5 = 375.0F;
        float f6 = f3 * 1.5F;
        float f7 = f5 - f6;
        float f8 = 214.0F;
        int i5 = UiDrawing.computeIndex47();
        UiDrawing.icon((GuiGraphicsExtractor)obj2, "back", f7, f8, 16.0F, i5);
        Runnable task = resolveRunnable42((CreateWorldScreen)obj);
        execStep121(obj, 364.0F, 203.0F, 38.0F, 38.0F, task);
        FontRenderer.Face face = UiDrawing.face16;
        int i6 = UiDrawing.computeIndex47();
        UiDrawing.text((GuiGraphicsExtractor)obj2, face, "Создайте свой мир", 416.0F, 215.0F, 20.0F, i6);
        FontRenderer.Face face2 = UiDrawing.face15;
        String str = SharedConstants.getCurrentVersion().name();
        String str2 = ("Одиночная игра · Minecraft " + str);
        int i7 = MenuTheme.sub();
        UiDrawing.text((GuiGraphicsExtractor)obj2, face2, str2, 416.0F, 236.0F, 12.0F, i7);
        int length = Array.getLength(labelArray32);
        float[] floats = new float[length];
        int i8 = Array.getLength(labelArray32) - 1;
        int i9 = 2 * i8;
        float f9 = 6 + i9;
        int i10 = 0;

        while (true) {
            int length2 = Array.getLength(labelArray32);
            if (i10 >= length2) {
                float obj9 = 1556.0F - f9;
                Object obj10 = state124;
                int i11 = UiDrawing.computeIndex18();
                ((GuiShapeRenderer)obj10).render191((GuiGraphicsExtractor)obj2, obj9, 205.0F, f9, 34.0F, 9.0F, i11);
                Object obj11 = state124;
                int i12 = UiDrawing.line();
                ((GuiShapeRenderer)obj11).outline((GuiGraphicsExtractor)obj2, obj9, 205.0F, f9, 34.0F, 9.0F, i12, 1.0F);
                int length3 = Array.getLength(labelArray32);
                float[] floats2 = new float[length3];
                float f12 = obj9 + 3.0F;
                int i13 = 0;

                while (true) {
                    int length4 = Array.getLength(labelArray32);
                    if (i13 >= length4) {
                        int obj12 = ((CreateWorldScreen)obj).count267;
                        float f14 = floats2[obj12];
                        float f15 = runStep381(obj, "pillX", f14, f, 16.0F);
                        int i14 = ((CreateWorldScreen)obj).count267;
                        float f16 = floats[i14];
                        float f17 = runStep381(obj, "pillW", f16, f, 16.0F);
                        Object obj13 = state124;
                        float f18 = 208.0F;
                        int i15 = UiDrawing.accent();
                        ((GuiShapeRenderer)obj13).render191((GuiGraphicsExtractor)obj2, f15, f18, f17, 28.0F, 7.0F, i15);
                        int i16 = 0;

                        while (true) {
                            int length5 = Array.getLength(labelArray32);
                            if (i16 >= length5) {
                                return;
                            }

                            float obj14 = floats2[i16];
                            float f19 = Math.abs(f15 - obj14);
                            float f20 = floats[i16];
                            float f21 = Math.max(1.0F, f20);
                            float f22 = f19 / f21;
                            float f23 = 1.0F - f22;
                            float f24 = Math.max(0.0F, f23);
                            String str3 = ("tab" + i16);
                            float f25 = floats2[i16];
                            float f26 = 208.0F;
                            float f27 = floats[i16];
                            float f28 = calcScalar74(obj3, str3, f25, f26, f27, 28.0F, f2);
                            int i17 = MenuTheme.sub();
                            int i18 = UiDrawing.computeIndex47();
                            int i19 = UiDrawing.mix(i17, i18, f28);
                            int i20 = UiDrawing.computeIndex36();
                            int i21 = UiDrawing.mix(i19, i20, f24);
                            Object obj15 = labelArray33[i16];
                            float f29 = floats2[i16] + 14.0F;
                            float f30 = 215.5F;
                            UiDrawing.icon((GuiGraphicsExtractor)obj4, (String)obj15, f29, f30, 13.0F, i21);
                            FontRenderer.Face face3 = UiDrawing.face16;
                            Object obj16 = labelArray32[i16];
                            float f31 = floats2[i16] + 34.0F;
                            float f32 = 222.0F;
                            UiDrawing.text((GuiGraphicsExtractor)obj4, face3, (String)obj16, f31, f32, 12.5F, i21);
                            float f33 = floats2[i16];
                            float f34 = 208.0F;
                            float f35 = floats[i16];
                            Runnable task2 = resolveRunnable254((CreateWorldScreen)obj3, i16);
                            execStep121(obj3, f33, f34, f35, 28.0F, task2);
                            i16++;
                        }
                    }

                    floats2[i13] = f12;
                    float f13 = floats[i13] + 2.0F;
                    f12 += f13;
                    i13++;
                }
            }

            FontRenderer.Face obj7 = UiDrawing.face16;
            Object obj8 = labelArray32[i10];
            float f10 = UiDrawing.width(obj7, (String)obj8, 12.5F);
            float f11 = 34.0F + f10 + 14.0F;
            floats[i10] = f11;
            f9 += f11;
            i10++;
        }

    }

    public static void execStep762(Object obj, Object obj2, int i, float f, float f2) {
        switch (i) {
            case 0:
                float obj3 = f + 16.0F;
                execStep335(obj, obj2, 364.0F, obj3, 832.0F, f2);
                break;
            case 1:
                float obj4 = f + 16.0F;
                execStep40(obj, obj2, 364.0F, obj4, 832.0F, f2);
                break;
            default:
                float obj5 = f + 16.0F;
                execStep43(obj, obj2, 364.0F, obj5, 832.0F, f2);
        }
    }

    public static void execStep40(Object obj, Object obj2, float f, float f2, float f3, float f4) {
        Object obj3 = obj;
        Object obj4 = obj2;
        float f5 = f;
        float f6 = f4;
        FontRenderer.Face face = UiDrawing.face16;
        float f7 = f2 + 14.0F;
        int i = UiDrawing.white(0.9F);
        UiDrawing.text((GuiGraphicsExtractor)obj2, face, "Тип мира", f, f7, 12.0F, i);
        PresetEditor presetEditor = ((CreateWorldScreen)obj).worldCreationUiState1.getPresetEditor();
        float f8 = UiDrawing.width(UiDrawing.face15, "Настроить", 11.0F);
        float f9 = 27.0F + f8 + 10.0F;
        float f10 = f + f3 - f9;
        float f11;
        if (presetEditor != null) {
            f11 = calcScalar74(obj, "configure", f10, f2, f9, 28.0F, f4);
        } else {
            f11 = 0.0F;
        }

        Object obj5 = state124;
        float f12 = 0.05F * f11;
        int i2 = UiDrawing.white(0.04F + f12);
        ((GuiShapeRenderer)obj5).render191((GuiGraphicsExtractor)obj2, f10, f2, f9, 28.0F, 7.0F, i2);
        int i3;
        if (presetEditor != null) {
            float obj6 = 0.35F * f11;
            i3 = UiDrawing.white(0.6F + obj6);
        } else {
            i3 = UiDrawing.white(0.3F);
        }

        float obj7 = f10 + 10.0F;
        float f13 = f2 + 8.5F;
        UiDrawing.icon((GuiGraphicsExtractor)obj2, "sliders", obj7, f13, 11.0F, i3);
        FontRenderer.Face face2 = UiDrawing.face15;
        float f14 = f10 + 27.0F;
        float f15 = f2 + 14.0F;
        UiDrawing.text((GuiGraphicsExtractor)obj2, face2, "Настроить", f14, f15, 11.0F, i3);
        if (presetEditor != null) {
            Runnable obj8 = resolveRunnable175((CreateWorldScreen)obj, presetEditor);
            execStep121(obj, f10, f2, f9, 28.0F, obj8);
        }

        float obj9 = f2 + 36.0F;
        List normalPresetList = ((CreateWorldScreen)obj).worldCreationUiState1.getNormalPresetList();
        int i4 = normalPresetList.size();
        int i5 = Math.min(5, i4);
        int i6 = Math.max(1, i5);
        int i7 = i6 - 1;
        float f16 = 8 * i7;
        float f17 = f3 - f16;
        float f18 = i6;
        float f19 = f17 / f18;

        for (int i8 = 0; i8 < i6; i8++) {
            Object obj10 = normalPresetList.get(i8);
            WorldTypeEntry worldTypeEntry = (WorldTypeEntry)obj10;
            float f20 = i8;
            float f21 = f19 + 8.0F;
            float f22 = f20 * f21;
            float f23 = f5 + f22;
            String str = ("type" + i8);
            WorldTypeEntry worldType = ((CreateWorldScreen)obj3).worldCreationUiState1.getWorldType();
            boolean flag = worldTypeEntry.equals(worldType);
            float f24;
            if (flag) {
                f24 = 1.0F;
            } else {
                f24 = 0.0F;
            }

            float obj11 = runStep381(obj3, str, f24, f6, 14.0F);
            String str2 = ("type" + i8);
            float f25 = calcScalar74(obj3, str2, f23, obj9, f19, 99.0F, f6);
            Object obj12 = state124;
            float f26 = 0.03F * f25;
            int i9 = UiDrawing.white(0.03F + f26);
            int i10 = MenuTheme.computeIndex11(UiDrawing.accent(), 0.08F);
            int i11 = UiDrawing.mix(i9, i10, obj11);
            ((GuiShapeRenderer)obj12).render191((GuiGraphicsExtractor)obj4, f23, obj9, f19, 99.0F, 10.0F, i11);
            Object obj13 = state124;
            float f27 = 0.06F * f25;
            int i12 = UiDrawing.white(0.07F + f27);
            int i13 = MenuTheme.computeIndex11(UiDrawing.accent(), 0.6F);
            int i14 = UiDrawing.mix(i12, i13, obj11);
            float f28 = 0.5F * obj11;
            float f29 = 1.0F + f28;
            ((GuiShapeRenderer)obj13).outline((GuiGraphicsExtractor)obj4, f23, obj9, f19, 99.0F, 10.0F, i14, f29);
            float f30 = f23 + 5.0F;
            float f31 = obj9 + 5.0F - f25;
            float f32 = f19 - 10.0F;
            execStep449(obj3, obj4, f30, f31, f32, 64.0F, 7.0F, i8);
            int i15 = obj11 != 0.5F ? (!Float.isNaN(obj11) && !Float.isNaN(0.5F) ? Float.compare(obj11, 0.5F) : -1) : 0;
            FontRenderer.Face face3;
            if (i15 > 0) {
                face3 = UiDrawing.face16;
            } else {
                face3 = UiDrawing.face15;
            }

            String string = worldTypeEntry.describePreset().getString();
            float f33 = f19 - 30.0F;
            String str3 = UiDrawing.resolveLabel5(face3, string, 11.0F, f33);
            int i16 = obj11 != 0.5F ? (!Float.isNaN(obj11) && !Float.isNaN(0.5F) ? Float.compare(obj11, 0.5F) : -1) : 0;
            FontRenderer.Face face4;
            if (i16 > 0) {
                face4 = UiDrawing.face16;
            } else {
                face4 = UiDrawing.face15;
            }

            float obj14 = f23 + 9.0F;
            float f34 = obj9 + 83.0F;
            float f35 = 0.22F * obj11;
            int i17 = UiDrawing.white(0.75F + f35);
            UiDrawing.text((GuiGraphicsExtractor)obj4, face4, str3, obj14, f34, 11.0F, i17);
            int i18 = obj11 != 0.01F ? (!Float.isNaN(obj11) && !Float.isNaN(0.01F) ? Float.compare(obj11, 0.01F) : -1) : 0;
            if (i18 > 0) {
                Object obj15 = state124;
                float f36 = f23 + f19 - 7.0F - 14.0F;
                float f37 = obj9 + 76.0F;
                int i19 = MenuTheme.computeIndex11(UiDrawing.accent(), obj11);
                ((GuiShapeRenderer)obj15).render191((GuiGraphicsExtractor)obj4, f36, f37, 14.0F, 14.0F, 7.0F, i19);
                float f38 = f23 + f19 - 7.0F - 11.0F;
                float f39 = obj9 + 79.0F;
                int i20 = MenuTheme.computeIndex11(UiDrawing.computeIndex36(), obj11);
                UiDrawing.icon((GuiGraphicsExtractor)obj4, "check", f38, f39, 8.0F, i20);
            }

            Runnable obj16 = resolveRunnable68((CreateWorldScreen)obj3, worldTypeEntry);
            execStep121(obj3, f23, obj9, f19, 99.0F, obj16);
        }

        float obj17 = obj9 + 117.0F;
        FontRenderer.Face face5 = UiDrawing.face16;
        float f40 = obj17 + 8.0F;
        int i21 = UiDrawing.white(0.9F);
        UiDrawing.text((GuiGraphicsExtractor)obj4, face5, "Ключ для генератора мира", f5, f40, 12.0F, i21);
        FontRenderer.Face face6 = UiDrawing.face15;
        float f41 = obj17 + 25.0F;
        int i22 = UiDrawing.white(0.4F);
        UiDrawing.text((GuiGraphicsExtractor)obj4, face6, "Оставь пустым — будет случайный", f5, f41, 10.5F, i22);
        float f42 = obj17 + 39.0F;
        boolean focused = ((CreateWorldScreen)obj3).inlineTextField20.focused;
        float f43;
        if (focused) {
            f43 = 1.0F;
        } else {
            f43 = 0.0F;
        }

        float obj18 = runStep381(obj3, "seedFocus", f43, f6, 14.0F);
        InlineTextField inlineTextField = ((CreateWorldScreen)obj3).inlineTextField20;
        float f44 = f3 - 50.0F;
        execStep791(obj3, obj4, inlineTextField, "seed", f5, f42, f44, obj18, f6);
        float f45 = f5 + f3 - 42.0F;
        float f46 = calcScalar74(obj3, "dice", f45, f42, 42.0F, 42.0F, f6);
        Object obj19 = state124;
        float f47 = f5 + f3 - 42.0F;
        float f48 = 0.05F * f46;
        int i23 = UiDrawing.white(0.06F + f48);
        ((GuiShapeRenderer)obj19).render191((GuiGraphicsExtractor)obj4, f47, f42, 42.0F, 42.0F, 9.0F, i23);
        Object obj20 = state124;
        float f49 = f5 + f3 - 42.0F;
        int i24 = UiDrawing.white(0.08F);
        ((GuiShapeRenderer)obj20).outline((GuiGraphicsExtractor)obj4, f49, f42, 42.0F, 42.0F, 9.0F, i24, 1.0F);
        ((GuiGraphicsExtractor)obj4).pose().pushMatrix();
        Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj4).pose();
        float f50 = f5 + f3 - 21.0F;
        float f51 = f42 + 21.0F;
        matrix3x2fStack.translate(f50, f51);
        Matrix3x2fStack matrix3x2fStack2 = ((GuiGraphicsExtractor)obj4).pose();
        float f52 = (float)Math.toRadians(runStep381(obj3, "diceTurn", 0.0F, f6, 10.0F));
        matrix3x2fStack2.rotate(f52);
        float f53 = -8.0F;
        float f54 = -8.0F;
        int i25 = UiDrawing.white(0.7F);
        int i26 = UiDrawing.accent();
        int i27 = UiDrawing.mix(i25, i26, f46);
        UiDrawing.icon((GuiGraphicsExtractor)obj4, "dice", f53, f54, 16.0F, i27);
        ((GuiGraphicsExtractor)obj4).pose().popMatrix();
        float f55 = f5 + f3 - 42.0F;
        Runnable task = resolveRunnable94((CreateWorldScreen)obj3);
        execStep121(obj3, f55, f42, 42.0F, 42.0F, task);
        float f56 = f42 + 60.0F;
        Object obj21 = state124;
        int i28 = UiDrawing.white(0.06F);
        ((GuiShapeRenderer)obj21).render191((GuiGraphicsExtractor)obj4, f5, f56, f3, 1.0F, 0.0F, i28);
        float f57 = f56 + 19.0F;
        boolean generateStructures = ((CreateWorldScreen)obj3).worldCreationUiState1.isGenerateStructures();
        boolean debug = ((CreateWorldScreen)obj3).worldCreationUiState1.isDebug();
        boolean flag2 = !debug;
        Runnable task2 = resolveRunnable65((CreateWorldScreen)obj3);
        execStep289(
            obj3,
            obj4,
            "structures",
            f5,
            f57,
            f3,
            "layout",
            "Генерация строений",
            "Деревни, крепости, храмы и т.д.",
            generateStructures,
            flag2,
            task2,
            f6
        );
        float f58 = f57 + 48.0F;
        boolean bonusChest = ((CreateWorldScreen)obj3).worldCreationUiState1.isBonusChest();
        boolean debug2 = ((CreateWorldScreen)obj3).worldCreationUiState1.isDebug();
        boolean flag3 = !debug2;
        Runnable task3 = resolveRunnable122((CreateWorldScreen)obj3);
        execStep289(
            obj3, obj4, "bonus", f5, f58, f3, "box", "Бонусный сундук", "Сундук с ресурсами рядом с точкой спавна", bonusChest, flag3, task3, f6
        );
    }

    public static void execStep43(Object obj, Object obj2, float f, float f2, float f3, float f4) {
        Object obj3 = obj;
        Object obj4 = obj2;
        float f5 = f;
        float f6 = f2;
        float f7 = f3;
        float f8 = f4;
        String[][] strings = new String[3][];
        String[] strings2 = new String[]{"list", "Игровые правила", "Смена дня, выпадение предметов, огонь и т.д.", "selectWorld.gameRules"};
        ((Object[])strings)[0] = strings2;
        String[] strings3 = new String[]{"flask", "Экспериментальные функции", "Будущие механики и наборы данных", "selectWorld.experiments"};
        ((Object[])strings)[1] = strings3;
        String[] strings4 = new String[]{"pack", "Наборы данных", "Подключить датапаки к новому миру", "selectWorld.dataPacks"};
        ((Object[])strings)[2] = strings4;
        int length = Array.getLength(strings);

        for (int i = 0; i < length; i++) {
            Object obj5 = ((Object[])strings)[i];
            Object obj6 = ((Object[])obj5)[3];
            String str = ("more." + obj6);
            float f9 = calcScalar74(obj3, str, f5, f6, f7, 50.0F, f8);
            Object obj7 = state124;
            float f10 = 0.03F * f9;
            int i2 = UiDrawing.white(0.03F + f10);
            ((GuiShapeRenderer)obj7).render191((GuiGraphicsExtractor)obj4, f5, f6, f7, 50.0F, 10.0F, i2);
            Object obj8 = state124;
            int i3 = UiDrawing.white(0.07F);
            int i4 = MenuTheme.computeIndex11(UiDrawing.accent(), 0.45F);
            int i5 = UiDrawing.mix(i3, i4, f9);
            ((GuiShapeRenderer)obj8).outline((GuiGraphicsExtractor)obj4, f5, f6, f7, 50.0F, 10.0F, i5, 1.0F);
            Object obj9 = state124;
            float f11 = f5 + 12.0F;
            float f12 = f6 + 10.0F;
            int i6 = UiDrawing.white(0.06F);
            ((GuiShapeRenderer)obj9).render191((GuiGraphicsExtractor)obj4, f11, f12, 30.0F, 30.0F, 8.0F, i6);
            Object obj10 = ((Object[])obj5)[0];
            float f13 = f5 + 20.0F;
            float f14 = f6 + 18.0F;
            int i7 = UiDrawing.white(0.75F);
            int i8 = UiDrawing.accent();
            int i9 = UiDrawing.mix(i7, i8, f9);
            UiDrawing.icon((GuiGraphicsExtractor)obj4, (String)obj10, f13, f14, 14.0F, i9);
            FontRenderer.Face face = UiDrawing.face16;
            Object obj11 = ((Object[])obj5)[1];
            float f15 = f5 + 54.0F;
            float f16 = f9 * 2.0F;
            float f17 = f15 + f16;
            float f18 = f6 + 18.0F;
            int i10 = UiDrawing.white(0.9F);
            UiDrawing.text((GuiGraphicsExtractor)obj4, face, (String)obj11, f17, f18, 12.0F, i10);
            FontRenderer.Face face2 = UiDrawing.face15;
            Object obj12 = ((Object[])obj5)[2];
            float f19 = f5 + 54.0F;
            float f20 = f9 * 2.0F;
            float f21 = f19 + f20;
            float f22 = f6 + 34.0F;
            int i11 = UiDrawing.white(0.4F);
            UiDrawing.text((GuiGraphicsExtractor)obj4, face2, (String)obj12, f21, f22, 10.5F, i11);
            float f23 = f5 + f7 - 24.0F;
            float f24 = f9 * 3.0F;
            float f25 = f23 + f24;
            float f26 = f6 + 19.5F;
            float f27 = 0.4F * f9;
            int i12 = UiDrawing.white(0.4F + f27);
            UiDrawing.icon((GuiGraphicsExtractor)obj4, "chevr", f25, f26, 11.0F, i12);
            Runnable task = resolveRunnable22((CreateWorldScreen)obj3, (String[])obj5);
            execStep121(obj3, f5, f6, f7, 50.0F, task);
            f6 += 60.0F;
        }

    }

    public static void execStep121(Object obj, float f, float f2, float f3, float f4, Object obj2) {
        List obj3 = ((CreateWorldScreen)obj).entries43;
        CreateWorldScreen.Region region = new CreateWorldScreen.Region(f, f2, f3, f4, (Runnable)obj2);
        obj3.add(region);
    }

    public static void execStep335(Object obj, Object obj2, float f, float f2, float f3, float f4) {
        Object obj3 = obj;
        Object obj4 = obj2;
        float f5 = f;
        float f6 = f4;
        FontRenderer.Face face = UiDrawing.face16;
        float f7 = f2 + 8.0F;
        int i = UiDrawing.white(0.9F);
        UiDrawing.text((GuiGraphicsExtractor)obj2, face, "Название мира", f, f7, 12.0F, i);
        float f8 = f2 + 23.0F;
        boolean focused = ((CreateWorldScreen)obj).inlineTextField19.focused;
        float f9;
        if (focused) {
            f9 = 1.0F;
        } else {
            f9 = 0.0F;
        }

        float obj5 = runStep381(obj, "nameFocus", f9, f4, 14.0F);
        InlineTextField inlineTextField = ((CreateWorldScreen)obj).inlineTextField19;
        execStep791(obj, obj2, inlineTextField, "name", f, f8, f3, obj5, f4);
        String targetFolder = ((CreateWorldScreen)obj).worldCreationUiState1.getTargetFolder();
        float f10 = UiDrawing.width(UiDrawing.face14, targetFolder, 11.0F);
        float f11 = f + f3 - 12.0F - f10 - 18.0F;
        float f12 = f8 + 15.0F;
        int i2 = UiDrawing.white(0.35F);
        UiDrawing.icon((GuiGraphicsExtractor)obj2, "folder", f11, f12, 12.0F, i2);
        FontRenderer.Face face2 = UiDrawing.face14;
        float f13 = f + f3 - 12.0F - f10;
        float f14 = f8 + 21.0F;
        int i3 = UiDrawing.white(0.35F);
        UiDrawing.text((GuiGraphicsExtractor)obj2, face2, targetFolder, f13, f14, 11.0F, i3);
        float f15 = f8 + 60.0F;
        FontRenderer.Face face3 = UiDrawing.face16;
        float f16 = f15 + 8.0F;
        int i4 = UiDrawing.white(0.9F);
        UiDrawing.text((GuiGraphicsExtractor)obj2, face3, "Режим игры", f, f16, 12.0F, i4);
        float f17 = f15 + 24.0F;
        SelectedGameMode[] selectedGameModeArr = new SelectedGameMode[3];
        SelectedGameMode survival = SelectedGameMode.SURVIVAL;
        selectedGameModeArr[0] = survival;
        SelectedGameMode hardcore = SelectedGameMode.HARDCORE;
        selectedGameModeArr[1] = hardcore;
        SelectedGameMode creative = SelectedGameMode.CREATIVE;
        selectedGameModeArr[2] = creative;
        String[] strings = new String[]{"Выживание", "Хардкор", "Творческий"};
        String[] strings2 = new String[]{"Добывай ресурсы, строй и выживай", "Одна жизнь, максимальная сложность", "Бесконечные блоки и полёт"};
        String[] strings3 = new String[]{"sword", "target", "cube"};
        int[] ints = new int[3];
        int i5 = UiDrawing.accent();
        ints[0] = i5;
        ints[1] = -39296;
        ints[2] = -5197640;
        float f18 = (f3 - 20.0F) / 3.0F;

        for (int i6 = 0; i6 < 3; i6++) {
            Object obj6 = selectedGameModeArr[i6];
            float f19 = i6;
            float f20 = f18 + 10.0F;
            float f21 = f19 * f20;
            float f22 = f5 + f21;
            String str = ("mode" + i6);
            SelectedGameMode gameMode = ((CreateWorldScreen)obj3).worldCreationUiState1.getGameMode();
            float f23;
            if (gameMode == obj6) {
                f23 = 1.0F;
            } else {
                f23 = 0.0F;
            }

            float obj7 = runStep381(obj3, str, f23, f6, 14.0F);
            String str2 = ("mode" + i6);
            float f24 = calcScalar74(obj3, str2, f22, f17, f18, 101.0F, f6);
            Object obj8 = state124;
            float f25 = 0.03F * f24;
            int i7 = UiDrawing.white(0.03F + f25);
            int i8 = MenuTheme.computeIndex11(UiDrawing.accent(), 0.08F);
            int i9 = UiDrawing.mix(i7, i8, obj7);
            ((GuiShapeRenderer)obj8).render191((GuiGraphicsExtractor)obj4, f22, f17, f18, 101.0F, 10.0F, i9);
            Object obj9 = state124;
            float f26 = 0.06F * f24;
            int i10 = UiDrawing.white(0.07F + f26);
            int i11 = MenuTheme.computeIndex11(UiDrawing.accent(), 0.6F);
            int i12 = UiDrawing.mix(i10, i11, obj7);
            float f27 = 0.5F * obj7;
            float f28 = 1.0F + f27;
            ((GuiShapeRenderer)obj9).outline((GuiGraphicsExtractor)obj4, f22, f17, f18, 101.0F, 10.0F, i12, f28);
            Object obj10 = state124;
            float f29 = f22 + 12.0F;
            float f30 = f17 + 12.0F;
            int i13 = MenuTheme.computeIndex11(ints[i6], 0.15F);
            ((GuiShapeRenderer)obj10).render191((GuiGraphicsExtractor)obj4, f29, f30, 30.0F, 30.0F, 8.0F, i13);
            Object obj11 = strings3[i6];
            float f31 = f22 + 19.5F;
            float f32 = f17 + 19.5F - f24;
            int i14 = ints[i6];
            UiDrawing.icon((GuiGraphicsExtractor)obj4, (String)obj11, f31, f32, 15.0F, i14);
            float f33 = f22 + f18 - 12.0F - 18.0F;
            int i15 = obj7 != 0.01F ? (!Float.isNaN(obj7) && !Float.isNaN(0.01F) ? Float.compare(obj7, 0.01F) : -1) : 0;
            if (i15 > 0) {
                Object obj12 = state124;
                float f34 = f33 - 4.0F;
                float f35 = f17 + 18.0F - 4.0F;
                int i16 = UiDrawing.accent();
                float f36 = 0.5F * obj7;
                int i17 = MenuTheme.computeIndex11(i16, f36);
                ((GuiShapeRenderer)obj12).render186((GuiGraphicsExtractor)obj4, f34, f35, 26.0F, 26.0F, 9.0F, i17, 3);
                Object obj13 = state124;
                float f37 = f17 + 18.0F;
                int i18 = MenuTheme.computeIndex11(UiDrawing.accent(), obj7);
                ((GuiShapeRenderer)obj13).render191((GuiGraphicsExtractor)obj4, f33, f37, 18.0F, 18.0F, 9.0F, i18);
                float f38 = f33 + 4.0F;
                float f39 = f17 + 22.0F;
                int i19 = MenuTheme.computeIndex11(UiDrawing.computeIndex36(), obj7);
                UiDrawing.icon((GuiGraphicsExtractor)obj4, "check", f38, f39, 10.0F, i19);
            }

            int obj14 = obj7 != 0.99F ? (!Float.isNaN(obj7) && !Float.isNaN(0.99F) ? Float.compare(obj7, 0.99F) : 1) : 0;
            if (obj14 < 0) {
                Object obj15 = state124;
                float f40 = f33 + 1.0F;
                float f41 = f17 + 19.0F;
                float f42 = 1.0F - obj7;
                int i20 = UiDrawing.white(0.2F * f42);
                ((GuiShapeRenderer)obj15).outline((GuiGraphicsExtractor)obj4, f40, f41, 16.0F, 16.0F, 8.0F, i20, 1.5F);
            }

            FontRenderer.Face obj16 = UiDrawing.face16;
            Object obj17 = strings[i6];
            float f43 = f22 + 12.0F;
            float f44 = f17 + 58.5F;
            float f45 = 0.12F * obj7;
            int i21 = UiDrawing.white(0.85F + f45);
            UiDrawing.text((GuiGraphicsExtractor)obj4, obj16, (String)obj17, f43, f44, 13.0F, i21);
            FontRenderer.Face face4 = UiDrawing.face15;
            FontRenderer.Face face5 = UiDrawing.face15;
            Object obj18 = strings2[i6];
            float f46 = f18 - 24.0F;
            String str3 = UiDrawing.resolveLabel5(face5, (String)obj18, 10.5F, f46);
            float f47 = f22 + 12.0F;
            float f48 = f17 + 81.0F;
            int i22 = UiDrawing.white(0.45F);
            UiDrawing.text((GuiGraphicsExtractor)obj4, face4, str3, f47, f48, 10.5F, i22);
            Runnable task = resolveRunnable192((CreateWorldScreen)obj3, (SelectedGameMode)obj6);
            execStep121(obj3, f22, f17, f18, 101.0F, task);
        }

        float obj19 = f17 + 119.0F;
        FontRenderer.Face face6 = UiDrawing.face16;
        float f49 = obj19 + 9.0F;
        int i23 = UiDrawing.white(0.9F);
        UiDrawing.text((GuiGraphicsExtractor)obj4, face6, "Сложность", f5, f49, 12.0F, i23);
        FontRenderer.Face face7 = UiDrawing.face15;
        float f50 = obj19 + 26.0F;
        int i24 = UiDrawing.white(0.4F);
        UiDrawing.text((GuiGraphicsExtractor)obj4, face7, "Влияет на урон мобов и голод", f5, f50, 10.5F, i24);
        Difficulty[] difficultyArr = new Difficulty[4];
        Difficulty peaceful = Difficulty.PEACEFUL;
        difficultyArr[0] = peaceful;
        Difficulty easy = Difficulty.EASY;
        difficultyArr[1] = easy;
        Difficulty normal = Difficulty.NORMAL;
        difficultyArr[2] = normal;
        Difficulty hard = Difficulty.HARD;
        difficultyArr[3] = hard;
        String[] strings4 = new String[]{"Мирная", "Лёгкая", "Нормальная", "Сложная"};
        float f51 = 12.0F;
        float[] floats = new float[4];

        for (int i25 = 0; i25 < 4; i25++) {
            FontRenderer.Face obj20 = UiDrawing.face16;
            Object obj21 = strings4[i25];
            float f52 = UiDrawing.width(obj20, (String)obj21, 11.5F);
            float f53 = 24.0F + f52;
            floats[i25] = f53;
            f51 += f53;
        }

        float obj22 = f5 + f3 - f51;
        float f54 = obj19;
        boolean hardcore2 = ((CreateWorldScreen)obj3).worldCreationUiState1.isHardcore();
        Object obj23 = state124;
        int i26 = UiDrawing.white(0.05F);
        ((GuiShapeRenderer)obj23).render191((GuiGraphicsExtractor)obj4, obj22, obj19, f51, 34.0F, 8.0F, i26);
        int i27 = ((CreateWorldScreen)obj3).worldCreationUiState1.getDifficulty().ordinal();
        float f55 = obj22 + 3.0F;
        float[] floats2 = new float[4];

        for (int i28 = 0; i28 < 4; i28++) {
            floats2[i28] = f55;
            float f56 = floats[i28] + 2.0F;
            f55 += f56;
        }

        float obj24 = floats2[i27];
        float f57 = runStep381(obj3, "diffX", obj24, f6, 16.0F);
        float f58 = floats[i27];
        float f59 = runStep381(obj3, "diffW", f58, f6, 16.0F);
        Object obj25 = state124;
        float f60 = obj19 + 3.0F;
        int i29;
        if (hardcore2) {
            i29 = -39296;
        } else {
            i29 = UiDrawing.accent();
        }

        int obj26 = MenuTheme.computeIndex11(i29, 0.16F);
        ((GuiShapeRenderer)obj25).render191((GuiGraphicsExtractor)obj4, f57, f60, f59, 28.0F, 6.0F, obj26);
        Object obj27 = state124;
        float f61 = obj19 + 3.0F;
        int i30;
        if (hardcore2) {
            i30 = -39296;
        } else {
            i30 = UiDrawing.accent();
        }

        int obj28 = MenuTheme.computeIndex11(i30, 0.4F);
        ((GuiShapeRenderer)obj27).outline((GuiGraphicsExtractor)obj4, f57, f61, f59, 28.0F, 6.0F, obj28, 1.0F);

        for (int i31 = 0; i31 < 4; i31++) {
            Object obj29 = difficultyArr[i31];
            String str4 = ("diff" + i31);
            float f62;
            if (i31 == i27) {
                f62 = 1.0F;
            } else {
                f62 = 0.0F;
            }

            float obj30 = runStep381(obj3, str4, f62, f6, 14.0F);
            float f63;
            if (hardcore2) {
                f63 = 0.25F;
            } else {
                f63 = 0.55F;
            }

            int obj31 = UiDrawing.white(f63);
            int i32;
            if (hardcore2) {
                i32 = -39296;
            } else {
                i32 = UiDrawing.accent();
            }

            int obj32 = UiDrawing.mix(obj31, i32, obj30);
            int i33 = obj30 != 0.5F ? (!Float.isNaN(obj30) && !Float.isNaN(0.5F) ? Float.compare(obj30, 0.5F) : -1) : 0;
            FontRenderer.Face face8;
            if (i33 > 0) {
                face8 = UiDrawing.face16;
            } else {
                face8 = UiDrawing.face15;
            }

            Object obj33 = strings4[i31];
            float f64 = floats2[i31] + 12.0F;
            float f65 = f54 + 17.0F;
            UiDrawing.text((GuiGraphicsExtractor)obj4, face8, (String)obj33, f64, f65, 11.5F, obj32);
            if (!hardcore2) {
                float obj34 = floats2[i31];
                float f66 = f54 + 3.0F;
                float f67 = floats[i31];
                Runnable task2 = resolveRunnable225((CreateWorldScreen)obj3, (Difficulty)obj29);
                execStep121(obj3, obj34, f66, f67, 28.0F, task2);
            }
        }

        float obj35 = obj19 + 52.0F;
        Object obj36 = state124;
        int i34 = UiDrawing.white(0.06F);
        ((GuiShapeRenderer)obj36).render191((GuiGraphicsExtractor)obj4, f5, obj35, f3, 1.0F, 0.0F, i34);
        float f68 = obj35 + 19.0F;
        boolean allowCommands = ((CreateWorldScreen)obj3).worldCreationUiState1.isAllowCommands();
        boolean hardcore3 = ((CreateWorldScreen)obj3).worldCreationUiState1.isHardcore();
        boolean flag = !hardcore3;
        Runnable task3 = resolveRunnable82((CreateWorldScreen)obj3);
        execStep289(
            obj3, obj4, "cmd", f5, f68, f3, "code", "Использование команд", "/gamemode, /tp, /time и другие", allowCommands, flag, task3, f6
        );
        float f69 = f68 + 48.0F;
        boolean bonusChest = ((CreateWorldScreen)obj3).worldCreationUiState1.isBonusChest();
        boolean debug = ((CreateWorldScreen)obj3).worldCreationUiState1.isDebug();
        boolean flag2 = !debug;
        Runnable task4 = resolveRunnable181((CreateWorldScreen)obj3);
        execStep289(
            obj3,
            obj4,
            "bonusGame",
            f5,
            f69,
            f3,
            "box",
            "Бонусный сундук",
            "Сундук с припасами рядом с точкой появления",
            bonusChest,
            flag2,
            task4,
            f6
        );
    }

    public static void execStep449(Object obj, Object obj2, float f, float f2, float f3, float f4, float f5, int i) {
        Object obj3 = obj2;
        float f6 = f;
        float f7 = f2;
        float f8 = f3;
        float f9 = f4;
        int i2 = i;
        int[][] ints = new int[5][];
        int[] ints2 = new int[]{-1530952, -8758129, -9528502};
        ((Object[])ints)[0] = ints2;
        int[] ints3 = new int[]{-6501904, -6501904, -10581446};
        ((Object[])ints)[1] = ints3;
        int[] ints4 = new int[]{-8408103, -13673158, -12617158};
        ((Object[])ints)[2] = ints4;
        int[] ints5 = new int[]{-4201481, -7358248, -1050886};
        ((Object[])ints)[3] = ints5;
        int[] ints6 = new int[]{-6630488, -10773922, -12682690};
        ((Object[])ints)[4] = ints6;
        int i3 = Array.getLength(ints) - 1;
        int i4 = Math.min(i, i3);
        Object obj4 = ((Object[])ints)[i4];
        Object obj5 = state124;
        int i5 = ((int[])obj4)[0];
        ((GuiShapeRenderer)obj5).render191((GuiGraphicsExtractor)obj2, f, f2, f3, f4, f5, i5);
        Object obj6 = state124;
        int i6 = ((int[])obj4)[1];
        ((GuiShapeRenderer)obj6).render186((GuiGraphicsExtractor)obj2, f, f2, f3, f4, f5, i6, 1);
        if (i == 1) {
            Object obj7 = state124;
            float f10 = f4 * 0.53F;
            float f11 = f2 + f10;
            float f12 = f4 * 0.47F;
            ((GuiShapeRenderer)obj7).render191((GuiGraphicsExtractor)obj2, f, f11, f3, f12, 0.0F, -10581446);
            Object obj8 = state124;
            float f13 = f4 * 0.53F;
            float f14 = f2 + f13;
            ((GuiShapeRenderer)obj8).render191((GuiGraphicsExtractor)obj2, f, f14, f3, 4.0F, 0.0F, -8540086);
        } else {
            for (int i7 = 0; i7 < 6; i7++) {
                float obj9 = i7 * f8 / 5.5F;
                float f15 = f6 + obj9;
                float f17;
                if (i2 == 3) {
                    float obj10 = i7 * 37 % 7;
                    float f16 = 0.3F * obj10 / 7.0F;
                    f17 = 0.55F + f16;
                } else {
                    float obj11 = i7 * 53 % 5;
                    float f18 = 0.15F * obj11 / 5.0F;
                    f17 = 0.3F + f18;
                }

                float obj12 = f9 * f17;
                Object obj13 = state124;
                float f19 = f8 * 0.12F;
                float f20 = f15 - f19;
                float f21 = Math.max(f6, f20);
                float f22 = f7 + f9 - obj12;
                float f23 = f8 * 0.3F;
                float f24 = f6 + f8 - f15;
                float f25 = f8 * 0.12F;
                float f26 = f24 + f25;
                float f27 = Math.min(f23, f26);
                float f28 = f8 * 0.08F;
                int i8 = ((int[])obj4)[2];
                ((GuiShapeRenderer)obj13).render191((GuiGraphicsExtractor)obj3, f21, f22, f27, obj12, f28, i8);
            }
        }

    }

    public static float calcScalar74(Object obj, Object obj2, float f, float f2, float f3, float f4, float f5) {
        String obj3 = ("h." + obj2);
        float f6 = ((CreateWorldScreen)obj).ratio470;
        int i = f6 != f ? (!Float.isNaN(f6) && !Float.isNaN(f) ? Float.compare(f6, f) : -1) : 0;
        if (i >= 0) {
            float obj4 = ((CreateWorldScreen)obj).ratio470;
            float f7 = f + f3;
            int i2 = obj4 != f7 ? (!Float.isNaN(obj4) && !Float.isNaN(f7) ? Float.compare(obj4, f7) : 1) : 0;
            if (i2 < 0) {
                float obj5 = ((CreateWorldScreen)obj).ratio471;
                int i3 = obj5 != f2 ? (!Float.isNaN(obj5) && !Float.isNaN(f2) ? Float.compare(obj5, f2) : -1) : 0;
                if (i3 >= 0) {
                    float obj6 = ((CreateWorldScreen)obj).ratio471;
                    float f8 = f2 + f4;
                    int i4 = obj6 != f8 ? (!Float.isNaN(obj6) && !Float.isNaN(f8) ? Float.compare(obj6, f8) : 1) : 0;
                    if (i4 < 0) {
                        float obj7 = 1.0F;
                        return runStep381(obj, obj3, obj7, f5, 16.0F);
                    }
                }
            }
        }

        float obj7 = 0.0F;
        return runStep381(obj, obj3, obj7, f5, 16.0F);
    }

    public static float runStep381(Object obj, Object obj2, float f, float f2, float f3) {
        Map obj3 = ((CreateWorldScreen)obj).table40;
        Float f4 = f;
        Object orDefault = obj3.getOrDefault(obj2, f4);
        float f5 = MenuTheme.approach((Float)orDefault, f, f2, f3);
        Map map = ((CreateWorldScreen)obj).table40;
        Float f6 = f5;
        map.put(obj2, f6);
        return f5;
    }

    public static void execStep289(
        Object obj,
        Object obj2,
        Object obj3,
        float f,
        float f2,
        float f3,
        Object obj4,
        Object obj5,
        Object obj6,
        boolean flag,
        boolean flag2,
        Object obj7,
        float f4
    ) {
        boolean obj8 = flag;
        boolean flag3 = flag2;
        float f5;
        if (flag3) {
            f5 = calcScalar74(obj, obj3, f, f2, f3, 30.0F, f4);
        } else {
            f5 = 0.0F;
        }

        Object obj9 = state124;
        float f6 = 0.03F * f5;
        int i = UiDrawing.white(0.06F + f6);
        ((GuiShapeRenderer)obj9).render191((GuiGraphicsExtractor)obj2, f, f2, 30.0F, 30.0F, 8.0F, i);
        float f7 = f + 8.0F;
        float f8 = f2 + 8.0F;
        float f9;
        if (flag3) {
            f9 = 0.75F;
        } else {
            f9 = 0.35F;
        }

        int obj10 = UiDrawing.white(f9);
        UiDrawing.icon((GuiGraphicsExtractor)obj2, (String)obj4, f7, f8, 14.0F, obj10);
        FontRenderer.Face face = UiDrawing.face16;
        float f10 = f + 42.0F;
        float f11 = f2 + 7.0F;
        float f12;
        if (flag3) {
            f12 = 0.9F;
        } else {
            f12 = 0.45F;
        }

        int obj11 = UiDrawing.white(f12);
        UiDrawing.text((GuiGraphicsExtractor)obj2, face, (String)obj5, f10, f11, 12.0F, obj11);
        FontRenderer.Face face2 = UiDrawing.face15;
        float f13 = f + 42.0F;
        float f14 = f2 + 23.0F;
        int i2 = UiDrawing.white(0.4F);
        UiDrawing.text((GuiGraphicsExtractor)obj2, face2, (String)obj6, f13, f14, 10.5F, i2);
        float f15 = f + f3 - 34.0F;
        float f16 = f2 + 6.0F;
        String str = ("t." + obj3);
        float f17;
        if (obj8) {
            f17 = 1.0F;
        } else {
            f17 = 0.0F;
        }

        float obj12 = runStep381(obj, str, f17, f4, 14.0F);
        UiDrawing.toggle((GuiGraphicsExtractor)obj2, f15, f16, 34.0F, 18.0F, obj12, f5);
        if (flag3) {
            execStep121(obj, f, f2, f3, 30.0F, obj7);
        }
    }

    public static void execStep791(Object obj, Object obj2, Object obj3, Object obj4, float f, float f2, float f3, float f4, float f5) {
        String obj5 = (obj4 + ".in");
        float f6 = calcScalar74(obj, obj5, f, f2, f3, 42.0F, f5);
        int i = f4 != 0.01F ? (!Float.isNaN(f4) && !Float.isNaN(0.01F) ? Float.compare(f4, 0.01F) : -1) : 0;
        if (i > 0) {
            Object obj6 = state124;
            float f7 = f - 5.0F;
            float f8 = f2 - 5.0F;
            float f9 = f3 + 10.0F;
            int i2 = UiDrawing.accent();
            float f10 = 0.15F * f4;
            int i3 = MenuTheme.computeIndex11(i2, f10);
            ((GuiShapeRenderer)obj6).render186((GuiGraphicsExtractor)obj2, f7, f8, f9, 52.0F, 13.0F, i3, 3);
        }

        Object obj7 = state124;
        float f11 = 0.02F * f6;
        int i4 = UiDrawing.white(0.04F + f11);
        ((GuiShapeRenderer)obj7).render191((GuiGraphicsExtractor)obj2, f, f2, f3, 42.0F, 9.0F, i4);
        Object obj8 = state124;
        float f12 = 0.06F * f6;
        int i5 = UiDrawing.white(0.08F + f12);
        int i6 = MenuTheme.computeIndex11(UiDrawing.accent(), 0.6F);
        int i7 = UiDrawing.mix(i5, i6, f4);
        float f13 = 0.5F * f4;
        float f14 = 1.0F + f13;
        ((GuiShapeRenderer)obj8).outline((GuiGraphicsExtractor)obj2, f, f2, f3, 42.0F, 9.0F, i7, f14);
        float f15 = f + 12.0F;
        float f16 = f2 + 21.0F;
        float f17 = f3 - 24.0F;
        InlineTextField inlineTextField = ((CreateWorldScreen)obj).inlineTextField19;
        short s;
        if (obj3 == inlineTextField) {
            s = 140;
        } else {
            s = 0;
        }

        float obj9 = s;
        float f18 = f17 - obj9;
        int i8 = UiDrawing.white(0.95F);
        int i9 = UiDrawing.white(0.3F);
        long l = System.nanoTime();
        ((InlineTextField)obj3).draw((GuiGraphicsExtractor)obj2, f15, f16, f18, 13.5F, i8, i9, f5, l);
        Runnable task = resolveRunnable187((CreateWorldScreen)obj, (InlineTextField)obj3);
        execStep121(obj, f, f2, f3, 42.0F, task);
    }

    public static Runnable makeReturn208(CreateWorldScreen createWorldScreen) {
        return () -> { CreateWorldScreen.writeValue328(createWorldScreen); };
    }

    public static Runnable makeReturn209(CreateWorldScreen createWorldScreen) {
        return () -> { CreateWorldScreen.writeValue329(createWorldScreen); };
    }

    public static Runnable makeReturn210(CreateWorldScreen createWorldScreen) {
        return () -> { createWorldScreen.onClose(); };
    }

    public static Runnable makeReturn211(CreateWorldScreen createWorldScreen, int i) {
        return () -> { CreateWorldScreen.writeValue330(createWorldScreen, i); };
    }

    public static Runnable makeReturn212(CreateWorldScreen createWorldScreen, SelectedGameMode selectedGameMode) {
        return () -> { CreateWorldScreen.writeValue331(createWorldScreen, selectedGameMode); };
    }

    public static Runnable makeReturn213(CreateWorldScreen createWorldScreen, Difficulty difficulty) {
        return () -> { CreateWorldScreen.writeValue332(createWorldScreen, difficulty); };
    }

    public static Runnable makeReturn214(CreateWorldScreen createWorldScreen) {
        return () -> { CreateWorldScreen.writeValue333(createWorldScreen); };
    }

    public static Runnable makeReturn215(CreateWorldScreen createWorldScreen) {
        return () -> { CreateWorldScreen.writeValue334(createWorldScreen); };
    }

    public static Runnable makeReturn216(CreateWorldScreen createWorldScreen, PresetEditor presetEditor) {
        return () -> { CreateWorldScreen.writeValue335(createWorldScreen, presetEditor); };
    }

    public static Runnable makeReturn217(CreateWorldScreen createWorldScreen, WorldTypeEntry worldTypeEntry) {
        return () -> { CreateWorldScreen.writeValue336(createWorldScreen, worldTypeEntry); };
    }

    public static Runnable makeReturn218(CreateWorldScreen createWorldScreen) {
        return () -> { CreateWorldScreen.writeValue337(createWorldScreen); };
    }

    public static Runnable makeReturn219(CreateWorldScreen createWorldScreen) {
        return () -> { CreateWorldScreen.writeValue338(createWorldScreen); };
    }

    public static Runnable makeReturn220(CreateWorldScreen createWorldScreen) {
        return () -> { CreateWorldScreen.writeValue339(createWorldScreen); };
    }

    public static Runnable makeReturn221(CreateWorldScreen createWorldScreen, String[] strings) {
        return () -> { CreateWorldScreen.writeValue340(createWorldScreen, strings); };
    }

    public static Runnable makeReturn222(CreateWorldScreen createWorldScreen, InlineTextField inlineTextField) {
        return () -> { CreateWorldScreen.writeValue341(createWorldScreen, inlineTextField); };
    }

    public static Runnable makeReturn223(CreateWorldScreen createWorldScreen) {
        return () -> { CreateWorldScreen.readINSTANCE9(createWorldScreen); };
    }

    public static Runnable makeReturn224(CreateWorldScreen createWorldScreen) {
        return () -> { createWorldScreen.onClose(); };
    }

    public static void writeValue328(CreateWorldScreen createWorldScreen) {
        createWorldScreen.lmb_new_0();
    }

    public static void writeValue329(CreateWorldScreen createWorldScreen) {
        createWorldScreen.lmb_new_1();
    }

    public static void writeValue330(CreateWorldScreen createWorldScreen, int i) {
        createWorldScreen.lmb_header_0(i);
    }

    public static void writeValue331(CreateWorldScreen createWorldScreen, SelectedGameMode selectedGameMode) {
        createWorldScreen.lmb_gameTab_0(selectedGameMode);
    }

    public static void writeValue332(CreateWorldScreen createWorldScreen, Difficulty difficulty) {
        createWorldScreen.lmb_gameTab_1(difficulty);
    }

    public static void writeValue333(CreateWorldScreen createWorldScreen) {
        createWorldScreen.lmb_gameTab_2();
    }

    public static void writeValue334(CreateWorldScreen createWorldScreen) {
        createWorldScreen.lmb_gameTab_3();
    }

    public static void writeValue335(CreateWorldScreen createWorldScreen, PresetEditor presetEditor) {
        createWorldScreen.lmb_worldTab_0(presetEditor);
    }

    public static void writeValue336(CreateWorldScreen createWorldScreen, WorldTypeEntry worldTypeEntry) {
        createWorldScreen.lmb_worldTab_1(worldTypeEntry);
    }

    public static void writeValue337(CreateWorldScreen createWorldScreen) {
        createWorldScreen.lmb_worldTab_2();
    }

    public static void writeValue338(CreateWorldScreen createWorldScreen) {
        createWorldScreen.lmb_worldTab_3();
    }

    public static void writeValue339(CreateWorldScreen createWorldScreen) {
        createWorldScreen.lmb_worldTab_4();
    }

    public static void writeValue340(CreateWorldScreen createWorldScreen, String[] strings) {
        createWorldScreen.lmb_moreTab_0(strings);
    }

    public static void writeValue341(CreateWorldScreen createWorldScreen, InlineTextField inlineTextField) {
        createWorldScreen.lmb_input_0(inlineTextField);
    }

    public static void readINSTANCE9(CreateWorldScreen createWorldScreen) {
        createWorldScreen.create();
    }

    static {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        state124 = instance;
        String[] strings = new String[]{"Игра", "Мир", "Прочее"};
        labelArray32 = strings;
        String[] strings2 = new String[]{"sword", "cube", "settings"};
        labelArray33 = strings2;
    }

    public record Region(float x, float y, float w, float h, Runnable action) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText94((CreateWorldScreen.Region)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum204((CreateWorldScreen.Region)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public float x() {
            return runStep19(this);
        }

        public float y() {
            return runStep286(this);
        }

        public float w() {
            return runStep132(this);
        }

        public float h() {
            return runStep70(this);
        }

        public Runnable action() {
            return (Runnable)actionImpl(this);
        }

        private static String buildText94(CreateWorldScreen.Region region) {
            return RecordSupport.toString(region, CreateWorldScreen.Region.class, "x;y;w;h;action", "1:x\n1:y\n1:w\n1:h\n1:action");
        }

        private static int calcNum204(CreateWorldScreen.Region region) {
            return RecordSupport.hashCode(region, CreateWorldScreen.Region.class, "x;y;w;h;action", "1:x\n1:y\n1:w\n1:h\n1:action");
        }

        private static boolean evalCheck535(CreateWorldScreen.Region region, Object obj) {
            return RecordSupport.equals(region, obj, CreateWorldScreen.Region.class, "x;y;w;h;action", "1:x\n1:y\n1:w\n1:h\n1:action");
        }

        public static Object actionImpl(Object instance) {
            return ((CreateWorldScreen.Region)instance).action;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck535((CreateWorldScreen.Region)instance, obj);
        }

        public static float runStep70(Object obj) {
            return ((CreateWorldScreen.Region)obj).h;
        }

        public static float runStep132(Object obj) {
            return ((CreateWorldScreen.Region)obj).w;
        }

        public static float runStep19(Object obj) {
            return ((CreateWorldScreen.Region)obj).x;
        }

        public static float runStep286(Object obj) {
            return ((CreateWorldScreen.Region)obj).y;
        }
    }
}
