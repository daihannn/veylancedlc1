package ru.veylance.client.util;

import java.util.ArrayList;
import java.util.List;

public final class BikeMotionPath {
    private static final float SAMPLE_SPACING = 0.1F;
    private static final int CURVATURE_RADIUS = 5;
    private final double[] sampleX;
    private final double[] sampleZ;
    private final float[] distances;
    private final float[] yaws;
    private final float[] curvatures;
    private final float[] speeds;
    private final int lastIndex;
    public final float length;

    private BikeMotionPath(
        double[] sampleX, double[] sampleZ, float initialSpeed, float maximumSpeed, float lateralAcceleration, float acceleration, float deceleration
    ) {
        this.sampleX = sampleX;
        this.sampleZ = sampleZ;
        this.lastIndex = sampleX.length - 1;
        this.distances = new float[this.lastIndex + 1];
        this.yaws = new float[this.lastIndex + 1];
        this.curvatures = new float[this.lastIndex + 1];
        this.speeds = new float[this.lastIndex + 1];

        for (int pointIndex = 1; pointIndex <= this.lastIndex; pointIndex++) {
            this.distances[pointIndex] = this.distances[pointIndex - 1]
                + (float)Math.hypot(sampleX[pointIndex] - sampleX[pointIndex - 1], sampleZ[pointIndex] - sampleZ[pointIndex - 1]);
        }

        this.length = this.distances[this.lastIndex];

        for (int yawIndex = 0; yawIndex <= this.lastIndex; yawIndex++) {
            int previousIndex = Math.max(0, yawIndex - 1);
            int nextIndex = Math.min(this.lastIndex, yawIndex + 1);
            this.yaws[yawIndex] = (float)Math.toDegrees(Math.atan2(-(sampleX[nextIndex] - sampleX[previousIndex]), sampleZ[nextIndex] - sampleZ[previousIndex]));
        }

        float[] rawCurvatures = new float[this.lastIndex + 1];

        for (int curvatureIndex = 0; curvatureIndex <= this.lastIndex; curvatureIndex++) {
            int previousCurvatureIndex = Math.max(0, curvatureIndex - 1);
            int nextCurvatureIndex = Math.min(this.lastIndex, curvatureIndex + 1);
            float spanDistance = this.distances[nextCurvatureIndex] - this.distances[previousCurvatureIndex];
            rawCurvatures[curvatureIndex] = spanDistance <= 1.0E-6F
                ? 0.0F
                : (float)Math.toRadians(wrap(this.yaws[nextCurvatureIndex] - this.yaws[previousCurvatureIndex])) / spanDistance;
        }

        for (int smoothIndex = 0; smoothIndex <= this.lastIndex; smoothIndex++) {
            float curvatureSum = 0.0F;
            int sampleCount = 0;

            for (int neighborIndex = Math.max(0, smoothIndex - 5); neighborIndex <= Math.min(this.lastIndex, smoothIndex + 5); neighborIndex++) {
                curvatureSum += rawCurvatures[neighborIndex];
                sampleCount++;
            }

            this.curvatures[smoothIndex] = curvatureSum / sampleCount;
        }

        for (int speedIndex = 0; speedIndex <= this.lastIndex; speedIndex++) {
            this.speeds[speedIndex] = (float)Math.min(maximumSpeed, Math.sqrt(lateralAcceleration / Math.max(Math.abs(this.curvatures[speedIndex]), 1.0E-4F)));
        }

        this.speeds[0] = Math.min(this.speeds[0], initialSpeed);
        this.speeds[this.lastIndex] = 0.0F;

        for (int brakingIndex = this.lastIndex - 1; brakingIndex >= 0; brakingIndex--) {
            this.speeds[brakingIndex] = (float)Math.min(
                this.speeds[brakingIndex],
                Math.sqrt(
                    this.speeds[brakingIndex + 1] * this.speeds[brakingIndex + 1]
                        + 2.0F * deceleration * (this.distances[brakingIndex + 1] - this.distances[brakingIndex])
                )
            );
        }

        for (int accelerationIndex = 1; accelerationIndex <= this.lastIndex; accelerationIndex++) {
            this.speeds[accelerationIndex] = (float)Math.min(
                this.speeds[accelerationIndex],
                Math.sqrt(
                    this.speeds[accelerationIndex - 1] * this.speeds[accelerationIndex - 1]
                        + 2.0F * acceleration * (this.distances[accelerationIndex] - this.distances[accelerationIndex - 1])
                )
            );
        }
    }

    public static BikeMotionPath hairpin(
        double originX,
        double originZ,
        float yaw,
        int side,
        float innerOffset,
        float radius,
        float startLocalZ,
        float turnDepth,
        float initialSpeed,
        float maximumSpeed,
        float lateralAcceleration,
        float acceleration,
        float deceleration
    ) {
        ArrayList localPoints = new ArrayList();
        float outerOffset = innerOffset + 2.0F * radius;

        for (float approachZ = startLocalZ; approachZ > -turnDepth; approachZ -= 0.1F) {
            localPoints.add(new double[]{side * outerOffset, approachZ});
        }

        int arcSteps = Math.max(8, Math.round((float) Math.PI * radius / 0.1F));

        for (int arcIndex = 0; arcIndex <= arcSteps; arcIndex++) {
            double arcAngle = Math.PI * arcIndex / arcSteps;
            localPoints.add(new double[]{side * (innerOffset + radius + radius * Math.cos(arcAngle)), -turnDepth - radius * Math.sin(arcAngle)});
        }

        for (float departureZ = -turnDepth + 0.1F; departureZ < 0.0F; departureZ += 0.1F) {
            localPoints.add(new double[]{side * innerOffset, departureZ});
        }

        localPoints.add(new double[]{side * innerOffset, 0.0});
        return fromLocalPoints(localPoints, originX, originZ, yaw, initialSpeed, maximumSpeed, lateralAcceleration, acceleration, deceleration);
    }

    public static BikeMotionPath rollUp(
        double originX,
        double originZ,
        float yaw,
        int side,
        float offset,
        float approachLength,
        float initialSpeed,
        float maximumSpeed,
        float acceleration,
        float deceleration
    ) {
        ArrayList localPoints = new ArrayList();

        for (float localZ = -approachLength; localZ < 0.0F; localZ += 0.1F) {
            localPoints.add(new double[]{side * offset, localZ});
        }

        localPoints.add(new double[]{side * offset, 0.0});
        return fromLocalPoints(localPoints, originX, originZ, yaw, initialSpeed, maximumSpeed, 8.0F, acceleration, deceleration);
    }

    public static BikeMotionPath between(
        double startX,
        double startZ,
        float startYaw,
        double endX,
        double endZ,
        float endYaw,
        float turnRadius,
        float initialSpeed,
        float maximumSpeed,
        float lateralAcceleration,
        float acceleration,
        float deceleration
    ) {
        double startHeading = Math.toRadians(startYaw) + (Math.PI / 2);
        double endHeading = Math.toRadians(endYaw) + (Math.PI / 2);
        double deltaX = endX - startX;
        double deltaZ = endZ - startZ;
        double normalizedDistance = Math.hypot(deltaX, deltaZ) / turnRadius;
        double bearing = Math.atan2(deltaZ, deltaX);
        double relativeStart = wrapRadians(startHeading - bearing);
        double relativeEnd = wrapRadians(endHeading - bearing);
        double startSine = Math.sin(relativeStart);
        double endSine = Math.sin(relativeEnd);
        double startCosine = Math.cos(relativeStart);
        double endCosine = Math.cos(relativeEnd);
        double relativeCosine = Math.cos(relativeStart - relativeEnd);
        double shortestLength = Double.MAX_VALUE;
        int[] selectedDirections = null;
        double[] selectedLengths = null;

        for (int candidateIndex = 0; candidateIndex < 6; candidateIndex++) {
            double firstArc;
            double lastArc;
            double middleLength;
            int[] directions;
            switch (candidateIndex) {
                case 0:
                    double positiveStraightSquared = 2.0
                        + normalizedDistance * normalizedDistance
                        - 2.0 * relativeCosine
                        + 2.0 * normalizedDistance * (startSine - endSine);
                    if (positiveStraightSquared < 0.0) {
                        continue;
                    }

                    double positiveTangent = Math.atan2(endCosine - startCosine, normalizedDistance + startSine - endSine);
                    firstArc = wrapRadians(-relativeStart + positiveTangent);
                    middleLength = Math.sqrt(positiveStraightSquared);
                    lastArc = wrapRadians(relativeEnd - positiveTangent);
                    directions = new int[]{1, 0, 1};
                    break;
                case 1:
                    double negativeStraightSquared = 2.0
                        + normalizedDistance * normalizedDistance
                        - 2.0 * relativeCosine
                        + 2.0 * normalizedDistance * (endSine - startSine);
                    if (negativeStraightSquared < 0.0) {
                        continue;
                    }

                    double negativeTangent = Math.atan2(startCosine - endCosine, normalizedDistance - startSine + endSine);
                    firstArc = wrapRadians(relativeStart - negativeTangent);
                    middleLength = Math.sqrt(negativeStraightSquared);
                    lastArc = wrapRadians(-relativeEnd + negativeTangent);
                    directions = new int[]{-1, 0, -1};
                    break;
                case 2:
                    double positiveNegativeSquared = -2.0
                        + normalizedDistance * normalizedDistance
                        + 2.0 * relativeCosine
                        + 2.0 * normalizedDistance * (startSine + endSine);
                    if (positiveNegativeSquared < 0.0) {
                        continue;
                    }

                    middleLength = Math.sqrt(positiveNegativeSquared);
                    double positiveNegativeTangent = Math.atan2(-startCosine - endCosine, normalizedDistance + startSine + endSine)
                        - Math.atan2(-2.0, middleLength);
                    firstArc = wrapRadians(-relativeStart + positiveNegativeTangent);
                    lastArc = wrapRadians(-relativeEnd + positiveNegativeTangent);
                    directions = new int[]{1, 0, -1};
                    break;
                case 3:
                    double negativePositiveSquared = normalizedDistance * normalizedDistance
                        - 2.0
                        + 2.0 * relativeCosine
                        - 2.0 * normalizedDistance * (startSine + endSine);
                    if (negativePositiveSquared < 0.0) {
                        continue;
                    }

                    middleLength = Math.sqrt(negativePositiveSquared);
                    double negativePositiveTangent = Math.atan2(startCosine + endCosine, normalizedDistance - startSine - endSine)
                        - Math.atan2(2.0, middleLength);
                    firstArc = wrapRadians(relativeStart - negativePositiveTangent);
                    lastArc = wrapRadians(relativeEnd - negativePositiveTangent);
                    directions = new int[]{-1, 0, 1};
                    break;
                case 4:
                    double negativeArcCosine = (
                            6.0 - normalizedDistance * normalizedDistance + 2.0 * relativeCosine + 2.0 * normalizedDistance * (startSine - endSine)
                        )
                        / 8.0;
                    if (Math.abs(negativeArcCosine) > 1.0) {
                        continue;
                    }

                    middleLength = wrapRadians((Math.PI * 2) - Math.acos(negativeArcCosine));
                    firstArc = wrapRadians(relativeStart - Math.atan2(startCosine - endCosine, normalizedDistance - startSine + endSine) + middleLength / 2.0);
                    lastArc = wrapRadians(relativeStart - relativeEnd - firstArc + middleLength);
                    directions = new int[]{-1, 1, -1};
                    break;
                default:
                    double positiveArcCosine = (
                            6.0 - normalizedDistance * normalizedDistance + 2.0 * relativeCosine + 2.0 * normalizedDistance * (endSine - startSine)
                        )
                        / 8.0;
                    if (Math.abs(positiveArcCosine) > 1.0) {
                        continue;
                    }

                    middleLength = wrapRadians((Math.PI * 2) - Math.acos(positiveArcCosine));
                    firstArc = wrapRadians(-relativeStart - Math.atan2(startCosine - endCosine, normalizedDistance + startSine - endSine) + middleLength / 2.0);
                    lastArc = wrapRadians(relativeEnd - relativeStart - firstArc + middleLength);
                    directions = new int[]{1, -1, 1};
            }

            if (firstArc + middleLength + lastArc < shortestLength) {
                shortestLength = firstArc + middleLength + lastArc;
                selectedDirections = directions;
                selectedLengths = new double[]{firstArc, middleLength, lastArc};
            }
        }

        double[] segmentDistances = new double[3];
        double[] segmentX = new double[3];
        double[] segmentZ = new double[3];
        double[] segmentHeading = new double[3];
        double totalDistance = 0.0;
        double currentX = startX;
        double currentZ = startZ;
        double currentHeading = startHeading;

        for (int segmentIndex = 0; segmentIndex < 3; segmentIndex++) {
            segmentDistances[segmentIndex] = selectedDirections == null ? 0.0 : selectedLengths[segmentIndex] * turnRadius;
            segmentX[segmentIndex] = currentX;
            segmentZ[segmentIndex] = currentZ;
            segmentHeading[segmentIndex] = currentHeading;
            double[] segmentEnd = integrateSegment(
                currentX,
                currentZ,
                currentHeading,
                selectedDirections == null ? 0 : selectedDirections[segmentIndex],
                turnRadius,
                segmentDistances[segmentIndex]
            );
            currentX = segmentEnd[0];
            currentZ = segmentEnd[1];
            currentHeading = segmentEnd[2];
            totalDistance += segmentDistances[segmentIndex];
        }

        int steps = Math.max(1, (int)Math.ceil(totalDistance / 0.1F));
        double[] sampleX = new double[steps + 1];
        double[] sampleZ = new double[steps + 1];

        for (int pointIndex = 0; pointIndex <= steps; pointIndex++) {
            double remainingDistance = totalDistance * pointIndex / steps;
            int selectedSegment = 0;

            while (selectedSegment < 2 && remainingDistance > segmentDistances[selectedSegment]) {
                remainingDistance -= segmentDistances[selectedSegment++];
            }

            double[] samplePose = integrateSegment(
                segmentX[selectedSegment],
                segmentZ[selectedSegment],
                segmentHeading[selectedSegment],
                selectedDirections == null ? 0 : selectedDirections[selectedSegment],
                turnRadius,
                remainingDistance
            );
            sampleX[pointIndex] = samplePose[0];
            sampleZ[pointIndex] = samplePose[1];
        }

        sampleX[steps] = endX;
        sampleZ[steps] = endZ;
        BikeMotionPath path = new BikeMotionPath(sampleX, sampleZ, initialSpeed, maximumSpeed, lateralAcceleration, acceleration, deceleration);
        path.yaws[0] = wrap(startYaw);
        path.yaws[path.lastIndex] = wrap(endYaw);
        return path;
    }

    private static double[] integrateSegment(double x, double z, double heading, int direction, double radius, double distance) {
        if (direction == 0) {
            return new double[]{x + Math.cos(heading) * distance, z + Math.sin(heading) * distance, heading};
        }

        double endHeading = heading + direction * distance / radius;
        return new double[]{
            x + direction * radius * (Math.sin(endHeading) - Math.sin(heading)),
            z + direction * radius * (Math.cos(heading) - Math.cos(endHeading)),
            endHeading
        };
    }

    private static double wrapRadians(double angle) {
        double wrappedAngle = angle % (Math.PI * 2);
        return wrappedAngle < 0.0 ? wrappedAngle + (Math.PI * 2) : wrappedAngle;
    }

    private static BikeMotionPath fromLocalPoints(
        List points,
        double originX,
        double originZ,
        float yaw,
        float initialSpeed,
        float maximumSpeed,
        float lateralAcceleration,
        float acceleration,
        float deceleration
    ) {
        double yawRadians = Math.toRadians(yaw);
        double sine = Math.sin(yawRadians);
        double cosine = Math.cos(yawRadians);
        double[] sampleX = new double[points.size()];
        double[] sampleZ = new double[points.size()];

        for (int pointIndex = 0; pointIndex < sampleX.length; pointIndex++) {
            double localX = ((double[])points.get(pointIndex))[0];
            double localZ = ((double[])points.get(pointIndex))[1];
            sampleX[pointIndex] = originX + cosine * localX - sine * localZ;
            sampleZ[pointIndex] = originZ + sine * localX + cosine * localZ;
        }

        return new BikeMotionPath(sampleX, sampleZ, initialSpeed, maximumSpeed, lateralAcceleration, acceleration, deceleration);
    }

    public void at(float distance, BikeMotionPath.Pose pose) {
        float clampedDistance = Math.max(0.0F, Math.min(this.length, distance));
        int lowerIndex = 0;
        int upperIndex = this.lastIndex;

        while (upperIndex - lowerIndex > 1) {
            int middleIndex = lowerIndex + upperIndex >>> 1;
            if (this.distances[middleIndex] <= clampedDistance) {
                lowerIndex = middleIndex;
            } else {
                upperIndex = middleIndex;
            }
        }

        float spanDistance = this.distances[upperIndex] - this.distances[lowerIndex];
        float fraction = spanDistance <= 1.0E-6F ? 0.0F : (clampedDistance - this.distances[lowerIndex]) / spanDistance;
        pose.x = this.sampleX[lowerIndex] + (this.sampleX[upperIndex] - this.sampleX[lowerIndex]) * fraction;
        pose.z = this.sampleZ[lowerIndex] + (this.sampleZ[upperIndex] - this.sampleZ[lowerIndex]) * fraction;
        pose.yaw = this.yaws[lowerIndex] + wrap(this.yaws[upperIndex] - this.yaws[lowerIndex]) * fraction;
        pose.curvature = this.curvatures[lowerIndex] + (this.curvatures[upperIndex] - this.curvatures[lowerIndex]) * fraction;
        pose.speed = this.speeds[lowerIndex] + (this.speeds[upperIndex] - this.speeds[lowerIndex]) * fraction;
    }

    public double x(float fraction) {
        return this.sampleX[Math.round(Math.max(0.0F, Math.min(1.0F, fraction)) * this.lastIndex)];
    }

    public double z(float fraction) {
        return this.sampleZ[Math.round(Math.max(0.0F, Math.min(1.0F, fraction)) * this.lastIndex)];
    }

    public static float wrap(float angle) {
        float wrappedAngle = angle % 360.0F;
        if (wrappedAngle >= 180.0F) {
            wrappedAngle -= 360.0F;
        }

        if (wrappedAngle < -180.0F) {
            wrappedAngle += 360.0F;
        }

        return wrappedAngle;
    }

    public static final class Pose {
        public double x;
        public double z;
        public float yaw;
        public float speed;
        public float curvature;

        public Pose() {
        }
    }
}
