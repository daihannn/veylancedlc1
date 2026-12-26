package ru.veylance.client.util;
import ru.veylance.client.config.AtomicProperties;
import ru.veylance.client.config.ClientPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.server.IntegratedServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class WaypointManager {
    private static final Logger LOGGER;
    public static final WaypointManager INSTANCE;
    public static final int MAX_NAME_LENGTH = 32;
    public static final int MAX_HORIZONTAL_COORDINATE = 30000000;
    public static final int MIN_Y = -2048;
    public static final int MAX_Y = 2048;
    private final Path configPath = ClientPaths.resolvePath("veylance-waypoints.properties");
    private final List points = new ArrayList();
    private volatile WaypointManager.Point gpsTarget;

    private WaypointManager() {
        this.load();
    }

    public static boolean isValidName(String name) {
        return name != null && !name.isBlank() && name.strip().length() <= 32 && name.chars().noneMatch(((IntPredicate)((_p0) -> WaypointManager.readValue118(_p0))));
    }

    public static boolean areValidCoordinates(int x, int y, int z) {
        return Math.abs(x) <= 30000000 && Math.abs(z) <= 30000000 && y >= -2048 && y <= 2048;
    }

    public static String currentServer() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return null;
        }

        ServerData currentServer = minecraft.getCurrentServer();
        if (currentServer != null) {
            return currentServer.ip.strip().toLowerCase(Locale.ROOT);
        }

        IntegratedServer singleplayerServer = minecraft.getSingleplayerServer();
        return singleplayerServer != null ? "local/" + singleplayerServer.getWorldData().getLevelName() : "unknown";
    }

    public static String currentDimension() {
        ClientLevel level = Minecraft.getInstance().level;
        return level == null ? null : level.dimension().identifier().toString();
    }

    public synchronized List serverPoints() {
        String obj = currentServer();
        return obj == null
            ? List.of()
            : this.points
                .stream()
                .filter(makePredicate55(obj))
                .sorted(Comparator.comparing(((Function)((_p0) -> ((WaypointManager.Point)_p0).name())), String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public synchronized List dimensionPoints() {
        String obj = currentServer();
        String str = currentDimension();
        if (obj == null) {
            return List.of();
        }

        ArrayList obj2 = new ArrayList();

        for (WaypointManager.Point point : (Iterable<WaypointManager.Point>)(Object)(this.points)) {
            if (point.server().equals(obj) && point.dim().equals(str)) {
                obj2.add(point);
            }
        }

        return obj2;
    }

    public synchronized WaypointManager.Point find(String name) {
        String obj = currentServer();
        if (obj != null && name != null) {
            String obj2 = name.strip();

            for (WaypointManager.Point point : (Iterable<WaypointManager.Point>)(Object)(this.points)) {
                if (point.server().equals(obj) && point.name().equalsIgnoreCase(obj2)) {
                    return point;
                }
            }

            return null;
        } else {
            return null;
        }
    }

    public synchronized boolean add(String name, int x, int y, int z) {
        String obj = currentServer();
        String str = currentDimension();
        if (obj == null) {
            throw new IllegalStateException("not in a world");
        }

        WaypointManager.Point obj2 = this.find(name);
        if (obj2 != null) {
            this.points.remove(obj2);
        }

        this.points.add(new WaypointManager.Point(name.strip(), x, y, z, true, obj, str));
        this.save();
        return obj2 != null;
    }

    public synchronized boolean remove(String name) {
        WaypointManager.Point obj = this.find(name);
        if (obj == null) {
            return false;
        }

        this.points.remove(obj);
        this.save();
        return true;
    }

    public synchronized int clearServer() {
        String obj = currentServer();
        if (obj == null) {
            return 0;
        }

        int obj2 = this.points.size();
        this.points.removeIf(makePredicate56(obj));
        if (this.points.size() != obj2) {
            this.save();
        }

        return obj2 - this.points.size();
    }

    public WaypointManager.Point gps() {
        return this.gpsTarget;
    }

    public void setGps(WaypointManager.Point point) {
        this.gpsTarget = point;
    }

    public void clearGps() {
        this.gpsTarget = null;
    }

    public synchronized void load() {
        this.points.clear();
        if (Files.isRegularFile(this.configPath)) {
            try {
                Properties obj = AtomicProperties.load(this.configPath);

                for (String str : obj.stringPropertyNames()) {
                    WaypointManager.Point obj2 = parsePoint(obj.getProperty(str));
                    if (obj2 != null) {
                        this.points.add(obj2);
                    }
                }
            } catch (Throwable failure) {
                if (!(failure instanceof IllegalArgumentException) && !(failure instanceof IOException)) {
                    throw Exceptions.rethrow(failure);
                }

                Exception obj3 = (Exception)failure;
                LOGGER.warn("Unable to load waypoints", obj3);
            }
        }

    }

    private synchronized void save() {
        Properties properties = new Properties();

        for (int i = 0; i < this.points.size(); i++) {
            WaypointManager.Point obj = (WaypointManager.Point)this.points.get(i);
            properties.setProperty(
                "w" + i,
                String.join(
                    "\t", obj.server(), obj.dim(), obj.name(), Integer.toString(obj.x()), Integer.toString(obj.y()), Integer.toString(obj.z())
                )
            );
        }

        try {
            AtomicProperties.store(this.configPath, properties, "Veylance waypoints: server, dimension, name, x, y, z");
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }

            LOGGER.warn("Unable to save waypoints", ioEx);
        }

    }

    private static WaypointManager.Point parsePoint(String value) {
        if (value == null) {
            return null;
        }

        String[] obj = value.split("\t", -1);
        if (obj.length == 6 && !obj[0].isEmpty() && !obj[1].isEmpty() && isValidName(obj[2])) {
            try {
                int obj2 = Integer.parseInt(obj[3]);
                int i = Integer.parseInt(obj[4]);
                int i2 = Integer.parseInt(obj[5]);
                return areValidCoordinates(obj2, i, i2) ? new WaypointManager.Point(obj[2].strip(), obj2, i, i2, true, obj[0], obj[1]) : null;
            } catch (NumberFormatException failure) {
                return null;
            }
        } else {
            return null;
        }

    }

    private static boolean lmb_clearHere_0(String str, WaypointManager.Point point) {
        return point.server().equals(str);
    }

    private static boolean lmb_here_0(String str, WaypointManager.Point point) {
        return point.server().equals(str);
    }

    private static boolean lmb_validName_0(int i) {
        return i < 32 || i == 127;
    }

    public static Predicate<WaypointManager.Point> makePredicate55(String str) {
        return (_p0) -> WaypointManager.readValue119(str, (WaypointManager.Point)_p0);
    }

    public static Predicate<WaypointManager.Point> makePredicate56(String str) {
        return (_p0) -> WaypointManager.readValue120(str, (WaypointManager.Point)_p0);
    }

    public static boolean readValue118(int i) {
        return lmb_validName_0(i);
    }

    public static boolean readValue119(String str, WaypointManager.Point point) {
        return lmb_here_0(str, point);
    }

    public static boolean readValue120(String str, WaypointManager.Point point) {
        return lmb_clearHere_0(str, point);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/waypoints");
        LOGGER = logger;
        WaypointManager instance = new WaypointManager();
        INSTANCE = instance;
    }

    public record Point(String name, int x, int y, int z, boolean hasY, String server, String dim) {
        public double centerX() {
            return this.x + 0.5;
        }

        public double centerZ() {
            return this.z + 0.5;
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, WaypointManager.Point.class, "name;x;y;z;hasY;server;dim", "1:name\n1:x\n1:y\n1:z\n1:hasY\n1:server\n1:dim");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, WaypointManager.Point.class, "name;x;y;z;hasY;server;dim", "1:name\n1:x\n1:y\n1:z\n1:hasY\n1:server\n1:dim");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, WaypointManager.Point.class, "name;x;y;z;hasY;server;dim", "1:name\n1:x\n1:y\n1:z\n1:hasY\n1:server\n1:dim");
        }

        public static boolean evalCheck253(Object obj, Object obj2) {
            int obj3 = ((WaypointManager.Point)obj2).x();
            int i = BaseDataset.Base.runStep60(obj);
            if (obj3 != i) {
                return false;
            }

            int obj4 = ((WaypointManager.Point)obj2).y();
            int i2 = BaseDataset.Base.runStep230(obj);
            if (obj4 != i2) {
                return false;
            }

            int obj5 = ((WaypointManager.Point)obj2).z();
            int i3 = BaseDataset.Base.runStep242(obj);
            if (obj5 != i3) {
                return false;
            }

            String obj6 = ((WaypointManager.Point)obj2).dim();
            Object worldResult = BaseDataset.Base.worldImpl(obj);
            return obj6.equals(worldResult);
        }
    }

}
