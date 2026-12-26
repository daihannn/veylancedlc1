package ru.veylance.client.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.FormattedText.StyledContentConsumer;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.StringDecomposer;

public final class NameProtectionText {
    private static final char ch1 = '§';
    private static final int[] countArray43;
    private static final int[] countArray44;
    private static final int[] countArray45;
    private static final int[] countArray46;
    private static final ThreadLocal threadLocal4;

    private NameProtectionText() {
    }

    public static String protect(String str, NameProtectionText.Snapshot snapshot) {
        return protect(str, snapshot, false);
    }

    public static String protect(String str, NameProtectionText.Snapshot snapshot, boolean flag) {
        if (str != null && !str.isEmpty() && (snapshot != null && !snapshot.isEmpty() || flag)) {
            boolean obj = str.indexOf(167) >= 0;
            if (!obj && !check148(str, snapshot, flag)) {
                return str;
            }

            NameProtectionText.Scratch obj2 = resolveScratch();

            String str2;
            try {
                boolean obj3 = false;
                if (!obj) {
                    int obj6 = 0;

                    while (obj6 < str.length()) {
                        int obj7 = str.codePointAt(obj6);
                        int i3 = Character.charCount(obj7);
                        if (!obj3 && check140(obj7, snapshot, flag)) {
                            obj3 = true;
                        }

                        obj2.addString(obj7, obj6, obj6 + i3, false);
                        obj6 += i3;
                    }
                } else {
                    boolean obj4 = false;
                    int i = 0;

                    while (i < str.length()) {
                        if (str.charAt(i) == 167 && i + 1 < str.length()) {
                            obj4 = true;
                            i += 2;
                        } else {
                            int obj5 = str.codePointAt(i);
                            int i2 = Character.charCount(obj5);
                            if (!obj3 && check140(obj5, snapshot, flag)) {
                                obj3 = true;
                            }

                            obj2.addString(obj5, i, i + i2, obj4);
                            obj4 = false;
                            i += i2;
                        }
                    }
                }

                if (!obj3 || obj2.count791 == 0) {
                    return str;
                }

                str2 = formatText12(str, obj2, snapshot == null ? NameProtectionText.Snapshot.snapshot1 : snapshot, flag);
            } finally {
                process197(obj2);
            }

            return str2;
        } else {
            return str;
        }
    }

    public static FormattedCharSequence protect(FormattedCharSequence formattedCharSequence, NameProtectionText.Snapshot snapshot) {
        return protect(formattedCharSequence, snapshot, false);
    }

    public static FormattedCharSequence protect(FormattedCharSequence formattedCharSequence, NameProtectionText.Snapshot snapshot, boolean flag) {
        if (formattedCharSequence != null && (snapshot != null && !snapshot.isEmpty() || flag)) {
            NameProtectionText.Scratch obj = resolveScratch();

            Object obj4;
            try {
                boolean[] obj2 = new boolean[]{false};
                formattedCharSequence.accept(makeFormattedCharSink2(obj2, snapshot, flag, obj));
                if (!obj2[0] || obj.count791 == 0) {
                    return formattedCharSequence;
                }

                NameProtectionText.StyledResult obj3 = resolveStyledResult(obj, snapshot == null ? NameProtectionText.Snapshot.snapshot1 : snapshot, flag);
                obj4 = obj3 == null
                    ? formattedCharSequence
                    : new NameProtectionText.ProtectedSequence(
                        NameProtectionText.StyledResult.readCodepoints(obj3), NameProtectionText.StyledResult.readStyles(obj3)
                    );
            } finally {
                process197(obj);
            }

            return (FormattedCharSequence)obj4;
        } else {
            return formattedCharSequence;
        }
    }

    public static FormattedText protect(FormattedText formattedText, NameProtectionText.Snapshot snapshot) {
        return protect(formattedText, snapshot, false);
    }

    public static FormattedText protect(FormattedText formattedText, NameProtectionText.Snapshot snapshot, boolean flag) {
        if (formattedText != null && (snapshot != null && !snapshot.isEmpty() || flag)) {
            Component obj = resolveComponent4(formattedText, snapshot == null ? NameProtectionText.Snapshot.snapshot1 : snapshot, flag);
            return obj == null ? formattedText : obj;
        } else {
            return formattedText;
        }
    }

    public static Component protect(Component component, NameProtectionText.Snapshot snapshot) {
        return protect(component, snapshot, false);
    }

    public static Component protect(Component component, NameProtectionText.Snapshot snapshot, boolean flag) {
        if (component != null && (snapshot != null && !snapshot.isEmpty() || flag)) {
            Component obj = resolveComponent4(component, snapshot == null ? NameProtectionText.Snapshot.snapshot1 : snapshot, flag);
            return obj == null ? component : obj;
        } else {
            return component;
        }
    }

    private static Component resolveComponent4(FormattedText formattedText, NameProtectionText.Snapshot snapshot, boolean flag) {
        NameProtectionText.Scratch obj = resolveScratch();

        Object obj4;
        try {
            boolean[] obj2 = new boolean[]{false};
            formattedText.visit(makeStyledContentConsumer2(obj2, snapshot, flag, obj), Style.EMPTY);
            if (!obj2[0] || obj.count791 == 0) {
                return null;
            }

            NameProtectionText.StyledResult obj3 = resolveStyledResult(obj, snapshot, flag);
            if (obj3 != null) {
                return resolveMutableComponent(NameProtectionText.StyledResult.readCodepoints(obj3), NameProtectionText.StyledResult.readStyles(obj3));
            }

            obj4 = null;
        } finally {
            process197(obj);
        }

        return (Component)obj4;
    }

    private static String formatText12(String str, NameProtectionText.Scratch scratch, NameProtectionText.Snapshot snapshot, boolean flag) {
        int obj = scratch.count791;
        int[] ints = scratch.countArray37;
        int[] ints2 = scratch.countArray38;
        int[] ints3 = scratch.countArray39;
        boolean[] flags = scratch.enabledArray6;
        int[] ints4 = snapshot.countArray41;
        StringBuilder sb = null;
        int i = 0;
        int i2 = 0;

        while (i2 < obj) {
            if (flag) {
                long obj2 = computeKey9(ints, obj, i2);
                if (obj2 >= 0L) {
                    int obj5 = (int)(obj2 >>> 32);
                    int i3 = (int)obj2;
                    if (!check141(ints, obj5, i3, countArray46)) {
                        if (sb == null) {
                            sb = new StringBuilder(str.length() + 16);
                        }

                        sb.append(str, i, ints2[obj5]);
                        sb.append("1337");
                        i = ints3[i3 - 1];
                    }

                    i2 = i3;
                    continue;
                }
            }

            if (!snapshot.isEmpty() && ints4.length > 0 && check147(ints, obj, i2, ints4)) {
                int obj3 = i2 + ints4.length;
                boolean flag2 = i2 == 0 || !check145(ints[i2 - 1]) || flags[i2];
                boolean flag3 = obj3 == obj || !check145(ints[obj3]) || flags[obj3];
                if (flag2 && flag3) {
                    i2 = obj3;
                    continue;
                }
            }

            int obj4 = snapshot.isEmpty() ? 0 : computeIndex97(ints, flags, obj, i2, snapshot);
            if (obj4 > 0) {
                if (sb == null) {
                    sb = new StringBuilder(str.length() + 16);
                }

                sb.append(str, i, ints2[i2]);
                sb.append(snapshot.label357);
                i = ints3[i2 + obj4 - 1];
                i2 += obj4;
            } else {
                i2++;
            }
        }

        if (sb == null) {
            return str;
        }

        sb.append(str, i, str.length());
        return sb.toString();
    }

    private static NameProtectionText.StyledResult resolveStyledResult(NameProtectionText.Scratch scratch, NameProtectionText.Snapshot snapshot, boolean flag) {
        int obj = scratch.count791;
        int[] ints = scratch.countArray37;
        Style[] styleArr = scratch.styleArray2;
        int[] ints2 = snapshot.countArray40;
        int[] ints3 = snapshot.countArray41;
        int[] ints4 = null;
        Style[] styleArr2 = null;
        int i = 0;
        int i2 = 0;
        int i3 = 0;

        while (i3 < obj) {
            if (flag) {
                long obj2 = computeKey9(ints, obj, i3);
                if (obj2 >= 0L) {
                    int obj14 = (int)(obj2 >>> 32);
                    int i7 = (int)obj2;
                    if (!check141(ints, obj14, i7, countArray46)) {
                        int obj15 = i7 - obj14;
                        if (ints4 == null) {
                            int obj5 = Math.max(obj + countArray46.length, 16);
                            ints4 = new int[obj5];
                            styleArr2 = new Style[obj5];
                        }

                        int obj16 = obj14 - i2;
                        int i4 = i + obj16 + countArray46.length;
                        if (i4 > ints4.length) {
                            int obj6 = Math.max(i4, ints4.length * 2);
                            ints4 = Arrays.copyOf(ints4, obj6);
                            styleArr2 = Arrays.copyOf(styleArr2, obj6);
                        }

                        if (obj16 > 0) {
                            System.arraycopy(ints, i2, ints4, i, obj16);
                            System.arraycopy(styleArr, i2, styleArr2, i, obj16);
                            i += obj16;
                        }

                        for (int i8 = 0; i8 < countArray46.length; i8++) {
                            int obj7 = obj14 + Math.min(obj15 - 1, i8 * obj15 / countArray46.length);
                            ints4[i] = countArray46[i8];
                            styleArr2[i] = styleArr[obj7];
                            i++;
                        }

                        i2 = i7;
                    }

                    i3 = i7;
                    continue;
                }
            }

            if (!snapshot.isEmpty() && ints3.length > 0 && check147(ints, obj, i3, ints3)) {
                int obj8 = i3 + ints3.length;
                boolean flag2 = i3 == 0 || !check145(ints[i3 - 1]) || !Objects.equals(styleArr[i3 - 1], styleArr[i3]);
                boolean flag3 = obj8 == obj || !check145(ints[obj8]) || !Objects.equals(styleArr[obj8 - 1], styleArr[obj8]);
                if (flag2 && flag3) {
                    i3 = obj8;
                    continue;
                }
            }

            int obj9 = snapshot.isEmpty() ? 0 : computeIndex98(ints, styleArr, obj, i3, snapshot);
            if (obj9 <= 0) {
                i3++;
            } else {
                if (ints4 == null) {
                    int obj11 = Math.max(obj + ints2.length, 16);
                    ints4 = new int[obj11];
                    styleArr2 = new Style[obj11];
                }

                int obj12 = i3 - i2;
                int i5 = i + obj12 + ints2.length;
                if (i5 > ints4.length) {
                    int obj3 = Math.max(i5, ints4.length * 2);
                    ints4 = Arrays.copyOf(ints4, obj3);
                    styleArr2 = Arrays.copyOf(styleArr2, obj3);
                }

                if (obj12 > 0) {
                    System.arraycopy(ints, i2, ints4, i, obj12);
                    System.arraycopy(styleArr, i2, styleArr2, i, obj12);
                    i += obj12;
                }

                for (int i6 = 0; i6 < ints2.length; i6++) {
                    int obj4 = i3 + Math.min(obj9 - 1, i6 * obj9 / ints2.length);
                    ints4[i] = ints2[i6];
                    styleArr2[i] = styleArr[obj4];
                    i++;
                }

                i3 += obj9;
                i2 = i3;
            }
        }

        if (ints4 == null) {
            return null;
        }

        int obj10 = obj - i2;
        if (obj10 > 0) {
            int obj13 = i + obj10;
            if (obj13 > ints4.length) {
                ints4 = Arrays.copyOf(ints4, obj13);
                styleArr2 = Arrays.copyOf(styleArr2, obj13);
            }

            System.arraycopy(ints, i2, ints4, i, obj10);
            System.arraycopy(styleArr, i2, styleArr2, i, obj10);
            i += obj10;
        }

        return new NameProtectionText.StyledResult(Arrays.copyOf(ints4, i), Arrays.copyOf(styleArr2, i));
    }

    private static long computeKey9(int[] ints, int i, int i2) {
        int obj = computeIndex99(ints[i2]);
        int i3;
        if (obj == 1072) {
            if (check147(ints, i, i2, countArray43)) {
                i3 = countArray43.length;
            } else {
                if (!check147(ints, i, i2, countArray44)) {
                    return -1L;
                }

                i3 = countArray44.length;
            }
        } else {
            if (obj != 97) {
                return -1L;
            }

            if (!check147(ints, i, i2, countArray45)) {
                return -1L;
            }

            i3 = countArray45.length;
        }

        if (i2 > 0 && Character.isLetterOrDigit(ints[i2 - 1])) {
            return -1L;
        }

        int obj2 = i2 + i3;

        while (obj2 < i && check142(ints[obj2])) {
            obj2++;
        }

        int obj3 = obj2;

        while (obj2 < i && check143(ints[obj2])) {
            obj2++;
        }

        int obj4 = obj2 - obj3;
        if (obj4 >= 1 && obj4 <= 5) {
            return obj2 < i && Character.isLetterOrDigit(ints[obj2]) ? -1L : (long)obj3 << 32 | obj2 & 4294967295L;
        } else {
            return -1L;
        }
    }

    private static boolean check142(int i) {
        return Character.isWhitespace(i) || i == 45 || i == 8211 || i == 8212 || i == 35 || i == 8470 || i == 58;
    }

    private static boolean check143(int i) {
        return i >= 48 && i <= 57;
    }

    private static boolean check141(int[] ints, int i, int i2, int[] ints2) {
        if (i2 - i != ints2.length) {
            return false;
        }

        for (int i3 = 0; i3 < ints2.length; i3++) {
            if (ints[i + i3] != ints2[i3]) {
                return false;
            }
        }

        return true;
    }

    private static boolean check140(int i, NameProtectionText.Snapshot snapshot, boolean flag) {
        if (snapshot != null && snapshot.canStartTarget(i)) {
            return true;
        }

        if (!flag) {
            return false;
        }

        int obj = computeIndex99(i);
        return obj == 97 || obj == 1072;
    }

    private static int computeIndex97(int[] ints, boolean[] flags, int i, int i2, NameProtectionText.Snapshot snapshot) {
        if (!snapshot.canStartTarget(ints[i2])) {
            return 0;
        }

        for (int[] ints2 : snapshot.countArray42) {
            int obj = i2 + ints2.length;
            if (obj <= i && check147(ints, i, i2, ints2)) {
                boolean obj2 = check144(flags, i2, obj);
                if ((i2 == 0 || !check145(ints[i2 - 1]) || obj2 && flags[i2] && (i2 < 2 || !flags[i2 - 1]))
                    && (obj == i || !check145(ints[obj]) || obj2 && flags[obj])) {
                    return ints2.length;
                }
            }
        }

        return 0;
    }

    private static int computeIndex98(int[] ints, Style[] styleArr, int i, int i2, NameProtectionText.Snapshot snapshot) {
        if (!snapshot.canStartTarget(ints[i2])) {
            return 0;
        }

        for (int[] ints2 : snapshot.countArray42) {
            int obj = i2 + ints2.length;
            if (obj <= i && check147(ints, i, i2, ints2)) {
                boolean obj2 = check146(styleArr, i2, obj);
                if ((
                        i2 == 0
                            || !check145(ints[i2 - 1])
                            || obj2 && !Objects.equals(styleArr[i2 - 1], styleArr[i2]) && (i2 < 2 || Objects.equals(styleArr[i2 - 2], styleArr[i2 - 1]))
                    )
                    && (obj == i || !check145(ints[obj]) || obj2 && !Objects.equals(styleArr[obj - 1], styleArr[obj]))) {
                    return ints2.length;
                }
            }
        }

        return 0;
    }

    private static boolean check144(boolean[] flags, int i, int i2) {
        for (int i3 = i + 1; i3 < i2; i3++) {
            if (flags[i3]) {
                return false;
            }
        }

        return true;
    }

    private static boolean check146(Style[] styleArr, int i, int i2) {
        Style obj = styleArr[i];

        for (int i3 = i + 1; i3 < i2; i3++) {
            if (!Objects.equals(obj, styleArr[i3])) {
                return false;
            }
        }

        return true;
    }

    private static boolean check147(int[] ints, int i, int i2, int[] ints2) {
        if (i2 + ints2.length > i) {
            return false;
        }

        for (int i3 = 0; i3 < ints2.length; i3++) {
            if (computeIndex99(ints[i2 + i3]) != ints2[i3]) {
                return false;
            }
        }

        return true;
    }

    private static boolean check148(String str, NameProtectionText.Snapshot snapshot, boolean flag) {
        int obj = str.length();

        for (int i = 0; i < obj; i++) {
            char obj2 = str.charAt(i);
            if (Character.isHighSurrogate(obj2) && i + 1 < obj) {
                if (snapshot != null && snapshot.enabled246) {
                    return true;
                }

                i++;
            } else if (check140(obj2, snapshot, flag)) {
                return true;
            }
        }

        return false;
    }

    private static MutableComponent resolveMutableComponent(int[] ints, Style[] styleArr) {
        MutableComponent obj = Component.empty();
        if (ints.length == 0) {
            return obj;
        }

        StringBuilder stringBuilder = new StringBuilder(ints.length);
        Style style = styleArr[0];

        for (int i = 0; i < ints.length; i++) {
            Style obj2 = styleArr[i];
            if (!Objects.equals(style, obj2)) {
                obj.append(Component.literal(stringBuilder.toString()).setStyle(style));
                stringBuilder.setLength(0);
                style = obj2;
            }

            stringBuilder.appendCodePoint(ints[i]);
        }

        if (!stringBuilder.isEmpty()) {
            obj.append(Component.literal(stringBuilder.toString()).setStyle(style));
        }

        return obj;
    }

    private static boolean check145(int i) {
        return i >= 97 && i <= 122 || i >= 65 && i <= 90 || i >= 48 && i <= 57 || i == 95;
    }

    private static int computeIndex99(int i) {
        if (i >= 65 && i <= 90) {
            return i + 32;
        } else {
            return i < 128 ? i : Character.toLowerCase(i);
        }
    }

    private static int[] computeIndex100(String str) {
        int obj = str.codePointCount(0, str.length());
        int[] ints = new int[obj];
        int i = 0;
        int i2 = 0;

        while (i < obj) {
            int obj2 = str.codePointAt(i2);
            ints[i] = obj2;
            i2 += Character.charCount(obj2);
            i++;
        }

        return ints;
    }

    private static int[] computeIndex101(int[] ints) {
        int[] obj = new int[ints.length];

        for (int i = 0; i < ints.length; i++) {
            obj[i] = computeIndex99(ints[i]);
        }

        return obj;
    }

    private static NameProtectionText.Scratch resolveScratch() {
        NameProtectionText.Scratch obj = (NameProtectionText.Scratch)threadLocal4.get();
        if (obj.enabled245) {
            return new NameProtectionText.Scratch();
        }

        obj.enabled245 = true;
        obj.count791 = 0;
        return obj;
    }

    private static void process197(NameProtectionText.Scratch scratch) {
        if (scratch == threadLocal4.get()) {
            Arrays.fill(scratch.styleArray2, 0, scratch.count791, null);
            scratch.count791 = 0;
            scratch.enabled245 = false;
        }
    }

    private static Optional lmb_replaceFormattedText_0(
        boolean[] flags, NameProtectionText.Snapshot snapshot, boolean flag, NameProtectionText.Scratch scratch, Style style, String str
    ) {
        Style obj = style == null ? Style.EMPTY : style;
        StringDecomposer.iterateFormatted(str, obj, makeFormattedCharSink3(flags, snapshot, flag, scratch));
        return Optional.empty();
    }

    private static boolean lmb_replaceFormattedText_1(
        boolean[] flags, NameProtectionText.Snapshot snapshot, boolean flag, NameProtectionText.Scratch scratch, int i, Style style, int i2
    ) {
        if (!flags[0] && check140(i2, snapshot, flag)) {
            flags[0] = true;
        }

        scratch.addStyled(i2, style == null ? Style.EMPTY : style);
        return true;
    }

    private static boolean lmb_protect_0(
        boolean[] flags, NameProtectionText.Snapshot snapshot, boolean flag, NameProtectionText.Scratch scratch, int i, Style style, int i2
    ) {
        if (!flags[0] && check140(i2, snapshot, flag)) {
            flags[0] = true;
        }

        scratch.addStyled(i2, style == null ? Style.EMPTY : style);
        return true;
    }

    private static Supplier<NameProtectionText.Scratch> resolveSupplier103() {
        return NameProtectionText.SupplierHandler3.INSTANCE;
    }

    public static FormattedCharSink makeFormattedCharSink2(boolean[] flags, NameProtectionText.Snapshot snapshot, boolean flag, NameProtectionText.Scratch scratch) {
        return new NameProtectionText.FormattedCharSinkHandler(flags, snapshot, flag, scratch);
    }

    public static StyledContentConsumer makeStyledContentConsumer2(boolean[] flags, NameProtectionText.Snapshot snapshot, boolean flag, NameProtectionText.Scratch scratch) {
        return new NameProtectionText.StyledContentConsumerHandler(flags, snapshot, flag, scratch);
    }

    public static FormattedCharSink makeFormattedCharSink3(boolean[] flags, NameProtectionText.Snapshot snapshot, boolean flag, NameProtectionText.Scratch scratch) {
        return new NameProtectionText.FormattedCharSinkHandler2(flags, snapshot, flag, scratch);
    }

    public static int[] readValue693(String str) {
        return computeIndex100(str);
    }

    public static int[] readValue695(int[] ints) {
        return computeIndex101(ints);
    }

    public static int readValue704(int i) {
        return computeIndex99(i);
    }

    public static boolean readValue708(
        boolean[] flags, NameProtectionText.Snapshot snapshot, boolean flag, NameProtectionText.Scratch scratch, int i, Style style, int i2
    ) {
        return lmb_protect_0(flags, snapshot, flag, scratch, i, style, i2);
    }

    public static Optional readValue709(
        boolean[] flags, NameProtectionText.Snapshot snapshot, boolean flag, NameProtectionText.Scratch scratch, Style style, String str
    ) {
        return lmb_replaceFormattedText_0(flags, snapshot, flag, scratch, style, str);
    }

    public static boolean readValue710(
        boolean[] flags, NameProtectionText.Snapshot snapshot, boolean flag, NameProtectionText.Scratch scratch, int i, Style style, int i2
    ) {
        return lmb_replaceFormattedText_1(flags, snapshot, flag, scratch, i, style, i2);
    }

    static {
        int[] obj = computeIndex101(computeIndex100("анархия"));
        countArray43 = obj;
        int[] ints = computeIndex101(computeIndex100("анархии"));
        countArray44 = ints;
        int[] ints2 = computeIndex101(computeIndex100("anarchy"));
        countArray45 = ints2;
        int[] ints3 = computeIndex100("1337");
        countArray46 = ints3;
        ThreadLocal threadLocal = ThreadLocal.withInitial(resolveSupplier103());
        threadLocal4 = threadLocal;
    }

    public static final class ProtectedSequence implements FormattedCharSequence {
        private final int[] countArray36;
        private final Style[] styleArray;

        public ProtectedSequence(int[] ints, Style[] styleArr) {
            this.countArray36 = ints;
            this.styleArray = styleArr;
        }

        @Override
        public boolean accept(FormattedCharSink formattedCharSink) {
            int obj = 0;

            for (int i = 0; i < this.countArray36.length; i++) {
                int obj2 = this.countArray36[i];
                if (!formattedCharSink.accept(obj, this.styleArray[i], obj2)) {
                    return false;
                }

                obj += Character.charCount(obj2);
            }

            return true;
        }
    }

    public static final class FormattedCharSinkHandler implements FormattedCharSink {
        private final boolean[] capture0;
        private final NameProtectionText.Snapshot capture1;
        private final boolean capture2;
        private final NameProtectionText.Scratch capture3;

        public FormattedCharSinkHandler(boolean[] flags, NameProtectionText.Snapshot snapshot, boolean flag, NameProtectionText.Scratch scratch) {
            this.capture0 = flags;
            this.capture1 = snapshot;
            this.capture2 = flag;
            this.capture3 = scratch;
        }

        @Override
        public boolean accept(int i, Style style, int i2) {
            return NameProtectionText.readValue708(this.capture0, this.capture1, this.capture2, this.capture3, i, style, i2);
        }
    }

    public static final class StyledContentConsumerHandler implements StyledContentConsumer {
        private final boolean[] capture0;
        private final NameProtectionText.Snapshot capture1;
        private final boolean capture2;
        private final NameProtectionText.Scratch capture3;

        public StyledContentConsumerHandler(boolean[] flags, NameProtectionText.Snapshot snapshot, boolean flag, NameProtectionText.Scratch scratch) {
            this.capture0 = flags;
            this.capture1 = snapshot;
            this.capture2 = flag;
            this.capture3 = scratch;
        }

        @Override
        public Optional accept(Style style, String str) {
            return NameProtectionText.readValue709(this.capture0, this.capture1, this.capture2, this.capture3, style, str);
        }
    }

    public static final class FormattedCharSinkHandler2 implements FormattedCharSink {
        private final boolean[] capture0;
        private final NameProtectionText.Snapshot capture1;
        private final boolean capture2;
        private final NameProtectionText.Scratch capture3;

        public FormattedCharSinkHandler2(boolean[] flags, NameProtectionText.Snapshot snapshot, boolean flag, NameProtectionText.Scratch scratch) {
            this.capture0 = flags;
            this.capture1 = snapshot;
            this.capture2 = flag;
            this.capture3 = scratch;
        }

        @Override
        public boolean accept(int i, Style style, int i2) {
            return NameProtectionText.readValue710(this.capture0, this.capture1, this.capture2, this.capture3, i, style, i2);
        }
    }

    public static final class SupplierHandler3 implements Supplier {
        public static final NameProtectionText.SupplierHandler3 INSTANCE = new NameProtectionText.SupplierHandler3();

        @Override
        public Object get() {
            return new NameProtectionText.Scratch();
        }
    }

    public static final class Scratch {
        public boolean enabled245;
        public int count791;
        public int[] countArray37 = new int[128];
        public int[] countArray38 = new int[128];
        public int[] countArray39 = new int[128];
        public boolean[] enabledArray6 = new boolean[128];
        public Style[] styleArray2 = new Style[128];

        private void process198(int i) {
            int obj = Math.max(i, this.countArray37.length * 2);
            this.countArray37 = Arrays.copyOf(this.countArray37, obj);
            this.countArray38 = Arrays.copyOf(this.countArray38, obj);
            this.countArray39 = Arrays.copyOf(this.countArray39, obj);
            this.enabledArray6 = Arrays.copyOf(this.enabledArray6, obj);
            this.styleArray2 = Arrays.copyOf(this.styleArray2, obj);
        }

        public void addString(int i, int i2, int i3, boolean flag) {
            if (this.count791 == this.countArray37.length) {
                this.process198(this.count791 + 1);
            }

            this.countArray37[this.count791] = i;
            this.countArray38[this.count791] = i2;
            this.countArray39[this.count791] = i3;
            this.enabledArray6[this.count791] = flag;
            this.count791++;
        }

        public void addStyled(int i, Style style) {
            if (this.count791 == this.countArray37.length) {
                this.process198(this.count791 + 1);
            }

            this.countArray37[this.count791] = i;
            this.styleArray2[this.count791] = style;
            this.count791++;
        }
    }

    public static final class Snapshot {
        public static final NameProtectionText.Snapshot snapshot1;
        public final String label357;
        public final int[] countArray40;
        public final int[] countArray41;
        public final int[][] countArray42;
        public final boolean[] enabledArray7;
        public final boolean enabled246;

        public Snapshot(String str, Collection col) {
            this.label357 = str != null && !str.isBlank() ? str : "Veylance.fun";
            this.countArray40 = NameProtectionText.readValue693(this.label357);
            this.countArray41 = NameProtectionText.readValue695(this.countArray40);
            LinkedHashMap linkedHashMap = new LinkedHashMap();
            if (col != null) {
                for (String str2 : (Iterable<String>)(Object)(col)) {
                    if (str2 != null) {
                        String obj = str2.strip();
                        if (!obj.isEmpty() && !obj.equalsIgnoreCase(this.label357)) {
                            String obj2 = obj.toLowerCase(Locale.ROOT);
                            linkedHashMap.putIfAbsent(obj2, NameProtectionText.readValue695(NameProtectionText.readValue693(obj)));
                        }
                    }
                }
            }

            ArrayList obj4 = new ArrayList(linkedHashMap.values());
            obj4.sort(Comparator.comparingInt(NameProtectionText.Snapshot.ToIntFunctionHandler2.INSTANCE).reversed());
            this.countArray42 = (int[][])obj4.toArray((java.util.function.IntFunction<int[][]>)NameProtectionText.Snapshot.IntFunctionHandler.INSTANCE);
            boolean[] flags = new boolean[128];
            boolean flag = false;

            for (int[] ints : this.countArray42) {
                if (ints.length != 0) {
                    int obj3 = ints[0];
                    if (obj3 >= 0 && obj3 < 128) {
                        flags[obj3] = true;
                    } else {
                        flag = true;
                    }
                }
            }

            this.enabledArray7 = flags;
            this.enabled246 = flag;
        }

        public boolean isEmpty() {
            return this.countArray42.length == 0;
        }

        public boolean canStartTarget(int i) {
            int obj = NameProtectionText.readValue704(i);
            return obj >= 0 && obj < 128 ? this.enabledArray7[obj] : this.enabled246;
        }

        private static int[][] lmb_new_1(int i) {
            return new int[i][];
        }

        private static int lmb_new_0(int[] ints) {
            return ints.length;
        }

        public static int readValue1192(int[] ints) {
            return lmb_new_0(ints);
        }

        public static int[][] readValue1193(int i) {
            return lmb_new_1(i);
        }

        static {
            List obj = List.of();
            NameProtectionText.Snapshot snapshot = new NameProtectionText.Snapshot("Veylance.fun", obj);
            snapshot1 = snapshot;
        }

        public static final class ToIntFunctionHandler2 implements ToIntFunction {
            public static final NameProtectionText.Snapshot.ToIntFunctionHandler2 INSTANCE = new NameProtectionText.Snapshot.ToIntFunctionHandler2();

            @Override
            public int applyAsInt(Object obj) {
                return NameProtectionText.Snapshot.readValue1192((int[])obj);
            }
        }

        public static final class IntFunctionHandler implements IntFunction {
            public static final NameProtectionText.Snapshot.IntFunctionHandler INSTANCE = new NameProtectionText.Snapshot.IntFunctionHandler();

            @Override
            public Object apply(int i) {
                return NameProtectionText.Snapshot.readValue1193(i);
            }
        }
    }

    public record StyledResult(int[] codepoints, Style[] styles) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, NameProtectionText.StyledResult.class, "codepoints;styles", "1:codepoints\n1:styles");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, NameProtectionText.StyledResult.class, "codepoints;styles", "1:codepoints\n1:styles");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, NameProtectionText.StyledResult.class, "codepoints;styles", "1:codepoints\n1:styles");
        }

        public static int[] readCodepoints(NameProtectionText.StyledResult styledResult) {
            return styledResult.codepoints;
        }

        public static Style[] readStyles(NameProtectionText.StyledResult styledResult) {
            return styledResult.styles;
        }
    }
}
