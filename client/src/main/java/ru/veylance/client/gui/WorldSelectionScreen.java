package ru.veylance.client.gui;

import com.mojang.blaze3d.Blaze3D;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.ToLongFunction;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.FaviconTexture;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList.Builder;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList.WorldListEntry;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FileUtil;
import net.minecraft.util.Util;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.world.level.storage.LevelStorageSource.LevelStorageAccess;
import ru.veylance.mixin.WorldSelectionListAccessor;
import ru.veylance.mixin.WorldSelectionListWorldListEntryAccessor;
import ru.veylance.client.util.Exceptions;

public final class WorldSelectionScreen extends BaseMenuScreen {
    private static final float ratio696 = 600.0F;
    private static final float ratio697 = 120.0F;
    private static final float ratio698 = 1040.0F;
    private static final float ratio699 = 12.0F;
    private static final float ratio700 = 298.0F;
    private static final float ratio701 = 614.0F;
    private static final float ratio702 = 338.66666F;
    private static final float ratio703 = 176.0F;
    private static final float ratio704 = 252.0F;
    private static final float ratio705 = 264.0F;
    private static final float ratio706 = 298.0F;
    private static final float ratio707 = 350.0F;
    private static final float ratio708 = 912.0F;
    private static final float ratio709 = 562.0F;
    private static final float ratio710 = 1200.0F;
    private static final float ratio711 = 338.66666F;
    private static final String[] labelArray40;
    private int count306;
    private int count307;
    private boolean enabled116;
    private static final String[] labelArray41;
    private static final DateTimeFormatter dateTimeFormatter6;
    private static final Map table51;
    private WorldSelectionList worldSelectionList1;
    private CompletableFuture completableFuture1;
    private List entries58;
    private final Map table52 = new LinkedHashMap();
    private String label274;
    private String label275 = "";
    private final BaseMenuScreen.Scroll scroll9 = new BaseMenuScreen.Scroll();
    private final MenuTextField menuTextField19;
    private float ratio712;
    private float ratio713;
    private float ratio714;
    private String label277;
    private boolean enabled117;
    private String label278;
    private String label280;
    private long stamp111;

    public WorldSelectionScreen(Screen screen) {
        super(Component.translatable("selectWorld.title"), screen);
        BaseMenuScreen.Scroll scroll = this.scroll9;
        Objects.requireNonNull(this.scroll9);
        this.menuTextField19 = new MenuTextField("Поиск миров", 64, makeRunnable96(scroll));
        this.ratio713 = 1.0F;
        this.label277 = "";
        this.entries16.add(this.menuTextField19);
    }

    @Override
    protected void init() {
        if (this.worldSelectionList1 == null) {
            this.worldSelectionList1 = new Builder(this.minecraft, this).width(this.width).height(this.height).uploadWorld().build();
        }
    }

    private void process99() {
        CompletableFuture obj = ((WorldSelectionListAccessor)this.worldSelectionList1).veylance$pendingLevels();
        if (obj != this.completableFuture1) {
            this.completableFuture1 = obj;
        }

        if (this.completableFuture1 != null && this.completableFuture1.isDone()) {
            List obj2;
            try {
                obj2 = (List)(this.completableFuture1.getNow(List.of()));
            } catch (RuntimeException failure) {
                obj2 = List.of();
            }

            if (obj2 != this.entries58) {
                this.entries58 = obj2;
                LinkedHashMap linkedHashMap = new LinkedHashMap(this.table52);
                this.table52.clear();

                for (LevelSummary levelSummary : (Iterable<LevelSummary>)(Object)(obj2)) {
                    WorldSelectionScreen.Card obj3 = (WorldSelectionScreen.Card)linkedHashMap.remove(levelSummary.getLevelId());
                    WorldSelectionList worldSelectionList = this.worldSelectionList1;
                    Objects.requireNonNull(this.worldSelectionList1);
                    Objects.requireNonNull(worldSelectionList);
                    WorldSelectionScreen.Card card = new WorldSelectionScreen.Card(worldSelectionList.new WorldListEntry(this.worldSelectionList1, levelSummary));
                    if (obj3 != null) {
                        card.ratio693 = obj3.ratio693;
                        card.ratio694 = obj3.ratio694;
                        card.ratio695 = obj3.ratio695;
                        obj3.worldListEntry1.close();
                    }

                    this.table52.put(levelSummary.getLevelId(), card);
                    this.apply10(levelSummary.getLevelId());
                }

                linkedHashMap.values().forEach(((Consumer)((_p0) -> { WorldSelectionScreen.writeValue414((WorldSelectionScreen.Card)_p0); })));
                if (this.label274 != null && !this.table52.containsKey(this.label274)) {
                    this.label274 = null;
                }

                if (this.label274 == null && !this.table52.isEmpty()) {
                    this.label274 = (String)this.table52.keySet().iterator().next();
                }
            }
        }
    }

    private void apply10(String str) {
        if (!table51.containsKey(str)) {
            table51.put(str, -1L);
            Path path = this.minecraft.getLevelSource().getBaseDir().resolve(str);
            Util.ioPool().execute(makeRunnable97(path, str));
        }
    }

    private boolean check42(LevelSummary levelSummary, int i) {
        return switch (i) {
            case 1 -> !levelSummary.isHardcore() && levelSummary.getGameMode() == GameType.SURVIVAL;
            case 2 -> levelSummary.getGameMode() == GameType.CREATIVE;
            case 3 -> levelSummary.isHardcore();
            default -> true;
        };
    }

    private List resolveList14() {
        String obj = this.menuTextField19.label146.strip().toLowerCase(Locale.ROOT);
        ArrayList list = new ArrayList();

        for (WorldSelectionScreen.Card card : (Iterable<WorldSelectionScreen.Card>)(Object)(this.table52.values())) {
            if (this.check42(card.levelSummary1, this.count306)
                && (
                    obj.isEmpty()
                        || card.levelSummary1.getLevelName().toLowerCase(Locale.ROOT).contains(obj)
                        || card.levelSummary1.getLevelId().toLowerCase(Locale.ROOT).contains(obj)
                )) {
                list.add(card);
            }
        }

        if (this.count307 == 1) {
            list.sort(Comparator.comparing(((Function)((_p0) -> WorldSelectionScreen.readValue585((WorldSelectionScreen.Card)_p0)))));
        } else if (this.count307 == 2) {
            list.sort(Comparator.comparingLong(((ToLongFunction)((_p0) -> WorldSelectionScreen.readValue586((WorldSelectionScreen.Card)_p0)))));
        }

        return list;
    }

    @Override
    protected boolean themed() {
        return true;
    }

    @Override
    protected void drawPanel(GuiGraphicsExtractor graphics, float f, long l) {
        this.process99();
        int i = this.table52.size();
        long l2 = 0L;

        for (String str : (Iterable<String>)(Object)(this.table52.keySet())) {
            l2 += Math.max(0L, (Long)table51.getOrDefault(str, 0L));
        }

        String obj5 = this.entries58 == null ? "" : i + " " + plural(i, "мир", "мира", "миров") + (l2 > 0L ? " · " + size(l2) : "");
        this.chrome(graphics, 0, f);
        this.pageTitle(graphics, "Одиночная игра", this.enabled117 ? "Копируем мир…" : (this.label275.isEmpty() ? obj5 : this.label275));
        float f6 = 1800.0F;
        f6 -= this.tool(graphics, "create", f6, 218.0F, "plus", "Создать мир", null, 0, 1, f, makeRunnable98(this)) + 12.0F;
        f6 -= this.tool(graphics, "folder", f6, 218.0F, "folder", "Папка", null, 0, 0, f, makeRunnable99(this)) + 12.0F;
        this.pageField(graphics, this.menuTextField19, "search", f6 - 300.0F, 218.0F, 300.0F, 40.0F, f, l);
        String[] strings = new String[labelArray40.length];

        for (int i2 = 0; i2 < labelArray40.length; i2++) {
            int obj = 0;
            Iterator it = this.table52.values().iterator();

            while (it.hasNext()) {
                if (this.check42(((WorldSelectionScreen.Card)it.next()).levelSummary1, i2)) {
                    obj++;
                }
            }

            strings[i2] = String.valueOf(obj);
        }

        this.filters(graphics, "modes", labelArray40, strings, this.count306, 120.0F, 298.0F, f, makeIntConsumer6(this));
        String str2 = labelArray41[this.count307];
        float f7 = this.animate("order.w", 14.0F + UiDrawing.width(UiDrawing.face15, str2, 12.0F) + 8.0F + 12.0F + 12.0F, f, 14.0F);
        float f8 = 1160.0F - f7;
        float f9 = this.hover("order", f8, 298.0F, f7, 36.0F, f);
        float f2 = MenuTheme.smooth(this.animate("order.open", this.enabled116 ? 1.0F : 0.0F, f, 13.0F));
        this.glass(graphics, f8, 298.0F, f7, 36.0F, 10.0F);
        if (Math.max(f9, f2) > 0.01F) {
            guiShapeRenderer16.render191(graphics, f8, 298.0F, f7, 36.0F, 10.0F, tint(0.06F * Math.max(f9, f2)));
        }

        UiDrawing.measure11(graphics, "order.label", UiDrawing.face15, str2, f8 + 14.0F, 316.0F, 12.0F, MenuTheme.sub());
        graphics.pose().pushMatrix();
        graphics.pose().translate(f8 + f7 - 18.0F, 316.0F);
        graphics.pose().rotate((float) Math.PI * f2);
        UiDrawing.icon(graphics, "chevd", -6.0F, -6.0F, 12.0F, UiDrawing.mix(MenuTheme.mute(), UiDrawing.computeIndex47(), f2));
        graphics.pose().popMatrix();
        this.clickable(f8, 298.0F, f7, 36.0F, makeRunnable100(this), null);
        this.render112(graphics, f, l);
        this.render111(graphics, f);
        if (f2 > 0.01F) {
            float obj2 = (8 + labelArray41.length * 32) * f2;
            float f3 = 990.0F;
            if (this.enabled116) {
                this.clickable(0.0F, 0.0F, 1920.0F, 1080.0F, makeRunnable101(this), makeRunnable102(this));
            }

            float obj3 = guiShapeRenderer16.opacity();
            guiShapeRenderer16.draw41(obj3 * f2);
            MenuTheme.frostedGlass(graphics, f3, 340.0F, 170.0F, obj2, 10.0F, this.winFill(), -1, false);
            guiShapeRenderer16.render191(graphics, f3, 340.0F, 170.0F, obj2, 10.0F, MenuTheme.computeIndex11(UiDrawing.computeIndex50(), 0.35F));
            ScreenRectangle screenRectangle = guiShapeRenderer16.resolveScreenRectangle2();
            guiShapeRenderer16.render185(graphics, f3, 340.0F, 170.0F, obj2);

            for (int i3 = 0; i3 < labelArray41.length; i3++) {
                float obj4 = 344.0F + i3 * 32;
                float f4 = this.hover("order.row." + i3, f3 + 4.0F, obj4, 162.0F, 30.0F, f);
                float f5 = this.animate("order.on." + i3, this.count307 == i3 ? 1.0F : 0.0F, f, 14.0F);
                if (Math.max(f4, f5) > 0.01F) {
                    guiShapeRenderer16.render191(graphics, f3 + 4.0F, obj4, 162.0F, 30.0F, 7.0F, tint(0.06F + 0.06F * Math.max(f4, f5)));
                }

                UiDrawing.text(
                    graphics,
                    f5 > 0.5F ? UiDrawing.face16 : UiDrawing.face15,
                    labelArray41[i3],
                    f3 + 14.0F,
                    obj4 + 15.0F,
                    12.0F,
                    UiDrawing.mix(MenuTheme.sub(), UiDrawing.computeIndex47(), Math.max(f4, f5))
                );
                if (f5 > 0.01F) {
                    guiShapeRenderer16.draw41(obj3 * f2 * f5);
                    UiDrawing.icon(graphics, "check", f3 + 170.0F - 26.0F, obj4 + 9.0F, 12.0F, UiDrawing.computeIndex47());
                    guiShapeRenderer16.draw41(obj3 * f2);
                }

                if (this.enabled116) {
                    this.clickable(f3 + 4.0F, obj4, 162.0F, 30.0F, makeRunnable103(this, i3), null);
                }
            }

            guiShapeRenderer16.draw40(screenRectangle);
            guiShapeRenderer16.draw41(obj3);
        }
    }

    private void render112(GuiGraphicsExtractor graphics, float f, long l) {
        List obj = this.resolveList14();
        float f2 = compute77(obj.size() + 1);
        this.scroll9.clamp(f2, 562.0F);
        this.scroll9.animate(f);

        for (WorldSelectionScreen.Card card : (Iterable<WorldSelectionScreen.Card>)(Object)(this.table52.values())) {
            card.enabled115 = false;
        }

        for (int i = 0; i < obj.size(); i++) {
            WorldSelectionScreen.Card obj3 = (WorldSelectionScreen.Card)obj.get(i);
            float f3 = 120.0F + i % 3 * 350.66666F;
            float f4 = 350.0F + i / 3 * 264.0F - this.scroll9.ratio142;
            obj3.enabled115 = true;
            obj3.ratio693 = Float.isNaN(obj3.ratio693) ? f3 : MenuTheme.approach(obj3.ratio693, f3, f, 14.0F);
            obj3.ratio694 = Float.isNaN(obj3.ratio694) ? f4 : MenuTheme.approach(obj3.ratio694, f4, f, 14.0F);
        }

        guiShapeRenderer16.render184(graphics, 116.0F, 346.0F, 1048.0F, 570.0F);
        ScreenRectangle screenRectangle = guiShapeRenderer16.resolveScreenRectangle2();

        for (WorldSelectionScreen.Card card2 : (Iterable<WorldSelectionScreen.Card>)(Object)(this.table52.values())) {
            card2.ratio695 = MenuTheme.approach(card2.ratio695, card2.enabled115 ? 1.0F : 0.0F, f, 16.0F);
            if (!(card2.ratio695 < 0.01F) && !Float.isNaN(card2.ratio694) && !(card2.ratio694 + 252.0F < 350.0F) && !(card2.ratio694 > 912.0F)) {
                this.render110(graphics, card2, f);
                guiShapeRenderer16.draw40(screenRectangle);
            }
        }

        if (this.entries58 != null) {
            int obj4 = obj.size();
            float f9 = 120.0F + obj4 % 3 * 350.66666F;
            float f10 = 350.0F + obj4 / 3 * 264.0F - this.scroll9.ratio142;
            float f5 = this.animate("new.x", f9, f, 14.0F);
            float f6 = this.animate("new.y", f10, f, 14.0F);
            if (Math.abs(f5 - f9) > 400.0F) {
                f5 = f9;
            }

            float obj2 = this.hover("new", f5, f6, 338.66666F, 252.0F, f);
            guiShapeRenderer16.render191(graphics, f5, f6, 338.66666F, 252.0F, 5.0F, UiDrawing.mix(UiDrawing.computeIndex18(), tint(0.08F), obj2));

            float f7 = f5 + 169.33333F;
            float f8 = f6 + 126.0F;
            guiShapeRenderer16.render191(graphics, f7 - 20.0F, f8 - 38.0F, 40.0F, 40.0F, 12.0F, tint(0.1F + 0.05F * obj2));
            UiDrawing.render37(graphics, "plus", f7, f8 - 18.0F - obj2, 18.0F, UiDrawing.computeIndex47());
            UiDrawing.measure8(graphics, UiDrawing.face16, "Новый мир", f7, f8 + 16.0F, 13.0F, UiDrawing.computeIndex47());
            UiDrawing.measure8(graphics, UiDrawing.face15, "Режим, сид, правила", f7, f8 + 34.0F, 11.5F, MenuTheme.mute());
            this.clickable(f5, f6, 338.66666F, 252.0F, makeRunnable104(this), null);
        }

        guiShapeRenderer16.draw37();
        this.ratio713 = MenuTheme.approach(this.ratio713, this.entries58 == null ? 1.0F : 0.0F, f, 9.0F);
        if (this.ratio713 > 0.01F) {
            float obj5 = guiShapeRenderer16.opacity();
            guiShapeRenderer16.draw41(obj5 * MenuTheme.smooth(this.ratio713));
            spinner(graphics, 640.0F, 558.8F, 12.0F, UiDrawing.computeIndex47(), l);
            UiDrawing.measure8(graphics, UiDrawing.face15, "Загружаем миры…", 640.0F, 596.8F, 13.0F, MenuTheme.sub());
            guiShapeRenderer16.draw41(obj5);
        }

        if (f2 > 562.0F) {
            float obj6 = Math.max(36.0F, 315844.0F / f2);
            float f11 = 350.0F + (562.0F - obj6) * this.scroll9.ratio142 / (f2 - 562.0F);
            guiShapeRenderer16.render191(graphics, 1192.0F, f11, 3.0F, obj6, 1.5F, UiDrawing.line());
        }
    }

    private static void render109(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, int i) {
        float obj = 14.0F;

        for (float f5 = f + obj; f5 < f + f3 - obj; f5 += 9.0F) {
            float obj2 = Math.min(5.0F, f + f3 - obj - f5);
            guiShapeRenderer16.render191(graphics, f5, f2, obj2, 1.0F, 0.0F, i);
            guiShapeRenderer16.render191(graphics, f5, f2 + f4 - 1.0F, obj2, 1.0F, 0.0F, i);
        }

        for (float f6 = f2 + obj; f6 < f2 + f4 - obj; f6 += 9.0F) {
            float obj3 = Math.min(5.0F, f2 + f4 - obj - f6);
            guiShapeRenderer16.render191(graphics, f, f6, 1.0F, obj3, 0.0F, i);
            guiShapeRenderer16.render191(graphics, f + f3 - 1.0F, f6, 1.0F, obj3, 0.0F, i);
        }
    }

    private static String resolveLabel24(LevelSummary levelSummary) {
        return levelSummary.isHardcore() ? "Хардкор" : Component.translatable("gameMode." + levelSummary.getGameMode().getName()).getString();
    }

    private void render110(GuiGraphicsExtractor graphics, WorldSelectionScreen.Card card, float f) {
        LevelSummary obj = card.levelSummary1;
        String levelId = obj.getLevelId();
        float f2 = card.ratio693;
        float f3 = card.ratio694;
        float f4 = card.enabled115 && MenuTheme.inside(this.ratio144, this.ratio145, 116.0F, 350.0F, 1048.0F, 562.0F)
            ? this.hover("card:" + levelId, f2, f3, 338.66666F, 252.0F, f)
            : this.animate("card:" + levelId, 0.0F, f, 16.0F);
        float f5 = this.animate("selected:" + levelId, levelId.equals(this.label274) ? 1.0F : 0.0F, f, 12.0F);
        float f6 = MenuTheme.smooth(card.ratio695);
        float f7 = guiShapeRenderer16.opacity();
        float f8 = 0.95F + 0.05F * f6;
        guiShapeRenderer16.draw41(f7 * f6);
        graphics.pose().pushMatrix();
        graphics.pose().translate(f2 + 169.33333F, f3 + 126.0F);
        graphics.pose().scale(f8, f8);
        graphics.pose().translate(-f2 - 169.33333F, -f3 - 126.0F);
        this.glass(graphics, f2, f3, 338.66666F, 252.0F, 5.0F);
        if (f4 > 0.01F) {
            guiShapeRenderer16.render191(graphics, f2, f3, 338.66666F, 252.0F, 5.0F, tint(0.035F * f4));
        }

        if (f5 > 0.01F) {
            guiShapeRenderer16.render191(graphics, f2, f3, 338.66666F, 252.0F, 5.0F, MenuTheme.computeIndex11(ru.veylance.client.gui.VeylanceMenuStyle.ACCENT, 0.1F * f5));
        }

        guiShapeRenderer16.render185(graphics, f2, f3, 338.66666F, 176.0F);
        this.render114(graphics, card, f2, f3);
        String str = resolveLabel24(obj);
        float f9 = UiDrawing.width(UiDrawing.face16, str, 10.5F) + 14.0F;
        guiShapeRenderer16.render191(graphics, f2 + 10.0F, f3 + 10.0F, f9, 20.0F, 6.0F, -1946157056);
        UiDrawing.text(graphics, UiDrawing.face16, str, f2 + 17.0F, f3 + 20.0F, 10.5F, obj.isHardcore() ? -495247 : -1);
        float f10 = Math.max(f4, f5);
        if (f10 > 0.01F && obj.primaryActionActive()) {
            float obj2 = this.hover("playdot:" + levelId, f2 + 169.33333F - 20.0F, f3 + 88.0F - 20.0F, 40.0F, 40.0F, f);
            float f11 = 40.0F * (0.85F + 0.15F * MenuTheme.smooth(f10)) + obj2 * 3.0F;
            float f12 = f2 + 169.33333F - f11 / 2.0F;
            float f13 = f3 + 88.0F - f11 / 2.0F;
            float f14 = guiShapeRenderer16.opacity();
            guiShapeRenderer16.draw41(f14 * MenuTheme.smooth(f10));
            guiShapeRenderer16.render191(graphics, f12, f13, f11, f11, f11 / 2.0F, ru.veylance.client.gui.VeylanceMenuStyle.ACCENT);
            UiDrawing.icon(graphics, "play", f12 + f11 / 2.0F - 7.0F, f13 + f11 / 2.0F - 8.0F, 16.0F, UiDrawing.computeIndex36());
            guiShapeRenderer16.draw41(f14);
            if (f10 > 0.5F) {
                this.clickable(f12, f13, f11, f11, makeRunnable105(card), null);
            }
        }

        graphics.pose().popMatrix();
        graphics.pose().pushMatrix();
        graphics.pose().translate(f2 + 169.33333F, f3 + 126.0F);
        graphics.pose().scale(f8, f8);
        graphics.pose().translate(-f2 - 169.33333F, -f3 - 126.0F);
        guiShapeRenderer16.render184(graphics, 116.0F, 346.0F, 1048.0F, 570.0F);
        float f15 = f2 + 12.0F;
        float f16 = f3 + 176.0F + 20.0F;
        UiDrawing.text(graphics, UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, obj.getLevelName(), 14.0F, 314.66666F), f15, f16, 14.0F, UiDrawing.computeIndex47());
        if (!obj.isLocked() && !obj.requiresManualConversion() && obj.isCompatible() && !obj.isDisabled()) {
            UiDrawing.icon(graphics, "clock", f15, f16 + 13.0F, 11.0F, MenuTheme.mute());
            UiDrawing.text(graphics, UiDrawing.face15, resolveLabel23(obj.getLastPlayed()), f15 + 17.0F, f16 + 19.0F, 11.5F, MenuTheme.mute());
        } else {
            UiDrawing.text(graphics, UiDrawing.face15, UiDrawing.resolveLabel5(UiDrawing.face15, obj.getInfo().getString(), 11.5F, 314.66666F), f15, f16 + 19.0F, 11.5F, -495247);
        }

        float obj3 = f15 + (wchip(graphics, obj.getWorldVersionName().getString(), f15, f16 + 40.0F, MenuTheme.sub()) + 6.0F);
        long orDefault = (Long)(table51.getOrDefault(levelId, -1L));
        if (orDefault >= 0L) {
            wchip(graphics, size(orDefault), obj3, f16 + 40.0F, MenuTheme.sub());
        }

        graphics.pose().popMatrix();
        guiShapeRenderer16.draw41(f7);
    }

    private void render114(GuiGraphicsExtractor graphics, WorldSelectionScreen.Card card, float f, float f2) {
        FaviconTexture obj = ((WorldSelectionListWorldListEntryAccessor)(Object)card.worldListEntry1).veylance$icon();
        if (card.levelSummary1.getIcon() != null && obj != null && !obj.isClosed() && !obj.textureLocation().getPath().equals("textures/misc/unknown_server.png")) {
            float obj2 = 0.24015749F;
            guiShapeRenderer16.render190(graphics, obj.textureLocation(), f, f2, 338.66666F, 190.0F, 14.0F, 0.0F, 1.0F, obj2, obj2 + 0.56102365F, -1, false);
        } else {
            guiShapeRenderer16.render191(graphics, f, f2, 338.66666F, 190.0F, 14.0F, tint(0.06F));
            UiDrawing.icon(graphics, "cube", f + 169.33333F - 16.0F, f2 + 88.0F - 16.0F, 32.0F, tint(0.25F));
        }
    }

    private void render113(GuiGraphicsExtractor graphics, WorldSelectionScreen.Card card, float f, float f2, float f3, float f4) {
        FaviconTexture obj = ((WorldSelectionListWorldListEntryAccessor)(Object)card.worldListEntry1).veylance$icon();
        if (card.levelSummary1.getIcon() != null && obj != null && !obj.isClosed() && !obj.textureLocation().getPath().equals("textures/misc/unknown_server.png")) {
            float obj2 = 150.0F / f3 / f4;
            float f5 = (1.0F - 1.0F / f4) / 2.0F;
            float f6 = 0.5F - obj2 / 2.0F;
            guiShapeRenderer16.render190(graphics, obj.textureLocation(), f, f2, f3, 150.0F, 12.0F, f5, 1.0F - f5, f6, f6 + obj2, -1, false);
        } else {
            guiShapeRenderer16.render191(graphics, f, f2, f3, 150.0F, 12.0F, tint(0.06F));
            UiDrawing.render37(graphics, "cube", f + f3 / 2.0F, f2 + 75.0F, 36.0F, tint(0.25F));
        }
    }

    private void render111(GuiGraphicsExtractor graphics, float f) {
        WorldSelectionScreen.Card obj = this.label274 == null ? null : (WorldSelectionScreen.Card)this.table52.get(this.label274);
        this.ratio714 = MenuTheme.approach(this.ratio714, obj != null && this.entries58 != null ? 1.0F : 0.0F, f, 12.0F);
        if (obj != null) {
            this.label277 = this.label274;
        }

        WorldSelectionScreen.Card obj2 = (WorldSelectionScreen.Card)this.table52.get(this.label277);
        if (!this.table52.isEmpty()) this.glass(graphics, 1200.0F, 298.0F, 600.0F, 614.0F, 5.0F);
        float f2 = 1.0F - MenuTheme.smooth(this.ratio714);
        if (f2 > 0.01F && this.entries58 != null) {
            float obj3 = guiShapeRenderer16.opacity();
            guiShapeRenderer16.draw41(obj3 * f2);
            UiDrawing.render37(graphics, "cube", 1500.0F, 575.0F, 28.0F, MenuTheme.mute());
            UiDrawing.measure8(graphics, UiDrawing.face15, this.table52.isEmpty() ? "Создайте первый мир" : "Выберите мир из списка", 1500.0F, 615.0F, 14.0F, MenuTheme.sub());
            guiShapeRenderer16.draw41(obj3);
        }

        if (!(this.ratio714 < 0.01F) && obj2 != null) {
            LevelSummary obj5 = obj2.levelSummary1;
            float f3 = 326.0F;
            float f4 = guiShapeRenderer16.opacity();
            guiShapeRenderer16.draw41(f4 * MenuTheme.smooth(this.ratio714));
            if (!this.label277.equals(this.label278)) {
                this.label280 = this.label278;
                this.label278 = this.label277;
                this.stamp111 = System.nanoTime();
            }

            float obj4 = this.label280 == null ? 1.0F : Math.min(1.0F, (float)(System.nanoTime() - this.stamp111) / 3.8E8F);
            float f7 = 1.0F - (1.0F - obj4) * (1.0F - obj4) * (1.0F - obj4);
            float f5 = f4 * MenuTheme.smooth(this.ratio714);
            WorldSelectionScreen.Card card = this.label280 == null ? null : (WorldSelectionScreen.Card)this.table52.get(this.label280);
            if (card != null && f7 < 1.0F) {
                guiShapeRenderer16.draw41(f5 * (1.0F - f7));
                this.render113(graphics, card, 1228.0F, f3, 544.0F, 1.0F);
            } else if (f7 >= 1.0F) {
                this.label280 = null;
            }

            guiShapeRenderer16.draw41(f5 * f7);
            this.render113(graphics, obj2, 1228.0F, f3, 544.0F, 1.06F - 0.06F * f7);
            guiShapeRenderer16.draw41(f4 * MenuTheme.smooth(this.ratio714));
            f3 += 172.0F;
            UiDrawing.measure11(graphics, "det.name", UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, obj5.getLevelName(), 18.0F, 544.0F), 1228.0F, f3, 18.0F, UiDrawing.computeIndex47());
            UiDrawing.measure11(
                graphics,
                "det.folder",
                UiDrawing.face18,
                UiDrawing.resolveLabel5(UiDrawing.face18, "saves/" + obj5.getLevelId(), 10.5F, 544.0F),
                1228.0F,
                f3 + 20.0F,
                10.5F,
                MenuTheme.mute()
            );
            f3 += 46.0F;
            wdetail(graphics, "Режим", resolveLabel24(obj5), 1228.0F, f3, 544.0F, false, obj5.isHardcore() ? -495247 : UiDrawing.computeIndex47());
            wdetail(graphics, "Читы", obj5.hasCommands() ? "Включены" : "Выключены", 1228.0F, f3 + 30.0F, 544.0F, false, UiDrawing.computeIndex47());
            wdetail(graphics, "Версия", obj5.getWorldVersionName().getString(), 1228.0F, f3 + 60.0F, 544.0F, true, UiDrawing.computeIndex47());
            long orDefault = (Long)(table51.getOrDefault(obj5.getLevelId(), -1L));
            wdetail(graphics, "Размер", orDefault < 0L ? "…" : size(orDefault), 1228.0F, f3 + 90.0F, 544.0F, true, UiDrawing.computeIndex47());
            wdetail(graphics, "Последний вход", resolveLabel23(obj5.getLastPlayed()), 1228.0F, f3 + 120.0F, 544.0F, false, UiDrawing.computeIndex47());
            f3 += 146.0F;
            guiShapeRenderer16.render191(graphics, 1228.0F, f3, 544.0F, 1.0F, 0.0F, UiDrawing.line());
            f3 += 14.0F;
            boolean flag = obj != null && this.ratio714 > 0.5F;
            String str = obj5.requiresFileFixing() ? "Обновить" : "Играть";
            this.wbutton(
                graphics, "act.play", 1228.0F, f3, 544.0F, 42.0F, "play", str, 1, flag && obj5.primaryActionActive(), f, makeRunnable106(obj)
            );
            f3 += 50.0F;
            float f6 = 244.0F;
            this.wbutton(graphics, "act.edit", 1228.0F, f3, f6, 34.0F, "edit", "Изменить", 0, flag && obj5.canEdit(), f, makeRunnable107(obj));
            this.wbutton(
                graphics,
                "act.copy",
                1228.0F + f6 + 8.0F,
                f3,
                f6,
                34.0F,
                "copy",
                "Копия",
                0,
                flag && !this.enabled117 && !obj5.isLocked(),
                f,
                makeF4(this, obj)
            );
            this.wbutton(graphics, "act.delete", 1732.0F, f3, 40.0F, 34.0F, "trash", null, 2, flag && obj5.canDelete(), f, makeRunnable108(obj));
            guiShapeRenderer16.draw41(f4);
        }
    }

    private void copy(LevelSummary levelSummary) {
        this.enabled117 = true;
        this.label275 = "";
        Path baseDir = this.minecraft.getLevelSource().getBaseDir();
        String levelId = levelSummary.getLevelId();
        String str = levelSummary.getLevelName() + " (копия)";
        Util.ioPool().execute(makeRunnable109(this, baseDir, levelId, str));
    }

    private static String size(long l) {
        if (l >= 1073741824L) {
            return String.format(Locale.ROOT, "%.1f ГБ", (float)l / 1.0737418E9F);
        } else {
            return l >= 1048576L ? Math.round(l / 1048576.0) + " МБ" : Math.max(1L, Math.round(l / 1024.0)) + " КБ";
        }
    }

    private static String resolveLabel23(long l) {
        if (l <= 0L) {
            return "—";
        }

        Duration obj = Duration.between(Instant.ofEpochMilli(l), Instant.now());
        if (obj.toMinutes() < 1L) {
            return "только что";
        }

        if (obj.toMinutes() < 60L) {
            return obj.toMinutes() + " мин назад";
        }

        if (obj.toHours() < 24L) {
            return obj.toHours() + " ч назад";
        }

        ZonedDateTime obj2 = ZonedDateTime.ofInstant(Instant.ofEpochMilli(l), ZoneId.systemDefault());
        LocalDate localDate = LocalDate.now();
        if (obj2.toLocalDate().equals(localDate.minusDays(1L))) {
            return "вчера";
        }

        long obj3 = obj.toDays();
        return obj3 < 7L ? obj3 + " " + plural((int)obj3, "день", "дня", "дней") + " назад" : dateTimeFormatter6.format(obj2);
    }

    private static float compute77(int i) {
        return i == 0 ? 0.0F : ((i + 2) / 3 - 1) * 264.0F + 252.0F;
    }

    private void create() {
        Minecraft minecraft = this.minecraft;
        WorldSelectionList worldSelectionList = this.worldSelectionList1;
        Objects.requireNonNull(this.worldSelectionList1);
        net.minecraft.client.gui.screens.worldselection.CreateWorldScreen.openFresh(minecraft, makeRunnable110(worldSelectionList));
    }

    @Override
    protected boolean clickedElsewhere(float f, float f2, boolean flag, boolean flag2) {
        if (!MenuTheme.inside(f, f2, 116.0F, 350.0F, 1048.0F, 562.0F)) {
            return false;
        }

        for (WorldSelectionScreen.Card card : (Iterable<WorldSelectionScreen.Card>)(Object)(this.resolveList14())) {
            if (!Float.isNaN(card.ratio694) && MenuTheme.inside(f, f2, card.ratio693, card.ratio694, 338.66666F, 252.0F)) {
                this.label274 = card.levelSummary1.getLevelId();
                if (flag) {
                    this.playClick();
                }

                if (flag && flag2 && card.levelSummary1.primaryActionActive()) {
                    card.worldListEntry1.joinWorld();
                }

                return true;
            }
        }

        return false;
    }

    @Override
    protected boolean scrolled(float f, float f2, double d) {
        if (!MenuTheme.inside(f, f2, 116.0F, 350.0F, 1048.0F, 562.0F)) {
            return false;
        }

        this.scroll9.ratio143 -= (float)d * 264.0F * 0.5F;
        return true;
    }

    @Override
    protected boolean keyWithoutFocus(KeyEvent keyEvent) {
        List obj = this.resolveList14();
        if (obj.isEmpty()) {
            return false;
        }

        int obj2 = -1;

        for (int i = 0; i < obj.size(); i++) {
            if (((WorldSelectionScreen.Card)obj.get(i)).levelSummary1.getLevelId().equals(this.label274)) {
                obj2 = i;
            }
        }

        int obj4 = keyEvent.key();

        byte b = switch (obj4) {
            case 79 -> 1;
            case 80 -> -1;
            case 81 -> 3;
            case 82 -> -3;
            default -> 0;
        };
        if (b != 0) {
            obj2 = Math.max(0, Math.min(obj.size() - 1, obj2 < 0 ? 0 : obj2 + b));
            this.label274 = ((WorldSelectionScreen.Card)obj.get(obj2)).levelSummary1.getLevelId();
            float f = obj2 / 3 * 264.0F;
            if (f < this.scroll9.ratio143) {
                this.scroll9.ratio143 = f;
            }

            if (f + 252.0F > this.scroll9.ratio143 + 562.0F) {
                this.scroll9.ratio143 = f + 252.0F - 562.0F;
            }

            return true;
        } else if (obj2 < 0) {
            return false;
        } else {
            WorldSelectionScreen.Card obj3 = (WorldSelectionScreen.Card)obj.get(obj2);
            if (obj4 == 40 && obj3.levelSummary1.primaryActionActive()) {
                obj3.worldListEntry1.joinWorld();
                return true;
            } else if (obj4 == 76 && obj3.levelSummary1.canDelete()) {
                obj3.worldListEntry1.deleteWorld();
                return true;
            } else {
                return false;
            }
        }
    }

    @Override
    protected boolean submit() {
        List obj = this.resolveList14();
        if (obj.size() == 1 && ((WorldSelectionScreen.Card)obj.getFirst()).levelSummary1.primaryActionActive()) {
            ((WorldSelectionScreen.Card)obj.getFirst()).worldListEntry1.joinWorld();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void removed() {
        super.removed();
        this.table52.values().forEach(((Consumer)((_p0) -> { WorldSelectionScreen.writeValue429((WorldSelectionScreen.Card)_p0); })));
        this.table52.clear();
        this.entries58 = null;
        table51.clear();
    }

    private static void lmb_removed_0(WorldSelectionScreen.Card card) {
        card.worldListEntry1.close();
    }

    private void lmb_copy_0(Path path, String str, String str2) {
        String obj = "";

        try {
            String obj2 = FileUtil.findAvailableName(path, str + " - копия", "");
            Path path2 = path.resolve(str);
            Path path3 = path.resolve(obj2);

            try (Stream stream = Files.walk(path2)) {
                Objects.requireNonNull(stream);

                for (Path path4 : (Iterable<Path>)(Object)(makeIterable(stream))) {
                    if (!path4.getFileName().toString().equals("session.lock")) {
                        Path obj3 = path3.resolve(path2.relativize(path4).toString());
                        if (Files.isDirectory(path4)) {
                            Files.createDirectories(obj3);
                        } else {
                            Files.copy(path4, obj3, StandardCopyOption.COPY_ATTRIBUTES);
                        }
                    }
                }
            }

            try (LevelStorageAccess levelStorageAccess = this.minecraft.getLevelSource().createAccess(obj2)) {
                levelStorageAccess.renameLevel(str2);
            }
        } catch (Throwable failure) {
            if (!(failure instanceof Exception ex)) {
                throw Exceptions.rethrow(failure);
            }

            obj = "Не удалось скопировать мир";
        }

        this.minecraft.execute(makeRunnable111(this, obj));

    }

    private void lmb_copy_1(String str) {
        this.enabled117 = false;
        this.label275 = str;
        if (this.worldSelectionList1 != null) {
            this.worldSelectionList1.reloadWorldList();
        }
    }

    private static void lmb_drawDetails_3(WorldSelectionScreen.Card card) {
        card.worldListEntry1.deleteWorld();
    }

    private void lmb_drawDetails_2(WorldSelectionScreen.Card card) {
        this.copy(card.levelSummary1);
    }

    private static void lmb_drawDetails_1(WorldSelectionScreen.Card card) {
        card.worldListEntry1.editWorld();
    }

    private static void lmb_drawDetails_0(WorldSelectionScreen.Card card) {
        card.worldListEntry1.joinWorld();
    }

    private static void lmb_drawCard_0(WorldSelectionScreen.Card card) {
        card.worldListEntry1.joinWorld();
    }

    private void lmb_drawPanel_5(int i) {
        this.count307 = i;
        this.enabled116 = false;
        this.scroll9.reset();
    }

    private void lmb_drawPanel_4() {
        this.enabled116 = false;
    }

    private void lmb_drawPanel_3() {
        this.enabled116 = false;
    }

    private void lmb_drawPanel_2() {
        this.enabled116 = !this.enabled116;
    }

    private void lmb_drawPanel_1(int i) {
        this.count306 = i;
        this.scroll9.reset();
    }

    private void lmb_drawPanel_0() {
        Blaze3D.openPath(this.minecraft.getLevelSource().getBaseDir());
    }

    private static long lmb_visible_1(WorldSelectionScreen.Card card) {
        return -(Long)table51.getOrDefault(card.levelSummary1.getLevelId(), 0L);
    }

    private static String lmb_visible_0(WorldSelectionScreen.Card card) {
        return card.levelSummary1.getLevelName().toLowerCase(Locale.ROOT);
    }

    private static void lmb_measure_0(Path path, String str) {
        long obj = 0L;

        try (Stream stream = Files.walk(path)) {
            Objects.requireNonNull(stream);

            for (Path path2 : (Iterable<Path>)(Object)(makeIterable2(stream))) {
                if (Files.isRegularFile(path2)) {
                    try {
                        obj += Files.size(path2);
                    } catch (Throwable failure) {
                        if (!(failure instanceof IOException ioEx)) {
                            throw Exceptions.rethrow(failure);
                        }
                    }
                }
            }
        } catch (Throwable failure2) {
            if (!(failure2 instanceof RuntimeException) && !(failure2 instanceof IOException)) {
                throw Exceptions.rethrow(failure2);
            }

            Exception obj2 = (Exception)failure2;
        }

        table51.put(str, obj);

    }

    private static void lmb_pollLevels_0(WorldSelectionScreen.Card card) {
        card.worldListEntry1.close();
    }

    public static Runnable makeRunnable96(BaseMenuScreen.Scroll scroll) {
        return () -> { scroll.reset(); };
    }

    public static Runnable makeRunnable97(Path path, String str) {
        return () -> { WorldSelectionScreen.writeValue415(path, str); };
    }

    public static Runnable makeRunnable98(WorldSelectionScreen worldSelectionScreen) {
        return () -> { WorldSelectionScreen.writeValue416(worldSelectionScreen); };
    }

    public static Runnable makeRunnable99(WorldSelectionScreen worldSelectionScreen) {
        return () -> { WorldSelectionScreen.writeValue417(worldSelectionScreen); };
    }

    public static IntConsumer makeIntConsumer6(WorldSelectionScreen worldSelectionScreen) {
        return (_p0) -> { WorldSelectionScreen.writeValue418(worldSelectionScreen, _p0); };
    }

    public static Runnable makeRunnable100(WorldSelectionScreen worldSelectionScreen) {
        return () -> { WorldSelectionScreen.writeValue419(worldSelectionScreen); };
    }

    public static Runnable makeRunnable101(WorldSelectionScreen worldSelectionScreen) {
        return () -> { WorldSelectionScreen.writeValue420(worldSelectionScreen); };
    }

    public static Runnable makeRunnable102(WorldSelectionScreen worldSelectionScreen) {
        return () -> { WorldSelectionScreen.writeValue421(worldSelectionScreen); };
    }

    public static Runnable makeRunnable103(WorldSelectionScreen worldSelectionScreen, int i) {
        return () -> { WorldSelectionScreen.writeValue422(worldSelectionScreen, i); };
    }

    public static Runnable makeRunnable104(WorldSelectionScreen worldSelectionScreen) {
        return () -> { WorldSelectionScreen.writeValue416(worldSelectionScreen); };
    }

    public static Runnable makeRunnable105(WorldSelectionScreen.Card card) {
        return () -> { WorldSelectionScreen.writeValue423(card); };
    }

    public static Runnable makeRunnable106(WorldSelectionScreen.Card card) {
        return () -> { WorldSelectionScreen.writeValue424(card); };
    }

    public static Runnable makeRunnable107(WorldSelectionScreen.Card card) {
        return () -> { WorldSelectionScreen.writeValue425(card); };
    }

    public static Runnable makeF4(WorldSelectionScreen worldSelectionScreen, WorldSelectionScreen.Card card) {
        return () -> { WorldSelectionScreen.writeValue426(worldSelectionScreen, card); };
    }

    public static Runnable makeRunnable108(WorldSelectionScreen.Card card) {
        return () -> { WorldSelectionScreen.writeValue427(card); };
    }

    public static Runnable makeRunnable109(WorldSelectionScreen worldSelectionScreen, Path path, String str, String str2) {
        return () -> { WorldSelectionScreen.writeValue428(worldSelectionScreen, path, str, str2); };
    }

    public static Runnable makeRunnable110(WorldSelectionList worldSelectionList) {
        return () -> { worldSelectionList.returnToScreen(); };
    }

    public static Iterable makeIterable(Stream stream) {
        return () -> stream.iterator();
    }

    public static Runnable makeRunnable111(WorldSelectionScreen worldSelectionScreen, String str) {
        return () -> { WorldSelectionScreen.writeValue430(worldSelectionScreen, str); };
    }

    public static Iterable makeIterable2(Stream stream) {
        return () -> stream.iterator();
    }

    public static void writeValue414(WorldSelectionScreen.Card card) {
        lmb_pollLevels_0(card);
    }

    public static void writeValue415(Path path, String str) {
        lmb_measure_0(path, str);
    }

    public static String readValue585(WorldSelectionScreen.Card card) {
        return lmb_visible_0(card);
    }

    public static long readValue586(WorldSelectionScreen.Card card) {
        return lmb_visible_1(card);
    }

    public static void writeValue416(WorldSelectionScreen worldSelectionScreen) {
        worldSelectionScreen.create();
    }

    public static void writeValue417(WorldSelectionScreen worldSelectionScreen) {
        worldSelectionScreen.lmb_drawPanel_0();
    }

    public static void writeValue418(WorldSelectionScreen worldSelectionScreen, int i) {
        worldSelectionScreen.lmb_drawPanel_1(i);
    }

    public static void writeValue419(WorldSelectionScreen worldSelectionScreen) {
        worldSelectionScreen.lmb_drawPanel_2();
    }

    public static void writeValue420(WorldSelectionScreen worldSelectionScreen) {
        worldSelectionScreen.lmb_drawPanel_3();
    }

    public static void writeValue421(WorldSelectionScreen worldSelectionScreen) {
        worldSelectionScreen.lmb_drawPanel_4();
    }

    public static void writeValue422(WorldSelectionScreen worldSelectionScreen, int i) {
        worldSelectionScreen.lmb_drawPanel_5(i);
    }

    public static void writeValue423(WorldSelectionScreen.Card card) {
        lmb_drawCard_0(card);
    }

    public static void writeValue424(WorldSelectionScreen.Card card) {
        lmb_drawDetails_0(card);
    }

    public static void writeValue425(WorldSelectionScreen.Card card) {
        lmb_drawDetails_1(card);
    }

    public static void writeValue426(WorldSelectionScreen worldSelectionScreen, WorldSelectionScreen.Card card) {
        worldSelectionScreen.lmb_drawDetails_2(card);
    }

    public static void writeValue427(WorldSelectionScreen.Card card) {
        lmb_drawDetails_3(card);
    }

    public static void writeValue428(WorldSelectionScreen worldSelectionScreen, Path path, String str, String str2) {
        worldSelectionScreen.lmb_copy_0(path, str, str2);
    }

    public static void writeValue429(WorldSelectionScreen.Card card) {
        lmb_removed_0(card);
    }

    public static void writeValue430(WorldSelectionScreen worldSelectionScreen, String str) {
        worldSelectionScreen.lmb_copy_1(str);
    }

    @Override
    public boolean isPauseScreen() {
        return super.isPauseScreen();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return super.shouldCloseOnEsc();
    }

    @Override
    public void onClose() {
        super.onClose();
    }

    @Override
    public boolean isInputCaptured() {
        return super.isInputCaptured();
    }

    @Override
    public boolean capturesInput() {
        return super.capturesInput();
    }

    @Override
    public boolean keyPressed(KeyEvent keyEvent) {
        return super.keyPressed(keyEvent);
    }

    @Override
    public boolean charTyped(CharacterEvent characterEvent) {
        return super.charTyped(characterEvent);
    }

    @Override
    public boolean mouseScrolled(double d3, double d, double d2, double d4) {
        return super.mouseScrolled(d3, d, d2, d4);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
        return super.mouseReleased(mouseButtonEvent);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent mouseButtonEvent, double d, double d2) {
        return super.mouseDragged(mouseButtonEvent, d, d2);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean flag) {
        return super.mouseClicked(mouseButtonEvent, flag);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        super.extractRenderState(graphics, i, i2, f);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        super.extractBackground(graphics, i, i2, f);
    }

    @Override
    public void added() {
        super.added();
    }

    static {
        String[] obj = new String[]{"Все", "Выживание", "Творческий", "Хардкор"};
        labelArray40 = obj;
        String[] strings = new String[]{"Недавние", "По имени", "По размеру"};
        labelArray41 = strings;
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yy");
        dateTimeFormatter6 = dateTimeFormatter;
        ConcurrentHashMap concurrentHashMap = new ConcurrentHashMap();
        table51 = concurrentHashMap;
    }

    public static final class Card {
        public final WorldListEntry worldListEntry1;
        public final LevelSummary levelSummary1;
        public float ratio693 = Float.NaN;
        public float ratio694 = Float.NaN;
        public float ratio695;
        public boolean enabled115;

        public Card(WorldListEntry worldListEntry) {
            this.worldListEntry1 = worldListEntry;
            this.levelSummary1 = worldListEntry.getLevelSummary();
        }
    }

}
