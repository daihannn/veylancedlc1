package dev.veylance.bridge;

import com.google.gson.JsonObject;
import java.nio.file.*;
import net.minestom.server.*;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.*;
import net.minestom.server.event.player.*;
import net.minestom.server.event.entity.EntityAttackEvent;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.*;
import net.kyori.adventure.text.Component;


public final class UpstreamQaServer {
    private static int attacks, breaks;
    public static void main(String[] args) throws Exception {
        var server=MinecraftServer.init(new Auth.Offline());
        var instance=MinecraftServer.getInstanceManager().createInstanceContainer();
        instance.setChunkSupplier(net.minestom.server.instance.LightingChunk::new);
        instance.setGenerator(unit -> unit.modifier().fillHeight(0,64,Block.STONE));
        instance.setTime(6000);
        var mob=new EntityCreature(EntityType.ZOMBIE);
        mob.setNoGravity(true); mob.setHasPhysics(false);
        mob.setCustomName(Component.text("Bridge mirror target")); mob.setCustomNameVisible(true);
        mob.setInstance(instance,new Pos(.5,64,3));
        var marker=new Entity(EntityType.ARMOR_STAND);
        marker.setNoGravity(true); marker.setCustomName(Component.text("UPSTREAM — separate server")); marker.setCustomNameVisible(true);
        marker.setInstance(instance,new Pos(4,64,4));
        MinecraftServer.getGlobalEventHandler()
            .addListener(AsyncPlayerConfigurationEvent.class,e -> { e.setSpawningInstance(instance); e.getPlayer().setRespawnPoint(new Pos(.5,64,.5)); })
            .addListener(PlayerSpawnEvent.class,e -> {
                var p=e.getPlayer(); p.setGameMode(GameMode.SURVIVAL);
                p.getInventory().setItemStack(0,ItemStack.of(Material.DIAMOND_SWORD));
                p.getInventory().setItemStack(1,ItemStack.of(Material.STONE,32));
                p.getInventory().setItemStack(9,ItemStack.of(Material.APPLE,8));
                instance.setBlock(3,64,3,Block.GOLD_BLOCK);
                instance.setBlock(2,64,2,Block.GLASS);
            })
            .addListener(EntityAttackEvent.class,e -> { attacks++; System.out.println("UPSTREAM_QA_ATTACK "+attacks); })
            .addListener(PlayerBlockBreakEvent.class,e -> breaks++)
            .addListener(PlayerTickEvent.class,e -> {
                var p=e.getPlayer(); var o=new JsonObject();
                o.addProperty("time",System.currentTimeMillis()); o.addProperty("x",p.getPosition().x()); o.addProperty("y",p.getPosition().y());
                o.addProperty("z",p.getPosition().z()); o.addProperty("yaw",p.getPosition().yaw()); o.addProperty("pitch",p.getPosition().pitch());
                o.addProperty("attacks",attacks); o.addProperty("breaks",breaks); o.addProperty("slot",p.getHeldSlot());
                try { Files.writeString(Path.of(args[0]),o.toString()); } catch(Exception error) { throw new RuntimeException(error); }
            });
        server.start("127.0.0.1",38476);
        System.out.println("UPSTREAM_QA_READY 127.0.0.1:38476");
    }
}
