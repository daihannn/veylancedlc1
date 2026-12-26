package ru.veylance.client.cosmetic;

public final class CosmeticPoseInputs {
    public float timeSeconds;
    public float deltaSeconds;
    public float walkAnimationSpeed;
    public float airborneBlend;
    public boolean slimModel;

    public static CosmeticPoseInputs atTime(float timeSeconds) {
        CosmeticPoseInputs cosmeticPoseInputs = new CosmeticPoseInputs();
        cosmeticPoseInputs.timeSeconds = timeSeconds;
        return cosmeticPoseInputs;
    }
}
