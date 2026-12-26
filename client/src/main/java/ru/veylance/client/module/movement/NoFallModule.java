package ru.veylance.client.module.movement;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.ClientRuntimeAdapters;
import ru.veylance.client.module.combat.killaura.InteractionRotationState;
import ru.veylance.client.module.ModuleCategory;

import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.StatusOnly;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.phys.AABB;
import ru.veylance.mixin.LocalPlayerAccessor2;
import ru.veylance.client.util.Exceptions;

public final class NoFallModule extends ClientModule {
    private static final long stamp335 = 300000000L;
    private static final double coord219 = 0.05;
    private static final double coord220 = 0.25;
    private static final double coord221 = 5.5;
    private static final int count958 = 12;
    private static final int count959 = 2;
    private static final int count960 = 4;
    private final ChoiceSetting modeSetting;
    private Object state488;
    private Object state489;
    private boolean enabled358;
    private boolean enabled359;
    private boolean enabled360;
    private int count961;
    private boolean enabled361;
    private long stamp336;
    private double coord222;
    private int count962;
    private boolean enabled362;
    private boolean enabled363;
    private int count963;
    private boolean enabled364;
    private int count964;
    private boolean enabled365;

    public NoFallModule() {
        super("nofall", "NoFall", ModuleCategory.MOVEMENT, "hud-boot", 0.0F, false);
        List list = List.of("Default", "Litka");
        this.modeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", list, "Default"));
        this.count962 = -1;
    }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    public void reset() {
        resetImpl(this);
    }

    public void process247() {
        Object obj = this;
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (((NoFallModule)obj).isEnabled() && player != null && minecraft.level != null && minecraft.getConnection() != null) {
            String obj2;
            label73: {
                Object modeValue = ((NoFallModule)obj).modeSetting.getValue();
                obj2 = (String)modeValue;
                if (((NoFallModule)obj).state488 == player) {
                    Object obj3 = ((NoFallModule)obj).state489;
                    if (obj2.equals(obj3)) {
                        break label73;
                    }
                }

                resetImpl(obj);
            }

            ((NoFallModule)obj).state488 = player;
            ((NoFallModule)obj).state489 = obj2;
            if (evalCheck204(obj)) {
                ((NoFallModule)obj).enabled364 = false;
                int i = ((NoFallModule)obj).count962;
                label60:
                if (i >= 0) {
                    label58: {
                        if (((NoFallModule)obj).enabled362) {
                            if (((NoFallModule)obj).enabled363) {
                                break label58;
                            }

                            int obj4 = ((NoFallModule)obj).count963 + 1;
                            ((NoFallModule)obj).count963 = obj4;
                            if (obj4 > 2) {
                                break label58;
                            }
                        }

                        int obj5 = ((NoFallModule)obj).count962 + 1;
                        ((NoFallModule)obj).count962 = obj5;
                        if (obj5 > 12) {
                            execStep709(obj);
                        }
                        break label60;
                    }

                    ((NoFallModule)obj).enabled364 = true;
                    execStep709(obj);
                }

                double fallDistance = player.fallDistance;
                ((NoFallModule)obj).coord222 = fallDistance;
            } else {
                double fallDistance2 = player.fallDistance;
                int i2 = fallDistance2 != 3.0 ? (!Double.isNaN(fallDistance2) && !Double.isNaN(3.0) ? Double.compare(fallDistance2, 3.0) : -1) : 0;
                boolean flag = i2 > 0;
                ((NoFallModule)obj).enabled358 = flag;
                int i3 = ((NoFallModule)obj).count961;
                boolean flag2 = i3 == 2;
                ((NoFallModule)obj).enabled361 = flag2;
                if (((NoFallModule)obj).count961 > 0) {
                    int obj6 = ((NoFallModule)obj).count961 - 1;
                    ((NoFallModule)obj).count961 = obj6;
                }

                if (((NoFallModule)obj).enabled359) {
                    long obj7 = System.nanoTime();
                    long l = ((NoFallModule)obj).stamp336;
                    if (Long.compare(obj7 - l, 300000000L) > 0) {
                        ((NoFallModule)obj).enabled359 = false;
                        ((NoFallModule)obj).count961 = 0;
                        ((NoFallModule)obj).enabled361 = false;
                    }
                }
            }
        } else {
            resetImpl(obj);
        }
        }

    public Input resolveInput3(LocalPlayer var1_arg, Input var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        if (((NoFallModule)obj).isEnabled() && ((NoFallModule)obj).state488 == obj2) {
            boolean obj4 = evalCheck204(obj);
            boolean flag;
            boolean flag2;
            if (obj4) {
                if (!((Input)obj3).jump() && !((NoFallModule)obj).enabled364) {
                    flag = false;
                    flag2 = false;
                } else {
                    flag = true;
                    flag2 = true;
                }
            } else {
                int obj5 = ((NoFallModule)obj).count961;
                if (obj5 == 1 || !((NoFallModule)obj).enabled359 && ((NoFallModule)obj).count961 != 2 && ((Input)obj3).jump()) {
                    flag = true;
                    flag2 = true;
                } else {
                    flag = false;
                    flag2 = false;
                }
            }

            boolean obj6 = ((Input)obj3).jump();
            if (flag2 == obj6) {
                return (Input)(obj3);
            }

            boolean obj7 = ((Input)obj3).forward();
            boolean flag3 = ((Input)obj3).backward();
            boolean flag4 = ((Input)obj3).left();
            boolean flag5 = ((Input)obj3).right();
            boolean flag6 = ((Input)obj3).shift();
            boolean flag7 = ((Input)obj3).sprint();
            return (Input)(new Input(obj7, flag3, flag4, flag5, flag, flag6, flag7));
        } else {
            return (Input)(obj3);
        }
        }

    public boolean isValid14(Packet packet) {
        return runStep274(this, packet);
    }

    public void process249(ClientboundPlayerPositionPacket var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (((NoFallModule)obj).isEnabled()) {
            Object obj3 = ((NoFallModule)obj).state488;
            LocalPlayer player = Minecraft.getInstance().player;
            if (obj3 == player) {
                if (evalCheck204(obj)) {
                    if (((NoFallModule)obj).count962 >= 0) {
                        ((NoFallModule)obj).enabled362 = true;
                        ((NoFallModule)obj).enabled363 = false;
                    }

                    return;
                }

                if (((NoFallModule)obj).enabled359) {
                    ((NoFallModule)obj).count961 = 2;
                    ((NoFallModule)obj).enabled359 = false;
                }

                return;
            }
        }
        }

    public void process248(ClientboundSetEntityMotionPacket var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (((NoFallModule)obj).isEnabled() && evalCheck204(obj) && ((NoFallModule)obj).enabled362 && ((NoFallModule)obj).state488 != null) {
            int obj3 = ((ClientboundSetEntityMotionPacket)obj2).id();
            int id = ((LocalPlayer)((NoFallModule)obj).state488).getId();
            if (obj3 == id) {
                ((NoFallModule)obj).enabled363 = true;
            }
        }
        }

    public boolean isValid15(LocalPlayer var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (!((NoFallModule)obj).isEnabled()) {
            return false;
        }

        if (!evalCheck204(obj)) {
            return false;
        }

        Object obj3 = ((NoFallModule)obj).state488;
        if (obj2 != obj3) {
            return false;
        }

        if (((NoFallModule)obj).count962 >= 0) {
            return true;
        }

        if (!evalCheck166(obj, obj2)) {
            return false;
        }

        ((LocalPlayerAccessor2)obj2).veylance$sendSprintingIfNeeded();
        if (evalCheck266(obj2)) {
            double obj4 = ((LocalPlayer)obj2).getY() + 0.25;
            Object obj5 = InteractionRotationState.resolveObject372(obj2, obj4);
            ClientRuntimeAdapters.execStep445(obj2, obj5);
        } else {
            boolean horizontalCollision = ((LocalPlayer)obj2).horizontalCollision;
            StatusOnly statusOnly = new StatusOnly(true, horizontalCollision);
            ClientRuntimeAdapters.execStep445(obj2, statusOnly);
            ClientPacketListener connection = ((LocalPlayer)obj2).connection;
            ServerboundClientTickEndPacket instance = ServerboundClientTickEndPacket.INSTANCE;
            connection.send(instance);
            double y = ((LocalPlayer)obj2).getY();
            Object obj6 = InteractionRotationState.resolveObject372(obj2, y);
            ClientRuntimeAdapters.execStep445(obj2, obj6);
            int i = ((NoFallModule)obj).count964 + 1;
            int i2 = Math.min(4, i);
            ((NoFallModule)obj).count964 = i2;
        }

        ((NoFallModule)obj).count962 = 0;
        ((NoFallModule)obj).enabled362 = false;
        ((NoFallModule)obj).enabled363 = false;
        ((NoFallModule)obj).count963 = 0;
        return true;
        }

    public float compute177() {
        Object obj = this;
        return ((NoFallModule)obj).isEnabled() && ((NoFallModule)obj).enabled361 ? 0.5F : 1.0F;
        }

    public static void onDisableImpl(Object instance) {
        resetImpl(instance);
    }

    public static void resetImpl(Object obj) {
        ((NoFallModule)obj).state488 = null;
        ((NoFallModule)obj).state489 = null;
        ((NoFallModule)obj).enabled361 = false;
        ((NoFallModule)obj).enabled360 = false;
        ((NoFallModule)obj).enabled359 = false;
        ((NoFallModule)obj).enabled358 = false;
        ((NoFallModule)obj).count961 = 0;
        ((NoFallModule)obj).stamp336 = 0L;
        execStep709(obj);
        ((NoFallModule)obj).coord222 = 0.0;
        ((NoFallModule)obj).enabled364 = false;
        ((NoFallModule)obj).count964 = 0;
        ((NoFallModule)obj).enabled365 = false;
    }

    public static void tickImpl(Object instance, Object obj) {
        if (((Minecraft)obj).player != null && ((Minecraft)obj).level != null) {
            Object obj2 = ((NoFallModule)instance).state488;
            LocalPlayer player = ((Minecraft)obj).player;
            if (obj2 == player) {
                return;
            }
        }

        resetImpl(instance);
    }

    public static boolean runStep274(Object obj, Object obj2) {
        Object obj3 = obj;
        if (!((NoFallModule)obj).isEnabled()) {
            return false;
        }

        if (!evalCheck204(obj)) {
            if (!((NoFallModule)obj).enabled360 && !((NoFallModule)obj).enabled359 && ((NoFallModule)obj).enabled358 && ((NoFallModule)obj).count961 == 0) {
                boolean obj8 = obj2 instanceof ServerboundMovePlayerPacket;
                if (obj8 && ((ServerboundMovePlayerPacket)obj2).isOnGround()) {
                    Minecraft minecraft = Minecraft.getInstance();
                    if (minecraft.isSameThread() && ((NoFallModule)obj).state488 != null) {
                        Object obj9 = ((NoFallModule)obj).state488;
                        LocalPlayer player = minecraft.player;
                        if (obj9 == player && ((LocalPlayer)((NoFallModule)obj).state488).connection != null) {
                            ((NoFallModule)obj).enabled360 = true;

                            try {
                                ClientPacketListener connection = ((LocalPlayer)((NoFallModule)obj3).state488).connection;
                                StatusOnly statusOnly = new StatusOnly(true, false);
                                connection.send(statusOnly);
                            } catch (Throwable failure) {
                                ((NoFallModule)obj).enabled360 = false;
                                throw Exceptions.rethrow(failure);
                            }

                            ((NoFallModule)obj).enabled360 = false;
                            long l = System.nanoTime();
                            ((NoFallModule)obj).stamp336 = l;
                            ((NoFallModule)obj).enabled359 = true;
                            return false;
                        }
                    }

                    return false;
                }
            }

            return false;
        } else {
            boolean obj4 = obj2 instanceof ServerboundMovePlayerPacket;
            if (obj4) {
                ((NoFallModule)obj).enabled365 = true;
                return false;
            }

            boolean obj5 = obj2 instanceof ServerboundClientTickEndPacket;
            if (!obj5) {
                return false;
            }

            boolean obj6;
            boolean flag;
            if (!((NoFallModule)obj).enabled365 && ((NoFallModule)obj).count964 > 0) {
                obj6 = true;
                flag = true;
            } else {
                obj6 = false;
                flag = false;
            }

            if (flag) {
                int obj7 = ((NoFallModule)obj).count964 - 1;
                ((NoFallModule)obj).count964 = obj7;
            }

            ((NoFallModule)obj).enabled365 = false;
            return obj6;
        }


    }

    public static boolean evalCheck166(Object obj, Object obj2) {
        if (((LocalPlayer)obj2).onGround()
            && !((LocalPlayer)obj2).isPassenger()
            && !((LocalPlayer)obj2).isFallFlying()
            && !((LocalPlayer)obj2).isInWater()
            && !((LocalPlayer)obj2).isInLava()
            && !((LocalPlayer)obj2).getAbilities().flying
            && !((LocalPlayer)obj2).getAbilities().invulnerable) {
            Holder safeFallDistance = Attributes.SAFE_FALL_DISTANCE;
            double attributeValue = ((LocalPlayer)obj2).getAttributeValue(safeFallDistance);
            double d = ((NoFallModule)obj).coord222;
            int i = d != attributeValue ? (!Double.isNaN(d) && !Double.isNaN(attributeValue) ? Double.compare(d, attributeValue) : -1) : 0;
            if (i <= 0) {
                return false;
            }

            double yo = ((LocalPlayer)obj2).yo;
            double y = ((LocalPlayer)obj2).getY();
            double d2 = yo - y;
            int i2 = d2 != 0.05 ? (!Double.isNaN(d2) && !Double.isNaN(0.05) ? Double.compare(d2, 0.05) : -1) : 0;
            return i2 > 0;
        } else {
            return false;
        }
    }

    public static boolean evalCheck204(Object obj) {
        Object modeValue = ((NoFallModule)obj).modeSetting.getValue();
        return "Litka".equals(modeValue);
    }

    public static boolean evalCheck266(Object obj) {
        AABB obj2 = ((LocalPlayer)obj).getBoundingBox().inflate(5.5);
        Iterator it = ((LocalPlayer)obj).level().getEntities((Entity)obj, obj2).iterator();

        boolean flag2;
        do {
            if (!it.hasNext()) {
                return false;
            }

            Object obj3 = it.next();
            Entity entity = (Entity)obj3;
            boolean flag = entity instanceof AbstractBoat;
            if (flag) {
                break;
            }

            flag2 = entity instanceof Shulker;
        } while (!flag2);

        return true;
    }

    public static void execStep709(Object obj) {
        ((NoFallModule)obj).count962 = -1;
        ((NoFallModule)obj).enabled362 = false;
        ((NoFallModule)obj).enabled363 = false;
        ((NoFallModule)obj).count963 = 0;
    }
}
