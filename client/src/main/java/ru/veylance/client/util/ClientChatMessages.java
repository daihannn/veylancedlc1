package ru.veylance.client.util;
import ru.veylance.client.command.BlockEspCommands;
import ru.veylance.client.command.WaypointCommands;

import java.util.function.UnaryOperator;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ClickEvent.SuggestCommand;
import net.minecraft.network.chat.HoverEvent.ShowText;

public final class ClientChatMessages {
    private ClientChatMessages() {
    }

    public static int primaryRgb() {
        return primaryRgbImpl();
    }

    public static int lightenRgb(int rgb) {
        return lightenRgbImpl(rgb);
    }

    public static MutableComponent message(String str, boolean flag) {
        return (MutableComponent)messageImpl(str, flag);
    }

    public static void send(Component component) {
        sendImpl(component);
    }

    public static void sendDetail(String title_arg, String detail_arg) {
        Object title = title_arg;
        Object detail = detail_arg;
        int primaryRgbResult = primaryRgbImpl();
        Object messageResult = messageImpl(title, false);
        MutableComponent component = Component.literal(("  •  " + detail));
        Style empty = Style.EMPTY;
        int lightenRgbResult = lightenRgbImpl(primaryRgbResult);
        Style style = empty.withColor(lightenRgbResult);
        MutableComponent component2 = component.setStyle(style);
        sendImpl(((MutableComponent)messageResult).append(component2));
        }

    public static void usage(String var0_arg, String var1_arg, String var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        int primaryRgbResult = primaryRgbImpl();
        Style style = Style.EMPTY.withColor(primaryRgbResult);
        String str = (obj + " ");
        SuggestCommand suggestCommand = new SuggestCommand(str);
        Style style2 = style.withClickEvent(suggestCommand);
        MutableComponent component = Component.literal(("Подставить " + obj));
        UnaryOperator unaryOperator = resolveUnaryOperator(primaryRgbResult);
        MutableComponent component2 = component.withStyle(unaryOperator);
        ShowText showText = new ShowText(component2);
        Style style3 = style2.withHoverEvent(showText);
        MutableComponent component3 = Component.literal("  ");
        Style style4 = Style.EMPTY.withColor(primaryRgbResult);
        MutableComponent component4 = component3.setStyle(style4);
        MutableComponent component5 = Component.literal((String)obj);
        Boolean flag = true;
        Style style5 = style3.withBold(flag);
        MutableComponent component6 = component5.setStyle(style5);
        MutableComponent component7 = component4.append(component6);
        MutableComponent component8 = Component.literal((" " + obj2)).setStyle(style3);
        MutableComponent component9 = component7.append(component8);
        MutableComponent component10 = Component.literal(("  —  " + obj3));
        Style empty = Style.EMPTY;
        int lightenRgbResult = lightenRgbImpl(primaryRgbResult);
        Style style6 = empty.withColor(lightenRgbResult);
        MutableComponent component11 = component10.setStyle(style6);
        sendImpl(component9.append(component11));
        }

    private static Style lmb_usage_0(int i, Style var1_arg) {
        Object obj = var1_arg;
        return (Style)(((Style)obj).withColor(i));
        }

    private static UnaryOperator<Style> resolveUnaryOperator(int i) {
        return makeReturn671(i);
    }

    public static Object messageImpl(Object obj, boolean flag) {
        boolean obj2 = flag;
        int primaryRgbResult = primaryRgbImpl();
        Style style = Style.EMPTY.withColor(primaryRgbResult);
        MutableComponent component = Component.empty().setStyle(style);
        MutableComponent component2 = Component.literal("Veylance");
        Boolean flag2 = true;
        Style style2 = style.withBold(flag2);
        MutableComponent component3 = component2.setStyle(style2);
        MutableComponent component4 = component.append(component3);
        MutableComponent component5 = Component.literal(" › ");
        int lightenRgbResult = lightenRgbImpl(primaryRgbResult);
        Style style3 = style.withColor(lightenRgbResult);
        MutableComponent component6 = component5.setStyle(style3);
        MutableComponent component7 = component4.append(component6);
        String str;
        if (obj2) {
            str = "! ";
        } else {
            str = "";
        }

        MutableComponent obj3 = Component.literal(str);
        Boolean flag3 = flag;
        Style style4 = style.withBold(flag3);
        MutableComponent component8 = obj3.setStyle(style4);
        MutableComponent component9 = component7.append(component8);
        MutableComponent component10 = Component.literal((String)obj).setStyle(style);
        return component9.append(component10);
    }

    public static void sendImpl(Object component) {
        Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage((Component)component);
    }

    public static int primaryRgbImpl() {
        return ThemeManager.INSTANCE.primaryColor() & 16777215;
    }

    public static int lightenRgbImpl(int rgb) {
        int obj = rgb >> 16 & 0xFF;
        int i = rgb >> 8 & 0xFF;
        int i2 = rgb & 0xFF;
        int i3 = Math.round(obj * 0.65F + 50.399998F) << 16;
        int i4 = Math.round(i * 0.65F + 50.399998F) << 8;
        int i5 = i3 | i4;
        int i6 = Math.round(i2 * 0.65F + 50.399998F);
        return i5 | i6;
    }

    public static int calcNum70() {
        sendDetail("Команды", "Нажми на команду • Tab — подсказки");
        usage(".bind", "<модуль> <клавиша> · remove · list · clear", "бинды модулей");
        usage(".friend", "add/remove/toggle <ник> · list · clear", "список друзей");
        usage(".config", "save/load/delete <имя> · list · dir", "также .cfg · имя с пробелами — в кавычках");
        usage(".neuro", "info · record · stop · save · load · list · delete · dir", "Neuro: ротация Aura по твоему бою");
        WaypointCommands.help();
        BlockEspCommands.help();
        usage("#goto", "<x> <y> <z> · <x> <z> · <ник>", "навигатор: путь к точке");
        usage("#follow", "<ник>", "навигатор: следовать за игроком");
        usage("#stop", "", "остановить навигатор");
        return 1;
    }

    public static UnaryOperator<Style> makeReturn671(int i) {
        return (_p0) -> ClientChatMessages.readValue185(i, (Style)_p0);
    }

    public static Style readValue185(int i, Style style) {
        return lmb_usage_0(i, style);
    }

}
