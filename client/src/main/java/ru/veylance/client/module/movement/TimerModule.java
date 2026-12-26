package ru.veylance.client.module.movement;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.SliderSetting;

import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;

public final class TimerModule extends ClientModule {
    private static final double coord233 = 50.0;
    private static final double coord234 = 120.0;
    private static final double coord235 = 25.0;
    private static final double coord236 = 0.8;
    private final ChoiceSetting modeSetting;
    private final SliderSetting speedSetting;
    private double coord237;
    private long stamp340;
    private boolean enabled377;

    public TimerModule() {
        super("timer", "Timer", ModuleCategory.MOVEMENT, "hud-boot", 0.0F, false);
        List list = List.of("Normal", "Grim");
        this.modeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", list, "Normal"));
        this.speedSetting = (SliderSetting)this.addSetting(new SliderSetting("speed", "Speed", 11, 50, 1, 20, "x", 10));
    }

    @Override
    protected void onEnable() {
        Object instance = this;
        ((TimerModule)instance).coord237 = 0.0;
        ((TimerModule)instance).stamp340 = 0L;
        ((TimerModule)instance).enabled377 = false;
        }

    public float compute184() {
        Object obj = this;
        if (((TimerModule)obj).isEnabled() && Minecraft.getInstance().player != null) {
            Object speedValue = ((TimerModule)obj).speedSetting.getValue();
            float f = ((Integer)speedValue).intValue() / 10.0F;
            Object modeValue = ((TimerModule)obj).modeSetting.getValue();
            if (!"Grim".equals(modeValue)) {
                return f;
            }

            long obj2 = System.nanoTime();
            if (Long.compare(((TimerModule)obj).stamp340, 0L) != 0) {
                double obj3 = calcScalar33();
                double d = ((TimerModule)obj).coord237;
                long l = ((TimerModule)obj).stamp340;
                double d2 = (obj2 - l) / 1000000.0;
                double d3 = d + d2;
                double d4 = Math.min(obj3, d3);
                ((TimerModule)obj).coord237 = d4;
            }

            label54: {
                ((TimerModule)obj).stamp340 = obj2;
                if (((TimerModule)obj).enabled377) {
                    double obj4 = ((TimerModule)obj).coord237;
                    int i = obj4 != 75.0 ? (!Double.isNaN(obj4) && !Double.isNaN(75.0) ? Double.compare(obj4, 75.0) : 1) : 0;
                    if (i < 0) {
                        ((TimerModule)obj).enabled377 = false;
                        break label54;
                    }
                }

                if (!((TimerModule)obj).enabled377) {
                    double obj5 = ((TimerModule)obj).coord237;
                    double d5 = calcScalar33() - 5.0;
                    int i2 = obj5 != d5 ? (!Double.isNaN(obj5) && !Double.isNaN(d5) ? Double.compare(obj5, d5) : -1) : 0;
                    if (i2 >= 0) {
                        ((TimerModule)obj).enabled377 = true;
                    }
                }
            }

            if (!((TimerModule)obj).enabled377) {
                f = 0.8F;
            }

            return f;
        } else {
            return 1.0F;
        }
        }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    public static void tickImpl(Object instance, Object obj) {
        Object modeValue = ((TimerModule)instance).modeSetting.getValue();
        if ("Grim".equals(modeValue)) {
            double obj2 = ((TimerModule)instance).coord237 - 50.0;
            ((TimerModule)instance).coord237 = obj2;
        }
    }

    public static double calcScalar33() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientPacketListener connection = minecraft.getConnection();
        PlayerInfo playerInfo;
        if (connection != null && minecraft.player != null) {
            UUID uuid = minecraft.player.getUUID();
            playerInfo = connection.getPlayerInfo(uuid);
        } else {
            playerInfo = null;
        }

        int obj;
        if (playerInfo == null) {
            obj = 0;
        } else {
            int latency = playerInfo.getLatency();
            obj = Math.max(0, latency);
        }

        double obj2 = obj * 0.8;
        double d = 120.0 + obj2 - 25.0;
        return Math.max(75.0, d);
    }
}
