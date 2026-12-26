package ru.veylance.client.module.visuals;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;

import java.util.List;
import java.util.Properties;
import java.util.function.BooleanSupplier;

public final class SwingAnimationModule extends ClientModule {
    private static volatile SwingAnimationModule swingAnimationModule1;
    private static final List entries144;
    private final ChoiceSetting handsSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("hands", "Hands", List.of("Classic", "HMI"), "Classic"));
    private final ChoiceSetting hmimodeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("hmiMode", "HMI mode", List.of("Classic", "Sharp", "Pouch"), "Classic"));
    private final ChoiceSetting classicStyleSetting;

    public SwingAnimationModule() {
        super("swinganimation", "SwingAnimation", ModuleCategory.VISUALS, "hud-sword", 0.0F, true);
        this.classicStyleSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("classicStyle", "Attack", entries144, "Smooth"));
        swingAnimationModule1 = this;
        this.classicStyleSetting.setVisibility(makeBooleanSupplier43(this));
        this.hmimodeSetting.setVisibility(makeBooleanSupplier44(this));
    }

    private boolean isValid36() {
        return this.handsSetting.getValue().equals("HMI");
    }

    public static boolean isValid39() {
        SwingAnimationModule obj = swingAnimationModule1;
        return obj != null && obj.isEnabled() && obj.isValid36();
    }

    public static String hmiMode() {
        SwingAnimationModule obj = swingAnimationModule1;
        return obj == null ? "Classic" : obj.hmimodeSetting.getValue();
    }

    public static float compute231() {
        return 1.0F;
    }

    public static float compute232() {
        return 1.0F;
    }

    public static boolean isValid37() {
        return true;
    }

    public static String resolveLabel56() {
        SwingAnimationModule obj = swingAnimationModule1;
        return obj == null ? "Smooth" : obj.classicStyleSetting.getValue();
    }

    public static boolean isValid38() {
        SwingAnimationModule obj = swingAnimationModule1;
        return obj != null && obj.isEnabled() && !obj.isValid36();
    }

    public static boolean isValid35() {
        SwingAnimationModule obj = swingAnimationModule1;
        return obj != null && obj.isEnabled();
    }

    public static Properties resolveProperties3(Properties properties) {
        Properties obj = new Properties();
        obj.putAll(properties);
        String str = properties.getProperty("swinganimation.mode", "");

        String str2 = switch (str) {
            case "Smooth", "Swipe", "Spin", "Down", "Compact" -> str;
            case "Up" -> "Smooth";
            case "Cross" -> "SwipeD";
            case "HMI" -> {
                String property = properties.getProperty("swinganimation.hmiAttack", "Combo");
                switch (property) {
                    case "Heavy":
                    case "Critical":
                        yield "Heavy";
                    case "Spin":
                        yield "Spin";
                    default:
                        yield "Combo";
                }
            }
            default -> null;
        };
        if (str2 != null && !properties.containsKey("swinganimation.classicStyle")) {
            obj.setProperty("swinganimation.classicStyle", str2);
        }

        if (str.equals("HMI") && !properties.containsKey("swinganimation.hands")) {
            obj.setProperty("swinganimation.hands", "HMI");
        }

        obj.remove("swinganimation.mode");
        obj.remove("swinganimation.hmiAttack");
        return obj;
    }

    private boolean lmb_new_0() {
        return !this.isValid36();
    }

    public static BooleanSupplier makeBooleanSupplier43(SwingAnimationModule swingAnimationModule) {
        return () -> SwingAnimationModule.readValue886(swingAnimationModule);
    }

    public static BooleanSupplier makeBooleanSupplier44(SwingAnimationModule swingAnimationModule) {
        return () -> SwingAnimationModule.readValue887(swingAnimationModule);
    }

    public static boolean readValue886(SwingAnimationModule swingAnimationModule) {
        return swingAnimationModule.lmb_new_0();
    }

    public static boolean readValue887(SwingAnimationModule swingAnimationModule) {
        return swingAnimationModule.isValid36();
    }

    static {
        String[] obj = new String[]{"Smooth", "Slash", "Stab", "Heavy", "Combo", "Swipe", "SwipeBack", "SwipeD", "Down", "Spin", "Compact", "Vanilla"};
        List list = List.of(obj);
        entries144 = list;
    }

}
