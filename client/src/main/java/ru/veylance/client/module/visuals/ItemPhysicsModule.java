package ru.veylance.client.module.visuals;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.module.SliderSetting;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.util.Mth;

public final class ItemPhysicsModule extends ClientModule {
    private final SliderSetting tumbleSetting = (SliderSetting)this.addSetting(new SliderSetting("tumble", "Tumble speed", 0, 300, 10, 100, "%"));
    private static final Map table101;
    private static long stamp446;
    private static final Map table102;

    public ItemPhysicsModule() {
        super("itemphysics", "ItemPhysics", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
    }

    public static ItemPhysicsModule active() {
        ItemPhysicsModule obj = ModuleRegistry.INSTANCE == null ? null : (ItemPhysicsModule)ModuleRegistry.INSTANCE.getByClass(ItemPhysicsModule.class);
        return obj != null && obj.isEnabled() && !ModuleSuspension.isSuspended() ? obj : null;
    }

    public void place(PoseStack poseStack, int i, boolean flag, float f, float f2, boolean flag2, float f3, float f4) {
        long obj = System.nanoTime();
        if (obj - stamp446 > 5000000000L) {
            stamp446 = obj;
            if (table101.size() > 512) {
                table101.clear();
            }
        }

        float[] obj2 = (float[])(table101.computeIfAbsent(i, makeFunction18(flag)));
        long[] longs = (long[])(table102.computeIfAbsent(i, makeFunction19(obj)));
        float f5 = Math.min(0.1F, (float)(obj - longs[0]) / 1.0E9F);
        longs[0] = obj;
        obj2[0] = flag ? Math.min(1.0F, obj2[0] + f5 * 5.0F) : 0.0F;
        float f6 = obj2[0] * obj2[0] * (3.0F - 2.0F * obj2[0]);
        float f7 = this.tumbleSetting.getValue().intValue() / 100.0F;
        if (!flag) {
            obj2[1] = (f * 18.0F * f7 + f2 * 360.0F) % 360.0F;
        }

        float obj3 = f2 * 360.0F;
        if (flag2) {
            poseStack.translate(0.0F, Mth.lerp(f6, f4 + 0.1F, f3 * 0.5F + 0.005F), 0.0F);
            poseStack.rotate(Axis.YP, obj3 * (float) (Math.PI / 180.0));
            poseStack.rotate(Axis.XP, Mth.lerp(f6, obj2[1], 90.0F) * (float) (Math.PI / 180.0));
        } else {
            poseStack.translate(0.0F, Mth.lerp(f6, f4 + 0.1F, f4 - 0.0625F), 0.0F);
            poseStack.rotate(Axis.YP, obj3 * (float) (Math.PI / 180.0));
            float f8 = (1.0F - f6) * obj2[1];
            poseStack.rotate(Axis.XP, f8 * 0.5F * (float) (Math.PI / 180.0));
            poseStack.rotate(Axis.ZP, f8 * 0.3F * (float) (Math.PI / 180.0));
        }
    }

    private static long[] lmb_place_1(long l, Integer i) {
        return new long[]{l};
    }

    private static float[] lmb_place_0(boolean flag, Integer i) {
        return new float[]{flag ? 1.0F : 0.0F, 0.0F};
    }

    public static Function<Integer, float[]> makeFunction18(boolean flag) {
        return (_p0) -> ItemPhysicsModule.readValue768(flag, (Integer)_p0);
    }

    public static Function<Integer, long[]> makeFunction19(long l) {
        return (_p0) -> ItemPhysicsModule.readValue769(l, (Integer)_p0);
    }

    public static float[] readValue768(boolean flag, Integer i) {
        return lmb_place_0(flag, i);
    }

    public static long[] readValue769(long l, Integer i) {
        return lmb_place_1(l, i);
    }

    static {
        HashMap obj = new HashMap();
        table101 = obj;
        HashMap hashMap = new HashMap();
        table102 = hashMap;
    }

}
