package ru.veylance.client.util;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import javax.sound.sampled.DataLine.Info;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;

public final class VehicleEngineAudio {
    public static final VehicleEngineAudio INSTANCE;
    private static final float SAMPLE_RATE = 44100.0F;
    private static final int CHUNK_SAMPLES = 512;
    private static final float[] GEAR_RATIOS;
    private volatile boolean active;
    private volatile VehicleModelFactory.Type type;
    private volatile float speed;
    private volatile float throttle;
    private volatile boolean wheelie;
    private volatile boolean airborne;
    private volatile float playersVolume = 1.0F;
    private volatile float sourceGain = 1.0F;
    private volatile List remoteSources = List.of();
    private volatile boolean pendingStartup;
    private volatile float pendingHopStrength;
    private volatile float pendingLandingStrength;
    private Thread audioThread;
    private volatile boolean running;
    private float currentGain;
    private float engineRpm = 1750.0F;
    private float smoothedThrottle;
    private int gear = 1;
    private float shiftSeconds;
    private float startupSeconds;
    private int firingCycles;
    private float cycleAmplitude = 1.0F;
    private float cycleDecay = 5.2F;
    private float cycleRateFactor = 1.0F;
    private float previousSmoothedThrottle;
    private float transientCooldownSeconds;
    private double firingPhase;
    private double crankPhase;
    private double idleWobblePhase;
    private double hopPhase;
    private double impactPhase;
    private float transientNoiseEnvelope;
    private float hopOscillatorEnvelope;
    private float hopNoiseEnvelope;
    private float impactEnvelope;
    private float impactFrequency = 85.0F;
    private float impactRattleEnvelope;
    private float carRevEnvelope;
    private float filter1Input1;
    private float filter1Input2;
    private float filter1Output1;
    private float filter1Output2;
    private float filter2Input1;
    private float filter2Input2;
    private float filter2Output1;
    private float filter2Output2;
    private float smoothedOutput;
    private float secondSmoothedOutput;
    private float previousCarNoise;
    private float highPassCarNoise;
    private float smoothedBikeNoise;
    private int noiseState = 1511506897;

    public VehicleEngineAudio.Engine engine() {
        return new VehicleEngineAudio.Engine(this.active, this.speed, this.throttle, this.wheelie, this.airborne);
    }

    public void setRemoteSources(List sources) {
        this.remoteSources = List.copyOf(sources);
        this.refreshVolume();
        if (!sources.isEmpty()) {
            this.ensureAudioThread();
        }
    }

    public void updateBike(float speed, float throttle, boolean wheelie, boolean airborne) {
        this.type = VehicleModelFactory.Type.PITBIKE;
        this.speed = Math.max(0.0F, speed);
        this.throttle = clamp(throttle, 0.0F, 1.0F);
        this.wheelie = wheelie;
        this.airborne = airborne;
        this.refreshVolume();
        if (!this.active) {
            this.pendingStartup = true;
            this.active = true;
        }

        this.ensureAudioThread();
    }

    public void startCar(VehicleModelFactory.Type type) {
        this.type = type;
        this.speed = 0.0F;
        this.throttle = 0.0F;
        this.wheelie = false;
        this.airborne = false;
        this.refreshVolume();
        if (!this.active) {
            this.active = true;
        }

        this.ensureAudioThread();
    }

    public void setSourceGain(float gain) {
        this.sourceGain = clamp(gain, 0.0F, 1.0F);
    }

    public void triggerStartup() {
        this.pendingStartup = true;
    }

    public void triggerHop(boolean boosted) {
        this.pendingHopStrength = boosted ? 1.55F : 1.0F;
    }

    public void triggerLanding(float impact) {
        this.pendingLandingStrength = Math.max(this.pendingLandingStrength, clamp(impact / 4.2F, 0.25F, 1.6F));
    }

    public void stop() {
        this.active = false;
        this.throttle = 0.0F;
        this.wheelie = false;
    }

    private void refreshVolume() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft != null && minecraft.options != null && !minecraft.isPaused() && minecraft.isWindowActive()) {
            this.playersVolume = clamp(minecraft.options.getFinalSoundSourceVolume(SoundSource.PLAYERS), 0.0F, 1.0F);
        } else {
            this.playersVolume = 0.0F;
        }
    }

    private synchronized void ensureAudioThread() {
        if (this.audioThread == null || !this.audioThread.isAlive()) {
            this.running = true;
            this.audioThread = new Thread(makeRunnable319(this), "Veylance vehicle audio");
            this.audioThread.setDaemon(true);
            this.audioThread.start();
        }
    }

    private void audioLoop() {
        AudioFormat audioFormat = new AudioFormat(44100.0F, 16, 2, true, false);
        byte[] stereoPcm = new byte[2048];
        VehicleEngineAudio.Mixer mixer = new VehicleEngineAudio.Mixer();
        SourceDataLine outputLine = null;
        int quietChunks = 0;

        while (this.running) {
            if (!this.active && this.currentGain < 0.001F && this.remoteSources.isEmpty() && VehicleEngineAudio.Mixer.readVoicesByPlayer(mixer).isEmpty()) {
                if (outputLine != null) {
                    try {
                        outputLine.stop();
                        outputLine.close();
                    } catch (Throwable err4) {
                    }

                    outputLine = null;
                }

                quietChunks = 0;

                try {
                    Thread.sleep(45L);
                } catch (Throwable failure2) {
                    if (failure2 instanceof InterruptedException interruptedException2) {
                        break;
                    }

                    throw Exceptions.rethrow(failure2);
                }
            } else {
                if (outputLine == null) {
                    try {
                        Info info = new Info(SourceDataLine.class, audioFormat);
                        if (!AudioSystem.isLineSupported(info)) {
                            this.running = false;
                            return;
                        }

                        outputLine = (SourceDataLine)AudioSystem.getLine(info);
                        outputLine.open(audioFormat, 4096);
                        outputLine.start();
                    } catch (Throwable failure3) {
                        try {
                            Thread.sleep(250L);
                            continue;
                        } catch (Throwable failure4) {
                            if (failure4 instanceof InterruptedException interruptedException) {
                                break;
                            }

                            throw Exceptions.rethrow(failure4);
                        }
                    }
                }

                mixer.fill(this, stereoPcm);

                try {
                    outputLine.write(stereoPcm, 0, stereoPcm.length);
                } catch (Throwable failure5) {
                    try {
                        outputLine.close();
                    } catch (Throwable err3) {
                    }

                    outputLine = null;
                }

                if (!this.active && this.currentGain < 0.002F && this.remoteSources.isEmpty() && VehicleEngineAudio.Mixer.readVoicesByPlayer(mixer).isEmpty()) {
                    if (++quietChunks > 12) {
                        try {
                            outputLine.stop();
                            outputLine.close();
                        } catch (Throwable err2) {
                        }

                        outputLine = null;
                    }
                } else {
                    quietChunks = 0;
                }
            }
        }

        if (outputLine != null) {
            try {
                outputLine.stop();
                outputLine.close();
            } catch (Throwable err) {
            }
        }

    }

    public void fillChunk(byte[] pcm) {
        VehicleModelFactory.Type type = this.type;
        float targetGain = this.active && type != null ? this.playersVolume * this.sourceGain * (type.motorcycle ? 0.52F : 0.56F) : 0.0F;
        boolean bikeEngine = type != null && type.motorcycle;
        if (this.pendingStartup) {
            this.pendingStartup = false;
            this.startupSeconds = 0.48F;
            this.engineRpm = 1200.0F;
            this.gear = 1;
        }

        float pendingHopStrength = this.pendingHopStrength;
        if (pendingHopStrength > 0.0F) {
            this.pendingHopStrength = 0.0F;
            this.hopOscillatorEnvelope = Math.min(1.5F, pendingHopStrength);
            this.hopNoiseEnvelope = Math.min(1.4F, pendingHopStrength * 0.9F);
            this.impactEnvelope = Math.max(this.impactEnvelope, 0.55F * pendingHopStrength);
            this.impactFrequency = 78.0F + pendingHopStrength * 16.0F;
            this.carRevEnvelope = Math.min(1.35F, pendingHopStrength * 0.85F);
            this.hopPhase = 0.0;
        }

        float pendingLandingStrength = this.pendingLandingStrength;
        if (pendingLandingStrength > 0.0F) {
            this.pendingLandingStrength = 0.0F;
            this.impactEnvelope = Math.min(1.6F, Math.max(this.impactEnvelope, pendingLandingStrength * 1.15F));
            this.impactFrequency = 64.0F + pendingLandingStrength * 18.0F;
            this.hopNoiseEnvelope = Math.max(this.hopNoiseEnvelope, pendingLandingStrength * 0.65F);
            this.impactRattleEnvelope = Math.min(1.2F, pendingLandingStrength * 0.85F);
            if (pendingLandingStrength > 0.95F) {
                this.transientNoiseEnvelope = Math.max(this.transientNoiseEnvelope, 0.85F);
            }
        }

        int sampleCount = pcm.length / 2;

        for (int sampleIndex = 0; sampleIndex < sampleCount; sampleIndex++) {
            this.currentGain = this.currentGain + (targetGain - this.currentGain) * 0.0025F;
            float sampleValue = bikeEngine ? this.nextBikeSample() : this.nextCarSample(type);
            sampleValue = (float)Math.tanh(sampleValue * 1.15F) * this.currentGain;
            int pcmSample = Math.max(-32767, Math.min(32767, Math.round(sampleValue * 32767.0F)));
            pcm[sampleIndex * 2] = (byte)(pcmSample & 0xFF);
            pcm[sampleIndex * 2 + 1] = (byte)(pcmSample >> 8 & 0xFF);
        }
    }

    private float nextBikeSample() {
        float speed = this.speed;
        float throttle = this.throttle;
        boolean wheelie = this.wheelie;
        if (this.startupSeconds > 0.0F) {
            this.startupSeconds = Math.max(0.0F, this.startupSeconds - 2.2675737E-5F);
            if (this.startupSeconds > 0.34F) {
                throttle = 0.25F;
            } else if (this.startupSeconds > 0.16F) {
                throttle = 0.95F;
            }
        }

        if (wheelie) {
            throttle = 1.0F;
        }

        if (this.transientCooldownSeconds > 0.0F) {
            this.transientCooldownSeconds -= 2.2675737E-5F;
        }

        if (this.previousSmoothedThrottle > 0.55F && throttle < 0.2F && this.engineRpm > 4200.0F && this.transientCooldownSeconds <= 0.0F) {
            this.transientNoiseEnvelope = 0.95F;
            this.transientCooldownSeconds = 0.16F;
        } else if (throttle < 0.15F && this.engineRpm > 3400.0F && this.transientCooldownSeconds <= 0.0F && this.nextUnitNoise() < 1.8E-4F) {
            this.transientNoiseEnvelope = 0.55F + this.nextUnitNoise() * 0.45F;
            this.transientCooldownSeconds = 0.14F + this.nextUnitNoise() * 0.18F;
        }

        this.previousSmoothedThrottle = this.previousSmoothedThrottle + (throttle - this.previousSmoothedThrottle) * 0.004F;
        this.smoothedThrottle = this.smoothedThrottle + (throttle - this.smoothedThrottle) * (throttle > this.smoothedThrottle ? 0.0045F : 0.0022F);
        float speedFraction = Math.min(1.3F, speed / 5.6F);
        float targetRpm;
        if (wheelie) {
            targetRpm = 5650.0F + speedFraction * 2450.0F + (float)Math.sin(this.idleWobblePhase * 0.7) * 55.0F;
        } else if (this.startupSeconds > 0.15F && this.startupSeconds <= 0.34F) {
            targetRpm = 5400.0F;
        } else {
            float gearedRpm = 1680.0F + speedFraction * 6200.0F * GEAR_RATIOS[this.gear] + this.smoothedThrottle * 1550.0F;
            if (gearedRpm > 7900.0F && this.gear < 4 && this.shiftSeconds <= 0.0F) {
                this.gear++;
                this.shiftSeconds = 0.055F;
                this.transientNoiseEnvelope = Math.max(this.transientNoiseEnvelope, 0.55F);
            } else if (gearedRpm < 2900.0F && this.gear > 1) {
                this.gear--;
            }

            if (this.airborne && throttle > 0.3F) {
                gearedRpm += 1100.0F;
            }

            targetRpm = gearedRpm;
        }

        this.idleWobblePhase += 9.523809349047952E-5;
        if (this.idleWobblePhase > Math.PI * 2) {
            this.idleWobblePhase -= Math.PI * 2;
        }

        float idleRpmWobble = (1.0F - this.smoothedThrottle) * (float)(Math.sin(this.idleWobblePhase) * 58.0 + Math.sin(this.idleWobblePhase * 2.1) * 28.0);
        float clampedRpm = clamp(targetRpm + idleRpmWobble, 1520.0F, 8800.0F);
        float rpmResponse = clampedRpm > this.engineRpm ? (wheelie ? 0.0022F : 0.0016F) : 7.0E-4F;
        this.engineRpm = this.engineRpm + (clampedRpm - this.engineRpm) * rpmResponse;
        boolean shifting = false;
        if (this.shiftSeconds > 0.0F) {
            this.shiftSeconds -= 2.2675737E-5F;
            shifting = true;
        }

        float firingFrequency = this.engineRpm / 120.0F * this.cycleRateFactor;
        float crankFrequency = this.engineRpm / 60.0F;
        this.firingPhase += firingFrequency * 2.2675737E-5F;
        if (this.firingPhase >= 1.0) {
            this.firingPhase--;
            this.firingCycles++;
            this.cycleAmplitude = 0.86F + this.nextUnitNoise() * 0.28F;
            this.cycleDecay = 4.5F + this.nextUnitNoise() * 1.4F;
            this.cycleRateFactor = 0.985F + this.nextUnitNoise() * 0.03F;
            if (this.engineRpm > 8550.0F && this.smoothedThrottle > 0.85F && this.firingCycles % 4 == 0) {
                this.cycleAmplitude *= 0.42F;
            }
        }

        this.crankPhase += crankFrequency * 2.2675737E-5F;
        if (this.crankPhase >= 1.0) {
            this.crankPhase--;
        }

        float firingPhase = (float)this.firingPhase;
        float tau = (float) (Math.PI * 2);
        float engineLoad = shifting ? 0.22F : 0.3F + 0.7F * this.smoothedThrottle;
        float pulseDecay = this.cycleDecay + (1.0F - this.smoothedThrottle) * 3.8F;
        float pulseEnvelope = (float)Math.exp(-firingPhase * pulseDecay) * this.cycleAmplitude;
        float pulseAttack = Math.min(1.0F, firingPhase * 25.0F);
        float firingWave = (
                (float)Math.sin(firingPhase * tau) * 1.3F
                    + (float)Math.sin(firingPhase * tau * 2.0F + 0.35F) * 0.68F
                    + (float)Math.sin(firingPhase * tau * 0.5F) * 0.38F
            )
            * pulseEnvelope
            * pulseAttack;
        float rpmFraction = clamp((this.engineRpm - 1550.0F) / 7200.0F, 0.0F, 1.0F);
        float harmonicWave = (
                0.58F * (float)Math.sin(this.crankPhase * tau)
                    + 0.36F * (float)Math.sin(this.firingPhase * tau * 3.0 + 0.4)
                    + (0.2F + 0.16F * rpmFraction) * (float)Math.sin(this.firingPhase * tau * 4.0 + 0.9)
                    + (0.1F + 0.12F * engineLoad) * (float)Math.sin(this.firingPhase * tau * 5.0 + 1.5)
            )
            * this.cycleAmplitude;
        float noiseSample = this.nextSignedNoise();
        this.smoothedBikeNoise = this.smoothedBikeNoise + (noiseSample - this.smoothedBikeNoise) * 0.22F;
        float filteredNoise = this.smoothedBikeNoise * (0.2F + 0.62F * pulseEnvelope) * (0.4F + 0.6F * engineLoad);
        float transientSample = 0.0F;
        if (this.transientNoiseEnvelope > 0.002F) {
            transientSample = (this.smoothedBikeNoise * 1.1F + (float)Math.sin(this.firingPhase * tau * 2.0) * 0.55F) * this.transientNoiseEnvelope * 1.5F;
            this.transientNoiseEnvelope *= 0.9966F;
        }

        float loadedSample = (firingWave * 1.05F + harmonicWave * (0.38F + 0.48F * engineLoad) + filteredNoise + transientSample) * engineLoad;
        float drive = 1.25F + 1.95F * engineLoad + 0.45F * rpmFraction;
        float saturatedSample = (float)Math.tanh(loadedSample * drive + 0.12F * loadedSample * loadedSample);
        float lowBand = this.bandPass1(saturatedSample, 115.0F + rpmFraction * 90.0F, 1.7F);
        float highBand = this.bandPass2(saturatedSample, 360.0F + rpmFraction * 300.0F, 1.5F);
        float mixedSample = saturatedSample * 0.3F + lowBand * 0.78F + highBand * (0.34F + 0.36F * engineLoad);
        this.smoothedOutput = this.smoothedOutput + (mixedSample - this.smoothedOutput) * 0.28F;
        this.secondSmoothedOutput = this.secondSmoothedOutput + (this.smoothedOutput - this.secondSmoothedOutput) * 0.32F;
        return this.secondSmoothedOutput * (0.58F + 0.65F * engineLoad);
    }

    private float nextCarSample(VehicleModelFactory.Type type) {
        if (type == null) {
            return 0.0F;
        }

        this.carRevEnvelope *= 0.99982F;
        float revAmount = clamp(this.carRevEnvelope, 0.0F, 1.4F);
        float idleRpm;
        float revRpmRange;
        float firingMultiplier;
        float wobbleDepth;
        switch (VehicleTypeSwitch.CASE_BY_VEHICLE_TYPE[type.ordinal()]) {
            case 1:
                idleRpm = 1080.0F;
                revRpmRange = 4400.0F;
                firingMultiplier = 6.0F;
                wobbleDepth = 0.04F;
                break;
            case 2:
                idleRpm = 840.0F;
                revRpmRange = 3300.0F;
                firingMultiplier = 3.0F;
                wobbleDepth = 0.08F;
                break;
            default:
                idleRpm = 720.0F;
                revRpmRange = 2650.0F;
                firingMultiplier = 4.0F;
                wobbleDepth = 0.24F;
        }

        this.idleWobblePhase += 8.61677988723386E-5;
        if (this.idleWobblePhase > Math.PI * 2) {
            this.idleWobblePhase -= Math.PI * 2;
        }

        float firingFrequency = (idleRpm + revAmount * revRpmRange + (float)Math.sin(this.idleWobblePhase) * 35.0F) / 120.0F * firingMultiplier;
        this.firingPhase += firingFrequency * 2.2675737E-5F;
        if (this.firingPhase >= 1.0) {
            this.firingPhase--;
        }

        float tau = (float) (Math.PI * 2);
        float firingPhase = (float)this.firingPhase;
        float wobbleGain = 1.0F + wobbleDepth * (float)Math.sin(this.idleWobblePhase * 2.7);
        float engineWave = (
                0.75F * (float)Math.sin(firingPhase * tau)
                    + 0.48F * (float)Math.sin(firingPhase * tau * 2.0 + 0.5)
                    + 0.28F * (float)Math.sin(firingPhase * tau * 3.0 + 1.1)
                    + 0.18F * (float)Math.sin(firingPhase * tau * 0.5)
            )
            * wobbleGain;
        engineWave = (float)Math.tanh(engineWave * (1.25F + revAmount * 1.95F)) * (0.18F + 0.42F * revAmount);
        float resonantSample = this.bandPass1(
            engineWave, type == VehicleModelFactory.Type.LAMBO ? 260.0F + revAmount * 240.0F : 115.0F + revAmount * 95.0F, 1.7F
        );
        float baseSample = engineWave * 0.36F + resonantSample * 0.62F;
        float hopTone = 0.0F;
        if (this.hopOscillatorEnvelope > 0.002F) {
            float hopFrequency = 310.0F + (1.0F - Math.min(1.0F, this.hopOscillatorEnvelope)) * 280.0F;
            this.hopPhase += hopFrequency * 2.2675737E-5F;
            if (this.hopPhase >= 1.0) {
                this.hopPhase--;
            }

            float hopSawtooth = (float)(this.hopPhase * 2.0 - 1.0);
            hopTone = this.bandPass2((float)Math.sin(this.hopPhase * tau) * 0.6F + hopSawtooth * 0.35F, 620.0F, 1.9F) * this.hopOscillatorEnvelope * 0.34F;
            this.hopOscillatorEnvelope *= 0.99945F;
        }

        float noiseSample = this.nextSignedNoise();
        this.highPassCarNoise = 0.86F * (this.highPassCarNoise + noiseSample - this.previousCarNoise);
        this.previousCarNoise = noiseSample;
        float hopNoise = 0.0F;
        if (this.hopNoiseEnvelope > 0.002F) {
            hopNoise = this.highPassCarNoise * this.hopNoiseEnvelope * 0.42F;
            this.hopNoiseEnvelope *= 0.99942F;
        }

        float impactTone = 0.0F;
        if (this.impactEnvelope > 0.002F) {
            this.impactPhase = this.impactPhase + this.impactFrequency * 2.2675737E-5F;
            if (this.impactPhase >= 1.0) {
                this.impactPhase--;
            }

            this.impactFrequency = Math.max(34.0F, this.impactFrequency * 0.99965F);
            impactTone = (float)Math.tanh(((float)Math.sin(this.impactPhase * tau) + 0.35F * (float)Math.sin(this.impactPhase * tau * 2.0)) * 1.4F)
                * this.impactEnvelope
                * 0.95F;
            this.impactEnvelope *= 0.99935F;
        }

        float impactRattle = 0.0F;
        if (this.impactRattleEnvelope > 0.002F) {
            impactRattle = (float)Math.sin(this.impactPhase * tau * 5.2F) * this.impactRattleEnvelope * 0.16F;
            this.impactRattleEnvelope *= 0.9992F;
        }

        float transientSample = 0.0F;
        if (this.transientNoiseEnvelope > 0.002F) {
            transientSample = noiseSample * this.transientNoiseEnvelope * 0.85F;
            this.transientNoiseEnvelope *= 0.9965F;
        }

        float mixedSample = baseSample + hopTone + hopNoise + impactTone + impactRattle + transientSample;
        this.smoothedOutput = this.smoothedOutput + (mixedSample - this.smoothedOutput) * 0.45F;
        return this.smoothedOutput;
    }

    private float bandPass1(float sample, float frequency, float q) {
        float angularFrequency = (float)((Math.PI * 2) * clamp(frequency, 40.0F, 5000.0F) / 44100.0);
        float sine = (float)Math.sin(angularFrequency);
        float cosine = (float)Math.cos(angularFrequency);
        float alpha = sine / (2.0F * q);
        float normalization = 1.0F / (1.0F + alpha);
        float numerator = alpha * normalization;
        float feedback1 = -2.0F * cosine * normalization;
        float feedback2 = (1.0F - alpha) * normalization;
        float outputSample = numerator * (sample - this.filter1Input2) - feedback1 * this.filter1Output1 - feedback2 * this.filter1Output2;
        this.filter1Input2 = this.filter1Input1;
        this.filter1Input1 = sample;
        this.filter1Output2 = this.filter1Output1;
        this.filter1Output1 = outputSample;
        return outputSample;
    }

    private float bandPass2(float sample, float frequency, float q) {
        float angularFrequency = (float)((Math.PI * 2) * clamp(frequency, 80.0F, 8000.0F) / 44100.0);
        float sine = (float)Math.sin(angularFrequency);
        float cosine = (float)Math.cos(angularFrequency);
        float alpha = sine / (2.0F * q);
        float normalization = 1.0F / (1.0F + alpha);
        float numerator = alpha * normalization;
        float feedback1 = -2.0F * cosine * normalization;
        float feedback2 = (1.0F - alpha) * normalization;
        float outputSample = numerator * (sample - this.filter2Input2) - feedback1 * this.filter2Output1 - feedback2 * this.filter2Output2;
        this.filter2Input2 = this.filter2Input1;
        this.filter2Input1 = sample;
        this.filter2Output2 = this.filter2Output1;
        this.filter2Output1 = outputSample;
        return outputSample;
    }

    private float nextSignedNoise() {
        int noiseState = this.noiseState;
        noiseState ^= noiseState << 13;
        noiseState ^= noiseState >>> 17;
        noiseState ^= noiseState << 5;
        this.noiseState = noiseState;
        return (noiseState >> 8) * 1.1920929E-7F;
    }

    private float nextUnitNoise() {
        return this.nextSignedNoise() * 0.5F + 0.5F;
    }

    private static float clamp(float value, float minimum, float maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    public void setOfflineTestState(VehicleModelFactory.Type type, float speed, float throttle, boolean wheelie) {
        this.type = type;
        this.speed = speed;
        this.throttle = throttle;
        this.wheelie = wheelie;
        this.active = true;
        this.playersVolume = 1.0F;
        this.currentGain = 0.52F;
    }

    public static Runnable makeRunnable319(VehicleEngineAudio vehicleEngineAudio) {
        return new VehicleEngineAudio.RunnableHandler6(vehicleEngineAudio);
    }

    public static void writeValue621(VehicleEngineAudio vehicleEngineAudio, boolean flag) {
        vehicleEngineAudio.active = flag;
    }

    public static float readPlayersVolume(VehicleEngineAudio vehicleEngineAudio) {
        return vehicleEngineAudio.playersVolume;
    }

    public static void writeValue622(VehicleEngineAudio vehicleEngineAudio, float f) {
        vehicleEngineAudio.playersVolume = f;
    }

    public static List readRemoteSources(VehicleEngineAudio vehicleEngineAudio) {
        return vehicleEngineAudio.remoteSources;
    }

    public static VehicleModelFactory.Type readType2(VehicleEngineAudio vehicleEngineAudio) {
        return vehicleEngineAudio.type;
    }

    public static int readNoiseState(VehicleEngineAudio vehicleEngineAudio) {
        return vehicleEngineAudio.noiseState;
    }

    public static void writeValue623(VehicleEngineAudio vehicleEngineAudio, int i) {
        vehicleEngineAudio.noiseState = i;
    }

    public static boolean readActive2(VehicleEngineAudio vehicleEngineAudio) {
        return vehicleEngineAudio.active;
    }

    public static float readCurrentGain(VehicleEngineAudio vehicleEngineAudio) {
        return vehicleEngineAudio.currentGain;
    }

    public static void writeValue624(VehicleEngineAudio vehicleEngineAudio, VehicleModelFactory.Type type2) {
        vehicleEngineAudio.type = type2;
    }

    public static void writeValue625(VehicleEngineAudio vehicleEngineAudio, float f) {
        vehicleEngineAudio.speed = f;
    }

    public static void writeValue626(VehicleEngineAudio vehicleEngineAudio, float f) {
        vehicleEngineAudio.throttle = f;
    }

    public static void writeValue627(VehicleEngineAudio vehicleEngineAudio, boolean flag) {
        vehicleEngineAudio.wheelie = flag;
    }

    public static void writeValue628(VehicleEngineAudio vehicleEngineAudio, boolean flag) {
        vehicleEngineAudio.airborne = flag;
    }

    public static void writeValue629(VehicleEngineAudio vehicleEngineAudio, float f) {
        vehicleEngineAudio.sourceGain = f;
    }

    public static void writeValue9(VehicleEngineAudio vehicleEngineAudio) {
        vehicleEngineAudio.audioLoop();
    }

    static {
        VehicleEngineAudio instance = new VehicleEngineAudio();
        INSTANCE = instance;
        float[] gearRatios = new float[]{1.0F, 1.5F, 1.12F, 0.84F, 0.65F};
        GEAR_RATIOS = gearRatios;
    }

    public record Engine(boolean active, float speed, float throttle, boolean wheelie, boolean airborne) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this, VehicleEngineAudio.Engine.class, "active;speed;throttle;wheelie;airborne", "1:active\n1:speed\n1:throttle\n1:wheelie\n1:airborne"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this, VehicleEngineAudio.Engine.class, "active;speed;throttle;wheelie;airborne", "1:active\n1:speed\n1:throttle\n1:wheelie\n1:airborne"
            );
        }

        @Override
        public final boolean equals(Object other) {
            return RecordSupport.equals(
                this, other, VehicleEngineAudio.Engine.class, "active;speed;throttle;wheelie;airborne", "1:active\n1:speed\n1:throttle\n1:wheelie\n1:airborne"
            );
        }
    }

    public static final class Mixer {
        private final Map voicesByPlayer = new HashMap();
        private final byte[] monoBytes = new byte[1024];
        private final int[] leftSamples = new int[512];
        private final int[] rightSamples = new int[512];

        public void fill(VehicleEngineAudio localEngine, byte[] stereoPcm) {
            Arrays.fill(this.leftSamples, 0);
            Arrays.fill(this.rightSamples, 0);
            this.mix(localEngine, 0.0F);

            for (VehicleEngineAudio.Voice existingVoice : (Iterable<VehicleEngineAudio.Voice>)(Object)(this.voicesByPlayer.values())) {
                VehicleEngineAudio.writeValue621(existingVoice.engine, false);
                VehicleEngineAudio.writeValue622(existingVoice.engine, VehicleEngineAudio.readPlayersVolume(localEngine));
            }

            for (VehicleEngineAudio.RemoteSource remoteSource : (Iterable<VehicleEngineAudio.RemoteSource>)(Object)(VehicleEngineAudio.readRemoteSources(localEngine))) {
                VehicleEngineAudio.Voice remoteVoice = (VehicleEngineAudio.Voice)this.voicesByPlayer.get(remoteSource.id());
                if (remoteVoice == null || VehicleEngineAudio.readType2(remoteVoice.engine) != remoteSource.snapshot().type()) {
                    remoteVoice = new VehicleEngineAudio.Voice();
                    VehicleEngineAudio.writeValue623(remoteVoice.engine, VehicleEngineAudio.readNoiseState(remoteVoice.engine) ^ remoteSource.id().hashCode());
                    this.voicesByPlayer.put(remoteSource.id(), remoteVoice);
                }

                remoteVoice.update(remoteSource, VehicleEngineAudio.readPlayersVolume(localEngine));
            }

            for (VehicleEngineAudio.Voice mixedVoice : (Iterable<VehicleEngineAudio.Voice>)(Object)(this.voicesByPlayer.values())) {
                this.mix(mixedVoice.engine, mixedVoice.pan);
            }

            this.voicesByPlayer.values().removeIf(VehicleEngineAudio.Mixer.PredicateHandler3.INSTANCE);

            for (int frameIndex = 0; frameIndex < 512; frameIndex++) {
                writePcmSample(stereoPcm, frameIndex * 4, this.leftSamples[frameIndex]);
                writePcmSample(stereoPcm, frameIndex * 4 + 2, this.rightSamples[frameIndex]);
            }
        }

        private void mix(VehicleEngineAudio engine, float pan) {
            if (VehicleEngineAudio.readActive2(engine) || !(VehicleEngineAudio.readCurrentGain(engine) < 0.001F)) {
                engine.fillChunk(this.monoBytes);
                float leftGain = 1.0F - Math.max(0.0F, pan);
                float rightGain = 1.0F + Math.min(0.0F, pan);

                for (int frameIndex = 0; frameIndex < 512; frameIndex++) {
                    short monoSample = (short)(this.monoBytes[frameIndex * 2] & 0xFF | this.monoBytes[frameIndex * 2 + 1] << 8);
                    this.leftSamples[frameIndex] = this.leftSamples[frameIndex] + Math.round(monoSample * leftGain);
                    this.rightSamples[frameIndex] = this.rightSamples[frameIndex] + Math.round(monoSample * rightGain);
                }
            }
        }

        private static void writePcmSample(byte[] pcm, int offset, int sample) {
            int clippedSample = Math.max(-32767, Math.min(32767, sample));
            pcm[offset] = (byte)clippedSample;
            pcm[offset + 1] = (byte)(clippedSample >> 8);
        }

        private static boolean isFadedVoice(VehicleEngineAudio.Voice voice) {
            return !VehicleEngineAudio.readActive2(voice.engine) && VehicleEngineAudio.readCurrentGain(voice.engine) < 0.001F;
        }

        public static Map readVoicesByPlayer(VehicleEngineAudio.Mixer mixer) {
            return mixer.voicesByPlayer;
        }

        public static boolean readValue584(VehicleEngineAudio.Voice voice) {
            return isFadedVoice(voice);
        }

        public static final class PredicateHandler3 implements Predicate {
            public static final VehicleEngineAudio.Mixer.PredicateHandler3 INSTANCE = new VehicleEngineAudio.Mixer.PredicateHandler3();

            @Override
            public boolean test(Object obj) {
                return VehicleEngineAudio.Mixer.readValue584((VehicleEngineAudio.Voice)obj);
            }
        }
    }

    public static final class RunnableHandler6 implements Runnable {
        private final VehicleEngineAudio capture0;

        public RunnableHandler6(VehicleEngineAudio vehicleEngineAudio) {
            this.capture0 = vehicleEngineAudio;
        }

        @Override
        public void run() {
            VehicleEngineAudio.writeValue9(this.capture0);
        }
    }

    public record RemoteSource(UUID id, VehicleState snapshot, float gain, float pan) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, VehicleEngineAudio.RemoteSource.class, "id;snapshot;gain;pan", "1:id\n1:snapshot\n1:gain\n1:pan");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, VehicleEngineAudio.RemoteSource.class, "id;snapshot;gain;pan", "1:id\n1:snapshot\n1:gain\n1:pan");
        }

        @Override
        public final boolean equals(Object other) {
            return RecordSupport.equals(this, other, VehicleEngineAudio.RemoteSource.class, "id;snapshot;gain;pan", "1:id\n1:snapshot\n1:gain\n1:pan");
        }
    }

    public static final class Voice {
        public final VehicleEngineAudio engine = new VehicleEngineAudio();
        public float pan;
        public int lastHop = -1;
        public boolean wasAirborne;

        public void update(VehicleEngineAudio.RemoteSource source, float playersVolume) {
            VehicleState snapshot = source.snapshot();
            VehicleEngineAudio.writeValue621(this.engine, true);
            VehicleEngineAudio.writeValue624(this.engine, snapshot.type());
            VehicleEngineAudio.writeValue625(this.engine, Math.abs(snapshot.speed()));
            VehicleEngineAudio.writeValue626(this.engine, snapshot.throttle());
            VehicleEngineAudio.writeValue627(this.engine, snapshot.wheelie());
            VehicleEngineAudio.writeValue628(this.engine, snapshot.airborne());
            VehicleEngineAudio.writeValue622(this.engine, playersVolume);
            VehicleEngineAudio.writeValue629(this.engine, source.gain());
            this.pan = source.pan();
            if (!snapshot.type().motorcycle) {
                if (snapshot.hop() != this.lastHop && (this.lastHop >= 0 || snapshot.airborne())) {
                    this.engine.triggerHop(false);
                }

                if (this.wasAirborne && !snapshot.airborne()) {
                    this.engine.triggerLanding(3.2F);
                }

                this.lastHop = snapshot.hop();
                this.wasAirborne = snapshot.airborne();
            }
        }
    }
}
