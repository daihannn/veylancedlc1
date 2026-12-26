package ru.veylance.client.module.movement;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.level.block.WebBlock;
import ru.veylance.mixin.ClientLevelAccessor;

public final class NoWebModule extends ClientModule {
    private final ChoiceSetting modeSetting;
    private final MutableBlockPos mutableBlockPos1;
    private boolean enabled366;

    public NoWebModule() {
        super("noweb", "NoWeb", ModuleCategory.MOVEMENT, "hud-boot", 0.0F, false);
        List list = List.of("ReallyWorld", "Vanilla");
        this.modeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", list, "ReallyWorld"));
        this.mutableBlockPos1 = new MutableBlockPos();
    }

    public static NoWebModule active() {
        return (NoWebModule)activeImpl();
    }

    public void process250(BlockPos pos) {
        execStep768(this, pos);
    }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    public static Object activeImpl() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        NoWebModule noWebModule;
        if (instance == null) {
            noWebModule = null;
        } else {
            ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
            Class<NoWebModule> clazz = NoWebModule.class;
            noWebModule = (NoWebModule)instance2.getByClass(clazz);
        }

        return noWebModule != null && noWebModule.isEnabled() && !ModuleSuspension.isSuspended() ? noWebModule : null;
    }

    public static void onDisableImpl(Object instance) {
        ((NoWebModule)instance).enabled366 = false;
    }

    public static void tickImpl(Object instance, Object obj) {
        LocalPlayer player = ((Minecraft)obj).player;
        if (player != null && ((Minecraft)obj).level != null) {
            if (!evalCheck172(instance)) {
                ((NoWebModule)instance).enabled366 = false;
            } else {
                boolean down = ((Minecraft)obj).options.keyJump.isDown();
                if (down || ((NoWebModule)instance).enabled366) {
                    if (evalCheck220(instance, obj, player, 2.0)) {
                        if (down) {
                            if (player.isSprinting()) {
                                player.setSprinting(false);
                                ((NoWebModule)instance).enabled366 = true;
                            }
                        } else if (player.onGround() && ((NoWebModule)instance).enabled366) {
                            player.setSprinting(true);
                            ((NoWebModule)instance).enabled366 = false;
                        }
                    } else if (((NoWebModule)instance).enabled366 && player.onGround()) {
                        ((NoWebModule)instance).enabled366 = false;
                    }
                }
            }
        }
    }

    public static void execStep768(Object obj, Object obj2) {
        Object obj3 = obj2;
        if (evalCheck172(obj)) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player != null && minecraft.level != null && minecraft.getConnection() != null) {
                try (BlockStatePredictionHandler blockStatePredictionHandler = ((ClientLevelAccessor)minecraft.level).veylance$predictions().startPredicting()) {
                    ClientPacketListener connection = minecraft.getConnection();
                    Action stopDestroyBlock = Action.STOP_DESTROY_BLOCK;
                    BlockPos pos = ((BlockPos)obj3).immutable();
                    Direction up = Direction.UP;
                    int i = blockStatePredictionHandler.currentSequence();
                    ServerboundPlayerActionPacket serverboundPlayerActionPacket = new ServerboundPlayerActionPacket(stopDestroyBlock, pos, up, i);
                    connection.send(serverboundPlayerActionPacket);
                }

                return;
            }
        }


    }

    public static boolean evalCheck172(Object obj) {
        Object modeValue = ((NoWebModule)obj).modeSetting.getValue();
        return "ReallyWorld".equals(modeValue);
    }

    public static boolean evalCheck220(Object obj, Object obj2, Object obj3, double d) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        double d2 = d;
        int blockX = ((LocalPlayer)obj3).getBlockX();
        int blockY = ((LocalPlayer)obj3).getBlockY();
        int blockZ = ((LocalPlayer)obj3).getBlockZ();

        for (int i = -2; i <= 2; i++) {
            for (int i2 = -2; i2 <= 2; i2++) {
                for (int i3 = -2; i3 <= 2; i3++) {
                    MutableBlockPos obj7 = ((NoWebModule)obj4).mutableBlockPos1;
                    int i4 = blockX + i;
                    int i5 = blockY + i2;
                    int i6 = blockZ + i3;
                    obj7.set(i4, i5, i6);
                    ClientLevel level = ((Minecraft)obj5).level;
                    MutableBlockPos mutableBlockPos = ((NoWebModule)obj4).mutableBlockPos1;
                    boolean flag = level.getBlockState(mutableBlockPos).getBlock() instanceof WebBlock;
                    if (flag) {
                        double x = ((LocalPlayer)obj6).getX();
                        double d3 = blockX + i + 0.5;
                        double d4 = x - d3;
                        double y = ((LocalPlayer)obj6).getY();
                        double d5 = blockY + i2 + 0.5;
                        double d6 = y - d5;
                        double z = ((LocalPlayer)obj6).getZ();
                        double d7 = blockZ + i3 + 0.5;
                        double d8 = z - d7;
                        double d9 = d4 * d4;
                        double d10 = d6 * d6;
                        double d11 = d9 + d10;
                        double d12 = d8 * d8;
                        double d13 = d11 + d12;
                        double d14 = d2 * d2;
                        int i7 = d13 != d14 ? (!Double.isNaN(d13) && !Double.isNaN(d14) ? Double.compare(d13, d14) : 1) : 0;
                        if (i7 <= 0) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }
}
