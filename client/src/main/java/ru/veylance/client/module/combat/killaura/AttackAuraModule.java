package ru.veylance.client.module.combat.killaura;
import ru.veylance.client.module.ActionSetting;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.MultiSelectSetting;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.gui.RotationEditorScreen;
import ru.veylance.client.module.SliderSetting;

import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;

public final class AttackAuraModule extends ClientModule {
    private final ChoiceSetting choiceSetting4;
    private final ActionSetting rotationConstructorSetting;
    private final ChoiceSetting snapModeSetting;
    private final SliderSetting fovSetting;
    private final ChoiceSetting correctionSetting;
    private final SliderSetting attackDistanceSetting;
    private final SliderSetting aimAdditionSetting;
    private final BooleanSetting unarmoredPlayersSetting;
    private final BooleanSetting playersSetting;
    private final BooleanSetting invisibleSetting;
    private final BooleanSetting mobsSetting;
    private final BooleanSetting animalsSetting;
    private final BooleanSetting villagersSetting;
    private final BooleanSetting npcSetting;
    private final MultiSelectSetting targetsSetting;
    private final BooleanSetting donTAttackWhileEatingSetting;
    private final BooleanSetting throughWallsSetting;
    private final MultiSelectSetting attackOptionsSetting;
    private final ChoiceSetting wallBypassSetting;
    private final BooleanSetting onlyCritsSetting;
    private final BooleanSetting smartCritsSetting;
    private final BooleanSetting swapToMaxDamageSetting;
    private final BooleanSetting breakShieldSetting;
    private final AuraOffhandSwap auraOffhandSwap1;
    private final AuraCombatController auraCombatController;

    public AttackAuraModule() {
        super("attackaura", "Attack Aura", ModuleCategory.COMBAT, "hud-sword", 248.0F, false);
        List list = List.of("ReallyWorld", "FunTime 1", "FunTime 2", "Snap", "SpookyTime", "HVH", "Neuro", "Shard", "Sloth");
        this.choiceSetting4 = (ChoiceSetting)this.addSetting(
            new ChoiceSetting("mode", "Mode", list, "ReallyWorld")
                .addAlias("FunTimeTest", "FunTime 1")
                .addAlias("FunTimeTestt", "FunTime 2")
                .addAlias("FunTime", "FunTime 2")
        );
        Runnable task = resolveRunnable49();
        this.rotationConstructorSetting = (ActionSetting)this.addSetting(
            new ActionSetting("rotationConstructor", "Конструктор ротаций", "Точки на игроке, кривая наведения и пресеты", "target", "Открыть", task)
        );
        List list2 = List.of("Normal", "Fov", "Random");
        this.snapModeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("snapMode", "Snap mode", list2, "Normal"));
        this.fovSetting = (SliderSetting)this.addSetting(new SliderSetting("snapFov", "Fov", 5, 180, 1, 60, "°"));
        List list3 = List.of("Free", "Focus", "Target");
        this.correctionSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("correction", "Correction", list3, "Focus"));
        this.attackDistanceSetting = (SliderSetting)this.addSetting(new SliderSetting("attackRange", "Attack distance", 10, 60, 1, 30, "blocks", 10));
        this.aimAdditionSetting = (SliderSetting)this.addSetting(new SliderSetting("aimRange", "Aim addition", 0, 30, 1, 15, "blocks", 10));
        this.unarmoredPlayersSetting = new BooleanSetting("unarmoredPlayers", "Unarmored players", true);
        this.playersSetting = new BooleanSetting("players", "Players", true);
        this.invisibleSetting = new BooleanSetting("invisible", "Invisible", false);
        this.mobsSetting = new BooleanSetting("mobs", "Mobs", false);
        this.animalsSetting = new BooleanSetting("animals", "Animals", false);
        this.villagersSetting = new BooleanSetting("villagers", "Villagers", false);
        this.npcSetting = new BooleanSetting("npc", "NPC", false);
        BooleanSetting unarmoredPlayersSetting = this.unarmoredPlayersSetting;
        BooleanSetting playersSetting = this.playersSetting;
        BooleanSetting invisibleSetting = this.invisibleSetting;
        BooleanSetting mobsSetting = this.mobsSetting;
        BooleanSetting animalsSetting = this.animalsSetting;
        BooleanSetting villagersSetting = this.villagersSetting;
        BooleanSetting npcSetting = this.npcSetting;
        List list4 = List.of(unarmoredPlayersSetting, playersSetting, invisibleSetting, mobsSetting, animalsSetting, villagersSetting, npcSetting);
        this.targetsSetting = (MultiSelectSetting)this.addSetting(new MultiSelectSetting("targets", "Targets", list4));
        this.donTAttackWhileEatingSetting = new BooleanSetting("dontAttackWhileEating", "Don't attack while eating", true);
        this.throughWallsSetting = new BooleanSetting("throughWalls", "Through walls", false);
        BooleanSetting donTAttackWhileEatingSetting = this.donTAttackWhileEatingSetting;
        BooleanSetting throughWallsSetting = this.throughWallsSetting;
        List list5 = List.of(donTAttackWhileEatingSetting, throughWallsSetting);
        this.attackOptionsSetting = (MultiSelectSetting)this.addSetting(new MultiSelectSetting("attackOptions", "Attack options", list5));
        List list6 = List.of("None", "Shard", "FunTime");
        this.wallBypassSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("wallBypass", "Wall bypass", list6, "None"));
        this.onlyCritsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("onlyCrits", "Only crits", false));
        this.smartCritsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("smartCrits", "Smart crits", false));
        this.swapToMaxDamageSetting = (BooleanSetting)this.addSetting(new BooleanSetting("swap_to_max_damage", "Swap To Max Damage", false));
        this.breakShieldSetting = (BooleanSetting)this.addSetting(new BooleanSetting("breakShield", "Break shield", true));
        this.auraOffhandSwap1 = new AuraOffhandSwap();
        this.auraCombatController = new AuraCombatController(this);
        BooleanSetting smartCritsSetting = this.smartCritsSetting;
        BooleanSetting onlyCritsSetting = this.onlyCritsSetting;
        Objects.requireNonNull(onlyCritsSetting);
        BooleanSupplier booleanSupplier = resolveBooleanSupplier26(onlyCritsSetting);
        smartCritsSetting.setVisibility(booleanSupplier);
        ChoiceSetting wallBypassSetting = this.wallBypassSetting;
        BooleanSetting throughWallsSetting2 = this.throughWallsSetting;
        Objects.requireNonNull(throughWallsSetting2);
        BooleanSupplier booleanSupplier2 = resolveBooleanSupplier50(throughWallsSetting2);
        wallBypassSetting.setVisibility(booleanSupplier2);
        ChoiceSetting snapModeSetting = this.snapModeSetting;
        BooleanSupplier booleanSupplier3 = resolveBooleanSupplier52(this);
        snapModeSetting.setVisibility(booleanSupplier3);
        SliderSetting fovSetting = this.fovSetting;
        BooleanSupplier booleanSupplier4 = resolveBooleanSupplier29(this);
        fovSetting.setVisibility(booleanSupplier4);
        ActionSetting rotationConstructorSetting = this.rotationConstructorSetting;
        BooleanSupplier booleanSupplier5 = resolveBooleanSupplier2();
        rotationConstructorSetting.setVisibility(booleanSupplier5);
    }

    public ChoiceSetting resolveChoiceSetting2() {
        return (ChoiceSetting)resolveObject426(this);
    }

    public ChoiceSetting resolveChoiceSetting() {
        return (ChoiceSetting)resolveObject635(this);
    }

    public ChoiceSetting resolveChoiceSetting3() {
        return (ChoiceSetting)resolveObject255(this);
    }

    public static void render157(GuiGraphicsExtractor var0_arg) {
        Object obj = var0_arg;
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<AttackAuraModule> clazz = AttackAuraModule.class;
        AttackAuraModule attackAuraModule = (AttackAuraModule)instance.getByClass(clazz);
        if (attackAuraModule != null && attackAuraModule.isEnabled()) {
            Object obj2 = attackAuraModule.choiceSetting4.getValue();
            if ("Snap".equals(obj2)) {
                Object snapModeValue = attackAuraModule.snapModeSetting.getValue();
                if ("Fov".equals(snapModeValue)) {
                    Minecraft minecraft = Minecraft.getInstance();
                    Object fovValue = attackAuraModule.fovSetting.getValue();
                    double d = Math.toRadians(Math.min(((Integer)fovValue).intValue() / 2.0, 85.0));
                    double d2 = Math.toRadians(minecraft.gameRenderer.mainCamera().getFov() / 2.0);
                    double d3 = Math.tan(d);
                    double d4 = Math.tan(d2);
                    double d5 = d3 / d4;
                    double d6 = ((GuiGraphicsExtractor)obj).guiHeight();
                    float f = (float)(d5 * d6 / 2.0);
                    float f2 = ((GuiGraphicsExtractor)obj).guiWidth() / 2.0F;
                    float f3 = ((GuiGraphicsExtractor)obj).guiHeight() / 2.0F;
                    int i = f != 2.0F ? (!Float.isNaN(f) && !Float.isNaN(2.0F) ? Float.compare(f, 2.0F) : 1) : 0;
                    if (i < 0) {
                        return;
                    }

                    int[] obj3 = RenderColors.themeRgbPair();
                    GuiShapeRenderer instance2 = GuiShapeRenderer.INSTANCE;
                    float f4 = f + 0.6F;
                    float f5 = f - 1.6F;
                    float f6 = f + 0.6F;
                    float f7 = f5 / f6;
                    instance2.render189((GuiGraphicsExtractor)obj, f2, f3, f4, f7, 1, 0, 0.0F, 1342177280, false);
                    float f8 = (f - 1.0F) / f;
                    int i2 = obj3[0] & 16777215;
                    int i3 = -1342177280 | i2;
                    instance2.render189((GuiGraphicsExtractor)obj, f2, f3, f, f8, 1, 0, 0.0F, i3, false);
                    return;
                }
            }
        }
        }

    public SliderSetting resolveSliderSetting3() {
        return (SliderSetting)resolveObject287(this);
    }

    public SliderSetting resolveSliderSetting2() {
        return (SliderSetting)resolveObject110(this);
    }

    public SliderSetting resolveSliderSetting() {
        return (SliderSetting)resolveObject24(this);
    }

    public MultiSelectSetting resolveMultiSelectSetting2() {
        Object obj = this;
        return (MultiSelectSetting)(((AttackAuraModule)obj).targetsSetting);
        }

    public MultiSelectSetting resolveMultiSelectSetting() {
        Object obj = this;
        return (MultiSelectSetting)(((AttackAuraModule)obj).attackOptionsSetting);
        }

    public BooleanSetting resolveBooleanSetting3() {
        return (BooleanSetting)resolveObject213(this);
    }

    public BooleanSetting resolveBooleanSetting10() {
        return (BooleanSetting)resolveObject519(this);
    }

    public ChoiceSetting resolveChoiceSetting4() {
        return (ChoiceSetting)resolveObject435(this);
    }

    public BooleanSetting resolveBooleanSetting11() {
        return (BooleanSetting)resolveObject391(this);
    }

    public BooleanSetting resolveBooleanSetting8() {
        return (BooleanSetting)resolveObject657(this);
    }

    public BooleanSetting resolveBooleanSetting4() {
        return (BooleanSetting)resolveObject209(this);
    }

    public BooleanSetting resolveBooleanSetting5() {
        return (BooleanSetting)resolveObject143(this);
    }

    public BooleanSetting resolveBooleanSetting() {
        return (BooleanSetting)resolveObject620(this);
    }

    public BooleanSetting resolveBooleanSetting12() {
        return (BooleanSetting)resolveObject528(this);
    }

    public BooleanSetting resolveBooleanSetting6() {
        return (BooleanSetting)resolveObject283(this);
    }

    public BooleanSetting resolveBooleanSetting7() {
        return (BooleanSetting)resolveObject495(this);
    }

    public BooleanSetting resolveBooleanSetting9() {
        return (BooleanSetting)resolveObject206(this);
    }

    public BooleanSetting resolveBooleanSetting13() {
        return (BooleanSetting)resolveObject492(this);
    }

    public AuraOffhandSwap resolveAuraOffhandSwap() {
        return (AuraOffhandSwap)resolveObject156(this);
    }

    public BooleanSetting resolveBooleanSetting2() {
        return (BooleanSetting)resolveObject342(this);
    }

    public LivingEntity resolveLivingEntity4() {
        return (LivingEntity)resolveObject236(this);
    }

    public boolean check68() {
        Object obj = this;
        return AuraCombatController.runStep182(((AttackAuraModule)obj).auraCombatController);
        }

    public boolean check69() {
        return runStep368(this);
    }

    public float compute138() {
        return runStep342(this);
    }

    public float compute136() {
        return runStep125(this);
    }

    public float compute139(float f) {
        Object obj = this;
        return AuraCombatController.runStep314(((AttackAuraModule)obj).auraCombatController, f);
        }

    public float compute137(float f) {
        Object obj = this;
        return AuraCombatController.runStep9(((AttackAuraModule)obj).auraCombatController, f);
        }

    public LookRotation resolveLookRotation(float f) {
        Object obj = this;
        return (LookRotation)(AuraCombatController.resolveObject134(((AttackAuraModule)obj).auraCombatController, f));
        }

    public float compute141(LocalPlayer player) {
        return runStep279(this, player);
    }

    public float compute140(LocalPlayer player) {
        return runStep372(this, player);
    }

    public void update36(Minecraft mc, LocalPlayer player, float f) {
        execStep783(this, mc, player, f);
    }

    public boolean check70(Minecraft var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        return AuraCombatController.runStep152(((AttackAuraModule)obj).auraCombatController, obj2);
        }

    public boolean check67(Minecraft var1_arg, LivingEntity var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        return AuraCombatController.runStep113(((AttackAuraModule)obj).auraCombatController, obj2, obj3);
        }

    public void update33(Minecraft var1_arg, LocalPlayer var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        AuraCombatController.execStep122(((AttackAuraModule)obj).auraCombatController, obj2, obj3);
        }

    public void update32(Minecraft var1_arg, LocalPlayer var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        AuraCombatController.execStep500(((AttackAuraModule)obj).auraCombatController, obj2, obj3);
        }

    public void update35(Minecraft var1_arg, LocalPlayer var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        AuraCombatController.execStep711(((AttackAuraModule)obj).auraCombatController, obj2, obj3);
        }

    public float compute142(LocalPlayer player) {
        return runStep52(this, player);
    }

    public void update37(Minecraft var1_arg, LocalPlayer var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        AuraCombatController.execStep746(((AttackAuraModule)obj).auraCombatController, obj2, obj3);
        }

    public void update34(Minecraft var1_arg, LocalPlayer var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        AuraCombatController.execStep4(((AttackAuraModule)obj).auraCombatController, obj2, obj3);
        }

    public InteractionRotationState.Rotation resolveRotation1(Minecraft mc, LocalPlayer player, float f, float f2) {
        return (InteractionRotationState.Rotation)resolveObject309(this, mc, player, f, f2);
    }

    public void process148() {
        Object obj = this;
        AuraOffhandSwap auraOffhandSwap = ((AttackAuraModule)obj).auraOffhandSwap1;
        LocalPlayer player = Minecraft.getInstance().player;
        AuraOffhandSwap.execStep939(auraOffhandSwap, player);
        AuraCombatController.execStep766(((AttackAuraModule)obj).auraCombatController);
        }

    public void update31(Minecraft var1_arg, LocalPlayer var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        AuraOffhandSwap.execStep268(((AttackAuraModule)obj).auraOffhandSwap1, obj3);
        AuraCombatController.execStep301(((AttackAuraModule)obj).auraCombatController, obj2, obj3);
        }

    public boolean check71(LocalPlayer var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        return AuraCombatController.runStep73(((AttackAuraModule)obj).auraCombatController, obj2);
        }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    @Override
    protected void onEnable() {
        Object instance = this;
        AuraCombatController.resetImpl(((AttackAuraModule)instance).auraCombatController);
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    private static boolean lmb_new_2() {
        return false;
        }

    private boolean lmb_new_1() {
        Object obj = this;
        Object obj2 = ((AttackAuraModule)obj).choiceSetting4.getValue();
        if (!"Snap".equals(obj2)) {
            return false;
        }

        Object snapModeValue = ((AttackAuraModule)obj).snapModeSetting.getValue();
        return "Fov".equals(snapModeValue);
        }

    private boolean lmb_new_0() {
        Object obj = this;
        Object obj2 = ((AttackAuraModule)obj).choiceSetting4.getValue();
        return "Snap".equals(obj2);
        }

    private static Runnable resolveRunnable49() {
        return ((Runnable)(() -> { RotationEditorScreen.process85(); }));
    }

    private static BooleanSupplier resolveBooleanSupplier26(BooleanSetting booleanSetting) {
        return makeReturn37(booleanSetting);
    }

    private static BooleanSupplier resolveBooleanSupplier50(BooleanSetting booleanSetting) {
        return makeReturn38(booleanSetting);
    }

    private static BooleanSupplier resolveBooleanSupplier52(AttackAuraModule attackAuraModule) {
        return makeReturn39(attackAuraModule);
    }

    private static BooleanSupplier resolveBooleanSupplier29(AttackAuraModule attackAuraModule) {
        return makeReturn40(attackAuraModule);
    }

    private static BooleanSupplier resolveBooleanSupplier2() {
        return ((BooleanSupplier)(() -> AttackAuraModule.readValue226()));
    }

    public static void onDisableImpl(Object instance) {
        AuraOffhandSwap obj = ((AttackAuraModule)instance).auraOffhandSwap1;
        LocalPlayer player = Minecraft.getInstance().player;
        AuraOffhandSwap.resetImpl(obj, player);
        AuraCombatController.onDisableImpl(((AttackAuraModule)instance).auraCombatController);
    }

    public static void tickImpl(Object instance, Object obj) {
        AuraCombatController.execStep396(((AttackAuraModule)instance).auraCombatController, obj);
    }

    public static float runStep125(Object obj) {
        return AuraCombatController.runStep173(((AttackAuraModule)obj).auraCombatController);
    }

    public static Object resolveObject24(Object obj) {
        return ((AttackAuraModule)obj).aimAdditionSetting;
    }

    public static float runStep342(Object obj) {
        return AuraCombatController.runStep26(((AttackAuraModule)obj).auraCombatController);
    }

    public static Object resolveObject620(Object obj) {
        return ((AttackAuraModule)obj).animalsSetting;
    }

    public static Object resolveObject110(Object obj) {
        return ((AttackAuraModule)obj).attackDistanceSetting;
    }

    public static Object resolveObject342(Object obj) {
        return ((AttackAuraModule)obj).breakShieldSetting;
    }

    public static float runStep372(Object obj, Object obj2) {
        return AuraCombatController.runStep145(((AttackAuraModule)obj).auraCombatController, obj2);
    }

    public static float runStep279(Object obj, Object obj2) {
        return AuraCombatController.runStep340(((AttackAuraModule)obj).auraCombatController, obj2);
    }

    public static Object resolveObject635(Object obj) {
        return ((AttackAuraModule)obj).correctionSetting;
    }

    public static Object resolveObject213(Object obj) {
        return ((AttackAuraModule)obj).donTAttackWhileEatingSetting;
    }

    public static Object resolveObject209(Object obj) {
        return ((AttackAuraModule)obj).invisibleSetting;
    }

    public static Object resolveObject143(Object obj) {
        return ((AttackAuraModule)obj).mobsSetting;
    }

    public static Object resolveObject426(Object obj) {
        return ((AttackAuraModule)obj).choiceSetting4;
    }

    public static Object resolveObject283(Object obj) {
        return ((AttackAuraModule)obj).npcSetting;
    }

    public static Object resolveObject495(Object obj) {
        return ((AttackAuraModule)obj).onlyCritsSetting;
    }

    public static Object resolveObject657(Object obj) {
        return ((AttackAuraModule)obj).playersSetting;
    }

    public static Object resolveObject206(Object obj) {
        return ((AttackAuraModule)obj).smartCritsSetting;
    }

    public static Object resolveObject287(Object obj) {
        return ((AttackAuraModule)obj).fovSetting;
    }

    public static Object resolveObject255(Object obj) {
        return ((AttackAuraModule)obj).snapModeSetting;
    }

    public static Object resolveObject236(Object obj) {
        return AuraCombatController.resolveObject671(((AttackAuraModule)obj).auraCombatController);
    }

    public static Object resolveObject519(Object obj) {
        return ((AttackAuraModule)obj).throughWallsSetting;
    }

    public static Object resolveObject391(Object obj) {
        return ((AttackAuraModule)obj).unarmoredPlayersSetting;
    }

    public static Object resolveObject528(Object obj) {
        return ((AttackAuraModule)obj).villagersSetting;
    }

    public static Object resolveObject435(Object obj) {
        return ((AttackAuraModule)obj).wallBypassSetting;
    }

    public static Object resolveObject156(Object obj) {
        return ((AttackAuraModule)obj).auraOffhandSwap1;
    }

    public static Object resolveObject492(Object obj) {
        return ((AttackAuraModule)obj).swapToMaxDamageSetting;
    }

    public static boolean runStep368(Object obj) {
        return AuraCombatController.runStep365(((AttackAuraModule)obj).auraCombatController);
    }

    public static float runStep52(Object obj, Object obj2) {
        return AuraCombatController.runStep154(((AttackAuraModule)obj).auraCombatController, obj2);
    }

    public static void execStep783(Object obj, Object obj2, Object obj3, float f) {
        AuraCombatController.execStep246(((AttackAuraModule)obj).auraCombatController, obj2, obj3, f);
    }

    public static Object resolveObject309(Object obj, Object obj2, Object obj3, float f, float f2) {
        return AuraCombatController.resolveObject132(((AttackAuraModule)obj).auraCombatController, obj2, obj3, f, f2);
    }

    public static BooleanSupplier makeReturn37(BooleanSetting booleanSetting) {
        return () -> (Boolean)booleanSetting.getValue();
    }

    public static BooleanSupplier makeReturn38(BooleanSetting booleanSetting) {
        return () -> (Boolean)booleanSetting.getValue();
    }

    public static BooleanSupplier makeReturn39(AttackAuraModule attackAuraModule) {
        return () -> AttackAuraModule.readValue224(attackAuraModule);
    }

    public static BooleanSupplier makeReturn40(AttackAuraModule attackAuraModule) {
        return () -> AttackAuraModule.readValue225(attackAuraModule);
    }

    public static boolean readValue224(AttackAuraModule attackAuraModule) {
        return attackAuraModule.lmb_new_0();
    }

    public static boolean readValue225(AttackAuraModule attackAuraModule) {
        return attackAuraModule.lmb_new_1();
    }

    public static boolean readValue226() {
        return lmb_new_2();
    }

}
