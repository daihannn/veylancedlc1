package ru.veylance.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import ru.veylance.client.util.FriendsManager;
import ru.veylance.client.module.misc.GlobalsModule;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.module.combat.AimBotModule;
import ru.veylance.client.gui.EspOutlineRenderer;
import ru.veylance.client.module.visuals.ItemESPModule;
import ru.veylance.client.module.visuals.ShaderESPModule;

@Mixin(Entity.class)
public abstract class EntityMixin4 {
    @Inject(method = "getTeamColor", at = @At("RETURN"), cancellable = true)
    private void h18aa9(CallbackInfoReturnable<Integer> cir) {
        Entity entity = (Entity)(Object)this;
        if (entity instanceof Player player && FriendsManager.INSTANCE.contains(player.getGameProfile().name())) return;
        if (entity instanceof Player && GlobalsModule.highlighted(entity)) {
            cir.setReturnValue(0x8ACBB0);
            return;
        }
        if (AimBotModule.isValid1((Entity)(Object)this)) {
            cir.setReturnValue(AimBotModule.computeIndex81());
        } else if ((Object)this instanceof ItemEntity && ItemESPModule.active() != null) {
            cir.setReturnValue(263430);
        } else if (ShaderESPModule.active() != null && ShaderESPModule.hasMatch25((Entity)(Object)this)) {
            cir.setReturnValue(65280);
        }

        ShaderESPModule obj = ShaderESPModule.active();
        if (obj != null && obj.isValid31((Entity)(Object)this)) {
            cir.setReturnValue(cir.getReturnValueI() & 16711422 | EspOutlineRenderer.computeIndex173((Entity)(Object)this));
        }

    }
}
