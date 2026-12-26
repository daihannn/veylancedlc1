package dev.veylance.misc.DoubleJoiner;


import dev.veylance.mixin.ClientInputAccessor;
import java.net.InetAddress;
import java.io.IOException;
import java.util.Set;
import java.util.List;
import java.util.UUID;
import ru.veylance.client.util.SensitiveTraceScrubber;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerConnectionListener;
import net.minecraft.server.players.NameAndId;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec2;


public final class DoubleJoiner {
    public static final int DEFAULT_PORT = 38473;
    private static final Address ADDRESS = new Address();
    private static class Address { String text=""; }
    private static int mode;
    private static volatile IntegratedServer active;
    private static volatile UUID ownerId;
    private static volatile String ownerName, invited;
    private static volatile boolean running, enabled;
    private static final boolean anyGuestName = true;
    private static boolean sessionAnyName;
    private static volatile UUID guestId;
    private static volatile long controlUntil;
    private static volatile Input remoteInput = Input.EMPTY;
    private record Look(float yaw, float pitch) {}
    private static volatile Look remoteLook;
    private static volatile boolean backgroundControl;
    private static volatile boolean bridgeInventory;
    private static boolean guestWasControlling;
    private static float guestFlightSpeed;
    private static boolean oldAuthentication;
    private static GameType oldGameType;
    private static boolean oldCommands;
    private static boolean sharedCamera;
    private static long armedUntil;
    private static KeyMapping reclaim;
    private static SimpleContainer inventoryView;
    private static ServerPlayer inventoryGuest;
    private static int projectedSlot=-1;
    private static final ItemStack[] projectedItems=new ItemStack[37];
    private static int ticks;
    private static boolean copyLocalWhenReady;
    private static boolean autoOpen=Boolean.parseBoolean(System.getenv("VEYLANCE_DOUBLEJOIN_AUTO_OPEN"));
    private static final PinggyTunnel tunnel=new PinggyTunnel(pinggyRuntime());
    private static boolean tunnelRequested,tunnelFailed;
    private static long tunnelGeneration,tunnelWaitUntil,tunnelExpiresAt;
    private static String generatedTunnelAddress="";
    private static long tunnelCopyRequest;

    
    private static volatile String diagnostic="Вход закрыт. Войди в мир и нажми «Открыть вход».";
    private DoubleJoiner() {}
    private static int guestPort(){return Boolean.getBoolean("veylance.doubleJoinQa")||Boolean.getBoolean("veylance.serverHelperQa")?38478:DEFAULT_PORT;}
    private static String randomNickname(){return "DJ_"+UUID.randomUUID().toString().replace("-","").substring(0,12);}
    public static String tunnelAddress(){return ADDRESS.text;}
    public static void tunnelAddress(String value){ADDRESS.text=value==null?"":value;}
    public static String diagnostic(){return diagnostic;}
    public static boolean enabled(){return enabled;}
    public static void toggleEnabled(){enabled=!enabled;if(!enabled)stop();}
    public static int guestMode(){return mode;}
    public static void guestMode(int value){mode=Math.clamp(value,0,1);status("Режим второго окна применится при следующем открытии входа.");}
    public static boolean backgroundControl(){return backgroundControl;}
    public static void toggleBackground(){backgroundControl=!backgroundControl;reclaim();}
    public static boolean bridgeInventory(){return bridgeInventory;}
    public static void toggleBridgeInventory(){bridgeInventory=!bridgeInventory;RemoteBridge.revokeControl();}
    public static String reclaimKey(){return reclaim.getTranslatedKeyMessage().getString();}
    public static void reclaimKey(com.mojang.blaze3d.platform.InputConstants.Key key){reclaim.setKey(key);KeyMapping.resetMapping();}
    public static void openEntry(){if(!enabled)toggleEnabled();start();}
    public static void requestTunnel(){if(!enabled)toggleEnabled();generateTunnel();}
    public static void armControl(){
        if(RemoteBridge.active()){RemoteBridge.arm();return;}
        if(running&&sharedCamera&&guestId!=null){armedUntil=System.nanoTime()+10_000_000_000L;status("Закрой меню за 10 секунд. Второе окно получает движение и камеру на 2 минуты.");}
        else status("Нужен подключённый второе окно в режиме камеры основного окна.");
    }
    public static void showGuestInventory(){
        if(RemoteBridge.active()){RemoteBridge.showInventory();return;}
        var server=active;if(server!=null)server.execute(()->showInventory(server));
    }
    public static void reportStatus(){
        String state=RemoteBridge.active()?RemoteBridge.status():running&&active!=null?"Вход открыт; второе окно "+(guestId==null?"не подключён":"подключён"):"Вход закрыт. Войди в игровой мир и нажми «Открыть вход».";
        status(state+tunnelStatus());
    }
    public static String tunnelSummary(){return tunnelStatus().strip();}


    public static void register() {
        if (reclaim != null) return;
        try{
            var file=Minecraft.getInstance().gameDirectory.toPath().resolve("config/veylance/doublejoiner-tunnel.txt");
            var metadata=file.resolveSibling("doublejoiner-tunnel.json");
            if(java.nio.file.Files.isRegularFile(metadata)){
                var saved=com.google.gson.JsonParser.parseString(java.nio.file.Files.readString(metadata)).getAsJsonObject();
                if(saved.has("managed")&&saved.get("managed").getAsBoolean()){
                    boolean alive=saved.get("expiresAt").getAsLong()>System.currentTimeMillis()
                        &&ProcessHandle.of(saved.get("ownerPid").getAsLong()).map(ProcessHandle::isAlive).orElse(false);
                    if(alive)ADDRESS.text=saved.get("address").getAsString();
                }else if(java.nio.file.Files.isRegularFile(file))ADDRESS.text=java.nio.file.Files.readString(file).trim();
            }else if(java.nio.file.Files.isRegularFile(file))ADDRESS.text=java.nio.file.Files.readString(file).trim();
        }catch(Exception ignored){}
        reclaim = KeyMappingHelper.registerKeyMapping(new KeyMapping("DoubleJoiner: вернуть управление", 299, KeyMapping.Category.MISC));
        ServerTickEvents.END_SERVER_TICK.register(DoubleJoiner::serverTick);
        ClientLifecycleEvents.CLIENT_STOPPING.register(c -> { stop(); SensitiveTraceScrubber.scrubAll(); });
    }

    private static java.nio.file.Path pinggyRuntime(){
        String local=System.getenv("LOCALAPPDATA");
        return java.nio.file.Path.of(local==null?System.getProperty("user.home"):local,"VeylanceDev","pinggy");
    }
    public static void generateTunnel(){
        if(tunnel.active()||tunnelRequested){status("Туннель уже создаётся или работает."+tunnelStatus());return;}
        if(localAddress()==null)start();
        if(localAddress()==null&&!RemoteBridge.active())return;
        tunnelRequested=true;tunnelWaitUntil=System.nanoTime()+30_000_000_000L;
        ADDRESS.text="";tunnelFailed=false;
        status("Генерирую адрес Pinggy. Дождись сообщения о готовности.");
        updateTunnel();
    }
    private static String tunnelStatus(){
        if(tunnelRequested||tunnel.active()&&tunnelExpiresAt==0)return " Pinggy: создаётся адрес.";
        if(tunnel.active()&&tunnelExpiresAt!=0){long seconds=Math.max(0,(tunnelExpiresAt-System.currentTimeMillis()+999)/1000);return " Pinggy: осталось "+seconds/60+" мин "+seconds%60+" сек.";}
        return ADDRESS.text.isBlank()?" Pinggy: не запущен. Для друга нажми «Сгенерировать адрес туннеля».":" Pinggy: активного автотуннеля нет. Адрес в поле не подтверждает работающий туннель; копирование проверит его.";
    }
    public static void copyTunnelAddress(){
        long request=++tunnelCopyRequest;
        if(localAddress()==null){status("Локальный вход ещё не готов. Сначала открой вход и дождись готовности моста.");return;}
        if(tunnelRequested||tunnel.active()&&tunnelExpiresAt==0){status("Pinggy ещё создаёт адрес. Дождись сообщения о готовности.");return;}
        boolean managed=tunnel.active()&&!generatedTunnelAddress.isEmpty();
        if(managed&&tunnelExpiresAt<=System.currentTimeMillis()){status("Срок туннеля истёк. Создай новый адрес Pinggy.");return;}
        String field=ADDRESS.text;
        String candidate=managed?generatedTunnelAddress:field;
        if(candidate.isBlank()){status("Туннель не запущен. Нажми «Сгенерировать адрес туннеля».");return;}
        TunnelAddress endpoint;
        try{endpoint=TunnelAddress.parse(candidate);}catch(IllegalArgumentException e){status(e.getMessage());return;}
        long generation=tunnelGeneration;
        var client=Minecraft.getInstance();
        status("Проверяю DNS и внешний порт Pinggy перед копированием...");
        Thread.ofVirtual().name("DoubleJoiner-check-tunnel").start(()->{
            var result=endpoint.check();
            client.execute(()->{
                if(request!=tunnelCopyRequest)return;
                if(localAddress()==null||managed&&(!tunnel.active()||tunnelGeneration!=generation||tunnelExpiresAt<=System.currentTimeMillis())){
                    status("Туннель или локальный вход уже закрыт. Адрес не скопирован.");return;
                }
                if(!managed&&!ADDRESS.text.equals(field)){status("Поле адреса изменилось. Нажми копирование ещё раз.");return;}
                if(!result.reachable()){status(result.message());return;}
                ADDRESS.text=endpoint.address();copy(endpoint.address());
            });
        });
    }
    private static void updateTunnel(){
        if(!running&&!RemoteBridge.active()){
            if(tunnelRequested||tunnel.active())closeTunnel();
            return;
        }
        if(!tunnelRequested)return;
        String local=localAddress();
        if(local==null){
            if(System.nanoTime()>tunnelWaitUntil){tunnelRequested=false;status("Не удалось дождаться открытия локального порта. Туннель не создан.");}
            return;
        }
        tunnelRequested=false;
        int port=Integer.parseInt(local.substring(local.lastIndexOf(':')+1));
        var client=Minecraft.getInstance();
        tunnelGeneration=tunnel.start(port,event->client.execute(()->tunnelEvent(event)));
    }
    private static void tunnelEvent(PinggyTunnel.Event event){
        if(event.generation()!=tunnelGeneration)return;
        switch(event.type()){
            case "ready"->{
                generatedTunnelAddress=event.address();ADDRESS.text=event.address();tunnelExpiresAt=event.expiresAt();
                try{
                    var directory=Minecraft.getInstance().gameDirectory.toPath().resolve("config/veylance");
                    java.nio.file.Files.createDirectories(directory);
                    java.nio.file.Files.writeString(directory.resolve("doublejoiner-tunnel.txt"),event.address());
                    var saved=new com.google.gson.JsonObject();saved.addProperty("managed",true);saved.addProperty("address",event.address());
                    saved.addProperty("ownerPid",ProcessHandle.current().pid());saved.addProperty("expiresAt",event.expiresAt());
                    java.nio.file.Files.writeString(directory.resolve("doublejoiner-tunnel.json"),saved.toString());
                }catch(IOException e){System.getLogger("DoubleJoiner").log(System.Logger.Level.WARNING,"Cannot save generated tunnel address",e);}
                status("Адрес Pinggy готов на 1 час: "+event.address()+". Поле «Адрес туннеля» обновлено.");
            }
            case "error"->{tunnelFailed=true;clearGeneratedAddress();status("Не удалось создать туннель Pinggy: "+event.message());}
            case "stopped"->{
                clearGeneratedAddress();tunnelGeneration=0;
                if(!tunnelFailed)status(event.message().equals("expired")?"Час истёк: туннель закрыт, адрес очищен.":"Туннель Pinggy закрыт.");
            }
        }
    }
    private static void clearGeneratedAddress(){
        String address=generatedTunnelAddress;
        if(!address.isEmpty()){
            if(ADDRESS.text.equals(address)||sameTunnelHost(ADDRESS.text,address))ADDRESS.text="";
            try{
                var directory=Minecraft.getInstance().gameDirectory.toPath().resolve("config/veylance");
                var text=directory.resolve("doublejoiner-tunnel.txt");
                if(java.nio.file.Files.isRegularFile(text)&&java.nio.file.Files.readString(text).trim().equals(address))java.nio.file.Files.deleteIfExists(text);
                var metadata=directory.resolve("doublejoiner-tunnel.json");
                if(java.nio.file.Files.isRegularFile(metadata)){
                    var value=com.google.gson.JsonParser.parseString(java.nio.file.Files.readString(metadata)).getAsJsonObject();
                    if(value.has("address")&&value.get("address").getAsString().equals(address))java.nio.file.Files.deleteIfExists(metadata);
                }
            }catch(Exception ignored){}
        }
        generatedTunnelAddress="";tunnelExpiresAt=0;
    }
    private static boolean sameTunnelHost(String first,String second){
        try{return TunnelAddress.parse(first).host().equalsIgnoreCase(TunnelAddress.parse(second).host());}
        catch(IllegalArgumentException ignored){return false;}
    }
    private static void closeTunnel(){
        boolean closing=tunnelRequested||tunnelGeneration!=0||!generatedTunnelAddress.isEmpty();
        tunnelCopyRequest++;tunnelRequested=false;tunnelGeneration=0;tunnel.stop();clearGeneratedAddress();
        if(closing)status("Туннель Pinggy закрыт вместе с локальным входом. Старый внешний адрес больше не действует; для подключения создай новый.");
    }

    public static void start() {
        var c = Minecraft.getInstance();
        if (RemoteBridge.active()) { status("Локальный вход уже открыт."); return; }
        RemoteBridge.start(c, guestPort(), randomNickname(), true);
    }

    public static void copyLocalAddress() {
        String address=localAddress();
        if(address!=null){copyLocalWhenReady=false;copy(address);return;}
        if(RemoteBridge.active()){
            copyLocalWhenReady=true;
            status("Мост ещё запускается. Адрес будет скопирован после открытия порта.");
        }else status("Вход закрыт. Нажми «Открыть вход без лицензии» и дождись готовности моста.");
    }

    public static String localAddress() {
        if(RemoteBridge.ready())return "127.0.0.1:"+RemoteBridge.port();
        var server=active;
        return running&&server!=null&&server.isPublished()?"127.0.0.1:"+server.getPort():null;
    }


    public static void bind(ServerConnectionListener listener, InetAddress address, int port) throws IOException {
        var server = active;
        listener.startTcpServerListener(server != null && listener == server.getConnection()
                ? InetAddress.getByName("127.0.0.1") : address, port);
    }

    public static Component loginError(MinecraftServer server, NameAndId profile) {
        if (server != active) return null;
        if (!running || !GuestAccess.permits(ownerName, invited, profile.name(), profile.id(),sessionAnyName))
            return Component.literal(sessionAnyName?"DoubleJoiner: нужен офлайн-профиль с другим ником (3–16 символов).":"DoubleJoiner: используй ник приглашения от основного окна.");
        if (guestId != null || server.getPlayerList().getPlayers().stream().anyMatch(p->!p.getUUID().equals(ownerId)))
            return Component.literal("DoubleJoiner: второе окно уже подключён.");
        return null;
    }

    public static boolean isSharedGuest(UUID id) {
        return running && sharedCamera && id != null && id.equals(guestId);
    }

    public static void receiveInput(UUID id, Input input) {
        if (isSharedGuest(id) && id.equals(guestId) && System.nanoTime() < controlUntil) remoteInput = input;
    }

    public static boolean controlActive() { return RemoteBridge.controlling() || running && System.nanoTime() < controlUntil; }

    public static void receiveLook(UUID id, float yaw, float pitch) {
        if (isSharedGuest(id) && id.equals(guestId) && controlActive()
                && Float.isFinite(yaw) && Float.isFinite(pitch))
            remoteLook = new Look(yaw, Math.clamp(pitch, -90f, 90f));
    }

    private static void serverTick(MinecraftServer s) {
        if (s != active || !running) return;
        var owner = s.getPlayerList().getPlayer(ownerId);
        var guest = guestId==null?s.getPlayerList().getPlayers().stream()
            .filter(p->GuestAccess.permits(ownerName,invited,p.getGameProfile().name(),p.getUUID(),sessionAnyName)).findFirst().orElse(null)
            :s.getPlayerList().getPlayer(guestId);
        if (guest == null) {
            if (guestId != null) { guestId = null; reclaim(); guestWasControlling = false; inventoryView = null; inventoryGuest = null; }
            return;
        }
        if (!guest.getUUID().equals(guestId)) {
            guestId = guest.getUUID();
            resetInventoryProjection();
            reclaim();
            guest.sendSystemMessage(Component.literal("[DoubleJoiner] Подключено. "
                    + (sharedCamera ? "Камера основного окна; движение выдаёт основной клиент." : "Отдельный игрок.")));
        }
        if (owner == null || !owner.isAlive()) { reclaim(); return; }
        if (!sharedCamera) return;
        int frame = ++ticks;
        if (!guest.isSpectator()) guest.setGameMode(GameType.SPECTATOR);
        if (guest.level() != owner.level())
            guest.teleportTo(owner.level(), owner.getX(), owner.getY(), owner.getZ(), Set.of(), owner.getYRot(), owner.getXRot(), false);
        boolean controlling = controlActive();
        if (controlling != guestWasControlling) {
            if (controlling) {
                guestFlightSpeed = guest.getAbilities().getFlyingSpeed();

                guest.getAbilities().setFlyingSpeed(0);
                guest.setCamera(guest);
                guest.connection.teleport(owner.getX(), owner.getY(), owner.getZ(), owner.getYRot(), owner.getXRot());
            } else {
                guest.getAbilities().setFlyingSpeed(guestFlightSpeed);
                var scale = owner.getAttribute(Attributes.SCALE);
                if (scale != null) guest.connection.send(new ClientboundUpdateAttributesPacket(owner.getId(), List.of(scale)));
                guest.setCamera(owner);
            }
            guest.onUpdateAbilities();
            guestWasControlling = controlling;
        }
        if (!controlling && guest.getCamera() != owner) guest.setCamera(owner);
        if (controlling) {
            if (guest.getCamera() != guest) guest.setCamera(guest);


            var hiddenScale = new AttributeInstance(Attributes.SCALE, ignored -> {});
            hiddenScale.setBaseValue(0.0625);
            guest.connection.send(new ClientboundUpdateAttributesPacket(owner.getId(), List.of(hiddenScale)));
            if (frame % 2 == 0) {
                Look look = remoteLook;
                guest.connection.teleport(owner.getX(), owner.getY(), owner.getZ(),
                        look == null ? owner.getYRot() : look.yaw(), look == null ? owner.getXRot() : look.pitch());
            }
        }
        if (frame % 5 == 0) {
            projectInventory(owner,guest);
            var food = owner.getFoodData();
            guest.connection.send(new ClientboundSetHealthPacket(owner.getHealth(), food.getFoodLevel(), food.getSaturationLevel()));
            guest.sendSystemMessage(Component.literal("[DoubleJoiner] " + owner.getName().getString()
                    + " | HP " + (int)owner.getHealth() + " | " + (System.nanoTime() < controlUntil ? "движение: второе окно" : "движение: основной клиент")), true);
        }
        if (inventoryView != null && inventoryGuest == guest) {
            updateInventoryView(owner);
        }
    }

    private static void resetInventoryProjection() {
        projectedSlot=-1;
        java.util.Arrays.fill(projectedItems,null);
    }

    private static void projectInventory(ServerPlayer owner, ServerPlayer guest) {
        var inv=owner.getInventory();
        for (int i=0;i<projectedItems.length;i++) {
            int slot=i==36?Inventory.SLOT_OFFHAND:i;
            var stack=inv.getItem(slot);
            if (projectedItems[i]==null || !ItemStack.matches(projectedItems[i],stack)) {
                projectedItems[i]=stack.copy();
                guest.connection.send(inv.createInventoryUpdatePacket(slot));
            }
        }
        int selected=inv.getSelectedSlot();
        if (selected!=projectedSlot) {
            projectedSlot=selected;
            guest.connection.send(new ClientboundSetHeldSlotPacket(selected));
        }
    }

    private static void updateInventoryView(ServerPlayer owner) {
        var inv=owner.getInventory();
        for (int i=0;i<36;i++) {
            int slot=i<9?i+27:i-9;
            var stack=inv.getItem(i);
            if (!ItemStack.matches(inventoryView.getItem(slot),stack))
                inventoryView.setItem(slot,stack.copy());
        }
        if (!ItemStack.matches(inventoryView.getItem(36),owner.getMainHandItem()))
            inventoryView.setItem(36,owner.getMainHandItem().copy());
        if (!ItemStack.matches(inventoryView.getItem(37),owner.getOffhandItem()))
            inventoryView.setItem(37,owner.getOffhandItem().copy());
    }

    private static void showInventory(IntegratedServer server) {
        var owner = server.getPlayerList().getPlayer(ownerId);
        var guest = guestId == null ? null : server.getPlayerList().getPlayer(guestId);
        if (!running || !sharedCamera || owner == null || guest == null) return;
        inventoryView = new SimpleContainer(45);
        inventoryGuest = guest;
        updateInventoryView(owner);
        var view = inventoryView;
        guest.openMenu(new SimpleMenuProvider((id, inv, p) ->
                new ChestMenu(MenuType.GENERIC_9x5, id, inv, view, 5), Component.literal("Рюкзак основного окна • просмотр")));
    }

    public static void tick(Minecraft c) {
        if(autoOpen&&c.player!=null&&c.level!=null&&c.getConnection()!=null){autoOpen=false;enabled=true;start();}
        updateTunnel();
        while (reclaim.consumeClick()) reclaim();
        if (RemoteBridge.active()) {
            RemoteBridge.tick(c, backgroundControl, bridgeInventory);
            if(copyLocalWhenReady){
                if(localAddress()!=null)copyLocalAddress();
                else if(!RemoteBridge.active())copyLocalWhenReady=false;
            }
            return;
        }
        var server = active;
        if (server == null) return;
        if (c.getSingleplayerServer() != server || c.player == null || !server.isPublished()) { stop(); return; }
        if ((!backgroundControl && !c.isWindowActive()) || c.gui.screen() != null || c.gui.overlay() != null) {
            if (controlUntil != 0) reclaim();
            return;
        }
        long now = System.nanoTime();
        if (armedUntil != 0) {
            if (now < armedUntil && guestId != null) controlUntil = now + 120_000_000_000L;
            armedUntil = 0;
        }
        if (now >= controlUntil) remoteInput = Input.EMPTY;
        else {
            Look look = remoteLook;
            if (look != null) {
                c.player.setYRot(look.yaw());
                c.player.setXRot(look.pitch());
            }
        }
    }


    public static boolean applyInput(ClientInput target) {
        if (RemoteBridge.active()) return RemoteBridge.applyInput(target);
        if (System.nanoTime() >= controlUntil || active == null) return false;
        var c = Minecraft.getInstance();
        var physical = target.keyPresses;
        if ((!backgroundControl && !c.isWindowActive()) || c.gui.screen() != null || c.gui.overlay() != null || !physical.equals(Input.EMPTY)) {
            reclaim(); return false;
        }
        Input input = remoteInput;
        var access = (ClientInputAccessor)target;
        access.setKeyPresses(input);
        Vec2 move = new Vec2((input.left() ? 1 : 0) - (input.right() ? 1 : 0),
                (input.forward() ? 1 : 0) - (input.backward() ? 1 : 0));
        access.setMoveVector(move.lengthSquared() > 0 ? move.normalized() : Vec2.ZERO);
        return true;
    }

    public static void reclaim() { RemoteBridge.revokeControl(); controlUntil = 0; remoteInput = Input.EMPTY; remoteLook = null; armedUntil = 0; }

    public static void stop() {
        closeTunnel();
        copyLocalWhenReady=false;
        RemoteBridge.stop();
        running = false; reclaim();
        var server = active;
        if (server != null && !server.isStopped()) {
            server.executeBlocking(() -> {
                var guest=guestId==null?null:server.getPlayerList().getPlayer(guestId);
                if (guest!=null && sharedCamera) {
                    var inv=guest.getInventory();
                    for (int slot=0;slot<36;slot++) guest.connection.send(inv.createInventoryUpdatePacket(slot));
                    guest.connection.send(inv.createInventoryUpdatePacket(Inventory.SLOT_OFFHAND));
                    guest.connection.send(new ClientboundSetHeldSlotPacket(inv.getSelectedSlot()));
                }
                resetInventoryProjection();
                if (server.isPublished()) server.unpublishServer();
                server.setUsesAuthentication(oldAuthentication);
                
                server.setGuestCommandAccess(oldCommands);
            });
        }
        active = null; guestId = null; inventoryView = null; inventoryGuest = null; guestWasControlling = false;
    }

    private static void copy(String value) { Minecraft.getInstance().keyboardHandler.setClipboard(value); status("Скопировано в буфер обмена."); }
    public static void notice(String text){diagnostic=text;}
    private static void status(String text) {
        notice(text);
        var c = Minecraft.getInstance();
        c.gui.hud.getChat().addClientSystemMessage(Component.literal("[DoubleJoiner] " + text));
    }
}
