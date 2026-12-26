package zako.opt.mixin.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BaseAshSmokeParticle;
import net.minecraft.client.particle.BubbleColumnUpParticle;
import net.minecraft.client.particle.CampfireSmokeParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.util.Exceptions;
import zako.opt.feature.Features;
import zako.opt.particle.CameraPosition;

@Mixin(Particle.class)
public class ParticleMixin {
    @Shadow
    @Final
    protected ClientLevel level;
    @Shadow
    protected boolean hasPhysics;
    @Shadow
    protected double x;
    @Shadow
    protected double y;
    @Shadow
    protected double z;
    @Unique
    private boolean zakoopt$physicsBefore;
    @Unique
    private long zakoopt$lightTick = Long.MIN_VALUE;
    @Unique
    private Integer zakoopt$light;

    @Inject(method = "getLightCoords", at = @At("HEAD"), cancellable = true)
    private void zakoopt$cachedLight(float partialTick, CallbackInfoReturnable<Integer> cir) {
        try {
            if (this.zakoopt$lightTick == this.level.getGameTime() && Features.PARTICLE_LIGHT.on) {
                cir.setReturnValue(this.zakoopt$light);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    @Inject(method = "getLightCoords", at = @At("RETURN"))
    private void zakoopt$storeLight(float partialTick, CallbackInfoReturnable<Integer> cir) {
        this.zakoopt$light = cir.getReturnValue();
        this.zakoopt$lightTick = this.level.getGameTime();
    }

    @Inject(method = "move", at = @At("HEAD"))
    private void zakoopt$cheapPhysics(double dx, double dy, double dz, CallbackInfo ci) {
        this.zakoopt$physicsBefore = this.hasPhysics;
        if (this.hasPhysics && Features.PARTICLE_PHYSICS.on && this.zakoopt$skipCollision()) {
            this.hasPhysics = false;
        }
    }

    @Inject(method = "move", at = @At("RETURN"))
    private void zakoopt$restorePhysics(double dx, double dy, double dz, CallbackInfo ci) {
        this.hasPhysics = this.zakoopt$physicsBefore;
    }

    @Unique
    private boolean zakoopt$skipCollision() {
        if (!((Object)this instanceof BaseAshSmokeParticle) && !((Object)this instanceof CampfireSmokeParticle) && !((Object)this instanceof BubbleColumnUpParticle)) {
            Vec3 cam = CameraPosition.get();
            double ddx = this.x - cam.x;
            double ddy = this.y - cam.y;
            double ddz = this.z - cam.z;
            return ddx * ddx + ddy * ddy + ddz * ddz > 256.0;
        } else {
            return true;
        }
    }
}
