package ru.veylance.client.util;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.api.BackgroundClientStateSwitch;
import ru.veylance.client.gui.GuiShapeRenderer;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class UiComponent4 {
    private static Object state1;
    private static Object state5;
    private static final Object state6;
    private static final Object state7;
    private static final Object state8;
    private static final Object state9;
    private static boolean enabled1;
    private static float ratio1;
    private static float ratio2;
    private static float ratio3;
    private static float ratio4;
    private static int count1;
    private static final int count7 = 13;
    private static Object state10;

    private UiComponent4() {
    }

    public static String active() {
        return (String)activeImpl();
    }

    public static void process2(String str) {
        execStep662(str);
    }

    public static Predicate wrap(Predicate var0_arg) {
        Object obj = var0_arg;
        Object obj2 = obj;
        if (obj == null) {
            obj2 = resolvePredicate223();
        }

        state5 = obj2;
        return (Predicate)(resolvePredicate59((Predicate)state5));
        }

    public static int computeIndex(int i) {
        int obj = i;
        int i2 = 0;

        for (Object obj2 : (List)BackgroundClientManager.botsImpl(BackgroundClientManager.INSTANCE)) {
            BackgroundClientManager.State obj3 = ((BackgroundClientManager.Bot)obj2).state11;
            BackgroundClientManager.State offline = BackgroundClientManager.State.OFFLINE;
            if (obj3 != offline) {
                i2++;
            }
        }

        if (i2 != 0) {
            int obj4 = i2 + 1;
            int i3 = i * obj4;
            obj = Math.min(1000, i3);
        }

        return obj;
        }

    public static void receive(BackgroundClientManager.Bot var0_arg, Component var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        if (obj2 != null) {
            Minecraft minecraft = Minecraft.getInstance();
            Runnable task = resolveRunnable8(minecraft, (Component)obj2, (BackgroundClientManager.Bot)obj);
            minecraft.execute(task);
        }
        }

    public static boolean check2(String var0_arg) {
        Object obj = var0_arg;
        if (state1 == null) {
            return false;
        } else {
            BackgroundClientManager instance = BackgroundClientManager.INSTANCE;
            Object obj2 = state1;
            Object obj3 = BackgroundClientManager.resolveObject386(instance, obj2);
            if (obj3 == null) {
                execStep662(null);
                return false;
            } else {
                BackgroundClientManager.State obj4 = ((BackgroundClientManager.Bot)obj3).state11;
                BackgroundClientManager.State online = BackgroundClientManager.State.ONLINE;
                if (obj4 != online) {
                    ChatComponent chat = Minecraft.getInstance().gui.hud.getChat();
                    String str = ((BackgroundClientManager.Bot)obj3).label1;
                    MutableComponent component = Component.literal(("§cБот " + str + " не в игре — сообщение не отправлено"));
                    chat.addClientSystemMessage(component);
                    return true;
                } else {
                    BackgroundClientManager.sendImpl(BackgroundClientManager.INSTANCE, obj3, obj);
                    return true;
                }
            }
        }
        }

    public static int computeIndex2() {
        return runStep144();
    }

    public static boolean check1(int i) {
        Object obj = resolveObject390();
        if (((List)obj).size() < 2) {
            return false;
        }

        int obj2 = 0;
        int i2 = 0;

        while (true) {
            int obj3 = ((List)obj).size();
            if (i2 >= obj3) {
                int obj7 = obj2 + i;
                int i3 = ((List)obj).size();
                int i4 = Math.floorMod(obj7, i3);
                Object obj8 = ((List)obj).get(i4);
                execStep662((String)((Object[])obj8)[0]);
                enabled1 = false;
                return true;
            }

            Object obj4 = ((List)obj).get(i2);
            Object obj5 = ((Object[])obj4)[0];
            Object obj6 = state1;
            if (Objects.equals(obj5, obj6)) {
                obj2 = i2;
            }

            i2++;
        }
        }

    public static void render1(GuiGraphicsExtractor var0_arg, int i, int i2, int i3) {
        Object obj = var0_arg;
        Object obj2 = obj;
        int i4 = i2;
        int i5 = i3;
        ((List)state9).clear();
        int i6 = runStep144();
        if (i6 != 0) {
            Object obj3;
            Font font2;
            GuiShapeRenderer guiShapeRenderer;
            boolean flag;
            label199: {
                obj3 = resolveObject390();
                font2 = Minecraft.getInstance().font;
                guiShapeRenderer = GuiShapeRenderer.INSTANCE;
                int i7 = i - 14;
                count1 = i7;
                float f = i6;
                ratio1 = f;
                if (i2 >= 2) {
                    float obj4 = i2;
                    float f2 = ratio1;
                    float f3 = 2.0F + f2;
                    int i8 = obj4 != f3 ? (!Float.isNaN(obj4) && !Float.isNaN(f3) ? Float.compare(obj4, f3) : 1) : 0;
                    if (i8 < 0) {
                        int obj5 = count1;
                        if (i3 >= obj5) {
                            int obj6 = count1 + 12;
                            if (i3 < obj6) {
                                flag = true;
                                break label199;
                            }
                        }
                    }
                }

                flag = false;
            }

            float obj7 = count1;
            float f4 = ratio1;
            boolean flag2 = enabled1;
            int i9;
            if (!flag2 && !flag) {
                i9 = -14999767;
            } else {
                i9 = -14012611;
            }

            guiShapeRenderer.render191((GuiGraphicsExtractor)obj, 2.0F, obj7, f4, 12.0F, 3.0F, i9);
            float f5 = count1 + 4;
            int i10 = calcNum162(obj3);
            guiShapeRenderer.render191((GuiGraphicsExtractor)obj, 6.0F, f5, 4.0F, 4.0F, 2.0F, i10);
            Object obj8 = resolveObject581(obj3);
            int i11 = count1 + 2;
            ((GuiGraphicsExtractor)obj).text(font2, (String)obj8, 13, i11, -854792, false);
            int i12 = font2.width((String)obj8);
            float f6 = 13 + i12 + 3;
            int i13 = 0;

            for (Object obj9 : (List)obj3) {
                Object[] obj10 = (Object[])obj9;
                if (obj10[0] != null) {
                    Object obj11 = obj10[0];
                    Object obj12 = state1;
                    if (!Objects.equals(obj11, obj12)) {
                        Object obj13 = state8;
                        String str = (String)obj10[0];
                        Integer i14 = 0;
                        Object orDefault3 = ((Map)obj13).getOrDefault(str, i14);
                        int i15 = (Integer)orDefault3;
                        i13 += i15;
                    }
                }
            }

            if (i13 > 0) {
                String obj14 = String.valueOf(Math.min(i13, 99));
                float f8 = count1 + 2;
                float f9 = font2.width(obj14) + 4;
                guiShapeRenderer.render191((GuiGraphicsExtractor)obj, f6, f8, f9, 8.0F, 3.0F, -1002412);
                int i16 = (int)f6 + 2;
                int i17 = count1 + 2;
                ((GuiGraphicsExtractor)obj).text(font2, obj14, i16, i17, -14999767, false);
                float f10 = font2.width(obj14) + 6;
                float f7 = f6 + f10;
            }

            float obj15 = ratio1;
            float f11 = 2.0F + obj15 - 7.0F;

            for (int i18 = 0; i18 < 3; i18++) {
                float obj16 = f11 - 2.0F;
                float f12 = i18;
                float f13 = obj16 + f12;
                int i19 = count1;
                boolean flag3 = enabled1;
                int i20;
                if (flag3) {
                    i20 = 7 - i18;
                } else {
                    i20 = 5 + i18;
                }

                float obj17 = i19 + i20;
                int i21 = i18 * 2;
                float f14 = 5 - i21;
                guiShapeRenderer.render191((GuiGraphicsExtractor)obj2, f13, obj17, f14, 1.0F, 0.0F, -6643020);
            }

            if (enabled1) {
                ratio4 = 0.0F;

                for (Object obj18 : (List)obj3) {
                    Object[] obj19 = (Object[])obj18;
                    Object obj20 = obj19[0];
                    int i22;
                    if (obj20 == null) {
                        i22 = 0;
                    } else {
                        Object obj21 = state8;
                        String str2 = (String)obj19[0];
                        Integer i23 = 0;
                        Object orDefault2 = ((Map)obj21).getOrDefault(str2, i23);
                        i22 = (Integer)orDefault2;
                    }

                    float obj22 = ratio4;
                    String str3 = (String)obj19[1];
                    int i24 = font2.width(str3) + 22;
                    int i25;
                    if (i22 > 0) {
                        String obj23 = String.valueOf(Math.min(i22, 99));
                        i25 = font2.width(obj23) + 6;
                    } else {
                        i25 = 0;
                    }

                    float obj24 = i24 + i25;
                    float f15 = Math.max(obj22, obj24);
                    ratio4 = f15;
                }

                float obj25 = ratio4;
                float f16 = ratio1;
                float f17 = Math.max(obj25, f16);
                ratio4 = f17;
                ratio2 = 2.0F;
                int i26 = count1 - 3;
                int i27 = ((List)obj3).size() * 13;
                float f18 = i26 - i27 - 4;
                ratio3 = f18;
                float f19 = ratio2;
                float f20 = ratio3;
                float f21 = ratio4;
                float f22 = ((List)obj3).size() * 13 + 4;
                guiShapeRenderer.render191((GuiGraphicsExtractor)obj2, f19, f20, f21, f22, 4.0F, -267118816);
                int i28 = 0;

                while (true) {
                    int obj26 = ((List)obj3).size();
                    if (i28 >= obj26) {
                        return;
                    }

                    Object[] obj28;
                    String str4;
                    float f25;
                    boolean flag4;
                    boolean flag5;
                    label153: {
                        Object obj27 = ((List)obj3).get(i28);
                        obj28 = (Object[])obj27;
                        str4 = (String)obj28[0];
                        float f23 = ratio3 + 2.0F;
                        float f24 = i28 * 13;
                        f25 = f23 + f24;
                        Object obj29 = state1;
                        flag4 = Objects.equals(str4, obj29);
                        float f26 = i4;
                        float f27 = ratio2;
                        int i29 = f26 != f27 ? (!Float.isNaN(f26) && !Float.isNaN(f27) ? Float.compare(f26, f27) : -1) : 0;
                        if (i29 >= 0) {
                            float obj30 = i4;
                            float f28 = ratio2;
                            float f29 = ratio4;
                            float f30 = f28 + f29;
                            int i30 = obj30 != f30 ? (!Float.isNaN(obj30) && !Float.isNaN(f30) ? Float.compare(obj30, f30) : 1) : 0;
                            if (i30 < 0) {
                                float obj31 = i5;
                                int i31 = obj31 != f25 ? (!Float.isNaN(obj31) && !Float.isNaN(f25) ? Float.compare(obj31, f25) : -1) : 0;
                                if (i31 >= 0) {
                                    float obj32 = i5;
                                    float f31 = f25 + 13.0F;
                                    int i32 = obj32 != f31 ? (!Float.isNaN(obj32) && !Float.isNaN(f31) ? Float.compare(obj32, f31) : 1) : 0;
                                    if (i32 < 0) {
                                        flag5 = true;
                                        break label153;
                                    }
                                }
                            }
                        }

                        flag5 = false;
                    }

                    if (flag4 || flag5) {
                        float obj33 = ratio2 + 2.0F;
                        float f32 = ratio4 - 4.0F;
                        int i33;
                        if (flag4) {
                            i33 = 1350863871;
                        } else {
                            i33 = 822083583;
                        }

                        guiShapeRenderer.render191((GuiGraphicsExtractor)obj2, obj33, f25, f32, 13.0F, 3.0F, i33);
                    }

                    float obj34 = ratio2 + 6.0F;
                    float f33 = f25 + 4.5F;
                    int i34 = (Integer)obj28[2];
                    guiShapeRenderer.render191((GuiGraphicsExtractor)obj2, obj34, f33, 4.0F, 4.0F, 2.0F, i34);
                    String str5 = (String)obj28[1];
                    int i35 = (int)ratio2 + 13;
                    int i36 = (int)f25 + 3;
                    int i37;
                    if (!flag4 && !flag5) {
                        i37 = -4932920;
                    } else {
                        i37 = -1;
                    }

                    ((GuiGraphicsExtractor)obj2).text(font2, str5, i35, i36, i37, false);
                    int i38;
                    if (str4 == null) {
                        i38 = 0;
                    } else {
                        Object obj35 = state8;
                        Integer i39 = 0;
                        Object orDefault = ((Map)obj35).getOrDefault(str4, i39);
                        i38 = (Integer)orDefault;
                    }

                    if (i38 > 0) {
                        String obj36 = String.valueOf(Math.min(i38, 99));
                        float f34 = ratio2;
                        float f35 = ratio4;
                        float f36 = f34 + f35 - 6.0F;
                        float f37 = font2.width(obj36);
                        int i40 = (int)(f36 - f37);
                        int i41 = (int)f25 + 3;
                        ((GuiGraphicsExtractor)obj2).text(font2, obj36, i40, i41, -1002412, false);
                    }

                    Object obj37 = state9;
                    Object[] args = new Object[2];
                    Float f38 = f25;
                    args[0] = f38;
                    args[1] = str4;
                    ((List)obj37).add(args);
                    i28++;
                }
            }
        }
        }

    public static boolean click(double d, double d2) {
        double obj = d;
        double d3 = d2;
        float f = ratio1;
        int i = f != 0.0F ? (!Float.isNaN(f) && !Float.isNaN(0.0F) ? Float.compare(f, 0.0F) : -1) : 0;
        if (i > 0) {
            int obj2 = d != 2.0 ? (!Double.isNaN(d) && !Double.isNaN(2.0) ? Double.compare(d, 2.0) : -1) : 0;
            if (obj2 >= 0) {
                float obj3 = ratio1;
                double d4 = 2.0F + obj3;
                int i2 = d != d4 ? (!Double.isNaN(d) && !Double.isNaN(d4) ? Double.compare(d, d4) : 1) : 0;
                if (i2 < 0) {
                    double obj4 = count1;
                    int i3 = d2 != obj4 ? (!Double.isNaN(d2) && !Double.isNaN(obj4) ? Double.compare(d2, obj4) : -1) : 0;
                    if (i3 >= 0) {
                        double obj5 = count1 + 12;
                        int i4 = d2 != obj5 ? (!Double.isNaN(d2) && !Double.isNaN(obj5) ? Double.compare(d2, obj5) : 1) : 0;
                        if (i4 < 0) {
                            boolean obj6 = enabled1;
                            boolean flag = !obj6;
                            enabled1 = flag;
                            return true;
                        }
                    }
                }
            }
        }

        if (!enabled1) {
            return false;
        }

        for (Object obj7 : (List)state9) {
            Object[] obj8 = (Object[])obj7;
            float f2 = (Float)obj8[0];
            double d5 = ratio2;
            int i5 = obj != d5 ? (!Double.isNaN(obj) && !Double.isNaN(d5) ? Double.compare(obj, d5) : -1) : 0;
            if (i5 >= 0) {
                float obj9 = ratio2;
                float f3 = ratio4;
                double d6 = obj9 + f3;
                int i6 = obj != d6 ? (!Double.isNaN(obj) && !Double.isNaN(d6) ? Double.compare(obj, d6) : 1) : 0;
                if (i6 < 0) {
                    double obj10 = f2;
                    int i7 = d3 != obj10 ? (!Double.isNaN(d3) && !Double.isNaN(obj10) ? Double.compare(d3, obj10) : -1) : 0;
                    if (i7 >= 0) {
                        double obj11 = f2 + 13.0F;
                        int i8 = d3 != obj11 ? (!Double.isNaN(d3) && !Double.isNaN(obj11) ? Double.compare(d3, obj11) : 1) : 0;
                        if (i8 < 0) {
                            execStep662((String)obj8[1]);
                            enabled1 = false;
                            return true;
                        }
                    }
                }
            }
        }

        enabled1 = false;
        return false;
        }

    public static void process1() {
        enabled1 = false;
        }

    private static void lmb_receive_0(Minecraft var0_arg, Component var1_arg, BackgroundClientManager.Bot var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        if (((Minecraft)obj).gui != null && ((Minecraft)obj).gui.hud != null && ((Minecraft)obj).getConnection() != null) {
            ChatComponent chat = ((Minecraft)obj).gui.hud.getChat();
            if (state10 != chat) {
                state10 = chat;
                Object obj4 = state5;
                chat.setVisibleMessageFilter((Predicate<GuiMessage>)obj4);
            }

            MutableComponent obj5 = ((Component)obj2).copy();
            Object obj6 = state6;
            String str = ((BackgroundClientManager.Bot)obj3).label1;
            ((Map)obj6).put(obj5, str);
            ((ArrayDeque)state7).addLast(obj5);

            while (((ArrayDeque)state7).size() > 4000) {
                Object obj7 = state6;
                Object obj8 = ((ArrayDeque)state7).removeFirst();
                ((Map)obj7).remove(obj8);
            }

            String obj9 = ((BackgroundClientManager.Bot)obj3).label1;
            Object obj10 = state1;
            if (!obj9.equals(obj10)) {
                Object obj11 = state8;
                String str2 = ((BackgroundClientManager.Bot)obj3).label1;
                Integer i = 1;
                BiFunction biFunction = resolveBiFunction2();
                ((Map)obj11).merge(str2, i, biFunction);
            }

            ((Minecraft)obj).gui.hud.getChat().addClientSystemMessage(obj5);
        }
        }

    private static boolean lmb_wrap_1(Predicate var0_arg, GuiMessage var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        if (!((Predicate)obj).test(obj2)) {
            return false;
        }

        Object obj3 = state6;
        Component component = ((GuiMessage)obj2).content();
        Object obj4 = ((Map)obj3).get(component);
        Object obj5 = state1;
        return Objects.equals(obj4, obj5);
        }

    private static boolean lmb_wrap_0(GuiMessage var0_arg) {
        Object obj = var0_arg;
        return true;
        }

    private static boolean lmb_static_0(GuiMessage var0_arg) {
        Object obj = var0_arg;
        return true;
        }

    private static Predicate<GuiMessage> resolvePredicate223() {
        return ((Predicate)((_p0) -> UiComponent4.readValue480((GuiMessage)_p0)));
    }

    private static Predicate<GuiMessage> resolvePredicate59(Predicate pred) {
        return makeReturn227(pred);
    }

    private static Runnable resolveRunnable8(Minecraft mc, Component component, BackgroundClientManager.Bot bot) {
        return makeReturn228(mc, component, bot);
    }

    private static BiFunction<Integer, Integer, Integer> resolveBiFunction2() {
        return ((BiFunction)((_p0, _p1) -> new Integer(Integer.sum(((Integer)_p0).intValue(), ((Integer)_p1).intValue()))));
    }

    private static Predicate<GuiMessage> resolvePredicate33() {
        return ((Predicate)((_p0) -> UiComponent4.readValue482((GuiMessage)_p0)));
    }

    public static Object activeImpl() {
        return state1;
    }

    public static int runStep144() {
        Object obj = resolveObject390();
        if (((List)obj).size() < 2) {
            if (state1 != null) {
                BackgroundClientManager instance = BackgroundClientManager.INSTANCE;
                Object obj2 = state1;
                if (BackgroundClientManager.resolveObject386(instance, obj2) == null) {
                    execStep662(null);
                }
            }

            enabled1 = false;
            return 0;
        } else {
            Font font = Minecraft.getInstance().font;
            Object obj3 = resolveObject581(obj);
            int i = 0;

            for (Object obj4 : (List)obj) {
                Object[] obj5 = (Object[])obj4;
                if (obj5[0] != null) {
                    Object obj6 = obj5[0];
                    Object obj7 = state1;
                    if (!Objects.equals(obj6, obj7)) {
                        Object obj8 = state8;
                        String str = (String)obj5[0];
                        Integer i2 = 0;
                        Object orDefault = ((Map)obj8).getOrDefault(str, i2);
                        int i3 = (Integer)orDefault;
                        i += i3;
                    }
                }
            }

            int obj9 = font.width((String)obj3) + 22;
            int i4;
            if (i > 0) {
                String obj10 = String.valueOf(Math.min(i, 99));
                i4 = font.width(obj10) + 6;
            } else {
                i4 = 0;
            }

            return obj9 + i4;
        }
    }

    public static void execStep662(Object obj) {
        state1 = obj;
        if (obj != null) {
            ((Map)state8).remove(obj);
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gui != null && minecraft.gui.hud != null) {
            ChatComponent chat = minecraft.gui.hud.getChat();
            Object obj2 = state5;
            chat.setVisibleMessageFilter((Predicate<GuiMessage>)obj2);
        }
    }

    public static Object resolveObject390() {
        String name = Minecraft.getInstance().getUser().getName();
        ArrayList list = new ArrayList();
        Object[] args = new Object[]{null, name, null};
        Integer i = -8090625;
        args[2] = i;
        list.add(args);

        for (Object obj : (List)BackgroundClientManager.botsImpl(BackgroundClientManager.INSTANCE)) {
            BackgroundClientManager.Bot obj2 = (BackgroundClientManager.Bot)obj;
            BackgroundClientManager.State state = obj2.state11;
            BackgroundClientManager.State controlled = BackgroundClientManager.State.CONTROLLED;
            if (state != controlled && !obj2.label1.equalsIgnoreCase(name)) {
                BackgroundClientManager.State obj3 = obj2.state11;
                BackgroundClientManager.State offline = BackgroundClientManager.State.OFFLINE;
                if (obj3 == offline) {
                    String obj4 = obj2.label1;
                    Object obj5 = state1;
                    if (!obj4.equals(obj5)) {
                        continue;
                    }
                }

                Object[] obj6 = new Object[3];
                String str = obj2.label1;
                obj6[0] = str;
                String str2 = obj2.label1;
                obj6[1] = str2;
                Integer i2 = calcNum83(obj2.state11);
                obj6[2] = i2;
                list.add(obj6);
            }
        }

        return list;
    }

    public static Object resolveObject581(Object obj) {
        for (Object obj2 : (List)obj) {
            Object[] obj3 = (Object[])obj2;
            Object obj4 = obj3[0];
            Object obj5 = state1;
            boolean flag = Objects.equals(obj4, obj5);
            if (flag) {
                return (String)obj3[1];
            }
        }

        Object first = ((List)obj).getFirst();
        return (String)((Object[])first)[1];
    }

    public static int calcNum162(Object obj) {
        for (Object obj2 : (List)obj) {
            Object[] obj3 = (Object[])obj2;
            Object obj4 = obj3[0];
            Object obj5 = state1;
            boolean flag = Objects.equals(obj4, obj5);
            if (flag) {
                return (Integer)obj3[2];
            }
        }

        return -8090625;
    }

    public static int calcNum83(Object obj) {
        int[] caseByClientState = BackgroundClientStateSwitch.CASE_BY_CLIENT_STATE;
        int i = ((BackgroundClientManager.State)obj).ordinal();
        int i2 = caseByClientState[i];

        return switch (i2) {
            case 1 -> -11746422;
            case 2 -> -1002412;
            case 3 -> -1748141;
            case 4 -> -10063998;
            case 5 -> -8090625;
            default -> {
                throw Exceptions.rethrow(new MatchException((String)null, (Throwable)null));
            }
        };


    }

    public static Predicate<GuiMessage> makeReturn227(Predicate pred) {
        return (_p0) -> UiComponent4.readValue481(pred, (GuiMessage)_p0);
    }

    public static Runnable makeReturn228(Minecraft mc, Component component, BackgroundClientManager.Bot bot) {
        return () -> { UiComponent4.writeValue376(mc, component, bot); };
    }

    public static boolean readValue480(GuiMessage guiMessage) {
        return lmb_wrap_0(guiMessage);
    }

    public static boolean readValue481(Predicate pred, GuiMessage guiMessage) {
        return lmb_wrap_1(pred, guiMessage);
    }

    public static void writeValue376(Minecraft mc, Component component, BackgroundClientManager.Bot bot) {
        lmb_receive_0(mc, component, bot);
    }

    public static boolean readValue482(GuiMessage guiMessage) {
        return lmb_static_0(guiMessage);
    }

    static {
        Predicate obj = resolvePredicate33();
        state5 = obj;
        IdentityHashMap identityHashMap = new IdentityHashMap();
        state6 = identityHashMap;
        ArrayDeque arrayDeque = new ArrayDeque();
        state7 = arrayDeque;
        HashMap hashMap = new HashMap();
        state8 = hashMap;
        ArrayList arrayList = new ArrayList();
        state9 = arrayList;
    }
}
