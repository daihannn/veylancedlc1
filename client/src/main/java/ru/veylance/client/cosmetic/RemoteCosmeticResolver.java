package ru.veylance.client.cosmetic;
import ru.veylance.client.gui.ClickGuiScreen;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.api.VeylanceApiClient;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import ru.veylance.client.util.RecordSupport;

public final class RemoteCosmeticResolver {
    public static final RemoteCosmeticResolver.Remote EMPTY_REMOTE;

    private RemoteCosmeticResolver() {
    }

    public static RemoteCosmeticResolver.Remote parseRemote(List cosmeticIds) {
        if (cosmeticIds.isEmpty()) {
            return EMPTY_REMOTE;
        }

        EnumMap enumMap = new EnumMap<>(CosmeticManager.Slot.class);
        String str = "vanilla";

        for (String str2 : (Iterable<String>)(Object)(cosmeticIds)) {
            int obj = str2.indexOf(58);
            CosmeticManager.Item item2 = CosmeticManager.item(obj < 0 ? str2 : str2.substring(0, obj));
            if (item2 != null
                && (obj < 0 || item2.slot() == CosmeticManager.Slot.KNIFE)
                && enumMap.putIfAbsent(item2.slot(), item2) == null
                && item2.slot() == CosmeticManager.Slot.KNIFE
                && obj >= 0) {
                str = ProceduralKnifeModels.findSkinOrDefault(str2.substring(obj + 1)).id();
            }
        }

        return new RemoteCosmeticResolver.Remote(Map.copyOf(enumMap), str);
    }

    public static Player playerFromRenderState(AvatarRenderState renderState) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return null;
        }

        if (renderState.id == minecraft.player.getId()) {
            return minecraft.player;
        }

        if (minecraft.level != null) {
            Entity entity = minecraft.level.getEntity(renderState.id);
            if (entity instanceof Player) {
                return (Player)entity;
            }
        }

        return null;
    }

    public static CosmeticManager.Item wornCosmetic(Player player, CosmeticManager.Slot slot) {
        if (player != null && !ModuleSuspension.isSuspended()) {
            Minecraft minecraft = Minecraft.getInstance();
            if (player != minecraft.player) {
                return !CosmeticManager.INSTANCE.check34() ? null : VeylanceApiClient.cosmetics(player.getGameProfile().name()).worn(slot);
            } else {
                return !CosmeticManager.INSTANCE.check35()
                        && minecraft.options.getCameraType().isFirstPerson()
                        && !(minecraft.gui.screen() instanceof ClickGuiScreen)
                    ? null
                    : CosmeticManager.INSTANCE.resolveItem(slot);
            }
        } else {
            return null;
        }
    }

    public static String knifeSkin(Player player) {
        return player == Minecraft.getInstance().player
            ? CosmeticManager.INSTANCE.resolveLabel17()
            : VeylanceApiClient.cosmetics(player.getGameProfile().name()).knifeSkin();
    }

    static {
        Map obj = Map.of();
        RemoteCosmeticResolver.Remote emptyRemote = new RemoteCosmeticResolver.Remote(obj, "vanilla");
        EMPTY_REMOTE = emptyRemote;
    }

    public record Remote(Map<CosmeticManager.Slot, CosmeticManager.Item> items, String knifeSkin) {
        public CosmeticManager.Item worn(CosmeticManager.Slot slot) {
            return this.items.get(slot);
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, RemoteCosmeticResolver.Remote.class, "items;knifeSkin", "1:items\n1:knifeSkin");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, RemoteCosmeticResolver.Remote.class, "items;knifeSkin", "1:items\n1:knifeSkin");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, RemoteCosmeticResolver.Remote.class, "items;knifeSkin", "1:items\n1:knifeSkin");
        }
    }
}
