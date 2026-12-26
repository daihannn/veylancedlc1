package ru.veylance.client.util;
import ru.veylance.client.cosmetic.CosmeticMesh;
import ru.veylance.client.cosmetic.CosmeticModel;
import ru.veylance.client.cosmetic.CosmeticPoseInputs;

import org.joml.Matrix4f;

public final class BodyAccessoryCosmetics {
    private static final CosmeticModel.Anchor BODY;

    private BodyAccessoryCosmetics() {
    }

    public static CosmeticModel scarf() {
        CosmeticModel model = new CosmeticModel();
        int redColor = PixelModelPrimitives.rgb(12728884);
        int lightRedColor = PixelModelPrimitives.rgb(14375498);
        int darkRedColor = PixelModelPrimitives.rgb(9381414);
        int lightStripeColor = PixelModelPrimitives.rgb(15787730);
        int darkStripeColor = PixelModelPrimitives.rgb(13352870);
        CosmeticMesh collarMesh = new CosmeticMesh();
        PixelModelPrimitives.boxInflated(
            collarMesh, -4.0F, -2.0F, -2.0F, 8, 2, 4, 0.55F, makeSkin(darkRedColor, lightStripeColor, lightRedColor, darkStripeColor, redColor)
        );
        model.addPart(BODY, collarMesh);
        CosmeticMesh tailMesh = new CosmeticMesh();
        PixelModelPrimitives.sprite(
            tailMesh,
            PixelModelPrimitives.parseArt("r=c23a34 R=db5a4a d=8f2626 c=f0e6d2", "rRr", "rrr", "ccc", "rrR", "drr", "ccc", "Rrd", "r.r"),
            -1.5F,
            0.0F,
            0.5F,
            1.0F
        );
        model.addPosedPart(BODY, tailMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { BodyAccessoryCosmetics.writeValue155(_p0, _p1, _p2); })));
        return model;
    }

    public static CosmeticModel chain() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        int i = PixelModelPrimitives.rgb(16041282);
        int i2 = PixelModelPrimitives.rgb(13144618);
        PixelModelPrimitives.boxInflated(cosmeticMesh, -4.0F, -1.0F, -2.0F, 8, 1, 4, 0.4F, makeSkin2(i, i2));
        PixelModelPrimitives.sprite(
            cosmeticMesh,
            PixelModelPrimitives.parseArt("g=f4c542 G=c8922a d=7df3ea D=2fb5b0", "G....G", ".g..g.", ".G..G.", "..gG..", "..dd..", "..dD.."),
            -3.0F,
            -1.4F,
            2.9F,
            0.5F
        );
        return new CosmeticModel().addPart(BODY, cosmeticMesh);
    }

    public static CosmeticModel bowTie() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.sprite(
            cosmeticMesh, PixelModelPrimitives.parseArt("r=c2242e R=e0424a d=8e1620 k=5c0e16", "Rd.dR", "rrkrr", "rd.dr"), -2.5F, -0.6F, 3.0F, 0.7F
        );
        return new CosmeticModel().addPart(BODY, cosmeticMesh);
    }

    public static CosmeticModel katana() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.sprite(
            cosmeticMesh,
            PixelModelPrimitives.parseArt(
                "k=3a3d48 h=7a1f2a H=a8323c g=f4c542 s=15161c S=2a2c38 c=c2242e",
                ".kk.",
                ".hH.",
                ".Hh.",
                ".hH.",
                ".Hh.",
                ".hH.",
                "gggg",
                ".sS.",
                ".ss.",
                ".sS.",
                ".cc.",
                ".ss.",
                ".sS.",
                ".ss.",
                ".ss.",
                ".sS.",
                ".ss.",
                ".ss.",
                ".sS.",
                ".ss.",
                ".ss.",
                ".gg."
            ),
            -2.0F,
            11.0F,
            1.0F,
            2.0F
        );
        return new CosmeticModel().hides(2).addPosedPart(BODY, cosmeticMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { BodyAccessoryCosmetics.writeValue156(_p0, _p1, _p2); })));
    }

    public static void straps(CosmeticMesh mesh, PixelModelPrimitives.Skin skin, int height) {
        for (int sideSign = 1; sideSign >= -1; sideSign -= 2) {
            mesh.push().scale(sideSign, 1.0F, 1.0F);
            mesh.push().translate(0.0F, 0.0F, 2.3F).scale(1.0F, 1.0F, 0.3F);
            PixelModelPrimitives.box(mesh, 2.0F, -height, 0.0F, 1, height, 1, skin);
            mesh.pop().push().translate(0.0F, 0.02F, 0.0F).scale(1.0F, 0.3F, 1.0F);
            PixelModelPrimitives.box(mesh, 2.0F, 0.0F, -2.4F, 1, 1, 5, skin);
            mesh.pop().pop();
        }
    }

    public static CosmeticModel jetpack() {
        CosmeticModel model = new CosmeticModel().hides(2);
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.Skin metalSkin = PixelModelPrimitives.tones(5988976, 9081763, 12173775);
        PixelModelPrimitives.Skin trimSkin = PixelModelPrimitives.tones(1776932, 2764087, 3882828);

        for (int tankSideSign = 1; tankSideSign >= -1; tankSideSign -= 2) {
            cosmeticMesh.push().scale(tankSideSign, 1.0F, 1.0F);
            PixelModelPrimitives.box(cosmeticMesh, 0.5F, -9.0F, -5.4F, 3, 8, 3, makeSkin3(metalSkin));
            PixelModelPrimitives.box(cosmeticMesh, 1.0F, -1.0F, -4.9F, 2, 1, 2, trimSkin);
            PixelModelPrimitives.box(cosmeticMesh, 1.0F, -10.0F, -4.9F, 2, 1, 2, trimSkin);
            cosmeticMesh.pop();
        }

        PixelModelPrimitives.box(cosmeticMesh, -1.0F, -7.0F, -4.4F, 2, 4, 2, trimSkin);
        cosmeticMesh.glow().push().translate(0.0F, 0.0F, -4.45F).scale(1.0F, 1.0F, 0.05F);
        PixelModelPrimitives.box(cosmeticMesh, -0.5F, -5.0F, 0.0F, 1, 2, 1, ((PixelModelPrimitives.Skin)((_p0, _p1, _p2, _p3, _p4) -> BodyAccessoryCosmetics.readValue242(_p0, _p1, _p2, _p3, _p4))));
        cosmeticMesh.pop().solid();
        straps(cosmeticMesh, trimSkin, 7);
        model.addPart(BODY, cosmeticMesh);
        int[] flameColors = new int[]{16774338, 16767050, 16751150, 15224874};

        for (int exhaustSideSign = 1; exhaustSideSign >= -1; exhaustSideSign -= 2) {
            float sideScale = exhaustSideSign;
            CosmeticMesh flameMesh = new CosmeticMesh().glow();
            PixelModelPrimitives.box(flameMesh, -1.0F, -4.0F, -1.0F, 2, 4, 2, makeSkin4(flameColors));
            model.addPosedPart(BODY, flameMesh, makePose(sideScale));
        }

        return model;
    }

    public static CosmeticModel backpack() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.Skin bodySkin = PixelModelPrimitives.tones(5913122, 8081968, 10119999);
        PixelModelPrimitives.Skin strapSkin = PixelModelPrimitives.tones(2890511, 4007702, 5321760);
        PixelModelPrimitives.box(
            cosmeticMesh,
            -3.0F,
            -9.0F,
            -5.4F,
            6,
            7,
            3,
            PixelModelPrimitives.on(
                bodySkin,
                1,
                PixelModelPrimitives.parseArt("l=a26f42 L=4a2f1b S=3d2716 y=f4c542", "llSSll", "llSSll", "llSSll", "LLyyLL", "..yy..", "..SS..", "......")
            )
        );

        for (int sideSign = 1; sideSign >= -1; sideSign -= 2) {
            cosmeticMesh.push().scale(sideSign, 1.0F, 1.0F);
            PixelModelPrimitives.box(cosmeticMesh, 3.0F, -9.0F, -5.0F, 1, 3, 2, PixelModelPrimitives.tones(4861723, 6964776, 8081968));
            cosmeticMesh.pop();
        }

        PixelModelPrimitives.Skin pocketSkin = PixelModelPrimitives.tones(8333866, 11549242, 13589071);
        PixelModelPrimitives.box(cosmeticMesh, -3.0F, -2.0F, -5.2F, 6, 2, 2, makeSkin5(pocketSkin));
        straps(cosmeticMesh, strapSkin, 7);
        return new CosmeticModel().hides(2).addPart(BODY, cosmeticMesh);
    }

    private static int lmb_backpack_0(PixelModelPrimitives.Skin pocketSkin, int face, int x, int y, int width, int height) {
        return (face == 4 || face == 5 || face == 1 || face == 0) && (x == 1 || x == 4)
            ? PixelModelPrimitives.rgb(4007702)
            : pocketSkin.at(face, x, y, width, height);
    }

    private static void lmb_jetpack_3(float side, Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        float flicker = 0.12F * PixelModelPrimitives.sin(inputs.timeSeconds * 23.0F + side * 1.7F)
            + 0.06F * PixelModelPrimitives.sin(inputs.timeSeconds * 41.0F + side);
        transform.translate(side * 2.0F, -10.0F, -3.9F)
            .scale(1.0F, Math.max(0.15F, 0.2F + 1.1F * inputs.airborneBlend + flicker * (0.4F + inputs.airborneBlend)), 1.0F);
    }

    private static int lmb_jetpack_2(int[] flameColors, int face, int x, int y, int width, int height) {
        return face == 4 ? 0 : PixelModelPrimitives.rgb(flameColors[face == 5 ? 3 : y]);
    }

    private static int lmb_jetpack_1(int face, int x, int y, int width, int height) {
        return face == 1 ? PixelModelPrimitives.rgb(y == 0 ? 12830719 : 8686591) : 0;
    }

    private static int lmb_jetpack_0(PixelModelPrimitives.Skin bodySkin, int face, int x, int y, int width, int height) {
        return face != 4 && face != 5
            ? (y == 1 ? PixelModelPrimitives.rgb(8686591) : (y == 6 ? PixelModelPrimitives.rgb(2764087) : bodySkin.at(face, x, y, width, height)))
            : bodySkin.at(face, x, y, width, height);
    }

    private static void lmb_katana_0(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        transform.translate(0.5F, -5.5F, -3.7F).rotateZ(PixelModelPrimitives.rad(32.0F));
    }

    private static int lmb_chain_0(int lightColor, int darkColor, int face, int x, int y, int width, int height) {
        return face != 4 && face != 5 ? (x % 2 == 0 ? lightColor : darkColor) : 0;
    }

    private static void lmb_scarf_1(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        float walkBlend = Math.min(1.0F, inputs.walkAnimationSpeed);
        transform.translate(2.0F, -1.6F, 3.1F)
            .rotateX(
                PixelModelPrimitives.rad(
                    -(3.0F + 12.0F * walkBlend + (2.0F + 5.0F * walkBlend) * PixelModelPrimitives.sin(inputs.timeSeconds * (1.8F + 4.0F * walkBlend)))
                )
            );
    }

    private static int lmb_scarf_0(
        int capColor, int upperStripeColor, int upperBaseColor, int lowerStripeColor, int lowerBaseColor, int face, int x, int y, int width, int height
    ) {
        if (face != 4 && face != 5) {
            boolean stripeColumn = x % 4 == 3;
            return y == 0 ? (stripeColumn ? upperStripeColor : upperBaseColor) : (stripeColumn ? lowerStripeColor : lowerBaseColor);
        } else {
            return capColor;
        }
    }

    public static PixelModelPrimitives.Skin makeSkin(int i, int i2, int i3, int i4, int i5) {
        return (_p0, _p1, _p2, _p3, _p4) -> BodyAccessoryCosmetics.readValue238(i, i2, i3, i4, i5, _p0, _p1, _p2, _p3, _p4);
    }

    public static PixelModelPrimitives.Skin makeSkin2(int i, int i2) {
        return (_p0, _p1, _p2, _p3, _p4) -> BodyAccessoryCosmetics.readValue239(i, i2, _p0, _p1, _p2, _p3, _p4);
    }

    public static PixelModelPrimitives.Skin makeSkin3(PixelModelPrimitives.Skin skin) {
        return (_p0, _p1, _p2, _p3, _p4) -> BodyAccessoryCosmetics.readValue241(skin, _p0, _p1, _p2, _p3, _p4);
    }

    public static PixelModelPrimitives.Skin makeSkin4(int[] ints) {
        return (_p0, _p1, _p2, _p3, _p4) -> BodyAccessoryCosmetics.readValue243(ints, _p0, _p1, _p2, _p3, _p4);
    }

    public static CosmeticModel.Pose makePose(float f) {
        return (_p0, _p1, _p2) -> { BodyAccessoryCosmetics.writeValue157(f, _p0, _p1, _p2); };
    }

    public static PixelModelPrimitives.Skin makeSkin5(PixelModelPrimitives.Skin skin) {
        return (_p0, _p1, _p2, _p3, _p4) -> BodyAccessoryCosmetics.readValue244(skin, _p0, _p1, _p2, _p3, _p4);
    }

    public static int readValue238(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10) {
        return lmb_scarf_0(i, i2, i3, i4, i5, i6, i7, i8, i9, i10);
    }

    public static void writeValue155(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_scarf_1(matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue239(int i, int i2, int i3, int i4, int i5, int i6, int i7) {
        return lmb_chain_0(i, i2, i3, i4, i5, i6, i7);
    }

    public static void writeValue156(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_katana_0(matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue241(PixelModelPrimitives.Skin skin, int i, int i2, int i3, int i4, int i5) {
        return lmb_jetpack_0(skin, i, i2, i3, i4, i5);
    }

    public static int readValue242(int i, int i2, int i3, int i4, int i5) {
        return lmb_jetpack_1(i, i2, i3, i4, i5);
    }

    public static int readValue243(int[] ints, int i, int i2, int i3, int i4, int i5) {
        return lmb_jetpack_2(ints, i, i2, i3, i4, i5);
    }

    public static void writeValue157(float f, Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_jetpack_3(f, matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue244(PixelModelPrimitives.Skin skin, int i, int i2, int i3, int i4, int i5) {
        return lmb_backpack_0(skin, i, i2, i3, i4, i5);
    }

    static {
        CosmeticModel.Anchor body = CosmeticModel.Anchor.BODY;
        BODY = body;
    }

}
