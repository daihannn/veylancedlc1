package ru.veylance.client.util;
import ru.veylance.client.account.AccountManager;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.lang.reflect.Array;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.BodyPublisher;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse.BodyHandler;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class ClientSupport {
    private static final String label150 = "https://api.minecraftservices.com/minecraft/profile/lookup/bulk/byname";
    private static final int count144 = 10;
    private static final int count145 = 3;
    private static final Object state68;
    private static final String[] labelArray14;
    private static final String[] labelArray15;
    private static final String[] labelArray16;
    private static final String[] labelArray17;
    private static final String[] labelArray18;
    private static final String[] labelArray19;
    private static final String[] labelArray20;
    private static final String[] labelArray21;

    private ClientSupport() {
    }

    public static CompletableFuture fresh(Predicate pred) {
        return (CompletableFuture)freshImpl(pred);
    }

    public static String styled(int i, int i2) {
        return (String)styledImpl(i, i2);
    }

    public static String candidate() {
        return (String)candidateImpl();
    }

    private static String lmb_fresh_0(Predicate var0_arg) {
        Object obj = var0_arg;
        Object obj2 = obj;
        String str = null;

        for (int i = 0; i < 3; i++) {
            Object obj3 = resolveObject44(obj2);
            if (str == null && !((List)obj3).isEmpty()) {
                Object first = ((List)obj3).getFirst();
                str = (String)first;
            }

            Object obj4 = resolveObject65(obj3);
            if (obj4 == null) {
                return (String)(str);
            }

            for (Object obj5 : (List)obj3) {
                String obj6 = (String)obj5;
                Locale root = Locale.ROOT;
                String str2 = obj6.toLowerCase(root);
                boolean flag = ((Set)obj4).contains(str2);
                if (!flag) {
                    return (String)(obj6);
                }
            }
        }

        return (String)(str);
        }

    private static Supplier<String> resolveSupplier68(Predicate pred) {
        return makeReturn393(pred);
    }

    private static Consumer<String> resolveConsumer24(JsonArray jsonArray) {
        return makeReturn395(jsonArray);
    }

    private static String buildText61(char[] chars) {
        return new String(chars);
    }

    public static Object candidateImpl() {
        ThreadLocalRandom obj = ThreadLocalRandom.current();
        int i = obj.nextInt(100);
        if (i < 30) {
            return runStep87(obj);
        } else if (i < 62) {
            return runStep282(obj);
        } else {
            return i < 82 ? runStep38(obj) : resolveObject77(obj);
        }
    }

    public static Object freshImpl(Object obj) {
        return CompletableFuture.supplyAsync(resolveSupplier68((Predicate)obj));
    }

    public static Object styledImpl(int i, int i2) {
        int obj = i;
        int i3 = i2;
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        Object obj2 = null;

        for (int i4 = 0; i4 < 60; i4++) {
            Object obj3 = switch (obj) {
                case 1 -> runStep282(threadLocalRandom);
                case 2 -> runStep38(threadLocalRandom);
                case 3 -> resolveObject77(threadLocalRandom);
                default -> candidateImpl();
            };
            if (((String)obj3).length() >= 3 && ((String)obj3).length() <= 16) {
                boolean obj4 = AccountManager.check12((String)obj3);
                if (obj4) {
                    if (((String)obj3).length() <= i3) {
                        return obj3;
                    }

                    if (obj2 != null) {
                        int obj5 = ((String)obj3).length();
                        int i5 = ((String)obj2).length();
                        if (obj5 >= i5) {
                            continue;
                        }
                    }

                    obj2 = obj3;
                }
            }
        }

        if (obj2 == null) {
            obj2 = candidateImpl();
        }

        return obj2;
    }

    public static Object resolveObject44(Object obj) {
        Object obj2 = obj;
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        HashSet set = new HashSet();

        for (int i = 0; linkedHashSet.size() < 10 && i < 400; i++) {
            Object candidateResult = candidateImpl();
            if (AccountManager.check12((String)candidateResult) && ((String)candidateResult).length() >= 3) {
                Locale root = Locale.ROOT;
                String str = ((String)candidateResult).toLowerCase(root);
                if (set.add(str) && !((Predicate)obj2).test(candidateResult)) {
                    linkedHashSet.add(candidateResult);
                }
            }
        }

        return new ArrayList(linkedHashSet);
    }

    public static Object resolveObject65(Object obj) {
        if (((List)obj).isEmpty()) {
            return Set.of();
        }

        JsonArray jsonArray = new JsonArray();
        Objects.requireNonNull(jsonArray);
        Consumer consumer = resolveConsumer24(jsonArray);
        ((List)obj).forEach(consumer);

        try {
            Builder obj2 = HttpRequest.newBuilder(URI.create("https://api.minecraftservices.com/minecraft/profile/lookup/bulk/byname"));
            Duration duration = Duration.ofSeconds(6L);
            Builder builder = obj2.timeout(duration).header("Content-Type", "application/json").header("Accept", "application/json");
            BodyPublisher bodyPublisher = BodyPublishers.ofString(jsonArray.toString());
            HttpRequest httpRequest = builder.POST(bodyPublisher).build();
            Object obj3 = state68;
            BodyHandler bodyHandler = BodyHandlers.ofString();
            HttpResponse httpResponse = ((HttpClient)obj3).send(httpRequest, bodyHandler);
            if (httpResponse.statusCode() != 200) {
                return null;
            }

            HashSet obj4 = new HashSet();
            Object obj5 = httpResponse.body();

            for (Object obj6 : JsonParser.parseString((String)obj5).getAsJsonArray()) {
                String asString = ((JsonElement)obj6).getAsJsonObject().get("name").getAsString();
                Locale root = Locale.ROOT;
                String str = asString.toLowerCase(root);
                obj4.add(str);
            }

            return obj4;
        } catch (Throwable failure) {
            if (failure instanceof InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
                return null;
            } else if (failure instanceof Exception ex) {
                return null;
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public static Object resolveObject77(Object obj) {
        boolean obj2 = ((ThreadLocalRandom)obj).nextBoolean();
        Object obj4;
        if (obj2) {
            String[] obj3 = labelArray15;
            obj4 = resolveObject553(obj, obj3);
        } else {
            String[] obj5 = labelArray14;
            obj4 = resolveObject553(obj, obj5);
        }

        int obj6 = ((ThreadLocalRandom)obj).nextInt(6);

        return switch (obj6) {
            case 0 -> ("x" + obj4 + "x");
            case 1 -> {
                String[] obj7 = labelArray18;
                Object obj8 = resolveObject553(obj, obj7);
                boolean flag = ((ThreadLocalRandom)obj).nextBoolean();
                String str;
                if (flag) {
                    str = "";
                } else {
                    str = String.valueOf(((ThreadLocalRandom)obj).nextInt(1, 100));
                }

                yield ("" + obj8 + obj4 + str);
            }
            case 2 -> {
                int obj9 = ((String)obj4).length() - 1;
                String str2 = ((String)obj4).substring(obj9);
                yield ("" + obj4 + str2 + "y");
            }
            case 3 -> {
                String[] obj10 = labelArray15;
                Object obj11 = resolveObject553(obj, obj10);
                String str3 = ("" + obj4 + obj11);
                yield runStep161(obj, str3);
            }
            case 4 -> ("_" + obj4 + "_");
            default -> {
                String[] obj12 = new String[]{"ie", "ly", "zz", "ix", "o", "us"};
                Object obj13 = resolveObject553(obj, obj12);
                Object obj14 = resolveObject658(obj);
                yield ("" + obj4 + obj13 + obj14);
            }
        };
    }

    public static Object runStep38(Object obj) {
        String[] obj2 = labelArray16;
        Object obj3 = resolveObject553(obj, obj2);
        if (((ThreadLocalRandom)obj).nextInt(4) == 0) {
            Locale root = Locale.ROOT;
            obj3 = ((String)obj3).toLowerCase(root);
        }

        int obj4 = ((ThreadLocalRandom)obj).nextInt(5);
        String str;
        switch (obj4) {
            case 0:
                int obj5 = ((ThreadLocalRandom)obj).nextInt(2005, 2016);
                str = ("" + obj3 + obj5);
                break;
            case 1:
                boolean obj6 = ((ThreadLocalRandom)obj).nextBoolean();
                String str2;
                if (obj6) {
                    str2 = "_";
                } else {
                    str2 = "";
                }

                String[] obj7 = labelArray17;
                Object obj8 = resolveObject553(obj, obj7);
                str = ("" + obj3 + str2 + obj8);
                break;
            case 2:
                String[] obj9 = labelArray15;
                Object obj10 = resolveObject553(obj, obj9);
                Locale root2 = Locale.ROOT;
                String str3 = ((String)obj10).toLowerCase(root2);
                str = (obj3 + "_" + str3);
                break;
            case 3:
                String[] obj11 = labelArray15;
                Object obj12 = resolveObject553(obj, obj11);
                str = ("" + obj3 + obj12);
                break;
            default:
                int obj13 = ((ThreadLocalRandom)obj).nextInt(100, 1000);
                str = ("" + obj3 + obj13);
        }

        return str;
    }

    public static Object runStep87(Object obj) {
        Object obj2 = obj;
        StringBuilder stringBuilder = new StringBuilder();
        int i = ((ThreadLocalRandom)obj).nextInt(3);
        byte b;
        if (i == 0) {
            b = 1;
        } else {
            b = 0;
        }

        int obj3 = 2 + b;

        for (int i2 = 0; i2 < obj3; i2++) {
            String[] obj4 = labelArray19;
            Object obj5 = resolveObject553(obj2, obj4);
            if (i2 > 0 && ((String)obj5).isEmpty()) {
                String[] obj6 = labelArray19;
                obj5 = resolveObject553(obj2, obj6);
            }

            StringBuilder obj7 = stringBuilder.append((String)obj5);
            String[] strings = labelArray20;
            Object obj8 = resolveObject553(obj2, strings);
            obj7.append((String)obj8);
            int i3 = obj3 - 1;
            if (i2 == i3 || ((ThreadLocalRandom)obj2).nextInt(4) == 0) {
                String[] obj9 = labelArray21;
                Object obj10 = resolveObject553(obj2, obj9);
                stringBuilder.append((String)obj10);
            }
        }

        Object obj11 = resolveObject198(stringBuilder.toString());
        int i4 = ((ThreadLocalRandom)obj2).nextInt(6);
        switch (i4) {
            case 0:
                int obj12 = ((ThreadLocalRandom)obj2).nextInt(1, 10);
                obj11 = ("" + obj11 + obj12);
                break;
            case 1:
                obj11 = (obj11 + "_");
                break;
            case 2:
                Locale root = Locale.ROOT;
                obj11 = ((String)obj11).toLowerCase(root);
                break;
            case 3:
                int obj13 = ((ThreadLocalRandom)obj2).nextInt(10, 100);
                obj11 = ("" + obj11 + obj13);
        }

        return obj11;
    }

    public static Object runStep282(Object obj) {
        String[] obj2 = labelArray14;
        Object obj3 = resolveObject553(obj, obj2);
        String[] strings = labelArray15;
        Object obj4 = resolveObject553(obj, strings);
        if (((ThreadLocalRandom)obj).nextInt(5) == 0) {
            String[] obj5 = labelArray15;
            obj3 = resolveObject553(obj, obj5);
        }

        int obj6 = ((ThreadLocalRandom)obj).nextInt(5);

        String str = switch (obj6) {
            case 0 -> {
                String obj7 = ("" + obj3 + obj4);
                Locale root = Locale.ROOT;
                yield obj7.toLowerCase(root);
            }
            case 1 -> {
                String obj8 = (obj3 + "_" + obj4);
                Locale root2 = Locale.ROOT;
                yield obj8.toLowerCase(root2);
            }
            case 2 -> (obj3 + "_" + obj4);
            default -> ("" + obj3 + obj4);
        };
        Object obj9 = resolveObject658(obj);
        return ("" + str + obj9);
    }

    public static Object resolveObject198(Object obj) {
        Object obj2 = obj;
        if (!((String)obj).isEmpty()) {
            char obj3 = Character.toUpperCase(((String)obj).charAt(0));
            String str = ((String)obj).substring(1);
            obj2 = ("" + obj3 + str);
        }

        return obj2;
    }

    public static Object runStep161(Object obj, Object obj2) {
        Object obj3 = obj;
        char[] chars = ((String)obj2).toCharArray();
        int i = ((ThreadLocalRandom)obj).nextInt(2);
        int i2 = 1 + i;
        int i3 = 0;

        while (true) {
            int length = Array.getLength(chars);
            if (i3 >= length || i2 <= 0) {
                return buildText61(chars);
            }

            char obj4 = Character.toLowerCase(chars[i3]);

            byte b = switch (obj4) {
                case 'a' -> 52;
                case 'e' -> 51;
                case 'i' -> 49;
                case 'o' -> 48;
                default -> 0;
            };
            if (b != 0 && i3 > 0 && ((ThreadLocalRandom)obj3).nextBoolean()) {
                chars[i3] = (char)b;
                i2--;
            }

            i3++;
        }

    }

    public static Object resolveObject553(Object obj, Object obj2) {
        int length = Array.getLength(obj2);
        int i = ((ThreadLocalRandom)obj).nextInt(length);
        return ((Object[])obj2)[i];

    }

    public static Object resolveObject658(Object obj) {
        int obj2 = ((ThreadLocalRandom)obj).nextInt(7);

        return switch (obj2) {
            case 0 -> String.valueOf(((ThreadLocalRandom)obj).nextInt(1, 10));
            case 1 -> String.valueOf(((ThreadLocalRandom)obj).nextInt(10, 100));
            case 2 -> {
                int obj3 = ((ThreadLocalRandom)obj).nextInt(0, 10);
                int i = ((ThreadLocalRandom)obj).nextInt(0, 10);
                yield ("_" + obj3 + i);
            }
            case 3 -> "_";
            default -> "";
        };
    }

    public static Supplier<String> makeReturn393(Predicate pred) {
        return () -> ClientSupport.readValue1071(pred);
    }

    public static Consumer<String> makeReturn395(JsonArray jsonArray) {
        return (_p0) -> { jsonArray.add((String)_p0); };
    }

    public static String readValue1071(Predicate pred) {
        return lmb_fresh_0(pred);
    }

    static {
        java.net.http.HttpClient.Builder obj = HttpClient.newBuilder();
        Duration duration = Duration.ofSeconds(5L);
        HttpClient httpClient = obj.connectTimeout(duration).build();
        state68 = httpClient;
        String[] strings = new String[]{
            "Silent",
            "Lazy",
            "Crazy",
            "Frozen",
            "Hidden",
            "Lucky",
            "Sly",
            "Swift",
            "Dark",
            "Bright",
            "Cosmic",
            "Toxic",
            "Wild",
            "Brave",
            "Sneaky",
            "Rusty",
            "Golden",
            "Crimson",
            "Neon",
            "Hollow",
            "Sleepy",
            "Fluffy",
            "Tiny",
            "Grumpy",
            "Salty",
            "Spicy",
            "Sweet",
            "Mystic",
            "Lost",
            "Lone",
            "Wicked",
            "Royal",
            "Ancient",
            "Electric",
            "Velvet",
            "Feral",
            "Quiet",
            "Rapid",
            "Vivid",
            "Icy",
            "Misty",
            "Stormy",
            "Sunny",
            "Lunar",
            "Solar",
            "Veylance",
            "Pixel",
            "Retro",
            "Cyber",
            "Shadow",
            "Ghost",
            "Frost",
            "Ember",
            "Ashen",
            "Copper",
            "Silver",
            "Iron",
            "Jade",
            "Ruby",
            "Onyx",
            "Amber",
            "Cobalt",
            "Scarlet",
            "Azure",
            "Ivory",
            "Night",
            "Moon",
            "Star",
            "Dream",
            "Soft",
            "Fuzzy",
            "Bold",
            "Noble",
            "Odd",
            "Mad",
            "Chill",
            "Hyper",
            "Ultra",
            "Turbo",
            "Sakura",
            "Polar",
            "Arctic",
            "Shiny",
            "Dusty",
            "Rainy",
            "Cloudy",
            "Hazy",
            "Wavy",
            "Zen",
            "Grim",
            "Calm"
        };
        labelArray14 = strings;
        String[] strings2 = new String[]{
            "Fox",
            "Cat",
            "Wolf",
            "Raven",
            "Crow",
            "Owl",
            "Hawk",
            "Falcon",
            "Tiger",
            "Panda",
            "Otter",
            "Badger",
            "Lynx",
            "Bear",
            "Shark",
            "Viper",
            "Cobra",
            "Dragon",
            "Phoenix",
            "Golem",
            "Knight",
            "Rogue",
            "Ranger",
            "Hunter",
            "Archer",
            "Ninja",
            "Samurai",
            "Pirate",
            "Wizard",
            "Mage",
            "Bard",
            "Monk",
            "Nomad",
            "Drifter",
            "Rider",
            "Pilot",
            "Miner",
            "Crafter",
            "Builder",
            "Smith",
            "Muffin",
            "Cookie",
            "Waffle",
            "Taco",
            "Noodle",
            "Pickle",
            "Potato",
            "Bean",
            "Mango",
            "Peach",
            "Berry",
            "Cherry",
            "Lemon",
            "Melon",
            "Toast",
            "Byte",
            "Glitch",
            "Spark",
            "Bolt",
            "Comet",
            "Nova",
            "Orbit",
            "Rocket",
            "Blade",
            "Arrow",
            "Dagger",
            "Shield",
            "Storm",
            "Flame",
            "Blaze",
            "Tide",
            "Wave",
            "Echo",
            "Shade",
            "Spirit",
            "Wisp",
            "Rune",
            "Gem",
            "Paw",
            "Tail",
            "Fang",
            "Claw",
            "Bun",
            "Mochi",
            "Neko",
            "Kitsune",
            "Slime",
            "Axolotl",
            "Beacon",
            "Anvil",
            "Lantern",
            "Totem",
            "Crystal",
            "Moth",
            "Frog",
            "Duck",
            "Bunny",
            "Hamster",
            "Kitten",
            "Puppy",
            "Gecko",
            "Koala",
            "Sloth",
            "Yeti",
            "Specter",
            "Reaper",
            "Warden",
            "Sentinel"
        };
        labelArray15 = strings2;
        String[] strings3 = new String[]{
            "Artem",
            "Danya",
            "Sanya",
            "Tema",
            "Vanya",
            "Kostya",
            "Misha",
            "Dima",
            "Lesha",
            "Egor",
            "Kirill",
            "Nikita",
            "Maks",
            "Vlad",
            "Zhenya",
            "Pasha",
            "Roma",
            "Slava",
            "Yura",
            "Gleb",
            "Timur",
            "Arsen",
            "Lera",
            "Nastya",
            "Dasha",
            "Katya",
            "Masha",
            "Liza",
            "Alina",
            "Sonya",
            "Polina",
            "Vika",
            "Yana",
            "Kira",
            "Milana",
            "Alex",
            "Max",
            "Leo",
            "Sam",
            "Jake",
            "Luke",
            "Ethan",
            "Noah",
            "Liam",
            "Mia",
            "Emma",
            "Lily",
            "Zoe",
            "Ava",
            "Kai",
            "Finn",
            "Theo",
            "Oscar",
            "Felix",
            "Hugo",
            "Ivy",
            "Luna",
            "Nora",
            "Mark",
            "Denis",
            "Ilya",
            "Stas",
            "Oleg",
            "Sasha"
        };
        labelArray16 = strings3;
        String[] strings4 = new String[]{"pvp", "mc", "gg", "play", "xd", "off", "top", "pro", "craft", "_x", "yt"};
        labelArray17 = strings4;
        String[] strings5 = new String[]{"x", "i", "Its", "Not", "The", "Mr", "Lil", "Real", "Just", "Only", "Im", "Ur"};
        labelArray18 = strings5;
        String[] strings6 = new String[]{
            "",
            "",
            "b",
            "br",
            "c",
            "ch",
            "d",
            "dr",
            "f",
            "fl",
            "g",
            "gr",
            "h",
            "j",
            "k",
            "kr",
            "l",
            "m",
            "n",
            "p",
            "pr",
            "r",
            "s",
            "sh",
            "sk",
            "st",
            "t",
            "th",
            "tr",
            "v",
            "vr",
            "w",
            "z",
            "x",
            "y"
        };
        labelArray19 = strings6;
        String[] strings7 = new String[]{"a", "e", "i", "o", "u", "y", "a", "e", "o", "ae", "ai", "ei", "ia", "io", "ou", "ea"};
        labelArray20 = strings7;
        String[] strings8 = new String[]{"", "", "", "n", "r", "l", "s", "x", "th", "k", "m", "nd", "rn", "rk", "sh", "ss", "lt", "v", "z"};
        labelArray21 = strings8;
    }
}
