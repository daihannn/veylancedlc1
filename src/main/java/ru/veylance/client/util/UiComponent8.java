package ru.veylance.client.util;
import ru.veylance.client.gui.FontRenderer;
import ru.veylance.client.script.ScriptRepository;
import ru.veylance.client.gui.UiDrawing;

import java.lang.reflect.Array;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;

public final class UiComponent8 {
    public static final float ratio453 = 13.0F;
    public static final float ratio454 = 24.0F;
    public final List entries36;
    public String label220;
    public int count251;
    public int count252;
    public int count253;
    public int count254;
    public boolean enabled79;
    public boolean enabled80;
    public long stamp75;
    private final Deque deque3;

    public UiComponent8() {
        this.entries36 = new ArrayList();
        this.label220 = "";
        this.deque3 = new ArrayDeque();
    }

    public void load(String str, List list) {
        loadImpl(this, str, list);
    }

    public String text() {
        return (String)textImpl(this);
    }

    public boolean hasSelection() {
        return hasSelectionImpl(this);
    }

    public int[] range() {
        return (int[])rangeImpl(this);
    }

    public String selected() {
        return (String)selectedImpl(this);
    }

    public void selectAll() {
        selectAllImpl(this);
    }

    public void caret(int i, int i2, boolean flag) {
        caretImpl(this, i, i2, flag);
    }

    public void insert(String str) {
        insertImpl(this, str);
    }

    public boolean save() {
        return saveImpl(this);
    }

    public boolean charTyped(CharacterEvent var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (!((UiComponent8)instance).enabled79) {
            return false;
        }

        if (!((CharacterEvent)obj).isAllowedChatCharacter()) {
            return false;
        }

        String obj2 = ((CharacterEvent)obj).codepointAsString();
        insertImpl(instance, obj2);
        return true;
        }

    public boolean keyPressed(KeyEvent var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (!((UiComponent8)instance).enabled79) {
            return false;
        }

        Minecraft minecraft = Minecraft.getInstance();
        int i = ((KeyEvent)obj).key();
        boolean shiftDown = ((KeyEvent)obj).hasShiftDown();
        boolean flag = shiftDown;
        boolean controlDown = ((KeyEvent)obj).hasControlDown();
        if (((KeyEvent)obj).isSelectAll()) {
            selectAllImpl(instance);
            return true;
        }

        if (((KeyEvent)obj).isCopy() || ((KeyEvent)obj).isCut()) {
            boolean selection = hasSelectionImpl(instance);
            Object obj2;
            if (selection) {
                obj2 = selectedImpl(instance);
            } else {
                List obj3 = ((UiComponent8)instance).entries36;
                int i2 = ((UiComponent8)instance).count251;
                Object obj4 = obj3.get(i2);
                obj2 = (((String)obj4) + "\n");
            }

            minecraft.keyboardHandler.setClipboard((String)obj2);
            if (((KeyEvent)obj).isCut()) {
                if (!hasSelectionImpl(instance)) {
                    int obj5 = ((UiComponent8)instance).count251;
                    ((UiComponent8)instance).count253 = obj5;
                    ((UiComponent8)instance).count254 = 0;
                    int i3 = ((UiComponent8)instance).count251 + 1;
                    int i4 = ((UiComponent8)instance).entries36.size();
                    if (i3 < i4) {
                        int obj6 = ((UiComponent8)instance).count251 + 1;
                        ((UiComponent8)instance).count251 = obj6;
                        ((UiComponent8)instance).count252 = 0;
                    } else {
                        List obj7 = ((UiComponent8)instance).entries36;
                        int i5 = ((UiComponent8)instance).count251;
                        Object obj8 = obj7.get(i5);
                        int i6 = ((String)obj8).length();
                        ((UiComponent8)instance).count252 = i6;
                    }
                }

                insertImpl(instance, "");
            }

            return true;
        } else {
            if (((KeyEvent)obj).isPaste()) {
                String clipboard = minecraft.keyboardHandler.getClipboard();
                insertImpl(instance, clipboard);
                return true;
            }

            if (controlDown && i == 22) {
                saveImpl(instance);
                return true;
            }

            if (controlDown && i == 29) {
                if (!((UiComponent8)instance).deque3.isEmpty()) {
                    Object obj9 = ((UiComponent8)instance).deque3.pop();
                    String[] strings = (String[])obj9;
                    List list = List.of(strings[0].split("\n", -1));
                    ((UiComponent8)instance).entries36.clear();
                    ((UiComponent8)instance).entries36.addAll(list);
                    String[] strings2 = strings[1].split(":");
                    int i7 = Integer.parseInt(strings2[0]);
                    int i8 = Integer.parseInt(strings2[1]);
                    caretImpl(instance, i7, i8, false);
                    ((UiComponent8)instance).enabled80 = true;
                }

                return true;
            } else {
                switch (i) {
                    case 40:
                    case 88:
                        List obj10 = ((UiComponent8)instance).entries36;
                        int i9 = ((UiComponent8)instance).count251;
                        Object obj11 = obj10.get(i9);
                        String str = (String)obj11;
                        int i10 = 0;

                        while (true) {
                            int obj12 = str.length();
                            if (i10 >= obj12 || str.charAt(i10) != ' ') {
                                obj12 = ((UiComponent8)instance).count252;
                                int i11 = str.length();
                                int i12 = Math.min(obj12, i11);
                                String str2 = str.substring(0, i12).strip();
                                if (str2.endsWith("then")
                                    || str2.endsWith("do")
                                    || str2.endsWith("{")
                                    || str2.startsWith("function")
                                    || str2.endsWith("else")) {
                                    i10 += 4;
                                }

                                String obj13 = " ".repeat(i10);
                                String str3 = ("\n" + obj13);
                                insertImpl(instance, str3);
                                return true;
                            }

                            i10++;
                        }
                    case 41:
                        ((UiComponent8)instance).enabled79 = false;
                        return true;
                    case 42:
                        if (!hasSelectionImpl(instance)) {
                            if (((UiComponent8)instance).count252 == 0 && ((UiComponent8)instance).count251 == 0) {
                                return true;
                            }

                            byte obj17;
                            label213: {
                                List obj14 = ((UiComponent8)instance).entries36;
                                int i13 = ((UiComponent8)instance).count251;
                                Object obj15 = obj14.get(i13);
                                String str4 = (String)obj15;
                                if (((UiComponent8)instance).count252 > 0) {
                                    int obj16 = ((UiComponent8)instance).count252;
                                    if (str4.substring(0, obj16).isBlank() && ((UiComponent8)instance).count252 % 4 == 0) {
                                        obj17 = 4;
                                        break label213;
                                    }
                                }

                                obj17 = 1;
                            }

                            if (((UiComponent8)instance).count252 == 0) {
                                int obj18 = ((UiComponent8)instance).count251 - 1;
                                ((UiComponent8)instance).count253 = obj18;
                                List list2 = ((UiComponent8)instance).entries36;
                                int i14 = ((UiComponent8)instance).count251 - 1;
                                Object obj19 = list2.get(i14);
                                int i15 = ((String)obj19).length();
                                ((UiComponent8)instance).count254 = i15;
                            } else {
                                int obj20 = ((UiComponent8)instance).count251;
                                ((UiComponent8)instance).count253 = obj20;
                                int i16 = ((UiComponent8)instance).count252 - obj17;
                                ((UiComponent8)instance).count254 = i16;
                            }
                        }

                        insertImpl(instance, "");
                        return true;
                    case 43:
                        insertImpl(instance, "    ");
                        return true;
                    case 44:
                    case 45:
                    case 46:
                    case 47:
                    case 48:
                    case 49:
                    case 50:
                    case 51:
                    case 52:
                    case 53:
                    case 54:
                    case 55:
                    case 56:
                    case 57:
                    case 58:
                    case 59:
                    case 60:
                    case 61:
                    case 62:
                    case 63:
                    case 64:
                    case 65:
                    case 66:
                    case 67:
                    case 68:
                    case 69:
                    case 70:
                    case 71:
                    case 72:
                    case 73:
                    case 75:
                    case 78:
                    case 83:
                    case 84:
                    case 85:
                    case 86:
                    case 87:
                    default:
                        return false;
                    case 74:
                        List obj36 = ((UiComponent8)instance).entries36;
                        int i34 = ((UiComponent8)instance).count251;
                        Object obj37 = obj36.get(i34);
                        String str5 = (String)obj37;
                        int i35 = 0;

                        while (true) {
                            int obj38 = str5.length();
                            if (i35 >= obj38 || str5.charAt(i35) != ' ') {
                                if (controlDown) {
                                    obj38 = 0;
                                } else {
                                    obj38 = ((UiComponent8)instance).count251;
                                }

                                if (controlDown) {
                                    i35 = 0;
                                } else if (((UiComponent8)instance).count252 == i35) {
                                    i35 = 0;
                                }

                                caretImpl(instance, obj38, i35, shiftDown);
                                return true;
                            }

                            i35++;
                        }
                    case 76:
                        if (!hasSelectionImpl(instance)) {
                            int obj21 = ((UiComponent8)instance).count252;
                            List list3 = ((UiComponent8)instance).entries36;
                            int i17 = ((UiComponent8)instance).count251;
                            Object obj22 = list3.get(i17);
                            int i18 = ((String)obj22).length();
                            if (obj21 < i18) {
                                int obj23 = ((UiComponent8)instance).count251;
                                ((UiComponent8)instance).count253 = obj23;
                                int i19 = ((UiComponent8)instance).count252 + 1;
                                ((UiComponent8)instance).count254 = i19;
                            } else {
                                int obj24 = ((UiComponent8)instance).count251 + 1;
                                int i20 = ((UiComponent8)instance).entries36.size();
                                if (obj24 >= i20) {
                                    return true;
                                }

                                int obj25 = ((UiComponent8)instance).count251 + 1;
                                ((UiComponent8)instance).count253 = obj25;
                                ((UiComponent8)instance).count254 = 0;
                            }
                        }

                        insertImpl(instance, "");
                        return true;
                    case 77:
                        int obj39;
                        if (controlDown) {
                            obj39 = ((UiComponent8)instance).entries36.size() - 1;
                        } else {
                            obj39 = ((UiComponent8)instance).count251;
                        }

                        Object obj40 = ((UiComponent8)instance).entries36.get(obj39);
                        int i36 = ((String)obj40).length();
                        caretImpl(instance, obj39, i36, shiftDown);
                        return true;
                    case 79:
                        if (!flag && hasSelectionImpl(instance)) {
                            Object rangeResult = rangeImpl(instance);
                            int i26 = ((int[])rangeResult)[2];
                            int i27 = ((int[])rangeResult)[3];
                            caretImpl(instance, i26, i27, false);
                            return true;
                        }

                        int obj29 = ((UiComponent8)instance).count252;
                        List list5 = ((UiComponent8)instance).entries36;
                        int i28 = ((UiComponent8)instance).count251;
                        Object obj30 = list5.get(i28);
                        int i29 = ((String)obj30).length();
                        if (obj29 < i29) {
                            int obj31 = ((UiComponent8)instance).count251;
                            int i30;
                            if (controlDown) {
                                i30 = calcNum90(instance);
                            } else {
                                i30 = ((UiComponent8)instance).count252 + 1;
                            }

                            caretImpl(instance, obj31, i30, shiftDown);
                        } else {
                            int obj32 = ((UiComponent8)instance).count251 + 1;
                            int i31 = ((UiComponent8)instance).entries36.size();
                            if (obj32 < i31) {
                                int obj33 = ((UiComponent8)instance).count251 + 1;
                                caretImpl(instance, obj33, 0, shiftDown);
                            }
                        }

                        return true;
                    case 80:
                        if (!flag && hasSelectionImpl(instance)) {
                            Object rangeResult2 = rangeImpl(instance);
                            int i21 = ((int[])rangeResult2)[0];
                            int i22 = ((int[])rangeResult2)[1];
                            caretImpl(instance, i21, i22, false);
                            return true;
                        }

                        if (((UiComponent8)instance).count252 > 0) {
                            int obj26 = ((UiComponent8)instance).count251;
                            int i23;
                            if (controlDown) {
                                i23 = calcNum51(instance);
                            } else {
                                i23 = ((UiComponent8)instance).count252 - 1;
                            }

                            caretImpl(instance, obj26, i23, shiftDown);
                        } else if (((UiComponent8)instance).count251 > 0) {
                            int obj27 = ((UiComponent8)instance).count251 - 1;
                            List list4 = ((UiComponent8)instance).entries36;
                            int i24 = ((UiComponent8)instance).count251 - 1;
                            Object obj28 = list4.get(i24);
                            int i25 = ((String)obj28).length();
                            caretImpl(instance, obj27, i25, shiftDown);
                        }

                        return true;
                    case 81:
                        int obj35 = ((UiComponent8)instance).count251 + 1;
                        int i33 = ((UiComponent8)instance).count252;
                        caretImpl(instance, obj35, i33, shiftDown);
                        return true;
                    case 82:
                        int obj34 = ((UiComponent8)instance).count251 - 1;
                        int i32 = ((UiComponent8)instance).count252;
                        caretImpl(instance, obj34, i32, shiftDown);
                        return true;
                }
            }
        }

        }

    public int columnAt(int i, float f) {
        Object instance = this;
        float f2 = f;
        List list = ((UiComponent8)instance).entries36;
        int i2 = Math.min(((UiComponent8)instance).entries36.size() - 1, i);
        int i3 = Math.max(0, i2);
        Object obj = list.get(i3);
        String str = (String)obj;
        float f3 = 0.0F;
        int i4 = 1;

        while (true) {
            int obj2 = str.length();
            if (i4 > obj2) {
                return str.length();
            }

            FontRenderer.Face obj3 = UiDrawing.face19;
            String str2 = str.substring(0, i4);
            float f4 = UiDrawing.width(obj3, str2, 13.0F);
            float f5 = (f3 + f4) / 2.0F;
            int i5 = f2 != f5 ? (!Float.isNaN(f2) && !Float.isNaN(f5) ? Float.compare(f2, f5) : 1) : 0;
            if (i5 < 0) {
                return i4 - 1;
            }

            f3 = f4;
            i4++;
        }
        }

    public static void caretImpl(Object instance, int i, int i2, boolean flag) {
        boolean obj = flag;
        int i3 = Math.min(((UiComponent8)instance).entries36.size() - 1, i);
        int i4 = Math.max(0, i3);
        ((UiComponent8)instance).count251 = i4;
        List list = ((UiComponent8)instance).entries36;
        int i5 = ((UiComponent8)instance).count251;
        Object obj2 = list.get(i5);
        int i6 = Math.min(((String)obj2).length(), i2);
        int i7 = Math.max(0, i6);
        ((UiComponent8)instance).count252 = i7;
        if (!obj) {
            int obj3 = ((UiComponent8)instance).count251;
            ((UiComponent8)instance).count253 = obj3;
            int i8 = ((UiComponent8)instance).count252;
            ((UiComponent8)instance).count254 = i8;
        }

        long obj4 = System.nanoTime();
        ((UiComponent8)instance).stamp75 = obj4;
    }

    public static boolean hasSelectionImpl(Object instance) {
        int obj = ((UiComponent8)instance).count251;
        int i = ((UiComponent8)instance).count253;
        if (obj != i) {
            return true;
        }

        int obj2 = ((UiComponent8)instance).count252;
        int i2 = ((UiComponent8)instance).count254;
        return obj2 != i2;
    }

    public static void insertImpl(Object instance, Object obj) {
        Object obj2 = instance;
        execStep168(instance);
        String str = ((String)obj).replace("\r", "").replace("\t", "    ");
        Object rangeResult = rangeImpl(instance);
        List list = ((UiComponent8)instance).entries36;
        int i = ((int[])rangeResult)[0];
        Object obj3 = list.get(i);
        String str2 = (String)obj3;
        int i2 = ((int[])rangeResult)[1];
        String str3 = str2.substring(0, i2);
        List list2 = ((UiComponent8)instance).entries36;
        int i3 = ((int[])rangeResult)[2];
        Object obj4 = list2.get(i3);
        String str4 = (String)obj4;
        int i4 = ((int[])rangeResult)[3];
        String str5 = str4.substring(i4);
        int i5 = ((int[])rangeResult)[2];

        while (true) {
            int obj5 = ((int[])rangeResult)[0];
            if (i5 <= obj5) {
                String[] obj6 = str.split("\n", -1);
                List list3 = ((UiComponent8)obj2).entries36;
                int i6 = ((int[])rangeResult)[0];
                Object obj7 = obj6[0];
                String str6 = ("" + str3 + obj7);
                list3.set(i6, str6);
                int i7 = 1;

                while (true) {
                    int length = Array.getLength(obj6);
                    if (i7 >= length) {
                        int obj10 = ((int[])rangeResult)[0];
                        int length2 = Array.getLength(obj6);
                        int i9 = obj10 + length2 - 1;
                        int length3 = Array.getLength(obj6);
                        int i10;
                        if (length3 == 1) {
                            i10 = str3.length();
                        } else {
                            i10 = 0;
                        }

                        int obj11 = Array.getLength(obj6) - 1;
                        int i11 = obj6[obj11].length();
                        int i12 = i10 + i11;
                        List list4 = ((UiComponent8)obj2).entries36;
                        Object obj12 = ((UiComponent8)obj2).entries36.get(i9);
                        String str7 = ("" + ((String)obj12) + str5);
                        list4.set(i9, str7);
                        caretImpl(obj2, i9, i12, false);
                        ((UiComponent8)obj2).enabled80 = true;
                        return;
                    }

                    List obj8 = ((UiComponent8)obj2).entries36;
                    int i8 = ((int[])rangeResult)[0] + i7;
                    Object obj9 = obj6[i7];
                    obj8.add(i8, obj9);
                    i7++;
                }
            }

            ((UiComponent8)obj2).entries36.remove(i5);
            i5--;
        }

    }

    public static void loadImpl(Object instance, Object obj, Object obj2) {
        Object obj3 = instance;
        ((UiComponent8)instance).label220 = (String)obj;
        ((UiComponent8)instance).entries36.clear();

        for (Object obj4 : (List)obj2) {
            String obj5 = (String)obj4;
            List list = ((UiComponent8)obj3).entries36;
            String str = obj5.replace("\t", "    ");
            list.add(str);
        }

        if (((UiComponent8)obj3).entries36.isEmpty()) {
            ((UiComponent8)obj3).entries36.add("");
        }

        ((UiComponent8)obj3).count254 = 0;
        ((UiComponent8)obj3).count253 = 0;
        ((UiComponent8)obj3).count252 = 0;
        ((UiComponent8)obj3).count251 = 0;
        ((UiComponent8)obj3).enabled80 = false;
        ((UiComponent8)obj3).deque3.clear();
    }

    public static Object rangeImpl(Object instance) {
        boolean obj4;
        label23: {
            label22: {
                int obj = ((UiComponent8)instance).count251;
                int i = ((UiComponent8)instance).count253;
                if (obj >= i) {
                    int obj2 = ((UiComponent8)instance).count251;
                    int i2 = ((UiComponent8)instance).count253;
                    if (obj2 != i2) {
                        break label22;
                    }

                    int obj3 = ((UiComponent8)instance).count252;
                    int i3 = ((UiComponent8)instance).count254;
                    if (obj3 >= i3) {
                        break label22;
                    }
                }

                obj4 = true;
                break label23;
            }

            obj4 = false;
        }

        int[] obj5;
        if (obj4) {
            obj5 = new int[4];
            int i4 = ((UiComponent8)instance).count251;
            obj5[0] = i4;
            int i5 = ((UiComponent8)instance).count252;
            obj5[1] = i5;
            int i6 = ((UiComponent8)instance).count253;
            obj5[2] = i6;
            int i7 = ((UiComponent8)instance).count254;
            obj5[3] = i7;
        } else {
            obj5 = new int[4];
            int i8 = ((UiComponent8)instance).count253;
            obj5[0] = i8;
            int i9 = ((UiComponent8)instance).count254;
            obj5[1] = i9;
            int i10 = ((UiComponent8)instance).count251;
            obj5[2] = i10;
            int i11 = ((UiComponent8)instance).count252;
            obj5[3] = i11;
        }

        return obj5;
    }

    public static boolean saveImpl(Object instance) {
        if (((UiComponent8)instance).label220.isEmpty()) {
            return false;
        }

        ScriptRepository instance2 = ScriptRepository.INSTANCE;
        String str = ((UiComponent8)instance).label220;
        String str2 = (textImpl(instance) + "\n");
        boolean saveResult = ScriptRepository.saveImpl(instance2, str, str2);
        if (saveResult) {
            ((UiComponent8)instance).enabled80 = false;
        }

        return saveResult;
    }

    public static void selectAllImpl(Object instance) {
        ((UiComponent8)instance).count253 = 0;
        ((UiComponent8)instance).count254 = 0;
        int i = ((UiComponent8)instance).entries36.size() - 1;
        ((UiComponent8)instance).count251 = i;
        List list = ((UiComponent8)instance).entries36;
        int i2 = ((UiComponent8)instance).count251;
        Object obj = list.get(i2);
        int i3 = ((String)obj).length();
        ((UiComponent8)instance).count252 = i3;
        long l = System.nanoTime();
        ((UiComponent8)instance).stamp75 = l;
    }

    public static Object selectedImpl(Object instance) {
        Object obj = instance;
        if (!hasSelectionImpl(instance)) {
            return "";
        }

        Object rangeResult = rangeImpl(instance);
        int i = ((int[])rangeResult)[0];
        int i2 = ((int[])rangeResult)[2];
        if (i == i2) {
            List obj2 = ((UiComponent8)instance).entries36;
            int i3 = ((int[])rangeResult)[0];
            Object obj3 = obj2.get(i3);
            String str = (String)obj3;
            int i4 = ((int[])rangeResult)[1];
            int i5 = ((int[])rangeResult)[3];
            return str.substring(i4, i5);
        }

        List obj4 = ((UiComponent8)instance).entries36;
        int i6 = ((int[])rangeResult)[0];
        Object obj5 = obj4.get(i6);
        String str2 = (String)obj5;
        int i7 = ((int[])rangeResult)[1];
        String str3 = str2.substring(i7);
        StringBuilder stringBuilder = new StringBuilder(str3);
        int i8 = ((int[])rangeResult)[0] + 1;

        while (true) {
            int obj6 = ((int[])rangeResult)[2];
            if (i8 >= obj6) {
                StringBuilder obj9 = stringBuilder.append('\n');
                List list = ((UiComponent8)obj).entries36;
                int i9 = ((int[])rangeResult)[2];
                Object obj10 = list.get(i9);
                CharSequence charSequence = (CharSequence)obj10;
                int i10 = ((int[])rangeResult)[3];
                return obj9.append(charSequence, 0, i10).toString();
            }

            StringBuilder obj7 = stringBuilder.append('\n');
            Object obj8 = ((UiComponent8)obj).entries36.get(i8);
            String str4 = (String)obj8;
            obj7.append(str4);
            i8++;
        }
    }

    public static Object textImpl(Object instance) {
        List obj = ((UiComponent8)instance).entries36;
        return String.join("\n", obj);
    }

    public static void execStep168(Object obj) {
        Object obj2 = obj;
        Deque deque = ((UiComponent8)obj).deque3;
        String[] strings = new String[2];
        Object textResult = textImpl(obj);
        strings[0] = (String)(textResult);
        int i = ((UiComponent8)obj).count251;
        int i2 = ((UiComponent8)obj).count252;
        String str = (i + ":" + i2);
        strings[1] = str;
        deque.push(strings);

        while (((UiComponent8)obj2).deque3.size() > 100) {
            ((UiComponent8)obj2).deque3.removeLast();
        }
    }

    public static int calcNum51(Object obj) {
        List obj2 = ((UiComponent8)obj).entries36;
        int i = ((UiComponent8)obj).count251;
        Object obj3 = obj2.get(i);
        String str = (String)obj3;

        int i2;
        for (i2 = ((UiComponent8)obj).count252; i2 > 0; i2--) {
            int obj4 = i2 - 1;
            if (Character.isLetterOrDigit(str.charAt(obj4))) {
                break;
            }
        }

        while (i2 > 0) {
            int obj5 = i2 - 1;
            if (!Character.isLetterOrDigit(str.charAt(obj5))) {
                break;
            }

            i2--;
        }

        return i2;
    }

    public static int calcNum90(Object obj) {
        List obj2 = ((UiComponent8)obj).entries36;
        int i = ((UiComponent8)obj).count251;
        Object obj3 = obj2.get(i);
        String str = (String)obj3;
        int i2 = ((UiComponent8)obj).count252;

        while (true) {
            int obj4 = str.length();
            if (i2 >= obj4 || Character.isLetterOrDigit(str.charAt(i2))) {
                while (true) {
                    obj4 = str.length();
                    if (i2 >= obj4 || !Character.isLetterOrDigit(str.charAt(i2))) {
                        return i2;
                    }

                    i2++;
                }
            }

            i2++;
        }
    }
}
