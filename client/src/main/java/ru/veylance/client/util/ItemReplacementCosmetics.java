package ru.veylance.client.util;
import ru.veylance.client.cosmetic.CosmeticMesh;
import ru.veylance.client.cosmetic.CosmeticModel;
import ru.veylance.client.cosmetic.CosmeticPoseInputs;

import org.joml.Matrix4f;

public final class ItemReplacementCosmetics {
    private static final CosmeticModel.Anchor ROOT;
    private static final float TWO_PI = (float) (Math.PI * 2);

    private ItemReplacementCosmetics() {
    }

    public static CosmeticModel idol() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.Skin goldSkin = PixelModelPrimitives.tones(13144618, 16041282, 16773286);
        PixelModelPrimitives.box(
            cosmeticMesh,
            -3.0F,
            1.0F,
            -2.0F,
            6,
            5,
            4,
            PixelModelPrimitives.on(goldSkin, 0, PixelModelPrimitives.parseArt("e=24c27a G=9a6c1a", "......", ".e..e.", "......", ".GGGG.", "......"))
        );
        PixelModelPrimitives.box(
            cosmeticMesh,
            -2.0F,
            -6.0F,
            -1.5F,
            4,
            7,
            3,
            PixelModelPrimitives.on(goldSkin, 0, PixelModelPrimitives.parseArt("G=9a6c1a e=24c27a", "....", ".ee.", ".ee.", "....", "GGGG", "....", "GGGG"))
        );

        for (int sideSign = 1; sideSign >= -1; sideSign -= 2) {
            cosmeticMesh.push().scale(sideSign, 1.0F, 1.0F);
            PixelModelPrimitives.box(cosmeticMesh, 2.0F, -3.0F, -1.0F, 2, 3, 2, goldSkin);
            PixelModelPrimitives.box(cosmeticMesh, 4.0F, -1.0F, -1.0F, 1, 3, 2, goldSkin);
            cosmeticMesh.pop();
        }

        return new CosmeticModel().addPart(ROOT, cosmeticMesh);
    }

    public static CosmeticModel heart() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.sprite(
            cosmeticMesh,
            PixelModelPrimitives.parseArt(
                "r=e8364f R=ff8a9a d=b01f3a w=ffe1e6", ".rr...rr.", "rwRr.rrrr", "rRrrrrrrr", "rrrrrrrrd", ".rrrrrrd.", "..rrrrd..", "...rrd...", "....d...."
            ),
            -4.5F,
            4.0F,
            1.5F,
            3.0F
        );
        return new CosmeticModel().addPosedPart(ROOT, cosmeticMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { ItemReplacementCosmetics.writeValue204(_p0, _p1, _p2); })));
    }

    public static CosmeticModel ankh() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.sprite(
            cosmeticMesh,
            PixelModelPrimitives.parseArt(
                "g=f4c542 G=c8922a y=fff0a6",
                "..yyg..",
                ".yg.gG.",
                ".g...G.",
                ".gg.gG.",
                "..ggG..",
                "yyggggg",
                "gggggGG",
                "..ggG..",
                "..ggG..",
                "..ggG..",
                "..gGG.."
            ),
            -3.5F,
            5.5F,
            1.0F,
            2.0F
        );
        return new CosmeticModel().addPart(ROOT, cosmeticMesh);
    }

    private static CosmeticMesh appleMesh(PixelModelPrimitives.Skin skin) {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.box(cosmeticMesh, -3.0F, -4.0F, -3.0F, 6, 6, 6, skin);
        PixelModelPrimitives.box(cosmeticMesh, -2.0F, -5.0F, -2.0F, 4, 1, 4, skin);
        PixelModelPrimitives.box(cosmeticMesh, -2.0F, 2.0F, -2.0F, 4, 1, 4, makeSkin6(skin));
        PixelModelPrimitives.box(cosmeticMesh, -0.5F, 2.0F, -0.5F, 1, 3, 1, PixelModelPrimitives.tones(4861723, 6964776, 8804655));
        PixelModelPrimitives.box(cosmeticMesh, 0.5F, 4.0F, -0.5F, 2, 1, 1, PixelModelPrimitives.tones(3111468, 5025599, 8115038));
        return cosmeticMesh;
    }

    public static CosmeticModel goldenApple() {
        return new CosmeticModel().addPart(ROOT, appleMesh(PixelModelPrimitives.tones(13144618, 16041282, 16773286)));
    }

    public static CosmeticModel enchantedApple() {
        CosmeticModel model = new CosmeticModel().addPart(ROOT, appleMesh(PixelModelPrimitives.tones(8078276, 10906623, 14727423)));
        CosmeticMesh glowShellMesh = new CosmeticMesh().glow();
        PixelModelPrimitives.boxInflated(glowShellMesh, -3.0F, -4.0F, -3.0F, 6, 6, 6, 0.6F, ((PixelModelPrimitives.Skin)((_p0, _p1, _p2, _p3, _p4) -> ItemReplacementCosmetics.readValue304(_p0, _p1, _p2, _p3, _p4))));
        model.addPosedPart(ROOT, glowShellMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { ItemReplacementCosmetics.writeValue205(_p0, _p1, _p2); })));

        for (int sparkIndex = 0; sparkIndex < 3; sparkIndex++) {
            float orbitPhase = sparkIndex * (float) (Math.PI * 2) / 3.0F;
            float tiltDegrees = 25 + sparkIndex * 40;
            CosmeticMesh sparkMesh = new CosmeticMesh().glow();
            PixelModelPrimitives.box(sparkMesh, -0.5F, -0.5F, -0.5F, 1, 1, 1, ((PixelModelPrimitives.Skin)((_p0, _p1, _p2, _p3, _p4) -> ItemReplacementCosmetics.readValue305(_p0, _p1, _p2, _p3, _p4))));
            model.addPosedPart(ROOT, sparkMesh, makePose3(tiltDegrees, orbitPhase));
        }

        return model;
    }

    public static CosmeticModel crystal() {
        CosmeticModel model = new CosmeticModel();
        CosmeticMesh baseMesh = new CosmeticMesh();
        PixelModelPrimitives.box(baseMesh, -3.0F, -8.0F, -3.0F, 6, 1, 6, PixelModelPrimitives.tones(1841190, 2761784, 3813712));
        PixelModelPrimitives.box(baseMesh, -2.0F, -7.0F, -2.0F, 4, 1, 4, PixelModelPrimitives.tones(2761784, 3813712, 5063272));
        model.addPart(ROOT, baseMesh);
        CosmeticMesh crystalMesh = new CosmeticMesh().translucent();
        PixelModelPrimitives.Skin crystalSkin = ((PixelModelPrimitives.Skin)((_p0, _p1, _p2, _p3, _p4) -> ItemReplacementCosmetics.readValue306(_p0, _p1, _p2, _p3, _p4)));
        PixelModelPrimitives.box(crystalMesh, -1.0F, -5.0F, -1.0F, 2, 1, 2, crystalSkin);
        PixelModelPrimitives.box(crystalMesh, -2.0F, -4.0F, -2.0F, 4, 2, 4, crystalSkin);
        PixelModelPrimitives.box(crystalMesh, -3.0F, -2.0F, -3.0F, 6, 3, 6, crystalSkin);
        PixelModelPrimitives.box(crystalMesh, -2.0F, 1.0F, -2.0F, 4, 2, 4, crystalSkin);
        PixelModelPrimitives.box(crystalMesh, -1.0F, 3.0F, -1.0F, 2, 1, 2, crystalSkin);
        crystalMesh.glow();
        PixelModelPrimitives.box(crystalMesh, -1.0F, -2.0F, -1.0F, 2, 3, 2, ((PixelModelPrimitives.Skin)((_p0, _p1, _p2, _p3, _p4) -> ItemReplacementCosmetics.readValue307(_p0, _p1, _p2, _p3, _p4))));
        model.addPosedPart(ROOT, crystalMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { ItemReplacementCosmetics.writeValue207(_p0, _p1, _p2); })));
        return model;
    }

    public static CosmeticModel anchor() {
        CosmeticModel model = new CosmeticModel();
        PixelModelPrimitives.Skin blockSkin = PixelModelPrimitives.tones(1841190, 2761784, 3813712);
        int edgeColor = PixelModelPrimitives.rgb(1183514);
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.box(cosmeticMesh, -8.0F, -8.0F, -8.0F, 16, 16, 16, makeSkin7(edgeColor, blockSkin));
        model.addPart(ROOT, cosmeticMesh);
        PixelModelPrimitives.Art runeArt = PixelModelPrimitives.parseArt(
            "c=a99bff C=e6e0ff", "..cCCc..", ".c....c.", "c..cc..C", "C.c..c.C", "C.c..c.c", "c..cc..c", ".c....c.", "..cCCc.."
        );
        CosmeticMesh runeMesh = new CosmeticMesh().glow();

        for (int faceIndex = 0; faceIndex < 4; faceIndex++) {
            runeMesh.push().rotateYDegrees(faceIndex * 90);
            PixelModelPrimitives.sprite(runeMesh, runeArt, -4.0F, 4.0F, 8.05F, 0.05F);
            runeMesh.pop();
        }

        runeMesh.push().translate(0.0F, 8.03F, 0.0F).scale(1.0F, 0.02F, 1.0F);
        PixelModelPrimitives.box(runeMesh, -6.0F, 0.0F, -6.0F, 12, 1, 12, ((PixelModelPrimitives.Skin)((_p0, _p1, _p2, _p3, _p4) -> ItemReplacementCosmetics.readROOT(_p0, _p1, _p2, _p3, _p4))));
        runeMesh.pop();
        model.addPart(ROOT, runeMesh);
        return model;
    }

    private static int lmb_anchor_1(int face, int x, int y, int width, int height) {
        return face != 4 ? 0 : PixelModelPrimitives.rgb((x * 5 + y * 3 + x * y) % 7 < 2 ? 15130879 : ((x + y) % 2 == 0 ? 9071615 : 6965472));
    }

    private static int lmb_anchor_0(int edgeColor, PixelModelPrimitives.Skin blockSkin, int face, int x, int y, int width, int height) {
        return x != 0 && y != 0 && x != width - 1 && y != height - 1
            ? (face == 4 && x > 1 && y > 1 && x < 14 && y < 14 ? PixelModelPrimitives.rgb(723218) : blockSkin.at(face, x, y, width, height))
            : edgeColor;
    }

    private static void lmb_crystal_2(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        transform.translate(0.0F, 1.5F + 0.6F * PixelModelPrimitives.sin(inputs.timeSeconds * 2.0F), 0.0F).rotateY(inputs.timeSeconds * 1.3F);
    }

    private static int lmb_crystal_1(int face, int x, int y, int width, int height) {
        return PixelModelPrimitives.rgb(16773375);
    }

    private static int lmb_crystal_0(int face, int x, int y, int width, int height) {
        return (face != 4 && (x != 0 || y != 0) ? ((x + y) % 2 == 0 ? 15231999 : 12864480) : 16767487) | -939524096;
    }

    private static void lmb_enchantedApple_3(float tiltDegrees, float orbitPhase, Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        transform.translate(0.0F, -1.0F, 0.0F)
            .rotateZ(PixelModelPrimitives.rad(tiltDegrees))
            .rotateY(inputs.timeSeconds * 2.2F + orbitPhase)
            .translate(5.5F, 0.0F, 0.0F);
    }

    private static int lmb_enchantedApple_2(int face, int x, int y, int width, int height) {
        return PixelModelPrimitives.rgb(16774399);
    }

    private static void lmb_enchantedApple_1(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        transform.scale(1.0F + 0.04F * PixelModelPrimitives.sin(inputs.timeSeconds * 3.0F));
    }

    private static int lmb_enchantedApple_0(int face, int x, int y, int width, int height) {
        return (x + y) % 3 == 0 ? 1727058175 : 818387967;
    }

    private static int lmb_apple_0(PixelModelPrimitives.Skin appleSkin, int face, int x, int y, int width, int height) {
        return face == 4 && x > 0 && x < 3 && y > 0 && y < 3 ? appleSkin.at(5, x, y, width, height) : appleSkin.at(face, x, y, width, height);
    }

    private static void lmb_heart_0(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        float beatPhase = inputs.timeSeconds * 1.2F % 1.0F;
        transform.scale(1.0F + 0.08F * (float)Math.exp(-beatPhase * 9.0F) + 0.05F * (float)Math.exp(-Math.abs(beatPhase - 0.22F) * 14.0F));
    }

    public static PixelModelPrimitives.Skin makeSkin6(PixelModelPrimitives.Skin skin) {
        return (_p0, _p1, _p2, _p3, _p4) -> ItemReplacementCosmetics.readValue303(skin, _p0, _p1, _p2, _p3, _p4);
    }

    public static CosmeticModel.Pose makePose3(float f, float f2) {
        return (_p0, _p1, _p2) -> { ItemReplacementCosmetics.writeValue206(f, f2, _p0, _p1, _p2); };
    }

    public static PixelModelPrimitives.Skin makeSkin7(int i, PixelModelPrimitives.Skin skin) {
        return (_p0, _p1, _p2, _p3, _p4) -> ItemReplacementCosmetics.readValue309(i, skin, _p0, _p1, _p2, _p3, _p4);
    }

    public static void writeValue204(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_heart_0(matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue303(PixelModelPrimitives.Skin skin, int i, int i2, int i3, int i4, int i5) {
        return lmb_apple_0(skin, i, i2, i3, i4, i5);
    }

    public static int readValue304(int i, int i2, int i3, int i4, int i5) {
        return lmb_enchantedApple_0(i, i2, i3, i4, i5);
    }

    public static void writeValue205(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_enchantedApple_1(matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue305(int i, int i2, int i3, int i4, int i5) {
        return lmb_enchantedApple_2(i, i2, i3, i4, i5);
    }

    public static void writeValue206(float f, float f2, Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_enchantedApple_3(f, f2, matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue306(int i, int i2, int i3, int i4, int i5) {
        return lmb_crystal_0(i, i2, i3, i4, i5);
    }

    public static int readValue307(int i, int i2, int i3, int i4, int i5) {
        return lmb_crystal_1(i, i2, i3, i4, i5);
    }

    public static void writeValue207(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_crystal_2(matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue309(int i, PixelModelPrimitives.Skin skin, int i2, int i3, int i4, int i5, int i6) {
        return lmb_anchor_0(i, skin, i2, i3, i4, i5, i6);
    }

    public static int readROOT(int i, int i2, int i3, int i4, int i5) {
        return lmb_anchor_1(i, i2, i3, i4, i5);
    }

    static {
        CosmeticModel.Anchor root = CosmeticModel.Anchor.ROOT;
        ROOT = root;
    }

}
