package ru.veylance.client.module.visuals;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.ClientRenderTypes;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModulePreviewSelection;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.gui.RingEffectRenderer;
import ru.veylance.client.gui.ScreenDistortionRenderer;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.util.TrailMeshBuilder;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.veylance.client.util.RecordSupport;

public final class HitEffectModule extends ClientModule {
    private static final int count1132 = 12;
    private static final int count1133 = 160;
    private static final long stamp443 = 600000000L;
    private static final int count1134 = 16;
    private final SliderSetting sliderSetting38 = (SliderSetting)this.addSetting(new SliderSetting("duration", "Duration", 2, 15, 1, 6, "s", 10));
    private final ChoiceSetting choiceSetting16 = (ChoiceSetting)this.addSetting(
        new ChoiceSetting("mode", "Mode", List.of("Ring", "Ripple", "Slash", "Sparks", "Glitch"), "Ring")
    );
    private final ArrayDeque arrayDeque15 = new ArrayDeque();
    private final List entries134 = new ArrayList();
    private RenderType renderType13;
    private long stamp444;
    private long stamp445;

    private static Vector3f[] resolveVector3f5(Vec3 vec) {
        Vector3f obj = new Vector3f((float)vec.x, (float)vec.y, (float)vec.z).normalize();
        Vector3f vector3f = new Vector3f(obj).cross(0.0F, 1.0F, 0.0F);
        if (vector3f.lengthSquared() < 1.0E-6F) {
            vector3f.set(1.0F, 0.0F, 0.0F);
        }

        vector3f.normalize();
        Vector3f vector3f2 = new Vector3f(vector3f).cross(obj).normalize();
        return new Vector3f[]{vector3f, vector3f2};
    }

    public HitEffectModule() {
        super("hiteffect", "HitEffect", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.addColorSettings(210, 260);
    }

    public void apply24(Player player2, Entity entity) {
        if (this.isEnabled() && player2 == Minecraft.getInstance().player) {
            Vec3 obj = resolveVec319(player2, entity);
            Vec3 vec = player2.getEyePosition().subtract(obj);
            double d = vec.length();
            if (d > 0.001) {
                obj = obj.add(vec.scale(Math.min(0.4, d * 0.5) / d));
            }

            Vector3f[] obj2 = resolveVector3f5(obj.subtract(player2.getEyePosition()));
            long l = System.nanoTime();
            String str = this.choiceSetting16.getValue();
            if (!"Ring".equals(str) && !"Ripple".equals(str)) {
                float obj4 = player2.getYRot() - player2.yRotO;
                float f = player2.getXRot() - player2.xRotO;
                boolean flag = player2.fallDistance > 0.0 && !player2.onGround() && !player2.onClimbable() && !player2.isInWater() && player2.getVehicle() == null;
                this.process297(str, obj, obj2, vec, (float)Math.atan2(-f, obj4), Math.hypot(obj4, f) > 1.5, flag, l);
            } else {
                HitEffectModule.Hit obj3 = (HitEffectModule.Hit)this.arrayDeque15.peekLast();
                if (obj3 != null && l - obj3.start() < 280000000L && obj3.point().distanceTo(obj) < 1.2) {
                    this.arrayDeque15.removeLast();
                    long l2 = this.sliderSetting38.getValue().intValue() * 100000000L;
                    this.arrayDeque15
                        .addLast(
                            new HitEffectModule.Hit(
                                obj3.point().lerp(obj, 0.35), l - l2 / 10L, obj3.right(), obj3.up(), Math.min(obj3.combo() + 1, 6), 0.0F, false, 0
                            )
                        );
                } else {
                    this.arrayDeque15.addLast(new HitEffectModule.Hit(obj, l, obj2[0], obj2[1], 0, 0.0F, false, 0));
                }

                while (this.arrayDeque15.size() > 12) {
                    this.arrayDeque15.removeFirst();
                }
            }
        }
    }

    private void process297(String str, Vec3 vec, Vector3f[] vector3fArr, Vec3 vec2, float f, boolean flag, boolean flag2, long l) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();
        HitEffectModule.Hit hit2 = (HitEffectModule.Hit)this.arrayDeque15.peekLast();
        int i = hit2 != null && l - hit2.start() < 600000000L && hit2.point().distanceTo(vec) < 1.6 ? Math.min(hit2.combo() + 1, 6) : 0;
        float f2;
        if (i > 0) {
            f2 = hit2.angle() + (float) (Math.PI / 2) + (obj.nextFloat() - 0.5F) * 0.6F;
        } else if (flag) {
            f2 = f;
        } else {
            f2 = (float)Math.toRadians((obj.nextFloat() * 2.0F - 1.0F) * 35.0F) + (obj.nextBoolean() ? 0.0F : (float) Math.PI);
        }

        HitEffectModule.Hit hit = new HitEffectModule.Hit(vec, l, vector3fArr[0], vector3fArr[1], i, f2, flag2, obj.nextInt(64));
        this.arrayDeque15.addLast(hit);

        while (this.arrayDeque15.size() > 12) {
            this.arrayDeque15.removeFirst();
        }

        float obj2 = this.sliderSetting38.getValue().intValue() / 10.0F;
        Vec3 vec3 = vec2.lengthSqr() > 1.0E-6 ? vec2.normalize() : new Vec3(0.0, 0.0, 1.0);
        if ("Sparks".equals(str)) {
            this.apply23(vec, vec3, flag2 ? 22 : 14, 1.0, obj2, 0.0F, l);
        } else if ("Slash".equals(str)) {
            this.apply23(vec.add(resolveVec320(hit).scale(compute222(hit) * 0.5)), vec3, flag2 ? 7 : 4, 0.6, obj2 * 0.8F, obj2 * 0.25F, l);
        }
    }

    private void apply23(Vec3 vec, Vec3 vec2, int i, double d, float f, float f2, long l) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();

        for (int i2 = 0; i2 < i; i2++) {
            Vec3 obj2 = new Vec3(obj.nextGaussian(), obj.nextGaussian() * 0.6 + 0.6, obj.nextGaussian()).normalize().add(vec2.scale(0.7)).normalize();
            double d2 = (3.5 + obj.nextDouble() * 4.5) * d;
            this.entries134.add(new HitEffectModule.Spark(vec, obj2.scale(d2), l, f * (0.8F + obj.nextFloat() * 0.7F), f2));
        }

        while (this.entries134.size() > 160) {
            this.entries134.removeFirst();
        }
    }

    private static Vec3 resolveVec319(Player player, Entity entity) {
        AABB boundingBox = entity.getBoundingBox();
        Vec3 eyePosition = player.getEyePosition();
        Vec3 vec3 = new Vec3(
            (boundingBox.minX + boundingBox.maxX) / 2.0, boundingBox.minY + boundingBox.getYsize() * 0.65, (boundingBox.minZ + boundingBox.maxZ) / 2.0
        );
        return boundingBox.clip(eyePosition, eyePosition.add(player.getViewVector(1.0F).scale(8.0)))
            .orElseGet(makeSupplier33(boundingBox, eyePosition, vec3));
    }

    public void process298(LevelRenderContext levelRenderContext) {
        if (!ModuleSuspension.isSuspended()) {
            long obj = System.nanoTime();
            long l = this.sliderSetting38.getValue().intValue() * 100000000L;
            String str = this.choiceSetting16.getValue();
            boolean flag = "Ring".equals(str) || "Ripple".equals(str);
            LocalPlayer player = Minecraft.getInstance().player;
            if (ModulePreviewSelection.isSelectedAndVisible(this) && player != null && obj - this.stamp444 > 1400000000L) {
                this.stamp444 = obj;
                Vec3 vec = player.position().add(0.0, player.getBbHeight() * 0.62, 0.0);
                Vec3 vec2 = levelRenderContext.levelState().cameraRenderState.pos.subtract(vec);
                Vector3f[] vector3fArr = resolveVector3f5(vec2.scale(-1.0));
                Vec3 vec3 = vec.add(vec2.normalize().scale(0.45));
                if (flag) {
                    this.arrayDeque15.addLast(new HitEffectModule.Hit(vec3, obj, vector3fArr[0], vector3fArr[1], 0, 0.0F, false, 0));
                } else {
                    this.process297(str, vec3, vector3fArr, vec2, 0.0F, false, ThreadLocalRandom.current().nextInt(3) == 0, obj);
                }
            }

            while (!this.arrayDeque15.isEmpty() && obj - ((HitEffectModule.Hit)this.arrayDeque15.peekFirst()).start() >= l) {
                this.arrayDeque15.removeFirst();
            }

            Vec3 pos = levelRenderContext.levelState().cameraRenderState.pos;
            if (!this.entries134.isEmpty()) {
                this.process303(levelRenderContext, pos, obj);
            }

            if (!this.arrayDeque15.isEmpty()) {
                switch (str) {
                    case "Slash":
                        this.process302(levelRenderContext, pos, obj, l);
                        break;
                    case "Glitch":
                        this.process300(levelRenderContext, pos, obj, l);
                        break;
                    case "Sparks":
                        this.process299(levelRenderContext, pos, obj);
                        break;
                    default:
                        this.process301(levelRenderContext, pos, obj, l, "Ripple".equals(str));
                }
            }
        }
    }

    private void process301(LevelRenderContext levelRenderContext, Vec3 vec, long l, long l2, boolean flag) {
        int obj = RenderColors.mix(this.getColors()[0], 16777215, 0.2F);
        float[] floats = new float[this.arrayDeque15.size() * 12];
        float[] floats2 = new float[this.arrayDeque15.size() * 8];
        int[] ints = new int[this.arrayDeque15.size() * 4];
        int i = 0;
        int i2 = 0;

        for (HitEffectModule.Hit hit : (Iterable<HitEffectModule.Hit>)(Object)(this.arrayDeque15)) {
            i2++;
            float f = (float)(l - hit.start()) / (float)l2;
            float f2 = 1.0F - (1.0F - f) * (1.0F - f) * (1.0F - f);
            float f3 = (0.35F + 0.65F * f2) * (1.0F + 0.1F * hit.combo());
            float f4 = Math.min(1.0F, f / 0.06F) * (float)Math.pow(1.0F - f, 1.6);
            float f5 = (float)(hit.point().x - vec.x);
            float f6 = (float)(hit.point().y - vec.y);
            float f7 = (float)(hit.point().z - vec.z);
            Vector3f vector3f = hit.right();
            Vector3f vector3f2 = hit.up();
            if (flag && this.arrayDeque15.size() - i2 <= 3) {
                ScreenDistortionRenderer.apply32(hit.point(), f3 * 0.62, 0.12 + 0.18 * f, f4 * 1.8, f4 * 0.45);
            }

            i = RingEffectRenderer.appendOrientedQuad(
                floats,
                floats2,
                ints,
                i,
                f5,
                f6,
                f7,
                vector3f.x,
                vector3f.y,
                vector3f.z,
                vector3f2.x,
                vector3f2.y,
                vector3f2.z,
                f3,
                f,
                RenderColors.withOpacity(flag ? f4 * 0.7F : f4, obj)
            );
        }

        if (flag) {
            RingEffectRenderer.submitRing(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), floats, floats2, ints, i);
        } else {
            RingEffectRenderer.submitBlurredRing(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), floats, floats2, ints, i);
        }
    }

    private static Vec3 resolveVec320(HitEffectModule.Hit hit) {
        double obj = Math.cos(hit.angle());
        double d = Math.sin(hit.angle());
        return new Vec3(hit.right().x * obj + hit.up().x * d, hit.right().y * obj + hit.up().y * d, hit.right().z * obj + hit.up().z * d);
    }

    private static Vec3 resolveVec321(HitEffectModule.Hit hit) {
        double obj = Math.cos(hit.angle());
        double d = Math.sin(hit.angle());
        return new Vec3(-hit.right().x * d + hit.up().x * obj, -hit.right().y * d + hit.up().y * obj, -hit.right().z * d + hit.up().z * obj);
    }

    private static float compute222(HitEffectModule.Hit hit) {
        return 1.45F * (1.0F + 0.08F * hit.combo());
    }

    private void process302(LevelRenderContext levelRenderContext, Vec3 vec, long l, long l2) {
        int[] colors = this.getColors();
        int i = RenderColors.mix(colors[0], 16777215, 0.55F);
        int i2 = colors[0];
        int i3 = RenderColors.mix(colors[0], 16777215, 0.6F);
        int i4 = 0;

        for (HitEffectModule.Hit hit : (Iterable<HitEffectModule.Hit>)(Object)(this.arrayDeque15)) {
            i4 += hit.crit() ? 2 : 1;
        }

        int obj6 = i4 * 15;
        float[] floats9 = new float[obj6 * 12];
        float[] floats = new float[obj6 * 8];
        int[] ints = new int[obj6 * 4];
        float[] floats2 = new float[obj6 * 12];
        float[] floats3 = new float[obj6 * 8];
        int[] ints2 = new int[obj6 * 4];
        float[] floats4 = new float[this.arrayDeque15.size() * 2 * 12];
        float[] floats5 = new float[this.arrayDeque15.size() * 2 * 8];
        int[] ints3 = new int[this.arrayDeque15.size() * 2 * 4];
        int i5 = 0;
        int i6 = 0;
        int i7 = 0;
        float[] floats6 = new float[48];
        float[] floats7 = new float[16];
        float[] floats8 = new float[16];
        int[] ints4 = new int[16];
        int[] ints5 = new int[16];
        Quaternionf orientation = levelRenderContext.levelState().cameraRenderState.orientation;
        Vector3f vector3f = new Vector3f(1.0F, 0.0F, 0.0F).rotate(orientation);
        Vector3f vector3f2 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(orientation);

        for (HitEffectModule.Hit hit2 : (Iterable<HitEffectModule.Hit>)(Object)(this.arrayDeque15)) {
            Vec3 obj = resolveVec320(hit2);
            Vec3 vec2 = resolveVec321(hit2);

            for (int i8 = 0; i8 < (hit2.crit() ? 2 : 1); i8++) {
                float obj2 = (float)(l - hit2.start() - i8 * 40000000L) / (float)l2;
                if (!(obj2 <= 0.0F) && !(obj2 >= 1.0F)) {
                    float obj3 = 1.0F - (float)Math.pow(1.0F - Math.min(1.0F, obj2 / 0.3F), 3.0);
                    float f = (float)Math.pow(interpolate34((obj2 - 0.12F) / 0.55F), 2.0);
                    if (!(obj3 - f < 0.01F)) {
                        float obj4 = 1.0F - 0.6F * smooth((obj2 - 0.3F) / 0.4F);
                        float f2 = 1.0F - smooth((obj2 - 0.55F) / 0.45F);
                        float f3 = compute222(hit2) * (i8 == 0 ? 1.0F : 0.85F);
                        Vec3 vec3 = hit2.point().add(vec2.scale(i8 * 0.13)).subtract(vec);

                        for (int i9 = 0; i9 < 16; i9++) {
                            float obj5 = i9 / 15.0F;
                            float f4 = f + (obj3 - f) * obj5;
                            float f5 = f4 * 2.0F - 1.0F;
                            Vec3 vec4 = vec3.add(obj.scale(f5 * f3 * 0.5)).add(vec2.scale(0.16F * (1.0F - f5 * f5)));
                            floats6[i9 * 3] = (float)vec4.x;
                            floats6[i9 * 3 + 1] = (float)vec4.y;
                            floats6[i9 * 3 + 2] = (float)vec4.z;
                            float f6 = (float)Math.pow(Math.sin(Math.PI * f4), 0.7) * smooth(obj5 / 0.3F);
                            floats7[i9] = 0.035F * f6 * obj4;
                            floats8[i9] = 0.11F * f6 * obj4;
                            ints4[i9] = RenderColors.withOpacity(f2 * Math.min(1.0F, f6 * 1.4F), i);
                            ints5[i9] = RenderColors.withOpacity(f2 * 0.55F * f6, i2);
                        }

                        i6 = TrailMeshBuilder.appendRibbon(floats2, floats3, ints2, i6, floats6, 16, floats8, ints5);
                        i5 = TrailMeshBuilder.appendRibbon(floats9, floats, ints, i5, floats6, 16, floats7, ints4);
                    }
                }
            }

            float obj8 = (float)(l - hit2.start()) / 1.0E9F;
            Vec3 vec5 = hit2.point().subtract(vec);
            if (obj8 < 0.12F) {
                float obj9 = obj8 / 0.12F;
                i7 = dot(
                    floats4, floats5, ints3, i7, vec5, vector3f, vector3f2, 0.32F * (0.6F + 0.4F * obj9), RenderColors.withOpacity((1.0F - obj9) * 0.8F, i3)
                );
            }

            if (hit2.combo() >= 2 && obj8 < 0.25F) {
                float obj10 = obj8 / 0.25F;
                i7 = dot(
                    floats4,
                    floats5,
                    ints3,
                    i7,
                    vec5,
                    vector3f,
                    vector3f2,
                    0.55F * (1.0F - 0.4F * obj10),
                    RenderColors.withOpacity((1.0F - obj10) * (1.0F - obj10), 16777215)
                );
            }
        }

        SubmitNodeCollector obj7 = levelRenderContext.submitNodeCollector();
        if (i6 > 0) {
            ClientRenderTypes.submitQuads(obj7, levelRenderContext.poseStack(), ClientRenderTypes.softLine(), floats2, floats3, ints2, 0, i6);
        }

        if (i5 > 0) {
            ClientRenderTypes.submitQuads(obj7, levelRenderContext.poseStack(), ClientRenderTypes.line(), floats9, floats, ints, 0, i5);
        }

        if (i7 > 0) {
            ClientRenderTypes.submitQuads(obj7, levelRenderContext.poseStack(), ClientRenderTypes.softDot(), floats4, floats5, ints3, 0, i7);
        }
    }

    private void process299(LevelRenderContext levelRenderContext, Vec3 vec, long l) {
        int obj = RenderColors.mix(this.getColors()[0], 16777215, 0.6F);
        float[] floats = new float[this.arrayDeque15.size() * 12];
        float[] floats2 = new float[this.arrayDeque15.size() * 8];
        int[] ints = new int[this.arrayDeque15.size() * 4];
        Quaternionf orientation = levelRenderContext.levelState().cameraRenderState.orientation;
        Vector3f vector3f = new Vector3f(1.0F, 0.0F, 0.0F).rotate(orientation);
        Vector3f vector3f2 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(orientation);
        int i = 0;

        for (HitEffectModule.Hit hit : (Iterable<HitEffectModule.Hit>)(Object)(this.arrayDeque15)) {
            float obj2 = (float)(l - hit.start()) / 1.0E9F;
            if (!(obj2 >= 0.2F)) {
                float obj3 = obj2 / 0.2F;
                i = dot(
                    floats,
                    floats2,
                    ints,
                    i,
                    hit.point().subtract(vec),
                    vector3f,
                    vector3f2,
                    (hit.crit() ? 0.5F : 0.38F) * (0.5F + 0.5F * (float)Math.sqrt(obj3)),
                    RenderColors.withOpacity((1.0F - obj3) * (1.0F - obj3), obj)
                );
            }
        }

        if (i > 0) {
            ClientRenderTypes.submitQuads(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), ClientRenderTypes.softDot(), floats, floats2, ints, 0, i);
        }
    }

    private void process303(LevelRenderContext levelRenderContext, Vec3 vec, long l) {
        float obj = this.stamp445 == 0L ? 0.016F : Math.min(0.05F, (float)(l - this.stamp445) / 1.0E9F);
        this.stamp445 = l;
        ClientLevel level = Minecraft.getInstance().level;
        this.entries134.removeIf(makePredicate50(l));
        if (!this.entries134.isEmpty() && level != null) {
            int[] colors = this.getColors();
            float[] floats = new float[this.entries134.size() * 12];
            float[] floats2 = new float[this.entries134.size() * 8];
            int[] ints = new int[this.entries134.size() * 4];
            float[] floats3 = new float[this.entries134.size() * 12];
            float[] floats4 = new float[this.entries134.size() * 8];
            int[] ints2 = new int[this.entries134.size() * 4];
            float[] floats5 = new float[6];
            float[] floats6 = new float[2];
            float[] floats7 = new float[2];
            int[] ints3 = new int[2];
            int[] ints4 = new int[2];
            int i = 0;
            int i2 = 0;
            MutableBlockPos mutableBlockPos = new MutableBlockPos();

            for (HitEffectModule.Spark spark : (Iterable<HitEffectModule.Spark>)(Object)(this.entries134)) {
                float obj2 = (float)(l - spark.stamp442) / 1.0E9F - spark.ratio1495;
                if (!(obj2 < 0.0F)) {
                    move(spark, obj, level, mutableBlockPos);
                    float f = obj2 / spark.ratio1494;
                    double d = Math.sqrt(spark.coord299 * spark.coord299 + spark.coord300 * spark.coord300 + spark.coord301 * spark.coord301);
                    double d2 = Math.max(0.04, Math.min(0.35, d * 0.03)) / Math.max(d, 1.0E-4);
                    floats5[0] = (float)(spark.coord296 - spark.coord299 * d2 - vec.x);
                    floats5[1] = (float)(spark.coord297 - spark.coord300 * d2 - vec.y);
                    floats5[2] = (float)(spark.coord298 - spark.coord301 * d2 - vec.z);
                    floats5[3] = (float)(spark.coord296 - vec.x);
                    floats5[4] = (float)(spark.coord297 - vec.y);
                    floats5[5] = (float)(spark.coord298 - vec.z);
                    int i3 = RenderColors.mix(16777215, colors[0], smooth(f * 1.6F));
                    float f2 = 1.0F - f * f;
                    floats6[0] = 0.004F;
                    floats6[1] = 0.014F;
                    floats7[0] = 0.015F;
                    floats7[1] = 0.05F;
                    ints3[0] = RenderColors.withOpacity(f2 * 0.4F, i3);
                    ints3[1] = RenderColors.withOpacity(f2, i3);
                    ints4[0] = RenderColors.withOpacity(f2 * 0.15F, colors[0]);
                    ints4[1] = RenderColors.withOpacity(f2 * 0.5F, colors[0]);
                    i2 = TrailMeshBuilder.appendRibbon(floats3, floats4, ints2, i2, floats5, 2, floats7, ints4);
                    i = TrailMeshBuilder.appendRibbon(floats, floats2, ints, i, floats5, 2, floats6, ints3);
                }
            }

            SubmitNodeCollector obj3 = levelRenderContext.submitNodeCollector();
            if (i2 > 0) {
                ClientRenderTypes.submitQuads(obj3, levelRenderContext.poseStack(), ClientRenderTypes.softLine(), floats3, floats4, ints2, 0, i2);
            }

            if (i > 0) {
                ClientRenderTypes.submitQuads(obj3, levelRenderContext.poseStack(), ClientRenderTypes.line(), floats, floats2, ints, 0, i);
            }
        } else {
            this.entries134.clear();
            this.stamp445 = 0L;
        }
    }

    private static void move(HitEffectModule.Spark spark, float f, ClientLevel level, MutableBlockPos mutableBlockPos) {
        float obj = (float)Math.exp(-2.2F * f);
        spark.coord299 *= obj;
        spark.coord301 *= obj;
        spark.coord300 = spark.coord300 * obj - 14.0F * f;
        double d = spark.coord296 + spark.coord299 * f;
        double d2 = spark.coord297 + spark.coord300 * f;
        double d3 = spark.coord298 + spark.coord301 * f;
        if (check311(level, mutableBlockPos, d, d2, d3)) {
            if (check311(level, mutableBlockPos, spark.coord296, d2, spark.coord298)) {
                spark.coord300 = -spark.coord300 * 0.35;
                spark.coord299 *= 0.6;
                spark.coord301 *= 0.6;
                d2 = spark.coord297;
            }

            if (check311(level, mutableBlockPos, d, spark.coord297, spark.coord298)) {
                spark.coord299 = -spark.coord299 * 0.3;
                d = spark.coord296;
            }

            if (check311(level, mutableBlockPos, spark.coord296, spark.coord297, d3)) {
                spark.coord301 = -spark.coord301 * 0.3;
                d3 = spark.coord298;
            }
        }

        spark.coord296 = d;
        spark.coord297 = d2;
        spark.coord298 = d3;
    }

    private static boolean check311(ClientLevel level, MutableBlockPos mutableBlockPos, double d, double d2, double d3) {
        mutableBlockPos.set(d, d2, d3);
        if (!level.isLoaded(mutableBlockPos)) {
            return false;
        }

        VoxelShape collisionShape = level.getBlockState(mutableBlockPos).getCollisionShape(level, mutableBlockPos);
        if (collisionShape.isEmpty()) {
            return false;
        }

        double obj = d - mutableBlockPos.getX();
        double d4 = d2 - mutableBlockPos.getY();
        double d5 = d3 - mutableBlockPos.getZ();
        Iterator it = collisionShape.toAabbs().iterator();

        while (it.hasNext()) {
            if (((AABB)it.next()).contains(obj, d4, d5)) {
                return true;
            }
        }

        return false;
    }

    private void process300(LevelRenderContext levelRenderContext, Vec3 vec, long l, long l2) {
        if (this.renderType13 == null) {
            this.renderType13 = ClientRenderTypes.type("hit_glitch", true, false);
        }

        int obj = RenderColors.mix(this.getColors()[0], 16777215, 0.25F);
        float[] floats = new float[this.arrayDeque15.size() * 12];
        float[] floats2 = new float[this.arrayDeque15.size() * 8];
        int[] ints = new int[this.arrayDeque15.size() * 4];
        int i = 0;
        int i2 = 0;
        float f = (float)l2 * 0.7F;

        for (HitEffectModule.Hit hit : (Iterable<HitEffectModule.Hit>)(Object)(this.arrayDeque15)) {
            i2++;
            float f2 = (float)(l - hit.start()) / f;
            if (!(f2 >= 1.0F)) {
                float obj2 = Math.min(1.0F, f2 / 0.04F) * (float)Math.pow(1.0F - f2, 1.3);
                int i3 = (int)((l - hit.start()) / 40000000L + hit.seed()) & 63;
                float f3 = 1.0F + 0.08F * hit.combo() + (hit.crit() ? 0.2F : 0.0F);
                float f4 = 0.7F * f3;
                float f5 = 0.5F * f3;
                if (this.arrayDeque15.size() - i2 < 3 && f2 < 0.5F) {
                    ScreenDistortionRenderer.apply32(hit.point(), 0.4 * f3, 0.15, obj2 * 0.9, 0.0);
                }

                Vector3f obj3 = hit.right();
                Vector3f vector3f = hit.up();
                float f6 = (float)(hit.point().x - vec.x);
                float f7 = (float)(hit.point().y - vec.y);
                float f8 = (float)(hit.point().z - vec.z);
                int i4 = RenderColors.withOpacity(obj2, obj);

                for (int i5 = 0; i5 < 4; i5++) {
                    int obj4 = i5 != 1 && i5 != 2 ? -1 : 1;
                    int i6 = i5 >= 2 ? 1 : -1;
                    floats[i * 3] = f6 + obj3.x * obj4 * f4 + vector3f.x * i6 * f5;
                    floats[i * 3 + 1] = f7 + obj3.y * obj4 * f4 + vector3f.y * i6 * f5;
                    floats[i * 3 + 2] = f8 + obj3.z * obj4 * f4 + vector3f.z * i6 * f5;
                    floats2[i * 2] = obj4 > 0 ? 1.0F : 0.0F;
                    floats2[i * 2 + 1] = (i6 > 0 ? 1 : 0) + i3 * 2;
                    ints[i++] = i4;
                }
            }
        }

        if (i > 0) {
            ClientRenderTypes.submitQuads(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), this.renderType13, floats, floats2, ints, 0, i);
        }
    }

    private static int dot(float[] floats, float[] floats2, int[] ints, int i, Vec3 vec, Vector3f vector3f, Vector3f vector3f2, float f, int i2) {
        for (int i3 = 0; i3 < 4; i3++) {
            int obj = i3 != 1 && i3 != 2 ? -1 : 1;
            int i4 = i3 >= 2 ? 1 : -1;
            floats[i * 3] = (float)vec.x + (vector3f.x * obj + vector3f2.x * i4) * f;
            floats[i * 3 + 1] = (float)vec.y + (vector3f.y * obj + vector3f2.y * i4) * f;
            floats[i * 3 + 2] = (float)vec.z + (vector3f.z * obj + vector3f2.z * i4) * f;
            floats2[i * 2] = obj > 0 ? 1.0F : 0.0F;
            floats2[i * 2 + 1] = i4 > 0 ? 1.0F : 0.0F;
            ints[i++] = i2;
        }

        return i;
    }

    private static float interpolate34(float f) {
        return Math.max(0.0F, Math.min(1.0F, f));
    }

    private static float smooth(float f) {
        f = interpolate34(f);
        return f * f * (3.0F - 2.0F * f);
    }

    private static boolean lmb_submitSparks_0(long l, HitEffectModule.Spark spark) {
        return (float)(l - spark.stamp442) / 1.0E9F >= spark.ratio1495 + spark.ratio1494;
    }

    private static Vec3 lmb_hitPoint_0(AABB box, Vec3 vec, Vec3 vec2) {
        return box.clip(vec, vec2).orElse(vec2);
    }

    public static Supplier<Vec3> makeSupplier33(AABB box, Vec3 vec, Vec3 vec2) {
        return () -> HitEffectModule.readValue23(box, vec, vec2);
    }

    public static Predicate<HitEffectModule.Spark> makePredicate50(long l) {
        return (_p0) -> HitEffectModule.readValue24(l, (HitEffectModule.Spark)_p0);
    }

    public static Vec3 readValue23(AABB box, Vec3 vec, Vec3 vec2) {
        return lmb_hitPoint_0(box, vec, vec2);
    }

    public static boolean readValue24(long l, HitEffectModule.Spark spark) {
        return lmb_submitSparks_0(l, spark);
    }

    public record Hit(Vec3 point, long start, Vector3f right, Vector3f up, int combo, float angle, boolean crit, int seed) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                HitEffectModule.Hit.class,
                "point;start;right;up;combo;angle;crit;seed",
                "1:point\n1:start\n1:right\n1:up\n1:combo\n1:angle\n1:crit\n1:seed"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                HitEffectModule.Hit.class,
                "point;start;right;up;combo;angle;crit;seed",
                "1:point\n1:start\n1:right\n1:up\n1:combo\n1:angle\n1:crit\n1:seed"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                HitEffectModule.Hit.class,
                "point;start;right;up;combo;angle;crit;seed",
                "1:point\n1:start\n1:right\n1:up\n1:combo\n1:angle\n1:crit\n1:seed"
            );
        }
    }

    public static final class Spark {
        public double coord296;
        public double coord297;
        public double coord298;
        public double coord299;
        public double coord300;
        public double coord301;
        public final long stamp442;
        public final float ratio1494;
        public final float ratio1495;

        public Spark(Vec3 vec, Vec3 vec2, long l, float f, float f2) {
            this.coord296 = vec.x;
            this.coord297 = vec.y;
            this.coord298 = vec.z;
            this.coord299 = vec2.x;
            this.coord300 = vec2.y;
            this.coord301 = vec2.z;
            this.stamp442 = l;
            this.ratio1494 = f;
            this.ratio1495 = f2;
        }
    }
}
