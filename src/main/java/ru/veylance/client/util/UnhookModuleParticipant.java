package ru.veylance.client.util;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.misc.UnhookModule;

public class UnhookModuleParticipant implements ModulePauseSession.Participant {
    public final ClientModule module;

    public UnhookModuleParticipant(ClientModule clientModule) {
        this.module = clientModule;
    }

    @Override
    public boolean active() {
        return activeImpl(this);
    }

    @Override
    public void suspend() {
        Object instance = this;
        UnhookModule.writeValue884(((UnhookModuleParticipant)instance).module, true);
        }

    @Override
    public void resume() {
        resumeImpl(this);
    }

    public static boolean activeImpl(Object instance) {
        return ((UnhookModuleParticipant)instance).module.isConfiguredEnabled();
    }

    public static void resumeImpl(Object instance) {
        UnhookModule.writeValue884(((UnhookModuleParticipant)instance).module, false);
    }

}
