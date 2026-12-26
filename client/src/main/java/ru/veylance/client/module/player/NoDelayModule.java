package ru.veylance.client.module.player;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.MultiSelectSetting;
import ru.veylance.client.module.SliderSetting;

import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class NoDelayModule extends ClientModule {
    private final BooleanSetting jumpSetting;
    private final BooleanSetting rightClickSetting;
    private final BooleanSetting experienceSetting;
    private final MultiSelectSetting actionsSetting;
    private final SliderSetting jumpDelaySetting;
    private final SliderSetting rightClickDelaySetting;
    private final SliderSetting experienceDelaySetting;
    private Object state529;
    private Object state530;
    private final NoDelayModule.Cooldown cooldown1;
    private final NoDelayModule.Cooldown cooldown2;
    private final NoDelayModule.Cooldown cooldown3;

    public NoDelayModule() {
        super("nodelay", "NoDelay", ModuleCategory.PLAYER, "hud-alarm", 192.0F, false);
        this.jumpSetting = new BooleanSetting("jump", "Jump", true);
        this.rightClickSetting = new BooleanSetting("rightClick", "Right click", true);
        this.experienceSetting = new BooleanSetting("experience", "Experience", true);
        BooleanSetting jumpSetting = this.jumpSetting;
        BooleanSetting rightClickSetting = this.rightClickSetting;
        BooleanSetting experienceSetting = this.experienceSetting;
        List list = List.of(jumpSetting, rightClickSetting, experienceSetting);
        this.actionsSetting = (MultiSelectSetting)this.addSetting(new MultiSelectSetting("actions", "Actions", list));
        this.jumpDelaySetting = (SliderSetting)this.addSetting(new SliderSetting("jumpDelay", "Jump delay", 0, 1000, 10, 0));
        this.rightClickDelaySetting = (SliderSetting)this.addSetting(new SliderSetting("useDelay", "Right-click delay", 0, 1000, 10, 0));
        this.experienceDelaySetting = (SliderSetting)this.addSetting(new SliderSetting("experienceDelay", "Experience delay", 0, 1000, 10, 0));
        this.cooldown1 = new NoDelayModule.Cooldown();
        this.cooldown2 = new NoDelayModule.Cooldown();
        this.cooldown3 = new NoDelayModule.Cooldown();
        SliderSetting jumpDelaySetting = this.jumpDelaySetting;
        BooleanSetting jumpSetting2 = this.jumpSetting;
        Objects.requireNonNull(jumpSetting2);
        BooleanSupplier booleanSupplier = resolveBooleanSupplier15(jumpSetting2);
        jumpDelaySetting.setVisibility(booleanSupplier);
        SliderSetting rightClickDelaySetting = this.rightClickDelaySetting;
        BooleanSetting rightClickSetting2 = this.rightClickSetting;
        Objects.requireNonNull(rightClickSetting2);
        BooleanSupplier booleanSupplier2 = resolveBooleanSupplier37(rightClickSetting2);
        rightClickDelaySetting.setVisibility(booleanSupplier2);
        SliderSetting experienceDelaySetting = this.experienceDelaySetting;
        BooleanSetting experienceSetting2 = this.experienceSetting;
        Objects.requireNonNull(experienceSetting2);
        BooleanSupplier booleanSupplier3 = resolveBooleanSupplier5(experienceSetting2);
        experienceDelaySetting.setVisibility(booleanSupplier3);
    }

    public MultiSelectSetting resolveMultiSelectSetting4() {
        Object obj = this;
        return (MultiSelectSetting)(((NoDelayModule)obj).actionsSetting);
        }

    public BooleanSetting resolveBooleanSetting27() {
        Object obj = this;
        return (BooleanSetting)(((NoDelayModule)obj).jumpSetting);
        }

    public BooleanSetting resolveBooleanSetting28() {
        Object obj = this;
        return (BooleanSetting)(((NoDelayModule)obj).rightClickSetting);
        }

    public BooleanSetting resolveBooleanSetting26() {
        Object obj = this;
        return (BooleanSetting)(((NoDelayModule)obj).experienceSetting);
        }

    public SliderSetting resolveSliderSetting21() {
        Object obj = this;
        return (SliderSetting)(((NoDelayModule)obj).jumpDelaySetting);
        }

    public SliderSetting resolveSliderSetting22() {
        Object obj = this;
        return (SliderSetting)(((NoDelayModule)obj).rightClickDelaySetting);
        }

    public SliderSetting resolveSliderSetting20() {
        Object obj = this;
        return (SliderSetting)(((NoDelayModule)obj).experienceDelaySetting);
        }

    public boolean check266(Minecraft mc) {
        return runStep129(this, mc);
    }

    public boolean check263(Minecraft mc, LivingEntity living) {
        return runStep(this, mc, living);
    }

    public boolean check268() {
        Object obj = this;
        NoDelayModule.Cooldown cooldown = ((NoDelayModule)obj).cooldown1;
        Object jumpDelayValue = ((NoDelayModule)obj).jumpDelaySetting.getValue();
        int i = (Integer)jumpDelayValue;
        return NoDelayModule.Cooldown.isReadyImpl(cooldown, i);
        }

    public void update161(Minecraft var1_arg, LivingEntity var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        if (runStep(obj, obj2, obj3)) {
            NoDelayModule.Cooldown.recordImpl(((NoDelayModule)obj).cooldown1);
        }
        }

    public boolean check267(Minecraft var1_arg, InteractionHand var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        ItemStack itemInHand = ((Minecraft)obj2).player.getItemInHand((InteractionHand)obj3);
        Item experienceBottle = Items.EXPERIENCE_BOTTLE;
        return itemInHand.is(experienceBottle);
        }

    public boolean check269(boolean flag) {
        Object obj = this;
        boolean flag2 = flag;
        NoDelayModule.Cooldown cooldown;
        if (flag2) {
            cooldown = ((NoDelayModule)obj).cooldown3;
        } else {
            cooldown = ((NoDelayModule)obj).cooldown2;
        }

        SliderSetting obj2;
        if (flag2) {
            obj2 = ((NoDelayModule)obj).experienceDelaySetting;
        } else {
            obj2 = ((NoDelayModule)obj).rightClickDelaySetting;
        }

        Object obj3 = obj2.getValue();
        int i = (Integer)obj3;
        return NoDelayModule.Cooldown.isReadyImpl(cooldown, i);
        }

    public boolean check265(boolean flag) {
        return runStep295(this, flag);
    }

    public boolean check264() {
        Object obj = this;
        Object rightClickValue = ((NoDelayModule)obj).rightClickSetting.getValue();
        if ((Boolean)rightClickValue) {
            return true;
        }

        Object experienceValue = ((NoDelayModule)obj).experienceSetting.getValue();
        return (Boolean)experienceValue;
        }

    public void update162(Minecraft var1_arg, boolean flag, InteractionResult var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var3_arg;
        boolean flag2 = flag;
        execStep440(obj, obj2);
        if (((InteractionResult)obj3).consumesAction()
            && ((NoDelayModule)obj).isEnabled()
            && runStep295(obj, flag)
            && ((NoDelayModule)obj).state529 != null
            && ((NoDelayModule)obj).state530 != null) {
            NoDelayModule.Cooldown obj4;
            if (flag2) {
                obj4 = ((NoDelayModule)obj).cooldown3;
            } else {
                obj4 = ((NoDelayModule)obj).cooldown2;
            }

            NoDelayModule.Cooldown.recordImpl(obj4);
        }
        }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    @Override
    protected void onEnable() {
        Object instance = this;
        execStep236(instance);
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    private static BooleanSupplier resolveBooleanSupplier15(BooleanSetting booleanSetting) {
        return makeReturn86(booleanSetting);
    }

    private static BooleanSupplier resolveBooleanSupplier37(BooleanSetting booleanSetting) {
        return makeReturn87(booleanSetting);
    }

    private static BooleanSupplier resolveBooleanSupplier5(BooleanSetting booleanSetting) {
        return makeReturn88(booleanSetting);
    }

    public static void onDisableImpl(Object instance) {
        execStep236(instance);
    }

    public static void tickImpl(Object instance, Object obj) {
        execStep440(instance, obj);
    }

    public static boolean runStep(Object obj, Object obj2, Object obj3) {
        Object jumpValue = ((NoDelayModule)obj).jumpSetting.getValue();
        if (!(Boolean)jumpValue) {
            return false;
        }

        LocalPlayer player = ((Minecraft)obj2).player;
        return obj3 != player ? false : runStep129(obj, obj2);
    }

    public static boolean runStep295(Object obj, boolean flag) {
        boolean obj2 = flag;
        BooleanSetting booleanSetting;
        if (obj2) {
            booleanSetting = ((NoDelayModule)obj).experienceSetting;
        } else {
            booleanSetting = ((NoDelayModule)obj).rightClickSetting;
        }

        Object obj3 = booleanSetting.getValue();
        return (Boolean)obj3;
    }

    public static boolean runStep129(Object obj, Object obj2) {
        execStep440(obj, obj2);
        return ((NoDelayModule)obj).isEnabled()
            && ((NoDelayModule)obj).state529 != null
            && ((NoDelayModule)obj).state530 != null
            && ((Minecraft)obj2).gui.screen() == null
            && ((Minecraft)obj2).gui.overlay() == null
            && !((Minecraft)obj2).isPaused()
            && ((Minecraft)obj2).isWindowActive();
    }

    public static void execStep236(Object obj) {
        ((NoDelayModule)obj).state529 = null;
        ((NoDelayModule)obj).state530 = null;
        NoDelayModule.Cooldown.resetImpl(((NoDelayModule)obj).cooldown1);
        NoDelayModule.Cooldown.resetImpl(((NoDelayModule)obj).cooldown2);
        NoDelayModule.Cooldown.resetImpl(((NoDelayModule)obj).cooldown3);
    }

    public static void execStep440(Object obj, Object obj2) {
        Object obj3 = ((NoDelayModule)obj).state529;
        LocalPlayer player = ((Minecraft)obj2).player;
        if (obj3 == player) {
            Object obj4 = ((NoDelayModule)obj).state530;
            ClientLevel level = ((Minecraft)obj2).level;
            if (obj4 == level) {
                return;
            }
        }

        execStep236(obj);
        LocalPlayer player2 = ((Minecraft)obj2).player;
        ((NoDelayModule)obj).state529 = player2;
        ClientLevel level2 = ((Minecraft)obj2).level;
        ((NoDelayModule)obj).state530 = level2;
    }

    public static BooleanSupplier makeReturn86(BooleanSetting booleanSetting) {
        return () -> (Boolean)booleanSetting.getValue();
    }

    public static BooleanSupplier makeReturn87(BooleanSetting booleanSetting) {
        return () -> (Boolean)booleanSetting.getValue();
    }

    public static BooleanSupplier makeReturn88(BooleanSetting booleanSetting) {
        return () -> (Boolean)booleanSetting.getValue();
    }

    public static final class Cooldown {
        private long stamp388;
        private boolean enabled428;

        public boolean isReady(int i) {
            return isReadyImpl(this, i);
        }

        public void record() {
            recordImpl(this);
        }

        public void reset() {
            resetImpl(this);
        }

        public static boolean isReadyImpl(Object instance, int i) {
            if (!((NoDelayModule.Cooldown)instance).enabled428) {
                return true;
            }

            long obj = System.nanoTime();
            long l = ((NoDelayModule.Cooldown)instance).stamp388;
            long l2 = obj - l;
            long l3 = i * 1000000L;
            return Long.compare(l2, l3) >= 0;
        }

        public static void recordImpl(Object instance) {
            long obj = System.nanoTime();
            ((NoDelayModule.Cooldown)instance).stamp388 = obj;
            ((NoDelayModule.Cooldown)instance).enabled428 = true;
        }

        public static void resetImpl(Object instance) {
            ((NoDelayModule.Cooldown)instance).enabled428 = false;
        }
    }

}
