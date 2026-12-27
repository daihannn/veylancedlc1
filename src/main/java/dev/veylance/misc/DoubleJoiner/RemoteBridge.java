package dev.veylance.misc.DoubleJoiner;

import com.google.gson.*;
import dev.veylance.mixin.ClientInputAccessor;
import dev.veylance.mixin.DoubleJoinerActionAccessor;
import io.netty.buffer.Unpooled;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;
import java.util.zip.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.ClientInput;
import ru.veylance.mixin.MultiPlayerGameModeAccessor1;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.*;
import net.minecraft.network.syncher.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.Vec2;


public final class RemoteBridge {
    private static final Gson JSON = new Gson();
    private static final Set<Object> SAFE_DATA = Set.of(EntityDataSerializers.BYTE, EntityDataSerializers.INT,
            EntityDataSerializers.LONG, EntityDataSerializers.FLOAT, EntityDataSerializers.STRING,
            EntityDataSerializers.COMPONENT, EntityDataSerializers.OPTIONAL_COMPONENT, EntityDataSerializers.BOOLEAN,
            EntityDataSerializers.ROTATIONS, EntityDataSerializers.BLOCK_POS, EntityDataSerializers.OPTIONAL_BLOCK_POS,
            EntityDataSerializers.BLOCK_STATE, EntityDataSerializers.OPTIONAL_BLOCK_STATE, EntityDataSerializers.POSE,
            EntityDataSerializers.VECTOR3, EntityDataSerializers.QUATERNION, EntityDataSerializers.ITEM_STACK);
    private static volatile RemoteBridge current;
    private static volatile boolean handingOff;
    private static volatile boolean allowExit;
    private static volatile boolean hiddenRelay;
    private static volatile boolean hadGuest;
    private final Process process;
    private final ArrayBlockingQueue<JsonObject> outbound = new ArrayBlockingQueue<>(64);
    private final String invitation;
    private final int port;
    private volatile boolean ready, connected, closed;
    private volatile String guestName="";
    private volatile long lastMessage;
    private volatile Frame input;
    private record Frame(long epoch, long lease, long sequence, int keys, float yaw, float pitch,
                         boolean attack, boolean use, int slot, List<String> actions) {}
    private final ConcurrentLinkedQueue<Frame> pulses = new ConcurrentLinkedQueue<>();
    private Object world, connection;
    private volatile long epoch = 1, lease = 1, grantUntil, armedUntil, lastSequence = -1;
    private long nextState, nextEntities;
    private boolean background, allowInventory, wasAttacking, wasUsing;
    private InventoryScreen delegatedInventory;
    private int centerX = Integer.MIN_VALUE, centerZ = Integer.MIN_VALUE, nextEntityId = 1_000_000;
    private final LinkedHashSet<Long> chunks = new LinkedHashSet<>();
    private final Map<Long,Long> sentChunks = new HashMap<>();
    private final Map<UUID,Integer> entityIds = new HashMap<>();
    private final ConcurrentLinkedQueue<Long> dirtyChunks = new ConcurrentLinkedQueue<>();
    @SuppressWarnings("rawtypes") private net.minecraft.network.codec.StreamCodec packetCodec;
    private volatile boolean resnapshot;
    private volatile String failure;
    private volatile String lastDiagnostic="";
    private long waitingSince;

    private RemoteBridge(Minecraft c, int port, String nickname, boolean anyName) throws Exception {
        this.port=port;
        invitation=anyName?"--any-name":nickname.isBlank() ? "DJ_" + UUID.randomUUID().toString().replace("-", "").substring(0,12) : nickname;
        if (!anyName && !GuestAccess.validName(invitation))
            throw new IllegalArgumentException("Неверный ник второго компьютера");
        world=c.level; connection=c.getConnection();
        List<Path> libraries=extract(c);
        String classpath=String.join(File.pathSeparator,libraries.stream().map(Path::toString).toList());
        process=new ProcessBuilder(Path.of(System.getProperty("java.home"),"bin","java.exe").toString(),
                "-Xmx256m", "-XX:HeapBaseMinAddress=40g", "-XX:ReservedCodeCacheSize=64m", "-XX:ActiveProcessorCount=2", "-Dminestom.chunk-view-distance=8", "--enable-native-access=ALL-UNNAMED", "-cp", classpath,
                "dev.veylance.bridge.BridgeServer", Integer.toString(port), invitation, c.player.getGameProfile().name())
                .directory(c.gameDirectory).start();
        lastMessage=System.nanoTime();
        Thread.ofVirtual().name("DoubleJoiner bridge writer").start(this::writeLoop);
        Thread.ofVirtual().name("DoubleJoiner bridge reader").start(this::readLoop);
        Thread.ofVirtual().name("DoubleJoiner bridge diagnostics").start(() -> {
            try (var reader=process.errorReader(StandardCharsets.UTF_8)) {
                String line; while ((line=reader.readLine())!=null) {
                    lastDiagnostic=line.length()>300?line.substring(0,300):line;
                    System.getLogger("DoubleJoiner bridge").log(System.Logger.Level.WARNING,line);
                }
            } catch (IOException ignored) {}
        });
    }
    public static boolean active() { return current!=null; }
    public static boolean hasConnectedGuest(){ var b=current; return b!=null && b.ready && b.connected && !b.closed && b.process.isAlive(); }
    public static boolean shouldKeepRelay(){ var b=current; return b!=null && !b.closed && b.process.isAlive(); }
    public static boolean allowExit(){ return allowExit; }
    public static boolean requestExitHandoff() {
        if (handingOff || hiddenRelay) return true;
        if (!hasConnectedGuest()) return false;
        handingOff=true; allowExit=false; hiddenRelay=true;
        return true;
    }
    public static String guestName(){var b=current;return b==null?"":b.guestName;}
    public static void forwardMessage(Component message, boolean overlay) {
        var bridge=current;
        if(bridge==null || !bridge.connected || message==null)return;
        String text=message.getString();if(text.length()>2048)text=text.substring(0,2048);
        var payload=bridge.command("message");payload.addProperty("text",text);payload.addProperty("overlay",overlay);
        bridge.send(payload);
    }
    public static boolean ready() {var b=current;return b!=null&&b.ready&&!b.closed&&b.process.isAlive();}
    public static String invitation() { return current==null ? "" : current.invitation; }
    public static int port() { return current==null ? DoubleJoiner.DEFAULT_PORT : current.port; }
    public static boolean controlling() { var b=current; return b!=null && b.controlLive(); }
    public static String status() {
        var b=current;
        return b==null ? "мост остановлен" : !b.ready ? "мост запускается" : b.waitingSince!=0
                ? "вход открыт, ожидает переподключения основного окна" : !b.connected
                ? "ожидает второго компьютера, ник " + (b.invitation.equals("--any-name")?"любой":b.invitation) : b.controlLive() ? "управляет второй компьютер" : "второй компьютер наблюдает";
    }
    public static void start(Minecraft c,int port,String nickname,boolean anyName) {
        if (current!=null) return;
        if (c.level==null || c.player==null || c.getConnection()==null) { message("Сначала войди в игровой мир."); return; }
        try {
            current=new RemoteBridge(c,port,nickname.trim(),anyName);
            current.send(current.command("reset"));
            message("Локальный мост запускается; ник второго компьютера: "+(anyName?"любой (включая ник основного клиента)":current.invitation));
        } catch (Exception e) {
            System.getLogger("DoubleJoiner").log(System.Logger.Level.ERROR,"Bridge startup failed",e);
            message("Не удалось запустить мост: "+e.getMessage());
        }
    }
    private static List<Path> extract(Minecraft c) throws Exception {
        String index;
        try (var stream=RemoteBridge.class.getResourceAsStream("/doublejoin-runtime/index.txt")) {
            if (stream==null) throw new IOException("Отсутствуют файлы локального сервера. Пересобери клиент.");
            index=new String(stream.readAllBytes(),StandardCharsets.UTF_8);
        }
        String build=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(index.getBytes(StandardCharsets.UTF_8))).substring(0,16);
        Path root=c.gameDirectory.toPath().toAbsolutePath().resolve("config/veylance/doublejoin-runtime").resolve(build);
        Files.createDirectories(root);
        var result=new ArrayList<Path>();
        for (String line:index.lines().toList()) {
            if (line.isBlank()) continue;
            String[] entry=line.split(" ",2); Path target=root.resolve(entry[0]).normalize();
            if (!target.startsWith(root) || !entry[0].endsWith(".jar")) throw new IOException("Invalid runtime index");
            boolean correct=Files.isRegularFile(target) && digest(Files.readAllBytes(target)).equals(entry[1]);
            if (!correct) {
                try (var source=RemoteBridge.class.getResourceAsStream("/doublejoin-runtime/"+entry[0])) {
                    if (source==null) throw new IOException("Missing "+entry[0]);
                    byte[] data=source.readAllBytes();
                    if (!digest(data).equals(entry[1])) throw new IOException("Runtime checksum mismatch");
                    Files.write(target,data);
                }
            }
            result.add(target);
        }
        return result;
    }
    private static String digest(byte[] bytes) throws Exception { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)); }
    private JsonObject command(String type) { var m=new JsonObject(); m.addProperty("type",type); m.addProperty("epoch",epoch); return m; }
    private boolean send(JsonObject message) {
        if (closed) return false;
        if (outbound.offer(message)) return true;
        String type=message.get("type").getAsString();
        if (Set.of("grant","revoke","reset","inventory","transfer").contains(type)) {
            outbound.removeIf(m -> Set.of("state","chunk","entities","raw").contains(m.get("type").getAsString()));
            return outbound.offer(message);
        }
        return false;
    }
    private void writeLoop() {
        try (var writer=process.outputWriter(StandardCharsets.UTF_8)) {
            while (!closed) {
                var m=outbound.poll(1,TimeUnit.SECONDS); if (m==null) continue;
                writer.write(JSON.toJson(m)); writer.newLine(); writer.flush();
            }
        } catch (Exception e) { if (!closed) failure="Потеряна связь с локальным сервером"; }
    }
    private void readLoop() {
        try (var reader=process.inputReader(StandardCharsets.UTF_8)) {
            String line;
            while ((line=reader.readLine())!=null && !closed) {
                if (!line.startsWith("VEYLANCE_BRIDGE ") || line.length()>6_000_000) continue;
                var m=JsonParser.parseString(line.substring("VEYLANCE_BRIDGE ".length())).getAsJsonObject();
                String type=m.get("type").getAsString(); lastMessage=System.nanoTime();
                if (type.equals("ready")) {

                    Minecraft.getInstance().execute(() -> {
                        if(current!=this||closed)return;
                        for (var entry:m.getAsJsonObject("blocks").entrySet()) {
                            var block=BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.parse(entry.getKey()));
                            if (block==null || Block.getId(block.defaultBlockState())!=entry.getValue().getAsInt()) {
                                failure="Несовместимые таблицы блоков Minecraft и локального сервера"; return;
                            }
                        }
                        ready=true; message("Мост готов; ник второго компьютера: "+(invitation.equals("--any-name")?"любой (включая ник основного клиента)":invitation));
                    });
                } else if (type.equals("guest")) {
                    connected=m.get("connected").getAsBoolean();
                    if (connected) hadGuest=true;
                    guestName=connected&&m.has("name")?m.get("name").getAsString():"";
                    Minecraft.getInstance().execute(() -> {
                        revoke();
                        if (!connected && hiddenRelay && hadGuest) {
                            hiddenRelay=false; handingOff=false; allowExit=true;
                            Minecraft.getInstance().stop();
                        }
                    });
                } else if (type.equals("resnapshot")) resnapshot=true;
                else if (type.equals("stale")) Minecraft.getInstance().execute(this::revoke);
                else if (type.equals("error")) failure="Ошибка локального сервера: "+m.get("message").getAsString();
                else if (type.equals("input")) {
                    long e=m.get("epoch").getAsLong(), token=m.get("lease").getAsLong(), seq=m.get("seq").getAsLong();
                    float yaw=m.get("yaw").getAsFloat(), pitch=m.get("pitch").getAsFloat();
                    if (e!=epoch || token!=lease || !controlLive() || seq<=lastSequence || !Float.isFinite(yaw) || !Float.isFinite(pitch)) continue;
                    lastSequence=seq;
                    var actions=new ArrayList<String>();
                    for (var a:m.getAsJsonArray("actions")) if (actions.size()<16 && a.getAsString().length()<=2048) actions.add(a.getAsString());
                    var frame=new Frame(e,token,seq,m.get("keys").getAsInt()&127,yaw,Math.clamp(pitch,-90,90),
                            m.get("attack").getAsBoolean(),m.get("use").getAsBoolean(),m.get("slot").getAsInt(),List.copyOf(actions));
                    input=frame; if (!actions.isEmpty() && pulses.size()<32) pulses.add(frame);
                }
            }
        } catch (Exception e) { if (!closed) failure="Локальный сервер отключился: "+e.getClass().getSimpleName(); }
        finally { if (!closed) failure="Локальный сервер завершён"; }
    }
    public static void arm() {
        var b=current; if (b==null || !b.connected) { message("Сначала дождись подключения второго компьютера."); return; }
        if (!DoubleJoiner.backgroundControl()) DoubleJoiner.toggleBackground();
        b.armedUntil=System.nanoTime()+10_000_000_000L;
        message("Передача подготовлена. Управление второму ПК; возврат F10.");
        Minecraft.getInstance().gui.setScreen(null);
    }
    public static void revokeControl() { var b=current; if (b!=null) { b.revoke(); message("Управление возвращено основному окну."); } }
    public static void ownerMouseInput() {
        // Control ownership changes only through explicit commands or session failure.
    }
    private void revoke() {
        grantUntil=0; armedUntil=0; input=null; pulses.clear(); lease++; lastSequence=-1;
        var m=command("revoke"); m.addProperty("lease",lease); send(m);
        releaseActions(Minecraft.getInstance()); delegatedInventory=null;
        try { KeyMapping.releaseAll(); } catch (RuntimeException ignored) {}
    }
    public static void showInventory() {
        var b=current; if (b==null || !b.connected) return;
        if (b.allowInventory && b.controlLive()) {
            var c=Minecraft.getInstance(); b.delegatedInventory=new InventoryScreen(c.player); c.gui.setScreen(b.delegatedInventory);
        }
        b.send(b.command("inventory"));
    }
    public static void tick(Minecraft c,boolean background,boolean inventory) {
        var b=current; if (b==null) return;
        b.background=background; b.allowInventory=inventory;
        if (b.failure!=null) { String reason=b.failure; stop(); message(reason); return; }
        if (!b.process.isAlive()) {int exit=b.process.exitValue();stop();message("Локальный сервер остановился (код "+exit+"). "+b.lastDiagnostic);return;}
        long now=System.nanoTime();
        if(c.player==null||c.level==null||c.getConnection()==null){
            if(b.waitingSince==0){
                b.waitingSince=now;b.resetWorld(null,null);
                message("Основной клиент переподключается. Локальный вход остаётся открыт на порту "+b.port+" на 30 секунд.");
            }
            if(now-b.waitingSince>30_000_000_000L){stop();message("Вход закрыт: основной клиент не вернулся в игровой мир за 30 секунд.");}
            return;
        }
        if(b.waitingSince!=0||c.level!=b.world||c.getConnection()!=b.connection){
            b.waitingSince=0;b.resetWorld(c.level,c.getConnection());
        }
        boolean menu=c.gui.screen()!=null && c.gui.screen()!=b.delegatedInventory;
        if (menu && !(c.gui.screen() instanceof AbstractContainerScreen<?>)) {
            if(b.grantUntil!=0) {
                b.revoke();
                message("Основной ПК открыл меню. Управление возвращено; передай его заново после закрытия меню.");
            }
        } else if ((!background && !c.isWindowActive()) || c.gui.overlay()!=null || now-b.lastMessage>3_000_000_000L) {
            if (b.grantUntil!=0) b.revoke();
        } else if (b.armedUntil!=0) {
            if (now<b.armedUntil && b.connected) {
                b.grantUntil=DoubleJoiner.controlSeconds()==0 ? Long.MAX_VALUE : now+120_000_000_000L;
                b.lease++; b.input=null; b.lastSequence=-1;
                b.wasAttacking=b.wasUsing=false;
                var m=b.command("grant"); m.addProperty("lease",b.lease); m.addProperty("inventory",inventory);
                if (b.send(m)) { try { KeyMapping.releaseAll(); } catch (RuntimeException ignored) {} message("Управляет второй компьютер. Возврат: F10 в основном окне."); }
                else { b.revoke(); message("Передача не отправлена: очередь занята. Повтори команду."); }
            }
            b.armedUntil=0;
        }
        if (b.grantUntil!=0 && now>=b.grantUntil) { b.revoke(); message("Время передачи истекло. Управляет основное окно."); }
        if (b.resnapshot) { b.resnapshot=false; b.lastHud=null; b.nextHud=0; b.sentChunks.clear(); b.centerX=Integer.MIN_VALUE; b.entityIds.clear(); }
        if (b.ready && b.connected) {
            b.updateChunks(c);
            if (now>=b.nextState) { b.nextState=now+50_000_000L; b.state(c); }
            if (now>=b.nextEntities) { b.nextEntities=now+100_000_000L; b.entities(c); }
        } else if (b.ready && now>=b.nextState) { b.nextState=now+50_000_000L; b.state(c); }
        b.applyActions(c);
    }
    private void resetWorld(Object nextWorld,Object nextConnection){
        revoke();world=nextWorld;connection=nextConnection;epoch++;
        chunks.clear();sentChunks.clear();entityIds.clear();dirtyChunks.clear();packetCodec=null;
        centerX=Integer.MIN_VALUE;centerZ=Integer.MIN_VALUE;
        outbound.clear();send(command("reset"));nextState=nextEntities=nextHud=0;lastHud=null;
    }
    private boolean controlLive() { return connected && ready && waitingSince==0 && !closed && System.nanoTime()<grantUntil; }
    public static boolean applyInput(ClientInput target) {
        var b=current; if (b==null || !b.controlLive()) return false;
        var c=Minecraft.getInstance();
        if ((!b.background && !c.isWindowActive()) || c.gui.overlay()!=null) { b.revoke(); return false; }
        var frame=b.input; int k=frame==null ? 0 : frame.keys();
        if (c.gui.screen()!=null) k=0;
        var keys=new Input((k&1)!=0,(k&2)!=0,(k&4)!=0,(k&8)!=0,(k&16)!=0,(k&32)!=0,(k&64)!=0);
        var access=(ClientInputAccessor)target; access.setKeyPresses(keys);
        var move=new Vec2((keys.left()?1:0)-(keys.right()?1:0),(keys.forward()?1:0)-(keys.backward()?1:0));
        access.setMoveVector(move.lengthSquared()>0?move.normalized():Vec2.ZERO); return true;
    }
    private void applyActions(Minecraft c) {
        if (!controlLive()) { releaseActions(c); return; }
        if (c.gui.screen()!=null && !(allowInventory && c.gui.screen() instanceof AbstractContainerScreen<?>)) { releaseActions(c); return; }
        var frame=input; if (frame==null || frame.epoch()!=epoch || frame.lease()!=lease) return;
        if (c.gui.screen()==null) {
            c.player.setYRot(frame.yaw()); c.player.setXRot(frame.pitch()); ((DoubleJoinerActionAccessor)c).veylance$pick(1);
            selectSlot(c, frame.slot());
        }
        var actions=(DoubleJoinerActionAccessor)c;
        for (int i=0;i<16;i++) {
            var event=pulses.poll(); if (event==null) break;
            if (event.epoch()!=epoch || event.lease()!=lease) continue;
            for (String action:event.actions()) {
                if (applyDelegatedAction(c, action)) continue;
                if (action.equals("inventoryClose") && c.gui.screen()==delegatedInventory) {
                    if (c.player.containerMenu.getCarried().isEmpty()) { delegatedInventory.onClose(); delegatedInventory=null; }
                    else send(command("inventory"));
                }
                if (c.gui.screen()==null) {
                    if (action.equals("attack")) actions.veylance$startAttack();
                    else if (action.equals("use")) actions.veylance$startUseItem();
                    else if (action.equals("slot")) selectSlot(c, event.slot());
                }
                if (allowInventory && c.gui.screen()==delegatedInventory && action.startsWith("inventory:")) {
                    var parts=action.split(":"); if (parts.length!=3) continue;
                    int slot=Integer.parseInt(parts[1]), button=Integer.parseInt(parts[2]);
                    if (slot>=0 && slot<36 && (button==0 || button==1) && c.player.containerMenu==c.player.inventoryMenu)
                        c.gameMode.handleContainerInput(c.player.inventoryMenu.containerId,slot<27?slot+9:slot-27+36,
                                button,ContainerInput.PICKUP,c.player);
                }
            }
        }
        if (c.gui.screen()==null && (frame.attack() || wasAttacking)) actions.veylance$continueAttack(frame.attack());
        if (wasUsing && !frame.use() && c.player.isUsingItem()) c.gameMode.releaseUsingItem(c.player);
        wasAttacking=frame.attack(); wasUsing=frame.use();
    }
    private boolean applyDelegatedAction(Minecraft c, String action) {
        if (action.startsWith("chat:") || action.startsWith("command:")) {
            try {
                int split=action.indexOf(':');
                String text=new String(Base64.getDecoder().decode(action.substring(split+1)),StandardCharsets.UTF_8);
                if (text.isBlank() || text.length()>256 || text.chars().anyMatch(Character::isISOControl)) return true;
                if (action.startsWith("command:")) RemoteCommandContext.forward(
                    () -> ru.veylance.client.util.QueuedCommandScheduler.sendDirect(c.getConnection(),text,null));
                else c.getConnection().sendChat(text);
            } catch (IllegalArgumentException ignored) {}
            return true;
        }
        if (action.equals("drop") || action.equals("dropStack") || action.equals("swapHands")) {
            if (c.gui.screen()==null) {
                var kind=action.equals("swapHands") ? ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND
                    : action.equals("dropStack") ? ServerboundPlayerActionPacket.Action.DROP_ALL_ITEMS : ServerboundPlayerActionPacket.Action.DROP_ITEM;
                c.getConnection().send(new ServerboundPlayerActionPacket(kind,net.minecraft.core.BlockPos.ZERO,net.minecraft.core.Direction.DOWN));
            }
            return true;
        }
        if (action.startsWith("menuClose:")) {
            try {
                int id=Integer.parseInt(action.substring(10));
                if (allowInventory && c.player.containerMenu!=c.player.inventoryMenu && c.player.containerMenu.containerId==id)
                    c.player.closeContainer();
            } catch (NumberFormatException ignored) {}
            return true;
        }
        if (!action.startsWith("menu:")) return false;
        if (!allowInventory || c.gameMode==null) return true;
        try {
            String[] parts=action.split(":",-1);if(parts.length!=5)return true;
            int id=Integer.parseInt(parts[1]), slot=Integer.parseInt(parts[2]), button=Integer.parseInt(parts[3]);
            var menu=c.player.containerMenu;
            if(menu.containerId!=id || slot!=-999 && (slot<0 || slot>=menu.slots.size()))return true;
            ContainerInput kind=ContainerInput.valueOf(parts[4]);
            boolean valid=switch(kind) {
                case PICKUP, QUICK_MOVE, THROW, PICKUP_ALL -> button==0 || button==1;
                case SWAP -> button>=0 && button<=8 || button==40;
                case QUICK_CRAFT -> button>=0 && button<=10 && (button&3)<=2;
                default -> false;
            };
            if(valid)c.gameMode.handleContainerInput(id,slot,button,kind,c.player);
        } catch (IllegalArgumentException ignored) {}
        return true;
    }
    private static void selectSlot(Minecraft c,int slot){
        if(slot<0||slot>=9||c.player==null||c.player.getInventory().getSelectedSlot()==slot)return;
        c.player.getInventory().setSelectedSlot(slot);
        if(c.gameMode!=null)((MultiPlayerGameModeAccessor1)c.gameMode).veylance$syncSelectedSlot();
    }
    private void releaseActions(Minecraft c) {
        if (wasAttacking && c.player!=null) ((DoubleJoinerActionAccessor)c).veylance$continueAttack(false);
        if (wasUsing && c.player!=null && c.gameMode!=null && c.player.isUsingItem()) c.gameMode.releaseUsingItem(c.player);
        wasAttacking=wasUsing=false;
    }
    private long nextHud;
    private JsonObject lastHud;

    private void state(Minecraft c) {
        var m=command("state"); var p=c.player;
        m.addProperty("x",p.getX()); m.addProperty("y",p.getY()); m.addProperty("z",p.getZ());
        m.addProperty("yaw",p.getYRot()); m.addProperty("pitch",p.getXRot());
        m.addProperty("health",p.getHealth()); m.addProperty("food",p.getFoodData().getFoodLevel());
        m.addProperty("slot",p.getInventory().getSelectedSlot()); m.addProperty("time",c.level.getOverworldClockTime());
        m.addProperty("mayFly",p.getAbilities().mayfly);m.addProperty("flying",p.getAbilities().flying);
        m.addProperty("flySpeed",p.getAbilities().getFlyingSpeed());
        m.addProperty("walkAttribute",p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED));
        var items=new JsonArray(); for (int i=0;i<36;i++) items.add(item(p.getInventory().getItem(i)));
        m.add("items",items);
        m.add("mainHand",item(p.getMainHandItem()));
        m.add("offHand",item(p.getOffhandItem()));
        m.add("carried",item(p.containerMenu.getCarried()));
        var menu=new JsonObject();menu.addProperty("id",p.containerMenu.containerId);
        var menuItems=new JsonArray();
        for(var slot:p.containerMenu.slots.stream().limit(128).toList())menuItems.add(item(slot.getItem()));
        menu.add("slots",menuItems);
        menu.addProperty("external",p.containerMenu!=p.inventoryMenu);
        m.add("menu",menu);
        send(m);
        long now=System.nanoTime();
        if (now>=nextHud) {
            nextHud=now+350_000_000L;
            var snapshot=RemoteHudSnapshot.capture(c);
            if (!snapshot.equals(lastHud)) {
                var hud=command("hud"); hud.add("snapshot",snapshot);
                if(send(hud))lastHud=snapshot;
            }
        }
    }
    private static JsonObject item(ItemStack stack) {
        var item=new JsonObject(); item.addProperty("id",BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
        item.addProperty("count",stack.getCount());
        if (stack.isEmpty()) return item;
        var name=stack.get(net.minecraft.core.component.DataComponents.CUSTOM_NAME);
        if (name!=null) item.addProperty("customName",displayText(name.getString()));
        var itemName=stack.get(net.minecraft.core.component.DataComponents.ITEM_NAME);
        if (itemName!=null) item.addProperty("itemName",displayText(itemName.getString()));
        var lore=stack.get(net.minecraft.core.component.DataComponents.LORE);
        if (lore!=null && !lore.lines().isEmpty()) {
            var lines=new JsonArray();
            for(var line:lore.lines().stream().limit(12).toList())lines.add(displayText(line.getString()));
            item.add("lore",lines);
        }
        var max=stack.get(net.minecraft.core.component.DataComponents.MAX_STACK_SIZE);
        if (max!=null) item.addProperty("maxStack",max);
        var maxDamage=stack.get(net.minecraft.core.component.DataComponents.MAX_DAMAGE);
        if (maxDamage!=null && maxDamage>0) {
            item.addProperty("maxDamage",maxDamage);
            item.addProperty("damage",stack.getDamageValue());
        }
        item.addProperty("glint",stack.hasFoil());
        addEnchantments(item,"enchantments",stack.get(net.minecraft.core.component.DataComponents.ENCHANTMENTS));
        addEnchantments(item,"storedEnchantments",stack.get(net.minecraft.core.component.DataComponents.STORED_ENCHANTMENTS));
        return item;
    }

    private static String displayText(String value) {
        return value.substring(0,value.offsetByCodePoints(0,Math.min(160,value.codePointCount(0,value.length()))));
    }

    private static void addEnchantments(JsonObject item,String field,net.minecraft.world.item.enchantment.ItemEnchantments levels) {
        if (levels==null || levels.isEmpty()) return;
        var result=new JsonObject();
        for (var level:levels.entrySet()) {
            if(result.size()>=32) break;
            level.getKey().unwrapKey().ifPresent(key-> {
                String id=key.identifier().toString();
                if (id.startsWith("minecraft:") && id.length()<=80) result.addProperty(id,level.getIntValue());
            });
        }
        if(!result.isEmpty())item.add(field,result);
    }
    public static void dirty(int x,int z) { var b=current; if (b!=null && b.dirtyChunks.size()<512) b.dirtyChunks.add(chunkKey(x,z)); }
    private static long chunkKey(int x,int z) { return ((long)x<<32)^(z&0xffffffffL); }
    private void updateChunks(Minecraft c) {
        int cx=c.player.chunkPosition().x(), cz=c.player.chunkPosition().z();
        if (cx!=centerX || cz!=centerZ) {
            centerX=cx; centerZ=cz;
            for (int radius=0;radius<=5;radius++) for (int x=-radius;x<=radius;x++) for (int z=-radius;z<=radius;z++)
                if (Math.max(Math.abs(x),Math.abs(z))==radius) chunks.add(chunkKey(cx+x,cz+z));
        }
        Long dirty; while ((dirty=dirtyChunks.poll())!=null) chunks.add(dirty);
        if (chunks.isEmpty() || outbound.size()>48) return;
        long key=chunks.iterator().next(); chunks.remove(key);
        int x=(int)(key>>32), z=(int)key;
        if (Math.abs(x-cx)>7 || Math.abs(z-cz)>7) { sentChunks.remove(key); return; }
        var chunk=c.level.getChunkSource().getChunk(x,z,ChunkStatus.FULL,false);
        if (chunk==null) return;
        try {
            var bytes=new ByteArrayOutputStream(); var data=new DataOutputStream(bytes);
            data.writeInt(x); data.writeInt(z); data.writeInt(chunk.getMinSectionY()); data.writeInt(chunk.getSectionsCount());
            for (var section:chunk.getSections()) {
                boolean empty=section.hasOnlyAir(); data.writeBoolean(empty);
                if (!empty) for (int by=0;by<16;by++) for (int bz=0;bz<16;bz++) for (int bx=0;bx<16;bx++)
                    data.writeInt(Block.getId(section.getBlockState(bx,by,bz)));
            }
            byte[] raw=bytes.toByteArray(); var crc=new CRC32(); crc.update(raw); long hash=crc.getValue();
            if (Objects.equals(sentChunks.get(key),hash)) return;
            var packed=new ByteArrayOutputStream();
            try (var zip=new DeflaterOutputStream(packed,new Deflater(Deflater.BEST_SPEED))) { zip.write(raw); }
            var m=command("chunk"); m.addProperty("hash",hash); m.addProperty("data",Base64.getEncoder().encodeToString(packed.toByteArray()));
            if (send(m)) sentChunks.put(key,hash); else chunks.add(key);
        } catch (IOException e) { failure="Не удалось передать чанк"; }
    }
    @SuppressWarnings({"rawtypes","unchecked"})
    private byte[] encode(Minecraft c,Packet<?> packet) {
        var buffer=Unpooled.buffer();
        try {
            if (packetCodec==null) packetCodec=GameProtocols.CLIENTBOUND_TEMPLATE.bind(RegistryFriendlyByteBuf.decorator(c.getConnection().registryAccess())).codec();
            packetCodec.encode(buffer,packet);
            byte[] bytes=new byte[buffer.readableBytes()]; buffer.readBytes(bytes); return bytes;
        } finally { buffer.release(); }
    }
    private String encoded(Minecraft c,Packet<?> packet) { return Base64.getEncoder().encodeToString(encode(c,packet)); }
    private void entities(Minecraft c) {
        var m=command("entities"); var list=new JsonArray(); int count=0;
        for (var entity:c.level.entitiesForRendering()) {
            if (entity==c.player || entity.isRemoved() || entity.distanceToSqr(c.player)>48*48 || ++count>96) continue;
            int id=entityIds.computeIfAbsent(entity.getUUID(),ignored->nextEntityId++);
            var e=new JsonObject(); e.addProperty("id",id); e.addProperty("uuid",entity.getUUID().toString());
            if (entity instanceof net.minecraft.world.entity.player.Player player) e.addProperty("player",player.getGameProfile().name());
            var spawn=new ClientboundAddEntityPacket(id,entity.getUUID(),entity.getX(),entity.getY(),entity.getZ(),
                    entity.getXRot(),entity.getYRot(),entity.getType(),0,entity.getDeltaMovement(),entity.getYHeadRot());
            e.addProperty("spawn",encoded(c,spawn));
            var updates=new JsonArray();
            updates.add(encoded(c,new ClientboundEntityPositionSyncPacket(id,net.minecraft.world.entity.PositionPath.of(entity.position()),entity.getYRot(),entity.getXRot(),entity.onGround())));
            var values=entity.getEntityData().getNonDefaultValues();
            if (values!=null) {
                var safe=new ArrayList<SynchedEntityData.DataValue<?>>();
                for (var value:values) if (SAFE_DATA.contains(value.serializer())) {
                    if (value.serializer()==EntityDataSerializers.ITEM_STACK)
                        safe.add(new SynchedEntityData.DataValue<>(value.id(),EntityDataSerializers.ITEM_STACK,basic((ItemStack)value.value())));
                    else safe.add(value);
                }
                updates.add(encoded(c,new ClientboundSetEntityDataPacket(id,safe)));
            }
            if (entity instanceof LivingEntity living) {
                var equipment=new ArrayList<com.mojang.datafixers.util.Pair<EquipmentSlot,ItemStack>>();
                for (var slot:EquipmentSlot.values()) equipment.add(com.mojang.datafixers.util.Pair.of(slot,basic(living.getItemBySlot(slot))));
                updates.add(encoded(c,new ClientboundSetEquipmentPacket(id,equipment)));
            }
            e.add("updates",updates); list.add(e);
        }
        m.add("entities",list); send(m);
    }
    private static ItemStack basic(ItemStack stack) { return stack.isEmpty()?ItemStack.EMPTY:new ItemStack(stack.getItem(),stack.getCount()); }
    public static void stop() {
        handingOff=false; hiddenRelay=false; allowExit=false; hadGuest=false;
        var b=current; if (b==null) { return; }
        b.revoke(); b.closed=true; current=null;
        try { b.process.getOutputStream().close(); } catch (IOException ignored) {}
        b.process.destroy();
        Thread.ofVirtual().start(() -> {
            try { if (!b.process.waitFor(3,TimeUnit.SECONDS)) b.process.destroyForcibly(); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });
    }
    private static void message(String text) { DoubleJoiner.notice(text); Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage(Component.literal("[DoubleJoiner] "+text)); }
}

