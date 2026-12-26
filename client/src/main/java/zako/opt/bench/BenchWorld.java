package zako.opt.bench;

import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.LevelSettings.DifficultySettings;

public final class BenchWorld {
    public static final boolean LEGACY_SNBT = false;

    public static LevelSettings settings(String name) {
        return new LevelSettings(name, GameType.CREATIVE, new DifficultySettings(Difficulty.EASY, false, false), true, WorldDataConfiguration.DEFAULT);
    }

    public static void leave(Minecraft mc) {
        mc.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE);
    }

    @Generated
    private BenchWorld() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
