package ru.veylance.client.module;
import ru.veylance.client.gui.LabelTranslations;

import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;

public final class ModuleSearch {
    private static final String ENGLISH_KEYS = "qwertyuiop[]asdfghjkl;'zxcvbnm,.`";
    private static final String RUSSIAN_KEYS = "йцукенгшщзхъфывапролджэячсмитьбюё";
    private static final Map ALIASES;

    private ModuleSearch() {
    }

    private static String normalize(String value) {
        return value.toLowerCase(Locale.ROOT).replaceAll("[\\s_\\-]", "");
    }

    private static String mapKeyboard(String value, String sourceKeys, String targetKeys) {
        StringBuilder stringBuilder = new StringBuilder(value.length());

        for (int i = 0; i < value.length(); i++) {
            char obj = value.charAt(i);
            int i2 = sourceKeys.indexOf(obj);
            stringBuilder.append(i2 < 0 ? obj : targetKeys.charAt(i2));
        }

        return stringBuilder.toString();
    }

    private static boolean hit(ClientModule module, String normalizedQuery) {
        if (normalizedQuery.isEmpty()) {
            return false;
        }

        String obj = normalize(module.getName());
        String str = normalize(LabelTranslations.label(module.getName()));
        if (!obj.contains(normalizedQuery) && !str.contains(normalizedQuery) && !module.getId().contains(normalizedQuery)) {
            for (Entry entry : (Iterable<Entry>)(Object)(ALIASES.entrySet())) {
                if (((String)entry.getValue()).equals(module.getId())
                    && normalizedQuery.length() >= 2
                    && (
                        ((String)entry.getKey()).startsWith(normalizedQuery)
                            || normalizedQuery.startsWith((String)entry.getKey()) && ((String)entry.getKey()).length() >= 4
                    )) {
                    return true;
                }
            }

            return false;
        } else {
            return true;
        }
    }

    public static boolean matches(ClientModule module, String query) {
        String obj = normalize(query);
        return obj.isEmpty()
            ? true
            : hit(module, obj)
                || hit(module, mapKeyboard(obj, "йцукенгшщзхъфывапролджэячсмитьбюё", "qwertyuiop[]asdfghjkl;'zxcvbnm,.`"))
                || hit(module, mapKeyboard(obj, "qwertyuiop[]asdfghjkl;'zxcvbnm,.`", "йцукенгшщзхъфывапролджэячсмитьбюё"));
    }

    public static String indirectMatchLabel(ClientModule module, String query) {
        String obj = normalize(query);
        if (!obj.isEmpty() && !normalize(module.getName()).contains(obj) && !normalize(LabelTranslations.label(module.getName())).contains(obj)) {
            return matches(module, query) ? module.getName() : null;
        } else {
            return null;
        }
    }

    static {
        Entry[] obj = new Entry[99];
        Entry entry2 = Map.entry("killaura", "attackaura");
        obj[0] = entry2;
        Entry entry3 = Map.entry("hitaura", "attackaura");
        obj[1] = entry3;
        Entry entry4 = Map.entry("aura", "attackaura");
        obj[2] = entry4;
        Entry entry5 = Map.entry("forcefield", "attackaura");
        obj[3] = entry5;
        Entry entry6 = Map.entry("ка", "attackaura");
        obj[4] = entry6;
        Entry entry7 = Map.entry("киллаура", "attackaura");
        obj[5] = entry7;
        Entry entry8 = Map.entry("аура", "attackaura");
        obj[6] = entry8;
        Entry entry9 = Map.entry("crystalaura", "autocrystal");
        obj[7] = entry9;
        Entry entry10 = Map.entry("autocrystal", "autocrystal");
        obj[8] = entry10;
        Entry entry11 = Map.entry("ca", "autocrystal");
        obj[9] = entry11;
        Entry entry12 = Map.entry("offhand", "autototem");
        obj[10] = entry12;
        Entry entry13 = Map.entry("тотем", "autototem");
        obj[11] = entry13;
        Entry entry14 = Map.entry("scaffold", "blockfly");
        obj[12] = entry14;
        Entry entry15 = Map.entry("tower", "blockfly");
        obj[13] = entry15;
        Entry entry16 = Map.entry("flight", "fly");
        obj[14] = entry16;
        Entry entry17 = Map.entry("флай", "fly");
        obj[15] = entry17;
        Entry entry18 = Map.entry("invmove", "inventorymove");
        obj[16] = entry18;
        Entry entry19 = Map.entry("guimove", "inventorymove");
        obj[17] = entry19;
        Entry entry20 = Map.entry("guiwalk", "inventorymove");
        obj[18] = entry20;
        Entry entry21 = Map.entry("invwalk", "inventorymove");
        obj[19] = entry21;
        Entry entry22 = Map.entry("noslowdown", "noslow");
        obj[20] = entry22;
        Entry entry23 = Map.entry("bhop", "speed");
        obj[21] = entry23;
        Entry entry24 = Map.entry("strafe", "speed");
        obj[22] = entry24;
        Entry entry25 = Map.entry("autosprint", "sprint");
        obj[23] = entry25;
        Entry entry26 = Map.entry("jesus", "waterspeed");
        obj[24] = entry26;
        Entry entry27 = Map.entry("velocity", "nopush");
        obj[25] = entry27;
        Entry entry28 = Map.entry("antipush", "nopush");
        obj[26] = entry28;
        Entry entry29 = Map.entry("fastplace", "nodelay");
        obj[27] = entry29;
        Entry entry30 = Map.entry("fastuse", "nodelay");
        obj[28] = entry30;
        Entry entry31 = Map.entry("cheststeal", "cheststealer");
        obj[29] = entry31;
        Entry entry32 = Map.entry("stealer", "cheststealer");
        obj[30] = entry32;
        Entry entry33 = Map.entry("invmanager", "inventorypresets");
        obj[31] = entry33;
        Entry entry34 = Map.entry("chestfind", "chesttracker");
        obj[32] = entry34;
        Entry entry35 = Map.entry("storage", "chesttracker");
        obj[33] = entry35;
        Entry entry36 = Map.entry("сундуки", "chesttracker");
        obj[34] = entry36;
        Entry entry37 = Map.entry("склад", "chesttracker");
        obj[35] = entry37;
        Entry entry38 = Map.entry("autotools", "autotool");
        obj[36] = entry38;
        Entry entry39 = Map.entry("esp", "shaderesp");
        obj[37] = entry39;
        Entry entry40 = Map.entry("chams", "shaderesp");
        obj[38] = entry40;
        Entry entry41 = Map.entry("glow", "shaderesp");
        obj[39] = entry41;
        Entry entry42 = Map.entry("xray", "blockesp");
        obj[40] = entry42;
        Entry entry43 = Map.entry("search", "blockesp");
        obj[41] = entry43;
        Entry entry44 = Map.entry("blockoutline", "blockoverlay");
        obj[42] = entry44;
        Entry entry45 = Map.entry("blockhighlight", "blockoverlay");
        obj[43] = entry45;
        Entry entry46 = Map.entry("freecam", "freecamera");
        obj[44] = entry46;
        Entry entry47 = Map.entry("фрикам", "freecamera");
        obj[45] = entry47;
        Entry entry48 = Map.entry("gamma", "fullbright");
        obj[46] = entry48;
        Entry entry49 = Map.entry("brightness", "fullbright");
        obj[47] = entry49;
        Entry entry50 = Map.entry("nightvision", "fullbright");
        obj[48] = entry50;
        Entry entry51 = Map.entry("tags", "nametags");
        obj[49] = entry51;
        Entry entry52 = Map.entry("antiblind", "norender");
        obj[50] = entry52;
        Entry entry53 = Map.entry("nohurtcam", "norender");
        obj[51] = entry53;
        Entry entry54 = Map.entry("trajectories", "prediction");
        obj[52] = entry54;
        Entry entry55 = Map.entry("tracers", "arrows");
        obj[53] = entry55;
        Entry entry56 = Map.entry("pointers", "arrows");
        obj[54] = entry56;
        Entry entry57 = Map.entry("customsky", "skyshader");
        obj[55] = entry57;
        Entry entry58 = Map.entry("time", "ambience");
        obj[56] = entry58;
        Entry entry59 = Map.entry("weather", "ambience");
        obj[57] = entry59;
        Entry entry60 = Map.entry("fog", "customfog");
        obj[58] = entry60;
        Entry entry61 = Map.entry("туман", "customfog");
        obj[59] = entry61;
        Entry entry62 = Map.entry("hands", "viewmodel");
        obj[60] = entry62;
        Entry entry63 = Map.entry("handchams", "shaderhand");
        obj[61] = entry63;
        Entry entry64 = Map.entry("swing", "swinganimation");
        obj[62] = entry64;
        Entry entry65 = Map.entry("trail", "trails");
        obj[63] = entry65;
        Entry entry66 = Map.entry("breadcrumbs", "trails");
        obj[64] = entry66;
        Entry entry67 = Map.entry("particles", "worldparticle");
        obj[65] = entry67;
        Entry entry68 = Map.entry("hitparticles", "hiteffect");
        obj[66] = entry68;
        Entry entry69 = Map.entry("targetmarker", "targetesp");
        obj[67] = entry69;
        Entry entry70 = Map.entry("targetstrafe", "targetesp");
        obj[68] = entry70;
        Entry entry71 = Map.entry("autobuyer", "autobuy");
        obj[69] = entry71;
        Entry entry72 = Map.entry("auction", "ahhelper");
        obj[70] = entry72;
        Entry entry73 = Map.entry("аукцион", "ahhelper");
        obj[71] = entry73;
        Entry entry74 = Map.entry("selfdestruct", "unhook");
        obj[72] = entry74;
        Entry entry75 = Map.entry("panic", "unhook");
        obj[73] = entry75;
        Entry entry76 = Map.entry("fps", "fpsbooster");
        obj[74] = entry76;
        Entry entry77 = Map.entry("optimizer", "fpsbooster");
        obj[75] = entry77;
        Entry entry78 = Map.entry("pearl", "targetpearl");
        obj[76] = entry78;
        Entry entry79 = Map.entry("trigger", "triggerbot");
        obj[77] = entry79;
        Entry entry80 = Map.entry("lagback", "backtrack");
        obj[78] = entry80;
        Entry entry81 = Map.entry("elytrafly", "elytramotion");
        obj[79] = entry81;
        Entry entry82 = Map.entry("efly", "elytramotion");
        obj[80] = entry82;
        Entry entry83 = Map.entry("autoleave", "autoleave");
        obj[81] = entry83;
        Entry entry84 = Map.entry("autolog", "autoleave");
        obj[82] = entry84;
        Entry entry85 = Map.entry("claude", "pet");
        obj[83] = entry85;
        Entry entry86 = Map.entry("codex", "pet");
        obj[84] = entry86;
        Entry entry87 = Map.entry("клауд", "pet");
        obj[85] = entry87;
        Entry entry88 = Map.entry("кодекс", "pet");
        obj[86] = entry88;
        Entry entry89 = Map.entry("nickprotect", "nameprotect");
        obj[87] = entry89;
        Entry entry90 = Map.entry("streamer", "nameprotect");
        obj[88] = entry90;
        Entry entry91 = Map.entry("streamermode", "nameprotect");
        obj[89] = entry91;
        Entry entry92 = Map.entry("hidenick", "nameprotect");
        obj[90] = entry92;
        Entry entry93 = Map.entry("ник", "nameprotect");
        obj[91] = entry93;
        Entry entry94 = Map.entry("shulkerviewer", "dropviewer");
        obj[92] = entry94;
        Entry entry95 = Map.entry("shulkeresp", "dropviewer");
        obj[93] = entry95;
        Entry entry96 = Map.entry("bundleviewer", "dropviewer");
        obj[94] = entry96;
        Entry entry97 = Map.entry("containerviewer", "dropviewer");
        obj[95] = entry97;
        Entry entry98 = Map.entry("шалкер", "dropviewer");
        obj[96] = entry98;
        Entry entry99 = Map.entry("мешок", "dropviewer");
        obj[97] = entry99;
        Entry entry100 = Map.entry("контейнер", "dropviewer");
        obj[98] = entry100;
        Map aliases = Map.ofEntries(obj);
        ALIASES = aliases;
    }
}
