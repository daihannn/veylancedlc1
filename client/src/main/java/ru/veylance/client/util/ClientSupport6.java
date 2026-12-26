package ru.veylance.client.util;
import ru.veylance.client.cosmetic.ProceduralKnifeModels;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Map;
import java.util.Map.Entry;

public final class ClientSupport6 {
    public static final float ratio740 = 0.7F;
    public static final ClientSupportKey[] keyArray;
    public static final ClientSupportKey[] keyArray2;
    public static final ClientSupportKey[] keyArray3;
    public static final ClientSupportKey[] keyArray4;
    public static final ClientSupportKey[] keyArray5;
    public static final ClientSupportKey[] keyArray6;
    private static final ClientSupportKey[] keyArray7;
    private static final ClientSupportKey[] keyArray8;
    private static final ClientSupportKey[] keyArray9;
    private static final ClientSupportKey[] keyArray10;
    private static final ClientSupportKey[] keyArray11;
    private static final ClientSupportKey[] keyArray12;
    private static final ClientSupportKey[] keyArray13;
    private static final ClientSupportKey[] keyArray14;
    private static final ClientSupportKey[] keyArray15;
    private static final ClientSupportKey[] keyArray16;
    private static final ClientSupportKey[] keyArray17;
    private static final ClientSupportKey[] keyArray18;
    private static final ClientSupportKey[] keyArray19;
    private static final ClientSupportKey[] keyArray20;
    private static final ClientSupportKey[] keyArray21;
    private static final ClientSupportKey[] keyArray22;
    private static final ClientSupportKey[] keyArray23;
    private static final ClientSupportKey[] keyArray24;
    private static final ClientSupportKey[] keyArray25;
    private static final ClientSupportKey[] keyArray26;
    private static final ClientSupportKey[] keyArray27;
    private static final ClientSupportKey[] keyArray28;
    private static final ClientSupportKey[] keyArray29;
    private static final ClientSupportKey[] keyArray30;
    private static final ClientSupportKey[] keyArray31;
    private static final ClientSupportKey[] keyArray32;
    private static final ClientSupportKey[] keyArray33;
    private static final ClientSupportKey[] keyArray34;
    private static final ClientSupportKey[] keyArray35;
    private static final ClientSupportKey[] keyArray36;
    private static final ClientSupportKey[] keyArray37;
    private static final ClientSupportKey[] keyArray38;
    private static final ClientSupportKey[] keyArray39;
    private static final Map table56;
    public static ClientSupportPose pose1;
    private static final ClientSupportProfile profile1;
    public static final float ratio741 = 0.42F;
    public static final float ratio742 = -0.44F;
    public static final float ratio743 = -0.66F;
    public static float ratio744 = 100.0F;
    public static float ratio745 = -20.0F;
    public static float ratio746 = 5.0F;
    public static float ratio747 = -0.05F;
    public static float ratio748 = 0.15F;
    public static float ratio749 = 0.08F;

    private ClientSupport6() {
    }

    private static ClientSupportKey k(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10) {
        return new ClientSupportKey(f, new ClientSupportPose(f2, f3, f4, f5, f6, f7, f8, f9, f10, f10));
    }

    private static ClientSupportKey resolveKey(float f) {
        return new ClientSupportKey(f, ClientSupportPose.REST);
    }

    public static ClientSupportKey[] draw(String str) {
        return switch (str) {
            case "spin" -> keyArray2;
            case "flip" -> keyArray3;
            case "butterfly" -> keyArray4;
            default -> keyArray;
        };
    }

    public static ClientSupportPose resolvePose4(String str, String str2, float f) {
        ClientSupportKey[] obj = switch (str2) {
            case "draw" -> draw(str);
            case "slashA" -> keyArray5;
            case "slashB" -> keyArray6;
            default -> null;
        };
        return obj == null ? ClientSupportPose.REST : sample(obj, f);
    }

    private static ClientSupportPose resolvePose(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8) {
        return new ClientSupportPose(f, f2, f3, f4, f5, f6, f7, f8, 0.0F, 0.0F);
    }

    private static ClientSupportKey[] resolveKey3(ClientSupportKey[] keyArr, float f, float f2) {
        ClientSupportKey[] obj = new ClientSupportKey[keyArr.length];

        for (int i = 0; i < keyArr.length; i++) {
            ClientSupportPose obj2 = keyArr[i].pose();
            obj[i] = new ClientSupportKey(
                keyArr[i].t() * f,
                new ClientSupportPose(
                    obj2.hx() * f2,
                    obj2.hy() * f2,
                    obj2.hz() * f2,
                    obj2.turn() * f2,
                    obj2.tilt() * f2,
                    obj2.nod() * f2,
                    obj2.roll() * f2,
                    obj2.spin(),
                    obj2.handleA(),
                    obj2.handleB()
                )
            );
        }

        return obj;
    }

    private static ClientSupportKey[] resolveKey2(float f, float f2, float f3) {
        return new ClientSupportKey[]{
            resolveKey(0.0F),
            k(0.35F, -0.17F, f, 0.02F, f3, 16.0F, -6.0F, -62.0F, 0.0F, 0.0F),
            k(1.05F, -0.18F, f + 0.01F, 0.02F, f3 + 2.0F, 17.0F, -6.0F, -72.0F, 0.0F, 0.0F),
            k(1.5F, -0.15F, f - 0.01F, 0.02F, f3 - 10.0F, 10.0F, -4.0F, f2, 0.0F, 0.0F),
            k(2.15F, -0.15F, f - 0.005F, 0.02F, f3 - 12.0F, 9.0F, -4.0F, f2 + 10.0F, 0.0F, 0.0F),
            resolveKey(2.75F)
        };
    }

    public static ClientSupportProfile profile(ProceduralKnifeModels.Knife knife) {
        return knife == null ? profile1 : (ClientSupportProfile)table56.getOrDefault(knife.id(), profile1);
    }

    public static float length(ClientSupportProfile profile, int i) {
        return length(i == 0 ? profile.draw() : (i == 1 ? profile.slashA() : (i == 2 ? profile.slashB() : profile.inspect())));
    }

    public static ClientSupportPose resolvePose2(ProceduralKnifeModels.Knife knife, int i, float f) {
        ClientSupportProfile obj = profile(knife);

        ClientSupportKey[] keyArr = switch (i) {
            case 0 -> obj.draw();
            case 1 -> obj.slashA();
            case 2 -> obj.slashB();
            case 3 -> obj.inspect();
            default -> null;
        };
        return add(pose1 != null ? pose1 : obj.hold(), keyArr == null ? ClientSupportPose.REST : sample(keyArr, f));
    }

    public static ClientSupportPose resolvePose3(ProceduralKnifeModels.Knife knife, String str, float f) {
        byte obj = switch (str) {
            case "draw" -> 0;
            case "slashA" -> 1;
            case "slashB" -> 2;
            case "inspect" -> 3;
            default -> -1;
        };
        return resolvePose2(knife, obj, f);
    }

    public static float length(ClientSupportKey[] keyArr) {
        return keyArr[keyArr.length - 1].t();
    }

    public static ClientSupportPose sample(ClientSupportKey[] keyArr, float f) {
        if (f >= length(keyArr)) {
            return keyArr[keyArr.length - 1].pose();
        }

        int obj = 0;

        while (obj < keyArr.length - 2 && f > keyArr[obj + 1].t()) {
            obj++;
        }

        ClientSupportKey obj2 = keyArr[Math.max(0, obj - 1)];
        ClientSupportKey key = keyArr[obj];
        ClientSupportKey key2 = keyArr[obj + 1];
        ClientSupportKey key3 = keyArr[Math.min(keyArr.length - 1, obj + 2)];
        float f2 = key2.t() - key.t();
        float f3 = f2 <= 0.0F ? 1.0F : Math.max(0.0F, Math.min(1.0F, (f - key.t()) / f2));
        float[] floats = values(obj2.pose());
        float[] floats2 = values(key.pose());
        float[] floats3 = values(key2.pose());
        float[] floats4 = values(key3.pose());
        float[] floats5 = new float[floats.length];
        boolean flag = obj == 0;
        boolean flag2 = obj + 1 == keyArr.length - 1;
        float f4 = f3 * f3;
        float f5 = f4 * f3;

        for (int i = 0; i < floats5.length; i++) {
            float obj3 = flag ? 0.0F : (floats3[i] - floats[i]) / Math.max(1.0E-4F, key2.t() - obj2.t()) * f2;
            float f6 = flag2 ? 0.0F : (floats4[i] - floats2[i]) / Math.max(1.0E-4F, key3.t() - key.t()) * f2;
            floats5[i] = (2.0F * f5 - 3.0F * f4 + 1.0F) * floats2[i]
                + (f5 - 2.0F * f4 + f3) * obj3
                + (-2.0F * f5 + 3.0F * f4) * floats3[i]
                + (f5 - f4) * f6;
        }

        return new ClientSupportPose(floats5[0], floats5[1], floats5[2], floats5[3], floats5[4], floats5[5], floats5[6], floats5[7], floats5[8], floats5[9]);
    }

    private static float[] values(ClientSupportPose pose) {
        return new float[]{pose.hx(), pose.hy(), pose.hz(), pose.turn(), pose.tilt(), pose.nod(), pose.roll(), pose.spin(), pose.handleA(), pose.handleB()};
    }

    public static ClientSupportPose add(ClientSupportPose pose, ClientSupportPose pose2) {
        return new ClientSupportPose(
            pose.hx() + pose2.hx(),
            pose.hy() + pose2.hy(),
            pose.hz() + pose2.hz(),
            pose.turn() + pose2.turn(),
            pose.tilt() + pose2.tilt(),
            pose.nod() + pose2.nod(),
            pose.roll() + pose2.roll(),
            pose.spin() + pose2.spin(),
            pose.handleA() + pose2.handleA(),
            pose.handleB() + pose2.handleB()
        );
    }

    public static void render119(PoseStack poseStack, boolean flag, ClientSupportPose pose) {
        float obj = flag ? -1.0F : 1.0F;
        poseStack.translate(obj * (0.42F + pose.hx() + ratio747), -0.44F + pose.hy() + ratio748, -0.66F + pose.hz() + ratio749);
        poseStack.rotate(Axis.YP.rotationDegrees(obj * pose.turn()));
        poseStack.rotate(Axis.ZP.rotationDegrees(obj * pose.tilt()));
        poseStack.rotate(Axis.XP.rotationDegrees(pose.nod()));
        poseStack.translate(-obj * 0.42F, 0.44F, 0.66F);
    }

    public static void render118(PoseStack poseStack, boolean flag) {
        float obj = flag ? -1.0F : 1.0F;
        poseStack.translate(obj * 0.64F, -0.6F, -0.72F);
        poseStack.rotate(Axis.YP.rotationDegrees(obj * 45.0F));
        poseStack.translate(obj * -1.0F, 3.6F, 3.5F);
        poseStack.rotate(Axis.ZP.rotationDegrees(obj * 120.0F));
        poseStack.rotate(Axis.XP.rotationDegrees(200.0F));
        poseStack.rotate(Axis.YP.rotationDegrees(obj * -135.0F));
        poseStack.translate(obj * 5.6F, 0.0F, 0.0F);
    }

    public static void render117(PoseStack poseStack, boolean flag) {
        float obj = flag ? -1.0F : 1.0F;
        poseStack.translate(obj * -5.0F / 16.0F, 0.125F, 0.0F);
        poseStack.rotate(Axis.ZP.rotation(obj * 0.1F));
    }

    public static void render120(PoseStack poseStack, boolean flag, ProceduralKnifeModels.Knife knife, ClientSupportPose pose) {
        float obj = flag ? -1.0F : 1.0F;
        render118(poseStack, flag);
        render117(poseStack, flag);
        poseStack.translate(obj * -1.0F / 16.0F, 0.65625F, 0.0F);
        poseStack.rotate(Axis.YP.rotationDegrees(obj * ratio744));
        poseStack.rotate(Axis.ZP.rotationDegrees(obj * ratio745));
        poseStack.rotate(Axis.XP.rotationDegrees(ratio746));
        if (pose.roll() != 0.0F) {
            poseStack.rotate(Axis.XP.rotationDegrees(pose.roll()));
        }

        poseStack.translate(-(gripCell(knife) - 16.0F) * 0.04375F, 0.0F, 0.0F);
        if (pose.spin() != 0.0F) {
            float obj2 = ("spin".equals(knife.style()) ? -13.2F : 0.0F) * 0.04375F;
            poseStack.translate(obj2, 0.0F, 0.0F);
            poseStack.rotate(Axis.ZP.rotationDegrees(pose.spin()));
            poseStack.translate(-obj2, 0.0F, 0.0F);
        }
    }

    public static float gripCell(ProceduralKnifeModels.Knife knife) {
        String obj = knife.id();

        return switch (obj) {
            case "karambit", "talon", "skeleton" -> 8.0F;
            default -> 6.5F;
        };
    }

    static {
        ClientSupportKey[] obj = new ClientSupportKey[3];
        ClientSupportKey key = k(0.0F, 0.12F, -0.55F, 0.1F, -30.0F, -25.0F, 40.0F, 0.0F, 0.0F, 0.0F);
        obj[0] = key;
        ClientSupportKey key2 = k(0.22F, 0.03F, -0.1F, 0.0F, -8.0F, -6.0F, 10.0F, 0.0F, 0.0F, 0.0F);
        obj[1] = key2;
        ClientSupportKey key3 = resolveKey(0.45F);
        obj[2] = key3;
        keyArray = obj;
        ClientSupportKey[] keyArr = new ClientSupportKey[3];
        ClientSupportKey key4 = k(0.0F, 0.1F, -0.5F, 0.1F, -20.0F, -20.0F, 30.0F, 0.0F, -720.0F, 0.0F);
        keyArr[0] = key4;
        ClientSupportKey key5 = k(0.3F, 0.02F, -0.06F, 0.0F, -5.0F, -4.0F, 6.0F, 0.0F, -120.0F, 0.0F);
        keyArr[1] = key5;
        ClientSupportKey key6 = resolveKey(0.6F);
        keyArr[2] = key6;
        keyArray2 = keyArr;
        ClientSupportKey[] keyArr2 = new ClientSupportKey[3];
        ClientSupportKey key7 = k(0.0F, 0.1F, -0.5F, 0.1F, -20.0F, -20.0F, 30.0F, 0.0F, 300.0F, 0.0F);
        keyArr2[0] = key7;
        ClientSupportKey key8 = k(0.25F, 0.02F, -0.06F, 0.0F, -5.0F, -4.0F, 6.0F, 0.0F, 40.0F, 0.0F);
        keyArr2[1] = key8;
        ClientSupportKey key9 = resolveKey(0.5F);
        keyArr2[2] = key9;
        keyArray3 = keyArr2;
        ClientSupportKey[] keyArr3 = new ClientSupportKey[3];
        ClientSupportKey key10 = k(0.0F, 0.1F, -0.5F, 0.1F, -20.0F, -20.0F, 30.0F, 180.0F, 0.0F, 540.0F);
        keyArr3[0] = key10;
        ClientSupportKey key11 = k(0.28F, 0.02F, -0.08F, 0.0F, -5.0F, -4.0F, 6.0F, 30.0F, 0.0F, 160.0F);
        keyArr3[1] = key11;
        ClientSupportKey key12 = resolveKey(0.6F);
        keyArr3[2] = key12;
        keyArray4 = keyArr3;
        ClientSupportKey[] keyArr4 = new ClientSupportKey[6];
        ClientSupportKey key13 = resolveKey(0.0F);
        keyArr4[0] = key13;
        ClientSupportKey key14 = k(0.06F, 0.08F, 0.08F, 0.02F, 10.0F, -12.0F, -10.0F, 10.0F, 0.0F, 0.0F);
        keyArr4[1] = key14;
        ClientSupportKey key15 = k(0.13F, -0.22F, -0.04F, -0.14F, -5.0F, 10.0F, 6.0F, 25.0F, 0.0F, 0.0F);
        keyArr4[2] = key15;
        ClientSupportKey key16 = k(0.19F, -0.68F, -0.17F, -0.06F, -20.0F, 22.0F, 14.0F, 30.0F, 0.0F, 0.0F);
        keyArr4[3] = key16;
        ClientSupportKey key17 = k(0.26F, -0.7F, -0.19F, -0.04F, -22.0F, 24.0F, 15.0F, 30.0F, 0.0F, 0.0F);
        keyArr4[4] = key17;
        ClientSupportKey key18 = resolveKey(0.48F);
        keyArr4[5] = key18;
        keyArray5 = keyArr4;
        ClientSupportKey[] keyArr5 = new ClientSupportKey[6];
        ClientSupportKey key19 = resolveKey(0.0F);
        keyArr5[0] = key19;
        ClientSupportKey key20 = k(0.06F, -0.26F, 0.1F, 0.02F, -10.0F, 20.0F, -8.0F, -20.0F, 0.0F, 0.0F);
        keyArr5[1] = key20;
        ClientSupportKey key21 = k(0.13F, -0.06F, -0.02F, -0.14F, 0.0F, 8.0F, 6.0F, -30.0F, 0.0F, 0.0F);
        keyArr5[2] = key21;
        ClientSupportKey key22 = k(0.19F, 0.14F, -0.14F, -0.06F, 6.0F, 2.0F, 14.0F, -35.0F, 0.0F, 0.0F);
        keyArr5[3] = key22;
        ClientSupportKey key23 = k(0.26F, 0.15F, -0.15F, -0.05F, 6.0F, 2.0F, 15.0F, -35.0F, 0.0F, 0.0F);
        keyArr5[4] = key23;
        ClientSupportKey key24 = resolveKey(0.48F);
        keyArr5[5] = key24;
        keyArray6 = keyArr5;
        ClientSupportKey[] keyArr6 = resolveKey3(keyArray5, 1.2F, 1.15F);
        keyArray7 = keyArr6;
        ClientSupportKey[] keyArr7 = resolveKey3(keyArray6, 1.2F, 1.15F);
        keyArray8 = keyArr7;
        ClientSupportKey[] keyArr8 = new ClientSupportKey[6];
        ClientSupportKey key25 = resolveKey(0.0F);
        keyArr8[0] = key25;
        ClientSupportKey key26 = k(0.07F, 0.1F, 0.18F, 0.02F, 8.0F, -15.0F, -22.0F, 10.0F, 0.0F, 0.0F);
        keyArr8[1] = key26;
        ClientSupportKey key27 = k(0.14F, -0.2F, -0.02F, -0.14F, -6.0F, 14.0F, 10.0F, 24.0F, 0.0F, 0.0F);
        keyArr8[2] = key27;
        ClientSupportKey key28 = k(0.2F, -0.46F, -0.26F, -0.06F, -16.0F, 30.0F, 26.0F, 30.0F, 0.0F, 0.0F);
        keyArr8[3] = key28;
        ClientSupportKey key29 = k(0.27F, -0.48F, -0.28F, -0.04F, -17.0F, 31.0F, 27.0F, 30.0F, 0.0F, 0.0F);
        keyArr8[4] = key29;
        ClientSupportKey key30 = resolveKey(0.5F);
        keyArr8[5] = key30;
        keyArray9 = keyArr8;
        ClientSupportKey[] keyArr9 = new ClientSupportKey[6];
        ClientSupportKey key31 = resolveKey(0.0F);
        keyArr9[0] = key31;
        ClientSupportKey key32 = k(0.07F, -0.22F, 0.18F, 0.02F, -10.0F, 24.0F, -22.0F, -16.0F, 0.0F, 0.0F);
        keyArr9[1] = key32;
        ClientSupportKey key33 = k(0.14F, -0.02F, -0.02F, -0.14F, 2.0F, 6.0F, 10.0F, -28.0F, 0.0F, 0.0F);
        keyArr9[2] = key33;
        ClientSupportKey key34 = k(0.2F, 0.16F, -0.26F, -0.06F, 10.0F, -12.0F, 26.0F, -34.0F, 0.0F, 0.0F);
        keyArr9[3] = key34;
        ClientSupportKey key35 = k(0.27F, 0.17F, -0.27F, -0.05F, 10.0F, -13.0F, 27.0F, -34.0F, 0.0F, 0.0F);
        keyArr9[4] = key35;
        ClientSupportKey key36 = resolveKey(0.5F);
        keyArr9[5] = key36;
        keyArray10 = keyArr9;
        ClientSupportKey[] keyArr10 = new ClientSupportKey[6];
        ClientSupportKey key37 = resolveKey(0.0F);
        keyArr10[0] = key37;
        ClientSupportKey key38 = k(0.1F, -0.02F, 0.26F, 0.06F, 4.0F, -6.0F, -42.0F, -10.0F, 0.0F, 0.0F);
        keyArr10[1] = key38;
        ClientSupportKey key39 = k(0.2F, -0.14F, -0.08F, -0.18F, -4.0F, 6.0F, 30.0F, 0.0F, 0.0F, 0.0F);
        keyArr10[2] = key39;
        ClientSupportKey key40 = k(0.27F, -0.16F, -0.3F, -0.1F, -6.0F, 8.0F, 48.0F, 4.0F, 0.0F, 0.0F);
        keyArr10[3] = key40;
        ClientSupportKey key41 = k(0.36F, -0.16F, -0.31F, -0.08F, -6.0F, 8.0F, 49.0F, 4.0F, 0.0F, 0.0F);
        keyArr10[4] = key41;
        ClientSupportKey key42 = resolveKey(0.62F);
        keyArr10[5] = key42;
        keyArray11 = keyArr10;
        ClientSupportKey[] keyArr11 = resolveKey3(keyArray6, 1.3F, 1.2F);
        keyArray12 = keyArr11;
        ClientSupportKey[] keyArr12 = new ClientSupportKey[6];
        ClientSupportKey key43 = resolveKey(0.0F);
        keyArr12[0] = key43;
        ClientSupportKey key44 = k(0.06F, 0.08F, 0.04F, 0.02F, 14.0F, -14.0F, -6.0F, 0.0F, -10.0F, 0.0F);
        keyArr12[1] = key44;
        ClientSupportKey key45 = k(0.13F, -0.24F, -0.06F, -0.16F, -14.0F, 10.0F, 10.0F, 0.0F, 12.0F, 0.0F);
        keyArr12[2] = key45;
        ClientSupportKey key46 = k(0.19F, -0.5F, -0.12F, -0.08F, -26.0F, 26.0F, 16.0F, 0.0F, 22.0F, 0.0F);
        keyArr12[3] = key46;
        ClientSupportKey key47 = k(0.26F, -0.52F, -0.13F, -0.06F, -27.0F, 27.0F, 16.0F, 0.0F, 22.0F, 0.0F);
        keyArr12[4] = key47;
        ClientSupportKey key48 = resolveKey(0.46F);
        keyArr12[5] = key48;
        keyArray13 = keyArr12;
        ClientSupportKey[] keyArr13 = new ClientSupportKey[6];
        ClientSupportKey key49 = resolveKey(0.0F);
        keyArr13[0] = key49;
        ClientSupportKey key50 = k(0.06F, -0.2F, -0.14F, 0.02F, -14.0F, 16.0F, 14.0F, 0.0F, 12.0F, 0.0F);
        keyArr13[1] = key50;
        ClientSupportKey key51 = k(0.13F, -0.04F, 0.04F, -0.14F, 0.0F, 4.0F, -6.0F, 0.0F, -4.0F, 0.0F);
        keyArr13[2] = key51;
        ClientSupportKey key52 = k(0.19F, 0.12F, 0.2F, -0.06F, 12.0F, -12.0F, -26.0F, 0.0F, -14.0F, 0.0F);
        keyArr13[3] = key52;
        ClientSupportKey key53 = k(0.26F, 0.13F, 0.21F, -0.05F, 12.0F, -12.0F, -27.0F, 0.0F, -14.0F, 0.0F);
        keyArr13[4] = key53;
        ClientSupportKey key54 = resolveKey(0.46F);
        keyArr13[5] = key54;
        keyArray14 = keyArr13;
        ClientSupportKey[] keyArr14 = new ClientSupportKey[6];
        ClientSupportKey key55 = resolveKey(0.0F);
        keyArr14[0] = key55;
        ClientSupportKey key56 = k(0.07F, 0.02F, 0.2F, 0.04F, 6.0F, -6.0F, -30.0F, 0.0F, -20.0F, 0.0F);
        keyArr14[1] = key56;
        ClientSupportKey key57 = k(0.14F, -0.12F, -0.06F, -0.16F, -4.0F, 6.0F, 14.0F, 0.0F, 30.0F, 0.0F);
        keyArr14[2] = key57;
        ClientSupportKey key58 = k(0.2F, -0.2F, -0.26F, -0.08F, -10.0F, 12.0F, 34.0F, 0.0F, 50.0F, 0.0F);
        keyArr14[3] = key58;
        ClientSupportKey key59 = k(0.27F, -0.21F, -0.27F, -0.06F, -10.0F, 12.0F, 35.0F, 0.0F, 51.0F, 0.0F);
        keyArr14[4] = key59;
        ClientSupportKey key60 = resolveKey(0.48F);
        keyArr14[5] = key60;
        keyArray15 = keyArr14;
        ClientSupportKey[] keyArr15 = new ClientSupportKey[6];
        ClientSupportKey key61 = resolveKey(0.0F);
        keyArr15[0] = key61;
        ClientSupportKey key62 = k(0.06F, -0.28F, 0.04F, 0.02F, -16.0F, 14.0F, -6.0F, 0.0F, 30.0F, 0.0F);
        keyArr15[1] = key62;
        ClientSupportKey key63 = k(0.13F, -0.06F, -0.04F, -0.16F, 0.0F, 2.0F, 8.0F, 0.0F, -10.0F, 0.0F);
        keyArr15[2] = key63;
        ClientSupportKey key64 = k(0.19F, 0.16F, -0.1F, -0.08F, 14.0F, -12.0F, 14.0F, 0.0F, -14.0F, 0.0F);
        keyArr15[3] = key64;
        ClientSupportKey key65 = k(0.26F, 0.17F, -0.11F, -0.06F, 14.0F, -12.0F, 14.0F, 0.0F, -14.0F, 0.0F);
        keyArr15[4] = key65;
        ClientSupportKey key66 = resolveKey(0.46F);
        keyArr15[5] = key66;
        keyArray16 = keyArr15;
        ClientSupportKey[] keyArr16 = new ClientSupportKey[5];
        ClientSupportKey key67 = resolveKey(0.0F);
        keyArr16[0] = key67;
        ClientSupportKey key68 = k(0.04F, 0.05F, 0.06F, 0.02F, 10.0F, -10.0F, -10.0F, -30.0F, 0.0F, 0.0F);
        keyArr16[1] = key68;
        ClientSupportKey key69 = k(0.1F, -0.28F, -0.06F, -0.1F, -20.0F, 20.0F, 12.0F, 60.0F, 0.0F, 30.0F);
        keyArr16[2] = key69;
        ClientSupportKey key70 = k(0.15F, -0.3F, -0.08F, -0.08F, -22.0F, 22.0F, 13.0F, 70.0F, 0.0F, 30.0F);
        keyArr16[3] = key70;
        ClientSupportKey key71 = resolveKey(0.32F);
        keyArr16[4] = key71;
        keyArray17 = keyArr16;
        ClientSupportKey[] keyArr17 = new ClientSupportKey[5];
        ClientSupportKey key72 = resolveKey(0.0F);
        keyArr17[0] = key72;
        ClientSupportKey key73 = k(0.05F, 0.02F, 0.03F, 0.08F, 6.0F, 0.0F, -8.0F, 0.0F, 0.0F, 0.0F);
        keyArr17[1] = key73;
        ClientSupportKey key74 = k(0.11F, -0.1F, 0.0F, -0.3F, -6.0F, 4.0F, 10.0F, 0.0F, 0.0F, 0.0F);
        keyArr17[2] = key74;
        ClientSupportKey key75 = k(0.16F, -0.1F, 0.0F, -0.28F, -6.0F, 4.0F, 10.0F, 0.0F, 0.0F, 0.0F);
        keyArr17[3] = key75;
        ClientSupportKey key76 = resolveKey(0.34F);
        keyArr17[4] = key76;
        keyArray18 = keyArr17;
        ClientSupportKey[] keyArr18 = new ClientSupportKey[5];
        ClientSupportKey key77 = resolveKey(0.0F);
        keyArr18[0] = key77;
        ClientSupportKey key78 = k(0.05F, 0.03F, -0.02F, 0.1F, 4.0F, -4.0F, -4.0F, 0.0F, 0.0F, 0.0F);
        keyArr18[1] = key78;
        ClientSupportKey key79 = k(0.1F, -0.14F, 0.04F, -0.36F, -8.0F, 6.0F, -6.0F, 20.0F, 0.0F, 0.0F);
        keyArr18[2] = key79;
        ClientSupportKey key80 = k(0.16F, -0.14F, 0.04F, -0.34F, -8.0F, 6.0F, -6.0F, 22.0F, 0.0F, 0.0F);
        keyArr18[3] = key80;
        ClientSupportKey key81 = resolveKey(0.3F);
        keyArr18[4] = key81;
        keyArray19 = keyArr18;
        ClientSupportKey[] keyArr19 = new ClientSupportKey[5];
        ClientSupportKey key82 = resolveKey(0.0F);
        keyArr19[0] = key82;
        ClientSupportKey key83 = k(0.05F, -0.04F, -0.08F, 0.02F, -4.0F, 4.0F, 16.0F, 0.0F, 0.0F, 0.0F);
        keyArr19[1] = key83;
        ClientSupportKey key84 = k(0.11F, -0.14F, 0.16F, -0.12F, -8.0F, 8.0F, -24.0F, -20.0F, 0.0F, 0.0F);
        keyArr19[2] = key84;
        ClientSupportKey key85 = k(0.16F, -0.15F, 0.17F, -0.1F, -8.0F, 8.0F, -25.0F, -20.0F, 0.0F, 0.0F);
        keyArr19[3] = key85;
        ClientSupportKey key86 = resolveKey(0.32F);
        keyArr19[4] = key86;
        keyArray20 = keyArr19;
        ClientSupportKey[] keyArr20 = new ClientSupportKey[6];
        ClientSupportKey key87 = resolveKey(0.0F);
        keyArr20[0] = key87;
        ClientSupportKey key88 = k(0.06F, 0.08F, 0.06F, 0.02F, 10.0F, -10.0F, -8.0F, -30.0F, 0.0F, 0.0F);
        keyArr20[1] = key88;
        ClientSupportKey key89 = k(0.13F, -0.24F, -0.06F, -0.14F, -6.0F, 10.0F, 8.0F, 50.0F, 0.0F, 0.0F);
        keyArr20[2] = key89;
        ClientSupportKey key90 = k(0.19F, -0.52F, -0.14F, -0.06F, -18.0F, 20.0F, 12.0F, 75.0F, 0.0F, 0.0F);
        keyArr20[3] = key90;
        ClientSupportKey key91 = k(0.26F, -0.54F, -0.15F, -0.04F, -19.0F, 21.0F, 13.0F, 76.0F, 0.0F, 0.0F);
        keyArr20[4] = key91;
        ClientSupportKey key92 = resolveKey(0.48F);
        keyArr20[5] = key92;
        keyArray21 = keyArr20;
        ClientSupportKey[] keyArr21 = new ClientSupportKey[6];
        ClientSupportKey key93 = resolveKey(0.0F);
        keyArr21[0] = key93;
        ClientSupportKey key94 = k(0.06F, -0.24F, 0.08F, 0.02F, -10.0F, 18.0F, -8.0F, 30.0F, 0.0F, 0.0F);
        keyArr21[1] = key94;
        ClientSupportKey key95 = k(0.13F, -0.04F, -0.04F, -0.14F, 0.0F, 6.0F, 8.0F, -40.0F, 0.0F, 0.0F);
        keyArr21[2] = key95;
        ClientSupportKey key96 = k(0.19F, 0.15F, -0.13F, -0.06F, 6.0F, -2.0F, 13.0F, -70.0F, 0.0F, 0.0F);
        keyArr21[3] = key96;
        ClientSupportKey key97 = k(0.26F, 0.16F, -0.14F, -0.05F, 6.0F, -2.0F, 14.0F, -71.0F, 0.0F, 0.0F);
        keyArr21[4] = key97;
        ClientSupportKey key98 = resolveKey(0.48F);
        keyArr21[5] = key98;
        keyArray22 = keyArr21;
        ClientSupportKey[] keyArr22 = resolveKey3(keyArray5, 1.05F, 1.2F);
        keyArray23 = keyArr22;
        ClientSupportKey[] keyArr23 = new ClientSupportKey[6];
        ClientSupportKey key99 = resolveKey(0.0F);
        keyArr23[0] = key99;
        ClientSupportKey key100 = k(0.07F, -0.26F, 0.1F, 0.02F, -10.0F, 20.0F, -8.0F, -20.0F, 0.0F, 0.0F);
        keyArr23[1] = key100;
        ClientSupportKey key101 = k(0.15F, -0.06F, -0.02F, -0.14F, 0.0F, 8.0F, 6.0F, -30.0F, 180.0F, 0.0F);
        keyArr23[2] = key101;
        ClientSupportKey key102 = k(0.22F, 0.15F, -0.14F, -0.06F, 6.0F, 2.0F, 14.0F, -35.0F, 360.0F, 0.0F);
        keyArr23[3] = key102;
        ClientSupportKey key103 = k(0.3F, 0.16F, -0.15F, -0.05F, 6.0F, 2.0F, 15.0F, -35.0F, 360.0F, 0.0F);
        keyArr23[4] = key103;
        ClientSupportKey key104 = resolveKey(0.55F);
        keyArr23[5] = key104;
        keyArray24 = keyArr23;
        ClientSupportKey[] keyArr24 = new ClientSupportKey[4];
        ClientSupportKey key105 = k(0.0F, 0.1F, -0.5F, 0.1F, -20.0F, -20.0F, 30.0F, 0.0F, 0.0F, 0.0F);
        keyArr24[0] = key105;
        ClientSupportKey key106 = k(0.18F, 0.02F, 0.12F, 0.0F, -6.0F, -4.0F, 0.0F, 0.0F, -300.0F, 0.0F);
        keyArr24[1] = key106;
        ClientSupportKey key107 = k(0.36F, 0.0F, 0.02F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -360.0F, 0.0F);
        keyArr24[2] = key107;
        ClientSupportKey key108 = resolveKey(0.6F);
        keyArr24[3] = key108;
        keyArray25 = keyArr24;
        ClientSupportKey[] keyArr25 = new ClientSupportKey[3];
        ClientSupportKey key109 = k(0.0F, 0.12F, -0.5F, 0.1F, -25.0F, -20.0F, 35.0F, -360.0F, 0.0F, 0.0F);
        keyArr25[0] = key109;
        ClientSupportKey key110 = k(0.25F, 0.03F, -0.08F, 0.0F, -8.0F, -5.0F, 8.0F, -60.0F, 0.0F, 0.0F);
        keyArr25[1] = key110;
        ClientSupportKey key111 = resolveKey(0.55F);
        keyArr25[2] = key111;
        keyArray26 = keyArr25;
        ClientSupportKey[] keyArr26 = new ClientSupportKey[4];
        ClientSupportKey key112 = k(0.0F, 0.2F, -0.6F, 0.15F, -35.0F, -30.0F, 45.0F, 0.0F, 0.0F, 0.0F);
        keyArr26[0] = key112;
        ClientSupportKey key113 = k(0.3F, 0.05F, -0.12F, 0.02F, -12.0F, -10.0F, 14.0F, -20.0F, 0.0F, 0.0F);
        keyArr26[1] = key113;
        ClientSupportKey key114 = k(0.5F, -0.01F, 0.01F, 0.0F, 2.0F, 2.0F, -3.0F, 4.0F, 0.0F, 0.0F);
        keyArr26[2] = key114;
        ClientSupportKey key115 = resolveKey(0.75F);
        keyArr26[3] = key115;
        keyArray27 = keyArr26;
        ClientSupportKey[] keyArr27 = new ClientSupportKey[4];
        ClientSupportKey key116 = k(0.0F, 0.1F, -0.45F, 0.1F, -20.0F, -18.0F, 28.0F, 0.0F, 180.0F, 0.0F);
        keyArr27[0] = key116;
        ClientSupportKey key117 = k(0.2F, 0.03F, -0.08F, 0.0F, -6.0F, -4.0F, 6.0F, 0.0F, 180.0F, 0.0F);
        keyArr27[1] = key117;
        ClientSupportKey key118 = k(0.27F, 0.02F, -0.05F, 0.0F, -4.0F, -3.0F, 4.0F, 0.0F, -10.0F, 0.0F);
        keyArr27[2] = key118;
        ClientSupportKey key119 = resolveKey(0.5F);
        keyArr27[3] = key119;
        keyArray28 = keyArr27;
        ClientSupportKey[] keyArr28 = new ClientSupportKey[3];
        ClientSupportKey key120 = k(0.0F, 0.08F, -0.5F, 0.1F, -15.0F, -15.0F, 25.0F, 0.0F, 720.0F, 0.0F);
        keyArr28[0] = key120;
        ClientSupportKey key121 = k(0.3F, 0.02F, -0.06F, 0.0F, -4.0F, -3.0F, 5.0F, 0.0F, 120.0F, 0.0F);
        keyArr28[1] = key121;
        ClientSupportKey key122 = resolveKey(0.65F);
        keyArr28[2] = key122;
        keyArray29 = keyArr28;
        ClientSupportKey[] keyArr29 = new ClientSupportKey[8];
        ClientSupportKey key123 = resolveKey(0.0F);
        keyArr29[0] = key123;
        ClientSupportKey key124 = k(0.3F, -0.14F, 0.08F, 0.0F, 14.0F, 12.0F, -4.0F, -50.0F, 0.0F, 0.0F);
        keyArr29[1] = key124;
        ClientSupportKey key125 = k(0.8F, -0.15F, 0.08F, 0.0F, 16.0F, 12.0F, -4.0F, -60.0F, 0.0F, 0.0F);
        keyArr29[2] = key125;
        ClientSupportKey key126 = k(1.0F, -0.12F, 0.06F, 0.0F, 8.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        keyArr29[3] = key126;
        ClientSupportKey key127 = k(1.35F, -0.12F, 0.3F, 0.0F, 8.0F, 8.0F, -10.0F, 0.0F, -360.0F, 0.0F);
        keyArr29[4] = key127;
        ClientSupportKey key128 = k(1.7F, -0.12F, 0.07F, 0.0F, 8.0F, 8.0F, 0.0F, 0.0F, -720.0F, 0.0F);
        keyArr29[5] = key128;
        ClientSupportKey key129 = k(2.1F, -0.13F, 0.08F, 0.0F, 10.0F, 10.0F, -2.0F, 110.0F, -720.0F, 0.0F);
        keyArr29[6] = key129;
        ClientSupportKey key130 = resolveKey(2.7F);
        keyArr29[7] = key130;
        keyArray30 = keyArr29;
        ClientSupportKey[] keyArr30 = new ClientSupportKey[6];
        ClientSupportKey key131 = resolveKey(0.0F);
        keyArr30[0] = key131;
        ClientSupportKey key132 = k(0.3F, -0.14F, 0.08F, 0.0F, 14.0F, 14.0F, -6.0F, -55.0F, 0.0F, 0.0F);
        keyArr30[1] = key132;
        ClientSupportKey key133 = k(0.9F, -0.15F, 0.085F, 0.0F, 16.0F, 15.0F, -6.0F, -66.0F, 0.0F, 0.0F);
        keyArr30[2] = key133;
        ClientSupportKey key134 = k(1.15F, -0.12F, 0.07F, 0.0F, 6.0F, 8.0F, 0.0F, -10.0F, 0.0F, 0.0F);
        keyArr30[3] = key134;
        ClientSupportKey key135 = k(1.95F, -0.12F, 0.07F, 0.0F, 6.0F, 8.0F, 0.0F, -10.0F, -720.0F, 0.0F);
        keyArr30[4] = key135;
        ClientSupportKey key136 = resolveKey(2.45F);
        keyArr30[5] = key136;
        keyArray31 = keyArr30;
        ClientSupportKey[] keyArr31 = new ClientSupportKey[7];
        ClientSupportKey key137 = resolveKey(0.0F);
        keyArr31[0] = key137;
        ClientSupportKey key138 = k(0.3F, -0.12F, 0.06F, 0.0F, 10.0F, 10.0F, -4.0F, 0.0F, 0.0F, 0.0F);
        keyArr31[1] = key138;
        ClientSupportKey key139 = k(0.75F, -0.12F, 0.08F, 0.0F, 10.0F, 10.0F, -4.0F, 0.0F, 360.0F, 0.0F);
        keyArr31[2] = key139;
        ClientSupportKey key140 = k(1.2F, -0.12F, 0.08F, 0.0F, 10.0F, 10.0F, -4.0F, 0.0F, 0.0F, 0.0F);
        keyArr31[3] = key140;
        ClientSupportKey key141 = k(1.6F, -0.15F, 0.09F, 0.0F, 18.0F, 14.0F, -8.0F, -70.0F, 0.0F, 0.0F);
        keyArr31[4] = key141;
        ClientSupportKey key142 = k(2.1F, -0.15F, 0.09F, 0.0F, 18.0F, 14.0F, -8.0F, -78.0F, 0.0F, 0.0F);
        keyArr31[5] = key142;
        ClientSupportKey key143 = resolveKey(2.6F);
        keyArr31[6] = key143;
        keyArray32 = keyArr31;
        ClientSupportKey[] keyArr32 = new ClientSupportKey[7];
        ClientSupportKey key144 = resolveKey(0.0F);
        keyArr32[0] = key144;
        ClientSupportKey key145 = k(0.3F, -0.13F, 0.07F, 0.0F, 14.0F, 12.0F, -4.0F, -55.0F, 0.0F, 0.0F);
        keyArr32[1] = key145;
        ClientSupportKey key146 = k(0.85F, -0.14F, 0.075F, 0.0F, 16.0F, 12.0F, -4.0F, -64.0F, 0.0F, 0.0F);
        keyArr32[2] = key146;
        ClientSupportKey key147 = k(1.05F, -0.12F, 0.05F, 0.0F, 10.0F, 10.0F, 0.0F, -40.0F, 0.0F, 0.0F);
        keyArr32[3] = key147;
        ClientSupportKey key148 = k(1.45F, -0.12F, 0.27F, 0.0F, 10.0F, 10.0F, -6.0F, -40.0F, 380.0F, 0.0F);
        keyArr32[4] = key148;
        ClientSupportKey key149 = k(1.85F, -0.12F, 0.06F, 0.0F, 10.0F, 10.0F, 0.0F, -40.0F, 720.0F, 0.0F);
        keyArr32[5] = key149;
        ClientSupportKey key150 = resolveKey(2.35F);
        keyArr32[6] = key150;
        keyArray33 = keyArr32;
        ClientSupportKey[] keyArr33 = new ClientSupportKey[10];
        ClientSupportKey key151 = resolveKey(0.0F);
        keyArr33[0] = key151;
        ClientSupportKey key152 = k(0.25F, -0.12F, 0.07F, 0.0F, 12.0F, 10.0F, -4.0F, -40.0F, 0.0F, 0.0F);
        keyArr33[1] = key152;
        ClientSupportKey key153 = k(0.45F, -0.12F, 0.07F, 0.0F, 12.0F, 10.0F, -4.0F, -40.0F, 180.0F, 0.0F);
        keyArr33[2] = key153;
        ClientSupportKey key154 = k(0.8F, -0.12F, 0.07F, 0.0F, 12.0F, 10.0F, -4.0F, -40.0F, 180.0F, 0.0F);
        keyArr33[3] = key154;
        ClientSupportKey key155 = k(0.95F, -0.12F, 0.07F, 0.0F, 12.0F, 10.0F, -4.0F, -40.0F, 0.0F, 0.0F);
        keyArr33[4] = key155;
        ClientSupportKey key156 = k(1.3F, -0.12F, 0.07F, 0.0F, 12.0F, 10.0F, -4.0F, -40.0F, 0.0F, 0.0F);
        keyArr33[5] = key156;
        ClientSupportKey key157 = k(1.45F, -0.12F, 0.07F, 0.0F, 12.0F, 10.0F, -4.0F, -40.0F, 180.0F, 0.0F);
        keyArr33[6] = key157;
        ClientSupportKey key158 = k(1.75F, -0.12F, 0.07F, 0.0F, 12.0F, 10.0F, -4.0F, -40.0F, 180.0F, 0.0F);
        keyArr33[7] = key158;
        ClientSupportKey key159 = k(1.9F, -0.12F, 0.07F, 0.0F, 12.0F, 10.0F, -4.0F, -40.0F, 0.0F, 0.0F);
        keyArr33[8] = key159;
        ClientSupportKey key160 = resolveKey(2.3F);
        keyArr33[9] = key160;
        keyArray34 = keyArr33;
        ClientSupportKey[] keyArr34 = new ClientSupportKey[8];
        ClientSupportKey key161 = resolveKey(0.0F);
        keyArr34[0] = key161;
        ClientSupportKey key162 = k(0.3F, -0.12F, 0.08F, 0.0F, 10.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        keyArr34[1] = key162;
        ClientSupportKey key163 = k(0.65F, -0.12F, 0.09F, 0.0F, 10.0F, 10.0F, 0.0F, 180.0F, 0.0F, 180.0F);
        keyArr34[2] = key163;
        ClientSupportKey key164 = k(1.0F, -0.12F, 0.08F, 0.0F, 10.0F, 10.0F, 0.0F, 360.0F, 0.0F, 360.0F);
        keyArr34[3] = key164;
        ClientSupportKey key165 = k(1.5F, -0.12F, 0.13F, 0.0F, 10.0F, 10.0F, -6.0F, 360.0F, 360.0F, 360.0F);
        keyArr34[4] = key165;
        ClientSupportKey key166 = k(1.85F, -0.12F, 0.08F, 0.0F, 10.0F, 10.0F, 0.0F, 540.0F, 360.0F, 540.0F);
        keyArr34[5] = key166;
        ClientSupportKey key167 = k(2.2F, -0.12F, 0.08F, 0.0F, 10.0F, 10.0F, 0.0F, 720.0F, 360.0F, 720.0F);
        keyArr34[6] = key167;
        ClientSupportKey key168 = resolveKey(2.7F);
        keyArr34[7] = key168;
        keyArray35 = keyArr34;
        ClientSupportKey[] keyArr35 = new ClientSupportKey[6];
        ClientSupportKey key169 = resolveKey(0.0F);
        keyArr35[0] = key169;
        ClientSupportKey key170 = k(0.35F, -0.16F, 0.07F, 0.02F, 18.0F, 10.0F, 12.0F, -30.0F, 0.0F, 0.0F);
        keyArr35[1] = key170;
        ClientSupportKey key171 = k(0.9F, -0.16F, 0.08F, 0.02F, 20.0F, 12.0F, 18.0F, -40.0F, 0.0F, 0.0F);
        keyArr35[2] = key171;
        ClientSupportKey key172 = k(1.3F, -0.12F, 0.06F, 0.0F, 6.0F, 6.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        keyArr35[3] = key172;
        ClientSupportKey key173 = k(1.8F, -0.12F, 0.06F, 0.0F, 6.0F, 6.0F, 0.0F, 0.0F, 360.0F, 0.0F);
        keyArr35[4] = key173;
        ClientSupportKey key174 = resolveKey(2.4F);
        keyArr35[5] = key174;
        keyArray36 = keyArr35;
        ClientSupportKey[] keyArr36 = new ClientSupportKey[7];
        ClientSupportKey key175 = resolveKey(0.0F);
        keyArr36[0] = key175;
        ClientSupportKey key176 = k(0.35F, -0.16F, 0.08F, 0.02F, 16.0F, 14.0F, -6.0F, -60.0F, 0.0F, 0.0F);
        keyArr36[1] = key176;
        ClientSupportKey key177 = k(1.0F, -0.17F, 0.09F, 0.02F, 18.0F, 15.0F, -6.0F, -70.0F, 0.0F, 0.0F);
        keyArr36[2] = key177;
        ClientSupportKey key178 = k(1.35F, -0.13F, 0.07F, 0.0F, 6.0F, 6.0F, 10.0F, 0.0F, 180.0F, 0.0F);
        keyArr36[3] = key178;
        ClientSupportKey key179 = k(1.9F, -0.13F, 0.07F, 0.0F, 6.0F, 6.0F, 10.0F, 20.0F, 180.0F, 0.0F);
        keyArr36[4] = key179;
        ClientSupportKey key180 = k(2.3F, -0.12F, 0.06F, 0.0F, 4.0F, 4.0F, 0.0F, 0.0F, 360.0F, 0.0F);
        keyArr36[5] = key180;
        ClientSupportKey key181 = resolveKey(2.8F);
        keyArr36[6] = key181;
        keyArray37 = keyArr36;
        ClientSupportKey[] keyArr37 = new ClientSupportKey[6];
        ClientSupportKey key182 = resolveKey(0.0F);
        keyArr37[0] = key182;
        ClientSupportKey key183 = k(0.45F, -0.18F, 0.09F, 0.03F, 20.0F, 18.0F, -8.0F, -70.0F, 0.0F, 0.0F);
        keyArr37[1] = key183;
        ClientSupportKey key184 = k(1.3F, -0.19F, 0.1F, 0.03F, 22.0F, 19.0F, -8.0F, -80.0F, 0.0F, 0.0F);
        keyArr37[2] = key184;
        ClientSupportKey key185 = k(1.8F, -0.12F, 0.05F, 0.01F, 4.0F, 4.0F, 14.0F, 90.0F, 0.0F, 0.0F);
        keyArr37[3] = key185;
        ClientSupportKey key186 = k(2.5F, -0.12F, 0.05F, 0.01F, 4.0F, 4.0F, 16.0F, 96.0F, 0.0F, 0.0F);
        keyArr37[4] = key186;
        ClientSupportKey key187 = resolveKey(3.1F);
        keyArr37[5] = key187;
        keyArray38 = keyArr37;
        ClientSupportKey[] keyArr38 = new ClientSupportKey[8];
        ClientSupportKey key188 = resolveKey(0.0F);
        keyArr38[0] = key188;
        ClientSupportKey key189 = k(0.3F, -0.12F, 0.07F, 0.0F, 10.0F, 10.0F, -4.0F, -45.0F, 0.0F, 0.0F);
        keyArr38[1] = key189;
        ClientSupportKey key190 = k(0.8F, -0.12F, 0.07F, 0.0F, 10.0F, 10.0F, -4.0F, -55.0F, 0.0F, 0.0F);
        keyArr38[2] = key190;
        ClientSupportKey key191 = k(1.05F, -0.1F, 0.06F, 0.0F, 4.0F, 4.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        keyArr38[3] = key191;
        ClientSupportKey key192 = k(1.55F, -0.1F, 0.06F, 0.0F, 4.0F, 4.0F, 0.0F, 0.0F, 360.0F, 0.0F);
        keyArr38[4] = key192;
        ClientSupportKey key193 = k(1.85F, -0.1F, 0.22F, 0.0F, 4.0F, 4.0F, -8.0F, 0.0F, 540.0F, 0.0F);
        keyArr38[5] = key193;
        ClientSupportKey key194 = k(2.15F, -0.1F, 0.06F, 0.0F, 4.0F, 4.0F, 0.0F, 0.0F, 720.0F, 0.0F);
        keyArr38[6] = key194;
        ClientSupportKey key195 = resolveKey(2.6F);
        keyArr38[7] = key195;
        keyArray39 = keyArr38;
        Entry[] entryArr = new Entry[12];
        ClientSupportPose pose = resolvePose(0.12F, -0.17F, 0.02F, 10.0F, -6.0F, -6.0F, -30.0F, 0.0F);
        ClientSupportKey[] keyArr39 = keyArray29;
        ClientSupportKey[] keyArr40 = keyArray13;
        ClientSupportKey[] keyArr41 = keyArray14;
        ClientSupportKey[] keyArr42 = keyArray31;
        ClientSupportProfile profile = new ClientSupportProfile(pose, keyArr39, keyArr40, keyArr41, keyArr42);
        Entry entry2 = Map.entry("karambit", profile);
        entryArr[0] = entry2;
        ClientSupportPose pose2 = resolvePose(0.13F, -0.16F, 0.02F, 10.0F, -6.0F, -5.0F, -25.0F, 10.0F);
        ClientSupportKey[] keyArr43 = keyArray29;
        ClientSupportKey[] keyArr44 = keyArray15;
        ClientSupportKey[] keyArr45 = keyArray16;
        ClientSupportKey[] keyArr46 = keyArray32;
        ClientSupportProfile profile2 = new ClientSupportProfile(pose2, keyArr43, keyArr44, keyArr45, keyArr46);
        Entry entry3 = Map.entry("talon", profile2);
        entryArr[1] = entry3;
        ClientSupportPose pose3 = resolvePose(0.16F, -0.18F, 0.01F, 14.0F, -10.0F, -6.0F, -25.0F, 6.0F);
        ClientSupportKey[] keyArr47 = keyArray4;
        ClientSupportKey[] keyArr48 = keyArray17;
        ClientSupportKey[] keyArr49 = keyArray18;
        ClientSupportKey[] keyArr50 = keyArray35;
        ClientSupportProfile profile3 = new ClientSupportProfile(pose3, keyArr47, keyArr48, keyArr49, keyArr50);
        Entry entry4 = Map.entry("butterfly", profile3);
        entryArr[2] = entry4;
        ClientSupportPose pose4 = resolvePose(0.16F, -0.16F, 0.02F, 12.0F, -12.0F, -4.0F, -35.0F, 4.0F);
        ClientSupportKey[] keyArr51 = keyArray25;
        ClientSupportKey[] keyArr52 = keyArray5;
        ClientSupportKey[] keyArr53 = keyArray6;
        ClientSupportKey[] keyArr54 = keyArray30;
        ClientSupportProfile profile4 = new ClientSupportProfile(pose4, keyArr51, keyArr52, keyArr53, keyArr54);
        Entry entry5 = Map.entry("bayonet", profile4);
        entryArr[3] = entry5;
        ClientSupportPose pose5 = resolvePose(0.17F, -0.18F, 0.03F, 10.0F, -12.0F, -2.0F, -35.0F, 2.0F);
        ClientSupportKey[] keyArr55 = keyArray26;
        ClientSupportKey[] keyArr56 = keyArray7;
        ClientSupportKey[] keyArr57 = keyArray8;
        ClientSupportKey[] keyArr58 = resolveKey2(0.09F, 112.0F, 18.0F);
        ClientSupportProfile profile5 = new ClientSupportProfile(pose5, keyArr55, keyArr56, keyArr57, keyArr58);
        Entry entry6 = Map.entry("m9", profile5);
        entryArr[4] = entry6;
        ClientSupportPose pose6 = resolvePose(0.16F, -0.16F, 0.02F, 12.0F, -10.0F, -4.0F, -30.0F, 4.0F);
        ClientSupportKey[] keyArr59 = keyArray3;
        ClientSupportKey[] keyArr60 = keyArray9;
        ClientSupportKey[] keyArr61 = keyArray10;
        ClientSupportKey[] keyArr62 = keyArray33;
        ClientSupportProfile profile6 = new ClientSupportProfile(pose6, keyArr59, keyArr60, keyArr61, keyArr62);
        Entry entry7 = Map.entry("flip", profile6);
        entryArr[5] = entry7;
        ClientSupportPose pose7 = resolvePose(0.16F, -0.17F, 0.02F, 10.0F, -10.0F, -3.0F, -20.0F, 2.0F);
        ClientSupportKey[] keyArr63 = keyArray26;
        ClientSupportKey[] keyArr64 = keyArray21;
        ClientSupportKey[] keyArr65 = keyArray22;
        ClientSupportKey[] keyArr66 = keyArray36;
        ClientSupportProfile profile7 = new ClientSupportProfile(pose7, keyArr63, keyArr64, keyArr65, keyArr66);
        Entry entry8 = Map.entry("gut", profile7);
        entryArr[6] = entry8;
        ClientSupportPose pose8 = resolvePose(0.17F, -0.17F, 0.03F, 12.0F, -14.0F, -4.0F, -40.0F, 6.0F);
        ClientSupportKey[] keyArr67 = keyArray27;
        ClientSupportKey[] keyArr68 = keyArray11;
        ClientSupportKey[] keyArr69 = keyArray12;
        ClientSupportKey[] keyArr70 = keyArray37;
        ClientSupportProfile profile8 = new ClientSupportProfile(pose8, keyArr67, keyArr68, keyArr69, keyArr70);
        Entry entry9 = Map.entry("huntsman", profile8);
        entryArr[7] = entry9;
        ClientSupportPose pose9 = resolvePose(0.16F, -0.16F, 0.02F, 12.0F, -10.0F, -4.0F, -30.0F, 4.0F);
        ClientSupportKey[] keyArr71 = keyArray3;
        ClientSupportKey[] keyArr72 = keyArray23;
        ClientSupportKey[] keyArr73 = keyArray24;
        ClientSupportKey[] keyArr74 = keyArray34;
        ClientSupportProfile profile9 = new ClientSupportProfile(pose9, keyArr71, keyArr72, keyArr73, keyArr74);
        Entry entry10 = Map.entry("falchion", profile9);
        entryArr[8] = entry10;
        ClientSupportPose pose10 = resolvePose(0.18F, -0.2F, 0.04F, 10.0F, -12.0F, -2.0F, -40.0F, 2.0F);
        ClientSupportKey[] keyArr75 = keyArray27;
        ClientSupportKey[] keyArr76 = keyArray11;
        ClientSupportKey[] keyArr77 = keyArray12;
        ClientSupportKey[] keyArr78 = keyArray38;
        ClientSupportProfile profile10 = new ClientSupportProfile(pose10, keyArr75, keyArr76, keyArr77, keyArr78);
        Entry entry11 = Map.entry("bowie", profile10);
        entryArr[9] = entry11;
        ClientSupportPose pose11 = resolvePose(0.15F, -0.15F, 0.02F, 14.0F, -16.0F, -6.0F, -30.0F, 10.0F);
        ClientSupportKey[] keyArr79 = keyArray28;
        ClientSupportKey[] keyArr80 = keyArray19;
        ClientSupportKey[] keyArr81 = keyArray20;
        ClientSupportKey[] keyArr82 = keyArray34;
        ClientSupportProfile profile11 = new ClientSupportProfile(pose11, keyArr79, keyArr80, keyArr81, keyArr82);
        Entry entry12 = Map.entry("stiletto", profile11);
        entryArr[10] = entry12;
        ClientSupportPose pose12 = resolvePose(0.16F, -0.16F, 0.02F, 12.0F, -10.0F, -4.0F, -30.0F, 2.0F);
        ClientSupportKey[] keyArr83 = keyArray2;
        ClientSupportKey[] keyArr84 = keyArray9;
        ClientSupportKey[] keyArr85 = keyArray10;
        ClientSupportKey[] keyArr86 = keyArray39;
        ClientSupportProfile profile12 = new ClientSupportProfile(pose12, keyArr83, keyArr84, keyArr85, keyArr86);
        Entry entry13 = Map.entry("skeleton", profile12);
        entryArr[11] = entry13;
        Map map = Map.ofEntries(entryArr);
        table56 = map;
        ClientSupportPose pose13 = resolvePose(0.16F, -0.16F, 0.02F, 12.0F, -12.0F, -4.0F, -35.0F, 4.0F);
        ClientSupportKey[] keyArr87 = keyArray;
        ClientSupportKey[] keyArr88 = keyArray5;
        ClientSupportKey[] keyArr89 = keyArray6;
        ClientSupportKey[] keyArr90 = resolveKey2(0.09F, 112.0F, 18.0F);
        ClientSupportProfile profile13 = new ClientSupportProfile(pose13, keyArr87, keyArr88, keyArr89, keyArr90);
        profile1 = profile13;
    }
}
