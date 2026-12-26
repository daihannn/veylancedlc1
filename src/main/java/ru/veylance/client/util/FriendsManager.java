package ru.veylance.client.util;
import ru.veylance.client.config.AtomicProperties;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.module.misc.NameProtectModule;
import ru.veylance.client.api.VeylanceApiClient;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FriendsManager {
    private static final Logger LOGGER;
    public static final FriendsManager INSTANCE;
    private final Path configPath = ClientPaths.resolvePath("veylance-friends.properties");
    private final Map friendsByLowercaseName = new LinkedHashMap();

    private FriendsManager() {
        this.load();
    }

    public static boolean isValidName(String name) {
        return name != null && name.strip().matches("[A-Za-z0-9_]{1,16}");
    }

    public boolean contains(String name) {
        return name != null && this.friendsByLowercaseName.containsKey(name.strip().toLowerCase(Locale.ROOT));
    }

    public List list() {
        return this.friendsByLowercaseName.values().stream().sorted(String.CASE_INSENSITIVE_ORDER).toList();
    }

    public List names() {
        return this.list();
    }

    public boolean add(String str) {
        if (!this.addWithoutSaving(str)) {
            return false;
        }

        this.save();
        NameProtectModule.reset26();
        return true;
    }

    public void addAll(Iterable names) {
        boolean obj = false;

        for (String str : (Iterable<String>)(Object)(names)) {
            obj |= this.addWithoutSaving(str);
        }

        if (obj) {
            this.save();
            NameProtectModule.reset26();
        }
    }

    private boolean addWithoutSaving(String name) {
        if (!isValidName(name)) {
            return false;
        }

        String obj = name.strip();
        return this.friendsByLowercaseName.putIfAbsent(obj.toLowerCase(Locale.ROOT), obj) == null;
    }

    public boolean remove(String str) {
        if (str != null && this.friendsByLowercaseName.remove(str.strip().toLowerCase(Locale.ROOT)) != null) {
            this.save();
            NameProtectModule.reset26();
            return true;
        } else {
            return false;
        }
    }

    public boolean toggle(String str) {
        if (this.contains(str)) {
            this.remove(str);
            return false;
        } else {
            return this.add(str);
        }
    }

    public void clear() {
        if (!this.friendsByLowercaseName.isEmpty()) {
            this.friendsByLowercaseName.clear();
            this.save();
            NameProtectModule.reset26();
        }
    }

    public void load() {
        this.friendsByLowercaseName.clear();
        if (!Files.isRegularFile(this.configPath)) {
            NameProtectModule.reset26();
        } else {
            try {
                Properties obj = AtomicProperties.load(this.configPath);

                for (String str : obj.stringPropertyNames()) {
                    String property = obj.getProperty(str);
                    if (isValidName(property)) {
                        this.friendsByLowercaseName.putIfAbsent(property.strip().toLowerCase(Locale.ROOT), property.strip());
                    }
                }
            } catch (Throwable failure) {
                if (!(failure instanceof IllegalArgumentException) && !(failure instanceof IOException)) {
                    throw Exceptions.rethrow(failure);
                }

                Exception obj2 = (Exception)failure;
                LOGGER.warn("Unable to load friends", obj2);
            }

            NameProtectModule.reset26();
        }

    }

    public void save() {
        Properties properties = new Properties();
        Map friendsByLowercaseName = this.friendsByLowercaseName;
        Objects.requireNonNull(properties);
        friendsByLowercaseName.forEach(makeBiConsumer(properties));

        try {
            AtomicProperties.store(this.configPath, properties, "Veylance friends");
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }

            LOGGER.warn("Unable to save friends", ioEx);
        }

    }

    public static boolean evalCheck114(Object obj, Object obj2, Object obj3, Object obj4, double d) {
        if (obj4 == null || obj4 == obj3) {
            return false;
        }

        if (!((Player)obj4).isAlive()) {
            return false;
        }

        if (((Player)obj4).isRemoved()) {
            return false;
        }

        FriendsManager instance = INSTANCE;
        String str = ((Player)obj4).getGameProfile().name();
        if (instance.contains(str)) {
            return false;
        }

        if (((Player)obj4).isSpectator()) {
            return false;
        }

        if (((Player)obj4).isCreative()) {
            return false;
        }

        Level obj5 = ((Player)obj4).level();
        ClientLevel level = ((Minecraft)obj2).level;
        if (obj5 != level) {
            return false;
        }

        ClientLevel level2 = ((Minecraft)obj2).level;
        int id = ((Player)obj4).getId();
        if (level2.getEntity(id) != obj4) {
            return false;
        }

        double obj6 = ((LocalPlayer)obj3).distanceToSqr((Entity)obj4);
        double d2 = d * d;
        int i = obj6 != d2 ? (!Double.isNaN(obj6) && !Double.isNaN(d2) ? Double.compare(obj6, d2) : 1) : 0;
        return i <= 0;
    }

    public static boolean evalCheck321(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj3;
        if (PvpStateTracker.isInCombat()) {
            return true;
        }

        for (Object obj5 : ((Minecraft)obj2).level.players()) {
            Player obj6 = (Player)obj5;
            if (obj6 != obj4 && obj6.isAlive()) {
                float obj7 = obj6.distanceTo((Entity)obj4);
                int i = obj7 != 5.0F ? (!Float.isNaN(obj7) && !Float.isNaN(5.0F) ? Float.compare(obj7, 5.0F) : 1) : 0;
                if (i <= 0) {
                    FriendsManager instance = INSTANCE;
                    String str = obj6.getGameProfile().name();
                    if (!instance.contains(str)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public static boolean evalCheck300(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj2;
        Object obj5 = obj3;

        for (Object obj6 : ((Minecraft)obj2).level.players()) {
            Player obj7 = (Player)obj6;
            LocalPlayer player = ((Minecraft)obj4).player;
            if (obj7 != player && obj7.isAlive() && !obj7.isSpectator()) {
                FriendsManager instance = INSTANCE;
                String string = obj7.getName().getString();
                if (!instance.contains(string)) {
                    double obj8 = obj7.position().distanceToSqr((Vec3)obj5);
                    int i = obj8 != 100.0 ? (!Double.isNaN(obj8) && !Double.isNaN(100.0) ? Double.compare(obj8, 100.0) : 1) : 0;
                    if (i <= 0) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public static boolean evalCheck343(Object obj) {
        String obj2 = ((Player)obj).getGameProfile().name();
        if (obj2 == null) {
            return false;
        }

        if (INSTANCE.contains(obj2)) {
            return true;
        }

        VeylanceApiClient.Party obj3 = VeylanceApiClient.party();
        if (obj3 != null) {
            for (Object obj4 : (List)VeylanceApiClient.Party.membersImpl(obj3)) {
                Object nameResult = VeylanceApiClient.Member.nameImpl((VeylanceApiClient.Member)obj4);
                if (obj2.equalsIgnoreCase((String)nameResult)) {
                    return true;
                }
            }
        }

        return false;
    }

    public static BiConsumer<String, String> makeBiConsumer(Properties properties) {
        return (_p0, _p1) -> { properties.setProperty((String)_p0, (String)_p1); };
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/friends");
        LOGGER = logger;
        FriendsManager instance = new FriendsManager();
        INSTANCE = instance;
    }

}
