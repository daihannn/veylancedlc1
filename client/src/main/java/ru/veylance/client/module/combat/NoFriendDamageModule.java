package ru.veylance.client.module.combat;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.FriendsManager;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class NoFriendDamageModule extends ClientModule {
    public NoFriendDamageModule() {
        super("nofrienddamage", "NoFriendDamage", ModuleCategory.COMBAT, "hud-heart", 0.0F, false);
    }

    public static boolean blocks(Entity entity) {
        return blocksImpl(entity);
    }

    public static boolean blocksImpl(Object obj) {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<NoFriendDamageModule> clazz = NoFriendDamageModule.class;
        NoFriendDamageModule noFriendDamageModule = (NoFriendDamageModule)instance.getByClass(clazz);
        if (noFriendDamageModule == null) {
            return false;
        }

        if (!noFriendDamageModule.isEnabled()) {
            return false;
        }

        boolean obj2 = obj instanceof Player;
        if (!obj2) {
            return false;
        }

        Player obj3 = (Player)obj;
        FriendsManager instance2 = FriendsManager.INSTANCE;
        String str = obj3.getGameProfile().name();
        return instance2.contains(str);
    }
}
