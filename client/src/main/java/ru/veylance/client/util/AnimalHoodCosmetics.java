package ru.veylance.client.util;
import ru.veylance.client.cosmetic.CosmeticMesh;
import ru.veylance.client.cosmetic.CosmeticModel;
import ru.veylance.client.cosmetic.CosmeticPoseInputs;

import org.joml.Matrix4f;

public final class AnimalHoodCosmetics {
    private static final CosmeticModel.Anchor HEAD;
    private static final float ratio752 = 8.5F;
    private static final float ratio753 = 0.8F;

    private AnimalHoodCosmetics() {
    }

    private static void addHood(CosmeticMesh mesh, PixelModelPrimitives.Skin skin, PixelModelPrimitives.Art faceArt) {
        PixelModelPrimitives.boxInflated(mesh, -4.0F, 0.0F, -4.0F, 8, 8, 8, 0.8F, makeSkin29(faceArt, skin));
    }

    public static CosmeticModel bear() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.Skin furSkin = PixelModelPrimitives.tones(5913122, 8016434, 9857604);
        PixelModelPrimitives.Skin muzzleSkin = PixelModelPrimitives.tones(12096618, 13939850, 15257512);
        addHood(cosmeticMesh, furSkin, PixelModelPrimitives.parseArt("k=1a1210", "........", ".k....k.", "........"));
        PixelModelPrimitives.box(
            cosmeticMesh, -2.0F, 5.3F, 4.8F, 4, 2, 1, PixelModelPrimitives.on(muzzleSkin, 0, PixelModelPrimitives.parseArt("k=1a1210", ".kk.", "...."))
        );

        for (int sideSign = 1; sideSign >= -1; sideSign -= 2) {
            cosmeticMesh.push().scale(sideSign, 1.0F, 1.0F);
            PixelModelPrimitives.box(
                cosmeticMesh, 2.4F, 8.2F, -1.0F, 3, 3, 2, PixelModelPrimitives.on(furSkin, 0, PixelModelPrimitives.parseArt("p=d4b48a", "...", ".p.", ".p."))
            );
            cosmeticMesh.pop();
        }

        return new CosmeticModel().hides(1).addPart(HEAD, cosmeticMesh);
    }

    public static CosmeticModel fox() {
        CosmeticModel model = new CosmeticModel().hides(1);
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.Skin furSkin = PixelModelPrimitives.tones(12079130, 14708768, 16291388);
        PixelModelPrimitives.Skin muzzleSkin = PixelModelPrimitives.tones(14209736, 16052456, 16777215);
        addHood(
            cosmeticMesh,
            furSkin,
            PixelModelPrimitives.parseArt(
                "k=1a1210 w=f4f0e8 W=ffffff", "........", ".k....k.", "w......w", "W......W", "W......W", "w......w", "w......w", "........"
            )
        );
        PixelModelPrimitives.box(
            cosmeticMesh, -2.0F, 5.3F, 4.8F, 4, 2, 2, PixelModelPrimitives.on(muzzleSkin, 0, PixelModelPrimitives.parseArt("k=1a1210", ".kk.", "...."))
        );
        model.addPart(HEAD, cosmeticMesh);
        PixelModelPrimitives.Art earArt = PixelModelPrimitives.parseArt("k=1a1210 o=e07020 O=f8963c d=b8501a w=f4f0e8", "..k.", ".dOk", "dOwo", "dOwo", "dOOo");

        for (int sideSign = 1; sideSign >= -1; sideSign -= 2) {
            float sideScale = sideSign;
            CosmeticMesh cosmeticMesh2 = new CosmeticMesh();
            cosmeticMesh2.scale(sideScale, 1.0F, 1.0F);
            PixelModelPrimitives.sprite(cosmeticMesh2, earArt, -2.0F, 5.0F, 1.0F, 2.0F);
            model.addPosedPart(HEAD, cosmeticMesh2, makePose19(sideScale));
        }

        return model;
    }

    public static CosmeticModel sheep() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.Skin woolSkin = PixelModelPrimitives.tones(13948108, 15790314, 16777215);
        PixelModelPrimitives.Skin earSkin = PixelModelPrimitives.tones(13150344, 14993576, 16047296);
        addHood(cosmeticMesh, woolSkin, PixelModelPrimitives.parseArt("k=1a1210 f=e4c8a8 F=f4dcc0 p=e89aa8 w=ffffff", "........", "..kFFk..", "..fppf.."));
        PixelModelPrimitives.box(cosmeticMesh, -3.0F, 8.8F, -3.0F, 6, 1, 6, woolSkin);
        PixelModelPrimitives.box(cosmeticMesh, -1.0F, 9.8F, -2.0F, 3, 1, 3, woolSkin);
        PixelModelPrimitives.box(cosmeticMesh, -4.0F, 6.0F, -5.8F, 8, 3, 1, woolSkin);

        for (int sideSign = 1; sideSign >= -1; sideSign -= 2) {
            cosmeticMesh.push().scale(sideSign, 1.0F, 1.0F);
            PixelModelPrimitives.box(cosmeticMesh, 4.8F, 2.0F, -2.0F, 1, 4, 5, woolSkin);
            cosmeticMesh.translate(4.6F, 6.6F, 0.0F).rotateZDegrees(-24.0F);
            PixelModelPrimitives.box(cosmeticMesh, 0.0F, -1.0F, -1.0F, 3, 1, 2, earSkin);
            cosmeticMesh.pop();
        }

        return new CosmeticModel().hides(1).addPart(HEAD, cosmeticMesh);
    }

    public static CosmeticModel axolotl() {
        CosmeticModel model = new CosmeticModel().hides(1);
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.Skin skin = PixelModelPrimitives.tones(14715560, 16033472, 16763098);
        addHood(cosmeticMesh, skin, PixelModelPrimitives.parseArt("k=2a1820 d=d06a90", "........", "k......k", "..dddd.."));
        model.addPart(HEAD, cosmeticMesh);
        PixelModelPrimitives.Art gillArt = PixelModelPrimitives.parseArt("m=c2408a M=e060a8 p=f48cc4", "..mM.", ".mMMp", "mMMp.", ".mp..");

        for (int sideSign = 1; sideSign >= -1; sideSign -= 2) {
            for (int gillIndex = 0; gillIndex < 3; gillIndex++) {
                float sideScale = sideSign;
                float baseAngleDegrees = 46 - gillIndex * 38;
                float phaseOffset = gillIndex * 0.7F;
                float gillY = 7.2F - gillIndex * 2.1F;
                CosmeticMesh cosmeticMesh2 = new CosmeticMesh();
                cosmeticMesh2.scale(sideScale, 1.0F, 1.0F);
                PixelModelPrimitives.sprite(cosmeticMesh2, gillArt, 0.0F, 2.0F, 0.5F, 1.0F);
                model.addPosedPart(HEAD, cosmeticMesh2, makePose20(sideScale, gillY, baseAngleDegrees, phaseOffset));
            }
        }

        return model;
    }

    public static CosmeticModel frog() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.Skin greenSkin = PixelModelPrimitives.tones(4165422, 5813564, 8311642);
        PixelModelPrimitives.Skin bellySkin = PixelModelPrimitives.tones(12570736, 14477968, 15923384);
        PixelModelPrimitives.box(
            cosmeticMesh,
            -5.0F,
            0.0F,
            -5.0F,
            10,
            3,
            10,
            PixelModelPrimitives.on(
                PixelModelPrimitives.on(greenSkin, 0, PixelModelPrimitives.parseArt("k=1d3a16 p=f29ab0 b=dcea90", "..........", "pkkkkkkkkp", "bbbbbbbbbb")),
                4,
                PixelModelPrimitives.parseArt(
                    "d=2f7a24",
                    "..........",
                    "..dd......",
                    "..dd...d..",
                    "..........",
                    ".....d....",
                    ".d........",
                    "......dd..",
                    "......dd..",
                    "..d.......",
                    ".........."
                )
            )
        );

        for (int sideSign = 1; sideSign >= -1; sideSign -= 2) {
            cosmeticMesh.push().scale(sideSign, 1.0F, 1.0F);
            PixelModelPrimitives.box(
                cosmeticMesh,
                1.5F,
                3.0F,
                1.5F,
                3,
                3,
                3,
                PixelModelPrimitives.on(greenSkin, 0, PixelModelPrimitives.parseArt("w=ffffff k=14141a", "...", "wkw", "wkw"))
            );
            PixelModelPrimitives.box(
                cosmeticMesh, 2.5F, -2.0F, 4.6F, 2, 2, 1, PixelModelPrimitives.on(greenSkin, 0, PixelModelPrimitives.parseArt("b=dcea90", "..", "bb"))
            );
            PixelModelPrimitives.box(cosmeticMesh, 4.2F, 0.0F, -5.4F, 2, 2, 4, greenSkin);
            cosmeticMesh.pop();
        }

        PixelModelPrimitives.box(cosmeticMesh, -3.0F, 0.0F, 5.0F, 6, 1, 1, bellySkin);
        return new CosmeticModel().hides(1).addPosedPart(HEAD, cosmeticMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { AnimalHoodCosmetics.writeValue892(_p0, _p1, _p2); })));
    }

    public static CosmeticModel duck() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.Skin featherSkin = PixelModelPrimitives.tones(14723072, 16765470, 16771434);
        PixelModelPrimitives.Skin wingSkin = PixelModelPrimitives.tones(13670912, 15777296, 16767050);
        PixelModelPrimitives.Skin beakSkin = PixelModelPrimitives.tones(14181402, 16090655, 16754250);
        PixelModelPrimitives.box(cosmeticMesh, -3.0F, 0.0F, -4.0F, 6, 4, 8, featherSkin);
        PixelModelPrimitives.box(cosmeticMesh, -2.0F, 3.0F, -5.0F, 4, 3, 1, featherSkin);
        PixelModelPrimitives.box(cosmeticMesh, -1.0F, 5.0F, -6.0F, 2, 2, 1, featherSkin);
        PixelModelPrimitives.box(
            cosmeticMesh,
            -2.0F,
            3.0F,
            0.0F,
            4,
            4,
            4,
            PixelModelPrimitives.on(featherSkin, 0, PixelModelPrimitives.parseArt("k=14141a w=ffffff", "....", "k..k", "....", "...."))
        );
        PixelModelPrimitives.box(cosmeticMesh, -1.5F, 4.0F, 4.0F, 3, 1, 2, beakSkin);

        for (int sideSign = 1; sideSign >= -1; sideSign -= 2) {
            cosmeticMesh.push().scale(sideSign, 1.0F, 1.0F);
            PixelModelPrimitives.box(cosmeticMesh, 3.0F, 1.0F, -3.0F, 1, 2, 5, wingSkin);
            cosmeticMesh.pop();
        }

        return new CosmeticModel().hides(1).addPosedPart(HEAD, cosmeticMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { AnimalHoodCosmetics.writeValue893(_p0, _p1, _p2); })));
    }

    public static CosmeticModel slime() {
        CosmeticModel model = new CosmeticModel().hides(1);
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.box(cosmeticMesh, -2.0F, 1.0F, -2.0F, 4, 3, 4, PixelModelPrimitives.tones(4165422, 5813564, 8311642));
        PixelModelPrimitives.Art faceArt = PixelModelPrimitives.parseArt("k=1d3a16", "........", "........", ".kk..kk.", ".kk..kk.", "....k...", "........");
        cosmeticMesh.push().translate(0.0F, 0.0F, 4.02F).scale(1.0F, 1.0F, 0.02F);
        PixelModelPrimitives.box(cosmeticMesh, -4.0F, 0.0F, 0.0F, 8, 6, 1, makeSkin30(faceArt));
        cosmeticMesh.pop();
        CosmeticMesh shellMesh = new CosmeticMesh().translucent();
        PixelModelPrimitives.Skin shellSkin = PixelModelPrimitives.tones(5813564, 8311642, 11071626);
        PixelModelPrimitives.box(shellMesh, -4.0F, 0.0F, -4.0F, 8, 6, 8, makeSkin31(shellSkin));
        CosmeticModel.Pose bouncePose = ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { AnimalHoodCosmetics.writeValue894(_p0, _p1, _p2); }));
        model.addPosedPart(HEAD, cosmeticMesh, bouncePose);
        model.addPosedPart(HEAD, shellMesh, bouncePose);
        return model;
    }

    private static void lmb_slime_2(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        float squash = PixelModelPrimitives.sin(inputs.timeSeconds * 3.1F) * (0.04F + 0.05F * Math.min(1.0F, inputs.walkAnimationSpeed));
        transform.translate(0.0F, 8.5F, 0.0F).scale(1.0F + squash, 1.0F - 1.6F * squash, 1.0F + squash);
    }

    private static int lmb_slime_1(PixelModelPrimitives.Skin shellSkin, int face, int x, int y, int width, int height) {
        return shellSkin.at(face, x, y, width, height) & 16777215 | -1946157056;
    }

    private static int lmb_slime_0(PixelModelPrimitives.Art faceArt, int face, int x, int y, int width, int height) {
        return face == 0 ? faceArt.at(x, y) : 0;
    }

    private static void lmb_duck_0(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        transform.translate(0.0F, 8.5F, 0.0F)
            .rotateZ(PixelModelPrimitives.rad(5.0F * PixelModelPrimitives.sin(inputs.timeSeconds * 1.6F)))
            .rotateX(PixelModelPrimitives.rad(3.0F * PixelModelPrimitives.sin(inputs.timeSeconds * 2.3F)));
    }

    private static void lmb_frog_0(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        float pulse = PixelModelPrimitives.sin(inputs.timeSeconds * 2.1F);
        transform.translate(0.0F, 8.5F, 0.0F).scale(1.0F + 0.02F * pulse, 1.0F + 0.07F * pulse, 1.0F + 0.02F * pulse);
    }

    private static void lmb_axolotl_0(
        float side, float gillY, float baseAngleDegrees, float phaseOffset, Matrix4f transform, CosmeticPoseInputs inputs, float[] state
    ) {
        transform.translate(side * 4.6F, gillY, -1.0F)
            .rotateY(PixelModelPrimitives.rad(-side * 24.0F))
            .rotateZ(PixelModelPrimitives.rad(side * (baseAngleDegrees + 7.0F * PixelModelPrimitives.sin(inputs.timeSeconds * 2.3F - phaseOffset))));
    }

    private static void lmb_fox_0(float side, Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        float twitchPhase = (inputs.timeSeconds * 0.27F + (side > 0.0F ? 0.0F : 0.5F)) % 1.0F;
        float earTwitchDegrees = twitchPhase < 0.08F ? 12.0F * PixelModelPrimitives.sin(twitchPhase / 0.08F * 6.2832F) : 0.0F;
        transform.translate(side * 3.0F, 8.6F, 0.0F).rotateZ(PixelModelPrimitives.rad(-side * (6.0F + earTwitchDegrees)));
    }

    private static int lmb_hood_0(PixelModelPrimitives.Art faceArt, PixelModelPrimitives.Skin hoodSkin, int face, int x, int y, int width, int height) {
        if (face == 5) {
            return 0;
        }

        if (face == 0) {
            if (y >= 3 && x >= 1 && x <= 6) {
                return 0;
            }

            int artColor = faceArt.at(x, y);
            if (artColor != 0) {
                return artColor;
            }
        }

        return hoodSkin.at(face, x, y, width, height);
    }

    public static PixelModelPrimitives.Skin makeSkin29(PixelModelPrimitives.Art art, PixelModelPrimitives.Skin skin) {
        return (_p0, _p1, _p2, _p3, _p4) -> AnimalHoodCosmetics.readValue1183(art, skin, _p0, _p1, _p2, _p3, _p4);
    }

    public static CosmeticModel.Pose makePose19(float f) {
        return (_p0, _p1, _p2) -> { AnimalHoodCosmetics.writeValue889(f, _p0, _p1, _p2); };
    }

    public static CosmeticModel.Pose makePose20(float f, float f2, float f3, float f4) {
        return (_p0, _p1, _p2) -> { AnimalHoodCosmetics.writeValue890(f, f2, f3, f4, _p0, _p1, _p2); };
    }

    public static PixelModelPrimitives.Skin makeSkin30(PixelModelPrimitives.Art art) {
        return (_p0, _p1, _p2, _p3, _p4) -> AnimalHoodCosmetics.readValue1184(art, _p0, _p1, _p2, _p3, _p4);
    }

    public static PixelModelPrimitives.Skin makeSkin31(PixelModelPrimitives.Skin skin) {
        return (_p0, _p1, _p2, _p3, _p4) -> AnimalHoodCosmetics.readValue1185(skin, _p0, _p1, _p2, _p3, _p4);
    }

    public static int readValue1183(PixelModelPrimitives.Art art, PixelModelPrimitives.Skin skin, int i, int i2, int i3, int i4, int i5) {
        return lmb_hood_0(art, skin, i, i2, i3, i4, i5);
    }

    public static void writeValue889(float f, Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_fox_0(f, matrix, cosmeticPoseInputs, floats);
    }

    public static void writeValue890(float f, float f2, float f3, float f4, Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_axolotl_0(f, f2, f3, f4, matrix, cosmeticPoseInputs, floats);
    }

    public static void writeValue892(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_frog_0(matrix, cosmeticPoseInputs, floats);
    }

    public static void writeValue893(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_duck_0(matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue1184(PixelModelPrimitives.Art art, int i, int i2, int i3, int i4, int i5) {
        return lmb_slime_0(art, i, i2, i3, i4, i5);
    }

    public static int readValue1185(PixelModelPrimitives.Skin skin, int i, int i2, int i3, int i4, int i5) {
        return lmb_slime_1(skin, i, i2, i3, i4, i5);
    }

    public static void writeValue894(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_slime_2(matrix, cosmeticPoseInputs, floats);
    }

    static {
        CosmeticModel.Anchor head = CosmeticModel.Anchor.HEAD;
        HEAD = head;
    }

}
