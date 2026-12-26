package ru.veylance.client.util;
import ru.veylance.client.api.BackgroundClientManager$Parked;

import java.util.Objects;
import net.minecraft.network.protocol.game.GameProtocols.Context;

public class ParkedGameProtocolContext implements Context {
    public ParkedGameProtocolContext(BackgroundClientManager$Parked parked) {
        Objects.requireNonNull(parked);
        super();
    }

    @Override
    public boolean hasInfiniteMaterials() {
        Object instance = this;
        return true;
        }

    @Override
    public boolean canUseCommandBlocks() {
        Object instance = this;
        return true;
        }

}
