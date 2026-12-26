package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.player.AutoBrewModule;
import ru.veylance.client.module.combat.AutoCrystallModule;
import ru.veylance.client.module.player.ElytraHelperModule;
import ru.veylance.client.module.combat.ElytraTargetModule;
import ru.veylance.client.module.player.LootProtectModule;
import ru.veylance.client.module.combat.MaceHelperModule;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.movement.SpearBoostModule;
import ru.veylance.client.module.combat.TargetPearlModule;
import ru.veylance.client.module.combat.TriggerBotModule;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin15 {
    @Inject(method = "handleKeybinds", at = @At("HEAD"))
    private void he528c(CallbackInfo ci) {
        SpearBoostModule spearBoostModule = (SpearBoostModule)ModuleRegistry.INSTANCE.getByClass(SpearBoostModule.class);
        if (spearBoostModule != null) {
            spearBoostModule.update144((Minecraft)(Object)this);
        }

        AutoCrystallModule autoCrystallModule = (AutoCrystallModule)ModuleRegistry.INSTANCE.getByClass(AutoCrystallModule.class);
        if (autoCrystallModule != null) {
            autoCrystallModule.update40((Minecraft)(Object)this);
        }

        MaceHelperModule maceHelperModule = (MaceHelperModule)ModuleRegistry.INSTANCE.getByClass(MaceHelperModule.class);
        if (maceHelperModule != null) {
            maceHelperModule.update53((Minecraft)(Object)this);
        }

        TriggerBotModule triggerBotModule = (TriggerBotModule)ModuleRegistry.INSTANCE.getByClass(TriggerBotModule.class);
        if (triggerBotModule != null) {
            triggerBotModule.update56((Minecraft)(Object)this);
        }

        ElytraHelperModule elytraHelperModule = (ElytraHelperModule)ModuleRegistry.INSTANCE.getByClass(ElytraHelperModule.class);
        if (elytraHelperModule != null) {
            elytraHelperModule.beforeActions((Minecraft)(Object)this);
        }

        ElytraTargetModule elytraTargetModule = (ElytraTargetModule)ModuleRegistry.INSTANCE.getByClass(ElytraTargetModule.class);
        if (elytraTargetModule != null) {
            elytraTargetModule.beforeActions((Minecraft)(Object)this);
        }

        TargetPearlModule targetPearlModule = (TargetPearlModule)ModuleRegistry.INSTANCE.getByClass(TargetPearlModule.class);
        if (targetPearlModule != null) {
            targetPearlModule.update55((Minecraft)(Object)this);
        }

        LootProtectModule lootProtectModule = (LootProtectModule)ModuleRegistry.INSTANCE.getByClass(LootProtectModule.class);
        if (lootProtectModule != null) {
            lootProtectModule.update160((Minecraft)(Object)this);
        }

        AutoBrewModule autoBrewModule = (AutoBrewModule)ModuleRegistry.INSTANCE.getByClass(AutoBrewModule.class);
        if (autoBrewModule != null) {
            autoBrewModule.beforeActions((Minecraft)(Object)this);
        }
    }
}
