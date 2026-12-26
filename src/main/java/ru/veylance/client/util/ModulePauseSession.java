package ru.veylance.client.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class ModulePauseSession {
    private final Supplier restoreNameSource;
    private List pausedParticipants;
    private Object restoreName;
    private boolean paused;
    private boolean transitioning;

    public ModulePauseSession(Supplier supplier) {
        List pausedParticipants = List.of();
        this.pausedParticipants = pausedParticipants;
        Object restoreNameSource = Objects.requireNonNull(supplier, "secretSource");
        this.restoreNameSource = (Supplier)restoreNameSource;
    }

    public String pause(Collection col) {
        return (String)pauseImpl(this, col);
    }

    public boolean restore(String name) {
        return restoreImpl(this, name);
    }

    public boolean isPaused() {
        return isPausedImpl(this);
    }

    public boolean isPausedOrTransitioning() {
        return isPausedOrTransitioningImpl(this);
    }

    public boolean canRestore(String name) {
        return canRestoreImpl(this, name);
    }

    public static Object pauseImpl(Object instance, Object obj) {
        Object obj2 = instance;
        Object obj3 = obj;
        execStep524(instance);
        Objects.requireNonNull(obj, "participants");
        ((ModulePauseSession)instance).transitioning = true;

        Object obj9;
        try {
            Object obj4 = ((ModulePauseSession)obj2).restoreNameSource.get();
            String str = (String)obj4;
            if (str == null || str.isBlank()) {
                throw Exceptions.rethrow(new IllegalStateException("Pause secret source returned no restore name"));
            }

            ArrayList obj5 = new ArrayList();

            for (Object obj6 : (Collection)obj3) {
                ModulePauseSession.Participant obj7 = (ModulePauseSession.Participant)obj6;
                Objects.requireNonNull(obj7, "participant");
                if (obj7.active()) {
                    obj5.add(obj7);
                }
            }

            List pausedParticipants = List.copyOf(obj5);
            ((ModulePauseSession)obj2).pausedParticipants = pausedParticipants;
            execStep41(obj2, true);
            String restoreName = str.strip();
            ((ModulePauseSession)obj2).restoreName = restoreName;
            Object obj8 = resolveObject19(obj2, null, "Unable to suspend participants");
            if (obj8 != null) {
                throw Exceptions.rethrow((Throwable)obj8);
            }

            obj9 = ((ModulePauseSession)obj2).restoreName;
        } catch (Throwable failure) {
            ((ModulePauseSession)instance).transitioning = false;
            throw Exceptions.rethrow(failure);
        }

        ((ModulePauseSession)instance).transitioning = false;
        return obj9;

    }

    public static boolean canRestoreImpl(Object instance, Object name) {
        return ((ModulePauseSession)instance).paused && !((ModulePauseSession)instance).transitioning && evalCheck405(instance, name);
    }

    public static boolean isPausedOrTransitioningImpl(Object instance) {
        return ((ModulePauseSession)instance).paused || ((ModulePauseSession)instance).transitioning;
    }

    public static boolean isPausedImpl(Object instance) {
        return ((ModulePauseSession)instance).paused;
    }

    public static boolean restoreImpl(Object instance, Object name) {
        Object obj = instance;
        execStep118(instance);
        if (((ModulePauseSession)instance).paused && evalCheck405(instance, name)) {
            ((ModulePauseSession)instance).transitioning = true;
            execStep41(instance, false);

            boolean flag;
            try {
                Object obj2 = null;

                for (Object obj3 : ((ModulePauseSession)obj).pausedParticipants) {
                    ModulePauseSession.Participant obj4 = (ModulePauseSession.Participant)obj3;

                    try {
                        obj4.resume();
                    } catch (RuntimeException failure) {
                        obj2 = resolveObject681(obj2, "Unable to restore participants", failure);
                    }
                }

                if (obj2 != null) {
                    execStep41(obj, true);
                    throw Exceptions.rethrow(
                        (Throwable)resolveObject19(obj, obj2, "Unable to suspend participants after restore failure")
                    );
                }

                List pausedParticipants = List.of();
                ((ModulePauseSession)obj).pausedParticipants = pausedParticipants;
                ((ModulePauseSession)obj).restoreName = null;
                flag = true;
            } catch (Throwable failure2) {
                ((ModulePauseSession)instance).transitioning = false;
                throw Exceptions.rethrow(failure2);
            }

            ((ModulePauseSession)instance).transitioning = false;
            return flag;
        } else {
            return false;
        }

    }

    public static Object resolveObject19(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj2;
        Object obj5 = obj3;

        for (Object obj6 : ((ModulePauseSession)obj).pausedParticipants) {
            ModulePauseSession.Participant obj7 = (ModulePauseSession.Participant)obj6;

            try {
                obj7.suspend();
            } catch (RuntimeException failure) {
                obj4 = resolveObject681(obj4, obj5, failure);
            }
        }

        return obj4;
    }

    public static void execStep41(Object obj, boolean flag) {
        ((ModulePauseSession)obj).paused = flag;
        ModuleSuspension.setSuspended(flag);
    }

    public static void execStep118(Object obj) {
        if (((ModulePauseSession)obj).transitioning) {
            throw Exceptions.rethrow(new IllegalStateException("Pause transition is already in progress"));
        }


    }

    public static void execStep524(Object obj) {
        execStep118(obj);
        if (((ModulePauseSession)obj).paused) {
            throw Exceptions.rethrow(new IllegalStateException("Participants are already paused"));
        }


    }

    public static Object resolveObject681(Object obj, Object obj2, Object obj3) {
        if (obj == null) {
            return new IllegalStateException((String)obj2, (Throwable)obj3);
        } else {
            ((RuntimeException)obj).addSuppressed((Throwable)obj3);
            return obj;
        }
    }

    public static boolean evalCheck405(Object obj, Object obj2) {
        if (((ModulePauseSession)obj).restoreName != null && obj2 != null) {
            String obj3 = ((String)obj2).strip();
            Object restoreName = ((ModulePauseSession)obj).restoreName;
            return obj3.equalsIgnoreCase((String)restoreName);
        } else {
            return false;
        }
    }

    public interface Participant {
        public boolean active();

        public void suspend();

        public void resume();
    }
}
