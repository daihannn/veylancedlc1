package ru.veylance.client.gui;
import ru.veylance.client.account.AccountManager;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.util.ClientSessionStats;
import ru.veylance.client.util.ClientSupport17;
import ru.veylance.client.util.MotdTextAccumulator;
import ru.veylance.client.account.ProxyManager;
import ru.veylance.client.util.ServerCardBanners;
import ru.veylance.client.util.ThemeManager;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import net.minecraft.DefaultUncaughtExceptionHandler;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.FaviconTexture;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.ServerStatusPinger;
import net.minecraft.client.multiplayer.ServerData.ServerPackStatus;
import net.minecraft.client.multiplayer.ServerData.State;
import net.minecraft.client.multiplayer.ServerData.Type;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.server.LanServer;
import net.minecraft.client.server.LanServerDetection.LanServerDetector;
import net.minecraft.client.server.LanServerDetection.LanServerList;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.FormattedText.StyledContentConsumer;
import net.minecraft.resources.Identifier;
import net.minecraft.server.network.EventLoopGroupHolder;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.StringDecomposer;
import org.slf4j.Logger;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class MultiplayerScreen extends BaseMenuScreen {
    private static final Logger logger5;
    private static final ThreadPoolExecutor threadPoolExecutor;
    private static final float ratio641 = 600.0F;
    private static final float ratio642 = 120.0F;
    private static final float ratio643 = 1040.0F;
    private static final float ratio644 = 1200.0F;
    private static final float ratio645 = 298.0F;
    private static final float ratio646 = 558.0F;
    private static final float ratio647 = 298.0F;
    private static final float ratio648 = 350.0F;
    private static final float ratio649 = 912.0F;
    private static final float ratio650 = 562.0F;
    private static final float ratio651 = 76.0F;
    private static final float ratio652 = 86.0F;
    private static final float ratio653 = 28.0F;
    private final MenuTextField menuTextField11 = new MenuTextField("IP или домен", 128, ((Runnable)(() -> { MultiplayerScreen.writeValue278(); })));
    private static final String[] labelArray37;
    private static final Path path11;
    private static final Set tracked12;
    private static boolean enabled107;
    private final ServerStatusPinger serverStatusPinger2 = new ServerStatusPinger();
    private ServerList serverList1;
    private Object state138;
    private int count297;
    private List entries53 = List.of();
    private LanServerList lanServerList;
    private LanServerDetector lanServerDetector;
    private final Map table45 = new IdentityHashMap();
    private final Map table46 = new IdentityHashMap();
    private final BaseMenuScreen.Scroll scroll4 = new BaseMenuScreen.Scroll();
    private final MenuTextField menuTextField12;
    private float ratio654;
    private float ratio655;
    private final float[] ratioArray43;
    private final float[] ratioArray44;
    private List entries54;
    private static final Set tracked13;
    private MultiplayerScreen.Row row4;
    private MultiplayerScreen.Row row5;
    private long stamp103;
    private ServerData serverData5;
    private ServerData serverData6;
    private float ratio656;
    private final MenuTextField menuTextField13;
    private final MenuTextField menuTextField14;
    private boolean enabled108;
    private ServerData serverData7;
    private ServerData serverData8;
    private String label265;
    private String label266;
    private long stamp104;
    private ServerPackStatus serverPackStatus1;
    private float ratio657;
    private final MenuTextField menuTextField15;
    private boolean enabled109;
    private boolean enabled110;
    private float ratio658;
    private ServerData serverData9;
    private String label267;
    private long stamp105;
    private String label269;
    private ServerData serverData10;

    public MultiplayerScreen(Screen screen) {
        super(Component.translatable("multiplayer.title"), screen);
        BaseMenuScreen.Scroll scroll = this.scroll4;
        Objects.requireNonNull(this.scroll4);
        this.menuTextField12 = new MenuTextField("Search...", 64, makeRunnable29(scroll));
        this.ratioArray43 = new float[labelArray37.length];
        this.ratioArray44 = new float[labelArray37.length];
        this.entries54 = List.of();
        this.menuTextField13 = new MenuTextField("Сервер Minecraft", 32, ((Runnable)(() -> { MultiplayerScreen.writeValue279(); })));
        this.menuTextField14 = new MenuTextField("mc.server.ru", 128, ((Runnable)(() -> { MultiplayerScreen.writeValue280(); })));
        this.label265 = "";
        this.label266 = "";
        this.serverPackStatus1 = ServerPackStatus.PROMPT;
        this.menuTextField15 = new MenuTextField("mc.server.ru", 128, ((Runnable)(() -> { MultiplayerScreen.writeValue281(); })));
        this.label267 = "";
        this.label269 = "";
        this.entries16.add(this.menuTextField12);
        this.entries16.add(this.menuTextField15);
        this.entries16.add(this.menuTextField13);
        this.entries16.add(this.menuTextField14);
        this.entries16.add(this.menuTextField11);
        save1();
    }

    @Override
    protected void init() {
        this.entries54 = ClientSupport17.loaded() ? List.of() : ScreenButtonHarvester.harvest(new JoinMultiplayerScreen(this.screen5), this.width, this.height, tracked13);
        if (this.serverList1 == null) {
            this.serverList1 = new ServerList(this.minecraft);
            this.serverList1.load();
        }

        if (this.lanServerDetector == null) {
            this.lanServerList = new LanServerList();

            try {
                this.lanServerDetector = new LanServerDetector(this.lanServerList);
                this.lanServerDetector.start();
            } catch (Throwable failure) {
                if (!(failure instanceof Exception ex)) {
                    throw Exceptions.rethrow(failure);
                }

                logger5.warn("Unable to start LAN server detection", ex);
            }
        }

    }

    @Override
    public void tick() {
        super.tick();
        if (this.lanServerList != null) {
            List obj = this.lanServerList.takeDirtyServers();
            if (obj != null) {
                this.entries53 = obj;
            }
        }

        this.serverStatusPinger2.tick();
    }

    @Override
    public void removed() {
        super.removed();
        if (this.lanServerDetector != null) {
            this.lanServerDetector.interrupt();
            this.lanServerDetector = null;
        }

        this.serverStatusPinger2.removeAll();
        this.table45.values().forEach(((Consumer)((_p0) -> { MultiplayerScreen.writeValue282((MultiplayerScreen.Icon)_p0); })));
        this.table45.clear();
        ServerCardBanners.releaseAll();
    }

    private static void save1() {
        if (!enabled107) {
            enabled107 = true;

            try {
                if (Files.exists(path11)) {
                    for (String str : Files.readAllLines(path11, StandardCharsets.UTF_8)) {
                        if (!str.isBlank()) {
                            tracked12.add(str.strip().toLowerCase(Locale.ROOT));
                        }
                    }
                }
            } catch (Throwable failure) {
                if (!(failure instanceof Exception ex)) {
                    throw Exceptions.rethrow(failure);
                }

                logger5.warn("Unable to read favourite servers", ex);
            }
        }

    }

    private static boolean favorite(ServerData serverData) {
        return serverData != null && tracked12.contains(serverData.ip.strip().toLowerCase(Locale.ROOT));
    }

    private void save3(ServerData serverData) {
        String obj = serverData.ip.strip().toLowerCase(Locale.ROOT);
        if (!tracked12.remove(obj)) {
            tracked12.add(obj);
        }

        try {
            Files.write(path11, tracked12, StandardCharsets.UTF_8);
        } catch (Throwable failure) {
            if (!(failure instanceof Exception ex)) {
                throw Exceptions.rethrow(failure);
            }

            logger5.warn("Unable to save favourite servers", ex);
        }

    }

    private int computeIndex65() {
        int obj = 0;

        for (int i = 0; i < this.serverList1.size(); i++) {
            if (favorite(this.serverList1.get(i))) {
                obj++;
            }
        }

        return obj;
    }

    private List resolveList11() {
        String obj = this.menuTextField12.label146.strip().toLowerCase(Locale.ROOT);
        ArrayList list = new ArrayList();
        if (this.count297 != 2) {
            ArrayList obj2 = new ArrayList();

            for (int i = 0; i < this.serverList1.size(); i++) {
                ServerData obj3 = this.serverList1.get(i);
                if (obj.isEmpty() || obj3.name.toLowerCase(Locale.ROOT).contains(obj) || obj3.ip.toLowerCase(Locale.ROOT).contains(obj)) {
                    if (favorite(obj3)) {
                        list.add(new MultiplayerScreen.Row(obj3, null));
                    } else if (this.count297 == 0) {
                        obj2.add(new MultiplayerScreen.Row(obj3, null));
                    }
                }
            }

            list.addAll(obj2);
        }

        if (this.count297 != 1) {
            for (LanServer lanServer : (Iterable<LanServer>)(Object)(this.entries53)) {
                if (obj.isEmpty() || lanServer.getMotd().toLowerCase(Locale.ROOT).contains(obj)) {
                    list.add(new MultiplayerScreen.Row(null, lanServer));
                }
            }
        }

        return list;
    }

    private String resolveLabel21(MultiplayerScreen.Row row) {
        if (row.lan() != null) {
            return "ЛОКАЛЬНАЯ СЕТЬ";
        } else {
            return favorite(row.server()) ? "ИЗБРАННЫЕ" : "ОСТАЛЬНЫЕ";
        }
    }

    private float layout(List list, Map map, Map map2) {
        float obj = 0.0F;
        String str = null;

        for (MultiplayerScreen.Row row : (Iterable<MultiplayerScreen.Row>)(Object)(list)) {
            String obj2 = this.count297 == 0 ? this.resolveLabel21(row) : null;
            if (obj2 != null && !obj2.equals(str)) {
                map2.put(obj2, obj);
                obj += 28.0F;
                str = obj2;
            }

            map.put(row.key(), obj);
            obj += 86.0F;
        }

        return list.isEmpty() ? 0.0F : obj - 10.0F;
    }

    @Override
    protected boolean themed() {
        return true;
    }

    @Override
    protected void drawPanel(GuiGraphicsExtractor graphics, float delta, long now) {
        final int pink = 0xFFCA4055;
        final int white = 0xFFF7F2F7;
        final int muted = 0xB0FFFFFF;
        FigmaUi.icon(graphics,"profile_2user",910,43,14,14,-1);
        UiDrawing.text(graphics,FontRenderer.Face.SF_MEDIUM,"Multiplayer",932,50,14,white);
        guiShapeRenderer16.render191(graphics,660,172,600,1,0,0x18FFFFFF);
        this.render98(graphics, this.menuTextField12, "search", 660.0F, 100.0F, 600.0F, 48.0F, delta, now);

        List<MultiplayerScreen.Row> rows = (List<MultiplayerScreen.Row>) this.resolveList11();
        this.scroll4.clamp(Math.max(0.0F, rows.size() * 94.0F), 500.0F);
        this.scroll4.animate(delta);
        guiShapeRenderer16.render184(graphics, 655.0F, 175.0F, 610.0F, 506.0F);
        for (int index = 0; index < rows.size(); index++) {
            MultiplayerScreen.Row row = rows.get(index);
            float y = 198.0F + index * 94.0F - this.scroll4.ratio142;
            if (y < 115.0F || y > 680.0F) continue;
            ServerData server = row.server();
            LanServer lan = row.lan();
            if (server != null && server.state() == State.INITIAL) this.ping(server);
            float hover = this.hover("figma.server." + index, 660.0F, y, 600.0F, 82.0F, delta);
            boolean selected = row.key() == this.state138;
            guiShapeRenderer16.render191(graphics, 660.0F, y, 600.0F, 82.0F, 12.0F,
                selected ? 0x28CA4055 : hover > 0.05F ? 0x1FFFFFFF : 0x0DFFFFFF);
            if (selected) guiShapeRenderer16.outline(graphics, 660.0F, y, 600.0F, 82.0F, 12.0F, 0xBFCA4055, 1.0F);
            String name = server == null ? lan.getMotd() : server.name;
            String address = server == null ? lan.getAddress() : server.ip;
            MultiplayerScreen.Icon icon = server == null ? null : (MultiplayerScreen.Icon)this.table45.computeIfAbsent(server, key -> new MultiplayerScreen.Icon());
            if (server != null) this.reset16(server, icon);
            if (icon != null && icon.enabled106 && icon.faviconTexture2 != null && !icon.faviconTexture2.isClosed()) {
                guiShapeRenderer16.render190(graphics, icon.faviconTexture2.textureLocation(), 677.0F, y + 17.0F, 48.0F, 48.0F, 9.0F, 0.0F, 1.0F, 0.0F, 1.0F, -1, false);
            } else {
                render101(graphics, name, 677.0F, y + 17.0F, 48.0F, 9.0F, 22.0F);
            }
            UiDrawing.text(graphics, FontRenderer.Face.SF_MEDIUM,
                UiDrawing.resolveLabel5(FontRenderer.Face.SF_MEDIUM, name, 14.0F, 158.0F), 737.0F, y + 30.0F, 14.0F, white);
            UiDrawing.text(graphics, FontRenderer.Face.SF_REGULAR,
                this.minecraft.options.hideServerAddress ? "адрес скрыт" : UiDrawing.resolveLabel5(FontRenderer.Face.SF_REGULAR, address, 12.0F, 158.0F),
                737.0F, y + 53.0F, 12.0F, muted);
            if (server != null && server.motd != null) {
                String[] lines = server.motd.getString().split("\\R", 3);
                for (int line=0; line<Math.min(2,lines.length); line++) {
                    UiDrawing.measure8(graphics,FontRenderer.Face.SF_MEDIUM,
                        UiDrawing.resolveLabel5(FontRenderer.Face.SF_MEDIUM,lines[line],12,203),
                        1007,y+(lines.length>1 ? 33+16*line : 41),12,muted);
                }
            }
            String status = server == null ? "LAN" : server.players == null ? "—" : server.players.online() + "/" + server.players.max();
            UiDrawing.text(graphics, FontRenderer.Face.SF_MEDIUM, status, 1135.0F, y + 38.0F, 12.0F, muted);
            FigmaUi.icon(graphics,"wifi",1228,y+25,16,16,0xB0FFFFFF);
            String ping=server == null ? "LAN" : server.players == null || server.ping < 0 ? "—" : server.ping+" ms";
            UiDrawing.measure8(graphics,FontRenderer.Face.SF_REGULAR,ping,1236,y+55,10,muted);
            this.clickable(660.0F, y, 600.0F, 82.0F, () -> this.state138 = row.key(), () -> this.join(this.resolveServerData(row)));
        }
        guiShapeRenderer16.draw37();
        if (rows.isEmpty()) {
            UiDrawing.measure8(graphics, FontRenderer.Face.SF_REGULAR, "Серверов пока нет", 960.0F, 287.0F, 14.0F, muted);
        }

        MultiplayerScreen.Row chosen = null;
        for (MultiplayerScreen.Row row : rows) if (row.key() == this.state138) { chosen = row; break; }
        final MultiplayerScreen.Row selectedRow = chosen;
        this.figmaButton(graphics, 660.0F, 777.0F, 192.0F, "Join Server", selectedRow == null ? null : () -> this.join(this.resolveServerData(selectedRow)), true);
        this.figmaButton(graphics, 864.0F, 777.0F, 192.0F, "Direct Connection", this::reset14, false);
        this.figmaButton(graphics, 1068.0F, 777.0F, 192.0F, "Add Server", this::add, false);
        this.figmaButton(graphics, 660.0F, 837.0F, 141.0F, "Edit", selectedRow == null || selectedRow.server() == null ? null : () -> this.edit(selectedRow.server()), false);
        this.figmaButton(graphics, 813.0F, 837.0F, 141.0F, "Delete", selectedRow == null || selectedRow.server() == null ? null : () -> this.delete(selectedRow.server()), false);
        this.figmaButton(graphics, 966.0F, 837.0F, 141.0F, "Refresh", this::refresh, false);
        this.figmaButton(graphics, 1119.0F, 837.0F, 141.0F, "Cancel", () -> this.switchTo(this.screen5), false);
        FigmaUi.footer(graphics);
        this.figmaButton(graphics,660,911,600,"Proxy",() -> this.minecraft.gui.setScreen(new ProxyScreen(this)),false);
        this.render95(graphics, delta, now);
        this.render94(graphics, delta, now);
        this.render92(graphics, delta);
    }

    private void figmaButton(GuiGraphicsExtractor graphics, float x, float y, float width, String label, Runnable action, boolean primary) {
        String icon = switch(label) {
            case "Join Server" -> "join";
            case "Direct Connection" -> "direct";
            case "Add Server" -> "add";
            case "Edit" -> "edit";
            case "Delete" -> "trash";
            case "Refresh" -> "refresh";
            case "Cancel" -> "cancel";
            default -> "wifi";
        };
        boolean over = action != null && this.hover("mp."+label,x,y,width,48,0.016F) > 0.1F;
        FigmaUi.glass(graphics,x,y,width,48,12,over ? 0x23FFFFFF : primary && action != null ? 0x28CA4055 : 0x0DFFFFFF);
        UiDrawing.text(graphics,FontRenderer.Face.SF_MEDIUM,label,x+19,y+24,14,action == null ? 0x55FFFFFF : 0xB0FFFFFF);
        if(label.equals("Proxy"))UiDrawing.icon(graphics,"shield",x+width-31,y+17,14,0xB0FFFFFF);
        else FigmaUi.icon(graphics,icon,x+width-31,y+17,14,14,action == null ? 0x66FFFFFF : -1);
        if (action != null) this.clickable(x,y,width,48,action,null);
    }

    private void render98(GuiGraphicsExtractor graphics, MenuTextField menuTextField, String str, float f, float f2, float f3, float f4, float f5, long l) {
        float obj = this.animate("pf." + System.identityHashCode(menuTextField), menuTextField.focused() ? 1.0F : 0.0F, f5, 16.0F);
        if (menuTextField == this.menuTextField12) {
            menuTextField.enabled45=true;
            menuTextField.enabled44=true;
            menuTextField.label148=null;
            FigmaUi.glass(graphics,f,f2,f3,f4,12,0x0DFFFFFF);
            FigmaUi.icon(graphics,"find",f+f3-31,f2+17,14,14,-1);
            menuTextField.count139 = -1;
            menuTextField.count140 = 0x8CFFFFFF;
            menuTextField.ratio182 = 14;
            menuTextField.draw(graphics,f+19,f2,f3-65,f4,f5,l);
            return;
        }
        this.glass(graphics, f, f2, f3, f4, 11.0F);
        if (obj > 0.01F) {
            guiShapeRenderer16.outline(graphics, f, f2, f3, f4, 11.0F, MenuTheme.computeIndex11(ru.veylance.client.gui.VeylanceMenuStyle.ACCENT, 0.5F * obj), 1.0F);
        }

        UiDrawing.icon(graphics, str, f + 14.0F, f2 + f4 / 2.0F - 7.0F, 14.0F, UiDrawing.mix(MenuTheme.mute(), UiDrawing.computeIndex47(), obj));
        menuTextField.enabled45 = true;
        menuTextField.enabled44 = true;
        menuTextField.label148 = null;
        menuTextField.ratio182 = 12.5F;
        menuTextField.count139 = UiDrawing.computeIndex47();
        menuTextField.count140 = MenuTheme.mute();
        menuTextField.count141 = UiDrawing.computeIndex47();
        menuTextField.draw(graphics, f + 36.0F, f2, f3 - 46.0F, f4, f5, l);
    }

    private void render96(GuiGraphicsExtractor graphics, float f, long l) {
        List obj = this.resolveList11();
        IdentityHashMap identityHashMap = new IdentityHashMap();
        HashMap map = new HashMap();
        float f2 = this.layout(obj, identityHashMap, map);
        this.scroll4.clamp(f2, 562.0F);
        this.scroll4.animate(f);
        this.table46.values().forEach(((Consumer)((_p0) -> { MultiplayerScreen.writeValue288((MultiplayerScreen.Card)_p0); })));

        for (MultiplayerScreen.Row row : (Iterable<MultiplayerScreen.Row>)(Object)(obj)) {
            MultiplayerScreen.Card obj2 = (Card)(this.table46.computeIfAbsent(row.key(), ((Function)((_p0) -> MultiplayerScreen.readValue439(_p0)))));
            float f3 = 350.0F + (Float)identityHashMap.get(row.key()) - this.scroll4.ratio142;
            obj2.enabled105 = true;
            obj2.ratio639 = Float.isNaN(obj2.ratio639) ? f3 : MenuTheme.approach(obj2.ratio639, f3, f, 14.0F);
        }

        guiShapeRenderer16.render184(graphics, 116.0F, 346.0F, 1048.0F, 570.0F);
        ScreenRectangle screenRectangle = guiShapeRenderer16.resolveScreenRectangle2();

        for (String str : new String[]{"ИЗБРАННЫЕ", "ОСТАЛЬНЫЕ", "ЛОКАЛЬНАЯ СЕТЬ"}) {
            Float obj3 = (Float)map.get(str);
            float f4 = this.animate("hdr.on." + str, obj3 != null ? 1.0F : 0.0F, f, 12.0F);
            if (obj3 != null) {
                this.animateSet("hdr.at." + str, this.table11.containsKey("hdr.at." + str) ? this.animate("hdr.at." + str, obj3, f, 14.0F) : obj3);
            }

            if (!(f4 < 0.01F)) {
                float obj4 = 350.0F + (Float)this.table11.getOrDefault("hdr.at." + str, 0.0F) - this.scroll4.ratio142;
                float f5 = guiShapeRenderer16.opacity();
                guiShapeRenderer16.draw41(f5 * f4);
                String str2 = str.equals("ИЗБРАННЫЕ") ? "star" : (str.equals("ЛОКАЛЬНАЯ СЕТЬ") ? "wifi" : "globe");
                UiDrawing.icon(graphics, str2, 120.0F, obj4 + 7.0F, 11.0F, MenuTheme.mute());
                UiDrawing.text(graphics, UiDrawing.face18, str, 138.0F, obj4 + 13.0F, 10.0F, MenuTheme.mute());
                guiShapeRenderer16.draw41(f5);
            }
        }

        IdentityHashMap identityHashMap2 = new IdentityHashMap();
        obj.forEach(makeConsumer2(identityHashMap2));

        for (Entry entry : (Iterable<Entry>)(Object)(new ArrayList(this.table46.entrySet()))) {
            MultiplayerScreen.Card obj7 = (MultiplayerScreen.Card)entry.getValue();
            obj7.ratio640 = MenuTheme.approach(obj7.ratio640, obj7.enabled105 ? 1.0F : 0.0F, f, 16.0F);
            MultiplayerScreen.Row row2 = (MultiplayerScreen.Row)identityHashMap2.get(entry.getKey());
            if (row2 != null && !(obj7.ratio640 < 0.01F) && !(obj7.ratio639 + 76.0F < 346.0F) && !(obj7.ratio639 > 916.0F)) {
                float obj8 = guiShapeRenderer16.opacity();
                guiShapeRenderer16.draw41(obj8 * MenuTheme.smooth(obj7.ratio640));
                this.render97(graphics, row2, obj7, f, l, screenRectangle);
                guiShapeRenderer16.draw41(obj8);
                guiShapeRenderer16.draw40(screenRectangle);
            }
        }

        this.table46.values().removeIf(((Predicate)((_p0) -> MultiplayerScreen.readValue440((MultiplayerScreen.Card)_p0))));
        guiShapeRenderer16.draw37();
        this.ratio654 = MenuTheme.approach(this.ratio654, obj.isEmpty() ? 1.0F : 0.0F, f, 9.0F);
        if (this.ratio654 > 0.01F) {
            String obj5 = this.count297 == 1 && this.menuTextField12.label146.isBlank()
                ? "Отметьте сервер звёздочкой"
                : (
                    this.count297 == 2 && this.menuTextField12.label146.isBlank()
                        ? "Игр в локальной сети нет"
                        : (this.serverList1.size() == 0 && this.menuTextField12.label146.isBlank() ? "Серверов пока нет" : "Ничего не найдено")
                );
            float f6 = guiShapeRenderer16.opacity();
            guiShapeRenderer16.draw41(f6 * MenuTheme.smooth(this.ratio654));
            UiDrawing.render37(graphics, this.count297 == 1 ? "staro" : "globe", 640.0F, 556.8F, 28.0F, MenuTheme.mute());
            UiDrawing.measure8(graphics, UiDrawing.face15, obj5, 640.0F, 594.8F, 14.0F, MenuTheme.sub());
            guiShapeRenderer16.draw41(f6);
        }

        if (f2 > 562.0F) {
            float obj6 = Math.max(36.0F, 315844.0F / f2);
            float f7 = 350.0F + (562.0F - obj6) * this.scroll4.ratio142 / (f2 - 562.0F);
            guiShapeRenderer16.render191(graphics, 1170.0F, f7, 3.0F, obj6, 1.5F, UiDrawing.line());
        }
    }

    private void render97(GuiGraphicsExtractor graphics, MultiplayerScreen.Row row, MultiplayerScreen.Card card, float f, long l, ScreenRectangle screenRectangle) {
        ServerData obj = row.server();
        LanServer lanServer = row.lan();
        String str = obj != null ? "server:" + System.identityHashCode(obj) : "lan:" + lanServer.getAddress();
        if (obj != null && obj.state() == State.INITIAL) {
            this.ping(obj);
        }

        float obj2 = card.ratio639;
        float f2 = card.enabled105 && MenuTheme.inside(this.ratio144, this.ratio145, 116.0F, 350.0F, 1048.0F, 562.0F)
            ? this.hover("card:" + str, 120.0F, obj2, 1040.0F, 76.0F, f)
            : this.animate("card:" + str, 0.0F, f, 16.0F);
        float f3 = this.animate("selected:" + str, row.key() == this.state138 ? 1.0F : 0.0F, f, 12.0F);
        this.glass(graphics, 120.0F, obj2, 1040.0F, 76.0F, 14.0F);
        if (f2 > 0.01F) {
            guiShapeRenderer16.render191(graphics, 120.0F, obj2, 1040.0F, 76.0F, 14.0F, tint(0.035F * f2));
        }

        if (f3 > 0.01F) {
            guiShapeRenderer16.render191(graphics, 120.0F, obj2, 1040.0F, 76.0F, 14.0F, MenuTheme.computeIndex11(ru.veylance.client.gui.VeylanceMenuStyle.ACCENT, 0.1F * f3));
        }

        String obj3 = obj != null ? obj.name : "Мир в локальной сети";
        float f4 = 136.0F;
        float f5 = obj2 + 12.0F;
        MultiplayerScreen.Icon icon2 = obj == null ? null : (MultiplayerScreen.Icon)this.table45.computeIfAbsent(obj, ((Function)((_p0) -> MultiplayerScreen.readValue441((ServerData)_p0))));
        if (obj != null) {
            this.reset16(obj, icon2);
        }

        if (icon2 != null && icon2.enabled106 && icon2.faviconTexture2 != null && !icon2.faviconTexture2.isClosed()) {
            guiShapeRenderer16.render190(graphics, icon2.faviconTexture2.textureLocation(), f4, f5, 52.0F, 52.0F, 12.0F, 0.0F, 1.0F, 0.0F, 1.0F, -1, false);
        } else {
            render101(graphics, obj3, f4, f5, 52.0F, 12.0F, 22.0F);
        }

        boolean obj4 = obj != null && obj.state() == State.UNREACHABLE;
        boolean flag = obj != null && (obj.state() == State.PINGING || obj.state() == State.INITIAL);
        float f6 = 204.0F;
        guiShapeRenderer16.render184(graphics, f6, Math.max(346.0F, obj2), 236.0F, Math.max(0.0F, Math.min(916.0F, obj2 + 76.0F) - Math.max(346.0F, obj2)));
        float f7 = UiDrawing.text(
            graphics, UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, obj3, 15.0F, 200.0F), f6, obj2 + 25.0F, 15.0F, obj4 ? MenuTheme.sub() : UiDrawing.computeIndex47()
        );
        String str2 = obj != null ? obj.ip : lanServer.getAddress();
        UiDrawing.text(
            graphics,
            UiDrawing.face18,
            UiDrawing.resolveLabel5(UiDrawing.face18, this.minecraft.options.hideServerAddress ? "адрес скрыт" : str2, 11.5F, 230.0F),
            f6,
            obj2 + 47.5F,
            11.5F,
            MenuTheme.mute()
        );
        guiShapeRenderer16.draw40(screenRectangle);
        if (obj != null) {
            boolean obj5 = favorite(obj);
            float f8 = f6 + f7 + 8.0F;
            float f9 = this.hover("star:" + str, f8 - 3.0F, obj2 + 15.0F, 19.0F, 20.0F, f);
            if (obj5 || f2 > 0.05F || f9 > 0.01F) {
                float obj6 = obj5 ? 1.0F : Math.max(f2 * 0.6F, f9);
                UiDrawing.icon(
                    graphics,
                    obj5 ? "star" : "staro",
                    f8,
                    obj2 + 18.5F,
                    13.0F,
                    obj5 ? -674492 : MenuTheme.computeIndex11(UiDrawing.mix(MenuTheme.mute(), UiDrawing.computeIndex47(), f9), obj6)
                );
            }

            this.clickable(f8 - 3.0F, obj2 + 15.0F, 19.0F, 20.0F, makeRunnable33(this, obj), null);
        }

        float obj8 = obj2 + 38.0F;
        guiShapeRenderer16.render184(graphics, 450.0F, Math.max(346.0F, obj2), 300.0F, Math.max(0.0F, Math.min(916.0F, obj2 + 76.0F) - Math.max(346.0F, obj2)));
        if (obj4) {
            UiDrawing.text(graphics, UiDrawing.face14, "Сервер недоступен", 450.0F, obj8, 12.0F, MenuTheme.computeIndex11(-495247, 0.85F));
        } else if (obj != null) {
            List obj9 = resolveList10(obj);
            if (!obj9.isEmpty()) {
                component(graphics, (Component)obj9.get(0), 450.0F, obj8 + 4.3F, 12.0F, MenuTheme.sub(), 290.0F);
            } else if (flag) {
                UiDrawing.text(graphics, UiDrawing.face14, "Опрашиваем сервер…", 450.0F, obj8, 12.0F, MenuTheme.mute());
            }
        } else {
            UiDrawing.text(graphics, UiDrawing.face14, "Открыт в локальной сети", 450.0F, obj8, 12.0F, MenuTheme.sub());
        }

        guiShapeRenderer16.draw40(screenRectangle);
        String str3 = obj != null && obj.version != null ? obj.version.getString() : (lanServer != null ? SharedConstants.getCurrentVersion().name() : "");
        if (!str3.isBlank() && !obj4) {
            boolean obj10 = obj != null && obj.state() == State.INCOMPATIBLE;
            UiDrawing.measure8(graphics, UiDrawing.face18, UiDrawing.resolveLabel5(UiDrawing.face18, str3, 10.5F, 120.0F), 806.0F, obj8, 10.5F, obj10 ? -495247 : MenuTheme.sub());
        }

        UiDrawing.icon(graphics, "users", 880.0F, obj8 - 6.5F, 13.0F, MenuTheme.mute());
        boolean flag2 = obj != null && obj.players != null && !obj4;
        UiDrawing.text(
            graphics,
            UiDrawing.face18,
            flag2 ? formatText9(obj.players.online()) : (obj == null ? "LAN" : "—"),
            900.0F,
            obj2 + 30.5F,
            13.0F,
            flag2 ? UiDrawing.computeIndex47() : MenuTheme.mute()
        );
        UiDrawing.text(graphics, UiDrawing.face18, flag2 ? "/ " + formatText9(obj.players.max()) : "/ —", 900.0F, obj2 + 47.0F, 10.5F, MenuTheme.mute());
        int i4 = obj == null ? 2 : (!flag && !obj4 ? (int)obj.ping : -1);
        int i = flag ? (int)(l / 160000000L % 5L) : (obj4 ? 0 : (i4 < 60 ? 4 : (i4 < 120 ? 3 : (i4 < 250 ? 2 : 1))));
        int i2 = flag ? MenuTheme.sub() : (i4 < 120 ? -11870592 : -1086613);

        for (int i3 = 0; i3 < 4; i3++) {
            float obj7 = 6 + 4 * i3;
            guiShapeRenderer16.render191(graphics, 1020.0F + i3 * 7, obj2 + 46.0F - obj7, 4.0F, obj7, 1.5F, i3 < i ? i2 : tint(0.1F));
        }

        UiDrawing.text(
            graphics, UiDrawing.face18, obj4 ? "нет связи" : (flag ? "…" : i4 + " ms"), 1054.0F, obj2 + 37.5F, 11.5F, obj4 ? -1086613 : MenuTheme.sub()
        );
        float f11 = 1120.0F;
        float f12 = this.hover("play:" + str, f11, obj2 + 20.0F, 28.0F, 36.0F, f);
        float f10 = Math.max(Math.max(f2, f3), f12);
        if (f10 > 0.02F) {
            guiShapeRenderer16.render191(graphics, f11, obj2 + 20.0F, 28.0F, 36.0F, 8.0F, MenuTheme.computeIndex11(ru.veylance.client.gui.VeylanceMenuStyle.ACCENT, (0.16F + 0.2F * f12) * f10));
            UiDrawing.icon(graphics, "play", f11 + 6.0F, obj2 + 30.0F, 16.0F, MenuTheme.computeIndex11(UiDrawing.mix(ru.veylance.client.gui.VeylanceMenuStyle.ACCENT, UiDrawing.computeIndex47(), f12), f10));
        }

        if (f10 < 0.98F) {
            UiDrawing.icon(graphics, "dots", f11 + 6.0F, obj2 + 30.0F, 16.0F, MenuTheme.computeIndex11(MenuTheme.mute(), 1.0F - f10));
        }

        this.clickable(f11, obj2 + 20.0F, 28.0F, 36.0F, makeRunnable34(this, row), null);
    }

    private static void render101(GuiGraphicsExtractor graphics, String str, float f, float f2, float f3, float f4, float f5) {
        int obj = tint(str);
        guiShapeRenderer16.render191(graphics, f, f2, f3, f3, f4, MenuTheme.computeIndex11(obj, 0.18F));
        String str2 = str.isBlank() ? "?" : str.strip().substring(0, str.strip().offsetByCodePoints(0, 1)).toUpperCase(Locale.ROOT);
        UiDrawing.measure8(graphics, UiDrawing.face16, str2, f + f3 / 2.0F, f2 + f3 / 2.0F, f5, obj | 0xFF000000);
    }

    private float compute76(GuiGraphicsExtractor graphics, ServerData serverData, LanServer lanServer, float f, float f2, long l) {
        if (serverData == null) {
            return 90.0F;
        }

        boolean obj = serverData.state() == State.UNREACHABLE;
        boolean flag = serverData.state() == State.PINGING || serverData.state() == State.INITIAL;
        int i = !flag && !obj ? (int)serverData.ping : -1;
        if (obj) {
            UiDrawing.measure10(graphics, UiDrawing.face15, "не отвечает", f, f2 - 8.0F, 11.5F, -495247);
        } else {
            float obj2 = f - 18.0F;
            float[] floats = new float[]{4.0F, 7.0F, 10.0F, 12.0F};
            int i2 = flag ? (int)(l / 160000000L % 5L) : (i < 60 ? 4 : (i < 120 ? 3 : (i < 250 ? 2 : 1)));
            int i3 = flag ? MenuTheme.sub() : (i < 120 ? -11870592 : -674492);

            for (int i4 = 0; i4 < 4; i4++) {
                guiShapeRenderer16.render191(graphics, obj2 + i4 * 5, f2 - 2.0F - floats[i4], 3.0F, floats[i4], 1.0F, i4 < i2 ? i3 : tint(0.14F));
            }

            UiDrawing.measure10(graphics, UiDrawing.face18, flag ? "…" : i + " ms", obj2 - 8.0F, f2 - 8.0F, 11.0F, MenuTheme.sub());
        }

        String obj3 = serverData.players != null && !obj ? formatText9(serverData.players.online()) + " / " + formatText9(serverData.players.max()) : "—";
        float f3 = UiDrawing.measure10(graphics, UiDrawing.face18, obj3, f, f2 + 10.0F, 10.5F, MenuTheme.mute());
        UiDrawing.icon(graphics, "users", f - f3 - 18.0F, f2 + 4.0F, 12.0F, MenuTheme.mute());
        return Math.max(110.0F, f3 + 18.0F);
    }

    private void render93(GuiGraphicsExtractor graphics, float f, long l) {
        MultiplayerScreen.Row obj = this.resolveRow2();
        this.ratio655 = MenuTheme.approach(this.ratio655, obj != null ? 1.0F : 0.0F, f, 12.0F);
        float f2 = guiShapeRenderer16.opacity();
        this.glass(graphics, 1200.0F, 298.0F, 600.0F, 558.0F, 16.0F);
        if (obj != null && (this.row4 == null || obj.key() != this.row4.key())) {
            this.row5 = this.row4;
            this.row4 = obj;
            this.stamp103 = System.nanoTime();
        }

        MultiplayerScreen.Row obj2 = this.row4;
        float f3 = this.row5 == null ? 1.0F : Math.min(1.0F, (float)(System.nanoTime() - this.stamp103) / 3.8E8F);
        float f10 = 1.0F - (1.0F - f3) * (1.0F - f3) * (1.0F - f3);
        if (f10 >= 1.0F) {
            this.row5 = null;
        }

        float obj3 = 1.0F - MenuTheme.smooth(this.ratio655);
        if (obj3 > 0.01F) {
            guiShapeRenderer16.draw41(f2 * obj3);
            UiDrawing.render37(graphics, "globe", 1500.0F, 547.0F, 28.0F, MenuTheme.mute());
            UiDrawing.measure8(graphics, UiDrawing.face15, "Выберите сервер из списка", 1500.0F, 587.0F, 14.0F, MenuTheme.sub());
            int i = this.entries54.size() - 1;

            for (int i2 = 0; i >= 0 && i2 < 2; i2++) {
                ScreenButtonHarvester.Entry obj4 = (ScreenButtonHarvester.Entry)this.entries54.get(i);
                String str = UiDrawing.resolveLabel5(UiDrawing.face16, obj4.label(), 12.5F, 514.0F);
                if (obj == null) {
                    String obj7 = "mod:" + i;
                    float f16 = 1228.0F;
                    float f17 = 792.0F - i2 * 44;
                    float f18 = 544.0F;
                    Objects.requireNonNull(obj4);
                    this.wbutton(graphics, obj7, f16, f17, f18, 36.0F, null, str, 0, true, f, makeRunnable35(obj4));
                }

                i--;
            }

            guiShapeRenderer16.draw41(f2);
        }

        if (this.ratio655 > 0.01F && obj2 != null) {
            guiShapeRenderer16.draw41(f2 * MenuTheme.smooth(this.ratio655));
            ServerData serverData = obj2.server();
            String str7 = serverData != null ? serverData.name : "Мир в локальной сети";
            float f12 = guiShapeRenderer16.opacity();
            if (this.row5 != null) {
                guiShapeRenderer16.draw41(f12 * (1.0F - f10));
                this.render89(graphics, this.row5, 1200.0F, 298.0F, 600.0F);
            }

            guiShapeRenderer16.draw41(f12 * f10);
            this.render89(graphics, obj2, 1200.0F, 298.0F, 600.0F);
            guiShapeRenderer16.draw41(f12);
            float f14 = 1228.0F;
            float f4 = 448.0F;
            if (this.row5 != null) {
                guiShapeRenderer16.draw41(f12 * (1.0F - f10));
                float f5 = 1.0F - 0.12F * f10;
                graphics.pose().pushMatrix();
                graphics.pose().translate(f14 + 42.0F, f4 + 42.0F);
                graphics.pose().scale(f5, f5);
                graphics.pose().translate(-f14 - 42.0F, -f4 - 42.0F);
                this.render91(graphics, this.row5, f14, f4);
                graphics.pose().popMatrix();
            }

            guiShapeRenderer16.draw41(f12 * f10);
            float f15 = 0.88F + 0.12F * f10;
            graphics.pose().pushMatrix();
            graphics.pose().translate(f14 + 42.0F, f4 + 42.0F);
            graphics.pose().scale(f15, f15);
            graphics.pose().translate(-f14 - 42.0F, -f4 - 42.0F);
            this.render91(graphics, obj2, f14, f4);
            graphics.pose().popMatrix();
            guiShapeRenderer16.draw41(f12);
            String str2 = serverData != null ? serverData.ip : obj2.lan().getAddress();
            String str3 = this.minecraft.options.hideServerAddress ? "адрес скрыт" : str2;
            UiDrawing.measure11(graphics, "det.name", UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, str7, 26.0F, 444.0F), 1328.0F, 491.0F, 26.0F, UiDrawing.computeIndex47());
            float f6 = UiDrawing.width(UiDrawing.face18, UiDrawing.resolveLabel5(UiDrawing.face18, str3, 12.0F, 420.0F), 12.0F);
            UiDrawing.measure11(graphics, "det.ip", UiDrawing.face18, UiDrawing.resolveLabel5(UiDrawing.face18, str3, 12.0F, 420.0F), 1328.0F, 516.0F, 12.0F, MenuTheme.sub());
            if (!this.minecraft.options.hideServerAddress) {
                float obj5 = this.hover("det.copy", 1328.0F, 506.0F, f6 + 24.0F, 20.0F, f);
                UiDrawing.icon(graphics, "copy", 1328.0F + f6 + 8.0F, 510.0F, 12.0F, UiDrawing.mix(MenuTheme.mute(), UiDrawing.computeIndex47(), obj5));
                this.clickable(1328.0F, 506.0F, f6 + 24.0F, 20.0F, makeRunnable36(this, str2), null);
            }

            List obj6 = serverData != null ? resolveList10(serverData) : List.of();
            ScreenRectangle screenRectangle = guiShapeRenderer16.resolveScreenRectangle2();
            guiShapeRenderer16.render185(graphics, 1228.0F, 542.0F, 544.0F, 44.0F);
            if (!obj6.isEmpty()) {
                component(graphics, (Component)obj6.get(0), 1228.0F, 558.7F, 13.0F, MenuTheme.sub(), 544.0F);
            }

            if (obj6.size() > 1) {
                component(graphics, (Component)obj6.get(1), 1228.0F, 576.7F, 13.0F, MenuTheme.sub(), 544.0F);
            }

            if (obj6.isEmpty()) {
                UiDrawing.text(
                    graphics, UiDrawing.face14, serverData == null ? "Открыт в локальной сети" : "Описание появится после пинга", 1228.0F, 554.0F, 13.0F, MenuTheme.sub()
                );
            }

            guiShapeRenderer16.draw40(screenRectangle);
            boolean flag = serverData != null && serverData.state() == State.UNREACHABLE;
            boolean flag2 = serverData != null && (serverData.state() == State.SUCCESSFUL || serverData.state() == State.INCOMPATIBLE);
            String str4 = serverData != null && serverData.version != null ? serverData.version.getString() : SharedConstants.getCurrentVersion().name();
            String str5 = serverData != null && serverData.players != null && !flag ? formatText9(serverData.players.online()) + " / " + formatText9(serverData.players.max()) : "—";
            String str6 = flag2
                ? serverData.ping + " ms" + (serverData.ping < 60L ? " · стабильно" : (serverData.ping < 150L ? "" : " · высокий"))
                : (flag ? "нет связи" : (serverData == null ? "LAN" : "…"));
            AccountManager.Account account = AccountManager.INSTANCE.active();
            float f7 = 601.0F;
            this.render90(graphics, "Версия", UiDrawing.resolveLabel5(UiDrawing.face15, str4, 12.5F, 380.0F), f7, UiDrawing.computeIndex47());
            guiShapeRenderer16.render191(graphics, 1228.0F, f7 + 18.0F, 544.0F, 1.0F, 0.0F, tint(0.05F));
            this.render90(graphics, "Онлайн", str5, f7 + 36.0F, UiDrawing.computeIndex47());
            guiShapeRenderer16.render191(graphics, 1228.0F, f7 + 54.0F, 544.0F, 1.0F, 0.0F, tint(0.05F));
            this.render90(graphics, "Пинг", str6, f7 + 72.0F, flag ? -1086613 : UiDrawing.computeIndex47());
            guiShapeRenderer16.render191(graphics, 1228.0F, f7 + 90.0F, 544.0F, 1.0F, 0.0F, tint(0.05F));
            this.render90(graphics, "Аккаунт", account == null ? "—" : account.name(), f7 + 108.0F, UiDrawing.computeIndex47());
            boolean flag3 = obj != null && this.ratio655 > 0.5F;
            this.wbutton(graphics, "act.connect", 1228.0F, 737.0F, 544.0F, 48.0F, "play", "Подключиться", 1, flag3, f, makeRunnable37(this, obj));
            boolean flag4 = flag3 && obj.server() != null;
            float f8 = 176.0F;
            float f9 = 794.0F;
            this.wbutton(graphics, "act.edit", 1228.0F, f9, f8, 36.0F, "edit", "Изменить", 0, flag4, f, makeRunnable38(this, obj));
            this.wbutton(graphics, "act.ping", 1228.0F + f8 + 8.0F, f9, f8, 36.0F, "refresh", "Обновить", 0, flag3, f, makeRunnable39(this));
            this.wbutton(
                graphics,
                "act.delete",
                1228.0F + (f8 + 8.0F) * 2.0F,
                f9,
                f8,
                36.0F,
                "trash",
                "Удалить",
                2,
                flag4,
                f,
                makeF3(this, obj)
            );
            guiShapeRenderer16.draw41(f2);
        }

        this.render98(graphics, this.menuTextField11, "link", 1200.0F, 872.0F, 552.0F, 40.0F, f, l);
        float f11 = this.hover("quick", 1760.0F, 872.0F, 40.0F, 40.0F, f);
        float f13 = this.animate("quick.on", this.menuTextField11.label146.isBlank() ? 0.0F : 1.0F, f, 10.0F);
        guiShapeRenderer16.render191(graphics, 1760.0F, 872.0F, 40.0F, 40.0F, 11.0F, UiDrawing.mix(this.chromeFill(), UiDrawing.computeIndex30(f11), f13));
        UiDrawing.icon(graphics, "play", 1773.0F, 885.0F, 14.0F, UiDrawing.mix(MenuTheme.mute(), UiDrawing.computeIndex36(), f13));
        if (!this.menuTextField11.label146.isBlank()) {
            this.clickable(1760.0F, 872.0F, 40.0F, 40.0F, makeRunnable40(this), null);
        }
    }

    private void render90(GuiGraphicsExtractor graphics, String str, String str2, float f, int i) {
        UiDrawing.text(graphics, UiDrawing.face14, str, 1228.0F, f, 12.5F, MenuTheme.sub());
        UiDrawing.measure11(graphics, "det.v." + str, UiDrawing.face15, str2, 1772.0F - UiDrawing.width(UiDrawing.face15, str2, 12.5F), f, 12.5F, i);
    }

    private void render89(GuiGraphicsExtractor graphics, MultiplayerScreen.Row row, float f, float f2, float f3) {
        ServerData obj = row.server();
        MultiplayerScreen.Icon icon = obj == null ? null : (MultiplayerScreen.Icon)this.table45.get(obj);
        String str = obj != null ? obj.name + "|" + obj.ip : "lan|" + row.lan().getAddress();
        byte[] bytes = icon != null && icon.enabled106 ? icon.rawByteArray2 : null;
        Identifier id = ServerCardBanners.get(str, bytes, tint(obj != null ? obj.name : "lan"));
        float f4 = f3 * 116.0F / 300.0F;
        guiShapeRenderer16.render190(graphics, id, f, f2, f3, f4, 16.0F, 0.0F, 1.0F, 0.0F, 1.0F, -1, false);
    }

    private void render91(GuiGraphicsExtractor graphics, MultiplayerScreen.Row row, float f, float f2) {
        ServerData obj = row.server();
        MultiplayerScreen.Icon icon = obj == null ? null : (MultiplayerScreen.Icon)this.table45.get(obj);
        if (icon != null && icon.enabled106 && icon.faviconTexture2 != null && !icon.faviconTexture2.isClosed()) {
            guiShapeRenderer16.render190(graphics, icon.faviconTexture2.textureLocation(), f, f2, 84.0F, 84.0F, 18.0F, 0.0F, 1.0F, 0.0F, 1.0F, -1, false);
        } else {
            render101(graphics, obj != null ? obj.name : "LAN", f, f2, 84.0F, 18.0F, 34.0F);
        }
    }

    private void render103(GuiGraphicsExtractor graphics, MultiplayerScreen.Row row, float f, float f2, float f3, float f4) {
        ServerData obj = row.server();
        MultiplayerScreen.Icon icon = obj == null ? null : (MultiplayerScreen.Icon)this.table45.get(obj);
        if (icon != null && icon.enabled106 && icon.faviconTexture2 != null && !icon.faviconTexture2.isClosed()) {
            guiShapeRenderer16.render190(graphics, icon.faviconTexture2.textureLocation(), f, f2, f3, f3, f4, 0.0F, 1.0F, 0.0F, 1.0F, -1, false);
        } else {
            guiShapeRenderer16.render191(graphics, f, f2, f3, f3, f4, tint(0.1F));
            UiDrawing.render37(graphics, obj == null ? "wifi" : "globe", f + f3 / 2.0F, f2 + f3 / 2.0F, f3 * 0.4F, MenuTheme.sub());
        }
    }

    private void render102(GuiGraphicsExtractor graphics, MultiplayerScreen.Row row, float f, float f2, float f3, float f4) {
        ServerData obj = row.server();
        List list = obj != null ? resolveList10(obj) : List.of();
        if (!list.isEmpty()) {
            component(graphics, (Component)list.get(0), f + 12.0F, f2 + 21.0F + f4, 12.0F, MenuTheme.sub(), f3 - 24.0F);
        }

        if (list.size() > 1) {
            component(graphics, (Component)list.get(1), f + 12.0F, f2 + 39.0F + f4, 12.0F, MenuTheme.sub(), f3 - 24.0F);
        }

        if (list.isEmpty()) {
            UiDrawing.text(
                graphics,
                UiDrawing.face15,
                obj == null ? "Открыт в локальной сети" : "Описание сервера появится после пинга",
                f + 12.0F,
                f2 + 28.0F + f4,
                12.0F,
                MenuTheme.mute()
            );
        }
    }

    private void process90() {
        String obj = this.menuTextField11.label146.strip();
        if (!obj.isEmpty() && ServerAddress.isValidAddress(obj)) {
            this.join(new ServerData(obj, obj, Type.OTHER));
        } else {
            this.focus(this.menuTextField11);
        }
    }

    private static int tint(String str) {
        int[] obj = new int[]{-1551330, -1531602, -10802218, -14705046, -2516450, -11568129, -2739348, -13917244};
        return obj[Math.floorMod(str.toLowerCase(Locale.ROOT).hashCode(), obj.length)];
    }

    private static void render99(GuiGraphicsExtractor graphics, String str, int i, float f, float f2) {
        guiShapeRenderer16.render191(graphics, f, f2, 48.0F, 48.0F, 10.0F, i);
        guiShapeRenderer16.render186(graphics, f, f2, 48.0F, 48.0F, 10.0F, 1090519039, 1);
        StringBuilder stringBuilder = new StringBuilder();

        for (String str2 : str.strip().split("[\\s_\\-.]+")) {
            if (!str2.isEmpty() && stringBuilder.length() < 2) {
                stringBuilder.appendCodePoint(str2.codePointAt(0));
            }
        }

        if (stringBuilder.length() < 2 && str.strip().length() > 1 && stringBuilder.length() == 1) {
            String obj = str.strip();

            for (int i2 = 1; i2 < obj.length() && stringBuilder.length() < 2; i2++) {
                if (Character.isUpperCase(obj.charAt(i2))) {
                    stringBuilder.append(obj.charAt(i2));
                }
            }
        }

        String obj2 = stringBuilder.isEmpty() ? "?" : stringBuilder.toString().toUpperCase(Locale.ROOT);
        UiDrawing.measure8(graphics, UiDrawing.face17, obj2, f + 24.0F, f2 + 24.0F, 16.0F, -1);
    }

    private static String formatText9(int i) {
        return String.format(Locale.ROOT, "%,d", i).replace(',', ' ');
    }

    private int computeIndex66(ServerData serverData) {
        for (int i = 0; i < this.serverList1.size(); i++) {
            if (this.serverList1.get(i) == serverData) {
                return i;
            }
        }

        return -1;
    }

    private ServerData resolveServerData(MultiplayerScreen.Row row) {
        return row.server() != null ? row.server() : new ServerData(row.lan().getMotd(), row.lan().getAddress(), Type.LAN);
    }

    private MultiplayerScreen.Row resolveRow2() {
        for (MultiplayerScreen.Row row : (Iterable<MultiplayerScreen.Row>)(Object)(this.resolveList11())) {
            if (row.key() == this.state138) {
                return row;
            }
        }

        return null;
    }

    private static List resolveList10(ServerData serverData) {
        if (serverData.state() != State.UNREACHABLE || serverData.motd != null && !serverData.motd.getString().isBlank()) {
            if (serverData.motd == null) {
                return List.of();
            }

            ArrayList obj = new ArrayList();
            MotdTextAccumulator motdTextAccumulator = new MotdTextAccumulator();
            StringDecomposer.iterateFormatted(serverData.motd, Style.EMPTY, makeFormattedCharSink(obj, motdTextAccumulator));
            obj.add(motdTextAccumulator.component);
            obj.replaceAll(((UnaryOperator)((_p0) -> MultiplayerScreen.readValue444((Component)_p0))));
            obj.removeIf(((Predicate)((_p0) -> MultiplayerScreen.readValue445((Component)_p0))));
            return obj;
        } else {
            return List.of(Component.literal("Не удалось подключиться").withColor(16747136));
        }
    }

    private static Component resolveComponent2(Component component) {
        MutableComponent obj = Component.empty();
        boolean[] flags = new boolean[]{false};
        component.visit(makeStyledContentConsumer(flags, obj), Style.EMPTY);
        return obj;
    }

    private void reset16(ServerData serverData, MultiplayerScreen.Icon icon) {
        byte[] iconBytes = serverData.getIconBytes();
        if (icon.faviconTexture2 == null || icon.faviconTexture2.isClosed()) {
            icon.faviconTexture2 = FaviconTexture.forServer(this.minecraft.getTextureManager(), serverData.ip);
            icon.rawByteArray2 = null;
            icon.enabled106 = false;
        }

        if (!Arrays.equals(iconBytes, icon.rawByteArray2) || !icon.enabled106 && iconBytes != null) {
            icon.rawByteArray2 = iconBytes;
            if (iconBytes == null) {
                icon.faviconTexture2.clear();
                icon.enabled106 = false;
            } else {
                try {
                    icon.faviconTexture2.upload(NativeImage.read(iconBytes));
                    icon.enabled106 = true;
                } catch (Throwable failure) {
                    logger5.error("Invalid icon for server {} ({})", serverData.name, serverData.ip, failure);
                    icon.enabled106 = false;
                }
            }
        }

    }

    private void ping(ServerData serverData) {
        serverData.setState(State.PINGING);
        serverData.motd = CommonComponents.EMPTY;
        serverData.status = CommonComponents.EMPTY;
        threadPoolExecutor.submit(makeRunnable41(this, serverData));
    }

    private void refresh() {
        this.serverStatusPinger2.removeAll();
        this.serverList1.load();
        this.table46.clear();
        this.table45.values().forEach(((Consumer)((_p0) -> { MultiplayerScreen.writeValue298((MultiplayerScreen.Icon)_p0); })));
        this.table45.clear();
        this.state138 = null;
    }

    private void join(ServerData serverData) {
        ClientSupport17.prepare(serverData);
        ConnectScreen.startConnecting(this, this.minecraft, ServerAddress.parseString(serverData.ip), serverData, false, null);
    }

    private void add() {
        this.reset15(null);
    }

    private void edit(ServerData serverData) {
        this.reset15(serverData);
    }

    private void delete(ServerData serverData) {
        this.serverData5 = serverData;
        this.serverData6 = serverData;
    }

    private boolean check38() {
        return this.enabled109 || this.enabled108 || this.serverData5 != null;
    }

    private void reset13() {
        ServerData obj = this.serverData5;
        this.serverData5 = null;
        if (obj != null) {
            this.serverList1.remove(obj);
            this.serverList1.save();
            if (this.state138 == obj) {
                this.state138 = null;
            }
        }
    }

    private void render92(GuiGraphicsExtractor graphics, float f) {
        this.ratio656 = MenuTheme.approach(this.ratio656, this.serverData5 != null ? 1.0F : 0.0F, f, 13.0F);
        if (!(this.ratio656 < 0.01F) && this.serverData6 != null) {
            ServerData obj = this.serverData6;
            float f2 = MenuTheme.smooth(this.ratio656);
            float f3 = guiShapeRenderer16.opacity();
            guiShapeRenderer16.draw41(f3 * f2);
            guiShapeRenderer16.render191(graphics, -400.0F, -400.0F, 2720.0F, 1880.0F, 0.0F, MenuTheme.computeIndex11(UiDrawing.computeIndex50(), 0.55F));
            if (this.serverData5 != null) {
                this.clickable(-400.0F, -400.0F, 2720.0F, 1880.0F, makeRunnable42(this), null);
            }

            float obj2 = 760.0F;
            float f4 = 407.5F;
            float f5 = 0.93F + 0.07F * f2;
            graphics.pose().pushMatrix();
            graphics.pose().translate(960.0F, 540.0F + (1.0F - f2) * 14.0F);
            graphics.pose().scale(f5, f5);
            graphics.pose().translate(-960.0F, -540.0F);
            guiShapeRenderer16.render186(graphics, obj2 - 14.0F, f4 - 6.0F, 428.0F, 293.0F, 24.0F, 1711276032, 3);
            this.dialogGlass(graphics, obj2, f4, 400.0F, 265.0F, 16.0F, MenuTheme.computeIndex11(UiDrawing.computeIndex50(), 0.55F));
            guiShapeRenderer16.outline(graphics, obj2, f4, 400.0F, 265.0F, 16.0F, UiDrawing.white(0.06F), 1.25F);
            if (this.serverData5 != null) {
                this.clickable(obj2, f4, 400.0F, 265.0F, ((Runnable)(() -> { MultiplayerScreen.writeValue300(); })), null);
            }

            UiDrawing.icon(graphics, "trash", 951.0F, f4 + 23.0F, 18.0F, UiDrawing.computeIndex25());
            UiDrawing.measure8(graphics, UiDrawing.face16, "Удалить сервер?", 960.0F, f4 + 57.0F + 11.5F, 18.0F, UiDrawing.white(0.97F));
            UiDrawing.measure8(graphics, UiDrawing.face15, "Сервер пропадёт из списка навсегда. Это действие", 960.0F, f4 + 85.0F + 8.0F, 12.0F, UiDrawing.white(0.5F));
            UiDrawing.measure8(graphics, UiDrawing.face15, "нельзя отменить.", 960.0F, f4 + 101.0F + 8.0F, 12.0F, UiDrawing.white(0.5F));
            float f6 = f4 + 133.0F;
            guiShapeRenderer16.render191(graphics, obj2 + 23.0F, f6, 354.0F, 55.0F, 10.0F, UiDrawing.white(0.05F));
            guiShapeRenderer16.outline(graphics, obj2 + 23.0F, f6, 354.0F, 55.0F, 10.0F, UiDrawing.white(0.05F), 1.25F);
            UiDrawing.text(
                graphics,
                UiDrawing.face16,
                UiDrawing.resolveLabel5(UiDrawing.face16, ClientSessionStats.name(obj), 13.5F, 330.0F),
                obj2 + 34.0F,
                f6 + 19.5F,
                13.5F,
                UiDrawing.white(0.95F)
            );
            UiDrawing.text(graphics, UiDrawing.face14, UiDrawing.resolveLabel5(UiDrawing.face14, obj.ip, 11.5F, 330.0F), obj2 + 34.0F, f6 + 37.0F, 11.5F, UiDrawing.white(0.45F));
            float f7 = f4 + 204.0F;
            float f8 = this.hover("del.cancel", obj2 + 23.0F, f7, 174.0F, 40.0F, f);
            float f9 = this.hover("del.ok", obj2 + 205.0F, f7, 172.0F, 40.0F, f);
            guiShapeRenderer16.render191(graphics, obj2 + 23.0F, f7, 174.0F, 40.0F, 9.0F, UiDrawing.mix(UiDrawing.computeIndex18(), tint(0.14F), 0.5F * f8));
            guiShapeRenderer16.outline(graphics, obj2 + 23.0F, f7, 174.0F, 40.0F, 9.0F, UiDrawing.white(0.06F), 1.25F);
            UiDrawing.measure8(graphics, UiDrawing.face15, "Отмена", obj2 + 23.0F + 87.0F, f7 + 20.0F, 13.5F, UiDrawing.white(0.9F));
            guiShapeRenderer16.render186(graphics, obj2 + 199.0F, f7 - 4.0F, 184.0F, 54.0F, 14.0F, MenuTheme.computeIndex11(UiDrawing.computeIndex25(), 0.3F + 0.15F * f9), 3);
            guiShapeRenderer16.render191(graphics, obj2 + 205.0F, f7, 172.0F, 40.0F, 9.0F, UiDrawing.mix(UiDrawing.computeIndex25(), -1, 0.12F * f9));
            float f10 = 19.0F + UiDrawing.width(UiDrawing.face16, "Удалить", 13.5F);
            float f11 = obj2 + 205.0F + (172.0F - f10) / 2.0F;
            UiDrawing.icon(graphics, "trash", f11, f7 + 13.5F, 13.0F, -15070706);
            UiDrawing.text(graphics, UiDrawing.face16, "Удалить", f11 + 19.0F, f7 + 20.0F, 13.5F, -15070706);
            if (this.serverData5 != null) {
                this.clickable(obj2 + 23.0F, f7, 174.0F, 40.0F, makeRunnable43(this), null);
                this.clickable(obj2 + 205.0F, f7, 172.0F, 40.0F, makeRunnable44(this), null);
            }

            graphics.pose().popMatrix();
            guiShapeRenderer16.draw41(f3);
        }
    }

    private void reset15(ServerData serverData) {
        this.enabled108 = true;
        this.serverData7 = serverData;
        this.menuTextField13.clear();
        this.menuTextField14.clear();
        if (serverData != null) {
            this.menuTextField13.setQuiet(serverData.name);
            this.menuTextField14.setQuiet(serverData.ip);
            this.serverPackStatus1 = serverData.getResourcePackStatus();
            this.serverData8 = serverData;
            this.label265 = serverData.ip;
        } else {
            this.serverPackStatus1 = ServerPackStatus.PROMPT;
            this.serverData8 = null;
            this.label265 = "";
        }

        this.focus(this.menuTextField13);
    }

    private void process89() {
        this.enabled108 = false;
        this.focus(null);
        this.menuTextField13.hide();
        this.menuTextField14.hide();
    }

    private void process91() {
        String ip = this.menuTextField14.label146.strip();
        String name = this.menuTextField13.label146.strip();
        if (ip.isEmpty()) {
            this.focus(this.menuTextField14);
        } else {
            if (name.isEmpty()) {
                name = I18n.get("selectServer.defaultName");
            }

            if (this.serverData7 == null) {
                ServerData serverData = new ServerData(name, ip, Type.OTHER);
                serverData.setResourcePackStatus(this.serverPackStatus1);
                ServerData serverData2 = this.serverList1.unhide(ip);
                if (serverData2 != null) {
                    serverData2.copyNameIconFrom(serverData);
                } else {
                    this.serverList1.add(serverData, false);
                }

                this.state138 = serverData2 != null ? serverData2 : serverData;
            } else {
                this.serverData7.name = name;
                this.serverData7.ip = ip;
                this.serverData7.setState(State.INITIAL);
                this.serverData7.setResourcePackStatus(this.serverPackStatus1);
                MultiplayerScreen.Icon icon = (MultiplayerScreen.Icon)this.table45.remove(this.serverData7);
                if (icon != null && icon.faviconTexture2 != null) {
                    icon.faviconTexture2.close();
                }
            }

            this.serverList1.save();
            this.process89();
        }
    }

    private void process92() {
        String obj = this.menuTextField14.label146.strip();
        if (!obj.equals(this.label265)) {
            if (!obj.equals(this.label266)) {
                this.label266 = obj;
                this.stamp104 = System.currentTimeMillis();
            }

            if (System.currentTimeMillis() - this.stamp104 >= 600L && !obj.isEmpty() && ServerAddress.isValidAddress(obj)) {
                this.label265 = obj;
                this.serverData8 = new ServerData(obj, obj, Type.OTHER);
                this.ping(this.serverData8);
            } else if (obj.isEmpty()) {
                this.serverData8 = null;
                this.label265 = "";
            }
        }
    }

    private void render95(GuiGraphicsExtractor graphics, float f, long l) {
        this.ratio657 = MenuTheme.approach(this.ratio657, this.enabled108 ? 1.0F : 0.0F, f, 12.0F);
        if (!(this.ratio657 < 0.01F)) {
            if (this.enabled108) {
                this.process92();
            }

            float obj = MenuTheme.smooth(this.ratio657);
            float f2 = guiShapeRenderer16.opacity();
            guiShapeRenderer16.draw41(f2 * obj);
            guiShapeRenderer16.render191(graphics, -400.0F, -400.0F, 2720.0F, 1880.0F, 0.0F, MenuTheme.computeIndex11(UiDrawing.computeIndex50(), 0.55F));
            if (this.enabled108) {
                this.clickable(-400.0F, -400.0F, 2720.0F, 1880.0F, makeRunnable45(this), null);
            }

            float obj2 = 720.0F;
            float f3 = 310.0F;
            float f4 = 0.92F + 0.08F * obj;
            graphics.pose().pushMatrix();
            graphics.pose().translate(960.0F, 540.0F + (1.0F - obj) * 16.0F);
            graphics.pose().scale(f4, f4);
            graphics.pose().translate(-960.0F, -540.0F);
            this.dialogGlass(graphics, obj2, f3, 480.0F, 454.0F, 5.0F, 0xB013141B);

            if (this.enabled108) {
                this.clickable(obj2, f3, 480.0F, 454.0F, ((Runnable)(() -> { MultiplayerScreen.writeValue304(); })), null);
            }

            int obj3 = ru.veylance.client.gui.VeylanceMenuStyle.ACCENT;
            float f5 = obj2 + 23.0F;
            UiDrawing.text(graphics, UiDrawing.face16, "Информация о сервере", f5, f3 + 23.0F + 10.0F, 16.0F, UiDrawing.white(0.97F));
            UiDrawing.text(
                graphics,
                UiDrawing.face15,
                this.serverData7 == null ? "Название, адрес и ресурсы" : "Изменение сервера в списке",
                f5,
                f3 + 23.0F + 28.0F,
                11.5F,
                UiDrawing.white(0.45F)
            );
            float f6 = this.hover("info.close", f5 + 434.0F - 28.0F, f3 + 26.5F, 28.0F, 28.0F, f);
            guiShapeRenderer16.render191(graphics, f5 + 434.0F - 28.0F, f3 + 26.5F, 28.0F, 28.0F, 4.0F, MenuTheme.computeIndex11(0xFFCA4055,0.12F + 0.16F * f6));
            UiDrawing.icon(graphics, "x", f5 + 434.0F - 20.0F, f3 + 34.5F, 12.0F, UiDrawing.mix(UiDrawing.white(0.6F), -1, f6));
            if (this.enabled108) {
                this.clickable(f5 + 434.0F - 28.0F, f3 + 26.5F, 28.0F, 28.0F, makeRunnable46(this), null);
            }

            float obj4 = f3 + 72.0F;
            UiDrawing.text(graphics, UiDrawing.face15, "Предпросмотр", f5, obj4 + 7.0F, 11.5F, UiDrawing.white(0.45F));
            float f14 = obj4 + 20.0F;
            ServerData serverData = this.serverData8;
            boolean flag = serverData != null && (serverData.state() == State.SUCCESSFUL || serverData.state() == State.INCOMPATIBLE);
            boolean flag2 = serverData != null && serverData.state() == State.UNREACHABLE;
            guiShapeRenderer16.render191(graphics, f5, f14, 434.0F, 62.0F, 4.0F, flag ? MenuTheme.computeIndex11(UiDrawing.computeIndex29(), 0.05F) : UiDrawing.white(0.04F));

            String str = this.menuTextField13.label146.isBlank() ? "Сервер Minecraft" : this.menuTextField13.label146;
            MultiplayerScreen.Icon icon2 = serverData != null ? (MultiplayerScreen.Icon)this.table45.computeIfAbsent(serverData, ((Function)((_p0) -> MultiplayerScreen.readValue449((ServerData)_p0)))) : null;
            if (icon2 != null) {
                this.reset16(serverData, icon2);
            }

            if (icon2 != null && icon2.enabled106 && icon2.faviconTexture2 != null && !icon2.faviconTexture2.isClosed()) {
                guiShapeRenderer16.render190(graphics, icon2.faviconTexture2.textureLocation(), f5 + 11.0F, f14 + 11.0F, 40.0F, 40.0F, 9.0F, 0.0F, 1.0F, 0.0F, 1.0F, -1, false);
            } else {
                guiShapeRenderer16.render191(graphics, f5 + 11.0F, f14 + 11.0F, 40.0F, 40.0F, 9.0F, tint(str));
                guiShapeRenderer16.render186(graphics, f5 + 11.0F, f14 + 11.0F, 40.0F, 40.0F, 9.0F, 1090519039, 1);
                UiDrawing.measure8(graphics, UiDrawing.face17, str.substring(0, 1).toUpperCase(Locale.ROOT), f5 + 31.0F, f14 + 31.0F, 15.0F, -1);
            }

            float obj5 = f5 + 63.0F;
            float f7 = UiDrawing.text(
                graphics, UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, str, 13.5F, 220.0F), obj5, f14 + 14.5F + 8.5F, 13.5F, UiDrawing.white(0.95F)
            );
            if (serverData != null) {
                String obj6 = flag ? "Онлайн" : (flag2 ? "Не отвечает" : "Проверка…");
                int i = flag ? UiDrawing.computeIndex29() : (flag2 ? UiDrawing.computeIndex25() : UiDrawing.white(0.5F));
                float f8 = UiDrawing.width(UiDrawing.face16, obj6, 9.5F) + 12.0F + (flag ? 12 : 0);
                float f9 = obj5 + f7 + 6.0F;
                guiShapeRenderer16.render191(graphics, f9, f14 + 15.5F, f8, 15.0F, 4.0F, MenuTheme.computeIndex11(i, 0.15F));
                if (flag) {
                    UiDrawing.icon(graphics, "check", f9 + 6.0F, f14 + 19.0F, 8.0F, i);
                }

                UiDrawing.text(graphics, UiDrawing.face16, obj6, f9 + 6.0F + (flag ? 12 : 0), f14 + 23.0F, 9.5F, i);
            }

            List obj8 = serverData != null ? resolveList10(serverData) : List.of();
            if (!obj8.isEmpty()) {
                component(graphics, (Component)obj8.get(0), obj5, f14 + 14.5F + 26.0F, 11.0F, UiDrawing.white(0.55F), 290.0F);
            } else {
                UiDrawing.text(
                    graphics,
                    UiDrawing.face15,
                    this.menuTextField14.label146.isBlank() ? "Адрес не указан" : this.menuTextField14.label146.strip(),
                    obj5,
                    f14 + 14.5F + 26.0F,
                    11.0F,
                    UiDrawing.white(0.45F)
                );
            }

            if (flag) {
                float obj9 = f5 + 434.0F - 13.0F;
                if (serverData.players != null) {
                    String obj11 = formatText9(serverData.players.online());
                    float f16 = UiDrawing.measure10(graphics, UiDrawing.face16, obj11, obj9, f14 + 22.5F, 11.5F, UiDrawing.white(0.9F));
                    UiDrawing.icon(graphics, "users", obj9 - f16 - 15.0F, f14 + 17.0F, 11.0F, UiDrawing.white(0.5F));
                }

                String obj12 = serverData.ping + "ms";
                float f17 = UiDrawing.measure10(graphics, UiDrawing.face16, obj12, obj9, f14 + 40.0F, 11.0F, UiDrawing.computeIndex40((int)serverData.ping));
                UiDrawing.render41(graphics, obj9 - f17 - 5.0F - 16.0F, f14 + 45.0F, 2.5F, new float[]{4.0F, 6.0F, 8.0F, 10.0F}, (int)serverData.ping);
            }

            float obj10 = f3 + 168.0F;
            UiDrawing.text(graphics, UiDrawing.face15, "Название сервера", f5, obj10 + 7.5F, 11.5F, UiDrawing.white(0.55F));
            this.wfield(graphics, this.menuTextField13, "tag", f5, obj10 + 21.0F, 434.0F, 40.0F, f, l);
            UiDrawing.measure10(graphics, UiDrawing.face15, this.menuTextField13.label146.length() + " / 32", f5 + 434.0F - 13.0F, obj10 + 21.0F + 20.0F, 11.0F, UiDrawing.white(0.3F));
            obj10 = f3 + 243.0F;
            UiDrawing.text(graphics, UiDrawing.face15, "Адрес сервера", f5, obj10 + 7.5F, 11.5F, UiDrawing.white(0.55F));
            this.wfield(graphics, this.menuTextField14, "globe", f5, obj10 + 21.0F, 434.0F, 40.0F, f, l);
            if (!this.menuTextField14.label146.contains(":")) {
                UiDrawing.measure10(graphics, UiDrawing.face14, ":25565", f5 + 434.0F - 13.0F, obj10 + 21.0F + 20.0F, 12.0F, UiDrawing.white(0.25F));
            }

            obj10 = f3 + 318.0F;
            UiDrawing.icon(graphics, "pack", f5, obj10 + 1.5F, 12.0F, UiDrawing.white(0.5F));
            UiDrawing.text(graphics, UiDrawing.face15, "Наборы ресурсов сервера", f5 + 18.0F, obj10 + 7.5F, 11.5F, UiDrawing.white(0.55F));
            float f15 = obj10 + 21.0F;
            guiShapeRenderer16.render191(graphics, f5, f15, 434.0F, 36.0F, 9.0F, UiDrawing.white(0.04F));
            String[] strings = new String[]{"Запрашивать", "Включены", "Выключены"};
            ServerPackStatus[] serverPackStatusArr = new ServerPackStatus[]{ServerPackStatus.PROMPT, ServerPackStatus.ENABLED, ServerPackStatus.DISABLED};
            float f10 = 141.33333F;

            for (int i2 = 0; i2 < 3; i2++) {
                float obj7 = f5 + 3.0F + i2 * (f10 + 2.0F);
                float f11 = this.animate("info.pack." + i2, this.serverPackStatus1 == serverPackStatusArr[i2] ? 1.0F : 0.0F, f, 14.0F);
                float f12 = this.hover("info.packh." + i2, obj7, f15 + 3.0F, f10, 30.0F, f);
                if (f11 > 0.01F) {
                    guiShapeRenderer16.render191(graphics, obj7, f15 + 3.0F, f10, 30.0F, 7.0F, MenuTheme.computeIndex11(obj3, 0.16F * f11));
                    guiShapeRenderer16.outline(graphics, obj7, f15 + 3.0F, f10, 30.0F, 7.0F, MenuTheme.computeIndex11(obj3, 0.45F * f11), 1.25F);
                } else if (f12 > 0.01F) {
                    guiShapeRenderer16.render191(graphics, obj7, f15 + 3.0F, f10, 30.0F, 7.0F, UiDrawing.white(0.04F * f12));
                }

                UiDrawing.measure8(
                    graphics,
                    f11 > 0.5F ? UiDrawing.face16 : UiDrawing.face15,
                    strings[i2],
                    obj7 + f10 / 2.0F,
                    f15 + 18.0F,
                    12.0F,
                    UiDrawing.mix(UiDrawing.white(0.55F + 0.2F * f12), obj3, f11)
                );
                ServerPackStatus serverPackStatus = serverPackStatusArr[i2];
                if (this.enabled108) {
                    this.clickable(obj7, f15 + 3.0F, f10, 30.0F, makeRunnable47(this, serverPackStatus), null);
                }
            }

            float obj13 = f3 + 389.0F + 4.0F;
            float f18 = this.hover("info.cancel", f5, obj13, 214.0F, 40.0F, f);
            UiDrawing.measure6(graphics, f5, obj13, 40.0F, null, "Отмена", 0, 214.0F, f18, 13.0F);
            if (this.enabled108) {
                this.clickable(f5, obj13, 214.0F, 40.0F, makeRunnable48(this), null);
            }

            boolean obj14 = !this.menuTextField14.label146.isBlank();
            float f19 = obj14 ? this.hover("info.done", f5 + 222.0F, obj13, 212.0F, 40.0F, f) : 0.0F;
            float f20 = this.animate("info.ready", obj14 ? 1.0F : 0.0F, f, 10.0F);
            float f13 = guiShapeRenderer16.opacity();
            guiShapeRenderer16.draw41(f13 * (0.45F + 0.55F * f20));
            if (ThemeManager.INSTANCE.glow()) {
                guiShapeRenderer16.render186(graphics, f5 + 216.0F, obj13 - 6.0F, 224.0F, 52.0F, 10.0F, MenuTheme.computeIndex11(obj3, (0.35F + 0.15F * f19) * f20), 3);
            }

            UiDrawing.measure6(graphics, f5 + 222.0F, obj13, 40.0F, "check", "Готово", 1, 212.0F, f19, 13.0F);
            guiShapeRenderer16.draw41(f13);
            if (this.enabled108 && obj14) {
                this.clickable(f5 + 222.0F, obj13, 212.0F, 40.0F, makeRunnable49(this), null);
            }

            graphics.pose().popMatrix();
            guiShapeRenderer16.draw41(f2);
        }
    }

    private void reset14() {
        this.enabled109 = true;
        this.menuTextField15.clear();
        String str = this.minecraft.keyboardHandler.getClipboard().strip();
        if (str.matches("[A-Za-z0-9.-]+(:\\d{1,5})?") && str.contains(".") && str.length() < 80) {
            this.menuTextField15.setQuiet(str);
            this.stamp105 = 0L;
        }

        this.serverData9 = null;
        this.label267 = "";
        this.focus(this.menuTextField15);
    }

    private void process88() {
        this.enabled109 = false;
        this.focus(null);
        this.menuTextField15.hide();
    }

    private void apply9() {
        String obj = this.menuTextField15.label146.strip();
        if (!obj.isEmpty()) {
            ServerData obj2 = this.serverList1.get(obj);
            if (this.enabled110) {
                if (obj2 == null) {
                    obj2 = new ServerData(obj, obj, Type.OTHER);
                    this.serverList1.add(obj2, false);
                    this.serverList1.save();
                }

                this.state138 = obj2;
                this.count297 = 0;
                this.enabled109 = false;
                this.focus(null);
            } else {
                ServerData obj3 = obj2 != null ? obj2 : new ServerData(obj, obj, Type.OTHER);
                this.enabled109 = false;
                this.focus(null);
                this.join(obj3);
            }
        }
    }

    private void process93() {
        String obj = this.menuTextField15.label146.strip();
        if (!obj.equals(this.label267)) {
            if (this.stamp105 == 0L || !obj.equals(this.label269)) {
                this.label269 = obj;
                this.stamp105 = System.currentTimeMillis();
            }

            if (System.currentTimeMillis() - this.stamp105 < 600L || obj.isEmpty() || !ServerAddress.isValidAddress(obj)) {
                if (obj.isEmpty()) {
                    this.serverData9 = null;
                    this.label267 = "";
                }

                return;
            }

            this.label267 = obj;
            this.serverData9 = new ServerData(obj, obj, Type.OTHER);
            this.ping(this.serverData9);
        }
    }

    private void render94(GuiGraphicsExtractor graphics, float f, long l) {
        this.ratio658 = MenuTheme.approach(this.ratio658, this.enabled109 ? 1.0F : 0.0F, f, 12.0F);
        if (!(this.ratio658 < 0.01F)) {
            if (this.enabled109) {
                this.process93();
            }

            float obj = MenuTheme.smooth(this.ratio658);
            float f2 = guiShapeRenderer16.opacity();
            guiShapeRenderer16.draw41(f2 * obj);
            guiShapeRenderer16.render191(graphics, -400.0F, -400.0F, 2720.0F, 1880.0F, 0.0F, MenuTheme.computeIndex11(UiDrawing.computeIndex50(), 0.55F));
            guiShapeRenderer16.draw41(f2);
            if (this.enabled109) {
                this.clickable(-400.0F, -400.0F, 2720.0F, 1880.0F, makeRunnable50(this), null);
            }

            boolean obj2 = this.serverData9 != null;
            if (obj2) {
                this.serverData10 = this.serverData9;
            }

            float obj3 = MenuTheme.smooth(this.animate("direct.preview", obj2 ? 1.0F : 0.0F, f, 9.0F));
            float f3 = 163.0F + 82.0F * obj3 + 28.0F + 18.0F + 40.0F + 22.0F;
            float f4 = 710.0F;
            float f5 = 540.0F - f3 * 0.5F;
            float f6 = 0.92F + 0.08F * obj;
            graphics.pose().pushMatrix();
            graphics.pose().translate(960.0F, 540.0F + (1.0F - obj) * 16.0F);
            graphics.pose().scale(f6, f6);
            graphics.pose().translate(-960.0F, -540.0F);
            guiShapeRenderer16.draw41(f2 * obj);
            this.dialogGlass(graphics, f4, f5, 500.0F, f3, 16.0F, MenuTheme.computeIndex11(UiDrawing.computeIndex50(), 0.55F));
            guiShapeRenderer16.outline(graphics, f4, f5, 500.0F, f3, 16.0F, UiDrawing.line(), 1.0F);
            if (this.enabled109) {
                this.clickable(f4, f5, 500.0F, f3, ((Runnable)(() -> { MultiplayerScreen.writeValue308(); })), null);
            }

            int obj4 = ru.veylance.client.gui.VeylanceMenuStyle.ACCENT;
            float f7 = f4 + 22.0F;
            float f8 = f4 + 500.0F - 22.0F;
            guiShapeRenderer16.render191(graphics, f7, f5 + 20.0F, 42.0F, 42.0F, 10.0F, MenuTheme.computeIndex11(obj4, 0.14F));
            UiDrawing.icon(graphics, "link", f7 + 12.0F, f5 + 32.0F, 18.0F, obj4);
            UiDrawing.text(graphics, UiDrawing.face16, "По адресу", f7 + 54.0F, f5 + 31.0F, 17.0F, UiDrawing.white(0.97F));
            UiDrawing.text(graphics, UiDrawing.face15, "Подключиться сразу или добавить сервер в список", f7 + 54.0F, f5 + 51.0F, 11.0F, UiDrawing.white(0.45F));
            float f9 = this.hover("direct.close", f8 - 30.0F, f5 + 26.0F, 30.0F, 30.0F, f);
            guiShapeRenderer16.render191(graphics, f8 - 30.0F, f5 + 26.0F, 30.0F, 30.0F, 8.0F, UiDrawing.white(0.05F + 0.06F * f9));
            UiDrawing.icon(graphics, "x", f8 - 21.5F, f5 + 34.5F, 13.0F, UiDrawing.mix(UiDrawing.white(0.6F), -1, f9));
            if (this.enabled109) {
                this.clickable(f8 - 30.0F, f5 + 26.0F, 30.0F, 30.0F, makeRunnable51(this), null);
            }

            float obj5 = f5 + 20.0F + 42.0F + 18.0F;
            UiDrawing.text(graphics, UiDrawing.face15, "Адрес сервера", f7, obj5 + 7.0F, 11.0F, UiDrawing.white(0.55F));
            float f17 = obj5 + 21.0F;
            float f10 = 456.0F;
            this.wfield(graphics, this.menuTextField15, "globe", f7, f17, f10, 44.0F, f, l);
            String str = this.menuTextField15.label146.strip();
            if (!str.isEmpty() && !str.contains(":")) {
                float obj6 = UiDrawing.width(UiDrawing.face15, str, 12.0F) + 33.0F + 4.0F;
                UiDrawing.text(graphics, UiDrawing.face15, ":25565", f7 + obj6, f17 + 22.0F, 12.0F, UiDrawing.white(0.25F));
            }

            float obj12 = 24.0F + UiDrawing.width(UiDrawing.face15, "Вставить", 11.0F) + 8.0F;
            float f11 = f7 + f10 - 8.0F - obj12;
            float f12 = this.hover("direct.paste", f11, f17 + 8.0F, obj12, 28.0F, f);
            guiShapeRenderer16.render191(graphics, f11, f17 + 8.0F, obj12, 28.0F, 6.0F, UiDrawing.white(0.06F + 0.05F * f12));
            UiDrawing.icon(graphics, "copy", f11 + 8.0F, f17 + 16.5F, 11.0F, UiDrawing.white(0.7F));
            UiDrawing.text(graphics, UiDrawing.face15, "Вставить", f11 + 24.0F, f17 + 22.0F, 11.0F, UiDrawing.white(0.7F + 0.25F * f12));
            if (this.enabled109) {
                this.clickable(f11, f17 + 8.0F, obj12, 28.0F, makeRunnable52(this), null);
            }

            float obj11 = f17 + 62.0F;
            if (obj3 > 0.01F && this.serverData10 != null) {
                ServerData obj7 = this.serverData10;
                float f13 = guiShapeRenderer16.opacity();
                guiShapeRenderer16.draw41(f13 * obj3);
                guiShapeRenderer16.render184(graphics, f7 - 2.0F, obj11 - 2.0F, f10 + 4.0F, 68.0F * obj3);
                ScreenRectangle screenRectangle = guiShapeRenderer16.resolveScreenRectangle2();
                boolean flag = obj7.state() == State.SUCCESSFUL || obj7.state() == State.INCOMPATIBLE;
                boolean flag2 = obj7.state() == State.UNREACHABLE;
                int i = flag ? UiDrawing.computeIndex29() : (flag2 ? UiDrawing.computeIndex25() : UiDrawing.white(0.5F));
                guiShapeRenderer16.render191(graphics, f7, obj11, f10, 64.0F, 11.0F, MenuTheme.computeIndex11(i, 0.05F));
                guiShapeRenderer16.outline(graphics, f7, obj11, f10, 64.0F, 11.0F, MenuTheme.computeIndex11(i, !flag && !flag2 ? 0.12F : 0.3F), 1.0F);
                MultiplayerScreen.Icon icon2 = (Icon)(this.table45.computeIfAbsent(obj7, ((Function)((_p0) -> MultiplayerScreen.readValue451((ServerData)_p0)))));
                this.reset16(obj7, icon2);
                if (icon2.enabled106 && icon2.faviconTexture2 != null && !icon2.faviconTexture2.isClosed()) {
                    guiShapeRenderer16.render190(graphics, icon2.faviconTexture2.textureLocation(), f7 + 10.0F, obj11 + 11.0F, 42.0F, 42.0F, 9.0F, 0.0F, 1.0F, 0.0F, 1.0F, -1, false);
                } else {
                    render100(graphics, obj7.ip, f7 + 10.0F, obj11 + 11.0F);
                }

                float obj8 = f7 + 10.0F + 42.0F + 12.0F;
                float f14 = UiDrawing.text(
                    graphics, UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, obj7.ip, 13.0F, 200.0F), obj8, obj11 + 24.0F, 13.0F, UiDrawing.white(0.95F)
                );
                String str2 = flag ? "Найден" : (flag2 ? "Не отвечает" : "Проверка…");
                float f15 = UiDrawing.width(UiDrawing.face16, str2, 9.5F) + 12.0F + (flag ? 12 : 0);
                guiShapeRenderer16.render191(graphics, obj8 + f14 + 7.0F, obj11 + 16.0F, f15, 16.0F, 4.0F, MenuTheme.computeIndex11(i, 0.15F));
                if (flag) {
                    UiDrawing.icon(graphics, "check", obj8 + f14 + 13.0F, obj11 + 20.0F, 8.0F, i);
                }

                UiDrawing.text(
                    graphics,
                    UiDrawing.face16,
                    str2,
                    obj8 + f14 + 13.0F + (flag ? 12 : 0),
                    obj11 + 24.0F,
                    9.5F,
                    flag ? UiDrawing.computeIndex29() : (flag2 ? UiDrawing.computeIndex25() : UiDrawing.white(0.6F))
                );
                List list = resolveList10(obj7);
                if (!list.isEmpty()) {
                    component(graphics, (Component)list.get(0), obj8, obj11 + 44.0F, 10.5F, UiDrawing.white(0.6F), f10 - 10.0F - 42.0F - 12.0F - 90.0F);
                }

                if (flag) {
                    float obj9 = f7 + f10 - 12.0F;
                    if (obj7.players != null) {
                        String obj10 = formatText9(obj7.players.online());
                        float f16 = UiDrawing.measure10(graphics, UiDrawing.face16, obj10, obj9, obj11 + 24.0F, 11.5F, UiDrawing.white(0.9F));
                        UiDrawing.icon(graphics, "users", obj9 - f16 - 16.0F, obj11 + 18.5F, 11.0F, UiDrawing.white(0.5F));
                    }

                    String obj16 = obj7.ping + "ms";
                    float f27 = UiDrawing.measure10(graphics, UiDrawing.face16, obj16, obj9, obj11 + 42.0F, 11.0F, UiDrawing.computeIndex40((int)obj7.ping));
                    UiDrawing.render41(graphics, obj9 - f27 - 5.0F - 16.0F, obj11 + 47.0F, 2.5F, new float[]{4.0F, 6.0F, 8.0F, 10.0F}, (int)obj7.ping);
                }

                guiShapeRenderer16.draw37();
                guiShapeRenderer16.draw41(f13);
                obj11 += 82.0F * obj3;
            }

            float obj13 = this.animate("direct.add", this.enabled110 ? 1.0F : 0.0F, f, 14.0F);
            float f18 = this.hover("direct.addHover", f7, obj11, 240.0F, 28.0F, f);
            UiDrawing.toggle(graphics, f7, obj11 + 6.5F, 28.0F, 15.0F, obj13, f18);
            UiDrawing.text(graphics, UiDrawing.face15, "Добавить в список серверов", f7 + 38.0F, obj11 + 14.0F, 11.5F, UiDrawing.white(0.65F + 0.2F * f18));
            if (this.enabled109) {
                this.clickable(f7, obj11, 240.0F, 28.0F, makeRunnable53(this), null);
            }

            if (ClientSupport17.loaded()) {
                String obj14 = ClientSupport17.targetName();
                float f20 = 25.0F + UiDrawing.width(UiDrawing.face16, obj14, 11.0F) + 6.0F + 10.0F + 8.0F;
                float f21 = f8 - f20;
                float f23 = this.hover("direct.version", f21, obj11 + 1.0F, f20, 26.0F, f);
                guiShapeRenderer16.render191(graphics, f21, obj11 + 1.0F, f20, 26.0F, 6.0F, UiDrawing.white(0.05F + 0.05F * f23));
                UiDrawing.icon(graphics, "layout", f21 + 8.0F, obj11 + 8.5F, 11.0F, obj4);
                UiDrawing.text(graphics, UiDrawing.face16, obj14, f21 + 25.0F, obj11 + 14.0F, 11.0F, UiDrawing.white(0.85F));
                UiDrawing.icon(graphics, "chevd", f21 + f20 - 18.0F, obj11 + 9.0F + f23, 10.0F, UiDrawing.white(0.5F));
                if (this.enabled109) {
                    this.clickable(f21, obj11 + 1.0F, f20, 26.0F, makeRunnable54(this), null);
                }
            }

            obj5 = obj11 + 46.0F;
            float f19 = this.hover("direct.cancel", f7, obj5, 130.0F, 40.0F, f);
            UiDrawing.measure6(graphics, f7, obj5, 40.0F, null, "Отмена", 0, 130.0F, f19, 12.5F);
            if (this.enabled109) {
                this.clickable(f7, obj5, 130.0F, 40.0F, makeRunnable55(this), null);
            }

            float obj15 = f10 - 138.0F;
            float f22 = f7 + 138.0F;
            boolean flag3 = !str.isEmpty();
            float f24 = flag3 ? this.hover("direct.go", f22, obj5, obj15, 40.0F, f) : 0.0F;
            float f25 = this.animate("direct.ready", flag3 ? 1.0F : 0.0F, f, 10.0F);
            float f26 = guiShapeRenderer16.opacity();
            guiShapeRenderer16.draw41(f26 * (0.45F + 0.55F * f25));
            if (ThemeManager.INSTANCE.glow()) {
                guiShapeRenderer16.render186(graphics, f22 - 6.0F, obj5 - 6.0F, obj15 + 12.0F, 52.0F, 10.0F, MenuTheme.computeIndex11(obj4, (0.35F + 0.15F * f24) * f25), 3);
            }

            UiDrawing.measure6(graphics, f22, obj5, 40.0F, this.enabled110 ? "plus" : "play", this.enabled110 ? "Добавить" : "Подключиться", 1, obj15, f24, 12.5F);
            guiShapeRenderer16.draw41(f26);
            if (this.enabled109 && flag3) {
                this.clickable(f22, obj5, obj15, 40.0F, makeRunnable56(this), null);
            }

            UiDrawing.render38(graphics, 938.0F, f5 + f3 - 3.0F, 44.0F, 2.0F, 1.0F);
            guiShapeRenderer16.draw41(f2);
            graphics.pose().popMatrix();
        }
    }

    private static void render100(GuiGraphicsExtractor graphics, String str, float f, float f2) {
        guiShapeRenderer16.render191(graphics, f, f2, 42.0F, 42.0F, 9.0F, tint(str));
        guiShapeRenderer16.render186(graphics, f, f2, 42.0F, 42.0F, 9.0F, 1090519039, 1);
        String str2 = str.replaceFirst("^(mc|play|www)\\.", "");
        String str3 = str2.isEmpty() ? "?" : str2.substring(0, Math.min(2, str2.length())).toUpperCase(Locale.ROOT);
        UiDrawing.measure8(graphics, UiDrawing.face17, str3, f + 21.0F, f2 + 21.0F, 14.0F, -1);
    }

    @Override
    protected boolean clickedElsewhere(float f, float f2, boolean flag, boolean flag2) {
        if (this.check38()) {
            return true;
        }

        if (!MenuTheme.inside(f, f2, 116.0F, 350.0F, 1048.0F, 562.0F)) {
            return false;
        }

        for (MultiplayerScreen.Row row : (Iterable<MultiplayerScreen.Row>)(Object)(this.resolveList11())) {
            MultiplayerScreen.Card obj = (MultiplayerScreen.Card)this.table46.get(row.key());
            if (obj != null && !Float.isNaN(obj.ratio639) && MenuTheme.inside(f, f2, 120.0F, obj.ratio639, 1040.0F, 76.0F)) {
                this.state138 = row.key();
                if (flag) {
                    this.playClick();
                }

                if (flag && flag2) {
                    this.join(this.resolveServerData(row));
                } else if (!flag && row.server() != null) {
                    this.edit(row.server());
                }

                return true;
            }
        }

        return false;
    }

    @Override
    protected boolean scrolled(float f, float f2, double d) {
        if (this.check38()) {
            return true;
        }

        if (!MenuTheme.inside(f, f2, 116.0F, 350.0F, 1048.0F, 562.0F)) {
            return false;
        }

        this.scroll4.ratio143 -= (float)d * 86.0F;
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent keyEvent) {
        if (this.enabled109 && keyEvent.key() == 41) {
            this.process88();
            return true;
        } else if (this.enabled109 && keyEvent.key() == 40) {
            this.apply9();
            return true;
        } else if (this.serverData5 != null && keyEvent.key() == 41) {
            this.serverData5 = null;
            return true;
        } else if (this.serverData5 != null && keyEvent.key() == 40) {
            this.reset13();
            return true;
        } else if (this.enabled108 && keyEvent.key() == 41) {
            this.process89();
            return true;
        } else if (this.enabled108 && keyEvent.key() == 40) {
            this.process91();
            return true;
        } else if (this.enabled108 && keyEvent.key() == 43) {
            this.focus(this.focusedField() == this.menuTextField13 ? this.menuTextField14 : this.menuTextField13);
            return true;
        } else {
            return super.keyPressed(keyEvent);
        }
    }

    @Override
    protected boolean keyWithoutFocus(KeyEvent keyEvent) {
        if (this.check38()) {
            return false;
        }

        int obj = keyEvent.key();
        if (obj == 62) {
            this.refresh();
            return true;
        }

        List obj2 = this.resolveList11();
        if (obj2.isEmpty()) {
            return false;
        }

        int obj3 = -1;

        for (int i = 0; i < obj2.size(); i++) {
            if (((MultiplayerScreen.Row)obj2.get(i)).key() == this.state138) {
                obj3 = i;
            }
        }

        if (obj == 81 || obj == 82) {
            int obj5 = Math.max(0, Math.min(obj2.size() - 1, obj3 < 0 ? 0 : obj3 + (obj == 81 ? 1 : -1)));
            MultiplayerScreen.Row row = obj3 < 0 ? null : (MultiplayerScreen.Row)obj2.get(obj3);
            MultiplayerScreen.Row row2 = (MultiplayerScreen.Row)obj2.get(obj5);
            if (keyEvent.hasShiftDown()
                && row != null
                && row.server() != null
                && row2.server() != null
                && obj5 != obj3
                && this.menuTextField12.label146.isBlank()
                && this.count297 == 0
                && favorite(row.server()) == favorite(row2.server())) {
                this.serverList1.swap(this.computeIndex66(row.server()), this.computeIndex66(row2.server()));
                this.serverList1.save();
            } else {
                this.state138 = row2.key();
            }

            IdentityHashMap identityHashMap = new IdentityHashMap();
            this.layout(obj2, identityHashMap, new HashMap());
            float orDefault = (Float)(identityHashMap.getOrDefault(row2.key(), obj5 * 86.0F));
            if (orDefault < this.scroll4.ratio143) {
                this.scroll4.ratio143 = orDefault;
            }

            if (orDefault + 76.0F > this.scroll4.ratio143 + 562.0F) {
                this.scroll4.ratio143 = orDefault + 76.0F - 562.0F;
            }

            return true;
        } else if (obj3 < 0) {
            return false;
        } else {
            MultiplayerScreen.Row obj4 = (MultiplayerScreen.Row)obj2.get(obj3);
            if (obj == 40) {
                this.join(this.resolveServerData(obj4));
                return true;
            } else if (obj == 76 && obj4.server() != null) {
                this.delete(obj4.server());
                return true;
            } else {
                return false;
            }
        }
    }

    @Override
    protected boolean submit() {
        if (this.enabled109) {
            this.apply9();
            return true;
        } else if (this.menuTextField11.focused()) {
            this.process90();
            return true;
        } else {
            List obj = this.resolveList11();
            if (obj.size() == 1) {
                this.join(this.resolveServerData((MultiplayerScreen.Row)obj.getFirst()));
                return true;
            } else {
                return false;
            }
        }
    }

    private void lmb_drawDirect_4() {
        this.minecraft.gui.setScreen(new ProtocolVersionScreen(this));
    }

    private void lmb_drawDirect_3() {
        this.enabled110 = !this.enabled110;
    }

    private static MultiplayerScreen.Icon lmb_drawDirect_2(ServerData serverData) {
        return new MultiplayerScreen.Icon();
    }

    private void lmb_drawDirect_1() {
        this.menuTextField15.set(this.minecraft.keyboardHandler.getClipboard().strip().replace("\n", ""));
        this.focus(this.menuTextField15);
    }

    private static void lmb_drawDirect_0() {
    }

    private static void lmb_new_3() {
    }

    private void lmb_drawInfo_2(ServerPackStatus serverPackStatus) {
        this.serverPackStatus1 = serverPackStatus;
    }

    private static MultiplayerScreen.Icon lmb_drawInfo_1(ServerData serverData) {
        return new MultiplayerScreen.Icon();
    }

    private static void lmb_drawInfo_0() {
    }

    private static void lmb_new_2() {
    }

    private static void lmb_new_1() {
    }

    private void lmb_drawDelete_2() {
        this.serverData5 = null;
    }

    private static void lmb_drawDelete_1() {
    }

    private void lmb_drawDelete_0() {
        this.serverData5 = null;
    }

    private static void lmb_refresh_0(MultiplayerScreen.Icon icon) {
        if (icon.faviconTexture2 != null) {
            icon.faviconTexture2.close();
        }
    }

    private void lmb_ping_0(ServerData serverData) {
        try {
            this.serverStatusPinger2
                .pingServer(
                    serverData,
                    makeServerData(this),
                    makeRunnable57(serverData),
                    EventLoopGroupHolder.remote(this.minecraft.options.useNativeTransport())
                );
        } catch (Throwable failure) {
            if (failure instanceof UnknownHostException unknownHostException) {
                serverData.setState(State.UNREACHABLE);
                serverData.motd = Component.translatable("multiplayer.status.cannot_resolve").withColor(16747136);
            } else {
                if (!(failure instanceof Exception ex)) {
                    throw Exceptions.rethrow(failure);
                }

                serverData.setState(State.UNREACHABLE);
                serverData.motd = Component.translatable("multiplayer.status.cannot_connect").withColor(16747136);
            }
        }

    }

    private static void lmb_ping_3(ServerData serverData) {
        serverData.setState(serverData.protocol == SharedConstants.getCurrentVersion().protocolVersion() ? State.SUCCESSFUL : State.INCOMPATIBLE);
    }

    private void lmb_ping_1() {
        this.minecraft.execute(makeRunnable58(this));
    }

    private void lmb_ping_2() {
        this.serverList1.save();
    }

    private static Optional lmb_trimLeading_0(boolean[] flags, MutableComponent component, Style style, String str) {
        String obj = flags[0] ? str : str.stripLeading();
        if (!obj.isEmpty()) {
            flags[0] = true;
            component.append(Component.literal(obj).withStyle(style));
        }

        return Optional.empty();
    }

    private static boolean lmb_motd_1(Component component) {
        return component.getString().isBlank();
    }

    private static boolean lmb_motd_0(List list, MotdTextAccumulator motdTextAccumulator, int i, Style style, int i2) {
        if (i2 == 10) {
            list.add(motdTextAccumulator.component);
            motdTextAccumulator.component = Component.empty();
        } else {
            motdTextAccumulator.component.append(Component.literal(new String(Character.toChars(i2))).withStyle(style));
        }

        return true;
    }

    private void lmb_drawDetails_3(MultiplayerScreen.Row row) {
        this.delete(row.server());
    }

    private void lmb_drawDetails_2(MultiplayerScreen.Row row) {
        this.edit(row.server());
    }

    private void lmb_drawDetails_1(MultiplayerScreen.Row row) {
        this.join(this.resolveServerData(row));
    }

    private void lmb_drawDetails_0(String str) {
        this.minecraft.keyboardHandler.setClipboard(str);
    }

    private void lmb_drawRow_2(MultiplayerScreen.Row row) {
        this.join(this.resolveServerData(row));
    }

    private void lmb_drawRow_1(ServerData serverData) {
        this.save3(serverData);
    }

    private static MultiplayerScreen.Icon lmb_drawRow_0(ServerData serverData) {
        return new MultiplayerScreen.Icon();
    }

    private static boolean lmb_drawList_3(MultiplayerScreen.Card card) {
        return !card.enabled105 && card.ratio640 < 0.01F;
    }

    private static void lmb_drawList_2(Map map, MultiplayerScreen.Row row) {
        map.put(row.key(), row);
    }

    private static MultiplayerScreen.Card lmb_drawList_1(Object obj) {
        return new MultiplayerScreen.Card();
    }

    private static void lmb_drawList_0(MultiplayerScreen.Card card) {
        card.enabled105 = false;
    }

    private void lmb_drawPanel_2(int i) {
        this.count297 = i;
        this.scroll4.reset();
    }

    private void lmb_drawPanel_1() {
        this.minecraft.gui.setScreen(new ProtocolVersionScreen(this));
    }

    private void lmb_drawPanel_0() {
        this.minecraft.gui.setScreen(new ProxyScreen(this));
    }

    private static void lmb_removed_0(MultiplayerScreen.Icon icon) {
        if (icon.faviconTexture2 != null) {
            icon.faviconTexture2.close();
        }
    }

    private static void lmb_new_0() {
    }

    public static Runnable makeRunnable29(BaseMenuScreen.Scroll scroll) {
        return () -> { scroll.reset(); };
    }

    public static Runnable makeRunnable30(MultiplayerScreen multiplayerScreen) {
        return () -> { MultiplayerScreen.writeValue283(multiplayerScreen); };
    }

    public static Runnable makeF(MultiplayerScreen multiplayerScreen) {
        return () -> { MultiplayerScreen.writeValue284(multiplayerScreen); };
    }

    public static Runnable makeRunnable31(MultiplayerScreen multiplayerScreen) {
        return () -> { MultiplayerScreen.writeValue285(multiplayerScreen); };
    }

    public static Runnable makeRunnable32(MultiplayerScreen multiplayerScreen) {
        return () -> { MultiplayerScreen.writeValue286(multiplayerScreen); };
    }

    public static IntConsumer makeF2(MultiplayerScreen multiplayerScreen) {
        return (_p0) -> { MultiplayerScreen.writeValue287(multiplayerScreen, _p0); };
    }

    public static Consumer<MultiplayerScreen.Row> makeConsumer2(Map map) {
        return (_p0) -> { MultiplayerScreen.writeValue289(map, (MultiplayerScreen.Row)_p0); };
    }

    public static Runnable makeRunnable33(MultiplayerScreen multiplayerScreen, ServerData serverData) {
        return () -> { MultiplayerScreen.writeValue290(multiplayerScreen, serverData); };
    }

    public static Runnable makeRunnable34(MultiplayerScreen multiplayerScreen, MultiplayerScreen.Row row) {
        return () -> { MultiplayerScreen.writeValue291(multiplayerScreen, row); };
    }

    public static Runnable makeRunnable35(ScreenButtonHarvester.Entry entry) {
        return () -> { entry.press(); };
    }

    public static Runnable makeRunnable36(MultiplayerScreen multiplayerScreen, String str) {
        return () -> { MultiplayerScreen.writeValue292(multiplayerScreen, str); };
    }

    public static Runnable makeRunnable37(MultiplayerScreen multiplayerScreen, MultiplayerScreen.Row row) {
        return () -> { MultiplayerScreen.writeValue293(multiplayerScreen, row); };
    }

    public static Runnable makeRunnable38(MultiplayerScreen multiplayerScreen, MultiplayerScreen.Row row) {
        return () -> { MultiplayerScreen.writeValue294(multiplayerScreen, row); };
    }

    public static Runnable makeRunnable39(MultiplayerScreen multiplayerScreen) {
        return () -> { MultiplayerScreen.writeValue286(multiplayerScreen); };
    }

    public static Runnable makeF3(MultiplayerScreen multiplayerScreen, MultiplayerScreen.Row row) {
        return () -> { MultiplayerScreen.writeValue295(multiplayerScreen, row); };
    }

    public static Runnable makeRunnable40(MultiplayerScreen multiplayerScreen) {
        return () -> { MultiplayerScreen.writeValue296(multiplayerScreen); };
    }

    public static FormattedCharSink makeFormattedCharSink(List list, MotdTextAccumulator motdTextAccumulator) {
        return (_p0, _p1, _p2) -> MultiplayerScreen.readValue443(list, motdTextAccumulator, _p0, _p1, _p2);
    }

    public static StyledContentConsumer makeStyledContentConsumer(boolean[] flags, MutableComponent component) {
        return (_p0, _p1) -> MultiplayerScreen.readValue446(flags, component, _p0, _p1);
    }

    public static Runnable makeRunnable41(MultiplayerScreen multiplayerScreen, ServerData serverData) {
        return () -> { MultiplayerScreen.writeValue297(multiplayerScreen, serverData); };
    }

    public static Runnable makeRunnable42(MultiplayerScreen multiplayerScreen) {
        return () -> { MultiplayerScreen.writeValue299(multiplayerScreen); };
    }

    public static Runnable makeRunnable43(MultiplayerScreen multiplayerScreen) {
        return () -> { MultiplayerScreen.writeValue301(multiplayerScreen); };
    }

    public static Runnable makeRunnable44(MultiplayerScreen multiplayerScreen) {
        return () -> { MultiplayerScreen.writeValue302(multiplayerScreen); };
    }

    public static Runnable makeRunnable45(MultiplayerScreen multiplayerScreen) {
        return () -> { MultiplayerScreen.writeValue303(multiplayerScreen); };
    }

    public static Runnable makeRunnable46(MultiplayerScreen multiplayerScreen) {
        return () -> { MultiplayerScreen.writeValue303(multiplayerScreen); };
    }

    public static Runnable makeRunnable47(MultiplayerScreen multiplayerScreen, ServerPackStatus serverPackStatus) {
        return () -> { MultiplayerScreen.writeValue305(multiplayerScreen, serverPackStatus); };
    }

    public static Runnable makeRunnable48(MultiplayerScreen multiplayerScreen) {
        return () -> { MultiplayerScreen.writeValue303(multiplayerScreen); };
    }

    public static Runnable makeRunnable49(MultiplayerScreen multiplayerScreen) {
        return () -> { MultiplayerScreen.writeValue306(multiplayerScreen); };
    }

    public static Runnable makeRunnable50(MultiplayerScreen multiplayerScreen) {
        return () -> { MultiplayerScreen.writeValue307(multiplayerScreen); };
    }

    public static Runnable makeRunnable51(MultiplayerScreen multiplayerScreen) {
        return () -> { MultiplayerScreen.writeValue307(multiplayerScreen); };
    }

    public static Runnable makeRunnable52(MultiplayerScreen multiplayerScreen) {
        return () -> { MultiplayerScreen.writeValue309(multiplayerScreen); };
    }

    public static Runnable makeRunnable53(MultiplayerScreen multiplayerScreen) {
        return () -> { MultiplayerScreen.writeValue310(multiplayerScreen); };
    }

    public static Runnable makeRunnable54(MultiplayerScreen multiplayerScreen) {
        return () -> { MultiplayerScreen.writeValue311(multiplayerScreen); };
    }

    public static Runnable makeRunnable55(MultiplayerScreen multiplayerScreen) {
        return () -> { MultiplayerScreen.writeValue307(multiplayerScreen); };
    }

    public static Runnable makeRunnable56(MultiplayerScreen multiplayerScreen) {
        return () -> { MultiplayerScreen.writeValue312(multiplayerScreen); };
    }

    public static Runnable makeServerData(MultiplayerScreen multiplayerScreen) {
        return () -> { MultiplayerScreen.writeValue313(multiplayerScreen); };
    }

    public static Runnable makeRunnable57(ServerData serverData) {
        return () -> { MultiplayerScreen.writeValue314(serverData); };
    }

    public static Runnable makeRunnable58(MultiplayerScreen multiplayerScreen) {
        return () -> { MultiplayerScreen.writeValue315(multiplayerScreen); };
    }

    public static void writeValue278() {
        lmb_new_0();
    }

    public static void writeValue279() {
        lmb_new_1();
    }

    public static void writeValue280() {
        lmb_new_2();
    }

    public static void writeValue281() {
        lmb_new_3();
    }

    public static void writeValue282(MultiplayerScreen.Icon icon) {
        lmb_removed_0(icon);
    }

    public static void writeValue283(MultiplayerScreen multiplayerScreen) {
        multiplayerScreen.add();
    }

    public static void writeValue284(MultiplayerScreen multiplayerScreen) {
        multiplayerScreen.lmb_drawPanel_0();
    }

    public static void writeValue285(MultiplayerScreen multiplayerScreen) {
        multiplayerScreen.lmb_drawPanel_1();
    }

    public static void writeValue286(MultiplayerScreen multiplayerScreen) {
        multiplayerScreen.refresh();
    }

    public static void writeValue287(MultiplayerScreen multiplayerScreen, int i) {
        multiplayerScreen.lmb_drawPanel_2(i);
    }

    public static void writeValue288(MultiplayerScreen.Card card) {
        lmb_drawList_0(card);
    }

    public static MultiplayerScreen.Card readValue439(Object obj) {
        return lmb_drawList_1(obj);
    }

    public static void writeValue289(Map map, MultiplayerScreen.Row row) {
        lmb_drawList_2(map, row);
    }

    public static boolean readValue440(MultiplayerScreen.Card card) {
        return lmb_drawList_3(card);
    }

    public static MultiplayerScreen.Icon readValue441(ServerData serverData) {
        return lmb_drawRow_0(serverData);
    }

    public static void writeValue290(MultiplayerScreen multiplayerScreen, ServerData serverData) {
        multiplayerScreen.lmb_drawRow_1(serverData);
    }

    public static void writeValue291(MultiplayerScreen multiplayerScreen, MultiplayerScreen.Row row) {
        multiplayerScreen.lmb_drawRow_2(row);
    }

    public static void writeValue292(MultiplayerScreen multiplayerScreen, String str) {
        multiplayerScreen.lmb_drawDetails_0(str);
    }

    public static void writeValue293(MultiplayerScreen multiplayerScreen, MultiplayerScreen.Row row) {
        multiplayerScreen.lmb_drawDetails_1(row);
    }

    public static void writeValue294(MultiplayerScreen multiplayerScreen, MultiplayerScreen.Row row) {
        multiplayerScreen.lmb_drawDetails_2(row);
    }

    public static void writeValue295(MultiplayerScreen multiplayerScreen, MultiplayerScreen.Row row) {
        multiplayerScreen.lmb_drawDetails_3(row);
    }

    public static void writeValue296(MultiplayerScreen multiplayerScreen) {
        multiplayerScreen.process90();
    }

    public static boolean readValue443(List list, MotdTextAccumulator motdTextAccumulator, int i, Style style, int i2) {
        return lmb_motd_0(list, motdTextAccumulator, i, style, i2);
    }

    public static Component readValue444(Component component) {
        return resolveComponent2(component);
    }

    public static boolean readValue445(Component component) {
        return lmb_motd_1(component);
    }

    public static Optional readValue446(boolean[] flags, MutableComponent component, Style style, String str) {
        return lmb_trimLeading_0(flags, component, style, str);
    }

    public static void writeValue297(MultiplayerScreen multiplayerScreen, ServerData serverData) {
        multiplayerScreen.lmb_ping_0(serverData);
    }

    public static void writeValue298(MultiplayerScreen.Icon icon) {
        lmb_refresh_0(icon);
    }

    public static void writeValue299(MultiplayerScreen multiplayerScreen) {
        multiplayerScreen.lmb_drawDelete_0();
    }

    public static void writeValue300() {
        lmb_drawDelete_1();
    }

    public static void writeValue301(MultiplayerScreen multiplayerScreen) {
        multiplayerScreen.lmb_drawDelete_2();
    }

    public static void writeValue302(MultiplayerScreen multiplayerScreen) {
        multiplayerScreen.reset13();
    }

    public static void writeValue303(MultiplayerScreen multiplayerScreen) {
        multiplayerScreen.process89();
    }

    public static void writeValue304() {
        lmb_drawInfo_0();
    }

    public static MultiplayerScreen.Icon readValue449(ServerData serverData) {
        return lmb_drawInfo_1(serverData);
    }

    public static void writeValue305(MultiplayerScreen multiplayerScreen, ServerPackStatus serverPackStatus) {
        multiplayerScreen.lmb_drawInfo_2(serverPackStatus);
    }

    public static void writeValue306(MultiplayerScreen multiplayerScreen) {
        multiplayerScreen.process91();
    }

    public static void writeValue307(MultiplayerScreen multiplayerScreen) {
        multiplayerScreen.process88();
    }

    public static void writeValue308() {
        lmb_drawDirect_0();
    }

    public static void writeValue309(MultiplayerScreen multiplayerScreen) {
        multiplayerScreen.lmb_drawDirect_1();
    }

    public static MultiplayerScreen.Icon readValue451(ServerData serverData) {
        return lmb_drawDirect_2(serverData);
    }

    public static void writeValue310(MultiplayerScreen multiplayerScreen) {
        multiplayerScreen.lmb_drawDirect_3();
    }

    public static void writeValue311(MultiplayerScreen multiplayerScreen) {
        multiplayerScreen.lmb_drawDirect_4();
    }

    public static void writeValue312(MultiplayerScreen multiplayerScreen) {
        multiplayerScreen.apply9();
    }

    public static void writeValue313(MultiplayerScreen multiplayerScreen) {
        multiplayerScreen.lmb_ping_1();
    }

    public static void writeValue314(ServerData serverData) {
        lmb_ping_3(serverData);
    }

    public static void writeValue315(MultiplayerScreen multiplayerScreen) {
        multiplayerScreen.lmb_ping_2();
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
        Logger logger = LogUtils.getLogger();
        logger5 = logger;
        ThreadFactoryBuilder threadFactoryBuilder = new ThreadFactoryBuilder().setNameFormat("Veylance Server Pinger #%d").setDaemon(true);
        Logger logger2 = logger5;
        DefaultUncaughtExceptionHandler defaultUncaughtExceptionHandler = new DefaultUncaughtExceptionHandler(logger2);
        ThreadFactory threadFactory = threadFactoryBuilder.setUncaughtExceptionHandler(defaultUncaughtExceptionHandler).build();
        ScheduledThreadPoolExecutor scheduledThreadPoolExecutor = new ScheduledThreadPoolExecutor(5, threadFactory);
        threadPoolExecutor = scheduledThreadPoolExecutor;
        String[] strings = new String[]{"Все", "Избранные", "LAN"};
        labelArray37 = strings;
        String[] strings2 = new String[0];
        Path path = ClientPaths.resolvePath("veylance-favorite-servers.txt", strings2);
        path11 = path;
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        tracked12 = linkedHashSet;
        Set set = Set.of(
            "selectServer.select",
            "selectServer.direct",
            "selectServer.add",
            "selectServer.edit",
            "selectServer.delete",
            "selectServer.refresh",
            "gui.back",
            "multiplayer.title"
        );
        tracked13 = set;
    }

    public static final class Card {
        public float ratio639 = Float.NaN;
        public float ratio640;
        public boolean enabled105;
    }

    public static final class Icon {
        public FaviconTexture faviconTexture2;
        public byte[] rawByteArray2;
        public boolean enabled106;
    }

    public record Row(ServerData server, LanServer lan) {
        public Object key() {
            return this.server != null ? this.server : this.lan;
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, MultiplayerScreen.Row.class, "server;lan", "1:server\n1:lan");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, MultiplayerScreen.Row.class, "server;lan", "1:server\n1:lan");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, MultiplayerScreen.Row.class, "server;lan", "1:server\n1:lan");
        }
    }
}
