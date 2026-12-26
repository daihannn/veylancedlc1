package ru.veylance.client.util;
import ru.veylance.client.module.combat.killaura.LookRotation;

import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public record InteractionTraceContext(
    Level level, Player player, Iterable<? extends Entity> entities, List<Vec3> origins, LookRotation rotation, double reach, boolean through_walls
) {
    @Override
    public final String toString() {
        Object instance = this;
        return (String)(buildText92((InteractionTraceContext)instance));
        }

    @Override
    public final int hashCode() {
        Object instance = this;
        return calcNum298((InteractionTraceContext)instance);
        }

    @Override
    public final boolean equals(Object obj) {
        return equalsImpl(this, obj);
    }

    public Level level() {
        return (Level)levelImpl(this);
    }

    public Player player() {
        return (Player)playerImpl(this);
    }

    public Iterable<? extends Entity> entities() {
        return (Iterable<? extends Entity>)entitiesImpl(this);
    }

    public List<Vec3> origins() {
        return (List<Vec3>)originsImpl(this);
    }

    public LookRotation rotation() {
        return (LookRotation)rotationImpl(this);
    }

    public double reach() {
        return reachImpl(this);
    }

    public boolean through_walls() {
        return through_wallsImpl(this);
    }

    private static String buildText92(InteractionTraceContext interactionTraceContext) {
        return RecordSupport.toString(
            interactionTraceContext,
            InteractionTraceContext.class,
            "level;player;entities;origins;rotation;reach;through_walls",
            "1:level\n1:player\n1:entities\n1:origins\n1:rotation\n1:reach\n1:through_walls"
        );
    }

    private static int calcNum298(InteractionTraceContext interactionTraceContext) {
        return RecordSupport.hashCode(
            interactionTraceContext,
            InteractionTraceContext.class,
            "level;player;entities;origins;rotation;reach;through_walls",
            "1:level\n1:player\n1:entities\n1:origins\n1:rotation\n1:reach\n1:through_walls"
        );
    }

    private static boolean evalCheck550(InteractionTraceContext interactionTraceContext, Object obj) {
        return RecordSupport.equals(
            interactionTraceContext,
            obj,
            InteractionTraceContext.class,
            "level;player;entities;origins;rotation;reach;through_walls",
            "1:level\n1:player\n1:entities\n1:origins\n1:rotation\n1:reach\n1:through_walls"
        );
    }

    public static Object entitiesImpl(Object instance) {
        return ((InteractionTraceContext)instance).entities;
    }

    public static boolean equalsImpl(Object instance, Object obj) {
        return evalCheck550((InteractionTraceContext)instance, obj);
    }

    public static Object levelImpl(Object instance) {
        return ((InteractionTraceContext)instance).level;
    }

    public static Object originsImpl(Object instance) {
        return ((InteractionTraceContext)instance).origins;
    }

    public static Object playerImpl(Object instance) {
        return ((InteractionTraceContext)instance).player;
    }

    public static double reachImpl(Object instance) {
        return ((InteractionTraceContext)instance).reach;
    }

    public static Object rotationImpl(Object instance) {
        return ((InteractionTraceContext)instance).rotation;
    }

    public static boolean through_wallsImpl(Object instance) {
        return ((InteractionTraceContext)instance).through_walls;
    }

}
