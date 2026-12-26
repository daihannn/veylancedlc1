package dev.veylance.misc.DoubleJoiner;

import java.nio.charset.StandardCharsets;
import java.util.UUID;


public final class GuestAccess {
    private GuestAccess() {}
    public static boolean validName(String name) {
        return name != null && name.matches("[A-Za-z0-9_]{3,16}");
    }
    public static UUID offlineId(String name) {
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
    }
    public static boolean permits(String owner, String invited, String name, UUID id) {
        return permits(owner,invited,name,id,false);
    }
    public static boolean permits(String owner, String invited, String name, UUID id, boolean anyName) {
        return validName(name) && !name.equalsIgnoreCase(owner) && offlineId(name).equals(id)
                && (anyName || validName(invited) && invited.equals(name));
    }
}
