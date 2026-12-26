package ru.veylance.client.cosmetic;
import ru.veylance.client.util.PixelModelPrimitives;

import org.joml.Matrix4f;

public final class PetCosmetics {
    private static final CosmeticModel.Anchor ROOT;

    private PetCosmetics() {
    }

    private static Matrix4f hover(Matrix4f transform, CosmeticPoseInputs inputs, float amplitude, float rate, float walkTiltDegrees) {
        return transform.translate(0.0F, amplitude * PixelModelPrimitives.sin(inputs.timeSeconds * rate), 0.0F)
            .rotateX(PixelModelPrimitives.rad(walkTiltDegrees * Math.min(1.0F, inputs.walkAnimationSpeed)));
    }

    private static PixelModelPrimitives.Skin withAlpha(PixelModelPrimitives.Skin skin, int alpha) {
        return makeReturn444(skin, alpha);
    }

    public static CosmeticModel ghost() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.Skin bodySkin = PixelModelPrimitives.tones(12175076, 15134203, 16777215);
        PixelModelPrimitives.box(
            cosmeticMesh,
            -3.0F,
            -3.0F,
            -3.0F,
            6,
            7,
            6,
            PixelModelPrimitives.on(
                bodySkin, 0, PixelModelPrimitives.parseArt("k=20243a p=f2a0b8", "......", "......", ".k..k.", ".k..k.", "p....p", "..kk..", "......")
            )
        );
        PixelModelPrimitives.box(cosmeticMesh, -3.0F, -5.0F, -3.0F, 2, 2, 6, bodySkin);
        PixelModelPrimitives.box(cosmeticMesh, 1.0F, -5.0F, -3.0F, 2, 2, 6, bodySkin);
        PixelModelPrimitives.box(cosmeticMesh, -1.0F, -4.0F, -3.0F, 2, 1, 6, bodySkin);
        PixelModelPrimitives.box(cosmeticMesh, -4.0F, -1.0F, -1.0F, 1, 2, 2, bodySkin);
        PixelModelPrimitives.box(cosmeticMesh, 3.0F, -1.0F, -1.0F, 1, 2, 2, bodySkin);
        return new CosmeticModel().addPosedPart(ROOT, cosmeticMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { PetCosmetics.writeValue520(_p0, _p1, _p2); })));
    }

    public static CosmeticModel drone() {
        CosmeticModel model = new CosmeticModel();
        PixelModelPrimitives.Skin metalSkin = PixelModelPrimitives.tones(1711139, 2829881, 4343381);
        PixelModelPrimitives.Skin trimSkin = PixelModelPrimitives.tones(1052950, 1842726, 2764087);
        CosmeticMesh bodyMesh = new CosmeticMesh();
        PixelModelPrimitives.box(bodyMesh, -3.0F, -1.0F, -3.0F, 6, 3, 6, metalSkin);
        PixelModelPrimitives.box(bodyMesh, -1.0F, -2.0F, -1.0F, 2, 1, 2, trimSkin);
        PixelModelPrimitives.box(bodyMesh, -0.5F, 2.0F, -0.5F, 1, 2, 1, trimSkin);
        bodyMesh.push().rotateYDegrees(45.0F);
        PixelModelPrimitives.box(bodyMesh, -7.0F, 0.0F, -0.5F, 14, 1, 1, trimSkin);
        PixelModelPrimitives.box(bodyMesh, -0.5F, 0.0F, -7.0F, 1, 1, 14, trimSkin);
        bodyMesh.pop();
        bodyMesh.glow().push().translate(0.0F, 0.0F, 3.02F).scale(1.0F, 1.0F, 0.02F);
        PixelModelPrimitives.box(bodyMesh, -2.0F, 0.0F, 0.0F, 4, 1, 1, ((PixelModelPrimitives.Skin)((_p0, _p1, _p2, _p3, _p4) -> PetCosmetics.readValue848(_p0, _p1, _p2, _p3, _p4))));
        bodyMesh.pop();
        PixelModelPrimitives.box(bodyMesh, -0.5F, 4.0F, -0.5F, 1, 1, 1, ((PixelModelPrimitives.Skin)((_p0, _p1, _p2, _p3, _p4) -> PetCosmetics.readValue849(_p0, _p1, _p2, _p3, _p4))));
        bodyMesh.solid();
        model.addPosedPart(ROOT, bodyMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { PetCosmetics.writeValue521(_p0, _p1, _p2); })));

        for (int armIndex = 0; armIndex < 4; armIndex++) {
            float armAngleDegrees = 45 + armIndex * 90;
            float spinRate = armIndex % 2 == 0 ? 31.0F : -31.0F;
            CosmeticMesh propellerMesh = new CosmeticMesh();
            PixelModelPrimitives.box(propellerMesh, -0.5F, 0.0F, -0.5F, 1, 1, 1, trimSkin);
            propellerMesh.push().translate(0.0F, 1.0F, 0.0F).scale(1.0F, 0.3F, 1.0F);
            PixelModelPrimitives.box(propellerMesh, -3.0F, 0.0F, -0.5F, 6, 1, 1, PixelModelPrimitives.tones(9081763, 12173775, 15002097));
            propellerMesh.pop();
            model.addPosedPart(ROOT, propellerMesh, makePose7(armAngleDegrees, spinRate));
        }

        return model;
    }

    public static CosmeticModel star() {
        CosmeticModel model = new CosmeticModel();
        CosmeticMesh starMesh = new CosmeticMesh().glow();
        PixelModelPrimitives.sprite(
            starMesh,
            PixelModelPrimitives.parseArt("y=ffd84a Y=fff4b8 o=f0a52a k=4a3508", "...y...", "..yYy..", "yyYYYyy", ".ykYky.", "..yYy..", ".yy.oy.", ".o...o."),
            -3.5F,
            3.5F,
            1.0F,
            2.0F
        );
        model.addPosedPart(ROOT, starMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { PetCosmetics.writeValue523(_p0, _p1, _p2); })));

        for (int sparkIndex = 0; sparkIndex < 3; sparkIndex++) {
            float orbitPhase = sparkIndex * 2.094F;
            CosmeticMesh sparkMesh = new CosmeticMesh().glow();
            PixelModelPrimitives.box(sparkMesh, -0.5F, -0.5F, -0.5F, 1, 1, 1, ((PixelModelPrimitives.Skin)((_p0, _p1, _p2, _p3, _p4) -> PetCosmetics.readValue850(_p0, _p1, _p2, _p3, _p4))));
            model.addPosedPart(ROOT, sparkMesh, makePose8(orbitPhase));
        }

        return model;
    }

    public static CosmeticModel bat() {
        CosmeticModel model = new CosmeticModel();
        PixelModelPrimitives.Skin bodySkin = PixelModelPrimitives.tones(1775142, 2892864, 4207964);
        CosmeticMesh bodyMesh = new CosmeticMesh();
        PixelModelPrimitives.box(
            bodyMesh,
            -2.0F,
            -2.0F,
            -1.5F,
            4,
            4,
            3,
            PixelModelPrimitives.on(bodySkin, 0, PixelModelPrimitives.parseArt("w=f2f2f2", "....", "....", "....", ".ww."))
        );
        PixelModelPrimitives.box(bodyMesh, -2.0F, 2.0F, -0.5F, 1, 2, 1, bodySkin);
        PixelModelPrimitives.box(bodyMesh, 1.0F, 2.0F, -0.5F, 1, 2, 1, bodySkin);
        bodyMesh.glow().push().translate(0.0F, 0.0F, 1.52F).scale(1.0F, 1.0F, 0.02F);
        PixelModelPrimitives.box(bodyMesh, -2.0F, -2.0F, 0.0F, 4, 4, 1, ((PixelModelPrimitives.Skin)((_p0, _p1, _p2, _p3, _p4) -> PetCosmetics.readValue851(_p0, _p1, _p2, _p3, _p4))));
        bodyMesh.pop().solid();
        model.addPosedPart(ROOT, bodyMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { PetCosmetics.writeValue525(_p0, _p1, _p2); })));
        PixelModelPrimitives.Art wingArt = PixelModelPrimitives.parseArt("B=15111d m=4a3a70 M=5f4c8c", "BBBBBB", "BMmmMB", "Bm.Bm.", "B..B..");

        for (int sideSign = 1; sideSign >= -1; sideSign -= 2) {
            float sideScale = sideSign;
            CosmeticMesh wingMesh = new CosmeticMesh();
            wingMesh.scale(sideScale, 1.0F, 1.0F);
            PixelModelPrimitives.sprite(wingMesh, wingArt, 0.0F, 1.0F, 0.5F, 1.0F);
            model.addPosedPart(ROOT, wingMesh, makePose9(sideScale));
        }

        return model;
    }

    public static CosmeticModel jellyfish() {
        CosmeticModel model = new CosmeticModel();
        PixelModelPrimitives.Skin bellSkin = withAlpha(PixelModelPrimitives.tones(14052008, 16027588, 16762082), 200);
        CosmeticMesh bellMesh = new CosmeticMesh().translucent();
        PixelModelPrimitives.box(bellMesh, -3.0F, 0.0F, -3.0F, 6, 4, 6, makeSkin22(bellSkin));
        PixelModelPrimitives.box(bellMesh, -2.0F, 4.0F, -2.0F, 4, 1, 4, bellSkin);
        bellMesh.glow();
        PixelModelPrimitives.box(bellMesh, -1.0F, 1.0F, -1.0F, 2, 2, 2, ((PixelModelPrimitives.Skin)((_p0, _p1, _p2, _p3, _p4) -> PetCosmetics.readValue853(_p0, _p1, _p2, _p3, _p4))));
        bellMesh.translucent();
        model.addPosedPart(ROOT, bellMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { PetCosmetics.writeValue527(_p0, _p1, _p2); })));
        float[][] tentacleOffsets = new float[][]{{-2.5F, -2.5F}, {2.5F, -2.5F}, {-2.5F, 2.5F}, {2.5F, 2.5F}, {0.0F, 0.0F}};

        for (int tentacleIndex = 0; tentacleIndex < tentacleOffsets.length; tentacleIndex++) {
            float offsetX = tentacleOffsets[tentacleIndex][0];
            float offsetZ = tentacleOffsets[tentacleIndex][1];
            float phaseOffset = tentacleIndex * 0.9F;
            int tentacleLength = tentacleIndex == 4 ? 7 : 5;
            CosmeticMesh tentacleMesh = new CosmeticMesh().translucent();
            PixelModelPrimitives.box(tentacleMesh, -0.5F, -tentacleLength, -0.5F, 1, tentacleLength, 1, withAlpha(((PixelModelPrimitives.Skin)((_p0, _p1, _p2, _p3, _p4) -> PetCosmetics.readValue854(_p0, _p1, _p2, _p3, _p4))), 216));
            model.addPosedPart(ROOT, tentacleMesh, makePose10(offsetX, offsetZ, phaseOffset));
        }

        return model;
    }

    public static CosmeticModel bee() {
        CosmeticModel model = new CosmeticModel();
        int baseColor = PixelModelPrimitives.rgb(16040478);
        int lightColor = PixelModelPrimitives.rgb(16769130);
        int darkColor = PixelModelPrimitives.rgb(13670912);
        int stripeColor = PixelModelPrimitives.rgb(2760212);
        PixelModelPrimitives.Art faceArt = PixelModelPrimitives.parseArt("k=2a1e14 w=ffffff y=f4c21e Y=ffe06a", "YYYYY", "kkykk", "kwywk", "yyyyy", "yyyyy");
        CosmeticMesh bodyMesh = new CosmeticMesh();
        PixelModelPrimitives.box(bodyMesh, -2.5F, -2.5F, -3.5F, 5, 5, 7, makeSkin23(faceArt, stripeColor, lightColor, darkColor, baseColor));
        PixelModelPrimitives.box(bodyMesh, -0.5F, -0.5F, -4.5F, 1, 1, 1, PixelModelPrimitives.flat(2760212));

        for (int bodySideSign = 1; bodySideSign >= -1; bodySideSign -= 2) {
            bodyMesh.push().scale(bodySideSign, 1.0F, 1.0F);
            bodyMesh.push().translate(1.0F, 2.5F, 3.0F).rotateXDegrees(35.0F);
            PixelModelPrimitives.box(bodyMesh, 0.0F, 0.0F, 0.0F, 1, 2, 1, PixelModelPrimitives.flat(2760212));
            bodyMesh.pop();
            PixelModelPrimitives.box(bodyMesh, 1.0F, -3.5F, 1.0F, 1, 1, 1, PixelModelPrimitives.flat(2760212));
            PixelModelPrimitives.box(bodyMesh, 1.0F, -3.5F, -1.0F, 1, 1, 1, PixelModelPrimitives.flat(2760212));
            bodyMesh.pop();
        }

        CosmeticModel.Pose bodyPose = ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { PetCosmetics.writeValue529(_p0, _p1, _p2); }));
        model.addPosedPart(ROOT, bodyMesh, bodyPose);

        for (int wingSideSign = 1; wingSideSign >= -1; wingSideSign -= 2) {
            float sideScale = wingSideSign;
            CosmeticMesh wingMesh = new CosmeticMesh().translucent();
            wingMesh.scale(sideScale, 0.3F, 1.0F);
            PixelModelPrimitives.box(wingMesh, 0.0F, 0.0F, -2.0F, 4, 1, 3, ((PixelModelPrimitives.Skin)((_p0, _p1, _p2, _p3, _p4) -> PetCosmetics.readValue856(_p0, _p1, _p2, _p3, _p4))));
            model.addPosedPart(ROOT, wingMesh, makePose11(bodyPose, sideScale));
        }

        return model;
    }

    public static CosmeticModel owl() {
        CosmeticModel model = new CosmeticModel();
        PixelModelPrimitives.Skin featherSkin = PixelModelPrimitives.tones(5914152, 8017464, 10121808);
        CosmeticMesh bodyMesh = new CosmeticMesh();
        PixelModelPrimitives.box(
            bodyMesh,
            -3.0F,
            -4.0F,
            -2.5F,
            6,
            7,
            5,
            PixelModelPrimitives.on(
                featherSkin,
                0,
                PixelModelPrimitives.parseArt(
                    "d=4a321e b=7a5638 B=9a7250 y=ffd23c k=1a1210 o=f08a1e c=e8d8b4 v=a8845c w=fff6dc",
                    "dbBBbd",
                    "wyddyw",
                    "ykddky",
                    "dboobd",
                    "dccccd",
                    "dcvcvd",
                    "ddccdd"
                )
            )
        );

        for (int bodySideSign = 1; bodySideSign >= -1; bodySideSign -= 2) {
            bodyMesh.push().scale(bodySideSign, 1.0F, 1.0F);
            PixelModelPrimitives.box(bodyMesh, 2.0F, 3.0F, -1.5F, 1, 2, 2, featherSkin);
            PixelModelPrimitives.box(bodyMesh, 0.5F, -5.0F, -0.5F, 2, 1, 3, PixelModelPrimitives.tones(13134354, 15763998, 16755274));
            bodyMesh.pop();
        }

        PixelModelPrimitives.box(bodyMesh, -2.0F, -4.0F, -3.5F, 4, 3, 1, featherSkin);
        CosmeticModel.Pose bodyPose = ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { PetCosmetics.writeValue531(_p0, _p1, _p2); }));
        model.addPosedPart(ROOT, bodyMesh, bodyPose);

        for (int wingSideSign = 1; wingSideSign >= -1; wingSideSign -= 2) {
            float sideScale = wingSideSign;
            CosmeticMesh wingMesh = new CosmeticMesh();
            wingMesh.scale(sideScale, 1.0F, 1.0F);
            PixelModelPrimitives.box(wingMesh, 0.0F, -5.0F, -2.0F, 1, 5, 4, makeSkin24(featherSkin));
            model.addPosedPart(ROOT, wingMesh, makePose12(bodyPose, sideScale));
        }

        return model;
    }

    public static CosmeticModel dragon() {
        CosmeticModel model = new CosmeticModel();
        PixelModelPrimitives.Skin bodySkin = PixelModelPrimitives.tones(3111482, 4760914, 7392372);
        PixelModelPrimitives.Skin bellySkin = PixelModelPrimitives.tones(13154400, 14996608, 16182440);
        PixelModelPrimitives.Skin hornSkin = PixelModelPrimitives.tones(12101768, 14734520, 16314588);
        PixelModelPrimitives.Skin spineSkin = PixelModelPrimitives.tones(13127706, 15759400, 16752714);
        CosmeticMesh bodyMesh = new CosmeticMesh();
        PixelModelPrimitives.box(bodyMesh, -2.0F, -2.0F, -4.0F, 4, 4, 7, makeSkin25(bellySkin, bodySkin));
        PixelModelPrimitives.box(
            bodyMesh,
            -2.5F,
            -0.5F,
            2.0F,
            5,
            4,
            5,
            PixelModelPrimitives.on(bodySkin, 0, PixelModelPrimitives.parseArt("y=ffd23c k=1a1210", ".....", "yk.ky", ".....", "....."))
        );
        PixelModelPrimitives.box(
            bodyMesh,
            -1.5F,
            -0.5F,
            7.0F,
            3,
            2,
            2,
            PixelModelPrimitives.on(makeSkin26(bellySkin, bodySkin), 0, PixelModelPrimitives.parseArt("k=1d4a24", "k.k", "..."))
        );

        for (int spineIndex = 0; spineIndex < 3; spineIndex++) {
            PixelModelPrimitives.box(bodyMesh, -0.5F, 2.0F, -3 + spineIndex * 2, 1, 1, 1, spineSkin);
        }

        for (int bodySideSign = 1; bodySideSign >= -1; bodySideSign -= 2) {
            bodyMesh.push().scale(bodySideSign, 1.0F, 1.0F);
            PixelModelPrimitives.box(bodyMesh, 1.0F, 3.5F, 2.5F, 1, 2, 1, hornSkin);
            PixelModelPrimitives.box(bodyMesh, 1.0F, -3.0F, 1.0F, 2, 1, 2, bodySkin);
            PixelModelPrimitives.box(bodyMesh, 1.0F, -3.0F, -3.0F, 2, 1, 2, bodySkin);
            bodyMesh.pop();
        }

        CosmeticModel.Pose bodyPose = ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { PetCosmetics.writeValue533(_p0, _p1, _p2); }));
        model.addPosedPart(ROOT, bodyMesh, bodyPose);
        CosmeticMesh tailMesh = new CosmeticMesh();
        PixelModelPrimitives.box(tailMesh, -1.0F, -1.0F, -4.0F, 2, 2, 4, bodySkin);
        PixelModelPrimitives.box(tailMesh, -0.5F, -0.5F, -7.0F, 1, 1, 3, bodySkin);
        PixelModelPrimitives.box(tailMesh, -1.5F, -0.5F, -8.0F, 3, 1, 1, spineSkin);
        model.addPosedPart(ROOT, tailMesh, makePose13(bodyPose));
        PixelModelPrimitives.Art wingArt = PixelModelPrimitives.parseArt(
            "g=2f7a3a G=48a552 m=e06a28 M=f8963c d=b84a1a", "gGGGGg.", "gmMMmGg", "gmMmmmg", ".gmdm.g", "..g.d.."
        );

        for (int wingSideSign = 1; wingSideSign >= -1; wingSideSign -= 2) {
            float sideScale = wingSideSign;
            CosmeticMesh wingMesh = new CosmeticMesh();
            wingMesh.scale(sideScale, 1.0F, 1.0F);
            PixelModelPrimitives.sprite(wingMesh, wingArt, 0.0F, 4.0F, 0.5F, 1.0F);
            model.addPosedPart(ROOT, wingMesh, makePose14(bodyPose, sideScale));
        }

        return model;
    }

    public static CosmeticModel cloud() {
        CosmeticModel model = new CosmeticModel();
        PixelModelPrimitives.Skin cloudSkin = PixelModelPrimitives.tones(13161706, 15660027, 16777215);
        CosmeticMesh cloudMesh = new CosmeticMesh();
        PixelModelPrimitives.box(
            cloudMesh,
            -4.0F,
            -1.0F,
            -2.0F,
            8,
            3,
            4,
            PixelModelPrimitives.on(cloudSkin, 0, PixelModelPrimitives.parseArt("k=3a4460 p=f4a8c0", ".k....k.", "p..kk..p", "........"))
        );
        PixelModelPrimitives.box(cloudMesh, -2.0F, 2.0F, -2.0F, 4, 2, 4, cloudSkin);
        PixelModelPrimitives.box(cloudMesh, 2.0F, 2.0F, -1.5F, 2, 1, 3, cloudSkin);
        PixelModelPrimitives.box(cloudMesh, -3.0F, 2.0F, -1.5F, 1, 1, 3, cloudSkin);
        PixelModelPrimitives.box(cloudMesh, -5.0F, -1.0F, -1.0F, 1, 2, 2, cloudSkin);
        PixelModelPrimitives.box(cloudMesh, 4.0F, -1.0F, -1.0F, 1, 2, 2, cloudSkin);
        CosmeticModel.Pose bodyPose = ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { PetCosmetics.writeValue536(_p0, _p1, _p2); }));
        model.addPosedPart(ROOT, cloudMesh, bodyPose);
        float[][] raindropOffsets = new float[][]{{-2.5F, 0.5F}, {-0.5F, -0.8F}, {1.5F, 0.6F}, {3.0F, -0.4F}};

        for (int dropIndex = 0; dropIndex < raindropOffsets.length; dropIndex++) {
            float offsetX = raindropOffsets[dropIndex][0];
            float offsetZ = raindropOffsets[dropIndex][1];
            float phaseOffset = dropIndex * 0.27F;
            CosmeticMesh raindropMesh = new CosmeticMesh();
            PixelModelPrimitives.box(raindropMesh, -0.5F, -1.0F, -0.5F, 1, 2, 1, ((PixelModelPrimitives.Skin)((_p0, _p1, _p2, _p3, _p4) -> PetCosmetics.readValue860(_p0, _p1, _p2, _p3, _p4))));
            model.addPosedPart(ROOT, raindropMesh, makePose15(phaseOffset, bodyPose, offsetX, offsetZ));
        }

        return model;
    }

    public static CosmeticModel magmaCube() {
        CosmeticModel model = new CosmeticModel();
        PixelModelPrimitives.Skin shellSkin = PixelModelPrimitives.tones(1969160, 3413004, 5120016);
        CosmeticMesh coreMesh = new CosmeticMesh().glow();
        PixelModelPrimitives.box(coreMesh, -2.0F, -2.0F, -2.0F, 4, 4, 4, ((PixelModelPrimitives.Skin)((_p0, _p1, _p2, _p3, _p4) -> PetCosmetics.readValue861(_p0, _p1, _p2, _p3, _p4))));
        model.addPosedPart(ROOT, coreMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { PetCosmetics.writeValue538(_p0, _p1, _p2); })));

        for (int sliceIndex = 0; sliceIndex < 3; sliceIndex++) {
            float sliceOffset = sliceIndex - 1;
            CosmeticMesh sliceMesh = new CosmeticMesh();
            PixelModelPrimitives.box(sliceMesh, -3.0F, -1.0F, -3.0F, 6, 2, 6, shellSkin);
            if (sliceIndex == 2) {
                sliceMesh.glow().push().translate(0.0F, 0.0F, 3.02F).scale(1.0F, 1.0F, 0.02F);
                PixelModelPrimitives.box(sliceMesh, -3.0F, -1.0F, 0.0F, 6, 2, 1, ((PixelModelPrimitives.Skin)((_p0, _p1, _p2, _p3, _p4) -> PetCosmetics.readValue862(_p0, _p1, _p2, _p3, _p4))));
                sliceMesh.pop().solid();
            }

            model.addPosedPart(ROOT, sliceMesh, makePose16(sliceOffset));
        }

        return model;
    }

    private static float bounce(float timeSeconds) {
        float phase = timeSeconds * 0.5F % 1.0F;
        return phase < 0.45F ? PixelModelPrimitives.sin(phase / 0.45F * 3.1416F) : 0.0F;
    }

    public static CosmeticModel ember() {
        CosmeticModel model = new CosmeticModel();
        int[] flameColors = new int[]{16774338, 16769130, 16761402, 16095774, 14708762};
        CosmeticMesh coreMesh = new CosmeticMesh().glow();
        PixelModelPrimitives.box(
            coreMesh,
            -2.5F,
            -2.5F,
            -2.5F,
            5,
            5,
            5,
            PixelModelPrimitives.on(
                makeSkin27(flameColors), 0, PixelModelPrimitives.parseArt("k=4a1e08 K=7a3a0e", ".....", "kK.Kk", ".....", ".kkk.", ".....")
            )
        );
        CosmeticModel.Pose bodyPose = ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { PetCosmetics.writeValue540(_p0, _p1, _p2); }));
        model.addPosedPart(ROOT, coreMesh, bodyPose);

        for (int flameIndex = 0; flameIndex < 6; flameIndex++) {
            float orbitPhase = flameIndex * 1.0472F;
            float orbitDirection = flameIndex % 2 == 0 ? 1.0F : -1.0F;
            CosmeticMesh flameMesh = new CosmeticMesh().glow();
            PixelModelPrimitives.box(flameMesh, -0.5F, -2.0F, -0.5F, 1, 4, 1, makeSkin28(flameColors));
            model.addPosedPart(ROOT, flameMesh, makePose17(bodyPose, orbitDirection, orbitPhase));
        }

        return model;
    }

    public static CosmeticModel ufo() {
        CosmeticModel model = new CosmeticModel();
        PixelModelPrimitives.Skin metalSkin = PixelModelPrimitives.tones(6976132, 10134196, 13160156);
        PixelModelPrimitives.Skin trimSkin = PixelModelPrimitives.tones(3817552, 5397100, 7239304);
        CosmeticMesh bodyMesh = new CosmeticMesh();
        PixelModelPrimitives.box(bodyMesh, -5.0F, -1.0F, -5.0F, 10, 1, 10, metalSkin);
        PixelModelPrimitives.box(bodyMesh, -4.0F, 0.0F, -4.0F, 8, 1, 8, metalSkin);
        PixelModelPrimitives.box(bodyMesh, -3.0F, -2.0F, -3.0F, 6, 1, 6, trimSkin);
        PixelModelPrimitives.box(
            bodyMesh,
            -1.0F,
            1.0F,
            -1.0F,
            2,
            2,
            2,
            PixelModelPrimitives.on(PixelModelPrimitives.tones(3840570, 5818448, 9103482), 0, PixelModelPrimitives.parseArt("k=101418", "kk", ".."))
        );
        bodyMesh.glow();
        PixelModelPrimitives.boxInflated(bodyMesh, -5.0F, -1.0F, -5.0F, 10, 1, 10, 0.03F, ((PixelModelPrimitives.Skin)((_p0, _p1, _p2, _p3, _p4) -> PetCosmetics.readValue865(_p0, _p1, _p2, _p3, _p4))));
        bodyMesh.solid();
        CosmeticModel.Pose bodyPose = ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { PetCosmetics.writeValue542(_p0, _p1, _p2); }));
        model.addPosedPart(ROOT, bodyMesh, bodyPose);
        CosmeticMesh canopyMesh = new CosmeticMesh().translucent();
        PixelModelPrimitives.box(canopyMesh, -2.0F, 1.0F, -2.0F, 4, 3, 4, ((PixelModelPrimitives.Skin)((_p0, _p1, _p2, _p3, _p4) -> PetCosmetics.readValue866(_p0, _p1, _p2, _p3, _p4))));
        model.addPosedPart(ROOT, canopyMesh, bodyPose);
        CosmeticMesh beamMesh = new CosmeticMesh().translucent();
        PixelModelPrimitives.box(beamMesh, -1.0F, -5.0F, -1.0F, 2, 3, 2, ((PixelModelPrimitives.Skin)((_p0, _p1, _p2, _p3, _p4) -> PetCosmetics.readValue867(_p0, _p1, _p2, _p3, _p4))));
        PixelModelPrimitives.box(beamMesh, -2.0F, -8.0F, -2.0F, 4, 3, 4, ((PixelModelPrimitives.Skin)((_p0, _p1, _p2, _p3, _p4) -> PetCosmetics.readValue868(_p0, _p1, _p2, _p3, _p4))));
        model.addPosedPart(ROOT, beamMesh, makePose18(bodyPose));
        return model;
    }

    private static void lmb_ufo_5(CosmeticModel.Pose bodyPose, Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        bodyPose.apply(transform, inputs, state);
        transform.scale(1.0F, 0.75F + 0.25F * PixelModelPrimitives.sin(inputs.timeSeconds * 4.0F), 1.0F);
    }

    private static int lmb_ufo_4(int face, int x, int y, int width, int height) {
        return face != 4 && face != 5 ? 1017708468 : 0;
    }

    private static int lmb_ufo_3(int face, int x, int y, int width, int height) {
        return face != 4 && face != 5 ? 1521024948 : 0;
    }

    private static int lmb_ufo_2(int face, int x, int y, int width, int height) {
        return face == 5 ? 0 : (y != 0 && face != 4 ? 1519048948 : 2026435839);
    }

    private static void lmb_ufo_1(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        hover(transform, inputs, 0.6F, 1.8F, 10.0F)
            .rotateZ(PixelModelPrimitives.rad(5.0F * PixelModelPrimitives.sin(inputs.timeSeconds * 1.1F)))
            .rotateY(inputs.timeSeconds * 0.9F);
    }

    private static int lmb_ufo_0(int face, int x, int y, int width, int height) {
        return face != 4 && face != 5 && x % 3 == 1 ? PixelModelPrimitives.rgb(x % 2 == 0 ? 5959935 : 16739032) : 0;
    }

    private static void lmb_ember_3(
        CosmeticModel.Pose bodyPose, float orbitDirection, float orbitPhase, Matrix4f transform, CosmeticPoseInputs inputs, float[] state
    ) {
        bodyPose.apply(transform, inputs, state);
        transform.rotateY(orbitDirection * inputs.timeSeconds * 1.8F + orbitPhase)
            .translate(
                orbitDirection > 0.0F ? 5.0F : 4.0F, orbitDirection * 1.2F + 0.8F * PixelModelPrimitives.sin(inputs.timeSeconds * 2.4F + orbitPhase), 0.0F
            );
    }

    private static int lmb_ember_2(int[] flameColors, int face, int x, int y, int width, int height) {
        return PixelModelPrimitives.rgb(flameColors[face == 4 ? 1 : (face == 5 ? 4 : y + 1)]);
    }

    private static void lmb_ember_1(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        hover(transform, inputs, 0.8F, 2.0F, 10.0F);
    }

    private static int lmb_ember_0(int[] flameColors, int face, int x, int y, int width, int height) {
        return PixelModelPrimitives.rgb(flameColors[face == 4 ? 0 : (face == 5 ? 4 : Math.min(4, y + ((x * 7 + y * 3 + face) % 4 == 0 ? 1 : 0)))]);
    }

    private static void lmb_magmaCube_3(float sliceIndex, Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        float bounceAmount = bounce(inputs.timeSeconds);
        transform.translate(0.0F, 2.6F * bounceAmount + sliceIndex * (2.0F + 1.1F * bounceAmount), 0.0F);
    }

    private static int lmb_magmaCube_2(int face, int x, int y, int width, int height) {
        return face != 0 || y != 1 ? 0 : (x != 1 && x != 4 ? (x != 0 && x != 5 ? 0 : PixelModelPrimitives.rgb(16747038)) : PixelModelPrimitives.rgb(16769130));
    }

    private static void lmb_magmaCube_1(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        transform.translate(0.0F, 2.6F * bounce(inputs.timeSeconds), 0.0F);
    }

    private static int lmb_magmaCube_0(int face, int x, int y, int width, int height) {
        return PixelModelPrimitives.rgb((x + y) % 2 == 0 ? 16751134 : 16762940);
    }

    private static void lmb_cloud_2(
        float phaseOffset, CosmeticModel.Pose bodyPose, float offsetX, float offsetZ, Matrix4f transform, CosmeticPoseInputs inputs, float[] state
    ) {
        float fallPhase = (inputs.timeSeconds * 0.9F + phaseOffset) % 1.0F;
        bodyPose.apply(transform, inputs, state);
        transform.translate(offsetX, -2.0F - 6.0F * fallPhase, offsetZ).scale(1.0F - 0.7F * fallPhase * fallPhase);
    }

    private static int lmb_cloud_1(int face, int x, int y, int width, int height) {
        return PixelModelPrimitives.rgb(y == 0 ? 11066623 : 4892912);
    }

    private static void lmb_cloud_0(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        hover(transform, inputs, 0.7F, 1.4F, 8.0F);
    }

    private static void lmb_dragon_4(CosmeticModel.Pose bodyPose, float side, Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        bodyPose.apply(transform, inputs, state);
        transform.translate(side * 1.5F, 1.5F, -0.5F)
            .rotateY(PixelModelPrimitives.rad(-side * 18.0F))
            .rotateZ(PixelModelPrimitives.rad(side * (10.0F + 38.0F * PixelModelPrimitives.sin(inputs.timeSeconds * 11.0F))));
    }

    private static void lmb_dragon_3(CosmeticModel.Pose bodyPose, Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        bodyPose.apply(transform, inputs, state);
        transform.translate(0.0F, -0.5F, -4.0F)
            .rotateY(PixelModelPrimitives.rad(22.0F * PixelModelPrimitives.sin(inputs.timeSeconds * 3.1F)))
            .rotateX(PixelModelPrimitives.rad(8.0F * PixelModelPrimitives.sin(inputs.timeSeconds * 2.3F)));
    }

    private static void lmb_dragon_2(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        hover(transform, inputs, 0.9F, 2.6F, 14.0F);
    }

    private static int lmb_dragon_1(PixelModelPrimitives.Skin bellySkin, PixelModelPrimitives.Skin bodySkin, int face, int x, int y, int width, int height) {
        return face == 5 ? bellySkin.at(face, x, y, width, height) : bodySkin.at(face, x, y, width, height);
    }

    private static int lmb_dragon_0(PixelModelPrimitives.Skin bellySkin, PixelModelPrimitives.Skin bodySkin, int face, int x, int y, int width, int height) {
        return face == 5 ? bellySkin.at(face, x, y, width, height) : bodySkin.at(face, x, y, width, height);
    }

    private static void lmb_owl_2(CosmeticModel.Pose bodyPose, float side, Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        bodyPose.apply(transform, inputs, state);
        transform.translate(side * 3.0F, 1.5F, 0.0F)
            .rotateZ(PixelModelPrimitives.rad(side * (26.0F + 30.0F * PixelModelPrimitives.sin(inputs.timeSeconds * 9.0F))));
    }

    private static int lmb_owl_1(PixelModelPrimitives.Skin wingSkin, int face, int x, int y, int width, int height) {
        return y >= height - 2 && (x + y) % 2 == 0 ? PixelModelPrimitives.rgb(13150328) : wingSkin.at(face, x, y, width, height);
    }

    private static void lmb_owl_0(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        hover(transform, inputs, 0.9F, 2.2F, 12.0F);
    }

    private static void lmb_bee_3(CosmeticModel.Pose bodyPose, float side, Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        bodyPose.apply(transform, inputs, state);
        transform.translate(side, 2.6F, 0.0F).rotateZ(PixelModelPrimitives.rad(side * (18.0F + 34.0F * PixelModelPrimitives.sin(inputs.timeSeconds * 38.0F))));
    }

    private static int lmb_bee_2(int face, int x, int y, int width, int height) {
        return (x + y) % 3 == 0 ? -1258291201 : -1764430593;
    }

    private static void lmb_bee_1(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        hover(transform, inputs, 0.8F, 3.0F, 14.0F).rotateY(PixelModelPrimitives.rad(10.0F * PixelModelPrimitives.sin(inputs.timeSeconds * 1.3F)));
    }

    private static int lmb_bee_0(
        PixelModelPrimitives.Art faceArt, int stripeColor, int lightColor, int darkColor, int baseColor, int face, int x, int y, int width, int height
    ) {
        if (face == 0) {
            return faceArt.at(x, y);
        } else if (face == 1) {
            return stripeColor;
        } else {
            int stripeCoordinate = face == 4 ? 6 - y : (face == 5 ? y : (face == 2 ? x : 6 - x));
            if (stripeCoordinate != 2 && stripeCoordinate != 4 && stripeCoordinate != 6) {
                return face == 4 ? lightColor : (face == 5 ? darkColor : (y == 0 ? lightColor : (y == height - 1 ? darkColor : baseColor)));
            } else {
                return stripeColor;
            }
        }
    }

    private static void lmb_jellyfish_4(float offsetX, float offsetZ, float phaseOffset, Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        hover(transform, inputs, 0.9F, 1.3F, 12.0F)
            .translate(offsetX, 0.2F, offsetZ)
            .rotateX(
                PixelModelPrimitives.rad(
                    -22.0F * Math.min(1.0F, inputs.walkAnimationSpeed) + 9.0F * PixelModelPrimitives.sin(inputs.timeSeconds * 2.6F - 0.8F - phaseOffset)
                )
            )
            .rotateZ(PixelModelPrimitives.rad(7.0F * PixelModelPrimitives.sin(inputs.timeSeconds * 1.9F - phaseOffset)));
    }

    private static int lmb_jellyfish_3(int face, int x, int y, int width, int height) {
        return PixelModelPrimitives.rgb(y % 2 == 0 ? 16027588 : 14052008);
    }

    private static void lmb_jellyfish_2(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        float pulse = PixelModelPrimitives.sin(inputs.timeSeconds * 2.6F);
        hover(transform, inputs, 0.9F, 1.3F, 12.0F).scale(1.0F + 0.07F * pulse, 1.0F - 0.09F * pulse, 1.0F + 0.07F * pulse);
    }

    private static int lmb_jellyfish_1(int face, int x, int y, int width, int height) {
        return PixelModelPrimitives.rgb(face == 4 ? 16777215 : 16769266);
    }

    private static int lmb_jellyfish_0(PixelModelPrimitives.Skin bellSkin, int face, int x, int y, int width, int height) {
        return face == 5 ? 0 : bellSkin.at(face, x, y, width, height);
    }

    private static void lmb_bat_2(float side, Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        hover(transform, inputs, 0.9F, 7.0F, 18.0F)
            .translate(side * 2.0F, 1.0F, 0.0F)
            .rotateZ(PixelModelPrimitives.rad(side * (12.0F + 42.0F * PixelModelPrimitives.sin(inputs.timeSeconds * 14.0F))));
    }

    private static void lmb_bat_1(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        hover(transform, inputs, 0.9F, 7.0F, 18.0F);
    }

    private static int lmb_bat_0(int face, int x, int y, int width, int height) {
        return face == 0 && y == 1 && (x == 0 || x == 3) ? PixelModelPrimitives.rgb(16730698) : 0;
    }

    private static void lmb_star_2(float orbitPhase, Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        hover(transform, inputs, 0.8F, 2.4F, 10.0F)
            .rotateZ(PixelModelPrimitives.rad(20.0F))
            .rotateY(inputs.timeSeconds * 2.4F + orbitPhase)
            .translate(5.5F, 0.0F, 0.0F)
            .scale(0.6F + 0.35F * PixelModelPrimitives.sin(inputs.timeSeconds * 5.0F + orbitPhase));
    }

    private static int lmb_star_1(int face, int x, int y, int width, int height) {
        return PixelModelPrimitives.rgb(16774328);
    }

    private static void lmb_star_0(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        hover(transform, inputs, 0.8F, 2.4F, 10.0F)
            .rotateY(PixelModelPrimitives.rad(24.0F * PixelModelPrimitives.sin(inputs.timeSeconds * 1.1F)))
            .rotateZ(PixelModelPrimitives.rad(6.0F * PixelModelPrimitives.sin(inputs.timeSeconds * 1.9F)));
    }

    private static void lmb_drone_3(float armAngleDegrees, float spinRate, Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        hover(transform, inputs, 0.4F, 2.6F, 16.0F)
            .rotateY(PixelModelPrimitives.rad(armAngleDegrees))
            .translate(6.5F, 1.0F, 0.0F)
            .rotateY(inputs.timeSeconds * spinRate);
    }

    private static void lmb_drone_2(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        hover(transform, inputs, 0.4F, 2.6F, 16.0F);
    }

    private static int lmb_drone_1(int face, int x, int y, int width, int height) {
        return PixelModelPrimitives.rgb(16734810);
    }

    private static int lmb_drone_0(int face, int x, int y, int width, int height) {
        return face == 0 ? PixelModelPrimitives.rgb(x == 1 ? 14876667 : 8254442) : 0;
    }

    private static void lmb_ghost_0(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        hover(transform, inputs, 0.7F, 2.0F, 14.0F).rotateZ(PixelModelPrimitives.rad(5.0F * PixelModelPrimitives.sin(inputs.timeSeconds * 1.3F)));
    }

    private static int lmb_faded_0(PixelModelPrimitives.Skin skin, int alpha, int face, int x, int y, int width, int height) {
        return skin.at(face, x, y, width, height) & 16777215 | alpha << 24;
    }

    public static PixelModelPrimitives.Skin makeReturn444(PixelModelPrimitives.Skin skin, int i) {
        return (_p0, _p1, _p2, _p3, _p4) -> PetCosmetics.readValue847(skin, i, _p0, _p1, _p2, _p3, _p4);
    }

    public static CosmeticModel.Pose makePose7(float f, float f2) {
        return (_p0, _p1, _p2) -> { PetCosmetics.writeValue522(f, f2, _p0, _p1, _p2); };
    }

    public static CosmeticModel.Pose makePose8(float f) {
        return (_p0, _p1, _p2) -> { PetCosmetics.writeValue524(f, _p0, _p1, _p2); };
    }

    public static CosmeticModel.Pose makePose9(float f) {
        return (_p0, _p1, _p2) -> { PetCosmetics.writeValue526(f, _p0, _p1, _p2); };
    }

    public static PixelModelPrimitives.Skin makeSkin22(PixelModelPrimitives.Skin skin) {
        return (_p0, _p1, _p2, _p3, _p4) -> PetCosmetics.readValue852(skin, _p0, _p1, _p2, _p3, _p4);
    }

    public static CosmeticModel.Pose makePose10(float f, float f2, float f3) {
        return (_p0, _p1, _p2) -> { PetCosmetics.writeValue528(f, f2, f3, _p0, _p1, _p2); };
    }

    public static PixelModelPrimitives.Skin makeSkin23(PixelModelPrimitives.Art art, int i, int i2, int i3, int i4) {
        return (_p0, _p1, _p2, _p3, _p4) -> PetCosmetics.readValue855(art, i, i2, i3, i4, _p0, _p1, _p2, _p3, _p4);
    }

    public static CosmeticModel.Pose makePose11(CosmeticModel.Pose pose, float f) {
        return (_p0, _p1, _p2) -> { PetCosmetics.writeValue530(pose, f, _p0, _p1, _p2); };
    }

    public static PixelModelPrimitives.Skin makeSkin24(PixelModelPrimitives.Skin skin) {
        return (_p0, _p1, _p2, _p3, _p4) -> PetCosmetics.readValue857(skin, _p0, _p1, _p2, _p3, _p4);
    }

    public static CosmeticModel.Pose makePose12(CosmeticModel.Pose pose, float f) {
        return (_p0, _p1, _p2) -> { PetCosmetics.writeValue532(pose, f, _p0, _p1, _p2); };
    }

    public static PixelModelPrimitives.Skin makeSkin25(PixelModelPrimitives.Skin skin, PixelModelPrimitives.Skin skin2) {
        return (_p0, _p1, _p2, _p3, _p4) -> PetCosmetics.readValue858(skin, skin2, _p0, _p1, _p2, _p3, _p4);
    }

    public static PixelModelPrimitives.Skin makeSkin26(PixelModelPrimitives.Skin skin, PixelModelPrimitives.Skin skin2) {
        return (_p0, _p1, _p2, _p3, _p4) -> PetCosmetics.readValue859(skin, skin2, _p0, _p1, _p2, _p3, _p4);
    }

    public static CosmeticModel.Pose makePose13(CosmeticModel.Pose pose) {
        return (_p0, _p1, _p2) -> { PetCosmetics.writeValue534(pose, _p0, _p1, _p2); };
    }

    public static CosmeticModel.Pose makePose14(CosmeticModel.Pose pose, float f) {
        return (_p0, _p1, _p2) -> { PetCosmetics.writeValue535(pose, f, _p0, _p1, _p2); };
    }

    public static CosmeticModel.Pose makePose15(float f, CosmeticModel.Pose pose, float f2, float f3) {
        return (_p0, _p1, _p2) -> { PetCosmetics.writeValue537(f, pose, f2, f3, _p0, _p1, _p2); };
    }

    public static CosmeticModel.Pose makePose16(float f) {
        return (_p0, _p1, _p2) -> { PetCosmetics.writeValue539(f, _p0, _p1, _p2); };
    }

    public static PixelModelPrimitives.Skin makeSkin27(int[] ints) {
        return (_p0, _p1, _p2, _p3, _p4) -> PetCosmetics.readValue863(ints, _p0, _p1, _p2, _p3, _p4);
    }

    public static PixelModelPrimitives.Skin makeSkin28(int[] ints) {
        return (_p0, _p1, _p2, _p3, _p4) -> PetCosmetics.readValue864(ints, _p0, _p1, _p2, _p3, _p4);
    }

    public static CosmeticModel.Pose makePose17(CosmeticModel.Pose pose, float f, float f2) {
        return (_p0, _p1, _p2) -> { PetCosmetics.writeValue541(pose, f, f2, _p0, _p1, _p2); };
    }

    public static CosmeticModel.Pose makePose18(CosmeticModel.Pose pose) {
        return (_p0, _p1, _p2) -> { PetCosmetics.writeValue543(pose, _p0, _p1, _p2); };
    }

    public static int readValue847(PixelModelPrimitives.Skin skin, int i, int i2, int i3, int i4, int i5, int i6) {
        return lmb_faded_0(skin, i, i2, i3, i4, i5, i6);
    }

    public static void writeValue520(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_ghost_0(matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue848(int i, int i2, int i3, int i4, int i5) {
        return lmb_drone_0(i, i2, i3, i4, i5);
    }

    public static int readValue849(int i, int i2, int i3, int i4, int i5) {
        return lmb_drone_1(i, i2, i3, i4, i5);
    }

    public static void writeValue521(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_drone_2(matrix, cosmeticPoseInputs, floats);
    }

    public static void writeValue522(float f, float f2, Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_drone_3(f, f2, matrix, cosmeticPoseInputs, floats);
    }

    public static void writeValue523(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_star_0(matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue850(int i, int i2, int i3, int i4, int i5) {
        return lmb_star_1(i, i2, i3, i4, i5);
    }

    public static void writeValue524(float f, Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_star_2(f, matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue851(int i, int i2, int i3, int i4, int i5) {
        return lmb_bat_0(i, i2, i3, i4, i5);
    }

    public static void writeValue525(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_bat_1(matrix, cosmeticPoseInputs, floats);
    }

    public static void writeValue526(float f, Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_bat_2(f, matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue852(PixelModelPrimitives.Skin skin, int i, int i2, int i3, int i4, int i5) {
        return lmb_jellyfish_0(skin, i, i2, i3, i4, i5);
    }

    public static int readValue853(int i, int i2, int i3, int i4, int i5) {
        return lmb_jellyfish_1(i, i2, i3, i4, i5);
    }

    public static void writeValue527(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_jellyfish_2(matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue854(int i, int i2, int i3, int i4, int i5) {
        return lmb_jellyfish_3(i, i2, i3, i4, i5);
    }

    public static void writeValue528(float f, float f2, float f3, Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_jellyfish_4(f, f2, f3, matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue855(PixelModelPrimitives.Art art, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9) {
        return lmb_bee_0(art, i, i2, i3, i4, i5, i6, i7, i8, i9);
    }

    public static void writeValue529(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_bee_1(matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue856(int i, int i2, int i3, int i4, int i5) {
        return lmb_bee_2(i, i2, i3, i4, i5);
    }

    public static void writeValue530(CosmeticModel.Pose pose, float f, Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_bee_3(pose, f, matrix, cosmeticPoseInputs, floats);
    }

    public static void writeValue531(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_owl_0(matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue857(PixelModelPrimitives.Skin skin, int i, int i2, int i3, int i4, int i5) {
        return lmb_owl_1(skin, i, i2, i3, i4, i5);
    }

    public static void writeValue532(CosmeticModel.Pose pose, float f, Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_owl_2(pose, f, matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue858(PixelModelPrimitives.Skin skin, PixelModelPrimitives.Skin skin2, int i, int i2, int i3, int i4, int i5) {
        return lmb_dragon_0(skin, skin2, i, i2, i3, i4, i5);
    }

    public static int readValue859(PixelModelPrimitives.Skin skin, PixelModelPrimitives.Skin skin2, int i, int i2, int i3, int i4, int i5) {
        return lmb_dragon_1(skin, skin2, i, i2, i3, i4, i5);
    }

    public static void writeValue533(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_dragon_2(matrix, cosmeticPoseInputs, floats);
    }

    public static void writeValue534(CosmeticModel.Pose pose, Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_dragon_3(pose, matrix, cosmeticPoseInputs, floats);
    }

    public static void writeValue535(CosmeticModel.Pose pose, float f, Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_dragon_4(pose, f, matrix, cosmeticPoseInputs, floats);
    }

    public static void writeValue536(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_cloud_0(matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue860(int i, int i2, int i3, int i4, int i5) {
        return lmb_cloud_1(i, i2, i3, i4, i5);
    }

    public static void writeValue537(float f, CosmeticModel.Pose pose, float f2, float f3, Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_cloud_2(f, pose, f2, f3, matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue861(int i, int i2, int i3, int i4, int i5) {
        return lmb_magmaCube_0(i, i2, i3, i4, i5);
    }

    public static void writeValue538(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_magmaCube_1(matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue862(int i, int i2, int i3, int i4, int i5) {
        return lmb_magmaCube_2(i, i2, i3, i4, i5);
    }

    public static void writeValue539(float f, Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_magmaCube_3(f, matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue863(int[] ints, int i, int i2, int i3, int i4, int i5) {
        return lmb_ember_0(ints, i, i2, i3, i4, i5);
    }

    public static void writeValue540(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_ember_1(matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue864(int[] ints, int i, int i2, int i3, int i4, int i5) {
        return lmb_ember_2(ints, i, i2, i3, i4, i5);
    }

    public static void writeValue541(CosmeticModel.Pose pose, float f, float f2, Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_ember_3(pose, f, f2, matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue865(int i, int i2, int i3, int i4, int i5) {
        return lmb_ufo_0(i, i2, i3, i4, i5);
    }

    public static void writeValue542(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_ufo_1(matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue866(int i, int i2, int i3, int i4, int i5) {
        return lmb_ufo_2(i, i2, i3, i4, i5);
    }

    public static int readValue867(int i, int i2, int i3, int i4, int i5) {
        return lmb_ufo_3(i, i2, i3, i4, i5);
    }

    public static int readValue868(int i, int i2, int i3, int i4, int i5) {
        return lmb_ufo_4(i, i2, i3, i4, i5);
    }

    public static void writeValue543(CosmeticModel.Pose pose, Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_ufo_5(pose, matrix, cosmeticPoseInputs, floats);
    }

    static {
        CosmeticModel.Anchor root = CosmeticModel.Anchor.ROOT;
        ROOT = root;
    }

}
