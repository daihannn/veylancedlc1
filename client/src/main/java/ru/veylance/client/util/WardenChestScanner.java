package ru.veylance.client.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Display.TextDisplay;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class WardenChestScanner {
    private final Map labelsByChest;
    private final Map table85;
    private final MillisTimer scanTimer;
    private Object level;
    private int anarchy;
    private boolean dirty;

    public WardenChestScanner() {
        this.labelsByChest = new HashMap();
        this.table85 = new HashMap();
        this.scanTimer = new MillisTimer();
        this.dirty = true;

        for (Object obj : WardenChestRoutes.ROUTES) {
            WardenChestRoute obj2 = (WardenChestRoute)obj;
            Map map = this.table85;
            Object chestResult = WardenChestRoute.chestImpl(obj2);
            BlockPos pos = BlockPos.containing((Position)WardenChestRoute.chestImpl(obj2)).below();
            AABB box = new AABB(pos).inflate(1.0, 4.0, 1.0);
            map.put(chestResult, box);
        }
    }

    public void reset() {
        resetImpl(this);
    }

    public void invalidate() {
        invalidateImpl(this);
    }

    public void scan(Minecraft minecraft, WardenWorldState worldState, int anarchy) {
        scanImpl(this, minecraft, worldState, anarchy);
    }

    private static List lmb_collect_label_0(Vec3 var0_arg) {
        Object obj = var0_arg;
        return (List)(new ArrayList());
        }

    private static Consumer<List> resolveConsumer18() {
        return ((Consumer)((_p0) -> { ((List)_p0).clear(); }));
    }

    private static Function<Vec3, List> resolveFunction40() {
        return ((Function)((_p0) -> WardenChestScanner.readValue1168((Vec3)_p0)));
    }

    public static void resetImpl(Object instance) {
        ((WardenChestScanner)instance).level = null;
        ((WardenChestScanner)instance).labelsByChest.clear();
        ((WardenChestScanner)instance).dirty = true;
    }

    public static void invalidateImpl(Object instance) {
        ((WardenChestScanner)instance).dirty = true;
    }

    public static void scanImpl(Object instance, Object minecraft, Object worldState, int i) {
        Object obj = instance;
        Object obj2 = minecraft;
        Object obj3 = worldState;
        if (((Minecraft)minecraft).level != null && i > 100) {
            Object level = ((WardenChestScanner)instance).level;
            ClientLevel level2 = ((Minecraft)minecraft).level;
            if (level != level2 || ((WardenChestScanner)instance).anarchy != i) {
                ((WardenChestScanner)instance).labelsByChest.clear();
                ClientLevel level3 = ((Minecraft)minecraft).level;
                ((WardenChestScanner)instance).level = level3;
                ((WardenChestScanner)instance).anarchy = i;
                ((WardenChestScanner)instance).dirty = true;
            }

            boolean openingSoon;
            label129: {
                int anarchy = ((WardenChestScanner)instance).anarchy;
                double next_opening_secondsResult = WardenWorldState.next_opening_secondsImpl(worldState, anarchy);
                if (!Double.isNaN(next_opening_secondsResult)) {
                    int obj4 = next_opening_secondsResult != 5.0
                        ? (!Double.isNaN(next_opening_secondsResult) && !Double.isNaN(5.0) ? Double.compare(next_opening_secondsResult, 5.0) : 1)
                        : 0;
                    if (obj4 < 0) {
                        openingSoon = true;
                        break label129;
                    }
                }

                openingSoon = false;
            }

            if (((WardenChestScanner)instance).dirty || openingSoon || MillisTimer.hasElapsedImpl(((WardenChestScanner)instance).scanTimer, 100L)) {
                ((WardenChestScanner)instance).dirty = false;
                MillisTimer.resetImpl(((WardenChestScanner)instance).scanTimer);
                int anarchy2 = ((WardenChestScanner)instance).anarchy;
                WardenWorldState.register_routesImpl(worldState, anarchy2);
                Collection col = ((WardenChestScanner)instance).labelsByChest.values();
                Consumer consumer = resolveConsumer18();
                col.forEach(consumer);

                for (Object obj5 : WardenChestRoutes.ROUTES) {
                    BlockPos obj6 = BlockPos.containing((Position)WardenChestRoute.chestImpl((WardenChestRoute)obj5)).below();
                    if (((ClientLevel)((WardenChestScanner)obj).level).hasChunkAt(obj6)) {
                        int obj7;
                        BlockState state;
                        boolean flag;
                        label113: {
                            obj7 = ((WardenChestScanner)obj).anarchy;
                            state = ((ClientLevel)((WardenChestScanner)obj).level).getBlockState(obj6);
                            if (((Minecraft)obj2).player != null) {
                                Vec3 obj8 = ((Minecraft)obj2).player.position();
                                Vec3 vec = Vec3.atCenterOf(obj6);
                                double d = obj8.distanceToSqr(vec);
                                int i2 = d != 25.0 ? (!Double.isNaN(d) && !Double.isNaN(25.0) ? Double.compare(d, 25.0) : 1) : 0;
                                if (i2 < 0) {
                                    flag = true;
                                    break label113;
                                }
                            }

                            flag = false;
                        }

                        WardenWorldState.observe_blockImpl(obj3, obj7, obj6, state, flag);
                    }
                }

                for (Object obj9 : ((ClientLevel)((WardenChestScanner)obj).level).entitiesForRendering()) {
                    Entity obj10 = (Entity)obj9;
                    execStep794(obj, obj10);
                }

                for (Object obj11 : WardenChestRoutes.ROUTES) {
                    Object chestResult = WardenChestRoute.chestImpl((WardenChestRoute)obj11);
                    BlockPos pos = BlockPos.containing((Position)chestResult).below();
                    if (((ClientLevel)((WardenChestScanner)obj).level).hasChunkAt(pos)) {
                        Object obj12 = ((WardenChestScanner)obj).labelsByChest.get(chestResult);
                        List list = (List)obj12;
                        int anarchy3 = ((WardenChestScanner)obj).anarchy;
                        Object obj13 = ((Map)WardenWorldState.chestsImpl(obj3, anarchy3)).get(chestResult);
                        WardenChestState wardenChestState = (WardenChestState)obj13;
                        if (list != null && evalCheck(list)) {
                            WardenChestState.execStep940(wardenChestState);
                        } else {
                            WardenTimerLabel obj14;
                            if (list != null && !list.isEmpty()) {
                                obj14 = WardenTimerLabel.read(list);
                            } else {
                                obj14 = null;
                            }

                            if (obj14 != null) {
                                WardenChestState.observeTimerLabelImpl(wardenChestState, obj14);
                            } else if (((Minecraft)obj2).player != null) {
                                double obj15 = ((Minecraft)obj2).player.position().distanceToSqr((Vec3)chestResult);
                                int i3 = obj15 != 400.0 ? (!Double.isNaN(obj15) && !Double.isNaN(400.0) ? Double.compare(obj15, 400.0) : 1) : 0;
                                if (i3 < 0) {
                                    WardenChestState.execStep55(wardenChestState);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public static boolean evalCheck(Object obj) {
        for (Object obj2 : (List)obj) {
            String obj3 = ChatFormatting.stripFormatting((String)obj2);
            if (obj3 != null) {
                Locale root = Locale.ROOT;
                if (obj3.toLowerCase(root).contains("испытани")) {
                    return true;
                }
            }
        }

        return false;
    }

    public static void execStep794(Object obj, Object obj2) {
        if (!((Entity)obj2).isRemoved()) {
            boolean obj3 = obj2 instanceof TextDisplay;
            Component component;
            if (obj3) {
                component = ((TextDisplay)obj2).getText();
            } else {
                boolean obj4 = obj2 instanceof ArmorStand;
                if (!obj4) {
                    return;
                }

                component = ((Entity)obj2).getCustomName();
            }

            if (component != null) {
                Vec3 obj5 = ((Entity)obj2).position();
                Object obj6 = resolveObject164(obj, obj5);
                if (obj6 != null) {
                    Map labelsByChest = ((WardenChestScanner)obj).labelsByChest;
                    Function func = resolveFunction40();
                    Object obj7 = labelsByChest.computeIfAbsent(obj6, func);
                    List list = (List)obj7;
                    String string = component.getString();
                    list.add(string);
                }
            }
        }
    }

    public static Object resolveObject164(Object obj, Object obj2) {
        Object obj3 = obj2;
        Vec3 vec = Vec3.atCenterOf(BlockPos.containing((Position)obj2));
        if (WardenChestRoutes.find(vec) != null) {
            return vec;
        }

        Vec3 obj4 = null;
        double positiveInfinity = Double.POSITIVE_INFINITY;

        for (Object obj5 : ((WardenChestScanner)obj).table85.entrySet()) {
            Entry obj6 = (Entry)obj5;
            Object key = obj6.getKey();
            Vec3 vec2 = (Vec3)key;
            double d = ((Vec3)obj3).distanceToSqr(vec2);
            int i = d != positiveInfinity ? (!Double.isNaN(d) && !Double.isNaN(positiveInfinity) ? Double.compare(d, positiveInfinity) : 1) : 0;
            if (i < 0) {
                Object obj7 = obj6.getValue();
                if (((AABB)obj7).contains((Vec3)obj3)) {
                    Object key2 = obj6.getKey();
                    obj4 = (Vec3)key2;
                    positiveInfinity = d;
                }
            }
        }

        return obj4;
    }

    public static List readValue1168(Vec3 vec) {
        return lmb_collect_label_0(vec);
    }

}
