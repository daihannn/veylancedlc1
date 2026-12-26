package ru.veylance.client.util;

import java.lang.reflect.Array;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

public final class AncientDebrisIndex {
    private static final int CHUNKS_PER_TICK = 24;
    private final Map entriesByChunk;
    private final ArrayDeque pendingChunks;
    private final Set observedPositions;
    private Object level;
    private int chunkRevision;

    public AncientDebrisIndex() {
        this.entriesByChunk = new HashMap();
        this.pendingChunks = new ArrayDeque();
        this.observedPositions = new HashSet();
        this.chunkRevision = Integer.MIN_VALUE;
    }

    public void reset() {
        resetImpl(this);
    }

    public void tick(ClientLevel level) {
        tickImpl(this, level);
    }

    public void block_changed(BlockPos position, BlockState state) {
        block_changedImpl(this, position, state);
    }

    public void forget(BlockPos position) {
        forgetImpl(this, position);
    }

    public boolean scanning() {
        return scanningImpl(this);
    }

    public void each_real(ClientLevel level, Consumer consumer) {
        each_realImpl(this, level, consumer);
    }

    public int real_count(ClientLevel level) {
        return real_countImpl(this, level);
    }

    public int seen_count() {
        return seen_countImpl(this);
    }

    public boolean real(ClientLevel level, BlockPos position) {
        return realImpl(this, level, position);
    }

    public static boolean exposed(ClientLevel level, BlockPos position) {
        return exposedImpl(level, position);
    }

    private static boolean lmb_scan_0(BlockState state_arg) {
        Object state = state_arg;
        Block ancientDebris = Blocks.ANCIENT_DEBRIS;
        return ((BlockState)state).is(ancientDebris);
        }

    private static void lmb_real_count_0(int[] count_arg, BlockPos position_arg) {
        Object count = count_arg;
        Object position = position_arg;
        int i = ((int[])count)[0] + 1;
        ((int[])count)[0] = i;
        }

    private static boolean lmb_tick_0(Set loadedChunkKeys_arg, BlockPos position_arg) {
        Object loadedChunkKeys = loadedChunkKeys_arg;
        Object position = position_arg;
        Long l = ChunkPos.pack((BlockPos)position);
        boolean flag = ((Set)loadedChunkKeys).contains(l);
        return !flag;
        }

    private static Predicate<BlockPos> unloadedPositionPredicate(Set loadedChunkKeys) {
        return makeReturn433(loadedChunkKeys);
    }

    private static Consumer<BlockPos> positionCounter(int[] count) {
        return makeReturn434(count);
    }

    private static Predicate<BlockState> debrisStatePredicate() {
        return ((Predicate)((_p0) -> AncientDebrisIndex.readValue832((BlockState)_p0)));
    }

    public static void block_changedImpl(Object instance, Object position, Object state) {
        Map entriesByChunk = ((AncientDebrisIndex)instance).entriesByChunk;
        Long l = ChunkPos.pack((BlockPos)position);
        Object obj = entriesByChunk.get(l);
        AncientDebrisIndex.Entry entry = (AncientDebrisIndex.Entry)obj;
        Block ancientDebris = Blocks.ANCIENT_DEBRIS;
        if (((BlockState)state).is(ancientDebris)) {
            BlockPos obj2 = ((BlockPos)position).immutable();
            ((AncientDebrisIndex)instance).observedPositions.add(obj2);
            if (entry != null) {
                ((Set)AncientDebrisIndex.Entry.blocksImpl(entry)).add(obj2);
            }
        } else {
            ((AncientDebrisIndex)instance).observedPositions.remove(position);
            if (entry != null) {
                ((Set)AncientDebrisIndex.Entry.blocksImpl(entry)).remove(position);
            }
        }
    }

    public static void each_realImpl(Object instance, Object obj, Object consumer) {
        Object obj2 = instance;
        Object obj3 = obj;
        Object obj4 = consumer;

        for (Object obj5 : ((AncientDebrisIndex)instance).entriesByChunk.values()) {
            for (Object obj6 : (Set)AncientDebrisIndex.Entry.blocksImpl((AncientDebrisIndex.Entry)obj5)) {
                BlockPos obj7 = (BlockPos)obj6;
                if (realImpl(obj2, obj3, obj7)) {
                    ((Consumer)obj4).accept(obj7);
                }
            }
        }
    }

    public static boolean exposedImpl(Object obj, Object position) {
        Object obj2 = obj;
        Object obj3 = position;
        MutableBlockPos mutableBlockPos = new MutableBlockPos();
        Direction[] directionArr = Direction.values();
        int length = Array.getLength(directionArr);

        for (int i = 0; i < length; i++) {
            Object obj4 = directionArr[i];
            MutableBlockPos mutableBlockPos2 = mutableBlockPos.setWithOffset((Vec3i)obj3, (Direction)obj4);
            BlockState blockState = ((ClientLevel)obj2).getBlockState(mutableBlockPos2);
            if (blockState.isAir() || !blockState.getFluidState().isEmpty()) {
                return true;
            }
        }

        return false;

    }

    public static void forgetImpl(Object instance, Object position) {
        ((AncientDebrisIndex)instance).observedPositions.remove(position);
        Map entriesByChunk = ((AncientDebrisIndex)instance).entriesByChunk;
        Long l = ChunkPos.pack((BlockPos)position);
        Object obj = entriesByChunk.get(l);
        AncientDebrisIndex.Entry entry = (AncientDebrisIndex.Entry)obj;
        if (entry != null) {
            ((Set)AncientDebrisIndex.Entry.blocksImpl(entry)).remove(position);
        }
    }

    public static boolean realImpl(Object instance, Object obj, Object position) {
        BlockState blockState = ((ClientLevel)obj).getBlockState((BlockPos)position);
        Block ancientDebris = Blocks.ANCIENT_DEBRIS;
        if (!blockState.is(ancientDebris)) {
            return false;
        } else {
            return ((AncientDebrisIndex)instance).observedPositions.contains(position) ? true : exposedImpl(obj, position);
        }
    }

    public static int real_countImpl(Object instance, Object obj) {
        int[] obj2 = new int[]{0};
        Consumer consumer = positionCounter(obj2);
        each_realImpl(instance, obj, consumer);
        return obj2[0];
    }

    public static void resetImpl(Object instance) {
        ((AncientDebrisIndex)instance).entriesByChunk.clear();
        ((AncientDebrisIndex)instance).pendingChunks.clear();
        ((AncientDebrisIndex)instance).observedPositions.clear();
        ((AncientDebrisIndex)instance).level = null;
        int minValue = Integer.MIN_VALUE;
        ((AncientDebrisIndex)instance).chunkRevision = minValue;
    }

    public static boolean scanningImpl(Object instance) {
        boolean empty = ((AncientDebrisIndex)instance).pendingChunks.isEmpty();
        return !empty;
    }

    public static int seen_countImpl(Object instance) {
        int obj = 0;

        for (Object obj2 : ((AncientDebrisIndex)instance).entriesByChunk.values()) {
            int obj3 = ((Set)AncientDebrisIndex.Entry.blocksImpl((AncientDebrisIndex.Entry)obj2)).size();
            obj += obj3;
        }

        return obj;
    }

    public static void tickImpl(Object instance, Object obj) {
        Object obj2 = instance;
        Object obj3 = obj;
        Object level = ((AncientDebrisIndex)instance).level;
        if (obj != level) {
            resetImpl(instance);
            ((AncientDebrisIndex)instance).level = obj;
        }

        int obj4 = LoadedChunkIndex.revision();
        int chunkRevision = ((AncientDebrisIndex)instance).chunkRevision;
        if (obj4 != chunkRevision) {
            int chunkRevision2 = LoadedChunkIndex.revision();
            ((AncientDebrisIndex)instance).chunkRevision = chunkRevision2;
            List list = LoadedChunkIndex.chunks((ClientLevel)obj);
            HashSet set = new HashSet();
            ((AncientDebrisIndex)instance).pendingChunks.clear();

            for (Object obj5 : list) {
                LevelChunk obj6 = (LevelChunk)obj5;
                long l = obj6.getPos().pack();
                Long l2 = l;
                set.add(l2);
                Map entriesByChunk = ((AncientDebrisIndex)obj2).entriesByChunk;
                Long l3 = l;
                Object obj7 = entriesByChunk.get(l3);
                AncientDebrisIndex.Entry entry2 = (AncientDebrisIndex.Entry)obj7;
                if (entry2 == null || AncientDebrisIndex.Entry.chunkImpl(entry2) != obj6) {
                    ((AncientDebrisIndex)obj2).pendingChunks.add(obj6);
                }
            }

            ((AncientDebrisIndex)obj2).entriesByChunk.keySet().retainAll(set);
            Set observedPositions = ((AncientDebrisIndex)obj2).observedPositions;
            Predicate pred = unloadedPositionPredicate(set);
            observedPositions.removeIf(pred);
        }

        for (int i = 0; i < 24 && !((AncientDebrisIndex)obj2).pendingChunks.isEmpty(); i++) {
            Object obj8 = ((AncientDebrisIndex)obj2).pendingChunks.poll();
            LevelChunk levelChunk = (LevelChunk)obj8;
            Map entriesByChunk2 = ((AncientDebrisIndex)obj2).entriesByChunk;
            Long l4 = levelChunk.getPos().pack();
            Object scanChunkResult = scanChunkImpl(obj3, levelChunk);
            AncientDebrisIndex.Entry entry = new AncientDebrisIndex.Entry(levelChunk, (Set<BlockPos>)scanChunkResult);
            entriesByChunk2.put(l4, entry);
        }
    }

    public static Object scanChunkImpl(Object level, Object chunk) {
        Object obj = level;
        HashSet set = new HashSet();
        LevelChunkSection[] sections = ((LevelChunk)chunk).getSections();
        int minBlockX = ((LevelChunk)chunk).getPos().getMinBlockX();
        int minBlockZ = ((LevelChunk)chunk).getPos().getMinBlockZ();
        int i = 0;

        while (true) {
            int length = Array.getLength(sections);
            if (i >= length) {
                return set;
            }

            Object obj2 = sections[i];
            if (obj2 != null && !((LevelChunkSection)obj2).hasOnlyAir()) {
                Predicate obj3 = debrisStatePredicate();
                if (((LevelChunkSection)obj2).maybeHas(obj3)) {
                    int obj4 = SectionPos.sectionToBlockCoord(((ClientLevel)obj).getSectionYFromSectionIndex(i));

                    for (int i2 = 0; i2 < 16; i2++) {
                        for (int i3 = 0; i3 < 16; i3++) {
                            for (int i4 = 0; i4 < 16; i4++) {
                                BlockState blockState = ((LevelChunkSection)obj2).getBlockState(i4, i2, i3);
                                Block ancientDebris = Blocks.ANCIENT_DEBRIS;
                                if (blockState.is(ancientDebris)) {
                                    int obj5 = minBlockX + i4;
                                    int i5 = obj4 + i2;
                                    int i6 = minBlockZ + i3;
                                    BlockPos blockPos = new BlockPos(obj5, i5, i6);
                                    set.add(blockPos);
                                }
                            }
                        }
                    }
                }
            }

            i++;
        }

    }

    public static Predicate<BlockPos> makeReturn433(Set set) {
        return (_p0) -> AncientDebrisIndex.readValue831(set, (BlockPos)_p0);
    }

    public static Consumer<BlockPos> makeReturn434(int[] ints) {
        return (_p0) -> { AncientDebrisIndex.writeValue515(ints, (BlockPos)_p0); };
    }

    public static boolean readValue831(Set set, BlockPos pos) {
        return lmb_tick_0(set, pos);
    }

    public static void writeValue515(int[] ints, BlockPos pos) {
        lmb_real_count_0(ints, pos);
    }

    public static boolean readValue832(BlockState state) {
        return lmb_scan_0(state);
    }

    public record Entry(LevelChunk chunk, Set<BlockPos> blocks) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText95((AncientDebrisIndex.Entry)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum196((AncientDebrisIndex.Entry)instance);
                }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public LevelChunk chunk() {
            return (LevelChunk)chunkImpl(this);
        }

        public Set<BlockPos> blocks() {
            return (Set<BlockPos>)blocksImpl(this);
        }

        private static String buildText95(AncientDebrisIndex.Entry entry) {
            return RecordSupport.toString(entry, AncientDebrisIndex.Entry.class, "chunk;blocks", "1:chunk\n1:blocks");
        }

        private static int calcNum196(AncientDebrisIndex.Entry entry) {
            return RecordSupport.hashCode(entry, AncientDebrisIndex.Entry.class, "chunk;blocks", "1:chunk\n1:blocks");
        }

        private static boolean evalCheck504(AncientDebrisIndex.Entry entry, Object obj) {
            return RecordSupport.equals(entry, obj, AncientDebrisIndex.Entry.class, "chunk;blocks", "1:chunk\n1:blocks");
        }

        public static Object blocksImpl(Object instance) {
            return ((AncientDebrisIndex.Entry)instance).blocks;
        }

        public static Object chunkImpl(Object instance) {
            return ((AncientDebrisIndex.Entry)instance).chunk;
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return evalCheck504((AncientDebrisIndex.Entry)instance, other);
        }

    }

}
