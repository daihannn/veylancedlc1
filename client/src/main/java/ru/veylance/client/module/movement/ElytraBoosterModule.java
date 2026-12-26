package ru.veylance.client.module.movement;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.module.SliderSetting;

import java.lang.reflect.Array;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class ElytraBoosterModule extends ClientModule {
    private final ChoiceSetting modeSetting;
    private final SliderSetting[] sliderSettingArray;
    private final BooleanSetting showSpeedSetting;
    private static float ratio1304;
    private static float ratio1305;
    private static long stamp318;

    public ElytraBoosterModule() {
        super("elytrabooster", "ElytraBooster", ModuleCategory.MOVEMENT, "hud-boot", 0.0F, false);

        List obj = List.of("BravoHVH", "HvH", "Custom");
        this.modeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", obj, "BravoHVH"));
        this.sliderSettingArray = new SliderSetting[10];
        this.showSpeedSetting = (BooleanSetting)this.addSetting(new BooleanSetting("showspeed", "Show speed", true));
        int i = 0;

        while (true) {
            int length = Array.getLength(this.sliderSettingArray);
            if (i >= length) {
                return;
            }

            float obj2 = 30 * i / 9.0F;
            int i2 = Math.round((375.0F + obj2) / 5.0F) * 5;
            SliderSetting[] sliderSettingArr = this.sliderSettingArray;
            int i3 = i * 5;
            String str = ("angle" + i3);
            int i4 = i * 5;
            String str2 = ("Angle " + i4 + "°");
            SliderSetting sliderSetting = (SliderSetting)this.addSetting(new SliderSetting(str, str2, 300, 700, 5, i2, "BPS", 10));
            sliderSettingArr[i] = sliderSetting;
            Object obj3 = this.sliderSettingArray[i];
            BooleanSupplier booleanSupplier = resolveBooleanSupplier23(this);
            ((SliderSetting)obj3).setVisibility(booleanSupplier);
            i++;
        }

    }

    public static Vec3 resolveVec311(LivingEntity var0_arg, Vec3 var1_arg, Vec3 var2_arg, Vec3 var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        Object obj5 = resolveObject93();
        Minecraft minecraft = Minecraft.getInstance();
        if (obj5 != null) {
            LocalPlayer player = minecraft.player;
            if (obj == player) {
                Object obj6 = resolveObject619(obj5);
                double x = ((Vec3)obj2).x;
                double z = ((Vec3)obj2).z;
                double d = Math.hypot(x, z);
                int i = d != 1.0E-4 ? (!Double.isNaN(d) && !Double.isNaN(1.0E-4) ? Double.compare(d, 1.0E-4) : 1) : 0;
                if (i < 0) {
                    return (Vec3)(obj4);
                }

                double obj7 = Math.abs(((Vec3)obj2).x);
                double d2 = Math.abs(((Vec3)obj2).z);
                double d3 = Math.max(obj7, d2) / d;
                Object modeValue = ((ElytraBoosterModule)obj5).modeSetting.getValue();
                boolean flag = "Custom".equals(modeValue);
                double d12;
                if (flag) {
                    double obj8 = Math.toDegrees(Math.acos(Math.min(1.0, d3))) / 5.0;
                    double d4 = Math.max(0.0, obj8);
                    double d5 = Math.min(9.0, d4);
                    int i2 = (int)Math.floor(d5);
                    int i3 = i2 + 1;
                    int i4 = Math.min(9, i3);
                    double d6 = i2;
                    double d7 = d5 - d6;
                    Object obj9 = ((ElytraBoosterModule)obj5).sliderSettingArray[i2].getValue();
                    double d8 = ((Integer)obj9).intValue();
                    double d9 = 1.0 - d7;
                    double d10 = d8 * d9;
                    Object obj10 = ((ElytraBoosterModule)obj5).sliderSettingArray[i4].getValue();
                    double d11 = ((Integer)obj10).intValue() * d7;
                    d12 = (d10 + d11) / 10.0 / 20.0;
                } else {
                    double obj11 = 1.0 - d3;
                    double d13 = Math.sqrt(0.5);
                    double d14 = 1.0 - d13;
                    double d15 = obj11 / d14;
                    double d16 = ((float[])obj6)[0];
                    float f = ((float[])obj6)[1];
                    float f2 = ((float[])obj6)[0];
                    double d17 = f - f2;
                    double d18 = Math.max(0.0, d15);
                    double d19 = Math.min(1.0, d18);
                    double d20 = d17 * d19;
                    d12 = (d16 + d20) / 20.0;
                }

                double obj12 = d12 / 0.985 - 0.2;
                double d21 = Math.max(1.5, obj12);
                double x2 = ((Vec3)obj3).x;
                double d22 = ((Vec3)obj2).x * 0.1;
                double d23 = x2 + d22;
                double d24 = ((Vec3)obj2).x * d21;
                double x3 = ((Vec3)obj3).x;
                double d25 = (d24 - x3) * 0.5;
                double d26 = d23 + d25;
                double z2 = ((Vec3)obj3).z;
                double d27 = ((Vec3)obj2).z * 0.1;
                double d28 = z2 + d27;
                double d29 = ((Vec3)obj2).z * d21;
                double z3 = ((Vec3)obj3).z;
                double d30 = (d29 - z3) * 0.5;
                double d31 = d28 + d30;
                double d32 = Math.hypot(d26, d31);
                double d33 = d12 * d;
                int i5 = d32 != d33 ? (!Double.isNaN(d32) && !Double.isNaN(d33) ? Double.compare(d32, d33) : -1) : 0;
                if (i5 > 0) {
                    int obj13 = d32 != 1.0E-6 ? (!Double.isNaN(d32) && !Double.isNaN(1.0E-6) ? Double.compare(d32, 1.0E-6) : -1) : 0;
                    if (obj13 > 0) {
                        double obj14 = d33 / d32;
                        d26 *= obj14;
                        double d34 = d33 / d32;
                        d31 *= d34;
                    }
                }

                double y = ((Vec3)obj4).y;
                return (Vec3)(new Vec3(d26, y, d31));
            }
        }

        return (Vec3)(obj4);
        }

    public static void render163(GuiGraphicsExtractor var0_arg) {
        Object obj = var0_arg;
        Object obj2 = resolveObject93();
        Minecraft minecraft = Minecraft.getInstance();
        long l = System.nanoTime();
        int i = Long.compare(stamp318, 0L);
        float f;
        if (i == 0) {
            f = 0.016666668F;
        } else {
            long obj3 = stamp318;
            float f2 = (float)(l - obj3) / 1.0E9F;
            f = Math.min(0.05F, f2);
        }

        boolean obj4;
        label86: {
            stamp318 = l;
            if (obj2 != null) {
                Object showSpeedValue = ((ElytraBoosterModule)obj2).showSpeedSetting.getValue();
                if ((Boolean)showSpeedValue && minecraft.player != null && minecraft.player.isFallFlying()) {
                    obj4 = true;
                    break label86;
                }
            }

            obj4 = false;
        }

        LocalPlayer player = minecraft.player;
        float f3;
        if (player == null) {
            f3 = 0.0F;
        } else {
            f3 = (float)minecraft.player.getDeltaMovement().horizontalDistance() * 20.0F;
        }

        float obj5 = ratio1304;
        float f4 = ratio1304;
        float f5 = f3 - f4;
        float f6 = (float)Math.exp(-f * 8.0F);
        float f7 = 1.0F - f6;
        float f8 = f5 * f7;
        float f9 = obj5 + f8;
        ratio1304 = f9;
        float f10 = ratio1305;
        byte b;
        if (obj4) {
            b = 1;
        } else {
            b = 0;
        }

        float obj6 = b;
        float f11 = ratio1305;
        float f12 = obj6 - f11;
        float f13 = (float)Math.exp(-f * 10.0F);
        float f14 = 1.0F - f13;
        float f15 = f12 * f14;
        float f16 = f10 + f15;
        ratio1305 = f16;
        float f17 = ratio1305;
        int i2 = f17 != 0.02F ? (!Float.isNaN(f17) && !Float.isNaN(0.02F) ? Float.compare(f17, 0.02F) : 1) : 0;
        if (i2 >= 0) {
            float obj7;
            if (obj2 == null) {
                obj7 = 40.0F;
            } else {
                obj7 = ((float[])resolveObject619(obj2))[1];
            }

            float obj8 = ratio1304;
            float f18 = obj7 - 0.5F;
            int i3 = obj8 != f18 ? (!Float.isNaN(obj8) && !Float.isNaN(f18) ? Float.compare(obj8, f18) : -1) : 0;
            int i4;
            if (i3 > 0) {
                i4 = 16734830;
            } else {
                float obj9 = ratio1304;
                float f19 = obj7 - 3.0F;
                int i5 = obj9 != f19 ? (!Float.isNaN(obj9) && !Float.isNaN(f19) ? Float.compare(obj9, f19) : -1) : 0;
                if (i5 > 0) {
                    i4 = 16765803;
                } else {
                    i4 = 9236656;
                }
            }

            Locale root = Locale.ROOT;
            Object[] args = new Object[1];
            Float f20 = ratio1304;
            args[0] = f20;
            String str = String.format(root, "%.1f BPS", args);
            Font font = minecraft.font;
            int i6 = ((GuiGraphicsExtractor)obj).guiWidth() / 2;
            int i7 = font.width(str) / 2;
            int i8 = i6 - i7;
            int i9 = ((GuiGraphicsExtractor)obj).guiHeight() / 2 + 24;
            int i10 = Math.round(ratio1305 * 230.0F) << 24 | i4;
            ((GuiGraphicsExtractor)obj).text(font, str, i8, i9, i10, true);
        }
        }

    private boolean lmb_new_0() {
        Object obj = this;
        Object modeValue = ((ElytraBoosterModule)obj).modeSetting.getValue();
        return "Custom".equals(modeValue);
        }

    private static BooleanSupplier resolveBooleanSupplier23(ElytraBoosterModule elytraBoosterModule) {
        return makeReturn207(elytraBoosterModule);
    }

    public static Object resolveObject93() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        ElytraBoosterModule elytraBoosterModule;
        if (instance == null) {
            elytraBoosterModule = null;
        } else {
            ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
            Class<ElytraBoosterModule> clazz = ElytraBoosterModule.class;
            elytraBoosterModule = (ElytraBoosterModule)instance2.getByClass(clazz);
        }

        return elytraBoosterModule != null && elytraBoosterModule.isEnabled() && !ModuleSuspension.isSuspended() ? elytraBoosterModule : null;
    }

    public static Object resolveObject619(Object obj) {
        Object modeValue = ((ElytraBoosterModule)obj).modeSetting.getValue();
        String str = (String)modeValue;
        byte b = -1;
        int i = str.hashCode();
        switch (i) {
            case 72922:
                if (str.equals("HvH")) {
                    b = 0;
                }
                break;
            case 2029746065:
                if (str.equals("Custom")) {
                    b = 1;
                }
        }

        float[] obj2;
        switch (b) {
            case 0:
                obj2 = new float[2];
                obj2[0] = 48.0F;
                obj2[1] = 52.0F;
                break;
            case 1:
                float obj3 = 0.0F;
                SliderSetting[] sliderSettingArr = ((ElytraBoosterModule)obj).sliderSettingArray;
                int length = Array.getLength(sliderSettingArr);

                for (int i2 = 0; i2 < length; i2++) {
                    Object obj4 = sliderSettingArr[i2].getValue();
                    float f = ((Integer)obj4).intValue();
                    obj3 = Math.max(obj3, f);
                }

                obj2 = new float[2];
                Object obj5 = ((ElytraBoosterModule)obj).sliderSettingArray[0].getValue();
                float f2 = ((Integer)obj5).intValue() / 10.0F;
                obj2[0] = f2;
                float f3 = obj3 / 10.0F;
                obj2[1] = f3;
                break;
            default:
                obj2 = new float[]{37.5F, 40.5F};
        }

        return obj2;

    }

    public static BooleanSupplier makeReturn207(ElytraBoosterModule elytraBoosterModule) {
        return () -> ElytraBoosterModule.readValue458(elytraBoosterModule);
    }

    public static boolean readValue458(ElytraBoosterModule elytraBoosterModule) {
        return elytraBoosterModule.lmb_new_0();
    }

}
