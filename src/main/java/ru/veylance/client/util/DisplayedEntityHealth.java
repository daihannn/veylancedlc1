package ru.veylance.client.util;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.Scoreboard;

public final class DisplayedEntityHealth {
    private DisplayedEntityHealth() {
    }

    public static int scoreboardHealth(LivingEntity entity) {
        if (entity instanceof Player player) {
            Scoreboard scoreboard = player.level().getScoreboard();
            Objective displayObjective = scoreboard.getDisplayObjective(DisplaySlot.BELOW_NAME);
            if (displayObjective == null) {
                return -1;
            }

            ReadOnlyScoreInfo playerScoreInfo = scoreboard.getPlayerScoreInfo(player, displayObjective);
            return playerScoreInfo == null ? -1 : playerScoreInfo.value();
        } else {
            return -1;
        }
    }

    public static float health(LivingEntity entity) {
        int obj = scoreboardHealth(entity);
        return obj >= 0 ? obj : Math.max(0.0F, entity.getHealth());
    }

    public static float absorption(LivingEntity entity) {
        return scoreboardHealth(entity) >= 0 ? 0.0F : Math.max(0.0F, entity.getAbsorptionAmount());
    }

    public static float maxHealth(LivingEntity entity) {
        int obj = scoreboardHealth(entity);
        float f = Math.max(1.0F, entity.getMaxHealth());
        return obj >= 0 ? Math.max(f, obj) : f;
    }
}
