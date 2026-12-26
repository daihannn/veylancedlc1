package ru.veylance.client.module.player;
import ru.veylance.client.module.ActionSetting;
import ru.veylance.client.gui.AutoBrewScreen;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.util.BrewAimRecorder;
import ru.veylance.client.util.BrewingRecipeChain;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.ClientRenderTypes;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.hud.HudDrawing;
import ru.veylance.client.hud.HudRenderer;
import ru.veylance.client.module.combat.killaura.InteractionRotationState;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.module.combat.killaura.MouseRotationQuantizer;
import ru.veylance.client.module.MultiSelectSetting;
import ru.veylance.client.hud.NotificationsHudWidget;
import ru.veylance.client.util.PlayerInputOverride;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.module.combat.killaura.RotationStepController;
import ru.veylance.client.module.StringSetting;
import ru.veylance.client.util.WorldProjection;

import com.mojang.blaze3d.vertex.PoseStack;
import java.lang.reflect.Array;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.joml.Vector3f;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class AutoBrewModule extends ClientModule implements HudElement {
    private static final int count990 = 40;
    private static final int count991 = 400;
    private static final int count992 = 5;
    private static final int count993 = 1;
    private static final int count994 = 96;
    private static final int count995 = 4;
    private static final int count996 = 1200;
    private static final int count997 = 600;
    private static final int count998 = 200;
    private static final int count999 = 2;
    private static final int count1000 = 12;
    private static final int count1001 = 3;
    private static final float ratio1312 = 1.9F;
    private static final double coord245 = 5.0;
    private static final int[][] countArray50;
    private final ChoiceSetting modeSetting;
    private final StringSetting recipeSetting;
    private final ActionSetting actionSetting1;
    private final BooleanSetting strengthIISetting;
    private final BooleanSetting speedIISetting;
    private final BooleanSetting invisibilitySetting;
    private final BooleanSetting healingIISetting;
    private final BooleanSetting splashHarmingIISetting;
    private final MultiSelectSetting potionsSetting;
    private final BooleanSetting splashHealingSetting;
    private final BooleanSetting longInvisibilitySetting;
    private final BooleanSetting useChestSetting;
    private final BooleanSetting fillBottlesSetting;
    private final BooleanSetting drinkInvisibilitySetting;
    private final ActionSetting movementRecordingSetting;
    private final ActionSetting movementNetworkSetting;
    private final ActionSetting resetRecordingSetting;
    private final PlayerInputOverride playerInputOverride2;
    private final RotationStepController rotationStepController1;
    private final WorldProjection worldProjection2;
    private final Vector3f vector3f13;
    private final Map table87;
    private final Map table88;
    private final List entries104;
    private final Map table89;
    private final Map table90;
    private final ArrayDeque arrayDeque11;
    private Object state500;
    private long stamp346;
    private AutoBrewModule.Phase phase11;
    private Object state501;
    private Object state502;
    private Object state503;
    private long stamp347;
    private long stamp348;
    private long stamp349;
    private int count1002;
    private int count1003;
    private int count1004;
    private boolean enabled395;
    private boolean enabled396;
    private boolean enabled397;
    private boolean enabled398;
    private boolean enabled399;
    private boolean enabled400;
    private float ratio1313;
    private float ratio1314;
    private float ratio1315;
    private float ratio1316;
    private float ratio1317;
    private float ratio1318;
    private int count1005;
    private int count1006;
    private long stamp350;
    private BrewingRecipeChain[] brewingRecipeChainArray;
    private int count1007;
    private boolean enabled401;
    private int count1008;
    private long stamp351;
    private long stamp352;

    public void onMenuItems(int i) {
        Object instance = this;
        AutoBrewModule.Phase phase = ((AutoBrewModule)instance).phase11;
        AutoBrewModule.Phase opening = AutoBrewModule.Phase.OPENING;
        if (phase == opening && ((AutoBrewModule)instance).count1005 != i) {
            ((AutoBrewModule)instance).count1005 = i;
            long l = ((AutoBrewModule)instance).stamp346;
            ((AutoBrewModule)instance).stamp350 = l;
        }
        }

    public void onMenuData(int i) {
        Object instance = this;
        AutoBrewModule.Phase phase = ((AutoBrewModule)instance).phase11;
        AutoBrewModule.Phase opening = AutoBrewModule.Phase.OPENING;
        if (phase == opening) {
            ((AutoBrewModule)instance).count1006 = i;
        }
        }

    public boolean showsRotation(LocalPlayer var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (!((AutoBrewModule)instance).enabled399) {
            return false;
        }

        Object obj2 = ((AutoBrewModule)instance).state500;
        return obj == obj2;
        }

    public float visualYaw(float f) {
        Object instance = this;
        float f2 = ((AutoBrewModule)instance).ratio1315;
        float f3 = ((AutoBrewModule)instance).ratio1313;
        return Mth.rotLerp(f, f2, f3);
        }

    public float visualPitch(float f) {
        Object instance = this;
        float f2 = ((AutoBrewModule)instance).ratio1316;
        float f3 = ((AutoBrewModule)instance).ratio1314;
        return Mth.lerp(f, f2, f3);
        }

    public static void recordTick(Minecraft mc) {
        recordTickImpl(mc);
    }

    public static void onContainerClick() {
        BrewAimRecorder.onClickImpl(BrewAimRecorder.INSTANCE);
        }

    public AutoBrewModule() {
        super("autobrew", "AutoBrew", ModuleCategory.PLAYER, "hud-user", 0.0F, false);
        List list = List.of("Presets", "Custom");
        this.modeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", list, "Presets"));
        this.recipeSetting = (StringSetting)this.addSetting(new StringSetting("recipe", "Recipe", ""));
        Supplier supplier = resolveSupplier74(this);
        Runnable task = resolveRunnable5(this);
        this.actionSetting1 = (ActionSetting)this.addSetting(
            new ActionSetting("recipeEditor", "Recipe", "Разложи ингредиенты по порядку — итог посчитается сам", "flask", "Собрать", supplier, task)
        );
        this.strengthIISetting = new BooleanSetting("strength", "Strength II", true);
        this.speedIISetting = new BooleanSetting("speed", "Speed II", true);
        this.invisibilitySetting = new BooleanSetting("invisibility", "Invisibility", true);
        this.healingIISetting = new BooleanSetting("healing", "Healing II", false);
        this.splashHarmingIISetting = new BooleanSetting("harming", "Splash Harming II", false);
        BooleanSetting strengthIISetting = this.strengthIISetting;
        BooleanSetting speedIISetting = this.speedIISetting;
        BooleanSetting invisibilitySetting = this.invisibilitySetting;
        BooleanSetting healingIISetting = this.healingIISetting;
        BooleanSetting splashHarmingIISetting = this.splashHarmingIISetting;
        List list2 = List.of(strengthIISetting, speedIISetting, invisibilitySetting, healingIISetting, splashHarmingIISetting);
        this.potionsSetting = (MultiSelectSetting)this.addSetting(new MultiSelectSetting("potions", "Potions", list2));
        this.splashHealingSetting = (BooleanSetting)this.addSetting(new BooleanSetting("splashhealing", "Splash healing", true));
        this.longInvisibilitySetting = (BooleanSetting)this.addSetting(new BooleanSetting("longinvisibility", "Long invisibility", false));
        this.useChestSetting = (BooleanSetting)this.addSetting(new BooleanSetting("chest", "Use chest", true));
        this.fillBottlesSetting = (BooleanSetting)this.addSetting(new BooleanSetting("fill", "Fill bottles", true));
        this.drinkInvisibilitySetting = (BooleanSetting)this.addSetting(new BooleanSetting("drinkinvis", "Drink invisibility", false));
        Supplier supplier2 = resolveSupplier73();
        BrewAimRecorder instance = BrewAimRecorder.INSTANCE;
        Objects.requireNonNull(instance);
        Runnable task2 = resolveRunnable234(instance);
        this.movementRecordingSetting = (ActionSetting)this.addSetting(
            new ActionSetting(
                "record",
                "Movement recording",
                "Включи и вари сам пару минут: подходи к стойкам, открывай, кликай. Потом обучится нейросеть",
                "macro",
                "Записать",
                supplier2,
                task2
            )
        );
        Supplier supplier3 = resolveSupplier42();
        BrewAimRecorder instance2 = BrewAimRecorder.INSTANCE;
        Objects.requireNonNull(instance2);
        Runnable task3 = resolveRunnable13(instance2);
        this.movementNetworkSetting = (ActionSetting)this.addSetting(
            new ActionSetting(
                "train_network", "Movement network", "Обучить заново на записи (само запускается после записи)", "spark", "Обучить", supplier3, task3
            )
        );
        BrewAimRecorder instance3 = BrewAimRecorder.INSTANCE;
        Objects.requireNonNull(instance3);
        Runnable task4 = resolveRunnable238(instance3);
        this.resetRecordingSetting = (ActionSetting)this.addSetting(
            new ActionSetting("clear_record", "Reset recording", "Удалить запись и нейросеть", "trash", "Сбросить", task4)
        );
        this.playerInputOverride2 = new PlayerInputOverride();
        this.rotationStepController1 = new RotationStepController();
        this.worldProjection2 = new WorldProjection();
        this.vector3f13 = new Vector3f();
        this.table87 = new HashMap();
        this.table88 = new HashMap();
        this.entries104 = new ArrayList();
        Class<AutoBrewModule.Recipe> clazz = AutoBrewModule.Recipe.class;
        EnumMap enumMap = new EnumMap<>(clazz);
        this.table89 = enumMap;
        this.table90 = new HashMap();
        this.arrayDeque11 = new ArrayDeque();
        this.phase11 = AutoBrewModule.Phase.IDLE;
        this.count1002 = -1;
        this.count1004 = -1;
        this.count1005 = -1;
        this.count1006 = -1;
        this.count1007 = -1;
        this.count1008 = -1;
        MultiSelectSetting potionsSetting = this.potionsSetting;
        BooleanSupplier booleanSupplier = resolveBooleanSupplier12(this);
        potionsSetting.setVisibility(booleanSupplier);
        BooleanSetting longInvisibilitySetting = this.longInvisibilitySetting;
        BooleanSupplier booleanSupplier2 = resolveBooleanSupplier58(this);
        longInvisibilitySetting.setVisibility(booleanSupplier2);
        BooleanSetting splashHealingSetting = this.splashHealingSetting;
        BooleanSupplier booleanSupplier3 = resolveBooleanSupplier75(this);
        splashHealingSetting.setVisibility(booleanSupplier3);
        ActionSetting actionSetting = this.actionSetting1;
        BooleanSupplier booleanSupplier4 = resolveBooleanSupplier48(this);
        actionSetting.setVisibility(booleanSupplier4);
        StringSetting recipeSetting = this.recipeSetting;
        Runnable task5 = resolveRunnable20(this);
        recipeSetting.setChangeListener(task5);
    }

    private boolean custom() {
        return customImpl(this);
    }

    public List laid(int i) {
        return (List)laidImpl(this, i);
    }

    public void setLaid(int i, List list) {
        setLaidImpl(this, i, list);
    }

    public BrewingRecipeChain chain(int i) {
        return (BrewingRecipeChain)chainImpl(this, i);
    }

    public int[] estimate() {
        return (int[])estimateImpl(this);
    }

    private String recipeLabel() {
        Object instance = this;
        Object obj = resolveObject628(instance);
        if (((List)obj).isEmpty()) {
            return (String)("Собрать");
        }

        Object estimateResult = estimateImpl(instance);
        ArrayList list = new ArrayList();
        int i = 0;

        while (true) {
            int obj2 = ((List)obj).size();
            if (i >= obj2) {
                return (String)(String.join(" + ", list));
            }

            Object obj3 = ((List)obj).get(i);
            String string = ((ItemStack)BrewingRecipeChain.resultStackImpl((BrewingRecipeChain)obj3)).getHoverName().getString();
            int i2 = ((int[])estimateResult)[i];
            String str = (string + " ×" + i2);
            list.add(str);
            i++;
        }
        }

    private void openRecipe() {
        Object instance = this;
        Minecraft minecraft = Minecraft.getInstance();
        Runnable task = resolveRunnable253((AutoBrewModule)instance, minecraft);
        minecraft.execute(task);
        }

    @Override
    protected void onEnable() {
        Object instance = this;
        execStep871(instance);
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            float yRot = player.getYRot();
            ((AutoBrewModule)instance).ratio1317 = yRot;
            float xRot = player.getXRot();
            ((AutoBrewModule)instance).ratio1318 = xRot;
        }
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    private boolean isFinished(ItemStack stack) {
        return isFinishedImpl(this, stack);
    }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    public void beforeActions(Minecraft var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        LocalPlayer player = ((Minecraft)obj).player;
        if (player != null) {
            Object obj2 = ((AutoBrewModule)instance).state500;
            if (player == obj2 && ((Minecraft)obj).level != null && ((Minecraft)obj).gameMode != null) {
                if (((AutoBrewModule)instance).isEnabled()) {
                    AutoBrewModule.Phase obj3 = ((AutoBrewModule)instance).phase11;
                    AutoBrewModule.Phase idle = AutoBrewModule.Phase.IDLE;
                    if (obj3 == idle
                        && !ModuleRegistry.evalCheck337(instance, obj, player)
                        && evalCheck247(instance)
                        && !BrewAimRecorder.recordingImpl(BrewAimRecorder.INSTANCE)) {
                        label55: {
                            Object obj4 = resolveObject67(instance, player);
                            ((AutoBrewModule)instance).state501 = obj4;
                            if (((AutoBrewModule)instance).state501 != null) {
                                AutoBrewModule.Kind obj5 = AutoBrewModule.Target.readKind((AutoBrewModule.Target)((AutoBrewModule)instance).state501);
                                AutoBrewModule.Kind water = AutoBrewModule.Kind.WATER;
                                if (obj5 == water) {
                                    break label55;
                                }
                            }

                            execStep581(instance, player);
                        }

                        if (((AutoBrewModule)instance).state501 == null) {
                            if (evalCheck113(instance)) {
                                execStep486(instance);
                            }

                            return;
                        }

                        if (!((AutoBrewModule)instance).enabled399) {
                            return;
                        }

                        AutoBrewModule.Kind obj6 = AutoBrewModule.Target.readKind((AutoBrewModule.Target)((AutoBrewModule)instance).state501);
                        AutoBrewModule.Kind water2 = AutoBrewModule.Kind.WATER;
                        boolean flag = obj6 == water2;
                        Object obj7 = resolveObject325(instance, player, flag);
                        if (obj7 != null) {
                            Object obj8 = ((AutoBrewModule)instance).state501;
                            if (AutoBrewModule.Target.evalCheck57(player, obj7, obj8)) {
                                AutoBrewModule.Kind obj9 = AutoBrewModule.Target.readKind((AutoBrewModule.Target)((AutoBrewModule)instance).state501);
                                AutoBrewModule.Kind water3 = AutoBrewModule.Kind.WATER;
                                if (obj9 == water3) {
                                    execStep420(instance, obj, player);
                                } else {
                                    execStep36(instance, obj, player, obj7);
                                }

                                return;
                            }
                        }

                        return;
                    }
                }

                ((AutoBrewModule)instance).state501 = null;
                if (!((AutoBrewModule)instance).isEnabled()) {
                    execStep581(instance, player);
                }

                return;
            }
        }
        }

    public void beforeMovement(Minecraft var1_arg, LocalPlayer var2_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = var2_arg;
        PlayerInputOverride.resetImpl(((AutoBrewModule)instance).playerInputOverride2);
        if (evalCheck124(instance, obj, obj2)) {
            if (ModuleRegistry.evalCheck337(instance, obj, obj2)) {
                ((AutoBrewModule)instance).enabled399 = false;
                ((AutoBrewModule)instance).state501 = null;
            } else {
                if (!((AutoBrewModule)instance).isEnabled()) {
                    AutoBrewModule.Phase obj3 = ((AutoBrewModule)instance).phase11;
                    AutoBrewModule.Phase idle = AutoBrewModule.Phase.IDLE;
                    if (obj3 == idle) {
                        ((AutoBrewModule)instance).state501 = null;
                    }
                }

                execStep217(instance, obj2);
                if (((AutoBrewModule)instance).enabled399) {
                    PlayerInputOverride obj4 = ((AutoBrewModule)instance).playerInputOverride2;
                    float f = ((AutoBrewModule)instance).ratio1313;
                    float f2 = ((AutoBrewModule)instance).ratio1314;
                    PlayerInputOverride.execStep128(obj4, obj2, f, f2, true);
                }
            }
        }
        }

    public void afterPhysics(Minecraft var1_arg, LocalPlayer var2_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = var2_arg;
        PlayerInputOverride.restoreRotationImpl(((AutoBrewModule)instance).playerInputOverride2);
        }

    public void prepareMovementInput(Minecraft var1_arg, LocalPlayer var2_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = var2_arg;
        PlayerInputOverride.execStep852(((AutoBrewModule)instance).playerInputOverride2, obj2);
        }

    public void correctMovementInput(Minecraft var1_arg, LocalPlayer var2_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = var2_arg;
        PlayerInputOverride.execStep702(((AutoBrewModule)instance).playerInputOverride2, obj2);
        }

    public void beforeSync(Minecraft var1_arg, LocalPlayer var2_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = var2_arg;
        if (evalCheck124(instance, obj, obj2) && ((AutoBrewModule)instance).enabled399 && !ModuleRegistry.evalCheck337(instance, obj, obj2)) {
            float obj3 = ((AutoBrewModule)instance).ratio1317;
            float f = ((AutoBrewModule)instance).ratio1313;
            float f2 = ((AutoBrewModule)instance).ratio1317;
            float f3 = Mth.wrapDegrees(f - f2);
            float f4 = obj3 + f3;
            ((AutoBrewModule)instance).ratio1313 = f4;
            PlayerInputOverride playerInputOverride = ((AutoBrewModule)instance).playerInputOverride2;
            float f5 = ((AutoBrewModule)instance).ratio1313;
            float f6 = ((AutoBrewModule)instance).ratio1314;
            PlayerInputOverride.execStep128(playerInputOverride, obj2, f5, f6, false);
        }
        }

    public void afterSync(Minecraft var1_arg, LocalPlayer var2_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = var2_arg;
        PlayerInputOverride.restoreRotationImpl(((AutoBrewModule)instance).playerInputOverride2);
        PlayerInputOverride.restoreMovementImpl(((AutoBrewModule)instance).playerInputOverride2);
        }

    public void onRotationSent(Minecraft mc, LocalPlayer player, float f, float f2) {
        onRotationSentImpl(this, mc, player, f, f2);
    }

    public void submit(LevelRenderContext levelRenderContext) {
        submitImpl(this, levelRenderContext);
    }

    public static String formatTime(long l) {
        return (String)formatTimeImpl(l);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        extractRenderStateImpl(this, graphics, deltaTracker);
    }

    private static void lmb_fill_0(Minecraft var0_arg, LocalPlayer var1_arg, int i, int i2) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
        int containerId = ((LocalPlayer)obj2).inventoryMenu.containerId;
        ContainerInput swap = ContainerInput.SWAP;
        gameMode.handleContainerInput(containerId, i, i2, swap, (Player)obj2);
        }

    private boolean lmb_needsWater_0(ItemStack var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        int i = AutoBrewModule.Place.calcNum23(obj, obj2);
        return i == 0;
        }

    private boolean lmb_lackingText_0(ItemStack var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        int i = AutoBrewModule.Place.calcNum23(obj, obj2);
        return i == 0;
        }

    private static int lmb_chooseTarget_1(LocalPlayer var0_arg, BlockPos var1_arg, BlockPos var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Vec3 eyePosition = ((LocalPlayer)obj).getEyePosition();
        double d = ((BlockPos)obj2).distToCenterSqr(eyePosition);
        Vec3 eyePosition2 = ((LocalPlayer)obj).getEyePosition();
        double d2 = ((BlockPos)obj3).distToCenterSqr(eyePosition2);
        return Double.compare(d, d2);
        }

    private boolean lmb_chooseTarget_0(ItemStack var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        int i = AutoBrewModule.Place.calcNum23(obj, obj2);
        return i == 0;
        }

    private boolean lmb_lacking_0(ItemStack var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        int i = AutoBrewModule.Place.calcNum23(obj, obj2);
        return i == 0;
        }

    private boolean lmb_thirsty_0(ItemStack var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        int i = AutoBrewModule.Place.calcNum23(obj, obj2);
        return i == 0;
        }

    private static boolean lmb_planChest_4(Item var0_arg, ItemStack var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((ItemStack)obj2).is((Item)obj);
        }

    private static boolean lmb_planChest_3(ItemStack var0_arg) {
        Object obj = var0_arg;
        Item glassBottle = Items.GLASS_BOTTLE;
        if (((ItemStack)obj).is(glassBottle)) {
            return true;
        }

        Holder water = Potions.WATER;
        return runStep330(obj, water);
        }

    private boolean lmb_planChest_2(ItemStack var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        int i = AutoBrewModule.Place.calcNum23(obj, obj2);
        return i == 0;
        }

    private static boolean lmb_planChest_1(ItemStack var0_arg) {
        Object obj = var0_arg;
        Item glassBottle = Items.GLASS_BOTTLE;
        return ((ItemStack)obj).is(glassBottle);
        }

    private static boolean lmb_planChest_0(ItemStack var0_arg) {
        Object obj = var0_arg;
        Holder water = Potions.WATER;
        return runStep330(obj, water);
        }

    private boolean lmb_chooseInput_2(ItemStack var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        int i = AutoBrewModule.Place.calcNum23(obj, obj2);
        return i == 0;
        }

    private boolean lmb_chooseInput_0(int i, LocalPlayer var2_arg, ItemStack var3_arg) {
        Object obj = this;
        Object obj2 = var2_arg;
        Object obj3 = var3_arg;
        if (AutoBrewModule.Place.calcNum23(obj, obj3) != i) {
            return false;
        }

        Stream obj4 = ((List)resolveObject437(obj, obj3, obj2)).stream();
        Predicate pred = resolvePredicate4((LocalPlayer)obj2);
        return obj4.anyMatch(pred);
        }

    private static boolean lmb_chooseInput_1(LocalPlayer var0_arg, Item var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        int i = calcNum156(obj, obj2);
        return i > 0;
        }

    private static boolean lmb_planStand_2(Item var0_arg, ItemStack var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((ItemStack)obj2).is((Item)obj);
        }

    private static boolean lmb_planStand_1(ItemStack var0_arg, ItemStack var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ItemStack.isSameItemSameComponents((ItemStack)obj2, (ItemStack)obj);
        }

    private static boolean lmb_planStand_0(ItemStack var0_arg) {
        Object obj = var0_arg;
        Item blazePowder = Items.BLAZE_POWDER;
        return ((ItemStack)obj).is(blazePowder);
        }

    private static AutoBrewModule.ChestState lmb_chest_0(BlockPos var0_arg) {
        Object obj = var0_arg;
        return (AutoBrewModule.ChestState)(new AutoBrewModule.ChestState());
        }

    private static AutoBrewModule.StandState lmb_state_0(BlockPos var0_arg) {
        Object obj = var0_arg;
        return (AutoBrewModule.StandState)(new AutoBrewModule.StandState());
        }

    private static void lmb_drinkInvisibility_0(Minecraft var0_arg, LocalPlayer var1_arg, int i, int i2) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
        int containerId = ((LocalPlayer)obj2).inventoryMenu.containerId;
        ContainerInput swap = ContainerInput.SWAP;
        gameMode.handleContainerInput(containerId, i, i2, swap, (Player)obj2);
        }

    private static boolean lmb_count_0(Item var0_arg, ItemStack var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((ItemStack)obj2).is((Item)obj);
        }

    private static Item lmb_ingredientsFor_0(AutoBrewModule.Recipe var0_arg) {
        Object obj = var0_arg;
        return (Item)(AutoBrewModule.Step.readIngredient(((AutoBrewModule.Recipe)obj).stepArray[0]));
        }

    private int lmb_startable_1(AutoBrewModule.Recipe var1_arg, AutoBrewModule.Recipe var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Map map = ((AutoBrewModule)obj).table89;
        Integer i = 0;
        Object orDefault = map.getOrDefault(obj2, i);
        int i2 = (Integer)orDefault;
        Map map2 = ((AutoBrewModule)obj).table89;
        Integer i3 = 0;
        Object orDefault2 = map2.getOrDefault(obj3, i3);
        int i4 = (Integer)orDefault2;
        return Integer.compare(i2, i4);
        }

    private static boolean lmb_startable_0(LocalPlayer var0_arg, AutoBrewModule.Recipe var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Item item = AutoBrewModule.Step.readIngredient(((AutoBrewModule.Recipe)obj2).stepArray[0]);
        int i = calcNum156(obj, item);
        return i == 0;
        }

    private int lmb_places_0(List var1_arg, AutoBrewModule.Place var2_arg, AutoBrewModule.Place var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        int i = AutoBrewModule.Place.calcNum128(obj, obj3, obj2);
        int i2 = AutoBrewModule.Place.calcNum128(obj, obj4, obj2);
        return Integer.compare(i, i2);
        }

    private void lmb_openRecipe_0(Minecraft var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Gui gui = ((Minecraft)obj2).gui;
        Screen screen2 = ((Minecraft)obj2).gui.screen();
        AutoBrewScreen autoBrewScreen = new AutoBrewScreen((AutoBrewModule)obj, screen2);
        gui.setScreen(autoBrewScreen);
        }

    private static boolean lmb_estimate_0(ItemStack var0_arg) {
        Object obj = var0_arg;
        BrewingRecipeChain.State water = BrewingRecipeChain.WATER;
        BrewingRecipeChain.State state = BrewingRecipeChain.of((ItemStack)obj);
        return BrewingRecipeChain.State.equalsImpl(water, state);
        }

    private static int lmb_laneOf_2(BlockPos var0_arg) {
        Object obj = var0_arg;
        return ((BlockPos)obj).getY();
        }

    private static int lmb_laneOf_1(BlockPos var0_arg) {
        Object obj = var0_arg;
        return ((BlockPos)obj).getZ();
        }

    private static int lmb_laneOf_0(BlockPos var0_arg) {
        Object obj = var0_arg;
        return ((BlockPos)obj).getX();
        }

    private void lmb_new_5() {
        Object obj = this;
        ((AutoBrewModule)obj).brewingRecipeChainArray = (BrewingRecipeChain[])null;
        }

    private boolean lmb_new_4() {
        Object obj = this;
        if (customImpl(obj)) {
            return false;
        }

        Object healingIIValue = ((AutoBrewModule)obj).healingIISetting.getValue();
        return (Boolean)healingIIValue;
        }

    private boolean lmb_new_3() {
        Object obj = this;
        if (customImpl(obj)) {
            return false;
        }

        Object invisibilityValue = ((AutoBrewModule)obj).invisibilitySetting.getValue();
        return (Boolean)invisibilityValue;
        }

    private boolean lmb_new_2() {
        Object obj = this;
        boolean customResult = customImpl(obj);
        return !customResult;
        }

    private static String lmb_new_1() {
        return (String)(BrewAimRecorder.networkStateImpl(BrewAimRecorder.INSTANCE));
        }

    private static String lmb_new_0() {
        boolean recordingResult = BrewAimRecorder.recordingImpl(BrewAimRecorder.INSTANCE);
        String str;
        if (recordingResult) {
            str = "Стоп";
        } else {
            str = "Записать";
        }

        return (String)(str);
        }

    private static Supplier<String> resolveSupplier74(AutoBrewModule autoBrewModule) {
        return makeReturn234(autoBrewModule);
    }

    private static Runnable resolveRunnable5(AutoBrewModule autoBrewModule) {
        return makeReturn235(autoBrewModule);
    }

    private static Supplier<String> resolveSupplier73() {
        return ((Supplier)(() -> AutoBrewModule.readValue486()));
    }

    private static Runnable resolveRunnable234(BrewAimRecorder brewAimRecorder) {
        return makeReturn236(brewAimRecorder);
    }

    private static Supplier<String> resolveSupplier42() {
        return ((Supplier)(() -> AutoBrewModule.readValue487()));
    }

    private static Runnable resolveRunnable13(BrewAimRecorder brewAimRecorder) {
        return makeReturn237(brewAimRecorder);
    }

    private static Runnable resolveRunnable238(BrewAimRecorder brewAimRecorder) {
        return makeReturn238(brewAimRecorder);
    }

    private static BooleanSupplier resolveBooleanSupplier12(AutoBrewModule autoBrewModule) {
        return makeReturn239(autoBrewModule);
    }

    private static BooleanSupplier resolveBooleanSupplier58(AutoBrewModule autoBrewModule) {
        return makeReturn240(autoBrewModule);
    }

    private static BooleanSupplier resolveBooleanSupplier75(AutoBrewModule autoBrewModule) {
        return makeReturn241(autoBrewModule);
    }

    private static BooleanSupplier resolveBooleanSupplier48(AutoBrewModule autoBrewModule) {
        return makeReturn242(autoBrewModule);
    }

    private static Runnable resolveRunnable20(AutoBrewModule autoBrewModule) {
        return makeReturn243(autoBrewModule);
    }

    private static ToIntFunction resolveToIntFunction15() {
        return ((ToIntFunction)((_p0) -> AutoBrewModule.readValue492((BlockPos)_p0)));
    }

    private static ToIntFunction resolveToIntFunction19() {
        return ((ToIntFunction)((_p0) -> AutoBrewModule.readValue493((BlockPos)_p0)));
    }

    private static ToIntFunction resolveToIntFunction21() {
        return ((ToIntFunction)((_p0) -> AutoBrewModule.readValue494((BlockPos)_p0)));
    }

    private static BiFunction<Integer, Integer, Integer> resolveBiFunction5() {
        return ((BiFunction)((_p0, _p1) -> new Integer(Integer.sum(((Integer)_p0).intValue(), ((Integer)_p1).intValue()))));
    }

    private static Predicate<ItemStack> resolvePredicate158() {
        return ((Predicate)((_p0) -> AutoBrewModule.readValue495((ItemStack)_p0)));
    }

    private static Runnable resolveRunnable253(AutoBrewModule autoBrewModule, Minecraft mc) {
        return makeReturn244(autoBrewModule, mc);
    }

    private static Comparator<AutoBrewModule.Place> resolveComparator(AutoBrewModule autoBrewModule, List list) {
        return makeReturn245(autoBrewModule, list);
    }

    private static Predicate<AutoBrewModule.Recipe> resolvePredicate72(LocalPlayer player) {
        return makeReturn246(player);
    }

    private static Comparator<AutoBrewModule.Recipe> resolveComparator6(AutoBrewModule autoBrewModule) {
        return makeReturn247(autoBrewModule);
    }

    private static Function<AutoBrewModule.Recipe, Item> resolveFunction18() {
        return ((Function)((_p0) -> AutoBrewModule.readValue499((AutoBrewModule.Recipe)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate105(Item item) {
        return makeReturn248(item);
    }

    private static Runnable resolveRunnable215(Minecraft mc, LocalPlayer player, int i, int i2) {
        return makeReturn249(mc, player, i, i2);
    }

    private static Function<BlockPos, AutoBrewModule.StandState> resolveFunction6() {
        return ((Function)((_p0) -> AutoBrewModule.readValue501((BlockPos)_p0)));
    }

    private static Function<BlockPos, AutoBrewModule.ChestState> resolveFunction33() {
        return ((Function)((_p0) -> AutoBrewModule.readValue502((BlockPos)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate25() {
        return ((Predicate)((_p0) -> AutoBrewModule.readValue504((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate71(ItemStack stack) {
        return makeReturn250(stack);
    }

    private static Predicate<Item> resolvePredicate142(ItemStack stack) {
        return makeReturn251(stack);
    }

    private static Predicate<ItemStack> resolvePredicate11(Item item) {
        return makeReturn252(item);
    }

    private static Predicate<ItemStack> resolvePredicate31(AutoBrewModule autoBrewModule, int i, LocalPlayer player) {
        return makeReturn253(autoBrewModule, i, player);
    }

    private static Predicate<ItemStack> resolvePredicate183(AutoBrewModule autoBrewModule) {
        return makeReturn254(autoBrewModule);
    }

    private static BiFunction<Integer, Integer, Integer> resolveBiFunction4() {
        return ((BiFunction)((_p0, _p1) -> new Integer(Integer.sum(((Integer)_p0).intValue(), ((Integer)_p1).intValue()))));
    }

    private static Predicate<ItemStack> resolvePredicate9() {
        return ((Predicate)((_p0) -> AutoBrewModule.readValue509((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate212() {
        return ((Predicate)((_p0) -> AutoBrewModule.readValue510((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate185(AutoBrewModule autoBrewModule) {
        return makeReturn255(autoBrewModule);
    }

    private static Predicate<ItemStack> resolvePredicate219(AutoBrewModule autoBrewModule) {
        return makeReturn256(autoBrewModule);
    }

    private static Predicate<ItemStack> resolvePredicate8() {
        return ((Predicate)((_p0) -> AutoBrewModule.readValue513((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate220(Item item) {
        return makeReturn257(item);
    }

    private static Predicate<ItemStack> resolvePredicate228(AutoBrewModule autoBrewModule) {
        return makeReturn258(autoBrewModule);
    }

    private static Predicate<ItemStack> resolvePredicate36(AutoBrewModule autoBrewModule) {
        return makeReturn259(autoBrewModule);
    }

    private static Predicate<ItemStack> resolvePredicate82(AutoBrewModule autoBrewModule) {
        return makeReturn260(autoBrewModule);
    }

    private static Predicate<ItemStack> resolvePredicate167(AutoBrewModule autoBrewModule) {
        return makeReturn261(autoBrewModule);
    }

    private static Comparator<BlockPos> resolveComparator10(LocalPlayer player) {
        return makeReturn262(player);
    }

    private static Predicate<ItemStack> resolvePredicate6(AutoBrewModule autoBrewModule) {
        return makeReturn263(autoBrewModule);
    }

    private static Predicate<ItemStack> resolvePredicate141(AutoBrewModule autoBrewModule) {
        return makeReturn264(autoBrewModule);
    }

    private static Runnable resolveRunnable128(Minecraft mc, LocalPlayer player, int i, int i2) {
        return makeReturn265(mc, player, i, i2);
    }

    private static Predicate<Item> resolvePredicate4(LocalPlayer player) {
        return makeReturn266(player);
    }

    public static Object chainImpl(Object instance, int i) {
        if (((AutoBrewModule)instance).brewingRecipeChainArray == null) {
            BrewingRecipeChain[] obj = new BrewingRecipeChain[2];
            BrewingRecipeChain brewingRecipeChain = BrewingRecipeChain.build((List)laidImpl(instance, 0));
            obj[0] = brewingRecipeChain;
            BrewingRecipeChain brewingRecipeChain2 = BrewingRecipeChain.build((List)laidImpl(instance, 1));
            obj[1] = brewingRecipeChain2;
            ((AutoBrewModule)instance).brewingRecipeChainArray = obj;
        }

        return ((AutoBrewModule)instance).brewingRecipeChainArray[i];
    }

    public static boolean customImpl(Object instance) {
        Object modeValue = ((AutoBrewModule)instance).modeSetting.getValue();
        return "Custom".equals(modeValue);
    }

    public static Object estimateImpl(Object instance) {
        LocalPlayer player = Minecraft.getInstance().player;
        Object obj = resolveObject628(instance);
        int i = ((List)obj).size();
        int[] ints = new int[i];
        if (player != null && !((List)obj).isEmpty()) {
            HashMap obj2 = new HashMap();

            for (Object obj3 : (List)obj) {
                for (Object obj4 : (List)BrewingRecipeChain.reagentsImpl((BrewingRecipeChain)obj3)) {
                    Item obj5 = (Item)obj4;
                    Integer i2 = 1;
                    BiFunction biFunction = resolveBiFunction5();
                    obj2.merge(obj5, i2, biFunction);
                }
            }

            int maxValue = Integer.MAX_VALUE;

            for (Object obj6 : obj2.entrySet()) {
                Entry obj7 = (Entry)obj6;
                Object key = obj7.getKey();
                Item item = (Item)key;
                int i3 = calcNum156(player, item);
                Object obj8 = obj7.getValue();
                int i4 = (Integer)obj8;
                int i5 = i3 / i4;
                maxValue = Math.min(maxValue, i5);
            }

            Item glassBottle = Items.GLASS_BOTTLE;
            int i6 = calcNum156(player, glassBottle);
            Predicate pred = resolvePredicate158();
            int i7 = calcNum94(player, pred);
            int i8 = i6 + i7;
            int i9 = ((List)obj).size();
            int i10 = 3 * i9;
            int i11 = i8 / i10;
            int i12 = Math.min(maxValue, i11);
            int i13 = Math.max(0, i12) * 3;
            Arrays.fill(ints, i13);
            return ints;
        } else {
            return ints;
        }
    }

    public static void extractRenderStateImpl(Object instance, Object obj, Object obj2) {
        Object obj3 = instance;
        Object obj4 = obj;
        if (!ModuleSuspension.isSuspended()) {
            Minecraft minecraft = Minecraft.getInstance();
            if (((AutoBrewModule)instance).isEnabled()) {
                LocalPlayer player = minecraft.player;
                Object obj5 = ((AutoBrewModule)instance).state500;
                if (player == obj5 && minecraft.level != null && !((AutoBrewModule)instance).table87.isEmpty()) {
                    WorldProjection obj6 = ((AutoBrewModule)instance).worldProjection2;
                    int i = ((GuiGraphicsExtractor)obj).guiWidth();
                    int i2 = ((GuiGraphicsExtractor)obj).guiHeight();
                    if (!obj6.capture(minecraft, i, i2)) {
                        return;
                    }

                    int obj7 = ((GuiGraphicsExtractor)obj).guiWidth();
                    int i3 = ((GuiGraphicsExtractor)obj).guiHeight();
                    float f = HudRenderer.scale(obj7, i3);
                    LocalPlayer player2 = minecraft.player;
                    Object obj8 = resolveObject9(instance, player2);

                    for (Object obj9 : ((AutoBrewModule)instance).table87.entrySet()) {
                        Entry obj10 = (Entry)obj9;
                        Object obj11 = obj10.getValue();
                        AutoBrewModule.StandState standState = (AutoBrewModule.StandState)obj11;
                        Object obj12 = resolveObject339(obj3, standState, obj8);
                        if (obj12 != null) {
                            Object key = obj10.getKey();
                            BlockPos pos = (BlockPos)key;
                            WorldProjection worldProjection = ((AutoBrewModule)obj3).worldProjection2;
                            double d = pos.getX() + 0.5;
                            double d2 = pos.getY() + 0.5;
                            double d3 = pos.getZ() + 0.5;
                            Vector3f vector3f = ((AutoBrewModule)obj3).vector3f13;
                            if (worldProjection.project(d, d2, d3, vector3f)) {
                                WorldProjection obj13 = ((AutoBrewModule)obj3).worldProjection2;
                                double d4 = pos.getX() + 0.5;
                                double d5 = pos.getY() + 0.5;
                                double d6 = pos.getZ() + 0.5;
                                float f2 = (float)Math.sqrt(obj13.distanceSquared(d4, d5, d6));
                                float f3 = 13.0F * f;
                                float f4 = f2 / 8.0F;
                                float f5 = Mth.clamp(1.5F - f4, 0.8F, 1.3F);
                                float f6 = f3 * f5;
                                float f7 = HudDrawing.invoke6((String)obj12, f6);
                                float f8 = f6 * 0.45F;
                                float f9 = f6 * 1.45F;
                                float x = ((AutoBrewModule)obj3).vector3f13.x;
                                float f10 = f7 / 2.0F;
                                float f11 = x - f10;
                                float y = ((AutoBrewModule)obj3).vector3f13.y;
                                float f12 = f9 / 2.0F;
                                float f13 = y - f12;
                                GuiShapeRenderer instance2 = GuiShapeRenderer.INSTANCE;
                                float f14 = f11 - f8;
                                float f15 = f8 * 2.0F;
                                float f16 = f7 + f15;
                                float f17 = f9 * 0.3F;
                                instance2.render191((GuiGraphicsExtractor)obj4, f14, f13, f16, f9, f17, -1341453036);
                                float f18 = (f9 - f6) / 2.0F;
                                float f19 = f13 + f18;
                                Object obj14 = obj10.getValue();
                                AutoBrewModule.StandState standState2 = (AutoBrewModule.StandState)obj14;
                                int i4 = calcNum121(obj3, standState2);
                                int i5 = 0xFF000000 | i4;
                                HudDrawing.text((GuiGraphicsExtractor)obj4, (String)obj12, f11, f19, f6, i5);
                            }
                        }
                    }

                    return;
                }
            }
        }
    }

    public static Object formatTimeImpl(long l) {
        long obj = l / 2L;
        if (Long.compare(obj, 600L) >= 0) {
            long obj2 = obj / 600L;
            Object[] args = new Object[1];
            Long l2 = obj / 10L % 60L;
            args[0] = l2;
            String str = String.format("%02d", args);
            return (obj2 + ":" + str);
        } else {
            long obj3 = obj / 10L;
            long l3 = obj % 10L;
            return (obj3 + "." + l3);
        }
    }

    public static boolean isFinishedImpl(Object instance, Object obj) {
        Object obj2 = obj;
        if (customImpl(instance)) {
            for (Object obj3 : (List)resolveObject122(instance)) {
                boolean obj4 = BrewingRecipeChain.isResultImpl((BrewingRecipeChain)obj3, obj2);
                if (obj4) {
                    return true;
                }
            }

            return false;
        } else {
            if (AutoBrewModule.Step.resolveObject351(obj) != null) {
                return true;
            }

            Object obj5 = resolveObject142(instance, obj);
            return obj5 != null && AutoBrewModule.Place.resolveObject556(instance, obj5) == null;
        }
    }

    public static Object laidImpl(Object instance, int i) {
        return BrewingRecipeChain.parseReagents((String)((Object[])resolveObject491(instance))[i]);
    }

    public static void onDisableImpl(Object instance) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player != null) {
            AutoBrewModule.Phase obj = ((AutoBrewModule)instance).phase11;
            AutoBrewModule.Phase container = AutoBrewModule.Phase.CONTAINER;
            if (obj == container) {
                int containerId = player.containerMenu.containerId;
                int i = ((AutoBrewModule)instance).count1002;
                if (containerId == i) {
                    player.closeContainer();
                }
            }
        }

        execStep778(instance, minecraft, player);
        execStep581(instance, player);
        ((AutoBrewModule)instance).state501 = null;
        AutoBrewModule.Phase idle = AutoBrewModule.Phase.IDLE;
        ((AutoBrewModule)instance).phase11 = idle;
        ((AutoBrewModule)instance).arrayDeque11.clear();
    }

    public static void onRotationSentImpl(Object instance, Object obj, Object obj2, float f, float f2) {
        if (((Minecraft)obj).player == obj2) {
            ((AutoBrewModule)instance).ratio1317 = f;
            ((AutoBrewModule)instance).ratio1318 = f2;
        }
    }

    public static void recordTickImpl(Object obj) {
        if (((Minecraft)obj).player != null && ((Minecraft)obj).level != null && BrewAimRecorder.recordingImpl(BrewAimRecorder.INSTANCE)) {
            BrewAimRecorder instance = BrewAimRecorder.INSTANCE;
            LocalPlayer player = ((Minecraft)obj).player;
            BrewAimRecorder.recordTickImpl(instance, obj, player);
        }
    }

    public static void setLaidImpl(Object instance, int i, Object obj) {
        Object obj2 = resolveObject491(instance);
        String str = BrewingRecipeChain.formatReagents((List)obj);
        ((Object[])obj2)[i] = str;
        if (((String)((Object[])obj2)[0]).isEmpty() && !((String)((Object[])obj2)[1]).isEmpty()) {
            Object obj3 = ((Object[])obj2)[1];
            ((Object[])obj2)[0] = obj3;
            ((Object[])obj2)[1] = "";
        }

        StringSetting recipeSetting = ((AutoBrewModule)instance).recipeSetting;
        boolean empty = ((String)((Object[])obj2)[1]).isEmpty();
        Object obj4;
        if (empty) {
            obj4 = ((Object[])obj2)[0];
        } else {
            Object obj5 = ((Object[])obj2)[0];
            Object obj6 = ((Object[])obj2)[1];
            obj4 = (obj5 + "|" + obj6);
        }

        recipeSetting.setValue((String)obj4);
        ((AutoBrewModule)instance).brewingRecipeChainArray = (BrewingRecipeChain[])null;
    }

    public static void submitImpl(Object instance, Object obj) {
        Object obj2 = instance;
        if (!ModuleSuspension.isSuspended()) {
            Minecraft minecraft = Minecraft.getInstance();
            if (((AutoBrewModule)instance).isEnabled()) {
                LocalPlayer player = minecraft.player;
                Object obj3 = ((AutoBrewModule)instance).state500;
                if (player == obj3 && minecraft.level != null && !((AutoBrewModule)instance).table87.isEmpty()) {
                    Vec3 pos = ((LevelRenderContext)obj).levelState().cameraRenderState.pos;
                    int i = ((AutoBrewModule)instance).table87.size();
                    int i2 = i * 24 * 3;
                    float[] floats = new float[i2];
                    int i3 = i * 24 * 2;
                    float[] floats2 = new float[i3];
                    int i4 = i * 24;
                    int[] ints = new int[i4];
                    int i5 = 0;

                    for (Object obj4 : ((AutoBrewModule)instance).table87.entrySet()) {
                        Entry obj5 = (Entry)obj4;
                        Object key = obj5.getKey();
                        BlockPos pos2 = (BlockPos)key;
                        AABB aabb = new AABB(pos2);
                        double d = -pos.x;
                        double d2 = -pos.y;
                        double d3 = -pos.z;
                        AABB box = aabb.move(d, d2, d3);
                        double d4 = Math.sqrt(pos2.distToCenterSqr(pos)) * 6.0E-4;
                        double d5 = 0.004 + d4;
                        AABB box2 = box.inflate(d5);
                        Object obj6 = obj5.getValue();
                        boolean flag = ((AutoBrewModule.StandState)obj6).enabled394;
                        float f;
                        if (flag) {
                            f = 0.55F;
                        } else {
                            f = 0.22F;
                        }

                        Object obj7 = obj5.getValue();
                        AutoBrewModule.StandState standState = (AutoBrewModule.StandState)obj7;
                        int i6 = calcNum121(obj2, standState);
                        int i7 = RenderColors.withOpacity(f, i6);
                        int[][] ints2 = countArray50;
                        int length = Array.getLength(ints2);

                        for (int i8 = 0; i8 < length; i8++) {
                            Object obj8 = ((Object[])ints2)[i8];

                            for (int i9 = 0; i9 < 4; i9++) {
                                int obj9 = ((int[])obj8)[i9];
                                int i10 = i5 * 3;
                                int i11 = obj9 & 4;
                                double d6;
                                if (i11 != 0) {
                                    d6 = box2.maxX;
                                } else {
                                    d6 = box2.minX;
                                }

                                float obj10 = (float)d6;
                                floats[i10] = obj10;
                                int i12 = i5 * 3 + 1;
                                int i13 = obj9 & 2;
                                double d7;
                                if (i13 != 0) {
                                    d7 = box2.maxY;
                                } else {
                                    d7 = box2.minY;
                                }

                                float obj11 = (float)d7;
                                floats[i12] = obj11;
                                int i14 = i5 * 3 + 2;
                                int i15 = obj9 & 1;
                                double d8;
                                if (i15 != 0) {
                                    d8 = box2.maxZ;
                                } else {
                                    d8 = box2.minZ;
                                }

                                float obj12 = (float)d8;
                                floats[i14] = obj12;
                                int i16 = i5 * 2;
                                float f2;
                                if (i9 != 1 && i9 != 2) {
                                    f2 = 0.0F;
                                } else {
                                    f2 = 1.0F;
                                }

                                floats2[i16] = f2;
                                int i17 = i5 * 2 + 1;
                                float f3;
                                if (i9 >= 2) {
                                    f3 = 1.0F;
                                } else {
                                    f3 = 0.0F;
                                }

                                floats2[i17] = f3;
                                int i18 = i5++;
                                ints[i18] = i7;
                            }
                        }
                    }

                    SubmitNodeCollector obj13 = ((LevelRenderContext)obj).submitNodeCollector();
                    PoseStack poseStack2 = ((LevelRenderContext)obj).poseStack();
                    RenderType renderType = ClientRenderTypes.glowCube();
                    ClientRenderTypes.submitQuads(obj13, poseStack2, renderType, floats, floats2, ints, 0, i5);
                    return;
                }
            }
        }

    }

    public static void tickImpl(Object instance, Object obj) {
        LocalPlayer player = ((Minecraft)obj).player;
        if (player != null && ((Minecraft)obj).level != null && ((Minecraft)obj).gameMode != null) {
            Object obj2 = ((AutoBrewModule)instance).state500;
            if (player != obj2) {
                execStep871(instance);
                ((AutoBrewModule)instance).state500 = player;
                float yRot = player.getYRot();
                ((AutoBrewModule)instance).ratio1317 = yRot;
                float xRot = player.getXRot();
                ((AutoBrewModule)instance).ratio1318 = xRot;
            }

            long obj3 = ((AutoBrewModule)instance).stamp346 + 1L;
            ((AutoBrewModule)instance).stamp346 = obj3;
            if (BrewAimRecorder.recordingImpl(BrewAimRecorder.INSTANCE)) {
                AutoBrewModule.Phase obj4 = ((AutoBrewModule)instance).phase11;
                AutoBrewModule.Phase idle = AutoBrewModule.Phase.IDLE;
                if (obj4 != idle) {
                    AutoBrewModule.Phase idle2 = AutoBrewModule.Phase.IDLE;
                    ((AutoBrewModule)instance).phase11 = idle2;
                    ((AutoBrewModule)instance).state502 = null;
                    ((AutoBrewModule)instance).arrayDeque11.clear();
                }

                ((AutoBrewModule)instance).state501 = null;
            } else {
                if (Long.compare(((AutoBrewModule)instance).stamp346 % 10L, 1L) == 0) {
                    execStep28(instance, player);
                }

                execStep787(instance, obj, player);
                int i = ((AutoBrewModule)instance).phase11.ordinal();
                switch (i) {
                    case 1:
                        execStep536(instance, obj, player);
                        break;
                    case 2:
                        execStep198(instance, obj, player);
                }

                ((AutoBrewModule)instance).count1007 = -1;
            }
        }
    }

    public static Object resolveObject9(Object obj, Object obj2) {
        Object obj3 = obj2;
        ArrayList list = new ArrayList();
        Predicate pred = resolvePredicate6((AutoBrewModule)obj);
        int i = calcNum94(obj2, pred);
        Item glassBottle = Items.GLASS_BOTTLE;
        int i2 = calcNum156(obj2, glassBottle);
        if (i + i2 == 0) {
            list.add("вода");
        }

        for (Object obj4 : (Set)AutoBrewModule.Step.resolveObject445(obj)) {
            Item obj5 = (Item)obj4;
            if (calcNum156(obj3, obj5) == 0) {
                String string = obj5.getDefaultInstance().getHoverName().getString();
                list.add(string);
            }
        }

        if (list.size() <= 3) {
            return String.join(", ", list);
        }

        List obj6 = list.subList(0, 3);
        String str = String.join(", ", obj6);
        int i3 = list.size() - 3;
        return (str + " +" + i3);
    }

    public static void execStep28(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        double d = ((LocalPlayer)obj2).blockInteractionRange();
        Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
        int i = Mth.ceil(Math.max(d, 5.0)) + 1;
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        LinkedHashSet linkedHashSet2 = new LinkedHashSet();
        ((AutoBrewModule)obj).entries104.clear();
        BlockPos pos = BlockPos.containing(eyePosition);
        int i2 = -i;
        int i3 = -i;
        int i4 = -i;
        BlockPos pos2 = pos.offset(i2, i3, i4);
        BlockPos pos3 = BlockPos.containing(eyePosition).offset(i, i, i);

        for (Object obj5 : BlockPos.betweenClosed(pos2, pos3)) {
            BlockPos obj6 = (BlockPos)obj5;
            double d2 = Vec3.atCenterOf(obj6).distanceTo(eyePosition);
            double d3 = Math.max(d + 0.5, 5.0);
            int i5 = d2 != d3 ? (!Double.isNaN(d2) && !Double.isNaN(d3) ? Double.compare(d2, d3) : -1) : 0;
            if (i5 <= 0) {
                BlockState blockState2 = ((LocalPlayer)obj4).level().getBlockState(obj6);
                BlockPos pos4 = obj6.immutable();
                Block brewingStand = Blocks.BREWING_STAND;
                if (blockState2.is(brewingStand)) {
                    int obj7 = d2 != 5.0 ? (!Double.isNaN(d2) && !Double.isNaN(5.0) ? Double.compare(d2, 5.0) : 1) : 0;
                    if (obj7 <= 0) {
                        linkedHashSet.add(pos4);
                    }
                } else {
                    double obj8 = d + 0.5;
                    int i6 = d2 != obj8 ? (!Double.isNaN(d2) && !Double.isNaN(obj8) ? Double.compare(d2, obj8) : -1) : 0;
                    if (i6 <= 0) {
                        Block chest = Blocks.CHEST;
                        if (!blockState2.is(chest)) {
                            Block trappedChest = Blocks.TRAPPED_CHEST;
                            if (!blockState2.is(trappedChest)) {
                                Block barrel = Blocks.BARREL;
                                if (!blockState2.is(barrel)) {
                                    Block hopper2 = Blocks.HOPPER;
                                    if (blockState2.is(hopper2)) {
                                        linkedHashSet2.add(pos4);
                                    } else if (blockState2.getFluidState().isSource()) {
                                        FluidState fluidState = blockState2.getFluidState();
                                        TagKey water = FluidTags.WATER;
                                        if (fluidState.is(water)) {
                                            ((AutoBrewModule)obj3).entries104.add(pos4);
                                        }
                                    }
                                    continue;
                                }
                            }
                        }

                        linkedHashSet2.add(pos4);
                    }
                }
            }
        }

        ((AutoBrewModule)obj3).table87.keySet().retainAll(linkedHashSet);

        for (Object obj9 : linkedHashSet) {
            BlockPos obj10 = (BlockPos)obj9;
            Object obj11 = resolveObject460(obj3, obj10);
            Object obj12 = resolveObject668(obj3, obj4, obj10, false);
            boolean flag = obj12 != null;
            ((AutoBrewModule.StandState)obj11).enabled394 = flag;
        }

        ((AutoBrewModule)obj3).table88.keySet().retainAll(linkedHashSet2);

        for (Object obj13 : linkedHashSet2) {
            BlockPos obj14 = (BlockPos)obj13;
            Object obj15 = resolveObject278(obj3, obj14);
            BlockState blockState = ((LocalPlayer)obj4).level().getBlockState(obj14);
            Block hopper = Blocks.HOPPER;
            boolean flag2 = blockState.is(hopper);
            ((AutoBrewModule.ChestState)obj15).enabled390 = flag2;
        }
    }

    public static void execStep36(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = obj2;
        Object obj6 = obj3;
        Object obj7 = obj4;
        if (!((LocalPlayer)obj3).isSecondaryUseActive() && ((Minecraft)obj2).gui.screen() == null) {
            PlayerInputOverride obj8 = ((AutoBrewModule)obj).playerInputOverride2;
            float f = ((AutoBrewModule)obj).ratio1317;
            float f2 = ((AutoBrewModule)obj).ratio1318;
            PlayerInputOverride.execStep128(obj8, obj3, f, f2, false);

            try {
                MultiPlayerGameMode gameMode = ((Minecraft)obj5).gameMode;
                InteractionHand mainHand = InteractionHand.MAIN_HAND;
                if (gameMode.useItemOn((LocalPlayer)obj6, mainHand, (BlockHitResult)obj7).consumesAction()) {
                    InteractionHand mainHand2 = InteractionHand.MAIN_HAND;
                    SwingAnimation attackAnimation = ((LocalPlayer)obj6).getMainHandItem().getAttackAnimation();
                    ((LocalPlayer)obj6).swing(mainHand2, attackAnimation, true);
                }
            } catch (Throwable failure) {
                PlayerInputOverride.restoreRotationImpl(((AutoBrewModule)obj).playerInputOverride2);
                throw Exceptions.rethrow(failure);
            }

            PlayerInputOverride.restoreRotationImpl(((AutoBrewModule)obj).playerInputOverride2);
            Object obj9 = ((AutoBrewModule)obj).state501;
            ((AutoBrewModule)obj).state502 = obj9;
            AutoBrewModule.Phase opening = AutoBrewModule.Phase.OPENING;
            ((AutoBrewModule)obj).phase11 = opening;
            ((AutoBrewModule)obj).count1006 = -1;
            ((AutoBrewModule)obj).count1005 = -1;
            long l = ((AutoBrewModule)obj).stamp346 + 40L;
            ((AutoBrewModule)obj).stamp347 = l;
        }


    }

    public static Object resolveObject67(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        Predicate pred = resolvePredicate82((AutoBrewModule)obj);
        int i = calcNum94(obj2, pred);
        boolean flag;
        if (i >= 3 || i > 0 && (calcNum117(obj2) <= 2 || evalCheck113(obj))) {
            flag = true;
        } else {
            flag = false;
        }

        boolean obj5 = evalCheck248(obj, obj2);
        boolean flag2;
        if (evalCheck192(obj, obj2) && calcNum117(obj2) > 0) {
            flag2 = true;
        } else {
            flag2 = false;
        }

        for (Object obj6 : ((AutoBrewModule)obj).table88.entrySet()) {
            Entry obj7 = (Entry)obj6;
            Object obj8 = obj7.getValue();
            AutoBrewModule.ChestState chestState = (AutoBrewModule.ChestState)obj8;
            if (chestState.enabled390) {
                Object fillBottlesValue2 = ((AutoBrewModule)obj3).fillBottlesSetting.getValue();
                if (!(Boolean)fillBottlesValue2 || !flag2) {
                    continue;
                }

                long obj9 = chestState.stamp343;
                long l = ((AutoBrewModule)obj3).stamp346;
                if (Long.compare(obj9, l) > 0) {
                    continue;
                }
            } else {
                label136: {
                    Object useChestValue = ((AutoBrewModule)obj3).useChestSetting.getValue();
                    if (!(Boolean)useChestValue) {
                        continue;
                    }

                    if (flag) {
                        long obj10 = chestState.stamp342;
                        long l2 = ((AutoBrewModule)obj3).stamp346;
                        if (Long.compare(obj10, l2) <= 0) {
                            break label136;
                        }
                    }

                    if (!obj5) {
                        continue;
                    }

                    long obj11 = chestState.stamp343;
                    long l3 = ((AutoBrewModule)obj3).stamp346;
                    if (Long.compare(obj11, l3) > 0) {
                        continue;
                    }
                }
            }

            Object key = obj7.getKey();
            BlockPos pos = (BlockPos)key;
            Object obj12 = resolveObject668(obj3, obj4, pos, false);
            if (obj12 != null) {
                AutoBrewModule.Kind chest = AutoBrewModule.Kind.CHEST;
                Object key2 = obj7.getKey();
                BlockPos pos2 = (BlockPos)key2;
                return new AutoBrewModule.Target(chest, pos2, (Vec3)obj12);
            }
        }

        AutoBrewModule.Target obj13 = null;
        Object fillBottlesValue = ((AutoBrewModule)obj3).fillBottlesSetting.getValue();
        if ((Boolean)fillBottlesValue && evalCheck254(obj3, obj4)) {
            for (Object obj14 : ((AutoBrewModule)obj3).entries104) {
                BlockPos obj15 = (BlockPos)obj14;
                Object obj16 = resolveObject668(obj3, obj4, obj15, true);
                if (obj16 != null) {
                    AutoBrewModule.Kind water = AutoBrewModule.Kind.WATER;
                    obj13 = new AutoBrewModule.Target(water, obj15, (Vec3)obj16);
                    break;
                }
            }
        }

        if (obj13 != null) {
            Predicate obj17 = resolvePredicate167((AutoBrewModule)obj3);
            if (calcNum94(obj4, obj17) < 3) {
                ((AutoBrewModule)obj3).enabled400 = true;
                return obj13;
            }
        }

        if (((AutoBrewModule)obj3).enabled400) {
            ((AutoBrewModule)obj3).enabled400 = false;

            for (Object obj18 : ((AutoBrewModule)obj3).table87.values()) {
                AutoBrewModule.StandState obj19 = (AutoBrewModule.StandState)obj18;
                if (obj19.enabled392) {
                    obj19.enabled392 = false;
                    long l4 = obj19.stamp344;
                    long l5 = ((AutoBrewModule)obj3).stamp346;
                    long l6 = Math.min(l4, l5);
                    obj19.stamp344 = l6;
                }
            }
        }

        Set obj20 = ((AutoBrewModule)obj3).table87.keySet();
        ArrayList list = new ArrayList(obj20);
        Comparator comparator = resolveComparator10((LocalPlayer)obj4);
        list.sort(comparator);
        boolean flag3 = evalCheck178(obj3, obj4);

        for (Object obj21 : list) {
            BlockPos obj22 = (BlockPos)obj21;
            Object obj23 = ((AutoBrewModule)obj3).table87.get(obj22);
            AutoBrewModule.StandState standState = (AutoBrewModule.StandState)obj23;
            if (!flag3 && !evalCheck24(obj4, obj22)) {
                standState.enabled392 = true;
                standState.enabled393 = false;
                standState.stamp345 = 0L;
            } else {
                long obj24 = standState.stamp344;
                long l7 = ((AutoBrewModule)obj3).stamp346;
                if (Long.compare(obj24, l7) <= 0) {
                    Object obj25 = resolveObject668(obj3, obj4, obj22, false);
                    if (obj25 != null) {
                        AutoBrewModule.Kind stand = AutoBrewModule.Kind.STAND;
                        return new AutoBrewModule.Target(stand, obj22, (Vec3)obj25);
                    }
                }
            }
        }

        return obj13;
    }

    public static Object resolveObject122(Object obj) {
        Object obj2 = resolveObject628(obj);
        if (((AutoBrewModule)obj).count1007 >= 0 && ((List)obj2).size() >= 2) {
            int obj3 = ((AutoBrewModule)obj).count1007;
            int i = ((List)obj2).size();
            int i2 = obj3 % i;
            Object obj4 = ((List)obj2).get(i2);
            return List.of((BrewingRecipeChain)obj4);
        } else {
            return obj2;
        }
    }

    public static Object resolveObject142(Object obj, Object obj2) {
        Object obj3 = resolveObject344(obj, obj2);
        boolean empty = ((List)obj3).isEmpty();
        AutoBrewModule.Place place;
        if (empty) {
            place = null;
        } else {
            Object first = ((List)obj3).getFirst();
            place = (AutoBrewModule.Place)first;
        }

        return place;
    }

    public static void execStep198(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        AbstractContainerMenu containerMenu = ((LocalPlayer)obj3).containerMenu;
        execStep713(obj);
        int containerId = containerMenu.containerId;
        int i = ((AutoBrewModule)obj).count1002;
        if (containerId == i && ((Minecraft)obj2).gui.screen() != null) {
            long obj7 = ((AutoBrewModule)obj).stamp346;
            long l = ((AutoBrewModule)obj).stamp348;
            if (Long.compare(obj7, l) >= 0) {
                if (!((AutoBrewModule)obj).isEnabled()) {
                    execStep250(obj, obj3, containerMenu, true, false);
                } else {
                    boolean clicks = BrewAimRecorder.hasClicksImpl(BrewAimRecorder.INSTANCE);
                    int i2;
                    if (clicks) {
                        i2 = 3;
                    } else {
                        i2 = 12;
                    }

                    while (i2 > 0) {
                        if (((AutoBrewModule)obj4).arrayDeque11.isEmpty()) {
                            if (containerMenu.getCarried().isEmpty()) {
                                if (((AutoBrewModule)obj4).count1003 >= 96) {
                                    execStep250(obj4, obj6, containerMenu, true, false);
                                    return;
                                }

                                boolean obj12 = containerMenu instanceof BrewingStandMenu;
                                Object obj14;
                                if (obj12) {
                                    BrewingStandMenu obj13 = (BrewingStandMenu)containerMenu;
                                    obj14 = resolveObject341(obj4, obj13, obj6);
                                } else {
                                    obj14 = resolveObject343(obj4, containerMenu, obj6);
                                }

                                if (obj14 == null) {
                                    execStep250(obj4, obj6, containerMenu, true, true);
                                    return;
                                }

                                if (((List)obj14).isEmpty()) {
                                    return;
                                }

                                ((AutoBrewModule)obj4).arrayDeque11.addAll((Collection)obj14);
                            } else {
                                int obj8 = -1;

                                for (Object obj9 : containerMenu.slots) {
                                    Slot obj10 = (Slot)obj9;
                                    if (obj8 < 0 && evalCheck181(obj10) && !obj10.hasItem()) {
                                        obj8 = obj10.index;
                                    }
                                }

                                if (obj8 < 0) {
                                    execStep250(obj4, obj6, containerMenu, true, false);
                                    return;
                                }

                                ArrayDeque obj11 = ((AutoBrewModule)obj4).arrayDeque11;
                                ContainerInput pickup = ContainerInput.PICKUP;
                                AutoBrewModule.Click click = new AutoBrewModule.Click(obj8, 0, pickup);
                                obj11.add(click);
                            }
                        }

                        Object obj15 = ((AutoBrewModule)obj4).arrayDeque11.poll();
                        AutoBrewModule.Click click2 = (AutoBrewModule.Click)obj15;
                        MultiPlayerGameMode gameMode = ((Minecraft)obj5).gameMode;
                        int containerId2 = containerMenu.containerId;
                        int i3 = AutoBrewModule.Click.readSlot(click2);
                        int i4 = AutoBrewModule.Click.readButton(click2);
                        ContainerInput containerInput = AutoBrewModule.Click.readInput(click2);
                        gameMode.handleContainerInput(containerId2, i3, i4, containerInput, (Player)obj6);
                        int i5 = ((AutoBrewModule)obj4).count1003 + 1;
                        ((AutoBrewModule)obj4).count1003 = i5;
                        i2--;
                    }

                    long obj16 = ((AutoBrewModule)obj4).stamp346;
                    int i6;
                    if (clicks) {
                        int obj17 = BrewAimRecorder.clickDelayImpl(BrewAimRecorder.INSTANCE) / 2;
                        i6 = Math.max(1, obj17);
                    } else {
                        i6 = 1;
                    }

                    long obj18 = i6;
                    long l2 = obj16 + obj18;
                    ((AutoBrewModule)obj4).stamp348 = l2;
                }
            }
        } else {
            execStep250(obj, obj3, null, false, false);
        }
    }

    public static void execStep217(Object obj, Object obj2) {
        AutoBrewModule.Phase obj3 = ((AutoBrewModule)obj).phase11;
        AutoBrewModule.Phase idle = AutoBrewModule.Phase.IDLE;
        boolean flag = obj3 != idle;
        if (((AutoBrewModule)obj).state501 != null || flag || ((AutoBrewModule)obj).enabled399) {
            if (!((AutoBrewModule)obj).enabled399) {
                ((AutoBrewModule)obj).enabled399 = true;
                float f = ((AutoBrewModule)obj).ratio1317;
                ((AutoBrewModule)obj).ratio1313 = f;
                float f2 = ((AutoBrewModule)obj).ratio1318;
                ((AutoBrewModule)obj).ratio1314 = f2;
                ((AutoBrewModule)obj).state503 = null;
                RotationStepController.resetModeImpl(((AutoBrewModule)obj).rotationStepController1, true);
                BrewAimRecorder.resetAimImpl(BrewAimRecorder.INSTANCE);
            }

            float obj4 = ((AutoBrewModule)obj).ratio1313;
            ((AutoBrewModule)obj).ratio1315 = obj4;
            float f3 = ((AutoBrewModule)obj).ratio1314;
            ((AutoBrewModule)obj).ratio1316 = f3;
            if (!flag) {
                Object obj5 = ((AutoBrewModule)obj).state501;
                float f4;
                float f5;
                if (obj5 != null) {
                    Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
                    Vec3 vec = AutoBrewModule.Target.readPoint((AutoBrewModule.Target)((AutoBrewModule)obj).state501);
                    Object obj6 = resolveObject630(eyePosition, vec);
                    f4 = ((float[])obj6)[0];
                    f5 = ((float[])obj6)[1];
                } else {
                    f4 = ((LocalPlayer)obj2).getYRot();
                    f5 = ((LocalPlayer)obj2).getXRot();
                }

                Object obj7 = ((AutoBrewModule)obj).state501;
                BlockPos pos;
                if (obj7 == null) {
                    pos = null;
                } else {
                    pos = AutoBrewModule.Target.readPos((AutoBrewModule.Target)((AutoBrewModule)obj).state501);
                }

                Object obj8 = ((AutoBrewModule)obj).state503;
                if (!Objects.equals(pos, obj8)) {
                    ((AutoBrewModule)obj).state503 = pos;
                    RotationStepController.resetModeImpl(((AutoBrewModule)obj).rotationStepController1, true);
                    BrewAimRecorder.resetAimImpl(BrewAimRecorder.INSTANCE);
                }

                if (((AutoBrewModule)obj).state501 == null) {
                    float obj9 = ((AutoBrewModule)obj).ratio1313;
                    float f6 = ((AutoBrewModule)obj).ratio1314;
                    if (RotationStepController.arrived(obj9, f6, f4, f5, 0.05F)) {
                        ((AutoBrewModule)obj).enabled399 = false;
                        return;
                    }
                }

                boolean trainedResult = BrewAimRecorder.trainedImpl(BrewAimRecorder.INSTANCE);
                Object obj10;
                if (trainedResult) {
                    BrewAimRecorder instance = BrewAimRecorder.INSTANCE;
                    float f7 = ((AutoBrewModule)obj).ratio1313;
                    float f8 = Mth.wrapDegrees(f4 - f7);
                    float f9 = ((AutoBrewModule)obj).ratio1314;
                    float f10 = f5 - f9;
                    Object turnResult = BrewAimRecorder.turnImpl(instance, f8, f10);
                    obj10 = new float[2];
                    float f11 = ((AutoBrewModule)obj).ratio1313;
                    float f12 = MouseRotationQuantizer.quantizeDelta(((float[])turnResult)[0]);
                    float f13 = f11 + f12;
                    ((float[])obj10)[0] = f13;
                    float f14 = ((AutoBrewModule)obj).ratio1314;
                    float f15 = MouseRotationQuantizer.quantizeDelta(((float[])turnResult)[1]);
                    float f16 = f14 + f15;
                    float f17 = -90.0F;
                    float f18 = Mth.clamp(f16, f17, 90.0F);
                    ((float[])obj10)[1] = f18;
                } else {
                    RotationStepController obj11 = ((AutoBrewModule)obj).rotationStepController1;
                    float f19 = ((AutoBrewModule)obj).ratio1313;
                    float f20 = ((AutoBrewModule)obj).ratio1314;
                    obj10 = RotationStepController.stepImpl(obj11, f19, f20, f4, f5);
                }

                Object obj12 = resolveObject332(obj, obj10, f4, f5);
                float f21 = ((float[])obj12)[0];
                ((AutoBrewModule)obj).ratio1313 = f21;
                float f22 = ((float[])obj12)[1];
                ((AutoBrewModule)obj).ratio1314 = f22;
            }
        }
    }

    public static boolean evalCheck113(Object obj) {
        boolean obj2 = false;

        for (Object obj3 : ((AutoBrewModule)obj).table87.values()) {
            AutoBrewModule.StandState obj4 = (AutoBrewModule.StandState)obj3;
            if (obj4.enabled394) {
                if (!obj4.enabled392) {
                    return false;
                }

                obj2 = true;
            }
        }

        return obj2;
    }

    public static boolean evalCheck124(Object obj, Object obj2, Object obj3) {
        LocalPlayer player = ((Minecraft)obj2).player;
        if (obj3 != player) {
            return false;
        }

        Object obj4 = ((AutoBrewModule)obj).state500;
        return obj3 == obj4;
    }

    public static Object resolveObject325(Object obj, Object obj2, boolean flag) {
        boolean obj3 = flag;
        Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
        float f = ((AutoBrewModule)obj).ratio1318;
        float f2 = ((AutoBrewModule)obj).ratio1317;
        Vec3 vec = Vec3.directionFromRotation(f, f2);
        double d = ((LocalPlayer)obj2).blockInteractionRange();
        Vec3 vec2 = vec.scale(d);
        Vec3 vec3 = eyePosition.add(vec2);
        Level level2 = ((LocalPlayer)obj2).level();
        net.minecraft.world.level.ClipContext.Block outline = net.minecraft.world.level.ClipContext.Block.OUTLINE;
        Fluid fluid;
        if (obj3) {
            fluid = Fluid.SOURCE_ONLY;
        } else {
            fluid = Fluid.NONE;
        }

        ClipContext clipContext = new ClipContext(eyePosition, vec3, outline, fluid, (Entity)obj2);
        return level2.clip(clipContext);
    }

    public static void execStep420(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj2;
        Object obj5 = obj3;
        long l = ((AutoBrewModule)obj).stamp346;
        long l2 = ((AutoBrewModule)obj).stamp349;
        if (Long.compare(l, l2) >= 0) {
            Inventory inventory = ((LocalPlayer)obj3).getInventory();
            ItemStack mainHandItem = ((LocalPlayer)obj3).getMainHandItem();
            Item glassBottle = Items.GLASS_BOTTLE;
            if (!mainHandItem.is(glassBottle)) {
                for (int i = 0; i < 9; i++) {
                    ItemStack item2 = inventory.getItem(i);
                    Item glassBottle3 = Items.GLASS_BOTTLE;
                    if (item2.is(glassBottle3)) {
                        if (((AutoBrewModule)obj).count1004 < 0) {
                            int selectedSlot = inventory.getSelectedSlot();
                            ((AutoBrewModule)obj).count1004 = selectedSlot;
                        }

                        inventory.setSelectedSlot(i);
                        long l3 = ((AutoBrewModule)obj).stamp346 + 1L;
                        ((AutoBrewModule)obj).stamp349 = l3;
                        return;
                    }
                }

                AbstractContainerMenu containerMenu = ((LocalPlayer)obj3).containerMenu;
                InventoryMenu inventoryMenu = ((LocalPlayer)obj3).inventoryMenu;
                if (containerMenu == inventoryMenu) {
                    double obj6 = ((LocalPlayer)obj3).getKnownMovement().horizontalDistanceSqr();
                    int i2 = obj6 != 1.0E-4 ? (!Double.isNaN(obj6) && !Double.isNaN(1.0E-4) ? Double.compare(obj6, 1.0E-4) : -1) : 0;
                    if (i2 <= 0) {
                        for (int i3 = 9; i3 < 36; i3++) {
                            ItemStack item = inventory.getItem(i3);
                            Item glassBottle2 = Items.GLASS_BOTTLE;
                            if (item.is(glassBottle2)) {
                                int obj7 = 0;

                                while (obj7 < 8 && !inventory.getItem(obj7).isEmpty()) {
                                    obj7++;
                                }

                                if (!inventory.getItem(obj7).isEmpty()) {
                                    obj7 = inventory.getSelectedSlot();
                                }

                                int obj8 = ((LocalPlayer)obj3).inventoryMenu.findSlot(inventory, i3).orElse(-1);
                                if (obj8 < 0) {
                                    return;
                                }

                                Runnable obj9 = resolveRunnable128((Minecraft)obj2, (LocalPlayer)obj3, obj8, obj7);
                                ModuleRegistry instance = ModuleRegistry.INSTANCE;
                                Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
                                InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
                                if (inventoryMoveModule != null) {
                                    if (!InventoryMoveModule.runStep353(inventoryMoveModule, obj2, obj9)) {
                                        return;
                                    }
                                } else {
                                    obj9.run();
                                    ClientPacketListener connection = ((LocalPlayer)obj3).connection;
                                    ServerboundContainerClosePacket serverboundContainerClosePacket = new ServerboundContainerClosePacket(0);
                                    connection.send(serverboundContainerClosePacket);
                                }

                                long obj10 = ((AutoBrewModule)obj).stamp346 + 2L;
                                ((AutoBrewModule)obj).stamp349 = obj10;
                                return;
                            }
                        }

                        return;
                    }
                }

                return;
            }

            PlayerInputOverride obj11 = ((AutoBrewModule)obj).playerInputOverride2;
            float f = ((AutoBrewModule)obj).ratio1317;
            float f2 = ((AutoBrewModule)obj).ratio1318;
            PlayerInputOverride.execStep128(obj11, obj3, f, f2, false);

            try {
                MultiPlayerGameMode gameMode = ((Minecraft)obj4).gameMode;
                InteractionHand mainHand = InteractionHand.MAIN_HAND;
                if (gameMode.useItem((Player)obj5, mainHand).consumesAction()) {
                    InteractionHand mainHand2 = InteractionHand.MAIN_HAND;
                    SwingAnimation attackAnimation = ((LocalPlayer)obj5).getMainHandItem().getAttackAnimation();
                    ((LocalPlayer)obj5).swing(mainHand2, attackAnimation, true);
                }
            } catch (Throwable failure) {
                PlayerInputOverride.restoreRotationImpl(((AutoBrewModule)obj).playerInputOverride2);
                throw Exceptions.rethrow(failure);
            }

            PlayerInputOverride.restoreRotationImpl(((AutoBrewModule)obj).playerInputOverride2);
            long l4 = ((AutoBrewModule)obj).stamp346 + 1L;
            ((AutoBrewModule)obj).stamp349 = l4;
        }


    }

    public static Object resolveObject339(Object obj, Object obj2, Object obj3) {
        if (((AutoBrewModule.StandState)obj2).enabled393) {
            return "нет места";
        }

        if (((AutoBrewModule.StandState)obj2).enabled392) {
            boolean empty = ((String)obj3).isEmpty();
            String str;
            if (empty) {
                str = "ждёт";
            } else {
                str = ("нет: " + obj3);
            }

            return str;
        } else {
            if (Long.compare(((AutoBrewModule.StandState)obj2).stamp345, 0L) == 0) {
                return null;
            }

            long obj4 = ((AutoBrewModule.StandState)obj2).stamp345;
            long l = ((AutoBrewModule)obj).stamp346;
            long l2 = obj4 - l;
            return Long.compare(l2, 0L) <= 0 ? "готово" : formatTimeImpl(l2);
        }
    }

    public static void execStep486(Object obj) {
        NotificationsHudWidget.icon("AutoBrew", "расходники кончились,", "всё сварено", -9508952, "spark");
        ((AutoBrewModule)obj).setEnabled(false);
    }

    public static int calcNum94(Object obj, Object obj2) {
        Object obj3 = obj2;
        int i = 0;
        Inventory inventory = ((LocalPlayer)obj).getInventory();

        for (int i2 = 0; i2 < 36; i2++) {
            ItemStack item = inventory.getItem(i2);
            if (!item.isEmpty() && ((Predicate)obj3).test(item)) {
                int count = item.getCount();
                i += count;
            }
        }

        return i;
    }

    public static void execStep536(Object obj, Object obj2, Object obj3) {
        AbstractContainerMenu obj4;
        boolean flag;
        label89: {
            obj4 = ((LocalPlayer)obj3).containerMenu;
            label78:
            if (((AutoBrewModule)obj).state502 != null) {
                AutoBrewModule.Kind obj5 = AutoBrewModule.Target.readKind((AutoBrewModule.Target)((AutoBrewModule)obj).state502);
                AutoBrewModule.Kind stand = AutoBrewModule.Kind.STAND;
                if (obj5 == stand) {
                    boolean obj6 = obj4 instanceof BrewingStandMenu;
                    if (!obj6) {
                        break label78;
                    }
                } else {
                    boolean obj7 = obj4 instanceof ChestMenu;
                    if (!obj7) {
                        boolean obj8 = obj4 instanceof HopperMenu;
                        if (!obj8) {
                            break label78;
                        }
                    }
                }

                flag = true;
                break label89;
            }

            flag = false;
        }

        boolean obj13;
        label90: {
            if (flag) {
                int obj9 = ((AutoBrewModule)obj).count1005;
                int containerId = obj4.containerId;
                label65:
                if (obj9 == containerId) {
                    AutoBrewModule.Kind obj10 = AutoBrewModule.Target.readKind((AutoBrewModule.Target)((AutoBrewModule)obj).state502);
                    AutoBrewModule.Kind stand2 = AutoBrewModule.Kind.STAND;
                    if (obj10 == stand2) {
                        int obj11 = ((AutoBrewModule)obj).count1006;
                        int containerId2 = obj4.containerId;
                        if (obj11 != containerId2) {
                            long obj12 = ((AutoBrewModule)obj).stamp346;
                            long l = ((AutoBrewModule)obj).stamp350;
                            if (Long.compare(obj12 - l, 2L) < 0) {
                                break label65;
                            }
                        }
                    }

                    obj13 = true;
                    break label90;
                }
            }

            obj13 = false;
        }

        if (obj13 && ((Minecraft)obj2).gui.screen() != null) {
            AutoBrewModule.Phase container = AutoBrewModule.Phase.CONTAINER;
            ((AutoBrewModule)obj).phase11 = container;
            int containerId3 = obj4.containerId;
            ((AutoBrewModule)obj).count1002 = containerId3;
            long l2 = ((AutoBrewModule)obj).stamp346;
            boolean clicks = BrewAimRecorder.hasClicksImpl(BrewAimRecorder.INSTANCE);
            int i;
            if (clicks) {
                int obj14 = BrewAimRecorder.firstClickDelayImpl(BrewAimRecorder.INSTANCE) / 2;
                i = Math.max(1, obj14);
            } else {
                i = 1;
            }

            long obj15 = i;
            long l3 = l2 + obj15;
            ((AutoBrewModule)obj).stamp348 = l3;
            ((AutoBrewModule)obj).count1003 = 0;
            ((AutoBrewModule)obj).enabled398 = false;
            ((AutoBrewModule)obj).enabled397 = false;
            ((AutoBrewModule)obj).enabled396 = false;
            ((AutoBrewModule)obj).enabled395 = false;
            ((AutoBrewModule)obj).arrayDeque11.clear();
        } else {
            long obj16 = ((AutoBrewModule)obj).stamp346;
            long l4 = ((AutoBrewModule)obj).stamp347;
            if (Long.compare(obj16, l4) >= 0) {
                if (flag && ((LocalPlayer)obj3).containerMenu.containerId != 0) {
                    ((LocalPlayer)obj3).closeContainer();
                }

                if (((AutoBrewModule)obj).state502 != null) {
                    AutoBrewModule.Kind obj17 = AutoBrewModule.Target.readKind((AutoBrewModule.Target)((AutoBrewModule)obj).state502);
                    AutoBrewModule.Kind stand3 = AutoBrewModule.Kind.STAND;
                    if (obj17 == stand3) {
                        BlockPos obj18 = AutoBrewModule.Target.readPos((AutoBrewModule.Target)((AutoBrewModule)obj).state502);
                        Object obj19 = resolveObject460(obj, obj18);
                        long l5 = ((AutoBrewModule)obj).stamp346 + 100L;
                        ((AutoBrewModule.StandState)obj19).stamp344 = l5;
                    }
                }

                if (((AutoBrewModule)obj).state502 != null) {
                    AutoBrewModule.Kind obj20 = AutoBrewModule.Target.readKind((AutoBrewModule.Target)((AutoBrewModule)obj).state502);
                    AutoBrewModule.Kind chest = AutoBrewModule.Kind.CHEST;
                    if (obj20 == chest) {
                        BlockPos obj21 = AutoBrewModule.Target.readPos((AutoBrewModule.Target)((AutoBrewModule)obj).state502);
                        Object obj22 = resolveObject278(obj, obj21);
                        long l6 = ((AutoBrewModule)obj).stamp346 + 200L;
                        ((AutoBrewModule.ChestState)obj22).stamp343 = l6;
                        ((AutoBrewModule.ChestState)obj22).stamp342 = l6;
                    }
                }

                AutoBrewModule.Phase idle = AutoBrewModule.Phase.IDLE;
                ((AutoBrewModule)obj).phase11 = idle;
                ((AutoBrewModule)obj).state502 = null;
            }
        }
    }

    public static Object resolveObject437(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj2;
        int i = AutoBrewModule.Place.calcNum23(obj, obj2);
        if (customImpl(obj)) {
            ArrayList obj6 = new ArrayList();

            for (Object obj7 : (List)resolveObject122(obj)) {
                BrewingRecipeChain obj8 = (BrewingRecipeChain)obj7;
                int stepOfResult = BrewingRecipeChain.stepOfImpl(obj8, obj5);
                Object reagentAtResult = BrewingRecipeChain.reagentAtImpl(obj8, stepOfResult);
                if (reagentAtResult != null && !obj6.contains(reagentAtResult)) {
                    obj6.add(reagentAtResult);
                }
            }

            return obj6;
        } else {
            if (i == 0) {
                return List.of(Items.NETHER_WART);
            }

            if (i == 1) {
                Stream obj9 = ((List)resolveObject404(obj, obj3)).stream();
                Function func = resolveFunction18();
                Stream stream2 = obj9.map(func);
                return stream2.toList();
            }

            if (i >= 2) {
                ArrayList obj10 = new ArrayList();

                for (Object obj11 : (List)resolveObject344(obj, obj2)) {
                    AutoBrewModule.Place obj12 = (AutoBrewModule.Place)obj11;
                    Object obj13 = AutoBrewModule.Place.resolveObject556(obj4, obj12);
                    if (obj13 != null && !obj10.contains(obj13)) {
                        obj10.add(obj13);
                    }
                }

                return obj10;
            } else {
                return List.of();
            }
        }
    }

    public static boolean evalCheck247(Object obj) {
        boolean customResult = customImpl(obj);
        boolean flag;
        if (customResult) {
            flag = !((List)resolveObject628(obj)).isEmpty();
        } else {
            flag = !((List)resolveObject454(obj)).isEmpty();
        }

        return flag;
    }

    public static void execStep581(Object obj, Object obj2) {
        if (((AutoBrewModule)obj).count1004 >= 0 && obj2 != null) {
            Inventory inventory = ((LocalPlayer)obj2).getInventory();
            int i = ((AutoBrewModule)obj).count1004;
            inventory.setSelectedSlot(i);
            ((AutoBrewModule)obj).count1004 = -1;
        }
    }

    public static Object resolveObject491(Object obj) {
        Object recipeValue = ((AutoBrewModule)obj).recipeSetting.getValue();
        String[] strings = ((String)recipeValue).split("[|]", -1);
        String[] strings2 = new String[2];
        int length = Array.getLength(strings);
        Object obj2;
        if (length > 0) {
            obj2 = strings[0];
        } else {
            obj2 = "";
        }

        strings2[0] = (String)(obj2);
        int length2 = Array.getLength(strings);
        Object obj3;
        if (length2 > 1) {
            obj3 = strings[1];
        } else {
            obj3 = "";
        }

        strings2[1] = (String)(obj3);
        return strings2;

    }

    public static int calcNum121(Object obj, Object obj2) {
        if (!((AutoBrewModule.StandState)obj2).enabled392 && !((AutoBrewModule.StandState)obj2).enabled393) {
            if (Long.compare(((AutoBrewModule.StandState)obj2).stamp345, 0L) != 0) {
                long obj3 = ((AutoBrewModule.StandState)obj2).stamp345;
                long l = ((AutoBrewModule)obj).stamp346;
                if (Long.compare(obj3, l) <= 0) {
                    return 10878836;
                }
            }

            return RenderColors.themeRgbPair()[0];
        } else {
            return 16732497;
        }
    }

    public static Map readValue201(AutoBrewModule autoBrewModule) {
        return autoBrewModule.table89;
    }

    public static void execStep778(Object obj, Object obj2, Object obj3) {
        if (((AutoBrewModule)obj).enabled401 || ((AutoBrewModule)obj).count1008 >= 0) {
            ((Minecraft)obj2).options.keyUse.setDown(false);
            if (((AutoBrewModule)obj).enabled401 && obj3 != null && ((LocalPlayer)obj3).isUsingItem() && ((Minecraft)obj2).gameMode != null) {
                ((Minecraft)obj2).gameMode.releaseUsingItem((Player)obj3);
            }

            ((AutoBrewModule)obj).enabled401 = false;
            if (((AutoBrewModule)obj).count1008 >= 0 && obj3 != null) {
                Inventory inventory = ((LocalPlayer)obj3).getInventory();
                int i = ((AutoBrewModule)obj).count1008;
                inventory.setSelectedSlot(i);
            }

            ((AutoBrewModule)obj).count1008 = -1;
        }
    }

    public static void execStep787(Object obj, Object obj2, Object obj3) {
        if (((AutoBrewModule)obj).enabled401) {
            if (((LocalPlayer)obj3).isUsingItem()) {
                long obj4 = ((AutoBrewModule)obj).stamp346;
                long l = ((AutoBrewModule)obj).stamp351;
                if (Long.compare(obj4 - l, 60L) < 0) {
                    return;
                }
            }

            execStep778(obj, obj2, obj3);
            long l2 = ((AutoBrewModule)obj).stamp346 + 20L;
            ((AutoBrewModule)obj).stamp352 = l2;
        } else {
            Object drinkInvisibilityValue = ((AutoBrewModule)obj).drinkInvisibilitySetting.getValue();
            if ((Boolean)drinkInvisibilityValue) {
                long obj5 = ((AutoBrewModule)obj).stamp346;
                long l3 = ((AutoBrewModule)obj).stamp352;
                if (Long.compare(obj5, l3) >= 0) {
                    AutoBrewModule.Phase obj6 = ((AutoBrewModule)obj).phase11;
                    AutoBrewModule.Phase idle = AutoBrewModule.Phase.IDLE;
                    if (obj6 == idle && ((Minecraft)obj2).gui.screen() == null && !((LocalPlayer)obj3).isUsingItem() && !InteractionRotationState.hasMatch21()) {
                        Holder invisibility = MobEffects.INVISIBILITY;
                        MobEffectInstance effect = ((LocalPlayer)obj3).getEffect(invisibility);
                        if (effect != null) {
                            if (effect.isInfiniteDuration()) {
                                return;
                            }

                            if (effect.getDuration() > 40) {
                                return;
                            }
                        }

                        Inventory inventory = ((LocalPlayer)obj3).getInventory();
                        int i = -1;

                        for (int i2 = 0; i2 < 9 && i < 0; i2++) {
                            if (evalCheck100(inventory.getItem(i2))) {
                                i = i2;
                            }
                        }

                        if (i >= 0) {
                            if (inventory.getSelectedSlot() != i) {
                                if (((AutoBrewModule)obj).count1008 < 0) {
                                    int selectedSlot = inventory.getSelectedSlot();
                                    ((AutoBrewModule)obj).count1008 = selectedSlot;
                                }

                                inventory.setSelectedSlot(i);
                                long l4 = ((AutoBrewModule)obj).stamp346 + 1L;
                                ((AutoBrewModule)obj).stamp352 = l4;
                                return;
                            }

                            ((Minecraft)obj2).options.keyUse.setDown(true);
                            MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                            InteractionHand mainHand = InteractionHand.MAIN_HAND;
                            if (!gameMode.useItem((Player)obj3, mainHand).consumesAction()) {
                                ((Minecraft)obj2).options.keyUse.setDown(false);
                                long l5 = ((AutoBrewModule)obj).stamp346 + 20L;
                                ((AutoBrewModule)obj).stamp352 = l5;
                                return;
                            }

                            ((AutoBrewModule)obj).enabled401 = true;
                            long l6 = ((AutoBrewModule)obj).stamp346;
                            ((AutoBrewModule)obj).stamp351 = l6;
                            return;
                        }

                        AbstractContainerMenu containerMenu = ((LocalPlayer)obj3).containerMenu;
                        InventoryMenu inventoryMenu = ((LocalPlayer)obj3).inventoryMenu;
                        if (containerMenu != inventoryMenu) {
                            return;
                        }

                        for (int i3 = 9; i3 < 36; i3++) {
                            if (evalCheck100(inventory.getItem(i3))) {
                                int obj7 = 0;

                                while (obj7 < 8 && !inventory.getItem(obj7).isEmpty()) {
                                    obj7++;
                                }

                                if (!inventory.getItem(obj7).isEmpty()) {
                                    obj7 = inventory.getSelectedSlot();
                                }

                                int obj8 = ((LocalPlayer)obj3).inventoryMenu.findSlot(inventory, i3).orElse(-1);
                                if (obj8 < 0) {
                                    return;
                                }

                                Runnable obj9 = resolveRunnable215((Minecraft)obj2, (LocalPlayer)obj3, obj8, obj7);
                                ModuleRegistry instance = ModuleRegistry.INSTANCE;
                                Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
                                InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
                                if (inventoryMoveModule != null) {
                                    if (!InventoryMoveModule.runStep353(inventoryMoveModule, obj2, obj9)) {
                                        return;
                                    }
                                } else {
                                    obj9.run();
                                    ClientPacketListener connection = ((LocalPlayer)obj3).connection;
                                    ServerboundContainerClosePacket serverboundContainerClosePacket = new ServerboundContainerClosePacket(0);
                                    connection.send(serverboundContainerClosePacket);
                                }

                                long obj10 = ((AutoBrewModule)obj).stamp346 + 3L;
                                ((AutoBrewModule)obj).stamp352 = obj10;
                                return;
                            }
                        }

                        return;
                    }
                }
            }
        }
    }

    public static boolean runStep330(Object obj, Object obj2) {
        Object obj3 = resolveObject103(obj);
        return obj3 != null && ((PotionContents)obj3).is((Holder<Potion>)obj2);
    }

    public static Object resolveObject628(Object obj) {
        Object obj2 = obj;
        ArrayList list = new ArrayList();

        for (int i = 0; i < 2; i++) {
            if (BrewingRecipeChain.readyImpl(chainImpl(obj2, i))) {
                Object chainResult = chainImpl(obj2, i);
                list.add(chainResult);
            }
        }

        return list;
    }

    public static void execStep871(Object obj) {
        ((AutoBrewModule)obj).table87.clear();
        ((AutoBrewModule)obj).table88.clear();
        ((AutoBrewModule)obj).entries104.clear();
        ((AutoBrewModule)obj).arrayDeque11.clear();
        ((AutoBrewModule)obj).table90.clear();
        AutoBrewModule.Phase idle = AutoBrewModule.Phase.IDLE;
        ((AutoBrewModule)obj).phase11 = idle;
        ((AutoBrewModule)obj).state502 = null;
        ((AutoBrewModule)obj).state501 = null;
        ((AutoBrewModule)obj).count1002 = -1;
        ((AutoBrewModule)obj).count1004 = -1;
        ((AutoBrewModule)obj).state500 = null;
        ((AutoBrewModule)obj).enabled400 = false;
    }

    public static int calcNum156(Object obj, Object obj2) {
        Predicate obj3 = resolvePredicate105((Item)obj2);
        return calcNum94(obj, obj3);
    }

    public static boolean evalCheck24(Object obj, Object obj2) {
        BlockState blockState = ((LocalPlayer)obj).level().getBlockState((BlockPos)obj2);
        Block brewingStand = Blocks.BREWING_STAND;
        if (!blockState.is(brewingStand)) {
            return false;
        }

        BooleanProperty[] hasBottle = BrewingStandBlock.HAS_BOTTLE;
        int length = Array.getLength(hasBottle);

        for (int i = 0; i < length; i++) {
            Object obj3 = hasBottle[i];
            Comparable<?> comparable = blockState.getValue((Property<?>)obj3);
            if ((Boolean)comparable) {
                return true;
            }
        }

        return false;

    }

    public static Object resolveObject103(Object obj) {
        Item potion = Items.POTION;
        boolean flag = ((ItemStack)obj).is(potion);
        PotionContents potionContents2;
        if (flag) {
            DataComponentType potionContents = DataComponents.POTION_CONTENTS;
            Object obj2 = ((ItemStack)obj).get(potionContents);
            potionContents2 = (PotionContents)obj2;
        } else {
            potionContents2 = null;
        }

        return potionContents2;
    }

    public static boolean evalCheck100(Object obj) {
        Object obj2 = resolveObject103(obj);
        if (obj2 == null) {
            return false;
        }

        for (Object obj3 : ((PotionContents)obj2).getAllEffects()) {
            Object obj4 = ((MobEffectInstance)obj3).getEffect().value();
            Object obj5 = MobEffects.INVISIBILITY.value();
            if (obj4 == obj5) {
                return true;
            }
        }

        return false;
    }

    public static void execStep250(Object obj, Object obj2, Object obj3, boolean flag, boolean flag2) {
        Object obj4 = obj;
        boolean flag3 = flag;
        boolean flag4 = flag2;
        execStep713(obj);
        if (((AutoBrewModule)obj).state502 != null) {
            AutoBrewModule.Kind obj5 = AutoBrewModule.Target.readKind((AutoBrewModule.Target)((AutoBrewModule)obj).state502);
            AutoBrewModule.Kind stand = AutoBrewModule.Kind.STAND;
            if (obj5 == stand) {
                BlockPos obj6 = AutoBrewModule.Target.readPos((AutoBrewModule.Target)((AutoBrewModule)obj).state502);
                Object obj7 = resolveObject460(obj, obj6);
                boolean flag5 = obj3 instanceof BrewingStandMenu;
                int i;
                if (flag5) {
                    int brewingTicks = ((BrewingStandMenu)obj3).getBrewingTicks();
                    boolean flag6 = ((AutoBrewModule)obj).enabled395;
                    short s;
                    if (flag6) {
                        s = 400;
                    } else {
                        s = 0;
                    }

                    i = Math.max(brewingTicks, s);
                } else {
                    i = 0;
                }

                if (i > 0) {
                    BrewingStandMenu obj8 = (BrewingStandMenu)obj3;
                    Object obj9 = resolveObject83(obj, obj8);
                    Object obj10 = obj8.slots.get(3);
                    ItemStack item = ((Slot)obj10).getItem();
                    int i2 = AutoBrewModule.Place.calcNum136(obj, obj9, item, obj2);
                    long l = ((AutoBrewModule)obj).stamp346;
                    long l2 = i;
                    long l3 = l + l2 + 5L;
                    ((AutoBrewModule.StandState)obj7).stamp344 = l3;
                    long l4 = ((AutoBrewModule)obj).stamp346;
                    long l5 = i;
                    long l6 = l4 + l5;
                    long l7 = (i2 - 1) * 400L;
                    long l8 = l6 + l7;
                    ((AutoBrewModule.StandState)obj7).stamp345 = l8;
                    ((AutoBrewModule.StandState)obj7).enabled393 = false;
                    ((AutoBrewModule.StandState)obj7).enabled392 = false;
                } else if (flag4) {
                    long obj11 = ((AutoBrewModule)obj).stamp346 + 200L;
                    ((AutoBrewModule.StandState)obj7).stamp344 = obj11;
                    ((AutoBrewModule.StandState)obj7).stamp345 = 0L;
                    boolean flag7 = ((AutoBrewModule)obj).enabled396;
                    ((AutoBrewModule.StandState)obj7).enabled393 = flag7;
                    boolean flag8 = ((AutoBrewModule)obj).enabled396;
                    boolean flag9 = !flag8;
                    ((AutoBrewModule.StandState)obj7).enabled392 = flag9;
                } else {
                    long obj12 = ((AutoBrewModule)obj).stamp346 + 20L;
                    ((AutoBrewModule.StandState)obj7).stamp344 = obj12;
                }
            }
        }

        if (((AutoBrewModule)obj).state502 != null) {
            AutoBrewModule.Kind obj13 = AutoBrewModule.Target.readKind((AutoBrewModule.Target)((AutoBrewModule)obj).state502);
            AutoBrewModule.Kind chest = AutoBrewModule.Kind.CHEST;
            if (obj13 == chest) {
                for (Object obj14 : ((AutoBrewModule)obj).table87.values()) {
                    AutoBrewModule.StandState obj15 = (AutoBrewModule.StandState)obj14;
                    if (((AutoBrewModule)obj4).enabled397 && obj15.enabled392 || ((AutoBrewModule)obj4).enabled398 && obj15.enabled393) {
                        obj15.enabled393 = false;
                        obj15.enabled392 = false;
                        long l9 = obj15.stamp344;
                        long l10 = ((AutoBrewModule)obj4).stamp346;
                        long l11 = Math.min(l9, l10);
                        obj15.stamp344 = l11;
                    }
                }
            }
        }

        if (flag3) {
            int containerId = ((LocalPlayer)obj2).containerMenu.containerId;
            int i3 = ((AutoBrewModule)obj4).count1002;
            if (containerId == i3) {
                ((LocalPlayer)obj2).closeContainer();
            }
        }

        ((AutoBrewModule)obj4).arrayDeque11.clear();
        AutoBrewModule.Phase idle = AutoBrewModule.Phase.IDLE;
        ((AutoBrewModule)obj4).phase11 = idle;
        ((AutoBrewModule)obj4).state502 = null;
        ((AutoBrewModule)obj4).count1002 = -1;
    }

    public static Object resolveObject278(Object obj, Object obj2) {
        Map obj3 = ((AutoBrewModule)obj).table88;
        Function func = resolveFunction33();
        Object obj4 = obj3.computeIfAbsent(obj2, func);
        return (AutoBrewModule.ChestState)obj4;
    }

    public static boolean evalCheck178(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        Inventory inventory = ((LocalPlayer)obj2).getInventory();

        for (int i = 0; i < 36; i++) {
            ItemStack item = inventory.getItem(i);
            if (!item.isEmpty() && AutoBrewModule.Place.calcNum23(obj3, item) >= 0) {
                for (Object obj5 : (List)resolveObject437(obj3, item, obj4)) {
                    Item obj6 = (Item)obj5;
                    if (calcNum156(obj4, obj6) > 0) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public static boolean evalCheck181(Object obj) {
        boolean obj2 = ((Slot)obj).container instanceof Inventory;
        return obj2 && ((Slot)obj).getContainerSlot() < 36;
    }

    public static Object resolveObject332(Object obj, Object obj2, float f, float f2) {
        float obj3 = ((AutoBrewModule)obj).ratio1313;
        float f3 = Mth.wrapDegrees(f - obj3);
        float f4 = ((AutoBrewModule)obj).ratio1314;
        float f5 = f2 - f4;
        float f6 = ((float[])obj2)[0];
        float f7 = ((AutoBrewModule)obj).ratio1313;
        float f8 = Mth.wrapDegrees(f6 - f7) * 1.9F;
        float f9 = ((float[])obj2)[1];
        float f10 = ((AutoBrewModule)obj).ratio1314;
        float f11 = (f9 - f10) * 1.9F;
        float f12 = f8 * f3;
        int i = f12 != 0.0F ? (!Float.isNaN(f12) && !Float.isNaN(0.0F) ? Float.compare(f12, 0.0F) : -1) : 0;
        if (i > 0) {
            float obj4 = Math.abs(f8);
            float f13 = Math.abs(f3);
            int i2 = obj4 != f13 ? (!Float.isNaN(obj4) && !Float.isNaN(f13) ? Float.compare(obj4, f13) : -1) : 0;
            if (i2 > 0) {
                f8 = f3;
            }
        }

        float obj5 = f11 * f5;
        int i3 = obj5 != 0.0F ? (!Float.isNaN(obj5) && !Float.isNaN(0.0F) ? Float.compare(obj5, 0.0F) : -1) : 0;
        if (i3 > 0) {
            float obj6 = Math.abs(f11);
            float f14 = Math.abs(f5);
            int i4 = obj6 != f14 ? (!Float.isNaN(obj6) && !Float.isNaN(f14) ? Float.compare(obj6, f14) : -1) : 0;
            if (i4 > 0) {
                f11 = f5;
            }
        }

        float[] obj7 = new float[2];
        float f15 = ((AutoBrewModule)obj).ratio1313;
        float f16 = MouseRotationQuantizer.quantizeDelta(f8);
        float f17 = f15 + f16;
        obj7[0] = f17;
        float f18 = ((AutoBrewModule)obj).ratio1314;
        float f19 = MouseRotationQuantizer.quantizeDelta(f11);
        float f20 = f18 + f19;
        float f21 = -90.0F;
        float f22 = Mth.clamp(f20, f21, 90.0F);
        obj7[1] = f22;
        return obj7;
    }

    public static Object resolveObject341(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj2;
        if (((BrewingStandMenu)obj2).getBrewingTicks() <= 0 && !((AutoBrewModule)obj).enabled395) {
            Object obj6 = ((BrewingStandMenu)obj2).slots.get(3);
            Slot slot = (Slot)obj6;
            Object obj7 = ((BrewingStandMenu)obj2).slots.get(4);
            Slot slot2 = (Slot)obj7;
            if (((BrewingStandMenu)obj2).getFuel() <= 0 && !slot2.hasItem()) {
                Predicate obj8 = resolvePredicate25();
                int i = calcNum99(obj2, obj8);
                if (i >= 0) {
                    return AutoBrewModule.Click.resolveObject499(i, 4);
                }

                Item blazePowder = Items.BLAZE_POWDER;
                execStep33(obj, blazePowder);
                return null;
            } else {
                for (int i2 = 0; i2 < 3; i2++) {
                    Object obj9 = ((BrewingStandMenu)obj5).slots.get(i2);
                    ItemStack stack = ((Slot)obj9).getItem();
                    if (!stack.isEmpty() && (isFinishedImpl(obj4, stack) || AutoBrewModule.Place.calcNum23(obj4, stack) < 0)) {
                        if (calcNum117(obj3) == 0) {
                            ((AutoBrewModule)obj4).enabled396 = true;
                            return null;
                        }

                        if (isFinishedImpl(obj4, stack)) {
                            execStep346(obj4, stack);
                        }

                        return AutoBrewModule.Click.resolveObject585(i2);
                    }
                }

                Object obj10 = resolveObject83(obj4, obj5);

                for (int i3 = 0; i3 < 3; i3++) {
                    Object obj11 = ((BrewingStandMenu)obj5).slots.get(i3);
                    ItemStack item2 = ((Slot)obj11).getItem();
                    if (!item2.isEmpty() && !ItemStack.isSameItemSameComponents(item2, (ItemStack)obj10)) {
                        if (calcNum117(obj3) == 0) {
                            ((AutoBrewModule)obj4).enabled396 = true;
                            return null;
                        }

                        return AutoBrewModule.Click.resolveObject585(i3);
                    }
                }

                if (((ItemStack)obj10).isEmpty()) {
                    int obj12 = calcNum31(obj4, obj5, obj3);
                    return obj12 < 0 ? null : AutoBrewModule.Click.resolveObject585(obj12);
                }

                if (calcNum164(obj5) >= 0 && !slot.hasItem()) {
                    Predicate obj13 = resolvePredicate71((ItemStack)obj10);
                    int i4 = calcNum99(obj5, obj13);
                    if (i4 >= 0) {
                        return AutoBrewModule.Click.resolveObject585(i4);
                    }
                }

                Object obj14 = resolveObject437(obj4, obj10, obj3);
                if (slot.hasItem()) {
                    Stream obj15 = ((List)obj14).stream();
                    ItemStack item = slot.getItem();
                    Objects.requireNonNull(item);
                    Predicate pred = resolvePredicate142(item);
                    if (obj15.anyMatch(pred)) {
                        ((AutoBrewModule)obj4).enabled395 = true;
                        return null;
                    } else if (calcNum117(obj3) == 0) {
                        ((AutoBrewModule)obj4).enabled396 = true;
                        return null;
                    } else {
                        return AutoBrewModule.Click.resolveObject585(3);
                    }
                } else {
                    for (Object obj16 : (List)obj14) {
                        Predicate obj17 = resolvePredicate11((Item)obj16);
                        int i5 = calcNum99(obj5, obj17);
                        if (i5 >= 0) {
                            return AutoBrewModule.Click.resolveObject499(i5, 3);
                        }
                    }

                    Item obj18;
                    if (!customImpl(obj4) && AutoBrewModule.Place.calcNum23(obj4, obj10) == 1 && !((List)resolveObject454(obj4)).isEmpty()) {
                        Object first = ((List)resolveObject454(obj4)).getFirst();
                        obj18 = AutoBrewModule.Step.readIngredient(((AutoBrewModule.Recipe)first).stepArray[0]);
                    } else if (((List)obj14).isEmpty()) {
                        obj18 = Items.NETHER_WART;
                    } else {
                        Object first2 = ((List)obj14).getFirst();
                        obj18 = (Item)first2;
                    }

                    execStep33(obj4, obj18);
                    return null;
                }
            }
        } else {
            return null;
        }
    }

    public static Object resolveObject343(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj2;
        Object obj5 = obj3;
        Object obj6 = ((AutoBrewModule)obj).state502;
        Object obj7;
        if (obj6 == null) {
            obj7 = new AutoBrewModule.ChestState();
        } else {
            BlockPos obj8 = AutoBrewModule.Target.readPos((AutoBrewModule.Target)((AutoBrewModule)obj).state502);
            obj7 = resolveObject278(obj, obj8);
        }

        if (!((AutoBrewModule.ChestState)obj7).enabled390) {
            boolean obj9 = obj2 instanceof HopperMenu;
            if (!obj9) {
                boolean obj13 = false;

                for (Object obj14 : ((AbstractContainerMenu)obj2).slots) {
                    Slot obj15 = (Slot)obj14;
                    if (!evalCheck181(obj15)) {
                        boolean obj16 = obj15.container instanceof Inventory;
                        if (!obj16 && !obj15.hasItem()) {
                            obj13 = true;
                        }
                    }
                }

                Predicate obj17 = resolvePredicate185((AutoBrewModule)obj);
                int i2 = calcNum99(obj2, obj17);
                if (i2 >= 0) {
                    if (obj13) {
                        ((AutoBrewModule)obj).enabled398 = true;
                        return AutoBrewModule.Click.resolveObject585(i2);
                    }

                    long obj18 = ((AutoBrewModule)obj).stamp346 + 2400L;
                    ((AutoBrewModule.ChestState)obj7).stamp342 = obj18;
                }

                if (calcNum117(obj3) <= 1) {
                    long obj19 = ((AutoBrewModule)obj).stamp346 + 200L;
                    ((AutoBrewModule.ChestState)obj7).stamp343 = obj19;
                    return null;
                }

                Predicate obj20 = resolvePredicate219((AutoBrewModule)obj);
                int i3 = calcNum94(obj3, obj20);
                Item glassBottle = Items.GLASS_BOTTLE;
                int i4 = calcNum156(obj3, glassBottle);
                int i5 = i3 + i4;
                int i6 = calcNum166(obj);
                if (i5 < i6) {
                    Predicate obj21 = resolvePredicate8();
                    int i7 = calcNum13(obj2, obj21);
                    if (i7 >= 0) {
                        ((AutoBrewModule)obj).enabled397 = true;
                        return AutoBrewModule.Click.resolveObject585(i7);
                    }
                }

                for (Object obj22 : (Set)AutoBrewModule.Step.resolveObject445(obj)) {
                    Item obj23 = (Item)obj22;
                    if (calcNum156(obj5, obj23) < 4) {
                        Predicate obj24 = resolvePredicate220(obj23);
                        int i8 = calcNum13(obj4, obj24);
                        if (i8 >= 0) {
                            ((AutoBrewModule)obj).enabled397 = true;
                            return AutoBrewModule.Click.resolveObject585(i8);
                        }
                    }
                }

                long obj25 = ((AutoBrewModule)obj).stamp346 + 600L;
                ((AutoBrewModule.ChestState)obj7).stamp343 = obj25;
                return null;
            }
        }

        if (calcNum117(obj3) > 0 && evalCheck192(obj, obj3)) {
            Predicate obj10 = resolvePredicate9();
            int i = calcNum13(obj2, obj10);
            if (i < 0) {
                Predicate obj11 = resolvePredicate212();
                i = calcNum13(obj2, obj11);
            }

            if (i >= 0) {
                ((AutoBrewModule)obj).enabled397 = true;
                return AutoBrewModule.Click.resolveObject585(i);
            }
        }

        long obj12 = ((AutoBrewModule)obj).stamp346 + 600L;
        ((AutoBrewModule.ChestState)obj7).stamp343 = obj12;
        return null;
    }

    public static Object resolveObject344(Object obj, Object obj2) {
        ArrayList obj3 = new ArrayList();
        Object obj4 = resolveObject103(obj2);
        if (obj4 == null) {
            return obj3;
        }

        AutoBrewModule.Recipe[] obj5 = AutoBrewModule.Recipe.values();
        int length = Array.getLength(obj5);

        for (int i = 0; i < length; i++) {
            Object obj6 = obj5[i];
            int i2 = 0;

            while (true) {
                int length2 = Array.getLength(((AutoBrewModule.Recipe)obj6).stepArray);
                if (i2 >= length2) {
                    break;
                }

                Holder obj7 = AutoBrewModule.Step.readResult(((AutoBrewModule.Recipe)obj6).stepArray[i2]);
                if (((PotionContents)obj4).is(obj7)) {
                    AutoBrewModule.Place place = new AutoBrewModule.Place((AutoBrewModule.Recipe)obj6, i2);
                    obj3.add(place);
                }

                i2++;
            }
        }

        Object obj8 = resolveObject454(obj);
        Comparator comparator = resolveComparator((AutoBrewModule)obj, (List)obj8);
        obj3.sort(comparator);
        return obj3;

    }

    public static boolean evalCheck192(Object obj, Object obj2) {
        Predicate obj3 = resolvePredicate228((AutoBrewModule)obj);
        int i = calcNum94(obj2, obj3);
        Item glassBottle = Items.GLASS_BOTTLE;
        int i2 = calcNum156(obj2, glassBottle);
        int i3 = i + i2;
        int i4 = calcNum166(obj);
        return i3 < i4;
    }

    public static Object resolveObject404(Object obj, Object obj2) {
        Object obj3 = resolveObject454(obj);
        ArrayList list = new ArrayList((Collection)obj3);
        Predicate pred = resolvePredicate72((LocalPlayer)obj2);
        list.removeIf(pred);
        Comparator comparator = resolveComparator6((AutoBrewModule)obj);
        list.sort(comparator);
        return list;
    }

    public static boolean evalCheck248(Object obj, Object obj2) {
        Object obj3 = obj2;
        Predicate pred = resolvePredicate36((AutoBrewModule)obj);
        int i = calcNum94(obj2, pred);
        Item glassBottle = Items.GLASS_BOTTLE;
        int i2 = calcNum156(obj2, glassBottle);
        if (i + i2 < 3) {
            return true;
        }

        for (Object obj4 : (Set)AutoBrewModule.Step.resolveObject445(obj)) {
            Item obj5 = (Item)obj4;
            int i3 = calcNum156(obj3, obj5);
            if (i3 == 0) {
                return true;
            }
        }

        return false;
    }

    public static boolean evalCheck254(Object obj, Object obj2) {
        Item glassBottle = Items.GLASS_BOTTLE;
        if (calcNum156(obj2, glassBottle) == 0) {
            return false;
        }

        Predicate obj3 = resolvePredicate141((AutoBrewModule)obj);
        int i = calcNum94(obj2, obj3);
        int i2 = calcNum166(obj);
        if (i >= i2) {
            return false;
        }

        if (calcNum117(obj2) > 0) {
            return true;
        }

        ItemStack mainHandItem = ((LocalPlayer)obj2).getMainHandItem();
        Item glassBottle2 = Items.GLASS_BOTTLE;
        return mainHandItem.is(glassBottle2) && ((LocalPlayer)obj2).getMainHandItem().getCount() == 1;
    }

    public static Object resolveObject454(Object obj) {
        ArrayList obj2 = new ArrayList();
        Object strengthIIValue = ((AutoBrewModule)obj).strengthIISetting.getValue();
        if ((Boolean)strengthIIValue) {
            AutoBrewModule.Recipe strength = AutoBrewModule.Recipe.STRENGTH;
            obj2.add(strength);
        }

        Object speedIIValue = ((AutoBrewModule)obj).speedIISetting.getValue();
        if ((Boolean)speedIIValue) {
            AutoBrewModule.Recipe speed = AutoBrewModule.Recipe.SPEED;
            obj2.add(speed);
        }

        Object invisibilityValue = ((AutoBrewModule)obj).invisibilitySetting.getValue();
        if ((Boolean)invisibilityValue) {
            AutoBrewModule.Recipe invisibility = AutoBrewModule.Recipe.INVISIBILITY;
            obj2.add(invisibility);
        }

        Object healingIIValue = ((AutoBrewModule)obj).healingIISetting.getValue();
        if ((Boolean)healingIIValue) {
            AutoBrewModule.Recipe healing = AutoBrewModule.Recipe.HEALING;
            obj2.add(healing);
        }

        Object splashHarmingIIValue = ((AutoBrewModule)obj).splashHarmingIISetting.getValue();
        if ((Boolean)splashHarmingIIValue) {
            AutoBrewModule.Recipe harming = AutoBrewModule.Recipe.HARMING;
            obj2.add(harming);
        }

        return obj2;
    }

    public static Object resolveObject460(Object obj, Object obj2) {
        Map obj3 = ((AutoBrewModule)obj).table87;
        Function func = resolveFunction6();
        Object obj4 = obj3.computeIfAbsent(obj2, func);
        return (AutoBrewModule.StandState)obj4;
    }

    public static int calcNum117(Object obj) {
        Object obj2 = obj;
        int i = 0;

        for (int i2 = 0; i2 < 36; i2++) {
            if (((LocalPlayer)obj2).getInventory().getItem(i2).isEmpty()) {
                i++;
            }
        }

        return i;
    }

    public static void execStep713(Object obj) {
        int obj4;
        label14: {
            if (customImpl(obj) && ((AutoBrewModule)obj).state502 != null) {
                AutoBrewModule.Kind obj2 = AutoBrewModule.Target.readKind((AutoBrewModule.Target)((AutoBrewModule)obj).state502);
                AutoBrewModule.Kind stand = AutoBrewModule.Kind.STAND;
                if (obj2 == stand) {
                    BlockPos obj3 = AutoBrewModule.Target.readPos((AutoBrewModule.Target)((AutoBrewModule)obj).state502);
                    obj4 = calcNum132(obj, obj3);
                    break label14;
                }
            }

            obj4 = -1;
        }

        ((AutoBrewModule)obj).count1007 = obj4;
    }

    public static boolean evalCheck315(Object obj, Object obj2) {
        if (!((AutoBrewModule.Recipe)obj2).enabled391) {
            AutoBrewModule.Recipe healing = AutoBrewModule.Recipe.HEALING;
            if (obj2 != healing) {
                return false;
            }

            Object splashHealingValue = ((AutoBrewModule)obj).splashHealingSetting.getValue();
            return (Boolean)splashHealingValue;
        } else {
            return true;
        }
    }

    public static Object resolveObject630(Object obj, Object obj2) {
        Vec3 obj3 = ((Vec3)obj2).subtract((Vec3)obj);
        double x = obj3.x;
        double z = obj3.z;
        double d = Math.hypot(x, z);
        float[] floats = new float[2];
        double z2 = obj3.z;
        double x2 = obj3.x;
        float f = (float)Math.toDegrees(Math.atan2(z2, x2)) - 90.0F;
        floats[0] = f;
        float f2 = (float)(-Math.toDegrees(Math.atan2(obj3.y, d)));
        floats[1] = f2;
        return floats;
    }

    public static Object resolveObject668(Object obj, Object obj2, Object obj3, boolean flag) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        boolean flag2 = flag;
        ArrayList list = new ArrayList();
        if (flag2) {
            double obj7 = ((BlockPos)obj3).getX() + 0.5;
            double d = ((BlockPos)obj3).getY() + 0.8;
            double d2 = ((BlockPos)obj3).getZ() + 0.5;
            Vec3 vec3 = new Vec3(obj7, d, d2);
            list.add(vec3);
            Vec3 vec = Vec3.atCenterOf((Vec3i)obj3);
            list.add(vec);
        } else {
            BlockState blockState = ((LocalPlayer)obj2).level().getBlockState((BlockPos)obj3);
            Level level2 = ((LocalPlayer)obj2).level();

            for (Object obj8 : blockState.getShape(level2, (BlockPos)obj3).toAabbs()) {
                AABB obj9 = ((AABB)obj8).move((BlockPos)obj6);
                Vec3 center = obj9.getCenter();
                list.add(center);
                double x = obj9.getCenter().x;
                double d3 = obj9.maxY - 0.05;
                double z = obj9.getCenter().z;
                Vec3 vec32 = new Vec3(x, d3, z);
                list.add(vec32);
            }
        }

        Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
        double d4 = ((LocalPlayer)obj2).blockInteractionRange();
        Vec3 vec2 = null;
        float maxValue = Float.MAX_VALUE;

        for (Object obj10 : list) {
            Vec3 obj11 = (Vec3)obj10;
            double d5 = obj11.distanceTo(eyePosition);
            double d6 = d4 - 0.05;
            int i = d5 != d6 ? (!Double.isNaN(d5) && !Double.isNaN(d6) ? Double.compare(d5, d6) : -1) : 0;
            if (i <= 0) {
                Vec3 obj12 = obj11.subtract(eyePosition).normalize().scale(d4);
                Vec3 vec4 = eyePosition.add(obj12);
                Level level3 = ((LocalPlayer)obj5).level();
                net.minecraft.world.level.ClipContext.Block outline = net.minecraft.world.level.ClipContext.Block.OUTLINE;
                Fluid fluid;
                if (flag2) {
                    fluid = Fluid.SOURCE_ONLY;
                } else {
                    fluid = Fluid.NONE;
                }

                ClipContext clipContext = new ClipContext(eyePosition, vec4, outline, fluid, (Entity)obj5);
                BlockHitResult blockHitResult = level3.clip(clipContext);
                AutoBrewModule.Kind kind;
                if (flag2) {
                    kind = AutoBrewModule.Kind.WATER;
                } else {
                    kind = AutoBrewModule.Kind.STAND;
                }

                AutoBrewModule.Target target = new AutoBrewModule.Target(kind, (BlockPos)obj6, obj11);
                if (AutoBrewModule.Target.evalCheck57(obj5, blockHitResult, target)) {
                    Object obj13 = resolveObject630(eyePosition, obj11);
                    float f = ((float[])obj13)[0];
                    boolean flag3 = ((AutoBrewModule)obj4).enabled399;
                    float f2;
                    if (flag3) {
                        f2 = ((AutoBrewModule)obj4).ratio1313;
                    } else {
                        f2 = ((AutoBrewModule)obj4).ratio1317;
                    }

                    float obj14 = Math.abs(Mth.wrapDegrees(f - f2));
                    float f3 = ((float[])obj13)[1];
                    boolean flag4 = ((AutoBrewModule)obj4).enabled399;
                    float f4;
                    if (flag4) {
                        f4 = ((AutoBrewModule)obj4).ratio1314;
                    } else {
                        f4 = ((AutoBrewModule)obj4).ratio1318;
                    }

                    float obj15 = Math.abs(f3 - f4);
                    float f5 = obj14 + obj15;
                    int i2 = f5 != maxValue ? (!Float.isNaN(f5) && !Float.isNaN(maxValue) ? Float.compare(f5, maxValue) : 1) : 0;
                    if (i2 < 0) {
                        maxValue = f5;
                        vec2 = obj11;
                    }
                }
            }
        }

        return vec2;
    }

    public static void execStep33(Object obj, Object obj2) {
        Object obj3 = ((AutoBrewModule)obj).table90.get(obj2);
        Long l = (Long)obj3;
        if (l != null) {
            long obj4 = ((AutoBrewModule)obj).stamp346;
            long l2 = l;
            if (Long.compare(obj4 - l2, 1200L) < 0) {
                return;
            }
        }

        Map obj5 = ((AutoBrewModule)obj).table90;
        Long l3 = ((AutoBrewModule)obj).stamp346;
        obj5.put(obj2, l3);
        String string = ((Item)obj2).getDefaultInstance().getHoverName().getString();
        NotificationsHudWidget.icon("AutoBrew", "не хватает:", string, -39296, "spark");
    }

    public static int calcNum13(Object obj, Object obj2) {
        Object obj3 = obj2;

        for (Object obj4 : ((AbstractContainerMenu)obj).slots) {
            Slot obj5 = (Slot)obj4;
            boolean flag = obj5.container instanceof Inventory;
            if (!flag && obj5.hasItem()) {
                ItemStack item = obj5.getItem();
                if (((Predicate)obj3).test(item)) {
                    return obj5.index;
                }
            }
        }

        return -1;
    }

    public static Object resolveObject83(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        ItemStack empty = ItemStack.EMPTY;
        int i = 0;

        for (int i2 = 0; i2 < 3; i2++) {
            Object obj5 = ((BrewingStandMenu)obj4).slots.get(i2);
            ItemStack item = ((Slot)obj5).getItem();
            if (!item.isEmpty()) {
                int obj6 = 0;

                for (int i3 = 0; i3 < 3; i3++) {
                    Object obj7 = ((BrewingStandMenu)obj4).slots.get(i3);
                    ItemStack item2 = ((Slot)obj7).getItem();
                    if (ItemStack.isSameItemSameComponents(item, item2)) {
                        obj6++;
                    }
                }

                if (obj6 <= i) {
                    if (obj6 != i) {
                        continue;
                    }

                    int obj8 = AutoBrewModule.Place.calcNum23(obj3, item);
                    int i4 = AutoBrewModule.Place.calcNum23(obj3, empty);
                    if (obj8 <= i4) {
                        continue;
                    }
                }

                empty = item;
                i = obj6;
            }
        }

        return empty;
    }

    public static int calcNum31(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        if (!evalCheck247(obj)) {
            return -1;
        }

        for (int i = AutoBrewModule.Recipe.calcNum3(obj); i >= 0; i--) {
            Predicate obj7 = resolvePredicate31((AutoBrewModule)obj4, i, (LocalPlayer)obj6);
            int i2 = calcNum99(obj5, obj7);
            if (i2 >= 0) {
                return i2;
            }
        }

        Predicate obj8 = resolvePredicate183((AutoBrewModule)obj4);
        if (calcNum94(obj6, obj8) > 0) {
            Item netherWart = Items.NETHER_WART;
            execStep33(obj4, netherWart);
        }

        return -1;
    }

    public static void execStep346(Object obj, Object obj2) {
        if (!customImpl(obj)) {
            Object obj3 = AutoBrewModule.Step.resolveObject351(obj2);
            if (obj3 == null) {
                Object obj4 = resolveObject142(obj, obj2);
                boolean flag = obj4 instanceof AutoBrewModule.Place;
                if (flag) {
                    obj3 = AutoBrewModule.Place.readRecipe((AutoBrewModule.Place)obj4);
                }
            }

            if (obj3 != null) {
                Map obj5 = ((AutoBrewModule)obj).table89;
                Integer i = 1;
                BiFunction biFunction = resolveBiFunction4();
                obj5.merge(obj3, i, biFunction);
            }
        }
    }

    public static int calcNum99(Object obj, Object obj2) {
        Object obj3 = obj2;

        for (Object obj4 : ((AbstractContainerMenu)obj).slots) {
            Slot obj5 = (Slot)obj4;
            if (evalCheck181(obj5) && obj5.hasItem()) {
                ItemStack item = obj5.getItem();
                if (((Predicate)obj3).test(item)) {
                    return obj5.index;
                }
            }
        }

        return -1;
    }

    public static int calcNum132(Object obj, Object obj2) {
        if (((List)resolveObject628(obj)).size() < 2) {
            return 0;
        }

        Set obj3 = ((AutoBrewModule)obj).table87.keySet();
        ArrayList list = new ArrayList(obj3);
        Comparator comparator = Comparator.comparingInt(resolveToIntFunction15());
        ToIntFunction toIntFunction = resolveToIntFunction19();
        Comparator comparator2 = comparator.thenComparingInt(toIntFunction);
        ToIntFunction toIntFunction2 = resolveToIntFunction21();
        Comparator comparator3 = comparator2.thenComparingInt(toIntFunction2);
        list.sort(comparator3);
        int i = list.indexOf(obj2);
        return Math.max(0, i) % 2;
    }

    public static boolean evalCheck387(Object obj) {
        Object invisibilityValue = ((AutoBrewModule)obj).invisibilitySetting.getValue();
        if (!(Boolean)invisibilityValue) {
            return false;
        }

        Object longInvisibilityValue = ((AutoBrewModule)obj).longInvisibilitySetting.getValue();
        return (Boolean)longInvisibilityValue;
    }

    public static int calcNum164(Object obj) {
        Object obj2 = obj;

        for (int i = 0; i < 3; i++) {
            Object obj3 = ((BrewingStandMenu)obj2).slots.get(i);
            if (!((Slot)obj3).hasItem()) {
                return i;
            }
        }

        return -1;
    }

    public static int calcNum166(Object obj) {
        int obj2 = ((AutoBrewModule)obj).table87.size();
        int i = Math.max(1, obj2);
        int i2 = 3 * i;
        return Math.min(9, i2);
    }

    public static Supplier<String> makeReturn234(AutoBrewModule autoBrewModule) {
        return () -> AutoBrewModule.readValue485(autoBrewModule);
    }

    public static Runnable makeReturn235(AutoBrewModule autoBrewModule) {
        return () -> { AutoBrewModule.writeValue380(autoBrewModule); };
    }

    public static Runnable makeReturn236(BrewAimRecorder brewAimRecorder) {
        return () -> { brewAimRecorder.toggleRecording(); };
    }

    public static Runnable makeReturn237(BrewAimRecorder brewAimRecorder) {
        return () -> { brewAimRecorder.trainNetwork(); };
    }

    public static Runnable makeReturn238(BrewAimRecorder brewAimRecorder) {
        return () -> { brewAimRecorder.clear(); };
    }

    public static BooleanSupplier makeReturn239(AutoBrewModule autoBrewModule) {
        return () -> AutoBrewModule.readValue488(autoBrewModule);
    }

    public static BooleanSupplier makeReturn240(AutoBrewModule autoBrewModule) {
        return () -> AutoBrewModule.readValue489(autoBrewModule);
    }

    public static BooleanSupplier makeReturn241(AutoBrewModule autoBrewModule) {
        return () -> AutoBrewModule.readValue490(autoBrewModule);
    }

    public static BooleanSupplier makeReturn242(AutoBrewModule autoBrewModule) {
        return () -> AutoBrewModule.readValue491(autoBrewModule);
    }

    public static Runnable makeReturn243(AutoBrewModule autoBrewModule) {
        return () -> { AutoBrewModule.writeValue381(autoBrewModule); };
    }

    public static Runnable makeReturn244(AutoBrewModule autoBrewModule, Minecraft mc) {
        return () -> { AutoBrewModule.writeValue382(autoBrewModule, mc); };
    }

    public static Comparator<AutoBrewModule.Place> makeReturn245(AutoBrewModule autoBrewModule, List list) {
        return (_p0, _p1) -> AutoBrewModule.readValue496(autoBrewModule, list, (AutoBrewModule.Place)_p0, (AutoBrewModule.Place)_p1);
    }

    public static Predicate<AutoBrewModule.Recipe> makeReturn246(LocalPlayer player) {
        return (_p0) -> AutoBrewModule.readValue497(player, (AutoBrewModule.Recipe)_p0);
    }

    public static Comparator<AutoBrewModule.Recipe> makeReturn247(AutoBrewModule autoBrewModule) {
        return (_p0, _p1) -> AutoBrewModule.readValue498(autoBrewModule, (AutoBrewModule.Recipe)_p0, (AutoBrewModule.Recipe)_p1);
    }

    public static Predicate<ItemStack> makeReturn248(Item item) {
        return (_p0) -> AutoBrewModule.readValue500(item, (ItemStack)_p0);
    }

    public static Runnable makeReturn249(Minecraft mc, LocalPlayer player, int i, int i2) {
        return () -> { AutoBrewModule.writeValue383(mc, player, i, i2); };
    }

    public static Predicate<ItemStack> makeReturn250(ItemStack stack) {
        return (_p0) -> AutoBrewModule.readValue505(stack, (ItemStack)_p0);
    }

    public static Predicate<Item> makeReturn251(ItemStack stack) {
        return (_p0) -> stack.is((Item)_p0);
    }

    public static Predicate<ItemStack> makeReturn252(Item item) {
        return (_p0) -> AutoBrewModule.readValue506(item, (ItemStack)_p0);
    }

    public static Predicate<ItemStack> makeReturn253(AutoBrewModule autoBrewModule, int i, LocalPlayer player) {
        return (_p0) -> AutoBrewModule.readValue507(autoBrewModule, i, player, (ItemStack)_p0);
    }

    public static Predicate<ItemStack> makeReturn254(AutoBrewModule autoBrewModule) {
        return (_p0) -> AutoBrewModule.readValue508(autoBrewModule, (ItemStack)_p0);
    }

    public static Predicate<ItemStack> makeReturn255(AutoBrewModule autoBrewModule) {
        return (_p0) -> AutoBrewModule.readValue511(autoBrewModule, (ItemStack)_p0);
    }

    public static Predicate<ItemStack> makeReturn256(AutoBrewModule autoBrewModule) {
        return (_p0) -> AutoBrewModule.readValue512(autoBrewModule, (ItemStack)_p0);
    }

    public static Predicate<ItemStack> makeReturn257(Item item) {
        return (_p0) -> AutoBrewModule.readValue514(item, (ItemStack)_p0);
    }

    public static Predicate<ItemStack> makeReturn258(AutoBrewModule autoBrewModule) {
        return (_p0) -> AutoBrewModule.readValue515(autoBrewModule, (ItemStack)_p0);
    }

    public static Predicate<ItemStack> makeReturn259(AutoBrewModule autoBrewModule) {
        return (_p0) -> AutoBrewModule.readValue516(autoBrewModule, (ItemStack)_p0);
    }

    public static Predicate<ItemStack> makeReturn260(AutoBrewModule autoBrewModule) {
        return (_p0) -> AutoBrewModule.readValue511(autoBrewModule, (ItemStack)_p0);
    }

    public static Predicate<ItemStack> makeReturn261(AutoBrewModule autoBrewModule) {
        return (_p0) -> AutoBrewModule.readValue517(autoBrewModule, (ItemStack)_p0);
    }

    public static Comparator<BlockPos> makeReturn262(LocalPlayer player) {
        return (_p0, _p1) -> AutoBrewModule.readValue518(player, (BlockPos)_p0, (BlockPos)_p1);
    }

    public static Predicate<ItemStack> makeReturn263(AutoBrewModule autoBrewModule) {
        return (_p0) -> AutoBrewModule.readValue519(autoBrewModule, (ItemStack)_p0);
    }

    public static Predicate<ItemStack> makeReturn264(AutoBrewModule autoBrewModule) {
        return (_p0) -> AutoBrewModule.readValue520(autoBrewModule, (ItemStack)_p0);
    }

    public static Runnable makeReturn265(Minecraft mc, LocalPlayer player, int i, int i2) {
        return () -> { AutoBrewModule.writeValue384(mc, player, i, i2); };
    }

    public static Predicate<Item> makeReturn266(LocalPlayer player) {
        return (_p0) -> AutoBrewModule.readValue521(player, (Item)_p0);
    }

    public static String readValue485(AutoBrewModule autoBrewModule) {
        return autoBrewModule.recipeLabel();
    }

    public static void writeValue380(AutoBrewModule autoBrewModule) {
        autoBrewModule.openRecipe();
    }

    public static String readValue486() {
        return lmb_new_0();
    }

    public static String readValue487() {
        return lmb_new_1();
    }

    public static boolean readValue488(AutoBrewModule autoBrewModule) {
        return autoBrewModule.lmb_new_2();
    }

    public static boolean readValue489(AutoBrewModule autoBrewModule) {
        return autoBrewModule.lmb_new_3();
    }

    public static boolean readValue490(AutoBrewModule autoBrewModule) {
        return autoBrewModule.lmb_new_4();
    }

    public static boolean readValue491(AutoBrewModule autoBrewModule) {
        return autoBrewModule.custom();
    }

    public static void writeValue381(AutoBrewModule autoBrewModule) {
        autoBrewModule.lmb_new_5();
    }

    public static int readValue492(BlockPos pos) {
        return lmb_laneOf_0(pos);
    }

    public static int readValue493(BlockPos pos) {
        return lmb_laneOf_1(pos);
    }

    public static int readValue494(BlockPos pos) {
        return lmb_laneOf_2(pos);
    }

    public static boolean readValue495(ItemStack stack) {
        return lmb_estimate_0(stack);
    }

    public static void writeValue382(AutoBrewModule autoBrewModule, Minecraft mc) {
        autoBrewModule.lmb_openRecipe_0(mc);
    }

    public static int readValue496(AutoBrewModule autoBrewModule, List list, AutoBrewModule.Place place, AutoBrewModule.Place place2) {
        return autoBrewModule.lmb_places_0(list, place, place2);
    }

    public static boolean readValue497(LocalPlayer player, AutoBrewModule.Recipe recipe) {
        return lmb_startable_0(player, recipe);
    }

    public static int readValue498(AutoBrewModule autoBrewModule, AutoBrewModule.Recipe recipe, AutoBrewModule.Recipe recipe2) {
        return autoBrewModule.lmb_startable_1(recipe, recipe2);
    }

    public static Item readValue499(AutoBrewModule.Recipe recipe) {
        return lmb_ingredientsFor_0(recipe);
    }

    public static boolean readValue500(Item item, ItemStack stack) {
        return lmb_count_0(item, stack);
    }

    public static void writeValue383(Minecraft mc, LocalPlayer player, int i, int i2) {
        lmb_drinkInvisibility_0(mc, player, i, i2);
    }

    public static AutoBrewModule.StandState readValue501(BlockPos pos) {
        return lmb_state_0(pos);
    }

    public static AutoBrewModule.ChestState readValue502(BlockPos pos) {
        return lmb_chest_0(pos);
    }

    public static boolean readValue504(ItemStack stack) {
        return lmb_planStand_0(stack);
    }

    public static boolean readValue505(ItemStack stack, ItemStack stack2) {
        return lmb_planStand_1(stack, stack2);
    }

    public static boolean readValue506(Item item, ItemStack stack) {
        return lmb_planStand_2(item, stack);
    }

    public static boolean readValue507(AutoBrewModule autoBrewModule, int i, LocalPlayer player, ItemStack stack) {
        return autoBrewModule.lmb_chooseInput_0(i, player, stack);
    }

    public static boolean readValue508(AutoBrewModule autoBrewModule, ItemStack stack) {
        return autoBrewModule.lmb_chooseInput_2(stack);
    }

    public static boolean readValue509(ItemStack stack) {
        return lmb_planChest_0(stack);
    }

    public static boolean readValue510(ItemStack stack) {
        return lmb_planChest_1(stack);
    }

    public static boolean readValue511(AutoBrewModule autoBrewModule, ItemStack stack) {
        return autoBrewModule.isFinished(stack);
    }

    public static boolean readValue512(AutoBrewModule autoBrewModule, ItemStack stack) {
        return autoBrewModule.lmb_planChest_2(stack);
    }

    public static boolean readValue513(ItemStack stack) {
        return lmb_planChest_3(stack);
    }

    public static boolean readValue514(Item item, ItemStack stack) {
        return lmb_planChest_4(item, stack);
    }

    public static boolean readValue515(AutoBrewModule autoBrewModule, ItemStack stack) {
        return autoBrewModule.lmb_thirsty_0(stack);
    }

    public static boolean readValue516(AutoBrewModule autoBrewModule, ItemStack stack) {
        return autoBrewModule.lmb_lacking_0(stack);
    }

    public static boolean readValue517(AutoBrewModule autoBrewModule, ItemStack stack) {
        return autoBrewModule.lmb_chooseTarget_0(stack);
    }

    public static int readValue518(LocalPlayer player, BlockPos pos, BlockPos pos2) {
        return lmb_chooseTarget_1(player, pos, pos2);
    }

    public static boolean readValue519(AutoBrewModule autoBrewModule, ItemStack stack) {
        return autoBrewModule.lmb_lackingText_0(stack);
    }

    public static boolean readValue520(AutoBrewModule autoBrewModule, ItemStack stack) {
        return autoBrewModule.lmb_needsWater_0(stack);
    }

    public static void writeValue384(Minecraft mc, LocalPlayer player, int i, int i2) {
        lmb_fill_0(mc, player, i, i2);
    }

    public static boolean readValue521(LocalPlayer player, Item item) {
        return lmb_chooseInput_1(player, item);
    }

    static {
        int[][] obj = new int[6][];
        int[] ints = new int[]{0, 1, 3, 2};
        ((Object[])obj)[0] = ints;
        int[] ints2 = new int[]{4, 6, 7, 5};
        ((Object[])obj)[1] = ints2;
        int[] ints3 = new int[]{0, 4, 5, 1};
        ((Object[])obj)[2] = ints3;
        int[] ints4 = new int[]{2, 3, 7, 6};
        ((Object[])obj)[3] = ints4;
        int[] ints5 = new int[]{0, 2, 6, 4};
        ((Object[])obj)[4] = ints5;
        int[] ints6 = new int[]{1, 5, 7, 3};
        ((Object[])obj)[5] = ints6;
        countArray50 = obj;
    }

    public static final class ChestState {
        public long stamp342;
        public long stamp343;
        public boolean enabled390;
    }

    public record Click(int slot, int button, ContainerInput input) {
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

        public int slot() {
            return slotImpl(this);
        }

        public int button() {
            return buttonImpl(this);
        }

        public ContainerInput input() {
            return (ContainerInput)inputImpl(this);
        }

        private static String buildText53(AutoBrewModule.Click click) {
            return RecordSupport.toString(click, AutoBrewModule.Click.class, "slot;button;input", "1:slot\n1:button\n1:input");
        }

        private static int calcNum223(AutoBrewModule.Click click) {
            return RecordSupport.hashCode(click, AutoBrewModule.Click.class, "slot;button;input", "1:slot\n1:button\n1:input");
        }

        private static boolean evalCheck524(AutoBrewModule.Click click, Object obj) {
            return RecordSupport.equals(click, obj, AutoBrewModule.Click.class, "slot;button;input", "1:slot\n1:button\n1:input");
        }

        public static int buttonImpl(Object instance) {
            return ((AutoBrewModule.Click)instance).button;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck524((AutoBrewModule.Click)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum223((AutoBrewModule.Click)instance);
        }

        public static Object inputImpl(Object instance) {
            return ((AutoBrewModule.Click)instance).input;
        }

        public static int slotImpl(Object instance) {
            return ((AutoBrewModule.Click)instance).slot;
        }

        public static Object toStringImpl(Object instance) {
            return buildText53((AutoBrewModule.Click)instance);
        }

        public static int readSlot(AutoBrewModule.Click click) {
            return click.slot;
        }

        public static int readButton(AutoBrewModule.Click click) {
            return click.button;
        }

        public static ContainerInput readInput(AutoBrewModule.Click click) {
            return click.input;
        }

        public static Object resolveObject499(int i, int i2) {
            ContainerInput pickup = ContainerInput.PICKUP;
            AutoBrewModule.Click click = new AutoBrewModule.Click(i, 0, pickup);
            ContainerInput pickup2 = ContainerInput.PICKUP;
            AutoBrewModule.Click click2 = new AutoBrewModule.Click(i2, 1, pickup2);
            ContainerInput pickup3 = ContainerInput.PICKUP;
            AutoBrewModule.Click click3 = new AutoBrewModule.Click(i, 0, pickup3);
            return List.of(click, click2, click3);
        }

        public static Object resolveObject585(int i) {
            ContainerInput quickMove = ContainerInput.QUICK_MOVE;
            return List.of(new AutoBrewModule.Click(i, 0, quickMove));
        }
    }

    public enum Kind {
        STAND,
        CHEST,
        WATER;

        public static Object resolveObject263(Object obj) {
            Enum obj2 = Enum.valueOf(AutoBrewModule.Kind.class, (String)obj);
            return (AutoBrewModule.Kind)obj2;
        }

        public static Object resolveObject683() {
            return (AutoBrewModule.Kind[])values().clone();
        }

        public static Object resolveObject664() {
            AutoBrewModule.Kind[] obj = new AutoBrewModule.Kind[3];
            AutoBrewModule.Kind stand = STAND;
            obj[0] = stand;
            AutoBrewModule.Kind chest = CHEST;
            obj[1] = chest;
            AutoBrewModule.Kind water = WATER;
            obj[2] = water;
            return obj;
        }
    }

    public enum Phase {
        IDLE,
        OPENING,
        CONTAINER;

        public static Object resolveObject625(Object obj) {
            Enum obj2 = Enum.valueOf(AutoBrewModule.Phase.class, (String)obj);
            return (AutoBrewModule.Phase)obj2;
        }

        public static Object resolveObject26() {
            return (AutoBrewModule.Phase[])values().clone();
        }

        public static Object resolveObject225() {
            AutoBrewModule.Phase[] obj = new AutoBrewModule.Phase[3];
            AutoBrewModule.Phase idle = IDLE;
            obj[0] = idle;
            AutoBrewModule.Phase opening = OPENING;
            obj[1] = opening;
            AutoBrewModule.Phase container = CONTAINER;
            obj[2] = container;
            return obj;
        }
    }

    public record Place(AutoBrewModule.Recipe recipe, int index) {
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

        public AutoBrewModule.Recipe recipe() {
            Object instance = this;
            return (AutoBrewModule.Recipe)(((AutoBrewModule.Place)instance).recipe);
                }

        public int index() {
            return indexImpl(this);
        }

        private static String buildText113(AutoBrewModule.Place place) {
            return RecordSupport.toString(place, AutoBrewModule.Place.class, "recipe;index", "1:recipe\n1:index");
        }

        private static int calcNum266(AutoBrewModule.Place place) {
            return RecordSupport.hashCode(place, AutoBrewModule.Place.class, "recipe;index", "1:recipe\n1:index");
        }

        private static boolean evalCheck577(AutoBrewModule.Place place, Object obj) {
            return RecordSupport.equals(place, obj, AutoBrewModule.Place.class, "recipe;index", "1:recipe\n1:index");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck577((AutoBrewModule.Place)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum266((AutoBrewModule.Place)instance);
        }

        public static int indexImpl(Object instance) {
            return ((AutoBrewModule.Place)instance).index;
        }

        public static Object toStringImpl(Object instance) {
            return buildText113((AutoBrewModule.Place)instance);
        }

        public static int calcNum23(Object obj, Object obj2) {
            Object obj3 = obj2;
            if (!AutoBrewModule.customImpl(obj)) {
                Holder water = Potions.WATER;
                if (AutoBrewModule.runStep330(obj2, water)) {
                    return 0;
                } else {
                    Holder awkward = Potions.AWKWARD;
                    if (AutoBrewModule.runStep330(obj2, awkward)) {
                        return 1;
                    } else {
                        Object obj6 = AutoBrewModule.resolveObject142(obj, obj2);
                        if (obj6 != null && resolveObject556(obj, obj6) != null) {
                            int index = ((AutoBrewModule.Place)obj6).index;
                            return 2 + index;
                        } else {
                            return -1;
                        }
                    }
                }
            } else {
                int obj4 = -1;

                for (Object obj5 : (List)AutoBrewModule.resolveObject122(obj)) {
                    int stepOfResult = BrewingRecipeChain.stepOfImpl((BrewingRecipeChain)obj5, obj3);
                    obj4 = Math.max(obj4, stepOfResult);
                }

                return obj4;
            }
        }

        public static int calcNum128(Object obj, Object obj2, Object obj3) {
            AutoBrewModule.Recipe recipe = ((AutoBrewModule.Place)obj2).recipe;
            boolean flag = ((List)obj3).contains(recipe);
            byte b;
            if (flag) {
                b = 0;
            } else {
                b = 2;
            }

            Object obj4 = resolveObject556(obj, obj2);
            byte b2;
            if (obj4 != null) {
                b2 = 0;
            } else {
                b2 = 1;
            }

            int obj5 = (b + b2) * 100000;
            Map map = AutoBrewModule.readValue201((AutoBrewModule)obj);
            AutoBrewModule.Recipe recipe2 = ((AutoBrewModule.Place)obj2).recipe;
            Integer i = 0;
            Object orDefault = map.getOrDefault(recipe2, i);
            int i2 = (Integer)orDefault;
            int i3 = Math.min(99999, i2);
            return obj5 + i3;
        }

        public static Object resolveObject556(Object obj, Object obj2) {
            int obj3 = ((AutoBrewModule.Place)obj2).index + 1;
            AutoBrewModule.Recipe recipe = ((AutoBrewModule.Place)obj2).recipe;
            int i = AutoBrewModule.Recipe.calcNum112(obj, recipe);
            if (obj3 < i) {
                AutoBrewModule.Step[] obj4 = ((AutoBrewModule.Place)obj2).recipe.stepArray;
                int i2 = ((AutoBrewModule.Place)obj2).index + 1;
                return AutoBrewModule.Step.readIngredient(obj4[i2]);
            }

            AutoBrewModule.Recipe recipe2 = ((AutoBrewModule.Place)obj2).recipe;
            boolean flag = AutoBrewModule.evalCheck315(obj, recipe2);
            Item item;
            if (flag) {
                item = Items.GUNPOWDER;
            } else {
                item = null;
            }

            return item;
        }

        public static AutoBrewModule.Recipe readRecipe(AutoBrewModule.Place place) {
            return place.recipe;
        }

        public static int calcNum136(Object obj, Object obj2, Object obj3, Object obj4) {
            Object obj5 = obj2;
            Object obj6 = obj3;
            int i = calcNum23(obj, obj2);
            if (AutoBrewModule.customImpl(obj)) {
                for (Object obj7 : (List)AutoBrewModule.resolveObject122(obj)) {
                    BrewingRecipeChain obj8 = (BrewingRecipeChain)obj7;
                    int i2 = BrewingRecipeChain.stepOfImpl(obj8, obj5);
                    if (i2 >= 0) {
                        int stepCountResult = BrewingRecipeChain.stepCountImpl(obj8);
                        int stepOfResult = BrewingRecipeChain.stepOfImpl(obj8, obj5);
                        int i3 = stepCountResult - stepOfResult;
                        return Math.max(1, i3);
                    }
                }

                return 1;
            } else if (i == 0) {
                Object obj9 = AutoBrewModule.resolveObject404(obj, obj4);
                boolean empty = ((List)obj9).isEmpty();
                int i4;
                if (empty) {
                    i4 = 0;
                } else {
                    Object first = ((List)obj9).getFirst();
                    AutoBrewModule.Recipe recipe2 = (AutoBrewModule.Recipe)first;
                    i4 = runStep174(obj, recipe2);
                }

                return 1 + i4;
            } else if (i != 1) {
                if (i >= 2) {
                    Object obj14 = AutoBrewModule.resolveObject142(obj, obj2);
                    AutoBrewModule.Recipe recipe = ((AutoBrewModule.Place)obj14).recipe;
                    int i6 = runStep174(obj, recipe);
                    int i7 = ((AutoBrewModule.Place)obj14).index + 1;
                    int i8 = i6 - i7;
                    return Math.max(1, i8);
                } else {
                    return 1;
                }
            } else {
                for (Object obj10 : (List)AutoBrewModule.resolveObject404(obj, obj4)) {
                    AutoBrewModule.Recipe obj11 = (AutoBrewModule.Recipe)obj10;
                    Item item = AutoBrewModule.Step.readIngredient(obj11.stepArray[0]);
                    boolean flag = ((ItemStack)obj6).is(item);
                    if (flag) {
                        return runStep174(obj, obj11);
                    }
                }

                AutoBrewModule.Recipe[] obj12 = AutoBrewModule.Recipe.values();
                int length = Array.getLength(obj12);

                for (int i5 = 0; i5 < length; i5++) {
                    Object obj13 = obj12[i5];
                    Item item2 = AutoBrewModule.Step.readIngredient(((AutoBrewModule.Recipe)obj13).stepArray[0]);
                    if (((ItemStack)obj6).is(item2)) {
                        return runStep174(obj, obj13);
                    }
                }

                return 1;
            }

        }

        public static int runStep174(Object obj, Object obj2) {
            int obj3 = AutoBrewModule.Recipe.calcNum112(obj, obj2);
            boolean flag = AutoBrewModule.evalCheck315(obj, obj2);
            byte b;
            if (flag) {
                b = 1;
            } else {
                b = 0;
            }

            return obj3 + b;
        }
    }

    public enum Recipe {
        STRENGTH(false, new AutoBrewModule.Step(Items.BLAZE_POWDER, Potions.STRENGTH), new AutoBrewModule.Step(Items.GLOWSTONE_DUST, Potions.STRONG_STRENGTH)),
        SPEED(false, new AutoBrewModule.Step(Items.SUGAR, Potions.SWIFTNESS), new AutoBrewModule.Step(Items.GLOWSTONE_DUST, Potions.STRONG_SWIFTNESS)),
        INVISIBILITY(
            false,
            new AutoBrewModule.Step(Items.GOLDEN_CARROT, Potions.NIGHT_VISION),
            new AutoBrewModule.Step(Items.FERMENTED_SPIDER_EYE, Potions.INVISIBILITY),
            new AutoBrewModule.Step(Items.REDSTONE, Potions.LONG_INVISIBILITY)
        ),
        HEALING(
            false,
            new AutoBrewModule.Step(Items.GLISTERING_MELON_SLICE, Potions.HEALING),
            new AutoBrewModule.Step(Items.GLOWSTONE_DUST, Potions.STRONG_HEALING)
        ),
        HARMING(
            true,
            new AutoBrewModule.Step(Items.GLISTERING_MELON_SLICE, Potions.HEALING),
            new AutoBrewModule.Step(Items.FERMENTED_SPIDER_EYE, Potions.HARMING),
            new AutoBrewModule.Step(Items.GLOWSTONE_DUST, Potions.STRONG_HARMING)
        );

        public final boolean enabled391;
        public final AutoBrewModule.Step[] stepArray;

        Recipe(boolean flag, AutoBrewModule.Step... stepArr) {
            this.enabled391 = flag;
            this.stepArray = stepArr;
        }

        public static Object resolveObject252(Object obj) {
            Enum obj2 = Enum.valueOf(AutoBrewModule.Recipe.class, (String)obj);
            return (AutoBrewModule.Recipe)obj2;
        }

        public static Object resolveObject159() {
            return (AutoBrewModule.Recipe[])values().clone();
        }

        public static Object resolveObject201() {
            AutoBrewModule.Recipe[] obj = new AutoBrewModule.Recipe[5];
            AutoBrewModule.Recipe strength = STRENGTH;
            obj[0] = strength;
            AutoBrewModule.Recipe speed = SPEED;
            obj[1] = speed;
            AutoBrewModule.Recipe invisibility = INVISIBILITY;
            obj[2] = invisibility;
            AutoBrewModule.Recipe healing = HEALING;
            obj[3] = healing;
            AutoBrewModule.Recipe harming = HARMING;
            obj[4] = harming;
            return obj;
        }

        public static int calcNum112(Object obj, Object obj2) {
            AutoBrewModule.Recipe invisibility = INVISIBILITY;
            return obj2 == invisibility && !AutoBrewModule.evalCheck387(obj) ? 2 : Array.getLength(((AutoBrewModule.Recipe)obj2).stepArray);

        }

        public static int calcNum3(Object obj) {
            if (AutoBrewModule.customImpl(obj)) {
                int obj2 = 0;

                for (Object obj3 : (List)AutoBrewModule.resolveObject628(obj)) {
                    int obj4 = BrewingRecipeChain.stepCountImpl((BrewingRecipeChain)obj3) - 1;
                    obj2 = Math.max(obj2, obj4);
                }

                return obj2;
            } else {
                int obj5 = 1;
                AutoBrewModule.Recipe[] recipeArr = values();
                int length = Array.getLength(recipeArr);

                for (int i = 0; i < length; i++) {
                    int length2 = Array.getLength(recipeArr[i].stepArray);
                    int i2 = 1 + length2;
                    obj5 = Math.max(obj5, i2);
                }

                return obj5;
            }

        }
    }

    public static final class StandState {
        public long stamp344;
        public long stamp345;
        public boolean enabled392;
        public boolean enabled393;
        public boolean enabled394;
    }

    public record Step(Item ingredient, Holder<Potion> result) {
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

        public Item ingredient() {
            Object instance = this;
            return (Item)(((AutoBrewModule.Step)instance).ingredient);
                }

        public Holder<Potion> result() {
            return (Holder<Potion>)resultImpl(this);
        }

        private static String buildText24(AutoBrewModule.Step step) {
            return RecordSupport.toString(step, AutoBrewModule.Step.class, "ingredient;result", "1:ingredient\n1:result");
        }

        private static int calcNum268(AutoBrewModule.Step step) {
            return RecordSupport.hashCode(step, AutoBrewModule.Step.class, "ingredient;result", "1:ingredient\n1:result");
        }

        private static boolean evalCheck467(AutoBrewModule.Step step, Object obj) {
            return RecordSupport.equals(step, obj, AutoBrewModule.Step.class, "ingredient;result", "1:ingredient\n1:result");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck467((AutoBrewModule.Step)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum268((AutoBrewModule.Step)instance);
        }

        public static Object resultImpl(Object instance) {
            return ((AutoBrewModule.Step)instance).result;
        }

        public static Object toStringImpl(Object instance) {
            return buildText24((AutoBrewModule.Step)instance);
        }

        public static Item readIngredient(AutoBrewModule.Step step) {
            return step.ingredient;
        }

        public static Object resolveObject351(Object obj) {
            Item splashPotion = Items.SPLASH_POTION;
            if (!((ItemStack)obj).is(splashPotion)) {
                return null;
            }

            DataComponentType potionContents = DataComponents.POTION_CONTENTS;
            Object obj2 = ((ItemStack)obj).get(potionContents);
            PotionContents potionContents2 = (PotionContents)obj2;
            if (potionContents2 == null) {
                return null;
            }

            AutoBrewModule.Recipe[] obj3 = AutoBrewModule.Recipe.values();
            int length = Array.getLength(obj3);

            for (int i = 0; i < length; i++) {
                Object obj4 = obj3[i];
                if (!((AutoBrewModule.Recipe)obj4).enabled391) {
                    AutoBrewModule.Recipe healing = AutoBrewModule.Recipe.HEALING;
                    if (obj4 != healing) {
                        continue;
                    }
                }

                AutoBrewModule.Step[] obj5 = ((AutoBrewModule.Recipe)obj4).stepArray;
                int i2 = Array.getLength(((AutoBrewModule.Recipe)obj4).stepArray) - 1;
                Holder result = obj5[i2].result;
                if (potionContents2.is(result)) {
                    return obj4;
                }
            }

            return null;

        }

        public static Holder readResult(AutoBrewModule.Step step) {
            return step.result;
        }

        public static Object resolveObject445(Object obj) {
            Object obj2 = obj;
            LinkedHashSet linkedHashSet = new LinkedHashSet();
            Item netherWart = Items.NETHER_WART;
            linkedHashSet.add(netherWart);
            Item blazePowder = Items.BLAZE_POWDER;
            linkedHashSet.add(blazePowder);
            if (AutoBrewModule.customImpl(obj)) {
                Item netherWart2 = Items.NETHER_WART;
                linkedHashSet.remove(netherWart2);

                for (Object obj3 : (List)AutoBrewModule.resolveObject628(obj)) {
                    Object reagentsResult = BrewingRecipeChain.reagentsImpl((BrewingRecipeChain)obj3);
                    linkedHashSet.addAll((Collection)reagentsResult);
                }

                return linkedHashSet;
            } else {
                for (Object obj4 : (List)AutoBrewModule.resolveObject454(obj)) {
                    AutoBrewModule.Recipe obj5 = (AutoBrewModule.Recipe)obj4;
                    int i = 0;

                    while (true) {
                        int obj6 = AutoBrewModule.Recipe.calcNum112(obj2, obj5);
                        if (i >= obj6) {
                            if (AutoBrewModule.evalCheck315(obj2, obj5)) {
                                Item gunpowder = Items.GUNPOWDER;
                                linkedHashSet.add(gunpowder);
                            }
                            break;
                        }

                        Item ingredient = obj5.stepArray[i].ingredient;
                        linkedHashSet.add(ingredient);
                        i++;
                    }
                }

                return linkedHashSet;
            }
        }
    }

    public record Target(AutoBrewModule.Kind kind, BlockPos pos, Vec3 point) {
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

        public AutoBrewModule.Kind kind() {
            return (AutoBrewModule.Kind)kindImpl(this);
        }

        public BlockPos pos() {
            return (BlockPos)posImpl(this);
        }

        public Vec3 point() {
            return (Vec3)pointImpl(this);
        }

        private static String buildText107(AutoBrewModule.Target target) {
            return RecordSupport.toString(target, AutoBrewModule.Target.class, "kind;pos;point", "1:kind\n1:pos\n1:point");
        }

        private static int calcNum185(AutoBrewModule.Target target) {
            return RecordSupport.hashCode(target, AutoBrewModule.Target.class, "kind;pos;point", "1:kind\n1:pos\n1:point");
        }

        private static boolean evalCheck506(AutoBrewModule.Target target, Object obj) {
            return RecordSupport.equals(target, obj, AutoBrewModule.Target.class, "kind;pos;point", "1:kind\n1:pos\n1:point");
        }

        public static AutoBrewModule.Kind readKind(AutoBrewModule.Target target) {
            return target.kind;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck506((AutoBrewModule.Target)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum185((AutoBrewModule.Target)instance);
        }

        public static Object kindImpl(Object instance) {
            return ((AutoBrewModule.Target)instance).kind;
        }

        public static Object pointImpl(Object instance) {
            return ((AutoBrewModule.Target)instance).point;
        }

        public static Object posImpl(Object instance) {
            return ((AutoBrewModule.Target)instance).pos;
        }

        public static Object toStringImpl(Object instance) {
            return buildText107((AutoBrewModule.Target)instance);
        }

        public static boolean evalCheck57(Object obj, Object obj2, Object obj3) {
            if (obj2 != null) {
                Type type = ((BlockHitResult)obj2).getType();
                Type block = Type.BLOCK;
                if (type == block) {
                    BlockPos blockPos = ((BlockHitResult)obj2).getBlockPos();
                    BlockPos pos = ((AutoBrewModule.Target)obj3).pos;
                    if (blockPos.equals(pos)) {
                        AutoBrewModule.Kind kind = ((AutoBrewModule.Target)obj3).kind;
                        AutoBrewModule.Kind water = AutoBrewModule.Kind.WATER;
                        if (kind != water) {
                            return true;
                        }

                        Level obj4 = ((LocalPlayer)obj).level();
                        BlockPos blockPos2 = ((BlockHitResult)obj2).getBlockPos();
                        FluidState fluidState = obj4.getFluidState(blockPos2);
                        if (!fluidState.isSource()) {
                            return false;
                        }

                        TagKey water2 = FluidTags.WATER;
                        return fluidState.is(water2);
                    }
                }
            }

            return false;
        }

        public static Vec3 readPoint(AutoBrewModule.Target target) {
            return target.point;
        }

        public static BlockPos readPos(AutoBrewModule.Target target) {
            return target.pos;
        }
    }
}
