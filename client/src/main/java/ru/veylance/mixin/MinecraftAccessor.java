package ru.veylance.mixin;

import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.minecraft.UserApiService.UserProperties;
import com.mojang.authlib.services.ProfileResult;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.multiplayer.ProfileKeyPairManager;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
public interface MinecraftAccessor {
    @Accessor("user")
    @Mutable
    void veylance$setUser(User user);

    @Accessor("profileFuture")
    CompletableFuture<ProfileResult> veylance$getProfileFuture();

    @Accessor("profileFuture")
    @Mutable
    void veylance$setProfileFuture(CompletableFuture<ProfileResult> completableFuture);

    @Accessor("userApiService")
    UserApiService veylance$getUserApiService();

    @Accessor("userApiService")
    @Mutable
    void veylance$setUserApiService(UserApiService userApiService);

    @Accessor("userPropertiesFuture")
    CompletableFuture<UserProperties> veylance$getUserPropertiesFuture();

    @Accessor("userPropertiesFuture")
    @Mutable
    void veylance$setUserPropertiesFuture(CompletableFuture<UserProperties> completableFuture);

    @Accessor("profileKeyPairManager")
    @Mutable
    void veylance$setProfileKeyPairManager(ProfileKeyPairManager profileKeyPairManager);

    @Accessor("reportingContext")
    ReportingContext veylance$getReportingContext();

    @Accessor("reportingContext")
    void veylance$setReportingContext(ReportingContext reportingContext);
}
