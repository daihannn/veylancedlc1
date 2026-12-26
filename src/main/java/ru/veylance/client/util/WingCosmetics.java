package ru.veylance.client.util;
import ru.veylance.client.cosmetic.CosmeticMesh;
import ru.veylance.client.cosmetic.CosmeticModel;
import ru.veylance.client.cosmetic.CosmeticPoseInputs;

import java.util.function.IntPredicate;
import java.util.function.IntUnaryOperator;
import org.joml.Matrix4f;

public final class WingCosmetics {
    private static final CosmeticModel.Anchor BODY;
    private static final int count354 = 0;
    private static final float ratio778 = -3.0F;
    private static final WingCosmetics.Flight FEATHER_FLIGHT;
    private static final WingCosmetics.Flight MEMBRANE_FLIGHT;
    private static final WingCosmetics.Flight FLUTTER_FLIGHT;

    private WingCosmetics() {
    }

    private static WingCosmetics.Joint shoulder(WingCosmetics.Flight flight) {
        return makeReturn558(flight);
    }

    private static WingCosmetics.Joint wrist(WingCosmetics.Flight flight, float pivotX, float pivotY) {
        return makeReturn559(pivotX, pivotY, flight);
    }

    private static void addMirroredPiece(CosmeticModel model, SpriteCanvas canvas, float depth, CosmeticMesh.Layer layer, WingCosmetics.Joint... joints) {
        PixelModelPrimitives.Art art = canvas.art();

        for (int sideSign = 1; sideSign >= -1; sideSign -= 2) {
            float sideScale = sideSign;
            CosmeticMesh mesh = new CosmeticMesh().layer(layer);
            mesh.scale(sideScale, 1.0F, 1.0F);
            PixelModelPrimitives.sprite(mesh, art, -canvas.originX(), canvas.originY(), depth, 1.0F);
            model.addPosedPart(BODY, mesh, makePose21(joints, sideScale));
        }
    }

    private static IntPredicate from(SpriteCanvas.Ramp ramp, int startIndex) {
        return makeReturn560(startIndex, ramp);
    }

    private static void featherFan(
        SpriteCanvas canvas,
        int count,
        float startX,
        float startY,
        float endX,
        float endY,
        float startAngleDegrees,
        float endAngleDegrees,
        float startLength,
        float endLength,
        float featherWidth,
        SpriteCanvas.Ink ink,
        IntUnaryOperator outline
    ) {
        for (int featherIndex = 0; featherIndex < count; featherIndex++) {
            float fanFraction = count == 1 ? 0.0F : (float)featherIndex / (count - 1);
            float rootX = PixelModelPrimitives.lerp(startX, endX, fanFraction);
            float rootY = PixelModelPrimitives.lerp(startY, endY, fanFraction);
            double angleRadians = Math.toRadians(PixelModelPrimitives.lerp(startAngleDegrees, endAngleDegrees, fanFraction));
            float length = PixelModelPrimitives.lerp(startLength, endLength, fanFraction);
            SpriteCanvas featherCanvas = canvas.blank();
            featherCanvas.feather(
                rootX, rootY, rootX + (float)Math.cos(angleRadians) * length, rootY + (float)Math.sin(angleRadians) * length, featherWidth, ink
            );
            featherCanvas.rim(outline);
            canvas.stamp(featherCanvas);
        }
    }

    private static CosmeticModel featheredWings(WingCosmetics.Plumage plumage, WingCosmetics.Flight flight) {
        CosmeticModel model = new CosmeticModel().hides(2).onTick(flight.tick());
        WingCosmetics.Joint shoulderJoint = shoulder(flight);
        WingCosmetics.Joint wristJoint = wrist(flight, 6.0F, 5.0F);
        SpriteCanvas innerFlightCanvas = new SpriteCanvas(19, 22, 4, 8);
        SpriteCanvas innerCoverCanvas = new SpriteCanvas(19, 22, 4, 8);
        featherFan(
            innerFlightCanvas, 3, 0.3F, -0.6F, 4.5F, 3.0F, -78.0F, -62.0F, 10.0F, 13.5F, 2.3F, plumage.flight(), WingCosmetics.Plumage.readOutline(plumage)
        );
        featherFan(
            innerCoverCanvas, 3, 0.0F, 0.2F, 4.5F, 3.9F, -82.0F, -66.0F, 5.5F, 7.5F, 2.3F, plumage.cover(), WingCosmetics.Plumage.readOutline(plumage)
        );
        featherFan(
            innerCoverCanvas, 4, -0.6F, 0.9F, 5.0F, 5.2F, -88.0F, -70.0F, 2.8F, 3.4F, 1.9F, plumage.fluff(), WingCosmetics.Plumage.readOutline(plumage)
        );
        SpriteCanvas outerFlightCanvas = new SpriteCanvas(27, 22, 4, 8);
        SpriteCanvas outerCoverCanvas = new SpriteCanvas(27, 22, 4, 8);
        featherFan(
            outerFlightCanvas, 4, 0.0F, -0.8F, 5.5F, 3.1F, -52.0F, 2.0F, 13.0F, 14.5F, 2.3F, plumage.flight(), WingCosmetics.Plumage.readOutline(plumage)
        );
        featherFan(outerCoverCanvas, 4, 0.0F, 0.0F, 5.5F, 3.5F, -56.0F, -6.0F, 7.0F, 7.6F, 2.3F, plumage.cover(), WingCosmetics.Plumage.readOutline(plumage));
        featherFan(
            outerCoverCanvas, 4, 0.0F, 0.8F, 5.5F, 4.0F, -62.0F, -14.0F, 3.0F, 3.4F, 1.9F, plumage.fluff(), WingCosmetics.Plumage.readOutline(plumage)
        );
        SpriteCanvas innerGlowCanvas = innerFlightCanvas.take(WingCosmetics.Plumage.readGlows(plumage));
        SpriteCanvas outerGlowCanvas = outerFlightCanvas.take(WingCosmetics.Plumage.readGlows(plumage));
        addMirroredPiece(model, outerFlightCanvas, 0.5F, CosmeticMesh.Layer.SOLID, shoulderJoint, wristJoint);
        addMirroredPiece(model, outerGlowCanvas, 0.5F, CosmeticMesh.Layer.GLOW, shoulderJoint, wristJoint);
        addMirroredPiece(model, outerCoverCanvas, -0.5F, CosmeticMesh.Layer.SOLID, shoulderJoint, wristJoint);
        addMirroredPiece(model, innerFlightCanvas, 0.0F, CosmeticMesh.Layer.SOLID, shoulderJoint);
        addMirroredPiece(model, innerGlowCanvas, 0.0F, CosmeticMesh.Layer.GLOW, shoulderJoint);
        addMirroredPiece(model, innerCoverCanvas, -1.0F, CosmeticMesh.Layer.SOLID, shoulderJoint);
        return model;
    }

    public static CosmeticModel angel() {
        return featheredWings(
            new WingCosmetics.Plumage(
                new SpriteCanvas.Ramp(14542065, 15856890, 16777215),
                new SpriteCanvas.Ramp(16777215, 16777215),
                0.75F,
                new SpriteCanvas.Ramp(15265270, 16317181, 16777215),
                new SpriteCanvas.Ramp(16054267, 16777215),
                ((IntUnaryOperator)((_p0) -> WingCosmetics.readValue1209(_p0))),
                ((IntPredicate)((_p0) -> WingCosmetics.readValue1211(_p0)))
            ),
            FEATHER_FLIGHT
        );
    }

    public static CosmeticModel raven() {
        SpriteCanvas.Ramp ramp = new SpriteCanvas.Ramp(4860550, 7618760, 11037936, 13805823);
        return featheredWings(
            new WingCosmetics.Plumage(
                new SpriteCanvas.Ramp(1315867, 1973800, 2631732),
                ramp,
                0.55F,
                new SpriteCanvas.Ramp(1579039, 2368559, 3158077),
                new SpriteCanvas.Ramp(2763320, 3947598),
                ((IntUnaryOperator)((_p0) -> WingCosmetics.readValue1212(_p0))),
                from(ramp, 1)
            ),
            FEATHER_FLIGHT
        );
    }

    public static CosmeticModel phoenix() {
        SpriteCanvas.Ramp ramp = new SpriteCanvas.Ramp(16091676, 16758836, 16769658, 16775376);
        return featheredWings(
            new WingCosmetics.Plumage(
                new SpriteCanvas.Ramp(9313292, 12728846, 15229978),
                ramp,
                0.5F,
                new SpriteCanvas.Ramp(11546126, 14439698, 16091676),
                new SpriteCanvas.Ramp(15902010, 16767082),
                ((IntUnaryOperator)((_p0) -> WingCosmetics.readValue1213(_p0))),
                from(ramp, 1)
            ),
            FEATHER_FLIGHT
        );
    }

    private static void membranePanels(SpriteCanvas canvas, float[] anglesDegrees, float[] lengths, float[] curvatures, SpriteCanvas.Ink ink) {
        for (int panelIndex = 0; panelIndex + 1 < anglesDegrees.length; panelIndex++) {
            canvas.web(
                new float[]{anglesDegrees[panelIndex], anglesDegrees[panelIndex + 1]},
                new float[]{lengths[panelIndex], lengths[panelIndex + 1]},
                curvatures[panelIndex],
                ink
            );
        }
    }

    private static void radialStrokes(SpriteCanvas canvas, float[] anglesDegrees, float[] lengths, int startIndex, float strokeWidth, SpriteCanvas.Ink ink) {
        for (int rayIndex = startIndex; rayIndex < anglesDegrees.length; rayIndex++) {
            double angleRadians = Math.toRadians(anglesDegrees[rayIndex]);
            canvas.stroke(0.0F, 0.0F, (float)Math.cos(angleRadians) * lengths[rayIndex], (float)Math.sin(angleRadians) * lengths[rayIndex], strokeWidth, ink);
        }
    }

    private static CosmeticModel membraneWings(WingCosmetics.Hide hide, WingCosmetics.Flight flight) {
        CosmeticModel model = new CosmeticModel().hides(2).onTick(flight.tick());
        WingCosmetics.Joint shoulderJoint = shoulder(flight);
        WingCosmetics.Joint wristJoint = wrist(flight, 7.5F, 7.5F);
        float wristAngleDegrees = (float)Math.toDegrees(Math.atan2(7.5, 7.5));
        float wristLength = (float)Math.hypot(7.5, 7.5);
        SpriteCanvas innerMembrane = new SpriteCanvas(18, 24, 3, 11);
        SpriteCanvas innerBones = new SpriteCanvas(18, 24, 3, 11);
        membranePanels(
            innerMembrane,
            new float[]{-90.0F, -27.0F, wristAngleDegrees},
            new float[]{9.5F, 9.4F, wristLength},
            new float[]{2.2F, 1.1F},
            WingCosmetics.Hide.readSkin(hide)
        );
        innerBones.stroke(-0.5F, -0.3F, 7.5F, 7.5F, 1.25F, WingCosmetics.Hide.readArm(hide));
        innerBones.stroke(7.5F, 7.5F, 6.9F, 10.7F, 0.75F, WingCosmetics.Hide.readFinger(hide));
        float[] outerAngles = new float[]{-104.0F, -88.0F, -60.0F, -30.0F, 2.0F};
        float[] outerLengths = new float[]{9.0F, 11.5F, 13.0F, 13.0F, 10.0F};
        SpriteCanvas outerMembrane = new SpriteCanvas(22, 22, 4, 5);
        SpriteCanvas outerBones = new SpriteCanvas(22, 22, 4, 5);
        membranePanels(outerMembrane, outerAngles, outerLengths, new float[]{0.4F, 2.6F, 2.8F, 2.4F}, WingCosmetics.Hide.readSkin(hide));
        radialStrokes(outerBones, outerAngles, outerLengths, 1, 0.55F, WingCosmetics.Hide.readFinger(hide));
        if (WingCosmetics.Hide.readEmber(hide) != null) {
            emberEdges(innerMembrane, WingCosmetics.Hide.readEmber(hide));
            emberEdges(outerMembrane, WingCosmetics.Hide.readEmber(hide));
        }

        SpriteCanvas innerMembraneGlow = innerMembrane.take(WingCosmetics.Hide.readGlows2(hide));
        SpriteCanvas outerMembraneGlow = outerMembrane.take(WingCosmetics.Hide.readGlows2(hide));
        SpriteCanvas innerBoneGlow = innerBones.take(WingCosmetics.Hide.readGlows2(hide));
        SpriteCanvas outerBoneGlow = outerBones.take(WingCosmetics.Hide.readGlows2(hide));
        addMirroredPiece(model, innerMembrane, 0.5F, CosmeticMesh.Layer.SOLID, shoulderJoint);
        addMirroredPiece(model, innerMembraneGlow, 0.5F, CosmeticMesh.Layer.GLOW, shoulderJoint);
        addMirroredPiece(model, outerMembrane, 0.0F, CosmeticMesh.Layer.SOLID, shoulderJoint, wristJoint);
        addMirroredPiece(model, outerMembraneGlow, 0.0F, CosmeticMesh.Layer.GLOW, shoulderJoint, wristJoint);
        addMirroredPiece(model, outerBones, -0.5F, CosmeticMesh.Layer.SOLID, shoulderJoint, wristJoint);
        addMirroredPiece(model, outerBoneGlow, -0.5F, CosmeticMesh.Layer.GLOW, shoulderJoint, wristJoint);
        addMirroredPiece(model, innerBones, -0.75F, CosmeticMesh.Layer.SOLID, shoulderJoint);
        addMirroredPiece(model, innerBoneGlow, -0.75F, CosmeticMesh.Layer.GLOW, shoulderJoint);
        return model;
    }

    private static void emberEdges(SpriteCanvas canvas, SpriteCanvas.Ramp ramp) {
        for (int pixelY = 0; pixelY < canvas.height; pixelY++) {
            for (int pixelX = 0; pixelX < canvas.width; pixelX++) {
                if (canvas.get(pixelX, pixelY) != 0 && (canvas.get(pixelX, pixelY + 1) == 0 || canvas.get(pixelX + 1, pixelY) == 0)) {
                    float noise = SpriteCanvas.noise(pixelX + 17, pixelY + 5);
                    if (noise > 0.3F) {
                        canvas.set(pixelX, pixelY, ramp.flat((noise - 0.3F) / 0.7F));
                    }
                }
            }
        }
    }

    private static SpriteCanvas.Ink leather(SpriteCanvas.Ramp ramp) {
        return makeReturn561(ramp);
    }

    private static SpriteCanvas.Ink boneLine(SpriteCanvas.Ramp ramp) {
        return makeReturn562(ramp);
    }

    private static SpriteCanvas.Ink boneArm(SpriteCanvas.Ramp ramp) {
        return makeReturn563(ramp);
    }

    public static CosmeticModel dragon() {
        SpriteCanvas.Ramp ramp = new SpriteCanvas.Ramp(3804436, 6166048, 9053232, 11876928, 14178896);
        SpriteCanvas.Ramp ramp2 = new SpriteCanvas.Ramp(3807772, 6961712, 11040856, 14465166, 16179904);
        return membraneWings(new WingCosmetics.Hide(leather(ramp), boneLine(ramp2), boneArm(ramp2), ((IntPredicate)((_p0) -> WingCosmetics.readValue1217(_p0))), null), MEMBRANE_FLIGHT);
    }

    public static CosmeticModel ender() {
        SpriteCanvas.Ramp membraneRamp = new SpriteCanvas.Ramp(460302, 1051678, 1708848, 2497352);
        SpriteCanvas.Ramp boneRamp = new SpriteCanvas.Ramp(2759242, 4860550, 7618760, 11037936, 14464255);
        SpriteCanvas.Ink baseInk = leather(membraneRamp);
        SpriteCanvas.Ink sparkledInk = makeInk(-1455873, -6660890, baseInk);
        IntPredicate rampGlowPredicate = from(boneRamp, 2);
        return membraneWings(
            new WingCosmetics.Hide(sparkledInk, boneLine(boneRamp), boneArm(boneRamp), makeIntPredicate3(-1455873, -6660890, rampGlowPredicate), null),
            MEMBRANE_FLIGHT
        );
    }

    public static CosmeticModel demon() {
        SpriteCanvas.Ramp membraneRamp = new SpriteCanvas.Ramp(1181192, 2099726, 3411990, 4855324);
        SpriteCanvas.Ramp boneRamp = new SpriteCanvas.Ramp(656389, 1705994, 3018258, 4855836, 6956072);
        SpriteCanvas.Ramp emberRamp = new SpriteCanvas.Ramp(13646354, 16742942, 16761418);
        SpriteCanvas.Ink perforatedInk = makeInk2(leather(membraneRamp));
        return membraneWings(new WingCosmetics.Hide(perforatedInk, boneLine(boneRamp), boneArm(boneRamp), from(emberRamp, 0), emberRamp), MEMBRANE_FLIGHT);
    }

    private static WingCosmetics.Joint flutter(float verticalOffset, float phaseOffset) {
        return makeReturn564(verticalOffset, phaseOffset);
    }

    private static CosmeticModel butterfly(WingCosmetics.Scales scales) {
        CosmeticModel model = new CosmeticModel().hides(2).onTick(FLUTTER_FLIGHT.tick());
        float[] upperAngles = new float[]{4.0F, 26.0F, 50.0F, 74.0F};
        float[] upperLengths = new float[]{11.5F, 16.5F, 16.0F, 10.5F};
        float[] lowerAngles = new float[]{-78.0F, -54.0F, -28.0F, -2.0F};
        float[] lowerLengths = new float[]{9.5F, 12.5F, 12.5F, 10.0F};
        SpriteCanvas upperCanvas = new SpriteCanvas(22, 22, 2, 19);
        SpriteCanvas lowerCanvas = new SpriteCanvas(18, 17, 2, 2);
        upperCanvas.web(upperAngles, upperLengths, -1.3F, scales.wing(upperAngles, upperLengths));
        lowerCanvas.web(lowerAngles, lowerLengths, -1.3F, scales.wing(lowerAngles, lowerLengths));
        addMirroredPiece(model, lowerCanvas, 0.4F, CosmeticMesh.Layer.SOLID, flutter(2.0F, 0.5F));
        addMirroredPiece(model, upperCanvas, 0.0F, CosmeticMesh.Layer.SOLID, flutter(1.0F, 0.0F));
        return model;
    }

    public static CosmeticModel morpho() {
        return butterfly(new WingCosmetics.Scales(new SpriteCanvas.Ramp(995210, 1791432, 3114736, 6272767, 11067647), 790038, 1188938, 15267071));
    }

    public static CosmeticModel monarch() {
        return butterfly(new WingCosmetics.Scales(new SpriteCanvas.Ramp(11027470, 13919258, 15631396, 16427068, 16762976), 1445900, 2758156, 16774368));
    }

    public static CosmeticModel fairy() {
        CosmeticModel model = new CosmeticModel().hides(2).onTick(FLUTTER_FLIGHT.tick());
        SpriteCanvas.Ramp ramp = new SpriteCanvas.Ramp(9431295, 12120319, 14207231, 16040176);
        float[] upperAngles = new float[]{18.0F, 34.0F, 52.0F, 66.0F};
        float[] upperLengths = new float[]{10.0F, 17.0F, 17.0F, 10.0F};
        float[] lowerAngles = new float[]{-62.0F, -46.0F, -28.0F, -12.0F};
        float[] lowerLengths = new float[]{8.0F, 12.5F, 12.5F, 8.0F};
        SpriteCanvas upperMembrane = new SpriteCanvas(20, 21, 2, 18);
        SpriteCanvas lowerMembrane = new SpriteCanvas(16, 15, 2, 2);
        SpriteCanvas upperVeins = new SpriteCanvas(20, 21, 2, 18);
        SpriteCanvas lowerVeins = new SpriteCanvas(16, 15, 2, 2);
        SpriteCanvas.Ink membraneInk = makeInk3(ramp);
        SpriteCanvas.Ink veinInk = ((SpriteCanvas.Ink)((_p0, _p1, _p2, _p3) -> WingCosmetics.readValue5(_p0, _p1, _p2, _p3)));
        upperMembrane.web(upperAngles, upperLengths, -1.5F, membraneInk);
        lowerMembrane.web(lowerAngles, lowerLengths, -1.3F, membraneInk);
        radialStrokes(upperVeins, new float[]{24.0F, 42.0F, 58.0F}, new float[]{13.5F, 17.0F, 13.5F}, 0, 0.5F, veinInk);
        radialStrokes(lowerVeins, new float[]{-54.0F, -37.0F, -20.0F}, new float[]{10.5F, 12.5F, 10.5F}, 0, 0.5F, veinInk);
        WingCosmetics.Joint upperJoint = flutter(1.0F, 0.0F);
        WingCosmetics.Joint lowerJoint = flutter(2.0F, 0.6F);
        addMirroredPiece(model, lowerMembrane, 0.4F, CosmeticMesh.Layer.TRANSLUCENT, lowerJoint);
        addMirroredPiece(model, lowerVeins, 0.4F, CosmeticMesh.Layer.GLOW, lowerJoint);
        addMirroredPiece(model, upperMembrane, 0.0F, CosmeticMesh.Layer.TRANSLUCENT, upperJoint);
        addMirroredPiece(model, upperVeins, 0.0F, CosmeticMesh.Layer.GLOW, upperJoint);
        return model;
    }

    private static CosmeticModel shards(SpriteCanvas.Ramp ramp, boolean glowing, float bevel, float[][] shardSpecs) {
        CosmeticModel model = new CosmeticModel().hides(2).onTick(((CosmeticModel.Tick)((_p0, _p1) -> { WingCosmetics.writeValue3(_p0, _p1); })));
        int highlightColor = ramp.top();

        for (int shardIndex = 0; shardIndex < shardSpecs.length; shardIndex++) {
            float angleDegrees = shardSpecs[shardIndex][0];
            float rootDistance = shardSpecs[shardIndex][1];
            float length = shardSpecs[shardIndex][2];
            float halfWidth = shardSpecs[shardIndex][3];
            float phaseIndex = shardIndex;
            float directionX = (float)Math.cos(Math.toRadians(angleDegrees));
            float directionY = (float)Math.sin(Math.toRadians(angleDegrees));
            float tipX = directionX * (rootDistance + length);
            float tipY = directionY * (rootDistance + length);
            int heightAboveOrigin = (int)Math.ceil(Math.max(0.0F, tipY) + halfWidth + 1.0F);
            int heightBelowOrigin = (int)Math.ceil(Math.max(0.0F, -tipY) + halfWidth + 1.0F);
            SpriteCanvas shardCanvas = new SpriteCanvas((int)Math.ceil(tipX + halfWidth) + 3, heightAboveOrigin + heightBelowOrigin, 2, heightAboveOrigin);
            shardCanvas.shard(directionX * rootDistance, directionY * rootDistance, tipX, tipY, halfWidth, bevel, makeInk4(highlightColor, ramp));
            SpriteCanvas glowCanvas = shardCanvas.take(makeIntPredicate4(highlightColor));
            WingCosmetics.Joint shardJoint = makeJoint(phaseIndex, angleDegrees);
            addMirroredPiece(model, shardCanvas, 0.0F, glowing ? CosmeticMesh.Layer.GLOW : CosmeticMesh.Layer.SOLID, shardJoint);
            addMirroredPiece(model, glowCanvas, 0.0F, CosmeticMesh.Layer.GLOW, shardJoint);
        }

        return model;
    }

    public static CosmeticModel blades() {
        return shards(
            new SpriteCanvas.Ramp(3089814, 4866256, 7303414, 10725631, 15659263),
            true,
            0.24F,
            new float[][]{{52.0F, 3.5F, 14.0F, 2.6F}, {20.0F, 4.0F, 18.0F, 2.8F}, {-12.0F, 4.0F, 16.0F, 2.6F}, {-44.0F, 3.5F, 11.0F, 2.3F}}
        );
    }

    public static CosmeticModel frost() {
        return shards(
            new SpriteCanvas.Ramp(1855386, 3835608, 7652088, 12117759, 16777215),
            false,
            0.42F,
            new float[][]{
                {66.0F, 3.0F, 9.0F, 2.8F}, {38.0F, 3.5F, 14.0F, 3.4F}, {10.0F, 3.5F, 17.0F, 3.6F}, {-18.0F, 3.5F, 14.0F, 3.4F}, {-46.0F, 3.0F, 9.0F, 2.8F}
            }
        );
    }

    private static void lmb_shards_3(float shardIndex, float angleDegrees, Matrix4f transform, float side, CosmeticPoseInputs inputs, float[] state) {
        float oscillation = PixelModelPrimitives.sin(state[0] - shardIndex * 0.6F);
        transform.translate(side * 1.5F, -3.0F + 0.6F * oscillation, -3.2F - shardIndex * 0.3F)
            .rotateY(
                PixelModelPrimitives.rad(
                    side
                        * (
                            PixelModelPrimitives.lerp(28.0F, 14.0F, inputs.airborneBlend)
                                + PixelModelPrimitives.lerp(2.0F, 12.0F, inputs.airborneBlend) * oscillation
                        )
                )
            )
            .rotateZ(
                PixelModelPrimitives.rad(
                    side * (angleDegrees * 0.3F * inputs.airborneBlend + PixelModelPrimitives.lerp(2.0F, 5.0F, inputs.airborneBlend) * oscillation)
                )
            );
    }

    private static boolean lmb_shards_2(int highlightColor, int color) {
        return color == highlightColor;
    }

    private static int lmb_shards_1(int highlightColor, SpriteCanvas.Ramp ramp, int pixelX, int pixelY, float lengthFraction, float widthFraction) {
        return Math.abs(widthFraction) < 0.2F && lengthFraction > 0.1F && lengthFraction < 0.78F
            ? highlightColor
            : ramp.flat(lengthFraction > 0.86F ? 0.75F : (widthFraction > 0.0F ? 0.6F : 0.25F));
    }

    private static void lmb_shards_0(CosmeticPoseInputs inputs, float[] state) {
        state[0] += inputs.deltaSeconds * PixelModelPrimitives.lerp(1.6F, 6.0F, inputs.airborneBlend);
    }

    private static int lmb_fairy_1(int pixelX, int pixelY, float lengthFraction, float widthFraction) {
        return -721921;
    }

    private static int lmb_fairy_0(SpriteCanvas.Ramp ramp, int pixelX, int pixelY, float lengthFraction, float widthFraction) {
        return ramp.at(lengthFraction * 0.9F + 0.1F * (widthFraction % 1.0F), pixelX, pixelY, 0.5F) & 16777215 | 2013265920;
    }

    private static void lmb_flutter_0(float verticalOffset, float phaseOffset, Matrix4f transform, float side, CosmeticPoseInputs inputs, float[] state) {
        transform.translate(side * 0.5F, -3.0F - verticalOffset, -2.6F)
            .rotateY(PixelModelPrimitives.rad(side * FLUTTER_FLIGHT.sweep(inputs, state, phaseOffset)));
    }

    private static int lmb_demon_0(SpriteCanvas.Ink baseInk, int pixelX, int pixelY, float lengthFraction, float widthFraction) {
        return lengthFraction > 0.55F && SpriteCanvas.noise((pixelX >> 1) + 3, (pixelY >> 1) + 40) > 1.32F - 0.62F * lengthFraction
            ? 0
            : baseInk.at(pixelX, pixelY, lengthFraction, widthFraction);
    }

    private static boolean lmb_ender_1(int brightColor, int dimColor, IntPredicate glows, int color) {
        return color == brightColor || color == dimColor || glows.test(color);
    }

    private static int lmb_ender_0(
        int brightColor, int dimColor, SpriteCanvas.Ink baseInk, int pixelX, int pixelY, float lengthFraction, float widthFraction
    ) {
        float noise = SpriteCanvas.noise(pixelX * 3 + 11, pixelY * 5 + 7);
        if (lengthFraction > 0.15F && lengthFraction < 0.85F && noise > 0.93F) {
            return noise > 0.965F ? brightColor : dimColor;
        } else {
            return baseInk.at(pixelX, pixelY, lengthFraction, widthFraction);
        }
    }

    private static boolean lmb_dragon_0(int color) {
        return false;
    }

    private static int lmb_boneArm_0(SpriteCanvas.Ramp ramp, int pixelX, int pixelY, float lengthFraction, float widthFraction) {
        return ramp.flat(widthFraction > 0.1F ? 1.0F : (widthFraction < -0.5F ? 0.25F : 0.6F));
    }

    private static int lmb_boneLine_0(SpriteCanvas.Ramp ramp, int pixelX, int pixelY, float lengthFraction, float widthFraction) {
        return ramp.flat(0.75F - 0.55F * lengthFraction);
    }

    private static int lmb_leather_0(SpriteCanvas.Ramp ramp, int pixelX, int pixelY, float lengthFraction, float widthFraction) {
        if (lengthFraction > 0.87F) {
            return ramp.flat(0.0F);
        }

        float edgeDistance = Math.min(widthFraction, 1.0F - widthFraction);
        return ramp.at(0.3F + 0.6F * lengthFraction - (edgeDistance < 0.1F ? 0.18F : 0.0F), pixelX, pixelY, 0.5F);
    }

    private static int lmb_phoenix_0(int color) {
        return SpriteCanvas.mix(color, 3803142, 0.6F);
    }

    private static int lmb_raven_0(int color) {
        return SpriteCanvas.mix(color, 0, 0.62F);
    }

    private static boolean lmb_angel_1(int color) {
        return false;
    }

    private static int lmb_angel_0(int color) {
        return -3944989;
    }

    private static boolean lmb_from_0(int startIndex, SpriteCanvas.Ramp ramp, int color) {
        for (int toneIndex = startIndex; toneIndex < ramp.tones().length; toneIndex++) {
            if ((0xFF000000 | ramp.tones()[toneIndex]) == color) {
                return true;
            }
        }

        return false;
    }

    private static void lmb_piece_0(WingCosmetics.Joint[] joints, float side, Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        for (WingCosmetics.Joint joint : joints) {
            joint.apply(transform, side, inputs, state);
        }
    }

    private static void lmb_wrist_0(
        float pivotX, float pivotY, WingCosmetics.Flight flight, Matrix4f transform, float side, CosmeticPoseInputs inputs, float[] state
    ) {
        transform.translate(side * pivotX, pivotY, 0.0F).rotateZ(PixelModelPrimitives.rad(side * flight.fold(inputs, state)));
    }

    private static void lmb_shoulder_0(WingCosmetics.Flight flight, Matrix4f transform, float side, CosmeticPoseInputs inputs, float[] state) {
        transform.translate(side * 1.5F, -3.0F, -2.6F)
            .rotateY(PixelModelPrimitives.rad(side * flight.sweep(inputs, state, 0.0F)))
            .rotateZ(PixelModelPrimitives.rad(side * flight.lift(inputs, state)));
    }

    public static WingCosmetics.Joint makeReturn558(WingCosmetics.Flight flight) {
        return (_p0, _p1, _p2, _p3) -> { WingCosmetics.writeValue913(flight, _p0, _p1, _p2, _p3); };
    }

    public static WingCosmetics.Joint makeReturn559(float f, float f2, WingCosmetics.Flight flight) {
        return (_p0, _p1, _p2, _p3) -> { WingCosmetics.writeValue914(f, f2, flight, _p0, _p1, _p2, _p3); };
    }

    public static CosmeticModel.Pose makePose21(WingCosmetics.Joint[] jointArr, float f) {
        return (_p0, _p1, _p2) -> { WingCosmetics.writeValue915(jointArr, f, _p0, _p1, _p2); };
    }

    public static IntPredicate makeReturn560(int i, SpriteCanvas.Ramp ramp) {
        return new WingCosmetics.IntPredicateHandler2(i, ramp);
    }

    public static SpriteCanvas.Ink makeReturn561(SpriteCanvas.Ramp ramp) {
        return (_p0, _p1, _p2, _p3) -> WingCosmetics.readValue1214(ramp, _p0, _p1, _p2, _p3);
    }

    public static SpriteCanvas.Ink makeReturn562(SpriteCanvas.Ramp ramp) {
        return (_p0, _p1, _p2, _p3) -> WingCosmetics.readValue1215(ramp, _p0, _p1, _p2, _p3);
    }

    public static SpriteCanvas.Ink makeReturn563(SpriteCanvas.Ramp ramp) {
        return (_p0, _p1, _p2, _p3) -> WingCosmetics.readValue1216(ramp, _p0, _p1, _p2, _p3);
    }

    public static SpriteCanvas.Ink makeInk(int i, int i2, SpriteCanvas.Ink ink) {
        return (_p0, _p1, _p2, _p3) -> WingCosmetics.readValue1218(i, i2, ink, _p0, _p1, _p2, _p3);
    }

    public static IntPredicate makeIntPredicate3(int i, int i2, IntPredicate intPredicate) {
        return new WingCosmetics.IntPredicateHandler3(i, i2, intPredicate);
    }

    public static SpriteCanvas.Ink makeInk2(SpriteCanvas.Ink ink) {
        return (_p0, _p1, _p2, _p3) -> WingCosmetics.readValue1220(ink, _p0, _p1, _p2, _p3);
    }

    public static WingCosmetics.Joint makeReturn564(float f, float f2) {
        return (_p0, _p1, _p2, _p3) -> { WingCosmetics.writeValue2(f, f2, _p0, _p1, _p2, _p3); };
    }

    public static SpriteCanvas.Ink makeInk3(SpriteCanvas.Ramp ramp) {
        return (_p0, _p1, _p2, _p3) -> WingCosmetics.readValue4(ramp, _p0, _p1, _p2, _p3);
    }

    public static SpriteCanvas.Ink makeInk4(int i, SpriteCanvas.Ramp ramp) {
        return (_p0, _p1, _p2, _p3) -> WingCosmetics.readValue6(i, ramp, _p0, _p1, _p2, _p3);
    }

    public static IntPredicate makeIntPredicate4(int i) {
        return new WingCosmetics.IntPredicateHandler4(i);
    }

    public static WingCosmetics.Joint makeJoint(float f, float f2) {
        return (_p0, _p1, _p2, _p3) -> { WingCosmetics.writeValue4(f, f2, _p0, _p1, _p2, _p3); };
    }

    public static void writeValue913(WingCosmetics.Flight flight, Matrix4f matrix, float f, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_shoulder_0(flight, matrix, f, cosmeticPoseInputs, floats);
    }

    public static void writeValue914(float f, float f2, WingCosmetics.Flight flight, Matrix4f matrix, float f3, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_wrist_0(f, f2, flight, matrix, f3, cosmeticPoseInputs, floats);
    }

    public static void writeValue915(WingCosmetics.Joint[] jointArr, float f, Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_piece_0(jointArr, f, matrix, cosmeticPoseInputs, floats);
    }

    public static boolean readValue1208(int i, SpriteCanvas.Ramp ramp, int i2) {
        return lmb_from_0(i, ramp, i2);
    }

    public static int readValue1209(int i) {
        return lmb_angel_0(i);
    }

    public static boolean readValue1211(int i) {
        return lmb_angel_1(i);
    }

    public static int readValue1212(int i) {
        return lmb_raven_0(i);
    }

    public static int readValue1213(int i) {
        return lmb_phoenix_0(i);
    }

    public static int readValue1214(SpriteCanvas.Ramp ramp, int i, int i2, float f, float f2) {
        return lmb_leather_0(ramp, i, i2, f, f2);
    }

    public static int readValue1215(SpriteCanvas.Ramp ramp, int i, int i2, float f, float f2) {
        return lmb_boneLine_0(ramp, i, i2, f, f2);
    }

    public static int readValue1216(SpriteCanvas.Ramp ramp, int i, int i2, float f, float f2) {
        return lmb_boneArm_0(ramp, i, i2, f, f2);
    }

    public static boolean readValue1217(int i) {
        return lmb_dragon_0(i);
    }

    public static int readValue1218(int i, int i2, SpriteCanvas.Ink ink, int i3, int i4, float f, float f2) {
        return lmb_ender_0(i, i2, ink, i3, i4, f, f2);
    }

    public static boolean readValue1219(int i, int i2, IntPredicate intPredicate, int i3) {
        return lmb_ender_1(i, i2, intPredicate, i3);
    }

    public static int readValue1220(SpriteCanvas.Ink ink, int i, int i2, float f, float f2) {
        return lmb_demon_0(ink, i, i2, f, f2);
    }

    public static void writeValue2(float f, float f2, Matrix4f matrix, float f3, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_flutter_0(f, f2, matrix, f3, cosmeticPoseInputs, floats);
    }

    public static int readValue4(SpriteCanvas.Ramp ramp, int i, int i2, float f, float f2) {
        return lmb_fairy_0(ramp, i, i2, f, f2);
    }

    public static int readValue5(int i, int i2, float f, float f2) {
        return lmb_fairy_1(i, i2, f, f2);
    }

    public static void writeValue3(CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_shards_0(cosmeticPoseInputs, floats);
    }

    public static int readValue6(int i, SpriteCanvas.Ramp ramp, int i2, int i3, float f, float f2) {
        return lmb_shards_1(i, ramp, i2, i3, f, f2);
    }

    public static boolean readValue7(int i, int i2) {
        return lmb_shards_2(i, i2);
    }

    public static void writeValue4(float f, float f2, Matrix4f matrix, float f3, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_shards_3(f, f2, matrix, f3, cosmeticPoseInputs, floats);
    }

    static {
        CosmeticModel.Anchor body = CosmeticModel.Anchor.BODY;
        BODY = body;
        float[] floats = new float[]{30.0F, 3.0F, 14.0F, 15.0F};
        float[] floats2 = new float[]{0.0F, 2.5F, 4.0F, 24.0F};
        float[] floats3 = new float[]{0.0F, 2.0F, 4.0F, 9.0F};
        WingCosmetics.Flight flight = new WingCosmetics.Flight(1.4F, 9.0F, floats, floats2, floats3);
        FEATHER_FLIGHT = flight;
        float[] floats4 = new float[]{28.0F, 3.0F, 12.0F, 14.0F};
        float[] floats5 = new float[]{0.0F, 2.5F, 6.0F, 22.0F};
        float[] floats6 = new float[]{0.0F, 2.5F, 6.0F, 9.0F};
        WingCosmetics.Flight flight2 = new WingCosmetics.Flight(1.2F, 7.0F, floats4, floats5, floats6);
        MEMBRANE_FLIGHT = flight2;
        float[] floats7 = new float[]{44.0F, 16.0F, 38.0F, 36.0F};
        float[] floats8 = new float[]{0.0F, 0.0F, 0.0F, 0.0F};
        float[] floats9 = new float[]{0.0F, 0.0F, 0.0F, 0.0F};
        WingCosmetics.Flight flight3 = new WingCosmetics.Flight(2.2F, 15.0F, floats7, floats8, floats9);
        FLUTTER_FLIGHT = flight3;
    }

    public record Flight(float restRate, float airRate, float[] sweep, float[] lift, float[] fold) {
        public CosmeticModel.Tick tick() {
            return makeReturn341(this);
        }

        public float sweep(CosmeticPoseInputs inputs, float[] state, float phaseOffset) {
            return turn(this.sweep, inputs, state, phaseOffset) + 6.0F * Math.min(1.0F, inputs.walkAnimationSpeed);
        }

        public float lift(CosmeticPoseInputs inputs, float[] state) {
            return turn(this.lift, inputs, state, 0.3F);
        }

        public float fold(CosmeticPoseInputs inputs, float[] state) {
            return turn(this.fold, inputs, state, 1.0F);
        }

        private static float turn(float[] coefficients, CosmeticPoseInputs inputs, float[] state, float phaseOffset) {
            float oscillation = PixelModelPrimitives.sin(state[0] - phaseOffset);
            return PixelModelPrimitives.lerp(
                coefficients[0] + coefficients[1] * oscillation, coefficients[2] + coefficients[3] * oscillation, inputs.airborneBlend
            );
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(
                this, WingCosmetics.Flight.class, "restRate;airRate;sweep;lift;fold", "1:restRate\n1:airRate\n1:sweep\n1:lift\n1:fold"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this, WingCosmetics.Flight.class, "restRate;airRate;sweep;lift;fold", "1:restRate\n1:airRate\n1:sweep\n1:lift\n1:fold"
            );
        }

        @Override
        public final boolean equals(Object other) {
            return RecordSupport.equals(
                this, other, WingCosmetics.Flight.class, "restRate;airRate;sweep;lift;fold", "1:restRate\n1:airRate\n1:sweep\n1:lift\n1:fold"
            );
        }

        private void lmb_tick_0(CosmeticPoseInputs inputs, float[] state) {
            state[0] += inputs.deltaSeconds * PixelModelPrimitives.lerp(this.restRate, this.airRate, inputs.airborneBlend);
        }

        public static CosmeticModel.Tick makeReturn341(WingCosmetics.Flight flight) {
            return new WingCosmetics.Flight.TickHandler(flight);
        }

        public static void writeValue459(WingCosmetics.Flight flight, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
            flight.lmb_tick_0(cosmeticPoseInputs, floats);
        }

        public static final class TickHandler implements CosmeticModel.Tick {
            private final WingCosmetics.Flight capture0;

            public TickHandler(WingCosmetics.Flight flight) {
                this.capture0 = flight;
            }

            @Override
            public void run(CosmeticPoseInputs inputs, float[] state) {
                WingCosmetics.Flight.writeValue459(this.capture0, inputs, state);
            }
        }
    }

    public record Hide(SpriteCanvas.Ink skin, SpriteCanvas.Ink finger, SpriteCanvas.Ink arm, IntPredicate glows, SpriteCanvas.Ramp ember) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, WingCosmetics.Hide.class, "skin;finger;arm;glows;ember", "1:skin\n1:finger\n1:arm\n1:glows\n1:ember");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, WingCosmetics.Hide.class, "skin;finger;arm;glows;ember", "1:skin\n1:finger\n1:arm\n1:glows\n1:ember");
        }

        @Override
        public final boolean equals(Object other) {
            return RecordSupport.equals(this, other, WingCosmetics.Hide.class, "skin;finger;arm;glows;ember", "1:skin\n1:finger\n1:arm\n1:glows\n1:ember");
        }

        public static SpriteCanvas.Ink readSkin(WingCosmetics.Hide hide) {
            return hide.skin;
        }

        public static SpriteCanvas.Ink readArm(WingCosmetics.Hide hide) {
            return hide.arm;
        }

        public static SpriteCanvas.Ink readFinger(WingCosmetics.Hide hide) {
            return hide.finger;
        }

        public static SpriteCanvas.Ramp readEmber(WingCosmetics.Hide hide) {
            return hide.ember;
        }

        public static IntPredicate readGlows2(WingCosmetics.Hide hide) {
            return hide.glows;
        }
    }

    public interface Joint {
        public void apply(Matrix4f matrix4f, float f, CosmeticPoseInputs cosmeticPoseInputs, float[] floats);
    }

    public record Plumage(
        SpriteCanvas.Ramp vane,
        SpriteCanvas.Ramp tip,
        float tipFrom,
        SpriteCanvas.Ramp covert,
        SpriteCanvas.Ramp down,
        IntUnaryOperator outline,
        IntPredicate glows
    ) {
        public SpriteCanvas.Ink flight() {
            return makeReturn298(this);
        }

        public SpriteCanvas.Ink cover() {
            return makeReturn299(this);
        }

        public SpriteCanvas.Ink fluff() {
            return makeReturn300(this);
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                WingCosmetics.Plumage.class,
                "vane;tip;tipFrom;covert;down;outline;glows",
                "1:vane\n1:tip\n1:tipFrom\n1:covert\n1:down\n1:outline\n1:glows"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                WingCosmetics.Plumage.class,
                "vane;tip;tipFrom;covert;down;outline;glows",
                "1:vane\n1:tip\n1:tipFrom\n1:covert\n1:down\n1:outline\n1:glows"
            );
        }

        @Override
        public final boolean equals(Object other) {
            return RecordSupport.equals(
                this,
                other,
                WingCosmetics.Plumage.class,
                "vane;tip;tipFrom;covert;down;outline;glows",
                "1:vane\n1:tip\n1:tipFrom\n1:covert\n1:down\n1:outline\n1:glows"
            );
        }

        private int lmb_fluff_0(int pixelX, int pixelY, float lengthFraction, float widthFraction) {
            return this.down.at(0.1F + 0.9F * lengthFraction, pixelX, pixelY, 0.25F);
        }

        private int lmb_cover_0(int pixelX, int pixelY, float lengthFraction, float widthFraction) {
            return this.covert.at(0.1F + 0.9F * lengthFraction, pixelX, pixelY, 0.25F);
        }

        private int lmb_flight_0(int pixelX, int pixelY, float lengthFraction, float widthFraction) {
            return lengthFraction >= this.tipFrom
                ? this.tip.at((lengthFraction - this.tipFrom) / (1.0F - this.tipFrom), pixelX, pixelY, 0.25F)
                : this.vane.at(0.15F + 0.85F * lengthFraction / this.tipFrom, pixelX, pixelY, 0.25F);
        }

        public static SpriteCanvas.Ink makeReturn298(WingCosmetics.Plumage plumage) {
            return new WingCosmetics.Plumage.InkHandler2(plumage);
        }

        public static SpriteCanvas.Ink makeReturn299(WingCosmetics.Plumage plumage) {
            return new WingCosmetics.Plumage.InkHandler3(plumage);
        }

        public static SpriteCanvas.Ink makeReturn300(WingCosmetics.Plumage plumage) {
            return new WingCosmetics.Plumage.InkHandler4(plumage);
        }

        public static IntUnaryOperator readOutline(WingCosmetics.Plumage plumage) {
            return plumage.outline;
        }

        public static IntPredicate readGlows(WingCosmetics.Plumage plumage) {
            return plumage.glows;
        }

        public static int readValue561(WingCosmetics.Plumage plumage, int i, int i2, float f, float f2) {
            return plumage.lmb_flight_0(i, i2, f, f2);
        }

        public static int readValue562(WingCosmetics.Plumage plumage, int i, int i2, float f, float f2) {
            return plumage.lmb_cover_0(i, i2, f, f2);
        }

        public static int readValue563(WingCosmetics.Plumage plumage, int i, int i2, float f, float f2) {
            return plumage.lmb_fluff_0(i, i2, f, f2);
        }

        public static final class InkHandler2 implements SpriteCanvas.Ink {
            private final WingCosmetics.Plumage capture0;

            public InkHandler2(WingCosmetics.Plumage plumage) {
                this.capture0 = plumage;
            }

            @Override
            public int at(int pixelX, int pixelY, float lengthFraction, float widthFraction) {
                return WingCosmetics.Plumage.readValue561(this.capture0, pixelX, pixelY, lengthFraction, widthFraction);
            }
        }

        public static final class InkHandler3 implements SpriteCanvas.Ink {
            private final WingCosmetics.Plumage capture0;

            public InkHandler3(WingCosmetics.Plumage plumage) {
                this.capture0 = plumage;
            }

            @Override
            public int at(int pixelX, int pixelY, float lengthFraction, float widthFraction) {
                return WingCosmetics.Plumage.readValue562(this.capture0, pixelX, pixelY, lengthFraction, widthFraction);
            }
        }

        public static final class InkHandler4 implements SpriteCanvas.Ink {
            private final WingCosmetics.Plumage capture0;

            public InkHandler4(WingCosmetics.Plumage plumage) {
                this.capture0 = plumage;
            }

            @Override
            public int at(int pixelX, int pixelY, float lengthFraction, float widthFraction) {
                return WingCosmetics.Plumage.readValue563(this.capture0, pixelX, pixelY, lengthFraction, widthFraction);
            }
        }
    }

    public static final class IntPredicateHandler2 implements IntPredicate {
        private final int capture0;
        private final SpriteCanvas.Ramp capture1;

        public IntPredicateHandler2(int i, SpriteCanvas.Ramp ramp) {
            this.capture0 = i;
            this.capture1 = ramp;
        }

        @Override
        public boolean test(int i) {
            return WingCosmetics.readValue1208(this.capture0, this.capture1, i);
        }
    }

    public static final class IntPredicateHandler3 implements IntPredicate {
        private final int capture0;
        private final int capture1;
        private final IntPredicate capture2;

        public IntPredicateHandler3(int i, int i2, IntPredicate intPredicate) {
            this.capture0 = i;
            this.capture1 = i2;
            this.capture2 = intPredicate;
        }

        @Override
        public boolean test(int i) {
            return WingCosmetics.readValue1219(this.capture0, this.capture1, this.capture2, i);
        }
    }

    public static final class IntPredicateHandler4 implements IntPredicate {
        private final int capture0;

        public IntPredicateHandler4(int i) {
            this.capture0 = i;
        }

        @Override
        public boolean test(int i) {
            return WingCosmetics.readValue7(this.capture0, i);
        }
    }

    public record Scales(SpriteCanvas.Ramp colour, int border, int vein, int spots) {
        public SpriteCanvas.Ink wing(float[] anglesDegrees, float[] lengths) {
            return makeReturn109(this, lengths, anglesDegrees);
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, WingCosmetics.Scales.class, "colour;border;vein;spots", "1:colour\n1:border\n1:vein\n1:spots");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, WingCosmetics.Scales.class, "colour;border;vein;spots", "1:colour\n1:border\n1:vein\n1:spots");
        }

        @Override
        public final boolean equals(Object other) {
            return RecordSupport.equals(this, other, WingCosmetics.Scales.class, "colour;border;vein;spots", "1:colour\n1:border\n1:vein\n1:spots");
        }

        private int lmb_wing_0(float[] lengths, float[] anglesDegrees, int pixelX, int pixelY, float lengthFraction, float segmentPosition) {
            int segmentIndex = Math.min(lengths.length - 2, (int)segmentPosition);
            float segmentFraction = segmentPosition - segmentIndex;
            float radius = PixelModelPrimitives.lerp(lengths[segmentIndex], lengths[segmentIndex + 1], segmentFraction);
            float arcWidth = (float)Math.toRadians(anglesDegrees[segmentIndex + 1] - anglesDegrees[segmentIndex]) * lengthFraction * radius;
            float edgeDistance = (1.0F - lengthFraction) * radius;
            if (!(edgeDistance < 2.4F)) {
                return Math.min(segmentFraction, 1.0F - segmentFraction) * arcWidth < 0.55F && lengthFraction > 0.25F
                    ? 0xFF000000 | this.vein
                    : this.colour.at(0.15F + 0.8F * lengthFraction, pixelX, pixelY, 0.5F);
            } else {
                return edgeDistance > 0.9F && edgeDistance < 2.0F && Math.abs(segmentFraction * 3.0F % 1.0F - 0.5F) < 0.2F
                    ? 0xFF000000 | this.spots
                    : 0xFF000000 | this.border;
            }
        }

        public static SpriteCanvas.Ink makeReturn109(WingCosmetics.Scales scales, float[] floats, float[] floats2) {
            return new WingCosmetics.Scales.InkHandler(scales, floats, floats2);
        }

        public static int readValue352(WingCosmetics.Scales scales, float[] floats, float[] floats2, int i, int i2, float f, float f2) {
            return scales.lmb_wing_0(floats, floats2, i, i2, f, f2);
        }

        public static final class InkHandler implements SpriteCanvas.Ink {
            private final WingCosmetics.Scales capture0;
            private final float[] capture1;
            private final float[] capture2;

            public InkHandler(WingCosmetics.Scales scales, float[] floats, float[] floats2) {
                this.capture0 = scales;
                this.capture1 = floats;
                this.capture2 = floats2;
            }

            @Override
            public int at(int pixelX, int pixelY, float lengthFraction, float widthFraction) {
                return WingCosmetics.Scales.readValue352(this.capture0, this.capture1, this.capture2, pixelX, pixelY, lengthFraction, widthFraction);
            }
        }
    }
}
