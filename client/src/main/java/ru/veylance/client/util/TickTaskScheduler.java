package ru.veylance.client.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class TickTaskScheduler {
    public final MillisTimer advanceTimer;
    private final List tasks;
    private int currentTick;
    private int tailTick;

    public TickTaskScheduler() {
        this.advanceTimer = new MillisTimer();
        this.tasks = new ArrayList();
    }

    public void enqueue(Runnable action) {
        enqueueImpl(this, action);
    }

    public void enqueueAfter(Runnable action, int delayTicks) {
        enqueueAfterImpl(this, action, delayTicks);
    }

    public void tick() {
        tickImpl(this);
    }

    public void reset() {
        resetImpl(this);
    }

    public boolean isEmpty() {
        return isEmptyImpl(this);
    }

    private boolean runIfDue(TickTask task_arg) {
        Object instance = this;
        Object task = task_arg;
        int tickResult = TickTask.tickImpl(task);
        int currentTick = ((TickTaskScheduler)instance).currentTick;
        if (tickResult > currentTick) {
            return false;
        }

        ((Runnable)TickTask.actionImpl(task)).run();
        return true;
        }

    private static Predicate<TickTask> createDuePredicate(TickTaskScheduler scheduler) {
        return makeReturn196(scheduler);
    }

    public static void resetImpl(Object instance) {
        ((TickTaskScheduler)instance).currentTick = 0;
        ((TickTaskScheduler)instance).tailTick = 0;
        ((TickTaskScheduler)instance).tasks.clear();
    }

    public static void enqueueImpl(Object instance, Object action) {
        boolean empty = ((TickTaskScheduler)instance).tasks.isEmpty();
        byte initialDelayTicks;
        if (empty) {
            initialDelayTicks = 0;
        } else {
            initialDelayTicks = 1;
        }

        enqueueAfterImpl(instance, action, initialDelayTicks);
    }

    public static void enqueueAfterImpl(Object instance, Object action, int delayTicks) {
        int tailTick = ((TickTaskScheduler)instance).tailTick + delayTicks;
        ((TickTaskScheduler)instance).tailTick = tailTick;
        List tasks = ((TickTaskScheduler)instance).tasks;
        int tailTick2 = ((TickTaskScheduler)instance).tailTick;
        TickTask tickTask = new TickTask(tailTick2, (Runnable)action);
        tasks.add(tickTask);
    }

    public static boolean isEmptyImpl(Object instance) {
        return ((TickTaskScheduler)instance).tasks.isEmpty();
    }

    public static void tickImpl(Object instance) {
        if (!((TickTaskScheduler)instance).tasks.isEmpty()) {
            List tasks = ((TickTaskScheduler)instance).tasks;
            Predicate duePredicate = createDuePredicate((TickTaskScheduler)instance);
            tasks.removeIf(duePredicate);
            int currentTick = ((TickTaskScheduler)instance).currentTick + 1;
            ((TickTaskScheduler)instance).currentTick = currentTick;
            MillisTimer.resetImpl(((TickTaskScheduler)instance).advanceTimer);
        }
    }

    public static Predicate<TickTask> makeReturn196(TickTaskScheduler tickTaskScheduler) {
        return (_p0) -> TickTaskScheduler.readValue424(tickTaskScheduler, (TickTask)_p0);
    }

    public static boolean readValue424(TickTaskScheduler tickTaskScheduler, TickTask tickTask) {
        return tickTaskScheduler.runIfDue(tickTask);
    }

}
