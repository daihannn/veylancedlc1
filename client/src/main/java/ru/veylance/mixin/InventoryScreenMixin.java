package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.ClientRuntimeAdapters;
import ru.veylance.client.module.player.LockSlotModule;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.util.WidgetSoundSuppression;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin {
    @Unique
    private static final int FIRST = 9;
    @Unique
    private static final int OFFHAND = 45;
    @Unique
    public Button veylance$dropAll;
    @Unique
    public int veylance$next = -1;

    @Inject(method = "init", at = @At("RETURN"))
    private void h302e0(CallbackInfo ci) {
        this.veylance$next = -1;
        this.veylance$dropAll = (Button)WidgetSoundSuppression.mute(
            Button.builder(Component.literal("Выкинуть всё"), var1x -> ClientRuntimeAdapters.execStep984(this, var1x)).bounds(0, 0, 90, 16).build()
        );
        this.veylance$dropAll.visible = !ModuleSuspension.isSuspended();
        this.veylance$dropAll.active = !ModuleSuspension.isSuspended();
        this.veylance$place();
        ((ScreenAccessor)this).veylance$addRenderableWidget(this.veylance$dropAll);
    }

    @Inject(method = "containerTick", at = @At("HEAD"))
    private void h3dde5(CallbackInfo ci) {
        if (this.veylance$dropAll != null) {
            if (ModuleSuspension.isSuspended()) {
                this.veylance$next = -1;
                this.veylance$dropAll.visible = false;
                this.veylance$dropAll.active = false;
            } else {
                this.veylance$dropAll.visible = true;
                this.veylance$dropAll.active = true;
                this.veylance$place();
                Minecraft minecraft = Minecraft.getInstance();
                if (this.veylance$next >= 0 && minecraft.player != null && minecraft.gameMode != null) {
                    InventoryMenu inventoryMenu = minecraft.player.inventoryMenu;

                    while (this.veylance$next <= 45) {
                        int obj = this.veylance$next++;
                        ItemStack item = inventoryMenu.getSlot(obj).getItem();
                        if (!item.isEmpty()) {
                            int obj2 = obj == 45 ? 40 : (obj >= 36 ? obj - 36 : obj);
                            LockSlotModule lockSlotModule = LockSlotModule.active();
                            if (lockSlotModule == null || !lockSlotModule.check262(item, obj2)) {
                                minecraft.gameMode.handleContainerInput(inventoryMenu.containerId, obj, 1, ContainerInput.THROW, minecraft.player);
                                break;
                            }
                        }
                    }

                    if (this.veylance$next > 45) {
                        this.veylance$next = -1;
                    }
                }

                this.veylance$dropAll.setMessage(Component.literal(this.veylance$next >= 0 ? "Стоп" : "Выкинуть всё"));
            }
        }
    }

    @Unique
    private void veylance$place() {
        ClientRuntimeAdapters.execStep1025(this);
    }
}
