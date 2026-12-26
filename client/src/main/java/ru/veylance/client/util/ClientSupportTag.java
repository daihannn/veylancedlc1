package ru.veylance.client.util;

import net.minecraft.world.entity.LivingEntity;

public final class ClientSupportTag {
    public final LivingEntity livingEntity6;
    public final String label406;
    public boolean enabled483;
    public float ratio1654;
    public float ratio1655;
    public float ratio1656;
    public float ratio1657;
    public float ratio1658;
    public float ratio1659;
    public float ratio1660;
    public float ratio1661;
    public Object state559;
    public Object state560;
    public Object state561;
    public Object state562;
    public int count1216;
    public int count1217 = -1;
    public ClientSupportLine line4 = ClientSupportLine.EMPTY;
    public ClientSupportLine line5 = ClientSupportLine.EMPTY;
    public ClientSupportLine line6 = ClientSupportLine.EMPTY;

    public ClientSupportTag(LivingEntity living) {
        this.livingEntity6 = living;
        this.label406 = "nametag." + living.getUUID() + ".health";
    }
}
