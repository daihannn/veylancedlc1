package ru.veylance.client.util;

public final class BikeSteeringState {
    public double x;
    public double z;
    public float yaw;
    public float speed;
    public float distanceMoved;
    public float curvature;

    public double step(double targetX, double targetZ, float targetSpeed, float deltaSeconds) {
        double deltaX = targetX - this.x;
        double deltaZ = targetZ - this.z;
        double targetDistance = Math.hypot(deltaX, deltaZ);
        float previousYaw = this.yaw;
        float yawError = targetDistance > 1.0E-4 ? BikeMotionPath.wrap((float)Math.toDegrees(Math.atan2(-deltaX, deltaZ)) - this.yaw) : 0.0F;
        float desiredSpeed = (float)Math.min(targetDistance * 3.2 + targetSpeed, 14.0);
        desiredSpeed *= Math.max(0.35F, (float)Math.cos(Math.toRadians(clamp(yawError, -80.0F, 80.0F))));
        this.speed = this.speed + clamp(desiredSpeed - this.speed, -9.0F * deltaSeconds, 7.0F * deltaSeconds);
        float maximumTurn = Math.max(140.0F, (float)Math.toDegrees(this.speed / 1.25F)) * deltaSeconds;
        this.yaw = BikeMotionPath.wrap(this.yaw + clamp(yawError, -maximumTurn, maximumTurn));
        double distanceMoved = this.speed * deltaSeconds;
        double headingRadians = Math.toRadians(this.yaw);
        this.x = this.x - Math.sin(headingRadians) * distanceMoved;
        this.z = this.z + Math.cos(headingRadians) * distanceMoved;
        this.distanceMoved = (float)distanceMoved;
        this.curvature = this.distanceMoved > 1.0E-5F ? (float)Math.toRadians(BikeMotionPath.wrap(this.yaw - previousYaw)) / this.distanceMoved : 0.0F;
        return Math.hypot(targetX - this.x, targetZ - this.z);
    }

    private static float clamp(float value, float minimum, float maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
