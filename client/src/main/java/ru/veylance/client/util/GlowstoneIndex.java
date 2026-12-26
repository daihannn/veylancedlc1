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
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

public final class GlowstoneIndex {
    private static final int CHUNKS_PER_TICK = 24;
    private final Map entriesByChunk;
    private final ArrayDeque pendingChunks;
    private Object level;
    private int chunkRevision;
    private int count;

    public GlowstoneIndex() {
        this.entriesByChunk = new HashMap();
        this.pendingChunks = new ArrayDeque();
        this.chunkRevision = Integer.MIN_VALUE;
    }

    public void reset() {
        resetImpl(this);
    }

    public void tick(ClientLevel level) {
        tickImpl(this, level);
    }

    public void blockChanged(BlockPos position, BlockState state) {
        blockChangedImpl(this, position, state);
    }

    public void forget(BlockPos position) {
        forgetImpl(this, position);
    }

    public void forEach(Consumer consumer) {
        forEachImpl(this, consumer);
    }

    public int count() {
        return countImpl(this);
    }

    public Set chunk_keys() {
        return (Set)chunk_keysImpl(this);
    }

    public void each_in(long chunkKey, Consumer consumer) {
        each_inImpl(this, chunkKey, consumer);
    }

    public boolean scanning() {
        return scanningImpl(this);
    }

    private static boolean lmb_scan_0(BlockState state_arg) {
        Object state = state_arg;
        Block glowstone = Blocks.GLOWSTONE;
        return ((BlockState)state).is(glowstone);
        }

    private static Predicate<BlockState> glowstoneStatePredicate() {
        return ((Predicate)((_p0) -> GlowstoneIndex.readValue66((BlockState)_p0)));
    }

    public static Object chunk_keysImpl(Object instance) {
        return ((GlowstoneIndex)instance).entriesByChunk.keySet();
    }

    public static int countImpl(Object instance) {
        return ((GlowstoneIndex)instance).count;
    }

    public static void each_inImpl(Object instance, long chunkKey, Object consumer) {
        Map entriesByChunk = ((GlowstoneIndex)instance).entriesByChunk;
        Long l = chunkKey;
        Object obj = entriesByChunk.get(l);
        GlowstoneIndex.Entry entry = (GlowstoneIndex.Entry)obj;
        if (entry != null) {
            ((Set)GlowstoneIndex.Entry.blocksImpl(entry)).forEach((Consumer)consumer);
        }
    }

    public static void resetImpl(Object instance) {
        ((GlowstoneIndex)instance).entriesByChunk.clear();
        ((GlowstoneIndex)instance).pendingChunks.clear();
        ((GlowstoneIndex)instance).level = null;
        int minValue = Integer.MIN_VALUE;
        ((GlowstoneIndex)instance).chunkRevision = minValue;
        ((GlowstoneIndex)instance).count = 0;
    }

    public static void blockChangedImpl(Object instance, Object position, Object state) {
        Map entriesByChunk = ((GlowstoneIndex)instance).entriesByChunk;
        Long l = ChunkPos.pack((BlockPos)position);
        Object obj = entriesByChunk.get(l);
        GlowstoneIndex.Entry entry = (GlowstoneIndex.Entry)obj;
        if (entry != null) {
            Block glowstone = Blocks.GLOWSTONE;
            if (((BlockState)state).is(glowstone)) {
                Object blocksResult = GlowstoneIndex.Entry.blocksImpl(entry);
                BlockPos pos = ((BlockPos)position).immutable();
                ((Set)blocksResult).add(pos);
            } else {
                ((Set)GlowstoneIndex.Entry.blocksImpl(entry)).remove(position);
            }
        }
    }

    public static void forEachImpl(Object instance, Object consumer) {
        Object obj = consumer;

        for (Object obj2 : ((GlowstoneIndex)instance).entriesByChunk.values()) {
            ((Set)GlowstoneIndex.Entry.blocksImpl((GlowstoneIndex.Entry)obj2)).forEach((Consumer)obj);
        }
    }

    public static void forgetImpl(Object instance, Object position) {
        Map entriesByChunk = ((GlowstoneIndex)instance).entriesByChunk;
        Long l = ChunkPos.pack((BlockPos)position);
        Object obj = entriesByChunk.get(l);
        GlowstoneIndex.Entry entry = (GlowstoneIndex.Entry)obj;
        if (entry != null) {
            ((Set)GlowstoneIndex.Entry.blocksImpl(entry)).remove(position);
        }
    }

    public static boolean scanningImpl(Object instance) {
        boolean empty = ((GlowstoneIndex)instance).pendingChunks.isEmpty();
        return !empty;
    }

    public static void tickImpl(Object instance, Object obj) {
        Object obj2 = instance;
        Object obj3 = obj;
        Object level = ((GlowstoneIndex)instance).level;
        if (obj != level) {
            resetImpl(instance);
            ((GlowstoneIndex)instance).level = obj;
        }

        int obj4 = LoadedChunkIndex.revision();
        int chunkRevision = ((GlowstoneIndex)instance).chunkRevision;
        if (obj4 != chunkRevision) {
            int chunkRevision2 = LoadedChunkIndex.revision();
            ((GlowstoneIndex)instance).chunkRevision = chunkRevision2;
            List list = LoadedChunkIndex.chunks((ClientLevel)obj);
            HashSet set = new HashSet();
            ((GlowstoneIndex)instance).pendingChunks.clear();

            for (Object obj5 : list) {
                LevelChunk obj6 = (LevelChunk)obj5;
                long l = obj6.getPos().pack();
                Long l2 = l;
                set.add(l2);
                Map entriesByChunk = ((GlowstoneIndex)obj2).entriesByChunk;
                Long l3 = l;
                Object obj7 = entriesByChunk.get(l3);
                GlowstoneIndex.Entry entry2 = (GlowstoneIndex.Entry)obj7;
                if (entry2 == null || GlowstoneIndex.Entry.chunkImpl(entry2) != obj6) {
                    ((GlowstoneIndex)obj2).pendingChunks.add(obj6);
                }
            }

            ((GlowstoneIndex)obj2).entriesByChunk.keySet().retainAll(set);
        }

        for (int i = 0; i < 24 && !((GlowstoneIndex)obj2).pendingChunks.isEmpty(); i++) {
            Object obj8 = ((GlowstoneIndex)obj2).pendingChunks.poll();
            LevelChunk levelChunk = (LevelChunk)obj8;
            Map entriesByChunk2 = ((GlowstoneIndex)obj2).entriesByChunk;
            Long l4 = levelChunk.getPos().pack();
            Object scanChunkResult = scanChunkImpl(obj3, levelChunk);
            GlowstoneIndex.Entry entry = new GlowstoneIndex.Entry(levelChunk, (Set<BlockPos>)scanChunkResult);
            entriesByChunk2.put(l4, entry);
        }

        int count = 0;

        for (Object obj9 : ((GlowstoneIndex)obj2).entriesByChunk.values()) {
            int obj10 = ((Set)GlowstoneIndex.Entry.blocksImpl((GlowstoneIndex.Entry)obj9)).size();
            count += obj10;
        }

        ((GlowstoneIndex)obj2).count = count;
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
                Predicate obj3 = glowstoneStatePredicate();
                if (((LevelChunkSection)obj2).maybeHas(obj3)) {
                    int obj4 = SectionPos.sectionToBlockCoord(((ClientLevel)obj).getSectionYFromSectionIndex(i));

                    for (int i2 = 0; i2 < 16; i2++) {
                        for (int i3 = 0; i3 < 16; i3++) {
                            for (int i4 = 0; i4 < 16; i4++) {
                                BlockState blockState = ((LevelChunkSection)obj2).getBlockState(i4, i2, i3);
                                Block glowstone = Blocks.GLOWSTONE;
                                if (blockState.is(glowstone)) {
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

    public static boolean readValue66(BlockState state) {
        return lmb_scan_0(state);
    }

    public record Entry(LevelChunk chunk, Set<BlockPos> blocks) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText110((GlowstoneIndex.Entry)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum279((GlowstoneIndex.Entry)instance);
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

        private static String buildText110(GlowstoneIndex.Entry entry) {
            return RecordSupport.toString(entry, GlowstoneIndex.Entry.class, "chunk;blocks", "1:chunk\n1:blocks");
        }

        private static int calcNum279(GlowstoneIndex.Entry entry) {
            return RecordSupport.hashCode(entry, GlowstoneIndex.Entry.class, "chunk;blocks", "1:chunk\n1:blocks");
        }

        private static boolean evalCheck460(GlowstoneIndex.Entry entry, Object obj) {
            return RecordSupport.equals(entry, obj, GlowstoneIndex.Entry.class, "chunk;blocks", "1:chunk\n1:blocks");
        }

        public static Object blocksImpl(Object instance) {
            return ((GlowstoneIndex.Entry)instance).blocks;
        }

        public static Object chunkImpl(Object instance) {
            return ((GlowstoneIndex.Entry)instance).chunk;
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return evalCheck460((GlowstoneIndex.Entry)instance, other);
        }

    }

}
