package ru.veylance.mixin;

import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.minecraft.UserApiService.UserFlag;
import com.mojang.authlib.minecraft.UserApiService.UserProperties;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.util.Exceptions;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin16 {
    @Shadow
    @Final
    private User user;
    @Shadow
    @Final
    private CompletableFuture<UserProperties> userPropertiesFuture;

    @Inject(method = "userProperties", at = @At("HEAD"), cancellable = true)
    private void h6fce6(CallbackInfoReturnable<UserProperties> cir) {
        UserProperties offlineProperties = UserApiService.OFFLINE_PROPERTIES;
        if (offlineProperties == null) {
            try {
                Class.forName(UserApiService.class.getName(), true, UserApiService.class.getClassLoader());
            } catch (Throwable failure) {
                if (!(failure instanceof LinkageError) && !(failure instanceof ClassNotFoundException)) {
                    throw Exceptions.rethrow(failure);
                }
            }

            offlineProperties = UserApiService.OFFLINE_PROPERTIES;
        }

        if (offlineProperties == null) {
            offlineProperties = new UserProperties(Set.of(UserFlag.CHAT_ALLOWED, UserFlag.REALMS_ALLOWED, UserFlag.SERVERS_ALLOWED), Map.of());
        }

        String obj = this.user != null ? this.user.getAccessToken() : null;
        if (obj != null && obj.length() >= 40 && obj.indexOf(46) > 0) {
            CompletableFuture userPropertiesFuture = this.userPropertiesFuture;
            if (userPropertiesFuture == null
                || !userPropertiesFuture.isDone()
                || userPropertiesFuture.isCompletedExceptionally()
                || userPropertiesFuture.getNow(null) == null) {
                cir.setReturnValue(offlineProperties);
            }
        } else {
            cir.setReturnValue(offlineProperties);
        }

    }
}
