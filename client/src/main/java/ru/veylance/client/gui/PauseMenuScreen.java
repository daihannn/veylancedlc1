package ru.veylance.client.gui;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.util.ClientSessionStats;
import ru.veylance.client.util.UiComponent2;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import ru.veylance.mixin.PauseScreenAccessor;
import ru.veylance.client.util.RecordSupport;

public final class PauseMenuScreen extends Screen {
    private static final GuiShapeRenderer SHAPES;
    private static final int GOOD_COLOR = -11870592;
    private static final int WARNING_COLOR = -11413;
    private static final int DANGER_COLOR = -365710;
    private static long levelChangedAtMillis;
    private static Object trackedLevel;
    private final PauseScreen vanillaScreen;
    private final Map animations = new HashMap();
    private List clickRegions = List.of();
    private final List buildingRegions = new ArrayList();
    private long openedAtNanos;
    private long lastFrameAtNanos;
    private float mouseX;
    private float mouseY;
    private MenuTheme.Layout layout;
    private long closingAtNanos;
    private float savedOpacity;

    public PauseMenuScreen(PauseScreen vanillaScreen) {
        super(Component.translatable("menu.game"));
        this.vanillaScreen = vanillaScreen;
    }

    public static void track(Minecraft minecraft) {
        if (minecraft.level != trackedLevel) {
            trackedLevel = minecraft.level;
            levelChangedAtMillis = System.currentTimeMillis();
        }
    }

    @Override
    protected void init() {
        this.vanillaScreen.init(this.width, this.height);
        if (this.openedAtNanos == 0L) {
            this.openedAtNanos = System.nanoTime();
        }
    }

    private Button findVanillaButton(String translationKey) {
        String string = Component.translatable(translationKey).getString();

        for (GuiEventListener guiEventListener : this.vanillaScreen.children()) {
            if (guiEventListener instanceof Button button && button.getMessage().getString().equals(string)) {
                return button;
            }
        }

        return null;
    }

    private void pressVanillaButton(Button button) {
        if (button != null && button.active) {
            button.onPress(new KeyEvent(40, 0, 0));
        }
    }

    private float anim(String key, float target, float deltaSeconds, float rate) {
        float obj = MenuTheme.approach((Float)this.animations.getOrDefault(key, target), target, deltaSeconds, rate);
        this.animations.put(key, obj);
        return obj;
    }

    private float hover(String key, float x, float y, float width, float height, float deltaSeconds) {
        return this.anim(
            "h." + key, this.mouseX >= x && this.mouseX < x + width && this.mouseY >= y && this.mouseY < y + height ? 1.0F : 0.0F, deltaSeconds, 16.0F
        );
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        long lastFrameAtNanos = System.nanoTime();
        float f = this.lastFrameAtNanos == 0L ? 0.016F : Math.min(0.05F, (float)(lastFrameAtNanos - this.lastFrameAtNanos) / 1.0E9F);
        this.lastFrameAtNanos = lastFrameAtNanos;
        UiComponent2.dim(graphics, this.closingAtNanos != 0L ? this.transitionProgress(0) * 0.5F + this.transitionProgress(4) * 0.5F : this.transitionProgress(0));
        this.layout = MenuTheme.layout(graphics.guiWidth(), graphics.guiHeight());
        MenuTheme.begin(graphics, this.layout);
        this.mouseX = this.layout.x(mouseX);
        this.mouseY = this.layout.y(mouseY);
        this.buildingRegions.clear();
        float f2 = SHAPES.opacity();
        SHAPES.draw41(f2 * 1.0F);
        this.draw(graphics, f, 1.0F);
        if (this.closingAtNanos != 0L && this.transitionProgress(4) <= 0.001F) {
            this.closingAtNanos = 0L;
            this.minecraft.gui.setScreen(null);
        }

        SHAPES.draw41(f2);
        this.clickRegions = List.copyOf(this.buildingRegions);
        MenuTheme.end(graphics);
    }

    private void draw(GuiGraphicsExtractor graphics, float deltaSeconds, float unusedArgument) {
        float obj = 700.0F;
        float f = 464.0F;
        float f2 = 374.0F;
        float f3 = 540.0F - f2 / 2.0F;
        this.beginSection(graphics, 0);
        UiDrawing.glass(graphics, obj, f3, 520.0F, f2, 22.0F, -619967475);
        SHAPES.outline(graphics, obj, f3, 520.0F, f2, 22.0F, 352321535, 1.0F);
        float f4 = obj + 28.0F;
        float f5 = f3 + 28.0F;
        this.drawHeader(graphics, f4, f5, f);
        this.endSection(graphics);
        f5 += 60.0F;
        this.beginSection(graphics, 1);
        float f6 = this.hover("back", f4, f5, f, 46.0F, deltaSeconds);
        SHAPES.render191(graphics, f4, f5, f, 46.0F, 11.0F, UiDrawing.mix(-1, -1776409, f6));
        float f7 = 22.0F + UiDrawing.width(UiDrawing.face16, "Вернуться к игре", 14.0F);
        UiDrawing.icon(graphics, "play", 960.0F - f7 / 2.0F + f6 * 2.0F, f5 + 17.0F, 12.0F, -16119286);
        UiDrawing.text(graphics, UiDrawing.face16, "Вернуться к игре", 960.0F - f7 / 2.0F + 22.0F, f5 + 23.0F, 14.0F, -16119286);
        this.buildingRegions.add(new PauseMenuScreen.Region(f4, f5, f, 46.0F, makeRunnable112(this)));
        f5 += 62.0F;
        this.endSection(graphics);
        this.beginSection(graphics, 2);
        float f8 = (f - 10.0F) / 2.0F;
        this.drawActionCard(graphics, "stats", f4, f5, f8, "bars", "Статистика", "Убийства, урон", makeRunnable113(this), deltaSeconds);
        this.drawActionCard(
            graphics, "opts", f4 + f8 + 10.0F, f5, f8, "sliders", "Настройки", "Графика, звук", makeRunnable114(this), deltaSeconds
        );
        f5 += 78.0F;
        this.endSection(graphics);
        this.beginSection(graphics, 3);
        this.drawSessionStats(graphics, f4, f5, f);
        float f10 = f5 + 78.0F;
        this.endSection(graphics);
        this.beginSection(graphics, 4);
        Button button = ((PauseScreenAccessor)this.vanillaScreen).veylance$disconnectButton();
        float f9 = this.hover("leave", f4, f10, f, 44.0F, deltaSeconds);
        SHAPES.render191(graphics, f4, f10, f, 44.0F, 11.0F, MenuTheme.computeIndex11(-365710, 0.1F + 0.08F * f9));
        SHAPES.outline(graphics, f4, f10, f, 44.0F, 11.0F, MenuTheme.computeIndex11(-365710, 0.35F + 0.2F * f9), 1.0F);
        String str = button != null ? button.getMessage().getString() : "Отключиться";
        if (this.minecraft.getCurrentServer() != null) {
            str = "Отключиться";
        }

        float obj2 = 23.0F + UiDrawing.width(UiDrawing.face16, str, 13.5F);
        UiDrawing.icon(graphics, "logout", 960.0F - obj2 / 2.0F, f10 + 14.5F, 15.0F, -365710);
        UiDrawing.text(graphics, UiDrawing.face16, str, 960.0F - obj2 / 2.0F + 23.0F, f10 + 22.0F, 13.5F, -365710);
        this.buildingRegions.add(new PauseMenuScreen.Region(f4, f10, f, 44.0F, makeRunnable115(this, button)));
        this.endSection(graphics);
    }

    private void drawHeader(GuiGraphicsExtractor graphics, float x, float y, float width) {
        ServerData currentServer = this.minecraft.getCurrentServer();
        IntegratedServer singleplayerServer = this.minecraft.getSingleplayerServer();
        String str = currentServer != null
            ? ClientSessionStats.name(currentServer)
            : (singleplayerServer != null ? singleplayerServer.getWorldData().getLevelName() : "Мир");
        if (currentServer != null) {
            UiComponent2.serverBadge(graphics, currentServer, x + 22.0F, y + 22.0F, 44.0F);
        } else {
            SHAPES.render191(graphics, x, y, 44.0F, 44.0F, 12.0F, -7631617);
            SHAPES.render186(graphics, x, y, 44.0F, 44.0F, 12.0F, -10398990, 1);
            UiDrawing.measure8(graphics, UiDrawing.face17, str.isEmpty() ? "?" : str.substring(0, 1).toUpperCase(), x + 22.0F, y + 22.0F, 19.0F, -1);
        }

        float obj = x + 58.0F;
        UiDrawing.text(graphics, UiDrawing.face16, "Пауза", obj, y + 12.0F, 22.0F, -723723);
        int i = this.ping();
        long l = Math.max(0L, (System.currentTimeMillis() - levelChangedAtMillis) / 1000L);
        float f2 = y + 34.0F;
        float f = obj + (UiDrawing.text(graphics, UiDrawing.face15, UiDrawing.resolveLabel5(UiDrawing.face15, str, 12.0F, 220.0F), obj, f2, 12.0F, -6645086) + 8.0F);
        if (i >= 0) {
            f += UiDrawing.text(graphics, UiDrawing.face15, "·", f, f2, 12.0F, -10592666) + 8.0F;
            f += UiDrawing.text(graphics, UiDrawing.face18, i + " ms", f, f2, 12.0F, i < 80 ? -11870592 : (i < 160 ? -11413 : -365710)) + 8.0F;
        }

        f += UiDrawing.text(graphics, UiDrawing.face15, "·", f, f2, 12.0F, -10592666) + 8.0F;
        UiDrawing.text(graphics, UiDrawing.face15, ClientSessionStats.time(l) + " в игре", f, f2, 12.0F, -6645086);
        float f3 = UiDrawing.width(UiDrawing.face18, "ESC", 10.0F) + 16.0F;
        SHAPES.render191(graphics, x + width - f3, y + 12.0F, f3, 20.0F, 6.0F, 268435455);
        SHAPES.outline(graphics, x + width - f3, y + 12.0F, f3, 20.0F, 6.0F, 352321535, 1.0F);
        UiDrawing.measure8(graphics, UiDrawing.face18, "ESC", x + width - f3 / 2.0F, y + 22.0F, 10.0F, -6645086);
    }

    private int ping() {
        if (this.minecraft.getCurrentServer() != null && this.minecraft.player != null) {
            PlayerInfo playerInfo = this.minecraft.player.connection.getPlayerInfo(this.minecraft.player.getUUID());
            return playerInfo == null ? -1 : playerInfo.getLatency();
        } else {
            return -1;
        }
    }

    private void drawSessionStats(GuiGraphicsExtractor graphics, float x, float y, float width) {
        SHAPES.render191(graphics, x, y, width, 62.0F, 11.0F, 150994943);
        SHAPES.outline(graphics, x, y, width, 62.0F, 11.0F, 352321535, 1.0F);
        int i = ClientSessionStats.kills();
        int i2 = ClientSessionStats.deaths();
        String str = i2 == 0 ? (i == 0 ? "—" : i + ".00") : String.format(Locale.ROOT, "%.2f", (float)i / i2);
        int i3 = this.minecraft.player == null ? 0 : this.minecraft.player.connection.getOnlinePlayers().size();
        String[][] strings = new String[][]{{"УБИЙСТВА", String.valueOf(i)}, {"СМЕРТИ", String.valueOf(i2)}, {"K/D", str}, {"ОНЛАЙН", String.valueOf(i3)}};
        float f = (width - 32.0F) / strings.length;

        for (int i4 = 0; i4 < strings.length; i4++) {
            float obj = x + 16.0F + i4 * f;
            boolean flag = i4 == strings.length - 1;
            int i5 = i4 == 2 && i2 >= 0 && i > i2 ? -11870592 : -723723;
            if (flag) {
                UiDrawing.measure10(graphics, UiDrawing.face18, strings[i4][0], x + width - 16.0F, y + 21.0F, 9.5F, -10592666);
                UiDrawing.measure10(graphics, UiDrawing.face16, strings[i4][1], x + width - 16.0F, y + 41.0F, 15.0F, i5);
            } else {
                UiDrawing.text(graphics, UiDrawing.face18, strings[i4][0], obj, y + 21.0F, 9.5F, -10592666);
                UiDrawing.text(graphics, UiDrawing.face16, strings[i4][1], obj, y + 41.0F, 15.0F, i5);
            }
        }
    }

    private float transitionProgress(int sectionIndex) {
        long obj = System.nanoTime();
        if (this.closingAtNanos != 0L) {
            float obj3 = ((float)(obj - this.closingAtNanos) / 1.0E9F - sectionIndex * 0.045F) / 0.2F;
            return 1.0F - MenuTheme.smooth(Math.max(0.0F, Math.min(1.0F, obj3)));
        } else {
            float obj2 = ((float)(obj - this.openedAtNanos) / 1.0E9F - sectionIndex * 0.06F) / 0.3F;
            return MenuTheme.smooth(Math.max(0.0F, Math.min(1.0F, obj2)));
        }
    }

    private void beginSection(GuiGraphicsExtractor graphics, int sectionIndex) {
        float obj = this.transitionProgress(sectionIndex);
        this.savedOpacity = SHAPES.opacity();
        SHAPES.draw41(this.savedOpacity * obj);
        graphics.pose().pushMatrix();
        graphics.pose().translate(0.0F, (1.0F - obj) * (this.closingAtNanos != 0L ? -10 : -14));
    }

    private void endSection(GuiGraphicsExtractor graphics) {
        graphics.pose().popMatrix();
        SHAPES.draw41(this.savedOpacity);
    }

    @Override
    public void onClose() {
        if (this.closingAtNanos == 0L) {
            this.closingAtNanos = System.nanoTime();
        }
    }

    private void drawActionCard(
        GuiGraphicsExtractor graphics,
        String key,
        float x,
        float y,
        float width,
        String icon,
        String title,
        String subtitle,
        Runnable action,
        float deltaSeconds
    ) {
        float obj = this.hover(key, x, y, width, 62.0F, deltaSeconds);
        SHAPES.render191(graphics, x, y, width, 62.0F, 11.0F, UiDrawing.mix(268435455, 452984831, obj));
        SHAPES.outline(graphics, x, y, width, 62.0F, 11.0F, 352321535, 1.0F);
        SHAPES.render191(graphics, x + 14.0F, y + 16.0F, 30.0F, 30.0F, 8.0F, 268435455);
        UiDrawing.icon(graphics, icon, x + 22.0F, y + 24.0F, 14.0F, -723723);
        UiDrawing.text(graphics, UiDrawing.face16, title, x + 56.0F + obj * 2.0F, y + 24.0F, 13.0F, -723723);
        UiDrawing.text(graphics, UiDrawing.face15, subtitle, x + 56.0F + obj * 2.0F, y + 40.0F, 11.5F, -10592666);
        this.buildingRegions.add(new PauseMenuScreen.Region(x, y, width, 62.0F, action));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 1 && this.layout != null) {
            float obj = this.layout.x(event.x());
            float f = this.layout.y(event.y());

            for (int i = this.clickRegions.size() - 1; i >= 0; i--) {
                PauseMenuScreen.Region obj2 = (PauseMenuScreen.Region)this.clickRegions.get(i);
                if (obj >= obj2.x() && obj < obj2.x() + obj2.w() && f >= obj2.y() && f < obj2.y() + obj2.h()) {
                    obj2.action().run();
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public void tick() {
        this.vanillaScreen.tick();
    }

    @Override
    public void removed() {
        this.vanillaScreen.removed();
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    private void lmb_draw_2(Button button) {
        if (button != null && button.active) {
            BackgroundClientManager.INSTANCE.process7(makeRunnable116(this, button));
        }
    }

    private void lmb_draw_3(Button button) {
        this.pressVanillaButton(button);
    }

    private void lmb_draw_1() {
        this.minecraft.gui.setScreen(new ClientOptionsScreen(this));
    }

    private void lmb_draw_0() {
        this.pressVanillaButton(this.findVanillaButton("gui.stats"));
    }

    public static Runnable makeRunnable112(PauseMenuScreen pauseMenuScreen) {
        return () -> { pauseMenuScreen.onClose(); };
    }

    public static Runnable makeRunnable113(PauseMenuScreen pauseMenuScreen) {
        return () -> { PauseMenuScreen.writeValue432(pauseMenuScreen); };
    }

    public static Runnable makeRunnable114(PauseMenuScreen pauseMenuScreen) {
        return () -> { PauseMenuScreen.writeValue433(pauseMenuScreen); };
    }

    public static Runnable makeRunnable115(PauseMenuScreen pauseMenuScreen, Button button) {
        return () -> { PauseMenuScreen.writeValue434(pauseMenuScreen, button); };
    }

    public static Runnable makeRunnable116(PauseMenuScreen pauseMenuScreen, Button button) {
        return () -> { PauseMenuScreen.readINSTANCE11(pauseMenuScreen, button); };
    }

    public static void writeValue432(PauseMenuScreen pauseMenuScreen) {
        pauseMenuScreen.lmb_draw_0();
    }

    public static void writeValue433(PauseMenuScreen pauseMenuScreen) {
        pauseMenuScreen.lmb_draw_1();
    }

    public static void writeValue434(PauseMenuScreen pauseMenuScreen, Button button) {
        pauseMenuScreen.lmb_draw_2(button);
    }

    public static void readINSTANCE11(PauseMenuScreen pauseMenuScreen, Button button) {
        pauseMenuScreen.lmb_draw_3(button);
    }

    static {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        SHAPES = instance;
    }

    public record Region(float x, float y, float w, float h, Runnable action) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, PauseMenuScreen.Region.class, "x;y;w;h;action", "1:x\n1:y\n1:w\n1:h\n1:action");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, PauseMenuScreen.Region.class, "x;y;w;h;action", "1:x\n1:y\n1:w\n1:h\n1:action");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, PauseMenuScreen.Region.class, "x;y;w;h;action", "1:x\n1:y\n1:w\n1:h\n1:action");
        }
    }
}
