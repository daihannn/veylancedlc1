package ru.veylance.client.cosmetic;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.joml.Vector3f;
import ru.veylance.client.util.RecordSupport;

public final class ProceduralKnifeModels {
    public static final int count323 = 32;
    public static final int count324 = 16;
    public static final int count325 = 0;
    public static final int count326 = 1;
    public static final int count327 = 2;
    public static final List KNIVES;
    public static final List SKINS;
    private static final Map texturesBySkinId;
    public static final float ratio750 = 0.04375F;
    private static final Map meshesByKey;

    private ProceduralKnifeModels() {
    }

    public static ProceduralKnifeModels.Knife findKnife(String id) {
        for (ProceduralKnifeModels.Knife knife : (Iterable<ProceduralKnifeModels.Knife>)(Object)(KNIVES)) {
            if (knife.id().equals(id)) {
                return knife;
            }
        }

        return null;
    }

    public static ProceduralKnifeModels.Skin findSkinOrDefault(String id) {
        for (ProceduralKnifeModels.Skin skin : (Iterable<ProceduralKnifeModels.Skin>)(Object)(SKINS)) {
            if (skin.id().equals(id)) {
                return skin;
            }
        }

        return (ProceduralKnifeModels.Skin)SKINS.getFirst();
    }

    private static ProceduralKnifeModels.Blade straightBlade(
        float startX, float spineY, float edgeY, float tipX, float tipY, float spineTaperX, float edgeTaperX
    ) {
        return makeReturn29(startX, tipX, spineTaperX, edgeTaperX, spineY, tipY, edgeY);
    }

    private static ProceduralKnifeModels.Blade clawBlade(float startX, float startY, float endX, float curveY, float halfWidth) {
        return makeReturn30(startX, endX, startY, curveY, halfWidth);
    }

    private static float clamp01(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }

    private static void blade(CosmeticMesh mesh, ProceduralKnifeModels.Blade profile, float thickness, float bevelStart, CosmeticMesh.Paint paint) {
        float[] obj = new float[2];
        float[] floats = new float[2];

        for (int i = -1; i <= 1; i += 2) {
            float obj2 = i;
            mesh.orientedSurface(40, 12, makeSurface(profile, obj, floats, thickness, bevelStart, obj2), paint, 0.0F, 0.0F, obj2);
        }

        profile.at(0.5F, obj, floats);
        float f = obj[0] - floats[0];
        float f2 = obj[1] - floats[1];
        mesh.orientedSurface(40, 3, makeSurface2(profile, obj, floats, thickness), paint, f, f2, 0.0F);
        mesh.orientedSurface(40, 2, makeSurface3(profile, obj, floats, thickness), paint, -f, -f2, 0.0F);
        profile.at(0.0F, obj, floats);
        float[] floats2 = (float[])obj.clone();
        float[] floats3 = (float[])floats.clone();
        mesh.orientedSurface(2, 6, makeSurface4(thickness, bevelStart, floats2, floats3), paint, -1.0F, 0.0F, 0.0F);
    }

    private static void handle(
        CosmeticMesh mesh, float[] pathXY, float normalRadiusScale, float radiusScale, CosmeticMesh.Radius radius, CosmeticMesh.Paint paint
    ) {
        int obj = pathXY.length / 2;
        float[] floats = new float[obj * 3];

        for (int i = 0; i < obj; i++) {
            floats[i * 3] = pathXY[i * 2];
            floats[i * 3 + 1] = pathXY[i * 2 + 1];
            floats[i * 3 + 2] = 0.0F;
        }

        mesh.tessellatedTube(floats, makeRadius(radiusScale, radius), normalRadiusScale / radiusScale, 16, 40, paint);
    }

    private static CosmeticMesh.Paint grip(int lightColor, int darkColor, float ribSpacing) {
        return makeReturn32(ribSpacing, lightColor, darkColor);
    }

    private static CosmeticMesh.Paint steelPaint(int color) {
        return makeReturn33(color);
    }

    private static void ring(CosmeticMesh mesh, float centerX, float centerY, float majorRadius, float minorRadius, CosmeticMesh.Paint paint) {
        mesh.push().translate(centerX, centerY, 0.0F).rotateXDegrees(90.0F);
        mesh.tessellatedTorus(0.0F, 0.0F, 0.0F, majorRadius, minorRadius, minorRadius * 0.85F, 36, 12, paint);
        mesh.pop();
    }

    private static void guard(CosmeticMesh mesh, float centerX, float radiusX, float radiusY, float radiusZ, CosmeticMesh.Paint paint) {
        mesh.paintedRoundBox(centerX, 0.0F, 0.0F, radiusX, radiusY, radiusZ, 0.35F, paint);
    }

    private static CosmeticMesh build(ProceduralKnifeModels.Knife knife, String skinId, int part) {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();
        int i = handleColor(knife, skinId);
        int i2 = knife.handleDark();
        CosmeticMesh.Paint paint = steelPaint(-6643026);
        CosmeticMesh.Paint paint2 = CosmeticMesh.flatPaint(-1);
        ProceduralKnifeModels.Tex tex = skinTexture(skinId);
        Runnable task = makeRunnable4(cosmeticMesh, tex);
        Runnable task2 = makeRunnable5(cosmeticMesh);
        if (part != 0) {
            if (!"butterfly".equals(knife.id())) {
                return cosmeticMesh;
            }

            float obj2 = part == 1 ? -1.0F : 1.0F;
            float f = obj2 * 1.15F;
            handle(
                cosmeticMesh, new float[]{0.4F, f, 7.0F, f, 13.4F, f}, 1.15F, 0.62F, ((CosmeticMesh.Radius)((_p0) -> ProceduralKnifeModels.readValue204(_p0))), makePaint(f, i)
            );
            cosmeticMesh.paintedSphere(13.4F, f, 0.0F, 0.5F, 0.5F, 0.75F, 12, 8, paint);
            if (part == 1) {
                cosmeticMesh.paintedRoundBox(0.6F, 0.0F, 0.0F, 0.45F, 1.0F, 0.3F, 0.4F, CosmeticMesh.flatPaint(-3617066));
            }

            return cosmeticMesh;
        } else {
            String obj = knife.id();
            switch (obj) {
                case "karambit":
                case "talon":
                    boolean obj3 = knife.id().equals("talon");
                    ring(cosmeticMesh, 2.7F, 0.0F, 2.0F, 0.55F, steelPaint(i2));
                    handle(
                        cosmeticMesh,
                        new float[]{4.4F, 0.2F, 8.5F, 0.0F, obj3 ? 14.0F : 12.8F, -0.8F},
                        1.6F,
                        0.62F,
                        ((CosmeticMesh.Radius)((_p0) -> ProceduralKnifeModels.readValue206(_p0))),
                        grip(i, i2, 1.4F)
                    );
                    task.run();
                    if (obj3) {
                        blade(cosmeticMesh, clawBlade(13.8F, -0.6F, 29.8F, 5.6F, 2.7F), 0.6F, 0.45F, paint2);
                    } else {
                        blade(cosmeticMesh, clawBlade(12.6F, -0.4F, 28.4F, 7.2F, 2.5F), 0.6F, 0.45F, paint2);
                    }
                    break;
                case "butterfly":
                    guard(cosmeticMesh, 13.6F, 0.45F, 1.0F, 0.5F, paint);
                    task.run();
                    blade(cosmeticMesh, straightBlade(13.8F, -1.75F, 1.75F, 30.5F, -0.5F, 24.5F, 22.5F), 0.55F, 0.5F, paint2);
                    break;
                case "bayonet":
                    handle(cosmeticMesh, new float[]{0.3F, 0.0F, 6.0F, 0.0F, 12.0F, 0.0F}, 1.55F, 1.05F, ((CosmeticMesh.Radius)((_p0) -> ProceduralKnifeModels.readValue207(_p0))), grip(i, i2, 1.2F));
                    cosmeticMesh.paintedRoundBox(0.3F, 0.0F, 0.0F, 0.5F, 1.5F, 1.0F, 0.4F, paint);
                    guard(cosmeticMesh, 12.6F, 0.55F, 3.2F, 0.6F, paint);
                    cosmeticMesh.paintedSphere(12.6F, -3.3F, 0.0F, 0.65F, 0.65F, 0.7F, 12, 8, paint);
                    task.run();
                    blade(cosmeticMesh, straightBlade(13.1F, -1.85F, 1.85F, 31.3F, -0.6F, 25.5F, 24.0F), 0.62F, 0.55F, fullerPaint(13.1F, 24.0F));
                    break;
                case "m9":
                    handle(cosmeticMesh, new float[]{0.3F, 0.0F, 6.0F, 0.0F, 12.0F, 0.0F}, 1.75F, 1.1F, ((CosmeticMesh.Radius)((_p0) -> ProceduralKnifeModels.readValue208(_p0))), grip(i, i2, 1.0F));
                    cosmeticMesh.paintedRoundBox(0.3F, 0.0F, 0.0F, 0.5F, 1.7F, 1.05F, 0.4F, paint);
                    guard(cosmeticMesh, 12.6F, 0.6F, 3.4F, 0.65F, paint);
                    task.run();
                    blade(cosmeticMesh, straightBlade(13.1F, -2.05F, 2.2F, 31.3F, 0.2F, 25.0F, 26.5F), 0.7F, 0.55F, fullerPaint(13.1F, 23.0F));
                    task2.run();

                    for (int i4 = 0; i4 < 6; i4++) {
                        cosmeticMesh.paintedSphere(15.2F + i4 * 1.5F, -2.1F, 0.0F, 0.42F, 0.55F, 0.28F, 6, 4, paint);
                    }
                    break;
                case "flip":
                    handle(cosmeticMesh, new float[]{0.4F, 0.0F, 6.5F, 0.0F, 13.2F, 0.0F}, 1.7F, 0.85F, ((CosmeticMesh.Radius)((_p0) -> ProceduralKnifeModels.readValue209(_p0))), grip(i, i2, 1.6F));
                    cosmeticMesh.paintedSphere(13.0F, 0.0F, 0.0F, 0.9F, 1.7F, 0.95F, 14, 10, paint);
                    task.run();
                    blade(cosmeticMesh, straightBlade(13.4F, -2.0F, 2.2F, 30.3F, -0.9F, 22.0F, 23.0F), 0.6F, 0.5F, paint2);
                    task2.run();
                    cosmeticMesh.push().translate(15.4F, -0.4F, 0.0F).rotateXDegrees(90.0F);
                    cosmeticMesh.roundedFrustum(0.0F, 0.0F, -0.55F, 0.55F, 0.5F, 0.5F, CosmeticMesh.flatPaint(-14013390));
                    cosmeticMesh.pop();
                    break;
                case "gut":
                    handle(cosmeticMesh, new float[]{0.3F, 0.0F, 6.0F, 0.0F, 12.0F, 0.0F}, 1.6F, 1.0F, ((CosmeticMesh.Radius)((_p0) -> ProceduralKnifeModels.readValue211(_p0))), grip(i, i2, 1.3F));
                    guard(cosmeticMesh, 12.5F, 0.5F, 2.6F, 0.6F, paint);
                    task.run();
                    blade(cosmeticMesh, straightBlade(13.0F, -2.4F, 2.0F, 29.3F, -0.6F, 25.0F, 24.0F), 0.62F, 0.5F, paint2);
                    cosmeticMesh.tessellatedTube(
                        new float[]{23.0F, -2.35F, 0.0F, 24.0F, -3.4F, 0.0F, 25.4F, -3.3F, 0.0F, 25.8F, -2.6F, 0.0F},
                        ((CosmeticMesh.Radius)((_p0) -> ProceduralKnifeModels.readValue212(_p0))),
                        1.6F,
                        8,
                        16,
                        CosmeticMesh.flatPaint(-1)
                    );
                    break;
                case "huntsman":
                    handle(cosmeticMesh, new float[]{0.3F, 0.0F, 6.0F, 0.1F, 12.0F, 0.0F}, 1.8F, 1.1F, ((CosmeticMesh.Radius)((_p0) -> ProceduralKnifeModels.readValue213(_p0))), grip(i, i2, 3.0F));
                    cosmeticMesh.paintedSphere(0.4F, 0.0F, 0.0F, 0.7F, 1.8F, 1.1F, 14, 10, paint);
                    guard(cosmeticMesh, 12.6F, 0.6F, 3.2F, 0.65F, paint);
                    task.run();
                    blade(cosmeticMesh, straightBlade(13.2F, -2.4F, 2.6F, 31.3F, -0.6F, 23.0F, 26.0F), 0.72F, 0.55F, paint2);
                    task2.run();

                    for (int i3 = 0; i3 < 6; i3++) {
                        cosmeticMesh.paintedSphere(14.4F + i3 * 1.25F, -2.45F, 0.0F, 0.36F, 0.5F, 0.3F, 6, 4, paint);
                    }
                    break;
                case "falchion":
                    handle(
                        cosmeticMesh,
                        new float[]{0.4F, 0.8F, 4.0F, 0.3F, 8.0F, 0.0F, 12.2F, 0.0F},
                        1.7F,
                        0.85F,
                        ((CosmeticMesh.Radius)((_p0) -> ProceduralKnifeModels.readValue214(_p0))),
                        grip(i, i2, 1.5F)
                    );
                    cosmeticMesh.paintedSphere(12.2F, 0.0F, 0.0F, 0.8F, 1.8F, 0.9F, 14, 10, paint);
                    task.run();
                    blade(cosmeticMesh, ((ProceduralKnifeModels.Blade)((_p0, _p1, _p2) -> { ProceduralKnifeModels.writeValue143(_p0, _p1, _p2); })), 0.6F, 0.5F, paint2);
                    break;
                case "bowie":
                    handle(cosmeticMesh, new float[]{0.4F, 0.0F, 6.0F, 0.0F, 11.6F, 0.0F}, 1.85F, 1.1F, ((CosmeticMesh.Radius)((_p0) -> ProceduralKnifeModels.readValue215(_p0))), makePaint2(i));
                    cosmeticMesh.paintedSphere(0.3F, 0.0F, 0.0F, 0.8F, 1.9F, 1.15F, 14, 10, steelPaint(-2576288));
                    guard(cosmeticMesh, 12.2F, 0.6F, 4.0F, 0.75F, steelPaint(-2576288));
                    task.run();
                    blade(cosmeticMesh, straightBlade(12.8F, -2.7F, 2.7F, 31.4F, -0.6F, 23.5F, 26.5F), 0.75F, 0.55F, paint2);
                    break;
                case "stiletto":
                    handle(cosmeticMesh, new float[]{1.2F, 0.0F, 7.0F, 0.0F, 12.3F, 0.0F}, 1.25F, 0.95F, ((CosmeticMesh.Radius)((_p0) -> ProceduralKnifeModels.readValue217(_p0))), makePaint3(i));
                    cosmeticMesh.paintedRoundBox(0.8F, 0.0F, 0.0F, 0.7F, 1.45F, 1.05F, 0.4F, paint);
                    cosmeticMesh.paintedRoundBox(12.8F, 0.0F, 0.0F, 0.55F, 1.85F, 0.75F, 0.4F, paint);
                    task.run();
                    blade(cosmeticMesh, straightBlade(13.2F, -1.25F, 1.25F, 31.3F, 0.0F, 25.5F, 25.5F), 0.5F, 0.5F, paint2);
                    break;
                case "skeleton":
                    ring(cosmeticMesh, 2.4F, 0.0F, 1.85F, 0.5F, steelPaint(i2));
                    cosmeticMesh.tessellatedTube(
                        new float[]{4.0F, -1.55F, 0.0F, 8.5F, -1.65F, 0.0F, 12.6F, -1.6F, 0.0F}, ((CosmeticMesh.Radius)((_p0) -> ProceduralKnifeModels.readValue219(_p0))), 1.2F, 10, 24, grip(i, i2, 0.7F)
                    );
                    cosmeticMesh.tessellatedTube(
                        new float[]{4.0F, 1.55F, 0.0F, 8.5F, 1.65F, 0.0F, 12.6F, 1.6F, 0.0F}, ((CosmeticMesh.Radius)((_p0) -> ProceduralKnifeModels.readValue220(_p0))), 1.2F, 10, 24, grip(i, i2, 0.7F)
                    );
                    cosmeticMesh.paintedRoundBox(12.8F, 0.0F, 0.0F, 0.5F, 2.0F, 0.55F, 0.4F, paint);
                    task.run();
                    blade(cosmeticMesh, straightBlade(13.2F, -2.0F, 2.0F, 30.4F, -0.4F, 23.0F, 24.5F), 0.6F, 0.5F, paint2);
                    break;
                default:
                    handle(cosmeticMesh, new float[]{0.3F, 0.0F, 6.0F, 0.0F, 12.0F, 0.0F}, 1.5F, 1.0F, ((CosmeticMesh.Radius)((_p0) -> ProceduralKnifeModels.readValue221(_p0))), grip(i, i2, 1.2F));
                    task.run();
                    blade(cosmeticMesh, straightBlade(12.5F, -1.8F, 1.8F, 30.5F, -0.5F, 24.0F, 24.0F), 0.6F, 0.5F, paint2);
            }

            return cosmeticMesh;
        }
    }

    private static CosmeticMesh.Paint fullerPaint(float startX, float endX) {
        return makeReturn36(startX, endX);
    }

    private static int handleColor(ProceduralKnifeModels.Knife knife, String skinId) {
        return switch (skinId) {
            case "web", "slaughter" -> CosmeticMesh.mix(knife.handle(), -7466984, 0.6F);
            case "lore" -> -10862560;
            case "ultraviolet", "night" -> CosmeticMesh.multiplyRgb(knife.handle(), 0.7F);
            default -> knife.handle();
        };
    }

    public static ProceduralKnifeModels.Tex skinTexture(String skinId) {
        return (Tex)(texturesBySkinId.computeIfAbsent(skinId, ((Function)((_p0) -> new ProceduralKnifeModels.Tex((String)_p0)))));
    }

    private static float hash(int x, int y, int seed) {
        int obj = x * 374761393 + y * 668265263 + seed * 1442695041;
        obj = (obj ^ obj >>> 13) * 1274126177;
        return ((obj ^ obj >>> 16) & 16777215) / 1.6777215E7F;
    }

    private static float valueNoise(float x, float y, int seed) {
        int obj = (int)Math.floor(x);
        int i = (int)Math.floor(y);
        float f = x - obj;
        float f2 = y - i;
        f = f * f * (3.0F - 2.0F * f);
        f2 = f2 * f2 * (3.0F - 2.0F * f2);
        float f3 = hash(obj, i, seed);
        float f4 = hash(obj + 1, i, seed);
        float f5 = hash(obj, i + 1, seed);
        float f6 = hash(obj + 1, i + 1, seed);
        return f3 + (f4 - f3) * f + (f5 - f3) * f2 + (f3 - f4 - f5 + f6) * f * f2;
    }

    private static float fractalNoise(float x, float y, int seed) {
        float obj = 0.0F;
        float f = 0.5F;
        float f2 = 1.0F;

        for (int i = 0; i < 5; i++) {
            obj += valueNoise(x * f2, y * f2, seed + i * 17) * f;
            f2 *= 2.03F;
            f *= 0.5F;
        }

        return obj / 0.97F;
    }

    private static float smooth(float lower, float upper, float value) {
        float obj = clamp01((value - lower) / (upper - lower));
        return obj * obj * (3.0F - 2.0F * obj);
    }

    public static int bladeColor(String skinId, float u, float v) {
        float obj = u * 16.0F;
        float f = v * 4.0F;

        int i = switch (skinId) {
            case "fade" -> paletteColor(u * 1.08F + (v - 0.5F) * 0.2F - 0.04F, -535990, -751044, -1159282, -4896552, -10860824);
            case "ruby" -> gemstoneColor(obj, f, -14024184, -3927508, -38276, 11);
            case "sapphire" -> gemstoneColor(obj, f, -16643024, -15183656, -9127681, 23);
            case "pearl" -> {
                int obj8 = gemstoneColor(obj, f, -16514552, -14937792, -11916148, 37);
                float f11 = fractalNoise(obj * 0.22F + 7.0F, f * 0.3F, 71);
                yield CosmeticMesh.mix(obj8, f11 > 0.5F ? -8774086 : -14796166, smooth(0.12F, 0.3F, Math.abs(f11 - 0.5F)) * 0.35F);
            }
            case "emerald" -> gemstoneColor(obj, f, -16703988, -15556528, -9112914, 41);
            case "marble" -> {
                int obj9 = paletteColor(
                    u * 1.1F + (fractalNoise(obj * 0.28F, f * 0.45F, 5) - 0.5F) * 0.95F + (v - 0.5F) * 0.25F,
                    -14989614,
                    -13668634,
                    -736722,
                    -1013210,
                    -2350040
                );
                float f14 = Math.abs(fractalNoise(obj * 0.5F + 3.0F, f * 0.7F, 9) - 0.5F);
                yield CosmeticMesh.mix(obj9, -15987696, (1.0F - smooth(0.0F, 0.03F, f14)) * 0.22F);
            }
            case "tiger" -> {
                float obj7 = (float)Math.sin(f * 1.3F + 0.6F) * 0.45F + (fractalNoise(obj * 0.4F, f * 0.5F, 7) - 0.5F) * 1.3F;
                float f10 = (float)Math.sin((obj + obj7) * 3.6F);
                float f13 = 0.25F + 0.75F * Math.abs(v - 0.5F) * 2.0F;
                yield CosmeticMesh.mix(
                    CosmeticMesh.mix(-406726, -807388, fractalNoise(obj * 0.6F, f * 0.9F, 15)),
                    -5749746,
                    smooth(0.5F, 0.8F, f10 * (0.55F + 0.45F * f13) + 0.2F)
                );
            }
            case "web" -> {
                float obj6 = fractalNoise(obj * 0.45F, f * 0.6F, 3);
                int i2 = CosmeticMesh.mix(-8648172, -3793876, obj6);
                float f12 = Math.min(web(obj - 4.4F, f - 1.1F, 11, 1.25F), web(obj - 12.2F, f - 3.2F, 10, 1.4F));
                yield CosmeticMesh.mix(-15924733, i2, smooth(0.03F, 0.075F, f12));
            }
            case "case" -> {
                float obj5 = fractalNoise(obj * 0.3F, f * 0.42F, 13);
                float f9 = fractalNoise(obj * 0.55F + 9.0F, f * 0.6F, 29);
                int i4 = CosmeticMesh.mix(-9672608, -4616390, smooth(0.46F, 0.7F, f9));
                int i6 = CosmeticMesh.mix(-14860348, -10868064, smooth(0.4F, 0.72F, f9));
                yield CosmeticMesh.mix(i4, i6, smooth(0.4F, 0.5F, obj5));
            }
            case "slaughter" -> {
                float obj4 = fractalNoise(obj * 0.3F, f * 0.45F, 19) * 6.5F;
                float f8 = (float)Math.sin((obj * 0.8F + f * 1.0F) * 1.5F + obj4);
                int i3 = CosmeticMesh.mix(-6418916, -2481098, fractalNoise(obj * 0.8F, f * 0.8F, 2));
                int i5 = CosmeticMesh.mix(-601384, -1470306, fractalNoise(obj * 0.9F, f * 0.9F, 47));
                yield CosmeticMesh.mix(CosmeticMesh.mix(i3, -10615282, smooth(0.38F, 0.5F, f8) * 0.6F), i5, smooth(0.5F, 0.6F, f8));
            }
            case "ultraviolet" -> addEdgeWear(CosmeticMesh.mix(-13888424, -11128668, fractalNoise(obj * 0.5F, f * 0.7F, 31)), obj, f, v, 31);
            case "night" -> addEdgeWear(CosmeticMesh.mix(-15592422, -14012356, fractalNoise(obj * 0.6F, f * 0.8F, 43)), obj, f, v, 43);
            case "lore" -> {
                int obj3 = CosmeticMesh.mix(-3565006, -731016, 0.5F + 0.5F * (float)Math.sin(f * 1.6F - 0.4F) * 0.8F);
                float f3 = (float)Math.sin(obj * 1.25F) * 0.9F;
                float f4 = Math.min(Math.abs(f - 2.0F - f3), Math.abs(f - 2.0F + f3));
                float f5 = Math.min(Math.abs(f - 0.5F), Math.abs(f - 3.5F));
                float f6 = (float)Math.hypot((obj * 1.25F / (float) Math.PI + 0.5F) % 1.0F - 0.5F, (f - 2.0F) * 0.4F);
                float f7 = Math.max(1.0F - smooth(0.07F, 0.16F, f4), Math.max(1.0F - smooth(0.04F, 0.1F, f5), 1.0F - smooth(0.09F, 0.14F, f6)));
                yield CosmeticMesh.mix(obj3, -12964854, f7 * 0.85F);
            }
            default -> {
                float obj2 = fractalNoise(obj * 0.08F, f * 6.0F, 3);
                yield CosmeticMesh.mix(-6643028, -2564636, 0.35F + 0.4F * obj2 - (v - 0.5F) * 0.2F);
            }
        };
        float f2 = (float)Math.exp(-Math.pow((v - 0.32F) * 4.5F, 2.0));
        return CosmeticMesh.mix(i, -1, f2 * 0.1F);
    }

    private static int paletteColor(float progress, int... colors) {
        float obj = clamp01(progress) * (colors.length - 1);
        int i = Math.min(colors.length - 2, (int)obj);
        return CosmeticMesh.mix(colors[i], colors[i + 1], obj - i);
    }

    private static float web(float x, float y, int spokes, float ringSpacing) {
        float obj = (float)Math.hypot(x, y);
        double d = Math.atan2(y, x);
        double d2 = (Math.PI * 2) / spokes;
        double d3 = d / d2 - Math.floor(d / d2) - 0.5;
        float f = obj * (float)Math.abs(Math.sin((0.5 - Math.abs(d3)) * d2));
        float f2 = obj + (float)(0.25 - d3 * d3) * obj * 0.5F;
        float f3 = Math.abs(f2 / ringSpacing - Math.round(f2 / ringSpacing)) * ringSpacing;
        return Math.min(f, f3);
    }

    private static int addEdgeWear(int color, float x, float y, float v, int seed) {
        float obj = Math.abs(v - 0.5F) * 2.0F + (fractalNoise(x * 0.9F, y * 1.4F, seed + 5) - 0.5F) * 0.45F;
        return CosmeticMesh.mix(color, -4932922, smooth(0.86F, 0.98F, obj) * 0.85F);
    }

    private static int gemstoneColor(float x, float y, int darkColor, int midColor, int lightColor, int seed) {
        float obj = fractalNoise(x * 0.22F, y * 0.3F, seed) * 3.4F;
        float f = fractalNoise(x * 0.3F + obj, y * 0.42F - obj * 0.5F, seed + 3);
        int i = f < 0.5F
            ? CosmeticMesh.mix(darkColor, midColor, smooth(0.28F, 0.5F, f))
            : CosmeticMesh.mix(midColor, lightColor, smooth(0.5F, 0.74F, f));
        float f2 = fractalNoise(x * 0.5F - obj, y * 0.7F, seed + 9);
        return CosmeticMesh.mix(i, darkColor, smooth(0.55F, 0.75F, f2) * 0.55F);
    }

    public static int previewColor(String skinId, float u) {
        return 0xFF000000 | bladeColor(skinId, u, 0.3F);
    }

    public static CosmeticMesh mesh(ProceduralKnifeModels.Knife knife, String skinId, int part) {
        return (CosmeticMesh)(meshesByKey.computeIfAbsent(knife.id() + "|" + skinId + "|" + part, makeFunction(knife, skinId, part)));
    }

    public static CosmeticMesh combinedMesh(ProceduralKnifeModels.Knife knife, String skinId) {
        CosmeticMesh cosmeticMesh = new CosmeticMesh();

        for (int i = 0; i <= 2; i++) {
            cosmeticMesh.add(mesh(knife, skinId, i));
        }

        return cosmeticMesh;
    }

    public static void submit(
        PoseStack poseStack, SubmitNodeCollector collector, int packedLight, ProceduralKnifeModels.Knife knife, String skinId, int part, float opacity
    ) {
        CosmeticMesh obj = mesh(knife, skinId, part);
        if (!obj.isEmpty()) {
            poseStack.pushPose();
            poseStack.scale(0.7F, -0.7F, 0.7F);
            poseStack.translate(-1.0F, 0.0F, 0.0F);
            obj.submitWithOpacity(poseStack, collector, packedLight, opacity);
            poseStack.popPose();
        }
    }

    private static CosmeticMesh lmb_mesh_0(ProceduralKnifeModels.Knife knife, String str, int i, String str2) {
        return build(knife, str, i);
    }

    private static int lmb_fuller_0(float f, float f2, float f3, float f4, Vector3f vector3f) {
        float obj = clamp01((vector3f.x - f - 0.8F) / (f2 - f - 0.8F));
        return vector3f.x > f + 0.8F && vector3f.x < f2 && f4 > 0.22F && f4 < 0.38F ? CosmeticMesh.multiplyRgb(-1, 0.72F + 0.2F * obj) : -1;
    }

    private static float lmb_build_19(float f) {
        return 1.0F;
    }

    private static float lmb_build_18(float f) {
        return 0.5F;
    }

    private static float lmb_build_17(float f) {
        return 0.5F;
    }

    private static int lmb_build_16(int i, float f, float f2, Vector3f vector3f) {
        float obj = 0.5F + 0.5F * (float)Math.sin(vector3f.x * 2.4F + Math.sin(vector3f.y * 3.0F) * 1.5);
        return CosmeticMesh.mix(CosmeticMesh.multiplyRgb(i, 1.3F), CosmeticMesh.multiplyRgb(i, 0.85F), obj);
    }

    private static float lmb_build_15(float f) {
        return 1.0F;
    }

    private static int lmb_build_14(int i, float f, float f2, Vector3f vector3f) {
        float obj = 0.5F + 0.5F * (float)Math.sin(vector3f.x * 3.1F + Math.sin(vector3f.y * 2.3F) * 2.0);
        return CosmeticMesh.mix(CosmeticMesh.multiplyRgb(i, 1.25F), CosmeticMesh.multiplyRgb(i, 0.8F), obj);
    }

    private static float lmb_build_13(float f) {
        return 1.0F + 0.06F * (float)Math.sin(f * Math.PI);
    }

    private static void lmb_build_12(float f, float[] floats, float[] floats2) {
        float obj = 12.5F + 17.8F * f;
        floats[0] = obj;
        floats[1] = -1.8F + 0.9F * (float)Math.pow(clamp01((obj - 23.0F) / 7.3F), 1.4);
        float f2 = (float)Math.sin(f * Math.PI * 0.85) * 1.3F;
        floats2[0] = obj;
        floats2[1] = 1.8F + f2 - (1.8F + f2 + 0.9F) * (float)Math.pow(clamp01((obj - 25.0F) / 5.3F), 1.6);
        if (f >= 1.0F) {
            floats2[1] = floats[1];
        }
    }

    private static float lmb_build_11(float f) {
        return 1.0F;
    }

    private static float lmb_build_10(float f) {
        return 1.0F - 0.1F * (float)Math.max(0.0, Math.sin(f * Math.PI * 4.0));
    }

    private static float lmb_build_9(float f) {
        return 0.32F * (1.0F - 0.6F * f);
    }

    private static float lmb_build_8(float f) {
        return 1.0F - 0.12F * (float)Math.sin(f * Math.PI * 2.0) * 0.5F;
    }

    private static float lmb_build_7(float f) {
        return 1.0F;
    }

    private static float lmb_build_6(float f) {
        return 1.0F - 0.08F * (float)Math.sin(f * Math.PI);
    }

    private static float lmb_build_5(float f) {
        return 1.0F - 0.1F * (float)Math.sin(f * Math.PI);
    }

    private static float lmb_build_4(float f) {
        return 1.0F - 0.1F * f;
    }

    private static int lmb_build_3(float f, int i, float f2, float f3, Vector3f vector3f) {
        return Math.abs(vector3f.y - f) < 0.45F
                && vector3f.x > 2.0F
                && vector3f.x < 12.0F
                && (int)Math.floor((vector3f.x - 2.0F) / 2.5F) % 1 == 0
                && (vector3f.x - 2.0F) % 2.5F < 1.8F
            ? CosmeticMesh.multiplyRgb(i, 0.45F)
            : CosmeticMesh.mix(CosmeticMesh.multiplyRgb(i, 1.25F), i, (float)Math.abs(Math.cos(f2 * Math.PI * 2.0)));
    }

    private static float lmb_build_2(float f) {
        return 1.0F;
    }

    private static void lmb_build_1(CosmeticMesh cosmeticMesh) {
        cosmeticMesh.texture(null);
    }

    private static void lmb_build_0(CosmeticMesh cosmeticMesh, ProceduralKnifeModels.Tex tex) {
        cosmeticMesh.texture(tex);
    }

    private static int lmb_steel_0(int i, float f, float f2, Vector3f vector3f) {
        return CosmeticMesh.mix(CosmeticMesh.multiplyRgb(i, 1.25F), CosmeticMesh.multiplyRgb(i, 0.8F), clamp01((vector3f.y + 2.0F) / 4.0F));
    }

    private static int lmb_grip_0(float f, int i, int i2, float f2, float f3, Vector3f vector3f) {
        float obj = 0.5F + 0.5F * (float)Math.sin(vector3f.x * Math.PI * 2.0 / f);
        float f4 = (float)Math.abs(Math.cos(f2 * Math.PI * 2.0));
        return CosmeticMesh.mix(CosmeticMesh.mix(CosmeticMesh.multiplyRgb(i, 1.2F), i2, obj * 0.55F), CosmeticMesh.multiplyRgb(i, 0.8F), f4 * 0.3F);
    }

    private static float lmb_handle_0(float f, CosmeticMesh.Radius radius, float f2) {
        return f * radius.at(f2);
    }

    private static void lmb_blade_3(float f, float f2, float[] floats, float[] floats2, float f3, float f4, Vector3f vector3f) {
        float obj = f / 2.0F * (f4 <= f2 ? 1.0F : 0.06F + 0.94F * (1.0F - (f4 - f2) / (1.0F - f2)));
        vector3f.set(floats[0] + (floats2[0] - floats[0]) * f4, floats[1] + (floats2[1] - floats[1]) * f4, obj * (f3 * 2.0F - 1.0F));
    }

    private static void lmb_blade_2(ProceduralKnifeModels.Blade blade, float[] floats, float[] floats2, float f, float f2, float f3, Vector3f vector3f) {
        blade.at(f2, floats, floats2);
        float f4 = f * (1.0F - 0.55F * f2) / 2.0F * 0.06F;
        vector3f.set(floats2[0], floats2[1], f4 * (f3 * 2.0F - 1.0F));
    }

    private static void lmb_blade_1(ProceduralKnifeModels.Blade blade, float[] floats, float[] floats2, float f, float f2, float f3, Vector3f vector3f) {
        blade.at(f2, floats, floats2);
        float f4 = f * (1.0F - 0.55F * f2) / 2.0F;
        vector3f.set(floats[0], floats[1], f4 * (f3 * 2.0F - 1.0F));
    }

    private static void lmb_blade_0(
        ProceduralKnifeModels.Blade blade, float[] floats, float[] floats2, float f, float f2, float f3, float f4, float f5, Vector3f vector3f
    ) {
        blade.at(f4, floats, floats2);
        float f6 = f * (1.0F - 0.55F * f4) / 2.0F;
        float f7 = f5 <= f2 ? 1.0F : 1.0F - (f5 - f2) / (1.0F - f2);
        float f8 = f6 * (0.06F + 0.94F * f7 * f7 * (3.0F - 2.0F * f7));
        vector3f.set(floats[0] + (floats2[0] - floats[0]) * f5, floats[1] + (floats2[1] - floats[1]) * f5, f3 * f8);
    }

    private static void lmb_claw_0(float f, float f2, float f3, float f4, float f5, float f6, float[] floats, float[] floats2) {
        float obj = f + (f2 - f) * f6;
        float f7 = f3 + f4 * f6 * f6;
        float f8 = f2 - f;
        float f9 = 2.0F * f4 * f6;
        float f10 = (float)Math.hypot(f8, f9);
        float f11 = -f9 / f10;
        float f12 = f8 / f10;
        float f13 = f5 * (1.0F - 0.55F * f6) * (float)Math.sqrt(Math.max(0.0, 1.0 - Math.pow(f6, 3.0)));
        floats[0] = obj - f11 * f13;
        floats[1] = f7 - f12 * f13;
        floats2[0] = obj + f11 * f13 * 0.8F;
        floats2[1] = f7 + f12 * f13 * 0.8F;
    }

    private static void lmb_straight_0(
        float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float[] floats, float[] floats2
    ) {
        float obj = f + (f2 - f) * f8;
        float f9 = clamp01((obj - f3) / (f2 - f3));
        float f10 = clamp01((obj - f4) / (f2 - f4));
        floats[0] = obj;
        floats[1] = f5 + (f6 - f5) * (float)Math.pow(f9, 1.25);
        floats2[0] = obj;
        floats2[1] = f7 + (f6 - f7) * (1.0F - (float)Math.cos(f10 * Math.PI / 2.0));
    }

    public static ProceduralKnifeModels.Blade makeReturn29(float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        return (_p0, _p1, _p2) -> {
            ProceduralKnifeModels.writeValue135(
            f, f2, f3, f4, f5, f6, f7, _p0, _p1, _p2
            );
        };
    }

    public static ProceduralKnifeModels.Blade makeReturn30(float f, float f2, float f3, float f4, float f5) {
        return (_p0, _p1, _p2) -> { ProceduralKnifeModels.writeValue136(f, f2, f3, f4, f5, _p0, _p1, _p2); };
    }

    public static CosmeticMesh.Surface makeSurface(ProceduralKnifeModels.Blade blade, float[] floats, float[] floats2, float f, float f2, float f3) {
        return (_p0, _p1, _p2) -> { ProceduralKnifeModels.writeValue137(blade, floats, floats2, f, f2, f3, _p0, _p1, _p2); };
    }

    public static CosmeticMesh.Surface makeSurface2(ProceduralKnifeModels.Blade blade, float[] floats, float[] floats2, float f) {
        return (_p0, _p1, _p2) -> { ProceduralKnifeModels.writeValue138(blade, floats, floats2, f, _p0, _p1, _p2); };
    }

    public static CosmeticMesh.Surface makeSurface3(ProceduralKnifeModels.Blade blade, float[] floats, float[] floats2, float f) {
        return (_p0, _p1, _p2) -> { ProceduralKnifeModels.writeValue139(blade, floats, floats2, f, _p0, _p1, _p2); };
    }

    public static CosmeticMesh.Surface makeSurface4(float f, float f2, float[] floats, float[] floats2) {
        return (_p0, _p1, _p2) -> { ProceduralKnifeModels.writeValue140(f, f2, floats, floats2, _p0, _p1, _p2); };
    }

    public static CosmeticMesh.Radius makeRadius(float f, CosmeticMesh.Radius radius) {
        return (_p0) -> ProceduralKnifeModels.readValue200(f, radius, _p0);
    }

    public static CosmeticMesh.Paint makeReturn32(float f, int i, int i2) {
        return (_p0, _p1, _p2) -> ProceduralKnifeModels.readValue202(f, i, i2, _p0, _p1, _p2);
    }

    public static CosmeticMesh.Paint makeReturn33(int i) {
        return (_p0, _p1, _p2) -> ProceduralKnifeModels.readValue203(i, _p0, _p1, _p2);
    }

    public static Runnable makeRunnable4(CosmeticMesh cosmeticMesh, ProceduralKnifeModels.Tex tex) {
        return () -> { ProceduralKnifeModels.writeValue141(cosmeticMesh, tex); };
    }

    public static Runnable makeRunnable5(CosmeticMesh cosmeticMesh) {
        return () -> { ProceduralKnifeModels.writeValue142(cosmeticMesh); };
    }

    public static CosmeticMesh.Paint makePaint(float f, int i) {
        return (_p0, _p1, _p2) -> ProceduralKnifeModels.readValue205(f, i, _p0, _p1, _p2);
    }

    public static CosmeticMesh.Paint makePaint2(int i) {
        return (_p0, _p1, _p2) -> ProceduralKnifeModels.readValue216(i, _p0, _p1, _p2);
    }

    public static CosmeticMesh.Paint makePaint3(int i) {
        return (_p0, _p1, _p2) -> ProceduralKnifeModels.readValue218(i, _p0, _p1, _p2);
    }

    public static CosmeticMesh.Paint makeReturn36(float f, float f2) {
        return (_p0, _p1, _p2) -> ProceduralKnifeModels.readValue222(f, f2, _p0, _p1, _p2);
    }

    public static Function<String, CosmeticMesh> makeFunction(ProceduralKnifeModels.Knife knife, String str, int i) {
        return (_p0) -> ProceduralKnifeModels.readValue223(knife, str, i, (String)_p0);
    }

    public static void writeValue135(
        float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float[] floats, float[] floats2
    ) {
        lmb_straight_0(f, f2, f3, f4, f5, f6, f7, f8, floats, floats2);
    }

    public static void writeValue136(float f, float f2, float f3, float f4, float f5, float f6, float[] floats, float[] floats2) {
        lmb_claw_0(f, f2, f3, f4, f5, f6, floats, floats2);
    }

    public static void writeValue137(
        ProceduralKnifeModels.Blade blade, float[] floats, float[] floats2, float f, float f2, float f3, float f4, float f5, Vector3f vector3f
    ) {
        lmb_blade_0(blade, floats, floats2, f, f2, f3, f4, f5, vector3f);
    }

    public static void writeValue138(ProceduralKnifeModels.Blade blade, float[] floats, float[] floats2, float f, float f2, float f3, Vector3f vector3f) {
        lmb_blade_1(blade, floats, floats2, f, f2, f3, vector3f);
    }

    public static void writeValue139(ProceduralKnifeModels.Blade blade, float[] floats, float[] floats2, float f, float f2, float f3, Vector3f vector3f) {
        lmb_blade_2(blade, floats, floats2, f, f2, f3, vector3f);
    }

    public static void writeValue140(float f, float f2, float[] floats, float[] floats2, float f3, float f4, Vector3f vector3f) {
        lmb_blade_3(f, f2, floats, floats2, f3, f4, vector3f);
    }

    public static float readValue200(float f, CosmeticMesh.Radius radius, float f2) {
        return lmb_handle_0(f, radius, f2);
    }

    public static int readValue202(float f, int i, int i2, float f2, float f3, Vector3f vector3f) {
        return lmb_grip_0(f, i, i2, f2, f3, vector3f);
    }

    public static int readValue203(int i, float f, float f2, Vector3f vector3f) {
        return lmb_steel_0(i, f, f2, vector3f);
    }

    public static void writeValue141(CosmeticMesh cosmeticMesh, ProceduralKnifeModels.Tex tex) {
        lmb_build_0(cosmeticMesh, tex);
    }

    public static void writeValue142(CosmeticMesh cosmeticMesh) {
        lmb_build_1(cosmeticMesh);
    }

    public static float readValue204(float f) {
        return lmb_build_2(f);
    }

    public static int readValue205(float f, int i, float f2, float f3, Vector3f vector3f) {
        return lmb_build_3(f, i, f2, f3, vector3f);
    }

    public static float readValue206(float f) {
        return lmb_build_4(f);
    }

    public static float readValue207(float f) {
        return lmb_build_5(f);
    }

    public static float readValue208(float f) {
        return lmb_build_6(f);
    }

    public static float readValue209(float f) {
        return lmb_build_7(f);
    }

    public static float readValue211(float f) {
        return lmb_build_8(f);
    }

    public static float readValue212(float f) {
        return lmb_build_9(f);
    }

    public static float readValue213(float f) {
        return lmb_build_10(f);
    }

    public static float readValue214(float f) {
        return lmb_build_11(f);
    }

    public static void writeValue143(float f, float[] floats, float[] floats2) {
        lmb_build_12(f, floats, floats2);
    }

    public static float readValue215(float f) {
        return lmb_build_13(f);
    }

    public static int readValue216(int i, float f, float f2, Vector3f vector3f) {
        return lmb_build_14(i, f, f2, vector3f);
    }

    public static float readValue217(float f) {
        return lmb_build_15(f);
    }

    public static int readValue218(int i, float f, float f2, Vector3f vector3f) {
        return lmb_build_16(i, f, f2, vector3f);
    }

    public static float readValue219(float f) {
        return lmb_build_17(f);
    }

    public static float readValue220(float f) {
        return lmb_build_18(f);
    }

    public static float readValue221(float f) {
        return lmb_build_19(f);
    }

    public static int readValue222(float f, float f2, float f3, float f4, Vector3f vector3f) {
        return lmb_fuller_0(f, f2, f3, f4, vector3f);
    }

    public static CosmeticMesh readValue223(ProceduralKnifeModels.Knife knife, String str, int i, String str2) {
        return lmb_mesh_0(knife, str, i, str2);
    }

    static {
        ProceduralKnifeModels.Knife[] obj = new ProceduralKnifeModels.Knife[12];
        ProceduralKnifeModels.Knife knife = new ProceduralKnifeModels.Knife("karambit", "Керамбит", "spin", -12960184, -10854292);
        obj[0] = knife;
        ProceduralKnifeModels.Knife knife2 = new ProceduralKnifeModels.Knife("butterfly", "Бабочка", "butterfly", -7564386, -10854296);
        obj[1] = knife2;
        ProceduralKnifeModels.Knife knife3 = new ProceduralKnifeModels.Knife("bayonet", "Штык-нож", "generic", -14013391, -15329509);
        obj[2] = knife3;
        ProceduralKnifeModels.Knife knife4 = new ProceduralKnifeModels.Knife("m9", "Штык-нож M9", "generic", -12957132, -14800870);
        obj[3] = knife4;
        ProceduralKnifeModels.Knife knife5 = new ProceduralKnifeModels.Knife("flip", "Складной нож", "flip", -12959927, -14539476);
        obj[4] = knife5;
        ProceduralKnifeModels.Knife knife6 = new ProceduralKnifeModels.Knife("gut", "Нож с лезвием-крюком", "generic", -13881546, -15066079);
        obj[5] = knife6;
        ProceduralKnifeModels.Knife knife7 = new ProceduralKnifeModels.Knife("huntsman", "Охотничий нож", "generic", -14013648, -15329510);
        obj[6] = knife7;
        ProceduralKnifeModels.Knife knife8 = new ProceduralKnifeModels.Knife("falchion", "Фальшион", "flip", -13618368, -14934489);
        obj[7] = knife8;
        ProceduralKnifeModels.Knife knife9 = new ProceduralKnifeModels.Knife("bowie", "Нож Боуи", "generic", -9813464, -12966892);
        obj[8] = knife9;
        ProceduralKnifeModels.Knife knife10 = new ProceduralKnifeModels.Knife("talon", "Коготь", "spin", -8760268, -12637672);
        obj[9] = knife10;
        ProceduralKnifeModels.Knife knife11 = new ProceduralKnifeModels.Knife("stiletto", "Стилет", "flip", -9548750, -12965862);
        obj[10] = knife11;
        ProceduralKnifeModels.Knife knife12 = new ProceduralKnifeModels.Knife("skeleton", "Скелетный нож", "spin", -11907496, -9801604);
        obj[11] = knife12;
        List knives = List.of(obj);
        KNIVES = knives;
        ProceduralKnifeModels.Skin[] skinArr = new ProceduralKnifeModels.Skin[14];
        ProceduralKnifeModels.Skin skin = new ProceduralKnifeModels.Skin("vanilla", "Оригинал");
        skinArr[0] = skin;
        ProceduralKnifeModels.Skin skin2 = new ProceduralKnifeModels.Skin("fade", "Градиент");
        skinArr[1] = skin2;
        ProceduralKnifeModels.Skin skin3 = new ProceduralKnifeModels.Skin("ruby", "Doppler Рубин");
        skinArr[2] = skin3;
        ProceduralKnifeModels.Skin skin4 = new ProceduralKnifeModels.Skin("sapphire", "Doppler Сапфир");
        skinArr[3] = skin4;
        ProceduralKnifeModels.Skin skin5 = new ProceduralKnifeModels.Skin("pearl", "Чёрная жемчужина");
        skinArr[4] = skin5;
        ProceduralKnifeModels.Skin skin6 = new ProceduralKnifeModels.Skin("emerald", "Изумруд");
        skinArr[5] = skin6;
        ProceduralKnifeModels.Skin skin7 = new ProceduralKnifeModels.Skin("marble", "Мраморный градиент");
        skinArr[6] = skin7;
        ProceduralKnifeModels.Skin skin8 = new ProceduralKnifeModels.Skin("tiger", "Зуб тигра");
        skinArr[7] = skin8;
        ProceduralKnifeModels.Skin skin9 = new ProceduralKnifeModels.Skin("web", "Кровавая паутина");
        skinArr[8] = skin9;
        ProceduralKnifeModels.Skin skin10 = new ProceduralKnifeModels.Skin("case", "Поверхностная закалка");
        skinArr[9] = skin10;
        ProceduralKnifeModels.Skin skin11 = new ProceduralKnifeModels.Skin("slaughter", "Убийство");
        skinArr[10] = skin11;
        ProceduralKnifeModels.Skin skin12 = new ProceduralKnifeModels.Skin("ultraviolet", "Ультрафиолет");
        skinArr[11] = skin12;
        ProceduralKnifeModels.Skin skin13 = new ProceduralKnifeModels.Skin("night", "Ночь");
        skinArr[12] = skin13;
        ProceduralKnifeModels.Skin skin14 = new ProceduralKnifeModels.Skin("lore", "Предание");
        skinArr[13] = skin14;
        List skins = List.of(skinArr);
        SKINS = skins;
        HashMap texturesBySkinId2 = new HashMap();
        texturesBySkinId = texturesBySkinId2;
        HashMap meshesByKey2 = new HashMap();
        meshesByKey = meshesByKey2;
    }

    public interface Blade {
        public void at(float f, float[] floats, float[] floats2);
    }

    public record Knife(String id, String name, String style, int handle, int handleDark) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this, ProceduralKnifeModels.Knife.class, "id;name;style;handle;handleDark", "1:id\n1:name\n1:style\n1:handle\n1:handleDark"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this, ProceduralKnifeModels.Knife.class, "id;name;style;handle;handleDark", "1:id\n1:name\n1:style\n1:handle\n1:handleDark"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this, obj, ProceduralKnifeModels.Knife.class, "id;name;style;handle;handleDark", "1:id\n1:name\n1:style\n1:handle\n1:handleDark"
            );
        }
    }

    public record Skin(String id, String name) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, ProceduralKnifeModels.Skin.class, "id;name", "1:id\n1:name");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, ProceduralKnifeModels.Skin.class, "id;name", "1:id\n1:name");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, ProceduralKnifeModels.Skin.class, "id;name", "1:id\n1:name");
        }
    }

    public static final class Tex implements CosmeticMesh.Tex {
        public static final int WIDTH = 512;
        public static final int HEIGHT = 128;
        public final String skinId;
        public int[] pixels;
        public Identifier textureId;

        public Tex(String str) {
            this.skinId = str;
        }

        @Override
        public int width() {
            return 512;
        }

        @Override
        public int height() {
            return 128;
        }

        @Override
        public int[] pixels() {
            if (this.pixels == null) {
                int[] pixels = new int[65536];

                for (int i = 0; i < 128; i++) {
                    for (int i2 = 0; i2 < 512; i2++) {
                        pixels[i * 512 + i2] = ProceduralKnifeModels.bladeColor(this.skinId, (i2 + 0.5F) / 512.0F, (i + 0.5F) / 128.0F);
                    }
                }

                this.pixels = pixels;
            }

            return this.pixels;
        }

        @Override
        public Identifier id() {
            if (this.textureId == null) {
                int[] obj = this.pixels();
                NativeImage nativeImage = new NativeImage(512, 128, true);

                for (int i = 0; i < 128; i++) {
                    for (int i2 = 0; i2 < 512; i2++) {
                        nativeImage.setPixel(i2, i, obj[i * 512 + i2]);
                    }
                }

                this.textureId = Identifier.fromNamespaceAndPath("veylance", "cosmetics/knife_" + this.skinId);
                Minecraft.getInstance().getTextureManager().register(this.textureId, new DynamicTexture(makeSupplier10(this), nativeImage));
            }

            return this.textureId;
        }

        private String lmb_id_0() {
            return "Veylance knife skin " + this.skinId;
        }

        public static Supplier<String> makeSupplier10(ProceduralKnifeModels.Tex tex) {
            return new ProceduralKnifeModels.Tex.SupplierHandler4(tex);
        }

        public static String readValue746(ProceduralKnifeModels.Tex tex) {
            return tex.lmb_id_0();
        }

        public static final class SupplierHandler4 implements Supplier {
            private final ProceduralKnifeModels.Tex capture0;

            public SupplierHandler4(ProceduralKnifeModels.Tex tex) {
                this.capture0 = tex;
            }

            @Override
            public Object get() {
                return ProceduralKnifeModels.Tex.readValue746(this.capture0);
            }
        }
    }
}
