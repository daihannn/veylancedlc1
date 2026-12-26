package ru.veylance.client.util;
import ru.veylance.client.api.BackgroundClientManager$Session;

import java.util.Objects;
import net.minecraft.network.protocol.game.GameProtocols.Context;

public class SessionGameProtocolContext implements Context {
    public SessionGameProtocolContext(BackgroundClientManager$Session session) {
        Objects.requireNonNull(session);
        super();
    }

    @Override
    public boolean hasInfiniteMaterials() {
        Object instance = this;
        return false;
        }

    @Override
    public boolean canUseCommandBlocks() {
        Object instance = this;
        return false;
        }

}
