package ru.veylance.client.util;

import java.util.BitSet;

public final class ClientSupportBits {
    private final BitSet bitSet1;
    public int count289;

    public ClientSupportBits() {
        this.bitSet1 = new BitSet();
    }

    public void add(int i, int i2) {
        addImpl(this, i, i2);
    }

    public int byteAt(int i) {
        return byteAtImpl(this, i);
    }

    public static void addImpl(Object instance, int i, int i2) {
        Object obj = instance;
        int i3 = i;

        for (int i4 = i2 - 1; i4 >= 0; i4--) {
            BitSet obj2 = ((ClientSupportBits)obj).bitSet1;
            int i5 = ((ClientSupportBits)obj).count289;
            int i6 = i5 + 1;
            ((ClientSupportBits)obj).count289 = i6;
            int i7 = i3 >>> i4 & 1;
            boolean flag = i7 == 1;
            obj2.set(i5, flag);
        }
    }

    public static int byteAtImpl(Object instance, int i) {
        Object obj = instance;
        int i2 = i;
        int i3 = 0;

        for (int i4 = 0; i4 < 8; i4++) {
            int obj2 = i3 << 1;
            BitSet bitSet = ((ClientSupportBits)obj).bitSet1;
            int i5 = i2 * 8 + i4;
            boolean flag = bitSet.get(i5);
            byte b;
            if (flag) {
                b = 1;
            } else {
                b = 0;
            }

            i3 = obj2 | b;
        }

        return i3;
    }
}
