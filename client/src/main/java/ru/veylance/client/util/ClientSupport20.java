package ru.veylance.client.util;

import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public final class ClientSupport20 {
    private static final int[] countArray17;
    private static final int[] countArray18;
    private static final int[] countArray19;
    private static final int[] countArray20;

    private ClientSupport20() {
    }

    public static boolean[][] encode(String var0_arg) {
        Object obj = var0_arg;
        Charset utf8 = StandardCharsets.UTF_8;
        byte[] bytes = ((String)obj).getBytes(utf8);

        int i;
        for (i = 1; i <= 6; i++) {
            int obj2 = Array.getLength(bytes) * 8;
            int i2 = 12 + obj2;
            int i3 = countArray17[i] * 8;
            if (i2 <= i3) {
                break;
            }
        }

        if (i > 6) {
            return null;
        }

        int obj3 = countArray17[i];
        ClientSupportBits bits = new ClientSupportBits();
        ClientSupportBits.addImpl(bits, 4, 4);
        int length = Array.getLength(bytes);
        ClientSupportBits.addImpl(bits, length, 8);
        int length2 = Array.getLength(bytes);

        for (int i4 = 0; i4 < length2; i4++) {
            int obj4 = bytes[i4] & 255;
            ClientSupportBits.addImpl(bits, obj4, 8);
        }

        int obj5 = obj3 * 8;
        int i5 = bits.count289;
        int i6 = obj5 - i5;
        int i7 = Math.min(4, i6);
        ClientSupportBits.addImpl(bits, 0, i7);

        while (bits.count289 % 8 != 0) {
            ClientSupportBits.addImpl(bits, 0, 1);
        }

        int[] obj6 = new int[obj3];
        int i8 = bits.count289 / 8;

        for (int i9 = 0; i9 < i8; i9++) {
            int byteAtResult = ClientSupportBits.byteAtImpl(bits, i9);
            obj6[i9] = byteAtResult;
        }

        for (int i10 = i8; i10 < obj3; i10++) {
            int obj7 = (i10 - i8) % 2;
            short s;
            if (obj7 == 0) {
                s = 236;
            } else {
                s = 17;
            }

            obj6[i10] = s;
        }

        int obj8 = countArray19[i];
        int i11 = obj3 / obj8;
        int i12 = countArray18[i];
        int[][] ints = new int[obj8][];
        int[][] ints2 = new int[obj8][];

        for (int i13 = 0; i13 < obj8; i13++) {
            int obj9 = i13 * i11;
            int i14 = i13 * i11 + i11;
            int[] ints3 = Arrays.copyOfRange(obj6, obj9, i14);
            ((Object[])ints)[i13] = ints3;
            Object obj10 = resolveObject242(((Object[])ints)[i13], i12);
            ((Object[])ints2)[i13] = obj10;
        }

        int obj11 = i12 * obj8;
        int i15 = obj3 + obj11;
        int[] ints4 = new int[i15];
        int i16 = 0;

        for (int i17 = 0; i17 < i11; i17++) {
            for (int i18 = 0; i18 < obj8; i18++) {
                int obj12 = i16++;
                int i19 = ((int[])((Object[])ints)[i18])[i17];
                ints4[obj12] = i19;
            }
        }

        for (int i20 = 0; i20 < i12; i20++) {
            for (int i21 = 0; i21 < obj8; i21++) {
                int obj13 = i16++;
                int i22 = ((int[])((Object[])ints2)[i21])[i20];
                ints4[obj13] = i22;
            }
        }

        int obj14 = i * 4;
        int i23 = 17 + obj14;
        boolean[][] flags = new boolean[i23][i23];
        boolean[][] flags2 = new boolean[i23][i23];
        execStep175(flags, flags2, 0, 0);
        int i24 = i23 - 7;
        execStep175(flags, flags2, i24, 0);
        int i25 = i23 - 7;
        execStep175(flags, flags2, 0, i25);
        int i26 = 8;

        while (true) {
            int obj15 = i23 - 8;
            if (i26 >= obj15) {
                if (i >= 2) {
                    int obj17 = countArray20[i];

                    for (int i28 = -2; i28 <= 2; i28++) {
                        for (int i29 = -2; i29 <= 2; i29++) {
                            int obj18 = obj17 + i29;
                            int i30 = obj17 + i28;
                            int i31 = Math.abs(i29);
                            int i32 = Math.abs(i28);
                            int i33 = Math.max(i31, i32);
                            boolean flag3 = i33 != 1;
                            execStep695(flags, flags2, obj18, i30, flag3);
                        }
                    }
                }

                int obj19 = i23 - 8;
                execStep695(flags, flags2, 8, obj19, true);

                for (int i34 = 0; i34 < 9; i34++) {
                    Object obj20 = ((Object[])flags2)[8];
                    ((boolean[])obj20)[i34] = true;
                    Object obj21 = ((Object[])flags2)[i34];
                    ((boolean[])obj21)[8] = true;
                }

                for (int i35 = 0; i35 < 8; i35++) {
                    Object obj22 = ((Object[])flags2)[8];
                    int i36 = i23 - 1 - i35;
                    ((boolean[])obj22)[i36] = true;
                    int i37 = i23 - 1 - i35;
                    Object obj23 = ((Object[])flags2)[i37];
                    ((boolean[])obj23)[8] = true;
                }

                int obj24 = 0;
                int i38 = Array.getLength(ints4) * 8;
                boolean flag4 = true;

                for (int i39 = i23 - 1; i39 >= 1; i39 -= 2) {
                    if (i39 == 6) {
                        i39 = 5;
                    }

                    for (int i40 = 0; i40 < i23; i40++) {
                        int obj25;
                        if (flag4) {
                            obj25 = i23 - 1 - i40;
                        } else {
                            obj25 = i40;
                        }

                        for (int i41 = 0; i41 < 2; i41++) {
                            int obj26 = i39 - i41;
                            if (!((boolean[])((Object[])flags2)[obj25])[obj26]) {
                                boolean obj28;
                                boolean flag5;
                                label173: {
                                    if (obj24 < i38) {
                                        int obj27 = obj24 / 8;
                                        int i42 = ints4[obj27];
                                        int i43 = obj24 % 8;
                                        int i44 = 7 - i43;
                                        if ((i42 >>> i44 & 1) == 1) {
                                            obj28 = true;
                                            flag5 = true;
                                            break label173;
                                        }
                                    }

                                    obj28 = false;
                                    flag5 = false;
                                }

                                obj24++;
                                if ((obj26 + obj25) % 2 == 0) {
                                    obj28 = !flag5;
                                }

                                Object obj29 = ((Object[])flags)[obj25];
                                ((boolean[])obj29)[obj26] = obj28;
                            }
                        }
                    }

                    flag4 = !flag4;
                }

                int obj30 = calcNum87(8);

                for (int i45 = 0; i45 <= 5; i45++) {
                    Object obj31 = ((Object[])flags)[i45];
                    boolean flag6 = evalCheck14(obj30, i45);
                    ((boolean[])obj31)[8] = flag6;
                }

                Object obj32 = ((Object[])flags)[7];
                boolean flag7 = evalCheck14(obj30, 6);
                ((boolean[])obj32)[8] = flag7;
                Object obj33 = ((Object[])flags)[8];
                boolean flag8 = evalCheck14(obj30, 7);
                ((boolean[])obj33)[8] = flag8;
                Object obj34 = ((Object[])flags)[8];
                boolean flag9 = evalCheck14(obj30, 8);
                ((boolean[])obj34)[7] = flag9;

                for (int i46 = 9; i46 < 15; i46++) {
                    Object obj35 = ((Object[])flags)[8];
                    int i47 = 14 - i46;
                    boolean flag10 = evalCheck14(obj30, i46);
                    ((boolean[])obj35)[i47] = flag10;
                }

                for (int i48 = 0; i48 < 8; i48++) {
                    Object obj36 = ((Object[])flags)[8];
                    int i49 = i23 - 1 - i48;
                    boolean flag11 = evalCheck14(obj30, i48);
                    ((boolean[])obj36)[i49] = flag11;
                }

                for (int i50 = 8; i50 < 15; i50++) {
                    int obj37 = i23 - 15 + i50;
                    Object obj38 = ((Object[])flags)[obj37];
                    boolean flag12 = evalCheck14(obj30, i50);
                    ((boolean[])obj38)[8] = flag12;
                }

                int obj39 = i23 - 8;
                Object obj40 = ((Object[])flags)[obj39];
                ((boolean[])obj40)[8] = true;
                return (boolean[][])(flags);
            }

            int obj16 = i26 % 2;
            boolean flag = obj16 == 0;
            execStep695(flags, flags2, 6, i26, flag);
            int i27 = i26 % 2;
            boolean flag2 = i27 == 0;
            execStep695(flags, flags2, i26, 6, flag2);
            i26++;
        }

        }

    public static boolean evalCheck14(int i, int i2) {
        int obj = i >>> i2 & 1;
        return obj == 1;
    }

    public static void execStep175(Object obj, Object obj2, int i, int i2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        int i3 = i;
        int i4 = i2;

        for (int i5 = -1; i5 <= 7; i5++) {
            for (int i6 = -1; i6 <= 7; i6++) {
                int obj5 = i3 + i6;
                int i7 = i4 + i5;
                if (obj5 >= 0 && i7 >= 0) {
                    int length = Array.getLength(obj3);
                    if (obj5 < length) {
                        int length2 = Array.getLength(obj3);
                        if (i7 < length2) {
                            boolean obj6;
                            if (i6 >= 0
                                && i6 <= 6
                                && i5 >= 0
                                && i5 <= 6
                                && (i6 == 0 || i6 == 6 || i5 == 0 || i5 == 6 || i6 >= 2 && i6 <= 4 && i5 >= 2 && i5 <= 4)) {
                                obj6 = true;
                            } else {
                                obj6 = false;
                            }

                            Object obj7 = ((Object[])obj3)[i7];
                            ((boolean[])obj7)[obj5] = obj6;
                            Object obj8 = ((Object[])obj4)[i7];
                            ((boolean[])obj8)[obj5] = true;
                        }
                    }
                }
            }
        }

    }

    public static Object resolveObject242(Object obj, int i) {
        Object obj2 = obj;
        int i2 = i;
        int[] ints = new int[]{1};

        for (int i3 = 0; i3 < i2; i3++) {
            int obj3 = Array.getLength(ints) + 1;
            int[] ints2 = new int[obj3];
            int i4 = 0;

            while (true) {
                int length = Array.getLength(ints);
                if (i4 >= length) {
                    ints = ints2;
                    break;
                }

                int obj4 = ints2[i4];
                int i5 = calcNum74(ints[i4], 1);
                int i6 = obj4 ^ i5;
                ints2[i4] = i6;
                int i7 = i4 + 1;
                int i8 = ints2[i7];
                int i9 = ints[i4];
                int i10 = calcNum64(i3);
                int i11 = calcNum74(i9, i10);
                int i12 = i8 ^ i11;
                ints2[i7] = i12;
                i4++;
            }
        }

        int[] obj5 = new int[i2];
        int length2 = Array.getLength(obj);

        for (int i13 = 0; i13 < length2; i13++) {
            int obj6 = ((int[])obj2)[i13];
            int i14 = obj5[0];
            int i15 = obj6 ^ i14;
            int i16 = i2 - 1;
            System.arraycopy(obj5, 1, obj5, 0, i16);
            int i17 = i2 - 1;
            obj5[i17] = 0;

            for (int i18 = 0; i18 < i2; i18++) {
                int obj7 = obj5[i18];
                int i19 = i18 + 1;
                int i20 = calcNum74(ints[i19], i15);
                int i21 = obj7 ^ i20;
                obj5[i18] = i21;
            }
        }

        return obj5;

    }

    public static int calcNum87(int i) {
        int obj = i << 10;

        for (int i2 = 14; i2 >= 10; i2--) {
            if ((obj >>> i2 & 1) == 1) {
                int obj2 = i2 - 10;
                int i3 = 1335 << obj2;
                obj ^= i3;
            }
        }

        return (i << 10 | obj) ^ 21522;
    }

    public static void execStep695(Object obj, Object obj2, int i, int i2, boolean flag) {
        Object obj3 = ((Object[])obj)[i2];
        ((boolean[])obj3)[i] = flag;
        Object obj4 = ((Object[])obj2)[i2];
        ((boolean[])obj4)[i] = true;
    }

    public static int calcNum64(int i) {
        int obj = i;
        int i2 = 1;

        for (int i3 = 0; i3 < obj; i3++) {
            i2 = calcNum74(i2, 2);
        }

        return i2;
    }

    public static int calcNum74(int i, int i2) {
        int obj = i;
        int i3 = i2;
        int i4 = 0;

        while (i3 > 0) {
            if ((i3 & 1) != 0) {
                i4 ^= obj;
            }

            obj <<= 1;
            if ((obj & 256) != 0) {
                obj ^= 285;
            }

            i3 >>= 1;
        }

        return i4;
    }

    static {
        int[] obj = new int[]{0, 19, 34, 55, 80, 108, 136};
        countArray17 = obj;
        int[] ints = new int[]{0, 7, 10, 15, 20, 26, 18};
        countArray18 = ints;
        int[] ints2 = new int[]{0, 1, 1, 1, 1, 1, 2};
        countArray19 = ints2;
        int[] ints3 = new int[]{0, 0, 18, 22, 26, 30, 34};
        countArray20 = ints3;
    }
}
