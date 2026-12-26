package ru.veylance.client.hud;
import ru.veylance.client.gui.GuiShapeRenderer;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class HudDragTrail {
    private static final int CAPACITY = 1024;
    private static final long HISTORY_NANOS = 1500000000L;
    private static final long MIN_RECORD_NANOS = 14000000L;
    private static final long OPEN_NANOS = 220000000L;
    private static final long CLOSE_NANOS = 700000000L;
    private static final float HALO_PADDING = 32.0F;
    private final float[] sampleX = new float[1024];
    private final float[] sampleY = new float[1024];
    private final float[] sampleWidth = new float[1024];
    private final float[] sampleHeight = new float[1024];
    private final long[] sampleTimes = new long[1024];
    private int head;
    private int size;
    private boolean recording;
    private boolean needsFirstSample;
    private float currentX;
    private float currentY;
    private float currentWidth;
    private float currentHeight;
    private long beganAtNanos;
    private long endedAtNanos;
    private float opacityAtEnd;

    public void begin(float x, float y, float width, float height) {
        this.begin(x, y, width, height, System.nanoTime());
    }

    public void begin(float x, float y, float width, float height, long nowNanos) {
        this.currentWidth = this.currentHeight = 0.0F;
        this.needsFirstSample = true;
        this.recording = true;
        this.beganAtNanos = nowNanos;
        this.record(x, y, width, height, nowNanos);
    }

    public void record(float x, float y, float width, float height) {
        this.record(x, y, width, height, System.nanoTime());
    }

    public void record(float x, float y, float width, float height, long nowNanos) {
        if (this.recording
            && Float.isFinite(x)
            && Float.isFinite(y)
            && Float.isFinite(width)
            && Float.isFinite(height)
            && !(width <= 0.0F)
            && !(height <= 0.0F)) {
            this.currentX = x;
            this.currentY = y;
            this.currentWidth = width;
            this.currentHeight = height;
            this.expireSamples(nowNanos);
            if (this.size > 0 && !this.needsFirstSample) {
                int previousIndex = (this.head + this.size - 1) % 1024;
                double travelDistance = Math.hypot((double)x - this.sampleX[previousIndex], (double)y - this.sampleY[previousIndex]);
                if (nowNanos - this.sampleTimes[previousIndex] >= 14000000L
                    && (
                        !(travelDistance < 2.0)
                            || !(Math.abs(width - this.sampleWidth[previousIndex]) < 2.0F)
                            || !(Math.abs(height - this.sampleHeight[previousIndex]) < 2.0F)
                    )) {
                    int steps = Math.max(1, Math.min(32, (int)Math.ceil(travelDistance / 18.0)));
                    float previousX = this.sampleX[previousIndex];
                    float previousY = this.sampleY[previousIndex];
                    float previousWidth = this.sampleWidth[previousIndex];
                    float previousHeight = this.sampleHeight[previousIndex];
                    long previousTime = this.sampleTimes[previousIndex];

                    for (int stepIndex = 1; stepIndex <= steps; stepIndex++) {
                        float fraction = (float)stepIndex / steps;
                        this.appendSample(
                            lerp(previousX, x, fraction),
                            lerp(previousY, y, fraction),
                            lerp(previousWidth, width, fraction),
                            lerp(previousHeight, height, fraction),
                            previousTime + Math.round((double)(nowNanos - previousTime) * fraction)
                        );
                    }
                }
            } else {
                this.needsFirstSample = false;
                this.appendSample(x, y, width, height, nowNanos);
            }
        }
    }

    private void appendSample(float x, float y, float width, float height, long nowNanos) {
        if (this.size == 1024) {
            this.head = (this.head + 1) % 1024;
            this.size--;
        }

        int sampleIndex = (this.head + this.size++) % 1024;
        this.sampleX[sampleIndex] = x;
        this.sampleY[sampleIndex] = y;
        this.sampleWidth[sampleIndex] = width;
        this.sampleHeight[sampleIndex] = height;
        this.sampleTimes[sampleIndex] = nowNanos;
    }

    public void end() {
        this.end(System.nanoTime());
    }

    public void end(long nowNanos) {
        if (this.recording) {
            this.opacityAtEnd = this.opacity(nowNanos);
            this.recording = false;
            this.endedAtNanos = nowNanos;
        }
    }

    public void draw(GuiGraphicsExtractor graphics) {
        long nowNanos = System.nanoTime();
        this.expireSamples(nowNanos);
        int tintRgb = mix(HudDrawing.count397, -1, 0.35F) & 16777215;

        for (int segmentIndex = 1; segmentIndex < this.size; segmentIndex++) {
            int previousIndex = (this.head + segmentIndex - 1) % 1024;
            int sampleIndex = (this.head + segmentIndex) % 1024;
            float segmentOpacity = sampleOpacity(this.sampleTimes[sampleIndex], nowNanos);
            if (!(segmentOpacity <= 0.01F)) {
                float startX = this.sampleX[previousIndex] + this.sampleWidth[previousIndex] / 2.0F;
                float startY = this.sampleY[previousIndex] + this.sampleHeight[previousIndex] / 2.0F;
                float endX = this.sampleX[sampleIndex] + this.sampleWidth[sampleIndex] / 2.0F;
                float endY = this.sampleY[sampleIndex] + this.sampleHeight[sampleIndex] / 2.0F;
                float thickness = 1.2F + 6.5F * segmentOpacity * segmentOpacity;
                line(graphics, startX, startY, endX, endY, thickness, Math.round(0.5F * segmentOpacity * 255.0F) << 24 | tintRgb, nowNanos);
            }
        }

        long lastSnapshotBucket = -1L;

        for (int snapshotIndex = 0; snapshotIndex < this.size; snapshotIndex++) {
            int snapshotArrayIndex = (this.head + snapshotIndex) % 1024;
            long snapshotBucket = this.sampleTimes[snapshotArrayIndex] / 70000000L;
            if (snapshotBucket != lastSnapshotBucket) {
                lastSnapshotBucket = snapshotBucket;
                float snapshotOpacity = sampleOpacity(this.sampleTimes[snapshotArrayIndex], nowNanos);
                if (!(snapshotOpacity <= 0.02F)) {
                    float inset = (1.0F - snapshotOpacity) * 6.0F;
                    float snapshotX = this.sampleX[snapshotArrayIndex] + inset;
                    float snapshotY = this.sampleY[snapshotArrayIndex] + inset;
                    float snapshotWidth = this.sampleWidth[snapshotArrayIndex] - inset * 2.0F;
                    float snapshotHeight = this.sampleHeight[snapshotArrayIndex] - inset * 2.0F;
                    if (!(snapshotWidth <= 2.0F) && !(snapshotHeight <= 2.0F)) {
                        float snapshotRadius = Math.min(9.0F, Math.min(snapshotWidth, snapshotHeight) / 2.0F);
                        GuiShapeRenderer.INSTANCE
                            .render191(
                                graphics,
                                snapshotX,
                                snapshotY,
                                snapshotWidth,
                                snapshotHeight,
                                snapshotRadius,
                                Math.round(0.07F * snapshotOpacity * 255.0F) << 24 | tintRgb
                            );
                        GuiShapeRenderer.INSTANCE
                            .outline(
                                graphics,
                                snapshotX,
                                snapshotY,
                                snapshotWidth,
                                snapshotHeight,
                                snapshotRadius,
                                Math.round(0.42F * snapshotOpacity * snapshotOpacity * 255.0F) << 24 | tintRgb,
                                1.25F
                            );
                    }
                }
            }
        }

        float currentOpacity = this.opacity(nowNanos);
        if (this.currentWidth > 0.0F && this.currentHeight > 0.0F && currentOpacity > 0.01F) {
            drawHalo(graphics, this.currentX, this.currentY, this.currentWidth, this.currentHeight, 0.55F * currentOpacity, nowNanos);
        }
    }

    public float opacity(long nowNanos) {
        if (!(this.currentWidth <= 0.0F) && !(this.currentHeight <= 0.0F)) {
            return this.recording
                ? smooth((float)(nowNanos - this.beganAtNanos) / 2.2E8F)
                : this.opacityAtEnd * (1.0F - smooth((float)(nowNanos - this.endedAtNanos) / 7.0E8F));
        } else {
            return 0.0F;
        }
    }

    private static float sampleOpacity(long sampleTime, long nowNanos) {
        float ageFraction = Math.max(0.0F, Math.min(1.0F, (float)(nowNanos - sampleTime) / 1.5E9F));
        return 1.0F - smooth(ageFraction);
    }

    private static float smooth(float fraction) {
        double clampedFraction = Math.max(0.0F, Math.min(1.0F, fraction));
        return (float)(clampedFraction * clampedFraction * clampedFraction * (clampedFraction * (clampedFraction * 6.0 - 15.0) + 10.0));
    }

    private static float lerp(float from, float to, float fraction) {
        return (float)(from + ((double)to - from) * fraction);
    }

    private static void fog(GuiGraphicsExtractor graphics, float x, float y, float width, float height, float opacity, float progress) {
        if (!(opacity <= 0.004F)) {
            int tintRgb = mix(HudDrawing.count397, -1, 0.55F) & 16777215;
            float outerSpread = 18.0F + progress * 46.0F;
            float cornerRadius = Math.min(width, height) * 0.5F;
            float rise = progress * 6.0F;
            GuiShapeRenderer.INSTANCE
                .render186(
                    graphics,
                    x - outerSpread,
                    y - outerSpread - rise,
                    width + outerSpread * 2.0F,
                    height + outerSpread * 2.0F,
                    outerSpread + cornerRadius,
                    Math.round(opacity * 0.55F * 255.0F) << 24 | tintRgb,
                    3
                );
            float innerSpread = outerSpread * 0.45F;
            GuiShapeRenderer.INSTANCE
                .render186(
                    graphics,
                    x - innerSpread,
                    y - innerSpread - rise * 0.5F,
                    width + innerSpread * 2.0F,
                    height + innerSpread * 2.0F,
                    innerSpread + cornerRadius,
                    Math.round(opacity * 0.4F * (1.0F - progress) * 255.0F) << 24 | tintRgb,
                    3
                );
        }
    }

    private static int mix(int fromColor, int toColor, float fraction) {
        int fromRed = fromColor >> 16 & 0xFF;
        int fromGreen = fromColor >> 8 & 0xFF;
        int fromBlue = fromColor & 0xFF;
        int toRed = toColor >> 16 & 0xFF;
        int toGreen = toColor >> 8 & 0xFF;
        int toBlue = toColor & 0xFF;
        return 0xFF000000
            | Math.round(fromRed + (toRed - fromRed) * fraction) << 16
            | Math.round(fromGreen + (toGreen - fromGreen) * fraction) << 8
            | Math.round(fromBlue + (toBlue - fromBlue) * fraction);
    }

    private static void drawHalo(GuiGraphicsExtractor graphics, float x, float y, float width, float height, float opacity, long nowNanos) {
        int alpha = Math.round(opacity * 255.0F);
        if (alpha > 0) {
            int argb = alpha << 24 | HudDrawing.count397 & 16777215;
            int animationKey = (int)(nowNanos / 2000000L % 1000L);
            GuiShapeRenderer.INSTANCE.render186(graphics, x - 32.0F, y - 32.0F, width + 64.0F, height + 64.0F, 32.0F, argb, 7000 + animationKey);
        }
    }

    public static void line(GuiGraphicsExtractor graphics, float x0, float y0, float x1, float y1, float thickness, int argb, long nowNanos) {
        float length = (float)Math.hypot(x1 - x0, y1 - y0);
        if (!(length < 0.5F) && argb >>> 24 != 0) {
            graphics.pose().pushMatrix();
            graphics.pose().translate(x0, y0);
            graphics.pose().rotate((float)Math.atan2(y1 - y0, x1 - x0));
            int animationKey = (int)(nowNanos / 2000000L % 1000L);
            GuiShapeRenderer.INSTANCE.render186(graphics, 0.0F, -thickness * 0.5F, length, thickness, thickness * 0.5F, argb, 6000 + animationKey);
            graphics.pose().popMatrix();
        }
    }

    private void expireSamples(long nowNanos) {
        while (this.size > 0 && nowNanos - this.sampleTimes[this.head] > 1500000000L) {
            this.head = (this.head + 1) % 1024;
            this.size--;
        }
    }
}
