package ru.veylance.client.util;
import ru.veylance.client.cosmetic.CosmeticMesh;
import ru.veylance.client.cosmetic.CosmeticModel;
import ru.veylance.client.cosmetic.CosmeticPoseInputs;

import org.joml.Matrix4f;

public final class HeadAccessoryCosmetics {
    private static final CosmeticModel.Anchor HEAD;
    private static final float ratio751 = 8.5F;

    private HeadAccessoryCosmetics() {
    }

    public static CosmeticModel halo() {
        CosmeticMesh glowMesh = new CosmeticMesh().glow();
        PixelModelPrimitives.Skin glowSkin = ((PixelModelPrimitives.Skin)((_p0, _p1, _p2, _p3, _p4) -> HeadAccessoryCosmetics.readValue590(_p0, _p1, _p2, _p3, _p4)));
        PixelModelPrimitives.box(glowMesh, -4.0F, 0.0F, 3.0F, 8, 1, 1, glowSkin);
        PixelModelPrimitives.box(glowMesh, -4.0F, 0.0F, -4.0F, 8, 1, 1, glowSkin);
        PixelModelPrimitives.box(glowMesh, -4.0F, 0.0F, -3.0F, 1, 1, 6, glowSkin);
        PixelModelPrimitives.box(glowMesh, 3.0F, 0.0F, -3.0F, 1, 1, 6, glowSkin);
        return new CosmeticModel().addPosedPart(HEAD, glowMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { HeadAccessoryCosmetics.writeValue435(_p0, _p1, _p2); })));
    }

    public static CosmeticModel crown() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.Art frontArt = PixelModelPrimitives.parseArt(
            "y=fff0a6 g=f4c542 G=c8922a r=e02b4a b=3d7bff e=24c27a", "y..yy..y", "gg.gg.gg", "gggggggg", "GrGGbGGr"
        );
        PixelModelPrimitives.Art sideArt = PixelModelPrimitives.parseArt(
            "y=fff0a6 g=f4c542 G=c8922a r=e02b4a b=3d7bff e=24c27a", "..yy..", "g.gg.g", "gggggg", "GGeGGG"
        );
        PixelModelPrimitives.sprite(cosmeticMesh, frontArt, -4.0F, 4.0F, 4.0F, 1.0F);
        PixelModelPrimitives.sprite(cosmeticMesh, frontArt, -4.0F, 4.0F, -3.0F, 1.0F);
        cosmeticMesh.push().rotateYDegrees(90.0F);
        PixelModelPrimitives.sprite(cosmeticMesh, sideArt, -3.0F, 4.0F, 4.0F, 1.0F);
        cosmeticMesh.pop().push().rotateYDegrees(-90.0F);
        PixelModelPrimitives.sprite(cosmeticMesh, sideArt, -3.0F, 4.0F, 4.0F, 1.0F);
        cosmeticMesh.pop();
        PixelModelPrimitives.box(cosmeticMesh, -3.0F, 0.0F, -3.0F, 6, 2, 6, PixelModelPrimitives.tones(7212831, 9836587, 12068410));
        return new CosmeticModel().addPosedPart(HEAD, cosmeticMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { HeadAccessoryCosmetics.writeValue436(_p0, _p1, _p2); })));
    }

    public static CosmeticModel horns() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();

        for (int sideSign = 1; sideSign >= -1; sideSign -= 2) {
            cosmeticMesh.push().scale(sideSign, 1.0F, 1.0F);
            PixelModelPrimitives.box(cosmeticMesh, 2.0F, 8.0F, -1.0F, 2, 2, 2, PixelModelPrimitives.tones(1708564, 2759197, 3941416));
            PixelModelPrimitives.box(cosmeticMesh, 4.0F, 9.0F, -1.0F, 1, 3, 2, PixelModelPrimitives.tones(6033943, 8789024, 11020842));
            PixelModelPrimitives.box(cosmeticMesh, 5.0F, 11.0F, -1.0F, 1, 3, 1, PixelModelPrimitives.tones(11876902, 14704687, 16751181));
            cosmeticMesh.pop();
        }

        return new CosmeticModel().addPart(HEAD, cosmeticMesh);
    }

    public static CosmeticModel catEars() {
        CosmeticModel model = new CosmeticModel();
        PixelModelPrimitives.Art earArt = PixelModelPrimitives.parseArt("K=4c4c5c k=31313c p=f4a6bc P=d9809c", "..Kk", ".Kpk", "KppK", "KpPk");

        for (int sideSign = 1; sideSign >= -1; sideSign -= 2) {
            float sideScale = sideSign;
            CosmeticMesh cosmeticMesh = new CosmeticMesh();
            cosmeticMesh.scale(sideScale, 1.0F, 1.0F);
            PixelModelPrimitives.sprite(cosmeticMesh, earArt, -2.0F, 4.0F, 1.0F, 2.0F);
            model.addPosedPart(HEAD, cosmeticMesh, makePose4(sideScale));
        }

        return model;
    }

    public static CosmeticModel strawHat() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        int edgeColor = PixelModelPrimitives.rgb(11040812);
        int baseStrawColor = PixelModelPrimitives.rgb(14067788);
        int lightStrawColor = PixelModelPrimitives.rgb(15582830);
        int bandColor = PixelModelPrimitives.rgb(12723246);
        int stripeColor = PixelModelPrimitives.rgb(9311776);
        PixelModelPrimitives.Skin strawSkin = makeSkin9(edgeColor, baseStrawColor, lightStrawColor);
        PixelModelPrimitives.box(cosmeticMesh, -6.0F, 0.0F, -6.0F, 12, 1, 12, strawSkin);
        PixelModelPrimitives.box(cosmeticMesh, -3.0F, 1.0F, -3.0F, 6, 3, 6, makeSkin10(stripeColor, bandColor, strawSkin));
        return new CosmeticModel().hides(1).addPosedPart(HEAD, cosmeticMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { HeadAccessoryCosmetics.writeValue439(_p0, _p1, _p2); })));
    }

    public static CosmeticModel topHat() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.Skin hatSkin = PixelModelPrimitives.tones(921106, 1710624, 2829109);
        PixelModelPrimitives.box(cosmeticMesh, -5.0F, 0.0F, -5.0F, 10, 1, 10, hatSkin);
        PixelModelPrimitives.box(cosmeticMesh, -3.0F, 1.0F, -3.0F, 6, 6, 6, makeSkin11(hatSkin));
        return new CosmeticModel().hides(1).addPosedPart(HEAD, cosmeticMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { HeadAccessoryCosmetics.writeValue440(_p0, _p1, _p2); })));
    }

    public static CosmeticModel witchHat() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.Skin hatSkin = PixelModelPrimitives.tones(1249064, 2169408, 3155546);
        PixelModelPrimitives.box(cosmeticMesh, -6.0F, 0.0F, -6.0F, 12, 1, 12, hatSkin);
        PixelModelPrimitives.box(cosmeticMesh, -4.0F, 1.0F, -4.0F, 8, 3, 8, makeSkin12(hatSkin));
        cosmeticMesh.push().translate(0.0F, 4.0F, 0.0F).rotateXDegrees(-9.0F).rotateZDegrees(4.0F);
        PixelModelPrimitives.box(cosmeticMesh, -3.0F, 0.0F, -3.0F, 6, 3, 6, hatSkin);
        cosmeticMesh.translate(0.0F, 3.0F, 0.0F).rotateXDegrees(-14.0F).rotateZDegrees(6.0F);
        PixelModelPrimitives.box(cosmeticMesh, -2.0F, 0.0F, -2.0F, 4, 3, 4, hatSkin);
        cosmeticMesh.translate(0.0F, 3.0F, 0.0F).rotateXDegrees(-22.0F).rotateZDegrees(8.0F);
        PixelModelPrimitives.box(cosmeticMesh, -1.0F, 0.0F, -1.0F, 2, 3, 2, hatSkin);
        cosmeticMesh.pop();
        return new CosmeticModel().hides(1).addPosedPart(HEAD, cosmeticMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { HeadAccessoryCosmetics.writeValue441(_p0, _p1, _p2); })));
    }

    public static CosmeticModel mushroom() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.Skin capSkin = makeSkin13(PixelModelPrimitives.tones(11016216, 13904426, 15747144));
        PixelModelPrimitives.box(cosmeticMesh, -6.0F, 0.0F, -6.0F, 12, 2, 12, capSkin);
        PixelModelPrimitives.box(cosmeticMesh, -5.0F, 2.0F, -5.0F, 10, 2, 10, capSkin);
        PixelModelPrimitives.box(cosmeticMesh, -3.0F, 4.0F, -3.0F, 6, 1, 6, capSkin);
        return new CosmeticModel().hides(1).addPosedPart(HEAD, cosmeticMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { HeadAccessoryCosmetics.writeValue442(_p0, _p1, _p2); })));
    }

    public static CosmeticModel sprout() {
        CosmeticModel model = new CosmeticModel();
        CosmeticMesh stemMesh = new CosmeticMesh();
        PixelModelPrimitives.box(stemMesh, -0.5F, 0.0F, -0.5F, 1, 3, 1, PixelModelPrimitives.tones(3836458, 5550138, 7917656));
        model.addPosedPart(HEAD, stemMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { HeadAccessoryCosmetics.writeValue443(_p0, _p1, _p2); })));
        PixelModelPrimitives.Art leafArt = PixelModelPrimitives.parseArt("d=2f7a24 l=54b03a L=8ee06a", "..lLL.", ".lLLLl", "dlLLl.", "ddl...");

        for (int sideSign = 1; sideSign >= -1; sideSign -= 2) {
            float sideScale = sideSign;
            CosmeticMesh leafMesh = new CosmeticMesh();
            leafMesh.scale(sideScale, 1.0F, 1.0F);
            PixelModelPrimitives.sprite(leafMesh, leafArt, 0.0F, 3.0F, 0.5F, 1.0F);
            model.addPosedPart(HEAD, leafMesh, makePose5(sideScale));
        }

        return model;
    }

    public static CosmeticModel propellerCap() {
        CosmeticModel model = new CosmeticModel().hides(1);
        CosmeticMesh capMesh = new CosmeticMesh();
        int[][] colorRamps = new int[][]{
            {12066346, 14692412, 16014436}, {1988792, 3111910, 5938420}, {13670912, 16040478, 16769130}, {2001466, 3127376, 6084728}
        };
        PixelModelPrimitives.Skin[] panelSkins = new PixelModelPrimitives.Skin[4];

        for (int panelIndex = 0; panelIndex < 4; panelIndex++) {
            panelSkins[panelIndex] = PixelModelPrimitives.tones(colorRamps[panelIndex][0], colorRamps[panelIndex][1], colorRamps[panelIndex][2]);
        }

        PixelModelPrimitives.Skin capSkin = makeSkin14(panelSkins);
        PixelModelPrimitives.boxInflated(capMesh, -4.0F, 5.0F, -4.0F, 8, 3, 8, 0.7F, capSkin);
        PixelModelPrimitives.box(capMesh, -3.0F, 8.7F, -3.0F, 6, 1, 6, capSkin);
        PixelModelPrimitives.box(capMesh, -3.0F, 5.0F, 4.7F, 6, 1, 3, PixelModelPrimitives.tones(12066346, 14692412, 16014436));
        PixelModelPrimitives.box(capMesh, -0.5F, 9.7F, -0.5F, 1, 2, 1, PixelModelPrimitives.tones(11053236, 13948126, 16053496));
        model.addPart(HEAD, capMesh);
        CosmeticMesh propellerMesh = new CosmeticMesh();
        propellerMesh.push().scale(1.0F, 0.4F, 1.0F);
        PixelModelPrimitives.box(propellerMesh, -5.0F, 0.0F, -1.0F, 4, 1, 2, PixelModelPrimitives.tones(13670912, 16040478, 16769130));
        PixelModelPrimitives.box(propellerMesh, 1.0F, 0.0F, -1.0F, 4, 1, 2, PixelModelPrimitives.tones(12066346, 14692412, 16014436));
        PixelModelPrimitives.box(propellerMesh, -1.0F, 0.0F, -1.0F, 2, 1, 2, PixelModelPrimitives.tones(5921382, 9079446, 11842752));
        propellerMesh.pop();
        model.addPosedPart(HEAD, propellerMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { HeadAccessoryCosmetics.writeValue445(_p0, _p1, _p2); })));
        return model;
    }

    public static CosmeticModel headband() {
        CosmeticModel model = new CosmeticModel();
        CosmeticMesh bandMesh = new CosmeticMesh();
        PixelModelPrimitives.Skin bandSkin = PixelModelPrimitives.tones(12896212, 15527669, 16777215);
        PixelModelPrimitives.boxInflated(bandMesh, -4.0F, 5.0F, -4.0F, 8, 2, 8, 0.62F, makeSkin15(bandSkin));
        PixelModelPrimitives.box(bandMesh, -4.6F, 5.0F, -5.6F, 2, 2, 1, PixelModelPrimitives.tones(11843526, 14475241, 16185339));
        model.addPart(HEAD, bandMesh);
        PixelModelPrimitives.Art tailArt = PixelModelPrimitives.parseArt("w=eceef5 W=ffffff d=c4c7d4", "wW", "ww", "Ww", "wd", "d.");

        for (int tailIndex = 0; tailIndex < 2; tailIndex++) {
            float tailAngleDegrees = tailIndex == 0 ? 12.0F : 34.0F;
            float phaseOffset = tailIndex * 0.6F;
            CosmeticMesh tailMesh = new CosmeticMesh();
            PixelModelPrimitives.sprite(tailMesh, tailArt, -1.0F, 0.0F, 0.0F, 1.0F);
            model.addPosedPart(HEAD, tailMesh, makePose6(tailAngleDegrees, phaseOffset));
        }

        return model;
    }

    public static CosmeticModel headphones() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.Skin frameSkin = PixelModelPrimitives.tones(1184279, 1974054, 3092537);
        PixelModelPrimitives.box(cosmeticMesh, -5.0F, 8.6F, -1.0F, 10, 1, 2, frameSkin);
        PixelModelPrimitives.Art cupArt = PixelModelPrimitives.parseArt("a=848bff A=c3c7ff", ".aa.", "aA.a", "a..a", ".aa.");

        for (int sideSign = 1; sideSign >= -1; sideSign -= 2) {
            cosmeticMesh.push().scale(sideSign, 1.0F, 1.0F);
            PixelModelPrimitives.box(cosmeticMesh, 4.6F, 5.0F, -1.0F, 1, 4, 2, frameSkin);
            PixelModelPrimitives.box(cosmeticMesh, 4.6F, 2.0F, -2.0F, 2, 4, 4, frameSkin);
            PixelModelPrimitives.boxInflated(cosmeticMesh, 4.6F, 2.5F, -1.5F, 1, 3, 3, 0.02F, PixelModelPrimitives.tones(526347, 986899, 1513501));
            cosmeticMesh.glow().push().translate(6.62F, 0.0F, 0.0F).scale(0.03F, 1.0F, 1.0F);
            PixelModelPrimitives.box(cosmeticMesh, 0.0F, 2.0F, -2.0F, 1, 4, 4, makeSkin16(cupArt));
            cosmeticMesh.pop().solid().pop();
        }

        return new CosmeticModel().addPart(HEAD, cosmeticMesh);
    }

    public static CosmeticModel glasses() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.sprite(
            cosmeticMesh, PixelModelPrimitives.parseArt("k=101014 K=23232b w=ffffff g=9aa0b4", "KKKKKKKK", "kwk..kwk", "kkg..kkg"), -4.0F, 5.0F, 5.1F, 0.5F
        );

        for (int sideSign = 1; sideSign >= -1; sideSign -= 2) {
            cosmeticMesh.push().scale(sideSign, 1.0F, 1.0F).translate(4.6F, 4.0F, 0.6F).scale(0.5F, 1.0F, 1.0F);
            PixelModelPrimitives.box(cosmeticMesh, 0.0F, 0.0F, 0.0F, 1, 1, 4, PixelModelPrimitives.flat(2302763));
            cosmeticMesh.pop();
        }

        return new CosmeticModel().addPart(HEAD, cosmeticMesh);
    }

    public static CosmeticModel visor() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        int[] visorColors = new int[]{4186367, 5227775, 6989567, 8686591, 10911231, 13069823, 14967782, 16146372, 16736168};
        PixelModelPrimitives.Skin frameSkin = PixelModelPrimitives.tones(855313, 1513501, 2500399);
        cosmeticMesh.push().translate(0.0F, 0.0F, 4.6F).scale(1.0F, 1.0F, 0.5F);
        PixelModelPrimitives.box(cosmeticMesh, -4.5F, 2.5F, 0.0F, 9, 3, 1, frameSkin);
        cosmeticMesh.pop();

        for (int sideSign = 1; sideSign >= -1; sideSign -= 2) {
            cosmeticMesh.push().scale(sideSign, 1.0F, 1.0F).translate(4.6F, 0.0F, 0.0F).scale(0.5F, 1.0F, 1.0F);
            PixelModelPrimitives.box(cosmeticMesh, 0.0F, 2.5F, -1.0F, 1, 3, 6, frameSkin);
            cosmeticMesh.pop();
        }

        cosmeticMesh.glow().push().translate(0.0F, 0.0F, 5.12F).scale(1.0F, 1.0F, 0.02F);
        PixelModelPrimitives.box(cosmeticMesh, -4.5F, 3.0F, 0.0F, 9, 2, 1, makeSkin17(visorColors));
        cosmeticMesh.pop().solid();
        return new CosmeticModel().addPart(HEAD, cosmeticMesh);
    }

    private static int lmb_visor_0(int[] visorColors, int face, int x, int y, int width, int height) {
        return face == 0 ? PixelModelPrimitives.rgb(y == 0 ? CosmeticMesh.mix(visorColors[x], 16777215, 0.35F) : visorColors[x]) : 0;
    }

    private static int lmb_headphones_0(PixelModelPrimitives.Art cupArt, int face, int x, int y, int width, int height) {
        return face == 2 ? cupArt.at(x, y) : 0;
    }

    private static void lmb_headband_1(float baseAngleDegrees, float phaseOffset, Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        float walkBlend = Math.min(1.0F, inputs.walkAnimationSpeed);
        transform.translate(-3.6F, 5.4F, -5.6F)
            .rotateZ(PixelModelPrimitives.rad(baseAngleDegrees - 8.0F))
            .rotateX(
                PixelModelPrimitives.rad(
                    -10.0F
                        - 22.0F * walkBlend
                        + (4.0F + 9.0F * walkBlend) * PixelModelPrimitives.sin(inputs.timeSeconds * (2.2F + 4.0F * walkBlend) + phaseOffset)
                )
            );
    }

    private static int lmb_headband_0(PixelModelPrimitives.Skin bandSkin, int face, int x, int y, int width, int height) {
        return face != 4 && face != 5
            ? (face == 0 && (x == 3 || x == 4) ? PixelModelPrimitives.rgb(y == 0 ? 14826042 : 12724784) : bandSkin.at(face, x, y, width, height))
            : 0;
    }

    private static void lmb_propellerCap_1(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        transform.translate(0.0F, 11.7F, 0.0F).rotateY(inputs.timeSeconds * (5.0F + 16.0F * Math.min(1.0F, inputs.walkAnimationSpeed + inputs.airborneBlend)));
    }

    private static int lmb_propellerCap_0(PixelModelPrimitives.Skin[] panelSkins, int face, int x, int y, int width, int height) {
        if (face == 5) {
            return 0;
        }

        int panelIndex = face == 4
            ? (x < width / 2 ? 0 : 1) + (y < height / 2 ? 0 : 2)
            : (face == 0 ? 0 : (face == 2 ? 2 : (face == 1 ? 4 : 6))) + (x < width / 2 ? 0 : 1);
        return panelSkins[panelIndex % 4].at(face, x, y, width, height);
    }

    private static void lmb_sprout_1(float side, Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        float walkBlend = Math.min(1.0F, inputs.walkAnimationSpeed);
        transform.translate(0.0F, 10.7F, 0.0F)
            .rotateY(PixelModelPrimitives.rad(side * 14.0F))
            .rotateZ(
                PixelModelPrimitives.rad(
                    side
                        * (
                            4.0F
                                + (5.0F + 9.0F * walkBlend)
                                    * PixelModelPrimitives.sin(inputs.timeSeconds * (2.0F + 5.0F * walkBlend) + (side > 0.0F ? 0.0F : 0.8F))
                        )
                )
            );
    }

    private static void lmb_sprout_0(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        transform.translate(0.0F, 8.5F, 0.0F);
    }

    private static void lmb_mushroom_1(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        transform.translate(0.0F, 7.0F, 0.0F).rotateX(PixelModelPrimitives.rad(-4.0F));
    }

    private static int lmb_mushroom_0(PixelModelPrimitives.Skin capSkin, int face, int x, int y, int width, int height) {
        if (face == 5) {
            return PixelModelPrimitives.rgb((x + y) % 2 == 0 ? 15260864 : 13615004);
        } else {
            return SpriteCanvas.noise((x + face * 5 + width) / 2, (y + face * 3 + height * 7) / 2) > 0.76F
                ? PixelModelPrimitives.rgb(y != 0 && face != 4 ? 15919324 : 16777215)
                : capSkin.at(face, x, y, width, height);
        }
    }

    private static void lmb_witchHat_1(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        transform.translate(0.0F, 8.0F, 0.0F).rotateX(PixelModelPrimitives.rad(-3.0F));
    }

    private static int lmb_witchHat_0(PixelModelPrimitives.Skin hatSkin, int face, int x, int y, int width, int height) {
        return face != 4 && face != 5 && y == 2
            ? PixelModelPrimitives.rgb(face != 0 || x != 3 && x != 4 ? (x % 4 == 0 ? 5975958 : 8078276) : 16041282)
            : hatSkin.at(face, x, y, width, height);
    }

    private static void lmb_topHat_1(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        transform.translate(0.0F, 8.0F, 0.0F).rotateX(PixelModelPrimitives.rad(-4.0F));
    }

    private static int lmb_topHat_0(PixelModelPrimitives.Skin hatSkin, int face, int x, int y, int width, int height) {
        return face != 4 && face != 5 && y == 4 ? PixelModelPrimitives.rgb(x == 0 ? 11120383 : 8686591) : hatSkin.at(face, x, y, width, height);
    }

    private static void lmb_strawHat_2(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        transform.translate(0.0F, 8.0F, 0.0F).rotateX(PixelModelPrimitives.rad(-5.0F));
    }

    private static int lmb_strawHat_1(int stripeColor, int bandColor, PixelModelPrimitives.Skin strawSkin, int face, int x, int y, int width, int height) {
        return face != 4 && y == 2 ? (x % 3 == 2 ? stripeColor : bandColor) : strawSkin.at(face, x, y, width, height);
    }

    private static int lmb_strawHat_0(int edgeColor, int baseColor, int lightColor, int face, int x, int y, int width, int height) {
        return face != 4 && face != 5 || x != 0 && y != 0 && x != width - 1 && y != height - 1
            ? (face == 5 ? edgeColor : ((x + y) % 2 == 0 ? baseColor : lightColor))
            : edgeColor;
    }

    private static void lmb_catEars_0(float side, Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        float twitchPhase = (inputs.timeSeconds * 0.31F + (side > 0.0F ? 0.0F : 0.42F)) % 1.0F;
        float earTwitchDegrees = twitchPhase < 0.1F ? 14.0F * PixelModelPrimitives.sin(twitchPhase / 0.1F * 6.2832F) : 0.0F;
        transform.translate(side * 3.0F, 8.5F, 0.0F).rotateZ(PixelModelPrimitives.rad(-side * (4.0F + earTwitchDegrees)));
    }

    private static void lmb_crown_0(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        transform.translate(0.0F, 8.5F, 0.0F);
    }

    private static void lmb_halo_1(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        transform.translate(0.0F, 10.5F + 0.3F * PixelModelPrimitives.sin(inputs.timeSeconds * 1.7F), 0.0F).rotateX(PixelModelPrimitives.rad(-6.0F));
    }

    private static int lmb_halo_0(int face, int x, int y, int width, int height) {
        return PixelModelPrimitives.rgb((x + y + face) % 3 == 0 ? 16774856 : (face == 4 ? 16771471 : 16767322));
    }

    public static CosmeticModel.Pose makePose4(float f) {
        return (_p0, _p1, _p2) -> { HeadAccessoryCosmetics.writeValue437(f, _p0, _p1, _p2); };
    }

    public static PixelModelPrimitives.Skin makeSkin9(int i, int i2, int i3) {
        return (_p0, _p1, _p2, _p3, _p4) -> HeadAccessoryCosmetics.readValue591(i, i2, i3, _p0, _p1, _p2, _p3, _p4);
    }

    public static PixelModelPrimitives.Skin makeSkin10(int i, int i2, PixelModelPrimitives.Skin skin) {
        return (_p0, _p1, _p2, _p3, _p4) -> HeadAccessoryCosmetics.readValue592(i, i2, skin, _p0, _p1, _p2, _p3, _p4);
    }

    public static PixelModelPrimitives.Skin makeSkin11(PixelModelPrimitives.Skin skin) {
        return (_p0, _p1, _p2, _p3, _p4) -> HeadAccessoryCosmetics.readValue593(skin, _p0, _p1, _p2, _p3, _p4);
    }

    public static PixelModelPrimitives.Skin makeSkin12(PixelModelPrimitives.Skin skin) {
        return (_p0, _p1, _p2, _p3, _p4) -> HeadAccessoryCosmetics.readValue594(skin, _p0, _p1, _p2, _p3, _p4);
    }

    public static PixelModelPrimitives.Skin makeSkin13(PixelModelPrimitives.Skin skin) {
        return (_p0, _p1, _p2, _p3, _p4) -> HeadAccessoryCosmetics.readValue595(skin, _p0, _p1, _p2, _p3, _p4);
    }

    public static CosmeticModel.Pose makePose5(float f) {
        return (_p0, _p1, _p2) -> { HeadAccessoryCosmetics.writeValue444(f, _p0, _p1, _p2); };
    }

    public static PixelModelPrimitives.Skin makeSkin14(PixelModelPrimitives.Skin[] skinArr) {
        return (_p0, _p1, _p2, _p3, _p4) -> HeadAccessoryCosmetics.readValue596(skinArr, _p0, _p1, _p2, _p3, _p4);
    }

    public static PixelModelPrimitives.Skin makeSkin15(PixelModelPrimitives.Skin skin) {
        return (_p0, _p1, _p2, _p3, _p4) -> HeadAccessoryCosmetics.readValue598(skin, _p0, _p1, _p2, _p3, _p4);
    }

    public static CosmeticModel.Pose makePose6(float f, float f2) {
        return (_p0, _p1, _p2) -> { HeadAccessoryCosmetics.writeValue446(f, f2, _p0, _p1, _p2); };
    }

    public static PixelModelPrimitives.Skin makeSkin16(PixelModelPrimitives.Art art) {
        return (_p0, _p1, _p2, _p3, _p4) -> HeadAccessoryCosmetics.readValue599(art, _p0, _p1, _p2, _p3, _p4);
    }

    public static PixelModelPrimitives.Skin makeSkin17(int[] ints) {
        return (_p0, _p1, _p2, _p3, _p4) -> HeadAccessoryCosmetics.readHEAD(ints, _p0, _p1, _p2, _p3, _p4);
    }

    public static int readValue590(int i, int i2, int i3, int i4, int i5) {
        return lmb_halo_0(i, i2, i3, i4, i5);
    }

    public static void writeValue435(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_halo_1(matrix, cosmeticPoseInputs, floats);
    }

    public static void writeValue436(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_crown_0(matrix, cosmeticPoseInputs, floats);
    }

    public static void writeValue437(float f, Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_catEars_0(f, matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue591(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        return lmb_strawHat_0(i, i2, i3, i4, i5, i6, i7, i8);
    }

    public static int readValue592(int i, int i2, PixelModelPrimitives.Skin skin, int i3, int i4, int i5, int i6, int i7) {
        return lmb_strawHat_1(i, i2, skin, i3, i4, i5, i6, i7);
    }

    public static void writeValue439(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_strawHat_2(matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue593(PixelModelPrimitives.Skin skin, int i, int i2, int i3, int i4, int i5) {
        return lmb_topHat_0(skin, i, i2, i3, i4, i5);
    }

    public static void writeValue440(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_topHat_1(matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue594(PixelModelPrimitives.Skin skin, int i, int i2, int i3, int i4, int i5) {
        return lmb_witchHat_0(skin, i, i2, i3, i4, i5);
    }

    public static void writeValue441(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_witchHat_1(matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue595(PixelModelPrimitives.Skin skin, int i, int i2, int i3, int i4, int i5) {
        return lmb_mushroom_0(skin, i, i2, i3, i4, i5);
    }

    public static void writeValue442(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_mushroom_1(matrix, cosmeticPoseInputs, floats);
    }

    public static void writeValue443(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_sprout_0(matrix, cosmeticPoseInputs, floats);
    }

    public static void writeValue444(float f, Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_sprout_1(f, matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue596(PixelModelPrimitives.Skin[] skinArr, int i, int i2, int i3, int i4, int i5) {
        return lmb_propellerCap_0(skinArr, i, i2, i3, i4, i5);
    }

    public static void writeValue445(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_propellerCap_1(matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue598(PixelModelPrimitives.Skin skin, int i, int i2, int i3, int i4, int i5) {
        return lmb_headband_0(skin, i, i2, i3, i4, i5);
    }

    public static void writeValue446(float f, float f2, Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_headband_1(f, f2, matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue599(PixelModelPrimitives.Art art, int i, int i2, int i3, int i4, int i5) {
        return lmb_headphones_0(art, i, i2, i3, i4, i5);
    }

    public static int readHEAD(int[] ints, int i, int i2, int i3, int i4, int i5) {
        return lmb_visor_0(ints, i, i2, i3, i4, i5);
    }

    static {
        CosmeticModel.Anchor head = CosmeticModel.Anchor.HEAD;
        HEAD = head;
    }

}
