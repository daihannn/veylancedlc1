package ru.veylance.client.util;


public record ClientSupportPose(float hx, float hy, float hz, float turn, float tilt, float nod, float roll, float spin, float handleA, float handleB) {
    public static final ClientSupportPose REST;

    @Override
    public final String toString() {
        return RecordSupport.toString(
            this,
            ClientSupportPose.class,
            "hx;hy;hz;turn;tilt;nod;roll;spin;handleA;handleB",
            "1:hx\n1:hy\n1:hz\n1:turn\n1:tilt\n1:nod\n1:roll\n1:spin\n1:handleA\n1:handleB"
        );
    }

    @Override
    public final int hashCode() {
        return RecordSupport.hashCode(
            this,
            ClientSupportPose.class,
            "hx;hy;hz;turn;tilt;nod;roll;spin;handleA;handleB",
            "1:hx\n1:hy\n1:hz\n1:turn\n1:tilt\n1:nod\n1:roll\n1:spin\n1:handleA\n1:handleB"
        );
    }

    @Override
    public final boolean equals(Object obj) {
        return RecordSupport.equals(
            this,
            obj,
            ClientSupportPose.class,
            "hx;hy;hz;turn;tilt;nod;roll;spin;handleA;handleB",
            "1:hx\n1:hy\n1:hz\n1:turn\n1:tilt\n1:nod\n1:roll\n1:spin\n1:handleA\n1:handleB"
        );
    }

    static {
        ClientSupportPose rest = new ClientSupportPose(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        REST = rest;
    }
}
