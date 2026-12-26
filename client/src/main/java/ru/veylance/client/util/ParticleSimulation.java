package ru.veylance.client.util;

public final class ParticleSimulation {
    public static final int COLLISION_FLAG = 1;
    public static final int PULSE_FLAG = 2;
    private static final float VERTICAL_RESTITUTION = 0.38F;
    private static final float SIDE_RESTITUTION = 0.25F;
    private static final float BOUNCE_FRICTION = 0.72F;
    private static final float MIN_BOUNCE_SPEED = 0.9F;
    private static final float GROUND_DRAG = 9.0F;
    public final int capacity;
    public final double[] x;
    public final double[] y;
    public final double[] z;
    public final float[] velocityX;
    public final float[] velocityY;
    public final float[] velocityZ;
    public final float[] age;
    public final float[] lifetime;
    public final float[] size;
    public final float[] drag;
    public final float[] gravity;
    public final float[] phase;
    public final float[] opacity;
    public final int[] rgb;
    public final int[] flags;
    private final boolean[] grounded;
    private int count;
    private int nextReplacement;

    public ParticleSimulation(int i) {
        this.capacity = i;
        this.x = new double[i];
        this.y = new double[i];
        this.z = new double[i];
        this.velocityX = new float[i];
        this.velocityY = new float[i];
        this.velocityZ = new float[i];
        this.age = new float[i];
        this.lifetime = new float[i];
        this.size = new float[i];
        this.drag = new float[i];
        this.gravity = new float[i];
        this.phase = new float[i];
        this.opacity = new float[i];
        this.rgb = new int[i];
        this.flags = new int[i];
        this.grounded = new boolean[i];
    }

    public int count() {
        return this.count;
    }

    public void clear() {
        this.count = 0;
        this.nextReplacement = 0;
    }

    public int spawn(
        double x,
        double y,
        double z,
        float velocityX,
        float velocityY,
        float velocityZ,
        float lifetime,
        float size,
        float drag,
        float gravity,
        int rgb,
        float opacity,
        int flags,
        float delaySeconds,
        float phase
    ) {
        if (lifetime > 0.0F
            && size > 0.0F
            && Double.isFinite(x)
            && Double.isFinite(y)
            && Double.isFinite(z)
            && Float.isFinite(velocityX)
            && Float.isFinite(velocityY)
            && Float.isFinite(velocityZ)) {
            int obj;
            if (this.count < this.capacity) {
                obj = this.count++;
            } else {
                obj = this.nextReplacement;
                this.nextReplacement = (this.nextReplacement + 1) % this.capacity;
            }

            this.x[obj] = x;
            this.y[obj] = y;
            this.z[obj] = z;
            this.velocityX[obj] = velocityX;
            this.velocityY[obj] = velocityY;
            this.velocityZ[obj] = velocityZ;
            this.age[obj] = -Math.max(0.0F, delaySeconds);
            this.lifetime[obj] = lifetime;
            this.size[obj] = size;
            this.drag[obj] = Math.max(0.0F, drag);
            this.gravity[obj] = gravity;
            this.phase[obj] = phase;
            this.opacity[obj] = opacity;
            this.rgb[obj] = rgb & 16777215;
            this.flags[obj] = flags;
            this.grounded[obj] = false;
            return obj;
        } else {
            return -1;
        }
    }

    public void tick(float deltaSeconds, float collisionSizeScale, ParticleSimulation.Collider collider) {
        if (deltaSeconds > 0.0F) {
            int obj = 0;

            while (obj < this.count) {
                this.age[obj] = this.age[obj] + deltaSeconds;
                if (this.age[obj] >= this.lifetime[obj]) {
                    this.remove(obj);
                } else if (this.age[obj] < 0.0F) {
                    obj++;
                } else {
                    float obj2 = Math.min(deltaSeconds, this.age[obj]);
                    float f = (float)Math.exp(-this.drag[obj] * obj2);
                    boolean flag = (this.flags[obj] & 1) != 0 && collider != null;
                    double d = Math.max(0.0F, this.size[obj] * collisionSizeScale);
                    if (this.grounded[obj]
                        && (!flag || !(this.velocityY[obj] <= 0.0F) || !collider.collidesAt(this.x[obj], this.y[obj] - d - 0.03, this.z[obj]))) {
                        this.grounded[obj] = false;
                    }

                    if (this.grounded[obj]) {
                        float obj3 = (float)Math.exp(-9.0F * obj2);
                        this.velocityX[obj] = this.velocityX[obj] * obj3;
                        this.velocityZ[obj] = this.velocityZ[obj] * obj3;
                    } else {
                        this.velocityY[obj] = this.velocityY[obj] - this.gravity[obj] * obj2;
                    }

                    this.velocityX[obj] = this.velocityX[obj] * f;
                    this.velocityY[obj] = this.velocityY[obj] * f;
                    this.velocityZ[obj] = this.velocityZ[obj] * f;
                    double d4 = this.x[obj] + this.velocityX[obj] * obj2;
                    double d2 = this.y[obj] + this.velocityY[obj] * obj2;
                    double d3 = this.z[obj] + this.velocityZ[obj] * obj2;
                    if (flag) {
                        double obj4 = this.velocityY[obj] < 0.0F ? d2 - d : d2 + d;
                        if (collider.collidesAt(this.x[obj], obj4, this.z[obj])) {
                            if (this.velocityY[obj] < 0.0F) {
                                double obj5 = collider.top(this.x[obj], obj4, this.z[obj]);
                                d2 = obj5 > this.y[obj] - d + 0.6 ? this.y[obj] : obj5 + d;
                                float f2 = -this.velocityY[obj];
                                if (f2 > 0.9F) {
                                    this.velocityY[obj] = f2 * 0.38F;
                                    this.velocityX[obj] = this.velocityX[obj] * 0.72F;
                                    this.velocityZ[obj] = this.velocityZ[obj] * 0.72F;
                                } else {
                                    this.velocityY[obj] = 0.0F;
                                    this.grounded[obj] = true;
                                }
                            } else {
                                d2 = this.y[obj];
                                this.velocityY[obj] = 0.0F;
                            }
                        }

                        if (collider.collidesAt(d4 + Math.signum(this.velocityX[obj]) * d, d2, this.z[obj])) {
                            d4 = this.x[obj];
                            this.velocityX[obj] = -this.velocityX[obj] * 0.25F;
                        }

                        if (collider.collidesAt(d4, d2, d3 + Math.signum(this.velocityZ[obj]) * d)) {
                            d3 = this.z[obj];
                            this.velocityZ[obj] = -this.velocityZ[obj] * 0.25F;
                        }
                    }

                    this.x[obj] = d4;
                    this.y[obj] = d2;
                    this.z[obj] = d3;
                    obj++;
                }
            }
        }
    }

    private void remove(int index) {
        int obj = --this.count;
        if (index != obj) {
            this.x[index] = this.x[obj];
            this.y[index] = this.y[obj];
            this.z[index] = this.z[obj];
            this.velocityX[index] = this.velocityX[obj];
            this.velocityY[index] = this.velocityY[obj];
            this.velocityZ[index] = this.velocityZ[obj];
            this.age[index] = this.age[obj];
            this.lifetime[index] = this.lifetime[obj];
            this.size[index] = this.size[obj];
            this.drag[index] = this.drag[obj];
            this.gravity[index] = this.gravity[obj];
            this.phase[index] = this.phase[obj];
            this.opacity[index] = this.opacity[obj];
            this.rgb[index] = this.rgb[obj];
            this.flags[index] = this.flags[obj];
            this.grounded[index] = this.grounded[obj];
        }

        if (this.nextReplacement >= this.count) {
            this.nextReplacement = 0;
        }
    }

    public interface Collider {
        public boolean collidesAt(double d, double d2, double d3);

        public double top(double d, double d2, double d3);
    }
}
