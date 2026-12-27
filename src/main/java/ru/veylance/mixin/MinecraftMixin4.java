package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import ru.veylance.client.util.FriendsManager;
import ru.veylance.client.module.misc.GlobalsModule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.module.combat.AimBotModule;
import ru.veylance.client.module.visuals.ItemESPModule;
import ru.veylance.client.module.visuals.ShaderESPModule;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin4 {
    @Inject(method = "shouldEntityAppearGlowing", at = @At("RETURN"), cancellable = true)
    private void h5122e(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof Player player && FriendsManager.INSTANCE.contains(player.getGameProfile().name())) return;
        if (entity instanceof Player && GlobalsModule.highlighted(entity)) {
            cir.setReturnValue(true);
            return;
        }
        if (!cir.getReturnValueZ()) {
            if (AimBotModule.isValid1(entity)) {
                cir.setReturnValue(true);
            } else {
                ShaderESPModule obj = ShaderESPModule.active();
                if (obj != null && obj.isValid31(entity)) {
                    cir.setReturnValue(true);
                }

                ItemESPModule obj2 = ItemESPModule.active();
                if (obj2 != null && obj2.isValid27(entity)) {
                    cir.setReturnValue(true);
                }
            }
        }

    }
}
