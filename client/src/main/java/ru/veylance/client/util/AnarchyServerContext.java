package ru.veylance.client.util;
import ru.veylance.client.api.BackgroundClientManager;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

public final class AnarchyServerContext {
    private static final Object ANARCHY_PATTERN;

    private AnarchyServerContext() {
    }

    public static boolean isFuntime() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientPacketListener connection = minecraft.getConnection();
        if (minecraft.player != null && connection != null) {
            ServerData serverData = connection.getServerData();
            String str;
            if (serverData == null) {
                str = "";
            } else {
                String ip = serverData.ip;
                Locale root = Locale.ROOT;
                str = ip.toLowerCase(root);
            }

            String obj = connection.serverBrand();
            String str2;
            if (obj == null) {
                str2 = "";
            } else {
                String obj2 = connection.serverBrand();
                Locale root2 = Locale.ROOT;
                str2 = obj2.toLowerCase(root2);
            }

            return str.contains("funtime") || str2.contains("funtime");
        } else {
            return false;
        }
        }

    public static int anarchy() {
        return anarchyImpl();
    }

    public static int anarchyImpl() {
        int obj = calcNum28();
        if (obj < 0) {
            obj = BackgroundClientManager.calcNum69();
        }

        return obj;
    }

    public static int calcNum28() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return -1;
        }

        Scoreboard scoreboard = level.getScoreboard();
        DisplaySlot sidebar = DisplaySlot.SIDEBAR;
        Objective displayObjective = scoreboard.getDisplayObjective(sidebar);
        if (displayObjective == null) {
            return -1;
        }

        int obj = calcNum127(displayObjective.getDisplayName().getString());
        if (obj >= 0) {
            return obj;
        }

        for (Object obj2 : scoreboard.listPlayerScores(displayObjective)) {
            PlayerScoreEntry obj3 = (PlayerScoreEntry)obj2;
            String str = obj3.owner();
            PlayerTeam playersTeam = scoreboard.getPlayersTeam(str);
            Component component = obj3.ownerName();
            int i = calcNum127(PlayerTeam.formatNameForTeam(playersTeam, component).getString());
            if (i >= 0) {
                return i;
            }
        }

        return -1;
    }

    public static int calcNum127(Object obj) {
        if (obj != null && !((String)obj).isBlank()) {
            Object anarchyPattern = ANARCHY_PATTERN;
            Object obj2 = BackgroundClientManager.resolveObject100(obj);
            Matcher matcher2 = ((Pattern)anarchyPattern).matcher((CharSequence)obj2);
            boolean flag = matcher2.find();
            int i;
            if (flag) {
                i = Integer.parseInt(matcher2.group(1));
            } else {
                i = -1;
            }

            return i;
        } else {
            return -1;
        }

    }

    static {
        Pattern anarchyPattern = Pattern.compile("(?iu)(?:анархия|anarchy)\\s*[-#№:]?\\s*(\\d{1,5})");
        ANARCHY_PATTERN = anarchyPattern;
    }
}
