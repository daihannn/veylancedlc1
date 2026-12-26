package ru.veylance.client.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.Load;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.Unload;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.chunk.LevelChunk;

public final class LoadedChunkIndex {
    private static final Object loadedChunks;
    private static Object level;
    private static int revision;

    private LoadedChunkIndex() {
    }

    public static void initialize() {
        Event chunkLoad = ClientChunkEvents.CHUNK_LOAD;
        Load load = resolveLoad();
        chunkLoad.register(load);
        Event chunkUnload = ClientChunkEvents.CHUNK_UNLOAD;
        Unload unload = resolveUnload();
        chunkUnload.register(unload);
        }

    public static int revision() {
        return revision;
        }

    public static List chunks(ClientLevel var0_arg) {
        Object obj = var0_arg;
        Object level2 = level;
        Object obj2;
        if (obj == level2) {
            Object loadedChunks2 = loadedChunks;
            obj2 = new ArrayList((Collection)loadedChunks2);
        } else {
            obj2 = List.of();
        }

        return (List)(obj2);
        }

    public static List blockEntities(ClientLevel var0_arg) {
        Object obj = var0_arg;
        Object level2 = level;
        if (obj != level2) {
            return (List)(List.of());
        }

        ArrayList obj2 = new ArrayList();

        for (Object obj3 : (Set)loadedChunks) {
            Collection obj4 = ((LevelChunk)obj3).getBlockEntities().values();
            obj2.addAll(obj4);
        }

        return (List)(obj2);
        }

    private static void onChunkLoad(ClientLevel var0_arg, LevelChunk chunk_arg) {
        Object obj = var0_arg;
        Object chunk = chunk_arg;
        if (level != obj) {
            ((Set)loadedChunks).clear();
            level = obj;
        }

        ((Set)loadedChunks).add(chunk);
        int revision2 = revision + 1;
        revision = revision2;
        }

    private static void lmb_initialize_0(ClientLevel var0_arg, LevelChunk var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        if (((Set)loadedChunks).remove(obj2)) {
            int revision2 = revision + 1;
            revision = revision2;
        }
        }

    private static Load resolveLoad() {
        return ((Load)((_p0, _p1) -> { LoadedChunkIndex.writeValue130(_p0, _p1); }));
    }

    private static Unload resolveUnload() {
        return ((Unload)((_p0, _p1) -> { LoadedChunkIndex.writeValue131(_p0, _p1); }));
    }

    public static void writeValue130(ClientLevel level2, LevelChunk levelChunk) {
        onChunkLoad(level2, levelChunk);
    }

    public static void writeValue131(ClientLevel level2, LevelChunk levelChunk) {
        lmb_initialize_0(level2, levelChunk);
    }

    static {
        LinkedHashSet loadedChunks2 = new LinkedHashSet();
        loadedChunks = loadedChunks2;
    }

}
