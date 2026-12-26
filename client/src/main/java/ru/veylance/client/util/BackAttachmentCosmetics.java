package ru.veylance.client.util;
import ru.veylance.client.cosmetic.CosmeticMesh;
import ru.veylance.client.cosmetic.CosmeticModel;
import ru.veylance.client.cosmetic.CosmeticPoseInputs;

import org.joml.Matrix4f;

public final class BackAttachmentCosmetics {
    private static final CosmeticModel.Anchor BODY;

    private BackAttachmentCosmetics() {
    }

    public static CosmeticModel panda() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.Skin whiteFurSkin = PixelModelPrimitives.tones(13948120, 15921908, 16777215);
        PixelModelPrimitives.Skin blackFurSkin = PixelModelPrimitives.tones(1052692, 1842210, 3026488);
        PixelModelPrimitives.box(
            cosmeticMesh,
            -3.0F,
            -10.0F,
            -5.4F,
            6,
            7,
            3,
            PixelModelPrimitives.on(
                whiteFurSkin,
                1,
                PixelModelPrimitives.parseArt("k=1c1c22 K=2e2e38 g=dcdce0", "K....K", "k....k", "k.gg.k", "..gg..", "......", "k....k", "kK..Kk")
            )
        );
        PixelModelPrimitives.box(
            cosmeticMesh,
            -3.0F,
            -4.0F,
            -6.4F,
            6,
            5,
            4,
            PixelModelPrimitives.on(
                whiteFurSkin, 1, PixelModelPrimitives.parseArt("k=1c1c22 K=2e2e38 w=ffffff p=3a3a44", "......", "kK..Kk", "kw..wk", "..pp..", "......")
            )
        );

        for (int sideSign = 1; sideSign >= -1; sideSign -= 2) {
            cosmeticMesh.push().scale(sideSign, 1.0F, 1.0F);
            PixelModelPrimitives.box(cosmeticMesh, 1.6F, 0.4F, -5.9F, 2, 2, 2, blackFurSkin);
            PixelModelPrimitives.box(cosmeticMesh, 2.4F, -2.2F, -3.4F, 2, 2, 6, blackFurSkin);
            PixelModelPrimitives.box(cosmeticMesh, 1.6F, -11.0F, -6.2F, 2, 2, 3, blackFurSkin);
            cosmeticMesh.pop();
        }

        return new CosmeticModel().hides(2).addPart(BODY, cosmeticMesh);
    }

    public static CosmeticModel shulker() {
        CosmeticModel model = new CosmeticModel().hides(2);
        PixelModelPrimitives.Skin shellSkin = PixelModelPrimitives.tones(6964336, 9396632, 11565752);
        PixelModelPrimitives.Skin edgeSkin = PixelModelPrimitives.tones(4861520, 6964336, 9396632);
        CosmeticMesh lowerShellMesh = new CosmeticMesh();
        PixelModelPrimitives.box(lowerShellMesh, -4.0F, -10.0F, -6.4F, 8, 4, 4, makeSkin18(edgeSkin, shellSkin));
        PixelModelPrimitives.box(
            lowerShellMesh,
            -2.0F,
            -7.0F,
            -5.4F,
            4,
            3,
            2,
            PixelModelPrimitives.on(
                PixelModelPrimitives.tones(12099696, 14469264, 15786676), 1, PixelModelPrimitives.parseArt("k=2a2018", "....", "k..k", "....")
            )
        );
        BodyAccessoryCosmetics.straps(lowerShellMesh, PixelModelPrimitives.tones(3810368, 4861520, 6964336), 7);
        model.addPart(BODY, lowerShellMesh);
        CosmeticMesh lidMesh = new CosmeticMesh();
        PixelModelPrimitives.box(
            lidMesh,
            -4.0F,
            0.0F,
            -4.0F,
            8,
            4,
            4,
            PixelModelPrimitives.on(
                makeSkin19(edgeSkin, shellSkin),
                4,
                PixelModelPrimitives.parseArt("d=6a4470 l=c090c8", "dddddddd", "d.llll.d", "d.llll.d", "dddddddd")
            )
        );
        model.addPosedPart(BODY, lidMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { BackAttachmentCosmetics.writeValue448(_p0, _p1, _p2); })));
        return model;
    }

    public static CosmeticModel tactical() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.Skin bodySkin = PixelModelPrimitives.tones(1447965, 2303533, 3422274);
        PixelModelPrimitives.Skin trimSkin = PixelModelPrimitives.tones(789776, 1382171, 2040360);
        PixelModelPrimitives.Skin pocketSkin = PixelModelPrimitives.tones(3818536, 5398072, 7109196);
        PixelModelPrimitives.box(
            cosmeticMesh,
            -3.0F,
            -10.0F,
            -5.4F,
            6,
            9,
            3,
            PixelModelPrimitives.on(
                bodySkin,
                1,
                PixelModelPrimitives.parseArt("w=15171b W=2c2f38", "......", "wWwWwW", "......", "wWwWwW", "......", "......", "......", "......", "......")
            )
        );
        PixelModelPrimitives.box(
            cosmeticMesh,
            -2.5F,
            -10.0F,
            -6.4F,
            5,
            4,
            1,
            PixelModelPrimitives.on(bodySkin, 1, PixelModelPrimitives.parseArt("z=0c0d10 Z=4a4e5c", "zzZzz", ".....", ".....", "....."))
        );
        PixelModelPrimitives.box(cosmeticMesh, -3.0F, -1.2F, -5.2F, 6, 2, 2, makeSkin20(trimSkin, pocketSkin));

        for (int sideSign = 1; sideSign >= -1; sideSign -= 2) {
            cosmeticMesh.push().scale(sideSign, 1.0F, 1.0F);
            PixelModelPrimitives.box(cosmeticMesh, 3.0F, -10.0F, -5.0F, 1, 4, 2, bodySkin);
            cosmeticMesh.pop();
        }

        PixelModelPrimitives.box(cosmeticMesh, 3.0F, -6.0F, -4.6F, 1, 3, 1, PixelModelPrimitives.tones(2779786, 3837620, 6468824));
        PixelModelPrimitives.box(cosmeticMesh, 3.0F, -3.0F, -4.6F, 1, 1, 1, trimSkin);
        BodyAccessoryCosmetics.straps(cosmeticMesh, trimSkin, 8);
        cosmeticMesh.glow().push().translate(0.0F, 0.0F, -5.45F).scale(1.0F, 1.0F, 0.05F);
        PixelModelPrimitives.box(cosmeticMesh, -2.0F, -5.0F, 0.0F, 4, 1, 1, ((PixelModelPrimitives.Skin)((_p0, _p1, _p2, _p3, _p4) -> BackAttachmentCosmetics.readValue629(_p0, _p1, _p2, _p3, _p4))));
        cosmeticMesh.pop().solid();
        return new CosmeticModel().hides(2).addPart(BODY, cosmeticMesh);
    }

    public static CosmeticModel quiver() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.Skin leatherSkin = PixelModelPrimitives.tones(5913122, 8081968, 10119999);
        PixelModelPrimitives.Skin strapSkin = PixelModelPrimitives.tones(2890511, 4007702, 5321760);
        cosmeticMesh.push().translate(0.5F, -5.5F, 0.0F).rotateZDegrees(24.0F);
        PixelModelPrimitives.box(cosmeticMesh, -1.5F, -5.0F, -5.0F, 3, 9, 2, makeSkin21(strapSkin, leatherSkin));
        PixelModelPrimitives.Art arrowArt = PixelModelPrimitives.parseArt("f=f2f2f2 F=c8ccd8 r=d62a2a s=8a6a3a", "f.f", "fsf", "rsr", ".s.", ".s.");

        for (int arrowIndex = 0; arrowIndex < 3; arrowIndex++) {
            cosmeticMesh.push()
                .translate(-1 + arrowIndex, 4 + (arrowIndex == 1 ? 3 : (arrowIndex == 0 ? 2 : 1)), -4.0F + (arrowIndex - 1) * 0.3F)
                .rotateYDegrees(arrowIndex * 40 - 30);
            PixelModelPrimitives.sprite(cosmeticMesh, arrowArt, -1.5F, 5.0F, 0.5F, 1.0F);
            cosmeticMesh.pop();
        }

        cosmeticMesh.pop();
        cosmeticMesh.push().translate(0.0F, -6.0F, 2.3F).rotateZDegrees(-52.0F).scale(1.0F, 1.0F, 0.3F);
        PixelModelPrimitives.box(cosmeticMesh, -6.0F, -0.5F, 0.0F, 12, 1, 1, strapSkin);
        cosmeticMesh.pop();
        return new CosmeticModel().hides(2).addPart(BODY, cosmeticMesh);
    }

    public static CosmeticModel guitar() {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        PixelModelPrimitives.sprite(
            cosmeticMesh,
            PixelModelPrimitives.parseArt(
                "h=2a1a10 g=d4d4de n=4a2e18 N=6a4426 b=c8782a B=e8a04a d=8a4a18 k=1a1210 s=f2f2f2 r=3a2414",
                "..ghhg..",
                "..ghhg..",
                "...hh...",
                "...nN...",
                "...nN...",
                "...nN...",
                "...nN...",
                "...nN...",
                "...nN...",
                "..dnNd..",
                ".dBnNbd.",
                ".dBnNbd.",
                "..dnNd..",
                ".dBkkbd.",
                "dBBkkbbd",
                "dBbbbbbd",
                "dBbrrbbd",
                "dbbbbbbd",
                ".dbbbbd.",
                "..dddd.."
            ),
            -4.0F,
            10.0F,
            1.0F,
            2.0F
        );
        return new CosmeticModel().hides(2).addPosedPart(BODY, cosmeticMesh, ((CosmeticModel.Pose)((_p0, _p1, _p2) -> { BackAttachmentCosmetics.writeValue449(_p0, _p1, _p2); })));
    }

    private static void lmb_guitar_0(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        transform.translate(-0.5F, -5.0F, -3.7F).rotateZ(PixelModelPrimitives.rad(-30.0F));
    }

    private static int lmb_quiver_0(PixelModelPrimitives.Skin edgeSkin, PixelModelPrimitives.Skin bodySkin, int face, int x, int y, int width, int height) {
        return face == 4
            ? PixelModelPrimitives.rgb(1708042)
            : (
                y != 0 && y != height - 1
                    ? (y == 4 ? PixelModelPrimitives.rgb(16041282) : bodySkin.at(face, x, y, width, height))
                    : edgeSkin.at(face, x, y, width, height)
            );
    }

    private static int lmb_tactical_1(int face, int x, int y, int width, int height) {
        return face == 1 ? PixelModelPrimitives.rgb(x == 0 ? 12830719 : 8686591) : 0;
    }

    private static int lmb_tactical_0(
        PixelModelPrimitives.Skin stripeSkin, PixelModelPrimitives.Skin baseSkin, int face, int x, int y, int width, int height
    ) {
        return x != 1 && x != 4 ? baseSkin.at(face, x, y, width, height) : stripeSkin.at(face, x, y, width, height);
    }

    private static void lmb_shulker_2(Matrix4f transform, CosmeticPoseInputs inputs, float[] state) {
        float openingCycle = inputs.timeSeconds * 0.14F % 1.0F;
        float openingPulse = openingCycle < 0.22F ? PixelModelPrimitives.sin(openingCycle / 0.22F * 3.1416F) : 0.0F;
        float lidOpeningBlend = Math.max(openingPulse, inputs.airborneBlend);
        transform.translate(0.0F, -6.0F + 1.6F * lidOpeningBlend, -2.4F).rotateX(PixelModelPrimitives.rad(14.0F * lidOpeningBlend));
    }

    private static int lmb_shulker_1(PixelModelPrimitives.Skin edgeSkin, PixelModelPrimitives.Skin shellSkin, int face, int x, int y, int width, int height) {
        return face == 5
            ? 0
            : (face != 4 && (y == height - 1 || x == 0 || x == width - 1) ? edgeSkin.at(face, x, y, width, height) : shellSkin.at(face, x, y, width, height));
    }

    private static int lmb_shulker_0(PixelModelPrimitives.Skin edgeSkin, PixelModelPrimitives.Skin shellSkin, int face, int x, int y, int width, int height) {
        return face != 4 && face != 5 && (y == 0 || x == 0 || x == width - 1)
            ? edgeSkin.at(face, x, y, width, height)
            : shellSkin.at(face, x, y, width, height);
    }

    public static PixelModelPrimitives.Skin makeSkin18(PixelModelPrimitives.Skin skin, PixelModelPrimitives.Skin skin2) {
        return (_p0, _p1, _p2, _p3, _p4) -> BackAttachmentCosmetics.readValue625(skin, skin2, _p0, _p1, _p2, _p3, _p4);
    }

    public static PixelModelPrimitives.Skin makeSkin19(PixelModelPrimitives.Skin skin, PixelModelPrimitives.Skin skin2) {
        return (_p0, _p1, _p2, _p3, _p4) -> BackAttachmentCosmetics.readValue626(skin, skin2, _p0, _p1, _p2, _p3, _p4);
    }

    public static PixelModelPrimitives.Skin makeSkin20(PixelModelPrimitives.Skin skin, PixelModelPrimitives.Skin skin2) {
        return (_p0, _p1, _p2, _p3, _p4) -> BackAttachmentCosmetics.readValue628(skin, skin2, _p0, _p1, _p2, _p3, _p4);
    }

    public static PixelModelPrimitives.Skin makeSkin21(PixelModelPrimitives.Skin skin, PixelModelPrimitives.Skin skin2) {
        return (_p0, _p1, _p2, _p3, _p4) -> BackAttachmentCosmetics.readValue630(skin, skin2, _p0, _p1, _p2, _p3, _p4);
    }

    public static int readValue625(PixelModelPrimitives.Skin skin, PixelModelPrimitives.Skin skin2, int i, int i2, int i3, int i4, int i5) {
        return lmb_shulker_0(skin, skin2, i, i2, i3, i4, i5);
    }

    public static int readValue626(PixelModelPrimitives.Skin skin, PixelModelPrimitives.Skin skin2, int i, int i2, int i3, int i4, int i5) {
        return lmb_shulker_1(skin, skin2, i, i2, i3, i4, i5);
    }

    public static void writeValue448(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_shulker_2(matrix, cosmeticPoseInputs, floats);
    }

    public static int readValue628(PixelModelPrimitives.Skin skin, PixelModelPrimitives.Skin skin2, int i, int i2, int i3, int i4, int i5) {
        return lmb_tactical_0(skin, skin2, i, i2, i3, i4, i5);
    }

    public static int readValue629(int i, int i2, int i3, int i4, int i5) {
        return lmb_tactical_1(i, i2, i3, i4, i5);
    }

    public static int readValue630(PixelModelPrimitives.Skin skin, PixelModelPrimitives.Skin skin2, int i, int i2, int i3, int i4, int i5) {
        return lmb_quiver_0(skin, skin2, i, i2, i3, i4, i5);
    }

    public static void writeValue449(Matrix4f matrix, CosmeticPoseInputs cosmeticPoseInputs, float[] floats) {
        lmb_guitar_0(matrix, cosmeticPoseInputs, floats);
    }

    static {
        CosmeticModel.Anchor body = CosmeticModel.Anchor.BODY;
        BODY = body;
    }

}
