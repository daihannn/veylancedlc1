package ru.veylance.client.util;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;

public record WardenTimerLabel(int seconds, boolean opened, int closing_seconds) {
    private static final Pattern clock_time;
    private static final Pattern duration_time;

    public static WardenTimerLabel read(List var0_arg) {
        Object obj = var0_arg;
        boolean flag = false;
        boolean flag2 = false;
        int i = -1;
        int i2 = -1;

        for (Object obj3 : (List)obj) {
            String obj4 = ChatFormatting.stripFormatting((String)obj3);
            if (obj4 != null) {
                Locale root = Locale.ROOT;
                String str = obj4.toLowerCase(root);
                boolean flag3;
                if (!str.contains("сундук открыт") && !str.contains("закроется")) {
                    flag3 = false;
                } else {
                    flag3 = true;
                }

                boolean obj2 = flag2 | flag3;
                flag = obj2;
                flag2 = obj2;
                if (!str.contains("испытани")) {
                    int obj5 = calcNum61(obj4);
                    if (str.contains("закроется")) {
                        i2 = obj5;
                    } else if (i < 0) {
                        i = obj5;
                    }
                }
            }
        }

        WardenTimerLabel obj6;
        if (i < 0 && !flag2) {
            obj6 = null;
        } else {
            obj6 = new WardenTimerLabel(i, flag, i2);
        }

        return (WardenTimerLabel)(obj6);
        }

    @Override
    public final String toString() {
        Object instance = this;
        return (String)(buildText5((WardenTimerLabel)instance));
        }

    @Override
    public final int hashCode() {
        Object instance = this;
        return calcNum215((WardenTimerLabel)instance);
        }

    @Override
    public final boolean equals(Object obj) {
        return equalsImpl(this, obj);
    }

    public int seconds() {
        return secondsImpl(this);
    }

    public boolean opened() {
        return openedImpl(this);
    }

    public int closing_seconds() {
        return closing_secondsImpl(this);
    }

    private static String buildText5(WardenTimerLabel wardenTimerLabel) {
        return RecordSupport.toString(wardenTimerLabel, WardenTimerLabel.class, "seconds;opened;closing_seconds", "1:seconds\n1:opened\n1:closing_seconds");
    }

    private static int calcNum215(WardenTimerLabel wardenTimerLabel) {
        return RecordSupport.hashCode(wardenTimerLabel, WardenTimerLabel.class, "seconds;opened;closing_seconds", "1:seconds\n1:opened\n1:closing_seconds");
    }

    private static boolean evalCheck465(WardenTimerLabel wardenTimerLabel, Object obj) {
        return RecordSupport.equals(wardenTimerLabel, obj, WardenTimerLabel.class, "seconds;opened;closing_seconds", "1:seconds\n1:opened\n1:closing_seconds");
    }

    public static int closing_secondsImpl(Object instance) {
        return ((WardenTimerLabel)instance).closing_seconds;
    }

    public static boolean equalsImpl(Object instance, Object obj) {
        return evalCheck465((WardenTimerLabel)instance, obj);
    }

    public static boolean openedImpl(Object instance) {
        return ((WardenTimerLabel)instance).opened;
    }

    public static int secondsImpl(Object instance) {
        return ((WardenTimerLabel)instance).seconds;
    }

    public static int calcNum61(Object obj) {
        Matcher obj2 = clock_time.matcher((CharSequence)obj);
        if (obj2.find()) {
            int obj3 = Integer.parseInt(obj2.group(1));
            int i = Integer.parseInt(obj2.group(2));
            int i2;
            if (i < 60) {
                i2 = calcNum135(obj3, i);
            } else {
                i2 = -1;
            }

            return i2;
        } else {
            Matcher obj4 = duration_time.matcher((CharSequence)obj);
            boolean flag = obj4.find();
            int i4;
            if (flag) {
                String obj5 = obj4.group(1);
                int i3;
                if (obj5 == null) {
                    i3 = 0;
                } else {
                    i3 = Integer.parseInt(obj4.group(1));
                }

                int obj6 = Integer.parseInt(obj4.group(2));
                i4 = calcNum135(i3, obj6);
            } else {
                i4 = -1;
            }

            return i4;
        }

    }

    public static int calcNum135(int i, int i2) {
        long obj = i * 60L;
        long l = i2;
        long l2 = obj + l;
        int i3 = Long.compare(l2, 2147483L);
        int i4;
        if (i3 <= 0) {
            i4 = (int)l2;
        } else {
            i4 = -1;
        }

        return i4;
    }

    static {
        Pattern clock_time2 = Pattern.compile("(?<![0-9])([0-9]{1,5})\\s*:\\s*([0-9]{1,2})(?![0-9])");
        clock_time = clock_time2;
        Pattern duration_time2 = Pattern.compile(
            "(?iu)(?<![0-9])(?:([0-9]{1,5})\\s*мин(?:ут[а-я]*)?\\s*)?([0-9]{1,5})\\s*(?:сек(?:унд[а-я]*)?|s)(?![\\p{L}\\p{N}_])"
        );
        duration_time = duration_time2;
    }
}
