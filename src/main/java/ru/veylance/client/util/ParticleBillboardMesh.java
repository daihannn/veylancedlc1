package ru.veylance.client.util;

public final class ParticleBillboardMesh {
    public static final float SIZE_SCALE = 2.2F;
    public static final float NEAR_SHIFT_SCALE = 0.6F;
    private static final float MIN_PIXEL_SIZE = 5.0F;
    public float[] positions = new float[0];
    public float[] uvs = new float[0];
    public int[] colors = new int[0];
    public int vertexCount;

    public void build(
        ParticleSimulation particles,
        double cameraX,
        double cameraY,
        double cameraZ,
        float rightX,
        float rightY,
        float rightZ,
        float upX,
        float upY,
        float upZ,
        float pixelScale,
        float sizeScale,
        float opacityScale
    ) {
        int obj = particles.count();
        if (this.positions.length < obj * 12) {
            int obj2 = Math.max(obj, 64) * 2;
            this.positions = new float[obj2 * 12];
            this.uvs = new float[obj2 * 8];
            this.colors = new int[obj2 * 4];
        }

        this.vertexCount = 0;

        for (int i = 0; i < obj; i++) {
            float obj3 = particles.age[i];
            if (!(obj3 < 0.0F)) {
                float obj4 = Math.min(1.0F, obj3 / particles.lifetime[i]);
                float f = (float)(particles.x[i] - cameraX);
                float f2 = (float)(particles.y[i] - cameraY);
                float f3 = (float)(particles.z[i] - cameraZ);
                float f4 = (float)Math.sqrt(f * f + f2 * f2 + f3 * f3);
                float f5 = envelope(obj4) * particles.opacity[i] * opacityScale * smooth(0.25F, 1.1F, f4);
                if ((particles.flags[i] & 2) != 0) {
                    f5 *= 0.55F + 0.45F * (float)Math.sin(obj3 * 13.0F + particles.phase[i] * (float) (Math.PI * 2));
                }

                float obj5 = particles.size[i] * 2.2F * sizeScale * sizeCurve(obj4);
                float f6 = f4 * pixelScale * 5.0F;
                if (obj5 < f6) {
                    float obj6 = obj5 / f6;
                    f5 *= obj6 * obj6;
                    obj5 = f6;
                }

                if (!(f5 < 0.004F)) {
                    float obj7 = 1.0F - Math.min(0.6F * obj5, f4 * 0.5F) / f4;
                    f *= obj7;
                    f2 *= obj7;
                    f3 *= obj7;
                    obj5 *= obj7;
                    this.vertexCount = this.appendQuad(
                        this.vertexCount,
                        f,
                        f2,
                        f3,
                        rightX * obj5,
                        rightY * obj5,
                        rightZ * obj5,
                        upX * obj5,
                        upY * obj5,
                        upZ * obj5,
                        Math.round(Math.min(1.0F, f5) * 255.0F) << 24 | particles.rgb[i]
                    );
                }
            }
        }
    }

    private int appendQuad(int firstVertex, float x, float y, float z, float rightX, float rightY, float rightZ, float upX, float upY, float upZ, int argb) {
        for (int i = 0; i < 4; i++) {
            int obj = i != 1 && i != 2 ? -1 : 1;
            int i2 = i >= 2 ? 1 : -1;
            this.positions[firstVertex * 3] = x + rightX * obj + upX * i2;
            this.positions[firstVertex * 3 + 1] = y + rightY * obj + upY * i2;
            this.positions[firstVertex * 3 + 2] = z + rightZ * obj + upZ * i2;
            this.uvs[firstVertex * 2] = obj > 0 ? 1.0F : 0.0F;
            this.uvs[firstVertex * 2 + 1] = i2 > 0 ? 1.0F : 0.0F;
            this.colors[firstVertex++] = argb;
        }

        return firstVertex;
    }

    public static float envelope(float lifeProgress) {
        return smooth(0.0F, 0.08F, lifeProgress) * (1.0F - smooth(0.45F, 1.0F, lifeProgress));
    }

    public static float interpolate43(float f) {
        return 1.32F * f;
    }

    public static float sizeCurve(float lifeProgress) {
        return (0.55F + 0.45F * smooth(0.0F, 0.12F, lifeProgress)) * (1.0F - 0.35F * lifeProgress);
    }

    public static float smooth(float edge0, float edge1, float value) {
        float obj = Math.max(0.0F, Math.min(1.0F, (value - edge0) / (edge1 - edge0)));
        return obj * obj * (3.0F - 2.0F * obj);
    }

    public static int mix(int fromRgb, int toRgb, float progress) {
        float obj = Math.max(0.0F, Math.min(1.0F, progress));
        int i = Math.round((fromRgb >> 16 & 0xFF) + ((toRgb >> 16 & 0xFF) - (fromRgb >> 16 & 0xFF)) * obj);
        int i2 = Math.round((fromRgb >> 8 & 0xFF) + ((toRgb >> 8 & 0xFF) - (fromRgb >> 8 & 0xFF)) * obj);
        int i3 = Math.round((fromRgb & 0xFF) + ((toRgb & 0xFF) - (fromRgb & 0xFF)) * obj);
        return i << 16 | i2 << 8 | i3;
    }
}
