package ru.veylance.client.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.nio.file.*;
import java.util.concurrent.*;
import net.minecraft.client.Minecraft;
import ru.veylance.client.config.ClientPaths;

final class ClientMcpSnapshot {
    private static final Executor IO = Executors.newSingleThreadExecutor(
        Thread.ofPlatform().name("Veylance MCP").daemon().factory());
    private static volatile boolean busy;
    private static long next;

    static void tick(Minecraft mc) {
        long now = System.nanoTime();
        if (busy || now < next) return;
        next = now + 300_000_000L;
        Path folder = ClientPaths.resolvePath("veylance-mcp");
        Path request = folder.resolve("request");
        if (!Files.isRegularFile(request, LinkOption.NOFOLLOW_LINKS)) return;
        var data = new JsonObject();
        var p = mc.player;
        data.addProperty("inWorld", p != null && mc.level != null);
        if (p != null && mc.level != null) {
            data.addProperty("name",p.getGameProfile().name());
            data.addProperty("dimension",mc.level.dimension().identifier().toString());
            data.addProperty("hp",p.getHealth());
            data.addProperty("armor",p.getArmorValue());
            data.addProperty("x",p.getX());
            data.addProperty("y",p.getY());
            data.addProperty("z",p.getZ());
            data.addProperty("selectedSlot",p.getInventory().getSelectedSlot());
            var items = new JsonArray();
            for (int i=0; i<Math.min(64,p.getInventory().getContainerSize()); i++) {
                var stack = p.getInventory().getItem(i);
                if (stack.isEmpty()) continue;
                var item = new JsonObject();
                item.addProperty("slot",i);
                item.addProperty("item",stack.getItem().toString());
                item.addProperty("count",stack.getCount());
                items.add(item);
            }
            data.add("inventory",items);
        }
        busy = true;
        IO.execute(() -> {
            try {
                if (Files.size(request)>64) return;
                String id = Files.readString(request);
                if (!id.matches("[a-f0-9]{32}")) return;
                data.addProperty("id",id);
                Path temp = Files.createTempFile(folder,"state",".tmp");
                try {
                    Files.writeString(temp,data.toString());
                    Files.move(temp,folder.resolve("state.json"), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } finally { Files.deleteIfExists(temp); }
                if (Files.exists(request) && id.equals(Files.readString(request))) Files.deleteIfExists(request);
            } catch (java.io.IOException ignored) {
                // The requester may time out and remove its request.
            } finally { busy = false; }
        });
    }
}
