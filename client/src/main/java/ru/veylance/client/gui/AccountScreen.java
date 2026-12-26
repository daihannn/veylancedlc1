package ru.veylance.client.gui;
import ru.veylance.client.account.AccountManager;
import ru.veylance.client.account.AccountSignInStageSwitch;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.util.ClientSupport;
import ru.veylance.client.util.ClientSupport20;
import ru.veylance.client.account.MicrosoftAuthentication;
import ru.veylance.client.account.MicrosoftSignInSession;
import ru.veylance.client.util.ThemeManager;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.lang.reflect.Array;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;
import java.util.stream.IntStream;
import net.minecraft.SharedConstants;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.joml.Matrix3x2fStack;
import ru.veylance.client.account.AccountManager.Account;
import ru.veylance.client.gui.FontRenderer.Face;
import ru.veylance.client.gui.GuiShapeRenderer.Style;
import ru.veylance.client.gui.MenuTheme.Layout;
import ru.veylance.client.account.MicrosoftSignInSession.Stage;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class AccountScreen extends Screen {
    private static final Object state26;
    private static final Object state27;
    private static final float ratio12 = 480.0F;
    private static final float ratio13 = 960.0F;
    private static final float ratio14 = 242.0F;
    private static final float ratio15 = 298.0F;
    private static final float ratio16 = 984.0F;
    private static final float ratio17 = 686.0F;
    private static final float ratio18 = 260.0F;
    private static final float ratio19 = 180.0F;
    private static final float ratio20 = 206.0F;
    private static final float ratio21 = 15.0F;
    private static final float ratio22 = 300.0F;
    private static final float ratio23 = 160.0F;
    private static final float ratio24 = 230.0F;
    private static final int count19 = 5;
    private static final float ratio25 = 12.5F;
    private static final int[] countArray;
    private static final String[] labelArray;
    private static final String[] labelArray2;
    private static final String[] labelArray3;
    private static final int count20 = -11870592;
    private static final Object state28;
    private final Screen screen1;
    private final AccountManager accountManager1 = AccountManager.INSTANCE;
    private final Map table5;
    private final Map table6;
    private List entries6;
    private List entries7;
    private String label13;
    private int count21;
    private int count22;
    private int count23;
    private int count24;
    private boolean enabled18;
    private Object state29;
    private Object state30;
    private long stamp5;
    private float ratio26;
    private float ratio27;
    private float ratio28;
    private float ratio29;
    private float ratio30;
    private float ratio31;
    private float ratio32;
    private String label21;
    private final List entries8;
    private boolean enabled19;
    private boolean enabled20;
    private boolean enabled21;
    private float ratio33;
    private float ratio34;
    private float ratio35;
    private float ratio36;
    private float ratio37;
    private float ratio38;
    private float ratio39;
    private float ratio40;
    private float ratio41;
    private float ratio42;
    private float ratio43;
    private float ratio44;
    private float ratio45;
    private final float[] ratioArray;
    private Object state31;
    private Object state32;
    private Object state33;
    private Object state34;
    private float ratio46;
    private final List entries9;
    private final List entries10;
    private final List entries11;
    private float ratio47;
    private float ratio48;
    private float ratio49;
    private float ratio50;
    private String label67;
    private String label76;
    private long stamp6;
    private boolean enabled22;
    private Object state35;
    private long stamp7;
    private float ratio51;
    private float ratio52;
    private int count25;
    private float ratio53;
    private boolean enabled23;
    private final String[] labelArray4;
    private final long[] stampArray;
    private final MenuTextField menuTextField1;
    private Object state36;
    private float ratio54;
    private Object state37;
    private boolean enabled24;
    private boolean enabled25;
    private static final Object state38;
    private static Object state39;
    private static final String[] labelArray5;
    private static final String[] labelArray6;
    private final List entries12;
    private String label92;
    private boolean[][] enabledArray;
    private float ratio55;
    private static final String[] labelArray7;
    private int accountRow;
    private Account pendingDelete;
    private boolean figmaConfirmClear;

    public AccountScreen(Screen screen) {
        super(Component.literal("Аккаунты"));
        this.table5 = new LinkedHashMap();
        this.table6 = new HashMap();
        this.entries6 = new ArrayList();
        this.entries7 = new ArrayList();
        this.label13 = "";
        this.label21 = "";
        this.entries8 = new ArrayList();
        this.ratioArray = new float[2];
        this.ratio46 = 1.0F;
        this.entries9 = new ArrayList();
        this.entries10 = new ArrayList();
        this.entries11 = new ArrayList();
        this.ratio47 = -1.0F;
        this.ratio48 = 1.0F;
        this.label67 = "";
        this.label76 = "Ничего не найдено";
        this.ratio51 = -1.0F;
        this.ratio52 = -1.0F;
        this.ratio53 = 12.0F;
        this.labelArray4 = new String[2];
        this.stampArray = new long[2];
        Runnable task = resolveRunnable26(this);
        this.menuTextField1 = new MenuTextField("Search...", 16, task);
        MenuTextField menuTextField = this.menuTextField1;
        menuTextField.enabled44 = true;
        MenuTextField menuTextField2 = this.menuTextField1;
        menuTextField2.enabled45 = true;
        MenuTextField menuTextField3 = this.menuTextField1;
        menuTextField3.label148 = (String)null;
        MenuTextField menuTextField4 = this.menuTextField1;
        menuTextField4.ratio182 = 12.0F;
        this.entries12 = new ArrayList();
        this.label92 = "";
        this.screen1 = screen;
        execStep(this);
    }

    public AccountScreen resolveAccountScreen() {
        Object obj = this;
        ((AccountScreen)obj).enabled24 = true;
        return (AccountScreen)(obj);
        }

    public AccountScreen microsoft() {
        return (AccountScreen)microsoftImpl(this);
    }

    public static void touch(Account account) {
        touchImpl(account);
    }

    public static long lastLogin(Account account) {
        return lastLoginImpl(account);
    }

    public static String ago(long l, boolean flag) {
        return (String)agoImpl(l, flag);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor var1_arg, int i, int i2, float f) {
        Object instance = this;
        Object obj = var1_arg;
        }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        extractRenderStateImpl(this, graphics, i, i2, f);
    }

    private void process17() {
        execStep(this);
    }

    public static void microsoftLogo(GuiGraphicsExtractor graphics, float f, float f2, float f3) {
        microsoftLogoImpl(graphics, f, f2, f3);
    }

    private void process18() {
        execStep646(this);
    }

    private void process16() {
        execStep600(this);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent var1_arg, boolean flag) {
        Object instance = this;
        Object obj = var1_arg;
        if (!((AccountScreen)instance).enabled22) {
            float obj2 = ((AccountScreen)instance).ratio41;
            int i = obj2 != 0.85F ? (!Float.isNaN(obj2) && !Float.isNaN(0.85F) ? Float.compare(obj2, 0.85F) : 1) : 0;
            if (i >= 0) {
                return runStep24(instance, obj, flag);
            }
        }

        return true;
        }

    @Override
    public boolean mouseDragged(MouseButtonEvent var1_arg, double d, double d2) {
        Object instance = this;
        Object obj = var1_arg;
        if (((AccountScreen)instance).state36 != null) {
            return true;
        }

        if (((AccountScreen)instance).menuTextField1.focused()) {
            MenuTextField obj2 = ((AccountScreen)instance).menuTextField1;
            double d3 = ((MouseButtonEvent)obj).x();
            float f = calcScalar66(instance, d3);
            if (obj2.drag(f)) {
                return true;
            }
        }

        if (!((AccountScreen)instance).enabled20) {
            return false;
        }

        if (!((AccountScreen)instance).enabled19) {
            return false;
        }

        double obj3 = ((MouseButtonEvent)obj).x();
        float f2 = calcScalar66(instance, obj3);
        int i = calcNum96(instance, f2);
        ((AccountScreen)instance).count21 = i;
        return true;
        }

    @Override
    public boolean mouseReleased(MouseButtonEvent var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (((AccountScreen)instance).menuTextField1.focused() && ((AccountScreen)instance).menuTextField1.release()) {
            return true;
        }

        boolean obj2 = ((AccountScreen)instance).enabled20;
        ((AccountScreen)instance).enabled20 = false;
        return obj2;
        }

    @Override
    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        Object instance = this;
        if (((AccountScreen)instance).state31 != null) {
            return false;
        }

        float obj = calcScalar66(instance, d);
        float f = calcScalar145(instance, d2);
        if (!MenuTheme.inside(obj, f, 470.0F, 298.0F, 980.0F, 686.0F)) {
            return false;
        }

        if (MenuTheme.inside(obj, f, 566, 371, 788, 330)) {
            this.accountRow -= (int)Math.signum(d4);
            return true;
        }
        double obj2 = ((AccountScreen)instance).ratio40;
        double d5 = d4 * 221.0 * 0.5;
        float f2 = (float)(obj2 - d5);
        ((AccountScreen)instance).ratio40 = f2;
        execStep200(instance);
        return true;
        }

    @Override
    public boolean charTyped(CharacterEvent var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (((AccountScreen)instance).state31 != null) {
            return true;
        } else if (((AccountScreen)instance).menuTextField1.focused() && ((AccountScreen)instance).menuTextField1.charTyped((CharacterEvent)obj)) {
            return true;
        } else if (((AccountScreen)instance).enabled19 && ((CharacterEvent)obj).isAllowedChatCharacter()) {
            String obj2 = ((CharacterEvent)obj).codepointAsString();
            execStep677(instance, obj2);
            return true;
        } else {
            return ((AccountScreen)instance).evalCheck429((CharacterEvent)obj);
        }
        }

    @Override
    public boolean keyPressed(KeyEvent var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (((AccountScreen)instance).state31 != null) {
            if (((KeyEvent)obj).key() == 41) {
                execStep600(instance);
            }

            return true;
        } else if (((KeyEvent)obj).key() == 10 && ((KeyEvent)obj).hasControlDown()) {
            execStep(instance);
            if (((AccountScreen)instance).enabled21) {
                Object obj2 = ((AccountScreen)instance).labelArray4[0];
                execStep179(instance, obj2);
            }

            return true;
        } else {
            if (((KeyEvent)obj).key() == 9 && ((KeyEvent)obj).hasControlDown()) {
                execStep716(instance, false);
                execStep349(instance, true);
                return true;
            }

            if (((AccountScreen)instance).menuTextField1.focused()) {
                if (((KeyEvent)obj).key() != 41 && ((KeyEvent)obj).key() != 40) {
                    MenuTextField obj3 = ((AccountScreen)instance).menuTextField1;
                    Minecraft minecraft = ((AccountScreen)instance).minecraft;
                    obj3.keyPressed((KeyEvent)obj, minecraft);
                    return true;
                } else {
                    execStep349(instance, false);
                    return true;
                }
            } else if (((KeyEvent)obj).key() == 41) {
                if (((AccountScreen)instance).enabled18) {
                    ((AccountScreen)instance).enabled18 = false;
                } else if (((AccountScreen)instance).enabled21) {
                    ((AccountScreen)instance).enabled21 = false;
                    execStep716(instance, false);
                } else {
                    onCloseImpl(instance);
                }

                return true;
            } else {
                if (((KeyEvent)obj).key() == 43) {
                    boolean obj4 = ((AccountScreen)instance).enabled21;
                    boolean flag = !obj4;
                    ((AccountScreen)instance).enabled21 = flag;
                    boolean flag2 = ((AccountScreen)instance).enabled21;
                    execStep716(instance, flag2);
                    int i = ((AccountScreen)instance).label13.length();
                    ((AccountScreen)instance).count22 = i;
                    ((AccountScreen)instance).count21 = i;
                    return true;
                }

                if (!((AccountScreen)instance).enabled19) {
                    return ((AccountScreen)instance).evalCheck431((KeyEvent)obj);
                }

                if (((KeyEvent)obj).isSelectAll()) {
                    ((AccountScreen)instance).count22 = 0;
                    int i2 = ((AccountScreen)instance).label13.length();
                    ((AccountScreen)instance).count21 = i2;
                    return true;
                }

                if (((KeyEvent)obj).isCopy() || ((KeyEvent)obj).isCut()) {
                    int obj5 = ((AccountScreen)instance).count21;
                    int i3 = ((AccountScreen)instance).count22;
                    if (obj5 != i3) {
                        KeyboardHandler keyboardHandler = ((AccountScreen)instance).minecraft.keyboardHandler;
                        String str = ((AccountScreen)instance).label13;
                        int i4 = ((AccountScreen)instance).count21;
                        int i5 = ((AccountScreen)instance).count22;
                        int i6 = Math.min(i4, i5);
                        int i7 = ((AccountScreen)instance).count21;
                        int i8 = ((AccountScreen)instance).count22;
                        int i9 = Math.max(i7, i8);
                        String str2 = str.substring(i6, i9);
                        keyboardHandler.setClipboard(str2);
                    }

                    if (((KeyEvent)obj).isCut()) {
                        execStep677(instance, "");
                    }

                    return true;
                } else {
                    if (((KeyEvent)obj).isPaste()) {
                        String clipboard = ((AccountScreen)instance).minecraft.keyboardHandler.getClipboard();
                        execStep677(instance, clipboard);
                        return true;
                    }

                    if (((KeyEvent)obj).key() == 40) {
                        execStep644(instance);
                        return true;
                    }

                    if (((KeyEvent)obj).key() == 42) {
                        int obj6 = ((AccountScreen)instance).count21;
                        int i10 = ((AccountScreen)instance).count22;
                        if (obj6 == i10 && ((AccountScreen)instance).count21 > 0) {
                            String obj7 = ((AccountScreen)instance).label13;
                            int i11 = ((AccountScreen)instance).count21;
                            int i12 = obj7.offsetByCodePoints(i11, -1);
                            ((AccountScreen)instance).count22 = i12;
                        }

                        execStep677(instance, "");
                        return true;
                    } else if (((KeyEvent)obj).key() == 76) {
                        int obj8 = ((AccountScreen)instance).count21;
                        int i13 = ((AccountScreen)instance).count22;
                        if (obj8 == i13) {
                            int obj9 = ((AccountScreen)instance).count21;
                            int i14 = ((AccountScreen)instance).label13.length();
                            if (obj9 < i14) {
                                String obj10 = ((AccountScreen)instance).label13;
                                int i15 = ((AccountScreen)instance).count21;
                                int i16 = obj10.offsetByCodePoints(i15, 1);
                                ((AccountScreen)instance).count22 = i16;
                            }
                        }

                        execStep677(instance, "");
                        return true;
                    } else {
                        if (((KeyEvent)obj).key() != 80 && ((KeyEvent)obj).key() != 79 && ((KeyEvent)obj).key() != 74 && ((KeyEvent)obj).key() != 77) {
                            return ((AccountScreen)instance).evalCheck431((KeyEvent)obj);
                        }

                        boolean shiftDown = ((KeyEvent)obj).hasShiftDown();
                        if (((KeyEvent)obj).key() == 74) {
                            ((AccountScreen)instance).count21 = 0;
                        } else if (((KeyEvent)obj).key() == 77) {
                            int obj11 = ((AccountScreen)instance).label13.length();
                            ((AccountScreen)instance).count21 = obj11;
                        } else {
                            label157: {
                                if (!shiftDown) {
                                    int obj12 = ((AccountScreen)instance).count21;
                                    int i17 = ((AccountScreen)instance).count22;
                                    if (obj12 != i17) {
                                        int obj13 = ((KeyEvent)obj).key();
                                        int i19;
                                        if (obj13 == 80) {
                                            int obj14 = ((AccountScreen)instance).count21;
                                            int i18 = ((AccountScreen)instance).count22;
                                            i19 = Math.min(obj14, i18);
                                        } else {
                                            int obj15 = ((AccountScreen)instance).count21;
                                            int i20 = ((AccountScreen)instance).count22;
                                            i19 = Math.max(obj15, i20);
                                        }

                                        ((AccountScreen)instance).count21 = i19;
                                        break label157;
                                    }
                                }

                                if (((KeyEvent)obj).key() == 80 && ((AccountScreen)instance).count21 > 0) {
                                    String obj16 = ((AccountScreen)instance).label13;
                                    int i21 = ((AccountScreen)instance).count21;
                                    int i22 = obj16.offsetByCodePoints(i21, -1);
                                    ((AccountScreen)instance).count21 = i22;
                                } else if (((KeyEvent)obj).key() == 79) {
                                    int obj17 = ((AccountScreen)instance).count21;
                                    int i23 = ((AccountScreen)instance).label13.length();
                                    if (obj17 < i23) {
                                        String obj18 = ((AccountScreen)instance).label13;
                                        int i24 = ((AccountScreen)instance).count21;
                                        int i25 = obj18.offsetByCodePoints(i24, 1);
                                        ((AccountScreen)instance).count21 = i25;
                                    }
                                }
                            }
                        }

                        if (!shiftDown) {
                            int obj19 = ((AccountScreen)instance).count21;
                            ((AccountScreen)instance).count22 = obj19;
                        }

                        return true;
                    }
                }
            }
        }
        }

    private void apply2() {
        execStep644(this);
    }

    @Override
    public boolean capturesInput() {
        Object instance = this;
        return ((AccountScreen)instance).enabled19 || ((AccountScreen)instance).menuTextField1.focused();
        }

    @Override
    public boolean isInputCaptured() {
        Object instance = this;
        return ((AccountScreen)instance).enabled19 || ((AccountScreen)instance).menuTextField1.focused() || ((AccountScreen)instance).evalCheck430();
        }

    @Override
    public void removed() {
        Object instance = this;
        execStep716(instance, false);
        execStep600(instance);
        ((AccountScreen)instance).execStep957();
        }

    @Override
    public void onClose() {
        onCloseImpl(this);
    }

    @Override
    public boolean isPauseScreen() {
        Object instance = this;
        return false;
        }

    private void lmb_drawFavorite_0(Account var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        AccountManager.runStep171(((AccountScreen)obj).accountManager1, obj2);
        }

    private static boolean lmb_insert_0(int i) {
        return new CharacterEvent(i).isAllowedChatCharacter();
        }

    private void lmb_drawSuccess_0() {
        Object obj = this;
        execStep600(obj);
        onCloseImpl(obj);
        }

    private static void lmb_drawAuth_0(MicrosoftSignInSession var0_arg) {
        Object obj = var0_arg;
        if (obj != null) {
            MicrosoftSignInSession.openPageImpl(obj);
        }
        }

    private void lmb_drawList_4() {
        Object obj = this;
        boolean flag = ((AccountScreen)obj).enabled21;
        boolean flag2 = !flag;
        ((AccountScreen)obj).enabled21 = flag2;
        boolean flag3 = ((AccountScreen)obj).enabled21;
        execStep716(obj, flag3);
        if (((AccountScreen)obj).enabled21) {
            int obj2 = ((AccountScreen)obj).label13.length();
            ((AccountScreen)obj).count22 = obj2;
            ((AccountScreen)obj).count21 = obj2;
        }
        }

    private static boolean lmb_drawList_3(AccountScreen.Card var0_arg) {
        Object obj = var0_arg;
        if (((AccountScreen.Card)obj).enabled17) {
            return false;
        }

        float obj2 = ((AccountScreen.Card)obj).ratio10;
        int i = obj2 != 0.01F ? (!Float.isNaN(obj2) && !Float.isNaN(0.01F) ? Float.compare(obj2, 0.01F) : 1) : 0;
        return i < 0;
        }

    private void lmb_drawList_2(Account var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        AccountManager.activateImpl(((AccountScreen)obj).accountManager1, obj2);
        }

    private static AccountScreen.Card lmb_drawList_1(Account var0_arg, float f, UUID var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var2_arg;
        return (AccountScreen.Card)(new AccountScreen.Card((Account)obj, f));
        }

    private int lmb_drawList_0(Account var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        boolean flag = AccountManager.runStep31(((AccountScreen)obj).accountManager1, obj2);
        byte b;
        if (flag) {
            b = 0;
        } else {
            b = 1;
        }

        return b;
        }

    private int lmb_visibleAccounts_3(Account var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = ((AccountScreen)obj).state37;
        Object obj4 = Account.resolveObject249(obj2);
        int i = ((List)obj3).indexOf(obj4);
        if (i < 0) {
            i = Integer.MAX_VALUE;
        }

        return i;
        }

    private int lmb_visibleAccounts_2(Account var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        List list = ((AccountScreen)obj).entries8;
        String str = String.valueOf(Account.resolveObject249(obj2));
        Object nameResult = Account.nameImpl(obj2);
        String str2 = (str + ":" + nameResult);
        int i = list.indexOf(str2);
        if (i < 0) {
            i = Integer.MAX_VALUE;
        }

        return i;
        }

    private static String lmb_visibleAccounts_1(Account var0_arg) {
        Object obj = var0_arg;
        Object nameResult = Account.nameImpl(obj);
        Locale root = Locale.ROOT;
        return (String)(((String)nameResult).toLowerCase(root));
        }

    private static long lmb_visibleAccounts_0(Account var0_arg, Account var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        boolean equalsResult = Account.equalsImpl(obj2, obj);
        long l;
        if (equalsResult) {
            l = Long.MAX_VALUE;
        } else {
            l = lastLoginImpl(obj2);
        }

        return l;
        }

    private void lmb_drawToolbar_1() {
        Object obj = this;
        boolean flag = ((AccountScreen)obj).enabled18;
        boolean flag2 = !flag;
        ((AccountScreen)obj).enabled18 = flag2;
        }

    private void lmb_drawToolbar_0(int i) {
        Object obj = this;
        ((AccountScreen)obj).count23 = i;
        ((AccountScreen)obj).ratio40 = 0.0F;
        }

    private static boolean lmb_drawField_0(long l, AccountScreen.Ghost var2_arg) {
        Object obj = var2_arg;
        long birthResult = AccountScreen.Ghost.birthImpl(obj);
        int i = Long.compare(l - birthResult, 200000000L);
        return i > 0;
        }

    private void lmb_drawAdd_1() {
        Object obj = this;
        execStep(obj);
        Object obj2 = ((AccountScreen)obj).labelArray4[0];
        execStep179(obj, obj2);
        execStep716(obj, true);
        }

    private void lmb_drawAdd_0() {
        Object obj = this;
        ((AccountScreen)obj).enabled21 = false;
        execStep716(obj, false);
        execStep646(obj);
        }

    private void lmb_drawChrome_0(int i) {
        Object obj = this;
        switch (i) {
            case 0:
                Screen obj2 = ((AccountScreen)obj).screen1;
                Screen worldSelectionScreen = new net.minecraft.client.gui.screens.worldselection.SelectWorldScreen(obj2);
                execStep893(obj, worldSelectionScreen);
                break;
            case 1:
                Screen obj3 = ((AccountScreen)obj).screen1;
                Screen multiplayerScreen = new net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen(obj3);
                execStep893(obj, multiplayerScreen);
            case 2:
            default:
                break;
            case 3:
                MainMenuScreen.openPickerOnReturn();
                onCloseImpl(obj);
                break;
            case 4:
                Options options = ((AccountScreen)obj).minecraft.options;
                OptionsScreen optionsScreen = new OptionsScreen((Screen)obj, options);
                execStep893(obj, optionsScreen);
                break;
            case 5:
                ((AccountScreen)obj).minecraft.stop();
        }
        }

    private void lmb_new_0() {
        Object obj = this;
        ((AccountScreen)obj).ratio40 = 0.0F;
        }

    private static Runnable resolveRunnable26(AccountScreen accountScreen) {
        return makeReturn134(accountScreen);
    }

    private static Runnable resolveRunnable41(AccountScreen accountScreen, int i) {
        return makeReturn135(accountScreen, i);
    }

    private static Runnable resolveRunnable203(AccountScreen accountScreen) {
        return makeReturn136(accountScreen);
    }

    private static Runnable resolveRunnable33(AccountScreen accountScreen) {
        return makeReturn137(accountScreen);
    }

    private static Runnable resolveRunnable62(AccountScreen accountScreen) {
        return makeReturn138(accountScreen);
    }

    private static Predicate<AccountScreen.Ghost> resolvePredicate56(long l) {
        return makeReturn139(l);
    }

    private static Runnable resolveRunnable159(AccountScreen accountScreen, int i) {
        return makeReturn140(accountScreen, i);
    }

    private static Runnable resolveRunnable156(AccountScreen accountScreen) {
        return makeReturn141(accountScreen);
    }

    private static ToLongFunction resolveToLongFunction(Account account) {
        return makeReturn142(account);
    }

    private static Function<Account, String> resolveFunction17() {
        return ((Function)((_p0) -> AccountScreen.readValue384((Account)_p0)));
    }

    private static ToIntFunction resolveToIntFunction8(AccountScreen accountScreen) {
        return makeReturn143(accountScreen);
    }

    private static ToIntFunction resolveToIntFunction10(AccountScreen accountScreen) {
        return makeReturn144(accountScreen);
    }

    private static ToIntFunction resolveToIntFunction6(AccountScreen accountScreen) {
        return makeReturn145(accountScreen);
    }

    private static Function<UUID, AccountScreen.Card> resolveFunction28(Account account, float f) {
        return makeReturn146(account, f);
    }

    private static Runnable resolveRunnable136(AccountScreen accountScreen, Account account) {
        return makeReturn147(accountScreen, account);
    }

    private static Predicate<AccountScreen.Card> resolvePredicate74() {
        return ((Predicate)((_p0) -> AccountScreen.readValue389((AccountScreen.Card)_p0)));
    }

    private static Runnable resolveRunnable201(AccountScreen accountScreen) {
        return makeReturn148(accountScreen);
    }

    private static Runnable resolveRunnable252(AccountScreen accountScreen) {
        return makeReturn149(accountScreen);
    }

    private static Runnable resolveRunnable52(MicrosoftSignInSession microsoftSignInSession) {
        return makeReturn150(microsoftSignInSession);
    }

    private static Runnable resolveRunnable27(AccountScreen accountScreen) {
        return makeReturn151(accountScreen);
    }

    private static Runnable resolveRunnable23(MicrosoftSignInSession microsoftSignInSession) {
        return makeReturn152(microsoftSignInSession);
    }

    private static Runnable resolveRunnable247(MicrosoftSignInSession microsoftSignInSession) {
        return makeReturn153(microsoftSignInSession);
    }

    private static Runnable resolveRunnable4(AccountScreen accountScreen) {
        return makeReturn154(accountScreen);
    }

    private static Runnable resolveRunnable107(AccountScreen accountScreen) {
        return makeReturn155(accountScreen);
    }

    private static IntPredicate resolveIntPredicate2() {
        return ((IntPredicate)((_p0) -> AccountScreen.readValue391(_p0)));
    }

    private static IntConsumer resolveIntConsumer2(StringBuilder sb) {
        return makeReturn156(sb);
    }

    private static Runnable resolveRunnable189(AccountScreen accountScreen, Account account) {
        return makeReturn157(accountScreen, account);
    }

    public static Object agoImpl(long l, boolean flag) {
        if (flag) {
            return "сейчас";
        } else if (Long.compare(l, 0L) <= 0) {
            return "—";
        } else {
            Instant obj = Instant.ofEpochMilli(l);
            Instant instant = Instant.now();
            Duration duration = Duration.between(obj, instant);
            if (Long.compare(duration.toMinutes(), 1L) < 0) {
                return "только что";
            } else if (Long.compare(duration.toMinutes(), 60L) < 0) {
                return (duration.toMinutes() + " мин назад");
            } else if (Long.compare(duration.toHours(), 24L) < 0) {
                return (duration.toHours() + " ч назад");
            } else {
                Instant obj2 = Instant.ofEpochMilli(l);
                ZoneId zoneId = ZoneId.systemDefault();
                ZonedDateTime zonedDateTime = ZonedDateTime.ofInstant(obj2, zoneId);
                LocalDate localDate = zonedDateTime.toLocalDate();
                LocalDate localDate2 = LocalDate.now().minusDays(1L);
                if (localDate.equals(localDate2)) {
                    return "вчера";
                } else {
                    long obj3 = duration.toDays();
                    if (Long.compare(obj3, 7L) < 0) {
                        Object obj4 = resolveObject634((int)obj3, "день", "дня", "дней");
                        return (obj3 + " " + obj4 + " назад");
                    } else {
                        return ((DateTimeFormatter)state28).format(zonedDateTime);
                    }
                }
            }
        }
    }

    public boolean evalCheck429(CharacterEvent characterEvent) {
        return super.charTyped(characterEvent);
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
            execStep729(obj2, obj3, i3, i4);
        } catch (Throwable failure) {
            UiDrawing.enabled49 = flag;
            throw Exceptions.rethrow(failure);
        }

        UiDrawing.enabled49 = flag;

    }

    public boolean evalCheck430() {
        return super.isInputCaptured();
    }

    public boolean evalCheck431(KeyEvent keyEvent) {
        return super.keyPressed(keyEvent);
    }

    public static long lastLoginImpl(Object obj) {
        Object obj2 = obj;

        try {
            Object obj3 = resolveObject488();
            String str = ((UUID)Account.resolveObject249(obj2)).toString();
            return Long.parseLong(((Properties)obj3).getProperty(str, "0"));
        } catch (NumberFormatException failure) {
            return 0L;
        }

    }

    public static Object microsoftImpl(Object instance) {
        ((AccountScreen)instance).enabled25 = true;
        return instance;
    }

    public static void microsoftLogoImpl(Object obj, float f, float f2, float f3) {
        float obj2 = (f3 - 1.5F) * 0.5F;
        Object obj3 = state26;
        int i = countArray[0];
        ((GuiShapeRenderer)obj3).render191((GuiGraphicsExtractor)obj, f, f2, obj2, obj2, 0.0F, i);
        Object obj4 = state26;
        float f4 = f + obj2 + 1.5F;
        int i2 = countArray[1];
        ((GuiShapeRenderer)obj4).render191((GuiGraphicsExtractor)obj, f4, f2, obj2, obj2, 0.0F, i2);
        Object obj5 = state26;
        float f5 = f2 + obj2 + 1.5F;
        int i3 = countArray[2];
        ((GuiShapeRenderer)obj5).render191((GuiGraphicsExtractor)obj, f, f5, obj2, obj2, 0.0F, i3);
        Object obj6 = state26;
        float f6 = f + obj2 + 1.5F;
        float f7 = f2 + obj2 + 1.5F;
        int i4 = countArray[3];
        ((GuiShapeRenderer)obj6).render191((GuiGraphicsExtractor)obj, f6, f7, obj2, obj2, 0.0F, i4);
    }

    public static void onCloseImpl(Object instance) {
        execStep716(instance, false);
        execStep600(instance);
        ((AccountScreen)instance).enabled22 = true;
    }

    public void execStep957() {
        super.removed();
    }

    public static void touchImpl(Object obj) {
        if (obj != null) {
            String obj2 = ((UUID)Account.resolveObject249(obj)).toString();
            long l = System.currentTimeMillis();
            long lastLoginResult = lastLoginImpl(obj);
            if (Long.compare(l - lastLoginResult, 60000L) >= 0) {
                Object obj3 = resolveObject488();
                String str = Long.toString(l);
                ((Properties)obj3).setProperty(obj2, str);

                try {
                    Object obj4 = state38;
                    OpenOption[] openOptionArr = new OpenOption[0];

                    try (BufferedWriter bufferedWriter = Files.newBufferedWriter((Path)obj4, openOptionArr)) {
                        ((Properties)resolveObject488()).store(bufferedWriter, "Veylance account sign-in times");
                    }
                } catch (Throwable failure3) {
                    if (!(failure3 instanceof Exception openOptionArr)) {
                        throw Exceptions.rethrow(failure3);
                    }
                }
            }
        }

    }

    public static void execStep644(Object obj) {
        AccountManager obj2 = ((AccountScreen)obj).accountManager1;
        String str = ((AccountScreen)obj).label13;
        if (AccountManager.addImpl(obj2, str) != null) {
            String obj3 = ((AccountScreen)obj).label13;
            ((AccountScreen)obj).label67 = obj3;
            long l = System.nanoTime();
            ((AccountScreen)obj).stamp6 = l;
            ((AccountScreen)obj).ratio50 = 1.0F;
            ((AccountScreen)obj).label13 = "";
            ((AccountScreen)obj).count22 = 0;
            ((AccountScreen)obj).count21 = 0;
            ((AccountScreen)obj).entries9.clear();
            ((AccountScreen)obj).entries10.clear();
            ((AccountScreen)obj).ratio40 = 0.0F;
            ((AccountScreen)obj).enabled21 = false;
            execStep716(obj, false);
        }
    }

    public static void execStep600(Object obj) {
        if (((AccountScreen)obj).state31 != null) {
            MicrosoftSignInSession.cancelImpl(((AccountScreen)obj).state31);
        }

        ((AccountScreen)obj).state31 = null;
    }

    public static void execStep(Object obj) {
        Object obj2 = obj;
        long l = System.nanoTime();
        int i = 0;

        while (true) {
            int length = Array.getLength(((AccountScreen)obj2).labelArray4);
            if (i >= length) {
                float obj4 = (float)Math.floor(((AccountScreen)obj2).ratio43) + 0.35F;
                ((AccountScreen)obj2).ratio43 = obj4;
                return;
            }

            String[] obj3 = ((AccountScreen)obj2).labelArray4;
            int i2 = ((AccountScreen)obj2).count25;
            int i3 = Math.round(((AccountScreen)obj2).ratio53);
            String str = ClientSupport.styled(i2, i3);
            obj3[i] = str;
            long[] longs = ((AccountScreen)obj2).stampArray;
            long l2 = i * 60000000L;
            long l3 = l + l2;
            longs[i] = l3;
            i++;
        }

    }

    public static void execStep646(Object obj) {
        Object obj2 = obj;
        MicrosoftSignInSession microsoftSignInSession = new MicrosoftSignInSession();
        ((AccountScreen)obj).state31 = microsoftSignInSession;
        MicrosoftSignInSession.startImpl(((AccountScreen)obj).state31);
        ((AccountScreen)obj).ratio55 = 0.0F;

        for (int i = 0; i < 12; i++) {
            Map obj3 = ((AccountScreen)obj2).table6;
            String str = ("ms.char" + i);
            obj3.remove(str);
        }
    }

    public static boolean runStep24(Object obj, Object obj2, boolean flag) {
        Object obj3 = obj;
        boolean flag2 = flag;
        if (((MouseButtonEvent)obj2).button() != 1 && ((MouseButtonEvent)obj2).button() != 3) {
            return false;
        }

        double obj4 = ((MouseButtonEvent)obj2).x();
        float f = calcScalar66(obj, obj4);
        double d = ((MouseButtonEvent)obj2).y();
        float f2 = calcScalar145(obj, d);
        int i = ((MouseButtonEvent)obj2).button();
        boolean flag3 = i == 1;
        if (((AccountScreen)obj).state31 != null) {
            if (!flag3) {
                return true;
            }

            int obj5 = ((AccountScreen)obj).entries12.size();

            for (int i2 = obj5 - 1; i2 >= 0; i2--) {
                Object obj6 = ((AccountScreen)obj3).entries12.get(i2);
                AccountScreen.ModalRegion modalRegion = (AccountScreen.ModalRegion)obj6;
                float f3 = AccountScreen.ModalRegion.runStep119(modalRegion);
                float f4 = AccountScreen.ModalRegion.runStep115(modalRegion);
                float f5 = AccountScreen.ModalRegion.runStep18(modalRegion);
                float f6 = AccountScreen.ModalRegion.runStep362(modalRegion);
                if (MenuTheme.inside(f, f2, f3, f4, f5, f6)) {
                    ((Runnable)AccountScreen.ModalRegion.actionImpl(modalRegion)).run();
                    return true;
                }
            }

            return true;
        } else {
            if (((AccountScreen)obj).enabled18) {
                ((AccountScreen)obj).enabled18 = false;
                if (flag3) {
                    float obj7 = ((AccountScreen)obj).ratio28;
                    float f7 = ((AccountScreen)obj).ratio29;
                    float f8 = ((AccountScreen)obj).ratio30;
                    float f9 = ((AccountScreen)obj).ratio31;
                    if (MenuTheme.inside(f, f2, obj7, f7, f8, f9)) {
                        float obj8 = ((AccountScreen)obj).ratio29;
                        int i3 = (int)((f2 - obj8 - 4.0F) / 32.0F);
                        if (i3 >= 0) {
                            int length = Array.getLength(labelArray2);
                            if (i3 < length) {
                                ((AccountScreen)obj).count24 = i3;
                            }
                        }

                        return true;
                    }
                }

                float obj9 = ((AccountScreen)obj).ratio26;
                float f10 = ((AccountScreen)obj).ratio27;
                if (MenuTheme.inside(f, f2, obj9, 242.0F, f10, 40.0F)) {
                    return true;
                }
            }

            if (flag3 && ((AccountScreen)obj).enabled21) {
                float obj10 = ((AccountScreen)obj).ratio35;
                float f11 = ((AccountScreen)obj).ratio36;
                if (MenuTheme.inside(f, f2, obj10, f11, 230.0F, 34.0F)) {
                    execStep349(obj, false);
                    execStep716(obj, true);
                    int i4 = calcNum96(obj, f);
                    ((AccountScreen)obj).count21 = i4;
                    int i5 = ((AccountScreen)obj).count21;
                    ((AccountScreen)obj).count22 = i5;
                    ((AccountScreen)obj).enabled20 = true;
                    if (flag2) {
                        ((AccountScreen)obj).count22 = 0;
                        int i6 = ((AccountScreen)obj).label13.length();
                        ((AccountScreen)obj).count21 = i6;
                    }

                    return true;
                }
            }

            if (flag3) {
                float obj11 = ((AccountScreen)obj).ratio32;
                if (MenuTheme.inside(f, f2, obj11, 307.0F, 788.0F, 48.0F)) {
                    execStep716(obj, false);
                    execStep349(obj, true);
                    ((AccountScreen)obj).menuTextField1.press(f, flag);
                    return true;
                }
            }

            if (((AccountScreen)obj).enabled21) {
                float obj12 = ((AccountScreen)obj).ratio33;
                float f12 = ((AccountScreen)obj).ratio34;
                if (!MenuTheme.inside(f, f2, obj12, f12, 300.0F, 160.0F)) {
                    float obj13 = ((AccountScreen)obj).ratio37;
                    float f13 = ((AccountScreen)obj).ratio38;
                    if (!MenuTheme.inside(f, f2, obj13, f13, 180.0F, 206.0F)) {
                        ((AccountScreen)obj).enabled21 = false;
                    }
                }
            }

            execStep716(obj, false);
            execStep349(obj, false);
            if (flag3) {
                int obj20 = ((AccountScreen)obj).entries6.size();

                for (int i7 = obj20 - 1; i7 >= 0; i7--) {
                    Object obj21 = ((AccountScreen)obj3).entries6.get(i7);
                    AccountScreen.Region region = (AccountScreen.Region)obj21;
                    float f15 = AccountScreen.Region.runStep4(region);
                    float f16 = AccountScreen.Region.runStep235(region);
                    float f17 = AccountScreen.Region.runStep183(region);
                    float f18 = AccountScreen.Region.runStep332(region);
                    if (MenuTheme.inside(f, f2, f15, f16, f17, f18)) {
                        ((Runnable)AccountScreen.Region.actionImpl(region)).run();
                        return true;
                    }
                }

                return false;
            } else {
                int obj14 = f2 != 298.0F ? (!Float.isNaN(f2) && !Float.isNaN(298.0F) ? Float.compare(f2, 298.0F) : 1) : 0;
                if (obj14 >= 0) {
                    int obj15 = f2 != 984.0F ? (!Float.isNaN(f2) && !Float.isNaN(984.0F) ? Float.compare(f2, 984.0F) : -1) : 0;
                    if (obj15 <= 0) {
                        for (Object obj16 : ((AccountScreen)obj).table5.values()) {
                            AccountScreen.Card obj17 = (AccountScreen.Card)obj16;
                            if (obj17.enabled17 && !Account.launcherImpl(obj17.account1)) {
                                float obj18 = obj17.ratio8;
                                float f14 = obj17.ratio9;
                                if (MenuTheme.inside(f, f2, obj18, f14, 180.0F, 206.0F)) {
                                    AccountManager obj19 = ((AccountScreen)obj).accountManager1;
                                    Account account = obj17.account1;
                                    AccountManager.removeImpl(obj19, account);
                                    execStep200(obj);
                                    return true;
                                }
                            }
                        }

                        return false;
                    }
                }

                return false;
            }
        }

    }

    public static void execStep179(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        ((AccountScreen)obj).label13 = (String)obj2;
        ((AccountScreen)obj).entries9.clear();
        ((AccountScreen)obj).entries10.clear();
        long l = System.nanoTime();
        int i = 0;

        while (true) {
            int obj5 = ((String)obj4).length();
            if (i >= obj5) {
                int obj7 = ((AccountScreen)obj3).label13.length();
                ((AccountScreen)obj3).count22 = obj7;
                ((AccountScreen)obj3).count21 = obj7;
                return;
            }

            List obj6 = ((AccountScreen)obj3).entries9;
            long l2 = i * 28000000L;
            Long l3 = l + l2;
            obj6.add(l3);
            List list = ((AccountScreen)obj3).entries10;
            Float f = Float.intBitsToFloat(2143289344);
            list.add(f);
            i++;
        }
    }

    public static void execStep200(Object obj) {
        float obj2 = ((AccountScreen)obj).ratio40;
        float f = ((AccountScreen)obj).ratio45 - 686.0F;
        float f2 = Math.max(0.0F, f);
        float f3 = Math.min(obj2, f2);
        float f4 = Math.max(0.0F, f3);
        ((AccountScreen)obj).ratio40 = f4;
    }

    public static void execStep349(Object obj, boolean flag) {
        boolean obj2 = flag;
        if (((AccountScreen)obj).menuTextField1.focused() != obj2) {
            ((AccountScreen)obj).menuTextField1.setFocused(flag);
            if (((AccountScreen)obj).minecraft != null && ((AccountScreen)obj).minecraft.textInputManager() != null) {
                Minecraft obj3 = ((AccountScreen)obj).minecraft;
                boolean flag2;
                if (!obj2 && !((AccountScreen)obj).enabled19) {
                    flag2 = false;
                } else {
                    flag2 = true;
                }

                obj3.onTextInputFocusChange((GuiEventListener)obj, flag2);
            }
        }
    }

    public static float calcScalar66(Object obj, double d) {
        int width = ((AccountScreen)obj).width;
        int height = ((AccountScreen)obj).height;
        float f = MenuTheme.layout(width, height).x(d) - 960.0F;
        float f2 = calcScalar143(obj);
        float f3 = f / f2;
        return 960.0F + f3;
    }

    public static int calcNum96(Object obj, float f) {
        Object obj2 = obj;
        float f2 = calcScalar128(obj);
        float f3 = f - f2;
        int i = 0;

        while (true) {
            int obj3 = ((AccountScreen)obj2).label13.length();
            if (i >= obj3) {
                break;
            }

            int obj4 = ((AccountScreen)obj2).label13.offsetByCodePoints(i, 1);
            float f4 = calcScalar18(((AccountScreen)obj2).label13.substring(0, i));
            float f5 = calcScalar18(((AccountScreen)obj2).label13.substring(0, obj4));
            float f6 = (f4 + f5) * 0.5F;
            int i2 = f3 != f6 ? (!Float.isNaN(f3) && !Float.isNaN(f6) ? Float.compare(f3, f6) : 1) : 0;
            if (i2 < 0) {
                break;
            }

            i = obj4;
        }

        return i;
    }

    public static Object resolveObject488() {
        if (state39 == null) {
            Properties properties = new Properties();
            state39 = properties;

            try (BufferedReader bufferedReader = Files.newBufferedReader((Path)state38)) {
                ((Properties)state39).load(bufferedReader);
            } catch (Throwable failure3) {
                if (!(failure3 instanceof Exception failure)) {
                    throw Exceptions.rethrow(failure3);
                }
            }
        }

        return state39;


    }

    public static void execStep677(Object obj, Object obj2) {
        Object obj3 = obj;
        int i = ((AccountScreen)obj).count21;
        int i2 = ((AccountScreen)obj).count22;
        int i3 = Math.min(i, i2);
        int i4 = ((AccountScreen)obj).count21;
        int i5 = ((AccountScreen)obj).count22;
        int i6 = Math.max(i4, i5);
        StringBuilder stringBuilder = new StringBuilder();
        IntStream intStream = ((String)obj2).codePoints();
        IntPredicate intPredicate = resolveIntPredicate2();
        IntStream intStream2 = intStream.filter(intPredicate);
        Objects.requireNonNull(stringBuilder);
        IntConsumer intConsumer = resolveIntConsumer2(stringBuilder);
        intStream2.forEach(intConsumer);
        String str = stringBuilder.toString();
        String str2 = ((AccountScreen)obj).label13;
        int i7 = ((AccountScreen)obj).label13.length();
        int i8 = str2.codePointCount(0, i7);
        int i9 = 16 - i8;
        int i10 = ((AccountScreen)obj).label13.codePointCount(i3, i6);
        int i11 = i9 + i10;
        int i12 = str.length();
        if (str.codePointCount(0, i12) > i11) {
            int obj4 = str.offsetByCodePoints(0, i11);
            str = str.substring(0, obj4);
        }

        execStep453(obj);
        long l = System.nanoTime();
        if (i6 > i3) {
            Object obj5 = ((AccountScreen)obj).entries10.get(i3);
            float f = (Float)obj5;
            List list = ((AccountScreen)obj).entries11;
            String str3 = ((AccountScreen)obj).label13.substring(i3, i6);
            if (Float.isNaN(f)) {
                float obj6 = calcScalar128(obj);
                float f2 = calcScalar18(((AccountScreen)obj).label13.substring(0, i3));
                f = obj6 + f2;
            }

            AccountScreen.Ghost ghost = new AccountScreen.Ghost(str3, f, l);
            list.add(ghost);
        }

        for (int i13 = i3; i13 < i6; i13++) {
            ((AccountScreen)obj3).entries9.remove(i3);
            ((AccountScreen)obj3).entries10.remove(i3);
        }

        int obj7 = 0;

        while (true) {
            int obj8 = str.length();
            if (obj7 >= obj8) {
                String obj10 = ((AccountScreen)obj3).label13.substring(0, i3);
                String str4 = ((AccountScreen)obj3).label13.substring(i6);
                String str5 = ("" + obj10 + str + str4);
                ((AccountScreen)obj3).label13 = str5;
                int i16 = str.length();
                int i17 = i3 + i16;
                ((AccountScreen)obj3).count22 = i17;
                ((AccountScreen)obj3).count21 = i17;
                ((AccountScreen)obj3).ratio40 = 0.0F;
                return;
            }

            List obj9 = ((AccountScreen)obj3).entries9;
            int i14 = i3 + obj7;
            long l2 = obj7 * 20000000L;
            Long l3 = l + l2;
            obj9.add(i14, l3);
            List list2 = ((AccountScreen)obj3).entries10;
            int i15 = i3 + obj7;
            Float f3 = Float.intBitsToFloat(2143289344);
            list2.add(i15, f3);
            obj7++;
        }
    }

    public static void execStep716(Object obj, boolean flag) {
        boolean obj2 = flag;
        ((AccountScreen)obj).enabled19 = flag;
        if (!obj2) {
            ((AccountScreen)obj).enabled20 = false;
        }

        if (((AccountScreen)obj).minecraft != null
            && ((AccountScreen)obj).minecraft.getWindow() != null
            && ((AccountScreen)obj).minecraft.textInputManager() != null) {
            ((AccountScreen)obj).minecraft.onTextInputFocusChange((GuiEventListener)obj, flag);
        }
    }

    public static void execStep729(Object obj, Object obj2, int i, int i2) {
        long obj3 = System.nanoTime();
        int i3 = Long.compare(((AccountScreen)obj).stamp7, 0L);
        float f;
        if (i3 == 0) {
            f = 0.016F;
        } else {
            long obj4 = ((AccountScreen)obj).stamp7;
            float f2 = (float)(obj3 - obj4) / 1.0E9F;
            f = Math.min(0.1F, f2);
        }

        ((AccountScreen)obj).stamp7 = obj3;
        UiDrawing.process40(f);
        MenuTheme.updateGlassBoost(f);
        float f3 = ((AccountScreen)obj).ratio41;
        boolean flag = ((AccountScreen)obj).enabled22;
        byte b;
        if (flag) {
            b = -1;
        } else {
            b = 1;
        }

        float obj5;
        float f4;
        label118: {
            obj5 = b * f;
            label109:
            if (((AccountScreen)obj).enabled22) {
                if (((AccountScreen)obj).state35 == null) {
                    boolean obj6 = ((AccountScreen)obj).screen1 instanceof MainMenuScreen;
                    if (!obj6) {
                        break label109;
                    }
                }

                f4 = 0.2F;
                break label118;
            }

            f4 = 0.34F;
        }

        float obj7 = obj5 / f4;
        float f5 = f3 + obj7;
        float f6 = Math.min(1.0F, f5);
        float f7 = Math.max(0.0F, f6);
        ((AccountScreen)obj).ratio41 = f7;
        if (((AccountScreen)obj).enabled22) {
            float obj8 = ((AccountScreen)obj).ratio41;
            int i4 = obj8 != 0.0F ? (!Float.isNaN(obj8) && !Float.isNaN(0.0F) ? Float.compare(obj8, 0.0F) : -1) : 0;
            if (i4 == 0) {
                Object obj9 = ((AccountScreen)obj).state35;
                Object obj10;
                if (obj9 != null) {
                    obj10 = ((AccountScreen)obj).state35;
                } else {
                    obj10 = ((AccountScreen)obj).screen1;
                }

                ((AccountScreen)obj).state35 = null;
                boolean flag2 = obj10 instanceof MainMenuScreen;
                if (flag2) {
                    MainMenuScreen.arriving(2, false);
                }

                ((AccountScreen)obj).minecraft.gui.setScreen((Screen)obj10);
                return;
            }
        }

        float obj11 = ((AccountScreen)obj).ratio44;
        Object obj12 = ((AccountScreen)obj).state31;
        float f8;
        if (obj12 != null) {
            f8 = 1.0F;
        } else {
            f8 = 0.0F;
        }

        float obj13 = MenuTheme.approach(obj11, f8, f, 14.0F);
        ((AccountScreen)obj).ratio44 = obj13;
        touchImpl(AccountManager.activeImpl(((AccountScreen)obj).accountManager1));
        if (((AccountScreen)obj).enabled24) {
            ((AccountScreen)obj).enabled24 = false;
            ((AccountScreen)obj).enabled21 = true;
            execStep716(obj, true);
        }

        if (((AccountScreen)obj).enabled25) {
            ((AccountScreen)obj).enabled25 = false;
            execStep646(obj);
        }

        float obj14 = ((AccountScreen)obj).ratio41;
        float f9 = 1.0F - obj14;
        float f10 = ((AccountScreen)obj).ratio41;
        float f11 = 1.0F - f10;
        float f12 = f9 * f11;
        float f13 = ((AccountScreen)obj).ratio41;
        float f14 = 1.0F - f13;
        float f15 = f12 * f14;
        float f16 = 1.0F - f15;
        float f17 = calcScalar143(obj);
        MenuTheme.updateParallax((GuiGraphicsExtractor)obj2, i, i2, f);
        float blur = MenuBackdropSettings.INSTANCE.blur;
        float f18 = MenuTheme.ratio174 * 0.5F;
        float f19 = MenuTheme.ratio175 * 0.5F;
        UiDrawing.guiShapeRenderer20.render190((GuiGraphicsExtractor)obj2, net.minecraft.resources.Identifier.fromNamespaceAndPath("veylance", "textures/menu/mainmenu_figma_pink_blur.png"), 0.0F, 0.0F, ((GuiGraphicsExtractor)obj2).guiWidth(), ((GuiGraphicsExtractor)obj2).guiHeight(), 0.0F, 0.0F, 1.0F, 0.0F, 1.0F, -1, false);
        float dim = MenuBackdropSettings.INSTANCE.dim;
        boolean flag3 = ThemeManager.evalCheck72();
        float f20;
        if (flag3) {
            float obj15 = 0.4F * dim;
            f20 = 0.05F + obj15;
        } else {
            float obj16 = 0.55F * dim;
            f20 = 0.08F + obj16;
        }

        if (!ThemeManager.evalCheck72() && ThemeManager.evalCheck388()) {
        }

        int obj17 = ((GuiGraphicsExtractor)obj2).guiWidth();
        int i5 = ((GuiGraphicsExtractor)obj2).guiHeight();
        boolean flag4 = ThemeManager.evalCheck72();
        int i6;
        if (flag4) {
            i6 = MenuTheme.computeIndex11(16777215, f20);
        } else {
            i6 = MenuTheme.computeIndex11(0, f20);
        }

        // The Figma backdrop blur and color treatment are already composited.
        int i7 = ((GuiGraphicsExtractor)obj2).guiWidth();
        int i8 = ((GuiGraphicsExtractor)obj2).guiHeight();
        Layout layout2 = MenuTheme.layout(i7, i8);
        MenuTheme.begin((GuiGraphicsExtractor)obj2, layout2);
        double d = i;
        float f21 = (layout2.x(d) - 960.0F) / f17;
        float f22 = 960.0F + f21;
        double d2 = i2;
        float f23 = (layout2.y(d2) - 540.0F) / f17;
        float f24 = 540.0F + f23;
        Object obj18 = ((AccountScreen)obj).state31;
        float f25;
        if (obj18 != null) {
            f25 = -1.0F;
        } else {
            f25 = f22;
        }

        ((AccountScreen)obj).ratio51 = f25;
        Object obj19 = ((AccountScreen)obj).state31;
        float f26;
        if (obj19 != null) {
            f26 = -1.0F;
        } else {
            f26 = f24;
        }

        ((AccountScreen)obj).ratio52 = f26;
        float f27 = ((GuiShapeRenderer)state26).opacity();
        ArrayList list = new ArrayList();
        ((AccountScreen)obj).entries7 = list;

        Object obj20 = state26;
        float f28 = f27 * f16;
        ((GuiShapeRenderer)obj20).draw41(f28);
        ((GuiGraphicsExtractor)obj2).pose().pushMatrix();
        Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj2).pose();
        float f29 = (1.0F - f16) * 16.0F;
        matrix3x2fStack.translate(0.0F, f29);
        ((AccountScreen)obj).drawFigmaAccounts((GuiGraphicsExtractor)obj2, f, obj3);
        execStep295(obj, obj2, f);
        execStep799(obj, obj2, obj3);
        ((GuiGraphicsExtractor)obj2).pose().popMatrix();
        List list2 = ((AccountScreen)obj).entries7;
        ((AccountScreen)obj).entries6 = list2;
        float f30 = ((AccountScreen)obj).ratio44;
        int i9 = f30 != 0.01F ? (!Float.isNaN(f30) && !Float.isNaN(0.01F) ? Float.compare(f30, 0.01F) : -1) : 0;
        if (i9 > 0) {
            execStep831(obj, obj2, f22, f24, f, obj3);
        } else {
            ((AccountScreen)obj).state32 = null;
        }

        ((GuiShapeRenderer)state26).draw41(f27);
        MenuTheme.end((GuiGraphicsExtractor)obj2);
    }

    public static Object resolveObject634(int i, Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        int i2 = i % 100;
        int i3 = i % 10;
        if (i2 >= 11 && i2 <= 14) {
            return obj3;
        }

        if (i3 != 1) {
            if (i3 >= 2 && i3 <= 4) {
                return obj2;
            }

            obj4 = obj3;
        }

        return obj4;
    }

    public static void execStep893(Object obj, Object obj2) {
        if (!((AccountScreen)obj).enabled22) {
            execStep716(obj, false);
            ((AccountScreen)obj).state35 = obj2;
            ((AccountScreen)obj).enabled22 = true;
        }
    }

    public static float calcScalar145(Object obj, double d) {
        int width = ((AccountScreen)obj).width;
        int height = ((AccountScreen)obj).height;
        float f = MenuTheme.layout(width, height).y(d) - 540.0F;
        float f2 = calcScalar143(obj);
        float f3 = f / f2;
        return 540.0F + f3;
    }

    public static float calcScalar18(Object obj) {
        Object obj2 = state27;
        Face face = UiDrawing.face15;
        return ((FontRenderer)obj2).width(face, (String)obj, 12.5F);
    }

    public static void execStep295(Object obj, Object obj2, float f) {
        Object obj3 = obj;
        Object obj4 = obj2;
        float f2 = f;
        boolean flag = ((AccountScreen)obj).enabled18;
        float f3;
        if (flag) {
            f3 = 1.0F;
        } else {
            f3 = 0.0F;
        }

        float obj5 = runStep191(obj, "sortOpen", f3, f, 16.0F);
        int i = obj5 != 0.01F ? (!Float.isNaN(obj5) && !Float.isNaN(0.01F) ? Float.compare(obj5, 0.01F) : 1) : 0;
        if (i >= 0) {
            float obj6 = MenuTheme.smooth(obj5);
            int i2 = Array.getLength(labelArray2) * 32;
            float f4 = 8 + i2;
            float f5 = ((AccountScreen)obj).ratio26;
            float f6 = ((AccountScreen)obj).ratio27;
            float f7 = f5 + f6 - 200.0F;
            float f8 = (1.0F - obj6) * 6.0F;
            float f9 = 288.0F - f8;
            float f10 = ((GuiShapeRenderer)state26).opacity();
            Object obj7 = state26;
            float f11 = f10 * obj6;
            ((GuiShapeRenderer)obj7).draw41(f11);
            Object obj8 = state26;
            boolean flag2 = ThemeManager.evalCheck72();
            int i3;
            if (flag2) {
                i3 = -1;
            } else {
                i3 = -15263198;
            }

            ((GuiShapeRenderer)obj8).render191((GuiGraphicsExtractor)obj2, f7, f9, 200.0F, f4, 12.0F, i3);
            int i4 = 0;

            while (true) {
                int length = Array.getLength(labelArray2);
                if (i4 >= length) {
                    ((GuiShapeRenderer)state26).draw41(f10);
                    ((AccountScreen)obj3).ratio28 = f7;
                    ((AccountScreen)obj3).ratio29 = 288.0F;
                    ((AccountScreen)obj3).ratio30 = 200.0F;
                    ((AccountScreen)obj3).ratio31 = f4;
                    return;
                }

                float obj9 = f9 + 4.0F;
                float f12 = i4 * 32;
                float f13 = obj9 + f12;
                String str = ("sortItem" + i4);
                float f14 = ((AccountScreen)obj3).ratio51;
                float f15 = ((AccountScreen)obj3).ratio52;
                float f16 = f7 + 4.0F;
                float f17 = 192.0F;
                boolean flag3 = MenuTheme.inside(f14, f15, f16, f13, f17, 32.0F);
                float f18;
                if (flag3) {
                    f18 = 1.0F;
                } else {
                    f18 = 0.0F;
                }

                float obj10 = runStep191(obj3, str, f18, f2, 16.0F);
                String str2 = ("sortChosen" + i4);
                int i5 = ((AccountScreen)obj3).count24;
                float f19;
                if (i4 == i5) {
                    f19 = 1.0F;
                } else {
                    f19 = 0.0F;
                }

                float obj11;
                label104: {
                    obj11 = runStep191(obj3, str2, f19, f2, 14.0F);
                    int i6 = obj10 != 0.01F ? (!Float.isNaN(obj10) && !Float.isNaN(0.01F) ? Float.compare(obj10, 0.01F) : -1) : 0;
                    if (i6 <= 0) {
                        int obj12 = obj11 != 0.01F ? (!Float.isNaN(obj11) && !Float.isNaN(0.01F) ? Float.compare(obj11, 0.01F) : -1) : 0;
                        if (obj12 <= 0) {
                            break label104;
                        }
                    }

                    Object obj13 = state26;
                    float f20 = f7 + 4.0F;
                    float f21 = 192.0F;
                    float f22 = 0.05F * obj10;
                    float f23 = 0.07F * obj11;
                    int i7 = calcNum154(f22 + f23);
                    ((GuiShapeRenderer)obj13).render191((GuiGraphicsExtractor)obj4, f20, f13, f21, 32.0F, 8.0F, i7);
                }

                int obj14 = obj11 != 0.5F ? (!Float.isNaN(obj11) && !Float.isNaN(0.5F) ? Float.compare(obj11, 0.5F) : -1) : 0;
                Face face;
                if (obj14 > 0) {
                    face = UiDrawing.face16;
                } else {
                    face = UiDrawing.face15;
                }

                Object obj15 = labelArray2[i4];
                float f24 = f7 + 14.0F;
                float f25 = f13 + 16.0F;
                int i8 = MenuTheme.sub();
                int i9 = UiDrawing.computeIndex47();
                float f26 = Math.max(obj10, obj11);
                int i10 = UiDrawing.mix(i8, i9, f26);
                UiDrawing.text((GuiGraphicsExtractor)obj4, face, (String)obj15, f24, f25, 12.0F, i10);
                int i11 = obj11 != 0.01F ? (!Float.isNaN(obj11) && !Float.isNaN(0.01F) ? Float.compare(obj11, 0.01F) : -1) : 0;
                if (i11 > 0) {
                    float obj16 = f7 + 200.0F - 26.0F;
                    float f27 = f13 + 10.0F;
                    int i12 = calcNum154(obj11);
                    UiDrawing.icon((GuiGraphicsExtractor)obj4, "check", obj16, f27, 12.0F, i12);
                }

                i4++;
            }
        }

    }

    public static void execStep348(Object obj, Object obj2, float f, long l) {
        Object obj3 = obj;
        Object obj4 = obj2;
        float f2 = f;
        long l2 = l;
        Object obj5 = resolveObject645(obj);
        ArrayList list = new ArrayList((Collection)obj5);
        Object activeResult = AccountManager.activeImpl(((AccountScreen)obj).accountManager1);
        Object obj6 = AccountManager.resolveObject319(((AccountScreen)obj).accountManager1);
        if (((AccountScreen)obj).count23 == 0) {
            Comparator obj7 = Comparator.comparingInt(resolveToIntFunction6((AccountScreen)obj));
            list.sort(obj7);
        }

        float obj8 = (list.size() + 1 + 5 - 1) / 5 * 221.0F - 15.0F;
        ((AccountScreen)obj).ratio45 = obj8;
        execStep200(obj);
        float f3 = ((AccountScreen)obj).ratio39;
        float f4 = ((AccountScreen)obj).ratio40;
        float f5 = MenuTheme.approach(f3, f4, f, 14.0F);
        ((AccountScreen)obj).ratio39 = f5;

        for (Object obj9 : ((AccountScreen)obj).table5.values()) {
            AccountScreen.Card obj10 = (AccountScreen.Card)obj9;
            obj10.enabled17 = false;
        }

        ScreenRectangle obj11;
        boolean flag;
        label360: {
            ((GuiShapeRenderer)state26).render184((GuiGraphicsExtractor)obj2, 468.0F, 286.0F, 984.0F, 702.0F);
            obj11 = ((GuiShapeRenderer)state26).resolveScreenRectangle2();
            float f6 = ((AccountScreen)obj).ratio52;
            int i = f6 != 290.0F ? (!Float.isNaN(f6) && !Float.isNaN(290.0F) ? Float.compare(f6, 290.0F) : -1) : 0;
            if (i >= 0) {
                float obj12 = ((AccountScreen)obj).ratio52;
                int i2 = obj12 != 984.0F ? (!Float.isNaN(obj12) && !Float.isNaN(984.0F) ? Float.compare(obj12, 984.0F) : 1) : 0;
                if (i2 < 0) {
                    flag = true;
                    break label360;
                }
            }

            flag = false;
        }

        int obj13 = 0;

        while (true) {
            int obj14 = list.size();
            if (obj13 >= obj14) {
                Collection obj18 = ((AccountScreen)obj3).table5.values();

                for (Object obj19 : new ArrayList(obj18)) {
                    AccountScreen.Card obj20 = (AccountScreen.Card)obj19;
                    float f13 = obj20.ratio10;
                    boolean flag2 = obj20.enabled17;
                    float f14;
                    if (flag2) {
                        f14 = 1.0F;
                    } else {
                        f14 = 0.0F;
                    }

                    float obj21 = MenuTheme.approach(f13, f14, f2, 16.0F);
                    obj20.ratio10 = obj21;
                    float f15 = obj20.ratio8;
                    float f16 = obj20.ratio9;
                    float f17 = obj20.ratio10;
                    int i3 = f17 != 0.01F ? (!Float.isNaN(f17) && !Float.isNaN(0.01F) ? Float.compare(f17, 0.01F) : 1) : 0;
                    if (i3 >= 0) {
                        float obj22 = f16 + 206.0F;
                        int i4 = obj22 != 286.0F ? (!Float.isNaN(obj22) && !Float.isNaN(286.0F) ? Float.compare(obj22, 286.0F) : 1) : 0;
                        if (i4 >= 0) {
                            int obj23 = f16 != 988.0F ? (!Float.isNaN(f16) && !Float.isNaN(988.0F) ? Float.compare(f16, 988.0F) : -1) : 0;
                            if (obj23 <= 0) {
                                Account obj24 = obj20.account1;
                                String str = ((UUID)Account.resolveObject249(obj24)).toString();
                                boolean equalsResult = Account.equalsImpl(obj24, activeResult);
                                boolean launcherResult = Account.launcherImpl(obj24);
                                boolean flag3 = !launcherResult;
                                boolean flag4 = obj20.enabled17;
                                float f18;
                                if (flag4 && flag) {
                                    String obj25 = ("card:" + str);
                                    f18 = calcScalar15(obj3, obj25, f15, f16, 180.0F, 206.0F, f2);
                                } else {
                                    String obj26 = ("card:" + str);
                                    f18 = runStep191(obj3, obj26, 0.0F, f2, 16.0F);
                                }

                                float obj27 = obj20.ratio11;
                                float f19;
                                if (equalsResult) {
                                    f19 = 1.0F;
                                } else {
                                    f19 = 0.0F;
                                }

                                float obj28 = MenuTheme.approach(obj27, f19, f2, 12.0F);
                                obj20.ratio11 = obj28;
                                float f20 = MenuTheme.smooth(obj20.ratio10);
                                float f21 = ((GuiShapeRenderer)state26).opacity();
                                float f22 = 0.06F * f20;
                                float f23 = 0.94F + f22;
                                Object obj29 = state26;
                                float f24 = f21 * f20;
                                ((GuiShapeRenderer)obj29).draw41(f24);
                                ((GuiGraphicsExtractor)obj4).pose().pushMatrix();
                                Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj4).pose();
                                float f25 = f15 + 90.0F;
                                float f26 = f16 + 103.0F;
                                matrix3x2fStack.translate(f25, f26);
                                ((GuiGraphicsExtractor)obj4).pose().scale(f23, f23);
                                Matrix3x2fStack matrix3x2fStack2 = ((GuiGraphicsExtractor)obj4).pose();
                                float f27 = -f15 - 90.0F;
                                float f28 = -f16 - 103.0F;
                                matrix3x2fStack2.translate(f27, f28);
                                execStep219(obj4, f15, f16, 180.0F, 206.0F, 14.0F);
                                int i5 = f18 != 0.01F ? (!Float.isNaN(f18) && !Float.isNaN(0.01F) ? Float.compare(f18, 0.01F) : -1) : 0;
                                if (i5 > 0) {
                                    Object obj30 = state26;
                                    int i6 = calcNum154(0.035F * f18);
                                    ((GuiShapeRenderer)obj30).render191((GuiGraphicsExtractor)obj4, f15, f16, 180.0F, 206.0F, 14.0F, i6);
                                }

                                float obj31 = obj20.ratio11;
                                int i7 = obj31 != 0.01F ? (!Float.isNaN(obj31) && !Float.isNaN(0.01F) ? Float.compare(obj31, 0.01F) : -1) : 0;
                                if (i7 > 0) {
                                    Object obj32 = state26;
                                    int i8 = UiDrawing.accent();
                                    float f29 = obj20.ratio11;
                                    float f30 = 0.1F * f29;
                                    int i9 = MenuTheme.computeIndex11(i8, f30);
                                    ((GuiShapeRenderer)obj32).render191((GuiGraphicsExtractor)obj4, f15, f16, 180.0F, 206.0F, 14.0F, i9);
                                }

                                if (obj20.enabled17 && !equalsResult) {
                                    Runnable obj33 = resolveRunnable136((AccountScreen)obj3, obj24);
                                    execStep171(obj3, f15, f16, 180.0F, 206.0F, obj33);
                                }

                                float obj34 = f15 + 54.0F;
                                float f31 = f16 + 26.0F - 0.0F;
                                MenuTheme.avatar((GuiGraphicsExtractor)obj4, obj24, obj34, f31, 72.0F, 16.0F);
                                float f32 = obj20.ratio11;
                                int i10 = f32 != 0.01F ? (!Float.isNaN(f32) && !Float.isNaN(0.01F) ? Float.compare(f32, 0.01F) : -1) : 0;
                                if (i10 > 0) {
                                    float obj35 = obj20.ratio11;
                                    float f33 = 18.0F * obj35;
                                    Object obj36 = state26;
                                    float f34 = f15 + 54.0F + 72.0F - f33 + 3.0F;
                                    float f35 = f16 + 26.0F + 72.0F - f33 + 3.0F - 0.0F;
                                    float f36 = f33 / 2.0F;
                                    boolean flag5 = ThemeManager.evalCheck72();
                                    int i11;
                                    if (flag5) {
                                        i11 = -1;
                                    } else {
                                        i11 = -15461078;
                                    }

                                    ((GuiShapeRenderer)obj36).render191((GuiGraphicsExtractor)obj4, f34, f35, f33, f33, f36, i11);
                                    Object obj37 = state26;
                                    float f37 = f15 + 54.0F + 72.0F - f33 + 6.0F;
                                    float f38 = f16 + 26.0F + 72.0F - f33 + 6.0F - 0.0F;
                                    float f39 = f33 - 6.0F;
                                    float f40 = f33 - 6.0F;
                                    float f41 = (f33 - 6.0F) / 2.0F;
                                    ((GuiShapeRenderer)obj37).render191((GuiGraphicsExtractor)obj4, f37, f38, f39, f40, f41, -11870592);
                                }

                                if (flag3) {
                                    boolean obj38 = AccountManager.runStep31(((AccountScreen)obj3).accountManager1, obj24);
                                    float f42;
                                    if (obj38) {
                                        f42 = 1.0F;
                                    } else {
                                        f42 = 0.0F;
                                    }

                                    String obj39 = ("star:" + str);
                                    float f43 = runStep191(obj3, obj39, 0.0F, 0.0F, 1.0F);
                                    float f44 = Math.max(f18, f43);
                                    float f45 = Math.max(f42, f44);
                                    int i12 = f45 != 0.01F ? (!Float.isNaN(f45) && !Float.isNaN(0.01F) ? Float.compare(f45, 0.01F) : -1) : 0;
                                    if (i12 > 0) {
                                        float obj40 = ((GuiShapeRenderer)state26).opacity();
                                        Object obj41 = state26;
                                        float f46 = Math.max(f45, 0.0F);
                                        float f47 = obj40 * f46;
                                        ((GuiShapeRenderer)obj41).draw41(f47);
                                        float f48 = f15 + 180.0F - 34.0F;
                                        float f49 = f16 + 8.0F;
                                        execStep156(obj3, obj4, obj24, f48, f49, f2);
                                        ((GuiShapeRenderer)state26).draw41(obj40);
                                    }
                                }

                                Face obj42 = UiDrawing.face16;
                                Face face = UiDrawing.face16;
                                Object nameResult = Account.nameImpl(obj24);
                                String str2 = UiDrawing.resolveLabel5(face, (String)nameResult, 14.0F, 156.0F);
                                float f50 = f15 + 90.0F;
                                float f51 = f16 + 121.0F;
                                int i13 = UiDrawing.computeIndex47();
                                UiDrawing.measure8((GuiGraphicsExtractor)obj4, obj42, str2, f50, f51, 14.0F, i13);
                                boolean microsoftResult = Account.microsoftImpl(obj24);
                                String str3;
                                if (microsoftResult) {
                                    str3 = "Microsoft";
                                } else if (Account.launcherImpl(obj24)) {
                                    str3 = "Лаунчер";
                                } else {
                                    str3 = "Обычный";
                                }

                                float obj43 = UiDrawing.width(UiDrawing.face15, str3, 10.5F);
                                float f52 = 14.0F + obj43;
                                float f53 = f15 + 90.0F;
                                float f54 = f52 / 2.0F;
                                float f55 = f53 - f54;
                                if (Account.microsoftImpl(obj24)) {
                                    float obj44 = f16 + 141.0F;
                                    microsoftLogoImpl(obj4, f55, obj44, 10.0F);
                                } else {
                                    boolean launcherResult2 = Account.launcherImpl(obj24);
                                    String str4;
                                    if (launcherResult2) {
                                        str4 = "layers";
                                    } else {
                                        str4 = "user";
                                    }

                                    float obj45 = f16 + 141.0F;
                                    int i14 = MenuTheme.sub();
                                    UiDrawing.icon((GuiGraphicsExtractor)obj4, str4, f55, obj45, 10.0F, i14);
                                }

                                Face obj46 = UiDrawing.face15;
                                float f56 = f55 + 14.0F;
                                float f57 = f16 + 146.0F;
                                int i15 = MenuTheme.sub();
                                UiDrawing.text((GuiGraphicsExtractor)obj4, obj46, str3, f56, f57, 10.5F, i15);
                                if (Account.equalsImpl(obj24, obj6)) {
                                    float obj47 = f15 + 90.0F;
                                    float f58 = f16 + 177.0F;
                                    int i16 = UiDrawing.computeIndex47();
                                    execStep258(obj4, obj47, f58, 6.0F, i16, l2);
                                } else if (equalsResult) {
                                    Face obj48 = UiDrawing.face14;
                                    float f59 = f15 + 90.0F;
                                    float f60 = f16 + 177.0F;
                                    int i17 = UiDrawing.accent();
                                    UiDrawing.measure8((GuiGraphicsExtractor)obj4, obj48, "Выбран", f59, f60, 11.0F, i17);
                                } else {
                                    long lastLoginResult = lastLoginImpl(obj24);
                                    String str5 = ("acc.ago." + str);
                                    Face face2 = UiDrawing.face14;
                                    int i18 = Long.compare(lastLoginResult, 0L);
                                    Object obj49;
                                    if (i18 <= 0) {
                                        obj49 = "не использовался";
                                    } else {
                                        obj49 = agoImpl(lastLoginResult, false);
                                    }

                                    float obj50 = f15 + 90.0F;
                                    Face face3 = UiDrawing.face14;
                                    int i19 = Long.compare(lastLoginResult, 0L);
                                    Object obj51;
                                    if (i19 <= 0) {
                                        obj51 = "не использовался";
                                    } else {
                                        obj51 = agoImpl(lastLoginResult, false);
                                    }

                                    float obj52 = UiDrawing.width(face3, (String)obj51, 11.0F) / 2.0F;
                                    float f61 = obj50 - obj52;
                                    float f62 = f16 + 177.0F;
                                    int i20 = MenuTheme.mute();
                                    UiDrawing.measure11((GuiGraphicsExtractor)obj4, str5, face2, (String)obj49, f61, f62, 11.0F, i20);
                                }

                                ((GuiGraphicsExtractor)obj4).pose().popMatrix();
                                ((GuiShapeRenderer)state26).draw41(f21);
                                ((GuiShapeRenderer)state26).draw40(obj11);
                            }
                        }
                    }
                }

                Collection obj53 = ((AccountScreen)obj3).table5.values();
                Predicate pred = resolvePredicate74();
                obj53.removeIf(pred);
                int i21 = list.size();
                float f63 = calcScalar123(obj3, i21);
                float f64 = calcScalar12(obj3, i21);
                float f65 = ((AccountScreen)obj3).ratio39;
                float f66 = f64 - f65;
                if (((AccountScreen)obj3).table6.containsKey("add.x")) {
                    f63 = runStep191(obj3, "add.x", f63, f2, 12.0F);
                }

                ((AccountScreen)obj3).ratio37 = f63;
                Map map2 = ((AccountScreen)obj3).table6;
                Float f67 = ((AccountScreen)obj3).ratio37;
                map2.put("add.x", f67);
                if (((AccountScreen)obj3).table6.containsKey("add.y")) {
                    f66 = runStep191(obj3, "add.y", f66, f2, 12.0F);
                }

                ((AccountScreen)obj3).ratio38 = f66;
                Map map3 = ((AccountScreen)obj3).table6;
                Float f68 = ((AccountScreen)obj3).ratio38;
                map3.put("add.y", f68);
                float f69 = ((AccountScreen)obj3).ratio38 + 206.0F;
                int i22 = f69 != 286.0F ? (!Float.isNaN(f69) && !Float.isNaN(286.0F) ? Float.compare(f69, 286.0F) : -1) : 0;
                if (i22 > 0) {
                    float obj54 = ((AccountScreen)obj3).ratio38;
                    int i23 = obj54 != 988.0F ? (!Float.isNaN(obj54) && !Float.isNaN(988.0F) ? Float.compare(obj54, 988.0F) : 1) : 0;
                    if (i23 < 0) {
                        float obj56;
                        if (flag) {
                            float obj55 = ((AccountScreen)obj3).ratio37;
                            float f70 = ((AccountScreen)obj3).ratio38;
                            obj56 = calcScalar15(obj3, "addTile", obj55, f70, 180.0F, 206.0F, f2);
                        } else {
                            obj56 = runStep191(obj3, "addTile", 0.0F, f2, 16.0F);
                        }

                        boolean obj57 = ((AccountScreen)obj3).enabled21;
                        float f71;
                        if (obj57) {
                            f71 = 1.0F;
                        } else {
                            f71 = 0.0F;
                        }

                        float obj58 = runStep191(obj3, "add.on", f71, f2, 14.0F);
                        float f72 = ((GuiShapeRenderer)state26).opacity();
                        Object obj59 = state26;
                        float f73 = Math.max(obj56, obj58);
                        float f74 = 0.45F * f73;
                        float f75 = 0.55F + f74;
                        float f76 = f72 * f75;
                        ((GuiShapeRenderer)obj59).draw41(f76);
                        float f77 = ((AccountScreen)obj3).ratio37;
                        float f78 = ((AccountScreen)obj3).ratio38;
                        execStep219(obj4, f77, f78, 180.0F, 206.0F, 14.0F);
                        ((GuiShapeRenderer)state26).draw41(f72);
                        Object obj60 = state26;
                        float f79 = ((AccountScreen)obj3).ratio37 + 62.0F;
                        float f80 = ((AccountScreen)obj3).ratio38 + 52.0F;
                        float f81 = 2.0F * obj56;
                        float f82 = f80 - f81;
                        int i24 = UiDrawing.accent();
                        float f83 = 0.08F * obj56;
                        float f84 = 0.16F + f83;
                        int i25 = MenuTheme.computeIndex11(i24, f84);
                        ((GuiShapeRenderer)obj60).render191((GuiGraphicsExtractor)obj4, f79, f82, 56.0F, 56.0F, 16.0F, i25);
                        ((GuiGraphicsExtractor)obj4).pose().pushMatrix();
                        Matrix3x2fStack matrix3x2fStack3 = ((GuiGraphicsExtractor)obj4).pose();
                        float f85 = ((AccountScreen)obj3).ratio37 + 90.0F;
                        float f86 = ((AccountScreen)obj3).ratio38 + 80.0F;
                        float f87 = 2.0F * obj56;
                        float f88 = f86 - f87;
                        matrix3x2fStack3.translate(f85, f88);
                        Matrix3x2fStack matrix3x2fStack4 = ((GuiGraphicsExtractor)obj4).pose();
                        double d = Math.PI / 4;
                        double d2 = obj58;
                        float f89 = (float)(d * d2);
                        matrix3x2fStack4.rotate(f89);
                        float f90 = -7.0F;
                        float f91 = -7.0F;
                        int i26 = UiDrawing.accent();
                        UiDrawing.icon((GuiGraphicsExtractor)obj4, "plus", f90, f91, 14.0F, i26);
                        ((GuiGraphicsExtractor)obj4).pose().popMatrix();
                        Face face4 = UiDrawing.face16;
                        float f92 = ((AccountScreen)obj3).ratio37 + 90.0F;
                        float f93 = ((AccountScreen)obj3).ratio38 + 153.5F;
                        int i27 = UiDrawing.accent();
                        UiDrawing.measure8((GuiGraphicsExtractor)obj4, face4, "Добавить", f92, f93, 13.0F, i27);
                        Face face5 = UiDrawing.face14;
                        float f94 = ((AccountScreen)obj3).ratio37 + 90.0F;
                        float f95 = ((AccountScreen)obj3).ratio38 + 171.0F;
                        int i28 = MenuTheme.mute();
                        UiDrawing.measure8((GuiGraphicsExtractor)obj4, face5, "ник или Microsoft", f94, f95, 10.5F, i28);
                        float f96 = ((AccountScreen)obj3).ratio37;
                        float f97 = ((AccountScreen)obj3).ratio38;
                        Runnable task = resolveRunnable201((AccountScreen)obj3);
                        execStep171(obj3, f96, f97, 180.0F, 206.0F, task);
                    }
                }

                ((GuiShapeRenderer)state26).draw37();
                if (list.isEmpty() && !((List)displayAccounts((AccountScreen)obj3)).isEmpty()) {
                    String obj61;
                    if (((AccountScreen)obj3).count23 == 1 && ((AccountScreen)obj3).menuTextField1.label146.isBlank()) {
                        obj61 = "Нет избранных аккаунтов";
                    } else if (((AccountScreen)obj3).count23 == 2 && ((AccountScreen)obj3).menuTextField1.label146.isBlank()) {
                        obj61 = "Войдите через Microsoft";
                    } else {
                        obj61 = "Ничего не найдено";
                    }

                    ((AccountScreen)obj3).label76 = obj61;
                }

                float obj62 = ((AccountScreen)obj3).ratio49;
                float f98;
                if (list.isEmpty() && !((List)displayAccounts((AccountScreen)obj3)).isEmpty()) {
                    f98 = 1.0F;
                } else {
                    f98 = 0.0F;
                }

                float obj63 = MenuTheme.approach(obj62, f98, f2, 9.0F);
                ((AccountScreen)obj3).ratio49 = obj63;
                float f99 = ((AccountScreen)obj3).ratio49;
                int i29 = f99 != 0.01F ? (!Float.isNaN(f99) && !Float.isNaN(0.01F) ? Float.compare(f99, 0.01F) : -1) : 0;
                if (i29 > 0) {
                    float obj64 = MenuTheme.smooth(((AccountScreen)obj3).ratio49);
                    float f100 = ((GuiShapeRenderer)state26).opacity();
                    Object obj65 = state26;
                    float f101 = f100 * obj64;
                    ((GuiShapeRenderer)obj65).draw41(f101);
                    Face face6 = UiDrawing.face15;
                    String str6 = ((AccountScreen)obj3).label76;
                    int i30 = MenuTheme.sub();
                    UiDrawing.text((GuiGraphicsExtractor)obj4, face6, str6, 687.0F, 401.0F, 14.0F, i30);
                    ((GuiShapeRenderer)state26).draw41(f100);
                }

                float obj66 = ((AccountScreen)obj3).ratio45;
                int i31 = obj66 != 686.0F ? (!Float.isNaN(obj66) && !Float.isNaN(686.0F) ? Float.compare(obj66, 686.0F) : -1) : 0;
                if (i31 > 0) {
                    float obj67 = ((AccountScreen)obj3).ratio45;
                    float f102 = 470596.0F / obj67;
                    float f103 = Math.max(36.0F, f102);
                    float f104 = 686.0F - f103;
                    float f105 = ((AccountScreen)obj3).ratio39;
                    float f106 = f104 * f105;
                    float f107 = ((AccountScreen)obj3).ratio45 - 686.0F;
                    float f108 = f106 / f107;
                    float f109 = 298.0F + f108;
                    Object obj68 = state26;
                    int i32 = UiDrawing.line();
                    ((GuiShapeRenderer)obj68).render191((GuiGraphicsExtractor)obj4, 1452.0F, f109, 3.0F, f103, 1.5F, i32);
                }

                return;
            }

            Object obj15 = list.get(obj13);
            Account account = (Account)obj15;
            float f7 = calcScalar123(obj3, obj13);
            float f8 = calcScalar12(obj3, obj13);
            float f9 = ((AccountScreen)obj3).ratio39;
            float f10 = f8 - f9;
            Map map = ((AccountScreen)obj3).table5;
            Object obj16 = Account.resolveObject249(account);
            Function func = resolveFunction28(account, f10);
            Object obj17 = map.computeIfAbsent(obj16, func);
            AccountScreen.Card card = (AccountScreen.Card)obj17;
            if (Float.isNaN(card.ratio8)) {
                card.ratio8 = f7;
            }

            card.enabled17 = true;
            float f11 = MenuTheme.approach(card.ratio8, f7, f2, 12.0F);
            card.ratio8 = f11;
            float f12 = MenuTheme.approach(card.ratio9, f10, f2, 12.0F);
            card.ratio9 = f12;
            obj13++;
        }
    }

    private void drawFigmaAccounts(GuiGraphicsExtractor graphics, float delta, long now) {
        final int white = 0xFFF7F2F7;
        final int muted = 0x99FFFFFF;
        final int pink = 0xFFFF5AAB;
        FigmaUi.icon(graphics, "accounts", 915, 269, 14, 14, -1);
        UiDrawing.text(graphics, FontRenderer.Face.GOOGLE_SANS_FLEX_MEDIUM, "Accounts", 937, 276, 14, white);
        ((GuiShapeRenderer)state26).render191(graphics, 566.0F, 307.0F, 788.0F, 48.0F, 12.0F, 0x0DFFFFFF);
        this.ratio32 = 566.0F;
        FigmaUi.icon(graphics, "find", 1323, 324, 14, 14, -1);
        this.menuTextField1.enabled45=true;
        this.menuTextField1.enabled44=true;
        this.menuTextField1.label148=null;
        this.menuTextField1.count139 = white;
        this.menuTextField1.count140 = muted;
        this.menuTextField1.ratio182 = 12.0F;
        this.menuTextField1.draw(graphics, 585.0F, 307.0F, 738.0F, 48.0F, delta, now);

        List<Account> accounts = (List<Account>) resolveObject645(this);
        this.accountRow = Math.clamp(this.accountRow, 0, Math.max(0, (accounts.size()+2)/3 - 5));
        int shown = Math.min(15, accounts.size() - this.accountRow * 3);
        for (int index = 0; index < shown; index++) {
            Account account = accounts.get(index + this.accountRow * 3);
            int column = index % 3;
            int row = index / 3;
            float x = 566.0F + column * 268.0F;
            float y = 371.0F + row * 56.0F;
            boolean active = account.equals(this.accountManager1.active());
            ((GuiShapeRenderer)state26).render191(graphics, x, y, 252.0F, 50.0F, 12.0F, active ? 0x24FF63AE : 0x0DFFFFFF);
            if (active) ((GuiShapeRenderer)state26).outline(graphics, x, y, 252.0F, 50.0F, 12.0F, 0xA0FF5AAB, 1.0F);
            MenuTheme.avatar(graphics, account, x + 13.0F, y + 13.0F, 24.0F, 7.0F);
            UiDrawing.text(graphics, FontRenderer.Face.GOOGLE_SANS_FLEX_MEDIUM,
                UiDrawing.resolveLabel5(FontRenderer.Face.GOOGLE_SANS_FLEX_MEDIUM, account.name(), 12.0F, 130.0F),
                x + 51.0F, y + 20.0F, 12.0F, white);
            UiDrawing.text(graphics, FontRenderer.Face.GOOGLE_SANS_FLEX_REGULAR,
                account.launcher() ? "Launcher" : account.microsoft() ? "Microsoft" : "Offline",
                x + 51.0F, y + 34.0F, 10.0F, muted);
            if (!account.launcher()) {
                FigmaUi.icon(graphics, this.accountManager1.check7(account) ? "star" : "empty", x+196,y+18,14,14,-1);
                FigmaUi.icon(graphics, account == pendingDelete ? "cancel" : "trash", x+224,y+18,14,14,-1);
                execStep171(this,x+188,y,28,50,(Runnable) () -> this.accountManager1.check11(account));
                execStep171(this,x+216,y,36,50,(Runnable) () -> {
                    if (pendingDelete == account) {
                        this.accountManager1.remove(account);
                        pendingDelete = null;
                    } else pendingDelete = account;
                });
            }
            execStep171(this, x, y, 188, 50, (Runnable) () -> this.accountManager1.activate(account));
        }
        if (pendingDelete != null) UiDrawing.measure8(graphics, FontRenderer.Face.GOOGLE_SANS_FLEX_REGULAR, "Click again to delete " + pendingDelete.name(), 960,675,13,pink);
        if (shown == 0) UiDrawing.measure8(graphics, FontRenderer.Face.GOOGLE_SANS_FLEX_REGULAR, "No accounts found", 960.0F, 420.0F, 14.0F, muted);

        ((GuiShapeRenderer)state26).render191(graphics, 566.0F, 709.0F, 258.0F, 48.0F, 12.0F, 0x0DFFFFFF);
        UiDrawing.text(graphics, FontRenderer.Face.GOOGLE_SANS_FLEX_REGULAR,
            this.label13.isEmpty() ? "Nickname..." : this.label13 + (this.enabled19 ? "|" : ""), 585.0F, 733.0F, 14.0F,
            this.label13.isEmpty() ? muted : white);
        execStep171(this, 566.0F, 709.0F, 258.0F, 48.0F, (Runnable) () -> {
            execStep716(this, true);
            this.count21 = this.label13.length();
            this.count22 = this.count21;
        });
        this.figmaAccountButton(graphics, 831.0F, 709.0F, 258.0F, "Add account", () -> execStep644(this), false);
        this.figmaAccountButton(graphics, 1095.0F, 709.0F, 258.0F, "Generate", () -> {
            execStep(this);
            execStep179(this, this.labelArray4[0]);
        }, false);
        this.figmaAccountButton(graphics, 566.0F, 763.0F, 391.0F, "Microsoft", this::process18, true);
        this.figmaAccountButton(graphics, 963.0F, 763.0F, 391.0F, this.figmaConfirmClear ? "Confirm clear all" : "Clear all", () -> {
            if (!this.figmaConfirmClear) {
                this.figmaConfirmClear = true;
            } else {
                for (Account account : new ArrayList<Account>((List<Account>) this.accountManager1.accounts())) this.accountManager1.remove(account);
                this.figmaConfirmClear = false;
            }
        }, false);
        FigmaUi.footer(graphics);
        FigmaUi.icon(graphics, "nick", 793,726,14,14,-1);
    }

    private void figmaAccountButton(GuiGraphicsExtractor graphics, float x, float y, float width, String label, Runnable action, boolean accent) {
        FigmaUi.glass(graphics,x,y,width,48,12,accent ? 0x24FF63AE : 0x0DFFFFFF);
        UiDrawing.text(graphics, FontRenderer.Face.GOOGLE_SANS_FLEX_MEDIUM,label,x+19,y+24,14,0xB0FFFFFF);
        String icon = switch(label) {
            case "Microsoft" -> "win";
            case "Generate" -> "refresh";
            case "Add account" -> "add";
            default -> "trash";
        };
        FigmaUi.icon(graphics,icon,x+width-31,y+17,14,14,-1);
        execStep171(this,x,y,width,48,action);
    }

    public static void execStep451(Object obj, Object obj2, float f) {
        Object obj3 = obj;
        Object obj4 = obj2;
        float f2 = f;
        int i = UiDrawing.computeIndex47();
        UiDrawing.icon((GuiGraphicsExtractor)obj2, "moon", 42.0F, 35.0F, 22.0F, i);
        Face face = UiDrawing.face16;
        int i2 = UiDrawing.computeIndex47();
        float f3 = UiDrawing.text((GuiGraphicsExtractor)obj2, face, "Veylance", 72.0F, 46.5F, 19.0F, i2);
        Face face2 = UiDrawing.face18;
        String str = SharedConstants.getCurrentVersion().name();
        float f4 = 72.0F + f3 + 5.0F;
        int i3 = MenuTheme.sub();
        UiDrawing.text((GuiGraphicsExtractor)obj2, face2, str, f4, 47.5F, 10.0F, i3);
    }

    public static void execStep453(Object obj) {
        Object obj2 = obj;

        while (true) {
            int obj3 = ((AccountScreen)obj2).entries9.size();
            int i = ((AccountScreen)obj2).label13.length();
            if (obj3 >= i) {
                while (true) {
                    int obj5 = ((AccountScreen)obj2).entries10.size();
                    int i2 = ((AccountScreen)obj2).label13.length();
                    if (obj5 >= i2) {
                        while (true) {
                            int obj7 = ((AccountScreen)obj2).entries9.size();
                            int i3 = ((AccountScreen)obj2).label13.length();
                            if (obj7 <= i3) {
                                while (true) {
                                    int obj9 = ((AccountScreen)obj2).entries10.size();
                                    int i5 = ((AccountScreen)obj2).label13.length();
                                    if (obj9 <= i5) {
                                        return;
                                    }

                                    List obj10 = ((AccountScreen)obj2).entries10;
                                    int i6 = ((AccountScreen)obj2).entries10.size() - 1;
                                    obj10.remove(i6);
                                }
                            }

                            List obj8 = ((AccountScreen)obj2).entries9;
                            int i4 = ((AccountScreen)obj2).entries9.size() - 1;
                            obj8.remove(i4);
                        }
                    }

                    List obj6 = ((AccountScreen)obj2).entries10;
                    Float f = Float.intBitsToFloat(2143289344);
                    obj6.add(f);
                }
            }

            List obj4 = ((AccountScreen)obj2).entries9;
            Long l = 0L;
            obj4.add(l);
        }
    }

    public static void execStep495(Object obj, Object obj2, float f) {
        Object obj3 = obj;
        int i = ((List)displayAccounts((AccountScreen)obj)).size();
        int i2 = 0;
        int i3 = 0;

        for (Object obj4 : (List)displayAccounts((AccountScreen)obj)) {
            Account obj5 = (Account)obj4;
            if (Account.microsoftImpl(obj5)) {
                i2++;
            }

            if (AccountManager.runStep31(((AccountScreen)obj3).accountManager1, obj5)) {
                i3++;
            }
        }

        Face obj6 = UiDrawing.face16;
        int i4 = UiDrawing.computeIndex47();
        UiDrawing.text((GuiGraphicsExtractor)obj2, obj6, "Аккаунты", 480.0F, 198.5F, 22.0F, i4);
        Face face = UiDrawing.face14;
        Object obj7 = resolveObject634(i, "аккаунт", "аккаунта", "аккаунтов");
        String str;
        if (i3 > 0) {
            str = (" · " + i3 + " в избранном");
        } else {
            str = "";
        }

        String obj8;
        if (i2 > 0) {
            obj8 = (" · " + i2 + " Microsoft");
        } else {
            obj8 = "";
        }

        String obj9 = (i + " " + obj7 + str + obj8 + " · выберите, за кого играть");
        int i5 = MenuTheme.mute();
        UiDrawing.measure11((GuiGraphicsExtractor)obj2, "acc.subtitle", face, obj9, 480.0F, 221.5F, 11.5F, i5);
    }

    public static void execStep651(Object obj, Object obj2, float f, long l) {
        Object obj3 = obj;
        Object obj4 = obj2;
        float f2 = f;
        float f3 = 484.0F;
        int length = Array.getLength(labelArray);
        float[] floats = new float[length];
        int length2 = Array.getLength(labelArray);
        float[] floats2 = new float[length2];
        int i = 0;

        while (true) {
            int length3 = Array.getLength(labelArray);
            if (i >= length3) {
                float obj7 = f3 + 2.0F - 480.0F;
                execStep219(obj2, 480.0F, 242.0F, obj7, 40.0F, 12.0F);
                Map map = ((AccountScreen)obj3).table6;
                int i2 = ((AccountScreen)obj3).count23;
                Float f7 = floats[i2];
                map.putIfAbsent("tabPillX", f7);
                Map map2 = ((AccountScreen)obj3).table6;
                int i3 = ((AccountScreen)obj3).count23;
                Float f8 = floats2[i3];
                map2.putIfAbsent("tabPillW", f8);
                int i4 = ((AccountScreen)obj3).count23;
                float f9 = floats[i4];
                float f10 = runStep191(obj3, "tabPillX", f9, f, 14.0F);
                int i5 = ((AccountScreen)obj3).count23;
                float f11 = floats2[i5];
                float f12 = runStep191(obj3, "tabPillW", f11, f, 14.0F);
                Object obj8 = state26;
                int i6 = MenuTheme.computeIndex11(UiDrawing.accent(), 0.16F);
                ((GuiShapeRenderer)obj8).render191((GuiGraphicsExtractor)obj2, f10, 246.0F, f12, 32.0F, 9.0F, i6);
                int i7 = 0;

                while (true) {
                    int length4 = Array.getLength(labelArray);
                    if (i7 >= length4) {
                        ((AccountScreen)obj3).ratio32 = 1180.0F;
                        boolean flag = ((AccountScreen)obj3).menuTextField1.focused();
                        float f25;
                        if (flag) {
                            f25 = 1.0F;
                        } else {
                            f25 = 0.0F;
                        }

                        float obj11 = runStep191(obj3, "search.focus", f25, f2, 16.0F);
                        float f26 = ((AccountScreen)obj3).ratio32;
                        execStep219(obj4, f26, 242.0F, 260.0F, 40.0F, 12.0F);
                        int i14 = obj11 != 0.01F ? (!Float.isNaN(obj11) && !Float.isNaN(0.01F) ? Float.compare(obj11, 0.01F) : -1) : 0;
                        if (i14 > 0) {
                            Object obj12 = state26;
                            float f27 = ((AccountScreen)obj3).ratio32;
                            int i15 = UiDrawing.accent();
                            float f28 = 0.5F * obj11;
                            int i16 = MenuTheme.computeIndex11(i15, f28);
                            ((GuiShapeRenderer)obj12).outline((GuiGraphicsExtractor)obj4, f27, 242.0F, 260.0F, 40.0F, 12.0F, i16, 1.0F);
                        }

                        float obj13 = ((AccountScreen)obj3).ratio32 + 14.0F;
                        int i17 = MenuTheme.mute();
                        int i18 = UiDrawing.computeIndex47();
                        int i19 = UiDrawing.mix(i17, i18, obj11);
                        UiDrawing.icon((GuiGraphicsExtractor)obj4, "search", obj13, 255.0F, 14.0F, i19);
                        float f29 = UiDrawing.width(UiDrawing.face18, "Ctrl F", 10.0F) + 14.0F;
                        if (((AccountScreen)obj3).menuTextField1.label146.isEmpty()) {
                            Object obj14 = state26;
                            float f30 = ((AccountScreen)obj3).ratio32 + 260.0F - 12.0F - f29;
                            int i20 = calcNum154(0.06F);
                            ((GuiShapeRenderer)obj14).render191((GuiGraphicsExtractor)obj4, f30, 253.0F, f29, 19.0F, 6.0F, i20);
                            Face face3 = UiDrawing.face18;
                            float f31 = ((AccountScreen)obj3).ratio32 + 260.0F - 12.0F;
                            float f32 = f29 / 2.0F;
                            float f33 = f31 - f32;
                            int i21 = MenuTheme.sub();
                            UiDrawing.measure8((GuiGraphicsExtractor)obj4, face3, "Ctrl F", f33, 262.5F, 10.0F, i21);
                        }

                        MenuTextField obj15 = ((AccountScreen)obj3).menuTextField1;
                        obj15.ratio182 = 12.0F;
                        MenuTextField menuTextField = ((AccountScreen)obj3).menuTextField1;
                        int i22 = UiDrawing.computeIndex47();
                        menuTextField.count139 = i22;
                        MenuTextField menuTextField2 = ((AccountScreen)obj3).menuTextField1;
                        int i23 = MenuTheme.mute();
                        menuTextField2.count140 = i23;
                        MenuTextField menuTextField3 = ((AccountScreen)obj3).menuTextField1;
                        int i24 = UiDrawing.computeIndex47();
                        menuTextField3.count141 = i24;
                        MenuTextField menuTextField4 = ((AccountScreen)obj3).menuTextField1;
                        float f34 = ((AccountScreen)obj3).ratio32 + 38.0F;
                        float f35 = 222.0F - f29 - 20.0F;
                        menuTextField4.draw((GuiGraphicsExtractor)obj4, f34, 242.0F, f35, 40.0F, f2, l);
                        String[] strings = labelArray2;
                        int i25 = ((AccountScreen)obj3).count24;
                        Object obj16 = strings[i25];
                        float f36 = UiDrawing.width(UiDrawing.face15, (String)obj16, 12.0F);
                        float f37 = 14.0F + f36 + 8.0F + 12.0F + 12.0F;
                        float f38 = ((AccountScreen)obj3).ratio32 - 10.0F - f37;
                        float f39 = calcScalar15(obj3, "sort", f38, 242.0F, f37, 40.0F, f2);
                        execStep219(obj4, f38, 242.0F, f37, 40.0F, 12.0F);
                        int i26 = f39 != 0.01F ? (!Float.isNaN(f39) && !Float.isNaN(0.01F) ? Float.compare(f39, 0.01F) : -1) : 0;
                        if (i26 > 0) {
                            Object obj17 = state26;
                            int i27 = calcNum154(0.06F * f39);
                            ((GuiShapeRenderer)obj17).render191((GuiGraphicsExtractor)obj4, f38, 242.0F, f37, 40.0F, 12.0F, i27);
                        }

                        Face obj18 = UiDrawing.face15;
                        float f40 = f38 + 14.0F;
                        int i28 = MenuTheme.sub();
                        UiDrawing.text((GuiGraphicsExtractor)obj4, obj18, (String)obj16, f40, 262.0F, 12.0F, i28);
                        boolean flag2 = ((AccountScreen)obj3).enabled18;
                        float f41;
                        if (flag2) {
                            f41 = 1.0F;
                        } else {
                            f41 = 0.0F;
                        }

                        float obj19 = runStep191(obj3, "sortTurn", f41, f2, 14.0F);
                        ((GuiGraphicsExtractor)obj4).pose().pushMatrix();
                        Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj4).pose();
                        float f42 = f38 + f37 - 18.0F;
                        matrix3x2fStack.translate(f42, 262.0F);
                        Matrix3x2fStack matrix3x2fStack2 = ((GuiGraphicsExtractor)obj4).pose();
                        float f43 = (float) Math.PI * obj19;
                        matrix3x2fStack2.rotate(f43);
                        float f44 = -6.0F;
                        float f45 = -6.0F;
                        int i29 = MenuTheme.mute();
                        UiDrawing.icon((GuiGraphicsExtractor)obj4, "chevd", f44, f45, 12.0F, i29);
                        ((GuiGraphicsExtractor)obj4).pose().popMatrix();
                        ((AccountScreen)obj3).ratio26 = f38;
                        ((AccountScreen)obj3).ratio27 = f37;
                        Runnable task2 = resolveRunnable156((AccountScreen)obj3);
                        execStep171(obj3, f38, 242.0F, f37, 40.0F, task2);
                        return;
                    }

                    float obj9 = floats[i7];
                    float f13 = Math.abs(f10 - obj9);
                    float f14 = floats2[i7];
                    float f15 = Math.max(1.0F, f14);
                    float f16 = f13 / f15;
                    float f17 = 1.0F - f16;
                    float f18 = Math.max(0.0F, f17);
                    String str = ("tab" + i7);
                    float f19 = floats[i7];
                    float f20 = floats2[i7];
                    float f21 = calcScalar15(obj3, str, f19, 246.0F, f20, 32.0F, f2);
                    int i8 = f18 != 0.5F ? (!Float.isNaN(f18) && !Float.isNaN(0.5F) ? Float.compare(f18, 0.5F) : -1) : 0;
                    Face face2;
                    if (i8 > 0) {
                        face2 = UiDrawing.face16;
                    } else {
                        face2 = UiDrawing.face15;
                    }

                    Object obj10 = labelArray[i7];
                    float f22 = floats[i7] + 14.0F;
                    int i9 = MenuTheme.sub();
                    int i10 = UiDrawing.computeIndex47();
                    int i11 = UiDrawing.mix(i9, i10, f21);
                    int i12 = UiDrawing.accent();
                    int i13 = UiDrawing.mix(i11, i12, f18);
                    UiDrawing.text((GuiGraphicsExtractor)obj4, face2, (String)obj10, f22, 262.0F, 11.5F, i13);
                    float f23 = floats[i7];
                    float f24 = floats2[i7];
                    Runnable task = resolveRunnable159((AccountScreen)obj3, i7);
                    execStep171(obj3, f23, 246.0F, f24, 32.0F, task);
                    i7++;
                }
            }

            int obj5 = ((AccountScreen)obj3).count23;
            Face face;
            if (i == obj5) {
                face = UiDrawing.face16;
            } else {
                face = UiDrawing.face15;
            }

            Object obj6 = labelArray[i];
            float f4 = UiDrawing.width(face, (String)obj6, 11.5F);
            float f5 = 14.0F + f4 + 14.0F;
            floats2[i] = f5;
            floats[i] = f3;
            float f6 = floats2[i] + 2.0F;
            f3 += f6;
            i++;
        }

    }

    public static void execStep799(Object obj, Object obj2, long l) {
        Object obj3 = AccountManager.resolveObject319(((AccountScreen)obj).accountManager1);
        Object statusResult = AccountManager.statusImpl(((AccountScreen)obj).accountManager1);
        if (obj3 != null || AccountManager.runStep211(((AccountScreen)obj).accountManager1)) {
            long obj4 = AccountManager.runStep334(((AccountScreen)obj).accountManager1);
            float f = (float)(l - obj4) / 1.0E9F;
            float f2;
            if (obj3 != null) {
                f2 = 1.0F;
            } else {
                f2 = MenuTheme.smooth((3.2F - f) / 0.6F);
            }

            if (!((String)statusResult).isEmpty()) {
                int obj5 = f2 != 0.01F ? (!Float.isNaN(f2) && !Float.isNaN(0.01F) ? Float.compare(f2, 0.01F) : 1) : 0;
                if (obj5 > 0) {
                    float obj6 = UiDrawing.width(UiDrawing.face15, (String)statusResult, 12.0F);
                    byte b;
                    if (obj3 != null) {
                        b = 22;
                    } else {
                        b = 0;
                    }

                    float obj7 = b;
                    float f3 = obj6 + obj7 + 28.0F;
                    float f4 = 1440.0F - f3;
                    float f5 = ((GuiShapeRenderer)state26).opacity();
                    Object obj8 = state26;
                    float f6 = f5 * f2;
                    ((GuiShapeRenderer)obj8).draw41(f6);
                    execStep219(obj2, f4, 184.0F, f3, 32.0F, 10.0F);
                    float f7 = f4 + 14.0F;
                    if (obj3 != null) {
                        float obj9 = f7 + 7.0F;
                        float f8 = 200.0F;
                        int i = UiDrawing.computeIndex47();
                        execStep258(obj2, obj9, f8, 6.0F, i, l);
                        f7 += 22.0F;
                    }

                    Face obj10 = UiDrawing.face15;
                    float f9 = 200.0F;
                    int i2;
                    if (obj3 != null) {
                        i2 = UiDrawing.computeIndex47();
                    } else {
                        i2 = -39296;
                    }

                    UiDrawing.text((GuiGraphicsExtractor)obj2, obj10, (String)statusResult, f7, f9, 12.0F, i2);
                    ((GuiShapeRenderer)state26).draw41(f5);
                    return;
                }
            }
        }
    }

    public static void execStep823(Object obj, Object obj2, float f, long l) {
        boolean obj3 = ((AccountScreen)obj).enabled21;
        float f2;
        if (obj3) {
            f2 = 1.0F;
        } else {
            f2 = 0.0F;
        }

        float obj4 = runStep191(obj, "add.open", f2, f, 16.0F);
        int i = obj4 != 0.01F ? (!Float.isNaN(obj4) && !Float.isNaN(0.01F) ? Float.compare(obj4, 0.01F) : 1) : 0;
        if (i < 0) {
            if (((AccountScreen)obj).enabled19 && !((AccountScreen)obj).enabled21) {
                execStep716(obj, false);
            }
        } else {
            float obj5 = MenuTheme.smooth(obj4);
            float f3 = ((GuiShapeRenderer)state26).opacity();
            float f4 = ((AccountScreen)obj).ratio37 + 90.0F;
            float f5 = f4 - 150.0F;
            float f6 = Math.min(1140.0F, f5);
            float f7 = Math.max(480.0F, f6);
            float f8 = ((AccountScreen)obj).ratio38 + 206.0F + 12.0F + 160.0F;
            int i2 = f8 != 1004.0F ? (!Float.isNaN(f8) && !Float.isNaN(1004.0F) ? Float.compare(f8, 1004.0F) : 1) : 0;
            boolean flag = i2 < 0;
            float f9;
            if (flag) {
                f9 = ((AccountScreen)obj).ratio38 + 206.0F + 12.0F;
            } else {
                f9 = ((AccountScreen)obj).ratio38 - 12.0F - 160.0F;
            }

            byte obj6;
            if (flag) {
                obj6 = -6;
            } else {
                obj6 = 6;
            }

            float obj7 = obj6;
            float f10 = 1.0F - obj5;
            float f11 = obj7 * f10;
            float f12 = f9 + f11;
            ((AccountScreen)obj).ratio33 = f7;
            ((AccountScreen)obj).ratio34 = f12;
            Object obj8 = state26;
            float f13 = f3 * obj5;
            ((GuiShapeRenderer)obj8).draw41(f13);
            boolean flag2 = ThemeManager.evalCheck72();
            int i3;
            if (flag2) {
                i3 = -1;
            } else {
                i3 = -15263198;
            }

            ((GuiGraphicsExtractor)obj2).pose().pushMatrix();
            Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj2).pose();
            float f14;
            if (flag) {
                f14 = f12;
            } else {
                f14 = f12 + 160.0F;
            }

            matrix3x2fStack.translate(f4, f14);
            Matrix3x2fStack matrix3x2fStack2 = ((GuiGraphicsExtractor)obj2).pose();
            float f15 = (float) (Math.PI / 4);
            matrix3x2fStack2.rotate(f15);
            Object obj9 = state26;
            float f16 = -6.0F;
            float f17 = -6.0F;
            ((GuiShapeRenderer)obj9).render191((GuiGraphicsExtractor)obj2, f16, f17, 12.0F, 12.0F, 2.0F, i3);
            ((GuiGraphicsExtractor)obj2).pose().popMatrix();
            ((GuiShapeRenderer)state26).render191((GuiGraphicsExtractor)obj2, f7, f12, 300.0F, 160.0F, 12.0F, i3);
            Object obj10 = state26;
            float f18 = f4 - 8.0F;
            float f19;
            if (flag) {
                f19 = f12 + 1.0F;
            } else {
                f19 = f12 + 160.0F - 3.0F;
            }

            ((GuiShapeRenderer)obj10).render191((GuiGraphicsExtractor)obj2, f18, f19, 16.0F, 2.0F, 0.0F, i3);
            Face face = UiDrawing.face16;
            float f20 = f7 + 14.0F;
            float f21 = f12 + 20.0F;
            int i4 = UiDrawing.computeIndex47();
            UiDrawing.text((GuiGraphicsExtractor)obj2, face, "Новый аккаунт", f20, f21, 12.5F, i4);
            Object obj11 = state26;
            float f22 = f7 + 14.0F;
            float f23 = f12 + 38.0F;
            int i5 = calcNum154(0.04F);
            ((GuiShapeRenderer)obj11).render191((GuiGraphicsExtractor)obj2, f22, f23, 272.0F, 30.0F, 8.0F, i5);
            Object obj12 = state26;
            float f24 = f7 + 17.0F;
            float f25 = f12 + 41.0F;
            int i6 = MenuTheme.computeIndex11(UiDrawing.accent(), 0.16F);
            ((GuiShapeRenderer)obj12).render191((GuiGraphicsExtractor)obj2, f24, f25, 133.0F, 24.0F, 6.0F, i6);
            Face face2 = UiDrawing.face16;
            float f26 = f7 + 17.0F + 66.5F;
            float f27 = f12 + 53.0F;
            int i7 = UiDrawing.accent();
            UiDrawing.measure8((GuiGraphicsExtractor)obj2, face2, "Обычный", f26, f27, 11.5F, i7);
            float f28 = f7 + 150.0F;
            float f29 = f12 + 41.0F;
            float f30 = calcScalar15(obj, "pop.ms", f28, f29, 133.0F, 24.0F, f);
            int i8 = f30 != 0.01F ? (!Float.isNaN(f30) && !Float.isNaN(0.01F) ? Float.compare(f30, 0.01F) : -1) : 0;
            if (i8 > 0) {
                Object obj13 = state26;
                float f31 = f12 + 41.0F;
                int i9 = calcNum154(0.06F * f30);
                ((GuiShapeRenderer)obj13).render191((GuiGraphicsExtractor)obj2, f28, f31, 133.0F, 24.0F, 6.0F, i9);
            }

            float obj14 = UiDrawing.width(UiDrawing.face15, "Microsoft", 11.5F);
            float f32 = 17.0F + obj14;
            float f33 = (133.0F - f32) / 2.0F;
            float f34 = f28 + f33;
            float f35 = f12 + 47.5F;
            microsoftLogoImpl(obj2, f34, f35, 11.0F);
            Face face3 = UiDrawing.face15;
            float f36 = f34 + 17.0F;
            float f37 = f12 + 53.0F;
            int i10 = MenuTheme.sub();
            int i11 = UiDrawing.computeIndex47();
            int i12 = UiDrawing.mix(i10, i11, f30);
            UiDrawing.text((GuiGraphicsExtractor)obj2, face3, "Microsoft", f36, f37, 11.5F, i12);
            float f38 = f12 + 41.0F;
            Runnable task = resolveRunnable203((AccountScreen)obj);
            execStep171(obj, f28, f38, 133.0F, 24.0F, task);
            float f39 = f7 + 14.0F;
            ((AccountScreen)obj).ratio35 = f39;
            float f40 = f12 + 78.0F;
            ((AccountScreen)obj).ratio36 = f40;
            float f41 = ((AccountScreen)obj).ratio35;
            float f42 = ((AccountScreen)obj).ratio36;
            execStep435(obj, obj2, f41, f42, 230.0F, 34.0F, f, l);
            String str = ((AccountScreen)obj).label13.strip();
            boolean flag3;
            if (!str.isEmpty() && !AccountManager.check12(str)) {
                flag3 = true;
            } else {
                flag3 = false;
            }

            Face obj15 = UiDrawing.face18;
            String str2;
            if (flag3) {
                str2 = "A–Z 0–9 _";
            } else {
                str2 = ((((AccountScreen)obj).label13.length()) + "/16");
            }

            f33 = ((AccountScreen)obj).ratio35 + 230.0F - 10.0F;
            f34 = ((AccountScreen)obj).ratio36 + 17.5F;
            int i13;
            if (flag3) {
                i13 = MenuTheme.computeIndex11(16737920, 0.9F);
            } else {
                i13 = MenuTheme.mute();
            }

            UiDrawing.measure10((GuiGraphicsExtractor)obj2, obj15, str2, f33, f34, 10.0F, i13);
            float f43 = f7 + 252.0F;
            f36 = f12 + 78.0F;
            f37 = calcScalar15(obj, "pop.dice", f43, f36, 34.0F, 34.0F, f);
            Object obj16 = state26;
            float f44 = f12 + 78.0F;
            float f45 = 0.06F * f37;
            int i14 = calcNum154(0.06F + f45);
            ((GuiShapeRenderer)obj16).render191((GuiGraphicsExtractor)obj2, f43, f44, 34.0F, 34.0F, 8.0F, i14);
            float f46 = (float)Math.ceil(((AccountScreen)obj).ratio43 - 0.25F);
            f39 = MenuTheme.approach(((AccountScreen)obj).ratio43, f46, f, 9.0F);
            ((AccountScreen)obj).ratio43 = f39;
            ((GuiGraphicsExtractor)obj2).pose().pushMatrix();
            Matrix3x2fStack matrix3x2fStack3 = ((GuiGraphicsExtractor)obj2).pose();
            f41 = f43 + 17.0F;
            f42 = f12 + 95.0F;
            matrix3x2fStack3.translate(f41, f42);
            Matrix3x2fStack matrix3x2fStack4 = ((GuiGraphicsExtractor)obj2).pose();
            double d = ((AccountScreen)obj).ratio43;
            double pi = Math.PI;
            float f47 = (float)(d * pi * 2.0);
            matrix3x2fStack4.rotate(f47);
            float f48 = -7.0F;
            float f49 = -7.0F;
            int i15 = MenuTheme.sub();
            int i16 = UiDrawing.computeIndex47();
            int i17 = UiDrawing.mix(i15, i16, f37);
            UiDrawing.icon((GuiGraphicsExtractor)obj2, "dice", f48, f49, 14.0F, i17);
            ((GuiGraphicsExtractor)obj2).pose().popMatrix();
            float f50 = f12 + 78.0F;
            Runnable task2 = resolveRunnable33((AccountScreen)obj);
            execStep171(obj, f43, f50, 34.0F, 34.0F, task2);
            float f51 = f7 + 14.0F;
            float f52 = f12 + 120.0F;
            float f53 = calcScalar15(obj, "pop.add", f51, f52, 272.0F, 28.0F, f);
            float f54 = MenuTheme.approach(((AccountScreen)obj).ratio50, 0.0F, f, 7.0F);
            ((AccountScreen)obj).ratio50 = f54;
            double d2 = ((AccountScreen)obj).ratio50;
            double pi2 = Math.PI;
            float f55 = (float)Math.sin(d2 * pi2);
            float f56 = 0.04F * f55;
            float f57 = 1.0F - f56;
            ((GuiGraphicsExtractor)obj2).pose().pushMatrix();
            Matrix3x2fStack matrix3x2fStack5 = ((GuiGraphicsExtractor)obj2).pose();
            float f58 = f7 + 150.0F;
            float f59 = f12 + 134.0F;
            matrix3x2fStack5.translate(f58, f59);
            ((GuiGraphicsExtractor)obj2).pose().scale(f57, f57);
            Matrix3x2fStack matrix3x2fStack6 = ((GuiGraphicsExtractor)obj2).pose();
            float f60 = -f7 - 150.0F;
            float f61 = -f12 - 134.0F;
            matrix3x2fStack6.translate(f60, f61);
            Object obj17 = state26;
            float f62 = f7 + 14.0F;
            float f63 = f12 + 120.0F;
            int i18 = UiDrawing.computeIndex30(f53);
            ((GuiShapeRenderer)obj17).render191((GuiGraphicsExtractor)obj2, f62, f63, 272.0F, 28.0F, 8.0F, i18);
            Face face4 = UiDrawing.face16;
            float f64 = f7 + 150.0F;
            float f65 = f12 + 134.0F;
            int i19 = UiDrawing.computeIndex36();
            UiDrawing.measure8((GuiGraphicsExtractor)obj2, face4, "Добавить", f64, f65, 11.5F, i19);
            ((GuiGraphicsExtractor)obj2).pose().popMatrix();
            float f66 = f7 + 14.0F;
            float f67 = f12 + 120.0F;
            Runnable task3 = resolveRunnable62((AccountScreen)obj);
            execStep171(obj, f66, f67, 272.0F, 28.0F, task3);
            ((GuiShapeRenderer)state26).draw41(f3);
        }
    }

    public static void execStep831(Object obj, Object obj2, float f, float f2, float f3, long l) {
        if (((AccountScreen)obj).state31 != null) {
            Object obj3 = ((AccountScreen)obj).state31;
            ((AccountScreen)obj).state32 = obj3;
        }

        Object obj4 = ((AccountScreen)obj).state32;
        Object obj5;
        if (obj4 == null) {
            obj5 = Stage.DONE;
        } else {
            obj5 = MicrosoftSignInSession.stageImpl(obj4);
        }

        Stage done = Stage.DONE;
        boolean flag = obj5 == done && obj4 != null;
        float f4 = ((AccountScreen)obj).ratio55;
        float f5;
        if (flag) {
            f5 = 1.0F;
        } else {
            f5 = 0.0F;
        }

        float obj6 = MenuTheme.approach(f4, f5, f3, 9.0F);
        ((AccountScreen)obj).ratio55 = obj6;
        float f6 = MenuTheme.smooth(((AccountScreen)obj).ratio55);
        float f7 = calcScalar103(600.0F, 480.0F, f6);
        float f8 = calcScalar103(443.0F, 325.0F, f6);
        float f9 = MenuTheme.smooth(((AccountScreen)obj).ratio44);
        float f10 = ((GuiShapeRenderer)state26).opacity();
        ((AccountScreen)obj).entries12.clear();
        Object obj7 = state26;
        float f11 = f10 * f9;
        ((GuiShapeRenderer)obj7).draw41(f11);
        Object obj8 = state26;
        float f12 = -200.0F;
        float f13 = -200.0F;
        int i = MenuTheme.computeIndex11(UiDrawing.computeIndex50(), 0.4F);
        ((GuiShapeRenderer)obj8).render191((GuiGraphicsExtractor)obj2, f12, f13, 2320.0F, 1480.0F, 0.0F, i);
        ((GuiShapeRenderer)state26).draw41(f10);
        float f14 = f7 * 0.5F;
        float f15 = 960.0F - f14;
        float f16 = f8 * 0.5F;
        float f17 = 540.0F - f16;
        float f18 = 0.1F * f9;
        float f19 = 0.9F + f18;
        ((GuiGraphicsExtractor)obj2).pose().pushMatrix();
        Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj2).pose();
        float f20 = (1.0F - f9) * 18.0F;
        float f21 = 540.0F + f20;
        matrix3x2fStack.translate(960.0F, f21);
        ((GuiGraphicsExtractor)obj2).pose().scale(f19, f19);
        Matrix3x2fStack matrix3x2fStack2 = ((GuiGraphicsExtractor)obj2).pose();
        float f22 = -960.0F;
        float f23 = -540.0F;
        matrix3x2fStack2.translate(f22, f23);
        Object obj9 = state26;
        float f24 = f10 * f9;
        ((GuiShapeRenderer)obj9).draw41(f24);
        execStep314(obj2, f15, f17, f7, f8, 18.0F);
        Object obj10 = state26;
        int i2 = UiDrawing.line();
        ((GuiShapeRenderer)obj10).outline((GuiGraphicsExtractor)obj2, f15, f17, f7, f8, 18.0F, i2, 1.0F);
        ((GuiShapeRenderer)state26).draw41(f10);
        float f25 = MenuTheme.smooth((((AccountScreen)obj).ratio44 - 0.25F) / 0.75F);
        int i3 = f25 != 0.01F ? (!Float.isNaN(f25) && !Float.isNaN(0.01F) ? Float.compare(f25, 0.01F) : 1) : 0;
        if (i3 <= 0) {
            ((GuiGraphicsExtractor)obj2).pose().popMatrix();
        } else {
            ((GuiShapeRenderer)state26).render184((GuiGraphicsExtractor)obj2, f15, f17, f7, f8);
            int i4 = f6 != 0.99F ? (!Float.isNaN(f6) && !Float.isNaN(0.99F) ? Float.compare(f6, 0.99F) : 1) : 0;
            if (i4 < 0) {
                Object obj11 = state26;
                float f26 = f10 * f25;
                float f27 = 1.0F - f6;
                float f28 = f26 * f27;
                ((GuiShapeRenderer)obj11).draw41(f28);
                int i5 = f6 != 0.5F ? (!Float.isNaN(f6) && !Float.isNaN(0.5F) ? Float.compare(f6, 0.5F) : 1) : 0;
                boolean flag2 = i5 < 0;
                execStep392(obj, obj2, obj4, obj5, f15, f17, f, f2, f3, l, flag2);
            }

            int obj12 = f6 != 0.01F ? (!Float.isNaN(f6) && !Float.isNaN(0.01F) ? Float.compare(f6, 0.01F) : -1) : 0;
            if (obj12 > 0) {
                Object obj13 = state26;
                float f29 = f10 * f25 * f6;
                ((GuiShapeRenderer)obj13).draw41(f29);
                int i6 = f6 != 0.5F ? (!Float.isNaN(f6) && !Float.isNaN(0.5F) ? Float.compare(f6, 0.5F) : -1) : 0;
                boolean flag3 = i6 > 0;
                execStep75(obj, obj2, f15, f17, f, f2, f3, flag3);
            }

            Object obj14 = state26;
            float f30 = f10 * f25;
            ((GuiShapeRenderer)obj14).draw41(f30);
            float f31 = f17 + f8 - 3.0F;
            UiDrawing.render38((GuiGraphicsExtractor)obj2, 938.0F, f31, 44.0F, 2.0F, 1.0F);
            ((GuiShapeRenderer)state26).draw41(f10);
            ((GuiShapeRenderer)state26).draw37();
            ((GuiGraphicsExtractor)obj2).pose().popMatrix();
        }
    }

    public static float calcScalar128(Object obj) {
        return ((AccountScreen)obj).ratio35 + 12.0F;
    }

    public static float calcScalar143(Object obj) {
        return 1.0F;
    }

    public static float calcScalar12(Object obj, int i) {
        float obj2 = i / 5 * 221.0F;
        return 298.0F + obj2;
    }

    public static void execStep75(Object obj, Object obj2, float f, float f2, float f3, float f4, float f5, boolean flag) {
        boolean obj3 = flag;
        Object activeResult = AccountManager.activeImpl(((AccountScreen)obj).accountManager1);
        float f6 = MenuTheme.smooth(((AccountScreen)obj).ratio55);
        float f7 = 0.15F * f6;
        float f8 = 0.85F + f7;
        float f9 = 76.0F * f8;
        float f10 = f9 * 0.5F;
        float f11 = 960.0F - f10;
        float f12 = f2 + 28.0F;
        float f13 = (76.0F - f9) * 0.5F;
        float f14 = f12 + f13;
        if (ThemeManager.INSTANCE.glow()) {
            Object obj4 = state26;
            float f15 = f11 - 14.0F;
            float f16 = f14 - 6.0F;
            float f17 = f9 + 28.0F;
            float f18 = f9 + 28.0F;
            int i = MenuTheme.computeIndex11(UiDrawing.accent(), 0.3F);
            ((GuiShapeRenderer)obj4).render186((GuiGraphicsExtractor)obj2, f15, f16, f17, f18, 24.0F, i, 3);
        }

        if (activeResult != null) {
            MenuTheme.avatar((GuiGraphicsExtractor)obj2, (Account)activeResult, f11, f14, f9, 16.0F);
        }

        float obj5 = MenuTheme.smooth((((AccountScreen)obj).ratio55 - 0.4F) / 0.6F);
        float f19 = 24.0F * obj5;
        int i2 = f19 != 0.5F ? (!Float.isNaN(f19) && !Float.isNaN(0.5F) ? Float.compare(f19, 0.5F) : -1) : 0;
        if (i2 > 0) {
            Object obj6 = state26;
            float f20 = f19 * 0.5F;
            float f21 = 998.0F - f20 - 3.0F;
            float f22 = f2 + 28.0F + 70.0F;
            float f23 = f19 * 0.5F;
            float f24 = f22 - f23 - 3.0F;
            float f25 = f19 + 6.0F;
            float f26 = f19 + 6.0F;
            float f27 = (f19 + 6.0F) * 0.5F;
            ((GuiShapeRenderer)obj6).render191((GuiGraphicsExtractor)obj2, f21, f24, f25, f26, f27, -16052972);
            Object obj7 = state26;
            float f28 = f19 * 0.5F;
            float f29 = 998.0F - f28;
            float f30 = f2 + 28.0F + 70.0F;
            float f31 = f19 * 0.5F;
            float f32 = f30 - f31;
            float f33 = f19 * 0.5F;
            int i3 = UiDrawing.computeIndex29();
            ((GuiShapeRenderer)obj7).render191((GuiGraphicsExtractor)obj2, f29, f32, f19, f19, f33, i3);
            int i4 = f19 != 16.0F ? (!Float.isNaN(f19) && !Float.isNaN(16.0F) ? Float.compare(f19, 16.0F) : -1) : 0;
            if (i4 > 0) {
                float obj8 = f2 + 28.0F + 70.0F - 6.5F;
                UiDrawing.icon((GuiGraphicsExtractor)obj2, "check", 991.5F, obj8, 13.0F, -16052972);
            }
        }

        Object obj9;
        if (activeResult == null) {
            obj9 = "";
        } else {
            obj9 = Account.nameImpl(activeResult);
        }

        float obj10 = UiDrawing.width(UiDrawing.face16, "Добро пожаловать, ", 18.0F);
        float f34 = UiDrawing.width(UiDrawing.face17, (String)obj9, 18.0F);
        float f35 = (obj10 + f34) * 0.5F;
        float f36 = 960.0F - f35;
        float f37 = f2 + 28.0F + 76.0F + 16.0F + 11.5F;
        Face face = UiDrawing.face16;
        int i5 = UiDrawing.white(0.95F);
        UiDrawing.text((GuiGraphicsExtractor)obj2, face, "Добро пожаловать, ", f36, f37, 18.0F, i5);
        Face face2 = UiDrawing.face17;
        float f38 = f36 + obj10;
        int i6 = UiDrawing.accent();
        UiDrawing.text((GuiGraphicsExtractor)obj2, face2, (String)obj9, f38, f37, 18.0F, i6);
        float f39 = UiDrawing.width(UiDrawing.face15, "Microsoft · Minecraft: Java Edition", 11.5F);
        float f40 = (17.0F + f39) * 0.5F;
        float f41 = 960.0F - f40;
        float f42 = f37 + 11.5F + 4.0F + 7.5F;
        float f43 = f42 - 5.5F;
        microsoftLogoImpl(obj2, f41, f43, 11.0F);
        Face face3 = UiDrawing.face15;
        float f44 = f41 + 17.0F;
        int i7 = UiDrawing.white(0.5F);
        UiDrawing.text((GuiGraphicsExtractor)obj2, face3, "Microsoft · Minecraft: Java Edition", f44, f42, 11.5F, i7);
        float f45 = f42 + 7.5F + 16.0F;
        float f46 = f + 22.0F;
        float f47 = 436.0F;
        execStep197(obj, obj2, f46, f45, f47, 4, 0L, 1.0F);
        float f48 = f45 + 40.0F + 16.0F + 7.0F;
        float f49 = UiDrawing.width(UiDrawing.face15, "Сессия сохранена", 10.5F);
        float f50 = UiDrawing.width(UiDrawing.face15, "Токен обновится сам", 10.5F);
        float f51 = (16.0F + f49 + 16.0F + 16.0F + f50) * 0.5F;
        float f52 = 960.0F - f51;
        float f53 = f48 - 5.5F;
        int i8 = UiDrawing.white(0.45F);
        UiDrawing.icon((GuiGraphicsExtractor)obj2, "shield", f52, f53, 11.0F, i8);
        Face face4 = UiDrawing.face15;
        float f54 = f52 + 16.0F;
        int i9 = UiDrawing.white(0.45F);
        UiDrawing.text((GuiGraphicsExtractor)obj2, face4, "Сессия сохранена", f54, f48, 10.5F, i9);
        float f55 = f52 + 16.0F + f49 + 16.0F;
        float f56 = f48 - 5.5F;
        int i10 = UiDrawing.white(0.45F);
        UiDrawing.icon((GuiGraphicsExtractor)obj2, "refresh", f55, f56, 11.0F, i10);
        Face face5 = UiDrawing.face15;
        float f57 = f52 + 16.0F + f49 + 32.0F;
        int i11 = UiDrawing.white(0.45F);
        UiDrawing.text((GuiGraphicsExtractor)obj2, face5, "Токен обновится сам", f57, f48, 10.5F, i11);
        float f58 = f48 + 7.0F + 16.0F;
        float f59 = 214.0F;
        float f61;
        if (obj3) {
            float obj11 = f + 22.0F;
            boolean flag2 = MenuTheme.inside(f3, f4, obj11, f58, f59, 38.0F);
            float f60;
            if (flag2) {
                f60 = 1.0F;
            } else {
                f60 = 0.0F;
            }

            f61 = runStep191(obj, "ms.play", f60, f5, 16.0F);
        } else {
            f61 = 0.0F;
        }

        if (ThemeManager.INSTANCE.glow()) {
            Object obj12 = state26;
            float f62 = f + 16.0F;
            float f63 = f58 - 6.0F;
            float f64 = f59 + 12.0F;
            int i12 = UiDrawing.accent();
            float f65 = 0.15F * f61;
            float f66 = 0.35F + f65;
            int i13 = MenuTheme.computeIndex11(i12, f66);
            ((GuiShapeRenderer)obj12).render186((GuiGraphicsExtractor)obj2, f62, f63, f64, 50.0F, 10.0F, i13, 3);
        }

        float obj13 = f + 22.0F;
        UiDrawing.measure6((GuiGraphicsExtractor)obj2, obj13, f58, 38.0F, "play", "Играть", 1, f59, f61, 12.0F);
        float f68;
        if (obj3) {
            float obj14 = f + 22.0F + f59 + 8.0F;
            boolean flag3 = MenuTheme.inside(f3, f4, obj14, f58, f59, 38.0F);
            float f67;
            if (flag3) {
                f67 = 1.0F;
            } else {
                f67 = 0.0F;
            }

            f68 = runStep191(obj, "ms.back", f67, f5, 16.0F);
        } else {
            f68 = 0.0F;
        }

        float obj15 = f + 22.0F + f59 + 8.0F;
        UiDrawing.measure6((GuiGraphicsExtractor)obj2, obj15, f58, 38.0F, "users", "К аккаунтам", 0, f59, f68, 12.0F);
        if (obj3) {
            float obj16 = f + 22.0F;
            Runnable task = resolveRunnable4((AccountScreen)obj);
            execStep291(obj, obj16, f58, f59, 38.0F, task);
            float f69 = f + 22.0F + f59 + 8.0F;
            Runnable task2 = resolveRunnable107((AccountScreen)obj);
            execStep291(obj, f69, f58, f59, 38.0F, task2);
        }
    }

    public static float calcScalar15(Object obj, Object obj2, float f, float f2, float f3, float f4, float f5) {
        if (!((AccountScreen)obj).enabled22 && !((AccountScreen)obj).enabled18) {
            float obj3 = ((AccountScreen)obj).ratio51;
            float f6 = ((AccountScreen)obj).ratio52;
            if (MenuTheme.inside(obj3, f6, f, f2, f3, f4)) {
                float obj4 = 1.0F;
                return runStep191(obj, obj2, obj4, f5, 16.0F);
            }
        }

        float obj4 = 0.0F;
        return runStep191(obj, obj2, obj4, f5, 16.0F);
    }

    public static void execStep156(Object obj, Object obj2, Object obj3, float f, float f2, float f3) {
        String obj4 = ((UUID)Account.resolveObject249(obj3)).toString();
        boolean flag = AccountManager.runStep31(((AccountScreen)obj).accountManager1, obj3);
        String str = ("star:" + obj4);
        float f4 = calcScalar15(obj, str, f, f2, 26.0F, 26.0F, f3);
        Map map = ((AccountScreen)obj).table6;
        String str2 = ("fav:" + obj4);
        float f5;
        if (flag) {
            f5 = 1.0F;
        } else {
            f5 = 0.0F;
        }

        Float obj5 = f5;
        map.putIfAbsent(str2, obj5);
        String str3 = ("fav:" + obj4);
        float f6;
        if (flag) {
            f6 = 1.0F;
        } else {
            f6 = 0.0F;
        }

        float obj6 = runStep191(obj, str3, f6, f3, 7.0F);
        float f7 = f + 13.0F;
        float f8 = f2 + 13.0F;
        float f9 = ((GuiShapeRenderer)state26).opacity();
        int i = f4 != 0.01F ? (!Float.isNaN(f4) && !Float.isNaN(0.01F) ? Float.compare(f4, 0.01F) : -1) : 0;
        if (i > 0) {
            Object obj7 = state26;
            int i2 = calcNum154(0.08F * f4);
            ((GuiShapeRenderer)obj7).render191((GuiGraphicsExtractor)obj2, f, f2, 26.0F, 26.0F, 7.0F, i2);
        }

        int obj8 = obj6 != 0.98F ? (!Float.isNaN(obj6) && !Float.isNaN(0.98F) ? Float.compare(obj6, 0.98F) : 1) : 0;
        if (obj8 < 0) {
            Object obj9 = state26;
            float f10 = 1.0F - obj6;
            float f11 = f9 * f10;
            ((GuiShapeRenderer)obj9).draw41(f11);
            float f12 = 0.45F * obj6;
            float f13 = 1.0F - f12;
            float f14 = 16.0F * f13;
            int i3 = MenuTheme.mute();
            int i4 = UiDrawing.computeIndex47();
            int i5 = UiDrawing.mix(i3, i4, f4);
            UiDrawing.render37((GuiGraphicsExtractor)obj2, "staro", f7, f8, f14, i5);
        }

        int obj10 = obj6 != 0.02F ? (!Float.isNaN(obj6) && !Float.isNaN(0.02F) ? Float.compare(obj6, 0.02F) : -1) : 0;
        if (obj10 > 0) {
            float obj11 = calcScalar82(obj6);
            float f15 = 0.55F * obj11;
            float f16 = 0.45F + f15;
            Object obj12 = state26;
            float f17 = obj6 * 1.6F;
            float f18 = Math.min(1.0F, f17);
            float f19 = f9 * f18;
            ((GuiShapeRenderer)obj12).draw41(f19);
            float f20 = 16.0F * f16;
            int i6 = UiDrawing.computeIndex47();
            UiDrawing.render37((GuiGraphicsExtractor)obj2, "star", f7, f8, f20, i6);
            if (flag) {
                int obj13 = obj6 != 0.97F ? (!Float.isNaN(obj6) && !Float.isNaN(0.97F) ? Float.compare(obj6, 0.97F) : 1) : 0;
                if (obj13 < 0) {
                    float obj14 = 9.0F * obj6;
                    float f21 = 7.0F + obj14;
                    Object obj15 = state26;
                    float f22 = 1.0F - obj6;
                    float f23 = f9 * f22 * 0.6F;
                    ((GuiShapeRenderer)obj15).draw41(f23);
                    Object obj16 = state26;
                    float f24 = f7 - f21;
                    float f25 = f8 - f21;
                    float f26 = f21 * 2.0F;
                    float f27 = f21 * 2.0F;
                    int i7 = UiDrawing.computeIndex47();
                    ((GuiShapeRenderer)obj16).outline((GuiGraphicsExtractor)obj2, f24, f25, f26, f27, f21, i7, 1.5F);
                }
            }
        }

        ((GuiShapeRenderer)state26).draw41(f9);
        Runnable task = resolveRunnable189((AccountScreen)obj, (Account)obj3);
        execStep171(obj, f, f2, 26.0F, 26.0F, task);
    }

    public static void execStep171(Object obj, float f, float f2, float f3, float f4, Object obj2) {
        List obj3 = ((AccountScreen)obj).entries7;
        AccountScreen.Region region = new AccountScreen.Region(f, f2, f3, f4, (Runnable)obj2);
        obj3.add(region);
    }

    public static void execStep219(Object obj, float f, float f2, float f3, float f4, float f5) {
        int obj2 = calcNum92();
        MenuTheme.frostedGlass((GuiGraphicsExtractor)obj, f, f2, f3, f4, f5, obj2, -1, false);
    }

    public static void execStep258(Object obj, float f, float f2, float f3, int i, long l) {
        Object obj2 = obj;
        float f4 = f;
        float f5 = f2;
        float f6 = f3;
        int i2 = i;
        float f7 = (float)l / 1.0E9F * 1.4F;

        for (int i3 = 0; i3 < 8; i3++) {
            double obj3 = i3 / 8.0;
            double pi = Math.PI;
            double d = obj3 * pi * 2.0;
            double d2 = f7;
            double d3 = i3 / 8.0;
            float f8 = (float)(((d2 - d3) % 1.0 + 1.0) % 1.0);
            float f9 = f6 * 0.42F;
            Object obj4 = state26;
            float f10 = (float)Math.cos(d) * f6;
            float f11 = f4 + f10;
            float f12 = f9 / 2.0F;
            float f13 = f11 - f12;
            float f14 = (float)Math.sin(d) * f6;
            float f15 = f5 + f14;
            float f16 = f9 / 2.0F;
            float f17 = f15 - f16;
            float f18 = 1.0F - f8;
            float f19 = 0.75F * f18;
            float f20 = 0.25F + f19;
            int i4 = MenuTheme.computeIndex11(i2, f20);
            ((GuiShapeRenderer)obj4).dot((GuiGraphicsExtractor)obj2, f13, f17, f9, i4);
        }
    }

    public static void execStep314(Object obj, float f, float f2, float f3, float f4, float f5) {
        int obj2 = MenuTheme.calcNum141();
        MenuTheme.frostedGlass((GuiGraphicsExtractor)obj, f, f2, f3, f4, f5, obj2, -1, false);
        Object obj3 = state26;
        int i = UiDrawing.line();
        ((GuiShapeRenderer)obj3).outline((GuiGraphicsExtractor)obj, f, f2, f3, f4, f5, i, 1.0F);
    }

    public static void execStep392(
        Object obj, Object obj2, Object obj3, Object obj4, float f, float f2, float f3, float f4, float f5, long l, boolean flag
    ) {
        Object obj5 = obj;
        Object obj6 = obj2;
        float f6 = f5;
        boolean flag2 = flag;
        int i = UiDrawing.accent();
        float f7 = f + 22.0F;
        Object obj7 = state26;
        float f8 = f2 + 20.0F;
        int i2 = UiDrawing.white(0.06F);
        ((GuiShapeRenderer)obj7).render191((GuiGraphicsExtractor)obj2, f7, f8, 42.0F, 42.0F, 10.0F, i2);
        Object obj8 = state26;
        float f9 = f2 + 20.0F;
        int i3 = UiDrawing.white(0.08F);
        ((GuiShapeRenderer)obj8).outline((GuiGraphicsExtractor)obj2, f7, f9, 42.0F, 42.0F, 10.0F, i3, 1.0F);
        float f10 = f7 + 12.0F;
        float f11 = f2 + 32.0F;
        microsoftLogoImpl(obj2, f10, f11, 18.0F);
        Face face = UiDrawing.face16;
        float f12 = f7 + 54.0F;
        float f13 = f2 + 31.0F;
        int i4 = UiDrawing.white(0.97F);
        UiDrawing.text((GuiGraphicsExtractor)obj2, face, "Вход через Microsoft", f12, f13, 17.0F, i4);
        Face face2 = UiDrawing.face15;
        float f14 = f7 + 54.0F;
        float f15 = f2 + 51.0F;
        int i5 = UiDrawing.white(0.45F);
        UiDrawing.text((GuiGraphicsExtractor)obj2, face2, "Лицензионный аккаунт Minecraft: Java Edition", f14, f15, 11.0F, i5);
        float f16 = f + 600.0F - 22.0F - 30.0F;
        float f18;
        if (flag2) {
            float obj9 = f2 + 26.0F;
            boolean flag3 = MenuTheme.inside(f3, f4, f16, obj9, 30.0F, 30.0F);
            float f17;
            if (flag3) {
                f17 = 1.0F;
            } else {
                f17 = 0.0F;
            }

            f18 = runStep191(obj, "ms.close", f17, f5, 16.0F);
        } else {
            f18 = 0.0F;
        }

        Object obj10 = state26;
        float f19 = f2 + 26.0F;
        float f20 = 0.06F * f18;
        int i6 = UiDrawing.white(0.05F + f20);
        ((GuiShapeRenderer)obj10).render191((GuiGraphicsExtractor)obj2, f16, f19, 30.0F, 30.0F, 8.0F, i6);
        float f21 = f16 + 8.5F;
        float f22 = f2 + 34.5F;
        int i7 = UiDrawing.mix(UiDrawing.white(0.6F), -1, f18);
        UiDrawing.icon((GuiGraphicsExtractor)obj2, "x", f21, f22, 13.0F, i7);
        if (flag2) {
            float obj11 = f2 + 26.0F;
            Runnable task = resolveRunnable252((AccountScreen)obj);
            execStep291(obj, f16, obj11, 30.0F, 30.0F, task);
        }

        float obj12 = f2 + 80.0F;
        float f23 = 370.0F;
        float f24 = obj12 + 9.0F;
        execStep308(obj, obj2, "1", "Откройте страницу на любом устройстве", f7, f24);
        float f26;
        if (flag2) {
            float obj13 = obj12 + 26.0F;
            boolean flag4 = MenuTheme.inside(f3, f4, f7, obj13, f23, 36.0F);
            float f25;
            if (flag4) {
                f25 = 1.0F;
            } else {
                f25 = 0.0F;
            }

            f26 = runStep191(obj, "ms.link", f25, f5, 16.0F);
        } else {
            f26 = 0.0F;
        }

        Object obj14 = state26;
        float f27 = obj12 + 26.0F;
        float f28 = 0.03F * f26;
        int i8 = UiDrawing.white(0.04F + f28);
        ((GuiShapeRenderer)obj14).render191((GuiGraphicsExtractor)obj2, f7, f27, f23, 36.0F, 8.0F, i8);
        Object obj15 = state26;
        float f29 = obj12 + 26.0F;
        int i9 = UiDrawing.white(0.08F);
        int i10 = MenuTheme.computeIndex11(i, 0.5F);
        int i11 = MenuTheme.mix(i9, i10, f26);
        ((GuiShapeRenderer)obj15).outline((GuiGraphicsExtractor)obj2, f7, f29, f23, 36.0F, 8.0F, i11, 1.0F);
        Face face3 = UiDrawing.face16;
        float f30 = f7 + 12.0F;
        float f31 = obj12 + 44.0F;
        UiDrawing.text((GuiGraphicsExtractor)obj2, face3, "microsoft.com/link", f30, f31, 13.0F, i);
        float f32 = f7 + f23 - 10.0F - 13.0F;
        float f33 = obj12 + 37.5F;
        float f34 = 0.4F * f26;
        int i12 = UiDrawing.white(0.5F + f34);
        UiDrawing.icon((GuiGraphicsExtractor)obj2, "link", f32, f33, 13.0F, i12);
        if (flag2 && obj3 != null) {
            float obj16 = obj12 + 26.0F;
            Objects.requireNonNull(obj3);
            Runnable task2 = resolveRunnable52((MicrosoftSignInSession)obj3);
            execStep291(obj, f7, obj16, f23, 36.0F, task2);
        }

        float obj17 = obj12 + 76.0F;
        float f35 = obj17 + 9.0F;
        execStep308(obj, obj2, "2", "Введите код", f7, f35);
        Object obj18;
        if (obj3 == null) {
            obj18 = "";
        } else {
            obj18 = MicrosoftSignInSession.userCodeImpl(obj3);
        }

        float obj19 = obj17 + 26.0F;
        if (((String)obj18).isEmpty()) {
            float obj20 = f7 + 22.0F;
            float f36 = obj19 + 22.0F;
            int i13 = UiDrawing.white(0.8F);
            execStep258(obj2, obj20, f36, 9.0F, i13, l);
            Face face4 = UiDrawing.face15;
            Stage failed = Stage.FAILED;
            String str;
            if (obj4 == failed) {
                str = "Код не получен";
            } else {
                str = "Получаем код…";
            }

            float obj21 = f7 + 42.0F;
            float f37 = obj19 + 22.0F;
            int i14 = UiDrawing.white(0.5F);
            UiDrawing.text((GuiGraphicsExtractor)obj2, face4, str, obj21, f37, 12.0F, i14);
        } else {
            float obj22 = f7;
            int i15 = 0;

            while (true) {
                int obj23 = ((String)obj18).length();
                if (i15 >= obj23) {
                    break;
                }

                char obj24 = ((String)obj18).charAt(i15);
                if (obj24 == '-') {
                    Object obj25 = state26;
                    float f38 = obj19 + 21.0F;
                    int i16 = UiDrawing.white(0.35F);
                    ((GuiShapeRenderer)obj25).render191((GuiGraphicsExtractor)obj6, obj22, f38, 8.0F, 2.0F, 1.0F, i16);
                    obj22 += 13.0F;
                } else {
                    String obj26 = ("ms.char" + i15);
                    float f39 = i15 * 0.6F;
                    float f40 = 10.0F - f39;
                    float f41 = MenuTheme.smooth(runStep191(obj5, obj26, 1.0F, f6, f40));
                    Object obj27 = state26;
                    float f42 = 0.08F * f41;
                    int i17 = MenuTheme.computeIndex11(i, f42);
                    ((GuiShapeRenderer)obj27).render191((GuiGraphicsExtractor)obj6, obj22, obj19, 34.0F, 44.0F, 7.0F, i17);
                    Object obj28 = state26;
                    float f43 = 0.3F * f41;
                    int i18 = MenuTheme.computeIndex11(i, f43);
                    ((GuiShapeRenderer)obj28).outline((GuiGraphicsExtractor)obj6, obj22, obj19, 34.0F, 44.0F, 7.0F, i18, 1.0F);
                    float f44 = ((GuiShapeRenderer)state26).opacity();
                    Object obj29 = state26;
                    float f45 = f44 * f41;
                    ((GuiShapeRenderer)obj29).draw41(f45);
                    Face face5 = UiDrawing.face17;
                    String str2 = String.valueOf(obj24);
                    float f46 = obj22 + 17.0F;
                    float f47 = obj19 + 22.0F;
                    float f48 = (1.0F - f41) * 8.0F;
                    float f49 = f47 - f48;
                    int i19 = UiDrawing.white(0.97F);
                    UiDrawing.measure8((GuiGraphicsExtractor)obj6, face5, str2, f46, f49, 20.0F, i19);
                    ((GuiShapeRenderer)state26).draw41(f44);
                    obj22 += 39.0F;
                    if (((String)obj18).length() == 8 && i15 == 3 && ((String)obj18).indexOf(45) < 0) {
                        Object obj30 = state26;
                        float f50 = obj19 + 21.0F;
                        int i20 = UiDrawing.white(0.35F);
                        ((GuiShapeRenderer)obj30).render191((GuiGraphicsExtractor)obj6, obj22, f50, 8.0F, 2.0F, 1.0F, i20);
                        obj22 += 13.0F;
                    }
                }

                i15++;
            }
        }

        float obj31 = obj19 + 44.0F + 8.0F + 7.0F;
        long l2;
        if (obj3 == null) {
            l2 = -1L;
        } else {
            l2 = MicrosoftSignInSession.remainingImpl(obj3);
        }

        if (Long.compare(l2, 0L) >= 0) {
            float obj32 = obj31 - 5.5F;
            int i21 = UiDrawing.white(0.4F);
            UiDrawing.icon((GuiGraphicsExtractor)obj6, "timer", f7, obj32, 11.0F, i21);
            Face face6 = UiDrawing.face15;
            float f51 = f7 + 17.0F;
            int i22 = UiDrawing.white(0.4F);
            float f52 = UiDrawing.text((GuiGraphicsExtractor)obj6, face6, "Код действует ещё ", f51, obj31, 11.0F, i22);
            long l3 = l2 / 1000L;
            Face face7 = UiDrawing.face16;
            Locale root = Locale.ROOT;
            Object[] args = new Object[2];
            Long l4 = l3 / 60L;
            args[0] = l4;
            Long l5 = l3 % 60L;
            args[1] = l5;
            String str3 = String.format(root, "%d:%02d", args);
            float f53 = f7 + 17.0F + f52;
            int i23 = UiDrawing.white(0.8F);
            UiDrawing.text((GuiGraphicsExtractor)obj6, face7, str3, f53, obj31, 11.0F, i23);
        }

        float obj33 = obj31 + 7.0F + 14.0F;
        float f54 = f23 - 8.0F;
        float f55 = UiDrawing.width(UiDrawing.face15, "Скопировать", 12.0F);
        float f56 = 48.0F + f55;
        float f57 = f54 - f56;
        Stage failed2 = Stage.FAILED;
        boolean flag5 = obj4 == failed2;
        float f59;
        if (flag2) {
            boolean obj34 = MenuTheme.inside(f3, f4, f7, obj33, f57, 38.0F);
            float f58;
            if (obj34) {
                f58 = 1.0F;
            } else {
                f58 = 0.0F;
            }

            f59 = runStep191(obj5, "ms.main", f58, f6, 16.0F);
        } else {
            f59 = 0.0F;
        }

        if (ThemeManager.INSTANCE.glow()) {
            Object obj35 = state26;
            float f60 = f7 - 6.0F;
            float f61 = obj33 - 6.0F;
            float f62 = f57 + 12.0F;
            float f63 = 0.15F * f59;
            float f64 = 0.35F + f63;
            int i24 = MenuTheme.computeIndex11(i, f64);
            ((GuiShapeRenderer)obj35).render186((GuiGraphicsExtractor)obj6, f60, f61, f62, 50.0F, 10.0F, i24, 3);
        }

        String obj36;
        if (flag5) {
            obj36 = "refresh";
        } else {
            obj36 = "link";
        }

        String obj37;
        if (flag5) {
            obj37 = "Повторить";
        } else {
            obj37 = "Открыть в браузере";
        }

        UiDrawing.measure6((GuiGraphicsExtractor)obj6, f7, obj33, 38.0F, obj36, obj37, 1, f57, f59, 12.0F);
        if (flag2) {
            Runnable obj38;
            if (flag5) {
                obj38 = resolveRunnable27((AccountScreen)obj5);
            } else {
                obj38 = resolveRunnable23((MicrosoftSignInSession)obj3);
            }

            execStep291(obj5, f7, obj33, f57, 38.0F, obj38);
        }

        float obj39 = f7 + f57 + 8.0F;
        float f65 = f23 - f57 - 8.0F;
        float f67;
        if (flag2) {
            boolean obj40 = MenuTheme.inside(f3, f4, obj39, obj33, f65, 38.0F);
            float f66;
            if (obj40) {
                f66 = 1.0F;
            } else {
                f66 = 0.0F;
            }

            f67 = runStep191(obj5, "ms.copy", f66, f6, 16.0F);
        } else {
            f67 = 0.0F;
        }

        UiDrawing.measure6((GuiGraphicsExtractor)obj6, obj39, obj33, 38.0F, "copy", "Скопировать", 0, f65, f67, 12.0F);
        if (flag2 && obj3 != null) {
            Objects.requireNonNull(obj3);
            Runnable task3 = resolveRunnable247((MicrosoftSignInSession)obj3);
            execStep291(obj5, obj39, obj33, f65, 38.0F, task3);
        }

        float obj41 = f + 600.0F - 22.0F - 166.0F;
        Object obj42 = state26;
        int i25 = UiDrawing.white(0.04F);
        ((GuiShapeRenderer)obj42).render191((GuiGraphicsExtractor)obj6, obj41, obj12, 166.0F, 184.0F, 12.0F, i25);
        Object obj43 = state26;
        int i26 = UiDrawing.white(0.07F);
        ((GuiShapeRenderer)obj43).outline((GuiGraphicsExtractor)obj6, obj41, obj12, 166.0F, 184.0F, 12.0F, i26, 1.0F);
        Object obj44;
        if (obj3 == null) {
            obj44 = "";
        } else {
            obj44 = MicrosoftSignInSession.linkImpl(obj3);
        }

        String obj45 = ((AccountScreen)obj5).label92;
        if (!((String)obj44).equals(obj45)) {
            ((AccountScreen)obj5).label92 = (String)obj44;
            boolean empty = ((String)obj44).isEmpty();
            boolean[][] flags;
            if (empty) {
                flags = null;
            } else {
                flags = ClientSupport20.encode((String)obj44);
            }

            ((AccountScreen)obj5).enabledArray = flags;
        }

        float obj46 = obj41 + 13.0F;
        float f68 = obj12 + 12.0F;
        ((GuiShapeRenderer)state26).render191((GuiGraphicsExtractor)obj6, obj46, f68, 140.0F, 140.0F, 8.0F, -1);
        if (((AccountScreen)obj5).enabledArray != null) {
            int length = Array.getLength(((AccountScreen)obj5).enabledArray);
            float f69 = 128.0F;
            float f70 = length;
            float f71 = f69 / f70;
            float f72 = obj46 + 6.0F;
            float f73 = f68 + 6.0F;

            for (int i27 = 0; i27 < length; i27++) {
                for (int i28 = 0; i28 < length; i28++) {
                    if (((boolean[])((Object[])((AccountScreen)obj5).enabledArray)[i27])[i28]) {
                        Object obj47 = state26;
                        float f74 = i28 * f71;
                        float f75 = f72 + f74;
                        float f76 = i27 * f71;
                        float f77 = f73 + f76;
                        float f78 = f71 + 0.15F;
                        float f79 = f71 + 0.15F;
                        ((GuiShapeRenderer)obj47).render191((GuiGraphicsExtractor)obj6, f75, f77, f78, f79, 0.0F, -16052972);
                    }
                }
            }

            Object obj48 = state26;
            float f80 = 70.0F;
            float f81 = obj46 + f80 - 15.0F;
            float f82 = 70.0F;
            float f83 = f68 + f82 - 15.0F;
            ((GuiShapeRenderer)obj48).render191((GuiGraphicsExtractor)obj6, f81, f83, 30.0F, 30.0F, 6.0F, -16052972);
            float f84 = 70.0F;
            float f85 = obj46 + f84 - 7.0F;
            float f86 = 70.0F;
            float f87 = f68 + f86 - 7.0F;
            microsoftLogoImpl(obj6, f85, f87, 14.0F);
        } else {
            float obj49 = 70.0F;
            float f88 = obj46 + obj49;
            float f89 = 70.0F;
            float f90 = f68 + f89;
            execStep258(obj6, f88, f90, 12.0F, -16052972, l);
        }

        Face obj50 = UiDrawing.face15;
        float f91 = obj41 + 83.0F;
        float f92 = obj12 + 12.0F + 140.0F + 8.0F + 7.0F;
        int i29 = UiDrawing.white(0.45F);
        UiDrawing.measure8((GuiGraphicsExtractor)obj6, obj50, "или с телефона", f91, f92, 10.5F, i29);
        float f93 = obj12 + 220.0F + 18.0F + 7.5F;
        int[] caseBySignInStage = AccountSignInStageSwitch.CASE_BY_SIGN_IN_STAGE;
        int i30 = ((Stage)obj4).ordinal();
        int i31 = caseBySignInStage[i30];
        Object obj51;
        switch (i31) {
            case 1:
                obj51 = "Получаем код входа…";
                break;
            case 2:
                obj51 = "Ожидаем подтверждения в браузере…";
                break;
            case 3:
                obj51 = "Входим в Minecraft…";
                break;
            case 4:
                if (obj3 == null) {
                    obj51 = "";
                } else {
                    obj51 = MicrosoftSignInSession.messageImpl(obj3);
                }
                break;
            default:
                obj51 = "";
        }

        if (flag5) {
            i = UiDrawing.computeIndex25();
        }

        float obj52;
        if (flag5) {
            obj52 = 1.0F;
        } else {
            float obj53 = (float)Math.sin(l / 1.0E9 * 4.0);
            float f94 = 0.45F * obj53;
            obj52 = 0.55F + f94;
        }

        if (ThemeManager.INSTANCE.glow() && !flag5) {
            Object obj54 = state26;
            float f95 = f7 - 4.0F;
            float f96 = f93 - 7.5F;
            float f97 = 0.4F * obj52;
            int i32 = MenuTheme.computeIndex11(i, f97);
            ((GuiShapeRenderer)obj54).render186((GuiGraphicsExtractor)obj6, f95, f96, 15.0F, 15.0F, 7.0F, i32, 3);
        }

        Object obj55 = state26;
        float f98 = f93 - 3.5F;
        int i33 = MenuTheme.computeIndex11(i, obj52);
        ((GuiShapeRenderer)obj55).render191((GuiGraphicsExtractor)obj6, f7, f98, 7.0F, 7.0F, 3.5F, i33);
        Face face8 = UiDrawing.face15;
        Face face9 = UiDrawing.face15;
        float f99 = 540.0F;
        String str4 = UiDrawing.resolveLabel5(face9, (String)obj51, 11.5F, f99);
        float f100 = f7 + 15.0F;
        int i34;
        if (flag5) {
            i34 = MenuTheme.computeIndex11(UiDrawing.computeIndex25(), 0.9F);
        } else {
            i34 = UiDrawing.white(0.7F);
        }

        UiDrawing.text((GuiGraphicsExtractor)obj6, face8, str4, f100, f93, 11.5F, i34);
        int i35;
        if (flag5) {
            i35 = -1;
        } else {
            int obj56 = MicrosoftAuthentication.progress;
            int i36 = Math.min(4, obj56);
            i35 = Math.max(0, i36);
        }

        label173: {
            Stage requesting = Stage.REQUESTING;
            if (obj4 != requesting) {
                Stage waiting = Stage.WAITING;
                if (obj4 != waiting) {
                    break label173;
                }
            }

            i35 = 0;
        }

        float obj57 = f93 + 7.5F + 15.0F;
        float f101 = 556.0F;
        execStep197(obj5, obj6, f7, obj57, f101, i35, l, f6);
        float f102 = f93 + 7.5F + 15.0F + 40.0F + 18.0F + 7.0F;
        float f103 = f102 - 6.0F;
        int i37 = UiDrawing.computeIndex29();
        UiDrawing.icon((GuiGraphicsExtractor)obj6, "shield", f7, f103, 12.0F, i37);
        Face face10 = UiDrawing.face15;
        float f104 = f7 + 19.0F;
        int i38 = UiDrawing.white(0.4F);
        UiDrawing.text(
            (GuiGraphicsExtractor)obj6, face10, "Veylance не видит твой пароль — вход происходит на сайте Microsoft", f104, f102, 10.5F, i38
        );

    }

    public static void execStep435(Object obj, Object obj2, float f, float f2, float f3, float f4, float f5, long l) {
        Object obj3 = obj;
        Object obj4 = obj2;
        float f6 = f5;
        long l2 = l;
        float f7 = calcScalar128(obj);
        float f8 = ((AccountScreen)obj).ratio42;
        boolean flag = ((AccountScreen)obj).enabled19;
        float f9;
        if (flag) {
            f9 = 1.0F;
        } else {
            f9 = 0.0F;
        }

        float obj5 = MenuTheme.approach(f8, f9, f5, 16.0F);
        ((AccountScreen)obj).ratio42 = obj5;
        Object obj6 = state26;
        int i = calcNum154(0.04F);
        ((GuiShapeRenderer)obj6).render191((GuiGraphicsExtractor)obj2, f, f2, f3, f4, 8.0F, i);
        float f10 = ((AccountScreen)obj).ratio42;
        int i2 = f10 != 0.01F ? (!Float.isNaN(f10) && !Float.isNaN(0.01F) ? Float.compare(f10, 0.01F) : -1) : 0;
        if (i2 > 0) {
            Object obj7 = state26;
            int i3 = UiDrawing.accent();
            float f11 = ((AccountScreen)obj).ratio42;
            float f12 = 0.5F * f11;
            int i4 = MenuTheme.computeIndex11(i3, f12);
            ((GuiShapeRenderer)obj7).outline((GuiGraphicsExtractor)obj2, f, f2, f3, f4, 8.0F, i4, 1.0F);
        }

        ScreenRectangle obj8 = ((GuiShapeRenderer)state26).resolveScreenRectangle2();
        Object obj9 = state26;
        float f13 = f7 - 2.0F;
        float f14 = f2 + 4.0F;
        float f15 = f3 - 12.0F - 44.0F;
        float f16 = f4 - 8.0F;
        ((GuiShapeRenderer)obj9).render185((GuiGraphicsExtractor)obj2, f13, f14, f15, f16);
        float f17 = f4 * 0.5F;
        float f18 = f2 + f17 + 4.5F;
        float f19 = ((GuiShapeRenderer)state26).opacity();
        boolean empty = ((AccountScreen)obj).label67.isEmpty();
        float f20;
        if (empty) {
            f20 = 1.0F;
        } else {
            long obj10 = ((AccountScreen)obj).stamp6;
            float f21 = (float)(l - obj10) / 3.8E8F;
            f20 = Math.min(1.0F, f21);
        }

        int obj11 = f20 != 1.0F ? (!Float.isNaN(f20) && !Float.isNaN(1.0F) ? Float.compare(f20, 1.0F) : -1) : 0;
        if (obj11 >= 0) {
            ((AccountScreen)obj).label67 = "";
        }

        float obj12 = ((AccountScreen)obj).ratio48;
        float f22;
        if (((AccountScreen)obj).label13.isEmpty() && ((AccountScreen)obj).label67.isEmpty()) {
            f22 = 1.0F;
        } else {
            f22 = 0.0F;
        }

        float obj13 = MenuTheme.approach(obj12, f22, f5, 12.0F);
        ((AccountScreen)obj).ratio48 = obj13;
        float f23 = ((AccountScreen)obj).ratio48;
        int i5 = f23 != 0.01F ? (!Float.isNaN(f23) && !Float.isNaN(0.01F) ? Float.compare(f23, 0.01F) : -1) : 0;
        if (i5 > 0) {
            Object obj14 = state26;
            float f24 = ((AccountScreen)obj).ratio48;
            float f25 = f19 * f24;
            ((GuiShapeRenderer)obj14).draw41(f25);
            Face face = UiDrawing.face14;
            float f26 = ((AccountScreen)obj).ratio48;
            float f27 = (1.0F - f26) * 12.0F;
            float f28 = f7 + f27;
            int i6 = MenuTheme.mute();
            MenuTheme.text((GuiGraphicsExtractor)obj2, face, "Введите ник", f28, f18, 12.5F, i6);
            ((GuiShapeRenderer)state26).draw41(f19);
        }

        if (!((AccountScreen)obj).label67.isEmpty()) {
            float obj15 = MenuTheme.smooth(f20);
            Object obj16 = state26;
            float f29 = 1.0F - obj15;
            float f30 = f19 * f29;
            ((GuiShapeRenderer)obj16).draw41(f30);
            Face face2 = UiDrawing.face15;
            String str = ((AccountScreen)obj).label67;
            float f31 = 14.0F * obj15;
            float f32 = f18 - f31;
            int i7 = UiDrawing.computeIndex47();
            MenuTheme.text((GuiGraphicsExtractor)obj2, face2, str, f7, f32, 12.5F, i7);
            ((GuiShapeRenderer)state26).draw41(f19);
        }

        int obj17 = ((AccountScreen)obj).count21;
        int i8 = ((AccountScreen)obj).count22;
        if (obj17 != i8 && ((AccountScreen)obj).enabled19) {
            String obj18 = ((AccountScreen)obj).label13;
            int i9 = ((AccountScreen)obj).count21;
            int i10 = ((AccountScreen)obj).count22;
            int i11 = Math.min(i9, i10);
            float f33 = calcScalar18(obj18.substring(0, i11));
            String str2 = ((AccountScreen)obj).label13;
            int i12 = ((AccountScreen)obj).count21;
            int i13 = ((AccountScreen)obj).count22;
            int i14 = Math.max(i12, i13);
            float f34 = calcScalar18(str2.substring(0, i14));
            Object obj19 = state26;
            float f35 = f7 + f33;
            float f36 = f4 * 0.5F;
            float f37 = f2 + f36 - 9.0F;
            float f38 = f34 - f33;
            int i15 = calcNum154(0.2F);
            ((GuiShapeRenderer)obj19).render191((GuiGraphicsExtractor)obj2, f35, f37, f38, 18.0F, 3.0F, i15);
        }

        execStep453(obj);
        List list = ((AccountScreen)obj).entries11;
        Predicate pred = resolvePredicate56(l);
        list.removeIf(pred);

        for (Object obj20 : ((AccountScreen)obj).entries11) {
            AccountScreen.Ghost obj21 = (AccountScreen.Ghost)obj20;
            long birthResult = AccountScreen.Ghost.birthImpl(obj21);
            float f39 = MenuTheme.smooth((float)(l2 - birthResult) / 2.0E8F);
            Object obj22 = state26;
            float f40 = 1.0F - f39;
            float f41 = f19 * f40;
            ((GuiShapeRenderer)obj22).draw41(f41);
            Face face3 = UiDrawing.face15;
            Object textResult = AccountScreen.Ghost.textImpl(obj21);
            float f42 = AccountScreen.Ghost.runStep15(obj21);
            float f43 = 8.0F * f39;
            float f44 = f18 + f43;
            int i16 = UiDrawing.computeIndex47();
            int i17 = MenuTheme.mute();
            int i18 = UiDrawing.mix(i16, i17, f39);
            MenuTheme.text((GuiGraphicsExtractor)obj4, face3, (String)textResult, f42, f44, 12.5F, i18);
            ((GuiShapeRenderer)state26).draw41(f19);
        }

        int obj23 = 0;

        while (true) {
            int obj24 = ((AccountScreen)obj3).label13.length();
            if (obj23 >= obj24) {
                String obj31 = ((AccountScreen)obj3).label13;
                int i23 = ((AccountScreen)obj3).count21;
                float f52 = calcScalar18(obj31.substring(0, i23));
                float f53 = f7 + f52;
                float f54 = ((AccountScreen)obj3).ratio47;
                int i24 = f54 != 0.0F ? (!Float.isNaN(f54) && !Float.isNaN(0.0F) ? Float.compare(f54, 0.0F) : 1) : 0;
                if (i24 >= 0) {
                    f53 = MenuTheme.approach(((AccountScreen)obj3).ratio47, f53, f6, 28.0F);
                }

                ((AccountScreen)obj3).ratio47 = f53;
                if (((AccountScreen)obj3).enabled19) {
                    double obj32 = l2 / 1.0E9;
                    double pi = Math.PI;
                    float f55 = (float)Math.cos(obj32 * pi * 2.0 / 1.1);
                    float f56 = 0.45F * f55;
                    float f57 = 0.55F + f56;
                    Object obj33 = state26;
                    float f58 = ((AccountScreen)obj3).ratio47 + 1.0F;
                    float f59 = f4 * 0.5F;
                    float f60 = f2 + f59 - 8.0F;
                    int i25 = UiDrawing.accent();
                    float f61 = Math.max(0.15F, f57);
                    int i26 = MenuTheme.computeIndex11(i25, f61);
                    ((GuiShapeRenderer)obj33).render191((GuiGraphicsExtractor)obj4, f58, f60, 2.0F, 16.0F, 1.0F, i26);
                }

                ((GuiShapeRenderer)state26).draw40(obj8);
                return;
            }

            int obj25 = Character.charCount(((AccountScreen)obj3).label13.codePointAt(obj23));
            Object obj26 = ((AccountScreen)obj3).entries9.get(obj23);
            long l3 = (Long)obj26;
            int i19 = Long.compare(l3, 0L);
            float f45;
            if (i19 == 0) {
                f45 = 1.0F;
            } else {
                f45 = MenuTheme.smooth((float)(l2 - l3) / 1.5E8F);
            }

            float obj27 = calcScalar18(((AccountScreen)obj3).label13.substring(0, obj23));
            float f46 = f7 + obj27;
            Object obj28 = ((AccountScreen)obj3).entries10.get(obj23);
            float f47 = (Float)obj28;
            if (!Float.isNaN(f47)) {
                f46 = MenuTheme.approach(f47, f46, f6, 24.0F);
            }

            List obj29 = ((AccountScreen)obj3).entries10;
            Float f48 = f46;
            obj29.set(obj23, f48);
            int i20 = f45 != 0.01F ? (!Float.isNaN(f45) && !Float.isNaN(0.01F) ? Float.compare(f45, 0.01F) : -1) : 0;
            if (i20 > 0) {
                Object obj30 = state26;
                float f49 = f19 * f45;
                ((GuiShapeRenderer)obj30).draw41(f49);
                Face face4 = UiDrawing.face15;
                String str3 = ((AccountScreen)obj3).label13;
                int i21 = obj23 + obj25;
                String str4 = str3.substring(obj23, i21);
                float f50 = (1.0F - f45) * 7.0F;
                float f51 = f18 + f50;
                int i22 = UiDrawing.computeIndex47();
                MenuTheme.text((GuiGraphicsExtractor)obj4, face4, str4, f46, f51, 12.5F, i22);
                ((GuiShapeRenderer)state26).draw41(f19);
            }

            obj23 += obj25;
        }
    }

    public static float runStep191(Object obj, Object obj2, float f, float f2, float f3) {
        Map obj3 = ((AccountScreen)obj).table6;
        Float f4 = 0.0F;
        Object orDefault = obj3.getOrDefault(obj2, f4);
        float f5 = MenuTheme.approach((Float)orDefault, f, f2, f3);
        Map map = ((AccountScreen)obj).table6;
        Float f6 = f5;
        map.put(obj2, f6);
        return f5;
    }

    public static float calcScalar103(float f, float f2, float f3) {
        float obj = (f2 - f) * f3;
        return f + obj;
    }

    private static List<Account> displayAccounts(AccountScreen screen) {
        List<Account> saved = (List<Account>) AccountManager.accountsImpl(screen.accountManager1);
        Account active = screen.accountManager1.active();
        if (active == null || !Account.launcherImpl(active) || saved.contains(active)) {
            return saved;
        }
        ArrayList<Account> visible = new ArrayList<>(saved);
        visible.add(0, active);
        return visible;
    }

    public static Object resolveObject645(Object obj) {
        Object obj2 = obj;
        String str = ((AccountScreen)obj).menuTextField1.label146.strip();
        Locale root = Locale.ROOT;
        String str2 = str.toLowerCase(root);
        ArrayList list = new ArrayList();

        for (Object obj3 : (List)displayAccounts((AccountScreen)obj)) {
            Account obj4 = (Account)obj3;
            if ((((AccountScreen)obj2).count23 != 1 || AccountManager.runStep31(((AccountScreen)obj2).accountManager1, obj4))
                && (((AccountScreen)obj2).count23 != 2 || Account.microsoftImpl(obj4))
                && (((AccountScreen)obj2).count23 != 3 || !Account.microsoftImpl(obj4))) {
                if (!str2.isEmpty()) {
                    Object nameResult2 = Account.nameImpl(obj4);
                    Locale root2 = Locale.ROOT;
                    if (!((String)nameResult2).toLowerCase(root2).contains(str2)) {
                        continue;
                    }
                }

                list.add(obj4);
            }
        }

        Object activeResult = AccountManager.activeImpl(((AccountScreen)obj2).accountManager1);
        int i = ((AccountScreen)obj2).count24;
        int i2 = ((AccountScreen)obj2).count23;
        int i3 = ((List)displayAccounts((AccountScreen)obj2)).size();
        int i4 = ((AccountScreen)obj2).count24;
        Object obj5;
        if (i4 == 0 && activeResult != null) {
            obj5 = Account.resolveObject249(activeResult);
        } else {
            obj5 = "";
        }

        String obj6 = String.valueOf(obj5);
        int i5 = ((List)displayAccounts((AccountScreen)obj2)).hashCode();
        String str3 = (i + "|" + i2 + "|" + str2 + "|" + i3 + "|" + obj6 + "|" + i5);
        String str4 = ((AccountScreen)obj2).label21;
        if (!str3.equals(str4)) {
            ((AccountScreen)obj2).label21 = str3;
            ArrayList list2 = new ArrayList(list);
            if (((AccountScreen)obj2).count24 == 0) {
                Comparator obj7 = Comparator.comparingLong(resolveToLongFunction((Account)activeResult));
                Comparator comparator = obj7.reversed();
                list2.sort(comparator);
            } else if (((AccountScreen)obj2).count24 == 1) {
                Comparator obj8 = Comparator.comparing(resolveFunction17());
                list2.sort(obj8);
            }

            ((AccountScreen)obj2).entries8.clear();

            for (Object obj9 : list2) {
                Account obj10 = (Account)obj9;
                List list3 = ((AccountScreen)obj2).entries8;
                String str5 = String.valueOf(Account.resolveObject249(obj10));
                Object nameResult = Account.nameImpl(obj10);
                String str6 = (str5 + ":" + nameResult);
                list3.add(str6);
            }
        }

        Comparator obj11 = Comparator.comparingInt(resolveToIntFunction8((AccountScreen)obj2));
        list.sort(obj11);
        if (((AccountScreen)obj2).state37 != null) {
            Comparator obj12 = Comparator.comparingInt(resolveToIntFunction10((AccountScreen)obj2));
            list.sort(obj12);
        }

        return list;
    }

    public static float calcScalar123(Object obj, int i) {
        float obj2 = i % 5 * 195.0F;
        return 480.0F + obj2;
    }

    public static int calcNum154(float f) {
        return MenuTheme.computeIndex11(UiDrawing.computeIndex47(), f);
    }

    public static void execStep197(Object obj, Object obj2, float f, float f2, float f3, int i, long l, float f4) {
        Object obj3 = obj;
        Object obj4 = obj2;
        int i2 = i;
        long l2 = l;
        float f5 = f4;
        Object obj5 = state26;
        int i3 = UiDrawing.white(0.03F);
        ((GuiShapeRenderer)obj5).render191((GuiGraphicsExtractor)obj2, f, f2, f3, 40.0F, 10.0F, i3);
        Object obj6 = state26;
        int i4 = UiDrawing.white(0.06F);
        ((GuiShapeRenderer)obj6).outline((GuiGraphicsExtractor)obj2, f, f2, f3, 40.0F, 10.0F, i4, 1.0F);
        float f6 = f2 + 20.0F;
        float f7 = 0.0F;
        String[] strings = labelArray7;
        int length = Array.getLength(strings);

        for (int i5 = 0; i5 < length; i5++) {
            Object obj7 = strings[i5];
            float f8 = UiDrawing.width(UiDrawing.face15, (String)obj7, 11.0F);
            float f9 = 24.0F + f8;
            f7 += f9;
        }

        float obj8 = f3 - 24.0F - f7;
        int i6 = Array.getLength(labelArray7) - 1;
        float f10 = 16 * i6;
        float f11 = obj8 - f10;
        float f12 = Array.getLength(labelArray7) - 1;
        float f13 = f11 / f12;
        float f14 = f + 12.0F;
        int i7 = UiDrawing.accent();
        int i8 = 0;

        while (true) {
            int length2 = Array.getLength(labelArray7);
            if (i8 >= length2) {
                return;
            }

            String obj9 = ("ms.chain" + i8);
            float f15;
            if (i2 > i8) {
                f15 = 1.0F;
            } else {
                f15 = 0.0F;
            }

            float obj10 = runStep191(obj3, obj9, f15, f5, 10.0F);
            boolean flag = i2 == i8;
            int i9 = obj10 != 0.01F ? (!Float.isNaN(obj10) && !Float.isNaN(0.01F) ? Float.compare(obj10, 0.01F) : -1) : 0;
            if (i9 > 0) {
                Object obj11 = state26;
                float f16 = f6 - 9.0F;
                int i10 = UiDrawing.computeIndex29();
                float f17 = 0.18F * obj10;
                int i11 = MenuTheme.computeIndex11(i10, f17);
                ((GuiShapeRenderer)obj11).render191((GuiGraphicsExtractor)obj4, f14, f16, 18.0F, 18.0F, 9.0F, i11);
                float f18 = ((GuiShapeRenderer)state26).opacity();
                Object obj12 = state26;
                float f19 = f18 * obj10;
                ((GuiShapeRenderer)obj12).draw41(f19);
                float f20 = f14 + 4.0F;
                float f21 = f6 - 5.0F;
                int i12 = UiDrawing.computeIndex29();
                UiDrawing.icon((GuiGraphicsExtractor)obj4, "check", f20, f21, 10.0F, i12);
                ((GuiShapeRenderer)state26).draw41(f18);
            }

            if (flag) {
                ((GuiGraphicsExtractor)obj4).pose().pushMatrix();
                Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj4).pose();
                float f22 = f14 + 9.0F;
                matrix3x2fStack.translate(f22, f6);
                Matrix3x2fStack matrix3x2fStack2 = ((GuiGraphicsExtractor)obj4).pose();
                float f23 = (float)l2 / 1.0E9F * 6.0F;
                matrix3x2fStack2.rotate(f23);
                Object obj13 = state26;
                float f24 = -8.0F;
                float f25 = -8.0F;
                Style ring = Style.RING;
                ((GuiShapeRenderer)obj13).box((GuiGraphicsExtractor)obj4, f24, f25, 16.0F, 16.0F, 8.0F, ring, 255, 180);
                ((GuiGraphicsExtractor)obj4).pose().popMatrix();
            } else {
                int obj14 = obj10 != 0.99F ? (!Float.isNaN(obj10) && !Float.isNaN(0.99F) ? Float.compare(obj10, 0.99F) : 1) : 0;
                if (obj14 < 0) {
                    Object obj15 = state26;
                    float f26 = f14 + 1.0F;
                    float f27 = f6 - 8.0F;
                    float f28 = 1.0F - obj10;
                    int i13 = UiDrawing.white(0.2F * f28);
                    ((GuiShapeRenderer)obj15).outline((GuiGraphicsExtractor)obj4, f26, f27, 16.0F, 16.0F, 8.0F, i13, 1.5F);
                }
            }

            Face obj16;
            if (flag) {
                obj16 = UiDrawing.face16;
            } else {
                obj16 = UiDrawing.face15;
            }

            Object obj17 = labelArray7[i8];
            float f29 = f14 + 24.0F;
            int i14;
            if (flag) {
                i14 = i7;
            } else {
                int obj18 = UiDrawing.white(0.35F);
                int i15 = UiDrawing.white(0.75F);
                i14 = UiDrawing.mix(obj18, i15, obj10);
            }

            float obj19 = UiDrawing.text((GuiGraphicsExtractor)obj4, obj16, (String)obj17, f29, f6, 11.0F, i14);
            float f30 = 24.0F + obj19 + 8.0F;
            f14 += f30;
            int i16 = Array.getLength(labelArray7) - 1;
            if (i8 < i16) {
                String obj20 = ("ms.line" + i8);
                int i17 = i8 + 1;
                float f31;
                if (i2 <= i17 && (i2 <= i8 || i2 != 4)) {
                    if (i2 > i8) {
                        f31 = 0.5F;
                    } else {
                        f31 = 0.0F;
                    }
                } else {
                    f31 = 1.0F;
                }

                float obj21 = runStep191(obj3, obj20, f31, f5, 6.0F);
                Object obj22 = state26;
                float f32 = f6 - 1.0F;
                int i18 = UiDrawing.white(0.1F);
                ((GuiShapeRenderer)obj22).render191((GuiGraphicsExtractor)obj4, f14, f32, f13, 2.0F, 1.0F, i18);
                int i19 = obj21 != 0.01F ? (!Float.isNaN(obj21) && !Float.isNaN(0.01F) ? Float.compare(obj21, 0.01F) : -1) : 0;
                if (i19 > 0) {
                    Object obj23 = state26;
                    float f33 = f6 - 1.0F;
                    float f34 = f13 * obj21;
                    int i20 = MenuTheme.computeIndex11(UiDrawing.computeIndex29(), 0.5F);
                    ((GuiShapeRenderer)obj23).render191((GuiGraphicsExtractor)obj4, f14, f33, f34, 2.0F, 1.0F, i20);
                }

                float obj24 = f13 + 8.0F;
                f14 += obj24;
            }

            i8++;
        }

    }

    public static void execStep291(Object obj, float f, float f2, float f3, float f4, Object obj2) {
        List obj3 = ((AccountScreen)obj).entries12;
        AccountScreen.ModalRegion modalRegion = new AccountScreen.ModalRegion(f, f2, f3, f4, (Runnable)obj2);
        obj3.add(modalRegion);
    }

    public static void execStep308(Object obj, Object obj2, Object obj3, Object obj4, float f, float f2) {
        int obj5 = UiDrawing.accent();
        Object obj6 = state26;
        float f3 = f2 - 9.0F;
        int i = MenuTheme.computeIndex11(obj5, 0.15F);
        ((GuiShapeRenderer)obj6).render191((GuiGraphicsExtractor)obj2, f, f3, 18.0F, 18.0F, 9.0F, i);
        Face face = UiDrawing.face17;
        float f4 = f + 9.0F;
        UiDrawing.measure8((GuiGraphicsExtractor)obj2, face, (String)obj3, f4, f2, 10.0F, obj5);
        Face face2 = UiDrawing.face15;
        float f5 = f + 26.0F;
        int i2 = UiDrawing.white(0.8F);
        UiDrawing.text((GuiGraphicsExtractor)obj2, face2, (String)obj4, f5, f2, 12.0F, i2);
    }

    public static int calcNum92() {
        boolean obj = ThemeManager.evalCheck72();
        int i;
        if (obj) {
            i = -637534209;
        } else {
            i = -1206972137;
        }

        return i;
    }

    public static float calcScalar82(float f) {
        float obj = f - 1.0F;
        float f2 = 3.2F * obj * obj * obj;
        float f3 = 1.0F + f2;
        float f4 = 2.2F * obj * obj;
        return f3 + f4;
    }

    public static Runnable makeReturn134(AccountScreen accountScreen) {
        return () -> { AccountScreen.writeValue231(accountScreen); };
    }

    public static Runnable makeReturn135(AccountScreen accountScreen, int i) {
        return () -> { AccountScreen.writeValue232(accountScreen, i); };
    }

    public static Runnable makeReturn136(AccountScreen accountScreen) {
        return () -> { AccountScreen.writeValue233(accountScreen); };
    }

    public static Runnable makeReturn137(AccountScreen accountScreen) {
        return () -> { AccountScreen.writeValue234(accountScreen); };
    }

    public static Runnable makeReturn138(AccountScreen accountScreen) {
        return () -> { AccountScreen.writeValue235(accountScreen); };
    }

    public static Predicate<AccountScreen.Ghost> makeReturn139(long l) {
        return (_p0) -> AccountScreen.readValue381(l, (AccountScreen.Ghost)_p0);
    }

    public static Runnable makeReturn140(AccountScreen accountScreen, int i) {
        return () -> { AccountScreen.writeValue236(accountScreen, i); };
    }

    public static Runnable makeReturn141(AccountScreen accountScreen) {
        return () -> { AccountScreen.writeValue237(accountScreen); };
    }

    public static ToLongFunction makeReturn142(Account account) {
        return (_p0) -> AccountScreen.readValue383(account, (Account)_p0);
    }

    public static ToIntFunction makeReturn143(AccountScreen accountScreen) {
        return (_p0) -> AccountScreen.readValue385(accountScreen, (Account)_p0);
    }

    public static ToIntFunction makeReturn144(AccountScreen accountScreen) {
        return (_p0) -> AccountScreen.readValue386(accountScreen, (Account)_p0);
    }

    public static ToIntFunction makeReturn145(AccountScreen accountScreen) {
        return (_p0) -> AccountScreen.readValue387(accountScreen, (Account)_p0);
    }

    public static Function<UUID, AccountScreen.Card> makeReturn146(Account account, float f) {
        return (_p0) -> AccountScreen.readValue388(account, f, (UUID)_p0);
    }

    public static Runnable makeReturn147(AccountScreen accountScreen, Account account) {
        return () -> { AccountScreen.writeValue238(accountScreen, account); };
    }

    public static Runnable makeReturn148(AccountScreen accountScreen) {
        return () -> { AccountScreen.writeValue239(accountScreen); };
    }

    public static Runnable makeReturn149(AccountScreen accountScreen) {
        return () -> { AccountScreen.writeValue240(accountScreen); };
    }

    public static Runnable makeReturn150(MicrosoftSignInSession microsoftSignInSession) {
        return () -> { microsoftSignInSession.openPage(); };
    }

    public static Runnable makeReturn151(AccountScreen accountScreen) {
        return () -> { AccountScreen.writeValue241(accountScreen); };
    }

    public static Runnable makeReturn152(MicrosoftSignInSession microsoftSignInSession) {
        return () -> { AccountScreen.writeValue242(microsoftSignInSession); };
    }

    public static Runnable makeReturn153(MicrosoftSignInSession microsoftSignInSession) {
        return () -> { microsoftSignInSession.copyCode(); };
    }

    public static Runnable makeReturn154(AccountScreen accountScreen) {
        return () -> { AccountScreen.writeValue243(accountScreen); };
    }

    public static Runnable makeReturn155(AccountScreen accountScreen) {
        return () -> { AccountScreen.writeValue240(accountScreen); };
    }

    public static IntConsumer makeReturn156(StringBuilder sb) {
        return (_p0) -> { sb.appendCodePoint(_p0); };
    }

    public static Runnable makeReturn157(AccountScreen accountScreen, Account account) {
        return () -> { AccountScreen.readINSTANCE7(accountScreen, account); };
    }

    public static void writeValue231(AccountScreen accountScreen) {
        accountScreen.lmb_new_0();
    }

    public static void writeValue232(AccountScreen accountScreen, int i) {
        accountScreen.lmb_drawChrome_0(i);
    }

    public static void writeValue233(AccountScreen accountScreen) {
        accountScreen.lmb_drawAdd_0();
    }

    public static void writeValue234(AccountScreen accountScreen) {
        accountScreen.lmb_drawAdd_1();
    }

    public static void writeValue235(AccountScreen accountScreen) {
        accountScreen.apply2();
    }

    public static boolean readValue381(long l, AccountScreen.Ghost ghost) {
        return lmb_drawField_0(l, ghost);
    }

    public static void writeValue236(AccountScreen accountScreen, int i) {
        accountScreen.lmb_drawToolbar_0(i);
    }

    public static void writeValue237(AccountScreen accountScreen) {
        accountScreen.lmb_drawToolbar_1();
    }

    public static long readValue383(Account account, Account account2) {
        return lmb_visibleAccounts_0(account, account2);
    }

    public static String readValue384(Account account) {
        return lmb_visibleAccounts_1(account);
    }

    public static int readValue385(AccountScreen accountScreen, Account account) {
        return accountScreen.lmb_visibleAccounts_2(account);
    }

    public static int readValue386(AccountScreen accountScreen, Account account) {
        return accountScreen.lmb_visibleAccounts_3(account);
    }

    public static int readValue387(AccountScreen accountScreen, Account account) {
        return accountScreen.lmb_drawList_0(account);
    }

    public static AccountScreen.Card readValue388(Account account, float f, UUID uuid) {
        return lmb_drawList_1(account, f, uuid);
    }

    public static void writeValue238(AccountScreen accountScreen, Account account) {
        accountScreen.lmb_drawList_2(account);
    }

    public static boolean readValue389(AccountScreen.Card card) {
        return lmb_drawList_3(card);
    }

    public static void writeValue239(AccountScreen accountScreen) {
        accountScreen.lmb_drawList_4();
    }

    public static void writeValue240(AccountScreen accountScreen) {
        accountScreen.process16();
    }

    public static void writeValue241(AccountScreen accountScreen) {
        accountScreen.process18();
    }

    public static void writeValue242(MicrosoftSignInSession microsoftSignInSession) {
        lmb_drawAuth_0(microsoftSignInSession);
    }

    public static void writeValue243(AccountScreen accountScreen) {
        accountScreen.lmb_drawSuccess_0();
    }

    public static boolean readValue391(int i) {
        return lmb_insert_0(i);
    }

    public static void readINSTANCE7(AccountScreen accountScreen, Account account) {
        accountScreen.lmb_drawFavorite_0(account);
    }

    static {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        state26 = instance;
        FontRenderer instance2 = FontRenderer.INSTANCE;
        state27 = instance2;
        int[] ints = new int[]{-896990, -8406528, -16734993, -18176};
        countArray = ints;
        String[] strings = new String[]{"Все", "Избранное", "Microsoft", "Обычные"};
        labelArray = strings;
        String[] strings2 = new String[]{"Недавние", "По имени", "Свой порядок"};
        labelArray2 = strings2;
        String[] strings3 = new String[]{"Случайный", "Слова", "С цифрами", "Как у игроков"};
        labelArray3 = strings3;
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yy");
        state28 = dateTimeFormatter;
        String[] strings4 = new String[0];
        Path path = ClientPaths.resolvePath("veylance-account-logins.properties", strings4);
        state38 = path;
        String[] strings5 = new String[]{"Одиночная", "Сетевая", "Аккаунты", "Фон", "Настройки", "Выход"};
        labelArray5 = strings5;
        String[] strings6 = new String[]{"user", "globe", "users", "gallery", "sliders", "power"};
        labelArray6 = strings6;
        String[] strings7 = new String[]{"Microsoft", "Xbox Live", "XSTS", "Minecraft"};
        labelArray7 = strings7;
    }

    public static final class Card {
        public final Account account1;
        public float ratio8 = Float.intBitsToFloat(2143289344);
        public float ratio9;
        public float ratio10;
        public float ratio11;
        public boolean enabled17;

        public Card(Account account, float f) {
            this.account1 = account;
            this.ratio9 = f;
        }
    }

    public record Ghost(String text, float x, long birth) {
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

        public String text() {
            return (String)textImpl(this);
        }

        public float x() {
            return runStep15(this);
        }

        public long birth() {
            return birthImpl(this);
        }

        private static String buildText23(AccountScreen.Ghost ghost) {
            return RecordSupport.toString(ghost, AccountScreen.Ghost.class, "text;x;birth", "1:text\n1:x\n1:birth");
        }

        private static int calcNum284(AccountScreen.Ghost ghost) {
            return RecordSupport.hashCode(ghost, AccountScreen.Ghost.class, "text;x;birth", "1:text\n1:x\n1:birth");
        }

        private static boolean evalCheck559(AccountScreen.Ghost ghost, Object obj) {
            return RecordSupport.equals(ghost, obj, AccountScreen.Ghost.class, "text;x;birth", "1:text\n1:x\n1:birth");
        }

        public static long birthImpl(Object instance) {
            return ((AccountScreen.Ghost)instance).birth;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck559((AccountScreen.Ghost)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum284((AccountScreen.Ghost)instance);
        }

        public static Object textImpl(Object instance) {
            return ((AccountScreen.Ghost)instance).text;
        }

        public static Object toStringImpl(Object instance) {
            return buildText23((AccountScreen.Ghost)instance);
        }

        public static float runStep15(Object obj) {
            return ((AccountScreen.Ghost)obj).x;
        }
    }

    public record ModalRegion(float x, float y, float w, float h, Runnable action) {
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
            return runStep119(this);
        }

        public float y() {
            return runStep115(this);
        }

        public float w() {
            return runStep18(this);
        }

        public float h() {
            return runStep362(this);
        }

        public Runnable action() {
            return (Runnable)actionImpl(this);
        }

        private static String buildText48(AccountScreen.ModalRegion modalRegion) {
            return RecordSupport.toString(modalRegion, AccountScreen.ModalRegion.class, "x;y;w;h;action", "1:x\n1:y\n1:w\n1:h\n1:action");
        }

        private static int calcNum246(AccountScreen.ModalRegion modalRegion) {
            return RecordSupport.hashCode(modalRegion, AccountScreen.ModalRegion.class, "x;y;w;h;action", "1:x\n1:y\n1:w\n1:h\n1:action");
        }

        private static boolean evalCheck487(AccountScreen.ModalRegion modalRegion, Object obj) {
            return RecordSupport.equals(modalRegion, obj, AccountScreen.ModalRegion.class, "x;y;w;h;action", "1:x\n1:y\n1:w\n1:h\n1:action");
        }

        public static Object actionImpl(Object instance) {
            return ((AccountScreen.ModalRegion)instance).action;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck487((AccountScreen.ModalRegion)instance, obj);
        }

        public static float runStep362(Object obj) {
            return ((AccountScreen.ModalRegion)obj).h;
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum246((AccountScreen.ModalRegion)instance);
        }

        public static Object toStringImpl(Object instance) {
            return buildText48((AccountScreen.ModalRegion)instance);
        }

        public static float runStep18(Object obj) {
            return ((AccountScreen.ModalRegion)obj).w;
        }

        public static float runStep119(Object obj) {
            return ((AccountScreen.ModalRegion)obj).x;
        }

        public static float runStep115(Object obj) {
            return ((AccountScreen.ModalRegion)obj).y;
        }
    }

    public record Region(float x, float y, float w, float h, Runnable action) {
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
            return runStep4(this);
        }

        public float y() {
            return runStep235(this);
        }

        public float w() {
            return runStep183(this);
        }

        public float h() {
            return runStep332(this);
        }

        public Runnable action() {
            return (Runnable)actionImpl(this);
        }

        private static String buildText86(AccountScreen.Region region) {
            return RecordSupport.toString(region, AccountScreen.Region.class, "x;y;w;h;action", "1:x\n1:y\n1:w\n1:h\n1:action");
        }

        private static int calcNum197(AccountScreen.Region region) {
            return RecordSupport.hashCode(region, AccountScreen.Region.class, "x;y;w;h;action", "1:x\n1:y\n1:w\n1:h\n1:action");
        }

        private static boolean evalCheck477(AccountScreen.Region region, Object obj) {
            return RecordSupport.equals(region, obj, AccountScreen.Region.class, "x;y;w;h;action", "1:x\n1:y\n1:w\n1:h\n1:action");
        }

        public static Object actionImpl(Object instance) {
            return ((AccountScreen.Region)instance).action;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck477((AccountScreen.Region)instance, obj);
        }

        public static float runStep332(Object obj) {
            return ((AccountScreen.Region)obj).h;
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum197((AccountScreen.Region)instance);
        }

        public static Object toStringImpl(Object instance) {
            return buildText86((AccountScreen.Region)instance);
        }

        public static float runStep183(Object obj) {
            return ((AccountScreen.Region)obj).w;
        }

        public static float runStep4(Object obj) {
            return ((AccountScreen.Region)obj).x;
        }

        public static float runStep235(Object obj) {
            return ((AccountScreen.Region)obj).y;
        }
    }
}
