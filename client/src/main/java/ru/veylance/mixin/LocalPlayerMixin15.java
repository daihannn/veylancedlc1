package ru.veylance.mixin;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.module.player.ElytraHelperModule;
import ru.veylance.client.module.movement.SpeedModule;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin15 {
    @ModifyVariable(method = "move", at = @At("HEAD"), argsOnly = true)
    private Vec3 h43604(Vec3 vec, MoverType moverType, Vec3 vec2) {
        if (BackgroundClientManager.check6()) {
            return vec;
        }

        if (moverType != MoverType.SELF) {
            return vec;
        }

        LocalPlayer obj = (LocalPlayer)(Object)this;
        ElytraHelperModule elytraHelperModule = ElytraHelperModule.active();
        if (elytraHelperModule != null) {
            vec = elytraHelperModule.resolveVec314(obj, vec);
        }

        SpeedModule obj2 = SpeedModule.active();
        return obj2 == null ? vec : obj2.resolveVec312(obj, vec);
    }
}
