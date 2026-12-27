package ru.veylance.client.util;
import ru.veylance.client.cosmetic.CosmeticMesh;
import ru.veylance.client.cosmetic.CosmeticModel;
import ru.veylance.client.cosmetic.CosmeticPoseInputs;

import com.mojang.blaze3d.platform.NativeImage;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

public final class WatchCosmetics {
    private static final CosmeticModel.Anchor WRIST_ANCHOR;
    private static final float ratio761 = (float) (Math.PI * 2);
    private static final float ratio762 = -7.0F;
    private static final float ratio763 = -3.3F;
    private static final float ratio764 = 1.36F;
    private static final float ratio765 = 1.45F;
    private static final float ratio766 = 1.03F;
    private static final float ratio767 = 0.56F;
    private static final float ratio768 = 0.735F;
    private static final float ratio769 = 2.4F;
    private static final float ratio770 = 0.7F;
    private static final float ratio771 = -2.3F;
    private static final float ratio772 = 0.66F;
    private static final float ratio773 = -0.1F;
    private static final float ratio774 = 3.4F;
    private static final float ratio775 = 4.4995575F;
    private static final float ratio776 = 17.99823F;
    private static final float ratio777 = 1.0F;
    private static final int count350 = -1247516;
    private static final int count351 = -15263716;
    private static final int count352 = -920848;
    private static final int count353 = -1446673;
    private static final int[][] BOX_FACE_INDICES;

    private WatchCosmetics() {
    }

    private static WatchCosmetics.Look lookForId(String id) {
        WatchCosmetics.Look look = new WatchCosmetics.Look(id);
        switch (id) {
            case "watch_diver":
                break;
            case "watch_emerald":
                look.count336 = -15836101;
                look.count338 = -16036559;
                look.count340 = -1446673;
                break;
            case "watch_ocean":
                look.count336 = -15583878;
                look.count338 = -15582586;
                look.count340 = -34274;
                look.count347 = -34274;
                look.band = WatchCosmetics.Band.RUBBER;
                look.count348 = -15457206;
                break;
            case "watch_chronograph":
                look.bezel = WatchCosmetics.Bezel.TACHYMETER;
                look.chronograph = true;
                look.showDate = false;
                look.count338 = -920848;
                look.count339 = -15263716;
                look.count343 = -14408148;
                look.hands = WatchCosmetics.Hands.BATON;
                look.count345 = -14408148;
                look.count346 = -723466;
                look.count347 = -3132372;
                look.band = WatchCosmetics.Band.LEATHER;
                break;
            case "watch_gold":
                look.bezel = WatchCosmetics.Bezel.FLUTED;
                look.count332 = -2052032;
                look.count333 = -5722;
                look.count334 = -5735902;
                look.count335 = -10599664;
                look.count338 = -1849730;
                look.count339 = -11651316;
                look.count343 = -9548782;
                look.hands = WatchCosmetics.Hands.DAUPHINE;
                look.count345 = -9548782;
                look.count347 = -9548782;
                look.ratio758 = 0.3F;
                look.ratio759 = 0.36F;
                break;
            default:
                return null;
        }

        return look;
    }

    public static CosmeticModel diver() {
        return createModel(lookForId("watch_diver"));
    }

    public static CosmeticModel emerald() {
        return createModel(lookForId("watch_emerald"));
    }

    public static CosmeticModel ocean() {
        return createModel(lookForId("watch_ocean"));
    }

    public static CosmeticModel chronograph() {
        return createModel(lookForId("watch_chronograph"));
    }

    public static CosmeticModel gold() {
        return createModel(lookForId("watch_gold"));
    }

    private static CosmeticModel createModel(WatchCosmetics.Look look) {
        CosmeticModel cosmeticModel = new CosmeticModel();
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        cosmeticMesh.translate(-3.3F, -7.0F, 0.0F).rotateZDegrees(90.0F);
        buildHead(cosmeticMesh, look);
        cosmeticModel.addPosedPart(WRIST_ANCHOR, cosmeticMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { WatchCosmetics.writeValue863(_p0, _p1, _p2); })));
        CosmeticMesh cosmeticMesh2 = new CosmeticMesh();
        cosmeticMesh2.translate(-3.3F, -7.0F, 0.0F).rotateZDegrees(90.0F);
        buildBand(cosmeticMesh2, look, 17.99823F);
        cosmeticModel.addPosedPart(WRIST_ANCHOR, cosmeticMesh2, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { WatchCosmetics.writeValue864(_p0, _p1, _p2); })));
        CosmeticMesh cosmeticMesh3 = new CosmeticMesh();
        CosmeticMesh cosmeticMesh4 = new CosmeticMesh();
        CosmeticMesh cosmeticMesh5 = new CosmeticMesh();
        hand(cosmeticMesh3, look, 0);
        hand(cosmeticMesh4, look, 1);
        hand(cosmeticMesh5, look, 2);
        cosmeticModel.addPosedPart(WRIST_ANCHOR, cosmeticMesh3, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { WatchCosmetics.writeValue865(_p0, _p1, _p2); })));
        cosmeticModel.addPosedPart(WRIST_ANCHOR, cosmeticMesh4, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { WatchCosmetics.writeValue866(_p0, _p1, _p2); })));
        cosmeticModel.addPosedPart(WRIST_ANCHOR, cosmeticMesh5, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { WatchCosmetics.writeValue867(_p0, _p1, _p2); })));
        return cosmeticModel;
    }

    private static void applyWristPose(Matrix4f transform, CosmeticPoseInputs inputs, float turns) {
        transform.translate(-3.3F + (inputs.slimModel ? 1 : 0), -7.0F, 0.0F).rotateZ((float) (Math.PI / 2)).rotateY(-turns * (float) (Math.PI * 2));
    }

    public static CosmeticMesh icon(String id) {
        WatchCosmetics.Look obj = lookForId(id);
        if (obj == null) {
            return null;
        }

        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        cosmeticMesh.rotateXDegrees(90.0F);
        buildHead(cosmeticMesh, obj);
        buildBand(cosmeticMesh, obj, 2.6F);
        float[] floats = new float[]{0.84444445F, 0.14333335F, 0.6166667F};

        for (int i = 0; i < 3; i++) {
            cosmeticMesh.push().rotateYDegrees(-floats[i] * 360.0F);
            hand(cosmeticMesh, obj, i);
            cosmeticMesh.pop();
        }

        return cosmeticMesh;
    }

    private static void buildHead(CosmeticMesh mesh, WatchCosmetics.Look look) {
        int obj = look.count332;
        int i = look.count333;
        int i2 = look.count334;
        ring(mesh, 0.0F, 0.0F, 1.2F, 0.0F, 48, false, makeTone(i2));
        ring(mesh, 1.2F, 0.0F, 1.36F, 0.1F, 48, false, makeTone2(i));
        ring(mesh, 1.36F, 0.1F, 1.36F, 0.4F, 48, false, makeTone3(obj));
        ring(mesh, 1.36F, 0.4F, 1.3F, 0.47F, 48, false, makeTone4(i));
        ring(mesh, 1.3F, 0.47F, 1.45F, 0.47F, 48, false, makeTone5(i2));
        float f;
        if (look.bezel == WatchCosmetics.Bezel.FLUTED) {
            ring(mesh, 1.45F, 0.47F, 1.45F, 0.55F, 48, false, makeTone6(obj));
            ring(mesh, 1.45F, 0.55F, 1.12F, 0.735F, 72, true, makeTone7(i, i2));
            f = 1.12F;
        } else {
            boolean obj2 = look.bezel == WatchCosmetics.Bezel.DIVER;
            ring(mesh, 1.45F, 0.47F, 1.45F, 0.67F, 72, obj2, makeTone8(obj2, obj, i, i2));
            ring(mesh, 1.45F, 0.67F, 1.39F, 0.72F, 48, false, makeTone9(i));
            process115(mesh, look.dialTexture, 1.39F, 0.72F, 1.09F, 0.735F, 48);
            f = 1.09F;
        }

        ring(mesh, f, 0.735F, 1.03F, 0.735F, 48, false, makeTone10(i));
        ring(mesh, 1.03F, 0.735F, 1.03F, 0.56F, 48, false, makeTone11(obj));
        process115(mesh, look.dialTexture, 1.03F, 0.56F, 0.0F, 0.56F, 48);
        if (look.bezel == WatchCosmetics.Bezel.DIVER) {
            disc(mesh, 0.0F, -1.245F, 0.07F, 0.735F, 0.755F, 12, i, i2);
            disc(mesh, 0.0F, -1.245F, 0.045F, 0.755F, 0.765F, 12, -1247516, -1247516);
        }

        float obj3 = 0.60300004F;
        int i3 = CosmeticMesh.multiplyRgb(look.count344, 0.7F);

        for (int i4 = 0; i4 < 12; i4++) {
            float obj4 = i4 / 12.0F;
            boolean flag = i4 % 3 == 0;
            if (!look.chronograph || !flag || i4 == 0) {
                if (look.showDate && i4 == 3) {
                    buildDateFrame(mesh, look);
                } else if (look.bezel != WatchCosmetics.Bezel.DIVER) {
                    int obj5 = CosmeticMesh.multiplyRgb(look.count343, 0.7F);
                    if (i4 == 0) {
                        process114(mesh, -0.065F, 0.0F, 0.0F, 0.62F, 0.94F, 0.04F, 0.04F, 0.56F, 0.595F, look.count343, obj5);
                        process114(mesh, 0.065F, 0.0F, 0.0F, 0.62F, 0.94F, 0.04F, 0.04F, 0.56F, 0.595F, look.count343, obj5);
                    } else {
                        process114(mesh, 0.0F, 0.0F, obj4, flag ? 0.62F : 0.68F, 0.94F, 0.04F, 0.04F, 0.56F, 0.595F, look.count343, obj5);
                    }
                } else if (i4 == 0) {
                    process114(mesh, 0.0F, 0.0F, 0.0F, 0.58F, 0.95F, 0.02F, 0.175F, 0.56F, 0.595F, look.count344, i3);
                    process114(mesh, 0.0F, 0.0F, 0.0F, 0.67F, 0.915F, 0.035F, 0.12F, 0.595F, obj3, look.count343, look.count343);
                } else if (flag) {
                    process114(mesh, 0.0F, 0.0F, obj4, 0.6F, 0.95F, 0.085F, 0.085F, 0.56F, 0.595F, look.count344, i3);
                    process114(mesh, 0.0F, 0.0F, obj4, 0.635F, 0.915F, 0.052F, 0.052F, 0.595F, obj3, look.count343, look.count343);
                } else {
                    disc(mesh, sin(obj4 * (float) (Math.PI * 2)) * 0.8F, -cos(obj4 * (float) (Math.PI * 2)) * 0.8F, 0.112F, 0.56F, 0.595F, 14, look.count344, i3);
                    disc(
                        mesh, sin(obj4 * (float) (Math.PI * 2)) * 0.8F, -cos(obj4 * (float) (Math.PI * 2)) * 0.8F, 0.078F, 0.595F, obj3, 14, look.count343, look.count343
                    );
                }
            }
        }

        if (look.chronograph) {
            for (int i5 = 3; i5 <= 9; i5 += 3) {
                float obj6 = sin(i5 / 12.0F * (float) (Math.PI * 2)) * 0.5F;
                float f4 = -cos(i5 / 12.0F * (float) (Math.PI * 2)) * 0.5F;
                mesh.push().translate(obj6, 0.0F, f4);
                ring(mesh, 0.29F, 0.56F, 0.29F, 0.58F, 24, false, makeTone12(i2));
                ring(mesh, 0.29F, 0.58F, 0.262F, 0.58F, 24, false, makeTone13(i));
                ring(mesh, 0.262F, 0.58F, 0.262F, 0.56F, 24, false, makeTone14(i2));
                mesh.pop();
                process114(mesh, obj6, f4, i5 == 9 ? 0.62F : 0.0F, -0.05F, 0.2F, 0.016F, 0.01F, 0.58F, 0.59F, -1446673, CosmeticMesh.multiplyRgb(-1446673, 0.7F));
                disc(mesh, obj6, f4, 0.035F, 0.56F, 0.6F, 8, i, i2);
            }

            for (int i6 = -1; i6 <= 1; i6 += 2) {
                mesh.push().rotateYDegrees(i6 * 30).translate(1.32F, 0.25F, 0.0F).rotateZDegrees(-90.0F);
                ring(mesh, 0.14F, 0.0F, 0.14F, 0.1F, 12, false, makeTone15(obj));
                ring(mesh, 0.14F, 0.1F, 0.1F, 0.1F, 12, false, makeTone16(i2));
                ring(mesh, 0.1F, 0.1F, 0.1F, 0.27F, 12, false, makeTone17(i));
                ring(mesh, 0.1F, 0.27F, 0.0F, 0.27F, 12, false, makeTone18(obj));
                mesh.pop();
            }
        }

        mesh.push().translate(1.32F, 0.25F, 0.0F).rotateZDegrees(-90.0F);
        ring(mesh, 0.17F, 0.0F, 0.17F, 0.28F, 16, true, makeTone19(i, i2));
        ring(mesh, 0.17F, 0.28F, 0.12F, 0.32F, 16, false, makeTone20(i));
        ring(mesh, 0.12F, 0.32F, 0.0F, 0.32F, 16, false, makeTone21(obj));
        mesh.pop();
        if (look.bezel == WatchCosmetics.Bezel.DIVER) {
            for (int i7 = -1; i7 <= 1; i7 += 2) {
                process116(
                    mesh,
                    new float[]{
                        1.2F,
                        0.1F,
                        i7 * 0.2F,
                        1.2F,
                        0.1F,
                        i7 * 0.47F,
                        1.5F,
                        0.14F,
                        i7 * 0.4F,
                        1.5F,
                        0.14F,
                        i7 * 0.22F,
                        1.2F,
                        0.4F,
                        i7 * 0.2F,
                        1.2F,
                        0.4F,
                        i7 * 0.47F,
                        1.5F,
                        0.36F,
                        i7 * 0.4F,
                        1.5F,
                        0.36F,
                        i7 * 0.22F
                    },
                    i2,
                    obj,
                    0,
                    i,
                    i,
                    i2
                );
            }
        }

        for (int i8 = -1; i8 <= 1; i8 += 2) {
            for (int i9 = -1; i9 <= 1; i9 += 2) {
                float obj7 = i8 * 0.7F;
                float f5 = i8 * 1.03F;
                float f2 = i8 * 0.98F;
                float f3 = i8 * 0.9F;
                process116(
                    mesh,
                    new float[]{
                        obj7,
                        0.0F,
                        i9 * 0.8F,
                        f5,
                        0.0F,
                        i9 * 0.8F,
                        f2,
                        0.0F,
                        i9 * 1.36F,
                        obj7,
                        0.0F,
                        i9 * 1.36F,
                        obj7,
                        0.45F,
                        i9 * 0.8F,
                        f5,
                        0.45F,
                        i9 * 0.8F,
                        f2,
                        0.42F,
                        i9 * 1.36F,
                        obj7,
                        0.42F,
                        i9 * 1.36F
                    },
                    0,
                    obj,
                    0,
                    i,
                    0,
                    i2
                );
                process116(
                    mesh,
                    new float[]{
                        obj7,
                        0.0F,
                        i9 * 1.36F,
                        f2,
                        0.0F,
                        i9 * 1.36F,
                        f3,
                        0.0F,
                        i9 * 1.7F,
                        obj7,
                        0.0F,
                        i9 * 1.7F,
                        obj7,
                        0.42F,
                        i9 * 1.36F,
                        f2,
                        0.42F,
                        i9 * 1.36F,
                        f3,
                        0.2F,
                        i9 * 1.7F,
                        obj7,
                        0.2F,
                        i9 * 1.7F
                    },
                    0,
                    obj,
                    0,
                    i,
                    i,
                    i2
                );
            }
        }

        disc(mesh, 0.0F, 0.0F, 0.085F, 0.56F, 0.71500003F, 12, i, i2);
    }

    private static void buildDateFrame(CosmeticMesh mesh, WatchCosmetics.Look look) {
        int obj = CosmeticMesh.multiplyRgb(look.count344, 0.7F);
        box(mesh, 0.522F, 0.878F, -0.143F, -0.115F, 0.56F, 0.59F, look.count344, obj);
        box(mesh, 0.522F, 0.878F, 0.115F, 0.143F, 0.56F, 0.59F, look.count344, obj);
        box(mesh, 0.522F, 0.55F, -0.115F, 0.115F, 0.56F, 0.59F, look.count344, obj);
        box(mesh, 0.85F, 0.878F, -0.115F, 0.115F, 0.56F, 0.59F, look.count344, obj);
    }

    private static void hand(CosmeticMesh mesh, WatchCosmetics.Look look, int handIndex) {
        int obj = CosmeticMesh.multiplyRgb(look.count345, 0.7F);
        int i = look.count346;
        float f = 0.61F + handIndex * 0.035F;
        float f2 = f + 0.02F;
        float f3 = f2 + 0.007F;
        if (handIndex == 2) {
            int obj4 = CosmeticMesh.multiplyRgb(look.count347, 0.7F);
            process114(mesh, 0.0F, 0.0F, 0.0F, -0.3F, 0.93F, 0.018F, 0.012F, f, f + 0.012F, look.count347, obj4);
            process114(mesh, 0.0F, 0.0F, 0.0F, -0.3F, -0.12F, 0.04F, 0.04F, f, f + 0.012F, look.count347, obj4);
            if (look.hands == WatchCosmetics.Hands.SWORD) {
                disc(mesh, 0.0F, -0.62F, 0.06F, f, f + 0.014F, 12, look.count347, obj4);
                disc(mesh, 0.0F, -0.62F, 0.036F, f + 0.014F, f + 0.02F, 10, i, i);
            }

            disc(mesh, 0.0F, 0.0F, 0.05F, f, f + 0.02F, 10, look.count347, obj4);
        } else {
            boolean obj2 = handIndex == 0;
            switch (look.hands) {
                case SWORD:
                    float obj6 = obj2 ? 0.52F : 0.82F;
                    float f7 = obj2 ? 0.078F : 0.06F;
                    float f5 = obj2 ? 0.064F : 0.046F;
                    process114(mesh, 0.0F, 0.0F, 0.0F, -0.15F, obj6, f7, f5, f, f2, look.count345, obj);
                    process114(mesh, 0.0F, 0.0F, 0.0F, obj6, obj6 + 0.13F, f5, 0.0F, f, f2, look.count345, obj);
                    process114(mesh, 0.0F, 0.0F, 0.0F, 0.17F, obj6 - 0.02F, f7 * 0.58F, f5 * 0.58F, f2, f3, i, i);
                    break;
                case BATON:
                    float obj5 = obj2 ? 0.56F : 0.9F;
                    float f6 = obj2 ? 0.07F : 0.052F;
                    process114(mesh, 0.0F, 0.0F, 0.0F, -0.15F, obj5, f6, f6 * 0.85F, f, f2, look.count345, obj);
                    process114(mesh, 0.0F, 0.0F, 0.0F, 0.2F, obj5 - 0.04F, f6 * 0.5F, f6 * 0.42F, f2, f3, i, i);
                    break;
                case DAUPHINE:
                    float obj3 = obj2 ? 0.58F : 0.9F;
                    float f4 = obj2 ? 0.085F : 0.065F;
                    process114(mesh, 0.0F, 0.0F, 0.0F, -0.12F, 0.16F, f4 * 0.45F, f4, f, f2, look.count345, obj);
                    process114(mesh, 0.0F, 0.0F, 0.0F, 0.16F, obj3, f4, 0.0F, f, f2, look.count345, obj);
            }
        }
    }

    private static void buildBand(CosmeticMesh mesh, WatchCosmetics.Look look, float visibleLength) {
        if (look.band == WatchCosmetics.Band.BRACELET) {
            buildBracelet(mesh, look, visibleLength);
        } else {
            buildStrap(mesh, look, visibleLength);
        }
    }

    private static boolean isBandEnd(float position, float endLength) {
        return Math.min(position, 17.99823F - position) <= endLength;
    }

    private static void buildBracelet(CosmeticMesh mesh, WatchCosmetics.Look look, float visibleLength) {
        float obj = look.ratio758;

        for (int i = 0; i < 2; i++) {
            float obj2 = i == 0 ? 1.0F : 16.99823F;
            float f = i == 0 ? 1.5F : 16.49823F;
            block(mesh, obj2, f, -0.66F, 0.66F, -0.66F, 0.66F, -0.1F, 0.31F, 0.125F, look.count332, look.count334, look.count335);
        }

        float obj5 = 16.49823F;
        int i4 = Math.round((obj5 - 1.5F) / look.ratio759);
        int i2 = i4 / 2 - 2;
        int i3 = i4 / 2 + 2;
        float f2 = (obj5 - 1.5F) / i4;

        for (float f3 = 1.5F; f3 < obj5 - 0.01F; f3 += 0.25F) {
            if (isBandEnd(f3, visibleLength)) {
                block(mesh, f3, Math.min(f3 + 0.25F, obj5), -0.61F, 0.61F, -0.1F, 0.03F, look.count335, look.count335, 0);
            }
        }

        for (int i5 = 0; i5 < i4; i5++) {
            float obj3 = 1.5F + i5 * f2;
            if (isBandEnd(obj3 + f2 / 2.0F, visibleLength)) {
                if (i5 < i2 || i5 >= i3) {
                    block(mesh, obj3 + 0.03F, obj3 + f2 - 0.03F, -0.66F, -obj - 0.02F, -0.1F, 0.11F, look.count332, look.count334, look.count335);
                    block(mesh, obj3 + 0.03F, obj3 + f2 - 0.03F, obj + 0.02F, 0.66F, -0.1F, 0.11F, look.count332, look.count334, look.count335);
                }

                float obj4 = Math.max(1.5F, obj3 - f2 / 2.0F) + 0.03F;
                float f4 = obj3 + f2 / 2.0F - 0.03F;
                if (i5 <= i2 || i5 >= i3) {
                    block(mesh, obj4, f4, -obj, obj, -0.1F, 0.125F, look.count333, look.count334, look.count335);
                }
            }
        }

        if (isBandEnd(obj5 - f2 / 2.0F, visibleLength)) {
            block(mesh, obj5 - f2 / 2.0F + 0.03F, obj5, -obj, obj, -0.1F, 0.125F, look.count333, look.count334, look.count335);
        }

        if (visibleLength >= 8.999115F) {
            float obj6 = 1.5F + i2 * f2;
            float f5 = 1.5F + i3 * f2;
            float f6 = (obj6 + f5) / 2.0F;
            block(mesh, obj6 + 0.03F, f5 - 0.03F, -0.66F, -obj - 0.02F, -0.1F, 0.125F, look.count333, look.count332, look.count335);
            block(mesh, obj6 + 0.03F, f5 - 0.03F, obj + 0.02F, 0.66F, -0.1F, 0.125F, look.count333, look.count332, look.count335);
            block(mesh, obj6 + f2 / 2.0F + 0.03F, f5 - f2 / 2.0F - 0.03F, -obj, obj, -0.1F, 0.125F, look.count333, look.count332, look.count335);
            block(mesh, f6 - 0.2F, f6 + 0.2F, -obj, obj, 0.125F, 0.17F, look.count332, look.count334, look.count334);
        }
    }

    private static void buildStrap(CosmeticMesh mesh, WatchCosmetics.Look look, float visibleLength) {
        boolean obj = look.band == WatchCosmetics.Band.RUBBER;
        float f = 16.99823F;
        int i = CosmeticMesh.multiplyRgb(look.count348, 0.68F);
        int i2 = Math.round((f - 1.0F) / 0.2F);
        float f2 = (f - 1.0F) / i2;

        for (int i3 = 0; i3 < i2; i3++) {
            float obj2 = 1.0F + i3 * f2;
            float f3 = obj2 + f2;
            if (isBandEnd((obj2 + f3) / 2.0F, visibleLength)) {
                float obj3 = strapHalfWidth(obj2, obj);
                float f4 = strapHalfWidth(f3, obj);
                block(mesh, obj2, f3, -obj3, obj3, -f4, f4, -0.1F, thick(obj2, obj), thick(f3, obj), look.count348, i, 0);
            }
        }

        if (obj) {
            int obj4 = CosmeticMesh.mix(look.count348, -1, 0.14F);

            for (int i4 = 0; i4 < 2; i4++) {
                for (int i6 = 0; i6 < 8; i6++) {
                    float obj9 = i4 == 0 ? 1.25F + i6 * 0.3F : f - 0.4F - i6 * 0.3F;
                    float f10 = strapHalfWidth(obj9, true);
                    float f5 = thick(obj9, true);
                    if (isBandEnd(obj9, visibleLength)) {
                        block(mesh, obj9, obj9 + 0.15F, -f10, f10, f5 - 0.01F, f5 + 0.06F, obj4, look.count348, i);
                    }
                }
            }
        } else {
            int obj5 = CosmeticMesh.multiplyRgb(look.count349, 0.8F);

            for (float f6 = 1.34F; f6 < f - 0.45F; f6 += 0.27F) {
                if (isBandEnd(f6, visibleLength) && !(Math.abs(f6 + 0.08F - 8.999115F) < 0.5F)) {
                    float obj7 = strapHalfWidth(f6, false) - 0.1F;
                    float f8 = thick(f6, false) - 0.005F;
                    block(mesh, f6, f6 + 0.16F, -obj7 - 0.022F, -obj7 + 0.022F, f8, f8 + 0.025F, look.count349, obj5, obj5);
                    block(mesh, f6, f6 + 0.16F, obj7 - 0.022F, obj7 + 0.022F, f8, f8 + 0.025F, look.count349, obj5, obj5);
                }
            }

            for (int i5 = 0; i5 < 2; i5++) {
                float obj8 = i5 == 0 ? 1.2F : f - 0.245F;
                float f9 = strapHalfWidth(obj8, false) - 0.1F;
                float f11 = thick(obj8, false) - 0.005F;
                if (isBandEnd(obj8, visibleLength)) {
                    block(mesh, obj8, obj8 + 0.045F, -f9, f9, f11, f11 + 0.025F, look.count349, obj5, obj5);
                }
            }
        }

        if (!(visibleLength < 8.999115F)) {
            float obj6 = strapHalfWidth(8.999115F, obj);
            float f7 = thick(8.999115F, obj);

            for (int i7 = -1; i7 <= 1; i7 += 2) {
                block(mesh, 8.579115F, 9.419115F, i7 * (obj6 + 0.04F), i7 * (obj6 + 0.17F), -0.1F, f7 + 0.11F, look.count333, look.count332, look.count332);
            }

            block(mesh, 8.579115F, 8.699115F, -obj6 - 0.04F, obj6 + 0.04F, f7, f7 + 0.11F, look.count333, look.count332, look.count332);
            block(mesh, 9.299115F, 9.419115F, -obj6 - 0.04F, obj6 + 0.04F, f7, f7 + 0.11F, look.count333, look.count332, look.count332);
            block(mesh, 8.639115F, 9.399115F, -0.06F, 0.06F, f7, f7 + 0.14F, look.count333, look.count334, look.count334);

            for (int i8 = 0; i8 < 4; i8++) {
                float obj10 = 8.249115F - i8 * 0.38F;
                block(mesh, obj10, obj10 + 0.09F, -0.05F, 0.05F, f7 - 0.01F, f7 + 0.012F, -16448250, -16448250, -16448250);
            }

            block(mesh, 9.749115F, 9.929115F, -obj6 - 0.03F, obj6 + 0.03F, -0.1F, f7 + 0.05F, CosmeticMesh.multiplyRgb(look.count348, 0.85F), i, i);
        }
    }

    private static float bandDistanceFromLug(float position) {
        return Math.min(position, 17.99823F - position) - 1.0F;
    }

    private static float strapHalfWidth(float position, boolean rubber) {
        return 0.66F - (rubber ? 0.06F : 0.1F) * Math.min(1.0F, bandDistanceFromLug(position) / 4.0F);
    }

    private static float thick(float position, boolean rubber) {
        return rubber ? 0.12F : 0.09F + 0.12F * Math.max(0.0F, 1.0F - bandDistanceFromLug(position) / 1.6F);
    }

    private static void bandPoint(float position, float offset, float[] result) {
        float obj = ((position + 1.7F) % 17.99823F + 17.99823F) % 17.99823F;
        int i = Math.min(3, (int)(obj / 4.4995575F));
        float f = obj - i * 4.4995575F;
        float f2 = (float) (Math.PI / 2) * (1 - i);
        float f3 = cos(f2);
        float f4 = sin(f2);
        float f5 = -f3;
        float f6 = f3;
        float f7 = f4;
        float f8;
        float f9;
        if (f <= 3.4F) {
            f8 = f3 * 2.4F + f4 * (f - 1.7F);
            f9 = f4 * 2.4F + f5 * (f - 1.7F);
        } else {
            float obj2 = f2 - (f - 3.4F) / 0.7F;
            f6 = cos(obj2);
            f7 = sin(obj2);
            f8 = (f3 + f4) * 1.7F + f6 * 0.7F;
            f9 = (f4 + f5) * 1.7F + f7 * 0.7F;
        }

        result[0] = -2.3F + f9 + f7 * offset;
        result[1] = f8 + f6 * offset;
    }

    private static void block(CosmeticMesh cosmeticMesh, float f, float f2, float f3, float f4, float f5, float f6, int i, int i2, int i3) {
        block(cosmeticMesh, f, f2, f3, f4, f3, f4, f5, f6, f6, i, i2, i3);
    }

    private static void block(
        CosmeticMesh cosmeticMesh,
        float f,
        float f2,
        float f3,
        float f4,
        float f5,
        float f6,
        float f7,
        float f8,
        float f9,
        int i,
        int i2,
        int i3
    ) {
        float[] obj = new float[24];
        float[] floats = new float[2];
        float[] floats2 = new float[]{f3, f4, f6, f5};

        for (int i4 = 0; i4 < 8; i4++) {
            boolean obj2 = i4 % 4 < 2;
            bandPoint(obj2 ? f : f2, i4 < 4 ? f7 : (obj2 ? f8 : f9), floats);
            obj[i4 * 3] = floats2[i4 % 4];
            obj[i4 * 3 + 1] = floats[0];
            obj[i4 * 3 + 2] = floats[1];
        }

        process116(cosmeticMesh, obj, 0, i, i3, i2, i3, i2);
    }

    private static void ring(CosmeticMesh cosmeticMesh, float f, float f2, float f3, float f4, int i, boolean flag, WatchCosmetics.Tone tone) {
        ring(cosmeticMesh, null, f, f2, f3, f4, i, flag, tone);
    }

    private static void process115(CosmeticMesh cosmeticMesh, WatchCosmetics.Print print, float f, float f2, float f3, float f4, int i) {
        cosmeticMesh.texture(print);
        ring(cosmeticMesh, print, f, f2, f3, f4, i, false, ((WatchCosmetics.Tone)((_p0) -> WatchCosmetics.readValue1144(_p0))));
        cosmeticMesh.texture(null);
    }

    private static void ring(
        CosmeticMesh cosmeticMesh, WatchCosmetics.Print print, float f, float f2, float f3, float f4, int i, boolean flag, WatchCosmetics.Tone tone
    ) {
        float obj = f3 - f;
        float f5 = f4 - f2;
        float f6 = (float)Math.hypot(obj, f5);
        if (!(f6 < 1.0E-6F)) {
            float obj2 = f5 / f6;
            float f7 = -obj / f6;
            float[] floats = new float[32];

            for (int i2 = 0; i2 < i; i2++) {
                float obj3 = i2 * (float) (Math.PI * 2) / i;
                float f8 = (i2 + 1) * (float) (Math.PI * 2) / i;
                float f9 = (obj3 + f8) / 2.0F;

                for (int i3 = 0; i3 < 4; i3++) {
                    float obj4 = i3 != 0 && i3 != 3 ? f8 : obj3;
                    float f10 = i3 < 2 ? f : f3;
                    float f11 = flag ? f9 : obj4;
                    floats[i3 * 8] = sin(obj4) * f10;
                    floats[i3 * 8 + 1] = i3 < 2 ? f2 : f4;
                    floats[i3 * 8 + 2] = -cos(obj4) * f10;
                    floats[i3 * 8 + 3] = sin(f11) * obj2;
                    floats[i3 * 8 + 4] = f7;
                    floats[i3 * 8 + 5] = -cos(f11) * obj2;
                    floats[i3 * 8 + 6] = print == null ? 0.0F : 0.5F + floats[i3 * 8] / 3.0F;
                    floats[i3 * 8 + 7] = print == null ? 0.0F : 0.5F + floats[i3 * 8 + 2] / 3.0F;
                }

                int obj5 = tone.at(i2);
                if (f > 0.002F) {
                    for (int i4 : new int[]{0, 1, 2}) {
                        process117(cosmeticMesh, floats, i4, obj5);
                    }
                }

                if (f3 > 0.002F) {
                    for (int i5 : new int[]{0, 2, 3}) {
                        process117(cosmeticMesh, floats, i5, obj5);
                    }
                }
            }
        }
    }

    private static void process117(CosmeticMesh cosmeticMesh, float[] floats, int i, int i2) {
        cosmeticMesh.vertex(
            floats[i * 8],
            floats[i * 8 + 1],
            floats[i * 8 + 2],
            floats[i * 8 + 3],
            floats[i * 8 + 4],
            floats[i * 8 + 5],
            floats[i * 8 + 6],
            floats[i * 8 + 7],
            i2
        );
    }

    private static void disc(CosmeticMesh cosmeticMesh, float f, float f2, float f3, float f4, float f5, int i, int i2, int i3) {
        cosmeticMesh.push().translate(f, 0.0F, f2);
        ring(cosmeticMesh, f3, f4, f3, f5, i, false, makeTone22(i3));
        ring(cosmeticMesh, f3, f5, 0.0F, f5, i, false, makeTone23(i2));
        cosmeticMesh.pop();
    }

    private static void process114(
        CosmeticMesh cosmeticMesh, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, int i, int i2
    ) {
        float obj = f3 * (float) (Math.PI * 2);
        float f10 = sin(obj);
        float f11 = -cos(obj);
        float f12 = cos(obj);
        float f13 = sin(obj);
        float[] floats = new float[24];

        for (int i3 = 0; i3 < 8; i3++) {
            boolean obj2 = i3 % 4 >= 2;
            boolean flag = i3 % 4 == 1 || i3 % 4 == 2;
            float f14 = obj2 ? f5 : f4;
            float f15 = (obj2 ? f7 : f6) * (flag ? 1 : -1);
            floats[i3 * 3] = f + f10 * f14 + f12 * f15;
            floats[i3 * 3 + 1] = i3 < 4 ? f8 : f9;
            floats[i3 * 3 + 2] = f2 + f11 * f14 + f13 * f15;
        }

        process116(cosmeticMesh, floats, 0, i, i2, i2, i2, i2);
    }

    private static void box(CosmeticMesh cosmeticMesh, float f, float f2, float f3, float f4, float f5, float f6, int i, int i2) {
        process116(
            cosmeticMesh,
            new float[]{
                f, f5, f3, f2, f5, f3, f2, f5, f4, f, f5, f4, f, f6, f3, f2, f6, f3, f2, f6, f4, f, f6, f4
            },
            0,
            i,
            i2,
            i2,
            i2,
            i2
        );
    }

    private static void process116(CosmeticMesh cosmeticMesh, float[] floats, int i, int i2, int i3, int i4, int i5, int i6) {
        int[] obj = new int[]{i, i2, i3, i4, i5, i6};
        float f = 0.0F;
        float f2 = 0.0F;
        float f3 = 0.0F;

        for (int i7 = 0; i7 < 8; i7++) {
            f += floats[i7 * 3] / 8.0F;
            f2 += floats[i7 * 3 + 1] / 8.0F;
            f3 += floats[i7 * 3 + 2] / 8.0F;
        }

        for (int i12 = 0; i12 < 6; i12++) {
            if (obj[i12] != 0) {
                int obj2 = BOX_FACE_INDICES[i12][0] * 3;
                int i8 = BOX_FACE_INDICES[i12][1] * 3;
                int i9 = BOX_FACE_INDICES[i12][2] * 3;
                int i10 = BOX_FACE_INDICES[i12][3] * 3;
                float f4 = floats[i9] - floats[obj2];
                float f5 = floats[i9 + 1] - floats[obj2 + 1];
                float f6 = floats[i9 + 2] - floats[obj2 + 2];
                float f7 = floats[i10] - floats[i8];
                float f8 = floats[i10 + 1] - floats[i8 + 1];
                float f9 = floats[i10 + 2] - floats[i8 + 2];
                float f10 = f5 * f9 - f6 * f8;
                float f11 = f6 * f7 - f4 * f9;
                float f12 = f4 * f8 - f5 * f7;
                float f13 = (float)Math.sqrt(f10 * f10 + f11 * f11 + f12 * f12);
                if (!(f13 < 1.0E-7F)) {
                    float obj3 = (floats[obj2] + floats[i8] + floats[i9] + floats[i10]) / 4.0F - f;
                    float f14 = (floats[obj2 + 1] + floats[i8 + 1] + floats[i9 + 1] + floats[i10 + 1]) / 4.0F - f2;
                    float f15 = (floats[obj2 + 2] + floats[i8 + 2] + floats[i9 + 2] + floats[i10 + 2]) / 4.0F - f3;
                    float f16 = (f10 * obj3 + f11 * f14 + f12 * f15 < 0.0F ? -1 : 1) / f13;

                    for (int i11 : new int[]{obj2, i8, i9, obj2, i9, i10}) {
                        cosmeticMesh.vertex(floats[i11], floats[i11 + 1], floats[i11 + 2], f10 * f16, f11 * f16, f12 * f16, 0.0F, 0.0F, obj[i12]);
                    }
                }
            }
        }
    }

    private static float sin(float radians) {
        return (float)Math.sin(radians);
    }

    private static float cos(float radians) {
        return (float)Math.cos(radians);
    }

    private static int lmb_disc_1(int i, int i2) {
        return i;
    }

    private static int lmb_disc_0(int i, int i2) {
        return i;
    }

    private static int lmb_printed_0(int i) {
        return -1;
    }

    private static int lmb_head_20(int i, int i2) {
        return i;
    }

    private static int lmb_head_19(int i, int i2) {
        return i;
    }

    private static int lmb_head_18(int i, int i2, int i3) {
        return i3 % 2 == 0 ? i : i2;
    }

    private static int lmb_head_17(int i, int i2) {
        return i;
    }

    private static int lmb_head_16(int i, int i2) {
        return i;
    }

    private static int lmb_head_15(int i, int i2) {
        return i;
    }

    private static int lmb_head_14(int i, int i2) {
        return i;
    }

    private static int lmb_head_13(int i, int i2) {
        return i;
    }

    private static int lmb_head_12(int i, int i2) {
        return i;
    }

    private static int lmb_head_11(int i, int i2) {
        return i;
    }

    private static int lmb_head_10(int i, int i2) {
        return CosmeticMesh.multiplyRgb(i, 0.55F);
    }

    private static int lmb_head_9(int i, int i2) {
        return i;
    }

    private static int lmb_head_8(int i, int i2) {
        return i;
    }

    private static int lmb_head_7(boolean flag, int i, int i2, int i3, int i4) {
        return !flag ? i : (i4 % 2 == 0 ? i2 : i3);
    }

    private static int lmb_head_6(int i, int i2, int i3) {
        return i3 % 2 == 0 ? i : i2;
    }

    private static int lmb_head_5(int i, int i2) {
        return i;
    }

    private static int lmb_head_4(int i, int i2) {
        return i;
    }

    private static int lmb_head_3(int i, int i2) {
        return i;
    }

    private static int lmb_head_2(int i, int i2) {
        return i;
    }

    private static int lmb_head_1(int i, int i2) {
        return i;
    }

    private static int lmb_head_0(int i, int i2) {
        return i;
    }

    private static void lmb_watch_4(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        applyWristPose(matrix, cosmeticPoseInputs, (float)(LocalTime.now().toNanoOfDay() / 125000000L % 480L) / 480.0F);
    }

    private static void lmb_watch_3(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        applyWristPose(matrix, cosmeticPoseInputs, LocalTime.now().toSecondOfDay() % 3600 / 3600.0F);
    }

    private static void lmb_watch_2(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        applyWristPose(matrix, cosmeticPoseInputs, LocalTime.now().toSecondOfDay() % 43200 / 43200.0F);
    }

    private static void lmb_watch_1(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        if (cosmeticPoseInputs.slimModel) {
            matrix.translate(1.4F, 0.0F, 0.0F).scale(0.7916666F, 1.0F, 1.0F).translate(-1.4F, 0.0F, 0.0F);
        }
    }

    private static void lmb_watch_0(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        if (cosmeticPoseInputs.slimModel) {
            matrix.translate(1.0F, 0.0F, 0.0F);
        }
    }

    public static WatchCosmetics.Tone makeTone(int i) {
        return new WatchCosmetics.ToneHandler(i);
    }

    public static WatchCosmetics.Tone makeTone2(int i) {
        return new WatchCosmetics.ToneHandler2(i);
    }

    public static WatchCosmetics.Tone makeTone3(int i) {
        return new WatchCosmetics.ToneHandler3(i);
    }

    public static WatchCosmetics.Tone makeTone4(int i) {
        return new WatchCosmetics.ToneHandler4(i);
    }

    public static WatchCosmetics.Tone makeTone5(int i) {
        return new WatchCosmetics.ToneHandler5(i);
    }

    public static WatchCosmetics.Tone makeTone6(int i) {
        return new WatchCosmetics.ToneHandler6(i);
    }

    public static WatchCosmetics.Tone makeTone7(int i, int i2) {
        return new WatchCosmetics.ToneHandler7(i, i2);
    }

    public static WatchCosmetics.Tone makeTone8(boolean flag, int i, int i2, int i3) {
        return new WatchCosmetics.ToneHandler8(flag, i, i2, i3);
    }

    public static WatchCosmetics.Tone makeTone9(int i) {
        return new WatchCosmetics.ToneHandler9(i);
    }

    public static WatchCosmetics.Tone makeTone10(int i) {
        return new WatchCosmetics.ToneHandler10(i);
    }

    public static WatchCosmetics.Tone makeTone11(int i) {
        return new WatchCosmetics.ToneHandler11(i);
    }

    public static WatchCosmetics.Tone makeTone12(int i) {
        return new WatchCosmetics.ToneHandler12(i);
    }

    public static WatchCosmetics.Tone makeTone13(int i) {
        return new WatchCosmetics.ToneHandler13(i);
    }

    public static WatchCosmetics.Tone makeTone14(int i) {
        return new WatchCosmetics.ToneHandler14(i);
    }

    public static WatchCosmetics.Tone makeTone15(int i) {
        return new WatchCosmetics.ToneHandler15(i);
    }

    public static WatchCosmetics.Tone makeTone16(int i) {
        return new WatchCosmetics.ToneHandler16(i);
    }

    public static WatchCosmetics.Tone makeTone17(int i) {
        return new WatchCosmetics.ToneHandler17(i);
    }

    public static WatchCosmetics.Tone makeTone18(int i) {
        return new WatchCosmetics.ToneHandler18(i);
    }

    public static WatchCosmetics.Tone makeTone19(int i, int i2) {
        return new WatchCosmetics.ToneHandler19(i, i2);
    }

    public static WatchCosmetics.Tone makeTone20(int i) {
        return new WatchCosmetics.ToneHandler20(i);
    }

    public static WatchCosmetics.Tone makeTone21(int i) {
        return new WatchCosmetics.ToneHandler21(i);
    }

    public static WatchCosmetics.Tone makeTone22(int i) {
        return new WatchCosmetics.ToneHandler22(i);
    }

    public static WatchCosmetics.Tone makeTone23(int i) {
        return new WatchCosmetics.ToneHandler23(i);
    }

    public static float readValue1004(float f) {
        return sin(f);
    }

    public static float readValue1005(float f) {
        return cos(f);
    }

    public static void writeValue863(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_watch_0(matrix, cosmeticPoseInputs, floats);
    }

    public static void writeValue864(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_watch_1(matrix, cosmeticPoseInputs, floats);
    }

    public static void writeValue865(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_watch_2(matrix, cosmeticPoseInputs, floats);
    }

    public static void writeValue866(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_watch_3(matrix, cosmeticPoseInputs, floats);
    }

    public static void writeValue867(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_watch_4(matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue1123(int i, int i2) {
        return lmb_head_0(i, i2);
    }

    public static int readValue1124(int i, int i2) {
        return lmb_head_1(i, i2);
    }

    public static int readValue1125(int i, int i2) {
        return lmb_head_2(i, i2);
    }

    public static int readValue1126(int i, int i2) {
        return lmb_head_3(i, i2);
    }

    public static int readValue1127(int i, int i2) {
        return lmb_head_4(i, i2);
    }

    public static int readValue1128(int i, int i2) {
        return lmb_head_5(i, i2);
    }

    public static int readValue1129(int i, int i2, int i3) {
        return lmb_head_6(i, i2, i3);
    }

    public static int readValue1130(boolean flag, int i, int i2, int i3, int i4) {
        return lmb_head_7(flag, i, i2, i3, i4);
    }

    public static int readValue1131(int i, int i2) {
        return lmb_head_8(i, i2);
    }

    public static int readValue1132(int i, int i2) {
        return lmb_head_9(i, i2);
    }

    public static int readValue1133(int i, int i2) {
        return lmb_head_10(i, i2);
    }

    public static int readValue1134(int i, int i2) {
        return lmb_head_11(i, i2);
    }

    public static int readValue1135(int i, int i2) {
        return lmb_head_12(i, i2);
    }

    public static int readValue1136(int i, int i2) {
        return lmb_head_13(i, i2);
    }

    public static int readValue1137(int i, int i2) {
        return lmb_head_14(i, i2);
    }

    public static int readValue1138(int i, int i2) {
        return lmb_head_15(i, i2);
    }

    public static int readValue1139(int i, int i2) {
        return lmb_head_16(i, i2);
    }

    public static int readValue1140(int i, int i2) {
        return lmb_head_17(i, i2);
    }

    public static int readValue1141(int i, int i2, int i3) {
        return lmb_head_18(i, i2, i3);
    }

    public static int readValue1142(int i, int i2) {
        return lmb_head_19(i, i2);
    }

    public static int readValue1143(int i, int i2) {
        return lmb_head_20(i, i2);
    }

    public static int readValue1144(int i) {
        return lmb_printed_0(i);
    }

    public static int readValue1145(int i, int i2) {
        return lmb_disc_0(i, i2);
    }

    public static int readRIGHT_ARM(int i, int i2) {
        return lmb_disc_1(i, i2);
    }

    static {
        CosmeticModel.Anchor rightArm = CosmeticModel.Anchor.RIGHT_ARM;
        WRIST_ANCHOR = rightArm;
        int[][] boxFaceIndices = new int[6][];
        int[] ints = new int[]{0, 3, 2, 1};
        ((Object[])boxFaceIndices)[0] = ints;
        int[] ints2 = new int[]{4, 5, 6, 7};
        ((Object[])boxFaceIndices)[1] = ints2;
        int[] ints3 = new int[]{0, 1, 5, 4};
        ((Object[])boxFaceIndices)[2] = ints3;
        int[] ints4 = new int[]{1, 2, 6, 5};
        ((Object[])boxFaceIndices)[3] = ints4;
        int[] ints5 = new int[]{2, 3, 7, 6};
        ((Object[])boxFaceIndices)[4] = ints5;
        int[] ints6 = new int[]{3, 0, 4, 7};
        ((Object[])boxFaceIndices)[5] = ints6;
        BOX_FACE_INDICES = boxFaceIndices;
    }

    public enum Band {
        BRACELET,
        LEATHER,
        RUBBER;

        private static WatchCosmetics.Band[] $values() {
            return new WatchCosmetics.Band[]{BRACELET, LEATHER, RUBBER};
        }
    }

    public enum Bezel {
        DIVER,
        TACHYMETER,
        FLUTED;

        private static WatchCosmetics.Bezel[] $values() {
            return new WatchCosmetics.Bezel[]{DIVER, TACHYMETER, FLUTED};
        }
    }

    public static final class Canvas {
        private static final String GLYPH_CHARACTERS = "0123456789NIGHTXAUOMC";
        private static final float[][][] GLYPH_STROKES;
        private static final float ratio757 = 1.7F;
        public final int size;
        public final float pixelsPerUnit;
        public final int[] pixels;

        public Canvas(int i, float f, int i2) {
            this.size = i;
            this.pixelsPerUnit = i / (2.0F * f);
            this.pixels = new int[i * i];
            Arrays.fill(this.pixels, i2);
        }

        private float pixelCoordinate(float coordinate) {
            return this.size / 2.0F + coordinate * this.pixelsPerUnit;
        }

        private void cover(int x, int y, float coverage, int color) {
            if (!(coverage <= 0.0F)) {
                int obj = y * this.size + x;
                this.pixels[obj] = coverage >= 1.0F ? color : CosmeticMesh.mix(this.pixels[obj], color, coverage);
            }
        }

        public void stroke(float startX, float startY, float endX, float endY, float radius, int color) {
            float obj = this.pixelCoordinate(startX);
            float f = this.pixelCoordinate(startY);
            float f2 = this.pixelCoordinate(endX);
            float f3 = this.pixelCoordinate(endY);
            float f4 = radius * this.pixelsPerUnit;
            int i = Math.max(0, (int)Math.floor(Math.min(obj, f2) - f4 - 1.0F));
            int i2 = Math.min(this.size - 1, (int)Math.ceil(Math.max(obj, f2) + f4 + 1.0F));
            int i3 = Math.max(0, (int)Math.floor(Math.min(f, f3) - f4 - 1.0F));
            int i4 = Math.min(this.size - 1, (int)Math.ceil(Math.max(f, f3) + f4 + 1.0F));
            float f5 = f2 - obj;
            float f6 = f3 - f;
            float f7 = f5 * f5 + f6 * f6;

            for (int i5 = i3; i5 <= i4; i5++) {
                for (int i6 = i; i6 <= i2; i6++) {
                    float obj2 = i6 + 0.5F - obj;
                    float f8 = i5 + 0.5F - f;
                    float f9 = f7 < 1.0E-9F ? 0.0F : Math.max(0.0F, Math.min(1.0F, (obj2 * f5 + f8 * f6) / f7));
                    float f10 = obj2 - f5 * f9;
                    float f11 = f8 - f6 * f9;
                    this.cover(i6, i5, f4 + 0.5F - (float)Math.sqrt(f10 * f10 + f11 * f11), color);
                }
            }
        }

        public void disc(float centerX, float centerY, float radius, int color) {
            this.stroke(centerX, centerY, centerX, centerY, radius, color);
        }

        public void polygon(int color, float... vertices) {
            int obj = vertices.length / 2;
            float[] floats = new float[obj];
            float[] floats2 = new float[obj];
            float size = this.size;
            float f = 0.0F;
            float size2 = this.size;
            float f2 = 0.0F;
            float f3 = 0.0F;

            for (int i = 0; i < obj; i++) {
                floats[i] = this.pixelCoordinate(vertices[i * 2]);
                floats2[i] = this.pixelCoordinate(vertices[i * 2 + 1]);
                size = Math.min(size, floats[i]);
                f = Math.max(f, floats[i]);
                size2 = Math.min(size2, floats2[i]);
                f2 = Math.max(f2, floats2[i]);
            }

            for (int i5 = 0; i5 < obj; i5++) {
                f3 += floats[i5] * floats2[(i5 + 1) % obj] - floats[(i5 + 1) % obj] * floats2[i5];
            }

            float obj3 = f3 < 0.0F ? -1.0F : 1.0F;

            for (int i2 = Math.max(0, (int)Math.floor(size2 - 1.0F)); i2 <= Math.min(this.size - 1, (int)Math.ceil(f2 + 1.0F)); i2++) {
                for (int i3 = Math.max(0, (int)Math.floor(size - 1.0F)); i3 <= Math.min(this.size - 1, (int)Math.ceil(f + 1.0F)); i3++) {
                    float maxValue = Float.MAX_VALUE;

                    for (int i4 = 0; i4 < obj; i4++) {
                        int obj2 = (i4 + 1) % obj;
                        float f4 = floats[obj2] - floats[i4];
                        float f5 = floats2[obj2] - floats2[i4];
                        float f6 = (float)Math.hypot(f4, f5);
                        if (!(f6 < 1.0E-6F)) {
                            maxValue = Math.min(maxValue, obj3 * (f4 * (i2 + 0.5F - floats2[i4]) - f5 * (i3 + 0.5F - floats[i4])) / f6);
                        }
                    }

                    this.cover(i3, i2, maxValue + 0.5F, color);
                }
            }
        }

        public void tick(float centerX, float centerY, float turns, float innerRadius, float outerRadius, float width, int color) {
            float obj = turns * (float) (Math.PI * 2);
            float f = WatchCosmetics.readValue1004(obj);
            float f2 = -WatchCosmetics.readValue1005(obj);
            float f3 = WatchCosmetics.readValue1005(obj);
            float f4 = WatchCosmetics.readValue1004(obj);
            this.polygon(
                color,
                centerX + f * innerRadius - f3 * width,
                centerY + f2 * innerRadius - f4 * width,
                centerX + f * innerRadius + f3 * width,
                centerY + f2 * innerRadius + f4 * width,
                centerX + f * outerRadius + f3 * width,
                centerY + f2 * outerRadius + f4 * width,
                centerX + f * outerRadius - f3 * width,
                centerY + f2 * outerRadius - f4 * width
            );
        }

        public void text(String str, float f, float f2, float f3, float f4, float f5, int i) {
            float obj = f4 / 6.0F;
            float f6 = f3 * (float) (Math.PI * 2);
            float f7 = WatchCosmetics.readValue1005(f6) * obj;
            float f8 = WatchCosmetics.readValue1004(f6) * obj;
            float f9 = -1.7F;

            for (int i2 = 0; i2 < str.length(); i2++) {
                f9 += width(str.charAt(i2)) + 1.7F;
            }

            float obj4 = -f9 / 2.0F;

            for (int i3 = 0; i3 < str.length(); i3++) {
                char obj2 = str.charAt(i3);
                int glyphIndex = glyphIndex(obj2);
                if (glyphIndex < 0) {
                    obj4 += 1.7F;
                    continue;
                }

                for (float[] floats : GLYPH_STROKES[glyphIndex]) {
                    for (int i4 = 0; i4 + 3 < floats.length; i4 += 2) {
                        float obj3 = obj4 + floats[i4];
                        float f10 = floats[i4 + 1] - 3.0F;
                        float f11 = obj4 + floats[i4 + 2];
                        float f12 = floats[i4 + 3] - 3.0F;
                        this.stroke(
                            f + f7 * obj3 - f8 * f10,
                            f2 + f8 * obj3 + f7 * f10,
                            f + f7 * f11 - f8 * f12,
                            f2 + f8 * f11 + f7 * f12,
                            f5,
                            i
                        );
                    }
                }

                obj4 += width(obj2) + 1.7F;
            }
        }

        private static float width(char ch) {
            int glyphIndex = glyphIndex(ch);
            if (glyphIndex < 0) return 0.0F;
            float obj = 0.0F;

            for (float[] floats : GLYPH_STROKES[glyphIndex]) {
                for (int i = 0; i < floats.length; i += 2) {
                    obj = Math.max(obj, floats[i]);
                }
            }

            return obj;
        }

        private static int glyphIndex(char ch) {
            return "0123456789NIGHTXAUOMCVEYL".indexOf(ch);
        }

        static {
            float[][][] glyphStrokes = new float[25][][];
            float[][] floats = new float[1][];
            float[] floats2 = new float[]{1.0F, 0.0F, 3.0F, 0.0F, 4.0F, 1.0F, 4.0F, 5.0F, 3.0F, 6.0F, 1.0F, 6.0F, 0.0F, 5.0F, 0.0F, 1.0F, 1.0F, 0.0F};
            ((Object[])floats)[0] = floats2;
            ((Object[])glyphStrokes)[0] = floats;
            float[][] floats3 = new float[1][];
            float[] floats4 = new float[]{0.0F, 1.4F, 1.6F, 0.0F, 1.6F, 6.0F};
            ((Object[])floats3)[0] = floats4;
            ((Object[])glyphStrokes)[1] = floats3;
            float[][] floats5 = new float[1][];
            float[] floats6 = new float[]{0.0F, 1.2F, 1.0F, 0.0F, 3.0F, 0.0F, 4.0F, 1.0F, 4.0F, 2.2F, 0.0F, 6.0F, 4.0F, 6.0F};
            ((Object[])floats5)[0] = floats6;
            ((Object[])glyphStrokes)[2] = floats5;
            float[][] floats7 = new float[2][];
            float[] floats8 = new float[]{0.0F, 0.9F, 1.0F, 0.0F, 3.0F, 0.0F, 4.0F, 1.0F, 4.0F, 2.0F, 3.0F, 2.9F, 1.6F, 2.9F};
            ((Object[])floats7)[0] = floats8;
            float[] floats9 = new float[]{3.0F, 2.9F, 4.0F, 3.9F, 4.0F, 5.0F, 3.0F, 6.0F, 1.0F, 6.0F, 0.0F, 5.1F};
            ((Object[])floats7)[1] = floats9;
            ((Object[])glyphStrokes)[3] = floats7;
            float[][] floats10 = new float[1][];
            float[] floats11 = new float[]{3.1F, 6.0F, 3.1F, 0.0F, 0.0F, 4.3F, 4.0F, 4.3F};
            ((Object[])floats10)[0] = floats11;
            ((Object[])glyphStrokes)[4] = floats10;
            float[][] floats12 = new float[1][];
            float[] floats13 = new float[]{3.8F, 0.0F, 0.4F, 0.0F, 0.2F, 2.7F, 1.2F, 2.3F, 3.0F, 2.3F, 4.0F, 3.3F, 4.0F, 5.0F, 3.0F, 6.0F, 1.0F, 6.0F, 0.0F, 5.1F};
            ((Object[])floats12)[0] = floats13;
            ((Object[])glyphStrokes)[5] = floats12;
            float[][] floats14 = new float[1][];
            float[] floats15 = new float[]{
                3.7F, 0.8F, 3.0F, 0.0F, 1.0F, 0.0F, 0.0F, 1.0F, 0.0F, 5.0F, 1.0F, 6.0F, 3.0F, 6.0F, 4.0F, 5.0F, 4.0F, 3.5F, 3.0F, 2.5F, 1.0F, 2.5F, 0.0F, 3.5F
            };
            ((Object[])floats14)[0] = floats15;
            ((Object[])glyphStrokes)[6] = floats14;
            float[][] floats16 = new float[1][];
            float[] floats17 = new float[]{0.0F, 0.0F, 4.0F, 0.0F, 1.6F, 6.0F};
            ((Object[])floats16)[0] = floats17;
            ((Object[])glyphStrokes)[7] = floats16;
            float[][] floats18 = new float[2][];
            float[] floats19 = new float[]{1.0F, 0.0F, 3.0F, 0.0F, 4.0F, 1.0F, 4.0F, 2.0F, 3.0F, 2.9F, 1.0F, 2.9F, 0.0F, 2.0F, 0.0F, 1.0F, 1.0F, 0.0F};
            ((Object[])floats18)[0] = floats19;
            float[] floats20 = new float[]{1.0F, 2.9F, 0.0F, 3.9F, 0.0F, 5.0F, 1.0F, 6.0F, 3.0F, 6.0F, 4.0F, 5.0F, 4.0F, 3.9F, 3.0F, 2.9F};
            ((Object[])floats18)[1] = floats20;
            ((Object[])glyphStrokes)[8] = floats18;
            float[][] floats21 = new float[1][];
            float[] floats22 = new float[]{
                0.3F, 5.2F, 1.0F, 6.0F, 3.0F, 6.0F, 4.0F, 5.0F, 4.0F, 1.0F, 3.0F, 0.0F, 1.0F, 0.0F, 0.0F, 1.0F, 0.0F, 2.5F, 1.0F, 3.5F, 3.0F, 3.5F, 4.0F, 2.5F
            };
            ((Object[])floats21)[0] = floats22;
            ((Object[])glyphStrokes)[9] = floats21;
            float[][] floats23 = new float[1][];
            float[] floats24 = new float[]{0.0F, 6.0F, 0.0F, 0.0F, 4.0F, 6.0F, 4.0F, 0.0F};
            ((Object[])floats23)[0] = floats24;
            ((Object[])glyphStrokes)[10] = floats23;
            float[][] floats25 = new float[1][];
            float[] floats26 = new float[]{0.0F, 0.0F, 0.0F, 6.0F};
            ((Object[])floats25)[0] = floats26;
            ((Object[])glyphStrokes)[11] = floats25;
            float[][] floats27 = new float[1][];
            float[] floats28 = new float[]{4.0F, 1.0F, 3.0F, 0.0F, 1.0F, 0.0F, 0.0F, 1.0F, 0.0F, 5.0F, 1.0F, 6.0F, 3.0F, 6.0F, 4.0F, 5.0F, 4.0F, 3.2F, 2.3F, 3.2F};
            ((Object[])floats27)[0] = floats28;
            ((Object[])glyphStrokes)[12] = floats27;
            float[][] floats29 = new float[3][];
            float[] floats30 = new float[]{0.0F, 0.0F, 0.0F, 6.0F};
            ((Object[])floats29)[0] = floats30;
            float[] floats31 = new float[]{4.0F, 0.0F, 4.0F, 6.0F};
            ((Object[])floats29)[1] = floats31;
            float[] floats32 = new float[]{0.0F, 3.0F, 4.0F, 3.0F};
            ((Object[])floats29)[2] = floats32;
            ((Object[])glyphStrokes)[13] = floats29;
            float[][] floats33 = new float[2][];
            float[] floats34 = new float[]{0.0F, 0.0F, 4.0F, 0.0F};
            ((Object[])floats33)[0] = floats34;
            float[] floats35 = new float[]{2.0F, 0.0F, 2.0F, 6.0F};
            ((Object[])floats33)[1] = floats35;
            ((Object[])glyphStrokes)[14] = floats33;
            float[][] floats36 = new float[2][];
            float[] floats37 = new float[]{0.0F, 0.0F, 4.0F, 6.0F};
            ((Object[])floats36)[0] = floats37;
            float[] floats38 = new float[]{4.0F, 0.0F, 0.0F, 6.0F};
            ((Object[])floats36)[1] = floats38;
            ((Object[])glyphStrokes)[15] = floats36;
            float[][] floats39 = new float[2][];
            float[] floats40 = new float[]{0.0F, 6.0F, 2.0F, 0.0F, 4.0F, 6.0F};
            ((Object[])floats39)[0] = floats40;
            float[] floats41 = new float[]{0.8F, 4.0F, 3.2F, 4.0F};
            ((Object[])floats39)[1] = floats41;
            ((Object[])glyphStrokes)[16] = floats39;
            float[][] floats42 = new float[1][];
            float[] floats43 = new float[]{0.0F, 0.0F, 0.0F, 5.0F, 1.0F, 6.0F, 3.0F, 6.0F, 4.0F, 5.0F, 4.0F, 0.0F};
            ((Object[])floats42)[0] = floats43;
            ((Object[])glyphStrokes)[17] = floats42;
            float[][] floats44 = new float[1][];
            float[] floats45 = new float[]{1.0F, 0.0F, 3.0F, 0.0F, 4.0F, 1.0F, 4.0F, 5.0F, 3.0F, 6.0F, 1.0F, 6.0F, 0.0F, 5.0F, 0.0F, 1.0F, 1.0F, 0.0F};
            ((Object[])floats44)[0] = floats45;
            ((Object[])glyphStrokes)[18] = floats44;
            float[][] floats46 = new float[1][];
            float[] floats47 = new float[]{0.0F, 6.0F, 0.0F, 0.0F, 2.3F, 3.6F, 4.6F, 0.0F, 4.6F, 6.0F};
            ((Object[])floats46)[0] = floats47;
            ((Object[])glyphStrokes)[19] = floats46;
            float[][] floats48 = new float[1][];
            float[] floats49 = new float[]{4.0F, 1.0F, 3.0F, 0.0F, 1.0F, 0.0F, 0.0F, 1.0F, 0.0F, 5.0F, 1.0F, 6.0F, 3.0F, 6.0F, 4.0F, 5.0F};
            ((Object[])floats48)[0] = floats49;
            ((Object[])glyphStrokes)[20] = floats48;
            glyphStrokes[21] = new float[][]{{0, 0, 2, 6, 4, 0}};
            glyphStrokes[22] = new float[][]{{4, 0, 0, 0, 0, 6, 4, 6}, {0, 3, 3, 3}};
            glyphStrokes[23] = new float[][]{{0, 0, 2, 3, 4, 0}, {2, 3, 2, 6}};
            glyphStrokes[24] = new float[][]{{0, 0, 0, 6, 4, 6}};
            GLYPH_STROKES = glyphStrokes;
        }
    }

    public enum Hands {
        SWORD,
        BATON,
        DAUPHINE;

        private static WatchCosmetics.Hands[] $values() {
            return new WatchCosmetics.Hands[]{SWORD, BATON, DAUPHINE};
        }
    }

    public static final class Look {
        public final String id;
        public final WatchCosmetics.Print dialTexture = new WatchCosmetics.Print(this);
        public int count332 = -4735287;
        public int count333 = -1183242;
        public int count334 = -8616558;
        public int count335 = -13618116;
        public WatchCosmetics.Bezel bezel = WatchCosmetics.Bezel.DIVER;
        public int count336 = -15592681;
        public int count337 = -1446673;
        public int count338 = -15921647;
        public int count339 = -1446673;
        public int count340 = -2603974;
        public int count341 = -15395302;
        public int count342 = -1446673;
        public int count343 = -1247516;
        public int count344 = -1183242;
        public WatchCosmetics.Hands hands = WatchCosmetics.Hands.SWORD;
        public int count345 = -1183242;
        public int count346 = -1247516;
        public int count347 = -1183242;
        public WatchCosmetics.Band band = WatchCosmetics.Band.BRACELET;
        public int count348 = -15066336;
        public int count349 = -1514800;
        public float ratio758 = 0.25F;
        public float ratio759 = 0.44F;
        public boolean chronograph;
        public boolean showDate = true;

        public Look(String str) {
            this.id = str;
        }
    }

    public static final class Print implements CosmeticMesh.Tex {
        public static final int TEXTURE_SIZE = 512;
        public static final float ratio760 = 1.5F;
        private final WatchCosmetics.Look look;
        private int[] pixels;
        private Identifier textureId;

        public Print(WatchCosmetics.Look look2) {
            this.look = look2;
        }

        @Override
        public int width() {
            return 512;
        }

        @Override
        public int height() {
            return 512;
        }

        @Override
        public boolean usesNearestSampling() {
            return true;
        }

        @Override
        public synchronized int[] pixels() {
            if (this.pixels == null) {
                this.pixels = rasterizeDial(this.look);
            }

            return this.pixels;
        }

        @Override
        public synchronized Identifier id() {
            if (this.textureId == null) {
                int[] obj = this.pixels();
                NativeImage nativeImage = new NativeImage(512, 512, false);

                for (int i = 0; i < 512; i++) {
                    for (int i2 = 0; i2 < 512; i2++) {
                        nativeImage.setPixel(i2, i, obj[i * 512 + i2]);
                    }
                }

                Identifier textureId = Identifier.fromNamespaceAndPath("veylance", "cosmetics/" + this.look.id);
                Minecraft.getInstance().getTextureManager().register(textureId, new DynamicTexture(makeSupplier12(this), nativeImage));
                this.textureId = textureId;
            }

            return this.textureId;
        }

        private static int[] rasterizeDial(WatchCosmetics.Look look) {
            WatchCosmetics.Canvas canvas = new WatchCosmetics.Canvas(512, 1.5F, look.count336);
            canvas.disc(0.0F, 0.0F, 1.0699999F, look.count338);

            for (int i = 0; i < 60; i++) {
                boolean obj = i % 5 == 0;
                canvas.tick(0.0F, 0.0F, i / 60.0F, obj ? 0.9F : 0.94F, 1.0F, obj ? 0.016F : 0.008F, look.count339);
            }

            canvas.text("VEYLANCE", 0.0F, -0.37F, 0.0F, 0.085F, 0.0085F, look.count339);
            if (look.chronograph) {
                for (int i3 = 3; i3 <= 9; i3 += 3) {
                    float obj3 = WatchCosmetics.readValue1004(i3 / 12.0F * (float) (Math.PI * 2)) * 0.5F;
                    float f = -WatchCosmetics.readValue1005(i3 / 12.0F * (float) (Math.PI * 2)) * 0.5F;
                    canvas.disc(obj3, f, 0.275F, look.count341);

                    for (int i2 = 0; i2 < 12; i2++) {
                        canvas.tick(obj3, f, i2 / 12.0F, i2 % 3 == 0 ? 0.165F : 0.2F, 0.245F, 0.009F, look.count342);
                    }
                }
            } else {
                if (look.bezel == WatchCosmetics.Bezel.DIVER) {
                    canvas.text("300M", 0.0F, 0.29F, 0.0F, 0.07F, 0.0075F, look.count340);
                }

                canvas.text("AUTOMATIC", 0.0F, 0.42F, 0.0F, 0.05F, 0.0055F, look.count339);
            }

            if (look.showDate) {
                canvas.polygon(-920848, 0.55F, -0.115F, 0.85F, -0.115F, 0.85F, 0.115F, 0.55F, 0.115F);
                canvas.text(Integer.toString(LocalDate.now().getDayOfMonth()), 0.7F, 0.0F, 0.0F, 0.135F, 0.014F, -15263716);
            }

            if (look.bezel == WatchCosmetics.Bezel.DIVER) {
                canvas.polygon(look.count337, -0.14F, -1.36F, 0.14F, -1.36F, 0.0F, -1.13F);

                for (int i4 = 1; i4 < 60; i4++) {
                    float obj4 = i4 / 60.0F;
                    if (i4 % 10 == 0) {
                        canvas.text(
                            Integer.toString(i4),
                            WatchCosmetics.readValue1004(obj4 * (float) (Math.PI * 2)) * 1.24F,
                            -WatchCosmetics.readValue1005(obj4 * (float) (Math.PI * 2)) * 1.24F,
                            obj4,
                            0.17F,
                            0.017F,
                            look.count337
                        );
                    } else if (i4 % 5 == 0) {
                        canvas.tick(0.0F, 0.0F, obj4, 1.14F, 1.34F, 0.03F, look.count337);
                    } else if (i4 < 15) {
                        canvas.tick(0.0F, 0.0F, obj4, 1.26F, 1.34F, 0.012F, look.count337);
                    }
                }
            } else if (look.bezel == WatchCosmetics.Bezel.TACHYMETER) {
                for (int i5 : new int[]{400, 300, 240, 200, 160, 140, 120, 100, 90, 80, 70, 60}) {
                    float obj2 = 60.0F / i5;
                    canvas.text(
                        Integer.toString(i5),
                        WatchCosmetics.readValue1004(obj2 * (float) (Math.PI * 2)) * 1.26F,
                        -WatchCosmetics.readValue1005(obj2 * (float) (Math.PI * 2)) * 1.26F,
                        obj2,
                        0.1F,
                        0.011F,
                        look.count337
                    );
                    canvas.tick(0.0F, 0.0F, obj2, 1.1F, 1.15F, 0.012F, look.count337);
                }
            }

            return canvas.pixels;
        }

        private String lmb_id_0() {
            return "Veylance " + this.look.id;
        }

        public static Supplier<String> makeSupplier12(WatchCosmetics.Print print) {
            return new WatchCosmetics.Print.SupplierHandler5(print);
        }

        public static String readValue888(WatchCosmetics.Print print) {
            return print.lmb_id_0();
        }

        public static final class SupplierHandler5 implements Supplier {
            private final WatchCosmetics.Print capture0;

            public SupplierHandler5(WatchCosmetics.Print print) {
                this.capture0 = print;
            }

            @Override
            public Object get() {
                return WatchCosmetics.Print.readValue888(this.capture0);
            }
        }
    }

    public static final class ToneHandler implements WatchCosmetics.Tone {
        private final int capture0;

        public ToneHandler(int i) {
            this.capture0 = i;
        }

        @Override
        public int at(int i) {
            return WatchCosmetics.readValue1123(this.capture0, i);
        }
    }

    public static final class ToneHandler2 implements WatchCosmetics.Tone {
        private final int capture0;

        public ToneHandler2(int i) {
            this.capture0 = i;
        }

        @Override
        public int at(int i) {
            return WatchCosmetics.readValue1124(this.capture0, i);
        }
    }

    public static final class ToneHandler3 implements WatchCosmetics.Tone {
        private final int capture0;

        public ToneHandler3(int i) {
            this.capture0 = i;
        }

        @Override
        public int at(int i) {
            return WatchCosmetics.readValue1125(this.capture0, i);
        }
    }

    public static final class ToneHandler4 implements WatchCosmetics.Tone {
        private final int capture0;

        public ToneHandler4(int i) {
            this.capture0 = i;
        }

        @Override
        public int at(int i) {
            return WatchCosmetics.readValue1126(this.capture0, i);
        }
    }

    public static final class ToneHandler5 implements WatchCosmetics.Tone {
        private final int capture0;

        public ToneHandler5(int i) {
            this.capture0 = i;
        }

        @Override
        public int at(int i) {
            return WatchCosmetics.readValue1127(this.capture0, i);
        }
    }

    public static final class ToneHandler6 implements WatchCosmetics.Tone {
        private final int capture0;

        public ToneHandler6(int i) {
            this.capture0 = i;
        }

        @Override
        public int at(int i) {
            return WatchCosmetics.readValue1128(this.capture0, i);
        }
    }

    public static final class ToneHandler7 implements WatchCosmetics.Tone {
        private final int capture0;
        private final int capture1;

        public ToneHandler7(int i, int i2) {
            this.capture0 = i;
            this.capture1 = i2;
        }

        @Override
        public int at(int i) {
            return WatchCosmetics.readValue1129(this.capture0, this.capture1, i);
        }
    }

    public static final class ToneHandler8 implements WatchCosmetics.Tone {
        private final boolean capture0;
        private final int capture1;
        private final int capture2;
        private final int capture3;

        public ToneHandler8(boolean flag, int i, int i2, int i3) {
            this.capture0 = flag;
            this.capture1 = i;
            this.capture2 = i2;
            this.capture3 = i3;
        }

        @Override
        public int at(int i) {
            return WatchCosmetics.readValue1130(this.capture0, this.capture1, this.capture2, this.capture3, i);
        }
    }

    public static final class ToneHandler9 implements WatchCosmetics.Tone {
        private final int capture0;

        public ToneHandler9(int i) {
            this.capture0 = i;
        }

        @Override
        public int at(int i) {
            return WatchCosmetics.readValue1131(this.capture0, i);
        }
    }

    public static final class ToneHandler10 implements WatchCosmetics.Tone {
        private final int capture0;

        public ToneHandler10(int i) {
            this.capture0 = i;
        }

        @Override
        public int at(int i) {
            return WatchCosmetics.readValue1132(this.capture0, i);
        }
    }

    public static final class ToneHandler11 implements WatchCosmetics.Tone {
        private final int capture0;

        public ToneHandler11(int i) {
            this.capture0 = i;
        }

        @Override
        public int at(int i) {
            return WatchCosmetics.readValue1133(this.capture0, i);
        }
    }

    public static final class ToneHandler12 implements WatchCosmetics.Tone {
        private final int capture0;

        public ToneHandler12(int i) {
            this.capture0 = i;
        }

        @Override
        public int at(int i) {
            return WatchCosmetics.readValue1134(this.capture0, i);
        }
    }

    public static final class ToneHandler13 implements WatchCosmetics.Tone {
        private final int capture0;

        public ToneHandler13(int i) {
            this.capture0 = i;
        }

        @Override
        public int at(int i) {
            return WatchCosmetics.readValue1135(this.capture0, i);
        }
    }

    public static final class ToneHandler14 implements WatchCosmetics.Tone {
        private final int capture0;

        public ToneHandler14(int i) {
            this.capture0 = i;
        }

        @Override
        public int at(int i) {
            return WatchCosmetics.readValue1136(this.capture0, i);
        }
    }

    public static final class ToneHandler15 implements WatchCosmetics.Tone {
        private final int capture0;

        public ToneHandler15(int i) {
            this.capture0 = i;
        }

        @Override
        public int at(int i) {
            return WatchCosmetics.readValue1137(this.capture0, i);
        }
    }

    public static final class ToneHandler16 implements WatchCosmetics.Tone {
        private final int capture0;

        public ToneHandler16(int i) {
            this.capture0 = i;
        }

        @Override
        public int at(int i) {
            return WatchCosmetics.readValue1138(this.capture0, i);
        }
    }

    public static final class ToneHandler17 implements WatchCosmetics.Tone {
        private final int capture0;

        public ToneHandler17(int i) {
            this.capture0 = i;
        }

        @Override
        public int at(int i) {
            return WatchCosmetics.readValue1139(this.capture0, i);
        }
    }

    public static final class ToneHandler18 implements WatchCosmetics.Tone {
        private final int capture0;

        public ToneHandler18(int i) {
            this.capture0 = i;
        }

        @Override
        public int at(int i) {
            return WatchCosmetics.readValue1140(this.capture0, i);
        }
    }

    public static final class ToneHandler19 implements WatchCosmetics.Tone {
        private final int capture0;
        private final int capture1;

        public ToneHandler19(int i, int i2) {
            this.capture0 = i;
            this.capture1 = i2;
        }

        @Override
        public int at(int i) {
            return WatchCosmetics.readValue1141(this.capture0, this.capture1, i);
        }
    }

    public static final class ToneHandler20 implements WatchCosmetics.Tone {
        private final int capture0;

        public ToneHandler20(int i) {
            this.capture0 = i;
        }

        @Override
        public int at(int i) {
            return WatchCosmetics.readValue1142(this.capture0, i);
        }
    }

    public static final class ToneHandler21 implements WatchCosmetics.Tone {
        private final int capture0;

        public ToneHandler21(int i) {
            this.capture0 = i;
        }

        @Override
        public int at(int i) {
            return WatchCosmetics.readValue1143(this.capture0, i);
        }
    }

    public static final class ToneHandler22 implements WatchCosmetics.Tone {
        private final int capture0;

        public ToneHandler22(int i) {
            this.capture0 = i;
        }

        @Override
        public int at(int i) {
            return WatchCosmetics.readValue1145(this.capture0, i);
        }
    }

    public static final class ToneHandler23 implements WatchCosmetics.Tone {
        private final int capture0;

        public ToneHandler23(int i) {
            this.capture0 = i;
        }

        @Override
        public int at(int i) {
            return WatchCosmetics.readRIGHT_ARM(this.capture0, i);
        }
    }

    public interface Tone {
        public int at(int i);
    }
}
