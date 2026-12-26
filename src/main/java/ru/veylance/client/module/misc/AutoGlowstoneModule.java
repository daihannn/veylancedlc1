package ru.veylance.client.module.misc;
import ru.veylance.client.util.AutoGlowstoneController;
import ru.veylance.client.util.BackgroundModule;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.ContainerLocationTracker;
import ru.veylance.client.gui.FontRenderer;
import ru.veylance.client.util.GlowstoneInventory;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AutoGlowstoneModule extends ClientModule implements HudElement, BackgroundModule {
    private static final Object state260;
    private static final int count664 = -1276070828;
    private final StringSetting stash_clan_homeSetting;
    private final StringSetting nether_homeSetting;
    private final StringSetting loot_containerSetting;
    private final StringSetting supply_containerSetting;
    private final SliderSetting deposit_stacksSetting;
    private final SliderSetting elytra_thresholdSetting;
    private final SliderSetting fire_stockSetting;
    private final SliderSetting flight_speedSetting;
    private final BooleanSetting showhudSetting;
    private final BooleanSetting show_targetSetting;
    private final BooleanSetting show_chestsSetting;
    private final ContainerLocationTracker containerLocationTracker2;
    private final AutoGlowstoneController autoGlowstoneController1;
    private String label324;

    public AutoGlowstoneModule() {
        super("autoglowstone", "AutoGlowstone", ModuleCategory.MISC, "hud-box", 0.0F, false);
        this.stash_clan_homeSetting = (StringSetting)this.addSetting(new StringSetting("stash_clan_home", "Клан хом склада", "stash"));
        this.nether_homeSetting = (StringSetting)this.addSetting(new StringSetting("nether_home", "Хом в аду", "ad"));
        this.loot_containerSetting = (StringSetting)this.addSetting(new StringSetting("loot_container", "Табличка склада (пыль)", "glow"));
        this.supply_containerSetting = (StringSetting)this.addSetting(new StringSetting("supply_container", "Табличка снабжения", "priv"));
        this.deposit_stacksSetting = (SliderSetting)this.addSetting(new SliderSetting("deposit_stacks", "Сдавать от, стаков", 1, 27, 1, 4, ""));
        this.elytra_thresholdSetting = (SliderSetting)this.addSetting(
            new SliderSetting("elytra_threshold", "Менять элитры при прочности", 10, 400, 10, 200, "")
        );
        this.fire_stockSetting = (SliderSetting)this.addSetting(new SliderSetting("fire_stock", "Зелий огнестойкости с собой", 1, 9, 1, 3, ""));
        this.flight_speedSetting = (SliderSetting)this.addSetting(new SliderSetting("flight_speed", "Скорость полёта", 1, 43, 1, 43, "", 10));
        this.showhudSetting = (BooleanSetting)this.addSetting(new BooleanSetting("showhud", "Информация на экране", true));
        this.show_targetSetting = (BooleanSetting)this.addSetting(new BooleanSetting("show_target", "Подсвечивать цель", true));
        this.show_chestsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("show_chests", "Сундуки с табличками", true));
        this.containerLocationTracker2 = new ContainerLocationTracker();
        Consumer consumer = resolveConsumer2(this);
        this.autoGlowstoneController1 = new AutoGlowstoneController(consumer);
        this.label324 = "";
        StringSetting stash_clan_homeSetting = this.stash_clan_homeSetting;
        BooleanSupplier booleanSupplier = resolveBooleanSupplier35();
        stash_clan_homeSetting.setVisibility(booleanSupplier);
        StringSetting nether_homeSetting = this.nether_homeSetting;
        BooleanSupplier booleanSupplier2 = resolveBooleanSupplier69();
        nether_homeSetting.setVisibility(booleanSupplier2);
        StringSetting loot_containerSetting = this.loot_containerSetting;
        BooleanSupplier booleanSupplier3 = resolveBooleanSupplier3();
        loot_containerSetting.setVisibility(booleanSupplier3);
        StringSetting supply_containerSetting = this.supply_containerSetting;
        BooleanSupplier booleanSupplier4 = resolveBooleanSupplier47();
        supply_containerSetting.setVisibility(booleanSupplier4);
    }

    @Override
    protected void onEnable() {
        Object instance = this;
        Minecraft minecraft = Minecraft.getInstance();
        ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
        AutoWardenModule autoWardenModule;
        if (instance2 == null) {
            autoWardenModule = null;
        } else {
            Class<AutoWardenModule> obj = AutoWardenModule.class;
            autoWardenModule = (AutoWardenModule)instance2.getByClass(obj);
        }

        if (autoWardenModule != null && autoWardenModule.isEnabled()) {
            autoWardenModule.setEnabled(false);
        }

        AncientBotModule obj2;
        if (instance2 == null) {
            obj2 = null;
        } else {
            Class<AncientBotModule> obj3 = AncientBotModule.class;
            obj2 = (AncientBotModule)instance2.getByClass(obj3);
        }

        if (obj2 != null && obj2.isEnabled()) {
            obj2.setEnabled(false);
        }

        ((AutoGlowstoneModule)instance).label324 = "";
        AutoGlowstoneController.execStep929(((AutoGlowstoneModule)instance).autoGlowstoneController1, minecraft);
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
        if (((AutoGlowstoneModule)instance).isEnabled() && ((Minecraft)obj).player != null && ((Minecraft)obj).player.isAlive()) {
            AutoGlowstoneController obj3 = ((AutoGlowstoneModule)instance).autoGlowstoneController1;
            LocalPlayer player = ((Minecraft)obj).player;
            Object flight_speedValue = ((AutoGlowstoneModule)instance).flight_speedSetting.getValue();
            double d = ((Integer)flight_speedValue).intValue() / 10.0;
            return (Vec3)(AutoGlowstoneController.resolveObject229(obj3, player, obj2, d));
        } else {
            return (Vec3)(obj2);
        }
        }

    public void packet_applied(Minecraft var1_arg, Packet var2_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = var2_arg;
        if (((AutoGlowstoneModule)instance).isEnabled() && ((Minecraft)obj).player != null && ((Minecraft)obj).level != null) {
            AutoGlowstoneController.execStep734(((AutoGlowstoneModule)instance).autoGlowstoneController1, obj, obj2);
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
        AutoGlowstoneModule autoGlowstoneModule;
        if (instance == null) {
            autoGlowstoneModule = null;
        } else {
            ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
            Class<AutoGlowstoneModule> clazz = AutoGlowstoneModule.class;
            autoGlowstoneModule = (AutoGlowstoneModule)instance2.getByClass(clazz);
        }

        return autoGlowstoneModule != null && autoGlowstoneModule.isEnabled() && ((Minecraft)obj).player != null && AutoGlowstoneController.diggingImpl(autoGlowstoneModule.autoGlowstoneController1, obj);
        }

    public static void onChat(String str) {
        onChatImpl(str);
    }

    @Override
    public void toBackground() {
        Object instance = this;
        AutoGlowstoneController autoGlowstoneController = ((AutoGlowstoneModule)instance).autoGlowstoneController1;
        Minecraft minecraft = Minecraft.getInstance();
        AutoGlowstoneController.execStep388(autoGlowstoneController, minecraft);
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
    public void parkedChat(Minecraft var1_arg, String var2_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = var2_arg;
        if (((AutoGlowstoneModule)instance).isEnabled()) {
            AutoGlowstoneController.chatImpl(((AutoGlowstoneModule)instance).autoGlowstoneController1, obj2);
        }
        }

    @Override
    public boolean opensContainer() {
        Object instance = this;
        return ((AutoGlowstoneModule)instance).isEnabled() && AutoGlowstoneController.runStep5(((AutoGlowstoneModule)instance).autoGlowstoneController1);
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

    private static Consumer<String> resolveConsumer2(AutoGlowstoneModule autoGlowstoneModule) {
        return makeReturn528(autoGlowstoneModule);
    }

    private static BooleanSupplier resolveBooleanSupplier35() {
        return ((BooleanSupplier)(() -> AutoGlowstoneModule.readValue1186()));
    }

    private static BooleanSupplier resolveBooleanSupplier69() {
        return ((BooleanSupplier)(() -> AutoGlowstoneModule.readValue1187()));
    }

    private static BooleanSupplier resolveBooleanSupplier3() {
        return ((BooleanSupplier)(() -> AutoGlowstoneModule.readValue1188()));
    }

    private static BooleanSupplier resolveBooleanSupplier47() {
        return ((BooleanSupplier)(() -> AutoGlowstoneModule.readValue1189()));
    }

    private static IntPredicate resolveIntPredicate4() {
        return ((IntPredicate)((_p0) -> Character.isWhitespace(_p0)));
    }

    public static void after_tickImpl(Object obj, Object obj2) {
        if (((AutoGlowstoneModule)obj).isEnabled() && ((Minecraft)obj2).player != null && ((Minecraft)obj2).level != null) {
            AutoGlowstoneController.execStep591(((AutoGlowstoneModule)obj).autoGlowstoneController1, obj2);
            Object show_chestsValue = ((AutoGlowstoneModule)obj).show_chestsSetting.getValue();
            if ((Boolean)show_chestsValue) {
                ContainerLocationTracker.updateImpl(((AutoGlowstoneModule)obj).containerLocationTracker2, obj2);
            }
        }
    }

    public static void before_tickImpl(Object instance, Object obj) {
        if (((AutoGlowstoneModule)instance).isEnabled() && ((Minecraft)obj).player != null && ((Minecraft)obj).level != null) {
            Object obj2 = resolveObject436(instance);
            if (obj2 != null) {
                AutoGlowstoneController.execStep735(((AutoGlowstoneModule)instance).autoGlowstoneController1, obj, obj2);
                if (((AutoGlowstoneModule)instance).isEnabled()) {
                    String obj3 = ((String)AutoGlowstoneController.statusImpl(((AutoGlowstoneModule)instance).autoGlowstoneController1)).replaceAll("[0-9]+", "#");
                    String str = ((AutoGlowstoneModule)instance).label324;
                    if (!obj3.equals(str)) {
                        ((AutoGlowstoneModule)instance).label324 = obj3;
                        Vec3 vec = ((Minecraft)obj).player.position();
                        Object obj4 = state260;
                        Object[] args = new Object[4];
                        Object statusResult = AutoGlowstoneController.statusImpl(((AutoGlowstoneModule)instance).autoGlowstoneController1);
                        args[0] = statusResult;
                        Long l = Math.round(vec.x);
                        args[1] = l;
                        Long l2 = Math.round(vec.y);
                        args[2] = l2;
                        Long l3 = Math.round(vec.z);
                        args[3] = l3;
                        ((Logger)obj4).info("Статус: {} (позиция {} {} {})", args);
                    }
                }
            }
        }
    }

    public static void block_changedImpl(Object instance, Object obj, Object obj2) {
        if (((AutoGlowstoneModule)instance).isEnabled()) {
            AutoGlowstoneController.execStep919(((AutoGlowstoneModule)instance).autoGlowstoneController1, obj, obj2);
        }
    }

    public static void extractRenderStateImpl(Object instance, Object obj, Object obj2) {
        Minecraft minecraft = Minecraft.getInstance();
        if (((AutoGlowstoneModule)instance).isEnabled()) {
            Object showhudValue = ((AutoGlowstoneModule)instance).showhudSetting.getValue();
            if ((Boolean)showhudValue && minecraft.player != null && minecraft.level != null && !minecraft.gui.hud.isHidden()) {
                int obj3 = GlowstoneInventory.computeIndex124(minecraft.player.inventoryMenu, 9, 45);
                Object deposit_stacksValue = ((AutoGlowstoneModule)instance).deposit_stacksSetting.getValue();
                int i = (Integer)deposit_stacksValue * 64;
                FontRenderer.Face face = WidgetDrawing.face24;
                int i2 = WidgetDrawing.accent();
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face, "AutoGlowstone", 6.0F, 10.0F, 10.0F, i2);
                FontRenderer.Face face2 = WidgetDrawing.face23;
                Object statusResult = AutoGlowstoneController.statusImpl(((AutoGlowstoneModule)instance).autoGlowstoneController1);
                int i3 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face2, (String)statusResult, 6.0F, 22.0F, 10.0F, i3);
                FontRenderer.Face face3 = WidgetDrawing.face23;
                String str = ("Пыль: " + obj3 + " / " + i);
                int i4 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face3, str, 6.0F, 34.0F, 10.0F, i4);
                FontRenderer.Face face4 = WidgetDrawing.face23;
                int i5 = AutoGlowstoneController.computeIndex114(minecraft.player);
                Object elytra_thresholdValue = ((AutoGlowstoneModule)instance).elytra_thresholdSetting.getValue();
                String str2 = String.valueOf(elytra_thresholdValue);
                String str3 = ("Элитры: " + i5 + " (меняю при " + str2 + ")");
                int i6 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face4, str3, 6.0F, 46.0F, 10.0F, i6);
                FontRenderer.Face face5 = WidgetDrawing.face23;
                int i7 = AutoGlowstoneController.runStep148(((AutoGlowstoneModule)instance).autoGlowstoneController1);
                int i8 = AutoGlowstoneController.runStep20(((AutoGlowstoneModule)instance).autoGlowstoneController1);
                String str4 = ("Сломано: " + i7 + " · Сдано: " + i8);
                int i9 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face5, str4, 6.0F, 58.0F, 10.0F, i9);
                FontRenderer.Face face6 = WidgetDrawing.face23;
                int i10 = AutoGlowstoneController.runStep68(((AutoGlowstoneModule)instance).autoGlowstoneController1);
                String str5 = ("Светокамня в чанках: " + i10);
                int i11 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face6, str5, 6.0F, 70.0F, 10.0F, i11);
                FontRenderer.Face face7 = WidgetDrawing.face23;
                int i12 = AutoGlowstoneController.runStep215(((AutoGlowstoneModule)instance).autoGlowstoneController1);
                int i13 = AutoGlowstoneController.runStep268(((AutoGlowstoneModule)instance).autoGlowstoneController1);
                String str6 = ("Осмотрено чанков: " + i12 + " · недобито: " + i13);
                int i14 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face7, str6, 6.0F, 82.0F, 10.0F, i14);
                int i15 = AutoGlowstoneController.computeIndex117(minecraft.player);
                String str7;
                if (i15 < 0) {
                    str7 = "бесконечно";
                } else if (i15 == 0) {
                    str7 = "нет";
                } else {
                    int obj4 = i15 / 60;
                    Locale root = Locale.ROOT;
                    Object[] args = new Object[1];
                    Integer i16 = i15 % 60;
                    args[0] = i16;
                    String str8 = String.format(root, "%02d", args);
                    str7 = (obj4 + ":" + str8);
                }

                FontRenderer.Face obj5 = WidgetDrawing.face23;
                int i17 = AutoGlowstoneController.computeIndex116(minecraft.player);
                String str9 = ("Огнестойкость: " + str7 + " · зелий " + i17);
                int i18 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, obj5, str9, 6.0F, 94.0F, 10.0F, i18);
                FontRenderer.Face face8 = WidgetDrawing.face23;
                boolean flag = AutoGlowstoneController.runStep293(((AutoGlowstoneModule)instance).autoGlowstoneController1);
                String str10;
                if (flag) {
                    str10 = "активен";
                } else {
                    str10 = "—";
                }

                int obj6 = AutoGlowstoneController.computeIndex118(minecraft.player);
                String str11 = ("Модификатор полёта: " + str10 + " · в запасе " + obj6);
                int i19 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face8, str11, 6.0F, 106.0F, 10.0F, i19);
                return;
            }
        }
    }

    public static void frameImpl(Object instance, Object obj) {
        if (((AutoGlowstoneModule)instance).isEnabled() && ((Minecraft)obj).player != null && ((Minecraft)obj).player.isAlive()) {
            AutoGlowstoneController.execStep109(((AutoGlowstoneModule)instance).autoGlowstoneController1, obj);
        }
    }

    public static void onChatImpl(Object obj) {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<AutoGlowstoneModule> clazz = AutoGlowstoneModule.class;
        AutoGlowstoneModule autoGlowstoneModule = (AutoGlowstoneModule)instance.getByClass(clazz);
        if (autoGlowstoneModule != null && autoGlowstoneModule.isEnabled()) {
            AutoGlowstoneController.chatImpl(autoGlowstoneModule.autoGlowstoneController1, obj);
        }
    }

    public static void onDisableImpl(Object instance) {
        AutoGlowstoneController obj = ((AutoGlowstoneModule)instance).autoGlowstoneController1;
        Minecraft minecraft = Minecraft.getInstance();
        AutoGlowstoneController.execStep309(obj, minecraft);
        ContainerLocationTracker.clearImpl(((AutoGlowstoneModule)instance).containerLocationTracker2);
    }

    public static void stopImpl(Object instance, Object obj) {
        Minecraft minecraft = Minecraft.getInstance();
        Object obj2 = state260;
        Object statusResult = AutoGlowstoneController.statusImpl(((AutoGlowstoneModule)instance).autoGlowstoneController1);
        ((Logger)obj2).info("Остановлен: {} (статус: {})", obj, statusResult);
        if (minecraft.player != null) {
            LocalPlayer player = minecraft.player;
            MutableComponent component = Component.literal(("AutoGlowstone: " + obj));
            player.sendOverlayMessage(component);
        }

        ((AutoGlowstoneModule)instance).setEnabled(false);
    }

    public static void submitImpl(Object instance, Object obj) {
        if (((AutoGlowstoneModule)instance).isEnabled() && Minecraft.getInstance().level != null) {
            Object show_chestsValue = ((AutoGlowstoneModule)instance).show_chestsSetting.getValue();
            if ((Boolean)show_chestsValue) {
                ContainerLocationTracker.renderImpl(((AutoGlowstoneModule)instance).containerLocationTracker2, obj);
            }

            Object show_targetValue = ((AutoGlowstoneModule)instance).show_targetSetting.getValue();
            if ((Boolean)show_targetValue) {
                Object targetResult = AutoGlowstoneController.targetImpl(((AutoGlowstoneModule)instance).autoGlowstoneController1);
                if (targetResult != null) {
                    AABB obj2 = new AABB((BlockPos)targetResult).inflate(0.005);
                    WorldBoxRenderer.submit((LevelRenderContext)obj, obj2, -1276070828, 1.5F, 0.12F);
                }
            }
        }
    }

    public static Object resolveObject436(Object obj) {
        Object stash_clan_homeValue = ((AutoGlowstoneModule)obj).stash_clan_homeSetting.getValue();
        String str = ((String)stash_clan_homeValue).strip();
        Object nether_homeValue = ((AutoGlowstoneModule)obj).nether_homeSetting.getValue();
        String str2 = ((String)nether_homeValue).strip();
        Object loot_containerValue = ((AutoGlowstoneModule)obj).loot_containerSetting.getValue();
        String str3 = ((String)loot_containerValue).strip();
        Locale root = Locale.ROOT;
        String str4 = str3.toLowerCase(root);
        Object supply_containerValue = ((AutoGlowstoneModule)obj).supply_containerSetting.getValue();
        String str5 = ((String)supply_containerValue).strip();
        Locale root2 = Locale.ROOT;
        String str6 = str5.toLowerCase(root2);
        if (!evalCheck361(str)) {
            stopImpl(obj, "Укажи имя клан хома склада без /clan home и пробелов");
            return null;
        } else if (!evalCheck361(str2)) {
            stopImpl(obj, "Укажи имя хома в аду без /home и пробелов");
            return null;
        } else if (!str4.isEmpty() && !str6.isEmpty() && !str4.equals(str6)) {
            Object deposit_stacksValue = ((AutoGlowstoneModule)obj).deposit_stacksSetting.getValue();
            int i = (Integer)deposit_stacksValue;
            Object elytra_thresholdValue = ((AutoGlowstoneModule)obj).elytra_thresholdSetting.getValue();
            int i2 = (Integer)elytra_thresholdValue;
            Object fire_stockValue = ((AutoGlowstoneModule)obj).fire_stockSetting.getValue();
            int i3 = (Integer)fire_stockValue;
            return new AutoGlowstoneController.Settings(str, str2, str4, str6, i, i2, i3);
        } else {
            stopImpl(obj, "Укажи разные таблички для склада и для снабжения");
            return null;
        }
    }

    public static boolean evalCheck361(Object obj) {
        if (((String)obj).isEmpty()) {
            return false;
        }

        IntStream obj2 = ((String)obj).chars();
        IntPredicate intPredicate = resolveIntPredicate4();
        return !obj2.noneMatch(intPredicate) ? false : !((String)obj).contains("/");
    }

    public static Consumer<String> makeReturn528(AutoGlowstoneModule autoGlowstoneModule) {
        return (_p0) -> { AutoGlowstoneModule.writeValue895(autoGlowstoneModule, (String)_p0); };
    }

    public static void writeValue895(AutoGlowstoneModule autoGlowstoneModule, String str) {
        autoGlowstoneModule.stop(str);
    }

    public static boolean readValue1186() {
        return lmb_new_0();
    }

    public static boolean readValue1187() {
        return lmb_new_1();
    }

    public static boolean readValue1188() {
        return lmb_new_2();
    }

    public static boolean readValue1189() {
        return lmb_new_3();
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/auto-glowstone");
        state260 = logger;
    }

}
