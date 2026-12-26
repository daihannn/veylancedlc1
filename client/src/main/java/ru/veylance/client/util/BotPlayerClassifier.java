package ru.veylance.client.util;
import ru.veylance.client.module.player.GodModeModule;

import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.entity.player.Player;

public final class BotPlayerClassifier {
    private BotPlayerClassifier() {
    }

    public static boolean isBot(Minecraft minecraft_arg, Entity entity_arg) {
        Object minecraft = minecraft_arg;
        Object entity = entity_arg;
        boolean flag = entity instanceof Mannequin;
        if (flag) {
            return true;
        }

        boolean obj = entity instanceof Player;
        if (!obj) {
            return false;
        }

        Player obj2 = (Player)entity;
        LocalPlayer player = ((Minecraft)minecraft).player;
        if (obj2 == player) {
            return false;
        }

        boolean obj3 = obj2 instanceof FakePlayerEntity;
        if (obj3) {
            return false;
        }

        if (GodModeModule.check253(obj2)) {
            return false;
        }

        if (((Minecraft)minecraft).getConnection() == null) {
            return false;
        }

        ClientPacketListener connection = ((Minecraft)minecraft).getConnection();
        UUID uuid = obj2.getUUID();
        return connection.getPlayerInfo(uuid) == null;
        }

}
