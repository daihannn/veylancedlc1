package dev.veylance.misc.DoubleJoiner;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.veylance.mixin.DoubleJoinBossHudAccessor;
import dev.veylance.mixin.DoubleJoinTabHudAccessor;
import java.util.Comparator;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

final class RemoteHudSnapshot {
    private RemoteHudSnapshot(){}
    private static JsonArray text(Component c,int max) {
        var runs=new JsonArray();
        if (c==null) return runs;
        int[] left={max};
        c.visit((style,word)->{
            if(left[0]<=0 || runs.size()>=48)return Optional.of(Boolean.TRUE);
            if(word.isEmpty())return Optional.empty();
            int len=Math.min(left[0],word.codePointCount(0,word.length()));
            var run=new JsonObject(); run.addProperty("t",word.substring(0,word.offsetByCodePoints(0,len)));
            if(style.getColor()!=null)run.addProperty("c",style.getColor().getValue());
            int mask=(style.isBold()?1:0)|(style.isItalic()?2:0)|(style.isUnderlined()?4:0)|(style.isStrikethrough()?8:0);
            if(mask!=0)run.addProperty("s",mask);
            runs.add(run); left[0]-=len; return Optional.empty();
        },Style.EMPTY);
        return runs;
    }
    static JsonObject capture(Minecraft c) {
        var out=new JsonObject();
        var boss=new JsonArray();
        var events=((DoubleJoinBossHudAccessor)c.gui.hud.getBossOverlay()).veylance$bossEvents();
        for (var event : events.entrySet()){
            if(boss.size()>=8)break;
            var bar=new JsonObject();
            bar.addProperty("key",event.getKey().toString());
            var value=event.getValue();
            bar.add("title",text(value.getName(),160));
            float progress=value.getProgress();
            bar.addProperty("progress",Float.isFinite(progress)?Math.clamp(progress,0f,1f):0);
            bar.addProperty("color",value.getColor().ordinal());
            bar.addProperty("overlay",value.getOverlay().ordinal());
            boss.add(bar);
        }
        out.add("boss",boss);
        var scores=c.level.getScoreboard();
        var team=c.player.getTeam();
        var obj=team==null?null:team.getColor().map(color->scores.getDisplayObjective(color.displaySlot())).orElse(null);
        if(obj==null)obj=scores.getDisplayObjective(DisplaySlot.SIDEBAR);
        if(obj!=null){
            var sidebar=new JsonObject();
            sidebar.add("title",text(obj.getDisplayName(),160));
            var lines=new JsonArray();
            var format=obj.numberFormatOrDefault(StyledFormat.SIDEBAR_DEFAULT);
            for(var entry:scores.listPlayerScores(obj).stream()
                    .filter(s->!s.owner().startsWith(Scoreboard.HIDDEN_SCORE_PREFIX))
                    .sorted(Comparator.comparingInt(PlayerScoreEntry::value).reversed()
                            .thenComparing(PlayerScoreEntry::owner,String.CASE_INSENSITIVE_ORDER)).limit(15).toList()){
                var line=new JsonObject();
                line.add("label",text(PlayerTeam.formatNameForTeam(scores.getPlayersTeam(entry.owner()),entry.ownerName()),200));
                line.add("number",text(entry.formatValue(format),48));
                lines.add(line);
            }
            sidebar.add("lines",lines); out.add("sidebar",sidebar);
        }
        var tab=c.gui.hud.getTabList();
        var access=(DoubleJoinTabHudAccessor)tab;
        out.add("header",text(access.veylance$header(),768)); out.add("footer",text(access.veylance$footer(),768));
        var entries=new JsonArray();
        for(var info:c.getConnection().getListedOnlinePlayers().stream().sorted(DoubleJoinTabHudAccessor.veylance$order()).limit(80).toList()){
            var entry=new JsonObject();
            entry.add("name",text(tab.getNameForDisplay(info),160));
            entry.addProperty("latency",Math.clamp(info.getLatency(),-1,60000));
            entries.add(entry);
        }
        out.add("tab",entries);
        return out;
    }
}
