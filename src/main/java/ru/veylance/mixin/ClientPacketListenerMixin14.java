package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.combat.AutoCrystallModule;
import ru.veylance.client.gui.CrystalBurstRenderer;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin14 {
    @Unique
    public boolean veylance$customCrystalExplosion;

    @Inject(
        method = "handleExplosion",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/protocol/game/ClientboundExplodePacket;center()Lnet/minecraft/world/phys/Vec3;",
            ordinal = 0
        )
    )
    private void h9e475(ClientboundExplodePacket clientboundExplodePacket, CallbackInfo ci) {
        this.veylance$customCrystalExplosion = CrystalBurstRenderer.check333(((ClientPacketListener)(Object)this).getLevel(), clientboundExplodePacket);
    }

    @Inject(method = "handleExplosion", at = @At("TAIL"))
    private void h6e673(ClientboundExplodePacket clientboundExplodePacket, CallbackInfo ci) {
        AutoCrystallModule autoCrystallModule = (AutoCrystallModule)ModuleRegistry.INSTANCE.getByClass(AutoCrystallModule.class);
        if (autoCrystallModule != null) {
            autoCrystallModule.onExplosion(((ClientPacketListener)(Object)this).getLevel(), clientboundExplodePacket.center(), clientboundExplodePacket.radius());
        }
    }

    @WrapWithCondition(
        method = "handleExplosion",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V")
    )
    private boolean h6ece4(ClientLevel level, ParticleOptions particleOptions, double d, double d2, double d3, double d4, double d5, double d6) {
        return !this.veylance$customCrystalExplosion;
    }

    @WrapWithCondition(
        method = "handleExplosion",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientLevel;trackExplosionEffects(Lnet/minecraft/world/phys/Vec3;FILnet/minecraft/util/random/WeightedList;)V"
        )
    )
    private boolean hd3dee(ClientLevel level, Vec3 vec, float f, int i, WeightedList<?> weightedList) {
        return !this.veylance$customCrystalExplosion;
    }
}
