package ru.veylance.client.module.misc;
import ru.veylance.client.util.AncientBotController;
import ru.veylance.client.util.BackgroundModule;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.ContainerLocationTracker;
import ru.veylance.client.util.FireResistanceController;
import ru.veylance.client.gui.FontRenderer;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.module.StringSetting;
import ru.veylance.client.gui.WidgetDrawing;
import ru.veylance.client.gui.WorldBoxRenderer;

import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AncientBotModule extends ClientModule implements HudElement, BackgroundModule {
    private static final Object state245;
    private static final int count589 = -1278772662;
    private static final int count590 = -1276098488;
    private static final String label317 = "tier white";
    private static final int count591 = 64;
    private static final int count592 = 16;
    private static final int count593 = 1;
    private static final int count594 = 14;
    private static final int count595 = 24;
    private static final int count596 = 15;
    private final StringSetting stash_clan_homeSetting;
    private final StringSetting nether_homeSetting;
    private final StringSetting loot_containerSetting;
    private final StringSetting supply_containerSetting;
    private final SliderSetting elytra_thresholdSetting;
    private final SliderSetting fire_stockSetting;
    private final SliderSetting flight_speedSetting;
    private final BooleanSetting showhudSetting;
    private final BooleanSetting show_targetSetting;
    private final BooleanSetting show_chestsSetting;
    private final ContainerLocationTracker containerLocationTracker1;
    private final AncientBotController ancientBotController1;
    private String label318;

    public AncientBotModule() {
        super("ancientbot", "AncientBot", ModuleCategory.MISC, "hud-box", 0.0F, false);
        this.stash_clan_homeSetting = (StringSetting)this.addSetting(new StringSetting("stash_clan_home", "Клан хом склада", "stash"));
        this.nether_homeSetting = (StringSetting)this.addSetting(new StringSetting("nether_home", "Хом в аду", "ancient"));
        this.loot_containerSetting = (StringSetting)this.addSetting(new StringSetting("loot_container", "Табличка склада (обломки)", "debris"));
        this.supply_containerSetting = (StringSetting)this.addSetting(new StringSetting("supply_container", "Табличка снабжения", "priv"));
        this.elytra_thresholdSetting = (SliderSetting)this.addSetting(
            new SliderSetting("elytra_threshold", "Менять элитры при прочности", 10, 400, 10, 200, "")
        );
        this.fire_stockSetting = (SliderSetting)this.addSetting(new SliderSetting("fire_stock", "Зелий огнестойкости с собой", 1, 9, 1, 3, ""));
        this.flight_speedSetting = (SliderSetting)this.addSetting(new SliderSetting("flight_speed", "Скорость полёта", 1, 43, 1, 43, "", 10));
        this.showhudSetting = (BooleanSetting)this.addSetting(new BooleanSetting("showhud", "Информация на экране", true));
        this.show_targetSetting = (BooleanSetting)this.addSetting(new BooleanSetting("show_target", "Подсвечивать цель", true));
        this.show_chestsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("show_chests", "Сундуки с табличками", true));
        this.containerLocationTracker1 = new ContainerLocationTracker();
        Consumer consumer = resolveConsumer34(this);
        this.ancientBotController1 = new AncientBotController(consumer);
        this.label318 = "";
        StringSetting stash_clan_homeSetting = this.stash_clan_homeSetting;
        BooleanSupplier booleanSupplier = resolveBooleanSupplier49();
        stash_clan_homeSetting.setVisibility(booleanSupplier);
        StringSetting nether_homeSetting = this.nether_homeSetting;
        BooleanSupplier booleanSupplier2 = resolveBooleanSupplier39();
        nether_homeSetting.setVisibility(booleanSupplier2);
        StringSetting loot_containerSetting = this.loot_containerSetting;
        BooleanSupplier booleanSupplier3 = resolveBooleanSupplier28();
        loot_containerSetting.setVisibility(booleanSupplier3);
        StringSetting supply_containerSetting = this.supply_containerSetting;
        BooleanSupplier booleanSupplier4 = resolveBooleanSupplier38();
        supply_containerSetting.setVisibility(booleanSupplier4);
    }

    @Override
    protected void onEnable() {
        Object instance = this;
        Minecraft minecraft = Minecraft.getInstance();
        ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
        if (instance2 != null) {
            Class<AutoWardenModule> obj = AutoWardenModule.class;
            AutoWardenModule autoWardenModule = (AutoWardenModule)instance2.getByClass(obj);
            Class<AutoGlowstoneModule> clazz = AutoGlowstoneModule.class;
            AutoGlowstoneModule autoGlowstoneModule = (AutoGlowstoneModule)instance2.getByClass(clazz);
            if (autoWardenModule != null && autoWardenModule.isEnabled()) {
                autoWardenModule.setEnabled(false);
            }

            if (autoGlowstoneModule != null && autoGlowstoneModule.isEnabled()) {
                autoGlowstoneModule.setEnabled(false);
            }
        }

        ((AncientBotModule)instance).label318 = "";
        AncientBotController.execStep743(((AncientBotModule)instance).ancientBotController1, minecraft);
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    public void before_tick(Minecraft mc) {
        before_tickImpl(this, mc);
    }

    public void after_tick(Minecraft mc) {
        after_tickImpl(this, mc);
    }

    public Vec3 movement(Minecraft var1_arg, Vec3 var2_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = var2_arg;
        if (((AncientBotModule)instance).isEnabled() && ((Minecraft)obj).player != null && ((Minecraft)obj).player.isAlive()) {
            AncientBotController obj3 = ((AncientBotModule)instance).ancientBotController1;
            LocalPlayer player = ((Minecraft)obj).player;
            Object flight_speedValue = ((AncientBotModule)instance).flight_speedSetting.getValue();
            double d = ((Integer)flight_speedValue).intValue() / 10.0;
            return (Vec3)(AncientBotController.resolveObject418(obj3, player, obj2, d));
        } else {
            return (Vec3)(obj2);
        }
        }

    public void packet_applied(Minecraft var1_arg, Packet var2_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = var2_arg;
        if (((AncientBotModule)instance).isEnabled() && ((Minecraft)obj).player != null && ((Minecraft)obj).level != null) {
            AncientBotController.execStep228(((AncientBotModule)instance).ancientBotController1, obj, obj2);
        }
        }

    public void block_changed(BlockPos pos, BlockState state) {
        block_changedImpl(this, pos, state);
    }

    public void frame(Minecraft mc) {
        frameImpl(this, mc);
    }

    public static boolean keeps_digging(Minecraft var0_arg) {
        Object obj = var0_arg;
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        AncientBotModule ancientBotModule;
        if (instance == null) {
            ancientBotModule = null;
        } else {
            ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
            Class<AncientBotModule> clazz = AncientBotModule.class;
            ancientBotModule = (AncientBotModule)instance2.getByClass(clazz);
        }

        return ancientBotModule != null && ancientBotModule.isEnabled() && ((Minecraft)obj).player != null && AncientBotController.diggingImpl(ancientBotModule.ancientBotController1, obj);
        }

    public static void onExplosion(ClientboundExplodePacket var0_arg) {
        Object obj = var0_arg;
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        AncientBotModule ancientBotModule;
        if (instance == null) {
            ancientBotModule = null;
        } else {
            ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
            Class<AncientBotModule> clazz = AncientBotModule.class;
            ancientBotModule = (AncientBotModule)instance2.getByClass(clazz);
        }

        if (ancientBotModule != null && ancientBotModule.isEnabled()) {
            AncientBotController.explosionImpl(ancientBotModule.ancientBotController1, obj);
        }
        }

    public static void onChat(String str) {
        onChatImpl(str);
    }

    @Override
    public void toBackground() {
        Object instance = this;
        AncientBotController ancientBotController = ((AncientBotModule)instance).ancientBotController1;
        Minecraft minecraft = Minecraft.getInstance();
        AncientBotController.execStep647(ancientBotController, minecraft);
        }

    @Override
    public void beforeParkedTick(Minecraft var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        frameImpl(instance, obj);
        before_tickImpl(instance, obj);
        }

    @Override
    public void afterParkedTick(Minecraft var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        after_tickImpl(instance, obj);
        }

    @Override
    public void parkedPacket(Minecraft var1_arg, Packet var2_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = var2_arg;
        if (((AncientBotModule)instance).isEnabled()) {
            boolean obj3 = obj2 instanceof ClientboundExplodePacket;
            if (obj3) {
                ClientboundExplodePacket obj4 = (ClientboundExplodePacket)obj2;
                AncientBotController.explosionImpl(((AncientBotModule)instance).ancientBotController1, obj4);
            }
        }
        }

    @Override
    public void parkedChat(Minecraft var1_arg, String var2_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = var2_arg;
        if (((AncientBotModule)instance).isEnabled()) {
            AncientBotController.chatImpl(((AncientBotModule)instance).ancientBotController1, obj2);
        }
        }

    @Override
    public boolean opensContainer() {
        Object instance = this;
        return ((AncientBotModule)instance).isEnabled() && AncientBotController.runStep216(((AncientBotModule)instance).ancientBotController1);
        }

    public void submit(LevelRenderContext levelRenderContext) {
        submitImpl(this, levelRenderContext);
    }

    private void stop(String str) {
        stopImpl(this, str);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        extractRenderStateImpl(this, graphics, deltaTracker);
    }

    private static boolean lmb_new_3() {
        return true;
        }

    private static boolean lmb_new_2() {
        return true;
        }

    private static boolean lmb_new_1() {
        return true;
        }

    private static boolean lmb_new_0() {
        return true;
        }

    private static Consumer<String> resolveConsumer34(AncientBotModule ancientBotModule) {
        return makeReturn445(ancientBotModule);
    }

    private static BooleanSupplier resolveBooleanSupplier49() {
        return ((BooleanSupplier)(() -> AncientBotModule.readValue870()));
    }

    private static BooleanSupplier resolveBooleanSupplier39() {
        return ((BooleanSupplier)(() -> AncientBotModule.readValue871()));
    }

    private static BooleanSupplier resolveBooleanSupplier28() {
        return ((BooleanSupplier)(() -> AncientBotModule.readValue872()));
    }

    private static BooleanSupplier resolveBooleanSupplier38() {
        return ((BooleanSupplier)(() -> AncientBotModule.readValue873()));
    }

    private static IntPredicate resolveIntPredicate7() {
        return ((IntPredicate)((_p0) -> Character.isWhitespace(_p0)));
    }

    public static void after_tickImpl(Object obj, Object obj2) {
        if (((AncientBotModule)obj).isEnabled() && ((Minecraft)obj2).player != null && ((Minecraft)obj2).level != null) {
            AncientBotController.execStep257(((AncientBotModule)obj).ancientBotController1, obj2);
            Object show_chestsValue = ((AncientBotModule)obj).show_chestsSetting.getValue();
            if ((Boolean)show_chestsValue) {
                ContainerLocationTracker.updateImpl(((AncientBotModule)obj).containerLocationTracker1, obj2);
            }
        }
    }

    public static void before_tickImpl(Object instance, Object obj) {
        if (((AncientBotModule)instance).isEnabled() && ((Minecraft)obj).player != null && ((Minecraft)obj).level != null) {
            Object obj2 = resolveObject505(instance);
            if (obj2 != null) {
                AncientBotController obj3 = ((AncientBotModule)instance).ancientBotController1;
                Object flight_speedValue = ((AncientBotModule)instance).flight_speedSetting.getValue();
                double d = ((Integer)flight_speedValue).intValue() / 10.0;
                AncientBotController.execStep545(obj3, d);
                AncientBotController.execStep880(((AncientBotModule)instance).ancientBotController1, obj, obj2);
                if (((AncientBotModule)instance).isEnabled()) {
                    String obj4 = ((String)AncientBotController.statusImpl(((AncientBotModule)instance).ancientBotController1)).replaceAll("[0-9]+", "#");
                    String str = ((AncientBotModule)instance).label318;
                    if (!obj4.equals(str)) {
                        ((AncientBotModule)instance).label318 = obj4;
                        Vec3 vec = ((Minecraft)obj).player.position();
                        Object obj5 = state245;
                        Object[] args = new Object[4];
                        Object statusResult = AncientBotController.statusImpl(((AncientBotModule)instance).ancientBotController1);
                        args[0] = statusResult;
                        Long l = Math.round(vec.x);
                        args[1] = l;
                        Long l2 = Math.round(vec.y);
                        args[2] = l2;
                        Long l3 = Math.round(vec.z);
                        args[3] = l3;
                        ((Logger)obj5).info("Статус: {} (позиция {} {} {})", args);
                    }
                }
            }
        }
    }

    public static void block_changedImpl(Object instance, Object obj, Object obj2) {
        if (((AncientBotModule)instance).isEnabled()) {
            AncientBotController.execStep153(((AncientBotModule)instance).ancientBotController1, obj, obj2);
        }
    }

    public static void extractRenderStateImpl(Object instance, Object obj, Object obj2) {
        Minecraft minecraft = Minecraft.getInstance();
        if (((AncientBotModule)instance).isEnabled()) {
            Object showhudValue = ((AncientBotModule)instance).showhudSetting.getValue();
            if ((Boolean)showhudValue && minecraft.player != null && minecraft.level != null && !minecraft.gui.hud.isHidden()) {
                LocalPlayer player = minecraft.player;
                int i = AncientBotController.computeIndex108(player);
                int i2 = AncientBotController.computeIndex105(player);
                String str;
                if (i2 < 0) {
                    str = "бесконечно";
                } else if (i2 == 0) {
                    str = "нет";
                } else {
                    int obj3 = i2 / 60;
                    Locale root = Locale.ROOT;
                    Object[] args = new Object[1];
                    Integer i3 = i2 % 60;
                    args[0] = i3;
                    String str2 = String.format(root, "%02d", args);
                    str = (obj3 + ":" + str2);
                }

                Object obj4 = AncientBotController.resolveObject464(((AncientBotModule)instance).ancientBotController1);
                FontRenderer.Face face = WidgetDrawing.face24;
                float f = 10.0F;
                int i4 = WidgetDrawing.accent();
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face, "AncientBot", 6.0F, f, 10.0F, i4);
                FontRenderer.Face face2 = WidgetDrawing.face23;
                Object statusResult = AncientBotController.statusImpl(((AncientBotModule)instance).ancientBotController1);
                int i5 = 22;
                float f2 = i5;
                int i6 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face2, (String)statusResult, 6.0F, f2, 10.0F, i6);
                FontRenderer.Face face3 = WidgetDrawing.face23;
                int i7 = AncientBotController.debris(player);
                String str3 = ("Обломки: " + i7 + " / 64");
                int i8 = i5 + 12;
                float f3 = i8;
                int i9 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face3, str3, 6.0F, f3, 10.0F, i9);
                FontRenderer.Face face4 = WidgetDrawing.face23;
                int i10 = AncientBotController.tnt(player, "tier white");
                int i11 = AncientBotController.computeIndex106(player);
                Object obj5;
                if (i < 0) {
                    obj5 = "нет";
                } else {
                    obj5 = i;
                }

                String obj6 = String.valueOf(obj5);
                String str4 = ("TNT: " + i10 + " · огниво: " + i11 + " · кирка: " + obj6);
                int i12 = i8 + 12;
                float f4 = i12;
                int i13 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face4, str4, 6.0F, f4, 10.0F, i13);
                FontRenderer.Face face5 = WidgetDrawing.face23;
                int i14 = AncientBotController.computeIndex104(player);
                Object elytra_thresholdValue = ((AncientBotModule)instance).elytra_thresholdSetting.getValue();
                String str5 = String.valueOf(elytra_thresholdValue);
                String str6 = ("Элитры: " + i14 + " (меняю при " + str5 + ")");
                int i15 = i12 + 12;
                float f5 = i15;
                int i16 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face5, str6, 6.0F, f5, 10.0F, i16);
                FontRenderer.Face face6 = WidgetDrawing.face23;
                int i17 = AncientBotController.runStep37(((AncientBotModule)instance).ancientBotController1);
                int i18 = AncientBotController.runStep146(((AncientBotModule)instance).ancientBotController1);
                int i19 = AncientBotController.runStep62(((AncientBotModule)instance).ancientBotController1);
                String str7 = ("Добыто: " + i17 + " · взрывов: " + i18 + " · сдано: " + i19);
                int i20 = i15 + 12;
                float f6 = i20;
                int i21 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face6, str7, 6.0F, f6, 10.0F, i21);
                FontRenderer.Face face7 = WidgetDrawing.face23;
                int i22 = AncientBotController.runStep163(((AncientBotModule)instance).ancientBotController1, minecraft);
                int i23 = AncientBotController.runStep209(((AncientBotModule)instance).ancientBotController1);
                String str8 = ("Настоящих обломков рядом: " + i22 + " (видно " + i23 + ")");
                int i24 = i20 + 12;
                float f7 = i24;
                int i25 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face7, str8, 6.0F, f7, 10.0F, i25);
                FontRenderer.Face face8 = WidgetDrawing.face23;
                if (((String)obj4).isEmpty()) {
                    obj4 = "—";
                }

                String obj7 = ("Последний взрыв: " + obj4);
                int i26 = i24 + 12;
                float f8 = i26;
                int i27 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face8, obj7, 6.0F, f8, 10.0F, i27);
                double d = AncientBotController.runStep106(((AncientBotModule)instance).ancientBotController1);
                FontRenderer.Face face9 = WidgetDrawing.face23;
                int i28 = d != 0.0 ? (!Double.isNaN(d) && !Double.isNaN(0.0) ? Double.compare(d, 0.0) : 1) : 0;
                String str9;
                if (i28 <= 0) {
                    str9 = "Воронка: ещё не мерил";
                } else {
                    Locale root2 = Locale.ROOT;
                    Object[] args2 = new Object[1];
                    Double d2 = d;
                    args2[0] = d2;
                    String str10 = String.format(root2, "%.1f", args2);
                    double d3 = 2.0 * d;
                    long l = Math.round(Math.max(14.0, d3));
                    double d4 = d + 5.0;
                    long l2 = Math.round(Math.max(15.0, d4));
                    str9 = ("Воронка до " + str10 + " · между TNT " + l + " · отход " + l2);
                }

                int obj8 = i26 + 12;
                float f9 = obj8;
                int i29 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face9, str9, 6.0F, f9, 10.0F, i29);
                FontRenderer.Face face10 = WidgetDrawing.face23;
                int i30 = FireResistanceController.potions(player);
                String str11 = ("Огнестойкость: " + str + " · зелий " + i30);
                int i31 = obj8 + 12;
                float f10 = i31;
                int i32 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face10, str11, 6.0F, f10, 10.0F, i32);
                FontRenderer.Face face11 = WidgetDrawing.face23;
                boolean flag = AncientBotController.runStep354(((AncientBotModule)instance).ancientBotController1);
                String str12;
                if (flag) {
                    str12 = "активен";
                } else {
                    str12 = "—";
                }

                String obj9 = ("Модификатор полёта: " + str12);
                float f11 = i31 + 12;
                int i33 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face11, obj9, 6.0F, f11, 10.0F, i33);
                return;
            }
        }
    }

    public static void frameImpl(Object instance, Object obj) {
        if (((AncientBotModule)instance).isEnabled() && ((Minecraft)obj).player != null && ((Minecraft)obj).player.isAlive()) {
            AncientBotController.execStep657(((AncientBotModule)instance).ancientBotController1, obj);
        }
    }

    public static void onChatImpl(Object obj) {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<AncientBotModule> clazz = AncientBotModule.class;
        AncientBotModule ancientBotModule = (AncientBotModule)instance.getByClass(clazz);
        if (ancientBotModule != null && ancientBotModule.isEnabled()) {
            AncientBotController.chatImpl(ancientBotModule.ancientBotController1, obj);
        }
    }

    public static void onDisableImpl(Object instance) {
        AncientBotController obj = ((AncientBotModule)instance).ancientBotController1;
        Minecraft minecraft = Minecraft.getInstance();
        AncientBotController.execStep446(obj, minecraft);
        ContainerLocationTracker.clearImpl(((AncientBotModule)instance).containerLocationTracker1);
    }

    public static void stopImpl(Object instance, Object obj) {
        Minecraft minecraft = Minecraft.getInstance();
        Object obj2 = state245;
        Object statusResult = AncientBotController.statusImpl(((AncientBotModule)instance).ancientBotController1);
        ((Logger)obj2).info("Остановлен: {} (статус: {})", obj, statusResult);
        if (minecraft.player != null) {
            LocalPlayer player = minecraft.player;
            MutableComponent component = Component.literal(("AncientBot: " + obj));
            player.sendOverlayMessage(component);
        }

        ((AncientBotModule)instance).setEnabled(false);
    }

    public static void submitImpl(Object instance, Object obj) {
        if (((AncientBotModule)instance).isEnabled() && Minecraft.getInstance().level != null) {
            Object show_chestsValue = ((AncientBotModule)instance).show_chestsSetting.getValue();
            if ((Boolean)show_chestsValue) {
                ContainerLocationTracker.renderImpl(((AncientBotModule)instance).containerLocationTracker1, obj);
            }

            Object show_targetValue = ((AncientBotModule)instance).show_targetSetting.getValue();
            if ((Boolean)show_targetValue) {
                Object targetResult = AncientBotController.targetImpl(((AncientBotModule)instance).ancientBotController1);
                if (targetResult != null) {
                    AABB obj2 = new AABB((BlockPos)targetResult).inflate(0.005);
                    boolean flag = AncientBotController.runStep32(((AncientBotModule)instance).ancientBotController1);
                    int i;
                    if (flag) {
                        i = -1278772662;
                    } else {
                        i = -1276098488;
                    }

                    WorldBoxRenderer.submit((LevelRenderContext)obj, obj2, i, 1.5F, 0.12F);
                }
            }
        }
    }

    public static Object resolveObject505(Object obj) {
        Object stash_clan_homeValue = ((AncientBotModule)obj).stash_clan_homeSetting.getValue();
        String str = ((String)stash_clan_homeValue).strip();
        Object nether_homeValue = ((AncientBotModule)obj).nether_homeSetting.getValue();
        String str2 = ((String)nether_homeValue).strip();
        Object loot_containerValue = ((AncientBotModule)obj).loot_containerSetting.getValue();
        String str3 = ((String)loot_containerValue).strip();
        Locale root = Locale.ROOT;
        String str4 = str3.toLowerCase(root);
        Object supply_containerValue = ((AncientBotModule)obj).supply_containerSetting.getValue();
        String str5 = ((String)supply_containerValue).strip();
        Locale root2 = Locale.ROOT;
        String str6 = str5.toLowerCase(root2);
        if (!evalCheck5(str)) {
            stopImpl(obj, "Укажи имя клан хома склада без /clan home и пробелов");
            return null;
        } else if (!evalCheck5(str2)) {
            stopImpl(obj, "Укажи имя хома в аду без /home и пробелов");
            return null;
        } else if (!str4.isEmpty() && !str6.isEmpty() && !str4.equals(str6)) {
            Object elytra_thresholdValue = ((AncientBotModule)obj).elytra_thresholdSetting.getValue();
            int i = (Integer)elytra_thresholdValue;
            Object fire_stockValue = ((AncientBotModule)obj).fire_stockSetting.getValue();
            int i2 = (Integer)fire_stockValue;
            return new AncientBotController.Settings(str, str2, str4, str6, "tier white", 64, 16, 1, i, i2, 14, 24, 15);
        } else {
            stopImpl(obj, "Укажи разные таблички для склада и для снабжения");
            return null;
        }
    }

    public static boolean evalCheck5(Object obj) {
        if (((String)obj).isEmpty()) {
            return false;
        }

        IntStream obj2 = ((String)obj).chars();
        IntPredicate intPredicate = resolveIntPredicate7();
        return !obj2.noneMatch(intPredicate) ? false : !((String)obj).contains("/");
    }

    public static Consumer<String> makeReturn445(AncientBotModule ancientBotModule) {
        return (_p0) -> { AncientBotModule.writeValue545(ancientBotModule, (String)_p0); };
    }

    public static void writeValue545(AncientBotModule ancientBotModule, String str) {
        ancientBotModule.stop(str);
    }

    public static boolean readValue870() {
        return lmb_new_0();
    }

    public static boolean readValue871() {
        return lmb_new_1();
    }

    public static boolean readValue872() {
        return lmb_new_2();
    }

    public static boolean readValue873() {
        return lmb_new_3();
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/ancient-bot");
        state245 = logger;
    }

}
