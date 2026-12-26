package ru.veylance.client.module.misc;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;

import java.lang.reflect.Array;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents.ModifyChat;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents.ModifyCommand;
import net.fabricmc.fabric.api.event.Event;

public final class LayoutFixerModule extends ClientModule {
    private static final String[] labelArray47;
    private static final Object state322;
    private static final Object state323;
    private static boolean enabled244;

    public LayoutFixerModule() {
        super("layoutfixer", "LayoutFixer", ModuleCategory.MISC, "hud-chat", 0.0F, false);
    }

    public static void register() {
        if (!enabled244) {
            enabled244 = true;
            Event modifyChat = ClientSendMessageEvents.MODIFY_CHAT;
            ModifyChat modifyChat2 = resolveModifyChat();
            modifyChat.register(modifyChat2);
            Event modifyCommand = ClientSendMessageEvents.MODIFY_COMMAND;
            ModifyCommand modifyCommand2 = resolveModifyCommand();
            modifyCommand.register(modifyCommand2);
        }
        }

    private static LayoutFixerModule.Node lmb_tree_0(String var0_arg) {
        Object obj = var0_arg;
        return (LayoutFixerModule.Node)(new LayoutFixerModule.Node());
        }

    private static String lmb_register_1(String var0_arg) {
        Object obj = var0_arg;
        return (String)(resolveObject718(obj, true));
        }

    private static String lmb_register_0(String var0_arg) {
        Object obj = var0_arg;
        return (String)(resolveObject718(obj, false));
        }

    private static ModifyChat resolveModifyChat() {
        return ((ModifyChat)((_p0) -> LayoutFixerModule.readValue908(_p0)));
    }

    private static ModifyCommand resolveModifyCommand() {
        return ((ModifyCommand)((_p0) -> LayoutFixerModule.readValue909(_p0)));
    }

    private static Function<String, LayoutFixerModule.Node> resolveFunction61() {
        return ((Function)((_p0) -> LayoutFixerModule.readValue910((String)_p0)));
    }

    public static Object resolveObject3() {
        HashMap obj = new HashMap();
        int i = 0;

        while (true) {
            int obj2 = "йцукенгшщзхъфывапролджэячсмитьбю".length();
            if (i >= obj2) {
                return obj;
            }

            Character obj3 = "йцукенгшщзхъфывапролджэячсмитьбю".charAt(i);
            Character ch = "qwertyuiop[]asdfghjkl;'zxcvbnm,.".charAt(i);
            obj.put(obj3, ch);
            i++;
        }
    }

    public static Object resolveObject718(Object obj, boolean flag) {
        boolean obj2 = flag;
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        LayoutFixerModule layoutFixerModule;
        if (instance == null) {
            layoutFixerModule = null;
        } else {
            ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
            Class<LayoutFixerModule> clazz = LayoutFixerModule.class;
            layoutFixerModule = (LayoutFixerModule)instance2.getByClass(clazz);
        }

        if (layoutFixerModule != null && layoutFixerModule.isEnabled()) {
            Object obj3;
            if (obj2) {
                obj3 = ("/" + obj);
            } else {
                obj3 = obj;
            }

            if (!((String)obj3).startsWith("/")) {
                return obj;
            }

            Object obj4 = LayoutFixerModule.Node.resolveObject727(obj3);
            if (obj4 == null) {
                return obj;
            }

            if (obj2) {
                obj4 = ((String)obj4).substring(1);
            }

            return obj4;
        } else {
            return obj;
        }
    }

    public static String[] readValue317() {
        return labelArray47;
    }

    public static Function readValue327() {
        return resolveFunction61();
    }

    public static Object readValue503() {
        return state323;
    }

    public static Object resolveObject54(Object obj) {
        Object obj2 = obj;
        int i = ((String)obj).length();
        StringBuilder stringBuilder = new StringBuilder(i);
        int i2 = 0;

        while (true) {
            int obj3 = ((String)obj2).length();
            if (i2 >= obj3) {
                return stringBuilder.toString();
            }

            char obj4 = Character.toLowerCase(((String)obj2).charAt(i2));
            Object obj5 = state322;
            Character ch = obj4;
            Character ch2 = obj4;
            Object orDefault = ((Map)obj5).getOrDefault(ch, ch2);
            stringBuilder.append(orDefault);
            i2++;
        }
    }

    public static String readValue908(String str) {
        return lmb_register_0(str);
    }

    public static String readValue909(String str) {
        return lmb_register_1(str);
    }

    public static LayoutFixerModule.Node readValue910(String str) {
        return lmb_tree_0(str);
    }

    static {
        String[] obj = new String[]{
            "ah",
            "ah search",
            "ah sell",
            "ah resell",
            "clan",
            "clan help",
            "clan top",
            "clan leave",
            "clan coords",
            "clan create",
            "clan withdraw",
            "clan menu",
            "clan invest",
            "clan storage",
            "cs",
            "spawn",
            "hub",
            "rtp",
            "tpa",
            "back",
            "top",
            "m",
            "msg",
            "tell",
            "w",
            "r",
            "pay",
            "shop",
            "buyer",
            "salary",
            "free",
            "dmarket",
            "kit",
            "vk",
            "tg",
            "design",
            "event",
            "event delay",
            "afk",
            "piona",
            "aqua",
            "fonix",
            "focus1",
            "honey",
            "melix",
            "hardy",
            "warp",
            "god",
            "fly",
            "speed",
            "flyspeed"
        };
        labelArray47 = obj;
        Object obj2 = resolveObject3();
        state322 = obj2;
        Object obj3 = LayoutFixerModule.Node.resolveObject725();
        state323 = obj3;
    }

    public static final class Node {
        private final Map table78;
        private Object state321;

        public Node() {
            this.table78 = new HashMap();
        }

        public static Object resolveObject725() {
            LayoutFixerModule.Node node = new LayoutFixerModule.Node();
            String[] strings = LayoutFixerModule.readValue317();
            int length = Array.getLength(strings);

            for (int i = 0; i < length; i++) {
                Object obj = strings[i];
                LayoutFixerModule.Node node2 = node;
                String[] strings2 = ((String)obj).split(" ");
                int length2 = Array.getLength(strings2);

                for (int i2 = 0; i2 < length2; i2++) {
                    Object obj2 = strings2[i2];
                    Map map = node2.table78;
                    Function func = LayoutFixerModule.readValue327();
                    Object obj3 = map.computeIfAbsent(obj2, func);
                    node2 = (LayoutFixerModule.Node)obj3;
                }

                node2.state321 = obj;
            }

            return node;

        }

        public static Object resolveObject727(Object obj) {
            if (((String)obj).length() < 2) {
                return null;
            }

            String obj2 = ((String)obj).substring(1);
            String[] strings = obj2.trim().split(" +");
            if (Array.getLength(strings) == 0) {
                return null;
            }

            Object obj3 = LayoutFixerModule.resolveObject54(strings[0]);
            if (((String)obj3).matches("an\\d+")) {
                Object obj4 = resolveObject510(obj2, 1);
                return ("/" + obj3 + obj4);
            }

            Object obj5 = LayoutFixerModule.readValue503();
            Object obj6 = null;
            int i = 0;
            int i2 = 0;

            while (true) {
                int length = Array.getLength(strings);
                if (i2 >= length) {
                    break;
                }

                Map obj7 = ((LayoutFixerModule.Node)obj5).table78;
                Object obj8 = LayoutFixerModule.resolveObject54(strings[i2]);
                Object obj9 = obj7.get(obj8);
                obj5 = (LayoutFixerModule.Node)obj9;
                if (obj5 == null) {
                    break;
                }

                if (((LayoutFixerModule.Node)obj5).state321 != null) {
                    obj6 = obj5;
                    i = i2 + 1;
                }

                i2++;
            }

            String obj10;
            if (obj6 == null) {
                obj10 = null;
            } else {
                Object obj11 = ((LayoutFixerModule.Node)obj6).state321;
                Object obj12 = resolveObject510(obj2, i);
                obj10 = ("/" + obj11 + obj12);
            }

            return obj10;

        }

        public static Object resolveObject510(Object obj, int i) {
            Object obj2 = obj;
            int i2 = i;
            int i3 = 0;

            label39:
            for (int i4 = 0; i4 < i2; i4++) {
                while (true) {
                    int obj3 = ((String)obj2).length();
                    if (i3 >= obj3 || ((String)obj2).charAt(i3) != ' ') {
                        while (true) {
                            obj3 = ((String)obj2).length();
                            if (i3 >= obj3 || ((String)obj2).charAt(i3) == ' ') {
                                continue label39;
                            }

                            i3++;
                        }
                    }

                    i3++;
                }
            }

            int obj4 = ((String)obj2).length();
            String str;
            if (i3 < obj4) {
                str = ((String)obj2).substring(i3);
            } else {
                str = "";
            }

            return str;
        }
    }

}
