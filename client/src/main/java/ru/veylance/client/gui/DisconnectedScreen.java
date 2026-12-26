package ru.veylance.client.gui;
import ru.veylance.client.util.ClientSessionStats;
import ru.veylance.client.util.UiComponent2;
import ru.veylance.client.util.ClientSupport17;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.TransferState;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.joml.Matrix3x2fStack;

public final class DisconnectedScreen extends Screen {
    private final MenuInteractionFrame interactionFrame;
    private final Screen parentScreen;
    private final DisconnectionDetails details;
    private final ServerData serverData;
    private final ServerAddress serverAddress;
    private final boolean hadSession;
    private final long sessionSeconds;
    private final int kills;
    private final int[] lastBlockPosition;
    private final boolean versionMismatch;
    private final List reasonLines;
    private long copiedAtMillis;
    private final String connectionHint;
    private final int retryDelaySeconds;
    private boolean hasInteracted;
    private boolean autoReconnectAttempted;
    private static final int VISIBLE_REASON_LINES = 8;
    private static final float REASON_LINE_HEIGHT = 18.0F;
    private static final float REASON_WRAP_WIDTH = 356.0F;
    private float reasonScroll;
    private float reasonScrollTarget;
    private float reasonViewportX;
    private float reasonViewportY;
    private float reasonViewportWidth;
    private float reasonViewportHeight;

    public DisconnectedScreen(Screen parent, Component title, DisconnectionDetails details) {
        super(title);
        this.interactionFrame = new MenuInteractionFrame();
        this.serverData = ClientSessionStats.server();
        this.serverAddress = ClientSessionStats.serverAddress();
        this.hadSession = ClientSessionStats.hasSession();
        this.sessionSeconds = ClientSessionStats.sessionSeconds();
        this.kills = ClientSessionStats.kills();
        this.lastBlockPosition = ClientSessionStats.lastBlockPosition();
        this.parentScreen = parent;
        this.details = details;
        String str = details.reason().getString().strip();
        Locale root = Locale.ROOT;
        String str2 = str.toLowerCase(root);
        ComponentContents contents = details.reason().getContents();
        boolean flag = contents instanceof TranslatableContents;
        String str3;
        if (flag) {
            str3 = ((TranslatableContents)contents).getKey();
        } else {
            str3 = "";
        }

        boolean versionMismatch;
        if (!this.hadSession
            && (
                str3.contains("outdated")
                    || str3.contains("incompatible")
                    || str2.contains("outdated")
                    || str2.contains("version")
                    || str2.contains("верси")
            )) {
            versionMismatch = true;
        } else {
            versionMismatch = false;
        }

        this.versionMismatch = versionMismatch;
        if (str.isEmpty()) {
            str = "Сервер закрыл соединение";
        }

        this.reasonLines = (List)wrapReasonLinesImpl(str, 356.0F);
        this.connectionHint = (String)connectionHintImpl(str2);
        int retryDelaySeconds;
        if (!this.hadSession && !this.versionMismatch) {
            retryDelaySeconds = retryDelaySecondsImpl(str2);
        } else {
            retryDelaySeconds = 0;
        }

        this.retryDelaySeconds = retryDelaySeconds;
    }

    private static List wrapReasonLines(String text, float maximumWidth) {
        return (List)wrapReasonLinesImpl(text, maximumWidth);
    }

    private static String connectionHint(String lowercaseReason) {
        return (String)connectionHintImpl(lowercaseReason);
    }

    private static int retryDelaySeconds(String lowercaseReason) {
        return retryDelaySecondsImpl(lowercaseReason);
    }

    private void reconnect() {
        reconnectImpl(this);
    }

    private void showServerList() {
        execStep897(this);
    }

    private void showTitle() {
        Object instance = this;
        Gui gui = ((DisconnectedScreen)instance).minecraft.gui;
        TitleScreen titleScreen = new TitleScreen();
        gui.setScreen(titleScreen);
        }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        extractRenderStateImpl(this, graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics_arg, int mouseX, int mouseY, float partialTick) {
        Object instance = this;
        Object graphics = graphics_arg;
        }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalScroll, double verticalScroll) {
        Object instance = this;
        if (((DisconnectedScreen)instance).interactionFrame.layout == null) {
            return false;
        }

        if (((DisconnectedScreen)instance).reasonLines.size() <= 8) {
            return false;
        }

        float obj = ((DisconnectedScreen)instance).interactionFrame.layout.x(mouseX);
        float f = ((DisconnectedScreen)instance).interactionFrame.layout.y(mouseY);
        float reasonViewportX = ((DisconnectedScreen)instance).reasonViewportX;
        int i = obj != reasonViewportX ? (!Float.isNaN(obj) && !Float.isNaN(reasonViewportX) ? Float.compare(obj, reasonViewportX) : 1) : 0;
        if (i < 0) {
            return false;
        }

        float reasonViewportX2 = ((DisconnectedScreen)instance).reasonViewportX;
        float reasonViewportWidth = ((DisconnectedScreen)instance).reasonViewportWidth;
        float f2 = reasonViewportX2 + reasonViewportWidth;
        int i2 = obj != f2 ? (!Float.isNaN(obj) && !Float.isNaN(f2) ? Float.compare(obj, f2) : -1) : 0;
        if (i2 > 0) {
            return false;
        }

        float reasonViewportY = ((DisconnectedScreen)instance).reasonViewportY;
        int i3 = f != reasonViewportY ? (!Float.isNaN(f) && !Float.isNaN(reasonViewportY) ? Float.compare(f, reasonViewportY) : 1) : 0;
        if (i3 < 0) {
            return false;
        }

        float reasonViewportY2 = ((DisconnectedScreen)instance).reasonViewportY;
        float reasonViewportHeight = ((DisconnectedScreen)instance).reasonViewportHeight;
        float f3 = reasonViewportY2 + reasonViewportHeight;
        int i4 = f != f3 ? (!Float.isNaN(f) && !Float.isNaN(f3) ? Float.compare(f, f3) : -1) : 0;
        if (i4 > 0) {
            return false;
        }

        float reasonScrollTarget = ((DisconnectedScreen)instance).reasonScrollTarget;
        float f4 = (float)verticalScroll * 18.0F * 2.0F;
        float reasonScrollTarget2 = reasonScrollTarget - f4;
        ((DisconnectedScreen)instance).reasonScrollTarget = reasonScrollTarget2;
        return true;
        }

    @Override
    public boolean mouseClicked(MouseButtonEvent event_arg, boolean doubleClick) {
        Object instance = this;
        Object event = event_arg;
        ((DisconnectedScreen)instance).hasInteracted = true;
        if (((MouseButtonEvent)event).button() != 1) {
            return false;
        }

        MenuInteractionFrame interactionFrame = ((DisconnectedScreen)instance).interactionFrame;
        double d = ((MouseButtonEvent)event).x();
        double d2 = ((MouseButtonEvent)event).y();
        return interactionFrame.click(d, d2);
        }

    @Override
    public void onClose() {
        onCloseImpl(this);
    }

    private void lmb_drawFailed_0(boolean versionMismatch) {
        Object instance = this;
        boolean flag = versionMismatch;
        Gui gui = ((DisconnectedScreen)instance).minecraft.gui;
        Object obj;
        if (flag) {
            obj = new ProtocolVersionScreen((Screen)instance);
        } else {
            obj = new ModListScreen((Screen)instance);
        }

        gui.setScreen((Screen)obj);
        }

    private void lmb_reasonCard_0() {
        Object instance = this;
        MenuInteractionFrame.copy(((DisconnectedScreen)instance).details.reason().getString());
        long copiedAtMillis = System.currentTimeMillis();
        ((DisconnectedScreen)instance).copiedAtMillis = copiedAtMillis;
        }

    private static Runnable copyReasonAction(DisconnectedScreen screen) {
        return makeReturn446(screen);
    }

    private static Runnable sessionMenuAction(DisconnectedScreen screen) {
        return makeReturn447(screen);
    }

    private static Runnable sessionServerListAction(DisconnectedScreen screen) {
        return makeReturn448(screen);
    }

    private static Runnable sessionReconnectAction(DisconnectedScreen screen) {
        return makeReturn449(screen);
    }

    private static Runnable compatibilitySettingsAction(DisconnectedScreen screen, boolean versionMismatch) {
        return makeReturn450(screen, versionMismatch);
    }

    private static Runnable retryAction(DisconnectedScreen screen) {
        return makeReturn451(screen);
    }

    private static Runnable versionRetryAction(DisconnectedScreen screen) {
        return makeReturn452(screen);
    }

    private static Runnable failureMenuAction(DisconnectedScreen screen) {
        return makeReturn453(screen);
    }

    private static Runnable failureServerListAction(DisconnectedScreen screen) {
        return makeReturn454(screen);
    }

    public static void extractRenderStateImpl(Object instance, Object graphics, int mouseX, int mouseY, float partialTick) {
        MenuTheme.background((GuiGraphicsExtractor)graphics, 0.0F);
        float f = ((DisconnectedScreen)instance).interactionFrame.appear(0.0F, 0.35F);
        UiComponent2.dim((GuiGraphicsExtractor)graphics, f, false);
        ((DisconnectedScreen)instance).interactionFrame.begin((GuiGraphicsExtractor)graphics, mouseX, mouseY);
        float f2 = MenuInteractionFrame.SHAPES.opacity();
        float f3 = ((DisconnectedScreen)instance).interactionFrame.appear(0.05F, 0.4F);
        GuiShapeRenderer shapes = MenuInteractionFrame.SHAPES;
        float f4 = f2 * f3;
        shapes.draw41(f4);
        ((GuiGraphicsExtractor)graphics).pose().pushMatrix();
        Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)graphics).pose();
        float f5 = (1.0F - f3) * 14.0F;
        matrix3x2fStack.translate(0.0F, f5);
        if (((DisconnectedScreen)instance).hadSession) {
            drawSessionSummaryImpl(instance, graphics);
        } else {
            drawConnectionFailureImpl(instance, graphics);
        }

        ((GuiGraphicsExtractor)graphics).pose().popMatrix();
        MenuInteractionFrame.SHAPES.draw41(f2);
        ((DisconnectedScreen)instance).interactionFrame.end((GuiGraphicsExtractor)graphics);
    }

    public static void onCloseImpl(Object instance) {
        execStep897(instance);
    }

    public static void reconnectImpl(Object instance) {
        if (((DisconnectedScreen)instance).serverData != null && ((DisconnectedScreen)instance).serverAddress != null) {
            TitleScreen titleScreen = new TitleScreen();
            JoinMultiplayerScreen joinMultiplayerScreen = new JoinMultiplayerScreen(titleScreen);
            Minecraft minecraft = ((DisconnectedScreen)instance).minecraft;
            ServerAddress serverAddress = ((DisconnectedScreen)instance).serverAddress;
            ServerData serverData = ((DisconnectedScreen)instance).serverData;
            ConnectScreen.startConnecting(joinMultiplayerScreen, minecraft, serverAddress, serverData, false, (TransferState)null);
        }
    }

    public static int retryDelaySecondsImpl(Object lowercaseReason) {
        if (((String)lowercaseReason).contains("429") || ((String)lowercaseReason).contains("too many") || ((String)lowercaseReason).contains("throttl")) {
            return 30;
        } else {
            return !((String)lowercaseReason).contains("timed out")
                    && !((String)lowercaseReason).contains("timeout")
                    && !((String)lowercaseReason).contains("refused")
                    && !((String)lowercaseReason).contains("connection reset")
                    && !((String)lowercaseReason).contains("forcibly closed")
                ? 0
                : 10;
        }
    }

    public static Object connectionHintImpl(Object lowercaseReason) {
        if (((String)lowercaseReason).contains("429")
            || ((String)lowercaseReason).contains("too many")
            || ((String)lowercaseReason).contains("throttl")
            || ((String)lowercaseReason).contains("слишком много")) {
            return "Слишком много попыток входа — подожди минуту";
        } else if (((String)lowercaseReason).contains("timed out") || ((String)lowercaseReason).contains("timeout")) {
            return "Сервер не ответил вовремя — проверь адрес и интернет";
        } else if (((String)lowercaseReason).contains("refused")) {
            return "Сервер выключен или порт закрыт";
        } else if (((String)lowercaseReason).contains("unknownhost")
            || ((String)lowercaseReason).contains("unknown host")
            || ((String)lowercaseReason).contains("unresolved")) {
            return "Адрес не найден — проверь, нет ли опечатки";
        } else if (((String)lowercaseReason).contains("whitelist") || ((String)lowercaseReason).contains("white-list")) {
            return "Тебя нет в вайтлисте сервера";
        } else if (((String)lowercaseReason).contains("banned")
            || ((String)lowercaseReason).contains("забан")
            || ((String)lowercaseReason).contains("заблокир")) {
            return "Аккаунт заблокирован на этом сервере";
        } else if (((String)lowercaseReason).contains("invalid session")
            || ((String)lowercaseReason).contains("failed to verify")
            || ((String)lowercaseReason).contains("authenticat")) {
            return "Сессия устарела — перезайди в аккаунт";
        } else {
            return !((String)lowercaseReason).contains("connection reset") && !((String)lowercaseReason).contains("forcibly closed")
                ? null
                : "Соединение оборвалось — попробуй ещё раз";
        }
    }

    public static void execStep897(Object obj) {
        Gui obj2;
        Object obj4;
        label12: {
            obj2 = ((DisconnectedScreen)obj).minecraft.gui;
            boolean flag = ((DisconnectedScreen)obj).parentScreen instanceof JoinMultiplayerScreen;
            if (!flag) {
                boolean obj3 = ((DisconnectedScreen)obj).parentScreen instanceof MultiplayerScreen;
                if (!obj3) {
                    TitleScreen titleScreen = new TitleScreen();
                    obj4 = new JoinMultiplayerScreen(titleScreen);
                    break label12;
                }
            }

            obj4 = ((DisconnectedScreen)obj).parentScreen;
        }

        obj2.setScreen((Screen)obj4);
    }

    public static Object wrapReasonLinesImpl(Object text, float maximumWidth) {
        float obj = maximumWidth;
        Object obj2 = new ArrayList();
        String[] strings = ((String)text).split("\n");
        int length = Array.getLength(strings);

        for (int i = 0; i < length; i++) {
            Object obj3 = strings[i];
            StringBuilder stringBuilder = new StringBuilder();
            String[] strings2 = ((String)obj3).split(" ");
            int length2 = Array.getLength(strings2);

            for (int i2 = 0; i2 < length2; i2++) {
                Object obj4 = strings2[i2];

                while (((String)obj4).length() > 1) {
                    float obj5 = UiDrawing.width(UiDrawing.face15, (String)obj4, 13.0F);
                    int i3 = obj5 != obj ? (!Float.isNaN(obj5) && !Float.isNaN(obj) ? Float.compare(obj5, obj) : -1) : 0;
                    if (i3 <= 0) {
                        break;
                    }

                    boolean empty = stringBuilder.isEmpty();
                    String str;
                    if (empty) {
                        str = "";
                    } else {
                        str = (String.valueOf(stringBuilder) + " ");
                    }

                    int obj6 = 0;

                    while (true) {
                        int obj7 = ((String)obj4).length() - 1;
                        if (obj6 >= obj7) {
                            break;
                        }

                        FontRenderer.Face obj8 = UiDrawing.face15;
                        int i4 = obj6 + 1;
                        String str2 = ((String)obj4).substring(0, i4);
                        String str3 = ("" + str + str2);
                        float f = UiDrawing.width(obj8, str3, 13.0F);
                        int i5 = f != obj ? (!Float.isNaN(f) && !Float.isNaN(obj) ? Float.compare(f, obj) : 1) : 0;
                        if (i5 > 0) {
                            break;
                        }

                        obj6++;
                    }

                    if (obj6 == 0) {
                        String obj9 = stringBuilder.toString();
                        ((List)obj2).add(obj9);
                        stringBuilder = new StringBuilder();
                    } else {
                        String obj10 = ((String)obj4).substring(0, obj6);
                        String str4 = ("" + str + obj10);
                        ((List)obj2).add(str4);
                        stringBuilder = new StringBuilder();
                        obj4 = ((String)obj4).substring(obj6);
                    }
                }

                boolean empty2 = stringBuilder.isEmpty();
                Object obj11;
                if (empty2) {
                    obj11 = obj4;
                } else {
                    obj11 = (String.valueOf(stringBuilder) + " " + obj4);
                }

                if (!stringBuilder.isEmpty()) {
                    float obj12 = UiDrawing.width(UiDrawing.face15, (String)obj11, 13.0F);
                    int i6 = obj12 != obj ? (!Float.isNaN(obj12) && !Float.isNaN(obj) ? Float.compare(obj12, obj) : -1) : 0;
                    if (i6 > 0) {
                        String obj13 = stringBuilder.toString();
                        ((List)obj2).add(obj13);
                        stringBuilder = new StringBuilder((String)obj4);
                        continue;
                    }
                }

                stringBuilder = new StringBuilder((String)obj11);
            }

            String obj14 = stringBuilder.toString();
            ((List)obj2).add(obj14);
        }

        while (((List)obj2).size() > 1) {
            int obj15 = ((List)obj2).size() - 1;
            Object obj16 = ((List)obj2).get(obj15);
            if (!((String)obj16).isBlank()) {
                break;
            }

            int obj17 = ((List)obj2).size() - 1;
            ((List)obj2).remove(obj17);
        }

        if (((List)obj2).isEmpty()) {
            obj2 = List.of("");
        }

        return obj2;

    }

    public static void drawSessionSummaryImpl(Object screen, Object graphics) {
        Object obj = graphics;
        int i = ((DisconnectedScreen)screen).reasonLines.size();
        float f = (Math.min(8, i) - 1) * 18.0F;
        String connectionHint = ((DisconnectedScreen)screen).connectionHint;
        byte b;
        if (connectionHint != null) {
            b = 22;
        } else {
            b = 0;
        }

        float obj2 = b;
        float f2 = f + obj2 + 1.0F;
        float f3 = f2 / 2.0F;
        float f4 = 336.0F - f3;
        float f5 = 409.0F + f2 - 41.0F;
        UiDrawing.glass((GuiGraphicsExtractor)graphics, 730.0F, f4, 460.0F, f5, 16.0F, -267382247);
        float f6 = f4 + 23.0F;
        serverBadgeImpl(screen, graphics, 960.0F, f6, false);
        FontRenderer.Face face = UiDrawing.face16;
        float f7 = f4 + 103.0F + 11.5F;
        int i2 = UiDrawing.white(0.97F);
        UiDrawing.measure8((GuiGraphicsExtractor)graphics, face, "Соединение потеряно", 960.0F, f7, 19.0F, i2);
        String str = ClientSessionStats.name(((DisconnectedScreen)screen).serverData);
        float f8 = UiDrawing.width(UiDrawing.face15, "Тебя кикнуло с ", 12.0F);
        float f9 = UiDrawing.width(UiDrawing.face16, str, 12.0F);
        FontRenderer.Face face2 = UiDrawing.face15;
        float f10 = (f8 + f9) / 2.0F;
        float f11 = 960.0F - f10;
        float f12 = f4 + 130.0F + 8.0F;
        int i3 = UiDrawing.white(0.45F);
        UiDrawing.text((GuiGraphicsExtractor)graphics, face2, "Тебя кикнуло с ", f11, f12, 12.0F, i3);
        FontRenderer.Face face3 = UiDrawing.face16;
        float f13 = (f8 + f9) / 2.0F;
        float f14 = 960.0F - f13 + f8;
        float f15 = f4 + 130.0F + 8.0F;
        int i4 = UiDrawing.white(0.85F);
        UiDrawing.text((GuiGraphicsExtractor)graphics, face3, str, f14, f15, 12.0F, i4);
        float f16 = f4 + 162.0F;
        float f17 = 753.0F;
        float f18 = reasonCardImpl(screen, graphics, f17, f16, 414.0F) + 16.0F;
        float f19 = f16 + f18;
        String[][] strings = new String[3][];
        String[] strings2 = new String[]{"clock", "В игре", null};
        String str2 = ClientSessionStats.time(((DisconnectedScreen)screen).sessionSeconds);
        strings2[2] = str2;
        ((Object[])strings)[0] = strings2;
        String[] strings3 = new String[]{"star", "Убийств", null};
        String str3 = Integer.toString(((DisconnectedScreen)screen).kills);
        strings3[2] = str3;
        ((Object[])strings)[1] = strings3;
        String[] strings4 = new String[]{"pin", "Последние коорд.", null};
        int i5 = ((DisconnectedScreen)screen).lastBlockPosition[0];
        int i6 = ((DisconnectedScreen)screen).lastBlockPosition[1];
        int i7 = ((DisconnectedScreen)screen).lastBlockPosition[2];
        String str4 = (i5 + " " + i6 + " " + i7);
        strings4[2] = str4;
        ((Object[])strings)[2] = strings4;

        for (int i8 = 0; i8 < 3; i8++) {
            float obj3 = 753.0F;
            float f20 = i8;
            float f21 = 140.66667F;
            float f22 = f20 * f21;
            float f23 = obj3 + f22;
            GuiShapeRenderer shapes = MenuInteractionFrame.SHAPES;
            int i9 = UiDrawing.white(0.04F);
            shapes.render191((GuiGraphicsExtractor)obj, f23, f19, 132.66667F, 48.0F, 9.0F, i9);
            Object obj4 = ((Object[])((Object[])strings)[i8])[0];
            float f24 = f23 + 10.0F;
            float f25 = f19 + 9.5F;
            int i10 = UiDrawing.white(0.4F);
            UiDrawing.icon((GuiGraphicsExtractor)obj, (String)obj4, f24, f25, 10.0F, i10);
            FontRenderer.Face face4 = UiDrawing.face15;
            Object obj5 = ((Object[])((Object[])strings)[i8])[1];
            float f26 = f23 + 25.0F;
            float f27 = f19 + 14.5F;
            int i11 = UiDrawing.white(0.45F);
            UiDrawing.text((GuiGraphicsExtractor)obj, face4, (String)obj5, f26, f27, 10.5F, i11);
            FontRenderer.Face face5 = UiDrawing.face16;
            Object obj6 = ((Object[])((Object[])strings)[i8])[2];
            float f28 = f23 + 10.0F;
            float f29 = f19 + 32.0F;
            int i12 = UiDrawing.white(0.92F);
            UiDrawing.text((GuiGraphicsExtractor)obj, face5, (String)obj6, f28, f29, 13.0F, i12);
        }

        float obj7 = f19 + 64.0F;
        MenuInteractionFrame interactionFrame = ((DisconnectedScreen)screen).interactionFrame;
        float f30 = 753.0F;
        Runnable task = sessionMenuAction((DisconnectedScreen)screen);
        interactionFrame.button((GuiGraphicsExtractor)obj, "menu", f30, obj7, 96.0F, 40.0F, "home", "В меню", 0, true, task);
        MenuInteractionFrame interactionFrame2 = ((DisconnectedScreen)screen).interactionFrame;
        float f31 = 857.0F;
        Runnable task2 = sessionServerListAction((DisconnectedScreen)screen);
        interactionFrame2.button((GuiGraphicsExtractor)obj, "servers", f31, obj7, 122.0F, 40.0F, "list", "К серверам", 0, true, task2);
        MenuInteractionFrame menuInteractionFrame = ((DisconnectedScreen)screen).interactionFrame;
        String str5 = "reconnect";
        float f32 = 987.0F;
        float f33 = 180.0F;
        float f34 = 40.0F;
        String str6 = "refresh";
        String str7 = "Переподключиться";
        byte b2 = 1;
        boolean flag;
        if (((DisconnectedScreen)screen).serverData != null && ((DisconnectedScreen)screen).serverAddress != null) {
            flag = true;
        } else {
            flag = false;
        }

        Runnable obj8 = sessionReconnectAction((DisconnectedScreen)screen);
        menuInteractionFrame.button((GuiGraphicsExtractor)obj, str5, f32, obj7, f33, f34, str6, str7, b2, flag, obj8);
    }

    public static void drawConnectionFailureImpl(Object screen, Object graphics) {
        float obj2 = 230.0F;
        float f = 960.0F - obj2;
        float f2 = 64.0F;
        float f3 = 460.0F - f2;
        float f4 = f + 32.0F;
        int i = ((DisconnectedScreen)screen).reasonLines.size();
        float f5 = Math.min(8, i) * 18.0F;
        float f6 = 34.0F + f5;
        String connectionHint = ((DisconnectedScreen)screen).connectionHint;
        byte b;
        if (connectionHint != null) {
            b = 22;
        } else {
            b = 4;
        }

        float obj3 = b;
        float f7 = f6 + obj3 + 10.0F;
        boolean versionMismatch = ((DisconnectedScreen)screen).versionMismatch;
        float f8;
        if (versionMismatch) {
            f8 = 135.0F;
        } else {
            f8 = f7 + 20.0F + 44.0F;
        }

        float obj4 = 228.0F + f8 + 10.0F;
        float f9 = obj4 + 40.0F + 32.0F;
        float f10 = f9 / 2.0F;
        float f11 = 540.0F - f10;
        float f12 = Math.max(12.0F, f11);
        UiDrawing.glass((GuiGraphicsExtractor)graphics, f, f12, 460.0F, f9, 22.0F, -267382247);
        float f13 = f12 + 32.0F;
        ServerData serverData = ((DisconnectedScreen)screen).serverData;
        float f14 = f13 + 32.0F;
        UiComponent2.serverBadge((GuiGraphicsExtractor)graphics, serverData, 960.0F, f14, 64.0F);
        float f15 = f13 + 64.0F - 14.0F;
        GuiShapeRenderer shapes = MenuInteractionFrame.SHAPES;
        float f16 = 975.0F;
        float f17 = f15 - 3.0F;
        shapes.render191((GuiGraphicsExtractor)graphics, f16, f17, 28.0F, 28.0F, 14.0F, -15921907);
        GuiShapeRenderer shapes2 = MenuInteractionFrame.SHAPES;
        int i2 = MenuInteractionFrame.danger();
        shapes2.render191((GuiGraphicsExtractor)graphics, 978.0F, f15, 22.0F, 22.0F, 11.0F, i2);
        float f18 = 983.5F;
        float f19 = f15 + 5.5F;
        UiDrawing.icon((GuiGraphicsExtractor)graphics, "x", f18, f19, 11.0F, -1);
        float f20 = f13 + 64.0F + 20.0F;
        FontRenderer.Face face = UiDrawing.face16;
        float f21 = f20 + 14.0F;
        int i3 = UiDrawing.white(0.97F);
        UiDrawing.measure8((GuiGraphicsExtractor)graphics, face, "Не удалось подключиться", 960.0F, f21, 22.0F, i3);
        float f22 = f20 + 33.0F;
        ServerData serverData2 = ((DisconnectedScreen)screen).serverData;
        String str;
        if (serverData2 != null) {
            str = ((DisconnectedScreen)screen).serverData.ip;
        } else if (((DisconnectedScreen)screen).serverAddress != null) {
            str = ((DisconnectedScreen)screen).serverAddress.toString();
        } else {
            str = "";
        }

        boolean obj = ClientSupport17.loaded();
        boolean flag = obj;
        String str2;
        if (flag && !ClientSupport17.targetName().isEmpty()) {
            str2 = ClientSupport17.targetName();
        } else {
            str2 = SharedConstants.getCurrentVersion().name();
        }

        FontRenderer.Face obj5 = UiDrawing.face14;
        boolean empty = str.isEmpty();
        String str3;
        if (empty) {
            str3 = str2;
        } else {
            str3 = (str + " · " + str2);
        }

        float obj6 = f22 + 8.5F;
        int i4 = UiDrawing.white(0.5F);
        UiDrawing.measure8((GuiGraphicsExtractor)graphics, obj5, str3, 960.0F, obj6, 13.0F, i4);
        float f23 = f22 + 35.0F;
        boolean versionMismatch2 = ((DisconnectedScreen)screen).versionMismatch;
        String str4;
        if (versionMismatch2) {
            str4 = "Клиент несовместим";
        } else {
            str4 = "Ошибка подключения";
        }

        float obj7 = UiDrawing.width(UiDrawing.face15, str4, 13.0F);
        float f24 = 30.0F + obj7 + 12.0F;
        GuiShapeRenderer shapes3 = MenuInteractionFrame.SHAPES;
        float f25 = f24 / 2.0F;
        float f26 = 960.0F - f25;
        int i5 = MenuTheme.computeIndex11(MenuInteractionFrame.danger(), 0.12F);
        shapes3.render191((GuiGraphicsExtractor)graphics, f26, f23, f24, 28.0F, 14.0F, i5);
        float f27 = f24 / 2.0F;
        float f28 = 960.0F - f27 + 10.0F;
        float f29 = f23 + 7.0F;
        int i6 = MenuInteractionFrame.danger();
        UiDrawing.icon((GuiGraphicsExtractor)graphics, "alert", f28, f29, 14.0F, i6);
        FontRenderer.Face face2 = UiDrawing.face15;
        float f30 = f24 / 2.0F;
        float f31 = 960.0F - f30 + 30.0F;
        float f32 = f23 + 14.0F;
        int i7 = MenuInteractionFrame.danger();
        UiDrawing.text((GuiGraphicsExtractor)graphics, face2, str4, f31, f32, 13.0F, i7);
        float f33 = f23 + 44.0F;
        boolean flag2;
        boolean flag3;
        if (((DisconnectedScreen)screen).serverData != null && ((DisconnectedScreen)screen).serverAddress != null) {
            flag2 = true;
            flag3 = true;
        } else {
            flag2 = false;
            flag3 = false;
        }

        boolean versionMismatch3 = ((DisconnectedScreen)screen).versionMismatch;
        if (versionMismatch3) {
            String obj8;
            if (((DisconnectedScreen)screen).serverData != null
                && ((DisconnectedScreen)screen).serverData.version != null
                && !((DisconnectedScreen)screen).serverData.version.getString().isBlank()) {
                obj8 = ((DisconnectedScreen)screen).serverData.version.getString();
            } else {
                obj8 = "—";
            }

            int obj9 = MenuInteractionFrame.danger();
            UiDrawing.execStep267(graphics, f4, f33, "Твоя версия", str2, obj9);
            f26 = f4 + 191.0F;
            float f34 = f33 + 16.5F;
            int i8 = UiDrawing.white(0.35F);
            UiDrawing.icon((GuiGraphicsExtractor)graphics, "arrow-right", f26, f34, 12.0F, i8);
            f28 = f4 + 215.0F;
            String str5 = UiDrawing.resolveLabel5(UiDrawing.face16, obj8, 13.0F, 160.0F);
            i6 = MenuInteractionFrame.good();
            UiDrawing.execStep267(graphics, f28, f33, "Сервер принимает", str5, i6);
            float f35 = f33 + 61.0F;
            String str6;
            if (flag) {
                str6 = "Выбери подходящую версию в ViaFabric — клиент переподключится сам";
            } else {
                str6 = "Установи ViaFabric, чтобы зайти с другой версией";
            }

            FontRenderer.Face obj10 = UiDrawing.face14;
            String str7 = UiDrawing.resolveLabel5(UiDrawing.face14, str6, 12.0F, f3);
            float f36 = f35 + 7.0F;
            int i9 = UiDrawing.white(0.42F);
            UiDrawing.text((GuiGraphicsExtractor)graphics, obj10, str7, f4, f36, 12.0F, i9);
            f24 = f35 + 30.0F;
            MenuInteractionFrame interactionFrame = ((DisconnectedScreen)screen).interactionFrame;
            String str8;
            if (flag) {
                str8 = "Сменить версию";
            } else {
                str8 = "Открыть моды";
            }

            Runnable obj11 = compatibilitySettingsAction((DisconnectedScreen)screen, obj);
            interactionFrame.button((GuiGraphicsExtractor)graphics, "via", f4, f24, f3, 44.0F, "layers", str8, 1, true, obj11);
        } else {
            float obj12 = reasonCardImpl(screen, graphics, f4, f33, f3) + 20.0F;
            f24 = f33 + obj12;
            MenuInteractionFrame interactionFrame2 = ((DisconnectedScreen)screen).interactionFrame;
            Runnable task = retryAction((DisconnectedScreen)screen);
            interactionFrame2.button((GuiGraphicsExtractor)graphics, "retry", f4, f24, f3, 44.0F, "refresh", "Повторить", 1, flag2, task);
            if (flag3
                && ((DisconnectedScreen)screen).retryDelaySeconds > 0
                && !((DisconnectedScreen)screen).hasInteracted
                && !((DisconnectedScreen)screen).autoReconnectAttempted) {
                long obj13 = System.nanoTime();
                long createdNanos = ((DisconnectedScreen)screen).interactionFrame.createdNanos;
                float f37 = (float)(obj13 - createdNanos) / 1.0E9F;
                float f38 = ((DisconnectedScreen)screen).retryDelaySeconds - f37;
                int i10 = f38 != 0.0F ? (!Float.isNaN(f38) && !Float.isNaN(0.0F) ? Float.compare(f38, 0.0F) : 1) : 0;
                if (i10 <= 0) {
                    ((DisconnectedScreen)screen).autoReconnectAttempted = true;
                    reconnectImpl(screen);
                } else {
                    int obj14 = (int)Math.ceil(f38);
                    String str9 = ("через " + obj14 + " с");
                    FontRenderer.Face face3 = UiDrawing.face15;
                    float f39 = f4 + f3 - 14.0F;
                    float f40 = UiDrawing.width(UiDrawing.face15, str9, 12.0F);
                    float f41 = f39 - f40;
                    float f42 = f24 + 22.0F;
                    int i11 = MenuTheme.computeIndex11(UiDrawing.computeIndex36(), 0.5F);
                    UiDrawing.text((GuiGraphicsExtractor)graphics, face3, str9, f41, f42, 12.0F, i11);
                    ScreenRectangle screenRectangle = MenuInteractionFrame.SHAPES.resolveScreenRectangle2();
                    MenuInteractionFrame.SHAPES.render185((GuiGraphicsExtractor)graphics, f4, f24, f3, 44.0F);
                    GuiShapeRenderer shapes4 = MenuInteractionFrame.SHAPES;
                    float f43 = f24 + 41.0F;
                    float retryDelaySeconds = ((DisconnectedScreen)screen).retryDelaySeconds;
                    float f44 = f37 / retryDelaySeconds;
                    float f45 = Math.min(1.0F, f44);
                    float f46 = f3 * f45;
                    int i12 = MenuTheme.computeIndex11(UiDrawing.computeIndex36(), 0.28F);
                    shapes4.render191((GuiGraphicsExtractor)graphics, f4, f43, f46, 3.0F, 0.0F, i12);
                    MenuInteractionFrame.SHAPES.draw40(screenRectangle);
                }
            }
        }

        float obj15 = f24 + 54.0F;
        f25 = (f3 - 10.0F) / 2.0F;
        if (((DisconnectedScreen)screen).versionMismatch) {
            MenuInteractionFrame interactionFrame3 = ((DisconnectedScreen)screen).interactionFrame;
            Runnable task2 = versionRetryAction((DisconnectedScreen)screen);
            interactionFrame3.button((GuiGraphicsExtractor)graphics, "retry2", f4, obj15, f25, 40.0F, "refresh", "Повторить", 0, flag2, task2);
        } else {
            MenuInteractionFrame interactionFrame4 = ((DisconnectedScreen)screen).interactionFrame;
            Runnable task3 = failureMenuAction((DisconnectedScreen)screen);
            interactionFrame4.button((GuiGraphicsExtractor)graphics, "menu", f4, obj15, f25, 40.0F, "home", "В меню", 0, true, task3);
        }

        MenuInteractionFrame interactionFrame5 = ((DisconnectedScreen)screen).interactionFrame;
        float f47 = f4 + f25 + 10.0F;
        Runnable task4 = failureServerListAction((DisconnectedScreen)screen);
        interactionFrame5.button((GuiGraphicsExtractor)graphics, "servers", f47, obj15, f25, 40.0F, "list", "К списку серверов", 0, true, task4);
    }

    public static float reasonCardImpl(Object screen, Object graphics, float x, float y, float width) {
        Object obj = screen;
        Object obj2 = graphics;
        float f = x;
        float f2 = y;
        int i = ((DisconnectedScreen)screen).reasonLines.size();
        float f3 = Math.min(8, i) * 18.0F;
        float f4 = 34.0F + f3;
        String connectionHint = ((DisconnectedScreen)screen).connectionHint;
        byte b;
        if (connectionHint != null) {
            b = 22;
        } else {
            b = 4;
        }

        float obj3 = b;
        float f5 = f4 + obj3 + 10.0F;
        GuiShapeRenderer shapes = MenuInteractionFrame.SHAPES;
        int i2 = UiDrawing.white(0.04F);
        shapes.render191((GuiGraphicsExtractor)graphics, x, y, width, f5, 12.0F, i2);
        GuiShapeRenderer shapes2 = MenuInteractionFrame.SHAPES;
        int i3 = UiDrawing.white(0.06F);
        shapes2.outline((GuiGraphicsExtractor)graphics, x, y, width, f5, 12.0F, i3, 1.25F);
        FontRenderer.Face face = UiDrawing.face14;
        float f6 = x + 14.0F;
        float f7 = y + 18.0F;
        int i4 = UiDrawing.white(0.45F);
        UiDrawing.text((GuiGraphicsExtractor)graphics, face, "Причина", f6, f7, 11.0F, i4);
        long l = System.currentTimeMillis();
        long copiedAtMillis = ((DisconnectedScreen)screen).copiedAtMillis;
        int i5 = Long.compare(l - copiedAtMillis, 1400L);
        boolean flag = i5 < 0;
        String str;
        if (flag) {
            str = "Скопировано";
        } else {
            str = "Копировать";
        }

        float obj4 = UiDrawing.width(UiDrawing.face14, str, 11.0F);
        float f8 = 15.0F + obj4;
        float f9 = x + width - 14.0F - f8;
        MenuInteractionFrame interactionFrame = ((DisconnectedScreen)screen).interactionFrame;
        float f10 = f9 - 4.0F;
        float f11 = y + 8.0F;
        float f12 = f8 + 8.0F;
        float f13 = interactionFrame.hover("copy", f10, f11, f12, 20.0F);
        String str2;
        if (flag) {
            str2 = "check";
        } else {
            str2 = "copy";
        }

        float obj5 = y + 13.0F;
        int i6;
        if (flag) {
            i6 = MenuInteractionFrame.good();
        } else {
            float obj6 = 0.4F * f13;
            i6 = UiDrawing.white(0.45F + obj6);
        }

        UiDrawing.icon((GuiGraphicsExtractor)graphics, str2, f9, obj5, 10.0F, i6);
        FontRenderer.Face face2 = UiDrawing.face14;
        float f14 = f9 + 15.0F;
        float f15 = y + 18.0F;
        int i7;
        if (flag) {
            i7 = MenuInteractionFrame.good();
        } else {
            float obj7 = 0.4F * f13;
            i7 = UiDrawing.white(0.45F + obj7);
        }

        UiDrawing.text((GuiGraphicsExtractor)graphics, face2, str, f14, f15, 11.0F, i7);
        MenuInteractionFrame interactionFrame2 = ((DisconnectedScreen)screen).interactionFrame;
        float f16 = f9 - 4.0F;
        float f17 = y + 8.0F;
        float f18 = f8 + 8.0F;
        Runnable task = copyReasonAction((DisconnectedScreen)screen);
        interactionFrame2.region(f16, f17, f18, 20.0F, task);
        float f19 = (((DisconnectedScreen)screen).reasonLines.size() - 8) * 18.0F;
        float f20 = Math.max(0.0F, f19);
        float reasonScrollTarget = ((DisconnectedScreen)screen).reasonScrollTarget;
        float f21 = Math.min(f20, reasonScrollTarget);
        float reasonScrollTarget2 = Math.max(0.0F, f21);
        ((DisconnectedScreen)screen).reasonScrollTarget = reasonScrollTarget2;
        MenuInteractionFrame interactionFrame3 = ((DisconnectedScreen)screen).interactionFrame;
        float reasonScrollTarget3 = ((DisconnectedScreen)screen).reasonScrollTarget;
        float reasonScroll = interactionFrame3.anim("reason.scroll", reasonScrollTarget3, 18.0F);
        ((DisconnectedScreen)screen).reasonScroll = reasonScroll;
        ((DisconnectedScreen)screen).reasonViewportX = x;
        float reasonViewportY = y + 28.0F;
        ((DisconnectedScreen)screen).reasonViewportY = reasonViewportY;
        ((DisconnectedScreen)screen).reasonViewportWidth = width;
        float reasonViewportHeight = f3 + 4.0F;
        ((DisconnectedScreen)screen).reasonViewportHeight = reasonViewportHeight;
        ScreenRectangle screenRectangle = MenuInteractionFrame.SHAPES.resolveScreenRectangle2();
        int i8 = f20 != 0.0F ? (!Float.isNaN(f20) && !Float.isNaN(0.0F) ? Float.compare(f20, 0.0F) : -1) : 0;
        if (i8 > 0) {
            GuiShapeRenderer shapes3 = MenuInteractionFrame.SHAPES;
            float f22 = x + 1.0F;
            float f23 = y + 30.0F;
            float f24 = width - 2.0F;
            shapes3.render185((GuiGraphicsExtractor)graphics, f22, f23, f24, f3);
        }

        int obj8 = (int)(((DisconnectedScreen)screen).reasonScroll / 18.0F) - 1;
        int i9 = Math.max(0, obj8);
        int i10 = ((DisconnectedScreen)screen).reasonLines.size();
        int i11 = i9 + 8 + 3;

        for (int i12 = Math.min(i10, i11); i9 < i12; i9++) {
            FontRenderer.Face obj9 = UiDrawing.face15;
            Object obj10 = ((DisconnectedScreen)obj).reasonLines.get(i9);
            String str3 = (String)obj10;
            float f25 = f + 14.0F;
            float f26 = f2 + 30.0F + 9.0F;
            float f27 = i9 * 18.0F;
            float f28 = f26 + f27;
            float reasonScroll2 = ((DisconnectedScreen)obj).reasonScroll;
            float f29 = f28 - reasonScroll2;
            int i13 = UiDrawing.white(0.92F);
            UiDrawing.text((GuiGraphicsExtractor)obj2, obj9, str3, f25, f29, 13.0F, i13);
        }

        int obj11 = f20 != 0.0F ? (!Float.isNaN(f20) && !Float.isNaN(0.0F) ? Float.compare(f20, 0.0F) : -1) : 0;
        if (obj11 > 0) {
            MenuInteractionFrame.SHAPES.draw40(screenRectangle);
            float f30 = f3 - 4.0F;
            float f31 = f30 * 8.0F;
            float f32 = ((DisconnectedScreen)obj).reasonLines.size();
            float f33 = f31 / f32;
            float f34 = Math.max(18.0F, f33);
            float f35 = f2 + 32.0F;
            float f36 = f30 - f34;
            float f37 = ((DisconnectedScreen)obj).reasonScroll / f20;
            float f38 = f36 * f37;
            float f39 = f35 + f38;
            GuiShapeRenderer shapes4 = MenuInteractionFrame.SHAPES;
            float f40 = f + width - 8.0F;
            float f41 = f2 + 32.0F;
            int i14 = UiDrawing.white(0.05F);
            shapes4.render191((GuiGraphicsExtractor)obj2, f40, f41, 3.0F, f30, 1.5F, i14);
            GuiShapeRenderer shapes5 = MenuInteractionFrame.SHAPES;
            float f42 = f + width - 8.0F;
            MenuInteractionFrame interactionFrame4 = ((DisconnectedScreen)obj).interactionFrame;
            float reasonViewportX = ((DisconnectedScreen)obj).reasonViewportX;
            float reasonViewportY2 = ((DisconnectedScreen)obj).reasonViewportY;
            float reasonViewportWidth = ((DisconnectedScreen)obj).reasonViewportWidth;
            float reasonViewportHeight2 = ((DisconnectedScreen)obj).reasonViewportHeight;
            float f43 = interactionFrame4.hover("reason", reasonViewportX, reasonViewportY2, reasonViewportWidth, reasonViewportHeight2);
            float f44 = 0.2F * f43;
            int i15 = UiDrawing.white(0.3F + f44);
            shapes5.render191((GuiGraphicsExtractor)obj2, f42, f39, 3.0F, f34, 1.5F, i15);
        }

        if (((DisconnectedScreen)obj).connectionHint != null) {
            FontRenderer.Face obj12 = UiDrawing.face14;
            FontRenderer.Face face3 = UiDrawing.face14;
            String connectionHint2 = ((DisconnectedScreen)obj).connectionHint;
            float f45 = width - 28.0F;
            String str4 = UiDrawing.resolveLabel5(face3, connectionHint2, 12.0F, f45);
            float f46 = f + 14.0F;
            float f47 = f2 + 30.0F + f3 + 12.0F;
            int i16 = UiDrawing.white(0.42F);
            UiDrawing.text((GuiGraphicsExtractor)obj2, obj12, str4, f46, f47, 12.0F, i16);
        }

        return f5;
    }

    public static void serverBadgeImpl(Object screen, Object graphics, float x, float y, boolean failed) {
        boolean obj = failed;
        ServerData serverData = ((DisconnectedScreen)screen).serverData;
        float f = y + 28.0F;
        UiComponent2.serverBadge((GuiGraphicsExtractor)graphics, serverData, x, f, 56.0F);
        float f2 = x - 28.0F;
        byte b;
        if (obj) {
            b = 40;
        } else {
            b = 38;
        }

        float obj2 = b;
        float f3 = f2 + obj2;
        byte b2;
        if (obj) {
            b2 = 40;
        } else {
            b2 = 38;
        }

        float obj3 = b2;
        float f4 = y + obj3;
        float f5;
        if (obj) {
            f5 = 24.0F;
        } else {
            f5 = 26.0F;
        }

        GuiShapeRenderer shapes = MenuInteractionFrame.SHAPES;
        float f6 = f3 - 2.0F;
        float f7 = f4 - 2.0F;
        float f8 = f5 + 4.0F;
        float f9 = f5 + 4.0F;
        float f10 = (f5 + 4.0F) / 2.0F;
        shapes.render191((GuiGraphicsExtractor)graphics, f6, f7, f8, f9, f10, -15724007);
        GuiShapeRenderer shapes2 = MenuInteractionFrame.SHAPES;
        float f11 = f5 / 2.0F;
        int i;
        if (obj) {
            i = MenuInteractionFrame.danger();
        } else {
            i = MenuInteractionFrame.warn();
        }

        shapes2.render191((GuiGraphicsExtractor)graphics, f3, f4, f5, f5, f11, i);
        String str;
        if (obj) {
            str = "x";
        } else {
            str = "unplug";
        }

        byte obj4;
        if (obj) {
            obj4 = 12;
        } else {
            obj4 = 13;
        }

        float obj5 = obj4;
        float f12 = (f5 - obj5) / 2.0F;
        float f13 = f3 + f12;
        byte b3;
        if (obj) {
            b3 = 12;
        } else {
            b3 = 13;
        }

        float obj6 = b3;
        float f14 = (f5 - obj6) / 2.0F;
        float f15 = f4 + f14;
        float f16;
        if (obj) {
            f16 = 12.0F;
        } else {
            f16 = 13.0F;
        }

        UiDrawing.icon((GuiGraphicsExtractor)graphics, str, f13, f15, f16, -15068150);
    }

    public static Runnable makeReturn446(DisconnectedScreen disconnectedScreen) {
        return () -> { DisconnectedScreen.writeValue546(disconnectedScreen); };
    }

    public static Runnable makeReturn447(DisconnectedScreen disconnectedScreen) {
        return () -> { DisconnectedScreen.writeValue547(disconnectedScreen); };
    }

    public static Runnable makeReturn448(DisconnectedScreen disconnectedScreen) {
        return () -> { DisconnectedScreen.writeValue548(disconnectedScreen); };
    }

    public static Runnable makeReturn449(DisconnectedScreen disconnectedScreen) {
        return () -> { DisconnectedScreen.writeValue549(disconnectedScreen); };
    }

    public static Runnable makeReturn450(DisconnectedScreen disconnectedScreen, boolean flag) {
        return () -> { DisconnectedScreen.writeValue550(disconnectedScreen, flag); };
    }

    public static Runnable makeReturn451(DisconnectedScreen disconnectedScreen) {
        return () -> { DisconnectedScreen.writeValue549(disconnectedScreen); };
    }

    public static Runnable makeReturn452(DisconnectedScreen disconnectedScreen) {
        return () -> { DisconnectedScreen.writeValue549(disconnectedScreen); };
    }

    public static Runnable makeReturn453(DisconnectedScreen disconnectedScreen) {
        return () -> { DisconnectedScreen.writeValue547(disconnectedScreen); };
    }

    public static Runnable makeReturn454(DisconnectedScreen disconnectedScreen) {
        return () -> { DisconnectedScreen.writeValue548(disconnectedScreen); };
    }

    public static void writeValue546(DisconnectedScreen disconnectedScreen) {
        disconnectedScreen.lmb_reasonCard_0();
    }

    public static void writeValue547(DisconnectedScreen disconnectedScreen) {
        disconnectedScreen.showTitle();
    }

    public static void writeValue548(DisconnectedScreen disconnectedScreen) {
        disconnectedScreen.showServerList();
    }

    public static void writeValue549(DisconnectedScreen disconnectedScreen) {
        disconnectedScreen.reconnect();
    }

    public static void writeValue550(DisconnectedScreen disconnectedScreen, boolean flag) {
        disconnectedScreen.lmb_drawFailed_0(flag);
    }

}
