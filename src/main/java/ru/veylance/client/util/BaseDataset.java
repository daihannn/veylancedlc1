package ru.veylance.client.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.Reader;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class BaseDataset {
    public static final int count851 = -1;
    public static final int count852 = 99999;
    public static final int count853 = 200000;
    public static final int count854 = 64;
    public static final int count855 = 32;
    public static final int count856 = 32;
    public static final int count857 = 2048;
    public static final int count858 = 30000000;
    public static final int count859 = -2048;
    public static final int count860 = 2048;
    private static final Object state342;
    private static final Object state343;
    private static final Object state344;
    public static final Comparator comparator6;

    private BaseDataset() {
    }

    public static BaseDataset.Result parse(Reader reader_arg) {
        Object reader = reader_arg;
        JsonElement obj = JsonParser.parseReader((Reader)reader);
        if (!obj.isJsonArray()) {
            throw Exceptions.rethrow(new JsonParseException("the top level is not an array"));
        }

        JsonArray asJsonArray = obj.getAsJsonArray();
        if (asJsonArray.size() > 200000) {
            String obj2 = (asJsonArray.size() + " entries, more than 200000");
            throw Exceptions.rethrow(new JsonParseException(obj2));
        }

        int obj3 = asJsonArray.size();
        ArrayList list = new ArrayList(obj3);
        int i = 0;

        for (Object obj4 : asJsonArray) {
            JsonElement obj5 = (JsonElement)obj4;
            boolean jsonObject = obj5.isJsonObject();
            Object obj6;
            if (jsonObject) {
                obj6 = baseImpl(obj5.getAsJsonObject());
            } else {
                obj6 = null;
            }

            if (obj6 == null) {
                i++;
            } else {
                list.add(obj6);
            }
        }

        Comparator obj7 = comparator6;
        list.sort(obj7);
        List list2 = List.copyOf(list);
        return (BaseDataset.Result)(new BaseDataset.Result(list2, i));

        }

    public static BaseDataset.Base base(JsonObject jsonObject) {
        return (BaseDataset.Base)baseImpl(jsonObject);
    }

    public static List resolveList22(String str) {
        return (List)resolveObject518(str);
    }

    public static Integer parseAnarchy(String text) {
        return (Integer)parseAnarchyImpl(text);
    }

    public static List resolveList23(List var0_arg, String var1_arg, String var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        String str;
        if (obj2 == null) {
            str = "";
        } else {
            String obj4 = ((String)obj2).strip();
            Locale root = Locale.ROOT;
            str = obj4.toLowerCase(root);
        }

        Object parseAnarchyResult = parseAnarchyImpl(obj3);
        if (str.isEmpty() && parseAnarchyResult == null) {
            return (List)(obj);
        }

        ArrayList obj5 = new ArrayList();

        for (Object obj6 : (List)obj) {
            BaseDataset.Base obj7 = (BaseDataset.Base)obj6;
            if (parseAnarchyResult != null) {
                int anarchyResult = BaseDataset.Base.anarchyImpl(obj7);
                int i = (Integer)parseAnarchyResult;
                if (anarchyResult != i) {
                    continue;
                }
            }

            if (str.isEmpty() || ((String)BaseDataset.Base.searchKeyImpl(obj7)).contains(str)) {
                obj5.add(obj7);
            }
        }

        return (List)(obj5);
        }

    public static List at(List var0_arg, int i, String var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var2_arg;
        int i2 = i;
        Object obj3 = obj2;
        ArrayList list = new ArrayList();
        if (i != -1 && obj2 != null) {
            for (Object obj4 : (List)obj) {
                BaseDataset.Base obj5 = (BaseDataset.Base)obj4;
                if (BaseDataset.Base.anarchyImpl(obj5) == i2 && ((String)BaseDataset.Base.worldImpl(obj5)).equals(obj3)) {
                    list.add(obj5);
                }
            }

            return (List)(list);
        } else {
            return (List)(list);
        }
        }

    public static List order(List var0_arg, int i, String var2_arg, double d, double d2, double d3) {
        Object obj = var0_arg;
        Object obj2 = var2_arg;
        int i2 = i;
        Object obj3 = obj2;
        if (i == -1) {
            return (List)(obj);
        }

        ArrayList obj4 = new ArrayList();
        ArrayList list = new ArrayList();
        ArrayList list2 = new ArrayList();

        for (Object obj5 : (List)obj) {
            BaseDataset.Base obj6 = (BaseDataset.Base)obj5;
            if (BaseDataset.Base.anarchyImpl(obj6) != i2) {
                list2.add(obj6);
            } else if (((String)BaseDataset.Base.worldImpl(obj6)).equals(obj3)) {
                obj4.add(obj6);
            } else {
                list.add(obj6);
            }
        }

        Comparator obj7 = Comparator.comparingDouble(resolveToDoubleFunction18(d, d2, d3));
        obj4.sort(obj7);
        int i3 = ((List)obj).size();
        ArrayList list3 = new ArrayList(i3);
        list3.addAll(obj4);
        list3.addAll(list);
        list3.addAll(list2);
        return (List)(list3);
        }

    public static List nearest(List var0_arg, double d, double d2, double d3, double d4, int i, BaseDataset.Base var10_arg) {
        Object obj = var0_arg;
        Object obj2 = var10_arg;
        double d5 = d;
        double d6 = d2;
        double d7 = d3;
        Object obj3 = obj2;
        double d8 = d4 * d4;
        ArrayList list = new ArrayList();

        for (Object obj4 : (List)obj) {
            BaseDataset.Base obj5 = (BaseDataset.Base)obj4;
            if (obj5 != obj3) {
                double distanceSqrResult = BaseDataset.Base.distanceSqrImpl(obj5, d5, d6, d7);
                int i2 = distanceSqrResult != d8
                    ? (!Double.isNaN(distanceSqrResult) && !Double.isNaN(d8) ? Double.compare(distanceSqrResult, d8) : 1)
                    : 0;
                if (i2 > 0) {
                    continue;
                }
            }

            list.add(obj5);
        }

        Comparator obj6 = Comparator.comparingDouble(resolveToDoubleFunction32(d5, d6, d7));
        list.sort(obj6);
        if (list.size() <= i) {
            return (List)(list);
        }

        int obj7 = Math.max(0, i);
        List list2 = list.subList(0, obj7);
        ArrayList list3 = new ArrayList(list2);
        if (obj3 != null && list.contains(obj3) && !list3.contains(obj3)) {
            list3.add(obj3);
        }

        return (List)(list3);
        }

    public static String formatDistance(double distance) {
        int obj = distance != 1000.0 ? (!Double.isNaN(distance) && !Double.isNaN(1000.0) ? Double.compare(distance, 1000.0) : -1) : 0;
        String str;
        if (obj >= 0) {
            Locale root = Locale.ROOT;
            Object[] args = new Object[1];
            Double d = distance / 1000.0;
            args[0] = d;
            str = String.format(root, "%.1f км", args);
        } else {
            str = (Math.round(distance) + " м");
        }

        return (String)(str);
        }

    public static String worldLabel(String world_arg) {
        Object world = world_arg;
        Object obj = world;
        byte b = -1;
        int i = ((String)world).hashCode();
        switch (i) {
            case -1526768685:
                if (((String)world).equals("minecraft:the_nether")) {
                    b = 1;
                }
                break;
            case 1104210353:
                if (((String)world).equals("minecraft:overworld")) {
                    b = 0;
                }
                break;
            case 1731133248:
                if (((String)world).equals("minecraft:the_end")) {
                    b = 2;
                }
        }

        switch (b) {
            case 0:
                obj = "";
                break;
            case 1:
                obj = "Ад";
                break;
            case 2:
                obj = "Энд";
                break;
            default:
                if (((String)world).startsWith("minecraft:")) {
                    int obj2 = "minecraft:".length();
                    obj = ((String)world).substring(obj2);
                }
        }

        return (String)(obj);
        }

    private static double lmb_nearest_0(double d, double d2, double d3, BaseDataset.Base var6_arg) {
        Object obj = var6_arg;
        return BaseDataset.Base.distanceSqrImpl(obj, d, d2, d3);
        }

    private static double lmb_order_0(double d, double d2, double d3, BaseDataset.Base var6_arg) {
        Object obj = var6_arg;
        return BaseDataset.Base.distanceSqrImpl(obj, d, d2, d3);
        }

    private static int lmb_static_0(BaseDataset.Base var0_arg) {
        Object obj = var0_arg;
        int anarchyResult = BaseDataset.Base.anarchyImpl(obj);
        int i;
        if (anarchyResult == -1) {
            i = Integer.MAX_VALUE;
        } else {
            i = BaseDataset.Base.anarchyImpl(obj);
        }

        return i;
        }

    private static Predicate<String> resolvePredicate12(String str) {
        return makeReturn93(str);
    }

    private static ToDoubleFunction resolveToDoubleFunction18(double d, double d2, double d3) {
        return makeReturn94(d, d2, d3);
    }

    private static ToDoubleFunction resolveToDoubleFunction32(double d, double d2, double d3) {
        return makeReturn95(d, d2, d3);
    }

    private static ToIntFunction resolveToIntFunction7() {
        return ((ToIntFunction)((_p0) -> BaseDataset.readValue336((BaseDataset.Base)_p0)));
    }

    private static Function<BaseDataset.Base, String> resolveFunction25() {
        return ((Function)((_p0) -> ((BaseDataset.Base)_p0).nick()));
    }

    private static ToIntFunction resolveToIntFunction() {
        return ((ToIntFunction)((_p0) -> ((BaseDataset.Base)_p0).x()));
    }

    private static ToIntFunction resolveToIntFunction12() {
        return ((ToIntFunction)((_p0) -> ((BaseDataset.Base)_p0).z()));
    }

    private static ToIntFunction resolveToIntFunction11() {
        return ((ToIntFunction)((_p0) -> ((BaseDataset.Base)_p0).y()));
    }

    public static Object baseImpl(Object obj) {
        Object obj2 = resolveObject594(resolveObject596(obj, "nick"));
        Object obj3 = resolveObject596(obj, "world");
        Object obj4 = resolveObject473(obj, "x");
        Object obj5 = resolveObject473(obj, "y");
        Object obj6 = resolveObject473(obj, "z");
        Object obj7 = resolveObject473(obj, "anarchy");
        JsonElement jsonElement = ((JsonObject)obj).get("found");
        Object obj8;
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            obj8 = resolveObject596(obj, "found");
        } else {
            obj8 = "";
        }

        if (obj2 != null && obj3 != null && obj4 != null && obj5 != null && obj6 != null && obj7 != null && obj8 != null) {
            String obj9 = ((String)obj3).strip();
            if (!((Pattern)state343).matcher(obj9).matches()) {
                return null;
            }

            if (Math.abs((Integer)obj4) <= 30000000 && Math.abs((Integer)obj6) <= 30000000 && (Integer)obj5 >= -2048 && (Integer)obj5 <= 2048) {
                if ((Integer)obj7 != -1) {
                    if ((Integer)obj7 < 1) {
                        return null;
                    }

                    if ((Integer)obj7 > 99999) {
                        return null;
                    }
                }

                if (((String)obj8).length() > 2048) {
                    return null;
                }

                ArrayList obj10 = new ArrayList();
                JsonElement jsonElement2 = ((JsonObject)obj).get("players");
                if (jsonElement2 != null && !jsonElement2.isJsonNull()) {
                    if (!jsonElement2.isJsonArray()) {
                        return null;
                    }

                    for (Object obj11 : jsonElement2.getAsJsonArray()) {
                        JsonElement obj12 = (JsonElement)obj11;
                        if (obj10.size() == 64) {
                            break;
                        }

                        Object obj13;
                        if (obj12.isJsonPrimitive() && obj12.getAsJsonPrimitive().isString()) {
                            obj13 = resolveObject594(obj12.getAsString());
                        } else {
                            obj13 = null;
                        }

                        if (obj13 != null) {
                            Stream obj14 = obj10.stream();
                            Objects.requireNonNull(obj13);
                            Predicate pred = resolvePredicate12((String)obj13);
                            if (obj14.noneMatch(pred)) {
                                obj10.add(obj13);
                            }
                        }
                    }
                }

                Locale root = Locale.ROOT;
                String str = ((String)obj2).toLowerCase(root);
                StringBuilder stringBuilder = new StringBuilder(str);

                for (Object obj15 : obj10) {
                    String obj16 = (String)obj15;
                    StringBuilder sb = stringBuilder.append('\n');
                    Locale root2 = Locale.ROOT;
                    String str2 = obj16.toLowerCase(root2);
                    sb.append(str2);
                }

                int obj17 = (Integer)obj4;
                int i = (Integer)obj5;
                int i2 = (Integer)obj6;
                int i3 = (Integer)obj7;
                List list = List.copyOf(obj10);
                Object obj18 = resolveObject518(obj8);
                String str3 = stringBuilder.toString();
                return new BaseDataset.Base((String)obj2, obj9, obj17, i, i2, i3, list, (List<BaseDataset.Content>)obj18, str3);
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    public static Object parseAnarchyImpl(Object text) {
        if (text == null) {
            return null;
        }

        String obj = ((String)text).strip();
        if (obj.equals("-1")) {
            return -1;
        }

        Matcher obj2 = ((Pattern)state344).matcher(obj);
        boolean flag = obj2.find();
        Integer i;
        if (flag) {
            i = Integer.parseInt(obj2.group());
        } else {
            i = null;
        }

        return i;

    }

    public static Object resolveObject518(Object obj) {
        ArrayList obj2 = new ArrayList();
        if (obj == null) {
            return obj2;
        }

        String[] obj3 = ((String)obj).split(",");
        int length = Array.getLength(obj3);

        for (int i = 0; i < length; i++) {
            String obj4 = obj3[i].strip();
            if (!obj4.isEmpty()) {
                if (obj2.size() == 32) {
                    break;
                }

                Matcher obj5 = ((Pattern)state342).matcher(obj4);
                if (obj5.matches()) {
                    int obj6 = Integer.parseInt(obj5.group(1));
                    String str = obj5.group(2).strip();
                    BaseDataset.Content content = new BaseDataset.Content(obj6, str);
                    obj2.add(content);
                } else {
                    BaseDataset.Content content2 = new BaseDataset.Content(0, obj4);
                    obj2.add(content2);
                }
            }
        }

        return List.copyOf(obj2);

    }

    public static Object resolveObject473(Object obj, Object obj2) {
        JsonElement obj3 = ((JsonObject)obj).get((String)obj2);
        if (obj3 != null && obj3.isJsonPrimitive() && obj3.getAsJsonPrimitive().isNumber()) {
            try {
                return obj3.getAsBigDecimal().intValueExact();
            } catch (NumberFormatException | ArithmeticException failure) {
                return null;
            }
        } else {
            return null;
        }
    }

    public static Object resolveObject594(Object obj) {
        if (obj == null) {
            return null;
        }

        String obj2 = ((String)obj).strip();
        if (!obj2.isEmpty() && obj2.length() <= 32) {
            int obj3 = 0;

            while (true) {
                int obj4 = obj2.length();
                if (obj3 >= obj4) {
                    return obj2;
                }

                if (obj2.charAt(obj3) < ' ' || obj2.charAt(obj3) == 127) {
                    return null;
                }

                obj3++;
            }
        } else {
            return null;
        }
    }

    public static Object resolveObject596(Object obj, Object obj2) {
        JsonElement obj3 = ((JsonObject)obj).get((String)obj2);
        return obj3 != null && obj3.isJsonPrimitive() && obj3.getAsJsonPrimitive().isString() ? obj3.getAsString() : null;
    }

    public static Predicate<String> makeReturn93(String str) {
        return (_p0) -> str.equalsIgnoreCase((String)_p0);
    }

    public static ToDoubleFunction makeReturn94(double d, double d2, double d3) {
        return (_p0) -> BaseDataset.readValue334(d, d2, d3, (BaseDataset.Base)_p0);
    }

    public static ToDoubleFunction makeReturn95(double d, double d2, double d3) {
        return (_p0) -> BaseDataset.readValue335(d, d2, d3, (BaseDataset.Base)_p0);
    }

    public static double readValue334(double d, double d2, double d3, BaseDataset.Base base) {
        return lmb_order_0(d, d2, d3, base);
    }

    public static double readValue335(double d, double d2, double d3, BaseDataset.Base base) {
        return lmb_nearest_0(d, d2, d3, base);
    }

    public static int readValue336(BaseDataset.Base base) {
        return lmb_static_0(base);
    }

    static {
        Pattern obj = Pattern.compile("x(\\d{1,9})\\s+(.+)");
        state342 = obj;
        Pattern pattern = Pattern.compile("[a-z0-9_.-]{1,64}:[a-z0-9_./-]{1,128}");
        state343 = pattern;
        Pattern pattern2 = Pattern.compile("\\d{1,6}");
        state344 = pattern2;
        Comparator comparator = Comparator.comparingInt(resolveToIntFunction7());
        Function function = resolveFunction25();
        Comparator caseInsensitiveOrder = String.CASE_INSENSITIVE_ORDER;
        Comparator comparator2 = comparator.thenComparing(function, caseInsensitiveOrder);
        ToIntFunction toIntFunction = resolveToIntFunction();
        Comparator comparator3 = comparator2.thenComparingInt(toIntFunction);
        ToIntFunction toIntFunction2 = resolveToIntFunction12();
        Comparator comparator4 = comparator3.thenComparingInt(toIntFunction2);
        ToIntFunction toIntFunction3 = resolveToIntFunction11();
        Comparator comparator5 = comparator4.thenComparingInt(toIntFunction3);
        comparator6 = comparator5;
    }

    public record Base(String nick, String world, int x, int y, int z, int anarchy, List<String> players, List<BaseDataset.Content> contents, String searchKey) {
        public double distanceSqr(double d, double d2, double d3) {
            return distanceSqrImpl(this, d, d2, d3);
        }

        public List others() {
            return (List)othersImpl(this);
        }

        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public String nick() {
            return (String)nickImpl(this);
        }

        public String world() {
            return (String)worldImpl(this);
        }

        public int x() {
            return runStep60(this);
        }

        public int y() {
            return runStep230(this);
        }

        public int z() {
            return runStep242(this);
        }

        public int anarchy() {
            return anarchyImpl(this);
        }

        public List<String> players() {
            return (List<String>)playersImpl(this);
        }

        public List<BaseDataset.Content> contents() {
            return (List<BaseDataset.Content>)contentsImpl(this);
        }

        public String searchKey() {
            return (String)searchKeyImpl(this);
        }

        private static String buildText124(BaseDataset.Base base) {
            return RecordSupport.toString(
                base,
                BaseDataset.Base.class,
                "nick;world;x;y;z;anarchy;players;contents;searchKey",
                "1:nick\n1:world\n1:x\n1:y\n1:z\n1:anarchy\n1:players\n1:contents\n1:searchKey"
            );
        }

        private static int calcNum247(BaseDataset.Base base) {
            return RecordSupport.hashCode(
                base,
                BaseDataset.Base.class,
                "nick;world;x;y;z;anarchy;players;contents;searchKey",
                "1:nick\n1:world\n1:x\n1:y\n1:z\n1:anarchy\n1:players\n1:contents\n1:searchKey"
            );
        }

        private static boolean evalCheck505(BaseDataset.Base base, Object obj) {
            return RecordSupport.equals(
                base,
                obj,
                BaseDataset.Base.class,
                "nick;world;x;y;z;anarchy;players;contents;searchKey",
                "1:nick\n1:world\n1:x\n1:y\n1:z\n1:anarchy\n1:players\n1:contents\n1:searchKey"
            );
        }

        public static int anarchyImpl(Object instance) {
            return ((BaseDataset.Base)instance).anarchy;
        }

        public static Object contentsImpl(Object instance) {
            return ((BaseDataset.Base)instance).contents;
        }

        public static double distanceSqrImpl(Object instance, double d, double d2, double d3) {
            double obj = ((BaseDataset.Base)instance).x + 0.5 - d;
            double d4 = ((BaseDataset.Base)instance).y + 0.5 - d2;
            double d5 = ((BaseDataset.Base)instance).z + 0.5 - d3;
            double d6 = obj * obj;
            double d7 = d4 * d4;
            double d8 = d6 + d7;
            double d9 = d5 * d5;
            return d8 + d9;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck505((BaseDataset.Base)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum247((BaseDataset.Base)instance);
        }

        public static Object nickImpl(Object instance) {
            return ((BaseDataset.Base)instance).nick;
        }

        public static Object othersImpl(Object instance) {
            Object obj = instance;
            ArrayList list = new ArrayList();

            for (Object obj2 : ((BaseDataset.Base)instance).players) {
                String obj3 = (String)obj2;
                String nick = ((BaseDataset.Base)obj).nick;
                if (!obj3.equalsIgnoreCase(nick)) {
                    list.add(obj3);
                }
            }

            return list;
        }

        public static Object playersImpl(Object instance) {
            return ((BaseDataset.Base)instance).players;
        }

        public static Object searchKeyImpl(Object instance) {
            return ((BaseDataset.Base)instance).searchKey;
        }

        public static Object toStringImpl(Object instance) {
            return buildText124((BaseDataset.Base)instance);
        }

        public static Object worldImpl(Object instance) {
            return ((BaseDataset.Base)instance).world;
        }

        public static int runStep60(Object obj) {
            return ((BaseDataset.Base)obj).x;
        }

        public static int runStep230(Object obj) {
            return ((BaseDataset.Base)obj).y;
        }

        public static int runStep242(Object obj) {
            return ((BaseDataset.Base)obj).z;
        }
    }

    public record Content(int count, String name) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public int count() {
            return countImpl(this);
        }

        public String name() {
            return (String)nameImpl(this);
        }

        private static String buildText136(BaseDataset.Content content) {
            return RecordSupport.toString(content, BaseDataset.Content.class, "count;name", "1:count\n1:name");
        }

        private static int calcNum273(BaseDataset.Content content) {
            return RecordSupport.hashCode(content, BaseDataset.Content.class, "count;name", "1:count\n1:name");
        }

        private static boolean evalCheck496(BaseDataset.Content content, Object obj) {
            return RecordSupport.equals(content, obj, BaseDataset.Content.class, "count;name", "1:count\n1:name");
        }

        public static int countImpl(Object instance) {
            return ((BaseDataset.Content)instance).count;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck496((BaseDataset.Content)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum273((BaseDataset.Content)instance);
        }

        public static Object nameImpl(Object instance) {
            return ((BaseDataset.Content)instance).name;
        }

        public static Object toStringImpl(Object instance) {
            return buildText136((BaseDataset.Content)instance);
        }
    }

    public record Result(List<BaseDataset.Base> bases, int skipped) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public List<BaseDataset.Base> bases() {
            return (List<BaseDataset.Base>)basesImpl(this);
        }

        public int skipped() {
            return skippedImpl(this);
        }

        private static String buildText64(BaseDataset.Result result) {
            return RecordSupport.toString(result, BaseDataset.Result.class, "bases;skipped", "1:bases\n1:skipped");
        }

        private static int calcNum213(BaseDataset.Result result) {
            return RecordSupport.hashCode(result, BaseDataset.Result.class, "bases;skipped", "1:bases\n1:skipped");
        }

        private static boolean evalCheck549(BaseDataset.Result result, Object obj) {
            return RecordSupport.equals(result, obj, BaseDataset.Result.class, "bases;skipped", "1:bases\n1:skipped");
        }

        public static Object basesImpl(Object instance) {
            return ((BaseDataset.Result)instance).bases;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck549((BaseDataset.Result)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum213((BaseDataset.Result)instance);
        }

        public static int skippedImpl(Object instance) {
            return ((BaseDataset.Result)instance).skipped;
        }

        public static Object toStringImpl(Object instance) {
            return buildText64((BaseDataset.Result)instance);
        }
    }
}
