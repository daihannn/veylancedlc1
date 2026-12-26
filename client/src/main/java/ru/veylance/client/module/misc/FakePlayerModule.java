package ru.veylance.client.module.misc;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.util.ClientChatMessages;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.FakePlayerEntity;
import ru.veylance.client.module.ModuleCategory;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class FakePlayerModule extends ClientModule {
    public static final String label344 = "Netherite";
    public static final String label346 = "Own armor";
    public static final String label347 = "No armor";
    private final ChoiceSetting armorSetting;
    private final BooleanSetting infiniteTotemsSetting;
    private final BooleanSetting popMessagesSetting;
    private Object state320;

    public FakePlayerModule() {
        super("fakeplayer", "FakePlayer", ModuleCategory.MISC, "hud-user", 0.0F, false);
        List list = List.of("Netherite", "Own armor", "No armor");
        this.armorSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("armor", "Armor", list, "Netherite"));
        this.infiniteTotemsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("infiniteTotems", "Infinite totems", true));
        this.popMessagesSetting = (BooleanSetting)this.addSetting(new BooleanSetting("popMessages", "Pop messages", true));
    }

    public boolean check136() {
        return runStep244(this);
    }

    @Override
    protected void onEnable() {
        Object instance = this;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft != null && minecraft.player != null && minecraft.level != null) {
            ClientLevel level = minecraft.level;
            FakePlayerEntity fakePlayerEntity = new FakePlayerEntity(level, (FakePlayerModule)instance);
            LocalPlayer player = minecraft.player;
            FakePlayerEntity.execStep807(fakePlayerEntity, player);
            Object armorValue = ((FakePlayerModule)instance).armorSetting.getValue();
            String str = (String)armorValue;
            LocalPlayer player2 = minecraft.player;
            FakePlayerEntity.execStep614(fakePlayerEntity, str, player2);
            minecraft.level.addEntity(fakePlayerEntity);
            ((FakePlayerModule)instance).state320 = fakePlayerEntity;
        }
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    public void update96(Minecraft mc) {
        execStep280(this, mc);
    }

    public void update97(ClientLevel var1_arg, ClientboundExplodePacket var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        if (((FakePlayerModule)obj).isEnabled() && ((FakePlayerModule)obj).state320 != null && ((FakePlayerEntity)((FakePlayerModule)obj).state320).level() == obj2) {
            Object obj4 = ((FakePlayerModule)obj).state320;
            Vec3 vec = ((ClientboundExplodePacket)obj3).center();
            float f = ((ClientboundExplodePacket)obj3).radius();
            FakePlayerEntity.execStep875(obj4, vec, f);
        }
        }

    public void process191(FakePlayerEntity fakePlayerEntity) {
        execStep342(this, fakePlayerEntity);
    }

    public void process190(FakePlayerEntity fakePlayerEntity) {
        execStep262(this, fakePlayerEntity);
    }

    public static void onDisableImpl(Object instance) {
        Minecraft minecraft = Minecraft.getInstance();
        if (((FakePlayerModule)instance).state320 != null && minecraft.level != null) {
            Level obj = ((FakePlayerEntity)((FakePlayerModule)instance).state320).level();
            ClientLevel level = minecraft.level;
            if (obj == level) {
                ClientLevel level2 = minecraft.level;
                int id = ((FakePlayerEntity)((FakePlayerModule)instance).state320).getId();
                RemovalReason discarded = RemovalReason.DISCARDED;
                level2.removeEntity(id, discarded);
            }
        }

        ((FakePlayerModule)instance).state320 = null;
    }

    public static void tickImpl(Object instance, Object obj) {
        if (((FakePlayerModule)instance).state320 != null && ((Minecraft)obj).player != null && ((Minecraft)obj).level != null) {
            Level obj2 = ((FakePlayerEntity)((FakePlayerModule)instance).state320).level();
            ClientLevel level = ((Minecraft)obj).level;
            if (obj2 == level && !((FakePlayerEntity)((FakePlayerModule)instance).state320).isRemoved()) {
                Object armorValue = ((FakePlayerModule)instance).armorSetting.getValue();
                String str = (String)armorValue;
                Object obj3 = FakePlayerEntity.resolveObject39(((FakePlayerModule)instance).state320);
                if (!str.equals(obj3)) {
                    Object obj4 = ((FakePlayerModule)instance).state320;
                    Object armorValue2 = ((FakePlayerModule)instance).armorSetting.getValue();
                    String str2 = (String)armorValue2;
                    LocalPlayer player = ((Minecraft)obj).player;
                    FakePlayerEntity.execStep614(obj4, str2, player);
                }

                return;
            }
        }

        ((FakePlayerModule)instance).setEnabled(false);
    }

    public static boolean runStep244(Object obj) {
        Object infiniteTotemsValue = ((FakePlayerModule)obj).infiniteTotemsSetting.getValue();
        return (Boolean)infiniteTotemsValue;
    }

    public static void execStep280(Object obj, Object obj2) {
        if (((FakePlayerModule)obj).isEnabled() && ((FakePlayerModule)obj).state320 != null && ((Minecraft)obj2).player != null) {
            Object obj3 = ((FakePlayerModule)obj).state320;
            LocalPlayer player = ((Minecraft)obj2).player;
            FakePlayerEntity.execStep616(obj3, player);
        }
    }

    public static void execStep262(Object obj, Object obj2) {
        Object popMessagesValue = ((FakePlayerModule)obj).popMessagesSetting.getValue();
        if ((Boolean)popMessagesValue) {
            int obj3 = FakePlayerEntity.runStep223(obj2);
            ClientChatMessages.send(ClientChatMessages.message(("FakePlayer умер, снесено тотемов: " + obj3), false));
        }
    }

    public static void execStep342(Object obj, Object obj2) {
        Object popMessagesValue = ((FakePlayerModule)obj).popMessagesSetting.getValue();
        if ((Boolean)popMessagesValue) {
            int obj3 = FakePlayerEntity.runStep223(obj2);
            ClientChatMessages.send(ClientChatMessages.message(("FakePlayer: снесён тотем #" + obj3), false));
        }
    }
}
