package dev.veylance.bridge;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.InflaterInputStream;
import net.kyori.adventure.text.Component;
import net.minestom.server.*;
import net.minestom.server.coordinate.*;
import net.minestom.server.component.DataComponents;
import net.minestom.server.item.component.EnchantmentList;
import net.minestom.server.item.enchant.Enchantment;
import net.minestom.server.registry.RegistryKey;
import net.minestom.server.entity.*;
import net.minestom.server.event.instance.InstanceTickEvent;
import net.minestom.server.event.player.*;
import net.minestom.server.instance.*;
import net.minestom.server.instance.block.Block;
import net.minestom.server.inventory.*;
import net.minestom.server.item.*;
import net.minestom.server.network.NetworkBuffer;
import net.minestom.server.network.packet.client.play.*;
import net.minestom.server.network.packet.client.common.ClientKeepAlivePacket;
import net.minestom.server.network.packet.client.common.ClientPongPacket;
import net.minestom.server.network.packet.client.common.ClientSettingsPacket;
import net.minestom.server.network.packet.server.BufferedPacket;
import net.minestom.server.network.packet.server.common.TransferPacket;
import net.minestom.server.network.packet.server.play.*;
import net.minestom.server.network.player.PlayerConnection;


public final class BridgeServer {
    private static final Gson JSON = new Gson();
    private static final String PREFIX = "VEYLANCE_BRIDGE ";
    private final String invitation;
    private final String ownerName;
    private final int port;
    private final ArrayBlockingQueue<JsonObject> commands = new ArrayBlockingQueue<>(128);
    private final AtomicReference<PlayerConnection> admitted = new AtomicReference<>();
    private InstanceContainer instance;
    private volatile Player guest;
    private JsonObject state;
    private volatile boolean closing;
    private long epoch, lease, sequence, lastPose, frame;
    private volatile long lastNative;
    private volatile boolean granted;
    private boolean inventoryAllowed, attack, use;
    private int keys, selected;
    private float yaw, pitch;
    private final ArrayList<String> actions = new ArrayList<>();
    private final Set<Integer> entityIds = new HashSet<>();
    private final Set<UUID> profiles = new HashSet<>();
    private Inventory view;
    private int mirroredMenuId=-1, mirroredContainerSlots, mirroredDisplaySlots, closedMenuId=-1, inventoryRevision;
    private final MotionReconciler movement = new MotionReconciler();
    private final RemoteHud remoteHud=new RemoteHud();
    private final Map<Long, Long> chunkHashes = new HashMap<>();

    private BridgeServer(int port, String invitation, String ownerName) {
        if (port < 1024 || port > 65535 || !(invitation.equals("--any-name")||invitation.matches("[A-Za-z0-9_]{3,16}")))
            throw new IllegalArgumentException("Invalid local endpoint");
        this.port = port; this.invitation = invitation; this.ownerName=ownerName;
    }
    public static void main(String[] args) throws Exception {
        new BridgeServer(Integer.parseInt(args[0]), args[1], args.length>2?args[2]:"").run();
    }
    private void run() throws Exception {
        var server = MinecraftServer.init(new Auth.Offline());
        MinecraftServer.getExceptionManager().setExceptionHandler(Throwable::printStackTrace);
        MinecraftServer.setCompressionThreshold(0);
        instance = newInstance();
        var events = MinecraftServer.getGlobalEventHandler();
        events.addListener(AsyncPlayerPreLoginEvent.class, event -> {
            var profile = event.getGameProfile();
            var previous=admitted.get();
            if (previous!=null && !previous.isOnline()) admitted.compareAndSet(previous,null);
            UUID expected = UUID.nameUUIDFromBytes(("DoubleJoinerLocal:" + profile.name()).getBytes(StandardCharsets.UTF_8));
            String rejection = null;
            if (!profile.name().matches("[A-Za-z0-9_]{3,16}"))
                rejection = "DoubleJoiner: guest nickname must contain 3-16 letters, digits or _.";
            else if (!(invitation.equals("--any-name") || invitation.equals(profile.name())))
                rejection = "DoubleJoiner: nickname does not match the host invitation.";
            else if (!admitted.compareAndSet(null, event.getConnection()))
                rejection = "DoubleJoiner: another guest is connected or logging in. Disconnect it, or close and reopen the host entry.";
            if (rejection != null) {
                System.err.println("Guest login rejected: " + rejection);
                event.getConnection().kick(Component.text(rejection));
                return;
            }


            event.setGameProfile(new net.minestom.server.network.player.GameProfile(expected,profile.name()));
            System.err.println("Bridge guest prelogin processed");
        });
        events.addListener(AsyncPlayerConfigurationEvent.class, event -> {
            if (admitted.get() != event.getPlayer().getPlayerConnection()) {
                event.getPlayer().kick("DoubleJoiner: access closed"); return;
            }
            event.setSpawningInstance(instance);
            event.getPlayer().setRespawnPoint(pose());
        });
        events.addListener(PlayerSpawnEvent.class, event -> {
            System.err.println("Bridge guest spawned");
            guest = event.getPlayer();
            clearInput(); granted = false; lease = 0;
            guest.setGameMode(GameMode.SPECTATOR);
            presentHotbar(guest,GameMode.ADVENTURE);
            guest.setAllowFlying(true); guest.setFlying(true); guest.setFlyingSpeed(0);
            guest.setNoGravity(true); guest.setHasPhysics(false); guest.setInvulnerable(true);
            lastNative = System.nanoTime(); lastPose = 0;
            var joined=message("guest");joined.addProperty("connected",true);joined.addProperty("name",guest.getUsername());output(joined);

            var request = message("resnapshot"); output(request);
        });
        events.addListener(PlayerDisconnectEvent.class, event -> {
            System.err.println("Bridge guest disconnected");
            if (admitted.compareAndSet(event.getPlayer().getPlayerConnection(), null)) {
                guest = null; granted = false; lease = 0; clearInput();
                entityIds.clear(); profiles.clear(); view = null; remoteHud.clear(event.getPlayer());
                emit("guest", "connected", false);
            }
        });
        events.addListener(PlayerPacketEvent.class, this::packet);
        events.addListener(InstanceTickEvent.class, event -> {
            if (event.getInstance() == instance) tick();
        });
        Thread.ofVirtual().name("Veylance bridge stdin").start(() -> {
            try (var reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.length() > 6_000_000) throw new IOException("Oversized bridge command");
                    commands.put(JsonParser.parseString(line).getAsJsonObject());
                }
            } catch (Exception e) { System.err.println("Bridge input closed: " + e.getClass().getSimpleName()); }
            finally { closing = true; }
        });
        server.start("127.0.0.1", port);
        var ready = message("ready"); ready.addProperty("port", port);
        var blocks = new JsonObject();
        for (String id : List.of("minecraft:stone", "minecraft:water", "minecraft:chest", "minecraft:oak_log"))
            blocks.addProperty(id, Block.fromKey(id).stateId());
        ready.add("blocks", blocks); output(ready);
    }
    private InstanceContainer newInstance() {
        var result = MinecraftServer.getInstanceManager().createInstanceContainer();
        result.setChunkSupplier(LightingChunk::new);
        result.setTime(6000);
        return result;
    }
    private JsonObject message(String type) {
        var m = new JsonObject(); m.addProperty("type", type); m.addProperty("epoch", epoch); return m;
    }
    private static synchronized void output(JsonObject object) {
        System.out.println(PREFIX + JSON.toJson(object)); System.out.flush();
    }
    private void emit(String type, String key, boolean value) {
        var m = message(type); m.addProperty(key, value); output(m);
    }
    private static long n(JsonObject o, String key, long fallback) { return o.has(key) ? o.get(key).getAsLong() : fallback; }
    private static double d(JsonObject o, String key, double fallback) { return o.has(key) ? o.get(key).getAsDouble() : fallback; }
    private static boolean b(JsonObject o, String key) { return o.has(key) && o.get(key).getAsBoolean(); }
    private Pos pose() {
        if (state == null) return new Pos(0.5, 65, 0.5);
        return new Pos(d(state,"x",0), d(state,"y",65), d(state,"z",0),
                (float)d(state,"yaw",0), (float)d(state,"pitch",0));
    }
    private void clearInput() { keys = 0; attack = use = false; actions.clear(); }
    private void tick() {
        if (closing) { MinecraftServer.stopCleanly(); return; }
        try {
            for (int i = 0; i < 5; i++) {
                var command = commands.poll(); if (command == null) break;
                command(command);
            }
            var p = guest;
            if (p == null || !p.isOnline()) return;
            long now = System.nanoTime();


            if(now-lastNative>15_000_000_000L){p.kick("DoubleJoiner: connection timed out");return;}
            if(state==null)return;
            if (granted && now - lastNative > 3_000_000_000L) {
                granted = false; clearInput();
                presentHotbar(p,GameMode.ADVENTURE);
                emit("stale", "expired", true);
            }
            boolean live = granted;
            var target = pose();
            if (now - lastPose >= 100_000_000L) {
                lastPose = now;
                if (live) {
                    var current = p.getPosition();
                    if (movement.shouldCorrect(now,current.x(),current.y(),current.z(),target.x(),target.y(),target.z(),p.getLatency()))
                        p.teleport(new Pos(target.x(), target.y(), target.z(), 0, 0), null, RelativeFlags.VIEW);
                } else {
                    p.teleport(target);
                }
            }
            if (++frame % 2 == 0) {
                p.setHealth((float)Math.clamp(d(state,"health",20), 1, 20));
                p.setFood((int)Math.clamp(n(state,"food",20), 0, 20));
                byte mirroredSlot=ownerSlot();
                mirrorInventory(p);

                if ((!live || selected==mirroredSlot) && p.getHeldSlot()!=mirroredSlot)
                    p.setHeldItemSlot(mirroredSlot);
            }
            if (frame % 100 == 0) {
                int cx=target.chunkX(), cz=target.chunkZ();
                for (var chunk:new ArrayList<>(instance.getChunks()))
                    if (Math.abs(chunk.getChunkX()-cx)>10 || Math.abs(chunk.getChunkZ()-cz)>10) {
                        instance.unloadChunk(chunk);
                        chunkHashes.remove(((long)chunk.getChunkX()<<32)^(chunk.getChunkZ()&0xffffffffL));
                    }
            }
            var input = message("input");
            input.addProperty("lease", lease); input.addProperty("seq", ++sequence);
            input.addProperty("keys", live ? keys : 0); input.addProperty("yaw", yaw); input.addProperty("pitch", pitch);
            input.addProperty("attack", live && attack); input.addProperty("use", live && use);
            input.addProperty("slot", selected);
            var pulses = new JsonArray(); if (live) for (String a : actions) pulses.add(a);
            input.add("actions", pulses); actions.clear(); output(input);
        } catch (Exception e) {
            System.err.println("Bridge tick error: " + e); granted = false; clearInput();
            if (guest!=null) presentHotbar(guest,GameMode.ADVENTURE);
            var error = message("error"); error.addProperty("message", e.toString()); output(error);
        }
    }
    private void command(JsonObject m) throws Exception {
        String type = m.get("type").getAsString();
        long e = n(m,"epoch",epoch);
        if (type.equals("close")) { closing = true; return; }
        if (type.equals("reset")) {
            epoch = e; lease = 0; granted = false; clearInput();
            state = null; entityIds.clear(); profiles.clear(); chunkHashes.clear(); view = null;
            remoteHud.clear(guest);
            var previous = instance; instance = newInstance();
            if (guest != null) guest.setInstance(instance, new Pos(0,65,0))
                    .thenRun(() -> MinecraftServer.getInstanceManager().unregisterInstance(previous));
            else MinecraftServer.getInstanceManager().unregisterInstance(previous);
            return;
        }
        if (e != epoch) return;
        switch (type) {
            case "state" -> {
                state = m;
                instance.setTime(n(m,"time",6000));
                if(granted && guest!=null)applyMovementAbilities(guest);
                if (!granted) { yaw = pose().yaw(); pitch = pose().pitch(); selected = (int)n(m,"slot",0); }
            }
            case "hud" -> {
                if (guest!=null)remoteHud.apply(guest,m.getAsJsonObject("snapshot"));
            }
            case "message" -> {
                if(guest!=null && m.has("text")) {
                    String text=m.get("text").getAsString();
                    if(text.length()<=2048) {
                        if(b(m,"overlay"))guest.sendActionBar(Component.text(text));
                        else guest.sendMessage(Component.text(text));
                    }
                }
            }
            case "chunk" -> chunk(m);
            case "entities" -> entities(m);
            case "grant", "revoke" -> {
                clearInput();
                lease = n(m,"lease",0); granted = type.equals("grant"); inventoryAllowed = b(m,"inventory");
                movement.reset();
                yaw = pose().yaw(); pitch = pose().pitch(); selected = state == null ? 0 : (int)n(state,"slot",0);
                if (guest != null) {
                    guest.setGameMode(granted ? GameMode.SURVIVAL : GameMode.SPECTATOR);
                    presentHotbar(guest,granted ? GameMode.SURVIVAL : GameMode.ADVENTURE);
                    applyMovementAbilities(guest);
                    guest.setNoGravity(!granted); guest.setHasPhysics(false);
                    guest.teleport(new Pos(pose().x(),pose().y(),pose().z(),yaw,pitch));
                }
            }
            case "inventory" -> {
                if (guest != null) {
                    view = new Inventory(InventoryType.CHEST_5_ROW, Component.text("DoubleJoiner • рюкзак хозяина"));
                    mirrorInventory(guest); guest.openInventory(view);
                }
            }
            case "raw" -> {
                if (guest != null) for (var raw : m.getAsJsonArray("packets")) raw(guest, Base64.getDecoder().decode(raw.getAsString()));
            }
            case "transfer" -> {
                String host = m.has("host") ? m.get("host").getAsString().strip() : "";
                int port = (int)n(m,"port",25565);
                if (guest != null && !host.isBlank() && port > 0 && port <= 65535)
                    guest.sendPacket(new TransferPacket(host, port));
            }
        }
    }
    private void chunk(JsonObject m) throws Exception {
        byte[] packed = Base64.getDecoder().decode(m.get("data").getAsString());
        if (packed.length > 1_000_000) throw new IOException("Chunk compressed limit");
        byte[] data;
        try (var input = new InflaterInputStream(new ByteArrayInputStream(packed))) { data = input.readNBytes(1_000_001); }
        if (data.length > 1_000_000) throw new IOException("Chunk decoded limit");
        try (var in = new DataInputStream(new ByteArrayInputStream(data))) {
            int x=in.readInt(), z=in.readInt(), min=in.readInt(), count=in.readInt();
            if (count < 1 || count > 64 || min < -128 || min+count > 128) throw new IOException("Invalid sections");
            long key = ((long)x << 32) ^ (z & 0xffffffffL), hash = n(m,"hash",0);
            if (Objects.equals(chunkHashes.get(key), hash)) return;
            var chunk = instance.loadChunk(x,z).join();
            chunk.lockWriteLock();
            try {
                if (chunk instanceof LightingChunk light) light.setFreezeInvalidation(true);
                for (int section = 0; section < count; section++) {
                    boolean empty = in.readBoolean();
                    if (empty && !chunkHashes.containsKey(key)) continue;
                    for (int y=0;y<16;y++) for (int bz=0;bz<16;bz++) for (int bx=0;bx<16;bx++) {
                        int id = empty ? 0 : in.readInt(); int by=(min+section)*16+y;
                        if (by < -64 || by >= 320) continue;
                        Block block = Block.fromStateId(id);
                        if (block == null) block = Block.AIR;
                        if (chunk.getBlock(bx,by,bz).stateId() != block.stateId()) chunk.setBlock(bx,by,bz,block);
                    }
                }
                if (chunk instanceof LightingChunk light) light.setFreezeInvalidation(false);
                chunk.invalidate();
            } finally { chunk.unlockWriteLock(); }
            chunk.sendChunk(); chunkHashes.put(key,hash);
        }
    }
    private void entities(JsonObject m) {
        var p = guest; if (p == null) return;
        var present = new HashSet<Integer>();
        for (var element : m.getAsJsonArray("entities")) {
            var entity = element.getAsJsonObject(); int id=entity.get("id").getAsInt(); present.add(id);
            boolean fresh = entityIds.add(id);
            if (entity.has("player")) {
                UUID uuid=UUID.fromString(entity.get("uuid").getAsString());
                if (profiles.add(uuid)) {
                    var entry=new PlayerInfoUpdatePacket.Entry(uuid, entity.get("player").getAsString(), List.of(), false,
                            0, GameMode.SURVIVAL, null, null, 0, true);
                    p.sendPacket(new PlayerInfoUpdatePacket(PlayerInfoUpdatePacket.Action.ADD_PLAYER, entry));
                }
            }
            if (fresh) raw(p, Base64.getDecoder().decode(entity.get("spawn").getAsString()));
            for (var packet : entity.getAsJsonArray("updates")) raw(p, Base64.getDecoder().decode(packet.getAsString()));
        }
        var removed=new ArrayList<Integer>(); for (int id : entityIds) if (!present.contains(id)) removed.add(id);
        for (int id : removed) { p.sendPacket(new DestroyEntitiesPacket(id)); entityIds.remove(id); }
    }
    private static void raw(Player player, byte[] packet) {
        if (packet.length < 1 || packet.length > 1_000_000) return;
        byte[] framed = NetworkBuffer.makeArray(buffer -> {
            buffer.write(NetworkBuffer.VAR_INT, packet.length); buffer.write(NetworkBuffer.RAW_BYTES, packet);
        });
        var buffer = NetworkBuffer.wrap(framed, 0, framed.length);
        player.sendPacket(new BufferedPacket(buffer, 0, framed.length));
    }
    private ItemStack item(JsonElement element) {
        if (element == null || element.isJsonNull()) return ItemStack.AIR;
        var o=element.getAsJsonObject(); var material=Material.fromKey(o.get("id").getAsString());
        if (material == null || material == Material.AIR) return ItemStack.AIR;
        var max=(int)Math.clamp(n(o,"maxStack",material.maxStackSize()),1,99);
        var count=n(o,"count",1);
        if (count<=0) return ItemStack.AIR;
        var builder=ItemStack.builder(material).amount((int)Math.clamp(count,1,max));
        if (max!=material.maxStackSize()) builder.set(DataComponents.MAX_STACK_SIZE,max);
        if (o.has("maxDamage") && max==1) {
            int durability=(int)Math.clamp(n(o,"maxDamage",1),1,Integer.MAX_VALUE);
            builder.set(DataComponents.MAX_DAMAGE,durability);
            builder.set(DataComponents.DAMAGE,(int)Math.clamp(n(o,"damage",0),0,durability));
        }
        if (o.has("glint")) builder.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE,b(o,"glint"));
        if (o.has("customName")) builder.set(DataComponents.CUSTOM_NAME,display(o.get("customName")));
        if (o.has("itemName")) builder.set(DataComponents.ITEM_NAME,display(o.get("itemName")));
        if (o.has("lore") && o.get("lore").isJsonArray()) {
            var lore=new ArrayList<Component>();
            for (var line:o.getAsJsonArray("lore")) {
                if(lore.size()>=12)break;
                lore.add(display(line));
            }
            builder.set(DataComponents.LORE,List.copyOf(lore));
        }
        if (o.has("enchantments")) builder.set(DataComponents.ENCHANTMENTS,enchantments(o.get("enchantments")));
        if (o.has("storedEnchantments")) builder.set(DataComponents.STORED_ENCHANTMENTS,enchantments(o.get("storedEnchantments")));
        return builder.build();
    }

    private static Component display(JsonElement value) {
        if(!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString())return Component.empty();
        String text=value.getAsString();
        return Component.text(text.substring(0,text.offsetByCodePoints(0,Math.min(160,text.codePointCount(0,text.length())))));
    }

    private static EnchantmentList enchantments(JsonElement element) {
        if (!element.isJsonObject()) return EnchantmentList.EMPTY;
        var entries=new HashMap<RegistryKey<Enchantment>,Integer>();
        for (var pair:element.getAsJsonObject().entrySet()) {
            if(entries.size()>=32)break;
            if(!pair.getKey().matches("minecraft:[a-z0-9._/-]{1,70}") || !pair.getValue().isJsonPrimitive()
                    || !pair.getValue().getAsJsonPrimitive().isNumber())continue;
            var key=RegistryKey.<Enchantment>of(pair.getKey());
            if(MinecraftServer.getEnchantmentRegistry().get(key)!=null)
                entries.put(key,Math.clamp(pair.getValue().getAsInt(),1,255));
        }
        return new EnchantmentList(Map.copyOf(entries));
    }
    private byte ownerSlot() { return (byte)Math.clamp(n(state,"slot",0),0,8); }

    private static void setDisplaySlot(AbstractInventory inventory,int index,ItemStack stack) {
        if (!stack.equals(inventory.getItemStack(index))) inventory.setItemStack(index,stack);
    }

    private void mirrorInventory(Player p) {
        if (state == null || !state.has("items")) return;
        var slots=state.getAsJsonArray("items");
        for (int i=0;i<Math.min(36,slots.size());i++) {
            var stack=item(slots.get(i)); setDisplaySlot(p.getInventory(),i,stack);
            if (view != null && mirroredMenuId<0) setDisplaySlot(view,i < 9 ? i+27 : i-9,stack);
        }
        var off=item(state.get("offHand"));
        var held=p.getHeldSlot();
        if (!off.equals(p.getInventory().getEquipment(EquipmentSlot.OFF_HAND,held)))
            p.getInventory().setEquipment(EquipmentSlot.OFF_HAND,held,off);
        if (view != null && mirroredMenuId<0){
            var main=state.has("mainHand")?item(state.get("mainHand"))
                    : ownerSlot()<slots.size()?item(slots.get(ownerSlot())):ItemStack.AIR;
            setDisplaySlot(view,36,main);
            setDisplaySlot(view,37,off);
        }
        if (state.has("carried")) p.getInventory().setCursorItem(item(state.get("carried")));
        mirrorMenu(p);
    }

    private void mirrorMenu(Player p) {
        if (!granted || !inventoryAllowed || state==null || !state.has("menu")) return;
        var menu=state.getAsJsonObject("menu");
        int id=(int)n(menu,"id",0);
        var slots=menu.getAsJsonArray("slots");
        if(slots==null || slots.size()>128)return;
        if(!b(menu,"external")) {
            if(mirroredMenuId!=-1 && view!=null && p.getOpenInventory()==view)p.closeInventory();
            mirroredMenuId=-1;view=null;closedMenuId=-1;
            if(slots.size()==46){
                var items=new ArrayList<ItemStack>();for(var value:slots)items.add(item(value));
                p.sendPacket(new WindowItemsPacket(0,++inventoryRevision,items,item(state.get("carried"))));
            }
            return;
        }
        int upper=slots.size()-36;
        if(upper<1 || upper>54 || closedMenuId==id)return;
        if(mirroredMenuId!=id || mirroredContainerSlots!=upper || view==null) {
            InventoryType[] types={InventoryType.CHEST_1_ROW,InventoryType.CHEST_2_ROW,InventoryType.CHEST_3_ROW,
                InventoryType.CHEST_4_ROW,InventoryType.CHEST_5_ROW,InventoryType.CHEST_6_ROW};
            int rows=(upper+8)/9;
            view=new Inventory(types[rows-1],Component.text("Контейнер основного ПК"));
            mirroredMenuId=id;mirroredContainerSlots=upper;mirroredDisplaySlots=rows*9;closedMenuId=-1;
            for(int i=0;i<upper;i++)setDisplaySlot(view,i,item(slots.get(i)));
            p.openInventory(view);
        } else for(int i=0;i<upper;i++)setDisplaySlot(view,i,item(slots.get(i)));
    }

    private void textAction(String prefix,String text) {
        if(text==null || text.isBlank() || text.length()>256 || text.chars().anyMatch(Character::isISOControl))return;
        pulse(prefix+Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8)));
    }


    private static void presentHotbar(Player player,GameMode presentation) {
        player.sendPacket(new ChangeGameStatePacket(ChangeGameStatePacket.Reason.CHANGE_GAMEMODE,
                presentation.ordinal()));
        RemoteHud.guestDisplay(player,presentation);
    }

    private void observePacket(PlayerPacketEvent event) {
        var packet=event.getPacket();

        if (packet instanceof ClientKeepAlivePacket || packet instanceof ClientPongPacket
                || packet instanceof ClientSettingsPacket || packet instanceof ClientTeleportConfirmPacket
                || packet instanceof ClientChunkBatchReceivedPacket || packet instanceof ClientPlayerLoadedPacket
                || packet instanceof ClientTickEndPacket) return;
        if (packet instanceof ClientCloseWindowPacket close) {
            var menu=view;
            if (menu!=null && guest.getOpenInventory()==menu
                    && close.windowId()==menu.getWindowId()) { view=null; return; }
        }
        event.setCancelled(true);
        var player=event.getPlayer();
        if (packet instanceof ClientHeldItemChangePacket && state!=null)
            player.sendPacket(new HeldItemChangePacket(ownerSlot()));
        else if (packet instanceof ClientClickWindowPacket) {
            player.getInventory().update(player);
            if (view!=null && player.getOpenInventory()==view) view.update(player);
        } else if (packet instanceof ClientPlayerActionPacket action)
            player.sendPacket(new AcknowledgeBlockChangePacket(action.sequence()));
        else if (packet instanceof ClientUseItemPacket item)
            player.sendPacket(new AcknowledgeBlockChangePacket(item.sequence()));
        else if (packet instanceof ClientPlayerBlockPlacementPacket placement)
            player.sendPacket(new AcknowledgeBlockChangePacket(placement.sequence()));
    }

    private void packet(PlayerPacketEvent event) {
        if (event.getPlayer() != guest) return;
        var packet = event.getPacket(); lastNative = System.nanoTime();
        if (!granted) { observePacket(event); return; }
        if (packet instanceof ClientInputPacket input) {
            keys = (input.forward()?1:0)|(input.backward()?2:0)|(input.left()?4:0)|(input.right()?8:0)
                    |(input.jump()?16:0)|(input.shift()?32:0)|(input.sprint()?64:0);
        } else if (packet instanceof ClientPlayerRotationPacket look) {
            look(look.yaw(),look.pitch());
            if(!Float.isFinite(look.yaw()) || !Float.isFinite(look.pitch()))event.setCancelled(true);
        } else if (packet instanceof ClientPlayerPositionAndRotationPacket look) {
            look(look.position().yaw(),look.position().pitch());
            if(!Float.isFinite(look.position().yaw()) || !Float.isFinite(look.position().pitch()))event.setCancelled(true);
        } else if (packet instanceof ClientPlayerPositionPacket || packet instanceof ClientPlayerPositionStatusPacket) {
            // Let Minestom update the guest's predicted position before comparing with the owner.
        } else if (packet instanceof ClientHeldItemChangePacket slot) {
            if (granted && slot.slot() >= 0 && slot.slot() < 9) { selected=slot.slot(); pulse("slot"); }
            event.setCancelled(true);
        } else if (packet instanceof ClientPlayerActionPacket action) {
            if (granted) switch (action.status()) {
                case STARTED_DIGGING -> { attack=true; pulse("attack"); }
                case FINISHED_DIGGING, CANCELLED_DIGGING -> attack=false;
                case UPDATE_ITEM_STATE -> use=false;
                case DROP_ITEM -> pulse("drop");
                case DROP_ITEM_STACK -> pulse("dropStack");
                case SWAP_ITEM_HAND -> pulse("swapHands");
                default -> {}
            }
            guest.sendPacket(new AcknowledgeBlockChangePacket(action.sequence())); event.setCancelled(true);
        } else if (packet instanceof ClientAttackPacket) {
            if (granted && !attack && !use && !actions.contains("use")) pulse("attack"); event.setCancelled(true);
        } else if (packet instanceof ClientUseItemPacket item) {
            if (granted) { use=true; look(item.yaw(),item.pitch()); pulse("use"); }
            guest.sendPacket(new AcknowledgeBlockChangePacket(item.sequence())); event.setCancelled(true);
        } else if (packet instanceof ClientPlayerBlockPlacementPacket block) {
            if (granted) pulse("use");
            guest.sendPacket(new AcknowledgeBlockChangePacket(block.sequence())); event.setCancelled(true);
        } else if (packet instanceof ClientInteractEntityPacket interact) {
            if (granted) pulse(interact.hand() == null ? "attack" : "use"); event.setCancelled(true);
        } else if (packet instanceof ClientClickWindowPacket click) {
            if(inventoryAllowed && state!=null && state.has("menu")) {
                var menu=state.getAsJsonObject("menu");int id=(int)n(menu,"id",0);
                int slot=click.slot();boolean valid=false;
                if(b(menu,"external") && view!=null && guest.getOpenInventory()==view && click.windowId()==view.getWindowId() && id==mirroredMenuId) {
                    if(slot==-999)valid=true;
                    else if(slot>=0 && slot<mirroredContainerSlots)valid=true;
                    else if(slot>=mirroredDisplaySlots && slot<mirroredDisplaySlots+36) {
                        slot=mirroredContainerSlots+slot-mirroredDisplaySlots;valid=true;
                    }
                } else if(!b(menu,"external") && click.windowId()==0 && (slot==-999 || slot>=0 && slot<46))valid=true;
                if(valid && click.clickType()!=ClientClickWindowPacket.ClickType.CLONE)
                    pulse("menu:"+id+":"+slot+":"+click.button()+":"+click.clickType().name());
            } else if (granted && inventoryAllowed && view != null && guest.getOpenInventory() == view
                    && click.clickType()==ClientClickWindowPacket.ClickType.PICKUP
                    && click.slot() >= 0 && click.slot() < 36 && (click.button() == 0 || click.button() == 1))
                pulse("inventory:" + click.slot() + ":" + click.button());
            event.setCancelled(true); mirrorInventory(guest);
        } else if (packet instanceof ClientCloseWindowPacket) {
            if (granted && inventoryAllowed && mirroredMenuId!=-1) {
                closedMenuId=mirroredMenuId;pulse("menuClose:"+mirroredMenuId);
            } else if (granted && inventoryAllowed && view!=null) pulse("inventoryClose");
            view=null;
        } else if(packet instanceof ClientChatMessagePacket chat) {
            textAction("chat:",chat.message());event.setCancelled(true);
        } else if(packet instanceof ClientCommandChatPacket command) {
            textAction("command:",command.message());event.setCancelled(true);
        } else if(packet instanceof ClientSignedCommandChatPacket command) {
            textAction("command:",command.message());event.setCancelled(true);
        } else if (packet instanceof ClientCreativeInventoryActionPacket || packet instanceof ClientEntityActionPacket) {
            event.setCancelled(true);
        }
    }
    private void look(float yaw, float pitch) {
        if (granted && Float.isFinite(yaw) && Float.isFinite(pitch)) {
            this.yaw=yaw; this.pitch=Math.clamp(pitch,-90,90);
        }
    }
    private void applyMovementAbilities(Player player) {
        boolean mayFly=!granted || state!=null && b(state,"mayFly");
        boolean flying=!granted || mayFly && state!=null && b(state,"flying");
        player.setAllowFlying(mayFly);player.setFlying(flying);
        player.setFlyingSpeed(granted ? (float)Math.clamp(state==null?0.05:d(state,"flySpeed",0.05),0.0,1.0) : 0);
        if(granted && state!=null) {
            double speed=d(state,"walkAttribute",0.1);
            if(Double.isFinite(speed) && speed>=0 && speed<=2)
                player.getAttribute(net.minestom.server.entity.attribute.Attribute.MOVEMENT_SPEED).setBaseValue(speed);
        }
    }
    private void pulse(String value) { if (actions.size() < 16 && !actions.contains(value)) actions.add(value); }
}

