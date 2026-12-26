package dev.veylance.bridge;

import com.google.gson.*;
import java.util.*;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.minestom.server.entity.GameMode;
import net.minestom.server.entity.Player;
import net.minestom.server.network.packet.server.play.*;
import net.minestom.server.scoreboard.Sidebar;

final class RemoteHud {
    private final Map<String,UUID> bossIds=new HashMap<>();
    private final Map<String,JsonObject> bossValues=new HashMap<>();
    private final List<UUID> tab=new ArrayList<>();
    private final List<Component> labels=new ArrayList<>(), numbers=new ArrayList<>();
    private Sidebar sidebar;
    private JsonArray oldTab;
    private Component oldHeader=Component.empty(),oldFooter=Component.empty();

    private static JsonArray array(JsonObject data,String key){
        return data.has(key) && data.get(key).isJsonArray()?data.getAsJsonArray(key):new JsonArray();
    }
    private static Component text(JsonObject data,String key,int limit){
        var result=Component.text();
        int remaining=limit,runs=0;
        for(var element:array(data,key)){
            if(remaining<=0 || ++runs>48)break;
            if(!element.isJsonObject())continue;
            var run=element.getAsJsonObject();
            String value=run.get("t").getAsString();
            int len=Math.min(remaining,value.codePointCount(0,value.length()));
            var piece=Component.text(value.substring(0,value.offsetByCodePoints(0,len)));
            if(run.has("c"))piece=piece.color(TextColor.color(run.get("c").getAsInt()&0xffffff));
            int style=run.has("s")?run.get("s").getAsInt():0;
            if((style&1)!=0)piece=piece.decorate(TextDecoration.BOLD);
            if((style&2)!=0)piece=piece.decorate(TextDecoration.ITALIC);
            if((style&4)!=0)piece=piece.decorate(TextDecoration.UNDERLINED);
            if((style&8)!=0)piece=piece.decorate(TextDecoration.STRIKETHROUGH);
            result.append(piece); remaining-=len;
        }
        return result.build().compact();
    }
    static void guestDisplay(Player player,GameMode visualMode) {
        var entry=new PlayerInfoUpdatePacket.Entry(player.getUuid(),"",List.of(),false,0,visualMode,null,null,0,true);
        player.sendPacket(new PlayerInfoUpdatePacket(EnumSet.of(
                PlayerInfoUpdatePacket.Action.UPDATE_GAME_MODE,PlayerInfoUpdatePacket.Action.UPDATE_LISTED),entry));
    }
    void apply(Player p,JsonObject data){
        var posted=new HashSet<String>();
        for(var element:array(data,"boss")){
            if(posted.size()>=8)break;
            var bar=element.getAsJsonObject(); String key=bar.get("key").getAsString();
            if(key.length()>40 || !posted.add(key))continue;
            var id=bossIds.computeIfAbsent(key,unused->UUID.randomUUID());
            if(bar.equals(bossValues.put(key,bar)))continue;
            var colors=BossBar.Color.values();var overlays=BossBar.Overlay.values();
            float progress=bar.get("progress").getAsFloat();
            p.sendPacket(new BossBarPacket(id,new BossBarPacket.AddAction(text(bar,"title",160),
                    Float.isFinite(progress)?Math.clamp(progress,0f,1f):0f,
                    colors[Math.clamp(bar.get("color").getAsInt(),0,colors.length-1)],
                    overlays[Math.clamp(bar.get("overlay").getAsInt(),0,overlays.length-1)],(byte)0)));
        }
        for(var key:new ArrayList<>(bossIds.keySet()))if(!posted.contains(key)){
            p.sendPacket(new BossBarPacket(bossIds.remove(key),new BossBarPacket.RemoveAction()));
            bossValues.remove(key);
        }
        if(data.has("sidebar")){
            var score=data.getAsJsonObject("sidebar");var title=text(score,"title",160);
            if(sidebar==null){sidebar=new Sidebar(title);sidebar.addViewer(p);}
            if(!title.equals(sidebar.getTitle()))sidebar.setTitle(title);
            int i=0;
            for(var element:array(score,"lines")){
                if(i>=15)break;
                var line=element.getAsJsonObject();var label=text(line,"label",200);var number=text(line,"number",48);
                var fmt=number.equals(Component.empty())?Sidebar.NumberFormat.blank():Sidebar.NumberFormat.fixed(number);
                String id="dj"+i;
                if(i==labels.size()){
                    labels.add(label);numbers.add(number);
                    sidebar.createLine(new Sidebar.ScoreboardLine(id,label,15-i,fmt));
                }else{
                    if(!label.equals(labels.set(i,label)))sidebar.updateLineContent(id,label);
                    if(!number.equals(numbers.set(i,number)))sidebar.updateLineNumberFormat(id,fmt);
                }
                i++;
            }
            while(labels.size()>i){int tail=labels.size()-1;sidebar.removeLine("dj"+tail);labels.remove(tail);numbers.remove(tail);}
        }else removeSidebar(p);
        var head=text(data,"header",768);var foot=text(data,"footer",768);
        if(!head.equals(oldHeader)||!foot.equals(oldFooter)){
            p.sendPacket(new PlayerListHeaderAndFooterPacket(head,foot));oldHeader=head;oldFooter=foot;
        }
        var entries=array(data,"tab");
        if(!entries.equals(oldTab)){
            int count=Math.min(entries.size(),80);
            if(tab.size()>count){
                p.sendPacket(new PlayerInfoRemovePacket(List.copyOf(tab.subList(count,tab.size()))));
                tab.subList(count,tab.size()).clear();
            }
            var packet=new ArrayList<PlayerInfoUpdatePacket.Entry>();
            for(int i=0;i<count;i++){
                if(i==tab.size())tab.add(UUID.randomUUID());
                var entry=entries.get(i).getAsJsonObject();
                packet.add(new PlayerInfoUpdatePacket.Entry(tab.get(i),"WatchRow"+String.format(Locale.ROOT,"%02d",i),
                        List.of(),true,Math.clamp(entry.get("latency").getAsInt(),-1,60000),GameMode.SURVIVAL,text(entry,"name",160),
                        null,80-i,false));
            }
            if(!packet.isEmpty())p.sendPacket(new PlayerInfoUpdatePacket(EnumSet.of(
                    PlayerInfoUpdatePacket.Action.ADD_PLAYER,PlayerInfoUpdatePacket.Action.UPDATE_LISTED,
                    PlayerInfoUpdatePacket.Action.UPDATE_LATENCY,PlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME,
                    PlayerInfoUpdatePacket.Action.UPDATE_LIST_ORDER,PlayerInfoUpdatePacket.Action.UPDATE_HAT),packet));
            oldTab=entries;
        }
    }
    private void removeSidebar(Player p){
        if(sidebar!=null && p!=null)sidebar.removeViewer(p);
        sidebar=null;labels.clear();numbers.clear();
    }
    void clear(Player p){
        if(p!=null){
            for(var id:bossIds.values())p.sendPacket(new BossBarPacket(id,new BossBarPacket.RemoveAction()));
            if(!tab.isEmpty())p.sendPacket(new PlayerInfoRemovePacket(List.copyOf(tab)));
            p.sendPacket(new PlayerListHeaderAndFooterPacket(Component.empty(),Component.empty()));
        }
        removeSidebar(p);bossIds.clear();bossValues.clear();tab.clear();oldTab=null;
        oldHeader=Component.empty();oldFooter=Component.empty();
    }
}
