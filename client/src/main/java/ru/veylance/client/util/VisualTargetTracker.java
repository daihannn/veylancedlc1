package ru.veylance.client.util;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

/** Independent per-widget retention; attack events are shared, cached selections are not. */
public final class VisualTargetTracker {
    public static final String HOVER="При наведении", HIT="После удара", BOTH="Наведение и удар", COMBAT="Боевая цель";
    public static final List<String> MODES=List.of(HOVER,HIT,BOTH,COMBAT);
    private static LivingEntity lastHit;
    private static long hitAt;
    private LivingEntity retained;
    private long seenAt;
    private String mode;
    private Object level;

    public static void onAttack(Player attacker,Entity entity) {
        Minecraft mc=Minecraft.getInstance();
        if(attacker==mc.player && entity instanceof Player player && valid(mc,player)) {
            lastHit=player;hitAt=System.nanoTime();
        }
    }
    public void clear() { retained=null;seenAt=0;mode=null;level=null; }
    public LivingEntity resolve(Minecraft mc,String source,int retainMillis,LivingEntity combat) {
        long now=System.nanoTime();
        if(level!=mc.level || !source.equals(mode)) { clear();level=mc.level;mode=source; }
        if(mc.level==null || mc.player==null) { clear();lastHit=null;hitAt=0;return null; }
        if(!valid(mc,lastHit)) { lastHit=null;hitAt=0; }
        LivingEntity candidate=null;
        long acquired=now;
        boolean hovering=HOVER.equals(source)||BOTH.equals(source);
        if(hovering && mc.gui.screen()==null && mc.hitResult instanceof EntityHitResult hit
            && hit.getEntity() instanceof Player player && valid(mc,player))candidate=player;
        long retention=Math.max(0,retainMillis)*1_000_000L;
        if(candidate==null && (HIT.equals(source)||BOTH.equals(source)) && lastHit!=null && now-hitAt<=retention) {
            candidate=lastHit;acquired=hitAt;
        }
        if(COMBAT.equals(source) && valid(mc,combat))candidate=combat;
        if(candidate!=null) { seenAt=retained==candidate?Math.max(seenAt,acquired):acquired;retained=candidate; }
        if(!valid(mc,retained) || now-seenAt>retention)retained=null;
        return retained;
    }
    private static boolean valid(Minecraft mc,LivingEntity entity) {
        return entity!=null && entity!=mc.player && entity.level()==mc.level && entity.isAlive() && !entity.isRemoved();
    }
}
