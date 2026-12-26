package ru.veylance.client.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;

public final class BrewingRecipeChain {
    private static Object state508;
    private static Object state509;
    public static final BrewingRecipeChain.State WATER;
    private final List reagents;
    private final List states;
    private final boolean enabled407;

    private BrewingRecipeChain(List list, List list2, boolean flag) {
        this.reagents = list;
        this.states = list2;
        this.enabled407 = flag;
    }

    public static boolean isReagent(Item item_arg) {
        Object item = item_arg;
        execStep343();
        Object obj = state509;
        Object obj2 = resolveObject292(item);
        return ((Set)obj).contains(obj2);
        }

    public static BrewingRecipeChain.State mix(BrewingRecipeChain.State input, Item reagent) {
        return (BrewingRecipeChain.State)mixImpl(input, reagent);
    }

    public static BrewingRecipeChain.State of(ItemStack stack) {
        return (BrewingRecipeChain.State)resolveObject648(stack);
    }

    public static ItemStack toStack(BrewingRecipeChain.State state) {
        return (ItemStack)toStackImpl(state);
    }

    public static BrewingRecipeChain build(List var0_arg) {
        Object obj = var0_arg;
        ArrayList list = new ArrayList();
        boolean flag = false;
        boolean empty = ((List)obj).isEmpty();
        Item item;
        if (empty) {
            item = null;
        } else {
            Object first = ((List)obj).getFirst();
            item = (Item)first;
        }

        if (item != null) {
            Item netherWart = Items.NETHER_WART;
            if (item != netherWart) {
                if (mixImpl(new BrewingRecipeChain.State("potion", "awkward"), item) != null && evalCheck307(mixImpl(WATER, item))) {
                    Item netherWart2 = Items.NETHER_WART;
                    list.add(netherWart2);
                    flag = true;
                }
            }
        }

        list.addAll((Collection)obj);
        ArrayList list2 = new ArrayList();
        BrewingRecipeChain.State water = WATER;
        list2.add(water);
        ArrayList list3 = new ArrayList();

        for (Object obj2 : list) {
            Item obj3 = (Item)obj2;
            Object last = list2.getLast();
            Object mixResult = mixImpl((BrewingRecipeChain.State)last, obj3);
            if (mixResult == null) {
                break;
            }

            list3.add(obj3);
            list2.add(mixResult);
        }

        return (BrewingRecipeChain)(flag && !list3.isEmpty() ? new BrewingRecipeChain(list3, list2, true) : new BrewingRecipeChain(list3, list2, false));
        }

    public static List parseReagents(String text_arg) {
        Object text = text_arg;
        ArrayList obj = new ArrayList();
        if (text != null && !((String)text).isBlank()) {
            String[] obj2 = ((String)text).split(",");
            int length = Array.getLength(obj2);

            for (int i = 0; i < length; i++) {
                Identifier obj3 = Identifier.tryParse(obj2[i].trim());
                if (obj3 != null) {
                    Object ITEMValue = BuiltInRegistries.ITEM.getValue(obj3);
                    Item item = (Item)ITEMValue;
                    Item air = Items.AIR;
                    if (item != air) {
                        obj.add(item);
                    }
                }
            }

            return (List)(obj);
        } else {
            return (List)(obj);
        }

        }

    public static String formatReagents(List var0_arg) {
        Object obj = var0_arg;
        ArrayList list = new ArrayList();

        for (Object obj2 : (List)obj) {
            Item obj3 = (Item)obj2;
            String str = BuiltInRegistries.ITEM.getKey(obj3).toString();
            list.add(str);
        }

        return (String)(String.join(",", list));
        }

    public int computeIndex131() {
        return runStep349(this);
    }

    public boolean check233() {
        return runStep291(this);
    }

    public List reagents() {
        return (List)reagentsImpl(this);
    }

    public int stepCount() {
        return stepCountImpl(this);
    }

    public boolean ready() {
        return readyImpl(this);
    }

    public BrewingRecipeChain.State result() {
        return (BrewingRecipeChain.State)resultImpl(this);
    }

    public ItemStack resultStack() {
        return (ItemStack)resultStackImpl(this);
    }

    public int stepOf(ItemStack stack) {
        return stepOfImpl(this, stack);
    }

    public boolean isResult(ItemStack stack) {
        return isResultImpl(this, stack);
    }

    public Item reagentAt(int step) {
        return (Item)reagentAtImpl(this, step);
    }

    private static String lmb_of_0(ResourceKey var0_arg) {
        Object obj = var0_arg;
        return (String)(((ResourceKey)obj).identifier().getPath());
        }

    private static Function<ResourceKey, String> resolveFunction3() {
        return ((Function)((_p0) -> BrewingRecipeChain.readValue565((ResourceKey)_p0)));
    }

    public static Object mixImpl(Object input, Object reagent) {
        execStep343();
        Object obj = state508;
        Object obj2 = resolveObject292(reagent);
        BrewingRecipeChain.Key key = new BrewingRecipeChain.Key((BrewingRecipeChain.State)input, (String)obj2);
        Object obj3 = ((Map)obj).get(key);
        return (BrewingRecipeChain.State)obj3;
    }

    public static Object resolveObject648(Object obj) {
        if (((ItemStack)obj).isEmpty()) {
            return null;
        }

        DataComponentType potionContents = DataComponents.POTION_CONTENTS;
        Object obj2 = ((ItemStack)obj).get(potionContents);
        PotionContents potionContents2 = (PotionContents)obj2;
        if (potionContents2 != null && !potionContents2.potion().isEmpty()) {
            Object obj3 = potionContents2.potion().get();
            Optional opt = ((Holder)obj3).unwrapKey();
            Function func = resolveFunction3();
            Optional opt2 = opt.map(func);
            Object obj4 = opt2.orElse(null);
            String str = (String)obj4;
            BrewingRecipeChain.State state;
            if (str == null) {
                state = null;
            } else {
                Object obj5 = resolveObject292(((ItemStack)obj).getItem());
                state = new BrewingRecipeChain.State((String)obj5, str);
            }

            return state;
        } else {
            return null;
        }
    }

    public static boolean readyImpl(Object instance) {
        boolean empty = ((BrewingRecipeChain)instance).reagents.isEmpty();
        return !empty;
    }

    public static Object resultImpl(Object instance) {
        Object last = ((BrewingRecipeChain)instance).states.getLast();
        return (BrewingRecipeChain.State)last;
    }

    public static int runStep349(Object obj) {
        int obj2 = ((BrewingRecipeChain)obj).reagents.size();
        boolean flag = ((BrewingRecipeChain)obj).enabled407;
        byte b;
        if (flag) {
            b = 1;
        } else {
            b = 0;
        }

        return obj2 - b;
    }

    public static boolean runStep291(Object obj) {
        return ((BrewingRecipeChain)obj).enabled407;
    }

    public static int stepCountImpl(Object instance) {
        return ((BrewingRecipeChain)instance).reagents.size();
    }

    public static boolean isResultImpl(Object instance, Object stack) {
        Object obj = resolveObject648(stack);
        if (readyImpl(instance) && obj != null) {
            Object resultResult = resultImpl(instance);
            return BrewingRecipeChain.State.equalsImpl(obj, resultResult);
        } else {
            return false;
        }
    }

    public static Object reagentAtImpl(Object instance, int step) {
        if (step >= 0) {
            int obj = ((BrewingRecipeChain)instance).reagents.size();
            if (step < obj) {
                Object obj2 = ((BrewingRecipeChain)instance).reagents.get(step);
                return (Item)obj2;
            }
        }

        return null;
    }

    public static Object reagentsImpl(Object instance) {
        return ((BrewingRecipeChain)instance).reagents;
    }

    public static Object resultStackImpl(Object instance) {
        return toStackImpl(resultImpl(instance));
    }

    public static Object toStackImpl(Object state) {
        if (state == null) {
            return ItemStack.EMPTY;
        }

        DefaultedRegistry item = BuiltInRegistries.ITEM;
        Identifier id = Identifier.withDefaultNamespace((String)BrewingRecipeChain.State.itemImpl(state));
        Object obj = item.getValue(id);
        Item item2 = (Item)obj;
        Registry potion = BuiltInRegistries.POTION;
        Identifier id2 = Identifier.withDefaultNamespace((String)BrewingRecipeChain.State.potionImpl(state));
        Object obj2 = potion.get(id2).orElse(null);
        Holder holder = (Holder)obj2;
        Item air = Items.AIR;
        return item2 != air && holder != null ? PotionContents.createItemStack(item2, holder) : ItemStack.EMPTY;
    }

    public static int stepOfImpl(Object instance, Object stack) {
        Object obj = instance;
        Object obj2 = resolveObject648(stack);
        if (obj2 == null) {
            return -1;
        }

        int obj3 = 0;

        while (true) {
            int obj4 = ((BrewingRecipeChain)obj).states.size() - 1;
            if (obj3 >= obj4) {
                return -1;
            }

            Object obj5 = ((BrewingRecipeChain)obj).states.get(obj3);
            if (BrewingRecipeChain.State.equalsImpl((BrewingRecipeChain.State)obj5, obj2)) {
                return obj3;
            }

            obj3++;
        }
    }

    public static void execStep343() {
        if (state508 == null) {
            HashMap obj = new HashMap();
            LinkedHashSet linkedHashSet = new LinkedHashSet();

            try (InputStream resourceAsStream = BrewingRecipeChain.class.getResourceAsStream("/assets/veylance/brewing.txt")) {
                if (resourceAsStream != null) {
                    Charset utf8 = StandardCharsets.UTF_8;
                    InputStreamReader inputStreamReader = new InputStreamReader(resourceAsStream, utf8);
                    BufferedReader bufferedReader = new BufferedReader(inputStreamReader);

                    while (true) {
                        String obj2 = bufferedReader.readLine();
                        if (obj2 == null) {
                            break;
                        }

                        String[] obj3 = obj2.trim().split(" ");
                        if (Array.getLength(obj3) == 5) {
                            Object obj4 = obj3[0];
                            Object obj5 = obj3[1];
                            BrewingRecipeChain.State state = new BrewingRecipeChain.State((String)obj4, (String)obj5);
                            Object obj6 = obj3[2];
                            BrewingRecipeChain.Key key = new BrewingRecipeChain.Key(state, (String)obj6);
                            Object obj7 = obj3[3];
                            Object obj8 = obj3[4];
                            BrewingRecipeChain.State state2 = new BrewingRecipeChain.State((String)obj7, (String)obj8);
                            obj.put(key, state2);
                            Object obj9 = obj3[2];
                            linkedHashSet.add(obj9);
                        }
                    }
                }
            } catch (Throwable failure3) {
                if (!(failure3 instanceof Exception failure)) {
                    throw Exceptions.rethrow(failure3);
                }
            }

            state508 = obj;
            state509 = linkedHashSet;
        }


    }

    public static Object resolveObject292(Object obj) {
        return BuiltInRegistries.ITEM.getKey((Item)obj).getPath();
    }

    public static boolean evalCheck307(Object obj) {
        return obj == null
            || ((String)BrewingRecipeChain.State.potionImpl(obj)).equals("mundane")
            || ((String)BrewingRecipeChain.State.potionImpl(obj)).equals("thick");
    }

    public static String readValue565(ResourceKey resourceKey) {
        return lmb_of_0(resourceKey);
    }

    static {
        BrewingRecipeChain.State water = new BrewingRecipeChain.State("potion", "water");
        WATER = water;
    }

    public record Key(BrewingRecipeChain.State input, String reagent) {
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

        public BrewingRecipeChain.State input() {
            return (BrewingRecipeChain.State)inputImpl(this);
        }

        public String reagent() {
            Object instance = this;
            return (String)(((BrewingRecipeChain.Key)instance).reagent);
                }

        private static String buildText29(BrewingRecipeChain.Key key) {
            return RecordSupport.toString(key, BrewingRecipeChain.Key.class, "input;reagent", "1:input\n1:reagent");
        }

        private static int calcNum251(BrewingRecipeChain.Key key) {
            return RecordSupport.hashCode(key, BrewingRecipeChain.Key.class, "input;reagent", "1:input\n1:reagent");
        }

        private static boolean evalCheck517(BrewingRecipeChain.Key key, Object obj) {
            return RecordSupport.equals(key, obj, BrewingRecipeChain.Key.class, "input;reagent", "1:input\n1:reagent");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck517((BrewingRecipeChain.Key)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum251((BrewingRecipeChain.Key)instance);
        }

        public static Object inputImpl(Object instance) {
            return ((BrewingRecipeChain.Key)instance).input;
        }

        public static Object toStringImpl(Object instance) {
            return buildText29((BrewingRecipeChain.Key)instance);
        }
    }

    public record State(String item, String potion) {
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

        public String item() {
            return (String)itemImpl(this);
        }

        public String potion() {
            return (String)potionImpl(this);
        }

        private static String buildText9(BrewingRecipeChain.State state) {
            return RecordSupport.toString(state, BrewingRecipeChain.State.class, "item;potion", "1:item\n1:potion");
        }

        private static int calcNum219(BrewingRecipeChain.State state) {
            return RecordSupport.hashCode(state, BrewingRecipeChain.State.class, "item;potion", "1:item\n1:potion");
        }

        private static boolean evalCheck493(BrewingRecipeChain.State state, Object obj) {
            return RecordSupport.equals(state, obj, BrewingRecipeChain.State.class, "item;potion", "1:item\n1:potion");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck493((BrewingRecipeChain.State)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum219((BrewingRecipeChain.State)instance);
        }

        public static Object itemImpl(Object instance) {
            return ((BrewingRecipeChain.State)instance).item;
        }

        public static Object potionImpl(Object instance) {
            return ((BrewingRecipeChain.State)instance).potion;
        }

        public static Object toStringImpl(Object instance) {
            return buildText9((BrewingRecipeChain.State)instance);
        }
    }
}
