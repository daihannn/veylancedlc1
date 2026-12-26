package ru.veylance.client.util;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.network.chat.MessageSignature;

public final class ChatMessageRemoval {
    private static Object allMessagesField;
    private static Object refreshTrimmedMethod;

    private ChatMessageRemoval() {
    }

    public static void removeBySignature(ChatComponent chat_arg, MessageSignature signature_arg) {
        Object chat = chat_arg;
        Object signature = signature_arg;
        Object obj = chat;
        Object obj2 = signature;
        if (chat != null && signature != null) {
            try {
                Object obj3 = resolveObject520();
                if (obj3 == null) {
                    return;
                }

                Object reflectiveOperationException = ((Field)obj3).get(obj);
                boolean flag = reflectiveOperationException instanceof List;
                if (!flag) {
                    return;
                }

                List obj4 = (List)reflectiveOperationException;
                boolean flag2 = false;
                Iterator it = obj4.iterator();

                while (it.hasNext()) {
                    Object obj5 = it.next();
                    MessageSignature messageSignature = ((GuiMessage)obj5).signature();
                    if (((MessageSignature)obj2).equals(messageSignature)) {
                        it.remove();
                        flag2 = true;
                        break;
                    }
                }

                if (flag2) {
                    Object obj6 = resolveObject582();
                    if (obj6 != null) {
                        Object[] obj7 = new Object[0];
                        ((Method)obj6).invoke(obj, obj7);
                    }
                }
            } catch (Throwable failure) {
                if (!(failure instanceof ReflectiveOperationException reflectiveOperationException)) {
                    throw Exceptions.rethrow(failure);
                }
            }
        }

        }

    public static Object resolveObject520() {
        Object allMessagesField2 = allMessagesField;
        if (allMessagesField2 != null) {
            return allMessagesField2;
        }

        Field[] declaredFields = ChatComponent.class.getDeclaredFields();
        int length = Array.getLength(declaredFields);

        for (int i = 0; i < length; i++) {
            Object allMessagesField3 = declaredFields[i];
            Class type = ((Field)allMessagesField3).getType();
            Class<List> clazz = List.class;
            if (type == clazz && ((Field)allMessagesField3).getName().contains("allMessages")) {
                ((Field)allMessagesField3).setAccessible(true);
                allMessagesField = allMessagesField3;
                return allMessagesField3;
            }
        }

        try {
            Field allMessagesField4 = ChatComponent.class.getDeclaredField("allMessages");
            allMessagesField4.setAccessible(true);
            allMessagesField = allMessagesField4;
            return allMessagesField4;
        } catch (Throwable failure) {
            if (failure instanceof NoSuchFieldException noSuchFieldException) {
                return null;
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public static Object resolveObject582() {
        Object refreshTrimmedMethod2 = refreshTrimmedMethod;
        if (refreshTrimmedMethod2 != null) {
            return refreshTrimmedMethod2;
        }

        try {
            Class<ChatComponent> obj = ChatComponent.class;
            Class[] clazzArr = new Class[0];
            Method refreshTrimmedMethod3 = obj.getDeclaredMethod("refreshTrimmedMessages", clazzArr);
            refreshTrimmedMethod3.setAccessible(true);
            refreshTrimmedMethod = refreshTrimmedMethod3;
            return refreshTrimmedMethod3;
        } catch (Throwable failure) {
            if (failure instanceof NoSuchMethodException noSuchMethodException) {
                return null;
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

    }
}
