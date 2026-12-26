package ru.veylance.client.neuro;
import ru.veylance.client.module.combat.killaura.AimMath;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ModuleRegistry;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ru.veylance.client.util.Exceptions;

public final class NeuroRotationRecorder {
    private static final double MAX_TARGET_DISTANCE = 6.0;
    private static final float ratio1265 = 60.0F;
    private static final float ratio1266 = 100.0F;
    private static final int ATTACK_TARGET_HOLD_TICKS = 60;
    private static final int FLUSH_INTERVAL_ROWS = 200;
    private Object writer;
    private Object name;
    private int tick;
    private int sessionRows;
    private int sessionAttacks;
    private int rowsSinceFlush;
    private int targetId = -1;
    private int lastAttackedTargetId = -1;
    private int lastAttackTick = -1000;
    private boolean attackPending;
    private boolean warnedAboutAuraMode;
    private Object level;

    public boolean active() {
        return activeImpl(this);
    }

    public String name() {
        return (String)nameImpl(this);
    }

    public int sessionRows() {
        return sessionRowsImpl(this);
    }

    public int sessionAttacks() {
        return sessionAttacksImpl(this);
    }

    public void start(Path path, String name) throws IOException {
        execStep736(this, path, name);

    }

    public void stop() throws IOException {
        execStep598(this);

    }

    public void onAttack(Entity target) {
        onAttackImpl(this, target);
    }

    public String tick(Minecraft minecraft) {
        return (String)tickImpl(this, minecraft);
    }

    public static boolean activeImpl(Object instance) {
        Object writer = ((NeuroRotationRecorder)instance).writer;
        return writer != null;
    }

    public static Object nameImpl(Object instance) {
        return ((NeuroRotationRecorder)instance).name;
    }

    public static void onAttackImpl(Object instance, Object target) {
        if (((NeuroRotationRecorder)instance).writer != null) {
            boolean obj = target instanceof LivingEntity;
            if (obj) {
                int id = ((LivingEntity)target).getId();
                ((NeuroRotationRecorder)instance).lastAttackedTargetId = id;
                int lastAttackTick = ((NeuroRotationRecorder)instance).tick;
                ((NeuroRotationRecorder)instance).lastAttackTick = lastAttackTick;
                ((NeuroRotationRecorder)instance).attackPending = true;
                return;
            }
        }
    }

    public static int sessionAttacksImpl(Object instance) {
        return ((NeuroRotationRecorder)instance).sessionAttacks;
    }

    public static int sessionRowsImpl(Object instance) {
        return ((NeuroRotationRecorder)instance).sessionRows;
    }

    public static void execStep736(Object obj, Object obj2, Object obj3) throws IOException {
        Path parent = ((Path)obj2).getParent();
        FileAttribute[] fileAttributeArr = new FileAttribute[0];
        Files.createDirectories(parent, fileAttributeArr);
        Charset utf8 = StandardCharsets.UTF_8;
        OpenOption[] openOptionArr = new OpenOption[3];
        StandardOpenOption create = StandardOpenOption.CREATE;
        openOptionArr[0] = create;
        StandardOpenOption truncateExisting = StandardOpenOption.TRUNCATE_EXISTING;
        openOptionArr[1] = truncateExisting;
        StandardOpenOption write = StandardOpenOption.WRITE;
        openOptionArr[2] = write;
        BufferedWriter writer = Files.newBufferedWriter((Path)obj2, utf8, openOptionArr);
        ((NeuroRotationRecorder)obj).writer = writer;
        ((BufferedWriter)((NeuroRotationRecorder)obj).writer).write("t,tid,yaw,pitch,tyaw,tpitch,syaw,spitch,dist,charge,ground,attack");
        ((BufferedWriter)((NeuroRotationRecorder)obj).writer).newLine();
        ((NeuroRotationRecorder)obj).name = obj3;
        ((NeuroRotationRecorder)obj).rowsSinceFlush = 0;
        ((NeuroRotationRecorder)obj).sessionAttacks = 0;
        ((NeuroRotationRecorder)obj).sessionRows = 0;
        ((NeuroRotationRecorder)obj).lastAttackedTargetId = -1;
        ((NeuroRotationRecorder)obj).targetId = -1;
        ((NeuroRotationRecorder)obj).warnedAboutAuraMode = false;
        ((NeuroRotationRecorder)obj).attackPending = false;

    }

    public static void execStep598(Object obj) throws IOException {
        Object writer = ((NeuroRotationRecorder)obj).writer;
        ((NeuroRotationRecorder)obj).writer = null;
        if (writer != null) {
            ((BufferedWriter)writer).close();
        }

    }

    public static Object tickImpl(Object instance, Object minecraft) {
        Object obj = instance;
        if (((NeuroRotationRecorder)instance).writer == null) {
            return null;
        }

        int tick = ((NeuroRotationRecorder)instance).tick + 1;
        ((NeuroRotationRecorder)instance).tick = tick;
        ClientLevel level = ((Minecraft)minecraft).level;
        Object level3 = ((NeuroRotationRecorder)instance).level;
        if (level != level3) {
            ClientLevel level2 = ((Minecraft)minecraft).level;
            ((NeuroRotationRecorder)instance).level = level2;
            int tick2 = ((NeuroRotationRecorder)instance).tick + 100;
            ((NeuroRotationRecorder)instance).tick = tick2;
            ((NeuroRotationRecorder)instance).lastAttackedTargetId = -1;
            ((NeuroRotationRecorder)instance).targetId = -1;
        }

        LocalPlayer player = ((Minecraft)minecraft).player;
        boolean attackPending = ((NeuroRotationRecorder)instance).attackPending;
        boolean flag = attackPending;
        ((NeuroRotationRecorder)instance).attackPending = false;
        if (player != null
            && ((Minecraft)minecraft).level != null
            && player.isAlive()
            && !player.isSpectator()
            && ((Minecraft)minecraft).gui.screen() == null) {
            ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
            Class<AttackAuraModule> clazz = AttackAuraModule.class;
            AttackAuraModule attackAuraModule = (AttackAuraModule)instance2.getByClass(clazz);
            boolean flag2;
            if (attackAuraModule != null && attackAuraModule.isEnabled()) {
                flag2 = true;
            } else {
                flag2 = false;
            }

            if (flag2) {
                Object obj2 = ((ChoiceSetting)AttackAuraModule.resolveObject426(attackAuraModule)).getValue();
                if (!"Neuro".equals(obj2)) {
                    if (!((NeuroRotationRecorder)instance).warnedAboutAuraMode) {
                        ((NeuroRotationRecorder)instance).warnedAboutAuraMode = true;
                        NeuroRotationService.say(
                            "Neuro: Aura в другом режиме крутит за тебя — пока она включена, тики не пишутся. Выключи её или поставь режим Neuro (при записи он просто смотрит туда же, куда ты).",
                            true
                        );
                    }

                    return null;
                }
            }

            float obj3;
            if (flag2) {
                obj3 = AttackAuraModule.runStep279(attackAuraModule, player);
            } else {
                obj3 = player.getYRot();
            }

            float obj4;
            if (flag2) {
                obj4 = AttackAuraModule.runStep372(attackAuraModule, player);
            } else {
                obj4 = player.getXRot();
            }

            Vec3 eyePosition = player.getEyePosition();
            Object obj5 = resolveObject580(instance, minecraft, player, eyePosition, obj3, obj4);
            if (obj5 == null) {
                ((NeuroRotationRecorder)instance).targetId = -1;
                return null;
            }

            int id = ((LivingEntity)obj5).getId();
            ((NeuroRotationRecorder)instance).targetId = id;
            AABB boundingBox = ((LivingEntity)obj5).getBoundingBox();
            double x = eyePosition.x;
            double y = eyePosition.y;
            double z = eyePosition.z;
            double minX = boundingBox.minX;
            double minY = boundingBox.minY;
            double minZ = boundingBox.minZ;
            double maxX = boundingBox.maxX;
            double maxY = boundingBox.maxY;
            double maxZ = boundingBox.maxZ;
            float[] floats = AimMath.compute168(x, y, z, minX, minY, minZ, maxX, maxY, maxZ);
            int tick3 = ((NeuroRotationRecorder)instance).tick;
            int id2 = ((LivingEntity)obj5).getId();
            float f = floats[0];
            float f2 = floats[1];
            float f3 = floats[2];
            float f4 = floats[3];
            float f5 = floats[4];
            float attackStrengthScale = player.getAttackStrengthScale(0.0F);
            boolean flag3 = player.onGround();
            NeuroRotationSample neuroRotationSample = new NeuroRotationSample(
                tick3, id2, obj3, obj4, f, f2, f3, f4, f5, attackStrengthScale, flag3, attackPending
            );
            if (!NeuroRotationSample.finiteImpl(neuroRotationSample)) {
                return null;
            }

            try {
                Object writer = ((NeuroRotationRecorder)obj).writer;
                String str = NeuroRotationDataset.formatRow(neuroRotationSample);
                ((BufferedWriter)writer).write(str);
                ((BufferedWriter)((NeuroRotationRecorder)obj).writer).newLine();
                int sessionRows = ((NeuroRotationRecorder)obj).sessionRows + 1;
                ((NeuroRotationRecorder)obj).sessionRows = sessionRows;
                if (flag) {
                    int sessionAttacks = ((NeuroRotationRecorder)obj).sessionAttacks + 1;
                    ((NeuroRotationRecorder)obj).sessionAttacks = sessionAttacks;
                }

                int rowsSinceFlush = ((NeuroRotationRecorder)obj).rowsSinceFlush + 1;
                ((NeuroRotationRecorder)obj).rowsSinceFlush = rowsSinceFlush;
                if (rowsSinceFlush >= 200) {
                    ((NeuroRotationRecorder)obj).rowsSinceFlush = 0;
                    ((BufferedWriter)((NeuroRotationRecorder)obj).writer).flush();
                }

                return null;
            } catch (Throwable failure) {
                if (failure instanceof IOException ioEx) {
                    try {
                        execStep598(obj);
                    } catch (Throwable failure2) {
                        if (!(failure2 instanceof IOException rowsSinceFlush)) {
                            throw Exceptions.rethrow(failure2);
                        }
                    }

                    return ioEx.getMessage();
                } else {
                    throw Exceptions.rethrow(failure);
                }
            }
        } else {
            return null;
        }

    }

    public static Object resolveObject580(Object obj, Object obj2, Object obj3, Object obj4, float f, float f2) {
        Object obj5 = obj3;
        Object obj6 = obj4;
        float f3 = f;
        float f4 = f2;
        if (((NeuroRotationRecorder)obj).lastAttackedTargetId >= 0) {
            int tick = ((NeuroRotationRecorder)obj).tick;
            int lastAttackTick = ((NeuroRotationRecorder)obj).lastAttackTick;
            if (tick - lastAttackTick <= 60) {
                ClientLevel level = ((Minecraft)obj2).level;
                int lastAttackedTargetId = ((NeuroRotationRecorder)obj).lastAttackedTargetId;
                Entity entity = level.getEntity(lastAttackedTargetId);
                boolean flag = entity instanceof LivingEntity;
                if (flag) {
                    LivingEntity obj7 = (LivingEntity)entity;
                    if (evalCheck81(obj3, obj7, obj4, f, f2, 100.0F)) {
                        return obj7;
                    }
                }
            }
        }

        if (((NeuroRotationRecorder)obj).targetId >= 0) {
            ClientLevel level2 = ((Minecraft)obj2).level;
            int targetId = ((NeuroRotationRecorder)obj).targetId;
            Entity entity2 = level2.getEntity(targetId);
            boolean flag2 = entity2 instanceof LivingEntity;
            if (flag2) {
                LivingEntity obj8 = (LivingEntity)entity2;
                if (evalCheck81(obj3, obj8, obj4, f, f2, 100.0F)) {
                    return obj8;
                }
            }
        }

        LivingEntity obj9 = null;
        float f5 = 60.0F;
        ClientLevel level3 = ((Minecraft)obj2).level;
        Class<LivingEntity> clazz = LivingEntity.class;
        AABB box = ((LocalPlayer)obj3).getBoundingBox().inflate(7.0);

        for (Object obj10 : level3.getEntitiesOfClass(clazz, box)) {
            LivingEntity obj11 = (LivingEntity)obj10;
            if (evalCheck81(obj5, obj11, obj6, f3, f4, 60.0F) && ((LocalPlayer)obj5).hasLineOfSight(obj11)) {
                float obj12 = calcScalar96(obj11, obj6, f3, f4);
                int i = obj12 != f5 ? (!Float.isNaN(obj12) && !Float.isNaN(f5) ? Float.compare(obj12, f5) : 1) : 0;
                if (i < 0) {
                    f5 = obj12;
                    obj9 = obj11;
                }
            }
        }

        return obj9;
    }

    public static boolean evalCheck81(Object obj, Object obj2, Object obj3, float f, float f2, float f3) {
        if (obj2 != obj && ((LivingEntity)obj2).isAlive() && !((LivingEntity)obj2).isRemoved() && !((LivingEntity)obj2).isSpectator()) {
            boolean obj4 = obj2 instanceof ArmorStand;
            if (!obj4 && ((LivingEntity)obj2).isPickable()) {
                AABB boundingBox = ((LivingEntity)obj2).getBoundingBox();
                double x = ((Vec3)obj3).x;
                double y = ((Vec3)obj3).y;
                double z = ((Vec3)obj3).z;
                double minX = boundingBox.minX;
                double minY = boundingBox.minY;
                double minZ = boundingBox.minZ;
                double maxX = boundingBox.maxX;
                double maxY = boundingBox.maxY;
                double maxZ = boundingBox.maxZ;
                double d = AimMath.compute168(x, y, z, minX, minY, minZ, maxX, maxY, maxZ)[4];
                int i = d != 6.0 ? (!Double.isNaN(d) && !Double.isNaN(6.0) ? Double.compare(d, 6.0) : 1) : 0;
                if (i > 0) {
                    return false;
                }

                float obj5 = calcScalar96(obj2, obj3, f, f2);
                int i2 = obj5 != f3 ? (!Float.isNaN(obj5) && !Float.isNaN(f3) ? Float.compare(obj5, f3) : 1) : 0;
                return i2 <= 0;
            }
        }

        return false;
    }

    public static float calcScalar96(Object obj, Object obj2, float f, float f2) {
        AABB boundingBox = ((LivingEntity)obj).getBoundingBox();
        double x = ((Vec3)obj2).x;
        double y = ((Vec3)obj2).y;
        double z = ((Vec3)obj2).z;
        double minX = boundingBox.minX;
        double minY = boundingBox.minY;
        double minZ = boundingBox.minZ;
        double maxX = boundingBox.maxX;
        double maxY = boundingBox.maxY;
        double maxZ = boundingBox.maxZ;
        float[] floats = AimMath.compute168(x, y, z, minX, minY, minZ, maxX, maxY, maxZ);
        double d = AimMath.wrapDegrees(floats[0] - f);
        double d2 = floats[1] - f2;
        return (float)Math.hypot(d, d2);
    }
}
