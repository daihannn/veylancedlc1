package ru.veylance.client.util;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import java.util.function.DoublePredicate;
import net.minecraft.world.level.ChunkPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class GlowstoneChunkMemory {
    public static final long INVALID_CHUNK_POS;
    private static final Object LOGGER;
    private static final int FORMAT_MAGIC = 1196182833;
    private static final int MAX_ENTRY_COUNT = 4000000;
    private static final long SAVE_INTERVAL_MS = 60000L;
    private final Set exhaustedChunks;
    private final Set leftoverChunks;
    private final Map remainingByLoadedChunk;
    private final Set frontierChunks;
    private final MillisTimer saveTimer;
    private Object historyPath;
    private boolean dirty;

    public GlowstoneChunkMemory() {
        this.exhaustedChunks = new HashSet();
        this.leftoverChunks = new HashSet();
        this.remainingByLoadedChunk = new HashMap();
        this.frontierChunks = new HashSet();
        this.saveTimer = new MillisTimer();
    }

    public void bind(Path path) {
        bindImpl(this, path);
    }

    public void clear() {
        clearImpl(this);
    }

    public void sync(Collection loadedChunks) {
        syncImpl(this, loadedChunks);
    }

    public void evaluate(long chunk, boolean hasRemaining) {
        evaluateImpl(this, chunk, hasRemaining);
    }

    public Set live_chunks() {
        return (Set)live_chunksImpl(this);
    }

    public boolean known(long chunk) {
        return knownImpl(this, chunk);
    }

    public boolean candidate(long chunk) {
        return candidateImpl(this, chunk);
    }

    public long choose(double x, double z, double preferredAngle, DoublePredicate blockedHeading) {
        return chooseImpl(this, x, z, preferredAngle, blockedHeading);
    }

    public int explored() {
        return exploredImpl(this);
    }

    public int leftovers() {
        return leftoversImpl(this);
    }

    public void tick_save() {
        tick_saveImpl(this);
    }

    public void save() {
        saveImpl(this);
    }

    private static Boolean lmb_evaluate_0(boolean hasRemaining, Long chunk_arg, Boolean previous_arg) {
        Object chunk = chunk_arg;
        Object previous = previous_arg;
        return (Boolean)(hasRemaining);
        }

    private static BiFunction<Long, Boolean, Boolean> remainingFlagUpdater(boolean hasRemaining) {
        return makeReturn665(hasRemaining);
    }

    public static void bindImpl(Object instance, Object path) {
        Object previousPath = ((GlowstoneChunkMemory)instance).historyPath;
        if (!((Path)path).equals(previousPath)) {
            saveImpl(instance);
            clearImpl(instance);
            ((GlowstoneChunkMemory)instance).historyPath = path;
            loadImpl(instance);
        }
    }

    public static boolean candidateImpl(Object instance, long chunk) {
        Set obj = ((GlowstoneChunkMemory)instance).frontierChunks;
        Long l = chunk;
        if (obj.contains(l)) {
            return true;
        }

        Set obj2 = ((GlowstoneChunkMemory)instance).leftoverChunks;
        Long l2 = chunk;
        return obj2.contains(l2);
    }

    public static long chooseImpl(Object instance, double x, double z, double preferredAngle, Object blockedHeading) {
        Object memoryState = instance;
        double originX = x;
        double originZ = z;
        double preferredHeading = preferredAngle;
        Object headingPredicate = blockedHeading;
        long bestChunk = INVALID_CHUNK_POS;
        double bestCost = Double.POSITIVE_INFINITY;
        Set frontier = ((GlowstoneChunkMemory)instance).frontierChunks;
        Set leftovers = ((GlowstoneChunkMemory)instance).leftoverChunks;

        for (Object candidateSetValue : List.of(frontier, leftovers)) {
            Set candidateSet = (Set)candidateSetValue;
            Set leftoverSet = ((GlowstoneChunkMemory)memoryState).leftoverChunks;
            boolean isLeftover = candidateSet == leftoverSet;

            for (Object chunkValue : candidateSet) {
                long chunk = (Long)chunkValue;
                double deltaX = ChunkPos.getX(chunk) * 16 + 8 - originX;
                double deltaZ = ChunkPos.getZ(chunk) * 16 + 8 - originZ;
                double angle = Math.atan2(deltaZ, deltaX);
                boolean missingHeading = Double.isNaN(preferredHeading);
                double angleDifference;
                if (missingHeading) {
                    angleDifference = 0.0;
                } else {
                    angleDifference = GlowstoneInventory.compute176(angle, preferredHeading);
                }

                double distance = Math.hypot(deltaX, deltaZ);
                boolean blocked = ((DoublePredicate)headingPredicate).test(angle);
                double cost = GlowstoneInventory.compute175(distance, angleDifference, isLeftover, blocked);
                int costComparison = cost != bestCost ? (!Double.isNaN(cost) && !Double.isNaN(bestCost) ? Double.compare(cost, bestCost) : 1) : 0;
                if (costComparison < 0) {
                    bestCost = cost;
                    bestChunk = chunk;
                }
            }
        }

        return bestChunk;
    }

    public static void clearImpl(Object instance) {
        ((GlowstoneChunkMemory)instance).exhaustedChunks.clear();
        ((GlowstoneChunkMemory)instance).leftoverChunks.clear();
        ((GlowstoneChunkMemory)instance).remainingByLoadedChunk.clear();
        ((GlowstoneChunkMemory)instance).frontierChunks.clear();
        ((GlowstoneChunkMemory)instance).dirty = false;
    }

    public static void evaluateImpl(Object instance, long chunk, boolean hasRemaining) {
        Map obj = ((GlowstoneChunkMemory)instance).remainingByLoadedChunk;
        Long l = chunk;
        BiFunction biFunction = remainingFlagUpdater(hasRemaining);
        obj.computeIfPresent(l, biFunction);
    }

    public static int exploredImpl(Object instance) {
        int obj = ((GlowstoneChunkMemory)instance).exhaustedChunks.size();
        int i = ((GlowstoneChunkMemory)instance).leftoverChunks.size();
        int i2 = obj + i;
        int i3 = ((GlowstoneChunkMemory)instance).remainingByLoadedChunk.size();
        return i2 + i3;
    }

    public static boolean knownImpl(Object instance, long chunk) {
        Set obj = ((GlowstoneChunkMemory)instance).exhaustedChunks;
        Long l = chunk;
        if (obj.contains(l)) {
            return true;
        }

        Set obj2 = ((GlowstoneChunkMemory)instance).leftoverChunks;
        Long l2 = chunk;
        if (obj2.contains(l2)) {
            return true;
        }

        Map obj3 = ((GlowstoneChunkMemory)instance).remainingByLoadedChunk;
        Long l3 = chunk;
        return obj3.containsKey(l3);
    }

    public static int leftoversImpl(Object instance) {
        return ((GlowstoneChunkMemory)instance).leftoverChunks.size();
    }

    public static Object live_chunksImpl(Object instance) {
        return ((GlowstoneChunkMemory)instance).remainingByLoadedChunk.keySet();
    }

    public static void saveImpl(Object instance) {
        try {
            Object obj = instance;
            if (((GlowstoneChunkMemory)instance).historyPath != null) {
                int obj2 = ((GlowstoneChunkMemory)instance).exhaustedChunks.size();
                int i = ((GlowstoneChunkMemory)instance).leftoverChunks.size();

                for (Object obj3 : ((GlowstoneChunkMemory)instance).remainingByLoadedChunk.values()) {
                    if ((Boolean)obj3) {
                        i++;
                    } else {
                        obj2++;
                    }
                }

                Object obj4 = ((GlowstoneChunkMemory)instance).historyPath;
                String str = ((String.valueOf(((Path)((GlowstoneChunkMemory)instance).historyPath).getFileName())) + ".tmp");
                Path path = ((Path)obj4).resolveSibling(str);

                try {
                    Path parent = ((Path)((GlowstoneChunkMemory)obj).historyPath).getParent();
                    FileAttribute[] fileAttributeArr = new FileAttribute[0];
                    Files.createDirectories(parent, fileAttributeArr);
                    OpenOption[] openOptionArr = new OpenOption[0];
                    OutputStream outputStream = Files.newOutputStream(path, openOptionArr);
                    BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(outputStream);

                    try (DataOutputStream dataOutputStream = new DataOutputStream(bufferedOutputStream)) {
                        dataOutputStream.writeInt(1196182833);
                        dataOutputStream.writeInt(obj2);

                        for (Object obj5 : ((GlowstoneChunkMemory)obj).exhaustedChunks) {
                            long obj6 = (Long)obj5;
                            dataOutputStream.writeLong(obj6);
                        }

                        for (Object obj7 : ((GlowstoneChunkMemory)obj).remainingByLoadedChunk.entrySet()) {
                            Entry obj8 = (Entry)obj7;
                            Object obj9 = obj8.getValue();
                            if (!(Boolean)obj9) {
                                Object key2 = obj8.getKey();
                                long l = (Long)key2;
                                dataOutputStream.writeLong(l);
                            }
                        }

                        dataOutputStream.writeInt(i);

                        for (Object obj10 : ((GlowstoneChunkMemory)obj).leftoverChunks) {
                            long obj11 = (Long)obj10;
                            dataOutputStream.writeLong(obj11);
                        }

                        for (Object obj12 : ((GlowstoneChunkMemory)obj).remainingByLoadedChunk.entrySet()) {
                            Entry obj13 = (Entry)obj12;
                            Object obj14 = obj13.getValue();
                            if ((Boolean)obj14) {
                                Object key = obj13.getKey();
                                long l2 = (Long)key;
                                dataOutputStream.writeLong(l2);
                            }
                        }
                    }

                    Object obj15 = ((GlowstoneChunkMemory)obj).historyPath;
                    CopyOption[] copyOptionArr = new CopyOption[2];
                    StandardCopyOption replaceExisting = StandardCopyOption.REPLACE_EXISTING;
                    copyOptionArr[0] = replaceExisting;
                    StandardCopyOption atomicMove = StandardCopyOption.ATOMIC_MOVE;
                    copyOptionArr[1] = atomicMove;
                    Files.move(path, (Path)obj15, copyOptionArr);
                    ((GlowstoneChunkMemory)obj).dirty = false;
                    MillisTimer.resetImpl(((GlowstoneChunkMemory)obj).saveTimer);
                } catch (Throwable failure3) {
                    if (!(failure3 instanceof IOException ioEx)) {
                        throw Exceptions.rethrow(failure3);
                    }

                    Object obj16 = LOGGER;
                    Object obj17 = ((GlowstoneChunkMemory)instance).historyPath;
                    ((Logger)obj16).warn("Не удалось сохранить карту осмотренных чанков {}", obj17, ioEx);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void syncImpl(Object instance, Object loadedChunks) {
        Object memoryState = instance;
        boolean alreadySet = loadedChunks instanceof Set;
        Object loadedSet;
        if (alreadySet) {
            loadedSet = (Set)loadedChunks;
        } else {
            loadedSet = new HashSet((Collection)loadedChunks);
        }

        Iterator activeIterator = ((GlowstoneChunkMemory)instance).remainingByLoadedChunk.entrySet().iterator();

        while (activeIterator.hasNext()) {
            Object entryValue = activeIterator.next();
            Entry entry = (Entry)entryValue;
            Object activeChunk = entry.getKey();
            if (!((Set)loadedSet).contains(activeChunk)) {
                Object remainingValue = entry.getValue();
                boolean hasRemaining = (Boolean)remainingValue;
                Set historyPartition;
                if (hasRemaining) {
                    historyPartition = ((GlowstoneChunkMemory)memoryState).leftoverChunks;
                } else {
                    historyPartition = ((GlowstoneChunkMemory)memoryState).exhaustedChunks;
                }

                Object historyKey = entry.getKey();
                Long historyChunk = (Long)historyKey;
                historyPartition.add(historyChunk);
                activeIterator.remove();
                ((GlowstoneChunkMemory)memoryState).dirty = true;
            }
        }

        for (Object chunkValue : (Set)loadedSet) {
            long chunk = (Long)chunkValue;
            Map activeMap = ((GlowstoneChunkMemory)memoryState).remainingByLoadedChunk;
            Long chunkKey = chunk;
            if (!activeMap.containsKey(chunkKey)) {
                Set exhausted = ((GlowstoneChunkMemory)memoryState).exhaustedChunks;
                Long exhaustedKey = chunk;
                exhausted.remove(exhaustedKey);
                Set leftovers = ((GlowstoneChunkMemory)memoryState).leftoverChunks;
                Long leftoverKey = chunk;
                leftovers.remove(leftoverKey);
                Map activeMapView = ((GlowstoneChunkMemory)memoryState).remainingByLoadedChunk;
                Long activeKey = chunk;
                Boolean initialRemaining = true;
                activeMapView.put(activeKey, initialRemaining);
                addFrontierAroundImpl(memoryState, chunk);
            }
        }
    }

    public static void tick_saveImpl(Object instance) {
        if (((GlowstoneChunkMemory)instance).dirty && MillisTimer.pollImpl(((GlowstoneChunkMemory)instance).saveTimer, 60000L)) {
            saveImpl(instance);
        }
    }

    public static void loadImpl(Object memory) {
        try {
            try {
                Object obj = memory;
                if (((GlowstoneChunkMemory)memory).historyPath != null) {
                    Object obj2 = ((GlowstoneChunkMemory)memory).historyPath;
                    LinkOption[] linkOptionArr = new LinkOption[0];
                    if (Files.isRegularFile((Path)obj2, linkOptionArr)) {
                        try {
                            Object obj3 = ((GlowstoneChunkMemory)obj).historyPath;
                            OpenOption[] openOptionArr = new OpenOption[0];
                            InputStream inputStream = Files.newInputStream((Path)obj3, openOptionArr);
                            BufferedInputStream bufferedInputStream = new BufferedInputStream(inputStream);

                            try (DataInputStream dataInputStream = new DataInputStream(bufferedInputStream)) {
                                if (dataInputStream.readInt() != 1196182833) {
                                    throw Exceptions.rethrow(new IOException("unknown format"));
                                }

                                Set obj4 = ((GlowstoneChunkMemory)obj).exhaustedChunks;
                                readChunkSet(dataInputStream, obj4);
                                Set set = ((GlowstoneChunkMemory)obj).leftoverChunks;
                                readChunkSet(dataInputStream, set);
                                Set set2 = ((GlowstoneChunkMemory)obj).leftoverChunks;
                                Set set3 = ((GlowstoneChunkMemory)obj).exhaustedChunks;
                                set2.removeAll(set3);
                            }
                        } catch (Throwable failure3) {
                            if (!(failure3 instanceof IOException ioEx)) {
                                throw Exceptions.rethrow(failure3);
                            }

                            Object obj5 = LOGGER;
                            Object obj6 = ((GlowstoneChunkMemory)memory).historyPath;
                            ((Logger)obj5).warn("Карта осмотренных чанков {} не читается, начинаю с пустой", obj6, ioEx);
                            ((GlowstoneChunkMemory)memory).exhaustedChunks.clear();
                            ((GlowstoneChunkMemory)memory).leftoverChunks.clear();
                        }

                        for (Object obj7 : ((GlowstoneChunkMemory)memory).exhaustedChunks) {
                            long obj8 = (Long)obj7;
                            addFrontierAroundImpl(obj, obj8);
                        }

                        for (Object obj9 : ((GlowstoneChunkMemory)obj).leftoverChunks) {
                            long obj10 = (Long)obj9;
                            addFrontierAroundImpl(obj, obj10);
                        }

                        return;
                    }
                }
            } catch (Throwable failure4) {
                throw Exceptions.rethrow(failure4);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void addFrontierAroundImpl(Object memory, long chunk) {
        Object memoryState = memory;
        Set frontier = ((GlowstoneChunkMemory)memory).frontierChunks;
        Long removedKey = chunk;
        frontier.remove(removedKey);
        int x = ChunkPos.getX(chunk);
        int z = ChunkPos.getZ(chunk);

        for (int deltaX = -1; deltaX <= 1; deltaX++) {
            for (int deltaZ = -1; deltaZ <= 1; deltaZ++) {
                int neighborX = x + deltaX;
                int neighborZ = z + deltaZ;
                long neighbor = ChunkPos.pack(neighborX, neighborZ);
                if (!knownImpl(memoryState, neighbor)) {
                    Set frontierView = ((GlowstoneChunkMemory)memoryState).frontierChunks;
                    Long neighborKey = neighbor;
                    frontierView.add(neighborKey);
                }
            }
        }
    }

    public static void readChunkSet(Object input, Object chunks) {
        try {
            try {
                Object stream = input;
                Object destination = chunks;
                int count = ((DataInputStream)input).readInt();
                if (count >= 0 && count <= 4000000) {
                    for (int entryIndex = 0; entryIndex < count; entryIndex++) {
                        Long chunk = ((DataInputStream)stream).readLong();
                        ((Set)destination).add(chunk);
                    }
                } else {
                    String message = ("bad entry count " + count);
                    throw Exceptions.rethrow(new IOException(message));
                }
            } catch (Throwable failure) {
                throw Exceptions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static BiFunction<Long, Boolean, Boolean> makeReturn665(boolean flag) {
        return (_p0, _p1) -> GlowstoneChunkMemory.readINVALID_CHUNK_POS(flag, (Long)_p0, (Boolean)_p1);
    }

    public static Boolean readINVALID_CHUNK_POS(boolean flag, Long l, Boolean flag2) {
        return lmb_evaluate_0(flag, l, flag2);
    }

    static {
        long invalidChunkPos = ChunkPos.INVALID_CHUNK_POS;
        INVALID_CHUNK_POS = invalidChunkPos;
        Logger logger = LoggerFactory.getLogger("veylance/auto-glowstone");
        LOGGER = logger;
    }

}
