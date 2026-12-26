package ru.veylance.client.module.misc;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.script.LuaScriptRuntime;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.script.ScriptRepository;
import ru.veylance.client.module.SliderSetting;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ScriptModule extends ClientModule {
    private static final Object state137;
    private final String label262;
    private final String label264;
    private final List entries52;

    public ScriptModule(String str, String str2, List list) {
        super(id(str), str2, ModuleCategory.MISC, "hud-user", 0.0F, false);
        this.label262 = str;
        this.label264 = str2;
        List list2 = List.copyOf(list);
        this.entries52 = list2;

        for (Object obj : list) {
            String obj2 = (String)obj;
            execStep84(this, obj2);
        }
    }

    private void process87(String str) {
        execStep84(this, str);
    }

    public boolean matches(String str, List list) {
        return matchesImpl(this, str, list);
    }

    public static String id(String var0_arg) {
        Object obj = var0_arg;
        Locale root = Locale.ROOT;
        String str = ((String)obj).toLowerCase(root).replaceAll("[^a-z0-9]+", "_");
        return (String)(("script_" + str));
        }

    public String file() {
        return (String)fileImpl(this);
    }

    @Override
    protected void onEnable() {
        Object instance = this;
        ScriptRepository instance2 = ScriptRepository.INSTANCE;
        String str = ((ScriptModule)instance).label262;
        ScriptRepository.setEnabledImpl(instance2, str, true);
        LuaScriptRuntime instance3 = LuaScriptRuntime.INSTANCE;
        String str2 = ((ScriptModule)instance).label262;
        LuaScriptRuntime.startImpl(instance3, str2);
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    @Override
    protected void onSuspend() {
        Object instance = this;
        }

    @Override
    protected void onResume() {
        Object instance = this;
        }

    public static Object fileImpl(Object instance) {
        return ((ScriptModule)instance).label262;
    }

    public static boolean matchesImpl(Object instance, Object obj, Object obj2) {
        return ((ScriptModule)instance).label264.equals(obj) && ((ScriptModule)instance).entries52.equals(obj2);
    }

    public static void onDisableImpl(Object instance) {
        ScriptRepository instance2 = ScriptRepository.INSTANCE;
        String str = ((ScriptModule)instance).label262;
        ScriptRepository.setEnabledImpl(instance2, str, false);
        LuaScriptRuntime instance3 = LuaScriptRuntime.INSTANCE;
        String str2 = ((ScriptModule)instance).label262;
        LuaScriptRuntime.stopImpl(instance3, str2, true);
    }

    public static void execStep84(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = state137;
        String str = ((String)obj2).strip();
        Matcher matcher2 = ((Pattern)obj4).matcher(str);
        if (matcher2.matches()) {
            String obj5 = matcher2.group(2);
            String str2 = matcher2.group(3);
            boolean blank = matcher2.group(4).isBlank();
            String[] strings;
            if (blank) {
                strings = new String[0];
            } else {
                strings = matcher2.group(4).strip().split("[ \t]+");
            }

            try {
                String obj6 = matcher2.group(1);
                byte b = -1;
                int i = obj6.hashCode();
                switch (i) {
                    case -899647263:
                        if (obj6.equals("slider")) {
                            b = 1;
                        }
                        break;
                    case -868304044:
                        if (obj6.equals("toggle")) {
                            b = 0;
                        }
                }

                switch (b) {
                    case 0:
                        boolean obj7;
                        if (Array.getLength(strings) > 0 && Boolean.parseBoolean(strings[0])) {
                            obj7 = true;
                        } else {
                            obj7 = false;
                        }

                        BooleanSetting booleanSetting = new BooleanSetting(obj5, str2, obj7);
                        ((ScriptModule)obj3).addSetting(booleanSetting);
                        break;
                    case 1:
                        int length = Array.getLength(strings);
                        int i2;
                        if (length > 0) {
                            i2 = Integer.parseInt(strings[0]);
                        } else {
                            i2 = 0;
                        }

                        int length2 = Array.getLength(strings);
                        int i3;
                        if (length2 > 1) {
                            i3 = Integer.parseInt(strings[1]);
                        } else {
                            i3 = 10;
                        }

                        int length3 = Array.getLength(strings);
                        int i4;
                        if (length3 > 2) {
                            i4 = Integer.parseInt(strings[2]);
                        } else {
                            i4 = i2;
                        }

                        int length4 = Array.getLength(strings);
                        String str3;
                        if (length4 > 3) {
                            int length5 = Array.getLength(strings);
                            Object[] args = Arrays.copyOfRange(strings, 3, length5);
                            CharSequence[] charSequenceArr = (CharSequence[])args;
                            str3 = String.join(" ", charSequenceArr);
                        } else {
                            str3 = "";
                        }

                        int obj8 = Math.max(i2 + 1, i3);
                        int i5 = Math.min(i3, i4);
                        int i6 = Math.max(i2, i5);
                        SliderSetting sliderSetting = new SliderSetting(obj5, str2, i2, obj8, 1, i6, str3);
                        ((ScriptModule)obj3).addSetting(sliderSetting);
                        break;
                    default:
                        if (Array.getLength(strings) == 0) {
                            return;
                        }

                        ArrayList obj10;
                        Object obj12;
                        label66: {
                            List obj9 = Arrays.asList(strings[0].split("[|]"));
                            obj10 = new ArrayList(obj9);
                            if (Array.getLength(strings) > 1) {
                                Object obj11 = strings[1];
                                if (obj10.contains(obj11)) {
                                    obj12 = strings[1];
                                    break label66;
                                }
                            }

                            Object first = obj10.getFirst();
                            obj12 = (String)first;
                        }

                        ChoiceSetting choiceSetting = new ChoiceSetting(obj5, str2, obj10, (String)obj12);
                        ((ScriptModule)obj3).addSetting(choiceSetting);
                }
            } catch (RuntimeException runtimeException) {
            }
        }

    }

    static {
        Pattern obj = Pattern.compile("(toggle|slider|mode)[ \t]+([A-Za-z0-9_]+)[ \t]+\"([^\"]+)\"[ \t]*(.*)");
        state137 = obj;
    }
}
