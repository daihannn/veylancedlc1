package ru.veylance.client.util;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.hud.NotificationsHudWidget;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.phys.Vec3;

public final class AutoBuyManager {
    public static final AutoBuyManager INSTANCE;
    private static final int[] countArray7;
    private static final long stamp30 = 500L;
    private static final int count169 = 3;
    private static final int count170 = 9;
    private static final int count171 = 8;
    private final Path path9;
    public final List entries19;
    private final Map table20;
    private long stamp31;
    private boolean enabled52;
    public final List entries20;
    public AutoBuyManager.Server server1;
    public boolean enabled53;
    public int count172;
    public long stamp32;
    public long stamp33;
    public long stamp34;
    private boolean enabled54;
    private long stamp35;
    private long stamp36;
    private AutoBuyManager.Phase phase8;
    private long stamp37;
    private long stamp38;
    private Object state69;
    private Object state70;
    private int count173;
    private final List entries21;
    private static final long stamp39 = 9000L;
    private static final long stamp40 = 700L;
    private int count174;
    private long stamp41;
    private long stamp42;
    private float ratio218;
    private float ratio219;
    private float ratio220;
    private float ratio221;
    private boolean enabled55;
    private long stamp43;
    private long stamp44;
    private String label183;
    public int count175;
    private boolean enabled56;
    private boolean enabled57;
    private final List entries22;
    private int count176;
    private int count177;
    private int count178;
    private String label184;
    private AutoBuyManager.Intent intent1;
    private String label186;
    private int count179;
    private long stamp45;
    private long stamp46;
    private long stamp47;
    private long stamp48;
    private long stamp49;
    private long stamp50;
    private long stamp51;
    private long stamp52;
    private long stamp53;
    private long stamp54;
    private long stamp55;
    private int count180;
    private int count181;
    private int count182;
    private int count183;
    private int count184;
    private int count185;
    private boolean enabled58;
    private boolean enabled59;
    private long stamp56;
    private Object state71;
    private Object state72;
    private Object state73;
    private final List entries23;
    private final Map table21;
    private boolean enabled60;
    private int count186;
    private int count187;
    private long stamp57;
    private Object state74;
    private Object state75;
    private Object state76;
    private boolean enabled61;
    private double coord4;
    private long stamp58;
    private static final Object state77;
    private static final Object state78;
    private static final Object state79;
    private static final Object state80;
    private static final Object state81;
    private static final Object state82;
    private static final Object state83;
    private static final Object state84;
    private static final Object state85;

    public static ItemStack stackOf(Item item) {
        return (ItemStack)resolveObject699(item);
    }

    public static ItemStack stackOf(String var0_arg) {
        Object obj = var0_arg;
        Identifier id = Identifier.tryParse((String)obj);
        Object obj2;
        if (id == null) {
            obj2 = ItemStack.EMPTY;
        } else {
            Object ITEMValue = BuiltInRegistries.ITEM.getValue(id);
            obj2 = resolveObject699((Item)ITEMValue);
        }

        return (ItemStack)(obj2);
        }

    private AutoBuyManager() {
        String[] obj = new String[0];
        this.path9 = ClientPaths.resolvePath("veylance-autobuy.json", obj);
        this.entries19 = new ArrayList();
        this.table20 = new HashMap();
        this.entries20 = new ArrayList();
        this.server1 = AutoBuyManager.Server.FUNTIME;
        this.enabled53 = true;
        this.count172 = 1200;
        this.phase8 = AutoBuyManager.Phase.SEARCH;
        this.count173 = -1;
        this.entries21 = new ArrayList();
        this.count174 = -1;
        this.label183 = "";
        this.count175 = 30;
        this.entries22 = new ArrayList();
        this.count178 = -1;
        this.label184 = "";
        this.intent1 = AutoBuyManager.Intent.AUCTION;
        this.label186 = "";
        this.stamp55 = Long.MIN_VALUE;
        this.count180 = -1;
        this.count182 = -1;
        this.count184 = -1;
        this.count185 = -1;
        this.entries23 = new ArrayList();
        this.table21 = new HashMap();
        this.count187 = (int)runStep21(2L, 5L);
        this.enabled61 = true;
        this.coord4 = 3.0;
        loadImpl(this);
    }

    public boolean running() {
        return runningImpl(this);
    }

    public long runningMillis() {
        Object instance = this;
        long l = ((AutoBuyManager)instance).stamp36;
        boolean flag = ((AutoBuyManager)instance).enabled54;
        long l3;
        if (flag) {
            long obj = System.currentTimeMillis();
            long l2 = ((AutoBuyManager)instance).stamp35;
            l3 = obj - l2;
        } else {
            l3 = 0L;
        }

        return l + l3;
        }

    public String status() {
        return (String)statusImpl(this);
    }

    public boolean parsing() {
        return parsingImpl(this);
    }

    public int parseDone() {
        return parseDoneImpl(this);
    }

    public int parseTotal() {
        return parseTotalImpl(this);
    }

    public String parseResult() {
        return (String)parseResultImpl(this);
    }

    public String parseItem() {
        return (String)parseItemImpl(this);
    }

    public void toggle() {
        execStep467(this);
    }

    public void start() {
        startImpl(this);
    }

    public void stop() {
        stopImpl(this);
    }

    public void startParse() {
        startParseImpl(this);
    }

    public void process41() {
        execStep689(this);
    }

    public void discount(int i) {
        Object instance = this;
        int i2 = Math.min(95, i);
        int i3 = Math.max(1, i2);
        int i4 = ((AutoBuyManager)instance).count175;
        if (i3 != i4) {
            ((AutoBuyManager)instance).count175 = i3;
            saveImpl(instance);
        }
        }

    public AutoBuyManager.Entry find(String str) {
        return (AutoBuyManager.Entry)findImpl(this, str);
    }

    public AutoBuyManager.Entry toggle(ItemHelperGoods goods) {
        return (AutoBuyManager.Entry)resolveObject216(this, goods);
    }

    public void disable(AutoBuyManager.Entry entry) {
        disableImpl(this, entry);
    }

    public void server(AutoBuyManager.Server server2) {
        serverImpl(this, server2);
    }

    public long market(String str) {
        return marketImpl(this, str);
    }

    public AutoBuyManager.Entry addFromHand(Minecraft var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (((Minecraft)obj).player == null) {
            return null;
        }

        ItemStack mainHandItem = ((Minecraft)obj).player.getMainHandItem();
        if (mainHandItem.isEmpty()) {
            return null;
        }

        AutoBuyManager.Entry entry = new AutoBuyManager.Entry();
        DefaultedRegistry item = BuiltInRegistries.ITEM;
        Item item2 = mainHandItem.getItem();
        String str = item.getKey(item2).toString();
        entry.label168 = str;
        Object obj2 = resolveObject254(mainHandItem.getHoverName().getString());
        entry.label175 = (String)obj2;
        Object obj3 = resolveObject254(mainHandItem.getItem().getName(mainHandItem).getString());
        entry.label176 = (String)obj3;
        int count = mainHandItem.getCount();
        int i = Math.max(1, count);
        entry.count164 = i;
        DataComponentType enchantments = DataComponents.ENCHANTMENTS;
        Object obj4 = mainHandItem.get(enchantments);
        ItemEnchantments itemEnchantments = (ItemEnchantments)obj4;
        if (itemEnchantments != null) {
            for (Object obj5 : itemEnchantments.entrySet()) {
                Object2IntMap.Entry obj6 = (Object2IntMap.Entry)obj5;
                Object key = obj6.getKey();
                Optional opt = ((Holder)key).unwrapKey();
                Consumer consumer = resolveConsumer16(entry, obj6);
                opt.ifPresent(consumer);
            }
        }

        if (entry.count164 > 1) {
            String obj7 = entry.label175;
            int i2 = entry.count164;
            String str2 = (obj7 + " ×" + i2);
            entry.label175 = str2;
        }

        ((AutoBuyManager)instance).entries19.add(entry);
        saveImpl(instance);
        return (AutoBuyManager.Entry)(entry);
        }

    public void remove(AutoBuyManager.Entry entry) {
        removeImpl(this, entry);
    }

    public void clearLog() {
        Object instance = this;
        ((AutoBuyManager)instance).entries20.clear();
        saveImpl(instance);
        }

    public void update3(Minecraft mc) {
        execStep64(this, mc);
    }

    public void update2(Minecraft mc) {
        execStep681(this, mc);
    }

    public void onChat(String str) {
        onChatImpl(this, str);
    }

    private static long computeKey4(long l, long l2) {
        return runStep21(l, l2);
    }

    public static long scaled(long l, int i, int i2) {
        return scaledImpl(l, i, i2);
    }

    public static int computeIndex52(ChestMenu chestMenu) {
        return runStep373(chestMenu);
    }

    public static String cyrillic(String str) {
        return (String)cyrillicImpl(str);
    }

    public static String money(long l) {
        return (String)moneyImpl(l);
    }

    public static String shortMoney(long l) {
        if (Long.compare(Math.abs(l), 1000000L) >= 0) {
            Locale root = Locale.ROOT;
            Object[] args = new Object[1];
            Double d = l / 1000000.0;
            args[0] = d;
            return (String)(String.format(root, "%.1fM", args).replace(".0M", "M"));
        } else {
            return (String)(Long.compare(Math.abs(l), 10000L) >= 0 ? (Math.round(l / 1000.0) + "K") : moneyImpl(l));
        }
        }

    public static boolean check22(ItemStack stack) {
        return runStep137(stack);
    }

    public static ContainerInput resolveContainerInput() {
        ServerData currentServer = Minecraft.getInstance().getCurrentServer();
        String str;
        if (currentServer == null) {
            str = "";
        } else {
            String ip = currentServer.ip;
            Locale root = Locale.ROOT;
            str = ip.toLowerCase(root);
        }

        if (str.contains("funtime")) {
            return (ContainerInput)(ContainerInput.QUICK_MOVE);
        }

        if (!str.contains("spooky") && !str.contains("holyworld") && !str.contains("holy")) {
            AutoBuyManager.Server obj = INSTANCE.server1;
            AutoBuyManager.Server funtime = AutoBuyManager.Server.FUNTIME;
            ContainerInput containerInput;
            if (obj == funtime) {
                containerInput = ContainerInput.QUICK_MOVE;
            } else {
                containerInput = ContainerInput.PICKUP;
            }

            return (ContainerInput)(containerInput);
        } else {
            return (ContainerInput)(ContainerInput.PICKUP);
        }
        }

    public static long price(ItemStack stack) {
        return priceImpl(stack);
    }

    public static long parsePrice(List list) {
        return parsePriceImpl(list);
    }

    public void save() {
        saveImpl(this);
    }

    private void load() {
        loadImpl(this);
    }

    private static Optional lmb_matches_0(Holder var0_arg) {
        Object obj = var0_arg;
        return (Optional)(((Holder)obj).unwrapKey());
        }

    private static void lmb_addFromHand_0(AutoBuyManager.Entry var0_arg, Object2IntMap.Entry var1_arg, ResourceKey var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        List list = ((AutoBuyManager.Entry)obj).entries18;
        String path = ((ResourceKey)obj3).identifier().getPath();
        int intValue = ((Object2IntMap.Entry)obj2).getIntValue();
        String str = (path + "=" + intValue);
        list.add(str);
        }

    private static List lmb_observe_0(String var0_arg) {
        Object obj = var0_arg;
        return (List)(new ArrayList());
        }

    private static Function<String, List> resolveFunction35() {
        return ((Function)((_p0) -> AutoBuyManager.readValue553((String)_p0)));
    }

    private static Consumer<ResourceKey> resolveConsumer16(AutoBuyManager.Entry entry, Object2IntMap.Entry entry2) {
        return makeReturn292(entry, entry2);
    }

    private static ToIntFunction resolveToIntFunction9() {
        return ((ToIntFunction)((_p0) -> (Integer)_p0));
    }

    private static Function<Holder, Optional> resolveFunction8() {
        return ((Function)((_p0) -> AutoBuyManager.readValue554((Holder)_p0)));
    }

    private static Consumer<String> resolveConsumer13(JsonArray jsonArray) {
        return makeReturn293(jsonArray);
    }

    private static Consumer<Long> resolveConsumer19(JsonArray jsonArray) {
        return makeReturn294(jsonArray);
    }

    public static Object cyrillicImpl(Object obj) {
        Locale root = Locale.ROOT;
        String str = ((String)obj).toLowerCase(root);
        int i = str.length();
        StringBuilder stringBuilder = new StringBuilder(i);
        int i2 = 0;

        while (true) {
            int obj2 = str.length();
            if (i2 >= obj2) {
                return stringBuilder.toString();
            }

            char obj3 = str.charAt(i2);
            switch (obj3) {
                case 'a':
                    obj3 = 1072;
                    break;
                case 'b':
                    obj3 = 1074;
                    break;
                case 'c':
                    obj3 = 1089;
                    break;
                case 'e':
                    obj3 = 1077;
                    break;
                case 'h':
                    obj3 = 1085;
                    break;
                case 'k':
                    obj3 = 1082;
                    break;
                case 'm':
                    obj3 = 1084;
                    break;
                case 'n':
                    obj3 = 1087;
                    break;
                case 'o':
                    obj3 = 1086;
                    break;
                case 'p':
                    obj3 = 1088;
                    break;
                case 'r':
                    obj3 = 1075;
                    break;
                case 't':
                    obj3 = 1090;
                    break;
                case 'u':
                    obj3 = 1080;
                    break;
                case 'x':
                    obj3 = 1093;
                    break;
                case 'y':
                    obj3 = 1091;
                    break;
                case 'ё':
                    obj3 = 1077;
            }

            stringBuilder.append(obj3);
            i2++;
        }
    }

    public static void disableImpl(Object instance, Object obj) {
        ((AutoBuyManager.Entry)obj).enabled50 = false;
        if (((AutoBuyManager)instance).state69 == obj) {
            ((AutoBuyManager)instance).state69 = null;
        }

        saveImpl(instance);
    }

    public static Object findImpl(Object instance, Object obj) {
        Object obj2 = obj;

        for (Object obj3 : ((AutoBuyManager)instance).entries19) {
            AutoBuyManager.Entry obj4 = (AutoBuyManager.Entry)obj3;
            boolean flag = ((String)AutoBuyManager.Entry.keyImpl(obj4)).equals(obj2);
            if (flag) {
                return obj4;
            }
        }

        return null;
    }

    public static void loadImpl(Object instance) {
        Object obj = instance;
        Path path = ((AutoBuyManager)instance).path9;
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (!Files.isRegularFile(path, linkOptionArr)) {
            Object[][] obj2 = new Object[5][];
            Object[] args = new Object[]{"minecraft:totem_of_undying", "Тотем бессмертия", null, null};
            Long l = 15000L;
            args[2] = l;
            Integer i = 1;
            args[3] = i;
            ((Object[])obj2)[0] = args;
            Object[] args2 = new Object[]{"minecraft:enchanted_golden_apple", "Зачарованное яблоко", null, null};
            Long l2 = 8500L;
            args2[2] = l2;
            Integer i2 = 1;
            args2[3] = i2;
            ((Object[])obj2)[1] = args2;
            Object[] args3 = new Object[]{"minecraft:netherite_chestplate", "Незеритовый нагрудник", null, null};
            Long l3 = 55000L;
            args3[2] = l3;
            Integer i3 = 1;
            args3[3] = i3;
            ((Object[])obj2)[2] = args3;
            Object[] args4 = new Object[]{"minecraft:ender_pearl", "Эндер-жемчуг", null, null};
            Long l4 = 75L;
            args4[2] = l4;
            Integer i4 = 1;
            args4[3] = i4;
            ((Object[])obj2)[3] = args4;
            Object[] args5 = new Object[]{"minecraft:netherite_scrap", "Незеритовый лом", null, null};
            Long l5 = 6000L;
            args5[2] = l5;
            Integer i5 = 1;
            args5[3] = i5;
            ((Object[])obj2)[4] = args5;
            int length = Array.getLength(obj2);

            for (int i6 = 0; i6 < length; i6++) {
                Object obj3 = ((Object[])obj2)[i6];
                AutoBuyManager.Entry entry = new AutoBuyManager.Entry();
                String str = (String)((Object[])obj3)[0];
                entry.label168 = str;
                String str2 = (String)((Object[])obj3)[1];
                int i7 = (Integer)((Object[])obj3)[3];
                String str3;
                if (i7 > 1) {
                    String obj4 = String.valueOf(((Object[])obj3)[3]);
                    str3 = (" ×" + obj4);
                } else {
                    str3 = "";
                }

                String obj5 = ("" + str2 + str3);
                entry.label175 = obj5;
                String str4 = (String)((Object[])obj3)[1];
                entry.label176 = str4;
                long l6 = (Long)((Object[])obj3)[2];
                entry.stamp27 = l6;
                int i8 = (Integer)((Object[])obj3)[3];
                entry.count164 = i8;
                entry.enabled50 = false;
                ((AutoBuyManager)obj).entries19.add(entry);
            }
        } else {
            try {
                Path obj6 = ((AutoBuyManager)obj).path9;
                Charset utf8 = StandardCharsets.UTF_8;
                JsonObject asJsonObject = JsonParser.parseString(Files.readString(obj6, utf8)).getAsJsonObject();

                try {
                    AutoBuyManager.Server obj7 = AutoBuyManager.Server.valueOf(asJsonObject.get("server").getAsString());
                    ((AutoBuyManager)obj).server1 = obj7;
                } catch (RuntimeException runtimeException) {
                }

                boolean obj8;
                if (asJsonObject.has("notifications") && !asJsonObject.get("notifications").getAsBoolean()) {
                    obj8 = false;
                } else {
                    obj8 = true;
                }

                ((AutoBuyManager)obj).enabled53 = obj8;
                boolean flag = asJsonObject.has("interval");
                int i10;
                if (flag) {
                    int asInt = asJsonObject.get("interval").getAsInt();
                    int i9 = Math.min(3000, asInt);
                    i10 = Math.max(300, i9);
                } else {
                    i10 = 1200;
                }

                ((AutoBuyManager)obj).count172 = i10;
                boolean flag2 = asJsonObject.has("bought");
                long l7;
                if (flag2) {
                    l7 = asJsonObject.get("bought").getAsLong();
                } else {
                    l7 = 0L;
                }

                ((AutoBuyManager)obj).stamp32 = l7;
                boolean flag3 = asJsonObject.has("spent");
                long l8;
                if (flag3) {
                    l8 = asJsonObject.get("spent").getAsLong();
                } else {
                    l8 = 0L;
                }

                ((AutoBuyManager)obj).stamp33 = l8;
                boolean flag4 = asJsonObject.has("saved");
                long l9;
                if (flag4) {
                    l9 = asJsonObject.get("saved").getAsLong();
                } else {
                    l9 = 0L;
                }

                ((AutoBuyManager)obj).stamp34 = l9;
                boolean flag5 = asJsonObject.has("discount");
                int i12;
                if (flag5) {
                    int asInt2 = asJsonObject.get("discount").getAsInt();
                    int i11 = Math.min(95, asInt2);
                    i12 = Math.max(1, i11);
                } else {
                    i12 = 30;
                }

                ((AutoBuyManager)obj).count175 = i12;
                boolean flag6;
                if (asJsonObject.has("unitPrices") && asJsonObject.get("unitPrices").getAsBoolean()) {
                    flag6 = true;
                } else {
                    flag6 = false;
                }

                for (Object obj9 : asJsonObject.getAsJsonArray("items")) {
                    JsonObject asJsonObject3 = ((JsonElement)obj9).getAsJsonObject();
                    AutoBuyManager.Entry entry2 = new AutoBuyManager.Entry();
                    String asString3 = asJsonObject3.get("item").getAsString();
                    entry2.label168 = asString3;
                    String asString4 = asJsonObject3.get("name").getAsString();
                    entry2.label175 = asString4;
                    boolean flag7 = asJsonObject3.has("query");
                    String str5;
                    if (flag7) {
                        str5 = asJsonObject3.get("query").getAsString();
                    } else {
                        str5 = entry2.label175;
                    }

                    entry2.label176 = str5;
                    long asLong4 = asJsonObject3.get("max").getAsLong();
                    entry2.stamp27 = asLong4;
                    boolean flag8 = asJsonObject3.has("count");
                    int i13;
                    if (flag8) {
                        int asInt3 = asJsonObject3.get("count").getAsInt();
                        i13 = Math.max(1, asInt3);
                    } else {
                        i13 = 1;
                    }

                    entry2.count164 = i13;
                    boolean asBoolean2 = asJsonObject3.get("enabled").getAsBoolean();
                    entry2.enabled50 = asBoolean2;
                    boolean flag9 = asJsonObject3.has("bought");
                    int i14;
                    if (flag9) {
                        i14 = asJsonObject3.get("bought").getAsInt();
                    } else {
                        i14 = 0;
                    }

                    entry2.count165 = i14;
                    boolean flag10 = asJsonObject3.has("potion");
                    String str6;
                    if (flag10) {
                        str6 = asJsonObject3.get("potion").getAsString();
                    } else {
                        str6 = "";
                    }

                    entry2.label179 = str6;
                    boolean flag11 = asJsonObject3.has("donate");
                    String str7;
                    if (flag11) {
                        str7 = asJsonObject3.get("donate").getAsString();
                    } else {
                        str7 = "";
                    }

                    entry2.label180 = str7;
                    if (asJsonObject3.has("enchants")) {
                        for (Object obj10 : asJsonObject3.getAsJsonArray("enchants")) {
                            JsonElement obj11 = (JsonElement)obj10;
                            List list = entry2.entries18;
                            String asString5 = obj11.getAsString();
                            list.add(asString5);
                        }
                    }

                    if (!flag6 && entry2.count164 > 1) {
                        double obj12 = entry2.stamp27;
                        double d = entry2.count164;
                        long l10 = Math.round(obj12 / d);
                        long l11 = Math.max(1L, l10);
                        entry2.stamp27 = l11;
                        String str8 = entry2.label175.replaceAll("\\s*×\\d+$", "");
                        entry2.label175 = str8;
                        entry2.count164 = 1;
                    }

                    ((AutoBuyManager)obj).entries19.add(entry2);
                }

                if (asJsonObject.has("log")) {
                    for (Object obj13 : asJsonObject.getAsJsonArray("log")) {
                        JsonObject asJsonObject2 = ((JsonElement)obj13).getAsJsonObject();
                        List list2 = ((AutoBuyManager)obj).entries20;
                        long asLong = asJsonObject2.get("time").getAsLong();
                        String asString = asJsonObject2.get("item").getAsString();
                        String asString2 = asJsonObject2.get("name").getAsString();
                        long asLong2 = asJsonObject2.get("price").getAsLong();
                        boolean asBoolean = asJsonObject2.get("expensive").getAsBoolean();
                        AutoBuyManager.LogLine logLine = new AutoBuyManager.LogLine(asLong, asString, asString2, asLong2, asBoolean);
                        list2.add(logLine);
                    }
                }

                if (asJsonObject.has("market")) {
                    for (Object obj14 : asJsonObject.getAsJsonObject("market").entrySet()) {
                        Map.Entry obj15 = (Map.Entry)obj14;
                        ArrayList list3 = new ArrayList();
                        Object obj16 = obj15.getValue();

                        for (Object obj17 : ((JsonElement)obj16).getAsJsonArray()) {
                            Long asLong3 = ((JsonElement)obj17).getAsLong();
                            list3.add(asLong3);
                        }

                        if (!list3.isEmpty()) {
                            Map obj18 = ((AutoBuyManager)obj).table20;
                            Object key = obj15.getKey();
                            String str9 = (String)key;
                            obj18.put(str9, list3);
                        }
                    }

                    return;
                }
            } catch (Throwable failure2) {
                if (!(failure2 instanceof Exception utf8)) {
                    throw Exceptions.rethrow(failure2);
                }
            }
        }

    }

    public static long marketImpl(Object instance, Object obj) {
        Object obj2 = ((AutoBuyManager)instance).table20.get(obj);
        List list = (List)obj2;
        if (list != null && !list.isEmpty()) {
            long obj3 = 0L;

            for (Object obj4 : list) {
                long obj5 = (Long)obj4;
                obj3 += obj5;
            }

            double obj6 = obj3;
            double d = list.size();
            return Math.round(obj6 / d);
        } else {
            return -1L;
        }
    }

    public static Object moneyImpl(long l) {
        Locale root = Locale.ROOT;
        Object[] args = new Object[1];
        Long l2 = l;
        args[0] = l2;
        return String.format(root, "%,d", args).replace(',', ' ');
    }

    public static void onChatImpl(Object instance, Object obj) {
        if (obj != null) {
            Locale root = Locale.ROOT;
            String str = ((String)obj).toLowerCase(root);
            boolean empty = ((AutoBuyManager)instance).entries21.isEmpty();
            if (!empty
                && (str.contains("купил") || str.contains("приобрел") || str.contains("приобрёл"))
                && !str.contains("у вас")
                && !str.contains("ваш")
                && !str.contains("недостат")
                && !str.contains("не удалось")
                && !str.contains("нельзя")) {
                for (Object obj2 : ((AutoBuyManager)instance).entries21) {
                    AutoBuyManager.Pending obj3 = (AutoBuyManager.Pending)obj2;
                    if (!obj3.enabled51) {
                        obj3.enabled51 = true;
                        break;
                    }
                }

                return;
            }

            if (!((AutoBuyManager)instance).enabled54 && !((AutoBuyManager)instance).enabled56) {
                return;
            }

            if (!str.contains("afk") && !str.contains("афк") || !str.contains("недоступ") && !str.contains("режим")) {
                AutoBuyManager.Phase obj4 = ((AutoBuyManager)instance).phase8;
                AutoBuyManager.Phase hopWait = AutoBuyManager.Phase.HOP_WAIT;
                if (obj4 != hopWait) {
                    return;
                }

                if (!str.contains("кикнут")
                    && !str.contains("заполнен")
                    && !str.contains("не удалось подключ")
                    && !str.contains("уже подключ")
                    && !str.contains("server is full")
                    && !str.contains("kicked")) {
                    return;
                }

                ((AutoBuyManager)instance).enabled59 = true;
                return;
            }

            ((AutoBuyManager)instance).enabled60 = true;
        }
    }

    public static int parseDoneImpl(Object instance) {
        return ((AutoBuyManager)instance).count176;
    }

    public static Object parseItemImpl(Object instance) {
        return ((AutoBuyManager)instance).enabled56 && ((AutoBuyManager)instance).enabled57 && ((AutoBuyManager)instance).state69 != null
            ? ((AutoBuyManager.Entry)((AutoBuyManager)instance).state69).label175
            : "";
    }

    public static long parsePriceImpl(Object obj) {
        long obj2 = -1L;

        for (Object obj3 : (List)obj) {
            String obj4 = (String)obj3;
            if (obj4 != null && !obj4.isBlank()) {
                String obj5 = ((Pattern)state77).matcher(obj4).replaceAll("").replaceAll("[\\p{Zs}\\t\\r\\n]", " ").strip();
                boolean flag = ((Pattern)state79).matcher(obj5).find();
                boolean flag2 = ((Pattern)state80).matcher(obj5).find();
                boolean flag3 = ((Pattern)state78).matcher(obj5).find();
                boolean flag4 = flag3 || flag;
                if (flag4 || obj5.contains("$") || obj5.contains("₽") || obj5.contains("¤")) {
                    if (!flag2) {
                        long obj6 = calcNum59(obj5);
                        if (Long.compare(obj6, 0L) <= 0 || Long.compare(obj2, 0L) >= 0 && Long.compare(obj2, obj6) != 0) {
                            return -1L;
                        }

                        obj2 = obj6;
                    } else if (flag) {
                        return -1L;
                    }
                }
            }
        }

        return obj2;
    }

    public static Object parseResultImpl(Object instance) {
        return ((AutoBuyManager)instance).label184;
    }

    public static int parseTotalImpl(Object instance) {
        return ((AutoBuyManager)instance).entries22.size();
    }

    public static boolean parsingImpl(Object instance) {
        return ((AutoBuyManager)instance).enabled56;
    }

    public static long priceImpl(Object obj) {
        DataComponentType lore = DataComponents.LORE;
        Object obj2 = ((ItemStack)obj).get(lore);
        ItemLore itemLore = (ItemLore)obj2;
        if (itemLore == null) {
            return -1L;
        }

        ArrayList obj3 = new ArrayList();

        for (Object obj4 : itemLore.lines()) {
            String string = ((Component)obj4).getString();
            obj3.add(string);
        }

        return parsePriceImpl(obj3);
    }

    public static void removeImpl(Object instance, Object obj) {
        ((AutoBuyManager)instance).entries19.remove(obj);
        if (((AutoBuyManager)instance).state69 == obj) {
            ((AutoBuyManager)instance).state69 = null;
        }

        saveImpl(instance);
    }

    public static boolean runningImpl(Object instance) {
        return ((AutoBuyManager)instance).enabled54;
    }

    public static void saveImpl(Object instance) {
        Object obj = instance;
        JsonObject jsonObject = new JsonObject();
        String str = ((AutoBuyManager)instance).server1.name();
        jsonObject.addProperty("server", str);
        Boolean flag = ((AutoBuyManager)instance).enabled53;
        jsonObject.addProperty("notifications", flag);
        Integer i = ((AutoBuyManager)instance).count172;
        jsonObject.addProperty("interval", i);
        Long l = ((AutoBuyManager)instance).stamp32;
        jsonObject.addProperty("bought", l);
        Long l2 = ((AutoBuyManager)instance).stamp33;
        jsonObject.addProperty("spent", l2);
        Long l3 = ((AutoBuyManager)instance).stamp34;
        jsonObject.addProperty("saved", l3);
        Boolean flag2 = true;
        jsonObject.addProperty("unitPrices", flag2);
        Integer i2 = ((AutoBuyManager)instance).count175;
        jsonObject.addProperty("discount", i2);
        JsonArray jsonArray = new JsonArray();

        for (Object obj2 : ((AutoBuyManager)instance).entries19) {
            AutoBuyManager.Entry obj3 = (AutoBuyManager.Entry)obj2;
            JsonObject jsonObject4 = new JsonObject();
            String str2 = obj3.label168;
            jsonObject4.addProperty("item", str2);
            String str3 = obj3.label175;
            jsonObject4.addProperty("name", str3);
            String str4 = obj3.label176;
            jsonObject4.addProperty("query", str4);
            if (!obj3.label179.isEmpty()) {
                String obj4 = obj3.label179;
                jsonObject4.addProperty("potion", obj4);
            }

            if (!obj3.label180.isEmpty()) {
                String obj5 = obj3.label180;
                jsonObject4.addProperty("donate", obj5);
            }

            Long obj6 = obj3.stamp27;
            jsonObject4.addProperty("max", obj6);
            Integer i3 = obj3.count164;
            jsonObject4.addProperty("count", i3);
            Boolean flag3 = obj3.enabled50;
            jsonObject4.addProperty("enabled", flag3);
            Integer i4 = obj3.count165;
            jsonObject4.addProperty("bought", i4);
            JsonArray jsonArray4 = new JsonArray();
            List list = obj3.entries18;
            Objects.requireNonNull(jsonArray4);
            Consumer consumer = resolveConsumer13(jsonArray4);
            list.forEach(consumer);
            jsonObject4.add("enchants", jsonArray4);
            jsonArray.add(jsonObject4);
        }

        jsonObject.add("items", jsonArray);
        JsonArray jsonArray2 = new JsonArray();

        for (Object obj7 : ((AutoBuyManager)instance).entries20) {
            AutoBuyManager.LogLine obj8 = (AutoBuyManager.LogLine)obj7;
            JsonObject jsonObject3 = new JsonObject();
            Long timeResult = AutoBuyManager.LogLine.timeImpl(obj8);
            jsonObject3.addProperty("time", timeResult);
            Object itemResult = AutoBuyManager.LogLine.itemImpl(obj8);
            jsonObject3.addProperty("item", (String)itemResult);
            Object nameResult = AutoBuyManager.LogLine.nameImpl(obj8);
            jsonObject3.addProperty("name", (String)nameResult);
            Long priceResult = AutoBuyManager.LogLine.priceImpl(obj8);
            jsonObject3.addProperty("price", priceResult);
            Boolean tooExpensiveResult = AutoBuyManager.LogLine.tooExpensiveImpl(obj8);
            jsonObject3.addProperty("expensive", tooExpensiveResult);
            jsonArray2.add(jsonObject3);
        }

        jsonObject.add("log", jsonArray2);
        JsonObject jsonObject2 = new JsonObject();

        for (Object obj9 : ((AutoBuyManager)instance).table20.entrySet()) {
            Map.Entry obj10 = (Map.Entry)obj9;
            JsonArray jsonArray3 = new JsonArray();
            Object obj11 = obj10.getValue();
            List list2 = (List)obj11;
            Objects.requireNonNull(jsonArray3);
            Consumer consumer2 = resolveConsumer19(jsonArray3);
            list2.forEach(consumer2);
            Object key = obj10.getKey();
            String str5 = (String)key;
            jsonObject2.add(str5, jsonArray3);
        }

        jsonObject.add("market", jsonObject2);
        long l4 = System.currentTimeMillis();
        ((AutoBuyManager)instance).stamp31 = l4;
        ((AutoBuyManager)instance).enabled52 = false;

        try {
            Path parent = ((AutoBuyManager)obj).path9.getParent();
            FileAttribute[] fileAttributeArr = new FileAttribute[0];
            Files.createDirectories(parent, fileAttributeArr);
            Path path = ((AutoBuyManager)obj).path9;
            String str6 = new GsonBuilder().setPrettyPrinting().create().toJson(jsonObject);
            Charset utf8 = StandardCharsets.UTF_8;
            OpenOption[] openOptionArr = new OpenOption[0];
            Files.writeString(path, str6, utf8, openOptionArr);
        } catch (Throwable failure) {
            if (!(failure instanceof Exception ex)) {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public static long scaledImpl(long l, int i, int i2) {
        double obj = l;
        double d = Math.max(1, i);
        double d2 = obj / d;
        double d3 = Math.max(1, i2);
        return Math.round(d2 * d3);
    }

    public static void serverImpl(Object instance, Object obj) {
        if (obj != null) {
            AutoBuyManager.Server obj2 = ((AutoBuyManager)instance).server1;
            if (obj != obj2) {
                ((AutoBuyManager)instance).server1 = (AutoBuyManager.Server)obj;
                saveImpl(instance);
                return;
            }
        }
    }

    public static Object resolveObject699(Object obj) {
        if (obj != null) {
            Item air = Items.AIR;
            if (obj != air && ((Item)obj).builtInRegistryHolder().areComponentsBound()) {
                return new ItemStack((ItemLike)obj);
            }
        }

        return ItemStack.EMPTY;
    }

    public static void startImpl(Object instance) {
        if (!((AutoBuyManager)instance).enabled54) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player != null && !evalCheck294(minecraft.player)) {
                ((AutoBuyManager)instance).label183 = "Нужен камень в хотбаре";
                MutableComponent component = Component.literal("Положите камень в хотбар: без него AutoBuy не запускается");
                ChatFormatting red = ChatFormatting.RED;
                MutableComponent component2 = component.withStyle(red);
                execStep331(minecraft, component2);
                if (((AutoBuyManager)instance).enabled53) {
                    NotificationsHudWidget.push("AutoBuy: нужен камень в хотбаре", "alert");
                }

                return;
            }

            ((AutoBuyManager)instance).enabled54 = true;
            ((AutoBuyManager)instance).stamp42 = 0L;
            long l = System.currentTimeMillis();
            long l2 = runStep21(400L, 900L);
            long l3 = l + l2;
            ((AutoBuyManager)instance).stamp41 = l3;
            ((AutoBuyManager)instance).enabled55 = false;
            ((AutoBuyManager)instance).stamp44 = 0L;
            long l4 = System.currentTimeMillis();
            ((AutoBuyManager)instance).stamp35 = l4;
            if (!((AutoBuyManager)instance).enabled56) {
                AutoBuyManager.Phase search = AutoBuyManager.Phase.SEARCH;
                ((AutoBuyManager)instance).phase8 = search;
                AutoBuyManager.Intent auction = AutoBuyManager.Intent.AUCTION;
                ((AutoBuyManager)instance).intent1 = auction;
                ((AutoBuyManager)instance).stamp38 = 0L;
            }

            ((AutoBuyManager)instance).enabled58 = false;
            ((AutoBuyManager)instance).count183 = 0;
            long l5 = System.currentTimeMillis();
            long l6 = runStep21(50000L, 65000L);
            long l7 = l5 + l6;
            ((AutoBuyManager)instance).stamp58 = l7;
            ((AutoBuyManager)instance).label183 = "";
            if (!((AutoBuyManager)instance).enabled56 && evalCheck402(instance)) {
                execStep680(instance, true);
            }
        }
    }

    public static void startParseImpl(Object instance) {
        execStep680(instance, false);
    }

    public static Object statusImpl(Object instance) {
        return ((AutoBuyManager)instance).label183;
    }

    public static void stopImpl(Object instance) {
        if (((AutoBuyManager)instance).enabled54) {
            AutoBuyManager.Phase obj = ((AutoBuyManager)instance).phase8;
            AutoBuyManager.Phase walk = AutoBuyManager.Phase.WALK;
            if (obj == walk && !((AutoBuyManager)instance).enabled56) {
                execStep10(instance);
            }

            long obj2 = ((AutoBuyManager)instance).stamp36;
            long l = System.currentTimeMillis();
            long l2 = ((AutoBuyManager)instance).stamp35;
            long l3 = l - l2;
            long l4 = obj2 + l3;
            ((AutoBuyManager)instance).stamp36 = l4;
            ((AutoBuyManager)instance).enabled54 = false;
            Minecraft minecraft = Minecraft.getInstance();
            execStep773(instance, minecraft);
            ((AutoBuyManager)instance).enabled55 = false;
            ((AutoBuyManager)instance).stamp44 = 0L;
            if (!((AutoBuyManager)instance).enabled56) {
                AutoBuyManager.Phase search = AutoBuyManager.Phase.SEARCH;
                ((AutoBuyManager)instance).phase8 = search;
                ((AutoBuyManager)instance).state69 = null;
            }

            ((AutoBuyManager)instance).state70 = null;
            ((AutoBuyManager)instance).label183 = "";
            if (((AutoBuyManager)instance).enabled52) {
                saveImpl(instance);
            }
        }
    }

    public static void execStep467(Object obj) {
        if (((AutoBuyManager)obj).enabled54) {
            stopImpl(obj);
        } else {
            startImpl(obj);
        }
    }

    public static Object resolveObject216(Object obj, Object obj2) {
        Object keyResult = ItemHelperGoods.keyImpl(obj2);
        Object findResult = findImpl(obj, keyResult);
        if (findResult != null && ((AutoBuyManager.Entry)findResult).enabled50) {
            ((AutoBuyManager.Entry)findResult).enabled50 = false;
            if (((AutoBuyManager)obj).state69 == findResult) {
                ((AutoBuyManager)obj).state69 = null;
            }

            saveImpl(obj);
            return null;
        } else {
            if (findResult == null) {
                findResult = new AutoBuyManager.Entry();
                String str = ((ItemHelperGoods)obj2).label203;
                ((AutoBuyManager.Entry)findResult).label168 = str;
                String str2 = ((ItemHelperGoods)obj2).label204;
                ((AutoBuyManager.Entry)findResult).label179 = str2;
                ItemHelperDonate donate = ((ItemHelperGoods)obj2).donate1;
                String str3;
                if (donate == null) {
                    str3 = "";
                } else {
                    str3 = ((ItemHelperGoods)obj2).donate1.label191;
                }

                ((AutoBuyManager.Entry)findResult).label180 = str3;
                List list = ((AutoBuyManager.Entry)findResult).entries18;
                List list2 = ((ItemHelperGoods)obj2).entries26;
                list.addAll(list2);
                Object nameResult = ItemHelperGoods.nameImpl(obj2);
                ((AutoBuyManager.Entry)findResult).label175 = (String)nameResult;
                Object queryResult = ItemHelperGoods.queryImpl(obj2);
                ((AutoBuyManager.Entry)findResult).label176 = (String)queryResult;
                ((AutoBuyManager.Entry)findResult).stamp27 = 0L;
                ((AutoBuyManager)obj).entries19.add(findResult);
            }

            ((AutoBuyManager.Entry)findResult).enabled50 = true;
            saveImpl(obj);
            return findResult;
        }
    }

    public static int runStep373(Object obj) {
        Object obj2 = obj;
        ArrayList list = new ArrayList();
        int i = ((ChestMenu)obj).getRowCount() * 9;
        int i2 = ((ChestMenu)obj).slots.size();
        int i3 = Math.min(i, i2);

        for (int i4 = 0; i4 < i3; i4++) {
            ItemStack item = ((ChestMenu)obj2).getSlot(i4).getItem();
            if (!item.isEmpty() && Long.compare(priceImpl(item), 0L) <= 0) {
                String string = item.getHoverName().getString();
                Locale root = Locale.ROOT;
                String str = string.toLowerCase(root).strip();
                String str2 = ((String)cyrillicImpl(str)).replaceAll("[^\\p{L}\\p{N}]+", " ").strip();
                if (!str2.contains("отмен")
                    && !str2.contains("вернут")
                    && !str2.contains("отказ")
                    && !str2.contains("назад")
                    && !str2.contains("обнов")
                    && !str.contains("cancel")) {
                    boolean obj7;
                    label60: {
                        ColorCollection stainedGlassPane = Items.STAINED_GLASS_PANE;
                        DyeColor lime = DyeColor.LIME;
                        Object obj3 = stainedGlassPane.pick(lime);
                        Item item2 = (Item)obj3;
                        if (!item.is(item2)) {
                            ColorCollection stainedGlassPane2 = Items.STAINED_GLASS_PANE;
                            DyeColor green = DyeColor.GREEN;
                            Object obj4 = stainedGlassPane2.pick(green);
                            Item item3 = (Item)obj4;
                            if (!item.is(item3)) {
                                ColorCollection dye = Items.DYE;
                                DyeColor lime2 = DyeColor.LIME;
                                Object obj5 = dye.pick(lime2);
                                Item item4 = (Item)obj5;
                                if (!item.is(item4)) {
                                    Item emerald = Items.EMERALD;
                                    if (!item.is(emerald)) {
                                        ColorCollection concrete = Items.CONCRETE;
                                        DyeColor lime3 = DyeColor.LIME;
                                        Object obj6 = concrete.pick(lime3);
                                        Item item5 = (Item)obj6;
                                        if (!item.is(item5)) {
                                            obj7 = false;
                                            break label60;
                                        }
                                    }
                                }
                            }
                        }

                        obj7 = true;
                    }

                    if (!str2.contains("купить") && !str2.contains("подтверд")) {
                        boolean obj8 = str2.equals("да");
                        if (!obj8
                            && (!obj7 || !str2.contains("куп"))
                            && !str.startsWith("✔")
                            && !str.startsWith("✓")
                            && !str.contains("buy")
                            && !str.contains("confirm")) {
                            continue;
                        }
                    }

                    Integer obj9 = i4;
                    list.add(obj9);
                }
            }
        }

        if (list.isEmpty()) {
            return -1;
        }

        ThreadLocalRandom obj10 = ThreadLocalRandom.current();
        int i5 = list.size();
        int i6 = obj10.nextInt(i5);
        Object obj11 = list.get(i6);
        return (Integer)obj11;
    }

    public static void execStep681(Object obj, Object obj2) {
        if (((AutoBuyManager)obj).enabled54) {
            execStep712(obj, obj2);
        }

        if (((AutoBuyManager)obj).enabled54 || ((AutoBuyManager)obj).enabled56) {
            execStep829(obj, obj2, true);
        }
    }

    public static long runStep21(long l, long l2) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();
        long l3 = l2 + 1L;
        return obj.nextLong(l, l3);
    }

    public static boolean runStep137(Object obj) {
        DataComponentType lore = DataComponents.LORE;
        Object obj2 = ((ItemStack)obj).get(lore);
        ItemLore itemLore = (ItemLore)obj2;
        if (itemLore == null) {
            return false;
        }

        Iterator obj3 = itemLore.lines().iterator();

        boolean flag;
        do {
            if (!obj3.hasNext()) {
                return false;
            }

            Object obj4 = obj3.next();
            String string = ((Component)obj4).getString();
            Locale root = Locale.ROOT;
            String str = string.toLowerCase(root);
            if (str.contains("не актуал")
                || str.contains("продано")
                || str.contains("истёк")
                || str.contains("истек")
                || str.contains("снят с продажи")
                || str.contains("expired")) {
                break;
            }

            flag = str.contains("sold");
        } while (!flag);

        return true;
    }

    public static void execStep689(Object obj) {
        if (((AutoBuyManager)obj).enabled56) {
            ((AutoBuyManager)obj).enabled56 = false;
            int i = ((AutoBuyManager)obj).count177;
            int i2 = ((AutoBuyManager)obj).entries22.size();
            String str = ("Остановлен: " + i + " из " + i2);
            ((AutoBuyManager)obj).label184 = str;
        }
    }

    public static void execStep64(Object obj, Object obj2) {
        if (((AutoBuyManager)obj).enabled54) {
            long obj3 = System.nanoTime();
            long l = ((AutoBuyManager)obj).stamp44;
            if (Long.compare(obj3 - l, 120000000L) > 0) {
                execStep712(obj, obj2);
            }
        }

        execStep829(obj, obj2, false);
    }

    public static void execStep10(Object obj) {
        Options options = Minecraft.getInstance().options;
        if (((AutoBuyManager)obj).count186 == 1) {
            options.keyUp.setDown(false);
        }

        if (((AutoBuyManager)obj).count186 == 3) {
            options.keyDown.setDown(false);
        }

        ((AutoBuyManager)obj).count186 = 0;
    }

    public static Object resolveObject254(Object obj) {
        return ((String)obj).replaceAll("§.", "").strip();
    }

    public static long calcNum59(Object obj) {
        Matcher obj2 = ((Pattern)state81).matcher((CharSequence)obj);
        if (!obj2.find()) {
            return -1L;
        }

        int obj3 = obj2.start();
        int i = obj2.end();
        String str = obj2.group().strip();
        if (obj3 > 0) {
            int l = obj3 - 1;
            if (Character.isLetterOrDigit(((String)obj).charAt(l))) {
                return -1L;
            }
        }

        Object obj4 = state82;
        String str2 = ((String)obj).substring(0, obj3);
        if (!((Pattern)obj4).matcher(str2).find() && !obj2.find()) {
            String obj5 = ((String)obj).substring(i).strip();
            Locale root = Locale.ROOT;
            String str3 = obj5.toLowerCase(root);
            int i2 = str.length() - 1;
            char ch = Character.toLowerCase(str.charAt(i2));
            if (ch == 'k' || ch == 1082 || ch == 'm' || ch == 1084) {
                int obj6 = ((String)obj).length();
                if (i < obj6 && Character.isLetter(((String)obj).charAt(i))) {
                    int obj7 = str.length() - 1;
                    str3 = ("" + str.charAt(obj7) + str3);
                    int i3 = str.length() - 1;
                    str = str.substring(0, i3).strip();
                }
            }

            if (!str3.isEmpty() && !str3.matches("(?:[$₽¤]|р\\.?|rub(?:les)?|монет(?:а|ы)?|монеты|coins?)")) {
                return -1L;
            }

            if (!str.startsWith("+") && !str.startsWith("-") && !str.startsWith("−")) {
                int obj8 = str.length() - 1;
                char ch2 = Character.toLowerCase(str.charAt(obj8));

                long l = switch (ch2) {
                    case 'k', 'к' -> 1000L;
                    case 'm', 'м' -> 1000000L;
                    default -> 1L;
                };
                if (Long.compare(l, 1L) != 0) {
                    int obj9 = str.length() - 1;
                    str = str.substring(0, obj9).strip();
                }

                try {
                    if (Long.compare(l, 1L) == 0) {
                        return !((Pattern)state83).matcher(str).matches() && !((Pattern)state84).matcher(str).matches()
                            ? -1L
                            : Long.parseLong(str.replace(",", "").replace(".", "").replace(" ", ""));
                    }

                    if (str.matches("[0-9]{1,3},[0-9]{3}")) {
                        return -1L;
                    }

                    boolean obj10 = ((Pattern)state85).matcher(str).matches();
                    String str4;
                    if (obj10) {
                        str4 = str.replace(',', '.');
                    } else {
                        if (!((Pattern)state83).matcher(str).matches()) {
                            return -1L;
                        }

                        str4 = str.replace(",", "").replace(" ", "");
                    }

                    BigDecimal bigDecimal = new BigDecimal(str4);
                    BigDecimal bigDecimal2 = BigDecimal.valueOf(l);
                    return bigDecimal.multiply(bigDecimal2).longValueExact();
                } catch (NumberFormatException | ArithmeticException failure) {
                    return -1L;
                }
            } else {
                return -1L;
            }
        } else {
            return -1L;
        }

    }

    public static void execStep331(Object obj, Object obj2) {
        ChatComponent chat = ((Minecraft)obj).gui.hud.getChat();
        MutableComponent component = Component.empty();
        MutableComponent component2 = Component.literal("[");
        ChatFormatting darkGray = ChatFormatting.DARK_GRAY;
        MutableComponent component3 = component2.withStyle(darkGray);
        MutableComponent component4 = component.append(component3);
        MutableComponent component5 = Component.literal("AutoBuy");
        ChatFormatting aqua = ChatFormatting.AQUA;
        MutableComponent component6 = component5.withStyle(aqua);
        MutableComponent component7 = component4.append(component6);
        MutableComponent component8 = Component.literal("] ");
        ChatFormatting darkGray2 = ChatFormatting.DARK_GRAY;
        MutableComponent component9 = component8.withStyle(darkGray2);
        MutableComponent component10 = component7.append(component9).append((Component)obj2);
        chat.addClientSystemMessage(component10);
    }

    public static boolean evalCheck294(Object obj) {
        if (calcNum38(obj) >= 0) {
            return true;
        }

        ItemStack offhandItem = ((Player)obj).getOffhandItem();
        Item stone = Items.STONE;
        return offhandItem.is(stone);
    }

    public static void execStep680(Object obj, boolean flag) {
        Object obj2 = obj;
        boolean flag2 = flag;
        ((AutoBuyManager)obj).entries22.clear();

        for (Object obj3 : ((AutoBuyManager)obj).entries19) {
            AutoBuyManager.Entry obj4 = (AutoBuyManager.Entry)obj3;
            if (obj4.enabled50 && (!flag2 || Long.compare(obj4.stamp27, 0L) <= 0)) {
                ((AutoBuyManager)obj2).entries22.add(obj4);
            }
        }

        ((AutoBuyManager)obj2).count177 = 0;
        ((AutoBuyManager)obj2).count176 = 0;
        if (((AutoBuyManager)obj2).entries22.isEmpty()) {
            ((AutoBuyManager)obj2).label184 = "Список покупок пуст";
        } else {
            ((AutoBuyManager)obj2).enabled56 = true;
            ((AutoBuyManager)obj2).label184 = "";
            AutoBuyManager.Phase phase = ((AutoBuyManager)obj2).phase8;
            AutoBuyManager.Phase search = AutoBuyManager.Phase.SEARCH;
            if (phase == search) {
                ((AutoBuyManager)obj2).stamp38 = 0L;
            }
        }
    }

    public static Object resolveObject531(Object obj) {
        Object obj2 = obj;
        ArrayList list = new ArrayList();
        int length = Array.getLength(obj);

        for (int i = 0; i < length; i++) {
            Object obj3 = ((Object[])obj2)[i];
            int i2 = ((int[])obj3)[0];

            while (true) {
                int obj4 = ((int[])obj3)[1];
                if (i2 > obj4) {
                    break;
                }

                Integer obj5 = i2;
                list.add(obj5);
                i2++;
            }
        }

        Stream obj6 = list.stream();
        ToIntFunction toIntFunction = resolveToIntFunction9();
        return obj6.mapToInt(toIntFunction).toArray();

    }

    public static void execStep712(Object obj, Object obj2) {
        LocalPlayer player = ((Minecraft)obj2).player;
        long l = System.nanoTime();
        if (((AutoBuyManager)obj).enabled54 && player != null) {
            int obj3 = Long.compare(((AutoBuyManager)obj).stamp44, 0L);
            float f;
            if (obj3 == 0) {
                f = 0.016F;
            } else {
                long obj4 = ((AutoBuyManager)obj).stamp44;
                float f2 = (float)(l - obj4) / 1.0E9F;
                f = Math.min(0.1F, f2);
            }

            ((AutoBuyManager)obj).stamp44 = l;
            long l2 = System.currentTimeMillis();
            ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
            float f3 = f * 60.0F;
            float f4 = Math.min(1.0F, f3);
            if (!((AutoBuyManager)obj).enabled55) {
                long obj5 = ((AutoBuyManager)obj).stamp43;
                if (Long.compare(l2, obj5) < 0) {
                    double obj6 = (threadLocalRandom.nextFloat() - 0.5F) * 0.6F * f4 / 0.15;
                    double d = (threadLocalRandom.nextFloat() - 0.5F) * 0.4F * f4 / 0.15;
                    player.turn(obj6, d);
                    return;
                }

                boolean obj7 = threadLocalRandom.nextBoolean();
                float f5;
                if (obj7) {
                    f5 = 1.0F;
                } else {
                    f5 = -1.0F;
                }

                float obj8 = threadLocalRandom.nextFloat();
                int i = obj8 != 0.3F ? (!Float.isNaN(obj8) && !Float.isNaN(0.3F) ? Float.compare(obj8, 0.3F) : 1) : 0;
                boolean flag = i < 0;
                float f6;
                if (flag) {
                    float obj9 = threadLocalRandom.nextFloat() * 70.0F;
                    f6 = 360.0F + obj9;
                } else {
                    float obj10 = threadLocalRandom.nextFloat() * 170.0F;
                    f6 = 35.0F + obj10;
                }

                float obj11 = f5 * f6;
                float f7 = player.getYRot() + obj11;
                ((AutoBuyManager)obj).ratio218 = f7;
                float f8 = -40.0F;
                float f9 = threadLocalRandom.nextFloat() * 85.0F;
                float f10 = f8 + f9;
                ((AutoBuyManager)obj).ratio219 = f10;
                float f11;
                if (flag) {
                    float obj12 = threadLocalRandom.nextFloat() * 280.0F;
                    f11 = 420.0F + obj12;
                } else {
                    float obj13 = threadLocalRandom.nextFloat() * 240.0F;
                    f11 = 160.0F + obj13;
                }

                ((AutoBuyManager)obj).ratio220 = f11;
                float f12 = threadLocalRandom.nextFloat() * 0.65F;
                float f13 = 0.15F + f12;
                ((AutoBuyManager)obj).ratio221 = f13;
                ((AutoBuyManager)obj).enabled55 = true;
            }

            float obj14 = ((AutoBuyManager)obj).ratio218;
            float yRot = player.getYRot();
            float f14 = obj14 - yRot;
            float f15 = ((AutoBuyManager)obj).ratio219;
            float xRot = player.getXRot();
            float f16 = f15 - xRot;
            float f17 = (float)Math.exp(-6.0F * f);
            float f18 = 1.0F - f17;
            float f19 = ((AutoBuyManager)obj).ratio220 * f;
            float f20 = -f19;
            float f21 = f14 * f18;
            float f22 = Math.min(f19, f21);
            float f23 = Math.max(f20, f22);
            float f24 = -f19 * 0.6F;
            float f25 = f19 * 0.6F;
            float f26 = f16 * f18;
            float f27 = Math.min(f25, f26);
            float f28 = Math.max(f24, f27);
            float f29 = (threadLocalRandom.nextFloat() - 0.5F) * 2.0F;
            float f30 = ((AutoBuyManager)obj).ratio221;
            float f31 = f29 * f30 * f4;
            float f32 = f23 + f31;
            float f33 = (threadLocalRandom.nextFloat() - 0.5F) * 2.0F;
            float f34 = ((AutoBuyManager)obj).ratio221;
            float f35 = f33 * f34 * f4;
            float f36 = f28 + f35;
            double d2 = f32 / 0.15;
            double d3 = f36 / 0.15;
            player.turn(d2, d3);
            float f37 = Math.abs(f14);
            int i2 = f37 != 2.0F ? (!Float.isNaN(f37) && !Float.isNaN(2.0F) ? Float.compare(f37, 2.0F) : 1) : 0;
            if (i2 < 0) {
                float obj15 = Math.abs(f16);
                int i3 = obj15 != 2.0F ? (!Float.isNaN(obj15) && !Float.isNaN(2.0F) ? Float.compare(obj15, 2.0F) : 1) : 0;
                if (i3 < 0) {
                    ((AutoBuyManager)obj).enabled55 = false;
                    long l3 = runStep21(80L, 450L);
                    long l4 = l2 + l3;
                    ((AutoBuyManager)obj).stamp43 = l4;
                }
            }
        } else {
            ((AutoBuyManager)obj).stamp44 = 0L;
            ((AutoBuyManager)obj).enabled55 = false;
        }
    }

    public static void execStep773(Object obj, Object obj2) {
        LocalPlayer player = ((Minecraft)obj2).player;
        if (player != null && ((Minecraft)obj2).getConnection() != null && ((Minecraft)obj2).gameMode != null && ((AutoBuyManager)obj).count174 >= 0) {
            ItemStack offhandItem = player.getOffhandItem();
            Item stone = Items.STONE;
            if (offhandItem.is(stone)) {
                Screen obj3 = ((Minecraft)obj2).gui.screen();
                boolean flag = obj3 instanceof AbstractContainerScreen;
                if (flag) {
                    AbstractContainerScreen obj4 = (AbstractContainerScreen)obj3;
                    AbstractContainerMenu menu = obj4.getMenu();
                    int i = ((AutoBuyManager)obj).count174;
                    int i2 = calcNum47(menu, player, i);
                    if (i2 >= 0) {
                        MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                        AbstractContainerMenu menu2 = obj4.getMenu();
                        int containerId = menu2.containerId;
                        ContainerInput swap = ContainerInput.SWAP;
                        gameMode.handleContainerInput(containerId, i2, 40, swap, player);
                    }
                } else if (obj3 == null) {
                    int selectedSlot = player.getInventory().getSelectedSlot();
                    int i3 = ((AutoBuyManager)obj).count174;
                    if (selectedSlot == i3) {
                        ClientPacketListener connection = ((Minecraft)obj2).getConnection();
                        Action swapItemWithOffhand = Action.SWAP_ITEM_WITH_OFFHAND;
                        BlockPos zero = BlockPos.ZERO;
                        Direction down = Direction.DOWN;
                        ServerboundPlayerActionPacket serverboundPlayerActionPacket = new ServerboundPlayerActionPacket(swapItemWithOffhand, zero, down);
                        connection.send(serverboundPlayerActionPacket);
                    }
                }

                return;
            }
        }
    }

    public static void execStep829(Object obj, Object obj2, boolean flag) {
        Object obj3 = obj;
        boolean flag2 = flag;
        if (!flag2 && ((Minecraft)obj2).player != null && !((AutoBuyManager)obj).entries21.isEmpty()) {
            long obj4 = System.currentTimeMillis();
            execStep834(obj, obj2, obj4);
        }

        if (!((AutoBuyManager)obj).enabled54 && !((AutoBuyManager)obj).enabled56) {
            AutoBuyManager.Phase obj5 = ((AutoBuyManager)obj).phase8;
            AutoBuyManager.Phase walk = AutoBuyManager.Phase.WALK;
            if (obj5 == walk) {
                execStep10(obj);
                AutoBuyManager.Phase search = AutoBuyManager.Phase.SEARCH;
                ((AutoBuyManager)obj).phase8 = search;
            }
        } else {
            long obj6 = System.currentTimeMillis();
            if (((Minecraft)obj2).player != null && ((Minecraft)obj2).getConnection() != null && ((Minecraft)obj2).gameMode != null) {
                Screen obj9 = ((Minecraft)obj2).gui.screen();
                if (((AutoBuyManager)obj).enabled54 && !flag2) {
                    if (!evalCheck188(obj, obj2, obj6)) {
                        return;
                    }

                    execStep810(obj, obj2, obj9, obj6);
                }

                long obj10 = ((AutoBuyManager)obj).stamp38;
                if (Long.compare(obj6, obj10) >= 0) {
                    label476: {
                        if (((AutoBuyManager)obj).enabled60) {
                            AutoBuyManager.Phase obj11 = ((AutoBuyManager)obj).phase8;
                            AutoBuyManager.Phase waitOpen = AutoBuyManager.Phase.WAIT_OPEN;
                            if (obj11 == waitOpen) {
                                break label476;
                            }

                            AutoBuyManager.Phase obj12 = ((AutoBuyManager)obj).phase8;
                            AutoBuyManager.Phase hopWait = AutoBuyManager.Phase.HOP_WAIT;
                            if (obj12 == hopWait) {
                                break label476;
                            }
                        }

                        int obj13 = ((AutoBuyManager)obj).phase8.ordinal();
                        switch (obj13) {
                            case 0:
                                if (flag2) {
                                    return;
                                }

                                boolean obj17;
                                label415: {
                                    AutoBuyManager.Intent obj14 = ((AutoBuyManager)obj).intent1;
                                    AutoBuyManager.Intent arena = AutoBuyManager.Intent.ARENA;
                                    if (obj14 != arena) {
                                        AutoBuyManager.Intent obj15 = ((AutoBuyManager)obj).intent1;
                                        AutoBuyManager.Intent shop = AutoBuyManager.Intent.SHOP;
                                        if (obj15 != shop) {
                                            AutoBuyManager.Intent obj16 = ((AutoBuyManager)obj).intent1;
                                            AutoBuyManager.Intent hop = AutoBuyManager.Intent.HOP;
                                            if (obj16 != hop) {
                                                obj17 = false;
                                                break label415;
                                            }
                                        }
                                    }

                                    obj17 = true;
                                }

                                label467: {
                                    if (obj9 != null && !evalCheck55(obj9)) {
                                        if (!obj17) {
                                            break label467;
                                        }

                                        boolean obj18 = obj9 instanceof AbstractContainerScreen;
                                        if (!obj18) {
                                            break label467;
                                        }
                                    }

                                    AutoBuyManager.Intent obj19 = ((AutoBuyManager)obj).intent1;
                                    AutoBuyManager.Intent arena2 = AutoBuyManager.Intent.ARENA;
                                    String str;
                                    if (obj19 == arena2) {
                                        str = "/darena";
                                        ((AutoBuyManager)obj).label183 = "Смена анархии: /darena";
                                    } else {
                                        AutoBuyManager.Intent obj20 = ((AutoBuyManager)obj).intent1;
                                        AutoBuyManager.Intent shop2 = AutoBuyManager.Intent.SHOP;
                                        if (obj20 == shop2) {
                                            str = "/shop";
                                            ((AutoBuyManager)obj).label183 = "Смена анархии: /shop";
                                        } else {
                                            AutoBuyManager.Intent obj21 = ((AutoBuyManager)obj).intent1;
                                            AutoBuyManager.Intent hop2 = AutoBuyManager.Intent.HOP;
                                            if (obj21 == hop2 && ((AutoBuyManager)obj).count184 > 0) {
                                                int obj22 = ((AutoBuyManager)obj).count184;
                                                str = ("/an" + obj22);
                                                int i2 = ((AutoBuyManager)obj).count184;
                                                String str2 = ("Переход на анархию " + i2);
                                                ((AutoBuyManager)obj).label183 = str2;
                                            } else if (((AutoBuyManager)obj).enabled56) {
                                                ((AutoBuyManager)obj).enabled57 = true;
                                                Object obj23 = resolveObject680(obj);
                                                if (obj23 == null) {
                                                    execStep117(obj);
                                                    return;
                                                }

                                                ((AutoBuyManager)obj).state69 = obj23;
                                                AutoBuyManager.Intent parse = AutoBuyManager.Intent.PARSE;
                                                ((AutoBuyManager)obj).intent1 = parse;
                                                String str3 = ((AutoBuyManager.Entry)obj23).label176;
                                                str = ("/ah search " + str3);
                                                String str4 = ((AutoBuyManager.Entry)obj23).label175;
                                                String str5 = ("Парсинг: " + str4);
                                                ((AutoBuyManager)obj).label183 = str5;
                                            } else {
                                                ((AutoBuyManager)obj).enabled57 = false;
                                                AutoBuyManager.Intent auction = AutoBuyManager.Intent.AUCTION;
                                                ((AutoBuyManager)obj).intent1 = auction;
                                                if (!evalCheck48(obj)) {
                                                    ((AutoBuyManager)obj).label183 = "Нет предметов с ценой";
                                                    return;
                                                }

                                                boolean obj24 = obj9 instanceof ContainerScreen;
                                                if (obj24) {
                                                    AbstractContainerMenu menu = ((ContainerScreen)obj9).getMenu();
                                                    if (!((List)resolveObject706((ChestMenu)menu)).isEmpty()) {
                                                        execStep927(obj, obj6);
                                                        return;
                                                    }
                                                }

                                                str = "/ah";
                                                ((AutoBuyManager)obj).label183 = "Открываю аукцион";
                                            }
                                        }
                                    }

                                    boolean obj25 = obj9 instanceof AbstractContainerScreen;
                                    int i3;
                                    if (obj25) {
                                        AbstractContainerMenu menu2 = ((AbstractContainerScreen)obj9).getMenu();
                                        i3 = menu2.containerId;
                                    } else {
                                        i3 = -1;
                                    }

                                    ((AutoBuyManager)obj).count178 = i3;
                                    long l2 = runStep21(90L, 170L);
                                    if (obj9 != null) {
                                        ((Minecraft)obj2).player.closeContainer();
                                        l2 = runStep21(120L, 220L);
                                    }

                                    ((AutoBuyManager)obj).label186 = str;
                                    ((AutoBuyManager)obj).count179 = 0;
                                    AutoBuyManager.Intent intent = ((AutoBuyManager)obj).intent1;
                                    AutoBuyManager.Intent parse2 = AutoBuyManager.Intent.PARSE;
                                    if (intent == parse2) {
                                        int obj26 = ((AutoBuyManager)obj).count187 - 1;
                                        ((AutoBuyManager)obj).count187 = obj26;
                                        if (obj26 <= 0) {
                                            int obj27 = (int)runStep21(2L, 5L);
                                            ((AutoBuyManager)obj).count187 = obj27;
                                            execStep610(obj, obj6, l2);
                                            return;
                                        }
                                    }

                                    AutoBuyManager.Phase type = AutoBuyManager.Phase.TYPE;
                                    execStep788(obj, type, obj6);
                                    long l3 = obj6 + l2;
                                    ((AutoBuyManager)obj).stamp45 = l3;
                                    break;
                                }

                                ((AutoBuyManager)obj).label183 = "Ожидание: закройте меню";
                                return;
                            case 1:
                                long obj28 = ((AutoBuyManager)obj).stamp45;
                                if (Long.compare(obj6, obj28) < 0) {
                                    return;
                                }

                                int obj29 = ((AutoBuyManager)obj).count179;
                                int i4 = ((AutoBuyManager)obj).label186.length();
                                if (obj29 < i4) {
                                    int obj30 = ((AutoBuyManager)obj).count179 + 1;
                                    ((AutoBuyManager)obj).count179 = obj30;
                                    String str6 = ((AutoBuyManager)obj).label186;
                                    int i5 = ((AutoBuyManager)obj).count179;
                                    String str7 = str6.substring(0, i5);
                                    execStep583(obj2, str7);
                                    int i6 = ((AutoBuyManager)obj).count179;
                                    int i7 = ((AutoBuyManager)obj).label186.length();
                                    long l4;
                                    if (i6 < i7) {
                                        String obj31 = ((AutoBuyManager)obj).label186;
                                        int i8 = ((AutoBuyManager)obj).count179 - 1;
                                        char ch = obj31.charAt(i8);
                                        String str8 = ((AutoBuyManager)obj).label186;
                                        int i9 = ((AutoBuyManager)obj).count179;
                                        char ch2 = str8.charAt(i9);
                                        l4 = calcNum153(ch, ch2);
                                    } else {
                                        l4 = runStep21(70L, 150L);
                                    }

                                    long obj32 = obj6 + l4;
                                    ((AutoBuyManager)obj).stamp45 = obj32;
                                    return;
                                }

                                ((AutoBuyManager)obj).enabled60 = false;
                                ChatComponent chat = ((Minecraft)obj2).gui.hud.getChat();
                                String str9 = ((AutoBuyManager)obj).label186;
                                chat.addRecentChat(str9);
                                ClientPacketListener connection = ((Minecraft)obj2).getConnection();
                                String str10 = ((AutoBuyManager)obj).label186.substring(1);
                                connection.sendCommand(str10);
                                AutoBuyManager.Intent intent2 = ((AutoBuyManager)obj).intent1;
                                AutoBuyManager.Intent hop3 = AutoBuyManager.Intent.HOP;
                                if (intent2 == hop3) {
                                    LocalPlayer player = ((Minecraft)obj2).player;
                                    ((AutoBuyManager)obj).state73 = player;
                                    ((AutoBuyManager)obj).enabled59 = false;
                                    AutoBuyManager.Phase hopWait2 = AutoBuyManager.Phase.HOP_WAIT;
                                    execStep788(obj, hopWait2, obj6);
                                } else {
                                    AutoBuyManager.Phase waitOpen2 = AutoBuyManager.Phase.WAIT_OPEN;
                                    execStep788(obj, waitOpen2, obj6);
                                }
                                break;
                            case 2:
                                execStep134(obj, obj2, obj6);
                                break;
                            case 3:
                                boolean obj35;
                                label373: {
                                    AutoBuyManager.Intent obj33 = ((AutoBuyManager)obj).intent1;
                                    AutoBuyManager.Intent arena3 = AutoBuyManager.Intent.ARENA;
                                    if (obj33 != arena3) {
                                        AutoBuyManager.Intent obj34 = ((AutoBuyManager)obj).intent1;
                                        AutoBuyManager.Intent shop3 = AutoBuyManager.Intent.SHOP;
                                        if (obj34 != shop3) {
                                            obj35 = false;
                                            break label373;
                                        }
                                    }

                                    obj35 = true;
                                }

                                boolean obj36 = obj9 instanceof AbstractContainerScreen;
                                if (obj36) {
                                    AbstractContainerMenu menu3 = ((AbstractContainerScreen)obj9).getMenu();
                                    int containerId = menu3.containerId;
                                    int i10 = ((AutoBuyManager)obj).count178;
                                    label365:
                                    if (containerId != i10) {
                                        if (!obj35) {
                                            boolean obj37 = obj9 instanceof ContainerScreen;
                                            if (!obj37) {
                                                break label365;
                                            }
                                        }

                                        if (Long.compare(((AutoBuyManager)obj).stamp46, 0L) == 0) {
                                            ((AutoBuyManager)obj).stamp46 = obj6;
                                            AutoBuyManager.Intent intent3 = ((AutoBuyManager)obj).intent1;
                                            AutoBuyManager.Intent parse3 = AutoBuyManager.Intent.PARSE;
                                            long l5;
                                            if (intent3 == parse3) {
                                                l5 = runStep21(110L, 200L);
                                            } else if (obj35) {
                                                l5 = runStep21(300L, 550L);
                                            } else {
                                                l5 = runStep21(200L, 340L);
                                            }

                                            ((AutoBuyManager)obj).stamp47 = l5;
                                        }

                                        long obj38 = ((AutoBuyManager)obj).stamp46;
                                        long l6 = obj6 - obj38;
                                        long l7 = ((AutoBuyManager)obj).stamp47;
                                        if (Long.compare(l6, l7) < 0) {
                                            return;
                                        }

                                        AutoBuyManager.Intent obj39 = ((AutoBuyManager)obj).intent1;
                                        AutoBuyManager.Intent parse4 = AutoBuyManager.Intent.PARSE;
                                        if (obj39 == parse4) {
                                            AutoBuyManager.Phase read = AutoBuyManager.Phase.READ;
                                            execStep788(obj, read, obj6);
                                        } else {
                                            AutoBuyManager.Intent obj40 = ((AutoBuyManager)obj).intent1;
                                            AutoBuyManager.Intent arena4 = AutoBuyManager.Intent.ARENA;
                                            if (obj40 == arena4) {
                                                AutoBuyManager.Phase arena5 = AutoBuyManager.Phase.ARENA;
                                                execStep788(obj, arena5, obj6);
                                            } else {
                                                AutoBuyManager.Intent obj41 = ((AutoBuyManager)obj).intent1;
                                                AutoBuyManager.Intent shop4 = AutoBuyManager.Intent.SHOP;
                                                if (obj41 == shop4) {
                                                    AutoBuyManager.Phase shop5 = AutoBuyManager.Phase.SHOP;
                                                    execStep788(obj, shop5, obj6);
                                                } else {
                                                    execStep927(obj, obj6);
                                                }
                                            }
                                        }
                                        break;
                                    }
                                }

                                long obj42 = ((AutoBuyManager)obj).stamp37;
                                if (Long.compare(obj6 - obj42, 5000L) > 0) {
                                    AutoBuyManager.Intent obj43 = ((AutoBuyManager)obj).intent1;
                                    AutoBuyManager.Intent arena6 = AutoBuyManager.Intent.ARENA;
                                    if (obj43 == arena6) {
                                        ((AutoBuyManager)obj).label183 = "/darena не открылся";
                                        execStep143(obj, obj6);
                                    } else {
                                        AutoBuyManager.Intent obj44 = ((AutoBuyManager)obj).intent1;
                                        AutoBuyManager.Intent shop6 = AutoBuyManager.Intent.SHOP;
                                        if (obj44 == shop6) {
                                            if (flag2 && obj9 != null) {
                                                return;
                                            }

                                            boolean obj45 = obj9 instanceof AbstractContainerScreen;
                                            if (obj45) {
                                                ((Minecraft)obj2).player.closeContainer();
                                            }

                                            ((AutoBuyManager)obj).label183 = "/shop не открылся";
                                            execStep905(obj, obj6);
                                        } else {
                                            ((AutoBuyManager)obj).label183 = "Аукцион не открылся";
                                            execStep190(obj, obj6, 2000L);
                                        }
                                    }
                                }
                                break;
                            case 4:
                                boolean obj57 = obj9 instanceof ContainerScreen;
                                if (!obj57) {
                                    execStep190(obj, obj6, 1000L);
                                    return;
                                }

                                ContainerScreen obj58 = (ContainerScreen)obj9;
                                if (!((AutoBuyManager)obj).enabled56) {
                                    long obj59 = runStep21(120L, 250L);
                                    execStep190(obj, obj6, obj59);
                                    return;
                                }

                                AbstractContainerMenu menu4 = obj58.getMenu();
                                ChestMenu chestMenu = (ChestMenu)menu4;
                                Object obj60 = ((AutoBuyManager)obj).state69;
                                long l17 = calcNum169(chestMenu, obj60);
                                long maxValue = Long.MAX_VALUE;
                                if (Long.compare(l17, maxValue) != 0) {
                                    Object obj61 = ((AutoBuyManager)obj).state69;
                                    execStep290(obj, obj61, l17);
                                }

                                Object obj62 = ((AutoBuyManager)obj).state69;
                                execStep455(obj, obj62, l17);
                                long maxValue2 = Long.MAX_VALUE;
                                if (Long.compare(l17, maxValue2) == 0) {
                                    MutableComponent obj63 = Component.literal(((AutoBuyManager.Entry)((AutoBuyManager)obj).state69).label175);
                                    ChatFormatting white = ChatFormatting.WHITE;
                                    MutableComponent component = obj63.withStyle(white);
                                    MutableComponent component2 = Component.literal(": на аукционе нет, цена прежняя");
                                    ChatFormatting gray = ChatFormatting.GRAY;
                                    MutableComponent component3 = component2.withStyle(gray);
                                    MutableComponent component4 = component.append(component3);
                                    execStep331(obj2, component4);
                                } else {
                                    MutableComponent obj64 = Component.literal(((AutoBuyManager.Entry)((AutoBuyManager)obj).state69).label175);
                                    ChatFormatting white2 = ChatFormatting.WHITE;
                                    MutableComponent component5 = obj64.withStyle(white2);
                                    MutableComponent component6 = Component.literal(": минимум ");
                                    ChatFormatting gray2 = ChatFormatting.GRAY;
                                    MutableComponent component7 = component6.withStyle(gray2);
                                    MutableComponent component8 = component5.append(component7);
                                    MutableComponent component9 = Component.literal((String)moneyImpl(l17));
                                    ChatFormatting white3 = ChatFormatting.WHITE;
                                    MutableComponent component10 = component9.withStyle(white3);
                                    MutableComponent component11 = component8.append(component10);
                                    MutableComponent component12 = Component.literal(" → цена ");
                                    ChatFormatting gray3 = ChatFormatting.GRAY;
                                    MutableComponent component13 = component12.withStyle(gray3);
                                    MutableComponent component14 = component11.append(component13);
                                    MutableComponent component15 = Component.literal((String)moneyImpl(((AutoBuyManager.Entry)((AutoBuyManager)obj).state69).stamp27));
                                    ChatFormatting green = ChatFormatting.GREEN;
                                    MutableComponent component16 = component15.withStyle(green);
                                    MutableComponent component17 = component14.append(component16);
                                    int i13 = ((AutoBuyManager)obj).count175;
                                    MutableComponent component18 = Component.literal((" (−" + i13 + "%)"));
                                    ChatFormatting darkGray = ChatFormatting.DARK_GRAY;
                                    MutableComponent component19 = component18.withStyle(darkGray);
                                    MutableComponent component20 = component17.append(component19);
                                    execStep331(obj2, component20);
                                }

                                long obj65 = runStep21(120L, 250L);
                                execStep190(obj, obj6, obj65);
                                break;
                            case 5:
                                execStep94(obj, obj2, obj9, obj6, flag);
                                break;
                            case 6:
                                boolean obj66 = obj9 instanceof ContainerScreen;
                                if (obj66) {
                                    AbstractContainerMenu menu5 = ((ContainerScreen)obj9).getMenu();
                                    ChestMenu chestMenu2 = (ChestMenu)menu5;
                                    int i14 = runStep373(chestMenu2);
                                    if (i14 >= 0) {
                                        int containerId2 = chestMenu2.containerId;
                                        int i15 = ((AutoBuyManager)obj).count173;
                                        if (containerId2 != i15 || evalCheck336(obj, chestMenu2)) {
                                            if (Long.compare(((AutoBuyManager)obj).stamp52, 0L) == 0) {
                                                ((AutoBuyManager)obj).stamp52 = obj6;
                                                long l18 = runStep21(150L, 220L);
                                                ((AutoBuyManager)obj).stamp49 = l18;
                                            }

                                            long obj67 = ((AutoBuyManager)obj).stamp52;
                                            long l19 = obj6 - obj67;
                                            long l20 = ((AutoBuyManager)obj).stamp49;
                                            if (Long.compare(l19, l20) < 0) {
                                                return;
                                            }

                                            MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                                            int containerId3 = chestMenu2.containerId;
                                            ContainerInput pickup = ContainerInput.PICKUP;
                                            LocalPlayer player2 = ((Minecraft)obj2).player;
                                            gameMode.handleContainerInput(containerId3, i14, 0, pickup, player2);
                                            if (!((AutoBuyManager)obj).entries21.isEmpty()) {
                                                Object last = ((AutoBuyManager)obj).entries21.getLast();
                                                AutoBuyManager.Pending pending = (AutoBuyManager.Pending)last;
                                                pending.stamp28 = obj6;
                                                int containerId4 = chestMenu2.containerId;
                                                pending.count167 = containerId4;
                                                int stateId = chestMenu2.getStateId();
                                                pending.count168 = stateId;
                                                pending.stamp29 = 0L;
                                            }

                                            String obj68 = ((AutoBuyManager.Entry)((AutoBuyManager)obj).state69).label175;
                                            String str11 = ("Подтверждаю покупку: " + obj68);
                                            ((AutoBuyManager)obj).label183 = str11;
                                            execStep844(obj, obj6);
                                            return;
                                        }
                                    }
                                }

                                long obj69 = ((AutoBuyManager)obj).stamp37;
                                if (Long.compare(obj6 - obj69, 1300L) < 0) {
                                    return;
                                }

                                execStep844(obj, obj6);
                                break;
                            case 7:
                                long obj70 = ((AutoBuyManager)obj).stamp37;
                                long l21 = obj6 - obj70;
                                long l22 = ((AutoBuyManager)obj).stamp47;
                                if (Long.compare(l21, l22) < 0) {
                                    return;
                                }

                                boolean obj71 = obj9 instanceof ContainerScreen;
                                if (obj71) {
                                    ContainerScreen obj72 = (ContainerScreen)obj9;
                                    if (evalCheck55(obj9)) {
                                        AbstractContainerMenu menu6 = obj72.getMenu();
                                        if (!((List)resolveObject706((ChestMenu)menu6)).isEmpty()) {
                                            execStep927(obj, obj6);
                                            return;
                                        }
                                    }
                                }

                                if (flag2) {
                                    return;
                                }

                                boolean obj73 = obj9 instanceof ContainerScreen;
                                if (obj73) {
                                    ((Minecraft)obj2).player.closeContainer();
                                }

                                long obj74 = runStep21(300L, 600L);
                                execStep190(obj, obj6, obj74);
                                break;
                            case 8:
                                boolean obj46 = obj9 instanceof AbstractContainerScreen;
                                if (!obj46) {
                                    execStep143(obj, obj6);
                                    return;
                                }

                                AbstractContainerScreen obj47 = (AbstractContainerScreen)obj9;
                                AbstractContainerMenu menu7 = obj47.getMenu();
                                int i11 = calcNum5(menu7);
                                if (i11 < 0) {
                                    long obj48 = ((AutoBuyManager)obj).stamp37;
                                    if (Long.compare(obj6 - obj48, 2000L) >= 0 && !flag2) {
                                        ((AutoBuyManager)obj).label183 = "Нет кнопки «На Смотровую»";
                                        ((Minecraft)obj2).player.closeContainer();
                                        execStep143(obj, obj6);
                                        return;
                                    }

                                    return;
                                }

                                if (Long.compare(((AutoBuyManager)obj).stamp52, 0L) == 0) {
                                    ((AutoBuyManager)obj).stamp52 = obj6;
                                    long l8 = runStep21(220L, 420L);
                                    ((AutoBuyManager)obj).stamp49 = l8;
                                }

                                long obj49 = ((AutoBuyManager)obj).stamp52;
                                long l9 = obj6 - obj49;
                                long l10 = ((AutoBuyManager)obj).stamp49;
                                if (Long.compare(l9, l10) < 0) {
                                    return;
                                }

                                Vec3 obj50 = ((Minecraft)obj2).player.position();
                                ((AutoBuyManager)obj).state76 = obj50;
                                MultiPlayerGameMode gameMode2 = ((Minecraft)obj2).gameMode;
                                AbstractContainerMenu menu8 = obj47.getMenu();
                                int containerId5 = menu8.containerId;
                                ContainerInput pickup2 = ContainerInput.PICKUP;
                                LocalPlayer player3 = ((Minecraft)obj2).player;
                                gameMode2.handleContainerInput(containerId5, i11, 0, pickup2, player3);
                                ((AutoBuyManager)obj).label183 = "Смена анархии: на смотровую";
                                AutoBuyManager.Phase teleport = AutoBuyManager.Phase.TELEPORT;
                                execStep788(obj, teleport, obj6);
                                break;
                            case 9:
                                Vec3 obj51 = ((Minecraft)obj2).player.position();
                                Object obj52 = ((AutoBuyManager)obj).state76;
                                double d = obj51.distanceTo((Vec3)obj52);
                                int i12 = d != 4.0 ? (!Double.isNaN(d) && !Double.isNaN(4.0) ? Double.compare(d, 4.0) : -1) : 0;
                                boolean flag3 = i12 > 0;
                                if (!flag3) {
                                    long obj53 = ((AutoBuyManager)obj).stamp37;
                                    if (Long.compare(obj6 - obj53, 4000L) < 0) {
                                        return;
                                    }
                                }

                                if (flag3 && Long.compare(((AutoBuyManager)obj).stamp46, 0L) == 0) {
                                    ((AutoBuyManager)obj).stamp46 = obj6;
                                    long l11 = runStep21(800L, 1500L);
                                    ((AutoBuyManager)obj).stamp47 = l11;
                                }

                                if (flag3) {
                                    long obj54 = ((AutoBuyManager)obj).stamp46;
                                    long l12 = obj6 - obj54;
                                    long l13 = ((AutoBuyManager)obj).stamp47;
                                    if (Long.compare(l12, l13) < 0) {
                                        return;
                                    }
                                }

                                execStep143(obj, obj6);
                                break;
                            case 10:
                                if (Long.compare(((AutoBuyManager)obj).stamp52, 0L) == 0) {
                                    ((AutoBuyManager)obj).stamp52 = obj6;
                                    long l14 = runStep21(500L, 1100L);
                                    ((AutoBuyManager)obj).stamp47 = l14;
                                }

                                long obj55 = ((AutoBuyManager)obj).stamp52;
                                long l15 = obj6 - obj55;
                                long l16 = ((AutoBuyManager)obj).stamp47;
                                if (Long.compare(l15, l16) < 0 || flag2) {
                                    return;
                                }

                                boolean obj56 = obj9 instanceof AbstractContainerScreen;
                                if (obj56) {
                                    ((Minecraft)obj2).player.closeContainer();
                                }

                                execStep905(obj, obj6);
                                break;
                            case 11:
                                if (!((AutoBuyManager)obj).enabled59) {
                                    long obj75 = ((AutoBuyManager)obj).stamp37;
                                    if (Long.compare(obj6 - obj75, 12000L) <= 0) {
                                        LocalPlayer player4 = ((Minecraft)obj2).player;
                                        Object obj80 = ((AutoBuyManager)obj).state73;
                                        if (player4 != obj80) {
                                            int obj81 = ((AutoBuyManager)obj).count184;
                                            ((AutoBuyManager)obj).count185 = obj81;
                                            List list = ((AutoBuyManager)obj).entries23;
                                            Integer i18 = ((AutoBuyManager)obj).count184;
                                            list.add(i18);

                                            while (((AutoBuyManager)obj3).entries23.size() > 200) {
                                                ((AutoBuyManager)obj3).entries23.removeFirst();
                                            }

                                            ((AutoBuyManager)obj3).state73 = null;
                                            AutoBuyManager.Intent auction2 = AutoBuyManager.Intent.AUCTION;
                                            ((AutoBuyManager)obj3).intent1 = auction2;
                                            ((AutoBuyManager)obj3).count183 = 0;
                                            ((AutoBuyManager)obj3).stamp56 = 0L;
                                            long l25 = runStep21(10000L, 11000L);
                                            long l26 = obj6 + l25;
                                            ((AutoBuyManager)obj3).stamp54 = l26;
                                            long l27 = runStep21(50000L, 65000L);
                                            long l28 = obj6 + l27;
                                            ((AutoBuyManager)obj3).stamp58 = l28;
                                            AutoBuyManager.Phase settle = AutoBuyManager.Phase.SETTLE;
                                            execStep788(obj3, settle, obj6);
                                            return;
                                        }
                                        break;
                                    }
                                }

                                if (((AutoBuyManager)obj).enabled59) {
                                    Map obj76 = ((AutoBuyManager)obj).table21;
                                    Integer i16 = ((AutoBuyManager)obj).count184;
                                    Long l23 = obj6 + 300000L;
                                    obj76.put(i16, l23);
                                }

                                boolean obj77 = ((AutoBuyManager)obj).enabled59;
                                String str12;
                                if (obj77) {
                                    int obj78 = ((AutoBuyManager)obj).count184;
                                    str12 = ("Анархия " + obj78 + " заполнена");
                                } else {
                                    int obj79 = ((AutoBuyManager)obj).count184;
                                    str12 = ("Не удалось зайти на анархию " + obj79);
                                }

                                ((AutoBuyManager)obj).label183 = str12;
                                ((AutoBuyManager)obj).enabled59 = false;
                                ((AutoBuyManager)obj).state73 = null;
                                int i17 = calcNum22(obj);
                                ((AutoBuyManager)obj).count184 = i17;
                                AutoBuyManager.Intent hop4 = AutoBuyManager.Intent.HOP;
                                ((AutoBuyManager)obj).intent1 = hop4;
                                long l24 = runStep21(700L, 1400L);
                                execStep190(obj, obj6, l24);
                                return;
                            case 12:
                                long obj82 = ((AutoBuyManager)obj).stamp54 - obj6;
                                if (Long.compare(obj82, 0L) > 0) {
                                    int obj83 = ((AutoBuyManager)obj).count185;
                                    long l29 = (obj82 + 999L) / 1000L;
                                    String str13 = ("Анархия " + obj83 + " · аукцион через " + l29 + " с");
                                    ((AutoBuyManager)obj).label183 = str13;
                                    return;
                                }

                                execStep190(obj, obj6, 0L);
                        }

                        return;
                    }

                    if (!flag2) {
                        ((AutoBuyManager)obj).enabled60 = false;
                        if (obj9 != null) {
                            ((Minecraft)obj2).player.closeContainer();
                        }

                        ((AutoBuyManager)obj).label183 = "Режим AFK: отхожу и повторяю";
                        ((AutoBuyManager)obj).count179 = 0;
                        int i = (int)runStep21(2L, 5L);
                        ((AutoBuyManager)obj).count187 = i;
                        long l = runStep21(200L, 380L);
                        execStep610(obj, obj6, l);
                    }
                }
            } else {
                AutoBuyManager.Phase obj7 = ((AutoBuyManager)obj).phase8;
                AutoBuyManager.Phase hopWait3 = AutoBuyManager.Phase.HOP_WAIT;
                if (obj7 == hopWait3) {
                    long obj8 = ((AutoBuyManager)obj).stamp37;
                    if (Long.compare(obj6 - obj8, 20000L) < 0) {
                        return;
                    }
                }

                if (!flag2) {
                    if (((AutoBuyManager)obj).enabled56) {
                        ((AutoBuyManager)obj).enabled56 = false;
                        ((AutoBuyManager)obj).label184 = "Остановлен: нет подключения";
                    }

                    stopImpl(obj);
                }
            }
        }
    }

    public static boolean evalCheck402(Object obj) {
        for (Object obj2 : ((AutoBuyManager)obj).entries19) {
            AutoBuyManager.Entry obj3 = (AutoBuyManager.Entry)obj2;
            if (obj3.enabled50 && Long.compare(obj3.stamp27, 0L) <= 0) {
                return true;
            }
        }

        return false;
    }

    public static int calcNum5(Object obj) {
        Object obj2 = obj;
        int i = 0;

        while (true) {
            int obj3 = ((AbstractContainerMenu)obj2).slots.size();
            if (i >= obj3) {
                return -1;
            }

            ItemStack item = ((AbstractContainerMenu)obj2).getSlot(i).getItem();
            if (!item.isEmpty() && ((String)cyrillicImpl(item.getHoverName().getString())).contains("смотров")) {
                return i;
            }

            i++;
        }
    }

    public static void execStep94(Object obj, Object obj2, Object obj3, long l, boolean flag) {
        boolean obj4 = flag;
        boolean flag2 = obj3 instanceof ContainerScreen;
        if (flag2) {
            ContainerScreen obj5 = (ContainerScreen)obj3;
            if (evalCheck55(obj3)) {
                if (((AutoBuyManager)obj).enabled56) {
                    long obj6 = runStep21(200L, 400L);
                    execStep190(obj, l, obj6);
                    return;
                }

                ChestMenu obj7;
                AbstractContainerMenu menu = obj5.getMenu();
                obj7 = (ChestMenu)menu;
                boolean flag3 = ((AutoBuyManager)obj).enabled58;
                label84:
                if (flag3) {
                    boolean obj8;
                    label82: {
                        int containerId = obj7.containerId;
                        int i = ((AutoBuyManager)obj).count182;
                        if (containerId == i) {
                            int stateId = obj7.getStateId();
                            int i2 = ((AutoBuyManager)obj).count181;
                            if (stateId == i2) {
                                obj8 = false;
                                break label82;
                            }
                        }

                        obj8 = true;
                    }

                    if (!obj8) {
                        long obj9 = ((AutoBuyManager)obj).stamp50;
                        if (Long.compare(l - obj9, 1500L) <= 0) {
                            break label84;
                        }
                    }

                    ((AutoBuyManager)obj).enabled58 = false;
                    long l3 = ((AutoBuyManager)obj).stamp50;
                    long l4 = l - l3;
                    ((AutoBuyManager)obj).stamp56 = l4;
                    int i3 = Long.compare(((AutoBuyManager)obj).stamp56, 500L);
                    int i4;
                    if (i3 > 0) {
                        i4 = ((AutoBuyManager)obj).count183 + 1;
                    } else {
                        i4 = 0;
                    }

                    ((AutoBuyManager)obj).count183 = i4;
                }

                if (((AutoBuyManager)obj).count183 >= 3) {
                    long obj10 = ((AutoBuyManager)obj).stamp56;
                    String str = ("Аукцион тормозит (" + obj10 + " мс)");
                    execStep818(obj, l, str);
                    return;
                }

                Object obj11 = resolveObject323(obj, obj7, l);
                if (obj11 != null) {
                    int obj12 = ((AutoBuyManager)obj).count180;
                    int i5 = AutoBuyManager.Listing.readSlot2(AutoBuyManager.Deal.readListing((AutoBuyManager.Deal)obj11));
                    if (obj12 != i5) {
                        int obj13 = AutoBuyManager.Listing.readSlot2(AutoBuyManager.Deal.readListing((AutoBuyManager.Deal)obj11));
                        ((AutoBuyManager)obj).count180 = obj13;
                        ((AutoBuyManager)obj).stamp48 = l;
                        long l5 = runStep21(150L, 200L);
                        ((AutoBuyManager)obj).stamp49 = l5;
                    }

                    long obj14 = ((AutoBuyManager)obj).stamp48;
                    long l6 = l - obj14;
                    long l7 = ((AutoBuyManager)obj).stamp49;
                    if (Long.compare(l6, l7) < 0) {
                        return;
                    }

                    AutoBuyManager.Entry obj15 = AutoBuyManager.Deal.readEntry1((AutoBuyManager.Deal)obj11);
                    ((AutoBuyManager)obj).state69 = obj15;
                    AutoBuyManager.Listing listing = AutoBuyManager.Deal.readListing((AutoBuyManager.Deal)obj11);
                    ((AutoBuyManager)obj).state70 = listing;
                    int containerId2 = obj7.containerId;
                    ((AutoBuyManager)obj).count173 = containerId2;
                    AutoBuyManager.Listing listing2 = AutoBuyManager.Deal.readListing((AutoBuyManager.Deal)obj11);
                    ((AutoBuyManager)obj).state71 = listing2;
                    ((AutoBuyManager)obj).stamp53 = l;
                    ((AutoBuyManager)obj).count180 = -1;
                    String str2 = ((AutoBuyManager.Entry)((AutoBuyManager)obj).state69).label175;
                    String str3 = ("Покупка: " + str2);
                    ((AutoBuyManager)obj).label183 = str3;
                    AutoBuyManager.Entry entry = AutoBuyManager.Deal.readEntry1((AutoBuyManager.Deal)obj11);
                    AutoBuyManager.Listing listing3 = AutoBuyManager.Deal.readListing((AutoBuyManager.Deal)obj11);
                    LocalPlayer player = ((Minecraft)obj2).player;
                    Item item = AutoBuyManager.Listing.readStack(AutoBuyManager.Deal.readListing((AutoBuyManager.Deal)obj11)).getItem();
                    int i6 = calcNum39(player, item);
                    AutoBuyManager.Pending pending = new AutoBuyManager.Pending(entry, listing3, i6);
                    pending.stamp28 = l;
                    int containerId3 = obj7.containerId;
                    pending.count167 = containerId3;
                    int stateId2 = obj7.getStateId();
                    pending.count168 = stateId2;
                    ((AutoBuyManager)obj).entries21.add(pending);
                    MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                    int containerId4 = obj7.containerId;
                    int i7 = AutoBuyManager.Listing.readSlot2(AutoBuyManager.Deal.readListing((AutoBuyManager.Deal)obj11));
                    ContainerInput quickMove = ContainerInput.QUICK_MOVE;
                    LocalPlayer player2 = ((Minecraft)obj2).player;
                    gameMode.handleContainerInput(containerId4, i7, 0, quickMove, player2);
                    AutoBuyManager.Phase waitConfirm = AutoBuyManager.Phase.WAIT_CONFIRM;
                    execStep788(obj, waitConfirm, l);
                    return;
                }

                ((AutoBuyManager)obj).count180 = -1;
                if (Long.compare(((AutoBuyManager)obj).stamp58, 0L) > 0) {
                    long obj16 = ((AutoBuyManager)obj).stamp58;
                    if (Long.compare(l, obj16) >= 0) {
                        execStep818(obj, l, "Плановая смена анархии");
                        return;
                    }
                }

                if (!((AutoBuyManager)obj).enabled58) {
                    long obj17 = ((AutoBuyManager)obj).stamp51;
                    if (Long.compare(l, obj17) >= 0) {
                        Object obj18 = resolveObject706(obj7);
                        if (((List)obj18).isEmpty()) {
                            if (obj4) {
                                return;
                            }

                            ((AutoBuyManager)obj).label183 = "Нет кнопки обновления";
                            ((Minecraft)obj2).player.closeContainer();
                            long l8 = ((AutoBuyManager)obj).count172;
                            execStep190(obj, l, l8);
                            return;
                        }

                        ThreadLocalRandom obj19 = ThreadLocalRandom.current();
                        int i8 = ((List)obj18).size();
                        int i9 = obj19.nextInt(i8);
                        Object obj20 = ((List)obj18).get(i9);
                        int i10 = (Integer)obj20;
                        MultiPlayerGameMode gameMode2 = ((Minecraft)obj2).gameMode;
                        int containerId5 = obj7.containerId;
                        ContainerInput pickup = ContainerInput.PICKUP;
                        LocalPlayer player3 = ((Minecraft)obj2).player;
                        gameMode2.handleContainerInput(containerId5, i10, 0, pickup, player3);
                        ((AutoBuyManager)obj).enabled58 = true;
                        ((AutoBuyManager)obj).stamp50 = l;
                        int stateId3 = obj7.getStateId();
                        ((AutoBuyManager)obj).count181 = stateId3;
                        int containerId6 = obj7.containerId;
                        ((AutoBuyManager)obj).count182 = containerId6;
                        long l9 = runStep21(500L, 800L);
                        long l10 = l + l9;
                        ((AutoBuyManager)obj).stamp51 = l10;
                        int i11 = Long.compare(((AutoBuyManager)obj).stamp56, 0L);
                        String str4;
                        if (i11 > 0) {
                            long obj21 = ((AutoBuyManager)obj).stamp56;
                            str4 = (" · " + obj21 + " мс");
                        } else {
                            str4 = "";
                        }

                        int obj22 = ((AutoBuyManager)obj).count185;
                        String str5;
                        if (obj22 > 0) {
                            int obj23 = ((AutoBuyManager)obj).count185;
                            str5 = (" · /an" + obj23);
                        } else {
                            str5 = "";
                        }

                        String obj24 = ("Обновление" + str4 + str5);
                        ((AutoBuyManager)obj).label183 = obj24;
                        return;
                    }
                }

                return;
            }
        }

        if (!obj4) {
            ((AutoBuyManager)obj).label183 = "Аукцион закрыт";
            long l2 = runStep21(600L, 1200L);
            execStep190(obj, l, l2);
        }
    }

    public static int calcNum22(Object obj) {
        Object obj2 = obj;
        long l = System.currentTimeMillis();
        List list = ((AutoBuyManager)obj).entries23;
        int i = ((AutoBuyManager)obj).entries23.size() - 9;
        int i2 = Math.max(0, i);
        int i3 = ((AutoBuyManager)obj).entries23.size();
        List list2 = list.subList(i2, i3);
        ArrayList list3 = new ArrayList();
        int[] ints = countArray7;
        int length = Array.getLength(ints);

        for (int i4 = 0; i4 < length; i4++) {
            int obj3 = ints[i4];
            int i5 = ((AutoBuyManager)obj2).count185;
            if (obj3 != i5) {
                Map obj4 = ((AutoBuyManager)obj2).table21;
                Integer i6 = obj3;
                Long l2 = 0L;
                Object orDefault = obj4.getOrDefault(i6, l2);
                if (Long.compare((Long)orDefault, l) <= 0) {
                    Integer obj5 = obj3;
                    if (!list2.contains(obj5)) {
                        Integer obj6 = obj3;
                        list3.add(obj6);
                    }
                }
            }
        }

        if (list3.isEmpty()) {
            int[] obj7 = countArray7;
            int length2 = Array.getLength(obj7);

            for (int i7 = 0; i7 < length2; i7++) {
                int obj8 = obj7[i7];
                int i8 = ((AutoBuyManager)obj2).count185;
                if (obj8 != i8) {
                    Integer obj9 = obj8;
                    list3.add(obj9);
                }
            }
        }

        ThreadLocalRandom obj10 = ThreadLocalRandom.current();
        int i9 = list3.size();
        int i10 = obj10.nextInt(i9);
        Object obj11 = list3.get(i10);
        return (Integer)obj11;

    }

    public static boolean evalCheck48(Object obj) {
        for (Object obj2 : ((AutoBuyManager)obj).entries19) {
            AutoBuyManager.Entry obj3 = (AutoBuyManager.Entry)obj2;
            if (obj3.enabled50 && Long.compare(obj3.stamp27, 0L) > 0) {
                return true;
            }
        }

        return false;
    }

    public static void execStep117(Object obj) {
        ((AutoBuyManager)obj).enabled56 = false;
        int i = ((AutoBuyManager)obj).count177;
        int i2 = ((AutoBuyManager)obj).entries22.size();
        String str = ("Готово: цены у " + i + " из " + i2);
        ((AutoBuyManager)obj).label184 = str;
        saveImpl(obj);
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            int obj2 = ((AutoBuyManager)obj).count177;
            int i3 = ((AutoBuyManager)obj).entries22.size();
            MutableComponent component = Component.literal(("Парсер готов: цены у " + obj2 + " из " + i3));
            ChatFormatting gray = ChatFormatting.GRAY;
            MutableComponent component2 = component.withStyle(gray);
            execStep331(minecraft, component2);
        }

        if (((AutoBuyManager)obj).enabled53) {
            int obj3 = ((AutoBuyManager)obj).count177;
            int i4 = ((AutoBuyManager)obj).entries22.size();
            NotificationsHudWidget.push(("Парсер: обновлено цен " + obj3 + " из " + i4), "cart");
        }
    }

    public static boolean evalCheck55(Object obj) {
        boolean obj2 = obj instanceof ContainerScreen;
        if (!obj2) {
            return false;
        }

        AbstractContainerMenu menu = ((ContainerScreen)obj).getMenu();
        return ((ChestMenu)menu).getRowCount() == 6;
    }

    public static void execStep134(Object obj, Object obj2, long l) {
        Options options = ((Minecraft)obj2).options;
        Vec3 vec = ((Minecraft)obj2).player.position();
        int i = ((AutoBuyManager)obj).count186;
        switch (i) {
            case 0:
                long obj3 = ((AutoBuyManager)obj).stamp57;
                if (Long.compare(l, obj3) < 0) {
                    return;
                }

                ((AutoBuyManager)obj).state74 = vec;
                options.keyUp.setDown(true);
                ((AutoBuyManager)obj).count186 = 1;
                ((AutoBuyManager)obj).stamp57 = l;
                break;
            case 1:
                Object obj4 = ((AutoBuyManager)obj).state74;
                double d = calcScalar117(vec, obj4);
                int i2 = d != 3.0 ? (!Double.isNaN(d) && !Double.isNaN(3.0) ? Double.compare(d, 3.0) : 1) : 0;
                if (i2 < 0) {
                    long obj5 = ((AutoBuyManager)obj).stamp57;
                    if (Long.compare(l - obj5, 1600L) < 0) {
                        return;
                    }
                }

                options.keyUp.setDown(false);
                ((AutoBuyManager)obj).state75 = vec;
                ((AutoBuyManager)obj).count186 = 2;
                long l2 = runStep21(120L, 260L);
                long l3 = l + l2;
                ((AutoBuyManager)obj).stamp57 = l3;
                break;
            case 2:
                long obj6 = ((AutoBuyManager)obj).stamp57;
                if (Long.compare(l, obj6) < 0) {
                    return;
                }

                ((AutoBuyManager)obj).state75 = vec;
                if (!((AutoBuyManager)obj).enabled61) {
                    ((AutoBuyManager)obj).state74 = vec;
                }

                options.keyDown.setDown(true);
                ((AutoBuyManager)obj).count186 = 3;
                ((AutoBuyManager)obj).stamp57 = l;
                break;
            case 3:
                boolean obj9;
                label89: {
                    label88: {
                        Object obj7 = ((AutoBuyManager)obj).state75;
                        double d2 = calcScalar117(vec, obj7);
                        double d3 = ((AutoBuyManager)obj).coord4;
                        int i3 = d2 != d3 ? (!Double.isNaN(d2) && !Double.isNaN(d3) ? Double.compare(d2, d3) : -1) : 0;
                        if (i3 < 0) {
                            if (!((AutoBuyManager)obj).enabled61) {
                                break label88;
                            }

                            Object obj8 = ((AutoBuyManager)obj).state74;
                            double d4 = calcScalar117(vec, obj8);
                            int i4 = d4 != 0.35 ? (!Double.isNaN(d4) && !Double.isNaN(0.35) ? Double.compare(d4, 0.35) : 1) : 0;
                            if (i4 > 0) {
                                break label88;
                            }
                        }

                        obj9 = true;
                        break label89;
                    }

                    obj9 = false;
                }

                if (!obj9) {
                    long obj10 = ((AutoBuyManager)obj).stamp57;
                    long l4 = l - obj10;
                    boolean flag = ((AutoBuyManager)obj).enabled61;
                    short s;
                    if (flag) {
                        s = 1800;
                    } else {
                        s = 2400;
                    }

                    long obj11 = s;
                    if (Long.compare(l4, obj11) < 0) {
                        return;
                    }
                }

                options.keyDown.setDown(false);
                ((AutoBuyManager)obj).count186 = 4;
                long l5 = runStep21(150L, 300L);
                long l6 = l + l5;
                ((AutoBuyManager)obj).stamp57 = l6;
                break;
            default:
                long obj12 = ((AutoBuyManager)obj).stamp57;
                if (Long.compare(l, obj12) < 0) {
                    return;
                }

                AutoBuyManager.Phase type = AutoBuyManager.Phase.TYPE;
                execStep788(obj, type, l);
                long l7 = runStep21(90L, 170L);
                long l8 = l + l7;
                ((AutoBuyManager)obj).stamp45 = l8;
        }
    }

    public static void execStep143(Object obj, long l) {
        AutoBuyManager.Intent shop = AutoBuyManager.Intent.SHOP;
        ((AutoBuyManager)obj).intent1 = shop;
        long l2 = runStep21(400L, 800L);
        execStep190(obj, l, l2);
    }

    public static void execStep190(Object obj, long l, long l2) {
        AutoBuyManager.Phase search = AutoBuyManager.Phase.SEARCH;
        ((AutoBuyManager)obj).phase8 = search;
        ((AutoBuyManager)obj).state70 = null;
        long l3 = l + l2;
        ((AutoBuyManager)obj).stamp38 = l3;
    }

    public static int calcNum38(Object obj) {
        Inventory inventory = ((Player)obj).getInventory();

        for (int i = 0; i < 9; i++) {
            ItemStack item = inventory.getItem(i);
            Item stone = Items.STONE;
            if (item.is(stone)) {
                return i;
            }
        }

        return -1;
    }

    public static void execStep290(Object obj, Object obj2, long l) {
        Map obj3 = ((AutoBuyManager)obj).table20;
        Object keyResult = AutoBuyManager.Entry.keyImpl(obj2);
        Function func = resolveFunction35();
        Object obj4 = obj3.computeIfAbsent(keyResult, func);
        List list = (List)obj4;
        Long l2 = l;
        list.add(l2);

        while (list.size() > 8) {
            list.removeFirst();
        }

        ((AutoBuyManager)obj).enabled52 = true;
        long l3 = System.currentTimeMillis();
        long l4 = ((AutoBuyManager)obj).stamp31;
        if (Long.compare(l3 - l4, 30000L) > 0) {
            saveImpl(obj);
        }
    }

    public static int calcNum47(Object obj, Object obj2, int i) {
        Object obj3 = obj;
        Object obj4 = obj2;
        int i2 = i;
        int i3 = 0;

        while (true) {
            int obj5 = ((AbstractContainerMenu)obj3).slots.size();
            if (i3 >= obj5) {
                return -1;
            }

            Object obj6 = ((AbstractContainerMenu)obj3).slots.get(i3);
            Slot slot = (Slot)obj6;
            Container container = slot.container;
            Inventory inventory = ((Player)obj4).getInventory();
            if (container == inventory && slot.getContainerSlot() == i2) {
                return i3;
            }

            i3++;
        }
    }

    public static boolean evalCheck188(Object obj, Object obj2, long l) {
        if (!evalCheck294(((Minecraft)obj2).player)) {
            AutoBuyManager.Phase obj3 = ((AutoBuyManager)obj).phase8;
            AutoBuyManager.Phase hopWait = AutoBuyManager.Phase.HOP_WAIT;
            if (obj3 != hopWait) {
                AutoBuyManager.Phase obj4 = ((AutoBuyManager)obj).phase8;
                AutoBuyManager.Phase settle = AutoBuyManager.Phase.SETTLE;
                if (obj4 != settle) {
                    if (Long.compare(((AutoBuyManager)obj).stamp42, 0L) == 0) {
                        ((AutoBuyManager)obj).stamp42 = l;
                    }

                    long obj5 = ((AutoBuyManager)obj).stamp42;
                    if (Long.compare(l - obj5, 2500L) < 0) {
                        return true;
                    }

                    ((AutoBuyManager)obj).stamp42 = 0L;
                    MutableComponent component = Component.literal("Камня в хотбаре нет, AutoBuy остановлен");
                    ChatFormatting red = ChatFormatting.RED;
                    MutableComponent component2 = component.withStyle(red);
                    execStep331(obj2, component2);
                    if (((AutoBuyManager)obj).enabled53) {
                        NotificationsHudWidget.push("AutoBuy остановлен: нет камня в хотбаре", "alert");
                    }

                    stopImpl(obj);
                    ((AutoBuyManager)obj).label183 = "Нет камня в хотбаре";
                    return false;
                }
            }
        }

        ((AutoBuyManager)obj).stamp42 = 0L;
        return true;
    }

    public static void execStep455(Object obj, Object obj2, long l) {
        if (((AutoBuyManager)obj).enabled56) {
            long maxValue = Long.MAX_VALUE;
            if (Long.compare(l, maxValue) != 0) {
                int obj3 = ((AutoBuyManager)obj).count175;
                long l2 = 100 - obj3;
                long l3 = l * l2 / 100L;
                long l4 = Math.max(1L, l3);
                ((AutoBuyManager.Entry)obj2).stamp27 = l4;
                int i = ((AutoBuyManager)obj).count177 + 1;
                ((AutoBuyManager)obj).count177 = i;
                return;
            }
        }
    }

    public static void execStep583(Object obj, Object obj2) {
        Object obj3 = obj2;
        ClientPacketListener connection = ((Minecraft)obj).getConnection();
        if (connection != null && ((String)obj2).startsWith("/")) {
            try {
                CommandDispatcher commands = connection.getCommands();
                StringReader stringReader = new StringReader((String)obj3);
                stringReader.skip();
                ClientSuggestionProvider suggestionsProvider = connection.getSuggestionsProvider();
                ParseResults parseResults = commands.parse(stringReader, suggestionsProvider);
                int i = ((String)obj3).length();
                commands.getCompletionSuggestions(parseResults, i);
            } catch (RuntimeException runtimeException) {
            }
        }
    }

    public static void execStep610(Object obj, long l, long l2) {
        AutoBuyManager.Phase walk = AutoBuyManager.Phase.WALK;
        execStep788(obj, walk, l);
        ((AutoBuyManager)obj).enabled61 = true;
        ((AutoBuyManager)obj).coord4 = 3.0;
        ((AutoBuyManager)obj).count186 = 0;
        long l3 = l + l2;
        ((AutoBuyManager)obj).stamp57 = l3;
    }

    public static boolean evalCheck336(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        int i = 0;

        while (true) {
            int obj5 = ((ChestMenu)obj4).getRowCount() * 9;
            if (i >= obj5) {
                return false;
            }

            ItemStack item = ((ChestMenu)obj4).getSlot(i).getItem();
            ItemStack stack = AutoBuyManager.Listing.readStack((AutoBuyManager.Listing)((AutoBuyManager)obj3).state70);
            if (ItemStack.isSameItemSameComponents(item, stack)) {
                int count = item.getCount();
                int count2 = AutoBuyManager.Listing.readStack((AutoBuyManager.Listing)((AutoBuyManager)obj3).state70).getCount();
                if (count == count2) {
                    long priceResult = priceImpl(item);
                    long l = AutoBuyManager.Listing.readPrice((AutoBuyManager.Listing)((AutoBuyManager)obj3).state70);
                    if (Long.compare(priceResult, l) == 0) {
                        return true;
                    }
                }
            }

            i++;
        }
    }

    public static void execStep788(Object obj, Object obj2, long l) {
        ((AutoBuyManager)obj).phase8 = (AutoBuyManager.Phase)obj2;
        ((AutoBuyManager)obj).stamp37 = l;
        ((AutoBuyManager)obj).stamp46 = 0L;
        ((AutoBuyManager)obj).stamp52 = 0L;
    }

    public static void execStep810(Object obj, Object obj2, Object obj3, long l) {
        long obj4 = ((AutoBuyManager)obj).stamp41;
        if (Long.compare(l, obj4) >= 0) {
            LocalPlayer player = ((Minecraft)obj2).player;
            ItemStack offhandItem = player.getOffhandItem();
            Item stone = Items.STONE;
            if (!offhandItem.is(stone)) {
                int obj5 = calcNum38(player);
                if (obj5 < 0) {
                    return;
                }

                ((AutoBuyManager)obj).count174 = obj5;
            } else if (((AutoBuyManager)obj).count174 < 0) {
                int selectedSlot = player.getInventory().getSelectedSlot();
                ((AutoBuyManager)obj).count174 = selectedSlot;
            }

            if (obj3 == null) {
                AutoBuyManager.Phase obj6 = ((AutoBuyManager)obj).phase8;
                AutoBuyManager.Phase type = AutoBuyManager.Phase.TYPE;
                if (obj6 == type) {
                    return;
                }

                int selectedSlot2 = player.getInventory().getSelectedSlot();
                int i = ((AutoBuyManager)obj).count174;
                if (selectedSlot2 != i) {
                    Inventory inventory = player.getInventory();
                    int i2 = ((AutoBuyManager)obj).count174;
                    inventory.setSelectedSlot(i2);
                    long l2 = runStep21(140L, 280L);
                    long l3 = l + l2;
                    ((AutoBuyManager)obj).stamp41 = l3;
                    return;
                }

                ClientPacketListener connection = ((Minecraft)obj2).getConnection();
                Action swapItemWithOffhand = Action.SWAP_ITEM_WITH_OFFHAND;
                BlockPos zero = BlockPos.ZERO;
                Direction down = Direction.DOWN;
                ServerboundPlayerActionPacket serverboundPlayerActionPacket = new ServerboundPlayerActionPacket(swapItemWithOffhand, zero, down);
                connection.send(serverboundPlayerActionPacket);
            } else {
                AutoBuyManager.Phase obj7 = ((AutoBuyManager)obj).phase8;
                AutoBuyManager.Phase watch = AutoBuyManager.Phase.WATCH;
                if (obj7 != watch) {
                    return;
                }

                boolean obj8 = obj3 instanceof ContainerScreen;
                if (!obj8) {
                    return;
                }

                AbstractContainerMenu menu = ((ContainerScreen)obj3).getMenu();
                ChestMenu chestMenu = (ChestMenu)menu;
                int i3 = ((AutoBuyManager)obj).count174;
                int i4 = calcNum47(chestMenu, player, i3);
                if (i4 < 0) {
                    return;
                }

                MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                int containerId = chestMenu.containerId;
                ContainerInput swap = ContainerInput.SWAP;
                gameMode.handleContainerInput(containerId, i4, 40, swap, player);
            }

            long obj9 = runStep21(600L, 1400L);
            long l4 = l + obj9;
            ((AutoBuyManager)obj).stamp41 = l4;
        }
    }

    public static void execStep834(Object obj, Object obj2, long l) {
        Object obj3 = obj;
        Object obj4 = obj2;
        long l2 = l;
        AbstractContainerMenu containerMenu = ((Minecraft)obj2).player.containerMenu;
        int i = 0;

        while (true) {
            int obj5 = ((AutoBuyManager)obj3).entries21.size();
            if (i >= obj5) {
                return;
            }

            AutoBuyManager.Pending obj7;
            boolean flag;
            label43: {
                Object obj6 = ((AutoBuyManager)obj3).entries21.get(i);
                obj7 = (AutoBuyManager.Pending)obj6;
                if (containerMenu != null) {
                    int containerId = containerMenu.containerId;
                    int i2 = obj7.count167;
                    if (containerId == i2) {
                        int stateId = containerMenu.getStateId();
                        int i3 = obj7.count168;
                        if (stateId == i3) {
                            flag = false;
                            break label43;
                        }
                    }
                }

                flag = true;
            }

            boolean obj8;
            label48: {
                if (flag) {
                    LocalPlayer player = ((Minecraft)obj4).player;
                    Item item = obj7.item1;
                    int i4 = calcNum39(player, item);
                    int i5 = obj7.count166;
                    if (i4 > i5) {
                        obj8 = true;
                        break label48;
                    }
                }

                obj8 = false;
            }

            if (obj8) {
                if (Long.compare(obj7.stamp29, 0L) == 0) {
                    obj7.stamp29 = l2;
                }
            } else {
                obj7.stamp29 = 0L;
            }

            label63: {
                label69: {
                    if (!obj7.enabled51) {
                        if (!obj8) {
                            break label69;
                        }

                        long obj9 = obj7.stamp29;
                        if (Long.compare(l2 - obj9, 700L) < 0) {
                            break label69;
                        }
                    }

                    List obj10 = ((AutoBuyManager)obj3).entries21;
                    int i6 = i--;
                    obj10.remove(i6);
                    AutoBuyManager.Entry entry = obj7.entry1;
                    AutoBuyManager.Listing listing = obj7.listing1;
                    AutoBuyManager.Listing.execStep877(obj3, entry, listing);
                    Iterator it = ((AutoBuyManager)obj3).entries21.iterator();

                    while (true) {
                        if (!it.hasNext()) {
                            break label63;
                        }

                        Object obj11 = it.next();
                        AutoBuyManager.Pending pending = (AutoBuyManager.Pending)obj11;
                        Item item2 = pending.item1;
                        Item item3 = obj7.item1;
                        if (item2 == item3) {
                            int obj12 = pending.count166;
                            int count = ((ItemStack)AutoBuyManager.Listing.stackImpl(obj7.listing1)).getCount();
                            int i7 = obj12 + count;
                            pending.count166 = i7;
                        }
                    }
                }

                long obj13 = obj7.stamp28;
                if (Long.compare(l2 - obj13, 9000L) > 0) {
                    List obj14 = ((AutoBuyManager)obj3).entries21;
                    int i8 = i--;
                    obj14.remove(i8);
                    String str = obj7.entry1.label175;
                    String str2 = ("Не удалось купить: " + str);
                    ((AutoBuyManager)obj3).label183 = str2;
                }
            }

            i++;
        }
    }

    public static void execStep844(Object obj, long l) {
        AutoBuyManager.Phase after = AutoBuyManager.Phase.AFTER;
        execStep788(obj, after, l);
        long l2 = runStep21(350L, 650L);
        ((AutoBuyManager)obj).stamp47 = l2;
    }

    public static Object resolveObject680(Object obj) {
        Object obj2 = obj;

        AutoBuyManager.Entry entry;
        do {
            int obj3 = ((AutoBuyManager)obj2).count176;
            int i = ((AutoBuyManager)obj2).entries22.size();
            if (obj3 >= i) {
                return null;
            }

            List obj4 = ((AutoBuyManager)obj2).entries22;
            int i2 = ((AutoBuyManager)obj2).count176;
            int i3 = i2 + 1;
            ((AutoBuyManager)obj2).count176 = i3;
            Object obj5 = obj4.get(i2);
            entry = (AutoBuyManager.Entry)obj5;
        } while (!entry.enabled50 || !((AutoBuyManager)obj2).entries19.contains(entry));

        return entry;
    }

    public static long calcNum153(char ch, char ch2) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();
        long l = obj.nextLong(35L, 81L);
        if (ch == ' ' || ch2 == ' ') {
            long obj2 = obj.nextLong(10L, 41L);
            l += obj2;
        }

        if (obj.nextInt(16) == 0) {
            long obj3 = obj.nextLong(80L, 201L);
            l += obj3;
        }

        return l;
    }

    public static Object resolveObject706(Object obj) {
        Object obj2 = obj;
        ArrayList list = new ArrayList();
        int i = ((ChestMenu)obj).getRowCount() * 9;
        int i2 = ((ChestMenu)obj).slots.size();
        int i3 = Math.min(i, i2);

        for (int i4 = 0; i4 < i3; i4++) {
            ItemStack item = ((ChestMenu)obj2).getSlot(i4).getItem();
            Item paper = Items.PAPER;
            if (item.is(paper)) {
                String string = item.getHoverName().getString();
                Locale root = Locale.ROOT;
                String str = string.toLowerCase(root);
                if (((String)cyrillicImpl(str)).contains("обнов") || str.contains("⟲") || str.contains("refresh")) {
                    Integer obj3 = i4;
                    list.add(obj3);
                }
            }
        }

        return list;
    }

    public static void execStep905(Object obj, long l) {
        int obj2 = ((AutoBuyManager)obj).count184;
        String str = ("/an" + obj2);
        ((AutoBuyManager)obj).label186 = str;
        ((AutoBuyManager)obj).count179 = 0;
        AutoBuyManager.Intent hop = AutoBuyManager.Intent.HOP;
        ((AutoBuyManager)obj).intent1 = hop;
        ((AutoBuyManager)obj).label183 = "Смена анархии: отхожу назад";
        ((AutoBuyManager)obj).enabled61 = false;
        double d = ThreadLocalRandom.current().nextDouble();
        double d2 = 3.0 + d;
        ((AutoBuyManager)obj).coord4 = d2;
        AutoBuyManager.Phase walk = AutoBuyManager.Phase.WALK;
        execStep788(obj, walk, l);
        ((AutoBuyManager)obj).count186 = 2;
        long l2 = runStep21(250L, 500L);
        long l3 = l + l2;
        ((AutoBuyManager)obj).stamp57 = l3;
    }

    public static void execStep927(Object obj, long l) {
        AutoBuyManager.Phase watch = AutoBuyManager.Phase.WATCH;
        execStep788(obj, watch, l);
        ((AutoBuyManager)obj).enabled58 = false;
        ((AutoBuyManager)obj).count180 = -1;
        long l2 = runStep21(500L, 800L);
        long l3 = l + l2;
        ((AutoBuyManager)obj).stamp51 = l3;
    }

    public static long calcNum169(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        long maxValue = Long.MAX_VALUE;
        int i = 0;

        while (true) {
            int obj5 = ((ChestMenu)obj3).getRowCount() * 9;
            if (i >= obj5) {
                return maxValue;
            }

            ItemStack item = ((ChestMenu)obj3).getSlot(i).getItem();
            if (evalCheck281(obj4, item) && !runStep137(item)) {
                long priceResult = priceImpl(item);
                if (Long.compare(priceResult, 0L) > 0) {
                    int count = item.getCount();
                    int i2 = Math.max(1, count);
                    long scaledResult = scaledImpl(priceResult, i2, 1);
                    maxValue = Math.min(maxValue, scaledResult);
                }
            }

            i++;
        }
    }

    public static int calcNum39(Object obj, Object obj2) {
        Object obj3 = obj2;
        Inventory inventory = ((Player)obj).getInventory();
        int i = 0;
        int i2 = 0;

        while (true) {
            int containerSize = inventory.getContainerSize();
            if (i2 >= containerSize) {
                AbstractContainerMenu containerMenu = ((Player)obj).containerMenu;
                ItemStack stack;
                if (containerMenu == null) {
                    stack = ItemStack.EMPTY;
                } else {
                    stack = ((Player)obj).containerMenu.getCarried();
                }

                if (stack.is((Item)obj3)) {
                    int count = stack.getCount();
                    i += count;
                }

                return i;
            }

            ItemStack item = inventory.getItem(i2);
            if (item.is((Item)obj3)) {
                int count2 = item.getCount();
                i += count2;
            }

            i2++;
        }
    }

    public static Object resolveObject323(Object obj, Object obj2, long l) {
        Object obj3 = obj;
        Object obj4 = obj2;
        long l2 = l;
        long l3 = (long)((ChestMenu)obj2).containerId << 32;
        long l4 = ((ChestMenu)obj2).getStateId() & 4294967295L;
        long l5 = l3 ^ l4;
        long l6 = ((AutoBuyManager)obj).stamp55;
        if (Long.compare(l5, l6) == 0) {
            if (((AutoBuyManager)obj).state72 == null) {
                return ((AutoBuyManager)obj).state72;
            }

            if (((AutoBuyManager)obj).state71 == null) {
                return ((AutoBuyManager)obj).state72;
            }

            long obj5 = ((AutoBuyManager)obj).stamp53;
            if (Long.compare(l - obj5, 5000L) >= 0) {
                return ((AutoBuyManager)obj).state72;
            }

            Object obj6 = ((AutoBuyManager)obj).state71;
            AutoBuyManager.Listing listing3 = AutoBuyManager.Deal.readListing((AutoBuyManager.Deal)((AutoBuyManager)obj).state72);
            if (!AutoBuyManager.Listing.evalCheck231(obj6, listing3)) {
                return ((AutoBuyManager)obj).state72;
            }
        }

        ((AutoBuyManager)obj).stamp55 = l5;
        AutoBuyManager.Deal deal = null;
        double maxValue = Double.MAX_VALUE;
        int i = ((ChestMenu)obj2).getRowCount() * 9;
        int i2 = ((ChestMenu)obj2).slots.size();
        int i3 = Math.min(i, i2);

        for (int i4 = 0; i4 < i3; i4++) {
            ItemStack item = ((ChestMenu)obj4).getSlot(i4).getItem();
            if (!item.isEmpty() && !runStep137(item)) {
                long priceResult = priceImpl(item);
                if (Long.compare(priceResult, 0L) > 0) {
                    AutoBuyManager.Listing listing = new AutoBuyManager.Listing(i4, item, priceResult);
                    if (((AutoBuyManager)obj3).state71 != null) {
                        long obj7 = ((AutoBuyManager)obj3).stamp53;
                        if (Long.compare(l2 - obj7, 5000L) < 0 && AutoBuyManager.Listing.evalCheck231(((AutoBuyManager)obj3).state71, listing)) {
                            continue;
                        }
                    }

                    int count = item.getCount();
                    int i5 = Math.max(1, count);

                    for (Object obj8 : ((AutoBuyManager)obj3).entries19) {
                        AutoBuyManager.Entry obj9 = (AutoBuyManager.Entry)obj8;
                        if (obj9.enabled50 && Long.compare(obj9.stamp27, 0L) > 0) {
                            long obj10 = obj9.stamp27;
                            long l7 = i5;
                            long l8 = obj10 * l7;
                            if (Long.compare(priceResult, l8) <= 0 && evalCheck281(obj9, item)) {
                                double obj11 = priceResult;
                                long l9 = obj9.stamp27;
                                long l10 = i5;
                                double d = l9 * l10;
                                double d2 = obj11 / d;
                                int i6 = d2 != maxValue ? (!Double.isNaN(d2) && !Double.isNaN(maxValue) ? Double.compare(d2, maxValue) : 1) : 0;
                                if (i6 < 0) {
                                    maxValue = d2;
                                    ItemStack stack = item.copy();
                                    AutoBuyManager.Listing listing2 = new AutoBuyManager.Listing(i4, stack, priceResult);
                                    deal = new AutoBuyManager.Deal(obj9, listing2);
                                }
                                break;
                            }
                        }
                    }
                }
            }
        }

        ((AutoBuyManager)obj3).state72 = deal;
        return deal;
    }

    public static boolean evalCheck281(Object obj, Object obj2) {
        if (obj != null && !((ItemStack)obj2).isEmpty()) {
            if (!((AutoBuyManager.Entry)obj).label180.isEmpty()) {
                ItemHelperDonate obj3 = ItemHelper.donate(((AutoBuyManager.Entry)obj).label180);
                return obj3 != null && ItemHelperDonate.matchesImpl(obj3, obj2);
            }

            Object itemTypeResult = AutoBuyManager.Entry.itemTypeImpl(obj);
            if (!ItemHelper.sameKind((ItemStack)obj2, (Item)itemTypeResult)) {
                return false;
            }

            if (ItemHelper.special((ItemStack)obj2)) {
                return false;
            }

            if (!((AutoBuyManager.Entry)obj).label179.isEmpty()) {
                DataComponentType potionContents = DataComponents.POTION_CONTENTS;
                Object obj4 = ((ItemStack)obj2).get(potionContents);
                PotionContents potionContents2 = (PotionContents)obj4;
                ResourceKey resourceKey;
                if (potionContents2 == null) {
                    resourceKey = null;
                } else {
                    Optional obj5 = potionContents2.potion();
                    Function func = resolveFunction8();
                    Optional opt = obj5.flatMap(func);
                    Object obj6 = opt.orElse(null);
                    resourceKey = (ResourceKey)obj6;
                }

                if (resourceKey == null) {
                    return false;
                }

                String path = resourceKey.identifier().getPath();
                String str = ((AutoBuyManager.Entry)obj).label179;
                if (!path.equals(str)) {
                    return false;
                }
            }

            if (((AutoBuyManager.Entry)obj).entries18.isEmpty()) {
                return true;
            }

            Item enchantedBook = Items.ENCHANTED_BOOK;
            boolean flag = ((ItemStack)obj2).is(enchantedBook);
            DataComponentType dataComponentType;
            if (flag) {
                dataComponentType = DataComponents.STORED_ENCHANTMENTS;
            } else {
                dataComponentType = DataComponents.ENCHANTMENTS;
            }

            Object obj7 = ((ItemStack)obj2).get(dataComponentType);
            ItemEnchantments itemEnchantments = (ItemEnchantments)obj7;
            if (itemEnchantments == null) {
                return false;
            }

            for (Object obj8 : ((AutoBuyManager.Entry)obj).entries18) {
                String[] obj9 = ((String)obj8).split("=");
                int length = Array.getLength(obj9);
                int i;
                if (length > 1) {
                    i = Integer.parseInt(obj9[1]);
                } else {
                    i = 1;
                }

                boolean obj10 = false;

                for (Object obj11 : itemEnchantments.entrySet()) {
                    Object2IntMap.Entry obj12 = (Object2IntMap.Entry)obj11;
                    Object key = obj12.getKey();
                    Optional opt2 = ((Holder)key).unwrapKey();
                    if (opt2.isPresent()) {
                        Object obj13 = opt2.get();
                        String path2 = ((ResourceKey)obj13).identifier().getPath();
                        Object obj14 = obj9[0];
                        if (path2.equals(obj14) && obj12.getIntValue() >= i) {
                            obj10 = true;
                        }
                    }
                }

                if (!obj10) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }

    }

    public static double calcScalar117(Object obj, Object obj2) {
        double x = ((Vec3)obj).x;
        double x2 = ((Vec3)obj2).x;
        double d = x - x2;
        double z = ((Vec3)obj).z;
        double z2 = ((Vec3)obj2).z;
        double d2 = z - z2;
        double d3 = d * d;
        double d4 = d2 * d2;
        return Math.sqrt(d3 + d4);
    }

    public static void execStep818(Object obj, long l, Object obj2) {
        int obj3 = calcNum22(obj);
        ((AutoBuyManager)obj).count184 = obj3;
        AutoBuyManager.Intent arena = AutoBuyManager.Intent.ARENA;
        ((AutoBuyManager)obj).intent1 = arena;
        ((AutoBuyManager)obj).count183 = 0;
        ((AutoBuyManager)obj).enabled58 = false;
        ((AutoBuyManager)obj).stamp58 = 0L;
        int i = ((AutoBuyManager)obj).count184;
        String str = (obj2 + ", переход на /an" + i);
        ((AutoBuyManager)obj).label183 = str;
        long l2 = runStep21(250L, 500L);
        execStep190(obj, l, l2);
    }

    public static void writeValue408(AutoBuyManager autoBuyManager, String str) {
        autoBuyManager.label183 = str;
    }

    public static void execStep673(Object obj, Object obj2, long l, boolean flag) {
        Object obj3 = obj;
        if (flag && !((AutoBuyManager)obj).entries20.isEmpty()) {
            Object first = ((AutoBuyManager)obj).entries20.getFirst();
            AutoBuyManager.LogLine logLine2 = (AutoBuyManager.LogLine)first;
            if (AutoBuyManager.LogLine.tooExpensiveImpl(logLine2)) {
                Object itemResult = AutoBuyManager.LogLine.itemImpl(logLine2);
                Object keyResult = AutoBuyManager.Entry.keyImpl(obj2);
                if (((String)itemResult).equals(keyResult)) {
                    long obj4 = System.currentTimeMillis();
                    long timeResult = AutoBuyManager.LogLine.timeImpl(logLine2);
                    if (Long.compare(obj4 - timeResult, 60000L) < 0) {
                        return;
                    }
                }
            }
        }

        List obj5 = ((AutoBuyManager)obj).entries20;
        long l2 = System.currentTimeMillis();
        Object keyResult2 = AutoBuyManager.Entry.keyImpl(obj2);
        String str = ((AutoBuyManager.Entry)obj2).label175;
        AutoBuyManager.LogLine logLine = new AutoBuyManager.LogLine(l2, (String)keyResult2, str, l, flag);
        obj5.addFirst(logLine);

        while (((AutoBuyManager)obj3).entries20.size() > 60) {
            ((AutoBuyManager)obj3).entries20.removeLast();
        }
    }

    public static Consumer<ResourceKey> makeReturn292(AutoBuyManager.Entry entry, Object2IntMap.Entry entry2) {
        return (_p0) -> { AutoBuyManager.writeValue409(entry, entry2, (ResourceKey)_p0); };
    }

    public static Consumer<String> makeReturn293(JsonArray jsonArray) {
        return (_p0) -> { jsonArray.add((String)_p0); };
    }

    public static Consumer<Long> makeReturn294(JsonArray jsonArray) {
        return (_p0) -> { jsonArray.add((Long)_p0); };
    }

    public static List readValue553(String str) {
        return lmb_observe_0(str);
    }

    public static void writeValue409(AutoBuyManager.Entry entry, Object2IntMap.Entry entry2, ResourceKey resourceKey) {
        lmb_addFromHand_0(entry, entry2, resourceKey);
    }

    public static Optional readValue554(Holder holder) {
        return lmb_matches_0(holder);
    }

    static {
        AutoBuyManager instance = new AutoBuyManager();
        INSTANCE = instance;
        int[][] ints = new int[5][];
        int[] ints2 = new int[]{104, 112};
        ((Object[])ints)[0] = ints2;
        int[] ints3 = new int[]{204, 230};
        ((Object[])ints)[1] = ints3;
        int[] ints4 = new int[]{304, 320};
        ((Object[])ints)[2] = ints4;
        int[] ints5 = new int[]{502, 513};
        ((Object[])ints)[3] = ints5;
        int[] ints6 = new int[]{902, 904};
        ((Object[])ints)[4] = ints6;
        Object obj = resolveObject531(ints);
        countArray7 = (int[])obj;
        Pattern pattern = Pattern.compile("(?i)§[0-9a-fk-orx]");
        state77 = pattern;
        Pattern pattern2 = Pattern.compile("(?iu)(?<![\\p{L}\\p{N}])(?:цена|стоимость|price)(?![\\p{L}\\p{N}])");
        state78 = pattern2;
        Pattern pattern3 = Pattern.compile("(?iu)(?<![\\p{L}\\p{N}])(?:итого|сумма|total|общая|за весь лот|за все)(?![\\p{L}\\p{N}])");
        state79 = pattern3;
        Pattern pattern4 = Pattern.compile("(?iu)(?:за\\s*(?:1\\s*)?(?:шт\\.?|штук[уаи]?|единицу)|/\\s*(?:шт\\.?|item|unit)|per\\s+(?:item|unit)|unit\\s+price)");
        state80 = pattern4;
        Pattern pattern5 = Pattern.compile("[+\\-−]?[0-9][0-9 ,.]*[kкmмKКMМ]?");
        state81 = pattern5;
        Pattern pattern6 = Pattern.compile("[+\\-−﹣－]\\s*[$₽¤]?\\s*$");
        state82 = pattern6;
        Pattern pattern7 = Pattern.compile("(?:[0-9]+|[0-9]{1,3}(?:,[0-9]{3})+|[0-9]{1,3}(?: [0-9]{3})+)");
        state83 = pattern7;
        Pattern pattern8 = Pattern.compile("[0-9]{1,3}(?:\\.[0-9]{3})+");
        state84 = pattern8;
        Pattern pattern9 = Pattern.compile("[0-9]+(?:[.,][0-9]+)?");
        state85 = pattern9;
    }

    public record Deal(AutoBuyManager.Entry entry, AutoBuyManager.Listing listing) {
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

        public AutoBuyManager.Entry entry() {
            Object instance = this;
            return (AutoBuyManager.Entry)(((AutoBuyManager.Deal)instance).entry);
                }

        public AutoBuyManager.Listing listing() {
            Object instance = this;
            return (AutoBuyManager.Listing)(((AutoBuyManager.Deal)instance).listing);
                }

        private static String buildText30(AutoBuyManager.Deal deal) {
            return RecordSupport.toString(deal, AutoBuyManager.Deal.class, "entry;listing", "1:entry\n1:listing");
        }

        private static int calcNum211(AutoBuyManager.Deal deal) {
            return RecordSupport.hashCode(deal, AutoBuyManager.Deal.class, "entry;listing", "1:entry\n1:listing");
        }

        private static boolean evalCheck503(AutoBuyManager.Deal deal, Object obj) {
            return RecordSupport.equals(deal, obj, AutoBuyManager.Deal.class, "entry;listing", "1:entry\n1:listing");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck503((AutoBuyManager.Deal)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum211((AutoBuyManager.Deal)instance);
        }

        public static Object toStringImpl(Object instance) {
            return buildText30((AutoBuyManager.Deal)instance);
        }

        public static AutoBuyManager.Listing readListing(AutoBuyManager.Deal deal) {
            return deal.listing;
        }

        public static AutoBuyManager.Entry readEntry1(AutoBuyManager.Deal deal) {
            return deal.entry;
        }
    }

    public static final class Entry {
        public String label168 = "minecraft:totem_of_undying";
        public String label175 = "Тотем бессмертия";
        public String label176 = "Тотем бессмертия";
        public String label179 = "";
        public String label180 = "";
        public long stamp27 = 10000L;
        public int count164 = 1;
        public boolean enabled50 = true;
        public int count165;
        public final List entries18;

        public Entry() {
            this.entries18 = new ArrayList();
        }

        public Item itemType() {
            return (Item)itemTypeImpl(this);
        }

        public ItemStack icon() {
            return (ItemStack)iconImpl(this);
        }

        public String key() {
            return (String)keyImpl(this);
        }

        public static Object iconImpl(Object instance) {
            ItemStack obj = ItemHelper.icon((String)keyImpl(instance));
            if (obj.isEmpty()) {
                obj = AutoBuyManager.stackOf((Item)itemTypeImpl(instance));
            }

            return obj;
        }

        public static Object itemTypeImpl(Object instance) {
            Identifier obj = Identifier.tryParse(((AutoBuyManager.Entry)instance).label168);
            Item item;
            if (obj == null) {
                item = Items.AIR;
            } else {
                Object ITEMValue = BuiltInRegistries.ITEM.getValue(obj);
                item = (Item)ITEMValue;
            }

            return item;
        }

        public static Object keyImpl(Object instance) {
            boolean empty = ((AutoBuyManager.Entry)instance).label180.isEmpty();
            String str2;
            if (empty) {
                String obj = ((AutoBuyManager.Entry)instance).label168;
                String str = ((AutoBuyManager.Entry)instance).label179;
                List list = ((AutoBuyManager.Entry)instance).entries18;
                str2 = ItemHelper.key(obj, str, list);
            } else {
                String obj2 = ((AutoBuyManager.Entry)instance).label180;
                str2 = ("ft:" + obj2);
            }

            return str2;
        }

        public static Object resolveObject562(Object obj, Object obj2) {
            ArrayList obj3 = new ArrayList();
            if (!((AutoBuyManager.Entry)obj2).entries18.isEmpty() && !((AutoBuyManager.Entry)obj2).label168.equals("minecraft:enchanted_book")) {
                String obj4 = ItemHelper.enchantText(((AutoBuyManager.Entry)obj2).entries18);
                obj3.add(obj4);
            }

            if (Long.compare(((AutoBuyManager.Entry)obj2).stamp27, 0L) <= 0) {
                obj3.add("укажите цену, чтобы начать скупать");
            } else {
                int obj5 = ((AutoBuyManager.Entry)obj2).count165;
                String str;
                if (obj5 > 0) {
                    int obj6 = ((AutoBuyManager.Entry)obj2).count165;
                    str = ("куплено " + obj6);
                } else {
                    str = "ещё не куплено";
                }

                obj3.add(str);
            }

            return String.join(" · ", obj3);
        }
    }

    public enum Intent {
        AUCTION,
        PARSE,
        ARENA,
        SHOP,
        HOP;

        public static Object resolveObject301(Object obj) {
            Enum obj2 = Enum.valueOf(AutoBuyManager.Intent.class, (String)obj);
            return (AutoBuyManager.Intent)obj2;
        }

        public static Object resolveObject477() {
            return (AutoBuyManager.Intent[])values().clone();
        }

        public static Object resolveObject226() {
            AutoBuyManager.Intent[] obj = new AutoBuyManager.Intent[5];
            AutoBuyManager.Intent auction = AUCTION;
            obj[0] = auction;
            AutoBuyManager.Intent parse = PARSE;
            obj[1] = parse;
            AutoBuyManager.Intent arena = ARENA;
            obj[2] = arena;
            AutoBuyManager.Intent shop = SHOP;
            obj[3] = shop;
            AutoBuyManager.Intent hop = HOP;
            obj[4] = hop;
            return obj;
        }
    }

    public record Listing(int slot, ItemStack stack, long price) {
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

        public int slot() {
            return slotImpl(this);
        }

        public ItemStack stack() {
            return (ItemStack)stackImpl(this);
        }

        public long price() {
            return priceImpl(this);
        }

        private static String buildText135(AutoBuyManager.Listing listing) {
            return RecordSupport.toString(listing, AutoBuyManager.Listing.class, "slot;stack;price", "1:slot\n1:stack\n1:price");
        }

        private static int calcNum252(AutoBuyManager.Listing listing) {
            return RecordSupport.hashCode(listing, AutoBuyManager.Listing.class, "slot;stack;price", "1:slot\n1:stack\n1:price");
        }

        private static boolean evalCheck554(AutoBuyManager.Listing listing, Object obj) {
            return RecordSupport.equals(listing, obj, AutoBuyManager.Listing.class, "slot;stack;price", "1:slot\n1:stack\n1:price");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck554((AutoBuyManager.Listing)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum252((AutoBuyManager.Listing)instance);
        }

        public static long priceImpl(Object instance) {
            return ((AutoBuyManager.Listing)instance).price;
        }

        public static int slotImpl(Object instance) {
            return ((AutoBuyManager.Listing)instance).slot;
        }

        public static Object stackImpl(Object instance) {
            return ((AutoBuyManager.Listing)instance).stack;
        }

        public static Object toStringImpl(Object instance) {
            return buildText135((AutoBuyManager.Listing)instance);
        }

        public static int readSlot2(AutoBuyManager.Listing listing) {
            return listing.slot;
        }

        public static ItemStack readStack(AutoBuyManager.Listing listing) {
            return listing.stack;
        }

        public static long readPrice(AutoBuyManager.Listing listing) {
            return listing.price;
        }

        public static void execStep877(Object obj, Object obj2, Object obj3) {
            int count = ((AutoBuyManager.Listing)obj3).stack.getCount();
            int i = ((AutoBuyManager.Entry)obj2).count165 + count;
            ((AutoBuyManager.Entry)obj2).count165 = i;
            long l = ((AutoBuyManager)obj).stamp32;
            long l2 = count;
            long l3 = l + l2;
            ((AutoBuyManager)obj).stamp32 = l3;
            long l4 = ((AutoBuyManager)obj).stamp33;
            long price = ((AutoBuyManager.Listing)obj3).price;
            long l5 = l4 + price;
            ((AutoBuyManager)obj).stamp33 = l5;
            long l6 = ((AutoBuyManager)obj).stamp34;
            long l7 = ((AutoBuyManager.Entry)obj2).stamp27;
            long l8 = count;
            long l9 = l7 * l8;
            long price2 = ((AutoBuyManager.Listing)obj3).price;
            long l10 = l9 - price2;
            long l11 = Math.max(0L, l10);
            long l12 = l6 + l11;
            ((AutoBuyManager)obj).stamp34 = l12;
            String str = ((AutoBuyManager.Entry)obj2).label175;
            String str2 = ("Куплено: " + str);
            AutoBuyManager.writeValue408((AutoBuyManager)obj, str2);
            long price3 = ((AutoBuyManager.Listing)obj3).price;
            AutoBuyManager.execStep673(obj, obj2, price3, false);
            if (((AutoBuyManager)obj).enabled53) {
                String obj4 = ((AutoBuyManager.Entry)obj2).label175;
                Object moneyResult = AutoBuyManager.moneyImpl(((AutoBuyManager.Listing)obj3).price);
                NotificationsHudWidget.push(("Куплено: " + obj4 + " за " + moneyResult), "cart");
            }

            AutoBuyManager.saveImpl(obj);
        }

        public static boolean evalCheck231(Object obj, Object obj2) {
            long price = ((AutoBuyManager.Listing)obj).price;
            long price2 = ((AutoBuyManager.Listing)obj2).price;
            if (Long.compare(price, price2) != 0) {
                return false;
            }

            int count = ((AutoBuyManager.Listing)obj).stack.getCount();
            int count2 = ((AutoBuyManager.Listing)obj2).stack.getCount();
            if (count != count2) {
                return false;
            }

            ItemStack stack = ((AutoBuyManager.Listing)obj).stack;
            ItemStack stack2 = ((AutoBuyManager.Listing)obj2).stack;
            return ItemStack.isSameItemSameComponents(stack, stack2);
        }
    }

    public record LogLine(long time, String item, String name, long price, boolean tooExpensive) {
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

        public long time() {
            return timeImpl(this);
        }

        public String item() {
            return (String)itemImpl(this);
        }

        public String name() {
            return (String)nameImpl(this);
        }

        public long price() {
            return priceImpl(this);
        }

        public boolean tooExpensive() {
            return tooExpensiveImpl(this);
        }

        private static String buildText47(AutoBuyManager.LogLine logLine) {
            return RecordSupport.toString(
                logLine, AutoBuyManager.LogLine.class, "time;item;name;price;tooExpensive", "1:time\n1:item\n1:name\n1:price\n1:tooExpensive"
            );
        }

        private static int calcNum214(AutoBuyManager.LogLine logLine) {
            return RecordSupport.hashCode(
                logLine, AutoBuyManager.LogLine.class, "time;item;name;price;tooExpensive", "1:time\n1:item\n1:name\n1:price\n1:tooExpensive"
            );
        }

        private static boolean evalCheck486(AutoBuyManager.LogLine logLine, Object obj) {
            return RecordSupport.equals(
                logLine, obj, AutoBuyManager.LogLine.class, "time;item;name;price;tooExpensive", "1:time\n1:item\n1:name\n1:price\n1:tooExpensive"
            );
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck486((AutoBuyManager.LogLine)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum214((AutoBuyManager.LogLine)instance);
        }

        public static Object itemImpl(Object instance) {
            return ((AutoBuyManager.LogLine)instance).item;
        }

        public static Object nameImpl(Object instance) {
            return ((AutoBuyManager.LogLine)instance).name;
        }

        public static long priceImpl(Object instance) {
            return ((AutoBuyManager.LogLine)instance).price;
        }

        public static long timeImpl(Object instance) {
            return ((AutoBuyManager.LogLine)instance).time;
        }

        public static Object toStringImpl(Object instance) {
            return buildText47((AutoBuyManager.LogLine)instance);
        }

        public static boolean tooExpensiveImpl(Object instance) {
            return ((AutoBuyManager.LogLine)instance).tooExpensive;
        }
    }

    public static final class Pending {
        public final AutoBuyManager.Entry entry1;
        public final AutoBuyManager.Listing listing1;
        public final Item item1;
        public int count166;
        public int count167;
        public int count168;
        public long stamp28;
        public long stamp29;
        public boolean enabled51;

        public Pending(AutoBuyManager.Entry entry, AutoBuyManager.Listing listing, int i) {
            this.entry1 = entry;
            this.listing1 = listing;
            this.item1 = ((ItemStack)AutoBuyManager.Listing.stackImpl(listing)).getItem();
            this.count166 = i;
        }
    }

    public enum Phase {
        SEARCH,
        TYPE,
        WALK,
        WAIT_OPEN,
        READ,
        WATCH,
        WAIT_CONFIRM,
        AFTER,
        ARENA,
        TELEPORT,
        SHOP,
        HOP_WAIT,
        SETTLE;

        public static Object resolveObject204(Object obj) {
            Enum obj2 = Enum.valueOf(AutoBuyManager.Phase.class, (String)obj);
            return (AutoBuyManager.Phase)obj2;
        }

        public static Object resolveObject708() {
            return (AutoBuyManager.Phase[])values().clone();
        }

        public static Object resolveObject81() {
            AutoBuyManager.Phase[] obj = new AutoBuyManager.Phase[13];
            AutoBuyManager.Phase search = SEARCH;
            obj[0] = search;
            AutoBuyManager.Phase type = TYPE;
            obj[1] = type;
            AutoBuyManager.Phase walk = WALK;
            obj[2] = walk;
            AutoBuyManager.Phase waitOpen = WAIT_OPEN;
            obj[3] = waitOpen;
            AutoBuyManager.Phase read = READ;
            obj[4] = read;
            AutoBuyManager.Phase watch = WATCH;
            obj[5] = watch;
            AutoBuyManager.Phase waitConfirm = WAIT_CONFIRM;
            obj[6] = waitConfirm;
            AutoBuyManager.Phase after = AFTER;
            obj[7] = after;
            AutoBuyManager.Phase arena = ARENA;
            obj[8] = arena;
            AutoBuyManager.Phase teleport = TELEPORT;
            obj[9] = teleport;
            AutoBuyManager.Phase shop = SHOP;
            obj[10] = shop;
            AutoBuyManager.Phase hopWait = HOP_WAIT;
            obj[11] = hopWait;
            AutoBuyManager.Phase settle = SETTLE;
            obj[12] = settle;
            return obj;
        }
    }

    public enum Server {
        FUNTIME("FunTime", "funtime"),
        SPOOKYTIME("SpookyTime", "spookytime"),
        HOLYWORLD("HolyWorld", "holyworld");

        public final String label181;
        public final String label182;

        Server(String str, String str2) {
            this.label181 = str;
            this.label182 = str2;
        }

        public static Object resolveObject416(Object obj) {
            Enum obj2 = Enum.valueOf(AutoBuyManager.Server.class, (String)obj);
            return (AutoBuyManager.Server)obj2;
        }

        public static Object resolveObject27() {
            return (AutoBuyManager.Server[])values().clone();
        }

        public static Object resolveObject432() {
            AutoBuyManager.Server[] obj = new AutoBuyManager.Server[3];
            AutoBuyManager.Server funtime = FUNTIME;
            obj[0] = funtime;
            AutoBuyManager.Server spookytime = SPOOKYTIME;
            obj[1] = spookytime;
            AutoBuyManager.Server holyworld = HOLYWORLD;
            obj[2] = holyworld;
            return obj;
        }
    }
}
