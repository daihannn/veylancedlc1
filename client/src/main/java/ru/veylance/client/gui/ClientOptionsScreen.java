package ru.veylance.client.gui;
import ru.veylance.client.util.ClientSupport17;
import ru.veylance.client.util.PackCompatibilitySwitch;
import ru.veylance.client.util.PackIconTextures;
import ru.veylance.client.util.SodiumVideoScreenFactory;

import com.mojang.blaze3d.Blaze3D;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsPreset;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.options.ChatOptionsScreen;
import net.minecraft.client.gui.screens.options.MouseSettingsScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.SoundOptionsScreen;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.language.LanguageInfo;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.entity.player.PlayerModelPart;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class ClientOptionsScreen extends BaseMenuScreen {
    private static final float ratio659 = 260.0F;
    private static final float ratio660 = 624.0F;
    private static final float ratio661 = 932.0F;
    private static final float ratio662 = 284.0F;
    private static final float ratio663 = 872.0F;
    private static final float ratio664 = 588.0F;
    private static final float ratio665 = 14.0F;
    private static final float ratio666 = 220.0F;
    private static final float ratio667 = 76.0F;
    private static final Set tracked14;
    private static final String[] labelArray38;
    private static final String[] labelArray39;
    private int count298;
    private String label271 = "";
    private long stamp106;
    private final Map table47 = new HashMap();
    private final float[] ratioArray45;
    private int count299;
    private final BaseMenuScreen.Scroll scroll5;
    private final MenuTextField menuTextField16;
    private List entries55;
    private ClientOptionsScreen.Row row6;
    private float ratio668;
    private float ratio669;
    private List entries56;
    private boolean enabled111;
    private boolean enabled112;
    private WatchService watchService1;
    private int count300;
    private int count301;
    private boolean enabled113;
    private Map table48;
    private long stamp107;
    private final Map table49;
    private static final int count302 = 4;
    private boolean enabled114;
    private long stamp108;
    private final MenuTextField menuTextField17;
    private final BaseMenuScreen.Scroll scroll6;
    private final BaseMenuScreen.Scroll scroll7;
    private static final float ratio670 = 62.0F;
    private final Map table50;

    public ClientOptionsScreen(Screen screen) {
        super(Component.translatable("options.title"), screen);
        this.ratioArray45 = new float[labelArray38.length];
        this.count299 = -1;
        this.scroll5 = new BaseMenuScreen.Scroll();
        BaseMenuScreen.Scroll scroll = this.scroll5;
        Objects.requireNonNull(this.scroll5);
        this.menuTextField16 = new MenuTextField("Поиск настроек", 48, makeRunnable322(scroll));
        this.entries55 = List.of();
        this.enabled113 = true;
        this.table48 = Map.of();
        this.table49 = new HashMap();
        this.menuTextField17 = new MenuTextField("Поиск паков", 48, ((Runnable)(() -> { ClientOptionsScreen.writeValue36(); })));
        this.scroll6 = new BaseMenuScreen.Scroll();
        this.scroll7 = new BaseMenuScreen.Scroll();
        this.table50 = new HashMap();
        this.entries16.add(this.menuTextField16);
        this.entries16.add(this.menuTextField17);
    }

    @Override
    protected void init() {
        this.entries55 = new ArrayList();

        for (ScreenButtonHarvester.Entry entry : (Iterable<ScreenButtonHarvester.Entry>)(Object)ScreenButtonHarvester.harvest(new OptionsScreen(this.screen5, this.minecraft.options), this.width, this.height, tracked14)) {
            if (!ClientSupport17.loaded() || !entry.label().toLowerCase(Locale.ROOT).contains("via")) {
                this.entries55.add(entry);
            }
        }

        this.enabled113 = this.minecraft.isWindowActive();
        this.save6();
        if (this.entries56 == null || System.nanoTime() - this.stamp107 > 250000000L) {
            this.reset18(this.entries56 == null);
        }
    }

    @Override
    public void added() {
        super.added();
        if (this.minecraft != null) {
            this.enabled113 = this.minecraft.isWindowActive();
            this.save6();
            this.reset18(false);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.minecraft != null) {
            boolean windowActive = this.minecraft.isWindowActive();
            if (windowActive && !this.enabled113 && (this.count300 <= 0 || this.count300 > 4)) {
                this.count300 = 4;
            }

            this.enabled113 = windowActive;
            if (this.check39()) {
                this.count300 = 10;
            }

            if (this.enabled114 && ++this.count301 >= 40) {
                this.count301 = 0;
                Map map = this.resolveMap();
                if (!map.equals(this.table48)) {
                    this.process96(this.table48, map);
                    this.table48 = map;
                    this.reset18(true);
                }
            }

            if (this.count300 > 0 && --this.count300 == 0) {
                Map obj = this.resolveMap();
                this.process96(this.table48, obj);
                this.table48 = obj;
                this.reset18(true);
            }
        }
    }

    @Override
    protected boolean themed() {
        return true;
    }

    private void process97(Screen screen) {
        this.minecraft.gui.setScreen(screen);
    }

    private static ClientOptionsScreen.Row slider(String str, String str2, Supplier supplier, Consumer consumer, Supplier supplier2, Runnable task) {
        return new ClientOptionsScreen.Row(ClientOptionsScreen.Kind.SLIDER, str, str2, supplier, consumer, supplier2, null, null, null, null, null, null, task);
    }

    private static ClientOptionsScreen.Row toggle(String str, String str2, BooleanSupplier booleanSupplier, Consumer consumer, Runnable task) {
        return new ClientOptionsScreen.Row(ClientOptionsScreen.Kind.TOGGLE, str, str2, null, null, null, booleanSupplier, consumer, null, null, null, null, task);
    }

    private static ClientOptionsScreen.Row toggle(String str, String str2, OptionInstance optionInstance, boolean flag) {
        Objects.requireNonNull(optionInstance);
        BooleanSupplier booleanSupplier = makeBooleanSupplier63(optionInstance);
        Objects.requireNonNull(optionInstance);
        return toggle(str, str2, booleanSupplier, makeConsumer43(optionInstance), makeRunnable323(optionInstance, flag));
    }

    private static ClientOptionsScreen.Row resolveRow8(String str, String str2, String[] strings, IntSupplier intSupplier, IntConsumer intConsumer, Runnable task) {
        return new ClientOptionsScreen.Row(ClientOptionsScreen.Kind.SEGMENTED, str, str2, null, null, null, null, null, strings, intSupplier, intConsumer, null, task);
    }

    private static ClientOptionsScreen.Row resolveRow3(String str, String str2, Supplier supplier, Runnable task) {
        return new ClientOptionsScreen.Row(ClientOptionsScreen.Kind.ACTION, str, str2, null, null, supplier, null, null, null, null, null, task, null);
    }

    private static ClientOptionsScreen.Row check(String str, String str2, BooleanSupplier booleanSupplier, Runnable task) {
        return new ClientOptionsScreen.Row(ClientOptionsScreen.Kind.CHECK, str, str2, null, null, null, booleanSupplier, null, null, null, null, task, null);
    }

    private static ClientOptionsScreen.Row resolveRow6(String str, String str2, OptionInstance optionInstance, int i, int i2, int i3, IntFunction intFunction) {
        return slider(
            str,
            str2,
            makeStr2(optionInstance, i, i2),
            makeConsumer44(optionInstance, i, i2),
            makeSupplier34(intFunction, optionInstance),
            makeRunnable324(optionInstance, i3)
        );
    }

    private static ClientOptionsScreen.Row resolveRow7(String str, String str2, OptionInstance optionInstance, double d) {
        return slider(str, str2, makeSupplier35(optionInstance), makeConsumer45(optionInstance), makeSupplier36(optionInstance), makeRunnable325(optionInstance, d));
    }

    private static ClientOptionsScreen.Row resolveRow4(String str, String str2, OptionInstance optionInstance, Enum[] enumArr, String[] strings, Enum val) {
        return resolveRow8(str, str2, strings, makeIntSupplier(enumArr, optionInstance), makeIntConsumer15(optionInstance, enumArr), makeRunnable326(optionInstance, val));
    }

    private List resolveList12(int i) {
        return (List)(this.table49.computeIfAbsent(i, makeFunction24(this)));
    }

    private List build(int i) {
        Options options = this.minecraft.options;

        return (List)(
            switch (i) {
                case 0 -> List.of(
                    new ClientOptionsScreen.Group(
                        "ЭКРАН",
                        List.of(
                            resolveRow6("Дальность прорисовки", "Количество загружаемых чанков", options.renderDistance(), 2, 32, 12, ((IntFunction)((_p0) -> ClientOptionsScreen.readValue75(_p0)))),
                            resolveRow6("Дальность симуляции", "Где мир живёт вокруг вас", options.simulationDistance(), 5, 32, 12, ((IntFunction)((_p0) -> ClientOptionsScreen.readValue76(_p0)))),
                            resolveRow6("Поле зрения (FOV)", null, options.fov(), 30, 110, 70, ((IntFunction)((_p0) -> ClientOptionsScreen.readValue77(_p0)))),
                            slider(
                                "Максимальный FPS",
                                null,
                                makeNull2(options),
                                makeConsumer46(options),
                                makeSupplier37(options),
                                makeRunnable327(options)
                            ),
                            toggle("Вертикальная синхронизация", "Убирает разрывы, но добавляет задержку", options.enableVsync(), true),
                            toggle("Полноэкранный режим", null, options.fullscreen(), false)
                        )
                    ),
                    new ClientOptionsScreen.Group(
                        "КАЧЕСТВО",
                        List.of(
                            resolveRow4(
                                "Графика",
                                options.graphicsPreset().get() == GraphicsPreset.CUSTOM ? "Сейчас: свои настройки" : null,
                                options.graphicsPreset(),
                                new GraphicsPreset[]{GraphicsPreset.FAST, GraphicsPreset.FANCY, GraphicsPreset.FABULOUS},
                                new String[]{"Быстрая", "Детальная", "Fabulous"},
                                GraphicsPreset.FANCY
                            ),
                            resolveRow4(
                                "Облака",
                                null,
                                options.cloudStatus(),
                                new CloudStatus[]{CloudStatus.OFF, CloudStatus.FAST, CloudStatus.FANCY},
                                new String[]{"Выкл", "Быстрые", "Детальные"},
                                CloudStatus.FANCY
                            ),
                            resolveRow4(
                                "Частицы",
                                null,
                                options.particles(),
                                new ParticleStatus[]{ParticleStatus.ALL, ParticleStatus.DECREASED, ParticleStatus.MINIMAL},
                                new String[]{"Все", "Меньше", "Минимум"},
                                ParticleStatus.ALL
                            ),
                            slider(
                                "Яркость",
                                null,
                                makeNull3(options),
                                makeConsumer47(options),
                                makeSupplier38(options),
                                makeRunnable328(options)
                            ),
                            this.resolveRow5(),
                            toggle("Тени сущностей", null, options.entityShadows(), true),
                            toggle("Покачивание камеры", null, options.bobView(), true)
                        )
                    ),
                    new ClientOptionsScreen.Group(
                        "ЕЩЁ",
                        List.of(
                            resolveRow3(
                                "Все настройки графики",
                                FabricLoader.getInstance().isModLoaded("sodium") ? "Страница Sodium" : null,
                                ((Supplier)(() -> ClientOptionsScreen.readValue82())),
                                makeRunnable329(this, options)
                            ),
                            resolveRow3("Доступность", "Контраст, движение, вспышки", ((Supplier)(() -> ClientOptionsScreen.readValue83())), makeRunnable330(this, options))
                        )
                    )
                );
                case 1 -> {
                    ArrayList obj4 = new ArrayList();
                    SoundSource[] soundSourceArr = new SoundSource[]{
                        SoundSource.MASTER,
                        SoundSource.MUSIC,
                        SoundSource.RECORDS,
                        SoundSource.WEATHER,
                        SoundSource.BLOCKS,
                        SoundSource.HOSTILE,
                        SoundSource.NEUTRAL,
                        SoundSource.PLAYERS,
                        SoundSource.AMBIENT,
                        SoundSource.VOICE,
                        SoundSource.UI
                    };
                    String[] strings2 = new String[]{
                        "Общая громкость",
                        "Музыка",
                        "Музыкальные блоки",
                        "Погода",
                        "Блоки",
                        "Враждебные существа",
                        "Дружелюбные существа",
                        "Игроки",
                        "Окружение",
                        "Голос и речь",
                        "Интерфейс"
                    };

                    for (int i3 = 0; i3 < soundSourceArr.length; i3++) {
                        obj4.add(resolveRow7(strings2[i3], null, options.getSoundSourceOptionInstance(soundSourceArr[i3]), 1.0));
                    }

                    yield List.of(
                        new ClientOptionsScreen.Group("ГРОМКОСТЬ", obj4),
                        new ClientOptionsScreen.Group(
                            "ПРОЧЕЕ",
                            List.of(
                                toggle("Субтитры", "Подписи к звукам на экране", options.showSubtitles(), false),
                                toggle("Направленный звук", "Объёмный звук для наушников", options.directionalAudio(), false),
                                resolveRow3("Устройство вывода", null, ((Supplier)(() -> ClientOptionsScreen.readValue84())), makeRunnable331(this, options))
                            )
                        )
                    );
                }
                case 2 -> List.of(
                    new ClientOptionsScreen.Group(
                        "МЫШЬ",
                        List.of(
                            slider(
                                "Чувствительность",
                                null,
                                makeNull4(options),
                                makeConsumer48(options),
                                makeSupplier39(options),
                                makeRunnable332(options)
                            ),
                            toggle("Инверсия по вертикали", null, options.invertMouseY(), false),
                            toggle("Пошаговая прокрутка", null, options.discreteMouseScroll(), false),
                            resolveRow3("Все настройки мыши", null, ((Supplier)(() -> ClientOptionsScreen.readValue87())), makeRunnable333(this, options))
                        )
                    ),
                    new ClientOptionsScreen.Group(
                        "ДВИЖЕНИЕ",
                        List.of(
                            resolveRow8(
                                "Приседание",
                                null,
                                new String[]{"Удерживать", "Переключать"},
                                makeIntSupplier2(options),
                                makeIntConsumer16(options),
                                makeRunnable334(options)
                            ),
                            resolveRow8(
                                "Бег",
                                null,
                                new String[]{"Удерживать", "Переключать"},
                                makeIntSupplier3(options),
                                makeIntConsumer17(options),
                                makeRunnable335(options)
                            ),
                            toggle("Автопрыжок", null, options.autoJump(), false),
                            resolveRow3("Назначение клавиш", "Все клавиши игры и модов", ((Supplier)(() -> ClientOptionsScreen.readValue90())), makeRunnable336(this, options))
                        )
                    ),
                    new ClientOptionsScreen.Group(
                        "ЧАТ",
                        List.of(
                            resolveRow4(
                                "Чат",
                                null,
                                options.chatVisibility(),
                                new ChatVisiblity[]{ChatVisiblity.FULL, ChatVisiblity.SYSTEM, ChatVisiblity.HIDDEN},
                                new String[]{"Показан", "Команды", "Скрыт"},
                                ChatVisiblity.FULL
                            ),
                            resolveRow7("Размер текста", null, options.chatScale(), 1.0),
                            toggle("Цвета", null, options.chatColors(), true),
                            resolveRow3("Все настройки чата", null, ((Supplier)(() -> ClientOptionsScreen.readValue91())), makeRunnable337(this, options))
                        )
                    )
                );
                case 3 -> {
                    LanguageManager languageManager = this.minecraft.getLanguageManager();
                    ArrayList list2 = new ArrayList();

                    for (Entry entry : languageManager.getLanguages().entrySet()) {
                        String key = (String)entry.getKey();
                        LanguageInfo languageInfo = (LanguageInfo)entry.getValue();
                        list2.add(
                            check(
                                languageInfo.name(),
                                languageInfo.region() + " · " + key,
                                makeBooleanSupplier64(key, languageManager),
                                makeRunnable338(this, key, languageManager, options)
                            )
                        );
                    }

                    yield List.of(
                        new ClientOptionsScreen.Group(
                            "ШРИФТ", List.of(toggle("Шрифт Юникод", "Для языков с непривычными символами", options.forceUnicodeFont(), false))
                        ),
                        new ClientOptionsScreen.Group("ЯЗЫК ИГРЫ", list2)
                    );
                }
                case 4 -> {
                    PackRepository resourcePackRepository = this.minecraft.getResourcePackRepository();
                    ArrayList list = new ArrayList();
                    ArrayList list3 = new ArrayList();

                    for (Pack pack : resourcePackRepository.getAvailablePacks()) {
                        String id = pack.getId();
                        if (id.startsWith("file/") || id.equals("programmer_art") || id.equals("high_contrast")) {
                            String obj3 = pack.getDescription().getString().replace('\n', ' ').strip();
                            this.table50.put(pack.getTitle().getString(), pack);
                            ClientOptionsScreen.Row row = toggle(
                                pack.getTitle().getString(),
                                obj3.isEmpty() ? "Без описания" : obj3,
                                makeBooleanSupplier65(this, id),
                                makeConsumer49(this, pack, id),
                                null
                            );
                            (this.entries56.contains(id) ? list : list3).add(row);
                        }
                    }

                    ArrayList obj5 = new ArrayList();
                    if (!list.isEmpty()) {
                        obj5.add(new ClientOptionsScreen.Group("ВКЛЮЧЕНЫ", list));
                    }

                    if (!list3.isEmpty()) {
                        obj5.add(new ClientOptionsScreen.Group("ДОСТУПНЫ", list3));
                    }

                    obj5.add(
                        new ClientOptionsScreen.Group(
                            "ПАПКА",
                            List.of(
                                resolveRow3("Открыть папку ресурспаков", "Положите туда .zip и вернитесь сюда", ((Supplier)(() -> ClientOptionsScreen.readValue94())), makeRunnable339(this))
                            )
                        )
                    );
                    yield obj5;
                }
                default -> {
                    ArrayList obj = new ArrayList();
                    PlayerModelPart[] playerModelPartArr = new PlayerModelPart[]{
                        PlayerModelPart.CAPE,
                        PlayerModelPart.JACKET,
                        PlayerModelPart.HAT,
                        PlayerModelPart.LEFT_SLEEVE,
                        PlayerModelPart.RIGHT_SLEEVE,
                        PlayerModelPart.LEFT_PANTS_LEG,
                        PlayerModelPart.RIGHT_PANTS_LEG
                    };
                    String[] strings = new String[]{"Плащ", "Куртка", "Шляпа", "Левый рукав", "Правый рукав", "Левая штанина", "Правая штанина"};

                    for (int i2 = 0; i2 < playerModelPartArr.length; i2++) {
                        PlayerModelPart obj2 = playerModelPartArr[i2];
                        obj.add(
                            toggle(
                                strings[i2],
                                null,
                                makeNull5(options, obj2),
                                makeConsumer50(options, obj2),
                                makeRunnable340(options, obj2)
                            )
                        );
                    }

                    obj.add(
                        resolveRow4(
                            "Основная рука",
                            null,
                            options.mainHand(),
                            new HumanoidArm[]{HumanoidArm.LEFT, HumanoidArm.RIGHT},
                            new String[]{"Левая", "Правая"},
                            HumanoidArm.RIGHT
                        )
                    );
                    yield List.of(new ClientOptionsScreen.Group("СЛОИ СКИНА", obj));
                }
            }
        );
    }

    private ClientOptionsScreen.Row resolveRow5() {
        Options options = this.minecraft.options;
        int i = Math.min(Math.max(1, this.minecraft.getWindow().calculateScale(0, this.minecraft.isEnforceUnicode())), 6);
        String[] strings = new String[i + 1];
        strings[0] = "Авто";

        for (int i2 = 1; i2 <= i; i2++) {
            strings[i2] = String.valueOf(i2);
        }

        return resolveRow8(
            "Масштаб интерфейса", null, strings, makeIntSupplier4(i, options), makeIntConsumer19(this, options), makeRunnable341(this, options)
        );
    }

    private List resolveList13() {
        String obj = this.menuTextField16.label146.strip().toLowerCase(Locale.ROOT);
        if (obj.isEmpty()) {
            ArrayList obj4 = new ArrayList();

            for (int i2 = 0; i2 < labelArray38.length; i2++) {
                if (i2 != 4) {
                    List obj5 = this.resolveList12(i2);

                    for (int i3 = 0; i3 < obj5.size(); i3++) {
                        ClientOptionsScreen.Group obj6 = (ClientOptionsScreen.Group)obj5.get(i3);
                        obj4.add(new ClientOptionsScreen.Group(obj6.title(), obj6.rows(), i3 == 0 ? labelArray38[i2] : null, i2));
                    }
                }
            }

            return obj4;
        } else {
            ArrayList obj2 = new ArrayList();

            for (int i = 0; i < labelArray38.length; i++) {
                if (i != 4) {
                    for (ClientOptionsScreen.Group group : (Iterable<ClientOptionsScreen.Group>)(Object)(this.resolveList12(i))) {
                        ArrayList obj3 = new ArrayList();

                        for (ClientOptionsScreen.Row row : group.rows()) {
                            if (row.label().toLowerCase(Locale.ROOT).contains(obj)
                                || row.hint() != null && row.hint().toLowerCase(Locale.ROOT).contains(obj)) {
                                obj3.add(row);
                            }
                        }

                        if (!obj3.isEmpty()) {
                            obj2.add(new ClientOptionsScreen.Group(labelArray38[i].toUpperCase(Locale.ROOT) + " · " + group.title(), obj3));
                        }
                    }
                }
            }

            return obj2;
        }
    }

    @Override
    protected void drawPanel(GuiGraphicsExtractor graphics, float f, long l) {
        this.table49.clear();
        String str = (String)FabricLoader.getInstance().getModContainer("minecraft").map(((Function)((_p0) -> ClientOptionsScreen.readValue97((ModContainer)_p0)))).orElse("");
        this.window(graphics, "Настройки", "Minecraft " + str + " · " + (!this.menuTextField16.label146.isBlank() ? "поиск" : (this.enabled114 ? labelArray38[4] : labelArray38[this.count298])), f);
        float f2 = 1556.0F;
        f2 -= wbuttonWidth("check", "Готово");
        this.wbutton(graphics, "done", f2, 205.0F, 0.0F, 34.0F, "check", "Готово", 1, true, f, makeRunnable342(this));
        boolean flag = !this.enabled114 && this.menuTextField16.label146.isBlank() && this.resolveList12(this.count298).stream().anyMatch(((Predicate)((_p0) -> ClientOptionsScreen.readValue98((ClientOptionsScreen.Group)_p0))));
        float f5 = f2 - (8.0F + wbuttonWidth("reset", "Сбросить"));
        this.wbutton(graphics, "reset", f5, 205.0F, 0.0F, 34.0F, "reset", "Сбросить", 0, flag, f, makeRunnable343(this));
        if (this.hover("resetHint", f5, 205.0F, wbuttonWidth("reset", "Сбросить"), 34.0F, f) > 0.5F && flag) {
            this.showTooltip("Вернуть «" + labelArray38[this.count298] + "» к стандартным", f5 + wbuttonWidth("reset", "Сбросить") * 0.5F, 197.0F);
        }

        this.wfield(graphics, this.menuTextField16, "search", f5 - 8.0F - 240.0F, 206.0F, 240.0F, 32.0F, f, l);
        guiShapeRenderer16.render191(graphics, 600.0F, 261.0F, 1.0F, 634.0F, 0.0F, UiDrawing.line());
        this.render108(graphics, f);
        float f3 = MenuTheme.smooth(Math.min(1.0F, (float)(System.nanoTime() - this.stamp108) / 3.0E8F));
        float f4 = guiShapeRenderer16.opacity();
        guiShapeRenderer16.draw41(f4 * f3);
        graphics.pose().pushMatrix();
        graphics.pose().translate(18.0F * (1.0F - f3), 0.0F);
        if (this.enabled114) {
            this.render106(graphics, f, l);
        } else {
            this.render105(graphics, f, l);
        }

        graphics.pose().popMatrix();
        guiShapeRenderer16.draw41(f4);
    }

    private static boolean check40(Pack pack) {
        String id = pack.getId();
        return id.startsWith("file/") || id.equals("programmer_art") || id.equals("high_contrast");
    }

    private void save5() {
        Path resourcePackDirectory = this.minecraft.getResourcePackDirectory();

        try {
            Files.createDirectories(resourcePackDirectory);
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }
        }

        Blaze3D.openPath(resourcePackDirectory);

    }

    private void save6() {
        this.reset17();

        try {
            Path resourcePackDirectory = this.minecraft.getResourcePackDirectory();
            Files.createDirectories(resourcePackDirectory);
            WatchService watchService = FileSystems.getDefault().newWatchService();
            resourcePackDirectory.register(
                watchService, StandardWatchEventKinds.ENTRY_CREATE, StandardWatchEventKinds.ENTRY_DELETE, StandardWatchEventKinds.ENTRY_MODIFY
            );

            try (DirectoryStream directoryStream = Files.newDirectoryStream(resourcePackDirectory)) {
                for (Path path : (Iterable<Path>)(Object)(directoryStream)) {
                    if (Files.isDirectory(path)) {
                        try {
                            path.register(
                                watchService, StandardWatchEventKinds.ENTRY_CREATE, StandardWatchEventKinds.ENTRY_DELETE, StandardWatchEventKinds.ENTRY_MODIFY
                            );
                        } catch (Throwable failure) {
                            if (!(failure instanceof IOException ioEx)) {
                                throw Exceptions.rethrow(failure);
                            }
                        }
                    }
                }
            }

            this.watchService1 = watchService;
        } catch (Throwable failure2) {
            if (!(failure2 instanceof IOException ioEx2)) {
                throw Exceptions.rethrow(failure2);
            }

            this.watchService1 = null;
        }

    }

    private void reset17() {
        if (this.watchService1 != null) {
            try {
                this.watchService1.close();
            } catch (Throwable failure) {
                if (!(failure instanceof IOException ioEx)) {
                    throw Exceptions.rethrow(failure);
                }
            }

            this.watchService1 = null;
        }

    }

    private boolean check39() {
        if (this.watchService1 == null) {
            return false;
        }

        boolean obj = false;

        WatchKey watchKey;
        while ((watchKey = this.watchService1.poll()) != null) {
            Path obj2 = watchKey.watchable() instanceof Path path2 ? path2 : null;

            for (WatchEvent watchEvent : watchKey.pollEvents()) {
                obj = true;
                if (obj2 != null && watchEvent.kind() == StandardWatchEventKinds.ENTRY_CREATE) {
                    Path obj3 = (Path)watchEvent.context();
                    if (obj3 instanceof Path path) {
                        obj3 = obj2.resolve(path);
                        if (Files.isDirectory(obj3)) {
                            try {
                                obj3.register(
                                    this.watchService1,
                                    StandardWatchEventKinds.ENTRY_CREATE,
                                    StandardWatchEventKinds.ENTRY_DELETE,
                                    StandardWatchEventKinds.ENTRY_MODIFY
                                );
                            } catch (Throwable failure) {
                                if (!(failure instanceof IOException var11x)) {
                                    throw Exceptions.rethrow(failure);
                                }
                            }
                        }
                    }
                }
            }

            if (!watchKey.reset() && obj2 != null && obj2.equals(this.minecraft.getResourcePackDirectory())) {
                this.save6();
                break;
            }
        }

        return obj;

    }

    private Map resolveMap() {
        HashMap obj = new HashMap();
        Path resourcePackDirectory = this.minecraft.getResourcePackDirectory();
        if (!Files.isDirectory(resourcePackDirectory)) {
            return obj;
        }

        try (DirectoryStream directoryStream = Files.newDirectoryStream(resourcePackDirectory)) {
            for (Path path : (Iterable<Path>)(Object)(directoryStream)) {
                try {
                    long obj2 = Files.getLastModifiedTime(path).toMillis();
                    if (Files.isDirectory(path)) {
                        Path obj3 = path.resolve("pack.mcmeta");
                        if (Files.isRegularFile(obj3)) {
                            obj2 ^= Files.getLastModifiedTime(obj3).toMillis() * 31L;
                        }
                    } else {
                        obj2 ^= Files.size(path) * 31L;
                    }

                    obj.put(path.getFileName().toString(), obj2);
                } catch (Throwable failure) {
                    if (!(failure instanceof IOException ioEx2)) {
                        throw Exceptions.rethrow(failure);
                    }
                }
            }
        } catch (Throwable failure2) {
            if (!(failure2 instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure2);
            }
        }

        return obj;

    }

    private void process96(Map map, Map map2) {
        if (this.entries56 != null && !map.isEmpty()) {
            for (Entry entry : (Iterable<Entry>)(Object)(map2.entrySet())) {
                Long obj = (Long)map.get(entry.getKey());
                if (obj != null && !obj.equals(entry.getValue()) && this.entries56.contains("file/" + (String)entry.getKey())) {
                    this.enabled112 = true;
                    this.enabled111 = true;
                }
            }
        }
    }

    private void reset18(boolean flag) {
        this.stamp107 = System.nanoTime();
        PackRepository resourcePackRepository = this.minecraft.getResourcePackRepository();
        resourcePackRepository.reload();
        if (flag) {
            PackIconTextures.clear();
        }

        if (this.entries56 != null && this.enabled111) {
            LinkedHashSet linkedHashSet = new LinkedHashSet<>(resourcePackRepository.getAvailableIds());
            this.entries56.removeIf(makePredicate51(linkedHashSet));
        } else {
            this.entries56 = new ArrayList<>(resourcePackRepository.getSelectedIds());
        }

        this.table48 = this.resolveMap();
    }

    private void process94() {
        if (this.enabled111 || this.enabled112) {
            boolean obj = this.enabled112;
            this.enabled111 = false;
            this.enabled112 = false;
            PackRepository resourcePackRepository = this.minecraft.getResourcePackRepository();
            ArrayList list = new ArrayList<>(resourcePackRepository.getSelectedIds());
            resourcePackRepository.reload();
            LinkedHashSet linkedHashSet = new LinkedHashSet<>(resourcePackRepository.getAvailableIds());
            LinkedHashSet linkedHashSet2 = new LinkedHashSet();

            for (String str : (Iterable<String>)(Object)(this.entries56)) {
                if (linkedHashSet.contains(str)) {
                    linkedHashSet2.add(str);
                }
            }

            resourcePackRepository.setSelected(linkedHashSet2);
            this.entries56 = new ArrayList<>(resourcePackRepository.getSelectedIds());
            PackIconTextures.clear();
            this.minecraft.options.updateResourcePacks(resourcePackRepository);
            if (!(this.minecraft.gui.overlay() instanceof LoadingOverlay) && (obj || !this.entries56.equals(list))) {
                this.minecraft.reloadResourcePacks();
            }

            this.table48 = this.resolveMap();
        }
    }

    private void move(String str, int i) {
        PackRepository resourcePackRepository = this.minecraft.getResourcePackRepository();
        ArrayList list = new ArrayList();

        for (int i2 = 0; i2 < this.entries56.size(); i2++) {
            Pack pack = resourcePackRepository.getPack((String)this.entries56.get(i2));
            if (pack != null && check40(pack)) {
                list.add(i2);
            }
        }

        int obj = list.indexOf(this.entries56.indexOf(str));
        int i3 = obj + i;
        if (obj >= 0 && i3 >= 0 && i3 < list.size()) {
            Collections.swap(this.entries56, (Integer)list.get(obj), (Integer)list.get(i3));
            this.enabled111 = true;
        }
    }

    private static String resolveLabel22(Pack pack) {
        return switch (PackCompatibilitySwitch.CASE_BY_COMPATIBILITY[pack.getCompatibility().ordinal()]) {
            case 1 -> "устарел";
            case 2 -> "новее игры";
            default -> pack.getId().startsWith("file/") ? "подходит" : "встроенный";
        };
    }

    private void render106(GuiGraphicsExtractor graphics, float f, long l) {
        PackRepository resourcePackRepository = this.minecraft.getResourcePackRepository();
        String str = this.menuTextField17.label146.strip().toLowerCase(Locale.ROOT);
        ArrayList list = new ArrayList();
        ArrayList list2 = new ArrayList();

        for (String str2 : (Iterable<String>)(Object)(this.entries56)) {
            Pack pack = resourcePackRepository.getPack(str2);
            if (pack != null && check40(pack)) {
                list.add(0, pack);
            }
        }

        for (Pack pack2 : resourcePackRepository.getAvailablePacks()) {
            if (check40(pack2) && !this.entries56.contains(pack2.getId())) {
                list2.add(pack2);
            }
        }

        if (!str.isEmpty()) {
            list.removeIf(makePredicate52(str));
            list2.removeIf(makePredicate53(str));
        }

        UiDrawing.text(graphics, UiDrawing.face16, "Ресурспаки", 624.0F, 293.0F, 17.0F, UiDrawing.computeIndex47());
        UiDrawing.measure11(
            graphics,
            "packs.sub",
            UiDrawing.face15,
            list.size() + " " + plural(list.size(), "включён", "включено", "включено") + " · верхний важнее нижнего",
            624.0F,
            315.0F,
            12.0F,
            MenuTheme.sub()
        );
        float f2 = 1556.0F;
        float f3 = wbuttonWidth("check", "Применить");
        this.wbutton(graphics, "packs.apply", f2 - f3, 286.0F, 0.0F, 34.0F, "check", "Применить", 1, this.enabled111 || this.enabled112, f, makeRunnable344(this));
        float f4 = wbuttonWidth("folder", "Папка");
        this.wbutton(graphics, "packs.folder", f2 - f3 - 8.0F - f4, 286.0F, 0.0F, 34.0F, "folder", "Папка", 0, true, f, makeRunnable345(this));
        float f5 = f2 - f3 - 8.0F - f4 - 8.0F - 34.0F;
        this.wbutton(graphics, "packs.refresh", f5, 286.0F, 34.0F, 34.0F, "refresh", null, 0, true, f, makeRunnable346(this));
        if (this.hover("packs.refresh.tip", f5, 286.0F, 34.0F, 34.0F, f) > 0.5F) {
            this.showTooltip("Обновить список ресурспаков", f5 + 17.0F, 278.0F);
        }

        this.wfield(graphics, this.menuTextField17, "search", f5 - 8.0F - 200.0F, 287.0F, 200.0F, 32.0F, f, l);
        float f6 = 340.0F;
        float f7 = 459.0F;
        this.render104(graphics, "ВКЛЮЧЕНЫ", list, true, 624.0F, f6, f7, 872.0F - f6 - 44.0F, this.scroll6, f);
        UiDrawing.icon(graphics, "pack", 634.0F, 846.0F, 13.0F, MenuTheme.mute());
        UiDrawing.text(graphics, UiDrawing.face15, "Стандартные ресурсы Minecraft — всегда внизу", 654.0F, 853.0F, 11.5F, MenuTheme.mute());
        this.render104(graphics, "ДОСТУПНЫ", list2, false, 624.0F + f7 + 14.0F, f6, f7, 872.0F - f6 - 86.0F, this.scroll7, f);
        float f8 = 800.0F;
        float f9 = 624.0F + f7 + 14.0F;
        float f10 = this.hover("packs.drop", f9, f8, f7, 72.0F, f);
        if (f10 > 0.01F) {
            guiShapeRenderer16.render191(graphics, f9, f8, f7, 72.0F, 12.0F, tint(0.04F * f10));
        }

        WidgetDrawing.drawDashedBorder(graphics, f9, f8, f7, 72.0F, 12.0F, UiDrawing.mix(UiDrawing.line(), tint(0.4F), f10));
        UiDrawing.render37(graphics, "download", f9 + f7 / 2.0F, f8 + 24.0F, 16.0F, MenuTheme.sub());
        UiDrawing.measure8(graphics, UiDrawing.face15, "Перетащите .zip или папку в окно игры", f9 + f7 / 2.0F, f8 + 50.0F, 12.0F, MenuTheme.sub());
        this.clickable(f9, f8, f7, 72.0F, makeRunnable347(this), null);
    }

    private void render104(
        GuiGraphicsExtractor graphics,
        String str,
        List list,
        boolean flag,
        float f,
        float f2,
        float f3,
        float f4,
        BaseMenuScreen.Scroll scroll,
        float f5
    ) {
        float obj = UiDrawing.text(graphics, UiDrawing.face18, str, f + 2.0F, f2 + 6.0F, 10.0F, MenuTheme.mute());
        String str2 = String.valueOf(list.size());
        float f6 = UiDrawing.width(UiDrawing.face18, str2, 10.0F) + 12.0F;
        guiShapeRenderer16.render191(graphics, f + obj + 10.0F, f2 - 3.0F, f6, 18.0F, 5.0F, tint(0.08F));
        UiDrawing.text(graphics, UiDrawing.face18, str2, f + obj + 16.0F, f2 + 6.5F, 10.0F, MenuTheme.sub());
        UiDrawing.measure10(graphics, UiDrawing.face15, flag ? "стрелками — порядок" : "из папки resourcepacks", f + f3, f2 + 6.0F, 11.0F, MenuTheme.mute());
        float f7 = f2 + 22.0F;
        float f8 = f4 - 22.0F;
        guiShapeRenderer16.render191(graphics, f, f7, f3, f8, 12.0F, tint(0.03F));
        guiShapeRenderer16.outline(graphics, f, f7, f3, f8, 12.0F, UiDrawing.line(), 1.0F);
        float f9 = list.size() * 62.0F + 12.0F;
        scroll.clamp(f9, f8);
        scroll.animate(f5);
        ScreenRectangle screenRectangle = guiShapeRenderer16.resolveScreenRectangle2();
        guiShapeRenderer16.render185(graphics, f + 1.0F, f7 + 1.0F, f3 - 2.0F, f8 - 2.0F);
        boolean flag2 = MenuTheme.inside(this.ratio144, this.ratio145, f, f7, f3, f8);
        if (list.isEmpty()) {
            UiDrawing.measure8(
                graphics,
                UiDrawing.face15,
                flag ? "Ничего не включено" : (this.menuTextField17.label146.isBlank() ? "Папка пуста" : "Ничего не найдено"),
                f + f3 / 2.0F,
                f7 + 40.0F,
                12.5F,
                MenuTheme.mute()
            );
        }

        float obj2 = f7 + 6.0F - scroll.ratio142;

        for (int i = 0; i < list.size(); i++) {
            Pack obj3 = (Pack)list.get(i);
            String id = obj3.getId();
            String str3 = "pk." + id;
            float f10 = this.animate(str3 + ".in" + flag, 1.0F, f5, 9.0F);
            if (!this.table11.containsKey(str3 + ".seen" + flag)) {
                this.table11.put(str3 + ".seen" + flag, 1.0F);
                this.table11.put(str3 + ".in" + flag, 0.0F);
            }

            float obj4 = obj2 + i * 62.0F;
            float f11 = guiShapeRenderer16.opacity();
            if (!(obj4 + 62.0F < f7) && !(obj4 > f7 + f8)) {
                guiShapeRenderer16.draw41(f11 * f10);
                float f12 = flag2 ? this.hover(str3 + ".h" + flag, f + 6.0F, obj4, f3 - 12.0F, 58.0F, f5) : 0.0F;
                if (f12 > 0.01F) {
                    guiShapeRenderer16.render191(graphics, f + 6.0F, obj4, f3 - 12.0F, 58.0F, 9.0F, tint(0.05F * f12));
                }

                float obj5 = f + 14.0F;
                float f13 = obj4 + 29.0F;
                if (flag) {
                    UiDrawing.icon(graphics, "grip", obj5, f13 - 7.0F, 14.0F, MenuTheme.mute());
                    obj5 += 22.0F;
                }

                Identifier obj6 = PackIconTextures.of(obj3);
                if (obj6 != null) {
                    guiShapeRenderer16.render190(graphics, obj6, obj5, f13 - 22.0F, 44.0F, 44.0F, 9.0F, 0.0F, 1.0F, 0.0F, 1.0F, -1, true);
                } else {
                    guiShapeRenderer16.render191(graphics, obj5, f13 - 22.0F, 44.0F, 44.0F, 9.0F, tint(0.08F));
                    UiDrawing.render37(graphics, "pack", obj5 + 22.0F, f13, 18.0F, MenuTheme.sub());
                }

                float obj7 = obj5 + 55.0F;
                float f14 = flag ? 86.0F : UiDrawing.width(UiDrawing.face16, "Включить", 11.5F) + 38.0F;
                float f15 = UiDrawing.text(
                    graphics,
                    UiDrawing.face16,
                    UiDrawing.resolveLabel5(UiDrawing.face16, obj3.getTitle().getString(), 13.0F, f3 - (obj7 - f) - f14 - 110.0F),
                    obj7,
                    f13 - 8.0F,
                    13.0F,
                    UiDrawing.computeIndex47()
                );
                String str4 = resolveLabel22(obj3);
                boolean flag3 = obj3.getCompatibility() == PackCompatibility.TOO_OLD;
                float f16 = UiDrawing.width(UiDrawing.face18, str4, 9.5F) + 12.0F;
                guiShapeRenderer16.render191(graphics, obj7 + f15 + 7.0F, f13 - 16.0F, f16, 16.0F, 5.0F, flag3 ? MenuTheme.computeIndex11(-674492, 0.16F) : tint(0.08F));
                UiDrawing.text(graphics, UiDrawing.face18, str4, obj7 + f15 + 13.0F, f13 - 7.5F, 9.5F, flag3 ? -674492 : MenuTheme.sub());
                String str5 = obj3.getDescription().getString().replace('\n', ' ').strip();
                UiDrawing.text(
                    graphics,
                    UiDrawing.face15,
                    UiDrawing.resolveLabel5(UiDrawing.face15, str5.isEmpty() ? "Без описания" : str5, 11.5F, f3 - (obj7 - f) - f14 - 22.0F),
                    obj7,
                    f13 + 10.0F,
                    11.5F,
                    MenuTheme.sub()
                );
                float f17 = f + f3 - 14.0F;
                if (flag) {
                    String[] obj8 = new String[]{"x", "chevd", "chevu"};
                    Runnable[] taskArr = new Runnable[]{makeRunnable348(this, id), makeRunnable349(this, id), makeRunnable350(this, id)};
                    boolean[] flags = new boolean[]{true, i < list.size() - 1, i > 0};

                    for (int i2 = 0; i2 < 3; i2++) {
                        float obj9 = f17 - 26.0F;
                        float f18 = flag2 && flags[i2] ? this.hover(str3 + ".b" + i2, obj9, f13 - 13.0F, 26.0F, 26.0F, f5) : 0.0F;
                        guiShapeRenderer16.render191(graphics, obj9, f13 - 13.0F, 26.0F, 26.0F, 7.0F, tint(0.06F + 0.08F * f18));
                        UiDrawing.render37(
                            graphics,
                            obj8[i2],
                            obj9 + 13.0F,
                            f13,
                            12.0F,
                            flags[i2] ? UiDrawing.mix(MenuTheme.sub(), UiDrawing.computeIndex47(), f18) : MenuTheme.mute()
                        );
                        if (flag2 && flags[i2]) {
                            this.clickable(obj9, f13 - 13.0F, 26.0F, 26.0F, taskArr[i2], null);
                        }

                        f17 = obj9 - 2.0F;
                    }
                } else {
                    float obj10 = UiDrawing.width(UiDrawing.face16, "Включить", 11.5F) + 34.0F;
                    float f19 = f17 - obj10;
                    float f20 = flag2 ? this.hover(str3 + ".add", f19, f13 - 14.0F, obj10, 28.0F, f5) : 0.0F;
                    guiShapeRenderer16.render191(graphics, f19, f13 - 14.0F, obj10, 28.0F, 8.0F, tint(0.08F + 0.08F * f20));
                    UiDrawing.icon(graphics, "plus", f19 + 11.0F, f13 - 5.5F, 11.0F, UiDrawing.computeIndex47());
                    UiDrawing.text(graphics, UiDrawing.face16, "Включить", f19 + 27.0F, f13, 11.5F, UiDrawing.computeIndex47());
                    if (flag2) {
                        this.clickable(f19, f13 - 14.0F, obj10, 28.0F, makeRunnable351(this, id), null);
                    }
                }

                guiShapeRenderer16.draw41(f11);
            }
        }

        guiShapeRenderer16.draw40(screenRectangle);
        if (f9 > f8) {
            this.scrollbar(graphics, f + f3 - 6.0F, f7 + 4.0F, f8 - 8.0F, f9, scroll);
        }
    }

    @Override
    public void onFilesDrop(List list) {
        Path resourcePackDirectory = this.minecraft.getResourcePackDirectory();

        try {
            Files.createDirectories(resourcePackDirectory);
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }
        }

        int obj = 0;

        for (Path path : (Iterable<Path>)(Object)(list)) {
            if (path != null && path.getFileName() != null) {
                String obj2 = path.getFileName().toString();
                boolean directory = Files.isDirectory(path);
                if (directory || obj2.toLowerCase(Locale.ROOT).endsWith(".zip")) {
                    try {
                        Path obj3 = resourcePackDirectory.resolve(obj2);
                        Path path2 = path.toAbsolutePath().normalize();
                        Path path3 = obj3.toAbsolutePath().normalize();
                        if (!path2.equals(path3)) {
                            if (directory) {
                                if (path3.startsWith(path2)) {
                                    continue;
                                }

                                save4(path2, path3);
                            } else {
                                Files.copy(path2, path3, StandardCopyOption.REPLACE_EXISTING);
                            }
                        }

                        if (this.entries56 != null && this.entries56.contains("file/" + obj2)) {
                            this.enabled112 = true;
                            this.enabled111 = true;
                        }

                        obj++;
                    } catch (Throwable failure2) {
                        if (!(failure2 instanceof IOException path2)) {
                            throw Exceptions.rethrow(failure2);
                        }
                    }
                }
            }
        }

        if (obj > 0) {
            this.save6();
            this.reset18(true);
            this.enabled114 = true;
            this.stamp108 = System.nanoTime();
        }

    }

    private static void save4(Path path, Path path2) throws IOException {
        try (Stream stream = Files.walk(path)) {
            Objects.requireNonNull(stream);

            for (Path path3 : (Iterable<Path>)(Object)(makeIterable3(stream))) {
                Path obj = path2.resolve(path.relativize(path3));
                if (Files.isDirectory(path3)) {
                    Files.createDirectories(obj);
                } else {
                    if (obj.getParent() != null) {
                        Files.createDirectories(obj.getParent());
                    }

                    Files.copy(path3, obj, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private void reset() {
        Iterator obj = this.resolveList12(this.count298).iterator();

        while (obj.hasNext()) {
            for (ClientOptionsScreen.Row row : ((ClientOptionsScreen.Group)obj.next()).rows()) {
                if (row.reset() != null) {
                    row.reset().run();
                }
            }
        }

        this.minecraft.options.save();
    }

    private void render108(GuiGraphicsExtractor graphics, float f) {
        UiDrawing.text(graphics, UiDrawing.face18, "ИГРА", 366.0F, 284.0F, 10.0F, MenuTheme.mute());
        float f6 = 298.0F;
        boolean flag = !this.menuTextField16.label146.isBlank();
        float f2 = f6 + (this.enabled114 ? 4 : this.count298) * 40;
        if (!this.table11.containsKey("nav.pill")) {
            this.table11.put("nav.pill", f2);
        }

        if (flag && this.enabled114) {
            this.enabled114 = false;
        }

        float obj = this.animate("nav.pill", f2, f, 14.0F);
        float f3 = this.animate("nav.on", flag ? 0.0F : 1.0F, f, 14.0F);
        if (f3 > 0.01F) {
            guiShapeRenderer16.render191(graphics, 356.0F, obj, 228.0F, 38.0F, 9.0F, MenuTheme.computeIndex11(UiDrawing.accent(), f3));
        }

        for (int i = 0; i < labelArray38.length; i++) {
            float obj2 = f6 + i * 40;
            float f4 = Math.max(0.0F, 1.0F - Math.abs(obj - obj2) / 40.0F) * f3;
            float f5 = this.hover("tabHover" + i, 356.0F, obj2, 228.0F, 38.0F, f);
            if (f5 > 0.01F && f4 < 0.5F) {
                guiShapeRenderer16.render191(graphics, 356.0F, obj2, 228.0F, 38.0F, 9.0F, tint(0.05F * f5));
            }

            int obj3 = UiDrawing.mix(UiDrawing.mix(MenuTheme.sub(), UiDrawing.computeIndex47(), f5), UiDrawing.computeIndex36(), f4);
            UiDrawing.icon(graphics, labelArray39[i], 366.0F, obj2 + 11.5F, 15.0F, obj3);
            UiDrawing.text(graphics, f4 > 0.5F ? UiDrawing.face16 : UiDrawing.face15, labelArray38[i], 391.0F, obj2 + 19.0F, 13.0F, obj3);
            this.clickable(356.0F, obj2, 228.0F, 38.0F, makeRunnable352(this, i), null);
        }
    }

    private void render105(GuiGraphicsExtractor graphics, float f, long l) {
        List obj = this.resolveList13();
        float f2 = 0.0F;

        for (ClientOptionsScreen.Group group : (Iterable<ClientOptionsScreen.Group>)(Object)(obj)) {
            f2 += group.height() + 14.0F;
        }

        float obj6 = Math.max(0.0F, f2 - 14.0F);
        this.scroll5.clamp(obj6, 588.0F);
        this.scroll5.animate(f);
        guiShapeRenderer16.render184(graphics, 620.0F, 282.0F, 940.0F, 592.0F);
        ScreenRectangle screenRectangle = guiShapeRenderer16.resolveScreenRectangle2();
        String str = this.menuTextField16.label146.strip().toLowerCase(Locale.ROOT);
        if (!str.equals(this.label271)) {
            this.label271 = str;
            this.stamp106 = System.nanoTime();
        }

        float obj2 = MenuTheme.smooth(Math.min(1.0F, (float)(System.nanoTime() - this.stamp106) / 2.8E8F));
        float f3 = guiShapeRenderer16.opacity();
        guiShapeRenderer16.draw41(f3 * obj2);
        graphics.pose().pushMatrix();
        graphics.pose().translate(0.0F, (1.0F - obj2) * 12.0F);
        boolean flag = MenuTheme.inside(this.ratio144, this.ratio145, 624.0F, 284.0F, 932.0F, 588.0F);
        float f4 = 284.0F - this.scroll5.ratio142;
        float f5 = 0.0F;
        int i = 0;
        int i2 = 0;
        int i3 = -1;
        float f6 = Math.max(0.0F, obj6 - 588.0F);
        boolean flag2 = f6 > 0.0F && this.scroll5.ratio142 >= f6 - 2.0F;

        for (ClientOptionsScreen.Group group2 : (Iterable<ClientOptionsScreen.Group>)(Object)(obj)) {
            float obj3 = group2.height();
            if (group2.section() != null) {
                this.ratioArray45[group2.tab()] = f5;
                if (f5 <= this.scroll5.ratio142 + 40.0F) {
                    i2 = group2.tab();
                }

                i3 = group2.tab();
            }

            f5 += obj3 + 14.0F;
            if (f4 + obj3 > 280.0F && f4 < 876.0F) {
                if (group2.section() != null) {
                    UiDrawing.icon(graphics, labelArray39[group2.tab()], 624.0F, f4 + 6.0F, 17.0F, UiDrawing.computeIndex47());
                    UiDrawing.text(graphics, UiDrawing.face16, group2.section(), 650.0F, f4 + 15.0F, 17.0F, UiDrawing.computeIndex47());
                }

                f4 += group2.lead();
                UiDrawing.text(graphics, UiDrawing.face18, group2.title().toUpperCase(Locale.ROOT), 626.0F, f4 + 8.0F, 10.0F, MenuTheme.mute());
                f4 += 24.0F;
                float f7 = obj3 - group2.lead() - 24.0F;
                guiShapeRenderer16.render191(graphics, 624.0F, f4, 932.0F, f7, 12.0F, UiDrawing.computeIndex18());
                guiShapeRenderer16.outline(graphics, 624.0F, f4, 932.0F, f7, 12.0F, UiDrawing.line(), 1.0F);
                float f8 = f4 + 1.0F;

                for (int i4 = 0; i4 < group2.rows().size(); i4++) {
                    ClientOptionsScreen.Row obj4 = group2.rows().get(i4);
                    float f9 = obj4.height();
                    if (f8 + f9 > 284.0F && f8 < 872.0F) {
                        float[] obj5 = (float[])(this.table47.computeIfAbsent(obj4.label(), ((Function)((_p0) -> ClientOptionsScreen.readValue102((String)_p0)))));
                        obj5[0] = Math.min(1.0F, obj5[0] + f / 0.3F);
                        float f10 = MenuTheme.smooth(obj5[0]);
                        float f11 = guiShapeRenderer16.opacity();
                        guiShapeRenderer16.draw41(f11 * f10);
                        this.render107(graphics, obj4, "r" + i + ":" + obj4.label(), 640.0F + (1.0F - f10) * 10.0F, f8, 900.0F, f9, flag, f);
                        guiShapeRenderer16.draw41(f11);
                    }

                    if (i4 < group2.rows().size() - 1) {
                        guiShapeRenderer16.render191(graphics, 625.0F, f8 + f9 - 1.0F, 930.0F, 1.0F, 0.0F, UiDrawing.line());
                    }

                    f8 += f9;
                    i++;
                }

                guiShapeRenderer16.draw40(screenRectangle);
                f4 = f4;
            } else {
                i += group2.rows().size();
            }

            f4 += obj3 + 14.0F;
        }

        graphics.pose().popMatrix();
        guiShapeRenderer16.draw41(f3);
        if (flag2 && i3 >= 0) {
            i2 = this.count299 >= 0 && this.count299 < this.ratioArray45.length && this.ratioArray45[this.count299] > this.scroll5.ratio142 + 40.0F ? this.count299 : i3;
        }

        if (this.menuTextField16.label146.isBlank()) {
            this.count298 = i2;
        }

        guiShapeRenderer16.draw37();
        if (obj.isEmpty()) {
            UiDrawing.measure8(graphics, UiDrawing.face15, "Ничего не найдено", 1090.0F, 364.0F, 14.0F, MenuTheme.sub());
        }

        if (obj6 > 588.0F) {
            float obj7 = Math.max(36.0F, 345744.0F / obj6);
            float f12 = 284.0F + (588.0F - obj7) * this.scroll5.ratio142 / (obj6 - 588.0F);
            guiShapeRenderer16.render191(graphics, 1568.0F, f12, 3.0F, obj7, 1.5F, UiDrawing.line());
        }
    }

    private void render107(
        GuiGraphicsExtractor graphics, ClientOptionsScreen.Row row, String str, float f, float f2, float f3, float f4, boolean flag, float f5
    ) {
        float obj = f2 + f4 * 0.5F;
        float f6 = f + f3;
        Pack pack = this.count298 == 4 && this.menuTextField16.label146.isBlank() && row.kind() == ClientOptionsScreen.Kind.TOGGLE ? (Pack)this.table50.get(row.label()) : null;
        if (pack != null) {
            float obj2 = Math.min(40.0F, f4 - 14.0F);
            float f8 = obj - obj2 / 2.0F;
            Identifier id = PackIconTextures.of(pack);
            if (id != null) {
                guiShapeRenderer16.render190(graphics, id, f, f8, obj2, obj2, 8.0F, 0.0F, 1.0F, 0.0F, 1.0F, -1, true);
            } else {
                guiShapeRenderer16.render191(graphics, f, f8, obj2, obj2, 8.0F, tint(0.08F));
                UiDrawing.render37(graphics, "pack", f + obj2 / 2.0F, f8 + obj2 / 2.0F, obj2 * 0.45F, MenuTheme.sub());
            }

            guiShapeRenderer16.outline(graphics, f, f8, obj2, obj2, 8.0F, UiDrawing.line(), 1.0F);
            f += obj2 + 12.0F;
            f3 -= obj2 + 12.0F;
        }

        boolean obj5 = row.hint() != null && !row.hint().isEmpty();
        float f7 = flag ? this.hover(str, f - 8.0F, f2, f3 + 16.0F, f4, f5) : this.animate(str, 0.0F, f5, 16.0F);
        float f16 = f6 - measure20(row) - 14.0F;
        float f17 = obj5 ? obj - 7.0F : obj;
        UiDrawing.text(graphics, UiDrawing.face15, UiDrawing.resolveLabel5(UiDrawing.face15, row.label(), 13.0F, f16 - f), f, f17, 13.0F, UiDrawing.computeIndex47());
        if (obj5) {
            UiDrawing.text(graphics, UiDrawing.face15, UiDrawing.resolveLabel5(UiDrawing.face15, row.hint(), 11.5F, f16 - f), f, obj + 9.0F, 11.5F, MenuTheme.mute());
        }

        switch (row.kind()) {
            case SLIDER:
                float obj8 = f6 - 76.0F;
                float f19 = obj8 - 14.0F - 220.0F;
                boolean flag2 = this.row6 != null && this.row6.label().equals(row.label()) && this.row6.kind() == ClientOptionsScreen.Kind.SLIDER;
                float f22 = Math.max(0.0F, Math.min(1.0F, row.amount().get()));
                float f23 = this.animate(str + ".v", f22, f5, 22.0F);
                float f24 = Math.max(flag2 ? 1.0F : 0.0F, this.hover(str + ".s", f19 - 6.0F, obj - 10.0F, 232.0F, 20.0F, f5));
                UiDrawing.slider(graphics, f19, obj, 220.0F, f23, f24, 4.0F, 14.0F);
                guiShapeRenderer16.render191(graphics, obj8, obj - 12.0F, 76.0F, 24.0F, 6.0F, tint(0.1F));
                UiDrawing.measure8(graphics, UiDrawing.face18, UiDrawing.resolveLabel5(UiDrawing.face18, row.value().get(), 11.0F, 68.0F), obj8 + 38.0F, obj, 11.0F, UiDrawing.computeIndex47());
                this.clickable(f19 - 6.0F, obj - 10.0F, 232.0F, 20.0F, makeRunnable353(this, row, f19), null);
                break;
            case TOGGLE:
                boolean asBoolean = row.on().getAsBoolean();
                float f18 = this.animate(str + ".t", asBoolean ? 1.0F : 0.0F, f5, 14.0F);
                float f21 = this.hover(str + ".th", f6 - 38.0F, obj - 10.0F, 38.0F, 20.0F, f5);
                UiDrawing.toggle(graphics, f6 - 38.0F, obj - 10.0F, 38.0F, 20.0F, f18, Math.max(f21, f7 * 0.5F));
                this.clickable(f - 8.0F, f2, f3 + 16.0F, f4, makeRunnable354(this, row, asBoolean), null);
                break;
            case SEGMENTED:
                String[] obj7 = row.options();
                int asInt = row.choice().getAsInt();
                float f20 = measure21(obj7);
                float f10 = f6 - f20;
                guiShapeRenderer16.render191(graphics, f10, obj - 16.0F, f20, 32.0F, 9.0F, tint(0.08F));
                float f11 = f10 + 3.0F;
                float f12 = f10 + 3.0F;
                float f13 = 0.0F;
                float[] floats = new float[obj7.length];
                float[] floats2 = new float[obj7.length];

                for (int i = 0; i < obj7.length; i++) {
                    floats2[i] = 24.0F + UiDrawing.width(UiDrawing.face16, obj7[i], 12.0F);
                    floats[i] = f11;
                    if (i == asInt) {
                        f12 = f11;
                        f13 = floats2[i];
                    }

                    f11 += floats2[i] + 2.0F;
                }

                if (asInt >= 0) {
                    if (!this.table11.containsKey(str + ".px")) {
                        this.table11.put(str + ".px", f12);
                        this.table11.put(str + ".pw", f13);
                    }

                    float obj9 = this.animate(str + ".px", f12, f5, 14.0F);
                    float f14 = this.animate(str + ".pw", f13, f5, 14.0F);
                    guiShapeRenderer16.render191(graphics, obj9, obj - 13.0F, f14, 26.0F, 7.0F, UiDrawing.accent());
                }

                float orDefault = (Float)(this.table11.getOrDefault(str + ".px", f12));

                for (int i2 = 0; i2 < obj7.length; i2++) {
                    float obj4 = asInt < 0 ? 0.0F : Math.max(0.0F, 1.0F - Math.abs(orDefault - floats[i2]) / Math.max(1.0F, floats2[i2]));
                    float f15 = this.hover(str + ".oh" + i2, floats[i2], obj - 13.0F, floats2[i2], 26.0F, f5);
                    UiDrawing.measure8(
                        graphics,
                        UiDrawing.face16,
                        obj7[i2],
                        floats[i2] + floats2[i2] * 0.5F,
                        obj,
                        12.0F,
                        UiDrawing.mix(UiDrawing.mix(MenuTheme.sub(), UiDrawing.computeIndex47(), f15), UiDrawing.computeIndex36(), obj4)
                    );
                    this.clickable(floats[i2], obj - 13.0F, floats2[i2], 26.0F, makeRunnable355(this, row, i2), null);
                }
                break;
            case ACTION:
                String obj6 = row.value() == null ? "" : row.value().get();
                UiDrawing.icon(graphics, "chevr", f6 - 12.0F + f7 * 2.0F, obj - 6.0F, 12.0F, UiDrawing.mix(MenuTheme.mute(), UiDrawing.computeIndex47(), f7));
                if (obj6 != null && !obj6.isEmpty()) {
                    UiDrawing.measure10(graphics, UiDrawing.face15, UiDrawing.resolveLabel5(UiDrawing.face15, obj6, 12.0F, 260.0F), f6 - 22.0F, obj, 12.0F, MenuTheme.sub());
                }

                if (f7 > 0.01F) {
                    guiShapeRenderer16.render191(graphics, f - 12.0F, f2 + 4.0F, f3 + 24.0F, f4 - 8.0F, 8.0F, tint(0.04F * f7));
                }

                this.clickable(f - 8.0F, f2, f3 + 16.0F, f4, row.action(), null);
                break;
            case CHECK:
                boolean asBoolean2 = row.on().getAsBoolean();
                float f9 = this.animate(str + ".c", asBoolean2 ? 1.0F : 0.0F, f5, 14.0F);
                if (f7 > 0.01F) {
                    guiShapeRenderer16.render191(graphics, f - 12.0F, f2 + 4.0F, f3 + 24.0F, f4 - 8.0F, 8.0F, tint(0.04F * f7));
                }

                guiShapeRenderer16.render191(graphics, f6 - 24.0F, obj - 12.0F, 24.0F, 24.0F, 7.0F, UiDrawing.mix(tint(0.08F), UiDrawing.accent(), f9));
                if (f9 > 0.01F) {
                    float obj3 = guiShapeRenderer16.opacity();
                    guiShapeRenderer16.draw41(obj3 * f9);
                    UiDrawing.render37(graphics, "check", f6 - 12.0F, obj, 13.0F, UiDrawing.computeIndex36());
                    guiShapeRenderer16.draw41(obj3);
                }

                this.clickable(f - 8.0F, f2, f3 + 16.0F, f4, row.action(), null);
        }
    }

    private static float measure21(String[] strings) {
        float obj = 6 + 2 * (strings.length - 1);

        for (String str : strings) {
            obj += 24.0F + UiDrawing.width(UiDrawing.face16, str, 12.0F);
        }

        return obj;
    }

    private static float measure20(ClientOptionsScreen.Row row) {
        return switch (row.kind()) {
            case SLIDER -> 310.0F;
            case TOGGLE -> 38.0F;
            case SEGMENTED -> measure21(row.options());
            case ACTION -> 20.0F + (row.value() == null ? 0.0F : Math.min(260.0F, UiDrawing.width(UiDrawing.face15, row.value().get(), 11.5F)));
            case CHECK -> 24.0F;
        };
    }

    private void process95(float f) {
        if (this.row6 != null) {
            this.row6.setAmount().accept(Math.max(0.0F, Math.min(1.0F, (f - this.ratio668) / this.ratio669)));
        }
    }

    @Override
    protected boolean scrolled(float f, float f2, double d) {
        if (this.enabled114) {
            BaseMenuScreen.Scroll obj = f < 1090.0F ? this.scroll6 : this.scroll7;
            obj.ratio143 -= (float)d * 62.0F;
            return true;
        }

        if (!MenuTheme.inside(f, f2, 624.0F, 284.0F, 932.0F, 588.0F)) {
            return false;
        }

        this.scroll5.ratio143 -= (float)d * 60.0F;
        this.count299 = -1;
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent mouseButtonEvent, double d, double d2) {
        if (this.row6 == null) {
            return super.mouseDragged(mouseButtonEvent, d, d2);
        }

        this.process95(this.designX(mouseButtonEvent.x()));
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
        if (this.row6 != null) {
            this.row6 = null;
            this.minecraft.options.save();
            return true;
        } else {
            return super.mouseReleased(mouseButtonEvent);
        }
    }

    @Override
    public void onClose() {
        this.process94();
        this.minecraft.options.save();
        super.onClose();
    }

    @Override
    public void removed() {
        this.reset17();
        this.minecraft.options.save();
        super.removed();
    }

    private void lmb_drawRow_2(ClientOptionsScreen.Row row, int i) {
        row.choose().accept(i);
        this.minecraft.options.save();
    }

    private void lmb_drawRow_1(ClientOptionsScreen.Row row, boolean flag) {
        row.setOn().accept(!flag);
        this.minecraft.options.save();
    }

    private void lmb_drawRow_0(ClientOptionsScreen.Row row, float f) {
        this.row6 = row;
        this.ratio668 = f;
        this.ratio669 = 220.0F;
        this.process95(this.ratio144);
    }

    private static float[] lmb_drawContent_0(String str) {
        return new float[]{0.0F};
    }

    private void lmb_drawTabs_0(int i) {
        this.menuTextField16.clear();
        if (i == 4) {
            if (!this.enabled114) {
                this.stamp108 = System.nanoTime();
            }

            this.enabled114 = true;
            this.save6();
            this.reset18(true);
        } else {
            if (this.enabled114) {
                this.stamp108 = System.nanoTime();
            }

            this.enabled114 = false;
            this.count299 = i;
            this.scroll5.ratio143 = this.ratioArray45[i];
        }
    }

    private void lmb_column_3(String str) {
        if (!this.entries56.contains(str)) {
            this.entries56.add(str);
        }

        this.enabled111 = true;
    }

    private void lmb_column_2(String str) {
        this.move(str, 1);
    }

    private void lmb_column_1(String str) {
        this.move(str, -1);
    }

    private void lmb_column_0(String str) {
        this.entries56.remove(str);
        this.enabled111 = true;
    }

    private void lmb_drawPacks_2() {
        Map obj = this.resolveMap();
        this.process96(this.table48, obj);
        this.reset18(true);
    }

    private static boolean lmb_drawPacks_1(String str, Pack pack) {
        return !pack.getTitle().getString().toLowerCase(Locale.ROOT).contains(str);
    }

    private static boolean lmb_drawPacks_0(String str, Pack pack) {
        return !pack.getTitle().getString().toLowerCase(Locale.ROOT).contains(str);
    }

    private static boolean lmb_refreshPacks_0(Set set, String str) {
        return !set.contains(str);
    }

    private static void lmb_new_0() {
    }

    private static boolean lmb_drawPanel_1(ClientOptionsScreen.Group group) {
        return group.rows().stream().anyMatch(((Predicate)((_p0) -> ClientOptionsScreen.readValue103((ClientOptionsScreen.Row)_p0))));
    }

    private static boolean lmb_drawPanel_2(ClientOptionsScreen.Row row) {
        return row.reset() != null;
    }

    private static String lmb_drawPanel_0(ModContainer modContainer) {
        return modContainer.getMetadata().getVersion().getFriendlyString();
    }

    private void lmb_guiScale_2(Options options) {
        options.guiScale().set(0);
        this.minecraft.resizeGui();
    }

    private void lmb_guiScale_1(Options options, int i) {
        options.guiScale().set(i);
        this.minecraft.resizeGui();
    }

    private static int lmb_guiScale_0(int i, Options options) {
        return Math.min(i, options.guiScale().get());
    }

    private static void lmb_build_40(Options options, PlayerModelPart playerModelPart) {
        options.setModelPart(playerModelPart, true);
    }

    private static void lmb_build_39(Options options, PlayerModelPart playerModelPart, Boolean flag) {
        options.setModelPart(playerModelPart, flag);
    }

    private static boolean lmb_build_38(Options options, PlayerModelPart playerModelPart) {
        return options.isModelPartEnabled(playerModelPart);
    }

    private static String lmb_build_37() {
        return "";
    }

    private void lmb_build_36(Pack pack, String str, Boolean flag) {
        if (!pack.isRequired()) {
            if (flag) {
                if (!this.entries56.contains(str)) {
                    this.entries56.add(str);
                }
            } else {
                this.entries56.remove(str);
            }

            this.enabled111 = true;
        }
    }

    private boolean lmb_build_35(String str) {
        return this.entries56.contains(str);
    }

    private void lmb_build_34(String str, LanguageManager languageManager, Options options) {
        if (!str.equals(languageManager.getSelected())) {
            languageManager.setSelected(str);
            options.languageCode = str;
            this.minecraft.reloadResourcePacks();
            options.save();
        }
    }

    private static boolean lmb_build_33(String str, LanguageManager languageManager) {
        return str.equals(languageManager.getSelected());
    }

    private void lmb_build_32(Options options) {
        this.process97(new ChatOptionsScreen(this, options));
    }

    private static String lmb_build_31() {
        return "";
    }

    private void lmb_build_30(Options options) {
        this.process97(new KeyBindsScreen(this, options));
    }

    private static String lmb_build_29() {
        return "";
    }

    private static void lmb_build_28(Options options) {
        options.toggleSprint().set(false);
    }

    private static void lmb_build_27(Options options, int i) {
        options.toggleSprint().set(i == 1);
    }

    private static int lmb_build_26(Options options) {
        return options.toggleSprint().get() ? 1 : 0;
    }

    private static void lmb_build_25(Options options) {
        options.toggleCrouch().set(false);
    }

    private static void lmb_build_24(Options options, int i) {
        options.toggleCrouch().set(i == 1);
    }

    private static int lmb_build_23(Options options) {
        return options.toggleCrouch().get() ? 1 : 0;
    }

    private void lmb_build_22(Options options) {
        this.process97(new MouseSettingsScreen(this, options));
    }

    private static String lmb_build_21() {
        return "";
    }

    private static void lmb_build_20(Options options) {
        options.sensitivity().set(0.5);
    }

    private static String lmb_build_19(Options options) {
        return Math.round(options.sensitivity().get() * 200.0) + "%";
    }

    private static void lmb_build_18(Options options, Float f) {
        options.sensitivity().set(Math.round(f * 200.0F) / 200.0);
    }

    private static Float lmb_build_17(Options options) {
        return (float)options.sensitivity().get().doubleValue();
    }

    private void lmb_build_16(Options options) {
        this.process97(new SoundOptionsScreen(this, options));
    }

    private static String lmb_build_15() {
        return "";
    }

    private void lmb_build_14(Options options) {
        this.process97(new AccessibilityOptionsScreen(this, options));
    }

    private static String lmb_build_13() {
        return "";
    }

    private void lmb_build_12(Options options) {
        Screen obj = SodiumVideoScreenFactory.sodiumVideo(this);
        this.process97(obj != null ? obj : new VideoSettingsScreen(this, this.minecraft, options));
    }

    private static String lmb_build_11() {
        return "";
    }

    private static void lmb_build_10(Options options) {
        options.gamma().set(0.5);
    }

    private static String lmb_build_9(Options options) {
        return Math.round(options.gamma().get() * 100.0) + "%";
    }

    private static void lmb_build_8(Options options, Float f) {
        options.gamma().set(Math.round(f * 100.0F) / 100.0);
    }

    private static Float lmb_build_7(Options options) {
        return (float)options.gamma().get().doubleValue();
    }

    private static void lmb_build_6(Options options) {
        options.framerateLimit().set(120);
    }

    private static String lmb_build_5(Options options) {
        return options.framerateLimit().get() >= 260 ? "Без лимита" : String.valueOf(options.framerateLimit().get());
    }

    private static void lmb_build_4(Options options, Float f) {
        options.framerateLimit().set(Math.round(f * 25.0F) * 10 + 10);
    }

    private static Float lmb_build_3(Options options) {
        return (options.framerateLimit().get() - 10) / 250.0F;
    }

    private static String lmb_build_2(int i) {
        return i + "°";
    }

    private static String lmb_build_1(int i) {
        return i + " " + plural(i, "чанк", "чанка", "чанков");
    }

    private static String lmb_build_0(int i) {
        return i + " " + plural(i, "чанк", "чанка", "чанков");
    }

    private static void lmb_choice_2(OptionInstance optionInstance, Enum val) {
        optionInstance.set(val);
    }

    private static void lmb_choice_1(OptionInstance optionInstance, Enum[] enumArr, int i) {
        optionInstance.set(enumArr[i]);
    }

    private static int lmb_choice_0(Enum[] enumArr, OptionInstance optionInstance) {
        return Arrays.asList(enumArr).indexOf(optionInstance.get());
    }

    private static void lmb_percent_3(OptionInstance optionInstance, double d) {
        optionInstance.set(d);
    }

    private static String lmb_percent_2(OptionInstance optionInstance) {
        return (Double)optionInstance.get() <= 0.0 ? "Выкл" : Math.round((Double)optionInstance.get() * 100.0) + "%";
    }

    private static void lmb_percent_1(OptionInstance optionInstance, Float f) {
        optionInstance.set(Math.round(f * 100.0F) / 100.0);
    }

    private static Float lmb_percent_0(OptionInstance optionInstance) {
        return (float)((Double)optionInstance.get()).doubleValue();
    }

    private static void lmb_intSlider_3(OptionInstance optionInstance, int i) {
        optionInstance.set(i);
    }

    private static String lmb_intSlider_2(IntFunction intFunction, OptionInstance optionInstance) {
        return (String)intFunction.apply((Integer)optionInstance.get());
    }

    private static void lmb_intSlider_1(OptionInstance optionInstance, int i, int i2, Float f) {
        optionInstance.set(Math.round(i + f * (i2 - i)));
    }

    private static Float lmb_intSlider_0(OptionInstance optionInstance, int i, int i2) {
        return (float)((Integer)optionInstance.get() - i) / (i2 - i);
    }

    private static void lmb_toggle_0(OptionInstance optionInstance, boolean flag) {
        optionInstance.set(flag);
    }

    public static Runnable makeRunnable322(BaseMenuScreen.Scroll scroll) {
        return () -> { scroll.reset(); };
    }

    public static BooleanSupplier makeBooleanSupplier63(OptionInstance optionInstance) {
        return () -> (Boolean)optionInstance.get();
    }

    public static Consumer<Boolean> makeConsumer43(OptionInstance optionInstance) {
        return (_p0) -> { optionInstance.set((Boolean)_p0); };
    }

    public static Runnable makeRunnable323(OptionInstance optionInstance, boolean flag) {
        return () -> { ClientOptionsScreen.writeValue37(optionInstance, flag); };
    }

    public static Supplier<Float> makeStr2(OptionInstance optionInstance, int i, int i2) {
        return () -> ClientOptionsScreen.readValue69(optionInstance, i, i2);
    }

    public static Consumer<Float> makeConsumer44(OptionInstance optionInstance, int i, int i2) {
        return (_p0) -> { ClientOptionsScreen.writeValue38(optionInstance, i, i2, (Float)_p0); };
    }

    public static Supplier<String> makeSupplier34(IntFunction intFunction, OptionInstance optionInstance) {
        return () -> ClientOptionsScreen.readValue70(intFunction, optionInstance);
    }

    public static Runnable makeRunnable324(OptionInstance optionInstance, int i) {
        return () -> { ClientOptionsScreen.writeValue39(optionInstance, i); };
    }

    public static Supplier<Float> makeSupplier35(OptionInstance optionInstance) {
        return () -> ClientOptionsScreen.readValue71(optionInstance);
    }

    public static Consumer<Float> makeConsumer45(OptionInstance optionInstance) {
        return (_p0) -> { ClientOptionsScreen.writeValue41(optionInstance, (Float)_p0); };
    }

    public static Supplier<String> makeSupplier36(OptionInstance optionInstance) {
        return () -> ClientOptionsScreen.readValue72(optionInstance);
    }

    public static Runnable makeRunnable325(OptionInstance optionInstance, double d) {
        return () -> { ClientOptionsScreen.writeValue42(optionInstance, d); };
    }

    public static IntSupplier makeIntSupplier(Enum[] enumArr, OptionInstance optionInstance) {
        return () -> ClientOptionsScreen.readValue73(enumArr, optionInstance);
    }

    public static IntConsumer makeIntConsumer15(OptionInstance optionInstance, Enum[] enumArr) {
        return (_p0) -> { ClientOptionsScreen.writeValue43(optionInstance, enumArr, _p0); };
    }

    public static Runnable makeRunnable326(OptionInstance optionInstance, Enum val) {
        return () -> { ClientOptionsScreen.writeValue44(optionInstance, val); };
    }

    public static Function<Integer, List> makeFunction24(ClientOptionsScreen clientOptionsScreen) {
        return (_p0) -> ClientOptionsScreen.readValue74(clientOptionsScreen, ((Integer)_p0).intValue());
    }

    public static Supplier<Float> makeNull2(Options options) {
        return () -> ClientOptionsScreen.readValue78(options);
    }

    public static Consumer<Float> makeConsumer46(Options options) {
        return (_p0) -> { ClientOptionsScreen.writeValue46(options, (Float)_p0); };
    }

    public static Supplier<String> makeSupplier37(Options options) {
        return () -> ClientOptionsScreen.readValue79(options);
    }

    public static Runnable makeRunnable327(Options options) {
        return () -> { ClientOptionsScreen.writeValue47(options); };
    }

    public static Supplier<Float> makeNull3(Options options) {
        return () -> ClientOptionsScreen.readValue80(options);
    }

    public static Consumer<Float> makeConsumer47(Options options) {
        return (_p0) -> { ClientOptionsScreen.writeValue48(options, (Float)_p0); };
    }

    public static Supplier<String> makeSupplier38(Options options) {
        return () -> ClientOptionsScreen.readValue81(options);
    }

    public static Runnable makeRunnable328(Options options) {
        return () -> { ClientOptionsScreen.writeValue49(options); };
    }

    public static Runnable makeRunnable329(ClientOptionsScreen clientOptionsScreen, Options options) {
        return () -> { ClientOptionsScreen.writeValue50(clientOptionsScreen, options); };
    }

    public static Runnable makeRunnable330(ClientOptionsScreen clientOptionsScreen, Options options) {
        return () -> { ClientOptionsScreen.writeValue51(clientOptionsScreen, options); };
    }

    public static Runnable makeRunnable331(ClientOptionsScreen clientOptionsScreen, Options options) {
        return () -> { ClientOptionsScreen.writeValue52(clientOptionsScreen, options); };
    }

    public static Supplier<Float> makeNull4(Options options) {
        return () -> ClientOptionsScreen.readValue85(options);
    }

    public static Consumer<Float> makeConsumer48(Options options) {
        return (_p0) -> { ClientOptionsScreen.writeValue53(options, (Float)_p0); };
    }

    public static Supplier<String> makeSupplier39(Options options) {
        return () -> ClientOptionsScreen.readValue86(options);
    }

    public static Runnable makeRunnable332(Options options) {
        return () -> { ClientOptionsScreen.writeValue54(options); };
    }

    public static Runnable makeRunnable333(ClientOptionsScreen clientOptionsScreen, Options options) {
        return () -> { ClientOptionsScreen.writeValue55(clientOptionsScreen, options); };
    }

    public static IntSupplier makeIntSupplier2(Options options) {
        return () -> ClientOptionsScreen.readValue88(options);
    }

    public static IntConsumer makeIntConsumer16(Options options) {
        return (_p0) -> { ClientOptionsScreen.writeValue56(options, _p0); };
    }

    public static Runnable makeRunnable334(Options options) {
        return () -> { ClientOptionsScreen.writeValue57(options); };
    }

    public static IntSupplier makeIntSupplier3(Options options) {
        return () -> ClientOptionsScreen.readValue89(options);
    }

    public static IntConsumer makeIntConsumer17(Options options) {
        return (_p0) -> { ClientOptionsScreen.writeValue58(options, _p0); };
    }

    public static Runnable makeRunnable335(Options options) {
        return () -> { ClientOptionsScreen.writeValue59(options); };
    }

    public static Runnable makeRunnable336(ClientOptionsScreen clientOptionsScreen, Options options) {
        return () -> { ClientOptionsScreen.writeValue60(clientOptionsScreen, options); };
    }

    public static Runnable makeRunnable337(ClientOptionsScreen clientOptionsScreen, Options options) {
        return () -> { ClientOptionsScreen.writeValue61(clientOptionsScreen, options); };
    }

    public static BooleanSupplier makeBooleanSupplier64(String str, LanguageManager languageManager) {
        return () -> ClientOptionsScreen.readValue92(str, languageManager);
    }

    public static Runnable makeRunnable338(ClientOptionsScreen clientOptionsScreen, String str, LanguageManager languageManager, Options options) {
        return () -> { ClientOptionsScreen.writeValue62(clientOptionsScreen, str, languageManager, options); };
    }

    public static BooleanSupplier makeBooleanSupplier65(ClientOptionsScreen clientOptionsScreen, String str) {
        return () -> ClientOptionsScreen.readValue93(clientOptionsScreen, str);
    }

    public static Consumer<Boolean> makeConsumer49(ClientOptionsScreen clientOptionsScreen, Pack pack, String str) {
        return (_p0) -> { ClientOptionsScreen.writeValue63(clientOptionsScreen, pack, str, (Boolean)_p0); };
    }

    public static Runnable makeRunnable339(ClientOptionsScreen clientOptionsScreen) {
        return () -> { ClientOptionsScreen.writeValue64(clientOptionsScreen); };
    }

    public static BooleanSupplier makeNull5(Options options, PlayerModelPart playerModelPart) {
        return () -> ClientOptionsScreen.readValue95(options, playerModelPart);
    }

    public static Consumer<Boolean> makeConsumer50(Options options, PlayerModelPart playerModelPart) {
        return (_p0) -> { ClientOptionsScreen.writeValue65(options, playerModelPart, (Boolean)_p0); };
    }

    public static Runnable makeRunnable340(Options options, PlayerModelPart playerModelPart) {
        return () -> { ClientOptionsScreen.writeValue66(options, playerModelPart); };
    }

    public static IntSupplier makeIntSupplier4(int i, Options options) {
        return () -> ClientOptionsScreen.readValue96(i, options);
    }

    public static IntConsumer makeIntConsumer19(ClientOptionsScreen clientOptionsScreen, Options options) {
        return (_p0) -> { ClientOptionsScreen.writeValue67(clientOptionsScreen, options, _p0); };
    }

    public static Runnable makeRunnable341(ClientOptionsScreen clientOptionsScreen, Options options) {
        return () -> { ClientOptionsScreen.writeValue68(clientOptionsScreen, options); };
    }

    public static Runnable makeRunnable342(ClientOptionsScreen clientOptionsScreen) {
        return () -> { clientOptionsScreen.onClose(); };
    }

    public static Runnable makeRunnable343(ClientOptionsScreen clientOptionsScreen) {
        return () -> { ClientOptionsScreen.writeValue69(clientOptionsScreen); };
    }

    public static Predicate<String> makePredicate51(Set set) {
        return (_p0) -> ClientOptionsScreen.readValue99(set, (String)_p0);
    }

    public static Predicate<Pack> makePredicate52(String str) {
        return (_p0) -> ClientOptionsScreen.readValue100(str, (Pack)_p0);
    }

    public static Predicate<Pack> makePredicate53(String str) {
        return (_p0) -> ClientOptionsScreen.readValue101(str, (Pack)_p0);
    }

    public static Runnable makeRunnable344(ClientOptionsScreen clientOptionsScreen) {
        return () -> { ClientOptionsScreen.writeValue70(clientOptionsScreen); };
    }

    public static Runnable makeRunnable345(ClientOptionsScreen clientOptionsScreen) {
        return () -> { ClientOptionsScreen.writeValue64(clientOptionsScreen); };
    }

    public static Runnable makeRunnable346(ClientOptionsScreen clientOptionsScreen) {
        return () -> { ClientOptionsScreen.writeValue71(clientOptionsScreen); };
    }

    public static Runnable makeRunnable347(ClientOptionsScreen clientOptionsScreen) {
        return () -> { ClientOptionsScreen.writeValue64(clientOptionsScreen); };
    }

    public static Runnable makeRunnable348(ClientOptionsScreen clientOptionsScreen, String str) {
        return () -> { ClientOptionsScreen.writeValue72(clientOptionsScreen, str); };
    }

    public static Runnable makeRunnable349(ClientOptionsScreen clientOptionsScreen, String str) {
        return () -> { ClientOptionsScreen.writeValue73(clientOptionsScreen, str); };
    }

    public static Runnable makeRunnable350(ClientOptionsScreen clientOptionsScreen, String str) {
        return () -> { ClientOptionsScreen.writeValue74(clientOptionsScreen, str); };
    }

    public static Runnable makeRunnable351(ClientOptionsScreen clientOptionsScreen, String str) {
        return () -> { ClientOptionsScreen.writeValue75(clientOptionsScreen, str); };
    }

    public static Iterable makeIterable3(Stream stream) {
        return () -> stream.iterator();
    }

    public static Runnable makeRunnable352(ClientOptionsScreen clientOptionsScreen, int i) {
        return () -> { ClientOptionsScreen.writeValue76(clientOptionsScreen, i); };
    }

    public static Runnable makeRunnable353(ClientOptionsScreen clientOptionsScreen, ClientOptionsScreen.Row row, float f) {
        return () -> { ClientOptionsScreen.writeValue77(clientOptionsScreen, row, f); };
    }

    public static Runnable makeRunnable354(ClientOptionsScreen clientOptionsScreen, ClientOptionsScreen.Row row, boolean flag) {
        return () -> { ClientOptionsScreen.writeValue78(clientOptionsScreen, row, flag); };
    }

    public static Runnable makeRunnable355(ClientOptionsScreen clientOptionsScreen, ClientOptionsScreen.Row row, int i) {
        return () -> { ClientOptionsScreen.writeValue79(clientOptionsScreen, row, i); };
    }

    public static void writeValue36() {
        lmb_new_0();
    }

    public static void writeValue37(OptionInstance optionInstance, boolean flag) {
        lmb_toggle_0(optionInstance, flag);
    }

    public static Float readValue69(OptionInstance optionInstance, int i, int i2) {
        return lmb_intSlider_0(optionInstance, i, i2);
    }

    public static void writeValue38(OptionInstance optionInstance, int i, int i2, Float f) {
        lmb_intSlider_1(optionInstance, i, i2, f);
    }

    public static String readValue70(IntFunction intFunction, OptionInstance optionInstance) {
        return lmb_intSlider_2(intFunction, optionInstance);
    }

    public static void writeValue39(OptionInstance optionInstance, int i) {
        lmb_intSlider_3(optionInstance, i);
    }

    public static Float readValue71(OptionInstance optionInstance) {
        return lmb_percent_0(optionInstance);
    }

    public static void writeValue41(OptionInstance optionInstance, Float f) {
        lmb_percent_1(optionInstance, f);
    }

    public static String readValue72(OptionInstance optionInstance) {
        return lmb_percent_2(optionInstance);
    }

    public static void writeValue42(OptionInstance optionInstance, double d) {
        lmb_percent_3(optionInstance, d);
    }

    public static int readValue73(Enum[] enumArr, OptionInstance optionInstance) {
        return lmb_choice_0(enumArr, optionInstance);
    }

    public static void writeValue43(OptionInstance optionInstance, Enum[] enumArr, int i) {
        lmb_choice_1(optionInstance, enumArr, i);
    }

    public static void writeValue44(OptionInstance optionInstance, Enum val) {
        lmb_choice_2(optionInstance, val);
    }

    public static List readValue74(ClientOptionsScreen clientOptionsScreen, int i) {
        return clientOptionsScreen.build(i);
    }

    public static String readValue75(int i) {
        return lmb_build_0(i);
    }

    public static String readValue76(int i) {
        return lmb_build_1(i);
    }

    public static String readValue77(int i) {
        return lmb_build_2(i);
    }

    public static Float readValue78(Options options) {
        return lmb_build_3(options);
    }

    public static void writeValue46(Options options, Float f) {
        lmb_build_4(options, f);
    }

    public static String readValue79(Options options) {
        return lmb_build_5(options);
    }

    public static void writeValue47(Options options) {
        lmb_build_6(options);
    }

    public static Float readValue80(Options options) {
        return lmb_build_7(options);
    }

    public static void writeValue48(Options options, Float f) {
        lmb_build_8(options, f);
    }

    public static String readValue81(Options options) {
        return lmb_build_9(options);
    }

    public static void writeValue49(Options options) {
        lmb_build_10(options);
    }

    public static String readValue82() {
        return lmb_build_11();
    }

    public static void writeValue50(ClientOptionsScreen clientOptionsScreen, Options options) {
        clientOptionsScreen.lmb_build_12(options);
    }

    public static String readValue83() {
        return lmb_build_13();
    }

    public static void writeValue51(ClientOptionsScreen clientOptionsScreen, Options options) {
        clientOptionsScreen.lmb_build_14(options);
    }

    public static String readValue84() {
        return lmb_build_15();
    }

    public static void writeValue52(ClientOptionsScreen clientOptionsScreen, Options options) {
        clientOptionsScreen.lmb_build_16(options);
    }

    public static Float readValue85(Options options) {
        return lmb_build_17(options);
    }

    public static void writeValue53(Options options, Float f) {
        lmb_build_18(options, f);
    }

    public static String readValue86(Options options) {
        return lmb_build_19(options);
    }

    public static void writeValue54(Options options) {
        lmb_build_20(options);
    }

    public static String readValue87() {
        return lmb_build_21();
    }

    public static void writeValue55(ClientOptionsScreen clientOptionsScreen, Options options) {
        clientOptionsScreen.lmb_build_22(options);
    }

    public static int readValue88(Options options) {
        return lmb_build_23(options);
    }

    public static void writeValue56(Options options, int i) {
        lmb_build_24(options, i);
    }

    public static void writeValue57(Options options) {
        lmb_build_25(options);
    }

    public static int readValue89(Options options) {
        return lmb_build_26(options);
    }

    public static void writeValue58(Options options, int i) {
        lmb_build_27(options, i);
    }

    public static void writeValue59(Options options) {
        lmb_build_28(options);
    }

    public static String readValue90() {
        return lmb_build_29();
    }

    public static void writeValue60(ClientOptionsScreen clientOptionsScreen, Options options) {
        clientOptionsScreen.lmb_build_30(options);
    }

    public static String readValue91() {
        return lmb_build_31();
    }

    public static void writeValue61(ClientOptionsScreen clientOptionsScreen, Options options) {
        clientOptionsScreen.lmb_build_32(options);
    }

    public static boolean readValue92(String str, LanguageManager languageManager) {
        return lmb_build_33(str, languageManager);
    }

    public static void writeValue62(ClientOptionsScreen clientOptionsScreen, String str, LanguageManager languageManager, Options options) {
        clientOptionsScreen.lmb_build_34(str, languageManager, options);
    }

    public static boolean readValue93(ClientOptionsScreen clientOptionsScreen, String str) {
        return clientOptionsScreen.lmb_build_35(str);
    }

    public static void writeValue63(ClientOptionsScreen clientOptionsScreen, Pack pack, String str, Boolean flag) {
        clientOptionsScreen.lmb_build_36(pack, str, flag);
    }

    public static String readValue94() {
        return lmb_build_37();
    }

    public static void writeValue64(ClientOptionsScreen clientOptionsScreen) {
        clientOptionsScreen.save5();
    }

    public static boolean readValue95(Options options, PlayerModelPart playerModelPart) {
        return lmb_build_38(options, playerModelPart);
    }

    public static void writeValue65(Options options, PlayerModelPart playerModelPart, Boolean flag) {
        lmb_build_39(options, playerModelPart, flag);
    }

    public static void writeValue66(Options options, PlayerModelPart playerModelPart) {
        lmb_build_40(options, playerModelPart);
    }

    public static int readValue96(int i, Options options) {
        return lmb_guiScale_0(i, options);
    }

    public static void writeValue67(ClientOptionsScreen clientOptionsScreen, Options options, int i) {
        clientOptionsScreen.lmb_guiScale_1(options, i);
    }

    public static void writeValue68(ClientOptionsScreen clientOptionsScreen, Options options) {
        clientOptionsScreen.lmb_guiScale_2(options);
    }

    public static String readValue97(ModContainer modContainer) {
        return lmb_drawPanel_0(modContainer);
    }

    public static boolean readValue98(ClientOptionsScreen.Group group) {
        return lmb_drawPanel_1(group);
    }

    public static void writeValue69(ClientOptionsScreen clientOptionsScreen) {
        clientOptionsScreen.reset();
    }

    public static boolean readValue99(Set set, String str) {
        return lmb_refreshPacks_0(set, str);
    }

    public static boolean readValue100(String str, Pack pack) {
        return lmb_drawPacks_0(str, pack);
    }

    public static boolean readValue101(String str, Pack pack) {
        return lmb_drawPacks_1(str, pack);
    }

    public static void writeValue70(ClientOptionsScreen clientOptionsScreen) {
        clientOptionsScreen.process94();
    }

    public static void writeValue71(ClientOptionsScreen clientOptionsScreen) {
        clientOptionsScreen.lmb_drawPacks_2();
    }

    public static void writeValue72(ClientOptionsScreen clientOptionsScreen, String str) {
        clientOptionsScreen.lmb_column_0(str);
    }

    public static void writeValue73(ClientOptionsScreen clientOptionsScreen, String str) {
        clientOptionsScreen.lmb_column_1(str);
    }

    public static void writeValue74(ClientOptionsScreen clientOptionsScreen, String str) {
        clientOptionsScreen.lmb_column_2(str);
    }

    public static void writeValue75(ClientOptionsScreen clientOptionsScreen, String str) {
        clientOptionsScreen.lmb_column_3(str);
    }

    public static void writeValue76(ClientOptionsScreen clientOptionsScreen, int i) {
        clientOptionsScreen.lmb_drawTabs_0(i);
    }

    public static float[] readValue102(String str) {
        return lmb_drawContent_0(str);
    }

    public static void writeValue77(ClientOptionsScreen clientOptionsScreen, ClientOptionsScreen.Row row, float f) {
        clientOptionsScreen.lmb_drawRow_0(row, f);
    }

    public static void writeValue78(ClientOptionsScreen clientOptionsScreen, ClientOptionsScreen.Row row, boolean flag) {
        clientOptionsScreen.lmb_drawRow_1(row, flag);
    }

    public static void writeValue79(ClientOptionsScreen clientOptionsScreen, ClientOptionsScreen.Row row, int i) {
        clientOptionsScreen.lmb_drawRow_2(row, i);
    }

    public static boolean readValue103(ClientOptionsScreen.Row row) {
        return lmb_drawPanel_2(row);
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

    static {
        String[] obj = new String[]{
            "options.online",
            "options.skinCustomisation",
            "options.sounds",
            "options.video",
            "options.controls",
            "options.language",
            "options.chat",
            "options.resourcepack",
            "options.accessibility",
            "options.telemetry",
            "options.credits_and_attribution",
            "gui.done",
            "options.title"
        };
        Set set = Set.of(obj);
        tracked14 = set;
        String[] strings = new String[]{"Графика", "Звук", "Управление", "Язык", "Ресурспаки", "Слои скина"};
        labelArray38 = strings;
        String[] strings2 = new String[]{"monitor", "vol", "key", "globe", "pack", "user"};
        labelArray39 = strings2;
    }

    public record Group(String title, List<ClientOptionsScreen.Row> rows, String section, int tab) {
        public Group(String str, List list) {
            this(str, list, null, -1);
        }

        public float lead() {
            return this.section == null ? 0.0F : 46.0F;
        }

        public float height() {
            float obj = this.lead() + 24.0F + 2.0F;

            for (ClientOptionsScreen.Row row : this.rows) {
                obj += row.height();
            }

            return obj;
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, ClientOptionsScreen.Group.class, "title;rows;section;tab", "1:title\n1:rows\n1:section\n1:tab");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, ClientOptionsScreen.Group.class, "title;rows;section;tab", "1:title\n1:rows\n1:section\n1:tab");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, ClientOptionsScreen.Group.class, "title;rows;section;tab", "1:title\n1:rows\n1:section\n1:tab");
        }
    }

    public enum Kind {
        SLIDER,
        TOGGLE,
        SEGMENTED,
        ACTION,
        CHECK;

        private static ClientOptionsScreen.Kind[] $values() {
            return new ClientOptionsScreen.Kind[]{SLIDER, TOGGLE, SEGMENTED, ACTION, CHECK};
        }
    }

    public record Row(
        ClientOptionsScreen.Kind kind,
        String label,
        String hint,
        Supplier<Float> amount,
        Consumer<Float> setAmount,
        Supplier<String> value,
        BooleanSupplier on,
        Consumer<Boolean> setOn,
        String[] options,
        IntSupplier choice,
        IntConsumer choose,
        Runnable action,
        Runnable reset
    ) {
        public float height() {
            float obj = this.hint != null && !this.hint.isEmpty() ? 32.0F : 16.0F;

            float f = switch (this.kind) {
                case TOGGLE -> 20.0F;
                case SEGMENTED -> 32.0F;
                case ACTION, CHECK -> 24.0F;
                default -> 24.0F;
            };
            return Math.max(obj, f) + 24.0F;
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                ClientOptionsScreen.Row.class,
                "kind;label;hint;amount;setAmount;value;on;setOn;options;choice;choose;action;reset",
                "1:kind\n1:label\n1:hint\n1:amount\n1:setAmount\n1:value\n1:on\n1:setOn\n1:options\n1:choice\n1:choose\n1:action\n1:reset"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                ClientOptionsScreen.Row.class,
                "kind;label;hint;amount;setAmount;value;on;setOn;options;choice;choose;action;reset",
                "1:kind\n1:label\n1:hint\n1:amount\n1:setAmount\n1:value\n1:on\n1:setOn\n1:options\n1:choice\n1:choose\n1:action\n1:reset"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                ClientOptionsScreen.Row.class,
                "kind;label;hint;amount;setAmount;value;on;setOn;options;choice;choose;action;reset",
                "1:kind\n1:label\n1:hint\n1:amount\n1:setAmount\n1:value\n1:on\n1:setOn\n1:options\n1:choice\n1:choose\n1:action\n1:reset"
            );
        }
    }
}
