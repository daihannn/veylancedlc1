package ru.veylance.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.util.LinkedHashSet;
import java.util.List;

public final class KeybindNames {
    private static final String[] keyboardLabels;

    private KeybindNames() {
    }

    public static String keyboard(int i) {
        return i > 0 && i < keyboardLabels.length ? keyboardLabels[i] : "None";
    }

    public static int encodeMouseButton(int button) {
        return button >= 1 && button <= 32 ? 512 + button : -1;
    }

    public static boolean isValidBind(int bind) {
        return bind > 0 && bind < 512 || bind > 512 && bind <= 544;
    }

    public static int normalizeBind(int bind) {
        return isValidBind(bind) ? bind : -1;
    }

    public static String bind(int i) {
        if (!isValidBind(i)) {
            return "None";
        }

        if (i < 512) {
            return keyboard(i);
        }

        return switch (i - 512) {
            case 1 -> "LMB";
            case 2 -> "MMB";
            case 3 -> "RMB";
            default -> mouse(i - 512);
        };
    }

    private static String[] createKeyboardLabels() {
        String[] obj = new String[512];
        obj[0] = "None";

        for (int i = 1; i < obj.length; i++) {
            obj[i] = scanCodeLabel(i);
        }

        return obj;
    }

    private static String scanCodeLabel(int scanCode) {
        if (scanCode >= 4 && scanCode <= 29) {
            return String.valueOf((char)(65 + scanCode - 4));
        }

        if (scanCode >= 30 && scanCode <= 38) {
            return Integer.toString(1 + scanCode - 30);
        }

        if (scanCode >= 58 && scanCode <= 69) {
            return "F" + (1 + scanCode - 58);
        }

        if (scanCode >= 104 && scanCode <= 115) {
            return "F" + (13 + scanCode - 104);
        }

        if (scanCode >= 89 && scanCode <= 97) {
            return "Num" + (1 + scanCode - 89);
        }

        return switch (scanCode) {
            case 39 -> "0";
            case 40 -> "Enter";
            case 41 -> "Esc";
            case 42 -> "Backspace";
            case 43 -> "Tab";
            case 44 -> "Space";
            case 45 -> "-";
            case 46 -> "=";
            case 47 -> "[";
            case 48 -> "]";
            case 49 -> "\\";
            case 50, 100 -> "\\";
            case 51 -> ";";
            case 52 -> "'";
            case 53 -> "`";
            case 54 -> ",";
            case 55 -> ".";
            case 56 -> "/";
            case 57 -> "CapsLock";
            default -> "Key" + scanCode;
            case 70 -> "PrtSc";
            case 71 -> "ScrollLock";
            case 72 -> "Pause";
            case 73 -> "Insert";
            case 74 -> "Home";
            case 75 -> "PgUp";
            case 76 -> "Delete";
            case 77 -> "End";
            case 78 -> "PgDn";
            case 79 -> "Right";
            case 80 -> "Left";
            case 81 -> "Down";
            case 82 -> "Up";
            case 83 -> "NumLock";
            case 84 -> "Num/";
            case 85 -> "Num*";
            case 86 -> "Num-";
            case 87 -> "Num+";
            case 88 -> "NumEnter";
            case 98 -> "Num0";
            case 99 -> "Num.";
            case 101 -> "Menu";
            case 103 -> "Num=";
            case 220 -> "Num,";
            case 224 -> "LCtrl";
            case 225 -> "LShift";
            case 226 -> "LAlt";
            case 227 -> "LWin";
            case 228 -> "RCtrl";
            case 229 -> "RShift";
            case 230 -> "RAlt";
            case 231 -> "RWin";
        };
    }

    public static String mouse(int i) {
        return i > 0 ? "Mouse" + i : "None";
    }

    public static String keyLabel(Key key) {
        if (key == null) {
            return "None";
        } else {
            return key.getType() == Type.MOUSE ? mouse(key.getValue()) : keyboard(key.getValue());
        }
    }

    public static String serializedKeyLabel(String keyName) {
        if (keyName != null && !keyName.isBlank()) {
            try {
                return keyLabel(InputConstants.getKey(keyName));
            } catch (IllegalArgumentException failure) {
                return "Unknown";
            }
        } else {
            return "None";
        }
    }

    public static Object resolveObject190() {
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        linkedHashSet.add("None");

        for (int i = 1; i < 512; i++) {
            String obj = keyboard(i);
            if (!obj.startsWith("Key")) {
                linkedHashSet.add(obj);
            }
        }

        for (int i2 = 1; i2 <= 32; i2++) {
            String obj2 = bind(encodeMouseButton(i2));
            linkedHashSet.add(obj2);
            String str = mouse(i2);
            linkedHashSet.add(str);
        }

        return List.copyOf(linkedHashSet);
    }

    static {
        String[] keyboardLabels2 = createKeyboardLabels();
        keyboardLabels = keyboardLabels2;
    }
}
