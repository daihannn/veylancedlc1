package ru.veylance.client.util;
import ru.veylance.client.gui.LightningImpactRenderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.random.RandomGenerator;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.joml.Vector3f;

public final class AtmosphereLightning {
    private static final RenderType renderType6;
    private static final int count1089 = 65;
    private static final int count1090 = 13;
    private static final float ratio1365 = 0.105F;
    private static final float ratio1366 = 0.74F;
    private static final float ratio1367 = 343.0F;
    private static final double coord255 = 1.0E9;
    private final List strikes = new ArrayList();
    private long nextStrikeNanos;
    private int strikesPerMinute;

    public void clear() {
        this.strikes.clear();
        this.strikesPerMinute = 0;
        LightningImpactRenderer.clear();
    }

    public void submit(LevelRenderContext levelRenderContext, ClientLevel level, long l, boolean flag, AtmosphereLightning.Settings settings, RandomGenerator randomGenerator) {
        CameraRenderState cameraRenderState = levelRenderContext.levelState().cameraRenderState;
        Vec3 pos = cameraRenderState.pos;
        if (this.strikesPerMinute != settings.strikesPerMinute()) {
            this.strikesPerMinute = settings.strikesPerMinute();
            this.nextStrikeNanos = l + computeKey22(Math.min(1.05, 22.0 / this.strikesPerMinute) * randomGenerator.nextDouble(0.7, 1.3));
        }

        if (l >= this.nextStrikeNanos) {
            Vec3 obj = resolveVec317(level, pos, cameraRenderState.yRot, settings.range(), randomGenerator);
            if (obj == null) {
                this.nextStrikeNanos = l + computeKey22(randomGenerator.nextDouble(0.38, 0.7));
            } else {
                this.strikes.add(resolveStrike(pos, obj, l, flag, settings.forks(), randomGenerator));
                this.nextStrikeNanos = l + computeKey22(60.0 / this.strikesPerMinute * randomGenerator.nextDouble(0.65, 1.35));
            }
        }

        Iterator obj3 = this.strikes.iterator();

        while (obj3.hasNext()) {
            AtmosphereLightning.Strike obj2 = (AtmosphereLightning.Strike)obj3.next();
            float f = obj2.age(l);
            if (!obj2.enabled440 && f >= 0.105F) {
                obj2.enabled440 = true;
                if (flag && settings.skyFlash() && settings.brightness() >= 0.55F && f < 0.215F) {
                    level.setSkyFlashTime(obj2.enabled439 && settings.brightness() >= 1.0F ? 3 : 2);
                }
            }

            if (!obj2.enabled441 && l >= obj2.stamp409) {
                obj2.enabled441 = true;
                if (flag && settings.thunder() > 0.0F) {
                    update181(level, obj2, settings, randomGenerator);
                }
            }

            if (f >= 0.74F && obj2.enabled441) {
                obj3.remove();
            }
        }

        if (!this.strikes.isEmpty()) {
            this.draw(levelRenderContext, l, settings);
        }
    }

    private static Vec3 resolveVec317(ClientLevel level, Vec3 vec, float f, int i, RandomGenerator randomGenerator) {
        for (int i2 = 0; i2 < 14; i2++) {
            double obj = randomGenerator.nextFloat() < 0.78F ? Math.toRadians(f + 90.0F + randomGenerator.nextDouble(-56.0, 56.0)) : randomGenerator.nextDouble(Math.PI * 2);
            double d = randomGenerator.nextFloat() < 0.3F ? randomGenerator.nextDouble(0.08, 0.4) : Math.sqrt(randomGenerator.nextDouble());
            double d2 = 14.0 + (i - 14) * d;
            double d3 = vec.x + Math.cos(obj) * d2;
            double d4 = vec.z + Math.sin(obj) * d2;
            int i3 = Mth.floor(d3);
            int i4 = Mth.floor(d4);
            if (level.getChunkSource().hasChunk(i3 >> 4, i4 >> 4)) {
                int height = level.getHeight(Types.MOTION_BLOCKING, i3, i4);
                if (height > level.getMinY()) {
                    BlockHitResult obj2 = level.clip(
                        new ClipContext(
                            new Vec3(d3, height + 2.0, d4),
                            new Vec3(d3, Math.max(level.getMinY(), height - 14), d4),
                            Block.OUTLINE,
                            Fluid.ANY,
                            CollisionContext.empty()
                        )
                    );
                    if (obj2.getType() != Type.MISS && !obj2.isInside() && obj2.getDirection() == Direction.UP) {
                        BlockPos blockPos = obj2.getBlockPos();
                        BlockState blockState = level.getBlockState(blockPos);
                        if (blockState.getRenderShape() != RenderShape.INVISIBLE || !blockState.getFluidState().isEmpty()) {
                            return obj2.getLocation();
                        }
                    }
                }
            }
        }

        return null;
    }

    private static AtmosphereLightning.Strike resolveStrike(Vec3 vec, Vec3 vec2, long l, boolean flag, int i, RandomGenerator randomGenerator) {
        double obj = Math.hypot(vec.x - vec2.x, vec.z - vec2.z);
        double d = (33.0 + obj * 0.29) * randomGenerator.nextDouble(0.85, 1.22);
        double d2 = Math.min(31.0, 7.0 + obj * 0.28);
        Vec3 vec3 = new Vec3(vec2.x + randomGenerator.nextDouble(-d2, d2), Math.max(vec2.y + d, vec.y + 25.0), vec2.z + randomGenerator.nextDouble(-d2, d2));
        AtmosphereLightning.Strike strike = new AtmosphereLightning.Strike(vec2, vec.distanceTo(vec2), l, flag, randomGenerator);
        double d3 = Mth.clamp((vec3.y - vec2.y) * 0.16, 4.0, 24.0);
        AtmosphereLightning.Channel channel2 = channel(vec3, vec2, 65, d3, 1.0F, 0.0F, 0.105F, randomGenerator);
        strike.entries118.add(channel2);

        for (int i2 = 0; i2 < i; i2++) {
            int obj2 = 5 + (int)(47.0 * (i2 + randomGenerator.nextDouble(0.15, 0.9)) / i);
            Vec3 vec4 = channel2.points()[obj2];
            boolean flag2 = i2 == 0;
            double d4 = Mth.clamp(d * randomGenerator.nextDouble(flag2 ? 0.36 : 0.16, flag2 ? 0.72 : 0.45), 6.0, 52.0);
            double d5 = randomGenerator.nextDouble(Math.PI * 2);
            double d6 = d4 * (flag2 ? 0.2 : randomGenerator.nextDouble(0.6, 1.24));
            Vec3 vec5 = resolveVec316(vec4, vec2.y, d4, d5, d6);
            AtmosphereLightning.Channel channel3 = channel(
                vec4, vec5, flag2 ? 25 : 17, d4 * 0.21, flag2 ? 0.57F : randomGenerator.nextFloat(0.3F, 0.54F), channel2.revealTimeAt(obj2), 0.055F, randomGenerator
            );
            strike.entries118.add(channel3);
            if (i2 % 2 == 0 && i > 1) {
                int obj3 = channel3.points().length / 2;
                Vec3 vec6 = channel3.points()[obj3];
                Vec3 vec7 = resolveVec316(vec6, vec2.y, d4 * 0.52, d5 + (randomGenerator.nextBoolean() ? 0.88 : -0.88), d4 * 0.34);
                strike.entries118.add(channel(vec6, vec7, 11, d4 * 0.09, channel3.width() * 0.52F, channel3.revealTimeAt(obj3), 0.034F, randomGenerator));
            }
        }

        for (int i3 = 0; i3 < 13; i3++) {
            double obj4 = randomGenerator.nextDouble(Math.PI * 2);
            double d7 = randomGenerator.nextDouble(2.8, 11.0);
            Vec3 vec32 = new Vec3(Math.cos(obj4) * d7, randomGenerator.nextDouble(2.2, 6.5), Math.sin(obj4) * d7);
            strike.entries119.add(new AtmosphereLightning.Spark(vec32, randomGenerator.nextFloat(0.19F, 0.42F)));
        }

        return strike;
    }

    private static Vec3 resolveVec316(Vec3 vec, double d, double d2, double d3, double d4) {
        return new Vec3(vec.x + Math.cos(d3) * d2, Math.max(d + 1.5, vec.y - d4), vec.z + Math.sin(d3) * d2);
    }

    private static AtmosphereLightning.Channel channel(Vec3 vec, Vec3 vec2, int i, double d, float f, float f2, float f3, RandomGenerator randomGenerator) {
        Vec3[] obj = new Vec3[i];
        double[] doubles = new double[i * 2];
        process274(doubles, 0, i - 1, d, randomGenerator);

        for (int i2 = 0; i2 < i; i2++) {
            obj[i2] = vec.lerp(vec2, (double)i2 / (i - 1)).add(doubles[i2 * 2], 0.0, doubles[i2 * 2 + 1]);
        }

        return new AtmosphereLightning.Channel(obj, f, f2, f3);
    }

    private static void process274(double[] doubles, int i, int i2, double d, RandomGenerator randomGenerator) {
        if (i2 - i >= 2) {
            int obj = (i + i2) / 2;
            doubles[obj * 2] = 0.5 * (doubles[i * 2] + doubles[i2 * 2]) + randomGenerator.nextDouble(-d, d);
            doubles[obj * 2 + 1] = 0.5 * (doubles[i * 2 + 1] + doubles[i2 * 2 + 1]) + randomGenerator.nextDouble(-d, d);
            process274(doubles, i, obj, d * 0.56, randomGenerator);
            process274(doubles, obj, i2, d * 0.56, randomGenerator);
        }
    }

    private static void update181(ClientLevel level, AtmosphereLightning.Strike strike, AtmosphereLightning.Settings settings, RandomGenerator randomGenerator) {
        Vec3 obj = strike.position5;
        if (strike.enabled439) {
            level.playLocalSound(
                obj.x, obj.y, obj.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.WEATHER, 2.6F * settings.thunder(), randomGenerator.nextFloat(0.74F, 0.96F), false
            );
        }

        level.playLocalSound(
            obj.x,
            obj.y,
            obj.z,
            SoundEvents.LIGHTNING_BOLT_THUNDER,
            SoundSource.WEATHER,
            (3.8F + settings.range() / 10.0F) * settings.thunder(),
            strike.enabled439 ? randomGenerator.nextFloat(0.86F, 1.03F) : randomGenerator.nextFloat(0.65F, 0.84F),
            false
        );
    }

    private void draw(LevelRenderContext levelRenderContext, long l, AtmosphereLightning.Settings settings) {
        int obj = 0;
        int i = 0;

        for (AtmosphereLightning.Strike strike : (Iterable<AtmosphereLightning.Strike>)(Object)(this.strikes)) {
            if (!(strike.age(l) >= 0.74F)) {
                i++;

                for (AtmosphereLightning.Channel channel : (Iterable<AtmosphereLightning.Channel>)(Object)(strike.entries118)) {
                    obj += (channel.points().length - 1) * 4;
                }

                obj += strike.entries119.size() * 4;
            }
        }

        if (obj != 0) {
            float[] obj7 = new float[obj * 3];
            float[] floats3 = new float[obj * 2];
            int[] ints2 = new int[obj];
            int[] ints3 = new int[obj];
            int i2 = i * 4;
            float[] floats = new float[i2 * 3];
            float[] floats2 = new float[i2 * 2];
            int[] ints = new int[i2];
            int i3 = 0;
            int i4 = 0;
            CameraRenderState cameraRenderState = levelRenderContext.levelState().cameraRenderState;
            Vec3 pos = cameraRenderState.pos;
            Vec3 vec = LightningImpactRenderer.resolveVec325(cameraRenderState.viewRotationMatrix);
            Vector3f vector3f = new Vector3f(1.0F, 0.0F, 0.0F).rotate(cameraRenderState.orientation);
            Vector3f vector3f2 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(cameraRenderState.orientation);
            int i5 = RenderColors.mix(settings.color(), 16773581, 0.58F);

            for (AtmosphereLightning.Strike strike2 : (Iterable<AtmosphereLightning.Strike>)(Object)(this.strikes)) {
                float obj2 = strike2.age(l);
                if (!(obj2 >= 0.74F)) {
                    AtmosphereLightning.Flash obj3 = resolveFlash(obj2, strike2.ratioArray106);
                    float f = obj3.brightness() * settings.brightness();
                    if (!(f < 0.008F)) {
                        float obj4 = (float)strike2.position5.distanceTo(pos);
                        float f2 = 1.3F * Mth.clamp(obj4 / 74.0F, 0.72F, 2.35F);

                        for (AtmosphereLightning.Channel channel2 : (Iterable<AtmosphereLightning.Channel>)(Object)(strike2.entries118)) {
                            i3 = computeIndex145(obj7, floats3, ints2, ints3, i3, channel2, pos, vec, obj2, f, f2, obj3.returnFront(), settings.color());
                        }

                        Vec3[] obj9 = ((AtmosphereLightning.Channel)strike2.entries118.getFirst()).points();
                        Vec3 vec3 = obj9[0].lerp(obj9[9], 0.48);
                        i4 = computeIndex144(
                            floats,
                            floats2,
                            ints,
                            i4,
                            vec3.subtract(pos),
                            vector3f,
                            vector3f2,
                            13.0F + obj4 * 0.12F,
                            RenderColors.withOpacity(f * 0.28F, settings.color())
                        );
                        float f3 = obj2 - 0.105F;
                        if (!(f3 < 0.0F)) {
                            LightningImpactRenderer.add(strike2.position5, 1.6F + 2.6F * f3, settings.color(), f);
                            Vec3 vec2 = strike2.position5.subtract(pos);

                            for (AtmosphereLightning.Spark spark : (Iterable<AtmosphereLightning.Spark>)(Object)(strike2.entries119)) {
                                if (!(f3 >= spark.life())) {
                                    Vec3 obj5 = spark.at(vec2, f3);
                                    if (!(obj5.y < vec2.y)) {
                                        Vec3 obj6 = spark.at(vec2, Math.max(0.0F, f3 - 0.041F));
                                        float f4 = (1.0F - f3 / spark.life()) * settings.brightness();
                                        i3 = TrailMeshBuilder.appendSegmentWithClipDistances(
                                            obj7,
                                            floats3,
                                            ints2,
                                            ints3,
                                            i3,
                                            obj6,
                                            obj5,
                                            vec,
                                            Vec3.ZERO,
                                            Vec3.ZERO,
                                            f2 * 0.12F,
                                            RenderColors.withOpacity(f4 * 0.13F, i5),
                                            RenderColors.withOpacity(f4, i5)
                                        );
                                    }
                                }
                            }
                        }
                    }
                }
            }

            SubmitNodeCollector obj8 = levelRenderContext.submitNodeCollector();
            ClientRenderTypes.submitQuads(obj8, levelRenderContext.poseStack(), ClientRenderTypes.softDot(), floats, floats2, ints, 0, i4);
            ClientRenderTypes.submitLitQuads(obj8, levelRenderContext.poseStack(), renderType6, obj7, floats3, ints2, ints3, 0, i3);
        }
    }

    private static int computeIndex145(
        float[] floats,
        float[] floats2,
        int[] ints,
        int[] ints2,
        int i,
        AtmosphereLightning.Channel channel,
        Vec3 vec,
        Vec3 vec2,
        float f,
        float f2,
        float f3,
        float f4,
        int i2
    ) {
        float obj = Mth.clamp((f - channel.startsAt()) / channel.growTime(), 0.0F, 1.0F);
        if (obj <= 0.0F) {
            return i;
        }

        Vec3[] obj2 = channel.points();
        int i3 = obj2.length - 1;
        float f5 = obj * i3;
        int i4 = Mth.ceil(f5);
        boolean flag = channel.width() == 1.0F;
        float f6 = flag ? f4 : -1.0F;
        Vec3 vec3 = obj2[0].subtract(vec);
        Vec3 vec4 = resolveVec318(obj2, vec, f5, 1);
        Vec3 zero = Vec3.ZERO;
        int i5 = flag ? blendColor19(i2, f2, true, 0.0F, f6) : RenderColors.withOpacity(0.0F, i2);

        for (int i6 = 1; i6 <= i4; i6++) {
            Vec3 obj3 = i6 < i4 ? resolveVec318(obj2, vec, f5, i6 + 1) : null;
            Vec3 vec5 = obj3 == null ? Vec3.ZERO : TrailMeshBuilder.joinDirection(vec3, vec4, obj3, vec2);
            float f7 = Math.min(1.0F, f5 - (i6 - 1));
            float f8 = (i6 - 1 + f7) / i3;
            float f9 = (i6 - 1 + 0.5F * f7) / i3;
            float f10 = flag ? 0.65F + 0.35F * f9 : 1.0F - 0.65F * f9;
            if (flag) {
                float obj4 = Mth.clamp((f9 - 0.9F) * 10.0F, 0.0F, 1.0F);
                f10 *= 1.0F - 0.42F * obj4 * obj4 * (3.0F - 2.0F * obj4);
            }

            float obj5 = f3 * channel.width() * f10 * (1.0F + 0.22F * interpolate23(f9, f6));
            int i7 = blendColor19(i2, f2, flag, f8, f6);
            i = TrailMeshBuilder.appendSegmentWithClipDistances(floats, floats2, ints, ints2, i, vec3, vec4, vec2, zero, vec5, obj5, i5, i7);
            vec3 = vec4;
            vec4 = obj3;
            zero = vec5;
            i5 = i7;
        }

        return i;
    }

    private static Vec3 resolveVec318(Vec3[] vecArr, Vec3 vec, float f, int i) {
        Vec3 obj = i <= f ? vecArr[i] : vecArr[i - 1].lerp(vecArr[i], f - (i - 1));
        return obj.subtract(vec);
    }

    private static int blendColor19(int i, float f, boolean flag, float f2, float f3) {
        float obj = flag ? Mth.lerp(Mth.clamp(f2 * 9.0F, 0.0F, 1.0F), 0.17F, 0.94F) : 0.76F - 0.36F * f2;
        return RenderColors.withOpacity(f * obj * (0.9F + 0.25F * interpolate23(f2, f3)), i);
    }

    private static float interpolate23(float f, float f2) {
        return f2 < 0.0F ? 0.0F : 1.0F - Mth.clamp(Math.abs(f - f2) * 4.0F, 0.0F, 1.0F);
    }

    private static AtmosphereLightning.Flash resolveFlash(float f, float[] floats) {
        if (f < 0.105F) {
            return new AtmosphereLightning.Flash(Math.max(0.0F, 0.09F + 0.19F * f / 0.105F), -1.0F);
        }

        float obj = 0.13F * Math.max(0.0F, (0.74F - f) / 0.635F);
        float f2 = -1.0F;

        for (int i = 0; i < floats.length; i++) {
            float obj2 = f - floats[i];
            if (obj2 < 0.0F) {
                break;
            }

            float obj3 = Math.max(0.0F, 1.0F - obj2 / 0.16F);
            obj = Math.max(obj, (1.0F - i * 0.15F) * obj3 * obj3);
            if (obj2 < 0.075F) {
                f2 = 1.0F - obj2 / 0.075F;
            }
        }

        return new AtmosphereLightning.Flash(obj, f2);
    }

    private static int computeIndex144(float[] floats, float[] floats2, int[] ints, int i, Vec3 vec, Vector3f vector3f, Vector3f vector3f2, float f, int i2) {
        return TrailMeshBuilder.appendOrientedQuad(
            floats,
            floats2,
            ints,
            i,
            (float)vec.x,
            (float)vec.y,
            (float)vec.z,
            vector3f.x,
            vector3f.y,
            vector3f.z,
            vector3f2.x,
            vector3f2.y,
            vector3f2.z,
            f,
            0.0F,
            1.0F,
            0.0F,
            1.0F,
            i2
        );
    }

    private static long computeKey22(double d) {
        return (long)(d * 1.0E9);
    }

    public static long readValue986(double d) {
        return computeKey22(d);
    }

    static {
        VertexFormat positionTexLightmapColor = DefaultVertexFormat.POSITION_TEX_LIGHTMAP_COLOR;
        RenderType renderType = ClientRenderTypes.type("lightning_channel", "lightning_channel", positionTexLightmapColor, true, false, false);
        renderType6 = renderType;
    }

    public record Channel(Vec3[] points, float width, float startsAt, float growTime) {
        public float revealTimeAt(int i) {
            return this.startsAt + this.growTime * i / (this.points.length - 1);
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(
                this, AtmosphereLightning.Channel.class, "points;width;startsAt;growTime", "1:points\n1:width\n1:startsAt\n1:growTime"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this, AtmosphereLightning.Channel.class, "points;width;startsAt;growTime", "1:points\n1:width\n1:startsAt\n1:growTime"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this, obj, AtmosphereLightning.Channel.class, "points;width;startsAt;growTime", "1:points\n1:width\n1:startsAt\n1:growTime"
            );
        }
    }

    public record Flash(float brightness, float returnFront) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, AtmosphereLightning.Flash.class, "brightness;returnFront", "1:brightness\n1:returnFront");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, AtmosphereLightning.Flash.class, "brightness;returnFront", "1:brightness\n1:returnFront");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, AtmosphereLightning.Flash.class, "brightness;returnFront", "1:brightness\n1:returnFront");
        }
    }

    public record Settings(int strikesPerMinute, int range, int forks, int color, float brightness, float thunder, boolean skyFlash) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                AtmosphereLightning.Settings.class,
                "strikesPerMinute;range;forks;color;brightness;thunder;skyFlash",
                "1:strikesPerMinute\n1:range\n1:forks\n1:color\n1:brightness\n1:thunder\n1:skyFlash"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                AtmosphereLightning.Settings.class,
                "strikesPerMinute;range;forks;color;brightness;thunder;skyFlash",
                "1:strikesPerMinute\n1:range\n1:forks\n1:color\n1:brightness\n1:thunder\n1:skyFlash"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                AtmosphereLightning.Settings.class,
                "strikesPerMinute;range;forks;color;brightness;thunder;skyFlash",
                "1:strikesPerMinute\n1:range\n1:forks\n1:color\n1:brightness\n1:thunder\n1:skyFlash"
            );
        }
    }

    public record Spark(Vec3 velocity, float life) {
        public Vec3 at(Vec3 vec, float f) {
            return vec.add(this.velocity.x * f, 0.07 + this.velocity.y * f - 8.0F * f * f, this.velocity.z * f);
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, AtmosphereLightning.Spark.class, "velocity;life", "1:velocity\n1:life");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, AtmosphereLightning.Spark.class, "velocity;life", "1:velocity\n1:life");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, AtmosphereLightning.Spark.class, "velocity;life", "1:velocity\n1:life");
        }
    }

    public static final class Strike {
        public final List entries118 = new ArrayList();
        public final List entries119 = new ArrayList();
        public final Vec3 position5;
        public final long stamp408;
        public final long stamp409;
        public final float[] ratioArray106;
        public final boolean enabled439;
        public boolean enabled440;
        public boolean enabled441;

        public Strike(Vec3 vec, double d, long l, boolean flag, RandomGenerator randomGenerator) {
            this.position5 = vec;
            this.stamp408 = l;
            this.stamp409 = l + AtmosphereLightning.readValue986(0.105F + d / 343.0);
            this.enabled439 = d < 52.0;
            this.enabled441 = !flag;
            this.enabled440 = !flag;
            this.ratioArray106 = new float[2 + randomGenerator.nextInt(3)];
            this.ratioArray106[0] = 0.105F;

            for (int i = 1; i < this.ratioArray106.length; i++) {
                this.ratioArray106[i] = this.ratioArray106[i - 1] + randomGenerator.nextFloat(0.075F, 0.145F);
            }
        }

        public float age(long l) {
            return (float)((l - this.stamp408) / 1.0E9);
        }
    }
}
