package ru.veylance.client.gui;
import ru.veylance.client.util.CrystalFovPulse;
import ru.veylance.client.module.visuals.CrystalGlowModule;
import ru.veylance.client.module.ModuleRegistry;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Snippet;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import com.mojang.renderpearl.api.vertex.VertexFormat.Builder;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.rendering.v1.SubmitRenderPhases;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer.Submit;
import net.minecraft.client.renderer.oit.OitPipelineSet;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.veylance.client.util.RecordSupport;

public final class CrystalBurstRenderer {
    public static final int count1233 = 24;
    public static final int count1234 = 1096;
    public static final float ratio1697 = 1.2F;
    private static final long stamp490 = 800000000L;
    private static final long stamp491 = 1200000000L;
    private static final int count1235 = 128;
    private static final int count1236 = 64;
    private static final int count1237 = 20;
    private static final int count1238 = 64;
    private static final double coord376 = 0.0625;
    private static final double coord377 = Math.PI * 2;
    private static final ArrayDeque arrayDeque20;
    private static final ArrayDeque arrayDeque21;
    private static final ArrayDeque arrayDeque22;
    private static final LinkedHashMap table110;
    private static ClientLevel level10;
    private static List entries156;
    private static int count1239;
    private static int count1240;
    private static long stamp492;
    private static final ArrayList entries157;
    private static final int count1241 = 600;
    private static final float ratio1698 = 16.0F;
    private static long stamp493;
    private static final MutableBlockPos mutableBlockPos10;

    private CrystalBurstRenderer() {
    }

    public static int computeIndex166() {
        return arrayDeque22.size();
    }

    public static int computeIndex170() {
        return arrayDeque20.size();
    }

    public static int computeIndex169() {
        return arrayDeque21.size();
    }

    public static int computeIndex167() {
        return count1239;
    }

    public static int computeIndex168() {
        return count1240;
    }

    public static long computeKey26() {
        return stamp492;
    }

    public static void update205(Minecraft mc) {
        update204(mc.level);
        CrystalGlowModule crystalGlowModule = (CrystalGlowModule)ModuleRegistry.INSTANCE.getByClass(CrystalGlowModule.class);
        if (isValid42(crystalGlowModule) && !arrayDeque20.isEmpty()) {
            long obj = System.nanoTime();
            double d = crystalGlowModule.resolveSliderSetting28().getValue().intValue();
            Vec3 vec = mc.gameRenderer.mainCamera().position();
            Iterator it = arrayDeque20.iterator();

            while (it.hasNext()) {
                CrystalBurstRenderer.RemovedCrystal obj2 = (CrystalBurstRenderer.RemovedCrystal)it.next();
                if (obj - CrystalBurstRenderer.RemovedCrystal.readTime(obj2) >= 120000000L) {
                    it.remove();
                    if (!table110.containsKey(CrystalBurstRenderer.RemovedCrystal.readUuid(obj2))
                        && !(CrystalBurstRenderer.RemovedCrystal.readCenter(obj2).distanceToSqr(vec) > d * d)) {
                        confirm(obj2, obj, crystalGlowModule);
                    }
                }
            }
        }
    }

    public static void update202(ClientLevel level2, int i, RemovalReason removalReason) {
        if (level2 == Minecraft.getInstance().level) {
            update204(level2);
            CrystalGlowModule crystalGlowModule = (CrystalGlowModule)ModuleRegistry.INSTANCE.getByClass(CrystalGlowModule.class);
            if (isValid42(crystalGlowModule) && (removalReason == RemovalReason.KILLED || removalReason == RemovalReason.DISCARDED) && level2.getEntity(i) instanceof EndCrystal endCrystal) {
                long obj4 = System.nanoTime();
                process370(obj4);
                if (!table110.containsKey(endCrystal.getUUID())) {
                    Vec3 obj = endCrystal.position();
                    if (check332(obj)) {
                        Vec3 obj2 = obj.add(0.0, 2.0F + EndCrystalRenderer.getY(endCrystal.time), 0.0);
                        CrystalBurstRenderer.RemovedCrystal removedCrystal = new CrystalBurstRenderer.RemovedCrystal(i, endCrystal.getUUID(), obj, obj2, obj4);
                        Iterator it = arrayDeque21.iterator();

                        while (it.hasNext()) {
                            CrystalBurstRenderer.PendingBlast obj3 = (CrystalBurstRenderer.PendingBlast)it.next();
                            if (CrystalBurstRenderer.PendingBlast.readId(obj3) == i
                                && CrystalBurstRenderer.PendingBlast.readUuid2(obj3).equals(endCrystal.getUUID())
                                && CrystalBurstRenderer.PendingBlast.readBase4(obj3).distanceToSqr(obj) <= 0.0625) {
                                it.remove();
                                confirm(removedCrystal, obj4, crystalGlowModule);
                                return;
                            }
                        }

                        arrayDeque20.removeIf(makePredicate61(endCrystal));
                        arrayDeque20.addLast(removedCrystal);

                        while (arrayDeque20.size() > 128) {
                            arrayDeque20.removeFirst();
                        }
                    }
                }
            }
        }
    }

    public static boolean check333(ClientLevel level2, ClientboundExplodePacket clientboundExplodePacket) {
        if (level2 != null && level2 == Minecraft.getInstance().level) {
            update204(level2);
            CrystalGlowModule crystalGlowModule = (CrystalGlowModule)ModuleRegistry.INSTANCE.getByClass(CrystalGlowModule.class);
            Vec3 vec = clientboundExplodePacket.center();
            if (isValid42(crystalGlowModule)
                && check332(vec)
                && Float.isFinite(clientboundExplodePacket.radius())
                && !(clientboundExplodePacket.radius() < 3.0F)
                && !(clientboundExplodePacket.radius() > 12.0F)
                && crystalGlowModule.resolveSliderSetting29().getValue() > 0) {
                long obj = System.nanoTime();
                process370(obj);
                double d = crystalGlowModule.resolveSliderSetting28().getValue().intValue();
                Vec3 vec2 = Minecraft.getInstance().gameRenderer.mainCamera().position();

                for (CrystalBurstRenderer.Burst burst : (Iterable<CrystalBurstRenderer.Burst>)(Object)(arrayDeque22)) {
                    if (CrystalBurstRenderer.Burst.readBase5(burst).distanceToSqr(vec) <= 0.0625
                        && CrystalBurstRenderer.Burst.readCenter2(burst).distanceToSqr(vec2) <= d * d) {
                        return true;
                    }
                }

                CrystalBurstRenderer.RemovedCrystal obj4 = null;
                double d2 = 0.0625;

                for (CrystalBurstRenderer.RemovedCrystal removedCrystal : (Iterable<CrystalBurstRenderer.RemovedCrystal>)(Object)(arrayDeque20)) {
                    double obj2 = CrystalBurstRenderer.RemovedCrystal.readBase6(removedCrystal).distanceToSqr(vec);
                    if (obj2 <= d2 && !table110.containsKey(CrystalBurstRenderer.RemovedCrystal.readUuid(removedCrystal))) {
                        obj4 = removedCrystal;
                        d2 = obj2;
                    }
                }

                if (obj4 != null) {
                    arrayDeque20.remove(obj4);
                    if (CrystalBurstRenderer.RemovedCrystal.readCenter(obj4).distanceToSqr(vec2) > d * d) {
                        return false;
                    }

                    confirm(obj4, obj, crystalGlowModule);
                    return true;
                } else {
                    EndCrystal obj5 = null;

                    for (Entity entity : level2.entitiesForRendering()) {
                        if (entity instanceof EndCrystal endCrystal && !endCrystal.isRemoved() && !table110.containsKey(endCrystal.getUUID())) {
                            double obj3 = endCrystal.position().distanceToSqr(vec);
                            if (obj3 <= d2) {
                                d2 = obj3;
                                obj5 = endCrystal;
                            }
                        }
                    }

                    if (obj5 == null) {
                        return false;
                    }

                    if (obj5.position().add(0.0, 2.0F + EndCrystalRenderer.getY(obj5.time), 0.0).distanceToSqr(vec2) > d * d) {
                        return false;
                    }

                    UUID uuid = obj5.getUUID();
                    arrayDeque21.removeIf(makePredicate62(uuid));
                    arrayDeque21.addLast(new CrystalBurstRenderer.PendingBlast(obj5.getId(), uuid, vec, obj));

                    while (arrayDeque21.size() > 64) {
                        arrayDeque21.removeFirst();
                    }

                    return true;
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private static void confirm(CrystalBurstRenderer.RemovedCrystal removedCrystal, long l, CrystalGlowModule crystalGlowModule) {
        if (table110.putIfAbsent(CrystalBurstRenderer.RemovedCrystal.readUuid(removedCrystal), l) == null) {
            while (table110.size() > 128) {
                table110.remove(table110.keySet().iterator().next());
            }

            for (CrystalBurstRenderer.Burst burst : (Iterable<CrystalBurstRenderer.Burst>)(Object)(arrayDeque22)) {
                if (l - CrystalBurstRenderer.Burst.readStart(burst) < 25000000L
                    && CrystalBurstRenderer.Burst.readBase5(burst).distanceToSqr(CrystalBurstRenderer.RemovedCrystal.readBase6(removedCrystal)) < 0.01) {
                    return;
                }
            }

            double obj2 = crystalGlowModule.resolveSliderSetting28().getValue().intValue();
            Camera camera = Minecraft.getInstance().gameRenderer.mainCamera();
            if (!(camera.position().distanceToSqr(CrystalBurstRenderer.RemovedCrystal.readCenter(removedCrystal)) > obj2 * obj2)) {
                arrayDeque22.addLast(
                    new CrystalBurstRenderer.Burst(
                        CrystalBurstRenderer.RemovedCrystal.readUuid(removedCrystal),
                        CrystalBurstRenderer.RemovedCrystal.readBase6(removedCrystal),
                        CrystalBurstRenderer.RemovedCrystal.readCenter(removedCrystal),
                        l,
                        CrystalBurstRenderer.RemovedCrystal.readUuid(removedCrystal).hashCode()
                    )
                );

                while (arrayDeque22.size() > 24) {
                    arrayDeque22.removeFirst();
                }

                process371(
                    CrystalBurstRenderer.RemovedCrystal.readCenter(removedCrystal),
                    CrystalBurstRenderer.RemovedCrystal.readUuid(removedCrystal).hashCode(),
                    crystalGlowModule.resolveSliderSetting27().getValue().intValue() / 100.0F
                );
                if (crystalGlowModule.resolveBooleanSetting34().getValue()) {
                    double obj = Math.sqrt(camera.position().distanceToSqr(CrystalBurstRenderer.RemovedCrystal.readCenter(removedCrystal)));
                    float f = (float)Math.max(0.0, Math.min(1.0, (24.0 - obj) / 20.0));
                    if (f > 0.02F) {
                        CrystalFovPulse.trigger(f);
                    }
                }

                stamp492++;
            }
        }
    }

    private static void process371(Vec3 vec, int i, float f) {
        for (int i2 = 0; i2 < 20 && entries157.size() < 600; i2++) {
            float obj = interpolate44(i + i2 * 97) * (float) (Math.PI * 2);
            float f2 = interpolate44(i + i2 * 97 + 17) * 1.6F - 0.45F;
            float f3 = (float)Math.sqrt(Math.max(0.06, 1.0F - f2 * f2));
            float f4 = (4.5F + interpolate44(i + i2 * 97 + 47) * 5.5F) * (0.6F + 0.4F * f);
            CrystalBurstRenderer.Piece piece = new CrystalBurstRenderer.Piece();
            piece.coord373 = vec.x;
            piece.coord374 = vec.y;
            piece.coord375 = vec.z;
            piece.ratio1689 = (float)Math.cos(obj) * f3 * f4;
            piece.ratio1690 = f2 * f4 + 3.5F;
            piece.ratio1691 = (float)Math.sin(obj) * f3 * f4;
            piece.ratio1693 = (6.0F + interpolate44(i + i2 * 97 + 5) * 10.0F) * (i2 % 2 == 0 ? 1 : -1);
            piece.ratio1692 = obj;
            piece.ratio1694 = (0.07F + interpolate44(i + i2 * 97 + 29) * 0.07F) * f;
            piece.ratio1696 = 1.6F + interpolate44(i + i2 * 97 + 61) * 1.1F;
            piece.count1232 = i + i2;
            entries157.add(piece);
        }
    }

    private static void update203(ClientLevel level) {
        long obj = System.nanoTime();
        float f = stamp493 == 0L ? 0.016666668F : Math.min(0.05F, (float)(obj - stamp493) / 1.0E9F);
        stamp493 = obj;
        entries157.removeIf(makePredicate63(f));
        float f2 = (float)Math.exp(-f * 0.8);

        for (CrystalBurstRenderer.Piece piece : (Iterable<CrystalBurstRenderer.Piece>)(Object)(entries157)) {
            piece.ratio1689 *= f2;
            piece.ratio1691 *= f2;
            piece.ratio1690 = piece.ratio1690 * f2 - 16.0F * f;
            boolean flag = false;

            for (int i = 0; i < 3; i++) {
                double obj2 = i == 0 ? piece.coord373 : (i == 1 ? piece.coord374 : piece.coord375);
                float f3 = i == 0 ? piece.ratio1689 : (i == 1 ? piece.ratio1690 : piece.ratio1691);
                double d = obj2 + f3 * f;
                if (i == 0) {
                    piece.coord373 = d;
                } else if (i == 1) {
                    piece.coord374 = d;
                } else {
                    piece.coord375 = d;
                }

                if (check334(level, piece.coord373, piece.coord374 - (i == 1 ? piece.ratio1694 : 0.0F), piece.coord375)) {
                    if (i == 0) {
                        piece.coord373 = obj2;
                        piece.ratio1689 *= -0.45F;
                    } else if (i == 1) {
                        piece.coord374 = obj2;
                        flag = piece.ratio1690 < 0.0F;
                        piece.ratio1690 *= -0.42F;
                        if (Math.abs(piece.ratio1690) < 0.9F) {
                            piece.ratio1690 = 0.0F;
                        }
                    } else {
                        piece.coord375 = obj2;
                        piece.ratio1691 *= -0.45F;
                    }
                }
            }

            if (flag) {
                float obj3 = (float)Math.exp(-f * 3.2);
                piece.ratio1689 *= obj3;
                piece.ratio1691 *= obj3;
                piece.ratio1693 = piece.ratio1693 * (float)Math.exp(-f * 2.6);
            }

            piece.ratio1692 = piece.ratio1692 + piece.ratio1693 * f;
        }
    }

    private static boolean check334(ClientLevel level, double d, double d2, double d3) {
        mutableBlockPos10.set(Mth.floor(d), Mth.floor(d2), Mth.floor(d3));
        VoxelShape collisionShape = level.getBlockState(mutableBlockPos10).getCollisionShape(level, mutableBlockPos10);
        if (collisionShape.isEmpty()) {
            return false;
        }

        AABB obj = collisionShape.bounds();
        double d4 = d - mutableBlockPos10.getX();
        double d5 = d2 - mutableBlockPos10.getY();
        double d6 = d3 - mutableBlockPos10.getZ();
        return d4 >= obj.minX && d4 <= obj.maxX && d5 >= obj.minY && d5 <= obj.maxY && d6 >= obj.minZ && d6 <= obj.maxZ;
    }

    public static void reset44(LevelExtractionContext levelExtractionContext, CrystalGlowModule crystalGlowModule) {
        update204(Minecraft.getInstance().level);
        count1240 = 0;
        count1239 = 0;
        if (level10 != null && levelExtractionContext.level() == level10) {
            long obj = System.nanoTime();
            process370(obj);
            if (!isValid42(crystalGlowModule)) {
                arrayDeque20.clear();
                arrayDeque21.clear();
            }

            float obj2 = crystalGlowModule.compute207();
            update203(level10);
            if (!(obj2 <= 0.002F) && (!arrayDeque22.isEmpty() || !entries157.isEmpty())) {
                float obj3 = crystalGlowModule.resolveSliderSetting27().getValue().intValue() / 100.0F;
                float f = crystalGlowModule.resolveSliderSetting30().getValue().intValue() / 100.0F * obj2;
                float f2 = crystalGlowModule.resolveSliderSetting29().getValue().intValue() / 100.0F;
                if (f2 <= 0.001F) {
                    entries156 = List.of();
                } else {
                    boolean obj4 = crystalGlowModule.check306();
                    int i = ((CrystalGlowModule)ModuleRegistry.INSTANCE.getByClass(CrystalGlowModule.class)).getColors()[0];
                    ArrayList list = new ArrayList(arrayDeque22.size());

                    for (CrystalBurstRenderer.Burst burst : (Iterable<CrystalBurstRenderer.Burst>)(Object)(arrayDeque22)) {
                        float obj5 = Mth.clamp((float)(obj - CrystalBurstRenderer.Burst.readStart(burst)) / 1.2E9F, 0.0F, 1.0F);
                        float f3 = (float)Math.pow(1.0F - obj5, 1.5);
                        list.add(
                            new CrystalBurstRenderer.FrameBurst(
                                CrystalBurstRenderer.Burst.readBase5(burst),
                                CrystalBurstRenderer.Burst.readCenter2(burst),
                                obj5,
                                obj3,
                                f * f3,
                                f2,
                                i,
                                obj4,
                                CrystalBurstRenderer.Burst.readSeed(burst)
                            )
                        );
                        if (crystalGlowModule.resolveBooleanSetting36().getValue() && obj5 < 1.0F) {
                            float obj6 = 1.0F - (1.0F - obj5) * (1.0F - obj5) * (1.0F - obj5);
                            ScreenDistortionRenderer.apply32(
                                CrystalBurstRenderer.Burst.readCenter2(burst),
                                (0.6 + obj6 * 7.5) * obj3,
                                (0.5 + obj5 * 1.2) * obj3,
                                Math.pow(1.0F - obj5, 1.3) * 1.5 * obj2,
                                (1.0F - obj5) * 0.7
                            );
                        }
                    }

                    entries156 = List.copyOf(list);
                }
            } else {
                entries156 = List.of();
            }
        } else {
            entries156 = List.of();
        }
    }

    public static void process372(LevelRenderContext levelRenderContext, CrystalGlowModule crystalGlowModule) {
        if ((!entries156.isEmpty() || !entries157.isEmpty()) && level10 == Minecraft.getInstance().level) {
            Vec3 pos = levelRenderContext.levelState().cameraRenderState.pos;
            Vector3f vector3f = new Vector3f(1.0F, 0.0F, 0.0F).rotate(levelRenderContext.levelState().cameraRenderState.orientation);
            Vector3f vector3f2 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(levelRenderContext.levelState().cameraRenderState.orientation);
            Vec3 vec3 = new Vec3(vector3f.x, vector3f.y, vector3f.z);
            Vec3 vec32 = new Vec3(vector3f2.x, vector3f2.y, vector3f2.z);
            Vec3 vec = vec3.cross(vec32).normalize();
            CrystalBurstRenderer.Mesh mesh = new CrystalBurstRenderer.Mesh(entries156.size() * 1152 + entries157.size() * 20);
            double d = crystalGlowModule.resolveSliderSetting28().getValue().intValue();

            for (CrystalBurstRenderer.FrameBurst frameBurst : (Iterable<CrystalBurstRenderer.FrameBurst>)(Object)(entries156)) {
                if (!(CrystalBurstRenderer.FrameBurst.readCenter3(frameBurst).distanceToSqr(pos) > d * d)
                    && !(CrystalBurstRenderer.FrameBurst.readAlpha(frameBurst) < 0.002F)) {
                    process368(mesh, frameBurst, pos, vec3, vec32, vec);
                    count1239++;
                }
            }

            if (!entries157.isEmpty()) {
                float obj = (crystalGlowModule.check306() ? 8 : 0) + Mth.clamp(crystalGlowModule.resolveSliderSetting29().getValue().intValue() / 100.0F, 0.0F, 2.0F) * 0.1F;
                process369(
                    mesh,
                    pos,
                    vec,
                    ((CrystalGlowModule)ModuleRegistry.INSTANCE.getByClass(CrystalGlowModule.class)).getColors()[0],
                    crystalGlowModule.resolveSliderSetting30().getValue().intValue() / 100.0F * crystalGlowModule.compute207(),
                    obj
                );
            }

            if (CrystalBurstRenderer.Mesh.readValue941(mesh) >= 4) {
                count1240 = CrystalBurstRenderer.Mesh.readValue941(mesh);
                CustomGeometryRenderer customGeometryRenderer = makeCustomGeometryRenderer13(mesh);
                PoseStack poseStack2 = levelRenderContext.poseStack();
                if (!Minecraft.getInstance().options.improvedTransparency().get()) {
                    levelRenderContext.submitNodeCollector()
                        .submitCustom(SubmitRenderPhases.AFTER_TERRAIN, new Submit(poseStack2.last().copy(), CrystalBurstRenderer.Pipelines.readValue942(), customGeometryRenderer));
                } else {
                    levelRenderContext.submitNodeCollector().submitCustomGeometry(poseStack2, CrystalBurstRenderer.Pipelines.readValue942(), customGeometryRenderer);
                }
            }
        }
    }

    private static void process368(CrystalBurstRenderer.Mesh mesh, CrystalBurstRenderer.FrameBurst frameBurst, Vec3 vec, Vec3 vec2, Vec3 vec3, Vec3 vec4) {
        Vec3 obj = CrystalBurstRenderer.FrameBurst.readCenter3(frameBurst).subtract(vec);
        float f = CrystalBurstRenderer.FrameBurst.readAge(frameBurst);
        float f2 = CrystalBurstRenderer.FrameBurst.readScale2(frameBurst);
        float f3 = (CrystalBurstRenderer.FrameBurst.readRainbow(frameBurst) ? 8 : 0)
            + Mth.clamp(CrystalBurstRenderer.FrameBurst.readEnergy(frameBurst), 0.0F, 2.0F) * 0.1F;
        int i = CrystalBurstRenderer.FrameBurst.readColor(frameBurst);
        float f4 = (float)Math.exp(-f * 7.5F);
        CrystalBurstRenderer.Mesh.writeValue586(
            mesh, obj, vec2, vec3, (0.4F + f * 1.9F) * f2, color(i, CrystalBurstRenderer.FrameBurst.readAlpha(frameBurst) * f4), f, f3
        );
        CrystalBurstRenderer.Mesh.writeValue586(
            mesh,
            obj,
            vec2,
            vec3,
            (1.05F + f * 2.6F) * f2,
            color(i, CrystalBurstRenderer.FrameBurst.readAlpha(frameBurst) * f4 * 0.49F),
            f,
            f3
        );
        float f5 = 1.0F - (float)Math.exp(-f * 5.0F);
        CrystalBurstRenderer.Mesh.writeValue587(
            mesh, obj, (0.18F + f5 * 3.1F) * f2, color(i, CrystalBurstRenderer.FrameBurst.readAlpha(frameBurst) * 0.62F), f, f3 + 4.0F
        );
        CrystalBurstRenderer.Mesh.writeValue588(
            mesh,
            CrystalBurstRenderer.FrameBurst.readBase7(frameBurst).subtract(vec).add(0.0, 0.16 * f2, 0.0),
            new Vec3(1.0, 0.0, 0.0),
            new Vec3(0.0, 0.0, 1.0),
            (0.16F + f5 * 4.6F) * f2,
            (0.13F + f * 0.15F) * f2,
            color(i, CrystalBurstRenderer.FrameBurst.readAlpha(frameBurst) * 0.94F),
            f,
            f3 + 1.0F
        );
        CrystalBurstRenderer.Mesh.writeValue588(
            mesh,
            obj,
            vec2,
            vec3,
            (0.15F + f5 * 3.4F) * f2,
            (0.065F + f * 0.1F) * f2,
            color(i, CrystalBurstRenderer.FrameBurst.readAlpha(frameBurst) * 0.85F),
            f,
            f3 + 1.0F
        );

        for (int i2 = 0; i2 < 12; i2++) {
            double obj2 = i2 * (Math.PI * 2) / 12.0 + interpolate44(CrystalBurstRenderer.FrameBurst.readSeed2(frameBurst) + i2 * 71) * 0.18 + f * 0.2;
            Vec3 vec5 = vec2.scale(Math.cos(obj2)).add(vec3.scale(Math.sin(obj2)));
            float f6 = (0.65F + interpolate44(CrystalBurstRenderer.FrameBurst.readSeed2(frameBurst) + i2 * 71 + 41) * 0.9F + f * 1.2F) * f2;
            CrystalBurstRenderer.Mesh.writeValue589(
                mesh,
                obj.add(vec5.scale(0.09 * f2)),
                obj.add(vec5.scale(f6)),
                vec4,
                0.032F * f2,
                color(i, CrystalBurstRenderer.FrameBurst.readAlpha(frameBurst) * f4 * 0.86F),
                f,
                f3 + 5.0F
            );
        }
    }

    private static void process369(CrystalBurstRenderer.Mesh mesh, Vec3 vec, Vec3 vec2, int i, float f, float f2) {
        for (CrystalBurstRenderer.Piece piece : (Iterable<CrystalBurstRenderer.Piece>)(Object)(entries157)) {
            float obj = piece.ratio1695 / piece.ratio1696;
            float f3 = f * (1.0F - interpolate45(obj));
            if (!(f3 < 0.004F)) {
                Vec3 vec3 = new Vec3(piece.coord373 - vec.x, piece.coord374 - vec.y, piece.coord375 - vec.z);
                float f4 = piece.ratio1694 * (1.0F - obj * 0.35F);
                CrystalBurstRenderer.Mesh.writeValue590(mesh, vec3, f4, piece.ratio1692, color(i, f3 * 0.94F), Math.min(obj, 0.99F), f2 + 2.0F);
                float f5 = (float)Math.sqrt(piece.ratio1689 * piece.ratio1689 + piece.ratio1690 * piece.ratio1690 + piece.ratio1691 * piece.ratio1691);
                if (f5 > 2.5F) {
                    Vec3 obj2 = new Vec3(-piece.ratio1689, -piece.ratio1690, -piece.ratio1691).scale(0.035);
                    CrystalBurstRenderer.Mesh.writeValue589(
                        mesh,
                        vec3.add(obj2),
                        vec3,
                        vec2,
                        f4 * 0.55F,
                        color(i, f3 * 0.8F * Math.min(1.0F, (f5 - 2.5F) / 4.0F)),
                        Math.min(obj, 0.99F),
                        f2 + 3.0F
                    );
                }
            }
        }
    }

    private static float interpolate45(float f) {
        float obj = Mth.clamp((f - 0.7F) / 0.3F, 0.0F, 1.0F);
        return obj * obj * (3.0F - 2.0F * obj);
    }

    private static boolean isValid42(CrystalGlowModule crystalGlowModule) {
        return crystalGlowModule != null && crystalGlowModule.isEnabled() && crystalGlowModule.resolveBooleanSetting35().getValue();
    }

    private static boolean check332(Vec3 vec) {
        return vec != null && Double.isFinite(vec.x) && Double.isFinite(vec.y) && Double.isFinite(vec.z);
    }

    private static void update204(ClientLevel level) {
        if (level10 != level) {
            level10 = level;
            arrayDeque20.clear();
            arrayDeque21.clear();
            arrayDeque22.clear();
            table110.clear();
            entries157.clear();
            entries156 = List.of();
            count1240 = 0;
            count1239 = 0;
        }
    }

    private static void process370(long l) {
        arrayDeque20.removeIf(makePredicate64(l));
        arrayDeque21.removeIf(makePredicate65(l));
        arrayDeque22.removeIf(makePredicate66(l));
        table110.entrySet().removeIf(makePredicate67(l));
    }

    private static float interpolate44(int i) {
        int obj = i ^ i >>> 16;
        obj *= 2146121005;
        obj ^= obj >>> 15;
        obj *= -2073254261;
        obj ^= obj >>> 16;
        return (obj >>> 8) / 1.6777216E7F;
    }

    private static int color(int i, float f) {
        return Mth.clamp(Math.round(f * 255.0F), 0, 255) << 24 | i;
    }

    private static Identifier id(String str) {
        return Identifier.fromNamespaceAndPath("veylance", str);
    }

    private static boolean lmb_prune_3(long l, Entry entry) {
        return l - (Long)entry.getValue() > 2000000000L;
    }

    private static boolean lmb_prune_2(long l, CrystalBurstRenderer.Burst burst) {
        return l - CrystalBurstRenderer.Burst.readStart(burst) >= 1200000000L;
    }

    private static boolean lmb_prune_1(long l, CrystalBurstRenderer.PendingBlast pendingBlast) {
        return l - CrystalBurstRenderer.PendingBlast.readTime2(pendingBlast) > 800000000L;
    }

    private static boolean lmb_prune_0(long l, CrystalBurstRenderer.RemovedCrystal removedCrystal) {
        return l - CrystalBurstRenderer.RemovedCrystal.readTime(removedCrystal) > 800000000L;
    }

    private static void lmb_submit_0(CrystalBurstRenderer.Mesh mesh, Pose pose, VertexConsumer vertexConsumer) {
        for (int i = 0; i < CrystalBurstRenderer.Mesh.readValue941(mesh); i++) {
            int obj = i * 3;
            int i2 = i * 2;
            vertexConsumer.addVertex(
                    pose,
                    CrystalBurstRenderer.Mesh.readValue945(mesh)[obj],
                    CrystalBurstRenderer.Mesh.readValue945(mesh)[obj + 1],
                    CrystalBurstRenderer.Mesh.readValue945(mesh)[obj + 2]
                )
                .setUv(CrystalBurstRenderer.Mesh.readValue946(mesh)[i2], CrystalBurstRenderer.Mesh.readValue946(mesh)[i2 + 1])
                .setColor(CrystalBurstRenderer.Mesh.readValue947(mesh)[i])
                .setUv3(CrystalBurstRenderer.Mesh.readValue948(mesh)[i], CrystalBurstRenderer.Mesh.readValue949(mesh)[i])
                .setNormal(
                    pose,
                    CrystalBurstRenderer.Mesh.readValue950(mesh)[obj],
                    CrystalBurstRenderer.Mesh.readValue950(mesh)[obj + 1],
                    CrystalBurstRenderer.Mesh.readValue950(mesh)[obj + 2]
                );
        }
    }

    private static boolean lmb_stepPieces_0(float f, CrystalBurstRenderer.Piece piece) {
        return (piece.ratio1695 += f) >= piece.ratio1696;
    }

    private static boolean lmb_onExplosion_0(UUID uuid, CrystalBurstRenderer.PendingBlast pendingBlast) {
        return CrystalBurstRenderer.PendingBlast.readUuid2(pendingBlast).equals(uuid);
    }

    private static boolean lmb_onRemoved_0(EndCrystal endCrystal, CrystalBurstRenderer.RemovedCrystal removedCrystal) {
        return CrystalBurstRenderer.RemovedCrystal.readUuid(removedCrystal).equals(endCrystal.getUUID());
    }

    public static Predicate<CrystalBurstRenderer.RemovedCrystal> makePredicate61(EndCrystal endCrystal) {
        return (_p0) -> CrystalBurstRenderer.readValue175(endCrystal, (CrystalBurstRenderer.RemovedCrystal)_p0);
    }

    public static Predicate<CrystalBurstRenderer.PendingBlast> makePredicate62(UUID uuid) {
        return (_p0) -> CrystalBurstRenderer.readValue176(uuid, (CrystalBurstRenderer.PendingBlast)_p0);
    }

    public static Predicate<CrystalBurstRenderer.Piece> makePredicate63(float f) {
        return (_p0) -> CrystalBurstRenderer.readValue177(f, (CrystalBurstRenderer.Piece)_p0);
    }

    public static CustomGeometryRenderer makeCustomGeometryRenderer13(CrystalBurstRenderer.Mesh mesh) {
        return (_p0, _p1) -> { CrystalBurstRenderer.writeValue111(mesh, _p0, _p1); };
    }

    public static Predicate<CrystalBurstRenderer.RemovedCrystal> makePredicate64(long l) {
        return (_p0) -> CrystalBurstRenderer.readValue178(l, (CrystalBurstRenderer.RemovedCrystal)_p0);
    }

    public static Predicate<CrystalBurstRenderer.PendingBlast> makePredicate65(long l) {
        return (_p0) -> CrystalBurstRenderer.readValue179(l, (CrystalBurstRenderer.PendingBlast)_p0);
    }

    public static Predicate<CrystalBurstRenderer.Burst> makePredicate66(long l) {
        return (_p0) -> CrystalBurstRenderer.readValue180(l, (CrystalBurstRenderer.Burst)_p0);
    }

    public static Predicate<Entry> makePredicate67(long l) {
        return (_p0) -> CrystalBurstRenderer.readValue181(l, (Entry)_p0);
    }

    public static Identifier readValue985(String str) {
        return id(str);
    }

    public static boolean readValue175(EndCrystal endCrystal, CrystalBurstRenderer.RemovedCrystal removedCrystal) {
        return lmb_onRemoved_0(endCrystal, removedCrystal);
    }

    public static boolean readValue176(UUID uuid, CrystalBurstRenderer.PendingBlast pendingBlast) {
        return lmb_onExplosion_0(uuid, pendingBlast);
    }

    public static boolean readValue177(float f, CrystalBurstRenderer.Piece piece) {
        return lmb_stepPieces_0(f, piece);
    }

    public static void writeValue111(CrystalBurstRenderer.Mesh mesh, Pose pose, VertexConsumer vertexConsumer) {
        lmb_submit_0(mesh, pose, vertexConsumer);
    }

    public static boolean readValue178(long l, CrystalBurstRenderer.RemovedCrystal removedCrystal) {
        return lmb_prune_0(l, removedCrystal);
    }

    public static boolean readValue179(long l, CrystalBurstRenderer.PendingBlast pendingBlast) {
        return lmb_prune_1(l, pendingBlast);
    }

    public static boolean readValue180(long l, CrystalBurstRenderer.Burst burst) {
        return lmb_prune_2(l, burst);
    }

    public static boolean readValue181(long l, Entry entry) {
        return lmb_prune_3(l, entry);
    }

    static {
        ArrayDeque arrayDeque = new ArrayDeque();
        arrayDeque20 = arrayDeque;
        ArrayDeque arrayDeque2 = new ArrayDeque();
        arrayDeque21 = arrayDeque2;
        ArrayDeque arrayDeque3 = new ArrayDeque();
        arrayDeque22 = arrayDeque3;
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        table110 = linkedHashMap;
        List list = List.of();
        entries156 = list;
        ArrayList arrayList = new ArrayList();
        entries157 = arrayList;
        MutableBlockPos mutableBlockPos = new MutableBlockPos();
        mutableBlockPos10 = mutableBlockPos;
    }

    public record Burst(UUID uuid, Vec3 base, Vec3 center, long start, int seed) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, CrystalBurstRenderer.Burst.class, "uuid;base;center;start;seed", "1:uuid\n1:base\n1:center\n1:start\n1:seed");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, CrystalBurstRenderer.Burst.class, "uuid;base;center;start;seed", "1:uuid\n1:base\n1:center\n1:start\n1:seed");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this, obj, CrystalBurstRenderer.Burst.class, "uuid;base;center;start;seed", "1:uuid\n1:base\n1:center\n1:start\n1:seed"
            );
        }

        public static Vec3 readBase5(CrystalBurstRenderer.Burst burst) {
            return burst.base;
        }

        public static Vec3 readCenter2(CrystalBurstRenderer.Burst burst) {
            return burst.center;
        }

        public static long readStart(CrystalBurstRenderer.Burst burst) {
            return burst.start;
        }

        public static int readSeed(CrystalBurstRenderer.Burst burst) {
            return burst.seed;
        }
    }

    public record FrameBurst(Vec3 base, Vec3 center, float age, float scale, float alpha, float energy, int color, boolean rainbow, int seed) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                CrystalBurstRenderer.FrameBurst.class,
                "base;center;age;scale;alpha;energy;color;rainbow;seed",
                "1:base\n1:center\n1:age\n1:scale\n1:alpha\n1:energy\n1:color\n1:rainbow\n1:seed"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                CrystalBurstRenderer.FrameBurst.class,
                "base;center;age;scale;alpha;energy;color;rainbow;seed",
                "1:base\n1:center\n1:age\n1:scale\n1:alpha\n1:energy\n1:color\n1:rainbow\n1:seed"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                CrystalBurstRenderer.FrameBurst.class,
                "base;center;age;scale;alpha;energy;color;rainbow;seed",
                "1:base\n1:center\n1:age\n1:scale\n1:alpha\n1:energy\n1:color\n1:rainbow\n1:seed"
            );
        }

        public static Vec3 readCenter3(CrystalBurstRenderer.FrameBurst frameBurst) {
            return frameBurst.center;
        }

        public static float readAlpha(CrystalBurstRenderer.FrameBurst frameBurst) {
            return frameBurst.alpha;
        }

        public static float readAge(CrystalBurstRenderer.FrameBurst frameBurst) {
            return frameBurst.age;
        }

        public static float readScale2(CrystalBurstRenderer.FrameBurst frameBurst) {
            return frameBurst.scale;
        }

        public static boolean readRainbow(CrystalBurstRenderer.FrameBurst frameBurst) {
            return frameBurst.rainbow;
        }

        public static float readEnergy(CrystalBurstRenderer.FrameBurst frameBurst) {
            return frameBurst.energy;
        }

        public static int readColor(CrystalBurstRenderer.FrameBurst frameBurst) {
            return frameBurst.color;
        }

        public static Vec3 readBase7(CrystalBurstRenderer.FrameBurst frameBurst) {
            return frameBurst.base;
        }

        public static int readSeed2(CrystalBurstRenderer.FrameBurst frameBurst) {
            return frameBurst.seed;
        }
    }

    public static final class Mesh {
        private float[] ratioArray173;
        private float[] ratioArray174;
        private float[] ratioArray175;
        private float[] ratioArray176;
        private float[] ratioArray177;
        private int[] countArray85;
        private int count1231;

        public Mesh(int i) {
            this.ratioArray173 = new float[i * 3];
            this.ratioArray174 = new float[i * 3];
            this.ratioArray175 = new float[i * 2];
            this.ratioArray176 = new float[i];
            this.ratioArray177 = new float[i];
            this.countArray85 = new int[i];
        }

        private void process373() {
            if (this.count1231 >= this.countArray85.length) {
                int obj = Math.max(64, this.countArray85.length * 2);
                this.ratioArray173 = Arrays.copyOf(this.ratioArray173, obj * 3);
                this.ratioArray174 = Arrays.copyOf(this.ratioArray174, obj * 3);
                this.ratioArray175 = Arrays.copyOf(this.ratioArray175, obj * 2);
                this.ratioArray176 = Arrays.copyOf(this.ratioArray176, obj);
                this.ratioArray177 = Arrays.copyOf(this.ratioArray177, obj);
                this.countArray85 = Arrays.copyOf(this.countArray85, obj);
            }
        }

        private void apply28(Vec3 vec, Vec3 vec2, Vec3 vec3, float f, int i, float f2, float f3) {
            Vec3 obj = vec2.cross(vec3).normalize();
            this.process378(vec.add(vec2.scale(-f)).add(vec3.scale(-f)), obj, 0.0F, 0.0F, i, f2, f3);
            this.process378(vec.add(vec2.scale(-f)).add(vec3.scale(f)), obj, 0.0F, 1.0F, i, f2, f3);
            this.process378(vec.add(vec2.scale(f)).add(vec3.scale(f)), obj, 1.0F, 1.0F, i, f2, f3);
            this.process378(vec.add(vec2.scale(f)).add(vec3.scale(-f)), obj, 1.0F, 0.0F, i, f2, f3);
        }

        private void process376(Vec3 vec, float f, int i, float f2, float f3) {
            for (int i2 = 0; i2 < 8; i2++) {
                double obj = i2 / 8.0;
                double d = (i2 + 1) / 8.0;

                for (int i3 = 0; i3 < 12; i3++) {
                    double obj2 = i3 / 12.0;
                    double d2 = (i3 + 1) / 12.0;
                    this.apply29(vec, f, obj2, obj, i, f2, f3);
                    this.apply29(vec, f, obj2, d, i, f2, f3);
                    this.apply29(vec, f, d2, d, i, f2, f3);
                    this.apply29(vec, f, d2, obj, i, f2, f3);
                }
            }
        }

        private void apply29(Vec3 vec, float f, double d, double d2, int i, float f2, float f3) {
            double obj = d2 * Math.PI;
            Vec3 vec3 = new Vec3(Math.cos(d * (Math.PI * 2)) * Math.sin(obj), Math.cos(obj), Math.sin(d * (Math.PI * 2)) * Math.sin(obj));
            this.process378(vec.add(vec3.scale(f)), vec3, (float)d, (float)d2, i, f2, f3);
        }

        private void process375(Vec3 vec, float f, float f2, int i, float f3, float f4) {
            Quaternionf obj = new Quaternionf().rotationZYX(f2 * 0.42F, f2, f2 * 0.71F);
            float[][] floats = new float[][]{{1.0F, 1.0F, 1.0F}, {-1.0F, -1.0F, 1.0F}, {-1.0F, 1.0F, -1.0F}, {1.0F, -1.0F, -1.0F}};
            Vec3[] vecArr = new Vec3[4];

            for (int i2 = 0; i2 < 4; i2++) {
                Vector3f obj2 = new Vector3f(floats[i2][0] * f * 0.65F, floats[i2][1] * f * 1.35F, floats[i2][2] * f * 0.65F).rotate(obj);
                vecArr[i2] = vec.add(obj2.x, obj2.y, obj2.z);
            }

            int[][] obj4 = new int[][]{{0, 2, 1}, {0, 1, 3}, {0, 3, 2}, {1, 2, 3}};

            for (int[] ints : obj4) {
                Vec3 obj3 = vecArr[ints[0]];
                Vec3 vec2 = vecArr[ints[1]];
                Vec3 vec3 = vecArr[ints[2]];
                Vec3 vec4 = vec2.subtract(obj3).cross(vec3.subtract(obj3)).normalize();
                this.process378(obj3, vec4, 0.0F, 0.0F, i, f3, f4);
                this.process378(vec2, vec4, 1.0F, 0.0F, i, f3, f4);
                this.process378(vec3, vec4, 0.5F, 1.0F, i, f3, f4);
                this.process378(vec3, vec4, 0.5F, 1.0F, i, f3, f4);
            }
        }

        private void ring(Vec3 vec, Vec3 vec2, Vec3 vec3, float f, float f2, int i, float f3, float f4) {
            for (int i2 = 0; i2 < 64; i2++) {
                double obj = i2 / 64.0;
                double d = (i2 + 1) / 64.0;
                Vec3 vec4 = vec2.scale(Math.cos(obj * (Math.PI * 2))).add(vec3.scale(Math.sin(obj * (Math.PI * 2))));
                Vec3 vec5 = vec2.scale(Math.cos(d * (Math.PI * 2))).add(vec3.scale(Math.sin(d * (Math.PI * 2))));
                this.process377(vec.add(vec4.scale(f - f2)), (float)obj, 0.0F, i, f3, f4);
                this.process377(vec.add(vec4.scale(f + f2)), (float)obj, 1.0F, i, f3, f4);
                this.process377(vec.add(vec5.scale(f + f2)), (float)d, 1.0F, i, f3, f4);
                this.process377(vec.add(vec5.scale(f - f2)), (float)d, 0.0F, i, f3, f4);
            }
        }

        private void process374(Vec3 vec, Vec3 vec2, Vec3 vec3, float f, int i, float f2, float f3) {
            Vec3 obj = vec2.subtract(vec);
            Vec3 vec4 = obj.cross(vec3);
            if (vec4.lengthSqr() < 1.0E-9) {
                vec4 = obj.cross(new Vec3(0.0, 1.0, 0.0));
            }

            if (!(vec4.lengthSqr() < 1.0E-9)) {
                vec4 = vec4.normalize().scale(f);
                this.process377(vec.subtract(vec4), 0.0F, 0.0F, i, f2, f3);
                this.process377(vec.add(vec4), 0.0F, 1.0F, i, f2, f3);
                this.process377(vec2.add(vec4), 1.0F, 1.0F, i, f2, f3);
                this.process377(vec2.subtract(vec4), 1.0F, 0.0F, i, f2, f3);
            }
        }

        private void process377(Vec3 vec, float f, float f2, int i, float f3, float f4) {
            this.process378(vec, new Vec3(0.0, 0.0, 1.0), f, f2, i, f3, f4);
        }

        private void process378(Vec3 vec, Vec3 vec2, float f, float f2, int i, float f3, float f4) {
            this.process373();
            int i2 = this.count1231 * 3;
            int i3 = this.count1231 * 2;
            this.ratioArray173[i2] = (float)vec.x;
            this.ratioArray173[i2 + 1] = (float)vec.y;
            this.ratioArray173[i2 + 2] = (float)vec.z;
            this.ratioArray174[i2] = (float)vec2.x;
            this.ratioArray174[i2 + 1] = (float)vec2.y;
            this.ratioArray174[i2 + 2] = (float)vec2.z;
            this.ratioArray175[i3] = f;
            this.ratioArray175[i3 + 1] = f2;
            this.ratioArray176[this.count1231] = f3;
            this.ratioArray177[this.count1231] = f4;
            this.countArray85[this.count1231++] = i;
        }

        public static int readValue941(CrystalBurstRenderer.Mesh mesh) {
            return mesh.count1231;
        }

        public static void writeValue586(CrystalBurstRenderer.Mesh mesh, Vec3 vec, Vec3 vec2, Vec3 vec3, float f, int i, float f2, float f3) {
            mesh.apply28(vec, vec2, vec3, f, i, f2, f3);
        }

        public static void writeValue587(CrystalBurstRenderer.Mesh mesh, Vec3 vec, float f, int i, float f2, float f3) {
            mesh.process376(vec, f, i, f2, f3);
        }

        public static void writeValue588(
            CrystalBurstRenderer.Mesh mesh, Vec3 vec, Vec3 vec2, Vec3 vec3, float f, float f2, int i, float f3, float f4
        ) {
            mesh.ring(vec, vec2, vec3, f, f2, i, f3, f4);
        }

        public static void writeValue589(CrystalBurstRenderer.Mesh mesh, Vec3 vec, Vec3 vec2, Vec3 vec3, float f, int i, float f2, float f3) {
            mesh.process374(vec, vec2, vec3, f, i, f2, f3);
        }

        public static void writeValue590(CrystalBurstRenderer.Mesh mesh, Vec3 vec, float f, float f2, int i, float f3, float f4) {
            mesh.process375(vec, f, f2, i, f3, f4);
        }

        public static float[] readValue945(CrystalBurstRenderer.Mesh mesh) {
            return mesh.ratioArray173;
        }

        public static float[] readValue946(CrystalBurstRenderer.Mesh mesh) {
            return mesh.ratioArray175;
        }

        public static int[] readValue947(CrystalBurstRenderer.Mesh mesh) {
            return mesh.countArray85;
        }

        public static float[] readValue948(CrystalBurstRenderer.Mesh mesh) {
            return mesh.ratioArray176;
        }

        public static float[] readValue949(CrystalBurstRenderer.Mesh mesh) {
            return mesh.ratioArray177;
        }

        public static float[] readValue950(CrystalBurstRenderer.Mesh mesh) {
            return mesh.ratioArray174;
        }
    }

    public record PendingBlast(int id, UUID uuid, Vec3 base, long time) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, CrystalBurstRenderer.PendingBlast.class, "id;uuid;base;time", "1:id\n1:uuid\n1:base\n1:time");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, CrystalBurstRenderer.PendingBlast.class, "id;uuid;base;time", "1:id\n1:uuid\n1:base\n1:time");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, CrystalBurstRenderer.PendingBlast.class, "id;uuid;base;time", "1:id\n1:uuid\n1:base\n1:time");
        }

        public static int readId(CrystalBurstRenderer.PendingBlast pendingBlast) {
            return pendingBlast.id;
        }

        public static UUID readUuid2(CrystalBurstRenderer.PendingBlast pendingBlast) {
            return pendingBlast.uuid;
        }

        public static Vec3 readBase4(CrystalBurstRenderer.PendingBlast pendingBlast) {
            return pendingBlast.base;
        }

        public static long readTime2(CrystalBurstRenderer.PendingBlast pendingBlast) {
            return pendingBlast.time;
        }
    }

    public static final class Piece {
        public double coord373;
        public double coord374;
        public double coord375;
        public float ratio1689;
        public float ratio1690;
        public float ratio1691;
        public float ratio1692;
        public float ratio1693;
        public float ratio1694;
        public float ratio1695;
        public float ratio1696;
        public int count1232;
    }

    public static final class Pipelines {
        private static final VertexFormat vertexFormat1;
        private static final RenderType renderType18;

        private Pipelines() {
        }

        private static RenderType create() {
            Snippet obj = RenderPipeline.builder()
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withVertexShader(CrystalBurstRenderer.readValue985("core/crystal_explosion"))
                .withFragmentShader(CrystalBurstRenderer.readValue985("core/crystal_explosion"))
                .withVertexBinding(0, vertexFormat1)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withCull(false)
                .buildSnippet();
            RenderPipeline renderPipeline = RenderPipeline.builder(obj)
                .withLocation(CrystalBurstRenderer.readValue985("pipeline/crystal_explosion"))
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withColorTargetState(new ColorTargetState(new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE)))
                .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
                .build();
            return RenderType.create(
                "veylance_crystal_explosion",
                RenderSetup.builder(renderPipeline)
                    .setOitPipelines(OitPipelineSet.builder("veylance_crystal_explosion", RenderPipeline.builder(obj).withShaderDefine("OIT_ADDITIVE")).build())
                    .sortOnUpload()
                    .createRenderSetup()
            );
        }

        public static RenderType readValue942() {
            return renderType18;
        }

        static {
            Builder obj = VertexFormat.builder(0);
            GpuFormat rgb32Float = GpuFormat.RGB32_FLOAT;
            Builder builder2 = obj.addAttribute("Position", rgb32Float);
            GpuFormat rg32Float = GpuFormat.RG32_FLOAT;
            Builder builder3 = builder2.addAttribute("UV0", rg32Float);
            GpuFormat rgba8Unorm = GpuFormat.RGBA8_UNORM;
            Builder builder4 = builder3.addAttribute("Color", rgba8Unorm);
            GpuFormat rg32Float2 = GpuFormat.RG32_FLOAT;
            Builder builder5 = builder4.addAttribute("UV3", rg32Float2);
            GpuFormat rgba8Snorm = GpuFormat.RGBA8_SNORM;
            VertexFormat vertexFormat = builder5.addAttribute("Normal", rgba8Snorm).build();
            vertexFormat1 = vertexFormat;
            RenderType renderType = create();
            renderType18 = renderType;
        }
    }

    public record RemovedCrystal(int id, UUID uuid, Vec3 base, Vec3 center, long time) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, CrystalBurstRenderer.RemovedCrystal.class, "id;uuid;base;center;time", "1:id\n1:uuid\n1:base\n1:center\n1:time");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, CrystalBurstRenderer.RemovedCrystal.class, "id;uuid;base;center;time", "1:id\n1:uuid\n1:base\n1:center\n1:time");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this, obj, CrystalBurstRenderer.RemovedCrystal.class, "id;uuid;base;center;time", "1:id\n1:uuid\n1:base\n1:center\n1:time"
            );
        }

        public static long readTime(CrystalBurstRenderer.RemovedCrystal removedCrystal) {
            return removedCrystal.time;
        }

        public static UUID readUuid(CrystalBurstRenderer.RemovedCrystal removedCrystal) {
            return removedCrystal.uuid;
        }

        public static Vec3 readCenter(CrystalBurstRenderer.RemovedCrystal removedCrystal) {
            return removedCrystal.center;
        }

        public static Vec3 readBase6(CrystalBurstRenderer.RemovedCrystal removedCrystal) {
            return removedCrystal.base;
        }
    }
}
