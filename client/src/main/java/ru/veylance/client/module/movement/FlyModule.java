package ru.veylance.client.module.movement;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;

import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.level.block.state.BlockState;

public final class FlyModule extends ClientModule {
    private final ChoiceSetting modeSetting;
    private volatile Object state480;
    private volatile boolean enabled344;
    private volatile boolean enabled345;

    public FlyModule() {
        super("fly", "Fly", ModuleCategory.MOVEMENT, "hud-boot", 0.0F, false);
        List list = List.of("Vanilla");
        this.modeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", list, "Vanilla"));
    }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    public void update132(Minecraft var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (((FlyModule)obj).isEnabled() && ((Minecraft)obj2).player != null && ((Minecraft)obj2).level != null) {
            LocalPlayer player = ((Minecraft)obj2).player;
            if (((FlyModule)obj).state480 != player) {
                execStep622(obj, obj2);
                ((FlyModule)obj).state480 = player;
                boolean mayfly = player.getAbilities().mayfly;
                ((FlyModule)obj).enabled344 = mayfly;
                boolean flying = player.getAbilities().flying;
                ((FlyModule)obj).enabled345 = flying;
                if (player.onGround()) {
                    player.jumpFromGround();
                }

                Abilities abilities = player.getAbilities();
                abilities.mayfly = true;
                Abilities abilities2 = player.getAbilities();
                abilities2.flying = true;
                player.onUpdateAbilities();
            }
        } else {
            execStep622(obj, obj2);
        }
        }

    public void update131(Minecraft var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        }

    public boolean check220(Packet packet) {
        return runStep320(this, packet);
    }

    public boolean check219(Minecraft mc, Packet packet) {
        return runStep75(this, mc, packet);
    }

    public void update133(Minecraft var1_arg, ClientboundPlayerPositionPacket var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        }

    public Input resolveInput(Input var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        return (Input)(obj2);
        }

    public Input resolveInput2(Input var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        return (Input)(obj2);
        }

    public boolean check218(LocalPlayer var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        return false;
        }

    public boolean check222() {
        Object obj = this;
        return false;
        }

    public boolean check221() {
        Object obj = this;
        return false;
        }

    public void process244(BlockPos var1_arg, BlockState var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        }

    public void process245(LevelRenderContext var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        }

    public static void onDisableImpl(Object instance) {
        Minecraft minecraft = Minecraft.getInstance();
        execStep622(instance, minecraft);
    }

    public static boolean runStep75(Object obj, Object obj2, Object obj3) {
        LocalPlayer player = ((Minecraft)obj2).player;
        Object obj4 = ((FlyModule)obj).state480;
        if (player == obj4 && ((FlyModule)obj).state480 != null) {
            boolean obj5 = obj3 instanceof ClientboundPlayerAbilitiesPacket;
            if (obj5) {
                ClientboundPlayerAbilitiesPacket obj6 = (ClientboundPlayerAbilitiesPacket)obj3;
                boolean fly = obj6.canFly();
                ((FlyModule)obj).enabled344 = fly;
                boolean flying = obj6.isFlying();
                ((FlyModule)obj).enabled345 = flying;
            }
        }

        return false;
    }

    public static boolean runStep320(Object obj, Object obj2) {
        return false;
    }

    public static void execStep622(Object obj, Object obj2) {
        Object obj3 = ((FlyModule)obj).state480;
        if (obj3 != null) {
            ((FlyModule)obj).state480 = null;
            Abilities abilities = ((LocalPlayer)obj3).getAbilities();
            boolean mayfly = ((FlyModule)obj).enabled344;
            abilities.mayfly = mayfly;
            Abilities abilities2 = ((LocalPlayer)obj3).getAbilities();
            boolean flying = ((FlyModule)obj).enabled345;
            abilities2.flying = flying;
            if (((Minecraft)obj2).player == obj3 && ((LocalPlayer)obj3).connection != null) {
                ((LocalPlayer)obj3).onUpdateAbilities();
            }
        }
    }
}
