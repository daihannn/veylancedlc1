package ru.veylance.client.util;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.module.combat.killaura.MouseRotationQuantizer;
import ru.veylance.client.hud.NotificationsHudWidget;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Array;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class BrewAimRecorder {
    public static final BrewAimRecorder INSTANCE;
    private static final int count1009 = 6;
    private static final int count1010 = 40;
    private static final int count1011 = 60000;
    private static final int count1012 = 1314406961;
    private static final int count1013 = 8;
    private static final float[] ratioArray92;
    private static final float ratio1319 = 90.0F;
    private final List entries105;
    private final List entries106;
    private final List entries107;
    private final List entries108;
    private final List entries109;
    private final ArrayDeque arrayDeque12;
    private Object state504;
    private Object state505;
    private long stamp353;
    private long stamp354;
    private long stamp355;
    private boolean enabled402;
    private boolean enabled403;
    private boolean enabled404;
    private int count1014;
    private int count1015;
    private volatile Object state506;
    private volatile float ratio1320;
    private volatile String label390;
    private int count1016;
    private float ratio1321;
    private float ratio1322;
    private float ratio1323;
    private float ratio1324;
    private final float[] ratioArray93;

    private BrewAimRecorder() {
        this.entries105 = new ArrayList();
        this.entries106 = new ArrayList();
        this.entries107 = new ArrayList();
        this.entries108 = new ArrayList();
        this.entries109 = new ArrayList();
        this.arrayDeque12 = new ArrayDeque();
        this.stamp354 = -1L;
        this.stamp355 = -1L;
        this.ratio1320 = -1.0F;
        this.label390 = "";
        this.count1016 = -1;
        this.ratioArray93 = new float[2];
    }

    public boolean recording() {
        return recordingImpl(this);
    }

    public void toggleRecording() {
        Object instance = this;
        boolean flag = ((BrewAimRecorder)instance).enabled402;
        boolean flag2 = !flag;
        setRecordingImpl(instance, flag2);
        }

    public String networkState() {
        return (String)networkStateImpl(this);
    }

    public void trainNetwork() {
        trainNetworkImpl(this);
    }

    public boolean hasClicks() {
        return hasClicksImpl(this);
    }

    public boolean trained() {
        return trainedImpl(this);
    }

    public int approaches() {
        Object instance = this;
        execStep292(instance);
        return ((BrewAimRecorder)instance).entries105.size() / 2 / 40;
        }

    public void setRecording(boolean flag) {
        setRecordingImpl(this, flag);
    }

    public void recordTick(Minecraft mc, LocalPlayer player) {
        recordTickImpl(this, mc, player);
    }

    public void onClick() {
        onClickImpl(this);
    }

    public void resetAim() {
        resetAimImpl(this);
    }

    public float[] turn(float f, float f2) {
        return (float[])turnImpl(this, f, f2);
    }

    public int firstClickDelay() {
        return firstClickDelayImpl(this);
    }

    public int clickDelay() {
        return clickDelayImpl(this);
    }

    public void save() {
        saveImpl(this);
    }

    public void clear() {
        clearImpl(this);
    }

    private void lmb_trainNetwork_0(List var1_arg, List var2_arg, int i) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        int i2 = i;

        label35: {
            try {
                try {
                    long obj7 = System.nanoTime();
                    BrewAimNetwork.Progress progress = resolveProgress((BrewAimRecorder)obj4);
                    BrewAimNetwork brewAimNetwork = BrewAimNetwork.train((List)obj5, (List)obj6, i2, obj7, progress);
                    Object obj8 = resolveObject603();
                    BrewAimNetwork.execStep625(brewAimNetwork, obj8);
                    ((BrewAimRecorder)obj4).state506 = brewAimNetwork;
                    ((BrewAimRecorder)obj4).label390 = "";
                    Locale locale = Locale.ROOT;
                    Object[] args = new Object[1];
                    Float f = BrewAimNetwork.lossValueImpl(brewAimNetwork);
                    args[0] = f;
                    String str = String.format(locale, "ошибка %.2f", args);
                    NotificationsHudWidget.icon("AutoBrew", "Нейросеть обучена", str, -9508952, "macro");
                    break label35;
                } catch (Throwable $recoveredCaught8534) {
                    if (!($recoveredCaught8534 instanceof Exception ex)) {
                        throw Exceptions.rethrow($recoveredCaught8534);
                    }

                    ((BrewAimRecorder)obj4).label390 = "ошибка обучения";
                    String str2 = String.valueOf(ex.getMessage());
                    NotificationsHudWidget.icon("AutoBrew", "Не удалось обучить нейросеть", str2, -39296, "macro");
                }
            } catch (Throwable err) {
                float obj11 = -1.0F;
                ((BrewAimRecorder)obj).ratio1320 = obj11;
                throw Exceptions.rethrow(err);
            }

            float obj10 = -1.0F;
            ((BrewAimRecorder)obj).ratio1320 = obj10;
            return;
        }

        float obj9 = -1.0F;
        ((BrewAimRecorder)obj).ratio1320 = obj9;


        }

    private void lmb_trainNetwork_1(float f) {
        Object obj = this;
        ((BrewAimRecorder)obj).ratio1320 = f;
        }

    private static Runnable resolveRunnable113(BrewAimRecorder brewAimRecorder, List list, List list2, int i) {
        return makeReturn572(brewAimRecorder, list, list2, i);
    }

    private static BrewAimNetwork.Progress resolveProgress(BrewAimRecorder brewAimRecorder) {
        return makeReturn573(brewAimRecorder);
    }

    public static void clearImpl(Object instance) {
        execStep292(instance);
        ((BrewAimRecorder)instance).entries105.clear();
        ((BrewAimRecorder)instance).entries106.clear();
        ((BrewAimRecorder)instance).entries107.clear();
        ((BrewAimRecorder)instance).entries108.clear();
        ((BrewAimRecorder)instance).entries109.clear();
        ((BrewAimRecorder)instance).state506 = null;
        ((BrewAimRecorder)instance).label390 = "";

        try {
            Files.deleteIfExists((Path)resolveObject603());
        } catch (Throwable $recoveredCaught6751) {
            if (!($recoveredCaught6751 instanceof Exception ex)) {
                throw Exceptions.rethrow($recoveredCaught6751);
            }
        }

        ((BrewAimRecorder)instance).enabled403 = true;
        saveImpl(instance);
        NotificationsHudWidget.icon("AutoBrew", "Запись и нейросеть сброшены", "", -9586689, "macro");

    }

    public static int clickDelayImpl(Object instance) {
        execStep292(instance);
        return calcNum91(((BrewAimRecorder)instance).entries109, 2);
    }

    public static int firstClickDelayImpl(Object instance) {
        execStep292(instance);
        return calcNum91(((BrewAimRecorder)instance).entries108, 2);
    }

    public static boolean hasClicksImpl(Object instance) {
        execStep292(instance);
        boolean flag = ((BrewAimRecorder)instance).entries109.isEmpty();
        return !flag;
    }

    public static Object networkStateImpl(Object instance) {
        float obj = ((BrewAimRecorder)instance).ratio1320;
        int i = obj != 0.0F ? (!Float.isNaN(obj) && !Float.isNaN(0.0F) ? Float.compare(obj, 0.0F) : -1) : 0;
        if (i >= 0) {
            int obj2 = Math.round(((BrewAimRecorder)instance).ratio1320 * 100.0F);
            return ("обучается " + obj2 + "%");
        }

        execStep292(instance);
        Object obj3 = ((BrewAimRecorder)instance).state506;
        if (obj3 != null) {
            int obj4 = BrewAimNetwork.samplesImpl(obj3);
            return ("готова (" + obj4 + ")");
        }

        boolean obj5 = ((BrewAimRecorder)instance).label390.isEmpty();
        String str;
        if (obj5) {
            str = "не обучена";
        } else {
            str = ((BrewAimRecorder)instance).label390;
        }

        return str;
    }

    public static void onClickImpl(Object instance) {
        if (((BrewAimRecorder)instance).enabled402 && Long.compare(((BrewAimRecorder)instance).stamp354, 0L) >= 0) {
            if (Long.compare(((BrewAimRecorder)instance).stamp355, 0L) < 0) {
                long obj = ((BrewAimRecorder)instance).stamp353;
                long l = ((BrewAimRecorder)instance).stamp354;
                if (Long.compare(obj - l, 60L) <= 0) {
                    List obj2 = ((BrewAimRecorder)instance).entries108;
                    long l2 = ((BrewAimRecorder)instance).stamp353;
                    long l3 = ((BrewAimRecorder)instance).stamp354;
                    Integer i = (int)(l2 - l3);
                    obj2.add(i);
                }
            } else {
                long obj3 = ((BrewAimRecorder)instance).stamp353;
                long l4 = ((BrewAimRecorder)instance).stamp355;
                if (Long.compare(obj3 - l4, 40L) <= 0) {
                    List obj4 = ((BrewAimRecorder)instance).entries109;
                    long l5 = ((BrewAimRecorder)instance).stamp353;
                    long l6 = ((BrewAimRecorder)instance).stamp355;
                    Integer i2 = (int)(l5 - l6);
                    obj4.add(i2);
                }
            }

            long obj5 = ((BrewAimRecorder)instance).stamp353;
            ((BrewAimRecorder)instance).stamp355 = obj5;
            int i3 = ((BrewAimRecorder)instance).count1015 + 1;
            ((BrewAimRecorder)instance).count1015 = i3;
            ((BrewAimRecorder)instance).enabled403 = true;
        }
    }

    public static void recordTickImpl(Object instance, Object obj, Object obj2) {
        Object obj3 = instance;
        long l = ((BrewAimRecorder)instance).stamp353 + 1L;
        ((BrewAimRecorder)instance).stamp353 = l;
        ArrayDeque arrayDeque = ((BrewAimRecorder)instance).arrayDeque12;
        float f = ((LocalPlayer)obj2).getYRot();
        float f2 = ((LocalPlayer)obj2).getXRot();
        Vec3 vec = ((LocalPlayer)obj2).getEyePosition();
        BrewAimRecorder.Tick tick = new BrewAimRecorder.Tick(f, f2, vec);
        arrayDeque.addLast(tick);

        while (((BrewAimRecorder)obj3).arrayDeque12.size() > 42) {
            ((BrewAimRecorder)obj3).arrayDeque12.removeFirst();
        }

        HitResult obj4 = ((Minecraft)obj).hitResult;
        boolean flag = obj4 instanceof BlockHitResult;
        if (flag) {
            BlockHitResult obj5 = (BlockHitResult)obj4;
            Type type = obj4.getType();
            Type type2 = Type.BLOCK;
            if (type == type2) {
                ((BrewAimRecorder)obj3).state504 = obj5;
            }
        }

        AbstractContainerMenu obj6;
        boolean flag3;
        label40: {
            obj6 = ((LocalPlayer)obj2).containerMenu;
            boolean flag2 = obj6 instanceof BrewingStandMenu;
            if (!flag2) {
                boolean obj7 = obj6 instanceof ChestMenu;
                if (!obj7) {
                    boolean obj8 = obj6 instanceof HopperMenu;
                    if (!obj8) {
                        flag3 = false;
                        break label40;
                    }
                }
            }

            flag3 = true;
        }

        if (flag3) {
            Object obj9 = ((BrewAimRecorder)obj3).state505;
            if (obj6 != obj9) {
                if (((BrewAimRecorder)obj3).state504 != null) {
                    Vec3 obj10 = ((BlockHitResult)((BrewAimRecorder)obj3).state504).getLocation();
                    BrewAimRecorder.Tick.execStep892(obj3, obj10);
                }

                long obj11 = ((BrewAimRecorder)obj3).stamp353;
                ((BrewAimRecorder)obj3).stamp354 = obj11;
                ((BrewAimRecorder)obj3).stamp355 = -1L;
            }
        }

        if (!flag3) {
            ((BrewAimRecorder)obj3).stamp354 = -1L;
        }

        if (!flag3) {
            obj6 = null;
        }

        ((BrewAimRecorder)obj3).state505 = obj6;
    }

    public static boolean recordingImpl(Object instance) {
        return ((BrewAimRecorder)instance).enabled402;
    }

    public static void resetAimImpl(Object instance) {
        ((BrewAimRecorder)instance).count1016 = -1;
        ((BrewAimRecorder)instance).ratio1324 = 0.0F;
        ((BrewAimRecorder)instance).ratio1323 = 0.0F;
        ((BrewAimRecorder)instance).ratio1322 = 0.0F;
        ((BrewAimRecorder)instance).ratio1321 = 0.0F;
        float[] floats = ((BrewAimRecorder)instance).ratioArray93;
        float[] floats2 = ((BrewAimRecorder)instance).ratioArray93;
        floats2[1] = 0.0F;
        floats[0] = 0.0F;
    }

    public static void saveImpl(Object instance) {
        Object obj = instance;
        if (((BrewAimRecorder)instance).enabled403) {
            ((BrewAimRecorder)instance).enabled403 = false;

            try {
                Path obj2 = ((Path)resolveObject578()).getParent();
                FileAttribute[] fileAttributeArr = new FileAttribute[0];
                Files.createDirectories(obj2, fileAttributeArr);
                Object obj3 = resolveObject578();
                OpenOption[] openOptionArr = new OpenOption[0];
                OutputStream outputStream = Files.newOutputStream((Path)obj3, openOptionArr);
                BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(outputStream);

                try (DataOutputStream dataOutputStream = new DataOutputStream(bufferedOutputStream)) {
                    dataOutputStream.writeInt(1314406961);
                    int i = ((BrewAimRecorder)obj).entries105.size();
                    dataOutputStream.writeInt(i);
                    int i2 = 0;

                    while (true) {
                        int obj4 = ((BrewAimRecorder)obj).entries105.size();
                        if (i2 >= obj4) {
                            int obj10 = ((BrewAimRecorder)obj).entries108.size();
                            dataOutputStream.writeInt(obj10);

                            for (Object obj11 : ((BrewAimRecorder)obj).entries108) {
                                int obj12 = (Integer)obj11;
                                dataOutputStream.writeInt(obj12);
                            }

                            int obj13 = ((BrewAimRecorder)obj).entries109.size();
                            dataOutputStream.writeInt(obj13);

                            for (Object obj14 : ((BrewAimRecorder)obj).entries109) {
                                int obj15 = (Integer)obj14;
                                dataOutputStream.writeInt(obj15);
                            }

                            return;
                        }

                        Object obj5 = ((BrewAimRecorder)obj).entries105.get(i2);
                        float[] floats = (float[])obj5;
                        int i3 = Array.getLength(floats);

                        for (int i4 = 0; i4 < i3; i4++) {
                            float obj6 = floats[i4];
                            dataOutputStream.writeFloat(obj6);
                        }

                        Object obj7 = ((BrewAimRecorder)obj).entries106.get(i2);
                        float f = ((float[])obj7)[0];
                        dataOutputStream.writeFloat(f);
                        Object obj8 = ((BrewAimRecorder)obj).entries106.get(i2);
                        float f2 = ((float[])obj8)[1];
                        dataOutputStream.writeFloat(f2);
                        Object obj9 = ((BrewAimRecorder)obj).entries107.get(i2);
                        int i5 = (Integer)obj9;
                        dataOutputStream.writeInt(i5);
                        i2++;
                    }
                }
            } catch (Throwable $recoveredCaught18327) {
                if (!($recoveredCaught18327 instanceof Exception fileAttributeArr)) {
                    throw Exceptions.rethrow($recoveredCaught18327);
                }
            }
        }

    }

    public static void setRecordingImpl(Object instance, boolean flag) {
        boolean obj = flag;
        execStep292(instance);
        if (((BrewAimRecorder)instance).enabled402 != obj) {
            ((BrewAimRecorder)instance).enabled402 = flag;
            ((BrewAimRecorder)instance).arrayDeque12.clear();
            ((BrewAimRecorder)instance).state505 = null;
            if (obj) {
                ((BrewAimRecorder)instance).count1015 = 0;
                ((BrewAimRecorder)instance).count1014 = 0;
                NotificationsHudWidget.icon("AutoBrew", "Запись: варите вручную", "", -9586689, "macro");
            } else {
                saveImpl(instance);
                int i = ((BrewAimRecorder)instance).count1014;
                int i2 = ((BrewAimRecorder)instance).count1015;
                String str = ("Записано: " + i + " наведений, " + i2 + " кликов");
                NotificationsHudWidget.icon("AutoBrew", str, "", -9586689, "macro");
                if (((BrewAimRecorder)instance).count1014 > 0) {
                    trainNetworkImpl(instance);
                }
            }
        }
    }

    public static void trainNetworkImpl(Object instance) {
        Object obj = instance;
        execStep292(instance);
        float f = ((BrewAimRecorder)instance).ratio1320;
        int i = f != 0.0F ? (!Float.isNaN(f) && !Float.isNaN(0.0F) ? Float.compare(f, 0.0F) : -1) : 0;
        if (i < 0) {
            ArrayList obj2 = new ArrayList();
            ArrayList list = new ArrayList();
            int i2 = 0;

            while (true) {
                int obj3 = ((BrewAimRecorder)obj).entries105.size();
                if (i2 >= obj3) {
                    if (obj2.size() < 200) {
                        int obj13 = obj2.size();
                        String str = ("мало данных " + obj13 + "/200");
                        ((BrewAimRecorder)obj).label390 = str;
                        int i9 = obj2.size();
                        String str2 = ("Мало данных для нейросети: " + i9 + "/200");
                        NotificationsHudWidget.icon("AutoBrew", str2, "запиши ещё", -11413, "macro");
                        return;
                    }

                    int obj14 = obj2.size();
                    int i10 = 400000 / obj14;
                    int i11 = Math.min(80, i10);
                    int i12 = Math.max(25, i11);
                    ((BrewAimRecorder)obj).ratio1320 = 0.0F;
                    int i13 = obj2.size();
                    String str3 = ("Обучаю нейросеть на " + i13 + " примерах");
                    NotificationsHudWidget.icon("AutoBrew", str3, "", -9586689, "macro");
                    Runnable task = resolveRunnable113((BrewAimRecorder)obj, obj2, list, i12);
                    Thread thread = new Thread(task, "veylance-autobrew-train");
                    thread.setDaemon(true);
                    thread.setPriority(1);
                    thread.start();
                    return;
                }

                Object obj4 = ((BrewAimRecorder)obj).entries105.get(i2);
                float[] floats = (float[])obj4;
                Object obj5 = ((BrewAimRecorder)obj).entries106.get(i2);
                float[] floats2 = (float[])obj5;
                float[] floats3 = new float[6];

                for (int i3 = 0; i3 < 6; i3++) {
                    float obj6 = floats[i3];
                    float f2 = ratioArray92[i3];
                    float f3 = obj6 / f2;
                    floats3[i3] = f3;
                }

                boolean obj10;
                label109: {
                    double obj7 = floats3[0];
                    double d = floats3[1];
                    double d2 = Math.hypot(obj7, d);
                    int i4 = d2 != 3.0 ? (!Double.isNaN(d2) && !Double.isNaN(3.0) ? Double.compare(d2, 3.0) : -1) : 0;
                    if (i4 > 0) {
                        float obj8 = Math.abs(floats2[0]);
                        int i5 = obj8 != 0.05F ? (!Float.isNaN(obj8) && !Float.isNaN(0.05F) ? Float.compare(obj8, 0.05F) : 1) : 0;
                        if (i5 < 0) {
                            float obj9 = Math.abs(floats2[1]);
                            int i6 = obj9 != 0.05F ? (!Float.isNaN(obj9) && !Float.isNaN(0.05F) ? Float.compare(obj9, 0.05F) : 1) : 0;
                            if (i6 < 0) {
                                obj10 = true;
                                break label109;
                            }
                        }
                    }

                    obj10 = false;
                }

                if (!obj10) {
                    float obj11 = Math.abs(floats2[0]);
                    int i7 = obj11 != 60.0F ? (!Float.isNaN(obj11) && !Float.isNaN(60.0F) ? Float.compare(obj11, 60.0F) : -1) : 0;
                    if (i7 <= 0) {
                        float obj12 = Math.abs(floats2[1]);
                        int i8 = obj12 != 60.0F ? (!Float.isNaN(obj12) && !Float.isNaN(60.0F) ? Float.compare(obj12, 60.0F) : -1) : 0;
                        if (i8 <= 0) {
                            obj2.add(floats3);
                            float[] floats4 = new float[2];
                            float f4 = floats2[0];
                            floats4[0] = f4;
                            float f5 = floats2[1];
                            floats4[1] = f5;
                            list.add(floats4);
                        }
                    }
                }

                i2++;
            }
        }
    }

    public static boolean trainedImpl(Object instance) {
        execStep292(instance);
        return ((BrewAimRecorder)instance).state506 != null || !((BrewAimRecorder)instance).entries105.isEmpty();
    }

    public static Object turnImpl(Object instance, float f, float f2) {
        float obj10;
        float f19;
        label200: {
            execStep292(instance);
            Object obj = ((BrewAimRecorder)instance).state506;
            label174:
            if (obj != null) {
                float obj2 = Math.abs(f);
                int i = obj2 != 0.3F ? (!Float.isNaN(obj2) && !Float.isNaN(0.3F) ? Float.compare(obj2, 0.3F) : -1) : 0;
                if (i < 0) {
                    float obj3 = Math.abs(f2);
                    int i2 = obj3 != 0.3F ? (!Float.isNaN(obj3) && !Float.isNaN(0.3F) ? Float.compare(obj3, 0.3F) : -1) : 0;
                    if (i2 < 0) {
                        break label174;
                    }
                }

                Object obj5;
                label202: {
                    float[] obj4 = new float[6];
                    float f3 = -90.0F;
                    float f4 = Mth.clamp(f, f3, 90.0F);
                    obj4[0] = f4;
                    obj4[1] = f2;
                    float f5 = ((BrewAimRecorder)instance).ratio1321;
                    obj4[2] = f5;
                    float f6 = ((BrewAimRecorder)instance).ratio1322;
                    obj4[3] = f6;
                    float f7 = ((BrewAimRecorder)instance).ratio1323;
                    obj4[4] = f7;
                    float f8 = ((BrewAimRecorder)instance).ratio1324;
                    obj4[5] = f8;
                    obj5 = BrewAimNetwork.predictImpl(obj, obj4, 0.7F);
                    double d = f;
                    double d2 = f2;
                    float f9 = (float)Math.hypot(d, d2);
                    double d3 = ((float[])obj5)[0];
                    double d4 = ((float[])obj5)[1];
                    float f10 = (float)Math.hypot(d3, d4);
                    float f11 = ((float[])obj5)[0] * f;
                    float f12 = ((float[])obj5)[1] * f2;
                    float f13 = f11 + f12;
                    int i3 = f13 != 0.0F ? (!Float.isNaN(f13) && !Float.isNaN(0.0F) ? Float.compare(f13, 0.0F) : -1) : 0;
                    boolean flag = i3 > 0;
                    int i4 = f9 != 3.0F ? (!Float.isNaN(f9) && !Float.isNaN(3.0F) ? Float.compare(f9, 3.0F) : -1) : 0;
                    if (i4 > 0) {
                        int obj6 = f10 != 0.15F ? (!Float.isNaN(f10) && !Float.isNaN(0.15F) ? Float.compare(f10, 0.15F) : 1) : 0;
                        if (obj6 < 0 || !flag) {
                            float[] obj7 = ((BrewAimRecorder)instance).ratioArray93;
                            obj5 = MouseRotationQuantizer.compute187(0.0F, 0.0F, f, f2, obj7, 45.0F);
                            break label202;
                        }
                    }

                    float obj8 = f9 * 1.25F + 0.5F;
                    int i5 = f10 != obj8 ? (!Float.isNaN(f10) && !Float.isNaN(obj8) ? Float.compare(f10, obj8) : -1) : 0;
                    if (i5 > 0) {
                        float obj9 = ((float[])obj5)[0];
                        float f14 = obj8 / f10;
                        float f15 = obj9 * f14;
                        ((float[])obj5)[0] = f15;
                        float f16 = ((float[])obj5)[1];
                        float f17 = obj8 / f10;
                        float f18 = f16 * f17;
                        ((float[])obj5)[1] = f18;
                    }
                }

                obj10 = ((float[])obj5)[0];
                f19 = ((float[])obj5)[1];
                float f20 = Math.abs(f);
                int i6 = f20 != 1.5F ? (!Float.isNaN(f20) && !Float.isNaN(1.5F) ? Float.compare(f20, 1.5F) : 1) : 0;
                if (i6 < 0) {
                    float obj11 = Math.abs(f2);
                    int i7 = obj11 != 1.5F ? (!Float.isNaN(obj11) && !Float.isNaN(1.5F) ? Float.compare(obj11, 1.5F) : 1) : 0;
                    if (i7 < 0) {
                        obj10 = f;
                        f19 = f2;
                    }
                }
                break label200;
            }

            if (((BrewAimRecorder)instance).entries105.isEmpty()) {
                float obj12 = Math.abs(f);
                float f21 = Math.abs(f2);
                float f22 = Math.max(obj12, f21);
                float f23 = Math.max(1.0E-4F, f22);
                float f24 = 45.0F / f23;
                float f25 = Math.min(1.0F, f24);
                obj10 = f * f25;
                f19 = f2 * f25;
            } else {
                float[] obj13 = new float[6];
                float f26 = -90.0F;
                float f27 = Mth.clamp(f, f26, 90.0F);
                obj13[0] = f27;
                obj13[1] = f2;
                float f28 = ((BrewAimRecorder)instance).ratio1321;
                obj13[2] = f28;
                float f29 = ((BrewAimRecorder)instance).ratio1322;
                obj13[3] = f29;
                float f30 = ((BrewAimRecorder)instance).ratio1323;
                obj13[4] = f30;
                float f31 = ((BrewAimRecorder)instance).ratio1324;
                obj13[5] = f31;

                for (int i8 = 0; i8 < 6; i8++) {
                    float obj14 = obj13[i8];
                    float f32 = ratioArray92[i8];
                    float f33 = obj14 * f32;
                    obj13[i8] = f33;
                }

                int obj15 = calcNum25(instance, obj13, f);
                ((BrewAimRecorder)instance).count1016 = obj15;
                Object obj16 = ((BrewAimRecorder)instance).entries106.get(obj15);
                obj10 = ((float[])obj16)[0];
                Object obj17 = ((BrewAimRecorder)instance).entries106.get(obj15);
                f19 = ((float[])obj17)[1];
                float f34 = Math.abs(f);
                int i9 = f34 != 1.5F ? (!Float.isNaN(f34) && !Float.isNaN(1.5F) ? Float.compare(f34, 1.5F) : 1) : 0;
                if (i9 < 0) {
                    float obj18 = Math.abs(f2);
                    int i10 = obj18 != 1.5F ? (!Float.isNaN(obj18) && !Float.isNaN(1.5F) ? Float.compare(obj18, 1.5F) : 1) : 0;
                    if (i10 < 0) {
                        obj10 = f;
                        f19 = f2;
                    }
                }
            }
        }

        float obj19 = ((BrewAimRecorder)instance).ratio1321;
        ((BrewAimRecorder)instance).ratio1323 = obj19;
        float f35 = ((BrewAimRecorder)instance).ratio1322;
        ((BrewAimRecorder)instance).ratio1324 = f35;
        ((BrewAimRecorder)instance).ratio1321 = obj10;
        ((BrewAimRecorder)instance).ratio1322 = f19;
        return new float[]{obj10, f19};
    }

    public static int calcNum25(Object obj, Object obj2, float f) {
        Object obj3 = obj;
        Object obj4 = obj2;
        float f2 = f;
        int i = ((BrewAimRecorder)obj).entries105.size();
        int i2 = Math.min(8, i);
        int[] ints = new int[i2];
        float[] floats = new float[i2];
        float f3 = Float.MAX_VALUE;
        Arrays.fill(floats, f3);

        for (int i3 = 0; i3 < i; i3++) {
            Object obj5 = ((BrewAimRecorder)obj3).entries105.get(i3);
            float[] floats2 = (float[])obj5;
            float f4 = 0.0F;

            for (int i4 = 0; i4 < 6; i4++) {
                int obj6 = i2 - 1;
                float f5 = floats[obj6];
                int i5 = f4 != f5 ? (!Float.isNaN(f4) && !Float.isNaN(f5) ? Float.compare(f4, f5) : 1) : 0;
                if (i5 >= 0) {
                    break;
                }

                float obj7 = floats2[i4];
                float f6 = ((float[])obj4)[i4];
                float f7 = obj7 - f6;
                float f8 = f7 * f7;
                f4 += f8;
            }

            int obj8 = i2 - 1;
            float f9 = floats[obj8];
            int i6 = f4 != f9 ? (!Float.isNaN(f4) && !Float.isNaN(f9) ? Float.compare(f4, f9) : -1) : 0;
            if (i6 < 0) {
                int obj9;
                for (obj9 = i2 - 1; obj9 > 0; obj9--) {
                    int obj10 = obj9 - 1;
                    float f10 = floats[obj10];
                    int i7 = f10 != f4 ? (!Float.isNaN(f10) && !Float.isNaN(f4) ? Float.compare(f10, f4) : -1) : 0;
                    if (i7 <= 0) {
                        break;
                    }

                    int obj11 = obj9 - 1;
                    float f11 = floats[obj11];
                    floats[obj9] = f11;
                    int i8 = obj9 - 1;
                    int i9 = ints[i8];
                    ints[obj9] = i9;
                }

                floats[obj9] = f4;
                ints[obj9] = i3;
            }
        }

        int obj14;
        if (((BrewAimRecorder)obj3).count1016 >= 0 && ((BrewAimRecorder)obj3).count1016 < i) {
            List obj12 = ((BrewAimRecorder)obj3).entries107;
            int i10 = ((BrewAimRecorder)obj3).count1016;
            Object obj13 = obj12.get(i10);
            obj14 = (Integer)obj13;
        } else {
            obj14 = -1;
        }

        if (obj14 >= 0) {
            Object obj15 = ((BrewAimRecorder)obj3).entries105.get(obj14);
            float[] floats3 = (float[])obj15;
            float f12 = 0.0F;

            for (int i11 = 0; i11 < 6; i11++) {
                float obj16 = floats3[i11];
                float f13 = ((float[])obj4)[i11];
                float f14 = obj16 - f13;
                float f15 = f14 * f14;
                f12 += f15;
            }

            int obj17 = i2 - 1;
            float f16 = floats[obj17];
            int i12 = f12 != f16 ? (!Float.isNaN(f12) && !Float.isNaN(f16) ? Float.compare(f12, f16) : 1) : 0;
            if (i12 <= 0) {
                return obj14;
            }
        }

        float obj18 = Math.abs(f);
        int i13 = obj18 != 20.0F ? (!Float.isNaN(obj18) && !Float.isNaN(20.0F) ? Float.compare(obj18, 20.0F) : -1) : 0;
        boolean flag = i13 > 0;
        double d = 0.0;
        double[] doubles = new double[i2];

        for (int i14 = 0; i14 < i2; i14++) {
            List obj19 = ((BrewAimRecorder)obj3).entries106;
            int i15 = ints[i14];
            Object obj20 = obj19.get(i15);
            float f17 = ((float[])obj20)[0];
            float f18 = Math.signum(f2);
            float f19 = f17 * f18;
            int i16 = f19 != 0.0F ? (!Float.isNaN(f19) && !Float.isNaN(0.0F) ? Float.compare(f19, 0.0F) : -1) : 0;
            boolean flag2 = i16 > 0;
            double d2;
            if (flag && !flag2) {
                d2 = 0.0;
            } else {
                double obj21 = floats[i14] + 0.001;
                d2 = 1.0 / obj21;
            }

            doubles[i14] = d2;
            double d3 = doubles[i14];
            d += d3;
        }

        int obj22 = d != 0.0 ? (!Double.isNaN(d) && !Double.isNaN(0.0) ? Double.compare(d, 0.0) : 1) : 0;
        if (obj22 <= 0) {
            return ints[0];
        }

        double obj23 = ThreadLocalRandom.current().nextDouble() * d;

        for (int i17 = 0; i17 < i2; i17++) {
            double obj24 = doubles[i17];
            double d4 = obj23 - obj24;
            obj23 = d4;
            int i18 = d4 != 0.0 ? (!Double.isNaN(d4) && !Double.isNaN(0.0) ? Double.compare(d4, 0.0) : 1) : 0;
            if (i18 <= 0) {
                return ints[i17];
            }
        }

        int obj25 = i2 - 1;
        return ints[obj25];
    }

    public static void execStep292(Object obj) {
        Object obj2 = obj;
        if (!((BrewAimRecorder)obj).enabled404) {
            ((BrewAimRecorder)obj).enabled404 = true;
            BrewAimNetwork brewAimNetwork = BrewAimNetwork.load((Path)resolveObject603());
            ((BrewAimRecorder)obj).state506 = brewAimNetwork;
            Object obj3 = resolveObject578();
            LinkOption[] linkOptionArr = new LinkOption[0];
            if (Files.isRegularFile((Path)obj3, linkOptionArr)) {
                try {
                    label108: {
                        Object obj4 = resolveObject578();
                        OpenOption[] openOptionArr = new OpenOption[0];
                        InputStream inputStream = Files.newInputStream((Path)obj4, openOptionArr);
                        BufferedInputStream bufferedInputStream = new BufferedInputStream(inputStream);

                        try (DataInputStream dataInputStream = new DataInputStream(bufferedInputStream)) {
                            if (dataInputStream.readInt() == 1314406961) {
                                int obj5 = dataInputStream.readInt();

                                for (int i = 0; i < obj5; i++) {
                                    float[] obj6 = new float[6];

                                    for (int i2 = 0; i2 < 6; i2++) {
                                        float obj7 = dataInputStream.readFloat();
                                        obj6[i2] = obj7;
                                    }

                                    ((BrewAimRecorder)obj2).entries105.add(obj6);
                                    List list = ((BrewAimRecorder)obj2).entries106;
                                    float[] floats = new float[2];
                                    float f = dataInputStream.readFloat();
                                    floats[0] = f;
                                    float f2 = dataInputStream.readFloat();
                                    floats[1] = f2;
                                    list.add(floats);
                                    List list2 = ((BrewAimRecorder)obj2).entries107;
                                    Integer i3 = dataInputStream.readInt();
                                    list2.add(i3);
                                }

                                int obj8 = dataInputStream.readInt();

                                for (int i4 = 0; i4 < obj8; i4++) {
                                    List obj9 = ((BrewAimRecorder)obj2).entries108;
                                    Integer i5 = dataInputStream.readInt();
                                    obj9.add(i5);
                                }

                                int obj10 = dataInputStream.readInt();

                                for (int i6 = 0; i6 < obj10; i6++) {
                                    List obj11 = ((BrewAimRecorder)obj2).entries109;
                                    Integer i7 = dataInputStream.readInt();
                                    obj11.add(i7);
                                }
                                break label108;
                            }
                        }

                        return;
                    }
                } catch (Throwable $recoveredCaught47605) {
                    if (!($recoveredCaught47605 instanceof Exception ex)) {
                        throw Exceptions.rethrow($recoveredCaught47605);
                    }

                    ((BrewAimRecorder)obj2).entries105.clear();
                    ((BrewAimRecorder)obj2).entries106.clear();
                    ((BrewAimRecorder)obj2).entries107.clear();
                    ((BrewAimRecorder)obj2).entries108.clear();
                    ((BrewAimRecorder)obj2).entries109.clear();
                }
            }
        }


    }

    public static int calcNum91(Object obj, int i) {
        if (((List)obj).isEmpty()) {
            return i;
        }

        ThreadLocalRandom obj2 = ThreadLocalRandom.current();
        int i2 = ((List)obj).size();
        int i3 = obj2.nextInt(i2);
        Object obj3 = ((List)obj).get(i3);
        int i4 = (Integer)obj3;
        return Math.max(1, i4);
    }

    public static Object resolveObject578() {
        String[] obj = new String[0];
        return ClientPaths.resolvePath("veylance/autobrew-style.bin", obj);
    }

    public static Object resolveObject603() {
        String[] obj = new String[0];
        return ClientPaths.resolvePath("veylance/autobrew-net.bin", obj);
    }

    public static ArrayDeque readValue254(BrewAimRecorder brewAimRecorder) {
        return brewAimRecorder.arrayDeque12;
    }

    public static List readValue262(BrewAimRecorder brewAimRecorder) {
        return brewAimRecorder.entries105;
    }

    public static float[] readValue271() {
        return ratioArray92;
    }

    public static List readValue273(BrewAimRecorder brewAimRecorder) {
        return brewAimRecorder.entries106;
    }

    public static List readValue278(BrewAimRecorder brewAimRecorder) {
        return brewAimRecorder.entries107;
    }

    public static int readValue284(BrewAimRecorder brewAimRecorder) {
        return brewAimRecorder.count1014;
    }

    public static void writeValue202(BrewAimRecorder brewAimRecorder, int i) {
        brewAimRecorder.count1014 = i;
    }

    public static void writeValue203(BrewAimRecorder brewAimRecorder, boolean flag) {
        brewAimRecorder.enabled403 = flag;
    }

    public static void execStep259(Object obj) {
        Object obj2 = obj;
        int i = 0;

        while (true) {
            int obj3 = ((BrewAimRecorder)obj2).entries107.size();
            if (i >= obj3) {
                return;
            }

            Object obj4 = ((BrewAimRecorder)obj2).entries107.get(i);
            int i2 = (Integer)obj4;
            List list = ((BrewAimRecorder)obj2).entries107;
            int i3;
            if (i2 <= 0) {
                i3 = -1;
            } else {
                i3 = i2 - 1;
            }

            Integer obj5 = i3;
            list.set(i, obj5);
            i++;
        }
    }

    public static Runnable makeReturn572(BrewAimRecorder brewAimRecorder, List list, List list2, int i) {
        return () -> { BrewAimRecorder.writeValue11(brewAimRecorder, list, list2, i); };
    }

    public static BrewAimNetwork.Progress makeReturn573(BrewAimRecorder brewAimRecorder) {
        return (_p0) -> { BrewAimRecorder.writeValue12(brewAimRecorder, _p0); };
    }

    public static void writeValue11(BrewAimRecorder brewAimRecorder, List list, List list2, int i) {
        brewAimRecorder.lmb_trainNetwork_0(list, list2, i);
    }

    public static void writeValue12(BrewAimRecorder brewAimRecorder, float f) {
        brewAimRecorder.lmb_trainNetwork_1(f);
    }

    static {
        BrewAimRecorder obj = new BrewAimRecorder();
        INSTANCE = obj;
        float[] floats = new float[]{0.33333334F, 0.6666667F, 0.25F, 0.5F, 0.16666667F, 0.33333334F};
        ratioArray92 = floats;
    }

    public record Tick(float yaw, float pitch, Vec3 eye) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText76((BrewAimRecorder.Tick)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum212((BrewAimRecorder.Tick)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public float yaw() {
            return yawImpl(this);
        }

        public float pitch() {
            return pitchImpl(this);
        }

        public Vec3 eye() {
            Object instance = this;
            return (Vec3)(((BrewAimRecorder.Tick)instance).eye);
                }

        private static String buildText76(BrewAimRecorder.Tick tick) {
            return RecordSupport.toString(tick, BrewAimRecorder.Tick.class, "yaw;pitch;eye", "1:yaw\n1:pitch\n1:eye");
        }

        private static int calcNum212(BrewAimRecorder.Tick tick) {
            return RecordSupport.hashCode(tick, BrewAimRecorder.Tick.class, "yaw;pitch;eye", "1:yaw\n1:pitch\n1:eye");
        }

        private static boolean evalCheck525(BrewAimRecorder.Tick tick, Object obj) {
            return RecordSupport.equals(tick, obj, BrewAimRecorder.Tick.class, "yaw;pitch;eye", "1:yaw\n1:pitch\n1:eye");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck525((BrewAimRecorder.Tick)instance, obj);
        }

        public static float pitchImpl(Object instance) {
            return ((BrewAimRecorder.Tick)instance).pitch;
        }

        public static float yawImpl(Object instance) {
            return ((BrewAimRecorder.Tick)instance).yaw;
        }

        public static void execStep892(Object obj, Object obj2) {
            Object obj3 = obj;
            Object obj4 = obj2;
            ArrayDeque arrayDeque = BrewAimRecorder.readValue254((BrewAimRecorder)obj);
            ArrayList list = new ArrayList(arrayDeque);
            if (list.size() >= 4) {
                for (int i = 1; i >= -1; i -= 2) {
                    int obj5 = BrewAimRecorder.readValue262((BrewAimRecorder)obj3).size();
                    int i2 = 0;
                    int i3 = 2;

                    while (true) {
                        int obj6 = list.size() - 1;
                        if (i3 >= obj6) {
                            for (int i8 = 0; i8 < i2; i8++) {
                                List obj13 = BrewAimRecorder.readValue278((BrewAimRecorder)obj3);
                                int i9 = i8 + 1;
                                int i10;
                                if (i9 < i2) {
                                    i10 = obj5 + i8 + 1;
                                } else {
                                    i10 = -1;
                                }

                                Integer obj14 = i10;
                                obj13.add(obj14);
                            }
                            break;
                        }

                        Object obj7 = list.get(i3);
                        BrewAimRecorder.Tick tick = (BrewAimRecorder.Tick)obj7;
                        int i4 = i3 - 1;
                        Object obj8 = list.get(i4);
                        BrewAimRecorder.Tick tick2 = (BrewAimRecorder.Tick)obj8;
                        int i5 = i3 - 2;
                        Object obj9 = list.get(i5);
                        BrewAimRecorder.Tick tick3 = (BrewAimRecorder.Tick)obj9;
                        int i6 = i3 + 1;
                        Object obj10 = list.get(i6);
                        BrewAimRecorder.Tick tick4 = (BrewAimRecorder.Tick)obj10;
                        Object obj11 = resolveObject277(tick.eye, obj4);
                        float f = ((float[])obj11)[0];
                        float f2 = tick.yaw;
                        float f3 = Mth.wrapDegrees(f - f2);
                        float f4 = -90.0F;
                        float f5 = Mth.clamp(f3, f4, 90.0F);
                        float f6 = ((float[])obj11)[1];
                        float f7 = tick.pitch;
                        float f8 = f6 - f7;
                        float f9 = tick.yaw;
                        float f10 = tick2.yaw;
                        float f11 = Mth.wrapDegrees(f9 - f10);
                        float f12 = tick.pitch;
                        float f13 = tick2.pitch;
                        float f14 = f12 - f13;
                        float f15 = tick2.yaw;
                        float f16 = tick3.yaw;
                        float f17 = Mth.wrapDegrees(f15 - f16);
                        float f18 = tick2.pitch;
                        float f19 = tick3.pitch;
                        float f20 = f18 - f19;
                        float[] floats = new float[6];
                        float f21 = i * f5;
                        floats[0] = f21;
                        floats[1] = f8;
                        float f22 = i * f11;
                        floats[2] = f22;
                        floats[3] = f14;
                        float f23 = i * f17;
                        floats[4] = f23;
                        floats[5] = f20;

                        for (int i7 = 0; i7 < 6; i7++) {
                            float obj12 = floats[i7];
                            float f24 = BrewAimRecorder.readValue271()[i7];
                            float f25 = obj12 * f24;
                            floats[i7] = f25;
                        }

                        BrewAimRecorder.readValue262((BrewAimRecorder)obj3).add(floats);
                        List list2 = BrewAimRecorder.readValue273((BrewAimRecorder)obj3);
                        float[] floats2 = new float[2];
                        float f26 = i;
                        float f27 = tick4.yaw;
                        float f28 = tick.yaw;
                        float f29 = Mth.wrapDegrees(f27 - f28);
                        float f30 = f26 * f29;
                        floats2[0] = f30;
                        float f31 = tick4.pitch;
                        float f32 = tick.pitch;
                        float f33 = f31 - f32;
                        floats2[1] = f33;
                        list2.add(floats2);
                        i2++;
                        i3++;
                    }
                }

                while (BrewAimRecorder.readValue262((BrewAimRecorder)obj3).size() > 60000) {
                    BrewAimRecorder.readValue262((BrewAimRecorder)obj3).removeFirst();
                    BrewAimRecorder.readValue273((BrewAimRecorder)obj3).removeFirst();
                    BrewAimRecorder.readValue278((BrewAimRecorder)obj3).removeFirst();
                    BrewAimRecorder.execStep259(obj3);
                }

                int obj15 = BrewAimRecorder.readValue284((BrewAimRecorder)obj3) + 1;
                BrewAimRecorder.writeValue202((BrewAimRecorder)obj3, obj15);
                BrewAimRecorder.writeValue203((BrewAimRecorder)obj3, true);
            }
        }

        public static Object resolveObject277(Object obj, Object obj2) {
            Vec3 obj3 = ((Vec3)obj2).subtract((Vec3)obj);
            double d = obj3.x;
            double d2 = obj3.z;
            double d3 = Math.hypot(d, d2);
            float[] floats = new float[2];
            double d4 = obj3.z;
            double d5 = obj3.x;
            float f = (float)Math.toDegrees(Math.atan2(d4, d5)) - 90.0F;
            floats[0] = f;
            float f2 = (float)(-Math.toDegrees(Math.atan2(obj3.y, d3)));
            floats[1] = f2;
            return floats;
        }
    }
}
