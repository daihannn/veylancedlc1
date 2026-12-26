package ru.veylance.client.util;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class WardenWorldState {
    public final Map homesByAnarchy;
    public final Map chestsByAnarchy;
    public final AABB aABB1;
    public int count940;
    private final Map table86;
    private Runnable homeChangeListener;

    public WardenWorldState() {
        this.homesByAnarchy = new HashMap();
        this.chestsByAnarchy = new HashMap();
        double d = -2079.5;
        double d2 = -90.0;
        double d3 = -2079.5;
        double d4 = -1918.5;
        double d5 = -1918.5;
        this.aABB1 = new AABB(d, d2, d3, d4, 11.0, d5);
        this.table86 = new HashMap();
        this.homeChangeListener = resolveRunnable19();
    }

    public List homes(int i) {
        return (List)homesImpl(this, i);
    }

    public Map chests(int i) {
        return (Map)chestsImpl(this, i);
    }

    public void observe_block(int i, BlockPos pos, BlockState state, boolean flag) {
        observe_blockImpl(this, i, pos, state, flag);
    }

    public void register_routes(int i) {
        register_routesImpl(this, i);
    }

    public int timer_count(int i) {
        return timer_countImpl(this, i);
    }

    public double next_opening_seconds(int i) {
        return next_opening_secondsImpl(this, i);
    }

    public void process233(int i, Vec3 vec, int i2, boolean flag, boolean flag2) {
        execStep660(this, i, vec, i2, flag, flag2);
    }

    public void setHomeChangeListener(Runnable listener) {
        setHomeChangeListenerImpl(this, listener);
    }

    public void register_home(WardenHome wardenHome) {
        register_homeImpl(this, wardenHome);
    }

    public void process232() {
        execStep298(this);
    }

    public void observe_command(String str, Vec3 vec, int i) {
        observe_commandImpl(this, str, vec, i);
    }

    public void observe_home_message(String str, int i) {
        observe_home_messageImpl(this, str, i);
    }

    public void process234() {
        execStep608(this);
    }

    private boolean lmb_observe_home_message_1(String var1_arg, WardenHome var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        return runStep99(obj, obj3, obj2);
        }

    private static boolean lmb_observe_home_message_0(String var0_arg, WardenHome var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((String)WardenHome.nameImpl(obj2)).equals(obj);
        }

    private static boolean lmb_observe_command_0(String var0_arg, WardenHome var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((String)WardenHome.nameImpl(obj2)).equals(obj);
        }

    private static boolean lmb_register_home_0(WardenHome var0_arg, WardenHome var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object nameResult = WardenHome.nameImpl(obj2);
        Object nameResult2 = WardenHome.nameImpl(obj);
        return ((String)nameResult).equals(nameResult2);
        }

    private static double lmb_next_opening_seconds_0(WardenChestState var0_arg) {
        Object obj = var0_arg;
        double secondsUntilOpeningResult = WardenChestState.secondsUntilOpeningImpl(obj);
        return Math.max(0.0, secondsUntilOpeningResult);
        }

    private static boolean lmb_timer_count_0(WardenChestState var0_arg) {
        Object obj = var0_arg;
        return !((WardenChestState)obj).enabled287 && WardenChestState.runStep100(obj);
        }

    private static WardenChestState lmb_register_routes_0(Vec3 var0_arg) {
        Object obj = var0_arg;
        return (WardenChestState)(new WardenChestState());
        }

    private static WardenChestState lmb_observe_block_0(Vec3 var0_arg) {
        Object obj = var0_arg;
        return (WardenChestState)(new WardenChestState());
        }

    private static Map lmb_chests_0(Integer var0_arg) {
        Object obj = var0_arg;
        return (Map)(new HashMap());
        }

    private static List lmb_homes_0(Integer var0_arg) {
        Object obj = var0_arg;
        return (List)(new ArrayList());
        }

    private static void lmb_new_0() {
        }

    private static Runnable resolveRunnable19() {
        return ((Runnable)(() -> { WardenWorldState.writeValue483(); }));
    }

    private static Function<Integer, List> resolveFunction19() {
        return ((Function)((_p0) -> WardenWorldState.readValue732((Integer)_p0)));
    }

    private static Function<Integer, Map> resolveFunction16() {
        return ((Function)((_p0) -> WardenWorldState.readValue733((Integer)_p0)));
    }

    private static Function<Vec3, WardenChestState> resolveFunction78() {
        return ((Function)((_p0) -> WardenWorldState.readValue734((Vec3)_p0)));
    }

    private static Function<Vec3, WardenChestState> resolveFunction56() {
        return ((Function)((_p0) -> WardenWorldState.readValue735((Vec3)_p0)));
    }

    private static Predicate<WardenChestState> resolvePredicate91() {
        return ((Predicate)((_p0) -> WardenWorldState.readValue736((WardenChestState)_p0)));
    }

    private static Predicate<WardenChestState> resolvePredicate213() {
        return ((Predicate)((_p0) -> ((WardenChestState)_p0).check177()));
    }

    private static ToDoubleFunction resolveToDoubleFunction5() {
        return ((ToDoubleFunction)((_p0) -> WardenWorldState.readValue737((WardenChestState)_p0)));
    }

    private static Predicate<WardenHome> resolvePredicate198(WardenHome wardenHome) {
        return makeReturn374(wardenHome);
    }

    private static Predicate<WardenHome> resolvePredicate69(String str) {
        return makeReturn375(str);
    }

    private static Predicate<WardenHome> resolvePredicate125(String str) {
        return makeReturn376(str);
    }

    private static Predicate<WardenHome> resolvePredicate211(WardenWorldState wardenWorldState, String str) {
        return makeReturn377(wardenWorldState, str);
    }

    private static Predicate<MillisTimer> resolvePredicate160() {
        return ((Predicate)((_p0) -> ((MillisTimer)_p0).isDue()));
    }

    private static Consumer<WardenChestState> resolveConsumer22() {
        return ((Consumer)((_p0) -> { ((WardenChestState)_p0).process223(); }));
    }

    public static Object chestsImpl(Object instance, int i) {
        Map chestsByAnarchy = ((WardenWorldState)instance).chestsByAnarchy;
        Integer i2 = i;
        Function func = resolveFunction16();
        Object obj = chestsByAnarchy.computeIfAbsent(i2, func);
        return (Map)obj;
    }

    public static void execStep298(Object obj) {
        ((WardenWorldState)obj).table86.clear();
    }

    public static void execStep660(Object obj, int i, Object obj2, int i2, boolean flag, boolean flag2) {
        Object obj3 = ((Map)chestsImpl(obj, i)).get(obj2);
        WardenChestState wardenChestState = (WardenChestState)obj3;
        if (wardenChestState != null && WardenChestState.runStep53(wardenChestState, i2, flag, flag2)) {
            int obj4 = ((WardenWorldState)obj).count940 + 1;
            ((WardenWorldState)obj).count940 = obj4;
        }
    }

    public static Object homesImpl(Object instance, int i) {
        Map homesByAnarchy = ((WardenWorldState)instance).homesByAnarchy;
        Integer i2 = i;
        Function func = resolveFunction19();
        Object obj = homesByAnarchy.computeIfAbsent(i2, func);
        return (List)obj;
    }

    public static double next_opening_secondsImpl(Object instance, int i) {
        Stream obj = ((Map)chestsImpl(instance, i)).values().stream();
        Predicate pred = resolvePredicate213();
        Stream stream2 = obj.filter(pred);
        ToDoubleFunction toDoubleFunction = resolveToDoubleFunction5();
        OptionalDouble optionalDouble = stream2.mapToDouble(toDoubleFunction).min();
        double d = Double.longBitsToDouble(9221120237041090560L);
        return optionalDouble.orElse(d);
    }

    public static void observe_blockImpl(Object instance, int i, Object obj, Object obj2, boolean flag) {
        if (i > 100) {
            Vec3 obj3 = Vec3.atCenterOf(((BlockPos)obj).above());
            if (WardenChestRoutes.find(obj3) != null) {
                Block voidAir = Blocks.VOID_AIR;
                if (!((BlockState)obj2).is(voidAir)) {
                    WardenChestState obj5;
                    boolean flag2;
                    label18: {
                        Object chestsResult = chestsImpl(instance, i);
                        Function func = resolveFunction78();
                        Object obj4 = ((Map)chestsResult).computeIfAbsent(obj3, func);
                        obj5 = (WardenChestState)obj4;
                        Block chest = Blocks.CHEST;
                        if (!((BlockState)obj2).is(chest)) {
                            Block trappedChest = Blocks.TRAPPED_CHEST;
                            if (!((BlockState)obj2).is(trappedChest)) {
                                Block barrel = Blocks.BARREL;
                                if (!((BlockState)obj2).is(barrel)) {
                                    flag2 = false;
                                    break label18;
                                }
                            }
                        }

                        flag2 = true;
                    }

                    String string = ((BlockState)obj2).getBlock().getName().getString();
                    WardenChestState.execStep414(obj5, flag2, string, flag);
                }
            }
        }
    }

    public static void observe_commandImpl(Object instance, Object obj, Object obj2, int i) {
        String[] obj3 = ((String)obj).split(" ");
        if (Array.getLength(obj3) >= 2 && obj3[0].equals("sethome") && !obj3[1].isBlank()) {
            Object obj4 = obj3[1];
            Collection col = ((WardenWorldState)instance).table86.values();
            Predicate pred = resolvePredicate69((String)obj4);
            col.removeIf(pred);
            MillisTimer millisTimer = new MillisTimer();
            MillisTimer.setElapsedMillisImpl(millisTimer, -15000L);
            Map map = ((WardenWorldState)instance).table86;
            MillisTimer millisTimer2 = new MillisTimer();
            WardenHome wardenHome = new WardenHome((String)obj4, (Vec3)obj2, i, millisTimer2);
            map.put(millisTimer, wardenHome);
        }

    }

    public static void observe_home_messageImpl(Object instance, Object obj, int i) {
        if (((String)obj).startsWith("[⚝] Точка дома ") && ((String)obj).endsWith(" удалена")) {
            String obj2 = ((String)obj).replace("[⚝] Точка дома ", "").replace(" удалена", "");
            if (!obj2.isEmpty()) {
                Object homesResult = homesImpl(instance, i);
                Predicate pred = resolvePredicate125(obj2);
                if (((List)homesResult).removeIf(pred)) {
                    ((WardenWorldState)instance).homeChangeListener.run();
                }
            }
        } else if (((String)obj).equals("⚡ Точка дома установлена.") && !((WardenWorldState)instance).table86.isEmpty()) {
            Object obj3 = ((WardenWorldState)instance).table86.values().iterator().next();
            Object nameResult = WardenHome.nameImpl((WardenHome)obj3);
            Collection col = ((WardenWorldState)instance).table86.values();
            Predicate pred2 = resolvePredicate211((WardenWorldState)instance, (String)nameResult);
            col.removeIf(pred2);
        }
    }

    public static void setHomeChangeListenerImpl(Object instance, Object listener) {
        ((WardenWorldState)instance).homeChangeListener = (Runnable)listener;
    }

    public static void register_homeImpl(Object instance, Object obj) {
        int anarchyResult = WardenHome.anarchyImpl(obj);
        Object homesResult = homesImpl(instance, anarchyResult);
        Predicate pred = resolvePredicate198((WardenHome)obj);
        ((List)homesResult).removeIf(pred);
        ((List)homesResult).add(obj);
        ((WardenWorldState)instance).homeChangeListener.run();
    }

    public static void register_routesImpl(Object instance, int i) {
        int obj = i;
        Object chestsResult = chestsImpl(instance, i);

        for (Object obj2 : WardenChestRoutes.ROUTES) {
            WardenChestRoute obj3 = (WardenChestRoute)obj2;
            Object chestResult = WardenChestRoute.chestImpl(obj3);
            Function func = resolveFunction56();
            Object obj4 = ((Map)chestsResult).computeIfAbsent(chestResult, func);
            WardenChestState wardenChestState = (WardenChestState)obj4;
            int i2 = (int)Math.floor(((Vec3)WardenChestRoute.chestImpl(obj3)).x);
            int i3 = (int)Math.floor(((Vec3)WardenChestRoute.chestImpl(obj3)).y);
            int i4 = (int)Math.floor(((Vec3)WardenChestRoute.chestImpl(obj3)).z);
            String str = (obj + "@" + i2 + "," + i3 + "," + i4);
            wardenChestState.label384 = str;
        }
    }

    public static void execStep608(Object obj) {
        Set obj2 = ((WardenWorldState)obj).table86.keySet();
        Predicate pred = resolvePredicate160();
        obj2.removeIf(pred);

        for (Object obj3 : ((WardenWorldState)obj).chestsByAnarchy.values()) {
            Collection obj4 = ((Map)obj3).values();
            Consumer consumer = resolveConsumer22();
            obj4.forEach(consumer);
        }
    }

    public static int timer_countImpl(Object instance, int i) {
        Stream obj = ((Map)chestsImpl(instance, i)).values().stream();
        Predicate pred = resolvePredicate91();
        return (int)obj.filter(pred).count();
    }

    public static boolean runStep99(Object obj, Object obj2, Object obj3) {
        if (!((String)WardenHome.nameImpl(obj2)).equals(obj3)) {
            return false;
        }

        register_homeImpl(obj, obj2);
        return true;
    }

    public static Predicate<WardenHome> makeReturn374(WardenHome wardenHome) {
        return (_p0) -> WardenWorldState.readValue738(wardenHome, (WardenHome)_p0);
    }

    public static Predicate<WardenHome> makeReturn375(String str) {
        return (_p0) -> WardenWorldState.readValue739(str, (WardenHome)_p0);
    }

    public static Predicate<WardenHome> makeReturn376(String str) {
        return (_p0) -> WardenWorldState.readValue740(str, (WardenHome)_p0);
    }

    public static Predicate<WardenHome> makeReturn377(WardenWorldState wardenWorldState, String str) {
        return (_p0) -> WardenWorldState.readValue741(wardenWorldState, str, (WardenHome)_p0);
    }

    public static void writeValue483() {
        lmb_new_0();
    }

    public static List readValue732(Integer i) {
        return lmb_homes_0(i);
    }

    public static Map readValue733(Integer i) {
        return lmb_chests_0(i);
    }

    public static WardenChestState readValue734(Vec3 vec) {
        return lmb_observe_block_0(vec);
    }

    public static WardenChestState readValue735(Vec3 vec) {
        return lmb_register_routes_0(vec);
    }

    public static boolean readValue736(WardenChestState wardenChestState) {
        return lmb_timer_count_0(wardenChestState);
    }

    public static double readValue737(WardenChestState wardenChestState) {
        return lmb_next_opening_seconds_0(wardenChestState);
    }

    public static boolean readValue738(WardenHome wardenHome, WardenHome wardenHome2) {
        return lmb_register_home_0(wardenHome, wardenHome2);
    }

    public static boolean readValue739(String str, WardenHome wardenHome) {
        return lmb_observe_command_0(str, wardenHome);
    }

    public static boolean readValue740(String str, WardenHome wardenHome) {
        return lmb_observe_home_message_0(str, wardenHome);
    }

    public static boolean readValue741(WardenWorldState wardenWorldState, String str, WardenHome wardenHome) {
        return wardenWorldState.lmb_observe_home_message_1(str, wardenHome);
    }

}
