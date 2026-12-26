package ru.veylance.recovery;

import java.util.HexFormat;

public final class WindowsFmaTrig {
    private static final double QUARTER_PI = bits(4605249457297304856L);
    private static final double HALF_PI = bits(4609753056924675352L);
    private static final double INV_HALF_PI = bits(4603909380684499075L);
    private static final double HALF_PI_MID = bits(4364452196894661632L);
    private static final double HALF_PI_LOW = bits(4142048980368378304L);
    private static final double S1 = bits(-4628199217061079723L);
    private static final double S2 = bits(4575957461383580595L);
    private static final double S3 = bits(-4671919876302422436L);
    private static final double S4 = bits(4523617213548912129L);
    private static final double S5 = bits(-4730215567901859929L);
    private static final double S6 = bits(4460218065277434808L);
    private static final double C1 = bits(4586165620538955093L);
    private static final double C2 = bits(-4659324094485796505L);
    private static final double C3 = bits(4537941361671072913L);
    private static final double C4 = bits(-4714566979426490757L);
    private static final double C5 = bits(4477121972454043372L);
    private static final double C6 = bits(-4780280891104195929L);
    private static final byte[] TWO_OVER_PI = HexFormat.of()
        .parseHex(
            "e0f11bc10c582174357ec47eedafa94b4a29dee71cf4ecc597af1feb9ed4b5a87f799afd183ddd262c9f3cfbd9b47db429682d46bcbc3f601678ff5fe27feca0e4f72e7e1172d2e74c0de65847e604f97dd19ac071a61312edbad4d708a2fb9ca6c472ac77f873484627a8bb2419804b3709e9b891dc8615ef7aaf8e45f907410ef164568a6d0377d3d4475f9df0a7541039b90de68b02000000000000000000"
        );

    private WindowsFmaTrig() {
    }

    private static double bits(long v) {
        return Double.longBitsToDouble(v);
    }

    private static long limb(int offset) {
        long v = 0L;

        for (int i = 0; i < 8; i++) {
            v |= (TWO_OVER_PI[offset + i] & 255L) << 8 * i;
        }

        return v;
    }

    private static WindowsFmaTrig.Reduction reduce(double absolute) {
        if (absolute < 2.0E7) {
            double n = Math.fma(absolute, INV_HALF_PI, 6.7553994E15F) - 6.7553994E15F;
            double first = Math.fma(-n, HALF_PI, absolute);
            double middle = n * HALF_PI_MID;
            double middleError = Math.fma(n, HALF_PI_MID, -middle);
            double rounded = first - middle;
            double roundedError = first - rounded - middle;
            double high = Math.fma(-n, HALF_PI_MID, first);
            double error = rounded - high + roundedError - middleError;
            return new WindowsFmaTrig.Reduction(high, Math.fma(-n, HALF_PI_LOW, error), (int)n & 3);
        }

        long raw = Double.doubleToRawLongBits(absolute);
        long mantissa = raw & 4503599627370495L | 4503599627370496L;
        int exponent = (int)(raw >>> 52) - 1023;
        int offset = 134 - (exponent >>> 3);
        long a = limb(offset);
        long b = limb(offset + 8);
        long c = limb(offset + 16);
        long bottom = a * mantissa;
        long carry = Math.unsignedMultiplyHigh(a, mantissa);
        long product = b * mantissa;
        long middle = product + carry;
        carry = Math.unsignedMultiplyHigh(b, mantissa) + (Long.compareUnsigned(middle, product) < 0 ? 1 : 0);
        long top = c * mantissa + carry;
        int lowExponent = exponent & 7;
        int shift = 54 - lowExponent;
        int quadrant = (int)(top >>> shift);
        int round = (int)(top >>> shift - 1 & 1L);
        long sign = 0L;
        if (round != 0) {
            top = ~top;
            middle = ~middle;
            bottom = ~bottom;
            sign = Long.MIN_VALUE;
        }

        quadrant = quadrant + round & 3;
        top = top << lowExponent + 10 >>> lowExponent + 10;
        int fractionExponent = lowExponent - 54;
        if (top == 0L) {
            top = middle;
            middle = bottom;
            bottom = 0L;
            fractionExponent -= 64;
        }

        int leading = 63 - Long.numberOfLeadingZeros(top);
        fractionExponent += leading;
        int normalize = leading - 52;
        if (normalize > 0) {
            long original = top;
            top >>>= normalize;
            middle = middle >>> normalize | original << 64 - normalize;
        } else if (normalize < 0) {
            int amount = -normalize;
            top = top << amount | middle >>> 64 - amount;
            middle = middle << amount | bottom >>> 64 - amount;
        }

        int biased = fractionExponent + 1023;
        double fractionHigh = bits(top & -4503599627370497L | sign | (long)biased << 52);
        int middleLeading = 63 - Long.numberOfLeadingZeros(middle);
        int left = 64 - middleLeading;
        long tailBits = middle << left >>> 12 | sign | (long)(biased - left - 52) << 52;
        double fractionLow = bits(tailBits);
        double split = bits(Double.doubleToRawLongBits(fractionHigh) & -134217728L);
        double remainder = fractionHigh - split;
        double productPi = fractionHigh * HALF_PI;
        double error = split * bits(4609753056853098496L) - productPi;
        error = Math.fma(remainder, bits(4609753056853098496L), error);
        error = Math.fma(split, bits(4490388670355865600L), error);
        error = Math.fma(remainder, bits(4490388670355865600L), error);
        double tail = fractionLow * HALF_PI;
        tail = Math.fma(fractionHigh, bits(4364452196894661638L), tail);
        error += tail;
        double high = productPi + error;
        return new WindowsFmaTrig.Reduction(high, productPi - high + error, quadrant);
    }

    private static double sinPolynomial(double z) {
        double p = Math.fma(S6, z, S5);
        p = Math.fma(p, z, S4);
        p = Math.fma(p, z, S3);
        return Math.fma(p, z, S2);
    }

    private static double cosPolynomial(double z) {
        double p = Math.fma(C6, z, C5);
        p = Math.fma(p, z, C4);
        p = Math.fma(p, z, C3);
        p = Math.fma(p, z, C2);
        return Math.fma(p, z, C1);
    }

    private static double sinReduced(double x, double tail) {
        double z = x * x;
        double cube = x * z;
        double correction = cube * sinPolynomial(z);
        correction = (tail * 0.5 - correction) * z;
        correction -= tail;
        correction = Math.fma(-cube, S1, correction);
        return x - correction;
    }

    private static double cosReduced(double x, double tail) {
        double z = x * x;
        double half = z * 0.5;
        double base = 1.0 - half;
        double error = 1.0 - base - half;
        error = Math.fma(-x, tail, error);
        return Math.fma(cosPolynomial(z), z * z, error) + base;
    }

    private static double special(double x) {
        long raw = Double.doubleToRawLongBits(x);
        return bits((raw & 4503599627370495L) == 0L ? -2251799813685248L : raw | 2251799813685248L);
    }

    public static double sin(double x) {
        double absolute = Math.abs(x);
        if (!Double.isFinite(x)) {
            return special(x);
        }

        if (absolute < QUARTER_PI) {
            if (absolute < 7.450581E-9F) {
                return x;
            }

            double z = x * x;
            double cube = z * x;
            return absolute < 1.2207031E-4F ? Math.fma(-cube, 0.16666666666666666, x) : Math.fma(cube, Math.fma(sinPolynomial(z), z, S1), x);
        } else {
            WindowsFmaTrig.Reduction r = reduce(absolute);
            double value = (r.quadrant & 1) == 0 ? sinReduced(r.high, r.low) : cosReduced(r.high, r.low);
            long sign = Double.doubleToRawLongBits(x) & Long.MIN_VALUE ^ ((r.quadrant & 2) != 0 ? Long.MIN_VALUE : 0L);
            return bits(Double.doubleToRawLongBits(value) ^ sign);
        }
    }

    public static double cos(double x) {
        double absolute = Math.abs(x);
        if (!Double.isFinite(x)) {
            return special(x);
        }

        if (absolute <= QUARTER_PI) {
            if (absolute < 7.450581E-9F) {
                return 1.0;
            }

            if (absolute < 1.2207031E-4F) {
                return Math.fma(-x, x * 0.5, 1.0);
            }

            double z = x * x;
            return Math.fma(Math.fma(cosPolynomial(z), z, -0.5), z, 1.0);
        } else {
            WindowsFmaTrig.Reduction r = reduce(absolute);
            double value = (r.quadrant & 1) == 0 ? cosReduced(r.high, r.low) : sinReduced(r.high, r.low);
            return bits(Double.doubleToRawLongBits(value) ^ ((r.quadrant + 1 & 2) != 0 ? Long.MIN_VALUE : 0L));
        }
    }

    private record Reduction(double high, double low, int quadrant) {
    }
}
